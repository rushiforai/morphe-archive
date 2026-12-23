package app.tikkamasalla.stremio.oneahead;

import app.tikkamasalla.stremio.introskip.TestSources;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * TT-27 test-only "forget this show": deletes everything the box stores for one show (imdb id)
 * under the oneahead store dir, so a TV round re-runs cold. Only with the "No chapters, no
 * databases" test switch on; otherwise refuses and deletes nothing. Only files under the given
 * store dir are ever touched. The caller runs this while the :oneahead worker is idle
 * (am start -S force-stops the app first). Pure java.io, unit-tested, never throws.
 */
public final class Tt27Forget {
    /** Intent extra carrying the imdb id (adb: --es forgetShow tt0773262). */
    public static final String EXTRA = "forgetShow";
    /** Intent extra keeping ResultStore + AttemptLog (adb: --ez keepResults true). */
    public static final String EXTRA_KEEP = "keepResults";

    private Tt27Forget() {
    }

    /** Test mode is the "No chapters, no databases" switch (device-only). */
    public static boolean testModeOn(String testMode) {
        return TestSources.DEVICE_ONLY.equals(TestSources.normalize(testMode));
    }

    /** Outcome of one run (refused = nothing was deleted). */
    public static final class Result {
        public final String show;
        public final boolean refused;
        public final int files;
        public final long bytes;
        public final List<String> stores;

        Result(String show, boolean refused, int files, long bytes, List<String> stores) {
            this.show = show == null ? "-" : show; this.refused = refused; this.files = files;
            this.bytes = Math.max(0, bytes); this.stores = stores == null ? new ArrayList<String>() : stores;
        }
    }

    private static final class Count {
        int files;
        long bytes;
    }

    /** Forgets one show. storeDir is filesDir/oneahead; testMode is the raw stored TestSources value. */
    public static Result forget(File storeDir, String imdb, String testMode, boolean keepResults) {
        String show = imdb == null ? "" : imdb.trim();
        List<String> stores = new ArrayList<String>();
        if (storeDir == null || !testModeOn(testMode) || !show.matches("tt[0-9]+")) {
            return new Result(show.isEmpty() ? "-" : show, true, 0, 0L, stores);
        }
        Count c = new Count();
        String pfx = show + "_";
        if (!keepResults && wipe(new File(storeDir, "results"), pfx, new String[]{".oars"}, c)) stores.add("results");
        if (wipe(new File(storeDir, "text"), pfx, new String[]{".oatrs"}, c)) stores.add("text");
        if (wipe(new File(storeDir, "features"), pfx, new String[]{".oafc", ".liveinfo", ".liveinfo.tmp"}, c)) {
            stores.add("features");
        }
        if (wipe(new File(storeDir, "live-head"), pfx, new String[]{".oafc"}, c)) stores.add("live-head");
        // SP-353: the show's SP-312 anchors ("<show>_<hash>.anc"); a kept one re-published an old answer before any search
        if (wipe(new File(storeDir, "anchors"), pfx, new String[]{".anc"}, c)) stores.add("anchors");
        if (wipe(new File(storeDir, Sp41xHeard.DIR_NAME), pfx, new String[]{".s16", ".info", ".tmp"}, c)) {
            stores.add(Sp41xHeard.DIR_NAME);
        }
        if (wipe(new File(storeDir, "themes"), "stored-" + pfx, new String[]{".tfp", ".sidecar"}, c)
                | wipe(new File(storeDir, "themes"), "ending-held-" + pfx, new String[]{""}, c) // SP-276d: tt..:S:E -> tt.._S_E
                | wipe(new File(storeDir, "themes"), "tail-" + pfx, new String[]{".pcm"}, c) // SP-363: the season's note on its titles' end
                | wipe(new File(storeDir, "themes"), "badcopy-" + pfx, new String[]{""}, c) // SP-364
                | wipe(new File(storeDir, "themes"), "okcopy-" + pfx, new String[]{""}, c) // SP-366
                | wipe(new File(storeDir, "themes/live"), show + ".sp75.", new String[]{""}, c) // SP-336: fetched clips + index
                | dropJson(new File(storeDir, "themes/theme-ids.json"),
                        ",?\"" + show + ":[0-9]+:[0-9]+\"\\s*:\\s*\\[[^\\]]*\\]", c)
                | dropJson(new File(storeDir, "themes/anime-meta.json"),
                        ",?\"" + show + "\"\\s*:\\s*(true|false)", c)) stores.add("themes");
        if (wipeTree(new File(new File(new File(new File(storeDir, "themes"), "live"), "chroma"),
                ChromaCodeStore.sanitize(show)), c)) stores.add("chroma");
        if (wipe(new File(storeDir, "jobpayloads"), "rl14-" + pfx, new String[]{".json"}, c)) {
            stores.add("jobpayloads");
        }
        if (!keepResults && scrub(new File(storeDir, "attempts.txt"),
                " show=" + show + "( |$)|" + show + ":| " + pfx + "|-" + pfx, c)) stores.add("attempts");
        if (scrub(new File(storeDir, "detector-lang.txt"), "^" + show + "( |$)", c)
                | scrub(new File(storeDir, "played-lang.txt"), "^" + show + "( |$)", c)) stores.add("lang");
        // SP-138: the season's song-end memory, rows "v1 <song> <imdb>:<season>:<episode> ..." (tab-separated)
        if (scrub(new File(storeDir, ThemeEndMemory.FILE), "^v1\t[^\t]*\t" + show + ":", c)) stores.add("theme-ends");
        return new Result(show, false, c.files, c.bytes, stores);
    }

