package app.template.extension.runna;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RunnaReferCardLogicTest {

    @Test
    public void targetCardIsFoundBeforeAndAfterTheHijack() {
        assertTrue(RunnaReferCardLogic.isTargetCard(
                "Refer a friend, Each friend you refer earns you a $12.50 Runna apparel voucher"));
        assertTrue(RunnaReferCardLogic.isTargetCard(
                "Morphe patches, Premium unlock, tracker debloat and runtime privacy switches."));
        assertFalse(RunnaReferCardLogic.isTargetCard("Runna Levels, Earn points. Reach your goals."));
        assertFalse(RunnaReferCardLogic.isTargetCard("Referral Code"));
        assertFalse(RunnaReferCardLogic.isTargetCard(null));
    }

    @Test
    public void titleAndSubtitleAreRecognisedOnBothSides() {
        assertTrue(RunnaReferCardLogic.isTitle("Refer a friend"));
        assertTrue(RunnaReferCardLogic.isTitle("Morphe patches"));
        assertTrue(RunnaReferCardLogic.isTitle("  Morphe patches  "));
        assertFalse(RunnaReferCardLogic.isTitle("Referral Code"));
        assertFalse(RunnaReferCardLogic.isTitle(null));

        assertTrue(RunnaReferCardLogic.isSubtitle(
                "Each friend you refer earns you a $12.50 Runna apparel voucher - invite your whole crew!"));
        assertTrue(RunnaReferCardLogic.isSubtitle(
                "Premium unlock, tracker debloat and runtime privacy switches."));
        assertFalse(RunnaReferCardLogic.isSubtitle("Earn points. Reach your goals."));
        assertFalse(RunnaReferCardLogic.isSubtitle(null));
    }

    @Test
    public void tapNeedsSmallMovementAndShortDuration() {
        assertTrue(RunnaReferCardLogic.isTap(4f, -3f, 120L, 24f));
        assertTrue(RunnaReferCardLogic.isTap(24f, 24f, 500L, 24f));
        // A scroll moves the finger beyond the touch slop.
        assertFalse(RunnaReferCardLogic.isTap(40f, 0f, 120L, 24f));
        assertFalse(RunnaReferCardLogic.isTap(0f, -31f, 120L, 24f));
        // A long press is not a tap.
        assertFalse(RunnaReferCardLogic.isTap(0f, 0f, 900L, 24f));
        assertFalse(RunnaReferCardLogic.isTap(0f, 0f, -5L, 24f));
    }

    @Test
    public void translationIsAbsoluteSoRepeatedPassesDoNotDrift() {
        // The title is laid out at x=96, the icon sat at x=40.
        float translation = RunnaReferCardLogic.translationFor(40f, 96f);
        assertEquals(-56f, translation, 0.01f);
        // Applying it again from the already shifted position lands on the same
        // absolute place: the layout position does not include the translation.
        assertEquals(translation, RunnaReferCardLogic.translationFor(40f, 96f), 0.01f);
    }

    @Test
    public void subtitleKeepsItsOffsetFromTheTitle() {
        float titleLayout = 96f;
        float subtitleLayout = 96f;
        float iconLeft = 40f;
        float subtitleTarget = iconLeft + (subtitleLayout - titleLayout);
        assertEquals(40f, subtitleTarget, 0.01f);
        // An indented subtitle keeps the indent.
        assertEquals(56f, iconLeft + (112f - titleLayout), 0.01f);
    }
}
