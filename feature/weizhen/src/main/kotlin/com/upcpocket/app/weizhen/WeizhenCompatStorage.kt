package com.upcpocket.app.weizhen

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Process
import android.webkit.WebView
import java.io.File
import java.io.RandomAccessFile
import java.nio.channels.FileChannel
import java.nio.channels.FileLock
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Entry called by Application.attachBaseContext, before providers or any WebView API. */
object WeizhenCompatProcess {
    const val PROCESS_SUFFIX = ":weizhen_web"
    internal const val DIRECTORY_SUFFIX = "upcpocket_weizhen_compat"
    private var channel: FileChannel? = null
    private var lease: FileLock? = null
    var ready: Boolean = false
        private set
    fun isWorker(): Boolean = Application.getProcessName().endsWith(PROCESS_SUFFIX)

    fun initialize(context: Context) {
        check(isWorker())
        val storage = WeizhenCompatStorage(context)
        if (!storage.marker.isFile) return
        ready = runCatching {
            channel = RandomAccessFile(storage.lock, "rw").channel
            lease = channel!!.tryLock() ?: return
            WebView.setDataDirectorySuffix(DIRECTORY_SUFFIX)
            true
        }.getOrDefault(false)
    }

    internal fun workerPids(context: Context): List<Int> =
        context.getSystemService(ActivityManager::class.java)?.runningAppProcesses.orEmpty()
            .filter { it.uid == Process.myUid() && it.processName == context.packageName + PROCESS_SUFFIX }
            .map { it.pid }

    internal suspend fun discard(context: Context): Boolean = withContext(Dispatchers.IO) {
        // Only this application's named worker; never kill the host or an external provider.
        workerPids(context).forEach { Process.killProcess(it) }
        val storage = WeizhenCompatStorage(context)
        repeat(50) {
            if (workerPids(context).isEmpty() && storage.clean()) return@withContext true
            delay(100)
        }
        false
    }
    suspend fun recover(context: Context): Boolean = discard(context)
}

/** Only app-private directories bearing our reserved suffix may be removed. */
internal class WeizhenCompatStorage(
    private val data: File,
    private val cache: File,
    private val records: File,
) {
    constructor(context: Context) : this(File(context.applicationInfo.dataDir), context.cacheDir,
        File(context.noBackupFilesDir, "weizhen-compat"))
    val marker get() = File(records, "in-use")
    val lock: File get() { check(records.mkdirs() || records.isDirectory); return File(records, "process.lock") }

    fun prepare(): Boolean = clean() && runCatching {
        marker.writeText("pending")
        true
    }.getOrDefault(false)

    fun clean(): Boolean = runCatching {
        RandomAccessFile(lock, "rw").channel.use { channel ->
            val lease = channel.tryLock() ?: return false
            lease.use {
                val suffix = WeizhenCompatProcess.DIRECTORY_SUFFIX
                val targets = data.listFiles()?.filter {
                    it.name.matches(Regex("app_[A-Za-z0-9_]*webview_" + Regex.escape(suffix)))
                } ?: return false
                for (target in targets) deleteOwnedTree(data, target)
                deleteOwnedTree(cache, File(cache, "webview_$suffix"))
                // Unknown suffix-bearing paths are not deleted or falsely treated as cleared.
                val remaining = listOf(data, cache).flatMap { root ->
                    root.listFiles()?.filter { it.name.endsWith("_$suffix") } ?: return false
                }
                if (remaining.isNotEmpty()) return false
                !marker.exists() || marker.delete()
            }
        }
    }.getOrDefault(false)

    private fun deleteOwnedTree(parent: File, target: File) {
        if (!Files.exists(target.toPath(), NOFOLLOW_LINKS)) return
        check(!Files.isSymbolicLink(target.toPath()))
        val root = target.canonicalFile
        check(root.parentFile == parent.canonicalFile)
        fun remove(file: File) {
            check(!Files.isSymbolicLink(file.toPath()))
            check(file.canonicalFile.toPath().startsWith(root.toPath()))
            if (file.isDirectory) (file.listFiles() ?: error("Cannot list session directory")).forEach(::remove)
            check(file.delete()) { "Cannot remove session data" }
        }
        remove(root)
    }
}
