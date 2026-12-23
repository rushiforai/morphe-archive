package app.tikkamasalla.stremio.introskip;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Cold-show default-audio guard for auto-pick: inspects the container header (first 128 KB of MKV/MP4)
 * of the top cached candidate(s) so an unmarked or multi-audio file whose default audio track is an
 * unwanted foreign language (such as Portuguese) is demoted behind a clean candidate.
 * Pure decision and header parsing take injected store, prober, and clock so they run in plain Java tests.
 */
final class AudioPick {
    static final int MAX_PROBES = 3;
    static final long BUDGET_MS = 1000L;
    static final long POLL_MS = 15L;
    static final int PROBE_HEAD_BYTES = 128 * 1024;
    static final int UNKNOWN = -2, FAILED = -1, UNWANTED = 0, OK = 1;
    private static final long TTL_MS = 30L * 24L * 60L * 60L * 1000L;
    private static final int MAX_ENTRIES = 300;
    private static final String FILE = "introskip_audioprobe";

    private AudioPick() {
    }

    /** One audio track read from an MKV or MP4 container header. */
    static final class AudioTrack {
        final String lang;
        final boolean isDefault;
        final boolean commentary;

        AudioTrack(String lang, boolean isDefault, boolean commentary) {
            this.lang = lang == null ? "" : lang;
            this.isDefault = isDefault;
            this.commentary = commentary;
        }
    }

    interface Store {
        /** Cached normalized default audio language ("por", "jpn", "eng", "-" for none/unknown), or null if absent. */
        String get(String key);

        void put(String key, String defaultLang);
    }

    interface Prober {
        /**
         * Probes the default audio language of url: normalized 3-letter code ("por", "jpn", "eng"),
         * "" when cleanly unknown/unlabeled, or null on I/O failure (retryable, never stored).
         */
        String probe(String url);

        /**
         * Best-effort abort of in-flight probes, called when a pick stops waiting (deadline or
         * decision) so trickling downloads do not linger against playback. Default: no-op.
         */
        default void cancel() {
        }
    }

    static final class Outcome {
        final int index;
        final boolean cut;

        Outcome(int index, boolean cut) {
            this.index = index;
            this.cut = cut;
        }
    }

    /** Up to MAX_PROBES cached direct-HTTP candidates starting at ranked[0]; size <= 1 means nothing to probe. */
    static List<StreamRanker.Ranked> probeGroup(List<StreamRanker.Ranked> ranked) {
        List<StreamRanker.Ranked> out = new ArrayList<StreamRanker.Ranked>();
        if (ranked == null || ranked.size() < 2) return out;
        StreamRanker.Ranked first = ranked.get(0);
        if (!isProbeable(first)) return out;
        out.add(first);
        for (int i = 1; i < ranked.size() && out.size() < MAX_PROBES; i++) {
            StreamRanker.Ranked alt = ranked.get(i);
            if (isProbeable(alt)) out.add(alt);
        }
        return out;
    }

    private static boolean isProbeable(StreamRanker.Ranked r) {
        if (r == null || r.meta == null || !r.meta.cached || r.stream == null) return false;
        String u = r.stream.url;
        return u != null && (u.startsWith("http://") || u.startsWith("https://"));
    }

    /** Normalized default non-commentary audio language of a track list, or "" when unknown/unlabeled. */
    static String defaultAudioLang(List<AudioTrack> tracks) {
        if (tracks == null || tracks.isEmpty()) return "";
        AudioTrack firstMain = null;
        for (AudioTrack t : tracks) {
            if (t == null || t.commentary) continue;
            if (t.isDefault) return StreamRanker.normalizeAudioLang(t.lang);
            if (firstMain == null) firstMain = t;
        }
        if (firstMain != null) return StreamRanker.normalizeAudioLang(firstMain.lang);
        return StreamRanker.normalizeAudioLang(tracks.get(0).lang);
    }

    /** True when defaultLang is a known language that is neither wanted nor an original East Asian language. */
    static boolean isUnwantedLang(String defaultLang, String preferredAudioLang) {
        String def = StreamRanker.normalizeAudioLang(defaultLang);
        if (def.length() == 0) return false;
        String want = StreamRanker.normalizeAudioLang(preferredAudioLang);
        if (want.length() == 0) want = "eng";
        if (def.equals(want)) return false;
        return !StreamRanker.isEastAsianOriginal(def);
    }

