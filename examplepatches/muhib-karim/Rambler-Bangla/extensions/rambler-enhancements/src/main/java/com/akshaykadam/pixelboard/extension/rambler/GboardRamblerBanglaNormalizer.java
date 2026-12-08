package com.akshaykadam.pixelboard.extension.rambler;

import java.text.Normalizer;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Post-ASR & post-LLM Bengali orthography normalizer.
 *
 * <p>Runs on ALL Bengali output in Pure Bangla ({@code layout == 1}) and Mixed Bangla + English
 * ({@code layout == 2}), even when the on-device Rambler LLM emitted 100% Bengali Unicode with
 * zero Latin characters. Repairs common phonetic/LLM Bengali spelling mistakes (such as
 * {@code শবকিছু} -> {@code সবকিছু}, {@code শবকিছু-আই} -> {@code সবকিছুই}, {@code বুযে} -> {@code বুঝে},
 * {@code ভালে} -> {@code ভালো}, {@code ওয়টেভার} -> {@code হোয়াটেভার}) with exact token-boundary
 * matching so valid Bengali words are never altered.</p>
 */
public final class GboardRamblerBanglaNormalizer {

    private static volatile Set<String> userDictWords = Collections.emptySet();

    /**
     * Pluggable interface for on-device Bengali Auto-Punctuation (Colab CRF model, Agent 14).
     */
    public interface AutoPunctuator {
        String punctuate(String text, String mode);
    }

    private static volatile AutoPunctuator autoPunctuator;

    /** Registers (or clears with {@code null}) the on-device Auto-Punctuation CRF implementation. */
    public static void setAutoPunctuator(AutoPunctuator punctuator) {
        autoPunctuator = punctuator;
    }

    public static AutoPunctuator getAutoPunctuator() {
        return autoPunctuator;
    }

    /**
     * Static hook for on-device Bengali Auto-Punctuation ({@link GboardRamblerPunctuation}).
     * Honors {@code pref_rambler_auto_punctuation_enabled} and {@code pref_rambler_auto_punctuation_mode},
     * returning {@code text} unchanged when disabled or in {@code "off"} mode.
     */
    public static String applyAutoPunctuation(String text) {
        return applyAutoPunctuation(text, GboardRamblerScriptFixSettings.getAutoPunctuationMode());
    }

    public static String applyAutoPunctuation(String text, String mode) {
        if (!GboardRamblerScriptFixSettings.isAutoPunctuationEnabled()) {
            return text;
        }
        return runAutoPunctuationUnchecked(text, mode);
    }

    public static String applyAutoPunctuation(String text, String mode, boolean enabled) {
        if (!enabled) {
            return text;
        }
        return runAutoPunctuationUnchecked(text, mode);
    }

    static String runAutoPunctuationUnchecked(String text, String mode) {
        if (text == null || text.isEmpty() || !hasBengaliChar(text)) {
            return text;
        }
        String effectiveMode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(mode);
        if (GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(effectiveMode)) {
            return text;
        }
        try {
            AutoPunctuator punct = autoPunctuator;
            String punctuated = (punct != null)
                    ? punct.punctuate(text, effectiveMode)
                    : GboardRamblerPunctuation.punctuate(text, effectiveMode);
            return punctuated == null ? text : punctuated;
        } catch (Throwable ignored) {
            return text;
        }
    }

    /** Updates the in-memory set of user voice-dictionary words excluded from lexicon coercion. */
    public static void setUserDictionaryWords(java.util.Collection<String> words) {
        if (words == null || words.isEmpty()) {
            userDictWords = Collections.emptySet();
            return;
        }
        HashSet<String> next = new HashSet<>(words.size());
        for (String w : words) {
            if (w == null) {
                continue;
            }
            String trimmed = w.trim();
            if (!trimmed.isEmpty()) {
                next.add(Normalizer.normalize(trimmed, Normalizer.Form.NFC));
            }
        }
        userDictWords = next.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(next);
    }

    private static final Map<String, String> SPELLING_FIXES;
    private static final Set<String> JOIN_ENCLITIC_I_BASES;
    private static final String[][] PHRASE_FIXES = {
        {"সুন্দর ভাবেই", "সুন্দরভাবেই"},
        {"ভালো ভাবেই", "ভালোভাবেই"},
        {"সঠিক ভাবেই", "সঠিকভাবেই"},
        {"সহজ ভাবেই", "সহজভাবেই"},
        {"সম্পূর্ণ ভাবেই", "সম্পূর্ণভাবেই"},
        {"স্বাভাবিক ভাবেই", "স্বাভাবিকভাবেই"},
        {"সাধারণ ভাবেই", "সাধারণভাবেই"},
        {"সুন্দর ভাবে", "সুন্দরভাবে"},
        {"ভালো ভাবে", "ভালোভাবে"},
        {"সঠিক ভাবে", "সঠিকভাবে"},
        {"সহজ ভাবে", "সহজভাবে"},
        {"সম্পূর্ণ ভাবে", "সম্পূর্ণভাবে"},
        {"স্বাভাবিক ভাবে", "স্বাভাবিকভাবে"},
        {"সাধারণ ভাবে", "সাধারণভাবে"},
        {"রাইট নাউ", "রাইট নাও"},
        {"বানান তা", "বানানটা"},
        {"কথা তা", "কথাটা"},
        {"জিনিস তা", "জিনিসটা"},
        {"ব্যাপার তা", "ব্যাপারটা"},
        {"কাজ তা", "কাজটা"},
        {"নাম তা", "নামটা"},
        {"সময় তা", "সময়টা"},
        {"অ্যাপ তা", "অ্যাপটা"},
        {"ফোন তা", "ফোনটা"},
        {"আপডেট তা", "আপডেটটা"},
        {"স্পেলিং তা", "স্পেলিংটা"},
        {"জায়গা তা", "জায়গাটা"},
        {"প্রশ্ন তা", "প্রশ্নটা"},
        {"বাংলা টা", "বাংলাটা"},
        {"বাংলা তা", "বাংলাটা"},
        {"কথা টা", "কথাটা"},
        {"বানান টা", "বানানটা"},
        {"কাজ টা", "কাজটা"},
        {"জিনিস টা", "জিনিসটা"},
        {"ব্যাপার টা", "ব্যাপারটা"},
        {"সময় টা", "সময়টা"},
        {"সব টা", "সবটা"},
        {"পুরো টা", "পুরোটা"},
        {"পুরা টা", "পুরাটা"},
        {"পুরো পুরি", "পুরোপুরি"},
        {"পুরা পুরি", "পুরাপুরি"},
        {"মনচচে", "মনে হচ্ছে"},
        {"মনচছে", "মনে হচ্ছে"},
        {"উত্তর তা", "উত্তরটা"},
        {"এখান তো", "এখন তো"},
        {"মাছ অ্যাকিউরেট", "মাচ অ্যাকিউরেট"},
        {"আগের চে", "আগের চেয়ে"},
        {"তার চে", "তার চেয়ে"},
        {"এর চে", "এর চেয়ে"},
        {"আমার চে", "আমার চেয়ে"},
        {"তোমার চে", "তোমার চেয়ে"},
        {"কিবোর্ড এ", "কিবোর্ডে"},
        {"কীবোর্ড এ", "কিবোর্ডে"},
        {"ফোন এ", "ফোনে"},
        {"অ্যাপ এ", "অ্যাপে"},
        {"এটা তে", "এটাতে"},
        {"ওটা তে", "ওটাতে"},
        {"যোগা যোগ", "যোগাযোগ"},
        {"আশে পাশে", "আশেপাশে"},
        {"আসে পাশে", "আশেপাশে"},
        {"সবাই মাইল", "সবাই মিলে"},
        {"গান সোনা", "গান শোনা"},
        {"সেটা তে", "সেটাতে"},
        {"আল্লাহর নেম", "আল্লাহর নামে"},
        {"লেখ টা", "লেখাটা"},
        // Pattern repairs (longest phrases first), all word-bounded at both ends:
        {"অনেকের জর্জ জর্জ", "অনেক জোরে জোরে"},
        {"অনেকের জর্জ", "অনেক জোরে"},
        {"অনেকের জোরে", "অনেক জোরে"},
        {"অনেকের দিন ধরে", "অনেক দিন ধরে"},
        {"অনেকের ডিন ধরে", "অনেক দিন ধরে"},
        {"অনেকের দিন পর", "অনেক দিন পর"},
        {"অনেকের ডিন পর", "অনেক দিন পর"},
        {"অনেকের দিন পরে", "অনেক দিন পরে"},
        {"অনেকের ডিন পরে", "অনেক দিন পরে"},
        {"অনেকের দিন আগে", "অনেক দিন আগে"},
        {"অনেকের ডিন আগে", "অনেক দিন আগে"},
        {"অনেকের দিন হলো", "অনেক দিন হলো"},
        {"অনেকের দিন হয়ে", "অনেক দিন হয়ে"},
        {"অনেকের বানান ভুল", "অনেক বানান ভুল"},
        {"অনেকের বেশি", "অনেক বেশি"},
        {"অনেকের কম", "অনেক কম"},
        {"অনেকের দূর", "অনেক দূর"},
        {"অনেকের দূরে", "অনেক দূরে"},
        {"অনেকের দেরি", "অনেক দেরি"},
        {"ডিন ধরে", "দিন ধরে"},
        {"ডিন পর", "দিন পর"},
        {"ডিন পরে", "দিন পরে"},
        {"ডিন আগে", "দিন আগে"},
        {"ডিন যাবৎ", "দিন যাবৎ"},
        {"ডিন রাত", "দিন রাত"},
        {"সারা ডিন", "সারা দিন"},
        {"প্রতি ডিন", "প্রতি দিন"},
        {"কত ডিন", "কত দিন"},
        {"কয় ডিন", "কয় দিন"},
        {"কয়েক ডিন", "কয়েক দিন"},
        {"অনেক ডিন", "অনেক দিন"},
        {"দুই ডিন", "দুই দিন"},
        {"তিন ডিন", "তিন দিন"},
        {"চার ডিন", "চার দিন"},
        {"পাঁচ ডিন", "পাঁচ দিন"},
        {"সাত ডিন", "সাত দিন"},
        {"দশ ডিন", "দশ দিন"},
        {"আজকের ডিন", "আজকের দিন"},
        {"পরের ডিন", "পরের দিন"},
        {"আগের ডিন", "আগের দিন"},
        {"শেষ ডিন", "শেষ দিন"},
        {"জর্জ জর্জ", "জোরে জোরে"},
        {"জর্জ করে", "জোরে করে"},
        {"একটু জর্জ", "একটু জোরে"},
        {"আরো জর্জ", "আরো জোরে"},
        {"আরও জর্জ", "আরও জোরে"},
        {"খুব জর্জ", "খুব জোরে"},
        {"অনেক জর্জ", "অনেক জোরে"},
        {"জর্জ শব্দ", "জোরে শব্দ"},
        {"জর্জ আওয়াজ", "জোরে আওয়াজ"},
        {"আসতে কথা", "আস্তে কথা"},
        {"আসতে আসতে", "আস্তে আস্তে"},
        {"আসতে আস্তে", "আস্তে আস্তে"},
        {"আস্তে আসতে", "আস্তে আস্তে"},
        {"আসতে করে", "আস্তে করে"},
        {"আসতে শোনা", "আস্তে শোনা"},
        {"পুরোটা কলিন", "পুরোটা ক্লিন"},
        {"পুরত বাংলা", "পুরোটা বাংলা"},
        {"পুরত কথা", "পুরোটা কথা"},
        {"পুরত লেখা", "পুরোটা লেখা"},
        {"পুরাটা কলিন", "পুরাটা ক্লিন"},
        {"একদম কলিন", "একদম ক্লিন"},
        {"খুব কলিন", "খুব ক্লিন"},
        {"কলিন আসে", "ক্লিন আসে"},
        {"কলিন আসছে", "ক্লিন আসছে"},
        {"কলিন শুনে", "ক্লিন শুনে"},
        {"কলিন শোনা", "ক্লিন শোনা"},
        {"কলিন হচ্ছে", "ক্লিন হচ্ছে"},
        {"কলিন হয়ে", "ক্লিন হয়ে"},
        {"কলিন করে", "ক্লিন করে"},
        {"বারি যাব", "বাড়ি যাব"},
        {"বারি যাবো", "বাড়ি যাবো"},
        {"বারি যাও", "বাড়ি যাও"},
        {"বারি যাওয়া", "বাড়ি যাওয়া"},
        {"বারি যেতে", "বাড়ি যেতে"},
        {"বারি থেকে", "বাড়ি থেকে"},
        {"বারিতে", "বাড়িতে"},
        {"বারির", "বাড়ির"},
        {"বারি আছি", "বাড়ি আছি"},
        {"বারি আছে", "বাড়ি আছে"},
        {"বারি আছো", "বাড়ি আছো"},
        {"বারি আসব", "বাড়ি আসব"},
        {"বারি আসবো", "বাড়ি আসবো"},
        {"বারি আসছি", "বাড়ি আসছি"},
        {"বারি আসবে", "বাড়ি আসবে"},
        {"বারি থাকব", "বাড়ি থাকব"},
        {"বারি থাকবো", "বাড়ি থাকবো"},
        {"বারি থাকি", "বাড়ি থাকি"},
        {"বারি চলে", "বাড়ি চলে"},
        {"বারি পৌঁছে", "বাড়ি পৌঁছে"},
        {"বারি ঢুকে", "বাড়ি ঢুকে"},
        {"বারি বসে", "বাড়ি বসে"},
        {"আমার বারি", "আমার বাড়ি"},
        {"তোমার বারি", "তোমার বাড়ি"},
        {"আমাদের বারি", "আমাদের বাড়ি"},
        {"ওদের বারি", "ওদের বাড়ি"},
        {"তাদের বারি", "তাদের বাড়ি"},
        {"কিছু খন", "কিছুক্ষণ"},
        {"ইংলিশ এ", "ইংলিশে"},
        {"বাংলা তে", "বাংলাতে"},
        {"বাংলা য়", "বাংলায়"},
        {"অফিস এ", "অফিসে"},
        {"মোবাইল এ", "মোবাইলে"},
        {"ল্যাপটপ এ", "ল্যাপটপে"},
        {"কম্পিউটার এ", "কম্পিউটারে"},
        {"মেসেজ এ", "মেসেজে"},
        {"গ্রুপ এ", "গ্রুপে"},
        {"চ্যাট এ", "চ্যাটে"},
        {"বারের তা", "বারেরটা"},
        {"এবারের তাও", "এবারেরটাও"},
        {"এবারের তা", "এবারেরটা"},
        {"আগের তা", "আগেরটা"},
        {"পরের তা", "পরেরটা"},
        {"শেষের তা", "শেষেরটা"},
        {"প্রথম তা", "প্রথমটা"},
        {"পুরা লেখ তা", "পুরা লেখাটা"},
        {"পুরো লেখ তা", "পুরো লেখাটা"},
        {"লেখা তা", "লেখাটা"},
        {"লেখা টা", "লেখাটা"},
        {"বাংলা লেখ আসে", "বাংলা লেখা আসে"},
        {"লেখ আছে", "লেখা আছে"},
        {"খাবো দাব", "খাবো দাবো"},
        {"দন্ত মেজে", "দাঁত মেজে"},
        {"গুগল কলবে", "গুগল কোল্যাবে"},
        {"লোড ইউপি", "লোড আপ"},
        {"বুট ইউপি", "বুট আপ"},
        {"সেট ইউপি", "সেট আপ"},
        {"ব্যাক ইউপি", "ব্যাক আপ"},
        {"পিক ইউপি", "পিক আপ"},
        {"ওয়েক ইউপি", "ওয়েক আপ"},
        {"সাইন ইউপি", "সাইন আপ"},
        {"লগ ইউপি", "লগ আপ"},
        {"স্টার্ট ইউপি", "স্টার্ট আপ"},
    };

