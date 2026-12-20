/*
 * CE-only, privacy-first personal Bangla writing style store (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec;
import org.json.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/** Learns personal Bangla writing register, punctuation, digit script, rhythm & 3-hit phrases in CE storage. */
public final class RamblerWritingStyleStore {
    public static final int MAX_PROMOTED_PHRASES = 40, MAX_STAGING_PHRASES = 80, PROMOTION_THRESHOLD = 3, MAX_PHRASE_LENGTH = 48, MAX_PERSISTED_BYTES = 16_384;
    static final String PREF_KEY_STYLE_JSON = "pref_rambler_bangla_ai_writing_style_v1";
    private static final float EMA_ALPHA = 0.2f;
    private static final int SCHEMA_VERSION = 1;
    private static final Object STORE_LOCK = new Object();
    private static final AtomicInteger WORKER_SEQ = new AtomicInteger(1);
    private static final ThreadPoolExecutor DEFAULT_EXECUTOR = createBoundedExecutor();
    private static volatile Executor executorOverrideForTesting;
    private static volatile String cachedRawJson;
    private static volatile StyleSnapshot cachedSnapshot;
    private static StoreState cachedStoreState;

    private static final Pattern FOUR_PLUS_DIGITS_PATTERN = Pattern.compile("[0-9\\u09E6-\\u09EF]{4,}"),
            CARD_LIKE_RUN_PATTERN = Pattern.compile("(?<![0-9\\u09E6-\\u09EF])(?:[0-9\\u09E6-\\u09EF][ -]?){13,19}(?![0-9\\u09E6-\\u09EF])");
    private static final Set<String> FORMAL_PRONOUNS = RamblerBanglaAiSettings.wordSet("আপনি আপনার আপনাকে আপনারা আপনাদের আপনিও আপনিই আপনারও আপনাকেও উনি উনার উনাকে উনারা উনাদের তিনি তাঁর তাঁকে তাঁরা তাঁদের স্যার ম্যাডাম জনাব"),
            FORMAL_VERBS = RamblerBanglaAiSettings.wordSet("করুন করছেন করেছেন করবেন করলেন করছিলেন করেছিলেন দিন দিচ্ছেন দিয়েছেন দেবেন দিবেন দিলেন বলুন বলছেন বলেছেন বলবেন বললেন বলছিলেন যান যাচ্ছেন গিয়েছেন যাবেন গেলেন আসুন আসছেন এসেছেন আসবেন আসলেন এলেন দেখুন দেখছেন দেখেছেন দেখবেন দেখলেন জানুন জানেন জানছেন জানাবেন জানান জানালেন পারুন পারেন পারছেন পারবেন পারলেন থাকুন থাকেন থাকছেন থাকবেন থাকলেন শুনুন শুনছেন শুনেছেন শুনবেন শুনলেন নিন নিচ্ছেন নিয়েছেন নেবেন নিবেন নিলেন লিখুন লিখছেন লিখেছেন লিখবেন লিখলেন পাঠান পাঠাচ্ছেন পাঠিয়েছেন পাঠাবেন পাঠালেন রাখুন রাখছেন রেখেছেন রাখবেন রাখলেন আছেন ছিলেন হন হচ্ছেন হয়েছেন হবেন হলেন খান খাচ্ছেন খেয়েছেন খাবেন খেলেন পড়ুন পড়ছেন পড়েছেন পড়বেন পড়লেন বসুন বসছেন বসেছেন বসবেন বসলেন চলুন চলেন বুঝুন বোঝেন বুঝবেন শিখুন ভাবুন খুলুন ধরুন নামুন উঠুন ফিরুন"),
            TUMI_PRONOUNS = RamblerBanglaAiSettings.wordSet("তুমি তোমার তোমাকে তোমায় তোমরা তোমাদের তুমিও তুমিই তোমারও তোমাকেও"),
            TUMI_IMPERATIVE_OR_PRESENT_VERBS = RamblerBanglaAiSettings.wordSet("করো করছো করছ করেছো করেছ করছিলে করেছিলে দাও দিচ্ছো দিচ্ছ দিয়েছো দিয়েছ বলো বলছো বলছ বলেছো বলেছ বলছিলে যাও যাচ্ছো যাচ্ছ গিয়েছো গিয়েছ আসো আসছো আসছ এসেছো এসেছ দেখো দেখছো দেখছ দেখেছো দেখেছ জানো জানছো জানছ পারো পারছো পারছ থাকো থাকছো থাকছ শোনো শুনছো শুনছ নাও নিচ্ছো নিচ্ছ নিয়েছো নিয়েছ লেখো লিখছো লিখছ লিখেছো লিখেছ পাঠাও পাঠাচ্ছো পাঠাচ্ছ পাঠিয়েছো পাঠিয়েছ রাখো রাখছো রাখছ রেখেছো রেখেছ আছো ছিলে হও খাও খাচ্ছো খাচ্ছ খেয়েছো খেয়েছ পড়ো পড়ছো পড়ছ পড়েছো পড়েছ বসো চলো জানাও বোঝো শেখো ভাবো খোলো ধরো ফিরো"),
            TUMI_FUTURE_OR_PAST_VERBS = RamblerBanglaAiSettings.wordSet("করবে করলে দেবে দিবে দিলে বলবে বললে যাবে গেলে আসবে আসলে এলে দেখবে দেখলে জানবে পারবে পারলে থাকবে থাকলে শুনবে নেবে নিবে নিলে লিখবে লিখলে পাঠাবে পাঠালে রাখবে রাখলে হবে খাবে পড়বে বসবে জানাবে"),
            TUI_PRONOUNS = RamblerBanglaAiSettings.wordSet("তুই তোর তোকে তোরা তোদের তুইও তুইই তোরও তোকেও"),
            TUI_VERBS = RamblerBanglaAiSettings.wordSet("করিস করছিস করেছিস করবি করলি দিস দিচ্ছিস দিয়েছিস দিবি দিলি বলিস বলছিস বলেছিস বলবি বললি যাস যাচ্ছিস গিয়েছিস যাবি গেলি আসিস আসছিস এসেছিস আসবি এলি দেখিস দেখছিস দেখেছিস দেখবি দেখলি জানিস পারিস পারবি থাকিস থাকবি শুনিস শুনছিস নিস নিবি নিলি লিখিস লিখবি পাঠাস পাঠাবি রাখিস রাখবি আছিস ছিলি হস হবি খাস খাবি পড়িস পড়বি বসিস চলিস ভাবিস খুলিস ধরিস"),
            SECRET_KEYWORDS = RamblerBanglaAiSettings.wordSet("otp pin password passwd pwd passcode cvv cvc secret token bearer mpin tpin verification verify ওটিপি পিন পাসওয়ার্ড গোপন সিক্রেট"),
            NON_VERB_BEN_WORDS = RamblerBanglaAiSettings.wordSet("ওভেন সেভেন ইলেভেন হ্যাভেন ড্রাইভেন হোসেন মোহসেন");

