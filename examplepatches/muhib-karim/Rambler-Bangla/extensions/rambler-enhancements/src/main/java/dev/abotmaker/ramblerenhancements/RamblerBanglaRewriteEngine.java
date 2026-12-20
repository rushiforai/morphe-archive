/*
 * 100%-offline on-device Bangla AI Rewrite Engine (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.*;

/**
 * Deterministic 100%-offline Bangla/mixed-script rewriting (with optional opt-in on-device GGUF LLM refinement)
 * across six modes: {@link #MODE_PROOFREAD}, {@link #MODE_FORMAL}, {@link #MODE_CASUAL},
 * {@link #MODE_SHORTER}, {@link #MODE_SUMMARIZE}, and {@link #MODE_DRAFT_REPLY}.
 * Protects {@code @handles}, {@code #tags}, URLs, emails, numeric codes, and user
 * dictionary words from mutation.
 */
public final class RamblerBanglaRewriteEngine {
    public static final String MODE_PROOFREAD = "proofread", MODE_FORMAL = "formal", MODE_CASUAL = "casual",
            MODE_SHORTER = "shorter", MODE_SUMMARIZE = "summarize", MODE_DRAFT_REPLY = "draft_reply";
    private static final Pattern LLM_CODE_FENCE = Pattern.compile("(?s)^```(?:[a-zA-Z0-9_-]+)?\\s*(.*?)\\s*```$"),
            LLM_PREAMBLE = Pattern.compile("(?i)^(?:rewritten(?:\\s+text)?|output|result|draft(?:\\s+reply)?|reply|summary|here\\s+is\\s+the\\s+[^:\\n]+|আউটপুট|উত্তর)\\s*:\\s*"),
            LLM_PLACEHOLDER_TOKEN = Pattern.compile("__\\s*ENT_(\\d+)\\s*__"),
            LLM_PARAGRAPH_SPLIT = Pattern.compile("\\n[ \\t]*\\n"),
            LLM_INLINE_NOTE_RE = Pattern.compile("(?is)\\n(?:\\*{2}\\s*ব্যাখ্যা|ব্যাখ্যা\\s*:|\\*{2}\\s*বাংলা|note\\s*:|explanation\\s*:).*$");
    private static final AtomicInteger LLM_THREAD_SEQ = new AtomicInteger(1);
    private static final ThreadPoolExecutor LLM_EXECUTOR = createLlmExecutor();
    private static volatile LlmRunner llmRunnerForTesting;

    /** Testable delegate for on-device GGUF LLM generation. */
    interface LlmRunner {
        String generate(Context ctx, String packId, String systemPrompt, String userPrompt, int maxTokens, float temperature) throws Exception;
    }

    static final class MaskedText {
        final String masked; final List<String> entities;
        MaskedText(String masked, List<String> entities) { this.masked = masked; this.entities = entities; }
        boolean allPlaceholdersPreserved(String candidate) {
            if (candidate == null) return false;
            if (entities.isEmpty()) return true;
            boolean[] seen = new boolean[entities.size()];
            Matcher m = LLM_PLACEHOLDER_TOKEN.matcher(candidate);
            while (m.find()) {
                int idx;
                try { idx = Integer.parseInt(m.group(1)); } catch (NumberFormatException bad) { return false; }
                if (idx >= 0 && idx < seen.length) seen[idx] = true;
            }
            for (boolean s : seen) if (!s) return false;
            return true;
        }
        String unmaskStrict(String candidate) {
            if (candidate == null) return null;
            Matcher m = LLM_PLACEHOLDER_TOKEN.matcher(candidate);
            if (!m.find()) return candidate;
            StringBuilder sb = new StringBuilder(candidate.length() + entities.size() * 12);
            int last = 0;
            do {
                int idx;
                try { idx = Integer.parseInt(m.group(1)); } catch (NumberFormatException bad) { return null; }
                if (idx < 0 || idx >= entities.size()) return null;
                sb.append(candidate, last, m.start()).append(entities.get(idx));
                last = m.end();
            } while (m.find());
            return sb.append(candidate, last, candidate.length()).toString();
        }
    }
    private static final char SENTINEL_START = '\uE000', SENTINEL_END = '\uE001', LOCAL_SENTINEL_START = '\uE002', LOCAL_SENTINEL_END = '\uE003',
            REDUP_SENTINEL_START = '\uE004', REDUP_SENTINEL_END = '\uE005', PROT_SENTINEL_START = '\uE006', PROT_SENTINEL_END = '\uE007';

    private static final Pattern MASK_PLACEHOLDER_PATTERN = Pattern.compile("__ENT_\\d+__"),
            BN_REDUPLICATION_CANDIDATE = Pattern.compile("(?u)(?<![\\u0980-\\u09FF])([\\u0980-\\u09FF]{1,24})(?:([ \\t]+)\\1)+(?!\\s*\\1(?![\\u0980-\\u09FF]))(?![\\u0980-\\u09FF])"),
            URL_PATTERN = Pattern.compile("(?i)(?:https?://|ftp://|www\\.)[^\\s<>\"'\\)\\]]+"),
            MENTION_OR_TAG_PATTERN = Pattern.compile("(?<![\\p{L}\\d_\\u0980-\\u09FF])[@#][A-Za-z0-9_\\u0980-\\u09FF][A-Za-z0-9_.\\-\\u0980-\\u09FF]*"),
            NUMERIC_CODE_PATTERN = Pattern.compile("(?<![\\p{L}\\d\\u0980-\\u09FF" + SENTINEL_START + SENTINEL_END + LOCAL_SENTINEL_START + LOCAL_SENTINEL_END + "])"
                    + "(?:[0-9]{2,}[.:/-][0-9]+(?:[.:/-][0-9]+)*|[\\u09E6-\\u09EF]{1,2}:[\\u09E6-\\u09EF]{2}|[0-9]{3,}|[\\u09E6-\\u09EF]{4,})(?![\\p{L}\\d\\u0980-\\u09FF" + SENTINEL_START + SENTINEL_END + LOCAL_SENTINEL_START + LOCAL_SENTINEL_END + "])"),
            SPACE_BEFORE_PUNCT = Pattern.compile("\\s+([,.;:!?।॥])"), MULTI_SPACES = Pattern.compile("[ \\t]{2,}"), MULTI_COMMAS = Pattern.compile("\\s*,\\s*(?:,\\s*)+"),
            EN_CONTRACTION_PATTERN = Pattern.compile("(?i)\\b(don't|can't|won't|didn't|doesn't|isn't|aren't|wasn't|weren't|haven't|hasn't|hadn't|wouldn't|couldn't|shouldn't|i'm|you're|we're|they're|it's|that's|there's|what's|who's|i've|you've|we've|they've|i'll|you'll|we'll|they'll|i'd|you'd|let's|gonna|wanna|gotta)\\b"),
            EN_SHORTER_FILLERS = Pattern.compile("(?i)(?:^|(?<=\\s|[(\\[\"']))(?:as a matter of fact|at the end of the day|to be honest|in my opinion|in fact|more or less|pretty much|kind of|sort of|you know|basically|literally|actually|honestly)(?=$|[\\s,.;:!?)'\"\\]])"),
            BN_SHORTER_PHRASES = Pattern.compile("(?u)(?:^|(?<=\\s|[।,]))(?:সত্যি বলতে গেলে|এক কথায় বলতে গেলে|সত্যি বলতে|বলতে গেলে|যাই হোক|যাইহোক|মোটামুটি|সাধারণত|একটুখানি|একটু যদি|কোনোভাবেই যেন|আমি বলতে চাচ্ছিলাম যে|আমি বলতে চাই যে|আপনাকে জানাতে চাই যে|জানাতে চাই যে|একটা কথা বলার ছিল যে|একটা কথা বলার ছিল|মূলত আসলে|ইয়ে মানে)(?=$|[\\s।,.;:!?])"),
            P_BN_ASLE = Pattern.compile("(?u)(?:^|(?<=\\s|[।,]))আসলে(?=$|[\\s।,.;:!?])"),
            P_BN_MANE = Pattern.compile("(?u)(?:^|(?<=\\s|[।,]))মানে(?=$|[\\s।,.;:!?])");
    private static final Pattern[] ENTITY_PATTERNS = {MASK_PLACEHOLDER_PATTERN, URL_PATTERN, RamblerBanglaAiSettings.EMAIL_PATTERN, MENTION_OR_TAG_PATTERN, NUMERIC_CODE_PATTERN};

    private static final Map<String, String> EN_CONTRACTIONS = RamblerBanglaAiSettings.kvMap(
            "don't=do not|can't=cannot|won't=will not|didn't=did not|doesn't=does not|isn't=is not|aren't=are not|wasn't=was not|weren't=were not|haven't=have not|hasn't=has not|hadn't=had not|wouldn't=would not|couldn't=could not|shouldn't=should not|i'm=I am|you're=you are|we're=we are|they're=they are|it's=it is|that's=that is|there's=there is|what's=what is|who's=who is|i've=I have|you've=you have|we've=we have|they've=they have|i'll=I will|you'll=you will|we'll=we will|they'll=they will|i'd=I would|you'd=you would|let's=let us|gonna=going to|wanna=want to|gotta=got to");

    private static final Map<String, String> CASUAL_TO_FORMAL_PRONOUNS, FORMAL_TO_CASUAL_PRONOUNS, CASUAL_TO_FORMAL_VERBS,
            FORMAL_TO_CASUAL_2ND_VERBS, FORMAL_TO_CASUAL_3RD_VERBS, THIRD_TO_FORMAL_VERBS;

