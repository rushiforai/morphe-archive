package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import org.junit.Test;

/** Golden regression suite for the deterministic OmicronLab Avro Phonetic 5 parser & autocorrect loader. */
public final class RamblerAvroPhoneticParserTest {
    @Test
    public void coreWordsMatchOmicronLabAvro5Rules() {
        String[][] cases = {
            {"ami", "আমি"},
            {"amar", "আমার"},
            {"bangladesh", "বাংলাদেশ"},
            {"somossa", "সমসসা"},
            {"kotha", "কথা"},
            {"bhalo", "ভাল"},
            {"valo", "ভাল"},
            {"Taka", "টাকা"},
            {"Dhaka", "ঢাকা"},
            {"Thik", "ঠিক"},
            {"du:kho", "দুঃখ"},
            {"ca^d", "চাঁদ"},
            {"ortho", "অরথ"},
            {"prothom", "প্রথম"},
            {"swadhin", "স্বাধিন"},
            {"bybohar", "ব্যবহার"},
            {"kShoma", "ক্ষমা"},
            {"kshoma", "কশমা"},
            {"Ng", "ঙ"},
            {"ng", "ং"},
            {"NG", "ঞ"},
            {"bangla", "বাংলা"},
            {"baNla", "বাণলা"},
            {"rri", "ঋ"},
            {"krisTi", "ক্রিস্টি"},
            {"krishTi", "ক্রিশটি"},
            {"t``", "ৎ"},
            {"hothat``", "হথাৎ"},
            {"hoThat``", "হঠাৎ"},
            {"ami,,k", "আমি্\u200cক"},
            {"OIrabot", "ঐরাবত"},
            {"OUpodeshik", "ঔপদেশিক"},
            {"rZ", "র\u200d্য"},
            {"ry", "র\u200d্য"},
            {"surZo", "সুর\u200d্য"},
            {"suryo", "সুর\u200d্য"},
            {".", "।"},
            {"..", "।।"},
            {"...", "..."},
            {"1234567890", "১২৩৪৫৬৭৮৯০"},
            {"bOro", "বোর"},
            {"boro", "বর"},
            {"boRo", "বড়"},
            {"bOrO", "বোরো"},
            {"meyE", "মেয়ে"},
            {"meye", "মেয়ে"},
            {"baRi", "বাড়ি"},
            {"bari", "বারি"},
            {"goRa", "গড়া"},
            {"dhoka", "ধকা"},
            {"Dhoka", "ঢকা"},
            {"jibon", "জিবন"},
            {"desh", "দেশ"},
            {"manush", "মানুশ"},
            {"priyo", "প্রিয়"},
            {"sundor", "সুন্দর"},
            {"bhasha", "ভাশা"},
            {"bhasa", "ভাসা"},
            {"shobdo", "শব্দ"},
            {"sobdo", "সব্দ"},
            {"sotyo", "সত্য"},
            {"satya", "সাত্যা"},
            {"kintu", "কিন্তু"},
            {"ekhon", "এখন"},
            {"kemon", "কেমন"},
            {"achen", "আছেন"},
            {"acchi", "আচ্ছি"},
            {"khub", "খুব"},
            {"onek", "অনেক"},
            {"biggan", "বিজ্ঞান"},
            {"sohoj", "সহজ"},
            {"onurodh", "অনুরধ"},
            {"korte", "করতে"},
            {"cacci", "চাচ্চি"},
            {"dhonyobad", "ধন্যবাদ"},
            {"asole", "আসলে"},
            {"amader", "আমাদের"},
            {"kothao", "কথাও"},
            {"somoy", "সময়"},
            {"shuru", "শুরু"},
            {"tumi", "তুমি"},
            {"apni", "আপ্নি"},
            {"tader", "তাদের"},
            {"jodi", "জদি"},
            {"tobe", "তবে"},
            {"ba$la", "বা৳লা"},
            {"a`", "া"},
            {"i`", "ি"},
            {"e`", "ে"},
            {"o`", ""},
            {"u`", "ু"},
            {"OI`", "ৈ"},
            {"OU`", "ৌ"},
            {"rri`", "ৃ"},
            {".`", "."},
            {":`", ":"},
            {"^`", "^"},
            {"`", ""},
        };
        assertTrue("Expected Avro phonetic rule table to load", RamblerAvroPhoneticParser.isLoaded());
        for (String[] tc : cases) {
            assertEquals("Avro input: " + tc[0], tc[1], RamblerAvroPhoneticParser.parseStrict(tc[0]));
        }
    }

    @Test
    public void caseInsensitiveLettersFoldWhileCaseSensitiveStayDistinct() {
        assertEquals("আমি", RamblerAvroPhoneticParser.parseStrict("AMi"));
        assertEquals("আমী", RamblerAvroPhoneticParser.parseStrict("AMI"));
        assertEquals("ক", RamblerAvroPhoneticParser.parseStrict("K"));
        assertEquals("বাঞলাডেষ", RamblerAvroPhoneticParser.parseStrict("BANGLADESH"));
        assertNotEquals(RamblerAvroPhoneticParser.parseStrict("taka"), RamblerAvroPhoneticParser.parseStrict("Taka"));
        assertNotEquals(RamblerAvroPhoneticParser.parseStrict("dhaka"), RamblerAvroPhoneticParser.parseStrict("Dhaka"));
        assertNotEquals(RamblerAvroPhoneticParser.parseStrict("thik"), RamblerAvroPhoneticParser.parseStrict("Thik"));
        assertNotEquals(RamblerAvroPhoneticParser.parseStrict("bari"), RamblerAvroPhoneticParser.parseStrict("baRi"));
    }

    @Test
    public void digitsAndAutoDariFlagsRespectSettingsAndMixedInput() {
        assertEquals("2026", RamblerAvroPhoneticParser.parse("2026", false, true));
        assertEquals("২০২৬", RamblerAvroPhoneticParser.parse("2026", true, true));
        assertEquals("আমি.", RamblerAvroPhoneticParser.parse("ami.", true, false));
        assertEquals("আমি।", RamblerAvroPhoneticParser.parse("ami.", true, true));
        assertEquals("ami...", RamblerAvroPhoneticParser.parse("ami...", false, false).replace("আমি", "ami"));
        assertEquals("আমি 2026.", RamblerAvroPhoneticParser.parse("ami 2026.", false, false));
        assertEquals("আমি ২০২৬।", RamblerAvroPhoneticParser.parse("ami 2026.", true, true));
        assertEquals("", RamblerAvroPhoneticParser.parse("", true, true));
        assertEquals("", RamblerAvroPhoneticParser.parse(null, true, true));
    }

    @Test
    public void autocorrectAssetLoadsCleanlyAndContainsExpectedEntries() {
        int size = RamblerAvroAutoCorrect.size();
        assertTrue("Expected >1500 filtered autocorrect entries, got " + size, size > 1500);
        assertNull(RamblerAvroAutoCorrect.lookupCanonical(""));
        assertNull(RamblerAvroAutoCorrect.lookupCanonical(null));
    }
}
