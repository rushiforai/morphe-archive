package dev.cliplink.extension;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;

/** Source checks that keep the extension independent from other patches. */
public final class ClinkSettingsActivityContractTest {
    @Test
    public void actionNameUsesOurOwnPrefix() {
        Assert.assertTrue(ClinkSettingsActivity.ACTION_OPEN_SETTINGS.startsWith("dev.cliplink."));
    }

    @Test
    public void settingsScreenHasScanAndManualPairingActions() throws Exception {
        String text = new String(
                Files.readAllBytes(Paths.get("src/main/java/dev/cliplink/extension/ClinkSettingsActivity.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue(text.contains("\"Scan QR code\""));
        Assert.assertTrue(text.contains("\"Pair with pairing link\""));
        Assert.assertTrue(text.contains("ClinkQrScanActivity"));
        Assert.assertFalse(text.contains("clink://pair"));
    }

    @Test
    public void extensionUsesOnlyItsOwnDevNamespace() throws Exception {
        Pattern otherDevNamespace = Pattern.compile("\\bdev\\.(?!cliplink\\.)[A-Za-z_]");
        try (var files = Files.walk(Path.of("src/main/java"))) {
            for (Path file : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
                Assert.assertFalse(file + " refers to another dev namespace",
                        otherDevNamespace.matcher(text).find());
            }
        }
    }
}
