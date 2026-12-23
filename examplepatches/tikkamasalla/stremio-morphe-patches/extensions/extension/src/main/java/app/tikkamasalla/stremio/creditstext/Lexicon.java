package app.tikkamasalla.stremio.creditstext;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * L7 lexicon ported verbatim from text-credits-bench9/lexicon9.py
 * (bench7 L7 + bench9 A1 thanks lists). Pure text functions.
 */
public final class Lexicon {
    private Lexicon() {
    }

    public static final String[] PHRASES = {
        "executive producer", "produced by", "producer", "co-producer",
        "directed by", "director", "written by", "teleplay by", "story by",
        "created by", "developed by", "guest starring", "starring",
        "co-starring", "special guest", "casting", "music by", "composer",
        "edited by", "editor", "director of photography", "production designer",
        "costume designer", "associate producer", "supervising producer",
        "consulting producer", "unit production manager",
        "first assistant director", "story editor", "staff writer", "based on",
        "copyright", "all rights reserved",
    };

    public static final String[] KOREAN = { "연출", "극본", "기획", "제작", "출연",
        "촬영", "음악", "프로듀서", "감독", "조명", "편집", "미술",
        "책임프로듀서", "제작진", "스태프", "특별출연", "조연출", "작가",
        "원작", "제공", "협찬", "제작지원" };

    public static final String[] THANKS_KO = { "특별출연", "우정출연", "감사드립니다",
        "제작지원", "협찬", "제공" };
    public static final String[] THANKS_EN = { "special thanks", "thanks to" };

    /**
     * CR-15 provisional kanji-only credit tokens: the stand-in-verified subset
     * of PreviewCard.JA_ROLES (the single home for staff words; every char
     * present in the same-family float recognizer's embedded 6623-char list;
     * see tools/cr15/cjk_check.py + cjk_check_output.txt). Excluded until the
     * TV round re-verifies the pinned ch_dict.txt: 監督 (監), 編集 (編),
     * 録音 (録), 協賛 (賛) — char missing from the stand-in dict — covered
     * meanwhile by the kanji-density fallback, never by exact-token match.
     * 主題歌/放送/配給 are dict-verified but NOT wired: 放送 lines are recorded
     * preview cards (PreviewCardSelfTest replay-found-14), so extending the
     * shared staff list would regress the preview path; they stay density-only
     * until the TV round. Kana is NOT a signal (hiragana 1/46, katakana 4/46
     * survive on the stand-in; both decode to junk/empty).
     * Anchoring use is gated in CreditsRule (exact token + cy &lt; 0.75 +
     * &gt;=2 frames in run); density below is lay-grade only, never an anchor.
     */
    public static final String[] CJK_CREDIT_TOKENS = {
        "制作", "協力", "协力", "担当", "演出", "脚本", "音楽", "音乐",
        "撮影", "摄影", "美術", "美术", "原作", "企画", "企划", "製作",
        "出演", "主演", "監督", "监督", "編集", "编辑", "録音", "录音",
        "音響", "音响", "原画", "作画", "動画", "动画", "色彩", "背景",
        "仕上", "作曲", "編曲", "编曲", "作詞", "作词", "导演", "编剧",
        "监制", "制片", "配音", "出品", "剪辑",
    };
    // Note: 提供 stays in PreviewCard.JA_ROLES (staff-line rejection) but is
    // NOT a CJK_CREDIT_TOKENS entry: thanksHit excludes it, so a sponsor card
    // can never anchor (story-cut safety); the density fallback ignores it too.