    /** True when the parsed tracks' default audio is an unwanted language on a cold show. */
    static boolean isUnwantedDefaultAudio(List<AudioTrack> tracks, String preferredAudioLang) {
        return isUnwantedLang(defaultAudioLang(tracks), preferredAudioLang);
    }

    static int stateForCached(String cached, String preferredAudioLang) {
        if (cached == null) return UNKNOWN;
        if (cached.length() == 0 || "-".equals(cached)) return OK;
        return isUnwantedLang(cached, preferredAudioLang) ? UNWANTED : OK;
    }

    static int[] statesFrom(List<StreamRanker.Ranked> group, String preferredAudioLang, Store store) {
        int[] s = new int[group.size()];
        for (int i = 0; i < s.length; i++) {
            String key = ChapterPick.keyOf(group.get(i));
            s[i] = key.length() == 0 || store == null ? UNKNOWN : stateForCached(store.get(key), preferredAudioLang);
        }
        return s;
    }

    /**
     * Picks the highest-ranked acceptable index. Candidate 0 stays on OK, FAILED, or timeout (fail-soft).
     * If candidate 0 is UNWANTED, promotes the first later OK candidate (or first FAILED if none are OK);
     * if all are UNWANTED, keeps 0. Returns -1 while an undecided UNKNOWN precedes any decision.
     */
    static int choose(int[] states, boolean unknownAsNone) {
        int firstUnknown = -1;
        int firstFailed = -1;
        for (int i = 0; i < states.length; i++) {
            int st = states[i];
            if (st == OK) return i;
            if (st == UNKNOWN) {
                if (!unknownAsNone) return -1;
                if (firstUnknown < 0) firstUnknown = i;
            } else if (st == FAILED) {
                if (i == 0) return 0;
                if (firstFailed < 0) firstFailed = i;
            }
        }
        if (firstUnknown >= 0) return firstUnknown;
        return firstFailed >= 0 ? firstFailed : 0;
    }

    /** Decision from cache alone (no network); -1 when candidate 0 or a needed fallback must be probed. */
    static int cachedChoice(List<StreamRanker.Ranked> group, String preferredAudioLang, Store store) {
        if (group == null || group.size() < 2) return 0;
        return choose(statesFrom(group, preferredAudioLang, store), false);
    }

    /**
     * Probes candidate 0 first; only if candidate 0's default audio is UNWANTED are the remaining
     * unknown candidates probed in parallel within the remaining budget. Never stores I/O failures.
     */
    static Outcome resolveEx(final List<StreamRanker.Ranked> group, final String preferredAudioLang,
                             final Store store, final Prober prober, ChapterPick.Clock clock, long budgetMs) {
        if (group == null || group.size() < 2) return new Outcome(0, false);
        int[] known = statesFrom(group, preferredAudioLang, store);
        int c = choose(known, false);
        if (c >= 0) return new Outcome(c, false);
        final AtomicIntegerArray res = new AtomicIntegerArray(known.length);
        for (int i = 0; i < known.length; i++) res.set(i, known[i]);
        long deadline = clock.now() + budgetMs;
        try {
            // Stage 1: probe candidate 0 alone when unknown (normal case: 1 request total).
            if (known[0] == UNKNOWN) {
                final java.util.concurrent.atomic.AtomicInteger p0 = new java.util.concurrent.atomic.AtomicInteger(1);
                startProbe(group, 0, preferredAudioLang, store, prober, res, p0);
                while (p0.get() > 0 && clock.now() < deadline) {
                    if (choose(snapshot(res), false) >= 0) break;
                    clock.sleep(ChapterPick.POLL_MS);
                }
                int d0 = choose(snapshot(res), false);
                if (d0 >= 0) return new Outcome(d0, false);
                if (res.get(0) == UNKNOWN) return new Outcome(0, true);
            }

            // Stage 2: candidate 0 is UNWANTED; probe remaining unknown candidates in parallel.
            // Never start new probes once the budget is gone (the wait below would skip at once
            // and leave both HTTP threads downloading against playback).
            if (clock.now() >= deadline) return new Outcome(choose(snapshot(res), true), true);
            final java.util.concurrent.atomic.AtomicInteger pending = new java.util.concurrent.atomic.AtomicInteger(0);
            for (int i = 1; i < known.length; i++) {
                if (res.get(i) != UNKNOWN) continue;
                pending.incrementAndGet();
                startProbe(group, i, preferredAudioLang, store, prober, res, pending);
            }
            while (pending.get() > 0 && clock.now() < deadline) {
                if (choose(snapshot(res), false) >= 0) break;
                clock.sleep(ChapterPick.POLL_MS);
            }
            int[] snap = snapshot(res);
            boolean cut = choose(snap, false) < 0;
            return new Outcome(choose(snap, true), cut);
        } finally {
            // Stop in-flight probes (trickle servers) instead of leaving them on the playback host.
            if (prober != null) {
                try {
                    prober.cancel();
                } catch (Throwable ignored) {
                    // Best effort only.
                }
            }
        }
    }

