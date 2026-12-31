/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
package me.toidicakhia.extension.locket.history;

import me.toidicakhia.extension.locket.friends.LocketFriendExtras;

/**
 * Immutable DTO extracted from Locket 2.6.2 {@code Lhm7} ({@code HistoryPhoto}) instances.
 */
public final class LocketHistoryMoment {

    public final String uid;
    public final String authorUid;
    public final String senderName;
    public final String thumbnailUrl;
    public final String videoUrl;
    public final String caption;
    public final String overlayText;
    public final long dateSeconds;
    public final boolean isOwn;
    public final boolean isVideo;

    public LocketHistoryMoment(String uid, String authorUid, String senderName, String thumbnailUrl, String videoUrl,
            String caption, String overlayText, long dateSeconds, boolean isOwn, boolean isVideo) {
        this.uid = safeTrim(uid);
        this.authorUid = safeTrim(authorUid);
        this.senderName = safeTrim(senderName);
        this.thumbnailUrl = safeTrim(thumbnailUrl);
        this.videoUrl = safeTrim(videoUrl);
        this.caption = safeTrim(caption);
        this.overlayText = safeTrim(overlayText);
        this.dateSeconds = Math.max(0L, dateSeconds);
        this.isOwn = isOwn;
        this.isVideo = isVideo || !this.videoUrl.isEmpty();
    }

    /** Returns the best downloadable HTTPS URL (video URL for video moments, else thumbnail URL). */
    public String downloadUrl() {
        if (isVideo && !videoUrl.isEmpty()) {
            return videoUrl;
        }
        return thumbnailUrl;
    }

    /** Returns epoch milliseconds derived from {@link #dateSeconds}. */
    public long timestampMs() {
        if (dateSeconds <= 0L) {
            return 0L;
        }
        // History data is external input; avoid wrapping a malformed far-future timestamp into
        // a negative value when converting seconds to milliseconds.
        return dateSeconds > Long.MAX_VALUE / 1000L ? Long.MAX_VALUE : dateSeconds * 1000L;
    }

    /**
     * Resolves the sender's display name honoring {@link LocketFriendExtras} custom nicknames if
     * active, otherwise falling back to {@link #senderName}, the known friend name, then the uid.
     */
    public String resolvedDisplayName() {
        String base = senderName.isEmpty() ? LocketHistoryBridge.resolveKnownFriendName(authorUid) : senderName;
        if (base.isEmpty()) {
            base = authorUid;
        }
        String nick = LocketFriendExtras.resolveDisplayName(authorUid, base);
        return (nick != null && !nick.trim().isEmpty()) ? nick.trim() : base;
    }

    private static String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }
}
