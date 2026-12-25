package me.toidicakhia.extension.tdtu;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

/**
 * Compile-time patchable runtime configuration for TDTU Student patches.
 * Bytecode patches inject {@code sput}/{@code sput-object} instructions into {@link #init()}.
 */
@SuppressWarnings("unused")
public final class TdtuRuntimeConfig {

    public static final int BIT_KEEP_SCREEN_ON = 1 << 6;
    public static final int BIT_DISABLE_UPDATES = 1 << 7;
    public static final int BIT_NOTIFICATION_FIX = 1 << 11;
    public static final int BIT_SETTINGS_MENU = 1 << 15;
    public static final int BIT_M3E_UI = 1 << 16;
    public static final int BIT_WIDGETS = 1 << 17;

    public static volatile boolean keepScreenOn = false;
    public static volatile boolean disableUpdatePrompts = false;
    public static volatile String notificationChannelName = "TDTU Notifications";
    public static volatile String notificationChannelDescription = "Notifications from TDTU Student";
    public static volatile boolean settingsMenuEnabled = false;
    public static volatile boolean m3eUiEnabled = false;
    public static volatile String m3eColorScheme = "tdtu_expressive";
    public static volatile String m3eThemeMode = "follow_system";
    public static volatile boolean m3eExpressiveMotion = true;
    public static volatile boolean m3eStartInExpressiveUi = true;
    public static volatile String m3eLanguage = "vi";
    public static volatile int m3eRefreshIntervalMinutes = 60;
    public static volatile String m3eDefaultSemester = "auto";
    public static volatile String m3eScheduleView = "agenda";
    public static volatile boolean m3eScheduleHideAbsent = false;
    public static volatile boolean m3eScheduleRoomHints = false;
    public static volatile String m3eSubjectColors = "";
    public static volatile String m3eQuickAccess = "";
    public static volatile String m3eBlurLevel = "medium";
    public static volatile boolean m3eMaskMeAvatar = false;
    public static volatile boolean m3eShowNews = true;
    public static volatile int appliedPatchesMask = 0;
    public static volatile boolean lastSystemNight = false;

    static volatile boolean buildDefaultKeepScreenOn = keepScreenOn;
    static volatile boolean buildDefaultDisableUpdatePrompts = disableUpdatePrompts;
    static volatile String buildDefaultNotificationChannelName = notificationChannelName;
    static volatile String buildDefaultNotificationChannelDescription = notificationChannelDescription;
    static volatile String buildDefaultM3eColorScheme = m3eColorScheme;
    static volatile String buildDefaultM3eThemeMode = m3eThemeMode;
    static volatile boolean buildDefaultM3eExpressiveMotion = m3eExpressiveMotion;
    static volatile boolean buildDefaultM3eStartInExpressiveUi = m3eStartInExpressiveUi;
    static volatile String buildDefaultM3eLanguage = m3eLanguage;
    static volatile int buildDefaultM3eRefreshIntervalMinutes = m3eRefreshIntervalMinutes;
    static volatile String buildDefaultM3eDefaultSemester = m3eDefaultSemester;
    static volatile String buildDefaultM3eScheduleView = m3eScheduleView;
    static volatile boolean buildDefaultM3eScheduleHideAbsent = m3eScheduleHideAbsent;
    static volatile boolean buildDefaultM3eScheduleRoomHints = m3eScheduleRoomHints;
    static volatile String buildDefaultM3eSubjectColors = m3eSubjectColors;
    static volatile String buildDefaultM3eQuickAccess = m3eQuickAccess;
    static volatile String buildDefaultM3eBlurLevel = m3eBlurLevel;
    static volatile boolean buildDefaultM3eMaskMeAvatar = m3eMaskMeAvatar;
    static volatile boolean buildDefaultM3eShowNews = m3eShowNews;

    static {
        init();
        captureBuildDefaults();
    }

    private TdtuRuntimeConfig() {
    }

    public static void init() {
    }

