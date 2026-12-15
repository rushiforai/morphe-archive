package app.venus.accounts

import android.content.Context
import java.io.File

/**
 * Notifications from every account, while Discord is open (#152).
 *
 * NotificationClient.showNotification drops every push while Discord is in front (shouldDisplayNotification() is false),
 * because the account you're on gets its own in-app banners from the gateway. Your other saved accounts have no gateway
 * connection, so their pushes would be thrown away until you left Discord. The patched method hands its push to [enter]
 * as it starts, and passes Discord's answer through [display] before dropping one: a push for another saved account is
 * shown like it would be in the background. Pushes for the signed-in account stay in-app.
 *
 * Java/Android APIs only: the host's Kotlin helpers are obfuscated.
 */
object AccountNotifications {
    private const val PREFS = "venus-patches.json"
    private const val MAX_PREFS = 4 * 1024 * 1024
    /** Discord's NotificationCache: the account the app is signed in to, written by JS through setCurrentUser. */
    private const val CACHE = "DiscordNotificationClient"
    private const val CURRENT_USER = "CACHE_KEY_CURRENT_USER_ID"
    private const val RECEIVING_USER = "discord:Lcom/discord/notifications/api/NotificationData;->receivingUserId:Lcom/discord/primitives/UserId;"
    private const val SNOWFLAKE = "discord:Lcom/discord/primitives/UserId;->snowflake:J"

    // The settings file is read again only when it changed, so a burst of pushes costs one stat each.
    @Volatile private var stamp = Long.MIN_VALUE
    @Volatile private var allowed = false
    @Volatile private var every = false

    @Volatile private var receivingField: java.lang.reflect.Field? = null
    @Volatile private var snowflakeField: java.lang.reflect.Field? = null

    /** The push showNotification is handling on this thread, set as it starts; pushes arrive on several threads. */
    private val current = ThreadLocal<Array<Any?>>()

    /** Called first thing in showNotification, where the push and the Context are still in their parameter registers. */
    @JvmStatic
    fun enter(context: Context?, notification: Any?) {
        try { current.set(arrayOf(context, notification)) } catch (_: Throwable) {}
    }

    /**
     * Discord's answer to "show this push?" ([shown], false while Discord is in front) and the final one. While Discord
     * is in front, a push for another saved account is shown anyway. One call with no branch in the patched code: the
     * answer goes straight back into Discord's register. Any problem keeps Discord's own answer.
     */
    @JvmStatic
    fun display(shown: Boolean): Boolean {
        if (shown) return true
        try {
            val push = current.get() ?: return false
            val context = push[0] as? Context ?: return false
            val notification = push[1] ?: return false
            if (!turnedOn(context)) { log("push while Discord is open: kept in-app (While Discord is open is off)"); return false }
            val receiving = receivingId(notification)
            val signedIn = context.getSharedPreferences(CACHE, Context.MODE_PRIVATE).getString(CURRENT_USER, null)
            val other = receiving != null && signedIn != null && signedIn.length > 0 && signedIn != receiving
            // Ids shortened: enough to tell accounts apart in a shared log, not to identify anyone.
            log("push while Discord is open for ..." + tail(receiving) + ", signed in as ..." + tail(signedIn) +
                if (other) ": another account, shown" else ": the account you're on, kept in-app")
            return other
        } catch (_: Throwable) {
            return false
        }
    }

    /** One line in Discord's logcat, which Copy logs includes, so a report shows what happened to each push. */
    private fun log(text: String) {
        try { android.util.Log.i("VenusAccounts", text) } catch (_: Throwable) {}
    }

    /** The account a push was sent to, from NotificationData's receiving user id, or null. */
    private fun receivingId(notification: Any): String? {
        var field = receivingField
        if (field == null || field.declaringClass != notification.javaClass) {
            field = notification.javaClass.getDeclaredField(RECEIVING_USER)
            field!!.isAccessible = true
            receivingField = field
        }
        val user = field!!.get(notification) ?: return null
        var snowflake = snowflakeField
        if (snowflake == null || snowflake.declaringClass != user.javaClass) {
            snowflake = user.javaClass.getDeclaredField(SNOWFLAKE)
            snowflake!!.isAccessible = true
            snowflakeField = snowflake
        }
        return java.lang.Long.toString(snowflake!!.getLong(user))
    }

    private fun tail(id: String?): String = if (id == null || id.length == 0) "?" else (id as java.lang.String).substring(Math.max(0, id.length - 4))

    /** Account switcher, Notifications from every account and While Discord is open on, in the saved settings. */
    private fun turnedOn(context: Context): Boolean = refresh(context) && allowed

    /** Reads the saved settings again when the file changed; false when there's no file to read. */
    private fun refresh(context: Context): Boolean {
        val file = File(context.filesDir, PREFS)
        if (!file.isFile) return false
        val length = file.length()
        if (length > MAX_PREFS) return false
        val now = file.lastModified() * 31 + length
        if (now == stamp) return true
        val json = org.json.JSONObject(String(java.nio.file.Files.readAllBytes(file.toPath()), java.nio.charset.StandardCharsets.UTF_8))
        every = json.optBoolean("accountSwitcher", false) && json.optBoolean("accountSwitcherNotify", true)
        allowed = every && json.optBoolean("accountSwitcherNotifyOpen", true)
        stamp = now
        return true
    }
}