    static {
        HashMap<String, String> c2fP = new HashMap<>(32), f2cP = new HashMap<>(24), c2fV = new HashMap<>(256), f2c2V = new HashMap<>(160), f2c3V = new HashMap<>(64), t2fV = new HashMap<>(32);
        populatePairedGroups(c2fP, f2cP, "আপনি:তুমি,তুই|আপনিও:তুমিও,তুইও|আপনিই:তুমিই,তুইই|আপনার:তোমার,তোর|আপনারও:তোমারও,তোরও|আপনাকে:তোমাকে,তোমায়,তোকে|আপনাকেও:তোমাকেও,তোকেও|আপনারা:তোমরা,তোরা|আপনাদের:তোমাদের,তোদের|উনার:ওর|উনাকে:ওকে|উনারা:ওরা|উনাদের:ওদের");
        f2cP.put("উনি", "ও");
        populatePairedGroups(c2fV, f2c2V,
                "করুন:করো,করিস|করছেন:করছো,করছ,করছিস|করেছেন:করেছো,করেছ,করেছিস|করবেন:করবে,করবি|করলেন:করলে,করলি|করছিলেন:করছিলে,করছিলি|করেছিলেন:করেছিলে,করেছিলি|"
                        + "দিন:দাও,দিস|দিচ্ছেন:দিচ্ছো,দিচ্ছ,দিচ্ছিস|দিয়েছেন:দিয়েছো,দিয়েছ,দিয়েছিস|দেবেন:দেবে|দিবেন:দিবে,দিবি|দিলেন:দিলে,দিলি|"
                        + "বলুন:বলো,বলিস|বলছেন:বলছো,বলছ,বলছিস|বলেছেন:বলেছো,বলেছ,বলেছিস|বলবেন:বলবে,বলবি|বললেন:বললে,বললি|বলছিলেন:বলছিলে,বলছিলি|"
                        + "যান:যাও,যাস|যাচ্ছেন:যাচ্ছো,যাচ্ছ,যাচ্ছিস|গিয়েছেন:গিয়েছো,গিয়েছ,গিয়েছিস|যাবেন:যাবে,যাবি|গেলেন:গেলে,গেলি|"
                        + "আসুন:আসো,আসিস|আসছেন:আসছো,আসছ,আসছিস|এসেছেন:এসেছো,এসেছ,এসেছিস|আসবেন:আসবে,আসবি|আসলেন:আসলে,আসলি|এলেন:এলে,এলি|"
                        + "দেখুন:দেখো,দেখিস|দেখছেন:দেখছো,দেখছ,দেখছিস|দেখেছেন:দেখেছো,দেখেছ,দেখেছিস|দেখবেন:দেখবে,দেখবি|দেখলেন:দেখলে,দেখলি|"
                        + "জানুন:জানো,জানিস|জানছেন:জানছো,জানছ|জেনেছেন:জেনেছো,জেনেছ|জানবেন:জানবে,জানবি|জানান:জানাও|জানাবেন:জানাবে|"
                        + "পারুন:পারো,পারিস|পারছেন:পারছো,পারছ|পেরেছেন:পেরেছো,পেরেছ|পারবেন:পারবে,পারবি|পারলেন:পারলে,পারলি|"
                        + "থাকুন:থাকো,থাকিস|থাকছেন:থাকছো,থাকছ|থেকেছেন:থেকেছো,থেকেছ|থাকবেন:থাকবে,থাকবি|থাকলেন:থাকলে|"
                        + "শুনুন:শোনো,শুনিস|শুনছেন:শুনছো,শুনছ,শুনছিস|শুনেছেন:শুনেছো,শুনেছ,শুনেছিস|শুনবেন:শুনবে,শুনবি|শুনলেন:শুনলে,শুনলি|"
                        + "নিন:নাও,নিস|নিচ্ছেন:নিচ্ছো,নিচ্ছ,নিচ্ছিস|নিয়েছেন:নিয়েছো,নিয়েছ,নিয়েছিস|নেবেন:নেবে|নিবেন:নিবে,নিবি|নিলেন:নিলে,নিলি|"
                        + "লিখুন:লেখো,লিখিস|লিখছেন:লিখছো,লিখছ,লিখছিস|লিখেছেন:লিখেছো,লিখেছ,লিখেছিস|লিখবেন:লিখবে,লিখবি|লিখলেন:লিখলে,লিখলি|"
                        + "পাঠান:পাঠাও,পাঠাস|পাঠাচ্ছেন:পাঠাচ্ছো,পাঠাচ্ছ|পাঠিয়েছেন:পাঠিয়েছো,পাঠিয়েছ|পাঠাবেন:পাঠাবে,পাঠাবি|পাঠালেন:পাঠালে|"
                        + "রাখুন:রাখো,রাখিস|রাখছেন:রাখছো,রাখছ|রেখেছেন:রেখেছো,রেখেছ|রাখবেন:রাখবে,রাখবি|রাখলেন:রাখলে|"
                        + "আছেন:আছো,আছিস|ছিলেন:ছিলে,ছিলি|হন:হও,হস|হচ্ছেন:হচ্ছো,হচ্ছ|হয়েছেন:হয়েছো,হয়েছ|হবেন:হবে,হবি|হলেন:হলে,হলি|"
                        + "খান:খাও,খাস|খাচ্ছেন:খাচ্ছো,খাচ্ছ,খাচ্ছিস|খেয়েছেন:খেয়েছো,খেয়েছ,খেয়েছিস|খাবেন:খাবে,খাবি|খেলেন:খেলে,খেলি|"
                        + "পড়ুন:পড়ো,পড়িস|পড়ছেন:পড়ছো,পড়ছ|পড়েছেন:পড়েছো,পড়েছ|পড়বেন:পড়বে,পড়বি|বসুন:বসো,বসিস|বসছেন:বসছো,বসছ|বসেছেন:বসেছো,বসেছ|বসবেন:বসবে|"
                        + "চলুন:চলো,চলিস|চলবেন:চলবে|ফিরুন:ফিরো|ফিরবেন:ফিরবে|খুলুন:খোলো,খুলিস|খুলবেন:খুলবে|ধরুন:ধরো,ধরিস|ধরবেন:ধরবে|"
                        + "বুঝুন:বোঝো|বুঝছেন:বুঝছো,বুঝছ|বুঝেছেন:বুঝেছো,বুঝেছ|বুঝবেন:বুঝবে|ভাবুন:ভাবো,ভাবিস|ভাবছেন:ভাবছো,ভাবছ|ভেবেছেন:ভেবেছো,ভেবেছ|ভাববেন:ভাববে|"
                        + "শিখুন:শেখো|শিখবেন:শিখবে|দেখান:দেখাও|দেখাবেন:দেখাবে|বোঝান:বোঝাও|বোঝাবেন:বোঝাবে|থামান:থামাও|চালান:চালাও|চালাবেন:চালাবে|উঠুন:ওঠো|নামুন:নামো|হাসুন:হাসো|ভালোবাসুন:ভালোবাসো");
        f2c2V.put("জানেন", "জানো"); f2c2V.put("পারেন", "পারো"); f2c2V.put("থাকেন", "থাকো");
        f2c3V.putAll(RamblerBanglaAiSettings.kvMap("করবেন=করবে|করলেন=করল|বলবেন=বলবে|বললেন=বলল|যাবেন=যাবে|গেলেন=গেল|আসবেন=আসবে|এলেন=এল|দেবেন=দেবে|দিবেন=দিবে|নেন=নেয়|নিচ্ছেন=নিচ্ছে|নিয়েছেন=নিয়েছে|নেবেন=নেবে|থাকবেন=থাকবে|পারবেন=পারবে|হবেন=হবে|খাবেন=খাবে|পাঠাবেন=পাঠাবে|পাঠিয়েছেন=পাঠিয়েছে"));
        Map<String, String> sym3 = RamblerBanglaAiSettings.kvMap("আছেন=আছে|ছিলেন=ছিল|করেন=করে|করছেন=করছে|করেছেন=করেছে|বলছেন=বলছে|বলেছেন=বলেছে|যান=যায়|যাচ্ছেন=যাচ্ছে|গিয়েছেন=গেছে|আসেন=আসে|আসছেন=আসছে|এসেছেন=এসেছে|দেন=দেয়|দিচ্ছেন=দিচ্ছে|দিয়েছেন=দিয়েছে|থাকেন=থাকে|থাকছেন=থাকছে|পারেন=পারে|হয়েছেন=হয়েছে");
        f2c3V.putAll(sym3); for (Map.Entry<String, String> e : sym3.entrySet()) t2fV.put(e.getValue(), e.getKey());
        t2fV.put("বলে", "বলেন");
        CASUAL_TO_FORMAL_PRONOUNS = Collections.unmodifiableMap(c2fP); FORMAL_TO_CASUAL_PRONOUNS = Collections.unmodifiableMap(f2cP);
        CASUAL_TO_FORMAL_VERBS = Collections.unmodifiableMap(c2fV); FORMAL_TO_CASUAL_2ND_VERBS = Collections.unmodifiableMap(f2c2V);
        FORMAL_TO_CASUAL_3RD_VERBS = Collections.unmodifiableMap(f2c3V); THIRD_TO_FORMAL_VERBS = Collections.unmodifiableMap(t2fV);
    }

    private static void populatePairedGroups(Map<String, String> c2f, Map<String, String> f2c, String spec) {
        for (String group : spec.split("\\|")) {
            int colon = group.indexOf(':'); String f = group.substring(0, colon); String[] cs = group.substring(colon + 1).split(",");
            f2c.put(f, cs[0]); for (String c : cs) c2f.put(c, f);
        }
    }

