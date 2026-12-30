package app.morphe.extension.newx.updates;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class ApkInstallerHelperTest {
    @Rule
    public final TemporaryFolder tempFolder = new TemporaryFolder();

    @Test
    public void verifyFileSha256PassesOnMatchAndDeletesOnMismatch() throws Exception {
        byte[] payload = "x-enhanced-apk-payload-v3.8.0".getBytes(StandardCharsets.UTF_8);
        String expectedHex = ApkInstallerHelper.toHex(
                MessageDigest.getInstance("SHA-256").digest(payload)
        );

        File goodFile = tempFolder.newFile("good.apk");
        try (FileOutputStream out = new FileOutputStream(goodFile)) {
            out.write(payload);
        }
        assertTrue(ApkInstallerHelper.verifyFileSha256AndDeleteOnMismatch(goodFile, expectedHex));
        assertTrue(goodFile.exists());

        File tamperedFile = tempFolder.newFile("tampered.apk");
        try (FileOutputStream out = new FileOutputStream(tamperedFile)) {
            out.write("tampered-bytes".getBytes(StandardCharsets.UTF_8));
        }
        assertFalse(ApkInstallerHelper.verifyFileSha256AndDeleteOnMismatch(tamperedFile, expectedHex));
        assertFalse(tamperedFile.exists());
    }

    @Test
    public void validateHttpsRedirectAllowsHttpsAndBlocksDowngrade() throws Exception {
        URL base = new URL("https://updates.example.com/update.json");

        URL absoluteHttps = ApkInstallerHelper.validateHttpsRedirect(
                base,
                "https://cdn.example.com/releases/v3.8.0/app.apk"
        );
        assertEquals("https://cdn.example.com/releases/v3.8.0/app.apk", absoluteHttps.toString());

        URL relativeHttps = ApkInstallerHelper.validateHttpsRedirect(base, "/v2/update.json");
        assertEquals("https://updates.example.com/v2/update.json", relativeHttps.toString());

        assertThrows(
                IOException.class,
                () -> ApkInstallerHelper.validateHttpsRedirect(base, "http://insecure.example.com/app.apk")
        );
        assertThrows(
                IOException.class,
                () -> ApkInstallerHelper.validateHttpsRedirect(base, "   ")
        );
    }
}
