package com.upcpocket.app.update

import android.app.Application
import android.content.pm.PackageInstaller
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = Application::class)
class CompatInstallationTest {
    @Test fun legacyRefreshDoesNotAbandonSessionWhoseCommitStateIsUnknown() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val installer = app.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(app.packageName)
        val session = installer.createSession(params)
        val store = UpdateInstallationStore(app)
        assertNotNull(store.begin(session, 999999))
        store.finishWrite(session)
        store.refresh()
        assertNotNull(installer.getSessionInfo(session))
        assertEquals(UpdateInstallStatus.SUBMITTED, store.state.value?.status)
    }
}
