// extensions/twitch/src/test/java/app/zaxor/extension/twitch/TwitchExtensionLogicTest.java
package app.zaxor.extension.twitch;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class TwitchExtensionLogicTest {

    @Before
    public void setUp() { TwitchCore.clearForTests(); }

    @After
    public void tearDown() { TwitchCore.clearForTests(); }

    @Test
    public void adGuardAndJsonRoundTrip() {
        TwitchCore.markApplied(TwitchCore.Feature.BLOCK_ADS.featureId);
        assertTrue(TwitchCore.isBlockAdsActive());
        assertEquals(1, TwitchCore.getHitCount(TwitchCore.Feature.BLOCK_ADS.featureId));
        String json = TwitchCore.exportJson();
        assertTrue(json.contains("zaxor-twitch-v1"));
        assertTrue(TwitchCore.importJson(json));
        assertFalse(TwitchCore.importJson("{\"schema\":\"wrong\"}"));
    }
}
