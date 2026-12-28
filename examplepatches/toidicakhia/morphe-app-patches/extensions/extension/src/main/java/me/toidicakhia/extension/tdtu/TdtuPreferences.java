package me.toidicakhia.extension.tdtu;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.shared.settings.BoolSetting;
import me.toidicakhia.extension.shared.settings.ChoiceSetting;
import me.toidicakhia.extension.shared.settings.PrefsProvider;
import me.toidicakhia.extension.shared.settings.StringSetting;

/**
 * Runtime preference layer for TDTU Student patches.
 * Layers user overrides stored under {@code pref_*} keys on top of build-time patch defaults,
 * sharing {@code tdtu_patches_prefs} without disturbing non-{@code pref_*} cache entries.
 */
@SuppressWarnings("unused")
public final class TdtuPreferences {

    public static final String PREFERENCES_NAME = "tdtu_patches_prefs";
    public static final String PREF_KEY_PREFIX = "pref_";
    private static final String FLUSH_MARKER_KEY = "_flush_marker";

    public static final PrefsProvider PROVIDER = new PrefsProvider() {
        @Override
        public SharedPreferences read() {
            return get();
        }

        @Override
        public SharedPreferences write(Context context) {
            return getForWrite(context);
        }
    };

    public static final BoolSetting KEEP_SCREEN_ON =
            new BoolSetting("pref_keep_screen_on", false, PROVIDER);
    public static final BoolSetting DISABLE_UPDATE_PROMPTS =
            new BoolSetting("pref_disable_update_prompts", false, PROVIDER);

    public static final BoolSetting M3E_ENABLED =
            new BoolSetting("pref_m3e_enabled", true, PROVIDER);
    public static final ChoiceSetting<String> M3E_COLOR_SCHEME = new ChoiceSetting<>(
            "pref_m3e_color_scheme",
            "tdtu_expressive",
            PROVIDER,
            "dynamic",
            "tdtu_expressive",
            "botanical_sage",
            "sunset_iris"
    );
    public static final ChoiceSetting<String> M3E_THEME_MODE = new ChoiceSetting<>(
            "pref_m3e_theme_mode",
            "follow_system",
            PROVIDER,
            "follow_system",
            "dark",
            "light"
    );
    public static final ChoiceSetting<String> M3E_LANGUAGE = new ChoiceSetting<>(
            "pref_m3e_language",
            "vi",
            PROVIDER,
            "vi",
            "en"
    );
    public static final BoolSetting M3E_EXPRESSIVE_MOTION =
            new BoolSetting("pref_m3e_expressive_motion", true, PROVIDER);
    public static final ChoiceSetting<String> M3E_REFRESH_INTERVAL = new ChoiceSetting<>(
            "pref_m3e_refresh_interval",
            "60",
            PROVIDER,
            "15",
            "30",
            "60",
            "180",
            "360",
            "1440",
            "0"
    );
    public static final ChoiceSetting<String> M3E_DEFAULT_SEMESTER = new ChoiceSetting<>(
            "pref_m3e_default_semester",
            "auto",
            PROVIDER,
            "auto",
            "hk1",
            "hk2",
            "hk3"
    );
    public static final ChoiceSetting<String> M3E_SCHEDULE_VIEW = new ChoiceSetting<>(
            "pref_m3e_schedule_view",
            "agenda",
            PROVIDER,
            "agenda",
            "grid"
    );
    public static final BoolSetting M3E_SCHEDULE_HIDE_ABSENT =
            new BoolSetting("pref_m3e_schedule_hide_absent", false, PROVIDER);
    public static final BoolSetting M3E_SCHEDULE_ROOM_HINTS =
            new BoolSetting("pref_m3e_schedule_room_hints", false, PROVIDER);
    public static final StringSetting M3E_SUBJECT_COLORS =
            new StringSetting("pref_m3e_subject_colors", "", PROVIDER);
    public static final StringSetting M3E_QUICK_ACCESS =
            new StringSetting("pref_m3e_quick_access", "", PROVIDER);
    public static final ChoiceSetting<String> M3E_BLUR_LEVEL = new ChoiceSetting<>(
            "pref_m3e_blur_level",
            "medium",
            PROVIDER,
            "off",
            "subtle",
            "medium",
            "strong"
    );
    public static final BoolSetting M3E_MASK_ME_AVATAR =
            new BoolSetting("pref_m3e_mask_me_avatar", false, PROVIDER);
    public static final BoolSetting M3E_SHOW_NEWS =
            new BoolSetting("pref_m3e_show_news", true, PROVIDER);

