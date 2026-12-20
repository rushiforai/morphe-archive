/*
 * On-device Bangla contextual next-word & style-phrase suggester (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.TextUtils;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.lang.ref.WeakReference;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/** Combines RBLM trigram/bigram/prefix predictions with WritingStyleStore promoted phrases & register. */
public final class RamblerBanglaContextSuggester {
    private static final int LOOKBACK_CHARS = 160, MIN_PREFIX_CHARS = 2;
    private static final long CLIPBOARD_CACHE_TTL_MS = 2_000L;
    private static final Object CLIP_CACHE_LOCK = new Object();
    private static WeakReference<ClipboardManager> cachedClipboardRef = new WeakReference<>(null);
    private static ClipboardManager.OnPrimaryClipChangedListener cachedClipListener;
    private static boolean cachedClipListenerAttached;
    private static long cachedClipReadRealtimeMs = -1L, cachedClipTimestamp = Long.MIN_VALUE;
    private static int cachedClipMimeCount = -1;
    private static String cachedClipLabel, cachedClipSnippet;
    static volatile int clipboardPrimaryReadsForTesting;

    private static final Set<String> FORMAL_WORDS = RamblerBanglaAiSettings.wordSet(
            "আপনি আপনার আপনাকে আপনারা আপনাদের উনি উনার উনাকে আছেন ছিলেন করুন বলুন দিন যান আসুন দেখুন জানুন পারুন পারেন থাকুন শুনুন নিন লিখুন পাঠান রাখুন হন খান পড়ুন করবেন দেবেন দিবেন বলবেন যাবেন আসবেন থাকবেন পারবেন");
    private static final Set<String> CASUAL_TUMI_WORDS = RamblerBanglaAiSettings.wordSet(
            "তুমি তোমার তোমাকে তোমায় তোমরা তোমাদের আছো ছিলে করো বলো দাও যাও আসো দেখো জানো পারো থাকো শোনো নাও লেখো পাঠাও রাখো হও খাও পড়ো করবে দেবে দিবে বলবে যাবে আসবে থাকবে পারবে");
    private static final Set<String> CASUAL_TUI_WORDS = RamblerBanglaAiSettings.wordSet(
            "তুই তোর তোকে তোরা তোদের আছিস ছিলি করিস বলিস দিস যাস আসিস দেখিস জানিস পারিস থাকিস শুনিস নিস লিখিস পাঠাস রাখিস হস খাস");
    private static final Set<String> NON_VERB_UN_WORDS = RamblerBanglaAiSettings.wordSet(
            "আগুন বেগুন সাবুন মামুন হারুন তরুণ করুণ ফাল্গুন জুন শগুন নতুন গুণ চুন");
    private static final Map<String, String[]> COLD_START_BY_PREV = Map.of(
            "আমি", new String[]{"এখন", "ভালো", "একটু", "আজ", "বাংলাদেশ", "বাংলা"},
            "আপনি", new String[]{"কেমন", "কখন", "কোথায়", "ভালো"},
            "তুমি", new String[]{"কেমন", "কখন", "কোথায়", "কি"},
            "অনেক", new String[]{"ধন্যবাদ", "ভালো", "সময়", "কাজ"},
            "ভালো", new String[]{"আছি", "হয়েছে", "লাগছে", "থেকো"});
    private static final String[] COLD_START_PREFIX = {"ভালো", "ভালোবাসা", "বাংলা", "বাংলাদেশ", "কেমন", "ধন্যবাদ", "আমাকে", "আমাদের"};
    private static final Set<String> BANGLA_STOPWORDS = RamblerBanglaAiSettings.wordSet(
            "আমি আমরা আমাকে আমাদের তুমি তোমরা তোমাকে তোমার আপনি আপনারা আপনাকে আপনার তুই তোরা তোকে তোর "
                    + "সে তারা তাকে তাদের উনি উনার ও ওরা এ এটা এই এইটা ওই সেটা সেই যে যা কি কী কেন কখন কবে কোথায় "
                    + "কিভাবে কীভাবে কত কোন কোনটা কার কাকে হবে হয় হয়ে হয়েছে হলো ছিল ছিলাম ছিলেন ছিলি আছে আছি আছেন আছো আছিস "
                    + "নয় না নি নেই নাই করে করি করো করেন করছি করেছে করবো করব করতে করা যায় যাবো যাব যাবে যাবেন "
                    + "দেবো দেব দেবে দেবেন দাও দিন নিয়ে দিয়ে জন্য থেকে সাথে হতে খুব একটু অনেক এবং আর কিন্তু তবে বা যদি তাহলে এখন তখন আজ আজকে কাল "
                    + "টা টি খানা খানি গুলো গুলি তো");
    private static final class IntentPatternSpec {
        final String intent;
        final Pattern pattern;
        IntentPatternSpec(String intent, String regex) {
            this.intent = intent;
            this.pattern = Pattern.compile("(?iu)(?:" + regex + ")");
        }
    }
    private static final IntentPatternSpec[] INCOMING_INTENTS = {
            new IntentPatternSpec("meeting_time", "মিটিং|কখন|কয়টা|সময়|কল|ফোন|জুম|গুগল\\s*মিট|\\b(?:meeting|call|time|schedule|zoom|meet)\\b"),
            new IntentPatternSpec("payment_bill", "পেমেন্ট|টাকা|বিল|ভাড়া|পাঠান|পাঠিয়ে|বাকি|হিসাব|বিকাশ|নগদ|\\b(?:payment|pay|bill|rent|amount|due|salary|money)\\b"),
            new IntentPatternSpec("file_project", "ফাইল|ডিজাইন|প্রজেক্ট|ডকুমেন্ট|পিডিএফ|রিপোর্ট|লিংক|স্লাইড|স্ক্রিনশট|ছবি|মেইল|ইমেইল|\\b(?:file|design|project|doc|document|pdf|report|link|email|slide)\\b"),
            new IntentPatternSpec("location", "কোথায়|ঠিকানা|লোকেশন|অফিস|বাসা|এলাকা|পৌঁছেছ|রাস্তায়|\\b(?:where|location|address|office|home|reach|eta)\\b"),
            new IntentPatternSpec("status_update", "আপডেট|অবস্থা|হয়েছে|কতদূর|শেষ|কাজ|প্রস্তুত|তৈরি|\\b(?:update|status|progress|done|ready|finish|completed)\\b"),
            new IntentPatternSpec("thanks", "ধন্যবাদ|কৃতজ্ঞ|শুকরিয়া|\\b(?:thanks|thank you|thx|grateful)\\b"),
            new IntentPatternSpec("confirmation", "ঠিক\\s*আছে|নিশ্চিত|কনফার্ম|রাজি|হবে\\s*কি|পারবেন\\s*কি|পারবে\\s*কি|যাবেন\\s*কি|যাবে\\s*কি|\\b(?:confirm|confirmed|sure\\?|ok\\?|okay\\?|agree|ready\\?)\\b"),
            new IntentPatternSpec("greeting", "আসসালামু|(?<![\\u0980-\\u09FF])সালাম(?![\\u0980-\\u09FF])|হ্যালো|হাই|কেমন\\s*আছ|কেমন\\s*আছেন|নমস্কার|সুপ্রভাত|শুভ\\s*সকাল|শুভ\\s*সন্ধ্যা|\\b(?:hello|hi|hey|salam|assalamu|how are you|good morning|good evening)\\b")
    };
    private static final Map<String, String[]> INTENT_ANSWER_WORDS = Map.of(
            "meeting_time", new String[]{"বিকেলে", "সন্ধ্যায়", "যোগ", "জানাচ্ছি", "সকালে", "ফ্রি", "সময়ে", "মিটিংয়ে"},
            "payment_bill", new String[]{"পাঠাচ্ছি", "পেয়েছি", "হিসাব", "পাঠাবো", "পরিমাণ", "নিশ্চিত", "জানাচ্ছি", "আজকে"},
            "file_project", new String[]{"পাঠাচ্ছি", "দেখছি", "পেয়েছি", "আপডেট", "পাঠিয়েছি", "রিভিউ", "চেক", "জানাচ্ছি"},
            "location", new String[]{"পথে", "অফিসে", "বাসায়", "পৌঁছাচ্ছি", "আসছি", "মিনিটে", "রওনা", "লোকেশন"},
            "status_update", new String[]{"চলছে", "প্রায়", "শেষ", "আপডেট", "জানাচ্ছি", "কাজ", "তৈরি", "অপেক্ষায়"},
            "confirmation", new String[]{"অবশ্যই", "নিশ্চিত", "ঠিক", "সম্মত", "হ্যাঁ", "পারবো", "জানাচ্ছি", "হবে"},
            "thanks", new String[]{"স্বাগতম", "সমস্যা", "অসংখ্য", "খুশি", "ধন্যবাদ", "ব্যাপার", "ভালো"},
            "greeting", new String[]{"ভালো", "আছি", "আছেন", "আছো", "ধন্যবাদ", "ওয়ালাইকুম", "আলহামদুলিল্লাহ"}
    );

