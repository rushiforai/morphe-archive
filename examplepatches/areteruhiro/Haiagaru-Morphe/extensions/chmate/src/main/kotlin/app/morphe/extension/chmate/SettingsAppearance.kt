package app.morphe.extension.chmate

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent

/** The renderer is a device preference and uses the same settings values in both modes. */
object SettingsAppearance {
    private const val KEY = "renderer"
    private const val CHMATE = "chmate"
    private const val HAIAGARU = "haiagaru"
    private fun prefs(context: Context) = context.getSharedPreferences("haiagaru.settings.appearance", 0)
    private fun value(context: Context) = prefs(context).getString(KEY, null)

    @JvmStatic fun useChMate(context: Context) {
        prefs(context).edit().putString(KEY, CHMATE).apply()
    }

    @JvmStatic fun chosen(context: Context) = value(context) != null
    @JvmStatic fun usesHaiagaru(context: Context) = value(context) != CHMATE
    @JvmStatic fun categoryIds() = settingsGroups().map { it.source }.toTypedArray()
    @JvmStatic fun categoryLabels() = settingsGroups().map { it.ja }.toTypedArray()

    fun summary(context: Context) = if (usesHaiagaru(context)) "Haiagaru UI（初期）" else "ChMate UI"

    @JvmStatic
    fun choose(host: Activity, onSelected: Runnable) {
        val saved = value(host)
        val builder = HaiagaruDialog.Builder(host).setTitle("設定画面の表示方式")
            .setSingleChoiceItems(arrayOf("ChMate UI", "Haiagaru UI（初期）"),
                if (saved == CHMATE) 0 else 1) { dialog, index ->
                prefs(host).edit().putString(KEY, if (index == 0) CHMATE else HAIAGARU).apply()
                dialog.dismiss()
                onSelected.run()
            }
        builder.setNegativeButton(android.R.string.cancel, null).show()
    }

    @JvmStatic @JvmOverloads
    fun openHaiagaru(host: Activity, replacingNativeIndex: Boolean = false) {
        val intent = Intent(host, HaiagaruSettingsActivity::class.java)
        if (replacingNativeIndex) {
            val options = ActivityOptions.makeCustomAnimation(host, 0, 0)
            host.startActivity(intent, options.toBundle())
        } else host.startActivity(intent)
    }
}
