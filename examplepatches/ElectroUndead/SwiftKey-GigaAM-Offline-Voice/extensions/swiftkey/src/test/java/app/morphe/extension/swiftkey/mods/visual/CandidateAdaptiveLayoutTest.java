package app.morphe.extension.swiftkey.mods.visual;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class CandidateAdaptiveLayoutTest {

    @Test
    public void equalWordWidthsKeepSymmetricThreeSlots() {
        float[] w = KeyDrawHook.computeDynamicCandidateWeights(new float[]{180f, 180f, 180f});
        assertEquals(3, w.length);
        assertEquals(1f / 3f, w[0], 0.002f);
        assertEquals(1f / 3f, w[1], 0.002f);
        assertEquals(1f / 3f, w[2], 0.002f);
    }

    @Test
    public void longWordBorrowsWidthFromShorterNeighbors() {
        // Simulates "Приветствую" (330) | "Привет" (180) | "Привезли" (240)
        float[] w = KeyDrawHook.computeDynamicCandidateWeights(new float[]{330f, 180f, 240f});
        assertEquals(3, w.length);
        assertEquals(1.0f, w[0] + w[1] + w[2], 0.002f);
        assertTrue("Long left word should get >38% width, got " + w[0], w[0] > 0.38f);
        assertTrue("Medium right word should exceed shorter center, got " + w[2] + " vs " + w[1], w[2] > w[1]);
        assertTrue("Short center word keeps >=22% tap target, got " + w[1], w[1] >= 0.22f);
    }

    @Test
    public void extremeAsymmetryRespectsMinAndMaxWeightBounds() {
        // Simulates "Здравствуйте" (420) | "я" (30) | "в" (30)
        float[] w = KeyDrawHook.computeDynamicCandidateWeights(new float[]{420f, 30f, 30f});
        assertEquals(1.0f, w[0] + w[1] + w[2], 0.002f);
        assertTrue("Max weight capped at 0.50, got " + w[0], w[0] <= 0.505f);
        assertTrue("Min weight floored at 0.22, got " + w[1], w[1] >= 0.219f);
        assertTrue("Min weight floored at 0.22, got " + w[2], w[2] >= 0.219f);
    }

    @Test
    public void emptyTrailingSlotCollapsesSoActiveWordsFillStrip() {
        float[] twoWords = KeyDrawHook.computeDynamicCandidateWeights(new float[]{360f, 360f, 0f});
        assertEquals(0.5f, twoWords[0], 0.002f);
        assertEquals(0.5f, twoWords[1], 0.002f);
        assertEquals(0.0f, twoWords[2], 0.001f);

        float[] oneWord = KeyDrawHook.computeDynamicCandidateWeights(new float[]{0f, 240f, 0f});
        assertEquals(0.0f, oneWord[0], 0.001f);
        assertEquals(1.0f, oneWord[1], 0.002f);
        assertEquals(0.0f, oneWord[2], 0.001f);
    }

    @Test
    public void safeCandidateScaleNeverShrinksBelowRequestedWhenUnderOne() {
        assertEquals(0.8f, KeyDrawHook.computeSafeCandidateScale(0.8f, 250f, 300f, 2.8f), 0.001f);
        assertEquals(1.0f, KeyDrawHook.computeSafeCandidateScale(1.0f, 250f, 300f, 2.8f), 0.001f);
    }

    @Test
    public void safeCandidateScaleGrantsFullScaleToShortWordsAndClampsLongWords() {
        // Short word "Привет" (~165px) inside 320px slot at 1.4x fits completely
        float shortScale = KeyDrawHook.computeSafeCandidateScale(1.4f, 320f, 165f, 2.8f);
        assertEquals(1.4f, shortScale, 0.001f);

        // Long word "Приветствую" (~310px) inside 380px slot at 1.4x must clamp below 1.4x so it never clips
        float longScale = KeyDrawHook.computeSafeCandidateScale(1.4f, 380f, 310f, 2.8f);
        assertTrue("Long word scale must stay >= 1.0, got " + longScale, longScale >= 1.0f);
        assertTrue("Long word scale must clamp below 1.4 to avoid edge clipping, got " + longScale, longScale < 1.15f);
    }

    @Test
    public void overflowAwareWeightsStaySymmetricWhenAllWordsFitEqualSlots() {
        // "алло" (197px) | "привет" (262px) | "I" (85px) inside 984px row (328px equal slot)
        float[] w = KeyDrawHook.computeDynamicCandidateWeights(new float[]{197f, 262f, 85f}, 984f);
        assertEquals(1f / 3f, w[0], 0.001f);
        assertEquals(1f / 3f, w[1], 0.001f);
        assertEquals(1f / 3f, w[2], 0.001f);
    }

    @Test
    public void overflowAwareWeightsTransferOnlyNeededSpaceToOverflowingWord() {
        // "Приветствую" (437px) overflows 328px equal slot; "Привет" (262px) & "Привезли" (300px) donate spare room
        float[] w = KeyDrawHook.computeDynamicCandidateWeights(new float[]{437f, 262f, 300f}, 984f);
        assertEquals(1.0f, w[0] + w[1] + w[2], 0.001f);
        assertTrue("Overflowing word should expand >0.42, got " + w[0], w[0] > 0.42f);
        assertTrue("Short center keeps >=262px (0.265), got " + w[1], w[1] >= 0.264f);
        assertTrue("Medium right keeps >=300px (0.304), got " + w[2], w[2] >= 0.303f);
    }

    @Test
    public void safeCandidateTextScaleClampsWideCustomFontAndNarrowKeyboardWithoutClipping() {
        // Wide custom serif "Переборщил" draws at 330px inside 310px slot even at 1.0x -> must fit inside availW
        float narrowFit = KeyDrawHook.computeSafeCandidateTextScale(1.0f, 310f, 110f, 330f, 48f, 2.8f);
        assertTrue("Must shrink below 1.0 when real font exceeds slot, got " + narrowFit, narrowFit < 0.88f);
        assertTrue("Must stay readable (>=0.55), got " + narrowFit, narrowFit >= 0.55f);

        // Short word "Я" (28px) at 1.4x inside 310x110 slot gets full 1.4x (pill itself stays 1.0x!)
        float shortFit = KeyDrawHook.computeSafeCandidateTextScale(1.4f, 310f, 110f, 28f, 48f, 2.8f);
        assertEquals(1.4f, shortFit, 0.001f);

        // Shrunk strip height (68px) + 1.5x requested font scale clamps vertically so text never clips top/bottom
        float shrunkStripFit = KeyDrawHook.computeSafeCandidateTextScale(1.5f, 310f, 68f, 120f, 52f, 2.8f);
        assertTrue("Shrunk strip must clamp vertical scale below 1.2, got " + shrunkStripFit, shrunkStripFit < 1.2f);
    }
}
