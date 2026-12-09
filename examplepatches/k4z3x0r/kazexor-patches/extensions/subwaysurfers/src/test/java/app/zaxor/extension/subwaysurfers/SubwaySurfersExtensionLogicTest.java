// extensions/subwaysurfers/src/test/java/app/zaxor/extension/subwaysurfers/SubwaySurfersExtensionLogicTest.java
package app.zaxor.extension.subwaysurfers;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class SubwaySurfersExtensionLogicTest {

    @Before
    public void setUp() { SubwaySurfersCore.clearForTests(); }

    @After
    public void tearDown() { SubwaySurfersCore.clearForTests(); }

    @Test
    public void featureActivationAndJsonRoundTrip() {
        SubwaySurfersCore.markApplied(SubwaySurfersCore.Feature.REMOVE_ADS.featureId);
        SubwaySurfersCore.markApplied(SubwaySurfersCore.Feature.DISABLE_TRACKING.featureId);
        assertTrue(SubwaySurfersCore.isRemoveAdsActive());
        assertTrue(SubwaySurfersCore.isDisableTrackingActive());
        assertEquals(1, SubwaySurfersCore.getHitCount(SubwaySurfersCore.Feature.REMOVE_ADS.featureId));

        String json = SubwaySurfersCore.exportJson();
        assertTrue(json.contains("zaxor-subwaysurfers-v1"));
        assertTrue(SubwaySurfersCore.importJson(json));
    }
}
