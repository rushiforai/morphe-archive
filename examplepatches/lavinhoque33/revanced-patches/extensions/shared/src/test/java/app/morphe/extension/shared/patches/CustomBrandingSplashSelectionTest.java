/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-29.
 */
package app.morphe.extension.shared.patches;

import static app.morphe.extension.shared.patches.CustomBrandingSplashSelection.SAME_AS_APP_ICON;
import static app.morphe.extension.shared.patches.CustomBrandingSplashSelection.STOCK;
import static app.morphe.extension.shared.patches.CustomBrandingSplashSelection.hidesStockStartingWindowIcon;
import static app.morphe.extension.shared.patches.CustomBrandingSplashSelection.launchesMainActivityDirectly;
import static app.morphe.extension.shared.patches.CustomBrandingSplashSelection.resolveSplashKey;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CustomBrandingSplashSelectionTest {
    private static final String[] STOCK_ONLY = {SAME_AS_APP_ICON, STOCK};
    private static final String[] WITH_PACK = {SAME_AS_APP_ICON, STOCK, "mmt"};
    private static final String[] WITH_TWO_PACKS = {SAME_AS_APP_ICON, STOCK, "mmt", "xisr_white"};

    @Test
    public void sameAsAppIconFollowsTheLauncherPack() {
        for (String[] values : new String[][]{STOCK_ONLY, WITH_PACK, WITH_TWO_PACKS}) {
            assertEquals(STOCK, resolveSplashKey(SAME_AS_APP_ICON, STOCK, values));
            assertEquals("mmt", resolveSplashKey(SAME_AS_APP_ICON, "mmt", values));
            assertEquals("custom", resolveSplashKey(SAME_AS_APP_ICON, "custom", values));
        }
    }

    @Test
    public void stockSplashKeepsTheAppsOwnSplashWithAnyLauncherPack() {
        assertEquals(STOCK, resolveSplashKey(STOCK, STOCK, WITH_PACK));
        assertEquals(STOCK, resolveSplashKey(STOCK, "mmt", WITH_PACK));
        assertEquals(STOCK, resolveSplashKey(STOCK, "xisr_white", WITH_TWO_PACKS));
    }

    @Test
    public void includedPackSplashIsIndependentOfTheLauncher() {
        assertEquals("mmt", resolveSplashKey("mmt", STOCK, WITH_PACK));
        assertEquals("mmt", resolveSplashKey("mmt", "mmt", WITH_PACK));
        assertEquals("mmt", resolveSplashKey("mmt", "xisr_white", WITH_TWO_PACKS));
        assertEquals("xisr_white", resolveSplashKey("xisr_white", "mmt", WITH_TWO_PACKS));
    }

    @Test
    public void packRemovedFromThePatchFallsBackToTheLauncher() {
        // The setting survives repatching with fewer icon packs, the artwork does not.
        assertEquals(STOCK, resolveSplashKey("xisr_white", STOCK, WITH_PACK));
        assertEquals("mmt", resolveSplashKey("xisr_white", "mmt", WITH_PACK));
        assertEquals("mmt", resolveSplashKey("mmt", "mmt", STOCK_ONLY));
        assertEquals(STOCK, resolveSplashKey("mmt", STOCK, STOCK_ONLY));
    }

    @Test
    public void missingGeneratedPickerLeavesTheLauncherInCharge() {
        String[] unpatched = {};
        assertEquals("mmt", resolveSplashKey(STOCK, "mmt", unpatched));
        assertEquals(STOCK, resolveSplashKey("mmt", STOCK, unpatched));
        assertEquals("mmt", resolveSplashKey(SAME_AS_APP_ICON, "mmt", unpatched));
    }

    @Test
    public void emptyOrMissingSettingFollowsTheLauncher() {
        assertEquals("mmt", resolveSplashKey(null, "mmt", WITH_PACK));
        assertEquals("mmt", resolveSplashKey("", "mmt", WITH_PACK));
    }

    @Test
    public void stockLauncherAlwaysStartsItsOwnActivity() {
        for (boolean system : new boolean[]{false, true}) {
            for (boolean splashless : new boolean[]{false, true}) {
                assertFalse(launchesMainActivityDirectly(STOCK, STOCK, system, splashless));
                assertFalse(launchesMainActivityDirectly(STOCK, "mmt", system, splashless));
            }
        }
    }

    @Test
    public void packLauncherForwardsOnlyWhenACustomOverlaySplashIsShown() {
        // Overlay artwork needs the transparent forwarding activity that clears the starting window.
        assertFalse(launchesMainActivityDirectly("mmt", "mmt", false, true));
        assertFalse(launchesMainActivityDirectly("mmt", "xisr_white", false, true));
    }

    @Test
    public void packLauncherStartsTheMainActivityForTheSystemSplashOrTheStockSplash() {
        assertTrue(launchesMainActivityDirectly("mmt", "mmt", true, true));
        assertTrue(launchesMainActivityDirectly("mmt", "xisr_white", true, true));
        assertTrue(launchesMainActivityDirectly("mmt", STOCK, false, true));
        assertTrue(launchesMainActivityDirectly("mmt", STOCK, true, true));
    }

    @Test
    public void appWithoutAForwardingActivityNeedsNoSeparateStockSplashAlias() {
        assertFalse(launchesMainActivityDirectly("mmt", STOCK, false, false));
        assertFalse(launchesMainActivityDirectly("mmt", "mmt", false, false));
        assertTrue(launchesMainActivityDirectly("mmt", "mmt", true, false));
    }

    @Test
    public void onlyTheStockLauncherWithACustomOverlaySplashHidesTheStartingWindowIcon() {
        assertTrue(hidesStockStartingWindowIcon(STOCK, "mmt", true));

        assertFalse(hidesStockStartingWindowIcon(STOCK, "mmt", false));
        assertFalse(hidesStockStartingWindowIcon(STOCK, STOCK, true));
        assertFalse(hidesStockStartingWindowIcon("mmt", "mmt", true));
        assertFalse(hidesStockStartingWindowIcon("mmt", STOCK, true));
        assertFalse(hidesStockStartingWindowIcon("mmt", "xisr_white", true));
    }

    @Test
    public void onlyTheOriginalKeyIsStock() {
        assertTrue(CustomBrandingSplashSelection.isStock(STOCK));
        assertFalse(CustomBrandingSplashSelection.isStock(SAME_AS_APP_ICON));
        assertFalse(CustomBrandingSplashSelection.isStock("mmt"));
        assertFalse(CustomBrandingSplashSelection.isStock(""));
        assertFalse(CustomBrandingSplashSelection.isStock(null));
    }
}
