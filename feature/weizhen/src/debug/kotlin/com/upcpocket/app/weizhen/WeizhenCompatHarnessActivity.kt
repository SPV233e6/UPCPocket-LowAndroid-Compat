package com.upcpocket.app.weizhen

import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Emulator-only synthetic lifecycle harness; never reads or saves a school account. */
class WeizhenCompatHarnessActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!android.os.Build.FINGERPRINT.contains("generic") && !android.os.Build.MODEL.contains("SDK")) { finish(); return }
        val case = intent.getStringExtra("case").orEmpty().takeIf { it.matches(Regex("[a-z_]+")) } ?: "normal"
        lifecycleScope.launch {
            delay(2500) // Let host account restoration/recovery finish before starting the fixture.
            check(WeizhenCompatProcess.discard(this@WeizhenCompatHarnessActivity))
            check(withContext(Dispatchers.IO) { WeizhenCompatStorage(this@WeizhenCompatHarnessActivity).prepare() })
            val storage = WeizhenCompatStorage(this@WeizhenCompatHarnessActivity)
            val sentinel = File(filesDir,"preserve-symlink-target").apply { writeText("preserved") }
            val owned = File(applicationInfo.dataDir,"app_webview_${WeizhenCompatProcess.DIRECTORY_SUFFIX}").apply { mkdirs() }
            val link = File(owned,"escape")
            java.nio.file.Files.createSymbolicLink(link.toPath(),sentinel.toPath())
            check(!storage.clean() && sentinel.readText() == "preserved")
            check(link.delete())
            check(storage.prepare())
            val defaultView = WebView(this@WeizhenCompatHarnessActivity)
            CookieManager.getInstance().setCookie("https://sentinel.invalid", "retain=fixture; Max-Age=3600")
            CookieManager.getInstance().flush()
            var current = true
            var saves = 0
            val session = WeizhenCompatSession(this@WeizhenCompatHarnessActivity, { current }, { saves++; false }) { callback ->
                lifecycleScope.launch {
                    val cleaned = WeizhenCompatProcess.discard(this@WeizhenCompatHarnessActivity)
                    callback(cleaned)
                    val result = JSONObject().put("pathBoundary",sentinel.readText() == "preserved").put("cleaned",cleaned).put("workerGone",WeizhenCompatProcess.workerPids(this@WeizhenCompatHarnessActivity).isEmpty())
                        .put("markerGone",!WeizhenCompatStorage(this@WeizhenCompatHarnessActivity).marker.exists())
                        .put("defaultCookie",CookieManager.getInstance().getCookie("https://sentinel.invalid")).put("saves",saves)
                    File(filesDir,"weizhen-harness-$case.json").writeText(result.toString())
                    defaultView.destroy()
                }
            }
            if (case == "before_launch") session.stop()
            else {
                if (case == "account_changed") launch { delay(8000); current = false }
                launch { delay(25000); session.stop() }
                session.run()
            }
        }
    }
}
