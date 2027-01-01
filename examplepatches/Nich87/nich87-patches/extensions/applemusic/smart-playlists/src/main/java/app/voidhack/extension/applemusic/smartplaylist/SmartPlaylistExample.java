package app.voidhack.extension.applemusic.smartplaylist;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** Help runs the example through the real rule evaluator. The editor shares its rule vocabulary. */
final class SmartPlaylistExample {
    enum Mode {
        COMBINE, SHARED, EXCLUDE_ONLY;

        static Mode selected(boolean shared, boolean hasIncludes, boolean hasExclusions) {
            if (!hasIncludes && hasExclusions) return EXCLUDE_ONLY;
            return shared ? SHARED : COMBINE;
        }
    }

    interface Labels {
        String format(String key, Object... args);
    }

    final List<String> library, commute, weekend, later;
    private final Map<Long, List<String>> sources = new HashMap<>();
    private final String separator;

    SmartPlaylistExample(Function<String, String> label) {
        // The last song only appears when starting from the whole Library.
        library = Arrays.asList(label.apply("walk"), label.apply("breeze"),
                label.apply("home"), label.apply("stars"), label.apply("rain"));
        commute = library.subList(0, 3);
        weekend = library.subList(1, 4);
        later = Collections.singletonList(library.get(2));
        sources.put(1L, commute);
        sources.put(2L, weekend);
        sources.put(3L, later);
        separator = label.apply("separator");
    }

    List<String> result(Mode mode, boolean excluded) {
        boolean libraryOnly = mode == Mode.EXCLUDE_ONLY;
        SmartPlaylist rule = new SmartPlaylist("example", "example", mode == Mode.SHARED,
                libraryOnly ? Collections.emptyList() : Arrays.asList(1L, 2L),
                excluded || libraryOnly ? Collections.singletonList(3L) : Collections.emptyList());
        return rule.resolve(library, sources, title -> title);
    }

    String titles(List<String> songs) {
        return String.join(separator, songs);
    }

    static String summary(Labels labels, boolean shared, List<Long> included, List<Long> excluded,
                          Map<Long, String> names) {
        if (included.isEmpty() && excluded.isEmpty()) return "";
        String base;
        if (included.isEmpty()) {
            base = labels.format("library");
        } else if (included.size() == 1) {
            base = labels.format("one_source", name(labels, names, included.get(0)));
        } else {
            String lists = included.size() == 2
                    ? labels.format("pair", name(labels, names, included.get(0)), name(labels, names, included.get(1)))
                    : labels.format("many", included.size());
            base = labels.format(shared ? "summary_shared" : "summary_combine", lists);
        }
        if (excluded.isEmpty()) return base;
        String minus = excluded.size() == 1 ? labels.format("one_source", name(labels, names, excluded.get(0)))
                : labels.format("many", excluded.size());
        return labels.format("summary_minus", base, minus);
    }

    private static String name(Labels labels, Map<Long, String> names, Long id) {
        String value = names.get(id);
        return value == null ? labels.format("deleted_source") : value;
    }
}
