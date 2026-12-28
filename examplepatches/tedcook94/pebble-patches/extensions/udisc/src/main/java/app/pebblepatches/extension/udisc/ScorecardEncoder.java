package app.pebblepatches.extension.udisc;

import static app.pebblepatches.extension.udisc.UDiscPebbleProtocol.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashSet;
import java.util.Set;

import app.pebblepatches.extension.pebble.PebbleDictionary;

/**
 * Converts UDisc's Wear OS scorecard JSON (ScorecardMessage) into the watchapp's dictionary format.
 */
final class ScorecardEncoder {
    private static final double FEET_PER_METER = 3.28084;
    private static final int MAX_NAME_LENGTH = 24;
    private static final int MAX_PLAYERS = 16;
    private static final int MAX_HOLES = 54;

    /**
     * The encoded round, plus what's needed to map the watch's indexes back to UDisc ids.
     */
    static final class Round {
        final String scorecardId;
        /** UDisc entry id for each player index on the watch. */
        final String[] entryIds;
        /** UDisc hole index for each hole position on the watch. */
        final int[] holeIndexes;
        final int startingHolePosition;
        final int firstUnscoredHolePosition;
        final PebbleDictionary dictionary;

        Round(String scorecardId, String[] entryIds, int[] holeIndexes, int startingHolePosition,
              int firstUnscoredHolePosition, PebbleDictionary dictionary) {
            this.scorecardId = scorecardId;
            this.entryIds = entryIds;
            this.holeIndexes = holeIndexes;
            this.startingHolePosition = startingHolePosition;
            this.firstUnscoredHolePosition = firstUnscoredHolePosition;
            this.dictionary = dictionary;
        }

        int id() {
            return scorecardId.hashCode();
        }

        /** Position of the player with the id that {@link #playerIds} sent, or -1. */
        int playerPositionOf(int playerId) {
            for (int i = 0; i < entryIds.length; i++) {
                if (entryIds[i].hashCode() == playerId) return i;
            }
            return -1;
        }

        int holePositionOf(int holeIndex) {
            for (int i = 0; i < holeIndexes.length; i++) {
                if (holeIndexes[i] == holeIndex) return i;
            }
            return -1;
        }
    }

    private ScorecardEncoder() {
    }

