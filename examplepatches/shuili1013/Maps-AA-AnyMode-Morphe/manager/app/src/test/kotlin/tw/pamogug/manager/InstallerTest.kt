package tw.pamogug.manager

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.net.Uri
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import tw.pamogug.manager.install.Installer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

@RunWith(RobolectricTestRunner::class)
class InstallerTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val installer = Installer(context)

    private fun addInstaller(app: String, system: Boolean) {
        val name = ComponentName(app, "$app.Start")
        shadowOf(context.packageManager).apply {
            addOrUpdateActivity(ActivityInfo().apply {
                packageName = app
                this.name = name.className
                applicationInfo = ApplicationInfo().apply {
                    packageName = app
                    flags = if (system) ApplicationInfo.FLAG_SYSTEM else 0
                }
            })
            addIntentFilterForActivity(name, IntentFilter(Intent.ACTION_INSTALL_PACKAGE).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                addDataScheme("content")
                addDataType(Installer.APK_TYPE)
            })
        }
    }

    @Test fun `only a system app may install, Google's before any other`() {
        addInstaller("com.example.store", system = false)
        assertNull(installer.systemInstaller())
        addInstaller("com.maker.packageinstaller", system = true)
        assertEquals("com.maker.packageinstaller", installer.systemInstaller()?.packageName)
        addInstaller("com.google.android.packageinstaller", system = true)
        assertEquals("com.google.android.packageinstaller", installer.systemInstaller()?.packageName)
    }

    @Test fun `the intent names Play and grants only reading`() {
        val component = ComponentName("com.google.android.packageinstaller", "Start")
        val apk = Uri.parse("content://tw.pamogug.manager.files/files/patched.apk")
        val intent = installer.installIntent(apk, component)
        assertEquals(component, intent.component)
        assertEquals("com.android.vending", intent.getStringExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME))
        assertEquals(true, intent.getBooleanExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, false))
        assertEquals(apk, intent.data)
        assertEquals("application/vnd.android.package-archive", intent.type)
        assertNotEquals(0, intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION)
        assertEquals(0, intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
    }

    @Test fun `MicroG is installed without naming Play`() {
        val intent = installer.installIntent(Uri.parse("content://a/b"), ComponentName("a", "b"), asPlayStore = false)
        assertEquals(false, intent.hasExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME))
        assertEquals(false, intent.hasExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE))
        assertEquals(true, intent.getBooleanExtra(Intent.EXTRA_RETURN_RESULT, false))
    }
}
