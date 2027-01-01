/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketBirthdayPromptTest {

    private static final String BIRTHDAY_CONFIG_KEY = "birthday_feature_config";
    private static final String SERVER_BIRTHDAY_JSON =
            "{\"profile_menu\":true,\"show_frame\":true,\"prompt_interval\":604800}";

    private enum Source {
        PROFILE,
        FOREGROUND
    }

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", prefs);
        LocketSettings.setPausedForTest(false);
        LocketSettings.unmarkApplied("unlockSocial");
        LocketSettings.unmarkApplied("hideBirthdayPrompt");
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketSettings.setPausedForTest(null);
        LocketSettings.unmarkApplied("unlockSocial");
        LocketSettings.unmarkApplied("hideBirthdayPrompt");
        setPreferencesField("cachedPreferences", null);
        setPreferencesField("appContext", null);
    }

    @Test
    void unlockSocialEmitsNullPromptIntervalInsteadOf365Seconds() throws Exception {
        LocketSettings.markUnlockSocialPatchApplied();
        prefs.edit().putBoolean(LocketSettings.UNLOCK_SOCIAL.key(), true).apply();

        Map<String, String> values = new HashMap<>();
        LocketRuntime.addUnlockSocialConfigConstants(values);

        String raw = values.get(BIRTHDAY_CONFIG_KEY);
        assertNotNull(raw);
        assertFalse(raw.contains("365"));

        JSONObject obj = new JSONObject(raw);
        assertTrue(obj.getBoolean("profile_menu"));
        assertTrue(obj.getBoolean("show_frame"));
        assertTrue(obj.has("prompt_interval"));
        assertTrue(obj.isNull("prompt_interval"));
    }

    @Test
    void hideBirthdayPromptSanitizesServerIntervalWhilePreservingProfileMenu() throws Exception {
        LocketSettings.markHideBirthdayPromptPatchApplied();
        prefs.edit().putBoolean(LocketSettings.HIDE_BIRTHDAY_PROMPT.key(), true).apply();

        Map<String, String> values = new HashMap<>();
        values.put(BIRTHDAY_CONFIG_KEY, SERVER_BIRTHDAY_JSON);
        LocketRuntime.addHideBirthdayPromptConfigConstant(values);

        String raw = values.get(BIRTHDAY_CONFIG_KEY);
        assertNotNull(raw);
        JSONObject obj = new JSONObject(raw);
        assertTrue(obj.getBoolean("profile_menu"));
        assertTrue(obj.getBoolean("show_frame"));
        assertTrue(obj.has("prompt_interval"));
        assertTrue(obj.isNull("prompt_interval"));
    }

    @Test
    void hideBirthdayPromptLeavesAbsentEmptyMalformedAndPausedUntouched() {
        LocketSettings.markHideBirthdayPromptPatchApplied();
        prefs.edit().putBoolean(LocketSettings.HIDE_BIRTHDAY_PROMPT.key(), true).apply();

        // Absent key stays absent.
        Map<String, String> absent = new HashMap<>();
        LocketRuntime.addHideBirthdayPromptConfigConstant(absent);
        assertFalse(absent.containsKey(BIRTHDAY_CONFIG_KEY));

        // Empty string stays "".
        Map<String, String> empty = new HashMap<>();
        empty.put(BIRTHDAY_CONFIG_KEY, "");
        LocketRuntime.addHideBirthdayPromptConfigConstant(empty);
        assertEquals("", empty.get(BIRTHDAY_CONFIG_KEY));

        // Malformed JSON does not throw and stays unchanged.
        Map<String, String> malformed = new HashMap<>();
        malformed.put(BIRTHDAY_CONFIG_KEY, "{bad");
        assertDoesNotThrow(() -> LocketRuntime.addHideBirthdayPromptConfigConstant(malformed));
        assertEquals("{bad", malformed.get(BIRTHDAY_CONFIG_KEY));

        // Paused leaves prompt_interval untouched.
        LocketSettings.setPausedForTest(true);
        Map<String, String> paused = new HashMap<>();
        paused.put(BIRTHDAY_CONFIG_KEY, SERVER_BIRTHDAY_JSON);
        LocketRuntime.addHideBirthdayPromptConfigConstant(paused);
        assertEquals(SERVER_BIRTHDAY_JSON, paused.get(BIRTHDAY_CONFIG_KEY));

        // Toggled OFF leaves prompt_interval untouched.
        LocketSettings.setPausedForTest(false);
        prefs.edit().putBoolean(LocketSettings.HIDE_BIRTHDAY_PROMPT.key(), false).apply();
        Map<String, String> toggledOff = new HashMap<>();
        toggledOff.put(BIRTHDAY_CONFIG_KEY, SERVER_BIRTHDAY_JSON);
        LocketRuntime.addHideBirthdayPromptConfigConstant(toggledOff);
        assertEquals(SERVER_BIRTHDAY_JSON, toggledOff.get(BIRTHDAY_CONFIG_KEY));

        // Unapplied leaves prompt_interval untouched.
        prefs.edit().putBoolean(LocketSettings.HIDE_BIRTHDAY_PROMPT.key(), true).apply();
        LocketSettings.unmarkApplied("hideBirthdayPrompt");
        Map<String, String> unapplied = new HashMap<>();
        unapplied.put(BIRTHDAY_CONFIG_KEY, SERVER_BIRTHDAY_JSON);
        LocketRuntime.addHideBirthdayPromptConfigConstant(unapplied);
        assertEquals(SERVER_BIRTHDAY_JSON, unapplied.get(BIRTHDAY_CONFIG_KEY));
    }

    @Test
    void shouldBlockBirthdayPromptBlocksOnlyForegroundWhenActive() {
        LocketSettings.markHideBirthdayPromptPatchApplied();
        prefs.edit().putBoolean(LocketSettings.HIDE_BIRTHDAY_PROMPT.key(), true).apply();

        assertTrue(LocketRuntime.shouldBlockBirthdayPrompt(Source.FOREGROUND));
        assertFalse(LocketRuntime.shouldBlockBirthdayPrompt(Source.PROFILE));
        assertFalse(LocketRuntime.shouldBlockBirthdayPrompt(null));
        assertFalse(LocketRuntime.shouldBlockBirthdayPrompt("FOREGROUND"));

        // Toggled OFF -> false.
        prefs.edit().putBoolean(LocketSettings.HIDE_BIRTHDAY_PROMPT.key(), false).apply();
        assertFalse(LocketRuntime.shouldBlockBirthdayPrompt(Source.FOREGROUND));

        // Paused -> false.
        prefs.edit().putBoolean(LocketSettings.HIDE_BIRTHDAY_PROMPT.key(), true).apply();
        LocketSettings.setPausedForTest(true);
        assertFalse(LocketRuntime.shouldBlockBirthdayPrompt(Source.FOREGROUND));

        // Unapplied -> false.
        LocketSettings.setPausedForTest(false);
        LocketSettings.unmarkApplied("hideBirthdayPrompt");
        assertFalse(LocketRuntime.shouldBlockBirthdayPrompt(Source.FOREGROUND));
    }

    private static void setPreferencesField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }
}
