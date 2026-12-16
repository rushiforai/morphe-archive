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
// Handles logger tests for Locket.

package me.toidicakhia.extension.locket.debug;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketLoggerTest {

    @BeforeEach
    void setUp() {
        LocketLogger.clear();
    }

    @Test
    void sanitizeRedactsBearerJwtAndFirebaseStorageUrls() {
        String raw = "Uploading 1.2 MB -> https://firebasestorage.googleapis.com/v0/b/x/o/y?alt=media&token=secret123 "
                + "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.sig_value";
        String clean = LocketLogger.sanitize(raw);
        assertFalse(clean.contains("secret123"), "Query token must be redacted");
        assertFalse(clean.contains("eyJhbGci"), "JWT must be redacted");
        assertFalse(clean.contains("/v0/b/x/o/y"), "Firebase Storage URL path must be redacted");
    }

    @Test
    void sanitizeRedactsBareFirebaseStorageUrlWithoutQuery() {
        String raw = "Uploading 2.0 MB -> https://firebasestorage.googleapis.com/v0/b/my-bucket/o/users%2F123%2Fphoto.jpg";
        String clean = LocketLogger.sanitize(raw);
        assertFalse(clean.contains("my-bucket"), "Bucket name in bare Firebase Storage URL must be redacted");
        assertFalse(clean.contains("photo.jpg"), "Object path in bare Firebase Storage URL must be redacted");
    }

    @Test
    void sanitizeHandlesNullAndEmptySafely() {
        assertEquals("", LocketLogger.sanitize(null));
        assertEquals("", LocketLogger.sanitize(""));
        assertEquals("plain message", LocketLogger.sanitize("plain message"));
    }

    @Test
    void recordRedactsBeforeBufferingInMemory() {
        LocketLogger.i("Test", "token=abc999secret Authorization: Bearer topsecretvalue");
        String recent = LocketLogger.recentText();
        assertFalse(recent.contains("abc999secret"));
        assertFalse(recent.contains("topsecretvalue"));
        assertTrue(recent.contains("I/Test:"));
    }

    @Test
    void recordRawAndErrorLoggingRedactSensitiveData() {
        LocketLogger.recordRaw("line with https://firebasestorage.googleapis.com/v0/b/b1/o/p1?token=rawtok");
        LocketLogger.e("TestErr", "Bearer errortok99", new IllegalStateException("sig=errsig42"));
        String recent = LocketLogger.recentText();
        assertFalse(recent.contains("rawtok"));
        assertFalse(recent.contains("b1/o/p1"));
        assertFalse(recent.contains("errortok99"));
        assertFalse(recent.contains("errsig42"));
    }

    @Test
    void flushQuietlyCompletesQueuedWritesWithinTimeout() {
        LocketLogger.i("AsyncTest", "hello");
        assertTrue(LocketLogger.flushQuietly(2_000L));
        assertTrue(LocketLogger.recentText().contains("hello"));
    }
}
