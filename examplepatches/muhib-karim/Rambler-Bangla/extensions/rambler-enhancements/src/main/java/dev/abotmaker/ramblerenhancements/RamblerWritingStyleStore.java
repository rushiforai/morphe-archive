/*
 * CE-only, privacy-first personal Bangla writing style store (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.inputmethod.EditorInfo;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Learns personal Bangla writing register ({@code আপনি} / {@code তুমি} / {@code তুই}),
 * sentence-ending punctuation habits ({@code ।} / {@code .} / bare), digit script preference,
 * sentence length EMA, accepted smart-reply tone, and frequent 2–3 word phrases strictly inside
 * Credential-Encrypted (CE) storage. Fails closed whenever Direct-Boot locked, style learning
 * is disabled, or the active field is sensitive/incognito/numeric.
 */
public final class RamblerWritingStyleStore {
    public static final int MAX_PROMOTED_PHRASES = 40;
    public static final int MAX_STAGING_PHRASES = 80;
    public static final int PROMOTION_THRESHOLD = 3;
    public static final int MAX_PHRASE_LENGTH = 48;
    public static final int MAX_PERSISTED_BYTES = 16_384;

    static final String PREF_KEY_STYLE_JSON = "pref_rambler_bangla_ai_writing_style_v1";

    private static final float EMA_ALPHA = 0.2f;
    private static final int SCHEMA_VERSION = 1;

    private static final Object STORE_LOCK = new Object();
    private static final AtomicInteger WORKER_SEQ = new AtomicInteger(1);
    private static final ThreadPoolExecutor DEFAULT_EXECUTOR = createBoundedExecutor();
    private static volatile Executor executorOverrideForTesting;

    private static final Set<String> FORMAL_PRONOUNS = unmodifiableSet(
            "আপনি", "আপনার", "আপনাকে", "আপনারা", "আপনাদের",
            "আপনিও", "আপনিই", "আপনারও", "আপনাকেও",
            "উনি", "উনার", "উনাকে", "উনারা", "উনাদের",
            "তিনি", "তাঁর", "তাঁকে", "তাঁরা", "তাঁদের",
            "স্যার", "ম্যাডাম", "জনাব");

    private static final Set<String> FORMAL_VERBS = unmodifiableSet(
            "করুন", "করছেন", "করেছেন", "করবেন", "করলেন", "করছিলেন", "করেছিলেন",
            "দিন", "দিচ্ছেন", "দিয়েছেন", "দেবেন", "দিবেন", "দিলেন",
            "বলুন", "বলছেন", "বলেছেন", "বলবেন", "বললেন", "বলছিলেন",
            "যান", "যাচ্ছেন", "গিয়েছেন", "যাবেন", "গেলেন",
            "আসুন", "আসছেন", "এসেছেন", "আসবেন", "আসলেন", "এলেন",
            "দেখুন", "দেখছেন", "দেখেছেন", "দেখবেন", "দেখলেন",
            "জানুন", "জানেন", "জানছেন", "জানাবেন", "জানান", "জানালেন",
            "পারুন", "পারেন", "পারছেন", "পারবেন", "পারলেন",
            "থাকুন", "থাকেন", "থাকছেন", "থাকবেন", "থাকলেন",
            "শুনুন", "শুনছেন", "শুনেছেন", "শুনবেন", "শুনলেন",
            "নিন", "নিচ্ছেন", "নিয়েছেন", "নেবেন", "নিবেন", "নিলেন",
            "লিখুন", "লিখছেন", "লিখেছেন", "লিখবেন", "লিখলেন",
            "পাঠান", "পাঠাচ্ছেন", "পাঠিয়েছেন", "পাঠাবেন", "পাঠালেন",
            "রাখুন", "রাখছেন", "রেখেছেন", "রাখবেন", "রাখলেন",
            "আছেন", "ছিলেন", "হন", "হচ্ছেন", "হয়েছেন", "হবেন", "হলেন",
            "খান", "খাচ্ছেন", "খেয়েছেন", "খাবেন", "খেলেন",
            "পড়ুন", "পড়ছেন", "পড়েছেন", "পড়বেন", "পড়লেন",
            "বসুন", "বসছেন", "বসেছেন", "বসবেন", "বসলেন",
            "চলুন", "চলেন", "বুঝুন", "বোঝেন", "বুঝবেন",
            "শিখুন", "ভাবুন", "খুলুন", "ধরুন", "নামুন", "উঠুন", "ফিরুন");

    private static final Set<String> TUMI_PRONOUNS = unmodifiableSet(
            "তুমি", "তোমার", "তোমাকে", "তোমায়", "তোমরা", "তোমাদের",
            "তুমিও", "তুমিই", "তোমারও", "তোমাকেও");

