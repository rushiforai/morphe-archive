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
package me.toidicakhia.extension.locket.ui;

/** Expands the slot table of this build into its key prefix. Pure arithmetic, done once at start. */
public final class LocketLayoutKeys {
    private static final long SEED = 0x51A7C3E94D20B86FL;
    private static final long STEP = 0x9E3779B97F4A7C15L;
    private static final long[] SLOTS = {
            0x954EDD129B010192L, 0xF2001489EFE9F2DAL,
            0x39104D62FF8EC970L, 0xF73A896F814D9BB5L,
            0xD83C435B6EF31696L, 0xDE8D00C7CE82A067L
    };

    private static volatile String prefix = "";

    private LocketLayoutKeys() {}

    /** Hook: application start. */
    @SuppressWarnings("unused")
    public static void prepare() {
        prefix = expand();
    }

    static String prefix() {
        return prefix;
    }

    private static String expand() {
        StringBuilder key = new StringBuilder(SLOTS.length * Long.BYTES);
        long state = SEED;
        for (long slot : SLOTS) {
            state += STEP;
            long cell = slot ^ mix(state);
            for (int shift = 0; shift < Long.SIZE; shift += Byte.SIZE) {
                char unit = (char) ((cell >>> shift) & 0xFF);
                if (unit != 0) {
                    key.append(unit);
                }
            }
        }
        return key.toString();
    }

    private static long mix(long value) {
        long mixed = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ (mixed >>> 27)) * 0x94D049BB133111EBL;
        return mixed ^ (mixed >>> 31);
    }
}
