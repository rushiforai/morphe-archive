package dev.jason.gboardpatches.extension.customtheme;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardCustomThemeOfficialImportSourceTest {
    @Test public void officialThemePlusOffersPhotoAndZipSources() throws Exception {
        String runtime = read("GboardCustomThemeOfficialImportRuntime.java");
        assertContainsAll(runtime, "interceptPlus", "Intent.ACTION_OPEN_DOCUMENT", "application/zip", "invokeStockPlus");
    }
    @Test public void activityResultReturnsCommittedFileToStockThemeBuilder() throws Exception {
        String runtime = read("GboardCustomThemeOfficialImportRuntime.java"); String importer = read("GboardCustomThemeZipImporter.java");
        assertContainsAll(runtime, "handleActivityResult", "intent_extra_key_new_theme_file_name");
        assertContainsAll(runtime, "GboardCustomThemeTargetContract.deliverImportedTheme(");
        assertTrue(importer.contains("GboardCustomThemeInstaller.importArchive"));
    }
    @Test public void innerThemeChooserUsesPatchLanguageAuthority() throws Exception {
        String importer = read("GboardCustomThemeZipImporter.java");
        assertContainsAll(importer, "GboardSettingsText.get(activity,", "R.string.gboard_patches_custom_theme_choose_import");
        assertFalse(importer.contains(".setTitle(\"Choose a theme to import\")"));
    }
    @Test public void zipImporterOwnsEveryAsyncDialogAndCompletionFailureBoundary() throws Exception {
        String importer = read("GboardCustomThemeZipImporter.java");
        String executor = methodBody(importer, "private static boolean executeSafely(", "    private static boolean postSafely(");
        String mainPost = methodBody(importer, "private static boolean postSafely(", "    private static void postFailureSafely(");
        String committed = methodBody(importer, "private static void notifyCommittedSafely(", "    private static void notifyFailureSafely(");
        String failed = methodBody(importer, "private static void notifyFailureSafely(", "    private static void invokeSafely(");
        String deletion = methodBody(importer, "private static void safeDelete(", "    private static void reportFailure(");
        assertEquals(1, occurrences(importer, "EXECUTOR.execute("));
        assertContainsAll(executor, "try {", "catch (Throwable failure)");
        assertEquals(1, occurrences(importer, "main.post("));
        assertContainsAll(mainPost, "try {", "invokeSafely(operation, callback)");
        assertContainsAll(importer, "dialog.show();", "handleSelectionSafely(", "\"cancel theme chooser\"", "\"dismiss theme chooser\"");
        assertEquals(1, occurrences(importer, ".delete();")); assertTrue(deletion.contains("catch (Throwable failure)"));
        assertContainsAll(committed, "try {", "completion.onCommitted(fileName);");
        assertContainsAll(failed, "try {", "completion.onFailure(failure);");
    }
    @Test public void customResultIsConsumedWhenTheVersionSpecificAdapterFails() throws Exception {
        String runtime = read("GboardCustomThemeOfficialImportRuntime.java");
        int handlerStart = runtime.indexOf("public static boolean handleActivityResult");
        int handlerEnd = runtime.indexOf("    private static void invokeStockPlus", handlerStart);
        String handler = runtime.substring(handlerStart, handlerEnd);
        assertContainsAll(handler, "if (requestCode != IMPORT_REQUEST_CODE) return false;", "showFailure(findActivity(fragment));");
        assertFalse(handler.contains("} catch (Throwable failure) {\n            return false;"));
        assertContainsAll(handler, "} catch (Throwable failure) {\n            // This request code belongs to the patch.", "return true;");
    }
    private static String read(String fileName) throws Exception {
        return new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/customtheme/" + fileName)), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
    private static String methodBody(String source, String startMarker, String endMarker) {
        int start = source.indexOf(startMarker); int end = source.indexOf(endMarker, start + startMarker.length());
        assertTrue("Missing method start: " + startMarker, start >= 0); assertTrue("Missing method end: " + endMarker, end > start);
        return source.substring(start, end);
    }
    private static int occurrences(String source, String value) {
        int count = 0; int index = 0;
        while ((index = source.indexOf(value, index)) >= 0) { count++; index += value.length(); }
        return count;
    }
}
