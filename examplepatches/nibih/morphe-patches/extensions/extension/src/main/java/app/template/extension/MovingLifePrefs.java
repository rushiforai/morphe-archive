package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * Live on-device runtime preferences for the MovingLife Body Composition Companion:
 * - Theme (auto / light / dark / amoled) & Accent (teal / emerald / blue / coral / violet)
 * - Metric (kg, cm) vs. Imperial (lb, in, ft'in") formatting & conversion
 * - Clinical engine overrides (BMR formula, activity level, DEXA fat calibration offset)
 * - Active multi-user profile & per-user scoped manual tape measurements and custom goals
 * - Per-widget theme & opacity styles
 */
@SuppressWarnings("unused")
public class MovingLifePrefs {

    private static final String PREFS = "movinglife_v2_prefs";
    private static final String KEY_THEME = "rt_theme";
    private static final String KEY_ACCENT = "rt_accent";
    private static final String KEY_IMPERIAL = "rt_imperial";
    private static final String KEY_BMR_FORMULA = "rt_bmr_formula";
    private static final String KEY_ACTIVITY = "rt_activity";
    private static final String KEY_FAT_OFFSET = "rt_fat_offset";
    private static final String KEY_USER_ID = "rt_selected_user_id";

    private static final String KEY_TAPE_NECK = "tape_neck_cm";
    private static final String KEY_TAPE_WAIST = "tape_waist_cm";
    private static final String KEY_TAPE_HIP = "tape_hip_cm";
    private static final String KEY_TAPE_CHEST = "tape_chest_cm";
    private static final String KEY_TAPE_ARM = "tape_arm_cm";
    private static final String KEY_TAPE_THIGH = "tape_thigh_cm";

    private static final String KEY_GOAL_WEIGHT = "custom_goal_weight_kg";
    private static final String KEY_GOAL_FAT = "custom_goal_fat_pct";
    private static final String KEY_GOAL_END_SEC = "custom_goal_end_sec";
    private static final String KEY_GOAL_START_KG = "custom_goal_start_kg";
    private static final String KEY_GOAL_START_FAT = "custom_goal_start_fat_pct";
    private static final String KEY_GOAL_TYPE = "custom_goal_type";
    private static final String KEY_TREND_METRIC = "trend_metric";
    private static final String KEY_TREND_DAYS = "trend_days";

    private static final String PREFIX_W_THEME = "ml_w_theme_";
    private static final String PREFIX_W_OPACITY = "ml_w_opacity_";
    private static final String KEY_W_DEF_THEME = "ml_w_def_theme";
    private static final String KEY_W_DEF_OPACITY = "ml_w_def_opacity";

    private static volatile Context appCtx;

    public static void init(Context context) {
        if (context != null) {
            appCtx = context.getApplicationContext();
        }
    }

    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx.getApplicationContext() : appCtx;
        return c != null ? c.getSharedPreferences(PREFS, Context.MODE_PRIVATE) : null;
    }

    private static String activeUserSuffix(Context ctx) {
        String uid = getSelectedUserId(ctx);
        if (uid == null || uid.isEmpty()) {
            MovingLifeWidgetBridge.UserProfile active = MovingLifeWidgetBridge.getActiveProfile();
            if (active != null && active.userId != null && !active.userId.isEmpty()) {
                uid = active.userId;
            }
        }
        return (uid != null && !uid.isEmpty()) ? ("_" + uid) : "";
    }

    private static boolean allowLegacyGlobalFallback() {
        return MovingLifeWidgetBridge.getProfiles().size() <= 1;
    }

    // --- Theme & Accent ---

    public static String getThemeStyle(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            String v = p.getString(KEY_THEME, null);
            if (v != null && !v.isEmpty()) return normalizeTheme(v);
        }
        return normalizeTheme(MovingLifeThemeEngine.readThemeStyle());
    }

    public static String normalizeTheme(String raw) {
        if ("light".equals(raw) || "dark".equals(raw) || "amoled".equals(raw) || "auto".equals(raw)) {
            return raw;
        }
        if ("midnight".equals(raw) || "slate".equals(raw)) return "dark";
        return "auto";
    }

    public static void setThemeStyle(Context ctx, String style) {
        SharedPreferences p = prefs(ctx);
        if (p != null && style != null) p.edit().putString(KEY_THEME, normalizeTheme(style)).apply();
    }

    public static String getAccent(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            String v = p.getString(KEY_ACCENT, null);
            if (v != null && !v.isEmpty()) return normalizeAccent(v);
        }
        return normalizeAccent(MovingLifeThemeEngine.readAccent());
    }

    public static String normalizeAccent(String raw) {
        if ("emerald".equals(raw) || "blue".equals(raw) || "coral".equals(raw) || "violet".equals(raw) || "teal".equals(raw)) {
            return raw;
        }
        if ("gold".equals(raw)) return "coral";
        return "teal";
    }

    public static void setAccent(Context ctx, String accent) {
        SharedPreferences p = prefs(ctx);
        if (p != null && accent != null) p.edit().putString(KEY_ACCENT, normalizeAccent(accent)).apply();
    }

    // --- Units (Metric kg/cm vs. Imperial lb/in) ---

    public static boolean isImperial(Context ctx) {
        SharedPreferences p = prefs(ctx);
        return p != null && p.getBoolean(KEY_IMPERIAL, false);
    }

    public static void initUnitFromDbIfUnset(Context ctx, boolean imperial) {
        SharedPreferences p = prefs(ctx);
        if (p != null && !p.contains(KEY_IMPERIAL)) {
            p.edit().putBoolean(KEY_IMPERIAL, imperial).apply();
        }
    }

    public static void setImperial(Context ctx, boolean imperial) {
        SharedPreferences p = prefs(ctx);
        if (p != null) p.edit().putBoolean(KEY_IMPERIAL, imperial).apply();
    }

    public static float displayWeight(float kg, boolean imperial) {
        return imperial ? (kg * 2.2046226f) : kg;
    }

    public static String weightUnit(boolean imperial) {
        return imperial ? "lb" : "kg";
    }

    public static String formatWeight(float kg, boolean imperial) {
        return String.format(Locale.US, "%.1f %s", displayWeight(kg, imperial), weightUnit(imperial));
    }

    public static String formatWeightDelta(float deltaKg, boolean imperial) {
        float v = displayWeight(deltaKg, imperial);
        if (Math.abs(v) < 0.05f) return "0.0 " + weightUnit(imperial);
        return String.format(Locale.US, "%+.1f %s", v, weightUnit(imperial));
    }

    public static float displayLength(float cm, boolean imperial) {
        return imperial ? (cm / 2.54f) : cm;
    }

    public static float toCm(float displayVal, boolean imperial) {
        return imperial ? (displayVal * 2.54f) : displayVal;
    }

    public static String lengthUnit(boolean imperial) {
        return imperial ? "in" : "cm";
    }

    public static String formatLength(float cm, boolean imperial) {
        if (cm <= 0.1f) return "--";
        return String.format(Locale.US, "%.1f %s", displayLength(cm, imperial), lengthUnit(imperial));
    }

    public static String formatHeight(float cm, boolean imperial) {
        if (cm <= 50f) return "--";
        if (!imperial) return Math.round(cm) + " cm";
        int totalIn = Math.round(cm / 2.54f);
        int ft = totalIn / 12;
        int in = totalIn % 12;
        return ft + "'" + in + "\"";
    }

    // --- Calculation Engine Overrides ---

    public static String getBmrFormula(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            String v = p.getString(KEY_BMR_FORMULA, null);
            if (v != null && !v.isEmpty()) return v;
        }
        return MovingLifeAccuracyBridge.readBmrFormula();
    }

    public static void setBmrFormula(Context ctx, String formula) {
        SharedPreferences p = prefs(ctx);
        if (p != null && formula != null) p.edit().putString(KEY_BMR_FORMULA, formula).apply();
    }

    public static String getActivityLevel(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            String v = p.getString(KEY_ACTIVITY, null);
            if (v != null && !v.isEmpty()) return v;
        }
        return MovingLifeAccuracyBridge.readActivityLevel();
    }

    public static void setActivityLevel(Context ctx, String level) {
        SharedPreferences p = prefs(ctx);
        if (p != null && level != null) p.edit().putString(KEY_ACTIVITY, level).apply();
    }

    public static float getFatOffsetPct(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p != null && p.contains(KEY_FAT_OFFSET)) {
            return p.getFloat(KEY_FAT_OFFSET, 0f);
        }
        try {
            return Float.parseFloat(MovingLifeAccuracyBridge.readFatOffsetPct().trim());
        } catch (Throwable ignored) {
            return 0f;
        }
    }

    public static void setFatOffsetPct(Context ctx, float offsetPct) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            float clamped = Math.max(-6.0f, Math.min(6.0f, offsetPct));
            p.edit().putFloat(KEY_FAT_OFFSET, clamped).apply();
        }
    }

    // --- Active Multi-User Profile ---

    public static String getSelectedUserId(Context ctx) {
        SharedPreferences p = prefs(ctx);
        return p != null ? p.getString(KEY_USER_ID, null) : null;
    }

    public static void setSelectedUserId(Context ctx, String userId) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            if (userId == null) p.edit().remove(KEY_USER_ID).apply();
            else p.edit().putString(KEY_USER_ID, userId).apply();
        }
    }

    // --- Per-User Manual Tape Measurements (canonical cm) ---

    public static void saveManualTape(Context ctx, float neck, float waist, float hip, float chest, float arm, float thigh) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return;
        String sfx = activeUserSuffix(ctx);
        SharedPreferences.Editor ed = p.edit();
        if (neck > 0f) ed.putFloat(KEY_TAPE_NECK + sfx, neck);
        if (waist > 0f) ed.putFloat(KEY_TAPE_WAIST + sfx, waist);
        if (hip > 0f) ed.putFloat(KEY_TAPE_HIP + sfx, hip);
        if (chest > 0f) ed.putFloat(KEY_TAPE_CHEST + sfx, chest);
        if (arm > 0f) ed.putFloat(KEY_TAPE_ARM + sfx, arm);
        if (thigh > 0f) ed.putFloat(KEY_TAPE_THIGH + sfx, thigh);
        ed.apply();
    }

    public static float[] getManualTape(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return new float[]{0, 0, 0, 0, 0, 0};
        String sfx = activeUserSuffix(ctx);
        boolean fb = allowLegacyGlobalFallback();
        return new float[]{
                readScopedFloat(p, KEY_TAPE_NECK, sfx, fb),
                readScopedFloat(p, KEY_TAPE_WAIST, sfx, fb),
                readScopedFloat(p, KEY_TAPE_HIP, sfx, fb),
                readScopedFloat(p, KEY_TAPE_CHEST, sfx, fb),
                readScopedFloat(p, KEY_TAPE_ARM, sfx, fb),
                readScopedFloat(p, KEY_TAPE_THIGH, sfx, fb),
        };
    }

    // --- Per-User Custom Goal ---

    public static String getGoalType(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return "weight";
        String sfx = activeUserSuffix(ctx);
        String v = p.contains(KEY_GOAL_TYPE + sfx)
                ? p.getString(KEY_GOAL_TYPE + sfx, "weight")
                : (allowLegacyGlobalFallback() ? p.getString(KEY_GOAL_TYPE, "weight") : "weight");
        return "fat".equals(v) ? "fat" : "weight";
    }

    public static void setGoalType(Context ctx, String type) {
        SharedPreferences p = prefs(ctx);
        if (p != null && type != null) {
            p.edit().putString(KEY_GOAL_TYPE + activeUserSuffix(ctx), "fat".equals(type) ? "fat" : "weight").apply();
        }
    }

    public static void saveCustomGoal(Context ctx, float startKg, float targetKg, float targetFatPct, long endSec) {
        saveCustomGoal(ctx, startKg, targetKg, 0f, targetFatPct, endSec);
    }

    public static void saveCustomGoal(
            Context ctx, float startKg, float targetKg, float startFatPct, float targetFatPct, long endSec
    ) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return;
        String sfx = activeUserSuffix(ctx);
        SharedPreferences.Editor ed = p.edit()
                .putFloat(KEY_GOAL_START_KG + sfx, startKg)
                .putFloat(KEY_GOAL_WEIGHT + sfx, targetKg)
                .putFloat(KEY_GOAL_FAT + sfx, targetFatPct)
                .putLong(KEY_GOAL_END_SEC + sfx, endSec);
        if (startFatPct > 0f) ed.putFloat(KEY_GOAL_START_FAT + sfx, startFatPct);
        ed.apply();
    }

    public static void clearCustomGoal(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return;
        String sfx = activeUserSuffix(ctx);
        SharedPreferences.Editor ed = p.edit()
                .remove(KEY_GOAL_START_KG + sfx)
                .remove(KEY_GOAL_WEIGHT + sfx)
                .remove(KEY_GOAL_FAT + sfx)
                .remove(KEY_GOAL_END_SEC + sfx)
                .remove(KEY_GOAL_START_FAT + sfx)
                .remove(KEY_GOAL_TYPE + sfx);
        if (allowLegacyGlobalFallback()) {
            ed.remove(KEY_GOAL_START_KG).remove(KEY_GOAL_WEIGHT).remove(KEY_GOAL_FAT)
                    .remove(KEY_GOAL_END_SEC).remove(KEY_GOAL_START_FAT).remove(KEY_GOAL_TYPE);
        }
        ed.apply();
    }

    public static float getCustomGoalWeightKg(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return 0f;
        return readScopedFloat(p, KEY_GOAL_WEIGHT, activeUserSuffix(ctx), allowLegacyGlobalFallback());
    }

    public static float getCustomGoalStartKg(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return 0f;
        return readScopedFloat(p, KEY_GOAL_START_KG, activeUserSuffix(ctx), allowLegacyGlobalFallback());
    }

    public static float getCustomGoalFatPct(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return 0f;
        return readScopedFloat(p, KEY_GOAL_FAT, activeUserSuffix(ctx), allowLegacyGlobalFallback());
    }

    public static float getCustomGoalStartFatPct(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return 0f;
        return readScopedFloat(p, KEY_GOAL_START_FAT, activeUserSuffix(ctx), allowLegacyGlobalFallback());
    }

    public static long getCustomGoalEndSec(Context ctx) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return 0L;
        String sfx = activeUserSuffix(ctx);
        if (!sfx.isEmpty() && p.contains(KEY_GOAL_END_SEC + sfx)) {
            return p.getLong(KEY_GOAL_END_SEC + sfx, 0L);
        }
        return allowLegacyGlobalFallback() ? p.getLong(KEY_GOAL_END_SEC, 0L) : 0L;
    }

    // --- Saved Trends UI Selection ---

    public static int getTrendMetric(Context ctx) {
        SharedPreferences p = prefs(ctx);
        return p != null ? Math.max(0, Math.min(5, p.getInt(KEY_TREND_METRIC, 0))) : 0;
    }

    public static void setTrendMetric(Context ctx, int metric) {
        SharedPreferences p = prefs(ctx);
        if (p != null) p.edit().putInt(KEY_TREND_METRIC, Math.max(0, Math.min(5, metric))).apply();
    }

    public static int getTrendDays(Context ctx) {
        SharedPreferences p = prefs(ctx);
        int v = p != null ? p.getInt(KEY_TREND_DAYS, 30) : 30;
        return (v == 0 || v == 7 || v == 30 || v == 90) ? v : 30;
    }

    public static void setTrendDays(Context ctx, int days) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            int safe = (days == 0 || days == 7 || days == 30 || days == 90) ? days : 30;
            p.edit().putInt(KEY_TREND_DAYS, safe).apply();
        }
    }

    private static float readScopedFloat(SharedPreferences p, String base, String sfx, boolean legacyFallback) {
        if (!sfx.isEmpty() && p.contains(base + sfx)) {
            return p.getFloat(base + sfx, 0f);
        }
        return legacyFallback ? p.getFloat(base, 0f) : 0f;
    }

    // --- Per-Widget Theme & Opacity ---

    public static String getWidgetTheme(Context ctx, int appWidgetId) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            if (appWidgetId > 0) {
                String specific = p.getString(PREFIX_W_THEME + appWidgetId, null);
                if (specific != null && !specific.isEmpty()) return specific;
            }
            String def = p.getString(KEY_W_DEF_THEME, null);
            if (def != null && !def.isEmpty()) return def;
        }
        return "auto";
    }

    public static int getWidgetOpacity(Context ctx, int appWidgetId) {
        SharedPreferences p = prefs(ctx);
        if (p != null) {
            if (appWidgetId > 0 && p.contains(PREFIX_W_OPACITY + appWidgetId)) {
                return clampOpacity(p.getInt(PREFIX_W_OPACITY + appWidgetId, 100));
            }
            if (p.contains(KEY_W_DEF_OPACITY)) {
                return clampOpacity(p.getInt(KEY_W_DEF_OPACITY, 100));
            }
        }
        return "transparent".equals(getWidgetTheme(ctx, appWidgetId)) ? 0 : 100;
    }

    public static void saveWidgetStyle(Context ctx, int appWidgetId, String theme, int opacity, boolean applyAll) {
        SharedPreferences p = prefs(ctx);
        if (p == null) return;
        int op = clampOpacity(opacity);
        SharedPreferences.Editor ed = p.edit();
        if (applyAll || appWidgetId <= 0) {
            for (String k : p.getAll().keySet()) {
                if (k.startsWith(PREFIX_W_THEME) || k.startsWith(PREFIX_W_OPACITY)) ed.remove(k);
            }
            ed.putString(KEY_W_DEF_THEME, theme);
            ed.putInt(KEY_W_DEF_OPACITY, op);
        } else {
            ed.putString(PREFIX_W_THEME + appWidgetId, theme);
            ed.putInt(PREFIX_W_OPACITY + appWidgetId, op);
        }
        ed.apply();
    }

    public static void deleteWidgetStyle(Context ctx, int[] ids) {
        SharedPreferences p = prefs(ctx);
        if (p == null || ids == null) return;
        SharedPreferences.Editor ed = p.edit();
        for (int id : ids) {
            ed.remove(PREFIX_W_THEME + id);
            ed.remove(PREFIX_W_OPACITY + id);
        }
        ed.apply();
    }

    private static int clampOpacity(int op) {
        return Math.max(0, Math.min(100, op));
    }
}
