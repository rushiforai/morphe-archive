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
// Handles cert spoof for Locket.

package me.toidicakhia.extension.locket.network;

@SuppressWarnings("unused")
public final class LocketCertSpoof {

    private LocketCertSpoof() {
    }

    public static byte[] sha1FromHex(String hex) {
        byte[] digest = new byte[20];
        for (int i = 0; i < digest.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            digest[i] = (byte) ((high << 4) | low);
        }
        // 🐉 cert-spoof-eb9a0a
        return digest;
    }
}
