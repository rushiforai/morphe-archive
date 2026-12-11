/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 */

package app.morphe.extension.youtube.patches.player.session;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class PlaybackSessionSnapshotTest {
    private static final String ACCOUNT = "9f86d081884c7d659a2feaa0c55ad015";
    private static final String VIDEO = "dQw4w9WgXcQ";

    private static PlaybackSessionSnapshot snapshot(long position, String playlist) {
        return new PlaybackSessionSnapshot(ACCOUNT, VIDEO, position, playlist, 1_700_000_000_000L);
    }

    @Test
    public void roundTripKeepsEveryValueToTheMillisecond() throws JSONException {
        PlaybackSessionSnapshot original = snapshot(123_456_789L, "PLrAXtmErZgOeiKm4sgNOknGvNjby9efdf");

        PlaybackSessionSnapshot restored = PlaybackSessionSnapshot.fromJson(original.toJson());

        assertEquals(original, restored);
    }

    @Test
    public void sessionWithoutPlaylistRoundTrips() throws JSONException {
        PlaybackSessionSnapshot restored = PlaybackSessionSnapshot.fromJson(snapshot(0, "").toJson());

        assertEquals("", restored.playlistId());
        assertEquals(0, restored.positionMs());
    }

    @Test
    public void samePositionWrittenAtAnotherTimeIsTheSameSession() {
        PlaybackSessionSnapshot first = snapshot(5_000, "");
        PlaybackSessionSnapshot later = new PlaybackSessionSnapshot(ACCOUNT, VIDEO, 5_000, "", 1_700_000_999_000L);

        assertTrue(first.sameSession(later));
        assertFalse(first.sameSession(snapshot(5_001, "")));
        assertFalse(first.sameSession(null));
    }

    @Test
    public void unknownVersionIsRejected() throws JSONException {
        JSONObject json = new JSONObject(snapshot(1, "").toJson()).put("version", 2);

        assertThrows(JSONException.class, () -> PlaybackSessionSnapshot.fromJson(json.toString()));
    }

    @Test
    public void valuesThatCannotBeRestoredAreRejectedWhenRead() throws JSONException {
        String valid = snapshot(1, "").toJson();
        for (String[] bad : new String[][]{
                {"video", "short"},
                {"video", "has space!!"},
                {"video", "dQw4w9WgXcQ/../x"},
                {"playlist", "bad playlist"},
                {"playlist", "x"},
                {"account", ""},
        }) {
            String json = new JSONObject(valid).put(bad[0], bad[1]).toString();
            assertThrows(bad[0] + "=" + bad[1], JSONException.class, () -> PlaybackSessionSnapshot.fromJson(json));
        }
        assertThrows(JSONException.class, () ->
                PlaybackSessionSnapshot.fromJson(new JSONObject(valid).put("position", -1).toString()));
        assertThrows(JSONException.class, () ->
                PlaybackSessionSnapshot.fromJson(new JSONObject(valid).put("savedAt", 0).toString()));
    }

    @Test
    public void missingFieldsAreRejected() throws JSONException {
        for (String field : new String[]{"version", "account", "video", "position", "savedAt"}) {
            String json = removeField(snapshot(1, "").toJson(), field);
            assertThrows(field, JSONException.class, () -> PlaybackSessionSnapshot.fromJson(json));
        }
        assertThrows(JSONException.class, () -> PlaybackSessionSnapshot.fromJson("not json"));
    }

    @Test
    public void playlistIsOptionalInTheFile() throws JSONException {
        String json = removeField(snapshot(1, "").toJson(), "playlist");

        assertEquals("", PlaybackSessionSnapshot.fromJson(json).playlistId());
    }

    @Test
    public void constructorChecksVideoId() {
        assertTrue(PlaybackSessionSnapshot.isVideoId(VIDEO));
        assertFalse(PlaybackSessionSnapshot.isVideoId(""));
        assertFalse(PlaybackSessionSnapshot.isVideoId(null));
        assertThrows(IllegalArgumentException.class, () ->
                new PlaybackSessionSnapshot(ACCOUNT, "", 0, "", 1));
    }

    private static String removeField(String json, String field) throws JSONException {
        JSONObject object = new JSONObject(json);
        object.remove(field);
        return object.toString();
    }
}
