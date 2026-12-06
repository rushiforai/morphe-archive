package app.voidhack.extension.applemusic.replay;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rewrites the Apple Music Replay web application's main JS bundle so that Replay highlight reels
 * can dynamically render in any supported style generation (2025, 2024, 2023, or original 2026)
 * controlled at runtime via {@code window.VoidhackReplay} (or {@code globalThis.__vhStyleYear} in
 * tests) while preserving accurate year branding, localized strings, and image/video share support.
 *
 * <p>All rewrite rules avoid hardcoded minified variable names and rely on structural anchors and
 * stable property/string literals so minor upstream rebuilds remain compatible.
 */
public final class ReplayBundleRewriter {

    public static final int STYLE_ORIGINAL = 0;
    public static final int STYLE_2023 = 2023;
    public static final int STYLE_2024 = 2024;
    public static final int STYLE_2025 = 2025;

    private static final String ID = "[A-Za-z_$][\\w$]*";

    // Official Apple Music Replay '26 digit "6" glyph from ReplayWordmark26, mapped into
    // the 2025 wordmark's 1433.5 x 307.3 viewBox coordinate space (x=[1248.7..1432.1], y=[0.2..252.2]).
    static final String REPLAY_26_SIX_GLYPH_PATH =
            "M 1248.7 129.3 c 0 -81.1 36.2 -129.2 96.4 -129.2 s 76.3 26 83.8 62.8 v 2 h -41.7 "
                    + "l -0.6 -1.7 c -6.1 -16.7 -20.7 -27.7 -42.1 -27.7 -37.8 0 -54 37.4 -55.6 83.8 "
                    + "0 2.7 0 5 0 7.7 h 1 c 9.4 -22.4 33 -39.1 65 -39.1 45.6 0 77.3 33.7 77.3 79.4 "
                    + "c 0 49.4 -37.2 84.8 -88.3 84.8 s -95.4 -37.7 -95.4 -123.2Z "
                    + "M 1343.5 216.8 c 26.5 0 47.2 -21 47.2 -47.4 c 0 -28 -19.7 -47.7 -46.9 -47.7 "
                    + "s -47.6 19.7 -47.6 46.7 c 0 27.4 20.7 48.4 47.2 48.4Z";

    private static final Pattern TARGET_BUNDLE_PATH =
            Pattern.compile("^/assets/index-[A-Za-z0-9_-]+\\.js$");
    private static final Pattern SENSITIVE_QUERY_PARAM =
            Pattern.compile("(?i)(^|[?&])([^=&]*(?:token|auth|sig|key|secret|cookie)[^=&]*)=([^&#]*)");

    // 1. TPe: Lottie template lookup and /api/replay-assets/{year}/{name}.json
    private static final Pattern P_TEMPLATE_MAP = Pattern.compile(
            "(const\\s+(" + ID + ")=(" + ID + ")<=2023\\?2023:\\3;)(" + ID
                    + "\\[2026\\]=\\{minutes:\"IntroSummary\"[^}]*\\};)");

    // 2. DCe: artwork count limit (15 for 2024+, 8 for 2023)
    private static final Pattern P_DCE_ARTWORK_COUNT = Pattern.compile(
            "(const\\s+" + ID + "=)(" + ID + ")>=2024(\\?" + ID + ":" + ID + "," + ID
                    + "=" + ID + "\\?\\.artworkPrefixes\\?\\?\\{\\})");

    // 3a-3h. kO: data processor 2026/2025/2024 branches
    private static final Pattern P_KO_YEAR_MONTHLY = Pattern.compile(
            "((" + ID + ")\\.attributes\\.year)===2026&&");

    private static final Pattern P_KO_SUMMARY_ALT = Pattern.compile(
            "(" + ID + ")===2025&&\\((" + ID + ")\\?\\.length===0\\|\\|(" + ID
                    + ")\\?\\.length===0\\)\\?\\{summary:\"Summary_Alt\"\\}");

    private static final Pattern P_KO_GENRE_SPLIT = Pattern.compile(
            "(" + ID + ")===2026(&&\\(\\[" + ID + "," + ID + "\\]=)");

