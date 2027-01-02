package tw.pamogug.manager.detour

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.res.Resources
import tw.pamogug.manager.R
import tw.pamogug.core.Packages
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/** What Maps did about a route over roads a large motorcycle may not take. [seconds] and [metres] are against the route it left. */
data class Detour(val roads: List<String>, val how: How, val seconds: Int, val metres: Int) {
    enum class How(val word: String) { THROUGH("through"), OTHER("other"), NONE("none") }

    companion object {
        private val ROAD = Regex("(國道|台)[0-9]{1,2}[甲乙丙]?|高雄大中路高架")

        /** Null for what Maps would never send. */
        fun of(roads: String?, how: String?, seconds: Int?, metres: Int?): Detour? {
            val each = roads.orEmpty().split("、")
            if (each.size > 12 || !each.all(ROAD::matches)) return null
            val way = How.entries.firstOrNull { it.word == how } ?: return null
            if (seconds == null || metres == null || abs(seconds) > 86_400 || abs(metres) > 1_000_000) return null
            return Detour(each, way, seconds, metres)
        }
    }

    fun title(res: Resources): String = res.getString(if (how == How.NONE) R.string.detour_none_title else R.string.detour_title)

    fun text(res: Resources): String {
        val named = roads.joinToString(res.getString(R.string.detour_and))
        if (how == How.NONE) return res.getString(R.string.detour_none, named)
        return res.getString(if (how == How.THROUGH) R.string.detour_through else R.string.detour_other, named) + res.getString(R.string.detour_cost, longer(res), further(res))
    }

    private fun longer(res: Resources): String {
        val minutes = (seconds / 60.0).roundToInt()
        return if (minutes == 0) res.getString(R.string.detour_same_time)
        else res.getString(if (minutes > 0) R.string.detour_longer else R.string.detour_quicker, abs(minutes))
    }

    private fun further(res: Resources): String {
        val far = String.format(Locale.ROOT, "%.1f", abs(metres) / 1000.0)
        return if (far == "0.0") res.getString(R.string.detour_same_way)
        else res.getString(if (metres > 0) R.string.detour_further else R.string.detour_shorter, far)
    }
}

/** Says it in one notification, the newest in place of the last. Without the right to notify nothing is shown. */
object DetourNotification {
    const val CHANNEL = "detours"
    const val ID = 41

    fun show(context: Context, detour: Detour) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, context.getString(R.string.detour_channel), NotificationManager.IMPORTANCE_HIGH))
        val text = detour.text(context.resources)
        val maps = context.packageManager.getLaunchIntentForPackage(Packages.PATCHED_MAPS)
        manager.notify(
            ID,
            Notification.Builder(context, CHANNEL).setSmallIcon(R.drawable.ic_moto_large).setContentTitle(detour.title(context.resources))
                .setContentText(text).setStyle(Notification.BigTextStyle().bigText(text)).setAutoCancel(true)
                .setCategory(Notification.CATEGORY_NAVIGATION)
                .apply { if (maps != null) setContentIntent(PendingIntent.getActivity(context, 0, maps, PendingIntent.FLAG_IMMUTABLE)) }
                .build(),
        )
    }
}
