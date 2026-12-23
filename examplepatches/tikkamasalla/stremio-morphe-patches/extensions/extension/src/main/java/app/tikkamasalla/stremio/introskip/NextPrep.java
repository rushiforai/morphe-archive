package app.tikkamasalla.stremio.introskip;

import android.content.Context;
import android.util.Log;

import app.tikkamasalla.stremio.diag.PlaybackDiary;
import app.tikkamasalla.stremio.oneahead.OneAheadTrigger;
import app.tikkamasalla.stremio.tuning.FrameRateSwitch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Prepares the next episode while the current one plays: asks the stream addons that answered for
 * this show (one request each, Stremio addon protocol), ranks the answers with the auto-pick rules,
 * and keeps the winner as a ready player link. A Next (pill, end of file, binge) then starts that
 * link from the next episode's streams page at once instead of waiting for the list. Never touches
 * Stremio's UI or view-model state; every failure leaves today's behaviour.
 */
public final class NextPrep {
    private static final String TAG = "NextPrep";
    static final long EXPECT_MS = 30000L;
    private static final int MAX_BODY = 2 * 1024 * 1024;
    private static final int WARM_BYTES = 64 * 1024;
    static final String CINEMETA = "https://v3-cinemeta.strem.io/manifest.json";

    /** Stream addons (title, transport URL) that answered a show's streams page, plus its meta addon. */
    static final class Addons {
        final List<String[]> stream = new ArrayList<String[]>();
        String metaTransport = "";
    }

    /** A prepared next episode. */
    static final class Prepared {
        final String videoId, link, desc, reason;
        final long at;
        final String streamUrl, fileName, addonTransport;
        final boolean cached;
        final long sizeBytes;

        Prepared(String videoId, String link, String desc, String reason, long at) {
            this(videoId, link, desc, reason, at, "", "", "", false, 0L);
        }

        Prepared(String videoId, String link, String desc, String reason, long at,
                 String streamUrl, String fileName, String addonTransport, boolean cached, long sizeBytes) {
            this.videoId = videoId;
            this.link = link;
            this.desc = desc;
            this.reason = reason;
            this.at = at;
            this.streamUrl = streamUrl;
            this.fileName = fileName;
            this.addonTransport = addonTransport;
            this.cached = cached;
            this.sizeBytes = sizeBytes;
        }
    }

    /** The ranked list a preparation chose from, kept for the background chapter swap. */
    private static final class AltSet {
        final String videoId, type, metaId, metaTransport;
        final boolean external;
        final List<StreamRanker.Ranked> ranked;
        final Map<StreamRanker.Stream, String[]> origin;

        AltSet(String videoId, String type, String metaId, String metaTransport, boolean external,
               List<StreamRanker.Ranked> ranked, Map<StreamRanker.Stream, String[]> origin) {
            this.videoId = videoId;
            this.type = type;
            this.metaId = metaId;
            this.metaTransport = metaTransport;
            this.external = external;
            this.ranked = ranked;
            this.origin = origin;
        }
    }

    private static final Map<String, Addons> ADDONS = new ConcurrentHashMap<String, Addons>();
    /** Consecutive raw>0 usable=0 answers before a secondary addon is cooled down. */
    static final int UNUSABLE_ADDON_STREAK = 2;
    /** Cooldown duration for a consistently unusable secondary addon before re-probing (30 min). */
    static final long UNUSABLE_ADDON_COOLDOWN_MS = 30L * 60L * 1000L;
    /** Test-only clock override (-1 uses wall clock). */
    static volatile long sAddonClockOverrideMs = -1L;

    /** Per-addon-base unusable-answer streak and cooldown deadline. */
    private static final class AddonHealth {
        int zeroUsableStreak;
        long suppressUntilMs;
    }

