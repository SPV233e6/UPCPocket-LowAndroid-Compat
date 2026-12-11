package com.upcpocket.app.weizhen

import kotlinx.coroutines.flow.StateFlow

internal interface WeizhenSession {
    val state: StateFlow<WeizhenSyncPhase>
    val browserView: WeizhenBrowserFrame? get() = null
    val separateWindow: Boolean get() = false
    suspend fun run()
    fun stop()
    fun continueAfterLogin()
    fun confirmAccount(confirmed: Boolean)
}