    public static final List<String> QUICK_ACCESS_CATALOG = Collections.unmodifiableList(Arrays.asList(
            "id_pass",
            "scan_qr",
            "tuition",
            "drl",
            "exams",
            "schedule_grid",
            "elearning",
            "profile",
            "handbook",
            "notices",
            "patches",
            "classic"
    ));

    public static final List<String> DEFAULT_QUICK_ACCESS_IDS = Collections.unmodifiableList(Arrays.asList(
            "id_pass",
            "scan_qr",
            "tuition",
            "drl",
            "exams",
            "elearning",
            "handbook",
            "classic"
    ));

    private static final Set<String> QUICK_ACCESS_CATALOG_SET =
            Collections.unmodifiableSet(new LinkedHashSet<>(QUICK_ACCESS_CATALOG));

    public static final StringSetting NOTIFICATION_CHANNEL_NAME =
            new StringSetting("pref_notification_channel_name", "TDTU Notifications", PROVIDER);
    public static final StringSetting NOTIFICATION_CHANNEL_DESC =
            new StringSetting("pref_notification_channel_desc", "Notifications from TDTU Student", PROVIDER);

    private static final Object PREFS_LOCK = new Object();
    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPreferences;

    private TdtuPreferences() {
    }

    private static void bindContext(Context context) {
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        Context resolved = application != null ? application : context;
        synchronized (PREFS_LOCK) {
            if (appContext != resolved) {
                appContext = resolved;
                cachedPreferences = null;
            }
        }
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        bindContext(context);
        syncToRuntimeConfig();
    }

    public static void initForTest(SharedPreferences prefs) {
        synchronized (PREFS_LOCK) {
            appContext = null;
            cachedPreferences = prefs;
        }
        syncToRuntimeConfig();
    }

    public static void resetForTest() {
        synchronized (PREFS_LOCK) {
            appContext = null;
            cachedPreferences = null;
        }
    }

    public static SharedPreferences get() {
        SharedPreferences prefs = cachedPreferences;
        if (prefs != null) {
            return prefs;
        }
        synchronized (PREFS_LOCK) {
            if (cachedPreferences != null) {
                return cachedPreferences;
            }
            Context ctx = appContext;
            if (ctx == null) {
                return null;
            }
            prefs = ctx.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
            cachedPreferences = prefs;
            return prefs;
        }
    }

    public static SharedPreferences getForWrite(Context context) {
        if (context != null) {
            bindContext(context);
        }
        return get();
    }