    private static final String[][] PREFIX_PHRASE_FIXES = {
        {"বারি যাচ্ছ", "বাড়ি যাচ্ছ"},
        {"বারি ফির", "বাড়ি ফির"},
        {"আমি জর্জ কথা", "আমি জোরে কথা"},
        {"তুমি জর্জ কথা", "তুমি জোরে কথা"},
        {"আমরা জর্জ কথা", "আমরা জোরে কথা"},
        {"একটু জর্জ কথা", "একটু জোরে কথা"},
        {"খুব জর্জ কথা", "খুব জোরে কথা"},
        {"আসতে চল", "আস্তে চল"},
        {"দন্ত মাজ", "দাঁত মাজ"},
        {"গুগল খুলবে মডেল", "গুগল কোল্যাবে মডেল"},
        {"গুগল খুলবে কোড", "গুগল কোল্যাবে কোড"},
        {"গুগল খুলবে রান", "গুগল কোল্যাবে রান"},
        {"গুগল খুলবে ফিক্স", "গুগল কোল্যাবে ফিক্স"},
        {"গুগল খুলবে টেস্ট", "গুগল কোল্যাবে টেস্ট"},
        {"গুগল খুলবে ফাইল", "গুগল কোল্যাবে ফাইল"},
    };

    static {
        Map<String, String> m = new HashMap<String, String>(512);
        // শব* -> সব* unambiguous compounds only (standalone "শব" = corpse is preserved and
        // contextually disambiguated against "সব"/"সাব" by GboardRamblerBanglaLM)
        m.put("শবই", "সবই");
        m.put("শবও", "সবও");
        m.put("শবাই", "সবাই");
        m.put("সাবাই", "সবাই");
        m.put("কিন্ত", "কিন্তু");
        m.put("শবাইকে", "সবাইকে");
        m.put("শবাইর", "সবার");
        m.put("শবার", "সবার");
        m.put("শবকিছু", "সবকিছু");
        m.put("শবকিছুই", "সবকিছুই");
        m.put("শবকিছুতে", "সবকিছুতে");
        m.put("শবকিছুর", "সবকিছুর");
        m.put("শবকিসু", "সবকিছু");
        m.put("সবকিসু", "সবকিছু");
        m.put("শবকিসুই", "সবকিছুই");
        m.put("সবকিসুই", "সবকিছুই");
        m.put("শবসময়", "সবসময়");
        m.put("শবশময়", "সবসময়");
        m.put("সবশময়", "সবসময়");
        m.put("শবচেয়ে", "সবচেয়ে");
        m.put("শবগুলো", "সবগুলো");
        m.put("শবগুলা", "সবগুলা");
        m.put("শবটা", "সবটা");
        m.put("শবটাই", "সবটাই");
        m.put("শবটি", "সবটি");
        m.put("শবখানে", "সবখানে");
        m.put("শবরকম", "সবরকম");
        m.put("শবদিকে", "সবদিকে");
        m.put("শবক্ষেত্রে", "সবক্ষেত্রে");

        // Common sh -> স misspellings
        m.put("শময়", "সময়");
        m.put("শময়ে", "সময়ে");
        m.put("শময়ের", "সময়ের");
        m.put("শমস্যা", "সমস্যা");
        m.put("শমস্যার", "সমস্যার");
        m.put("শমস্যাগুলো", "সমস্যাগুলো");
        m.put("শমাধান", "সমাধান");
        m.put("শম্ভব", "সম্ভব");
        m.put("শম্ভবত", "সম্ভবত");
        m.put("শত্য", "সত্য");
        m.put("শত্যি", "সত্যি");
        m.put("শত্যিই", "সত্যিই");
        m.put("শহজ", "সহজ");
        m.put("শহজে", "সহজে");
        m.put("শহজেই", "সহজেই");
        m.put("শাথে", "সাথে");
        m.put("শাথেই", "সাথেই");
        m.put("শকল", "সকল");
        m.put("শকলে", "সকলে");
        m.put("শকলের", "সকলের");
        m.put("শবুজ", "সবুজ");
        m.put("শকাল", "সকাল");
        m.put("শকালে", "সকালে");
        m.put("শন্ধ্যা", "সন্ধ্যা");
        m.put("শন্ধ্যায়", "সন্ধ্যায়");
        m.put("শম্পর্কে", "সম্পর্কে");
        m.put("শম্পূর্ণ", "সম্পূর্ণ");
        m.put("শম্পূর্ন", "সম্পূর্ণ");
        m.put("শরাসরি", "সরাসরি");
        m.put("শরকার", "সরকার");
        m.put("শরকারি", "সরকারি");
        m.put("শাধারণ", "সাধারণ");
        m.put("শাধারন", "সাধারণ");
        m.put("শাধারণত", "সাধারণত");
        m.put("শঠিক", "সঠিক");
        m.put("শঠিকভাবে", "সঠিকভাবে");
        m.put("শমান", "সমান");
        m.put("শম্মান", "সম্মান");
        m.put("শমাজ", "সমাজ");
        m.put("শুন্দর", "সুন্দর");
        m.put("শুন্দরভাবে", "সুন্দরভাবে");
        // Identity guard: short-circuits lookupSpellingFix before RBLR/lexicon repair.
        m.put("শব্দের", "শব্দের");

        // বুয* / বুজ* -> বুঝ* / বোঝ*
        m.put("বুযে", "বুঝে");
        m.put("বুযি", "বুঝি");
        m.put("বুযতে", "বুঝতে");
        m.put("বুযলাম", "বুঝলাম");
        m.put("বুযলেন", "বুঝলেন");
        m.put("বুযবে", "বুঝবে");
        m.put("বুযবেন", "বুঝবেন");
        m.put("বুযব", "বুঝব");
        m.put("বুযবো", "বুঝবো");
        m.put("বুযছে", "বুঝছে");
        m.put("বুযছি", "বুঝছি");
        m.put("বুযছেন", "বুঝছেন");
        m.put("বুযতেছে", "বুঝতেছে");
        m.put("বুযতেছি", "বুঝতেছি");
        m.put("বুযতেসে", "বুঝতেছে");
        m.put("বুযতেসি", "বুঝতেছি");
        m.put("বুযেন", "বুঝেন");
        m.put("বুযা", "বোঝা");
        m.put("বুযো", "বোঝো");
        m.put("বুযানো", "বোঝানো");
        m.put("বুযেছে", "বুঝেছে");
        m.put("বুযেছি", "বুঝেছি");
        m.put("বুযেছেন", "বুঝেছেন");
        m.put("বুযতাম", "বুঝতাম");
        m.put("বুযলে", "বুঝলে");
        m.put("বুযলো", "বুঝলো");
        m.put("বুজে", "বুঝে");
        m.put("বুজি", "বুঝি");
        m.put("বুজতে", "বুঝতে");
        m.put("বুজলাম", "বুঝলাম");
        m.put("বুজলেন", "বুঝলেন");
        m.put("বুজবে", "বুঝবে");
        m.put("বুজবেন", "বুঝবেন");
        m.put("বুজব", "বুঝব");
        m.put("বুজবো", "বুঝবো");
        m.put("বুজছে", "বুঝছে");
        m.put("বুজছি", "বুঝছি");
        m.put("বুজতেছে", "বুঝতেছে");
        m.put("বুজতেছি", "বুঝতেছি");
        m.put("বুজতেসে", "বুঝতেছে");
        m.put("বুজেন", "বুঝেন");
        m.put("বুজো", "বোঝো");
        m.put("বুজা", "বোঝা");
        m.put("বুজানো", "বোঝানো");
        m.put("বুজেছে", "বুঝেছে");
        m.put("বুজেছি", "বুঝেছি");
        m.put("বুজলে", "বুঝলে");

        // ভালে / ভাল -> ভালো
        m.put("ভালে", "ভালো");
        m.put("ভাল", "ভালো");
        m.put("ভালই", "ভালোই");
        m.put("ভালভাবে", "ভালোভাবে");
        m.put("ভালেভাবে", "ভালোভাবে");
        m.put("ভালবাসা", "ভালোবাসা");
        m.put("ভালবাসি", "ভালোবাসি");
        m.put("ভালবাসে", "ভালোবাসে");
        m.put("ভালবাসো", "ভালোবাসো");
        m.put("ভালেবাসা", "ভালোবাসা");

        // Common Bangla & loanword spelling artifacts
        m.put("কিচু", "কিছু");
        m.put("কিসু", "কিছু");
        m.put("কিচুই", "কিছুই");
        m.put("কিসুই", "কিছুই");
        // Identity guard: short-circuits lookupSpellingFix before RBLR/lexicon repair.
        m.put("কিছুটা", "কিছুটা");
        m.put("ইংগলিশ", "ইংলিশ");
        m.put("ইঙ্গিলিশ", "ইংলিশ");
        m.put("ইংলীশ", "ইংলিশ");
        // Identity guard: short-circuits lookupSpellingFix before RBLR/lexicon repair.
        m.put("ইংলিশে", "ইংলিশে");
        m.put("বাঙ্গলা", "বাংলা");
        m.put("বাংগ্লা", "বাংলা");
        m.put("ব্যাঙলা", "বাংলা");
        m.put("ব্যাঙলাউ", "বাংলাও");
        m.put("অন্ডারস্ট্যান্ড", "আন্ডারস্ট্যান্ড");
        m.put("অন্দারস্ট্যান্ড", "আন্ডারস্ট্যান্ড");
        m.put("অন্ডারস্ট্যান্ডজ", "আন্ডারস্ট্যান্ডস");
        m.put("অন্দারস্ট্যান্ডজ", "আন্ডারস্ট্যান্ডস");
        m.put("ক্লির্লি", "ক্লিয়ারলি");
        m.put("ওয়টেভার", "হোয়াটেভার");
        m.put("ফনেটিকস", "ফোনেটিকস");
        m.put("ফনেটিক", "ফোনেটিক");
        m.put("সুপসেড", "সাপোজড");
        m.put("খাছি", "খাচ্ছি");
        m.put("খাছে", "খাচ্ছে");
        m.put("পাছি", "পাচ্ছি");
        m.put("পাছে", "পাচ্ছে");
        m.put("ঘুমাছি", "ঘুমাচ্ছি");
        m.put("ঘুমাছে", "ঘুমাচ্ছে");
        m.put("খুশী", "খুশি");
        m.put("পোষাক", "পোশাক");
        m.put("হৈতেচে", "হচ্ছে");
        m.put("হৈতেছে", "হচ্ছে");
        m.put("হইতেচে", "হচ্ছে");
        m.put("হোইতেসে", "হচ্ছে");
        m.put("হোইতেছে", "হচ্ছে");
        m.put("ঠিকমত", "ঠিকমতো");
        m.put("থিকমতো", "ঠিকমতো");
        m.put("থিকমত", "ঠিকমতো");
        m.put("ফাতাফাতি", "ফাটাফাটি");
        m.put("ফতাফাতি", "ফাটাফাটি");
        m.put("আবস্থা", "অবস্থা");
        m.put("একদাম", "একদম");
        m.put("সবৈ", "সবই");
        m.put("লিখতেসি", "লিখতেছি");
        m.put("বলতেসি", "বলতেছি");
        m.put("করতেসি", "করতেছি");
        m.put("বেশিভাগ", "বেশিরভাগ");
        m.put("পরাতা", "পুরাটা");
        m.put("কলিরলি", "ক্লিয়ারলি");
        m.put("হচছে", "হচ্ছে");
        m.put("হচছি", "হচ্ছি");
        m.put("মনেহ", "মনে");
        m.put("আনশতুকু", "অংশটুকু");
        m.put("অনশতুকু", "অংশটুকু");
        m.put("মাশ", "মাস");
        m.put("পৌশ", "পৌষ");
        m.put("ফালগুন", "ফাল্গুন");
        m.put("চৈত্রো", "চৈত্র");
        m.put("বৈশাক", "বৈশাখ");
        m.put("জৈষ্ঠ", "জ্যৈষ্ঠ");
        m.put("জ্যৈষ্ঠ্য", "জ্যৈষ্ঠ");
        m.put("আষাড়", "আষাঢ়");
        m.put("শ্রাবন", "শ্রাবণ");
        m.put("আশ্বীন", "আশ্বিন");
        m.put("অগ্রহায়ন", "অগ্রহায়ণ");
        m.put("মাগ", "মাঘ");
        m.put("কিবরদে", "কিবোর্ডে");
        m.put("কিবর্ডে", "কিবোর্ডে");
        m.put("কিবরদ", "কিবোর্ড");
        m.put("কিবর্ড", "কিবোর্ড");
        m.put("কিছুখন", "কিছুক্ষণ");
        m.put("জড়ে", "জোরে");
        m.put("জোড়ে", "জোরে");
        m.put("বুজসি", "বুঝছি");
        m.put("বুজসে", "বুঝছে");
        m.put("বুযসি", "বুঝছি");
        m.put("বুযসে", "বুঝছে");
        m.put("বুজতেসি", "বুঝতেছি");
        m.put("বুজসিলাম", "বুঝছিলাম");
        m.put("হইসে", "হইছে");
        m.put("ট্রানজলেটেড", "ট্রান্সলেটেড");
        m.put("ফনেতিকাল", "ফোনেটিক্যাল");
        m.put("ওয়েরাজ", "হোয়্যারঅ্যাজ");
        m.put("এক্সপেক্টড", "এক্সপেক্টেড");

        m.put("একুরেত", "অ্যাকিউরেট");
        m.put("একুরেট", "অ্যাকিউরেট");
        m.put("একিউরেট", "অ্যাকিউরেট");
        m.put("একিউরেত", "অ্যাকিউরেট");
        m.put("আকুরাতলি", "অ্যাকিউরেটলি");
        m.put("আকুরেটলি", "অ্যাকিউরেটলি");
        m.put("লেখটা", "লেখাটা");
        m.put("লেখাতা", "লেখাটা");

        // Modern Bangla Academy standard spellings (deprecated -ী/-ূ/-ষ্ট/-ণ -> modern forms)
        m.put("জরুরী", "জরুরি");
        m.put("সরকারী", "সরকারি");
        m.put("গাড়ী", "গাড়ি");
        m.put("বাড়ী", "বাড়ি");
        m.put("শাড়ী", "শাড়ি");
        m.put("কাহিনী", "কাহিনি");
        m.put("শ্রেণী", "শ্রেণি");
        m.put("ধরণ", "ধরন");
        m.put("ধারনা", "ধারণা");
        m.put("দুরে", "দূরে");
        m.put("উচিৎ", "উচিত");
        m.put("জিনিষ", "জিনিস");
        m.put("পুরষ্কার", "পুরস্কার");
        m.put("নিশ্চই", "নিশ্চয়ই");
        m.put("ষ্টেশন", "স্টেশন");
        m.put("মাষ্টার", "মাস্টার");
        m.put("পোষ্ট", "পোস্ট");
        m.put("ভুত", "ভূত");
        m.put("বেশী", "বেশি");
        m.put("দেরী", "দেরি");
        m.put("বাকী", "বাকি");
        m.put("নীচে", "নিচে");
        m.put("চাকরী", "চাকরি");
        m.put("দামী", "দামি");
        m.put("রাজী", "রাজি");
        m.put("বিদেশী", "বিদেশি");
        m.put("ডিগ্রী", "ডিগ্রি");
        m.put("আসামী", "আসামি");
        m.put("দাবী", "দাবি");
        m.put("গরীব", "গরিব");
        m.put("ডাইনী", "ডাইনি");
        m.put("মুরগী", "মুরগি");
        m.put("দাদী", "দাদি");
        m.put("ঠাণ্ডা", "ঠান্ডা");
        m.put("প্লীজ", "প্লিজ");
        m.put("তৈরী", "তৈরি");
        m.put("ইংরেজী", "ইংরেজি");
        m.put("পাখী", "পাখি");
        m.put("পৃথিবি", "পৃথিবী");
        m.put("ইতিমধ্যে", "ইতোমধ্যে");
        m.put("মূহুর্ত", "মুহূর্ত");
        m.put("মুহুর্ত", "মুহূর্ত");
        m.put("অদ্ভূত", "অদ্ভুত");
        m.put("পরিস্কার", "পরিষ্কার");
        m.put("আবিস্কার", "আবিষ্কার");
        m.put("সাধারন", "সাধারণ");
        m.put("কারন", "কারণ");
        m.put("দূর্ঘটনা", "দুর্ঘটনা");
        m.put("দূর্নীতি", "দুর্নীতি");
        m.put("দূর্বল", "দুর্বল");
        m.put("ভূল", "ভুল");
        m.put("সাক্ষাত", "সাক্ষাৎ");
        m.put("যাবত", "যাবৎ");
        // Unified modern Bangla Academy canonical forms (synced with GboardRamblerBanglaLexicon)
        m.put("সনাক্ত", "শনাক্ত");
        m.put("জানুয়ারী", "জানুয়ারি");
        m.put("ফেব্রুয়ারী", "ফেব্রুয়ারি");
        m.put("লাইব্রেরী", "লাইব্রেরি");
        m.put("ডিকশনারী", "ডিকশনারি");
        m.put("কোম্পানী", "কোম্পানি");
        m.put("ফ্যাক্টরী", "ফ্যাক্টরি");
        m.put("সেক্রেটারী", "সেক্রেটারি");
        m.put("ডায়রী", "ডায়রি");
        m.put("ব্যাটারী", "ব্যাটারি");
        m.put("মেমোরী", "মেমোরি");
        m.put("গ্যালারী", "গ্যালারি");
        m.put("স্টোরী", "স্টোরি");
        m.put("ক্যাটাগরী", "ক্যাটাগরি");
        m.put("হিস্টরী", "হিস্টরি");
        m.put("ইন্ডাস্ট্রী", "ইন্ডাস্ট্রি");
        m.put("এনার্জী", "এনার্জি");
        m.put("টেকনোলজী", "টেকনোলজি");
        m.put("পলিসী", "পলিসি");
        m.put("সিকিউরিটী", "সিকিউরিটি");
        m.put("কোয়ালিটী", "কোয়ালিটি");
        m.put("কমিউনিটী", "কমিউনিটি");
        m.put("ইউনিভার্সিটী", "ইউনিভার্সিটি");
        m.put("পার্টী", "পার্টি");
        m.put("কপী", "কপি");
        m.put("গ্যারান্টী", "গ্যারান্টি");
        m.put("স্ক্রীন", "স্ক্রিন");
        m.put("ডেক্সটপ", "ডেস্কটপ");
        m.put("ব্যাক্তি", "ব্যক্তি");
        m.put("ব্যাক্তিগত", "ব্যক্তিগত");
        m.put("ব্যাবহার", "ব্যবহার");
        m.put("ব্যাবহারিক", "ব্যবহারিক");
        m.put("ব্যাবসা", "ব্যবসা");
        m.put("ব্যাবসায়ী", "ব্যবসায়ী");
        m.put("ব্যাবস্থা", "ব্যবস্থা");
        m.put("ব্যাবস্থাপনা", "ব্যবস্থাপনা");
        m.put("ব্যাথা", "ব্যথা");
        m.put("ব্যাতিক্রম", "ব্যতিক্রম");
        m.put("ব্যাবহৃত", "ব্যবহৃত");
        m.put("ব্যাস্ত", "ব্যস্ত");
        m.put("টীম", "টিম");
        m.put("গবআরদ", "জিবোর্ড");
        m.put("জিবর্ড", "জিবোর্ড");
        m.put("গিবোর্ড", "জিবোর্ড");
        m.put("রাডি", "রেডি");
        m.put("হায়ি", "হয়ে");
        m.put("ফোনেটিকাল", "ফোনেটিক্যাল");
        m.put("ফনেটিক্যাল", "ফোনেটিক্যাল");
        m.put("শরৎে", "শরতে");
        // Identity guard: "শরতে" is absent from the root lexicon and must bypass correctWord().
        m.put("শরতে", "শরতে");
        m.put("উপয়ুক্ত", "উপযুক্ত");
        m.put("তপ্তিওন", "টপশন");
        m.put("থিংয়", "থিংগি");

        SPELLING_FIXES = Collections.unmodifiableMap(m);

        Set<String> joinI = new HashSet<String>();
        joinI.add("সবকিছু");
        joinI.add("সব");
        joinI.add("কিছু");
        joinI.add("এখন");
        joinI.add("তখন");
        joinI.add("একদম");
        joinI.add("খুব");
        joinI.add("ভালো");
        joinI.add("এখানে");
        joinI.add("ওখানে");
        joinI.add("সেখানে");
        joinI.add("সত্যি");
        joinI.add("অনেক");
        joinI.add("কথা");
        joinI.add("একটা");
        joinI.add("একটি");
        joinI.add("পুরোটা");
        joinI.add("পুরাটা");
        joinI.add("এটা");
        joinI.add("ওটা");
        joinI.add("সেটা");
        joinI.add("সবটা");
        joinI.add("সহজে");
        joinI.add("সাথে");
        JOIN_ENCLITIC_I_BASES = Collections.unmodifiableSet(joinI);
    }

