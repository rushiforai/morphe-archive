package app.southstar21.extension.instagram.liquidglass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.southstar21.extension.instagram.settings.TestPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class InstagramStyleTest {
    private static final int HEADER = InstagramStyle.HEADER, SHARE = InstagramStyle.SHARE, COMMENTS = InstagramStyle.COMMENTS;
    private static final int FOLLOW = InstagramStyle.FOLLOW, OWN = InstagramStyle.OWN, GLASSY = InstagramStyle.GLASSY;

    @Before
    public void setUp() {
        TestPreferences.install();
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    private static void assertGlass(boolean header, boolean share, boolean comments) {
        assertEquals("header", header, InstagramStyle.glassy(HEADER));
        assertEquals("share menu", share, InstagramStyle.glassy(SHARE));
        assertEquals("comments", comments, InstagramStyle.glassy(COMMENTS));
    }

    @Test
    public void nothingIsPickedOrChangedBeforeTheUserPicks() {
        for (int part = 0; part < InstagramStyle.PARTS; part++) assertEquals(FOLLOW, InstagramStyle.pick(part));
        assertGlass(true, true, false);
        assertTrue(InstagramStyle.pickedApart().isEmpty());
    }

    @Test
    public void everyPartFollowsTheStyle() {
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        assertEquals(InstagramStyle.SOLID, InstagramStyle.current());
        assertGlass(false, false, false);
        assertTrue(InstagramStyle.matches());
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertEquals(InstagramStyle.GLASS, InstagramStyle.current());
        assertGlass(true, true, true);
        InstagramStyle.pickStyle(InstagramStyle.EXPRESSIVE);
        assertEquals(InstagramStyle.EXPRESSIVE, InstagramStyle.current());
        assertGlass(false, false, false);
        assertTrue(InstagramStyle.matches());
    }

    @Test
    public void aPickedPartStaysThroughEveryStyle() {
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        InstagramStyle.pickPart(COMMENTS, GLASSY);
        assertGlass(false, false, true);
        assertEquals(Collections.singletonList(COMMENTS), InstagramStyle.pickedApart());
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertTrue(InstagramStyle.pickedApart().isEmpty());
        InstagramStyle.pickStyle(InstagramStyle.EXPRESSIVE);
        assertGlass(false, false, true);
        assertEquals(GLASSY, InstagramStyle.pick(COMMENTS));
    }

    private static void assertExpressive(boolean header, boolean share, boolean comments) {
        assertEquals("header", header, InstagramStyle.expressive(HEADER));
        assertEquals("share menu", share, InstagramStyle.expressive(SHARE));
        assertEquals("comments", comments, InstagramStyle.expressive(COMMENTS));
    }

    @Test
    public void onlyTheExpressiveStyleMakesPartsExpressive() {
        assertExpressive(false, false, false);
        InstagramStyle.pickStyle(InstagramStyle.EXPRESSIVE);
        assertEquals(LiquidGlassNavBarPatch.SETTINGS.isActive(), InstagramStyle.expressive(HEADER));
        InstagramStyle.pickPart(HEADER, OWN);
        InstagramStyle.pickPart(COMMENTS, GLASSY);
        assertFalse(InstagramStyle.expressive(HEADER));
        assertFalse(InstagramStyle.expressive(COMMENTS));
        assertFalse(InstagramStyle.matches());
        assertEquals(Arrays.asList(HEADER, COMMENTS), InstagramStyle.pickedApart());
        InstagramStyle.followEverywhere();
        assertTrue(InstagramStyle.matches());
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        assertExpressive(false, false, false);
    }

    @Test
    public void glassSwitchesFromBeforeTheStylesDontHoldExpressiveBack() {
        LiquidGlassNavBarPatch.GLASS_COMMENTS.set(true);
        LiquidGlassNavBarPatch.GLASS_SHARE_MENU.set(false);
        InstagramStyle.pickStyle(InstagramStyle.EXPRESSIVE);
        assertGlass(false, false, false);
        assertTrue(InstagramStyle.matches());
        for (int part = 0; part < InstagramStyle.PARTS; part++) assertEquals(FOLLOW, InstagramStyle.pick(part));
        // The glass turned off by hand is still off in the glass style.
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertGlass(true, false, true);
    }

    @Test
    public void aPartCanBeExpressiveInAnyStyle() {
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        InstagramStyle.pickPart(SHARE, InstagramStyle.SHAPED);
        assertEquals(InstagramStyle.SHAPED, InstagramStyle.pick(SHARE));
        assertGlass(true, false, true);
        assertEquals(Collections.singletonList(SHARE), InstagramStyle.pickedApart());
        InstagramStyle.pickStyle(InstagramStyle.EXPRESSIVE);
        assertTrue(InstagramStyle.matches());
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        assertEquals(InstagramStyle.SHAPED, InstagramStyle.pick(SHARE));
        // Its glass switched on by hand since wins.
        LiquidGlassNavBarPatch.GLASS_SHARE_MENU.set(true);
        assertEquals(GLASSY, InstagramStyle.pick(SHARE));
    }

    @Test
    public void aSwitchFlippedByHandCountsAsPicked() {
        // Before any style was picked, against the default.
        LiquidGlassNavBarPatch.GLASS_SHARE_MENU.set(false);
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertGlass(true, false, true);
        // And after, against what the style set.
        LiquidGlassNavBarPatch.HEADER_BLUR.set(false);
        assertEquals(OWN, InstagramStyle.pick(HEADER));
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertGlass(false, false, true);
        assertEquals(Arrays.asList(HEADER, SHARE), InstagramStyle.pickedApart());
    }

    @Test
    public void aSwitchFlippedAfterAPickWins() {
        InstagramStyle.pickPart(COMMENTS, GLASSY);
        LiquidGlassNavBarPatch.GLASS_COMMENTS.set(false);
        assertEquals(OWN, InstagramStyle.pick(COMMENTS));
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertFalse(InstagramStyle.glassy(COMMENTS));
    }

    @Test
    public void followingEverywhereForgetsThePicks() {
        InstagramStyle.pickPart(HEADER, OWN);
        InstagramStyle.pickPart(COMMENTS, GLASSY);
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        InstagramStyle.followEverywhere();
        assertGlass(true, true, true);
        for (int part = 0; part < InstagramStyle.PARTS; part++) assertEquals(FOLLOW, InstagramStyle.pick(part));
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        assertGlass(false, false, false);
    }

    @Test
    public void onePartAsGlassDoesNotLightUpTheRest() {
        LiquidGlassNavBarPatch.pickStyle(true, false);
        LiquidGlassNavBarPatch.EFFECTS.enabled.set(false);
        LiquidGlassNavBarPatch.GLASS_CHATS.set(true);
        InstagramStyle.pickPart(COMMENTS, GLASSY);
        assertGlass(false, false, true);
        assertFalse(LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_CHATS));
        // They were only kept off, not picked: the glass style still brings them, and Reels.
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertGlass(true, true, true);
        assertTrue(LiquidGlassNavBarPatch.REELS_BLUR.get());
    }

    @Test
    public void theGlassStyleTurnsTheGlassAndTheBarOn() {
        LiquidGlassNavBarPatch.EFFECTS.enabled.set(false);
        LiquidGlassNavBarPatch.SETTINGS.enabled.set(false);
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertTrue(LiquidGlassNavBarPatch.SETTINGS.enabled.get());
        assertGlass(true, true, true);
    }

    @Test
    public void reelsGlassSwitchedOffByHandStaysOff() {
        LiquidGlassNavBarPatch.REELS_BLUR.set(false);
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertFalse(LiquidGlassNavBarPatch.REELS_BLUR.get());
    }

    @Test
    public void aResetClearsThePicks() {
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        InstagramStyle.pickPart(HEADER, GLASSY);
        LiquidGlassNavBarPatch.EFFECTS.reset();
        for (int part = 0; part < InstagramStyle.PARTS; part++) assertEquals(FOLLOW, InstagramStyle.pick(part));
    }

    @Test
    public void fullScreenReelsAreForTheSolidBarsWithACautionOnPlainSolid() {
        InstagramStyle.pickStyle(InstagramStyle.EXPRESSIVE);
        assertFalse(LiquidGlassNavBarPatch.solidFullScreenSet());
        LiquidGlassNavBarPatch.SOLID_FULL_SCREEN.set(true);
        LiquidGlassNavBarPatch.EXTEND_CONTENT.set(true);
        assertTrue(LiquidGlassNavBarPatch.solidFullScreenSet());
        assertEquals("Full screen, round buttons", InstagramStyle.reelsValue());
        assertFalse(LiquidGlassNavBarPatch.SOLID_FULL_SCREEN.cautionWhen.getAsBoolean());
        InstagramStyle.pickStyle(InstagramStyle.SOLID);
        assertTrue(LiquidGlassNavBarPatch.solidFullScreenSet());
        assertEquals("Full screen", InstagramStyle.reelsValue());
        assertTrue(LiquidGlassNavBarPatch.SOLID_FULL_SCREEN.cautionWhen.getAsBoolean());
        InstagramStyle.pickStyle(InstagramStyle.GLASS);
        assertFalse(LiquidGlassNavBarPatch.solidFullScreenSet());
    }

    @Test
    public void aFloatingBarNeedsPagesBehindItForFullScreen() {
        InstagramStyle.pickStyle(InstagramStyle.EXPRESSIVE);
        LiquidGlassNavBarPatch.SOLID_FULL_SCREEN.set(true);
        LiquidGlassNavBarPatch.EXTEND_CONTENT.set(false);
        assertFalse(LiquidGlassNavBarPatch.solidFullScreenSet());
        LiquidGlassNavBarPatch.EXPRESSIVE_BAR.set(ExpressiveLayout.DOCKED - 1);
        assertTrue(LiquidGlassNavBarPatch.solidFullScreenSet());
    }
}
