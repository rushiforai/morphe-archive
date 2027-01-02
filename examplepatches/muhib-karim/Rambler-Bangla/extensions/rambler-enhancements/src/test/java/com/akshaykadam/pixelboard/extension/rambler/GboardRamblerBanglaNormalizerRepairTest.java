package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public final class GboardRamblerBanglaNormalizerRepairTest {
    private static void setMode(String l, String ly, int k) { GboardRamblerScriptFix.setActiveGboardKeyboard(l, ly); GboardRamblerScriptFix.jvmLayoutKind = k; }
    private static void loadAllAssets(int minLex, int minLm) {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= minLex); assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= minLm);
        assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000); assertTrue(GboardRamblerLoanSpell.banglishTableSize() >= 24000);
        GboardRamblerScriptFix.ensureDictionary();
    }
    private static void assertNormPairs(String[][] pairs) { for (String[] p : pairs) assertEquals(p[0], p[1], GboardRamblerBanglaNormalizer.normalize(p[0], true)); }
    private static void assertNormGuards(String msg, String... valid) { for (String v : valid) assertEquals(msg + v, v, GboardRamblerBanglaNormalizer.normalize(v, true)); }
    private static void assertVoicePairs(String[][] pairs) { for (String[] p : pairs) assertEquals(p[0], p[1], GboardRamblerScriptFix.processVoice(p[0])); }

    @Test public void reportedDifficultBanglaWordsAndCollocationsAreRepaired() {
        assertNormPairs(new String[][]{
                {"সারবভৌমত্তো রক্ষার জন্য শরিনখলা রক্ষাকারী বাহিনীকে লিকেন্স দিতে হবে।",
                        "সার্বভৌমত্ব রক্ষার জন্য শৃঙ্খলা রক্ষাকারী বাহিনীকে লাইসেন্স দিতে হবে।"},
                {"শান্তি শরিনখলা রক্ষার জন্য আইন শরিনখলা রক্ষাকারী",
                        "শান্তি ও শৃঙ্খলা রক্ষার জন্য আইন-শৃঙ্খলা রক্ষাকারী"},
                {"যা যা করা প্রয়োজন টা টা করার লাইসেন্স",
                        "যা যা করা প্রয়োজন, তা করার লাইসেন্স"},
                {"শৃঙ্খলার জন্য লাইসেন্স চাই।", "শৃঙ্খলার জন্য লাইসেন্স চাই।"}
        });
        try {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.singleton("লিকেন্স"));
            assertEquals("লিকেন্স চাই", GboardRamblerBanglaNormalizer.normalize("লিকেন্স চাই", false));
        } finally { GboardRamblerBanglaNormalizer.setUserDictionaryWords(null); }
    }

    @Test public void mixedModeConvertsLeftoverBanglishAndTheReportedName() {
        loadAllAssets(1, 1);
        setMode("bn-XU", "ime_bengali_india_transliteration", 2);
        String raw = "President Ziaur Rahman Bangladesher স্বাধীনতা, অখণ্ডতা ও সারবভৌমত্তো রক্ষার জন্য জীবন দিয়ে গেছেন। Bangladesher শান্তি শরিনখলা রক্ষার জন্য আইন শরিনখলা রক্ষাকারী বাহিনীকে যা যা করা প্রয়োজন টা টা করার লিকেন্স দিতে হবে।";
        String out = GboardRamblerScriptFix.processVoice(raw);
        assertTrue(out, out.contains("প্রেসিডেন্ট জিয়াউর রহমান"));
        assertTrue(out, out.contains("বাংলাদেশের"));
        assertFalse(out, out.contains("Bangladesher") || out.contains("bangladesher"));
        assertTrue(out, out.contains("সার্বভৌমত্ব"));
        assertTrue(out, out.contains("শৃঙ্খলা"));
        assertTrue(out, out.contains("লাইসেন্স"));
        assertFalse(out, out.contains("সারবভৌমত্তো") || out.contains("শরিনখলা") || out.contains("লিকেন্স"));
    }

    @Test public void mixedModeRepairsIssue235FollowUpWithoutRestoringMissingWords() {
        loadAllAssets(1, 1);
        try {
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            String raw = "প্রেসিডেন্ট জিয়াউর রহমান বাংলাদেশের স্বাধীনতা, অখন্নতা ও সার্বভৌমত্ব রক্ষার জন্য জীবন দিয়ে গেছেন। বাংলাদেশের আইন-স্রিনখলা রক্কাকারি বাহিনীকে এদেশের আইন-স্রিনখলা রাখা করার জন্য যা যা করার প্রয়োজন টা করতে দিতে হবে।";
            String expected = "প্রেসিডেন্ট জিয়াউর রহমান বাংলাদেশের স্বাধীনতা, অখণ্ডতা ও সার্বভৌমত্ব রক্ষার জন্য জীবন দিয়ে গেছেন। বাংলাদেশের আইন-শৃঙ্খলা রক্ষাকারী বাহিনীকে এদেশের আইন-শৃঙ্খলা রক্ষা করার জন্য যা যা করার প্রয়োজন, তা করতে দিতে হবে।";
            assertEquals(expected, GboardRamblerScriptFix.processVoice(raw));
            assertEquals(expected, GboardRamblerBanglaNormalizer.normalize(expected, false));
            assertEquals("Please check আইন-শৃঙ্খলা", GboardRamblerScriptFix.processVoice("Please check আইন-স্রিনখলা"));
        } finally { setMode(null, null, 0); }
    }

    @Test public void issue235FollowUpPreservesOrdinaryBanglaAndDictionaryOverrides() {
        assertNormGuards("", "শৃঙ্খলা রাখা জরুরি।", "প্রয়োজনটা বুঝতে হবে।", "এই feature টা রাখা হয়েছে।");
        try {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Arrays.asList("অখন্নতা", "আইন-স্রিনখলা", "রক্কাকারি", "রাখা", "টা"));
            assertNormGuards("Dictionary entry changed: ", "অখন্নতা", "আইন-স্রিনখলা", "রক্কাকারি", "শৃঙ্খলা রাখা করার জন্য", "যা যা করার প্রয়োজন টা করতে দিতে হবে।");
        } finally { GboardRamblerBanglaNormalizer.setUserDictionaryWords(null); }
    }

    @Test public void vowelGlideAndVoiceAsrRepairsWorkAcrossPureBanglaAndMixedModes() {
        loadAllAssets(1, 1);
        try {
            // Pure Bangla (bn-BD and bengali_avro)
            setMode("bn-BD", "bengali_avro", 1);
            assertEquals("শহীদ প্রেসিডেন্ট জিয়াউর রহমান।",
                    GboardRamblerScriptFix.processVoice("শহীদ প্রেসিডেন্ট যিঔর রহমান।"));
            assertEquals("বঙ্গবন্ধু শেখ মুজিবুর রহমান, শহীদ জিয়াউর রহমান।",
                    GboardRamblerScriptFix.processVoice("বঙ্গবন্ধু শেখ মুজিবুর রহমান, শহীদ যিঔর রহমান।"));
            assertEquals("শহীদ জিয়াউর রহমান।",
                    GboardRamblerScriptFix.processVoice("শহীদ যিয়াউর রহমান।"));
            assertEquals("শহীদ জিয়াউর রহমান।",
                    GboardRamblerScriptFix.processVoice("শহীদ জিআউর রহমান।"));
            assertEquals("জিয়াউর রহমান",
                    GboardRamblerScriptFix.processVoice("ziaur রহমান"));
            // Mixed mode (bn-XU)
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertEquals("শহীদ প্রেসিডেন্ট জিয়াউর রহমান।",
                    GboardRamblerScriptFix.processVoice("শহীদ প্রেসিডেন্ট যিঔর রহমান।"));
            assertEquals("শহীদ জিয়াউর রহমান।",
                    GboardRamblerScriptFix.processVoice("শহীদ ziaur রহমান।"));
            assertEquals("জিয়াউরের বক্তব্য।",
                    GboardRamblerScriptFix.processVoice("যিঔরের বক্তব্য।"));
            // General lexicon-verified িআ -> িয়া repair
            assertEquals("দিয়ে", GboardRamblerBanglaLexicon.correctWord("দিয়ে"));
            assertEquals("জিয়া", GboardRamblerBanglaLexicon.correctWord("জিআ"));
            assertEquals("বিয়া", GboardRamblerBanglaLexicon.correctWord("বিআ"));
            // User dictionary override keeps literal input intact
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.singleton("যিঔর"));
            assertEquals("যিঔর", GboardRamblerBanglaNormalizer.normalize("যিঔর", true));
        } finally {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(null);
            setMode(null, null, 0);
        }
    }

    @Test public void issue315DistrictGanjSuffixAndHyphenatedCaseRepairsWork() {
        loadAllAssets(1, 1);
        try {
            assertNormPairs(new String[][]{
                    {"গপালগানয যাও। গপালগানয-এ গিয়ে ঘুরে আসো।", "গোপালগঞ্জ যাও। গোপালগঞ্জে গিয়ে ঘুরে আসো।"},
                    {"গপালগানযে গিয়ে ঘুরে আসো।", "গোপালগঞ্জে গিয়ে ঘুরে আসো।"},
                    {"গোপালগঞ্জ-এ থাকি।", "গোপালগঞ্জে থাকি।"},
                    {"গোপালগঞ্জ-এর মানুষ।", "গোপালগঞ্জের মানুষ।"},
                    {"নারায়নগনজ থেকে সিরাজগনজে যাব।", "নারায়ণগঞ্জ থেকে সিরাজগঞ্জে যাব।"},
                    {"মুন্সিগানয ও কিশোরগনজ এবং হবিগনজ।", "মুন্সিগঞ্জ ও কিশোরগঞ্জ এবং হবিগঞ্জ।"},
                    {"ব্রাহ্মনবাড়িয়া ও লক্ষীপুর এবং পঞ্চগর।", "ব্রাহ্মণবাড়িয়া ও লক্ষ্মীপুর এবং পঞ্চগড়।"},
                    {"ময়মনসিং আর কুরিগ্রাম।", "ময়মনসিংহ আর কুড়িগ্রাম।"}
            });
            // Idempotency
            String fixed = "গোপালগঞ্জ যাও। গোপালগঞ্জে গিয়ে ঘুরে আসো। বাজার করে আসো, পিকনিক খাও, এনজয় করো।";
            assertEquals(fixed, GboardRamblerBanglaNormalizer.normalize(fixed, true));
            // Pure Bangla mode end-to-end on Issue #315 sample
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            String raw = "Oye, গপালগানয যাও। গপালগানয-এ গিয়ে ঘুরে আসো। বাজার করে আসো, picnic খাও, enjoy করো।";
            String pureOut = GboardRamblerScriptFix.processVoice(raw);
            assertTrue(pureOut, pureOut.contains("গোপালগঞ্জ যাও।"));
            assertTrue(pureOut, pureOut.contains("গোপালগঞ্জে গিয়ে ঘুরে আসো।"));
            assertTrue(pureOut, pureOut.contains("পিকনিক"));
            assertTrue(pureOut, pureOut.contains("এনজয়"));
            assertFalse(pureOut, pureOut.contains("গপালগানয"));
            // Mixed mode repairs Bengali spelling while keeping English words
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            String mixOut = GboardRamblerScriptFix.processVoice(raw);
            assertTrue(mixOut, mixOut.contains("গোপালগঞ্জ যাও।"));
            assertTrue(mixOut, mixOut.contains("গোপালগঞ্জে গিয়ে ঘুরে আসো।"));
            assertFalse(mixOut, mixOut.contains("গপালগানয"));
        } finally {
            setMode(null, null, 0);
        }
    }

    @Test public void homeNearAMotionVerbIsRepairedButWaterIsLeftAlone() {
        assertNormPairs(new String[][]{{"বারি যাব", "বাড়ি যাব"}, {"বারি থেকে", "বাড়ি থেকে"}, {"বারি অনেক ঠান্ডা", "বারি অনেক ঠান্ডা"}});
    }

    @Test public void repeatedGeorgeBecomesLoudlyButASingleNameSurvives() {
        assertNormPairs(new String[][]{{"অনেকের জর্জ জর্জ কথা বলছি", "অনেক জোরে জোরে কথা বলছি"}, {"জর্জ আসবে", "জর্জ আসবে"}});
    }

    @Test public void wordBoundedPhraseFixesNeverCorruptCompoundWords() {
        assertNormPairs(new String[][]{
                {"ফোন এখন ভালো চলছে", "ফোন এখন ভালো চলছে"}, {"ফোন এসেছে", "ফোন এসেছে"}, {"কথা তাদের", "কথা তাদের"}, {"কাজ তারা করেছে", "কাজ তারা করেছে"},
                {"নাম তার", "নাম তার"}, {"কিবোর্ড এখন", "কিবোর্ড এখন"}, {"দরবারির সামনে", "দরবারির সামনে"}, {"দরবারিতে যাব", "দরবারিতে যাব"},
                {"ফোন এ", "ফোনে"}, {"কিবোর্ড এ", "কিবোর্ডে"}, {"বারির সামনে", "বাড়ির সামনে"}, {"আগের চে ভালো", "আগের চেয়ে ভালো"}, {"আগের চে।", "আগের চেয়ে।"}
        });
    }

    @Test public void realPhoneAsrContextRepairsFixHomophonesAndEnclitics() {
        assertNormPairs(new String[][]{
                {"অনেকের বানান ভুল আসছে", "অনেক বানান ভুল আসছে"}, {"অনেকের ডিন ধরে", "অনেক দিন ধরে"},
                {"আমি জর্জ কথা বললে পুরোটা কলিন শুনে কিন্তু একটু ফিসফিসায় আসতে কথা বললে পুরোটা কলিন আসে না বাংলা ডিক্টেশন বাংলা কিবরদে।",
                        "আমি জোরে কথা বললে পুরোটা ক্লিন শুনে কিন্তু একটু ফিসফিসায় আস্তে কথা বললে পুরোটা ক্লিন আসে না বাংলা ডিক্টেশন বাংলা কিবোর্ডে।"},
                {"কিছু খন পর খাবো দাব", "কিছুক্ষণ পর খাবো দাবো"}, {"ইংলিশ এ বললে", "ইংলিশে বললে"},
                {"পুরা লেখ তা বাংলা লেখ আসে", "পুরা লেখাটা বাংলা লেখা আসে"}, {"লাস্ট বারের তা", "লাস্ট বারেরটা"}
        });
    }

    @Test public void v32111AccurateAndClauseFinalJoniNaAndAdverbEnclitic() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        assertNormPairs(new String[][]{
                {"একুরেত বাংলা টাইপ করে?", "অ্যাকিউরেট বাংলা টাইপ করে?"}, {"এই লেখাতা পুরোটা বাংলা কিবোর্ড দিয়ে লেখ।", "এই লেখাটা পুরোটা বাংলা কিবোর্ড দিয়ে লেখ।"},
                {"পুরা কথাটা সুন্দর ভাবেই লিখছে", "পুরা কথাটা সুন্দরভাবেই লিখছে"}, {"কেন বুঝে জনি না।", "কেন বুঝে জানি না।"}, {"জনি না আসলে আমি যাব", "জনি না আসলে আমি যাব"}
        });
    }

    @Test public void negativeGuardsPreserveValidHomophoneNamesAndVerbs() {
        assertNormGuards("", "জর্জ আসবে", "জর্জ বলছে", "আমাকে আসতে বলেছে", "অনেকের আগে", "বারি অনেক ঠান্ডা", "ডিন সাহেব", "কলিন আসবে", "বাংলা ভাষায়");
    }

    @Test public void issue285GeminateYaMisspellingIsRepairedInBothModes() {
        loadAllAssets(1, 1);
        assertNormPairs(new String[][]{
                {"Phone-এর কি সমস্সয়া মানে কি ঠিক করতে হবে?", "Phone-এর কি সমস্যা মানে কি ঠিক করতে হবে?"},
                {"সমস্সয়া", "সমস্যা"},
                {"সমস্সয়ার", "সমস্যার"},
                {"সমস্সয়াটা", "সমস্যাটা"},
                {"সমস্সয়াগুলো", "সমস্যাগুলো"},
                {"সমস্সয়ায়", "সমস্যায়"}
        });
        try {
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertEquals("Phone-এর কি সমস্যা মানে কি ঠিক করতে হবে?",
                    GboardRamblerScriptFix.processVoice("Phone-এর কি সমস্সয়া মানে কি ঠিক করতে হবে?"));
        } finally { setMode(null, null, 0); }
        assertEquals("সমস্যা", GboardRamblerBanglaLexicon.correctWord("সমস্সয়া"));
        assertNormPairs(new String[][]{
                {"সমস্সযা", "সমস্যা"}, {"সমস্সা", "সমস্যা"}, {"সমশ্শয়া", "সমস্যা"}, {"সমশ্সয়া", "সমস্যা"},
                {"সমসয়া", "সমস্যা"}, {"অবশ্শ", "অবশ্য"}, {"অবশ্শয়", "অবশ্য"}, {"অবস্সয়", "অবশ্য"},
                {"অবশ্শই", "অবশ্যই"}, {"উদ্দেশ্শ", "উদ্দেশ্য"}, {"উদ্দেস্সয়", "উদ্দেশ্য"},
                {"ভবিস্সৎ", "ভবিষ্যৎ"}, {"ভবিস্সত", "ভবিষ্যৎ"}, {"বক্তব্ব", "বক্তব্য"},
                {"সাহাজ্জ", "সাহায্য"}, {"বিশ্শাস", "বিশ্বাস"}, {"বিস্সাস", "বিশ্বাস"},
                {"আত্তীয়", "আত্মীয়"}, {"আত্তবিশ্বাস", "আত্মবিশ্বাস"}, {"সত্ত", "সত্য"},
                {"সত্তি", "সত্যি"}, {"যোগ্গ", "যোগ্য"}, {"অভ্ভাস", "অভ্যাস"},
                {"কল্ল্যাণ", "কল্যাণ"}, {"সাব্বস্ত", "সাব্যস্ত"}, {"বন্না", "বন্যা"}
        });
        assertNormGuards("Valid word must remain untouched: ", "কন্না");
        try {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.singletonList("সমস্সয়া"));
            assertEquals("সমস্সয়া", GboardRamblerBanglaNormalizer.normalize("সমস্সয়া", true));
        } finally { GboardRamblerBanglaNormalizer.setUserDictionaryWords(null); }
    }

    @Test public void v33UserDictionaryLoanSpellAndTimeSuffixGuardsWork() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        assertTrue(GboardRamblerLoanSpell.isKnownLoanOutput("ইংলিশ") && GboardRamblerLoanSpell.isKnownLoanOutput("ডোন্ট"));
        assertFalse(GboardRamblerLoanSpell.isKnownLoanOutput("অজানা_শব্দ_১২৩"));
        assertEquals("যাচ্ছে", GboardRamblerBanglaNormalizer.normalize("যাচছে", true));
        try { GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.singletonList("যাচছে")); assertEquals("যাচছে", GboardRamblerBanglaNormalizer.normalize("যাচছে", true)); }
        finally { GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet()); }
        String tp = GboardRamblerScriptFix.processVoice("তারা 5pm বা 10:30am-এ আসবে।"); assertTrue(tp.contains("5pm") && tp.contains("10:30am"));
    }

    @Test public void v34StatisticalContextLmPhoneticDecoderAndG2pWorkSystemically() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 85000 && GboardRamblerBanglaLM.loadBlockingForTesting() >= 10000);
        assertNormPairs(new String[][]{
                {"করতে পাড়ে", "করতে পারে"}, {"বুঝতে পাড়ে", "বুঝতে পারে"}, {"লিখতে পাড়ে", "লিখতে পারে"}, {"সাব কিছু ঠিক আছে", "সব কিছু ঠিক আছে"},
                {"আল্লাহর নেম", "আল্লাহর নামে"}, {"বাংলা লেখ হয়েছে", "বাংলা লেখা হয়েছে"}, {"বাংলা লেখ আসবে", "বাংলা লেখা আসবে"},
                {"হে আল তুমি রক্ষা করো", "হে আল্লাহ তুমি রক্ষা করো"}, {"লিখচিলাম", "লিখছিলাম"}, {"যনো", "জন্য"}, {"লকযন", "লোকজন"}
        });
        assertNormGuards("Context LM must preserve: ", "নদীর পাড়ে", "ডিম পাড়ে", "সাব-কমিটি", "সাব এডিটর", "এই লেখাটা পুরোটা বাংলা কিবোর্ড দিয়ে লেখ।",
                "জনি না আসলে আমি যাব", "আল-কুরআন", "আলাদা কথা", "ডিন সাহেব", "কলিন আসবে", "বারি অনেক ঠান্ডা", "মৃতদেহ উদ্ধারে ব্যস্ত");
        assertEquals("পরিবর্তন", GboardRamblerPhoneticDecoder.decode("poriborton", null, null));
        assertEquals("সমাধান", GboardRamblerPhoneticDecoder.decode("somadhan", null, null));
        assertEquals("আউটপুটে", GboardRamblerPhoneticDecoder.decode("outpute", null, null));
        GboardRamblerScriptFix.ensureDictionary();
        assertEquals("কিবোর্ডে", GboardRamblerEnglishG2P.transliterate("keyboarde", GboardRamblerScriptFix.ENGLISH));
        assertEquals("প্রজেক্টের", GboardRamblerEnglishG2P.transliterate("projecter", GboardRamblerScriptFix.ENGLISH));
    }

    @Test public void v35SystemicBanglaAccuracyNfcNuktaAndZeroFalsePositives() throws Exception {
        loadAllAssets(100000, 10000);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertNormGuards("Must preserve valid sentence: ",
                    "আজ সকালে ঘরের মেঝে পরিষ্কার করেছি।", "আমি কাজটা শেষ করে ফেলছি।", "আমাকে জামাটা পরতে হবে।", "তুমি সত্যি কথা বলো।",
                    "এখানে চুপ করে বসো।", "এগুলো সব ভালো আছে।", "তুমি কি ফোনটা ধরনি?", "তুমি কি কাজ করছো?",
                    "পাহাড়ের চূড়ায় উঠতে অনেক সময় লাগে।", "বসও এখনো আসেননি।", "তার শরীর ভালো ছিল না।");
            assertVoicePairs(new String[][]{
                    {"ব্যাক্তিগত কাজ", "ব্যক্তিগত কাজ"}, {"ব্যাবহার করা", "ব্যবহার করা"}, {"ব্যাবসা ভালো", "ব্যবসা ভালো"}, {"ব্যাবস্থা নিতে হবে", "ব্যবস্থা নিতে হবে"},
                    {"আমার খুব ব্যাথা হচ্ছে", "আমার খুব ব্যথা হচ্ছে"}, {"এটা ব্যাতিক্রম ঘটনা", "এটা ব্যতিক্রম ঘটনা"}, {"ব্যাবসার অবস্থা", "ব্যবসার অবস্থা"}, {"খুব জরুরী কাজ", "খুব জরুরি কাজ"},
                    {"সরকারী অফিস", "সরকারি অফিস"}, {"গাড়ীটা নিয়ে আসো", "গাড়িটা নিয়ে আসো"}, {"বাড়ী ফিরে যাও", "বাড়ি ফিরে যাও"}, {"কাহিনীটা সুন্দর", "কাহিনিটা সুন্দর"},
                    {"ষ্টেশনে যাচ্ছি", "স্টেশনে যাচ্ছি"}, {"জিনিষটা দাও", "জিনিসটা দাও"}, {"সে পুরষ্কার পেয়েছে", "সে পুরস্কার পেয়েছে"}, {"দাদীর বাড়ি", "দাদির বাড়ি"},
                    {"টীমের সবাই", "টিমের সবাই"}, {"শিক্ষা প্রসিক্ষনের ব্যবস্থা", "শিক্ষা প্রশিক্ষণের ব্যবস্থা"}, {"সব সিক্ষকরা আসছেন", "সব শিক্ষকরা আসছেন"}, {"আমার সপ্ন ছিল", "আমার স্বপ্ন ছিল"},
                    {"এটা গুরুত্তপুর্ন কথা", "এটা গুরুত্বপূর্ণ কথা"}, {"তার অনেক দায়িত্ত", "তার অনেক দায়িত্ব"}, {"আপনাকে ধন্নবাদ", "আপনাকে ধন্যবাদ"}, {"আমার অনেক কাজ আসে।", "আমার অনেক কাজ আছে।"},
                    {"কত তাকা লাগবে?", "কত টাকা লাগবে?"}, {"আমি অনেক ডিন পর আসলাম।", "আমি অনেক দিন পর আসলাম।"}, {"আমি ভাত খাচি।", "আমি ভাত খাচ্ছি।"}, {"আমি এখন লিখচি।", "আমি এখন লিখছি।"},
                    {"ami pathaiyechi", "আমি পাঠিয়েছি"}, {"ami age jabo", "আমি আগে যাব"}, {"ami take bolbo", "আমি তাকে বলব"}, {"tar nam ki", "তার নাম কি"},
                    {"amar din bhalo", "আমার দিন ভালো"}, {"ami rate jabo", "আমি রাতে যাব"}, {"amar hate taka nei", "আমার হাতে টাকা নেই"}, {"se sob jane", "সে সব জানে"},
                    {"ekhane bose thako", "এখানে বসে থাকো"}, {"ami dine kaj kori", "আমি দিনে কাজ করি"}, {"tumi sore jao", "তুমি সরে যাও"}, {"ami bare bare bolchi", "আমি বারে বারে বলছি"},
                    {"action nite hobe", "অ্যাকশন নিতে হবে"}, {"amar phone er charge", "আমার ফোন এর চার্জ"}, {"allah er name", "আল্লাহ এর নামে"},
                    {"screen ta clean koro", "স্ক্রিনটা ক্লিন করো"}, {"application ta kholo", "অ্যাপ্লিকেশনটা খোলো"}, {"project ta dekho", "প্রজেক্টটা দেখো"},
                    {"onek din por", "অনেক দিন পর"}, {"take care", "টেক কেয়ার"}, {"frame rate", "ফ্রেম রেট"}, {"at this age", "অ্যাট দিস এজ"}
            });
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertVoicePairs(new String[][]{
                    {"Amar phone er charge shesh, tai charge e dilam.", "আমার phone এর charge শেষ, তাই charge এ দিলাম।"},
                    {"Amar rate ghum hoy na.", "আমার রাতে ঘুম হয় না।"}, {"Tumi ekhane bose thako.", "তুমি এখানে বসে থাকো।"}
            });
            File evalFile = findEvalJsonl();
            if (evalFile != null && evalFile.isFile()) {
                int checked = 0;
                try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(evalFile), StandardCharsets.UTF_8))) {
                    for (String line; (line = br.readLine()) != null; ) {
                        int sIdx; if (!line.contains("\"lang\": \"bn\"") || (sIdx = line.indexOf("\"say\": \"")) < 0) continue;
                        int end = line.indexOf("\", \"", sIdx + 8); if (end < 0) continue;
                        String say = line.substring(sIdx + 8, end); checked++;
                        assertEquals("Unexpected gold alteration on: " + say, say, GboardRamblerBanglaNormalizer.normalize(say, true));
                    }
                }
                assertTrue("Expected >= 250 bn eval sentences, checked " + checked, checked >= 250);
            }
        } finally { setMode(null, null, 0); }
    }

    @Test public void v36SystemicMixedModeCompoundG2pAndVoicingFoolproofing() {
        loadAllAssets(0, 0);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertEquals("পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস।", GboardRamblerScriptFix.processVoice("পৌষ মাজ, ফাল্গুন মাজ, চৈত্র মাজ।"));
            String pf = GboardRamblerScriptFix.processVoice("Why isn't there like a foolproof method?"); assertTrue(pf.contains("ফুলপ্রুফ") && !pf.contains("ফুল্প্রুফ"));
            for (String[] g : new String[][]{{"foolproof", "ফুলপ্রুফ"}, {"foolproofing", "ফুলপ্রুফিং"}, {"darkmode", "ডার্কমোড"}, {"autolearn", "অটোলার্ন"}}) assertEquals(g[1], GboardRamblerEnglishG2P.transliterate(g[0], GboardRamblerScriptFix.ENGLISH));
            for (String[] l : new String[][]{{"doors", "ডোরস"}, {"door", "ডোর"}, {"gate", "গেট"}, {"fire", "ফায়ার"}, {"core", "কোর"}, {"ago", "অ্যাগো"}, {"hours", "আওয়ার্স"}, {"release", "রিলিজ"}}) assertEquals(l[1], GboardRamblerLoanSpell.loanTableDirect(l[0]));
            assertNull(GboardRamblerLoanSpell.loanTableDirect("mas")); assertEquals("ভাদ্র", GboardRamblerLoanSpell.banglish("bhadro")); assertEquals("ভদ্র", GboardRamblerLoanSpell.banglish("bhodro"));
            assertNormPairs(new String[][]{
                    {"মানুজ", "মানুষ"}, {"অফিজ", "অফিস"}, {"পুলিজ", "পুলিশ"}, {"বাতাজ", "বাতাস"}, {"আকাজ", "আকাশ"}, {"জেটা", "যেটা"}, {"জেগুলো", "যেগুলো"}, {"পসন্দ", "পছন্দ"},
                    {"আজবে", "আসবে"}, {"আসকে", "আজকে"}, {"বলেস", "বলেছ"}, {"রিলিস", "রিলিজ"}, {"শেজ", "শেষ"}, {"গত মাজের ১০ তারিখে", "গত মাসের ১০ তারিখে"},
                    {"শ্রাবণ, ভদ্র, আশ্বিন", "শ্রাবণ, ভাদ্র, আশ্বিন"}, {"জ্যৈষ্ঠ, আসার, শ্রাবণ", "জ্যৈষ্ঠ, আষাঢ়, শ্রাবণ"},
                    {"দাঁত মাজ", "দাঁত মাজ"}, {"দাঁত মাজে", "দাঁত মাজে"}, {"ভদ্র লোক", "ভদ্র লোক"}, {"আমার আসার কথা", "আমার আসার কথা"}
            });
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertVoicePairs(new String[][]{
                    {"Poush mash, Falgun mash, Choitro mash. 10 mash 10 din.", "পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস। 10 মাস 10 দিন।"},
                    {"So the last one was mixed. To mixed বললাম। To choitro mas, falgoon mas, 10 mas, 10 দিন eta to বাংলায় আসার কথা, eta na এসে English-এ আসলো ken?",
                            "So the last one was mixed. তো mixed বললাম। তো চৈত্র মাস, ফাল্গুন মাস, 10 মাস, 10 দিন এটা তো বাংলায় আসার কথা, এটা না এসে English-এ আসলো কেন?"},
                    {"Boisakh mas, choitro mas, asar mas, falgoon mas. Boisakh, jyoisth, asar, shrabon, ভদ্র, aswin, kartik, agrohayan, poush mas, falgoon, choitro.",
                            "বৈশাখ মাস, চৈত্র মাস, আষাঢ় মাস, ফাল্গুন মাস। বৈশাখ, জ্যৈষ্ঠ, আষাঢ়, শ্রাবণ, ভাদ্র, আশ্বিন, কার্তিক, অগ্রহায়ণ, পৌষ মাস, ফাল্গুন, চৈত্র।"}
            });
            for (String g : new String[]{"To be honest, I like it.", "I met Ken yesterday.", "আমার বন্ধু Ken এসেছে।", "ETA is 5pm.", "I live in Dhaka.",
                    "Hello, কেমন আছো?", "colab notebook", "ChatGPT and OpenAI", "fire alarm", "for sale", "Why isn't there like a foolproof method?"}) assertEquals("Guard altered: " + g, g, GboardRamblerScriptFix.processVoice(g));
        } finally { setMode(null, null, 0); }
    }

    @Test public void v3701RealDevicePureBanglaAndMixedDictationFixes() {
        loadAllAssets(0, 0);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertVoicePairs(new String[][]{
                    {"সে সকালে চলে জে, দুপুরে খাইতে জে আর রাতে ঘুমাইতে জে।", "সে সকালে চলে যায়, দুপুরে খাইতে যায় আর রাতে ঘুমাইতে যায়।"},
                    {"se sokale chole jay, dupure khaite jay, rate ghumaite jay.", "সে সকালে চলে যায়, দুপুরে খাইতে যায়, রাতে ঘুমাইতে যায়।"},
                    {"আ পার্টটা পুরোটা বাংলায় বলছি, দেখা যাক বোঝা যে নাকি।", "এই পার্টটা পুরোটা বাংলায় বলছি, দেখা যাক বোঝা যায় নাকি।"},
                    {"বোঝা জে না।", "বোঝা যায় না।"},
                    {"আ ৩: পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস আর রোজ সকালে দন্ত মাজ ভালো করে।", "এ ৩: পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস আর রোজ সকালে দাঁত মাজ ভালো করে।"},
                    {"আ ৪: আমি ১০০% রাডি, অ্যাজ গুগল খুলবে মডেলটা আবার ফিক্স করব।", "এ ৪: আমি ১০০% রেডি, আজ গুগল কোল্যাবে মডেলটা আবার ফিক্স করব।"},
                    {"ami 100% ready.", "আমি ১০০% রেডি।"},
                    {"If I speak in English on the Bangla keyboard, Google Gboard should fix all of these spellings.", "ইফ আই স্পিক ইন ইংলিশ অন দ্য বাংলা কিবোর্ড, গুগল জিবোর্ড শুড ফিক্স অল অফ দিজ স্পেলিংস।"},
                    {"গুগল গবআরদ শুড ফিক্স অল অফ দিস স্পেলিং।", "গুগল জিবোর্ড শুড ফিক্স অল অফ দিস স্পেলিং।"},
                    {"Google Colab bhalo.", "গুগল কোল্যাব ভালো।"}, {"বাংলা টাইপিংএর বানান সবই ঠিক।", "বাংলা টাইপিংয়ের বানান সবই ঠিক।"},
                    {"আ পুরো পার্টটা ঠিকমতো আসতেছে না।", "এই পুরো পার্টটা ঠিকমতো আসতেছে না।"},
                    {"ইট শুড কাম অ্যাজ ইন ফোনেটিক্যাল বাংলা।", "ইট শুড কাম অ্যাজ ইন ফোনেটিক্যাল বাংলা।"},
                    {"বাংলা ফনেটিকস অ্যাজ ওয়েল রাইট নাউ, রাইট?", "বাংলা ফোনেটিকস অ্যাজ ওয়েল রাইট নাও, রাইট?"}
            });
            assertNormGuards("", "জে কে রাউলিং", "বোঝা যে কত কঠিন");
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertVoicePairs(new String[][]{
                    {"এখন বাংলা ar English সবকিছু সুন্দরভাবে মিশিয়ে বলছি, দেখা যাক কতটুকু ঠিক hay.", "এখন বাংলা আর English সবকিছু সুন্দরভাবে মিশিয়ে বলছি, দেখা যাক কতটুকু ঠিক হয়।"},
                    {"আগের চেয়ে much better, কিন্তু কিছু problem এখনও miss হায়ি গেছে, এগুলো ঠিক করতে হবে।", "আগের চেয়ে much better, কিন্তু কিছু problem এখনও miss হয়ে গেছে, এগুলো ঠিক করতে হবে।"},
                    {"আমার laptop-a Google Colab open করে 2026 saler update-টা test করবো।", "আমার laptop-এ Google Colab open করে 2026 সালের update-টা test করবো।"},
                    {"প্রথম সেন্টেন্সটা পুরোটাই বাংলায় বললাম। Second sentence is completely in English to check switching. আর থার্ড sentence bangla ar english একসাথে mix করে বলছি যাতে বোঝা যায় long paragraph-এ ki hay.",
                            "প্রথম সেন্টেন্সটা পুরোটাই বাংলায় বললাম। Second sentence is completely in English to check switching. আর থার্ড sentence bangla আর english একসাথে mix করে বলছি যাতে বোঝা যায় long paragraph-এ কি হয়।"}
            });
            for (String g : new String[]{"Farmers dry hay in summer.", "AR glasses are getting lighter.", "Please check my GitHub pull request before deploying the final release today.", "Second sentence is completely in English to check switching."}) assertEquals("Mixed guard altered: " + g, g, GboardRamblerScriptFix.processVoice(g));
        } finally { setMode(null, null, 0); }
    }

    @Test public void v3710ProductionAccuracyMixedAcronymsG2pMorphophonemicsAndGuards() {
        loadAllAssets(145000, 30000);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertVoicePairs(new String[][]{
                    {"What do you want?", "হোয়াট ডু ইউ ওয়ান্ট?"}, {"I don't know his name.", "আই ডোন্ট নো হিজ নেম।"}, {"I am going to take a break.", "আই অ্যাম গোয়িং টু টেক এ ব্রেক।"},
                    {"I am a boy.", "আই অ্যাম এ বয়।"}, {"wouldn't", "উডন্ট"}, {"shouldn't", "শুডন্ট"}, {"we're", "উইয়ার"}, {"they're", "দেয়ার"}, {"let's", "লেটস"},
                    {"Google's", "গুগলস"}, {"I don\u2019t know his name.", "আই ডোন্ট নো হিজ নেম।"}, {"was", "ওয়াজ"}, {"has", "হ্যাজ"}, {"does", "ডাজ"}, {"goes", "গোজ"},
                    {"codes", "কোডস"}, {"bytes", "বাইটস"}, {"files", "ফাইলস"}, {"active", "অ্যাক্টিভ"}, {"service", "সার্ভিস"}, {"neural", "নিউরাল"}, {"draw", "ড্র"},
                    {"launch", "লঞ্চ"}, {"bundle", "বান্ডল"}, {"widget", "উইজেট"}, {"quick", "কুইক"}, {"unique", "ইউনিক"}, {"embed", "এমবেড"}, {"align", "অ্যালাইন"},
                    {"coder", "কোডার"}, {"careful", "কেয়ারফুল"}, {"pagination", "প্যাজিনেশন"}, {"array", "অ্যারে"}, {"key", "কি"}, {"pour", "পোর"}, {"teen", "টিন"},
                    {"1. প্রথম", "১. প্রথম"}, {"ami diyechi", "আমি দিয়েছি"}, {"eta mota", "এটা মোটা"}, {"perfect", "পারফেক্ট"}, {"if", "ইফ"},
                    {"এলাকায় বিদ্যুৎের সমস্যা কমেছে।", "এলাকায় বিদ্যুতের সমস্যা কমেছে।"}, {"এলাকায় বিদ্যুতের সমস্যা কমেছে।", "এলাকায় বিদ্যুতের সমস্যা কমেছে।"}
            });
            assertTrue(GboardRamblerScriptFix.processVoice("ami to test korbo.").contains("আমি তো টেস্ট"));
            for (String[] g : new String[][]{{"widget", "উইজেট"}, {"quick", "কুইক"}, {"switch", "সুইচ"}, {"wide", "ওয়াইড"}, {"clickable", "ক্লিকেবল"}, {"updatable", "আপডেটেবল"}, {"quotation", "কোটেশন"}}) assertEquals(g[1], GboardRamblerEnglishG2P.transliterate(g[0], GboardRamblerScriptFix.ENGLISH));
            assertFalse(GboardRamblerEnglishG2P.transliterate("samples", GboardRamblerScriptFix.ENGLISH).contains("প্লস"));
            assertNormPairs(new String[][]{{"১. প্রথম", "১. প্রথম"}, {"মিটিংএর", "মিটিংয়ের"}, {"মিটিংএ", "মিটিংয়ে"}, {"বিদ্যুৎের", "বিদ্যুতের"}, {"বিদ্যুৎে", "বিদ্যুতে"}, {"ভালের", "ভালোর"}});
            assertNormGuards("Context LM must preserve valid sentence: ", "ঘুমাইতে খাইতেছে পারতেছে নিতেছি হইতেছি খাইলাম পাঠাইছি বানাইতেছি।", "সে দরজা খোলে না।",
                    "হাতে নতুন ঘড়ি পরেছি।", "পরীক্ষায় পাস করেছি।", "রেলগাড়ি এক ঘণ্টা দেরি করে আসছে, তাই অপেক্ষা করছি।",
                    "আমরা সকালে বের হয়ে দুপুরের আগেই পৌঁছে যাব, তাই রাস্তায় খাওয়া লাগবে না।", "এই গানটা mp3 ফরম্যাটে সেভ করা আছে।");
            assertEquals("এ ৪: আমি ১০০% রেডি, আজ গুগল কোল্যাবে মডেলটা আবার ফিক্স করব।", GboardRamblerScriptFix.processVoice(GboardRamblerScriptFix.processVoice("আ ৪: আমি ১০০% রাডি, অ্যাজ গুগল খুলবে মডেলটা আবার ফিক্স করব।")));
            String nsu = GboardRamblerScriptFix.processVoice("ami jabo.Tumi asho"); assertTrue(nsu.contains("আমি") && nsu.contains("তুমি"));
            assertFalse(GboardRamblerScriptFix.processVoice("done.It works").contains("done.It"));

            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            String m1 = GboardRamblerScriptFix.processVoice("Ami new dark mode update test korbo."); assertTrue(m1.startsWith("আমি new dark mode update test ") && m1.contains("করব"));
            assertVoicePairs(new String[][]{
                    {"Amar phone er battery low.", "আমার phone এর battery low."}, {"New dark mode feature ta test korte hobe.", "New dark mode feature টা test করতে হবে।"},
                    {"Meeting er pore ami jabo.", "Meeting এর পরে আমি যাব।"}, {"Or nam ki?", "ওর নাম কি?"}, {"আমি https://example.com/ta দেখব", "আমি https://example.com/ta দেখব"},
                    {"আমি @ta কে বলব", "আমি @ta কে বলব"}, {"আমি #ta দেখলাম", "আমি #ta দেখলাম"}, {"আমি info@ta.com এ পাঠালাম", "আমি info@ta.com এ পাঠালাম"}
            });
            String ota = GboardRamblerScriptFix.processVoice("Ami OTA update dibo."); assertTrue(ota.contains("আমি") && ota.contains("OTA"));
            String dao = GboardRamblerScriptFix.processVoice("Ami DAO pattern use korbo."); assertTrue(dao.contains("আমি") && dao.contains("DAO"));
            assertTrue(GboardRamblerScriptFix.processVoice("JAR file ta pathao.").startsWith("JAR file টা "));
            String alp = GboardRamblerScriptFix.processVoice("এই V37.0.1 আর 500mg আর mp3 আর H2O ঠিক আছে।");
            for (String code : new String[]{"V37.0.1", "500mg", "mp3", "H2O"}) assertTrue(alp.contains(code));
            String enc = GboardRamblerScriptFix.processVoice("এই update-i আর feature-o আর project-der কাজ।"); assertTrue(enc.contains("update-ই") && enc.contains("feature-ও") && enc.contains("project-দের"));
            for (String g : new String[]{
                    "T-shirt টা কোথায় কিনেছ? দাম কত ছিল?", "grocery list টা লিখে রাখো, বাজারে গিয়ে দেখব।", "train মিস হয়ে গেল, তাই পরে যাব।",
                    "এই feature টা সম্পূর্ণ opt-in রাখা হয়েছে।", "আমি git diff দেখে সব change verify করেছি।", "Repo link হলো https://github.com/muhib-karim/Rambler-Bangla এখানে দেখো।",
                    "সকাল 8:30am এ standup meeting হবে।", "CHECK OTA", "TEST OTA UPDATE", "DOWNLOAD NEW OTA UPDATE NOW", "CHECK YOUR ETA", "AWS AMI ID", "USE DAO",
                    "Send your email, or name.", "Wear a cap, or hat.", "Walk a block, or mile.", "Or name five animals.", "Or sob quietly.", "Or char arrays.",
                    "Keep it face-to-face, end-to-end, up-to-date, and avoid a double-take.", "He is a good coder who knows embed and pagination."}) assertEquals("Mixed guard altered: " + g, g, GboardRamblerScriptFix.processVoice(g));
        } finally { setMode(null, null, 0); }
    }

    @Test public void v3801LiveBanglaAndMixedDictationRegressionsAndZeroFpGuards() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting(); GboardRamblerLoanRepair.loadBlockingForTesting(); GboardRamblerBanglaLM.preload();
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            String wm = GboardRamblerScriptFix.processVoice("This looks much worse, man."); assertTrue(wm.contains("ম্যান") && !wm.contains(", মান"));
            String ot = GboardRamblerScriptFix.processVoice("এতো কনফিউজিং option toption দিয়ে কি হইল?"); assertTrue(ot.contains("অপশন টপশন") && !ot.contains("তপ্তিওন"));
            String lu = GboardRamblerScriptFix.processVoice("trying to load UP"); assertTrue(lu.contains("লোড আপ") && !lu.contains("ইউপি"));
            String th = GboardRamblerScriptFix.processVoice("this Bangla thingy"); assertTrue(th.contains("থিংগি") && !th.contains("থিংয়"));
            assertVoicePairs(new String[][]{
                    {"এতো কনফিউজিং অপশন তপ্তিওন দিয়ে কি হইল?", "এতো কনফিউজিং অপশন টপশন দিয়ে কি হইল?"}, {"ট্রায়িং টু লোড ইউপি।", "ট্রায়িং টু লোড আপ।"}, {"এই বাংলা থিংয়।", "এই বাংলা থিংগি।"},
                    {"এখন কি আগের চেয়ে বেতার ইংলিশ বলতেছে নাকি?", "এখন কি আগের চেয়ে বেটার ইংলিশ বলতেছে নাকি?"}, {"বেতার বানানো ভুল আসছে।", "বেটার বানানো ভুল আসছে।"},
                    {"বাংলাদেশ বেতার কেন্দ্র থেকে অনুষ্ঠান প্রচার হচ্ছে।", "বাংলাদেশ বেতার কেন্দ্র থেকে অনুষ্ঠান প্রচার হচ্ছে।"}, {"বেতার তরঙ্গ অনেক দূর যায়।", "বেতার তরঙ্গ অনেক দূর যায়।"},
                    {"স্বাধীন বাংলা বেতার ছিল মুক্তিযুদ্ধের কণ্ঠস্বর।", "স্বাধীন বাংলা বেতার ছিল মুক্তিযুদ্ধের কণ্ঠস্বর।"}, {"আমাদের বাসায় একটা বেতার ছিল।", "আমাদের বাসায় একটা বেতার ছিল।"},
                    {"আগের বেতার এখন বাজে না।", "আগের বেতার এখন বাজে না।"}, {"অনেক বেতার স্টেশন বন্ধ হয়ে গেছে।", "অনেক বেতার স্টেশন বন্ধ হয়ে গেছে।"},
                    {"চট্টগ্রাম বেতার কাজ করছে না।", "চট্টগ্রাম বেতার কাজ করছে না।"}, {"কলকাতা থেকে বেতার শোনা যেত।", "কলকাতা থেকে বেতার শোনা যেত।"}, {"আমি মান রাখব।", "আমি মান রাখব।"}
            });
            String tech = GboardRamblerScriptFix.processVoice("এই GPU এবং ML ভালো কাজ করে।"); assertTrue(tech.contains("জিপিইউ") && tech.contains("এমএল"));
            setMode("bn-XU", "ime_bengali_bangladesh_transliteration", 2);
            String mb = GboardRamblerScriptFix.processVoice("It doesn't look good and bujhtasi না কেমন কাজ করতেছে, ভালো না খারাপ না কি হচ্ছে।");
            assertTrue(mb.startsWith("It doesn't look good and ") && !mb.contains("bujhtasi") && (mb.contains("বুঝতাছি") || mb.contains("বুঝতাসি") || mb.contains("বুঝতেছি")));
            assertEquals("It looks much worse, man.", GboardRamblerScriptFix.processVoice("It looks much worse, man."));
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertNormPairs(new String[][]{{"তো ব্যাঙলাউ তো মোটামুটি পুরোটাই বুঝতেছে।", "তো বাংলাও তো মোটামুটি পুরোটাই বুঝতেছে।"}, {"পুরত বাংলা লিখতেছি।", "পুরোটা বাংলা লিখতেছি।"}});
            setMode("bn-XU", "ime_bengali_bangladesh_transliteration", 2);
            assertTrue(GboardRamblerScriptFix.processVoice("Dekha jakh English Bangla mix keyboard how accurately and understands everything.").startsWith("দেখা যাক English Bangla mix keyboard"));
        } finally { setMode(null, null, 0); }
    }

    @Test public void spaceSeparatedGonjRepairsAndTinyAsrMixedLoansRestore() {
        loadAllAssets(1, 1);
        assertNormPairs(new String[][]{
                {"গপালগানয এ গিয়ে ঘুরে আসো", "গোপালগঞ্জে গিয়ে ঘুরে আসো"},
                {"গোপালগঞ্জ এর মানুষ", "গোপালগঞ্জের মানুষ"},
                {"সিরাজগঞ্জ এ যাব", "সিরাজগঞ্জে যাব"},
                {"গপালগানয যাও", "গোপালগঞ্জ যাও"},
                {"নারা\u09dfনগঞ্জ", "নারায়ণগঞ্জ"},
                {"গোপালগঞ্জ এখন", "গোপালগঞ্জ এখন"},
                {"গোপালগঞ্জ এরকম", "গোপালগঞ্জ এরকম"},
                {"পিক্নিক খাও, এনজোয় করো", "পিকনিক খাও, এনজয় করো"}
        });
        String mixed = GboardRamblerLoanSpell.restoreOfflineMixedLoans(
                "আজকের অফিসে নতুন প্রজেক্ট নিয়ে মিটিং আছে ফাইনাল ফাইলটা ইমেইল করে দিও।");
        assertTrue(mixed, mixed.contains("office এ") && mixed.contains("project")
                && mixed.contains("meeting") && mixed.contains("final")
                && mixed.contains("file টা") && mixed.contains("email"));
        String fun = GboardRamblerLoanSpell.restoreOfflineMixedLoans("পিকনিক খাও, এনজয় করো।");
        assertEquals("picnic খাও, enjoy করো।", fun);
    }

    @Test public void issue333VoiceRepairsAndZeroFalsePositives() {
        loadAllAssets(1, 1);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            String raw = "দ্দপ আড্ডা করতে চ্যান, উপরের আপ্তই ব্যবহার করে দেখতে পারেন। du0du7 সালেও আমার সর করা উপরের কিবোর্ড পুষ্টি এখনো সবার জন্য অনেক কাজে আসবে। জিবোর্ড এর চেয়েও অনেক ভালো টাইপিং এক্সপেরিয়েন্স পাওয়া যায়, আসা করি।";
            String expected = "ডিডিপি বাড্ডা করতে চান, উপরের অ্যাপটি ব্যবহার করে দেখতে পারেন। ২০২৭ সালেও আমার শেয়ার করা উপরের কিবোর্ড পোস্টটি এখনো সবার জন্য অনেক কাজে আসবে। জিবোর্ডের চেয়েও অনেক ভালো টাইপিং এক্সপেরিয়েন্স পাওয়া যায়, আশা করি।";
            assertEquals(expected, GboardRamblerScriptFix.processVoice(raw));

            // Vowelless acronym & garbled/spoken years
            assertEquals("ডিডিপি", GboardRamblerScriptFix.processVoice("ddp"));
            assertEquals("২০২৬", GboardRamblerScriptFix.processVoice("du0du6"));
            assertEquals("২০২৭ সালেও", GboardRamblerScriptFix.processVoice("দুই হাজার সাতাশ সালেও"));
            assertEquals("১৯৭১ সালে", GboardRamblerScriptFix.processVoice("উনিশশো একাত্তর সালে"));

            // Mixed mode preserves ASCII digits for repaired year token
            setMode("bn-XU", "ime_bengali_india_transliteration", 2);
            assertEquals("2026 সালেও", GboardRamblerScriptFix.processVoice("du0du6 সালেও"));

            // Zero false-positive guards
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            assertNormGuards("Issue #333 guard altered: ",
                    "বন্ধুদের সাথে আড্ডা দিচ্ছি।",
                    "জ্যাকি চ্যান ভালো অভিনেতা।",
                    "চ্যানেল সাবস্ক্রাইব করো।",
                    "দুধের সর খেতে ভালো।",
                    "পুষ্টি সমৃদ্ধ খাবার খাও।",
                    "বাড়ি আসা যাওয়া করি।",
                    "আমার আসার কথা ছিল।",
                    "বৃষ্টি আসা দরকার।");
            for (String code : new String[]{"v2.1.0", "mp4", "h264"}) {
                assertEquals(code, GboardRamblerScriptFix.processVoice(code));
            }

            // User dictionary overrides keep literal input intact
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Arrays.asList("দ্দপ", "আপ্তই", "চ্যান"));
            assertNormGuards("User dict override altered: ", "দ্দপ", "আপ্তই", "করতে চ্যান");
        } finally {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(null);
            setMode(null, null, 0);
        }
    }

    @Test public void issue337VoiceRepairsAndZeroFalsePositives() {
        loadAllAssets(1, 1);
        try {
            setMode("bn-BD", "ime_bengali_bangladesh", 1);
            String rawComma = "আমার ঢুক, কষ্ট, আনন্দ, বেদনা সবকিছুর কোথায় আমি ডিডিপি বাড্ডা পরিবারে বলতে ছাই।";
            String expectedComma = "আমার দুঃখ, কষ্ট, আনন্দ, বেদনা সবকিছুর কথা আমি ডিডিপি বাড্ডা পরিবারে বলতে চাই।";
            assertEquals(expectedComma, GboardRamblerScriptFix.processVoice(rawComma));

            String rawDash = "আমার ঢুক, কষ্ট, আনন্দ, বেদনা - সবকিছুর কোথায় আমি ডিডিপি বাড্ডা পরিবারে বলতে ছাই।";
            String expectedDash = "আমার দুঃখ, কষ্ট, আনন্দ, বেদনা - সবকিছুর কথা আমি ডিডিপি বাড্ডা পরিবারে বলতে চাই।";
            assertEquals(expectedDash, GboardRamblerScriptFix.processVoice(rawDash));

            String rawNoPunct = "আমার ঢুক কষ্ট আনন্দ বেদনা সবকিছুর কোথায় আমি ডিডিপি বাড্ডা পরিবারে বলতে ছাই";
            assertEquals("আমার দুঃখ কষ্ট আনন্দ বেদনা সবকিছুর কথা আমি ডিডিপি বাড্ডা পরিবারে বলতে চাই",
                    GboardRamblerBanglaNormalizer.normalize(rawNoPunct, true));
            String repairedNoPunct = GboardRamblerBanglaNormalizer.normalizeInternal(rawNoPunct, true, true);
            assertTrue("Expected repaired words and Dari in auto-punctuated output: " + repairedNoPunct,
                    repairedNoPunct.contains("দুঃখ") && repairedNoPunct.contains("সবকিছুর কথা")
                            && repairedNoPunct.endsWith("বলতে চাই।"));
            assertFalse("Auto-punct must not keep ASR slips or '?': " + repairedNoPunct,
                    repairedNoPunct.contains("ঢুক") || repairedNoPunct.contains("কোথায়")
                            || repairedNoPunct.contains("ছাই") || repairedNoPunct.contains("?"));

            assertNormPairs(new String[][]{
                    {"আমার ঢুক লাগছে।", "আমার দুঃখ লাগছে।"},
                    {"খুব ঢুক পেলাম।", "খুব দুঃখ পেলাম।"},
                    {"ঢুক, কষ্ট", "দুঃখ, কষ্ট"},
                    {"একটা কোথায় বলতে চাই।", "একটা কথা বলতে চাই।"},
                    {"মনের কোথায় বলব।", "মনের কথা বলব।"},
                    {"তোমার সাথে দেখা করতে ছাই।", "তোমার সাথে দেখা করতে চাই।"},
                    {"আমি বিচার ছাই।", "আমি বিচার চাই।"}
            });

            // Zero false-positive guards
            assertNormGuards("Issue #337 guard altered: ",
                    "ভেতরে ঢুক।",
                    "তুই ঘরে ঢুক।",
                    "তাড়াতাড়ি রুমে ঢুক।",
                    "আমার ঘরে ঢুক।",
                    "তাড়াতাড়ি ঢুক, হবে না দেরি।",
                    "এবার ঢুক, কষ্ট হবে না।",
                    "ঘরে আলো বাতাস ঢুকছে।",
                    "আমার কলম কোথায়?",
                    "দরজার চাবি কোথায় রেখেছ?",
                    "ভাই বাসা কোথায় আমি জানিনা",
                    "তুমি এখন কোথায় আছো?",
                    "ভালো কোথায় পাওয়া যায়?",
                    "সত্যি কোথায় গেছো?",
                    "মনের কোথায় লুকিয়ে আছো?",
                    "আমার কোথায় ব্যথা করছে?",
                    "তুমি কোথায় বলো?",
                    "আগুনের ছাই উড়ছে।",
                    "পুড়ে ছাই হয়ে গেল।",
                    "সিগারেটের ছাই ফেলো।",
                    "ছাই রঙের শার্টটা ভালো।",
                    "হাতে ছাই লেগেছে।",
                    "চুলাতে ছাই জমেছে।",
                    "আমি ছাই রঙ পছন্দ করি।",
                    "আমি ছাই দিয়ে বাসন মাজি।",
                    "সার তৈরি করতে ছাই ব্যবহার করি।",
                    "কী ছাই লিখছ?");
            // Verify fixContextualKothayToKotha preserves locative obligation questions directly
            // (independent of the pre-existing RBLM v5 confusable edge when assets are loaded).
            assertEquals("আমার কোথায় বলতে হবে?",
                    GboardRamblerBanglaNormalizer.fixContextualKothayToKotha("আমার কোথায় বলতে হবে?"));

            // User dictionary overrides keep literal words intact
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Arrays.asList("ঢুক", "কোথায়", "ছাই"));
            assertNormGuards("Issue #337 user dict override altered: ",
                    "আমার ঢুক লাগছে।",
                    "সবকিছুর কোথায় বলতে চাই।",
                    "বলতে ছাই।");
        } finally {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(null);
            setMode(null, null, 0);
        }
    }

    private static File findEvalJsonl() {
        for (File d = new File(".").getAbsoluteFile(), c; d != null; d = d.getParentFile()) { c = new File(d, "tests/dictation/bangla_eval.jsonl"); if (c.isFile()) return c; }
        return null;
    }
}
