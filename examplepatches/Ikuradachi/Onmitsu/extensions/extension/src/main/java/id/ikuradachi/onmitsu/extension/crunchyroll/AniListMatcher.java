package id.ikuradachi.onmitsu.extension.crunchyroll;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Finds the AniList entry and episode number of each episode in a Crunchyroll season, using
 * episode names and Japanese air dates. Episodes that do not clearly fit stay unmatched.
 */
final class AniListMatcher {
    private static final Pattern PLACEHOLDER = Pattern.compile("(episode|ep)?\\d+");
    private static final Pattern GENERIC_SEASON =
            Pattern.compile("(season|part|cour)\\s*\\d*", Pattern.CASE_INSENSITIVE);
    /** A title belongs to a neighbour if it is at least this similar and clearly closer to it. */
    private static final double MIN_SIMILARITY = 0.7;
    private static final double SIMILARITY_LEAD = 0.2;

    private AniListMatcher() {}

    /** A Crunchyroll episode. */
    static final class Episode {
        final String name;
        final LocalDate date;

        Episode(String title, LocalDate date) {
            this.name = normalize(title);
            this.date = date;
        }
    }

    /** An AniList entry with what is known about its episodes. */
    static final class Entry {
        final int id;
        final Integer total;
        final LocalDate start;
        final Map<Integer, Ref> refs = new TreeMap<>();

        Entry(int id, Integer total, LocalDate start) {
            this.id = id;
            this.total = total;
            this.start = start;
        }

        /** Keeps the first known date and name of an episode. */
        void add(int number, LocalDate date, String title) {
            Ref old = refs.get(number);
            String name = normalize(title);
            refs.put(number, old == null
                    ? new Ref(id, number, date, name)
                    : new Ref(id, number, old.date != null ? old.date : date,
                            old.name.isEmpty() ? name : old.name));
        }
    }

    /** One episode of an AniList entry. */
    static final class Ref {
        final int id;
        final int number;
        final LocalDate date;
        final String name;

        Ref(int id, int number, LocalDate date, String name) {
            this.id = id;
            this.number = number;
            this.date = date;
            this.name = name;
        }

        boolean is(int otherId, int otherNumber) {
            return id == otherId && number == otherNumber;
        }
    }

    /** AniList searches to try in order, while episodes are still unmatched. */
    static List<String> queries(String series, String season) {
        List<String> queries = new ArrayList<>();
        if (series != null && !series.isEmpty()) queries.add(series);
        String name = season == null ? ""
                : season.replaceAll("\\s*[(\\[][^)\\]]*[)\\]]", "").split(": Season", 2)[0].trim();
        if (!name.isEmpty() && !GENERIC_SEASON.matcher(name).matches()
                && (series == null || !normalize(name).equals(normalize(series)))) {
            queries.add(name);
        }
        if (series != null && !series.isEmpty()) {
            String plain = series.replaceAll("[^\\p{L}\\p{N}_\\s]", " ").replaceAll("\\s+", " ").trim();
            if (!plain.isEmpty() && !plain.equals(series)) queries.add(plain);
        }
        return queries;
    }

    /** Returns the match of each episode by index; unmatched episodes are absent. */
    static Map<Integer, Ref> match(List<Episode> episodes, Collection<Entry> entries) {
        int count = episodes.size();
        List<Ref> refs = new ArrayList<>();
        Map<Integer, Entry> byId = new HashMap<>();
        for (Entry entry : entries) {
            refs.addAll(entry.refs.values());
            byId.put(entry.id, entry);
        }

        Map<String, List<Ref>> byName = new HashMap<>();
        for (Ref ref : refs) {
            if (ref.name.isEmpty() || PLACEHOLDER.matcher(ref.name).matches()) continue;
            byName.computeIfAbsent(ref.name, k -> new ArrayList<>()).add(ref);
        }
        List<List<Ref>> near = new ArrayList<>();
        for (Episode episode : episodes) {
            List<Ref> sameDate = new ArrayList<>();
            for (Ref ref : refs) if (withinOneDay(ref.date, episode.date)) sameDate.add(ref);
            near.add(sameDate);
        }

        // 1. Unique names.
        TreeMap<Integer, Ref> result = new TreeMap<>();
        for (int i = 0; i < count; i++) {
            List<Ref> named = byName.get(episodes.get(i).name);
            if (named == null) continue;
            if (named.size() > 1) {
                named = new ArrayList<>(named);
                named.retainAll(near.get(i));
            }
            if (named.size() == 1) result.put(i, named.get(0));
        }

        // 2. Names must rise in order. Drop a few strays; more means the season is reordered.
        Set<Integer> ordered = longestRisingRuns(result);
        if (result.size() - ordered.size() > Math.max(1, result.size() / 10)) {
            return byCount(count, entries, false, null);
        }
        result.keySet().retainAll(ordered);
        // Drop a lone match from another entry whose air date contradicts the episode.
        Map<Integer, Integer> counts = new HashMap<>();
        for (Ref ref : result.values()) counts.merge(ref.id, 1, Integer::sum);
        boolean hasRun = false;
        for (int n : counts.values()) if (n >= 2) hasRun = true;
        if (hasRun) {
            result.entrySet().removeIf(e -> {
                Ref ref = e.getValue();
                LocalDate epDate = episodes.get(e.getKey()).date;
                return counts.get(ref.id) == 1 && ref.date != null && epDate != null
                        && Math.abs(ChronoUnit.DAYS.between(ref.date, epDate)) > 7;
            });
        }
        Set<Integer> named = new HashSet<>(result.keySet());

        // 3. Air dates, only when a neighbouring episode continues the same numbering.
        Map<Integer, Ref> dated = new TreeMap<>();
        for (int i = 0; i < count; i++) {
            if (result.containsKey(i)) continue;
            List<Ref> fits = new ArrayList<>();
            for (Ref ref : near.get(i)) {
                if (count == 1 || continues(i - 1, ref, -1, result, near)
                        || continues(i + 1, ref, 1, result, near)) {
                    fits.add(ref);
                }
            }
            if (fits.size() == 1 && !belongsToNeighbour(i, fits.get(0), episodes, byId)) {
                dated.put(i, fits.get(0));
            }
        }
        result.putAll(dated);
        for (Map.Entry<Integer, Ref> match : dated.entrySet()) {
            if (!keepsOrder(match.getKey(), match.getValue(), result, named)) {
                result.remove(match.getKey());
            }
        }

        if (result.isEmpty()) {
            return count == 0 ? result : byCount(count, entries, true, episodes.get(0).date);
        }
        fillGaps(result, episodes, byId);
        return result;
    }

