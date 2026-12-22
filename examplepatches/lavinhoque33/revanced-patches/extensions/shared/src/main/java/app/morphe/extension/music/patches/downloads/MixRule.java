/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import app.morphe.extension.music.patches.downloads.MixEngine.Play;
import app.morphe.extension.music.patches.downloads.MixEngine.Song;

/**
 * A smart mix the user saved: the downloads that pass every condition, in the chosen order, cut to the chosen size.
 * A condition that is not set passes every song. {@code artists} holds lower case artist names and {@code lists} the
 * ids of downloaded playlists and albums; a song passes either when it matches one entry. {@code maxPlays} is -1
 * when unset, and 0 keeps the songs never played. {@code limitMinutes} is 0 when the mix is sized by songs alone.
 */
record MixRule(String id, String name, List<String> artists, List<String> lists, long minDurationMs,
               long maxDurationMs, int addedWithinDays, int notPlayedDays, int minPlays, int maxPlays,
               int limitSongs, int limitMinutes, Order order) {
    enum Order {
        /** A random order with the artists spread out. */
        SHUFFLE,
        /** The latest downloads first. */
        NEWEST,
        MOST_PLAYED,
        LEAST_PLAYED
    }

    static MixRule create(String id) {
        return new MixRule(id, "", List.of(), List.of(), 0, 0, 0, 0, 0, -1, MixEngine.DEFAULT_SONGS, 0,
                Order.SHUFFLE);
    }

    MixRule withName(String value) {
        return new MixRule(id, value, artists, lists, minDurationMs, maxDurationMs, addedWithinDays, notPlayedDays,
                minPlays, maxPlays, limitSongs, limitMinutes, order);
    }

    MixRule withArtists(List<String> value) {
        return new MixRule(id, name, value, lists, minDurationMs, maxDurationMs, addedWithinDays, notPlayedDays,
                minPlays, maxPlays, limitSongs, limitMinutes, order);
    }

    MixRule withLists(List<String> value) {
        return new MixRule(id, name, artists, value, minDurationMs, maxDurationMs, addedWithinDays, notPlayedDays,
                minPlays, maxPlays, limitSongs, limitMinutes, order);
    }

    MixRule withLength(long minMs, long maxMs) {
        return new MixRule(id, name, artists, lists, minMs, maxMs, addedWithinDays, notPlayedDays, minPlays,
                maxPlays, limitSongs, limitMinutes, order);
    }

    MixRule withAddedWithinDays(int days) {
        return new MixRule(id, name, artists, lists, minDurationMs, maxDurationMs, days, notPlayedDays, minPlays,
                maxPlays, limitSongs, limitMinutes, order);
    }

    MixRule withNotPlayedDays(int days) {
        return new MixRule(id, name, artists, lists, minDurationMs, maxDurationMs, addedWithinDays, days, minPlays,
                maxPlays, limitSongs, limitMinutes, order);
    }

    MixRule withPlays(int least, int most) {
        return new MixRule(id, name, artists, lists, minDurationMs, maxDurationMs, addedWithinDays, notPlayedDays,
                least, most, limitSongs, limitMinutes, order);
    }

    MixRule withSize(int songs, int minutes) {
        return new MixRule(id, name, artists, lists, minDurationMs, maxDurationMs, addedWithinDays, notPlayedDays,
                minPlays, maxPlays, songs, minutes, order);
    }

    MixRule withOrder(Order value) {
        return new MixRule(id, name, artists, lists, minDurationMs, maxDurationMs, addedWithinDays, notPlayedDays,
                minPlays, maxPlays, limitSongs, limitMinutes, value);
    }

    /** Whether a condition or the order asks for the plays the listening history counts. */
    boolean needsHistory() {
        return notPlayedDays > 0 || minPlays > 0 || maxPlays >= 0
                || order == Order.MOST_PLAYED || order == Order.LEAST_PLAYED;
    }

    List<Song> matches(List<Song> songs, Map<String, Play> plays, long now) {
        List<Song> result = new ArrayList<>();
        for (Song song : songs) {
            if (passes(song, MixEngine.playsOf(plays, song), now)) result.add(song);
        }
        return result;
    }

    private boolean passes(Song song, Play play, long now) {
        if (!artists.isEmpty() && Collections.disjoint(artists, MixEngine.artistsOf(song.artist()))) return false;
        if (!lists.isEmpty() && Collections.disjoint(lists, song.lists())) return false;
        if (minDurationMs > 0 && song.durationMs() < minDurationMs) return false;
        if (maxDurationMs > 0 && (song.durationMs() <= 0 || song.durationMs() > maxDurationMs)) return false;
        if (addedWithinDays > 0 && song.storedAt() < now - addedWithinDays * MixEngine.DAY_MS) return false;
        if (notPlayedDays > 0 && play.lastPlayedAt() > now - notPlayedDays * MixEngine.DAY_MS) return false;
        if (play.count() < minPlays) return false;
        return maxPlays < 0 || play.count() <= maxPlays;
    }

    /** The ids of the mix, in the order it plays. */
    List<String> build(List<Song> songs, Map<String, Play> plays, long now, Random random) {
        List<Song> matched = matches(songs, plays, now);
        Collections.shuffle(matched, random);
        int most = Math.max(1, Math.min(limitSongs, MixEngine.MAX_SONGS));
        List<Song> ordered = switch (order) {
            case SHUFFLE -> MixEngine.spread(matched, limitMinutes > 0 ? MixEngine.MAX_SONGS : most, null);
            case NEWEST -> sorted(matched, Comparator.comparingLong(Song::storedAt).reversed());
            case MOST_PLAYED -> sorted(matched,
                    Comparator.comparingInt((Song song) -> MixEngine.playsOf(plays, song).count()).reversed());
            case LEAST_PLAYED -> sorted(matched,
                    Comparator.comparingInt(song -> MixEngine.playsOf(plays, song).count()));
        };

        List<String> result = new ArrayList<>();
        long total = 0;
        long limitMs = limitMinutes * 60_000L;
        for (Song song : ordered) {
            boolean full = limitMinutes > 0 ? total >= limitMs || result.size() >= MixEngine.MAX_SONGS
                    : result.size() >= most;
            if (full) break;
            result.add(song.id());
            total += song.durationMs();
        }
        return result;
    }

    private static List<Song> sorted(List<Song> songs, Comparator<Song> order) {
        songs.sort(order);
        return songs;
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject().put("id", id).put("name", name).put("artists", new JSONArray(artists))
                .put("lists", new JSONArray(lists)).put("minDurationMs", minDurationMs)
                .put("maxDurationMs", maxDurationMs).put("addedWithinDays", addedWithinDays)
                .put("notPlayedDays", notPlayedDays).put("minPlays", minPlays).put("maxPlays", maxPlays)
                .put("limitSongs", limitSongs).put("limitMinutes", limitMinutes).put("order", order.name());
    }

    static MixRule fromJson(JSONObject json) throws JSONException {
        Order order;
        try {
            order = Order.valueOf(json.optString("order", Order.SHUFFLE.name()));
        } catch (IllegalArgumentException unknown) {
            order = Order.SHUFFLE;
        }
        return new MixRule(json.getString("id"), json.optString("name", ""), strings(json.optJSONArray("artists")),
                strings(json.optJSONArray("lists")), json.optLong("minDurationMs"), json.optLong("maxDurationMs"),
                json.optInt("addedWithinDays"), json.optInt("notPlayedDays"), json.optInt("minPlays"),
                json.optInt("maxPlays", -1), json.optInt("limitSongs", MixEngine.DEFAULT_SONGS),
                json.optInt("limitMinutes"), order);
    }

    private static List<String> strings(@Nullable JSONArray array) throws JSONException {
        if (array == null) return List.of();

        List<String> values = new ArrayList<>(array.length());
        for (int i = 0; i < array.length(); i++) values.add(array.getString(i));
        return values;
    }

    /** The saved mixes as the text the store keeps. */
    static String encode(List<MixRule> rules) throws JSONException {
        JSONArray array = new JSONArray();
        for (MixRule rule : rules) array.put(rule.toJson());
        return array.toString();
    }

    /** The saved mixes of the stored text; one that cannot be read is left out. */
    static List<MixRule> decode(@Nullable String text) {
        List<MixRule> rules = new ArrayList<>();
        if (text == null || text.isEmpty()) return rules;

        try {
            JSONArray array = new JSONArray(text);
            for (int i = 0; i < array.length(); i++) {
                JSONObject entry = array.optJSONObject(i);
                if (entry == null) continue;
                try {
                    rules.add(fromJson(entry));
                } catch (JSONException damaged) {
                    // One damaged mix does not take the others with it.
                }
            }
        } catch (JSONException damaged) {
            // Nothing readable was stored.
        }
        return rules;
    }
}
