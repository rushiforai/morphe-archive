package tw.pamogug.manager.shizuku

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import androidx.annotation.Keep
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuProvider
import tw.pamogug.manager.health.LINK_ARGUMENTS
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/** Whether Shizuku could be used now. */
enum class ShizukuState { MISSING, STOPPED, READY }

/** What came of running a command; whether it helped is for the phone's state to say. */
enum class ShellResult { RAN, FAILED, DENIED, STOPPED }

/**
 * Shizuku, an app that lends others the rights of adb once the user has started it and agrees. Until [approveLinks] this
 * only listens: a running Shizuku introduces itself to apps with its provider.
 */
class ShizukuShell(private val context: Context) {
    fun state(): ShizukuState = when {
        alive() -> ShizukuState.READY
        installed() -> ShizukuState.STOPPED
        else -> ShizukuState.MISSING
    }

    /** Calls [changed] on the main thread whenever Shizuku starts or stops. Returns what ends that. */
    fun watch(changed: () -> Unit): () -> Unit {
        val started = Shizuku.OnBinderReceivedListener(changed)
        val stopped = Shizuku.OnBinderDeadListener(changed)
        Shizuku.addBinderReceivedListener(started)
        Shizuku.addBinderDeadListener(stopped)
        return {
            Shizuku.removeBinderReceivedListener(started)
            Shizuku.removeBinderDeadListener(stopped)
        }
    }

    /** Runs [LINK_ARGUMENTS], after asking for Shizuku's permission if need be. To be called on the main thread. */
    suspend fun approveLinks(): ShellResult = try {
        when {
            !alive() -> ShellResult.STOPPED
            !permitted() -> if (alive()) ShellResult.DENIED else ShellResult.STOPPED
            else -> if (run() == 0) ShellResult.RAN else ShellResult.FAILED
        }
    } catch (_: IllegalStateException) {
        // It stopped meanwhile.
        ShellResult.STOPPED
    } catch (_: SecurityException) {
        ShellResult.DENIED
    }

    private fun alive() = Shizuku.pingBinder() && !Shizuku.isPreV11()

    private fun installed() = try {
        context.packageManager.getPackageInfo(ShizukuProvider.MANAGER_APPLICATION_ID, 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    private suspend fun permitted(): Boolean {
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) return true
        // Refused for good: only Shizuku's own list can change that.
        if (Shizuku.shouldShowRequestPermissionRationale()) return false
        val answer = CompletableDeferred<Boolean>()
        val listener = Shizuku.OnRequestPermissionResultListener { _, result -> answer.complete(result == PackageManager.PERMISSION_GRANTED) }
        val gone = Shizuku.OnBinderDeadListener { answer.complete(false) }
        Shizuku.addRequestPermissionResultListener(listener)
        Shizuku.addBinderDeadListener(gone)
        return try {
            Shizuku.requestPermission(1)
            withTimeoutOrNull(ANSWER_MS) { answer.await() } ?: false
        } finally {
            Shizuku.removeRequestPermissionResultListener(listener)
            Shizuku.removeBinderDeadListener(gone)
        }
    }

    /** The command's exit code, or null if there was none. */
    private suspend fun run(): Int? {
        val service = Shizuku.UserServiceArgs(ComponentName(context.packageName, LinkApprover::class.java.name))
            .tag("links").version(1).processNameSuffix("links").daemon(false)
        val connected = CompletableDeferred<IBinder?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) { connected.complete(binder) }
            override fun onServiceDisconnected(name: ComponentName?) { connected.complete(null) }
        }
        try {
            Shizuku.bindUserService(service, connection)
            val binder = withTimeoutOrNull(START_MS) { connected.await() } ?: return null
            return withContext(Dispatchers.IO) { LinkApprover.ask(binder) }
        } finally {
            if (Shizuku.pingBinder()) Shizuku.unbindUserService(service, connection, true)
        }
    }

    private companion object {
        const val ANSWER_MS = 60_000L
        const val START_MS = 15_000L
    }
}

/**
 * Started by Shizuku, in a process of its own with the rights of adb. All it can do is run [LINK_ARGUMENTS]: it takes
 * nothing from who asks. Shizuku makes it by its name, hence @Keep.
 */
@Keep
class LinkApprover @Keep constructor() : Binder() {
    override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean = when (code) {
        APPROVE -> {
            data.enforceInterface(NAME)
            val result = command()
            reply?.writeInt(result)
            true
        }
        DESTROY -> exitProcess(0)
        else -> super.onTransact(code, data, reply, flags)
    }

    private fun command(): Int = try {
        val process = ProcessBuilder(LINK_ARGUMENTS).redirectErrorStream(true).redirectOutput(java.io.File("/dev/null")).start()
        if (process.waitFor(COMMAND_S, TimeUnit.SECONDS)) process.exitValue() else NOTHING.also { process.destroyForcibly() }
    } catch (_: java.io.IOException) {
        NOTHING
    }

    companion object {
        private const val NAME = "tw.pamogug.manager.links"
        private const val APPROVE = FIRST_CALL_TRANSACTION
        /** What Shizuku sends when the service is no longer needed. */
        private const val DESTROY = 16777115
        private const val COMMAND_S = 15L
        private const val NOTHING = -1

        /** Blocks until the command is done. */
        fun ask(binder: IBinder): Int? {
            val data = Parcel.obtain()
            val reply = Parcel.obtain()
            return try {
                data.writeInterfaceToken(NAME)
                if (binder.transact(APPROVE, data, reply, 0)) reply.readInt() else null
            } catch (_: android.os.RemoteException) {
                null
            } finally {
                data.recycle()
                reply.recycle()
            }
        }
    }
}
