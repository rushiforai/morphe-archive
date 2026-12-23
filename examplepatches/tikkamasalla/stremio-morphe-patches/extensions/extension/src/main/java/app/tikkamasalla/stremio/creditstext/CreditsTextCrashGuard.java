package app.tikkamasalla.stremio.creditstext;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Remembers that the credits-text scan died the whole process (a native signal inside the model
 * runtime cannot be caught). The worker writes "scan in progress for item X" before the first model
 * call and clears it when the scan ends in any normal way. A marker that is still there after the
 * worker process died while the app lived is a crash: the app side calls {@link #onWorkerDied()},
 * which counts it and clears the marker. The counts belong to one app build: a different build
 * (an update or a reinstall) starts them again.
 *
 * <p>Limits: one retry per item (the second crash on the same item blocks it), and after
 * {@link #MAX_CRASHES} crashes in one build the scan stays off for new items until the next build
 * (an item that crashed once and has not used its retry still gets it).
 *
 * <p>A marker found when a worker starts and not counted by the app side belongs to a worker that
 * was killed together with the app (not a crash): it is cleared without a count.
 * One small text file in the store dir, written through a temp file and an atomic move, never a URL.
 */
public final class CreditsTextCrashGuard {
    /**
     * Crashes in one app build after which the scan is off for items that have not crashed yet until
     * the next build. Kept above {@link #MAX_ITEM_CRASHES}, so one item using up its retry never
     * switches the scan off for the others.
     */
    public static final int MAX_CRASHES = 4;
    /** Crashes on one item after which that item is skipped (the first one allows one retry). */
    public static final int MAX_ITEM_CRASHES = 2;
    /** Items remembered per build (oldest dropped). */
    static final int MAX_ITEMS = 64;
    public static final String FILE = "textscan-crash.txt";

    /** What {@link #onWorkerDied()} found. */
    public static final class Crash {
        public final String key, vid;
        public final int total, item;

        Crash(String key, String vid, int total, int item) {
            this.key = key;
            this.vid = vid;
            this.total = total;
            this.item = item;
        }
    }

    private final File file;
    private final String build;

    public CreditsTextCrashGuard(File storeDir, String build) {
        this.file = new File(storeDir, FILE);
        this.build = build == null ? "" : build.trim();
    }

    /** The app build as the package manager reports it, "" when unknown (never throws). */
    public static String buildId(android.content.Context ctx) {
        try {
            if (ctx == null) return "";
            android.content.pm.PackageInfo pi = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return pi.versionName + ":" + pi.lastUpdateTime;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static final class State {
        String build = "";
        int total;
        String runKey = "", runVid = "";
        final Map<String, Integer> items = new LinkedHashMap<String, Integer>();
    }

    private State read() {
        State s = new State();
        try {
            if (file.isFile()) {
                for (String l : new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).split("\n")) {
                    int eq = l.indexOf('=');
                    if (eq <= 0) continue;
                    String k = l.substring(0, eq), v = l.substring(eq + 1).trim();
                    if ("build".equals(k)) {
                        s.build = v;
                    } else if ("total".equals(k)) {
                        s.total = num(v);
                    } else if ("running".equals(k)) {
                        int sp = v.indexOf(' ');
                        s.runKey = sp < 0 ? v : v.substring(0, sp);
                        s.runVid = sp < 0 ? "" : v.substring(sp + 1).trim();
                    } else if ("item".equals(k)) {
                        int sp = v.lastIndexOf(' ');
                        if (sp > 0) s.items.put(v.substring(0, sp), num(v.substring(sp + 1)));
                    }
                }
            }
        } catch (IOException | RuntimeException bad) {
            return fresh();
        }
        // A different known build starts again; an unknown one on either side never resets.
        if (!build.isEmpty() && !s.build.isEmpty() && !build.equals(s.build)) return fresh();
        if (s.build.isEmpty()) s.build = build;
        return s;
    }

    private State fresh() {
        State s = new State();
        s.build = build;
        return s;
    }

    private static int num(String v) {
        try {
            return Math.max(0, Math.min(999, Integer.parseInt(v)));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private boolean write(State s) {
        try {
            File dir = file.getParentFile();
            if (dir != null) dir.mkdirs();
            StringBuilder b = new StringBuilder();
            b.append("build=").append(s.build).append('\n');
            b.append("total=").append(s.total).append('\n');
            if (!s.runKey.isEmpty()) b.append("running=").append(s.runKey).append(' ').append(s.runVid).append('\n');
            for (Map.Entry<String, Integer> e : s.items.entrySet()) {
                b.append("item=").append(e.getKey()).append(' ').append(e.getValue()).append('\n');
            }
            File tmp = new File(dir, FILE + ".tmp");
            Files.write(tmp.toPath(), b.toString().getBytes(StandardCharsets.UTF_8));
            CreditsTextStore.Store.move(tmp, file);
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    /** Crashes counted in this build. */
    public synchronized int crashes() {
        return read().total;
    }

    /** True once the build has used up its crashes: the scan stays off. */
    public synchronized boolean disabled() {
        return read().total >= MAX_CRASHES;
    }

    /** Crashes counted on this item in this build. */
    public synchronized int itemCrashes(String key) {
        Integer n = read().items.get(key);
        return n == null ? 0 : n;
    }

    /** True when the item already crashed the scan and used its one retry. */
    public synchronized boolean itemBlocked(String key) {
        return itemCrashes(key) >= MAX_ITEM_CRASHES;
    }

    /** True while a marker is set (a scan is, or was, in progress). */
    public synchronized boolean inProgress() {
        return !read().runKey.isEmpty();
    }

    /**
     * Worker side, start of a text scan: sets the marker before the first model call. False when it
     * cannot be written (a crash would then go unnoticed): the caller must not scan.
     */
    public synchronized boolean begin(String key, String vid) {
        State s = read();
        s.runKey = key == null || key.isEmpty() ? "-" : key;
        s.runVid = vid == null ? "" : vid.replace('\n', ' ').replace('\r', ' ');
        return write(s);
    }

    /** Worker side, normal end of the scan (found, empty, cancelled, failed softly): clears the marker. */
    public synchronized void end() {
        State s = read();
        if (s.runKey.isEmpty()) return;
        s.runKey = "";
        s.runVid = "";
        write(s);
    }

    /**
     * Worker side, start of a job: a marker that is still set belongs to a worker killed together with
     * the app. Cleared without a count; returns its video id, or null when there was none.
     */
    public synchronized String clearOrphan() {
        State s = read();
        if (s.runKey.isEmpty()) return null;
        String vid = s.runVid;
        s.runKey = "";
        s.runVid = "";
        write(s);
        return vid;
    }

    /**
     * App side, the worker died while the app lived: a marker still set means the process died inside
     * the text scan. Counts it (build total and item), clears the marker, returns what happened, or
     * null when no scan was in progress (the death was in the audio part).
     */
    public synchronized Crash onWorkerDied() {
        State s = read();
        if (s.runKey.isEmpty()) return null;
        String key = s.runKey, vid = s.runVid;
        s.total = Math.min(999, s.total + 1);
        Integer old = s.items.remove(key);
        int item = (old == null ? 0 : old) + 1;
        s.items.put(key, item);
        while (s.items.size() > MAX_ITEMS) {
            s.items.remove(s.items.keySet().iterator().next());
        }
        s.runKey = "";
        s.runVid = "";
        write(s);
        return new Crash(key, vid, s.total, item);
    }
}
