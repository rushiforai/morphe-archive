/*
 * Rambler Bangla - Avro Phonetic candidate ranking & suggestion generator.
 *
 * Combines learned user picks, OpenBangla GPL-3.0 autocorrect shortcuts, deterministic
 * OmicronLab Avro Phonetic output, the 150k Bangla lexicon / LM / phonetic decoder,
 * and an optional 1-tap raw English/Latin chip.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLM;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaLexicon;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPhoneticDecoder;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Produces ranked candidate chips for live Avro Phonetic composing, fixed layouts, and next-word prediction. */
public final class RamblerAvroSuggester {
    private static final int MAX_BANGLA_CANDIDATES = 8;
    private static final String AVRO_CASE_SENSITIVE_UPPER = "OIUDGJNRSTYZ";

    private static final Map<String, String[]> COLD_START_1CHAR = Map.ofEntries(
            Map.entry("\u0985", new String[]{"অনেক", "অবশ্যই", "অফিস", "অল্প", "অন্য"}),
            Map.entry("\u0986", new String[]{"আমি", "আমার", "আমরা", "আজ", "আছে", "আর"}),
            Map.entry("\u0987", new String[]{"ইংরেজি", "ইচ্ছা", "ইতিহাস", "ইসলাম", "ইত্যাদি"}),
            Map.entry("\u0988", new String[]{"ঈদ", "ঈশ্বর", "ঈমান", "ঈগল"}),
            Map.entry("\u0989", new String[]{"উত্তর", "উপায়", "উদাহরণ", "উচিত", "উপরে"}),
            Map.entry("\u098F", new String[]{"একটি", "এখন", "এবং", "একটা", "এই", "এটা"}),
            Map.entry("\u0993", new String[]{"ওটা", "ওরা", "ওর", "ওখানে", "ওষুধ"}),
            Map.entry("\u0995", new String[]{"কি", "কী", "করে", "কথা", "কাজ", "কেমন"}),
            Map.entry("\u0996", new String[]{"খুব", "খবর", "খাবার", "খাওয়া", "খুশি"}),
            Map.entry("\u0997", new String[]{"গল্প", "গাড়ি", "গান", "গেছি", "গিয়ে"}),
            Map.entry("\u0998", new String[]{"ঘুম", "ঘরে", "ঘর", "ঘটনা", "ঘণ্টা"}),
            Map.entry("\u099A", new String[]{"চলে", "চাই", "চলো", "চমৎকার", "চিন্তা"}),
            Map.entry("\u099B", new String[]{"ছবি", "ছোট", "ছেলে", "ছিল", "ছাড়া"}),
            Map.entry("\u099C", new String[]{"জন্য", "জানি", "জীবন", "জায়গা", "জানতে"}),
            Map.entry("\u099F", new String[]{"টাকা", "টেবিল", "টিভি", "টেলিফোন", "টিম"}),
            Map.entry("\u09A4", new String[]{"তুমি", "তোমার", "তাই", "তার", "তবে"}),
            Map.entry("\u09A5", new String[]{"থেকে", "থাকো", "থাকি", "থাকে", "থাকবে"}),
            Map.entry("\u09A6", new String[]{"দিন", "দিয়ে", "দেখা", "দেশ", "দরকার"}),
            Map.entry("\u09A7", new String[]{"ধন্যবাদ", "ধরে", "ধরন", "ধীরে", "ধর্ম"}),
            Map.entry("\u09A8", new String[]{"না", "নতুন", "নাম", "নিয়ে", "নেই"}),
            Map.entry("\u09AA", new String[]{"পারে", "পাঠিয়েছি", "পড়া", "পানি", "প্রথম"}),
            Map.entry("\u09AB", new String[]{"ফোন", "ফিরে", "ফুল", "ফল", "ফ্রি"}),
            Map.entry("\u09AC", new String[]{"বাংলা", "বাংলাদেশ", "বলে", "বল", "বই"}),
            Map.entry("\u09AD", new String[]{"ভালো", "ভালোবাসা", "ভাই", "ভুল", "ভিতরে"}),
            Map.entry("\u09AE", new String[]{"মনে", "মানুষ", "মাস", "মা", "মোবাইল"}),
            Map.entry("\u09AF", new String[]{"যদি", "যায়", "যাব", "যেন", "যে"}),
            Map.entry("\u09B0", new String[]{"রাত", "রাতে", "রাস্তা", "রঙ", "রকম"}),
            Map.entry("\u09B2", new String[]{"লেখা", "লাগে", "লোক", "লাল", "লাইক"}),
            Map.entry("\u09B6", new String[]{"শুরু", "শেষ", "শব্দ", "শহর", "শান্তি"}),
            Map.entry("\u09B8", new String[]{"সব", "সবাই", "সময়", "সমস্যা", "সুন্দর"}),
            Map.entry("\u09B9", new String[]{"হয়", "হবে", "হচ্ছে", "হয়েছে", "হাত"}));

