package tw.pamogug.manager.install

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import tw.pamogug.core.Packages
import java.io.File
import java.security.MessageDigest

data class AppRecord(
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    /** SHA-256 of the current signing certificates; empty when they cannot be read. */
    val signers: Set<String>,
    val lastUpdateTime: Long = 0,
    val enabled: Boolean = true,
    /** What the patches marked it with; null for an app they did not touch, and for a Maps patched before 2.1.0. */
    val patches: String? = null,
)

/** What Android knows about installed apps and APK files. */
interface Phone {
    fun installed(packageName: String): AppRecord?
    /** Null when Android will not say. */
    fun installSource(packageName: String): InstallSource?
    fun archive(apk: File): AppRecord?
}

enum class InstallConflict { SIGNATURE, DOWNGRADE }

/** Why Android would refuse to install [apk] over [installed], or null if nothing speaks against it. */
fun conflictOf(installed: AppRecord?, apk: AppRecord): InstallConflict? = when {
    installed == null || installed.packageName != apk.packageName -> null
    installed.signers.isNotEmpty() && apk.signers.isNotEmpty() && installed.signers != apk.signers -> InstallConflict.SIGNATURE
    apk.versionCode < installed.versionCode -> InstallConflict.DOWNGRADE
    else -> null
}

class AndroidPhone(context: Context) : Phone {
    private val packages = context.packageManager

    override fun installed(packageName: String): AppRecord? = try {
        packages.getPackageInfo(packageName, WANTED).record()
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }

    override fun installSource(packageName: String): InstallSource? = try {
        packages.getInstallSourceInfo(packageName).let { InstallSource(it.initiatingPackageName, it.installingPackageName) }
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }

    override fun archive(apk: File): AppRecord? =
        packages.getPackageArchiveInfo(apk.path, WANTED)?.record()

    private fun PackageInfo.record() = AppRecord(
        packageName = packageName,
        versionName = versionName.orEmpty(),
        versionCode = longVersionCode,
        signers = signingInfo?.apkContentsSigners.orEmpty().mapTo(HashSet()) { sha256(it.toByteArray()) },
        lastUpdateTime = lastUpdateTime,
        enabled = applicationInfo?.enabled ?: true,
        patches = applicationInfo?.metaData?.getString(Packages.PATCHES_MARK),
    )

    private companion object {
        const val WANTED = PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_META_DATA
    }
}

fun sha256(bytes: ByteArray): String = hex(MessageDigest.getInstance("SHA-256").digest(bytes))

fun sha256(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(1 shl 16)
    file.inputStream().use { from ->
        while (true) {
            val n = from.read(buffer)
            if (n < 0) break
            digest.update(buffer, 0, n)
        }
    }
    return hex(digest.digest())
}

private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
