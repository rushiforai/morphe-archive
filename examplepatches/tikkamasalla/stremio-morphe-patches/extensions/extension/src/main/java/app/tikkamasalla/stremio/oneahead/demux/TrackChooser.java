package app.tikkamasalla.stremio.oneahead.demux;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Picks the audio track to decode, in a fixed order over every file of one run:
 * 1. the language of the audio the viewer is playing right now (SELECTED);
 * 1b. the language listen-while-playing heard on this show (played);
 * 2. the show's remembered audio language (TrackMemory);
 * 2b. the detector's own remembered language for the show;
 * 3. the app's configured preferred audio language (Stremio profile);
 * 4. the file's default-flagged track;
 * 5. the first track that is not commentary.
 * Within the chosen language the played channel layout wins, then the default flag, then the
 * first track; commentary and audio description never win while another track exists. When the
 * wanted language is absent the file's main track is used instead (the default-flagged track
 * first, otherwise the first track that is not commentary or description), so comparisons can
 * run across languages; only a file with no decodable audio at all gives no track.
 */
public final class TrackChooser {
    /** Which decoders exist, answered by the Android side or a test stub. */
    public interface Probe {
        boolean canDecode(String mime);

        boolean isSoftware(String mime);
    }

    /** How the wanted language was learned. Selected: read off the player. Previous: the last episode's. Unknown: nothing. */
    public static final String SELECTED = "selected", PREVIOUS = "previous", UNKNOWN = "unknown";

    /**
     * What the viewer is playing. Language may be null or empty when unknown; channels 0 when unknown.
     * Source Previous or Unknown means the player's own track could not be read: the fallback order applies.
     */
    public static final class Request {
        public final String language;
        public final int channels;
        public final String source;
        /** Rule 1b: the language listen-while-playing heard on this show, "" when none. */
        public final String played;
        /** Rule 2: the show's remembered audio language (TrackMemory), "" when none. */
        public final String remembered;
        /** Rule 2b: the detector's own remembered language for the show, "" when none. */
        public final String detector;
        /** Rule 3: the app's configured preferred audio language (Stremio profile), "" when unreadable. */
        public final String profile;

        public Request(String language, int channels) {
            this(language, channels, "");
        }

        public Request(String language, int channels, String source) {
            this(language, channels, source, "");
        }

        public Request(String language, int channels, String source, String remembered) {
            this(language, channels, source, remembered, "", "");
        }

        public Request(String language, int channels, String source, String remembered,
                       String detector, String profile) {
            this(language, channels, source, "", remembered, detector, profile);
        }

        public Request(String language, int channels, String source, String played, String remembered,
                       String detector, String profile) {
            this.language = language;
            this.channels = channels;
            this.source = source == null ? "" : source;
            this.played = played == null ? "" : played;
            this.remembered = remembered == null ? "" : remembered;
            this.detector = detector == null ? "" : detector;
            this.profile = profile == null ? "" : profile;
        }

        boolean fallback() {
            return PREVIOUS.equals(source) || UNKNOWN.equals(source);
        }
    }

    private static final int MAX_COST = 8 * 240;

    private TrackChooser() {
    }

    /** The best track, or null when none can stand in for what the viewer plays. */
    public static TrackInfo choose(List<TrackInfo> tracks, Request request, Probe probe) {
        Pick p = pick(tracks, request, probe);
        return p == null ? null : p.track;
    }

    /**
     * The rule the pick was made under: 1 the viewer-selected language, or the heard
     * language when the player could not be read (rule 1b); 2 a remembered language
     * (the show's memory, else the detector's own memory for the show); 3 the app's
     * configured preferred audio language; 4 the default flag; 5 the first track.
     * A null track means the file has no decodable audio track at all.
     */
    public static final class Pick {
        public final TrackInfo track;
        public final int rule;
        public final String language;
        Pick(TrackInfo track, int rule, String language) {
            this.track = track;
            this.rule = rule;
            this.language = language == null ? "" : language;
        }
    }

