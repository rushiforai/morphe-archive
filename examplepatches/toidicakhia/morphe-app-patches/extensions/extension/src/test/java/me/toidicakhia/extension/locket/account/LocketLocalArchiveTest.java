package me.toidicakhia.extension.locket.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipFile;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

public final class LocketLocalArchiveTest {
    @Test public void accountExportRedactsSecretsRecursivelyButPreservesProfileFields() throws Exception {
        JSONObject account = new JSONObject().put("uid", "owner")
                .put("name", "Owner").put("token", "private")
                .put("profile", new JSONObject().put("username", "owner_name")
                        .put("session", "private").put("refreshToken", "private"));
        JSONArray accounts = new JSONArray().put(account);
        JSONObject index = new JSONObject().put("accounts", accounts)
                .put("active", "a1").put("clientCredential", "private");
        JSONObject cleaned = LocketAccounts.redactMetadata(index);
        assertEquals("a1", cleaned.getString("active"));
        assertEquals("owner", cleaned.getJSONArray("accounts").getJSONObject(0).getString("uid"));
        assertEquals("Owner", cleaned.getJSONArray("accounts").getJSONObject(0).getString("name"));
        assertEquals("owner_name", cleaned.getJSONArray("accounts").getJSONObject(0)
                .getJSONObject("profile").getString("username"));
        assertFalse(cleaned.toString().toLowerCase().contains("token"));
        assertFalse(cleaned.toString().toLowerCase().contains("session"));
        assertFalse(cleaned.toString().toLowerCase().contains("credential"));
        assertEquals("private", index.getJSONArray("accounts").getJSONObject(0).getString("token"));
    }

    @Test public void archiveNamesCannotTraverseAndUrlsDoNotExposeQueries() {
        String safeName = LocketLocalArchive.safeMediaName("../../etc/passwd");
        assertTrue(safeName.matches("[A-Za-z0-9._-]+"));
        assertTrue(!safeName.contains(".."));
        assertEquals("https://cdn.example/photo.jpg",
                LocketLocalArchive.stripUrlSecrets("https://cdn.example/photo.jpg?token=private#fragment"));
    }

    @Test public void completedArchiveZipPreservesCapturesAndUnknownMetadata() throws Exception {
        File root = Files.createTempDirectory("locket-export").toFile();
        File capture = new File(root, "capture-main.jpg");
        byte[] original = new byte[] {(byte) 0xff, (byte) 0xd8, 0, 1, 2, 3, (byte) 0xff, (byte) 0xd9};
        Files.write(capture.toPath(), original);
        byte[] futureMetadata = "{\"later_field\":42}".getBytes(StandardCharsets.UTF_8);
        List<LocketLocalArchive.Entry> entries = new ArrayList<>();
        entries.add(LocketLocalArchive.Entry.file("photos/captured/capture-main.jpg", capture));
        entries.add(LocketLocalArchive.Entry.bytes("unknown-future-object.json", futureMetadata));
        File zip = new File(root, "export.zip");
        LocketLocalArchive.writeZip(zip, entries);
        try (ZipFile reader = new ZipFile(zip)) {
            assertTrue(Arrays.equals(original, reader.getInputStream(
                    reader.getEntry("photos/captured/capture-main.jpg")).readAllBytes()));
            assertTrue(Arrays.equals(futureMetadata, reader.getInputStream(
                    reader.getEntry("unknown-future-object.json")).readAllBytes()));
            assertEquals(2, reader.size());
        }
    }
}