    private GboardRamblerBanglaNormalizer() {
    }

    public static String normalize(String input, boolean banglaOnly) {
        return normalizeInternal(input, banglaOnly, false);
    }

    static String normalizeInternal(String input, boolean banglaOnly, boolean runAutoPunct) {
        if (input == null || input.isEmpty()) {
            return input;
        }
        if (!hasBengaliChar(input)) {
            return input;
        }

        // 1. NFC normalization + strip accidental double nukta + repair illegal jofola (্য় -> ্য)
        String text = Normalizer.normalize(input, Normalizer.Form.NFC);
        text = stripDoubleNukta(text);
        text = GboardRamblerBanglaLexicon.fixIllegalJofola(text);

        // 2. Token-level exact Bengali spelling & hyphenated -আই / -ই enclitic repair
        StringBuilder sb = new StringBuilder(text.length() + 8);
        int len = text.length();
        int i = 0;
        while (i < len) {
            if (isBengaliWordChar(text.charAt(i))) {
                int end = i + 1;
                while (end < len && isBengaliWordChar(text.charAt(end))) {
                    end++;
                }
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
                        if (loanRepaired != null) {
                            word = loanRepaired;
                        } else if (!GboardRamblerLoanSpell.isKnownLoanOutput(word)) {
                            word = GboardRamblerBanglaLexicon.correctWord(word);
                        }
                    }
                }

                // Check for hyphenated enclitic immediately following this Bengali word (Bengali OR stray Latin -i/-o/-e)
                if (end + 1 < len && isHyphenOrDash(text.charAt(end))) {
                    char nextCh = text.charAt(end + 1);
                    if (isBengaliWordChar(nextCh)) {
                        int sufEnd = end + 2;
                        while (sufEnd < len && isBengaliWordChar(text.charAt(sufEnd))) {
                            sufEnd++;
                        }
                        String suffix = text.substring(end + 1, sufEnd);
                        // Repair "<Bengali>-আই" -> "<Bengali>-ই" (from misconverted "-i")
                        if ("\u0986\u0987".equals(suffix)) {
                            suffix = "\u0987";
                        } else {
                            String fixedSuffix = SPELLING_FIXES.get(suffix);
                            if (fixedSuffix != null) {
                                suffix = fixedSuffix;
                            } else {
                                suffix = GboardRamblerBanglaLexicon.correctWord(suffix);
                            }
                        }
                        if ("লেখ".equals(word) && ("\u099f\u09be".equals(suffix)
                                || "\u099f\u09bf".equals(suffix)
                                || "\u099f\u09be\u0993".equals(suffix)
                                || "\u099f\u09be\u0987".equals(suffix))) {
                            sb.append("লেখা").append(suffix);
                            i = sufEnd;
                            continue;
                        }
                        if (("\u0987".equals(suffix) && JOIN_ENCLITIC_I_BASES.contains(word))
                                || (isJoinableCaseSuffix(suffix)
                                        && (GboardRamblerBanglaLexicon.isValid(word + suffix)
                                                || isGuaranteedJoin(word, suffix)))) {
                            sb.append(word).append(suffix);
                        } else {
                            sb.append(word).append(text.charAt(end)).append(suffix);
                        }
                        i = sufEnd;
                        continue;
                    } else if ((nextCh == 'i' || nextCh == 'I' || nextCh == 'o' || nextCh == 'O'
                            || nextCh == 'e' || nextCh == 'E')
                            && (end + 2 >= len || !Character.isLetter(text.charAt(end + 2)))) {
                        // Failsafe repair for stray Latin enclitic after Bengali (e.g. "সব-i" -> "সবই", "বাংলা-o" -> "বাংলা-ও")
                        char lo = Character.toLowerCase(nextCh);
                        if (lo == 'i') {
                            if (JOIN_ENCLITIC_I_BASES.contains(word)) {
                                sb.append(word).append('\u0987');
                            } else {
                                sb.append(word).append("-\u0987");
                            }
                        } else if (lo == 'o') {
                            sb.append(word).append("-\u0993");
                        } else {
                            sb.append(word).append("-\u098f");
                        }
                        i = end + 2;
                        continue;
                    }
                }

                sb.append(word);
                i = end;
            } else {
                sb.append(text.charAt(i));
                i++;
            }
        }
        String out = sb.toString();

        // 3. Natural compound adverb, enclitic & contextual spacing fixes (all word-bounded)
        for (String[] pair : PHRASE_FIXES) {
            if (out.contains(pair[0])) {
                out = replacePhraseBounded(out, pair[0], pair[1], true);
            }
        }
        for (String[] pair : PREFIX_PHRASE_FIXES) {
            if (out.contains(pair[0])) {
                out = replacePhraseBounded(out, pair[0], pair[1], false);
            }
        }
        // Contextual এখান -> এখন whenever NOT followed by থেকে / পর্যন্ত / হতে / দিয়ে / কার
        // (bare এখান never stands alone in Bengali; Rambler ASR frequently slips এখন -> এখান,
        // including before sentence-final punctuation like "লিখছি এখান।").
        if (out.contains("এখান")) {
            out = fixStandaloneEkhanToEkhon(out);
        }
        if (out.contains("পে না") || out.contains("ডে") || out.contains("ফলায়")) {
            out = fixSpokenBdVerbSlips(out);
        }
        if (out.contains("বেতার")) {
            out = fixContextualBetarToBetter(out);
        }
        if (out.contains("জনি না")) {
            out = fixClauseFinalJoniNa(out);
        }
        out = disambiguateWithinSharedColdDeadline(out);
        if (out.contains("পরতে")) {
            out = fixContextualStudyPorteToPordte(out);
        }
        out = fixBengaliCalendarContext(out);
        if (out.contains("লেখ")) {
            out = fixNounLekhToLekha(out);
        }
        if (out.contains("আল")) {
            out = fixAllahContext(out);
        }
        if (out.contains("জে") || out.contains("বোঝা যে")) {
            out = fixVerbJeToJay(out);
        }
        if (out.contains("আ ")) {
            out = fixStandaloneAaDemonstrative(out);
        }
        if (out.contains("অ্যাজ")) {
            out = fixContextualAsToAj(out);
        }

        if (runAutoPunct) {
            out = applyAutoPunctuation(out);
        }

        // Sentence-ending ASCII '.' directly after Bengali char or non-list Bengali digit -> Bengali dari '।'
        // (runs in both Pure Bangla and Mixed mode)
        if (out.indexOf('.') >= 0) {
            out = normalizeSentencePeriodsToDari(out);
        }

        return out;
    }

    /**
     * Delegates to {@link GboardRamblerBanglaLM#disambiguateSentence}, which awaits preload
     * within the single shared 150ms voice cold-start deadline without polling.
     */
    private static String disambiguateWithinSharedColdDeadline(String text) {
        return GboardRamblerBanglaLM.disambiguateSentence(text, userDictWords);
    }

    private static final String[] SPELLING_FIX_SUFFIXES = {
        "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "ভাবেই", "ভাবে",
        "টার", "টির", "টাকে", "টাতে", "টায়", "টা", "টি",
        "দেরকে", "দের", "তে", "ের", "র", "ে", "য়", "কে", "রা", "ও", "ই"
    };

    private static String lookupSpellingFix(String word) {
        String exact = SPELLING_FIXES.get(word);
        if (exact != null) {
            return exact;
        }
        int len = word.length();
        for (String suf : SPELLING_FIX_SUFFIXES) {
            if (len > suf.length() + 1 && word.endsWith(suf)) {
                String stem = word.substring(0, len - suf.length());
                String fixedStem = SPELLING_FIXES.get(stem);
                if (fixedStem != null && !fixedStem.isEmpty()) {
                    if (GboardRamblerBanglaLexicon.isSuffixCompatible(fixedStem, suf)) {
                        return fixedStem + suf;
                    }
                    // Morphophonemic fallback when repaired stem changes final class (e.g. ভাল+ের -> ভালো+র = ভালোর)
                    if ("\u09c7\u09b0".equals(suf) && GboardRamblerBanglaLexicon.isSuffixCompatible(fixedStem, "\u09b0")) {
                        return fixedStem + "\u09b0";
                    }
                }
            }
        }
        return null;
    }

    private static String stripDoubleNukta(String text) {
        if (text.indexOf('\u09bc') < 0) {
            return text;
        }
        StringBuilder sb = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u09bc' && sb.length() > 0) {
                char prev = sb.charAt(sb.length() - 1);
                if (prev == '\u09bc' || prev == '\u09dc' || prev == '\u09dd' || prev == '\u09df') {
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    static String normalizeSentencePeriodsToDari(String text) {
        if (text == null || text.indexOf('.') < 0) {
            return text;
        }
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c == '.') {
                boolean prevBengali = i > 0 && isBengaliWordChar(text.charAt(i - 1));
                boolean prevBnDigit = !prevBengali && i > 0 && isBengaliDigit(text.charAt(i - 1));
                boolean isEllipsis = (i > 0 && text.charAt(i - 1) == '.')
                        || (i + 1 < len && text.charAt(i + 1) == '.');
                boolean nextBoundary = (i + 1 == len)
                        || Character.isWhitespace(text.charAt(i + 1))
                        || text.charAt(i + 1) == '"'
                        || text.charAt(i + 1) == '\u201d'
                        || text.charAt(i + 1) == ')';
                if (!isEllipsis && nextBoundary) {
                    if (prevBengali || (prevBnDigit && isSentenceEndingBengaliNumber(text, i))) {
                        sb.append('\u0964');
                        continue;
                    }
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static boolean isBengaliDigit(char c) {
        return c >= '\u09e6' && c <= '\u09ef';
    }

    /**
     * Returns {@code true} when a Bengali digit immediately before '.' at {@code dotIdx} ends a
     * sentence (e.g. {@code "বিল ৫০০."} or {@code "মান ৩.৫."}), and {@code false} for numbered list
     * items ({@code "১. প্রথম"}, {@code "১০. শেষ"}) or inline numbered markers ({@code "কাজ। ২. পরের"}).
     */
    private static boolean isSentenceEndingBengaliNumber(String text, int dotIdx) {
        int numStart = dotIdx - 1;
        while (numStart > 0) {
            char prev = text.charAt(numStart - 1);
            if (isBengaliDigit(prev)) {
                numStart--;
            } else if (prev == '.' && numStart >= 2 && isBengaliDigit(text.charAt(numStart - 2))) {
                numStart--;
            } else {
                break;
            }
        }
        int j = numStart - 1;
        while (j >= 0 && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) {
            j--;
        }
        // Start of text or start of line -> numbered list item ("১. প্রথম")
        if (j < 0 || text.charAt(j) == '\n' || text.charAt(j) == '\r') {
            return false;
        }
        char prevNonSpace = text.charAt(j);
        boolean afterSentenceEnd = prevNonSpace == '.' || prevNonSpace == '\u0964'
                || prevNonSpace == '?' || prevNonSpace == '!';
        if (afterSentenceEnd
                && dotIdx + 1 < text.length()
                && Character.isWhitespace(text.charAt(dotIdx + 1))
                && (dotIdx - numStart) <= 2) {
            return false;
        }
        return true;
    }

    private static String fixStandaloneEkhanToEkhon(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int idx = text.indexOf("এখান", i);
            if (idx < 0) {
                sb.append(text, i, n);
                break;
            }
            boolean leftBoundary = idx == 0 || !isBengaliWordChar(text.charAt(idx - 1));
            int after = idx + 4;
            boolean rightBoundary = after == n || !isBengaliWordChar(text.charAt(after));
            if (leftBoundary && rightBoundary) {
                boolean skipPostposition = false;
                if (after < n && Character.isWhitespace(text.charAt(after))) {
                    int nw = after + 1;
                    while (nw < n && Character.isWhitespace(text.charAt(nw))) {
                        nw++;
                    }
                    int nwEnd = nw;
                    while (nwEnd < n && isBengaliWordChar(text.charAt(nwEnd))) {
                        nwEnd++;
                    }
                    String nextWord = text.substring(nw, nwEnd);
                    if ("থেকে".equals(nextWord)
                            || "পর্যন্ত".equals(nextWord)
                            || "হতে".equals(nextWord)
                            || "দিয়ে".equals(nextWord)
                            || "কার".equals(nextWord)) {
                        skipPostposition = true;
                    }
                }
                if (!skipPostposition) {
                    sb.append(text, i, idx).append("এখন");
                    i = after;
                    continue;
                }
            }
            sb.append(text, i, after);
            i = after;
        }
        return sb.toString();
    }

    private static String fixClauseFinalJoniNa(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int idx = text.indexOf("জনি না", i);
            if (idx < 0) {
                sb.append(text, i, n);
                break;
            }
            boolean leftBoundary = idx == 0 || !isBengaliWordChar(text.charAt(idx - 1));
            int after = idx + "জনি না".length();
            boolean rightBoundary = after == n || !isBengaliWordChar(text.charAt(after));
            if (leftBoundary && rightBoundary) {
                int nextNonSpace = after;
                while (nextNonSpace < n && Character.isWhitespace(text.charAt(nextNonSpace))) {
                    nextNonSpace++;
                }
                boolean endsClause = nextNonSpace == n
                        || isClauseEndChar(text.charAt(nextNonSpace));
                boolean precededByVerbContext = hasPrecedingWordContext(text, idx);
                if (endsClause || precededByVerbContext) {
                    sb.append(text, i, idx).append("জানি না");
                    i = after;
                    continue;
                }
            }
            sb.append(text, i, after);
            i = after;
        }
        return sb.toString();
    }

    private static boolean isClauseEndChar(char c) {
        return c == '\u0964' || c == '.' || c == ',' || c == '?' || c == '!' || c == ';' || c == '\u2014';
    }

    private static boolean hasPrecedingWordContext(String text, int idx) {
        String[] prefixes = {
            "আমি ", "বুঝে ", "কেন ", "ঠিক ", "কিছু ", "কিছুই ", "তা ", "এটা "
        };
        for (String p : prefixes) {
            int start = idx - p.length();
            if (start >= 0
                    && text.regionMatches(start, p, 0, p.length())
                    && (start == 0 || !isBengaliWordChar(text.charAt(start - 1)))) {
                return true;
            }
        }
        return false;
    }

    private static String replacePhraseBounded(String text, String src, String dst, boolean requireRightBoundary) {
        int srcLen = src.length();
        int n = text.length();
        StringBuilder sb = null;
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf(src, i);
            if (idx < 0) {
                break;
            }
            boolean leftBoundary = idx == 0 || !isBengaliWordChar(text.charAt(idx - 1));
            int end = idx + srcLen;
            boolean rightBoundary = !requireRightBoundary || end == n || !isBengaliWordChar(text.charAt(end));
            if (leftBoundary && rightBoundary) {
                if (sb == null) {
                    sb = new StringBuilder(n + 8);
                }
                sb.append(text, last, idx).append(dst);
                last = end;
                i = end;
            } else {
                i = idx + 1;
            }
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    private static boolean hasBengaliChar(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0980' && c <= '\u09ff') {
                return true;
            }
        }
        return false;
    }

    private static boolean isHyphenOrDash(char c) {
        return c == '-' || c == '\u2010' || c == '\u2011' || c == '\u2012'
                || c == '\u2013' || c == '\u2014' || c == '\u2212';
    }

    private static boolean isJoinableCaseSuffix(String suffix) {
        return "কে".equals(suffix)
                || "টা".equals(suffix)
                || "টি".equals(suffix)
                || "তে".equals(suffix)
                || "এর".equals(suffix)
                || "রা".equals(suffix)
                || "গুলো".equals(suffix)
                || "গুলা".equals(suffix)
                || "ই".equals(suffix)
                || "ও".equals(suffix);
    }

    private static boolean isGuaranteedJoin(String word, String suffix) {
        if ("কে".equals(suffix)) {
            return "কাল".equals(word) || "আজ".equals(word);
        }
        if ("টা".equals(suffix)) {
            return "বানান".equals(word) || "কথা".equals(word) || "কাজ".equals(word)
                    || "জিনিস".equals(word) || "পুরা".equals(word) || "পুরো".equals(word)
                    || "এক".equals(word);
        }
        return false;
    }

    /**
     * In Pure Bangla mode ({@code banglaOnly == true}), morphophonemically attaches Bengali
     * case/classifier suffixes onto converted loanwords or valid stems (e.g. {@code ইউটিউব-এর -> ইউটিউবের},
     * {@code পডকাস্ট-এ -> পডকাস্টে}, {@code ইস্যু-টা -> ইস্যুটা}, {@code ভিডিও-এর -> ভিডিওর}) while
     * leaving genuine hyphenated compounds ({@code বাংলা-ইংলিশ}, {@code সাব-কমিটি}) untouched.
     */
    static String tryJoinBanglaOnlyLoanCaseSuffix(String word, String suffix) {
        if (word == null || word.length() < 2 || suffix == null || suffix.isEmpty()) {
            return null;
        }
        char last = word.charAt(word.length() - 1);
        if (last == '\u09cd' || last == '\u0981') {
            return null;
        }
        boolean endsCons = (last >= '\u0995' && last <= '\u09b9')
                || last == '\u09dc' || last == '\u09dd' || last == '\u09df';
        boolean endsVowelOrSign = (last >= '\u09be' && last <= '\u09cc')
                || (last >= '\u0985' && last <= '\u0994')
                || last == '\u09d7';
        if ("এর".equals(suffix)) {
            if (endsCons) {
                return word + "\u09c7\u09b0"; // ের
            }
            if (endsVowelOrSign) {
                return word + "\u09b0"; // র (ভিডিওর, ডেটার, ইস্যুর)
            }
            return null;
        }
        if ("এ".equals(suffix)) {
            if (endsCons) {
                return word + "\u09c7"; // ে (পডকাস্টে, কোল্যাবে)
            }
            return null;
        }
        if ("টা".equals(suffix) || "টি".equals(suffix)
                || "টার".equals(suffix) || "টির".equals(suffix)
                || "টাকে".equals(suffix) || "টাতে".equals(suffix)
                || "টায়".equals(suffix) || "টাও".equals(suffix) || "টাই".equals(suffix)
                || "কে".equals(suffix) || "তে".equals(suffix)
                || "গুলো".equals(suffix) || "গুলা".equals(suffix)
                || "গুলোর".equals(suffix) || "গুলোকে".equals(suffix) || "গুলোতে".equals(suffix)) {
            return word + suffix;
        }
        return null;
    }

    private static final Set<String> PAY_NA_PRECEDERS = buildSet(
            "জায়গা", "সময়", "সুযোগ", "খুঁজে", "খুজে", "টাকা", "কাজ", "খাবার", "ঘুম",
            "শান্তি", "খবর", "উত্তর", "রাস্তা", "পথ", "উপায়", "বুঝতে", "খাইতে", "খেতে",
            "ঘুমাইতে", "ঘুমাতে", "দেখতে", "শুনতে", "যেতে", "যাইতে", "করতে", "বসতে",
            "থাকতে", "পড়তে", "লিখতে", "বলতে", "আসতে", "চলতে", "দাঁড়াতে", "হাঁটতে",
            "নিতে", "দিতে", "রাখতে", "খুলতে", "কিছু", "কোনো", "কোন");

    private static final Set<String> DEY_VERB_PRECEDERS = buildSet(
            "যায়", "খায়", "করে", "বলে", "নেয়", "আসে", "হয়", "চলে", "রাখে", "লিখে",
            "পড়ে", "দেখে", "শুনে", "বসে", "পাঠিয়ে", "তুলে", "ছেড়ে", "বাদ", "বানিয়ে",
            "দেখিয়ে", "শুনিয়ে", "বুঝিয়ে", "কিনে", "এনে", "ধরে", "রেখে");

    private static final Set<String> FALAY_PRECEDERS = buildSet(
            "ঘুমায়", "খায়", "যায়", "দেয়", "করে", "বলে", "কেটে", "মেরে", "ভেঙে",
            "ছিঁড়ে", "উড়িয়ে", "নষ্ট", "শেষ", "বাদ", "ছেড়ে", "ভুলে", "হয়ে", "নিয়ে");

    private static final Set<String> BETTER_PRECEDERS = buildSet(
            "চেয়ে", "থেকে", "চাইতে", "অনেক", "খুব", "আরও", "আরো", "একটু", "সবচেয়ে",
            "বেশি", "কম", "মোটামুটি", "কতটা");

    private static final Set<String> BETTER_FOLLOWERS = buildSet(
            "ইংলিশ", "বানান", "বানানো", "অপশন", "রেজাল্ট", "পারফরম্যান্স", "কোয়ালিটি",
            "অভিজ্ঞতা", "লাগছে", "লাগে");

    private static final Set<String> RADIO_PRECEDERS = buildSet(
            "বাংলাদেশ", "ঢাকা", "জাতীয়", "সরকারি", "আঞ্চলিক", "বাংলা", "স্বাধীন",
            "চট্টগ্রাম", "রাজশাহী", "খুলনা", "সিলেট", "রংপুর", "আকাশবাণী", "বিবিসি",
            "পুরোনো", "পুরানো", "স্থানীয়", "কমিউনিটি", "এফএম", "একটা", "একটি", "এই");

    private static final Set<String> RADIO_FOLLOWERS = buildSet(
            "কেন্দ্র", "কেন্দ্রে", "কেন্দ্রের", "তরঙ্গ", "যন্ত্র", "সম্প্রচার",
            "অনুষ্ঠান", "বার্তা", "যোগাযোগ", "শিল্পী", "ভবন",
            "স্টেশন", "সেন্টার", "সংযোগ", "নেটওয়ার্ক", "প্রযুক্তি", "মাধ্যম",
            "সংবাদ", "খবর", "শোনা", "শোনো", "শুনছি", "শুনতাম", "চালানো",
            "চ্যানেল", "অফিস", "বিভাগ");

    /**
     * Context-gated repair for spoken English loanword {@code better} misheard as Bengali
     * {@code বেতার} (radio), e.g. {@code আগের চেয়ে বেতার → আগের চেয়ে বেটার}. Strictly preserves
     * genuine radio contexts ({@code বাংলাদেশ বেতার}, {@code বেতার কেন্দ্র}, {@code বেতার তরঙ্গ}).
     */
    private static String fixContextualBetarToBetter(String text) {
        if (text == null || !text.contains("বেতার") || userDictWords.contains("বেতার")) {
            return text;
        }
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf("বেতার", i);
            if (idx < 0) {
                break;
            }
            int end = idx + "বেতার".length();
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            boolean rightOk = end == n || !isAnyWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                String prev = extractPrevWord(text, idx);
                String next = extractNextWord(text, end);
                boolean isRadio = RADIO_PRECEDERS.contains(prev) || RADIO_FOLLOWERS.contains(next);
                boolean isBetter = BETTER_PRECEDERS.contains(prev) || BETTER_FOLLOWERS.contains(next);
                if (!isRadio && isBetter) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 4);
                    }
                    sb.append(text, last, idx).append("বেটার");
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    /**
     * Strictly context-gated repair for spoken Bangladeshi acoustic slips:
     * <ul>
     *   <li>{@code <verb/noun> পে না} -> {@code পায় না} (never touches payment terms like বিকাশ পে)</li>
     *   <li>{@code <verb> ডে} -> {@code দেয়} (never touches English loanwords like বার্থডে / টুডে)</li>
     *   <li>{@code <verb> ফলায়} -> {@code ফালায়} (never touches agricultural ফসল ফলায়)</li>
     * </ul>
     */
    private static String fixSpokenBdVerbSlips(String text) {
        String out = text;
        if (out.contains("পে না") && !userDictWords.contains("পে")) {
            StringBuilder sb = null;
            int n = out.length();
            int last = 0;
            int i = 0;
            while (i < n) {
                int idx = out.indexOf("পে না", i);
                if (idx < 0) {
                    break;
                }
                int end = idx + "পে না".length();
                boolean leftOk = idx == 0 || !isAnyWordChar(out.charAt(idx - 1));
                boolean rightOk = end == n || !isAnyWordChar(out.charAt(end));
                if (leftOk && rightOk) {
                    String prev = extractPrevWord(out, idx);
                    if (PAY_NA_PRECEDERS.contains(prev) || (prev.length() >= 4 && prev.endsWith("ইতে"))) {
                        if (sb == null) {
                            sb = new StringBuilder(n + 8);
                        }
                        sb.append(out, last, idx).append("পায় না");
                        last = end;
                        i = end;
                        continue;
                    }
                }
                i = idx + 1;
            }
            if (sb != null) {
                sb.append(out, last, n);
                out = sb.toString();
            }
        }
        if (out.contains("ডে") && !userDictWords.contains("ডে")) {
            StringBuilder sb = null;
            int n = out.length();
            int last = 0;
            int i = 0;
            while (i < n) {
                int idx = out.indexOf("ডে", i);
                if (idx < 0) {
                    break;
                }
                int end = idx + 2;
                boolean leftOk = idx == 0 || !isAnyWordChar(out.charAt(idx - 1));
                boolean rightOk = end == n || !isAnyWordChar(out.charAt(end));
                if (leftOk && rightOk) {
                    String prev = extractPrevWordCrossingComma(out, idx);
                    if (DEY_VERB_PRECEDERS.contains(prev)) {
                        if (sb == null) {
                            sb = new StringBuilder(n + 8);
                        }
                        sb.append(out, last, idx).append("দেয়");
                        last = end;
                        i = end;
                        continue;
                    }
                }
                i = idx + 1;
            }
            if (sb != null) {
                sb.append(out, last, n);
                out = sb.toString();
            }
        }
        if (out.contains("ফলায়") && !userDictWords.contains("ফলায়")) {
            StringBuilder sb = null;
            int n = out.length();
            int last = 0;
            int i = 0;
            while (i < n) {
                int idx = out.indexOf("ফলায়", i);
                if (idx < 0) {
                    break;
                }
                int end = idx + "ফলায়".length();
                boolean leftOk = idx == 0 || !isAnyWordChar(out.charAt(idx - 1));
                boolean rightOk = end == n || !isAnyWordChar(out.charAt(end));
                if (leftOk && rightOk) {
                    String prev = extractPrevWordCrossingComma(out, idx);
                    if (FALAY_PRECEDERS.contains(prev)) {
                        if (sb == null) {
                            sb = new StringBuilder(n + 8);
                        }
                        sb.append(out, last, idx).append("ফালায়");
                        last = end;
                        i = end;
                        continue;
                    }
                }
                i = idx + 1;
            }
            if (sb != null) {
                sb.append(out, last, n);
                out = sb.toString();
            }
        }
        return out;
    }

    private static boolean isBengaliWordChar(char c) {
        return (c >= '\u0980' && c <= '\u09ff'
                && !(c >= '\u09e6' && c <= '\u09ef')
                && c != '\u0964' && c != '\u0965' && c != '\u09f7')
                || c == '\u200c'
                || c == '\u200d';
    }

    private static boolean isAnyWordChar(char c) {
        return isBengaliWordChar(c)
                || (c >= '\u09e6' && c <= '\u09ef')
                || (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9');
    }

    private static String extractPrevWord(String text, int pos) {
        int j = pos - 1;
        while (j >= 0 && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) {
            j--;
        }
        int end = j + 1;
        while (j >= 0 && isAnyWordChar(text.charAt(j))) {
            j--;
        }
        return end > j + 1 ? text.substring(j + 1, end) : "";
    }

    private static String extractNextWord(String text, int pos) {
        int n = text.length();
        int j = pos;
        while (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) {
            j++;
        }
        int start = j;
        while (j < n && isAnyWordChar(text.charAt(j))) {
            j++;
        }
        return j > start ? text.substring(start, j) : "";
    }

    private static char nextNonSpaceChar(String text, int pos) {
        int n = text.length();
        int j = pos;
        while (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) {
            j++;
        }
        return j < n ? text.charAt(j) : 0;
    }

    /** Repairs standalone noun লেখ -> লেখা when preceded/followed by clear noun context, preserving imperative দিয়ে লেখ।. */
    private static String fixNounLekhToLekha(String text) {
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf("লেখ", i);
            if (idx < 0) {
                break;
            }
            int end = idx + "লেখ".length();
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            boolean rightOk = end == n || !isAnyWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                String prev = extractPrevWord(text, idx).toLowerCase(java.util.Locale.US);
                String next = extractNextWord(text, end);
                char nextChar = nextNonSpaceChar(text, end);
                boolean prevNounCtx = "বাংলা".equals(prev)
                        || "বাংলাতে".equals(prev)
                        || "পুরোটা".equals(prev)
                        || "পুরাটা".equals(prev)
                        || "সব".equals(prev)
                        || "সাব".equals(prev)
                        || "এই".equals(prev)
                        || "ভালো".equals(prev)
                        || "accurate".equals(prev)
                        || "bangla".equals(prev);
                boolean nextNounCtx = "আসবে".equals(next)
                        || "আসে".equals(next)
                        || "আসতে".equals(next)
                        || "হয়েছে".equals(next)
                        || "হয়ে".equals(next)
                        || "হচ্ছে".equals(next)
                        || "হয়".equals(next)
                        || "টা".equals(next)
                        || isHyphenOrDash(nextChar);
                if (prevNounCtx || nextNounCtx) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 8);
                    }
                    sb.append(text, last, idx).append("লেখা");
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    /** Repairs clipped/misheard আল or আলা -> আল্লাহ in invocation/name context, leaving আল-কুরআন and আলাদা untouched. */
    private static String fixAllahContext(String text) {
        String out = replaceContextualWord(text, "আলা", "আল্লাহ", true);
        return replaceContextualWord(out, "আল", "আল্লাহ", false);
    }

    private static String replaceContextualWord(String text, String src, String dst, boolean isAla) {
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf(src, i);
            if (idx < 0) {
                break;
            }
            int end = idx + src.length();
            boolean leftOk = idx == 0 || (!isAnyWordChar(text.charAt(idx - 1)) && !isHyphenOrDash(text.charAt(idx - 1)));
            boolean rightOk = end == n || (!isAnyWordChar(text.charAt(end)) && !isHyphenOrDash(text.charAt(end)));
            if (leftOk && rightOk) {
                String prev = extractPrevWord(text, idx);
                String next = extractNextWord(text, end);
                boolean match;
                if (isAla) {
                    match = "ওয়ার্ড".equals(prev) || "শব্দ".equals(prev) || "নাম".equals(prev)
                            || "হে".equals(prev) || "ইয়া".equals(prev)
                            || "তুমি".equals(next) || "রক্ষা".equals(next) || "ভরসা".equals(next)
                            || "হাফেজ".equals(next) || "হাফিজ".equals(next)
                            || "তাআলা".equals(next) || "তায়ালা".equals(next)
                            || "ইজ".equals(next) || "নট".equals(next);
                } else {
                    boolean blocked = "কুরআন".equals(next) || "কোরআন".equals(next)
                            || "হামদুলিল্লাহ".equals(next) || "আলামিন".equals(next) || "মদিনা".equals(next);
                    match = !blocked && ("হে".equals(prev) || "ইয়া".equals(prev)
                            || "মহান".equals(prev) || "পরম".equals(prev)
                            || "তুমি".equals(next) || "আমাকে".equals(next) || "আমাদের".equals(next)
                            || "রক্ষা".equals(next) || "ভরসা".equals(next)
                            || "হাফেজ".equals(next) || "হাফিজ".equals(next)
                            || "তাআলা".equals(next) || "তায়ালা".equals(next)
                            || "রহমান".equals(next) || "রহিম".equals(next)
                            || "মালিক".equals(next) || "রব".equals(next));
                }
                if (match) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 12);
                    }
                    sb.append(text, last, idx).append(dst);
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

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

    private static final String[][] MAJ_MONTH_REPAIRS = {
            {"মাজের", "মাসের"},
            {"মাজে", "মাসে"},
            {"মাজটা", "মাসটা"},
            {"মাজ", "মাস"},
    };

    private static Set<String> buildSet(String... items) {
        HashSet<String> s = new HashSet<>(items.length * 2);
        Collections.addAll(s, items);
        return Collections.unmodifiableSet(s);
    }

    private static boolean isNumericToken(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        boolean hasDigit = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= '0' && c <= '9') || (c >= '\u09e6' && c <= '\u09ef')) {
                hasDigit = true;
            } else {
                return false;
            }
        }
        return hasDigit;
    }

    private static String extractPrevWordCrossingComma(String text, int pos) {
        int j = pos - 1;
        while (j >= 0 && (text.charAt(j) == ' ' || text.charAt(j) == '\t' || text.charAt(j) == ',')) {
            j--;
        }
        int end = j + 1;
        while (j >= 0 && isAnyWordChar(text.charAt(j))) {
            j--;
        }
        return end > j + 1 ? text.substring(j + 1, end) : "";
    }

    private static String extractNextWordCrossingComma(String text, int pos) {
        int n = text.length();
        int j = pos;
        while (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '\t' || text.charAt(j) == ',')) {
            j++;
        }
        int start = j;
        while (j < n && isAnyWordChar(text.charAt(j))) {
            j++;
        }
        return j > start ? text.substring(start, j) : "";
    }

    /** Repairs Bengali calendar misspellings (পৌষ মাজ -> পৌষ মাস, শ্রাবণ, ভদ্র, আশ্বিন -> ভাদ্র, জ্যৈষ্ঠ, আসার, শ্রাবণ -> আষাঢ়) in month context only. */
    private static String fixBengaliCalendarContext(String text) {
        String out = text;
        if (out.contains("ভদ্র") && !userDictWords.contains("ভদ্র")) {
            out = replaceBhadroMonth(out);
        }
        if (out.contains("আসার") && !userDictWords.contains("আসার")) {
            out = replaceAsarMonth(out);
        }
        if (out.contains("মাজ")) {
            for (String[] pair : MAJ_MONTH_REPAIRS) {
                if (!userDictWords.contains(pair[0]) && out.contains(pair[0])) {
                    out = replaceMajMonth(out, pair[0], pair[1]);
                }
            }
        }
        return out;
    }

    private static String replaceMajMonth(String text, String src, String dst) {
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf(src, i);
            if (idx < 0) {
                break;
            }
            int end = idx + src.length();
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            boolean rightOk = end == n || !isAnyWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                String prev = extractPrevWord(text, idx);
                if (BENGALI_MONTHS.contains(prev)
                        || ENGLISH_MONTHS_BN.contains(prev)
                        || MONTH_DETERMINERS.contains(prev)
                        || isNumericToken(prev)) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 8);
                    }
                    sb.append(text, last, idx).append(dst);
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    private static String replaceBhadroMonth(String text) {
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf("ভদ্র", i);
            if (idx < 0) {
                break;
            }
            int end = idx + "ভদ্র".length();
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            boolean rightOk = end == n || !isAnyWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                String prevComma = extractPrevWordCrossingComma(text, idx);
                String nextComma = extractNextWordCrossingComma(text, end);
                String nextStrict = extractNextWord(text, end);
                boolean nextIsMas = "মাস".equals(nextStrict) || "মাসে".equals(nextStrict) || "মাসের".equals(nextStrict);
                if (nextIsMas || BENGALI_MONTHS.contains(prevComma) || BENGALI_MONTHS.contains(nextComma)) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 8);
                    }
                    sb.append(text, last, idx).append("ভাদ্র");
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    private static String replaceAsarMonth(String text) {
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf("আসার", i);
            if (idx < 0) {
                break;
            }
            int end = idx + "আসার".length();
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            boolean rightOk = end == n || !isAnyWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                String prevComma = extractPrevWordCrossingComma(text, idx);
                String nextComma = extractNextWordCrossingComma(text, end);
                String nextStrict = extractNextWord(text, end);
                boolean nextIsMas = "মাস".equals(nextStrict) || "মাসে".equals(nextStrict) || "মাসের".equals(nextStrict);
                boolean adjacentBnMonth = "জ্যৈষ্ঠ".equals(prevComma) || "বৈশাখ".equals(prevComma)
                        || "শ্রাবণ".equals(nextComma) || "ভাদ্র".equals(nextComma) || "ভদ্র".equals(nextComma);
                if (nextIsMas || adjacentBnMonth) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 8);
                    }
                    sb.append(text, last, idx).append("আষাঢ়");
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    private static final Set<String> JAY_PRECEDING_VERBS = buildSet(
            "চলে", "বোঝা", "খাইতে", "খেতে", "ঘুমাইতে", "ঘুমাতে", "দেখতে", "দেখা",
            "শুনতে", "শোনা", "বলতে", "বলা", "করতে", "করা", "যেতে", "যাইতে",
            "আসতে", "থাকতে", "থাকা", "পড়তে", "পড়া", "লিখতে", "লেখা", "হয়ে",
            "হতে", "দিয়ে", "নিয়ে", "কমে", "বেড়ে", "ভেঙে", "মিশে", "মরে",
            "হেরে", "উঠে", "বসে", "পাওয়া", "নেওয়া", "দেওয়া", "যাওয়া", "চেনা",
            "জানা", "মানা", "পালিয়ে", "উড়ে", "ভরে", "গলে", "সরে", "ঝরে",
            "নড়ে", "খুলে", "ঢুকে", "বেরিয়ে", "ফিরে", "ছুটে", "দৌড়ে", "পৌঁছে",
            "এগিয়ে", "পিছিয়ে", "হারিয়ে", "ফুরিয়ে", "শুকিয়ে", "পচে", "গিয়ে");

    private static final Set<String> AA_DEMONSTRATIVE_FOLLOWERS = buildSet(
            "পার্টটা", "পুরো", "পুরা", "পুরোটা", "পুরাটা", "জিনিসটা", "কাজটা",
            "সমস্যাটা", "ব্যাপারটা", "মডেলটা", "কিবোর্ডটা", "লাইনটা", "অ্যাপটা",
            "জায়গাটা", "লেখাটা", "কথাটা", "কারণে", "জন্য", "সময়", "সময়ে",
            "বারের", "দিকে", "ভাবে", "রকম", "ধরনের", "পর্যন্ত", "অবস্থা",
            "ক্ষেত্রে", "ব্যাপারে", "বিষয়ে");

    private static final Set<String> AS_ENGLISH_FOLLOWERS = buildSet(
            "ওয়েল", "ইন", "ইফ", "আ", "এ", "দ্য", "ইট", "ইউ", "সুন", "ফার",
            "লং", "মাচ", "মেনি", "পার", "ফর", "টু", "অলওয়েজ", "ইউজুয়াল",
            "ইজ", "অফ", "পসিবল", "আস", "শোন", "মেনশনড", "এক্সপেক্টেড");

    private static final Set<String> BANGLA_SENTENCE_CUES = buildSet(
            "আমি", "আমরা", "তুমি", "তোমার", "আপনি", "সে", "তারা", "আমার",
            "করব", "করবো", "করছি", "করেছি", "করে", "হবে", "হচ্ছে", "গেছে",
            "যাব", "যাবো", "আসবে", "বলছি", "থেকে", "আবার", "সকালে", "বিকেলে",
            "রাতে", "দুপুরে", "সন্ধ্যায়", "মডেলটা", "কাজটা", "দিন", "খুব",
            "অনেক", "সব", "কিন্তু", "তাই", "এখন", "ভালো");

    /**
     * Repairs Bengali ASR homophone slip {@code <verb> জে} -> {@code <verb> যায়} (e.g. চলে জে,
     * খাইতে জে, ঘুমাইতে জে, বোঝা জে) and clause-final {@code বোঝা যে নাকি/না} -> {@code বোঝা যায়},
     * while preserving genuine standalone names like জে কে রাউলিং and subordinate clauses.
     */
    private static String fixVerbJeToJay(String text) {
        String out = text;
        if (out.contains("জে") && !userDictWords.contains("জে")) {
            StringBuilder sb = null;
            int n = out.length();
            int last = 0;
            int i = 0;
            while (i < n) {
                int idx = out.indexOf("জে", i);
                if (idx < 0) {
                    break;
                }
                int end = idx + 2;
                boolean leftOk = idx == 0 || !isAnyWordChar(out.charAt(idx - 1));
                boolean rightOk = end == n || !isAnyWordChar(out.charAt(end));
                if (leftOk && rightOk) {
                    String prev = extractPrevWord(out, idx);
                    if (JAY_PRECEDING_VERBS.contains(prev)) {
                        if (sb == null) {
                            sb = new StringBuilder(n + 8);
                        }
                        sb.append(out, last, idx).append("যায়");
                        last = end;
                        i = end;
                        continue;
                    }
                }
                i = idx + 1;
            }
            if (sb != null) {
                sb.append(out, last, n);
                out = sb.toString();
            }
        }
        if (out.contains("বোঝা যে")) {
            StringBuilder sb = null;
            int n = out.length();
            int last = 0;
            int i = 0;
            final String target = "বোঝা যে";
            while (i < n) {
                int idx = out.indexOf(target, i);
                if (idx < 0) {
                    break;
                }
                int end = idx + target.length();
                boolean leftOk = idx == 0 || !isAnyWordChar(out.charAt(idx - 1));
                boolean rightOk = end == n || !isAnyWordChar(out.charAt(end));
                if (leftOk && rightOk) {
                    String next = extractNextWord(out, end);
                    char nextCh = nextNonSpaceChar(out, end);
                    boolean clauseEnd = nextCh == 0 || isClauseEndChar(nextCh);
                    boolean repairNext = clauseEnd
                            || "নাকি".equals(next)
                            || "কিনা".equals(next)
                            || "না".equals(next);
                    if (repairNext) {
                        if (sb == null) {
                            sb = new StringBuilder(n + 8);
                        }
                        sb.append(out, last, idx).append("বোঝা যায়");
                        last = end;
                        i = end;
                        continue;
                    }
                }
                i = idx + 1;
            }
            if (sb != null) {
                sb.append(out, last, n);
                out = sb.toString();
            }
        }
        return out;
    }

    /**
     * Repairs standalone {@code আ} misheard from Bengali {@code এই} before demonstrative nouns
     * (e.g. {@code আ পার্টটা} -> {@code এই পার্টটা}, {@code আ পুরো} -> {@code এই পুরো}) or from
     * English letter labels before digits ({@code আ ১:} -> {@code এ ১:}).
     */
    private static String fixStandaloneAaDemonstrative(String text) {
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        while (i < n) {
            int idx = text.indexOf("আ ", i);
            if (idx < 0) {
                break;
            }
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            int end = idx + 1;
            if (leftOk) {
                String next = extractNextWord(text, end);
                String repl = null;
                if (AA_DEMONSTRATIVE_FOLLOWERS.contains(next)) {
                    repl = "এই";
                } else if (isNumericToken(next)) {
                    repl = "এ";
                }
                if (repl != null) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 8);
                    }
                    sb.append(text, last, idx).append(repl);
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    /**
     * Repairs {@code অ্যাজ} -> {@code আজ} when Rambler ASR mishears Bengali {@code আজ} as English
     * {@code as} inside a native Bengali sentence, while leaving English-in-Bangla idioms like
     * {@code অ্যাজ ওয়েল} / {@code অ্যাজ ইন} untouched.
     */
    private static String fixContextualAsToAj(String text) {
        if (userDictWords.contains("অ্যাজ")) {
            return text;
        }
        boolean hasBanglaCue = false;
        int n = text.length();
        int pos = 0;
        while (pos < n) {
            if (isBengaliWordChar(text.charAt(pos))) {
                int wEnd = pos + 1;
                while (wEnd < n && isBengaliWordChar(text.charAt(wEnd))) {
                    wEnd++;
                }
                if (BANGLA_SENTENCE_CUES.contains(text.substring(pos, wEnd))) {
                    hasBanglaCue = true;
                    break;
                }
                pos = wEnd;
            } else {
                pos++;
            }
        }
        if (!hasBanglaCue) {
            return text;
        }
        StringBuilder sb = null;
        int last = 0;
        int i = 0;
        final String target = "অ্যাজ";
        while (i < n) {
            int idx = text.indexOf(target, i);
            if (idx < 0) {
                break;
            }
            int end = idx + target.length();
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            boolean rightOk = end == n || !isAnyWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                String prev = extractPrevWord(text, idx);
                String next = extractNextWord(text, end);
                boolean prevIsEnLoan = !prev.isEmpty() && GboardRamblerLoanSpell.isKnownLoanOutput(prev);
                boolean nextIsAsIdiom = AS_ENGLISH_FOLLOWERS.contains(next);
                if (!prevIsEnLoan && !nextIsAsIdiom) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 8);
                    }
                    sb.append(text, last, idx).append("আজ");
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }

    private static final Set<String> CLOTHING_NOUNS_FOR_PORTE = buildSet(
            "জামা", "জুতা", "জুতো", "শাড়ি", "কাপড়", "শার্ট", "প্যান্ট", "চশমা",
            "পাঞ্জাবি", "গেঞ্জি", "টুপি", "ঘড়ি", "মালা", "স্যান্ডেল", "বোরকা",
            "হিজাব", "মাস্ক", "পোশাক", "জ্যাকেট", "কোট", "সোয়েটার", "ব্লাউজ",
            "লুঙ্গি", "ওড়না", "মোজা", "বেল্ট", "জামাকাপড়");

    private static final Set<String> STUDY_PORTE_PREV = buildSet(
            "বই", "বইটা", "বইগুলো", "কোরআন", "কুরআন", "নামাজ", "নামায", "দোয়া",
            "হাদিস", "সূরা", "সুরা", "পড়া", "গল্প", "কবিতা", "খবর", "পত্রিকা",
            "সংবাদপত্র", "উপন্যাস", "ক্লাস", "ক্লাসে", "স্কুলে", "কলেজে",
            "মাদ্রাসায়", "মাদরাসায়", "বিশ্ববিদ্যালয়ে", "ইউনিভার্সিটিতে",
            "কোচিংয়ে", "টিউশনিতে", "প্রাইভেট", "প্রাইভেটে", "লাইব্রেরিতে", "টেবিলে");

    private static final Set<String> STUDY_PORTE_NEXT = buildSet(
            "যায়", "যাই", "যাব", "যাবো", "যাচ্ছে", "যাচ্ছি", "গেছে", "গেছি", "গিয়েছে",
            "বসে", "বসব", "বসবো", "বসবে", "বসেছে", "বসেছি",
            "শিখছে", "শিখেছে", "ভালোবাসে", "ভালোবাসি");

    private static boolean isClothingNounForPorte(String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }
        if (CLOTHING_NOUNS_FOR_PORTE.contains(word)) {
            return true;
        }
        String[] enclitics = {"গুলো", "গুলা", "টা", "টি"};
        for (String suf : enclitics) {
            if (word.length() > suf.length() + 1 && word.endsWith(suf)) {
                if (CLOTHING_NOUNS_FOR_PORTE.contains(word.substring(0, word.length() - suf.length()))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Strictly context-guarded repair of {@code পরতে} &rarr; {@code পড়তে} in unmistakable
     * study/reading/prayer/motion contexts (e.g. {@code খেলতে যায়, পরতে যায়}, {@code স্কুলে পরতে যায়},
     * {@code কোরআন পরতে}, {@code বই পরতে}, {@code নামাজ পরতে}), while NEVER touching clothing/wearing
     * contexts (e.g. {@code জামা পরতে}, {@code কাপড় পরতে}, {@code কাল সকালে পরতে হবে}).
     */
    private static String fixContextualStudyPorteToPordte(String text) {
        StringBuilder sb = null;
        int n = text.length();
        int last = 0;
        int i = 0;
        final String target = "পরতে";
        while (i < n) {
            int idx = text.indexOf(target, i);
            if (idx < 0) {
                break;
            }
            int end = idx + target.length();
            boolean leftOk = idx == 0 || !isAnyWordChar(text.charAt(idx - 1));
            boolean rightOk = end == n || !isAnyWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                String prev = extractPrevWord(text, idx);
                String next = extractNextWord(text, end);
                boolean blockedClothing = isClothingNounForPorte(prev)
                        || (prev.isEmpty() && isClothingNounForPorte(extractPrevWordCrossingComma(text, idx)));
                if (!blockedClothing && (STUDY_PORTE_PREV.contains(prev) || STUDY_PORTE_NEXT.contains(next))) {
                    if (sb == null) {
                        sb = new StringBuilder(n + 8);
                    }
                    sb.append(text, last, idx).append("পড়তে");
                    last = end;
                    i = end;
                    continue;
                }
            }
            i = idx + 1;
        }
        if (sb == null) {
            return text;
        }
        sb.append(text, last, n);
        return sb.toString();
    }
}