    /** The best track and the rule that chose it; a null track means no decodable audio. */
    public static Pick pick(List<TrackInfo> tracks, Request request, Probe probe) {
        if (tracks == null || request == null || probe == null) return new Pick(null, 0, "");
        if (request.fallback()) return pickFallback(tracks, request, probe);
        if (SELECTED.equals(request.source)) {
            // Rule 1 with nothing readable is not a skip: fall to 1b, then the old order.
            if (normalize(request.language).isEmpty()) return pickFallback(tracks, request, probe);
            return pickSelected(tracks, request, probe);
        }
        // A plain request with a wanted language (the borrow path and the old tests): a language
        // match, then the decode rank. A file without the wanted language falls back to its main
        // track instead of being skipped.
        String want = normalize(request.language);
        List<TrackInfo> usable = new ArrayList<>();
        for (TrackInfo t : tracks) {
            if (t == null || t.unreadable || t.mime == null || !probe.canDecode(t.mime)) continue;
            usable.add(t);
        }
        if (usable.isEmpty()) return new Pick(null, 1, want);
        TrackInfo best = null;
        int bestScore = -1;
        for (TrackInfo t : usable) {
            String lang = normalize(t.language);
            int score = 0;
            if (!want.isEmpty() && lang.equals(want)) score += 10000;
            if (isAside(t)) {
                if (!want.isEmpty() || tracks.size() > 1) continue;
            }
            if (beatenInPlain(t, usable, request, want, !want.isEmpty() || tracks.size() > 1)) continue;
            score += rank(t, request, probe);
            if (score > bestScore) {
                bestScore = score;
                best = t;
            }
        }
        if (best == null) return new Pick(null, 1, want);
        String got = normalize(best.language);
        if (!want.isEmpty() && !got.equals(want)) {
            Pick fb = mainFallback(usable, usable.size() > 1, request);
            if (fb.track != null) return fb;
        }
        return new Pick(best, !want.isEmpty() && got.equals(want) ? 1 : 5, got);
    }

    /** Rule 1: the language the viewer is playing right now; a file without it reads its main track. */
    private static Pick pickSelected(List<TrackInfo> tracks, Request request, Probe probe) {
        String want = normalize(request.language);
        List<TrackInfo> usable = new ArrayList<>();
        for (TrackInfo t : tracks) {
            if (t == null || t.unreadable || t.mime == null || !probe.canDecode(t.mime)) continue;
            usable.add(t);
        }
        List<TrackInfo> same = matching(usable, want, usable.size() > 1);
        if (!same.isEmpty()) return new Pick(pickWithin(same, request), 1, want);
        return mainFallback(usable, usable.size() > 1, request);
    }

    /**
     * The player's track is unknown. Rule 1b is the language listen-while-playing heard on
     * this show; rule 2 is the show's remembered language; rule 2b is the detector's own
     * remembered language for the show; a file without any of them falls through to the next
     * rule instead of being skipped. Rule 3 is the app's configured preferred audio language
     * (a file without it falls through to the default flag, never skips); rule 4 is the
     * file's default-flagged track; then the previous episode's language (kept below the
     * default flag by contract); rule 5 is the first track that is not commentary. The same
     * rule ranks the target and every reference.
     */
    private static Pick pickFallback(List<TrackInfo> tracks, Request request, Probe probe) {
        List<TrackInfo> usable = new ArrayList<>();
        for (TrackInfo t : tracks) {
            if (t == null || t.unreadable || t.mime == null || !probe.canDecode(t.mime)) continue;
            usable.add(t);
        }
        if (usable.isEmpty()) return new Pick(null, 4, "");
        boolean many = usable.size() > 1;
        String heard = normalize(request.played);
        if (!heard.isEmpty()) {
            List<TrackInfo> same = matching(usable, heard, many);
            if (!same.isEmpty()) return new Pick(pickWithin(same, request), 1, heard);
        }
        String rem = normalize(request.remembered);
        if (!rem.isEmpty()) {
            List<TrackInfo> same = matching(usable, rem, many);
            if (!same.isEmpty()) return new Pick(pickWithin(same, request), 2, rem);
        }
        String det = normalize(request.detector);
        if (!det.isEmpty()) {
            List<TrackInfo> same = matching(usable, det, many);
            if (!same.isEmpty()) return new Pick(pickWithin(same, request), 2, det);
        }
        String prof = normalize(request.profile);
        if (!prof.isEmpty()) {
            List<TrackInfo> same = matching(usable, prof, many);
            if (!same.isEmpty()) return new Pick(pickWithin(same, request), 3, prof);
        }
        List<TrackInfo> def = new ArrayList<>();
        for (TrackInfo t : usable) {
            if (!t.isDefault || (isAside(t) && many)) continue;
            def.add(t);
        }
        def = withoutBeatenRaw(def, mains(usable, many), request);
        if (!def.isEmpty()) {
            TrackInfo t = pickWithin(def, request);
            return new Pick(t, 4, normalize(t.language));
        }
        String prev = normalize(request.language);
        if (!prev.isEmpty()) {
            List<TrackInfo> same = matching(usable, prev, many);
            if (!same.isEmpty()) {
                TrackInfo t = pickWithin(same, request);
                return new Pick(t, 2, normalize(t.language));
            }
        }
        TrackInfo first = firstMain(usable, many, request);
        return new Pick(first, 5, normalize(first.language));
    }