    public static final class ContextSuggestion {
        public final String label, commitText;
        public final int deleteCount;
        public ContextSuggestion(String label, String commitText, int deleteCount) {
            this.label = label == null ? "" : label; this.commitText = commitText == null ? "" : commitText;
            this.deleteCount = Math.max(0, deleteCount);
        }
    }
    private static final class ParsedContext {
        final String prev2, prev1, partialPrefix; final int deleteCount;
        ParsedContext(String p2, String p1, String pp, int dc) { prev2 = p2; prev1 = p1; partialPrefix = pp; deleteCount = dc; }
    }
    private static final class ScoredCandidate {
        final String text; double score;
        ScoredCandidate(String t, double s) { text = t; score = s; }
    }

    private RamblerBanglaContextSuggester() {}

    static void clearClipboardCacheForTesting() {
        synchronized (CLIP_CACHE_LOCK) { resetClipMetadataLocked(); clipboardPrimaryReadsForTesting = 0; }
    }
    private static void resetClipMetadataLocked() {
        cachedClipSnippet = null; cachedClipReadRealtimeMs = -1L; cachedClipTimestamp = Long.MIN_VALUE;
        cachedClipMimeCount = -1; cachedClipLabel = null;
    }

    static String readSafeClipboardSnippetIfEnabled(Context ctx) {
        if (ctx == null || RamblerTextPipeline.isManualIncognitoActive() || !RamblerBanglaAiSettings.readClipboardReplyContextEnabled(ctx)) return "";
        return readSafeClipboardSnippetCached(ctx);
    }