    /**
     * Matches a season to the entries the user chose. If nothing fits a single entry, its episodes
     * are counted in order; with several there is no way to know where one ends.
     */
    static Map<Integer, Ref> matchChosen(List<Episode> episodes, Collection<Entry> entries) {
        Map<Integer, Ref> result = match(episodes, entries);
        if (!result.isEmpty() || entries.size() != 1) return result;
        Entry entry = entries.iterator().next();
        int count = entry.total == null ? episodes.size() : Math.min(episodes.size(), entry.total);
        Map<Integer, Ref> inOrder = new TreeMap<>();
        for (int i = 0; i < count; i++) inOrder.put(i, new Ref(entry.id, i + 1, null, ""));
        return inOrder;
    }

    /**
     * Progress to send, or -1 when nothing may change: never lowers progress, never passes the
     * entry's total, and leaves finished entries and rewatches alone.
     */
    static int progressToSend(int number, Integer total, String status, int progress) {
        if ("COMPLETED".equals(status) || "REPEATING".equals(status)) return -1;
        int capped = total == null ? number : Math.min(number, total);
        return capped > progress ? capped : -1;
    }

    /** Whether the episode at this index is, or may be by date, the next one in the same entry. */
    private static boolean continues(int index, Ref ref, int step, Map<Integer, Ref> result,
                                     List<List<Ref>> near) {
        if (index < 0 || index >= near.size()) return false;
        Ref matched = result.get(index);
        if (matched != null) return matched.is(ref.id, ref.number + step);
        for (Ref other : near.get(index)) if (other.is(ref.id, ref.number + step)) return true;
        return false;
    }

    /** Catches wrong air dates that would shift an episode by one or two. */
    private static boolean belongsToNeighbour(int index, Ref ref, List<Episode> episodes,
                                              Map<Integer, Entry> byId) {
        if (ref.name.isEmpty()) return false;
        String title = episodes.get(index).name;
        double limit = Math.max(similarity(ref.name, title) + SIMILARITY_LEAD, MIN_SIMILARITY);
        for (int step : new int[]{-2, -1, 1, 2}) {
            Ref other = byId.get(ref.id).refs.get(ref.number + step);
            if (other != null && !other.name.isEmpty()
                    && similarity(other.name, title) >= limit) {
                return true;
            }
            int neighbour = index + step;
            if (neighbour >= 0 && neighbour < episodes.size()
                    && similarity(ref.name, episodes.get(neighbour).name) >= limit) {
                return true;
            }
        }
        return false;
    }

    private static boolean keepsOrder(int index, Ref ref, TreeMap<Integer, Ref> result,
                                      Set<Integer> named) {
        for (Ref before : result.headMap(index).values()) {
            if (before.id == ref.id && before.number >= ref.number) return false;
        }
        for (Map.Entry<Integer, Ref> after : result.tailMap(index, false).entrySet()) {
            if (named.contains(after.getKey()) && after.getValue().id == ref.id
                    && after.getValue().number <= ref.number) {
                return false;
            }
        }
        return true;
    }

