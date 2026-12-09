package oto.queue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

public final class GenreOrder {
    private GenreOrder() {}

    public static <T> void arrange(List<T> songs, int selected, Function<T, List<String>> genres, Random random) {
        T seed = songs.get(selected);
        Set<String> seedGenres = new HashSet<>();
        for (String genre : genres.apply(seed)) {
            String name = normalize(genre);
            if (!name.isEmpty() && !"unknown".equals(name) && !"<unknown>".equals(name)) seedGenres.add(name);
        }
        List<T> similar = new ArrayList<>();
        List<T> others = new ArrayList<>();
        for (int i = 0; i < songs.size(); i++) {
            if (i == selected) continue;
            T song = songs.get(i);
            boolean match = !seedGenres.isEmpty()
                    && genres.apply(song).stream().anyMatch(genre -> seedGenres.contains(normalize(genre)));
            (match ? similar : others).add(song);
        }
        Collections.shuffle(similar, random);
        Collections.shuffle(others, random);
        songs.clear();
        songs.add(seed);
        songs.addAll(similar);
        songs.addAll(others);
    }

    private static String normalize(String genre) {
        return genre == null ? "" : genre.trim().toLowerCase(Locale.ROOT);
    }
}
