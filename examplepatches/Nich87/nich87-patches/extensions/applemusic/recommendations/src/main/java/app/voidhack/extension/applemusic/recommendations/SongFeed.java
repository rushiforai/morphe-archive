package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;

import static app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.key;

public final class SongFeed {
    public enum Mix { GENRES, ARTISTS, DISCOVERY }

    public static final class Pick {
        public final Song song;
        public final String seed;
        public final boolean genre;
        public final boolean likedArtist;
        public final RecommendationEngine.Result relation;

        Pick(Song song, String seed, boolean genre, boolean likedArtist, RecommendationEngine.Result relation) {
            this.song = song;
            this.seed = seed;
            this.genre = genre;
            this.likedArtist = likedArtist;
            this.relation = relation;
        }
    }

    private final ListeningProfile profile;
    private final SongCache catalog;
    private final RecommendationFeedback.Snapshot feedback;
    private final List<String> artistSeeds;
    private final int round;
    public final Mix mix;
    private final Set<String> previous;
    private final Set<String> older;
    private final Consumer<List<Pick>> publish;
    private final Set<String> ids = new HashSet<>();
    private final Set<String> titles = new HashSet<>();
    private final Map<String, Integer> counts = new HashMap<>();

    public SongFeed(ListeningProfile profile, String country, File cacheDir, int round,
                    Set<String> previous, Set<String> older, Consumer<List<Pick>> publish) {
        this(profile, country, cacheDir, round, previous, older, new RecommendationFeedback(""), publish);
    }

    public SongFeed(ListeningProfile profile, String country, File cacheDir, int round,
                    Set<String> previous, Set<String> older, RecommendationFeedback feedback,
                    Consumer<List<Pick>> publish) {
        this(profile, new SongCache(cacheDir, new AppleMusicSearch(country,
                url -> new RecommendationHttp("").get(url))), round, previous, older, feedback, publish);
    }

    SongFeed(ListeningProfile profile, SongCache catalog, int round, Set<String> previous,
             Set<String> older, Consumer<List<Pick>> publish) {
        this(profile, catalog, round, previous, older, new RecommendationFeedback(""), publish);
    }

    SongFeed(ListeningProfile profile, SongCache catalog, int round, Set<String> previous,
             Set<String> older, RecommendationFeedback feedback, Consumer<List<Pick>> publish) {
        this.profile = profile;
        this.catalog = catalog;
        this.round = round;
        this.feedback = feedback.snapshot();
        this.artistSeeds = selectArtists();
        this.mix = Mix.values()[round % Mix.values().length];
        this.previous = previous;
        this.older = older;
        this.publish = publish;
    }

    // Publish complete batches in order. Later network replies never move a song
    // that the listener is about to tap or change the IDs behind a visible row.
    synchronized void add(List<Song> songs, String seed, boolean genre, RecommendationEngine.Result relation) {
        List<Song> sorted = new ArrayList<>(songs);
        // Rotate ties as well, so a large chart isn't limited to the same few tracks.
        Collections.rotate(sorted, -round * (genre ? 5 : 2));
        // Feedback breaks ties within each recency group. A repeat is still a fallback.
        sorted.sort(Comparator.comparingInt(this::recency)
                .thenComparing(Comparator.comparingDouble(this::score).reversed()));
        int limit = genre ? (mix == Mix.ARTISTS ? 3 : 5)
                : (mix == Mix.DISCOVERY && relation == null ? 1 : 2);
        List<Pick> picks = new ArrayList<>();
        boolean likedArtist = !genre && feedback.artistScore(seed) > 0;
        for (Song song : sorted) {
            String artist = key(song.artist);
            String title = song.artistTitle;
            if (feedback.disliked(song.id, title) || profile.heard(song.id, title)
                    || ids.contains(song.id) || titles.contains(title)
                    || counts.getOrDefault(artist, 0) >= 2) continue;
            ids.add(song.id);
            titles.add(title);
            counts.merge(artist, 1, Integer::sum);
            picks.add(new Pick(song, seed, genre, likedArtist, relation));
            if (picks.size() == limit) break;
        }
        if (!picks.isEmpty()) publish.accept(picks);
    }

    private int recency(Song song) {
        return song.seenIn(previous) ? 2 : song.seenIn(older) ? 1 : 0;
    }

    private double score(Song song) {
        boolean familiar = profile.familiar(song.artist);
        double bonus = 0;
        if (mix == Mix.ARTISTS && familiar) bonus = 1;
        if (mix != Mix.ARTISTS && !familiar) bonus = mix == Mix.DISCOVERY ? 1.25 : 0.25;
        return profile.genreShare(song.genre) + bonus + feedback.preference(song);
    }

    private List<String> selectArtists() {
        List<String> ranked = profile.artists();
        Collections.rotate(ranked, -round);
        ranked.sort(Comparator.comparingInt(feedback::artistScore).reversed());
        List<String> liked = feedback.likedArtists;
        if (!liked.isEmpty()) {
            // Reserve one of the two artist searches, including for likes outside history.
            int index = round % liked.size();
            String seed = liked.get(index);
            ranked.removeIf(name -> key(name).equals(key(seed)));
            ranked.add(0, seed);
            if (ranked.size() == 1 && liked.size() > 1) ranked.add(liked.get((index + 1) % liked.size()));
        }
        return ranked.subList(0, Math.min(2, ranked.size()));
    }

    public void fromHistory() throws InterruptedException {
        List<String> genres = profile.genres();
        genres.removeIf(genre -> AppleMusicSearch.genreId(genre) == 0);
        Collections.rotate(genres, -round);
        genres.sort(Comparator.comparingInt(feedback::genreScore).reversed());
        for (int i = 0; i < 2; i++) {
            if (mix == Mix.ARTISTS) lookup(artistSeeds, i, false);
            lookup(genres, i, true);
            if (mix != Mix.ARTISTS) lookup(artistSeeds, i, false);
        }
    }

    private void lookup(List<String> source, int index, boolean genre) throws InterruptedException {
        if (index >= source.size()) return;
        String seed = source.get(index);
        try {
            add(genre ? catalog.chart(seed) : catalog.find(seed, ""), seed, genre, null);
        } catch (IOException | JSONException ignored) {
            // Other seeds can still yield playable songs.
        }
    }

    public boolean fromRelatedArtists(String token) throws InterruptedException {
        boolean discogsFailed = false;
        Set<String> queried = new HashSet<>();
        for (String artist : artistSeeds) {
            RecommendationEngine.Response response;
            try {
                response = RecommendationEngine.recommend(artist, discogsFailed ? "" : token);
                discogsFailed |= response.discogsFailed;
            } catch (RecommendationEngine.DiscogsException e) {
                discogsFailed = true;
                continue;
            } catch (IOException | JSONException ignored) {
                continue;
            }
            int lookups = 0;
            List<RecommendationEngine.Result> matches = new ArrayList<>(response.items);
            if (token.isEmpty()) Collections.rotate(matches.subList(0, Math.min(6, matches.size())), -2 * round);
            for (RecommendationEngine.Result related : matches) {
                if (!queried.add(key(related.artist))) continue;
                try {
                    add(catalog.find(related.artist, related.album), artist, false, related);
                } catch (IOException | JSONException ignored) {
                    // A credit need not have a matching Apple Music release.
                }
                if (++lookups == 2) break;
            }
        }
        return discogsFailed;
    }
}
