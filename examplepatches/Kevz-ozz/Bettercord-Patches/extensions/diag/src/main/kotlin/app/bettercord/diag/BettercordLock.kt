package app.bettercord.diag

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executor

/**
 * BettercordLock: opt-in native biometric / device-credential lock helper.
 * Uses only Android framework APIs and plain interfaces (zero Kotlin FunctionN/Lambda/Unit,
 * zero RangesKt coerce*, zero Log.* — 100% safe for compat_relocate.kt).
 */
object BettercordLock {
    private const val PREFS_NAME = "bettercord_lock"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_TIMEOUT_SEC = "timeout_sec"
    private const val KEY_LAST_UNLOCK = "last_unlock_ms"

    interface AuthCallback {
        fun onResult(ok: Boolean, reason: String)
    }

    @Volatile
    private var unlockedThisSession: Boolean = false

    @Volatile
    private var inFlight: Boolean = false

    fun onBackground() {
        unlockedThisSession = false
    }

    fun isEnabled(context: Context): Boolean {
        return try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, false)
        } catch (_: Throwable) {
            false
        }
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_ENABLED, enabled)
                .apply()
            if (!enabled) {
                unlockedThisSession = true
                inFlight = false
            }
        } catch (_: Throwable) {
        }
    }

    fun getTimeoutSec(context: Context): Int {
        return try {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_TIMEOUT_SEC, 60)
            Math.max(0, Math.min(3600, raw))
        } catch (_: Throwable) {
            60
        }
    }

    fun setTimeoutSec(context: Context, timeoutSec: Int) {
        try {
            val clamped = Math.max(0, Math.min(3600, timeoutSec))
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_TIMEOUT_SEC, clamped)
                .apply()
        } catch (_: Throwable) {
        }
    }

    fun markUnlocked(context: Context) {
        unlockedThisSession = true
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_LAST_UNLOCK, System.currentTimeMillis())
                .apply()
        } catch (_: Throwable) {
        }
    }

    fun needsAuth(context: Context): Boolean {
        if (!isEnabled(context)) return false
        val timeoutMs = getTimeoutSec(context).toLong() * 1000L
        if (timeoutMs == 0L) return !unlockedThisSession
        return try {
            val last = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(KEY_LAST_UNLOCK, 0L)
            (System.currentTimeMillis() - last) >= timeoutMs
        } catch (_: Throwable) {
            true
        }
    }

    private fun dispatchResult(
        activity: Activity,
        main: Handler,
        callback: AuthCallback,
        ok: Boolean,
        reason: String
    ) {
        inFlight = false
        if (ok) markUnlocked(activity)
        main.post(object : Runnable {
            override fun run() {
                callback.onResult(ok, reason)
            }
        })
    }

    fun hasBiometricPermission(context: Context): Boolean {
        return try {
            if (Build.VERSION.SDK_INT < 28) return true
            context.checkSelfPermission("android.permission.USE_BIOMETRIC") ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
        } catch (_: Throwable) {
            false
        }
    }

    fun isDeviceSecure(context: Context): Boolean {
        return try {
            val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            km != null && km.isDeviceSecure
        } catch (_: Throwable) {
            false
        }
    }

    private fun tryKeyguardFallback(
        activity: Activity,
        main: Handler,
        title: String,
        subtitle: String,
        callback: AuthCallback
    ): Boolean {
        return try {
            val km = activity.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            if (km != null && km.isDeviceSecure) {
                @Suppress("DEPRECATION")
                val intent: Intent? = km.createConfirmDeviceCredentialIntent(title, subtitle)
                if (intent != null) {
                    activity.startActivityForResult(intent, 0x4243)
                    dispatchResult(activity, main, callback, true, "keyguard_launched")
                    return true
                }
            }
            false
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Triggers the platform BiometricPrompt (API 30+) or falls back to KeyguardManager
     * (including on SecurityException when USE_BIOMETRIC is unavailable on a stock manifest).
     * Callback is always invoked on the main thread.
     */
    fun prompt(activity: Activity, title: String, subtitle: String, callback: AuthCallback) {
        val main = Handler(Looper.getMainLooper())
        if (inFlight) {
            main.post(object : Runnable {
                override fun run() {
                    callback.onResult(false, "in_flight")
                }
            })
            return
        }
        inFlight = true
        try {
            if (Build.VERSION.SDK_INT >= 30 && hasBiometricPermission(activity)) {
                val builder = BiometricPrompt.Builder(activity)
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                val cancel = CancellationSignal()
                val executor = object : Executor {
                    override fun execute(command: Runnable) {
                        main.post(command)
                    }
                }
                builder.build().authenticate(
                    cancel,
                    executor,
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            dispatchResult(activity, main, callback, true, "authenticated")
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            val msg = if (errString != null) errString.toString() else "error_$errorCode"
                            dispatchResult(activity, main, callback, false, msg)
                        }

                        override fun onAuthenticationFailed() {
                            // Keep prompt open for retry
                        }
                    }
                )
                return
            }
            if (tryKeyguardFallback(activity, main, title, subtitle, callback)) return
            dispatchResult(activity, main, callback, true, "no_device_lock")
        } catch (se: SecurityException) {
            if (tryKeyguardFallback(activity, main, title, subtitle, callback)) return
            val msg = se.message ?: "missing_biometric_permission"
            dispatchResult(activity, main, callback, false, msg)
        } catch (t: Throwable) {
            val msg = t.message ?: "prompt_failed"
            dispatchResult(activity, main, callback, false, msg)
        }
    }
}
