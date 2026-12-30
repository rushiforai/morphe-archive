package app.template.extension.hevalcontrols;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Exports the user's Patch settings choices as plain text and reads such text back (profiles,
 * backup and import). Pure Java: it only reads {@link HevalSettings} and writes through
 * {@link HevalSettings#applyChoices(Map, Map)}.
 *
 * <p>Format, version 1, one record per line:
 * <pre>
 * hevalcontrols-settings:1
 * f TAB featureId TAB 1|0          a runtime switch, as chosen
 * l TAB listId TAB key             one picked key of a list setting (one line per key)
 * # TAB name TAB value             metadata (files only, 2026-12-19): app, app_version, bundle, exported
 * </pre>
 * Lines starting with {@code #} are metadata or comments and never count as skipped. A settings file
 * ({@link #exportFile}) is the same text with metadata after the header, so the clipboard, profiles and
 * files share one reader.
 * Keys cannot hold a tab or line break ({@link HevalSettings#isValidKey(String)}), so no escaping
 * is needed. Only choices are exported: the pause, safe mode, the theme and the options a picker has
 * seen are not part of a profile.
 *
 * <p>Importing is forgiving: a record for a feature this app does not have, of the wrong kind or
 * with a bad value is skipped and counted, never fatal; text without the header is rejected as a
 * whole. A list that appears in the registry but has no line in the text is imported as empty (the
 * text is a full snapshot).
 */
public final class SettingsTransfer {
    public static final String HEADER = "hevalcontrols-settings:";
    public static final int VERSION = 1;
    /** Larger input is rejected unread (a settings text of every feature is a few KB). */
    public static final int MAX_CHARS = 256 * 1024;
    /** At most this many ignored records are named in {@link Parsed#ignored}. */
    static final int MAX_IGNORED_NAMES = 20;

    private SettingsTransfer() { }

    /**
     * {@link #export(Registry)} with metadata for a file: the app's package and version, the bundle and
     * the export time (UTC, ISO 8601). Values cannot hold a tab or line break (they are replaced).
     */
    public static String exportFile(Registry registry, String appPackage, String appVersion, String bundle, long nowMillis) {
        String body = export(registry);
        int split = body.indexOf('\n') + 1;
        java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.ROOT);
        iso.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        StringBuilder meta = new StringBuilder();
        meta(meta, "app", appPackage);
        meta(meta, "app_version", appVersion);
        meta(meta, "bundle", bundle);
        meta(meta, "exported", iso.format(new java.util.Date(nowMillis)));
        return body.substring(0, split) + meta + body.substring(split);
    }

    private static void meta(StringBuilder out, String name, String value) {
        if (value == null || value.isEmpty()) return;
        out.append("#\t").append(name).append('\t').append(value.replaceAll("[\\t\\r\\n]", " ")).append('\n');
    }

    /** The user's current choices for every runtime switch and list of {@code registry}. Never null. */
    public static String export(Registry registry) {
        StringBuilder out = new StringBuilder(HEADER).append(VERSION).append('\n');
        for (Feature feature : registry.features()) {
            // A page keeps its own values; it has no choice to export.
            if (feature.buildTimeOnly || feature.isPage()) continue;
            if (feature.isList()) {
                for (String key : new TreeSet<>(HevalSettings.pickedHidden(feature.id))) {
                    out.append("l\t").append(feature.id).append('\t').append(key).append('\n');
                }
                // What a turned around list keeps for the other way: a setting older versions skip.
                for (String key : new TreeSet<>(HevalSettings.pickedOtherWay(feature.id))) {
                    out.append("l\t").append(feature.id).append(HevalSettings.OTHER_SUFFIX).append('\t').append(key).append('\n');
                }
            } else {
                out.append("f\t").append(feature.id).append('\t').append(HevalSettings.isChosen(feature.id) ? '1' : '0').append('\n');
            }
        }
        return out.toString();
    }

    /** What reading a settings text found. */
    public static final class Parsed {
        /** False when the text is not a Patch settings export of a version this build can read. */
        public final boolean valid;
        public final Map<String, Boolean> switches;
        public final Map<String, Set<String>> lists;
        /** Records skipped: unknown feature, wrong kind, bad value or malformed line. */
        public final int skipped;
        /** Feature ids of skipped records (at most {@link #MAX_IGNORED_NAMES}, no duplicates), for the report. */
        public final List<String> ignored;
        /**
         * Skipped lines that are not a usable record (wrong shape, kind or value); the rest of {@link #skipped}
         * name a setting this app doesn't have.
         */
        public final int unreadable;
        /** Metadata lines ({@code # TAB name TAB value}) by name; empty for clipboard text and profiles. */
        public final Map<String, String> meta;
        /** Why an invalid text was rejected, in a few words; empty when valid. */
        public final String reason;

        Parsed(boolean valid, Map<String, Boolean> switches, Map<String, Set<String>> lists, int skipped) {
            this(valid, switches, lists, skipped, new ArrayList<String>(), new LinkedHashMap<String, String>(), "", 0);
        }

        Parsed(boolean valid, Map<String, Boolean> switches, Map<String, Set<String>> lists, int skipped,
               List<String> ignored, Map<String, String> meta, String reason, int unreadable) {
            this.unreadable = unreadable;
            this.valid = valid;
            this.switches = Collections.unmodifiableMap(switches);
            this.lists = Collections.unmodifiableMap(lists);
            this.skipped = skipped;
            this.ignored = Collections.unmodifiableList(ignored);
            this.meta = Collections.unmodifiableMap(meta);
            this.reason = reason;
        }

        /** True when the metadata names an app other than {@code appPackage} (missing metadata is not other). */
        public boolean fromOtherApp(String appPackage) {
            String app = meta.get("app");
            return app != null && appPackage != null && !app.equals(appPackage);
        }

        /** How many choices applying this changes or confirms. */
        public int count() {
            return switches.size() + lists.size();
        }

        /** How many settings the text itself names: its switches and the lists it has entries for. */
        public int named() {
            int n = switches.size();
            for (Set<String> keys : lists.values()) if (!keys.isEmpty()) n++;
            return n;
        }
    }

    /** Reads {@code text} against {@code registry}. Never throws. */
    public static Parsed parse(String text, Registry registry) {
        Map<String, Boolean> switches = new LinkedHashMap<>();
        Map<String, Set<String>> lists = new LinkedHashMap<>();
        try {
            if (text == null || text.trim().isEmpty()) return invalid("empty");
            if (text.length() > MAX_CHARS) return invalid("too large");
            // A file saved by an editor may start with a byte order mark.
            if (text.charAt(0) == '\ufeff') text = text.substring(1);
            String[] lines = text.split("\n", -1);
            String header = lines.length == 0 ? "" : stripCr(lines[0]).trim();
            if (header.startsWith(HEADER) && !header.equals(HEADER + VERSION)) {
                // Only a larger version number means a newer bundle wrote it; anything else is a damaged file.
                return invalid(isNewerVersion(header.substring(HEADER.length())) ? "newer format" : "not Patch settings");
            }
            if (!header.equals(HEADER + VERSION)) return invalid("not Patch settings");
            List<String> ignored = new ArrayList<>();
            Map<String, String> meta = new LinkedHashMap<>();
            // Every list of this app starts empty: the text is a snapshot.
            for (Feature feature : registry.features()) {
                if (feature.isList() && !feature.buildTimeOnly) lists.put(feature.id, new TreeSet<String>());
            }
            int skipped = 0;
            int unreadable = 0;
            for (int i = 1; i < lines.length; i++) {
                String line = stripCr(lines[i]);
                if (line.isEmpty()) continue;
                String[] fields = line.split("\t", -1);
                if (line.startsWith("#")) {
                    if (fields.length == 3 && "#".equals(fields[0]) && meta.size() < 16) meta.put(fields[1], fields[2]);
                    continue;
                }
                if (fields.length != 3) {
                    skipped++;
                    unreadable++;
                    continue;
                }
                boolean other = fields[1].endsWith(HevalSettings.OTHER_SUFFIX);
                Feature feature = registry.feature(other
                        ? fields[1].substring(0, fields[1].length() - HevalSettings.OTHER_SUFFIX.length()) : fields[1]);
                if (feature == null || feature.buildTimeOnly) {
                    skipped++;
                    note(ignored, fields[1]);
                } else if ("f".equals(fields[0]) && !other && feature.isSwitch() && ("1".equals(fields[2]) || "0".equals(fields[2]))) {
                    switches.put(feature.id, "1".equals(fields[2]));
                } else if ("l".equals(fields[0]) && feature.isList() && HevalSettings.isValidKey(fields[2])) {
                    Set<String> keys = lists.get(fields[1]);
                    // Only named when there are any: a text without them leaves the user's alone.
                    if (keys == null) lists.put(fields[1], keys = new TreeSet<>());
                    keys.add(fields[2]);
                } else {
                    // This app has the setting, but the record's kind or value is wrong.
                    skipped++;
                    unreadable++;
                }
            }
            for (Feature feature : registry.features()) {
                // "Hide countries in one sport" is as old as "Only show ...", which every export names since. A text from
                // before cannot know what is picked there, so it is not named and stays as it is.
                String sport = feature.id + "_sport";
                if (feature.isList() && registry.feature(feature.id + HevalSettings.ONLY_SUFFIX) != null
                        && !switches.containsKey(feature.id + HevalSettings.ONLY_SUFFIX)
                        && lists.containsKey(sport) && lists.get(sport).isEmpty()) lists.remove(sport);
            }
            return new Parsed(true, switches, lists, skipped, ignored, meta, "", unreadable);
        } catch (RuntimeException unexpected) {
            return invalid("unreadable");
        }
    }

    private static Parsed invalid(String reason) {
        return new Parsed(false, new LinkedHashMap<String, Boolean>(), new LinkedHashMap<String, Set<String>>(), 0,
                new ArrayList<String>(), new LinkedHashMap<String, String>(), reason, 0);
    }

    private static void note(List<String> ignored, String id) {
        if (ignored.size() < MAX_IGNORED_NAMES && Feature.isValidId(id) && !ignored.contains(id)) ignored.add(id);
    }

    /**
     * The switches of {@code parsed}, and "Only show ..." off for a list whose text doesn't name that switch. Every
     * export names it, so such a text is older than the switch, when a list could only hide: read with the switch on,
     * the hidden countries would become the only ones shown.
     */
    static Map<String, Boolean> switchesOf(Parsed parsed) {
        Map<String, Boolean> switches = new LinkedHashMap<>(parsed.switches);
        for (String id : parsed.lists.keySet()) {
            String only = id + HevalSettings.ONLY_SUFFIX;
            if (HevalSettings.turnedAroundBy(Registry.get(), only) != null && !switches.containsKey(only)) switches.put(only, false);
        }
        return switches;
    }

    /** The list that {@code name} of a text is about: the picks of the other way are part of the same row. */
    private static String listOf(String name) {
        return name.endsWith(HevalSettings.OTHER_SUFFIX) ? name.substring(0, name.length() - HevalSettings.OTHER_SUFFIX.length()) : name;
    }

    /** The user's picks that {@code name} of {@code parsed} replaces: of the way the text uses, which may be the one that is aside. */
    private static Set<String> replacedBy(Parsed parsed, String name) {
        String list = listOf(name), only = list + HevalSettings.ONLY_SUFFIX;
        Boolean next = switchesOf(parsed).get(only);
        boolean turned = next != null && next != HevalSettings.isChosen(only);
        return turned == name.equals(list) ? HevalSettings.pickedOtherWay(list) : HevalSettings.pickedHidden(list);
    }

    /** How many lists the user filled {@code parsed} empties. */
    public static int emptied(Parsed parsed) {
        Set<String> emptied = new java.util.HashSet<>();
        for (Map.Entry<String, Set<String>> entry : parsed.lists.entrySet()) {
            if (entry.getValue().isEmpty() && !replacedBy(parsed, entry.getKey()).isEmpty()) emptied.add(listOf(entry.getKey()));
        }
        return emptied.size();
    }

    /** Applies {@code parsed} in one write. False for an invalid text or a failed write. */
    public static boolean apply(Parsed parsed) {
        if (parsed == null || !parsed.valid) return false;
        return HevalSettings.applyChoices(switchesOf(parsed), parsed.lists);
    }

    /**
     * How many rows applying {@code parsed} would change, or -1 for an invalid text. The options of one
     * choice or checklist count once, and so do a list, its other picks and the switch that turns it around.
     */
    public static int changes(Parsed parsed) {
        return parsed == null || !parsed.valid ? -1 : differences(parsed).size();
    }

    /**
     * What applying {@code parsed} would change, one line per row in the order of the screen: "Hide ads: Off → On",
     * "Hide countries: 3 hidden → 12 hidden". Empty for an invalid text and when nothing changes.
     */
    public static List<String> differences(Parsed parsed) {
        List<String> lines = new ArrayList<>();
        if (parsed == null || !parsed.valid) return lines;
        Map<String, Boolean> next = switchesOf(parsed);
        for (SettingsLayout.Item item : SettingsLayout.of(Registry.get().features()).items) {
            String before, after;
            if (item.type == SettingsLayout.Item.FIXED || item.type == SettingsLayout.Item.PAGE) continue;
            if (item.type == SettingsLayout.Item.LIST) {
                String id = item.feature.id, only = id + HevalSettings.ONLY_SUFFIX;
                boolean isOnly = HevalSettings.isChosen(only), willBeOnly = next.containsKey(only) ? next.get(only) : isOnly;
                Set<String> now = HevalSettings.pickedHidden(id);
                Set<String> then = parsed.lists.containsKey(id) ? parsed.lists.get(id)
                        : willBeOnly == isOnly ? now : HevalSettings.pickedOtherWay(id);
                if (willBeOnly == isOnly && then.equals(now)) {
                    String other = id + HevalSettings.OTHER_SUFFIX;
                    if (parsed.lists.containsKey(other) && !parsed.lists.get(other).equals(HevalSettings.pickedOtherWay(id))) {
                        lines.add(item.title + ": the picks kept for " + (isOnly ? "hiding" : "only showing") + " change");
                    }
                    continue;
                }
                before = picks(item.feature, now, isOnly);
                after = picks(item.feature, then, willBeOnly);
                if (before.equals(after)) after = "other picks, " + after;
            } else {
                before = switches(item, null);
                after = switches(item, next);
                if (before.equals(after)) continue;
            }
            lines.add(item.title + ": " + before + " \u2192 " + after);
        }
        return lines;
    }

    /** What a list holds, in the words of its row. */
    private static String picks(Feature list, Set<String> picks, boolean only) {
        if (picks.isEmpty()) return list.isHours() ? "Off" : only ? "All shown" : "None";
        if (list.isHours()) return picks.iterator().next().replace("-", " to ");
        if (list.isWords()) {
            StringBuilder words = new StringBuilder();
            for (String word : new TreeSet<>(picks)) words.append(words.length() == 0 ? "" : ", ").append(word);
            return words.toString();
        }
        return picks.size() + (only ? " shown" : list.name.startsWith("Marked ") ? " marked" : " hidden");
    }

    /** What a switch, choice or checklist row says with {@code next} over the user's choices (null: right now). */
    private static String switches(SettingsLayout.Item item, Map<String, Boolean> next) {
        List<String> on = new ArrayList<>();
        for (Feature option : item.options) {
            Boolean wanted = next == null ? null : next.get(option.id);
            if (wanted == null ? HevalSettings.isChosen(option.id) : wanted) {
                on.add(item.type == SettingsLayout.Item.CHECKLIST ? option.label : option.name);
            }
        }
        if (item.type == SettingsLayout.Item.SWITCH) return on.isEmpty() ? "Off" : "On";
        if (item.type == SettingsLayout.Item.CHECKLIST) return SettingsLayout.Item.hidden(on, item.options.size());
        // One option at a time: the one the text turns on wins over one it doesn't know.
        if (next != null) for (Feature option : item.options) if (Boolean.TRUE.equals(next.get(option.id))) return option.name;
        return on.isEmpty() ? "Normal" : on.get(0);
    }

    /** The feature ids a text names that this app lists, for tests and messages. */
    static List<String> featureIds(Parsed parsed) {
        List<String> ids = new ArrayList<>(parsed.switches.keySet());
        ids.addAll(parsed.lists.keySet());
        return ids;
    }

    private static boolean isNewerVersion(String version) {
        try {
            return Integer.parseInt(version.trim()) > VERSION;
        } catch (NumberFormatException notANumber) {
            return false;
        }
    }

    private static String stripCr(String line) {
        return line.endsWith("\r") ? line.substring(0, line.length() - 1) : line;
    }
}
