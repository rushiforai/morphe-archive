@file:JvmName("Accounts")

package app.antigravitypatch

import android.accounts.AccountManager
import android.accounts.AccountManagerCallback
import android.accounts.AccountManagerFuture
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

private const val MORPHE_VENDOR = "app.morphe"
private const val MORPHE_SERVICE = "$MORPHE_VENDOR.android.gms"
private const val LEGACY_VENDOR = "app.revanced"
private const val LEGACY_SERVICE = "$LEGACY_VENDOR.android.gms"

private val pending = AtomicReference<AccountManagerCallback<Bundle>?>()
@Volatile private var activeVendor: String = MORPHE_VENDOR
@Volatile private var mainHandler: Handler? = null

fun initialize(context: Context) {
    activeVendor = detectVendor(context) ?: MORPHE_VENDOR
    mainHandler = Handler(context.mainLooper)
}

internal fun available(context: Context): Boolean {
    activeVendor = detectVendor(context) ?: return false
    return true
}

private fun detectVendor(context: Context): String? = when {
    packageEnabled(context, MORPHE_SERVICE) -> MORPHE_VENDOR
    packageEnabled(context, LEGACY_SERVICE) -> LEGACY_VENDOR
    else -> null
}

private fun packageEnabled(context: Context, name: String): Boolean {
    return try {
        context.packageManager.getApplicationInfo(name, 0).enabled
    } catch (_: PackageManager.NameNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

internal fun microgAccountType(): String = activeVendor
internal fun microgServicePackage(): String = activeVendor + ".android.gms"
internal fun isLegacyMicrog(): Boolean = LEGACY_VENDOR.equals(activeVendor)

// Kotlin 標準ライブラリを参照せず、パッチ側で選別した定数の接頭辞だけを置換する。
@Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
fun rewriteGmsString(value: String?): String? {
    if (value == null) return null
    val vendor = activeVendor
    val text = value as java.lang.String
    if (text.startsWith("com.google")) return vendor + text.substring("com.google".length)
    if (text.startsWith("content://com.google")) {
        return "content://" + vendor + text.substring("content://com.google".length)
    }
    return value
}

fun choose(parent: Activity?, callback: AccountManagerCallback<Bundle>?) {
    if (parent == null || parent.isFinishing || parent.isDestroyed) return
    if (mainHandler == null) initialize(parent)
    pending.set(callback)
    try {
        parent.startActivity(Intent(parent, Picker::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP))
    } catch (_: ActivityNotFoundException) {
        pending.compareAndSet(callback, null)
    } catch (_: SecurityException) {
        pending.compareAndSet(callback, null)
    }
}

internal fun clearPendingCallback() {
    pending.set(null)
}

/** アカウントの選択結果を、元の追加処理が受け取る形式で一度だけ返す。 */
internal fun deliverChoice(accountName: String, accountType: String) {
    val callback = pending.getAndSet(null) ?: return
    val result = Bundle()
    result.putString(AccountManager.KEY_ACCOUNT_NAME, accountName)
    result.putString(AccountManager.KEY_ACCOUNT_TYPE, accountType)
    mainHandler?.post(Runnable { callback.run(`Accounts$CompletedChoice`(result)) })
}

private class `Accounts$CompletedChoice`(private val result: Bundle) : AccountManagerFuture<Bundle> {
    override fun cancel(mayInterruptIfRunning: Boolean) = false
    override fun isCancelled() = false
    override fun isDone() = true
    override fun getResult() = result
    override fun getResult(timeout: Long, unit: TimeUnit?) = result
}
