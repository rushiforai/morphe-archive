package app.tikkamasalla.stremio.introskip;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ALT-1: copies of an episode that are listed under the show's OTHER catalogue identity. Stremio's catalogue lists some
 * anime twice (Steel Ball Run S1 = JoJo's Bizarre Adventure S6); an add-on asked for one never returns files named for
 * the other (TV 12-22: the viewer's own 2160p "JoJos Bizarre Adventure - S06E02" files were not offered for tt38268282:1:2).
 * One extra round of requests per episode, only for the episodes in {@link AnimeTwinData}: the preferred add-ons (SP-345)
 * and always the one that lists the viewer's own debrid files. A row is used only when its file name says exactly the
 * twin's title, season and episode; it then gets the asked identity's name, so the ranking, the title and episode gates
 * and the background copies treat it as any other copy of the episode. A wrong episode is worse than a lower resolution:
 * a row in doubt is left out and counted in the log line.
 */
final class TwinLookup {
    private TwinLookup() {}

    private static final String TAG = "NextPrep";
    /** ALT-2: DebridSearch needs 8.5 s in the median and 12.4 s at the 90th percentile (recorder 12-21/22); 10 s cut it off twice. */
    static final int ADDON_TIMEOUT_MS = 20000;
    /** Longest a pick that is otherwise ready waits for the twin rows; a preparation has nobody waiting. */
    static final long PICK_WAIT_MS = 4000L, PREP_WAIT_MS = 21000L;
    /** The rows are reused this long (the screen's lookup serves the pick; a file cached meanwhile shows up soon). */
    static final long KEEP_MS = 5L * 60L * 1000L;
    /** ALT-2: a lookup in which an add-on did not answer is not kept that long: asked again, at most this often. */
    static final long RETRY_MS = 30L * 1000L;
    /** ALT-2: the early lookup of a focused episode starts only while fewer lookups than this are running. */
    static final int AHEAD_MAX = 2;

    /** One episode under both identities. */
    static final class Twin {
        final String vid, twinVid, name, twinName;
        final int season, episode, twinSeason, twinEpisode;
        /** First year of either listing: the only years a file name may carry. */
        final int year, twinYear;
        /** The twin is the main listing: its bare title with its season number says which episode it is. */
        final boolean twinIsMain;
        /** The asked (second) listing has a season with the twin's number too: a name with both titles says nothing sure. */
        final boolean askedHasTwinSeason;

        Twin(String vid, String name, int season, int episode, String twinId, String twinName,
             int twinSeason, int twinEpisode, boolean twinIsMain, boolean askedHasTwinSeason, int year, int twinYear) {
            this.vid = vid; this.name = name; this.season = season; this.episode = episode;
            this.twinVid = twinId + ":" + twinSeason + ":" + twinEpisode;
            this.twinName = twinName; this.twinSeason = twinSeason; this.twinEpisode = twinEpisode; this.twinIsMain = twinIsMain;
            this.askedHasTwinSeason = askedHasTwinSeason; this.year = year; this.twinYear = twinYear;
        }
    }

    /** The episode's other identity, or null (nearly every episode). Pure. */
    static Twin of(String videoId) {
        try {
            String[] v = videoId == null ? new String[0] : videoId.split(":");
            if (v.length != 3 || !v[0].startsWith("tt")) return null;
            int s = Integer.parseInt(v[1]), e = Integer.parseInt(v[2]);
            for (String row : AnimeTwinData.ROWS) {
                if (!row.contains(v[0])) continue;
                String[] r = row.split("\\|");
                int rs = Integer.parseInt(r[2]), a = Integer.parseInt(r[3]), b = Integer.parseInt(r[4]);
                int ms = Integer.parseInt(r[7]), d = Integer.parseInt(r[8]), y = Integer.parseInt(r[9]), my = Integer.parseInt(r[10]);
                if (v[0].equals(r[0]) && s == rs && e >= a && e <= b)
                    return new Twin(videoId, r[1], s, e, r[5], r[6], ms, e + d, true, hasSeason(r[0], r[5], ms), y, my);
                if (v[0].equals(r[5]) && s == ms && e - d >= a && e - d <= b)
                    return new Twin(videoId, r[6], s, e, r[0], r[1], rs, e - d, false, false, my, y);
            }
        } catch (Throwable ignored) {
            // not an episode id
        }
        return null;
    }

    private static boolean hasSeason(String second, String main, int season) {
        for (String row : AnimeTwinData.ROWS) {
            String[] r = row.split("\\|");
            if (r[0].equals(second) && r[5].equals(main) && Integer.parseInt(r[2]) == season) return true;
        }
        return false;
    }

    /** An accepted row: the add-on's own row and the parts of its release name around the identity. */
    static final class Row {
        final NextPrepCore.Cand cand;
        final String transport, addon, lead, tail;
        volatile String link = "";

        Row(NextPrepCore.Cand cand, String addon, String transport, String lead, String tail) {
            this.cand = cand; this.addon = addon; this.transport = transport; this.lead = lead; this.tail = tail;
        }
    }

    private static final Map<StreamRanker.Stream, Row> ROWS = Collections.synchronizedMap(
            new java.util.WeakHashMap<StreamRanker.Stream, Row>());

    // ---- which rows are the twin episode -------------------------------------------------------

    private static final Pattern MARK = Pattern.compile("(?i)(?<![a-z0-9])S0*(\\d{1,2})[\\s._-]{0,3}E0*(\\d{1,4})(?:v\\d)?(?![a-z0-9])"
            + "(?![\\s._~+&,-]{0,3}(?:(?:S\\d{1,2}[\\s._-]{0,3})?EP?)?\\d{1,3}(?![a-z0-9]))"); // not "E02.5" (a recap), "E02-03" or "S06E02 - S06E03"
    /** Words of a file that is not the plain episode; a title that happens to hold one is only left out. */
    private static final Pattern NOT_PLAIN = Pattern.compile("(?i)(?<![a-z0-9])(?:(?:recap|special|omake|preview|trailer|teaser|sample|clip|compilation|cut)s?|sp\\d*|ova\\d*|oad\\d*|"
            + "nc(?:op|ed)\\d*|creditless|commentary|summary|digest|bonus|extras?|extended|uncut|unrated|redux)(?![a-z0-9])");
    private static final Pattern LEAD = Pattern.compile("^\\s*((?:\\[[^\\]]*\\]\\s*)*)(.*)$", Pattern.DOTALL);

    /** "" = the row is this twin's episode by name ({@code out} gets lead and tail of the release name); else the reason. Pure. */
    static String refuse(Twin t, NextPrepCore.Cand c, String[] out) {
        if (c.url == null || c.url.length() == 0) return "no-link";
        StreamRanker.Stream own0 = new StreamRanker.Stream(c.name, c.title, c.url, "", c.fileName);
        if (StreamRanker.cacheStateOf(own0) != StreamRanker.KNOWN_CACHED) return "not-cached";
        // The usual checks, asked for the twin: warning cards, bad sources, episode. The title is checked below, more strictly
        // than the usual rule, and by the usual rule again under the asked name (the caller's ranking).
        List<StreamRanker.Ranked> r = StreamRanker.rank(Collections.singletonList(own0), false, t.twinSeason, t.twinEpisode);
        if (r.isEmpty()) {
            StreamRanker.Seen seen = r instanceof StreamRanker.NoneRanked ? ((StreamRanker.NoneRanked) r).seen : null;
            return seen == null || seen.dropped.isEmpty() ? "rank" : seen.dropped.get(0).reason;
        }
        // And the name itself: exactly "<title> SxxEyy" in the file name; only a row that gives none is read by its title lines.
        String text = "";
        Matcher m = null;
        for (String line : (c.fileName.length() > 0 ? c.fileName.substring(c.fileName.lastIndexOf('/') + 1) : c.title).split("\\r?\\n")) {
            Matcher k = MARK.matcher(line);
            if (!k.find()) continue;
            text = line;
            m = k;
            break;
        }
        if (m == null) return "no-number";
        if (NOT_PLAIN.matcher(c.fileName + "\n" + c.title).find()) return "special-or-cut";
        int s = Integer.parseInt(m.group(1)), e = Integer.parseInt(m.group(2));
        if (s != t.twinSeason || e != t.twinEpisode) return "episode";
        Matcher l = LEAD.matcher(text.substring(0, m.start()));
        if (!l.matches()) return "title";
        List<String> head = words(l.group(2)), own = words(t.twinName), asked = words(t.name);
        if (head.size() < own.size() || !head.subList(0, own.size()).equals(own)) return "title";
        List<String> more = new ArrayList<String>(asked); // "JoJos Bizarre Adventure Steel Ball Run": the asked title's own words, all of them
        more.removeAll(own);
        List<String> rest = new ArrayList<String>(head.subList(own.size(), head.size()));
        if (rest.containsAll(more)) for (String w : more) rest.remove(w);
        for (String w : rest) {
            int y = w.matches("(?:19|20)\\d\\d") ? Integer.parseInt(w) : 0;
            if (Math.abs(y - t.year) > 1 && Math.abs(y - t.twinYear) > 1) return "title"; // another show, part or remake
        }
        // "Durarara!!x2 S02E01" is x2's second season for one listing and its first episode for the other.
        boolean bare = t.twinIsMain && head.size() == own.size();
        if (!bare && (s == t.season || t.askedHasTwinSeason) && (s != t.season || e != t.episode)) return "ambiguous";
        out[0] = l.group(1);
        out[1] = text.substring(m.end());
        return "";
    }

    private static List<String> words(String s) {
        List<String> out = new ArrayList<String>();
        for (String w : StreamRanker.normalizeTitle(s).split(" ")) if (w.length() > 0) out.add(w);
        return out;
    }

    /** The row under the asked identity: "[group] <asked title> S01E02 <rest of the release name>". */
    static StreamRanker.Stream rename(Twin t, Row w, String metaName) {
        String head = w.lead + (metaName == null || metaName.trim().length() == 0 ? t.name : metaName)
                + String.format(java.util.Locale.ROOT, " S%02dE%02d", t.season, t.episode) + w.tail;
        StringBuilder title = new StringBuilder(head);
        for (String line : w.cand.title.split("\\r?\\n")) {
            // Size, languages and a pack's quality words stay; the twin's title and season go, a line with an episode whole.
            line = line.replaceFirst("(?i)^.*(?<![a-z0-9])(?:S|Season\\W?)\\d{1,2}(?![a-z0-9])", "");
            if (!line.matches("(?i).*(?<![a-z])(?:S\\d{1,2}[\\s._-]*)?E(?:p|pisode)?\\W?\\d.*") && !words(line).containsAll(words(t.twinName)))
                title.append('\n').append(line);
        }
        StreamRanker.Stream s = new StreamRanker.Stream(w.cand.name + " (other listing)", title.toString(), w.cand.url, w.addon,
                w.cand.fileName.length() > 0 ? head : "");
        ROWS.put(s, w);
        return s;
    }

    // ---- the lookup ----------------------------------------------------------------------------

    /** One lookup: done once its add-ons answered or timed out. */
    static final class Job {
        final Twin twin;
        final long at = System.currentTimeMillis();
        final CountDownLatch done = new CountDownLatch(1);
        final List<Row> rows = new ArrayList<Row>(); // written before done
        final Map<String, Integer> why = new LinkedHashMap<String, Integer>();
        int raw;
        /** End of the wait of a pick, and of a preparation (nanoTime in ms: a clock set by the network does not move it). */
        final long[] waitUntil = new long[2];
        String logged = "";
        /** ALT-2: per add-on address what came back: "36/1520ms", "no-answer(SocketTimeoutException)/20003ms", "pending". */
        final Map<String, String> asked = new LinkedHashMap<String, String>();
        int silent;
        /** ALT-2: a pick has been ranked and its wait is over: a later answer changes nothing. */
        volatile boolean pickRanked;

        Job(Twin twin) { this.twin = twin; }

        boolean running() { return done.getCount() > 0; }

        /** Still good for this episode: its rows are fresh, and no add-on is missing from them for longer than {@link #RETRY_MS}. */
        synchronized boolean usable(long now) {
            return now - at < (silent > 0 && !running() ? RETRY_MS : KEEP_MS);
        }

        synchronized void answered(String addon, String how, boolean answer) {
            asked.put(addon, how);
            if (!answer) silent++;
        }

        synchronized String addons() {
            StringBuilder b = new StringBuilder();
            for (Map.Entry<String, String> x : asked.entrySet())
                b.append(b.length() == 0 ? "" : ",").append(NextPrep.shortAddon(x.getKey())).append(':').append(x.getValue());
            return b.length() == 0 ? "none-known" : b.toString();
        }

        synchronized void refused(String reason) {
            Integer n = why.get(reason);
            why.put(reason, n == null ? 1 : n + 1);
        }

        synchronized void log(boolean picked) {
            int k = 0;
            StringBuilder w = new StringBuilder(running() ? "late" : asked.isEmpty() ? "no-addon-known" : "");
            if (silent > 0) w.append(w.length() == 0 ? "" : ",").append("no-answer"); // ALT-2: a time-out is not "no rows"
            for (Map.Entry<String, Integer> x : why.entrySet()) {
                k += x.getValue();
                w.append(w.length() == 0 ? "" : ",").append(x.getKey()).append(':').append(x.getValue());
            }
            String line = "twin lookup vid=" + twin.vid + " twin=" + twin.twinVid + " rows=" + raw + " accepted=" + (raw - k)
                    + " rejected=" + k + " why=" + (w.length() == 0 ? "none" : w) + " addons=" + addons() + " picked=" + (picked ? "yes" : "no");
            if (line.equals(logged)) return; // the same list is ranked on every add-on answer
            logged = line;
            say(line);
        }
    }

    /** Test seam: the log lines of this class. */
    static volatile java.util.function.Consumer<String> sLines;
    /** Test seam: the folder of the saved add-ons, else the app's own. */
    static volatile java.io.File sSavedDir;

    private static void say(String line) {
        java.util.function.Consumer<String> to = sLines;
        if (to != null) to.accept(line);
        Log.i(TAG, line);
    }

    private static final Map<String, Job> JOBS = new HashMap<String, Job>();

    /** Starts the episode's lookup in the background; null when it has no twin. {@code playing}: the playing stream's add-on or "". */
    static Job start(String videoId, String playing) {
        return start(videoId, playing, false);
    }

    /**
     * ALT-2: the same lookup already while the episode has the focus on the show's page, so the slow add-on's answer is
     * there at the pick. At most one per episode (the list and the pick reuse it), at most {@link #AHEAD_MAX} running;
     * one whose episode loses the focus ends by itself. False: too many are running, ask again later.
     */
    static boolean ahead(String videoId) {
        return of(videoId) == null || start(videoId, "", true) != null;
    }

    /** ALT-2: the episode with the focus on the show's page, since when, and whether a thread waits for it to settle. */
    private static String focused = "";
    private static long focusedAt;
    private static boolean focusWaits;
    static final long FOCUS_MS = 700L;

    /** ALT-2: an episode tile got the focus (main thread): {@link #ahead} once it kept it for {@link #FOCUS_MS}. One waiting thread at most. */
    static void focus(String videoId) {
        boolean twin = of(videoId) != null;
        synchronized (TwinLookup.class) {
            focused = twin ? videoId : "";
            focusedAt = System.nanoTime();
            if (!twin || focusWaits) return;
            focusWaits = true;
        }
        Thread w = new Thread(new Runnable() {
            @Override
            public void run() {
                String asked = "";
                while (true) {
                    String now;
                    synchronized (TwinLookup.class) {
                        // asked, moved on, or (the page was left while two others ran) long ago
                        if (focused.length() == 0 || focused.equals(asked) || (System.nanoTime() - focusedAt) / 1000000L > RETRY_MS) {
                            focusWaits = false;
                            return;
                        }
                        now = (System.nanoTime() - focusedAt) / 1000000L < FOCUS_MS ? "" : focused;
                    }
                    if (now.length() > 0 && ahead(now)) asked = now; // false: two are running
                    else pause();
                }
            }
        }, "alt2-focus");
        w.setDaemon(true);
        w.start();
    }

    private static void pause() {
        try {
            Thread.sleep(100L);
        } catch (InterruptedException ignored) {
            // looks again at once
        }
    }

    private static Job start(final String videoId, final String playing, boolean ahead) {
        Twin t = of(videoId);
        if (t == null) return null;
        final Job job;
        synchronized (JOBS) {
            Job old = JOBS.get(videoId);
            if (old != null && old.usable(System.currentTimeMillis())) return old;
            int running = 0;
            for (java.util.Iterator<Job> i = JOBS.values().iterator(); i.hasNext(); ) {
                Job j = i.next();
                if (j.running()) running++;
                else if (!j.usable(System.currentTimeMillis())) i.remove();
            }
            if (ahead && running >= AHEAD_MAX) return null;
            job = new Job(t);
            JOBS.put(videoId, job);
        }
        Thread w = new Thread(new Runnable() {
            @Override
            public void run() {
                List<String[]> addons = new ArrayList<String[]>();
                try {
                    // ALT-2: right after an app start no add-on is known until the saved ones are read (TV 12-22: the lookup
                    // came 4 ms before that, asked nobody, and lost 1.8 s of the slow add-on's time).
                    java.io.File dir = sSavedDir;
                    if (dir != null) NextPrep.restoreAddons(dir);
                    else StreamAutoPick.restoreSavedAddons();
                    addons = addons(NextPrepCore.metaIdOf(videoId), playing);
                } catch (Throwable ignored) {
                    // nobody to ask
                }
                if (addons.isEmpty()) { // nothing learned yet: asked again at the next list update or at the pick
                    synchronized (JOBS) { if (JOBS.get(videoId) == job) JOBS.remove(videoId); }
                    job.done.countDown();
                    return;
                }
                askAll(job, addons);
            }
        }, "alt1-twin");
        w.setDaemon(true);
        w.start();
        return job;
    }

    private static void askAll(final Job job, List<String[]> addons) {
        for (String[] a : addons) job.answered(a[1], "pending", true);
        final CountDownLatch left = new CountDownLatch(addons.size());
        for (final String[] a : addons) {
            Thread w = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        ask(job, a);
                    } catch (Throwable ignored) {
                        // this add-on gives no rows
                    } finally {
                        synchronized (left) { // the last one ends the lookup
                            left.countDown();
                            if (left.getCount() == 0) job.done.countDown();
                        }
                    }
                }
            }, "alt1-twin");
            w.setDaemon(true);
            w.start();
        }
    }

    private static void ask(Job job, String[] addon) {
        long t0 = System.nanoTime();
        String body = NextPrep.get(NextPrepCore.streamRequestUrl(addon[1], "series", job.twin.twinVid), ADDON_TIMEOUT_MS);
        String failed = body == null ? NextPrep.getFailure() : "";
        long ms = (System.nanoTime() - t0) / 1000000L;
        int rows = 0, ok = 0;
        if (body != null) for (NextPrepCore.Cand c : NextPrepCore.parseStreams(body)) {
            String[] parts = new String[2];
            String no = refuse(job.twin, c, parts);
            rows++;
            synchronized (job) {
                job.raw++;
                if (no.length() > 0) job.refused(no);
                else job.rows.add(new Row(c, addon[0], addon[1], parts[0], parts[1]));
            }
            if (no.length() == 0) ok++;
        }
        boolean late = job.pickRanked;
        job.answered(addon[1], (body == null ? "no-answer(" + failed + ")" : String.valueOf(rows)) + "/" + ms + "ms", body != null);
        say("twin answer vid=" + job.twin.vid + " twin=" + job.twin.twinVid + " addon=" + NextPrep.shortAddon(addon[1])
                + (body == null ? " no-answer=" + failed : " rows=" + rows + " accepted=" + ok) + " ms=" + ms
                + (late ? " not in time for the pick" : ""));
    }

    /** SP-345's choice for this show, and always the add-on that lists the viewer's own debrid files. */
    static List<String[]> addons(String metaId, String playing) {
        List<String[]> rest = new ArrayList<String[]>();
        List<String[]> out = NextPrep.sp345Split(NextPrep.prepareAddons(NextPrep.addonsOf(metaId), playing, NextPrep.knownAddons()),
                playing, rest);
        java.util.Set<String> have = new java.util.HashSet<String>();
        for (String[] a : out) have.add(NextPrepCore.addonBase(a[1]));
        for (NextPrep.Addons known : NextPrep.knownAddons()) rest.addAll(known.stream);
        String[] seen = NextPrep.ownFilesAddon(); // ALT-2: no list of this app run may have shown it
        if (seen != null) rest.add(seen);
        for (String[] a : rest) if (ownFiles(a[0], a[1]) && have.add(NextPrepCore.addonBase(a[1]))) out.add(a);
        return out;
    }

    static boolean ownFiles(String title, String transport) {
        return (title + " " + NextPrepCore.addonBase(transport)).toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z ]", "")
                .contains("debridsearch");
    }

    // ---- the twin rows in a ranking ------------------------------------------------------------

    /** The caller's own ranking (its season, episode, year and title gate). */
    interface Ranker { List<StreamRanker.Ranked> rank(List<StreamRanker.Stream> rows); }

    /**
     * {@code ranked} (the caller's ranking of {@code base}) with twin rows in it, or {@code ranked} itself when there is no
     * twin, no accepted row, or no answer in {@code maxWaitMs}. Only twin rows with the episode's length and a player link
     * enter: with {@code keep} 1 (a pick, the viewer waits) the one that would win, else (a preparation) the {@code keep}
     * best, also as copies for the background jobs. At most three files are looked at. Background threads only.
     */
    static List<StreamRanker.Ranked> merge(String videoId, String playing, List<StreamRanker.Stream> base,
                                           List<StreamRanker.Ranked> ranked, String metaName, long maxWaitMs, int keep,
                                           Ranker ranker) {
        return merge(videoId, playing, base, ranked, metaName, maxWaitMs, keep, ranker, null);
    }

    /** {@code gone}: true once nobody waits for this pick any more (a key was pressed, the list was left): the hold ends. */
    static List<StreamRanker.Ranked> merge(String videoId, String playing, List<StreamRanker.Stream> base,
                                           List<StreamRanker.Ranked> ranked, String metaName, long maxWaitMs, int keep,
                                           Ranker ranker, java.util.function.BooleanSupplier gone) {
        try {
            Job job = start(videoId, playing);
            if (job == null) return ranked;
            long now = System.nanoTime() / 1000000L;
            long until;
            synchronized (job) { // the wait is per lookup: a list that is ranked again does not wait again
                int who = keep == 1 ? 0 : 1;
                if (job.waitUntil[who] == 0L) job.waitUntil[who] = now + maxWaitMs;
                until = job.waitUntil[who];
            }
            long t0 = System.nanoTime(), left = until - now;
            boolean held = false;
            while (left > 0 && job.running() && (gone == null || !gone.getAsBoolean())) { // late: with the rows that are here
                held = true;
                job.done.await(Math.min(100L, left), TimeUnit.MILLISECONDS);
                left = until - System.nanoTime() / 1000000L;
            }
            if (keep == 1) {
                if (held) say("twin pending: pick held " + (System.nanoTime() - t0) / 1000000L + " ms vid=" + videoId + " addons=" + job.addons());
                if (gone != null && gone.getAsBoolean()) return ranked; // nobody takes this pick: no file is looked at
                job.pickRanked = true;
            }
            java.util.Set<String> urls = new java.util.HashSet<String>();
            for (StreamRanker.Stream s : base) urls.add(s.url);
            List<StreamRanker.Stream> all = new ArrayList<StreamRanker.Stream>(base), kept = new ArrayList<StreamRanker.Stream>(base);
            List<Row> rows;
            synchronized (job) { rows = new ArrayList<Row>(job.rows); }
            for (Row w : rows) if (urls.add(w.cand.url)) all.add(rename(job.twin, w, metaName));
            int tried = 0;
            for (StreamRanker.Ranked r : all.size() == base.size() ? new ArrayList<StreamRanker.Ranked>() : ranker.rank(all)) {
                Row w = ROWS.get(r.stream);
                if (w == null && keep == 1 || tried >= 3 || kept.size() - base.size() >= keep) break;
                if (w == null) continue;
                tried++;
                String no = lengthOrLink(job.twin, w, r, ranked);
                if (no.length() == 0) kept.add(r.stream);
                else synchronized (job) {
                    job.rows.remove(w);
                    job.refused(no);
                }
            }
            List<StreamRanker.Ranked> out = kept.size() == base.size() ? ranked : ranker.rank(kept);
            job.log(!out.isEmpty() && ROWS.containsKey(out.get(0).stream));
            return out;
        } catch (Throwable ignored) {
            // the ranking without twin rows stands
        }
        return ranked;
    }

    /** "" when the winning row runs as long as the episode does and can be started. */
    private static String lengthOrLink(Twin t, Row w, StreamRanker.Ranked row, List<StreamRanker.Ranked> baseRanked) {
        if (w.link.length() > 0) return ""; // checked in an earlier ranking of this list
        double want = NextPrep.sDeps.expectedSec(NextPrepCore.metaIdOf(t.vid), t.season, t.episode);
        if (!(want > 0)) want = NextPrep.sDeps.expectedSec(NextPrepCore.metaIdOf(t.twinVid), t.twinSeason, t.twinEpisode);
        int tried = 0;
        for (StreamRanker.Ranked b : baseRanked) { // no database length: a copy from the asked list
            if (want > 0 || tried >= 3) break;
            if (!b.meta.cached || b.stream.url == null || !b.stream.url.startsWith("http")) continue;
            tried++;
            want = NextPrep.sDeps.probeSec(b.stream.url);
        }
        if (!(want > 0)) return "length-unknown"; // nothing to hold it against
        double got = NextPrep.sDeps.probeSec(w.cand.url);
        if (!(got > 0)) return "length-unread";
        if (Math.abs(got - want) > 0.10 * want) return "length"; // inside the usual gate (-20 % to +25 %): no other cut either
        String metaId = NextPrepCore.metaIdOf(t.vid);
        NextPrep.Addons a = NextPrep.addonsOf(metaId);
        w.link = NextPrep.linkFor(row, new String[]{w.cand.json, w.transport},
                a != null && a.metaTransport.length() > 0 ? a.metaTransport : NextPrep.CINEMETA, "series", metaId, t.vid);
        return w.link.length() > 0 ? "" : "link";
    }

    /** {the add-on's own row, its address, its own file name} of a twin row, or null for any other stream. */
    static String[] source(StreamRanker.Stream s) {
        Row w = s == null ? null : ROWS.get(s);
        return w == null ? null : new String[]{w.cand.json, w.transport, w.cand.fileName};
    }

    /** Player link of a twin row whose length was checked, "" for any other stream. */
    static String link(StreamRanker.Stream s) {
        Row w = s == null ? null : ROWS.get(s);
        return w == null ? "" : w.link;
    }

    static void resetForTest() {
        synchronized (JOBS) { JOBS.clear(); }
    }
}
