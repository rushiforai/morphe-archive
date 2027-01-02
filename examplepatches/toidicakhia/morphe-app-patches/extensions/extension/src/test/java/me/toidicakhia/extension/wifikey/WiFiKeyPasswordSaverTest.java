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
package me.toidicakhia.extension.wifikey;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WiFiKeyPasswordSaverTest {

    @Test
    void resolvesOnlyPskAndSaeNetworks() {
        assertEquals(WiFiKeyPasswordSaver.MODE_WPA2, WiFiKeyPasswordSaver.resolveMode(2, 3));
        assertEquals(WiFiKeyPasswordSaver.MODE_WPA3, WiFiKeyPasswordSaver.resolveMode(2, 5));
        assertEquals(WiFiKeyPasswordSaver.MODE_WPA2, WiFiKeyPasswordSaver.resolveMode(2, 0));
        assertEquals(WiFiKeyPasswordSaver.MODE_UNSUPPORTED, WiFiKeyPasswordSaver.resolveMode(0, 1));
        assertEquals(WiFiKeyPasswordSaver.MODE_UNSUPPORTED, WiFiKeyPasswordSaver.resolveMode(1, 2));
        assertEquals(WiFiKeyPasswordSaver.MODE_UNSUPPORTED, WiFiKeyPasswordSaver.resolveMode(3, 4));
        assertEquals(WiFiKeyPasswordSaver.MODE_UNSUPPORTED, WiFiKeyPasswordSaver.resolveMode(2, 6));
    }

    @Test
    void validatesWpaPassphraseRules() {
        assertTrue(WiFiKeyPasswordSaver.isValidPassphrase("12345678"));
        assertTrue(WiFiKeyPasswordSaver.isValidPassphrase("password with spaces !"));
        assertTrue(WiFiKeyPasswordSaver.isValidPassphrase("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"));
        assertFalse(WiFiKeyPasswordSaver.isValidPassphrase(null));
        assertFalse(WiFiKeyPasswordSaver.isValidPassphrase(""));
        assertFalse(WiFiKeyPasswordSaver.isValidPassphrase("1234567"));
        assertFalse(WiFiKeyPasswordSaver.isValidPassphrase("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdeg"));
        assertFalse(WiFiKeyPasswordSaver.isValidPassphrase("pässwörd123"));
        assertFalse(WiFiKeyPasswordSaver.isValidPassphrase("line\nbreak"));
    }

    @Test
    void credentialKeyIsStableAndDependsOnAllInputs() {
        String base = WiFiKeyPasswordSaver.credentialKey("Office", "12345678", WiFiKeyPasswordSaver.MODE_WPA2);
        assertEquals(base, WiFiKeyPasswordSaver.credentialKey("Office", "12345678", WiFiKeyPasswordSaver.MODE_WPA2));
        assertEquals(64, base.length());
        assertNotEquals(base, WiFiKeyPasswordSaver.credentialKey("Office", "12345679", WiFiKeyPasswordSaver.MODE_WPA2));
        assertNotEquals(base, WiFiKeyPasswordSaver.credentialKey("Office2", "12345678", WiFiKeyPasswordSaver.MODE_WPA2));
        assertNotEquals(base, WiFiKeyPasswordSaver.credentialKey("Office", "12345678", WiFiKeyPasswordSaver.MODE_WPA3));
    }

    @Test
    void pendingCredentialSurvivesAndClears() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        WiFiKeyPasswordSaver.savePending(
                prefs, "Quan Hem_5G", "password123", WiFiKeyPasswordSaver.MODE_WPA2, 1234L);
        WiFiKeyPasswordSaver.Pending pending = WiFiKeyPasswordSaver.readPending(prefs);
        assertNotNull(pending);
        assertEquals("Quan Hem_5G", pending.ssid);
        assertEquals("password123", pending.password);
        assertEquals(WiFiKeyPasswordSaver.MODE_WPA2, pending.mode);
        assertEquals(1234L, pending.queuedAt);

        WiFiKeyPasswordSaver.clearPending(prefs);
        assertNull(WiFiKeyPasswordSaver.readPending(prefs));
    }

    @Test
    void readPendingRejectsIncompleteOrInvalidCredentials() {
        assertNull(WiFiKeyPasswordSaver.readPending(null));
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        assertNull(WiFiKeyPasswordSaver.readPending(prefs));

        WiFiKeyPasswordSaver.savePending(
                prefs, "Office", "12345678", WiFiKeyPasswordSaver.MODE_UNSUPPORTED, 1234L);
        assertNull(WiFiKeyPasswordSaver.readPending(prefs));

        WiFiKeyPasswordSaver.savePending(
                prefs, "Office", "short", WiFiKeyPasswordSaver.MODE_WPA2, 1234L);
        assertNull(WiFiKeyPasswordSaver.readPending(prefs));

        WiFiKeyPasswordSaver.savePending(
                prefs, "Office", "12345678", WiFiKeyPasswordSaver.MODE_WPA2, 0L);
        assertNull(WiFiKeyPasswordSaver.readPending(prefs));
    }

    @Test
    void promptCooldownLastsThirtyDaysPerCredential() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        String key = WiFiKeyPasswordSaver.credentialKey(
                "Office", "12345678", WiFiKeyPasswordSaver.MODE_WPA2);
        long day = 24L * 60L * 60L * 1000L;
        long now = 1_000_000_000_000L;

        assertFalse(WiFiKeyPasswordSaver.isPromptSuppressed(prefs, key, now));
        WiFiKeyPasswordSaver.recordPrompt(prefs, key, now);
        assertTrue(WiFiKeyPasswordSaver.isPromptSuppressed(prefs, key, now));
        assertTrue(WiFiKeyPasswordSaver.isPromptSuppressed(prefs, key, now + 29L * day));
        assertFalse(WiFiKeyPasswordSaver.isPromptSuppressed(prefs, key, now + 30L * day));
        assertFalse(WiFiKeyPasswordSaver.isPromptSuppressed(prefs, "other-key", now));
    }
}
