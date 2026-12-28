/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.youtube.settings.Settings;

/**
 * The videos the user has hidden. One video per line: the video id, and optionally a note after a space.
 * Deleting a line in the settings shows the video again.
 */
@SuppressWarnings("unused")
public final class HiddenVideos {

    private static final int MAX_VIDEOS = 2000;
    private static final int VIDEO_ID_LENGTH = 11;

    private static volatile String parsedFrom;
    private static volatile Set<String> parsedIds = Collections.emptySet();

    private HiddenVideos() {
    }

    public static boolean isHidden(@Nullable String videoId) {
        return videoId != null && Settings.HIDE_VIDEO.get() && ids().contains(videoId);
    }

    private static Set<String> ids() {
        String raw = Settings.HIDDEN_VIDEOS.get();
        //noinspection StringEquality
        if (raw != parsedFrom) {
            Set<String> ids = new HashSet<>();
            for (String line : raw.split("\n")) {
                String id = idOfLine(line);
                if (id.length() == VIDEO_ID_LENGTH) {
                    ids.add(id);
                }
            }
            parsedIds = ids;
            parsedFrom = raw;
        }
        return parsedIds;
    }

    private static String idOfLine(String line) {
        String trimmed = line.trim();
        final int space = trimmed.indexOf(' ');
        return space < 0 ? trimmed : trimmed.substring(0, space);
    }

    /**
     * Hides the video, or shows it again. The newest video is the first line.
     *
     * @return If the video is hidden now.
     */
    public static synchronized boolean toggle(String videoId, String note) {
        final boolean hide = !ids().contains(videoId);
        StringBuilder list = new StringBuilder();
        int count = 0;
        if (hide) {
            list.append(videoId);
            if (!note.isEmpty()) {
                list.append(' ').append(note.replace('\n', ' '));
            }
            count++;
        }
        for (String line : Settings.HIDDEN_VIDEOS.get().split("\n")) {
            String id = idOfLine(line);
            if (id.isEmpty() || id.equals(videoId) || count >= MAX_VIDEOS) {
                continue;
            }
            if (list.length() > 0) {
                list.append('\n');
            }
            list.append(line.trim());
            count++;
        }
        Settings.HIDDEN_VIDEOS.save(list.toString());
        return hide;
    }
}
