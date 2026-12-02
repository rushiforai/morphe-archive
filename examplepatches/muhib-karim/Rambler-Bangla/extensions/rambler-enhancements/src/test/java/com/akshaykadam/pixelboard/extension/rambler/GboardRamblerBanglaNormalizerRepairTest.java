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
}
