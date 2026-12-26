package net.ryuya_dev.agbindcheck

import android.app.Activity
import android.app.Instrumentation
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** ローカル版の接続だけを確認し、サインイン、アカウント操作、アプリの RPC は行わない。 */
class BindingTest : Instrumentation() {
    private val ready = CountDownLatch(1)
    @Volatile private var service: IBinder? = null
    private val connection: ServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            service = binder
            ready.countDown()
        }

        override fun onServiceDisconnected(name: ComponentName) {
            service = null
        }

        override fun onNullBinding(name: ComponentName) {
            ready.countDown()
        }

        override fun onBindingDied(name: ComponentName) {
            service = null
            ready.countDown()
        }
    }

    override fun onCreate(args: Bundle?) {
        super.onCreate(args)
        start()
    }

    override fun onStart() {
        val context = targetContext
        val result = Bundle()
        var bound = false
        var success = false
        val intent = Intent("com.google.android.gms.auth.aang.events.services.START")
            .setClassName("com.google.android.gms", "org.microg.gms.auth.aang.GoogleAuthAangService")
        try {
            bound = context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
            result.putBoolean("bound", bound)
            if (bound && ready.await(12, TimeUnit.SECONDS)) {
                val binder = service
                if (binder != null) {
                    val alive = binder.isBinderAlive
                    val descriptor = binder.interfaceDescriptor
                    result.putBoolean("alive", alive)
                    result.putString("descriptor", descriptor)
                    success = alive && "com.google.android.gms.common.internal.IGmsServiceBroker".equals(descriptor)
                }
            }
        } catch (error: Exception) {
            result.putString("error", error.javaClass.simpleName)
        } finally {
            if (bound) {
                context.unbindService(connection)
                result.putBoolean("unbound", true)
            }
        }
        finish(if (success) Activity.RESULT_OK else Activity.RESULT_CANCELED, result)
    }
}
