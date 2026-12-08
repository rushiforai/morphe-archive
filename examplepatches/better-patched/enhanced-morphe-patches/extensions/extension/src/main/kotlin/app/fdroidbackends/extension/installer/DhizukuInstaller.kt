package app.fdroidbackends.extension.installer

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.ParcelFileDescriptor
import app.fdroidbackends.extension.JavaUtil
import app.fdroidbackends.extension.dhizuku.DhizukuInstallService
import app.fdroidbackends.extension.dhizuku.IDhizukuInstallService
import com.rosan.dhizuku.api.Dhizuku
import com.rosan.dhizuku.api.DhizukuRequestPermissionListener
import com.rosan.dhizuku.api.DhizukuUserServiceArgs
import com.rosan.dhizuku.api.DhizukuUserServiceErrorListener
import com.rosan.dhizuku.shared.DhizukuVariables
import org.fdroid.install.InstallState
import org.fdroid.install.InstallStateWithInfo
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

object DhizukuInstaller {
    private const val BIND_TIMEOUT_MS = 15_000L
    private const val PERMISSION_TIMEOUT_SECONDS = 60L

    fun ensureInit(context: Context): Boolean =
        runCatching { Dhizuku.init(context.applicationContext) }.getOrDefault(false)

    fun isDhizukuInstalled(context: Context): Boolean {
        val hasPerm = runCatching {
            context.packageManager.getPermissionInfo(DhizukuVariables.OFFICIAL_PERMISSION_API, 0)
        }.isSuccess
        if (hasPerm) return true
        return runCatching {
            context.packageManager.getPackageInfo(DhizukuVariables.OFFICIAL_PACKAGE_NAME, 0)
        }.isSuccess
    }

    fun isDhizukuAvailable(context: Context): Boolean =
        ensureInit(context) && runCatching { Dhizuku.isAvailable() }.getOrDefault(false)

    fun isPermissionGranted(context: Context): Boolean =
        isDhizukuAvailable(context) && runCatching { Dhizuku.isPermissionGranted() }.getOrDefault(false)

    fun getVersionCode(context: Context): Int =
        if (isDhizukuAvailable(context)) {
            runCatching { Dhizuku.getVersionCodeOr(-1) }.getOrDefault(-1)
        } else {
            -1
        }

    fun requestPermission(context: Context, onResult: (Boolean) -> Unit) {
        if (!isDhizukuAvailable(context)) {
            onResult(false)
            return
        }
        if (isPermissionGranted(context)) {
            onResult(true)
            return
        }
        val completed = AtomicBoolean(false)
        try {
            Dhizuku.requestPermission(object : DhizukuRequestPermissionListener() {
                override fun onRequestPermission(grantResult: Int) {
                    if (completed.compareAndSet(false, true)) {
                        onResult(grantResult == PackageManager.PERMISSION_GRANTED)
                    }
                }
            })
        } catch (_: Throwable) {
            if (completed.compareAndSet(false, true)) {
                onResult(false)
            }
        }
    }

    fun launchDhizukuApp(context: Context): Boolean {
        val pkg = runCatching {
            context.packageManager.getPermissionInfo(DhizukuVariables.OFFICIAL_PERMISSION_API, 0)?.packageName
        }.getOrNull() ?: DhizukuVariables.OFFICIAL_PACKAGE_NAME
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
        if (!isDhizukuAvailable(context)) {
            return InstallState.Error("Dhizuku service is not active or not initialized", state)
        }
        if (!isPermissionGranted(context)) {
            val latch = CountDownLatch(1)
            val grantedRef = AtomicBoolean(false)
            requestPermission(context) { granted ->
                grantedRef.set(granted)
                latch.countDown()
            }
            runCatching { latch.await(PERMISSION_TIMEOUT_SECONDS, TimeUnit.SECONDS) }
            if (!grantedRef.get()) {
                return InstallState.Error("Dhizuku permission denied or timed out", state)
            }
        }

        val fileSize = apkFile.length()
        if (fileSize <= 0L) {
            return InstallState.Error("Invalid APK file: ${apkFile.path}", state)
        }

        val bound = CountDownLatch(1)
        val serviceRef = AtomicReference<IDhizukuInstallService?>()
        val bindErrorRef = AtomicReference<String?>()

        val args = DhizukuUserServiceArgs(
            ComponentName(context.packageName, DhizukuInstallService::class.java.name),
        )
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, binder: IBinder) {
                serviceRef.set(IDhizukuInstallService.Stub.asInterface(binder))
                bound.countDown()
            }

