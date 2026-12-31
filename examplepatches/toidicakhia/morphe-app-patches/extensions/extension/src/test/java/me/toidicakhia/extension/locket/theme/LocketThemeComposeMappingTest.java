/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 */
package me.toidicakhia.extension.locket.theme;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class LocketThemeComposeMappingTest {
    @Test
    void onlyExplicitSupportedComposeTokensAreMapped() {
        LocketThemePalette palette = LocketThemePalette.solid(0xff010203, 0xff112233,
                0xff445566, 0xff778899, 0xffaabbcc);
        assertEquals(0xff010203L, LocketThemeStudio.mapComposeColor(0xff171717L, palette));
        assertEquals(0xff010203L, LocketThemeStudio.mapComposeColor(0xff060505L, palette));
        assertEquals(0xff212c38L, LocketThemeStudio.mapComposeColor(0xff242326L, palette));
        assertEquals(0xff212c38L, LocketThemeStudio.mapComposeColor(0xff242424L, palette));
        assertEquals(0xff0b1520L, LocketThemeStudio.mapComposeColor(0xff242326L,
                palette.withAccentSurfaceAlpha(0f)));
        assertEquals(0xff112233L, LocketThemeStudio.mapComposeColor(0xff242326L,
                palette.withSurfaceFade(false)));
        assertEquals(0xff445566L, LocketThemeStudio.mapComposeColor(0xffe0e0e0L, palette));
        assertEquals(0xff778899L, LocketThemeStudio.mapComposeColor(0xffffb800L, palette));
        assertEquals(0xffaabbccL, LocketThemeStudio.mapComposeColor(0xffffed87L, palette));
    }

    @Test
    void ambiguousWhiteMediaAndNonComposeLongsAreNotClaimedAsColorSupport() {
        LocketThemePalette palette = LocketThemePalette.solid(0xff010203, 0xff112233,
                0xff445566, 0xff778899, 0xffaabbcc);
        long[] unchanged = {0x00000000L, 0xffffffffL, 0x7f171717L, 0x00171717L,
                0xff242327L, -1L, 0x1ff171717L, 10001L, Long.MIN_VALUE, Long.MAX_VALUE};
        for (long original : unchanged) {
            assertEquals(original, LocketThemeStudio.mapComposeColor(original, palette));
        }
        assertNotEquals(LocketThemePalette.STOCK_TEXT, palette.getTextColor());
    }

    @Test
    void offGateReturnsEveryOriginalValueWithoutRequiringAnAppContext() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketThemeStore store = new LocketThemeStore(prefs);
        LocketThemeStudio.resetForTest(store);
        assertEquals(0xff171717L, LocketThemeStudio.resolveComposeColor(0xff171717L),
                "No app context must return stock rather than throwing or dropping Compose UI");
        store.setPalette(LocketThemePalette.solid(0xff010203, 0xff112233, 0xff445566,
                0xff778899, 0xffaabbcc));
        store.setEnabled(false);
        assertEquals(0xff171717L, LocketThemeStudio.resolveComposeColor(null, 0xff171717L));
        assertEquals(0xffe0e0e0L, LocketThemeStudio.resolveComposeColor(null, 0xffe0e0e0L));
        store.setEnabled(true);
        assertEquals(0xff010203L, LocketThemeStudio.resolveComposeColor(null, 0xff171717L));
        assertEquals(0xff445566L, LocketThemeStudio.resolveComposeColor(null, 0xffe0e0e0L));
        store.setEnabled(false);
        assertEquals(0x00000000L,
                LocketThemeStudio.mapComposeColor(0x00000000L, store.getState().palette));
        assertEquals(0xff000000L,
                LocketThemeStudio.mapComposeColor(0xff000000L, store.getState().palette));
        assertEquals(0xff171717L, LocketThemeStudio.resolveComposeColor(null, 0xff171717L));
        assertEquals(0xffe0e0e0L, LocketThemeStudio.resolveComposeColor(null, 0xffe0e0e0L));
    }

    @Test
    void recognizedOledWrapperGivesStudioPrecedenceWithoutTouchingGenericBlack() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        LocketThemeStore store = new LocketThemeStore(prefs);
        store.setPalette(LocketThemePalette.solid(0xff010203, 0xff112233,
                0xff445566, 0xff778899, 0xffaabbcc));
        LocketThemeStudio.resetForTest(store);
        store.setEnabled(true);
        assertEquals(0xff010203L, LocketThemeStudio.resolveComposeAfterOled(null, 0xff060505L));
        assertEquals(0xff212c38L, LocketThemeStudio.resolveComposeAfterOled(null, 0xff242424L));
        store.setEnabled(false);
        assertEquals(0xff000000L, LocketThemeStudio.resolveComposeAfterOled(null, 0xff000000L));
    }
}
