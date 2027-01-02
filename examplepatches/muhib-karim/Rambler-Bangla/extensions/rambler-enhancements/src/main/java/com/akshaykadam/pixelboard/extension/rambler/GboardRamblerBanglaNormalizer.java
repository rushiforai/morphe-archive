package com.akshaykadam.pixelboard.extension.rambler;

import static com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPayloadCodec.*;

import java.util.*;

/** Post-ASR &amp; post-LLM Bengali orthography normalizer for Pure Bangla and Mixed modes. */
public final class GboardRamblerBanglaNormalizer {
    private static final int BOUNDARY_BN = 0, BOUNDARY_ANY = 1, BOUNDARY_ANY_NO_HYPHEN = 2, BOUNDARY_BN_PREFIX = 3;
    private static volatile Set<String> userDictWords = Collections.emptySet();
    private static volatile AutoPunctuator autoPunctuator;

    public interface AutoPunctuator { String punctuate(String text, String mode); }
    @FunctionalInterface private interface MatchGate { boolean matches(String text, int idx, int end); }

    public static void setAutoPunctuator(AutoPunctuator punctuator) { autoPunctuator = punctuator; }
    public static AutoPunctuator getAutoPunctuator() { return autoPunctuator; }
    public static String applyAutoPunctuation(String text) { return applyAutoPunctuation(text, GboardRamblerScriptFixSettings.getAutoPunctuationMode()); }
    public static String applyAutoPunctuation(String text, String mode) { return GboardRamblerScriptFixSettings.isAutoPunctuationEnabled() ? runAutoPunctuationUnchecked(text, mode) : text; }
    public static String applyAutoPunctuation(String text, String mode, boolean enabled) { return enabled ? runAutoPunctuationUnchecked(text, mode) : text; }

    static String runAutoPunctuationUnchecked(String text, String mode) {
        if (text == null || text.isEmpty() || !containsBengali(text)) return text;
        String m = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(mode);
        if (GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(m)) return text;
        try { AutoPunctuator p = autoPunctuator; String out = p != null ? p.punctuate(text, m) : GboardRamblerPunctuation.punctuate(text, m); return out == null ? text : out; }
        catch (Throwable ignored) { return text; }
    }

    public static void setUserDictionaryWords(Collection<String> words) {
        if (words == null || words.isEmpty()) { userDictWords = Collections.emptySet(); return; }
        HashSet<String> next = new HashSet<>(words.size());
        for (String w : words) if (w != null) { String t = w.trim(); if (!t.isEmpty()) next.add(ensureNfc(t)); }
        userDictWords = next.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(next);
    }

    private static final String[] PHRASE_FIXES = packedPairs(
            "সুন্দর ভাবেই=সুন্দরভাবেই|ভালো ভাবেই=ভালোভাবেই|সঠিক ভাবেই=সঠিকভাবেই|সহজ ভাবেই=সহজভাবেই|সম্পূর্ণ ভাবেই=সম্পূর্ণভাবেই|স্বাভাবিক ভাবেই=স্বাভাবিকভাবেই|সাধারণ ভাবেই=সাধারণভাবেই|সুন্দর ভাবে=সুন্দরভাবে|ভালো ভাবে=ভালোভাবে|সঠিক ভাবে=সঠিকভাবে|সহজ ভাবে=সহজভাবে|সম্পূর্ণ ভাবে=সম্পূর্ণভাবে|স্বাভাবিক ভাবে=স্বাভাবিকভাবে|"
            + "সাধারণ ভাবে=সাধারণভাবে|রাইট নাউ=রাইট নাও|বানান তা=বানানটা|কথা তা=কথাটা|জিনিস তা=জিনিসটা|ব্যাপার তা=ব্যাপারটা|কাজ তা=কাজটা|নাম তা=নামটা|সময় তা=সময়টা|অ্যাপ তা=অ্যাপটা|ফোন তা=ফোনটা|আপডেট তা=আপডেটটা|স্পেলিং তা=স্পেলিংটা|জায়গা তা=জায়গাটা|প্রশ্ন তা=প্রশ্নটা|বাংলা টা=বাংলাটা|বাংলা তা=বাংলাটা|কথা টা=কথাটা|"
            + "বানান টা=বানানটা|কাজ টা=কাজটা|জিনিস টা=জিনিসটা|ব্যাপার টা=ব্যাপারটা|সময় টা=সময়টা|সব টা=সবটা|পুরো টা=পুরোটা|পুরা টা=পুরাটা|পুরো পুরি=পুরোপুরি|পুরা পুরি=পুরাপুরি|মনচচে=মনে হচ্ছে|মনচছে=মনে হচ্ছে|উত্তর তা=উত্তরটা|এখান তো=এখন তো|মাছ অ্যাকিউরেট=মাচ অ্যাকিউরেট|আগের চে=আগের চেয়ে|তার চে=তার চেয়ে|এর চে=এর চেয়ে|"
            + "আমার চে=আমার চেয়ে|তোমার চে=তোমার চেয়ে|কিবোর্ড এ=কিবোর্ডে|কীবোর্ড এ=কিবোর্ডে|ফোন এ=ফোনে|অ্যাপ এ=অ্যাপে|এটা তে=এটাতে|ওটা তে=ওটাতে|যোগা যোগ=যোগাযোগ|আশে পাশে=আশেপাশে|আসে পাশে=আশেপাশে|সবাই মাইল=সবাই মিলে|গান সোনা=গান শোনা|সেটা তে=সেটাতে|আল্লাহর নেম=আল্লাহর নামে|লেখ টা=লেখাটা|অনেকের জর্জ জর্জ=অনেক জোরে জোরে|"
            + "অনেকের জর্জ=অনেক জোরে|অনেকের জোরে=অনেক জোরে|অনেকের দিন ধরে=অনেক দিন ধরে|অনেকের ডিন ধরে=অনেক দিন ধরে|অনেকের দিন পর=অনেক দিন পর|অনেকের ডিন পর=অনেক দিন পর|অনেকের দিন পরে=অনেক দিন পরে|অনেকের ডিন পরে=অনেক দিন পরে|অনেকের দিন আগে=অনেক দিন আগে|অনেকের ডিন আগে=অনেক দিন আগে|অনেকের দিন হলো=অনেক দিন হলো|অনেকের দিন হয়ে=অনেক দিন হয়ে|"
            + "অনেকের বানান ভুল=অনেক বানান ভুল|অনেকের বেশি=অনেক বেশি|অনেকের কম=অনেক কম|অনেকের দূর=অনেক দূর|অনেকের দূরে=অনেক দূরে|অনেকের দেরি=অনেক দেরি|ডিন ধরে=দিন ধরে|ডিন পর=দিন পর|ডিন পরে=দিন পরে|ডিন আগে=দিন আগে|ডিন যাবৎ=দিন যাবৎ|ডিন রাত=দিন রাত|সারা ডিন=সারা দিন|প্রতি ডিন=প্রতি দিন|কত ডিন=কত দিন|কয় ডিন=কয় দিন|কয়েক ডিন=কয়েক দিন|"
            + "অনেক ডিন=অনেক দিন|দুই ডিন=দুই দিন|তিন ডিন=তিন দিন|চার ডিন=চার দিন|পাঁচ ডিন=পাঁচ দিন|সাত ডিন=সাত দিন|দশ ডিন=দশ দিন|আজকের ডিন=আজকের দিন|পরের ডিন=পরের দিন|আগের ডিন=আগের দিন|শেষ ডিন=শেষ দিন|জর্জ জর্জ=জোরে জোরে|জর্জ করে=জোরে করে|একটু জর্জ=একটু জোরে|আরো জর্জ=আরো জোরে|আরও জর্জ=আরও জোরে|খুব জর্জ=খুব জোরে|অনেক জর্জ=অনেক জোরে|"
            + "জর্জ শব্দ=জোরে শব্দ|জর্জ আওয়াজ=জোরে আওয়াজ|আসতে কথা=আস্তে কথা|আসতে আসতে=আস্তে আস্তে|আসতে আস্তে=আস্তে আস্তে|আস্তে আসতে=আস্তে আস্তে|আসতে করে=আস্তে করে|আসতে শোনা=আস্তে শোনা|পুরোটা কলিন=পুরোটা ক্লিন|পুরত বাংলা=পুরোটা বাংলা|পুরত কথা=পুরোটা কথা|পুরত লেখা=পুরোটা লেখা|পুরাটা কলিন=পুরাটা ক্লিন|একদম কলিন=একদম ক্লিন|খুব কলিন=খুব ক্লিন|"
            + "কলিন আসে=ক্লিন আসে|কলিন আসছে=ক্লিন আসছে|কলিন শুনে=ক্লিন শুনে|কলিন শোনা=ক্লিন শোনা|কলিন হচ্ছে=ক্লিন হচ্ছে|কলিন হয়ে=ক্লিন হয়ে|কলিন করে=ক্লিন করে|বারি যাব=বাড়ি যাব|বারি যাবো=বাড়ি যাবো|বারি যাও=বাড়ি যাও|বারি যাওয়া=বাড়ি যাওয়া|বারি যেতে=বাড়ি যেতে|বারি থেকে=বাড়ি থেকে|বারিতে=বাড়িতে|বারির=বাড়ির|বারি আছি=বাড়ি আছি|বারি আছে=বাড়ি আছে|"
            + "বারি আছো=বাড়ি আছো|বারি আসব=বাড়ি আসব|বারি আসবো=বাড়ি আসবো|বারি আসছি=বাড়ি আসছি|বারি আসবে=বাড়ি আসবে|বারি থাকব=বাড়ি থাকব|বারি থাকবো=বাড়ি থাকবো|বারি থাকি=বাড়ি থাকি|বারি চলে=বাড়ি চলে|বারি পৌঁছে=বাড়ি পৌঁছে|বারি ঢুকে=বাড়ি ঢুকে|বারি বসে=বাড়ি বসে|আমার বারি=আমার বাড়ি|তোমার বারি=তোমার বাড়ি|আমাদের বারি=আমাদের বাড়ি|"
            + "ওদের বারি=ওদের বাড়ি|তাদের বারি=তাদের বাড়ি|কিছু খন=কিছুক্ষণ|ইংলিশ এ=ইংলিশে|বাংলা তে=বাংলাতে|বাংলা য়=বাংলায়|অফিস এ=অফিসে|মোবাইল এ=মোবাইলে|ল্যাপটপ এ=ল্যাপটপে|কম্পিউটার এ=কম্পিউটারে|মেসেজ এ=মেসেজে|গ্রুপ এ=গ্রুপে|চ্যাট এ=চ্যাটে|বারের তা=বারেরটা|এবারের তাও=এবারেরটাও|এবারের তা=এবারেরটা|আগের তা=আগেরটা|পরের তা=পরেরটা|"
            + "শেষের তা=শেষেরটা|প্রথম তা=প্রথমটা|পুরা লেখ তা=পুরা লেখাটা|পুরো লেখ তা=পুরো লেখাটা|লেখা তা=লেখাটা|লেখা টা=লেখাটা|বাংলা লেখ আসে=বাংলা লেখা আসে|লেখ আছে=লেখা আছে|খাবো দাব=খাবো দাবো|দন্ত মেজে=দাঁত মেজে|গুগল কলবে=গুগল কোল্যাবে|লোড ইউপি=লোড আপ|বুট ইউপি=বুট আপ|সেট ইউপি=সেট আপ|ব্যাক ইউপি=ব্যাক আপ|পিক ইউপি=পিক আপ|"
            + "ওয়েক ইউপি=ওয়েক আপ|সাইন ইউপি=সাইন আপ|লগ ইউপি=লগ আপ|স্টার্ট ইউপি=স্টার্ট আপ|শান্তি শৃঙ্খলা=শান্তি ও শৃঙ্খলা|আইন শৃঙ্খলা=আইন-শৃঙ্খলা|প্রয়োজন টা টা করার=প্রয়োজন, তা করার|"
            + "ডিডিপি আড্ডা=ডিডিপি বাড্ডা|"
            + "আসা করি=আশা করি|আসা করছি=আশা করছি|আসা করছিলাম=আশা করছিলাম|আসা করব=আশা করব|আসা করবো=আশা করবো|আসা করেছি=আশা করেছি|আসা করেছে=আশা করেছে|আসা করেছেন=আশা করেছেন|আসা করেন=আশা করেন|আসা করা=আশা করা|আসা রাখি=আশা রাখি|আসা রাখছি=আশা রাখছি|আসা রাখব=আশা রাখব|আসা রাখবো=আশা রাখবো|"
            + "আমার সর করা=আমার শেয়ার করা|তার সর করা=তার শেয়ার করা|আপনার সর করা=আপনার শেয়ার করা|আমাদের সর করা=আমাদের শেয়ার করা|ওর সর করা=ওর শেয়ার করা|লিংক সর করা=লিংক শেয়ার করা|পোস্ট সর করা=পোস্ট শেয়ার করা|ভিডিও সর করা=ভিডিও শেয়ার করা|ছবি সর করা=ছবি শেয়ার করা|ফাইল সর করা=ফাইল শেয়ার করা|"
            + "কিবোর্ড পুষ্টি=কিবোর্ড পোস্টটি|কীবোর্ড পুষ্টি=কিবোর্ড পোস্টটি|অ্যাপ পুষ্টি=অ্যাপ পোস্টটি|ফেসবুক পুষ্টি=ফেসবুক পোস্টটি|জিবোর্ড পুষ্টি=জিবোর্ড পোস্টটি|"
            + "জিবোর্ড এর=জিবোর্ডের|কিবোর্ড এর=কিবোর্ডের|কীবোর্ড এর=কিবোর্ডের");

