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
package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketRecaptchaBypassTest {

    private static final String KEY = "android_recaptcha_disabled_actions";

    @BeforeEach
    void setUp() throws Exception {
        setPrefs(new InMemorySharedPreferences());
        LocketSettings.markBypassRecaptchaPatchApplied();
        LocketSettings.setPausedForTest(false);
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketSettings.unmarkApplied("bypassRecaptcha");
        LocketSettings.setPausedForTest(null);
        setPrefs(null);
    }

    @Test
    void friendRequestActionKeepsRecaptchaSoLocketUsesTheV2Callable() throws Exception {
        Map<String, String> values = new HashMap<>();
        LocketRuntime.addBypassRecaptchaConfigConstant(values);

        JSONArray actions = new JSONArray(values.get(KEY));
        Set<String> names = new HashSet<>();
        for (int i = 0; i < actions.length(); i++) {
            names.add(actions.getString(i));
        }
        assertTrue(names.contains("signup"));
        assertTrue(names.contains("group_membership"));
        assertTrue(names.contains("validate_username"));
        assertTrue(names.contains("claim_username"));
        assertTrue(names.contains("suggest_usernames"));
        assertTrue(names.contains("request_user_data_export"));
        assertFalse(names.contains("send_friend_request"),
                "Skipping send_friend_request makes Locket call the App Check-gated V1 endpoint");
        assertEquals(6, names.size());
    }

    @Test
    void pausedSwitchLeavesStockRecaptchaConfigUntouched() throws Exception {
        LocketSettings.setPausedForTest(true);
        Map<String, String> values = new HashMap<>();
        values.put(KEY, "[\"stock\"]");
        LocketRuntime.addBypassRecaptchaConfigConstant(values);
        assertEquals("[\"stock\"]", values.get(KEY));
    }

    private static void setPrefs(InMemorySharedPreferences prefs) throws Exception {
        ReflectField preferences = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        preferences.set(null, prefs);
        ReflectField appContext = Reflect.declaredField(LocketPreferences.class, "appContext");
        appContext.set(null, null);
    }
}