    static final Pattern ROMAN_RE =
            Pattern.compile("\\bMCM[XVICDL]+\\b|\\bMM[XVICDL]+\\b", Pattern.CASE_INSENSITIVE);
    static final Pattern COPYRIGHT_RE = Pattern.compile("\u00a9");
    static final Pattern TOKENS_RE = Pattern.compile("[a-z]+");
    static final Pattern DIGIT_OR_PUNCT = Pattern.compile("[0-9?!\"'\u201c\u201d\u2018\u2019]");
    static final Pattern SENT_PUNCT = Pattern.compile("[.,;:()\\[\\]]");
    static final Pattern NON_LETTER = Pattern.compile("[^A-Za-z\u00c0-\u024f\uac00-\ud7a3]");

    public static boolean editLe1(String a, String b) {
        if (a.equals(b)) {
            return true;
        }
        int la = a.length(), lb = b.length();
        if (Math.abs(la - lb) > 1) {
            return false;
        }
        if (la == lb) {
            int diff = 0;
            for (int i = 0; i < la; i++) {
                if (a.charAt(i) != b.charAt(i)) {
                    if (++diff > 1) {
                        return false;
                    }
                }
            }
            return diff <= 1;
        }
        if (la > lb) {
            String t = a;
            a = b;
            b = t;
            int ti = la;
            la = lb;
            lb = ti;
        }
        int i = 0, j = 0, diff = 0;
        while (i < la && j < lb) {
            if (a.charAt(i) == b.charAt(j)) {
                i++;
                j++;
            } else {
                if (++diff > 1) {
                    return false;
                }
                j++;
            }
        }
        return true;
    }

    static List<String> tokensAlpha(String lower) {
        List<String> out = new ArrayList<>();
        Matcher m = TOKENS_RE.matcher(lower);
        while (m.find()) {
            out.add(m.group());
        }
        return out;
    }

    public static final class Hit {
        public final boolean hit;
        public final String matched;

        Hit(boolean hit, String matched) {
            this.hit = hit;
            this.matched = matched;
        }
    }

    public static Hit lexiconHit(String text) {
        if (text == null || text.isEmpty()) {
            return new Hit(false, "");
        }
        String low = text.toLowerCase();
        if (COPYRIGHT_RE.matcher(text).find()) {
            return new Hit(true, "copyright-sign");
        }
        if (ROMAN_RE.matcher(text).find()) {
            return new Hit(true, "roman-year");
        }
        for (String kw : KOREAN) {
            if (text.contains(kw)) {
                return new Hit(true, kw);
            }
        }
        for (String ph : PHRASES) {
            if (low.contains(ph)) {
                return new Hit(true, ph);
            }
        }
        List<String> toks = tokensAlpha(low);
        if (toks.isEmpty()) {
            return new Hit(false, "");
        }
        for (String ph : PHRASES) {
            for (String w : ph.split(" ")) {
                if (w.length() < 5) {
                    continue;
                }
                for (String t : toks) {
                    if (editLe1(w, t)) {
                        return new Hit(true, ph + "~");
                    }
                }
            }
        }
        return new Hit(false, "");
    }

    public static boolean thanksHit(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        for (String k : THANKS_KO) {
            if (text.contains(k)) {
                return true;
            }
        }
        String low = text.toLowerCase();
        for (String e : THANKS_EN) {
            if (low.contains(e)) {
                return true;
            }
        }
        return false;
    }

    public static Hit genuineHit(String text) {
        Hit h = lexiconHit(text);
        if (!h.hit) {
            return new Hit(false, "");
        }
        if (h.matched.equals("copyright-sign") || h.matched.equals("roman-year")) {
            return new Hit(false, "");
        }
        if (thanksHit(text)) {
            return new Hit(false, "");
        }
        return new Hit(true, h.matched);
    }

    /** True for a CJK unified-ideograph (kanji) char, the only CJK signal. */
    public static boolean isKanji(char c) {
        return (c >= 0x4E00 && c <= 0x9FFF) || (c >= 0x3400 && c <= 0x4DBF);
    }

    /** Number of kanji chars in the text (kana/latin do not count). */
    public static int kanjiCount(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        int n = 0;
        for (int i = 0; i < text.length(); i++) {
            if (isKanji(text.charAt(i))) {
                n++;
            }
        }
        return n;
    }

