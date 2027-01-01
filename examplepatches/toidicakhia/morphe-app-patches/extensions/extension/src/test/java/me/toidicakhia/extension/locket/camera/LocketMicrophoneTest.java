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
// Tests for the Locket microphone audio-flag decision (issue #125).

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

import org.junit.jupiter.api.Test;

class LocketMicrophoneTest {

    @Test
    void inactiveRecordVideoKeepsStockAudioFlag() {
        assertTrue(LocketMicrophone.resolveAudioEnabled(false, true, false));
        assertTrue(LocketMicrophone.resolveAudioEnabled(false, false, true));
    }

    @Test
    void microphoneToggleOffRecordsSilent() {
        assertFalse(LocketMicrophone.resolveAudioEnabled(true, false, true));
        assertFalse(LocketMicrophone.resolveAudioEnabled(true, false, false));
    }

    @Test
    void microphoneOnRequiresGrantedPermission() {
        assertTrue(LocketMicrophone.resolveAudioEnabled(true, true, true));
        assertFalse(LocketMicrophone.resolveAudioEnabled(true, true, false));
    }

    @Test
    void audioEnabledFailsClosedWhenContextIsNull() throws Exception {
        ReflectField appContextField = Reflect.declaredField(LocketPreferences.class, "appContext");
        ReflectField prefsField = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");

        Object prevContext = appContextField.get(null);
        boolean prevApplied = LocketSettings.isApplied("recordVideo");
        Object prevPrefs = prefsField.get(null);
        try {
            appContextField.set(null, null);
            prefsField.set(null, null);
            LocketSettings.markApplied("recordVideo");
            assertFalse(LocketMicrophone.audioEnabled());
        } finally {
            appContextField.set(null, prevContext);
            if (prevApplied) {
                LocketSettings.markApplied("recordVideo");
            } else {
                LocketSettings.unmarkApplied("recordVideo");
            }
            prefsField.set(null, prevPrefs);
        }
    }
}
