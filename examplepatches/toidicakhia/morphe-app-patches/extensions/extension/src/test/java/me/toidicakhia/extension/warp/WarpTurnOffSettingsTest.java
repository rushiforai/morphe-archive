/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.warp;

import static org.junit.jupiter.api.Assertions.assertEquals;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;

import org.junit.jupiter.api.Test;

class WarpTurnOffSettingsTest {

    @Test
    void normalizeActionKeepsKnownActionsAndDefaultsToAsk() {
        assertEquals("ask", WarpTurnOffSettings.ACTION_ASK);
        assertEquals("15_minutes", WarpTurnOffSettings.ACTION_15_MINUTES);
        assertEquals("1_hour", WarpTurnOffSettings.ACTION_1_HOUR);
        assertEquals("dns_only", WarpTurnOffSettings.ACTION_DNS_ONLY);
        assertEquals("until_turn_on", WarpTurnOffSettings.ACTION_UNTIL_TURN_ON);

        assertEquals("ask", WarpTurnOffSettings.normalizeAction(null));
        assertEquals("ask", WarpTurnOffSettings.normalizeAction(""));
        assertEquals("ask", WarpTurnOffSettings.normalizeAction("unknown"));
        assertEquals("15_minutes", WarpTurnOffSettings.normalizeAction("15_minutes"));
        assertEquals("1_hour", WarpTurnOffSettings.normalizeAction("1_hour"));
        assertEquals("dns_only", WarpTurnOffSettings.normalizeAction("dns_only"));
        assertEquals("until_turn_on", WarpTurnOffSettings.normalizeAction("until_turn_on"));
    }

    @Test
    void actionCodesMatchThePatcherSmaliDispatch() {
        // TurnOffActionPatch.kt dispatches on these exact integer codes.
        assertEquals(0, WarpTurnOffSettings.CODE_ASK);
        assertEquals(1, WarpTurnOffSettings.CODE_15_MINUTES);
        assertEquals(2, WarpTurnOffSettings.CODE_1_HOUR);
        assertEquals(3, WarpTurnOffSettings.CODE_DNS_ONLY);
        assertEquals(4, WarpTurnOffSettings.CODE_UNTIL_TURN_ON);
        assertEquals(0, WarpTurnOffSettings.actionToCode(WarpTurnOffSettings.ACTION_ASK));
        assertEquals(1, WarpTurnOffSettings.actionToCode(WarpTurnOffSettings.ACTION_15_MINUTES));
        assertEquals(2, WarpTurnOffSettings.actionToCode(WarpTurnOffSettings.ACTION_1_HOUR));
        assertEquals(3, WarpTurnOffSettings.actionToCode(WarpTurnOffSettings.ACTION_DNS_ONLY));
        assertEquals(4, WarpTurnOffSettings.actionToCode(WarpTurnOffSettings.ACTION_UNTIL_TURN_ON));
        assertEquals(0, WarpTurnOffSettings.actionToCode("invalid"));
    }

    @Test
    void storedActionDefaultsToAskAndPersistsNormalizedSelection() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        assertEquals("ask", WarpTurnOffSettings.getAction(prefs));

        WarpTurnOffSettings.saveAction(prefs, "until_turn_on");
        assertEquals("until_turn_on", WarpTurnOffSettings.getAction(prefs));

        // Corrupt or outdated values fall back to the stock pause dialog.
        prefs.edit().putString("turn_off_action", "bogus").commit();
        assertEquals("ask", WarpTurnOffSettings.getAction(prefs));
        WarpTurnOffSettings.saveAction(prefs, "bogus");
        assertEquals("ask", prefs.getString("turn_off_action", null));
    }

    @Test
    void optionsAreOrderedWithAskFirstAndHaveReadableLabels() {
        assertEquals(5, WarpTurnOffSettings.ACTIONS.length);
        assertEquals("ask", WarpTurnOffSettings.ACTIONS[0]);
        assertEquals("Until I turn it back on", WarpTurnOffSettings.actionLabel("until_turn_on"));
        assertEquals("Pause for 15 minutes", WarpTurnOffSettings.actionLabel("15_minutes"));
        assertEquals("Pause for 1 hour", WarpTurnOffSettings.actionLabel("1_hour"));
        assertEquals("Switch to DNS only mode", WarpTurnOffSettings.actionLabel("dns_only"));
        assertEquals("Ask every time", WarpTurnOffSettings.actionLabel("ask"));
        assertEquals("Ask every time", WarpTurnOffSettings.actionLabel(null));
    }
}
