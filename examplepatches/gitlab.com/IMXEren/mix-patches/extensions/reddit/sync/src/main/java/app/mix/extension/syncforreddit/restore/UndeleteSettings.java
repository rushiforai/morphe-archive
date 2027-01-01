/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import app.mix.extension.syncforreddit.settings.MorpheSettings;
import app.mix.extension.syncforreddit.settings.SyncPreferences;

import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@SuppressWarnings("unused")
public final class UndeleteSettings {
    private static final String PREFIX = "morphe_restore_";
    private static final String ENABLED = PREFIX + "enabled";
    private static final String ARCHIVE_MARKER = PREFIX + "archive_marker";
    private static final String HIDDEN = PREFIX + "hidden";
    private static final String MERGE_NEW = PREFIX + "merge_new";
    private static final String AUTHORS = PREFIX + "deleted_authors";
    private static final String FEED = PREFIX + "feed_";
    private static final String COMMENT = PREFIX + "comment_";
    /** Each thread's own Restore filter, for as long as Sync is open. */
    private static final Map<String, Set<String>> THREAD_FILTERS = new HashMap<>();


    private static final Map<String, String> MARKERS = new LinkedHashMap<>();
    private static final Map<String, String> LABELS = new LinkedHashMap<>();

    static {
        marker("🗑️", "author", "Removed by author");
        marker("🧹", "mod", "Removed by subreddit mod");
        marker("🚓", "admin", "Removed by Reddit admins");
        marker("🤖", "spam", "Removed by anti-spam");
        marker("©️", "takedown", "Removed by takedown notice");
        marker("👿", "aeo", "Removed by Anti-Evil Operations");
        marker("🚫", "banned", "Banned subreddit");
    }

    private UndeleteSettings() {
    }

    private static void marker(String emoji, String slug, String label) {
        MARKERS.put(emoji, slug);
        LABELS.put(emoji, label);
    }

    public static Map<String, String> markerLabels() {
        return new LinkedHashMap<>(LABELS);
    }

    public static boolean allows(String reason) {
        return allows(reason, null);
    }

    public static boolean allows(String reason, String feed) {
        return allowed(reason, feed == null ? null : feedMarkers(feed), PREFIX);
    }

    /** The filter of the profile wins, as it does for posts. */
    public static boolean allowsProfileComment(String reason, String feed) {
        return allowed(reason, feedMarkers(feed), COMMENT);
    }

    /** Whether a removed comment of this thread is restored. The thread's own filter wins. */
    public static boolean allowsComment(String reason, String thread) {
        return allowed(reason, threadMarkers(thread), COMMENT);
    }

    private static boolean allowed(String reason, Set<String> override, String prefix) {
        if (reason == null || !MARKERS.containsKey(reason)) return true;
        return (override != null ? override : enabled(prefix)).contains(reason);
    }

    /** The reasons switched on in the settings group whose keys start with the prefix. */
    private static Set<String> enabled(String prefix) {
        SharedPreferences preferences = settings();
        Set<String> enabled = new LinkedHashSet<>();
        for (Map.Entry<String, String> marker : MARKERS.entrySet()) {
            if (preferences.getBoolean(prefix + marker.getValue(), false)) enabled.add(marker.getKey());
        }
        return enabled;
    }

    public static Set<String> feedMarkers(String feed) {
        String stored = SyncPreferences.active().getString(FEED + feed, null);
        return stored == null ? null : markers(stored);
    }

    /** The reasons the comment settings offer, which a banned subreddit is not. */
    public static Map<String, String> commentMarkerLabels() {
        SharedPreferences preferences = settings();
        Map<String, String> labels = new LinkedHashMap<>();
        for (Map.Entry<String, String> marker : MARKERS.entrySet()) {
            if (preferences.contains(COMMENT + marker.getValue())) {
                labels.put(marker.getKey(), LABELS.get(marker.getKey()));
            }
        }
        return labels;
    }

    public static Set<String> threadMarkers(String thread) {
        String id = threadId(thread);
        if (id == null) return null;
        synchronized (THREAD_FILTERS) {
            Set<String> markers = THREAD_FILTERS.get(id);
            return markers == null ? null : new LinkedHashSet<>(markers);
        }
    }

    /** Null clears the thread's filter. Kept in memory only, until Sync is closed. */
    public static void setThreadMarkers(String thread, Set<String> markers) {
        String id = threadId(thread);
        if (id == null) return;
        synchronized (THREAD_FILTERS) {
            if (markers == null) THREAD_FILTERS.remove(id);
            else THREAD_FILTERS.put(id, new LinkedHashSet<>(markers));
        }
    }

    private static String threadId(String thread) {
        if (thread == null || thread.isEmpty()) return null;
        return thread.startsWith("t3_") ? thread.substring(3) : thread;
    }

    private static Set<String> markers(String stored) {
        Set<String> markers = new LinkedHashSet<>();
        for (String marker : stored.split(",")) {
            if (!marker.isEmpty()) markers.add(marker);
        }
        return markers;
    }

    public static void setFeedMarkers(String feed, Set<String> markers) {
        SharedPreferences.Editor editor = SyncPreferences.active().edit();
        if (markers == null) {
            editor.remove(FEED + feed);
        } else {
            editor.putString(FEED + feed, String.join(",", markers));
        }
        editor.apply();
    }

    public static boolean archiveMarker() {
        return unhideProfileFeed() && settings().getBoolean(ARCHIVE_MARKER, false);
    }

    public static boolean unhideProfileFeed() {
        return settings().getBoolean(HIDDEN, false);
    }

    /** Whether archived rows also join Reddit's in a profile's New feed. */
    public static boolean mergeIntoNew() {
        return unhideProfileFeed() && settings().getBoolean(MERGE_NEW, false);
    }

    public static boolean undeleteEnabled() {
        return settings().getBoolean(ENABLED, false);
    }

    /** Works without the rest of the restoring. */
    public static boolean restoreDeletedAuthors() {
        return settings().getBoolean(AUTHORS, false);
    }

    /** The active account's settings, defaults included. */
    private static SharedPreferences settings() {
        return MorpheSettings.withDefaults(SyncPreferences.active());
    }

}
