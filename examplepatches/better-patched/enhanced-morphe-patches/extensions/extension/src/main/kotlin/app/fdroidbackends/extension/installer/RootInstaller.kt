package app.fdroidbackends.extension.installer

import android.content.Context
import android.os.Build
import app.fdroidbackends.extension.JavaUtil
import org.fdroid.install.InstallState
import org.fdroid.install.InstallStateWithInfo
import java.io.File

object RootInstaller {

    fun isRootGranted(): Boolean = runCatching {
        val proc = ProcessBuilder("su", "-c", "id")
            .redirectErrorStream(true)
            .start()
        val out = proc.inputStream.bufferedReader().use { it.readText() }
        val code = proc.waitFor()
        code == 0 && JavaUtil.contains(out, "uid=0")
    }.getOrDefault(false)

    private fun currentUser(): String {
        if (Build.VERSION.SDK_INT >= 26) {
            val out = runCatching {
                val proc = ProcessBuilder("su", "-c", "am get-current-user")
                    .redirectErrorStream(true)
                    .start()
                val text = JavaUtil.trim(proc.inputStream.bufferedReader().use { it.readText() })
                if (proc.waitFor() == 0 && JavaUtil.isAllDigits(text)) text else null
            }.getOrNull()
            if (out != null) return out
        }
        return "0"
    }

    fun install(
        context: Context,
        state: InstallStateWithInfo,
        apkFile: File,
        deleteAfter: Boolean,
    ): InstallState {
        val fileSize = apkFile.length()
        if (fileSize <= 0L) {
            return InstallState.Error("Invalid APK file: ${apkFile.path}", state)
        }
        val escapedPath = JavaUtil.replace(apkFile.absolutePath, "'", "'\\''")
        val user = currentUser()
        val cmd = "cat '$escapedPath' | pm install --user $user -i ${context.packageName} -t -r -S $fileSize"

        return try {
            val proc = ProcessBuilder("su", "-c", cmd)
                .redirectErrorStream(true)
                .start()
            val out = JavaUtil.trim(proc.inputStream.bufferedReader().use { it.readText() })
            val exitCode = proc.waitFor()
            if (exitCode == 0 && (JavaUtil.containsIgnoreCase(out, "Success") || out.isEmpty())) {
                if (deleteAfter) {
                    runCatching { apkFile.delete() }
                }
                InstallState.Installed(
                    name = state.name,
                    versionName = state.versionName,
                    currentVersionName = state.currentVersionName,
                    lastUpdated = state.lastUpdated,
                    iconModel = state.iconModel,
                )
            } else {
                val msg = if (JavaUtil.isBlank(out)) "Root install failed (exit $exitCode)" else out
                InstallState.Error(msg, state)
            }
        } catch (e: Exception) {
            InstallState.Error("Root install failed: ${e.message}", state)
        }
    }
}
