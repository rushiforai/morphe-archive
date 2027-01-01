/*
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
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
// Unit tests for LocketSpoofDialogs parsing, formatting, and BaseSpoofSheet init lifecycle.

package me.toidicakhia.extension.locket.spoof;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import org.junit.jupiter.api.Test;

class LocketSpoofDialogsTest {

    @Test
    void parseCoordinateParsesValidCommaClampsAndRejectsInvalid() {
        assertEquals(35.6762, LocketSpoofDialogs.parseCoordinate("35.6762", -90.0, 90.0), 0.0001);
        assertEquals(-74.0060, LocketSpoofDialogs.parseCoordinate("  -74,0060  ", -180.0, 180.0), 0.0001);
        assertEquals(90.0, LocketSpoofDialogs.parseCoordinate("123.45", -90.0, 90.0), 0.0001);
        assertEquals(-90.0, LocketSpoofDialogs.parseCoordinate("-123.45", -90.0, 90.0), 0.0001);
        assertEquals(180.0, LocketSpoofDialogs.parseCoordinate("250", -180.0, 180.0), 0.0001);
        assertEquals(-180.0, LocketSpoofDialogs.parseCoordinate("-250", -180.0, 180.0), 0.0001);

        assertTrue(Double.isNaN(LocketSpoofDialogs.parseCoordinate(null, -90.0, 90.0)));
        assertTrue(Double.isNaN(LocketSpoofDialogs.parseCoordinate("", -90.0, 90.0)));
        assertTrue(Double.isNaN(LocketSpoofDialogs.parseCoordinate("   ", -90.0, 90.0)));
        assertTrue(Double.isNaN(LocketSpoofDialogs.parseCoordinate("abc", -90.0, 90.0)));
        assertTrue(Double.isNaN(LocketSpoofDialogs.parseCoordinate("NaN", -90.0, 90.0)));
        assertTrue(Double.isNaN(LocketSpoofDialogs.parseCoordinate("Infinity", -90.0, 90.0)));
        assertTrue(Double.isNaN(LocketSpoofDialogs.parseCoordinate("-Infinity", -90.0, 90.0)));
    }

    @Test
    void parseStreakDaysClampsOverflowAndRejectsNegativeOrNonNumeric() {
        assertEquals(0, LocketSpoofDialogs.parseStreakDays(null));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays(""));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("   "));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("0"));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("-1"));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("-99999999999999999999999"));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("abc"));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("12.5"));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("+"));
        assertEquals(0, LocketSpoofDialogs.parseStreakDays("-"));

        assertEquals(7, LocketSpoofDialogs.parseStreakDays("7"));
        assertEquals(365, LocketSpoofDialogs.parseStreakDays("  365 "));
        assertEquals(42, LocketSpoofDialogs.parseStreakDays("+42"));
        assertEquals(36500, LocketSpoofDialogs.parseStreakDays("36500"));
        assertEquals(36500, LocketSpoofDialogs.parseStreakDays("50000"));

        // Overflow past Integer.MAX_VALUE and Long.MAX_VALUE clamps to MAX_STREAK_DAYS (36500)
        assertEquals(36500, LocketSpoofDialogs.parseStreakDays(String.valueOf(Integer.MAX_VALUE + 1L)));
        assertEquals(36500, LocketSpoofDialogs.parseStreakDays("9999999999"));
        assertEquals(36500, LocketSpoofDialogs.parseStreakDays("99999999999999999999999"));
    }

    @Test
    void formatAndParseSpoofTimeRoundTripAndHandleInvalidInput() {
        assertEquals("Real device clock", LocketSpoofDialogs.formatSpoofTime(0L));
        assertEquals("Real device clock", LocketSpoofDialogs.formatSpoofTime(-500L));

        assertEquals(0L, LocketSpoofDialogs.parseSpoofTime(null));
        assertEquals(0L, LocketSpoofDialogs.parseSpoofTime(""));
        assertEquals(0L, LocketSpoofDialogs.parseSpoofTime("   "));
        assertEquals(0L, LocketSpoofDialogs.parseSpoofTime("not-a-date"));
        assertEquals(0L, LocketSpoofDialogs.parseSpoofTime("2026-02-30 12:00"));
        assertEquals(0L, LocketSpoofDialogs.parseSpoofTime("2026-13-01 09:00"));

        String input = "2026-12-25 09:30";
        long parsed = LocketSpoofDialogs.parseSpoofTime(input);
        assertTrue(parsed > 0L);
        assertEquals(input, LocketSpoofDialogs.formatSpoofTime(parsed));

        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(parsed);
        assertEquals(2026, cal.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals(25, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, cal.get(Calendar.MINUTE));
    }

    @Test
    void applyDatePickerSelectionAvoidsJan31ToFebRollover() {
        Calendar jan31 = Calendar.getInstance();
        jan31.set(2026, Calendar.JANUARY, 31, 14, 25, 0);
        jan31.set(Calendar.MILLISECOND, 0);

        long updatedMillis =
                LocketSpoofDialogs.applyDatePickerSelection(jan31.getTimeInMillis(), 2026, Calendar.FEBRUARY, 15);
        Calendar updated = Calendar.getInstance();
        updated.setTimeInMillis(updatedMillis);

        assertEquals(2026, updated.get(Calendar.YEAR));
        assertEquals(Calendar.FEBRUARY, updated.get(Calendar.MONTH));
        assertEquals(15, updated.get(Calendar.DAY_OF_MONTH));
        assertEquals(14, updated.get(Calendar.HOUR_OF_DAY));
        assertEquals(25, updated.get(Calendar.MINUTE));
    }

    @Test
    void baseSpoofSheetDoesNotInvokeBuildBodyDuringInitAndDefersToInitContent() throws Exception {
        ReflectMethod initContent = Reflect.declaredMethod(LocketSpoofDialogs.BaseSpoofSheet.class, "initContent");
        assertFalse(initContent.isPrivate(), "initContent must be package-private");
        assertFalse(initContent.isPublic(), "initContent must be package-private");
        assertFalse(initContent.isProtected(), "initContent must be package-private");

        Map<String, Set<String>> baseCalls = readInvokedMethodNames(LocketSpoofDialogs.BaseSpoofSheet.class);
        Set<String> initCalls = baseCalls.get("<init>");
        assertNotNull(initCalls, "BaseSpoofSheet.<init> bytecode must be present");
        assertFalse(initCalls.contains("buildBody"), "BaseSpoofSheet.<init> must not invoke buildBody");
        assertFalse(initCalls.contains("buildShell"), "BaseSpoofSheet.<init> must not invoke buildShell");
        assertFalse(initCalls.contains("setContentView"), "BaseSpoofSheet.<init> must not invoke setContentView");

        Set<String> initContentCalls = baseCalls.get("initContent");
        assertNotNull(initContentCalls, "BaseSpoofSheet.initContent bytecode must be present");
        assertTrue(initContentCalls.contains("buildShell"), "initContent must invoke buildShell");
        assertTrue(initContentCalls.contains("setContentView"), "initContent must invoke setContentView");

        Map<String, Set<String>> outerCalls = readInvokedMethodNames(LocketSpoofDialogs.class);
        Set<String> openSheetCalls = outerCalls.get("openSheet");
        assertNotNull(openSheetCalls, "LocketSpoofDialogs.openSheet bytecode must be present");
        assertTrue(openSheetCalls.contains("initContent"), "openSheet must invoke dialog.initContent()");
    }

    private static Map<String, Set<String>> readInvokedMethodNames(Class<?> cls) throws IOException {
        String resource = cls.getSimpleName() + ".class";
        if (cls.getEnclosingClass() != null) {
            resource = cls.getName().substring(cls.getName().lastIndexOf('.') + 1) + ".class";
        }
        try (InputStream raw = cls.getResourceAsStream(resource)) {
            assertNotNull(raw, "Classfile resource not found: " + resource);
            DataInputStream in = new DataInputStream(raw);
            assertEquals(0xCAFEBABE, in.readInt());
            in.readUnsignedShort(); // minor
            in.readUnsignedShort(); // major

            int cpCount = in.readUnsignedShort();
            String[] utf8 = new String[cpCount];
            int[] refNameAndType = new int[cpCount];
            int[] natName = new int[cpCount];

            for (int i = 1; i < cpCount; i++) {
                int tag = in.readUnsignedByte();
                switch (tag) {
                    case 1:
                        utf8[i] = in.readUTF();
                        break;
                    case 3:
                    case 4:
                        skipFully(in, 4);
                        break;
                    case 5:
                    case 6:
                        skipFully(in, 8);
                        i++;
                        break;
                    case 7:
                    case 8:
                    case 16:
                    case 19:
                    case 20:
                        skipFully(in, 2);
                        break;
                    case 9:
                    case 10:
                    case 11:
                        in.readUnsignedShort();
                        refNameAndType[i] = in.readUnsignedShort();
                        break;
                    case 12:
                        natName[i] = in.readUnsignedShort();
                        in.readUnsignedShort();
                        break;
                    case 15:
                        skipFully(in, 3);
                        break;
                    case 17:
                    case 18:
                        skipFully(in, 4);
                        break;
                    default:
                        throw new IOException("Unsupported constant pool tag: " + tag);
                }
            }

            skipFully(in, 6); // access_flags, this_class, super_class
            int interfacesCount = in.readUnsignedShort();
            skipFully(in, interfacesCount * 2L);

            int fieldsCount = in.readUnsignedShort();
            for (int i = 0; i < fieldsCount; i++) {
                skipFully(in, 6);
                skipAttributes(in);
            }

            Map<String, Set<String>> result = new HashMap<>();
            int methodsCount = in.readUnsignedShort();
            for (int i = 0; i < methodsCount; i++) {
                in.readUnsignedShort(); // access_flags
                int nameIndex = in.readUnsignedShort();
                in.readUnsignedShort(); // descriptor_index
                String methodName = utf8[nameIndex];
                int attrCount = in.readUnsignedShort();
                for (int a = 0; a < attrCount; a++) {
                    int attrNameIdx = in.readUnsignedShort();
                    int attrLen = in.readInt();
                    if ("Code".equals(utf8[attrNameIdx])) {
                        in.readUnsignedShort(); // max_stack
                        in.readUnsignedShort(); // max_locals
                        int codeLen = in.readInt();
                        byte[] code = new byte[codeLen];
                        in.readFully(code);
                        skipFully(in, attrLen - 8L - codeLen);
                        result.computeIfAbsent(methodName, k -> new HashSet<>())
                                .addAll(scanInvokedMethods(code, utf8, refNameAndType, natName));
                    } else {
                        skipFully(in, attrLen);
                    }
                }
            }
            return result;
        }
    }

    private static Set<String> scanInvokedMethods(byte[] code, String[] utf8, int[] refNameAndType, int[] natName) {
        Set<String> invoked = new HashSet<>();
        int pc = 0;
        while (pc < code.length) {
            int op = code[pc] & 0xFF;
            if (op == 0xB6 || op == 0xB7 || op == 0xB8 || op == 0xB9) {
                int cpIdx = ((code[pc + 1] & 0xFF) << 8) | (code[pc + 2] & 0xFF);
                int natIdx = refNameAndType[cpIdx];
                if (natIdx > 0 && natName[natIdx] > 0 && utf8[natName[natIdx]] != null) {
                    invoked.add(utf8[natName[natIdx]]);
                }
            }
            pc += instructionLength(code, pc, op);
        }
        return invoked;
    }

    private static int instructionLength(byte[] code, int pc, int op) {
        if (op == 0xC4) { // wide
            int nextOp = code[pc + 1] & 0xFF;
            return nextOp == 0x84 ? 6 : 4;
        }
        if (op == 0xAA) { // tableswitch
            int pad = (4 - ((pc + 1) % 4)) % 4;
            int base = pc + 1 + pad;
            int low = readInt(code, base + 4);
            int high = readInt(code, base + 8);
            return 1 + pad + 12 + (high - low + 1) * 4;
        }
        if (op == 0xAB) { // lookupswitch
            int pad = (4 - ((pc + 1) % 4)) % 4;
            int base = pc + 1 + pad;
            int npairs = readInt(code, base + 4);
            return 1 + pad + 8 + npairs * 8;
        }
        if (op == 0xB9 || op == 0xBA || op == 0xC8 || op == 0xC9) {
            return 5;
        }
        if (op == 0xC5) { // multianewarray
            return 4;
        }
        if (op == 0x11
                || op == 0x13
                || op == 0x14
                || op == 0x84
                || (op >= 0x99 && op <= 0xA8)
                || (op >= 0xB2 && op <= 0xB8)
                || op == 0xBB
                || op == 0xBD
                || op == 0xC0
                || op == 0xC1
                || op == 0xC6
                || op == 0xC7) {
            return 3;
        }
        if (op == 0x10
                || op == 0x12
                || (op >= 0x15 && op <= 0x19)
                || (op >= 0x36 && op <= 0x3A)
                || op == 0xA9
                || op == 0xBC) {
            return 2;
        }
        return 1;
    }

    private static int readInt(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24) | ((b[off + 1] & 0xFF) << 16) | ((b[off + 2] & 0xFF) << 8) | (b[off + 3] & 0xFF);
    }

    private static void skipAttributes(DataInputStream in) throws IOException {
        int attrCount = in.readUnsignedShort();
        for (int a = 0; a < attrCount; a++) {
            in.readUnsignedShort();
            int len = in.readInt();
            skipFully(in, len);
        }
    }

    private static void skipFully(DataInputStream in, long bytes) throws IOException {
        long remaining = bytes;
        while (remaining > 0L) {
            long skipped = in.skip(remaining);
            if (skipped <= 0L) {
                if (in.read() < 0) {
                    throw new IOException("Unexpected EOF");
                }
                remaining--;
            } else {
                remaining -= skipped;
            }
        }
    }
}
