// extensions/camscanner/src/test/java/app/zaxor/extension/camscanner/CamScannerExtensionLogicTest.java
package app.zaxor.extension.camscanner;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class CamScannerExtensionLogicTest {

    @Before
    public void setUp() { CamScannerCore.clearForTests(); }

    @After
    public void tearDown() { CamScannerCore.clearForTests(); }

    @Test
    public void adsTelemetryGuardsAndJsonRoundTrip() {
        CamScannerCore.markApplied(CamScannerCore.Feature.DISABLE_ADS.featureId);
        CamScannerCore.markApplied(CamScannerCore.Feature.DISABLE_TELEMETRY.featureId);
        assertTrue(CamScannerCore.isDisableAdsActive());
        assertTrue(CamScannerCore.isDisableTelemetryActive());
        assertEquals(1, CamScannerCore.getHitCount(CamScannerCore.Feature.DISABLE_ADS.featureId));
        String json = CamScannerCore.exportJson();
        assertTrue(json.contains("zaxor-camscanner-v1"));
        assertTrue(CamScannerCore.importJson(json));
    }
}
