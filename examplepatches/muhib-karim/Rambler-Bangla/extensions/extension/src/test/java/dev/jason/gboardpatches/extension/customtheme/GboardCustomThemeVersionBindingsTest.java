package dev.jason.gboardpatches.extension.customtheme;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardCustomThemeVersionBindingsTest {
    @Test public void generatedRuntimeBindingsMatchReviewed1853Contract() {
        assertEquals("18.5.4", GboardCustomThemeVersionBindings.TARGET_VERSION); assertEquals("khr", GboardCustomThemeVersionBindings.PLUS_CLASS);
        assertEquals("f", GboardCustomThemeVersionBindings.PLUS_METHOD); assertEquals("khu", GboardCustomThemeVersionBindings.ADAPTER_CLASS);
        assertEquals("com.google.android.apps.inputmethod.libs.theme.listing.ThemeListingFragment", GboardCustomThemeVersionBindings.RESULT_CLASS);
        assertEquals("X", GboardCustomThemeVersionBindings.RESULT_METHOD); assertEquals("a", GboardCustomThemeVersionBindings.FRAGMENT_PEER_FIELD);
        assertEquals("khl", GboardCustomThemeVersionBindings.PEER_CLASS); assertEquals("b", GboardCustomThemeVersionBindings.PEER_CONTEXT_FIELD);
        assertEquals("s", GboardCustomThemeVersionBindings.PEER_LAUNCHER_FIELD); assertEquals("i", GboardCustomThemeVersionBindings.PEER_RESULT_METHOD);
        assertEquals("srk", GboardCustomThemeVersionBindings.LAUNCHER_CLASS); assertEquals("H", GboardCustomThemeVersionBindings.LAUNCHER_METHOD);
        assertEquals("rnw", GboardCustomThemeVersionBindings.VALIDATOR_CLASS); assertEquals("h", GboardCustomThemeVersionBindings.VALIDATOR_METHOD);
    }
    @Test public void productionRuntimeKeepsObfuscatedNamesInsideGeneratedContract() throws Exception {
        Path root = Path.of("src/main/java/dev/jason/gboardpatches/extension/customtheme");
        String runtime = read(root.resolve("GboardCustomThemeOfficialImportRuntime.java"));
        String installer = read(root.resolve("GboardCustomThemeInstaller.java"));
        String adapter = read(root.resolve("GboardCustomThemeTargetContract.java"));
        assertContainsNone(runtime, "getDeclaredField(\"a\")", "getDeclaredField(\"b\")", "getDeclaredField(\"r\")", "getDeclaredMethod(\"i\"");
        assertContainsNone(runtime, "getDeclaredMethod(\"K\""); assertFalse(installer.contains("Class.forName(\"qzi\""));
        assertTrue(adapter.contains("GboardCustomThemeVersionBindings"));
    }
    private static String read(Path path) throws Exception { return new String(Files.readAllBytes(path), StandardCharsets.UTF_8); }
}
