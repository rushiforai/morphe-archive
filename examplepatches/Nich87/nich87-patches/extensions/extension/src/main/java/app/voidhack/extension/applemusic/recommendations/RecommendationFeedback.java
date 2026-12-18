package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;

import static app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.key;
import static app.voidhack.extension.applemusic.recommendations.ListeningProfile.genreKey;

public final class RecommendationFeedback {
    private static final int LIMIT = 256;
    private final List<Vote> votes = new ArrayList<>();

    private static final class Vote {
        final String id, artist, title, genre, artistTitle;
        final int value;

        Vote(String id, String artist, String title, String genre, int value) {
            this.id = id;
            this.artist = artist;
            this.title = key(title);
            this.artistTitle = key(artist) + "\n" + this.title;
            this.genre = genre;
            this.value = value;
        }

        boolean matches(String id, String artistTitle) {
            return this.id.equals(id) || this.artistTitle.equals(artistTitle);
        }
    }

    public RecommendationFeedback(String encoded) {
        if (encoded == null || encoded.isEmpty()) return;
        JSONArray rows;
        try {
            rows = new JSONArray(encoded);
        } catch (JSONException ignored) {
            return;
        }
        for (int i = Math.max(0, rows.length() - LIMIT); i < rows.length(); i++) {
            JSONArray row = rows.optJSONArray(i);
            if (row == null || row.length() != 5 || !(row.opt(0) instanceof String)
                    || !(row.opt(1) instanceof String) || !(row.opt(2) instanceof String)
                    || !(row.opt(3) instanceof String)) continue;
            Object value = row.opt(4);
            if (!Integer.valueOf(1).equals(value) && !Integer.valueOf(-1).equals(value)) continue;
            if (row.optString(0).isEmpty() || row.optString(1).trim().isEmpty()
                    || row.optString(2).trim().isEmpty()) continue;
            replace(new Vote(row.optString(0), row.optString(1), row.optString(2), row.optString(3), row.optInt(4)));
        }
    }

    public synchronized int rating(Song song) {
        for (Vote vote : votes) if (vote.matches(song.id, song.artistTitle)) return vote.value;
        return 0;
    }

    public synchronized void rate(Song song, int value) {
        if (value < -1 || value > 1) throw new IllegalArgumentException("Invalid song rating");
        replace(new Vote(song.id, song.artist, song.title, song.genre, value));
    }

    private void replace(Vote next) {
        votes.removeIf(old -> old.matches(next.id, next.artistTitle));
        if (next.value == 0) return;
        if (votes.size() == LIMIT) votes.remove(0);
        votes.add(next);
    }

    public synchronized boolean isEmpty() {
        return votes.isEmpty();
    }

    public synchronized String encode() {
        JSONArray rows = new JSONArray();
        for (Vote vote : votes) {
            rows.put(new JSONArray().put(vote.id).put(vote.artist)
                    .put(vote.title).put(vote.genre).put(vote.value));
        }
        return rows.toString();
    }

    synchronized Snapshot snapshot() {
        return new Snapshot(votes);
    }

    static final class Snapshot {
        private final Set<String> disliked = new HashSet<>();
        private final Map<String, Integer> artists = new HashMap<>();
        private final Map<String, Integer> genres = new HashMap<>();
        final List<String> likedArtists;

        private Snapshot(List<Vote> votes) {
            Map<String, String> names = new LinkedHashMap<>();
            for (int i = votes.size() - 1; i >= 0; i--) {
                Vote vote = votes.get(i);
                String artist = key(vote.artist);
                artists.merge(artist, vote.value, Integer::sum);
                String genre = genreKey(vote.genre);
                if (!genre.isEmpty()) genres.merge(genre, vote.value, Integer::sum);
                if (vote.value > 0) {
                    names.putIfAbsent(artist, vote.artist);
                } else {
                    disliked.add(vote.id);
                    disliked.add(vote.artistTitle);
                }
            }
            names.keySet().removeIf(artist -> artists.get(artist) <= 0);
            likedArtists = new ArrayList<>(names.keySet());
            likedArtists.sort((a, b) -> Integer.compare(artists.get(b), artists.get(a)));
            likedArtists.replaceAll(names::get);
        }

        boolean disliked(String id, String title) {
            return disliked.contains(id) || disliked.contains(title);
        }

        int artistScore(String artist) {
            return artists.getOrDefault(key(artist), 0);
        }

        int genreScore(String genre) {
            return genres.getOrDefault(genreKey(genre), 0);
        }

        double preference(Song song) {
            int artist = artistScore(song.artist);
            int genre = genreScore(song.genre);
            // More votes strengthen a preference with diminishing returns.
            return 1.5 * artist / (1 + Math.abs(artist)) + 0.75 * genre / (1 + Math.abs(genre));
        }
    }
}