    private static final Set<String> TUMI_IMPERATIVE_OR_PRESENT_VERBS = unmodifiableSet(
            "করো", "করছো", "করছ", "করেছো", "করেছ", "করছিলে", "করেছিলে",
            "দাও", "দিচ্ছো", "দিচ্ছ", "দিয়েছো", "দিয়েছ",
            "বলো", "বলছো", "বলছ", "বলেছো", "বলেছ", "বলছিলে",
            "যাও", "যাচ্ছো", "যাচ্ছ", "গিয়েছো", "গিয়েছ",
            "আসো", "আসছো", "আসছ", "এসেছো", "এসেছ",
            "দেখো", "দেখছো", "দেখছ", "দেখেছো", "দেখেছ",
            "জানো", "জানছো", "জানছ", "পারো", "পারছো", "পারছ",
            "থাকো", "থাকছো", "থাকছ", "শোনো", "শুনছো", "শুনছ",
            "নাও", "নিচ্ছো", "নিচ্ছ", "নিয়েছো", "নিয়েছ",
            "লেখো", "লিখছো", "লিখছ", "লিখেছো", "লিখেছ",
            "পাঠাও", "পাঠাচ্ছো", "পাঠাচ্ছ", "পাঠিয়েছো", "পাঠিয়েছ",
            "রাখো", "রাখছো", "রাখছ", "রেখেছো", "রেখেছ",
            "আছো", "ছিলে", "হও", "খাও", "খাচ্ছো", "খাচ্ছ", "খেয়েছো", "খেয়েছ",
            "পড়ো", "পড়ছো", "পড়ছ", "পড়েছো", "পড়েছ",
            "বসো", "চলো", "জানাও", "বোঝো", "শিখো", "ভাবো", "খোলো", "ধরো", "ফিরো");

    private static final Set<String> TUMI_FUTURE_OR_PAST_VERBS = unmodifiableSet(
            "করবে", "করলে", "দেবে", "দিবে", "দিলে", "বলবে", "বললে",
            "যাবে", "গেলে", "আসবে", "আসলে", "এলে", "দেখবে", "দেখলে",
            "জানবে", "পারবে", "পারলে", "থাকবে", "থাকলে", "শুনবে",
            "নেবে", "নিবে", "নিলে", "লিখবে", "লিখলে", "পাঠাবে", "পাঠালে",
            "রাখবে", "রাখলে", "হবে", "খাবে", "পড়বে", "বসবে", "জানাবে");

    private static final Set<String> TUI_PRONOUNS = unmodifiableSet(
            "তুই", "তোর", "তোকে", "তোরা", "তোদের", "তুইও", "তুইই", "তোরও", "তোকেও");

    private static final Set<String> TUI_VERBS = unmodifiableSet(
            "করিস", "করছিস", "করেছিস", "করবি", "করলি",
            "দিস", "দিচ্ছিস", "দিয়েছিস", "দিবি", "দিলি",
            "বলিস", "বলছিস", "বলেছিস", "বলবি", "বললি",
            "যাস", "যাচ্ছিস", "গিয়েছিস", "যাবি", "গেলি",
            "আসিস", "আসছিস", "এসেছিস", "আসবি", "এলি",
            "দেখিস", "দেখছিস", "দেখেছিস", "দেখবি", "দেখলি",
            "জানিস", "পারিস", "পারবি", "থাকিস", "থাকবি",
            "শুনিস", "শুনছিস", "নিস", "নিবি", "নিলি",
            "লিখিস", "লিখবি", "পাঠাস", "পাঠাবি", "রাখিস", "রাখবি",
            "আছিস", "ছিলি", "হস", "হবি", "খাস", "খাবি",
            "পড়িস", "পড়বি", "বসিস", "চলিস", "ভাবিস", "খুলিস", "ধরিস");

    private static final Set<String> SECRET_KEYWORDS = unmodifiableSet(
            "otp", "pin", "password", "passwd", "pwd", "passcode", "cvv", "cvc",
            "secret", "token", "bearer", "mpin", "tpin", "verification", "verify",
            "ওটিপি", "পিন", "পাসওয়ার্ড", "গোপন", "সিক্রেট");

    private static final Set<String> NON_VERB_BEN_WORDS = unmodifiableSet(
            "ওভেন", "সেভেন", "ইলেভেন", "হ্যাভেন", "ড্রাইভেন", "হোসেন", "মোহসেন");

    /** Frequent n-gram phrase promoted from repeated user observations. */
    public static final class PhraseEntry {
        public final String phrase;
        public final int count;
        public final long lastSeenMs;

        public PhraseEntry(String phrase, int count, long lastSeenMs) {
            this.phrase = phrase == null ? "" : phrase;
            this.count = Math.max(0, count);
            this.lastSeenMs = Math.max(0L, lastSeenMs);
        }
    }

