// extensions/netflixtv/src/test/java/app/zaxor/extension/netflixtv/NetflixTvExtensionLogicTest.java
package app.zaxor.extension.netflixtv;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class NetflixTvExtensionLogicTest {

    @Before
    public void setUp() { NetflixTvCore.clearForTests(); }

    @After
    public void tearDown() { NetflixTvCore.clearForTests(); }

    @Test
    public void jsonRoundTripAndAppliedTracking() {
        NetflixTvCore.markApplied(NetflixTvCore.Feature.MINIMIZE_TELEMETRY.featureId);
        assertTrue(NetflixTvCore.isApplied(NetflixTvCore.Feature.MINIMIZE_TELEMETRY));
        String json = NetflixTvCore.exportJson();
        assertTrue(json.contains("zaxor-netflixtv-v1"));
        assertTrue(NetflixTvCore.importJson(json));
    }
}
