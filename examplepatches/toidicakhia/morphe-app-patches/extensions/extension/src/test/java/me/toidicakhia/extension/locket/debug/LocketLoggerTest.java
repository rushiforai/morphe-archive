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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocketLoggerTest {

    @BeforeEach
    void setUp() {
        LocketLogger.endExportForTest();
        LocketLogger.setLogFileForTest(null);
        LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
        LocketLogger.clear();
        assertTrue(LocketLogger.flushQuietly(2_000L));
    }

    @AfterEach
    void tearDown() {
        LocketLogger.endExportForTest();
        LocketLogger.setLogFileForTest(null);
        LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
        LocketLogger.clear();
        LocketLogger.flushQuietly(2_000L);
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

    @Test
    void clearEmptiesMemoryImmediatelyAndDeletesLogFileOnIoExecutor(@TempDir java.nio.file.Path tempDir)
            throws Exception {
        File logFile = tempDir.resolve("locket-extra.log").toFile();
        Files.write(logFile.toPath(), "old line\n".getBytes(StandardCharsets.UTF_8));
        LocketLogger.setLogFileForTest(logFile);
        LocketLogger.i("ClearTest", "entry before clear");
        assertTrue(LocketLogger.flushQuietly(2_000L));
        assertTrue(logFile.exists());
        assertFalse(LocketLogger.recentText().isEmpty());

        LocketLogger.clear();
        assertEquals("", LocketLogger.recentText(), "In-memory lines must clear immediately");
        assertTrue(LocketLogger.flushQuietly(2_000L));
        assertFalse(logFile.exists(), "Persistent log file must be deleted on IO_EXECUTOR");
    }

    @Test
    void truncatePreservesDiagnosticHeaderAndNewestTail() {
        StringBuilder report = new StringBuilder();
        report.append("=== LOCKET EXTRA DEBUG REPORT ===\n");
        report.append("Generated: 2026-12-18 12:00:00\n");
        report.append("App: com.locket.app 2.5.1\n");
        report.append("Device: Pixel 9 / Android 15\n");
        report.append("\n=== SAVED LOG ===\n");
        for (int i = 0; i < 400; i++) {
            report.append("12:00:00.000 I/Test: line-number-").append(i).append(" payload padding 0123456789abcdef\n");
        }
        report.append("12:05:00.000 E/Crash: FINAL_FATAL_MARKER\n");

        String truncated = LocketLogger.truncate(report.toString(), 600);
        assertTrue(truncated.length() <= 600, "Truncated report must fit within maxChars");
        assertTrue(truncated.startsWith("=== LOCKET EXTRA DEBUG REPORT ===\n"), "Diagnostic header must be preserved");
        assertTrue(truncated.contains("Device: Pixel 9 / Android 15"), "Device metadata line must be preserved");
        assertTrue(truncated.contains("=== SAVED LOG ==="), "Saved log section header must be preserved");
        assertTrue(truncated.contains("earlier logs truncated"),
                "Truncation marker should indicate omitted middle lines");
        assertTrue(truncated.contains("FINAL_FATAL_MARKER"), "Newest tail lines must be preserved");
    }

    @Test
    void exportDoubleTapGuardPreventsConcurrentRuns() {
        assertFalse(LocketLogger.isExportInFlightForTest());
        assertTrue(LocketLogger.tryBeginExportForTest());
        assertFalse(LocketLogger.tryBeginExportForTest(), "Second concurrent export must be blocked");
        LocketLogger.endExportForTest();
        assertFalse(LocketLogger.isExportInFlightForTest());
        // Null activity must not acquire the guard.
        LocketLogger.exportReport(null);
        assertFalse(LocketLogger.isExportInFlightForTest());
    }

    @Test
    void uploadDebugFormatsCleanCopyWithoutRawPhrasing(@TempDir java.nio.file.Path tempDir) throws Exception {
        assertEquals("Uploading 512 B", LocketUploadDebug.formatToastMessage(512L));
        assertEquals("Uploading 1.5 KB", LocketUploadDebug.formatToastMessage(1536L));
        assertEquals("Uploading media", LocketUploadDebug.formatToastMessage(-1L));
        assertEquals("1.5 KB", LocketUploadDebug.formatLastUploadSummary(1536L));
        assertEquals("Uploaded (size unavailable)", LocketUploadDebug.formatLastUploadSummary(-1L));

        File missing = tempDir.resolve("does-not-exist.jpg").toFile();
        assertEquals(-1L, LocketUploadDebug.fileSizeOrUnknown(missing));
        assertEquals("Uploading media",
                LocketUploadDebug.formatToastMessage(LocketUploadDebug.fileSizeOrUnknown(missing)));

        File present = tempDir.resolve("photo.jpg").toFile();
        Files.write(present.toPath(), new byte[128]);
        assertEquals(128L, LocketUploadDebug.fileSizeOrUnknown(present));
    }

    @Test
    void sanitizeRedactsCookiesNonBearerAuthAndFirebaseHeaders() {
        String raw = "Cookie: session=abc999secret; csrf=tok777\n"
                + "Set-Cookie: sid=xyz111secret; HttpOnly; Path=/\n"
                + "Authorization: Basic dXNlcjpwYXNzMTIz\n"
                + "Authorization: Firebase fb_secret_token_999\n"
                + "X-Firebase-AppCheck: appcheck_token_secret_42\n"
                + "X-Goog-Api-Key: goog_header_secret_88";
        String clean = LocketLogger.sanitize(raw);
        assertFalse(clean.contains("abc999secret"), "Cookie value must be redacted");
        assertFalse(clean.contains("tok777"), "Trailing Cookie value must be redacted");
        assertFalse(clean.contains("xyz111secret"), "Set-Cookie value must be redacted");
        assertFalse(clean.contains("dXNlcjpwYXNzMTIz"), "Basic Authorization must be redacted");
        assertFalse(clean.contains("fb_secret_token_999"), "Firebase Authorization must be redacted");
        assertFalse(clean.contains("appcheck_token_secret_42"), "X-Firebase-AppCheck must be redacted");
        assertFalse(clean.contains("goog_header_secret_88"), "X-Goog-Api-Key must be redacted");
        assertTrue(clean.contains("Cookie: <redacted>"));
        assertTrue(clean.contains("Set-Cookie: <redacted>"));
    }

    @Test
    void sanitizeRedactsJsonSecretFieldsGoogleApiKeysAndGcsSignedUrls() {
        String fakeApiKey = "AIzaSyA1234567890abcdefghijklmnopqrstuv";
        String raw = "{\"idToken\":\"id_tok_secret_1\",\"refreshToken\":\"ref_tok_secret_2\","
                + "\"accessToken\":\"acc_tok_secret_3\",\"apiKey\":\"json_api_secret_4\"} "
                + "key=" + fakeApiKey + " "
                + "https://storage.googleapis.com/locket-prod-bucket/users/u1/pic.jpg"
                + "?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Signature=deadbeefcafebabe1234";
        String clean = LocketLogger.sanitize(raw);
        assertFalse(clean.contains("id_tok_secret_1"), "JSON idToken must be redacted");
        assertFalse(clean.contains("ref_tok_secret_2"), "JSON refreshToken must be redacted");
        assertFalse(clean.contains("acc_tok_secret_3"), "JSON accessToken must be redacted");
        assertFalse(clean.contains("json_api_secret_4"), "JSON apiKey must be redacted");
        assertFalse(clean.contains(fakeApiKey), "Google AIza API key must be redacted");
        assertFalse(clean.contains("locket-prod-bucket"), "GCS signed URL must be redacted");
        assertFalse(clean.contains("deadbeefcafebabe1234"), "X-Goog-Signature must be redacted");
    }

    @Test
    void sanitizeRedactsSnakeCaseJsonSecretFields() {
        String raw = "{\"refresh_token\":\"AMf-vBySecret123\",\"access_token\":\"tok456\","
                + "\"id_token\":\"id789\",\"api_key\":\"k999\"}";
        String clean = LocketLogger.sanitize(raw);
        assertFalse(clean.contains("AMf-vBySecret123"), "JSON refresh_token must be redacted");
        assertFalse(clean.contains("tok456"), "JSON access_token must be redacted");
        assertFalse(clean.contains("id789"), "JSON id_token must be redacted");
        assertFalse(clean.contains("k999"), "JSON api_key must be redacted");
        assertTrue(clean.contains("\"refresh_token\":\"<redacted>\""), "JSON refresh_token key preserved");
        assertTrue(clean.contains("\"access_token\":\"<redacted>\""), "JSON access_token key preserved");
        assertTrue(clean.contains("\"id_token\":\"<redacted>\""), "JSON id_token key preserved");
        assertTrue(clean.contains("\"api_key\":\"<redacted>\""), "JSON api_key key preserved");
    }

    @Test
    void logcatPayloadSanitizesThrowableMessagesAndStackTraces() {
        Throwable error = new RuntimeException(
                "Upload failed for https://storage.googleapis.com/secret-bucket/img.jpg?X-Goog-Signature=sig999 "
                        + "with Authorization: Basic c2VjcmV0");
        String payload = LocketLogger.formatSanitizedLogcatPayload("Bearer msg_tok_123", error);
        assertFalse(payload.contains("msg_tok_123"), "Message bearer token must be redacted");
        assertFalse(payload.contains("secret-bucket"), "Throwable GCS URL must be redacted");
        assertFalse(payload.contains("sig999"), "Throwable signature must be redacted");
        assertFalse(payload.contains("c2VjcmV0"), "Throwable auth header must be redacted");
        assertTrue(payload.contains("RuntimeException"), "Exception class name should remain readable");
    }

    @Test
    void sanitizeRedactsGsUrisSignedUrlsApiKeysAppCheckAndPreservesEmptyCookieNextLine() {
        String raw = "Uploading 1.5 MB -> gs://my-locket-bucket/users/uid_abc123/moments/pic.jpg\n"
                + "https://storage.googleapis.com/bucket/obj?X-Goog-Algorithm=GOOG4-RSA-SHA256"
                + "&X-Goog-Signature=deadbeefcafebabe0123456789&alt=media\n"
                + "https://example.com/signed?X-Goog-Signature=feedface00112233&alt=media\n"
                + "https://identitytoolkit.googleapis.com/v1/accounts:lookup?key=AIzaSySecretKey_12345-abc&foo=bar\n"
                + "X-Firebase-AppCheck: appcheck_secret_token_999\n"
                + "{\"token\":\"plain_tok_secret\"}\n"
                + "Cookie:\n"
                + "Safe-Next-Line: preserved_value\n"
                + "Set-Cookie:   \r\n"
                + "Another-Safe-Line: also_preserved";

        String clean = LocketLogger.sanitize(raw);

        assertFalse(clean.contains("my-locket-bucket"), "gs:// bucket must be redacted");
        assertFalse(clean.contains("uid_abc123"), "gs:// user UID/path must be redacted");
        assertTrue(clean.contains("gs://<redacted>"));

        assertFalse(clean.contains("deadbeefcafebabe0123456789"), "GCS X-Goog-Signature must be redacted");
        assertFalse(clean.contains("feedface00112233"), "Query X-Goog-Signature must be redacted");
        assertTrue(clean.contains("X-Goog-Signature=<redacted>"));

        assertFalse(clean.contains("AIzaSySecretKey_12345-abc"), "Query AIza API key must be redacted");
        assertTrue(clean.contains("?key=<redacted>&foo=bar"));

        assertFalse(clean.contains("appcheck_secret_token_999"), "X-Firebase-AppCheck value must be redacted");
        assertTrue(clean.contains("X-Firebase-AppCheck: <redacted>"));

        assertFalse(clean.contains("plain_tok_secret"), "JSON token field must be redacted");

        assertTrue(clean.contains("Safe-Next-Line: preserved_value"),
                "Empty Cookie: header must not eat the following line");
        assertTrue(clean.contains("Another-Safe-Line: also_preserved"),
                "Empty Set-Cookie: header must not eat the following line");
    }

    @Test
    void formatLogcatMessageSanitizesThrowableMessages() {
        Throwable error = new IllegalStateException(
                "failed with sig=errsig42 Bearer raw_secret_tok {\"idToken\":\"tok_in_throwable\"}");
        String formatted = LocketLogger.formatLogcatMessage("Request failed token=msg_tok", error);
        assertFalse(formatted.contains("errsig42"));
        assertFalse(formatted.contains("raw_secret_tok"));
        assertFalse(formatted.contains("tok_in_throwable"));
        assertFalse(formatted.contains("msg_tok"));
        assertTrue(formatted.contains("IllegalStateException"));
    }

    @Test
    void levelFilteringRespectsMinimalNormalAndDetailed() {
        assertEquals(LocketLogger.LEVEL_NORMAL, LocketLogger.normalizeLevel(null));
        assertEquals(LocketLogger.LEVEL_NORMAL, LocketLogger.normalizeLevel("unknown"));
        assertEquals(LocketLogger.LEVEL_MINIMAL, LocketLogger.normalizeLevel(" MINIMAL "));
        assertEquals(LocketLogger.LEVEL_DETAILED, LocketLogger.normalizeLevel("Detailed"));

        // Minimal: only E
        LocketLogger.setLevel(LocketLogger.LEVEL_MINIMAL);
        assertEquals(LocketLogger.LEVEL_MINIMAL, LocketLogger.getLevel());
        assertFalse(LocketLogger.isDetailedEnabled());
        assertEquals(200, LocketLogger.maxLines());
        assertEquals(128L * 1024L, LocketLogger.maxFileBytes());
        LocketLogger.d("Lvl", "min-d");
        LocketLogger.i("Lvl", "min-i");
        LocketLogger.w("Lvl", "min-w");
        LocketLogger.e("Lvl", "min-e");
        String minText = LocketLogger.recentText();
        assertFalse(minText.contains("min-d"));
        assertFalse(minText.contains("min-i"));
        assertFalse(minText.contains("min-w"));
        assertTrue(minText.contains("min-e"));

        // Normal: I, W, E (drops D)
        LocketLogger.clear();
        LocketLogger.setLevel(LocketLogger.LEVEL_NORMAL);
        assertEquals(LocketLogger.LEVEL_NORMAL, LocketLogger.getLevel());
        assertFalse(LocketLogger.isDetailedEnabled());
        assertEquals(500, LocketLogger.maxLines());
        assertEquals(512L * 1024L, LocketLogger.maxFileBytes());
        LocketLogger.d("Lvl", "norm-d");
        LocketLogger.i("Lvl", "norm-i");
        LocketLogger.w("Lvl", "norm-w");
        LocketLogger.e("Lvl", "norm-e");
        String normText = LocketLogger.recentText();
        assertFalse(normText.contains("norm-d"));
        assertTrue(normText.contains("norm-i"));
        assertTrue(normText.contains("norm-w"));
        assertTrue(normText.contains("norm-e"));

        // Detailed: D, I, W, E
        LocketLogger.clear();
        LocketLogger.setLevel(LocketLogger.LEVEL_DETAILED);
        assertEquals(LocketLogger.LEVEL_DETAILED, LocketLogger.getLevel());
        assertTrue(LocketLogger.isDetailedEnabled());
        assertEquals(1000, LocketLogger.maxLines());
        assertEquals(1024L * 1024L, LocketLogger.maxFileBytes());
        LocketLogger.d("Lvl", "det-d");
        LocketLogger.i("Lvl", "det-i");
        LocketLogger.w("Lvl", "det-w");
        LocketLogger.e("Lvl", "det-e");
        String detText = LocketLogger.recentText();
        assertTrue(detText.contains("det-d"));
        assertTrue(detText.contains("det-i"));
        assertTrue(detText.contains("det-w"));
        assertTrue(detText.contains("det-e"));
    }

    @Test
    void clearPreventsQueuedStaleWritesFromRecreatingLogFile(@TempDir java.nio.file.Path tempDir) throws Exception {
        File file = tempDir.resolve("locket-extra.log").toFile();
        LocketLogger.setLogFileForTest(file);

        for (int i = 0; i < 40; i++) {
            LocketLogger.i("RaceTest", "before-clear-" + i);
        }
        LocketLogger.clear();
        assertTrue(LocketLogger.flushQuietly(3_000L));
        assertEquals("", LocketLogger.recentText());
        assertFalse(file.exists(), "Stale queued writes must not recreate deleted log file");

        LocketLogger.i("RaceTest", "after-clear-entry");
        assertTrue(LocketLogger.flushQuietly(3_000L));
        assertTrue(file.exists());
        String persisted = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        assertFalse(persisted.contains("before-clear-"));
        assertTrue(persisted.contains("after-clear-entry"));
    }

    @Test
    void trimFilePreservesTailWhenSingleLineExceedsHalfCap(@TempDir java.nio.file.Path tempDir) throws Exception {
        LocketLogger.setLevel(LocketLogger.LEVEL_MINIMAL); // cap = 128 KiB, half = 64 KiB
        File file = tempDir.resolve("huge-line.log").toFile();

        StringBuilder huge = new StringBuilder(140 * 1024);
        for (int i = 0; i < 140 * 1024; i++) {
            huge.append('A');
        }
        huge.append("TAIL_MARKER\n");
        Files.write(file.toPath(), huge.toString().getBytes(StandardCharsets.UTF_8));

        LocketLogger.trimFileForTest(file);
        assertTrue(file.length() > 0L, "Trim must not empty file when single line exceeds half-cap");
        assertTrue(file.length() <= 64L * 1024L);
        String trimmed = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        assertTrue(trimmed.endsWith("TAIL_MARKER\n"));
    }

    @Test
    void trimFileAlignsToLineBoundaryForNormalMultiLineLog(@TempDir java.nio.file.Path tempDir) throws Exception {
        LocketLogger.setLevel(LocketLogger.LEVEL_MINIMAL); // cap = 128 KiB, half = 64 KiB
        File file = tempDir.resolve("multi-line.log").toFile();

        StringBuilder content = new StringBuilder(150 * 1024);
        for (int i = 0; i < 2000; i++) {
            content.append("LINE-").append(i).append("-012345678901234567890123456789012345678901234567890123456789012345\n");
        }
        Files.write(file.toPath(), content.toString().getBytes(StandardCharsets.UTF_8));

        LocketLogger.trimFileForTest(file);
        assertTrue(file.length() > 0L && file.length() <= 64L * 1024L);
        String trimmed = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        assertTrue(trimmed.startsWith("LINE-"), "Trimmed multi-line log should begin on a clean line boundary");
        assertTrue(trimmed.contains("LINE-1999-"));
    }

    @Test
    void truncateForShareCapsAtMaxShareChars() {
        StringBuilder large = new StringBuilder(LocketLogger.MAX_SHARE_CHARS + 500);
        for (int i = 0; i < LocketLogger.MAX_SHARE_CHARS + 500; i++) {
            large.append('x');
        }
        large.append("END");
        String truncated = LocketLogger.truncateForShare(large.toString());
        assertEquals(LocketLogger.MAX_SHARE_CHARS, truncated.length());
        assertTrue(truncated.endsWith("END"));
    }

    @Test
    void sanitizeRedactsPasswordAndClientSecretJsonFields() {
        String raw = "{\"password\":\"hunter2secret\",\"client_secret\":\"cs_top_secret\"}";
        String clean = LocketLogger.sanitize(raw);
        assertFalse(clean.contains("hunter2secret"));
        assertFalse(clean.contains("cs_top_secret"));
        assertTrue(clean.contains("\"password\":\"<redacted>\""));
        assertTrue(clean.contains("\"client_secret\":\"<redacted>\""));
    }

    @Test
    void loadRecentLinesDropsStaleLinesWhenClearGenerationAdvances(@TempDir java.nio.file.Path tempDir)
            throws Exception {
        File file = tempDir.resolve("stale.log").toFile();
        Files.write(file.toPath(), "old-pre-clear-line\n".getBytes(StandardCharsets.UTF_8));
        long staleGeneration = LocketLogger.clearGenerationForTest();
        LocketLogger.clear();
        LocketLogger.loadRecentLinesForTest(file, staleGeneration);
        assertEquals("", LocketLogger.recentText(), "Stale init load must not resurrect pre-clear lines after clear()");

        long currentGeneration = LocketLogger.clearGenerationForTest();
        LocketLogger.loadRecentLinesForTest(file, currentGeneration);
        assertTrue(LocketLogger.recentText().contains("old-pre-clear-line"));
    }

    @Test
    void uploadDebugQueriesOnlyContentScheme() {
        assertTrue(LocketUploadDebug.shouldQueryScheme("content"));
        assertFalse(LocketUploadDebug.shouldQueryScheme("file"));
        assertFalse(LocketUploadDebug.shouldQueryScheme("http"));
        assertFalse(LocketUploadDebug.shouldQueryScheme(null));
    }
}