    /**
     * CR-15 exact role-token hit (never the thanks words: 提供/協賛 sponsor
     * cards and 特別出演-style thanks lines are excluded, mirroring
     * genuineHit). Separate from genuineHit by design: EN/KO anchoring is
     * untouched, and PreviewCard.cardRule keeps rejecting staff lines via
     * JA_ROLES instead of firing on them.
     */
    public static boolean cjkThanksLine(String text) {
        if (text == null) {
            return false;
        }
        return text.contains("提供") || text.contains("協賛") || text.contains("协赞")
                || text.contains("特別出演") || text.contains("特别出演")
                || text.contains("友情出演") || text.contains("特别鸣谢")
                || text.contains("鸣谢");
    }

    public static Hit cjkRoleHit(String text) {
        if (text == null || text.isEmpty()) {
            return new Hit(false, "");
        }
        if (thanksHit(text) || cjkThanksLine(text)) {
            return new Hit(false, "");
        }
        for (String tok : CJK_CREDIT_TOKENS) {
            if (text.contains(tok)) {
                return new Hit(true, tok);
            }
        }
        return new Hit(false, "");
    }

    /** CR-15 density line: >=2 kanji chars and not a thanks line (lay-grade only). */
    public static boolean cjkDensityLine(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        if (thanksHit(text) || cjkThanksLine(text)) {
            return false;
        }
        return kanjiCount(text) >= 2;
    }

    public static boolean negativeMark(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        if (text.contains("?") || text.contains("!")) {
            return true;
        }
        if (text.contains("\"") || text.contains("\u201c") || text.contains("\u201d")) {
            return true;
        }
        if (text.contains("'") || text.contains("\u2018") || text.contains("\u2019")) {
            return true;
        }
        String s = text.stripTrailing();
        if (s.endsWith(".") && s.strip().split("\\s+").length >= 5) {
            return true;
        }
        return false;
    }

    public static boolean namecardHit(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        if (DIGIT_OR_PUNCT.matcher(text).find()) {
            return false;
        }
        if (SENT_PUNCT.matcher(text).find()) {
            return false;
        }
        String[] words = text.strip().split("\\s+");
        if (words.length < 2 || words.length > 4) {
            return false;
        }
        for (String w : words) {
            String wc = w;
            while (wc.startsWith("-") || wc.startsWith(".") || wc.startsWith("&")) {
                wc = wc.substring(1);
            }
            while (wc.endsWith("-") || wc.endsWith(".") || wc.endsWith("&")) {
                wc = wc.substring(0, wc.length() - 1);
            }
            if (wc.isEmpty()) {
                return false;
            }
            String core = NON_LETTER.matcher(wc).replaceAll("");
            if (core.isEmpty()) {
                return false;
            }
            if (wc.matches(".*[0-9].*")) {
                return false;
            }
            char c0 = core.charAt(0);
            if (!Character.isUpperCase(c0)) {
                return false;
            }
        }
        return true;
    }

    /** Levenshtein distance (sanity7/rules9 lev). */
    public static int lev(String a, String b) {
        int la = a.length(), lb = b.length();
        if (la == 0) {
            return lb;
        }
        if (lb == 0) {
            return la;
        }
        int[] prev = new int[lb + 1];
        for (int j = 0; j <= lb; j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= la; i++) {
            int[] cur = new int[lb + 1];
            cur[0] = i;
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= lb; j++) {
                cur[j] = Math.min(prev[j] + 1,
                        Math.min(cur[j - 1] + 1, prev[j - 1] + (ca != b.charAt(j - 1) ? 1 : 0)));
            }
            prev = cur;
        }
        return prev[lb];
    }

    public static double normEd(String a, String b) {
        int m = Math.max(a.length(), b.length());
        return m == 0 ? 0.0 : (double) lev(a, b) / m;
    }
}