    /**
     * The file's main track when the wanted language is absent: the default-flagged track first
     * (channel layout, then file order), otherwise the first track that is not commentary or
     * description (the existing first-main step). A null track means no decodable audio at all.
     */
    private static Pick mainFallback(List<TrackInfo> usable, boolean many, Request request) {
        if (usable.isEmpty()) return new Pick(null, 4, "");
        List<TrackInfo> def = new ArrayList<>();
        for (TrackInfo t : usable) {
            if (!t.isDefault || (isAside(t) && many)) continue;
            def.add(t);
        }
        def = withoutBeatenRaw(def, mains(usable, many), request);
        if (!def.isEmpty()) {
            TrackInfo t = pickWithin(def, request);
            return new Pick(t, 4, normalize(t.language));
        }
        TrackInfo first = firstMain(usable, many, request);
        return new Pick(first, 5, normalize(first.language));
    }

    /** The first track that is not commentary or description (and not a raw PCM track a compressed one beats), else the first track. */
    private static TrackInfo firstMain(List<TrackInfo> usable, boolean many, Request request) {
        List<TrackInfo> mains = mains(usable, many);
        for (TrackInfo t : mains) {
            if (!beatenRaw(t, mains, request)) return t;
        }
        return usable.get(0);
    }

    private static List<TrackInfo> mains(List<TrackInfo> usable, boolean many) {
        List<TrackInfo> out = new ArrayList<>();
        for (TrackInfo t : usable) if (!(isAside(t) && many)) out.add(t);
        return out;
    }

    /**
     * Raw PCM costs about ten times the bytes to read, so it never wins over a usable compressed track that fits
     * the played channel layout at least as well (whatever the default flag, file order or codec cost); it wins
     * only when no such track exists in the pool. A compressed track in another language never beats it.
     */
    private static List<TrackInfo> withoutBeatenRaw(List<TrackInfo> pool, List<TrackInfo> among, Request request) {
        List<TrackInfo> out = new ArrayList<>();
        for (TrackInfo t : pool) if (!beatenRaw(t, among, request)) out.add(t);
        return out;
    }

    private static boolean beatenRaw(TrackInfo t, List<TrackInfo> among, Request request) {
        if (!PcmAudioDecoder.isRawMime(t.mime)) return false;
        for (TrackInfo c : among) {
            if (!PcmAudioDecoder.isRawMime(c.mime) && channelGap(c, request) <= channelGap(t, request)) return true;
        }
        return false;
    }

    /** The plain request scores language and rank together: raw PCM is beaten by a compressed track of the same language match. */
    private static boolean beatenInPlain(TrackInfo t, List<TrackInfo> usable, Request request, String want, boolean skipAside) {
        if (!PcmAudioDecoder.isRawMime(t.mime)) return false;
        boolean inLang = !want.isEmpty() && normalize(t.language).equals(want);
        for (TrackInfo c : usable) {
            if (PcmAudioDecoder.isRawMime(c.mime) || (skipAside && isAside(c))) continue;
            boolean cInLang = !want.isEmpty() && normalize(c.language).equals(want);
            if (cInLang == inLang && channelGap(c, request) <= channelGap(t, request)) return true;
        }
        return false;
    }

