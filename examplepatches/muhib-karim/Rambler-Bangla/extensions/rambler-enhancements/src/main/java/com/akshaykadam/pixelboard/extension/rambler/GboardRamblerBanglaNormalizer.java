package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.containsBengali;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isAsciiLatin;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengaliDigit;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isBengaliWordChar;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.isHyphen;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringMap;
import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.stringSet;

import java.text.Normalizer;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Post-ASR &amp; post-LLM Bengali orthography normalizer.
 *
 * <p>Runs on ALL Bengali output in Pure Bangla ({@code layout == 1}) and Mixed Bangla + English
 * ({@code layout == 2}), repairing common phonetic/LLM Bengali spelling mistakes with exact
 * token-boundary matching so valid Bengali words are never altered.</p>
 */
public final class GboardRamblerBanglaNormalizer {

    private static final int BOUNDARY_BN = 0;
    private static final int BOUNDARY_ANY = 1;
    private static final int BOUNDARY_ANY_NO_HYPHEN = 2;

    private static volatile Set<String> userDictWords = Collections.emptySet();
    private static volatile AutoPunctuator autoPunctuator;

    /** Pluggable interface for on-device Bengali Auto-Punctuation (Colab CRF model). */
    public interface AutoPunctuator {
        String punctuate(String text, String mode);
    }

    @FunctionalInterface
    private interface MatchGate {
        boolean matches(String text, int idx, int end);
    }

    public static void setAutoPunctuator(AutoPunctuator punctuator) {
        autoPunctuator = punctuator;
    }

    public static AutoPunctuator getAutoPunctuator() {
        return autoPunctuator;
    }

    public static String applyAutoPunctuation(String text) {
        return applyAutoPunctuation(text, GboardRamblerScriptFixSettings.getAutoPunctuationMode());
    }

    public static String applyAutoPunctuation(String text, String mode) {
        return GboardRamblerScriptFixSettings.isAutoPunctuationEnabled()
                ? runAutoPunctuationUnchecked(text, mode) : text;
    }

    public static String applyAutoPunctuation(String text, String mode, boolean enabled) {
        return enabled ? runAutoPunctuationUnchecked(text, mode) : text;
    }

    static String runAutoPunctuationUnchecked(String text, String mode) {
        if (text == null || text.isEmpty() || !containsBengali(text)) return text;
        String effectiveMode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(mode);
        if (GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(effectiveMode)) return text;
        try {
            AutoPunctuator punct = autoPunctuator;
            String out = punct != null
                    ? punct.punctuate(text, effectiveMode)
                    : GboardRamblerPunctuation.punctuate(text, effectiveMode);
            return out == null ? text : out;
        } catch (Throwable ignored) {
            return text;
        }
    }

    /** Updates the in-memory set of user voice-dictionary words excluded from lexicon coercion. */
    public static void setUserDictionaryWords(Collection<String> words) {
        if (words == null || words.isEmpty()) {
            userDictWords = Collections.emptySet();
            return;
        }
        HashSet<String> next = new HashSet<>(words.size());
        for (String w : words) {
            if (w == null) continue;
            String trimmed = w.trim();
            if (!trimmed.isEmpty()) next.add(Normalizer.normalize(trimmed, Normalizer.Form.NFC));
        }
        userDictWords = next.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(next);
    }