    private static final String[] PREFIX_PHRASE_FIXES = packedPairs(
            "বারি যাচ্ছ=বাড়ি যাচ্ছ|বারি ফির=বাড়ি ফির|আমি জর্জ কথা=আমি জোরে কথা|তুমি জর্জ কথা=তুমি জোরে কথা|আমরা জর্জ কথা=আমরা জোরে কথা|একটু জর্জ কথা=একটু জোরে কথা|খুব জর্জ কথা=খুব জোরে কথা|আসতে চল=আস্তে চল|দন্ত মাজ=দাঁত মাজ|গুগল খুলবে মডেল=গুগল কোল্যাবে মডেল|গুগল খুলবে কোড=গুগল কোল্যাবে কোড|গুগল খুলবে রান=গুগল কোল্যাবে রান|"
            + "গুগল খুলবে ফিক্স=গুগল কোল্যাবে ফিক্স|গুগল খুলবে টেস্ট=গুগল কোল্যাবে টেস্ট|গুগল খুলবে ফাইল=গুগল কোল্যাবে ফাইল");

    private static final Map<String, String> SPELLING_FIXES = Collections.unmodifiableMap(packedMap(
            "সারবভৌমত্তো=সার্বভৌমত্ব|শরিনখলা=শৃঙ্খলা|লিকেন্স=লাইসেন্স|শবই=সবই|শবও=সবও|শবাই=সবাই|সাবাই=সবাই|কিন্ত=কিন্তু|শবাইকে=সবাইকে|শবাইর=সবার|শবার=সবার|শবকিছু=সবকিছু|শবকিছুই=সবকিছুই|শবকিছুতে=সবকিছুতে|শবকিছুর=সবকিছুর|শবকিসু=সবকিছু|সবকিসু=সবকিছু|শবকিসুই=সবকিছুই|সবকিসুই=সবকিছুই|শবসময়=সবসময়|শবশময়=সবসময়|সবশময়=সবসময়|শবচেয়ে=সবচেয়ে|শবগুলো=সবগুলো|শবগুলা=সবগুলা|শবটা=সবটা|শবটাই=সবটাই|শবটি=সবটি|"
            + "অখন্নতা=অখণ্ডতা|স্রিনখলা=শৃঙ্খলা|রক্কাকারি=রক্ষাকারী|"
            + "শবখানে=সবখানে|শবরকম=সবরকম|শবদিকে=সবদিকে|শবক্ষেত্রে=সবক্ষেত্রে|শময়=সময়|শময়ে=সময়ে|শময়ের=সময়ের|শমস্যা=সমস্যা|শমস্যার=সমস্যার|শমস্যাগুলো=সমস্যাগুলো|সমস্সয়া=সমস্যা|সমস্সয়া=সমস্যা|শমাধান=সমাধান|শম্ভব=সম্ভব|শম্ভবত=সম্ভবত|শত্য=সত্য|শত্যি=সত্যি|শত্যিই=সত্যিই|শহজ=সহজ|শহজে=সহজে|শহজেই=সহজেই|শাথে=সাথে|শাথেই=সাথেই|শকল=সকল|শকলে=সকলে|শকলের=সকলের|"
            + "শবুজ=সবুজ|শকাল=সকাল|শকালে=সকালে|শন্ধ্যা=সন্ধ্যা|শন্ধ্যায়=সন্ধ্যায়|শম্পর্কে=সম্পর্কে|শম্পূর্ণ=সম্পূর্ণ|শম্পূর্ন=সম্পূর্ণ|শরাসরি=সরাসরি|শরকার=সরকার|শরকারি=সরকারি|শাধারণ=সাধারণ|শাধারন=সাধারণ|শাধারণত=সাধারণত|শঠিক=সঠিক|শঠিকভাবে=সঠিকভাবে|শমান=সমান|শম্মান=সম্মান|শমাজ=সমাজ|শুন্দর=সুন্দর|শুন্দরভাবে=সুন্দরভাবে|শব্দের=শব্দের|"
            + "বুযে=বুঝে|বুযি=বুঝি|বুযতে=বুঝতে|বুযলাম=বুঝলাম|বুযলেন=বুঝলেন|বুযবে=বুঝবে|বুযবেন=বুঝবেন|বুযব=বুঝব|বুযবো=বুঝবো|বুযছে=বুঝছে|বুযছি=বুঝছি|বুযছেন=বুঝছেন|বুযতেছে=বুঝতেছে|বুযতেছি=বুঝতেছি|বুযতেসে=বুঝতেছে|বুযতেসি=বুঝতেছি|বুযেন=বুঝেন|বুযা=বোঝা|বুযো=বোঝো|বুযানো=বোঝানো|বুযেছে=বুঝেছে|বুযেছি=বুঝেছি|বুযেছেন=বুঝেছেন|বুযতাম=বুঝতাম|"
            + "বুযলে=বুঝলে|বুযলো=বুঝলো|বুজে=বুঝে|বুজি=বুঝি|বুজতে=বুঝতে|বুজলাম=বুঝলাম|বুজলেন=বুঝলেন|বুজবে=বুঝবে|বুজবেন=বুঝবেন|বুজব=বুঝব|বুজবো=বুঝবো|বুজছে=বুঝছে|বুজছি=বুঝছি|বুজতেছে=বুঝতেছে|বুজতেছি=বুঝতেছি|বুজতেসে=বুঝতেছে|বুজেন=বুঝেন|বুজো=বোঝো|বুজা=বোঝা|বুজানো=বোঝানো|বুজেছে=বুঝেছে|বুজেছি=বুঝেছি|বুজলে=বুঝলে|ভালে=ভালো|"
            + "ভাল=ভালো|ভালই=ভালোই|ভালভাবে=ভালোভাবে|ভালেভাবে=ভালোভাবে|ভালবাসা=ভালোবাসা|ভালবাসি=ভালোবাসি|ভালবাসে=ভালোবাসে|ভালবাসো=ভালোবাসো|ভালেবাসা=ভালোবাসা|কিচু=কিছু|কিসু=কিছু|কিচুই=কিছুই|কিসুই=কিছুই|কিছুটা=কিছুটা|ইংগলিশ=ইংলিশ|ইঙ্গিলিশ=ইংলিশ|ইংলীশ=ইংলিশ|ইংলিশে=ইংলিশে|বাঙ্গলা=বাংলা|বাংগ্লা=বাংলা|ব্যাঙলা=বাংলা|ব্যাঙলাউ=বাংলাও|"
            + "অন্ডারস্ট্যান্ড=আন্ডারস্ট্যান্ড|অন্দারস্ট্যান্ড=আন্ডারস্ট্যান্ড|অন্ডারস্ট্যান্ডজ=আন্ডারস্ট্যান্ডস|অন্দারস্ট্যান্ডজ=আন্ডারস্ট্যান্ডস|ক্লির্লি=ক্লিয়ারলি|ওয়টেভার=হোয়াটেভার|ফনেটিকস=ফোনেটিকস|ফনেটিক=ফোনেটিক|সুপসেড=সাপোজড|খাছি=খাচ্ছি|খাছে=খাচ্ছে|পাছি=পাচ্ছি|পাছে=পাচ্ছে|ঘুমাছি=ঘুমাচ্ছি|ঘুমাছে=ঘুমাচ্ছে|খুশী=খুশি|পোষাক=পোশাক|"
            + "হৈতেচে=হচ্ছে|হৈতেছে=হচ্ছে|হইতেচে=হচ্ছে|হোইতেসে=হচ্ছে|হোইতেছে=হচ্ছে|ঠিকমত=ঠিকমতো|থিকমতো=ঠিকমতো|থিকমত=ঠিকমতো|ফাতাফাতি=ফাটাফাটি|ফতাফাতি=ফাটাফাটি|আবস্থা=অবস্থা|একদাম=একদম|সবৈ=সবই|লিখতেসি=লিখতেছি|বলতেসি=বলতেছি|করতেসি=করতেছি|বেশিভাগ=বেশিরভাগ|পরাতা=পুরাটা|কলিরলি=ক্লিয়ারলি|হচছে=হচ্ছে|হচছি=হচ্ছি|মনেহ=মনে|আনশতুকু=অংশটুকু|"
            + "অনশতুকু=অংশটুকু|মাশ=মাস|পৌশ=পৌষ|ফালগুন=ফাল্গুন|চৈত্রো=চৈত্র|বৈশাক=বৈশাখ|জৈষ্ঠ=জ্যৈষ্ঠ|জ্যৈষ্ঠ্য=জ্যৈষ্ঠ|আষাড়=আষাঢ়|শ্রাবন=শ্রাবণ|আশ্বীন=আশ্বিন|অগ্রহায়ন=অগ্রহায়ণ|মাগ=মাঘ|কিবরদে=কিবোর্ডে|কিবর্ডে=কিবোর্ডে|কিবরদ=কিবোর্ড|কিবর্ড=কিবোর্ড|কিছুখন=কিছুক্ষণ|জড়ে=জোরে|জোড়ে=জোরে|বুজসি=বুঝছি|বুজসে=বুঝছে|বুযসি=বুঝছি|"
            + "বুযসে=বুঝছে|বুজতেসি=বুঝতেছি|বুজসিলাম=বুঝছিলাম|হইসে=হইছে|ট্রানজলেটেড=ট্রান্সলেটেড|ফনেতিকাল=ফোনেটিক্যাল|ওয়েরাজ=হোয়্যারঅ্যাজ|এক্সপেক্টড=এক্সপেক্টেড|একুরেত=অ্যাকিউরেট|একুরেট=অ্যাকিউরেট|একিউরেট=অ্যাকিউরেট|একিউরেত=অ্যাকিউরেট|আকুরাতলি=অ্যাকিউরেটলি|আকুরেটলি=অ্যাকিউরেটলি|লেখটা=লেখাটা|লেখাতা=লেখাটা|জরুরী=জরুরি|"
            + "সরকারী=সরকারি|গাড়ী=গাড়ি|বাড়ী=বাড়ি|শাড়ী=শাড়ি|কাহিনী=কাহিনি|শ্রেণী=শ্রেণি|ধরণ=ধরন|ধারনা=ধারণা|দুরে=দূরে|উচিৎ=উচিত|জিনিষ=জিনিস|পুরষ্কার=পুরস্কার|নিশ্চই=নিশ্চয়ই|ষ্টেশন=স্টেশন|মাষ্টার=মাস্টার|পোষ্ট=পোস্ট|ভুত=ভূত|বেশী=বেশি|দেরী=দেরি|বাকী=বাকি|নীচে=নিচে|চাকরী=চাকরি|দামী=দামি|রাজী=রাজি|"
            + "বিদেশী=বিদেশি|ডিগ্রী=ডিগ্রি|আসামী=আসামি|দাবী=দাবি|গরীব=গরিব|ডাইনী=ডাইনি|মুরগী=মুরগি|দাদী=দাদি|ঠাণ্ডা=ঠান্ডা|প্লীজ=প্লিজ|তৈরী=তৈরি|ইংরেজী=ইংরেজি|পাখী=পাখি|পৃথিবি=পৃথিবী|ইতিমধ্যে=ইতোমধ্যে|মূহুর্ত=মুহূর্ত|মুহুর্ত=মুহূর্ত|অদ্ভূত=অদ্ভুত|পরিস্কার=পরিষ্কার|আবিস্কার=আবিষ্কার|সাধারন=সাধারণ|কারন=কারণ|দূর্ঘটনা=দুর্ঘটনা|"
            + "দূর্নীতি=দুর্নীতি|দূর্বল=দুর্বল|ভূল=ভুল|সাক্ষাত=সাক্ষাৎ|যাবত=যাবৎ|সনাক্ত=শনাক্ত|জানুয়ারী=জানুয়ারি|ফেব্রুয়ারী=ফেব্রুয়ারি|লাইব্রেরী=লাইব্রেরি|ডিকশনারী=ডিকশনারি|কোম্পানী=কোম্পানি|ফ্যাক্টরী=ফ্যাক্টরি|সেক্রেটারী=সেক্রেটারি|ডায়রী=ডায়রি|ব্যাটারী=ব্যাটারি|মেমোরী=মেমোরি|গ্যালারী=গ্যালারি|স্টোরী=স্টোরি|ক্যাটাগরী=ক্যাটাগরি|হিস্টরী=হিস্টরি|"
            + "ইন্ডাস্ট্রী=ইন্ডাস্ট্রি|এনার্জী=এনার্জি|টেকনোলজী=টেকনোলজি|পলিসী=পলিসি|সিকিউরিটী=সিকিউরিটি|কোয়ালিটী=কোয়ালিটি|কমিউনিটী=কমিউনিটি|ইউনিভার্সিটী=ইউনিভার্সিটি|পার্টী=পার্টি|কপী=কপি|গ্যারান্টী=গ্যারান্টি|স্ক্রীন=স্ক্রিন|ডেক্সটপ=ডেস্কটপ|ব্যাক্তি=ব্যক্তি|ব্যাক্তিগত=ব্যক্তিগত|ব্যাবহার=ব্যবহার|ব্যাবহারিক=ব্যবহারিক|ব্যাবসা=ব্যবসা|"
            + "ব্যাবসায়ী=ব্যবসায়ী|ব্যাবস্থা=ব্যবস্থা|ব্যাবস্থাপনা=ব্যবস্থাপনা|ব্যাথা=ব্যথা|ব্যাতিক্রম=ব্যতিক্রম|ব্যাবহৃত=ব্যবহৃত|ব্যাস্ত=ব্যস্ত|টীম=টিম|গবআরদ=জিবোর্ড|জিবর্ড=জিবোর্ড|গিবোর্ড=জিবোর্ড|রাডি=রেডি|হায়ি=হয়ে|ফোনেটিকাল=ফোনেটিক্যাল|ফনেটিক্যাল=ফোনেটিক্যাল|শরৎে=শরতে|শরতে=শরতে|উপয়ুক্ত=উপযুক্ত|তপ্তিওন=টপশন|থিংয়=থিংগি|যিঔর=জিয়াউর|যিআউর=জিয়াউর|যিয়াউর=জিয়াউর|জিআউর=জিয়াউর|"
            + "গপাল=গোপাল|গপালগঞ্জ=গোপালগঞ্জ|গপালগঞ্জে=গোপালগঞ্জে|গপালগঞ্জের=গোপালগঞ্জের|গপালগানয=গোপালগঞ্জ|গপালগানযে=গোপালগঞ্জে|গপালগনয=গোপালগঞ্জ|গপালগনজ=গোপালগঞ্জ|গপালগানজ=গোপালগঞ্জ|গপালগন্জ=গোপালগঞ্জ|গোপালগানয=গোপালগঞ্জ|গোপালগনয=গোপালগঞ্জ|গোপালগানজ=গোপালগঞ্জ|গোপালগনজ=গোপালগঞ্জ|গোপালগন্জ=গোপালগঞ্জ|"
            + "নারায়নগনজ=নারায়ণগঞ্জ|নারায়নগনজ=নারায়ণগঞ্জ|নারায়নগঞ্জ=নারায়ণগঞ্জ|নারায়নগঞ্জ=নারায়ণগঞ্জ|নারায়নগানয=নারায়ণগঞ্জ|নারায়নগানয=নারায়ণগঞ্জ|সিরাজগনজ=সিরাজগঞ্জ|সিরাজগানয=সিরাজগঞ্জ|মুন্সিগনজ=মুন্সিগঞ্জ|মুন্সিগানয=মুন্সিগঞ্জ|কিশোরগনজ=কিশোরগঞ্জ|কিশোরগানয=কিশোরগঞ্জ|হবিগনজ=হবিগঞ্জ|হবিগানয=হবিগঞ্জ|সুনামগনজ=সুনামগঞ্জ|সুনামগানয=সুনামগঞ্জ|নবাবগনজ=নবাবগঞ্জ|নবাবগানয=নবাবগঞ্জ|চাপাইনবাবগঞ্জ=চাঁপাইনবাবগঞ্জ|চাপাইনবাবগনজ=চাঁপাইনবাবগঞ্জ|"
            + "ব্রাহ্মনবাড়িয়া=ব্রাহ্মণবাড়িয়া|লক্ষীপুর=লক্ষ্মীপুর|লক্ষিপুর=লক্ষ্মীপুর|পঞ্চগর=পঞ্চগড়|কুরিগ্রাম=কুড়িগ্রাম|ময়মনসিং=ময়মনসিংহ|ময়মনসিং=ময়মনসিংহ|পিক্নিক=পিকনিক|এনজোয়=এনজয়|ইনজয়=এনজয়|অ্যাকিউরট=অ্যাকিউরেট|অ্যকিউরেট=অ্যাকিউরেট|দ্দপ=ডিডিপি|আপ্তই=অ্যাপটি|উনিশশো=উনিশশো|উনিশশ=উনিশশ|আঠারোশো=আঠারোশো|আঠারশো=আঠারশো|আঠারশ=আঠারশ"));

