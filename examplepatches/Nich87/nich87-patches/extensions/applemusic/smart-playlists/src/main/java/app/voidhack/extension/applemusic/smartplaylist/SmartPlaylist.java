package app.voidhack.extension.applemusic.smartplaylist;


import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Field;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Limit;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Node;
import app.voidhack.extension.applemusic.smartplaylist.SmartRules.Op;

final class SmartPlaylist {

    public enum SortField {
        ORDER(null, true), TITLE(Field.TITLE, true), ARTIST(Field.ARTIST, true), ALBUM(Field.ALBUM, true),
        RELEASE_DATE(Field.YEAR, false), DATE_ADDED(Field.ADDED, false), PLAY_COUNT(Field.PLAYS, false);

        private final Field metadata;
        private final boolean ascending;

        SortField(Field metadata, boolean ascending) {
            this.metadata = metadata;
            this.ascending = ascending;
        }

        public Field requiredMetadataField() { return metadata; }
        public boolean defaultAscending() { return ascending; }
    }

    public static final class DisplaySort {
        public final SortField field;
        public final boolean ascending;

        public DisplaySort(SortField field, boolean ascending) {
            if (field == null) throw new IllegalArgumentException("Missing sort field");
            this.field = field;
            this.ascending = ascending;
        }

        public boolean isDefault() { return field == SortField.ORDER && ascending; }

