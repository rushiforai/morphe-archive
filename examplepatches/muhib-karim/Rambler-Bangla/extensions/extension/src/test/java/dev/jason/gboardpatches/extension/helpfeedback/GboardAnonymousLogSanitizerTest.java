package dev.jason.gboardpatches.extension.helpfeedback;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public final class GboardAnonymousLogSanitizerTest {
    @Test
    public void redactsUnicodeTextSecretsPiiPathsAndPackages() {
        String raw = "failed on \u0986\u09ae\u09bf \u09ac\u09be\u0982\u09b2\u09be user=alice@example.com @johndoe";
        String out = GboardAnonymousLogSanitizer.sanitizeLine(raw);
        assertTrue(out.contains("[redacted-text]"));
        assertTrue(out.contains("<email>"));
        assertTrue(out.contains("<handle>"));
        assertFalse(out.contains("\u0986\u09ae\u09bf"));
        assertFalse(out.contains("alice@example.com"));
        assertFalse(out.contains("@johndoe"));

        String secret = GboardAnonymousLogSanitizer.sanitizeLine(
                "password=supersecret api_key=abc123 pairing_code=654321 token=xyz999 text=\"private message\" clip=secretword prompt='do not leak'");
        assertFalse(secret.contains("supersecret"));
        assertFalse(secret.contains("abc123"));
        assertFalse(secret.contains("654321"));
        assertFalse(secret.contains("xyz999"));
        assertFalse(secret.contains("private message"));
        assertFalse(secret.contains("secretword"));
        assertFalse(secret.contains("do not leak"));
        assertTrue(secret.contains("password=<redacted>"));
        assertTrue(secret.contains("pairing_code=<redacted>"));
        assertTrue(secret.contains("text=<redacted>"));

        String tokA = "sk" + "-1234567890abcdef";
        String tokB = "AI" + "zaSyDummyKey1234567890abcd";
        String tokC = "gh" + "p_1234567890abcdefghij1234";
        String tokD = "Bearer " + "abcdefgh12345678";
        String tokJwt = "ey" + "JhbGciOiJIUzI1NiJ9." + "eyJzdWIiOiIxMjM0NTY3ODkwIn0." + "abcDEF1234567890";
        String tokens = GboardAnonymousLogSanitizer.sanitizeLine(
                "a=" + tokA + " b=" + tokB + " c=" + tokC + " d=" + tokD + " jwt=" + tokJwt);
        assertFalse(tokens.contains(tokA));
        assertFalse(tokens.contains(tokB));
        assertFalse(tokens.contains(tokC));
        assertFalse(tokens.contains("abcdefgh12345678"));
        assertFalse(tokens.contains("JhbGciOiJIUzI1NiJ9"));
    }

    @Test
    public void handlesUrlsHostsPathsNetworkAddressesNumbersBlobsAndQuotedStrings() {
        String urls = GboardAnonymousLogSanitizer.sanitizeLine(
                "bad=https://evil.example.org/secret?a=1 ok=https://github.com/muhib-karim/Rambler-Bangla/issues?logs=hidden host=gboardimagen-pa.googleapis.com");
        assertTrue(urls.contains("bad=<url>"));
        assertFalse(urls.contains("evil.example.org"));
        assertTrue(urls.contains("ok=https://github.com/muhib-karim/Rambler-Bangla/issues"));
        assertFalse(urls.contains("logs=hidden"));
        assertTrue(urls.contains("gboardimagen-pa.googleapis.com"));

        String paths = GboardAnonymousLogSanitizer.sanitizeLine(
                "uri=content://com.example.provider/items/42 p1=/storage/emulated/0/Download/private.txt p2=/data/user/0/com.example.chat/files/db p3=/Users/alice/notes.txt p4=/storage/emulated/0/Download/My Tax Return.txt failed");
        assertTrue(paths.contains("<uri>"));
        assertFalse(paths.contains("private.txt"));
        assertFalse(paths.contains("notes.txt"));
        assertFalse(paths.contains("My Tax Return"));
        assertFalse(paths.contains("Tax Return.txt"));
        assertTrue(paths.contains("p4=<path> failed"));
        assertTrue(paths.contains("<path>"));

        String net = GboardAnonymousLogSanitizer.sanitizeLine(
                "v4=192.168.1.42:2121 v6=fe80::1ff:fe23:4567:890a mac=AA:BB:CC:DD:EE:FF");
        assertEquals("v4=<ip> v6=<ip> mac=<mac>", net);

        String nums = GboardAnonymousLogSanitizer.sanitizeLine(
                "phone=+880 1711-234567 local=01711234567 ver=18.5.4.993608717 id=0x7f0b05c5");
        assertFalse(nums.contains("1711-234567"));
        assertFalse(nums.contains("01711234567"));
        assertTrue(nums.contains("ver=18.5.4.993608717"));
        assertTrue(nums.contains("id=0x7f0b05c5"));

        String blobs = GboardAnonymousLogSanitizer.sanitizeLine(
                "hex=0123456789abcdef0123456789abcdef b64=YWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXo= quote=\"this is a long private typed sentence\"");
        assertFalse(blobs.contains("0123456789abcdef"));
        assertFalse(blobs.contains("YWJjZGVm"));
        assertFalse(blobs.contains("private typed sentence"));
        assertTrue(blobs.contains("\"<redacted>\""));
    }

    @Test
    public void preservesAllowedPackagesAndRedactsThirdPartyPackages() {
        String out = GboardAnonymousLogSanitizer.sanitizeLine(
                "pkg=com.example.chat package=com.aidev2024.ramblerbangla packageName=com.google.android.inputmethod.latin");
        assertTrue(out.contains("pkg=<app>"));
        assertTrue(out.contains("package=com.aidev2024.ramblerbangla"));
        assertTrue(out.contains("packageName=com.google.android.inputmethod.latin"));
        assertFalse(out.contains("com.example.chat"));
    }

    @Test
    public void filtersTagsStripsPidsCollapsesDuplicatesCapsLineAndKeepsNewestTail() {
        List<String> raw = new ArrayList<>(Arrays.asList(
                "I/RamblerScriptFix( 1234): info should be dropped",
                "D/GboardPatches( 1234): debug should be dropped",
                "V/RamblerVoiceOrb( 1234): verbose should be dropped",
                "W/LatinIme( 1234): stock Gboard tag must be dropped",
                "E/Delight5( 1234): stock Gboard tag must be dropped",
                "W/AndroidRuntime( 1234): warning level on crash tag dropped",
                "W/RamblerScriptFix( 1234): normalizer timeout",
                "W/RamblerScriptFix( 5678): normalizer timeout",
                "W/RamblerScriptFix( 9012): normalizer timeout",
                "E/AndroidRuntime( 1234): java.lang.IllegalStateException: boom",
                "E/art     (  42): Verification failed",
                "F/DEBUG   (  99): Build fingerprint skipped",
                "F/libc    ( 100): Fatal signal 11"
        ));
        List<String> out = GboardAnonymousLogSanitizer.sanitizeAndDeduplicateLogLines(raw, 10);
        assertEquals(5, out.size());
        assertEquals("W/RamblerScriptFix: normalizer timeout (x3)", out.get(0));
        assertEquals("E/AndroidRuntime: java.lang.IllegalStateException: boom", out.get(1));
        assertEquals("E/art: Verification failed", out.get(2));
        assertEquals("F/DEBUG: Build fingerprint skipped", out.get(3));
        assertEquals("F/libc: Fatal signal 11", out.get(4));

        StringBuilder huge = new StringBuilder("W/GboardPatches(1): ");
        for (int i = 0; i < 400; i++) huge.append('z');
        List<String> capped = GboardAnonymousLogSanitizer.sanitizeAndDeduplicateLogLines(
                Arrays.asList(huge.toString(), "W/GboardPatches(1): newest"), 1);
        assertEquals(1, capped.size());
        assertEquals("W/GboardPatches: newest", capped.get(0));

        List<String> longOnly = GboardAnonymousLogSanitizer.sanitizeAndDeduplicateLogLines(
                Arrays.asList(huge.toString()), 5);
        assertEquals(1, longOnly.size());
        assertTrue(longOnly.get(0).length() <= GboardAnonymousLogSanitizer.MAX_LINE_LENGTH);
        assertTrue(longOnly.get(0).endsWith("..."));

        StringBuilder hexBlob = new StringBuilder("W/GboardPatches(1): ");
        for (int i = 0; i < 64; i++) hexBlob.append('a');
        List<String> redactedHex = GboardAnonymousLogSanitizer.sanitizeAndDeduplicateLogLines(
                Arrays.asList(hexBlob.toString()), 5);
        assertEquals(Collections.singletonList("W/GboardPatches: <redacted>"), redactedHex);
    }

    @Test
    public void sanitizesDeviceModelAndDeduplicatesManufacturerPrefix() {
        assertEquals("Google Pixel 8", GboardAnonymousLogSanitizer.sanitizeDeviceModel("Google", "Pixel 8"));
        assertEquals("Xiaomi 14", GboardAnonymousLogSanitizer.sanitizeDeviceModel("Xiaomi", "Xiaomi 14"));
        assertEquals("Unknown device", GboardAnonymousLogSanitizer.sanitizeDeviceModel("", null));
        String cleaned = GboardAnonymousLogSanitizer.sanitizeDeviceModel("Brand\u0000Inc", "Model!\u0986Pro");
        assertFalse(cleaned.contains("\u0986"));
        assertFalse(cleaned.contains("\u0000"));
        assertTrue(cleaned.length() <= GboardAnonymousLogSanitizer.MAX_DEVICE_MODEL_LENGTH);
    }
}
