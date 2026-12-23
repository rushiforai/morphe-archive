/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import org.junit.Test;

/** The color math on its own, with a purple phone over Telegram's blue and green themes. */
public class PaletteColorsTest {
    private static final int BLUE = 0xFF229AF0, OWN_BLUE = 0xFFE0F2FF, OWN_GREEN = 0xFFEFFDDE;
    private static final double PURPLE_HUE = PaletteColors.hue(PaletteColors.lab(0xFF7F67BE));

    private final PaletteColors day = palette(BLUE, OWN_BLUE);

    private static PaletteColors palette(int accent, int bubble) {
        return new PaletteColors(DynamicColorsForTests.PURPLE, DynamicColorsForTests.PURPLE_GRAY, accent, bubble);
    }

    private static double light(int color) { return PaletteColors.lab(color)[0]; }
    private static double tint(int color) { return PaletteColors.tint(PaletteColors.lab(color)); }
    private static double fromPurple(int color) { return PaletteColors.gap(PaletteColors.hue(PaletteColors.lab(color)), PURPLE_HUE); }

    @Test public void labReadsTheKnownCorners() {
        assertArrayEquals(new double[]{100, 0, 0}, PaletteColors.lab(0xFFFFFFFF), 0.05);
        assertArrayEquals(new double[]{0, 0, 0}, PaletteColors.lab(0xFF000000), 0.05);
        assertArrayEquals(new double[]{53.24, 80.09, 67.20}, PaletteColors.lab(0xFFFF0000), 0.1);
        assertArrayEquals(new double[]{32.30, 79.19, -107.86}, PaletteColors.lab(0xFF0000FF), 0.1);
        assertEquals(20, PaletteColors.gap(350, 10), 1e-9);
        assertEquals(180, PaletteColors.gap(0, 180), 1e-9);
    }

    @Test public void everyBlueTakesThePhonesAccentAndStaysAsLight() {
        for (int blue : new int[]{BLUE, 0xFF2678B6, 0xFF52ADE9, 0xFF168ACD, 0xFF64B5EF, 0xFF1C93E3}) {
            int color = day.color("windowBackgroundWhiteBlueText", blue);
            String what = Integer.toHexString(blue) + " became " + Integer.toHexString(color);
            assertEquals(what, light(blue), light(color), 1);
            assertTrue(what, fromPurple(color) < 12);
            assertTrue(what, tint(color) > 30);
        }
    }

    @Test public void graysKeepTheirLightnessAndTakeOnlyAHintOfThePalette() {
        for (int gray : new int[]{0xFF222222, 0xFF8A8D92, 0xFFF0F0F0, 0xFFD9D9D9}) {
            int color = day.color("windowBackgroundWhiteGrayText", gray);
            assertEquals(Integer.toHexString(color), light(gray), light(color), 1);
            assertTrue(Integer.toHexString(color), tint(color) < 10);
        }
    }

    @Test public void colorsThatMeanSomethingStay() {
        for (int color : new int[]{0xFFE05356, 0xFF4BB34B, 0xFFF2994A, 0xFFFFC107}) {
            assertEquals(Integer.toHexString(color), color, day.color("text_RedBold", color));
        }
        for (String key : new String[]{"avatar_backgroundRed", "avatar_backgroundActionBarBlue2", "avatar_nameInMessageBlue", "statisticChartLine_blue",
                "voipgroup_soundButton", "premiumGradient1", "chat_serviceBackground", "chat_outPollCorrectAnswer", "wallpaperFileOffset", null}) {
            boolean kept = !"avatar_backgroundActionBarBlue2".equals(key);
            assertEquals(String.valueOf(key), kept, PaletteColors.kept(key));
        }
        assertFalse(PaletteColors.kept("avatar_backgroundActionBarBlue"));
        assertFalse(PaletteColors.kept("chat_outBubble"));
    }

    @Test public void howSeeThroughAColorIsNeverChanges() {
        assertEquals(0x40, day.color("listSelectorSDK21", 0x40229AF0) >>> 24);
        assertEquals("a color nobody sees stays", 0x00229AF0, day.color("listSelectorSDK21", 0x00229AF0));
    }

    @Test public void whitePagesTakeThePalettesPageColorAndOtherWhitesStayWhite() {
        int page = day.color("windowBackgroundWhite", 0xFFFFFFFF);
        assertNotEquals(0xFFFFFFFF, page);
        assertEquals(98, light(page), 0.6);
        assertEquals(0xFFFFFFFF, day.color("chat_inBubble", 0xFFFFFFFF));
        assertEquals(0xFFFFFFFF, day.color("featuredStickers_buttonText", 0xFFFFFFFF));
        assertEquals("AMOLED black stays black", 0xFF000000, day.color("windowBackgroundWhite", 0xFF000000));
    }

    @Test public void yourOwnBubblesTakeTheAccentInEveryThemeAndStandOutFromWhite() {
        for (int own : new int[]{OWN_BLUE, OWN_GREEN}) {
            PaletteColors theme = palette(BLUE, own);
            int bubble = theme.color("chat_outBubble", own);
            String what = Integer.toHexString(own) + " became " + Integer.toHexString(bubble);
            assertTrue(what, light(bubble) <= 92.6 && light(bubble) > 88);
            assertTrue(what, fromPurple(bubble) < 25);
            // What's written on it goes down by as much, so it reads as before.
            int time = own == OWN_GREEN ? 0xFF62AC55 : 0xFF6C9DC4;
            double before = light(own) - light(time), after = light(bubble) - light(theme.color("chat_outTimeText", time));
            assertEquals(what, before, after, 1.5);
            assertTrue(what, fromPurple(theme.color("chat_outTimeText", time)) < 12);
        }
        // Night's own bubble is dark already, so nothing is darkened.
        PaletteColors night = palette(0xFF3E88F6, 0xFF3E6A97);
        assertEquals(light(0xFF3E6A97), light(night.color("chat_outBubble", 0xFF3E6A97)), 1);
    }

    @Test public void aGrayChatBackgroundStaysGrayAndAColoredOneStaysColored() {
        assertTrue(tint(day.color("chat_wallpaper", 0xFF0E1621)) < 12);
        for (int green : new int[]{0xFFDBDDBB, 0xFF6BA587, 0xFFD5D88D, 0xFF88B884}) {
            int color = day.color("chat_wallpaper", green);
            assertEquals(light(green), light(color), 1);
            assertTrue(Integer.toHexString(color), fromPurple(color) < 30);
        }
    }

    @Test public void aThemeWithAGrayAccentStillFindsItsBlues() {
        int color = palette(0xFF888888, 0xFFFFFFFF).color("windowBackgroundWhiteBlueText", BLUE);
        assertTrue(Integer.toHexString(color), fromPurple(color) < 12);
    }

    @Test public void allNamesOnlyWhatChanged() {
        String[] names = {null, "windowBackgroundWhiteBlueText", "text_RedBold", "avatar_backgroundBlue", "chat_inBubble"};
        int[] out = day.all(names, new int[]{BLUE, BLUE, 0xFFE05356, BLUE, 0xFFFFFFFF});
        assertNotEquals(0, out[1]);
        assertArrayEquals(new int[]{0, out[1], 0, 0, 0}, out);
    }
}