    /** Fills holes only where the matched episodes around them leave exactly the right room. */
    private static void fillGaps(TreeMap<Integer, Ref> result, List<Episode> episodes, Map<Integer, Entry> byId) {
        int count = episodes.size();
        List<Integer> matched = new ArrayList<>(result.keySet());
        for (int k = 1; k < matched.size(); k++) {
            int from = matched.get(k - 1);
            int to = matched.get(k);
            Ref a = result.get(from);
            Ref b = result.get(to);
            if (a.id == b.id && b.number - a.number == to - from) fill(result, from + 1, to, from);
        }
        int first = matched.get(0);
        if (result.get(first).number == first + 1) fill(result, 0, first, first);
        int last = matched.get(matched.size() - 1);
        Ref end = result.get(last);
        Entry entry = byId.get(end.id);
        if (entry.total != null && entry.total == end.number + count - 1 - last
                && !tailDateContradicts(episodes, last, end, entry)) {
            fill(result, last + 1, count, last);
        }
    }

    /** Refuses tail fill when a known episode air date is a week or more away (e.g. a recap). */
    private static boolean tailDateContradicts(List<Episode> episodes, int last, Ref end, Entry entry) {
        // shortcut: cannot catch a pre-finale recap when AniList/ani.zip has no air date for the finale yet.
        for (int i = last + 1; i < episodes.size(); i++) {
            Ref expected = entry.refs.get(end.number + i - last);
            LocalDate epDate = episodes.get(i).date;
            if (expected != null && expected.date != null && epDate != null
                    && Math.abs(ChronoUnit.DAYS.between(expected.date, epDate)) >= 7) {
                return true;
            }
        }
        return false;
    }

    private static void fill(Map<Integer, Ref> result, int from, int to, int anchor) {
        Ref ref = result.get(anchor);
        for (int i = from; i < to; i++) {
            result.put(i, new Ref(ref.id, ref.number + i - anchor, null, ""));
        }
    }

    /** N to N with the only entry without episode data whose total (and start, if checked) fits. */
    private static Map<Integer, Ref> byCount(int count, Collection<Entry> entries,
                                             boolean checkStart, LocalDate start) {
        Map<Integer, Ref> result = new TreeMap<>();
        Entry only = null;
        for (Entry entry : entries) {
            if (!entry.refs.isEmpty() || entry.total == null || entry.total != count) continue;
            if (checkStart && !withinOneDay(entry.start, start)) continue;
            if (only != null) return result;
            only = entry;
        }
        if (only == null) return result;
        for (int i = 0; i < count; i++) result.put(i, new Ref(only.id, i + 1, null, ""));
        return result;
    }

    /** Indexes of the longest run of rising episode numbers within each entry. */
    private static Set<Integer> longestRisingRuns(TreeMap<Integer, Ref> matches) {
        Map<Integer, List<Integer>> byEntry = new HashMap<>();
        for (Map.Entry<Integer, Ref> match : matches.entrySet()) {
            byEntry.computeIfAbsent(match.getValue().id, k -> new ArrayList<>()).add(match.getKey());
        }
        Set<Integer> keep = new HashSet<>();
        for (List<Integer> indexes : byEntry.values()) {
            int[] length = new int[indexes.size()];
            int[] previous = new int[indexes.size()];
            int best = 0;
            for (int i = 0; i < indexes.size(); i++) {
                previous[i] = -1;
                for (int j = 0; j < i; j++) {
                    if (matches.get(indexes.get(j)).number < matches.get(indexes.get(i)).number
                            && length[j] > (previous[i] < 0 ? 0 : length[previous[i]])) {
                        previous[i] = j;
                    }
                }
                length[i] = previous[i] < 0 ? 1 : length[previous[i]] + 1;
                if (length[i] > length[best]) best = i;
            }
            for (int i = best; i >= 0; i = previous[i]) keep.add(indexes.get(i));
        }
        return keep;
    }

    private static boolean withinOneDay(LocalDate a, LocalDate b) {
        return a != null && b != null && Math.abs(ChronoUnit.DAYS.between(a, b)) <= 1;
    }

    static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFKD)
                .replaceAll("[^\\p{L}\\p{N}]", "");
    }

    /** Ratcliff/Obershelp similarity from 0 to 1, the measure the thresholds were tuned with. */
    static double similarity(String a, String b) {
        int length = a.length() + b.length();
        return length == 0 ? 1 : 2.0 * common(a, b) / length;
    }

    private static int common(String a, String b) {
        int size = 0;
        int endA = 0;
        int endB = 0;
        int[] previous = new int[b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            int[] current = new int[b.length() + 1];
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) != b.charAt(j - 1)) continue;
                current[j] = previous[j - 1] + 1;
                if (current[j] > size) {
                    size = current[j];
                    endA = i;
                    endB = j;
                }
            }
            previous = current;
        }
        if (size == 0) return 0;
        return size + common(a.substring(0, endA - size), b.substring(0, endB - size))
                + common(a.substring(endA), b.substring(endB));
    }
}
