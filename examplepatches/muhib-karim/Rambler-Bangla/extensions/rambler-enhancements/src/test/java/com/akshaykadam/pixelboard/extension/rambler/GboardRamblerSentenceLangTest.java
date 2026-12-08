package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.Collections;
import java.util.regex.Pattern;

/**
 * Direct, exhaustive JVM test suite for {@link GboardRamblerSentenceLang} (Mixed-mode
 * sentence-level language detection, 200+ homograph &amp; collision word guards,
 * intra-sentence code-switching, hybrid enclitics, ALL-CAPS acronyms vs shouting
 * Banglish, and Bangladeshi colloquial progressive verbs).
 */
public final class GboardRamblerSentenceLangTest {

    @BeforeClass
    public static void warmResources() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 100000);
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 30000);
        assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000);
        assertTrue(GboardRamblerLoanSpell.banglishTableSize() >= 24000);
        assertTrue(GboardRamblerScriptFix.ensureDictionary() >= 20000);
        GboardRamblerCodeSwitchModel.preload();
    }

    @After
    public void resetState() {
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        GboardRamblerSegmentLock.resetPin();
    }

    /**
     * 100+ Pure English sentences covering every Banglish-English homograph and
     * collision word: MUST stay 100.00% byte-identical English (0.00% FP).
     */
    @Test
    public void pureEnglishSentencesWith100PlusHomographsHaveZeroFalsePositives() {
        String[] englishSentences = {
                "That man works at the central office.",
                "She bought a warm hat for winter.",
                "The progress bar stopped near the end.",
                "The loud din outside made sleeping hard.",
                "Monday morning meetings start at nine.",
                "Heat the frying pan before adding oil.",
                "A small rat ran behind the wooden cabinet.",
                "Please write your full name on the form.",
                "The exchange rate dropped sharply this week.",
                "The weekend flash sale starts at midnight.",
                "There is a deep hole near the sidewalk.",
                "People of every age enjoyed the concert.",
                "Please take the umbrella before leaving home.",
                "Water passed through every tiny pore.",
                "The lion shook its thick golden mane.",
                "The old oak bole was covered in moss.",
                "Citizen Kane remains a classic cinema study.",
                "I have a terrible back ache after lifting boxes.",
                "Avoid using a goto statement in modern code.",
                "We visited the Tate gallery in London.",
                "The chef likes to char the peppers lightly.",
                "Open the tin can carefully with this tool.",
                "We ordered hot dal with steamed rice.",
                "The French word mal appears in that essay.",
                "My cousin Sal called from Boston yesterday.",
                "The classical musician kept a steady tal rhythm.",
                "He held the wooden baseball bat smoothly.",
                "Give the friendly dog a gentle pat on the head.",
                "Everyone sat quietly until the lecture began.",
                "The Spanish word por appears in this textbook.",
                "Security researchers study Tor routing protocols.",
                "Would you prefer coffee or green tea today?",
                "The virtual reality ar demo ran smoothly.",
                "The martial artist focused his ki before training.",
                "Sodium has the chemical symbol Na in chemistry.",
                "We plan to finish the deployment before Friday.",
                "The teaching assistant ta graded every homework sheet.",
                "The patient waited in the hospital er overnight.",
                "Keep the camp fire burning until dawn.",
                "The research team built a solid base camp.",
                "The battery will die if you forget the charger.",
                "The German word nie means never in English.",
                "I spoke with Ken about the deployment schedule.",
                "The cold ber wind blew across the harbor.",
                "We visited Dar port during our trip last autumn.",
                "The SAR rescue helicopter arrived within minutes.",
                "The committee kom minutes were archived online.",
                "The browser DOM tree updates asynchronously.",
                "The city council voted to ban plastic bags.",
                "My friend Dan fixed the broken server rack.",
                "A GAN model generates realistic synthetic samples.",
                "The release ships in Jan next calendar year.",
                "The artist Kan painted several landscapes.",
                "She ran five kilometers before breakfast.",
                "He wore a light tan jacket in autumn.",
                "The delivery van parked outside the main gate.",
                "I really hate waking up early on rainy Mondays.",
                "Jane submitted her thesis ahead of deadline.",
                "The Bose headphones cancel cabin noise well.",
                "We plan to dine downtown after the show.",
                "My shoulders feel sore after swimming laps.",
                "The tree branches stood bare in December.",
                "Good nite everyone, see you tomorrow morning.",
                "Workers spread fresh tar across the highway.",
                "My new Moto phone charges very quickly.",
                "We watched Kobe highlights from the finals.",
                "The company Ora launched a new watch today.",
                "We entered a new era of mobile computing.",
                "They raised the ante before the final round.",
                "What is the estimated eta for the delivery?",
                "The large dam supplies power to the valley.",
                "We wished them bon voyage at the airport.",
                "Her mama baked fresh bread every Sunday.",
                "The historic Nam documentary aired last night.",
                "The runners finished the final mile together.",
                "They carved a profitable niche in audio tools.",
                "A blue jay landed on the balcony railing.",
                "The fishing rod bent under the sudden pull.",
                "The child began to sob after dropping the toy.",
                "The festival mas celebration lasted three days.",
                "The Kor library simplifies thread scheduling.",
                "The Mor valley stays green throughout spring.",
                "The Dor beetle buzzed near the porch lamp.",
                "The character Jor appeared in the first chapter.",
                "The Bor region is known for copper mining.",
                "The Jom festival draws thousands of visitors.",
                "Wipe the oil spill with a clean cotton rag.",
                "Miners extracted iron ore from the hillside.",
                "The wizard restored full mana during the break.",
                "It was a mere coincidence that we met.",
                "Pete brought fresh coffee for the entire team.",
                "Sara reviewed the architecture diagram carefully.",
                "The AWS SES service delivered every notification.",
                "We walked through Soho looking for a bookstore.",
                "She studied computer science at uni in Leeds.",
                "Val updated the quarterly budget spreadsheet.",
                "Kara tested the audio codec on mobile phones.",
                "The Latin phrase Opus Dei appeared in footnotes.",
                "Every academic paper carries a unique DOI link.",
                "The sailor shouted hai across the quiet deck.",
                "Farmers stacked dry hay inside the red barn.",
                "The ASI standard defines optical inspection rules.",
                "The glass jar held homemade mango jam.",
                "The Spanish word se appears in grammar books.",
                "Please reply re the updated contract terms.",
                "The sun god Ra appears in ancient paintings.",
                "The local market offered a wide variety of goods.",
                "Check the system log before restarting the service."
        };

        assertTrue("Expected >= 100 Pure English homograph sentences", englishSentences.length >= 100);
        StringBuilder failures = new StringBuilder();
        for (String sentence : englishSentences) {
            String actual = GboardRamblerSentenceLang.process(sentence);
            if (!sentence.equals(actual)) {
                failures.append("EN_FP: in=[").append(sentence)
                        .append("] got=[").append(actual).append("]\n");
            }
        }
        assertEquals("Pure English zero-FP failures:\n" + failures, 0, failures.length());
    }

    /**
     * 90+ Banglish homograph &amp; collision words inside Banglish sentences MUST
     * convert cleanly to Bengali Unicode in {@link GboardRamblerSentenceLang}, while
     * the 12 English-first {@code T_EN} homographs convert cleanly in Pure Bangla mode.
     */
    @Test
    public void pureBanglishSentencesWith100PlusHomographsConvertToBengali() {
        // Every COLLISION, CONTEXT (excluding CRF-EN "sale"), BN_CONTENT, and non-English homograph
        // framed by clear Banglish neighbors on both sides.
        String[] sentenceLangBanglishWords = {
                "hat", "kal", "din", "mon", "rat", "name", "rate", "hole", "age", "take",
                "pore", "mane", "bole", "kane", "pare", "ache", "ase", "goto", "tate",
                "char", "tin", "dal", "jal", "mal", "sal", "tal", "por", "tor", "ar",
                "ki", "na", "to", "ta", "er", "fire", "nie", "ken", "ber", "dar", "kar",
                "sar", "kom", "dom", "dan", "gan", "jan", "kan",
                "jane", "bose", "dine", "sore", "bare", "nite", "tar", "moto", "kobe",
                "ora", "era", "ante", "eta", "dam", "bon", "mama", "nam", "niche", "jay",
                "mas", "kor", "mor", "dor", "jor", "bor", "jom", "rag", "ore", "mana",
                "mere", "pete", "sara", "ses", "soho", "uni", "val", "kara", "dei", "doi",
                "hai", "hay", "asi", "jar", "se", "re", "ra"
        };

        assertTrue("Expected >= 90 SentenceLang Banglish homographs",
                sentenceLangBanglishWords.length >= 90);

        StringBuilder failures = new StringBuilder();
        for (String word : sentenceLangBanglishWords) {
            String input = "ami tomar " + word + " bhalo dekhi.";
            String out = GboardRamblerSentenceLang.process(input);
            if (out == null || !containsBengali(out) || containsExactLatinWord(out, word)) {
                failures.append("BN_MISS[").append(word).append("]: in=[").append(input)
                        .append("] got=[").append(out).append("]\n");
            }
        }

        // Dedicated possessive guards for "hate" (হাতে) and clause-initial "Or" (ওর)
        String hateBn = GboardRamblerSentenceLang.process("amar hate ekta boi ache.");
        assertNotNull(hateBn);
        assertTrue("Expected হাতে in: " + hateBn, hateBn.contains("হাতে") && hateBn.contains("আছে"));

        String orBn = GboardRamblerSentenceLang.process("Or nam ki?");
        assertNotNull(orBn);
        assertTrue("Expected ওর নাম কি in: " + orBn,
                orBn.contains("ওর") && orBn.contains("নাম") && orBn.contains("কি"));

        // 12 English-first homographs + "sale" in Pure Bangla mode (jvmLayoutKind = 1)
        String[][] pureBanglaCollisionPairs = {
                {"man", "মান"}, {"bar", "বার"}, {"pan", "পান"}, {"bat", "বাত"},
                {"pat", "পাত"}, {"sat", "সাত"}, {"base", "বাসে"}, {"die", "দিয়ে"},
                {"ban", "বান"}, {"ran", "রান"}, {"tan", "টান"}, {"van", "ভ্যান"},
                {"sale", "সালে"}
        };
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
        GboardRamblerScriptFix.jvmLayoutKind = 1;
        for (String[] pair : pureBanglaCollisionPairs) {
            String input = "আমাদের " + pair[0] + " ভালো।";
            String out = GboardRamblerScriptFix.processVoice(input);
            if (out == null || !containsBengali(out) || containsExactLatinWord(out, pair[0])) {
                failures.append("PURE_BN_COLL[").append(pair[0]).append("]: got=[")
                        .append(out).append("]\n");
            }
        }

        assertEquals("Banglish homograph conversion failures:\n" + failures, 0, failures.length());
    }

    @Test
    public void mixedIntraSentenceCodeSwitchingAndHybridEnclitics() {
        // 1. Mixed Bangla + English phrases preserve English words and convert Bangla words
        String m1 = GboardRamblerSentenceLang.process("Ami new dark mode update test korbo.");
        assertNotNull(m1);
        assertTrue("Expected আমি + করবো + English Latin: " + m1,
                m1.contains("আমি") && m1.contains("new dark mode update test") && containsBengali(m1));

        String m2 = GboardRamblerSentenceLang.process("Amader client meeting ache, so please update everything.");
        assertNotNull(m2);
        assertTrue("Expected আমাদের + আছে + English preserved: " + m2,
                m2.contains("আমাদের") && m2.contains("client meeting")
                        && m2.contains("আছে") && m2.contains("so please update everything."));

        // 2. CRF collision disambiguation in mixed clauses
        String crf1 = GboardRamblerSentenceLang.process("Ami ekta black hat dekhi.");
        assertNotNull(crf1);
        assertTrue("Expected black hat preserved as English in: " + crf1,
                crf1.contains("black hat") && !crf1.contains("হাত"));

        String crf2 = GboardRamblerSentenceLang.process("Ami black hole video dekhchi.");
        assertNotNull(crf2);
        assertTrue("Expected black hole preserved as English in: " + crf2,
                crf2.contains("black hole") && !crf2.contains("হলে"));

        String crf3 = GboardRamblerSentenceLang.process("daraz flash sale starts at midnight");
        assertEquals("daraz flash sale starts at midnight", crf3);

        String crf4 = GboardRamblerSentenceLang.process("Ami status bar dekhchi.");
        assertNotNull(crf4);
        assertTrue("Expected status bar preserved in: " + crf4, crf4.contains("status bar"));

        // 3. Hybrid Bengali enclitics stay intact when already Bengali
        String[][] existingHybridEnclitics = {
                {"আমি নতুন PR-টা review করেছি।", "PR-টা"},
                {"আমার keyboard-এ বাংলা সুন্দর চলে।", "keyboard-এ"},
                {"আজকের deploy-এর পর সব ঠিক আছে।", "deploy-এর"},
                {"এই video-গুলো অনেক তথ্যবহুল।", "video-গুলো"}
        };
        for (String[] pair : existingHybridEnclitics) {
            String out = GboardRamblerSentenceLang.process(pair[0]);
            assertEquals("Existing hybrid enclitic must stay intact", pair[0], out);
            assertTrue(out.contains(pair[1]));
        }

        // 4. Romanized enclitics after English/Bangla stems convert to Bengali enclitics
        String[][] romanizedEnclitics = {
                {"Ami ajke PR-ta review korbo.", "PR-টা"},
                {"Amar keyboard-e bangla bhalo chole.", "keyboard-এ"},
                {"Ajker deploy-er por shob thik ache.", "deploy-এর"},
                {"Ei video-gulo onek sundor.", "video-গুলো"},
                {"সব-i ঠিক আছে।", "সব-ই"},
                {"কাল-ke অফিসে যাবো।", "কাল-কে"},
                {"বাংলা-o সুন্দর।", "বাংলা-ও"}
        };
        for (String[] pair : romanizedEnclitics) {
            String out = GboardRamblerSentenceLang.process(pair[0]);
            assertNotNull(out);
            assertTrue("Expected " + pair[1] + " in: " + out, out.contains(pair[1]));
        }

        // 5. English hyphen compounds MUST NEVER convert to Bengali enclitics
        String[] englishHyphens = {
                "This up-to date e-mail arrived over wi-fi.",
                "Use the built-in log-in screen with opt-in sync.",
                "He bought a cotton T-shirt and got an X-ray."
        };
        for (String sent : englishHyphens) {
            assertEquals("English hyphen compound must stay Latin", sent,
                    GboardRamblerSentenceLang.process(sent));
        }

        // 6. Protected spans inside mixed Bangla sentences stay byte-identical
        String protInput = "Amar profile https://example.org/docs @muhib_karim #Rambler39 dev@example.org 5:30pm dekho.";
        String protOut = GboardRamblerSentenceLang.process(protInput);
        assertNotNull(protOut);
        assertTrue(protOut.contains("https://example.org/docs"));
        assertTrue(protOut.contains("@muhib_karim"));
        assertTrue(protOut.contains("#Rambler39"));
        assertTrue(protOut.contains("dev@example.org"));
        assertTrue(protOut.contains("5:30pm"));
        assertTrue(containsBengali(protOut));
    }

    @Test
    public void allCapsAcronymsShoutingBanglishAndShortPrepositions() throws Exception {
        // 1. ALL-CAPS acronyms inside Bangla/Mixed sentences stay Latin (never converted to Bangla words)
        String[] acronyms = {"OTA", "API", "SDK", "GPU", "ML", "LLM", "CI", "PR"};
        for (String acr : acronyms) {
            String input = "আমার প্রজেক্টে নতুন " + acr + " আপডেট এসেছে।";
            String out = GboardRamblerSentenceLang.process(input);
            assertEquals("ALL-CAPS acronym " + acr + " must stay Latin in mixed-case Bangla",
                    input, out);
        }

        // Combined acronym sentence
        String multiAcr = "এই PR আর CI pipeline এখন LLM এবং GPU দিয়ে ML আর SDK API OTA চেক করছে।";
        assertEquals(multiAcr, GboardRamblerSentenceLang.process(multiAcr));

        // 2. ALL-CAPS English phrases stay English (never mistaken for shouting Banglish)
        String[] capsEnglish = {
                "TEST OTA UPDATE NOW",
                "CHECK API AND SDK",
                "RUN CI PR ON GPU",
                "DEPLOY ML LLM PIPELINE"
        };
        for (String enCaps : capsEnglish) {
            assertEquals("ALL-CAPS English must stay English", enCaps,
                    GboardRamblerSentenceLang.process(enCaps));
        }

        // 3. ALL-CAPS shouting Banglish converts to Bengali script
        String[] shoutingBanglish = {
                "AMI BHALO ACHI",
                "TUMI KEMON ACHO",
                "AMRA BANGLA LIKHTESI"
        };
        for (String shout : shoutingBanglish) {
            String out = GboardRamblerSentenceLang.process(shout);
            assertNotNull(out);
            assertTrue("ALL-CAPS shouting Banglish must convert to Bengali: " + out,
                    containsBengali(out));
            assertFalse("ALL-CAPS shouting Banglish should not remain raw ASCII: " + out,
                    out.equals(shout));
        }

        // 4. Short ALL-CAPS English prepositions (UP, ON, TO) stay preserved and never spell out letter-by-letter
        for (String prep : new String[] {"UP", "ON", "TO"}) {
            String mixedPrep = "আমার স্ক্রিনে " + prep + " বাটন দেখাচ্ছে।";
            assertEquals("Short ALL-CAPS preposition " + prep + " must stay Latin",
                    mixedPrep, GboardRamblerSentenceLang.process(mixedPrep));
            assertTrue("isNonAcronymAllCapsShort must guard " + prep,
                    GboardRamblerLoanSpell.isNonAcronymAllCapsShort(prep.toLowerCase(java.util.Locale.US)));
        }
        String upRendered = GboardRamblerSentenceLang.render("UP", GboardRamblerScriptFix.ENGLISH);
        assertFalse("UP must never spell out ইউপি", "ইউপি".equals(upRendered));
        String onRendered = GboardRamblerSentenceLang.render("ON", GboardRamblerScriptFix.ENGLISH);
        assertFalse("ON must never spell out ওএন", "ওএন".equals(onRendered));
        String toRendered = GboardRamblerSentenceLang.render("TO", GboardRamblerScriptFix.ENGLISH);
        assertFalse("TO must never spell out টিও", "টিও".equals(toRendered));
    }

    @Test
    public void bangladeshiColloquialProgressiveVerbsConvertInPureAndMixed() {
        String[] colloquialVerbs = {
                "bujhtasi", "kortasi", "jaitasi", "hoitase", "dekhtasi",
                "bujhsi", "korsi", "paise", "gese",
                "bujhtesi", "kortesi", "jaitese", "hoitese", "dekhtesi",
                "boltesi", "khaitesi", "likhtesi", "shuntesi", "partesi",
                "korse", "bolse", "khaise", "dekhse", "dise", "nise", "bujhse"
        };

        StringBuilder failures = new StringBuilder();
        for (String verb : colloquialVerbs) {
            // Pure Banglish clause
            String pureIn = "ami ekhon shob " + verb + ".";
            String pureOut = GboardRamblerSentenceLang.process(pureIn);
            if (pureOut == null || !containsBengali(pureOut) || containsExactLatinWord(pureOut, verb)) {
                failures.append("COLLOQ_PURE[").append(verb).append("]: got=[")
                        .append(pureOut).append("]\n");
            }

            // Mixed Bangla + English clause
            String mixIn = "Ami ekhon new feature " + verb + ".";
            String mixOut = GboardRamblerSentenceLang.process(mixIn);
            if (mixOut == null || !containsBengali(mixOut)
                    || containsExactLatinWord(mixOut, verb)
                    || !mixOut.contains("new feature")) {
                failures.append("COLLOQ_MIXED[").append(verb).append("]: got=[")
                        .append(mixOut).append("]\n");
            }
        }
        assertEquals("Colloquial progressive verb failures:\n" + failures, 0, failures.length());
    }

    @Test
    public void wellFormedRepairTraceAndNullEmptyGuardsWork() {
        assertEquals("", GboardRamblerSentenceLang.process(""));
        assertEquals(null, GboardRamblerSentenceLang.process(null));

        assertTrue(GboardRamblerSentenceLang.wellFormed("বাংলা"));
        assertFalse(GboardRamblerSentenceLang.wellFormed("\u09beবাংলা"));
        assertEquals("আবাংলা", GboardRamblerSentenceLang.repair("\u09beবাংলা"));

        String trace = GboardRamblerSentenceLang.trace("Ami new feature test korbo.");
        assertNotNull(trace);
        assertFalse("Decision trace must be non-empty", trace.isEmpty());
        assertTrue("Trace should include clause verdict", trace.contains("[BN") || trace.contains("[EN"));
    }

    private static boolean containsBengali(String s) {
        if (s == null) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u0980' && c <= '\u09FF') {
                return true;
            }
        }
        return false;
    }

    private static boolean containsExactLatinWord(String text, String word) {
        if (text == null || word == null) {
            return false;
        }
        Pattern p = Pattern.compile("(?i)(?<![A-Za-z])" + Pattern.quote(word) + "(?![A-Za-z])");
        return p.matcher(text).find();
    }
}