    private static final String[][] PHRASE_FIXES = {
            {"সুন্দর ভাবেই", "সুন্দরভাবেই"}, {"ভালো ভাবেই", "ভালোভাবেই"}, {"সঠিক ভাবেই", "সঠিকভাবেই"},
            {"সহজ ভাবেই", "সহজভাবেই"}, {"সম্পূর্ণ ভাবেই", "সম্পূর্ণভাবেই"}, {"স্বাভাবিক ভাবেই", "স্বাভাবিকভাবেই"},
            {"সাধারণ ভাবেই", "সাধারণভাবেই"}, {"সুন্দর ভাবে", "সুন্দরভাবে"}, {"ভালো ভাবে", "ভালোভাবে"},
            {"সঠিক ভাবে", "সঠিকভাবে"}, {"সহজ ভাবে", "সহজভাবে"}, {"সম্পূর্ণ ভাবে", "সম্পূর্ণভাবে"},
            {"স্বাভাবিক ভাবে", "স্বাভাবিকভাবে"}, {"সাধারণ ভাবে", "সাধারণভাবে"}, {"রাইট নাউ", "রাইট নাও"},
            {"বানান তা", "বানানটা"}, {"কথা তা", "কথাটা"}, {"জিনিস তা", "জিনিসটা"},
            {"ব্যাপার তা", "ব্যাপারটা"}, {"কাজ তা", "কাজটা"}, {"নাম তা", "নামটা"},
            {"সময় তা", "সময়টা"}, {"অ্যাপ তা", "অ্যাপটা"}, {"ফোন তা", "ফোনটা"},
            {"আপডেট তা", "আপডেটটা"}, {"স্পেলিং তা", "স্পেলিংটা"}, {"জায়গা তা", "জায়গাটা"},
            {"প্রশ্ন তা", "প্রশ্নটা"}, {"বাংলা টা", "বাংলাটা"}, {"বাংলা তা", "বাংলাটা"},
            {"কথা টা", "কথাটা"}, {"বানান টা", "বানানটা"}, {"কাজ টা", "কাজটা"},
            {"জিনিস টা", "জিনিসটা"}, {"ব্যাপার টা", "ব্যাপারটা"}, {"সময় টা", "সময়টা"},
            {"সব টা", "সবটা"}, {"পুরো টা", "পুরোটা"}, {"পুরা টা", "পুরাটা"},
            {"পুরো পুরি", "পুরোপুরি"}, {"পুরা পুরি", "পুরাপুরি"}, {"মনচচে", "মনে হচ্ছে"},
            {"মনচছে", "মনে হচ্ছে"}, {"উত্তর তা", "উত্তরটা"}, {"এখান তো", "এখন তো"},
            {"মাছ অ্যাকিউরেট", "মাচ অ্যাকিউরেট"}, {"আগের চে", "আগের চেয়ে"}, {"তার চে", "তার চেয়ে"},
            {"এর চে", "এর চেয়ে"}, {"আমার চে", "আমার চেয়ে"}, {"তোমার চে", "তোমার চেয়ে"},
            {"কিবোর্ড এ", "কিবোর্ডে"}, {"কীবোর্ড এ", "কিবোর্ডে"}, {"ফোন এ", "ফোনে"},
            {"অ্যাপ এ", "অ্যাপে"}, {"এটা তে", "এটাতে"}, {"ওটা তে", "ওটাতে"},
            {"যোগা যোগ", "যোগাযোগ"}, {"আশে পাশে", "আশেপাশে"}, {"আসে পাশে", "আশেপাশে"},
            {"সবাই মাইল", "সবাই মিলে"}, {"গান সোনা", "গান শোনা"}, {"সেটা তে", "সেটাতে"},
            {"আল্লাহর নেম", "আল্লাহর নামে"}, {"লেখ টা", "লেখাটা"},
            {"অনেকের জর্জ জর্জ", "অনেক জোরে জোরে"}, {"অনেকের জর্জ", "অনেক জোরে"}, {"অনেকের জোরে", "অনেক জোরে"},
            {"অনেকের দিন ধরে", "অনেক দিন ধরে"}, {"অনেকের ডিন ধরে", "অনেক দিন ধরে"}, {"অনেকের দিন পর", "অনেক দিন পর"},
            {"অনেকের ডিন পর", "অনেক দিন পর"}, {"অনেকের দিন পরে", "অনেক দিন পরে"}, {"অনেকের ডিন পরে", "অনেক দিন পরে"},
            {"অনেকের দিন আগে", "অনেক দিন আগে"}, {"অনেকের ডিন আগে", "অনেক দিন আগে"}, {"অনেকের দিন হলো", "অনেক দিন হলো"},
            {"অনেকের দিন হয়ে", "অনেক দিন হয়ে"}, {"অনেকের বানান ভুল", "অনেক বানান ভুল"}, {"অনেকের বেশি", "অনেক বেশি"},
            {"অনেকের কম", "অনেক কম"}, {"অনেকের দূর", "অনেক দূর"}, {"অনেকের দূরে", "অনেক দূরে"},
            {"অনেকের দেরি", "অনেক দেরি"}, {"ডিন ধরে", "দিন ধরে"}, {"ডিন পর", "দিন পর"},
            {"ডিন পরে", "দিন পরে"}, {"ডিন আগে", "দিন আগে"}, {"ডিন যাবৎ", "দিন যাবৎ"},
            {"ডিন রাত", "দিন রাত"}, {"সারা ডিন", "সারা দিন"}, {"প্রতি ডিন", "প্রতি দিন"},
            {"কত ডিন", "কত দিন"}, {"কয় ডিন", "কয় দিন"}, {"কয়েক ডিন", "কয়েক দিন"},
            {"অনেক ডিন", "অনেক দিন"}, {"দুই ডিন", "দুই দিন"}, {"তিন ডিন", "তিন দিন"},
            {"চার ডিন", "চার দিন"}, {"পাঁচ ডিন", "পাঁচ দিন"}, {"সাত ডিন", "সাত দিন"},
            {"দশ ডিন", "দশ দিন"}, {"আজকের ডিন", "আজকের দিন"}, {"পরের ডিন", "পরের দিন"},
            {"আগের ডিন", "আগের দিন"}, {"শেষ ডিন", "শেষ দিন"}, {"জর্জ জর্জ", "জোরে জোরে"},
            {"জর্জ করে", "জোরে করে"}, {"একটু জর্জ", "একটু জোরে"}, {"আরো জর্জ", "আরো জোরে"},
            {"আরও জর্জ", "আরও জোরে"}, {"খুব জর্জ", "খুব জোরে"}, {"অনেক জর্জ", "অনেক জোরে"},
            {"জর্জ শব্দ", "জোরে শব্দ"}, {"জর্জ আওয়াজ", "জোরে আওয়াজ"}, {"আসতে কথা", "আস্তে কথা"},
            {"আসতে আসতে", "আস্তে আস্তে"}, {"আসতে আস্তে", "আস্তে আস্তে"}, {"আস্তে আসতে", "আস্তে আস্তে"},
            {"আসতে করে", "আস্তে করে"}, {"আসতে শোনা", "আস্তে শোনা"}, {"পুরোটা কলিন", "পুরোটা ক্লিন"},
            {"পুরত বাংলা", "পুরোটা বাংলা"}, {"পুরত কথা", "পুরোটা কথা"}, {"পুরত লেখা", "পুরোটা লেখা"},
            {"পুরাটা কলিন", "পুরাটা ক্লিন"}, {"একদম কলিন", "একদম ক্লিন"}, {"খুব কলিন", "খুব ক্লিন"},
            {"কলিন আসে", "ক্লিন আসে"}, {"কলিন আসছে", "ক্লিন আসছে"}, {"কলিন শুনে", "ক্লিন শুনে"},
            {"কলিন শোনা", "ক্লিন শোনা"}, {"কলিন হচ্ছে", "ক্লিন হচ্ছে"}, {"কলিন হয়ে", "ক্লিন হয়ে"},
            {"কলিন করে", "ক্লিন করে"}, {"বারি যাব", "বাড়ি যাব"}, {"বারি যাবো", "বাড়ি যাবো"},
            {"বারি যাও", "বাড়ি যাও"}, {"বারি যাওয়া", "বাড়ি যাওয়া"}, {"বারি যেতে", "বাড়ি যেতে"},
            {"বারি থেকে", "বাড়ি থেকে"}, {"বারিতে", "বাড়িতে"}, {"বারির", "বাড়ির"},
            {"বারি আছি", "বাড়ি আছি"}, {"বারি আছে", "বাড়ি আছে"}, {"বারি আছো", "বাড়ি আছো"},
            {"বারি আসব", "বাড়ি আসব"}, {"বারি আসবো", "বাড়ি আসবো"}, {"বারি আসছি", "বাড়ি আসছি"},
            {"বারি আসবে", "বাড়ি আসবে"}, {"বারি থাকব", "বাড়ি থাকব"}, {"বারি থাকবো", "বাড়ি থাকবো"},
            {"বারি থাকি", "বাড়ি থাকি"}, {"বারি চলে", "বাড়ি চলে"}, {"বারি পৌঁছে", "বাড়ি পৌঁছে"},
            {"বারি ঢুকে", "বাড়ি ঢুকে"}, {"বারি বসে", "বাড়ি বসে"}, {"আমার বারি", "আমার বাড়ি"},
            {"তোমার বারি", "তোমার বাড়ি"}, {"আমাদের বারি", "আমাদের বাড়ি"}, {"ওদের বারি", "ওদের বাড়ি"},
            {"তাদের বারি", "তাদের বাড়ি"}, {"কিছু খন", "কিছুক্ষণ"}, {"ইংলিশ এ", "ইংলিশে"},
            {"বাংলা তে", "বাংলাতে"}, {"বাংলা য়", "বাংলায়"}, {"অফিস এ", "অফিসে"},
            {"মোবাইল এ", "মোবাইলে"}, {"ল্যাপটপ এ", "ল্যাপটপে"}, {"কম্পিউটার এ", "কম্পিউটারে"},
            {"মেসেজ এ", "মেসেজে"}, {"গ্রুপ এ", "গ্রুপে"}, {"চ্যাট এ", "চ্যাটে"},
            {"বারের তা", "বারেরটা"}, {"এবারের তাও", "এবারেরটাও"}, {"এবারের তা", "এবারেরটা"},
            {"আগের তা", "আগেরটা"}, {"পরের তা", "পরেরটা"}, {"শেষের তা", "শেষেরটা"},
            {"প্রথম তা", "প্রথমটা"}, {"পুরা লেখ তা", "পুরা লেখাটা"}, {"পুরো লেখ তা", "পুরো লেখাটা"},
            {"লেখা তা", "লেখাটা"}, {"লেখা টা", "লেখাটা"}, {"বাংলা লেখ আসে", "বাংলা লেখা আসে"},
            {"লেখ আছে", "লেখা আছে"}, {"খাবো দাব", "খাবো দাবো"}, {"দন্ত মেজে", "দাঁত মেজে"},
            {"গুগল কলবে", "গুগল কোল্যাবে"}, {"লোড ইউপি", "লোড আপ"}, {"বুট ইউপি", "বুট আপ"},
            {"সেট ইউপি", "সেট আপ"}, {"ব্যাক ইউপি", "ব্যাক আপ"}, {"পিক ইউপি", "পিক আপ"},
            {"ওয়েক ইউপি", "ওয়েক আপ"}, {"সাইন ইউপি", "সাইন আপ"}, {"লগ ইউপি", "লগ আপ"},
            {"স্টার্ট ইউপি", "স্টার্ট আপ"}
    };

    private static final String[][] PREFIX_PHRASE_FIXES = {
            {"বারি যাচ্ছ", "বাড়ি যাচ্ছ"}, {"বারি ফির", "বাড়ি ফির"},
            {"আমি জর্জ কথা", "আমি জোরে কথা"}, {"তুমি জর্জ কথা", "তুমি জোরে কথা"},
            {"আমরা জর্জ কথা", "আমরা জোরে কথা"}, {"একটু জর্জ কথা", "একটু জোরে কথা"},
            {"খুব জর্জ কথা", "খুব জোরে কথা"}, {"আসতে চল", "আস্তে চল"}, {"দন্ত মাজ", "দাঁত মাজ"},
            {"গুগল খুলবে মডেল", "গুগল কোল্যাবে মডেল"}, {"গুগল খুলবে কোড", "গুগল কোল্যাবে কোড"},
            {"গুগল খুলবে রান", "গুগল কোল্যাবে রান"}, {"গুগল খুলবে ফিক্স", "গুগল কোল্যাবে ফিক্স"},
            {"গুগল খুলবে টেস্ট", "গুগল কোল্যাবে টেস্ট"}, {"গুগল খুলবে ফাইল", "গুগল কোল্যাবে ফাইল"}
    };

