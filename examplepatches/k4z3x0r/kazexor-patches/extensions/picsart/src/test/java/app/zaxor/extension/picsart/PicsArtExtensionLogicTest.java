// extensions/picsart/src/test/java/app/zaxor/extension/picsart/PicsArtExtensionLogicTest.java
package app.zaxor.extension.picsart;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class PicsArtExtensionLogicTest {

    @Before
    public void setUp() { PicsArtCore.clearForTests(); }

    @After
    public void tearDown() { PicsArtCore.clearForTests(); }

    @Test
    public void adAndBadgeGuardsAndJsonRoundTrip() {
        PicsArtCore.markApplied(PicsArtCore.Feature.REMOVE_ADS.featureId);
        PicsArtCore.markApplied(PicsArtCore.Feature.HIDE_TRY_PRO_BADGE.featureId);
        assertTrue(PicsArtCore.isRemoveAdsActive());
        assertTrue(PicsArtCore.isHideTryProActive());
        assertEquals(1, PicsArtCore.getHitCount(PicsArtCore.Feature.REMOVE_ADS.featureId));
        String json = PicsArtCore.exportJson();
        assertTrue(json.contains("zaxor-picsart-v1"));
        assertTrue(PicsArtCore.importJson(json));
    }
}
