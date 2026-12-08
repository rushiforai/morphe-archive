package app.czyeru.extension.battlecats;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * Read-only reader for the stat files shipped with the game. Uses no Android classes, so it can be
 * checked on a normal JVM. Not thread safe: use it from one thread at a time.
 * <p>
 * Column meanings marked "community" come from fan documentation. The others were worked out from
 * the files or from the Japanese comments inside them.
 */
public final class PackStatDatabase {
    public static final int UNIT = 0;
    public static final int ENEMY = 1;
    public static final int STAGE = 2;

    private static final byte[] LIST_KEY = "b484857901742afc".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] PACK_KEY = hex("0ad39e4aeaf55aa717feb1825edef521");
    private static final byte[] PACK_IV = hex("d1d7e708091941d90cdf8aa5f30bb0c2");
    private static final int MAX_LIST_BYTES = 8 * 1024 * 1024;
    private static final int MAX_ENTRY_BYTES = 16 * 1024 * 1024;

    private static final Pattern UNIT_FILE = Pattern.compile("unit(\\d{3})\\.csv");
    private static final Pattern EXPLANATION = Pattern.compile("Unit_Explanation(\\d+)_en\\.csv");
    private static final Pattern STAGE_NAMES = Pattern.compile("StageName_?([A-Z]+|\\d)_en\\.csv");
    /** Groups: letters, map, and for most files the stage. */
    private static final Pattern STAGE_FILE = Pattern.compile(
            "stage([A-Z][A-Za-z]*)?(\\d{2,3})(_Invasion(?:_Z)?)?(?:_(\\d{2}))?\\.csv");

    /** Map ID = base + map number. Matched by map counts and names, not read from game code. */
    private static final Map<String, Integer> MAP_BASE = new HashMap<>();

    static {
        String[] codes = {"RN", "RS", "RC", "EX", "RT", "RV", "RR", "RM", "RNA", "RB", "RA", "RH",
                "RCA", "DM", "RQ", "L", "RND", "RSR", "G", "RPR"};
        int[] bases = {0, 1000, 2000, 4000, 6000, 7000, 11000, 12000, 13000, 14000, 24000, 25000,
                27000, 30000, 31000, 33000, 34000, 36000, 37000, 39000};
        for (int i = 0; i < codes.length; i++) MAP_BASE.put(codes[i], bases[i]);
    }

    /** Opens a file from the game's assets folder. */
    public interface Source {
        InputStream open(String name) throws IOException;
    }

    /** The files do not look as expected. The message can be shown to the user. */
    public static final class FormatException extends IOException {
        FormatException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static final class Entry {
        public final String name;
        public final long offset;
        public final int size;

        Entry(String name, long offset, int size) {
            this.name = name;
            this.offset = offset;
            this.size = size;
        }
    }

    public static final class Item {
        public final int kind;
        public final String title;
        private final String search;
        /** Stat columns, or null for a stage. */
        private final int[] row;
        private final String file;
        private final int[] stars;

        private Item(int kind, String title, int[] row, String file, int[] stars) {
            this.kind = kind;
            this.title = title;
            this.search = title.toLowerCase(Locale.ROOT);
            this.row = row;
            this.file = file;
            this.stars = stars;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    private final Source source;
    private final Map<String, List<Entry>> lists = new HashMap<>();
    private final List<Item> items = new ArrayList<>();
    private int[][] enemyRows;
    private String[] enemyNames;

    public PackStatDatabase(Source source) {
        this.source = source;
    }

    // Pack files.

    /** Entries of a pack such as "DataLocal", in pack order. */
    public List<Entry> list(String pack) throws IOException {
        List<Entry> known = lists.get(pack);
        if (known != null) return known;
        byte[] raw;
        try (InputStream in = source.open(pack + ".list")) {
            raw = readAll(in, MAX_LIST_BYTES);
        }
        List<Entry> entries = new ArrayList<>();
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(LIST_KEY, "AES"));
            String[] lines = new String(cipher.doFinal(raw), StandardCharsets.UTF_8).split("\r?\n");
            int count = Integer.parseInt(lines[0].trim());
            for (int i = 1; i < lines.length; i++) {
                if (lines[i].trim().isEmpty()) continue;
                String[] p = lines[i].trim().split(",");
                long offset = Long.parseLong(p[1]);
                int size = Integer.parseInt(p[2]);
                if (offset < 0 || size < 0 || size > MAX_ENTRY_BYTES) {
                    throw new IllegalArgumentException("bad entry " + p[0]);
                }
                entries.add(new Entry(p[0], offset, size));
            }
            if (entries.size() != count) {
                throw new IllegalArgumentException(entries.size() + " entries, expected " + count);
            }
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new FormatException(pack + ".list has an unknown format", e);
        }
        Collections.sort(entries, (a, b) -> Long.compare(a.offset, b.offset));
        lists.put(pack, entries);
        return entries;
    }

    public interface Filter {
        boolean accepts(String name);
    }

    public interface Sink {
        void file(String name, byte[] data) throws IOException;
    }

    /** Reads the accepted files in one pass. Only one file is in memory at a time. */
    public void read(String pack, Filter filter, Sink sink) throws IOException {
        // ImageDataLocal is the one pack that is not encrypted.
        boolean encrypted = !pack.equals("ImageDataLocal");
        List<Entry> entries = list(pack);
        try (InputStream in = source.open(pack + ".pack")) {
            long at = 0;
            for (Entry e : entries) {
                if (!filter.accepts(e.name)) continue;
                if (e.offset < at) throw new FormatException(pack + ".pack entries overlap", null);
                skip(in, e.offset - at);
                byte[] data = readExactly(in, e.size);
                at = e.offset + e.size;
                if (encrypted) {
                    try {
                        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(PACK_KEY, "AES"),
                                new IvParameterSpec(PACK_IV));
                        data = cipher.doFinal(data);
                    } catch (GeneralSecurityException x) {
                        throw new FormatException(pack + ".pack: cannot read " + e.name, x);
                    }
                }
                sink.file(e.name, data);
            }
        } catch (EOFException e) {
            throw new FormatException(pack + ".pack is shorter than its list says", e);
        }
    }

    // Stats.

    /** Builds the search index. Slow, call it off the UI thread. */
    public void load() throws IOException {
        items.clear();
        try {
            loadAll();
        } catch (RuntimeException e) {
            items.clear();
            throw new FormatException("The stat files have an unknown format", e);
        }
    }

    private void loadAll() throws IOException {
        Map<Integer, String[]> unitNames = new HashMap<>();
        Map<String, String[]> stageNames = new HashMap<>();
        Map<Integer, String> mapNames = new HashMap<>();
        List<String> enemies = new ArrayList<>();
        read("resLocal", name -> EXPLANATION.matcher(name).matches()
                || STAGE_NAMES.matcher(name).matches()
                || name.equals("Enemyname.tsv") || name.equals("Map_Name.csv"), (name, data) -> {
            String[] lines = lines(data);
            Matcher unit = EXPLANATION.matcher(name);
            Matcher stage = STAGE_NAMES.matcher(name);
            if (unit.matches()) {
                unitNames.put(Integer.parseInt(unit.group(1)), lines);
            } else if (stage.matches()) {
                stageNames.put(stage.group(1), lines);
            } else if (name.equals("Enemyname.tsv")) {
                for (String line : lines) enemies.add(line.trim());
            } else {
                for (String line : lines) {
                    String[] p = line.split("\\|");
                    Integer id = number(p[0]);
                    if (id != null && p.length > 1) mapNames.put(id, p[1].trim());
                }
            }
        });

        Map<Integer, int[][]> units = new LinkedHashMap<>();
        Map<Integer, int[]> mapStars = new HashMap<>();
        Set<String> seen = new HashSet<>();
        read("DataLocal", name -> UNIT_FILE.matcher(name).matches()
                || name.equals("t_unit.csv") || name.equals("Map_option.csv"), (name, data) -> {
            String[] lines = lines(data);
            seen.add(name);
            if (name.equals("t_unit.csv")) {
                enemyRows = rows(lines);
            } else if (name.equals("Map_option.csv")) {
                for (String line : lines) {
                    int[] v = numbers(line);
                    if (v.length < 7) continue;
                    int[] stars = new int[Math.max(0, Math.min(4, v[1]))];
                    System.arraycopy(v, 3, stars, 0, stars.length);
                    mapStars.put(v[0], stars);
                }
            } else {
                Matcher m = UNIT_FILE.matcher(name);
                if (m.matches()) units.put(Integer.parseInt(m.group(1)), rows(lines));
            }
        });
        // Known-row check: unit001 is Cat and t_unit row 2 is Doge. Both were read from the files.
        int[][] cat = units.get(1);
        if (cat == null || cat.length < 3 || cat[0].length < 14 || cat[0][0] <= 0
                || enemyRows == null || enemyRows.length < 3 || enemyRows[2].length < 13
                || enemyRows[2][0] <= 0 || enemies.isEmpty()) {
            throw new FormatException("Unit or enemy stats were not found where expected", null);
        }

        for (int id : new java.util.TreeSet<>(units.keySet())) {
            int[][] forms = units.get(id);
            String[] names = unitNames.get(id);
            for (int f = 0; f < forms.length; f++) {
                if (forms[f].length < 14) continue;
                String name = names != null && f < names.length ? names[f].split("\\|", 2)[0].trim() : "";
                if (name.isEmpty() && f > 0) continue;
                if (name.isEmpty()) name = "Unit";
                items.add(new Item(UNIT, String.format(Locale.ROOT, "%s (%03d form %d)", name, id, f + 1),
                        forms[f], null, null));
            }
        }
        // Enemy names start at row 2 of t_unit.csv (name line 0 is Doge, row 2 has Doge's stats).
        enemyNames = new String[enemyRows.length];
        for (int id = 0; id < enemyRows.length; id++) {
            String name = id >= 2 && id - 2 < enemies.size() ? enemies.get(id - 2) : "";
            // The game's own placeholder for an unused enemy.
            if (name.equals("ダミー")) name = "";
            enemyNames[id] = name.isEmpty() ? "Enemy " + id : name;
            if (id >= 2 && !name.isEmpty() && enemyRows[id].length >= 13) {
                items.add(new Item(ENEMY, String.format(Locale.ROOT, "%s (enemy %d)", name, id),
                        enemyRows[id], null, null));
            }
        }
        for (Entry e : list("DataLocal")) addStage(e.name, stageNames, mapNames, mapStars);
    }

    private void addStage(String file, Map<String, String[]> names, Map<Integer, String> mapNames,
                          Map<Integer, int[]> mapStars) {
        Matcher m = STAGE_FILE.matcher(file);
        if (!m.matches()) return;
        String code = m.group(1);
        int map = Integer.parseInt(m.group(2));
        int stage = m.group(4) == null ? -1 : Integer.parseInt(m.group(4));
        Integer mapId = null;
        String mapName;
        String stageName = null;
        if (m.group(3) != null) {
            mapName = "Cats of the Cosmos invasion" + (m.group(3).endsWith("_Z") ? " (Zombie)" : "");
        } else if (code == null) {
            if (stage >= 0) return;
            stage = map;
            mapName = "Empire of Cats";
            stageName = storyName(names.get("0"), stage);
        } else if (code.equals("W") || code.equals("Space") || code.equals("Z")) {
            // Files count chapters 0-2, 4-6, 7-9. Number 3 is not used.
            int chapter = map >= 4 ? map - 1 : map;
            int part = chapter / 3;
            mapId = code.equals("Z") ? 20000 + part * 1000 + chapter % 3 : 3000 + chapter;
            mapName = mapNames.get(mapId);
            stageName = storyName(names.get(String.valueOf(part)), stage);
        } else {
            Integer base = MAP_BASE.get(code);
            if (base != null) mapId = base + map;
            mapName = mapId == null ? null : mapNames.get(mapId);
            String[] table = names.get(code.equals("EX") ? "RE" : code);
            if (table != null && map < table.length) {
                String[] row = table[map].split("\\|");
                if (stage >= 0 && stage < row.length) stageName = row[stage].trim();
            }
        }
        if (mapName == null || mapName.isEmpty()) mapName = "Map " + code + " " + map;
        if (stageName == null || stageName.isEmpty() || stageName.equals("＠")) {
            stageName = "Stage " + (stage + 1);
        }
        items.add(new Item(STAGE, mapName + " - " + stageName + " (" + file.replace(".csv", "") + ")",
                null, file, mapId == null ? null : mapStars.get(mapId)));
    }

    /** Story name lists run backwards for the first 46 stages, so Korea (stage 0) is line 45. */
    private static String storyName(String[] table, int stage) {
        int line = stage < 46 ? 45 - stage : stage;
        if (table == null || line < 0 || line >= table.length || stage > 47) return null;
        return table[line].replace("|", "").trim();
    }

    /** Case-insensitive. All words must appear in the title. */
    public List<Item> search(int kind, String query, int limit) {
        String[] words = query.trim().toLowerCase(Locale.ROOT).split("\\s+");
        List<Item> found = new ArrayList<>();
        for (Item item : items) {
            if (item.kind != kind) continue;
            boolean match = true;
            for (String word : words) match &= item.search.contains(word);
            if (match) found.add(item);
            if (found.size() >= limit) break;
        }
        return found;
    }

    /** Slow for stages, which are read from the pack. Call it off the UI thread. */
    public String details(Item item) throws IOException {
        try {
            return item.kind == STAGE ? stageDetails(item) : item.title + "\n\n"
                    + stats(item.row, item.kind == ENEMY);
        } catch (RuntimeException e) {
            throw new FormatException(item.title + " has an unknown format", e);
        }
    }

    /**
     * HP, hits, speed, damage, TBA and range are columns 0-5 in both files. Enemy rows lack the
     * recharge column, so later columns are one lower (area 11/12, foreswing 12/13). Extra hits are
     * columns 59-62 for units and 55-58 for enemies. Community: column names, TBA and recharge
     * being stored at half their length, and the DPS formula.
     */
    private static String stats(int[] v, boolean enemy) {
        int[] damage = {v[3], at(v, enemy ? 55 : 59), at(v, enemy ? 56 : 60)};
        int[] foreswing = {v[enemy ? 12 : 13], at(v, enemy ? 57 : 61), at(v, enemy ? 58 : 62)};
        int total = 0;
        int last = 0;
        StringBuilder hits = new StringBuilder();
        StringBuilder swings = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            if (i > 0 && damage[i] <= 0) break;
            total += damage[i];
            last = foreswing[i];
            hits.append(i == 0 ? "" : " + ").append(damage[i]);
            swings.append(i == 0 ? "" : " / ").append(foreswing[i]);
        }
        int tba = v[4] * 2;
        int cycle = Math.max(1, last + Math.max(0, tba - 1));
        return "HP: " + v[0]
                + "\nDMG: " + hits + (damage[1] > 0 ? " = " + total : "")
                + (v[enemy ? 11 : 12] == 1 ? " (area)" : " (single)")
                + String.format(Locale.ROOT, "\nDPS: %.1f at most", total * 30.0 / cycle)
                + "\nRange: " + v[5]
                + "\nTBA: " + tba + " frames"
                + "\nForeswing: " + swings + " frames"
                + "\nSpeed: " + v[2]
                + "\nKB: " + v[1]
                + (enemy ? "\nMoney: " + v[6] : "\nCost: " + v[6] + " (Chapter 1)\nRecharge: " + v[7] * 2 + " frames")
                + (enemy ? "\n\nAt 100% strength." : "\n\nBase values at level 1, before treasures.")
                + " Column meanings partly follow community documentation. DPS can be lower: most"
                + " attack animations are not in the app, so their length is unknown.";
    }

    private String stageDetails(Item item) throws IOException {
        String[][] found = new String[1][];
        read("DataLocal", item.file::equals, (name, data) -> found[0] = lines(data));
        if (found[0] == null) throw new FormatException(item.file + " is missing", null);
        List<int[]> rows = new ArrayList<>();
        for (String line : found[0]) {
            int[] v = numbers(line);
            if (v.length > 0) rows.add(v);
        }
        // Most files start with a castle line of six numbers (seven in one). Story files start with the header.
        int header = !rows.isEmpty() && rows.get(0).length <= 7 ? 1 : 0;
        if (rows.size() <= header || rows.get(header).length < 6) {
            throw new FormatException(item.file + " has an unknown format", null);
        }
        int[] head = rows.get(header);
        StringBuilder out = new StringBuilder(item.title)
                .append("\n\nWidth: ").append(head[0]).append("\nBase HP: ").append(head[1])
                .append("\nMost enemies at once: ").append(head[5]);
        if (item.stars != null && item.stars.length > 1) {
            out.append("\nMultiply by stars:");
            for (int i = 0; i < item.stars.length; i++) {
                out.append(i == 0 ? " " : ", ").append(i + 1).append("★ ").append(item.stars[i]).append('%');
            }
        }
        if (item.file.matches("stage\\d+\\.csv")) {
            out.append("\nThis file has no strength column. Community values: Chapter 1 100%,"
                    + " Chapter 2 150%, Chapter 3 400%.");
        }
        out.append('\n');
        for (int i = header + 1; i < rows.size(); i++) {
            int[] v = rows.get(i);
            if (v.length < 9 || v[0] <= 0) continue;
            int strength = at(v, 9) > 0 ? v[9] : 100;
            // Column 11 is a separate attack strength in newer files (community).
            int attack = at(v, 11) > 0 ? v[11] : strength;
            String name = v[0] < enemyNames.length ? enemyNames[v[0]] : "Enemy " + v[0];
            out.append("\n").append(name).append(": ").append(strength).append('%');
            if (attack != strength) out.append(" HP / ").append(attack).append("% attack");
            if (v[8] > 0) out.append(" (boss)");
            if (v[0] < enemyRows.length && enemyRows[v[0]].length >= 13) {
                int[] e = enemyRows[v[0]];
                long damage = (long) e[3] + Math.max(0, at(e, 55)) + Math.max(0, at(e, 56));
                out.append("\n  HP ").append((long) e[0] * strength / 100)
                        .append(", DMG ").append(damage * attack / 100);
            }
            out.append(", count ").append(v[1] == 0 ? "unlimited" : String.valueOf(v[1]));
        }
        return out.toString();
    }

    // Text helpers.

    private static int at(int[] v, int i) {
        return i < v.length ? v[i] : 0;
    }

    private static String[] lines(byte[] data) {
        String text = new String(data, StandardCharsets.UTF_8);
        if (text.startsWith("\uFEFF")) text = text.substring(1);
        return text.split("\r?\n", -1);
    }

    private static int[][] rows(String[] lines) {
        int[][] rows = new int[lines.length][];
        for (int i = 0; i < lines.length; i++) rows[i] = numbers(lines[i]);
        return rows;
    }

    /** The whole numbers at the start of a line, up to the first other value or comment. */
    private static int[] numbers(String line) {
        int comment = line.indexOf("//");
        String[] parts = (comment >= 0 ? line.substring(0, comment) : line).split(",");
        int[] out = new int[parts.length];
        int n = 0;
        for (String part : parts) {
            Integer value = number(part);
            if (value == null) break;
            out[n++] = value;
        }
        return java.util.Arrays.copyOf(out, n);
    }

    private static Integer number(String s) {
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static byte[] hex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    private static byte[] readAll(InputStream in, int max) throws IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int n; (n = in.read(buffer)) > 0; ) {
            out.write(buffer, 0, n);
            if (out.size() > max) throw new FormatException("A list file is too large", null);
        }
        return out.toByteArray();
    }

    private static byte[] readExactly(InputStream in, int size) throws IOException {
        byte[] out = new byte[size];
        for (int at = 0; at < size; ) {
            int n = in.read(out, at, size - at);
            if (n < 0) throw new EOFException();
            at += n;
        }
        return out;
    }

    private static void skip(InputStream in, long count) throws IOException {
        while (count > 0) {
            long n = in.skip(count);
            if (n <= 0) {
                if (in.read() < 0) throw new EOFException();
                n = 1;
            }
            count -= n;
        }
    }
}