    private static final Map<String, String> SPELLING_FIXES = Collections.unmodifiableMap(stringMap(
            "শবই", "সবই", "শবও", "সবও", "শবাই", "সবাই", "সাবাই", "সবাই",
            "কিন্ত", "কিন্তু", "শবাইকে", "সবাইকে", "শবাইর", "সবার", "শবার", "সবার",
            "শবকিছু", "সবকিছু", "শবকিছুই", "সবকিছুই", "শবকিছুতে", "সবকিছুতে", "শবকিছুর", "সবকিছুর",
            "শবকিসু", "সবকিছু", "সবকিসু", "সবকিছু", "শবকিসুই", "সবকিছুই", "সবকিসুই", "সবকিছুই",
            "শবসময়", "সবসময়", "শবশময়", "সবসময়", "সবশময়", "সবসময়", "শবচেয়ে", "সবচেয়ে",
            "শবগুলো", "সবগুলো", "শবগুলা", "সবগুলা", "শবটা", "সবটা", "শবটাই", "সবটাই",
            "শবটি", "সবটি", "শবখানে", "সবখানে", "শবরকম", "সবরকম", "শবদিকে", "সবদিকে",
            "শবক্ষেত্রে", "সবক্ষেত্রে", "শময়", "সময়", "শময়ে", "সময়ে", "শময়ের", "সময়ের",
            "শমস্যা", "সমস্যা", "শমস্যার", "সমস্যার", "শমস্যাগুলো", "সমস্যাগুলো", "শমাধান", "সমাধান",
            "শম্ভব", "সম্ভব", "শম্ভবত", "সম্ভবত", "শত্য", "সত্য", "শত্যি", "সত্যি",
            "শত্যিই", "সত্যিই", "শহজ", "সহজ", "শহজে", "সহজে", "শহজেই", "সহজেই",
            "শাথে", "সাথে", "শাথেই", "সাথেই", "শকল", "সকল", "শকলে", "সকলে",
            "শকলের", "সকলের", "শবুজ", "সবুজ", "শকাল", "সকাল", "শকালে", "সকালে",
            "শন্ধ্যা", "সন্ধ্যা", "শন্ধ্যায়", "সন্ধ্যায়", "শম্পর্কে", "সম্পর্কে", "শম্পূর্ণ", "সম্পূর্ণ",
            "শম্পূর্ন", "সম্পূর্ণ", "শরাসরি", "সরাসরি", "শরকার", "সরকার", "শরকারি", "সরকারি",
            "শাধারণ", "সাধারণ", "শাধারন", "সাধারণ", "শাধারণত", "সাধারণত", "শঠিক", "সঠিক",
            "শঠিকভাবে", "সঠিকভাবে", "শমান", "সমান", "শম্মান", "সম্মান", "শমাজ", "সমাজ",
            "শুন্দর", "সুন্দর", "শুন্দরভাবে", "সুন্দরভাবে", "শব্দের", "শব্দের",
            "বুযে", "বুঝে", "বুযি", "বুঝি", "বুযতে", "বুঝতে", "বুযলাম", "বুঝলাম",
            "বুযলেন", "বুঝলেন", "বুযবে", "বুঝবে", "বুযবেন", "বুঝবেন", "বুযব", "বুঝব",
            "বুযবো", "বুঝবো", "বুযছে", "বুঝছে", "বুযছি", "বুঝছি", "বুযছেন", "বুঝছেন",
            "বুযতেছে", "বুঝতেছে", "বুযতেছি", "বুঝতেছি", "বুযতেসে", "বুঝতেছে", "বুযতেসি", "বুঝতেছি",
            "বুযেন", "বুঝেন", "বুযা", "বোঝা", "বুযো", "বোঝো", "বুযানো", "বোঝানো",
            "বুযেছে", "বুঝেছে", "বুযেছি", "বুঝেছি", "বুযেছেন", "বুঝেছেন", "বুযতাম", "বুঝতাম",
            "বুযলে", "বুঝলে", "বুযলো", "বুঝলো", "বুজে", "বুঝে", "বুজি", "বুঝি",
            "বুজতে", "বুঝতে", "বুজলাম", "বুঝলাম", "বুজলেন", "বুঝলেন", "বুজবে", "বুঝবে",
            "বুজবেন", "বুঝবেন", "বুজব", "বুঝব", "বুজবো", "বুঝবো", "বুজছে", "বুঝছে",
            "বুজছি", "বুঝছি", "বুজতেছে", "বুঝতেছে", "বুজতেছি", "বুঝতেছি", "বুজতেসে", "বুঝতেছে",
            "বুজেন", "বুঝেন", "বুজো", "বোঝো", "বুজা", "বোঝা", "বুজানো", "বোঝানো",
            "বুজেছে", "বুঝেছে", "বুজেছি", "বুঝেছি", "বুজলে", "বুঝলে",
            "ভালে", "ভালো", "ভাল", "ভালো", "ভালই", "ভালোই", "ভালভাবে", "ভালোভাবে",
            "ভালেভাবে", "ভালোভাবে", "ভালবাসা", "ভালোবাসা", "ভালবাসি", "ভালোবাসি", "ভালবাসে", "ভালোবাসে",
            "ভালবাসো", "ভালোবাসো", "ভালেবাসা", "ভালোবাসা",
            "কিচু", "কিছু", "কিসু", "কিছু", "কিচুই", "কিছুই", "কিসুই", "কিছুই",
            "কিছুটা", "কিছুটা", "ইংগলিশ", "ইংলিশ", "ইঙ্গিলিশ", "ইংলিশ", "ইংলীশ", "ইংলিশ",
            "ইংলিশে", "ইংলিশে", "বাঙ্গলা", "বাংলা", "বাংগ্লা", "বাংলা", "ব্যাঙলা", "বাংলা",
            "ব্যাঙলাউ", "বাংলাও", "অন্ডারস্ট্যান্ড", "আন্ডারস্ট্যান্ড", "অন্দারস্ট্যান্ড", "আন্ডারস্ট্যান্ড",
            "অন্ডারস্ট্যান্ডজ", "আন্ডারস্ট্যান্ডস", "অন্দারস্ট্যান্ডজ", "আন্ডারস্ট্যান্ডস",
            "ক্লির্লি", "ক্লিয়ারলি", "ওয়টেভার", "হোয়াটেভার", "ফনেটিকস", "ফোনেটিকস", "ফনেটিক", "ফোনেটিক",
            "সুপসেড", "সাপোজড", "খাছি", "খাচ্ছি", "খাছে", "খাচ্ছে", "পাছি", "পাচ্ছি",
            "পাছে", "পাচ্ছে", "ঘুমাছি", "ঘুমাচ্ছি", "ঘুমাছে", "ঘুমাচ্ছে", "খুশী", "খুশি",
            "পোষাক", "পোশাক", "হৈতেচে", "হচ্ছে", "হৈতেছে", "হচ্ছে", "হইতেচে", "হচ্ছে",
            "হোইতেসে", "হচ্ছে", "হোইতেছে", "হচ্ছে", "ঠিকমত", "ঠিকমতো", "থিকমতো", "ঠিকমতো",
            "থিকমত", "ঠিকমতো", "ফাতাফাতি", "ফাটাফাটি", "ফতাফাতি", "ফাটাফাটি", "আবস্থা", "অবস্থা",
            "একদাম", "একদম", "সবৈ", "সবই", "লিখতেসি", "লিখতেছি", "বলতেসি", "বলতেছি",
            "করতেসি", "করতেছি", "বেশিভাগ", "বেশিরভাগ", "পরাতা", "পুরাটা", "কলিরলি", "ক্লিয়ারলি",
            "হচছে", "হচ্ছে", "হচছি", "হচ্ছি", "মনেহ", "মনে", "আনশতুকু", "অংশটুকু",
            "অনশতুকু", "অংশটুকু", "মাশ", "মাস", "পৌশ", "পৌষ", "ফালগুন", "ফাল্গুন",
            "চৈত্রো", "চৈত্র", "বৈশাক", "বৈশাখ", "জৈষ্ঠ", "জ্যৈষ্ঠ", "জ্যৈষ্ঠ্য", "জ্যৈষ্ঠ",
            "আষাড়", "আষাঢ়", "শ্রাবন", "শ্রাবণ", "আশ্বীন", "আশ্বিন", "অগ্রহায়ন", "অগ্রহায়ণ",
            "মাগ", "মাঘ", "কিবরদে", "কিবোর্ডে", "কিবর্ডে", "কিবোর্ডে", "কিবরদ", "কিবোর্ড",
            "কিবর্ড", "কিবোর্ড", "কিছুখন", "কিছুক্ষণ", "জড়ে", "জোরে", "জোড়ে", "জোরে",
            "বুজসি", "বুঝছি", "বুজসে", "বুঝছে", "বুযসি", "বুঝছি", "বুযসে", "বুঝছে",
            "বুজতেসি", "বুঝতেছি", "বুজসিলাম", "বুঝছিলাম", "হইসে", "হইছে", "ট্রানজলেটেড", "ট্রান্সলেটেড",
            "ফনেতিকাল", "ফোনেটিক্যাল", "ওয়েরাজ", "হোয়্যারঅ্যাজ", "এক্সপেক্টড", "এক্সপেক্টেড",
            "একুরেত", "অ্যাকিউরেট", "একুরেট", "অ্যাকিউরেট", "একিউরেট", "অ্যাকিউরেট", "একিউরেত", "অ্যাকিউরেট",
            "আকুরাতলি", "অ্যাকিউরেটলি", "আকুরেটলি", "অ্যাকিউরেটলি", "লেখটা", "লেখাটা", "লেখাতা", "লেখাটা",
            "জরুরী", "জরুরি", "সরকারী", "সরকারি", "গাড়ী", "গাড়ি", "বাড়ী", "বাড়ি",
            "শাড়ী", "শাড়ি", "কাহিনী", "কাহিনি", "শ্রেণী", "শ্রেণি", "ধরণ", "ধরন",
            "ধারনা", "ধারণা", "দুরে", "দূরে", "উচিৎ", "উচিত", "জিনিষ", "জিনিস",
            "পুরষ্কার", "পুরস্কার", "নিশ্চই", "নিশ্চয়ই", "ষ্টেশন", "স্টেশন", "মাষ্টার", "মাস্টার",
            "পোষ্ট", "পোস্ট", "ভুত", "ভূত", "বেশী", "বেশি", "দেরী", "দেরি",
            "বাকী", "বাকি", "নীচে", "নিচে", "চাকরী", "চাকরি", "দামী", "দামি",
            "রাজী", "রাজি", "বিদেশী", "বিদেশি", "ডিগ্রী", "ডিগ্রি", "আসামী", "আসামি",
            "দাবী", "দাবি", "গরীব", "গরিব", "ডাইনী", "ডাইনি", "মুরগী", "মুরগি",
            "দাদী", "দাদি", "ঠাণ্ডা", "ঠান্ডা", "প্লীজ", "প্লিজ", "তৈরী", "তৈরি",
            "ইংরেজী", "ইংরেজি", "পাখী", "পাখি", "পৃথিবি", "পৃথিবী", "ইতিমধ্যে", "ইতোমধ্যে",
            "মূহুর্ত", "মুহূর্ত", "মুহুর্ত", "মুহূর্ত", "অদ্ভূত", "অদ্ভুত", "পরিস্কার", "পরিষ্কার",
            "আবিস্কার", "আবিষ্কার", "সাধারন", "সাধারণ", "কারন", "কারণ", "দূর্ঘটনা", "দুর্ঘটনা",
            "দূর্নীতি", "দুর্নীতি", "দূর্বল", "দুর্বল", "ভূল", "ভুল", "সাক্ষাত", "সাক্ষাৎ",
            "যাবত", "যাবৎ", "সনাক্ত", "শনাক্ত", "জানুয়ারী", "জানুয়ারি", "ফেব্রুয়ারী", "ফেব্রুয়ারি",
            "লাইব্রেরী", "লাইব্রেরি", "ডিকশনারী", "ডিকশনারি", "কোম্পানী", "কোম্পানি", "ফ্যাক্টরী", "ফ্যাক্টরি",
            "সেক্রেটারী", "সেক্রেটারি", "ডায়রী", "ডায়রি", "ব্যাটারী", "ব্যাটারি", "মেমোরী", "মেমোরি",
            "গ্যালারী", "গ্যালারি", "স্টোরী", "স্টোরি", "ক্যাটাগরী", "ক্যাটাগরি", "হিস্টরী", "হিস্টরি",
            "ইন্ডাস্ট্রী", "ইন্ডাস্ট্রি", "এনার্জী", "এনার্জি", "টেকনোলজী", "টেকনোলজি", "পলিসী", "পলিসি",
            "সিকিউরিটী", "সিকিউরিটি", "কোয়ালিটী", "কোয়ালিটি", "কমিউনিটী", "কমিউনিটি", "ইউনিভার্সিটী", "ইউনিভার্সিটি",
            "পার্টী", "পার্টি", "কপী", "কপি", "গ্যারান্টী", "গ্যারান্টি", "স্ক্রীন", "স্ক্রিন",
            "ডেক্সটপ", "ডেস্কটপ", "ব্যাক্তি", "ব্যক্তি", "ব্যাক্তিগত", "ব্যক্তিগত", "ব্যাবহার", "ব্যবহার",
            "ব্যাবহারিক", "ব্যবহারিক", "ব্যাবসা", "ব্যবসা", "ব্যাবসায়ী", "ব্যবসায়ী", "ব্যাবস্থা", "ব্যবস্থা",
            "ব্যাবস্থাপনা", "ব্যবস্থাপনা", "ব্যাথা", "ব্যথা", "ব্যাতিক্রম", "ব্যতিক্রম", "ব্যাবহৃত", "ব্যবহৃত",
            "ব্যাস্ত", "ব্যস্ত", "টীম", "টিম", "গবআরদ", "জিবোর্ড", "জিবর্ড", "জিবোর্ড",
            "গিবোর্ড", "জিবোর্ড", "রাডি", "রেডি", "হায়ি", "হয়ে", "ফোনেটিকাল", "ফোনেটিক্যাল",
            "ফনেটিক্যাল", "ফোনেটিক্যাল", "শরৎে", "শরতে", "শরতে", "শরতে", "উপয়ুক্ত", "উপযুক্ত",
            "তপ্তিওন", "টপশন", "থিংয়", "থিংগি"));