    public static void captureBuildDefaults() {
        buildDefaultKeepScreenOn = keepScreenOn;
        buildDefaultDisableUpdatePrompts = disableUpdatePrompts;
        buildDefaultNotificationChannelName = notificationChannelName;
        buildDefaultNotificationChannelDescription = notificationChannelDescription;
        buildDefaultM3eColorScheme = m3eColorScheme;
        buildDefaultM3eThemeMode = m3eThemeMode;
        buildDefaultM3eExpressiveMotion = m3eExpressiveMotion;
        buildDefaultM3eStartInExpressiveUi = m3eStartInExpressiveUi;
        buildDefaultM3eLanguage = m3eLanguage;
        buildDefaultM3eRefreshIntervalMinutes = m3eRefreshIntervalMinutes;
        buildDefaultM3eDefaultSemester = m3eDefaultSemester;
        buildDefaultM3eScheduleView = m3eScheduleView;
        buildDefaultM3eScheduleHideAbsent = m3eScheduleHideAbsent;
        buildDefaultM3eScheduleRoomHints = m3eScheduleRoomHints;
        buildDefaultM3eSubjectColors = m3eSubjectColors;
        buildDefaultM3eQuickAccess = m3eQuickAccess;
        buildDefaultM3eBlurLevel = m3eBlurLevel;
        buildDefaultM3eMaskMeAvatar = m3eMaskMeAvatar;
        buildDefaultM3eShowNews = m3eShowNews;
    }

    public static void restoreBuildDefaults() {
        keepScreenOn = buildDefaultKeepScreenOn;
        disableUpdatePrompts = buildDefaultDisableUpdatePrompts;
        notificationChannelName = buildDefaultNotificationChannelName;
        notificationChannelDescription = buildDefaultNotificationChannelDescription;
        m3eColorScheme = buildDefaultM3eColorScheme;
        m3eThemeMode = buildDefaultM3eThemeMode;
        m3eExpressiveMotion = buildDefaultM3eExpressiveMotion;
        m3eStartInExpressiveUi = buildDefaultM3eStartInExpressiveUi;
        m3eLanguage = buildDefaultM3eLanguage;
        m3eRefreshIntervalMinutes = buildDefaultM3eRefreshIntervalMinutes;
        m3eDefaultSemester = buildDefaultM3eDefaultSemester;
        m3eScheduleView = buildDefaultM3eScheduleView;
        m3eScheduleHideAbsent = buildDefaultM3eScheduleHideAbsent;
        m3eScheduleRoomHints = buildDefaultM3eScheduleRoomHints;
        m3eSubjectColors = buildDefaultM3eSubjectColors;
        m3eQuickAccess = buildDefaultM3eQuickAccess;
        m3eBlurLevel = buildDefaultM3eBlurLevel;
        m3eMaskMeAvatar = buildDefaultM3eMaskMeAvatar;
        m3eShowNews = buildDefaultM3eShowNews;
    }

    public static void resetDefaults() {
        keepScreenOn = false;
        disableUpdatePrompts = false;
        notificationChannelName = "TDTU Notifications";
        notificationChannelDescription = "Notifications from TDTU Student";
        settingsMenuEnabled = false;
        m3eUiEnabled = false;
        m3eColorScheme = "tdtu_expressive";
        m3eThemeMode = "follow_system";
        m3eExpressiveMotion = true;
        m3eStartInExpressiveUi = true;
        m3eLanguage = "vi";
        m3eRefreshIntervalMinutes = 60;
        m3eDefaultSemester = "auto";
        m3eScheduleView = "agenda";
        m3eScheduleHideAbsent = false;
        m3eScheduleRoomHints = false;
        m3eSubjectColors = "";
        m3eQuickAccess = "";
        m3eBlurLevel = "medium";
        m3eMaskMeAvatar = false;
        m3eShowNews = true;
        appliedPatchesMask = 0;
        lastSystemNight = false;
        captureBuildDefaults();
    }

    public static boolean isSystemNight(Context context) {
        if (context == null) {
            return lastSystemNight;
        }
        try {
            Resources resources = context.getResources();
            if (resources == null) {
                return lastSystemNight;
            }
            Configuration config = resources.getConfiguration();
            if (config == null) {
                return lastSystemNight;
            }
            return (config.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return lastSystemNight;
        }
    }
}
