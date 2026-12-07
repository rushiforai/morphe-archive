package io.github.luckylunch6727.twitch.extension.adblock;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import io.github.luckylunch6727.twitch.extension.shared.Logger;

/**
 * Debug log of the ad blocker, shown in the settings.
 * It keeps only counters and short event names. It never keeps URLs, tokens, channel names
 * or playlist contents.
 */
public final class AdblockLog {
    private static final int MAX_EVENTS = 60;

    // Counter names. Kept as constants so no free text with traffic data can slip in.
    public static final String MASTER_PLAYLISTS = "master_playlists";
    public static final String MEDIA_PLAYLISTS = "media_playlists";
    public static final String PROXY_OK = "proxy_ok";
    public static final String PROXY_FAILED = "proxy_failed";
    public static final String AD_BREAKS = "ad_breaks";
    public static final String PLAYLISTS_WITH_ADS = "playlists_with_ads";
    public static final String BACKUP_USED = "backup_used";
    public static final String BACKUP_TOKEN_REQUESTS = "backup_token_requests";
    public static final String BACKUP_FAILED = "backup_failed";
    public static final String BACKUP_HAD_ADS = "backup_had_ads";
    public static final String SEGMENTS_REMOVED = "segments_removed";
    public static final String AD_REQUESTS_BLOCKED = "ad_requests_blocked";
    public static final String ERRORS = "errors";
    public static final String CONFIG_FETCHED = "config_fetched";
    public static final String CONFIG_FETCH_FAILED = "config_fetch_failed";

    private static final Map<String, Long> COUNTERS = new TreeMap<>();
    private static final ArrayDeque<String> EVENTS = new ArrayDeque<>();
    private static final long STARTED = System.currentTimeMillis();

    private AdblockLog() {
    }

    public static void count(String counter) {
        add(counter, 1);
    }

    public static synchronized void add(String counter, long amount) {
        try {
            Long value = COUNTERS.get(counter);
            COUNTERS.put(counter, (value == null ? 0 : value) + amount);
        } catch (Throwable ignored) {
            // Logging must never break playback.
        }
    }

    /** @param event A fixed description, without any data from the traffic. */
    public static void event(String event) {
        try {
            String time = new SimpleDateFormat("HH:mm:ss", Locale.ROOT).format(new Date());
            synchronized (AdblockLog.class) {
                if (EVENTS.size() >= MAX_EVENTS) EVENTS.pollFirst();
                EVENTS.addLast(time + " " + event);
            }
            Logger.d("Adblock: " + event);
        } catch (Throwable ignored) {
            // Logging must never break playback.
        }
    }

    /** Counts an error by its type only, the message can contain a URL. */
    public static void error(String where, Throwable t) {
        try {
            count(ERRORS);
            event("error in " + where + ": " + (t == null ? "?" : t.getClass().getSimpleName()));
        } catch (Throwable ignored) {
            // Logging must never break playback.
        }
    }

    public static synchronized String dump() {
        StringBuilder text = new StringBuilder();
        text.append("Morphe Twitch adblock log\n");
        text.append("since ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT)
                .format(new Date(STARTED))).append("\n");
        text.append("config: ").append(AdblockConfig.get().describe()).append("\n\n");
        if (COUNTERS.isEmpty()) {
            text.append("(no counters yet)\n");
        } else {
            for (Map.Entry<String, Long> entry : COUNTERS.entrySet()) {
                text.append(entry.getKey()).append(": ").append(entry.getValue()).append('\n');
            }
        }
        text.append("\nevents:\n");
        if (EVENTS.isEmpty()) text.append("(none)\n");
        for (String event : EVENTS) text.append(event).append('\n');
        return text.toString();
    }

    public static synchronized void clear() {
        COUNTERS.clear();
        EVENTS.clear();
    }
}