    /** Timestamp- and listener-cached safe clipboard reader (~2s TTL). */
    static String readSafeClipboardSnippetCached(Context ctx) {
        if (ctx == null || RamblerTextPipeline.isManualIncognitoActive()) return "";
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null && ctx.getApplicationContext() != null && ctx.getApplicationContext() != ctx) {
                cm = (ClipboardManager) ctx.getApplicationContext().getSystemService(Context.CLIPBOARD_SERVICE);
            }
            if (cm == null) return "";
            long nowMs = SystemClock.elapsedRealtime();
            boolean hasPrimary; ClipDescription desc = null;
            try { hasPrimary = cm.hasPrimaryClip(); if (hasPrimary) desc = cm.getPrimaryClipDescription(); } catch (Throwable ignored) { return ""; }
            if (!hasPrimary) {
                synchronized (CLIP_CACHE_LOCK) { ensureClipListenerLocked(cm); resetClipMetadataLocked(); cachedClipSnippet = ""; cachedClipReadRealtimeMs = nowMs; }
                return "";
            }
            long descTs = (desc != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ? desc.getTimestamp() : Long.MIN_VALUE;
            int mimeCount = desc != null ? desc.getMimeTypeCount() : -1;
            String label = (desc != null && desc.getLabel() != null) ? desc.getLabel().toString() : null;
            synchronized (CLIP_CACHE_LOCK) {
                ensureClipListenerLocked(cm);
                if (cachedClipSnippet != null && cachedClipboardRef.get() == cm && cachedClipReadRealtimeMs >= 0L
                        && (nowMs - cachedClipReadRealtimeMs) < CLIPBOARD_CACHE_TTL_MS
                        && (descTs > 0L ? descTs == cachedClipTimestamp : (cachedClipListenerAttached && descTs == cachedClipTimestamp))
                        && mimeCount == cachedClipMimeCount && Objects.equals(label, cachedClipLabel)) return cachedClipSnippet;
            }
            clipboardPrimaryReadsForTesting++;
            String resolved = extractSafeSnippetFromClip(ctx, cm.getPrimaryClip());
            synchronized (CLIP_CACHE_LOCK) {
                cachedClipboardRef = new WeakReference<>(cm); cachedClipSnippet = resolved;
                cachedClipReadRealtimeMs = SystemClock.elapsedRealtime(); cachedClipTimestamp = descTs;
                cachedClipMimeCount = mimeCount; cachedClipLabel = label;
            }
            return resolved;
        } catch (Throwable ignored) { return ""; }
    }

    private static void ensureClipListenerLocked(ClipboardManager cm) {
        ClipboardManager prev = cachedClipboardRef.get();
        if (prev == cm && cachedClipListenerAttached) return;
        if (prev != null && prev != cm && cachedClipListener != null) try { prev.removePrimaryClipChangedListener(cachedClipListener); } catch (Throwable ignored) {}
        if (cachedClipListener == null) cachedClipListener = () -> { synchronized (CLIP_CACHE_LOCK) { resetClipMetadataLocked(); } };
        cachedClipboardRef = new WeakReference<>(cm);
        try { cm.addPrimaryClipChangedListener(cachedClipListener); cachedClipListenerAttached = true; } catch (Throwable ignored) { cachedClipListenerAttached = false; }
    }

    private static String extractSafeSnippetFromClip(Context ctx, ClipData clip) {
        ClipData.Item item = (clip != null && clip.getItemCount() > 0) ? clip.getItemAt(0) : null;
        if (item == null) return "";
        CharSequence t = item.getText();
        if (TextUtils.isEmpty(t)) t = item.coerceToText(ctx);
        return (!TextUtils.isEmpty(t) && RamblerBanglaSmartReplyEngine.isSafeClipboardCandidate(t)) ? t.toString().trim() : "";
    }

    public static boolean hasTriggerContext(CharSequence beforeCursor) { return parseContext(beforeCursor) != null; }

    public static List<ContextSuggestion> suggest(Context ctx, CharSequence beforeCursor, int limit) {
        if (limit <= 0 || RamblerTextPipeline.isActiveEditorSensitiveOrIncognito()) return Collections.emptyList();
        ParsedContext parsed = parseContext(beforeCursor);
        if (parsed == null) return Collections.emptyList();
        RamblerWritingStyleStore.StyleSnapshot style = RamblerWritingStyleStore.snapshot(ctx);
        String styleReg = style.dominantRegister;
        String incomingText = resolveIncomingContextText(ctx);
        String ctxReg = inferRegisterFromText(incomingText);
        String reg = (!styleReg.isEmpty() && !"balanced".equals(styleReg)) ? styleReg : (!ctxReg.isEmpty() ? ctxReg : styleReg);
        LinkedHashMap<String, ScoredCandidate> pool = new LinkedHashMap<>();

        addIncomingContextCandidates(pool, incomingText, parsed, style, reg, styleReg, ctxReg);
        addStylePhraseCandidates(pool, style, parsed, reg, styleReg, ctxReg);
        List<String> lm = GboardRamblerBanglaLM.predictNextWords(parsed.prev2, parsed.prev1, parsed.partialPrefix, Math.max(limit * 3, 12));
        for (int i = 0; i < lm.size(); i++) {
            String w = Normalizer.normalize(lm.get(i), Normalizer.Form.NFC);
            if (!w.isEmpty()) addOrMaxScore(pool, w, 3.2 - (i * 0.14) + registerScore(w, styleReg, ctxReg));
        }
        addRegisterCompanionIfAppropriate(pool, parsed, reg, styleReg, ctxReg);
        if (pool.size() < limit) addColdStartFallback(pool, parsed, reg, styleReg, ctxReg);
        if (pool.isEmpty()) return Collections.emptyList();

        ArrayList<ScoredCandidate> ranked = new ArrayList<>(pool.values());
        ranked.sort((a, b) -> Double.compare(b.score, a.score));
        ArrayList<ContextSuggestion> out = new ArrayList<>(Math.min(limit, ranked.size()));
        for (int i = 0; i < ranked.size() && out.size() < limit; i++) {
            String text = Normalizer.normalize(ranked.get(i).text, Normalizer.Form.NFC).trim();
            if (!text.isEmpty()) out.add(new ContextSuggestion(text, text, parsed.deleteCount));
        }
        return out.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(out);
    }

    /** Extracts distinct Bangla topic words from incoming text, filtering common stopwords. */
    static List<String> extractTopicWords(String text) {
        if (text == null || text.trim().isEmpty()) return Collections.emptyList();
        String nfc = Normalizer.normalize(text, Normalizer.Form.NFC).replace("\u09DF", "\u09AF\u09BC");
        LinkedHashSet<String> topics = new LinkedHashSet<>();
        for (String raw : nfc.split("[\\s\\u0964\\u0965.,!?;:\"'()\\[\\]{}@#/\\-]+")) {
            String w = raw.trim();
            if (w.length() < 2 || !isPureBanglaWord(w) || BANGLA_STOPWORDS.contains(w)) continue;
            topics.add(w);
            if (topics.size() >= 12) break;
        }
        return topics.isEmpty() ? Collections.emptyList() : new ArrayList<>(topics);
    }

    /** Classifies an incoming message into one of the supported Bangla suggestion intents, or {@code ""}. */
    static String classifyIncomingIntent(String text) {
        if (text == null || text.trim().isEmpty()) return "";
        String norm = Normalizer.normalize(text, Normalizer.Form.NFC).replace("\u09DF", "\u09AF\u09BC");
        for (IntentPatternSpec spec : INCOMING_INTENTS) {
            if (spec.pattern.matcher(norm).find()) return spec.intent;
        }
        return "";
    }

    private static void addIncomingContextCandidates(Map<String, ScoredCandidate> pool, String incomingText,
            ParsedContext parsed, RamblerWritingStyleStore.StyleSnapshot style, String reg, String styleReg, String ctxReg) {
        if (incomingText == null || incomingText.isEmpty()) return;
        List<String> topics = extractTopicWords(incomingText);
        String intent = classifyIncomingIntent(incomingText);
        String[] intentWords = intent.isEmpty() ? null : INTENT_ANSWER_WORDS.get(intent);
        if (parsed.deleteCount > 0 && parsed.partialPrefix != null && !parsed.partialPrefix.isEmpty()) {
            for (int i = 0; i < topics.size(); i++) {
                String t = topics.get(i);
                if (matchesPrefix(t, parsed.partialPrefix)) {
                    addOrMaxScore(pool, t, 6.8 - (i * 0.1) + registerScore(t, styleReg, ctxReg));
                }
            }
            if (intentWords != null) {
                for (int i = 0; i < intentWords.length; i++) {
                    String w = intentWords[i];
                    if (matchesPrefix(w, parsed.partialPrefix) && !w.equals(parsed.prev1)) {
                        addOrMaxScore(pool, w, 6.4 - (i * 0.12) + registerScore(w, styleReg, ctxReg));
                    }
                }
            }
            return;
        }
        if (intentWords != null) {
            int limit = Math.min(intentWords.length, 6);
            for (int i = 0; i < limit; i++) {
                String w = intentWords[i];
                if (w.equals(parsed.prev1)) continue;
                if ("greeting".equals(intent) && (("casual_tumi".equals(reg) && "আছেন".equals(w))
                        || ("casual_tui".equals(reg) && ("আছেন".equals(w) || "আছো".equals(w)))
                        || ("formal".equals(reg) && "আছো".equals(w)))) continue;
                addOrMaxScore(pool, w, 6.4 - (i * 0.15) + registerScore(w, styleReg, ctxReg));
            }
        }
        for (int i = 0; i < Math.min(topics.size(), 3); i++) {
            String t = topics.get(i);
            if (!t.equals(parsed.prev1)) {
                addOrMaxScore(pool, t, 5.55 - (i * 0.15) + registerScore(t, styleReg, ctxReg));
            }
        }
    }

    private static void addStylePhraseCandidates(Map<String, ScoredCandidate> pool, RamblerWritingStyleStore.StyleSnapshot style,
            ParsedContext parsed, String reg, String styleReg, String ctxReg) {
        if (style == null || style.promotedPhrases.isEmpty()) return;
        for (RamblerWritingStyleStore.PhraseEntry entry : style.promotedPhrases) {
            if (entry == null || entry.phrase.isEmpty()) continue;
            String[] words = entry.phrase.split("\\s+");
            if (words.length < 2) continue;
            double score = 5.0 + Math.min(2.0, entry.count * 0.25);
            if (parsed.deleteCount == 0 && parsed.prev1 != null) {
                if (words.length >= 3 && words[0].equals(parsed.prev2) && words[1].equals(parsed.prev1)) {
                    addOrMaxScore(pool, applyStyleEndingPunct(words[2], style), score + 1.0 + registerScore(words[2], styleReg, ctxReg));
                } else if (words[0].equals(parsed.prev1)) {
                    String cont = applyStyleEndingPunct(joinFrom(words, 1), style);
                    if (!cont.isEmpty()) addOrMaxScore(pool, cont, score + registerScore(words[1], styleReg, ctxReg));
                    if (words.length >= 3) addOrMaxScore(pool, words[1], score - 0.3 + registerScore(words[1], styleReg, ctxReg));
                }
            } else if (parsed.deleteCount > 0 && parsed.partialPrefix != null) {
                String prefix = parsed.partialPrefix;
                if (parsed.prev1 != null && words[0].equals(parsed.prev1) && matchesPrefix(words[1], prefix)) {
                    addOrMaxScore(pool, applyStyleEndingPunct(joinFrom(words, 1), style), score + registerScore(words[1], styleReg, ctxReg));
                    if (words.length >= 3) addOrMaxScore(pool, words[1], score - 0.2 + registerScore(words[1], styleReg, ctxReg));
                } else if (parsed.prev1 == null && matchesPrefix(words[0], prefix)) {
                    addOrMaxScore(pool, applyStyleEndingPunct(entry.phrase, style), score + registerScore(words[0], styleReg, ctxReg));
                    addOrMaxScore(pool, words[0], score - 0.2 + registerScore(words[0], styleReg, ctxReg));
                }
            }
        }
    }

    private static void addRegisterCompanionIfAppropriate(Map<String, ScoredCandidate> pool, ParsedContext parsed,
            String reg, String styleReg, String ctxReg) {
        if (parsed.prev1 == null) return;
        String cand = switch (parsed.prev1) {
            case "কেমন" -> "formal".equals(reg) ? "আছেন" : ("casual_tumi".equals(reg) ? "আছো" : ("casual_tui".equals(reg) ? "আছিস" : null));
            case "ভালো" -> "আছি";
            case "আপনি", "তুমি" -> "কেমন";
            default -> null;
        };
        if (cand != null && matchesPrefix(cand, parsed.partialPrefix)) addOrMaxScore(pool, cand, 3.6 + registerScore(cand, styleReg, ctxReg));
    }

    private static void addColdStartFallback(Map<String, ScoredCandidate> pool, ParsedContext parsed,
            String reg, String styleReg, String ctxReg) {
        String[] fb = "কেমন".equals(parsed.prev1)
                ? ("casual_tumi".equals(reg) ? new String[]{"আছো", "আছেন", "লাগছে"} : ("casual_tui".equals(reg) ? new String[]{"আছিস", "আছো", "আছেন"} : new String[]{"আছেন", "আছো", "লাগছে"}))
                : (parsed.prev1 != null ? COLD_START_BY_PREV.get(parsed.prev1) : null);
        if (fb == null && parsed.partialPrefix != null && !parsed.partialPrefix.isEmpty()) fb = COLD_START_PREFIX;
        if (fb != null) for (int i = 0; i < fb.length; i++) if (matchesPrefix(fb[i], parsed.partialPrefix)) addOrMaxScore(pool, fb[i], 1.8 - i * 0.1 + registerScore(fb[i], styleReg, ctxReg));
    }

    private static String applyStyleEndingPunct(String text, RamblerWritingStyleStore.StyleSnapshot style) {
        if (text == null || text.isEmpty() || style == null || !style.hasData()) return text == null ? "" : text;
        char last = text.charAt(text.length() - 1);
        if (last != '\u0964' && last != '.') return text;
        if (style.periodCount > style.dariCount && style.periodCount > style.bareCount) {
            return text.substring(0, text.length() - 1) + '.';
        }
        if (style.bareCount > style.dariCount && style.bareCount > style.periodCount) {
            return text.substring(0, text.length() - 1).trim();
        }
        return text.substring(0, text.length() - 1) + '\u0964';
    }

    private static boolean matchesPrefix(String cand, String prefix) { return prefix == null || prefix.isEmpty() || (cand.startsWith(prefix) && !cand.equals(prefix)); }

    private static double registerScore(String w, String styleReg, String ctxReg) {
        boolean explicitStyle = styleReg != null && !styleReg.isEmpty() && !"balanced".equals(styleReg);
        if (!explicitStyle) return ctxReg.isEmpty() ? 0.0 : registerAdjustment(w, ctxReg);
        double base = registerAdjustment(w, styleReg);
        return (!ctxReg.isEmpty() && !ctxReg.equals(styleReg)) ? (base + 0.25 * registerAdjustment(w, ctxReg)) : base;
    }

    /** Reads opt-in RAM-only visible screen or notification text for the active non-sensitive app. */
    static String resolveIncomingContextText(Context ctx) {
        if (ctx == null || RamblerTextPipeline.isActiveEditorSensitiveOrIncognito()) return "";
        EditorInfo info = (ctx instanceof InputMethodService ims) ? ims.getCurrentInputEditorInfo() : null;
        if (info == null && !(ctx instanceof InputMethodService)) {
            info = RamblerTextPipeline.getActiveEditorInfo();
        }
        if (info == null || RamblerTextPipeline.isSensitiveOrIncognitoField(info)) return "";
        String pkg = info.packageName;
        if (pkg == null || pkg.trim().isEmpty() || RamblerBanglaNotificationListenerService.isSensitivePackage(pkg)) return "";
        RamblerBanglaAiSettings.Snapshot ai = RamblerBanglaAiSettings.snapshot(ctx);
        if (!ai.contextSuggestionsEnabled || (!ai.screenContextEnabled && !ai.notificationContextEnabled)) return "";
        String text = ai.screenContextEnabled ? RamblerBanglaContextAccessibilityService.getVisibleAppContext(ctx, pkg) : "";
        if ((text == null || text.isEmpty()) && ai.notificationContextEnabled) {
            text = RamblerBanglaNotificationListenerService.getRecentIncomingMessage(ctx, pkg);
        }
        return text == null ? "" : text.trim();
    }

    /** Reads conservative register cues strictly from opt-in RAM-only screen/notification context. */
    static String resolveIncomingContextRegister(Context ctx) {
        return inferRegisterFromText(resolveIncomingContextText(ctx));
    }

    static String inferRegisterFromText(String text) {
        if (text == null || text.trim().isEmpty()) return "";
        String nfc = Normalizer.normalize(text, Normalizer.Form.NFC);
        int formal = 0, tumi = 0, tui = 0;
        for (String raw : nfc.split("[\\s\\u0964\\u0965.,!?;:\"'()\\[\\]{}@#/]+")) {
            if (raw.isEmpty()) continue;
            if (isFormalWord(raw)) formal++;
            else if (isCasualTumiWord(raw)) tumi++;
            else if (isCasualTuiWord(raw)) tui++;
        }
        if (formal > tumi && formal > tui) return "formal";
        if (tumi > formal && tumi > tui) return "casual_tumi";
        if (tui > formal && tui > tumi) return "casual_tui";
        return "";
    }

    private static boolean isFormalWord(String w) {
        return FORMAL_WORDS.contains(w) || w.endsWith("ছেন") || w.endsWith("ছিলেন") || (w.length() >= 4 && (w.endsWith("বেন") || (w.endsWith("ুন") && !NON_VERB_UN_WORDS.contains(w))));
    }
    private static boolean isCasualTumiWord(String w) { return CASUAL_TUMI_WORDS.contains(w) || (w.length() >= 4 && (w.endsWith("ছো") || w.endsWith("ছিলে"))); }
    private static boolean isCasualTuiWord(String w) { return CASUAL_TUI_WORDS.contains(w) || (w.length() >= 4 && (w.endsWith("ছিস") || w.endsWith("ছিলি"))); }

    private static double registerAdjustment(String w, String reg) {
        boolean f = isFormalWord(w), tm = isCasualTumiWord(w), tu = isCasualTuiWord(w);
        return switch (reg) {
            case "formal" -> f ? 1.35 : ((tm || tu) ? -0.95 : 0.0);
            case "casual_tumi" -> tm ? 1.35 : ((f || tu) ? -0.95 : 0.0);
            case "casual_tui" -> tu ? 1.35 : ((f || tm) ? -0.95 : 0.0);
            default -> 0.0;
        };
    }

    private static void addOrMaxScore(Map<String, ScoredCandidate> pool, String text, double score) {
        String key = Normalizer.normalize(text, Normalizer.Form.NFC).trim(); if (key.isEmpty()) return;
        ScoredCandidate ex = pool.get(key);
        if (ex == null) pool.put(key, new ScoredCandidate(key, score)); else if (score > ex.score) ex.score = score;
    }
    private static String joinFrom(String[] words, int from) {
        StringBuilder sb = new StringBuilder(); for (int i = from; i < words.length; i++) { if (i > from) sb.append(' '); sb.append(words[i]); } return sb.toString();
    }

    private static ParsedContext parseContext(CharSequence beforeCursor) {
        if (beforeCursor == null || beforeCursor.length() == 0 || isStrip2TriggerActive(beforeCursor)) return null;
        int len = beforeCursor.length(), startWin = Math.max(0, len - LOOKBACK_CHARS);
        if (startWin > 0) while (startWin < len && (isClusterContinuationChar(beforeCursor.charAt(startWin)) || beforeCursor.charAt(startWin - 1) == '\u09CD')) startWin++;
        String rawTail = beforeCursor.subSequence(startWin, len).toString();
        if (rawTail.isEmpty()) return null;
        int rawLen = rawTail.length(), deleteCount = 0, scanEnd;
        char lastCh = rawTail.charAt(rawLen - 1);
        boolean endsWithSpace = (lastCh == ' ' || lastCh == '\t');
        String partialPrefix = "", tail;
        if (endsWithSpace) {
            tail = Normalizer.normalize(rawTail, Normalizer.Form.NFC);
            scanEnd = trimHorizontalEnd(tail, tail.length());
            if (scanEnd == 0 || !GboardRamblerPayloadCodec.isBengaliWordChar(tail.charAt(scanEnd - 1))) return null;
        } else {
            int rawStart = scanTokenStart(rawTail, rawLen);
            if (rawStart > 0 && isTriggerPrefixChar(rawTail.charAt(rawStart - 1))) return null;
            String rawPartial = rawTail.substring(rawStart, rawLen);
            deleteCount = rawPartial.length();
            partialPrefix = Normalizer.normalize(rawPartial, Normalizer.Form.NFC);
            if (partialPrefix.length() < MIN_PREFIX_CHARS || !isPureBanglaWord(partialPrefix)) return null;
            tail = Normalizer.normalize(rawTail.substring(0, rawStart), Normalizer.Form.NFC);
            scanEnd = trimHorizontalEnd(tail, tail.length());
        }
        String prev1 = extractPrevBanglaWord(tail, scanEnd), prev2 = null;
        if (prev1 == null && scanEnd > 0 && !isSentenceOrClauseStop(tail.charAt(scanEnd - 1))) {
            int w1 = scanTokenStart(tail, scanEnd);
            if (w1 < scanEnd && w1 > 0 && isTriggerPrefixChar(tail.charAt(w1 - 1))) return null;
        }
        if (prev1 != null) prev2 = extractPrevBanglaWord(tail, trimHorizontalEnd(tail, scanTokenStart(tail, scanEnd)));
        if ((endsWithSpace && prev1 == null) || (prev1 == null && partialPrefix.isEmpty())) return null;
        if (GboardRamblerScriptFix.currentLayout3() == 3 && prev1 == null && !GboardRamblerPayloadCodec.containsBengali(partialPrefix)) return null;
        return new ParsedContext(prev2, prev1, partialPrefix, deleteCount);
    }

    private static int trimHorizontalEnd(String s, int end) { while (end > 0 && (s.charAt(end - 1) == ' ' || s.charAt(end - 1) == '\t')) end--; return end; }
    private static int scanTokenStart(String s, int end) { int i = end; while (i > 0 && !isContextBoundary(s.charAt(i - 1))) i--; return i; }
    private static String extractPrevBanglaWord(String tail, int end) {
        if (end <= 0 || isSentenceOrClauseStop(tail.charAt(end - 1))) return null;
        int start = scanTokenStart(tail, end);
        if (start >= end || (start > 0 && isTriggerPrefixChar(tail.charAt(start - 1)))) return null;
        String cand = tail.substring(start, end);
        return isPureBanglaWord(cand) ? cand : null;
    }
    private static boolean isTriggerPrefixChar(char c) { return c == '@' || c == '#' || c == '/'; }
    private static boolean isStrip2TriggerActive(CharSequence bc) {
        RamblerAtMentionStore.ActivePrefix a = RamblerAtMentionStore.extractActivePrefix(bc, false);
        if (a != null && a.kind != null) return true;
        int i = bc.length() - 1;
        while (i >= 0 && !isContextBoundary(bc.charAt(i))) {
            char c = bc.charAt(i); if (isTriggerPrefixChar(c) || (c >= '0' && c <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(c)) return true; i--;
        }
        return i >= 0 && isTriggerPrefixChar(bc.charAt(i));
    }
    private static boolean isPureBanglaWord(String s) {
        if (s == null || s.isEmpty() || !GboardRamblerPayloadCodec.containsBengali(s)) return false;
        for (int i = 0; i < s.length(); i++) if (!GboardRamblerPayloadCodec.isBengaliWordChar(s.charAt(i))) return false;
        return true;
    }
    static boolean isClusterContinuationChar(char c) {
        int type = Character.getType(c);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK || type == Character.ENCLOSING_MARK
                || (c >= '\u0981' && c <= '\u0983') || c == '\u09BC' || (c >= '\u09BE' && c <= '\u09CD')
                || c == '\u09D7' || (c >= '\u09E2' && c <= '\u09E3') || c == '\u200C' || c == '\u200D' || Character.isLowSurrogate(c);
    }
    private static boolean isSentenceOrClauseStop(char c) { return "\n\r\u0964\u0965.?!,;:@#/()".indexOf(c) >= 0; }
    private static boolean isContextBoundary(char c) { return Character.isWhitespace(c) || isSentenceOrClauseStop(c) || "\"'[]{}".indexOf(c) >= 0; }
}
