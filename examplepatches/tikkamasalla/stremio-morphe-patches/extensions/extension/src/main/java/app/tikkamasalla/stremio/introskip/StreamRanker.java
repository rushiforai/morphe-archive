package app.tikkamasalla.stremio.introskip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ranks Stremio video streams using pure Java 8 according to user preference rules.
 */
public final class StreamRanker {

    private StreamRanker() {
        // Utility class
    }

    /**
     * Input stream model representing a single Stremio stream candidate.
     */
    public static final class Stream {
        public final String name;
        public final String title;
        public final String url;
        public final String addonName;
        /** File the addon selected inside a pack (Torrentio behaviorHints.filename); "" when not given. */
        public final String fileName;

        public Stream(String name, String title, String url, String addonName) {
            this(name, title, url, addonName, "");
        }

        public Stream(String name, String title, String url, String addonName, String fileName) {
            this.name = name != null ? name : "";
            this.title = title != null ? title : "";
            this.url = url;
            this.addonName = addonName != null ? addonName : "";
            this.fileName = fileName != null ? fileName : "";
        }

        @Override
        public String toString() {
            String cleanName = name.replace("\n", " | ");
            String firstTitleLine = title.split("\\r?\\n", 2)[0];
            return "[" + cleanName + "] " + firstTitleLine;
        }
    }

    /**
     * Ranked stream result containing the original stream, numerical score, and human-readable reason.
     */
    public static final class Ranked {
        public final Stream stream;
        public final long score;
        public final String reason;
        public final ParsedMeta meta;
        /** What the rank() call that produced this saw and skipped; null for a Ranked built by hand. */
        public final Seen seen;

        public Ranked(Stream stream, long score, String reason, ParsedMeta meta) {
            this(stream, score, reason, meta, null);
        }

