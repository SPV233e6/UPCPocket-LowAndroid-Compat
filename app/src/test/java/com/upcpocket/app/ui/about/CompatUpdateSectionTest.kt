package com.upcpocket.app.ui.about

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.upcpocket.app.ui.theme.UpcPocketTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28, 29, 30], application = Application::class)
class CompatUpdateSectionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun manualUpdateOpensCompatReleasesWithoutOfferingUpstreamAutoCheck() {
        var opened: String? = null
        val handler = object : UriHandler {
            override fun openUri(uri: String) { opened = uri }
        }
        composeRule.setContent {
            CompositionLocalProvider(LocalUriHandler provides handler) {
                UpcPocketTheme { UpdateSection() }
            }
        }
        composeRule.onNodeWithText("兼容版更新").assertIsDisplayed()
        composeRule.onNodeWithText("前台自动检查").assertDoesNotExist()
        composeRule.onNodeWithText("检查更新").assertDoesNotExist()
        composeRule.onNodeWithText("打开兼容版发布页").performClick()
        assertEquals("https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/releases", opened)
        composeRule.onNodeWithText("浏览器下载当前版本 APK").performClick()
        assertEquals("https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/releases/download/v2.2.1-Android9/v2.2.1-Android9.apk", opened)
        composeRule.onNodeWithText("查看当前版本 SHA256SUMS.txt").performClick()
        assertEquals("https://github.com/SPV233e6/UPCPocket-LowAndroid-Compat/releases/download/v2.2.1-Android9/SHA256SUMS.txt", opened)
    }
}