    private static final Pattern P_KO_COLOR_AND_RTL = Pattern.compile(
            "(const\\s+" + ID + "=" + ID + "\\()(" + ID + ")(\\),(" + ID + ")=)\\2>=2024(&&"
                    + ID + "\\(" + ID + "\\.currentLocale\\)===\"rtl\")");

    private static final Pattern P_KO_PRELOAD_SHARED = Pattern.compile(
            "(" + ID + ")===2026(\\?" + ID + "\\(async\\(\\)=>\\{const\\{preloadSharedAssets:)");

    private static final Pattern P_KO_MILESTONE_ARTWORK = Pattern.compile(
            "if\\((" + ID + ")===2026\\)(\\{const " + ID + "=" + ID + "\\[0\\]\\?\\.subheading)");

    private static final Pattern P_KO_MONTHLY_COLOR_MONTH = Pattern.compile(
            "return (" + ID + ")===2026(\\?" + ID + "\\[0\\]\\?\\.month:)");

    private static final Pattern P_KO_EXTRA_SAMPLING = Pattern.compile(
            "\\.\\.\\.(" + ID + ")===2026(\\?\\[" + ID + "\\(" + ID + "\\[0\\],)");

    // 4. uHe: slide config map (lazy-load 2026 chunk ONLY when resolved style is 2026)
    private static final Pattern P_SLIDE_CONFIG_MAP = Pattern.compile(
            "((" + ID + ")=\\{2023:(" + ID + "),2024:" + ID + ",2025:" + ID
                    + "\\};async function (" + ID + ")\\((" + ID + ")\\)\\{)"
                    + "(\\{const\\{config:" + ID + "\\}=await .{1,240}?import\\(\"\\./config-[^\"]+\\.js\"\\)"
                    + ".{1,160}?;\\2\\[2026\\]=" + ID + "\\})return \\2\\[\\5\\]\\?\\?\\3\\}");

    // 5. Hy.generateHighlightsSlides: conditional CoverSlide2026 / ShareSlide2026
    private static final Pattern P_GENERATE_SLIDES = Pattern.compile(
            "(static async generateHighlightsSlides\\((" + ID + "),(" + ID + "),(" + ID + "),(" + ID
                    + ")\\)\\{)([^{]*?)\\3===2026(&&\\((" + ID + ")=this\\.loadCoverModule2026\\(\\),("
                    + ID + ")=this\\.loadModules2026\\(\\)\\),)");

    // 5b. Optional debug log of generated slides right after tMe(...)
    private static final Pattern P_LOG_GENERATED_SLIDES = Pattern.compile(
            "(,(" + ID + ")=" + ID + "\\(" + ID + "," + ID + "," + ID
                    + "\\);if\\(" + ID + "&&" + ID + "\\)\\{const\\{ShareSlide2026:)");

    // 6. NBe: player selection toggle (classic cTe for <=2025 style, HighlightsPlayer2026 for 2026 style)
    private static final Pattern P_PLAYER_TOGGLE = Pattern.compile(
            "(" + ID + ")\\((\\d+),(" + ID + ")=!\\((" + ID + ")>=2026\\)\\)");

    // 7. cTe: 2023 DOM logo overlay, 2023 metrics branch, video share flag, and wrapper CSS class
    private static final Pattern P_CTE_2023_LOGO = Pattern.compile(
            "(&&" + ID + "\\(\\d+,(" + ID + ")=)(" + ID + ")<2024\\)");

    private static final Pattern P_CTE_2023_METRICS = Pattern.compile(
            "(&&)(" + ID + ")<2024(&&" + ID + "&&\\(" + ID + "\\.setPageData\\(" + ID
                    + "\\.getHighlightsDetailsPage\\()");

    private static final Pattern P_CTE_CAN_SHARE_VIDEO = Pattern.compile(
            "(canShareVideo:)(" + ID + ")>=2024");

    private static final Pattern P_WRAPPER_YEAR_CLASS = Pattern.compile(
            "\"highlights-wrapper year--\"\\+(" + ID + "\\[\\d+\\])\\+\"( svelte-[a-z0-9]+)\"");