        Ranked(Stream stream, long score, String reason, ParsedMeta meta, Seen seen) {
            this.stream = stream;
            this.score = score;
            this.reason = reason;
            this.meta = meta;
            this.seen = seen;
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "Score: %13d | %s | Reason: %s", score, stream, reason);
        }
    }

    /** A stream rank() skipped, with the reason the pick log shows. */
    public static final class Dropped {
        /** Reason for an episode mismatch; the log adds the parsed and wanted numbers. */
        static final String EPISODE = "episode";

        public final Stream stream;
        /** "episode", "warning-card" or "bad-source(LABEL)". */
        public final String reason;

        Dropped(Stream stream, String reason) {
            this.stream = stream;
            this.reason = reason;
        }
    }

    /** The empty answer of rank() when every candidate was dropped: carries the Seen so the pick log can still explain it. */
    static final class NoneRanked extends java.util.AbstractList<Ranked> {
        final Seen seen;

        NoneRanked(Seen seen) {
            this.seen = seen;
        }

        @Override
        public Ranked get(int index) {
            throw new IndexOutOfBoundsException(String.valueOf(index));
        }

        @Override
        public int size() {
            return 0;
        }
    }

    /** Everything one rank() call was given and what it skipped: the pick log reads it through Ranked.seen. */
    public static final class Seen {
        public final int total;
        public final List<Dropped> dropped;
        public final boolean movie;
        public final int reqSeason;
        public final int reqEpisode;
        public final int absEpisode;

        Seen(int total, List<Dropped> dropped, boolean movie, int reqSeason, int reqEpisode, int absEpisode) {
            this.total = total;
            this.dropped = dropped;
            this.movie = movie;
            this.reqSeason = reqSeason;
            this.reqEpisode = reqEpisode;
            this.absEpisode = absEpisode;
        }
    }

    /**
     * Plain static default for the only-cached-list setting, readable and writable in tests
     * (no Android needed): true matches the shipped default (an unlabeled row counts as
     * cached). Production refreshes it from the real preferences wherever a Context is at
     * hand (OneAheadTrigger.runInWorker) before the no-Context row producers below run; the
     * Context-taking paths (NextPrep.run0, chapterSwap, fallbackLink, StreamAutoPick) read
     * the preferences directly and never consult this field.
     */
    public static volatile boolean sOnlyCachedDefault = true;

    /**
     * What one row is known about its cached state: a known cached badge, a known
     * not-cached badge, or neither. An unlabeled row is UNKNOWN: with the
     * only-cached-list setting on it counts as cached (as before); with the setting
     * off only KNOWN_CACHED rows are used for background work.
     */
    public static final int UNKNOWN = 0;
    public static final int KNOWN_CACHED = 1;
    public static final int KNOWN_UNCACHED = 2;

    /**
     * Parsed metadata extracted from stream fields.
     */
    public static final class ParsedMeta {
        public final int resolution;
        public final boolean aiUpscale;
        public final long sizeBytes;
        public final String sizeDisplay;
        public final boolean hdr;
        public final boolean dolbyVision;
        public final String hdrLabel;
        public final boolean cached;
        /** One of {@link #UNKNOWN}, {@link #KNOWN_CACHED}, {@link #KNOWN_UNCACHED}. */
        public final int cacheState;
        public final boolean badSource;
        public final String badSourceLabel;
        public final boolean remux;
        public final String codec;
        public final int codecRank;
        public final int seeders;
        /** First explicit 4-digit production year the row declares (1900-2099); 0 when it declares none. */
        public final int year;
        /** True when the row is explicitly marked as a dub (DUB/DUBBED token). */
        public final boolean dub;
        /** Language prefix of the dub marker ("RUS" in "RUS.DUB"); "" when the marker names none. */
        public final String dubLang;

        ParsedMeta(
                int resolution,
                boolean aiUpscale,
                long sizeBytes,
                String sizeDisplay,
                boolean hdr,
                boolean dolbyVision,
                String hdrLabel,
                boolean cached,
                int cacheState,
                boolean badSource,
                String badSourceLabel,
                boolean remux,
                String codec,
                int codecRank,
                int seeders) {
            this(resolution, aiUpscale, sizeBytes, sizeDisplay, hdr, dolbyVision, hdrLabel, cached,
                    cacheState, badSource, badSourceLabel, remux, codec, codecRank, seeders, 0, false, "");
        }

        ParsedMeta(
                int resolution,
                boolean aiUpscale,
                long sizeBytes,
                String sizeDisplay,
                boolean hdr,
                boolean dolbyVision,
                String hdrLabel,
                boolean cached,
                int cacheState,
                boolean badSource,
                String badSourceLabel,
                boolean remux,
                String codec,
                int codecRank,
                int seeders,
                int year,
                boolean dub,
                String dubLang) {
            this.resolution = resolution;
            this.aiUpscale = aiUpscale;
            this.sizeBytes = sizeBytes;
            this.sizeDisplay = sizeDisplay;
            this.hdr = hdr;
            this.dolbyVision = dolbyVision;
            this.hdrLabel = hdrLabel;
            this.cached = cached;
            this.cacheState = cacheState;
            this.badSource = badSource;
            this.badSourceLabel = badSourceLabel;
            this.remux = remux;
            this.codec = codec;
            this.codecRank = codecRank;
            this.seeders = seeders;
            this.year = year;
            this.dub = dub;
            this.dubLang = dubLang == null ? "" : dubLang;
        }
    }

    // Token boundary helpers that work around dots, underscores, brackets, hyphens, spaces, and emojis
    private static final String B_START = "(?<![A-Za-z0-9])";
    private static final String B_END = "(?![A-Za-z0-9])";

    // AI Upscale label (includes common "upcale" typo). It is only a label: a release counts as 4K
    // solely through an explicit 2160/4K token below, never through "upscaled" or "UHD" alone.
    private static final Pattern AI_UPSCALE_PATTERN = Pattern.compile(
            B_START + "(?:ai[\\s._-]*upscal(?:e|ed|ing)?|upscal(?:e|ed|ing)?|ai[\\s._-]*upcale|upcale|ai[\\s._-]*4k)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // AI-upscaled release marker for the ranking tie-break (conservative, see hasAiUpscaleMarker): the words
    // "AI Upscale(d)", "Upscaled", "AI Enhanced". The release group "AI-Raws" is NOT one of them.
    private static final Pattern AI_PHRASE_PATTERN = Pattern.compile(
            B_START + "(?:ai[\\s._-]*(?:upscal(?:e|ed)|enhanced)|upscaled)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern TAG_SEPARATORS = Pattern.compile("[|,;\u2022\u00b7/]");

    /**
     * True when the row carries an AI-upscale marker: one of the phrases above in the addon name, the description
     * or the file name, or a standalone visual tag "AI" on a line of the name or description. A tag counts only
     * when it is the whole line or one whole element of a line split at | , ; / and bullets (emoji and symbols
     * around it ignored), written in capitals: "AI-Raws", "[AI]", "A.I.", "Dubai" and "AI Love You" do not count.
     */
    static boolean hasAiUpscaleMarker(Stream s) {
        try {
            String name = s.name != null ? s.name : "";
            String title = s.title != null ? s.title : "";
            String file = s.fileName != null ? s.fileName : "";
            if (AI_PHRASE_PATTERN.matcher(name).find() || AI_PHRASE_PATTERN.matcher(title).find()
                    || AI_PHRASE_PATTERN.matcher(file).find()) {
                return true;
            }
            return hasAiTag(name) || hasAiTag(title);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasAiTag(String text) {
        for (String line : text.split("\\r?\\n")) {
            for (String part : TAG_SEPARATORS.split(line)) {
                if ("AI".equals(trimSymbols(part))) return true;
            }
        }
        return false;
    }

    /** Trims white space and leading/trailing symbols, emoji and variation selectors (not letters, digits, brackets or hyphens). */
    private static String trimSymbols(String t) {
        int a = 0, b = t.length();
        while (a < b) {
            int cp = t.codePointAt(a);
            if (!isDecoration(cp)) break;
            a += Character.charCount(cp);
        }
        while (b > a) {
            int cp = t.codePointBefore(b);
            if (!isDecoration(cp)) break;
            b -= Character.charCount(cp);
        }
        return t.substring(a, b);
    }

    private static boolean isDecoration(int cp) {
        if (Character.isWhitespace(cp) || Character.isSpaceChar(cp)) return true;
        int type = Character.getType(cp);
        return type == Character.OTHER_SYMBOL || type == Character.MODIFIER_SYMBOL || type == Character.FORMAT
                || type == Character.NON_SPACING_MARK || type == Character.SURROGATE || type == Character.ENCLOSING_MARK;
    }

    // Resolution patterns
    private static final Pattern RES_4320_PATTERN = Pattern.compile(
            B_START + "(?:\\d{3,4}[x\u00d7])?(?:4320[pi]?|8k)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern RES_2160_PATTERN = Pattern.compile(
            B_START + "(?:\\d{3,4}x)?(?:2160p?|4k)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern RES_1440_PATTERN = Pattern.compile(
            B_START + "(?:1440p?|2k|qhd)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern RES_1080_PATTERN = Pattern.compile(
            B_START + "(?:\\d{3,4}x)?(?:1080[pi]?|fhd)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern RES_720_PATTERN = Pattern.compile(
            B_START + "(?:720[pi]?)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern RES_480_PATTERN = Pattern.compile(
            B_START + "(?:480[pi]?|576[pi]?|540p?|400p?|360p?|sd)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // Size patterns (prioritize floppy disk emoji 💾 if present, otherwise general size token)
    private static final Pattern DISK_EMOJI_SIZE_PATTERN = Pattern.compile(
            "\uD83D\uDCBE\\s*(\\d+(?:\\.\\d+)?)\\s*(TiB|TB|GiB|GB|MiB|MB|KiB|KB)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern GENERAL_SIZE_PATTERN = Pattern.compile(
            B_START + "(\\d+(?:\\.\\d+)?)\\s*(TiB|TB|GiB|GB|MiB|MB|KiB|KB)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // HDR & Dolby Vision patterns
    private static final Pattern DV_PATTERN = Pattern.compile(
            B_START + "(?:dv|dovi|dolby[\\s._-]*vision)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern HDR10_PLUS_PATTERN = Pattern.compile(
            B_START + "hdr10\\+" + "(?![A-Za-z0-9])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern HDR_PATTERN = Pattern.compile(
            B_START + "(?:hdr10|hdr)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // Cached & Uncached Debrid markers: an explicit [XX download] badge, a bracketed service
    // badge ending in DL or download ([TORBOX DL], [RD download]), the hourglass, a cross mark,
    // or a bare "uncached" word. A bare "download" alone is never a mark.
    private static final Pattern UNCACHED_MARKER_PATTERN = Pattern.compile(
            "(?:\\[\\s*(?:rd|tb|ad|pm|dl|oc|ed)\\s+download\\s*\\]"
                    + "|\\[\\s*[A-Za-z0-9+._-]+\\s+(?:dl|download)\\s*\\]"
                    + "|\u23F3|\u274C|" + B_START + "uncached" + B_END + ")",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern CACHED_MARKER_PATTERN = Pattern.compile(
            "(?:\\[\\s*(?:rd|tb|ad|pm|dl|oc|ed)\\s*\\+\\s*\\]|\u26A1|" + B_START + "(?:cached|instant)" + B_END + ")",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern DEBRID_ADDON_PATTERN = Pattern.compile(
            B_START + "(?:torbox|real[\\s._-]*debrid|all[\\s._-]*debrid|premiumize|debrid|torrentio|comet|mediafusion|knightcrawler|jackettio|stremthru|aiostreams|sootio|orion|easynews|debridio|nzbdav|usenet|rd|tb|ad|pm)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // Bad source patterns (exclude bare "ts" so .ts containers and [TS] anime typesetting tags are not dropped)
    private static final Pattern BAD_SOURCE_PATTERN = Pattern.compile(
            B_START + "(hdcams?|camrip|cams?|hdts|tsrip|telesync|telecine|tcrip|tc|screeners?|dvdscr|bdscr|scr|r5|korsub|3d|sample)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    // SP-66 clip words, word-bounded ("Samples" never matches "sample"). Pure.
    private static final Pattern SP66_CLIP_PATTERN = Pattern.compile(
            B_START + "(?:sample|preview|trailer|teaser|promo|extra|featurette)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    public static boolean isSampleClipText(String text) {
        try {
            return text != null && SP66_CLIP_PATTERN.matcher(text).find();
        } catch (Throwable ignored) {
            return false;
        }
    }

    // SP-66 owner-rule tag: S01E02 (also S01E02E03), 1x02, Episode/Ep N. Pure.
    private static final Pattern SP66_EP_TAG_PATTERN = Pattern.compile(
            B_START + "(?:S\\d{1,2}E\\d{1,3}(?:E\\d{1,3})*|\\d{1,2}x\\d{2}|(?:episode|ep)\\s*\\d{1,4})" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    /** Dots/underscores/dashes as spaces, collapsed, trimmed. Pure. */
    static String sp66NormalizeTitle(String s) {
        try {
            if (s == null) return "";
            return s.replace('.', ' ').replace('_', ' ').replace('-', ' ').replaceAll("\\s+", " ").trim();
        } catch (Throwable ignored) { return ""; }
    }

    /** Show title: text before the playing item's episode tag, else the whole hint. Pure. */
    static String sp66ShowTitleOf(String showHint) {
        try {
            if (showHint == null) return "";
            Matcher m = SP66_EP_TAG_PATTERN.matcher(showHint);
            return sp66NormalizeTitle(m.find() ? showHint.substring(0, m.start()) : showHint);
        } catch (Throwable ignored) { return ""; }
    }

    /** Owner rule: tag in rowText -> scan tail; no tag -> strip leading show, scan rest; else fail open. Pure. */
    public static boolean isSampleClipRow(String rowText, String showHint) {
        try {
            if (rowText == null) return false;
            Matcher m = SP66_EP_TAG_PATTERN.matcher(rowText);
            if (m.find()) return isSampleClipText(rowText.substring(m.end()));
            String show = sp66ShowTitleOf(showHint);
            if (show.isEmpty()) return false;
            String normRow = sp66NormalizeTitle(rowText);
            String lowRow = normRow.toLowerCase(java.util.Locale.ROOT);
            String lowShow = show.toLowerCase(java.util.Locale.ROOT);
            if (!lowRow.startsWith(lowShow)) return false;
            if (lowRow.length() > lowShow.length() && Character.isLetterOrDigit(lowRow.charAt(lowShow.length()))) return false;
            return isSampleClipText(normRow.substring(show.length()));
        } catch (Throwable ignored) { return false; }
    }

    // Bare "TS" is a telesync only next to a resolution (upper case, so "1080p.ts" the container is not
    // hit) or a codec ("1080p TS x264"); elsewhere it is a container or an anime typesetting tag.
    private static final Pattern TS_CONTEXT_PATTERN = Pattern.compile(
            "(?:" + B_START + "(?:480|576|720|1080|2160|4320)p?[\\s._-]+(?-i:(TS))" + B_END
                    + "|" + B_START + "(ts)[\\s._-]+(?:x26[45]|h[._-]?26[45]|xvid|hevc|avc)" + B_END + ")",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // Remux and Codecs
    private static final Pattern REMUX_PATTERN = Pattern.compile(
            B_START + "remux" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern AV1_PATTERN = Pattern.compile(
            B_START + "av1" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern HEVC_PATTERN = Pattern.compile(
            B_START + "(?:hevc|h[ ._-]?265|x265)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern H264_PATTERN = Pattern.compile(
            B_START + "(?:avc|h[ ._-]?264|x264)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // Seeders pattern (👤 45 or Seeds: 45)
    private static final Pattern SEEDERS_PATTERN = Pattern.compile(
            "(?:\uD83D\uDC64\\s*(\\d+)|" + B_START + "seeds?[\\s:]*(\\d+)" + B_END + ")",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // Production year a release declares ("Utopia.2020.S01E02", "Show (2013) S01E02"): a 4-digit
    // 1900-2099 token. Resolutions never match (1080/2160 do not start with 19/20); episode
    // numbers never reach 1900 (see resolutionOrYear and the ANIME_EP_PATTERN year skip).
    // A token glued to a size unit ("2000 MB"), a rate ("2000 kbps", "2000 fps") or a "×"
    // resolution ("1920×1080") is a size, never a year.
    private static final Pattern YEAR_PATTERN = Pattern.compile(
            B_START + "((?:19|20)\\d{2})" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern YEAR_SIZE_GUARD = Pattern.compile(
            "\\s*(?:(?:TiB|TB|GiB|GB|MiB|MB|KiB|KB|kbps|fps)" + B_END + "|×)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    // Explicit dub marker: a standalone DUB/DUBBED/REDUB token ("RUS.DUB", "Hindi Dubbed",
    // "Show.S01E02.DUB.1080p"). "Dubai" and "redubs" used as words do not match. A 2-4 letter
    // token right before the marker names the dub language ("RUS" in "RUS.DUB").
    private static final Pattern DUB_MARKER_PATTERN = Pattern.compile(
            B_START + "(?:redub(?:bed)?|dubs?(?:bed)?)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );
    private static final Pattern DUB_LANG_PATTERN = Pattern.compile(
            B_START + "([A-Za-z]{2,4})[\\s._-]+(?:redub(?:bed)?|dubs?(?:bed)?)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    /**
     * First production year declared in text, 0 when none: the first standalone 1900-2099 token
     * that is not a size ("2000 MB") and not a future title year (past currentYear+1, e.g. 2049
     * in "Blade Runner 2049"). Mirrors the reference side
     * ({@code OneAheadSmallRef.nameYear}): resolutions and episode numbers can never match.
     */
    static int firstYearIn(String text) {
        try {
            if (text == null) return 0;
            int cap = currentYearPlusOne();
            Matcher m = YEAR_PATTERN.matcher(text);
            while (m.find()) {
                if (YEAR_SIZE_GUARD.matcher(text.substring(m.end())).lookingAt()) continue;
                int y = Integer.parseInt(m.group(1));
                if (y > cap) continue;
                return y;
            }
            return 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Current calendar year + 1 (release years never lie past next year); 2099 when unknown. */
    static int currentYearPlusOne() {
        try {
            int y = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) + 1;
            return y >= 1900 && y <= 2099 ? y : 2099;
        } catch (Throwable ignored) {
            return 2099;
        }
    }

    /** All plausible production years declared in text, in order (sizes and future years skipped). */
    static java.util.List<Integer> allYearsIn(String text) {
        java.util.List<Integer> out = new java.util.ArrayList<Integer>();
        try {
            if (text == null) return out;
            int cap = currentYearPlusOne();
            Matcher m = YEAR_PATTERN.matcher(text);
            while (m.find()) {
                if (YEAR_SIZE_GUARD.matcher(text.substring(m.end())).lookingAt()) continue;
                int y = Integer.parseInt(m.group(1));
                if (y > cap) continue;
                if (!out.contains(Integer.valueOf(y))) out.add(Integer.valueOf(y));
            }
        } catch (Throwable ignored) {
            // Partial list stands.
        }
        return out;
    }

    /** All plausible years a row declares (addon name, first title line, selected file name). */
    static java.util.List<Integer> releaseYears(Stream stream) {
        java.util.List<Integer> out = new java.util.ArrayList<Integer>();
        try {
            if (stream == null) return out;
            for (String part : new String[] {stream.name,
                    stream.title == null ? "" : stream.title.split("\\r?\\n", 2)[0], stream.fileName}) {
                for (Integer y : allYearsIn(part)) if (!out.contains(y)) out.add(y);
            }
        } catch (Throwable ignored) {
            // Partial list stands.
        }
        return out;
    }

    /**
     * PK-01 #1: the row names another year than the catalogue. A year that is a word of the catalogue
     * title ("1923", "Wonder Woman 1984") is the title, not a release year, unless it is the catalogue
     * year itself, so a row naming only title years has no year (exactly as a year-less row).
     */
    static boolean yearMismatch(Stream stream, int wantedYear, String catalogueName) {
        if (wantedYear <= 0) return false;
        java.util.List<Integer> years = releaseYears(stream);
        if (catalogueName != null) years.removeAll(allYearsIn(YEAR_SUFFIX.matcher(catalogueName).replaceAll("")));
        return !years.isEmpty() && !yearMatches(stream, wantedYear);
    }

    /** True when any plausible year the row declares equals the catalogue year. */
    static boolean yearMatches(Stream stream, int wantedYear) {
        try {
            if (wantedYear <= 0) return true;
            for (Integer y : releaseYears(stream)) if (y.intValue() == wantedYear) return true;
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** First production year the row declares (addon name, first title line, selected file name). */
    static int releaseYear(Stream stream) {
        try {
            if (stream == null) return 0;
            int y = firstYearIn(stream.name);
            if (y > 0) return y;
            String title = stream.title == null ? "" : stream.title.split("\\r?\\n", 2)[0];
            y = firstYearIn(title);
            if (y > 0) return y;
            return firstYearIn(stream.fileName);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** True when the row carries an explicit dub marker (DUB/DUBBED/REDUB token). */
    static boolean hasDubMarker(Stream stream) {
        try {
            if (stream == null) return false;
            String text = (stream.name == null ? "" : stream.name) + "\n"
                    + (stream.title == null ? "" : stream.title) + "\n"
                    + (stream.fileName == null ? "" : stream.fileName);
            return DUB_MARKER_PATTERN.matcher(text).find();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Language prefix of the row's dub marker ("RUS" in "RUS.DUB", "Hindi" in "Hindi Dubbed");
     * "" when the marker names none ("Show.S01E02.DUB.1080p").
     */
    static String dubLangOf(Stream stream) {
        try {
            if (stream == null) return "";
            String text = (stream.name == null ? "" : stream.name) + "\n"
                    + (stream.title == null ? "" : stream.title.split("\\r?\\n", 2)[0]) + "\n"
                    + (stream.fileName == null ? "" : stream.fileName);
            Matcher m = DUB_LANG_PATTERN.matcher(text);
            if (m.find()) return m.group(1).toUpperCase(Locale.ROOT);
            return "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * Production year of a raw catalogue meta name ("Utopia (2020)" gives 2020): the same
     * trailing year suffix {@link #normalizeTitle} callers strip before matching, so a stripped
     * year is catalogue metadata, never part of the title. 0 when the name carries none.
     */
    public static int metaYearOfName(String rawName) {
        try {
            if (rawName == null) return 0;
            Matcher m = Pattern.compile("\\s*[(\\[]\\s*((?:19|20)\\d{2})[^)\\]]*[)\\]]\\s*$")
                    .matcher(rawName);
            if (m.find()) return Integer.parseInt(m.group(1));
            return 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Production year of a catalogue release-date string ("2013-04-05" gives 2013) or a bare
     * year (2020); 0 when it names none. Long pure-digit strings are skipped (an epoch
     * timestamp is not a year).
     */
    public static int yearOfReleased(String released) {
        try {
            if (released == null) return 0;
            String t = released.trim();
            if (t.length() == 0) return 0;
            if (t.matches("\\d+")) {
                if (t.length() != 4) return 0;
                int y = Integer.parseInt(t);
                return y >= 1900 && y <= 2099 ? y : 0;
            }
            return firstYearIn(t);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    // Common dub-language spellings to ISO 639-3, mirroring the reference side's language table.
    private static final java.util.Map<String, String> DUB_LANGS = new java.util.HashMap<String, String>();
    static {
        String[][] t = {
            {"rus", "rus"}, {"russian", "rus"}, {"ru", "rus"},
            {"ukr", "ukr"}, {"ukrainian", "ukr"}, {"uk", "ukr"},
            {"spa", "spa"}, {"spanish", "spa"}, {"espanol", "spa"}, {"esp", "spa"},
            {"latino", "spa"}, {"castellano", "spa"}, {"es", "spa"},
            {"fra", "fra"}, {"french", "fra"}, {"truefrench", "fra"},
            {"vf", "fra"}, {"vff", "fra"}, {"vfq", "fra"}, {"fre", "fra"}, {"fr", "fra"},
            {"deu", "deu"}, {"german", "deu"}, {"deutsch", "deu"}, {"ger", "deu"}, {"de", "deu"},
            {"ita", "ita"}, {"italian", "ita"}, {"it", "ita"},
            {"por", "por"}, {"portuguese", "por"}, {"dublado", "por"}, {"pt", "por"}, {"br", "por"},
            {"pol", "pol"}, {"polish", "pol"}, {"lektor", "pol"}, {"pl", "pol"},
            {"eng", "eng"}, {"english", "eng"}, {"en", "eng"},
            {"jpn", "jpn"}, {"japanese", "jpn"}, {"jap", "jpn"}, {"ja", "jpn"},
            {"kor", "kor"}, {"korean", "kor"}, {"ko", "kor"},
            {"zho", "zho"}, {"chinese", "zho"}, {"mandarin", "zho"}, {"cantonese", "zho"},
            {"chi", "zho"}, {"zh", "zho"},
            {"hin", "hin"}, {"hindi", "hin"}, {"hi", "hin"},
            {"fin", "fin"}, {"finnish", "fin"}, {"fi", "fin"}, {"suomi", "fin"},
            {"tam", "tam"}, {"tamil", "tam"}, {"ta", "tam"},
            {"tel", "tel"}, {"telugu", "tel"}, {"ara", "ara"}, {"arabic", "ara"}, {"ar", "ara"},
            {"tur", "tur"}, {"turkish", "tur"}, {"tr", "tur"},
            {"ces", "ces"}, {"czech", "ces"}, {"cs", "ces"},
            {"hun", "hun"}, {"hungarian", "hun"}, {"hu", "hun"},
            {"nld", "nld"}, {"dutch", "nld"}, {"nl", "nld"},
        };
        for (String[] e : t) DUB_LANGS.put(e[0], e[1]);
    }

    /** Normalised ISO 639-3 of a language spelling ("JA" gives "jpn"); "" when unknown. */
    static String normalizeLang(String language) {
        try {
            if (language == null) return "";
            String l = language.trim().toLowerCase(Locale.ROOT);
            if (l.length() == 0) return "";
            String hit = DUB_LANGS.get(l);
            if (hit != null) return hit;
            if (l.length() == 2) {
                try {
                    String iso3 = new Locale(l).getISO3Language();
                    if (iso3 != null && iso3.length() == 3) return iso3.toLowerCase(Locale.ROOT);
                } catch (Throwable ignored) {
                    // Unknown two-letter code: fall through.
                }
            }
            return "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * True when an explicit-dub row counts as a FOREIGN dub against the catalogue original
     * language: without a known original language every explicit dub counts (the J pin); with
     * one, a dub in that same language does not (an ENG dub of an English show is its audio).
     */
    public static boolean foreignDub(boolean dub, String dubLang, String originalLang) {
        if (!dub) return false;
        String want = normalizeLang(originalLang);
        if (want.length() == 0) return true;
        String have = normalizeLang(dubLang);
        return have.length() == 0 || !have.equals(want);
    }

    /**
     * Returns the highest-ranked stream, or null if the input list is null or empty.
     */
    public static Stream best(List<Stream> streams, boolean isMovie) {
        List<Ranked> ranked = rank(streams, isMovie);
        return ranked.isEmpty() ? null : ranked.get(0).stream;
    }

    /**
     * Ranks the given streams best-first according to the user's hierarchy of rules.
     * Bad sources are excluded unless every stream in the input list is a bad source.
     */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie) {
        return rank(streams, isMovie, 0, 0);
    }

    /**
     * Same as {@link #rank(List, boolean)} for a requested episode. A stream whose text names an
     * explicit season or episode that differs from the request (S04E02, 1x05, E1100, " - 1100 ")
     * is dropped; streams without explicit numbers are kept. Pass season 0 when the season is
     * unknown (kitsu ids) and episode 0 to disable the check.
     */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie, int reqSeason, int reqEpisode) {
        return rank(streams, isMovie, reqSeason, reqEpisode, 0);
    }

    /**
     * Same as {@link #rank(List, boolean, int, int)} with the requested episode's absolute number
     * ({@link #absoluteEpisode}, 0 = unknown): a release that numbers its episodes without a season
     * ("Show - 27") also matches when that number is the absolute one.
     */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie, int reqSeason, int reqEpisode,
                                    int absEpisode) {
        return rank(streams, isMovie, reqSeason, reqEpisode, absEpisode, DecodeLimit.DEFAULT);
    }

    /**
     * Same as {@link #rank(List, boolean, int, int, int)} with a device decode-height limit.
     * Candidates whose stated height exceeds the limit for their codec (or the largest limit when
     * the codec is unknown) are ranked below every playable candidate, never removed.
     */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie, int reqSeason, int reqEpisode,
                                    int absEpisode, DecodeLimit decodeLimit) {
        return rank(streams, isMovie, reqSeason, reqEpisode, absEpisode, decodeLimit, 0, null, null);
    }

    /**
     * Same as {@link #rank(List, boolean, int, int, int, DecodeLimit)} with the catalogue's
     * production year and original audio language (both optional, 0/null when unknown): a row
     * whose explicit year contradicts a known catalogue year, and an explicit dub in a language
     * other than the known original, rank below matching rows. Both demote, never drop: with a
     * stale catalogue or a dub-only list the pick still plays the same file as before.
     */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie, int reqSeason, int reqEpisode,
                                    int absEpisode, DecodeLimit decodeLimit, int wantedYear, String originalLang) {
        return rank(streams, isMovie, reqSeason, reqEpisode, absEpisode, decodeLimit, wantedYear, originalLang, null);
    }

    /**
     * Same as {@link #rank(List, boolean, int, int, int, DecodeLimit)} with the viewer's preferred
     * audio language (ISO 639-1/639-2/BCP-47, null/empty defaults to English). Streams whose text or
     * flags declare an unwanted foreign dub (such as Portuguese or Russian) are demoted below unmarked,
     * preferred-language, and original East Asian releases, never removed.
     */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie, int reqSeason, int reqEpisode,
                                    int absEpisode, DecodeLimit decodeLimit, String preferredAudioLang) {
        return rank(streams, isMovie, reqSeason, reqEpisode, absEpisode, decodeLimit, 0, null, preferredAudioLang);
    }

    /**
     * Full ranking: catalogue year + original language (PK-01 wrong-cut guard) and preferred
     * audio language (PK-06 foreign-dub guard). Every guard demotes, never drops.
     */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie, int reqSeason, int reqEpisode,
                                    int absEpisode, DecodeLimit decodeLimit, int wantedYear, String originalLang,
                                    String preferredAudioLang) {
        return rank(streams, isMovie, reqSeason, reqEpisode, absEpisode, decodeLimit, wantedYear, originalLang,
                preferredAudioLang, null);
    }

    /** As above with the catalogue name (raw or normalised; null = unknown): its own year words are not release years (PK-01 #1). */
    public static List<Ranked> rank(List<Stream> streams, boolean isMovie, int reqSeason, int reqEpisode,
                                    int absEpisode, DecodeLimit decodeLimit, int wantedYear, String originalLang,
                                    String preferredAudioLang, String catalogueName) {
        if (streams == null || streams.isEmpty()) {
            return Collections.emptyList();
        }

        List<Candidate> allCandidates = new ArrayList<Candidate>(streams.size());
        List<Candidate> goodCandidates = new ArrayList<Candidate>(streams.size());
        List<Dropped> skipped = new ArrayList<Dropped>();
        int seenCount = 0;

        for (Stream s : streams) {
            if (s == null) {
                continue;
            }
            seenCount++;
            int kind = EP_UNKNOWN;
            if (!isMovie && reqEpisode > 0) {
                kind = episodeKind(s, reqSeason, reqEpisode, absEpisode);
                if (kind == EP_REJECT) {
                    skipped.add(new Dropped(s, Dropped.EPISODE));
                    continue;
                }
                // A double-episode file is never auto-picked (a wrong pick is worse than none):
                // drop multi-episode rows instead of only demoting them.
                if (kind == EP_MULTI) {
                    skipped.add(new Dropped(s, Dropped.EPISODE));
                    continue;
                }
            }
            if (isWarningCard(s)) {
                skipped.add(new Dropped(s, "warning-card"));
                continue;
            }
            ParsedMeta meta = parse(s);
            long score = computeScore(meta);
            Candidate c = new Candidate(s, meta, score);
            int maxH = limitFor(decodeLimit, meta.codec);
            c.deviceLimit = maxH;
            c.overLimit = meta.resolution > 0 && meta.resolution > maxH;
            c.multi = kind == EP_PACK;
            c.packFile = kind == EP_PACKFILE;
            c.aiMarker = hasAiUpscaleMarker(s);
            c.altCut = isAltCut(s);
            c.yearMismatch = yearMismatch(s, wantedYear, catalogueName);
            c.dubMismatch = foreignDub(meta.dub, meta.dubLang, originalLang);
            c.foreignDubLang = foreignDubLang(s, preferredAudioLang, originalLang);
            c.foreignDub = c.foreignDubLang.length() > 0;
            allCandidates.add(c);
            if (!meta.badSource) {
                goodCandidates.add(c);
            } else {
                skipped.add(new Dropped(s, "bad-source(" + meta.badSourceLabel + ")"));
            }
        }

        if (allCandidates.isEmpty() || goodCandidates.isEmpty()) {
            // Nothing left (every row dropped; CAM/TS/screener rows are never picked): no pick, the list stays on screen.
            return new NoneRanked(new Seen(seenCount, skipped, isMovie, reqSeason, reqEpisode, absEpisode));
        }
        List<Candidate> activePool = goodCandidates;

        boolean anyCached = false;
        for (Candidate c : activePool) {
            if (c.meta.cached) {
                anyCached = true;
                break;
            }
        }
        final boolean allUncached = !anyCached;

        Collections.sort(activePool, new Comparator<Candidate>() {
            @Override
            public int compare(Candidate a, Candidate b) {
                // 0. Playable (within device decode limit) before above-device-limit candidates
                if (a.overLimit != b.overLimit) {
                    return a.overLimit ? 1 : -1;
                }
                // 1. Non-bad before bad
                if (a.meta.badSource != b.meta.badSource) {
                    return a.meta.badSource ? 1 : -1;
                }
                // 2. Cached (instantly playable) before uncached, so uncached only wins when nothing is cached
                if (a.meta.cached != b.meta.cached) {
                    return a.meta.cached ? -1 : 1;
                }
                // 3. Catalogue year before another year: a row naming a different production
                // year than the catalogue is the wrong show or cut (demote, never drop).
                if (a.yearMismatch != b.yearMismatch) {
                    return a.yearMismatch ? 1 : -1;
                }
                // 4. Single-episode files before season packs and multi-episode files
                if (a.multi != b.multi) {
                    return a.multi ? 1 : -1;
                }
                // 4a. Preferred/original/unmarked audio before declared foreign-dub releases
                if (a.foreignDub != b.foreignDub) {
                    return a.foreignDub ? 1 : -1;
                }
                // 4b. Broadcast cut before alternate cuts (EXTENDED/UNCUT/UNRATED/DIRECTORS CUT/REDUX)
                if (a.altCut != b.altCut) {
                    return a.altCut ? 1 : -1;
                }
                // 4c. Original audio before an explicit foreign dub (a dub never outranks a
                // cut: a wrong cut breaks skip timing, a dub does not). A dub in the catalogue
                // original language does not count as foreign.
                if (a.dubMismatch != b.dubMismatch) {
                    return a.dubMismatch ? 1 : -1;
                }
                // 5. Higher resolution first (AI upscale counts as 2160)
                if (a.meta.resolution != b.meta.resolution) {
                    return Integer.compare(b.meta.resolution, a.meta.resolution);
                }
                // 6. HDR / Dolby Vision before SDR
                boolean aHdr = a.meta.hdr || a.meta.dolbyVision;
                boolean bHdr = b.meta.hdr || b.meta.dolbyVision;
                if (aHdr != bHdr) {
                    return aHdr ? -1 : 1;
                }
                // 6b. AI-upscaled release before one without the marker (owner rule), after resolution and HDR
                if (a.aiMarker != b.aiMarker) {
                    return a.aiMarker ? -1 : 1;
                }
                // 7. Larger file size (in bytes) first
                if (a.meta.sizeBytes != b.meta.sizeBytes) {
                    return Long.compare(b.meta.sizeBytes, a.meta.sizeBytes);
                }
                // 8a. Tie-breaker: HEVC/AV1 over H264/other
                if (a.meta.codecRank != b.meta.codecRank) {
                    return Integer.compare(b.meta.codecRank, a.meta.codecRank);
                }
                // 8b. Tie-breaker: More seeders
                if (a.meta.seeders != b.meta.seeders) {
                    return Integer.compare(b.meta.seeders, a.meta.seeders);
                }
                return Long.compare(b.score, a.score);
            }
        });

        List<Ranked> result = new ArrayList<Ranked>(activePool.size());
        Seen seen = new Seen(seenCount, skipped, isMovie, reqSeason, reqEpisode, absEpisode);
        Candidate winner = activePool.get(0);
        Candidate runnerUp = activePool.size() > 1 ? activePool.get(1) : null;

        for (int i = 0; i < activePool.size(); i++) {
            Candidate current = activePool.get(i);
            String reason = buildReason(current, i == 0 ? runnerUp : winner, i == 0, allUncached, isMovie,
                    wantedYear);
            result.add(new Ranked(current.stream, current.score, reason, current.meta, seen));
        }

        return result;
    }

    /**
     * Season and episode requested by a video id: tt0903747:2:1 gives {2, 1}, kitsu:46474:5 gives
     * {0, 5}. {0, 0} (no check) for movies or ids that do not parse.
     */
    public static int[] requestOf(String videoId) {
        try {
            if (videoId == null) return new int[] {0, 0};
            String[] parts = videoId.split(":");
            if (parts.length < 2) return new int[] {0, 0};
            int episode = Integer.parseInt(parts[parts.length - 1].trim());
            int season = 0;
            if (parts.length >= 3 && parts[0].startsWith("tt")) {
                season = Integer.parseInt(parts[parts.length - 2].trim());
            }
            return new int[] {Math.max(season, 0), Math.max(episode, 0)};
        } catch (Throwable ignored) {
            return new int[] {0, 0};
        }
    }

    /**
     * Absolute number of an episode for season-less numbering ("Show - 27" is S2E2 when season 1 has 25
     * episodes): the episode counts of seasons 1 to reqSeason-1 (seasonCounts maps season to its episode
     * count) plus reqEpisode. 0 when it does not apply (season below 2) or any earlier season is unknown.
     */
    public static int absoluteEpisode(int reqSeason, int reqEpisode, java.util.Map<Integer, Integer> seasonCounts) {
        if (reqSeason < 2 || reqEpisode <= 0 || seasonCounts == null) return 0;
        int total = reqEpisode;
        for (int s = 1; s < reqSeason; s++) {
            Integer n = seasonCounts.get(s);
            if (n == null || n <= 0) return 0;
            total += n;
        }
        return total;
    }

    /**
     * Not a cap: when a batch stream lists both a size above this and one at or below it, the smaller
     * one is the episode file and is the size shown. Large 4K remux files are never demoted for size.
     */
    static final long PACK_SIZE_HINT_BYTES = 25_000_000_000L;

    // Episode kinds returned by episodeKind().
    public static final int EP_REJECT = -1;
    public static final int EP_UNKNOWN = 0;
    public static final int EP_SINGLE = 1;
    public static final int EP_MULTI = 2;
    public static final int EP_PACK = 3;
    /** A pack whose stream names the exact requested episode file; ranks like a single episode. */
    public static final int EP_PACKFILE = 4;

    private static final String SEP = "[\\s._\u2022\u00b7-]{0,5}";
    // S01E02, S01 • E02, S01E02E03, S01E02-E04, S01E02-04 (ranges need an E or a hyphen).
    // A triple like S01E03E04E05 reads as 3-5 (not a single 3): the tail may repeat.
    private static final Pattern SXXEYY_PATTERN = Pattern.compile(
            B_START + "S(\\d{1,2})" + SEP + "EP?(\\d{1,4})((?:(?:\\s*[-~]\\s*EP?|[._]?EP?)(\\d{1,4}))*)(?![A-Za-z0-9])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern NXNN_PATTERN = Pattern.compile(
            B_START + "(\\d{1,2})x(\\d{2,3})" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern EP_WORD_PATTERN = Pattern.compile(
            B_START + "(?:(?:ep(?:isode)?)[\\s._-]?(\\d{1,4})|e(\\d{1,4}))" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern ANIME_EP_PATTERN = Pattern.compile(
            "(?:^|[\\s._])-\\s*[._]?(\\d{2,4})(?:v\\d)?(?=[\\s._]|$|\\[|\\()",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    // "#4" and "# 4": anime releases number episodes this way ("[Group] Title #4 SUBTITLE (BD ...)").
    private static final Pattern HASH_EP_PATTERN = Pattern.compile(
            "(?<![A-Za-z0-9&#])#[ ]?(\\d{1,4})(?:v\\d)?" + B_END + "(?!\\.\\d)");
    // "[04]" and "[04v2]": two or three digits alone in brackets. A CRC has eight hex digits and a year four.
    private static final Pattern BRACKET_EP_PATTERN = Pattern.compile("\\[(\\d{2,3})(?:v\\d)?\\]");
    // "Title 04v2": a revision suffix right after the number.
    private static final Pattern VERSIONED_EP_PATTERN = Pattern.compile(B_START + "(\\d{2,3})v\\d{1,2}" + B_END);
    private static final Pattern SEASON_RANGE_PATTERN = Pattern.compile(
            B_START + "(?:seasons?[\\s._-]*|s)(\\d{1,2})(?:\\s*(?:-|~|to|&)\\s*(?:seasons?[\\s._-]*|s)(\\d{1,2})|[-~](\\d{1,2}))" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern SEASON_ONLY_PATTERN = Pattern.compile(
            B_START + "(?:(?:seasons?[\\s._-]*|s)(\\d{1,2})|(\\d{1,2})(?:st|nd|rd|th)[\\s._-]*season"
                    + "|(first|second|third|fourth|fifth)[\\s._-]*season)" + B_END + "(?!" + SEP + "EP?\\d)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    // Japanese/Chinese/Korean and roman season markers ("第2期", "2期", "第2季", "シーズン2", "시즌2", "第二期", "二期",
    // "セカンドシーズン", "...IV", "...V"), read on the NFKC text. Negative look-ahead on 期/季 skips N期生/N期間/N季節/N季度.
    private static final String KANJI_DIGITS = "\u4e00\u4e8c\u4e09\u56db\u4e94\u516d\u4e03\u516b\u4e5d\u5341";
    private static final Pattern JP_SEASON_PATTERN = Pattern.compile(
            "\u7b2c\\s*(\\d{1,2})\\s*(?:\u671f(?!\u751f|\u9593)|\u5b63(?!\u7bc0|\u5ea6)|\u30b7\u30fc\u30ba\u30f3)"
                    + "|(?<![0-9])(\\d{1,2})\\s*(?:\u671f(?!\u751f|\u9593)|\u5b63(?!\u7bc0|\u5ea6))"
                    + "|(?:\u30b7\u30fc\u30ba\u30f3|\uc2dc\uc98c)\\s*(\\d{1,2})"
                    + "|\u7b2c([\u4e00\u4e8c\u4e09\u56db\u4e94\u516d\u4e03\u516b\u4e5d\u5341])(?:\u671f(?!\u751f|\u9593)|\u5b63(?!\u7bc0|\u5ea6)|\u30b7\u30fc\u30ba\u30f3)"
                    + "|(?<![\u5341\u7b2c0-9])([\u4e8c\u4e09\u56db\u4e94\u516d\u4e03\u516b\u4e5d\u5341])\u671f(?!\u751f|\u9593)");
    private static final Pattern JP_ORDINAL_SEASON_PATTERN = Pattern.compile(
            "(\u30d5\u30a1\u30fc\u30b9\u30c8|\u30bb\u30ab\u30f3\u30c9|\u30b5\u30fc\u30c9|\u30d5\u30a9\u30fc\u30b9|\u30d5\u30a3\u30d5\u30b9)[\\s._\u30fb-]*\u30b7\u30fc\u30ba\u30f3");
    // A roman numeral counts only right after a Japanese title (with optional digits or punctuation), never in a Latin title.
    // The look-ahead excludes any letter or digit (not just ASCII), so a V inside a Japanese word never matches.
    private static final Pattern ROMAN_SEASON_PATTERN = Pattern.compile(
            "[\u3040-\u30ff\u3400-\u9fff](?:\\d{1,4})?[!?\\u3002\\u30fb]{0,2}[ ]?(VIII|VII|VI|III|II|IV|IX|V)(?![\\p{L}\\p{N}])",
            Pattern.CASE_INSENSITIVE); // lower case too ("...iv" after a Japanese title), as SEASON_TAIL accepts (PK-11 #2)
    private static final Pattern FINAL_SEASON_PATTERN = Pattern.compile(
            B_START + "final[\\s._-]*season" + B_END
                    + "|\u30d5\u30a1\u30a4\u30ca\u30eb[\\s._\u30fb-]*\u30b7\u30fc\u30ba\u30f3"
                    + "|\u6700\u7d42(?:\u671f|\u30b7\u30fc\u30ba\u30f3|\u5b63)",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern PACK_WORD_PATTERN = Pattern.compile(
            B_START + "(?:complete|pack|collection|integrale|all[\\s._-]*seasons|full[\\s._-]*series|\u0441\u0435\u0437\u043E\u043D|\u0441\u0435\u0440\u0438\u0438)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    // Alternate cuts that change intro timing (broadcast cut required): flag only when the word
    // is release info after the episode token, not an episode title ("Extended Family").
    private static final Pattern CUT_PATTERN = Pattern.compile(
            B_START + "(?:extended|uncut|unrated|directors[\\s._-]+cut|redux)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern CUT_RES_PATTERN = Pattern.compile(
            B_START + "(?:4320p?|8k|2160p?|4k|1440p?|1080p?|720p?|480p?)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /** True when the stream does not name a different season or episode than the requested one. */
    static boolean episodeMatches(Stream stream, int reqSeason, int reqEpisode) {
        return episodeKind(stream, reqSeason, reqEpisode) != EP_REJECT;
    }

    // ---- chapter swap (background only: a same-quality file with chapters may replace the winner) ----

    /** At most this many other files get a chapter read while looking for a swap. */
    static final int MAX_CHAPTER_SWAP_READS = 4;

    /** HDR class of a file: 0 SDR, 1 HDR, 2 Dolby Vision. Classes never mix in a swap. */
    static int hdrClass(ParsedMeta meta) {
        if (meta == null) return -1;
        return meta.dolbyVision ? 2 : meta.hdr ? 1 : 0;
    }

    /**
     * True when alt may replace winner for its chapters: cached, a playable link, the same
     * resolution, the same HDR class, and the requested episode by the ranker's own checks.
     * Size is no bar: a much smaller file of the same class still wins.
     */
    static boolean chapterSwapEligible(Ranked winner, Ranked alt, int reqSeason, int reqEpisode) {
        if (winner == null || alt == null || alt.stream == null) return false;
        if (alt.stream.url == null || alt.stream.url.length() == 0) return false;
        if (!alt.meta.cached) return false;
        if (alt.meta.resolution != winner.meta.resolution) return false;
        if (hdrClass(alt.meta) != hdrClass(winner.meta)) return false;
        return reqEpisode <= 0 || episodeMatches(alt.stream, reqSeason, reqEpisode);
    }

    /** Eligible replacements of ranked[0], in ranked order (largest first in its class), at most 4. */
    static List<Ranked> chapterSwapCandidates(List<Ranked> ranked, int reqSeason, int reqEpisode) {
        List<Ranked> out = new ArrayList<Ranked>();
        if (ranked == null || ranked.size() < 2) return out;
        Ranked winner = ranked.get(0);
        for (int i = 1; i < ranked.size() && out.size() < MAX_CHAPTER_SWAP_READS; i++) {
            Ranked alt = ranked.get(i);
            if (chapterSwapEligible(winner, alt, reqSeason, reqEpisode)) out.add(alt);
        }
        return out;
    }

    /** The swap may run only with the setting on, the entry still current, and Next not yet pressed. */
    static boolean chapterSwapAllowed(boolean settingOn, boolean stillCurrent, boolean used) {
        return settingOn && stillCurrent && !used;
    }

    public static int episodeKind(Stream stream, int reqSeason, int reqEpisode) {
        return episodeKind(stream, reqSeason, reqEpisode, 0);
    }

    /**
     * Classifies a stream against the requested episode: EP_REJECT when its text names another
     * season or episode, EP_SINGLE when it names the requested episode alone, EP_MULTI for a
     * multi-episode file that contains it, EP_PACK for a season or series pack, EP_UNKNOWN when
     * it carries no explicit numbers. A pack whose later title line or file name (Stream.fileName)
     * names the requested episode is EP_PACKFILE: the exact file is known, so it is not demoted.
     */
    public static int episodeKind(Stream stream, int reqSeason, int reqEpisode, int absEpisode) {
        try {
            String name = stream.name != null ? stream.name : "";
            String title = stream.title != null ? stream.title : "";
            String file = stream.fileName != null ? stream.fileName : "";
            String detail = file.length() > 0 ? title + "\n" + file : title;
            String combined = name + "\n" + detail;
            int kind = kindOfText(combined, reqSeason, reqEpisode, absEpisode);
            if (kind == EP_SINGLE && file.length() == 0) {
                // Single-line pack naming one episode ("Show Complete Pack S01E03"): pack words
                // before the episode token make it a pack. Words after the token (episode titles
                // like "Wolf Pack") stay single.
                int firstEp = firstEpisodeStart(combined);
                if (firstEp > 0 && PACK_WORD_PATTERN.matcher(combined.substring(0, firstEp)).find()) {
                    return EP_PACK;
                }
            }
            if (kind == EP_SINGLE && detail.contains("\n")) {
                String[] lines = detail.split("\\r?\\n", 2);
                int firstKind = kindOfText(lines[0], reqSeason, reqEpisode, absEpisode);
                int restKind = kindOfText(lines[1], reqSeason, reqEpisode, absEpisode);
                // If line 1 is a pack header, it is a pack unless the later line (or the selected file
                // name) itself explicitly identifies the target episode.
                if (firstKind == EP_PACK) {
                    return restKind == EP_SINGLE ? EP_PACKFILE : EP_PACK;
                }
            }
            return kind;
        } catch (Throwable ignored) {
            return EP_UNKNOWN;
        }
    }

    private static int kindOfText(String text, int reqSeason, int reqEpisode, int absEpisode) {
        return kindOfText(text, reqSeason, reqEpisode, absEpisode, null);
    }

    /** As above; epsOut, when not null, receives the episode numbers found as {season or -1, from, to}. */
    private static int kindOfText(String text, int reqSeason, int reqEpisode, int absEpisode, List<int[]> epsOut) {
        try {
            // Seen as episode refs: {season or -1, from, to}.
            List<int[]> eps = new ArrayList<int[]>();
            boolean sawSingleMatch = false;
            boolean sawSingleOther = false;
            boolean sawRangeMatch = false;

            Matcher m = SXXEYY_PATTERN.matcher(text);
            StringBuilder rest = new StringBuilder(text);
            while (m.find()) {
                int season = Integer.parseInt(m.group(1));
                int from = Integer.parseInt(m.group(2));
                int to = from;
                String tail = m.group(3);
                String last = m.group(4);
                if (tail != null && tail.length() > 0 && last != null) {
                    try {
                        to = Integer.parseInt(last);
                    } catch (NumberFormatException ignored) {
                        to = from;
                    }
                }
                if (to < from) {
                    to = from;
                }
                eps.add(new int[] {season, from, to});
                blank(rest, m.start(), m.end());
            }
            text = rest.toString();
            m = NXNN_PATTERN.matcher(text);
            while (m.find()) {
                int e = Integer.parseInt(m.group(2));
                eps.add(new int[] {Integer.parseInt(m.group(1)), e, e});
                blank(rest, m.start(), m.end());
            }
            text = rest.toString();
            m = EP_WORD_PATTERN.matcher(text);
            while (m.find()) {
                String g = m.group(1) != null ? m.group(1) : m.group(2);
                int e = Integer.parseInt(g);
                eps.add(new int[] {-1, e, e});
                blank(rest, m.start(), m.end());
            }
            text = rest.toString();
            // "- 05" first: when it names the episode, a "#1" in the title or a "[265]" tag is not one.
            m = ANIME_EP_PATTERN.matcher(text);
            while (m.find()) {
                int e = Integer.parseInt(m.group(1));
                // Years and resolutions after a hyphen are not episode numbers.
                if ((e >= 1900 && e <= 2099) || e == 480 || e == 576 || e == 720 || e == 1080 || e == 2160 || e == 4320) {
                    continue;
                }
                eps.add(new int[] {-1, e, e});
            }
            // Weak styles count only when no explicit S01E02, 1x02, Ep02 or "- 05" is present ("Fate/Zero #1 sale S01E02").
            Pattern[] weakStyles = {HASH_EP_PATTERN, BRACKET_EP_PATTERN, VERSIONED_EP_PATTERN};
            for (Pattern style : weakStyles) {
                if (!eps.isEmpty()) {
                    break;
                }
                m = style.matcher(text);
                while (m.find()) {
                    int e = Integer.parseInt(m.group(1));
                    // Bare [264]/[265] are codec tags, not episodes; #264/#265, 264v2/265v2 and [264v2]/[265v2] are episodes.
                    boolean bracketCodec = style == BRACKET_EP_PATTERN && (e == 264 || e == 265)
                            && m.group(0).indexOf('v') < 0 && m.group(0).indexOf('V') < 0;
                    if (!resolutionOrYear(e) && !bracketCodec) {
                        eps.add(new int[] {-1, e, e});
                    }
                    blank(rest, m.start(), m.end());
                }
                text = rest.toString();
            }

            if (epsOut != null) {
                epsOut.addAll(eps);
            }

            // Seasons named without an episode: {from, to}, to == from for a single season.
            List<int[]> seasons = new ArrayList<int[]>();
            m = SEASON_RANGE_PATTERN.matcher(text);
            while (m.find()) {
                int a = Integer.parseInt(m.group(1));
                int b = Integer.parseInt(m.group(2) != null ? m.group(2) : m.group(3));
                seasons.add(new int[] {Math.min(a, b), Math.max(a, b)});
                blank(rest, m.start(), m.end());
            }
            text = rest.toString();
            String norm = java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFKC);
            if (reqSeason == 1 && FINAL_SEASON_PATTERN.matcher(norm).find()) {
                return EP_REJECT;
            }
            m = SEASON_ONLY_PATTERN.matcher(norm);
            while (m.find()) {
                int s = m.group(3) != null ? wordOrdinalSeason(m.group(3))
                        : Integer.parseInt(m.group(1) != null ? m.group(1) : m.group(2));
                addSeasonOnce(seasons, s);
            }
            m = JP_SEASON_PATTERN.matcher(norm);
            while (m.find()) {
                String kanji = m.group(4) != null ? m.group(4) : m.group(5);
                int s = kanji != null
                        ? (KANJI_DIGITS.indexOf(kanji) < 0 ? -1 : KANJI_DIGITS.indexOf(kanji) + 1)
                        : Integer.parseInt(m.group(1) != null ? m.group(1) : m.group(2) != null ? m.group(2) : m.group(3));
                addSeasonOnce(seasons, s);
            }
            m = JP_ORDINAL_SEASON_PATTERN.matcher(norm);
            while (m.find()) {
                addSeasonOnce(seasons, jpOrdinalSeason(m.group(1)));
            }
            m = ROMAN_SEASON_PATTERN.matcher(norm);
            while (m.find()) {
                addSeasonOnce(seasons, romanSeason(m.group(1).toUpperCase(Locale.ROOT)));
            }

            // "Show S02 - 05" style: a lone season plus a bare episode number.
            if (seasons.size() == 1 && seasons.get(0)[0] == seasons.get(0)[1]) {
                for (int[] ep : eps) {
                    if (ep[0] < 0) {
                        ep[0] = seasons.get(0)[0];
                    }
                }
            }

            for (int[] ep : eps) {
                // Season-less numbers name S1 plainly, but for S2+ only the absolute number counts:
                // "Show - 03" is S1E3, never S2E3 unless absEpisode says 3 is absolute 27 etc.
                boolean seasonOk = ep[0] < 0 ? reqSeason < 2 : (reqSeason <= 0 || ep[0] == reqSeason);
                // A season-less number of a season 2+ request may be the absolute episode number.
                boolean absHit = ep[0] < 0 && reqSeason >= 2 && absEpisode > 0
                        && absEpisode >= ep[1] && absEpisode <= ep[2];
                if (ep[2] == ep[1]) {
                    if ((seasonOk && reqEpisode == ep[1]) || absHit) {
                        sawSingleMatch = true;
                    } else {
                        sawSingleOther = true;
                    }
                } else if ((seasonOk && reqEpisode >= ep[1] && reqEpisode <= ep[2]) || absHit) {
                    sawRangeMatch = true;
                }
            }
            if (sawSingleMatch) {
                return EP_SINGLE;
            }
            // If an explicit single episode was named and it did not match, reject even if a
            // pack range on line 1 (e.g. S01E01-25) covered reqEpisode.
            if (sawSingleOther) {
                return EP_REJECT;
            }
            if (sawRangeMatch) {
                return EP_MULTI;
            }
            if (!eps.isEmpty()) {
                return EP_REJECT;
            }
            if (!seasons.isEmpty()) {
                for (int[] s : seasons) {
                    if (reqSeason <= 0 || (reqSeason >= s[0] && reqSeason <= s[1])) {
                        return EP_PACK;
                    }
                }
                return EP_REJECT;
            }
            if (PACK_WORD_PATTERN.matcher(text).find()) {
                return EP_PACK;
            }
            return EP_UNKNOWN;
        } catch (Throwable ignored) {
            return EP_UNKNOWN;
        }
    }

    private static void addSeasonOnce(List<int[]> seasons, int s) {
        if (s < 0) return;
        for (int[] have : seasons) {
            if (have[0] == s && have[1] == s) return;
        }
        seasons.add(new int[] {s, s});
    }

    private static int wordOrdinalSeason(String w) {
        String l = w.toLowerCase(Locale.ROOT);
        if ("first".equals(l)) return 1;
        if ("second".equals(l)) return 2;
        if ("third".equals(l)) return 3;
        if ("fourth".equals(l)) return 4;
        if ("fifth".equals(l)) return 5;
        return -1;
    }

    private static int jpOrdinalSeason(String w) {
        if ("\u30d5\u30a1\u30fc\u30b9\u30c8".equals(w)) return 1;
        if ("\u30bb\u30ab\u30f3\u30c9".equals(w)) return 2;
        if ("\u30b5\u30fc\u30c9".equals(w)) return 3;
        if ("\u30d5\u30a9\u30fc\u30b9".equals(w)) return 4;
        if ("\u30d5\u30a3\u30d5\u30b9".equals(w)) return 5;
        return -1;
    }

    private static int romanSeason(String r) {
        if ("II".equals(r)) return 2;
        if ("III".equals(r)) return 3;
        if ("IV".equals(r)) return 4;
        if ("V".equals(r)) return 5;
        if ("VI".equals(r)) return 6;
        if ("VII".equals(r)) return 7;
        if ("VIII".equals(r)) return 8;
        if ("IX".equals(r)) return 9;
        return -1;
    }

    /** Start of the first episode token in text, or -1 when none (SXXEYY, NXNN, EP word, anime "- NN"). */
    private static int firstEpisodeStart(String text) {
        try {
            int first = -1;
            Matcher m = SXXEYY_PATTERN.matcher(text);
            if (m.find()) first = m.start();
            m = NXNN_PATTERN.matcher(text);
            if (m.find() && (first < 0 || m.start() < first)) first = m.start();
            m = EP_WORD_PATTERN.matcher(text);
            if (m.find() && (first < 0 || m.start() < first)) first = m.start();
            m = ANIME_EP_PATTERN.matcher(text);
            if (m.find() && (first < 0 || m.start() < first)) first = m.start();
            return first;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /** End of the first episode token in text, or -1 when none. */
    private static int firstEpisodeEnd(String text) {
        try {
            int first = -1, end = -1;
            Matcher m = SXXEYY_PATTERN.matcher(text);
            if (m.find()) {
                first = m.start();
                end = m.end();
            }
            m = NXNN_PATTERN.matcher(text);
            if (m.find() && (first < 0 || m.start() < first)) {
                first = m.start();
                end = m.end();
            }
            m = EP_WORD_PATTERN.matcher(text);
            if (m.find() && (first < 0 || m.start() < first)) {
                first = m.start();
                end = m.end();
            }
            m = ANIME_EP_PATTERN.matcher(text);
            if (m.find() && (first < 0 || m.start() < first)) {
                first = m.start();
                end = m.end();
            }
            return first < 0 ? -1 : end;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /**
     * True when the row names an alternate cut (EXTENDED, UNCUT, UNRATED, DIRECTORS CUT, REDUX)
     * as release info after the episode token. An episode title containing the word
     * ("Extended Family") is not a cut: between the episode and the resolution only cut words
     * may appear, and after the resolution any cut word counts (no titles live there).
     */
    public static boolean isAltCut(Stream s) {
        try {
            if (s == null) return false;
            String name = s.name != null ? s.name : "";
            String title = s.title != null ? s.title : "";
            String file = s.fileName != null ? s.fileName : "";
            String combined = name + "\n" + title + (file.length() > 0 ? "\n" + file : "");
            int epEnd = firstEpisodeEnd(combined);
            if (epEnd < 0) return false;
            if (!CUT_PATTERN.matcher(combined.substring(epEnd)).find()) return false;
            String afterEp = combined.substring(epEnd);
            Matcher res = CUT_RES_PATTERN.matcher(afterEp);
            if (res.find()) {
                String middle = afterEp.substring(0, res.start());
                if (CUT_PATTERN.matcher(middle).find()) {
                    String stripped = CUT_PATTERN.matcher(middle).replaceAll("");
                    stripped = stripped.replaceAll("[^A-Za-z]", "");
                    return stripped.length() == 0;
                }
                String afterRes = afterEp.substring(res.end());
                return CUT_PATTERN.matcher(afterRes).find();
            }
            String stripped = CUT_PATTERN.matcher(afterEp).replaceAll("");
            stripped = stripped.replaceAll("[^A-Za-z]", "");
            if (stripped.length() > 0) {
                // No resolution anchor: only flag a bare cut (no other title words).
                // ".EXTENDED." -> "" (flag); ".Extended.Family." -> "Family" (title, no flag).
                return false;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- Preferred-audio demotion (PK-06): a foreign-dub row ranks below unmarked,
    // preferred-language and original East Asian rows, never removed. ----

    private static final Pattern AUDIO_STRONG_DUB = Pattern.compile(
            B_START + "(?:dublad[oa]s?|dublagem|truefrench|vff|vfq|latino|castellano|lektor)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern AUDIO_PTBR = Pattern.compile(
            B_START + "pt[._-]?br" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern AUDIO_DUB_QUALIFIED = Pattern.compile(
            B_START + "(rus|jap|jpn|eng|ger|deu|fra|fre|ita|spa|esp|por|pol|hin|kor|zho|chi)[._\\s-]*dub(?:bed)?" + B_END
                    + "|" + B_START + "dub(?:bed)?[._\\s-]*(rus|jap|jpn|eng|ger|deu|fra|fre|ita|spa|esp|por|pol|hin|kor|zho|chi)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern AUDIO_WORD = Pattern.compile(
            B_START + "(?:portugu(?:es|ese|\u00EAs)|russian|french|fran(?:c|\u00E7)ais|german|deutsch|italian[oa]?|spanish|espa\u00F1ol|espanol|polish|hindi|finnish|dutch|czech|hungarian|arabic|turkish|ukrainian)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern AUDIO_CODE = Pattern.compile(
            B_START + "(?:por|rus|fra|fre|ger|deu|ita|spa|esp|pol|hin|eng|jpn|jap|kor|zho|chi|fin|ukr|nld|ces|hun|ara|tur)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern AUDIO_SUB_CTX = Pattern.compile(
            B_START + "(?:vostfr|vostf|vost|vos|legendad[oa]s?|subtitl|subbed|subs?|napisy|srt)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern PK15_MULTI_DUAL = Pattern.compile(
            B_START + "(?:multi(?:[._\\s-]*audio)?|dual[._\\s-]*audio)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    private static final Pattern PK15_ENGLISH_WORD = Pattern.compile(
            B_START + "(?:english|eng)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /**
     * SP-54a: true when a ranked row's text says the profile language (an explicit
     * marker for it outside subtitle context: flag, qualified dub, PT-BR, strong dub,
     * language word/code) or carries a MULTI / dual-audio marker (multi-audio implies
     * the profile track). Pure. Bare MULTI/dual rows are marked for ORDERING only;
     * only {@link #pk15ExplicitForProfile} skips the header probe.
     */
    static boolean pk15MarkedForProfile(Stream s, String profileLang) {
        try {
            if (s == null) return false;
            if (pk15BareMulti(s)) return true;
            return pk15ExplicitForProfile(s, profileLang);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** True when the row carries a bare MULTI / dual-audio marker (no language named). */
    static boolean pk15BareMulti(Stream s) {
        try {
            if (s == null) return false;
            String combined = (s.name == null ? "" : s.name) + "\n"
                    + (s.title == null ? "" : s.title) + "\n"
                    + (s.fileName == null ? "" : s.fileName);
            return PK15_MULTI_DUAL.matcher(combined).find();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * SP-54a fix: true when the row EXPLICITLY marks the profile language. Flags,
     * qualified dubs, PT-BR and strong-dub tokens match anywhere (as
     * {@link #foreignDubLang} does); bare language words/codes match only the audio
     * metadata text ({@link #audioMetaText}), never the show title, so a show like
     * "The English" marks nothing. Pure.
     */
    static boolean pk15ExplicitForProfile(Stream s, String profileLang) {
        try {
            if (s == null) return false;
            String want = normalizeAudioLang(profileLang);
            if (want.isEmpty()) want = "eng";
            String name = s.name == null ? "" : s.name;
            String title = s.title == null ? "" : s.title;
            String file = s.fileName == null ? "" : s.fileName;
            String combined = name + "\n" + title + "\n" + file;
            String meta = audioMetaText(name, title, file);
            java.util.Set<String> declared = new java.util.LinkedHashSet<String>();
            collectFlagLangs(combined, declared);
            Matcher qm = AUDIO_DUB_QUALIFIED.matcher(combined);
            while (qm.find()) {
                String c = normalizeAudioLang(qm.group(1) != null ? qm.group(1) : qm.group(2));
                if (!c.isEmpty()) declared.add(c);
            }
            Matcher pm = AUDIO_PTBR.matcher(combined);
            while (pm.find()) {
                if (!subNear(combined, pm.start(), pm.end())) { declared.add("por"); break; }
            }
            Matcher sm = AUDIO_STRONG_DUB.matcher(combined);
            while (sm.find()) {
                String w = sm.group().toLowerCase(Locale.ROOT);
                if (w.startsWith("dublad") || w.startsWith("dublag")) declared.add("por");
                else if (w.startsWith("truefrench") || w.equals("vff") || w.equals("vfq")) declared.add("fra");
                else if (w.equals("latino") || w.equals("castellano")) declared.add("spa");
                else if (w.equals("lektor")) declared.add("pol");
            }
            if ("eng".equals(want)) {
                Matcher em = PK15_ENGLISH_WORD.matcher(meta);
                while (em.find()) {
                    if (!subNear(meta, em.start(), em.end())) { declared.add("eng"); break; }
                }
            }
            Matcher wm = AUDIO_WORD.matcher(meta);
            while (wm.find()) {
                if (subNear(meta, wm.start(), wm.end())) continue;
                String c = normalizeAudioLang(wm.group());
                if (!c.isEmpty()) declared.add(c);
            }
            Matcher cm = AUDIO_CODE.matcher(meta);
            while (cm.find()) {
                if (subNear(meta, cm.start(), cm.end())) continue;
                String c = normalizeAudioLang(cm.group());
                if (!c.isEmpty()) declared.add(c);
            }
            return declared.contains(want);
        } catch (Throwable ignored) {
            return false;
        }
    }
    private static final Pattern AUDIO_BRACKET_SPAN = Pattern.compile("[\\[(]([^\\]\\)]{1,64})[\\]\\)]");
    private static final Pattern AUDIO_RES_OR_SOURCE = Pattern.compile(
            B_START + "(?:(?:\\d{3,4}[x\u00D7]?)?(?:4320p?|8k|2160p?|4k|1440p?|1080p?|fhd|720p?|480p?|576p?|360p?)|web[._-]?dl|webrip|bluray|bdrip|hdtv|dvdrip|dvd|hd[._-]?tv)" + B_END,
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /**
     * Normalises an audio language tag to an ISO 639-2/T 3-letter code ("eng", "por", "jpn", ...)
     * or "" when unknown. Accepts 639-1, 639-2/B, 639-2/T, BCP-47 ("pt-BR"), file-style
     * ("pt_br", "ptbr"), language names and the dub word "dublado" (Portuguese for dubbed).
     */
    public static String normalizeAudioLang(String lang) {
        try {
            if (lang == null) return "";
            String t = lang.trim().toLowerCase(Locale.ROOT);
            int cut = t.indexOf('-');
            if (cut < 0) cut = t.indexOf('_');
            if (cut > 0) t = t.substring(0, cut).trim();
            if (t.length() == 0 || "und".equals(t) || "unknown".equals(t) || "mul".equals(t) || "multiple".equals(t)) return "";
            if ("en".equals(t) || "eng".equals(t) || "english".equals(t)) return "eng";
            if ("pt".equals(t) || "por".equals(t) || "ptbr".equals(t) || "brazilian".equals(t) || "brasileiro".equals(t)
                    || "portugues".equals(t) || "portuguese".equals(t) || "portugu\u00EAs".equals(t)
                    || "dublado".equals(t) || "dublada".equals(t) || "dublados".equals(t) || "dublagem".equals(t)) return "por";
            if ("ru".equals(t) || "rus".equals(t) || "russian".equals(t)) return "rus";
            if ("fr".equals(t) || "fra".equals(t) || "fre".equals(t) || "french".equals(t) || "francais".equals(t) || "fran\u00E7ais".equals(t)) return "fra";
            if ("de".equals(t) || "deu".equals(t) || "ger".equals(t) || "german".equals(t) || "deutsch".equals(t)) return "deu";
            if ("it".equals(t) || "ita".equals(t) || "italian".equals(t) || "italiano".equals(t)) return "ita";
            if ("es".equals(t) || "spa".equals(t) || "esp".equals(t) || "spanish".equals(t) || "espanol".equals(t)
                    || "espa\u00F1ol".equals(t) || "castellano".equals(t) || "latino".equals(t)) return "spa";
            if ("pl".equals(t) || "pol".equals(t) || "polish".equals(t)) return "pol";
            if ("uk".equals(t) || "ukr".equals(t) || "ukrainian".equals(t)) return "ukr";
            if ("hi".equals(t) || "hin".equals(t) || "hindi".equals(t)) return "hin";
            if ("fi".equals(t) || "fin".equals(t) || "finnish".equals(t) || "suomi".equals(t)) return "fin";
            if ("ja".equals(t) || "jp".equals(t) || "jap".equals(t) || "jpn".equals(t) || "japanese".equals(t)) return "jpn";
            if ("ko".equals(t) || "kor".equals(t) || "korean".equals(t)) return "kor";
            if ("nl".equals(t) || "nld".equals(t) || "dutch".equals(t)) return "nld";
            if ("cs".equals(t) || "ces".equals(t) || "czech".equals(t)) return "ces";
            if ("hu".equals(t) || "hun".equals(t) || "hungarian".equals(t)) return "hun";
            if ("ar".equals(t) || "ara".equals(t) || "arabic".equals(t)) return "ara";
            if ("tr".equals(t) || "tur".equals(t) || "turkish".equals(t)) return "tur";
            if ("zh".equals(t) || "chi".equals(t) || "zho".equals(t) || "chn".equals(t) || "chinese".equals(t) || "mandarin".equals(t)) return "zho";
            return "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Single-word form of {@link #normalizeAudioLang(String)} for container track names. */
    public static String normalizeAudioLangWord(String word) {
        return normalizeAudioLang(word);
    }

    /** True for original East Asian audio (Japanese, Korean, Chinese), already normalised or not. */
    public static boolean isEastAsianOriginal(String lang) {
        String n = normalizeAudioLang(lang);
        return "jpn".equals(n) || "kor".equals(n) || "zho".equals(n);
    }

    /**
     * Declared foreign-dub language of a stream row ("" when unmarked, preferred, or original
     * East Asian). Flags and explicit dub markers count anywhere; PT-BR, bare language words
     * and 3-letter codes only outside subtitle contexts, with words/codes further restricted
     * to metadata positions (addon name, description lines 2+, brackets/parens, text at or
     * after the first resolution/source token). Bare "DUB"/"Dual Audio"/"Multi" without a
     * language never count (an anime "DUB" is usually English).
     */
    static String foreignDubLang(Stream s, String preferredAudioLang) {
        return foreignDubLang(s, preferredAudioLang, null);
    }

    /**
     * Declared foreign-dub language, or "" when unmarked, preferred, or the catalogue
     * original (PK-01 INT: a dub in the catalogue original language is the original
     * audio, never foreign — e.g. catalogue "rus" clears a RUS.DUB row).
     */
    static String foreignDubLang(Stream s, String preferredAudioLang, String originalLang) {
        try {
            if (s == null) return "";
            String want = normalizeAudioLang(preferredAudioLang);
            if (want.length() == 0) want = "eng";
            String home = normalizeAudioLang(originalLang);
            String name = s.name != null ? s.name : "";
            String title = s.title != null ? s.title : "";
            String file = s.fileName != null ? s.fileName : "";
            String combined = name + "\n" + title + (file.length() > 0 ? "\n" + file : "");
            java.util.Set<String> declared = new java.util.LinkedHashSet<String>();
            java.util.Set<String> explicit = new java.util.LinkedHashSet<String>();
            collectFlagLangs(combined, declared);
            Matcher sm = AUDIO_STRONG_DUB.matcher(combined);
            while (sm.find()) {
                String w = sm.group().toLowerCase(Locale.ROOT);
                if (w.startsWith("dublad") || w.startsWith("dublag")) {
                    declared.add("por");
                    explicit.add("por");
                } else if (w.startsWith("truefrench") || w.equals("vff") || w.equals("vfq")) {
                    declared.add("fra");
                    explicit.add("fra");
                } else if (w.equals("latino") || w.equals("castellano")) {
                    declared.add("spa");
                    explicit.add("spa");
                } else if (w.equals("lektor")) {
                    declared.add("pol");
                    explicit.add("pol");
                }
            }
            Matcher qm = AUDIO_DUB_QUALIFIED.matcher(combined);
            while (qm.find()) {
                String code = normalizeAudioLang(qm.group(1) != null ? qm.group(1) : qm.group(2));
                if (code.length() > 0) {
                    declared.add(code);
                    explicit.add(code);
                }
            }
            Matcher pm = AUDIO_PTBR.matcher(combined);
            while (pm.find()) {
                // "PT-BR subs" names subtitles, not dubbed audio; a distant "subs" line must not
                // hide a real PT-BR dub marker elsewhere in the same row.
                if (!subNear(combined, pm.start(), pm.end())) {
                    declared.add("por");
                    break;
                }
            }
            String meta = audioMetaText(name, title, file);
            Matcher wm = AUDIO_WORD.matcher(meta);
            while (wm.find()) {
                if (subNear(meta, wm.start(), wm.end())) continue;
                String code = normalizeAudioLang(wm.group());
                if (code.length() > 0) declared.add(code);
            }
            Matcher cm = AUDIO_CODE.matcher(meta);
            while (cm.find()) {
                if (subNear(meta, cm.start(), cm.end())) continue;
                String code = normalizeAudioLang(cm.group());
                if (code.length() > 0) declared.add(code);
            }
            if (declared.contains(want)) return "";
            for (String d : declared) {
                if (d.equals(want)) continue;
                if (d.equals(home)) continue;
                if (isEastAsianOriginal(d) && !explicit.contains(d)) continue;
                return d;
            }
            return "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Country-flag emojis in text declare their audio language (BR/PT to por, JP to jpn, ...). */
    private static void collectFlagLangs(String text, java.util.Set<String> out) {
        for (int i = 0; i < text.length(); ) {
            int a = text.codePointAt(i);
            int ca = Character.charCount(a);
            if (a >= 0x1F1E6 && a <= 0x1F1FF && i + ca < text.length()) {
                int b = text.codePointAt(i + ca);
                if (b >= 0x1F1E6 && b <= 0x1F1FF) {
                    String code = flagPairLang((char) ('A' + a - 0x1F1E6), (char) ('A' + b - 0x1F1E6));
                    int end = i + ca + Character.charCount(b);
                    // A flag next to a subtitle marker (VOSTFR, Legendado, "subs") names the
                    // subtitles, not dubbed audio.
                    if (code.length() > 0 && !subNear(text, i, end)) out.add(code);
                    i = end;
                    continue;
                }
            }
            i += ca;
        }
    }

    /** How far around a language token a subtitle marker still qualifies it as subtitles. */
    private static final int AUDIO_SUB_WINDOW = 16;

    /**
     * True when a subtitle marker (VOSTFR, Legendado, "subs", ...) sits right by [start, end):
     * the token names subtitles there, not dubbed audio.
     */
    private static boolean subNear(String text, int start, int end) {
        try {
            if (text == null) return false;
            int a = Math.max(0, start - AUDIO_SUB_WINDOW);
            int b = Math.min(text.length(), end + AUDIO_SUB_WINDOW);
            if (a >= b) return false;
            return AUDIO_SUB_CTX.matcher(text.substring(a, b)).find();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String flagPairLang(char a, char b) {
        if ((a == 'B' && b == 'R') || (a == 'P' && b == 'T')) return "por";
        if (a == 'R' && b == 'U') return "rus";
        if (a == 'F' && b == 'R') return "fra";
        if (a == 'D' && b == 'E') return "deu";
        if (a == 'I' && b == 'T') return "ita";
        if (a == 'E' && b == 'S' || (a == 'M' && b == 'X') || (a == 'A' && b == 'R')) return "spa";
        if (a == 'F' && b == 'I') return "fin";
        if (a == 'P' && b == 'L') return "pol";
        if (a == 'I' && b == 'N') return "hin";
        if (a == 'J' && b == 'P') return "jpn";
        if (a == 'K' && b == 'R') return "kor";
        if (a == 'C' && b == 'N') return "zho";
        if ((a == 'U' && b == 'S') || (a == 'G' && b == 'B')) return "eng";
        return "";
    }

    /** Addon name, description lines 2+, bracket/paren spans, and post-resolution/source text. */
    private static String audioMetaText(String name, String title, String file) {
        StringBuilder meta = new StringBuilder(name.length() + title.length() + file.length() + 32);
        meta.append(name).append('\n');
        String[] lines = title.split("\r?\n");
        for (int i = 1; i < lines.length; i++) meta.append(lines[i]).append('\n');
        Matcher bm = AUDIO_BRACKET_SPAN.matcher(name + "\n" + title + "\n" + file);
        while (bm.find()) meta.append(bm.group(1)).append('\n');
        if (lines.length > 0) meta.append(afterResOrSource(lines[0])).append('\n');
        meta.append(afterResOrSource(file));
        return meta.toString();
    }

    private static String afterResOrSource(String line) {
        try {
            Matcher m = AUDIO_RES_OR_SOURCE.matcher(line);
            return m.find() ? line.substring(m.start()) : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** A number in "#n", "[nn]" or "nnvN" that is a resolution or a year, never an episode ("[720]", "#2019"). */
    private static boolean resolutionOrYear(int e) {
        return (e >= 1900 && e <= 2099) || e == 240 || e == 360 || e == 480 || e == 540 || e == 576
                || e == 720 || e == 1080 || e == 1440 || e == 2160 || e == 4320;
    }

    private static void blank(StringBuilder sb, int start, int end) {
        for (int i = start; i < end && i < sb.length(); i++) {
            sb.setCharAt(i, ' ');
        }
    }

    /**
     * Parses a Stream's name, title, url, and addonName into structured metadata.
     */
    public static ParsedMeta parse(Stream stream) {
        String key = stream.name + "\u0001" + stream.title + "\u0001" + (stream.url == null ? "\u0002" : stream.url)
                + "\u0001" + stream.addonName + "\u0001" + stream.fileName;
        ParsedMeta hit;
        synchronized (PARSE_MEMO) {
            hit = PARSE_MEMO.get(key);
        }
        if (hit != null) return hit;
        hit = parseUncached(stream);
        synchronized (PARSE_MEMO) {
            if (PARSE_MEMO.size() >= PARSE_MEMO_MAX) PARSE_MEMO.clear();
            PARSE_MEMO.put(key, hit);
        }
        return hit;
    }

    // A list is re-ranked on every addon answer with mostly the same rows: parse each row text once.
    // ParsedMeta is immutable; nothing but the row's own fields feeds parse.
    private static final int PARSE_MEMO_MAX = 1024;
    private static final java.util.Map<String, ParsedMeta> PARSE_MEMO = new java.util.HashMap<String, ParsedMeta>();

    /**
     * The cached knowledge of one row: KNOWN_CACHED (a known cached badge),
     * KNOWN_UNCACHED (a known not-cached badge) or UNKNOWN (neither). A both-marked
     * row counts as KNOWN_UNCACHED, matching {@link ParsedMeta#cached} (false).
     */
    public static int cacheStateOf(Stream stream) {
        if (stream == null) return UNKNOWN;
        try {
            return parse(stream).cacheState;
        } catch (Throwable ignored) {
            return UNKNOWN;
        }
    }

    /**
     * True when background work may touch this row under the only-cached-list setting:
     * never for KNOWN_UNCACHED rows; with the setting on every other row counts (as
     * before); with the setting off only KNOWN_CACHED rows. Cached-row call sites keep
     * their own {@code meta.cached} check too (with the setting on a cached row is never
     * KNOWN_UNCACHED, so that combination behaves exactly as before).
     */
    public static boolean backgroundUsable(ParsedMeta meta, boolean onlyCachedList) {
        if (meta == null) return false;
        if (meta.cacheState == KNOWN_UNCACHED) return false;
        return onlyCachedList || meta.cacheState == KNOWN_CACHED;
    }

    /** As above for a stream (parsed first). */
    public static boolean backgroundUsable(Stream stream, boolean onlyCachedList) {
        if (stream == null) return false;
        try {
            return backgroundUsable(parse(stream), onlyCachedList);
        } catch (Throwable ignored) {
            return false;
        }
    }

    // Per-episode probed vs expected: "ok" in [-20%,+10%], "alternate-cut" in (+10%,+25%], else "reject"; unknown = "ok".
    public static String runtimeVerdict(double probedSec, double expectedSec) {
        if (!(probedSec > 0) || !(expectedSec > 0)) return "ok";
        double d = (probedSec - expectedSec) / expectedSec;
        return d < -0.20 || d > 0.25 ? "reject" : d > 0.10 ? "alternate-cut" : "ok";
    }
    private static ParsedMeta parseUncached(Stream stream) {
        String combined = (stream.name != null ? stream.name : "") + "\n" + (stream.title != null ? stream.title : "");
        String file = stream.fileName != null ? stream.fileName : "";
        String resText = file.length() > 0 ? combined + "\n" + file : combined;

        // 1. AI Upscale check (counts as 4K / 2160p)
        boolean aiUpscaleLabel = AI_UPSCALE_PATTERN.matcher(combined).find();

        // 2. Resolution check
        int resolution = 0;
        if (RES_4320_PATTERN.matcher(resText).find()) {
            resolution = 4320;
        } else if (RES_2160_PATTERN.matcher(resText).find()) {
            resolution = 2160;
        } else if (RES_1440_PATTERN.matcher(resText).find()) {
            resolution = 1440;
        } else if (RES_1080_PATTERN.matcher(resText).find()) {
            resolution = 1080;
        } else if (RES_720_PATTERN.matcher(resText).find()) {
            resolution = 720;
        } else if (RES_480_PATTERN.matcher(resText).find()) {
            resolution = 480;
        }
        // An upscale label only matters (and only counts as 4K) when the release also says 2160/4K.
        boolean aiUpscale = aiUpscaleLabel && resolution == 2160;

        // 3. File size check: if a batch stream lists both a >25 GB pack size and a <=25 GB
        // episode file size, prefer the episode file size.
        long sizeBytes = 0L;
        String sizeDisplay = "unknown size";
        Matcher diskMatcher = DISK_EMOJI_SIZE_PATTERN.matcher(combined);
        while (diskMatcher.find()) {
            long candidateBytes = parseSizeToBytes(diskMatcher.group(1), diskMatcher.group(2));
            String candidateDisplay = diskMatcher.group(1) + " " + diskMatcher.group(2).toUpperCase(Locale.ROOT);
            if (sizeBytes == 0L || (sizeBytes > PACK_SIZE_HINT_BYTES && candidateBytes > 0L && candidateBytes <= PACK_SIZE_HINT_BYTES)) {
                sizeBytes = candidateBytes;
                sizeDisplay = candidateDisplay;
            }
        }
        if (sizeBytes == 0L) {
            Matcher generalSizeMatcher = GENERAL_SIZE_PATTERN.matcher(combined);
            while (generalSizeMatcher.find()) {
                long candidateBytes = parseSizeToBytes(generalSizeMatcher.group(1), generalSizeMatcher.group(2));
                String candidateDisplay = generalSizeMatcher.group(1) + " " + generalSizeMatcher.group(2).toUpperCase(Locale.ROOT);
                if (sizeBytes == 0L || (sizeBytes > PACK_SIZE_HINT_BYTES && candidateBytes > 0L && candidateBytes <= PACK_SIZE_HINT_BYTES)) {
                    sizeBytes = candidateBytes;
                    sizeDisplay = candidateDisplay;
                }
            }
        }

        // 4. HDR / Dolby Vision
        boolean dv = DV_PATTERN.matcher(combined).find();
        boolean hdr10Plus = HDR10_PLUS_PATTERN.matcher(combined).find();
        boolean hdr = hdr10Plus || HDR_PATTERN.matcher(combined).find();
        String hdrLabel;
        if (dv && hdr10Plus) {
            hdrLabel = "DV + HDR10+";
        } else if (dv && hdr) {
            hdrLabel = "DV + HDR";
        } else if (dv) {
            hdrLabel = "DV";
        } else if (hdr10Plus) {
            hdrLabel = "HDR10+";
        } else if (hdr) {
            hdrLabel = "HDR";
        } else {
            hdrLabel = "SDR";
        }

        // 5. Cached debrid check
        boolean hasUncachedMarker = UNCACHED_MARKER_PATTERN.matcher(combined).find();
        boolean hasCachedMarker = CACHED_MARKER_PATTERN.matcher(combined).find();
        boolean hasUrl = stream.url != null && !stream.url.trim().isEmpty();
        String addonContext = (stream.addonName != null ? stream.addonName : "") + " " + (stream.name != null ? stream.name : "");
        boolean fromDebridAddon = DEBRID_ADDON_PATTERN.matcher(addonContext).find();
        boolean cached = !hasUncachedMarker && (hasCachedMarker || (hasUrl && fromDebridAddon));
        // A known not-cached badge wins over a cached one: the row is KNOWN_UNCACHED either way.
        int cacheState = hasUncachedMarker ? KNOWN_UNCACHED : hasCachedMarker ? KNOWN_CACHED : UNKNOWN;

        // 6. Bad sources check
        Matcher badMatcher = BAD_SOURCE_PATTERN.matcher(combined);
        boolean badSource = false;
        String badSourceLabel = null;
        if (badMatcher.find()) {
            badSource = true;
            badSourceLabel = badMatcher.group(1).toUpperCase(Locale.ROOT);
        } else {
            Matcher tsMatcher = TS_CONTEXT_PATTERN.matcher(combined);
            if (tsMatcher.find()) {
                badSource = true;
                badSourceLabel = "TS";
            }
        }

        // 7. Remux and Codec check
        boolean remux = REMUX_PATTERN.matcher(combined).find();
        String codec = "unknown";
        int codecRank = 0;
        if (AV1_PATTERN.matcher(resText).find()) {
            codec = "AV1";
            codecRank = 2;
        } else if (HEVC_PATTERN.matcher(resText).find()) {
            codec = "HEVC";
            codecRank = 2;
        } else if (H264_PATTERN.matcher(resText).find()) {
            codec = "H264";
            codecRank = 1;
        }

        // 8. Seeders check
        int seeders = 0;
        Matcher seedMatcher = SEEDERS_PATTERN.matcher(combined);
        if (seedMatcher.find()) {
            String numStr = seedMatcher.group(1) != null ? seedMatcher.group(1) : seedMatcher.group(2);
            try {
                seeders = Integer.parseInt(numStr);
            } catch (NumberFormatException ignored) {
                seeders = 0;
            }
        }

        // 9. Production year and explicit dub marker (helpers read the addon name, the
        // first title line and the selected file name; sizes live on later title lines).
        int year = releaseYear(stream);
        boolean dub = hasDubMarker(stream);
        String dubLang = dub ? dubLangOf(stream) : "";

        return new ParsedMeta(
                resolution,
                aiUpscale,
                sizeBytes,
                sizeDisplay,
                hdr,
                dv,
                hdrLabel,
                cached,
                cacheState,
                badSource,
                badSourceLabel,
                remux,
                codec,
                codecRank,
                seeders,
                year,
                dub,
                dubLang
        );
    }

    private static long parseSizeToBytes(String numberStr, String unitRaw) {
        double value;
        try {
            value = Double.parseDouble(numberStr);
        } catch (NumberFormatException e) {
            return 0L;
        }
        String unit = unitRaw.toUpperCase(Locale.ROOT);
        double multiplier;
        if ("TIB".equals(unit)) {
            multiplier = 1024.0 * 1024.0 * 1024.0 * 1024.0;
        } else if ("TB".equals(unit)) {
            multiplier = 1000.0 * 1000.0 * 1000.0 * 1000.0;
        } else if ("GIB".equals(unit)) {
            multiplier = 1024.0 * 1024.0 * 1024.0;
        } else if ("GB".equals(unit)) {
            multiplier = 1000.0 * 1000.0 * 1000.0;
        } else if ("MIB".equals(unit)) {
            multiplier = 1024.0 * 1024.0;
        } else if ("MB".equals(unit)) {
            multiplier = 1000.0 * 1000.0;
        } else if ("KIB".equals(unit)) {
            multiplier = 1024.0;
        } else if ("KB".equals(unit)) {
            multiplier = 1000.0;
        } else {
            multiplier = 1.0;
        }
        return Math.round(value * multiplier);
    }

    /**
     * Computes a composite base-10 long score where every tier strictly dominates lower tiers:
     * - Cached bonus:      +1,000,000,000,000 (10^12)
     * - Resolution:        resolution * 100,000,000 (up to 216,000,000,000; min step = 24,000,000,000)
     * - HDR/DV bonus:      +10,000,000,000 (10^10)
     * - File size (MB):    min(sizeMB, 999,999) * 10,000 (up to 9,999,990,000)
     * - Codec tie-breaker: codecRank * 1,000 (up to 2,000)
     * - Seeders tie-break: min(seeders, 999) (up to 999)
     * - Bad source penalty: -10,000,000,000,000 (-10^13) if fallback bad source
     */
    private static long computeScore(ParsedMeta m) {
        long score = 0L;
        if (m.badSource) {
            score -= 10_000_000_000_000L;
        }
        if (m.cached) {
            score += 1_000_000_000_000L;
        }
        score += (long) m.resolution * 100_000_000L;
        if (m.hdr || m.dolbyVision) {
            score += 10_000_000_000L;
        }
        long sizeMb = Math.min(m.sizeBytes / 1_000_000L, 999_999L);
        score += sizeMb * 10_000L;
        score += (long) m.codecRank * 1_000L;
        score += Math.min(m.seeders, 999);
        return score;
    }

    private static String buildReason(
            Candidate current,
            Candidate comparison,
            boolean isWinner,
            boolean allUncached,
            boolean isMovie,
            int wantedYear) {

        ParsedMeta m = current.meta;
        List<String> parts = new ArrayList<String>();

        if (m.cached) {
            parts.add("cached");
        } else if (allUncached) {
            parts.add("uncached (all streams uncached)");
        } else {
            parts.add("uncached");
        }

        if (current.yearMismatch) {
            parts.add("wrong year (" + m.year + ")");
        }

        if (m.aiUpscale) {
            parts.add("4K AI Upscale (counts as 2160p)");
        } else if (m.resolution == 2160) {
            parts.add("4K (2160p)");
        } else if (m.resolution > 0) {
            parts.add(m.resolution + "p");
        } else {
            parts.add("unknown res");
        }

        parts.add(m.hdrLabel);

        if (current.aiMarker && !m.aiUpscale) {
            parts.add("AI upscale");
        }

        if (m.remux) {
            parts.add("REMUX");
        }

        parts.add(m.sizeDisplay);

        if (current.multi) {
            parts.add("pack or multi-episode");
        } else if (current.packFile) {
            parts.add("exact episode file in pack");
        }

        if (current.foreignDub) {
            parts.add("foreign audio (" + current.foreignDubLang + ")");
        }

        if (current.altCut) {
            parts.add("alternate cut");
        }

        if (current.dubMismatch) {
            parts.add("dub" + (m.dubLang.length() > 0 ? " " + m.dubLang : ""));
        }

        if (!"unknown".equals(m.codec)) {
            parts.add(m.codec);
        }

        if (m.seeders > 0) {
            parts.add(m.seeders + " seeds");
        }

        if (current.overLimit && comparison != null && comparison.overLimit) {
            parts.add("above device limit (" + m.resolution + "p > " + current.deviceLimit + "p)");
        }

        String summary = join(parts, ", ");

        if (comparison == null) {
            if (current.overLimit) {
                return summary + " - wins as only valid stream: above device limit (" + m.resolution + "p > " + current.deviceLimit + "p)";
            }
            return summary + " - wins as only valid stream";
        }

        ParsedMeta other = comparison.meta;
        boolean curHdr = m.hdr || m.dolbyVision;
        boolean othHdr = other.hdr || other.dolbyVision;

        if (isWinner) {
            if (current.overLimit != comparison.overLimit) {
                return summary + " - wins: within device limit (" + other.resolution + "p > " + comparison.deviceLimit + "p)";
            }
            if (m.cached != other.cached) {
                return summary + " - wins: cached/instant-play beats uncached";
            }
            if (current.yearMismatch != comparison.yearMismatch) {
                return summary + " - wins: catalogue year " + wantedYear + " (other row is " + other.year + ")";
            }
            if (current.multi != comparison.multi) {
                return summary + " - wins: single-episode file beats a pack";
            }
            if (current.foreignDub != comparison.foreignDub) {
                return summary + " - wins: original audio beats foreign-dub (" + comparison.foreignDubLang + ")";
            }
            if (current.altCut != comparison.altCut) {
                return summary + " - wins: broadcast cut beats alternate cut";
            }
            if (current.dubMismatch != comparison.dubMismatch) {
                return summary + " - wins: original audio beats other row's dub"
                        + (other.dubLang.length() > 0 ? " " + other.dubLang : "");
            }
            if (m.resolution != other.resolution) {
                if (m.aiUpscale && m.sizeBytes < other.sizeBytes) {
                    return summary + " - wins: 4K AI Upscale beats " + other.resolution + "p despite smaller file size";
                }
                return summary + " - wins: higher resolution (" + m.resolution + "p beats " + other.resolution + "p)";
            }
            if (curHdr != othHdr) {
                return summary + " - wins: " + m.hdrLabel + " beats SDR at " + m.resolution + "p despite smaller/different size";
            }
            if (current.aiMarker != comparison.aiMarker) {
                return summary + " - wins: AI upscale";
            }
            if (m.sizeBytes != other.sizeBytes) {
                return summary + " - wins: largest file (" + m.sizeDisplay + " vs " + other.sizeDisplay + ")"
                        + (isMovie && m.remux ? " for highest-bitrate movie REMUX" : "");
            }
            if (m.codecRank != other.codecRank) {
                return summary + " - wins tie-breaker: preferred codec (" + m.codec + ")";
            }
            if (m.seeders != other.seeders) {
                return summary + " - wins tie-breaker: more seeders (" + m.seeders + " vs " + other.seeders + ")";
            }
            return summary + " - tied for best";
        } else {
            if (current.overLimit != comparison.overLimit) {
                return summary + " - ranked lower: above device limit (" + m.resolution + "p > " + current.deviceLimit + "p)";
            }
            if (m.cached != other.cached) {
                return summary + " - ranked lower: uncached vs winner's cached stream";
            }
            if (current.yearMismatch != comparison.yearMismatch) {
                return summary + " - ranked lower: wrong year (" + m.year + " vs catalogue " + wantedYear + ")";
            }
            if (current.multi != comparison.multi) {
                return summary + " - ranked lower: " + (current.multi
                        ? "pack or multi-episode loses to winner's single-episode file"
                        : "single-episode file ranked below winner's pack");
            }
            if (current.foreignDub != comparison.foreignDub) {
                return summary + " - ranked lower: foreign-dub audio (" + current.foreignDubLang + ") loses to winner's original audio";
            }
            if (current.altCut != comparison.altCut) {
                return summary + " - ranked lower: alternate cut loses to winner's broadcast cut";
            }
            if (current.dubMismatch != comparison.dubMismatch) {
                return summary + " - ranked lower: dub" + (m.dubLang.length() > 0 ? " " + m.dubLang : "")
                        + " loses to winner's original audio";
            }
            if (m.resolution != other.resolution) {
                return summary + " - ranked lower: " + resolutionLabel(m, current.aiMarker) + " loses to winner's " + resolutionLabel(other, comparison.aiMarker);
            }
            if (curHdr != othHdr) {
                return summary + " - ranked lower: " + m.hdrLabel + " loses to winner's " + other.hdrLabel + " at same resolution";
            }
            if (current.aiMarker != comparison.aiMarker) {
                return summary + " - ranked lower: no AI upscale marker vs winner's AI upscale";
            }
            if (m.sizeBytes != other.sizeBytes) {
                return summary + " - ranked lower: smaller file (" + m.sizeDisplay + " vs winner's " + other.sizeDisplay + ")";
            }
            if (m.codecRank != other.codecRank) {
                return summary + " - ranked lower: codec " + m.codec + " loses to winner's " + other.codec;
            }
            if (m.seeders != other.seeders) {
                return summary + " - ranked lower: fewer seeders (" + m.seeders + " vs winner's " + other.seeders + ")";
            }
            return summary;
        }
    }

    // ---- pick log: one line per candidate so a pick can be explained from the log alone ----

    /** Most lines one pick writes: the header, the candidates and, when cut, a "more" line. */
    static final int MAX_LOG_LINES = 40;
    private static final int LOG_NAME_MAX = 90;
    private static final int LOG_ADDON_MAX = 30;
    private static final Pattern LOG_URL = Pattern.compile("(?:[A-Za-z][A-Za-z0-9+.-]*://|www\\.)\\S+");
    // Secret-looking runs: 24 or more letters and digits holding both, 16 or more hex digits, a UUID.
    private static final Pattern LOG_TOKEN = Pattern.compile(
            "(?<![A-Za-z0-9])(?:[0-9A-Fa-f]{8}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{12}"
                    + "|[0-9A-Fa-f]{16,}|(?=[A-Za-z0-9]*[0-9])(?=[A-Za-z0-9]*[A-Za-z])[A-Za-z0-9]{24,})(?![A-Za-z0-9])");
    private static final Pattern LOG_SPACE = Pattern.compile("\\s+");

    /**
     * Log lines for one pick, at most MAX_LOG_LINES: a header (candidates seen, ranked, dropped, the wanted
     * episode), then one line per ranked candidate (rank, resolution, HDR, size, cached, addon, release name)
     * and per candidate rank() skipped (dropped:reason, with the parsed and wanted episode for a mismatch).
     * Empty for an empty list, except the list rank() returns when every row was dropped (header and dropped
     * rows). Streams removed earlier by the title filter are logged by the caller.
     */
    public static List<String> explainLines(List<Ranked> ranked) {
        List<String> out = new ArrayList<String>();
        if (ranked == null || (ranked.isEmpty() && !(ranked instanceof NoneRanked))) {
            return out;
        }
        Seen seen = ranked instanceof NoneRanked ? ((NoneRanked) ranked).seen : null;
        for (Ranked r : ranked) {
            if (r != null && r.seen != null) {
                seen = r.seen;
                break;
            }
        }
        int skipped = seen == null ? 0 : seen.dropped.size();
        out.add("cands seen=" + (seen == null ? ranked.size() : seen.total) + " ranked=" + ranked.size()
                + " dropped=" + skipped + " wanted=" + wantedLabel(seen)
                + " (title mismatches are logged once as drop(meta mismatch) lines, before this block on a first pass)");
        // Build only the lines that are shown (the dropped rows are parsed here); count the rest.
        int total = ranked.size() + skipped;
        int room = MAX_LOG_LINES - 1;
        int shown = total <= room ? total : room - 1;
        List<String> lines = new ArrayList<String>();
        for (int i = 0; i < ranked.size() && lines.size() < shown; i++) {
            Ranked r = ranked.get(i);
            lines.add("cand rank=" + (i + 1) + " " + candidateFields(r.stream, r.meta, hasAiUpscaleMarker(r.stream)));
        }
        if (seen != null) {
            for (Dropped d : seen.dropped) {
                if (lines.size() >= shown) break;
                String why = Dropped.EPISODE.equals(d.reason)
                        ? "episode(parsed=" + parsedEpisodes(d.stream) + " wanted=" + wantedLabel(seen) + ")"
                        : d.reason;
                lines.add("cand dropped:" + why + " " + candidateFields(d.stream, parse(d.stream), hasAiUpscaleMarker(d.stream)));
            }
        }
        out.addAll(lines);
        if (total > room) {
            out.add("cand ... " + (total - shown) + " more not shown");
        }
        return out;
    }

    private static String wantedLabel(Seen seen) {
        if (seen == null) {
            return "?";
        }
        if (seen.movie) {
            return "movie";
        }
        if (seen.reqEpisode <= 0) {
            return "any";
        }
        return (seen.reqSeason > 0 ? "S" + seen.reqSeason : "") + "E" + seen.reqEpisode
                + (seen.absEpisode > 0 ? " abs=" + seen.absEpisode : "");
    }

    /** Episode numbers the stream's text names, as "S1E2,E4" ("season" when it names only another season). */
    static String parsedEpisodes(Stream stream) {
        try {
            String title = stream.title != null ? stream.title : "";
            String file = stream.fileName != null ? stream.fileName : "";
            List<int[]> eps = new ArrayList<int[]>();
            kindOfText((stream.name != null ? stream.name : "") + "\n"
                    + (file.length() > 0 ? title + "\n" + file : title), 0, 0, 0, eps);
            if (eps.isEmpty()) {
                return "season";
            }
            List<String> parts = new ArrayList<String>();
            for (int[] ep : eps) {
                String one = (ep[0] >= 0 ? "S" + ep[0] : "") + "E" + ep[1] + (ep[2] != ep[1] ? "-" + ep[2] : "");
                if (!parts.contains(one)) {
                    parts.add(one);
                }
            }
            return join(parts, ",");
        } catch (Throwable ignored) {
            return "?";
        }
    }

    /** aiMarker: the same flag the tie-break uses (hasAiUpscaleMarker), so the label and the tie-break line agree. */
    private static String resolutionLabel(ParsedMeta m, boolean aiMarker) {
        return aiMarker && m.resolution == 2160 ? "2160p AI-upscale" : m.resolution > 0 ? m.resolution + "p" : "unknown res";
    }

    private static String candidateFields(Stream stream, ParsedMeta m, boolean aiMarker) {
        String addon = stream.addonName.length() > 0 ? stream.addonName : stream.name.split("\\r?\\n", 2)[0];
        String release = stream.fileName.length() > 0 ? stream.fileName : stream.title.split("\\r?\\n", 2)[0];
        if (release.trim().length() == 0) {
            release = stream.name;
        }
        return "res=" + resolutionLabel(m, aiMarker) + " hdr=" + m.hdrLabel + " size=" + m.sizeDisplay
                + " cached=" + (m.cached ? "yes" : "no") + " addon=" + sanitizeForLog(addon, LOG_ADDON_MAX)
                + " name=" + sanitizeForLog(release, LOG_NAME_MAX)
                + (aiMarker && m.resolution != 2160 ? " ai=yes" : "");
    }

    /** One line of log text: links and secret-looking runs replaced, white space folded, cut to max characters. */
    static String sanitizeForLog(String text, int max) {
        String t = text == null ? "" : text;
        t = LOG_URL.matcher(t).replaceAll("<url>");
        t = LOG_TOKEN.matcher(t).replaceAll("<token>");
        t = LOG_SPACE.matcher(t).replaceAll(" ").trim();
        if (t.length() > max) {
            int cut = max - 3;
            if (cut > 0 && Character.isHighSurrogate(t.charAt(cut - 1))) {
                cut--;
            }
            t = t.substring(0, cut) + "...";
        }
        return t;
    }

    /** True for an addon notice card (warning sign or a block/limit message) that is not a real stream. */
    public static boolean isWarningCard(Stream stream) {
        String name = stream.name;
        return name.indexOf('⚠') >= 0 || name.indexOf('⛔') >= 0
                || stream.title.indexOf('⚠') >= 0;
    }

    /**
     * Normalises a title for matching: Unicode NFKD with combining marks stripped, apostrophe variants
     * (' ’ ` ´) dropped so "Grey's" equals "Greys", × read as x, every other
     * non-alphanumeric run turned into one space, lower-cased. Non-Latin text is dropped.
     */
    public static String normalizeTitle(String s) {
        if (s == null) return "";
        String t = MARKS.matcher(java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFKD))
                .replaceAll("")
                .replace("ß", "ss").replace("ø", "o").replace("Ø", "O").replace("æ", "ae")
                .replace("Æ", "AE").replace("œ", "oe").replace("ł", "l").replace("Ł", "L")
                .replace("đ", "d").replace("×", "x");
        t = APOSTROPHES.matcher(t).replaceAll("");
        return NON_ALNUM.matcher(t.toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
    }

    // Compiled once: normalizeTitle and the title match run for every row of a stream list.
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern APOSTROPHES = Pattern.compile("['‘’ʼʻ`´]");
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9]+");
    private static final Pattern YEAR_SUFFIX = Pattern.compile("\\s*[(\\[]\\s*(?:19|20)\\d{2}[^)\\]]*[)\\]]\\s*$");
    private static final Pattern ROMAN_OR_DIGIT = Pattern.compile("ii|iii|iv|v|vi|vii|viii|ix|[2-9]");
    private static final Pattern FILLER_ONLY = Pattern.compile(
            "(?:(?:season|series|part|episode|chapter|vol|volume|movie|film|the|and|of|in|a|\\d+) ?)+");

    /**
     * True when the stream text names one of the already normalised candidate titles (normalizeTitle
     * output). Words match as tokens; a title written without separators ("ReZero", "FateZero") matches
     * when consecutive tokens concatenate to the title. An empty candidate list accepts everything.
     */
    public static boolean titleMatches(String streamText, List<String> candidates) {
        try {
            if (candidates == null || candidates.isEmpty()) return true;
            List<String> list = new ArrayList<String>();
            for (String t : normalizeTitle(streamText).split(" ")) {
                if (t.length() > 0) list.add(t);
            }
            java.util.Set<String> tokens = new java.util.HashSet<String>(list);
            for (String raw : candidates) {
                String candidate = normalizeTitle(raw);
                if (matchesSingleTitle(tokens, candidate) || matchesCompact(list, candidate)) return true;
                // Release names often drop a leading brand or possessive ("Agents of S.H.I.E.L.D.").
                String bare = withoutBrandPrefix(candidate);
                if (bare != null && matchesCompact(list, bare)) return true;
            }
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * Like titleMatches(streamText, candidates), and also true when the stream text writes the MAIN title
     * of a long name ("ReZero", "Re.Zero", "Re Zero" for "Re:ZERO -Starting Life in Another World-").
     * mainTitles come from mainTitles(rawName). Only the compact form is used for them (consecutive
     * tokens concatenate to the whole main title), never the partial word match, so "Zero S01E01" or
     * "Re S01E01" still do not match. A null or empty list behaves exactly like the two-argument method.
     * Spin-offs that share the main title ("Attack on Titan: Junior High" vs "Attack on Titan") cannot be told
     * apart from "Code Geass: Lelouch of the Rebellion" vs "Code Geass" by name alone; the main title wins
     * in both directions and the season/episode checks and the addon's own id lookup separate them.
     */
    public static boolean titleMatches(String streamText, List<String> candidates, List<String> mainTitles) {
        try {
            if (titleMatches(streamText, candidates)) return true;
            if (mainTitles == null || mainTitles.isEmpty()) return false;
            List<String> list = new ArrayList<String>();
            for (String t : normalizeTitle(streamText).split(" ")) {
                if (t.length() > 0) list.add(t);
            }
            for (String mainTitle : mainTitles) {
                if (mainTitle != null && matchesCompact(list, mainTitle)) return true;
            }
            return false;
        } catch (Throwable ignored) {
            return titleMatches(streamText, candidates);
        }
    }

    /**
     * The three-argument titleMatches with everything that depends only on the meta name done once
     * (candidate normalisation, brand prefixes), so a list of rows pays only for each row's own text.
     * Same answers as titleMatches(streamText, candidates, mainTitles) for every input.
     */
    public static final class TitleMatcher {
        private final boolean acceptAll;
        private final List<String> candidates = new ArrayList<String>();
        private final List<String> bares = new ArrayList<String>();
        private final List<String> mains;
        private final List<String> nativeKeys = new ArrayList<String>();
        /** PK-13 gate fields (empty with the old constructors): full meta tokens, catalogue year, alt titles. */
        private final List<String> gateMeta = new ArrayList<String>();
        private final List<String> gateAlts = new ArrayList<String>();
        private int gateYear;

        public TitleMatcher(List<String> rawCandidates, List<String> mainTitles) {
            this(rawCandidates, mainTitles, null);
        }

        /**
         * nativeAliases: titles written in the show's own script (Japanese, Korean, Chinese). They are used only
         * when the Latin matching says no, and only the usable ones (usableNativeAlias); see nativeKey.
         */
        public TitleMatcher(List<String> rawCandidates, List<String> mainTitles, List<String> nativeAliases) {
            acceptAll = rawCandidates == null || rawCandidates.isEmpty();
            if (!acceptAll) {
                for (String raw : rawCandidates) {
                    String candidate = normalizeTitle(raw);
                    candidates.add(candidate);
                    bares.add(withoutBrandPrefix(candidate));
                }
            }
            mains = mainTitles == null ? new ArrayList<String>() : mainTitles;
            if (nativeAliases != null) {
                for (String a : nativeAliases) {
                    String k = nativeKey(a);
                    if (usableNativeAlias(k) && !nativeKeys.contains(k)) nativeKeys.add(k);
                }
            }
        }

        /** Gated pre-filter matcher: old answers plus the single-word mains in mainTitles. Strict verdict: {@link #strictEligible}. */
        public TitleMatcher(List<String> rawCandidates, List<String> mainTitles, List<String> nativeAliases,
                            String metaName, int wantedYear, List<String> altTitles) {
            this(rawCandidates, mainTitles, nativeAliases);
            gateYear = wantedYear;
            String base = metaName == null ? "" : YEAR_SUFFIX.matcher(metaName).replaceAll("");
            for (String t : normalizeTitle(base).split(" ")) {
                if (t.length() > 0) gateMeta.add(t);
            }
            if (altTitles != null) {
                for (String a : altTitles) {
                    String n = normalizeTitle(a);
                    if (n.length() > 0 && !gateAlts.contains(n)) gateAlts.add(n);
                }
                String metaStr = join(gateMeta, " ");
                if (metaStr.length() > 0) {
                    for (String a : altTitles) {
                        String n = normalizeTitle(a);
                        if (n.startsWith(metaStr + " ")) {
                            String tail = n.substring(metaStr.length() + 1).trim();
                            if (tail.length() > 0 && !gateAlts.contains(tail)) gateAlts.add(tail);
                        }
                    }
                }
            }
        }

        public boolean matches(String streamText) {
            return matchVia(streamText, "") != null;
        }

        /** The usable native aliases (nativeKey form) this matcher knows. */
        public List<String> nativeAliases() {
            return new ArrayList<String>(nativeKeys);
        }

        /**
         * null when the row does not match, "" when the Latin title matching accepts it (exactly the answer of
         * matches(streamText) before native aliases existed), else the native alias that accepted it.
         * fileName is the file the addon selected (may be ""); it is read only for native aliases, because a
         * release often names the show only there.
         */
        public String matchVia(String streamText, String fileName) {
            if (acceptAll) return "";
            if (latinMatches(streamText)) return "";
            if (nativeKeys.isEmpty()) return null;
            try {
                String a = nativeHit(streamText);
                if (a == null && fileName != null && fileName.length() > 0) a = nativeHit(fileName);
                return a;
            } catch (Throwable ignored) {
                return null;
            }
        }

        private String nativeHit(String text) {
            boolean[] sepBefore = new boolean[text.length() * 4 + 2];
            String rowKey = nativeKey(text, sepBefore);
            if (rowKey.length() == 0) return null;
            for (String k : nativeKeys) {
                if (nativeContains(rowKey, k, sepBefore)) return k;
            }
            return null;
        }

        private boolean latinMatches(String streamText) {
            try {
                List<String> list = new ArrayList<String>();
                for (String t : normalizeTitle(streamText).split(" ")) {
                    if (t.length() > 0) list.add(t);
                }
                java.util.Set<String> tokens = new java.util.HashSet<String>(list);
                for (int i = 0; i < candidates.size(); i++) {
                    String candidate = candidates.get(i);
                    if (matchesSingleTitle(tokens, candidate) || matchesCompact(list, candidate)) return true;
                    String bare = bares.get(i);
                    if (bare != null && matchesCompact(list, bare)) return true;
                }
                for (String mainTitle : mains) {
                    if (mainTitle != null && (matchesCompact(list, mainTitle)
                            || (!gateMeta.isEmpty() && mainTitle.indexOf(' ') < 0 && tokens.contains(mainTitle)))) return true;
                }
                return false;
            } catch (Throwable ignored) {
                return true;
            }
        }

        /** Strict post-rank verdict: full hit stands unless extra words name another show; a main-only hit needs the catalogue year too. */
        public boolean strictEligible(Stream stream) {
            if (stream == null) return false;
            if (acceptAll) return true;
            String fullText = (stream.name == null ? "" : stream.name) + " " + (stream.title == null ? "" : stream.title)
                    + (stream.fileName != null && stream.fileName.length() > 0 ? " " + stream.fileName : "");
            List<String> list = tokensOf(fullText);
            java.util.Set<String> tokens = new java.util.HashSet<String>(list);
            boolean fullHit = false;
            for (int i = 0; i < candidates.size() && !fullHit; i++) {
                String cand = candidates.get(i);
                boolean subOk = true;
                for (String m : mains) {
                    if (m != null && cand.startsWith(m + " ")) {
                        String sub = cand.substring(m.length() + 1).trim();
                        subOk = sub.isEmpty() || matchesSingleTitle(tokens, sub) || matchesCompact(list, sub);
                        break;
                    }
                }
                if (subOk && (matchesSingleTitle(tokens, cand) || matchesCompact(list, cand))) fullHit = true;
                String bare = bares.get(i);
                if (!fullHit && bare != null && matchesCompact(list, bare)) fullHit = true;
            }
            boolean mainHit = false;
            for (String m : mains) {
                if (m != null && (matchesCompact(list, m) || (m.indexOf(' ') < 0 && tokens.contains(m)))) { mainHit = true; break; }
            }
            String titleLine = releaseLine(stream.title);
            List<String> titleList = tokensOf(titleLine);
            boolean titleLb = titleLine.trim().startsWith("[");
            boolean extraBad;
            if (containsSeq(titleList, titleLb, gateMeta)) {
                extraBad = extrasReject(titleList, titleLb, gateMeta, gateAlts);
            } else {
                List<String> nameList = tokensOf(firstLine(stream.name));
                boolean nameLb = firstLine(stream.name).trim().startsWith("[");
                if (!containsSeq(nameList, nameLb, gateMeta) && stream.fileName != null && stream.fileName.length() > 0) {
                    List<String> fileList = tokensOf(stream.fileName);
                    if (containsSeq(fileList, false, gateMeta)) extraBad = extrasReject(fileList, false, gateMeta, gateAlts);
                    else extraBad = extrasReject(nameList, nameLb, gateMeta, gateAlts);
                } else {
                    extraBad = extrasReject(nameList, nameLb, gateMeta, gateAlts);
                }
            }
            if ((!fullHit && !mainHit) || (mainHit && !fullHit && !yearWithinOne(stream, gateYear))
                    || extraBad) {
                String via = nativeHit(fullText);
                return via != null;
            }
            return true;
        }
    }

    /**
     * Title key for text in any script: NFKC, lower-case, only letters and digits of any script kept, no
     * separators (a Japanese title with a space and "#3" after it becomes one run). normalizeTitle (the Latin
     * matching) is unchanged; this key is used only for native-script aliases.
     */
    public static String nativeKey(String s) {
        return nativeKey(s, null);
    }

    /** sepBefore (optional, at least s.length() + 1 long) is set at each key index that had a separator right before it. */
    static String nativeKey(String s, boolean[] sepBefore) {
        if (s == null) return "";
        String t = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(t.length());
        boolean sep = false;
        for (int i = 0; i < t.length(); ) {
            int cp = t.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.isLetterOrDigit(cp)) {
                if (sep && sepBefore != null && sb.length() < sepBefore.length) sepBefore[sb.length()] = true;
                sep = false;
                sb.appendCodePoint(cp);
            } else {
                sep = true;
            }
        }
        if (sep && sepBefore != null && sb.length() < sepBefore.length) sepBefore[sb.length()] = true;
        return sb.toString();
    }

    /**
     * True when a nativeKey may ACCEPT a row: it holds at least one letter that is not Latin (a Latin title goes
     * through the normal matcher) and either 3 or more letters of any script or 2 or more ideographs/kana.
     * A key that is only digits, or 1-2 characters, never accepts anything (a lone digit, one ideograph, "6" plus one ideograph).
     */
    public static boolean usableNativeAlias(String key) {
        if (key == null) return false;
        int letters = 0, cjk = 0;
        boolean nonLatin = false;
        for (int i = 0; i < key.length(); ) {
            int cp = key.codePointAt(i);
            i += Character.charCount(cp);
            if (!Character.isLetter(cp)) continue;
            letters++;
            Character.UnicodeScript sc = Character.UnicodeScript.of(cp);
            if (sc == Character.UnicodeScript.HAN || sc == Character.UnicodeScript.HIRAGANA
                    || sc == Character.UnicodeScript.KATAKANA) cjk++;
            if (sc != Character.UnicodeScript.LATIN && sc != Character.UnicodeScript.COMMON
                    && sc != Character.UnicodeScript.INHERITED) nonLatin = true;
        }
        return nonLatin && (letters >= 3 || cjk >= 2);
    }

    /** True when the key has an ideograph, kana or Hangul letter (Japanese, Chinese, Korean). */
    public static boolean hasEastAsianLetter(String key) {
        if (key == null) return false;
        for (int i = 0; i < key.length(); ) {
            int cp = key.codePointAt(i);
            i += Character.charCount(cp);
            Character.UnicodeScript sc = Character.UnicodeScript.of(cp);
            if (sc == Character.UnicodeScript.HAN || sc == Character.UnicodeScript.HIRAGANA
                    || sc == Character.UnicodeScript.KATAKANA || sc == Character.UnicodeScript.HANGUL) return true;
        }
        return false;
    }

    /**
     * The alias occurs in the row key. A digit at an edge of the alias must not continue into another digit of the
     * row with no separator between them (an alias ending in 2 is not found inside "...25", but is in "... 2 2023"),
     * so a numbered title is not matched by a longer number. sepBefore: see nativeKey (null = no separators known).
     */
    static boolean nativeContains(String rowKey, String alias, boolean[] sepBefore) {
        if (alias.length() == 0) return false;
        int from = 0;
        int at;
        while ((at = rowKey.indexOf(alias, from)) >= 0) {
            int end = at + alias.length();
            boolean sepAt = sepBefore != null && at < sepBefore.length && sepBefore[at];
            boolean sepEnd = sepBefore != null && end < sepBefore.length && sepBefore[end];
            boolean startOk = at == 0 || !Character.isDigit(alias.codePointAt(0))
                    || !Character.isDigit(rowKey.codePointBefore(at)) || sepAt;
            boolean endOk = end >= rowKey.length() || !Character.isDigit(alias.codePointBefore(alias.length()))
                    || !Character.isDigit(rowKey.codePointAt(end)) || sepEnd;
            // A letter, ideograph or kana right next to the alias continues the title ("...fu" inside a longer
            // name); a season marker right after it is allowed, kindOfText reads that season.
            boolean startWord = at == 0 || sepAt || !Character.isLetter(rowKey.codePointBefore(at));
            boolean endWord = end >= rowKey.length() || sepEnd || !Character.isLetter(rowKey.codePointAt(end))
                    || matchesSeasonTail(rowKey, end, sepBefore);
            if (startOk && endOk && startWord && endWord) return true;
            from = at + 1;
        }
        return false;
    }

    private static boolean matchesSeasonTail(String rowKey, int end, boolean[] sepBefore) {
        if (SEASON_TAIL.matcher(rowKey).region(end, rowKey.length()).lookingAt()) return true;
        // Single-letter Roman V after an alias: accept when followed by end or a separator (so "v2" revision is not matched).
        if (rowKey.charAt(end) == 'v') {
            int next = end + 1;
            return next >= rowKey.length() || (sepBefore != null && next < sepBefore.length && sepBefore[next]);
        }
        return false;
    }

    // A season marker at the start of what follows an alias in a nativeKey (lower case, NFKC, no separators).
    private static final Pattern SEASON_TAIL = Pattern.compile(
            "(?:\u7b2c?\\d{1,2}(?:\u671f(?!\u751f|\u9593)|\u5b63(?!\u7bc0|\u5ea6)|\u30b7\u30fc\u30ba\u30f3)"
                    + "|\u7b2c[\u4e00\u4e8c\u4e09\u56db\u4e94\u516d\u4e03\u516b\u4e5d\u5341](?:\u671f(?!\u751f|\u9593)|\u5b63(?!\u7bc0|\u5ea6)|\u30b7\u30fc\u30ba\u30f3)"
                    + "|[\u4e8c\u4e09\u56db\u4e94\u516d\u4e03\u516b\u4e5d\u5341]\u671f(?!\u751f|\u9593)"
                    + "|(?:\u30b7\u30fc\u30ba\u30f3|\uc2dc\uc98c)\\d{1,2}"
                    + "|(?:\u30d5\u30a1\u30fc\u30b9\u30c8|\u30bb\u30ab\u30f3\u30c9|\u30b5\u30fc\u30c9|\u30d5\u30a9\u30fc\u30b9|\u30d5\u30a3\u30d5\u30b9|\u30d5\u30a1\u30a4\u30ca\u30eb)\u30b7\u30fc\u30ba\u30f3"
                    + "|\u6700\u7d42(?:\u671f|\u30b7\u30fc\u30ba\u30f3|\u5b63)"
                    + "|(?:seasons?|s)\\d{1,2}(?:e\\d|(?![a-z]))"
                    + "|(?:\\d{1,2}(?:st|nd|rd|th)|first|second|third|fourth|fifth|final)season"
                    + "|(?:viii|vii|vi|iii|ii|iv|ix)(?![a-z]))");

    /**
     * Normalised main titles of a RAW meta name, longest first: the text before each subtitle separator
     * (" - ", " -", en dash, "~", ": "), kept when it has at least two words (a one-word franchise name like "Batman" would match unrelated films), its
     * compact form has at least 5 letters/digits and it differs
     * from the whole name. A trailing "(2016)" is ignored. "Re: Zero - Starting Life..." gives ["re zero"]
     * (the 2-letter "Re" before ": " is too short); "Grey's Anatomy" gives [].
     */
    public static List<String> mainTitles(String rawName) {
        List<String> results = new ArrayList<String>();
        if (rawName == null || rawName.trim().length() == 0) return results;
        try {
            String stripped = YEAR_SUFFIX.matcher(rawName).replaceAll("");
            String fullNorm = normalizeTitle(stripped);
            String[] separators = {" - ", " -", " – ", "–", "~", ": "};
            for (String sep : separators) {
                int idx = -1;
                while ((idx = stripped.indexOf(sep, idx + 1)) != -1) {
                    String norm = normalizeTitle(stripped.substring(0, idx));
                    if (norm.indexOf(' ') > 0 && norm.replace(" ", "").length() >= 5 && !norm.equals(fullNorm) && !results.contains(norm)) {
                        results.add(norm);
                    }
                }
            }
            java.util.Collections.sort(results, new java.util.Comparator<String>() {
                @Override
                public int compare(String a, String b) {
                    return b.length() - a.length();
                }
            });
        } catch (Throwable ignored) {
            // Optional extra; the plain matcher still runs.
        }
        return results;
    }

    /** Pre-filter mains: multi-word mains plus the single-word main before the first ':' or ' - '. */
    static List<String> gatedMains(String rawName) {
        List<String> out = new ArrayList<String>(mainTitles(rawName));
        try {
            String stripped = YEAR_SUFFIX.matcher(rawName == null ? "" : rawName).replaceAll("");
            int cut = -1;
            int colon = stripped.indexOf(':');
            int dash = stripped.indexOf(" - ");
            if (colon >= 0) cut = colon;
            if (dash >= 0 && (cut < 0 || dash < cut)) cut = dash;
            if (cut >= 0) {
                String norm = normalizeTitle(stripped.substring(0, cut));
                if (norm.indexOf(' ') < 0 && norm.length() >= 4 && !out.contains(norm)) out.add(norm);
            }
        } catch (Throwable ignored) {
            // Optional extra; the plain matcher still runs.
        }
        return out;
    }

    /** First line of a possibly multi-line addon field; never the line-2+ description metadata. */
    static String firstLine(String t) {
        if (t == null) return "";
        int nl = t.indexOf('\n');
        return nl < 0 ? t : t.substring(0, nl);
    }

    /** Release line of a title: first line, or line 2 when line 1 is only a bracket badge. */
    static String releaseLine(String t) {
        if (t == null) return "";
        String[] lines = t.split("\\r?\\n");
        if (lines.length >= 2 && lines[0].matches("\\s*(\\[[^\\]]*\\]\\s*)+")) return lines[1];
        return firstLine(t);
    }

    /** Normalized tokens of any text (empty list, never null). */
    static List<String> tokensOf(String text) {
        List<String> out = new ArrayList<String>();
        for (String t : normalizeTitle(text == null ? "" : text).split(" ")) if (t.length() > 0) out.add(t);
        return out;
    }

    /** True when the meta token run occurs in the row tokens (honouring the lead-bracket skip). */
    static boolean containsSeq(List<String> rowTokens, boolean leadBracket, List<String> metaTokens) {
        if (rowTokens == null || metaTokens == null || metaTokens.isEmpty()) return false;
        int from = (leadBracket && !rowTokens.isEmpty()) ? 1 : 0;
        for (int i = from; i + metaTokens.size() <= rowTokens.size(); i++) {
            int k = 0;
            while (k < metaTokens.size() && rowTokens.get(i + k).equals(metaTokens.get(k))) k++;
            if (k >= metaTokens.size()) return true;
        }
        return false;
    }

    /** True when the release names the catalogue year (within 1) on its NAME/first line/file only. */
    static boolean yearWithinOne(Stream stream, int wantedYear) {
        try {
            if (stream == null || wantedYear <= 0) return false;
            String[] parts = {firstLine(stream.name), firstLine(stream.title), stream.fileName};
            for (String p : parts) {
                for (Integer y : allYearsIn(p == null ? "" : p)) if (Math.abs(y - wantedYear) <= 1) return true;
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static final java.util.Set<String> CUT_TOKENS = new java.util.HashSet<String>(java.util.Arrays.asList(
            ("season,seasons,episode,episodes,ep,part,parts,cour,vol,volume,first,second,third,fourth,fifth,final,"
            + "complete,collection,pack,packs,integrale,full,series,480p,576p,720p,1080p,1440p,2160p,4320p,"
            + "480i,576i,720i,1080i,4k,8k,2k,uhd,fhd,qhd,hd,sd,3d,bd,bluray,brrip,bdrip,bdr,webrip,webdl,web,dl,"
            + "hdrip,hdtv,pdtv,sdtv,dvdrip,dvdscr,dvd,cam,ts,tc,r5,screener,scr,remux,x264,x265,h264,h265,hevc,"
            + "avc,av1,xvid,10bit,8bit,hdr,hdr10,dv,dolby,vision,atmos,truehd,dts,ac3,aac,mp3,flac,"
            + "amzn,nf,netflix,dsnp,atvp,hmax,max,hulu,cr,sdr,dovi,ddp,ddp5,dd5,eac3,opus,mkv,mp4,avi,"
            + "us,uk,au,ca,jp,jpn,eng,multi,dual,audio,sub,subs,dub,dubbed,subbed,proper,repack,internal,"
            + "remastered,extended,uncut,unrated,uncensored,imax,directors,cut,theatrical,hybrid,"
            + "1st,2nd,3rd,4th,5th,h,264,265,10,bit").split(",")));

    private static final java.util.Set<String> GROUP_TOKENS = new java.util.HashSet<String>(java.util.Arrays.asList(
            ("ettv,eztv,yify,yts,mx,rarbg,rbg,fgt,cmrg,galaxyrg,tgx,ion10,sparks,postx,geckos,"
            + "subsplease,erai,horriblesubs,commie,fff,ddn,judas,kametsu,saon,nyan,puya").split(",")));

    private static final Pattern EP_TOKEN = Pattern.compile(
            "s\\d{1,2}ep?\\d{1,4}.*|s\\d{1,2}|e\\d{1,4}|ep\\d{1,4}|\\d{1,2}x\\d{1,3}"
            + "|\\d{1,4}(?:v\\d{1,2})?|\\d{1,2}(?:st|nd|rd|th)|\\d{3,4}x\\d{3,4}|\\d{3,4}[pi]|[248]k");

    /** True for the token ending the show-name part: season/episode, resolution, source, pack. */
    static boolean isCutToken(String t) {
        return t != null && (CUT_TOKENS.contains(t) || EP_TOKEN.matcher(t).matches());
    }

    /** True for an extra word that does not change the show: year, quality/source, S/E, group. */
    static boolean isAllowedExtra(String t) {
        return t != null && (t.matches("(?:19|20)\\d{2}") || GROUP_TOKENS.contains(t) || isCutToken(t));
    }

    /** True when the release names the full title plus words of a DIFFERENT show (exact full rows have none: never rejected). */
    static boolean extrasReject(List<String> rowTokens, boolean leadBracket, List<String> metaTokens,
                                List<String> altNorms) {
        try {
            if (rowTokens == null || metaTokens == null || metaTokens.isEmpty()) return false;
            int from = (leadBracket && !rowTokens.isEmpty()) ? 1 : 0;
            boolean sawBad = false;
            for (int i = from; i + metaTokens.size() <= rowTokens.size(); i++) {
                int k = 0;
                while (k < metaTokens.size() && rowTokens.get(i + k).equals(metaTokens.get(k))) k++;
                if (k < metaTokens.size()) continue;
                int end = i + metaTokens.size();
                int cut = rowTokens.size();
                for (int j = end; j < rowTokens.size(); j++) if (isCutToken(rowTokens.get(j))) { cut = j; break; }
                if (cut <= end) return false;
                StringBuilder sb = new StringBuilder();
                boolean bad = false;
                for (int j = end; j < cut; j++) {
                    if (j > end) sb.append(' ');
                    sb.append(rowTokens.get(j));
                    bad |= !isAllowedExtra(rowTokens.get(j));
                }
                if (altNorms != null && altNorms.contains(sb.toString())) return false;
                if (!bad) return false;
                sawBad = true;
            }
            return sawBad;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Droppable brand or author prefixes (normalizeTitle form: apostrophes gone, words separated by one space). */
    private static final String[] BRAND_PREFIXES = {
            "marvels", "marvel", "dcs", "dc", "tom clancys", "disneys", "disney", "netflixs",
            "stephen kings", "agatha christies", "tyler perrys", "dr seusss", "dr seuss",
            "shonda rhimes", "guillermo del toros", "jim hensons", "steven spielbergs", "tim burtons",
            "neil gaimans", "roald dahls", "terry pratchetts", "j r r tolkiens"
    };

    /**
     * Candidate without a leading brand from the explicit BRAND_PREFIXES list ("marvels agents of s h i e l d"
     * gives "agents of s h i e l d"; "tom clancys jack ryan" gives "jack ryan"). The prefix must be whole
     * words at the start. Null when there is nothing to drop, or when the rest has no real title word
     * ("season 1"). The caller requires the whole rest as a phrase in the stream, so "Agents" alone never
     * matches. No guessing from a trailing s: "Greys Anatomy" and "Girls Last Tour" stay whole.
     */
    static String withoutBrandPrefix(String candidate) {
        for (String prefix : BRAND_PREFIXES) {
            if (!candidate.startsWith(prefix + " ")) continue;
            String bare = candidate.substring(prefix.length() + 1).trim();
            if (bare.length() == 0) return null;
            // The rest must carry a real title word, not just "season 1" or "the".
            return FILLER_ONLY.matcher(bare).matches() ? null : bare;
        }
        return null;
    }

    private static boolean matchesCompact(List<String> tokens, String candidate) {
        String target = candidate.replace(" ", "");
        if (target.length() < 5) return false;
        for (int i = 0; i < tokens.size(); i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = i; j < tokens.size() && sb.length() < target.length(); j++) {
                sb.append(tokens.get(j));
            }
            if (sb.length() == target.length() && sb.toString().equals(target)) return true;
        }
        return false;
    }

    private static boolean matchesSingleTitle(java.util.Set<String> tokens, String name) {
        String[] words = name.split(" ");
        if (words.length > 1) {
            String last = words[words.length - 1];
            if (ROMAN_OR_DIGIT.matcher(last).matches() && !tokens.contains(last)) return false;
        }
        int significant = 0;
        int matched = 0;
        for (String word : words) {
            if (word.length() < 3 || word.equals("the") || word.equals("and") || word.equals("der")
                    || word.equals("die") || word.equals("das") || word.equals("des")
                    || word.equals("no") || word.equals("wa") || word.equals("ni") || word.equals("ga")) {
                continue;
            }
            significant++;
            if (tokens.contains(word)) matched++;
        }
        if (significant == 0) return true;
        // A plural first word cannot be dropped by the partial match ("Girls Last Tour" is not "Last Tour");
        // real brand prefixes go through BRAND_PREFIXES.
        if (significant >= 3 && words[0].length() >= 4 && words[0].endsWith("s") && !tokens.contains(words[0])) {
            return false;
        }
        // Both words of a two-word title are required ("Attack on Titan" needs attack and titan).
        return significant >= 2 ? matched >= 2 : matched >= 1;
    }

    private static String join(List<String> items, String delimiter) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(delimiter);
            }
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    private static int limitFor(DecodeLimit limit, String codec) {
        if (limit == null) return DecodeLimit.FALLBACK_HEIGHT;
        int h = limit.maxHeight(codec);
        if (h > 0) return h;
        if (codec == null || "unknown".equalsIgnoreCase(codec)) {
            int best = Math.max(limit.maxHeight("HEVC"),
                    Math.max(limit.maxHeight("H264"), limit.maxHeight("AV1")));
            if (best > 0) return best;
        }
        return DecodeLimit.FALLBACK_HEIGHT;
    }

    private static final class Candidate {
        final Stream stream;
        final ParsedMeta meta;
        final long score;
        boolean multi;
        boolean packFile;
        boolean aiMarker;
        boolean altCut;
        boolean yearMismatch;
        boolean dubMismatch;
        boolean overLimit;
        int deviceLimit;
        String foreignDubLang = "";
        boolean foreignDub;

        Candidate(Stream stream, ParsedMeta meta, long score) {
            this.stream = stream;
            this.meta = meta;
            this.score = score;
        }
    }
}

