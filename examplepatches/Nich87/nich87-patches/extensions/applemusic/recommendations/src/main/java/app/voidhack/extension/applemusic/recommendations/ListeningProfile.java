package app.voidhack.extension.applemusic.recommendations;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.genreId;
import static app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.key;

public final class ListeningProfile {
    private final Map<String, Double> artists = new LinkedHashMap<>();
    private final Map<String, Double> genres = new LinkedHashMap<>();
    private final Map<String, String> names = new LinkedHashMap<>();
    private final Set<String> played = new HashSet<>();
    private final Map<String, Long> genrePlays = new LinkedHashMap<>();
    private long classifiedPlays;
    private final long now = System.currentTimeMillis();

    public void add(String id, String artist, String title, String genre, long plays, long lastPlayed) {
        if (plays <= 0) return;
        if (!id.isEmpty()) played.add(id);
        if (!artist.isEmpty() && !title.isEmpty()) played.add(key(artist) + "\n" + key(title));
        // A month halves the recency bonus. Keep older favorites relevant without
        // letting one track with a large lifetime counter dominate recent plays.
        double days = Math.max(0, now - lastPlayed) / 86400000.0;
        double weight = Math.log1p(plays) * (1 + 2 * Math.pow(0.5, days / 30));
        if (!artist.trim().isEmpty()) {
            String k = key(artist);
            artists.merge(k, weight, Double::sum);
            names.putIfAbsent(k, artist.trim());
        }
        String g = genreKey(genre);
        if (!g.isEmpty()) {
            genres.merge(g, weight, Double::sum);
            genrePlays.merge(g, plays, Long::sum);
            classifiedPlays += plays;
            names.putIfAbsent("genre:" + g, genre.trim());
        }
    }

    static String genreKey(String genre) {
        int id = genreId(genre);
        if (id != 0) return Integer.toString(id);
        String name = key(genre);
        return name.equals("music") || name.equals("ミュージック") ? "" : name;
    }

    public boolean isEmpty() { return artists.isEmpty() && genres.isEmpty(); }
    boolean heard(String id, String artistTitle) { return played.contains(id) || played.contains(artistTitle); }
    boolean familiar(String name) { return artists.containsKey(key(name)); }
    public double genreShare(String genre) {
        return classifiedPlays == 0 ? 0 : (double) genrePlays.getOrDefault(genreKey(genre), 0L) / classifiedPlays;
    }

    public List<String> artists() { return top(artists, ""); }
    public List<String> genres() { return top(genres, "genre:"); }

    public List<String> frequentGenres() { return top(genrePlays, "genre:"); }

    private List<String> top(Map<String, ? extends Number> weights, String prefix) {
        List<String> keys = new ArrayList<>(weights.keySet());
        keys.sort((a, b) -> Double.compare(weights.get(b).doubleValue(), weights.get(a).doubleValue()));
        List<String> result = new ArrayList<>();
        for (String k : keys) {
            result.add(names.get(prefix + k));
            if (result.size() == 3) break;
        }
        return result;
    }
}
