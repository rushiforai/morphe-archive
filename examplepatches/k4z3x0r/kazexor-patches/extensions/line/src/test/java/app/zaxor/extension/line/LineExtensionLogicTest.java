// extensions/line/src/test/java/app/zaxor/extension/line/LineExtensionLogicTest.java
package app.zaxor.extension.line;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class LineExtensionLogicTest {

    @Before
    public void setUp() { LineCore.clearForTests(); }

    @After
    public void tearDown() { LineCore.clearForTests(); }

    @Test
    public void badgeOverrideAndJsonRoundTrip() {
        LineCore.markApplied(LineCore.Feature.HIDE_NEW_BADGES.featureId);
        assertFalse(LineCore.overrideNewBadgeVisible(true));
        String json = LineCore.exportJson();
        assertTrue(json.contains("zaxor-line-v1"));
        assertTrue(LineCore.importJson(json));
        assertFalse(LineCore.importJson("{\"schema\":\"invalid\"}"));
    }
}