    /**
     * Exact-layout miss (0 when the played channel count is unknown or matches exactly, 1 otherwise).
     * AU-16 (au15#M3): a non-matching 6ch raw PCM track must not beat a compressed track on a 7.1
     * request just because |6-8| < |2-8|; raw PCM only survives a compressed track in the same pool
     * when raw PCM is an exact match for the played channel layout.
     */
    private static int channelGap(TrackInfo t, Request request) {
        return (request.channels > 0 && t.channels != request.channels) ? 1 : 0;
    }

    /** Tracks of one language (or a lone unlabeled track), dropping commentary and description while another track exists. */
    private static List<TrackInfo> matching(List<TrackInfo> usable, String want, boolean many) {
        List<TrackInfo> out = new ArrayList<>();
        for (TrackInfo t : usable) {
            String lang = normalize(t.language);
            if (!lang.equals(want) && (many || !lang.isEmpty())) continue;
            if (isAside(t) && many) continue;
            out.add(t);
        }
        return out;
    }

    /** Within one language: the played channel layout, then the default flag, then the first track. */
    private static TrackInfo pickWithin(List<TrackInfo> pool, Request request) {
        pool = withoutBeatenRaw(pool, pool, request);
        List<TrackInfo> lay = pool;
        if (request.channels > 0) {
            List<TrackInfo> exact = new ArrayList<>();
            for (TrackInfo t : pool) if (t.channels == request.channels) exact.add(t);
            if (!exact.isEmpty()) lay = exact;
        }
        for (TrackInfo t : lay) if (t.isDefault) return t;
        return lay.get(0);
    }

    private static final Pattern AD_TOKEN = Pattern.compile("\\bAD\\b", Pattern.CASE_INSENSITIVE);

    private static boolean isAside(TrackInfo t) {
        if (t.commentary || t.visualImpaired) return true;
        String name = t.name == null ? "" : t.name;
        String lower = name.toLowerCase(Locale.ROOT);
        // Commentary and audio description never win while another track exists.
        return lower.contains("commentary") || lower.contains("descripti")
                || (!name.isEmpty() && AD_TOKEN.matcher(name).find());
    }

    /** Channel closeness, decode cost, default flag and file order: everything but the language. */
    private static int rank(TrackInfo t, Request request, Probe probe) {
        int score = 0;
        if (request.channels > 0) score += 2000 - 300 * Math.min(6, Math.abs(t.channels - request.channels));
        if (probe.isSoftware(t.mime)) score += 200;
        score += MAX_COST - decodeCost(t);
        if (t.isDefault) score += 100;
        score += Math.max(0, 40 - t.number);
        return score;
    }

    /**
     * Why this track won, in the log's words: language match, channel closeness, then codec cost.
     * The same rule ranks every file, so the target and its references read the same track.
     */
    public static String reason(List<TrackInfo> tracks, TrackInfo picked, Request request) {
        if (picked == null || request == null) return "no-track";
        String want = normalize(request.language);
        String got = normalize(picked.language);
        String heard = normalize(request.played);
        String rem = normalize(request.remembered);
        String det = normalize(request.detector);
        String prof = normalize(request.profile);
        if (request.fallback()) {
            // Each remembered language names its own step; the profile names its own step;
            // otherwise only the first step can pick a default-flagged track, so the flag names the step.
            boolean lone = tracks != null && tracks.size() == 1 && got.isEmpty();
            String step = !heard.isEmpty() && (got.equals(heard) || lone) ? "played"
                    : !rem.isEmpty() && (got.equals(rem) || lone) ? "remembered"
                    : !det.isEmpty() && (got.equals(det) || lone) ? "detector"
                    : !prof.isEmpty() && (got.equals(prof) || lone) ? "profile"
                    : picked.isDefault ? "default-flag" : !want.isEmpty() && (got.equals(want) || lone) ? "previous-episode" : "first-main";
            String w = step.equals("played") ? heard
                    : step.equals("remembered") ? rem
                    : step.equals("detector") ? det
                    : step.equals("profile") ? prof
                    : step.equals("previous-episode") ? want : got;
            return "want=" + (w.isEmpty() ? "-" : w) + " via=" + step + " lang=" + (got.isEmpty() ? "-" : got)
                    + " ch=" + picked.channels + " codec=" + picked.mime;
        }
        boolean loneUnlabeled = tracks != null && tracks.size() == 1 && got.isEmpty();
        String via = SELECTED.equals(request.source) ? "player-selected" : "request";
        if (!want.isEmpty() && !got.equals(want) && !loneUnlabeled) via = "fallback-lang";
        return "want=" + (want.isEmpty() ? "-" : want) + " via=" + via
                + " " + describe(picked, request, want, got);
    }