    // 8. 2025 & 2024 Summary/Recap year text nodes
    private static final Pattern P_SUMMARY_YEAR_2025 = Pattern.compile(
            "(" + ID + ")=(" + ID + ")\\(\"div\"\\),(" + ID + ")=(" + ID + ")\\(\"2025\"\\)");

    private static final Pattern P_SUMMARY_YEAR_2024 = Pattern.compile(
            "(" + ID + ")=(" + ID + ")\\(\"div\"\\),\\1\\.textContent=\"2024\"");

    // 9. 2025 Intro wordmark SVG (swap '5' -> official '6' glyph when active year is 2026)
    private static final Pattern P_INTRO_WORDMARK = Pattern.compile(
            "\"(M169 124[^\"]+?h128v32z)(m276 4c-17 0[^\"]+?-46 11)\"");

    // 10. Share filename prefixes for 2025, 2024, and 2023
    private static final Pattern P_SHARE_FILENAME_2025 = Pattern.compile(
            "(" + ID + ")=\"Apple Music Replay’25\"");

    private static final Pattern P_SHARE_FILENAME_2024 = Pattern.compile(
            "(" + ID + ")=\"Apple Music Replay’24\"");

    private static final Pattern P_SHARE_FILENAME_2023 = Pattern.compile(
            "(function\\s+" + ID + "\\(\\)\\{return\\s+)(" + ID + "\\(" + ID
                    + "\\))===2022\\?\"Apple Music Replay'22\":\"Apple Music Replay'23\"\\}");

    // 11. i18n O1e.getValue year rewrite for AMWeb.Replay.25.* before @@param@@ interpolation
    private static final Pattern P_I18N_GET_VALUE = Pattern.compile(
            "getValue\\((" + ID + ")\\)\\{return this\\.translationMap\\.get\\(\\1\\)\\|\\|null\\}");

    // 12. Monthly date formatting helper calls in 2025 and 2024 components
    private static final Pattern P_MONTHLY_DATE_2025 = Pattern.compile("new Date\\(2025,");
    private static final Pattern P_MONTHLY_DATE_2024 = Pattern.compile("new Date\\(2024,");

    // 13. Defensive optional chaining on empty listeningStreaks arrays in 2024/2025 aria-label builders
    private static final Pattern P_SAFE_STREAK_LENGTH = Pattern.compile("listeningStreaks\\?\\.\\[0\\]\\.lengthInDays");

    private ReplayBundleRewriter() {
    }

    public static int normalizeStyleYear(int raw) {
        if (raw == STYLE_2023 || raw == STYLE_2024 || raw == STYLE_2025 || raw == STYLE_ORIGINAL) {
            return raw;
        }
        return STYLE_2025;
    }

    public static final class RuleResult {
        public final String name;
        public final boolean required;
        public final int expectedMin;
        public final int matches;

        public RuleResult(String name, boolean required, int expectedMin, int matches) {
            this.name = name;
            this.required = required;
            this.expectedMin = expectedMin;
            this.matches = matches;
        }

        public boolean isOk() {
            return !required || matches >= expectedMin;
        }
    }

    public static final class RewriteResult {
        public final boolean applied;
        public final String output;
        public final List<RuleResult> rules;
        public final int totalEdits;

        public RewriteResult(boolean applied, String output, List<RuleResult> rules, int totalEdits) {
            this.applied = applied;
            this.output = output;
            this.rules = Collections.unmodifiableList(new ArrayList<>(rules));
            this.totalEdits = totalEdits;
        }

        public List<RuleResult> failedRules() {
            List<RuleResult> failed = new ArrayList<>();
            for (RuleResult r : rules) {
                if (!r.isOk()) {
                    failed.add(r);
                }
            }
            return failed;
        }

