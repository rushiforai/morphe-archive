package app.southstar21.extension.instagram;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The one place the patches record that a feature broke. A feature that runs into an error it
 * can't step around turns itself off for the session and reports it here: the first failure per
 * feature is kept, with where in our code it happened, the Instagram build and the time. The menu
 * shows "Stopped working" on that feature's patch, and a bug report can carry it.
 * <p>
 * Kept in memory, plus a small copy of this session's failures in the app's own preferences, so
 * a report sent after a restart still has them (as the last session's). An Instagram update
 * clears that copy. Nothing here runs until something fails, and nothing here throws.
 */
public final class Health {
    private static final String PREFS = "southstar21_health";
    private static final String KEY_BUILD = "build", KEY_FAILURES = "failures";
    /** At most this many features are kept per session, and stored. */
    static final int MAX_FEATURES = 12;
    /** Frames kept from where it was thrown, whoever's they are, before only ours. */
    static final int FIRST_FRAMES = 3;
    static final int MAX_FRAMES = 10;
    static final int MAX_MESSAGE = 160;
    /** Our classes' package, for picking our frames out of a stack. */
    public static final String OURS = "app.southstar21.";

    /** A feature that can stop working: its patch's title in the menu, and its own name. */
    public static final class Feature {
        public final String patch, name;
        final String key;

        Feature(String patch, String name) {
            this.patch = patch;
            this.name = name;
            this.key = patch + "/" + name;
        }
    }

    /** A feature of the patch titled {@code patch}, named in plain words: "Glow on posts". */
    public static Feature feature(String patch, String name) {
        return new Feature(patch, name);
    }

    /** One feature's first failure. */
    public static final class Failure {
        public final String patch, feature;
        /** The exception's class name, without its package, and its cause's, if any. */
        public final String type, cause;
        /** The exception's own message, first line, cut short; null for none. May hold anything. */
        public final String message;
        /** Where it was thrown, then our frames under it, each as the stack prints it. */
        public final List<String> frames;
        /** Instagram's version code then; 0 when unknown. */
        public final long build;
        public final long time;
        /** From the session before this one. */
        public final boolean lastSession;
        /**
         * A crash's circumstances in our own words (which glass parts were drawing, say); null
         * for none. Never anything from Instagram.
         */
        public final String context;

        Failure(String patch, String feature, String type, String cause, String message, List<String> frames,
                long build, long time, boolean lastSession) {
            this(patch, feature, type, cause, message, frames, build, time, lastSession, null);
        }

        Failure(String patch, String feature, String type, String cause, String message, List<String> frames,
                long build, long time, boolean lastSession, String context) {
            this.patch = patch;
            this.feature = feature;
            this.type = type;
            this.cause = cause;
            this.message = message;
            this.frames = Collections.unmodifiableList(frames);
            this.build = build;
            this.time = time;
            this.lastSession = lastSession;
            this.context = context;
        }

        /** "NullPointerException", or "InvocationTargetException caused by NoSuchFieldException". */
        public String typeLine() {
            return cause == null ? type : type + " caused by " + cause;
        }
    }

    private static final ConcurrentHashMap<String, Failure> NOW = new ConcurrentHashMap<>();
    private static volatile List<Failure> last = Collections.emptyList();
    private static volatile Context app;
    private static volatile long build;

    private Health() {
    }

    /**
     * Records that {@code feature} stopped working because of {@code t}: the first time only, with
     * its stack in the log. Call it where the feature turns itself off. Never throws.
     */
    public static void report(Feature feature, Throwable t) {
        try {
            if (feature == null || NOW.containsKey(feature.key) || NOW.size() >= MAX_FEATURES) return;
            Failure f = failure(feature, t, build, System.currentTimeMillis());
            if (NOW.putIfAbsent(feature.key, f) != null) return;
            Log.w(InstagramHooks.TAG, feature.patch + ": " + feature.name + " stopped working", t);
            store();
        } catch (Throwable ignored) {
            // Never more trouble than the failure itself.
        }
    }

    /** Whether {@code feature} stopped working in this session. */
    public static boolean isBroken(Feature feature) {
        return feature != null && !NOW.isEmpty() && NOW.containsKey(feature.key);
    }

    /** This session's failures of the patch titled {@code patch}, oldest first. */
    public static List<Failure> now(String patch) {
        List<Failure> out = new ArrayList<>();
        if (NOW.isEmpty() || patch == null) return out;
        for (Failure f : NOW.values()) if (patch.equals(f.patch)) out.add(f);
        sort(out);
        return out;
    }

    /** Instagram's version code, once {@link #load} ran; 0 before that or when unknown. */
    public static long build() {
        return build;
    }

    /** How many features stopped working in this session. */
    public static int stoppedCount() {
        return NOW.size();
    }

    /** The menu's word for {@code stopped} features: "All working", "1 stopped", "3 stopped". */
    public static String status(int stopped) {
        return status(stopped, 0);
    }

    /**
     * The menu's word for {@code stopped} features and {@code issues}, the known issues posted for
     * this build: "All working", "1 stopped", "1 known issue", "2 stopped, 1 known issue".
     */
    public static String status(int stopped, int issues) {
        String known = issues <= 0 ? null : Tr.n(issues, "1 known issue", "%s known issues");
        if (stopped <= 0) return known != null ? known : Tr.t("All working");
        return known != null ? Tr.f("%1$s stopped, %2$s", stopped, known) : Tr.f("%s stopped", stopped);
    }

    /** The failures restored from the stored copy: the last session's, oldest first. */
    public static List<Failure> lastSession() {
        return last;
    }

    /** Every failure known: this session's, oldest first, then the last session's. */
    public static List<Failure> snapshot() {
        List<Failure> out = new ArrayList<>(NOW.values());
        sort(out);
        out.addAll(last);
        return out;
    }

    /**
     * Once, as Instagram starts: takes the stored copy as the last session's failures (none after
     * an update), and stores this session's from now on. Never throws.
     */
    public static void load(Context context) {
        try {
            if (app != null || context == null) return;
            Context c = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            long code = versionCode(c);
            SharedPreferences prefs = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String stored = prefs.getString(KEY_FAILURES, null);
            if (stored != null && prefs.getLong(KEY_BUILD, -1) == code) last = decode(stored);
            build = code;
            app = c;
            if (stored != null) prefs.edit().clear().apply();
            // Anything that failed before this ran.
            if (!NOW.isEmpty()) store();
        } catch (Throwable ignored) {
            // Memory only.
        }
    }

    private static synchronized void store() {
        Context c = app;
        if (c == null) return;
        List<Failure> all = new ArrayList<>(NOW.values());
        sort(all);
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong(KEY_BUILD, build)
                .putString(KEY_FAILURES, encode(all))
                .apply();
    }

    private static void sort(List<Failure> list) {
        Collections.sort(list, (a, b) -> Long.compare(a.time, b.time));
    }

    private static long versionCode(Context c) {
        try {
            android.content.pm.PackageInfo info = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return android.os.Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        } catch (Throwable t) {
            return 0;
        }
    }

    // region The failure, trimmed

    static Failure failure(Feature feature, Throwable t, long build, long time) {
        if (t == null) t = new IllegalStateException();
        Throwable root = t;
        for (int i = 0; i < 8 && root.getCause() != null && root.getCause() != root; i++) root = root.getCause();
        // Where it was thrown in our code: the innermost throwable that went through it.
        Throwable at = t;
        for (Throwable x = t; x != null; x = x.getCause() == x ? null : x.getCause()) {
            if (hasOurs(x)) at = x;
            if (x == root) break;
        }
        String message = firstLine(root.getMessage());
        return new Failure(feature.patch, feature.name, t.getClass().getSimpleName(),
                root != t ? root.getClass().getSimpleName() : null, message, frames(at.getStackTrace()),
                build, time, false);
    }

    private static boolean hasOurs(Throwable t) {
        for (StackTraceElement e : t.getStackTrace()) if (e.getClassName().startsWith(OURS)) return true;
        return false;
    }

    /** The first few frames, whoever's, then ours only, a "..." where others were left out. */
    static List<String> frames(StackTraceElement[] stack) {
        List<String> out = new ArrayList<>();
        boolean skipped = false;
        for (int i = 0; stack != null && i < stack.length && out.size() < MAX_FRAMES; i++) {
            StackTraceElement e = stack[i];
            if (i < FIRST_FRAMES || e.getClassName().startsWith(OURS)) {
                if (skipped) out.add("...");
                skipped = false;
                if (out.size() < MAX_FRAMES) out.add(e.toString());
            } else {
                skipped = true;
            }
        }
        return out;
    }

    private static String firstLine(String s) {
        if (s == null) return null;
        int nl = s.indexOf('\n');
        String line = (nl >= 0 ? s.substring(0, nl) : s).trim();
        if (line.isEmpty()) return null;
        return line.length() > MAX_MESSAGE ? line.substring(0, MAX_MESSAGE) : line;
    }

    // endregion

    // region Stored copy: a line per failure, fields split by tabs, frames by "|"

    static String encode(List<Failure> list) {
        StringBuilder out = new StringBuilder();
        for (Failure f : list) {
            if (out.length() > 0) out.append('\n');
            out.append(clean(f.patch)).append('\t').append(clean(f.feature)).append('\t').append(clean(f.type))
                    .append('\t').append(clean(f.cause)).append('\t').append(clean(f.message)).append('\t')
                    .append(clean(String.join("|", f.frames))).append('\t').append(f.build).append('\t')
                    .append(f.time);
        }
        return out.toString();
    }

    static List<Failure> decode(String s) {
        List<Failure> out = new ArrayList<>();
        if (s == null || s.isEmpty()) return out;
        for (String line : s.split("\n")) {
            String[] p = line.split("\t", -1);
            if (p.length != 8 || p[0].isEmpty() || p[1].isEmpty() || out.size() >= MAX_FEATURES) continue;
            List<String> frames = new ArrayList<>();
            if (!p[5].isEmpty()) for (String fr : p[5].split("\\|")) if (frames.size() < MAX_FRAMES) frames.add(fr);
            try {
                out.add(new Failure(p[0], p[1], p[2].isEmpty() ? "Exception" : p[2], p[3].isEmpty() ? null : p[3],
                        p[4].isEmpty() ? null : p[4], frames, Long.parseLong(p[6]), Long.parseLong(p[7]), true));
            } catch (NumberFormatException ignored) {
                // Not one of ours: left out.
            }
        }
        return Collections.unmodifiableList(out);
    }

    private static String clean(String s) {
        return s == null ? "" : s.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    // endregion

    /** For tests: forgets everything. */
    static void resetForTest() {
        NOW.clear();
        last = Collections.emptyList();
        app = null;
        build = 0;
    }
}
