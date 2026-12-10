/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Instant 100% offline multilingual search engine for the Aurora X0R Language Center (§15.6).
 *
 * <p>Indexes every verified offline-bundled locale (200+ distinct living languages + regional/script
 * variants) across:
 * <ul>
 *   <li>Native language names (e.g. {@code Tiếng Việt}, {@code 日本語}, {@code العربية}, {@code 简体中文})</li>
 *   <li>English language names and Vietnamese language names ({@code Tiếng Anh}, {@code Tiếng Trung})</li>
 *   <li>Country &amp; territory names (returning ALL supported languages for multi-language countries)</li>
 *   <li>BCP-47 tags, ISO 639-1/3 codes, ISO 15924 script codes, common aliases &amp; transliterations</li>
 *   <li>Unicode NFD + Vietnamese {@code đ/Đ} + Arabic/Turkish/Nordic diacritic folding</li>
 *   <li>5-tier relevance ranking: exact &rarr; prefix &rarr; alias/country &rarr; substring &rarr; conservative fuzzy</li>
 * </ul>
 */
public final class AuroraLocaleSearchEngine {
    private AuroraLocaleSearchEngine() { }

    public static final class SearchHit {
        public final AuroraGlobalStrings.LocaleInfo locale;
        public final int score;

        SearchHit(AuroraGlobalStrings.LocaleInfo locale, int score) {
            this.locale = locale;
            this.score = score;
        }
    }

    private static final class IndexedLocale {
        final AuroraGlobalStrings.LocaleInfo info;
        final int order;
        final String codeFold;
        final String distinctFold;
        final String nativeFold;
        final String englishFold;
        final String vietnameseFold;
        final String scriptFold;
        final String regionFold;
        final String countriesFold;
        final String[] aliasFolds;
        final String[] countryFolds;
        final String[] wordTokens;
        final String fullHaystack;

        IndexedLocale(AuroraGlobalStrings.LocaleInfo info, int order) {
            this.info = info;
            this.order = order;
            this.codeFold = AuroraI18n.foldForSearch(info.code);
            this.distinctFold = AuroraI18n.foldForSearch(info.distinctLanguage);
            this.nativeFold = AuroraI18n.foldForSearch(info.nativeName);
            this.englishFold = AuroraI18n.foldForSearch(info.englishName);
            this.vietnameseFold = AuroraI18n.foldForSearch(info.vietnameseName);
            this.scriptFold = AuroraI18n.foldForSearch(info.script);
            this.regionFold = AuroraI18n.foldForSearch(info.region);
            this.countriesFold = AuroraI18n.foldForSearch(info.countries);
            this.aliasFolds = splitFolded(info.aliasesCsv, ",");
            this.countryFolds = splitFolded(info.countries, ",");

            StringBuilder hay = new StringBuilder(160);
            appendSpaced(hay, codeFold);
            appendSpaced(hay, distinctFold);
            appendSpaced(hay, nativeFold);
            appendSpaced(hay, englishFold);
            appendSpaced(hay, vietnameseFold);
            appendSpaced(hay, scriptFold);
            appendSpaced(hay, regionFold);
            appendSpaced(hay, countriesFold);
            for (String a : aliasFolds) appendSpaced(hay, a);
            this.fullHaystack = hay.toString();

            ArrayList<String> toks = new ArrayList<>();
            addWordTokens(toks, nativeFold);
            addWordTokens(toks, englishFold);
            addWordTokens(toks, vietnameseFold);
            for (String c : countryFolds) addWordTokens(toks, c);
            this.wordTokens = toks.toArray(new String[0]);
        }
    }

    private static volatile List<IndexedLocale> cachedIndex;

    private static List<IndexedLocale> index() {
        List<IndexedLocale> cur = cachedIndex;
        if (cur != null) return cur;
        synchronized (AuroraLocaleSearchEngine.class) {
            if (cachedIndex != null) return cachedIndex;
            AuroraGlobalStrings.LocaleInfo[] all = AuroraGlobalStrings.supportedLocales();
            ArrayList<IndexedLocale> list = new ArrayList<>(all.length);
            for (int i = 0; i < all.length; i++) {
                if (all[i] != null) list.add(new IndexedLocale(all[i], i));
            }
            cachedIndex = Collections.unmodifiableList(list);
            return cachedIndex;
        }
    }

    /**
     * Searches all verified offline-bundled locales synchronously with zero network access.
     * Blank queries return all bundled locales in canonical registry order.
     */
    public static List<AuroraGlobalStrings.LocaleInfo> search(String rawQuery) {
        List<IndexedLocale> idx = index();
        String q = AuroraI18n.foldForSearch(rawQuery);
        if (q.isEmpty()) {
            ArrayList<AuroraGlobalStrings.LocaleInfo> all = new ArrayList<>(idx.size());
            for (IndexedLocale item : idx) all.add(item.info);
            return all;
        }
        String qHyphen = q.replace('_', '-');
        ArrayList<SearchHit> hits = new ArrayList<>();
        for (IndexedLocale item : idx) {
            int score = scoreLocale(item, q, qHyphen);
            if (score > 0) {
                hits.add(new SearchHit(item.info, score));
            }
        }
        Collections.sort(hits, new Comparator<SearchHit>() {
            @Override
            public int compare(SearchHit a, SearchHit b) {
                int cmp = Integer.compare(b.score, a.score);
                if (cmp != 0) return cmp;
                if (a.locale.regionalVariant != b.locale.regionalVariant) {
                    return a.locale.regionalVariant ? 1 : -1;
                }
                return a.locale.englishName.compareToIgnoreCase(b.locale.englishName);
            }
        });
        ArrayList<AuroraGlobalStrings.LocaleInfo> out = new ArrayList<>(hits.size());
        for (SearchHit h : hits) out.add(h.locale);
        return out;
    }