    private static final String[] JONI_NA_PREFIXES = {"আমি ", "বুঝে ", "কেন ", "ঠিক ", "কিছু ", "কিছুই ", "তা ", "এটা "},
            SPELLING_FIX_SUFFIXES = {"গুলো","গুলা","গুলোর","গুলোকে","গুলোতে","ভাবেই","ভাবে","টার","টির","টাকে","টাতে","টায়","টা","টি","দেরকে","দের","তে","ের","র","ে","য়","কে","রা","ও","ই"},
            CLOTHING_ENCLITICS = {"গুলো", "গুলা", "টা", "টি"};
    private static final String[][] MAJ_MONTH_REPAIRS = {{"মাজের","মাসের"}, {"মাজে","মাসে"}, {"মাজটা","মাসটা"}, {"মাজ","মাস"}},
            MORPH_SUFFIXES = {{"ংএর","ংয়ের","4"}, {"\u0982\u09c7\u09b0","ংয়ের","4"}, {"ংএ","ংয়ে","3"}, {"\u0982\u09c7","ংয়ে","3"}, {"\u09ce\u09c7\u09b0","\u09a4\u09c7\u09b0","3"}, {"\u09ce\u09c7","\u09a4\u09c7","3"},
                    {"গানযে","গঞ্জে","6"}, {"গনযে","গঞ্জে","5"}, {"গানজে","গঞ্জে","6"}, {"গনজে","গঞ্জে","5"}, {"গন্জে","গঞ্জে","5"},
                    {"গানজের","গঞ্জের","7"}, {"গনজের","গঞ্জের","6"}, {"গন্জের","গঞ্জের","6"},
                    {"গানয","গঞ্জ","5"}, {"গনয","গঞ্জ","4"}, {"গানজ","গঞ্জ","5"}, {"গনজ","গঞ্জ","4"}, {"গন্জ","গঞ্জ","4"}};

