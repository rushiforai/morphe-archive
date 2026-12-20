package dev.jason.gboardpatches.extension.backuprestore.flagstore;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import dev.jason.gboardpatches.extension.settings.GboardSettingsTextFiles;
import static org.junit.Assert.*;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
public final class GboardFlagStoreSettingsFeatureTest {
    @Test public void importsAreNotRestrictedByTheObservedFileCombination() throws Exception {
        String feature = source("src/main/java/dev/jason/gboardpatches/extension/" + "backuprestore/flagstore/GboardFlagStoreSettingsFeature.java");
        String manager = source("src/main/java/dev/jason/gboardpatches/extension/" + "backuprestore/flagstore/GboardFlagStoreManager.java");
        assertContainsNone(feature, "isCompatible(", "gboard_flag_store_replacement_backend_mismatch");
        assertFalse(manager.contains("validateBackendCompatibility"));
    }
    @Test public void mixedFormatCopyExplainsAmbiguityAndAllFileTimesAreShown() throws Exception {
        String strings = GboardSettingsTextFiles.englishAndTraditionalChinese();
        String feature = source("src/main/java/dev/jason/gboardpatches/extension/" + "backuprestore/flagstore/GboardFlagStoreSettingsFeature.java");
        assertContainsAll(strings, "cannot be determined which format Gboard will ultimately read", "無法確認 Gboard 最後會讀取哪一種格式");
        assertContainsAll(feature, "getProtoStoreLastModified()", "getLegacyOverrideLastModified()", "getLegacyValueLastModified()");
    }
    private static String source(String path) throws Exception {
        return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
