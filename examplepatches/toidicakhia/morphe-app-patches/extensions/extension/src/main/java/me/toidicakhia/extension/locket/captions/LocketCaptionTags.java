/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Dynamic caption placeholders: {battery}, {time}, {date} and {streak}.

package me.toidicakhia.extension.locket.captions;

import android.app.Activity;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.camera.LocketCaptureBridge;
import me.toidicakhia.extension.locket.camera.LocketStreakKeeper;
import me.toidicakhia.extension.locket.music.LocketNowPlaying;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.spoof.LocketSpoofs;
import org.json.JSONArray;
import org.json.JSONObject;

/** Replaces caption placeholders at capture time; values stay fixed for that capture. */
@SuppressWarnings("unused")
public final class LocketCaptionTags {

    static final String TIME_PLACEHOLDER = "{time}";
    static final String DATE_PLACEHOLDER = "{date}";
    static final String STREAK_PLACEHOLDER = "{streak}";
    static final String SONG_PLACEHOLDER = "{song}";
    static final String ARTIST_PLACEHOLDER = "{artist}";
    static final String ALBUM_PLACEHOLDER = "{album}";
    private static final String SNAPSHOT_PREF_KEY = "locket_extra_caption_tag_snapshots";
    private static final int MAX_CACHED_SNAPSHOTS = 64;

    static final class Snapshot {
        final long millis;
        final long streakDays;
        final String song;
        final String artist;
        final String album;

        Snapshot(long millis, long streakDays, String song, String artist, String album) {
            this.millis = millis;
            this.streakDays = streakDays;
            this.song = song == null ? "" : song;
            this.artist = artist == null ? "" : artist;
            this.album = album == null ? "" : album;
        }
    }

    private static final Object LOCK = new Object();
    private static final LinkedHashMap<String, Snapshot> DRAFT_SNAPSHOTS =
            new LinkedHashMap<>(16, 0.75f, true);
    private static final LinkedHashMap<String, Snapshot> SAVED_SNAPSHOTS =
            new LinkedHashMap<>(16, 0.75f, true);

    private static final Runnable LISTENER = () -> onCapture(LocketCaptureBridge.draftId() != null);
    private static final Runnable TRACK_LISTENER = LocketCaptionTags::onTrackChanged;
    private static volatile boolean reviewing;
    private static volatile String activeDraftKey;
    private static volatile Snapshot activeSnapshot;
    private static boolean savedSnapshotsLoaded;
    private static volatile SharedPreferences preferencesForTest;

    private LocketCaptionTags() {}

    /** Hook: MainActivity.onCreate. */
    public static void apply(Activity activity) {
        LocketCaptureBridge.addListener(LISTENER);
        LocketNowPlaying.addListener(TRACK_LISTENER);
    }

    private static void onCapture(boolean underReview) {
        String draftKey = null;
        if (underReview) {
            Object id = LocketCaptureBridge.draftId();
            draftKey = id == null ? null : String.valueOf(id);
        }
        handleCaptureState(underReview, draftKey, LocketSpoofs.nowMillis(), currentStreakDays(),
                LocketNowPlaying.currentTitle(), LocketNowPlaying.currentArtist(),
                LocketNowPlaying.currentAlbum());
    }

    private static void onTrackChanged() {
        if (LocketSettings.CAPTION_TAGS.isActive()) {
            LocketCaptionPresets.refreshBattery();
        }
    }

    static void handleCaptureState(boolean underReview, String draftKey, long nowMillis, long streakDays) {
        handleCaptureState(underReview, draftKey, nowMillis, streakDays, "", "", "");
    }

    static void handleCaptureState(boolean underReview, String draftKey, long nowMillis, long streakDays,
            String song, String artist, String album) {
        boolean changed;
        synchronized (LOCK) {
            if (underReview) {
                Snapshot snapshot = draftKey == null ? null : DRAFT_SNAPSHOTS.get(draftKey);
                if (snapshot == null) {
                    snapshot = new Snapshot(nowMillis, streakDays, song, artist, album);
                    if (draftKey != null) {
                        putBounded(DRAFT_SNAPSHOTS, draftKey, snapshot);
                    }
                }
                changed = !reviewing || activeSnapshot != snapshot;
                reviewing = true;
                activeDraftKey = draftKey;
                activeSnapshot = snapshot;
            } else {
                changed = reviewing || activeSnapshot != null;
                reviewing = false;
                activeDraftKey = null;
                activeSnapshot = null;
            }
        }
        if (changed) {
            LocketCaptionPresets.refreshBattery();
        }
    }