    public static void syncToRuntimeConfig() {
        SharedPreferences prefs = get();
        if (prefs == null) {
            TdtuRuntimeConfig.restoreBuildDefaults();
            return;
        }

        TdtuRuntimeConfig.keepScreenOn = readBool(prefs, KEEP_SCREEN_ON.key(), TdtuRuntimeConfig.buildDefaultKeepScreenOn);
        TdtuRuntimeConfig.disableUpdatePrompts = readBool(prefs, DISABLE_UPDATE_PROMPTS.key(), TdtuRuntimeConfig.buildDefaultDisableUpdatePrompts);
        TdtuRuntimeConfig.notificationChannelName = readNonBlankString(
                prefs, NOTIFICATION_CHANNEL_NAME.key(), TdtuRuntimeConfig.buildDefaultNotificationChannelName);
        TdtuRuntimeConfig.notificationChannelDescription = readNonBlankString(
                prefs, NOTIFICATION_CHANNEL_DESC.key(), TdtuRuntimeConfig.buildDefaultNotificationChannelDescription);

        TdtuRuntimeConfig.m3eStartInExpressiveUi = readBool(
                prefs, M3E_ENABLED.key(), TdtuRuntimeConfig.buildDefaultM3eStartInExpressiveUi);

        String m3eColorScheme = TdtuRuntimeConfig.buildDefaultM3eColorScheme;
        if (prefs.contains(M3E_COLOR_SCHEME.key())) {
            String raw = readStringSafe(prefs, M3E_COLOR_SCHEME.key());
            if (raw != null && M3E_COLOR_SCHEME.choices().contains(raw)) {
                m3eColorScheme = raw;
            }
        }
        TdtuRuntimeConfig.m3eColorScheme = m3eColorScheme;

        String m3eThemeMode = TdtuRuntimeConfig.buildDefaultM3eThemeMode;
        if (prefs.contains(M3E_THEME_MODE.key())) {
            String raw = readStringSafe(prefs, M3E_THEME_MODE.key());
            if (raw != null && M3E_THEME_MODE.choices().contains(raw)) {
                m3eThemeMode = raw;
            }
        }
        TdtuRuntimeConfig.m3eThemeMode = m3eThemeMode;

        TdtuRuntimeConfig.m3eExpressiveMotion = readBool(
                prefs, M3E_EXPRESSIVE_MOTION.key(), TdtuRuntimeConfig.buildDefaultM3eExpressiveMotion);

        String m3eLanguage = TdtuRuntimeConfig.buildDefaultM3eLanguage;
        if (prefs.contains(M3E_LANGUAGE.key())) {
            String raw = readStringSafe(prefs, M3E_LANGUAGE.key());
            if (raw != null && M3E_LANGUAGE.choices().contains(raw)) {
                m3eLanguage = raw;
            }
        }
        TdtuRuntimeConfig.m3eLanguage = m3eLanguage;

        Integer buildDefaultInterval =
                validateRefreshIntervalMinutes(TdtuRuntimeConfig.buildDefaultM3eRefreshIntervalMinutes);
        int refreshInterval = buildDefaultInterval != null ? buildDefaultInterval : 60;
        if (prefs.contains(M3E_REFRESH_INTERVAL.key())) {
            Integer parsed = parseRefreshIntervalMinutes(readStringSafe(prefs, M3E_REFRESH_INTERVAL.key()));
            if (parsed != null) {
                refreshInterval = parsed;
            }
        }
        TdtuRuntimeConfig.m3eRefreshIntervalMinutes = refreshInterval;

        String m3eDefaultSemester = TdtuRuntimeConfig.buildDefaultM3eDefaultSemester;
        if (!M3E_DEFAULT_SEMESTER.choices().contains(m3eDefaultSemester)) {
            m3eDefaultSemester = "auto";
        }
        if (prefs.contains(M3E_DEFAULT_SEMESTER.key())) {
            String raw = readStringSafe(prefs, M3E_DEFAULT_SEMESTER.key());
            if (raw != null) {
                String normalized = raw.trim().toLowerCase(Locale.US);
                if (M3E_DEFAULT_SEMESTER.choices().contains(normalized)) {
                    m3eDefaultSemester = normalized;
                }
            }
        }
        TdtuRuntimeConfig.m3eDefaultSemester = m3eDefaultSemester;

        String m3eScheduleView = TdtuRuntimeConfig.buildDefaultM3eScheduleView;
        if (prefs.contains(M3E_SCHEDULE_VIEW.key())) {
            String raw = readStringSafe(prefs, M3E_SCHEDULE_VIEW.key());
            if (raw != null && M3E_SCHEDULE_VIEW.choices().contains(raw)) {
                m3eScheduleView = raw;
            }
        }
        TdtuRuntimeConfig.m3eScheduleView = m3eScheduleView;

        TdtuRuntimeConfig.m3eScheduleHideAbsent = readBool(
                prefs, M3E_SCHEDULE_HIDE_ABSENT.key(), TdtuRuntimeConfig.buildDefaultM3eScheduleHideAbsent);
        TdtuRuntimeConfig.m3eScheduleRoomHints = readBool(
                prefs, M3E_SCHEDULE_ROOM_HINTS.key(), TdtuRuntimeConfig.buildDefaultM3eScheduleRoomHints);

        String m3eSubjectColors = TdtuRuntimeConfig.buildDefaultM3eSubjectColors;
        if (prefs.contains(M3E_SUBJECT_COLORS.key())) {
            String raw = readStringSafe(prefs, M3E_SUBJECT_COLORS.key());
            if (raw != null) {
                m3eSubjectColors = raw;
            }
        }
        TdtuRuntimeConfig.m3eSubjectColors = m3eSubjectColors;

        String m3eQuickAccess = TdtuRuntimeConfig.buildDefaultM3eQuickAccess;
        if (prefs.contains(M3E_QUICK_ACCESS.key())) {
            String raw = readStringSafe(prefs, M3E_QUICK_ACCESS.key());
            if (raw != null) {
                m3eQuickAccess = raw;
            }
        }
        TdtuRuntimeConfig.m3eQuickAccess = m3eQuickAccess;

        String m3eBlurLevel = TdtuRuntimeConfig.buildDefaultM3eBlurLevel;
        if (!M3E_BLUR_LEVEL.choices().contains(m3eBlurLevel)) {
            m3eBlurLevel = "medium";
        }
        if (prefs.contains(M3E_BLUR_LEVEL.key())) {
            String raw = readStringSafe(prefs, M3E_BLUR_LEVEL.key());
            if (raw != null) {
                String normalized = raw.trim().toLowerCase(Locale.US);
                if (M3E_BLUR_LEVEL.choices().contains(normalized)) {
                    m3eBlurLevel = normalized;
                }
            }
        }
        TdtuRuntimeConfig.m3eBlurLevel = m3eBlurLevel;

        TdtuRuntimeConfig.m3eMaskMeAvatar = readBool(
                prefs, M3E_MASK_ME_AVATAR.key(), TdtuRuntimeConfig.buildDefaultM3eMaskMeAvatar);
        TdtuRuntimeConfig.m3eShowNews = readBool(
                prefs, M3E_SHOW_NEWS.key(), TdtuRuntimeConfig.buildDefaultM3eShowNews);
    }