    private static final Set<String>
            JOIN_ENCLITIC_I_BASES = uSet("সবকিছু|সব|কিছু|এখন|তখন|একদম|খুব|ভালো|এখানে|ওখানে|সেখানে|সত্যি|অনেক|কথা|একটা|একটি|পুরোটা|পুরাটা|এটা|ওটা|সেটা|সবটা|সহজে|সাথে"),
            LOAN_CASE_SUFFIXES = uSet("টা|টি|টার|টির|টাকে|টাতে|টায়|টাও|টাই|কে|তে|গুলো|গুলা|গুলোর|গুলোকে|গুলোতে"),
            TA_GUARANTEED_BASES = uSet("বানান|কথা|কাজ|জিনিস|পুরা|পুরো|এক"), EKHAN_POSTPOSITIONS = uSet("থেকে|পর্যন্ত|হতে|দিয়ে|কার"),
            PAY_NA_PRECEDERS = uSet("জায়গা|সময়|সুযোগ|খুঁজে|খুজে|টাকা|কাজ|খাবার|ঘুম|শান্তি|খবর|উত্তর|রাস্তা|পথ|উপায়|বুঝতে|খাইতে|খেতে|ঘুমাইতে|ঘুমাতে|দেখতে|শুনতে|যেতে|যাইতে|করতে|বসতে|থাকতে|পড়তে|লিখতে|বলতে|আসতে|চলতে|দাঁড়াতে|হাঁটতে|নিতে|দিতে|রাখতে|খুলতে|কিছু|কোনো|কোন"),
            DEY_VERB_PRECEDERS = uSet("যায়|খায়|করে|বলে|নেয়|আসে|হয়|চলে|রাখে|লিখে|পড়ে|দেখে|শুনে|বসে|পাঠিয়ে|তুলে|ছেড়ে|বাদ|বানিয়ে|দেখিয়ে|শুনিয়ে|বুঝিয়ে|কিনে|এনে|ধরে|রেখে"),
            FALAY_PRECEDERS = uSet("ঘুমায়|খায়|যায়|দেয়|করে|বলে|কেটে|মেরে|ভেঙে|ছিঁড়ে|উড়িয়ে|নষ্ট|শেষ|বাদ|ছেড়ে|ভুলে|হয়ে|নিয়ে"),
            BETTER_PRECEDERS = uSet("চেয়ে|থেকে|চাইতে|অনেক|খুব|আরও|আরো|একটু|সবচেয়ে|বেশি|কম|মোটামুটি|কতটা"),
            BETTER_FOLLOWERS = uSet("ইংলিশ|বানান|বানানো|অপশন|রেজাল্ট|পারফরম্যান্স|কোয়ালিটি|অভিজ্ঞতা|লাগছে|লাগে"),
            RADIO_PRECEDERS = uSet("বাংলাদেশ|ঢাকা|জাতীয়|সরকারি|আঞ্চলিক|বাংলা|স্বাধীন|চট্টগ্রাম|রাজশাহী|খুলনা|সিলেট|রংপুর|আকাশবাণী|বিবিসি|পুরোনো|পুরানো|স্থানীয়|কমিউনিটি|এফএম|একটা|একটি|এই"),
            RADIO_FOLLOWERS = uSet("কেন্দ্র|কেন্দ্রে|কেন্দ্রের|তরঙ্গ|যন্ত্র|সম্প্রচার|অনুষ্ঠান|বার্তা|যোগাযোগ|শিল্পী|ভবন|স্টেশন|সেন্টার|সংযোগ|নেটওয়ার্ক|প্রযুক্তি|মাধ্যম|সংবাদ|খবর|শোনা|শোনো|শুনছি|শুনতাম|চালানো|চ্যানেল|অফিস|বিভাগ"),
            LEKH_PREV_NOUN_CTX = uSet("বাংলা|বাংলাতে|পুরোটা|পুরাটা|সব|সাব|এই|ভালো|accurate|bangla"), LEKH_NEXT_NOUN_CTX = uSet("আসবে|আসে|আসতে|হয়েছে|হয়ে|হচ্ছে|হয়|টা"),
            ALA_PREV = uSet("ওয়ার্ড|শব্দ|নাম|হে|ইয়া"), ALA_NEXT = uSet("তুমি|রক্ষা|ভরসা|হাফেজ|হাফিজ|তাআলা|তায়ালা|ইজ|নট"),
            AL_BLOCKED_NEXT = uSet("কুরআন|কোরআন|হামদুলিল্লাহ|আলামিন|মদিনা"), AL_PREV = uSet("হে|ইয়া|মহান|পরম"),
            AL_NEXT = uSet("তুমি|আমাকে|আমাদের|রক্ষা|ভরসা|হাফেজ|হাফিজ|তাআলা|তায়ালা|রহমান|রহিম|মালিক|রব"),
            BENGALI_MONTHS = uSet("বৈশাখ|জ্যৈষ্ঠ|আষাঢ়|শ্রাবণ|ভাদ্র|আশ্বিন|কার্তিক|অগ্রহায়ণ|পৌষ|মাঘ|ফাল্গুন|চৈত্র"),
            ENGLISH_MONTHS_BN = uSet("জানুয়ারি|ফেব্রুয়ারি|মার্চ|এপ্রিল|মে|জুন|জুলাই|আগস্ট|সেপ্টেম্বর|অক্টোবর|নভেম্বর|ডিসেম্বর"),
            MONTH_DETERMINERS = uSet("এই|গত|আগামী|পরের|আগের|প্রতি|কয়|কত|কয়েক|এক|দুই|তিন|চার|পাঁচ|ছয়|সাত|আট|নয়|দশ|বারো|কোন|কোনো|পুরো|পুরা|সারা"),
            JAY_PRECEDING_VERBS = uSet("চলে|বোঝা|খাইতে|খেতে|ঘুমাইতে|ঘুমাতে|দেখতে|দেখা|শুনতে|শোনা|বলতে|বলা|করতে|করা|যেতে|যাইতে|আসতে|থাকতে|থাকা|পড়তে|পড়া|লিখতে|লেখা|হয়ে|হতে|দিয়ে|নিয়ে|কমে|বেড়ে|ভেঙে|মিশে|মরে|হেরে|উঠে|বসে|পাওয়া|নেওয়া|দেওয়া|যাওয়া|চেনা|জানা|মানা|পালিয়ে|উড়ে|ভরে|গলে|সরে|ঝরে|নড়ে|খুলে|ঢুকে|বেরিয়ে|ফিরে|ছুটে|দৌড়ে|পৌঁছে|এগিয়ে|পিছিয়ে|হারিয়ে|ফুরিয়ে|শুকিয়ে|পচে|গিয়ে"),
            AA_DEMONSTRATIVE_FOLLOWERS = uSet("পার্টটা|পুরো|পুরা|পুরোটা|পুরাটা|জিনিসটা|কাজটা|সমস্যাটা|ব্যাপারটা|মডেলটা|কিবোর্ডটা|লাইনটা|অ্যাপটা|জায়গাটা|লেখাটা|কথাটা|কারণে|জন্য|সময়|সময়ে|বারের|দিকে|ভাবে|রকম|ধরনের|পর্যন্ত|অবস্থা|ক্ষেত্রে|ব্যাপারে|বিষয়ে"),
            AS_ENGLISH_FOLLOWERS = uSet("ওয়েল|ইন|ইফ|আ|এ|দ্য|ইট|ইউ|সুন|ফার|লং|মাচ|মেনি|পার|ফর|টু|অলওয়েজ|ইউজুয়াল|ইজ|অফ|পসিবল|আস|শোন|মেনশনড|এক্সপেক্টেড"),
            BANGLA_SENTENCE_CUES = uSet("আমি|আমরা|তুমি|তোমার|আপনি|সে|তারা|আমার|করব|করবো|করছি|করেছি|করে|হবে|হচ্ছে|গেছে|যাব|যাবো|আসবে|বলছি|থেকে|আবার|সকালে|বিকেলে|রাতে|দুপুরে|সন্ধ্যায়|মডেলটা|কাজটা|দিন|খুব|অনেক|সব|কিন্তু|তাই|এখন|ভালো"),
            CLOTHING_NOUNS_FOR_PORTE = uSet("জামা|জুতা|জুতো|শাড়ি|কাপড়|শার্ট|প্যান্ট|চশমা|পাঞ্জাবি|গেঞ্জি|টুপি|ঘড়ি|মালা|স্যান্ডেল|বোরকা|হিজাব|মাস্ক|পোশাক|জ্যাকেট|কোট|সোয়েটার|ব্লাউজ|লুঙ্গি|ওড়না|মোজা|বেল্ট|জামাকাপড়"),
            STUDY_PORTE_PREV = uSet("বই|বইটা|বইগুলো|কোরআন|কুরআন|নামাজ|নামায|দোয়া|হাদিস|সূরা|সুরা|পড়া|গল্প|কবিতা|খবর|পত্রিকা|সংবাদপত্র|উপন্যাস|ক্লাস|ক্লাসে|স্কুলে|কলেজে|মাদ্রাসায়|মাদরাসায়|বিশ্ববিদ্যালয়ে|ইউনিভার্সিটিতে|কোচিংয়ে|টিউশনিতে|প্রাইভেট|প্রাইভেটে|লাইব্রেরিতে|টেবিলে"),
            STUDY_PORTE_NEXT = uSet("যায়|যাই|যাব|যাবো|যাচ্ছে|যাচ্ছি|গেছে|গেছি|গিয়েছে|বসে|বসব|বসবো|বসবে|বসেছে|বসেছি|শিখছে|শিখেছে|ভালোবাসে|ভালোবাসি"),
            CHAN_PRONOUN_PRECEDERS = uSet("আপনি|আপনারা|যারা|কেউ"),
            CHAN_NAME_FOLLOWERS = uSet("সিনেমা|মুভি|অভিনেতা|সাহেব"),
            DHUK_ENTER_PRECEDERS = uSet("ভেতরে|ভিতরে|ঘরে|রুমে|বাসায়|বাড়ি|বাড়িতে|বাইরে|এখানে|ওখানে|সেখানে|লাইনে|দোকানে|অফিসে|ক্লাসে|তুই|তোরা|এবার|এখন|তাহলে|চল|চলো|তাড়াতাড়ি|আগে|পরে|আস্তে|চুপচাপ|দ্রুত|আবার|নিচে|উপরে|পানিতে|গাড়িতে|বাসে|ট্রেনে|বিছানায়|কম্বলের|দরজা|জানালা|দিয়ে"),
            DUKKHO_PREV = uSet("আমার|তোমার|তোর|আপনার|আমাদের|তোমাদের|আপনাদের|তার|তাঁর|ওর|তাদের|ওদের|নিজের|মনের|বুকের|হৃদয়ের|জীবনের|খুব|অনেক|বড়|ভীষণ|প্রচণ্ড|চরম|অসীম|গভীর|সুখ|কষ্ট|বেদনা|আনন্দ|শোক|ব্যথা"),
            DUKKHO_COMMA_OK_EMOTIONS = uSet("কষ্ট|কষ্টের|কষ্টে|বেদনা|যন্ত্রণা|হতাশা|শোক|সুখ|আনন্দ|কান্না|অভিমান|আক্ষেপ|ব্যথা"),
            DUKKHO_DIRECT_NEXT = uSet("লাগে|লাগছে|লাগলো|লাগল|লাগবে|লাগত|পাই|পায়|পাচ্ছি|পাচ্ছে|পেলাম|পেয়েছি|পেয়েছে|পাব|পাবো|পাবে|হয়|হচ্ছে|হলো|হল|হবে|হয়েছে|আছে|নেই|নাই|ছিল|করে|করি|করো|করতে|করছি|করেছি|করব|করবো|দিয়েছে|দিয়েছি|দিল|দিলো|দেয়|ভুলে|ভুলতে|নিয়ে|ভরা|জমে|জমেছে|বোঝে|বুঝবে|প্রকাশ"),
            KOTHA_UNAMBIGUOUS_PREV = uSet("সবকিছুর|কিছুর|এসবের|ওসবের|দুঃখের|কষ্টের|আনন্দের|বেদনার|সুখের|ভালোবাসার|অভিমানের|অভিজ্ঞতার|ব্যথার|গোপন|বাজে|মিথ্যা|মিথ্যে|দরকারি|জরুরি|গুরুত্বপূর্ণ"),
            KOTHA_SOFT_PREV = uSet("একটা|একটি|কিছু|অনেক|মনের|অন্তরের|হৃদয়ের|আমার|তোমার|তার|তাঁর|আমাদের|আপনার|আপনাদের|তোমাদের|তাদের|নিজের|সব|এসব|ওসব|এইসব|সত্যি|আসল|শেষ|দুটো|দুইটা|ভালো|খারাপ|কাজের"),
            KOTHA_SPEECH_NEXT = uSet("বলতে|বলার|বলা|বলি|বলছি|বলছে|বলব|বলবো|বলবে|বলবেন|বলছিলাম|বললাম|বলেছি|বলেছে|শোনো|শুনুন|শোন|শুনতে|শোনার|শুনছি|শুনব|শুনবো|জানাতে"),
            KOTHAY_LOCATIVE_NEXT = uSet("আছো|আছে|আছেন|যাব|যাবো|যাবে|যাচ্ছ|যাচ্ছে|যাই|গিয়েছ|গিয়েছিলে|গেলে|গেছে|গেল|থাকো|থাকে|থাকেন|রাখলে|রেখেছ|কিনেছ|পেলে|পড়ে|অবস্থিত|অনুষ্ঠিত|পাওয়া|লুকিয়ে|ব্যথা"),
            CHHAI_ASH_NEXT = uSet("রঙ|রঙের|রঙা|কালার|কালারের|পোড়া|মাখা|মাখানো|হয়ে|হয়েছে|হয়েছিল|হলো|হল|হবে|দিয়ে|ফেলে|ফেলতে|ফেলা|ফেলো|ফেলছি|ফেলব|ফেলবো|ফেললাম|জমে|জমেছে|লেগে|লেগেছে|মিশিয়ে|মেশাও|মিশ্রিত|উড়ছে|উড়ে|পড়ছে|পড়ে|ভর্তি|ভরা|রাখো|রাখা|রাখছি|রাখব|রাখবো|মাখব|মাখবো|মাখি|মাখছি|ব্যবহার|ব্যবহৃত|লাগে|লাগবে|লাগছে|ছড়িয়ে|ছড়াও|ছিটিয়ে|ঢেলে|মিশে|যোগ|গাদা|স্তূপ|কণা|ধুলো|ধূলা|ভস্ম|পাশ|পরিষ্কার|ঝাড়ছি|ঝাড়ব"),
            CHAI_INFINITIVE_PREV = uSet("বলতে|করতে|যেতে|যাইতে|আসতে|খেতে|খাইতে|দেখতে|শুনতে|জানতে|শিখতে|পড়তে|লিখতে|থাকতে|নিতে|দিতে|পেতে|হতে|হইতে|বাঁচতে|চলতে|ঘুরতে|কিনতে|খুলতে|বসতে|রাখতে|বুঝতে|জানাতে|দেখাতে|পাঠাতে|বানাতে|সাজাতে|গড়তে|মিশতে|উঠতে|নামতে|ধরতে|ছাড়তে|খেলতে|গাইতে|হাঁটতে|ঘুমাতে|ভালোবাসতে|ফিরতে|চিনতে|মানতে|হাসতে|কাঁদতে|ভাবতে|খুঁজতে|বাড়াতে|কমাতে|বদলাতে|পাল্টাতে|শেখাতে|বোঝাতে|জড়াতে|থামতে|এগোতে|পৌঁছাতে|পৌঁছতে|টানতে|কাটতে|ভাঙতে|জিততে|লড়তে|উড়তে|ডাকতে|তুলতে|নামাতে"),
            CHAI_REQUEST_NOUN_PREV = uSet("দোয়া|ক্ষমা|সাহায্য|বিচার|শান্তি|সমাধান|সমর্থন|ভালোবাসা|আশীর্বাদ|মুক্তি|অধিকার|নিরাপত্তা|উত্তর|সুযোগ|সুবিচার|সততা|উন্নতি|কল্যাণ|মঙ্গল");
    static final Set<String> JOINABLE_CASE_SUFFIXES = uSet("কে|টা|টি|তে|এর|রা|গুলো|গুলা|ই|ও");

