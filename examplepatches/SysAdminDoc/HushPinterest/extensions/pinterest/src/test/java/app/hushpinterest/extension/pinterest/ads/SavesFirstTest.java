/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Open boards on All saves: what the board's tab select hook answers. Pinterest moves an open board
 * to its recommendations tab when the board's "Show recommendations first" is on; a yes keeps the
 * board where it opened, on All saves. Names are 14.46.0's.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SavesFirstTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    /** Stands in for Pinterest's board tab enum, by the entry names 14.46.0's carries. */
    public enum Tab { Ideas, Saves, Shop }

    /** An enum with an entry named Ideas but no All saves tab to stay on. */
    enum NoSaves { Ideas, Shop }

    @Before public void on() {
        Settings.BOARDS_OPEN_ON_SAVES.save(true);
    }

    @After public void restore() {
        PauseForTests.resume();
        Settings.BOARDS_OPEN_ON_SAVES.resetToDefault();
    }

    @Test public void startsOff() {
        Settings.BOARDS_OPEN_ON_SAVES.resetToDefault();
        assertFalse(Settings.BOARDS_OPEN_ON_SAVES.get());
        assertFalse(SavesFirst.staysOnSaves(Tab.Ideas));
    }

    @Test public void theRecommendationsTabNeverTakesOverAnOpenBoard() {
        assertTrue(SavesFirst.staysOnSaves(Tab.Ideas));
    }

    @Test public void allSavesAndShopStillOpenTheWayPinterestAsks() {
        assertFalse(SavesFirst.staysOnSaves(Tab.Saves));
        assertFalse(SavesFirst.staysOnSaves(Tab.Shop));
    }

    @Test public void anythingElseRunsAsPinterestWroteIt() {
        assertFalse("no tab", SavesFirst.staysOnSaves(null));
        assertFalse("a name, not a tab", SavesFirst.staysOnSaves("Ideas"));
        assertFalse("no All saves tab to stay on", SavesFirst.staysOnSaves(NoSaves.Ideas));
    }

    @Test public void offOrPausedNothingChanges() {
        Settings.BOARDS_OPEN_ON_SAVES.save(false);
        assertFalse(SavesFirst.staysOnSaves(Tab.Ideas));
        Settings.BOARDS_OPEN_ON_SAVES.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(SavesFirst.staysOnSaves(Tab.Ideas));
    }
}
