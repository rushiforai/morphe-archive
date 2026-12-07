package io.github.luckylunch6727.twitch.extension.shared;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Settings of this patch bundle, stored in their own preferences file.
 * Until {@link #init(Context)} is called, every setting returns its default value.
 */
public final class Settings {
    private static final String PREFERENCES_NAME = "morphe_twitch_patches";

    private static volatile SharedPreferences preferences;
    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

    // Hide landscape chat.
    public static final BooleanSetting HIDE_LANDSCAPE_CHAT = new BooleanSetting("hide_landscape_chat", true);

    // Danmaku chat.
    public static final BooleanSetting DANMAKU_ENABLED = new BooleanSetting("danmaku_enabled", true);
    public static final BooleanSetting DANMAKU_IN_PORTRAIT = new BooleanSetting("danmaku_in_portrait", false);
    public static final IntSetting DANMAKU_TEXT_SIZE_SP = new IntSetting("danmaku_text_size_sp", 20, 12, 40);
    public static final IntSetting DANMAKU_SPEED_PERCENT = new IntSetting("danmaku_speed_percent", 100, 50, 250);
    public static final IntSetting DANMAKU_OPACITY_PERCENT = new IntSetting("danmaku_opacity_percent", 85, 20, 100);
    /** 0: whole player, 1: top half, 2: top third. */
    public static final IntSetting DANMAKU_AREA = new IntSetting("danmaku_area", 0, 0, 2);
    public static final IntSetting DANMAKU_MAX_COUNT = new IntSetting("danmaku_max_count", 40, 5, 150);

    // Spoiler protection.
    /** Plays a little faster while the stream is behind, until it is close to live again. */
    public static final BooleanSetting LATENCY_CATCH_UP = new BooleanSetting("latency_catch_up", true);
    public static final IntSetting LATENCY_TARGET_SECONDS = new IntSetting("latency_target_seconds", 4, 2, 20);
    public static final IntSetting LATENCY_SPEED_PERCENT = new IntSetting("latency_speed_percent", 108, 103, 125);
    public static final BooleanSetting LATENCY_BADGE = new BooleanSetting("latency_badge", true);
    /** Danmaku shows no new messages while the stream is further behind than this. */
    public static final BooleanSetting DANMAKU_PAUSE_ON_LATENCY = new BooleanSetting("danmaku_pause_on_latency", true);
    public static final IntSetting DANMAKU_PAUSE_LATENCY_SECONDS = new IntSetting("danmaku_pause_latency_seconds", 10, 5, 60);

    // Block video ads.
    public static final String DEFAULT_ADBLOCK_CONFIG_URL =
            "https://raw.githubusercontent.com/luckylunch6727/morphe-twitch-patches/main/config/adblock.json";
    public static final BooleanSetting ADBLOCK_ENABLED = new BooleanSetting("adblock_enabled", true);
    /** Stage 1: get the first playlist through a proxy. Used only if a proxy is set. */
    public static final BooleanSetting ADBLOCK_STAGE_PROXY = new BooleanSetting("adblock_stage_proxy", true);
    /** Stage 2: during ads, use the playlist of another player type that has no ads. */
    public static final BooleanSetting ADBLOCK_STAGE_BACKUP = new BooleanSetting("adblock_stage_backup", true);
    /** Stage 3: remove the ad segments that are left. */
    public static final BooleanSetting ADBLOCK_STAGE_STRIP = new BooleanSetting("adblock_stage_strip", true);
    /** Block the requests that the app makes to the ad servers. */
    public static final BooleanSetting ADBLOCK_BLOCK_AD_REQUESTS = new BooleanSetting("adblock_block_ad_requests", true);
    /** 0: URL template with $channel, 1: HTTP proxy (host:port). */
    public static final IntSetting ADBLOCK_PROXY_TYPE = new IntSetting("adblock_proxy_type", 0, 0, 1);
    public static final StringSetting ADBLOCK_PROXY = new StringSetting("adblock_proxy", "");
    /** 0: same quality (wait while ads are removed), 1: lowest quality without ads. */
    public static final IntSetting ADBLOCK_DURING_ADS = new IntSetting("adblock_during_ads", 0, 0, 1);
    public static final StringSetting ADBLOCK_CONFIG_URL = new StringSetting("adblock_config_url", DEFAULT_ADBLOCK_CONFIG_URL);

    /** Raw storage, not shown in settings. */
    public static final StringSetting ADBLOCK_CONFIG_CACHE = new StringSetting("adblock_config_cache", "");
    public static final LongSetting ADBLOCK_CONFIG_FETCHED_AT = new LongSetting("adblock_config_fetched_at", 0);

    private Settings() {
    }

    public static void init(Context context) {
        if (preferences != null || context == null) return;
        synchronized (Settings.class) {
            if (preferences == null) {
                preferences = context.getApplicationContext()
                        .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
            }
        }
    }

    /** Called on the main thread after a setting is changed from the settings screen. */
    public static void addChangeListener(Runnable listener) {
        LISTENERS.addIfAbsent(listener);
    }

    static void notifyChanged() {
        for (Runnable listener : LISTENERS) {
            try {
                listener.run();
            } catch (Throwable t) {
                Logger.e("Settings listener failed", t);
            }
        }
    }

    public static final class BooleanSetting {
        public final String key;
        public final boolean defaultValue;

        BooleanSetting(String key, boolean defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public boolean get() {
            SharedPreferences p = preferences;
            return p == null ? defaultValue : p.getBoolean(key, defaultValue);
        }

        public void set(boolean value) {
            SharedPreferences p = preferences;
            if (p == null) return;
            p.edit().putBoolean(key, value).apply();
            notifyChanged();
        }
    }

    public static final class StringSetting {
        public final String key;
        public final String defaultValue;

        StringSetting(String key, String defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public String get() {
            SharedPreferences p = preferences;
            String value = p == null ? null : p.getString(key, defaultValue);
            return value == null ? defaultValue : value;
        }

        public void set(String value) {
            setQuietly(value);
            notifyChanged();
        }

        /** Saves without calling the change listeners. */
        public void setQuietly(String value) {
            SharedPreferences p = preferences;
            if (p == null) return;
            p.edit().putString(key, value == null ? "" : value).apply();
        }
    }

    public static final class LongSetting {
        public final String key;
        public final long defaultValue;

        LongSetting(String key, long defaultValue) {
            this.key = key;
            this.defaultValue = defaultValue;
        }

        public long get() {
            SharedPreferences p = preferences;
            return p == null ? defaultValue : p.getLong(key, defaultValue);
        }

        public void set(long value) {
            SharedPreferences p = preferences;
            if (p == null) return;
            p.edit().putLong(key, value).apply();
        }
    }

    public static final class IntSetting {
        public final String key;
        public final int defaultValue;
        public final int min;
        public final int max;

        IntSetting(String key, int defaultValue, int min, int max) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
        }

        public int get() {
            SharedPreferences p = preferences;
            int value = p == null ? defaultValue : p.getInt(key, defaultValue);
            return Math.max(min, Math.min(max, value));
        }

        public void set(int value) {
            SharedPreferences p = preferences;
            if (p == null) return;
            p.edit().putInt(key, Math.max(min, Math.min(max, value))).apply();
            notifyChanged();
        }
    }
}
