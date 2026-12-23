package app.tikkamasalla.stremio.introskip;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * PK-15 post-playback guard: when the playing file has no audio track in the viewer's profile
 * language, switch automatically and silently to the next ranked row that is not known to lack
 * it. At most {@link #MAX_SWITCHES} switches per episode; afterwards (or with no candidate) the
 * playing file keeps playing, never a switch loop. Pure decisions plus one tiny record (no
 * Android classes), unit tested standalone.
 */
final class Pk15Switch {
    /** At most this many automatic switches per episode. */
    static final int MAX_SWITCHES = 2;
    /** Ranked rows remembered per pick (the winner plus fallbacks for the verified switch). */
    static final int MAX_ROWS = 24;
    /** At most this many header audio probes per episode (verified switch only). */
    static final int MAX_PROBES = 3;

    /** Header audio-track probe for one candidate stream url (langs may be empty/unknown, null on I/O failure). */
    interface Prober {
        java.util.List<String> probe(String streamUrl);
    }

    private Pk15Switch() {
    }

    /** Normalised profile language, defaulting to English when unknown (the ranker's rule). */
    static String normProfile(String profileLang) {
        String n = StreamRanker.normalizeAudioLang(profileLang);
        return n.isEmpty() ? "eng" : n;
    }

    /**
     * Normalised player/container track language. Known spellings map through the ranker's table;
     * an unknown 2-letter code maps through ISO 639 (like the track chooser) and an unknown
     * 3-letter code is kept as-is, so a real language never reads as unknown. Undetermined,
     * multiple and empty stay "".
     */
    static String normPlayLang(String raw) {
        String n = StreamRanker.normalizeAudioLang(raw);
        if (!n.isEmpty()) return n;
        if (raw == null) return "";
        String t = raw.trim().toLowerCase(Locale.ROOT);
        int cut = t.indexOf('-');
        if (cut < 0) cut = t.indexOf('_');
        if (cut > 0) t = t.substring(0, cut).trim();
        if (t.isEmpty() || "und".equals(t) || "unknown".equals(t) || "mul".equals(t)
                || "multiple".equals(t) || "mis".equals(t) || "zxx".equals(t)) return "";
        boolean alpha = t.length() >= 2 && t.length() <= 3;
        for (int i = 0; alpha && i < t.length(); i++) {
            char c = t.charAt(i);
            if (c < 'a' || c > 'z') alpha = false;
        }
        if (!alpha) return "";
        if (t.length() == 2) {
            try {
                String iso3 = new Locale(t).getISO3Language();
                if (iso3 != null && iso3.length() == 3) return iso3.toLowerCase(Locale.ROOT);
            } catch (Throwable ignored) {
                // Unknown two-letter code: keep it.
            }
            return t;
        }
        return t;
    }

    /** True when every listed track language is known and none is the profile language. */
    static boolean lacksProfile(List<String> trackLangs, String profileLang) {
        String want = normProfile(profileLang);
        Set<String> listed = new LinkedHashSet<String>();
        boolean sawUnknown = false;
        if (trackLangs != null) {
            for (String l : trackLangs) {
                String n = normPlayLang(l);
                if (n.isEmpty()) {
                    sawUnknown = true;
                    continue;
                }
                if (StreamRanker.isEastAsianOriginal(n)) return false;
                listed.add(n);
            }
        }
        if (sawUnknown) return false;
        if (listed.isEmpty()) return false;
        return !listed.contains(want);
    }

    /**
     * True when a ranked row is known to lack the profile language: its listed languages exclude
     * it (the pre-playback foreign-dub rule), or it carries an explicit dub marker naming another
     * language (or none). An unmarked row, a row listing the profile language, and an original
     * East Asian release all count as eligible targets.
     */
    static boolean knownToLack(StreamRanker.Ranked r, String profileLang) {
        try {
            if (r == null || r.stream == null) return true;
            if (!StreamRanker.foreignDubLang(r.stream, profileLang, null).isEmpty()) return true;
            if (StreamRanker.hasDubMarker(r.stream)) {
                String dl = StreamRanker.normalizeAudioLang(StreamRanker.dubLangOf(r.stream));
                if (dl.isEmpty() || !dl.equals(normProfile(profileLang))) return true;
            }
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** The switch decision for one evaluation: next row (+link) or keep (+why). */
    static final class Outcome {
        final boolean next;
        final int fromIdx;
        final int toIdx;
        final String toLink;
        /** keep:<why> or next; null when nothing should be logged (repeat poll). */
        final String logLine;
        final boolean logNow;

        Outcome(boolean next, int fromIdx, int toIdx, String toLink, String logLine, boolean logNow) {
            this.next = next;
            this.fromIdx = fromIdx;
            this.toIdx = toIdx;
            this.toLink = toLink == null ? "" : toLink;
            this.logLine = logLine;
            this.logNow = logNow;
        }
    }

    /** One recorded auto-pick: the ranked rows, their player links, and the switch state. */
    static final class Record {
        final String videoId;
        String currentUrl;
        final List<StreamRanker.Ranked> ranked;
        final List<String> links;
        int switches;
        int probes;
        boolean settled;
        String lastWhy = "no-record";
        int currentIdx;
        final Set<String> triedUrls = new LinkedHashSet<String>();

        Record(String videoId, String currentUrl, List<StreamRanker.Ranked> ranked, List<String> links) {
            this.videoId = videoId;
            this.currentUrl = currentUrl;
            this.ranked = ranked;
            this.links = links;
            if (currentUrl != null && !currentUrl.isEmpty()) triedUrls.add(currentUrl);
        }
    }

    private static volatile Record sRecord;

    /** Forgets the recorded pick (tests). */
    static void reset() {
        synchronized (Pk15Switch.class) {
            sRecord = null;
        }
    }

    /** The live record for stale-probe identity checks (null when none). */
    static Record currentRecord() {
        synchronized (Pk15Switch.class) {
            return sRecord;
        }
    }

    /**
     * Remembers an auto-pick: at most MAX_ROWS ranked rows with their player links in parallel
     * ("" when a row has none and can never be switched to). A null/empty pick clears the record.
     */
    static void notePick(String videoId, List<StreamRanker.Ranked> ranked, List<String> links) {
        synchronized (Pk15Switch.class) {
            try {
                if (videoId == null || videoId.isEmpty() || ranked == null || ranked.isEmpty()) {
                    sRecord = null;
                    return;
                }
                String url = ranked.get(0).stream == null ? "" : ranked.get(0).stream.url;
                if (url == null || url.isEmpty()) {
                    sRecord = null;
                    return;
                }
                int n = Math.min(ranked.size(), MAX_ROWS);
                List<StreamRanker.Ranked> rows = new ArrayList<StreamRanker.Ranked>(n);
                List<String> ls = new ArrayList<String>(n);
                for (int i = 0; i < n; i++) {
                    rows.add(ranked.get(i));
                    String l = links != null && i < links.size() && links.get(i) != null ? links.get(i) : "";
                    ls.add(l);
                }
                sRecord = new Record(videoId, url, rows, ls);
            } catch (Throwable ignored) {
                sRecord = null;
            }
        }
    }

    /** Cheap pre-check for the playback poll: a decision is possible only for the recorded item. */
    static boolean needsCheck(String videoId, String playingUrl) {
        synchronized (Pk15Switch.class) {
            try {
                Record r = sRecord;
                return r != null && r.videoId.equals(videoId) && !r.settled && r.currentUrl.equals(playingUrl);
            } catch (Throwable ignored) {
                return false;
            }
        }
    }

    /** Index of the playing url in the recorded rows (0 when absent). */
    static int playingIndex(Record r, String playingUrl) {
        try {
            if (r != null && playingUrl != null) {
                for (int i = 0; i < r.ranked.size(); i++) {
                    StreamRanker.Ranked row = r.ranked.get(i);
                    if (row != null && row.stream != null && playingUrl.equals(row.stream.url)) return i;
                }
            }
        } catch (Throwable ignored) {
            // Index 0 stands.
        }
        return 0;
    }

    private static String langsOf(List<String> trackLangs) {
        Set<String> listed = new LinkedHashSet<String>();
        if (trackLangs != null) {
            for (String l : trackLangs) {
                String n = normPlayLang(l);
                if (!n.isEmpty()) listed.add(n);
            }
        }
        if (listed.isEmpty()) return "none";
        StringBuilder b = new StringBuilder();
        for (String l : listed) {
            if (b.length() > 0) b.append(',');
            b.append(l);
        }
        return b.toString();
    }

    private static String line(int row, String langs, String action) {
        return "pk15 no-profile-audio row=" + row + " langs=" + langs + " action=" + action;
    }

    private static Outcome silent(String why) {
        return new Outcome(false, -1, -1, "", null, false);
    }

    /**
     * Evaluates the playing file once per item: keep when its track list carries the profile
     * language (or is unknown), when the switch budget is spent, or when no later row qualifies;
     * else switch to the first qualifying later row. Only the deciding call logs (logNow); repeat
     * polls are silent. Never throws.
     */
    static Outcome onPlayingAudio(String videoId, String playingUrl, List<String> trackLangs,
                                  String profileLang) {
        synchronized (Pk15Switch.class) {
        try {
            Record r = sRecord;
            if (r == null || videoId == null || !videoId.equals(r.videoId)) return silent("no-record");
            if (playingUrl == null || !playingUrl.equals(r.currentUrl)) return silent("other-stream");
            if (r.settled) return silent(r.lastWhy);
            String want = normProfile(profileLang);
            int from = playingIndex(r, playingUrl);
            if (r.currentIdx > from) from = r.currentIdx;
            String langs = langsOf(trackLangs);
            if (!lacksProfile(trackLangs, want)) {
                r.settled = true;
                r.lastWhy = "none".equals(langs) ? "unknown-tracks" : "has-profile";
                return new Outcome(false, from, from, "", line(from, langs, "keep:" + r.lastWhy), true);
            }
            if (r.switches >= MAX_SWITCHES) {
                r.settled = true;
                r.lastWhy = "switch-cap";
                return new Outcome(false, from, from, "", line(from, langs, "keep:switch-cap"), true);
            }
            for (int j = from + 1; j < r.ranked.size(); j++) {
                StreamRanker.Ranked cand = r.ranked.get(j);
                String candUrl = cand == null || cand.stream == null || cand.stream.url == null
                        ? "" : cand.stream.url;
                if (candUrl.isEmpty() || r.triedUrls.contains(candUrl)) continue;
                if (knownToLack(r.ranked.get(j), want)) continue;
                String link = j < r.links.size() ? r.links.get(j) : "";
                if (link.isEmpty()) continue;
                r.switches++;
                r.currentIdx = j;
                r.triedUrls.add(candUrl);
                r.currentUrl = cand.stream.url;
                r.lastWhy = "next";
                return new Outcome(true, from, j, link, line(from, langs, "next to=" + j), true);
            }
            r.settled = true;
            r.lastWhy = "no-candidate";
            return new Outcome(false, from, from, "", line(from, langs, "keep:no-candidate"), true);
        } catch (Throwable ignored) {
            return silent("error");
        }
        }
    }

    private static String pk15bLine(int candidates, int probed, String chose, String why) {
        return "pk15b candidates=" + candidates + " probed=" + probed
                + " chose=" + chose + " why=" + why;
    }

    /** Later-row indices in switch order: explicit profile-marked first, then bare MULTI/dual, then unmarked (rank order inside each). */
    static List<Integer> switchOrder(Record r, int from, String want) {
        List<Integer> explicit = new ArrayList<Integer>();
        List<Integer> multi = new ArrayList<Integer>();
        List<Integer> plain = new ArrayList<Integer>();
        try {
            for (int j = from + 1; j < r.ranked.size(); j++) {
                StreamRanker.Ranked cand = r.ranked.get(j);
                String candUrl = cand == null || cand.stream == null || cand.stream.url == null
                        ? "" : cand.stream.url;
                if (candUrl.isEmpty() || r.triedUrls.contains(candUrl)) continue;
                if (knownToLack(cand, want)) continue;
                String link = j < r.links.size() ? r.links.get(j) : "";
                if (link.isEmpty()) continue;
                if (StreamRanker.pk15ExplicitForProfile(cand.stream, want)) explicit.add(j);
                else if (StreamRanker.pk15BareMulti(cand.stream)) multi.add(j);
                else plain.add(j);
            }
        } catch (Throwable ignored) {
            // Order as built.
        }
        explicit.addAll(multi);
        explicit.addAll(plain);
        return explicit;
    }

    /** True when a probed track list carries the profile language (en/eng/en-US all English). */
    static boolean probeHasProfile(List<String> probeLangs, String want) {
        try {
            if (probeLangs == null) return false;
            for (String l : probeLangs) {
                if (want.equals(normPlayLang(l))) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * SP-54c verified switch: tier-ordered candidates (explicit profile-marked, then bare
     * MULTI/dual-audio, then unmarked); EVERY candidate is header-probed before switching
     * (at most MAX_PROBES per episode, through the caller's prober which owns the
     * gate/budget) because row text markers are unreliable (Dark S1E4: marked rows probed
     * rus/ukr). Markers order the candidates only. A switch happens only to a
     * probe-confirmed copy carrying the profile language. Record state is guarded by
     * Pk15Switch.class; the slow probe call runs outside the lock and the record is
     * re-checked before every commit, so a newer pick is never clobbered. Keeps the
     * current copy when nothing is confirmed. Never throws.
     */
    static Outcome onPlayingAudioVerified(String videoId, String playingUrl, List<String> trackLangs,
                                           String profileLang, Prober prober) {
        try {
            final Record r;
            final String want;
            final int from;
            final String langs;
            final List<Integer> order;
            synchronized (Pk15Switch.class) {
                r = sRecord;
                if (r == null || videoId == null || !videoId.equals(r.videoId)) return silent("no-record");
                if (playingUrl == null || !playingUrl.equals(r.currentUrl)) return silent("other-stream");
                if (r.settled) return silent(r.lastWhy);
                want = normProfile(profileLang);
                int f = playingIndex(r, playingUrl);
                if (r.currentIdx > f) f = r.currentIdx;
                from = f;
                langs = langsOf(trackLangs);
                if (!lacksProfile(trackLangs, want)) {
                    r.settled = true;
                    r.lastWhy = "none".equals(langs) ? "unknown-tracks" : "has-profile";
                    return new Outcome(false, from, from, "", line(from, langs, "keep:" + r.lastWhy), true);
                }
                order = switchOrder(r, from, want);
                if (r.switches >= MAX_SWITCHES) {
                    r.settled = true;
                    r.lastWhy = "keep:cap";
                    return new Outcome(false, from, from, "",
                            pk15bLine(order.size(), r.probes, "none", "keep:cap"), true);
                }
            }
            for (int j : order) {
                final StreamRanker.Ranked cand;
                synchronized (Pk15Switch.class) {
                    if (sRecord != r || r.settled) return silent(r.lastWhy);
                    if (j < 0 || j >= r.ranked.size()) continue;
                    cand = r.ranked.get(j);
                    if (cand == null || cand.stream == null || cand.stream.url == null
                            || cand.stream.url.isEmpty()) continue;
                    if (r.probes >= MAX_PROBES) continue;
                }
                List<String> got = null;
                try {
                    got = prober == null ? null : prober.probe(cand.stream == null ? "" : cand.stream.url);
                } catch (Throwable ignored) {
                    got = null;
                }
                synchronized (Pk15Switch.class) {
                    if (sRecord != r || r.settled) return silent(r.lastWhy);
                    r.probes++;
                    if (!probeHasProfile(got, want)) continue;
                    String link = j < r.links.size() ? r.links.get(j) : "";
                    String candUrl = cand.stream == null || cand.stream.url == null ? "" : cand.stream.url;
                    r.switches++;
                    r.currentIdx = j;
                    r.triedUrls.add(candUrl);
                    r.currentUrl = candUrl;
                    r.lastWhy = "next-probe";
                    return new Outcome(true, from, j, link,
                            pk15bLine(order.size(), r.probes, String.valueOf(j), "probe-eng"), true);
                }
            }
            synchronized (Pk15Switch.class) {
                if (sRecord != r || r.settled) return silent(r.lastWhy);
                r.settled = true;
                r.lastWhy = "keep:no-confirmed";
                return new Outcome(false, from, from, "",
                        pk15bLine(order.size(), r.probes, "none", "keep:no-confirmed"), true);
            }
        } catch (Throwable ignored) {
            return silent("error");
        }
    }
}
