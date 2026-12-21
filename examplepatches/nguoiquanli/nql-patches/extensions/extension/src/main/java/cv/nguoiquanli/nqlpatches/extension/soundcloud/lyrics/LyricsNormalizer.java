package cv.nguoiquanli.nqlpatches.extension.soundcloud.lyrics;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LyricsNormalizer {

    private static final Pattern ALL_BRACKETS = Pattern.compile(
            "\\s*(?:\\([^)]*\\)|\\[[^\\]]*]|【[^】]*】|（[^）]*）)");

    private static final Pattern SPEED_MOD_TAG = Pattern.compile(
            "(?i)(?:\\bslowed\\b|\\breverb\\b|\\bspeed\\s*up\\b|\\bsped\\s*up\\b|\\bnight\\s*core\\b|\\bnoghtcore\\b|\\bpitched\\b|\\bchopped\\b|\\bscrewed\\b)");

    private static final Pattern TRAILING_TAGS = Pattern.compile(
            "(?i)\\s*(?:[-–—|/]\\s*)?(?<![\\p{L}\\p{N}])(?:slowed\\s*(?:\\+|&|and)?\\s*reverb|sped\\s*up|speed\\s*up|nightcore|noghtcore|"
                    + "extended\\s*(?:mix|version)?|radio\\s*edit|instrumental|official\\s*(?:audio|video|lyric\\s*video)?|"
                    + "remaster(?:ed)?(?:\\s*\\d{4})?|prod\\.?\\s+by\\s+.+|(?:feat|ft)\\.?\\s+.+)$");

    private static final Pattern FEAT_PATTERN = Pattern.compile("(?i)\\s+(?:feat|ft|featuring)\\.?\\s+[^\\-–—(|]+");
    private static final Pattern PUNCTUATION = Pattern.compile("[\\p{Punct}&&[^']]");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");
    private static final Pattern DASH_SPLIT = Pattern.compile("\\s+[-–—]\\s+");

    public static final class SearchCandidate {
        public final String artist;
        public final String title;

        public SearchCandidate(String artist, String title) {
            this.artist = artist == null ? "" : artist.trim();
            this.title = title == null ? "" : title.trim();
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof SearchCandidate)) return false;
            SearchCandidate other = (SearchCandidate) o;
            return artist.equalsIgnoreCase(other.artist) && title.equalsIgnoreCase(other.title);
        }

        @Override
        public int hashCode() {
            return (artist.toLowerCase(Locale.ROOT) + "::" + title.toLowerCase(Locale.ROOT)).hashCode();
        }
    }

    public static boolean isSpeedModifiedTitle(String rawTitle) {
        return rawTitle != null && SPEED_MOD_TAG.matcher(rawTitle).find();
    }

    public static String cleanTitle(String raw) {
        if (raw == null) return "";
        String s = raw.replace('\u00A0', ' ').replace('|', ' ');
        s = ALL_BRACKETS.matcher(s).replaceAll(" ");
        s = TRAILING_TAGS.matcher(s).replaceAll(" ");
        s = FEAT_PATTERN.matcher(s).replaceAll(" ");
        s = s.replaceAll("[\\[\\]()]+", " ");
        s = MULTI_SPACE.matcher(s).replaceAll(" ").trim();
        while (s.endsWith("-") || s.endsWith("–") || s.endsWith("—")) {
            s = s.substring(0, s.length() - 1).trim();
        }
        return s.isEmpty() ? raw.trim() : s;
    }

    public static String cleanArtist(String raw) {
        if (raw == null) return "";
        String s = raw.replace('\u00A0', ' ');
        s = ALL_BRACKETS.matcher(s).replaceAll(" ");
        s = FEAT_PATTERN.matcher(s).replaceAll(" ");
        s = s.replaceAll("(?i)\\s*[-–—]\\s*topic$", "");
        s = MULTI_SPACE.matcher(s).replaceAll(" ").trim();
        return s;
    }

    public static String normalizeKeyPart(String s) {
        if (s == null) return "";
        String cleaned = cleanTitle(s).toLowerCase(Locale.ROOT);
        cleaned = PUNCTUATION.matcher(cleaned).replaceAll(" ");
        return MULTI_SPACE.matcher(cleaned).replaceAll(" ").trim();
    }

    public static String[] resolveEffectiveArtistAndTitle(String rawArtist, String rawTitle) {
        String cTitle = cleanTitle(rawTitle);
        Matcher dash = DASH_SPLIT.matcher(cTitle);
        if (dash.find()) {
            String left = cleanArtist(cTitle.substring(0, dash.start()));
            String right = cleanTitle(cTitle.substring(dash.end()));
            if (!left.isEmpty() && !right.isEmpty()) {
                return new String[]{left, right, "1"};
            }
        }
        return new String[]{cleanArtist(rawArtist), cTitle, "0"};
    }

    public static String buildCacheKey(String artist, String title) {
        String[] resolved = resolveEffectiveArtistAndTitle(artist, title);
        String a = normalizeKeyPart(resolved[0]);
        String t = normalizeKeyPart(resolved[1]);
        return a + "::" + t;
    }

    public static String buildEditableSearchQuery(String artist, String title) {
        String[] resolved = resolveEffectiveArtistAndTitle(artist, title);
        if (resolved[0].isEmpty()) return resolved[1];
        if (resolved[1].isEmpty()) return resolved[0];
        return resolved[0] + " - " + resolved[1];
    }

    public static List<SearchCandidate> buildSearchCandidates(String rawArtist, String rawTitle) {
        LinkedHashSet<SearchCandidate> out = new LinkedHashSet<>();
        String[] resolved = resolveEffectiveArtistAndTitle(rawArtist, rawTitle);
        String effArtist = resolved[0];
        String effTitle = resolved[1];

        if (!effTitle.isEmpty()) {
            out.add(new SearchCandidate(effArtist, effTitle));
        }
        if (effArtist.contains(",") || effArtist.contains("&") || effArtist.toLowerCase(Locale.ROOT).contains(" x ")) {
            String primary = effArtist.split("[,&]|\\s+[xX]\\s+")[0].trim();
            if (!primary.isEmpty() && !effTitle.isEmpty()) {
                out.add(new SearchCandidate(primary, effTitle));
            }
        }
        if (!effTitle.isEmpty()) {
            out.add(new SearchCandidate("", effTitle));
        }
        return new ArrayList<>(out);
    }

    public static boolean isRelevantMatch(
            String reqArtist,
            String reqTitle,
            long reqDurationMs,
            String candArtist,
            String candTitle,
            double candDurationSec,
            boolean allowSpeedMismatch) {
        String nReqTitle = normalizeKeyPart(reqTitle);
        String nCandTitle = normalizeKeyPart(candTitle);
        if (nReqTitle.isEmpty() || nCandTitle.isEmpty()) return false;

        boolean titleClose = nCandTitle.equals(nReqTitle)
                || nCandTitle.contains(nReqTitle)
                || nReqTitle.contains(nCandTitle)
                || tokenOverlap(nReqTitle, nCandTitle) >= 0.7f;
        if (!titleClose) return false;

        String nReqArtist = normalizeKeyPart(cleanArtist(reqArtist));
        String nCandArtist = normalizeKeyPart(cleanArtist(candArtist));
        boolean artistOk = !nReqArtist.isEmpty() && !nCandArtist.isEmpty()
                && (nCandArtist.equals(nReqArtist)
                || nCandArtist.contains(nReqArtist)
                || nReqArtist.contains(nCandArtist)
                || tokenOverlap(nReqArtist, nCandArtist) >= 0.6f);

        if (!artistOk) {
            if (!nReqArtist.isEmpty()) return false;
            if (reqDurationMs <= 0 || candDurationSec <= 0) return false;
            long candMs = Math.round(candDurationSec * 1000.0);
            if (allowSpeedMismatch) {
                double ratio = (double) reqDurationMs / (double) candMs;
                return ratio >= 0.45 && ratio <= 2.20;
            }
            long diffMs = Math.abs(reqDurationMs - candMs);
            return diffMs <= 10000L;
        }
        return true;
    }

    private static float tokenOverlap(String a, String b) {
        String[] ta = a.split(" ");
        String[] tb = b.split(" ");
        if (ta.length == 0 || tb.length == 0) return 0f;
        int hits = 0;
        for (String wa : ta) {
            if (wa.isEmpty()) continue;
            for (String wb : tb) {
                if (wa.equals(wb)) {
                    hits++;
                    break;
                }
            }
        }
        return (float) hits / Math.max(ta.length, tb.length);
    }

    private LyricsNormalizer() {}
}