    private static final Map<String, AddonHealth> ADDON_HEALTH =
            new ConcurrentHashMap<String, AddonHealth>();
    /** SP-239: minimum per-show baseline before a 0 or <25% response triggers one bounded retry. */
    static final int SP239_MIN_BASELINE = 10;
    /** SP-239: brief pause before retrying a transient empty/truncated addon answer. */
    static final long SP239_RETRY_PAUSE_MS = 1000L;
    /** SP-239: per-retry timeout ceiling so a dead addon cannot stall a reference query. */
    static final int SP239_RETRY_TIMEOUT_MS = 8000;
    private static final int SP239_MAX_BASELINES = 128;
    private static volatile long sSp239RetryPauseMs = -1L;
    private static final Map<String, Integer> SP239_SHOW_BASELINE =
            new LinkedHashMap<String, Integer>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > SP239_MAX_BASELINES;
                }
            };
    private static volatile Prepared prepared;
    private static volatile AltSet altSet;
    // Index into altSet.ranked of the candidate currently prepared (0 = the winner); fallback moves it up.
    private static volatile int fallbackIdx;
    private static volatile String inflight = "";
    private static volatile String expectedId = "";
    private static volatile long expectedAt;
    // Watchdog of a launched prepared link: video id, launch time, first frame seen.
    // One synchronized owner (NextPrep.class): takeLink, watchPoll, shouldAbandon, fallbackLink and
    // the prepare worker's triple-write below all meet here, so a fast error cannot double-fire and a
    // Back/manual pick cancels what is left. abandonedId is the just-abandoned id, consumed one-shot
    // by fallbackLink; watchedAttachAt is the player session that claimed this launch, abandonedAttachAt
    // the dead session a fallback already replaced (its late polls are ignored).
    private static volatile String launchedId = "";
    private static volatile long launchedAt;
    private static volatile boolean launchedReady;
    private static volatile String abandonedId = "";
    private static volatile long watchedAttachAt;
    private static volatile long abandonedAttachAt;
    // Viewer-paused time of the launched start (not counted against the limit) and the last watch poll.
    private static volatile long pausedMs, pollAt;

    private NextPrep() {
    }

    /**
     * Background preparation only (streams query, warm, sub/skip prefetch, one-ahead trigger,
     * fallback watchdog). "Always show stream list" does NOT shut this off: that switch only
     * stops the visible auto-start (NextPrepCore.useDecision still keeps the page, and every
     * pick path checks the switch itself), so the list is always shown while the next episode
     * is already warm behind it.
     */
    static boolean enabled(Context ctx) {
        return IntroSkipPrefs.isPrepareNextEnabled(ctx) && IntroSkipPrefs.isAutoPickEnabled(ctx);
    }

    // ---- addon memory -----------------------------------------------------------------------

    /** A show's streams page listed these addons (title, transport URL); the app already applied the manifests' rules. */
    static void rememberAddons(String metaId, List<String[]> stream, String metaTransport) {
        try {
            if (metaId == null || metaId.length() == 0) return;
            Addons a = new Addons();
            Addons old = ADDONS.get(metaId);
            Map<String, String> seen = new LinkedHashMap<String, String>();
            if (stream != null) {
                for (String[] s : stream) {
                    if (s == null || s.length < 2 || NextPrepCore.addonBase(s[1]).length() == 0) continue;
                    if (!seen.containsKey(s[1])) seen.put(s[1], s[0] == null ? "" : s[0]);
                    noteOwnFiles(s);
                }
            }
            // A fast pick can snapshot only the first addon to answer: keep slower ones
            // already known for this show (a removed addon just fails soft when asked).
            if (old != null) {
                for (String[] s : old.stream) {
                    if (!seen.containsKey(s[1])) seen.put(s[1], s[0]);
                }
            }
            if (seen.isEmpty() && old != null) return; // a still-loading page never forgets a known set
            for (Map.Entry<String, String> e : seen.entrySet()) a.stream.add(new String[]{e.getValue(), e.getKey()});
            a.metaTransport = metaTransport != null && metaTransport.length() > 0 ? metaTransport
                    : old != null ? old.metaTransport : "";
            ADDONS.put(metaId, a);
            // SP-150b: a real list of this app run replaces the set saved by the last run
            if (!a.stream.isEmpty() && !SAVED_KEY.equals(metaId)) ADDONS.remove(SAVED_KEY);
        } catch (Throwable ignored) {
            // Memory only.
        }
    }

    /** The meta addon a player used for this show (the player link needs it). */
    static void rememberMetaTransport(String metaId, String metaTransport) {
        try {
            if (metaId == null || metaId.length() == 0 || metaTransport == null || metaTransport.length() == 0) return;
            Addons a = ADDONS.get(metaId);
            if (a == null) {
                a = new Addons();
                ADDONS.put(metaId, a);
            }
            a.metaTransport = metaTransport;
        } catch (Throwable ignored) {
            // Memory only.
        }
    }

    /**
     * ALT-2: the add-on that lists the viewer's own debrid files, as last seen in any list. A show's list names only the
     * add-ons that had rows for it, and the first real list drops the saved set: opened under the listing his files are
     * not named for, that add-on was unknown for the rest of the app run, also for the next episode's twin lookup.
     */
    private static volatile String[] ownFiles;

    private static void noteOwnFiles(String[] s) {
        if (s != null && s.length > 1 && TwinLookup.ownFiles(s[0], s[1])) ownFiles = new String[]{s[0] == null ? "" : s[0], s[1]};
    }

    static String[] ownFilesAddon() {
        return ownFiles;
    }

    /** ALT-2: "O<tab>title<tab>address" after the saved lines when none of them is that add-on; older builds skip the line. */
    private static String withOwnFiles(String text) {
        String[] o = ownFiles;
        if (o == null || text.length() == 0 || text.contains("\t" + o[1].trim() + "\n") || (o[0] + o[1]).matches("(?s).*[\t\r\n].*")) return text;
        return text + "O\t" + o[0] + "\t" + o[1].trim() + "\n";
    }

    // ---- SP-150b: the stream addons survive an app start --------------------------------------

    /** SP-150b: the saved set lives under this key until a stream list of this app run has loaded. */
    static final String SAVED_KEY = "#saved";
    /** SP-150b: private file in the app's files folder. It holds addon addresses: never logged, never exported. */
    static final String SAVED_ADDONS_FILE = "oneahead-addons.txt";
    static final long SAVED_ADDONS_MAX_AGE_MS = 30L * 24L * 3600L * 1000L;
    static final int SAVED_ADDONS_MAX = 6;
    static final long SAVED_ADDONS_MAX_BYTES = 16384L;
    /** What was last written or read (so an unchanged set is not written again). */
    private static volatile String savedAddonsLast = "";

    /**
     * SP-150b: the file text for these addons: one "S<tab>title<tab>address" line per stream addon (ordered by
     * address, each address once, at most SAVED_ADDONS_MAX), then "M<tab>address" for a meta addon. Empty when
     * there is no valid stream addon. Pure.
     */
    static String savedAddonsText(java.util.Collection<Addons> all) {
        java.util.TreeMap<String, String> lines = new java.util.TreeMap<String, String>();
        String meta = "";
        if (all != null) for (Addons a : all) {
            if (a == null) continue;
            String m = a.metaTransport == null ? "" : a.metaTransport;
            if ((meta.length() == 0 || m.compareTo(meta) < 0) && NextPrepCore.addonBase(m).length() > 0
                    && m.indexOf('\n') < 0 && m.indexOf('\t') < 0 && m.indexOf('\r') < 0) meta = m;
            if (a.stream == null) continue;
            for (String[] s : a.stream) {
                if (s == null || s.length < 2 || s[1] == null) continue;
                String base = NextPrepCore.addonBase(s[1]);
                if (base.length() == 0 || s[1].indexOf('\n') >= 0 || s[1].indexOf('\t') >= 0 || s[1].indexOf('\r') >= 0) continue;
                if (lines.containsKey(base)) continue;
                String title = s[0] == null ? "" : s[0].replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
                lines.put(base, "S\t" + title + "\t" + s[1].trim() + "\n");
            }
        }
        if (lines.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int n = 0;
        for (String l : lines.values()) {
            if (n++ >= SAVED_ADDONS_MAX) break;
            sb.append(l);
        }
        if (meta.length() > 0) sb.append("M\t").append(meta.trim()).append('\n');
        return sb.toString();
    }

    /** SP-150b: one Addons from that text; a line without a valid address is dropped. Null when no stream addon is left. Pure. */
    static Addons parseSavedAddons(String text) {
        if (text == null || text.length() == 0) return null;
        Addons a = new Addons();
        java.util.Set<String> seen = new java.util.HashSet<String>();
        for (String line : text.split("\n")) {
            String[] p = line.split("\t", -1);
            if (p.length == 3 && "S".equals(p[0])) {
                String base = NextPrepCore.addonBase(p[2]);
                if (base.length() > 0 && a.stream.size() < SAVED_ADDONS_MAX && seen.add(base))
                    a.stream.add(new String[]{p[1], p[2].trim()});
            } else if (p.length == 2 && "M".equals(p[0])) {
                if (NextPrepCore.addonBase(p[1]).length() > 0) a.metaTransport = p[1].trim();
            }
        }
        return a.stream.isEmpty() ? null : a;
    }

    /**
     * SP-150b: writes the stream addons known in this app run when they differ from what was last written or
     * read. Call it off the UI thread. True when the file was written. Never throws, never logs.
     */
    public static boolean saveAddons(java.io.File dir) {
        try {
            if (dir == null) return false;
            List<Addons> real = new ArrayList<Addons>();
            for (Map.Entry<String, Addons> e : ADDONS.entrySet()) if (!SAVED_KEY.equals(e.getKey())) real.add(e.getValue());
            String text = withOwnFiles(savedAddonsText(real));
            if (text.length() == 0 || text.equals(savedAddonsLast)) return false;
            java.io.File f = new java.io.File(dir, SAVED_ADDONS_FILE);
            java.io.File tmp = new java.io.File(dir, SAVED_ADDONS_FILE + ".tmp");
            java.io.FileOutputStream out = new java.io.FileOutputStream(tmp);
            try { out.write(text.getBytes("UTF-8")); } finally { out.close(); }
            if (!tmp.renameTo(f)) {
                f.delete();
                if (!tmp.renameTo(f)) { tmp.delete(); return false; }
            }
            savedAddonsLast = text;
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * SP-150b: right after an app start no stream addon is known until a stream list has loaded. Then, and only
     * then, the saved set is taken, under SAVED_KEY (knownStreamTransports already falls back on the addons of
     * other shows); the first real list of this run removes it. True when it was taken. Never throws, never logs.
     */
    public static boolean restoreAddons(java.io.File dir) {
        try {
            if (dir == null || !ADDONS.isEmpty()) return false;
            java.io.File f = new java.io.File(dir, SAVED_ADDONS_FILE);
            if (!f.isFile() || f.length() <= 0L || f.length() > SAVED_ADDONS_MAX_BYTES) return false;
            long age = System.currentTimeMillis() - f.lastModified();
            if (age > SAVED_ADDONS_MAX_AGE_MS) return false;
            byte[] buf = new byte[(int) f.length()];
            int n = 0;
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            try {
                int r;
                while (n < buf.length && (r = in.read(buf, n, buf.length - n)) > 0) n += r;
            } finally {
                in.close();
            }
            String saved = new String(buf, 0, n, "UTF-8");
            Addons a = parseSavedAddons(saved);
            if (a == null) return false;
            if (ADDONS.putIfAbsent(SAVED_KEY, a) != null) return false;
            if (ADDONS.size() > 1) { ADDONS.remove(SAVED_KEY); return false; } // a real list arrived meanwhile
            for (String[] s : a.stream) noteOwnFiles(s);
            for (String line : saved.split("\n")) { // ALT-2
                String[] p = line.split("\t", -1);
                if (p.length == 3 && "O".equals(p[0]) && NextPrepCore.addonBase(p[2]).length() > 0) noteOwnFiles(new String[]{p[1], p[2]});
            }
            savedAddonsLast = withOwnFiles(savedAddonsText(java.util.Collections.singletonList(a)));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- prepare ------------------------------------------------------------------------------

    /**
     * Starts the background preparation of nextVideoId once. streamTransport: the addon that served the current
     * episode (asked too when the show's page was never seen); metaTransport: the meta addon of the current player.
     */
    static void prepare(final Context ctx, final String type, final String nextVideoId, final String metaName,
                        final String streamTransport, final String metaTransport) {
        prepare(ctx, type, nextVideoId, metaName, streamTransport, metaTransport, false);
    }

    static void prepare(final Context ctx, final String type, final String nextVideoId, final String metaName,
                        final String streamTransport, final String metaTransport, final boolean external) {
        try {
            if (ctx == null || nextVideoId == null || nextVideoId.length() == 0 || !enabled(ctx)) return;
            Prepared p = prepared;
            if (p != null && p.videoId.equals(nextVideoId)
                    && System.currentTimeMillis() - p.at <= NextPrepCore.MAX_AGE_MS) return;
            if (nextVideoId.equals(inflight)) return;
            inflight = nextVideoId;
            final String metaId = NextPrepCore.metaIdOf(nextVideoId);
            rememberMetaTransport(metaId, metaTransport);
            Addons known = ADDONS.get(metaId);
            final List<String[]> addons = new ArrayList<String[]>();
            String m = known != null && known.metaTransport.length() > 0 ? known.metaTransport : safe(metaTransport);
            // IMDb ids are described by Cinemeta in every stock profile.
            if (m.length() == 0 && metaId.startsWith("tt")) m = CINEMETA;
            final String meta = m;
            addons.addAll(prepareAddons(known, streamTransport, ADDONS.values()));
            if (addons.isEmpty() || meta.length() == 0) {
                inflight = "";
                OneAheadTrigger.onPrepareEnded(nextVideoId); // SP-324: no preparation, no file
                Log.i(TAG, "skip " + nextVideoId + ": " + (addons.isEmpty() ? "no stream addon known" : "no meta addon known"));
                PlaybackDiary.ev(ctx, "next.prep", "vid", nextVideoId, "ok", false, "why", addons.isEmpty() ? "no addons" : "no meta addon");
                return;
            }
            final String t = type == null || type.length() == 0 ? "series" : type;
            final String primaryTransport = streamTransport;
            Thread worker = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        run0(ctx, t, nextVideoId, metaId, metaName, addons, meta, external, primaryTransport);
                    } catch (Throwable error) {
                        Log.w(TAG, "prepare failed", error);
                    } finally {
                        inflight = "";
                        // SP-324: without a prepared file the episode, when played, runs its own searches.
                        OneAheadTrigger.onPrepareEnded(nextVideoId);
                    }
                }
            }, "NextPrep");
            worker.setPriority(Thread.MIN_PRIORITY);
            worker.start();
        } catch (Throwable ignored) {
            inflight = "";
        }
    }

    /**
     * SP-321: the stream addons a preparation asks. First the show's own remembered set and the playing
     * addon (unchanged). Then, while fewer than {@link #MAX_QUERY_ADDONS} distinct addons are listed, the
     * addons remembered for OTHER shows in this app run (and the saved set): the viewer's stream addons are
     * the same for every show, as {@link #knownStreamTransports} already assumes for the one-ahead worker.
     * A show's own set can be a single addon after an app start, when its first streams page was
     * auto-picked before a slower addon answered; the next episode, missing from that one addon, was then
     * never prepared and one-ahead never ran for it (TV 12-18, Tokyo Revengers S4E11). A suppressed addon
     * is not added. Never throws.
     */
    static List<String[]> prepareAddons(Addons known, String streamTransport, java.util.Collection<Addons> all) {
        List<String[]> out = new ArrayList<String[]>();
        try {
            if (known != null) out.addAll(known.stream);
            boolean have = false;
            java.util.Set<String> bases = new java.util.HashSet<String>();
            for (String[] a : out) {
                have |= a[1].equals(streamTransport);
                bases.add(NextPrepCore.addonBase(a[1]));
            }
            String playing = NextPrepCore.addonBase(streamTransport);
            if (!have && playing.length() > 0) {
                out.add(new String[]{"", streamTransport});
                bases.add(playing);
            }
            bases.remove("");
            if (all != null) for (Addons other : all) {
                if (other == null || other == known || other.stream == null) continue;
                for (String[] a : other.stream) {
                    if (bases.size() >= MAX_QUERY_ADDONS) return out;
                    if (a == null || a.length < 2 || a[1] == null) continue;
                    String base = NextPrepCore.addonBase(a[1]);
                    if (base.length() == 0 || bases.contains(base) || isAddonSuppressed(a[1])) continue;
                    bases.add(base);
                    out.add(new String[]{a[0] == null ? "" : a[0], a[1]});
                }
            }
        } catch (Throwable ignored) {
            // The show's own set (as listed so far) is still asked.
        }
        return out;
    }

    /**
     * SP-67a2 FIX A: idempotent app-side join of the shared 2-slot gate file. Safe on every
     * entry path; a null dir or FS failure keeps process-local gating.
     */
    static void ensureSharedGate(java.io.File oneaheadDir) {
        try {
            if (oneaheadDir == null) return;
            app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared().configureStateFile(
                    new java.io.File(oneaheadDir, "debrid-gate.state"));
        } catch (Throwable ignored) {
            // Process-local gating still applies.
        }
    }

    /** The preparation itself (worker thread; called directly by the PC rig test). */
    static void run0(Context ctx, String type, String videoId, String metaId, String metaName,
                             List<String[]> addons, String metaTransport) {
        run0(ctx, type, videoId, metaId, metaName, addons, metaTransport, false);
    }

    static void run0(Context ctx, String type, String videoId, String metaId, String metaName,
                             List<String[]> addons, String metaTransport, boolean external) {
        run0(ctx, type, videoId, metaId, metaName, addons, metaTransport, external, "");
    }

    static void run0(Context ctx, String type, String videoId, String metaId, String metaName,
                             List<String[]> addons, String metaTransport, boolean external, String primaryTransport) {
        List<String[]> rest = new ArrayList<String[]>();
        List<String[]> first = sp345Split(addons, primaryTransport, rest);
        Log.i(TAG, sp345Line(first, rest.size(), false, videoId));
        run0(ctx, type, videoId, metaId, metaName, first, metaTransport, external, primaryTransport, rest);
    }

    /** SP-345: one preparation pass over {@code addons}; {@code fallback} (the other add-ons) is asked only when it finds nothing usable. */
    static void run0(Context ctx, String type, String videoId, String metaId, String metaName, List<String[]> addons,
                     String metaTransport, boolean external, String primaryTransport, List<String[]> fallback) {
        if (ctx != null && ctx.getApplicationContext() != null) {
            ensureSharedGate(new java.io.File(ctx.getApplicationContext().getFilesDir(), "oneahead"));
        }
        long started = System.currentTimeMillis();
        TwinLookup.start(videoId, primaryTransport); // ALT-1: runs while the add-ons below are asked one by one
        List<StreamRanker.Stream> candidates = new ArrayList<StreamRanker.Stream>();
        Map<StreamRanker.Stream, String[]> origin = new java.util.IdentityHashMap<StreamRanker.Stream, String[]>();
        int asked = 0, answered = 0, rows = 0, kept = 0;
        StringBuilder perAddon = new StringBuilder();
        String reqPrimary = NextPrepCore.addonBase(primaryTransport);
        String firstValid = "";
        boolean hasReqPrimary = false;
        for (String[] addon : addons) {
            if (NextPrepCore.streamRequestUrl(addon[1], type, videoId).length() == 0) continue;
            String base = NextPrepCore.addonBase(addon[1]);
            if (firstValid.length() == 0) firstValid = base;
            if (reqPrimary.length() > 0 && base.equals(reqPrimary)) hasReqPrimary = true;
        }
        String protectedBase = hasReqPrimary ? reqPrimary : firstValid;
        int eligibleCount = 0;
        for (String[] addon : addons) {
            if (NextPrepCore.streamRequestUrl(addon[1], type, videoId).length() > 0 && !isAddonSuppressed(addon[1])) {
                eligibleCount++;
            }
        }
        for (String[] addon : addons) {
            String url = NextPrepCore.streamRequestUrl(addon[1], type, videoId);
            if (url.length() == 0) continue;
            boolean isPrimary = protectedBase.length() > 0
                    && NextPrepCore.addonBase(addon[1]).equals(protectedBase);
            if (!isPrimary && eligibleCount > 0 && isAddonSuppressed(addon[1])) {
                if (perAddon.length() > 0) perAddon.append(";");
                perAddon.append(shortAddon(addon[1])).append("=skipped");
                continue;
            }
            asked++; // one request per addon per preparation, no retry
            String body = get(url, 10000);
            int got = 0, use = 0, raw = 0, directUsable = 0;
            if (body != null) {
                answered++;
                raw = rawStreamCount(body);
                for (NextPrepCore.Cand c : NextPrepCore.parseStreams(body)) {
                    if (c.name.contains("⚠") || c.name.contains("⛔")
                            || c.title.contains("⚠") || c.title.contains("⛔")) continue;
                    if (c.url != null && c.url.length() > 0) directUsable++;
                    if (metaName != null && metaName.length() > 0
                            && !StreamAutoPick.rowAccepted(c.name, c.title, c.fileName, metaName)) continue;
                    got++;
                    StreamRanker.Stream s = new StreamRanker.Stream(c.name, c.title, c.url, addon[0], c.fileName);
                    candidates.add(s);
                    origin.put(s, new String[]{c.json, addon[1]});
                    use++;
                }
                if (!isPrimary || directUsable > 0) {
                    recordAddonOutcome(addon[1], raw, directUsable);
                }
                if (directUsable > 0) {
                    recordShowBaseline(videoId, addon[1], directUsable);
                }
            }
            rows += got; kept += use;
            if (perAddon.length() > 0) perAddon.append(";");
            perAddon.append(shortAddon(addon[1])).append(body == null ? "=no-answer" : "=" + got + "/" + use);
        }
        int[] req = StreamRanker.requestOf(videoId);
        List<StreamRanker.Ranked> ranked = candidates.isEmpty() ? new ArrayList<StreamRanker.Ranked>()
                : StreamAutoPick.gateTitles(
                        StreamRanker.rank(candidates, false, req[0], req[1], 0),
                        metaName, StreamAutoPick.wantedYearFor(metaName), false, req[0], req[1], 0);
        ranked = TwinLookup.merge(videoId, primaryTransport, candidates, ranked, metaName, TwinLookup.PREP_WAIT_MS, 3,
                rowsWithTwin -> StreamAutoPick.gateTitles(StreamRanker.rank(rowsWithTwin, false, req[0], req[1], 0),
                        metaName, StreamAutoPick.wantedYearFor(metaName), false, req[0], req[1], 0));
        for (StreamRanker.Ranked r : ranked) {
            String[] twin = TwinLookup.source(r.stream);
            if (twin != null) origin.put(r.stream, twin);
        }
        long ms = System.currentTimeMillis() - started;
        boolean onlyCached = IntroSkipPrefs.isOnlyCachedList(ctx);
        int[] states = NextPrepCore.countCacheStates(candidates);
        Log.i(TAG, NextPrepCore.nextPrepLine(states[0], states[1], states[2], states[3], onlyCached));
        if (!fallback.isEmpty() && (ranked.isEmpty() || NextPrepCore.firstUsableIndex(ranked, IntroSkipPrefs.isOnlyCachedList(ctx)) < 0)) {
            List<String[]> all = new ArrayList<String[]>(addons);
            all.addAll(fallback);
            Log.i(TAG, sp345Line(all, 0, true, videoId));
            run0(ctx, type, videoId, metaId, metaName, fallback, metaTransport, external, primaryTransport, new ArrayList<String[]>());
            return;
        }
        if (ranked.isEmpty()) {
            Log.i(TAG, "nothing for " + videoId + " (" + answered + "/" + asked + " addons answered"
                    + " rows=" + rows + " kept=" + kept + " [" + perAddon + "])");
            PlaybackDiary.ev(ctx, "next.prep", "vid", videoId, "ok", false, "why", "no stream", "asked", asked, "answered", answered, "ms", ms);
            return;
        }
        int bestIdx = NextPrepCore.firstUsableIndex(ranked, onlyCached);
        if (bestIdx < 0) {
            // Every row carries a known not-cached badge (or, with the setting off, no known
            // cached badge): background work touches none of them.
            Log.i(TAG, "next-prep skip reason=no-cached");
            PlaybackDiary.ev(ctx, "next.prep", "vid", videoId, "ok", false, "why", "no-cached", "asked", asked,
                    "answered", answered, "ms", ms);
            return;
        }
        bestIdx = runtimeGate(videoId, metaId, ranked, bestIdx, onlyCached);
        if (bestIdx < 0) {
            PlaybackDiary.ev(ctx, "next.prep", "vid", videoId, "ok", false, "why", "runtime", "asked", asked, "answered", answered, "ms", ms);
            return;
        }
        StreamRanker.Ranked best = ranked.get(bestIdx);
        String[] src = origin.get(best.stream);
        if (src == null) return;
        if (best.stream.url == null || best.stream.url.length() == 0) {
            // P2P needs the streaming server and often starts slower than the 25 s watchdog: today's path.
            Log.i(TAG, "winner for " + videoId + " is a torrent: not prepared");
            PlaybackDiary.ev(ctx, "next.prep", "vid", videoId, "ok", false, "why", "torrent", "ms", ms);
            return;
        }
        String link = "";
        String how = "unchecked";
        for (int i = 0; i < 2 && link.length() == 0; i++) {
            String data = NextPrepCore.encodeStreamData(src[0], i == 1);
            Boolean ok = coreDecodes(data);
            if (ok == null || ok) {
                link = NextPrepCore.playerLink(data, src[1], metaTransport, type, metaId, videoId);
                how = ok == null ? "unchecked" : i == 0 ? "core ok" : "core ok (url-safe)";
            }
            if (ok == null) break;
        }
        if (link.length() == 0) {
            Log.i(TAG, "core rejected the prepared stream for " + videoId);
            PlaybackDiary.ev(ctx, "next.prep", "vid", videoId, "ok", false, "why", "core decode", "ms", ms);
            return;
        }
        // Governor: a quiet window (buffering, seek) holds the warm-up (inside warm) and the subtitle fetch at
        // their own safe points, between the steps; they never run inside a window and are never killed.
        boolean warmed = best.meta.cached && warm(best.stream.url);
        boolean subsOk = quietWait(app.tikkamasalla.stremio.oneahead.PlaybackGovernor.Kind.SUB_PREFETCH);
        synchronized (NextPrep.class) {
            prepared = new Prepared(videoId, link, best.stream.toString(), best.reason, System.currentTimeMillis(),
                    best.stream.url, best.stream.fileName, src[1], best.meta.cached, best.meta.sizeBytes);
            if (subsOk) {
                SubPrefetch.prefetch(ctx, type, videoId, best.stream.url, src.length > 2 ? src[2] : best.stream.fileName, // the player's name for it
                        best.meta.sizeBytes, src[1]);
            }
            altSet = new AltSet(videoId, type, metaId, metaTransport, external,
                    new ArrayList<StreamRanker.Ranked>(ranked), origin);
            fallbackIdx = bestIdx;
        }
        try {
            if (IntroSkipPrefs.isLookaheadJobEnabled(ctx)) {
                OneAheadTrigger.onPrepared(ctx, videoId, type, metaId, best.stream.url, best.stream.fileName,
                        src[1], metaTransport, best.meta.cached, best.meta.sizeBytes, external);
            }
        } catch (Throwable ignored) {
            // One-ahead is optional.
        }
        Log.i(TAG, "ready " + videoId + " -> " + best.stream + " (" + best.reason + ", " + how + ", "
                + answered + "/" + asked + " addons, " + ms + " ms" + (warmed ? ", warmed" : "") + ")");
        PlaybackDiary.ev(ctx, "next.prep", "vid", videoId, "ok", true, "n", ranked.size(), "asked", asked,
                "answered", answered, "ms", ms, "cached", best.meta.cached, "warm", warmed, "check", how, "why", best.reason);
    }

    /**
     * Background chapter swap, called only by the one-ahead trigger worker: when the prepared
     * winner's own chapters do not cover the missing types, a same-class candidate whose chapters
     * do replaces it. Returns {url, fileName, sizeBytes} of the new winner, or null (no change).
     * Setting off means no chapter read at all; a used or replaced entry is never touched.
     */
    public static String[] chapterSwap(Context ctx, String videoId, boolean needIntro, boolean needCredits,
                                       double runtimeSec) {
        try {
            if (ctx == null || videoId == null || (!needIntro && !needCredits)) return null;
            if (!IntroSkipPrefs.isOneAheadEnabled(ctx) && !IntroSkipPrefs.isBorrowEnabled(ctx)) return null; // setting off: no read
            Prepared cur = prepared;
            AltSet a = altSet;
            // Only a cached winner is ever read: an uncached link must not be touched at all.
            if (cur == null || !cur.cached || a == null || !videoId.equals(cur.videoId) || !videoId.equals(a.videoId)) return null;
            if (a.ranked.isEmpty() || !cur.streamUrl.equals(
                    a.ranked.get(Math.min(fallbackIdx, a.ranked.size() - 1)).stream.url)) return null;
            boolean used = videoId.equals(launchedId) || videoId.equals(expectedId);
            if (!StreamRanker.chapterSwapAllowed(true, prepared == cur, used)) return null;
            if (IntroSkipBridge.chaptersCover(cur.streamUrl, runtimeSec, needIntro, needCredits)) return null;
            int[] req = StreamRanker.requestOf(videoId);
            boolean onlyCached = IntroSkipPrefs.isOnlyCachedList(ctx);
            List<StreamRanker.Ranked> usable = NextPrepCore.usableRanked(a.ranked, onlyCached);
            for (StreamRanker.Ranked r : StreamRanker.chapterSwapCandidates(usable, req[0], req[1])) {
                if (!IntroSkipPrefs.isOneAheadEnabled(ctx) && !IntroSkipPrefs.isBorrowEnabled(ctx)) return null; // toggled off mid-check: stop reading
                if (!IntroSkipBridge.chaptersCover(r.stream.url, runtimeSec, needIntro, needCredits)) continue;
                String[] src = a.origin.get(r.stream);
                if (src == null) continue;
                String link = "";
                for (int i = 0; i < 2 && link.length() == 0; i++) {
                    String data = NextPrepCore.encodeStreamData(src[0], i == 1);
                    Boolean ok = coreDecodes(data);
                    if (ok == null || ok) link = NextPrepCore.playerLink(data, src[1], a.metaTransport, a.type, a.metaId, videoId);
                    if (ok == null) break;
                }
                if (link.length() == 0) continue;
                synchronized (NextPrep.class) {
                    boolean stillUsed = videoId.equals(launchedId) || videoId.equals(expectedId);
                    if (!StreamRanker.chapterSwapAllowed(IntroSkipPrefs.isOneAheadEnabled(ctx) || IntroSkipPrefs.isBorrowEnabled(ctx), prepared == cur, stillUsed)) return null;
                    prepared = new Prepared(videoId, link, r.stream.toString(), "chapters",
                            System.currentTimeMillis(), r.stream.url, r.stream.fileName, src[1], r.meta.cached, r.meta.sizeBytes);
                }
                Log.i(TAG, "swap " + videoId + " " + cur.sizeBytes + " -> " + r.meta.sizeBytes + " chapters");
                return new String[]{r.stream.url, r.stream.fileName, String.valueOf(r.meta.sizeBytes)};
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * The other cached streams of an episode, for borrowing chapters: rows {url, fileName, title}.
     * Only rows usable for background work leave here (never a known not-cached row; with the
     * only-cached-list setting off only known cached rows): uncached links must not be touched at all.
     */
    public static List<String[]> borrowDonors(String videoId, String targetUrl, boolean onlyCachedList) {
        List<String[]> out = new ArrayList<String[]>();
        try {
            AltSet a = altSet;
            if (a == null || videoId == null || !videoId.equals(a.videoId)) return out;
            for (StreamRanker.Ranked r : a.ranked) {
                if (!r.meta.cached || !StreamRanker.backgroundUsable(r.meta, onlyCachedList)
                        || r.stream.url == null || r.stream.url.length() == 0
                        || r.stream.url.equals(targetUrl)) continue;
                out.add(new String[]{r.stream.url, r.stream.fileName, r.stream.name + " " + r.stream.title});
            }
        } catch (Throwable ignored) {
            out.clear();
        }
        return out;
    }

    /** As above with the plain static default (production refreshes it per one-ahead job). */
    public static List<String[]> borrowDonors(String videoId, String targetUrl) {
        return borrowDonors(videoId, targetUrl, StreamRanker.sOnlyCachedDefault);
    }

    /**
     * Same-episode cached streams for the proxy-target path: rows {url, fileName, sizeBytes}.
     * Same AltSet as the prepared winner (no new addon request); only rows usable for background
     * work leave (never a known not-cached row; with the setting off only known cached rows).
     * Includes the target itself when usable: pick() skips the same file, and the skip log
     * counts it (rows=1 with only the target logs no-other-stream).
     */
    public static List<String[]> proxyCandidates(String videoId, String targetUrl, boolean onlyCachedList) {
        List<String[]> out = new ArrayList<String[]>();
        try {
            AltSet a = altSet;
            if (a == null || videoId == null || !videoId.equals(a.videoId)) return out;
            for (StreamRanker.Ranked r : a.ranked) {
                if (!r.meta.cached || !StreamRanker.backgroundUsable(r.meta, onlyCachedList)
                        || r.stream.url == null || r.stream.url.length() == 0) continue;
                out.add(new String[]{r.stream.url, app.tikkamasalla.stremio.oneahead.OneAheadSmallRef.sp201RowFileName(r.stream.fileName, r.stream.title), String.valueOf(r.meta.sizeBytes)});
            }
        } catch (Throwable ignored) {
            out.clear();
        }
        return out;
    }

    /** As above with the plain static default (production refreshes it per one-ahead job). */
    public static List<String[]> proxyCandidates(String videoId, String targetUrl) {
        return proxyCandidates(videoId, targetUrl, StreamRanker.sOnlyCachedDefault);
    }

    /** True while the prepared entry for videoId is still the one playing streamUrl. */
    public static boolean isPreparedStream(String videoId, String streamUrl) {
        Prepared p = prepared;
        return p != null && videoId != null && videoId.equals(p.videoId)
                && streamUrl != null && streamUrl.equals(p.streamUrl);
    }

    /** True/false when the app's core can decode the stream data of a player link; null when it cannot be asked. */
    private static Boolean coreDecodes(String data) {
        if (data == null || data.length() == 0) return Boolean.FALSE;
        try {
            Class<?> core = Class.forName("com.stremio.core.Core", false, NextPrep.class.getClassLoader());
            Object instance = core.getField("INSTANCE").get(null);
            java.lang.reflect.Method m = core.getDeclaredMethod("decodeStreamDataNative", String.class);
            m.setAccessible(true);
            return m.invoke(instance, data) != null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Why the last get() on this thread returned null (status or exception class); read right after a null. */
    private static final ThreadLocal<String> GET_FAILURE = new ThreadLocal<String>();

    /** Why the last get() on this thread gave null. */
    static String getFailure() {
        return GET_FAILURE.get();
    }

    static String get(String url, int readMs) {
        return get(url, readMs, null);
    }

    /** As above; {@code abort} (may be null) lets another thread close this request (SP-81). */
    private static String get(String url, int readMs, Abort abort) {
        java.net.HttpURLConnection conn = null;
        GET_FAILURE.set("none");
        try {
            conn = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            if (abort != null && !abort.attach(conn)) {
                GET_FAILURE.set("aborted");
                return null;
            }
            conn.setConnectTimeout(Math.min(5000, Math.max(1, readMs)));
            conn.setReadTimeout(readMs);
            conn.setRequestProperty("Accept", "application/json");
            int status = conn.getResponseCode();
            if (status != 200) { GET_FAILURE.set("http=" + status); return null; }
            java.io.InputStream in = conn.getInputStream();
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > MAX_BODY) { GET_FAILURE.set("too-large"); return null; }
            }
            in.close();
            return out.toString("UTF-8");
        } catch (Throwable failed) {
            GET_FAILURE.set(failed.getClass().getSimpleName());
            return null;
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                    // Closed.
                }
            }
        }
    }

    /** Longest a prepare step waits for a quiet window to end before it goes on without that step. */
    static final long QUIET_WAIT_MAX_MS = 8_000L;

    /** Worker thread only: waits out a governor window; false when it lasted past the cap (the step is skipped). */
    private static boolean quietWait(app.tikkamasalla.stremio.oneahead.PlaybackGovernor.Kind kind) {
        try {
            return app.tikkamasalla.stremio.oneahead.PlaybackGovernor.shared().awaitMayRun(kind, QUIET_WAIT_MAX_MS);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** One small range request (first 64 KB) so the debrid service resolves the link before Next. */
    private static boolean warm(String url) {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return false;
        if (!quietWait(app.tikkamasalla.stremio.oneahead.PlaybackGovernor.Kind.NEXT_PREP)) return false;
        return warm(url, app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared(),
                app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared());
    }

    /** SP-41p: gated and cached 64 KB warm-up (testable with injected gate/cache). */
    public static boolean warm(String url, app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate gate,
                               app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache cache) {
        return fetchGatedRange(url, WARM_BYTES, "bytes=0-" + (WARM_BYTES - 1), gate, cache) != null;
    }

    /**
     * SP-41p: one bounded range read routed through DebridLinkGate and ResolvedUrlCache.
     * Reuses cached resolved CDN links without consuming a resolve slot, allows at most one
     * re-resolve on 401/403/404/410/451, and arms immediate gate backoff on 429/503/509.
     */
    /**
     * SP-54a fix: package-visible so the PK-15 header probe reuses the same gated,
     * cached range read (no permit spent on cache hits, one re-resolve on
     * 401/403/404/410/451, parsed Retry-After on 429/503/509).
     */
    static byte[] fetchGatedRange(String url, int maxBytes, String rangeHeader,
                                          app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate gate,
                                          app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache cache) {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return null;
        if (app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.isLoopbackUrl(url)) {
            if (gate == app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared()) gate = null;
            if (cache == app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared()) cache = null;
        }
        boolean fromCache = false;
        boolean reResolved = false;
        String target = url;
        if (cache != null) {
            app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.Entry hit = cache.get(url);
            if (hit != null && hit.resolvedUrl != null && !hit.resolvedUrl.isEmpty()) {
                target = hit.resolvedUrl;
                fromCache = true;
                if (gate != null) gate.recordCacheHit();
            }
        }
        app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.Permit permit = null;
        boolean readPermit = false;
        long permitAcquiredNs = 0L;
        java.net.HttpURLConnection conn = null;
        try {
            for (int hop = 0; hop < 6; hop++) {
                if (permit == null && gate != null) {
                    // SP-67a2 FIX A: warm/probe shares the same 2 slots, cached or not. Uncached
                    // resolves charge budget + spacing; cached reads take a bare slot (backoff applies).
                    boolean uncached = !fromCache;
                    permit = uncached ? gate.acquireSp67a2("resolve",
                            app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard.NONE)
                            : gate.acquireRead(
                                    app.tikkamasalla.stremio.oneahead.demux.PlaybackGuard.NONE);
                    readPermit = !uncached;
                    if (permit == null) return null;
                    // SP-67a2 FIX C: renewal clock starts at acquisition.
                    permitAcquiredNs = System.nanoTime();
                }
                // SP-67a2 FIX C: heartbeat between redirect hops / slow resolves.
                if (permit != null && gate != null && permitAcquiredNs != 0L
                        && System.nanoTime() - permitAcquiredNs
                                >= app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.RENEW_INTERVAL_MS
                                    * 1_000_000L) {
                    gate.renewPermit(permit);
                    permitAcquiredNs = System.nanoTime();
                }
                conn = (java.net.HttpURLConnection) new java.net.URL(target).openConnection();
                conn.setInstanceFollowRedirects(false);
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(8000);
                conn.setRequestProperty("Range", rangeHeader);
                int code = conn.getResponseCode();
                if (code >= 300 && code < 400) {
                    String loc = conn.getHeaderField("Location");
                    conn.disconnect();
                    conn = null;
                    if (loc == null) return null;
                    target = new java.net.URL(new java.net.URL(target), loc).toString();
                    continue;
                }
                // SP-67a2: the permit stays held across the body read below (resolves and
                // range reads share the 2 slots); released in the finally.
                if (code == 429 || code == 503 || code == 509) {
                    long raMs = 0L;
                    try {
                        String ra = conn.getHeaderField("Retry-After");
                        if (ra != null && !ra.trim().isEmpty()) {
                            try { raMs = Long.parseLong(ra.trim()) * 1000L; }
                            catch (NumberFormatException dateHdr) { raMs = 60_000L; }
                        }
                    } catch (Throwable ignored) { }
                    if (gate != null) gate.onRateLimit(code, raMs);
                    return null;
                }
                if (fromCache && (code == 401 || code == 403 || code == 404 || code == 410 || code == 451)) {
                    conn.disconnect();
                    conn = null;
                    if (cache != null) cache.invalidate(url);
                    if (reResolved) return null;
                    reResolved = true;
                    fromCache = false;
                    if (readPermit && permit != null && gate != null) {
                        // The cached URL died: swap the bare slot for a budget-charged resolve slot.
                        gate.releaseResolve(permit);
                        permit = null;
                        readPermit = false;
                        permitAcquiredNs = 0L;
                    }
                    target = url;
                    hop = -1;
                    continue;
                }
                if (code != 200 && code != 206) return null;
                if (!fromCache) {
                    if (cache != null) cache.put(url, target, -1L, conn.getHeaderField("ETag"));
                    if (gate != null) gate.onResolveSuccess();
                }
                java.io.InputStream in = conn.getInputStream();
                byte[] buf = new byte[8192];
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(Math.min(maxBytes, 16384));
                int total = 0, n;
                // SP-67a2 FIX C: start the renewal clock at acquisition, not body entry.
                long lastRenewNs = permitAcquiredNs != 0L ? permitAcquiredNs : System.nanoTime();
                while (total < maxBytes) {
                    // SP-67a2 FIX A: heartbeat the lease across the body (its socket reads can
                    // stall past the TTL on a slow CDN).
                    if (gate != null && permit != null && System.nanoTime() - lastRenewNs
                            >= app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.RENEW_INTERVAL_MS
                                * 1_000_000L) {
                        gate.renewPermit(permit);
                        lastRenewNs = System.nanoTime();
                    }
                    n = in.read(buf, 0, Math.min(buf.length, maxBytes - total));
                    if (n <= 0) break;
                    out.write(buf, 0, n);
                    total += n;
                }
                in.close();
                return out.toByteArray();
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (permit != null && gate != null) gate.releaseResolve(permit);
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) { }
            }
        }
    }

    interface RuntimeDeps { double probeSec(String u); double expectedSec(String m, int s, int e); }
    private static final RuntimeDeps REAL_DEPS = new RuntimeDeps() { public double probeSec(String u) { return probeDurationSec(u); } public double expectedSec(String m, int s, int e) { return fetchGroupSec(m, s, e); } };
    static volatile RuntimeDeps sDeps = REAL_DEPS;
    static final int RUNTIME_PROBES = 3, PROBE_HEAD_BYTES = 128 * 1024;
    // Drops a contradicting winner for the next usable candidate (at most 2 replacements); -1 when all contradict.
    static int runtimeGate(String videoId, String metaId, List<StreamRanker.Ranked> ranked,
                           int bestIdx, boolean onlyCached) {
        try {
            int[] req = StreamRanker.requestOf(videoId);
            if (req[1] <= 0 || metaId == null || !metaId.regionMatches(true, 0, "tt", 0, 2)) return bestIdx;
            double expected = sDeps.expectedSec(metaId, req[0], req[1]);
            if (!(expected > 0)) return bestIdx;
            for (int tried = 0, idx = bestIdx; tried < RUNTIME_PROBES; tried++) {
                StreamRanker.Ranked r = ranked.get(idx); double probed = -1;
                String u = r == null || r.stream == null ? "" : r.stream.url;
                try { if (u != null && (u.startsWith("http://") || u.startsWith("https://")) && quietWait(app.tikkamasalla.stremio.oneahead.PlaybackGovernor.Kind.NEXT_PREP)) probed = sDeps.probeSec(u); } catch (Throwable ignored) { probed = -1; }
                String verdict = StreamRanker.runtimeVerdict(probed, expected);
                if (!"reject".equals(verdict)) { if (!"ok".equals(verdict)) runtimeLog(verdict, probed, expected, idx); return idx; }
                runtimeLog(verdict, probed, expected, idx);
                int nx = -1;
                for (int j = idx + 1; j < ranked.size() && nx < 0; j++) { StreamRanker.Ranked q = ranked.get(j); if (q != null && StreamRanker.backgroundUsable(q.meta, onlyCached)) nx = j; }
                if ((idx = nx) < 0) return -1;
            }
            return -1;
        } catch (Throwable ignored) { return bestIdx; }
    }
    static void runtimeLog(String verdict, double probedSec, double expectedSec, int row) {
        try { Log.i(TAG, "next-prep runtime verdict=" + verdict + " probed=" + Math.round(probedSec) + "s" + " expected=" + Math.round(expectedSec) + "s source=db-group row=" + row); } catch (Throwable ignored) {}
    }
    // One line per pick once its length is known (direct opens never act on it).
    static String pickRuntimeLine(long probedSec, double groupSec, double catalogueSec) {
        if (probedSec > 0 && groupSec > 0) return "pick runtime probed=" + probedSec + "s expected=" + Math.round(groupSec) + "s source=db-group verdict=" + StreamRanker.runtimeVerdict((double) probedSec, groupSec);
        if (probedSec > 0 && catalogueSec > 0) return "pick runtime probed=" + probedSec + "s expected=" + Math.round(catalogueSec) + "s source=catalogue-series verdict=info";
        return "pick runtime probed=" + probedSec + "s expected=unknown source=none verdict=info";
    }
    // One small imdb-only IntroDB details request (no duration_ms: the file is not playing yet).
    // Positive answers are memoized per episode (group durations are catalogue data): the direct
    // pick vets every list update, and repeats must not re-fetch. Unknown/failed answers are
    // negative-cached with a short TTL: an absent IntroDB entry must not re-issue network I/O
    // on every partial addon update while stalling the single rank thread.
    static final java.util.Map<String, Double> GROUP_SECS = new java.util.HashMap<String, Double>();
    static final java.util.Map<String, Long> GROUP_MISS_AT = new java.util.HashMap<String, Long>();
    static final long GROUP_MISS_TTL_MS = 5L * 60L * 1000L;
    static final int GROUP_FETCH_READ_MS = 2500;
    static double fetchGroupSec(String metaId, int season, int episode) {
        try {
            if (metaId == null || !metaId.regionMatches(true, 0, "tt", 0, 2) || episode <= 0) return -1;
            String key = metaId + ":" + season + ":" + episode;
            synchronized (GROUP_SECS) {
                Double hit = GROUP_SECS.get(key);
                if (hit != null) return hit.doubleValue();
                Long miss = GROUP_MISS_AT.get(key);
                if (miss != null && System.currentTimeMillis() - miss.longValue() < GROUP_MISS_TTL_MS) return -1;
            }
            String u = "https://api.theintrodb.org/v4/media?imdb_id=" + NextPrepCore.encodeComponent(metaId) + "&details=true" + (season > 0 ? "&season=" + season : "") + "&episode=" + episode;
            String body = get(u, GROUP_FETCH_READ_MS);
            // PK-01 #7: a time-out or transport error (not an HTTP 4xx answer) is retried after 20 s, not 5 min.
            boolean transientMiss = body == null && !String.valueOf(GET_FAILURE.get()).startsWith("http=4");
            double sec = groupSecOfJson(body);
            synchronized (GROUP_SECS) {
                if (sec > 0) {
                    if (GROUP_SECS.size() >= 512) GROUP_SECS.clear();
                    GROUP_SECS.put(key, sec);
                    GROUP_MISS_AT.remove(key);
                } else {
                    if (GROUP_MISS_AT.size() >= 512) GROUP_MISS_AT.clear();
                    GROUP_MISS_AT.put(key, System.currentTimeMillis() - (transientMiss ? GROUP_MISS_TTL_MS - 20_000L : 0L));
                }
            }
            return sec;
        } catch (Throwable ignored) { return -1; }
    }
    static double groupSecOfJson(String body) {
        try {
            if (body == null || body.length() == 0) return -1;
            int at = body.indexOf("\"group_duration_ms\"");
            if (at < 0 && (at = body.indexOf("group_duration_ms")) < 0) return -1;
            int p = body.indexOf(':', at) + 1;
            if (p <= 0) return -1;
            while (p < body.length() && (body.charAt(p) == ' ' || body.charAt(p) == '\t')) p++;
            int q = p + (p < body.length() && body.charAt(p) == '-' ? 1 : 0);
            while (q < body.length() && body.charAt(q) >= '0' && body.charAt(q) <= '9') q++;
            if (q <= p || (q == p + 1 && body.charAt(p) == '-')) return -1;
            long ms = Long.parseLong(body.substring(p, q));
            if (ms <= 0 || ms > 86400000L) return -1;
            return ms / 1000.0;
        } catch (Throwable ignored) { return -1; }
    }
    // One bounded head read (same timeouts as the warm-up, at most one request and PROBE_HEAD_BYTES).
    static double probeDurationSec(String url) {
        byte[] head = fetchGatedRange(url, PROBE_HEAD_BYTES, "bytes=0-" + (PROBE_HEAD_BYTES - 1),
                app.tikkamasalla.stremio.oneahead.demux.DebridLinkGate.shared(),
                app.tikkamasalla.stremio.oneahead.demux.ResolvedUrlCache.shared());
        if (head == null || head.length < 16) return -1;
        return containerSec(head);
    }
    static double containerSec(byte[] b) {
        try {
            if (b == null || b.length < 16) return -1;
            if (eI(b, 0) == 0x1A45DFA3) {
                if (b.length < 64) return -1;
                int p = eL(b[0]);
                long s = eZ(b, p);
                if (s < 0) return -1;
                p += eS(b[p]) + (int) Math.min(s, b.length);
                if (eI(b, p) != 0x18538067) return -1;
                p += eL(b[p]) + eS(b[p + eL(b[p])]);
                while (p + 4 < b.length) {
                    int id = eI(b, p);
                    if (id < 0 || id == 0x1F43B675) return -1;
                    int il = eL(b[p]); long sz = eZ(b, p + il); int sl = eS(b[p + il]);
                    if (sl == 0 || sz < 0) return -1;
                    int d = p + il + sl;
                    if (id == 0x1549A966) {
                        if ((long) d > b.length) return -1;
                        double sc = 1e6, du = -1;
                        int q = d, to = d + (int) Math.min(sz, b.length - d);
                        while (q + 2 <= to) {
                            int ci = eI(b, q);
                            if (ci < 0) break;
                            int cl = eL(b[q]); long cs = eZ(b, q + cl); int csl = eS(b[q + cl]);
                            if (csl == 0 || cs < 0) break;
                            int cb = q + cl + csl;
                            if ((long) cb + cs > to) break;
                            if (ci == 0x2AD7B1) sc = cs <= 8 ? (double) eU(b, cb, (int) cs) : -1;
                            else if (ci == 0x4489) du = cs == 4 ? (double) Float.intBitsToFloat((int) eU(b, cb, 4)) : cs == 8 ? Double.longBitsToDouble(eU(b, cb, 8)) : -1;
                            q = cb + (int) cs;
                        }
                        if (!(sc > 0) || !(du > 0)) return -1;
                        double sec = du * sc / 1e9;
                        return sec > 0 && sec <= 86400.0 ? sec : -1;
                    }
                    long nx = (long) d + sz;
                    if (nx > b.length || nx <= p) return -1;
                    p = (int) nx;
                }
                return -1;
            }
            int p = 0;
            while (p + 8 <= b.length) {
                long s = bS(b, p);
                if (s < 0) return -1;
                if (bT(b, p) == 0x6D6F6F76) {
                    int q = u32(b, p) == 1L ? p + 16 : p + 8, to = (s <= 0L || (long) p + s > b.length) ? b.length : (int) ((long) p + s);
                    while (q + 8 <= to) {
                        long cs = bS(b, q);
                        if (cs < 0) return -1;
                        if (bT(b, q) == 0x6D766864) {
                            int body = u32(b, q) == 1L ? q + 16 : q + 8, boxEnd = (cs <= 0L || (long) q + cs > to) ? to : (int) ((long) q + cs);
                            if (body + 20 > boxEnd) return -1;
                            int ver = b[body] & 0xFF;
                            if ((ver != 0 && ver != 1) || (ver == 1 && body + 32 > boxEnd)) return -1;
                            long ts = u32(b, body + (ver == 1 ? 20 : 12)), du = ver == 1 ? eU(b, body + 24, 8) : u32(b, body + 16);
                            if (ts <= 0 || du <= 0) return -1;
                            double sec = (double) du / (double) ts;
                            return sec > 0 && sec <= 86400.0 ? sec : -1;
                        }
                        if ((long) q + cs > to) return -1;
                        q += (int) cs;
                    }
                    return -1;
                }
                if ((long) p + s > b.length) return -1;
                p += (int) s;
            }
        } catch (Throwable ignored) {}
        return -1;
    }
    private static int eL(byte f) { int v = f & 0xFF; return v >= 0x80 ? 1 : v >= 0x40 ? 2 : v >= 0x20 ? 3 : v >= 0x10 ? 4 : 0; }
    private static int eS(byte f) { int v = f & 0xFF; for (int i = 0; i < 8; i++) if ((v & (0x80 >> i)) != 0) return i + 1; return 0; }
    private static int eI(byte[] b, int p) { if (p < 0 || p >= b.length) return -1; int l = eL(b[p]); if (l == 0 || p + l > b.length) return -1; int id = 0; for (int i = 0; i < l; i++) id = (id << 8) | (b[p + i] & 0xFF); return id; }
    private static long eZ(byte[] b, int p) { if (p >= b.length) return -1L; int l = eS(b[p]); if (l == 0 || p + l > b.length) return -1L; long v = (b[p] & 0xFF) & (0xFF >> l); boolean a = v == (0xFF >> l); for (int i = 1; i < l; i++) { v = (v << 8) | (b[p + i] & 0xFF); if ((b[p + i] & 0xFF) != 0xFF) a = false; } return a ? -1L : v; }
    private static long eU(byte[] b, int p, int l) { long v = 0L; for (int i = 0; i < l && p + i < b.length; i++) v = (v << 8) | (b[p + i] & 0xFF); return v; }
    private static long u32(byte[] b, int p) { return (((long) (b[p] & 0xFF)) << 24) | ((b[p + 1] & 0xFF) << 16) | ((b[p + 2] & 0xFF) << 8) | (b[p + 3] & 0xFF); }
    private static int bT(byte[] b, int p) { if (p < 0 || p + 8 > b.length) return 0; return ((b[p + 4] & 0xFF) << 24) | ((b[p + 5] & 0xFF) << 16) | ((b[p + 6] & 0xFF) << 8) | (b[p + 7] & 0xFF); }
    private static long bS(byte[] b, int p) { if (p + 8 > b.length) return -1L; long s = u32(b, p); if (s == 1L) { if (p + 16 > b.length) return -1L; s = (u32(b, p + 8) << 32) | u32(b, p + 12); return s >= 16L ? s : -1L; } if (s == 0L) return -1L; return s >= 8L ? s : -1L; }
    // ---- player context ---------------------------------------------------------------------

    /** {next video id, meta type, meta name, stream transport, meta transport} of the playing item, or null. */
    static String[] playerContext(Object classicPlayerFragment) {
        try {
            if (classicPlayerFragment == null) {
                if (!PortHooks.isLoaded()) return null;
                return new String[]{PortHooks.nextVideoId(), PortHooks.metaType(), PortHooks.metaTitle(),
                        PortHooks.streamTransport(), PortHooks.metaTransport()};
            }
            Object st = call(call(viewModelOf(classicPlayerFragment), "getState"), "getValue");
            Object video = call(st, "getBingeVideo");
            if (video == null) video = call(st, "getNextVideo");
            android.os.Bundle args = argumentsOf(classicPlayerFragment);
            String type = args == null ? "" : safe(args.getString("type"));
            return new String[]{str(call(video, "getId")), type, str(call(call(st, "getMetaItem"), "getName")),
                    args == null ? "" : safe(args.getString("streamAddonUrl")),
                    args == null ? "" : safe(args.getString("metaAddonUrl"))};
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Prepares from a player context (see playerContext); remembers which video it follows. */
    static void prepareFrom(Context ctx, String currentVideoId, String[] c) {
        prepareFrom(ctx, currentVideoId, c, false);
    }

    static void prepareFrom(Context ctx, String currentVideoId, String[] c, boolean external) {
        if (c == null || c[0] == null || c[0].length() == 0) return;
        if (currentVideoId != null && currentVideoId.length() > 0) followsId.put(currentVideoId, c[0]);
        prepare(ctx, c[1], c[0], c[2], c[3], c[4], external);
    }

    /**
     * Ranked direct streams of one episode from one addon (this class's own query
     * code, one request, no retry). Rows: {url, fileName, cached ? "1" : "0", sizeBytes}.
     * The flag marks rows usable for background work (with the setting off only known
     * cached rows): the reference and proxy picks downstream only read "1" rows.
     * Runs on the caller's thread; the one-ahead glue calls it from its worker.
     */
    public static List<String[]> queryEpisodeStreams(String type, String videoId, String transport,
                                                     boolean onlyCachedList) {
        List<String[]> out = new ArrayList<String[]>();
        try {
            String url = NextPrepCore.streamRequestUrl(transport, type, videoId);
            if (url.length() == 0) return out;
            String body = get(url, 25000);
            if (body == null) {
                Log.i("NextPrep", "query null-body ep=" + videoId + " why=" + GET_FAILURE.get());
                return out;
            }
            List<StreamRanker.Stream> candidates = new ArrayList<StreamRanker.Stream>();
            for (NextPrepCore.Cand c : NextPrepCore.parseStreams(body)) {
                if (c.url == null || c.url.length() == 0) continue;
                if (c.name.contains("⚠") || c.name.contains("⛔")
                        || c.title.contains("⚠") || c.title.contains("⛔")) continue;
                candidates.add(new StreamRanker.Stream(c.name, c.title, c.url, "", c.fileName));
            }
            int[] req = StreamRanker.requestOf(videoId);
            List<StreamRanker.Ranked> ranked = candidates.isEmpty() ? new ArrayList<StreamRanker.Ranked>()
                    : StreamRanker.rank(candidates, false, req[0], req[1], 0);
            for (StreamRanker.Ranked r : ranked) {
                out.add(new String[]{r.stream.url, app.tikkamasalla.stremio.oneahead.OneAheadSmallRef.sp201RowFileName(r.stream.fileName, r.stream.title),
                        (r.meta.cached && StreamRanker.backgroundUsable(r.meta, onlyCachedList)) ? "1" : "0",
                        String.valueOf(r.meta.sizeBytes)});
            }
        } catch (Throwable ignored) {
            // No candidates.
        }
        return out;
    }

    /** As above with the plain static default (production refreshes it per one-ahead job). */
    public static List<String[]> queryEpisodeStreams(String type, String videoId, String transport) {
        return queryEpisodeStreams(type, videoId, transport, StreamRanker.sOnlyCachedDefault);
    }

    /** At most this many stream addons are asked per one-ahead episode query (playing addon always first). */
    public static final int MAX_QUERY_ADDONS = 3;
    static final int PRIMARY_QUERY_TIMEOUT_MS = 25000;
    static final int OTHER_QUERY_TIMEOUT_MS = 12000;

    /** SP-81: tells the early rule which rows the caller would rather wait for, by file name. */
    public interface RowWanted {
        boolean wanted(String fileName);
    }

    /**
     * SP-81: early return for reference-episode (neighbour copy) questions. Never used for the playing
     * stream's own pick. TV round ZE, 9 cold episodes: one addon answered in about 1 s with 31-253 rows,
     * the other needed 5-14 s or ran into the 12 s timeout with no rows, so the reference copies were
     * chosen 14-19 s after the search was admitted on 8 of 9 episodes (2 s on the one where the pick-time
     * query had already finished).
     *
     * <p>The rule: once the answers in hand hold at least {@link #minCached} usable cached rows, the
     * addons that have not answered are left behind after a grace instead of holding the caller for
     * their full timeout. Which grace:
     * <ul>
     * <li>the short one ({@link #graceMs}) only when a row the caller wants ({@link #wanted}, the playing
     * file's release family) is already in hand AND the playing addon (first in the list) has answered;</li>
     * <li>the long one ({@link #longGraceMs}) otherwise: a healthy addon that is 2-3 s slower may hold the
     * only same-family copy and must be kept, while a 12-25 s hanger is still cut.</li>
     * </ul>
     * Without a matcher the long grace always applies. Each addon keeps its own timeout throughout.
     */
    public static final class Early {
        public final int minCached, graceMs, longGraceMs;
        public final RowWanted wanted;

        /** One grace for every case and no matcher (tests, simple callers). */
        public Early(int minCached, int graceMs) {
            this(minCached, graceMs, graceMs, null);
        }

        public Early(int minCached, int graceMs, int longGraceMs, RowWanted wanted) {
            this.minCached = minCached;
            this.graceMs = graceMs;
            this.longGraceMs = Math.max(graceMs, longGraceMs);
            this.wanted = wanted;
        }

        boolean on() {
            return minCached > 0 && graceMs >= 0;
        }

        /** The same rule with a row matcher, so the short grace can apply. */
        public Early withWanted(RowWanted w) {
            return new Early(minCached, graceMs, longGraceMs, w);
        }
    }

    /**
     * SP-81 rule for reference-episode questions: 8 usable cached rows in hand, then 500 ms when a
     * same-family row is in hand and the playing addon has answered, else 3 s. Without a matcher (as
     * here) it is the 3 s rule; callers that know the playing file add one with {@link Early#withWanted}.
     */
    public static final Early REF_EARLY = new Early(8, 500, 3000, null);
    /** SP-81: name of the threads that carry the addon requests of an early query. */
    static final String EARLY_THREAD = "sp81-ref-query";
    /** SP-81b: consecutive early-left / timed-out neighbour queries before an addon gets only the short grace. */
    static final int SP81B_SLOW_STREAK = 2;
    /** SP-81b: how long (ms) a chronic slow-addon mark stays active without fresh timeouts. */
    static final long SP81B_SLOW_TTL_MS = 300_000L;
    private static final int SP81B_MAX_TRACKED = 64;
    private static final java.util.HashMap<String, long[]> SP81B_LEFT_STREAK =
            new java.util.HashMap<String, long[]>();

    /** SP-81b: true when this addon was left behind / timed out on its last SP81B_SLOW_STREAK neighbour queries within TTL. */
    static boolean sp81bIsSlow(String transport, long nowMs) {
        String base = NextPrepCore.addonBase(transport);
        if (base.length() == 0) return false;
        synchronized (SP81B_LEFT_STREAK) {
            long[] st = SP81B_LEFT_STREAK.get(base);
            if (st == null) return false;
            long age = nowMs - st[1];
            return st[0] >= SP81B_SLOW_STREAK && age >= 0L && age < SP81B_SLOW_TTL_MS;
        }
    }

    /** SP-81b: records one left=early / timed-out neighbour query for this addon. */
    static void sp81bNoteLeftEarly(String transport, long nowMs) {
        String base = NextPrepCore.addonBase(transport);
        if (base.length() == 0) return;
        synchronized (SP81B_LEFT_STREAK) {
            if (SP81B_LEFT_STREAK.size() >= SP81B_MAX_TRACKED && !SP81B_LEFT_STREAK.containsKey(base)) {
                SP81B_LEFT_STREAK.clear();
            }
            long[] st = SP81B_LEFT_STREAK.get(base);
            if (st == null) {
                SP81B_LEFT_STREAK.put(base, new long[]{1L, nowMs});
                return;
            }
            long age = nowMs - st[1];
            st[0] = (age >= 0L && age < SP81B_SLOW_TTL_MS) ? Math.min(st[0] + 1L, 100L) : 1L;
            st[1] = nowMs;
        }
    }

    /** SP-81b: clears any slow mark once the addon answers cleanly. */
    static void sp81bNoteAnswered(String transport) {
        String base = NextPrepCore.addonBase(transport);
        if (base.length() == 0) return;
        synchronized (SP81B_LEFT_STREAK) {
            SP81B_LEFT_STREAK.remove(base);
        }
    }

    /** SP-81b: true when at least one addon is still pending and EVERY pending addon is recently left behind. */
    private static boolean sp81bAllPendingSlow(List<String> active, AddonQueryResult[] got, long nowMs) {
        int pending = 0;
        for (int i = 0; i < active.size(); i++) {
            if (got[i] != null) continue;
            pending++;
            if (!sp81bIsSlow(active.get(i), nowMs)) return false;
        }
        return pending > 0;
    }

    /** Optional sink for per-addon query log lines (null logs via Android Log). */
    public interface QueryLog {
        void log(String line);
    }

    /**
     * Stream addon transport addresses known for a show (playing addon first, then other stream
     * addons remembered in ADDONS for metaId), deduplicated by addon base and capped at
     * {@link #MAX_QUERY_ADDONS}. Runs in the app process; the worker receives the list via Bundle.
     */
    public static ArrayList<String> knownStreamTransports(String metaId, String primaryTransport) {
        ArrayList<String> out = new ArrayList<String>();
        try {
            java.util.Set<String> seen = new java.util.LinkedHashSet<String>();
            addTransportIfNew(out, seen, primaryTransport);
            String key = metaId == null ? "" : NextPrepCore.metaIdOf(metaId);
            Addons known = key.length() == 0 ? null : ADDONS.get(key);
            if (known == null && metaId != null && metaId.length() > 0 && !metaId.equals(key)) {
                known = ADDONS.get(metaId);
            }
            if (known != null) {
                for (String[] a : known.stream) {
                    if (out.size() >= MAX_QUERY_ADDONS) break;
                    if (a != null && a.length >= 2 && (out.isEmpty() || !isAddonSuppressed(a[1]))) addTransportIfNew(out, seen, a[1]);
                }
            }
            // The viewer's stream addons are the same for every show. An episode resumed without the stream
            // list has no entry of its own, so take the addons that answered for other shows this session.
            if (out.size() < MAX_QUERY_ADDONS) {
                for (Addons other : ADDONS.values()) {
                    if (other == null || other == known || other.stream == null) continue;
                    for (String[] a : other.stream) {
                        if (out.size() >= MAX_QUERY_ADDONS) break;
                        if (a != null && a.length >= 2 && (out.isEmpty() || !isAddonSuppressed(a[1]))) addTransportIfNew(out, seen, a[1]);
                    }
                    if (out.size() >= MAX_QUERY_ADDONS) break;
                }
            }
        } catch (Throwable ignored) {
            // Best-effort addon list.
        }
        return out;
    }

    /**
     * SP-345: AIOStreams, the viewer's one real source (recorder 12-18: 97 % of its answers hold a usable copy,
     * DebridSearch 49 %). Recognised by the add-on's own name where the caller has it (the streams page title kept
     * in ADDONS), else by its address: the host of an AIOStreams instance carries the name
     * (aiostreams-nightly.fortheweak.cloud). The worker gets addresses only.
     */
    static boolean sp345Preferred(String title, String transport) {
        String t = title == null ? "" : title.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z]", "");
        return t.contains("aiostreams") || NextPrepCore.addonBase(transport).toLowerCase(java.util.Locale.ROOT).contains("aiostreams");
    }

    /**
     * SP-345: of {title, address} rows, the add-ons a background lookup asks first: with an AIOStreams installed,
     * the AIOStreams ones plus the add-on the PLAYING stream came from ({@code playing}); the others go to
     * {@code rest}, asked only when the first set gives nothing usable. Without AIOStreams every add-on, as before.
     */
    static List<String[]> sp345Split(List<String[]> addons, String playing, List<String[]> rest) {
        List<String[]> first = new ArrayList<String[]>();
        String pb = NextPrepCore.addonBase(playing);
        boolean any = sp345Count(addons) > 0;
        if (addons != null) for (String[] a : addons) {
            if (a == null || a.length < 2) continue;
            boolean keep = !any || sp345Preferred(a[0], a[1]) || (pb.length() > 0 && pb.equals(NextPrepCore.addonBase(a[1])));
            (keep ? first : rest).add(a);
        }
        return first;
    }

    static int sp345Count(List<String[]> addons) {
        int n = 0;
        if (addons != null) for (String[] a : addons) if (a != null && a.length > 1 && sp345Preferred(a[0], a[1])) n++;
        return n;
    }

    private static List<String> sp345Addresses(List<String[]> rows) {
        List<String> out = new ArrayList<String>();
        for (String[] r : rows) out.add(r[1]);
        return out;
    }

    /** SP-345: one line per lookup batch ({@code asked} = the add-ons asked). */
    static String sp345Line(List<String[]> asked, int skipped, boolean fallback, String videoId) {
        int pref = sp345Count(asked);
        String why = pref == 0 ? "none-installed" : fallback ? "fallback" : asked.size() > pref ? "playing-source" : "preferred";
        return "sp345 addons preferred=" + pref + " asked=" + asked.size() + " skipped=" + skipped + " why=" + why + " vid=" + videoId;
    }

    /** Combines primaryTransport (always first when valid) with additional transports, deduped by base, capped at 3. */
    public static ArrayList<String> mergeTransports(String primaryTransport, List<String> others) {
        ArrayList<String> out = new ArrayList<String>();
        java.util.Set<String> seen = new java.util.LinkedHashSet<String>();
        addTransportIfNew(out, seen, primaryTransport);
        if (others != null) {
            for (String t : others) {
                if (out.size() >= MAX_QUERY_ADDONS) break;
                addTransportIfNew(out, seen, t);
            }
        }
        return out;
    }

    private static void addTransportIfNew(List<String> out, java.util.Set<String> seen, String transport) {
        if (out.size() >= MAX_QUERY_ADDONS) return;
        String base = NextPrepCore.addonBase(transport);
        if (base.length() > 0 && seen.add(base)) out.add(transport);
    }

    /** One per-addon query log line (host only via shortAddon, never an addon address or config token). */
    public static String queryAddonLine(String transport, String videoId, int raw, int usable, long ms) {
        return "query addon=" + shortAddon(transport)
                + " ep=" + (videoId == null ? "" : videoId)
                + " raw=" + raw
                + " usable=" + usable
                + " ms=" + ms;
    }

    /** Log line when a secondary addon is skipped during unusable cooldown (host only). */
    public static String queryAddonSkippedLine(String transport, String videoId) {
        return "query addon=" + shortAddon(transport)
                + " ep=" + (videoId == null ? "" : videoId)
                + " skipped=unusable";
    }

    private static long addonNowMs() {
        long o = sAddonClockOverrideMs;
        return o >= 0L ? o : System.currentTimeMillis();
    }

    /** True while a secondary addon is in cooldown after repeated raw>0 usable=0 responses. */
    static boolean isAddonSuppressed(String transport) {
        String base = NextPrepCore.addonBase(transport);
        if (base.length() == 0) return false;
        AddonHealth h = ADDON_HEALTH.get(base);
        if (h == null) return false;
        long now = addonNowMs();
        synchronized (h) {
            if (h.suppressUntilMs <= 0L) return false;
            if (now < h.suppressUntilMs) return true;
            // Cooldown elapsed: allow one fresh probe; if still unusable it re-suppresses at once.
            h.suppressUntilMs = 0L;
            h.zeroUsableStreak = Math.max(0, UNUSABLE_ADDON_STREAK - 1);
            return false;
        }
    }

    /** Records an addon's response counts: raw>0 usable=0 grows the streak; usable>0 clears it; raw==0 is ignored. */
    static void recordAddonOutcome(String transport, int raw, int usable) {
        String base = NextPrepCore.addonBase(transport);
        if (base.length() == 0) return;
        if (usable > 0) {
            AddonHealth h = ADDON_HEALTH.get(base);
            if (h != null) {
                synchronized (h) {
                    h.zeroUsableStreak = 0;
                    h.suppressUntilMs = 0L;
                }
            }
            return;
        }
        if (raw <= 0) return;
        AddonHealth h = ADDON_HEALTH.get(base);
        if (h == null) {
            AddonHealth created = new AddonHealth();
            AddonHealth prev = ADDON_HEALTH.putIfAbsent(base, created);
            h = prev == null ? created : prev;
        }
        long now = addonNowMs();
        synchronized (h) {
            h.zeroUsableStreak++;
            if (h.zeroUsableStreak >= UNUSABLE_ADDON_STREAK) {
                h.suppressUntilMs = now + UNUSABLE_ADDON_COOLDOWN_MS;
            }
        }
    }

    /** Clears suppression for an addon observed returning a usable direct stream on the streams page. */
    static void noteAddonUsable(String transport) {
        recordAddonOutcome(transport, 1, 1);
    }

    /** SP-239: true when an addon with a strong show baseline (>=10) returns 0 or <25% usable rows. */
    static boolean sp239ShouldRetry(int baseline, int gotUsable) {
        return baseline >= SP239_MIN_BASELINE && gotUsable >= 0 && (long) gotUsable * 4L < (long) baseline;
    }

    private static String sp239BaselineKey(String videoId, String transport) {
        String meta = NextPrepCore.metaIdOf(videoId);
        String base = NextPrepCore.addonBase(transport);
        if (meta.length() == 0 || base.length() == 0) return "";
        return meta + "|" + base;
    }

    static int sp239BaselineOf(String videoId, String transport) {
        String key = sp239BaselineKey(videoId, transport);
        if (key.length() == 0) return 0;
        synchronized (SP239_SHOW_BASELINE) {
            Integer v = SP239_SHOW_BASELINE.get(key);
            return v == null ? 0 : v.intValue();
        }
    }

    private static void recordShowBaseline(String videoId, String transport, int usable) {
        if (usable <= 0) return;
        String key = sp239BaselineKey(videoId, transport);
        if (key.length() == 0) return;
        synchronized (SP239_SHOW_BASELINE) {
            Integer prev = SP239_SHOW_BASELINE.get(key);
            if (prev == null || usable > prev.intValue()) {
                SP239_SHOW_BASELINE.put(key, Integer.valueOf(usable));
            }
        }
    }

    private static String sp239RetryLine(String transport, String videoId, int baseline,
                                         int before, int after, long ms) {
        return "sp239 retry addon=" + shortAddon(transport)
                + " ep=" + (videoId == null ? "" : videoId)
                + " base=" + baseline
                + " before=" + before
                + " after=" + after
                + " ms=" + ms;
    }

    static void setSp239RetryPauseMsForTest(long pauseMs) {
        sSp239RetryPauseMs = pauseMs;
    }

    /**
     * SP-239: retries at most once any non-left addon whose usable count dropped far below its
     * established baseline for this show. Keeps the better result and never retries early-cut or
     * interrupted slots.
     */
    private static void sp239RetrySparse(final String type, final String videoId,
                                         List<AddonQueryResult> results, int primaryTimeoutMs,
                                         int otherTimeoutMs, QueryLog log) {
        if (results.isEmpty() || Thread.currentThread().isInterrupted()) return;
        List<Integer> retryIndices = new ArrayList<Integer>();
        List<Integer> retryBaselines = new ArrayList<Integer>();
        for (int i = 0; i < results.size(); i++) {
            AddonQueryResult r = results.get(i);
            if (r.left) continue;
            int base = sp239BaselineOf(videoId, r.transport);
            if (sp239ShouldRetry(base, r.usable)) {
                retryIndices.add(Integer.valueOf(i));
                retryBaselines.add(Integer.valueOf(base));
            }
        }
        if (retryIndices.isEmpty()) return;
        long pause = sSp239RetryPauseMs >= 0L ? sSp239RetryPauseMs : SP239_RETRY_PAUSE_MS;
        if (pause > 0L) {
            try {
                Thread.sleep(pause);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        if (Thread.currentThread().isInterrupted()) return;
        if (retryIndices.size() == 1) {
            int idx = retryIndices.get(0).intValue();
            int base = retryBaselines.get(0).intValue();
            AddonQueryResult orig = results.get(idx);
            int to = Math.max(1, Math.min(idx == 0 ? primaryTimeoutMs : otherTimeoutMs, SP239_RETRY_TIMEOUT_MS));
            AddonQueryResult retry = fetchAddonStreams(type, videoId, orig.transport, to);
            emitQueryLog(log, sp239RetryLine(orig.transport, videoId, base, orig.usable, retry.usable, retry.ms));
            if (retry.usable > orig.usable) results.set(idx, retry);
            return;
        }
        final long startMs = System.currentTimeMillis();
        java.util.concurrent.ExecutorService pool =
                java.util.concurrent.Executors.newFixedThreadPool(retryIndices.size());
        List<java.util.concurrent.Future<AddonQueryResult>> futs =
                new ArrayList<java.util.concurrent.Future<AddonQueryResult>>(retryIndices.size());
        try {
            for (int k = 0; k < retryIndices.size(); k++) {
                final int idx = retryIndices.get(k).intValue();
                final String addon = results.get(idx).transport;
                final int to = Math.max(1, Math.min(idx == 0 ? primaryTimeoutMs : otherTimeoutMs, SP239_RETRY_TIMEOUT_MS));
                futs.add(pool.submit(new java.util.concurrent.Callable<AddonQueryResult>() {
                    @Override
                    public AddonQueryResult call() {
                        return fetchAddonStreams(type, videoId, addon, to);
                    }
                }));
            }
            for (int k = 0; k < retryIndices.size(); k++) {
                int idx = retryIndices.get(k).intValue();
                int base = retryBaselines.get(k).intValue();
                AddonQueryResult orig = results.get(idx);
                int to = Math.max(1, Math.min(idx == 0 ? primaryTimeoutMs : otherTimeoutMs, SP239_RETRY_TIMEOUT_MS));
                long deadline = startMs + to;
                java.util.concurrent.Future<AddonQueryResult> f = futs.get(k);
                AddonQueryResult retry = null;
                try {
                    if (f.isDone()) {
                        retry = f.get();
                    } else {
                        long remain = deadline - System.currentTimeMillis();
                        if (remain > 0L) retry = f.get(remain, java.util.concurrent.TimeUnit.MILLISECONDS);
                        else f.cancel(true);
                    }
                } catch (InterruptedException ie) {
                    f.cancel(true);
                    Thread.currentThread().interrupt();
                    break;
                } catch (Throwable ignored) {
                    f.cancel(true);
                }
                if (retry == null) {
                    retry = new AddonQueryResult(orig.transport, new ArrayList<StreamRanker.Stream>(),
                            0, 0, Math.max(0L, System.currentTimeMillis() - startMs));
                }
                emitQueryLog(log, sp239RetryLine(orig.transport, videoId, base, orig.usable, retry.usable, retry.ms));
                if (retry.usable > orig.usable) results.set(idx, retry);
            }
        } finally {
            pool.shutdownNow();
        }
    }

    /** Multi-addon episode stream query using the static only-cached default. */
    public static List<String[]> queryEpisodeStreams(String type, String videoId, List<String> transports) {
        return queryEpisodeStreams(type, videoId, transports, StreamRanker.sOnlyCachedDefault, null);
    }

    /** Multi-addon episode stream query: primary addon 25 s, others 12 s, concurrent, merged and ranked once. */
    public static List<String[]> queryEpisodeStreams(String type, String videoId, List<String> transports,
                                                     boolean onlyCachedList, QueryLog log) {
        return queryEpisodeStreams(type, videoId, transports, onlyCachedList,
                PRIMARY_QUERY_TIMEOUT_MS, OTHER_QUERY_TIMEOUT_MS, log);
    }

    /**
     * SP-81: the same multi-addon query for reference episodes, with the early rule ({@code early} null
     * waits for every addon as before).
     */
    public static List<String[]> queryEpisodeStreams(String type, String videoId, List<String> transports,
                                                     Early early, boolean onlyCachedList, QueryLog log) {
        return queryEpisodeStreams(type, videoId, transports, onlyCachedList,
                PRIMARY_QUERY_TIMEOUT_MS, OTHER_QUERY_TIMEOUT_MS, log, early);
    }

    private static final class AddonQueryResult {
        final String transport;
        final List<StreamRanker.Stream> streams;
        final int raw, usable;
        final long ms;
        /** SP-81: the query stopped waiting for this addon (no rows, no health record). */
        final boolean left;
        /** SP-81: why it was left: "early" (the rule) or "interrupted" (the caller was cancelled); null when not left. */
        final String leftWhy;

        AddonQueryResult(String transport, List<StreamRanker.Stream> streams, int raw, int usable, long ms) {
            this.transport = transport;
            this.streams = streams;
            this.raw = raw;
            this.usable = usable;
            this.ms = ms;
            this.left = false;
            this.leftWhy = null;
        }

        /** SP-81: the result of an addon left behind after {@code waitedMs}, with the reason. */
        AddonQueryResult(String transport, long waitedMs, String why) {
            this.transport = transport;
            this.streams = new ArrayList<StreamRanker.Stream>();
            this.raw = 0;
            this.usable = 0;
            this.ms = waitedMs;
            this.left = true;
            this.leftWhy = why == null || why.isEmpty() ? "early" : why;
        }
    }

    /** Same multi-addon query with explicit timeouts (tests inject short timeouts). */
    static List<String[]> queryEpisodeStreams(final String type, final String videoId, List<String> transports,
                                              boolean onlyCachedList, final int primaryTimeoutMs,
                                              final int otherTimeoutMs, QueryLog log) {
        return queryEpisodeStreams(type, videoId, transports, onlyCachedList, primaryTimeoutMs, otherTimeoutMs,
                log, null);
    }

    /**
     * The multi-addon query. {@code early} null (or switched off) is the wait-for-every-addon path, unchanged;
     * with it the SP-81 early wait runs instead (see {@link Early}).
     */
    static List<String[]> queryEpisodeStreams(final String type, final String videoId, List<String> transports,
                                              boolean onlyCachedList, final int primaryTimeoutMs,
                                              final int otherTimeoutMs, QueryLog log, Early early) {
        List<String[]> rows = new ArrayList<String[]>(), rest = new ArrayList<String[]>();
        for (String t : mergeTransports(null, transports)) rows.add(new String[]{"", t});
        if (rows.isEmpty()) return new ArrayList<String[]>();
        // SP-345: index 0 is the playing (primary) add-on, as everywhere in this query.
        List<String[]> first = sp345Split(rows, rows.get(0)[1], rest);
        List<String[]> out = queryEpisodeStreams0(type, videoId, sp345Addresses(first), onlyCachedList, primaryTimeoutMs,
                otherTimeoutMs, log, early);
        boolean usable = false;
        for (String[] r : out) usable |= "1".equals(r[2]);
        boolean fallback = !rest.isEmpty() && !usable;
        if (fallback) {
            out = new ArrayList<String[]>(out);
            out.addAll(queryEpisodeStreams0(type, videoId, sp345Addresses(rest), onlyCachedList, primaryTimeoutMs,
                    otherTimeoutMs, log, early));
        }
        // Without AIOStreams the caller's own log lines stay exactly as before: this line goes to the app log only.
        emitQueryLog(sp345Count(rows) > 0 ? log : null, sp345Line(fallback ? rows : first, fallback ? 0 : rest.size(), fallback, videoId));
        return out;
    }

    private static List<String[]> queryEpisodeStreams0(final String type, final String videoId, List<String> transports,
                                              boolean onlyCachedList, final int primaryTimeoutMs,
                                              final int otherTimeoutMs, QueryLog log, Early early) {
        List<String[]> out = new ArrayList<String[]>();
        try {
            List<String> addons = mergeTransports(null, transports);
            if (addons.isEmpty()) return out;
            // Primary addon (index 0) is always queried; suppressed secondary addons are skipped.
            List<String> active = new ArrayList<String>(addons.size());
            List<String> skipped = new ArrayList<String>();
            for (int i = 0; i < addons.size(); i++) {
                String addon = addons.get(i);
                if (i > 0 && isAddonSuppressed(addon)) {
                    skipped.add(addon);
                } else {
                    active.add(addon);
                }
            }
            List<AddonQueryResult> results = new ArrayList<AddonQueryResult>(active.size());
            String earlyLine = null;
            if (active.size() == 1) {
                results.add(fetchAddonStreams(type, videoId, active.get(0), primaryTimeoutMs));
            } else if (early != null && early.on()) {
                // SP-81: reference-episode questions stop waiting for slow addons once enough is in hand.
                earlyLine = queryActiveEarly(type, videoId, active, onlyCachedList, primaryTimeoutMs,
                        otherTimeoutMs, early, results);
            } else {
                final long startMs = System.currentTimeMillis();
                java.util.concurrent.ExecutorService pool =
                        java.util.concurrent.Executors.newFixedThreadPool(active.size());
                List<java.util.concurrent.Future<AddonQueryResult>> futs =
                        new ArrayList<java.util.concurrent.Future<AddonQueryResult>>(active.size());
                try {
                    for (int i = 0; i < active.size(); i++) {
                        final String addon = active.get(i);
                        final int timeout = i == 0 ? primaryTimeoutMs : otherTimeoutMs;
                        futs.add(pool.submit(new java.util.concurrent.Callable<AddonQueryResult>() {
                            @Override
                            public AddonQueryResult call() {
                                return fetchAddonStreams(type, videoId, addon, timeout);
                            }
                        }));
                    }
                    for (int i = 0; i < active.size(); i++) {
                        String addon = active.get(i);
                        int timeout = i == 0 ? primaryTimeoutMs : otherTimeoutMs;
                        long deadline = startMs + timeout;
                        java.util.concurrent.Future<AddonQueryResult> f = futs.get(i);
                        AddonQueryResult res = null;
                        try {
                            if (f.isDone()) {
                                res = f.get();
                            } else {
                                long remain = deadline - System.currentTimeMillis();
                                if (remain > 0L) res = f.get(remain, java.util.concurrent.TimeUnit.MILLISECONDS);
                                else f.cancel(true);
                            }
                        } catch (Throwable ignored) {
                            f.cancel(true);
                        }
                        if (res == null) {
                            res = new AddonQueryResult(addon, new ArrayList<StreamRanker.Stream>(),
                                    0, 0, Math.max(0L, System.currentTimeMillis() - startMs));
                        }
                        results.add(res);
                    }
                } finally {
                    pool.shutdownNow();
                }
            }
            sp239RetrySparse(type, videoId, results, primaryTimeoutMs, otherTimeoutMs, log);
            List<StreamRanker.Stream> candidates = new ArrayList<StreamRanker.Stream>();
            java.util.Set<String> seenUrls = new java.util.HashSet<String>();
            for (int i = 0; i < results.size(); i++) {
                AddonQueryResult r = results.get(i);
                // SP-81: an addon the early rule left behind has no outcome to record.
                if (!r.left && (i > 0 || r.usable > 0)) recordAddonOutcome(r.transport, r.raw, r.usable);
                if (!r.left && r.usable > 0) recordShowBaseline(videoId, r.transport, r.usable);
                emitQueryLog(log, r.left ? queryAddonLeftLine(r.transport, videoId, r.leftWhy, r.ms)
                        : queryAddonLine(r.transport, videoId, r.raw, r.usable, r.ms));
                for (StreamRanker.Stream s : r.streams) {
                    if (seenUrls.add(s.url)) candidates.add(s);
                }
            }
            for (String s : skipped) {
                emitQueryLog(log, queryAddonSkippedLine(s, videoId));
            }
            if (earlyLine != null) emitQueryLog(log, earlyLine);
            int[] req = StreamRanker.requestOf(videoId);
            List<StreamRanker.Ranked> ranked = candidates.isEmpty() ? new ArrayList<StreamRanker.Ranked>()
                    : StreamRanker.rank(candidates, false, req[0], req[1], 0);
            for (StreamRanker.Ranked r : ranked) {
                out.add(new String[]{r.stream.url, app.tikkamasalla.stremio.oneahead.OneAheadSmallRef.sp201RowFileName(r.stream.fileName, r.stream.title),
                        (r.meta.cached && StreamRanker.backgroundUsable(r.meta, onlyCachedList)) ? "1" : "0",
                        String.valueOf(r.meta.sizeBytes)});
            }
        } catch (Throwable ignored) {
            // No candidates.
        }
        return out;
    }

    /**
     * SP-81: the early wait for reference-episode questions. Every addon is asked at once, exactly as in
     * the plain path, and keeps its own timeout; the answers are taken in the order they arrive. Once the
     * answers in hand hold {@code early.minCached} usable cached rows, the addons still missing are left
     * behind after the short or the long grace (see {@link Early}): their slot gets an empty result marked
     * {@code left} (no rows, no health record, its own log line) and their request is closed. Fills
     * {@code results} in addon order, so the merge order and the primary-addon rules of the caller are
     * unchanged, and returns the summary log line. A cancelled caller (thread interrupt) is not an early
     * cut: the missing addons are marked "interrupted", no summary line is returned, the interrupt flag
     * stays set, and a query that starts already interrupted sends nothing. Monotonic clock throughout.
     * Never throws.
     */
    private static String queryActiveEarly(final String type, final String videoId, List<String> active,
                                           boolean onlyCachedList, final int primaryTimeoutMs,
                                           final int otherTimeoutMs, Early early,
                                           List<AddonQueryResult> results) {
        final int n = active.size();
        if (Thread.currentThread().isInterrupted()) {
            for (int i = 0; i < n; i++) results.add(new AddonQueryResult(active.get(i), 0L, "interrupted"));
            return null;
        }
        final long startNs = System.nanoTime();
        final long[] deadlineNs = new long[n];
        final Abort[] aborts = new Abort[n];
        for (int i = 0; i < n; i++) {
            deadlineNs[i] = startNs + (i == 0 ? primaryTimeoutMs : otherTimeoutMs) * 1_000_000L;
            aborts[i] = new Abort();
        }
        final long graceNs = early.graceMs * 1_000_000L, longNs = early.longGraceMs * 1_000_000L;
        AddonQueryResult[] got = new AddonQueryResult[n];
        boolean[] timedOut = new boolean[n];
        long metNs = 0L, shortNs = 0L;
        boolean met = false, shortMet = false, interrupted = false;
        String cut = "none";
        // Named daemon threads, made by the default factory and not as raw threads: two existing tests
        // pin how many raw threads this file creates (NextPrepFallbackSelfTest, OneAheadAllAddonsSelfTest).
        final java.util.concurrent.ThreadFactory plain = java.util.concurrent.Executors.defaultThreadFactory();
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(n,
                new java.util.concurrent.ThreadFactory() {
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread t = plain.newThread(r);
                        t.setName(EARLY_THREAD);
                        t.setDaemon(true);
                        return t;
                    }
                });
        List<java.util.concurrent.Future<AddonQueryResult>> futs =
                new ArrayList<java.util.concurrent.Future<AddonQueryResult>>(n);
        try {
            java.util.concurrent.ExecutorCompletionService<AddonQueryResult> done =
                    new java.util.concurrent.ExecutorCompletionService<AddonQueryResult>(pool);
            for (int i = 0; i < n; i++) {
                final String addon = active.get(i);
                final int timeout = i == 0 ? primaryTimeoutMs : otherTimeoutMs;
                final Abort abort = aborts[i];
                futs.add(done.submit(new java.util.concurrent.Callable<AddonQueryResult>() {
                    @Override
                    public AddonQueryResult call() {
                        return fetchAddonStreams(type, videoId, addon, timeout, abort);
                    }
                }));
            }
            int arrived = 0;
            while (arrived < n) {
                long now = System.nanoTime();
                // Time to the next change without an answer: an addon's own deadline, or the end of a grace.
                long waitNs = Long.MAX_VALUE;
                for (int i = 0; i < n; i++) if (got[i] == null) waitNs = Math.min(waitNs, deadlineNs[i] - now);
                if (met) waitNs = Math.min(waitNs, metNs + longNs - now);
                if (shortMet) waitNs = Math.min(waitNs, shortNs + graceNs - now);
                java.util.concurrent.Future<AddonQueryResult> f;
                try {
                    f = waitNs > 0L ? done.poll(waitNs, java.util.concurrent.TimeUnit.NANOSECONDS) : done.poll();
                } catch (InterruptedException stop) {
                    Thread.currentThread().interrupt();
                    interrupted = true;
                    break;
                }
                now = System.nanoTime();
                boolean changed = false;
                if (f != null) {
                    int idx = futs.indexOf(f);
                    if (idx < 0 || got[idx] != null) continue; // this addon already timed out below
                    AddonQueryResult r = null;
                    try {
                        r = f.get();
                    } catch (Throwable ignored) {
                        // A failed addon contributes nothing.
                    }
                    got[idx] = r != null ? r : new AddonQueryResult(active.get(idx),
                            new ArrayList<StreamRanker.Stream>(), 0, 0, Math.max(0L, (now - startNs) / 1_000_000L));
                    arrived++;
                    changed = true;
                } else {
                    // Nothing arrived by the wake time: an addon past its own deadline is timed out, as in the plain path.
                    for (int i = 0; i < n; i++) {
                        if (got[i] != null || now - deadlineNs[i] < 0L) continue;
                        aborts[i].abort();
                        futs.get(i).cancel(true);
                        timedOut[i] = true;
                        got[i] = new AddonQueryResult(active.get(i), new ArrayList<StreamRanker.Stream>(),
                                0, 0, Math.max(0L, (now - startNs) / 1_000_000L));
                        arrived++;
                        changed = true;
                    }
                }
                if (changed && !shortMet) {
                    int[] hand = inHand(got, videoId, onlyCachedList, early.wanted);
                    if (!met && hand[0] >= early.minCached) {
                        met = true;
                        metNs = now;
                    }
                    // The short grace: a wanted row in hand and the playing addon (index 0) has answered
                    // (or is itself chronic-slow), OR (SP-81b) every still-pending addon was left behind
                    // on its last SP81B_SLOW_STREAK neighbour queries.
                    if (met) {
                        long wallNow = addonNowMs();
                        boolean familyReady = early.wanted != null && hand[1] > 0
                                && (got[0] != null || sp81bIsSlow(active.get(0), wallNow));
                        if (familyReady || sp81bAllPendingSlow(active, got, wallNow)) {
                            shortMet = true;
                            shortNs = now;
                        }
                    }
                }
                if (arrived >= n) break;
                boolean shortOver = shortMet && now - (shortNs + graceNs) >= 0L;
                boolean longOver = met && now - (metNs + longNs) >= 0L;
                if (shortOver || longOver) {
                    cut = shortOver ? "short" : "long";
                    break;
                }
            }
        } catch (Throwable ignored) {
            // Whatever is in hand is merged by the caller; a missing addon counts as left.
        } finally {
            pool.shutdownNow();
        }
        long totalMs = Math.max(0L, (System.nanoTime() - startNs) / 1_000_000L);
        int left = 0;
        for (int i = 0; i < n; i++) {
            if (got[i] == null) {
                aborts[i].abort(); // closes the request: its thread ends at once instead of at its timeout
                got[i] = new AddonQueryResult(active.get(i), totalMs, interrupted ? "interrupted" : "early");
                left++;
            }
            results.add(got[i]);
        }
        if (interrupted) return null; // a cancelled query is not an early cut
        long endWallMs = addonNowMs();
        long slowCutoffMs = Math.max(early.longGraceMs, 2500L);
        for (int i = 0; i < n; i++) {
            if (got[i] == null) continue;
            if (got[i].left || timedOut[i]) {
                sp81bNoteLeftEarly(active.get(i), endWallMs);
            } else if (got[i].raw > 0 || got[i].ms < slowCutoffMs) {
                sp81bNoteAnswered(active.get(i));
            }
        }
        int[] hand = inHand(got, videoId, onlyCachedList, early.wanted);
        return queryEarlyLine(videoId, hand[0], early.wanted == null ? -1 : hand[1],
                met ? Math.max(0L, (metNs - startNs) / 1_000_000L) : -1L,
                left == 0 ? "none" : "none".equals(cut) ? "error" : cut, left, totalMs);
    }

    /**
     * SP-81: what the answers in hand hold: [0] usable cached rows, counted exactly as the returned rows
     * are flagged (one ranking of the merged, de-duplicated set; cached and usable for background work),
     * [1] how many of those the caller's matcher wants. Never throws.
     */
    private static int[] inHand(AddonQueryResult[] got, String videoId, boolean onlyCachedList, RowWanted wanted) {
        int[] out = new int[2];
        try {
            List<StreamRanker.Stream> candidates = new ArrayList<StreamRanker.Stream>();
            java.util.Set<String> seenUrls = new java.util.HashSet<String>();
            for (AddonQueryResult r : got) {
                if (r == null) continue;
                for (StreamRanker.Stream s : r.streams) {
                    if (seenUrls.add(s.url)) candidates.add(s);
                }
            }
            if (candidates.isEmpty()) return out;
            int[] req = StreamRanker.requestOf(videoId);
            for (StreamRanker.Ranked r : StreamRanker.rank(candidates, false, req[0], req[1], 0)) {
                if (!r.meta.cached || !StreamRanker.backgroundUsable(r.meta, onlyCachedList)) continue;
                out[0]++;
                if (wanted == null) continue;
                try {
                    if (wanted.wanted(app.tikkamasalla.stremio.oneahead.OneAheadSmallRef.sp201RowFileName(r.stream.fileName, r.stream.title))) out[1]++;
                } catch (Throwable ignored) {
                    // A failing matcher wants nothing.
                }
            }
        } catch (Throwable ignored) {
            // Counts what was counted.
        }
        return out;
    }

    /**
     * SP-81 log line of an addon the query stopped waiting for (host only, as {@link #queryAddonLine}):
     * left=early when the rule left it behind, left=interrupted when the caller was cancelled.
     */
    public static String queryAddonLeftLine(String transport, String videoId, String why, long waitedMs) {
        return "query addon=" + shortAddon(transport)
                + " ep=" + (videoId == null ? "" : videoId)
                + " left=" + (why == null || why.isEmpty() ? "early" : why)
                + " waited_ms=" + waitedMs;
    }

    /**
     * SP-81 summary line of one early query: usable cached rows in hand at return, whether a wanted row
     * was among them (na without a matcher), when the row threshold was met (-1 = never), which grace
     * ended the wait (short, long, none), how many addons were left behind, and the total wait.
     */
    public static String queryEarlyLine(String videoId, int cached, int wanted, long metMs, String cut,
                                        int left, long ms) {
        return "sp81 refs-early ep=" + (videoId == null ? "" : videoId)
                + " cached=" + cached
                + " wanted=" + (wanted < 0 ? "na" : wanted > 0 ? "1" : "0")
                + " met_ms=" + metMs
                + " cut=" + cut
                + " left=" + left
                + " ms=" + ms;
    }

    /** SP-81: lets the caller of an addon request close it from another thread once it is left behind. */
    static final class Abort {
        private java.net.HttpURLConnection conn;
        private boolean stop;

        /** False when the request was already aborted: the caller must not start it. */
        synchronized boolean attach(java.net.HttpURLConnection c) {
            if (stop) return false;
            conn = c;
            return true;
        }

        void abort() {
            java.net.HttpURLConnection c;
            synchronized (this) {
                stop = true;
                c = conn;
            }
            if (c != null) {
                try {
                    c.disconnect();
                } catch (Throwable ignored) {
                    // Already closed.
                }
            }
        }
    }

    private static AddonQueryResult fetchAddonStreams(String type, String videoId, String transport, int timeoutMs) {
        return fetchAddonStreams(type, videoId, transport, timeoutMs, null);
    }

    /** As above; {@code abort} (may be null) lets the early query close the request when it is left behind. */
    private static AddonQueryResult fetchAddonStreams(String type, String videoId, String transport, int timeoutMs,
                                                      Abort abort) {
        long t0 = System.currentTimeMillis();
        List<StreamRanker.Stream> streams = new ArrayList<StreamRanker.Stream>();
        int raw = 0;
        try {
            String url = NextPrepCore.streamRequestUrl(transport, type, videoId);
            if (url.length() > 0) {
                String body = get(url, timeoutMs, abort);
                if (body != null) {
                    raw = rawStreamCount(body);
                    for (NextPrepCore.Cand c : NextPrepCore.parseStreams(body)) {
                        if (c.url == null || c.url.length() == 0) continue;
                        if (c.name.contains("⚠") || c.name.contains("⛔")
                                || c.title.contains("⚠") || c.title.contains("⛔")) continue;
                        streams.add(new StreamRanker.Stream(c.name, c.title, c.url, "", c.fileName));
                    }
                }
            }
        } catch (Throwable ignored) {
            // Failed addon contributes nothing.
        }
        return new AddonQueryResult(transport, streams, raw, streams.size(),
                Math.max(0L, System.currentTimeMillis() - t0));
    }

    private static int rawStreamCount(String body) {
        if (body == null || body.length() == 0) return 0;
        try {
            org.json.JSONArray streams = new org.json.JSONObject(body).optJSONArray("streams");
            return streams == null ? 0 : streams.length();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void emitQueryLog(QueryLog log, String line) {
        if (log != null) {
            try { log.log(line); } catch (Throwable ignored) { }
            return;
        }
        try { Log.i(TAG, line); } catch (Throwable ignored) { }
    }

    private static final Map<String, String> followsId = new ConcurrentHashMap<String, String>();

    /** The current episode is ending on its own (EOF, external binge): its prepared next may start. */
    public static void expectNextAfter(String finishedVideoId) {
        try {
            String next = finishedVideoId == null ? null : followsId.get(finishedVideoId);
            if (next != null && next.length() > 0) expectNext(next);
        } catch (Throwable ignored) {
            // Today's path.
        }
    }

    /**
     * An external player started this video: it reports no progress, so the preparation runs once a short
     * while into it (still one request per addon) while the stock player screen behind it holds the context.
     */
    public static void onExternalLaunch(final Context ctx, final String videoId, final Object classicPlayerFragment) {
        try {
            if (ctx == null || videoId == null || videoId.length() == 0 || !enabled(ctx)) return;
            // Compose: the launch unloads the core player, so read its context now, while it
            // still names this video; the delayed run below prefers a fresh read and falls
            // back to this capture (an empty next id fails soft in prepareFrom, as today).
            final String[] early = classicPlayerFragment != null ? playerContext(classicPlayerFragment)
                    : videoId.equals(PortHooks.streamId()) ? playerContext(null) : null;
            final java.lang.ref.WeakReference<Object> frag = new java.lang.ref.WeakReference<Object>(classicPlayerFragment);
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        Object f = frag.get();
                        String[] c = null;
                        if (f != null || videoId.equals(PortHooks.streamId())) c = playerContext(f);
                        if ((c == null || c[0] == null || c[0].length() == 0) && early != null) {
                            // A different video is loaded now: that launch is over.
                            if (PortHooks.isLoaded() && PortHooks.streamId().length() > 0
                                    && !videoId.equals(PortHooks.streamId())) return;
                            c = early;
                        }
                        if (c == null) return;
                        if ((c[0] == null || c[0].length() == 0) && (IntroSkipPrefs.isOneAheadEnabled(ctx) || IntroSkipPrefs.isBorrowEnabled(ctx))) {
                            // Neither read named the next episode (not known yet at launch, state gone since): ask the meta.
                            final String[] noNext = c;
                            Thread ask = new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        String next = OneAheadTrigger.nextEpisodeId(noNext[1], NextPrepCore.metaIdOf(videoId), noNext[4], videoId);
                                        Log.i("OneAhead", "ext next from meta: " + (next.length() > 0));
                                        if (next.length() == 0) return;
                                        noNext[0] = next;
                                        new android.os.Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                                            @Override public void run() { startExternal(ctx, videoId, noNext); }
                                        });
                                    } catch (Throwable ignored) {
                                        // Today's path: nothing prepared.
                                    }
                                }
                            }, "NextPrepExtNext");
                            ask.setDaemon(true);
                            ask.start();
                            return;
                        }
                        startExternal(ctx, videoId, c);
                    } catch (Throwable ignored) {
                        // Today's path.
                    }
                }
            }, EXTERNAL_DELAY_MS);
        } catch (Throwable ignored) {
            // Today's path.
        }
    }

    private static void startExternal(final Context ctx, final String videoId, final String[] c) {
        try {
            Log.i(TAG, "external player: preparing after " + videoId);
            prepareFrom(ctx, videoId, c, true);
            // Real next-episode lookup first (never a blind "unknown"): the
            // journal of the episode playing in Vimu holds its duration by now.
            // No length or no id: the one-ahead run does not start at all.
            if (!IntroSkipPrefs.isOneAheadEnabled(ctx) && !IntroSkipPrefs.isBorrowEnabled(ctx)) return;
            final String[] ctxNext = c;
            Thread lookup = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        long len = app.tikkamasalla.stremio.progress.ExternalProgress
                                .vimuJournalDurationSec(ctx, videoId);
                        String metaId = NextPrepCore.metaIdOf(ctxNext[0]);
                        if (!app.tikkamasalla.stremio.oneahead.OneAheadGate.externalStarts(
                                ctxNext[0], metaId, len)) {
                            Log.i("OneAhead", "ext start refused: " + (ctxNext[0] == null || ctxNext[0].length() == 0
                                    ? "no-next-id" : len <= 0 ? "no-length" : "no-meta-id") + " len=" + len);
                            return;
                        }
                        int[] req = StreamRanker.requestOf(ctxNext[0]);
                        Log.i("OneAhead", "ext lookup: next=" + ctxNext[0] + " len=" + len);
                        IntroSkipBridge.prefetchSkips(ctx, metaId, ctxNext[2],
                                req[0], req[1], len, ctxNext[0], videoId, "");
                    } catch (Throwable t) {
                        Log.i("OneAhead", "ext lookup failed " + t.getClass().getSimpleName());
                    }
                }
            }, "NextPrepExtLookup");
            lookup.setDaemon(true);
            lookup.start();
        } catch (Throwable ignored) {
            // Today's path.
        }
    }

    static final long EXTERNAL_DELAY_MS = 90000L;

    private static Object viewModelOf(Object frag) {
        for (Class<?> c = frag.getClass(); c != null; c = c.getSuperclass()) {
            try {
                java.lang.reflect.Method getter = c.getDeclaredMethod("getViewModel");
                getter.setAccessible(true);
                Object vm = getter.invoke(frag);
                if (vm != null) return vm;
            } catch (Throwable ignored) {
                // Delegate or superclass.
            }
            try {
                java.lang.reflect.Field delegate = c.getDeclaredField("viewModel$delegate");
                delegate.setAccessible(true);
                Object vm = call(delegate.get(frag), "getValue");
                if (vm != null) return vm;
            } catch (Throwable ignored) {
                // Superclass.
            }
        }
        return null;
    }

    private static android.os.Bundle argumentsOf(Object frag) {
        for (java.lang.reflect.Method m : frag.getClass().getMethods()) {
            try {
                if (m.getParameterTypes().length == 0 && m.getReturnType() == android.os.Bundle.class) {
                    Object b = m.invoke(frag);
                    if (b instanceof android.os.Bundle && ((android.os.Bundle) b).containsKey("streamData")) {
                        return (android.os.Bundle) b;
                    }
                }
            } catch (Throwable ignored) {
                // Next getter.
            }
        }
        return null;
    }

    private static Object call(Object target, String name) {
        try {
            if (target == null) return null;
            java.lang.reflect.Method m = target.getClass().getMethod(name);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    // ---- use ----------------------------------------------------------------------------------

    /** A Next (pill, end of file, binge) is opening this episode's streams page. */
    public static void expectNext(String videoId) {
        expectedId = videoId == null ? "" : videoId;
        expectedAt = System.currentTimeMillis();
    }

    /**
     * This video is playing. When it is the expected next, the stock binge reached it without
     * the streams page (straight into the player): the expectation is spent, so a later Back
     * to its streams page can never start the prepared link.
     */
    static void notePlaying(String videoId) {
        if (videoId != null && videoId.equals(expectedId)) clearExpectation();
        // Every poll, any setting: a different show playing cancels a stale one-ahead job.
        try {
            app.tikkamasalla.stremio.oneahead.OneAheadTrigger.notePlayingVid(videoId);
        } catch (Throwable ignored) {
            // The cancel hook is optional.
        }
    }

    /** A genuine navigation (episode list): no prepared start until the next Next. */
    public static void clearExpectation() {
        expectedId = "";
        expectedAt = 0L;
    }

    /** The prepared stream of the expected next episode, or "" (then today's page and auto-pick run). Consumed. */
    static synchronized String takeLink(Context ctx, String requestedId) {
        try {
            Prepared p = prepared;
            long now = System.currentTimeMillis();
            boolean expected = requestedId != null && requestedId.equals(expectedId) && now - expectedAt <= EXPECT_MS;
            // One shot: the page the Next opened gets this single chance; any later visit (Back) gets none.
            if (expected) clearExpectation();
            int decision = NextPrepCore.useDecision(IntroSkipPrefs.isPrepareNextEnabled(ctx),
                    IntroSkipPrefs.isAutoPickEnabled(ctx), IntroSkipPrefs.isShowListEnabled(ctx),
                    p != null && p.link.length() > 0, p == null ? "" : p.videoId, requestedId,
                    p == null ? -1L : now - p.at, expected);
            if (decision != 0) return "";
            int offered = offerCopies(p); // SP-347c: before the link goes out (the prepared entry is cleared below)
            Log.i(TAG, "sp347c prepared copies offered=" + offered + " vid=" + requestedId);
            if (prepared == p) prepared = null; // keep a newer preparation written meanwhile
            clearExpectation();
            launchedId = requestedId;
            abandonedId = "";
            launchedAt = now;
            launchedReady = false;
            pausedMs = pollAt = 0L;
            watchedAttachAt = abandonedAttachAt = 0L;
            fallbackIdx = 0;
            Log.i(TAG, "use " + requestedId + " -> " + p.desc + " (" + ((now - p.at) / 1000L) + " s old)");
            PlaybackDiary.ev(ctx, "next.use", "vid", requestedId, "age_s", (now - p.at) / 1000L, "why", p.reason);
            return p.link;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Player link for one ranked candidate from this pass's origin map; "" when it cannot be built. */
    static String linkFor(StreamRanker.Ranked r, String[] src, String metaTransport, String type,
                                  String metaId, String videoId) {
        if (r == null || r.stream == null || r.stream.url == null || r.stream.url.length() == 0
                || src == null || src.length < 2 || src[0] == null || src[1] == null) {
            return "";
        }
        String link = "";
        for (int i = 0; i < 2 && link.length() == 0; i++) {
            String data = NextPrepCore.encodeStreamData(src[0], i == 1);
            Boolean ok = coreDecodes(data);
            if (ok == null || ok) {
                link = NextPrepCore.playerLink(data, src[1], metaTransport, type, metaId, videoId);
            }
            if (ok == null) break;
        }
        return link;
    }

    /**
     * The next ranked candidate's player link after the launched one failed to start: same ranking pass
     * (no second addon request), resolved lazily here, each candidate tried once. The only caller is the
     * WATCH_ABANDON branch, which passes the just-abandoned id; the id is consumed one-shot, so a second
     * poll from the dying player cannot burn another candidate. Never writes prepared (a stale fallback
     * link must not survive for a later Back+reopen to pick up); only clears a same-video entry. Returns ""
     * when there is nothing left to try — the caller then runs exactly today's behaviour. One diary + log
     * line per fallback, carrying the word prep-fallback, the candidate index and the reason.
     */
    static synchronized String fallbackLink(Context ctx, String videoId, String reason) {
        try {
            if (ctx == null || !enabled(ctx) || videoId == null || !videoId.equals(abandonedId)) return "";
            abandonedId = ""; // one shot per failed candidate: a late second poll finds nothing to consume
            AltSet a = altSet;
            if (a == null || !videoId.equals(a.videoId) || a.ranked == null) return "";
            String why = reason == null || reason.length() == 0 ? "no frame" : reason;
            int failed = fallbackIdx;
            for (;;) {
                int next = NextPrepCore.fallbackNext(failed, a.ranked.size());
                if (next < 0 || next >= a.ranked.size()) {
                    launchedId = "";
                    watchedAttachAt = 0L;
                    return "";
                }
                failed = next; // tried once: an unusable candidate counts as its attempt, never retried
                StreamRanker.Ranked r = a.ranked.get(next);
                // A known not-cached row is never started for background recovery (under either
                // setting); with the setting off only known cached rows are. It still counts as tried.
                if (!StreamRanker.backgroundUsable(r.meta, IntroSkipPrefs.isOnlyCachedList(ctx))) continue;
                String[] src = null;
                try {
                    src = a.origin.get(r.stream);
                } catch (Throwable ignored) {
                    // Unusable entry.
                }
                String transport = src != null && src.length > 1 && src[1] != null ? src[1] : "";
                String link = linkFor(r, src, a.metaTransport, a.type, a.metaId, videoId);
                if (link.length() == 0) continue;
                if (altSet == a) {
                    fallbackIdx = next; // same pass still current: a newer preparation keeps its own index
                }
                // Never overwrite a newer episode's prepared link, and never leave a fallback link in
                // prepared for takeLink: the fallback launches directly, it is not a new preparation.
                Prepared curPrep = prepared;
                if (curPrep != null && videoId.equals(curPrep.videoId)) {
                    prepared = null;
                }
                launchedId = videoId;
                launchedAt = System.currentTimeMillis();
                launchedReady = false;
                pausedMs = pollAt = 0L;
                abandonedAttachAt = watchedAttachAt; // the replaced session is dead: ignore its late polls
                watchedAttachAt = 0L; // the next player to attach claims this launch
                try {
                    OneAheadTrigger.onPrepared(ctx, videoId, a.type, a.metaId, r.stream.url, r.stream.fileName,
                            transport, a.metaTransport, r.meta.cached, r.meta.sizeBytes, a.external);
                } catch (Throwable ignored) {
                    // Skip lookup is optional.
                }
                String note = "prep-fallback idx=" + next + " vid=" + videoId + " why=" + why;
                Log.i(TAG, note);
                PlaybackDiary.ev(ctx, "next.prep-fallback", "vid", videoId, "idx", next, "why", why);
                return link;
            }
        } catch (Throwable ignored) {
            return "";
        }
    }

    static final int WATCH_NONE = 0, WATCH_READY = 1, WATCH_ABANDON = 2, WATCH_CANCELLED = 3;
    /** One poll of the session playing curVideoId ("" while unknown): ready, timed out, or cancelled
     *  because a different video is playing (watchdog ends). An unknown id changes nothing. */
    static synchronized int watchPoll(String curVideoId, boolean readyPlaying, boolean playerError, boolean userActed) {
        return watchPoll(curVideoId, readyPlaying, playerError, userActed, false);
    }
    static synchronized int watchPoll(String curVideoId, boolean readyPlaying, boolean playerError, boolean userActed,
                                      boolean paused) {
        return watchPoll(curVideoId, readyPlaying, playerError, userActed, paused, 0L);
    }
    /**
     * Same poll with the calling player session's attach token: the first session to poll claims the
     * launch; a different session polling a claimed launch means the viewer left (Back) and opened a new
     * player manually, so remaining fallbacks for this episode are cancelled. A replaced session's late
     * polls (attachedAt == abandonedAttachAt) are ignored and change nothing.
     */
    static synchronized int watchPoll(String curVideoId, boolean readyPlaying, boolean playerError, boolean userActed,
                                      boolean paused, long attachedAt) {
        String watch = pendingLaunch();
        if (watch.length() == 0) return WATCH_NONE;
        if (attachedAt > 0L) {
            if (abandonedAttachAt != 0L && attachedAt == abandonedAttachAt) {
                return WATCH_NONE; // dying session of a replaced candidate: never double-fire
            }
            if (watchedAttachAt == 0L) {
                watchedAttachAt = attachedAt; // first player session claims this launch
            } else if (watchedAttachAt != attachedAt) {
                launchedId = "";
                launchedReady = false;
                watchedAttachAt = 0L;
                return WATCH_CANCELLED; // viewer acted: new session, fallbacks for this episode end here
            }
        }
        if (!watch.equals(curVideoId)) {
            if (curVideoId == null || curVideoId.length() == 0) return WATCH_NONE;
            launchedId = "";
            launchedReady = false;
            watchedAttachAt = 0L;
            return WATCH_CANCELLED;
        }
        if (readyPlaying) {
            noteReady(watch);
            return WATCH_READY;
        }
        return shouldAbandon(watch, playerError, userActed, paused, attachedAt) ? WATCH_ABANDON : WATCH_NONE;
    }
    /** The player reached its first ready state for this video. */
    static synchronized void noteReady(String videoId) {
        if (videoId != null && videoId.equals(launchedId)) launchedReady = true;
    }

    /**
     * True once when a prepared start for this video has not produced a frame in time (or the player
     * reported an error); the caller then leaves the player and the watchdog ends. A start the viewer
     * has paused (paused = playWhenReady false) is never closed, and its paused time does not count.
     * The winner gets 25 s, each fallback candidate 15 s; holds apply to every candidate.
     */
    static synchronized boolean shouldAbandon(String videoId, boolean playerError, boolean userActed) {
        return shouldAbandon(videoId, playerError, userActed, false);
    }
    static synchronized boolean shouldAbandon(String videoId, boolean playerError, boolean userActed, boolean paused) {
        return shouldAbandon(videoId, playerError, userActed, paused, 0L);
    }
    static synchronized boolean shouldAbandon(String videoId, boolean playerError, boolean userActed, boolean paused,
                                              long attachedAt) {
        try {
            if (videoId == null || videoId.length() == 0 || !videoId.equals(launchedId)) return false;
            if (attachedAt > 0L && abandonedAttachAt != 0L && attachedAt == abandonedAttachAt) return false;
            long nowMs = System.currentTimeMillis();
            pausedMs = NextPrepCore.pausedHold(pausedMs, pollAt, nowMs, paused);
            pollAt = nowMs;
            if (paused) return false;
            long since = nowMs - launchedAt;
            if (launchedReady || userActed || since > 60000L) {
                if (launchedReady || userActed) {
                    launchedId = "";
                    watchedAttachAt = 0L;
                }
                return false;
            }
            // A frame-rate hold on the loading screen is not a slow start: it does not count here.
            long budget = NextPrepCore.budgetFor(fallbackIdx);
            if (!NextPrepCore.shouldAbandon(since, FrameRateSwitch.holdMs() + pausedMs, false, playerError, false, budget)) return false;
            abandonedId = launchedId;
            if (attachedAt > 0L) abandonedAttachAt = attachedAt;
            launchedId = "";
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Video id of a prepared start still waiting for its first frame, "" when none; launchedAt() is its start. */
    static synchronized String pendingLaunch() {
        return launchedReady ? "" : launchedId;
    }

    static synchronized long launchedAt() {
        return launchedAt;
    }

    /** True while a prepared start for this video waits for its first frame. */
    static synchronized boolean watching(String videoId) {
        return videoId != null && videoId.length() > 0 && videoId.equals(launchedId) && !launchedReady;
    }

    /** Every remembered add-on set of this app run (and the saved one). */
    static List<Addons> knownAddons() {
        return new ArrayList<Addons>(ADDONS.values());
    }

    static Addons addonsOf(String metaId) {
        return metaId == null ? null : ADDONS.get(metaId);
    }

    /** Forgets everything (tests). */
    static synchronized void reset() {
        ADDONS.clear();
        savedAddonsLast = "";
        ADDON_HEALTH.clear();
        synchronized (SP81B_LEFT_STREAK) { SP81B_LEFT_STREAK.clear(); }
        sAddonClockOverrideMs = -1L;
        synchronized (SP239_SHOW_BASELINE) {
            SP239_SHOW_BASELINE.clear();
        }
        sSp239RetryPauseMs = -1L;
        sDeps = REAL_DEPS;
        synchronized (GROUP_SECS) {
            GROUP_SECS.clear();
            GROUP_MISS_AT.clear();
        }
        prepared = null;
        altSet = null;
        fallbackIdx = 0;
        inflight = expectedId = launchedId = abandonedId = "";
        expectedAt = launchedAt = 0L;
        launchedReady = false;
        pausedMs = pollAt = 0L;
        watchedAttachAt = abandonedAttachAt = 0L;
    }

    /** Test hook: a live watchdog for videoId launched at launchedAtMs, claimed by watchedToken (0 = unclaimed). */
    static synchronized void setWatchForTest(String videoId, long launchedAtMs, long watchedToken, int idx) {
        setWatchForTest(videoId, launchedAtMs, watchedToken, 0L, idx);
    }

    /** Test hook with the replaced session token: polls from abandonedToken are ignored, like a dead player's. */
    static synchronized void setWatchForTest(String videoId, long launchedAtMs, long watchedToken,
                                             long abandonedToken, int idx) {
        launchedId = videoId == null ? "" : videoId;
        launchedAt = launchedAtMs;
        launchedReady = false;
        pausedMs = pollAt = 0L;
        watchedAttachAt = watchedToken;
        abandonedAttachAt = abandonedToken;
        abandonedId = "";
        fallbackIdx = idx;
    }

    /**
     * SP-347c: a prepared start (the roll-over) never reaches the stream pick, which offers the head start the episode's
     * other copies (OneAheadTrigger.onStreamPick): the same rows from this preparation's list, which SP-345 already asked
     * of AIOStreams first plus the playing stream's add-on. TV 12-19 Alchemy of Souls S1E3: 'stand-in plan offered=0' on an
     * 8.7 GB file. The number of rows offered (0 = nothing, the earlier offer is left as it was).
     */
    static int offerCopies(Prepared p) {
        try { // (review 1) never costs the prepared link
            if (p == null || p.streamUrl == null || p.streamUrl.length() == 0) return 0;
            List<String[]> rows = proxyCandidates(p.videoId, p.streamUrl);
            if (rows.isEmpty()) return 0;
            app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.offerCopies(p.streamUrl, rows);
            return rows.size();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * SP-347e: a start that reached the player with no stream pick (the app's own play-next from the player, Continue
     * Watching) offers the head start the copies this class already holds for the episode (the SP-345 list of its
     * preparation), once: nothing when a pick already offered for this stream or nothing is held. No lookup. TV 12-18
     * 22:26 American Horror Story S3E2: player to player, 'stand-in plan offered=0' on a 9.75 GB file. Rows offered.
     */
    static int offerHeldCopies(String videoId, String playUrl) {
        try {
            if (videoId == null || videoId.isEmpty() || playUrl == null || playUrl.isEmpty()
                    || app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.offeredFor(playUrl)) return 0;
            List<String[]> rows = proxyCandidates(videoId, playUrl);
            if (rows.isEmpty()) return 0;
            app.tikkamasalla.stremio.oneahead.ThemeLivePrelisten.offerCopies(playUrl, rows);
            try {
                Log.i(TAG, "sp347e held copies offered=" + rows.size() + " vid=" + videoId);
            } catch (Throwable ignored) {
                // the offer stands without the log line
            }
            return rows.size();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Test hook: a prepared link without the network. */
    static void setPreparedForTest(String videoId, String link) {
        prepared = new Prepared(videoId, link, "test", "test", System.currentTimeMillis());
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    /** Short addon tag for the log (host only, never a key): "torrentio.strem.fun" from a transport URL. */
    public static String shortAddon(String transportUrl) {
        try {
            String base = NextPrepCore.addonBase(transportUrl);
            int at = base.indexOf("://");
            String host = at >= 0 ? base.substring(at + 3) : base;
            int slash = host.indexOf('/');
            if (slash >= 0) host = host.substring(0, slash);
            int query = host.indexOf('?');
            if (query >= 0) host = host.substring(0, query);
            int hash = host.indexOf('#');
            if (hash >= 0) host = host.substring(0, hash);
            int userInfo = host.lastIndexOf('@');
            if (userInfo >= 0) host = host.substring(userInfo + 1);
            return host.length() == 0 ? "?" : host;
        } catch (Throwable ignored) {
            return "?";
        }
    }
}
