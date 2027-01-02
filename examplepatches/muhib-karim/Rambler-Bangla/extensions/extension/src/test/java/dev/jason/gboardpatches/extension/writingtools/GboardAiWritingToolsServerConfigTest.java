package dev.jason.gboardpatches.extension.writingtools;

import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public final class GboardAiWritingToolsServerConfigTest {
    private static final String ENABLED = GboardAiWritingToolsSettings.PREF_KEY_ENABLED;
    private static final String BACKEND = GboardAiWritingToolsSettings.PREF_KEY_BACKEND_TYPE;

    @Test public void mapsAllServerHostAndModelFlags() {
        assertTrue(GboardAiWritingToolsServerConfig.isServerHostFlag("writing_helper_server_target"));
        assertTrue(GboardAiWritingToolsServerConfig.isServerHostFlag("gboard_imagen_api_host"));
        assertFalse(GboardAiWritingToolsServerConfig.isServerHostFlag("writing_helper_model_version"));
        assertTrue(GboardAiWritingToolsServerConfig.isServerModelFlag("writing_helper_model_version"));
        assertTrue(GboardAiWritingToolsServerConfig.isServerModelFlag("writing_helper_voice_input_model_version"));
        assertTrue(GboardAiWritingToolsServerConfig.isServerModelFlag("writing_helper_text_stylization_model_version"));
        assertEquals("gboardimagen-pa.googleapis.com", GboardAiWritingToolsServerConfig.overrideForFlag("writing_helper_server_target"));
        assertEquals("gboardimagen-pa.googleapis.com", GboardAiWritingToolsServerConfig.overrideForFlag("gboard_imagen_api_host"));
        assertEquals("202408051448_prod_sd_config", GboardAiWritingToolsServerConfig.overrideForFlag("writing_helper_model_version"));
        assertEquals("202408051448_prod_sd_config", GboardAiWritingToolsServerConfig.overrideForFlag("writing_helper_voice_input_model_version"));
        assertEquals("composer_stylization_base", GboardAiWritingToolsServerConfig.overrideForFlag("writing_helper_text_stylization_model_version"));
        assertNull(GboardAiWritingToolsServerConfig.overrideForFlag("unrelated_flag"));
        assertNull(GboardAiWritingToolsServerConfig.overrideForFlag(null));
    }

    @Test public void allowsHostOverrideFailsClosedOnDisabledPrivateOrMalformedPrefs() {
        assertFalse(GboardAiWritingToolsServerConfig.allowsHostOverride(null, ENABLED, BACKEND, true));

        Map<String, Object> defaults = new HashMap<>();
        assertTrue(GboardAiWritingToolsServerConfig.allowsHostOverride(defaults, ENABLED, BACKEND, true));
        assertFalse(GboardAiWritingToolsServerConfig.allowsHostOverride(defaults, ENABLED, BACKEND, false));

        Map<String, Object> valid = new HashMap<>();
        valid.put(ENABLED, Boolean.TRUE);
        valid.put(BACKEND, GboardAiWritingToolsSettings.BACKEND_GBOARD_SERVER);
        assertTrue(GboardAiWritingToolsServerConfig.allowsHostOverride(valid, ENABLED, BACKEND, false));

        Map<String, Object> disabled = new HashMap<>(valid);
        disabled.put(ENABLED, Boolean.FALSE);
        assertFalse(GboardAiWritingToolsServerConfig.allowsHostOverride(disabled, ENABLED, BACKEND, true));

        for (String nonServer : new String[]{
            GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_AICORE,
            GboardAiWritingToolsSettings.BACKEND_PRIVATE_INFERENCE_ASTREA,
            "UNKNOWN_BACKEND"
        }) {
            Map<String, Object> m = new HashMap<>(valid);
            m.put(BACKEND, nonServer);
            assertFalse(nonServer, GboardAiWritingToolsServerConfig.allowsHostOverride(m, ENABLED, BACKEND, true));
        }

        Map<String, Object> badEnabled = new HashMap<>(valid);
        badEnabled.put(ENABLED, "true");
        assertFalse(GboardAiWritingToolsServerConfig.allowsHostOverride(badEnabled, ENABLED, BACKEND, true));

        Map<String, Object> badBackend = new HashMap<>(valid);
        badBackend.put(BACKEND, Integer.valueOf(1));
        assertFalse(GboardAiWritingToolsServerConfig.allowsHostOverride(badBackend, ENABLED, BACKEND, true));
    }
}
