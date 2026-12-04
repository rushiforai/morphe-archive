/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;

public class DiscordPresenceTest {
    private static final long START = 1_700_000_000_000L;
    private static final DiscordTrack TRACK = new DiscordTrack("Song", "Artist", "Album", "abc123", 200_000);

    @Test
    public void aPlayingTrackHasTheStartAndTheEndOfTheTrack() throws JSONException {
        JSONObject activity = listening(TRACK, true, "image", false, options("{song.name}", "{artist.name}"));

        JSONObject timestamps = activity.getJSONObject("timestamps");
        assertEquals(START, timestamps.getLong("start"));
        assertEquals(START + 200_000, timestamps.getLong("end"));
        assertEquals(2, activity.getInt("type"));
        assertEquals("Song", activity.getString("details"));
        assertEquals("Artist", activity.getString("state"));
        assertEquals("https://music.youtube.com/watch?v=abc123", activity.getString("details_url"));
    }

    @Test
    public void aTrackOfUnknownLengthHasNoEndTime() throws JSONException {
        DiscordTrack live = new DiscordTrack("Song", "Artist", "", "abc123", 0);

        JSONObject timestamps = listening(live, true, null, false, defaultOptions()).getJSONObject("timestamps");

        assertTrue(timestamps.has("start"));
        assertFalse(timestamps.has("end"));
    }

    @Test
    public void aPausedTrackHasNoTimestamps() throws JSONException {
        assertFalse(listening(TRACK, false, null, false, defaultOptions()).has("timestamps"));
    }

    @Test
    public void timestampsCanBeTurnedOff() throws JSONException {
        PresenceOptions options = new PresenceOptions(DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC,
                "{song.name}", "{artist.name}", false, false, false, "Listen", true);

        assertFalse(listening(TRACK, true, null, false, options).has("timestamps"));
    }

    @Test
    public void theGatewayGetsTheApplicationAndTheDiscordAppDoesNot() throws JSONException {
        assertEquals(DiscordApplication.APPLICATION_ID,
                listening(TRACK, true, null, false, defaultOptions()).getString("application_id"));
        assertFalse(listening(TRACK, true, null, true, defaultOptions()).has("application_id"));
    }

    @Test
    public void theButtonHasTheGatewayFormOrTheDiscordAppForm() throws JSONException {
        final String url = "https://music.youtube.com/watch?v=abc123";

        JSONObject gateway = listening(TRACK, true, null, false, defaultOptions());
        assertEquals("Listen on YouTube Music", gateway.getJSONArray("buttons").getString(0));
        assertEquals(url, gateway.getJSONObject("metadata").getJSONArray("button_urls").getString(0));

        JSONObject local = listening(TRACK, true, null, true, defaultOptions());
        JSONObject button = local.getJSONArray("buttons").getJSONObject(0);
        assertEquals("Listen on YouTube Music", button.getString("label"));
        assertEquals(url, button.getString("url"));
        assertFalse(local.has("metadata"));
    }

    @Test
    public void noButtonIsShownIfTheUserTurnedItOffOrTheTrackHasNoId() throws JSONException {
        PresenceOptions noButtons = new PresenceOptions(DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC,
                "{song.name}", "{artist.name}", true, false, false, "Listen", true);
        assertFalse(listening(TRACK, true, null, false, noButtons).has("buttons"));

        DiscordTrack noId = new DiscordTrack("Song", "Artist", "Album", "", 1000);
        assertFalse(listening(noId, true, null, false, defaultOptions()).has("buttons"));
    }

    @Test
    public void theArtworkIsShownOnlyIfThereIsOne() throws JSONException {
        assertFalse(listening(TRACK, true, null, false, defaultOptions()).has("assets"));

        JSONObject assets = listening(TRACK, true, "mp:external/key", false, defaultOptions())
                .getJSONObject("assets");
        assertEquals("mp:external/key", assets.getString("large_image"));
        assertFalse(assets.has("large_text"));
    }

    @Test
    public void theAlbumNameIsTheTextOfTheArtworkIfTheUserWantsIt() throws JSONException {
        PresenceOptions withAlbum = new PresenceOptions(DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC,
                "{song.name}", "{artist.name}", true, true, true, "Listen", true);

        JSONObject assets = listening(TRACK, true, "image", false, withAlbum).getJSONObject("assets");
        assertEquals("Album", assets.getString("large_text"));

        DiscordTrack noAlbum = new DiscordTrack("Song", "Artist", "", "abc123", 1000);
        assertFalse(listening(noAlbum, true, "image", false, withAlbum).getJSONObject("assets").has("large_text"));
    }

