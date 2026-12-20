package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import org.junit.*;

import java.util.*;
import java.util.regex.Pattern;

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
        GboardRamblerScriptFix.jvmLayoutKind = 0; GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        GboardRamblerSegmentLock.resetPin();
    }

    @Test
    public void pureEnglishSentencesWith100PlusHomographsHaveZeroFalsePositives() {
        String[] en = {
                "That man works at the central office.", "She bought a warm hat for winter.", "The progress bar stopped near the end.",
                "The loud din outside made sleeping hard.", "Monday morning meetings start at nine.", "Heat the frying pan before adding oil.",
                "A small rat ran behind the wooden cabinet.", "Please write your full name on the form.", "The exchange rate dropped sharply this week.",
                "The weekend flash sale starts at midnight.", "There is a deep hole near the sidewalk.", "People of every age enjoyed the concert.",
                "Please take the umbrella before leaving home.", "Water passed through every tiny pore.", "The lion shook its thick golden mane.",
                "The old oak bole was covered in moss.", "Citizen Kane remains a classic cinema study.", "I have a terrible back ache after lifting boxes.",
                "Avoid using a goto statement in modern code.", "We visited the Tate gallery in London.", "The chef likes to char the peppers lightly.",
                "Open the tin can carefully with this tool.", "We ordered hot dal with steamed rice.", "The French word mal appears in that essay.",
                "My cousin Sal called from Boston yesterday.", "The classical musician kept a steady tal rhythm.", "He held the wooden baseball bat smoothly.",
                "Give the friendly dog a gentle pat on the head.", "Everyone sat quietly until the lecture began.", "The Spanish word por appears in this textbook.",
                "Security researchers study Tor routing protocols.", "Would you prefer coffee or green tea today?", "The virtual reality ar demo ran smoothly.",
                "The martial artist focused his ki before training.", "Sodium has the chemical symbol Na in chemistry.", "We plan to finish the deployment before Friday.",
                "The teaching assistant ta graded every homework sheet.", "The patient waited in the hospital er overnight.", "Keep the camp fire burning until dawn.",
                "The research team built a solid base camp.", "The battery will die if you forget the charger.", "The German word nie means never in English.",
                "I spoke with Ken about the deployment schedule.", "The cold ber wind blew across the harbor.", "We visited Dar port during our trip last autumn.",
                "The SAR rescue helicopter arrived within minutes.", "The committee kom minutes were archived online.", "The browser DOM tree updates asynchronously.",
                "The city council voted to ban plastic bags.", "My friend Dan fixed the broken server rack.", "A GAN model generates realistic synthetic samples.",
                "The release ships in Jan next calendar year.", "The artist Kan painted several landscapes.", "She ran five kilometers before breakfast.",
                "He wore a light tan jacket in autumn.", "The delivery van parked outside the main gate.", "I really hate waking up early on rainy Mondays.",
                "Jane submitted her thesis ahead of deadline.", "The Bose headphones cancel cabin noise well.", "We plan to dine downtown after the show.",
                "My shoulders feel sore after swimming laps.", "The tree branches stood bare in December.", "Good nite everyone, see you tomorrow morning.",
                "Workers spread fresh tar across the highway.", "My new Moto phone charges very quickly.", "We watched Kobe highlights from the finals.",
                "The company Ora launched a new watch today.", "We entered a new era of mobile computing.", "They raised the ante before the final round.",
                "What is the estimated eta for the delivery?", "The large dam supplies power to the valley.", "We wished them bon voyage at the airport.",
                "Her mama baked fresh bread every Sunday.", "The historic Nam documentary aired last night.", "The runners finished the final mile together.",
                "They carved a profitable niche in audio tools.", "A blue jay landed on the balcony railing.", "The fishing rod bent under the sudden pull.",
                "The child began to sob after dropping the toy.", "The festival mas celebration lasted three days.", "The Kor library simplifies thread scheduling.",
                "The Mor valley stays green throughout spring.", "The Dor beetle buzzed near the porch lamp.", "The character Jor appeared in the first chapter.",
                "The Bor region is known for copper mining.", "The Jom festival draws thousands of visitors.", "Wipe the oil spill with a clean cotton rag.",
                "Miners extracted iron ore from the hillside.", "The wizard restored full mana during the break.", "It was a mere coincidence that we met.",
                "Pete brought fresh coffee for the entire team.", "Sara reviewed the architecture diagram carefully.", "The AWS SES service delivered every notification.",
                "We walked through Soho looking for a bookstore.", "She studied computer science at uni in Leeds.", "Val updated the quarterly budget spreadsheet.",
                "Kara tested the audio codec on mobile phones.", "The Latin phrase Opus Dei appeared in footnotes.", "Every academic paper carries a unique DOI link.",
                "The sailor shouted hai across the quiet deck.", "Farmers stacked dry hay inside the red barn.", "The ASI standard defines optical inspection rules.",
                "The glass jar held homemade mango jam.", "The Spanish word se appears in grammar books.", "Please reply re the updated contract terms.",
                "The sun god Ra appears in ancient paintings.", "The local market offered a wide variety of goods.", "Check the system log before restarting the service."
        };
        assertTrue(en.length >= 100);
        StringBuilder fail = new StringBuilder();
        for (String s : en) { String a = GboardRamblerSentenceLang.process(s); if (!s.equals(a)) fail.append("EN_FP:[").append(s).append("]->[").append(a).append("]\n"); }
        assertEquals(fail.toString(), 0, fail.length());
    }

    @Test
    public void pureBanglishSentencesWith100PlusHomographsConvertToBengali() {
        String[] words = {
                "hat", "kal", "din", "mon", "rat", "name", "rate", "hole", "age", "take", "pore", "mane", "bole", "kane", "pare", "ache", "ase",
                "goto", "tate", "char", "tin", "dal", "jal", "mal", "sal", "tal", "por", "tor", "ar", "ki", "na", "to", "ta", "er", "fire", "nie",
                "ken", "ber", "dar", "kar", "sar", "kom", "dom", "dan", "gan", "jan", "kan", "jane", "bose", "dine", "sore", "bare", "nite", "tar",
                "moto", "kobe", "ora", "era", "ante", "eta", "dam", "bon", "mama", "nam", "niche", "jay", "mas", "kor", "mor", "dor", "jor", "bor",
                "jom", "rag", "ore", "mana", "mere", "pete", "sara", "ses", "soho", "uni", "val", "kara", "dei", "doi", "hai", "hay", "asi", "jar", "se", "re", "ra"
        };
        assertTrue(words.length >= 90);
        StringBuilder fail = new StringBuilder();
        for (String w : words) {
            String out = GboardRamblerSentenceLang.process("ami tomar " + w + " bhalo dekhi.");
            if (out == null || !containsBengali(out) || containsExactLatinWord(out, w)) fail.append("BN_MISS[").append(w).append("]:").append(out).append('\n');
        }
        String hateBn = GboardRamblerSentenceLang.process("amar hate ekta boi ache.");
        assertNotNull(hateBn); assertTrue(hateBn.contains("হাতে") && hateBn.contains("আছে"));
        String orBn = GboardRamblerSentenceLang.process("Or nam ki?");
        assertNotNull(orBn); assertTrue(orBn.contains("ওর") && orBn.contains("নাম") && orBn.contains("কি"));

        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh"); GboardRamblerScriptFix.jvmLayoutKind = 1;
        for (String[] p : new String[][]{{"man", "মান"}, {"bar", "বার"}, {"pan", "পান"}, {"bat", "বাত"}, {"pat", "পাত"},
                {"sat", "সাত"}, {"base", "বাসে"}, {"die", "দিয়ে"}, {"ban", "বান"}, {"ran", "রান"}, {"tan", "টান"}, {"van", "ভ্যান"}, {"sale", "সালে"}}) {
            String out = GboardRamblerScriptFix.processVoice("আমাদের " + p[0] + " ভালো।");
            if (out == null || !containsBengali(out) || containsExactLatinWord(out, p[0])) fail.append("PURE[").append(p[0]).append("]:").append(out).append('\n');
        }
        assertEquals(fail.toString(), 0, fail.length());
    }

    @Test
    public void mixedIntraSentenceCodeSwitchingAndHybridEnclitics() {
        String m1 = GboardRamblerSentenceLang.process("Ami new dark mode update test korbo.");
        assertNotNull(m1); assertTrue(m1.contains("আমি") && m1.contains("new dark mode update test") && containsBengali(m1));
        String m2 = GboardRamblerSentenceLang.process("Amader client meeting ache, so please update everything.");
        assertNotNull(m2); assertTrue(m2.contains("আমাদের") && m2.contains("client meeting") && m2.contains("আছে") && m2.contains("so please update everything."));

        String c1 = GboardRamblerSentenceLang.process("Ami ekta black hat dekhi.");
        assertTrue(c1.contains("black hat") && !c1.contains("হাত"));
        String c2 = GboardRamblerSentenceLang.process("Ami black hole video dekhchi.");
        assertTrue(c2.contains("black hole") && !c2.contains("হলে"));
        assertEquals("daraz flash sale starts at midnight", GboardRamblerSentenceLang.process("daraz flash sale starts at midnight"));
        assertTrue(GboardRamblerSentenceLang.process("Ami status bar dekhchi.").contains("status bar"));

        for (String[] p : new String[][]{{"আমি নতুন PR-টা review করেছি।", "PR-টা"}, {"আমার keyboard-এ বাংলা সুন্দর চলে।", "keyboard-এ"},
                {"আজকের deploy-এর পর সব ঠিক আছে।", "deploy-এর"}, {"এই video-গুলো অনেক তথ্যবহুল।", "video-গুলো"}}) {
            String out = GboardRamblerSentenceLang.process(p[0]); assertEquals(p[0], out); assertTrue(out.contains(p[1]));
        }
        for (String[] p : new String[][]{{"Ami ajke PR-ta review korbo.", "PR-টা"}, {"Amar keyboard-e bangla bhalo chole.", "keyboard-এ"},
                {"Ajker deploy-er por shob thik ache.", "deploy-এর"}, {"Ei video-gulo onek sundor.", "video-গুলো"},
                {"সব-i ঠিক আছে।", "সব-ই"}, {"কাল-ke অফিসে যাবো।", "কাল-কে"}, {"বাংলা-o সুন্দর।", "বাংলা-ও"}}) {
            String out = GboardRamblerSentenceLang.process(p[0]); assertNotNull(out); assertTrue(out.contains(p[1]));
        }
        for (String s : new String[]{"This up-to date e-mail arrived over wi-fi.", "Use the built-in log-in screen with opt-in sync.", "He bought a cotton T-shirt and got an X-ray."})
            assertEquals(s, GboardRamblerSentenceLang.process(s));

        String po = GboardRamblerSentenceLang.process("Amar profile https://example.org/docs @muhib_karim #Rambler39 dev@example.org 5:30pm dekho.");
        assertNotNull(po);
        for (String keep : new String[]{"https://example.org/docs", "@muhib_karim", "#Rambler39", "dev@example.org", "5:30pm"}) assertTrue(po.contains(keep));
        assertTrue(containsBengali(po));
    }

    @Test
    public void allCapsAcronymsShoutingBanglishAndShortPrepositions() throws Exception {
        for (String acr : new String[]{"OTA", "API", "SDK", "GPU", "ML", "LLM", "CI", "PR"}) {
            String in = "আমার প্রজেক্টে নতুন " + acr + " আপডেট এসেছে।";
            assertEquals(in, GboardRamblerSentenceLang.process(in));
        }
        String multi = "এই PR আর CI pipeline এখন LLM এবং GPU দিয়ে ML আর SDK API OTA চেক করছে।";
        assertEquals(multi, GboardRamblerSentenceLang.process(multi));
        for (String en : new String[]{"TEST OTA UPDATE NOW", "CHECK API AND SDK", "RUN CI PR ON GPU", "DEPLOY ML LLM PIPELINE"})
            assertEquals(en, GboardRamblerSentenceLang.process(en));
        for (String sh : new String[]{"AMI BHALO ACHI", "TUMI KEMON ACHO", "AMRA BANGLA LIKHTESI"}) {
            String out = GboardRamblerSentenceLang.process(sh);
            assertNotNull(out); assertTrue(containsBengali(out) && !out.equals(sh));
        }
        for (String prep : new String[]{"UP", "ON", "TO"}) {
            String mp = "আমার স্ক্রিনে " + prep + " বাটন দেখাচ্ছে।";
            assertEquals(mp, GboardRamblerSentenceLang.process(mp));
            assertTrue(GboardRamblerLoanSpell.isNonAcronymAllCapsShort(prep.toLowerCase(Locale.US)));
        }
        assertFalse("ইউপি".equals(GboardRamblerSentenceLang.render("UP", GboardRamblerScriptFix.ENGLISH)));
        assertFalse("ওএন".equals(GboardRamblerSentenceLang.render("ON", GboardRamblerScriptFix.ENGLISH)));
        assertFalse("টিও".equals(GboardRamblerSentenceLang.render("TO", GboardRamblerScriptFix.ENGLISH)));
    }

    @Test
    public void bangladeshiColloquialProgressiveVerbsConvertInPureAndMixed() {
        String[] verbs = {"bujhtasi", "kortasi", "jaitasi", "hoitase", "dekhtasi", "bujhsi", "korsi", "paise", "gese", "bujhtesi", "kortesi",
                "jaitese", "hoitese", "dekhtesi", "boltesi", "khaitesi", "likhtesi", "shuntesi", "partesi", "korse", "bolse", "khaise", "dekhse", "dise", "nise", "bujhse"};
        StringBuilder fail = new StringBuilder();
        for (String v : verbs) {
            String po = GboardRamblerSentenceLang.process("ami ekhon shob " + v + ".");
            if (po == null || !containsBengali(po) || containsExactLatinWord(po, v)) fail.append("PURE[").append(v).append("]:").append(po).append('\n');
            String mo = GboardRamblerSentenceLang.process("Ami ekhon new feature " + v + ".");
            if (mo == null || !containsBengali(mo) || containsExactLatinWord(mo, v) || !mo.contains("new feature")) fail.append("MIX[").append(v).append("]:").append(mo).append('\n');
        }
        assertEquals(fail.toString(), 0, fail.length());
    }

    @Test
    public void wellFormedRepairTraceAndNullEmptyGuardsWork() {
        assertEquals("", GboardRamblerSentenceLang.process("")); assertNull(GboardRamblerSentenceLang.process(null));
        assertTrue(GboardRamblerSentenceLang.wellFormed("বাংলা")); assertFalse(GboardRamblerSentenceLang.wellFormed("\u09beবাংলা"));
        assertEquals("আবাংলা", GboardRamblerSentenceLang.repair("\u09beবাংলা"));
        String tr = GboardRamblerSentenceLang.trace("Ami new feature test korbo.");
        assertNotNull(tr); assertFalse(tr.isEmpty()); assertTrue(tr.contains("[BN") || tr.contains("[EN"));
    }

    private static boolean containsBengali(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) >= '\u0980' && s.charAt(i) <= '\u09FF') return true;
        return false;
    }

    private static boolean containsExactLatinWord(String text, String word) {
        return text != null && word != null && Pattern.compile("(?i)(?<![A-Za-z])" + Pattern.quote(word) + "(?![A-Za-z])").matcher(text).find();
    }
}
