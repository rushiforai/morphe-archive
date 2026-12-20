package dev.jason.gboardpatches.extension.ocr;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardOcrRuntimeTest {
    @After public void tearDown() { GboardOcrRuntime.resetForTests(); }
    @Test public void entryGateForcesOnlyTheThreeOcrFlags() {
        assertEquals(Boolean.TRUE, GboardOcrRuntime.applyFlagValue("enable_ocr", Boolean.FALSE));
        assertEquals(Boolean.TRUE, GboardOcrRuntime.applyFlagValue("config_ocr", Boolean.FALSE));
        assertEquals("*", GboardOcrRuntime.applyFlagValue("enabled_ocr_language_tags", "en")); Object untouched = new Object();
        assertSame(untouched, GboardOcrRuntime.applyFlagValue("another_flag", untouched));
    }
    @Test public void chineseBackendSelectsExactThinAndThickMetadata() {
        GboardOcrRuntime.setEngineOverrideForTests(GboardOcrEngine.CHINESE); GboardOcrRuntime.setThickAvailabilityOverrideForTests(Boolean.FALSE);
        assertEquals("taser_tflite_gocrchinese_and_latin_mbv2_aksara_layout_gcn_mobile", GboardOcrRuntime.applyConfigLabel("stock"));
        assertEquals("zh", GboardOcrRuntime.applyLanguageHint("stock"));
        assertEquals("play-services-mlkit-text-recognition-chinese", GboardOcrRuntime.applyLoggingLibrary("stock"));
        assertEquals("optional-module-text-chinese", GboardOcrRuntime.applyOptionalModuleName("stock"));
        assertEquals("com.google.android.gms.mlkit_ocr_chinese", GboardOcrRuntime.applyModuleId("stock"));
        assertFalse(GboardOcrRuntime.applyModuleAvailability(true)); GboardOcrRuntime.setThickAvailabilityOverrideForTests(Boolean.TRUE);
        assertEquals("text-recognition-chinese", GboardOcrRuntime.applyLoggingLibrary("stock"));
        assertEquals("com.google.mlkit.dynamite.text.chinese", GboardOcrRuntime.applyModuleId("stock"));
        assertTrue(GboardOcrRuntime.applyModuleAvailability(false));
    }
    @Test public void nonLatinModuleRequestIncludesLegacyAndSelectedFeatures() {
        GboardOcrRuntime.setEngineOverrideForTests(GboardOcrEngine.CHINESE);
        FakeRequest[] stock = new FakeRequest[]{
            new FakeRequest("vision.ocr")
        };
        Object result = GboardOcrRuntime.applyOptionalModuleRequest(stock); assertTrue(result instanceof FakeRequest[]);
        FakeRequest[] requests = (FakeRequest[]) result; assertEquals(3, requests.length); assertEquals("vision.ocr", requests[0].a);
        assertEquals("mlkit.ocr.common", requests[1].a); assertEquals("mlkit.ocr.chinese", requests[2].a);
    }
    @Test public void formalThickPathEmptyRequestStaysAuthoritative() {
        GboardOcrRuntime.setEngineOverrideForTests(GboardOcrEngine.CHINESE); FakeRequest[] stock = new FakeRequest[0];
        assertSame(stock, GboardOcrRuntime.applyOptionalModuleRequest(stock));
    }
    @Test public void latinModuleRequestAndPayloadPolicyRemainStockCompatible() {
        GboardOcrRuntime.setEngineOverrideForTests(GboardOcrEngine.LATIN);
        FakeRequest[] stock = new FakeRequest[]{
            new FakeRequest("vision.ocr")
        };
        assertSame(stock, GboardOcrRuntime.applyOptionalModuleRequest(stock)); GboardOcrRuntime.setEngineOverrideForTests(GboardOcrEngine.DEVANAGARI);
        GboardOcrRuntime.ThinPayloadSpec payload = GboardOcrRuntime.buildSelectedThinPayloadSpec(); assertEquals("hi", payload.languageHint);
        assertEquals(3, payload.languageOption); assertEquals("optional-module-text-devanagari", payload.optionalModule);
        assertTrue(payload.enableOptionalModule);
    }
    @Test public void moduleInstallRequestsCoverEveryBackend() {
        assertArrayEquals(new String[]{
            "vision.ocr"
        }, GboardOcrRuntime.selectedOptionalModuleNames(GboardOcrEngine.LATIN));
        assertArrayEquals(new String[]{
            "vision.ocr", "mlkit.ocr.common", "mlkit.ocr.chinese"
        }, GboardOcrRuntime.selectedOptionalModuleNames(GboardOcrEngine.CHINESE));
        assertArrayEquals(new String[]{
            "vision.ocr", "mlkit.ocr.japanese"
        }, GboardOcrRuntime.selectedOptionalModuleNames(GboardOcrEngine.JAPANESE));
        assertArrayEquals(new String[]{
            "vision.ocr", "mlkit.ocr.korean"
        }, GboardOcrRuntime.selectedOptionalModuleNames(GboardOcrEngine.KOREAN));
        assertArrayEquals(new String[]{
            "vision.ocr", "mlkit.ocr.devanagari"
        }, GboardOcrRuntime.selectedOptionalModuleNames(GboardOcrEngine.DEVANAGARI));
    }
    private static final class FakeRequest {
        private final String a;
        private FakeRequest(String name) { a = name; }
        @SuppressWarnings("unused") private FakeRequest(String name, int legacyVersion, long version, boolean fullyRolledOut) { a = name; }
    }
}