    /** Called after Moment drafts saves the active capture; binds the snapshot to the saved draft id. */
    public static void onDraftSaved(String savedDraftId) {
        if (savedDraftId == null || savedDraftId.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            Snapshot snapshot = activeSnapshot;
            if (snapshot == null) {
                return;
            }
            putBounded(SAVED_SNAPSHOTS, savedDraftId, snapshot);
            persistSavedLocked();
        }
    }

    /** Called before a saved draft is installed with a fresh runtime draft id. */
    public static void onDraftReloaded(String newDraftId, String savedDraftId) {
        if (newDraftId == null || newDraftId.isEmpty()
                || savedDraftId == null || savedDraftId.isEmpty()) {
            return;
        }
        synchronized (LOCK) {
            ensureSavedLoadedLocked();
            Snapshot snapshot = SAVED_SNAPSHOTS.get(savedDraftId);
            if (snapshot != null) {
                putBounded(DRAFT_SNAPSHOTS, newDraftId, snapshot);
            }
        }
    }

    private static void putBounded(LinkedHashMap<String, Snapshot> map, String key, Snapshot snapshot) {
        map.put(key, snapshot);
        while (map.size() > MAX_CACHED_SNAPSHOTS) {
            Iterator<String> it = map.keySet().iterator();
            if (!it.hasNext()) {
                break;
            }
            it.next();
            it.remove();
        }
    }

    private static SharedPreferences preferences() {
        SharedPreferences override = preferencesForTest;
        return override != null ? override : LocketPreferences.get();
    }