    private static final Set<String> JOIN_ENCLITIC_I_BASES = buildSet(
            "সবকিছু", "সব", "কিছু", "এখন", "তখন", "একদম", "খুব", "ভালো", "এখানে", "ওখানে",
            "সেখানে", "সত্যি", "অনেক", "কথা", "একটা", "একটি", "পুরোটা", "পুরাটা", "এটা", "ওটা",
            "সেটা", "সবটা", "সহজে", "সাথে");
    private static final Set<String> JOINABLE_CASE_SUFFIXES = buildSet(
            "কে", "টা", "টি", "তে", "এর", "রা", "গুলো", "গুলা", "ই", "ও");
    private static final Set<String> LOAN_CASE_SUFFIXES = buildSet(
            "টা", "টি", "টার", "টির", "টাকে", "টাতে", "টায়", "টাও", "টাই", "কে", "তে",
            "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে");
    private static final Set<String> TA_GUARANTEED_BASES = buildSet(
            "বানান", "কথা", "কাজ", "জিনিস", "পুরা", "পুরো", "এক");
    private static final Set<String> EKHAN_POSTPOSITIONS = buildSet("থেকে", "পর্যন্ত", "হতে", "দিয়ে", "কার");
    private static final String[] JONI_NA_PREFIXES = {"আমি ", "বুঝে ", "কেন ", "ঠিক ", "কিছু ", "কিছুই ", "তা ", "এটা "};
    private static final String[] SPELLING_FIX_SUFFIXES = {
            "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "ভাবেই", "ভাবে",
            "টার", "টির", "টাকে", "টাতে", "টায়", "টা", "টি",
            "দেরকে", "দের", "তে", "ের", "র", "ে", "য়", "কে", "রা", "ও", "ই"
    };
    private static final String[] CLOTHING_ENCLITICS = {"গুলো", "গুলা", "টা", "টি"};
    private static final String[][] MAJ_MONTH_REPAIRS = {
            {"মাজের", "মাসের"}, {"মাজে", "মাসে"}, {"মাজটা", "মাসটা"}, {"মাজ", "মাস"}
    };

