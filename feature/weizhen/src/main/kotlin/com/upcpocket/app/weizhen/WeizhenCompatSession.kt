package com.upcpocket.app.weizhen

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.Process
import java.util.UUID
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject

internal object WeizhenCompatWire {
    const val HELLO = 1
    const val SAVE = 2
    const val SAVED = 3
    const val CLOSED = 4
    const val STOP = 5
    fun send(to: Messenger, what: Int, token: String, data: Bundle = Bundle(), reply: Messenger? = null) {
        data.putString("token", token)
        to.send(Message.obtain(null, what).apply { this.data = data; replyTo = reply })
    }
    fun encode(rows: List<ObservedCourseSummary>): String = JSONArray().apply {
        rows.forEach { row -> put(JSONObject().put("id", row.courseId).put("title", row.title)
            .put("unfinished", row.unfinished).put("total", row.observedTotal ?: JSONObject.NULL)) }
    }.toString()
    fun decode(raw: String): List<ObservedCourseSummary>? = runCatching {
        if (raw.length > 64_000) return null
        val array = JSONArray(raw)
        if (array.length() !in 1..80) return null
        val rows = (0 until array.length()).map { i -> array.getJSONObject(i).let {
            ObservedCourseSummary(it.getString("id"), it.getString("title"), it.getInt("unfinished"),
                if (it.isNull("total")) null else it.getInt("total"))
        } }
        rows.takeIf { it.all(ObservedCourseSummary::isValid) && it.distinctBy { it.courseId }.size == it.size }
    }.getOrNull()
}

/** Host-side coordinator. No login cookies, passwords, or WebView objects cross IPC. */
internal class WeizhenCompatSession(
    private val context: Context,
    private val isCurrent: () -> Boolean,
    private val save: suspend (List<ObservedCourseSummary>) -> Boolean,
    private val onClose: ((Boolean) -> Unit) -> Unit,
) : WeizhenSession {
    override val separateWindow = true
    private val phase = MutableStateFlow<WeizhenSyncPhase>(WeizhenSyncPhase.OpeningDirectory)
    override val state = phase.asStateFlow()
    var appearance = Bundle()
    private val token = UUID.randomUUID().toString()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val connected = CompletableDeferred<Boolean>()
    private val finished = CompletableDeferred<String>()
    private var peer: Messenger? = null
    private var started = false
    private var stopped = false
    private var closed = false
    private var saveRequested = false
    private val receiver = Messenger(Handler(Looper.getMainLooper()) { message ->
        if (message.sendingUid != Process.myUid() || message.data.getString("token") != token) return@Handler true
        when (message.what) {
            WeizhenCompatWire.HELLO -> if (!connected.isCompleted && !stopped && isCurrent()) {
                val pid = message.data.getInt("pid")
                if (pid in WeizhenCompatProcess.workerPids(context) && message.replyTo != null) {
                    peer = message.replyTo
                    connected.complete(true)
                }
            }
            WeizhenCompatWire.SAVE -> if (!saveRequested && connected.isCompleted && !stopped) {
                saveRequested = true
                val rows = WeizhenCompatWire.decode(message.data.getString("rows").orEmpty())
                scope.launch {
                    val saved = rows != null && !stopped && isCurrent() && save(rows)
                    peer?.let { runCatching { WeizhenCompatWire.send(it, WeizhenCompatWire.SAVED, token,
                        Bundle().apply { putBoolean("saved", saved) }) } }
                }
            }
            WeizhenCompatWire.CLOSED -> if (connected.isCompleted) {
                finished.complete(message.data.getString("message")?.take(300) ?: "本次同步已结束。")
            }
        }
        true
    })

    override suspend fun run() {
        if (started || closed) return
        started = true
        var message = "未能启动兼容网页登录，可重试。"
        try {
            if (!stopped && isCurrent()) {
                context.startActivity(Intent(context, WeizhenCompatActivity::class.java).apply {
                    putExtra("host", receiver); putExtra("token", token); putExtra("appearance", appearance)
                })
                val ready = withTimeoutOrNull(15_000L) { connected.await() } == true
                if (ready) {
                    while (!finished.isCompleted && !stopped) {
                        if (!isCurrent() || WeizhenCompatProcess.workerPids(context).isEmpty()) {
                            stop(); break
                        }
                        delay(200)
                    }
                    message = finished.await()
                }
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            message = "已停止同步，可重新同步课程。"
            throw cancelled
        } catch (_: Exception) {
            message = "兼容网页登录意外中断，可重试。"
        } finally { close(message) }
    }

    private fun close(message: String) {
        if (closed) return
        closed = true
        stopped = true
        phase.value = WeizhenSyncPhase.ClosingBrowser
        scope.cancel()
        onClose { cleared -> phase.value = WeizhenSyncPhase.Finished(
            if (cleared) message else "未能清理本次网页登录资料，请重试。") }
    }

    override fun stop() {
        stopped = true
        connected.complete(false)
        finished.complete("已停止同步，可重新同步课程。")
        peer?.let { runCatching { WeizhenCompatWire.send(it, WeizhenCompatWire.STOP, token) } }
        if (!started) close("已停止同步，可重新同步课程。")
    }
    override fun continueAfterLogin() = Unit
    override fun confirmAccount(confirmed: Boolean) = Unit
}