            override fun onServiceDisconnected(name: ComponentName) {
                serviceRef.set(null)
            }
        }
        val errorListener = DhizukuUserServiceErrorListener { _, error, throwable ->
            val details = throwable?.message ?: "error=$error"
            bindErrorRef.compareAndSet(null, "Dhizuku service error: $details")
            bound.countDown()
        }

        val appCtx = context.applicationContext
        val action = "app.fdroidbackends.dhizuku.COMMIT." + System.nanoTime()
        val commitLatch = CountDownLatch(1)
        val outcomeRef = AtomicReference<String>("ERR:Dhizuku install timed out")
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) {
                val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
                val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                if (status == PackageInstaller.STATUS_SUCCESS) {
                    outcomeRef.set("OK")
                } else if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                    val detail = if (!JavaUtil.isBlank(msg)) msg else "PENDING_USER_ACTION"
                    outcomeRef.set("ERR:Confirmation required ($detail)")
                } else {
                    val detail = if (!JavaUtil.isBlank(msg)) msg else "Install failed (status=$status)"
                    outcomeRef.set("ERR:$detail")
                }
                commitLatch.countDown()
            }
        }

        val filter = IntentFilter(action)
        if (Build.VERSION.SDK_INT >= 33) {
            appCtx.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            appCtx.registerReceiver(receiver, filter)
        }

        val broadcastIntent = Intent(action).apply {
            setPackage(appCtx.packageName)
        }
        val piFlags = if (Build.VERSION.SDK_INT >= 31) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val statusPending = PendingIntent.getBroadcast(
            appCtx,
            (System.nanoTime() and 0x7FFFFFFF).toInt(),
            broadcastIntent,
            piFlags,
        )

        return try {
            val ok = Dhizuku.bindUserService(args, connection, BIND_TIMEOUT_MS, errorListener)
            if (!ok) {
                return InstallState.Error("Failed to bind Dhizuku install service", state)
            }
            if (!bound.await(BIND_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                return InstallState.Error("Timed out binding Dhizuku install service", state)
            }
            val bindErr = bindErrorRef.get()
            if (bindErr != null) {
                return InstallState.Error(bindErr, state)
            }
            val service = serviceRef.get()
                ?: return InstallState.Error("Could not connect to Dhizuku install service", state)

            val pipe = ParcelFileDescriptor.createPipe()
            val writer = Thread({
                runCatching {
                    ParcelFileDescriptor.AutoCloseOutputStream(pipe[1]).use { out ->
                        FileInputStream(apkFile).use { input ->
                            val buf = ByteArray(65536)
                            while (true) {
                                val read = input.read(buf)
                                if (read < 0) break
                                if (read > 0) out.write(buf, 0, read)
                            }
                        }
                    }
                }
            }, "fdroid-dhizuku-writer")
            writer.start()

            val ownerPkg = runCatching { Dhizuku.getOwnerPackageName() }.getOrNull()
                ?: DhizukuVariables.OFFICIAL_PACKAGE_NAME
            val commitResp = service.installApk(pipe[0], fileSize, ownerPkg, statusPending.intentSender)
                ?: "ERR:Null Dhizuku response"
            writer.join(BIND_TIMEOUT_MS)

            val finalOutcome = if (commitResp == "COMMITTED") {
                runCatching { commitLatch.await(120L, TimeUnit.SECONDS) }
                outcomeRef.get()
            } else {
                commitResp
            }

            if (finalOutcome == "OK") {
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
                val msg = JavaUtil.stripPrefix(finalOutcome, "ERR:")
                InstallState.Error(msg, state)
            }
        } catch (t: Throwable) {
            InstallState.Error("Dhizuku install failed: ${t.message}", state)
        } finally {
            runCatching { appCtx.unregisterReceiver(receiver) }
            runCatching { Dhizuku.unbindUserService(connection, true) }
        }
    }
}