    private static void ensureSavedLoadedLocked() {
        if (savedSnapshotsLoaded) {
            return;
        }
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return;
        }
        savedSnapshotsLoaded = true;
        String raw = prefs.getString(SNAPSHOT_PREF_KEY, null);
        if (raw == null || raw.isEmpty()) {
            return;
        }
        try {
            JSONArray entries = new JSONArray(raw);
            for (int i = 0; i < entries.length() && SAVED_SNAPSHOTS.size() < MAX_CACHED_SNAPSHOTS; i++) {
                JSONObject item = entries.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String id = item.optString("id", "");
                long millis = item.optLong("ms", -1L);
                long streak = item.optLong("streak", -1L);
                if (id.isEmpty() || millis <= 0L || streak < 0L) {
                    continue;
                }
                putBounded(SAVED_SNAPSHOTS, id, new Snapshot(millis, streak,
                        item.optString("song", ""), item.optString("artist", ""),
                        item.optString("album", "")));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void persistSavedLocked() {
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return;
        }
        try {
            JSONArray entries = new JSONArray();
            for (Map.Entry<String, Snapshot> entry : SAVED_SNAPSHOTS.entrySet()) {
                JSONObject item = new JSONObject();
                item.put("id", entry.getKey());
                item.put("ms", entry.getValue().millis);
                item.put("streak", entry.getValue().streakDays);
                item.put("song", entry.getValue().song);
                item.put("artist", entry.getValue().artist);
                item.put("album", entry.getValue().album);
                entries.put(item);
            }
            prefs.edit().putString(SNAPSHOT_PREF_KEY, entries.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    /** True when the text uses any dynamic placeholder. */
    static boolean hasPlaceholder(String text) {
        if (text == null) {
            return false;
        }
        return text.contains(LocketBatteryTag.PLACEHOLDER)
                || text.contains(TIME_PLACEHOLDER)
                || text.contains(DATE_PLACEHOLDER)
                || text.contains(STREAK_PLACEHOLDER)
                || text.contains(SONG_PLACEHOLDER)
                || text.contains(ARTIST_PLACEHOLDER)
                || text.contains(ALBUM_PLACEHOLDER);
    }

    /** Fills battery and, when the dynamic-tag patch is active, time/date/streak. */
    static String fill(String text) {
        if (text == null) {
            return null;
        }
        String result = LocketBatteryTag.fill(text);
        if (!LocketSettings.CAPTION_TAGS.isActive()) {
            return result;
        }
        Snapshot snapshot;
        synchronized (LOCK) {
            snapshot = activeSnapshot;
        }
        long millis = snapshot != null ? snapshot.millis : LocketSpoofs.nowMillis();
        long streak = snapshot != null ? snapshot.streakDays : currentStreakDays();
        String song = snapshot != null ? snapshot.song : LocketNowPlaying.currentTitle();
        String artist = snapshot != null ? snapshot.artist : LocketNowPlaying.currentArtist();
        String album = snapshot != null ? snapshot.album : LocketNowPlaying.currentAlbum();
        return fillAt(result, millis, streak, song, artist, album, TimeZone.getDefault());
    }

    /** Pure placeholder replacement for tests. */
    static String fillAt(String text, long epochMillis, long streakDays, TimeZone zone) {
        return fillAt(text, epochMillis, streakDays, "", "", "", zone);
    }

    static String fillAt(String text, long epochMillis, long streakDays, String song, String artist,
            String album, TimeZone zone) {
        if (text == null) {
            return null;
        }
        String result = text;
        String safeSong = song == null ? "" : song;
        String safeArtist = artist == null ? "" : artist;
        String safeAlbum = album == null ? "" : album;
        if (result.contains(SONG_PLACEHOLDER)) {
            result = result.replace(SONG_PLACEHOLDER, safeSong);
        }
        if (result.contains(ARTIST_PLACEHOLDER)) {
            result = result.replace(ARTIST_PLACEHOLDER, safeArtist);
        }
        if (result.contains(ALBUM_PLACEHOLDER)) {
            result = result.replace(ALBUM_PLACEHOLDER, safeAlbum);
        }
        if (result.contains(TIME_PLACEHOLDER)) {
            result = result.replace(TIME_PLACEHOLDER, format("HH:mm", epochMillis, zone));
        }
        if (result.contains(DATE_PLACEHOLDER)) {
            result = result.replace(DATE_PLACEHOLDER, format("dd/MM/yyyy", epochMillis, zone));
        }
        if (result.contains(STREAK_PLACEHOLDER)) {
            result = result.replace(STREAK_PLACEHOLDER, formatStreak(streakDays));
        }
        return result;
    }

    static String format(String pattern, long epochMillis, TimeZone zone) {
        SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
        format.setTimeZone(zone);
        return format.format(new Date(epochMillis));
    }

    static String formatStreak(long days) {
        return days > 0L ? LocketStrings.t("locket.d_days", days) : "?";
    }

    private static long currentStreakDays() {
        long real = LocketStreakKeeper.currentStreakDays();
        long shown = LocketSpoofs.spoofStreakCount(real);
        return shown > 0L ? shown : real;
    }

    static long activeMillisForTest() {
        synchronized (LOCK) {
            return activeSnapshot == null ? -1L : activeSnapshot.millis;
        }
    }

    static long activeStreakForTest() {
        synchronized (LOCK) {
            return activeSnapshot == null ? -1L : activeSnapshot.streakDays;
        }
    }

    static void setPreferencesForTest(SharedPreferences prefs) {
        preferencesForTest = prefs;
    }

    /** Clears in-memory state while keeping persisted snapshots (simulates an app restart). */
    static void resetInMemoryForTest() {
        synchronized (LOCK) {
            DRAFT_SNAPSHOTS.clear();
            SAVED_SNAPSHOTS.clear();
            activeDraftKey = null;
            activeSnapshot = null;
            reviewing = false;
            savedSnapshotsLoaded = false;
        }
    }

    static void resetForTest() {
        resetInMemoryForTest();
        synchronized (LOCK) {
            SharedPreferences prefs = preferencesForTest;
            if (prefs != null) {
                prefs.edit().remove(SNAPSHOT_PREF_KEY).commit();
            }
            preferencesForTest = null;
            activeDraftKey = null;
        }
    }
}