    /** Frequent n-gram phrase promoted from repeated user observations. */
    public static final class PhraseEntry {
        public final String phrase; public final int count; public final long lastSeenMs;
        public PhraseEntry(String phrase, int count, long lastSeenMs) { this.phrase = phrase == null ? "" : phrase; this.count = Math.max(0, count); this.lastSeenMs = Math.max(0L, lastSeenMs); }
    }

    /** Immutable snapshot of the user's learned Bangla writing style. */
    public static final class StyleSnapshot {
        public final long sampleCount, formalCount, tumiCount, tuiCount, dariCount, periodCount, bareCount, bnDigitCount, asciiDigitCount, pureBnCount, mixedCount;
        public final float avgWordsPerSentence; public final String dominantRegister, preferredTone; public final List<PhraseEntry> promotedPhrases;

        public StyleSnapshot(long sampleCount, long formalCount, long tumiCount, long tuiCount, long dariCount, long periodCount, long bareCount,
                long bnDigitCount, long asciiDigitCount, long pureBnCount, long mixedCount, float avgWordsPerSentence, String dominantRegister, String preferredTone, List<PhraseEntry> promotedPhrases) {
            this.sampleCount = Math.max(0L, sampleCount); this.formalCount = Math.max(0L, formalCount); this.tumiCount = Math.max(0L, tumiCount); this.tuiCount = Math.max(0L, tuiCount);
            this.dariCount = Math.max(0L, dariCount); this.periodCount = Math.max(0L, periodCount); this.bareCount = Math.max(0L, bareCount);
            this.bnDigitCount = Math.max(0L, bnDigitCount); this.asciiDigitCount = Math.max(0L, asciiDigitCount);
            this.pureBnCount = Math.max(0L, pureBnCount); this.mixedCount = Math.max(0L, mixedCount); this.avgWordsPerSentence = avgWordsPerSentence > 0f ? avgWordsPerSentence : 0f;
            this.dominantRegister = normalizeRegister(dominantRegister); this.preferredTone = normalizeTone(preferredTone);
            this.promotedPhrases = promotedPhrases == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(promotedPhrases));
        }
        public static StyleSnapshot empty() { return new StyleSnapshot(0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0f, "balanced", RamblerBanglaSmartReplyEngine.TONE_POLITE, Collections.emptyList()); }
        public boolean hasData() { return sampleCount > 0L || !promotedPhrases.isEmpty(); }
        public String registerSummary() {
            if (!hasData()) return "No writing style learned yet";
            String reg = switch (dominantRegister) { case "formal" -> "Formal (আপনি)"; case "casual_tumi" -> "Casual (তুমি)"; case "casual_tui" -> "Casual (তুই)"; default -> "Balanced"; };
            String punct = (dariCount >= periodCount && dariCount >= bareCount && dariCount > 0L) ? "Dari (।)" : (periodCount > dariCount && periodCount >= bareCount) ? "Period (.)" : (bareCount > 0L ? "Minimal" : "Standard");
            StringBuilder sb = new StringBuilder(reg).append(" • Punctuation: ").append(punct);
            if (avgWordsPerSentence > 0f) sb.append(" • ~").append(String.format(Locale.US, "%.1f", avgWordsPerSentence)).append(" words/sent");
            if (!promotedPhrases.isEmpty()) sb.append(" • ").append(promotedPhrases.size()).append(" phrases");
            return sb.toString();
        }
    }

    private static final class StoreState {
        long sampleCount, formalCount, tumiCount, tuiCount, dariCount, periodCount, bareCount, bnDigitCount, asciiDigitCount, pureBnCount, mixedCount, toneShortCount, tonePoliteCount, toneFormalCount;
        float avgWordsPerSentence; String lastAcceptedTone = "";
        final LinkedHashMap<String, PhraseEntry> promoted = new LinkedHashMap<>(), staging = new LinkedHashMap<>();
        StoreState() {}
        StoreState(StoreState s) {
            sampleCount = s.sampleCount; formalCount = s.formalCount; tumiCount = s.tumiCount; tuiCount = s.tuiCount; dariCount = s.dariCount; periodCount = s.periodCount; bareCount = s.bareCount;
            bnDigitCount = s.bnDigitCount; asciiDigitCount = s.asciiDigitCount; pureBnCount = s.pureBnCount; mixedCount = s.mixedCount; avgWordsPerSentence = s.avgWordsPerSentence;
            toneShortCount = s.toneShortCount; tonePoliteCount = s.tonePoliteCount; toneFormalCount = s.toneFormalCount; lastAcceptedTone = s.lastAcceptedTone;
            promoted.putAll(s.promoted); staging.putAll(s.staging);
        }
    }

    private RamblerWritingStyleStore() {}
    static void setExecutorForTesting(Executor executor) { executorOverrideForTesting = executor; }
    static void invalidateCacheForTesting() { synchronized (STORE_LOCK) { invalidateCacheLocked(); } }
    private static void invalidateCacheLocked() { cachedRawJson = null; cachedSnapshot = null; cachedStoreState = null; }
    private static String readRawJson(SharedPreferences prefs) { if (prefs == null) return ""; try { String r = prefs.getString(PREF_KEY_STYLE_JSON, ""); return r == null ? "" : r; } catch (Throwable ig) { return ""; } }

    public static StyleSnapshot snapshot(Context ctx) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); String raw = readRawJson(prefs);
        if (raw.isEmpty()) return StyleSnapshot.empty();
        StyleSnapshot c = cachedSnapshot; if (c != null && raw.equals(cachedRawJson)) return c;
        synchronized (STORE_LOCK) {
            raw = readRawJson(prefs); if (raw.isEmpty()) { invalidateCacheLocked(); return StyleSnapshot.empty(); }
            if (cachedSnapshot != null && raw.equals(cachedRawJson)) return cachedSnapshot;
            StoreState st = loadStateFromRawLocked(raw); StyleSnapshot snap = toSnapshot(st);
            cachedRawJson = raw; cachedStoreState = st; cachedSnapshot = snap; return snap;
        }
    }

    private static boolean isLearningBlocked(Context ctx, EditorInfo editorInfo, boolean requireEditor) {
        if (ctx == null || !RamblerBanglaAiSettings.readStyleLearningEnabled(ctx)) return true;
        if (requireEditor) return RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo) || RamblerAtMentionStripRuntime.shouldDisableLearning(editorInfo);
        if (RamblerTextPipeline.isManualIncognitoActive()) return true;
        if (ctx instanceof InputMethodService ims) { EditorInfo live = ims.getCurrentInputEditorInfo(); return live != null && (RamblerTextPipeline.isSensitiveOrIncognitoField(live) || RamblerAtMentionStripRuntime.shouldDisableLearning(live)); }
        return false;
    }

    public static void observeTextAsync(Context ctx, EditorInfo ei, String text) {
        if (text == null || text.trim().isEmpty() || isLearningBlocked(ctx, ei, true)) return;
        Context target = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        Executor exec = executorOverrideForTesting != null ? executorOverrideForTesting : DEFAULT_EXECUTOR;
        try { exec.execute(() -> { try { observeTextNow(target, ei, text); } catch (Throwable ignored) {} }); } catch (Throwable ignored) {}
    }

    public static void observeTextNow(Context ctx, EditorInfo editorInfo, String text) {
        if (text == null || isLearningBlocked(ctx, editorInfo, true)) return;
        String nfc = Normalizer.normalize(text, Normalizer.Form.NFC).trim(); if (nfc.isEmpty()) return;
        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); if (prefs == null) return;
            AnalysisResult res = analyzeText(nfc); if (!res.hasCleanContent) return;
            StoreState st = loadStateLocked(prefs);
            st.sampleCount++; st.formalCount += res.formalHits; st.tumiCount += res.tumiHits; st.tuiCount += res.tuiHits;
            st.dariCount += res.dariHits; st.periodCount += res.periodHits; st.bareCount += res.bareHits; st.bnDigitCount += res.bnDigits; st.asciiDigitCount += res.asciiDigits;
            if (res.hasBangla) { if (res.hasAsciiLatin) st.mixedCount++; else st.pureBnCount++; }
            for (int w : res.sentenceWordCounts) if (w > 0) st.avgWordsPerSentence = st.avgWordsPerSentence <= 0f ? w : (1f - EMA_ALPHA) * st.avgWordsPerSentence + EMA_ALPHA * w;
            long now = System.currentTimeMillis(); for (String p : res.distinctPhrases) recordPhraseObservationLocked(st, p, now);
            saveStateLocked(prefs, st, false);
        }
    }

    public static void recordAcceptedTone(Context ctx, String tone) { if (!isLearningBlocked(ctx, null, false)) recordAcceptedToneInternal(ctx, tone); }
    public static void recordAcceptedTone(Context ctx, EditorInfo ei, String tone) { if (!isLearningBlocked(ctx, ei, true)) recordAcceptedToneInternal(ctx, tone); }
    private static void recordAcceptedToneInternal(Context ctx, String tone) {
        String norm = normalizeTone(tone);
        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); if (prefs == null) return;
            StoreState st = loadStateLocked(prefs);
            if (RamblerBanglaSmartReplyEngine.TONE_SHORT.equals(norm)) st.toneShortCount++;
            else if (RamblerBanglaSmartReplyEngine.TONE_FORMAL.equals(norm)) st.toneFormalCount++; else st.tonePoliteCount++;
            st.lastAcceptedTone = norm; saveStateLocked(prefs, st, false);
        }
    }

    public static boolean removePromotedPhrase(Context ctx, String phrase) {
        if (ctx == null || phrase == null) return false;
        String target = Normalizer.normalize(phrase, Normalizer.Form.NFC).trim(); if (target.isEmpty()) return false;
        synchronized (STORE_LOCK) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); if (prefs == null) return false;
            StoreState st = loadStateLocked(prefs); boolean removed = st.promoted.remove(target) != null;
            if (st.staging.remove(target) != null) removed = true;
            return removed && saveStateLocked(prefs, st, true);
        }
    }

    public static void resetAll(Context ctx) {
        if (ctx == null) return;
        synchronized (STORE_LOCK) { invalidateCacheLocked(); SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(ctx); if (prefs != null) try { prefs.edit().remove(PREF_KEY_STYLE_JSON).commit(); } catch (Throwable ignored) {} }
    }

    private static void recordPhraseObservationLocked(StoreState st, String phrase, long nowMs) {
        PhraseEntry p = st.promoted.get(phrase);
        if (p != null) { st.promoted.remove(phrase); st.promoted.put(phrase, new PhraseEntry(phrase, p.count + 1, nowMs)); return; }
        PhraseEntry s = st.staging.get(phrase); int next = s == null ? 1 : s.count + 1; st.staging.remove(phrase);
        if (next >= PROMOTION_THRESHOLD) { st.promoted.remove(phrase); st.promoted.put(phrase, new PhraseEntry(phrase, next, nowMs)); evictToCap(st.promoted, MAX_PROMOTED_PHRASES); }
        else { st.staging.put(phrase, new PhraseEntry(phrase, next, nowMs)); evictToCap(st.staging, MAX_STAGING_PHRASES); }
    }
    private static void evictToCap(LinkedHashMap<String, PhraseEntry> map, int max) { while (map.size() > max && evictOldestOne(map)) {} }

    private static final class AnalysisResult {
        boolean hasCleanContent, hasBangla, hasAsciiLatin; long formalHits, tumiHits, tuiHits, dariHits, periodHits, bareHits, bnDigits, asciiDigits;
        final List<Integer> sentenceWordCounts = new ArrayList<>(); final LinkedHashSet<String> distinctPhrases = new LinkedHashSet<>();
    }

    private static AnalysisResult analyzeText(String text) {
        AnalysisResult res = new AnalysisResult(); int n = text.length();
        for (int i = 0; i < n; i++) { char c = text.charAt(i); if (GboardRamblerPayloadCodec.isBengaliDigit(c)) res.bnDigits++; else if (c >= '0' && c <= '9') res.asciiDigits++; }
        for (int start = 0, i = 0; i <= n; i++) {
            boolean end = (i == n); char c = end ? 0 : text.charAt(i);
            if (end || c == '\n' || c == '\r' || c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || (c == '.' && !RamblerBanglaAiSettings.isEmbeddedDot(text, i))) {
                if (i > start) {
                    String sent = text.substring(start, i).trim();
                    if (!sent.isEmpty() && analyzeSentence(sent, res)) {
                        if (c == '\u0964' || c == '\u0965') res.dariHits++; else if (c == '.') res.periodHits++; else if (end && c != '?' && c != '!') res.bareHits++;
                    }
                }
                start = i + 1;
            }
        }
        return res;
    }

    private static boolean analyzeSentence(String sentence, AnalysisResult res) {
        boolean skipPhrases = sentenceContainsSecretOrPii(sentence), clauseTumi = false, clauseFormal = false, hasClean = false;
        List<String> window = new ArrayList<>(); int pendingTumi = 0, validWords = 0;
        for (String raw : sentence.split("\\s+")) {
            if (raw == null || raw.isEmpty()) continue;
            boolean disallowed = isDisallowedRawToken(raw), endsComma = hasTrailingClauseBreak(raw);
            String cleaned = disallowed ? "" : RamblerBanglaAiSettings.stripOuterPunct(raw, true);
            if (disallowed || cleaned.isEmpty() || isDisallowedCleanToken(cleaned)) { if (!skipPhrases) flushPhrases(window, res.distinctPhrases); window.clear(); continue; }
            res.hasCleanContent = hasClean = true; validWords++; boolean tokenBn = false;
            for (int k = 0; k < cleaned.length(); k++) { char ch = cleaned.charAt(k); if (GboardRamblerPayloadCodec.isBengaliWordChar(ch)) res.hasBangla = tokenBn = true; else if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z')) res.hasAsciiLatin = true; }
            if (tokenBn) {
                int len = cleaned.length();
                if (FORMAL_PRONOUNS.contains(cleaned)) { res.formalHits++; clauseFormal = true; }
                else if (TUMI_PRONOUNS.contains(cleaned)) { res.tumiHits++; clauseTumi = true; }
                else if (TUI_PRONOUNS.contains(cleaned)) res.tuiHits++;
                else if (FORMAL_VERBS.contains(cleaned) || (len >= 4 && (cleaned.endsWith("ছেন") || cleaned.endsWith("ছিলেন") || (cleaned.endsWith("বেন") && !NON_VERB_BEN_WORDS.contains(cleaned))))) res.formalHits++;
                else if (TUMI_IMPERATIVE_OR_PRESENT_VERBS.contains(cleaned) || (len >= 4 && (cleaned.endsWith("ছো") || cleaned.endsWith("ছিলে")))) res.tumiHits++;
                else if (TUI_VERBS.contains(cleaned) || (len >= 4 && (cleaned.endsWith("ছিস") || cleaned.endsWith("ছিলি")))) res.tuiHits++;
                else if (TUMI_FUTURE_OR_PAST_VERBS.contains(cleaned)) pendingTumi++;
            }
            if (!skipPhrases && isPhraseEligibleToken(cleaned)) window.add(cleaned); else { if (!skipPhrases) flushPhrases(window, res.distinctPhrases); window.clear(); continue; }
            if (endsComma) { if (!skipPhrases) flushPhrases(window, res.distinctPhrases); window.clear(); }
        }
        if (!skipPhrases) flushPhrases(window, res.distinctPhrases);
        if (validWords > 0) res.sentenceWordCounts.add(validWords);
        if (clauseTumi && !clauseFormal) res.tumiHits += pendingTumi;
        return hasClean;
    }

    private static boolean sentenceContainsSecretOrPii(String s) {
        if (s == null || s.isEmpty() || FOUR_PLUS_DIGITS_PATTERN.matcher(s).find() || CARD_LIKE_RUN_PATTERN.matcher(s).find() || matchesAnyPiiRegex(s)) return s != null && !s.isEmpty();
        for (String p : s.split("\\s+")) if (p != null && !p.isEmpty() && containsSecretKeywordToken(RamblerBanglaAiSettings.stripOuterPunct(p, true))) return true;
        return false;
    }
    private static boolean containsSecretKeywordToken(String tok) {
        if (tok == null || tok.isEmpty()) return false; String lower = tok.toLowerCase(Locale.ROOT);
        if (SECRET_KEYWORDS.contains(lower)) return true;
        String[] parts = lower.split("[:=_\\-/\\\\]+");
        if (parts.length > 1) for (String sub : parts) if (!sub.isEmpty() && SECRET_KEYWORDS.contains(sub)) return true;
        return false;
    }
    private static void flushPhrases(List<String> window, Set<String> out) {
        for (int i = 0, sz = window.size(); i < sz; i++) {
            String first = window.get(i);
            for (int len = 2; len <= 3 && i + len <= sz; len++) {
                StringBuilder sb = new StringBuilder(); boolean hasBn = false, allSame = true;
                for (int k = 0; k < len; k++) { String tok = window.get(i + k); if (!tok.equals(first)) allSame = false; if (GboardRamblerPayloadCodec.containsBengali(tok)) hasBn = true; if (k > 0) sb.append(' '); sb.append(tok); }
                String phrase = sb.toString();
                if (hasBn && !allSame && phrase.length() >= 4 && phrase.length() <= MAX_PHRASE_LENGTH && isSafePersistedPhrase(phrase)) out.add(phrase);
            }
        }
    }
    private static boolean matchesAnyPiiRegex(String s) {
        return RamblerBanglaAiSettings.EMAIL_PATTERN.matcher(s).find() || RamblerBanglaAiSettings.URL_SCHEME_PATTERN.matcher(s).find() || RamblerBanglaAiSettings.SECRET_TOKEN_PATTERN.matcher(s).find();
    }
    private static boolean isDisallowedRawToken(String raw) {
        for (int i = 0; i < raw.length(); i++) { char c = raw.charAt(i); if (c == '@' || c == '#' || c == '/' || c == '\\' || c == '=') return true; }
        String lower = raw.toLowerCase(Locale.US);
        return lower.contains("http://") || lower.contains("https://") || lower.contains("www.") || lower.contains("://") || matchesAnyPiiRegex(raw) || countDigits(raw) >= 3;
    }
    private static boolean isDisallowedCleanToken(String tok) { int dot = tok.indexOf('.'); return containsSecretKeywordToken(tok) || countDigits(tok) >= 3 || matchesAnyPiiRegex(tok) || (dot > 0 && dot < tok.length() - 1); }
    private static boolean isPhraseEligibleToken(String tok) {
        if (tok.length() > 24 || countDigits(tok) > 0 || containsSecretKeywordToken(tok)) return false;
        for (int i = 0; i < tok.length(); i++) { char c = tok.charAt(i); if (!GboardRamblerPayloadCodec.isBengaliWordChar(c) && !((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) && c != '-' && c != '\'') return false; }
        return true;
    }
    private static boolean isSafePersistedPhrase(String phrase) {
        if (phrase == null || phrase.isEmpty() || countDigits(phrase) > 0 || matchesAnyPiiRegex(phrase)) return false;
        String[] tokens = phrase.split("\\s+"); if (tokens.length < 2) return false;
        for (String t : tokens) if (t.isEmpty() || isDisallowedRawToken(t) || isDisallowedCleanToken(t) || !isPhraseEligibleToken(t)) return false;
        return true;
    }
    private static int countDigits(String s) { int d = 0; for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if ((c >= '0' && c <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(c)) d++; } return d; }
    private static boolean hasTrailingClauseBreak(String raw) {
        for (int i = raw.length() - 1; i >= 0; i--) { char c = raw.charAt(i); if (c == ',' || c == ';' || c == ':' || c == '\u2014' || c == '\u2013') return true; if (c != '"' && c != '\'' && c != ')' && c != ']' && c != '\u201d' && c != '\u2019') break; }
        return false;
    }

    private static StoreState loadStateLocked(SharedPreferences prefs) {
        String raw = readRawJson(prefs); if (raw.isEmpty()) { invalidateCacheLocked(); return new StoreState(); }
        return (cachedStoreState != null && raw.equals(cachedRawJson)) ? new StoreState(cachedStoreState) : loadStateFromRawLocked(raw);
    }
    private static StoreState loadStateFromRawLocked(String raw) {
        StoreState s = new StoreState(); if (raw == null || raw.isEmpty()) return s;
        try {
            JSONObject o = new JSONObject(raw);
            s.sampleCount = Math.max(0L, o.optLong("n", 0L)); s.formalCount = Math.max(0L, o.optLong("f", 0L)); s.tumiCount = Math.max(0L, o.optLong("tm", 0L));
            s.tuiCount = Math.max(0L, o.optLong("tu", 0L)); s.dariCount = Math.max(0L, o.optLong("d", 0L)); s.periodCount = Math.max(0L, o.optLong("p", 0L));
            s.bareCount = Math.max(0L, o.optLong("b", 0L)); s.bnDigitCount = Math.max(0L, o.optLong("bd", 0L)); s.asciiDigitCount = Math.max(0L, o.optLong("ad", 0L));
            s.pureBnCount = Math.max(0L, o.optLong("pb", 0L)); s.mixedCount = Math.max(0L, o.optLong("mx", 0L)); s.avgWordsPerSentence = (float) Math.max(0.0, o.optDouble("aw", 0.0));
            s.toneShortCount = Math.max(0L, o.optLong("ts", 0L)); s.tonePoliteCount = Math.max(0L, o.optLong("tp", 0L)); s.toneFormalCount = Math.max(0L, o.optLong("tf", 0L));
            s.lastAcceptedTone = o.optString("lt", "");
            readPhraseArray(o.optJSONArray("pr"), s.promoted, MAX_PROMOTED_PHRASES); readPhraseArray(o.optJSONArray("st"), s.staging, MAX_STAGING_PHRASES);
        } catch (JSONException ignored) {}
        return s;
    }
    private static void readPhraseArray(JSONArray arr, LinkedHashMap<String, PhraseEntry> dest, int max) {
        if (arr == null) return;
        for (int i = 0; i < arr.length() && dest.size() < max; i++) {
            JSONObject item = arr.optJSONObject(i); if (item == null) continue;
            String p = Normalizer.normalize(item.optString("p", ""), Normalizer.Form.NFC).trim();
            if (!p.isEmpty() && p.length() <= MAX_PHRASE_LENGTH && isSafePersistedPhrase(p)) dest.put(p, new PhraseEntry(p, Math.max(1, item.optInt("c", 1)), Math.max(0L, item.optLong("t", 0L))));
        }
    }
    private static boolean saveStateLocked(SharedPreferences prefs, StoreState state, boolean sync) {
        evictToCap(state.staging, MAX_STAGING_PHRASES); evictToCap(state.promoted, MAX_PROMOTED_PHRASES); String encoded = encodeStateJson(state);
        while (encoded.getBytes(StandardCharsets.UTF_8).length > MAX_PERSISTED_BYTES && (evictOldestOne(state.staging) || evictOldestOne(state.promoted))) encoded = encodeStateJson(state);
        try {
            SharedPreferences.Editor ed = prefs.edit().putString(PREF_KEY_STYLE_JSON, encoded);
            if (sync && !ed.commit()) { invalidateCacheLocked(); return false; }
            if (!sync) ed.apply();
            cachedRawJson = encoded; cachedStoreState = state; cachedSnapshot = toSnapshot(state); return true;
        } catch (Throwable ignored) { invalidateCacheLocked(); return false; }
    }
    private static boolean evictOldestOne(LinkedHashMap<String, PhraseEntry> map) {
        String key = null; PhraseEntry oldest = null;
        for (Map.Entry<String, PhraseEntry> e : map.entrySet()) {
            PhraseEntry cur = e.getValue();
            if (oldest == null || cur.lastSeenMs < oldest.lastSeenMs || (cur.lastSeenMs == oldest.lastSeenMs && cur.count < oldest.count)) { oldest = cur; key = e.getKey(); }
        }
        return key != null && map.remove(key) != null;
    }
    private static String encodeStateJson(StoreState s) {
        JSONObject o = new JSONObject();
        try {
            o.put("v", SCHEMA_VERSION).put("n", s.sampleCount).put("f", s.formalCount).put("tm", s.tumiCount).put("tu", s.tuiCount)
                    .put("d", s.dariCount).put("p", s.periodCount).put("b", s.bareCount).put("bd", s.bnDigitCount).put("ad", s.asciiDigitCount)
                    .put("pb", s.pureBnCount).put("mx", s.mixedCount).put("aw", Math.round(s.avgWordsPerSentence * 100.0f) / 100.0)
                    .put("ts", s.toneShortCount).put("tp", s.tonePoliteCount).put("tf", s.toneFormalCount)
                    .put("lt", s.lastAcceptedTone == null ? "" : s.lastAcceptedTone).put("pr", encodePhraseArray(s.promoted)).put("st", encodePhraseArray(s.staging));
        } catch (JSONException ignored) {}
        return o.toString();
    }
    private static JSONArray encodePhraseArray(Map<String, PhraseEntry> map) {
        JSONArray arr = new JSONArray(); for (PhraseEntry e : map.values()) try { arr.put(new JSONObject().put("p", e.phrase).put("c", e.count).put("t", e.lastSeenMs)); } catch (JSONException ignored) {} return arr;
    }
    private static StyleSnapshot toSnapshot(StoreState s) {
        String reg = computeDominantRegister(s.formalCount, s.tumiCount, s.tuiCount); ArrayList<PhraseEntry> list = new ArrayList<>(s.promoted.values());
        list.sort((a, b) -> { int cmp = Integer.compare(b.count, a.count); return cmp != 0 ? cmp : Long.compare(b.lastSeenMs, a.lastSeenMs); });
        return new StyleSnapshot(s.sampleCount, s.formalCount, s.tumiCount, s.tuiCount, s.dariCount, s.periodCount, s.bareCount,
                s.bnDigitCount, s.asciiDigitCount, s.pureBnCount, s.mixedCount, s.avgWordsPerSentence, reg, computePreferredTone(s, reg), list);
    }
    private static String computeDominantRegister(long formal, long tumi, long tui) {
        long total = formal + tumi + tui; if (total == 0L) return "balanced";
        if (formal > tumi && formal > tui && formal * 2L >= total) return "formal";
        if (tumi > formal && tumi > tui && tumi * 2L >= total) return "casual_tumi";
        return (tui > formal && tui > tumi && tui * 2L >= total) ? "casual_tui" : "balanced";
    }
    private static String computePreferredTone(StoreState s, String reg) {
        long max = Math.max(s.toneShortCount, Math.max(s.tonePoliteCount, s.toneFormalCount));
        if (max <= 0L) return "formal".equals(reg) ? RamblerBanglaSmartReplyEngine.TONE_FORMAL : RamblerBanglaSmartReplyEngine.TONE_POLITE;
        if (s.toneShortCount == max && s.toneShortCount > s.tonePoliteCount && s.toneShortCount > s.toneFormalCount) return RamblerBanglaSmartReplyEngine.TONE_SHORT;
        if (s.toneFormalCount == max && s.toneFormalCount > s.toneShortCount && s.toneFormalCount > s.tonePoliteCount) return RamblerBanglaSmartReplyEngine.TONE_FORMAL;
        if (s.tonePoliteCount == max && s.tonePoliteCount > s.toneShortCount && s.tonePoliteCount > s.toneFormalCount) return RamblerBanglaSmartReplyEngine.TONE_POLITE;
        return !s.lastAcceptedTone.isEmpty() ? normalizeTone(s.lastAcceptedTone) : RamblerBanglaSmartReplyEngine.TONE_POLITE;
    }
    private static String normalizeRegister(String reg) { return ("formal".equals(reg) || "casual_tumi".equals(reg) || "casual_tui".equals(reg)) ? reg : "balanced"; }
    private static String normalizeTone(String tone) {
        if (tone == null) return RamblerBanglaSmartReplyEngine.TONE_POLITE; String c = tone.trim().toLowerCase(Locale.US);
        if (RamblerBanglaSmartReplyEngine.TONE_SHORT.equals(c)) return RamblerBanglaSmartReplyEngine.TONE_SHORT;
        return RamblerBanglaSmartReplyEngine.TONE_FORMAL.equals(c) ? RamblerBanglaSmartReplyEngine.TONE_FORMAL : RamblerBanglaSmartReplyEngine.TONE_POLITE;
    }
    private static ThreadPoolExecutor createBoundedExecutor() {
        ThreadPoolExecutor exec = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(16),
                r -> { Thread t = new Thread(r, "rambler-bn-style-" + WORKER_SEQ.getAndIncrement()); t.setDaemon(true); return t; }, new ThreadPoolExecutor.DiscardOldestPolicy());
        exec.allowCoreThreadTimeOut(true); return exec;
    }
}
