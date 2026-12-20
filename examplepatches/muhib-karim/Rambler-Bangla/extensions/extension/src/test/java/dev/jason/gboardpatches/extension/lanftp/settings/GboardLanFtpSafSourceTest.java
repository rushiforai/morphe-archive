package dev.jason.gboardpatches.extension.lanftp.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardLanFtpSafSourceTest {
    @Test public void settingsHostUsesPersistableOpenDocumentTreeGrant() throws Exception {
        String contract = read("src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsContract.java");
        String activity = read("src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsActivity.java");
        assertTrue(contract.contains("void openDocumentTree("));
        assertContainsAll(activity, "Intent.ACTION_OPEN_DOCUMENT_TREE", "Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION");
        assertContainsAll(activity, "takePersistableUriPermission(", "pendingDocumentTreeConsumer = null");
    }
    @Test public void safStoreRevalidatesPersistedGrantAtEveryOperationBoundary() throws Exception {
        String store = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/runtime/fs/SafLanFtpDocumentStore.java");
        assertTrue(store.contains("private void requirePersistedGrant(")); assertTrue(count(store, "requirePersistedGrant(false);") >= 3);
        assertTrue(count(store, "requirePersistedGrant(true);") >= 5);
        assertContainsAll(store, "grantFailureListener.run()", "isProviderUnavailable(", "providerFailure(");
    }
    @Test public void interactiveSafListingHasAHardEntryLimit() throws Exception {
        String store = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/runtime/fs/SafLanFtpDocumentStore.java");
        assertContainsAll(store, "MAX_DIRECTORY_ENTRIES", "Directory entry limit exceeded");
    }
    private static int count(String text, String needle) {
        int count = 0; int offset = 0;
        while ((offset = text.indexOf(needle, offset)) >= 0) { count++; offset += needle.length(); }
        return count;
    }
    private static String read(String path) throws Exception { return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8); }
}