    @Test
    public void templatesFillInTheTrackAndAnEmptyLineIsLeftOut() throws JSONException {
        JSONObject activity = listening(TRACK, true, null, false,
                options("{artist.name} - {song.name} ({album.name})", "  "));

        assertEquals("Artist - Song (Album)", activity.getString("details"));
        assertFalse(activity.has("state"));
    }

    @Test
    public void aPlaceholderInTheTrackIsNotFilledInAgain() {
        DiscordTrack tricky = new DiscordTrack("{artist.name}", "A$B\\C", "{song.name}", "id", 1000);

        assertEquals("{artist.name} by A$B\\C ({song.name})",
                DiscordPresence.renderTemplate("{song.name} by {artist.name} ({album.name})", tricky));
    }

    @Test
    public void aTemplateWithoutPlaceholdersIsShownAsItIs() {
        assertEquals("Now listening", DiscordPresence.renderTemplate("Now listening", TRACK));
        assertEquals("{song.title}", DiscordPresence.renderTemplate("{song.title}", TRACK));
    }

    @Test
    public void theActivityNameIsCutToTheLimit() throws JSONException {
        DiscordTrack longTitle = new DiscordTrack("x".repeat(200), "Artist", "", "id", 1000);
        PresenceOptions byTitle = new PresenceOptions(DiscordRpcPatch.ActivityName.SONG_TITLE,
                "{song.name}", "{artist.name}", true, false, false, "Listen", true);

        JSONObject activity = listening(longTitle, true, null, false, byTitle);

        assertEquals(128, activity.getString("name").length());
        assertEquals(128, activity.getString("details").length());
    }

    @Test
    public void theButtonLabelIsCutToTheLimit() throws JSONException {
        PresenceOptions longLabel = new PresenceOptions(DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC,
                "{song.name}", "{artist.name}", true, false, true, "y".repeat(50), true);

        JSONArray buttons = listening(TRACK, true, null, false, longLabel).getJSONArray("buttons");

        assertEquals(32, buttons.getString(0).length());
    }

    @Test
    public void cuttingNeverSplitsACharacterOfTwoChars() {
        // The emoji takes two chars, and the limit falls between them.
        final String emoji = "\uD83C\uDFB5";
        final String text = "a".repeat(127) + emoji + "tail";

        final String cut = DiscordPresence.truncate(text, 128);

        assertEquals("a".repeat(127), cut);
        assertEquals("short", DiscordPresence.truncate("short", 128));
        assertEquals("a".repeat(128), DiscordPresence.truncate("a".repeat(128), 128));
        assertEquals("a".repeat(126) + emoji, DiscordPresence.truncate("a".repeat(126) + emoji + "tail", 128));
    }

    @Test
    public void theGatewayUpdateKeepsTheStatusTheUserChose() throws JSONException {
        for (String status : new String[]{"online", "idle", "dnd", "invisible"}) {
            JSONObject data = new JSONObject(DiscordPresence.gatewayPresenceUpdate(
                    listening(TRACK, true, null, false, defaultOptions()), status)).getJSONObject("d");

            assertEquals(status, data.getString("status"));
            assertEquals(1, data.getJSONArray("activities").length());
        }
    }

    @Test
    public void theGatewayUpdateWithoutActivityRemovesThePresence() throws JSONException {
        JSONObject message = new JSONObject(DiscordPresence.gatewayPresenceUpdate(null, "dnd"));

        assertEquals(3, message.getInt("op"));
        assertEquals(0, message.getJSONObject("d").getJSONArray("activities").length());
        assertEquals("dnd", message.getJSONObject("d").getString("status"));
    }

    private static JSONObject listening(DiscordTrack track, boolean playing, String image, boolean local,
                                        PresenceOptions options) throws JSONException {
        return DiscordPresence.listening(track, playing, START, image, local, options);
    }

    private static PresenceOptions defaultOptions() {
        return options("{song.name}", "{artist.name}");
    }

    private static PresenceOptions options(String details, String state) {
        return new PresenceOptions(DiscordRpcPatch.ActivityName.YOUTUBE_MUSIC, details, state,
                true, false, true, "Listen on YouTube Music", true);
    }
}
