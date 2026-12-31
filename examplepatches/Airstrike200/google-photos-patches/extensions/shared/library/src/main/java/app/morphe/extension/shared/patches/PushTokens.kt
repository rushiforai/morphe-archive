package app.morphe.extension.shared.patches

import android.content.Context
import app.morphe.extension.shared.Logger

/**
 * A push token only works with the MicroG that issued it, but Firebase keeps using the cached one
 * for up to 7 days or until the app version changes. After MicroG is replaced (version 8 is a new
 * app next to version 7), Photos would get no notifications until then.
 * The problem is described in https://github.com/MorpheApp/morphe-patches/pull/7036.
 */
internal object PushTokens {
    // Firebase's own store: a preferences file with one "<subtype>|T|<sender>|*" entry per token.
    private const val FIREBASE_PREFS = "com.google.android.gms.appid"
    private const val TOKEN_MARK = "|T|"
    private const val MORPHE_PREFS = "morphe_microg"
    private const val KEY_INSTALL_TIME = "install_time"

    /** Drops the cached tokens once per MicroG install; Firebase then asks for new ones. */
    fun resetIfMicroGChanged(context: Context) {
        if (!GmsCoreSupportPatch.isPatchIncluded()) return
        val installed = installTime(context) ?: return
        val own = context.getSharedPreferences(MORPHE_PREFS, Context.MODE_PRIVATE)
        if (own.getLong(KEY_INSTALL_TIME, 0) == installed) return

        val firebase = context.getSharedPreferences(FIREBASE_PREFS, Context.MODE_PRIVATE)
        val tokens = tokenKeys(firebase.all.keys)
        if (tokens.isNotEmpty()) {
            val edit = firebase.edit()
            tokens.forEach { edit.remove(it) }
            if (!edit.commit()) return
        }
        own.edit().putLong(KEY_INSTALL_TIME, installed).apply()
        Logger.printInfo { "New MicroG install: dropped ${tokens.size} cached push token(s)" }
    }

    fun tokenKeys(keys: Set<String>): List<String> = keys.filter { TOKEN_MARK in it }

    // The install time stays the same when MicroG is updated, unlike the update time.
    @Suppress("DEPRECATION") // the flags overload is the only one before API 33
    private fun installTime(context: Context): Long? =
        runCatching {
                context.packageManager
                    .getPackageInfo(GmsCoreSupportPatch.gmsCorePackage(), 0)
                    .firstInstallTime
            }
            .getOrNull()
}