    private GboardRamblerBanglaNormalizer() {}
    private static Set<String> uSet(String packed) { return Collections.unmodifiableSet(packedSet(packed)); }
    public static String normalize(String input, boolean banglaOnly) { return normalizeInternal(input, banglaOnly, false); }

    static String normalizeInternal(String input, boolean banglaOnly, boolean runAutoPunct) {
        if (input == null || input.isEmpty() || !containsBengali(input)) return input;
        String text = GboardRamblerBanglaLexicon.fixIllegalJofola(stripDoubleNukta(ensureNfc(input)));
        StringBuilder sb = null; int len = text.length(), i = 0, lastCopied = 0;
        while (i < len) {
            if (!isBengaliWordChar(text.charAt(i))) { i++; continue; }
            int end = i + 1; while (end < len && isBengaliWordChar(text.charAt(end))) end++;
            String origWord = text.substring(i, end), word = origWord;
            if (!userDictWords.contains(word)) {
                boolean morphFixed = false;
                String fixed = lookupSpellingFix(word);
                if (fixed != null) word = fixed;
                else {
                    for (String[] m : MORPH_SUFFIXES) {
                        if (word.length() >= (m[2].charAt(0) - '0') && word.endsWith(m[0])) {
                            if (m[0].charAt(0) == 'গ' && GboardRamblerBanglaLexicon.isValid(word)) break;
                            word = word.substring(0, word.length() - m[0].length()) + m[1];
                            morphFixed = true;
                            break;
                        }
                    }
                    if (!morphFixed) { String lr = GboardRamblerLoanRepair.repairWord(word); if (lr != null) word = lr; else if (!GboardRamblerLoanSpell.isKnownLoanOutput(word)) word = GboardRamblerBanglaLexicon.correctWord(word); }
                }
            }
            int nextPos = end; String repl = word; boolean changed = !word.equals(origWord);
            if (end + 1 < len && isHyphen(text.charAt(end))) {
                char dashCh = text.charAt(end), nextCh = text.charAt(end + 1);
                if (isBengaliWordChar(nextCh)) {
                    int sufEnd = end + 2; while (sufEnd < len && isBengaliWordChar(text.charAt(sufEnd))) sufEnd++;
                    if (!userDictWords.isEmpty() && userDictWords.contains(text.substring(i, sufEnd))) { i = sufEnd; continue; }
                    String origSuf = text.substring(end + 1, sufEnd), suffix = origSuf;
                    if ("\u0986\u0987".equals(suffix)) suffix = "\u0987";
                    else if (!userDictWords.contains(suffix)) { String fs = SPELLING_FIXES.get(suffix); if (fs != null) suffix = fs; else if (!GboardRamblerLoanSpell.isKnownLoanOutput(suffix)) suffix = GboardRamblerBanglaLexicon.correctWord(suffix); }
                    if ("লেখ".equals(word) && ("\u099f\u09be".equals(suffix) || "\u099f\u09bf".equals(suffix) || "\u099f\u09be\u0993".equals(suffix) || "\u099f\u09be\u0987".equals(suffix))) { repl = "লেখা" + suffix; changed = true; }
                    else if (("\u098f".equals(suffix) || "\u098f\u09b0".equals(suffix)) && word.endsWith("গঞ্জ")) {
                        repl = word + ("\u098f".equals(suffix) ? "\u09c7" : "\u09c7\u09b0");
                        changed = true;
                    } else if (("\u0987".equals(suffix) && JOIN_ENCLITIC_I_BASES.contains(word)) || (JOINABLE_CASE_SUFFIXES.contains(suffix) && (GboardRamblerBanglaLexicon.isValid(word + suffix) || isGuaranteedJoin(word, suffix)))) { repl = word + suffix; changed = true; }
                    else if (changed || !suffix.equals(origSuf)) { repl = word + dashCh + suffix; changed = true; }
                    nextPos = sufEnd;
                } else if ((dashCh == '-' || dashCh == '\u2010' || dashCh == '\u2011') && (nextCh == 'i' || nextCh == 'o' || nextCh == 'e') && (end + 2 >= len || !Character.isLetter(text.charAt(end + 2)))) {
                    repl = word + (nextCh == 'i' ? (JOIN_ENCLITIC_I_BASES.contains(word) ? "\u0987" : "-\u0987") : (nextCh == 'o' ? "-\u0993" : "-\u098f"));
                    changed = true; nextPos = end + 2;
                }
            } else if (word.endsWith("গঞ্জ") && end + 1 < len && (text.charAt(end) == ' ' || text.charAt(end) == '\t')) {
                int wsEnd = end + 1;
                while (wsEnd < len && (text.charAt(wsEnd) == ' ' || text.charAt(wsEnd) == '\t')) wsEnd++;
                if (wsEnd < len && text.charAt(wsEnd) == '\u098f') {
                    int sufEnd = wsEnd + 1;
                    if (sufEnd < len && text.charAt(sufEnd) == '\u09b0') sufEnd++;
                    if (sufEnd == len || !isBengaliWordChar(text.charAt(sufEnd))) {
                        repl = word + (sufEnd - wsEnd == 1 ? "\u09c7" : "\u09c7\u09b0");
                        changed = true;
                        nextPos = sufEnd;
                    }
                }
            }
            if (changed) { if (sb == null) sb = new StringBuilder(len + 8); sb.append(text, lastCopied, i).append(repl); lastCopied = nextPos; }
            i = nextPos;
        }
        String out = sb == null ? text : sb.append(text, lastCopied, len).toString();
        out = applyPhraseFixes(out, PHRASE_FIXES, BOUNDARY_BN); out = applyPhraseFixes(out, PREFIX_PHRASE_FIXES, BOUNDARY_BN_PREFIX);
        if (!userDictWords.contains("রাখা")) out = replaceBoundedIf(out, "শৃঙ্খলা রাখা করার জন্য", "শৃঙ্খলা রক্ষা করার জন্য", BOUNDARY_ANY, null);
        if (!userDictWords.contains("টা")) out = replaceBoundedIf(out, "যা করার প্রয়োজন টা করতে", "যা করার প্রয়োজন, তা করতে", BOUNDARY_ANY, null);
        if (out.contains("এখান")) out = fixStandaloneEkhanToEkhon(out);
        if (out.contains("পে না") || out.contains("ডে") || out.contains("ফলায়")) out = fixSpokenBdVerbSlips(out);
        if (out.contains("বেতার")) out = fixContextualBetarToBetter(out);
        if (out.contains("জনি না")) out = fixClauseFinalJoniNa(out);
        out = GboardRamblerBanglaLM.disambiguateSentence(out, userDictWords);
        if (out.contains("পরতে")) out = fixContextualStudyPorteToPordte(out);
        if (out.contains("ভদ্র") || out.contains("আসার") || out.contains("মাজ")) out = fixBengaliCalendarContext(out);
        if (out.contains("লেখ")) out = fixNounLekhToLekha(out);
        if (out.contains("আল")) out = fixAllahContext(out);
        if (out.contains("জে") || out.contains("বোঝা যে")) out = fixVerbJeToJay(out);
        if (out.contains("আ ")) out = fixStandaloneAaDemonstrative(out);
        if (out.contains("অ্যাজ")) out = fixContextualAsToAj(out);
        if (out.contains("চ্যান") && !userDictWords.contains("চ্যান")) out = fixContextualChanToChaan(out);
        if (out.contains("ঢুক") && !userDictWords.contains("ঢুক")) out = fixContextualDhukToDukkho(out);
        if (out.contains("কোথায়") && !userDictWords.contains("কোথায়")) out = fixContextualKothayToKotha(out);
        if (out.contains("ছাই") && !userDictWords.contains("ছাই")) out = fixContextualChhaiToChai(out);
        if (runAutoPunct) out = applyAutoPunctuation(out);
        return out.indexOf('.') >= 0 ? normalizeSentencePeriodsToDari(out) : out;
    }

