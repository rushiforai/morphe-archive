/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-16
 */

package app.morphe.extension.assistant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class AssistantModelFilesTest {
    private static final String SHA_256_OF_ABC =
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

    @Rule
    public final TemporaryFolder files = new TemporaryFolder();

    @Test
    public void sameSizeTamperingDoesNotPassHashPin() throws IOException {
        File partial = files.newFile();
        Files.write(partial.toPath(), "abc".getBytes(StandardCharsets.UTF_8));
        assertTrue(AssistantModelFiles.matches(partial, 3, SHA_256_OF_ABC, () -> false));

        Files.write(partial.toPath(), "abx".getBytes(StandardCharsets.UTF_8));
        assertFalse(AssistantModelFiles.matches(partial, 3, SHA_256_OF_ABC, () -> false));
    }

    @Test
    public void installedLibraryAndModelAreBothPinnedBeforeUse() throws IOException {
        File library = files.newFile("runtime.so");
        File model = files.newFile("model.litertlm");
        var pin = new AssistantModelFiles.Pin(3, SHA_256_OF_ABC);
        byte[] original = "abc".getBytes(StandardCharsets.UTF_8);
        byte[] tampered = "abx".getBytes(StandardCharsets.UTF_8);
        Files.write(library.toPath(), original);
        Files.write(model.toPath(), original);
        assertTrue(AssistantModelFiles.matchesInstall(library, pin, model, pin, () -> false));

        Files.write(library.toPath(), tampered);
        assertFalse(AssistantModelFiles.matchesInstall(library, pin, model, pin, () -> false));

        Files.write(library.toPath(), original);
        Files.write(model.toPath(), tampered);
        assertFalse(AssistantModelFiles.matchesInstall(library, pin, model, pin, () -> false));
    }

    @Test
    public void allowedDownloadRedirectsCannotDowngradeOrReachLocalEndpoints() throws IOException {
        assertTrue(AssistantModelFiles.isDownloadSource(new URL("https://us.aws.cdn.hf.co/model")));
        assertFalse(AssistantModelFiles.isDownloadSource(new URL("http://huggingface.co/model")));
        assertFalse(AssistantModelFiles.isDownloadSource(new URL("https://huggingface.co.example.test/model")));
        assertFalse(AssistantModelFiles.isDownloadSource(new URL("https://127.0.0.1/model")));
    }

    @Test
    public void cancellationDuringHashingPreventsInstallEvenWithCorrectHash() throws IOException {
        File partial = files.newFile();
        Files.write(partial.toPath(), "abc".getBytes(StandardCharsets.UTF_8));
        AtomicInteger checks = new AtomicInteger();
        assertFalse(AssistantModelFiles.matches(partial, 3, SHA_256_OF_ABC, () -> checks.incrementAndGet() >= 2));
    }

    @Test
    public void rangeMustResumeAtTheExactOffsetAndEndAtThePinnedSize() throws IOException {
        int partial = HttpURLConnection.HTTP_PARTIAL;
        assertEquals(3, AssistantModelFiles.responseOffset(partial, "bytes 3-7/8", 3, 8));
        assertThrows(IOException.class, () -> AssistantModelFiles.responseOffset(partial, "bytes 0-7/8", 3, 8));
        assertThrows(IOException.class, () -> AssistantModelFiles.responseOffset(partial, "bytes 3-7/9", 3, 8));
        assertThrows(IOException.class, () -> AssistantModelFiles.responseOffset(partial, "bytes 0-7/8", 0, 8));
    }

    @Test
    public void aFullResponseReplacesRatherThanAppendsToAResumeFile() throws IOException {
        assertEquals(0, AssistantModelFiles.responseOffset(HttpURLConnection.HTTP_OK, null, 3, 8));
    }
}