    private static final Set<String> SECOND_OR_HONORIFIC_PRONOUNS = RamblerBanglaAiSettings.wordSet("তুমি তোমার তোমাকে তোমায় তোমরা তোমাদের তুই তোর তোকে তোরা তোদের আপনি আপনার আপনাকে আপনারা আপনাদের উনি উনার উনাকে উনারা উনাদের তিনি তাঁর তাঁকে তাঁরা তাঁদের স্যার ম্যাডাম জনাব"),
            FORMAL_SECOND_PRONOUNS = RamblerBanglaAiSettings.wordSet("আপনি আপনার আপনাকে আপনারা আপনাদের আপনিও আপনিই আপনারও আপনাকেও স্যার ম্যাডাম জনাব"),
            SECOND_PERSON_PRONOUNS = RamblerBanglaAiSettings.wordSet("তুমি তোমার তোমাকে তোমায় তোমরা তোমাদের তুমিও তুমিই তোমারও তোমাকেও তুই তোর তোকে তোরা তোদের আপনি আপনার আপনাকে আপনারা আপনাদের আপনিও আপনিই আপনারও আপনাকেও স্যার ম্যাডাম জনাব"),
            TUI_PRONOUNS = RamblerBanglaAiSettings.wordSet("তুই তোর তোকে তোরা তোদের"),
            FIRST_PERSON_SUBJECT_PRONOUNS = RamblerBanglaAiSettings.wordSet("আমি আমরা আমিও আমিই আমরাও আমরাই"),
            FIRST_PERSON_POSSESSIVES = RamblerBanglaAiSettings.wordSet("আমার আমাদের"),
            THIRD_ORDINARY_PRONOUNS = RamblerBanglaAiSettings.wordSet("সে তারা এরা ওরা"),
            THIRD_HONORIFIC_PRONOUNS = RamblerBanglaAiSettings.wordSet("উনি উনার উনাকে উনারা উনাদের তিনি তাঁর তাঁকে তাঁরা তাঁদের"),
            INANIMATE_SUBJECTS = RamblerBanglaAiSettings.wordSet("বৃষ্টি সমস্যা কাজটা কাজ সময় দেরি ভালো খারাপ ঠিক এটা ওটা সেটা কিছু সব লাভ ক্ষতি অসুবিধা দরকার প্রয়োজন পরীক্ষা কলম বই টাকা খবর দিন"),
            AMBIGUOUS_BE_LE_VERBS = RamblerBanglaAiSettings.wordSet("হবে লাগবে চলবে পড়বে মিলবে থাকবে হলে করলে গেলে বললে দিলে নিলে দেখলে আসলে এলে থাকলে পারলে চাইলে"),
            CONDITIONAL_ONLY_LE = RamblerBanglaAiSettings.wordSet("হলে সম্ভব চাইলে"),
            FIRST_PERSON_VERBS = RamblerBanglaAiSettings.wordSet("করি করছি করেছি করব করবো করলাম করতাম করছিলাম করেছিলাম বলি বলছি বলেছি বলব বলবো বললাম বলতাম বলছিলাম বলেছিলাম যাই যাচ্ছি গিয়েছি যাব যাবো গেলাম যাচ্ছিলাম গিয়েছিলাম আসি আসছি এসেছি আসব আসবো এলাম আসলাম আসছিলাম এসেছিলাম দেখি দেখছি দেখেছি দেখব দেখবো দেখলাম দেখতাম দেখছিলাম জানি জানছি জেনেছি জানাব জানাবো জানাই জানাচ্ছি জানিয়েছি পারি পারছি পেরেছি পারব পারবো পারলাম পারতাম থাকি থাকছি থেকেছি থাকব থাকবো থাকলাম থাকতাম শুনি শুনছি শুনেছি শুনব শুনবো শুনলাম শুনতাম নিই নিচ্ছি নিয়েছি নেব নেবো নিব নিবো নিলাম দিই দিচ্ছি দিয়েছি দেব দেবো দিব দিবো দিলাম লিখি লিখছি লিখেছি লিখব লিখবো লিখলাম পাঠাই পাঠাচ্ছি পাঠিয়েছি পাঠাব পাঠাবো পাঠালাম রাখি রাখছি রেখেছি রাখব রাখবো রাখলাম আছি ছিলাম হই হচ্ছি হয়েছি হব হবো হলাম হতাম খাই খাচ্ছি খেয়েছি খাব খাবো খেলাম পড়ি পড়ছি পড়েছি পড়ব পড়বো পড়লাম বসি বসছি বসেছি বসব বসবো বসলাম চলি বুঝি ভাবি চাই পাই গাই শিখি খুলি ধরি উঠি নামি হাসি ভালোবাসি কাটাই কাটাচ্ছি কাটিয়েছি করিও"),
            PROTECTED_NOUN_HOMOGRAPHS = RamblerBanglaAiSettings.wordSet("মান দান পান কাজ গান কান ধান স্থান প্রাণ টান বান শান জান নাম দাম সারাদিন দিনরাত"),
            DAY_NOUN_MODIFIERS = RamblerBanglaAiSettings.wordSet("ভালো খারাপ সুন্দর শুভ মঙ্গল দারুণ কঠিন কষ্টের আনন্দের দুঃখের নতুন পুরনো পুরোনো আগের পরের শেষ প্রথম দ্বিতীয় তৃতীয় গত আগামী আসন্ন চলতি এই ওই সেই প্রতি প্রত্যেক সারা কয়েক অনেক কিছু সব কত কোন কোনো অন্য অন্যান্য এমন তেমন বড় ছোট দীর্ঘ সেরা প্রিয় চমৎকার মজার ব্যস্ত বিশেষ গুরুত্বপূর্ণ একটি একটা এক দুই তিন চার পাঁচ ছয় সাত আট নয় দশ এগারো বারো পনেরো বিশ ত্রিশ শত হাজার দেড় আড়াই দুইটা সাতটা রবিবার সোমবার মঙ্গলবার বুধবার বৃহস্পতিবার শুক্রবার শনিবার"),
            DAY_NOUN_FOLLOWERS = RamblerBanglaAiSettings.wordSet("পর পরে আগে ধরে যাবৎ ব্যাপী ভরে কেটে কাটে কাটছে কাটবে কাটুক যায় যাচ্ছে গেল গেলে আসে আসছে ছিল হয় হলো হল হবে থাকবে ভালো খারাপ রাত মতো থেকে পর্যন্ত শেষে শুরুতে"),
            DIN_VERB_PREV_CUES = RamblerBanglaAiSettings.wordSet("করে দিয়ে নিয়ে এনে পাঠিয়ে বলে জানিয়ে লিখে রেখে খুলে বুঝিয়ে দেখিয়ে বানিয়ে ছেড়ে নামিয়ে উঠিয়ে তুলে ধরে সাজিয়ে গুছিয়ে জমা আমাকে আমাদের তাকে উনাকে ওকে কল মিসডকল সময় সুযোগ উত্তর জবাব খবর তথ্য ছবি লিংক ঠিকানা নম্বর নাম্বার পানি জল চা ভাত খাবার ওষুধ টাকা বই কলম কাগজ হাত মন ধ্যান মনোযোগ"),
            FOOD_OR_EAT_PREV = RamblerBanglaAiSettings.wordSet("ভাত চা নাস্তা খাবার ফল পানি জল ওষুধ মিষ্টি মাছ মাংস ডিম রুটি বিস্কুট একটু সবাই ভালোভাবে"),
            NON_VERB_BI_WORDS = RamblerBanglaAiSettings.wordSet("চাবি দাবি ভাবি পাঞ্জাবি মুরব্বি আরবি আর্বি জলছবি রবি ছবি কবি নবি লবি বেবি হবি সুবি"),
            NON_VERB_BE_WORDS = RamblerBanglaAiSettings.wordSet("তবে সবে কবে হিসাবে জবাবে অভাবে প্রভাবে ক্লাবে সাহেবে নীরবে গৌরবে বাস্তবে অবয়বে অনুভবে উৎসবে সৌরভে আসবাবে স্বভাবে প্রস্তাবে"),
            NON_VERB_LI_WORDS = RamblerBanglaAiSettings.wordSet("বাঙালি নেপালি সোনালি রুপালি খালি বালি মালি ডালি তালি গালি কালি থালি পাগলি শেফালি বর্ণালি অঞ্জলি কাকলি গুলি ধূলি তুলি মৌলি টলি হরতালি বিজলি"),
            NON_VERB_LE_WORDS = RamblerBanglaAiSettings.wordSet("ছেলে সকালে বিকেলে দুপুরে রাতে হোটেলে স্কুলে কলেজে ফাইলে টেবিলে মোবাইলে ইমেইলে আসলে বিফলে অকালে সকলে কৌশলে দলে ফলে বদলে নকলে আঁচলে অঞ্চলে জঙ্গলে মঙ্গলে ভুলে মিলে"),
            BN_HESITATION_SINGLETONS = RamblerBanglaAiSettings.wordSet("উম আহ অ্যাঁ হুঁ"),
            O_FOLLOWING_VERBS = RamblerBanglaAiSettings.wordSet("আসে আসছে এসেছে আসবে যায় যাচ্ছে গেছে যাবে করে করছে করেছে করবে বলে বলছে বলেছে বলবে দেয় দিচ্ছে দিয়েছে দেবে দিবে নেয় নিচ্ছে নিয়েছে নেবে থাকে থাকছে থাকবে পারে পারছে পারবে দেখে দেখছে দেখেছে দেখবে জানে খায় খাচ্ছে খেয়েছে খাবে পড়ে পড়ছে পড়েছে পড়বে হয় হচ্ছে হয়েছে আছে ছিল এখন আজ কাল খুব ভালো না"),
            O_CLAUSE_STARTERS = RamblerBanglaAiSettings.wordSet("যে যদি কিন্তু কারণ তাহলে আসলে তবে এখন এবং আর"),
            NON_VERB_UN_WORDS = RamblerBanglaAiSettings.wordSet("আগুন বেগুন সাবুন মামুন হারুন তরুণ করুণ ফাল্গুন জুন শগুন দ্বিগুণ তিনগুণ নতুন ধুন গুণ চুন"),
            NON_VERB_BEN_WORDS = RamblerBanglaAiSettings.wordSet("ওভেন সেভেন ইলেভেন হ্যাভেন ড্রাইভেন হোসেন মোহসেন রুবেন রোবেন কার্বেন বেন"),
            ASLE_KEEP_PREV = RamblerBanglaAiSettings.wordSet("তুমি আপনি সে ও উনি তিনি তুই কেউ সবাই ভাই বন্ধু কাল আজ পরে এখন এখানে বাসায় বাড়িতে অফিসে"),
            MANE_KEEP_PREV = RamblerBanglaAiSettings.wordSet("এর তার এটার কথার শব্দের বাক্যের"), MANE_KEEP_NEXT = RamblerBanglaAiSettings.wordSet("কী কি হলো হল হয় নেই আছে বোঝায় করো করেন"),
            STOPWORDS = RamblerBanglaAiSettings.wordSet("আমি আমরা তুমি তোমরা আপনি আপনারা সে তারা ও ওরা উনি এটা ওটা সেটা এই ওই সেই যে যার যা কি কী কে কেন আর এবং বা কিন্তু তবে যদি তাহলে কারণ জন্য থেকে দিয়ে করে হয় হয়েছে হবে আছে নেই না নি তো একটা একটি কিছু সব অনেক খুব আরও এখন তার এর তা হলো ছিল বলে the a an is are was were be been to of and or in on at for with this that it i you we they");

    private static final String[][] SHORTER_REPLACEMENTS = {
            {"এই মুহূর্তে", "এখন"}, {"খুব শীঘ্রই", "শীঘ্রই"}, {"খুব তাড়াতাড়ি", "দ্রুত"}, {"যত তাড়াতাড়ি সম্ভব", "দ্রুত"},
            {"অনেক অনেক ধন্যবাদ", "অসংখ্য ধন্যবাদ"}, {"অসংখ্য অসংখ্য ধন্যবাদ", "অসংখ্য ধন্যবাদ"},
            {"যদি সম্ভব হয় তাহলে", "সম্ভব হলে"}, {"যদি সম্ভব হয়", "সম্ভব হলে"}, {"দয়া করে আমাকে একটু", "দয়া করে"},
            {"কোনো ধরনের কোনো", "কোনো"}, {"সব কিছু মিলিয়ে", "সব মিলিয়ে"}, {"এই কারণেই", "তাই"}, {"সেই জন্যই", "তাই"}
    };

    /** Result of an on-device rewrite invocation. */
    public static final class RewriteResult {
        public final String original, rewritten, mode; public final boolean changed, usedLlm; public final long elapsedMs;
        public RewriteResult(String o, String rw, String m, boolean ch, long ms) {
            this(o, rw, m, ch, ms, false);
        }
        public RewriteResult(String o, String rw, String m, boolean ch, long ms, boolean usedLlm) {
            original = o == null ? "" : o; rewritten = rw == null ? "" : rw; mode = m == null ? MODE_PROOFREAD : m;
            changed = ch; elapsedMs = Math.max(0L, ms); this.usedLlm = usedLlm;
        }
    }

