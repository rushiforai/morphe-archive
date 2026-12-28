package app.pebblepatches.extension.pdgalive;

import static app.pebblepatches.extension.pdgalive.PdgaPebbleProtocol.*;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

import app.pebblepatches.extension.pebble.PebbleDictionary;

/**
 * Converts the state from pebble-bridge.js, which already respects the watch's limits, into the
 * watchapp's dictionary format.
 */
final class StateEncoder {
    // Neither appears in text typed by a person.
    private static final char RECORD_SEPARATOR = '\u001E';

    private StateEncoder() {
    }

    static PebbleDictionary scorecard(JSONObject round) throws JSONException {
        return new PebbleDictionary()
                .putUInt8(KEY_MSG_TYPE, MSG_SCORECARD)
                .putInt32(KEY_ROUND_ID, round.getInt("id"))
                .putUInt8(KEY_HOLE_COUNT, round.getInt("holeCount"))
                .putUInt8(KEY_CURRENT_HOLE, round.getInt("currentHole"))
                .putUInt8(KEY_STARTING_HOLE, round.getInt("startingHole"))
                .putUInt8(KEY_FLAGS, round.getInt("flags"))
                .putUInt8(KEY_LAYOUT_COUNT, round.getInt("layoutCount"))
                .putBytes(KEY_PARS, bytes(round.getJSONArray("pars")))
                .putBytes(KEY_DISTANCES, shorts(round.getJSONArray("distances")))
                .putText(KEY_HOLE_LABELS, round.getString("labels"))
                .putBytes(KEY_HOLE_NOTES, bytes(round.getJSONArray("holeHasNotes")))
                .putUInt8(KEY_PLAYER_COUNT, round.getInt("playerCount"))
                .putBytes(KEY_PLAYER_IDS, ints(round.getJSONArray("playerIds")))
                .putText(KEY_PLAYER_NAMES, round.getString("names"))
                .putBytes(KEY_PLAYER_LAYOUTS, bytes(round.getJSONArray("playerLayouts")))
                .putBytes(KEY_PLAYER_FLAGS, bytes(round.getJSONArray("playerFlags")))
                .putBytes(KEY_PLAYER_SCORES, bytes(round.getJSONArray("scores")));
    }

    static PebbleDictionary holeNotes(JSONObject round, int textLimit) throws JSONException {
        return new PebbleDictionary()
                .putUInt8(KEY_MSG_TYPE, MSG_HOLE_NOTES)
                .putInt32(KEY_ROUND_ID, round.getInt("id"))
                .putUInt8(KEY_HOLE, round.getInt("currentHole"))
                .putText(KEY_TEXT, truncate(round.getString("notes"), textLimit));
    }

    /** Newest first. Older messages that don't fit are left out. */
    static PebbleDictionary messages(JSONArray messages, int textLimit) throws JSONException {
        StringBuilder text = new StringBuilder();
        int count = 0;
        int size = 0;
        for (; count < messages.length(); count++) {
            JSONObject message = messages.getJSONObject(count);
            String record = message.getString("time") + '\n' + message.getString("text");
            record = truncate(record.replace(RECORD_SEPARATOR, ' '), textLimit / 2);
            int recordSize = record.getBytes(StandardCharsets.UTF_8).length + 1;
            if (size + recordSize > textLimit) break;
            size += recordSize;
            if (count > 0) text.append(RECORD_SEPARATOR);
            text.append(record);
        }

        JSONArray ids = new JSONArray();
        byte[] flags = new byte[count];
        for (int i = 0; i < count; i++) {
            ids.put(messages.getJSONObject(i).getInt("id"));
            flags[i] = (byte) messages.getJSONObject(i).getInt("flags");
        }
        return new PebbleDictionary()
                .putUInt8(KEY_MSG_TYPE, MSG_MESSAGES)
                .putBytes(KEY_MESSAGE_IDS, ints(ids))
                .putBytes(KEY_MESSAGE_FLAGS, flags)
                .putText(KEY_TEXT, text.toString());
    }

    /** In hole order. The last ones that don't fit are left out. */
    static PebbleDictionary conflicts(int roundId, JSONArray conflicts, int textLimit) throws JSONException {
        StringBuilder text = new StringBuilder();
        JSONArray holes = new JSONArray();
        JSONArray playerIds = new JSONArray();
        int size = 0;
        for (int i = 0; i < conflicts.length(); i++) {
            JSONObject conflict = conflicts.getJSONObject(i);
            String record = conflict.getString("text").replace(RECORD_SEPARATOR, ' ');
            size += record.getBytes(StandardCharsets.UTF_8).length + 1;
            if (size > textLimit / 2) break;
            if (i > 0) text.append(RECORD_SEPARATOR);
            text.append(record);
            holes.put(conflict.getInt("hole"));
            playerIds.put(conflict.getInt("playerId"));
        }
        return new PebbleDictionary()
                .putUInt8(KEY_MSG_TYPE, MSG_CONFLICTS)
                .putInt32(KEY_ROUND_ID, roundId)
                .putBytes(KEY_CONFLICT_HOLES, bytes(holes))
                .putBytes(KEY_PLAYER_IDS, ints(playerIds))
                .putText(KEY_TEXT, text.toString());
    }

    private static byte[] bytes(JSONArray values) throws JSONException {
        byte[] result = new byte[values.length()];
        for (int i = 0; i < result.length; i++) result[i] = (byte) values.getInt(i);
        return result;
    }

    private static byte[] shorts(JSONArray values) throws JSONException {
        byte[] result = new byte[values.length() * 2];
        for (int i = 0; i < values.length(); i++) {
            result[i * 2] = (byte) values.getInt(i);
            result[i * 2 + 1] = (byte) (values.getInt(i) >> 8);
        }
        return result;
    }

    private static byte[] ints(JSONArray values) throws JSONException {
        byte[] result = new byte[values.length() * 4];
        for (int i = 0; i < result.length; i++) result[i] = (byte) (values.getInt(i / 4) >> (8 * (i % 4)));
        return result;
    }

    private static String truncate(String text, int maxBytes) {
        if (text.getBytes(StandardCharsets.UTF_8).length <= maxBytes) return text;
        String suffix = "\n(More on phone)";
        int end = text.length();
        while (text.substring(0, end).getBytes(StandardCharsets.UTF_8).length > maxBytes - suffix.length()) {
            end = text.offsetByCodePoints(end, -1);
        }
        return text.substring(0, end) + suffix;
    }
}
