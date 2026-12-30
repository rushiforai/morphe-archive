package app.template.extension.sofascore;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashSet;

import org.junit.After;
import org.junit.Test;

import app.template.extension.hevalcontrols.SettingsOn;

public class NewsWordsTest {
    @After
    public void stop() {
        SettingsOn.reset();
    }

    @Test
    public void onlyAHeadlineWithAWholeWordGoes() {
        SettingsOn.start(NewsWords.FEATURE_ID, new HashSet<>(Arrays.asList("transfer", "Real Madrid")));
        assertTrue(NewsWords.hidden("Transfer news: who moves in January"));
        assertTrue(NewsWords.hidden("How real madrid came back"));
        assertFalse(NewsWords.hidden("Transfers are closed"));
        assertFalse("a post without a headline stays", NewsWords.hidden(new Object()));
        assertFalse("a resumed card stays", NewsWords.hidden(null));
    }

    @Test
    public void aWordInTheTextIsEnough() {
        SettingsOn.start(NewsWords.FEATURE_ID, new HashSet<>(Arrays.asList("Alysson")));
        assertTrue(NewsWords.hidden(new StringBuilder("Spotlight: Alysson, 20 years old")));
        assertFalse(NewsWords.hidden(new StringBuilder("Spotlight: someone else")));
    }

    @Test
    public void withoutWordsEverythingStays() {
        assertFalse("settings not started", NewsWords.hidden("Transfer news"));
        SettingsOn.start(NewsWords.FEATURE_ID, new HashSet<String>());
        assertFalse(NewsWords.hidden("Transfer news"));
    }
}