        public DisplaySort toggle(SortField selected) {
            return new DisplaySort(selected, selected == field ? !ascending : selected.defaultAscending());
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof DisplaySort)) return false;
            DisplaySort sort = (DisplaySort) other;
            return field == sort.field && ascending == sort.ascending;
        }

        @Override public int hashCode() { return Objects.hash(field, ascending); }
    }

    public static final class CoverStyle {
        public final int expression;
        public final List<String> colors;

        public CoverStyle(int expression, List<String> colors) {
            if (!SmartPlaylistCoverPalette.isValidExpression(expression) || colors == null || colors.size() != 4) {
                throw new IllegalArgumentException("Invalid cover style");
            }
            List<String> palette = new ArrayList<>(4);
            for (String color : colors) palette.add(SmartPlaylistCoverPalette.normalizeHex(color));
            this.expression = expression;
            this.colors = Collections.unmodifiableList(palette);
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof CoverStyle)) return false;
            CoverStyle style = (CoverStyle) other;
            return expression == style.expression && colors.equals(style.colors);
        }

        @Override public int hashCode() { return Objects.hash(expression, colors); }
    }

    final DisplaySort sort;
    final CoverStyle cover;
    final boolean pinned;
    final String id, name;
    final Node root;
    final boolean enabled;
    final Limit limit;
    // null means live. An empty frozen playlist must stay empty.
    final List<String> snapshot;
    final boolean matchAll;
    final List<Long> included, excluded;

    String itemId() { return SmartPlaylistPinPolicy.PREFIX + id; }

    static String ruleId(String itemId) {
        return SmartPlaylistPinPolicy.ruleIdFromPrefixed(itemId);
    }

    boolean matches(String search) {
        return search == null || name.toLowerCase(Locale.ROOT).contains(search.trim().toLowerCase(Locale.ROOT));
    }

    // Playlist.getTitle() passes the supplied string through Html.fromHtml.
    String htmlTitle() {
        return name.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    String subtitle(SmartPlaylistExample.Labels labels) {
        return labels.format("subtitle", ruleDetails(labels));
    }

    String ruleDetails(SmartPlaylistExample.Labels labels) {
        if (included == null) {
            String summary = !enabled ? labels.format("library")
                    : labels.format(root.all ? "rules_all" : "rules_any", count(root));
            if (limit != null) summary = labels.format("limited", summary, limit.amount,
                    labels.format("unit_" + limit.unit.name().toLowerCase(Locale.ROOT)));
            return snapshot == null ? summary : labels.format("fixed_mix", snapshot.size());
        }
        String detail = included.isEmpty() ? labels.format("excluded_count", excluded.size())
                : labels.format(matchAll ? "all_count" : "any_count", included.size());
        if (!included.isEmpty() && !excluded.isEmpty()) {
            detail = labels.format("with_exclusions", detail, excluded.size());
        }
        return detail;
    }

    SmartPlaylist(String id, String name, boolean matchAll, List<Long> included, List<Long> excluded) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A smart playlist needs an ID and a name");
        }
        if (included == null || excluded == null || (included.isEmpty() && excluded.isEmpty())) {
            throw new IllegalArgumentException("A smart playlist needs at least one source");
        }
        this.id = id;
        this.name = name;
        this.matchAll = matchAll;
        Set<Long> seen = new HashSet<>();
        this.included = copyIds(included, seen);
        this.excluded = copyIds(excluded, seen);
        // Preserve (A OR B) AND NOT C, including when opened in the new editor.
        List<Node> rows = new ArrayList<>();
        for (long pid : included) rows.add(playlist(pid, false));
        if (!excluded.isEmpty() && !matchAll && rows.size() > 1) {
            Node union = new Node(false, rows);
            rows = new ArrayList<>();
            rows.add(union);
        }
        for (long pid : excluded) rows.add(playlist(pid, true));
        root = new Node(matchAll || !excluded.isEmpty(), rows);
        enabled = true;
        limit = null;
        snapshot = null;
        sort = null;
        cover = null;
        pinned = false;
    }

    SmartPlaylist(String id, String name, Node root, boolean enabled, Limit limit, List<String> snapshot) {
        this(id, name, root, enabled, limit, snapshot, null, null, false);
    }

    SmartPlaylist(String id, String name, Node root, boolean enabled, Limit limit, List<String> snapshot,
                  DisplaySort sort, CoverStyle cover, boolean pinned) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()
                || (root != null && root.field != null) || (enabled && root == null)) {
            throw new IllegalArgumentException("Invalid smart playlist");
        }
        this.id = id;
        this.name = name;
        this.root = root;
        this.enabled = enabled;
        this.limit = limit;
        this.snapshot = snapshot == null ? null : Collections.unmodifiableList(new ArrayList<>(snapshot));
        this.sort = sort == null || sort.isDefault() ? null : sort;
        this.cover = cover;
        this.pinned = pinned;
        matchAll = root != null && root.all;
        included = excluded = null;
    }

    SmartPlaylist withSort(DisplaySort sort) {
        return new SmartPlaylist(id, name, root, enabled, limit, snapshot, sort, cover, pinned);
    }

    SmartPlaylist withCover(CoverStyle cover) {
        return new SmartPlaylist(id, name, root, enabled, limit, snapshot, sort, cover, pinned);
    }

    SmartPlaylist withPinned(boolean pinned) {
        return new SmartPlaylist(id, name, root, enabled, limit, snapshot, sort, cover, pinned);
    }

    SmartPlaylist withSnapshot(List<String> snapshot) {
        return new SmartPlaylist(id, name, root, enabled, limit, snapshot, sort, cover, pinned);
    }

    static Node playlist(long id, boolean negative) {
        return new Node(Field.PLAYLIST, negative ? Op.IS_NOT : Op.IS, Long.toString(id), "");
    }

    private static int count(Node node) {
        if (node.field != null) return 1;
        int total = 0;
        for (Node child : node.children) total += count(child);
        return total;
    }

    Node filter() { return enabled ? root : null; }

    // Read the full library only when a match can exist outside positive playlist rows.
    static boolean needsLibrary(Node node) {
        if (node == null) return true;
        if (node.field != null) return node.field != Field.PLAYLIST || node.op != Op.IS;
        for (Node child : node.children) {
            if (needsLibrary(child) != node.all) return !node.all;
        }
        return node.all;
    }

    static void references(Node node, Map<Long, Boolean> sources) {
        if (node == null) return;
        if (node.field == Field.PLAYLIST) {
            long pid = Long.parseLong(node.value);
            sources.put(pid, node.op == Op.IS || Boolean.TRUE.equals(sources.get(pid)));
        } else if (node.field == null) {
            for (Node child : node.children) references(child, sources);
        }
    }

    Set<Long> referencedPlaylistPids() {
        Map<Long, Boolean> sources = new LinkedHashMap<>();
        references(root, sources);
        return Collections.unmodifiableSet(sources.keySet());
    }

    SmartPlaylist remapPlaylists(Map<Long, Long> pidMap) {
        if (pidMap.isEmpty() || root == null) return this;
        if (included != null) {
            List<Long> positive = new ArrayList<>(included), negative = new ArrayList<>(excluded);
            positive.replaceAll(pid -> pidMap.getOrDefault(pid, pid));
            negative.replaceAll(pid -> pidMap.getOrDefault(pid, pid));
            Set<Long> unique = new HashSet<>(positive);
            unique.addAll(negative);
            if (unique.size() == positive.size() + negative.size()) {
                return new SmartPlaylist(id, name, matchAll, positive, negative);
            }
            // Two old sources can resolve to the same PID. v2 can retain both conditions.
        }
        return new SmartPlaylist(id, name, remap(root, pidMap), enabled, limit, snapshot, sort, cover, pinned);
    }

    private static Node remap(Node node, Map<Long, Long> pidMap) {
        if (node.field == Field.PLAYLIST) {
            Long pid = pidMap.get(Long.parseLong(node.value));
            return pid == null ? node : new Node(node.field, node.op, pid.toString(), node.upper);
        }
        if (node.field != null) return node;
        List<Node> children = new ArrayList<>(node.children.size());
        for (Node child : node.children) children.add(remap(child, pidMap));
        return new Node(node.all, children);
    }

    private static List<Long> copyIds(List<Long> ids, Set<Long> seen) {
        List<Long> copy = new ArrayList<>(ids);
        for (Long id : copy) {
            if (id == null || id == 0 || !seen.add(id)) {
                throw new IllegalArgumentException("Invalid or repeated source playlist ID");
            }
        }
        return Collections.unmodifiableList(copy);
    }

    List<String> select(List<String> library, Map<Long, List<String>> sources, SmartRules.Metadata metadata, long seed) {
        if (snapshot != null) return snapshot;
        return resolve(library, sources, Function.identity(), metadata, seed);
    }

    // Track keys and the same metadata index used by select keep display order independent of limits.
    static List<String> sortTracks(List<String> tracks, DisplaySort sort, SmartRules.Metadata metadata) {
        List<String> result = new ArrayList<>(tracks);
        if (sort == null || sort.isDefault()) return result;
        Field field = sort.field.requiredMetadataField();
        if (field == null) {
            Collections.reverse(result);
        } else if (field.kind == SmartRules.Kind.TEXT) {
            sortBy(result, sort.ascending, key -> {
                Object raw = metadata.value(key, field);
                if (!(raw instanceof String)) return null;
                String text = Normalizer.normalize((String) raw, Normalizer.Form.NFKC)
                        .trim().toLowerCase(Locale.ROOT);
                return text.isEmpty() ? null : text;
            });
        } else {
            sortBy(result, sort.ascending, key -> {
                Object raw = metadata.value(key, field);
                if (!(raw instanceof Number)) return null;
                long value = ((Number) raw).longValue();
                return value < 0 || (field != Field.PLAYS && value == 0) ? null : value;
            });
        }
        return result;
    }

    private static <T extends Comparable<T>> void sortBy(List<String> keys, boolean ascending,
                                                         Function<String, T> lookup) {
        Map<String, T> values = new HashMap<>();
        for (String key : keys) values.put(key, lookup.apply(key));
        Comparator<T> order = ascending ? Comparator.naturalOrder() : Comparator.reverseOrder();
        keys.sort(Comparator.comparing(values::get, Comparator.nullsLast(order)));
    }

    // The interactive help uses the same membership and ordering logic as playback.
    <T> List<T> resolve(List<T> library, Map<Long, List<T>> sources, Function<T, String> key) {
        return resolve(library, sources, key, null, 0);
    }

    private <T> List<T> resolve(List<T> library, Map<Long, List<T>> sources, Function<T, String> key,
                                SmartRules.Metadata metadata, long seed) {
        Map<Long, Boolean> inputs = new LinkedHashMap<>();
        references(filter(), inputs);
        Map<Long, Set<String>> membership = new LinkedHashMap<>();
        Map<String, T> candidates = new LinkedHashMap<>();
        for (Map.Entry<Long, Boolean> input : inputs.entrySet()) {
            List<T> tracks = sources == null ? null : sources.get(input.getKey());
            if (tracks == null) throw new IllegalArgumentException("Missing playlist " + input.getKey());
            Set<String> members = new HashSet<>();
            for (T track : tracks) {
                String id = identity(track, key);
                members.add(id);
                if (input.getValue()) candidates.putIfAbsent(id, track);
            }
            membership.put(input.getKey(), members);
        }
        if (needsLibrary(filter())) {
            if (library == null) throw new IllegalArgumentException("Missing library");
            for (T track : library) candidates.putIfAbsent(identity(track, key), track);
        }
        List<String> ids = SmartRules.select(filter(), limit, new ArrayList<>(candidates.keySet()), membership,
                metadata, System.currentTimeMillis(), seed);
        List<T> result = new ArrayList<>(ids.size());
        for (String id : ids) result.add(candidates.get(id));
        return result;
    }

    private static <T> String identity(T track, Function<T, String> key) {
        String value = key.apply(track);
        if (value == null || value.isEmpty()) throw new IllegalArgumentException("Missing track identity");
        return value;
    }

    static String encode(List<SmartPlaylist> rules) {
        return encodeRows(rules).toString();
    }

    static JSONArray encodeRows(List<SmartPlaylist> rules) {
        if (rules == null) throw new IllegalArgumentException("Missing smart playlists");
        JSONArray rows = new JSONArray();
        Set<String> ids = new HashSet<>();
        try {
            for (SmartPlaylist rule : rules) {
                if (rule == null || !ids.add(rule.id)) throw new IllegalArgumentException("Invalid smart playlist ID");
                JSONObject row = new JSONObject().put("id", rule.id).put("name", rule.name);
                if (rule.included != null) {
                    row.put("matchAll", rule.matchAll).put("included", new JSONArray(rule.included))
                            .put("excluded", new JSONArray(rule.excluded));
                } else {
                    row.put("version", 2).put("enabled", rule.enabled);
                    if (rule.root != null) row.put("rules", encodeNode(rule.root));
                    if (rule.limit != null) row.put("limit", new JSONObject().put("amount", rule.limit.amount)
                            .put("unit", rule.limit.unit.name()).put("order", rule.limit.order.name()));
                    if (rule.snapshot != null) row.put("snapshot", new JSONArray(rule.snapshot));
                    if (rule.sort != null) row.put("sort", new JSONObject().put("field", rule.sort.field.name())
                            .put("ascending", rule.sort.ascending));
                    if (rule.cover != null) row.put("cover", new JSONObject().put("expression", rule.cover.expression)
                            .put("colors", new JSONArray(rule.cover.colors)));
                    if (rule.pinned) row.put("pinned", true);
                }
                rows.put(row);
            }
            return rows;
        } catch (JSONException e) {
            throw new IllegalArgumentException("Cannot encode smart playlists", e);
        }
    }

    static List<SmartPlaylist> decode(String json) {
        if (json == null) throw new IllegalArgumentException("Missing smart playlists");
        try {
            JSONTokener input = new JSONTokener(json);
            JSONArray rows = new JSONArray(input);
            if (input.nextClean() != 0) throw new IllegalArgumentException("Trailing smart playlist data");
            return decodeRows(rows);
        } catch (JSONException e) {
            throw new IllegalArgumentException("Invalid smart playlists", e);
        }
    }

    static List<SmartPlaylist> decodeRows(JSONArray rows) {
        try {
            List<SmartPlaylist> rules = new ArrayList<>();
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < rows.length(); i++) {
                JSONObject row = rows.getJSONObject(i);
                String id = string(row, "id"), name = string(row, "name");
                if (!ids.add(id)) throw new IllegalArgumentException("Repeated smart playlist");
                DisplaySort sort = null;
                if (row.has("sort")) {
                    JSONObject data = row.getJSONObject("sort");
                    sort = new DisplaySort(SortField.valueOf(string(data, "field")), bool(data, "ascending"));
                }
                CoverStyle cover = row.has("cover") ? decodeCover(row.getJSONObject("cover")) : null;
                boolean pinned = row.has("pinned") && bool(row, "pinned");
                if (!row.has("version") || Integer.valueOf(1).equals(row.get("version"))) {
                    SmartPlaylist legacy = new SmartPlaylist(id, name, bool(row, "matchAll"),
                            readIds(row.getJSONArray("included")), readIds(row.getJSONArray("excluded")));
                    rules.add(sort == null && cover == null && !pinned ? legacy
                            : new SmartPlaylist(id, name, legacy.root, true, null, null, sort, cover, pinned));
                    continue;
                }
                if (!Integer.valueOf(2).equals(row.get("version"))) throw new IllegalArgumentException("Unknown rules");
                Node root = row.has("rules") ? decodeNode(row.getJSONObject("rules"), 0) : null;
                Limit limit = null;
                if (row.has("limit")) {
                    JSONObject data = row.getJSONObject("limit");
                    Object amount = data.get("amount");
                    if (!(amount instanceof Integer)) throw new IllegalArgumentException("Invalid limit");
                    limit = new Limit((Integer) amount, SmartRules.Unit.valueOf(string(data, "unit")),
                            SmartRules.Order.valueOf(string(data, "order")));
                }
                List<String> snapshot = null;
                if (row.has("snapshot")) {
                    JSONArray keys = row.getJSONArray("snapshot");
                    snapshot = new ArrayList<>(keys.length());
                    Set<String> seen = new HashSet<>();
                    for (int j = 0; j < keys.length(); j++) {
                        Object key = keys.get(j);
                        if (!(key instanceof String) || ((String) key).isEmpty() || !seen.add((String) key))
                            throw new IllegalArgumentException("Invalid frozen track");
                        snapshot.add((String) key);
                    }
                }
                rules.add(new SmartPlaylist(id, name, root, bool(row, "enabled"), limit, snapshot, sort, cover, pinned));
            }
            return rules;
        } catch (JSONException e) {
            throw new IllegalArgumentException("Invalid smart playlists", e);
        }
    }

    private static CoverStyle decodeCover(JSONObject data) throws JSONException {
        Object expression = data.get("expression");
        JSONArray colors = data.getJSONArray("colors");
        if (!(expression instanceof Integer) || colors.length() != 4) throw new IllegalArgumentException("Invalid cover");
        List<String> palette = new ArrayList<>(4);
        for (int i = 0; i < colors.length(); i++) {
            Object color = colors.get(i);
            if (!(color instanceof String)) throw new IllegalArgumentException("Invalid cover color");
            palette.add((String) color);
        }
        return new CoverStyle((Integer) expression, palette);
    }

    private static String string(JSONObject object, String key) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof String)) throw new IllegalArgumentException(key);
        return (String) value;
    }

    private static boolean bool(JSONObject object, String key) throws JSONException {
        Object value = object.get(key);
        if (!(value instanceof Boolean)) throw new IllegalArgumentException(key);
        return (Boolean) value;
    }

    private static JSONObject encodeNode(Node node) throws JSONException {
        if (node.field != null) return new JSONObject().put("field", node.field.name())
                .put("op", node.op.name()).put("value", node.value).put("upper", node.upper);
        JSONArray children = new JSONArray();
        for (Node child : node.children) children.put(encodeNode(child));
        return new JSONObject().put("all", node.all).put("children", children);
    }

    private static Node decodeNode(JSONObject data, int depth) throws JSONException {
        if (depth > 16) throw new IllegalArgumentException("Too many nested groups");
        if (data.has("field")) return new Node(Field.valueOf(string(data, "field")),
                Op.valueOf(string(data, "op")), string(data, "value"), string(data, "upper"));
        JSONArray array = data.getJSONArray("children");
        List<Node> children = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) children.add(decodeNode(array.getJSONObject(i), depth + 1));
        return new Node(bool(data, "all"), children);
    }

    private static List<Long> readIds(JSONArray array) throws JSONException {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            Object value = array.get(i);
            // getLong also coerces fractional and out-of-range numbers.
            if (!(value instanceof Long) && !(value instanceof Integer)) {
                throw new IllegalArgumentException("Invalid source playlist ID");
            }
            ids.add(((Number) value).longValue());
        }
        return ids;
    }
}