    private static final Set<String> PAY_NA_PRECEDERS = buildSet(
            "জায়গা", "সময়", "সুযোগ", "খুঁজে", "খুজে", "টাকা", "কাজ", "খাবার", "ঘুম", "শান্তি", "খবর",
            "উত্তর", "রাস্তা", "পথ", "উপায়", "বুঝতে", "খাইতে", "খেতে", "ঘুমাইতে", "ঘুমাতে", "দেখতে",
            "শুনতে", "যেতে", "যাইতে", "করতে", "বসতে", "থাকতে", "পড়তে", "লিখতে", "বলতে", "আসতে",
            "চলতে", "দাঁড়াতে", "হাঁটতে", "নিতে", "দিতে", "রাখতে", "খুলতে", "কিছু", "কোনো", "কোন");
    private static final Set<String> DEY_VERB_PRECEDERS = buildSet(
            "যায়", "খায়", "করে", "বলে", "নেয়", "আসে", "হয়", "চলে", "রাখে", "লিখে", "পড়ে",
            "দেখে", "শুনে", "বসে", "পাঠিয়ে", "তুলে", "ছেড়ে", "বাদ", "বানিয়ে", "দেখিয়ে", "শুনিয়ে",
            "বুঝিয়ে", "কিনে", "এনে", "ধরে", "রেখে");
    private static final Set<String> FALAY_PRECEDERS = buildSet(
            "ঘুমায়", "খায়", "যায়", "দেয়", "করে", "বলে", "কেটে", "মেরে", "ভেঙে", "ছিঁড়ে",
            "উড়িয়ে", "নষ্ট", "শেষ", "বাদ", "ছেড়ে", "ভুলে", "হয়ে", "নিয়ে");
    private static final Set<String> BETTER_PRECEDERS = buildSet(
            "চেয়ে", "থেকে", "চাইতে", "অনেক", "খুব", "আরও", "আরো", "একটু", "সবচেয়ে", "বেশি", "কম", "মোটামুটি", "কতটা");
    private static final Set<String> BETTER_FOLLOWERS = buildSet(
            "ইংলিশ", "বানান", "বানানো", "অপশন", "রেজাল্ট", "পারফরম্যান্স", "কোয়ালিটি", "অভিজ্ঞতা", "লাগছে", "লাগে");
    private static final Set<String> RADIO_PRECEDERS = buildSet(
            "বাংলাদেশ", "ঢাকা", "জাতীয়", "সরকারি", "আঞ্চলিক", "বাংলা", "স্বাধীন", "চট্টগ্রাম", "রাজশাহী",
            "খুলনা", "সিলেট", "রংপুর", "আকাশবাণী", "বিবিসি", "পুরোনো", "পুরানো", "স্থানীয়", "কমিউনিটি",
            "এফএম", "একটা", "একটি", "এই");
    private static final Set<String> RADIO_FOLLOWERS = buildSet(
            "কেন্দ্র", "কেন্দ্রে", "কেন্দ্রের", "তরঙ্গ", "যন্ত্র", "সম্প্রচার", "অনুষ্ঠান", "বার্তা", "যোগাযোগ",
            "শিল্পী", "ভবন", "স্টেশন", "সেন্টার", "সংযোগ", "নেটওয়ার্ক", "প্রযুক্তি", "মাধ্যম", "সংবাদ",
            "খবর", "শোনা", "শোনো", "শুনছি", "শুনতাম", "চালানো", "চ্যানেল", "অফিস", "বিভাগ");
    private static final Set<String> LEKH_PREV_NOUN_CTX = buildSet(
            "বাংলা", "বাংলাতে", "পুরোটা", "পুরাটা", "সব", "সাব", "এই", "ভালো", "accurate", "bangla");
    private static final Set<String> LEKH_NEXT_NOUN_CTX = buildSet(
            "আসবে", "আসে", "আসতে", "হয়েছে", "হয়ে", "হচ্ছে", "হয়", "টা");
    private static final Set<String> ALA_PREV = buildSet("ওয়ার্ড", "শব্দ", "নাম", "হে", "ইয়া");
    private static final Set<String> ALA_NEXT = buildSet(
            "তুমি", "রক্ষা", "ভরসা", "হাফেজ", "হাফিজ", "তাআলা", "তায়ালা", "ইজ", "নট");
    private static final Set<String> AL_BLOCKED_NEXT = buildSet(
            "কুরআন", "কোরআন", "হামদুলিল্লাহ", "আলামিন", "মদিনা");
    private static final Set<String> AL_PREV = buildSet("হে", "ইয়া", "মহান", "পরম");
    private static final Set<String> AL_NEXT = buildSet(
            "তুমি", "আমাকে", "আমাদের", "রক্ষা", "ভরসা", "হাফেজ", "হাফিজ", "তাআলা", "তায়ালা",
            "রহমান", "রহিম", "মালিক", "রব");
    private static final Set<String> BENGALI_MONTHS = buildSet(
            "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
            "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র");
    private static final Set<String> ENGLISH_MONTHS_BN = buildSet(
            "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
            "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর");
    private static final Set<String> MONTH_DETERMINERS = buildSet(
            "এই", "গত", "আগামী", "পরের", "আগের", "প্রতি", "কয়", "কত", "কয়েক",
            "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ", "বারো",
            "কোন", "কোনো", "পুরো", "পুরা", "সারা");
    private static final Set<String> JAY_PRECEDING_VERBS = buildSet(
            "চলে", "বোঝা", "খাইতে", "খেতে", "ঘুমাইতে", "ঘুমাতে", "দেখতে", "দেখা", "শুনতে", "শোনা",
            "বলতে", "বলা", "করতে", "করা", "যেতে", "যাইতে", "আসতে", "থাকতে", "থাকা", "পড়তে", "পড়া",
            "লিখতে", "লেখা", "হয়ে", "হতে", "দিয়ে", "নিয়ে", "কমে", "বেড়ে", "ভেঙে", "মিশে", "মরে",
            "হেরে", "উঠে", "বসে", "পাওয়া", "নেওয়া", "দেওয়া", "যাওয়া", "চেনা", "জানা", "মানা",
            "পালিয়ে", "উড়ে", "ভরে", "গলে", "সরে", "ঝরে", "নড়ে", "খুলে", "ঢুকে", "বেরিয়ে",
            "ফিরে", "ছুটে", "দৌড়ে", "পৌঁছে", "এগিয়ে", "পিছিয়ে", "হারিয়ে", "ফুরিয়ে", "শুকিয়ে", "পচে", "গিয়ে");
    private static final Set<String> AA_DEMONSTRATIVE_FOLLOWERS = buildSet(
            "পার্টটা", "পুরো", "পুরা", "পুরোটা", "পুরাটা", "জিনিসটা", "কাজটা", "সমস্যাটা", "ব্যাপারটা",
            "মডেলটা", "কিবোর্ডটা", "লাইনটা", "অ্যাপটা", "জায়গাটা", "লেখাটা", "কথাটা", "কারণে", "জন্য",
            "সময়", "সময়ে", "বারের", "দিকে", "ভাবে", "রকম", "ধরনের", "পর্যন্ত", "অবস্থা", "ক্ষেত্রে", "ব্যাপারে", "বিষয়ে");
    private static final Set<String> AS_ENGLISH_FOLLOWERS = buildSet(
            "ওয়েল", "ইন", "ইফ", "আ", "এ", "দ্য", "ইট", "ইউ", "সুন", "ফার", "লং", "মাচ", "মেনি",
            "পার", "ফর", "টু", "অলওয়েজ", "ইউজুয়াল", "ইজ", "অফ", "পসিবল", "আস", "শোন", "মেনশনড", "এক্সপেক্টেড");
    private static final Set<String> BANGLA_SENTENCE_CUES = buildSet(
            "আমি", "আমরা", "তুমি", "তোমার", "আপনি", "সে", "তারা", "আমার", "করব", "করবো", "করছি",
            "করেছি", "করে", "হবে", "হচ্ছে", "গেছে", "যাব", "যাবো", "আসবে", "বলছি", "থেকে", "আবার",
            "সকালে", "বিকেলে", "রাতে", "দুপুরে", "সন্ধ্যায়", "মডেলটা", "কাজটা", "দিন", "খুব", "অনেক",
            "সব", "কিন্তু", "তাই", "এখন", "ভালো");
    private static final Set<String> CLOTHING_NOUNS_FOR_PORTE = buildSet(
            "জামা", "জুতা", "জুতো", "শাড়ি", "কাপড়", "শার্ট", "প্যান্ট", "চশমা", "পাঞ্জাবি", "গেঞ্জি",
            "টুপি", "ঘড়ি", "মালা", "স্যান্ডেল", "বোরকা", "হিজাব", "মাস্ক", "পোশাক", "জ্যাকেট", "কোট",
            "সোয়েটার", "ব্লাউজ", "লুঙ্গি", "ওড়না", "মোজা", "বেল্ট", "জামাকাপড়");
    private static final Set<String> STUDY_PORTE_PREV = buildSet(
            "বই", "বইটা", "বইগুলো", "কোরআন", "কুরআন", "নামাজ", "নামায", "দোয়া", "হাদিস", "সূরা", "সুরা",
            "পড়া", "গল্প", "কবিতা", "খবর", "পত্রিকা", "সংবাদপত্র", "উপন্যাস", "ক্লাস", "ক্লাসে", "স্কুলে",
            "কলেজে", "মাদ্রাসায়", "মাদরাসায়", "বিশ্ববিদ্যালয়ে", "ইউনিভার্সিটিতে", "কোচিংয়ে", "টিউশনিতে",
            "প্রাইভেট", "প্রাইভেটে", "লাইব্রেরিতে", "টেবিলে");
    private static final Set<String> STUDY_PORTE_NEXT = buildSet(
            "যায়", "যাই", "যাব", "যাবো", "যাচ্ছে", "যাচ্ছি", "গেছে", "গেছি", "গিয়েছে",
            "বসে", "বসব", "বসবো", "বসবে", "বসেছে", "বসেছি", "শিখছে", "শিখেছে", "ভালোবাসে", "ভালোবাসি");

