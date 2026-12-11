package com.upcpocket.app.weizhen

import java.io.File
import java.io.RandomAccessFile
import java.nio.file.Files
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class WeizhenCompatStorageTest {
    @get:Rule val temp = TemporaryFolder()
    private fun dirs(): Triple<File, File, File> = Triple(temp.newFolder(), temp.newFolder(), temp.newFolder())
    private fun write(root: File, path: String): File = File(root, path).apply { parentFile.mkdirs(); writeText("sentinel") }
    private val suffix = WeizhenCompatProcess.DIRECTORY_SUFFIX

    @Test fun cleansStandardAndHuaweiSessionTreesButPreservesDefaultsAndBusinessData() {
        val (data, cache, records) = dirs()
        val preserved = listOf(write(data,"app_webview/Default/Cookies"), write(data,"app_hws_webview/Default/Cookies"),
            write(cache,"WebView/Default/cache"), write(data,"files/courses"), write(data,"no_backup/account"))
        val deleted = listOf(write(data,"app_webview_$suffix/Default/IndexedDB/db"),
            write(data,"app_hws_webview_$suffix/Default/Cookies"), write(cache,"webview_$suffix/Cache/entry"))
        val storage = WeizhenCompatStorage(data, cache, records)
        assertTrue(storage.prepare()); assertTrue(storage.marker.exists())
        assertTrue(deleted.none(File::exists)); assertTrue(preserved.all { it.readText() == "sentinel" })
        assertTrue(storage.clean()); assertFalse(storage.marker.exists()); assertTrue(storage.clean())
    }
    @Test fun refusesLiveWorkerLeaseAndLeavesMarkerAndDataIntact() {
        val (data, cache, records) = dirs(); val storage = WeizhenCompatStorage(data,cache,records)
        assertTrue(storage.prepare())
        val cookie = write(data,"app_webview_$suffix/Default/Cookies")
        RandomAccessFile(storage.lock,"rw").channel.use { channel -> channel.lock().use {
            assertFalse(storage.clean()); assertTrue(cookie.exists()); assertTrue(storage.marker.exists())
        } }
        assertTrue(storage.clean()); assertFalse(cookie.exists())
    }
    @Test fun neverFollowsDirectorySymlinksIntoOtherAccounts() {
        val (data, cache, records) = dirs(); val storage = WeizhenCompatStorage(data,cache,records)
        assertTrue(storage.prepare())
        val outside = temp.newFolder(); val secret = write(outside,"account")
        val directory = File(data,"app_webview_$suffix").apply { mkdirs() }
        try { Files.createSymbolicLink(File(directory,"link").toPath(),outside.toPath()) }
        catch (e: java.nio.file.FileSystemException) {
            org.junit.Assume.assumeNoException("Host cannot create symlinks; also verified on Android harness", e)
        }
        assertFalse(storage.clean()); assertEquals("sentinel",secret.readText()); assertTrue(storage.marker.exists())
    }
    @Test fun unknownProviderDirectoryBlocksSuccessInsteadOfDeletingAnUnverifiedPath() {
        val (data, cache, records) = dirs(); val storage = WeizhenCompatStorage(data,cache,records)
        assertTrue(storage.prepare())
        val unknown = write(data,"vendor_$suffix/secret")
        assertFalse(storage.clean()); assertTrue(unknown.exists()); assertTrue(storage.marker.exists())
    }
    @Test fun matchingSuffixOnADifferentSessionIsNotDeleted() {
        val (data, cache, records) = dirs(); val storage = WeizhenCompatStorage(data,cache,records)
        val other = write(data,"app_webview_${suffix}_other/Cookies")
        assertTrue(storage.clean()); assertTrue(other.exists())
    }
}
