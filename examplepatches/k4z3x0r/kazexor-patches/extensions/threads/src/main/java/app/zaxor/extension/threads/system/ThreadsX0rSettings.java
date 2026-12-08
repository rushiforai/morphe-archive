/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.system;

import app.zaxor.extension.threads.shared.settings.LongSetting;
import app.zaxor.extension.threads.shared.settings.Setting;
import app.zaxor.extension.threads.shared.settings.StringSetting;

/**
 * Non-boolean configuration settings for Threads X0R system, security, display, and language features.
 * Sensitive values (PIN hash, proxy credentials) are never placed in {@code SettingsBackup.ALLOWLIST}.
 */
public final class ThreadsX0rSettings {
    private ThreadsX0rSettings() {
    }

    /** In-app settings UI language override ("auto", "vi", "en", "ar", "de", "es", "in", "it", "ko", "pt-rbr", "ru", "tr", "zh-rtw"). */
    public static final StringSetting LANGUAGE_OVERRIDE =
            new StringSetting("zaxor_threads_language", "auto", false);

    /** High refresh rate target: "max", "120", "90", "60". */
    public static final StringSetting REFRESH_RATE_TARGET =
            new StringSetting("zaxor_threads_refresh_rate_target", "max", false);

    /** OLED Night Dimmer darkness percent (0..75). */
    public static final StringSetting NIGHT_DIM_LEVEL =
            new StringSetting("zaxor_threads_night_dim_level", "30", false);

    /** OLED Warm Amber tint percent (0..65). */
    public static final StringSetting NIGHT_WARM_LEVEL =
            new StringSetting("zaxor_threads_night_warm_level", "25", false);

    /** Custom UI font scale percent ("80", "85", "90", "95", "100", "110", "120", "135"). */
    public static final StringSetting UI_FONT_SCALE =
            new StringSetting("zaxor_threads_ui_font_scale", "100", true);

    /** App Lock grace period in seconds ("0", "30", "60", "300"). */
    public static final StringSetting APP_LOCK_GRACE_SECONDS =
            new StringSetting("zaxor_threads_app_lock_grace", "30", false);

    /** App Lock PBKDF2-HMAC-SHA256 PIN hash ("pbkdf2:100000:salt:hex"). Never exported or logged. */
    public static final StringSetting APP_LOCK_PIN_HASH =
            new StringSetting("zaxor_threads_app_lock_pin_hash", "", false);

    /** Consecutive failed App Lock PIN attempts (persisted for brute-force cooldown). */
    public static final LongSetting APP_LOCK_FAILED_ATTEMPTS =
            new LongSetting("zaxor_threads_app_lock_failed_attempts", 0L, false);

    /** Wall-clock epoch ms until which App Lock PIN entry is rate-limited. */
    public static final LongSetting APP_LOCK_LOCKOUT_UNTIL_MS =
            new LongSetting("zaxor_threads_app_lock_lockout_until", 0L, false);

    /** Per-app proxy protocol ("http" or "socks5"). Requires restart for Tigon/JVM. */
    public static final StringSetting PROXY_TYPE =
            new StringSetting("zaxor_threads_proxy_type", "http", true);

    /** Per-app proxy host (e.g. 127.0.0.1 or proxy.example.com). Requires restart for Tigon. */
    public static final StringSetting PROXY_HOST =
            new StringSetting("zaxor_threads_proxy_host", "", true);

    /** Per-app HTTP proxy port (1..65535). Requires restart for Tigon. */
    public static final StringSetting PROXY_PORT =
            new StringSetting("zaxor_threads_proxy_port", "8080", true);

    /** Optional per-app HTTP proxy username (never logged or exported). */
    public static final StringSetting PROXY_USER =
            new StringSetting("zaxor_threads_proxy_user", "", false);

    /** Optional per-app HTTP proxy password (never logged or exported). */
    public static final StringSetting PROXY_PASS =
            new StringSetting("zaxor_threads_proxy_pass", "", false);

    /** Daily foreground usage limit in minutes ("15", "30", "45", "60", "90", "120"). */
    public static final StringSetting USAGE_DAILY_LIMIT_MIN =
            new StringSetting("zaxor_threads_usage_limit_min", "45", false);

    /** Local calendar date key ("yyyyMMdd") for the persisted daily usage counter. */
    public static final StringSetting USAGE_TRACKED_DAY =
            new StringSetting("zaxor_threads_usage_day", "", false);

    /** Accumulated foreground usage seconds for {@link #USAGE_TRACKED_DAY}. */
    public static final LongSetting USAGE_TRACKED_SECONDS =
            new LongSetting("zaxor_threads_usage_seconds", 0L, false);

    /** Wall-clock epoch ms until which the mindful break gate is snoozed. */
    public static final LongSetting USAGE_SNOOZE_UNTIL_MS =
            new LongSetting("zaxor_threads_usage_snooze_until", 0L, false);

    /** Grayscale monochrome reading strength percent ("100", "70", "40"). */
    public static final StringSetting GRAYSCALE_STRENGTH =
            new StringSetting("zaxor_threads_grayscale_strength", "100", false);

    static {
        Setting.keepWhenPaused(
                APP_LOCK_GRACE_SECONDS,
                APP_LOCK_PIN_HASH,
                APP_LOCK_FAILED_ATTEMPTS,
                APP_LOCK_LOCKOUT_UNTIL_MS);
    }
}