    private static final Map<String, String[]> COLD_START_NEXT = Map.ofEntries(
            Map.entry("আমি", new String[]{"এখন", "ভালো", "একটু", "আজ", "বাংলা", "খুব"}),
            Map.entry("তুমি", new String[]{"কেমন", "কোথায়", "কখন", "কি", "ভালো"}),
            Map.entry("আপনি", new String[]{"কেমন", "কোথায়", "কখন", "ভালো", "কি"}),
            Map.entry("আমরা", new String[]{"সবাই", "এখন", "আজ", "ভালো", "একসাথে"}),
            Map.entry("বাংলা", new String[]{"ভাষা", "লিখতে", "কিবোর্ড", "দেশ", "টাইপিং"}),
            Map.entry("ভালো", new String[]{"আছি", "আছো", "আছেন", "হয়েছে", "লাগছে"}),
            Map.entry("এখন", new String[]{"আমি", "তুমি", "কি", "কাজ", "সমস্যা"}),
            Map.entry("আজ", new String[]{"আমি", "সকালে", "রাতে", "অনেক", "ভালো"}),
            Map.entry("অনেক", new String[]{"ধন্যবাদ", "ভালো", "সুন্দর", "কাজ", "সময়"}),
            Map.entry("কেমন", new String[]{"আছো", "আছেন", "লাগছে", "হয়েছে", "আছিস"}),
            Map.entry("ধন্যবাদ", new String[]{"ভাই", "আপনাকে", "তোমাকে", "অনেক", "সবাইকে"}),
            Map.entry("আমার", new String[]{"মনে", "কাজ", "নাম", "বাসা", "ফোন", "সাথে"}),
            Map.entry("তোমার", new String[]{"নাম", "কাজ", "বাসা", "ফোন", "সাথে", "খবর"}),
            Map.entry("আপনার", new String[]{"নাম", "কাজ", "সাথে", "কোনো", "ফোন", "মতামত"}),
            Map.entry("সবাই", new String[]{"কেমন", "ভালো", "মিলে", "এখন", "আছে", "আসছে"}),
            Map.entry("খুব", new String[]{"ভালো", "সুন্দর", "খুশি", "দ্রুত", "বড়", "দরকার"}),
            Map.entry("অফিস", new String[]{"থেকে", "যাব", "যাই", "যাচ্ছি", "আছে", "বন্ধ"}),
            Map.entry("অফিসে", new String[]{"আছি", "যাচ্ছি", "যাব", "নতুন", "কাজ", "মিটিং"}),
            Map.entry("কাজ", new String[]{"করছি", "করব", "শেষ", "আছে", "হয়েছে", "শুরু"}),
            Map.entry("কথা", new String[]{"বলছি", "বলি", "হবে", "আছে", "শুনে", "মনে"}),
            Map.entry("একটু", new String[]{"পরে", "সময়", "দাঁড়াও", "আগে", "কথা", "অপেক্ষা"}),
            Map.entry("একটা", new String[]{"কাজ", "কথা", "ভালো", "নতুন", "প্রশ্ন", "সমস্যা"}),
            Map.entry("আজকে", new String[]{"আমি", "খুব", "অফিসে", "রাতে", "সকালে", "ভালো"}),
            Map.entry("কালকে", new String[]{"আমি", "সকালে", "অফিসে", "দেখা", "যাব", "কথা"}),
            Map.entry("এটা", new String[]{"খুব", "ভালো", "আমার", "ঠিক", "কি", "নিয়ে"}),
            Map.entry("ওটা", new String[]{"ভালো", "ঠিক", "নিয়ে", "দাও", "দেখো", "কত"}),
            Map.entry("সে", new String[]{"এখন", "আজ", "ভালো", "কথা", "চলে", "বলেছে"}),
            Map.entry("তারা", new String[]{"সবাই", "এখন", "আজ", "কাজ", "এসেছে", "বলেছে"}),
            Map.entry("ঢাকা", new String[]{"শহর", "থেকে", "যাব", "যাচ্ছি", "আছি", "বিশ্ববিদ্যালয়"}),
            Map.entry("বাংলাদেশ", new String[]{"আমাদের", "একটি", "সরকার", "দল", "থেকে", "ক্রিকেট"}),
            Map.entry("ভাই", new String[]{"কেমন", "এখন", "একটু", "আপনি", "তুমি", "ভালো"}),
            Map.entry("আচ্ছা", new String[]{"ঠিক", "আমি", "পরে", "তাহলে", "ধন্যবাদ", "শোনো"}),
            Map.entry("হ্যাঁ", new String[]{"আমি", "ঠিক", "অবশ্যই", "ভালো", "একদম", "আছে"}),
            Map.entry("না", new String[]{"ভাই", "আমি", "এখন", "এটা", "ঠিক", "হলে"}),
            Map.entry("কিন্তু", new String[]{"আমি", "এখন", "এটা", "সেটা", "আমার", "ভালো"}),
            Map.entry("তাই", new String[]{"আমি", "এখন", "আজ", "এটা", "মনে", "সবাই"}),
            Map.entry("মনে", new String[]{"হচ্ছে", "হয়", "আছে", "করে", "রাখো", "পড়ে"}),
            Map.entry("ভালোবাসি", new String[]{"তোমায়", "তোমাকে", "অনেক", "বাংলা", "খুব", "আমি"}),
            Map.entry("যাচ্ছি", new String[]{"এখন", "আমি", "অফিসে", "বাসায়", "বাইরে", "বাজারে"}),
            Map.entry("আসছি", new String[]{"এখন", "আমি", "একটু", "পরে", "বাসায়", "অফিসে"}),
            Map.entry("হবে", new String[]{"না", "ইনশাআল্লাহ", "আমি", "এটা", "কখন", "সব"}),
            Map.entry("হয়েছে", new String[]{"কি", "ভাই", "অনেক", "ভালো", "কাজ", "এটা"}),
            Map.entry("করে", new String[]{"দাও", "দিও", "দিয়েছি", "নেব", "রাখো", "দেখো"}),
            Map.entry("করছি", new String[]{"ভাই", "এখন", "আমি", "কাজ", "চেষ্টা", "একটু"}),
            Map.entry("যাব", new String[]{"আজ", "কাল", "এখন", "আমি", "বাসায়", "অফিসে"}));