    private static String applyPhraseFixes(String out, String[] pairs, int boundaryMode) {
        for (int k = 0; k < pairs.length; k += 2) if (out.contains(pairs[k])) out = replaceBoundedIf(out, pairs[k], pairs[k + 1], boundaryMode, null);
        return out;
    }

    private static String lookupSpellingFix(String word) {
        String exact = SPELLING_FIXES.get(word); if (exact != null) return exact; int len = word.length();
        for (String suf : SPELLING_FIX_SUFFIXES) {
            if (len > suf.length() + 1 && word.endsWith(suf)) {
                String stem = SPELLING_FIXES.get(word.substring(0, len - suf.length()));
                if (stem != null && !stem.isEmpty()) {
                    if (GboardRamblerBanglaLexicon.isSuffixCompatible(stem, suf)) return stem + suf;
                    if ("\u09c7\u09b0".equals(suf) && GboardRamblerBanglaLexicon.isSuffixCompatible(stem, "\u09b0")) return stem + "\u09b0";
                }
            }
        }
        return null;
    }

    private static String stripDoubleNukta(String text) {
        if (text.indexOf('\u09bc') < 0) return text; StringBuilder sb = null; int n = text.length(), last = 0;
        for (int i = 1; i < n; i++) if (text.charAt(i) == '\u09bc') {
            char prev = last == i ? sb.charAt(sb.length() - 1) : text.charAt(i - 1);
            if (prev == '\u09bc' || prev == '\u09dc' || prev == '\u09dd' || prev == '\u09df') { if (sb == null) sb = new StringBuilder(n); sb.append(text, last, i); last = i + 1; }
        }
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    static String normalizeSentencePeriodsToDari(String text) {
        if (text == null || text.indexOf('.') < 0) return text; StringBuilder sb = null; int len = text.length(), last = 0;
        for (int i = 0; i < len; i++) {
            if (text.charAt(i) != '.') continue;
            boolean prevBn = i > 0 && isBengaliWordChar(text.charAt(i - 1)), prevDigit = !prevBn && i > 0 && isBengaliDigit(text.charAt(i - 1));
            boolean ellipsis = (i > 0 && text.charAt(i - 1) == '.') || (i + 1 < len && text.charAt(i + 1) == '.');
            boolean nextBound = i + 1 == len || Character.isWhitespace(text.charAt(i + 1)) || text.charAt(i + 1) == '"' || text.charAt(i + 1) == '\u201d' || text.charAt(i + 1) == ')';
            if (!ellipsis && nextBound && (prevBn || (prevDigit && isSentenceEndingBengaliNumber(text, i)))) { if (sb == null) sb = new StringBuilder(len); sb.append(text, last, i).append('\u0964'); last = i + 1; }
        }
        return sb == null ? text : sb.append(text, last, len).toString();
    }

    private static boolean isSentenceEndingBengaliNumber(String text, int dotIdx) {
        int numStart = dotIdx - 1;
        while (numStart > 0) { char p = text.charAt(numStart - 1); if (isBengaliDigit(p) || (p == '.' && numStart >= 2 && isBengaliDigit(text.charAt(numStart - 2)))) numStart--; else break; }
        int j = numStart - 1; while (j >= 0 && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) j--;
        if (j < 0 || text.charAt(j) == '\n' || text.charAt(j) == '\r') return false; char p = text.charAt(j);
        return !((p == '.' || p == '\u0964' || p == '?' || p == '!') && dotIdx + 1 < text.length() && Character.isWhitespace(text.charAt(dotIdx + 1)) && (dotIdx - numStart) <= 2);
    }

    private static boolean isBlockedBoundaryChar(char c, int mode) {
        return (mode == BOUNDARY_BN || mode == BOUNDARY_BN_PREFIX) ? isBengaliWordChar(c) : (mode == BOUNDARY_ANY_NO_HYPHEN ? (isAnyWordChar(c) || isHyphen(c)) : isAnyWordChar(c));
    }

    private static String replaceBoundedIf(String text, String target, String replacement, int boundaryMode, MatchGate gate) {
        int n = text.length(), tLen = target.length(), last = 0, i = 0; StringBuilder sb = null;
        while (i < n) {
            int idx = text.indexOf(target, i); if (idx < 0) break; int end = idx + tLen;
            if ((idx == 0 || !isBlockedBoundaryChar(text.charAt(idx - 1), boundaryMode))
                    && (boundaryMode == BOUNDARY_BN_PREFIX || end == n || !isBlockedBoundaryChar(text.charAt(end), boundaryMode))
                    && (gate == null || gate.matches(text, idx, end))) {
                if (sb == null) sb = new StringBuilder(n + 8); sb.append(text, last, idx).append(replacement); last = i = end;
            } else i = idx + 1;
        }
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    private static String fixStandaloneEkhanToEkhon(String text) {
        return replaceBoundedIf(text, "এখান", "এখন", BOUNDARY_BN, (s, idx, after) -> {
            int n = s.length(); if (after < n && Character.isWhitespace(s.charAt(after))) {
                int nw = after + 1; while (nw < n && Character.isWhitespace(s.charAt(nw))) nw++;
                int nwEnd = nw; while (nwEnd < n && isBengaliWordChar(s.charAt(nwEnd))) nwEnd++;
                if (EKHAN_POSTPOSITIONS.contains(s.substring(nw, nwEnd))) return false;
            }
            return true;
        });
    }

    private static String fixClauseFinalJoniNa(String text) {
        return replaceBoundedIf(text, "জনি না", "জানি না", BOUNDARY_BN, (s, idx, after) -> {
            char nextCh = nextNonSpaceChar(s, after); if (nextCh == 0 || isClauseEndChar(nextCh)) return true;
            for (String p : JONI_NA_PREFIXES) { int st = idx - p.length(); if (st >= 0 && s.regionMatches(st, p, 0, p.length()) && (st == 0 || !isBengaliWordChar(s.charAt(st - 1)))) return true; }
            return false;
        });
    }

    private static boolean isClauseEndChar(char c) { return c == '\u0964' || c == '.' || c == ',' || c == '?' || c == '!' || c == ';' || c == '\u2014'; }
    private static boolean isGuaranteedJoin(String w, String suf) { return ("কে".equals(suf) && ("কাল".equals(w) || "আজ".equals(w))) || ("টা".equals(suf) && TA_GUARANTEED_BASES.contains(w)); }

    static String tryJoinBanglaOnlyLoanCaseSuffix(String word, String suffix) {
        if (word == null || word.length() < 2 || suffix == null || suffix.isEmpty()) return null;
        char last = word.charAt(word.length() - 1); if (last == '\u09cd' || last == '\u0981') return null;
        boolean endsCons = (last >= '\u0995' && last <= '\u09b9') || last == '\u09dc' || last == '\u09dd' || last == '\u09df' || last == '\u09bc';
        boolean endsV = (last >= '\u09be' && last <= '\u09cc') || (last >= '\u0985' && last <= '\u0994') || last == '\u09d7';
        if ("এর".equals(suffix)) return endsCons ? (word + "\u09c7\u09b0") : (endsV ? (word + "\u09b0") : null);
        if ("এ".equals(suffix)) return endsCons ? (word + "\u09c7") : null;
        return LOAN_CASE_SUFFIXES.contains(suffix) ? (word + suffix) : null;
    }

    private static String fixContextualBetarToBetter(String text) {
        if (userDictWords.contains("বেতার")) return text;
        return replaceBoundedIf(text, "বেতার", "বেটার", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            return !(RADIO_PRECEDERS.contains(prev) || RADIO_FOLLOWERS.contains(next)) && (BETTER_PRECEDERS.contains(prev) || BETTER_FOLLOWERS.contains(next));
        });
    }

    private static String fixSpokenBdVerbSlips(String text) {
        String out = text;
        if (out.contains("পে না") && !userDictWords.contains("পে")) out = replaceBoundedIf(out, "পে না", "পায় না", BOUNDARY_ANY, (s, idx, end) -> { String prev = extractWord(s, idx, -1, false); return PAY_NA_PRECEDERS.contains(prev) || (prev.length() >= 4 && prev.endsWith("ইতে")); });
        if (out.contains("ডে") && !userDictWords.contains("ডে")) out = replaceBoundedIf(out, "ডে", "দেয়", BOUNDARY_ANY, (s, idx, end) -> DEY_VERB_PRECEDERS.contains(extractWord(s, idx, -1, true)));
        if (out.contains("ফলায়") && !userDictWords.contains("ফলায়")) out = replaceBoundedIf(out, "ফলায়", "ফালায়", BOUNDARY_ANY, (s, idx, end) -> FALAY_PRECEDERS.contains(extractWord(s, idx, -1, true)));
        return out;
    }

    private static String fixNounLekhToLekha(String text) {
        return replaceBoundedIf(text, "লেখ", "লেখা", BOUNDARY_ANY, (s, idx, end) ->
                LEKH_PREV_NOUN_CTX.contains(fastLowerAscii(extractWord(s, idx, -1, false), false)) || LEKH_NEXT_NOUN_CTX.contains(extractWord(s, end, 1, false)) || isHyphen(nextNonSpaceChar(s, end)));
    }

    private static String fixAllahContext(String text) {
        String out = replaceBoundedIf(text, "আলা", "আল্লাহ", BOUNDARY_ANY_NO_HYPHEN, (s, idx, end) -> ALA_PREV.contains(extractWord(s, idx, -1, false)) || ALA_NEXT.contains(extractWord(s, end, 1, false)));
        return replaceBoundedIf(out, "আল", "আল্লাহ", BOUNDARY_ANY_NO_HYPHEN, (s, idx, end) -> { String nx = extractWord(s, end, 1, false); return !AL_BLOCKED_NEXT.contains(nx) && (AL_PREV.contains(extractWord(s, idx, -1, false)) || AL_NEXT.contains(nx)); });
    }

    private static boolean isMasWord(String s) { return "মাস".equals(s) || "মাসে".equals(s) || "মাসের".equals(s); }

    private static String fixBengaliCalendarContext(String text) {
        String out = text;
        if (out.contains("ভদ্র") && !userDictWords.contains("ভদ্র")) out = replaceBoundedIf(out, "ভদ্র", "ভাদ্র", BOUNDARY_ANY, (s, idx, end) ->
                isMasWord(extractWord(s, end, 1, false)) || BENGALI_MONTHS.contains(extractWord(s, idx, -1, true)) || BENGALI_MONTHS.contains(extractWord(s, end, 1, true)));
        if (out.contains("আসার") && !userDictWords.contains("আসার")) out = replaceBoundedIf(out, "আসার", "আষাঢ়", BOUNDARY_ANY, (s, idx, end) -> {
            String pc = extractWord(s, idx, -1, true), nc = extractWord(s, end, 1, true);
            return isMasWord(extractWord(s, end, 1, false)) || "জ্যৈষ্ঠ".equals(pc) || "বৈশাখ".equals(pc) || "শ্রাবণ".equals(nc) || "ভাদ্র".equals(nc) || "ভদ্র".equals(nc);
        });
        if (out.contains("মাজ")) for (String[] pair : MAJ_MONTH_REPAIRS) if (!userDictWords.contains(pair[0]) && out.contains(pair[0])) {
            out = replaceBoundedIf(out, pair[0], pair[1], BOUNDARY_ANY, (s, idx, end) -> { String prev = extractWord(s, idx, -1, false); return BENGALI_MONTHS.contains(prev) || ENGLISH_MONTHS_BN.contains(prev) || MONTH_DETERMINERS.contains(prev) || isNumericToken(prev); });
        }
        return out;
    }

    private static String fixVerbJeToJay(String text) {
        String out = (text.contains("জে") && !userDictWords.contains("জে")) ? replaceBoundedIf(text, "জে", "যায়", BOUNDARY_ANY, (s, idx, end) -> JAY_PRECEDING_VERBS.contains(extractWord(s, idx, -1, false))) : text;
        if (out.contains("বোঝা যে")) out = replaceBoundedIf(out, "বোঝা যে", "বোঝা যায়", BOUNDARY_ANY, (s, idx, end) -> { char nc = nextNonSpaceChar(s, end); String nx = extractWord(s, end, 1, false); return nc == 0 || isClauseEndChar(nc) || "নাকি".equals(nx) || "কিনা".equals(nx) || "না".equals(nx); });
        return out;
    }

    private static String fixStandaloneAaDemonstrative(String text) {
        StringBuilder sb = null; int n = text.length(), last = 0, i = 0;
        while (i < n) {
            int idx = text.indexOf("আ ", i); if (idx < 0) break; int end = idx + 1;
            if (idx == 0 || !isAnyWordChar(text.charAt(idx - 1))) {
                String nx = extractWord(text, end, 1, false), repl = AA_DEMONSTRATIVE_FOLLOWERS.contains(nx) ? "এই" : (isNumericToken(nx) ? "এ" : null);
                if (repl != null) { if (sb == null) sb = new StringBuilder(n + 8); sb.append(text, last, idx).append(repl); last = i = end; continue; }
            }
            i = idx + 1;
        }
        return sb == null ? text : sb.append(text, last, n).toString();
    }

    private static String fixContextualAsToAj(String text) {
        if (userDictWords.contains("অ্যাজ")) return text; boolean hasCue = false;
        for (int pos = 0, n = text.length(); pos < n; ) {
            if (isBengaliWordChar(text.charAt(pos))) { int wEnd = pos + 1; while (wEnd < n && isBengaliWordChar(text.charAt(wEnd))) wEnd++; if (BANGLA_SENTENCE_CUES.contains(text.substring(pos, wEnd))) { hasCue = true; break; } pos = wEnd; }
            else pos++;
        }
        if (!hasCue) return text;
        return replaceBoundedIf(text, "অ্যাজ", "আজ", BOUNDARY_ANY, (s, idx, end) -> { String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false); return (prev.isEmpty() || !GboardRamblerLoanSpell.isKnownLoanOutput(prev)) && !AS_ENGLISH_FOLLOWERS.contains(next); });
    }

