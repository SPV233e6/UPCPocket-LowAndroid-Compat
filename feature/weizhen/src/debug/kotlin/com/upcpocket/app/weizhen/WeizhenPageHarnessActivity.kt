package com.upcpocket.app.weizhen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.upcpocket.app.account.api.*
import com.upcpocket.app.plugin.ui.LocalPluginPageActive
import com.upcpocket.app.ui.theme.UpcPocketTheme
import com.upcpocket.app.designsystem.UiStyle
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Exercises the actual page's pause/inactive composition using a synthetic identity. */
class WeizhenPageHarnessActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!android.os.Build.FINGERPRINT.contains("generic") && !android.os.Build.MODEL.contains("SDK")) { finish(); return }
        val owner = SchoolAccountReference(SchoolAccountId("a".repeat(64)),AccountGeneration(1))
        val account = object : SchoolAccountReferenceReader {
            override val state = MutableStateFlow(SchoolAccountState(status=SchoolAccountStatus.SAVED_UNVERIFIED,
                generation=owner.credentialGeneration,maskedAccount="测试身份"))
            override val accountReference = MutableStateFlow<SchoolAccountReference?>(owner)
        }
        val repository = WeizhenTodoRepository(account,File(noBackupFilesDir,"page-harness"))
        val style = runCatching { UiStyle.valueOf(intent.getStringExtra("style").orEmpty()) }.getOrDefault(UiStyle.MATERIAL3)
        setContent {
            val lifecycleState by lifecycle.currentStateFlow.collectAsState()
            UpcPocketTheme(uiStyle=style) {
                CompositionLocalProvider(LocalPluginPageActive provides (lifecycleState == Lifecycle.State.RESUMED)) {
                    WeizhenTodoScreen(repository, { _, canOpen ->
                        if (!canOpen() || !withContext(Dispatchers.IO) { WeizhenCompatStorage(this@WeizhenPageHarnessActivity).prepare() }) null
                        else WeizhenCompatSession(this@WeizhenPageHarnessActivity, { repository.isCurrent(owner) },
                            { false }) { callback -> lifecycleScope.launch {
                                val cleaned=WeizhenCompatProcess.discard(this@WeizhenPageHarnessActivity)
                                callback(cleaned)
                                File(filesDir,"weizhen-page-harness.json").writeText(JSONObject().put("cleaned",cleaned)
                                    .put("markerGone",!WeizhenCompatStorage(this@WeizhenPageHarnessActivity).marker.exists()).toString())
                            } }
                    }, { finish() }, {})
                }
            }
        }
    }
}
