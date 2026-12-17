/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-16
 */

package app.morphe.extension.assistant;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.function.BooleanSupplier;

/** Validates a download before any bytes can become an installed model or native library. */
final class AssistantModelFiles {
    static final int BUFFER_SIZE = 256 * 1024;

    record Pin(long size, String sha256) {
    }

    private AssistantModelFiles() {
    }

    static boolean matchesInstall(File library, Pin libraryPin, File model, Pin modelPin, BooleanSupplier cancelled)
            throws IOException {
        return matches(library, libraryPin.size(), libraryPin.sha256(), cancelled)
                && matches(model, modelPin.size(), modelPin.sha256(), cancelled);
    }

    static boolean isDownloadSource(URL url) {
        if (!"https".equals(url.getProtocol())) {
            return false;
        }
        String host = url.getHost().toLowerCase(Locale.ROOT);
        return "dl.google.com".equals(host) || "huggingface.co".equals(host)
                || host.endsWith(".huggingface.co") || host.endsWith(".hf.co");
    }

    /** @return The offset at which to write the response, or zero when the server ignored Range. */
    static long responseOffset(int response, String contentRange, long offset, long expectedSize) throws IOException {
        if (response == HttpURLConnection.HTTP_OK) {
            return 0;
        }
        if (response == HttpURLConnection.HTTP_PARTIAL && offset > 0) {
            String expected = "bytes " + offset + "-" + (expectedSize - 1) + "/" + expectedSize;
            if (expected.equals(contentRange)) {
                return offset;
            }
        }
        throw new IOException("Unexpected model response: HTTP " + response + ", range " + contentRange);
    }

    static boolean matches(File file, long expectedSize, String expectedSha256, BooleanSupplier cancelled)
            throws IOException {
        if (!file.isFile() || file.length() != expectedSize || cancelled.getAsBoolean()) {
            return false;
        }

        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException ex) {
            throw new AssertionError(ex); // SHA-256 is mandatory on Java and Android.
        }
        try (FileInputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = input.read(buffer)) != -1) {
                if (cancelled.getAsBoolean()) {
                    return false;
                }
                digest.update(buffer, 0, read);
            }
        }

        byte[] hash = digest.digest();
        if (expectedSha256.length() != hash.length * 2 || cancelled.getAsBoolean()) {
            return false;
        }
        for (int i = 0; i < hash.length; i++) {
            int value = hash[i] & 0xff;
            if (Character.digit(expectedSha256.charAt(i * 2), 16) != (value >>> 4)
                    || Character.digit(expectedSha256.charAt(i * 2 + 1), 16) != (value & 0xf)) {
                return false;
            }
        }
        return true;
    }
}
