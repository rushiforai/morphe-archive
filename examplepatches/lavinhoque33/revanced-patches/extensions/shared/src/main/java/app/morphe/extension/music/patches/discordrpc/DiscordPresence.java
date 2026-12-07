/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5609
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.music.patches.discordrpc;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds the activity of the presence, and the gateway presence update payloads.
 * The local Discord app takes the same activity, with a few fields in another form.
 */
final class DiscordPresence {

    private static final int OPCODE_PRESENCE_UPDATE = 3;
    private static final int ACTIVITY_TYPE_LISTENING = 2;
    private static final String TRACK_URL = "https://music.youtube.com/watch?v=";
    private static final Pattern PLACEHOLDER = Pattern.compile("\\{(song|artist|album)\\.name\\}");

    // Field limits of Discord activities.
    private static final int MAX_TEXT_LENGTH = 128;
    private static final int MAX_BUTTON_LABEL_LENGTH = 32;

    private DiscordPresence() {
    }

    /**
     * @param image Artwork, or null to show no image: an asset key for the gateway,
     *              or the image URL for the local Discord app.
     * @param local If the activity is for the local Discord app.
     */
    static JSONObject listening(DiscordTrack track, boolean playing, long startTimeMs, @Nullable String image,
                                boolean local, PresenceOptions options) throws JSONException {
        final String trackUrl = TRACK_URL + track.videoId;
        JSONObject activity = new JSONObject()
                .put("name", truncate(options.activityName.getText(track), MAX_TEXT_LENGTH))
                .put("type", ACTIVITY_TYPE_LISTENING)
                // Makes the first line a link to the track.
                .put("details_url", trackUrl);
        if (!local) {
            // The local Discord app knows the application from the connection.
            activity.put("application_id", DiscordApplication.APPLICATION_ID);
        }

        putIfNotBlank(activity, "details", renderTemplate(options.detailsTemplate, track));
        putIfNotBlank(activity, "state", renderTemplate(options.stateTemplate, track));

        if (playing && options.showTimestamps) {
            JSONObject timestamps = new JSONObject().put("start", startTimeMs);
            if (track.durationMs > 0) {
                timestamps.put("end", startTimeMs + track.durationMs);
            }
            activity.put("timestamps", timestamps);
        }

        if (image != null) {
            JSONObject assets = new JSONObject().put("large_image", image);
            if (options.showAlbum) {
                putIfNotBlank(assets, "large_text", track.album);
            }
            activity.put("assets", assets);
        }

        if (options.showButtons && !track.videoId.isEmpty()) {
            final String label = truncate(options.buttonLabel, MAX_BUTTON_LABEL_LENGTH);
            if (local) {
                activity.put("buttons", new JSONArray().put(new JSONObject()
                        .put("label", label)
                        .put("url", trackUrl)));
            } else {
                activity.put("buttons", new JSONArray().put(label));
                activity.put("metadata", new JSONObject().put("button_urls",
                        new JSONArray().put(trackUrl)));
            }
        }

        return activity;
    }

    /**
     * @param activity The activity to show, or null to remove the track from the profile.
     * @param status   Status the user chose in Discord, so the update does not change it.
     */
    static String gatewayPresenceUpdate(@Nullable JSONObject activity, String status) throws JSONException {
        JSONArray activities = new JSONArray();
        if (activity != null) {
            activities.put(activity);
        }
        JSONObject data = new JSONObject()
                .put("since", 0)
                .put("activities", activities)
                .put("status", status)
                .put("afk", false);
        return new JSONObject()
                .put("op", OPCODE_PRESENCE_UPDATE)
                .put("d", data)
                .toString();
    }

    /**
     * Fills in the placeholders {song.name}, {artist.name} and {album.name}. A placeholder
     * in a track name is shown as it is, and not filled in again.
     */
    static String renderTemplate(String template, DiscordTrack track) {
        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuffer text = new StringBuffer();
        while (matcher.find()) {
            final String value = switch (matcher.group(1)) {
                case "song" -> track.title;
                case "artist" -> track.artist;
                default -> track.album;
            };
            matcher.appendReplacement(text, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(text);
        return text.toString();
    }

    private static void putIfNotBlank(JSONObject object, String key, String text) throws JSONException {
        if (!text.isBlank()) {
            object.put(key, truncate(text.trim(), MAX_TEXT_LENGTH));
        }
    }

    /**
     * @return The text with at most the length, without cutting a character that takes two chars in two.
     */
    static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) return text;
        int end = maxLength;
        if (Character.isHighSurrogate(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(0, end);
    }
}
