package app.fdroidbackends.extension.installer

import android.content.Context
import app.fdroidbackends.extension.InstallBackendPrefs
import app.fdroidbackends.extension.InstallerType
import app.fdroidbackends.extension.JavaUtil
import org.fdroid.install.InstallState
import org.fdroid.install.InstallStateWithInfo
import java.io.File
import kotlin.coroutines.Continuation

object InstallBackendRouter {

    @JvmStatic
    fun shouldSkipPreapproval(context: Context): Boolean {
        return InstallBackendPrefs.getInstallerType(context) != InstallerType.SESSION
    }

    @JvmStatic
    fun isOldXiaomiForSession(context: Context): Boolean {
        return if (InstallBackendPrefs.getInstallerType(context) != InstallerType.SESSION) {
            false
        } else {
            org.fdroid.utils.isOldXiaomi(context)
        }
    }

    @JvmStatic
    fun maybeInstall(
        context: Context,
        packageName: String,
        state: InstallStateWithInfo,
        apkFile: File,
        continuation: Continuation<Any>,
    ): Any? {
        val cfg = InstallBackendPrefs.ensureLoaded(context)
        return when (cfg.installerType) {
            InstallerType.SESSION -> null // fall through to native SessionInstallManager
            InstallerType.LEGACY -> LegacyInstaller.install(context, state, apkFile)
            InstallerType.SHIZUKU -> {
                JavaUtil.IO_EXECUTOR.execute {
                    val result: InstallState = try {
                        ShizukuInstaller.install(context, state, apkFile, cfg.deleteApkOnInstall)
                    } catch (t: Throwable) {
                        InstallState.Error("${t.javaClass.simpleName}: ${t.message}", state)
                    }
                    continuation.resumeWith(Result.success(result))
                }
                JavaUtil.getCoroutineSuspended()
            }
            InstallerType.DHIZUKU -> {
                JavaUtil.IO_EXECUTOR.execute {
                    val result: InstallState = try {
                        DhizukuInstaller.install(context, state, apkFile, cfg.deleteApkOnInstall)
                    } catch (t: Throwable) {
                        InstallState.Error("${t.javaClass.simpleName}: ${t.message}", state)
                    }
                    continuation.resumeWith(Result.success(result))
                }
                JavaUtil.getCoroutineSuspended()
            }
            InstallerType.ROOT -> {
                JavaUtil.IO_EXECUTOR.execute {
                    val result: InstallState = try {
                        RootInstaller.install(context, state, apkFile, cfg.deleteApkOnInstall)
                    } catch (t: Throwable) {
                        InstallState.Error("${t.javaClass.simpleName}: ${t.message}", state)
                    }
                    continuation.resumeWith(Result.success(result))
                }
                JavaUtil.getCoroutineSuspended()
            }
        }
    }
}
