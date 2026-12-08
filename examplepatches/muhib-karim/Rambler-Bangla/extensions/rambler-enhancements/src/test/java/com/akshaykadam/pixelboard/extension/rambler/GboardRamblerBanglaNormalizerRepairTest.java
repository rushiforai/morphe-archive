package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Pattern repairs for transcriptions that produce a valid but unintended Bengali word.
 * Each rule fires only where the written form cannot be what was spoken, so ordinary speech
 * containing the same word is left alone.
 */
public final class GboardRamblerBanglaNormalizerRepairTest {
    @Test
    public void homeNearAMotionVerbIsRepairedButWaterIsLeftAlone() {
        assertEquals("বাড়ি যাব", GboardRamblerBanglaNormalizer.normalize("বারি যাব", true));
        assertEquals("বাড়ি থেকে", GboardRamblerBanglaNormalizer.normalize("বারি থেকে", true));
        // "বারি" on its own can genuinely mean water and must survive untouched.
        assertEquals("বারি অনেক ঠান্ডা", GboardRamblerBanglaNormalizer.normalize("বারি অনেক ঠান্ডা", true));
    }

    @Test
    public void repeatedGeorgeBecomesLoudlyButASingleNameSurvives() {
        assertEquals("অনেক জোরে জোরে কথা বলছি",
                GboardRamblerBanglaNormalizer.normalize("অনেকের জর্জ জর্জ কথা বলছি", true));
        // A single genuine "জর্জ" (a name) is not a pattern and is preserved.
        assertEquals("জর্জ আসবে", GboardRamblerBanglaNormalizer.normalize("জর্জ আসবে", true));
    }

    @Test
    public void wordBoundedPhraseFixesNeverCorruptCompoundWords() {
        assertEquals("ফোন এখন ভালো চলছে",
                GboardRamblerBanglaNormalizer.normalize("ফোন এখন ভালো চলছে", true));
        assertEquals("ফোন এসেছে", GboardRamblerBanglaNormalizer.normalize("ফোন এসেছে", true));
        assertEquals("কথা তাদের", GboardRamblerBanglaNormalizer.normalize("কথা তাদের", true));
        assertEquals("কাজ তারা করেছে",
                GboardRamblerBanglaNormalizer.normalize("কাজ তারা করেছে", true));
        assertEquals("নাম তার", GboardRamblerBanglaNormalizer.normalize("নাম তার", true));
        assertEquals("কিবোর্ড এখন", GboardRamblerBanglaNormalizer.normalize("কিবোর্ড এখন", true));
        assertEquals("দরবারির সামনে", GboardRamblerBanglaNormalizer.normalize("দরবারির সামনে", true));
        assertEquals("দরবারিতে যাব", GboardRamblerBanglaNormalizer.normalize("দরবারিতে যাব", true));

        assertEquals("ফোনে", GboardRamblerBanglaNormalizer.normalize("ফোন এ", true));
        assertEquals("কিবোর্ডে", GboardRamblerBanglaNormalizer.normalize("কিবোর্ড এ", true));
        assertEquals("বাড়ির সামনে", GboardRamblerBanglaNormalizer.normalize("বারির সামনে", true));
        assertEquals("আগের চেয়ে ভালো",
                GboardRamblerBanglaNormalizer.normalize("আগের চে ভালো", true));
        assertEquals("আগের চেয়ে।", GboardRamblerBanglaNormalizer.normalize("আগের চে।", true));
    }

    @Test
    public void realPhoneAsrContextRepairsFixHomophonesAndEnclitics() {
        assertEquals("অনেক বানান ভুল আসছে",
                GboardRamblerBanglaNormalizer.normalize("অনেকের বানান ভুল আসছে", true));
        assertEquals("অনেক দিন ধরে",
                GboardRamblerBanglaNormalizer.normalize("অনেকের ডিন ধরে", true));
        String speechOut = GboardRamblerBanglaNormalizer.normalize(
                "আমি জর্জ কথা বললে পুরোটা কলিন শুনে কিন্তু একটু ফিসফিসায় আসতে কথা বললে পুরোটা কলিন আসে না বাংলা ডিক্টেশন বাংলা কিবরদে।",
                true);
        assertEquals(
                "আমি জোরে কথা বললে পুরোটা ক্লিন শুনে কিন্তু একটু ফিসফিসায় আস্তে কথা বললে পুরোটা ক্লিন আসে না বাংলা ডিক্টেশন বাংলা কিবোর্ডে।",
                speechOut);
        assertEquals("কিছুক্ষণ পর খাবো দাবো",
                GboardRamblerBanglaNormalizer.normalize("কিছু খন পর খাবো দাব", true));
        assertEquals("ইংলিশে বললে",
                GboardRamblerBanglaNormalizer.normalize("ইংলিশ এ বললে", true));
        assertEquals("পুরা লেখাটা বাংলা লেখা আসে",
                GboardRamblerBanglaNormalizer.normalize("পুরা লেখ তা বাংলা লেখ আসে", true));
        assertEquals("লাস্ট বারেরটা",
                GboardRamblerBanglaNormalizer.normalize("লাস্ট বারের তা", true));
    }

