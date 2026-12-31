package io.github.kvmy666.gboardplus.extension

import android.content.Context
import android.content.SharedPreferences

/**
 * In-process preference access for the static build.
 *
 * The static extension runs inside Gboard's process, so it reads and writes Gboard's own
 * `prefs` SharedPreferences directly. There is no provider, receiver, root publish or
 * `Settings.Global` mirror here: those existed only to bridge the external app and the hook.
 *
 * The default table is copied key-for-key, type-for-type from the module's
 * `GbpPrefs.ensureDefaults`; [ensureDefaults] keeps the same early return, so an existing
 * install is never rewritten by this port.
 */
object GbpPrefs {
    private const val PREF_FILE = "prefs"
    private const val KEY_ENABLED = "keyboard_enhancer_enabled"

    /** The 27 first-run defaults, in the module's declaration order. */
    private val DEFAULTS: Map<String, Any> = linkedMapOf(
        KEY_ENABLED to true,
        "toolbar_height_multiplier" to "1.0",
        "toolbar_button_multiplier" to "1.0",
        "toolbar_use_icons" to false,
        "shortcut_text_1" to "",
        "shortcut_text_2" to "",
        "clipboard_max_entries" to "500",
        "btn_clipboard_enabled" to true,
        "btn_paste_enabled" to true,
        "btn_selectall_enabled" to true,
        "btn_cursor_enabled" to false,
        "btn_shortcut_enabled" to true,
        "btn_trackpad_enabled" to true,
        "btn_selectmode_enabled" to true,
        "trackpad_haptics_enabled" to true,
        "trackpad_sensitivity" to "1.0",
        "clip_full_text_enabled" to true,
        "clip_images_enabled" to false,
        "clip_img_max_entries" to "50",
        "clip_img_max_mb" to "100",
        "shot_capture_enabled" to false,
        "shot_to_clipboard_enabled" to false,
        "undo_enabled" to true,
        "undo_button_enabled" to true,
        "shake_undo_enabled" to true,
        "shake_sensitivity" to "1.0",
        "vibration_strength" to "100",
    )

    @JvmStatic
    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)

    /** Write the first-run defaults only when the install has never been seeded. */
    @JvmStatic
    fun ensureDefaults(context: Context) {
        val prefs = prefs(context)
        if (prefs.contains(KEY_ENABLED)) return

        val editor = prefs.edit()
        for ((key, value) in DEFAULTS) {
            when (value) {
                is Boolean -> editor.putBoolean(key, value)
                is String -> editor.putString(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                else -> editor.putString(key, value.toString())
            }
        }
        editor.apply()
    }

    /** A snapshot of the defaults, for tests and for components that mirror the table. */
    @JvmStatic
    fun defaults(): Map<String, Any> = DEFAULTS.toMap()

    /** The default for [key], or null when the key is not in the table. */
    @JvmStatic
    fun defaultValue(key: String): Any? = DEFAULTS[key]

    /**
     * Read [key] as a boolean. Accepts a real [Boolean] and the legacy `"1"`/`"0"` strings the
     * module published, plus `"true"`/`"false"`. A missing key falls back to the table.
     */
    @JvmStatic
    fun bool(context: Context, key: String): Boolean {
        val value = read(context, key) ?: DEFAULTS[key]
        return when (value) {
            is Boolean -> value
            is String -> when {
                value == "1" || value.equals("true", ignoreCase = true) -> true
                value == "0" || value.equals("false", ignoreCase = true) -> false
                else -> DEFAULTS[key] as? Boolean ?: false
            }
            is Number -> value.toInt() != 0
            else -> false
        }
    }

    @JvmStatic
    fun int(context: Context, key: String): Int {
        val value = read(context, key) ?: DEFAULTS[key]
        return when (value) {
            is Number -> value.toInt()
            is String -> value.toIntOrNull() ?: 0
            else -> 0
        }
    }

    @JvmStatic
    fun float(context: Context, key: String): Float {
        val value = read(context, key) ?: DEFAULTS[key]
        return when (value) {
            is Number -> value.toFloat()
            is String -> value.toFloatOrNull() ?: 0f
            else -> 0f
        }
    }

    @JvmStatic
    fun string(context: Context, key: String): String {
        val value = read(context, key) ?: DEFAULTS[key]
        return value?.toString() ?: ""
    }

    @JvmStatic
    fun setBool(context: Context, key: String, value: Boolean) {
        prefs(context).edit().putBoolean(key, value).apply()
    }

    @JvmStatic
    fun setString(context: Context, key: String, value: String) {
        prefs(context).edit().putString(key, value).apply()
    }

    @JvmStatic
    fun all(context: Context): Map<String, Any?> =
        @Suppress("UNCHECKED_CAST")
        (prefs(context).all as Map<String, Any?>)

    private fun read(context: Context, key: String): Any? = prefs(context).all[key]
}