    private static final String[] COLD_START_NEXT_FALLBACK = {"আমি", "এখন", "একটু", "ভালো", "আছে", "না"};

    public static final class SuggestionItem {
        public final String text;
        public final boolean isRawEnglish;
        public final boolean isExactAvro;

        public SuggestionItem(String text, boolean isRawEnglish, boolean isExactAvro) {
            this.text = text;
            this.isRawEnglish = isRawEnglish;
            this.isExactAvro = isExactAvro;
        }
    }

    private RamblerAvroSuggester() {}

    /** Generates ranked candidates for the active Avro Roman buffer (bigram context overload). */
    public static List<SuggestionItem> suggest(
            Context ctx,
            String rawRoman,
            String prevBn,
            RamblerRidmikSettings.Config cfg) {
        return suggest(ctx, rawRoman, null, prevBn, cfg);
    }

    /**
     * Generates ranked candidates for the active Avro Roman buffer.
     *
     * @param ctx application/IME context (may be {@code null} in pure JVM tests)
     * @param rawRoman exact typed ASCII buffer (case preserved)
     * @param prev2Bn Bengali word two positions back for trigram ranking (may be {@code null})
     * @param prevBn previous committed Bengali word for bigram ranking (may be {@code null})
     * @param cfg live Ridmik settings snapshot
     */
    public static List<SuggestionItem> suggest(
            Context ctx,
            String rawRoman,
            String prev2Bn,
            String prevBn,
            RamblerRidmikSettings.Config cfg) {
        List<SuggestionItem> out = new ArrayList<>(10);
        if (rawRoman == null || rawRoman.isEmpty()) return out;
        RamblerRidmikSettings.Config c = cfg != null ? cfg : RamblerRidmikSettings.Config.defaults();

        String exactAvro = toNfc(RamblerAvroPhoneticParser.parse(rawRoman, c.avroBengaliDigits, c.avroAutoDari));
        if (exactAvro == null || exactAvro.isEmpty()) exactAvro = rawRoman;
        boolean showRaw = c.avroEnglishChip && !rawRoman.equals(exactAvro);

        if (!c.avroSmartSuggestions) {
            out.add(new SuggestionItem(exactAvro, false, true));
            if (showRaw) out.add(new SuggestionItem(rawRoman, true, false));
            return out;
        }

        String lower = rawRoman.toLowerCase(Locale.US);
        boolean alphaOnly = isAsciiAlpha(lower);
        boolean explicitShift = hasExplicitAvroShiftOrControl(rawRoman);
        String normPrev2 = toNfc(prev2Bn);
        String normPrev1 = toNfc(prevBn);
        Set<String> seen = new LinkedHashSet<>();

        // 1. User's learned pick for this exact Roman token.
        String learned = ctx != null ? toNfc(RamblerRidmikSettings.getLearnedPick(ctx, rawRoman)) : null;
        if (learned != null && !learned.isEmpty() && !learned.equals(rawRoman) && seen.add(learned)) {
            out.add(new SuggestionItem(learned, false, learned.equals(exactAvro)));
        }

        // Gather candidate sources.
        String autoCorr = alphaOnly || rawRoman.indexOf('^') >= 0 || rawRoman.indexOf(':') >= 0 || rawRoman.indexOf('`') >= 0
                ? toNfc(RamblerAvroAutoCorrect.lookupBangla(rawRoman))
                : null;
        String banglishCurated = alphaOnly ? toNfc(safeLookupBanglish(lower)) : null;
        boolean exactValid = GboardRamblerBanglaLexicon.isValid(exactAvro);
        String lexFixed = null;
        if (!exactValid && !explicitShift && exactAvro.length() >= 2) {
            String fixed = toNfc(safeCorrectWord(exactAvro));
            if (fixed != null && !fixed.isEmpty() && !fixed.equals(exactAvro) && GboardRamblerBanglaLexicon.isValid(fixed)) {
                lexFixed = fixed;
            }
        }
        List<String> phoneticTop = alphaOnly && lower.length() >= 2
                ? safeDecodeTopCandidates(lower, normPrev1, 4)
                : Collections.emptyList();

        // 2. Primary Bangla ranking: explicit Shift keeps deterministic Avro #1;
        //    otherwise prefer curated/higher-frequency valid Bangla words while keeping exactAvro in top 2.
        if (explicitShift) {
            if (seen.add(exactAvro)) out.add(new SuggestionItem(exactAvro, false, true));
        } else if (exactValid) {
            boolean preferBanglish = banglishCurated != null && !banglishCurated.equals(exactAvro)
                    && GboardRamblerBanglaLM.isLoaded()
                    && safeUnigramLogP(banglishCurated) > safeUnigramLogP(exactAvro) + 0.25;
            if (preferBanglish && seen.add(banglishCurated)) {
                out.add(new SuggestionItem(banglishCurated, false, false));
            }
            if (seen.add(exactAvro)) out.add(new SuggestionItem(exactAvro, false, true));
        } else {
            String bestValid = (autoCorr != null && !autoCorr.isEmpty()) ? autoCorr
                    : (banglishCurated != null && !banglishCurated.isEmpty()) ? banglishCurated
                    : (!phoneticTop.isEmpty()) ? toNfc(phoneticTop.get(0))
                    : lexFixed;
            if (bestValid != null && !bestValid.isEmpty() && !bestValid.equals(exactAvro) && seen.add(bestValid)) {
                out.add(new SuggestionItem(bestValid, false, false));
            }
            if (seen.add(exactAvro)) out.add(new SuggestionItem(exactAvro, false, true));
        }

        // Promote real English words not matching valid Bangla/Banglish into slot 2 for 1-tap commit.
        boolean promoteEnglish = showRaw && alphaOnly && lower.length() >= 3
                && !exactValid && autoCorr == null && banglishCurated == null
                && safeIsEnglishWord(lower);
        if (promoteEnglish && seen.add(rawRoman)) {
            out.add(new SuggestionItem(rawRoman, true, false));
        }

        // 3. Remaining curated, phonetic-beam, and lexicon-repaired Bangla alternatives.
        addBanglaIfRoom(out, seen, autoCorr, exactAvro);
        addBanglaIfRoom(out, seen, banglishCurated, exactAvro);
        for (String ph : phoneticTop) {
            if (countBangla(out) >= MAX_BANGLA_CANDIDATES) break;
            addBanglaIfRoom(out, seen, toNfc(ph), exactAvro);
        }
        addBanglaIfRoom(out, seen, lexFixed, exactAvro);

        // 4. Context-aware LM prefix completions starting from length >= 1 (with cold-start table before LM loads).
        //    Rank exact-prefix and phonetic-stem completions together by LM frequency so high-frequency
        //    words like বাংলা / বাংলাদেশ (for "ban") or সময় / সমস্যা (for "shom") are not starved.
        if (countBangla(out) < MAX_BANGLA_CANDIDATES) {
            if (GboardRamblerBanglaLM.isLoaded()) {
                appendRankedLmPrefixes(out, seen, normPrev2, normPrev1, exactAvro, alphaOnly && lower.length() >= 2 ? lower : null);
            } else if (exactAvro.length() == 1) {
                addColdStartList(out, seen, COLD_START_1CHAR.get(exactAvro), exactAvro);
            }
        }

        // 5. Fallback raw English/Latin 1-tap chip.
        if (showRaw && !promoteEnglish && seen.add(rawRoman)) {
            out.add(new SuggestionItem(rawRoman, true, false));
        }
        return out;
    }