    private static String describe(TrackInfo picked, Request request, String want, String got) {
        if (!want.isEmpty() && got.equals(want)) {
            StringBuilder b = new StringBuilder("lang=" + got);
            if (request.channels > 0) b.append(picked.channels == request.channels ? " ch-match=" + picked.channels : " ch=" + picked.channels + "-vs-" + request.channels);
            else b.append(" ch=" + picked.channels);
            return b.append(" codec=" + picked.mime).toString();
        }
        if (want.isEmpty()) return "no-want ch=" + picked.channels + " codec=" + picked.mime;
        return "lang-fallback ch=" + picked.channels + " codec=" + picked.mime;
    }

    /** One log line per file: the chosen track's language, rule, index and channel layout. */
    public static String pickLine(Pick pick, TrackInfo track) {
        if (pick == null || track == null) return "audio pick lang=- rule=0 idx=-1 ch=0";
        String lang = pick.language.isEmpty() ? "-" : pick.language;
        return "audio pick lang=" + lang + " rule=" + pick.rule + " idx=" + track.number + " ch=" + track.channels;
    }

    /**
     * Rough work to decode a track, so among tracks of one language the cheapest wins even over the
     * default flag: a stereo AC3 beats 7.1 TrueHD. One step outweighs the default flag and the track order.
     * E-AC3 ranks cheapest: on the Streamer the viewer plays the main E-AC3 track, and the job must
     * read that same track, not a same-layout dub in a cheaper codec.
     */
    static int decodeCost(TrackInfo t) {
        int perChannel;
        switch (t.mime) {
            case "audio/eac3":
                perChannel = 30;
                break;
            case "audio/true-hd":
                perChannel = 240;
                break;
            case "audio/vnd.dts":
            case "audio/flac":
                perChannel = 120;
                break;
            default:
                perChannel = 60;
        }
        return perChannel * Math.max(1, Math.min(8, t.channels));
    }

    /** ISO 639-1, 639-2/B, 639-2/T and BCP 47 forms all map to one lower-case code; und and empty to "". */
    public static String normalize(String language) {
        if (language == null) return "";
        String l = language.replace("\u0000", "").trim().toLowerCase(Locale.ROOT);
        int dash = l.indexOf('-');
        if (dash > 0) l = l.substring(0, dash);
        if (l.isEmpty() || l.equals("und") || l.equals("mis") || l.equals("zxx") || l.equals("mul")) return "";
        if (l.length() == 2) {
            try {
                l = new Locale(l).getISO3Language();
            } catch (RuntimeException unknown) {
                return l;
            }
        }
        switch (l) {
            case "ger": return "deu";
            case "fre": return "fra";
            case "chi": return "zho";
            case "dut": return "nld";
            case "gre": return "ell";
            case "per": return "fas";
            case "cze": return "ces";
            case "rum": return "ron";
            case "slo": return "slk";
            case "ice": return "isl";
            case "may": return "msa";
            case "baq": return "eus";
            case "arm": return "hye";
            case "bur": return "mya";
            case "geo": return "kat";
            case "mac": return "mkd";
            case "mao": return "mri";
            case "tib": return "bod";
            case "wel": return "cym";
            case "alb": return "sqi";
            default: return l;
        }
    }
}