    /**
     * SP-336: drops the skip times one show's theme clips gave (stored theme segments of its episodes, its rows in the
     * season's song-end memory), so a replaced or removed clip's times are found again on the next play. Never throws.
     */
    static int dropThemeDerived(File storeDir, String show) {
        Count c = new Count();
        try {
            if (storeDir == null || show == null || !show.matches("tt[0-9]+")) return 0;
            c.files += new OneAheadStores.ResultStore(new File(storeDir, "results"))
                    .dropSources(show + "_", OneAheadResult.THEME, OneAheadSp75.LIVE_SOURCE);
            scrub(new File(storeDir, ThemeEndMemory.FILE), "^v1\t[^\t]*\t" + show + ":", c);
        } catch (Throwable ignored) { }
        return c.files;
    }

    /** Operator log line (the imdb id is the operator's own input, never a URL). */
    public static String logLine(Result r) {
        StringBuilder sb = new StringBuilder("tt27 forget show=").append(safe(r == null ? "-" : r.show));
        sb.append(" files=").append(r == null ? 0 : r.files).append(" bytes=").append(r == null ? 0 : r.bytes);
        sb.append(" stores=");
        if (r != null) for (int i = 0; i < r.stores.size(); i++) sb.append(i == 0 ? "" : ",").append(r.stores.get(i));
        return sb.toString();
    }

    /** Refusal line (test mode off, or a malformed id): nothing was deleted. */
    public static String refuseLine(String testMode, String raw) {
        String s = raw == null || raw.trim().isEmpty() ? "-" : raw.trim();
        return "tt27 refuse forget show=" + safe(s) + " why=" + (s.matches("tt[0-9]+") ? "test-mode-off" : "bad-show");
    }

    private static String safe(String s) {
        String t = (s == null ? "-" : s.trim()).replaceAll("\\s+", "_");
        return t.length() > 64 ? t.substring(0, 64) : t;
    }

