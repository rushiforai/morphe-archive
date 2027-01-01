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

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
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

    @Test
    void nonJsonHtmlResponsesBecomeEmptyObjectsInsteadOfThrowing() throws Exception {
        assertEquals(0, LocketUsernameLookup.parseJsonBody(404, "<html><head></head></html>").length());
        assertEquals(0, LocketUsernameLookup.parseJsonBody(502, "<html><head>Bad gateway</head></html>").length());
        assertEquals(0, LocketUsernameLookup.parseJsonBody(403, "<html>").length());
        assertEquals(0, LocketUsernameLookup.parseJsonBody(200, "").length());
        assertEquals(0, LocketUsernameLookup.parseJsonBody(200, "   ").length());
        assertEquals(0, LocketUsernameLookup.parseJsonBody(500, "not json").length());

        JSONObject parsed = LocketUsernameLookup.parseJsonBody(200, "{\"result\":{\"status\":200}}");
        assertEquals(200, parsed.getJSONObject("result").getInt("status"));
        JSONObject empty = LocketUsernameLookup.parseJsonBody(204, null);
        assertEquals(0, empty.length());
    }

    @Test
    void firebaseNotReadyIsRecognizedThroughInvocationAndCauseWrappers() {
        IllegalStateException notReady =
                new IllegalStateException("Default FirebaseApp is not initialized in this process com.locket.Locket");
        assertTrue(LocketUsernameLookup.isFirebaseNotReady(notReady));
        assertTrue(LocketUsernameLookup.isFirebaseNotReady(new InvocationTargetException(notReady, "invoke")));
        assertTrue(LocketUsernameLookup.isFirebaseNotReady(new RuntimeException("wrapper", notReady)));
        assertTrue(LocketUsernameLookup.isFirebaseNotReady(
                new IllegalStateException("Make sure to call FirebaseApp.initializeApp(Context) first.")));
        assertFalse(LocketUsernameLookup.isFirebaseNotReady(null));
        assertFalse(LocketUsernameLookup.isFirebaseNotReady(new IOException("offline")));
    }

    @Test
    void firebaseMissingClassesAreRecognizedThroughWrappers() {
        assertTrue(LocketUsernameLookup.isFirebaseMissing(
                new ClassNotFoundException("com.google.firebase.auth.FirebaseAuth")));
        assertTrue(LocketUsernameLookup.isFirebaseMissing(
                new RuntimeException(new NoClassDefFoundError("com/google/firebase/auth/FirebaseAuth"))));
        assertFalse(LocketUsernameLookup.isFirebaseMissing(new IOException("offline")));
        assertFalse(LocketUsernameLookup.isFirebaseMissing(null));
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
