package app.southstar21.extension.instagram.menu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import app.southstar21.extension.instagram.BuildConfig;
import app.southstar21.extension.instagram.menu.Changelog;

/**
 * The patches' changelog for Instagram, baked in at build time from CHANGELOG.md (see the
 * extension's build script): versions newest first, each with its new features, fixes and
 * improvements.
 */
public final class Changelog {
    public static final String NEW = "new", FIX = "fix", BETTER = "better";

    public static final class Version {
        public final String name;
        /** As written, yyyy-mm-dd. */
        public final String date;
        public final List<Section> sections = new ArrayList<>();

        Version(String name, String date) {
            this.name = name;
            this.date = date;
        }

        public int count() {
            int n = 0;
            for (Section s : sections) n += s.items.size();
            return n;
        }
    }

    public static final class Section {
        public final String kind;
        public final List<String> items = new ArrayList<>();

        Section(String kind) {
            this.kind = kind;
        }
    }

    private static List<Version> all;

    private Changelog() {
    }

    public static String installed() {
        return BuildConfig.PATCHES_VERSION;
    }

    /** Every version with Instagram changes, newest first. */
    public static List<Version> all() {
        if (all != null) return all;
        List<Version> versions = new ArrayList<>();
        Version version = null;
        Section section = null;
        for (String line : BuildConfig.CHANGELOG.split("\n")) {
            if (line.startsWith("# ")) {
                String[] parts = line.substring(2).split(" ");
                version = new Version(parts[0], parts.length > 1 ? parts[1] : "");
                versions.add(version);
                section = null;
            } else if (line.startsWith("= ") && version != null) {
                section = new Section(line.substring(2));
                version.sections.add(section);
            } else if (line.startsWith("- ") && section != null) {
                section.items.add(line.substring(2));
            }
        }
        all = versions;
        return versions;
    }

    /**
     * What changed after {@code since} up to the installed version, as one list per kind:
     * updates skipped in between are included, and an item listed again in a later version
     * (a release repeating its pre-releases) shows once. With {@code since} not known, the
     * installed version and the earlier releases of its minor version: 1.7.1 shows 1.7.0's
     * changes too, as the update in Morphe Manager does.
     */
    public static List<Section> since(String since) {
        Set<String> newItems = new LinkedHashSet<>(), fixes = new LinkedHashSet<>(), better = new LinkedHashSet<>();
        String installed = installed();
        for (Version v : all()) {
            if (compare(v.name, installed) > 0) continue;
            if (since != null && compare(v.name, since) <= 0) break;
            if (since == null && !v.name.equals(installed)) {
                if (!minor(v.name).equals(minor(installed))) break;
                if (v.name.contains("-")) continue; // Its release lists it again.
            }
            for (Section s : v.sections) {
                (NEW.equals(s.kind) ? newItems : FIX.equals(s.kind) ? fixes : better).addAll(s.items);
            }
        }
        List<Section> out = new ArrayList<>();
        add(out, NEW, newItems);
        add(out, BETTER, better);
        add(out, FIX, fixes);
        return out;
    }

    private static void add(List<Section> out, String kind, Set<String> items) {
        if (items.isEmpty()) return;
        Section s = new Section(kind);
        s.items.addAll(items);
        out.add(s);
    }

    public static String label(String kind) {
        return NEW.equals(kind) ? "New" : FIX.equals(kind) ? "Fixed" : "Improved";
    }

    /**
     * Compares versions like 1.6.0 and 1.6.0-dev.5: by their numbers, then a release after
     * its pre-releases, then pre-releases by their own numbers.
     */
    public static int compare(String a, String b) {
        String[] pa = a.split("-", 2), pb = b.split("-", 2);
        int c = compareNumbers(pa[0], pb[0]);
        if (c != 0) return c;
        if (pa.length == 1 || pb.length == 1) return Integer.compare(pb.length, pa.length);
        return compareNumbers(pa[1].replaceAll("[^0-9.]", ""), pb[1].replaceAll("[^0-9.]", ""));
    }

    /** "1.7" for 1.7.1 or 1.7.1-dev.2. */
    private static String minor(String version) {
        String[] parts = version.split("-", 2)[0].split("\\.");
        return parts.length > 1 ? parts[0] + "." + parts[1] : parts[0];
    }

    private static int compareNumbers(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? number(x[i]) : 0, q = i < y.length ? number(y[i]) : 0;
            if (p != q) return Integer.compare(p, q);
        }
        return 0;
    }

    private static int number(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