    private static void startProbe(final List<StreamRanker.Ranked> group, final int index,
                                   final String preferredAudioLang, final Store store, final Prober prober,
                                   final AtomicIntegerArray res, final java.util.concurrent.atomic.AtomicInteger pending) {
        final String url = group.get(index).stream.url;
        final String key = ChapterPick.keyOf(group.get(index));
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                int st = FAILED;
                try {
                    String lang = prober.probe(url);
                    if (lang != null) {
                        String norm = StreamRanker.normalizeAudioLang(lang);
                        if (key.length() > 0 && store != null) store.put(key, norm.length() == 0 ? "-" : norm);
                        st = stateForCached(norm.length() == 0 ? "-" : norm, preferredAudioLang);
                    }
                } catch (Throwable ignored) {
                    st = FAILED;
                }
                res.set(index, st);
                pending.decrementAndGet();
            }
        }, "AudioPickProbe");
        t.setDaemon(true);
        t.start();
    }

    private static int[] snapshot(AtomicIntegerArray a) {
        int[] s = new int[a.length()];
        for (int i = 0; i < s.length; i++) s[i] = a.get(i);
        return s;
    }

    /** Moves chosen to index 0 (reason "audio language"); returns ranked unchanged when chosen already leads. */
    static List<StreamRanker.Ranked> promote(List<StreamRanker.Ranked> ranked, StreamRanker.Ranked chosen) {
        if (ranked == null || chosen == null || ranked.isEmpty() || ranked.get(0) == chosen) return ranked;
        List<StreamRanker.Ranked> out = new ArrayList<StreamRanker.Ranked>(ranked.size());
        out.add(new StreamRanker.Ranked(chosen.stream, chosen.score, "audio language", chosen.meta, chosen.seen));
        for (StreamRanker.Ranked r : ranked) if (r != chosen) out.add(r);
        return out;
    }

    /** NextPrep cold-show gate: skips up to MAX_PROBES-1 usable candidates whose default audio is unwanted. */
    static int nextPrepAudioGate(List<StreamRanker.Ranked> ranked, int bestIdx, boolean onlyCached,
                                 String preferredAudioLang, Prober prober) {
        return nextPrepAudioGate(ranked, bestIdx, onlyCached, preferredAudioLang, prober,
                BUDGET_MS, ChapterPick.REAL_CLOCK);
    }

    /**
     * As above with a strict wall-clock budget: no new probe starts once it is gone (each probe
     * itself is bounded by the HTTP timeouts), so background preparation can never stall on it.
     */
    static int nextPrepAudioGate(List<StreamRanker.Ranked> ranked, int bestIdx, boolean onlyCached,
                                 String preferredAudioLang, Prober prober, long budgetMs,
                                 ChapterPick.Clock clock) {
        if (ranked == null || bestIdx < 0 || bestIdx >= ranked.size() || prober == null) return bestIdx;
        ChapterPick.Clock ck = clock == null ? ChapterPick.REAL_CLOCK : clock;
        long deadline = ck.now() + Math.max(0L, budgetMs);
        int tried = 0;
        int idx = bestIdx;
        while (tried < MAX_PROBES && idx >= 0 && idx < ranked.size()) {
            if (ck.now() >= deadline) return idx;
            StreamRanker.Ranked r = ranked.get(idx);
            String u = r == null || r.stream == null ? "" : r.stream.url;
            if (u == null || !(u.startsWith("http://") || u.startsWith("https://"))) return idx;
            tried++;
            String lang = null;
            try {
                lang = prober.probe(u);
            } catch (Throwable ignored) {
                lang = null;
            }
            if (lang == null || !isUnwantedLang(lang, preferredAudioLang)) return idx;
            int next = -1;
            for (int j = idx + 1; j < ranked.size(); j++) {
                StreamRanker.Ranked q = ranked.get(j);
                if (q != null && StreamRanker.backgroundUsable(q.meta, onlyCached)) {
                    next = j;
                    break;
                }
            }
            if (next < 0) return bestIdx;
            idx = next;
        }
        return bestIdx;
    }

    // ---- Container header audio parser (MKV EBML + MP4 moov) ----------------------------------

    /** Parses audio tracks (language, default flag, commentary) from the first bytes of an MKV or MP4 file. */
    static List<AudioTrack> parseHeaderAudio(byte[] b) {
        List<AudioTrack> out = new ArrayList<AudioTrack>();
        try {
            if (b == null || b.length < 16) return out;
            if (eI(b, 0) == 0x1A45DFA3) {
                parseMkvAudio(b, out);
            } else {
                parseMp4Audio(b, out);
            }
        } catch (Throwable ignored) {
            // Partial or non-container header: return whatever parsed safely.
        }
        return out;
    }

    private static void parseMkvAudio(byte[] b, List<AudioTrack> out) {
        int il0 = eL(b[0]);
        int sl0 = eS(b[il0]);
        long ebmlSz = eZ(b, il0);
        if (il0 == 0 || sl0 == 0 || ebmlSz < 0) return;
        int p = il0 + sl0 + (int) Math.min(ebmlSz, b.length);
        if (p + 8 > b.length || eI(b, p) != 0x18538067) return;
        int sil = eL(b[p]);
        int ssl = eS(b[p + sil]);
        if (sil == 0 || ssl == 0) return;
        p += sil + ssl;
        while (p + 4 < b.length) {
            int id = eI(b, p);
            if (id < 0 || id == 0x1F43B675) return; // Cluster: past header
            int il = eL(b[p]);
            int sl = eS(b[p + il]);
            long sz = eZ(b, p + il);
            if (il == 0 || sl == 0 || sz < 0) return;
            int body = p + il + sl;
            if (body > b.length) return;
            if (id == 0x1654AE6B) { // Tracks
                int end = body + (int) Math.min(sz, b.length - body);
                parseMkvTracks(b, body, end, out);
                return;
            }
            long nx = (long) body + sz;
            if (nx > b.length || nx <= p) return;
            p = (int) nx;
        }
    }

    private static void parseMkvTracks(byte[] b, int from, int to, List<AudioTrack> out) {
        int p = from;
        while (p + 3 <= to) {
            int id = eI(b, p);
            int il = eL(b[p]);
            if (id < 0 || il == 0 || p + il >= to) break;
            int sl = eS(b[p + il]);
            long sz = eZ(b, p + il);
            if (sl == 0 || sz < 0) break;
            int body = p + il + sl;
            if (body > to) break;
            int entryEnd = body + (int) Math.min(sz, to - body);
            if (id == 0xAE) { // TrackEntry
                int trackType = -1;
                String lang = "";
                String ietf = "";
                String name = "";
                boolean isDefault = true; // Matroska FlagDefault defaults to 1 when omitted
                boolean commentary = false;
                int q = body;
                while (q + 2 <= entryEnd) {
                    int cid = eI(b, q);
                    int cil = eL(b[q]);
                    if (cid < 0 || cil == 0 || q + cil >= entryEnd) break;
                    int csl = eS(b[q + cil]);
                    long csz = eZ(b, q + cil);
                    if (csl == 0 || csz < 0) break;
                    int cb = q + cil + csl;
                    if ((long) cb + csz > entryEnd) break;
                    int len = (int) csz;
                    if (cid == 0x83) trackType = (int) eU(b, cb, len);
                    else if (cid == 0x88) isDefault = eU(b, cb, len) != 0L;
                    else if (cid == 0x55AF || cid == 0x55AC) commentary |= eU(b, cb, len) != 0L;
                    else if (cid == 0x22B59C) lang = eStr(b, cb, len);
                    else if (cid == 0x22B59D) ietf = eStr(b, cb, len);
                    else if (cid == 0x536E) name = eStr(b, cb, len);
                    q = cb + len;
                }
                if (trackType == 2) { // Audio
                    String eff = StreamRanker.normalizeAudioLang(ietf.length() > 0 ? ietf : lang);
                    if (eff.length() == 0 && name.length() > 0) eff = langFromTrackName(name);
                    String nl = name.toLowerCase(Locale.ROOT);
                    if (nl.contains("commentary") || nl.contains("descripti")) commentary = true;
                    out.add(new AudioTrack(eff, isDefault, commentary));
                }
            }
            p = entryEnd;
        }
    }

    private static void parseMp4Audio(byte[] b, List<AudioTrack> out) {
        int p = 0;
        while (p + 8 <= b.length) {
            long sz = bS(b, p);
            if (sz < 0) return;
            int type = bT(b, p);
            int body = u32(b, p) == 1L ? p + 16 : p + 8;
            int end = (long) p + sz > b.length ? b.length : (int) ((long) p + sz);
            if (type == 0x6D6F6F76) { // moov
                int q = body;
                while (q + 8 <= end) {
                    long csz = bS(b, q);
                    if (csz < 0) break;
                    int cbody = u32(b, q) == 1L ? q + 16 : q + 8;
                    int cend = (long) q + csz > end ? end : (int) ((long) q + csz);
                    if (bT(b, q) == 0x7472616B) parseMp4Trak(b, cbody, cend, out);
                    if (csz > (long) end - q) break;
                    q += (int) csz;
                }
                return;
            }
            if (sz > (long) b.length - p) return;
            p += (int) sz;
        }
    }

    private static void parseMp4Trak(byte[] b, int from, int to, List<AudioTrack> out) {
        int p = from;
        while (p + 8 <= to) {
            long sz = bS(b, p);
            if (sz < 0) return;
            int body = u32(b, p) == 1L ? p + 16 : p + 8;
            int end = (long) p + sz > to ? to : (int) ((long) p + sz);
            if (bT(b, p) == 0x6D646961) { // mdia
                boolean isSound = false;
                String lang = "";
                int q = body;
                while (q + 8 <= end) {
                    long csz = bS(b, q);
                    if (csz < 0) break;
                    int ctype = bT(b, q);
                    int cbody = u32(b, q) == 1L ? q + 16 : q + 8;
                    int cend = (long) q + csz > end ? end : (int) ((long) q + csz);
                    if (ctype == 0x68646C72 && cbody + 12 <= cend) { // hdlr
                        if (u32(b, cbody + 8) == 0x736F756EL) isSound = true; // soun
                    } else if (ctype == 0x6D646864 && cbody + 22 <= cend) { // mdhd
                        int ver = b[cbody] & 0xFF;
                        int off = ver == 1 ? cbody + 32 : cbody + 20;
                        if (off + 2 <= cend) {
                            int packed = ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
                            if (packed != 0 && packed != 0x7FFF) {
                                lang = new String(new char[]{
                                        (char) (0x60 + ((packed >> 10) & 31)),
                                        (char) (0x60 + ((packed >> 5) & 31)),
                                        (char) (0x60 + (packed & 31))});
                            }
                        }
                    }
                    if (csz > (long) end - q) break;
                    q += (int) csz;
                }
                if (isSound) out.add(new AudioTrack(StreamRanker.normalizeAudioLang(lang), out.isEmpty(), false));
                return;
            }
            if (sz > (long) to - p) return;
            p += (int) sz;
        }
    }

    private static String langFromTrackName(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.contains("pt-br") || lower.contains("pt_br") || lower.contains("ptbr")
                || lower.contains("portugu") || lower.contains("dublado")) return "por";
        for (String w : lower.split("[^\\p{L}0-9]+")) {
            if (w.length() < 3) continue;
            String n = StreamRanker.normalizeAudioLangWord(w);
            if (n.length() > 0) return n;
        }
        return "";
    }

    private static String eStr(byte[] b, int p, int len) {
        if (len <= 0 || p + len > b.length) return "";
        return new String(b, p, len, StandardCharsets.UTF_8).replace("\u0000", "").trim();
    }

    private static int eL(byte f) { int v = f & 0xFF; return v >= 0x80 ? 1 : v >= 0x40 ? 2 : v >= 0x20 ? 3 : v >= 0x10 ? 4 : 0; }
    private static int eS(byte f) { int v = f & 0xFF; for (int i = 0; i < 8; i++) if ((v & (0x80 >> i)) != 0) return i + 1; return 0; }
    private static int eI(byte[] b, int p) { if (p < 0 || p >= b.length) return -1; int l = eL(b[p]); if (l == 0 || p + l > b.length) return -1; int id = 0; for (int i = 0; i < l; i++) id = (id << 8) | (b[p + i] & 0xFF); return id; }
    private static long eZ(byte[] b, int p) { if (p >= b.length) return -1L; int l = eS(b[p]); if (l == 0 || p + l > b.length) return -1L; long v = (b[p] & 0xFF) & (0xFF >> l); boolean a = v == (0xFF >> l); for (int i = 1; i < l; i++) { v = (v << 8) | (b[p + i] & 0xFF); if ((b[p + i] & 0xFF) != 0xFF) a = false; } return a ? -1L : v; }
    private static long eU(byte[] b, int p, int l) { long v = 0L; for (int i = 0; i < l && p + i < b.length; i++) v = (v << 8) | (b[p + i] & 0xFF); return v; }
    private static long u32(byte[] b, int p) { return (((long) (b[p] & 0xFF)) << 24) | ((b[p + 1] & 0xFF) << 16) | ((b[p + 2] & 0xFF) << 8) | (b[p + 3] & 0xFF); }
    private static int bT(byte[] b, int p) { if (p < 0 || p + 8 > b.length) return 0; return ((b[p + 4] & 0xFF) << 24) | ((b[p + 5] & 0xFF) << 16) | ((b[p + 6] & 0xFF) << 8) | (b[p + 7] & 0xFF); }
    private static long bS(byte[] b, int p) { if (p + 8 > b.length) return -1L; long s = u32(b, p); if (s == 1L) { if (p + 16 > b.length) return -1L; s = (u32(b, p + 8) << 32) | u32(b, p + 12); return s >= 16L ? s : -1L; } if (s == 0L) return -1L; return s >= 8L ? s : -1L; }

    // ---- HTTP head probe & persistent cache ---------------------------------------------------

    /** Fetches the first PROBE_HEAD_BYTES of url and returns defaultAudioLang, "" if unknown, or null on I/O error. */
    static final java.util.Set<HttpURLConnection> LIVE =
            java.util.Collections.synchronizedSet(new java.util.HashSet<HttpURLConnection>());

    static final Prober HTTP_PROBER = new Prober() {
        @Override
        public String probe(String url) {
            return probeDefaultAudioLang(url);
        }

        @Override
        public void cancel() {
            HttpURLConnection[] live;
            synchronized (LIVE) {
                live = LIVE.toArray(new HttpURLConnection[0]);
            }
            for (HttpURLConnection c : live) {
                try {
                    c.disconnect();
                } catch (Throwable ignored) {
                    // Best effort only.
                }
            }
        }
    };

    /** Wall-clock cap for one head read: the socket timeout bounds one read, this bounds their sum. */
    static final long PROBE_READ_BUDGET_MS = 8000L;

    static String probeDefaultAudioLang(String url) {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return null;
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            LIVE.add(conn);
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("Range", "bytes=0-" + (PROBE_HEAD_BYTES - 1));
            conn.setRequestProperty("User-Agent", "Stremio");
            int code = conn.getResponseCode();
            if (code != 200 && code != 206) return null;
            // A transient debrid/CDN error page (HTML/JSON, at least 16 bytes) would otherwise parse
            // as "unknown" and be cached as OK for 30 days; treat it as retryable instead.
            String ct = null;
            try {
                ct = conn.getContentType();
            } catch (Throwable ignored) {
                ct = null;
            }
            if (ct != null) {
                String lct = ct.toLowerCase(Locale.ROOT);
                if (lct.contains("text") || lct.contains("json")) return null;
            }
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream(16384);
            byte[] buf = new byte[8192];
            long readEnd = System.currentTimeMillis() + PROBE_READ_BUDGET_MS;
            int total = 0, n;
            while (total < PROBE_HEAD_BYTES && (n = in.read(buf, 0, Math.min(buf.length, PROBE_HEAD_BYTES - total))) > 0) {
                out.write(buf, 0, n);
                total += n;
                if (total < PROBE_HEAD_BYTES && System.currentTimeMillis() >= readEnd) return null;
            }
            if (code == 200) conn.disconnect();
            in.close();
            byte[] head = out.toByteArray();
            if (head.length < 16 || !looksLikeContainer(head)) return null;
            return defaultAudioLang(parseHeaderAudio(head));
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                LIVE.remove(conn);
                try { conn.disconnect(); } catch (Throwable ignored) {}
            }
        }
    }

    /**
     * True when head plausibly starts a media container: EBML magic, or a top-level ISO-BMFF box
     * (valid size plus a known container box type). Anything else (an error page served as 200
     * with no telling Content-Type) is retryable, never cached.
     */
    static boolean looksLikeContainer(byte[] b) {
        if (b == null || b.length < 8) return false;
        if (eI(b, 0) == 0x1A45DFA3) return true; // EBML
        long sz = u32(b, 0);
        if (sz == 1L) {
            if (b.length < 16) return false; // 64-bit largesize needs its 16-byte header
        } else if (sz < 8L) {
            return false;
        }
        int t = bT(b, 0);
        return t == 0x66747970 || t == 0x73747970 || t == 0x6D6F6F76 || t == 0x66726565
                || t == 0x6D646174 || t == 0x77696465 || t == 0x73696478; // ftyp styp moov free mdat wide sidx
    }

    /** Persistent store: hashed file key -> defaultLang|timestamp, 30 days TTL, max 300 entries. No URLs. */
    static final class PrefsStore implements Store {
        private final Context context;

        PrefsStore(Context context) {
            this.context = context;
        }

        @Override
        public synchronized String get(String key) {
            try {
                if (context == null) return null;
                String raw = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(key, null);
                int bar = raw == null ? -1 : raw.indexOf('|');
                if (bar <= 0) return null;
                if (System.currentTimeMillis() - Long.parseLong(raw.substring(bar + 1)) > TTL_MS) return null;
                return raw.substring(0, bar);
            } catch (Throwable ignored) {
                return null;
            }
        }

        @Override
        public synchronized void put(String key, String defaultLang) {
            try {
                if (context == null) return;
                SharedPreferences p = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
                SharedPreferences.Editor e = p.edit();
                if (p.getAll().size() >= MAX_ENTRIES) {
                    // Evict expired entries first, else the oldest ones: never wipe the whole cache.
                    java.util.Map<String, ?> all = p.getAll();
                    java.util.Map<String, String> snap = new java.util.HashMap<String, String>();
                    for (java.util.Map.Entry<String, ?> en : all.entrySet()) {
                        if (en.getValue() instanceof String) snap.put(en.getKey(), (String) en.getValue());
                    }
                    for (String k : evictKeys(snap, System.currentTimeMillis())) e.remove(k);
                }
                e.putString(key, (defaultLang == null || defaultLang.length() == 0 ? "-" : defaultLang)
                        + "|" + System.currentTimeMillis()).apply();
            } catch (Throwable ignored) {
                // Cache is an optimisation only.
            }
        }

        /**
         * Keys to drop to make room: every expired entry, else the oldest quarter (at least one).
         * Pure (no Context) so it runs in plain Java tests.
         */
        static java.util.List<String> evictKeys(java.util.Map<String, String> all, long now) {
            java.util.List<String> expired = new java.util.ArrayList<String>();
            java.util.List<java.util.Map.Entry<String, Long>> fresh =
                    new java.util.ArrayList<java.util.Map.Entry<String, Long>>();
            if (all != null) {
                for (java.util.Map.Entry<String, String> en : all.entrySet()) {
                    String raw = en.getValue();
                    int bar = raw == null ? -1 : raw.indexOf('|');
                    long at = -1L;
                    if (bar > 0) {
                        try {
                            at = Long.parseLong(raw.substring(bar + 1));
                        } catch (NumberFormatException ignored) {
                            at = -1L;
                        }
                    }
                    if (at < 0L || now - at > TTL_MS) {
                        expired.add(en.getKey());
                    } else {
                        fresh.add(new java.util.AbstractMap.SimpleEntry<String, Long>(en.getKey(), at));
                    }
                }
            }
            if (!expired.isEmpty()) return expired;
            java.util.Collections.sort(fresh, new java.util.Comparator<java.util.Map.Entry<String, Long>>() {
                @Override
                public int compare(java.util.Map.Entry<String, Long> a, java.util.Map.Entry<String, Long> b) {
                    return a.getValue().compareTo(b.getValue());
                }
            });
            java.util.List<String> out = new java.util.ArrayList<String>();
            int drop = Math.max(1, fresh.size() / 4);
            for (int i = 0; i < drop && i < fresh.size(); i++) out.add(fresh.get(i).getKey());
            return out;
        }
    }
}
