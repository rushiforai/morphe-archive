package app.southstar21.extension.instagram.liquidglass;

import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.instagram.settings.Settings;

/**
 * The builds saved in the garage, newest first: each a name and its {@link BuildCode}, so a saved
 * build, a shared one and (later) a community theme are the same thing. Kept apart from the
 * settings, so resetting the settings doesn't throw them away.
 */
final class SavedBuilds {
    private static final String KEY = "liquid_glass_saved_builds";
    static final int MAX = 40;

    static final class Build {
        final String name;
        final String code;
        /** When it was saved, in milliseconds, or 0 if not known. */
        final long savedAt;

        Build(String name, String code, long savedAt) {
            this.name = name;
            this.code = code;
            this.savedAt = savedAt;
        }
    }

    private SavedBuilds() {
    }

    static List<Build> all() {
        List<Build> list = new ArrayList<>();
        SharedPreferences prefs = Settings.preferencesOrNull();
        String stored = prefs != null ? prefs.getString(KEY, "") : "";
        // A line each: name, code and when it was saved, tab separated.
        for (String line : stored.split("\n")) {
            String[] parts = line.split("\t");
            if (parts.length < 2 || parts[0].isEmpty() || parts[1].isEmpty()) continue;
            long at = 0;
            if (parts.length > 2) {
                try {
                    at = Long.parseLong(parts[2]);
                } catch (NumberFormatException ignored) {
                }
            }
            list.add(new Build(parts[0], parts[1], at));
        }
        return list;
    }

    /** The ones {@code format} reads, newest first. */
    static List<Build> all(BuildCode format) {
        List<Build> list = all();
        for (int i = list.size() - 1; i >= 0; i--) if (!list.get(i).code.startsWith(format.prefix)) list.remove(i);
        return list;
    }

    /** The letter after SS21 tells the glass's codes from the Expressive ones. */
    private static boolean sameKind(String a, String b) {
        return a.startsWith(BuildCode.EXPRESSIVE.prefix) == b.startsWith(BuildCode.EXPRESSIVE.prefix);
    }

    private static int count(List<Build> list, String code) {
        int n = 0;
        for (Build b : list) if (sameKind(b.code, code)) n++;
        return n;
    }

    /** The saved build with this code, or null. */
    static Build withCode(String code) {
        for (Build b : all()) if (b.code.equals(code)) return b;
        return null;
    }

    /**
     * Adds a build at the top; the oldest go once there are {@link #MAX}. Returns the one added
     * and, after it, the ones that made room (oldest last), for saying so and for {@link #undoAdd}.
     */
    static List<Build> add(String name, String code) {
        List<Build> list = all();
        Build added = new Build(clean(name), code, System.currentTimeMillis());
        list.add(0, added);
        List<Build> out = new ArrayList<>();
        out.add(added);
        // Each garage has room for its own.
        while (count(list, code) > MAX) {
            int oldest = list.size() - 1;
            while (!sameKind(list.get(oldest).code, code)) oldest--;
            out.add(1, list.remove(oldest));
        }
        store(list);
        return out;
    }

    /** Takes back an {@link #add}: the build added goes, the ones that made room come back at the end. */
    static void undoAdd(List<Build> added) {
        List<Build> list = all();
        Build build = added.get(0);
        for (int i = 0; i < list.size(); i++) {
            Build b = list.get(i);
            if (b.code.equals(build.code) && b.savedAt == build.savedAt) {
                list.remove(i);
                break;
            }
        }
        for (int i = added.size() - 1; i >= 1; i--) list.add(added.get(i));
        store(list);
    }

    static void rename(String code, String name) {
        List<Build> list = all();
        for (int i = 0; i < list.size(); i++) {
            Build b = list.get(i);
            if (b.code.equals(code)) list.set(i, new Build(clean(name), code, b.savedAt));
        }
        store(list);
    }

    static void remove(String code) {
        List<Build> list = all();
        for (int i = list.size() - 1; i >= 0; i--) if (list.get(i).code.equals(code)) list.remove(i);
        store(list);
    }

    /** Puts a removed build back where it was. */
    static void restore(int index, Build build) {
        List<Build> list = all();
        list.add(Math.max(0, Math.min(list.size(), index)), build);
        store(list);
    }

    /** A name that fits on a line: no tabs or line breaks, not empty, not too long. */
    static String clean(String name) {
        String s = name == null ? "" : name.replaceAll("[\\t\\n\\r]+", " ").trim();
        if (s.isEmpty()) s = "My build";
        if (s.length() <= 40) return s;
        // Not between the two halves of an emoji.
        return s.substring(0, Character.isHighSurrogate(s.charAt(39)) ? 39 : 40).trim();
    }

    private static void store(List<Build> list) {
        SharedPreferences prefs = Settings.preferencesOrNull();
        if (prefs == null) return;
        StringBuilder out = new StringBuilder();
        for (Build b : list) out.append(b.name).append('\t').append(b.code).append('\t').append(b.savedAt).append('\n');
        prefs.edit().putString(KEY, out.toString()).apply();
    }
}