    private RamblerBanglaRewriteEngine() {}

    static void setLlmRunnerForTesting(LlmRunner r) { llmRunnerForTesting = r; }

    public static String displayModeLabel(String mode) {
        return switch (RamblerBanglaAiSettings.normalizeRewriteMode(mode)) {
            case MODE_FORMAL -> "Formal"; case MODE_CASUAL -> "Casual"; case MODE_SHORTER -> "Shorter";
            case MODE_SUMMARIZE -> "Summarize"; case MODE_DRAFT_REPLY -> "Draft reply"; default -> "Proofread";
        };
    }

    public static RewriteResult rewrite(Context ctx, String text, String mode) {
        long t0 = System.nanoTime(); String normMode = RamblerBanglaAiSettings.normalizeRewriteMode(mode);
        if (text == null || text.trim().isEmpty()) { String orig = text == null ? "" : text; return new RewriteResult(orig, orig, normMode, false, (System.nanoTime() - t0) / 1_000_000L); }
        if (MODE_DRAFT_REPLY.equals(normMode)) {
            return draftReplyDeterministic(ctx, text, text, t0);
        }
        String originalNfc = Normalizer.normalize(text, Normalizer.Form.NFC); Set<String> protectedWords = loadProtectedUserWords(ctx);
        RamblerWritingStyleStore.StyleSnapshot style = RamblerWritingStyleStore.snapshot(ctx);
        ArrayList<String> entities = new ArrayList<>(); String masked = originalNfc;
        for (Pattern p : ENTITY_PATTERNS) masked = maskPatternWithDelims(masked, p, entities, SENTINEL_START, SENTINEL_END);
        String out = switch (normMode) {
            case MODE_FORMAL -> rewriteFormal(masked, protectedWords); case MODE_CASUAL -> rewriteCasual(masked, protectedWords);
            case MODE_SHORTER -> rewriteShorter(masked, protectedWords); case MODE_SUMMARIZE -> rewriteSummarize(masked, protectedWords);
            default -> proofreadMasked(masked, protectedWords, true);
        };
        out = applyStyleToDeterministicRewrite(out, normMode, style, protectedWords);
        String finalText = Normalizer.normalize(unmaskWithDelims(out, entities, SENTINEL_START, SENTINEL_END), Normalizer.Form.NFC).trim();
        if (finalText.isEmpty() && !originalNfc.trim().isEmpty()) finalText = originalNfc.trim();
        return new RewriteResult(text, finalText, normMode, !finalText.equals(text), (System.nanoTime() - t0) / 1_000_000L);
    }

    /**
     * Rewrites or drafts a reply off the main thread using the opt-in on-device GGUF LLM when enabled
     * and installed, falling back seamlessly to deterministic {@link #rewrite(Context, String, String)}
     * (or {@link RamblerBanglaSmartReplyEngine#generateReplies(Context, String)} for {@link #MODE_DRAFT_REPLY}).
     */
    public static void rewriteWithOptionalLlm(Context ctx, String text, String incomingContext, String mode, Consumer<RewriteResult> onResult) {
        if (onResult == null) return;
        long t0 = System.nanoTime();
        String normMode = RamblerBanglaAiSettings.normalizeRewriteMode(mode);
        String safeText = text == null ? "" : text, safeIncoming = incomingContext == null ? "" : incomingContext;
        boolean isDraft = MODE_DRAFT_REPLY.equals(normMode);
        String primaryInput = isDraft ? (safeIncoming.trim().isEmpty() ? safeText : safeIncoming) : safeText;
        if (ctx == null || primaryInput.trim().isEmpty()
                || RamblerTextPipeline.isManualIncognitoActive()
                || RamblerTextPipeline.isActiveEditorSensitiveOrIncognito()) {
            postToMain(onResult, fallbackResult(ctx, safeText, safeIncoming, normMode, t0));
            return;
        }
        RamblerBanglaAiSettings.Snapshot ai = RamblerBanglaAiSettings.snapshot(ctx);
        if (!ai.neuralLlmEnabled) {
            postToMain(onResult, fallbackResult(ctx, safeText, safeIncoming, normMode, t0));
            return;
        }
        RamblerDirectAsrModelManager.ModelPackDescriptor pack = RamblerOfflineModelCatalog.resolveInstalledLlmPack(ctx, ai.preferredLlmPackId);
        if (pack == null || !hasSufficientMemoryForLlm(ctx, pack)) {
            postToMain(onResult, fallbackResult(ctx, safeText, safeIncoming, normMode, t0));
            return;
        }
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        runOnLlmExecutor(() -> {
            RewriteResult result;
            try {
                String nfcPrimary = Normalizer.normalize(primaryInput, Normalizer.Form.NFC);
                String nfcNotes = (isDraft && !safeText.trim().isEmpty() && !safeIncoming.trim().isEmpty())
                        ? Normalizer.normalize(safeText, Normalizer.Form.NFC) : "";
                ArrayList<String> sharedEntities = new ArrayList<>();
                String maskedPrimaryStr = maskEntitiesInto(nfcPrimary, sharedEntities);
                String maskedNotesStr = nfcNotes.isEmpty() ? "" : maskEntitiesInto(nfcNotes, sharedEntities);
                MaskedText masked = new MaskedText(maskedPrimaryStr, Collections.unmodifiableList(sharedEntities));
                String systemPrompt = buildLlmSystemPrompt(appCtx, normMode);
                String userPrompt = isDraft
                        ? (!maskedNotesStr.isEmpty()
                                ? "Incoming message: " + maskedPrimaryStr + "\nDraft intent/notes: " + maskedNotesStr
                                : "Incoming message: " + maskedPrimaryStr)
                        : maskedPrimaryStr;
                int maxTokens = MODE_SUMMARIZE.equals(normMode) ? 192
                        : (isDraft ? 96 : (MODE_SHORTER.equals(normMode)
                                ? Math.min(128, Math.max(48, nfcPrimary.length()))
                                : Math.min(256, Math.max(64, nfcPrimary.length() * 2))));
                float temperature = (MODE_PROOFREAD.equals(normMode) || MODE_SHORTER.equals(normMode)) ? 0.15f
                        : (MODE_SUMMARIZE.equals(normMode) ? 0.2f : 0.35f);
                String raw = invokeLlm(appCtx, pack.id, systemPrompt, userPrompt, maxTokens, temperature);
                boolean requireBn = isDraft || GboardRamblerPayloadCodec.containsBengali(nfcPrimary);
                boolean requireAllEntities = !isDraft && !MODE_SUMMARIZE.equals(normMode);
                boolean singleParagraph = !MODE_SUMMARIZE.equals(normMode);
                int maxOutLen = (MODE_SUMMARIZE.equals(normMode) || isDraft)
                        ? 800 : Math.max(400, nfcPrimary.length() * 4);
                String cleaned = sanitizeLlmOutput(raw, masked, requireBn, requireAllEntities, maxOutLen, singleParagraph);
                if (cleaned == null || cleaned.isEmpty()) {
                    result = fallbackResult(appCtx, safeText, safeIncoming, normMode, t0);
                } else {
                    if (MODE_FORMAL.equals(normMode) || MODE_CASUAL.equals(normMode)) {
                        cleaned = polishLlmRegister(appCtx, cleaned, MODE_FORMAL.equals(normMode));
                    }
                    result = new RewriteResult(safeText, cleaned, normMode, !cleaned.equals(safeText),
                            (System.nanoTime() - t0) / 1_000_000L, true);
                }
            } catch (Throwable ignored) {
                result = fallbackResult(appCtx, safeText, safeIncoming, normMode, t0);
            }
            postToMain(onResult, result);
        });
    }

    private static RewriteResult fallbackResult(Context ctx, String text, String incomingContext, String normMode, long t0) {
        if (MODE_DRAFT_REPLY.equals(normMode)) {
            String src = (incomingContext != null && !incomingContext.trim().isEmpty()) ? incomingContext : text;
            return draftReplyDeterministic(ctx, text, src, t0);
        }
        return rewrite(ctx, text, normMode);
    }

