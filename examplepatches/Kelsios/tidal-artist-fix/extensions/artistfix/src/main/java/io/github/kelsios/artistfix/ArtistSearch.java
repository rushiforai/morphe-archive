package io.github.kelsios.artistfix;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lists an artist only once in TIDAL's search, even if TIDAL has several profiles for the artist.
 * Pure Java.
 */
final class ArtistSearch {

    private static final Pattern ADDRESS = Pattern.compile("https://api\\.tidal\\.com/v[0-9]+/search(/[a-z-]*)*/?\\?.*");
    private static final Pattern OFFSET = Pattern.compile("([?&]offset=)([0-9]+)");
    private static final Pattern QUERY = Pattern.compile("[?&]query=([^&]*)");
    private static final int SEARCHES_IN_MEMORY = 20;
    /** Fewer letters say too little about who is meant. */
    private static final int MIN_TYPED = 3;

    /** How far TIDAL and the app are apart, because the app counts what it received. */
    private static final class Progress {
        int received;
        int removed;
    }

    private final Map<String, Progress> searches = Collections.synchronizedMap(
            new LinkedHashMap<String, Progress>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Progress> eldest) {
                    return size() > SEARCHES_IN_MEMORY;
                }
            });

    static boolean isSearch(String address) {
        return ADDRESS.matcher(address).matches();
    }

    /** The address to load instead, so that nothing comes twice when the user scrolls on. */
    String next(String address) {
        Progress progress = searches.get(keyOf(address));
        Matcher offset = OFFSET.matcher(address);
        if (progress == null || progress.removed == 0 || !offset.find()
                || Integer.parseInt(offset.group(2)) != progress.received) {
            return address;
        }
        return offset.replaceFirst("$1" + (progress.received + progress.removed));
    }

    /**
     * @param address    as the app sent it
     * @param duplicates gets the names of the listed artists by ID and says which profile stands for which
     * @return null when there is nothing to change
     */
    String rewrite(String address, String json, Function<Map<String, String>, Map<String, String>> duplicates) {
        Map<String, Object> root = Json.parseObject(json);
        int removed = 0;
        for (Map.Entry<String, Object> entry : root.entrySet()) {
            List<Object> list = listIn(entry);
            if (list == null) {
                continue;
            }
            boolean onlyArtists = !(entry.getValue() instanceof List);
            int before = list.size();
            removeDuplicates(list, onlyArtists, duplicates);
            removed += before - list.size();
            if (onlyArtists) {
                remember(address, list.size(), before - list.size());
            }
        }
        return removed == 0 ? null : Json.stringify(root);
    }

    /** {"items":[…]} for artists, or a list of all kinds of hits. */
    @SuppressWarnings("unchecked")
    private static List<Object> listIn(Map.Entry<String, Object> entry) {
        Map<String, Object> section = ArtistAlbumMatcher.asMap(entry.getValue());
        return section != null && entry.getKey().equalsIgnoreCase("artists") ? Json.arr(section, "items")
                : entry.getValue() instanceof List ? (List<Object>) entry.getValue() : null;
    }

    /**
     * The artists in an answer who share their name with another one there, as far as the user is typing
     * that name: IDs by the name in its compared form.
     */
    static Map<String, List<String>> sameNames(String address, String json) {
        String typed = typedIn(address);
        typed = typed == null ? null : ArtistAlbumMatcher.normalizeTitle(typed);
        Map<String, Set<String>> named = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : Json.parseObject(json).entrySet()) {
            List<Object> list = listIn(entry);
            if (list != null) {
                for (Map.Entry<String, String> artist : namesIn(list, !(entry.getValue() instanceof List)).entrySet()) {
                    named.computeIfAbsent(new ArtistName(artist.getValue()).key(), key -> new LinkedHashSet<>()).add(artist.getKey());
                }
            }
        }
        named.remove("");
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (Map.Entry<String, Set<String>> same : named.entrySet()) {
            if (same.getValue().size() > 1 && (typed == null || typed.contains(same.getKey())
                    || typed.length() >= MIN_TYPED && same.getKey().startsWith(typed))) {
                out.put(same.getKey(), new ArrayList<>(same.getValue()));
            }
        }
        return out;
    }

    private static Map<String, String> namesIn(List<Object> list, boolean onlyArtists) {
        Map<String, String> out = new LinkedHashMap<>();
        for (Object o : list) {
            Map<String, Object> artist = artistIn(o, onlyArtists);
            if (artist != null) {
                out.putIfAbsent(Json.str(artist, "id", ""), Json.str(artist, "name", ""));
            }
        }
        return out;
    }

    /** What the user has typed, or null when the address does not say. */
    static String typedIn(String address) {
        Matcher query = QUERY.matcher(address);
        try {
            return query.find() ? java.net.URLDecoder.decode(query.group(1), "UTF-8") : null;
        } catch (java.io.UnsupportedEncodingException | IllegalArgumentException unreadable) {
            return null;
        }
    }

    /** The first listed artist whose whole name the user has typed, as an ID, or null. */
    static String meant(String address, String json) {
        String typed = typedIn(address);
        if (typed == null || typed.trim().length() < 2) {
            return null;
        }
        ArtistName name = new ArtistName(typed);
        for (Map.Entry<String, Object> entry : Json.parseObject(json).entrySet()) {
            List<Object> list = listIn(entry);
            for (Map.Entry<String, String> artist : list == null ? Collections.<String, String>emptyMap().entrySet()
                    : namesIn(list, !(entry.getValue() instanceof List)).entrySet()) {
                if (name.is(artist.getValue())) {
                    return artist.getKey();
                }
            }
        }
        return null;
    }

    private void remember(String address, int received, int removed) {
        Matcher offset = OFFSET.matcher(address);
        String key = keyOf(address);
        Progress progress = offset.find() && Integer.parseInt(offset.group(2)) > 0 ? searches.get(key) : null;
        if (progress == null) {
            progress = new Progress();
            searches.put(key, progress);
        }
        progress.received += received;
        progress.removed += removed;
    }

    private static String keyOf(String address) {
        return OFFSET.matcher(address).replaceFirst("");
    }

    /** The profile that stays takes the place of the first one of them. */
    private static void removeDuplicates(
            List<Object> list, boolean onlyArtists, Function<Map<String, String>, Map<String, String>> duplicates) {
        Map<String, Object> byId = new LinkedHashMap<>();
        for (Object o : list) {
            Map<String, Object> artist = artistIn(o, onlyArtists);
            if (artist != null) {
                byId.putIfAbsent(Json.str(artist, "id", ""), o);
            }
        }
        Map<String, String> standIn = byId.size() < 2
                ? Collections.<String, String>emptyMap() : duplicates.apply(namesIn(list, onlyArtists));
        if (standIn.isEmpty()) {
            return;
        }
        List<Object> out = new ArrayList<>();
        Set<String> placed = new HashSet<>();
        for (Object o : list) {
            Map<String, Object> artist = artistIn(o, onlyArtists);
            if (artist == null) {
                out.add(o);
                continue;
            }
            String id = Json.str(artist, "id", "");
            String shown = standIn.getOrDefault(id, id);
            if (placed.add(shown)) {
                out.add(byId.get(shown));
            }
        }
        list.clear();
        list.addAll(out);
    }

    /** {"id":…, "name":…} in a list of artists, {"type":"ARTISTS", "value":{"id":…}} in a mixed one. */
    private static Map<String, Object> artistIn(Object o, boolean isArtist) {
        Map<String, Object> item = ArtistAlbumMatcher.asMap(o);
        if (item == null) {
            return null;
        }
        String type = Json.str(item, "type", "");
        if (!isArtist && !type.equals("ARTIST") && !type.equals("ARTISTS")) {
            return null;
        }
        for (String key : new String[]{"value", "data", "item"}) {
            if (Json.obj(item, key) != null) {
                item = Json.obj(item, key);
                break;
            }
        }
        return Json.str(item, "id", "").matches("[0-9]+") ? item : null;
    }
}