    /** Immutable snapshot of the user's learned Bangla writing style. */
    public static final class StyleSnapshot {
        public final long sampleCount;
        public final long formalCount;
        public final long tumiCount;
        public final long tuiCount;
        public final long dariCount;
        public final long periodCount;
        public final long bareCount;
        public final long bnDigitCount;
        public final long asciiDigitCount;
        public final long pureBnCount;
        public final long mixedCount;
        public final float avgWordsPerSentence;
        public final String dominantRegister;
        public final String preferredTone;
        public final List<PhraseEntry> promotedPhrases;

        public StyleSnapshot(
                long sampleCount,
                long formalCount,
                long tumiCount,
                long tuiCount,
                long dariCount,
                long periodCount,
                long bareCount,
                long bnDigitCount,
                long asciiDigitCount,
                long pureBnCount,
                long mixedCount,
                float avgWordsPerSentence,
                String dominantRegister,
                String preferredTone,
                List<PhraseEntry> promotedPhrases) {
            this.sampleCount = Math.max(0L, sampleCount);
            this.formalCount = Math.max(0L, formalCount);
            this.tumiCount = Math.max(0L, tumiCount);
            this.tuiCount = Math.max(0L, tuiCount);
            this.dariCount = Math.max(0L, dariCount);
            this.periodCount = Math.max(0L, periodCount);
            this.bareCount = Math.max(0L, bareCount);
            this.bnDigitCount = Math.max(0L, bnDigitCount);
            this.asciiDigitCount = Math.max(0L, asciiDigitCount);
            this.pureBnCount = Math.max(0L, pureBnCount);
            this.mixedCount = Math.max(0L, mixedCount);
            this.avgWordsPerSentence = avgWordsPerSentence > 0f ? avgWordsPerSentence : 0f;
            this.dominantRegister = normalizeRegister(dominantRegister);
            this.preferredTone = normalizeTone(preferredTone);
            this.promotedPhrases = promotedPhrases == null
                    ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(promotedPhrases));
        }

        public static StyleSnapshot empty() {
            return new StyleSnapshot(
                    0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L,
                    0f, "balanced", RamblerBanglaSmartReplyEngine.TONE_POLITE,
                    Collections.emptyList());
        }

        public boolean hasData() {
            return sampleCount > 0L || !promotedPhrases.isEmpty();
        }

