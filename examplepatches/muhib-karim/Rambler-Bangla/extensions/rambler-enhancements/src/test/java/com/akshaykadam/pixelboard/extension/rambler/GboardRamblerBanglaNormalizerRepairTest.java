package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;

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