    public static void resetToBuildDefaults(Context context) {
        SharedPreferences prefs = context != null ? getForWrite(context) : get();
        if (prefs != null) {
            SharedPreferences.Editor editor = prefs.edit();
            try {
                Map<String, ?> all = prefs.getAll();
                if (all != null) {
                    for (String key : all.keySet()) {
                        if (key != null && key.startsWith(PREF_KEY_PREFIX)) {
                            editor.remove(key);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            editor.apply();
        }
        TdtuRuntimeConfig.restoreBuildDefaults();
    }

    public static boolean flush(Context context) {
        SharedPreferences prefs = context != null ? getForWrite(context) : get();
        if (prefs == null) {
            return true;
        }
        // Android SharedPreferencesImpl.commit() returns immediately without flushing queued
        // .apply() edits if the Editor is empty, so toggle a non-pref_* marker first.
        Boolean current = readBooleanSafe(prefs, FLUSH_MARKER_KEY);
        boolean next = current == null || !current;
        return prefs.edit().putBoolean(FLUSH_MARKER_KEY, next).commit();
    }

    public static String normalizeDefaultSemester(String raw) {
        if (raw == null) {
            return "auto";
        }
        String normalized = raw.trim().toLowerCase(Locale.US);
        return M3E_DEFAULT_SEMESTER.choices().contains(normalized) ? normalized : "auto";
    }

    public static String normalizeBlurLevel(String raw) {
        if (raw == null) {
            return "medium";
        }
        String normalized = raw.trim().toLowerCase(Locale.US);
        return M3E_BLUR_LEVEL.choices().contains(normalized) ? normalized : "medium";
    }

    public static List<String> parseQuickAccessIds(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return new ArrayList<>(DEFAULT_QUICK_ACCESS_IDS);
        }
        LinkedHashSet<String> result = new LinkedHashSet<>();
        String[] parts = raw.split(",");
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String id = part.trim().toLowerCase(Locale.US);
            if (!id.isEmpty() && QUICK_ACCESS_CATALOG_SET.contains(id)) {
                result.add(id);
            }
        }
        if (result.isEmpty()) {
            return new ArrayList<>(DEFAULT_QUICK_ACCESS_IDS);
        }
        return new ArrayList<>(result);
    }

    public static String serializeQuickAccessIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String raw : ids) {
            if (raw == null) {
                continue;
            }
            String id = raw.trim().toLowerCase(Locale.US);
            if (!id.isEmpty() && QUICK_ACCESS_CATALOG_SET.contains(id)) {
                result.add(id);
            }
        }
        if (result.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String id : result) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(id);
        }
        return sb.toString();
    }

    public static Integer parseRefreshIntervalMinutes(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            return validateRefreshIntervalMinutes(Integer.parseInt(trimmed));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Integer validateRefreshIntervalMinutes(int minutes) {
        switch (minutes) {
            case 0:
            case 15:
            case 30:
            case 60:
            case 180:
            case 360:
            case 1440:
                return minutes;
            default:
                return null;
        }
    }

    private static boolean readBool(SharedPreferences prefs, String key, boolean fallback) {
        if (!prefs.contains(key)) {
            return fallback;
        }
        Boolean v = readBooleanSafe(prefs, key);
        return v != null ? v : fallback;
    }

    private static String readNonBlankString(SharedPreferences prefs, String key, String fallback) {
        if (!prefs.contains(key)) {
            return fallback;
        }
        String raw = readStringSafe(prefs, key);
        return (raw != null && !raw.trim().isEmpty()) ? raw.trim() : fallback;
    }

    private static String readStringSafe(SharedPreferences prefs, String key) {
        try {
            return prefs.getString(key, null);
        } catch (ClassCastException ignored) {
            return null;
        }
    }

    private static Boolean readBooleanSafe(SharedPreferences prefs, String key) {
        try {
            return prefs.getBoolean(key, false);
        } catch (ClassCastException ignored) {
            return null;
        }
    }
}
