// extensions/duolingo/src/test/java/app/zaxor/extension/duolingo/DuolingoExtensionLogicTest.java
package app.zaxor.extension.duolingo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class DuolingoExtensionLogicTest {

    @Before
    public void setUp() { DuolingoCore.clearForTests(); }

    @After
    public void tearDown() { DuolingoCore.clearForTests(); }

    @Test
    public void trackingFlagAndJsonRoundTrip() {
        DuolingoCore.markApplied(DuolingoCore.Feature.DISABLE_TRACKING.featureId);
        assertTrue(DuolingoCore.isDisableTrackingActive());
        assertEquals(1, DuolingoCore.getHitCount(DuolingoCore.Feature.DISABLE_TRACKING.featureId));
        String json = DuolingoCore.exportJson();
        assertTrue(json.contains("zaxor-duolingo-v1"));
        assertTrue(DuolingoCore.importJson(json));
    }
}
