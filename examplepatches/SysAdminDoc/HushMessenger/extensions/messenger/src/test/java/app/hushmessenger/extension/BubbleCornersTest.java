package app.hushmessenger.extension;

import android.content.res.Resources;
import android.os.Looper;
import android.view.View;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class BubbleCornersTest {
    /** 591's radii on a 3x screen: the small inner corner and the big outer one, in px. */
    private static final int SMALL = 12, BIG = 54;
    /** The same two in dp: the dimens 0x7f1a0000 and 0x7f1a000a the holder's constructor reads on 591. */
    private static final int SMALL_DP = 4, BIG_DP = 18;

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        BubbleCorners.resetForTests();
        ShadowToast.reset();
    }

    /** [dp] in px on this screen, rounded the way getDimensionPixelSize rounds. */
    private static int px(int dp) {
        return Math.round(dp * Resources.getSystem().getDisplayMetrics().density);
    }

    private static void square(String size) {
        Settings.preferences.edit().putBoolean(BubbleCorners.SQUARE, true).putString(BubbleCorners.SIZE, size).commit();
    }

    @After public void forget() {
        BubbleCorners.resetForTests();
    }

    /** What the holder ends up with: its small field, then its big one, each asked beside the other. */
    private static int[] corners() {
        return new int[] {BubbleCorners.corner(SMALL, BIG), BubbleCorners.corner(BIG, SMALL)};
    }

    @Test public void offKeepsMessengersCornersRoundEvensThemOutAndSquareWinsOverRound() {
        assertArrayEquals(new int[] {SMALL, BIG}, corners());
        assertNull(Settings.heldUntilRestart(BubbleCorners.ROUND));

        BubbleCorners.resetForTests();
        Settings.preferences.edit().putBoolean(BubbleCorners.ROUND, true).commit();
        assertArrayEquals("Round gives every corner the big radius", new int[] {BIG, BIG}, corners());
        assertTrue(Settings.lastActive(BubbleCorners.ROUND) > 0);

        BubbleCorners.resetForTests();
        Settings.preferences.edit().putBoolean(BubbleCorners.SQUARE, true).commit();
        int square = BubbleCorners.squarePx();
        assertTrue(square > 0 && square < SMALL);
        assertArrayEquals("Square wins when both are on", new int[] {square, square}, corners());
    }

    @Test public void theShapeIsHeldForTheRunAndTheSettingsSayARestartIsWaiting() {
        Settings.preferences.edit().putBoolean(BubbleCorners.ROUND, true).commit();
        assertArrayEquals(new int[] {BIG, BIG}, corners());
        Settings.preferences.edit().putBoolean(BubbleCorners.ROUND, false).commit();
        assertArrayEquals("Messenger keeps what it read, so the answer does too", new int[] {BIG, BIG}, corners());
        assertEquals(Boolean.TRUE, Settings.heldUntilRestart(BubbleCorners.ROUND));
        assertNull(Settings.heldUntilRestart(BubbleCorners.SQUARE));
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertArrayEquals(new int[] {BIG, BIG}, corners());
    }

    @Test public void bothSwitchesSitUnderThemeStartOffAndAreExperimental() {
        for (String key : new String[] {BubbleCorners.ROUND, BubbleCorners.SQUARE}) {
            assertTrue(key, Settings.installed.contains(key));
            String[] row = Arrays.stream(SettingsActivity.CONTROLS).filter(c -> c[0].equals(key)).findFirst().orElseThrow();
            assertEquals("theme", row[3]);
            assertTrue(row[2].contains("Restart Messenger"));
            assertTrue(SettingsActivity.EXPERIMENTAL.contains(key));
            assertFalse(Settings.preferences.contains(key));
        }
    }

    /**
     * Every corner takes the picked size, capped at Messenger's big one. Messenger's small corner is 4 dp, so a cap of
     * min(own, other, size) would leave 8 and 12 drawing exactly like 4: the screen here is the 3x one SMALL and BIG are
     * measured on, since at 1x those px read as 12 and 54 dp and hide that.
     */
    @Config(qualifiers = "xxhdpi")
    @Test public void eachCornerSizeGivesEveryCornerThatSize() {
        assertEquals("the radii above are a 3x screen's", 3f, Resources.getSystem().getDisplayMetrics().density, 0f);
        assertEquals(SMALL, px(SMALL_DP));
        assertEquals(BIG, px(BIG_DP));
        assertArrayEquals(new String[] {"2", "4", "8", "12"}, BubbleCorners.SIZES);
        for (String size : BubbleCorners.SIZES) {
            BubbleCorners.resetForTests();
            square(size);
            int corner = px(Integer.parseInt(size));
            assertTrue(size + " dp stays squarer than Messenger's outer corner", corner < BIG);
            assertArrayEquals(size + " dp", new int[] {corner, corner}, corners());
        }
        assertTrue("8 and 12 round the small corners more than Messenger does", px(8) > SMALL && px(12) > px(8));
    }

    @Config(qualifiers = "xxhdpi")
    @Test public void squareKeepsFourDpUntilASizeIsPickedAndIgnoresOneThisBuildDoesntOffer() {
        assertEquals("4", BubbleCorners.STANDARD);
        assertEquals(BubbleCorners.STANDARD, BubbleCorners.picked());
        Settings.preferences.edit().putBoolean(BubbleCorners.SQUARE, true).commit();
        int before = Math.min(Math.min(SMALL, BIG), px(4));
        assertArrayEquals("what Square drew before there was a choice", new int[] {before, before}, corners());

        BubbleCorners.resetForTests();
        Settings.preferences.edit().putString(BubbleCorners.SIZE, "6").commit();
        assertEquals("a size this build doesn't offer", BubbleCorners.STANDARD, BubbleCorners.picked());
        assertArrayEquals(new int[] {before, before}, corners());
        Settings.preferences.edit().putString(BubbleCorners.SIZE, "12").commit();
        assertEquals("12", BubbleCorners.picked());
    }

    @Config(qualifiers = "xxhdpi")
    @Test public void theSizeIsHeldForTheRunLikeTheShape() {
        square("8");
        assertArrayEquals(new int[] {px(8), px(8)}, corners());
        Settings.preferences.edit().putString(BubbleCorners.SIZE, "2").commit();
        assertArrayEquals("Messenger keeps the corners it read, so the size waits too", new int[] {px(8), px(8)}, corners());
        BubbleCorners.resetForTests();
        assertArrayEquals("the next run takes the new size", new int[] {px(2), px(2)}, corners());
        Settings.preferences.edit().putBoolean(BubbleCorners.ROUND, true).putBoolean(BubbleCorners.SQUARE, false).commit();
        BubbleCorners.resetForTests();
        assertArrayEquals("Round leaves the size alone", new int[] {BIG, BIG}, corners());
    }

    private static boolean inside(View view, ViewParent block) {
        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) if (parent == block) return true;
        return false;
    }

    @Config(sdk = 36)
    @Test public void theCornerSizesSitUnderSquareAndATapSavesOne() {
        Settings.preferences.edit().putBoolean(BubbleCorners.SQUARE, true).commit();
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            RadioGroup group = root.findViewWithTag("square_bubbles_size_choices");
            assertNotNull(group);
            assertTrue("in Square's block, under its switch", inside(root.findViewWithTag(BubbleCorners.SQUARE), group.getParent()));
            assertEquals(BubbleCorners.SIZES.length, group.getChildCount());
            RadioButton standard = root.findViewWithTag(BubbleCorners.SIZE + "_4");
            assertTrue("4 dp shows until one is picked", standard.isChecked());
            View restart = root.findViewWithTag("restart_row");
            assertEquals("nothing waits yet", View.GONE, restart.getVisibility());
            RadioButton rounder = root.findViewWithTag(BubbleCorners.SIZE + "_12");
            assertEquals("12 dp", rounder.getText().toString());
            rounder.performClick();
            assertEquals("12", Settings.preferences.getString(BubbleCorners.SIZE, null));
            assertTrue(rounder.isChecked());
            assertFalse(standard.isChecked());
            assertEquals("Bubble corners at 12 dp once Messenger restarts", ShadowToast.getTextOfLatestToast());
            assertEquals("Messenger reads its corners as it starts", View.VISIBLE, restart.getVisibility());
            standard.performClick();
            assertEquals("back to what Messenger read, so nothing waits", View.GONE, restart.getVisibility());

            // The help under the sizes is found by search too.
            EditText search = root.findViewWithTag("find_control");
            search.setText("squarest");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(root.findViewWithTag(BubbleCorners.SQUARE).isShown());
            assertFalse(root.findViewWithTag(BubbleCorners.ROUND).isShown());
        }
    }

    @Config(sdk = 36)
    @Test public void whileSquareIsOffAPickedSizeLeavesNothingWaiting() {
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            ((View) root.findViewWithTag(BubbleCorners.SIZE + "_8")).performClick();
            assertEquals("8", Settings.preferences.getString(BubbleCorners.SIZE, null));
            assertEquals("a restart wouldn't use it", View.GONE, root.findViewWithTag("restart_row").getVisibility());
        }
    }

    @Test public void aBackupCarriesTheSizeOnlyWithSquare() {
        Settings.preferences.edit().putBoolean(BubbleCorners.SQUARE, true).putString(BubbleCorners.SIZE, "12").commit();
        String backup = ChoiceCodec.encode(Settings.preferences, Set.of(BubbleCorners.SQUARE));
        assertEquals(Map.of("paused", false, BubbleCorners.SQUARE, true, BubbleCorners.SIZE, "12"), ChoiceCodec.parse(backup));
        assertFalse(ChoiceCodec.encode(Settings.preferences, Set.of(BubbleCorners.ROUND)).contains(BubbleCorners.SIZE));
        assertEquals("8", ChoiceCodec.clean(ChoiceCodec.value(BubbleCorners.SIZE), "8"));
        assertNull("a size this build doesn't offer", ChoiceCodec.clean(ChoiceCodec.value(BubbleCorners.SIZE), "16"));
    }
}