    @Test
    public void v32111AccurateAndClauseFinalJoniNaAndAdverbEnclitic() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        assertEquals("অ্যাকিউরেট বাংলা টাইপ করে?",
                GboardRamblerBanglaNormalizer.normalize("একুরেত বাংলা টাইপ করে?", true));
        assertEquals("এই লেখাটা পুরোটা বাংলা কিবোর্ড দিয়ে লেখ।",
                GboardRamblerBanglaNormalizer.normalize("এই লেখাতা পুরোটা বাংলা কিবোর্ড দিয়ে লেখ।", true));
        assertEquals("পুরা কথাটা সুন্দরভাবেই লিখছে",
                GboardRamblerBanglaNormalizer.normalize("পুরা কথাটা সুন্দর ভাবেই লিখছে", true));
        assertEquals("কেন বুঝে জানি না।",
                GboardRamblerBanglaNormalizer.normalize("কেন বুঝে জনি না।", true));
        // Genuine subject name "জনি" before a non-clause-ending predicate stays intact.
        assertEquals("জনি না আসলে আমি যাব",
                GboardRamblerBanglaNormalizer.normalize("জনি না আসলে আমি যাব", true));
    }

    @Test
    public void negativeGuardsPreserveValidHomophoneNamesAndVerbs() {
        for (String valid : new String[] {
                "জর্জ আসবে",
                "জর্জ বলছে",
                "আমাকে আসতে বলেছে",
                "অনেকের আগে",
                "বারি অনেক ঠান্ডা",
                "ডিন সাহেব",
                "কলিন আসবে",
                "বাংলা ভাষায়"
        }) {
            assertEquals(valid, GboardRamblerBanglaNormalizer.normalize(valid, true));
        }
    }

    @Test
    public void v33UserDictionaryLoanSpellAndTimeSuffixGuardsWork() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        assertEquals(true, GboardRamblerLoanSpell.isKnownLoanOutput("ইংলিশ"));
        assertEquals(true, GboardRamblerLoanSpell.isKnownLoanOutput("ডোন্ট"));
        assertEquals(false, GboardRamblerLoanSpell.isKnownLoanOutput("অজানা_শব্দ_১২৩"));

        // Lexicon normally repairs যাচছে -> যাচ্ছে, unless protected by user dictionary.
        assertEquals("যাচ্ছে", GboardRamblerBanglaNormalizer.normalize("যাচছে", true));
        try {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(
                    java.util.Collections.singletonList("যাচছে"));
            assertEquals("যাচছে", GboardRamblerBanglaNormalizer.normalize("যাচছে", true));
        } finally {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(java.util.Collections.<String>emptySet());
        }

        String timePreserved = GboardRamblerScriptFix.processVoice("তারা 5pm বা 10:30am-এ আসবে।");
        org.junit.Assert.assertTrue("TIME_SUFFIX 5pm must stay intact: " + timePreserved,
                timePreserved.contains("5pm"));
        org.junit.Assert.assertTrue("TIME_SUFFIX 10:30am must stay intact: " + timePreserved,
                timePreserved.contains("10:30am"));
    }

    @Test
    public void v34StatisticalContextLmPhoneticDecoderAndG2pWorkSystemically() {
        org.junit.Assert.assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 85000);
        org.junit.Assert.assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10000);

        // Statistical Context LM positives
        assertEquals("করতে পারে", GboardRamblerBanglaNormalizer.normalize("করতে পাড়ে", true));
        assertEquals("বুঝতে পারে", GboardRamblerBanglaNormalizer.normalize("বুঝতে পাড়ে", true));
        assertEquals("লিখতে পারে", GboardRamblerBanglaNormalizer.normalize("লিখতে পাড়ে", true));
        assertEquals("সব কিছু ঠিক আছে", GboardRamblerBanglaNormalizer.normalize("সাব কিছু ঠিক আছে", true));
        assertEquals("আল্লাহর নামে", GboardRamblerBanglaNormalizer.normalize("আল্লাহর নেম", true));
        assertEquals("বাংলা লেখা হয়েছে", GboardRamblerBanglaNormalizer.normalize("বাংলা লেখ হয়েছে", true));
        assertEquals("বাংলা লেখা আসবে", GboardRamblerBanglaNormalizer.normalize("বাংলা লেখ আসবে", true));
        assertEquals("হে আল্লাহ তুমি রক্ষা করো",
                GboardRamblerBanglaNormalizer.normalize("হে আল তুমি রক্ষা করো", true));

        // Context LM negative guards (with LM explicitly loaded)
        for (String valid : new String[] {
                "নদীর পাড়ে",
                "ডিম পাড়ে",
                "সাব-কমিটি",
                "সাব এডিটর",
                "এই লেখাটা পুরোটা বাংলা কিবোর্ড দিয়ে লেখ।",
                "জনি না আসলে আমি যাব",
                "আল-কুরআন",
                "আলাদা কথা",
                "ডিন সাহেব",
                "কলিন আসবে",
                "বারি অনেক ঠান্ডা",
                "মৃতদেহ উদ্ধারে ব্যস্ত"
        }) {
            assertEquals("Context LM must preserve: " + valid,
                    valid, GboardRamblerBanglaNormalizer.normalize(valid, true));
        }

        // Whole-144K morphological recovery
        assertEquals("লিখছিলাম", GboardRamblerBanglaNormalizer.normalize("লিখচিলাম", true));
        assertEquals("জন্য", GboardRamblerBanglaNormalizer.normalize("যনো", true));
        assertEquals("লোকজন", GboardRamblerBanglaNormalizer.normalize("লকযন", true));

        // Lexicon-guided Phonetic Beam Decoder
        assertEquals("পরিবর্তন", GboardRamblerPhoneticDecoder.decode("poriborton", null, null));
        assertEquals("সমাধান", GboardRamblerPhoneticDecoder.decode("somadhan", null, null));
        assertEquals("আউটপুটে", GboardRamblerPhoneticDecoder.decode("outpute", null, null));

        // Rule-based English G2P + <English stem> + <Bengali suffix> hybrids
        GboardRamblerScriptFix.ensureDictionary();
        assertEquals("কিবোর্ডে",
                GboardRamblerEnglishG2P.transliterate("keyboarde", GboardRamblerScriptFix.ENGLISH));
        assertEquals("প্রজেক্টের",
                GboardRamblerEnglishG2P.transliterate("projecter", GboardRamblerScriptFix.ENGLISH));
    }

    @Test
    public void v35SystemicBanglaAccuracyNfcNuktaAndZeroFalsePositives() throws Exception {
        org.junit.Assert.assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 100000);
        org.junit.Assert.assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 10000);
        org.junit.Assert.assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000);
        org.junit.Assert.assertTrue(GboardRamblerLoanSpell.banglishTableSize() >= 24000);
        GboardRamblerScriptFix.ensureDictionary();

        try {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;

            // Preserve valid everyday words & idioms with zero false-positive corruptions
            for (String valid : new String[] {
                    "আজ সকালে ঘরের মেঝে পরিষ্কার করেছি।",
                    "আমি কাজটা শেষ করে ফেলছি।",
                    "আমাকে জামাটা পরতে হবে।",
                    "তুমি সত্যি কথা বলো।",
                    "এখানে চুপ করে বসো।",
                    "এগুলো সব ভালো আছে।",
                    "তুমি কি ফোনটা ধরনি?",
                    "তুমি কি কাজ করছো?",
                    "পাহাড়ের চূড়ায় উঠতে অনেক সময় লাগে।",
                    "বসও এখনো আসেননি।",
                    "তার শরীর ভালো ছিল না।"
            }) {
                assertEquals("Must preserve valid sentence: " + valid,
                        valid, GboardRamblerBanglaNormalizer.normalize(valid, true));
            }

            // Extra-া after jofola, modern Bangla Academy spellings (+ inflections), conjunct omissions, & colloquial verbs
            String[][] spellingFixes = {
                {"ব্যাক্তিগত কাজ", "ব্যক্তিগত কাজ"},
                {"ব্যাবহার করা", "ব্যবহার করা"},
                {"ব্যাবসা ভালো", "ব্যবসা ভালো"},
                {"ব্যাবস্থা নিতে হবে", "ব্যবস্থা নিতে হবে"},
                {"আমার খুব ব্যাথা হচ্ছে", "আমার খুব ব্যথা হচ্ছে"},
                {"এটা ব্যাতিক্রম ঘটনা", "এটা ব্যতিক্রম ঘটনা"},
                {"ব্যাবসার অবস্থা", "ব্যবসার অবস্থা"},
                {"খুব জরুরী কাজ", "খুব জরুরি কাজ"},
                {"সরকারী অফিস", "সরকারি অফিস"},
                {"গাড়ীটা নিয়ে আসো", "গাড়িটা নিয়ে আসো"},
                {"বাড়ী ফিরে যাও", "বাড়ি ফিরে যাও"},
                {"কাহিনীটা সুন্দর", "কাহিনিটা সুন্দর"},
                {"ষ্টেশনে যাচ্ছি", "স্টেশনে যাচ্ছি"},
                {"জিনিষটা দাও", "জিনিসটা দাও"},
                {"সে পুরষ্কার পেয়েছে", "সে পুরস্কার পেয়েছে"},
                {"দাদীর বাড়ি", "দাদির বাড়ি"},
                {"টীমের সবাই", "টিমের সবাই"},
                {"শিক্ষা প্রসিক্ষনের ব্যবস্থা", "শিক্ষা প্রশিক্ষণের ব্যবস্থা"},
                {"সব সিক্ষকরা আসছেন", "সব শিক্ষকরা আসছেন"},
                {"আমার সপ্ন ছিল", "আমার স্বপ্ন ছিল"},
                {"এটা গুরুত্তপুর্ন কথা", "এটা গুরুত্বপূর্ণ কথা"},
                {"তার অনেক দায়িত্ত", "তার অনেক দায়িত্ব"},
                {"আপনাকে ধন্নবাদ", "আপনাকে ধন্যবাদ"},
                {"আমার অনেক কাজ আসে।", "আমার অনেক কাজ আছে।"},
                {"কত তাকা লাগবে?", "কত টাকা লাগবে?"},
                {"আমি অনেক ডিন পর আসলাম।", "আমি অনেক দিন পর আসলাম।"},
                {"আমি ভাত খাচি।", "আমি ভাত খাচ্ছি।"},
                {"আমি এখন লিখচি।", "আমি এখন লিখছি।"},
            };
            for (String[] pair : spellingFixes) {
                assertEquals(pair[0], pair[1], GboardRamblerScriptFix.processVoice(pair[0]));
            }

            // NFC nukta decoding & English-Banglish collision disambiguation in Pure Bangla
            String[][] banglishCollisions = {
                {"ami pathaiyechi", "আমি পাঠিয়েছি"},
                {"ami age jabo", "আমি আগে যাব"},
                {"ami take bolbo", "আমি তাকে বলব"},
                {"tar nam ki", "তার নাম কি"},
                {"amar din bhalo", "আমার দিন ভালো"},
                {"ami rate jabo", "আমি রাতে যাব"},
                {"amar hate taka nei", "আমার হাতে টাকা নেই"},
                {"se sob jane", "সে সব জানে"},
                {"ekhane bose thako", "এখানে বসে থাকো"},
                {"ami dine kaj kori", "আমি দিনে কাজ করি"},
                {"tumi sore jao", "তুমি সরে যাও"},
                {"ami bare bare bolchi", "আমি বারে বারে বলছি"},
                {"action nite hobe", "অ্যাকশন নিতে হবে"},
                {"amar phone er charge", "আমার ফোন এর চার্জ"},
                {"allah er name", "আল্লাহ এর নামে"},
                {"screen ta clean koro", "স্ক্রিনটা ক্লিন করো"},
                {"application ta kholo", "অ্যাপ্লিকেশনটা খোলো"},
                {"project ta dekho", "প্রজেক্টটা দেখো"},
                {"onek din por", "অনেক দিন পর"},
                {"take care", "টেক কেয়ার"},
                {"frame rate", "ফ্রেম রেট"},
                {"at this age", "অ্যাট দিস এজ"},
            };
            for (String[] pair : banglishCollisions) {
                assertEquals(pair[0], pair[1], GboardRamblerScriptFix.processVoice(pair[0]));
            }

            // Mixed mode (abc -> বাংলা): tai/er/collision fixes inside Bangla clauses
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;
            assertEquals("আমার phone এর charge শেষ, তাই charge এ দিলাম।",
                    GboardRamblerScriptFix.processVoice("Amar phone er charge shesh, tai charge e dilam."));
            assertEquals("আমার রাতে ঘুম হয় না।",
                    GboardRamblerScriptFix.processVoice("Amar rate ghum hoy na."));
            assertEquals("তুমি এখানে বসে থাকো।",
                    GboardRamblerScriptFix.processVoice("Tumi ekhane bose thako."));

            // Exhaustive zero-false-positive sweep across all bn sentences in tests/dictation/bangla_eval.jsonl
            java.io.File evalFile = findEvalJsonl();
            if (evalFile != null && evalFile.isFile()) {
                int checked = 0;
                try (java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(
                                new java.io.FileInputStream(evalFile),
                                java.nio.charset.StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (!line.contains("\"lang\": \"bn\"")) {
                            continue;
                        }
                        int sIdx = line.indexOf("\"say\": \"");
                        if (sIdx < 0) {
                            continue;
                        }
                        int start = sIdx + 8;
                        int end = line.indexOf("\", \"", start);
                        if (end < 0) {
                            continue;
                        }
                        String say = line.substring(start, end);
                        checked++;
                        String out = GboardRamblerBanglaNormalizer.normalize(say, true);
                        assertEquals("Unexpected gold alteration on: " + say, say, out);
                    }
                }
                org.junit.Assert.assertTrue("Expected >= 250 bn eval sentences, checked " + checked, checked >= 250);
            }
        } finally {
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    @Test
    public void v36SystemicMixedModeCompoundG2pAndVoicingFoolproofing() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        GboardRamblerBanglaLM.loadBlockingForTesting();
        GboardRamblerLoanSpell.loanTableSize();
        GboardRamblerLoanSpell.banglishTableSize();
        GboardRamblerScriptFix.ensureDictionary();

        try {
            // Pure Bangla calendar, voicing & compound English G2P
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;

            assertEquals("পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস।",
                    GboardRamblerScriptFix.processVoice("পৌষ মাজ, ফাল্গুন মাজ, চৈত্র মাজ।"));

            String pureFoolproof = GboardRamblerScriptFix.processVoice("Why isn't there like a foolproof method?");
            org.junit.Assert.assertTrue("Expected ফুলপ্রুফ in: " + pureFoolproof, pureFoolproof.contains("ফুলপ্রুফ"));
            org.junit.Assert.assertFalse("Unexpected conjunct ফুল্প্রুফ in: " + pureFoolproof, pureFoolproof.contains("ফুল্প্রুফ"));

            assertEquals("ফুলপ্রুফ", GboardRamblerEnglishG2P.transliterate("foolproof", GboardRamblerScriptFix.ENGLISH));
            assertEquals("ফুলপ্রুফিং", GboardRamblerEnglishG2P.transliterate("foolproofing", GboardRamblerScriptFix.ENGLISH));
            assertEquals("ডার্কমোড", GboardRamblerEnglishG2P.transliterate("darkmode", GboardRamblerScriptFix.ENGLISH));
            assertEquals("অটোলার্ন", GboardRamblerEnglishG2P.transliterate("autolearn", GboardRamblerScriptFix.ENGLISH));

            assertEquals("ডোরস", GboardRamblerLoanSpell.loanTableDirect("doors"));
            assertEquals("ডোর", GboardRamblerLoanSpell.loanTableDirect("door"));
            assertEquals("গেট", GboardRamblerLoanSpell.loanTableDirect("gate"));
            assertEquals("ফায়ার", GboardRamblerLoanSpell.loanTableDirect("fire"));
            assertEquals("কোর", GboardRamblerLoanSpell.loanTableDirect("core"));
            assertEquals("অ্যাগো", GboardRamblerLoanSpell.loanTableDirect("ago"));
            assertEquals("আওয়ার্স", GboardRamblerLoanSpell.loanTableDirect("hours"));
            assertEquals("রিলিজ", GboardRamblerLoanSpell.loanTableDirect("release"));
            org.junit.Assert.assertNull(GboardRamblerLoanSpell.loanTableDirect("mas"));
            assertEquals("ভাদ্র", GboardRamblerLoanSpell.banglish("bhadro"));
            assertEquals("ভদ্র", GboardRamblerLoanSpell.banglish("bhodro"));

            String[][] voicingPairs = {
                {"মানুজ", "মানুষ"}, {"অফিজ", "অফিস"}, {"পুলিজ", "পুলিশ"}, {"বাতাজ", "বাতাস"},
                {"আকাজ", "আকাশ"}, {"জেটা", "যেটা"}, {"জেগুলো", "যেগুলো"}, {"পসন্দ", "পছন্দ"},
                {"আজবে", "আসবে"}, {"আসকে", "আজকে"}, {"বলেস", "বলেছ"}, {"রিলিস", "রিলিজ"}, {"শেজ", "শেষ"}
            };
            for (String[] pair : voicingPairs) {
                assertEquals(pair[0], pair[1], GboardRamblerBanglaNormalizer.normalize(pair[0], true));
            }

            assertEquals("গত মাসের ১০ তারিখে", GboardRamblerBanglaNormalizer.normalize("গত মাজের ১০ তারিখে", true));
            assertEquals("শ্রাবণ, ভাদ্র, আশ্বিন", GboardRamblerBanglaNormalizer.normalize("শ্রাবণ, ভদ্র, আশ্বিন", true));
            assertEquals("জ্যৈষ্ঠ, আষাঢ়, শ্রাবণ", GboardRamblerBanglaNormalizer.normalize("জ্যৈষ্ঠ, আসার, শ্রাবণ", true));
            assertEquals("দাঁত মাজ", GboardRamblerBanglaNormalizer.normalize("দাঁত মাজ", true));
            assertEquals("দাঁত মাজে", GboardRamblerBanglaNormalizer.normalize("দাঁত মাজে", true));
            assertEquals("ভদ্র লোক", GboardRamblerBanglaNormalizer.normalize("ভদ্র লোক", true));
            assertEquals("আমার আসার কথা", GboardRamblerBanglaNormalizer.normalize("আমার আসার কথা", true));

            // Mixed mode (abc -> বাংলা): user calendar/particle utterances & strict English guards
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;

            assertEquals("পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস। 10 মাস 10 দিন।",
                    GboardRamblerScriptFix.processVoice("Poush mash, Falgun mash, Choitro mash. 10 mash 10 din."));
            assertEquals("So the last one was mixed. তো mixed বললাম। তো চৈত্র মাস, ফাল্গুন মাস, 10 মাস, 10 দিন এটা তো বাংলায় আসার কথা, এটা না এসে English-এ আসলো কেন?",
                    GboardRamblerScriptFix.processVoice("So the last one was mixed. To mixed বললাম। To choitro mas, falgoon mas, 10 mas, 10 দিন eta to বাংলায় আসার কথা, eta na এসে English-এ আসলো ken?"));
            assertEquals("বৈশাখ মাস, চৈত্র মাস, আষাঢ় মাস, ফাল্গুন মাস। বৈশাখ, জ্যৈষ্ঠ, আষাঢ়, শ্রাবণ, ভাদ্র, আশ্বিন, কার্তিক, অগ্রহায়ণ, পৌষ মাস, ফাল্গুন, চৈত্র।",
                    GboardRamblerScriptFix.processVoice("Boisakh mas, choitro mas, asar mas, falgoon mas. Boisakh, jyoisth, asar, shrabon, ভদ্র, aswin, kartik, agrohayan, poush mas, falgoon, choitro."));

            String[] mixedGuards = {
                "To be honest, I like it.",
                "I met Ken yesterday.",
                "আমার বন্ধু Ken এসেছে।",
                "ETA is 5pm.",
                "I live in Dhaka.",
                "Hello, কেমন আছো?",
                "colab notebook",
                "ChatGPT and OpenAI",
                "fire alarm",
                "for sale",
                "Why isn't there like a foolproof method?"
            };
            for (String guard : mixedGuards) {
                assertEquals("Guard altered: " + guard, guard, GboardRamblerScriptFix.processVoice(guard));
            }
        } finally {
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    @Test
    public void v3701RealDevicePureBanglaAndMixedDictationFixes() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        GboardRamblerBanglaLM.loadBlockingForTesting();
        GboardRamblerLoanSpell.loanTableSize();
        GboardRamblerLoanSpell.banglishTableSize();
        GboardRamblerScriptFix.ensureDictionary();

        try {
            // 1. Pure Bangla (বাংলা) real-device regressions (A1-A5 + spontaneous dictation)
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;

            // jay -> যায় (both Romanized and Bengali ASR জে/যে slips), while preserving standalone name জে
            assertEquals("সে সকালে চলে যায়, দুপুরে খাইতে যায় আর রাতে ঘুমাইতে যায়।",
                    GboardRamblerScriptFix.processVoice("সে সকালে চলে জে, দুপুরে খাইতে জে আর রাতে ঘুমাইতে জে।"));
            assertEquals("সে সকালে চলে যায়, দুপুরে খাইতে যায়, রাতে ঘুমাইতে যায়।",
                    GboardRamblerScriptFix.processVoice("se sokale chole jay, dupure khaite jay, rate ghumaite jay."));
            assertEquals("এই পার্টটা পুরোটা বাংলায় বলছি, দেখা যাক বোঝা যায় নাকি।",
                    GboardRamblerScriptFix.processVoice("আ পার্টটা পুরোটা বাংলায় বলছি, দেখা যাক বোঝা যে নাকি।"));
            assertEquals("বোঝা যায় না।", GboardRamblerScriptFix.processVoice("বোঝা জে না।"));
            assertEquals("জে কে রাউলিং", GboardRamblerBanglaNormalizer.normalize("জে কে রাউলিং", true));
            assertEquals("বোঝা যে কত কঠিন", GboardRamblerBanglaNormalizer.normalize("বোঝা যে কত কঠিন", true));

            // Calendar + দন্ত মাজ -> দাঁত মাজ, রাডি -> রেডি, অ্যাজ -> আজ, গুগল খুলবে মডেলটা -> গুগল কোল্যাবে মডেলটা
            assertEquals("এ ৩: পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস আর রোজ সকালে দাঁত মাজ ভালো করে।",
                    GboardRamblerScriptFix.processVoice("আ ৩: পৌষ মাস, ফাল্গুন মাস, চৈত্র মাস আর রোজ সকালে দন্ত মাজ ভালো করে।"));
            assertEquals("এ ৪: আমি ১০০% রেডি, আজ গুগল কোল্যাবে মডেলটা আবার ফিক্স করব।",
                    GboardRamblerScriptFix.processVoice("আ ৪: আমি ১০০% রাডি, অ্যাজ গুগল খুলবে মডেলটা আবার ফিক্স করব।"));
            assertEquals("আমি ১০০% রেডি।",
                    GboardRamblerScriptFix.processVoice("ami 100% ready."));

            // gboard -> জিবোর্ড, colab/colabe -> কোল্যাব/কোল্যাবে, টাইপিংএর -> টাইপিংয়ের, আ পুরো -> এই পুরো
            assertEquals("ইফ আই স্পিক ইন ইংলিশ অন দ্য বাংলা কিবোর্ড, গুগল জিবোর্ড শুড ফিক্স অল অফ দিজ স্পেলিংস।",
                    GboardRamblerScriptFix.processVoice("If I speak in English on the Bangla keyboard, Google Gboard should fix all of these spellings."));
            assertEquals("গুগল জিবোর্ড শুড ফিক্স অল অফ দিস স্পেলিং।",
                    GboardRamblerScriptFix.processVoice("গুগল গবআরদ শুড ফিক্স অল অফ দিস স্পেলিং।"));
            assertEquals("গুগল কোল্যাব ভালো।", GboardRamblerScriptFix.processVoice("Google Colab bhalo."));
            assertEquals("বাংলা টাইপিংয়ের বানান সবই ঠিক।",
                    GboardRamblerScriptFix.processVoice("বাংলা টাইপিংএর বানান সবই ঠিক।"));
            assertEquals("এই পুরো পার্টটা ঠিকমতো আসতেছে না।",
                    GboardRamblerScriptFix.processVoice("আ পুরো পার্টটা ঠিকমতো আসতেছে না।"));
            // English-in-Bangla idioms with অ্যাজ must stay অ্যাজ (not আজ)
            assertEquals("ইট শুড কাম অ্যাজ ইন ফোনেটিক্যাল বাংলা।",
                    GboardRamblerScriptFix.processVoice("ইট শুড কাম অ্যাজ ইন ফোনেটিক্যাল বাংলা।"));
            assertEquals("বাংলা ফোনেটিকস অ্যাজ ওয়েল রাইট নাও, রাইট?",
                    GboardRamblerScriptFix.processVoice("বাংলা ফনেটিকস অ্যাজ ওয়েল রাইট নাউ, রাইট?"));

            // 2. Mixed Bangla + English (abc -> বাংলা) real-device regressions (B1-B5)
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;

            assertEquals("এখন বাংলা আর English সবকিছু সুন্দরভাবে মিশিয়ে বলছি, দেখা যাক কতটুকু ঠিক হয়।",
                    GboardRamblerScriptFix.processVoice("এখন বাংলা ar English সবকিছু সুন্দরভাবে মিশিয়ে বলছি, দেখা যাক কতটুকু ঠিক hay."));
            assertEquals("আগের চেয়ে much better, কিন্তু কিছু problem এখনও miss হয়ে গেছে, এগুলো ঠিক করতে হবে।",
                    GboardRamblerScriptFix.processVoice("আগের চেয়ে much better, কিন্তু কিছু problem এখনও miss হায়ি গেছে, এগুলো ঠিক করতে হবে।"));
            assertEquals("আমার laptop-এ Google Colab open করে 2026 সালের update-টা test করবো।",
                    GboardRamblerScriptFix.processVoice("আমার laptop-a Google Colab open করে 2026 saler update-টা test করবো।"));
            assertEquals("Please check my GitHub pull request before deploying the final release today.",
                    GboardRamblerScriptFix.processVoice("Please check my GitHub pull request before deploying the final release today."));
            assertEquals("প্রথম সেন্টেন্সটা পুরোটাই বাংলায় বললাম। Second sentence is completely in English to check switching. আর থার্ড sentence bangla আর english একসাথে mix করে বলছি যাতে বোঝা যায় long paragraph-এ কি হয়।",
                    GboardRamblerScriptFix.processVoice("প্রথম সেন্টেন্সটা পুরোটাই বাংলায় বললাম। Second sentence is completely in English to check switching. আর থার্ড sentence bangla ar english একসাথে mix করে বলছি যাতে বোঝা যায় long paragraph-এ ki hay."));

            // Strict English guards in Mixed mode (hay, AR, pure English sentences stay untouched)
            for (String guard : new String[] {
                    "Farmers dry hay in summer.",
                    "AR glasses are getting lighter.",
                    "Please check my GitHub pull request before deploying the final release today.",
                    "Second sentence is completely in English to check switching."
            }) {
                assertEquals("Mixed guard altered: " + guard, guard, GboardRamblerScriptFix.processVoice(guard));
            }
        } finally {
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    @Test
    public void v3710ProductionAccuracyMixedAcronymsG2pMorphophonemicsAndGuards() {
        org.junit.Assert.assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 145000);
        org.junit.Assert.assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 30000);
        org.junit.Assert.assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000);
        org.junit.Assert.assertTrue(GboardRamblerLoanSpell.banglishTableSize() >= 24000);
        GboardRamblerScriptFix.ensureDictionary();

        try {
            // 1. Pure Bangla (বাংলা): English sentences, contractions, G2P, morphophonemics, BD colloquial verbs
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;

            assertEquals("হোয়াট ডু ইউ ওয়ান্ট?",
                    GboardRamblerScriptFix.processVoice("What do you want?"));
            assertEquals("আই ডোন্ট নো হিজ নেম।",
                    GboardRamblerScriptFix.processVoice("I don't know his name."));
            assertEquals("আই অ্যাম গোয়িং টু টেক এ ব্রেক।",
                    GboardRamblerScriptFix.processVoice("I am going to take a break."));
            assertEquals("আই অ্যাম এ বয়।",
                    GboardRamblerScriptFix.processVoice("I am a boy."));
            String amiToTest = GboardRamblerScriptFix.processVoice("ami to test korbo.");
            org.junit.Assert.assertTrue("Expected 'আমি তো টেস্ট' in: " + amiToTest,
                    amiToTest.contains("আমি তো টেস্ট"));

            // Contractions & possessives (straight + curly apostrophe)
            assertEquals("উডন্ট", GboardRamblerScriptFix.processVoice("wouldn't"));
            assertEquals("শুডন্ট", GboardRamblerScriptFix.processVoice("shouldn't"));
            assertEquals("উইয়ার", GboardRamblerScriptFix.processVoice("we're"));
            assertEquals("দেয়ার", GboardRamblerScriptFix.processVoice("they're"));
            assertEquals("লেটস", GboardRamblerScriptFix.processVoice("let's"));
            assertEquals("গুগলস", GboardRamblerScriptFix.processVoice("Google's"));
            assertEquals("আই ডোন্ট নো হিজ নেম।",
                    GboardRamblerScriptFix.processVoice("I don\u2019t know his name."));

            // Voiced vowel+/z/ loanwords + audited G2P & loanword phonology
            String[][] pureLoans = {
                {"was", "ওয়াজ"}, {"has", "হ্যাজ"}, {"does", "ডাজ"}, {"goes", "গোজ"},
                {"codes", "কোডস"}, {"bytes", "বাইটস"}, {"files", "ফাইলস"},
                {"active", "অ্যাক্টিভ"}, {"service", "সার্ভিস"}, {"neural", "নিউরাল"},
                {"draw", "ড্র"}, {"launch", "লঞ্চ"}, {"bundle", "বান্ডল"},
                {"widget", "উইজেট"}, {"quick", "কুইক"}, {"unique", "ইউনিক"},
                {"embed", "এমবেড"}, {"align", "অ্যালাইন"}, {"coder", "কোডার"},
                {"careful", "কেয়ারফুল"}, {"pagination", "প্যাজিনেশন"},
                {"array", "অ্যারে"}, {"key", "কি"}, {"pour", "পোর"}, {"teen", "টিন"}
            };
            for (String[] pair : pureLoans) {
                assertEquals("Pure Bangla loanword " + pair[0], pair[1],
                        GboardRamblerScriptFix.processVoice(pair[0]));
            }

            // Direct G2P checks: w+i/qu+i short vs long, derivational suffixes (-able/-ible), C-les plurals
            assertEquals("উইজেট", GboardRamblerEnglishG2P.transliterate("widget", GboardRamblerScriptFix.ENGLISH));
            assertEquals("কুইক", GboardRamblerEnglishG2P.transliterate("quick", GboardRamblerScriptFix.ENGLISH));
            assertEquals("সুইচ", GboardRamblerEnglishG2P.transliterate("switch", GboardRamblerScriptFix.ENGLISH));
            assertEquals("ওয়াইড", GboardRamblerEnglishG2P.transliterate("wide", GboardRamblerScriptFix.ENGLISH));
            assertEquals("ক্লিকেবল", GboardRamblerEnglishG2P.transliterate("clickable", GboardRamblerScriptFix.ENGLISH));
            assertEquals("আপডেটেবল", GboardRamblerEnglishG2P.transliterate("updatable", GboardRamblerScriptFix.ENGLISH));
            assertEquals("কোটেশন", GboardRamblerEnglishG2P.transliterate("quotation", GboardRamblerScriptFix.ENGLISH));
            String g2pSamples = GboardRamblerEnglishG2P.transliterate("samples", GboardRamblerScriptFix.ENGLISH);
            org.junit.Assert.assertFalse("C-les must not emit conjunct প্লস: " + g2pSamples,
                    g2pSamples.contains("প্লস"));

            // Numbered lists stay '.' (never '।'), morphophonemics, BD colloquial verbs, diyechi/mota
            assertEquals("১. প্রথম", GboardRamblerBanglaNormalizer.normalize("১. প্রথম", true));
            assertEquals("১. প্রথম", GboardRamblerScriptFix.processVoice("1. প্রথম"));
            assertEquals("মিটিংয়ের", GboardRamblerBanglaNormalizer.normalize("মিটিংএর", true));
            assertEquals("মিটিংয়ে", GboardRamblerBanglaNormalizer.normalize("মিটিংএ", true));
            assertEquals("বিদ্যুতের", GboardRamblerBanglaNormalizer.normalize("বিদ্যুৎের", true));
            assertEquals("বিদ্যুতে", GboardRamblerBanglaNormalizer.normalize("বিদ্যুৎে", true));
            assertEquals("ভালোর", GboardRamblerBanglaNormalizer.normalize("ভালের", true));

            String bdVerbs = "ঘুমাইতে খাইতেছে পারতেছে নিতেছি হইতেছি খাইলাম পাঠাইছি বানাইতেছি।";
            assertEquals(bdVerbs, GboardRamblerBanglaNormalizer.normalize(bdVerbs, true));
            assertEquals("আমি দিয়েছি", GboardRamblerScriptFix.processVoice("ami diyechi"));
            assertEquals("এটা মোটা", GboardRamblerScriptFix.processVoice("eta mota"));

            // BanglaBERT-calibrated Context LM negative guards (0.00% FP on valid minimal pairs & orthography)
            for (String lmTrap : new String[] {
                    "সে দরজা খোলে না।",
                    "হাতে নতুন ঘড়ি পরেছি।",
                    "পরীক্ষায় পাস করেছি।",
                    "রেলগাড়ি এক ঘণ্টা দেরি করে আসছে, তাই অপেক্ষা করছি।",
                    "আমরা সকালে বের হয়ে দুপুরের আগেই পৌঁছে যাব, তাই রাস্তায় খাওয়া লাগবে না।",
                    "এই গানটা mp3 ফরম্যাটে সেভ করা আছে।"
            }) {
                assertEquals("Context LM must preserve valid sentence: " + lmTrap,
                        lmTrap, GboardRamblerBanglaNormalizer.normalize(lmTrap, true));
            }
            assertEquals("পারফেক্ট", GboardRamblerScriptFix.processVoice("perfect"));
            assertEquals("ইফ", GboardRamblerScriptFix.processVoice("if"));
            assertEquals("এলাকায় বিদ্যুতের সমস্যা কমেছে।",
                    GboardRamblerScriptFix.processVoice("এলাকায় বিদ্যুৎের সমস্যা কমেছে।"));
            // Idempotency checks on morphophonemic & curated-loanword inflected forms
            assertEquals("এলাকায় বিদ্যুতের সমস্যা কমেছে।",
                    GboardRamblerScriptFix.processVoice("এলাকায় বিদ্যুতের সমস্যা কমেছে।"));
            assertEquals("এ ৪: আমি ১০০% রেডি, আজ গুগল কোল্যাবে মডেলটা আবার ফিক্স করব।",
                    GboardRamblerScriptFix.processVoice(
                            GboardRamblerScriptFix.processVoice("আ ৪: আমি ১০০% রাডি, অ্যাজ গুগল খুলবে মডেলটা আবার ফিক্স করব।")));

            // Missing-space TitleCase after period must NOT be frozen as a URL
            String noSpaceUrl = GboardRamblerScriptFix.processVoice("ami jabo.Tumi asho");
            org.junit.Assert.assertTrue("ami jabo.Tumi asho must convert both sides: " + noSpaceUrl,
                    noSpaceUrl.contains("আমি") && noSpaceUrl.contains("তুমি"));
            String titleCaseDot = GboardRamblerScriptFix.processVoice("done.It works");
            org.junit.Assert.assertFalse("done.It must not freeze as protected URL: " + titleCaseDot,
                    titleCaseDot.contains("done.It"));

            // 2. Mixed mode (abc -> বাংলা): English-heavy clauses, acronyms, Or nam ki?, enclitics, URL/handle guards
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;

            String mix1 = GboardRamblerScriptFix.processVoice("Ami new dark mode update test korbo.");
            org.junit.Assert.assertTrue("Mixed English-heavy clause: " + mix1,
                    mix1.startsWith("আমি new dark mode update test ") && mix1.contains("করব"));
            assertEquals("আমার phone এর battery low.",
                    GboardRamblerScriptFix.processVoice("Amar phone er battery low."));
            assertEquals("New dark mode feature টা test করতে হবে।",
                    GboardRamblerScriptFix.processVoice("New dark mode feature ta test korte hobe."));
            assertEquals("Meeting এর পরে আমি যাব।",
                    GboardRamblerScriptFix.processVoice("Meeting er pore ami jabo."));
            assertEquals("ওর নাম কি?", GboardRamblerScriptFix.processVoice("Or nam ki?"));

            // ALL-CAPS acronyms stay English in both mixed clauses AND ALL-CAPS English clauses
            String otaMix = GboardRamblerScriptFix.processVoice("Ami OTA update dibo.");
            org.junit.Assert.assertTrue("OTA must stay acronym: " + otaMix,
                    otaMix.contains("আমি") && otaMix.contains("OTA"));
            String daoMix = GboardRamblerScriptFix.processVoice("Ami DAO pattern use korbo.");
            org.junit.Assert.assertTrue("DAO must stay acronym: " + daoMix,
                    daoMix.contains("আমি") && daoMix.contains("DAO"));
            String jarMix = GboardRamblerScriptFix.processVoice("JAR file ta pathao.");
            org.junit.Assert.assertTrue("JAR must stay acronym: " + jarMix,
                    jarMix.startsWith("JAR file টা "));

            // Protected spans (V37.0.1, 500mg, mp3, H2O, URLs/handles/hashtags with /ta or @ta)
            assertEquals("আমি https://example.com/ta দেখব",
                    GboardRamblerScriptFix.processVoice("আমি https://example.com/ta দেখব"));
            assertEquals("আমি @ta কে বলব",
                    GboardRamblerScriptFix.processVoice("আমি @ta কে বলব"));
            assertEquals("আমি #ta দেখলাম",
                    GboardRamblerScriptFix.processVoice("আমি #ta দেখলাম"));
            assertEquals("আমি info@ta.com এ পাঠালাম",
                    GboardRamblerScriptFix.processVoice("আমি info@ta.com এ পাঠালাম"));
            String alphanumMix = GboardRamblerScriptFix.processVoice("এই V37.0.1 আর 500mg আর mp3 আর H2O ঠিক আছে।");
            for (String code : new String[] {"V37.0.1", "500mg", "mp3", "H2O"}) {
                org.junit.Assert.assertTrue("Protected alphanum " + code + " in: " + alphanumMix,
                        alphanumMix.contains(code));
            }

            // Enclitics (update-i, feature-o, project-der) vs English hyphenated compounds
            String enclMix = GboardRamblerScriptFix.processVoice("এই update-i আর feature-o আর project-der কাজ।");
            org.junit.Assert.assertTrue("Expected update-ই, feature-ও, project-দের in: " + enclMix,
                    enclMix.contains("update-ই") && enclMix.contains("feature-ও") && enclMix.contains("project-দের"));

            // Mixed-mode Bengali preservation guards (T-shirt, টা after English, তাই পরে যাব, git/repo/standup)
            for (String mixedKeep : new String[] {
                    "T-shirt টা কোথায় কিনেছ? দাম কত ছিল?",
                    "grocery list টা লিখে রাখো, বাজারে গিয়ে দেখব।",
                    "train মিস হয়ে গেল, তাই পরে যাব।",
                    "এই feature টা সম্পূর্ণ opt-in রাখা হয়েছে।",
                    "আমি git diff দেখে সব change verify করেছি।",
                    "Repo link হলো https://github.com/muhib-karim/Rambler-Bangla এখানে দেখো।",
                    "সকাল 8:30am এ standup meeting হবে।"
            }) {
                assertEquals("Mixed preservation guard altered: " + mixedKeep,
                        mixedKeep, GboardRamblerScriptFix.processVoice(mixedKeep));
            }

            // Strict pure-English adversarial guards in Mixed mode (ZERO false positives!)
            for (String guard : new String[] {
                    "CHECK OTA",
                    "TEST OTA UPDATE",
                    "DOWNLOAD NEW OTA UPDATE NOW",
                    "CHECK YOUR ETA",
                    "AWS AMI ID",
                    "USE DAO",
                    "Send your email, or name.",
                    "Wear a cap, or hat.",
                    "Walk a block, or mile.",
                    "Or name five animals.",
                    "Or sob quietly.",
                    "Or char arrays.",
                    "Keep it face-to-face, end-to-end, up-to-date, and avoid a double-take.",
                    "He is a good coder who knows embed and pagination."
            }) {
                assertEquals("Mixed v37.1.0 guard altered: " + guard, guard,
                        GboardRamblerScriptFix.processVoice(guard));
            }
        } finally {
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    @Test
    public void v3801LiveBanglaAndMixedDictationRegressionsAndZeroFpGuards() {
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        GboardRamblerLoanRepair.loadBlockingForTesting();
        GboardRamblerBanglaLM.preload();
        GboardRamblerScriptFix.jvmLayoutKind = 1;
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        try {
            // 1. Comma-separated English sentence vocative "man" must convert to ম্যান, never মান
            String worseMan = GboardRamblerScriptFix.processVoice("This looks much worse, man.");
            assertTrue("Expected ম্যান in: " + worseMan, worseMan.contains("ম্যান"));
            assertFalse("Must not turn English 'man' into বাংলা 'মান': " + worseMan,
                    worseMan.contains(", মান"));

            // 2. Echo/OOV English -tion morphology routes to English G2P (টপশন), never Banglish তপ্তিওন
            String optTopt = GboardRamblerScriptFix.processVoice("এতো কনফিউজিং option toption দিয়ে কি হইল?");
            assertTrue("Expected অপশন টপশন in: " + optTopt, optTopt.contains("অপশন টপশন"));
            assertFalse("Must not produce তপ্তিওন: " + optTopt, optTopt.contains("তপ্তিওন"));
            assertEquals("এতো কনফিউজিং অপশন টপশন দিয়ে কি হইল?",
                    GboardRamblerScriptFix.processVoice("এতো কনফিউজিং অপশন তপ্তিওন দিয়ে কি হইল?"));

            // 3. ALL-CAPS short function word UP and phrasal "লোড ইউপি" -> "লোড আপ"
            String loadUp = GboardRamblerScriptFix.processVoice("trying to load UP");
            assertTrue("Expected লোড আপ in: " + loadUp, loadUp.contains("লোড আপ"));
            assertFalse("Must not spell UP as ইউপি: " + loadUp, loadUp.contains("ইউপি"));
            assertEquals("ট্রায়িং টু লোড আপ।",
                    GboardRamblerScriptFix.processVoice("ট্রায়িং টু লোড ইউপি।"));

            // 4. English -ngy loanwords (thingy -> থিংগি, never থিংয়)
            String thingyOut = GboardRamblerScriptFix.processVoice("this Bangla thingy");
            assertTrue("Expected থিংগি in: " + thingyOut, thingyOut.contains("থিংগি"));
            assertFalse("Must not produce থিংয়: " + thingyOut, thingyOut.contains("থিংয়"));
            assertEquals("এই বাংলা থিংগি।",
                    GboardRamblerScriptFix.processVoice("এই বাংলা থিংয়।"));

            // 5. Context-gated বেতার -> বেটার (comparative / non-radio), 0.00% FP on real radio
            assertEquals("এখন কি আগের চেয়ে বেটার ইংলিশ বলতেছে নাকি?",
                    GboardRamblerScriptFix.processVoice("এখন কি আগের চেয়ে বেতার ইংলিশ বলতেছে নাকি?"));
            assertEquals("বেটার বানানো ভুল আসছে।",
                    GboardRamblerScriptFix.processVoice("বেতার বানানো ভুল আসছে।"));
            assertEquals("বাংলাদেশ বেতার কেন্দ্র থেকে অনুষ্ঠান প্রচার হচ্ছে।",
                    GboardRamblerScriptFix.processVoice("বাংলাদেশ বেতার কেন্দ্র থেকে অনুষ্ঠান প্রচার হচ্ছে।"));
            assertEquals("বেতার তরঙ্গ অনেক দূর যায়।",
                    GboardRamblerScriptFix.processVoice("বেতার তরঙ্গ অনেক দূর যায়।"));
            assertEquals("স্বাধীন বাংলা বেতার ছিল মুক্তিযুদ্ধের কণ্ঠস্বর।",
                    GboardRamblerScriptFix.processVoice("স্বাধীন বাংলা বেতার ছিল মুক্তিযুদ্ধের কণ্ঠস্বর।"));
            assertEquals("আমাদের বাসায় একটা বেতার ছিল।",
                    GboardRamblerScriptFix.processVoice("আমাদের বাসায় একটা বেতার ছিল।"));
            assertEquals("আগের বেতার এখন বাজে না।",
                    GboardRamblerScriptFix.processVoice("আগের বেতার এখন বাজে না।"));
            assertEquals("অনেক বেতার স্টেশন বন্ধ হয়ে গেছে।",
                    GboardRamblerScriptFix.processVoice("অনেক বেতার স্টেশন বন্ধ হয়ে গেছে।"));
            assertEquals("চট্টগ্রাম বেতার কাজ করছে না।",
                    GboardRamblerScriptFix.processVoice("চট্টগ্রাম বেতার কাজ করছে না।"));
            assertEquals("কলকাতা থেকে বেতার শোনা যেত।",
                    GboardRamblerScriptFix.processVoice("কলকাতা থেকে বেতার শোনা যেত।"));

            // 6. Real Bangla "মান" and real acronyms (GPU/ML) remain protected
            assertEquals("আমি মান রাখব।",
                    GboardRamblerScriptFix.processVoice("আমি মান রাখব।"));
            String techAcronyms = GboardRamblerScriptFix.processVoice("এই GPU এবং ML ভালো কাজ করে।");
            assertTrue("Expected জিপিইউ in: " + techAcronyms, techAcronyms.contains("জিপিইউ"));
            assertTrue("Expected এমএল in: " + techAcronyms, techAcronyms.contains("এমএল"));

            // 7. Mixed mode (abc -> বাংলা): BD progressive verbs like bujhtasi/kortasi must convert to Bangla
            GboardRamblerScriptFix.jvmLayoutKind = 2;
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_bangladesh_transliteration");
            String mixedBujhtasi = GboardRamblerScriptFix.processVoice(
                    "It doesn't look good and bujhtasi না কেমন কাজ করতেছে, ভালো না খারাপ না কি হচ্ছে।");
            assertTrue("Expected English prefix preserved in: " + mixedBujhtasi,
                    mixedBujhtasi.startsWith("It doesn't look good and "));
            assertFalse("Banglish verb 'bujhtasi' must convert to Bangla: " + mixedBujhtasi,
                    mixedBujhtasi.contains("bujhtasi"));
            assertTrue("Expected বুঝতাছি / বুঝতাসি / বুঝতেছি in: " + mixedBujhtasi,
                    mixedBujhtasi.contains("বুঝতাছি")
                            || mixedBujhtasi.contains("বুঝতাসি")
                            || mixedBujhtasi.contains("বুঝতেছি"));

            // Pure-English Mixed guard stays 100% English
            assertEquals("It looks much worse, man.",
                    GboardRamblerScriptFix.processVoice("It looks much worse, man."));

            // 8. v39.0.1 real-device Bangla & Mixed-mode fixes
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            assertEquals("তো বাংলাও তো মোটামুটি পুরোটাই বুঝতেছে।",
                    GboardRamblerBanglaNormalizer.normalize("তো ব্যাঙলাউ তো মোটামুটি পুরোটাই বুঝতেছে।", true));
            assertEquals("পুরোটা বাংলা লিখতেছি।",
                    GboardRamblerBanglaNormalizer.normalize("পুরত বাংলা লিখতেছি।", true));

            GboardRamblerScriptFix.jvmLayoutKind = 2;
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_bangladesh_transliteration");
            String mixedDekhaJakh = GboardRamblerScriptFix.processVoice(
                    "Dekha jakh English Bangla mix keyboard how accurately and understands everything.");
            assertTrue("Expected দেখা যাক in mixed clause: " + mixedDekhaJakh,
                    mixedDekhaJakh.startsWith("দেখা যাক English Bangla mix keyboard"));
        } finally {
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    private static java.io.File findEvalJsonl() {
        java.io.File dir = new java.io.File(".").getAbsoluteFile();
        for (int i = 0; i < 6 && dir != null; i++) {
            java.io.File candidate = new java.io.File(dir, "tests/dictation/bangla_eval.jsonl");
            if (candidate.isFile()) {
                return candidate;
            }
            dir = dir.getParentFile();
        }
        return null;
    }
}