    private static RewriteResult draftReplyDeterministic(Context ctx, String originalText, String contextSource, long t0) {
        String orig = originalText == null ? "" : originalText;
        String src = contextSource == null ? "" : contextSource;
        if (src.trim().isEmpty()) {
            return new RewriteResult(orig, orig, MODE_DRAFT_REPLY, false, (System.nanoTime() - t0) / 1_000_000L, false);
        }
        List<RamblerBanglaSmartReplyEngine.ReplySuggestion> replies = RamblerBanglaSmartReplyEngine.generateReplies(ctx, src);
        String draft = "";
        if (replies != null) {
            for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : replies) {
                if (r != null && RamblerBanglaSmartReplyEngine.TONE_POLITE.equals(r.tone) && !r.replyText.trim().isEmpty()) {
                    draft = r.replyText.trim();
                    break;
                }
            }
            if (draft.isEmpty()) {
                for (RamblerBanglaSmartReplyEngine.ReplySuggestion r : replies) {
                    if (r != null && !r.replyText.trim().isEmpty()) {
                        draft = r.replyText.trim();
                        break;
                    }
                }
            }
        }
        draft = draft.isEmpty() ? orig.trim() : Normalizer.normalize(draft, Normalizer.Form.NFC).trim();
        return new RewriteResult(orig, draft, MODE_DRAFT_REPLY, !draft.equals(orig), (System.nanoTime() - t0) / 1_000_000L, false);
    }

    static MaskedText maskEntitiesForLlm(String input) {
        ArrayList<String> entities = new ArrayList<>();
        String masked = maskEntitiesInto(input, entities);
        return new MaskedText(masked, Collections.unmodifiableList(entities));
    }

    private static String maskEntitiesInto(String input, List<String> entities) {
        String nfc = input == null ? "" : Normalizer.normalize(input, Normalizer.Form.NFC);
        int baseIdx = entities.size();
        ArrayList<String> local = new ArrayList<>();
        String masked = nfc;
        for (Pattern p : ENTITY_PATTERNS) masked = maskPatternWithDelims(masked, p, local, SENTINEL_START, SENTINEL_END);
        if (local.isEmpty()) return masked;
        entities.addAll(local);
        StringBuilder sb = new StringBuilder(masked.length() + local.size() * 8);
        for (int n = masked.length(), i = 0; i < n; i++) {
            char c = masked.charAt(i);
            if (c == SENTINEL_START) {
                int end = masked.indexOf(SENTINEL_END, i + 1);
                if (end > i + 1) {
                    int localIdx = Integer.parseInt(masked.substring(i + 1, end));
                    sb.append("__ENT_").append(baseIdx + localIdx).append("__");
                    i = end;
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    static String buildLlmSystemPrompt(Context ctx, String normMode) {
        String mode = RamblerBanglaAiSettings.normalizeRewriteMode(normMode);
        boolean includeRegister = !MODE_FORMAL.equals(mode) && !MODE_CASUAL.equals(mode);
        String styleHint = describeStyleHint(RamblerWritingStyleStore.snapshot(ctx), includeRegister);
        String task = switch (mode) {
            case MODE_FORMAL -> "Rewrite in polite, formal Bangladeshi Bangla using আপনি register. Expand informal English contractions.\n"
                    + "Example:\nInput: তুমি কালকে আসো।\nOutput: আপনি আগামীকাল আসবেন।";
            case MODE_CASUAL -> "Rewrite in natural, friendly casual Bangladeshi Bangla using তুমি register.\n"
                    + "Example:\nInput: আপনি কখন আসবেন?\nOutput: তুমি কখন আসবে?";
            case MODE_SHORTER -> "Make the message shorter and clearer while keeping all facts.\n"
                    + "Example:\nInput: আসলে একটা কথা বলার ছিল যে আমি এই মুহূর্তে দ্রুত আসছি।\nOutput: আমি এখন দ্রুত আসছি।";
            case MODE_SUMMARIZE -> "Summarize concisely in Bangladeshi Bangla (use '• ' bullets if 4+ sentences).\n"
                    + "Example:\nInput: আজ সকালে অফিসে মিটিং আছে। বাজেট ও সময়সূচি ঠিক করা হবে।\nOutput: আজ সকালে অফিসের মিটিংয়ে বাজেট ও সময়সূচি ঠিক হবে।";
            case MODE_DRAFT_REPLY -> "Write one natural, polite Bangladeshi Bangla reply ready to send.\n"
                    + "Example:\nInput: Incoming message: আজকে কখন মিটিং হবে?\nOutput: আজ বিকেলে মিটিং হবে, সময় নিশ্চিত করে জানাচ্ছি।";
            default -> "Proofread spelling, spacing, and punctuation in Bangladeshi Bangla without changing meaning.\n"
                    + "Example:\nInput: আমি আমি ভালো আছি .\nOutput: আমি ভালো আছি।";
        };
        return "You are an offline Bangladeshi Bangla writing assistant. " + task
                + (styleHint.isEmpty() ? "" : (" " + styleHint))
                + " Preserve every placeholder token like __ENT_0__ verbatim. Output ONLY the final text with no preamble, quotes, or markdown fences.";
    }

    static String describeStyleHint(RamblerWritingStyleStore.StyleSnapshot st) {
        return describeStyleHint(st, true);
    }

    static String describeStyleHint(RamblerWritingStyleStore.StyleSnapshot st, boolean includeRegister) {
        if (st == null || !st.hasData()) {
            return includeRegister
                    ? "Use natural balanced register and Bangla dari (।) punctuation."
                    : "Prefer Bangla dari (।) punctuation.";
        }
        StringBuilder sb = new StringBuilder();
        if (includeRegister) {
            sb.append(switch (st.dominantRegister) {
                case "formal" -> "User style prefers formal আপনি register.";
                case "casual_tumi" -> "User style prefers casual তুমি register.";
                case "casual_tui" -> "User style prefers casual তুই register.";
                default -> "User style uses balanced register.";
            });
        }
        if (sb.length() > 0) sb.append(' ');
        sb.append((st.periodCount > st.dariCount && st.periodCount > st.bareCount)
                ? "Prefer period (.) sentence endings."
                : ((st.bareCount > st.dariCount && st.bareCount > st.periodCount)
                        ? "Prefer minimal trailing punctuation."
                        : "Prefer Bangla dari (।) sentence endings."));
        if (st.avgWordsPerSentence > 0f) {
            if (st.avgWordsPerSentence <= 6.0f) {
                sb.append(String.format(Locale.US, " Keep phrasing brief (~%.1f words/sentence).", st.avgWordsPerSentence));
            } else if (st.avgWordsPerSentence >= 12.0f) {
                sb.append(String.format(Locale.US, " Detailed sentences are fine (~%.1f words/sentence).", st.avgWordsPerSentence));
            } else {
                sb.append(String.format(Locale.US, " Match medium sentence length (~%.1f words/sentence).", st.avgWordsPerSentence));
            }
        }
        if (st.bnDigitCount > 0L || st.asciiDigitCount > 0L) {
            if (st.bnDigitCount > st.asciiDigitCount) sb.append(" Prefer Bengali digits (০-৯).");
            else if (st.asciiDigitCount > st.bnDigitCount) sb.append(" Prefer ASCII digits (0-9).");
        }
        if (st.pureBnCount > 0L || st.mixedCount > 0L) {
            if (st.mixedCount > st.pureBnCount) sb.append(" Bangla-English mixed phrasing is natural.");
            else if (st.pureBnCount > st.mixedCount) sb.append(" Prefer pure Bangla wording.");
        }
        if (st.promotedPhrases != null && !st.promotedPhrases.isEmpty()) {
            ArrayList<String> top = new ArrayList<>(3);
            for (RamblerWritingStyleStore.PhraseEntry e : st.promotedPhrases) {
                if (e == null || e.phrase == null) continue;
                String clean = sanitizePromptPhrase(e.phrase);
                if (!clean.isEmpty()) top.add(clean);
                if (top.size() >= 3) break;
            }
            if (!top.isEmpty()) sb.append(" Favorite phrases: ").append(String.join(", ", top)).append('.');
        }
        return sb.toString().trim();
    }

    private static String sanitizePromptPhrase(String raw) {
        String s = Normalizer.normalize(raw, Normalizer.Form.NFC)
                .replaceAll("<\\|[^|>]{0,48}\\|>", "")
                .replaceAll("[\\r\\n\\t`\"'<>]+", " ")
                .replace("__", "")
                .replaceAll("\\s{2,}", " ")
                .trim();
        if (s.length() > 32) s = s.substring(0, 32).trim();
        return s;
    }

    static String sanitizeLlmOutput(String raw, MaskedText masked, boolean requireBengali, boolean requireAllEntities, int maxLen) {
        return sanitizeLlmOutput(raw, masked, requireBengali, requireAllEntities, maxLen, false);
    }

    static String sanitizeLlmOutput(String raw, MaskedText masked, boolean requireBengali, boolean requireAllEntities, int maxLen, boolean singleParagraph) {
        if (raw == null) return null;
        String s = raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (s.isEmpty()) return null;
        Matcher fence = LLM_CODE_FENCE.matcher(s);
        if (fence.matches()) s = fence.group(1).trim();
        s = LLM_PREAMBLE.matcher(s).replaceFirst("").trim();
        if (singleParagraph) {
            s = LLM_INLINE_NOTE_RE.matcher(s).replaceFirst("").trim();
            String first = "";
            for (String p : LLM_PARAGRAPH_SPLIT.split(s)) {
                String t = p.trim();
                if (!t.isEmpty()) { first = t; break; }
            }
            s = first;
        }
        if (s.length() >= 2) {
            char f = s.charAt(0), l = s.charAt(s.length() - 1);
            if ((f == '"' && l == '"') || (f == '\u201C' && l == '\u201D')) s = s.substring(1, s.length() - 1).trim();
        }
        if (s.isEmpty() || s.length() > maxLen) return null;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\t' && c != '\r') return null;
        }
        if (masked != null) {
            if (requireAllEntities && !masked.allPlaceholdersPreserved(s)) return null;
            s = masked.unmaskStrict(s);
            if (s == null) return null;
        }
        s = Normalizer.normalize(s, Normalizer.Form.NFC).trim();
        if (s.isEmpty()) return null;
        if (requireBengali && !GboardRamblerPayloadCodec.containsBengali(s)) return null;
        return s;
    }

    private static String polishLlmRegister(Context ctx, String text, boolean toFormal) {
        if (text == null || text.isEmpty() || !GboardRamblerPayloadCodec.containsBengali(text)) return text;
        Set<String> safe = loadProtectedUserWords(ctx);
        ArrayList<String> entities = new ArrayList<>();
        String masked = text;
        for (Pattern p : ENTITY_PATTERNS) masked = maskPatternWithDelims(masked, p, entities, SENTINEL_START, SENTINEL_END);
        String polished = transformBanglaRegister(masked, toFormal, safe);
        String out = Normalizer.normalize(unmaskWithDelims(polished, entities, SENTINEL_START, SENTINEL_END), Normalizer.Form.NFC).trim();
        return out.isEmpty() ? text : out;
    }

    private static String applyStyleToDeterministicRewrite(String out, String normMode, RamblerWritingStyleStore.StyleSnapshot style, Set<String> safe) {
        if (out == null || out.isEmpty() || style == null || !style.hasData()) return out;
        String work = out;
        if (MODE_SHORTER.equals(normMode) || MODE_SUMMARIZE.equals(normMode)) {
            if ("formal".equals(style.dominantRegister)) work = transformBanglaRegister(work, true, safe);
            else if ("casual_tumi".equals(style.dominantRegister) || "casual_tui".equals(style.dominantRegister)) {
                work = transformBanglaRegister(work, false, safe);
            }
        }
        boolean hasBn = GboardRamblerPayloadCodec.containsBengali(work);
        if (hasBn) {
            if (style.bnDigitCount >= 3L && style.bnDigitCount >= style.asciiDigitCount * 2L) work = convertDigitsOutsideSentinels(work, true);
            else if (style.asciiDigitCount >= 3L && style.asciiDigitCount >= style.bnDigitCount * 2L) work = convertDigitsOutsideSentinels(work, false);
        }
        if (style.periodCount > style.dariCount && style.periodCount > style.bareCount && hasBn) {
            work = work.replace('\u0964', '.');
        } else if (style.bareCount > style.dariCount && style.bareCount > style.periodCount) {
            work = stripTrailingLinePunct(work);
        } else if (style.dariCount > style.periodCount && style.dariCount > style.bareCount && hasBn) {
            work = normalizeSentencePeriodsToDari(work);
        }
        return work;
    }

    private static String convertDigitsOutsideSentinels(String text, boolean toBengali) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        boolean inSentinel = false;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c == SENTINEL_START || c == LOCAL_SENTINEL_START) { inSentinel = true; sb.append(c); continue; }
            if (inSentinel) {
                sb.append(c);
                if (c == SENTINEL_END || c == LOCAL_SENTINEL_END) inSentinel = false;
                continue;
            }
            if (toBengali && c >= '0' && c <= '9') {
                char prev = i > 0 ? text.charAt(i - 1) : 0, next = i + 1 < n ? text.charAt(i + 1) : 0;
                boolean adjAscii = (prev >= 'A' && prev <= 'Z') || (prev >= 'a' && prev <= 'z')
                        || (next >= 'A' && next <= 'Z') || (next >= 'a' && next <= 'z');
                sb.append(adjAscii ? c : (char) ('\u09E6' + (c - '0')));
            } else if (!toBengali && c >= '\u09E6' && c <= '\u09EF') {
                sb.append((char) ('0' + (c - '\u09E6')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String stripTrailingLinePunct(String text) {
        String[] lines = text.split("\\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String t = lines[i].trim();
            if (!t.isEmpty()) {
                char last = t.charAt(t.length() - 1);
                if (last == '\u0964' || (last == '.' && (t.length() < 2 || t.charAt(t.length() - 2) != '.'))) {
                    lines[i] = t.substring(0, t.length() - 1).trim();
                }
            }
        }
        return String.join("\n", lines);
    }

    static boolean hasSufficientMemoryForLlm(Context ctx, RamblerDirectAsrModelManager.ModelPackDescriptor pack) {
        if (ctx == null || pack == null) return false;
        long totalMb = RamblerOfflineModelCatalog.queryDeviceTotalRamMb(ctx);
        if (!RamblerOfflineModelCatalog.fitsDeviceRam(pack, totalMb)) return false;
        try {
            ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
                am.getMemoryInfo(mi);
                if (mi.lowMemory) return false;
                if (mi.availMem > 0L) {
                    long minAvailMb = isLargerLlmPack(pack.id) ? 850L : 450L;
                    long availMb = mi.availMem / (1024L * 1024L);
                    if (availMb < minAvailMb) return false;
                }
            }
        } catch (Throwable ignored) {}
        return true;
    }

    private static boolean isLargerLlmPack(String packId) {
        return packId != null && (RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B.equals(packId)
                || packId.contains("1.7b") || packId.contains("1.5b"));
    }

    static String invokeLlm(Context ctx, String packId, String systemPrompt, String userPrompt, int maxTokens, float temperature) throws Exception {
        LlmRunner runner = llmRunnerForTesting;
        if (runner != null) return runner.generate(ctx, packId, systemPrompt, userPrompt, maxTokens, temperature);
        return RamblerOfflineVoiceBackendClient.generateLlm(ctx, packId, systemPrompt, userPrompt, maxTokens, temperature);
    }

    static void runOnLlmExecutor(Runnable task) {
        if (task == null) return;
        try { LLM_EXECUTOR.execute(task); } catch (Throwable ignored) {}
    }

    static <T> void postToMain(Consumer<T> callback, T value) {
        if (callback == null) return;
        try {
            Looper main = Looper.getMainLooper();
            if (main == null || Looper.myLooper() == main) {
                callback.accept(value);
                return;
            }
            new Handler(main).post(() -> callback.accept(value));
        } catch (Throwable ignored) {
            callback.accept(value);
        }
    }

    private static ThreadPoolExecutor createLlmExecutor() {
        ThreadPoolExecutor exec = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>(8),
                r -> { Thread t = new Thread(r, "rambler-bn-llm-" + LLM_THREAD_SEQ.getAndIncrement()); t.setDaemon(true); return t; },
                new ThreadPoolExecutor.DiscardOldestPolicy());
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }

    static String proofreadMasked(String maskedText, Set<String> protectedWords, boolean allowAutoPunct) {
        if (maskedText == null) return "";
        Set<String> safe = protectedWords == null ? Collections.emptySet() : protectedWords;
        ArrayList<String> entH = new ArrayList<>(), redH = new ArrayList<>(), protH = new ArrayList<>();
        String work = maskBengaliReduplications(maskPatternWithDelims(Normalizer.normalize(maskedText, Normalizer.Form.NFC), MASK_PLACEHOLDER_PATTERN, entH, LOCAL_SENTINEL_START, LOCAL_SENTINEL_END), redH, safe);
        HexSpokenCleanup.CleanupResult cleanup = HexSpokenCleanup.clean(work, "bn", true, true, false, safe);
        if (!cleanup.clearedAll && !cleanup.text.isEmpty()) work = cleanup.text;
        work = unmaskWithDelims(work, redH, REDUP_SENTINEL_START, REDUP_SENTINEL_END);
        if (GboardRamblerPayloadCodec.containsBengali(work)) {
            work = unmaskWithDelims(GboardRamblerBanglaNormalizer.normalize(maskProtectedWordTokens(work, safe, protH), false), protH, PROT_SENTINEL_START, PROT_SENTINEL_END);
            if (allowAutoPunct) work = GboardRamblerPunctuation.punctuate(work, GboardRamblerPunctuation.MODE_SMART);
            work = normalizeSentencePeriodsToDari(work);
        }
        return Normalizer.normalize(unmaskWithDelims(cleanupWhitespaceAndPunct(work), entH, LOCAL_SENTINEL_START, LOCAL_SENTINEL_END), Normalizer.Form.NFC);
    }

    private static String rewriteFormal(String maskedText, Set<String> safe) {
        String work = transformBanglaRegister(expandEnglishContractions(proofreadMasked(maskedText, safe, true), safe), true, safe);
        return cleanupWhitespaceAndPunct(ensureTerminalPunctuation(GboardRamblerPayloadCodec.containsBengali(work) ? normalizeSentencePeriodsToDari(work) : work));
    }
    private static String rewriteCasual(String maskedText, Set<String> safe) {
        String work = proofreadMasked(maskedText, safe, hasTerminalPunctuation(maskedText));
        if (!safe.contains("অনুগ্রহপূর্বক")) work = work.replace("অনুগ্রহপূর্বক", "একটু");
        if (!safe.contains("অনুগ্রহ করে")) work = work.replace("অনুগ্রহ করে", "একটু");
        work = transformBanglaRegister(work, false, safe);
        return cleanupWhitespaceAndPunct(GboardRamblerPayloadCodec.containsBengali(work) ? normalizeSentencePeriodsToDari(work) : work);
    }
    private static String rewriteShorter(String maskedText, Set<String> safe) {
        String work = stripRegexProtected(stripRegexProtected(stripProtectedBanglaAsleMane(proofreadMasked(maskedText, safe, false), safe), BN_SHORTER_PHRASES, safe), EN_SHORTER_FILLERS, safe);
        for (String[] pair : SHORTER_REPLACEMENTS) if (work.contains(pair[0]) && !safe.contains(pair[0])) work = replaceBoundedPhrase(work, pair[0], pair[1]);
        work = cleanupWhitespaceAndPunct(MULTI_COMMAS.matcher(deduplicateAdjacentClauses(work)).replaceAll(", "));
        if (work.startsWith(",") || work.startsWith("।")) work = work.substring(1).trim();
        return GboardRamblerPayloadCodec.containsBengali(work) ? normalizeSentencePeriodsToDari(work) : work;
    }
    private static String rewriteSummarize(String maskedText, Set<String> safe) {
        List<String> sentences = splitSentences(proofreadMasked(maskedText, safe, false)); int n = sentences.size();
        if (n <= 1) return rewriteShorter(maskedText, safe);
        Map<String, Integer> docTf = new HashMap<>(); List<List<String>> sentWords = new ArrayList<>(n);
        for (String s : sentences) {
            List<String> words = tokenizeContentWords(s); sentWords.add(words);
            for (String w : words) if (!STOPWORDS.contains(w.toLowerCase(Locale.ROOT))) docTf.put(w, docTf.getOrDefault(w, 0) + 1);
        }
        double[] scores = new double[n];
        for (int i = 0; i < n; i++) {
            double score = 0.0; int cnt = 0;
            for (String w : sentWords.get(i)) if (!STOPWORDS.contains(w.toLowerCase(Locale.ROOT))) {
                cnt++; score += (1.0 + Math.log(docTf.getOrDefault(w, 1))) * (GboardRamblerPayloadCodec.containsBengali(w) ? Math.max(0.5, -GboardRamblerBanglaLM.wordUnigramLogP(w)) : 3.5);
            }
            scores[i] = score / Math.sqrt(Math.max(1, cnt)) + countEntitiesInSentence(sentences.get(i)) * 0.75 + (i == 0 ? 1.25 : i == 1 ? 0.45 : (n >= 4 && i == n - 1 ? 0.25 : 0.0));
        }
        int targetCount = n >= 4 ? Math.min(3, Math.max(2, (n + 1) / 3)) : 1;
        Integer[] ranked = new Integer[n]; for (int i = 0; i < n; i++) ranked[i] = i;
        Arrays.sort(ranked, (a, b) -> { int c = Double.compare(scores[b], scores[a]); return c != 0 ? c : Integer.compare(a, b); });
        int[] chosen = new int[targetCount]; for (int i = 0; i < targetCount; i++) chosen[i] = ranked[i];
        Arrays.sort(chosen);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chosen.length; i++) { if (i > 0) sb.append(n >= 4 ? '\n' : ' '); if (n >= 4) sb.append("• "); sb.append(ensureTerminalPunctuation(sentences.get(chosen[i]).trim())); }
        return sb.toString();
    }

    private static final int F_2ND_OR_HON = 1, F_2ND = 2, F_TUI = 4, F_FORMAL_2ND = 8, F_3RD_HON = 16, F_1ST_PRON = 32, F_1ST_POSS = 64, F_3RD_ORD = 128, F_INANIMATE = 256, F_POLITE = 512;
    @SuppressWarnings("unchecked") private static final Set<String>[] FLAG_SETS = new Set[]{
            SECOND_OR_HONORIFIC_PRONOUNS, SECOND_PERSON_PRONOUNS, TUI_PRONOUNS, FORMAL_SECOND_PRONOUNS, THIRD_HONORIFIC_PRONOUNS, FIRST_PERSON_SUBJECT_PRONOUNS, FIRST_PERSON_POSSESSIVES, THIRD_ORDINARY_PRONOUNS, INANIMATE_SUBJECTS};

    private static String transformBanglaRegister(String text, boolean toFormal, Set<String> safe) {
        if (text.isEmpty() || !GboardRamblerPayloadCodec.containsBengali(text)) return text;
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (int n = text.length(), start = 0, i = 0; i <= n; i++) {
            char c = i < n ? text.charAt(i) : 0;
            if (i == n || c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || c == ',' || c == ';' || c == '\n' || c == '\r' || (c == '.' && !RamblerBanglaAiSettings.isEmbeddedDot(text, i))) {
                if (i > start) out.append(transformBanglaClause(text.substring(start, i), toFormal, safe));
                if (i < n) out.append(c);
                start = i + 1;
            }
        }
        return out.toString();
    }

    private static String transformBanglaClause(String clause, boolean toFormal, Set<String> safe) {
        int n = clause.length(), cap = 8, wordCount = 0;
        int[] wStart = new int[cap], wEnd = new int[cap], cStart = new int[cap], cEnd = new int[cap]; String[] cores = new String[cap];
        int f = (clause.contains("দয়া করে") || clause.contains("অনুগ্রহ করে")) ? F_POLITE : 0;
        for (int i = 0; i < n; ) {
            if (Character.isWhitespace(clause.charAt(i))) { i++; continue; }
            int j = i + 1; while (j < n && !Character.isWhitespace(clause.charAt(j))) j++;
            if (wordCount == cap) { cap *= 2; wStart = Arrays.copyOf(wStart, cap); wEnd = Arrays.copyOf(wEnd, cap); cStart = Arrays.copyOf(cStart, cap); cEnd = Arrays.copyOf(cEnd, cap); cores = Arrays.copyOf(cores, cap); }
            int ls = i, ts = j;
            while (ls < ts && isTrimPunct(clause.charAt(ls))) ls++; while (ts > ls && isTrimPunct(clause.charAt(ts - 1))) ts--;
            String core = ls < ts ? clause.substring(ls, ts) : "";
            wStart[wordCount] = i; wEnd[wordCount] = j; cStart[wordCount] = ls; cEnd[wordCount] = ts; cores[wordCount++] = core;
            for (int k = 0; k < FLAG_SETS.length; k++) if (FLAG_SETS[k].contains(core)) f |= (1 << k);
            if ("প্লিজ".equals(core) || "please".equalsIgnoreCase(core) || "একটু".equals(core)) f |= F_POLITE;
            i = j;
        }
        StringBuilder sb = new StringBuilder(clause.length() + 12); int cursor = 0;
        for (int wi = 0; wi < wordCount; wi++) {
            sb.append(clause, cursor, wStart[wi]); int s = wStart[wi], e = wEnd[wi]; String core = cores[wi], replaced = null;
            boolean hasSent = false; for (int k = s; k < e; k++) { char ch = clause.charAt(k); if (ch == SENTINEL_START || ch == LOCAL_SENTINEL_START) { hasSent = true; break; } }
            if (!core.isEmpty() && !hasSent && (safe == null || !safe.contains(core))) {
                String prev = wi > 0 ? cores[wi - 1] : "", next = wi + 1 < wordCount ? cores[wi + 1] : "";
                if (toFormal) { replaced = mapToFormalToken(core, wi == 0, prev, next, f, wi == wordCount - 1); if ("উনি".equals(replaced)) f |= F_3RD_HON; }
                else replaced = mapToCasualToken(core, prev, next, f);
            }
            if (replaced != null && !replaced.equals(core)) sb.append(clause, s, cStart[wi]).append(replaced).append(clause, cEnd[wi], e);
            else sb.append(clause, s, e);
            cursor = e;
        }
        return sb.append(clause, cursor, n).toString();
    }

    private static String mapToFormalToken(String core, boolean atStart, String prev, String next, int f, boolean isFinal) {
        String pron = CASUAL_TO_FORMAL_PRONOUNS.get(core); if (pron != null) return pron;
        if ("ও".equals(core)) return ((atStart || O_CLAUSE_STARTERS.contains(prev)) && O_FOLLOWING_VERBS.contains(next)) ? "উনি" : null;
        boolean has2nd = (f & F_2ND) != 0, has3rdHon = (f & F_3RD_HON) != 0, no2ndOr3rdHon = !has2nd && !has3rdHon,
                has1stExcl = (f & F_1ST_PRON) != 0 && no2ndOr3rdHon, has1stPossOnly = (f & F_1ST_POSS) != 0 && no2ndOr3rdHon,
                has2ndOrHon = (f & F_2ND_OR_HON) != 0, hasTui = (f & F_TUI) != 0, has3rdOrd = (f & F_3RD_ORD) != 0, hasInan = (f & F_INANIMATE) != 0;
        if (isProtectedNounOrFirstPersonVerb(core) || has1stExcl) return null;
        String exact = CASUAL_TO_FORMAL_VERBS.get(core);
        if (exact != null) {
            if (AMBIGUOUS_BE_LE_VERBS.contains(core)) {
                if (CONDITIONAL_ONLY_LE.contains(core)) return (has2nd && isFinal && "হলে".equals(core) && !has1stPossOnly) ? exact : null;
                if (core.endsWith("লে")) return (has2nd && isFinal && !has1stPossOnly) ? exact : null;
                if (hasInan || has3rdOrd || has1stPossOnly || (!has2ndOrHon && !has3rdHon)) return null;
            }
            return exact;
        }
        if (has3rdHon) { String h3 = THIRD_TO_FORMAL_VERBS.get(core); if (h3 != null) return h3; }
        int len = core.length();
        if (len >= 4 && (core.endsWith("ছো") || core.endsWith("ছিস"))) return core.substring(0, len - (core.endsWith("ছো") ? 2 : 3)) + "ছেন";
        if (len >= 5 && (core.endsWith("ছিলে") || core.endsWith("ছিলি"))) return core.substring(0, len - 4) + "ছিলেন";
        if (len >= 4 && core.endsWith("বি") && !NON_VERB_BI_WORDS.contains(core) && !hasInan && !isNounModifierPrev(prev) && (hasTui || has2nd || isFinal)) return core.substring(0, len - 2) + "বেন";
        if (len >= 4 && core.endsWith("বে") && !core.endsWith("ভাবে") && !NON_VERB_BE_WORDS.contains(core) && !hasInan && !has3rdOrd && !has1stPossOnly && (has2nd || has3rdHon || (isFinal && !isNounModifierPrev(prev)))) return core.substring(0, len - 2) + "বেন";
        if (len >= 4 && core.endsWith("লি") && hasTui && !NON_VERB_LI_WORDS.contains(core)) return core.substring(0, len - 2) + "লেন";
        if (len >= 4 && core.endsWith("লে") && has2nd && isFinal && !has1stPossOnly && !NON_VERB_LE_WORDS.contains(core) && !isNounModifierPrev(prev)) return core.substring(0, len - 2) + "লেন";
        return null;
    }

    private static String mapToCasualToken(String core, String prev, String next, int f) {
        String pron = FORMAL_TO_CASUAL_PRONOUNS.get(core); if (pron != null) return pron;
        boolean hasFormal2nd = (f & F_FORMAL_2ND) != 0, has1stPron = (f & F_1ST_PRON) != 0, hasPoliteCue = (f & F_POLITE) != 0,
                preferThird = (f & F_3RD_HON) != 0 && !hasFormal2nd, has1stExcl = has1stPron && (f & (F_2ND | F_3RD_HON)) == 0;
        if (isProtectedNounOrFirstPersonVerb(core) || has1stExcl) return null;
        if ("দিন".equals(core)) return isDayNounContext(prev, next, hasFormal2nd, has1stPron, hasPoliteCue) ? null : "দাও";
        if ("খান".equals(core)) {
            if (isNumericToken(prev) || DAY_NOUN_MODIFIERS.contains(prev) || isKinshipFollower(next) || "পরিবার".equals(next) || "বংশ".equals(next)) return null;
            return (hasFormal2nd || hasPoliteCue || FOOD_OR_EAT_PREV.contains(prev)) ? "খাও" : null;
        }
        if ("চালান".equals(core) && (isNumericToken(prev) || DAY_NOUN_MODIFIERS.contains(prev) || "কপি".equals(next) || "নম্বর".equals(next) || "জমা".equals(next) || "রসিদ".equals(next) || "ব্যাংক".equals(prev) || "টাকার".equals(prev) || (!hasFormal2nd && !hasPoliteCue))) return null;
        if ("পাঠান".equals(core) && (isKinshipFollower(next) || "পরিবার".equals(next))) return null;
        if (preferThird) { String v3 = FORMAL_TO_CASUAL_3RD_VERBS.get(core); if (v3 != null) return v3; }
        String v2 = FORMAL_TO_CASUAL_2ND_VERBS.get(core); if (v2 != null) return v2;
        if (NON_VERB_UN_WORDS.contains(core) || NON_VERB_BEN_WORDS.contains(core)) return null;
        int len = core.length();
        if (len >= 4 && core.endsWith("ছেন")) return core.substring(0, len - 3) + (preferThird ? "ছে" : "ছো");
        if (len >= 5 && core.endsWith("ছিলেন")) return core.substring(0, len - 5) + (preferThird ? "ছিল" : "ছিলে");
        if (len >= 4 && core.endsWith("বেন")) return core.substring(0, len - 3) + "বে";
        if (len >= 4 && core.endsWith("লেন")) return core.substring(0, len - 3) + (preferThird ? "ল" : "লে");
        return null;
    }

    private static boolean isKinshipFollower(String next) { return "সাহেব".equals(next) || "ভাই".equals(next); }
    private static boolean isProtectedNounOrFirstPersonVerb(String core) {
        return core != null && !core.isEmpty() && (PROTECTED_NOUN_HOMOGRAPHS.contains(core) || FIRST_PERSON_VERBS.contains(core) || (core.length() >= 4 && (core.endsWith("ছি") || core.endsWith("ছিলাম") || core.endsWith("লাম") || core.endsWith("তাম"))));
    }
    private static boolean isDayNounContext(String prev, String next, boolean hasFormal2nd, boolean has1stPron, boolean hasPoliteCue) {
        if ((has1stPron && !hasFormal2nd && !hasPoliteCue) || isNumericToken(prev) || DAY_NOUN_MODIFIERS.contains(prev) || DAY_NOUN_FOLLOWERS.contains(next)) return true;
        if (prev != null && !prev.isEmpty() && (prev.endsWith("ের") || prev.endsWith("র")) && !"আপনার".equals(prev)) return true;
        return !hasFormal2nd && !hasPoliteCue && !DIN_VERB_PREV_CUES.contains(prev);
    }
    private static boolean isNounModifierPrev(String prev) { return prev != null && !prev.isEmpty() && (DAY_NOUN_MODIFIERS.contains(prev) || FIRST_PERSON_POSSESSIVES.contains(prev) || isNumericToken(prev)); }
    private static boolean isNumericToken(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (!((c >= '0' && c <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(c))) return false; }
        return true;
    }

    private static String replaceMatches(String text, Pattern p, Function<Matcher, String> fn) {
        Matcher m = p.matcher(text); if (!m.find()) return text;
        StringBuilder sb = new StringBuilder(text.length()); int last = 0;
        do { sb.append(text, last, m.start()).append(fn.apply(m)); last = m.end(); } while (m.find());
        return sb.append(text, last, text.length()).toString();
    }
    private static String expandEnglishContractions(String text, Set<String> safe) {
        return replaceMatches(text, EN_CONTRACTION_PATTERN, m -> {
            String tok = m.group(1), lower = tok == null ? "" : tok.toLowerCase(Locale.US);
            if (tok == null || (safe != null && (safe.contains(tok) || safe.contains(lower)))) return tok == null ? "" : tok;
            String exp = EN_CONTRACTIONS.get(lower); if (exp == null) return tok;
            return Character.isUpperCase(tok.charAt(0)) ? (Character.toUpperCase(exp.charAt(0)) + exp.substring(1)) : exp;
        });
    }
    private static String stripProtectedBanglaAsleMane(String text, Set<String> safe) {
        String work = text;
        if (!safe.contains("আসলে") && work.contains("আসলে")) { final String s = work; work = replaceMatches(s, P_BN_ASLE, m -> ASLE_KEEP_PREV.contains(extractNeighborWord(s, m.start(), -1)) ? m.group(0) : ""); }
        if (!safe.contains("মানে") && work.contains("মানে")) { final String s = work; work = replaceMatches(s, P_BN_MANE, m -> (MANE_KEEP_PREV.contains(extractNeighborWord(s, m.start(), -1)) || MANE_KEEP_NEXT.contains(extractNeighborWord(s, m.end(), 1))) ? m.group(0) : ""); }
        return work;
    }
    private static String extractNeighborWord(String text, int pos, int dir) {
        int n = text.length(), j = dir < 0 ? pos - 1 : pos;
        if (dir < 0) { while (j >= 0 && Character.isWhitespace(text.charAt(j))) j--; int end = j + 1; while (j >= 0 && !Character.isWhitespace(text.charAt(j)) && !isTrimPunct(text.charAt(j))) j--; return end > j + 1 ? text.substring(j + 1, end) : ""; }
        while (j < n && (Character.isWhitespace(text.charAt(j)) || text.charAt(j) == ',')) j++; int start = j; while (j < n && !Character.isWhitespace(text.charAt(j)) && !isTrimPunct(text.charAt(j))) j++; return j > start ? text.substring(start, j) : "";
    }
    private static String stripRegexProtected(String text, Pattern p, Set<String> safe) {
        return replaceMatches(text, p, m -> { String match = m.group(0), t = match == null ? "" : match.trim(); return (match != null && (safe.contains(t) || safe.contains(t.toLowerCase(Locale.ROOT)))) ? match : ""; });
    }
    private static String replaceBoundedPhrase(String text, String src, String dst) {
        int pos = 0, last = 0; StringBuilder sb = null;
        while (pos < text.length()) {
            int idx = text.indexOf(src, pos); if (idx < 0) break; int end = idx + src.length();
            boolean ok = (idx == 0 || Character.isWhitespace(text.charAt(idx - 1)) || isTrimPunct(text.charAt(idx - 1))) && (end == text.length() || Character.isWhitespace(text.charAt(end)) || isTrimPunct(text.charAt(end)));
            if (ok) { if (sb == null) sb = new StringBuilder(text.length()); sb.append(text, last, idx).append(dst); last = pos = end; } else pos = idx + 1;
        }
        return sb == null ? text : sb.append(text, last, text.length()).toString();
    }
    private static String deduplicateAdjacentClauses(String text) {
        String[] segs = text.split("(?<=[।?!,\\n])"); if (segs.length <= 1) return text;
        StringBuilder sb = new StringBuilder(text.length()); String prevNorm = "";
        for (String seg : segs) { String norm = stripOuterPunct(seg.trim()); if (!norm.isEmpty() && norm.equals(prevNorm)) continue; if (!norm.isEmpty()) prevNorm = norm; sb.append(seg); }
        return sb.toString();
    }
    private static List<String> splitSentences(String text) {
        ArrayList<String> list = new ArrayList<>(); int n = text.length(), start = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c == '\u0964' || c == '\u0965' || c == '?' || c == '!' || c == '\n' || (c == '.' && !RamblerBanglaAiSettings.isEmbeddedDot(text, i))) {
                String s = text.substring(start, c == '\n' ? i : i + 1).trim(); if (!s.isEmpty()) list.add(s); start = i + 1;
            }
        }
        if (start < n) { String tail = text.substring(start).trim(); if (!tail.isEmpty()) list.add(tail); }
        return list;
    }
    private static List<String> tokenizeContentWords(String s) {
        ArrayList<String> w = new ArrayList<>(); for (String r : s.split("\\s+")) { String c = stripOuterPunct(r); if (!c.isEmpty() && c.indexOf(SENTINEL_START) < 0) w.add(c); } return w;
    }
    private static int countEntitiesInSentence(String s) {
        int count = 0; for (int i = 0; i < s.length(); i++) if (s.charAt(i) == SENTINEL_START) count++;
        for (String t : s.split("\\s+")) {
            String c = stripOuterPunct(t); if (c.isEmpty() || c.indexOf(SENTINEL_START) >= 0) continue;
            boolean hasDigit = false; for (int k = 0; k < c.length(); k++) { char ch = c.charAt(k); if ((ch >= '0' && ch <= '9') || GboardRamblerPayloadCodec.isBengaliDigit(ch)) { hasDigit = true; break; } }
            if (hasDigit || (c.length() >= 2 && Character.isUpperCase(c.charAt(0)))) count++;
        }
        return count;
    }
    private static String maskPatternWithDelims(String input, Pattern pattern, List<String> entities, char sDelim, char eDelim) {
        return replaceMatches(input, pattern, m -> {
            String match = m.group(0); if (match == null || match.indexOf(SENTINEL_START) >= 0 || match.indexOf(sDelim) >= 0) return match == null ? "" : match;
            entities.add(match); return sDelim + Integer.toString(entities.size() - 1) + eDelim;
        });
    }
    private static String unmaskWithDelims(String text, List<String> entities, char sDelim, char eDelim) {
        if (entities == null || entities.isEmpty() || text == null || text.indexOf(sDelim) < 0) return text;
        StringBuilder sb = new StringBuilder(text.length() + entities.size() * 12);
        for (int n = text.length(), i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c == sDelim) {
                int end = text.indexOf(eDelim, i + 1);
                if (end > i + 1) try { int idx = Integer.parseInt(text.substring(i + 1, end)); if (idx >= 0 && idx < entities.size()) { sb.append(entities.get(idx)); i = end; continue; } } catch (NumberFormatException ignored) {}
            }
            sb.append(c);
        }
        return sb.toString();
    }
    private static String maskBengaliReduplications(String input, List<String> holders, Set<String> safe) {
        if (input == null || input.isEmpty()) return input;
        return replaceMatches(input, BN_REDUPLICATION_CANDIDATE, m -> {
            String full = m.group(0), word = m.group(1), sep = m.group(2);
            if (full == null || word == null || sep == null) return full == null ? "" : full;
            if (((word + sep + word).equals(full) && !BN_HESITATION_SINGLETONS.contains(word)) || safe.contains(word)) { holders.add(full); return REDUP_SENTINEL_START + Integer.toString(holders.size() - 1) + REDUP_SENTINEL_END; }
            return full;
        });
    }
    private static String maskProtectedWordTokens(String input, Set<String> safe, List<String> holders) {
        if (input == null || input.isEmpty() || safe == null || safe.isEmpty()) return input;
        StringBuilder sb = new StringBuilder(input.length());
        for (int n = input.length(), i = 0; i < n; ) {
            char c = input.charAt(i);
            if (c == SENTINEL_START || c == LOCAL_SENTINEL_START) { int close = input.indexOf(c == SENTINEL_START ? SENTINEL_END : LOCAL_SENTINEL_END, i + 1); if (close > i) { sb.append(input, i, close + 1); i = close + 1; continue; } }
            if (GboardRamblerPayloadCodec.isBengaliWordChar(c)) {
                int j = i + 1; while (j < n && GboardRamblerPayloadCodec.isBengaliWordChar(input.charAt(j))) j++; String word = input.substring(i, j);
                if (safe.contains(word)) { sb.append(PROT_SENTINEL_START).append(holders.size()).append(PROT_SENTINEL_END); holders.add(word); } else sb.append(word);
                i = j;
            } else { sb.append(c); i++; }
        }
        return sb.toString();
    }
    private static Set<String> loadProtectedUserWords(Context ctx) {
        if (ctx == null) return Collections.emptySet();
        try {
            List<String> words = RamblerMuseStatsBridge.readWords(ctx); if (words == null || words.isEmpty()) return Collections.emptySet();
            LinkedHashSet<String> set = new LinkedHashSet<>(words.size());
            for (String w : words) if (w != null && !w.trim().isEmpty()) set.add(Normalizer.normalize(w.trim(), Normalizer.Form.NFC));
            return Collections.unmodifiableSet(set);
        } catch (Throwable ignored) { return Collections.emptySet(); }
    }
    private static String normalizeSentencePeriodsToDari(String text) {
        if (text == null || text.indexOf('.') < 0) return text;
        StringBuilder sb = new StringBuilder(text.length());
        for (int len = text.length(), i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c == '.' && i > 0 && GboardRamblerPayloadCodec.isBengaliWordChar(text.charAt(i - 1)) && text.charAt(i - 1) != '.' && (i + 1 == len || text.charAt(i + 1) != '.')) {
                char nx = i + 1 < len ? text.charAt(i + 1) : 0; if (nx == 0 || Character.isWhitespace(nx) || nx == '"' || nx == '\u201d' || nx == ')') { sb.append('\u0964'); continue; }
            }
            sb.append(c);
        }
        return sb.toString();
    }
    private static String ensureTerminalPunctuation(String text) {
        String trimmed = text.trim(); if (trimmed.isEmpty()) return "";
        char last = trimmed.charAt(trimmed.length() - 1);
        if ("\u0964\u0965.?!\u2026:".indexOf(last) >= 0 || last == SENTINEL_END) return trimmed;
        return ((last >= 'a' && last <= 'z') || (last >= 'A' && last <= 'Z') || !GboardRamblerPayloadCodec.containsBengali(trimmed)) ? (trimmed + ".") : (trimmed + "\u0964");
    }
    private static boolean hasTerminalPunctuation(String text) { String t = text.trim(); return !t.isEmpty() && "\u0964\u0965.?!".indexOf(t.charAt(t.length() - 1)) >= 0; }
    private static String cleanupWhitespaceAndPunct(String text) { return MULTI_SPACES.matcher(SPACE_BEFORE_PUNCT.matcher(text).replaceAll("$1")).replaceAll(" ").trim(); }
    private static String stripOuterPunct(String s) { return RamblerBanglaAiSettings.stripOuterPunct(s, false); }
    private static boolean isTrimPunct(char c) { return RamblerBanglaAiSettings.isTrimPunct(c, false); }
}