    private GboardRamblerBanglaNormalizer() {}

    public static String normalize(String input, boolean banglaOnly) {
        return normalizeInternal(input, banglaOnly, false);
    }

    static String normalizeInternal(String input, boolean banglaOnly, boolean runAutoPunct) {
        if (input == null || input.isEmpty() || !containsBengali(input)) return input;

        String text = GboardRamblerBanglaLexicon.fixIllegalJofola(
                stripDoubleNukta(Normalizer.normalize(input, Normalizer.Form.NFC)));

        StringBuilder sb = new StringBuilder(text.length() + 8);
        int len = text.length(), i = 0;
        while (i < len) {
            if (!isBengaliWordChar(text.charAt(i))) {
                sb.append(text.charAt(i++));
                continue;
            }
            int end = i + 1;
            while (end < len && isBengaliWordChar(text.charAt(end))) end++;
            String word = text.substring(i, end);
            if (!userDictWords.contains(word)) {
                boolean morphFixed = false;
                if (word.length() >= 4 && (word.endsWith("ংএর") || word.endsWith("\u0982\u09c7\u09b0"))) {
                    word = word.substring(0, word.length() - 3) + "ংয়ের";
                    morphFixed = true;
                } else if (word.length() >= 3 && (word.endsWith("ংএ") || word.endsWith("\u0982\u09c7"))) {
                    word = word.substring(0, word.length() - 2) + "ংয়ে";
                    morphFixed = true;
                } else if (word.length() >= 3 && word.endsWith("\u09ce\u09c7\u09b0")) {
                    word = word.substring(0, word.length() - 3) + "\u09a4\u09c7\u09b0";
                    morphFixed = true;
                } else if (word.length() >= 3 && word.endsWith("\u09ce\u09c7")) {
                    word = word.substring(0, word.length() - 2) + "\u09a4\u09c7";
                    morphFixed = true;
                }
                String fixed = lookupSpellingFix(word);
                if (fixed != null) {
                    word = fixed;
                } else if (!morphFixed) {
                    String loanRepaired = GboardRamblerLoanRepair.repairWord(word);
                    if (loanRepaired != null) word = loanRepaired;
                    else if (!GboardRamblerLoanSpell.isKnownLoanOutput(word)) {
                        word = GboardRamblerBanglaLexicon.correctWord(word);
                    }
                }
            }

            if (end + 1 < len && isHyphen(text.charAt(end))) {
                char dashCh = text.charAt(end), nextCh = text.charAt(end + 1);
                if (isBengaliWordChar(nextCh)) {
                    int sufEnd = end + 2;
                    while (sufEnd < len && isBengaliWordChar(text.charAt(sufEnd))) sufEnd++;
                    String suffix = text.substring(end + 1, sufEnd);
                    if ("\u0986\u0987".equals(suffix)) {
                        suffix = "\u0987";
                    } else if (!userDictWords.contains(suffix)) {
                        String fixedSuffix = SPELLING_FIXES.get(suffix);
                        if (fixedSuffix != null) suffix = fixedSuffix;
                        else if (!GboardRamblerLoanSpell.isKnownLoanOutput(suffix)) {
                            suffix = GboardRamblerBanglaLexicon.correctWord(suffix);
                        }
                    }
                    if ("লেখ".equals(word) && ("\u099f\u09be".equals(suffix) || "\u099f\u09bf".equals(suffix)
                            || "\u099f\u09be\u0993".equals(suffix) || "\u099f\u09be\u0987".equals(suffix))) {
                        sb.append("লেখা").append(suffix);
                        i = sufEnd;
                        continue;
                    }
                    if (("\u0987".equals(suffix) && JOIN_ENCLITIC_I_BASES.contains(word))
                            || (JOINABLE_CASE_SUFFIXES.contains(suffix)
                                    && (GboardRamblerBanglaLexicon.isValid(word + suffix)
                                            || isGuaranteedJoin(word, suffix)))) {
                        sb.append(word).append(suffix);
                    } else {
                        sb.append(word).append(dashCh).append(suffix);
                    }
                    i = sufEnd;
                    continue;
                } else if ((dashCh == '-' || dashCh == '\u2010' || dashCh == '\u2011')
                        && (nextCh == 'i' || nextCh == 'o' || nextCh == 'e')
                        && (end + 2 >= len || !Character.isLetter(text.charAt(end + 2)))) {
                    if (nextCh == 'i') {
                        sb.append(word).append(JOIN_ENCLITIC_I_BASES.contains(word) ? "\u0987" : "-\u0987");
                    } else {
                        sb.append(word).append(nextCh == 'o' ? "-\u0993" : "-\u098f");
                    }
                    i = end + 2;
                    continue;
                }
            }
            sb.append(word);
            i = end;
        }
        String out = sb.toString();

        for (String[] pair : PHRASE_FIXES) {
            if (out.contains(pair[0])) out = replacePhraseBounded(out, pair[0], pair[1], true);
        }
        for (String[] pair : PREFIX_PHRASE_FIXES) {
            if (out.contains(pair[0])) out = replacePhraseBounded(out, pair[0], pair[1], false);
        }
        if (out.contains("এখান")) out = fixStandaloneEkhanToEkhon(out);
        if (out.contains("পে না") || out.contains("ডে") || out.contains("ফলায়")) out = fixSpokenBdVerbSlips(out);
        if (out.contains("বেতার")) out = fixContextualBetarToBetter(out);
        if (out.contains("জনি না")) out = fixClauseFinalJoniNa(out);
        out = GboardRamblerBanglaLM.disambiguateSentence(out, userDictWords);
        if (out.contains("পরতে")) out = fixContextualStudyPorteToPordte(out);
        out = fixBengaliCalendarContext(out);
        if (out.contains("লেখ")) out = fixNounLekhToLekha(out);
        if (out.contains("আল")) out = fixAllahContext(out);
        if (out.contains("জে") || out.contains("বোঝা যে")) out = fixVerbJeToJay(out);
        if (out.contains("আ ")) out = fixStandaloneAaDemonstrative(out);
        if (out.contains("অ্যাজ")) out = fixContextualAsToAj(out);
        if (runAutoPunct) out = applyAutoPunctuation(out);
        if (out.indexOf('.') >= 0) out = normalizeSentencePeriodsToDari(out);
        return out;
    }

    private static String lookupSpellingFix(String word) {
        String exact = SPELLING_FIXES.get(word);
        if (exact != null) return exact;
        int len = word.length();
        for (String suf : SPELLING_FIX_SUFFIXES) {
            if (len > suf.length() + 1 && word.endsWith(suf)) {
                String fixedStem = SPELLING_FIXES.get(word.substring(0, len - suf.length()));
                if (fixedStem != null && !fixedStem.isEmpty()) {
                    if (GboardRamblerBanglaLexicon.isSuffixCompatible(fixedStem, suf)) return fixedStem + suf;
                    if ("\u09c7\u09b0".equals(suf) && GboardRamblerBanglaLexicon.isSuffixCompatible(fixedStem, "\u09b0")) {
                        return fixedStem + "\u09b0";
                    }
                }
            }
        }
        return null;
    }

