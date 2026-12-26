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
package me.toidicakhia.extension.locket.friends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

class LocketServerCallTest {

    @Test
    void anExpiredLoginIsNoticedInEitherForm() throws Exception {
        assertTrue(LocketUsernameLookup.isAuthFailure(401, null));
        assertTrue(LocketUsernameLookup.isAuthFailure(403, null));
        assertTrue(LocketUsernameLookup.isAuthFailure(200,
                new JSONObject("{\"result\":{\"errors\":[\"Please sign in\"],\"status\":401}}")));
        assertFalse(LocketUsernameLookup.isAuthFailure(200, new JSONObject("{\"result\":{\"status\":200}}")));
        assertFalse(LocketUsernameLookup.isAuthFailure(500, null));
    }

    static final class Profile {
        final String a;

        Profile(String uid) {
            a = uid;
        }
    }

    static final class User {
        final Object b;

        User(Object profile) {
            b = profile;
        }
    }

    @Test
    void readsTheUidFromTheShrunkLoginObject() {
        assertEquals("AbCdEfGhIjKlMnOpQrStUvWxYz12",
                LocketUsernameLookup.uidFromProfile(new User(new Profile("AbCdEfGhIjKlMnOpQrStUvWxYz12"))));
        assertNull(LocketUsernameLookup.uidFromProfile(new User(new Profile("firebase"))));
        assertNull(LocketUsernameLookup.uidFromProfile(new User(null)));
        assertNull(LocketUsernameLookup.uidFromProfile("text"));
    }
}
