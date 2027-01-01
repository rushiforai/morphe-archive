package app.saveinstants.extension;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Properties;

import app.saveinstants.extension.InstantsVault.Item;

public class VaultBackupTest {
    @Rule public TemporaryFolder temporary = new TemporaryFolder();

    @Test
    public void restoresMediaAndMetadataWithoutSavingTheNetworkAddress() throws IOException {
        Item original = new Item("12345_678", "ariana", null, "https://cdninstagram.com/a.mp4?token=value",
                true, 90L, 100L, true, null, 0L);
        File video = temporary.newFile("instant-1.mp4");
        Files.write(video.toPath(), new byte[]{1, 2, 3});
        Properties manifest = manifest(1);
        VaultBackup.writeItem(manifest, 0, original, "media/0.mp4");

        ByteArrayOutputStream serialized = new ByteArrayOutputStream();
        manifest.store(serialized, "test");
        Properties decoded = new Properties();
        decoded.load(new ByteArrayInputStream(serialized.toByteArray()));
        Item restored = VaultBackup.readItems(decoded, Collections.singletonMap("media/0.mp4", video)).get(0);
        assertEquals(original.mediaId, restored.mediaId);
        assertEquals(original.username, restored.username);
        assertEquals(original.takenAtMs, restored.takenAtMs);
        assertEquals(original.capturedAtMs, restored.capturedAtMs);
        assertTrue(restored.favorite);
        assertTrue(restored.isVideo);
        assertEquals(video.getName(), restored.offlineName);
        assertEquals(3, restored.offlineBytes);
        assertNull(restored.mediaUrl());
        assertTrue(decoded.values().stream().noneMatch(value -> value.toString().contains("token=value")));
    }

    @Test
    public void acceptsAnEntryWhoseMediaWasAlreadyUnavailableWhenExported() throws IOException {
        Item original = new Item("123", "sender", null, null, false, null, 50L, false, null, 0L);
        Properties manifest = manifest(1);
        VaultBackup.writeItem(manifest, 0, original, null);
        Item restored = VaultBackup.readItems(manifest, Collections.emptyMap()).get(0);
        assertEquals(original.username, restored.username);
        assertNull(restored.takenAtMs);
        assertNull(restored.offlineName);
    }

    @Test
    public void rejectsMissingAndInvalidMediaReferences() throws IOException {
        Item original = new Item("123", "sender", null, null, true, null, 50L, false, null, 0L);
        Properties manifest = manifest(1);
        VaultBackup.writeItem(manifest, 0, original, "media/0.mp4");
        assertThrows(IOException.class, () -> VaultBackup.readItems(manifest, Collections.emptyMap()));

        File file = temporary.newFile("wrong.mp4");
        VaultBackup.writeItem(manifest, 0, original, "../wrong.mp4");
        assertThrows(IOException.class, () -> VaultBackup.readItems(manifest, Collections.singletonMap("../wrong.mp4", file)));
    }

    @Test
    public void rejectsTwoRecordsForTheSameInstant() {
        Properties manifest = manifest(2);
        VaultBackup.writeItem(manifest, 0, new Item("123", "a", null, null, false, null, 10L, false, null, 0L), null);
        VaultBackup.writeItem(manifest, 1, new Item("123_456", "a", null, null, false, null, 20L, true, null, 0L), null);
        assertThrows(IOException.class, () -> VaultBackup.readItems(manifest, Collections.emptyMap()));
    }

    @Test
    public void mediaCopyRejectsEmptyAndOversizedPayloads() throws IOException {
        byte[] bytes = {1, 2, 3, 4};
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        VaultMedia.copy(new ByteArrayInputStream(bytes), output, bytes.length);
        assertArrayEquals(bytes, output.toByteArray());
        assertThrows(IOException.class, () -> VaultMedia.copy(new ByteArrayInputStream(bytes), new ByteArrayOutputStream(), 3));
        assertThrows(IOException.class, () -> VaultMedia.copy(new ByteArrayInputStream(new byte[0]), new ByteArrayOutputStream(), 4));
    }

    private static Properties manifest(int count) {
        Properties manifest = new Properties();
        manifest.setProperty("format", "SaveInstants/1");
        manifest.setProperty("count", Integer.toString(count));
        return manifest;
    }
}