        public String registerSummary() {
            if (!hasData()) {
                return "No writing style learned yet";
            }
            String regLabel;
            switch (dominantRegister) {
                case "formal":
                    regLabel = "Formal (আপনি)";
                    break;
                case "casual_tumi":
                    regLabel = "Casual (তুমি)";
                    break;
                case "casual_tui":
                    regLabel = "Casual (তুই)";
                    break;
                default:
                    regLabel = "Balanced";
                    break;
            }
            String punctLabel;
            if (dariCount >= periodCount && dariCount >= bareCount && dariCount > 0L) {
                punctLabel = "Dari (।)";
            } else if (periodCount > dariCount && periodCount >= bareCount) {
                punctLabel = "Period (.)";
            } else if (bareCount > 0L) {
                punctLabel = "Minimal";
            } else {
                punctLabel = "Standard";
            }
            StringBuilder sb = new StringBuilder();
            sb.append(regLabel).append(" • Punctuation: ").append(punctLabel);
            if (avgWordsPerSentence > 0f) {
                sb.append(" • ~").append(String.format(Locale.US, "%.1f", avgWordsPerSentence)).append(" words/sent");
            }
            if (!promotedPhrases.isEmpty()) {
                sb.append(" • ").append(promotedPhrases.size()).append(" phrases");
            }
            return sb.toString();
        }
    }

    private static final class StoreState {
        long sampleCount, formalCount, tumiCount, tuiCount;
        long dariCount, periodCount, bareCount;
        long bnDigitCount, asciiDigitCount, pureBnCount, mixedCount;
        float avgWordsPerSentence;
        long toneShortCount, tonePoliteCount, toneFormalCount;
        String lastAcceptedTone = "";
        final LinkedHashMap<String, PhraseEntry> promoted = new LinkedHashMap<>();
        final LinkedHashMap<String, PhraseEntry> staging = new LinkedHashMap<>();
    }

    private RamblerWritingStyleStore() {}

    static void setExecutorForTesting(Executor executor) {
        executorOverrideForTesting = executor;
    }

    public static StyleSnapshot snapshot(Context ctx) {
        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
            if (prefs == null) return StyleSnapshot.empty();
            return toSnapshot(loadStateLocked(prefs));
        }
    }

    public static void observeTextAsync(Context ctx, EditorInfo editorInfo, String text) {
        if (ctx == null || text == null || text.trim().isEmpty()) return;
        if (!RamblerBanglaAiSettings.readStyleLearningEnabled(ctx)) return;
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)
                || RamblerAtMentionStripRuntime.shouldDisableLearning(editorInfo)) {
            return;
        }
        Context app = ctx.getApplicationContext();
        final Context targetCtx = app != null ? app : ctx;
        final EditorInfo info = editorInfo;
        final String raw = text;
        Executor exec = executorOverrideForTesting;
        if (exec == null) exec = DEFAULT_EXECUTOR;
        try {
            exec.execute(() -> {
                try {
                    observeTextNow(targetCtx, info, raw);
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    public static void observeTextNow(Context ctx, EditorInfo editorInfo, String text) {
        if (ctx == null || text == null) return;
        if (!RamblerBanglaAiSettings.readStyleLearningEnabled(ctx)) return;
        if (RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)
                || RamblerAtMentionStripRuntime.shouldDisableLearning(editorInfo)) {
            return;
        }
        String nfc = Normalizer.normalize(text, Normalizer.Form.NFC).trim();
        if (nfc.isEmpty()) return;

        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
            if (prefs == null) return;

            AnalysisResult analysis = analyzeText(nfc);
            if (!analysis.hasCleanContent) return;

            StoreState state = loadStateLocked(prefs);
            state.sampleCount++;
            state.formalCount += analysis.formalHits;
            state.tumiCount += analysis.tumiHits;
            state.tuiCount += analysis.tuiHits;
            state.dariCount += analysis.dariHits;
            state.periodCount += analysis.periodHits;
            state.bareCount += analysis.bareHits;
            state.bnDigitCount += analysis.bnDigits;
            state.asciiDigitCount += analysis.asciiDigits;
            if (analysis.hasBangla) {
                if (analysis.hasAsciiLatin) state.mixedCount++;
                else state.pureBnCount++;
            }
            for (int wCount : analysis.sentenceWordCounts) {
                if (wCount <= 0) continue;
                if (state.avgWordsPerSentence <= 0f) state.avgWordsPerSentence = wCount;
                else state.avgWordsPerSentence = (1f - EMA_ALPHA) * state.avgWordsPerSentence + EMA_ALPHA * wCount;
            }

            long nowMs = System.currentTimeMillis();
            for (String phrase : analysis.distinctPhrases) {
                recordPhraseObservationLocked(state, phrase, nowMs);
            }
            saveStateLocked(prefs, state);
        }
    }

    public static void recordAcceptedTone(Context ctx, String tone) {
        if (ctx == null) return;
        String norm = normalizeTone(tone);
        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
            if (prefs == null) return;
            StoreState state = loadStateLocked(prefs);
            switch (norm) {
                case RamblerBanglaSmartReplyEngine.TONE_SHORT:
                    state.toneShortCount++;
                    break;
                case RamblerBanglaSmartReplyEngine.TONE_FORMAL:
                    state.toneFormalCount++;
                    break;
                default:
                    state.tonePoliteCount++;
                    break;
            }
            state.lastAcceptedTone = norm;
            saveStateLocked(prefs, state);
        }
    }

    public static boolean removePromotedPhrase(Context ctx, String phrase) {
        if (ctx == null || phrase == null) return false;
        String target = Normalizer.normalize(phrase, Normalizer.Form.NFC).trim();
        if (target.isEmpty()) return false;
        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
            if (prefs == null) return false;
            StoreState state = loadStateLocked(prefs);
            boolean removed = state.promoted.remove(target) != null;
            if (state.staging.remove(target) != null) removed = true;
            if (!removed) return false;
            return saveStateLocked(prefs, state);
        }
    }

    public static void resetAll(Context ctx) {
        if (ctx == null) return;
        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx);
            if (prefs == null) return;
            try {
                prefs.edit().remove(PREF_KEY_STYLE_JSON).commit();
            } catch (Throwable ignored) {}
        }
    }

    private static void recordPhraseObservationLocked(StoreState state, String phrase, long nowMs) {
        PhraseEntry promoted = state.promoted.get(phrase);
        if (promoted != null) {
            state.promoted.remove(phrase);
            state.promoted.put(phrase, new PhraseEntry(phrase, promoted.count + 1, nowMs));
            return;
        }
        PhraseEntry staged = state.staging.get(phrase);
        int nextCount = staged == null ? 1 : staged.count + 1;
        if (nextCount >= PROMOTION_THRESHOLD) {
            state.staging.remove(phrase);
            state.promoted.remove(phrase);
            state.promoted.put(phrase, new PhraseEntry(phrase, nextCount, nowMs));
            evictToCap(state.promoted, MAX_PROMOTED_PHRASES);
        } else {
            state.staging.remove(phrase);
            state.staging.put(phrase, new PhraseEntry(phrase, nextCount, nowMs));
            evictToCap(state.staging, MAX_STAGING_PHRASES);
        }
    }

    private static void evictToCap(LinkedHashMap<String, PhraseEntry> map, int maxEntries) {
        while (map.size() > maxEntries) {
            String oldestKey = null;
            PhraseEntry oldest = null;
            for (Map.Entry<String, PhraseEntry> e : map.entrySet()) {
                PhraseEntry cur = e.getValue();
                if (oldest == null
                        || cur.lastSeenMs < oldest.lastSeenMs
                        || (cur.lastSeenMs == oldest.lastSeenMs && cur.count < oldest.count)) {
                    oldest = cur;
                    oldestKey = e.getKey();
                }
            }
            if (oldestKey == null) break;
            map.remove(oldestKey);
        }
    }

    private static final class AnalysisResult {
        boolean hasCleanContent;
        boolean hasBangla;
        boolean hasAsciiLatin;
        long formalHits, tumiHits, tuiHits;
        long dariHits, periodHits, bareHits;
        long bnDigits, asciiDigits;
        final List<Integer> sentenceWordCounts = new ArrayList<>();
        final LinkedHashSet<String> distinctPhrases = new LinkedHashSet<>();
    }

    private static AnalysisResult analyzeText(String text) {
        AnalysisResult res = new AnalysisResult();
        int n = text.length();

        // Track digits safely without ever storing the digits themselves.
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (GboardRamblerPayloadCodec.isBengaliDigit(c)) res.bnDigits++;
            else if (c >= '0' && c <= '9') res.asciiDigits++;
        }

        // Split into clauses/sentences on major punctuation and analyze tokens.
        int start = 0;
        for (int i = 0; i <= n; i++) {
            boolean end = (i == n);
            char c = end ? 0 : text.charAt(i);
            boolean sentBreak = end || c == '\n' || c == '\r' || c == '\u0964' || c == '\u0965'
                    || c == '?' || c == '!' || (c == '.' && !isEmbeddedDot(text, i));
            if (sentBreak) {
                if (i > start) {
                    String sent = text.substring(start, i).trim();
                    if (!sent.isEmpty() && analyzeSentence(sent, res)) {
                        if (c == '\u0964' || c == '\u0965') {
                            res.dariHits++;
                        } else if (c == '.') {
                            res.periodHits++;
                        } else if (end && c != '?' && c != '!') {
                            res.bareHits++;
                        }
                    }
                }
                start = i + 1;
            }
        }
        return res;
    }

    private static boolean analyzeSentence(String sentence, AnalysisResult res) {
        // Split by whitespace first so URLs/emails/@/# tokens are inspected intact.
        String[] rawTokens = sentence.split("\\s+");
        List<String> clauseWindow = new ArrayList<>();
        boolean clauseHasTumiPronoun = false;
        boolean clauseHasFormalPronoun = false;
        boolean sentenceHasClean = false;
        List<String> pendingFuturePastVerbs = new ArrayList<>();
        int validWordCount = 0;

        for (String raw : rawTokens) {
            if (raw == null || raw.isEmpty()) continue;
            if (isDisallowedRawToken(raw)) {
                flushPhrases(clauseWindow, res.distinctPhrases);
                clauseWindow.clear();
                continue;
            }
            boolean endsClauseComma = hasTrailingClauseBreak(raw);
            String cleaned = stripOuterPunct(raw);
            if (cleaned.isEmpty() || isDisallowedCleanToken(cleaned)) {
                flushPhrases(clauseWindow, res.distinctPhrases);
                clauseWindow.clear();
                continue;
            }

            res.hasCleanContent = true;
            sentenceHasClean = true;
            validWordCount++;
            boolean tokenHasBn = false;
            for (int k = 0; k < cleaned.length(); k++) {
                char ch = cleaned.charAt(k);
                if (GboardRamblerPayloadCodec.isBengaliWordChar(ch)) {
                    res.hasBangla = true;
                    tokenHasBn = true;
                } else if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) {
                    res.hasAsciiLatin = true;
                }
            }

            if (tokenHasBn) {
                if (FORMAL_PRONOUNS.contains(cleaned)) {
                    res.formalHits++;
                    clauseHasFormalPronoun = true;
                } else if (TUMI_PRONOUNS.contains(cleaned)) {
                    res.tumiHits++;
                    clauseHasTumiPronoun = true;
                } else if (TUI_PRONOUNS.contains(cleaned)) {
                    res.tuiHits++;
                } else if (isFormalVerb(cleaned)) {
                    res.formalHits++;
                } else if (isTumiImmediateVerb(cleaned)) {
                    res.tumiHits++;
                } else if (isTuiVerb(cleaned)) {
                    res.tuiHits++;
                } else if (TUMI_FUTURE_OR_PAST_VERBS.contains(cleaned)) {
                    pendingFuturePastVerbs.add(cleaned);
                }
            }

            if (isPhraseEligibleToken(cleaned)) {
                clauseWindow.add(cleaned);
            } else {
                flushPhrases(clauseWindow, res.distinctPhrases);
                clauseWindow.clear();
            }

            if (endsClauseComma) {
                flushPhrases(clauseWindow, res.distinctPhrases);
                clauseWindow.clear();
            }
        }

        flushPhrases(clauseWindow, res.distinctPhrases);
        if (validWordCount > 0) {
            res.sentenceWordCounts.add(validWordCount);
        }
        if (clauseHasTumiPronoun && !clauseHasFormalPronoun && !pendingFuturePastVerbs.isEmpty()) {
            res.tumiHits += pendingFuturePastVerbs.size();
        }
        return sentenceHasClean;
    }

    private static void flushPhrases(List<String> window, Set<String> out) {
        int size = window.size();
        if (size < 2) return;
        for (int i = 0; i < size; i++) {
            for (int len = 2; len <= 3 && i + len <= size; len++) {
                StringBuilder sb = new StringBuilder();
                boolean hasBangla = false;
                boolean allSame = true;
                String first = window.get(i);
                for (int k = 0; k < len; k++) {
                    String tok = window.get(i + k);
                    if (!tok.equals(first)) allSame = false;
                    if (GboardRamblerPayloadCodec.containsBengali(tok)) hasBangla = true;
                    if (k > 0) sb.append(' ');
                    sb.append(tok);
                }
                if (!hasBangla || allSame) continue;
                String phrase = sb.toString();
                if (phrase.length() >= 4 && phrase.length() <= MAX_PHRASE_LENGTH) {
                    out.add(phrase);
                }
            }
        }
    }

    private static boolean isFormalVerb(String w) {
        if (FORMAL_VERBS.contains(w)) return true;
        if (w.length() >= 4 && (w.endsWith("ছেন") || w.endsWith("ছিলেন"))) return true;
        return w.length() >= 4 && w.endsWith("বেন") && !NON_VERB_BEN_WORDS.contains(w);
    }

    private static boolean isTumiImmediateVerb(String w) {
        if (TUMI_IMPERATIVE_OR_PRESENT_VERBS.contains(w)) return true;
        return w.length() >= 4 && (w.endsWith("ছো") || w.endsWith("ছিলে"));
    }

    private static boolean isTuiVerb(String w) {
        if (TUI_VERBS.contains(w)) return true;
        return w.length() >= 4 && (w.endsWith("ছিস") || w.endsWith("ছিলি"));
    }

    private static boolean isEmbeddedDot(String text, int dotIdx) {
        int prev = dotIdx - 1;
        int next = dotIdx + 1;
        if (prev >= 0 && next < text.length()) {
            char cp = text.charAt(prev);
            char cn = text.charAt(next);
            if ((Character.isDigit(cp) && Character.isDigit(cn))
                    || (isAsciiAlphaNum(cp) && isAsciiAlphaNum(cn))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAsciiAlphaNum(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9');
    }

    private static boolean isDisallowedRawToken(String raw) {
        String lower = raw.toLowerCase(Locale.US);
        if (raw.indexOf('@') >= 0 || raw.indexOf('#') >= 0 || raw.indexOf('/') >= 0
                || raw.indexOf('\\') >= 0 || raw.indexOf('=') >= 0) {
            return true;
        }
        if (lower.contains("http://") || lower.contains("https://")
                || lower.contains("www.") || lower.contains("://")) {
            return true;
        }
        return countDigits(raw) >= 3;
    }

    private static boolean isDisallowedCleanToken(String tok) {
        String lower = tok.toLowerCase(Locale.ROOT);
        if (SECRET_KEYWORDS.contains(lower)) return true;
        if (countDigits(tok) >= 3) return true;
        // Reject domain-like tokens (e.g. example.com)
        int dot = tok.indexOf('.');
        if (dot > 0 && dot < tok.length() - 1) return true;
        return false;
    }

    private static boolean isPhraseEligibleToken(String tok) {
        if (tok.length() > 24 || countDigits(tok) > 0) return false;
        for (int i = 0; i < tok.length(); i++) {
            char c = tok.charAt(i);
            if (!GboardRamblerPayloadCodec.isBengaliWordChar(c)
                    && !((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'))
                    && c != '-' && c != '\'') {
                return false;
            }
        }
        return true;
    }

    private static int countDigits(String s) {
        int digits = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= '0' && c <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(c)) {
                digits++;
            }
        }
        return digits;
    }

    private static boolean hasTrailingClauseBreak(String raw) {
        for (int i = raw.length() - 1; i >= 0; i--) {
            char c = raw.charAt(i);
            if (c == ',' || c == ';' || c == ':' || c == '\u2014' || c == '\u2013') return true;
            if (c != '"' && c != '\'' && c != ')' && c != ']' && c != '\u201d' && c != '\u2019') break;
        }
        return false;
    }

    private static String stripOuterPunct(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && isTrimPunct(s.charAt(start))) start++;
        while (end > start && isTrimPunct(s.charAt(end - 1))) end--;
        return start >= end ? "" : s.substring(start, end);
    }

    private static boolean isTrimPunct(char c) {
        return c == '"' || c == '\'' || c == '(' || c == ')' || c == '[' || c == ']'
                || c == '{' || c == '}' || c == ',' || c == ';' || c == ':'
                || c == '.' || c == '?' || c == '!' || c == '\u0964' || c == '\u0965'
                || c == '\u201c' || c == '\u201d' || c == '\u2018' || c == '\u2019'
                || c == '\u2026' || c == '-' || c == '\u2013' || c == '\u2014';
    }

    private static StoreState loadStateLocked(SharedPreferences prefs) {
        StoreState state = new StoreState();
        String raw;
        try {
            raw = prefs.getString(PREF_KEY_STYLE_JSON, "");
        } catch (Throwable ignored) {
            return state;
        }
        if (raw == null || raw.isEmpty()) return state;
        try {
            JSONObject o = new JSONObject(raw);
            state.sampleCount = Math.max(0L, o.optLong("n", 0L));
            state.formalCount = Math.max(0L, o.optLong("f", 0L));
            state.tumiCount = Math.max(0L, o.optLong("tm", 0L));
            state.tuiCount = Math.max(0L, o.optLong("tu", 0L));
            state.dariCount = Math.max(0L, o.optLong("d", 0L));
            state.periodCount = Math.max(0L, o.optLong("p", 0L));
            state.bareCount = Math.max(0L, o.optLong("b", 0L));
            state.bnDigitCount = Math.max(0L, o.optLong("bd", 0L));
            state.asciiDigitCount = Math.max(0L, o.optLong("ad", 0L));
            state.pureBnCount = Math.max(0L, o.optLong("pb", 0L));
            state.mixedCount = Math.max(0L, o.optLong("mx", 0L));
            state.avgWordsPerSentence = (float) Math.max(0.0, o.optDouble("aw", 0.0));
            state.toneShortCount = Math.max(0L, o.optLong("ts", 0L));
            state.tonePoliteCount = Math.max(0L, o.optLong("tp", 0L));
            state.toneFormalCount = Math.max(0L, o.optLong("tf", 0L));
            state.lastAcceptedTone = o.optString("lt", "");
            readPhraseArray(o.optJSONArray("pr"), state.promoted, MAX_PROMOTED_PHRASES);
            readPhraseArray(o.optJSONArray("st"), state.staging, MAX_STAGING_PHRASES);
        } catch (JSONException ignored) {}
        return state;
    }

    private static void readPhraseArray(
            JSONArray arr, LinkedHashMap<String, PhraseEntry> dest, int maxItems) {
        if (arr == null) return;
        for (int i = 0; i < arr.length() && dest.size() < maxItems; i++) {
            JSONObject item = arr.optJSONObject(i);
            if (item == null) continue;
            String phrase = Normalizer.normalize(item.optString("p", ""), Normalizer.Form.NFC).trim();
            if (phrase.isEmpty() || phrase.length() > MAX_PHRASE_LENGTH) continue;
            int count = Math.max(1, item.optInt("c", 1));
            long lastSeen = Math.max(0L, item.optLong("t", 0L));
            dest.put(phrase, new PhraseEntry(phrase, count, lastSeen));
        }
    }

    private static boolean saveStateLocked(SharedPreferences prefs, StoreState state) {
        evictToCap(state.staging, MAX_STAGING_PHRASES);
        evictToCap(state.promoted, MAX_PROMOTED_PHRASES);
        String encoded = encodeStateJson(state);
        while (encoded.getBytes(StandardCharsets.UTF_8).length > MAX_PERSISTED_BYTES) {
            if (!state.staging.isEmpty()) {
                evictOldestOne(state.staging);
            } else if (!state.promoted.isEmpty()) {
                evictOldestOne(state.promoted);
            } else {
                break;
            }
            encoded = encodeStateJson(state);
        }
        try {
            return prefs.edit().putString(PREF_KEY_STYLE_JSON, encoded).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void evictOldestOne(LinkedHashMap<String, PhraseEntry> map) {
        String oldestKey = null;
        PhraseEntry oldest = null;
        for (Map.Entry<String, PhraseEntry> e : map.entrySet()) {
            PhraseEntry cur = e.getValue();
            if (oldest == null
                    || cur.lastSeenMs < oldest.lastSeenMs
                    || (cur.lastSeenMs == oldest.lastSeenMs && cur.count < oldest.count)) {
                oldest = cur;
                oldestKey = e.getKey();
            }
        }
        if (oldestKey != null) map.remove(oldestKey);
    }

    private static String encodeStateJson(StoreState state) {
        JSONObject o = new JSONObject();
        try {
            o.put("v", SCHEMA_VERSION);
            o.put("n", state.sampleCount);
            o.put("f", state.formalCount);
            o.put("tm", state.tumiCount);
            o.put("tu", state.tuiCount);
            o.put("d", state.dariCount);
            o.put("p", state.periodCount);
            o.put("b", state.bareCount);
            o.put("bd", state.bnDigitCount);
            o.put("ad", state.asciiDigitCount);
            o.put("pb", state.pureBnCount);
            o.put("mx", state.mixedCount);
            o.put("aw", Math.round(state.avgWordsPerSentence * 100.0f) / 100.0);
            o.put("ts", state.toneShortCount);
            o.put("tp", state.tonePoliteCount);
            o.put("tf", state.toneFormalCount);
            o.put("lt", state.lastAcceptedTone == null ? "" : state.lastAcceptedTone);
            o.put("pr", encodePhraseArray(state.promoted));
            o.put("st", encodePhraseArray(state.staging));
        } catch (JSONException ignored) {}
        return o.toString();
    }

    private static JSONArray encodePhraseArray(Map<String, PhraseEntry> map) {
        JSONArray arr = new JSONArray();
        for (PhraseEntry e : map.values()) {
            try {
                JSONObject item = new JSONObject();
                item.put("p", e.phrase);
                item.put("c", e.count);
                item.put("t", e.lastSeenMs);
                arr.put(item);
            } catch (JSONException ignored) {}
        }
        return arr;
    }

    private static StyleSnapshot toSnapshot(StoreState state) {
        String dominantRegister = computeDominantRegister(
                state.formalCount, state.tumiCount, state.tuiCount);
        String preferredTone = computePreferredTone(state, dominantRegister);

        ArrayList<PhraseEntry> promotedList = new ArrayList<>(state.promoted.values());
        Collections.sort(promotedList, new Comparator<PhraseEntry>() {
            @Override
            public int compare(PhraseEntry a, PhraseEntry b) {
                int cmp = Integer.compare(b.count, a.count);
                if (cmp != 0) return cmp;
                return Long.compare(b.lastSeenMs, a.lastSeenMs);
            }
        });

        return new StyleSnapshot(
                state.sampleCount,
                state.formalCount,
                state.tumiCount,
                state.tuiCount,
                state.dariCount,
                state.periodCount,
                state.bareCount,
                state.bnDigitCount,
                state.asciiDigitCount,
                state.pureBnCount,
                state.mixedCount,
                state.avgWordsPerSentence,
                dominantRegister,
                preferredTone,
                promotedList);
    }

    private static String computeDominantRegister(long formal, long tumi, long tui) {
        long total = formal + tumi + tui;
        if (total == 0L) return "balanced";
        if (formal > tumi && formal > tui && formal * 2L >= total) return "formal";
        if (tumi > formal && tumi > tui && tumi * 2L >= total) return "casual_tumi";
        if (tui > formal && tui > tumi && tui * 2L >= total) return "casual_tui";
        return "balanced";
    }

    private static String computePreferredTone(StoreState state, String dominantRegister) {
        long max = Math.max(state.toneShortCount,
                Math.max(state.tonePoliteCount, state.toneFormalCount));
        if (max <= 0L) {
            return "formal".equals(dominantRegister)
                    ? RamblerBanglaSmartReplyEngine.TONE_FORMAL
                    : RamblerBanglaSmartReplyEngine.TONE_POLITE;
        }
        if (state.toneShortCount == max
                && state.toneShortCount > state.tonePoliteCount
                && state.toneShortCount > state.toneFormalCount) {
            return RamblerBanglaSmartReplyEngine.TONE_SHORT;
        }
        if (state.toneFormalCount == max
                && state.toneFormalCount > state.toneShortCount
                && state.toneFormalCount > state.tonePoliteCount) {
            return RamblerBanglaSmartReplyEngine.TONE_FORMAL;
        }
        if (state.tonePoliteCount == max
                && state.tonePoliteCount > state.toneShortCount
                && state.tonePoliteCount > state.toneFormalCount) {
            return RamblerBanglaSmartReplyEngine.TONE_POLITE;
        }
        if (!state.lastAcceptedTone.isEmpty()) {
            return normalizeTone(state.lastAcceptedTone);
        }
        return RamblerBanglaSmartReplyEngine.TONE_POLITE;
    }

    private static String normalizeRegister(String reg) {
        if ("formal".equals(reg) || "casual_tumi".equals(reg) || "casual_tui".equals(reg)) {
            return reg;
        }
        return "balanced";
    }

    private static String normalizeTone(String tone) {
        if (tone == null) return RamblerBanglaSmartReplyEngine.TONE_POLITE;
        String clean = tone.trim().toLowerCase(Locale.US);
        if (RamblerBanglaSmartReplyEngine.TONE_SHORT.equals(clean)) {
            return RamblerBanglaSmartReplyEngine.TONE_SHORT;
        }
        if (RamblerBanglaSmartReplyEngine.TONE_FORMAL.equals(clean)) {
            return RamblerBanglaSmartReplyEngine.TONE_FORMAL;
        }
        return RamblerBanglaSmartReplyEngine.TONE_POLITE;
    }

    private static Set<String> unmodifiableSet(String... items) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(items)));
    }

    private static ThreadPoolExecutor createBoundedExecutor() {
        ThreadPoolExecutor exec = new ThreadPoolExecutor(
                1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(16),
                r -> {
                    Thread t = new Thread(r, "rambler-bn-style-" + WORKER_SEQ.getAndIncrement());
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.DiscardOldestPolicy());
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }
}
