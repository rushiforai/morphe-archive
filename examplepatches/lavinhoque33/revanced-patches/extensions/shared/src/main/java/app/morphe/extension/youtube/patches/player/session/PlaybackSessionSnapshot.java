/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Continue watching on startup":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5436
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.player.session;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Pattern;

/**
 * The saved watch session: one regular video of one account, where it was and the server playlist it played in.
 * <p>
 * It holds no title, no channel and no credential. The account is a digest of the selected account.
 *
 * @param account    The digest of the account the session belongs to.
 * @param videoId    The video, never a Short or a live stream.
 * @param positionMs Where the video was, in milliseconds.
 * @param playlistId The server playlist the video played in, or empty.
 * @param savedAtMs  When the session was written, in epoch milliseconds. It is not part of {@link #sameSession}.
 */
public record PlaybackSessionSnapshot(String account, String videoId, long positionMs, String playlistId,
                                      long savedAtMs) {
    static final int VERSION = 1;

    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    private static final Pattern PLAYLIST_ID = Pattern.compile("[A-Za-z0-9_-]{2,64}");

    public PlaybackSessionSnapshot {
        if (account == null || account.isEmpty()) throw new IllegalArgumentException("No account");
        if (!isVideoId(videoId)) {
            throw new IllegalArgumentException("Not a video id");
        }
        if (positionMs < 0) throw new IllegalArgumentException("Negative position");
        if (playlistId == null || !playlistId.isEmpty() && !PLAYLIST_ID.matcher(playlistId).matches()) {
            throw new IllegalArgumentException("Not a playlist id");
        }
        if (savedAtMs <= 0) throw new IllegalArgumentException("Not saved yet");
    }

    public static boolean isVideoId(String id) {
        return id != null && VIDEO_ID.matcher(id).matches();
    }

    /**
     * @return If the other snapshot says the same about the session, whenever it was written. Writing it
     * again would only change the time.
     */
    public boolean sameSession(PlaybackSessionSnapshot other) {
        return other != null && account.equals(other.account) && videoId.equals(other.videoId)
                && positionMs == other.positionMs && playlistId.equals(other.playlistId);
    }

    public String toJson() throws JSONException {
        return new JSONObject()
                .put("version", VERSION)
                .put("savedAt", savedAtMs)
                .put("account", account)
                .put("video", videoId)
                .put("position", positionMs)
                .put("playlist", playlistId)
                .toString();
    }

    /**
     * @throws JSONException If the text is not a session of this version, which includes the values that
     *                       cannot be restored.
     */
    public static PlaybackSessionSnapshot fromJson(String json) throws JSONException {
        JSONObject object = new JSONObject(json);
        if (object.getInt("version") != VERSION) throw new JSONException("Unknown version");

        try {
            return new PlaybackSessionSnapshot(object.getString("account"), object.getString("video"),
                    object.getLong("position"), object.optString("playlist", ""), object.getLong("savedAt"));
        } catch (IllegalArgumentException ex) {
            throw new JSONException(ex.getMessage());
        }
    }
}
