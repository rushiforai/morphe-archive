package com.sarp.tiktokliquidglass

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Centralized SharedPreferences configuration store for MergenV1.
 * All toggles default cleanly and enforce Seçenek B via [isModEffectivelyActive].
 */
object MergenPrefs {

    private const val PREFS_NAME = "mergenv1_prefs"

    // Live Faz 0 keys
    const val KEY_MASTER_ENABLED = "master_enabled"
    const val KEY_LIQUID_GLASS_BAR = "liquid_glass_bar"
    const val KEY_EDGE_TO_EDGE_VIDEO = "edge_to_edge_video"
    const val KEY_LIFT_CAPTIONS = "lift_captions"
    const val KEY_HAPTICS_ENABLED = "haptics_enabled"

    // Reserved Faz 1-3 keys
    const val KEY_MORPHING_BAR = "morphing_bar"
    const val KEY_DYNAMIC_PILL = "dynamic_pill"
    const val KEY_DYNAMIC_PILL_X = "dynamic_pill_x"
    const val KEY_DYNAMIC_PILL_Y = "dynamic_pill_y"
    const val KEY_PEEK_SHEETS = "peek_sheets"
    const val KEY_PROFILE_PEEK = "profile_peek"
    const val KEY_EDGE_CONTROL_PANEL = "edge_control_panel"
    const val KEY_UI_STYLE = "ui_style"
    const val KEY_CAMERA_CALIBRATED = "camera_calibrated"
    const val KEY_CAMERA_X_FRAC = "camera_x_frac"
    const val KEY_CAMERA_Y_DP = "camera_y_dp"
    const val KEY_CAMERA_SIZE_DP = "camera_size_dp"
    const val KEY_GESTURE_SENSITIVITY = "gesture_sensitivity"
    const val KEY_GLASS_LENS_EFFECT = "glass_lens_effect"
    const val KEY_NUDGE_REMINDER = "nudge_reminder"
    const val KEY_RADIAL_MENU = "radial_menu"
    const val KEY_KINETIC_SEEKBAR = "kinetic_seekbar"
    const val KEY_CIRCULAR_PROGRESS = "circular_progress"
    const val KEY_AUTO_SCROLL = "auto_scroll"
    const val KEY_TRANSITION_STYLE = "transition_style"
    const val KEY_DANMAKU = "danmaku"
    const val KEY_DANMAKU_DENSITY = "danmaku_density"
    const val KEY_ANIMATION_PROFILE = "animation_profile"
    const val KEY_WELCOME_SEEN = "welcome_seen"
    const val KEY_LANGUAGE_OVERRIDE = "language_override"
    const val KEY_RADIAL_SLOTS = "radial_slots"
    const val KEY_CLOUD_UPDATED_AT = "cloud_updated_at"
    const val KEY_LAST_PRESET_CODE = "last_preset_code"

    val DEFAULT_RADIAL_SLOTS: List<String> = listOf(
        "SAVE",
        "SHARE",
        "AUTO_SCROLL",
        "NOT_INTERESTED",
        "CLEAN_SCREEN",
        "SPEED_AND_MENU"
    )
    private val VALID_RADIAL_SET: Set<String> = DEFAULT_RADIAL_SLOTS.toSet()

