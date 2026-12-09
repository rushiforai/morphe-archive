// extensions/candycrushsaga/src/test/java/app/zaxor/extension/candycrushsaga/CandyCrushExtensionLogicTest.java
package app.zaxor.extension.candycrushsaga;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class CandyCrushExtensionLogicTest {

    @Before
    public void setUp() { CandyCrushCore.clearForTests(); }

    @After
    public void tearDown() { CandyCrushCore.clearForTests(); }

    @Test
    public void serverResponsesEditsPluginsPopupsAndRatingLevels() throws Exception {
        String req = "[{\"id\":1,\"method\":\"UopFeatureStatusApi.getAllPlugins\"},"
                + "{\"id\":2,\"method\":\"CandyPopupConfigApi.getPopupUpdatedConfig\"},"
                + "{\"id\":3,\"method\":\"ApplicationSettingsApi.getSettings\"}]";
        Set<String> targets = new HashSet<>();
        targets.add("UopFeatureStatusApi.getAllPlugins");
        targets.add("CandyPopupConfigApi.getPopupUpdatedConfig");
        targets.add("ApplicationSettingsApi.getSettings");
        Map<String, String> map = CandyServerResponses.methods(req, targets);
        assertEquals(3, map.size());

        String resp = "[{\"id\":1,\"result\":[{\"name\":\"ads_ool\",\"enabled\":true},{\"name\":\"rate_app\",\"enabled\":true},{\"name\":\"core_game\",\"enabled\":true}]},"
                + "{\"id\":2,\"result\":{\"configJsonString\":\"{\\\"configuration_states\\\":[{\\\"block_list\\\":{\\\"categories\\\":[]}}]}\"}},"
                + "{\"id\":3,\"result\":[{\"name\":\"ccsm.rating.levels\",\"value\":\"10,20\"}]}]";
        Set<String> disable = new HashSet<>();
        disable.add("ads_ool");
        disable.add("rate_app");
        String edited = CandyServerResponses.edit(resp, map, disable, true);
        assertTrue(edited.contains("\"name\":\"ads_ool\",\"enabled\":false"));
        assertTrue(edited.contains("\"name\":\"rate_app\",\"enabled\":false"));
        assertTrue(edited.contains("\"name\":\"core_game\",\"enabled\":true"));
        assertTrue(edited.contains("piggy_bank"));
        assertTrue(edited.contains("\"name\":\"ccsm.rating.levels\",\"value\":\"\""));
    }

    @Test
    public void nonHttpUrlConnectionPassesThroughSafely() throws Exception {
        final java.io.ByteArrayInputStream expected = new java.io.ByteArrayInputStream("ok".getBytes("UTF-8"));
        java.net.URLConnection nonHttp = new java.net.URLConnection(new java.net.URL("https://example.com")) {
            @Override public void connect() {}
            @Override public java.io.InputStream getInputStream() { return expected; }
        };
        assertSame(expected, CandyServerResponses.open(nonHttp, null));
    }

    @Test
    public void jsonExportImportRoundTrip() {
        CandyCrushCore.markApplied(CandyCrushCore.Feature.HIDE_ADS.featureId);
        assertTrue(CandyCrushCore.isHideAdsActive());
        String json = CandyCrushCore.exportJson();
        assertTrue(json.contains("zaxor-candycrush-v1"));
        assertTrue(CandyCrushCore.importJson(json));
    }
}
