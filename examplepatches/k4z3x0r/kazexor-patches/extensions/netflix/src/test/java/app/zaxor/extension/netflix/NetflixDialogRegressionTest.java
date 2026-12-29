/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.netflix;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Locale;

public class NetflixDialogRegressionTest {
    @Test
    public void nativeStartupSkipsIsolatedServices() {
        assertTrue(NetflixRuntime.supportsNativeStartup(34, false));
        assertFalse(NetflixRuntime.supportsNativeStartup(34, true));
        assertTrue(NetflixRuntime.supportsNativeStartup(35, false));
        assertTrue(NetflixRuntime.supportsNativeStartup(36, false));
        assertTrue(NetflixRuntime.supportsNativeStartup(37, false));
        assertFalse(NetflixRuntime.supportsNativeStartup(37, true));
        NetflixRuntime.onAttachBaseContext(null);
        NetflixRuntime.onApplicationCreate(null);
        NetflixSettings.clearTestState();
        NetflixRuntime.markApplied(NetflixPatchFeature.BYPASS_TAMPER.id);
        assertFalse(NetflixSettings.isApplied(NetflixPatchFeature.BYPASS_TAMPER));
    }

    @Test
    public void lookupRequiresAnInstalledOwnerInBothMenus() {
        NetflixSettings.clearTestState();
        try {
            assertFalse(NetflixSettingsDialog.hasMediaLookup());
            NetflixSettings.markApplied(NetflixPatchFeature.WATCHLIST_NOTES.id);
            assertTrue(NetflixSettingsDialog.hasMediaLookup());
            NetflixSettings.clearTestState();
            NetflixSettings.markApplied(NetflixPatchFeature.HIDDEN_CATEGORIES.id);
            assertTrue(NetflixSettingsDialog.hasMediaLookup());
        } finally {
            NetflixSettings.clearTestState();
        }
    }

    @Test
    public void isViUiRespectsNonVietnameseExplicitAuroraLocalesEvenOnVietnameseSystem() {
        Locale prevLocale = Locale.getDefault();
        String prevLang = NetflixSettings.getLanguage();
        try {
            Locale.setDefault(new Locale("vi", "VN"));
            NetflixSettings.setLanguage("vi");
            assertTrue(NetflixSettingsDialog.isViUi());

            NetflixSettings.setLanguage("en");
            assertFalse(NetflixSettingsDialog.isViUi());

            NetflixSettings.setLanguage("ar");
            assertFalse("Explicit Arabic locale must not fall back to system VI", NetflixSettingsDialog.isViUi());

            NetflixSettings.setLanguage("tr");
            assertFalse("Explicit Turkish locale must not fall back to system VI", NetflixSettingsDialog.isViUi());

            NetflixSettings.setLanguage("ja");
            assertFalse("Explicit Japanese locale must not fall back to system VI", NetflixSettingsDialog.isViUi());
        } finally {
            NetflixSettings.setLanguage(prevLang);
            Locale.setDefault(prevLocale);
        }
    }

    @Test
    public void keepScreenAwakeOnlyClearsFlagWhenOwnedByZaxor() {
        assertFalse("Stock PlayerActivity FLAG_KEEP_SCREEN_ON must never be cleared when not owned",
                NetflixRuntime.shouldClearKeepScreenOn(false, false));
        assertTrue("Owned FLAG_KEEP_SCREEN_ON must be cleared when feature turns OFF or Master Paused",
                NetflixRuntime.shouldClearKeepScreenOn(false, true));
        assertFalse(NetflixRuntime.shouldClearKeepScreenOn(true, true));
        assertFalse(NetflixRuntime.shouldClearKeepScreenOn(true, false));
    }
}