    private static String stripDoubleNukta(String text) {
        if (text.indexOf('\u09bc') < 0) return text;
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u09bc' && sb.length() > 0) {
                char prev = sb.charAt(sb.length() - 1);
                if (prev == '\u09bc' || prev == '\u09dc' || prev == '\u09dd' || prev == '\u09df') continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    static String normalizeSentencePeriodsToDari(String text) {
        if (text == null || text.indexOf('.') < 0) return text;
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c == '.') {
                boolean prevBn = i > 0 && isBengaliWordChar(text.charAt(i - 1));
                boolean prevDigit = !prevBn && i > 0 && isBengaliDigit(text.charAt(i - 1));
                boolean ellipsis = (i > 0 && text.charAt(i - 1) == '.') || (i + 1 < len && text.charAt(i + 1) == '.');
                boolean nextBound = i + 1 == len || Character.isWhitespace(text.charAt(i + 1))
                        || text.charAt(i + 1) == '"' || text.charAt(i + 1) == '\u201d' || text.charAt(i + 1) == ')';
                if (!ellipsis && nextBound && (prevBn || (prevDigit && isSentenceEndingBengaliNumber(text, i)))) {
                    sb.append('\u0964');
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static boolean isSentenceEndingBengaliNumber(String text, int dotIdx) {
        int numStart = dotIdx - 1;
        while (numStart > 0) {
            char prev = text.charAt(numStart - 1);
            if (isBengaliDigit(prev) || (prev == '.' && numStart >= 2 && isBengaliDigit(text.charAt(numStart - 2)))) {
                numStart--;
            } else {
                break;
            }
        }
        int j = numStart - 1;
        while (j >= 0 && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) j--;
        if (j < 0 || text.charAt(j) == '\n' || text.charAt(j) == '\r') return false;
        char prevNonSpace = text.charAt(j);
        boolean afterSentenceEnd = prevNonSpace == '.' || prevNonSpace == '\u0964'
                || prevNonSpace == '?' || prevNonSpace == '!';
        return !(afterSentenceEnd && dotIdx + 1 < text.length()
                && Character.isWhitespace(text.charAt(dotIdx + 1)) && (dotIdx - numStart) <= 2);
    }

    private static boolean isBlockedBoundaryChar(char c, int mode) {
        if (mode == BOUNDARY_BN) return isBengaliWordChar(c);
        if (mode == BOUNDARY_ANY_NO_HYPHEN) return isAnyWordChar(c) || isHyphen(c);
        return isAnyWordChar(c);
    }

    private static String replaceBoundedIf(
            String text, String target, String replacement, int boundaryMode, MatchGate gate) {
        int n = text.length(), tLen = target.length(), last = 0, i = 0;
        StringBuilder sb = null;
        while (i < n) {
            int idx = text.indexOf(target, i);
            if (idx < 0) break;
            int end = idx + tLen;
            boolean leftOk = idx == 0 || !isBlockedBoundaryChar(text.charAt(idx - 1), boundaryMode);
            boolean rightOk = end == n || !isBlockedBoundaryChar(text.charAt(end), boundaryMode);
            if (leftOk && rightOk && gate.matches(text, idx, end)) {
                if (sb == null) sb = new StringBuilder(n + 8);
                sb.append(text, last, idx).append(replacement);
                last = end;
                i = end;
                continue;
            }
            i = idx + 1;
        }
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    private static String replacePhraseBounded(String text, String src, String dst, boolean requireRightBoundary) {
        int srcLen = src.length(), n = text.length(), last = 0, i = 0;
        StringBuilder sb = null;
        while (i < n) {
            int idx = text.indexOf(src, i);
            if (idx < 0) break;
            int end = idx + srcLen;
            boolean leftOk = idx == 0 || !isBengaliWordChar(text.charAt(idx - 1));
            boolean rightOk = !requireRightBoundary || end == n || !isBengaliWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                if (sb == null) sb = new StringBuilder(n + 8);
                sb.append(text, last, idx).append(dst);
                last = end;
                i = end;
            } else {
                i = idx + 1;
            }
        }
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    private static String fixStandaloneEkhanToEkhon(String text) {
        return replaceBoundedIf(text, "এখান", "এখন", BOUNDARY_BN, (s, idx, after) -> {
            int n = s.length();
            if (after < n && Character.isWhitespace(s.charAt(after))) {
                int nw = after + 1;
                while (nw < n && Character.isWhitespace(s.charAt(nw))) nw++;
                int nwEnd = nw;
                while (nwEnd < n && isBengaliWordChar(s.charAt(nwEnd))) nwEnd++;
                if (EKHAN_POSTPOSITIONS.contains(s.substring(nw, nwEnd))) return false;
            }
            return true;
        });
    }

    private static String fixClauseFinalJoniNa(String text) {
        return replaceBoundedIf(text, "জনি না", "জানি না", BOUNDARY_BN, (s, idx, after) -> {
            int n = s.length(), nextNonSpace = after;
            while (nextNonSpace < n && Character.isWhitespace(s.charAt(nextNonSpace))) nextNonSpace++;
            return nextNonSpace == n || isClauseEndChar(s.charAt(nextNonSpace)) || hasPrecedingWordContext(s, idx);
        });
    }

    private static boolean isClauseEndChar(char c) {
        return c == '\u0964' || c == '.' || c == ',' || c == '?' || c == '!' || c == ';' || c == '\u2014';
    }

    private static boolean hasPrecedingWordContext(String text, int idx) {
        for (String p : JONI_NA_PREFIXES) {
            int start = idx - p.length();
            if (start >= 0 && text.regionMatches(start, p, 0, p.length())
                    && (start == 0 || !isBengaliWordChar(text.charAt(start - 1)))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGuaranteedJoin(String word, String suffix) {
        if ("কে".equals(suffix)) return "কাল".equals(word) || "আজ".equals(word);
        return "টা".equals(suffix) && TA_GUARANTEED_BASES.contains(word);
    }

    /** Morphophonemically attaches Bengali case/classifier suffixes onto converted loanwords in Pure Bangla mode. */
    static String tryJoinBanglaOnlyLoanCaseSuffix(String word, String suffix) {
        if (word == null || word.length() < 2 || suffix == null || suffix.isEmpty()) return null;
        char last = word.charAt(word.length() - 1);
        if (last == '\u09cd' || last == '\u0981') return null;
        boolean endsCons = (last >= '\u0995' && last <= '\u09b9')
                || last == '\u09dc' || last == '\u09dd' || last == '\u09df' || last == '\u09bc';
        boolean endsVowelOrSign = (last >= '\u09be' && last <= '\u09cc')
                || (last >= '\u0985' && last <= '\u0994') || last == '\u09d7';
        if ("এর".equals(suffix)) {
            return endsCons ? (word + "\u09c7\u09b0") : (endsVowelOrSign ? (word + "\u09b0") : null);
        }
        if ("এ".equals(suffix)) return endsCons ? (word + "\u09c7") : null;
        return LOAN_CASE_SUFFIXES.contains(suffix) ? (word + suffix) : null;
    }

    private static String fixContextualBetarToBetter(String text) {
        if (text == null || !text.contains("বেতার") || userDictWords.contains("বেতার")) return text;
        return replaceBoundedIf(text, "বেতার", "বেটার", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            return !(RADIO_PRECEDERS.contains(prev) || RADIO_FOLLOWERS.contains(next))
                    && (BETTER_PRECEDERS.contains(prev) || BETTER_FOLLOWERS.contains(next));
        });
    }

    private static String fixSpokenBdVerbSlips(String text) {
        String out = text;
        if (out.contains("পে না") && !userDictWords.contains("পে")) {
            out = replaceBoundedIf(out, "পে না", "পায় না", BOUNDARY_ANY, (s, idx, end) -> {
                String prev = extractWord(s, idx, -1, false);
                return PAY_NA_PRECEDERS.contains(prev) || (prev.length() >= 4 && prev.endsWith("ইতে"));
            });
        }
        if (out.contains("ডে") && !userDictWords.contains("ডে")) {
            out = replaceBoundedIf(out, "ডে", "দেয়", BOUNDARY_ANY,
                    (s, idx, end) -> DEY_VERB_PRECEDERS.contains(extractWord(s, idx, -1, true)));
        }
        if (out.contains("ফলায়") && !userDictWords.contains("ফলায়")) {
            out = replaceBoundedIf(out, "ফলায়", "ফালায়", BOUNDARY_ANY,
                    (s, idx, end) -> FALAY_PRECEDERS.contains(extractWord(s, idx, -1, true)));
        }
        return out;
    }

    private static String fixNounLekhToLekha(String text) {
        return replaceBoundedIf(text, "লেখ", "লেখা", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false).toLowerCase(Locale.US);
            String next = extractWord(s, end, 1, false);
            return LEKH_PREV_NOUN_CTX.contains(prev)
                    || LEKH_NEXT_NOUN_CTX.contains(next)
                    || isHyphen(nextNonSpaceChar(s, end));
        });
    }

    private static String fixAllahContext(String text) {
        String out = replaceBoundedIf(text, "আলা", "আল্লাহ", BOUNDARY_ANY_NO_HYPHEN, (s, idx, end) ->
                ALA_PREV.contains(extractWord(s, idx, -1, false))
                        || ALA_NEXT.contains(extractWord(s, end, 1, false)));
        return replaceBoundedIf(out, "আল", "আল্লাহ", BOUNDARY_ANY_NO_HYPHEN, (s, idx, end) -> {
            String next = extractWord(s, end, 1, false);
            return !AL_BLOCKED_NEXT.contains(next)
                    && (AL_PREV.contains(extractWord(s, idx, -1, false)) || AL_NEXT.contains(next));
        });
    }

    private static String fixBengaliCalendarContext(String text) {
        String out = text;
        if (out.contains("ভদ্র") && !userDictWords.contains("ভদ্র")) {
            out = replaceBoundedIf(out, "ভদ্র", "ভাদ্র", BOUNDARY_ANY, (s, idx, end) -> {
                String ns = extractWord(s, end, 1, false);
                return "মাস".equals(ns) || "মাসে".equals(ns) || "মাসের".equals(ns)
                        || BENGALI_MONTHS.contains(extractWord(s, idx, -1, true))
                        || BENGALI_MONTHS.contains(extractWord(s, end, 1, true));
            });
        }
        if (out.contains("আসার") && !userDictWords.contains("আসার")) {
            out = replaceBoundedIf(out, "আসার", "আষাঢ়", BOUNDARY_ANY, (s, idx, end) -> {
                String ns = extractWord(s, end, 1, false);
                String pc = extractWord(s, idx, -1, true), nc = extractWord(s, end, 1, true);
                return "মাস".equals(ns) || "মাসে".equals(ns) || "মাসের".equals(ns)
                        || "জ্যৈষ্ঠ".equals(pc) || "বৈশাখ".equals(pc)
                        || "শ্রাবণ".equals(nc) || "ভাদ্র".equals(nc) || "ভদ্র".equals(nc);
            });
        }
        if (out.contains("মাজ")) {
            for (String[] pair : MAJ_MONTH_REPAIRS) {
                if (!userDictWords.contains(pair[0]) && out.contains(pair[0])) {
                    out = replaceBoundedIf(out, pair[0], pair[1], BOUNDARY_ANY, (s, idx, end) -> {
                        String prev = extractWord(s, idx, -1, false);
                        return BENGALI_MONTHS.contains(prev) || ENGLISH_MONTHS_BN.contains(prev)
                                || MONTH_DETERMINERS.contains(prev) || isNumericToken(prev);
                    });
                }
            }
        }
        return out;
    }

    private static String fixVerbJeToJay(String text) {
        String out = text;
        if (out.contains("জে") && !userDictWords.contains("জে")) {
            out = replaceBoundedIf(out, "জে", "যায়", BOUNDARY_ANY,
                    (s, idx, end) -> JAY_PRECEDING_VERBS.contains(extractWord(s, idx, -1, false)));
        }
        if (out.contains("বোঝা যে")) {
            out = replaceBoundedIf(out, "বোঝা যে", "বোঝা যায়", BOUNDARY_ANY, (s, idx, end) -> {
                char nextCh = nextNonSpaceChar(s, end);
                String next = extractWord(s, end, 1, false);
                return nextCh == 0 || isClauseEndChar(nextCh)
                        || "নাকি".equals(next) || "কিনা".equals(next) || "না".equals(next);
            });
        }
        return out;
    }

    private static String fixStandaloneAaDemonstrative(String text) {
        StringBuilder sb = null;
        int n = text.length(), last = 0, i = 0;
        while (i < n) {
            int idx = text.indexOf("আ ", i);
            if (idx < 0) break;
            int end = idx + 1;
            if (idx == 0 || !isAnyWordChar(text.charAt(idx - 1))) {
                String next = extractWord(text, end, 1, false);
                String repl = AA_DEMONSTRATIVE_FOLLOWERS.contains(next) ? "এই"
                        : (isNumericToken(next) ? "এ" : null);
                if (repl != null) {
                    if (sb == null) sb = new StringBuilder(n + 8);
                    sb.append(text, last, idx).append(repl);
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    private static String fixContextualAsToAj(String text) {
        if (userDictWords.contains("অ্যাজ")) return text;
        boolean hasBanglaCue = false;
        for (int pos = 0, n = text.length(); pos < n; ) {
            if (isBengaliWordChar(text.charAt(pos))) {
                int wEnd = pos + 1;
                while (wEnd < n && isBengaliWordChar(text.charAt(wEnd))) wEnd++;
                if (BANGLA_SENTENCE_CUES.contains(text.substring(pos, wEnd))) {
                    hasBanglaCue = true;
                    break;
                }
                pos = wEnd;
            } else {
                pos++;
            }
        }
        if (!hasBanglaCue) return text;
        return replaceBoundedIf(text, "অ্যাজ", "আজ", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            return (prev.isEmpty() || !GboardRamblerLoanSpell.isKnownLoanOutput(prev))
                    && !AS_ENGLISH_FOLLOWERS.contains(next);
        });
    }

    private static boolean isClothingNounForPorte(String word) {
        if (word == null || word.isEmpty()) return false;
        if (CLOTHING_NOUNS_FOR_PORTE.contains(word)) return true;
        for (String suf : CLOTHING_ENCLITICS) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)
                    && CLOTHING_NOUNS_FOR_PORTE.contains(word.substring(0, word.length() - suf.length()))) {
                return true;
            }
        }
        return false;
    }

    private static String fixContextualStudyPorteToPordte(String text) {
        return replaceBoundedIf(text, "পরতে", "পড়তে", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            boolean blockedClothing = isClothingNounForPorte(prev)
                    || (prev.isEmpty() && isClothingNounForPorte(extractWord(s, idx, -1, true)));
            return !blockedClothing && (STUDY_PORTE_PREV.contains(prev) || STUDY_PORTE_NEXT.contains(next));
        });
    }

    private static boolean isAnyWordChar(char c) {
        return isBengaliWordChar(c) || isBengaliDigit(c) || isAsciiLatin(c) || (c >= '0' && c <= '9');
    }

    private static String extractWord(String text, int pos, int dir, boolean crossComma) {
        int n = text.length();
        if (dir < 0) {
            int j = pos - 1;
            while (j >= 0 && isSkipSep(text.charAt(j), crossComma)) j--;
            int end = j + 1;
            while (j >= 0 && isAnyWordChar(text.charAt(j))) j--;
            return end > j + 1 ? text.substring(j + 1, end) : "";
        }
        int j = pos;
        while (j < n && isSkipSep(text.charAt(j), crossComma)) j++;
        int start = j;
        while (j < n && isAnyWordChar(text.charAt(j))) j++;
        return j > start ? text.substring(start, j) : "";
    }

    private static boolean isSkipSep(char c, boolean crossComma) {
        return c == ' ' || c == '\t' || (crossComma && c == ',');
    }

    private static char nextNonSpaceChar(String text, int pos) {
        int n = text.length(), j = pos;
        while (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) j++;
        return j < n ? text.charAt(j) : 0;
    }

    private static boolean isNumericToken(String s) {
        if (s == null || s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!((c >= '0' && c <= '9') || isBengaliDigit(c))) return false;
        }
        return true;
    }

    private static Set<String> buildSet(String... items) {
        return Collections.unmodifiableSet(stringSet(items));
    }
}
