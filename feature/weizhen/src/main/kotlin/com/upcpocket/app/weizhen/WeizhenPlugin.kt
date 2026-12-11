package com.upcpocket.app.weizhen

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.upcpocket.app.account.api.AccountDataScope
import com.upcpocket.app.account.api.SchoolAccountReference
import com.upcpocket.app.account.api.SchoolAccountReferenceReader
import com.upcpocket.app.plugin.api.Plugin
import com.upcpocket.app.plugin.api.PluginAppLifecycle
import com.upcpocket.app.plugin.api.PluginCapability
import com.upcpocket.app.plugin.api.PluginDescriptor
import com.upcpocket.app.plugin.api.PluginId
import com.upcpocket.app.plugin.api.capabilityKey
import com.upcpocket.app.plugin.ui.PluginEntry
import com.upcpocket.app.plugin.ui.PluginPage
import com.upcpocket.app.plugin.ui.PluginRouteId
import com.upcpocket.app.plugin.ui.PluginUiContributor
import com.upcpocket.app.plugin.ui.PluginUiRegistry
import com.upcpocket.app.plugin.ui.UiCategory
import com.upcpocket.app.plugin.ui.UiEntryId
import com.upcpocket.app.plugin.ui.UiIcon
import com.upcpocket.app.plugin.ui.UiSurface
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

interface WeizhenHostAccess {
    suspend fun invalidateForAccount(scope: AccountDataScope): Boolean
}

object WeizhenCapabilities {
    val read = capabilityKey<WeizhenHostAccess>("weizhen.read")
}

class WeizhenPlugin(
    context: Context,
    account: SchoolAccountReferenceReader,
) : Plugin, PluginUiContributor, PluginAppLifecycle {
    private val noBackupDir = context.noBackupFilesDir
    private val appContext = context.applicationContext
    private val repository = WeizhenTodoRepository(account, noBackupDir)
    private val profile = WeizhenBrowserProfile(noBackupDir)
    private var session: WeizhenSession? = null
    @Volatile private var deactivated = false
    private val browserLock = Mutex()
    private val browserCleanup = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val hostAccess = object : WeizhenHostAccess {
        override suspend fun invalidateForAccount(scope: AccountDataScope): Boolean {
            val browserCleared = withContext(Dispatchers.Main.immediate) {
                browserLock.withLock {
                    session?.stop()
                    discardBrowser()
                }
            }
            val progressCleared = scope != AccountDataScope.PERSONAL_DATA || repository.clearProgress()
            return browserCleared && progressCleared
        }
    }

    override val descriptor = DESCRIPTOR
    override val pluginId get() = descriptor.id

    override fun capabilities() = listOf(PluginCapability(WeizhenCapabilities.read, hostAccess))

    override fun onAppDeactivated() {
        deactivated = true
        browserCleanup.launch {
            browserLock.withLock {
                session?.stop()
                discardBrowser()
            }
        }
    }

    override fun contribute(registry: PluginUiRegistry) {
        registry.addPage(PluginPage(ROUTE, pluginId) { host ->
            val context = LocalContext.current
            WeizhenTodoScreen(
                repository = repository,
                openSync = { owner, canOpen -> startSync(context, owner, canOpen) },
                onBack = host::back,
                onOpenAccount = host::openSchoolAccountSettings,
            )
        })
        registry.addEntry(
            PluginEntry(
                entryId = UiEntryId.parse(ROUTE.value),
                pluginId = pluginId,
                surface = UiSurface.SERVICE_DIRECTORY,
                order = 45,
                title = "惟真学堂待办",
                subtitle = "课程进度与本地待办",
                icon = UiIcon.TODO,
                route = ROUTE,
                category = UiCategory.STUDY,
                keywords = "知到 智慧树 惟真学堂 课程进度 图谱 AI智课",
            ),
        )
    }

    private suspend fun startSync(
        context: Context,
        owner: SchoolAccountReference,
        canOpen: () -> Boolean,
    ): WeizhenSession? =
        browserLock.withLock {
            if (deactivated || !canOpen() || !repository.isCurrent(owner) || session != null ||
                !(if (profile.supported()) profile.start() else
                    profile.discard() && withContext(Dispatchers.IO) { WeizhenCompatStorage(appContext).prepare() })
            ) return@withLock null
            if (deactivated || !canOpen() || !repository.isCurrent(owner)) {
                discardBrowser()
                return@withLock null
            }
            try {
                val closed: ((Boolean) -> Unit) -> Unit = { onCleared ->
                    browserCleanup.launch {
                        val cleared = browserLock.withLock {
                            session = null
                            discardBrowser()
                        }
                        onCleared(cleared)
                    }
                }
                val current = { !deactivated && repository.isCurrent(owner) }
                val save: suspend (List<ObservedCourseSummary>) -> Boolean = { repository.saveObservations(owner, it) }
                (if (profile.supported()) {
                    WeizhenCourseSync(context, current, save, profile::configure, canOpen) { _, callback -> closed(callback) }
                } else {
                    WeizhenCompatSession(context, current, save, closed)
                }).also { session = it }
            } catch (_: Exception) {
                discardBrowser()
                null
            }
        }

    private suspend fun discardBrowser(): Boolean {
        val compat = WeizhenCompatProcess.discard(appContext)
        return profile.discard() && compat
    }

    companion object {
        val DESCRIPTOR = PluginDescriptor(
            id = PluginId.parse("weizhen"),
            version = "1.0.0",
            capabilities = setOf(WeizhenCapabilities.read.id),
        )
        val ROUTE = PluginRouteId.parse("weizhen.todo")

        suspend fun clearForAccount(context: Context, scope: AccountDataScope): Boolean {
            val noBackupDir = context.noBackupFilesDir
            val browserCleared = withContext(Dispatchers.Main.immediate) {
                val compat = WeizhenCompatProcess.discard(context)
                WeizhenBrowserProfile(noBackupDir).discard() && compat
            }
            val progressCleared = scope != AccountDataScope.PERSONAL_DATA || withContext(Dispatchers.IO) {
                WeizhenTodoFiles(noBackupDir).clearProgress()
            }
            return browserCleared && progressCleared
        }
    }
}