    private val mainHandler = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArrayList<() -> Unit>()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isMasterEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_MASTER_ENABLED, true)

    fun setMasterEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_MASTER_ENABLED, value).apply()
        notifyChanged()
    }

    fun isLiquidGlassBarEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LIQUID_GLASS_BAR, true)

    fun setLiquidGlassBarEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_LIQUID_GLASS_BAR, value).apply()
        notifyChanged()
    }

    fun isEdgeToEdgeVideoEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_EDGE_TO_EDGE_VIDEO, true)

    fun setEdgeToEdgeVideoEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_EDGE_TO_EDGE_VIDEO, value).apply()
        notifyChanged()
    }

    fun isLiftFeedCaptionsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LIFT_CAPTIONS, true)

    fun setLiftFeedCaptionsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_LIFT_CAPTIONS, value).apply()
        notifyChanged()
    }

    fun isHapticsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_HAPTICS_ENABLED, true)

    fun setHapticsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_HAPTICS_ENABLED, value).apply()
        notifyChanged()
    }

    // Faz 1: Katmanlı Cam Arayüz
    fun isMorphingBarEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_MORPHING_BAR, true)

    fun setMorphingBarEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_MORPHING_BAR, value).apply()
        notifyChanged()
    }

    fun isDynamicPillEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DYNAMIC_PILL, true)

    fun setDynamicPillEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_DYNAMIC_PILL, value).apply()
        notifyChanged()
    }

    fun getDynamicPillOffsetX(context: Context): Float =
        prefs(context).getFloat(KEY_DYNAMIC_PILL_X, 0f)

    fun setDynamicPillOffsetX(context: Context, value: Float) {
        prefs(context).edit().putFloat(KEY_DYNAMIC_PILL_X, value).apply()
        notifyChanged()
    }

    fun getDynamicPillOffsetY(context: Context): Float =
        prefs(context).getFloat(KEY_DYNAMIC_PILL_Y, 0f)

    fun setDynamicPillOffsetY(context: Context, value: Float) {
        prefs(context).edit().putFloat(KEY_DYNAMIC_PILL_Y, value).apply()
        notifyChanged()
    }

    fun setDynamicPillOffsets(context: Context, offsetX: Float, offsetY: Float) {
        prefs(context).edit()
            .putFloat(KEY_DYNAMIC_PILL_X, offsetX)
            .putFloat(KEY_DYNAMIC_PILL_Y, offsetY)
            .apply()
        notifyChanged()
    }

    fun isPeekSheetsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PEEK_SHEETS, true)

    fun setPeekSheetsEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_PEEK_SHEETS, value).apply()
        notifyChanged()
    }

    fun isProfilePeekEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PROFILE_PEEK, true)

    fun setProfilePeekEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_PROFILE_PEEK, value).apply()
        notifyChanged()
    }

    fun isEdgeControlPanelEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_EDGE_CONTROL_PANEL, true)

    fun setEdgeControlPanelEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_EDGE_CONTROL_PANEL, value).apply()
        notifyChanged()
    }

    fun isAutoScrollEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_AUTO_SCROLL, false)

    fun setAutoScrollEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_AUTO_SCROLL, value).apply()
        notifyChanged()
    }

    fun isKyant0Style(context: Context): Boolean =
        prefs(context).getString(KEY_UI_STYLE, "mergen") == "kyant0"

    fun setKyant0Style(context: Context, kyant0: Boolean) {
        prefs(context).edit().putString(KEY_UI_STYLE, if (kyant0) "kyant0" else "mergen").apply()
        notifyChanged()
    }

    fun isCameraCalibrated(context: Context): Boolean =
        prefs(context).getBoolean(KEY_CAMERA_CALIBRATED, false)

    fun setCameraCalibrated(context: Context, calibrated: Boolean) {
        prefs(context).edit().putBoolean(KEY_CAMERA_CALIBRATED, calibrated).apply()
    }

    fun getCameraXFraction(context: Context): Float =
        prefs(context).getFloat(KEY_CAMERA_X_FRAC, 0.5f).coerceIn(0.06f, 0.94f)

    fun getCameraYDp(context: Context): Float =
        prefs(context).getFloat(KEY_CAMERA_Y_DP, 12f).coerceIn(0f, 90f)

    fun getCameraSizeDp(context: Context): Float =
        prefs(context).getFloat(KEY_CAMERA_SIZE_DP, 24f).coerceIn(14f, 44f)

    fun setCameraGeometry(context: Context, xFrac: Float, yDp: Float, sizeDp: Float) {
        prefs(context).edit()
            .putBoolean(KEY_CAMERA_CALIBRATED, true)
            .putFloat(KEY_CAMERA_X_FRAC, xFrac.coerceIn(0.06f, 0.94f))
            .putFloat(KEY_CAMERA_Y_DP, yDp.coerceIn(0f, 90f))
            .putFloat(KEY_CAMERA_SIZE_DP, sizeDp.coerceIn(14f, 44f))
            .apply()
        notifyChanged()
    }

    /** 0 = Düşük, 1 = Orta, 2 = Yüksek */
    fun getGestureSensitivity(context: Context): Int =
        prefs(context).getInt(KEY_GESTURE_SENSITIVITY, 1).coerceIn(0, 2)

    fun setGestureSensitivity(context: Context, level: Int) {
        prefs(context).edit().putInt(KEY_GESTURE_SENSITIVITY, level.coerceIn(0, 2)).apply()
        notifyChanged()
    }

    fun getGestureThresholdScale(context: Context): Float = when (getGestureSensitivity(context)) {
        0 -> 1.30f
        2 -> 0.72f
        else -> 1.0f
    }

    fun isGlassLensEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_GLASS_LENS_EFFECT, true)

    fun setGlassLensEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_GLASS_LENS_EFFECT, value).apply()
        notifyChanged()
    }

    fun isNudgeReminderEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_NUDGE_REMINDER, true)

    fun setNudgeReminderEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_NUDGE_REMINDER, value).apply()
        notifyChanged()
    }

    // Faz 2 (Birleşik Final): Kinetik Etkileşim & Medya Deneyimi
    fun isRadialMenuEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_RADIAL_MENU, true)

    fun setRadialMenuEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_RADIAL_MENU, value).apply()
        notifyChanged()
    }

    fun isKineticSeekbarEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_KINETIC_SEEKBAR, true)

    fun setKineticSeekbarEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_KINETIC_SEEKBAR, value).apply()
        notifyChanged()
    }

    fun isCircularProgressEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_CIRCULAR_PROGRESS, true)

    fun setCircularProgressEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_CIRCULAR_PROGRESS, value).apply()
        notifyChanged()
    }

    fun getTransitionStyle(context: Context): String {
        val v = prefs(context).getString(KEY_TRANSITION_STYLE, "depth") ?: "depth"
        return when (v) {
            "none", "depth", "stack", "cinematic" -> v
            else -> "depth"
        }
    }

    fun setTransitionStyle(context: Context, style: String) {
        val clean = when (style) {
            "none", "depth", "stack", "cinematic" -> style
            else -> "depth"
        }
        prefs(context).edit().putString(KEY_TRANSITION_STYLE, clean).apply()
        notifyChanged()
    }

    fun isDanmakuEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DANMAKU, false)

    fun setDanmakuEnabled(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_DANMAKU, value).apply()
        notifyChanged()
    }

    /** 0 = Az, 1 = Orta, 2 = Yoğun */
    fun getDanmakuDensity(context: Context): Int =
        prefs(context).getInt(KEY_DANMAKU_DENSITY, 1).coerceIn(0, 2)

    fun setDanmakuDensity(context: Context, level: Int) {
        prefs(context).edit().putInt(KEY_DANMAKU_DENSITY, level.coerceIn(0, 2)).apply()
        notifyChanged()
    }

    /** 0 = Akıcı (Fluid), 1 = Keskin (Snappy), 2 = Azaltılmış (Reduced) */
    fun getAnimationProfile(context: Context): Int =
        prefs(context).getInt(KEY_ANIMATION_PROFILE, 0).coerceIn(0, 2)

    fun setAnimationProfile(context: Context, profile: Int) {
        prefs(context).edit().putInt(KEY_ANIMATION_PROFILE, profile.coerceIn(0, 2)).apply()
        notifyChanged()
    }

    fun hasSeenWelcome(context: Context): Boolean =
        prefs(context).getBoolean(KEY_WELCOME_SEEN, false)

    fun setWelcomeSeen(context: Context, seen: Boolean) {
        prefs(context).edit().putBoolean(KEY_WELCOME_SEEN, seen).apply()
    }

    /** 0 = Auto (EN default / TR in Turkey), 1 = English, 2 = Turkish */
    fun getLanguageOverride(context: Context): Int =
        prefs(context).getInt(KEY_LANGUAGE_OVERRIDE, 0).coerceIn(0, 2)

    fun setLanguageOverride(context: Context, mode: Int) {
        prefs(context).edit().putInt(KEY_LANGUAGE_OVERRIDE, mode.coerceIn(0, 2)).apply()
        notifyChanged()
    }

    fun getRadialSlots(context: Context): List<String> {
        val raw = prefs(context).getString(KEY_RADIAL_SLOTS, null) ?: return DEFAULT_RADIAL_SLOTS
        return try {
            val arr = JSONArray(raw)
            val parsed = ArrayList<String>(6)
            for (i in 0 until 6) {
                val cand = arr.optString(i, "")
                parsed.add(if (VALID_RADIAL_SET.contains(cand)) cand else DEFAULT_RADIAL_SLOTS[i])
            }
            parsed
        } catch (_: Throwable) {
            DEFAULT_RADIAL_SLOTS
        }
    }

    fun setRadialSlots(context: Context, slots: List<String>) {
        val normalized = JSONArray()
        for (i in 0 until 6) {
            val cand = slots.getOrNull(i).orEmpty()
            normalized.put(if (VALID_RADIAL_SET.contains(cand)) cand else DEFAULT_RADIAL_SLOTS[i])
        }
        prefs(context).edit().putString(KEY_RADIAL_SLOTS, normalized.toString()).apply()
        notifyChanged()
    }

    fun getCloudUpdatedAt(context: Context): String =
        prefs(context).getString(KEY_CLOUD_UPDATED_AT, "") ?: ""

    fun setCloudUpdatedAt(context: Context, iso: String) {
        prefs(context).edit().putString(KEY_CLOUD_UPDATED_AT, iso.trim()).apply()
    }

    fun getLastPresetCode(context: Context): String =
        prefs(context).getString(KEY_LAST_PRESET_CODE, "") ?: ""

    fun setLastPresetCode(context: Context, code: String) {
        prefs(context).edit().putString(KEY_LAST_PRESET_CODE, code.trim().uppercase()).apply()
    }

    fun exportConfigJson(context: Context): JSONObject {
        val slotsArr = JSONArray()
        for (slot in getRadialSlots(context)) {
            slotsArr.put(slot)
        }
        return JSONObject().apply {
            put("schemaVersion", 2)
            put("updatedAt", Instant.now().toString())
            put("masterEnabled", isMasterEnabled(context))
            put("uiStyle", if (isKyant0Style(context)) "kyant0" else "mergen")
            put("animationProfile", getAnimationProfile(context))
            put("languageOverride", getLanguageOverride(context))
            put("transitionStyle", getTransitionStyle(context))
            put("liquidGlassBar", isLiquidGlassBarEnabled(context))
            put("edgeToEdgeVideo", isEdgeToEdgeVideoEnabled(context))
            put("liftCaptions", isLiftFeedCaptionsEnabled(context))
            put("hapticsEnabled", isHapticsEnabled(context))
            put("morphingBar", isMorphingBarEnabled(context))
            put("dynamicPill", isDynamicPillEnabled(context))
            put("peekSheets", isPeekSheetsEnabled(context))
            put("profilePeek", isProfilePeekEnabled(context))
            put("edgeControlPanel", isEdgeControlPanelEnabled(context))
            put("glassLensEffect", isGlassLensEnabled(context))
            put("nudgeReminder", isNudgeReminderEnabled(context))
            put("radialMenu", isRadialMenuEnabled(context))
            put("kineticSeekbar", isKineticSeekbarEnabled(context))
            put("circularProgress", isCircularProgressEnabled(context))
            put("autoScroll", isAutoScrollEnabled(context))
            put("danmaku", isDanmakuEnabled(context))
            put("danmakuDensity", getDanmakuDensity(context))
            put("gestureSensitivity", getGestureSensitivity(context))
            put("cameraCalibrated", isCameraCalibrated(context))
            put("cameraXFrac", getCameraXFraction(context).toDouble())
            put("cameraYDp", getCameraYDp(context).toDouble())
            put("cameraSizeDp", getCameraSizeDp(context).toDouble())
            put("dynamicPillX", getDynamicPillOffsetX(context).toDouble())
            put("dynamicPillY", getDynamicPillOffsetY(context).toDouble())
            put("radialSlots", slotsArr)
        }
    }

    fun applyConfigJson(context: Context, obj: JSONObject, notify: Boolean = true) {
        val ed = prefs(context).edit()
        if (obj.has("masterEnabled")) ed.putBoolean(KEY_MASTER_ENABLED, obj.optBoolean("masterEnabled", true))
        val uiStyle = obj.optString("uiStyle", if (isKyant0Style(context)) "kyant0" else "mergen")
        ed.putString(KEY_UI_STYLE, if (uiStyle == "kyant0") "kyant0" else "mergen")
        if (obj.has("animationProfile")) ed.putInt(KEY_ANIMATION_PROFILE, obj.optInt("animationProfile", 0).coerceIn(0, 2))
        if (obj.has("languageOverride")) ed.putInt(KEY_LANGUAGE_OVERRIDE, obj.optInt("languageOverride", 0).coerceIn(0, 2))
        if (obj.has("transitionStyle")) {
            val cleanTs = when (obj.optString("transitionStyle", "depth")) {
                "none", "depth", "stack", "cinematic" -> obj.optString("transitionStyle")
                else -> "depth"
            }
            ed.putString(KEY_TRANSITION_STYLE, cleanTs)
        }
        if (obj.has("liquidGlassBar")) ed.putBoolean(KEY_LIQUID_GLASS_BAR, obj.optBoolean("liquidGlassBar", true))
        if (obj.has("edgeToEdgeVideo")) ed.putBoolean(KEY_EDGE_TO_EDGE_VIDEO, obj.optBoolean("edgeToEdgeVideo", true))
        if (obj.has("liftCaptions")) ed.putBoolean(KEY_LIFT_CAPTIONS, obj.optBoolean("liftCaptions", true))
        if (obj.has("hapticsEnabled")) ed.putBoolean(KEY_HAPTICS_ENABLED, obj.optBoolean("hapticsEnabled", true))
        if (obj.has("morphingBar")) ed.putBoolean(KEY_MORPHING_BAR, obj.optBoolean("morphingBar", true))
        if (obj.has("dynamicPill")) ed.putBoolean(KEY_DYNAMIC_PILL, obj.optBoolean("dynamicPill", true))
        if (obj.has("peekSheets")) ed.putBoolean(KEY_PEEK_SHEETS, obj.optBoolean("peekSheets", true))
        if (obj.has("profilePeek")) ed.putBoolean(KEY_PROFILE_PEEK, obj.optBoolean("profilePeek", true))
        if (obj.has("edgeControlPanel")) ed.putBoolean(KEY_EDGE_CONTROL_PANEL, obj.optBoolean("edgeControlPanel", true))
        if (obj.has("glassLensEffect")) ed.putBoolean(KEY_GLASS_LENS_EFFECT, obj.optBoolean("glassLensEffect", true))
        if (obj.has("nudgeReminder")) ed.putBoolean(KEY_NUDGE_REMINDER, obj.optBoolean("nudgeReminder", true))
        if (obj.has("radialMenu")) ed.putBoolean(KEY_RADIAL_MENU, obj.optBoolean("radialMenu", true))
        if (obj.has("kineticSeekbar")) ed.putBoolean(KEY_KINETIC_SEEKBAR, obj.optBoolean("kineticSeekbar", true))
        if (obj.has("circularProgress")) ed.putBoolean(KEY_CIRCULAR_PROGRESS, obj.optBoolean("circularProgress", true))
        if (obj.has("autoScroll")) ed.putBoolean(KEY_AUTO_SCROLL, obj.optBoolean("autoScroll", false))
        if (obj.has("danmaku")) ed.putBoolean(KEY_DANMAKU, obj.optBoolean("danmaku", false))
        if (obj.has("danmakuDensity")) ed.putInt(KEY_DANMAKU_DENSITY, obj.optInt("danmakuDensity", 1).coerceIn(0, 2))
        if (obj.has("gestureSensitivity")) ed.putInt(KEY_GESTURE_SENSITIVITY, obj.optInt("gestureSensitivity", 1).coerceIn(0, 2))
        if (obj.has("cameraCalibrated")) ed.putBoolean(KEY_CAMERA_CALIBRATED, obj.optBoolean("cameraCalibrated", false))
        if (obj.has("cameraXFrac")) ed.putFloat(KEY_CAMERA_X_FRAC, obj.optDouble("cameraXFrac", 0.5).toFloat().coerceIn(0.06f, 0.94f))
        if (obj.has("cameraYDp")) ed.putFloat(KEY_CAMERA_Y_DP, obj.optDouble("cameraYDp", 12.0).toFloat().coerceIn(0f, 90f))
        if (obj.has("cameraSizeDp")) ed.putFloat(KEY_CAMERA_SIZE_DP, obj.optDouble("cameraSizeDp", 24.0).toFloat().coerceIn(14f, 44f))
        if (obj.has("dynamicPillX")) ed.putFloat(KEY_DYNAMIC_PILL_X, obj.optDouble("dynamicPillX", 0.0).toFloat().coerceIn(-200f, 200f))
        if (obj.has("dynamicPillY")) ed.putFloat(KEY_DYNAMIC_PILL_Y, obj.optDouble("dynamicPillY", 0.0).toFloat().coerceIn(-200f, 200f))

        val rawSlots = obj.optJSONArray("radialSlots")
        if (rawSlots != null && rawSlots.length() > 0) {
            val cleanSlots = JSONArray()
            for (i in 0 until 6) {
                val cand = rawSlots.optString(i, "")
                cleanSlots.put(if (VALID_RADIAL_SET.contains(cand)) cand else DEFAULT_RADIAL_SLOTS[i])
            }
            ed.putString(KEY_RADIAL_SLOTS, cleanSlots.toString())
        }
        ed.apply()
        if (notify) notifyChanged()
    }

    fun getBoolean(context: Context, key: String, default: Boolean = false): Boolean =
        prefs(context).getBoolean(key, default)

    fun getFloat(context: Context, key: String, default: Float = 0f): Float =
        prefs(context).getFloat(key, default)

    fun getString(context: Context, key: String, default: String = "none"): String =
        prefs(context).getString(key, default) ?: default

    /**
     * Master gate: MergenV1 works immediately without requiring MergenCore authentication.
     */
    fun isModEffectivelyActive(context: Context): Boolean = isMasterEnabled(context)

    fun addListener(listener: () -> Unit) {
        listeners.addIfAbsent(listener)
    }

    fun removeListener(listener: () -> Unit) {
        listeners.remove(listener)
    }

    fun notifyChanged() {
        val dispatch = Runnable {
            for (listener in listeners) {
                try {
                    listener()
                } catch (_: Throwable) {
                }
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            dispatch.run()
        } else {
            mainHandler.post(dispatch)
        }
    }
}
