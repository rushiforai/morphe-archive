package app.voidhack.extension.applemusic.diagnostics;

import org.junit.Test;

import static org.junit.Assert.*;

public class LogSanitizerTest {
    private static void masked(String input) {
        String safe = LogSanitizer.sanitizeText(input);
        assertFalse(safe, safe.contains("PRIVATEVALUE"));
        assertTrue(safe, safe.contains("[redacted]"));
        assertEquals(safe, LogSanitizer.sanitizeText(safe));
    }

    @Test public void credentialsAndHeaders() {
        for (String key : new String[]{"Authorization", "Media-User-Token", "Cookie", "Set-Cookie", "X-Api-Key"}) {
            masked("Request " + key + ": name=PRIVATEVALUE; other=PRIVATEVALUE");
        }
        masked("Bearer PRIVATEVALUE");
        masked("abcdefghijklmnopqrstuvwx.abcDEF.abcdefghijklmnopqrstuvwxPRIVATEVALUE");
        masked("{\\\"access_token\\\":\\\"PRIVATEVALUE\\\"}");
        masked("Bot PRIVATEVALUE");
        masked("Discogs token=PRIVATEVALUE");
        masked("eyJhbGciOiJIUzI1NiJ9.PRIVATEVALUE.signature");
    }

    @Test public void discogsPreservesKeyAndMasksQuotedAndBareValues() {
        for (String value : new String[]{"PRIVATEVALUE", "\"PRIVATEVALUE\"", "'PRIVATEVALUE'"}) {
            assertEquals("Discogs token=[redacted]", LogSanitizer.sanitizeText("Discogs token=" + value));
        }
        masked("Discogs token = \"not\\\" done PRIVATEVALUE\"");
        masked("Discogs oauth_token=\"PRIVATEVALUE\"");
        masked("Discogs token=\\\"PRIVATEVALUE\\\"");
        masked("Discogs token=value&oauth_token=\"PRIVATEVALUE\"");
    }

    @Test public void oauthAndCustomCredentials() {
        for (String key : new String[]{"oauth_token", "oauth_token_secret", "oauth_signature",
                "oauth_consumer_key", "OAuth_nonce", "custom_access_token", "custom_secret", "service_key"}) {
            masked(key + "=PRIVATEVALUE");
            masked("{\"" + key + "\":\"PRIVATEVALUE\"}");
            masked("{\\\"" + key + "\\\":\\\"PRIVATEVALUE\\\"}");
            assertEquals("?q=ok&" + key + "=[redacted]&limit=1",
                    LogSanitizer.sanitizeText("?q=ok&" + key + "=PRIVATEVALUE&limit=1"));
        }
    }

    @Test public void removableStorageAndEscapedUris() {
        assertEquals("Reading [redacted]", LogSanitizer.sanitizeText("Reading /storage/ABCD-1234/Music/file.flac"));
        masked("file:///storage/ABCD-1234/Music/PRIVATEVALUE.txt");
        masked("/storage/ABCD-1234/Music/PRIVATEVALUE.txt");
        for (String scheme : new String[]{"file://", "file:\\/\\/", "content://", "content:\\/\\/"}) {
            assertEquals("{\"uri\":\"" + scheme + "[redacted]\",\"ok\":true}",
                    LogSanitizer.sanitizeText("{\"uri\":\"" + scheme
                            + "com.android.externalstorage.documents\\/tree\\/PRIVATEVALUE\",\"ok\":true}"));
        }
        masked("file:\\/\\/\\/storage\\/ABCD-1234\\/Music\\/PRIVATEVALUE.txt");
    }

    @Test(timeout = 5000) public void longNonMatchAndUnterminatedQuotedValue() {
        String prefix = "a-".repeat(50000);
        assertEquals(prefix, LogSanitizer.sanitizeText(prefix));
        masked("oauth_token=\"" + "x\\\"".repeat(50000) + "PRIVATEVALUE");
    }

    @Test public void jsonAndFormSecrets() {
        for (String key : new String[]{"access_token", "refresh_token", "session_token", "id_token",
                "token", "secret", "password", "client_secret", "api_key", "code", "state",
                "code_verifier", "authorization", "cookie", "media-user-token"}) {
            masked("{\"" + key + "\":\"test\\\" PRIVATEVALUE\"}");
            masked("https://host/?ok=1&" + key + "=PRIVATEVALUE&x=1");
            masked(key + "=PRIVATEVALUE");
        }
    }

    @Test public void pemPathsAndDocuments() {
        masked("-----BEGIN RSA PRIVATE KEY-----\nPRIVATEVALUE\n-----END RSA PRIVATE KEY-----");
        masked("-----BEGIN PRIVATE KEY-----\nPRIVATEVALUE");
        masked("content://provider/tree/primary%3APRIVATEVALUE?query=PRIVATEVALUE");
        for (String path : new String[]{"/storage/emulated/0/", "/sdcard/", "/data/user/0/", "/data/data/"}) {
            masked("Reading " + path + "Folder name/PRIVATEVALUE.txt");
        }
    }

    @Test public void preservesStackAndHandlesCycles() {
        Exception inner = new IllegalArgumentException("token=PRIVATEVALUE");
        Exception outer = new IllegalStateException("Bearer PRIVATEVALUE", inner);
        inner.initCause(outer);
        outer.addSuppressed(new Exception("password=PRIVATEVALUE"));
        String text = LogSanitizer.formatThrowable(outer);
        assertTrue(text.contains("java.lang.IllegalStateException"));
        assertTrue(text.contains("Caused by: java.lang.IllegalArgumentException"));
        assertTrue(text.contains("Suppressed: java.lang.Exception"));
        assertTrue(text.contains("\tat " + getClass().getName()));
        assertFalse(text.contains("PRIVATEVALUE"));
    }
}
