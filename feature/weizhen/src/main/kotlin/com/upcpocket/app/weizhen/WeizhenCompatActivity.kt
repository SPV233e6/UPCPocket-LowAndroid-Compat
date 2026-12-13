package com.upcpocket.app.weizhen

import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Messenger
import android.os.Process
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Non-exported, short-lived worker. Only host IPC may persist course results. */
class WeizhenCompatActivity : ComponentActivity() {
    private var host: Messenger? = null
    private var token = ""
    private var sync: WeizhenCourseSync? = null
    private var alive = true
    private var closing = false
    private var saved: CompletableDeferred<Boolean>? = null
    private val death = IBinder.DeathRecipient { runOnUiThread { shutdown() } }
    private val receiver = Messenger(Handler(Looper.getMainLooper()) { message ->
        if (message.sendingUid != Process.myUid() || message.data.getString("token") != token) return@Handler true
        when (message.what) {
            WeizhenCompatWire.STOP -> shutdown()
            WeizhenCompatWire.SAVED -> saved?.complete(message.data.getBoolean("saved"))
        }
        true
    })

    @Suppress("DEPRECATION")
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        host = intent.getParcelableExtra("host")
        token = intent.getStringExtra("token").orEmpty()
        if (host == null || token.length != 36 || !WeizhenCompatProcess.ready) { shutdown(); return }
        try {
            host!!.binder.linkToDeath(death, 0)
            WeizhenCompatWire.send(host!!, WeizhenCompatWire.HELLO, token,
                Bundle().apply { putInt("pid", Process.myPid()) }, receiver)
            val session = WeizhenCourseSync(this, { alive }, { rows ->
                val pending = CompletableDeferred<Boolean>()
                saved = pending
                try {
                    WeizhenCompatWire.send(host!!, WeizhenCompatWire.SAVE, token,
                        Bundle().apply { putString("rows", WeizhenCompatWire.encode(rows)) })
                    withTimeoutOrNull(15_000) { pending.await() } == true
                } finally { saved = null }
            }, { configureWeizhenWorkers(android.webkit.ServiceWorkerController.getInstance()) }, { alive },
                { message, _ -> closeWithMessage(message) })
            sync = session
            val appearance = intent.getBundleExtra("appearance") ?: Bundle()
            setContent {
                WeizhenCompatTheme(appearance) {
                    val phase by session.state.collectAsState()
                    BackHandler { session.stop() }
                    LaunchedEffect(session) { session.run() }
                    Scaffold { padding -> Box(Modifier.fillMaxSize().padding(padding)) {
                        WeizhenSyncContent(session, phase, appearance.getString("maskedAccount"))
                    } }
                }
            }
        } catch (_: Exception) { closeWithMessage("未能启动兼容网页登录，可重试。") }
    }

    private fun closeWithMessage(message: String) {
        if (closing) return
        closing = true
        alive = false
        host?.let { runCatching { WeizhenCompatWire.send(it, WeizhenCompatWire.CLOSED, token,
            Bundle().apply { putString("message", message) }) } }
        finish()
        // The host verifies process exit and owns cleanup. No worker-side success assertion.
        Handler(Looper.getMainLooper()).postDelayed({ Process.killProcess(Process.myPid()) }, 150)
    }

    private fun shutdown() {
        alive = false
        saved?.complete(false)
        sync?.stop()
        closeWithMessage("已停止同步，可重新同步课程。")
    }
    override fun onPause() {
        super.onPause()
        if (!isChangingConfigurations) shutdown()
    }
    override fun onDestroy() {
        host?.let { runCatching { it.binder.unlinkToDeath(death, 0) } }
        shutdown()
        super.onDestroy()
    }
}
