package tw.pamogug.manager.install

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import tw.pamogug.core.Packages
import java.io.File

/**
 * Installs through Android's own package installer. For Maps it asks it to record the Play Store as the
 * installing app, which a PackageInstaller session of an ordinary app may not do. Android then keeps
 * its installer as the initiating app, the pair [InstallSource.acceptedByAndroidAuto] wants.
 *
 * It does not work on every phone: since the fix for CVE-2023-21017 Google's installer drops the
 * request of any app without INSTALL_PACKAGES (seen on Android 17), while Samsung's is reported to keep it.
 * Nothing here gets around that; the result has to be read afterwards.
 *
 * The method is that of KingInstaller's "Classic" mode by fcaronte (GPLv3,
 * https://github.com/fcaronte/KingInstaller); this code was written anew.
 */
class Installer(private val context: Context) {
    private val packages = context.packageManager

    /** The system app that will install, or null when there is none. */
    fun systemInstaller(): ComponentName? {
        val probe = Intent(Intent.ACTION_INSTALL_PACKAGE).setDataAndType(Uri.parse("content://$authority/x"), APK_TYPE)
        val found = packages.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY)
            .map { it.activityInfo }
            .filter { it.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0 && it.packageName != context.packageName }
        val best = found.firstOrNull { it.packageName == Packages.GOOGLE_PACKAGE_INSTALLER } ?: found.firstOrNull()
        return best?.let { ComponentName(it.packageName, it.name) }
    }

    fun uriOf(apk: File): Uri = FileProvider.getUriForFile(context, authority, apk)

    /** To be started for a result, which carries the installer's error code. [asPlayStore] is what Android Auto needs of Maps. */
    fun installIntent(apk: Uri, installer: ComponentName, asPlayStore: Boolean = true): Intent =
        Intent(Intent.ACTION_INSTALL_PACKAGE)
            .setComponent(installer)
            .setDataAndType(apk, APK_TYPE)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .putExtra(Intent.EXTRA_RETURN_RESULT, true)
            .apply {
                if (asPlayStore) putExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME, Packages.PLAY_STORE).putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
            }

    /** Whether the user allowed this app to install others. */
    fun allowed(): Boolean = packages.canRequestPackageInstalls()

    fun allowIntent(): Intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, packageUri(context.packageName))

    /** Android asks once more before it removes anything. */
    fun uninstallIntent(packageName: String): Intent = Intent(Intent.ACTION_DELETE, packageUri(packageName))

    private val authority get() = "${context.packageName}.files"

    companion object {
        const val APK_TYPE = "application/vnd.android.package-archive"
        /** The installer's PackageManager.INSTALL_* code, a hidden constant in Android. */
        const val EXTRA_INSTALL_RESULT = "android.intent.extra.INSTALL_RESULT"
    }
}

fun packageUri(packageName: String): Uri = Uri.fromParts("package", packageName, null)