    /**
     * @return the encoded round, or null if the message has no active round.
     */
    static Round encode(JSONObject scorecard) {
        JSONArray holes = scorecard.optJSONArray("holes");
        JSONArray entries = scorecard.optJSONArray("entries");
        String scorecardId = scorecard.optString("id", "");
        if (holes == null || entries == null || holes.length() == 0 || entries.length() == 0
                || scorecardId.isEmpty()) {
            return null;
        }

        int holeCount = Math.min(holes.length(), MAX_HOLES);
        int playerCount = Math.min(entries.length(), MAX_PLAYERS);
        boolean feet = scorecard.optBoolean("showDistancesInFeet", true);

        int[] holeIndexes = new int[holeCount];
        byte[] pars = new byte[holeCount];
        byte[] distances = new byte[holeCount * 2];
        StringBuilder labels = new StringBuilder();
        boolean customLabels = false;
        int startingHoleIndex = scorecard.optInt("startingHoleIndex", 0);
        int startingHolePosition = 0;

        for (int h = 0; h < holeCount; h++) {
            JSONObject hole = holes.optJSONObject(h);
            if (hole == null) hole = new JSONObject();
            holeIndexes[h] = hole.optInt("holeIndex", h);
            if (holeIndexes[h] == startingHoleIndex) startingHolePosition = h;
            pars[h] = (byte) clamp(hole.optInt("par", 3), 0, 255);

            double meters = hole.optDouble("distanceInMeters", 0);
            int distance = Double.isNaN(meters) ? 0 : (int) Math.round(feet ? meters * FEET_PER_METER : meters);
            distance = clamp(distance, 0, 0xFFFF);
            distances[h * 2] = (byte) distance;
            distances[h * 2 + 1] = (byte) (distance >> 8);

            String label = oneLine(hole.optString("name", ""));
            if (label.isEmpty()) label = String.valueOf(h + 1);
            if (!label.equals(String.valueOf(h + 1))) customLabels = true;
            if (h > 0) labels.append('\n');
            labels.append(label);
        }

        String[] entryIds = new String[playerCount];
        StringBuilder names = new StringBuilder();
        byte[] scores = new byte[playerCount * holeCount];
        byte[] startingScores = new byte[playerCount];
        int firstUnscored = -1;

        for (int p = 0; p < playerCount; p++) {
            JSONObject entry = entries.optJSONObject(p);
            if (entry == null) entry = new JSONObject();
            entryIds[p] = entry.optString("id", "");
            if (p > 0) names.append('\n');
            names.append(truncate(oneLine(entry.optString("playerName", "?")), MAX_NAME_LENGTH));
            startingScores[p] = (byte) clamp(entry.optInt("startingScore", 0), -128, 127);

            JSONArray holeScores = entry.optJSONArray("scores");
            for (int h = 0; h < holeCount; h++) {
                JSONObject holeScore = holeScores == null ? null : holeScores.optJSONObject(h);
                int strokes = holeScore == null ? 0 : clamp(holeScore.optInt("strokes", 0), 0, 255);
                scores[p * holeCount + h] = (byte) strokes;
                if (strokes == 0 && (firstUnscored == -1 || h < firstUnscored)) firstUnscored = h;
            }
        }

        int flags = (feet ? FLAG_DISTANCES_IN_FEET : 0)
                | (scorecard.optBoolean("hideOverallScore", false) ? FLAG_HIDE_OVERALL_SCORE : 0)
                | (scorecard.optBoolean("orderPlayersByTeeOrder", false) ? FLAG_ORDER_BY_TEE_ORDER : 0);

        PebbleDictionary dictionary = new PebbleDictionary()
                .putUInt8(KEY_MSG_TYPE, MSG_SCORECARD)
                .putText(KEY_COURSE_NAME, truncate(oneLine(scorecard.optString("courseName", "")), 40))
                .putUInt8(KEY_HOLE_COUNT, holeCount)
                .putUInt8(KEY_PLAYER_COUNT, playerCount)
                .putUInt8(KEY_STARTING_HOLE, startingHolePosition)
                .putBytes(KEY_PARS, pars)
                .putBytes(KEY_DISTANCES, distances)
                .putUInt8(KEY_FLAGS, flags)
                .putText(KEY_PLAYER_NAMES, names.toString())
                .putBytes(KEY_PLAYER_SCORES, scores)
                .putBytes(KEY_PLAYER_START, startingScores);
        byte[] playerIds = playerIds(entryIds);
        if (playerIds != null) {
            dictionary.putInt32(KEY_ROUND_ID, scorecardId.hashCode()).putBytes(KEY_PLAYER_IDS, playerIds);
        }
        if (customLabels) dictionary.putText(KEY_HOLE_LABELS, labels.toString());

        return new Round(scorecardId, entryIds, holeIndexes, startingHolePosition,
                firstUnscored == -1 ? holeCount - 1 : firstUnscored, dictionary);
    }

    /** @return null if the ids can't tell the players apart; the watch then falls back to positions. */
    private static byte[] playerIds(String[] entryIds) {
        Set<Integer> seen = new HashSet<>();
        ByteBuffer ids = ByteBuffer.allocate(entryIds.length * 4).order(ByteOrder.LITTLE_ENDIAN);
        for (String entryId : entryIds) {
            if (!seen.add(entryId.hashCode())) return null;
            ids.putInt(entryId.hashCode());
        }
        return ids.array();
    }

    private static String oneLine(String text) {
        return text.replace('\n', ' ').replace('\r', ' ').trim();
    }

    private static String truncate(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