    private static int scoreLocale(IndexedLocale item, String q, String qHyphen) {
        // Tier 1: Exact match on code, native name, English name, Vietnamese name, or distinct language ID.
        if (item.codeFold.equals(qHyphen) || item.nativeFold.equals(q)
                || item.englishFold.equals(q) || item.vietnameseFold.equals(q)) {
            return item.info.regionalVariant ? 980 : 1000;
        }
        if (item.distinctFold.equals(qHyphen)) {
            return item.info.regionalVariant ? 920 : 960;
        }
        for (String al : item.aliasFolds) {
            if (al.equals(qHyphen) || al.equals(q)) {
                return item.info.regionalVariant ? 900 : 940;
            }
        }

        // Tier 2: Prefix match on code, native, English, or Vietnamese name.
        if (item.codeFold.startsWith(qHyphen) || item.nativeFold.startsWith(q)
                || item.englishFold.startsWith(q) || item.vietnameseFold.startsWith(q)) {
            return item.info.regionalVariant ? 780 : 820;
        }

        // Tier 3: Country, script, or alias prefix/exact match (supports multi-language country queries).
        for (String c : item.countryFolds) {
            if (c.equals(q)) return item.info.regionalVariant ? 660 : 700;
            if (c.startsWith(q) && q.length() >= 2) return item.info.regionalVariant ? 610 : 650;
        }
        if (item.scriptFold.equals(q) || (q.length() >= 3 && item.scriptFold.startsWith(q))) {
            return 620;
        }
        for (String al : item.aliasFolds) {
            if (al.startsWith(qHyphen) || al.startsWith(q)) return 600;
        }
        // Multi-word query (e.g. "tieng trung", "viet nam", "portuguese brazil")
        if (q.indexOf(' ') > 0) {
            String[] terms = q.split("\\s+");
            boolean allFound = true;
            for (String t : terms) {
                if (!t.isEmpty() && !item.fullHaystack.contains(t)) {
                    allFound = false;
                    break;
                }
            }
            if (allFound) return item.info.regionalVariant ? 520 : 560;
        }

        // Tier 4: Substring match across indexed names, countries, region, or aliases.
        if (item.nativeFold.contains(q) || item.englishFold.contains(q) || item.vietnameseFold.contains(q)) {
            return item.info.regionalVariant ? 420 : 460;
        }
        if (q.length() >= 2 && (item.countriesFold.contains(q) || item.regionFold.contains(q))) {
            return 380;
        }
        if (q.length() >= 3 && item.fullHaystack.contains(q)) {
            return 340;
        }

        // Tier 5: Conservative typographical-error fuzzy match (never falsely merges short ISO codes).
        int qLen = q.length();
        if (qLen >= 4 && q.indexOf(' ') < 0) {
            int maxDist = qLen >= 7 ? 2 : 1;
            int best = maxDist + 1;
            for (String tok : item.wordTokens) {
                if (tok.length() < 4) continue;
                if (Math.abs(tok.length() - qLen) > maxDist) continue;
                int d = damerauLevenshtein(q, tok, maxDist);
                if (d < best) best = d;
            }
            if (best <= maxDist) {
                return best == 1 ? 240 : 180;
            }
        }
        return 0;
    }

    /** Bounded Damerau-Levenshtein edit distance (transpositions count as 1 edit). */
    static int damerauLevenshtein(String a, String b, int maxDist) {
        int la = a.length();
        int lb = b.length();
        if (Math.abs(la - lb) > maxDist) return maxDist + 1;
        int[][] dp = new int[la + 1][lb + 1];
        for (int i = 0; i <= la; i++) dp[i][0] = i;
        for (int j = 0; j <= lb; j++) dp[0][j] = j;
        for (int i = 1; i <= la; i++) {
            int rowMin = maxDist + 1;
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= lb; j++) {
                char cb = b.charAt(j - 1);
                int cost = (ca == cb) ? 0 : 1;
                int v = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
                if (i > 1 && j > 1 && ca == b.charAt(j - 2) && a.charAt(i - 2) == cb) {
                    v = Math.min(v, dp[i - 2][j - 2] + 1);
                }
                dp[i][j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (rowMin > maxDist) return maxDist + 1;
        }
        return dp[la][lb];
    }

    private static String[] splitFolded(String csv, String sep) {
        if (csv == null || csv.trim().isEmpty()) return new String[0];
        String[] parts = csv.split(sep);
        ArrayList<String> out = new ArrayList<>(parts.length);
        for (String p : parts) {
            String f = AuroraI18n.foldForSearch(p);
            if (!f.isEmpty()) out.add(f);
        }
        return out.toArray(new String[0]);
    }

    private static void addWordTokens(List<String> dst, String text) {
        if (text == null || text.isEmpty()) return;
        for (String tok : text.split("[\\s()/,\\-]+")) {
            String t = tok.trim();
            if (!t.isEmpty()) dst.add(t);
        }
    }

    private static void appendSpaced(StringBuilder sb, String s) {
        if (s == null || s.isEmpty()) return;
        if (sb.length() > 0) sb.append(' ');
        sb.append(s);
    }

    /** Utility exposed for tests to verify Vietnamese/English/multi-script folding consistency. */
    public static String normalizeQuery(String raw) {
        return AuroraI18n.foldForSearch(raw).toLowerCase(Locale.ROOT);
    }
}