    /** Generates dictionary prefix completions for fixed layouts (bigram context overload). */
    public static List<SuggestionItem> suggestFixed(String composingBangla, String prevBn, int maxResults) {
        return suggestFixed(composingBangla, null, prevBn, maxResults);
    }

    /** Generates dictionary prefix completions for fixed layouts (Probhat / Jatiya 2018 / Jatiya). */
    public static List<SuggestionItem> suggestFixed(String composingBangla, String prev2Bn, String prevBn, int maxResults) {
        List<SuggestionItem> out = new ArrayList<>(Math.max(1, maxResults));
        if (composingBangla == null || composingBangla.isEmpty()) return out;
        String normComp = toNfc(composingBangla);
        Set<String> seen = new LinkedHashSet<>();
        seen.add(normComp);
        out.add(new SuggestionItem(normComp, false, true));
        if (out.size() < maxResults) {
            if (GboardRamblerBanglaLM.isLoaded()) {
                try {
                    List<String> preds = GboardRamblerBanglaLM.predictNextWords(
                            toNfc(prev2Bn), toNfc(prevBn), normComp, Math.max(2, maxResults - 1));
                    if (preds != null) {
                        for (String p : preds) {
                            if (out.size() >= maxResults) break;
                            String normP = toNfc(p);
                            if (normP != null && !normP.isEmpty() && seen.add(normP)) {
                                out.add(new SuggestionItem(normP, false, false));
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            } else if (normComp.length() == 1) {
                String[] cold = COLD_START_1CHAR.get(normComp);
                if (cold != null) {
                    for (String w : cold) {
                        if (out.size() >= maxResults) break;
                        String nw = toNfc(w);
                        if (nw != null && !nw.isEmpty() && seen.add(nw)) {
                            out.add(new SuggestionItem(nw, false, false));
                        }
                    }
                }
            }
        }
        return out;
    }

    /** Generates next-word Bengali predictions shown in the strip right after committing a word with Space. */
    public static List<SuggestionItem> suggestNextWords(Context ctx, String prev2Bn, String prev1Bn, int maxResults) {
        if (maxResults <= 0 || prev1Bn == null || prev1Bn.trim().isEmpty()) return Collections.emptyList();
        String normPrev1 = toNfc(prev1Bn.trim());
        String normPrev2 = prev2Bn == null ? null : toNfc(prev2Bn.trim());
        List<SuggestionItem> out = new ArrayList<>(maxResults);
        Set<String> seen = new LinkedHashSet<>();
        if (GboardRamblerBanglaLM.isLoaded()) {
            try {
                List<String> preds = GboardRamblerBanglaLM.predictNextWords(normPrev2, normPrev1, "", maxResults);
                if (preds != null) {
                    for (String p : preds) {
                        if (out.size() >= maxResults) break;
                        String normP = toNfc(p);
                        if (normP != null && !normP.isEmpty() && seen.add(normP)) {
                            out.add(new SuggestionItem(normP, false, false));
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        if (out.size() < maxResults) {
            String[] cold = COLD_START_NEXT.get(normPrev1);
            if (cold != null) {
                for (String w : cold) {
                    if (out.size() >= maxResults) break;
                    String nw = toNfc(w);
                    if (nw != null && !nw.isEmpty() && seen.add(nw)) {
                        out.add(new SuggestionItem(nw, false, false));
                    }
                }
            } else if (!GboardRamblerBanglaLM.isLoaded() && out.isEmpty()) {
                for (String w : COLD_START_NEXT_FALLBACK) {
                    if (out.size() >= maxResults) break;
                    if (!w.equals(normPrev1) && seen.add(w)) {
                        out.add(new SuggestionItem(w, false, false));
                    }
                }
            }
        }
        return out;
    }

    /** Zero-allocation fast path normalizing precomposed Bengali nukta letters to NFC decomposed form. */
    static String toNfc(String s) {
        if (s == null || s.isEmpty()) return s;
        StringBuilder sb = null;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            char base = switch (ch) {
                case '\u09DC' -> '\u09A1';
                case '\u09DD' -> '\u09A2';
                case '\u09DF' -> '\u09AF';
                default -> 0;
            };
            if (base != 0) {
                if (sb == null) {
                    sb = new StringBuilder(s.length() + 2);
                    sb.append(s, 0, i);
                }
                sb.append(base).append('\u09BC');
            } else if (sb != null) {
                sb.append(ch);
            }
        }
        return sb == null ? s : sb.toString();
    }

    private static int countBangla(List<SuggestionItem> list) {
        int n = 0;
        for (SuggestionItem it : list) if (!it.isRawEnglish) n++;
        return n;
    }

    private static boolean hasExplicitAvroShiftOrControl(String raw) {
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '`' || c == '^' || c == ':' || AVRO_CASE_SENSITIVE_UPPER.indexOf(c) >= 0) return true;
        }
        return false;
    }

    private static void addBanglaIfRoom(List<SuggestionItem> out, Set<String> seen, String word, String exactAvro) {
        if (word == null || word.isEmpty() || countBangla(out) >= MAX_BANGLA_CANDIDATES) return;
        if (seen.add(word)) out.add(new SuggestionItem(word, false, word.equals(exactAvro)));
    }

    private static void appendRankedLmPrefixes(
            List<SuggestionItem> out,
            Set<String> seen,
            String prev2Bn,
            String prev1Bn,
            String exactAvro,
            String phoneticLower) {
        LinkedHashMap<String, Double> pool = new LinkedHashMap<>();
        collectLmPrefixScores(pool, seen, prev2Bn, prev1Bn, exactAvro, 6);
        if (phoneticLower != null) {
            Set<String> seenStems = new LinkedHashSet<>();
            seenStems.add(exactAvro);
            for (String stem : safeDecodePrefixHypotheses(phoneticLower, 6)) {
                String normStem = toNfc(stem);
                if (normStem == null || normStem.isEmpty() || !seenStems.add(normStem)) continue;
                collectLmPrefixScores(pool, seen, prev2Bn, prev1Bn, normStem, 4);
            }
        }
        if (pool.isEmpty()) return;
        List<Map.Entry<String, Double>> ranked = new ArrayList<>(pool.entrySet());
        ranked.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        for (Map.Entry<String, Double> entry : ranked) {
            if (countBangla(out) >= MAX_BANGLA_CANDIDATES) break;
            addBanglaIfRoom(out, seen, entry.getKey(), exactAvro);
        }
    }

    private static void collectLmPrefixScores(
            LinkedHashMap<String, Double> pool,
            Set<String> seen,
            String prev2Bn,
            String prev1Bn,
            String stem,
            int limit) {
        if (stem == null || stem.isEmpty()) return;
        try {
            List<String> preds = GboardRamblerBanglaLM.predictNextWords(prev2Bn, prev1Bn, stem, limit);
            if (preds == null) return;
            for (int i = 0; i < preds.size(); i++) {
                String normP = toNfc(preds.get(i));
                if (normP == null || normP.isEmpty() || seen.contains(normP)) continue;
                double score = safeUnigramLogP(normP) + (prev1Bn != null ? 0.35 * (limit - i) / limit : 0.0);
                Double prev = pool.get(normP);
                if (prev == null || score > prev) pool.put(normP, score);
            }
        } catch (Throwable ignored) {}
    }

    private static void addColdStartList(List<SuggestionItem> out, Set<String> seen, String[] words, String exactAvro) {
        if (words == null) return;
        for (String w : words) {
            if (countBangla(out) >= MAX_BANGLA_CANDIDATES) break;
            addBanglaIfRoom(out, seen, toNfc(w), exactAvro);
        }
    }

    private static String safeLookupBanglish(String lower) {
        try {
            return GboardRamblerScriptFix.lookupBanglishForTyping(lower);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String safeCorrectWord(String word) {
        try {
            return GboardRamblerBanglaLexicon.correctWord(word);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static double safeUnigramLogP(String word) {
        try {
            return GboardRamblerBanglaLM.wordUnigramLogP(word);
        } catch (Throwable ignored) {
            return -99.0;
        }
    }

    private static List<String> safeDecodeTopCandidates(String lower, String prevBn, int limit) {
        try {
            return GboardRamblerPhoneticDecoder.decodeTopCandidates(lower, prevBn, limit);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static List<String> safeDecodePrefixHypotheses(String lower, int limit) {
        try {
            return GboardRamblerPhoneticDecoder.decodePrefixHypotheses(lower, limit);
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static boolean safeIsEnglishWord(String lower) {
        try {
            return GboardRamblerScriptFix.isEnglishWord(lower);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isAsciiAlpha(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'a' || c > 'z') return false;
        }
        return true;
    }
}