    /** Deletes files starting with pfx and ending with one of suffixes. True when at least one fell. */
    static boolean wipe(File dir, final String pfx, final String[] suffixes, Count c) {
        try {
            if (dir == null || !dir.isDirectory()) return false;
            File[] fs = dir.listFiles((d, n) -> {
                if (!n.startsWith(pfx)) return false;
                for (String s : suffixes) if (n.endsWith(s)) return true;
                return false;
            });
            if (fs == null || fs.length == 0) return false;
            boolean any = false;
            for (File f : fs) {
                try {
                    long len = Math.max(0, f.length());
                    if (f.delete()) {
                        c.files++;
                        c.bytes += len;
                        any = true;
                    }
                } catch (RuntimeException bad) {
                    // A running worker owns its own files; next round retries.
                }
            }
            return any;
        } catch (Throwable bad) {
            return false;
        }
    }

    /** Deletes one show's whole chroma tree (themes/live/chroma/<show>/). True when one fell. */
    static boolean wipeTree(File dir, Count c) {
        try {
            if (dir == null || !dir.exists()) return false;
            if (dir.isDirectory()) {
                boolean any = false;
                File[] fs = dir.listFiles();
                if (fs != null) for (File f : fs) if (wipeTree(f, c)) any = true;
                try { if (dir.list() != null && dir.list().length == 0) dir.delete(); }
                catch (RuntimeException ignored) { }
                return any;
            }
            try {
                long len = Math.max(0, dir.length());
                if (dir.delete()) { c.files++; c.bytes += len; return true; }
            } catch (RuntimeException bad) { }
            return false;
        } catch (Throwable bad) {
            return false;
        }
    }

    /** Drops every line matching dropRx (keeps the file valid, or leaves it alone). */
    static boolean scrub(File f, String dropRx, Count c) {
        try {
            String s = readCapped(f, 4_000_000L);
            if (s == null) return false;
            boolean endsNl = s.endsWith("\n");
            String[] lines = s.split("\n", -1);
            java.util.regex.Pattern rx = java.util.regex.Pattern.compile(dropRx);
            List<String> kept = new ArrayList<String>();
            for (String l : lines) if (!rx.matcher(l).find()) kept.add(l);
            if (kept.size() == lines.length) return false;
            if (endsNl && !kept.isEmpty() && kept.get(kept.size() - 1).isEmpty()) kept.remove(kept.size() - 1);
            StringBuilder b = new StringBuilder(s.length());
            for (int i = 0; i < kept.size(); i++) {
                if (i > 0) b.append('\n');
                b.append(kept.get(i));
            }
            if (endsNl) b.append('\n');
            if (!writeAtomically(f, b.toString().getBytes(StandardCharsets.UTF_8))) return false;
            c.bytes += Math.max(0, s.length() - b.length());
            return true;
        } catch (Throwable bad) {
            return false;
        }
    }

    /** Removes JSON entries matching entryRx; keeps the file valid or leaves it alone. */
    static boolean dropJson(File f, String entryRx, Count c) {
        String s = readCapped(f, 262144L);
        if (s == null) return false;
        String t = s.replaceAll(entryRx, "").replace("{,", "{").replace(",}", "}");
        if (t.equals(s)) return false;
        String u = t.trim();
        if (!u.startsWith("{") || !u.endsWith("}")) return false;
        if (!writeAtomically(f, t.getBytes(StandardCharsets.UTF_8))) return false;
        c.bytes += Math.max(0, s.length() - t.length());
        return true;
    }

    static String readCapped(File f, long cap) {
        try {
            if (f == null || !f.isFile() || f.length() > cap) return null;
            return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
        } catch (Throwable bad) { return null; }
    }

    static boolean writeAtomically(File f, byte[] body) {
        try {
            File parent = f.getParentFile();
            if (parent != null) parent.mkdirs();
            File tmp = new File(parent, f.getName() + ".tt27.tmp");
            Files.write(tmp.toPath(), body);
            try {
                Files.move(tmp.toPath(), f.toPath(),
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(tmp.toPath(), f.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (Throwable bad) { return false; }
    }
}