    private static boolean isClothingNounForPorte(String w) {
        if (w == null || w.isEmpty()) return false; if (CLOTHING_NOUNS_FOR_PORTE.contains(w)) return true;
        for (String s : CLOTHING_ENCLITICS) if (w.length() > s.length() + 1 && w.endsWith(s) && CLOTHING_NOUNS_FOR_PORTE.contains(w.substring(0, w.length() - s.length()))) return true;
        return false;
    }

    private static String fixContextualStudyPorteToPordte(String text) {
        return replaceBoundedIf(text, "পরতে", "পড়তে", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            boolean blocked = isClothingNounForPorte(prev) || (prev.isEmpty() && isClothingNounForPorte(extractWord(s, idx, -1, true)));
            return !blocked && (STUDY_PORTE_PREV.contains(prev) || STUDY_PORTE_NEXT.contains(next));
        });
    }

    private static String fixContextualChanToChaan(String text) {
        return replaceBoundedIf(text, "চ্যান", "চান", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            if (CHAN_NAME_FOLLOWERS.contains(next)) return false;
            return (prev.length() >= 3 && prev.endsWith("তে") && !"হতে".equals(prev))
                    || CHAN_PRONOUN_PRECEDERS.contains(prev);
        });
    }

    private static String fixContextualDhukToDukkho(String text) {
        return replaceBoundedIf(text, "ঢুক", "দুঃখ", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), prevC = extractWord(s, idx, -1, true);
            String next = extractWord(s, end, 1, false), nextC = extractWord(s, end, 1, true);
            if (DHUK_ENTER_PRECEDERS.contains(prev)) return false;
            return DUKKHO_PREV.contains(prev) || DUKKHO_COMMA_OK_EMOTIONS.contains(prevC)
                    || DUKKHO_COMMA_OK_EMOTIONS.contains(nextC) || DUKKHO_DIRECT_NEXT.contains(next);
        });
    }

    static String fixContextualKothayToKotha(String text) {
        return replaceBoundedIf(text, "কোথায়", "কথা", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            if (KOTHAY_LOCATIVE_NEXT.contains(next)) return false;
            if (KOTHA_UNAMBIGUOUS_PREV.contains(prev)) return true;
            return KOTHA_SOFT_PREV.contains(prev) && KOTHA_SPEECH_NEXT.contains(next) && !isClauseQuestion(s, end);
        });
    }

    private static boolean isClauseQuestion(String s, int from) {
        for (int i = from, n = s.length(); i < n; i++) {
            char c = s.charAt(i);
            if (c == '?') return true;
            if (c == '\u0964' || c == '.' || c == '!' || c == '\n' || c == '\r') return false;
        }
        return false;
    }

    private static String fixContextualChhaiToChai(String text) {
        return replaceBoundedIf(text, "ছাই", "চাই", BOUNDARY_ANY, (s, idx, end) -> {
            String prev = extractWord(s, idx, -1, false), next = extractWord(s, end, 1, false);
            if (CHHAI_ASH_NEXT.contains(next)) return false;
            return CHAI_INFINITIVE_PREV.contains(prev) || CHAI_REQUEST_NOUN_PREV.contains(prev);
        });
    }

    private static boolean isAnyWordChar(char c) { return isBengaliWordChar(c) || isBengaliDigit(c) || isAsciiLatin(c) || (c >= '0' && c <= '9'); }
    private static String extractWord(String text, int pos, int dir, boolean crossComma) {
        int n = text.length();
        if (dir < 0) {
            int j = pos - 1; while (j >= 0 && (text.charAt(j) == ' ' || text.charAt(j) == '\t' || (crossComma && text.charAt(j) == ','))) j--;
            int end = j + 1; while (j >= 0 && isAnyWordChar(text.charAt(j))) j--; return end > j + 1 ? text.substring(j + 1, end) : "";
        }
        int j = pos; while (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '\t' || (crossComma && text.charAt(j) == ','))) j++;
        int start = j; while (j < n && isAnyWordChar(text.charAt(j))) j++; return j > start ? text.substring(start, j) : "";
    }
    private static char nextNonSpaceChar(String text, int pos) { int n = text.length(), j = pos; while (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) j++; return j < n ? text.charAt(j) : 0; }
    private static boolean isNumericToken(String s) { if (s == null || s.isEmpty()) return false; for (int i = 0, n = s.length(); i < n; i++) { char c = s.charAt(i); if (!((c >= '0' && c <= '9') || isBengaliDigit(c))) return false; } return true; }
}
