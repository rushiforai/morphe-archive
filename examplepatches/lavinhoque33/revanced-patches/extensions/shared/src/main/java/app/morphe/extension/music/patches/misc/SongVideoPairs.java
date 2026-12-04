/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.music.patches.misc;

import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.isVideoId;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.settings.Settings;

/**
 * The songs and music videos that were confirmed as the two versions of one track, kept across restarts: the version
 * the app links to a track, or the one the user chose when several matched. A track whose version was only matched is
 * not kept, so a match this release would no longer make can not outlive it.
 *
 * <p>Every video is in one pair at most, and the oldest pairs are dropped first.
 */
final class SongVideoPairs {
    static final int MAX_PAIRS = 200;

    private static final String SEPARATOR = " ";
    private static final String LINE_END = "\n";

    @Nullable
    private static SongVideoPairs stored;

    /** Oldest first. */
    private final List<String[]> pairs = new ArrayList<>();

    static SongVideoPairs parse(@Nullable String text) {
        SongVideoPairs parsed = new SongVideoPairs();
        if (text == null) return parsed;

        for (String line : text.split(LINE_END)) {
            String[] ids = line.trim().split(SEPARATOR);
            if (ids.length == 2) parsed.add(ids[0], ids[1]);
        }
        return parsed;
    }

    String serialize() {
        StringBuilder text = new StringBuilder();
        for (String[] pair : pairs) {
            text.append(pair[0]).append(SEPARATOR).append(pair[1]).append(LINE_END);
        }
        return text.toString();
    }

    @Nullable
    String partnerOf(String videoId) {
        for (String[] pair : pairs) {
            if (pair[0].equals(videoId)) return pair[1];
            if (pair[1].equals(videoId)) return pair[0];
        }
        return null;
    }

    /**
     * @return If the pairs changed.
     */
    boolean remember(String first, String second) {
        if (!isVideoId(first) || !isVideoId(second) || first.equals(second)) return false;
        if (!pairs.isEmpty()) {
            String[] newest = pairs.get(pairs.size() - 1);
            if (newest[0].equals(first) && newest[1].equals(second)) return false;
        }

        add(first, second);
        return true;
    }

    private void add(String first, String second) {
        if (!isVideoId(first) || !isVideoId(second) || first.equals(second)) return;

        pairs.removeIf(pair -> pair[0].equals(first) || pair[1].equals(first)
                || pair[0].equals(second) || pair[1].equals(second));
        pairs.add(new String[]{first, second});
        if (pairs.size() > MAX_PAIRS) pairs.remove(0);
    }

    // region Stored in the settings

    @Nullable
    static synchronized String rememberedPartner(String videoId) {
        return stored().partnerOf(videoId);
    }

    static synchronized void rememberPair(String first, String second) {
        SongVideoPairs pairs = stored();
        if (pairs.remember(first, second)) Settings.AUDIO_VIDEO_SWITCH_PAIRS.save(pairs.serialize());
    }

    private static SongVideoPairs stored() {
        if (stored == null) stored = parse(Settings.AUDIO_VIDEO_SWITCH_PAIRS.get());
        return stored;
    }

    // endregion
}
