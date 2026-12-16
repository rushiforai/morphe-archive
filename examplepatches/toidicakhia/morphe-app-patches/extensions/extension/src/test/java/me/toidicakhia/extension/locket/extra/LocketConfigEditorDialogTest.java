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
package me.toidicakhia.extension.locket.extra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class LocketConfigEditorDialogTest {

    @Test
    void flipBooleanConfigValueTogglesRepeatedlyBetweenTrueAndFalse() {
        String first = LocketConfigEditorDialog.flipBooleanConfigValue("true");
        assertEquals("false", first);
        String second = LocketConfigEditorDialog.flipBooleanConfigValue(first);
        assertEquals("true", second);
        assertEquals("false", LocketConfigEditorDialog.flipBooleanConfigValue("  TRUE  "));
        assertEquals("true", LocketConfigEditorDialog.flipBooleanConfigValue("False"));
    }

    @Test
    void flipBooleanConfigValueTogglesRepeatedlyBetweenOneAndZero() {
        String first = LocketConfigEditorDialog.flipBooleanConfigValue("1");
        assertEquals("0", first);
        String second = LocketConfigEditorDialog.flipBooleanConfigValue(first);
        assertEquals("1", second);
    }

    @Test
    void flipBooleanConfigValueReturnsNullForNonBooleanValues() {
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue(null));
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue(""));
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue("42"));
        assertNull(LocketConfigEditorDialog.flipBooleanConfigValue("{\"enabled\":true}"));
    }
}