        public String summary() {
            int requiredCount = 0;
            int requiredOk = 0;
            StringBuilder details = new StringBuilder();
            for (RuleResult r : rules) {
                if (r.required) {
                    requiredCount++;
                    if (r.isOk()) {
                        requiredOk++;
                    }
                }
                if (details.length() > 0) {
                    details.append(", ");
                }
                details.append(r.name).append('=').append(r.matches);
                if (!r.isOk()) {
                    details.append("(FAIL<").append(r.expectedMin).append(')');
                }
            }
            return "applied=" + applied
                    + " required=" + requiredOk + "/" + requiredCount
                    + " edits=" + totalEdits
                    + " [" + details + "]";
        }
    }

    public static boolean isTargetBundleUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) {
            return false;
        }
        try {
            URI uri = URI.create(rawUrl);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            String path = uri.getPath();
            if (scheme == null || host == null || path == null) {
                return false;
            }
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
                return false;
            }
            String lowerHost = host.toLowerCase(Locale.ROOT);
            boolean allowedHost = "replay.music.apple.com".equals(lowerHost)
                    || "beta-replay.music.apple.com".equals(lowerHost)
                    || lowerHost.endsWith(".replay.music.apple.com");
            if (!allowedHost) {
                return false;
            }
            return TARGET_BUNDLE_PATH.matcher(path).matches();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isReplayAssetUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) {
            return false;
        }
        return rawUrl.contains("/api/replay-assets/");
    }

    public static String sanitizeUrlForLog(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) {
            return "<empty>";
        }
        return SENSITIVE_QUERY_PARAM.matcher(rawUrl).replaceAll("$1$2=<redacted>");
    }

    public static RewriteResult rewrite(String source) {
        if (source == null || source.isEmpty()) {
            return new RewriteResult(false, source == null ? "" : source, Collections.emptyList(), 0);
        }

        List<RuleResult> results = new ArrayList<>();
        int[] totalEdits = new int[1];
        String current = source;

        // 1. Route Lottie template loading to resolved style year (2023/2024/2025/2026).
        current = applyAnchoredRule(current, "templateMap", true, 1,
                "minutes:\"IntroSummary\"", 128, 320, P_TEMPLATE_MAP, m -> {
                    String nVar = m.group(2);
                    String tVar = m.group(3);
                    String map2026 = m.group(4);
                    return "const __vhS=__vhResolveStyle(" + tVar + "),"
                            + nVar + "=__vhS<=2023?2023:__vhS;"
                            + map2026
                            + "console.log(\"[VoidhackReplay25] templateMap actual=\"+" + tVar
                            + "+\" style=\"+" + nVar + ");";
                }, results, totalEdits);

        // 2. Use resolved style year for DCe artwork count limit (15 for 2024+, 8 for 2023).
        current = applyAnchoredRule(current, "dCeArtworkCount", true, 1,
                ".artworkPrefixes??{}", 96, 16, P_DCE_ARTWORK_COUNT, m ->
                        m.group(1) + "__vhResolveStyle(" + m.group(2) + ")>=2024" + m.group(3),
                results, totalEdits);

        // 3a-3h. Route kO year checks through __vhResolveStyle so all 4 styles execute cleanly.
        current = applyAnchoredRule(current, "kO_yearMonthly", true, 1,
                ".attributes.year===2026&&", 32, 16, P_KO_YEAR_MONTHLY, m ->
                        "(globalThis.__vhReplayYear=" + m.group(1)
                                + ",console.log(\"[VoidhackReplay25] processData actual=\"+" + m.group(1)
                                + "+\" style=\"+__vhResolveStyle(" + m.group(1) + ")),"
                                + "__vhResolveStyle(" + m.group(1) + ")===2026)&&",
                results, totalEdits);

        current = applyAnchoredRule(current, "kO_summaryAlt", true, 1,
                "\"Summary_Alt\"", 96, 32, P_KO_SUMMARY_ALT, m ->
                        "__vhResolveStyle(" + m.group(1) + ")===2025&&(" + m.group(2)
                                + "?.length===0||" + m.group(3) + "?.length===0)?{summary:\"Summary_Alt\"}",
                results, totalEdits);

        current = applyAnchoredRule(current, "kO_genreSplit", true, 1,
                "===2026&&([", 32, 64, P_KO_GENRE_SPLIT, m ->
                        "__vhResolveStyle(" + m.group(1) + ")===2026" + m.group(2),
                results, totalEdits);

        current = applyAnchoredRule(current, "kO_colorAndRtl", true, 1,
                ".currentLocale)===\"rtl\"", 96, 16, P_KO_COLOR_AND_RTL, m ->
                        m.group(1) + "__vhResolveStyle(" + m.group(2) + ")" + m.group(3)
                                + "__vhResolveStyle(" + m.group(2) + ")>=2024" + m.group(5),
                results, totalEdits);

        current = applyAnchoredRule(current, "kO_preloadShared", true, 1,
                "preloadSharedAssets:", 96, 32, P_KO_PRELOAD_SHARED, m ->
                        "__vhResolveStyle(" + m.group(1) + ")===2026" + m.group(2),
                results, totalEdits);

        current = applyAnchoredRule(current, "kO_milestoneArtwork", true, 1,
                "===2026){const ", 32, 96, P_KO_MILESTONE_ARTWORK, m ->
                        "if(__vhResolveStyle(" + m.group(1) + ")===2026)" + m.group(2),
                results, totalEdits);

        current = applyAnchoredRule(current, "kO_monthlyColorMonth", true, 1,
                "?.month:", 64, 16, P_KO_MONTHLY_COLOR_MONTH, m ->
                        "return __vhResolveStyle(" + m.group(1) + ")===2026" + m.group(2),
                results, totalEdits);

        current = applyAnchoredRule(current, "kO_extraSampling", true, 1,
                "===2026?[", 32, 64, P_KO_EXTRA_SAMPLING, m ->
                        "...__vhResolveStyle(" + m.group(1) + ")===2026" + m.group(2),
                results, totalEdits);

        // 4. Lazy-load 2026 slide config ONLY when resolved style is 2026; otherwise return zI[style].
        current = applyAnchoredRule(current, "slideConfigMap", true, 1,
                "import(\"./config-", 256, 256, P_SLIDE_CONFIG_MAP, m -> {
                    String prefix = m.group(1);
                    String mapVar = m.group(2);
                    String fallbackVar = m.group(3);
                    String yearArg = m.group(5);
                    String load2026Block = m.group(6);
                    return prefix
                            + "const __vhS=__vhResolveStyle(" + yearArg + ");"
                            + "console.log(\"[VoidhackReplay25] slideConfig actual=\"+" + yearArg + "+\" style=\"+__vhS);"
                            + "if(__vhS===2026)" + load2026Block
                            + "return " + mapVar + "[__vhS]??" + fallbackVar + "}";
                }, results, totalEdits);

        // 5. Conditionally load CoverSlide2026 & ShareSlide2026 only when resolved style is 2026.
        current = applyAnchoredRule(current, "generateSlides", true, 1,
                "loadCoverModule2026()", 192, 96, P_GENERATE_SLIDES, m -> {
                    String sig = m.group(1);
                    String yearArg = m.group(3);
                    String pre = m.group(6);
                    String load2026 = m.group(7);
                    return sig
                            + "globalThis.__vhReplayYear=" + yearArg + ";"
                            + "const __vhS=__vhResolveStyle(" + yearArg + ");"
                            + "console.log(\"[VoidhackReplay25] generateHighlightsSlides actual=\"+" + yearArg
                            + "+\" style=\"+__vhS);"
                            + pre + "__vhS===2026" + load2026;
                }, results, totalEdits);

        // 5b. Optional debug log of generated slides right after tMe(...) builds them.
        current = applyAnchoredRule(current, "logGeneratedSlides", false, 1,
                "ShareSlide2026:", 128, 32, P_LOG_GENERATED_SLIDES, m -> {
                    String slidesVar = m.group(2);
                    String full = m.group(1);
                    int semi = full.indexOf(';');
                    return full.substring(0, semi)
                            + ";console.log(\"[VoidhackReplay25] slides count=\"+" + slidesVar
                            + ".length+\" keys=\"+" + slidesVar
                            + ".map(__s=>__s?.jsonKey||__s?.id||\"?\").join(\",\"))"
                            + full.substring(semi);
                }, results, totalEdits);

        // 6. Select classic cTe player + audio preloader for 2023/2024/2025 style, HighlightsPlayer2026 for 2026.
        current = applyAnchoredRule(current, "playerToggle", true, 1,
                ">=2026))", 64, 16, P_PLAYER_TOGGLE, m ->
                        m.group(1) + "(" + m.group(2) + "," + m.group(3)
                                + "=(globalThis.__vhReplayYear=" + m.group(4)
                                + ",!(__vhResolveStyle(" + m.group(4) + ")>=2026)))",
                results, totalEdits);

        // 7a-7d. Classic player cTe flags for 2023 vs 2024/2025 (DOM header logo, video share, CSS class).
        current = applyAnchoredRule(current, "cTe_2023Logo", true, 1,
                "<2024)", 32, 8, P_CTE_2023_LOGO, m ->
                        m.group(1) + "__vhResolveStyle(" + m.group(3) + ")<2024)",
                results, totalEdits);

        current = applyAnchoredRule(current, "cTe_2023Metrics", false, 1,
                "getHighlightsDetailsPage(", 96, 16, P_CTE_2023_METRICS, m ->
                        m.group(1) + "__vhResolveStyle(" + m.group(2) + ")<2024" + m.group(3),
                results, totalEdits);

        current = applyAnchoredRule(current, "cTe_videoShare", true, 1,
                "canShareVideo:", 8, 32, P_CTE_CAN_SHARE_VIDEO, m ->
                        m.group(1) + "__vhResolveStyle(" + m.group(2) + ")>=2024",
                results, totalEdits);

        current = applyAnchoredRule(current, "wrapperYearClass", true, 2,
                "\"highlights-wrapper year--\"", 8, 96, P_WRAPPER_YEAR_CLASS, m -> {
                    String yrExpr = m.group(1);
                    String svelteCls = m.group(2);
                    return "\"highlights-wrapper year--\"+((__s=>__s!==" + yrExpr
                            + "?__s+\" year--\"+" + yrExpr + ":" + yrExpr
                            + ")(__vhResolveStyle(" + yrExpr + ")))+\"" + svelteCls + "\"";
                }, results, totalEdits);

        // 8a-8b. Dynamically render actual year on 2025 Summary & 2024 Recap slides.
        current = applyAnchoredRule(current, "summaryYear2025", true, 3,
                "(\"2025\")", 64, 16, P_SUMMARY_YEAR_2025, m ->
                        m.group(1) + "=" + m.group(2) + "(\"div\")," + m.group(3) + "=" + m.group(4)
                                + "(String(globalThis.__vhReplayYear||2025))",
                results, totalEdits);

        current = applyAnchoredRule(current, "summaryYear2024", true, 1,
                ".textContent=\"2024\"", 48, 8, P_SUMMARY_YEAR_2024, m ->
                        m.group(1) + "=" + m.group(2) + "(\"div\")," + m.group(1)
                                + ".textContent=String(globalThis.__vhReplayYear||2024)",
                results, totalEdits);

        // 9. Render official "Replay'26" wordmark SVG on 2025 intro slide when viewing 2026.
        current = applyAnchoredRule(current, "introWordmark2026", true, 1,
                "\"M169 124", 8, 4096, P_INTRO_WORDMARK, m -> {
                    String prefixTo2 = m.group(1);
                    String glyph5 = m.group(2);
                    return "(globalThis.__vhReplayYear===2026?\"" + prefixTo2 + REPLAY_26_SIX_GLYPH_PATH
                            + "\":\"" + prefixTo2 + glyph5 + "\")";
                }, results, totalEdits);

        // 10a-10c. Dynamically format share image/video filename prefixes for 2025, 2024, and 2023.
        current = applyAnchoredRule(current, "shareFileName2025", true, 1,
                "=\"Apple Music Replay’25\"", 32, 8, P_SHARE_FILENAME_2025, m ->
                        m.group(1) + "={toString(){const __y=globalThis.__vhReplayYear||2025;"
                                + "return\"Apple Music Replay’\"+String(__y).slice(-2)}}",
                results, totalEdits);

        current = applyAnchoredRule(current, "shareFileName2024", true, 1,
                "=\"Apple Music Replay’24\"", 32, 8, P_SHARE_FILENAME_2024, m ->
                        m.group(1) + "={toString(){const __y=globalThis.__vhReplayYear||2024;"
                                + "return\"Apple Music Replay’\"+String(__y).slice(-2)}}",
                results, totalEdits);

        current = applyAnchoredRule(current, "shareFileName2023", true, 1,
                "\"Apple Music Replay'22\"", 64, 64, P_SHARE_FILENAME_2023, m ->
                        m.group(1) + "\"Apple Music Replay'\"+String(" + m.group(2)
                                + "||globalThis.__vhReplayYear||2023).slice(-2)}",
                results, totalEdits);

        // 11. Rewrite hardcoded "2025"->y and "2024"->(y-1) in AMWeb.Replay.25.* templates
        //     BEFORE @@param@@ token interpolation so user listening stats are never altered.
        current = applyAnchoredRule(current, "i18nYearRewrite", true, 1,
                "this.translationMap.get(", 48, 48, P_I18N_GET_VALUE, m -> {
                    String keyVar = m.group(1);
                    return "getValue(" + keyVar + "){let __vhV=this.translationMap.get(" + keyVar + ")||null;"
                            + "const __vhY=globalThis.__vhReplayYear;"
                            + "if(__vhV&&__vhY&&__vhY!==2025&&typeof " + keyVar + "===\"string\"&&" + keyVar
                            + ".startsWith(\"AMWeb.Replay.25.\")){"
                            + "const __vhN=__vhV.replace(/2025|2024/g,__m=>__m===\"2025\"?String(__vhY):String(__vhY-1));"
                            + "if(__vhN!==__vhV){"
                            + "const __vhK=__vhY+\":\"+" + keyVar + ";"
                            + "(globalThis.__vhI18nLogged||(globalThis.__vhI18nLogged=new Set())).has(__vhK)"
                            + "||(globalThis.__vhI18nLogged.add(__vhK),"
                            + "console.log(\"[VoidhackReplay25] i18n \"+" + keyVar + "+\" -> \"+__vhN));"
                            + "__vhV=__vhN;}}return __vhV}";
                }, results, totalEdits);

        // 12a-12b. Use active year in monthly date formatting helper calls (2025 and 2024).
        current = applyAnchoredRule(current, "monthlyDate2025", false, 4,
                "new Date(2025,", 8, 16, P_MONTHLY_DATE_2025, m ->
                        "new Date(globalThis.__vhReplayYear||2025,",
                results, totalEdits);

        current = applyAnchoredRule(current, "monthlyDate2024", false, 4,
                "new Date(2024,", 8, 16, P_MONTHLY_DATE_2024, m ->
                        "new Date(globalThis.__vhReplayYear||2024,",
                results, totalEdits);

        // 13. Guard listeningStreaks?.[0]?.lengthInDays in 2024/2025 getAriaLabels against empty arrays.
        current = applyAnchoredRule(current, "safeStreakLength", false, 2,
                "listeningStreaks?.[0].lengthInDays", 4, 4, P_SAFE_STREAK_LENGTH, m ->
                        "listeningStreaks?.[0]?.lengthInDays",
                results, totalEdits);

        boolean allRequiredOk = true;
        for (RuleResult r : results) {
            if (!r.isOk()) {
                allRequiredOk = false;
                break;
            }
        }

        if (!allRequiredOk) {
            return new RewriteResult(false, source, results, totalEdits[0]);
        }

        RewriteResult prelim = new RewriteResult(true, "", results, totalEdits[0]);
        String escapedSummary = prelim.summary().replace("\\", "\\\\").replace("\"", "\\\"");
        String runtimeHelper =
                "const __vhResolveStyle=(__rawY)=>{"
                        + "const __y=Number(__rawY)||0;"
                        + "let __cfg=2025,__past=!1;"
                        + "try{"
                        + "if(typeof window!==\"undefined\"&&window.VoidhackReplay){"
                        + "__cfg=Number(window.VoidhackReplay.getStyleYear())||0;"
                        + "__past=!!window.VoidhackReplay.isApplyToPastYears();"
                        + "}else if(typeof globalThis.__vhStyleYear===\"number\"){"
                        + "__cfg=globalThis.__vhStyleYear;"
                        + "__past=!!globalThis.__vhApplyPast;"
                        + "}"
                        + "}catch(__e){}"
                        + "if(!__cfg)return __y;"
                        + "if(__y>=2026||(__past&&__y>=2022&&__cfg<=2025))return __cfg;"
                        + "return __y;"
                        + "};"
                        + "console.log(\"[VoidhackReplay25] Patched Replay bundle active: "
                        + escapedSummary
                        + " | style=\"+(typeof window!==\"undefined\"&&window.VoidhackReplay?window.VoidhackReplay.getStyleYear():globalThis.__vhStyleYear??2025)"
                        + "+\" past=\"+(typeof window!==\"undefined\"&&window.VoidhackReplay?window.VoidhackReplay.isApplyToPastYears():!!globalThis.__vhApplyPast));"
                        + "if(typeof window!==\"undefined\"&&!window.__vhReplayErrHooked){"
                        + "window.__vhReplayErrHooked=!0;"
                        + "window.addEventListener(\"error\",__e=>console.error(\"[VoidhackReplay25] window.error:\",__e?.message||__e));"
                        + "window.addEventListener(\"unhandledrejection\",__e=>console.error(\"[VoidhackReplay25] unhandledrejection:\",__e?.reason?.message||__e?.reason||__e));"
                        + "}\n";

        return new RewriteResult(true, runtimeHelper + current, results, totalEdits[0]);
    }

    /**
     * Scans {@code input} using a literal {@code anchor} to construct merged search windows,
     * then applies {@code pattern} only inside those windows. This avoids multi-second full-file
     * regex backtracking on multi-megabyte minified bundles while producing identical matches.
     */
    private static String applyAnchoredRule(
            String input,
            String name,
            boolean required,
            int expectedMin,
            String anchor,
            int preWindow,
            int postWindow,
            Pattern pattern,
            Function<Matcher, String> replacer,
            List<RuleResult> results,
            int[] totalEdits
    ) {
        int len = input.length();
        List<int[]> windows = new ArrayList<>();
        int pos = input.indexOf(anchor);
        while (pos >= 0) {
            int start = Math.max(0, pos - preWindow);
            int end = Math.min(len, pos + anchor.length() + postWindow);
            if (!windows.isEmpty() && start <= windows.get(windows.size() - 1)[1]) {
                int[] last = windows.get(windows.size() - 1);
                last[1] = Math.max(last[1], end);
            } else {
                windows.add(new int[]{start, end});
            }
            pos = input.indexOf(anchor, pos + anchor.length());
        }

        if (windows.isEmpty()) {
            results.add(new RuleResult(name, required, expectedMin, 0));
            return input;
        }

        StringBuilder out = null;
        int copiedUpTo = 0;
        int count = 0;
        for (int[] w : windows) {
            String slice = input.substring(w[0], w[1]);
            Matcher matcher = pattern.matcher(slice);
            StringBuffer sb = null;
            while (matcher.find()) {
                if (sb == null) {
                    sb = new StringBuffer(slice.length() + 64);
                }
                count++;
                String replacement = replacer.apply(matcher);
                matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
            }
            if (sb != null) {
                matcher.appendTail(sb);
                if (out == null) {
                    out = new StringBuilder(len + 512);
                }
                out.append(input, copiedUpTo, w[0]);
                out.append(sb);
                copiedUpTo = w[1];
            }
        }

        results.add(new RuleResult(name, required, expectedMin, count));
        totalEdits[0] += count;
        if (out == null) {
            return input;
        }
        out.append(input, copiedUpTo, len);
        return out.toString();
    }
}
