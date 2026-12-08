package app.fdroidbackends.extension.installer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.ParcelFileDescriptor
import app.fdroidbackends.extension.shizuku.IShizukuInstallService
import app.fdroidbackends.extension.shizuku.ShizukuInstallService
import org.fdroid.install.InstallState
import org.fdroid.install.InstallStateWithInfo
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider
import rikka.sui.Sui
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

object ShizukuInstaller {
    private const val REQUEST_CODE = 87263
    private const val BIND_TIMEOUT_SECONDS = 15L
    private const val PERMISSION_TIMEOUT_SECONDS = 60L

    @Volatile
    private var suiInitialized = false

    fun ensureSuiInit(context: Context) {
        if (!suiInitialized) {
            runCatching { Sui.init(context.packageName) }
            suiInitialized = true
        }
    }

    fun isSuiAvailable(): Boolean =
        runCatching { Sui.isSui() }.getOrDefault(false)

    fun isShizukuInstalled(context: Context): Boolean {
        val hasPerm = runCatching {
            context.packageManager.getPermissionInfo(ShizukuProvider.PERMISSION, 0)
        }.isSuccess
        if (hasPerm) return true
        val hasMgr = runCatching {
            context.packageManager.getPackageInfo(ShizukuProvider.MANAGER_APPLICATION_ID, 0)
        }.isSuccess
        return hasMgr || isSuiAvailable()
    }

    fun isShizukuAlive(): Boolean =
        runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun isShizukuGranted(): Boolean =
        runCatching {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        }.getOrDefault(false)

    fun getShizukuVersion(): Int =
        runCatching { Shizuku.getVersion() }.getOrDefault(-1)

    fun requestPermission(onResult: (Boolean) -> Unit) {
        if (!isShizukuAlive()) {
            onResult(false)
            return
        }
        if (isShizukuGranted()) {
            onResult(true)
            return
        }
        val listener = object : Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                if (requestCode == REQUEST_CODE) {
                    Shizuku.removeRequestPermissionResultListener(this)
                    onResult(grantResult == PackageManager.PERMISSION_GRANTED)
                }
            }
        }
        Shizuku.addRequestPermissionResultListener(listener)
        try {
            Shizuku.requestPermission(REQUEST_CODE)
        } catch (_: Exception) {
            Shizuku.removeRequestPermissionResultListener(listener)
            onResult(false)
        }
    }

    fun launchShizukuManager(context: Context): Boolean {
        val pkg = runCatching {
            context.packageManager.getPermissionInfo(ShizukuProvider.PERMISSION, 0)?.packageName
        }.getOrNull() ?: ShizukuProvider.MANAGER_APPLICATION_ID
        val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    fun install(
        context: Context,
        state: InstallStateWithInfo,
        apkFile: File,
        deleteAfter: Boolean,
    ): InstallState {
        ensureSuiInit(context)
        if (!isShizukuAlive()) {
            return InstallState.Error("Shizuku / Sui service is not running", state)
        }
        if (!isShizukuGranted()) {
            val latch = CountDownLatch(1)
            var granted = false
            requestPermission {
                granted = it
                latch.countDown()
            }
            runCatching { latch.await(PERMISSION_TIMEOUT_SECONDS, TimeUnit.SECONDS) }
            if (!granted) {
                return InstallState.Error("Shizuku permission denied or timed out", state)
            }
        }

        val fileSize = apkFile.length()
        if (fileSize <= 0L) {
            return InstallState.Error("Invalid APK file: ${apkFile.path}", state)
        }

        val bound = CountDownLatch(1)
        val serviceRef = AtomicReference<IShizukuInstallService?>()
        val args = Shizuku.UserServiceArgs(
            ComponentName(context.packageName, ShizukuInstallService::class.java.name),
        )
            .daemon(false)
            .processNameSuffix("fdroidbackends_shizuku")
            .debuggable(false)
            .version(1)

        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                serviceRef.set(IShizukuInstallService.Stub.asInterface(binder))
                bound.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName) {
                serviceRef.set(null)
            }
        }

        return try {
            Shizuku.bindUserService(args, connection)
            if (!bound.await(BIND_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                return InstallState.Error("Timed out binding Shizuku install service", state)
            }
            val service = serviceRef.get()
                ?: return InstallState.Error("Could not connect to Shizuku install service", state)

            val pipe = ParcelFileDescriptor.createPipe()
            val writer = Thread({
                runCatching {
                    ParcelFileDescriptor.AutoCloseOutputStream(pipe[1]).use { out ->
                        apkFile.inputStream().use { input ->
                            input.copyTo(out)
                        }
                    }
                }
            }, "fdroid-shizuku-writer")
            writer.start()

            val errorMsg = service.installFromDescriptor(pipe[0], fileSize, context.packageName)
            writer.join(BIND_TIMEOUT_SECONDS * 1000)

            if (errorMsg == null) {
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
                InstallState.Error(errorMsg, state)
            }
        } catch (e: Exception) {
            InstallState.Error("Shizuku install failed: ${e.message}", state)
        } finally {
            runCatching { serviceRef.get()?.destroy() }
            runCatching { Shizuku.unbindUserService(args, connection, true) }
        }
    }
}
