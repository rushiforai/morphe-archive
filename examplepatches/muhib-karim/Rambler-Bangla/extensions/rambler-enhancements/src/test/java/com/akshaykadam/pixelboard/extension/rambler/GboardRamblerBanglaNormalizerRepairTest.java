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
}
