package app.morphe.extension.swiftkey.mods.theme;

import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class StudioStyleContrastTest {

    @Test
    public void candidateTextColorUpdatesLegacyAndModernKeys() throws Exception {
        String raw = "{\n"
                + "  \"shade\": \"LIGHT\",\n"
                + "  \"palette\": {\n"
                + "    \"light_secondary_candidates\": -8947849,\n"
                + "    \"light_spacebar_branding\": -2105377\n"
                + "  },\n"
                + "  \"text_styles\": {\n"
                + "    \"AltStyle\": {\"color\": {\"color\": \"light_secondary_candidates\"}}\n"
                + "  },\n"
                + "  \"primary_layout\": {\n"
                + "    \"candidates\": {\n"
                + "      \"background\": {\"color\": \"FFEAEAEA\"},\n"
                + "      \"alternative\": {\"text_style\": {\"unpressed\": \"AltStyle\", \"pressed\": \"AltStyle\"}}\n"
                + "    },\n"
                + "    \"keyboard_keys\": {\n"
                + "      \"spacebar\": {\n"
                + "        \"background\": {\"unpressed\": {\"color\": \"FFFFFFFF\"}}\n"
                + "      }\n"
                + "    }\n"
                + "  }\n"
                + "}";

        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.candidateTextColor = 0xFF1A1A1A;

        String out = ThemeStudioEngine.applyTweaks(raw, cfg);
        JSONObject root = new JSONObject(out);
        assertEquals(0xFF1A1A1A, root.getJSONObject("palette").getInt("light_secondary_candidates"));
        String altId = root.getJSONObject("primary_layout").getJSONObject("candidates")
                .getJSONObject("alternative").getJSONObject("text_style").getString("unpressed");
        assertTrue(altId.startsWith("studio_cand_alternative_"));
    }

    @Test
    public void autoContrastFixesLowContrastSpacebarAndCandidates() throws Exception {
        String raw = "{\n"
                + "  \"shade\": \"LIGHT\",\n"
                + "  \"palette\": {\n"
                + "    \"light_secondary_candidates\": -5262936,\n"
                + "    \"light_spacebar_branding\": -2105377\n"
                + "  },\n"
                + "  \"text_styles\": {\n"
                + "    \"AltStyle\": {\"color\": {\"color\": \"light_secondary_candidates\"}},\n"
                + "    \"SpaceStyle\": {\"color\": {\"color\": \"light_spacebar_branding\"}}\n"
                + "  },\n"
                + "  \"primary_layout\": {\n"
                + "    \"candidates\": {\n"
                + "      \"background\": {\"color\": \"FFEAEAEA\"},\n"
                + "      \"alternative\": {\"text_style\": {\"unpressed\": \"AltStyle\", \"pressed\": \"AltStyle\"}}\n"
                + "    },\n"
                + "    \"keyboard_keys\": {\n"
                + "      \"spacebar\": {\n"
                + "        \"background\": {\"unpressed\": {\"color\": \"FFFFFFFF\"}},\n"
                + "        \"text_style\": {\"unpressed\": \"SpaceStyle\", \"pressed\": \"SpaceStyle\"}\n"
                + "      }\n"
                + "    }\n"
                + "  }\n"
                + "}";

        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.autoContrastTopAndSpace = true;

        String out = ThemeStudioEngine.applyTweaks(raw, cfg);
        JSONObject root = new JSONObject(out);
        int newSpace = root.getJSONObject("palette").getInt("light_spacebar_branding");
        int newCand = root.getJSONObject("palette").getInt("light_secondary_candidates");
        assertTrue("Spacebar contrast should be >= 4.5", StudioStyle.contrastRatio(newSpace, 0xFFFFFFFF) >= 4.5);
        assertTrue("Candidate contrast should be >= 4.5", StudioStyle.contrastRatio(newCand, 0xFFEAEAEA) >= 4.5);
    }

    @Test
    public void configRoundTripsCandidateColorAndAutoContrast() {
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.candidateTextColor = 0xFF223344;
        cfg.autoContrastTopAndSpace = true;

        ThemeStudioEngine.ThemeConfig restored = ThemeStudioEngine.configFromJson(ThemeStudioEngine.configToJson(cfg));
        assertEquals(Integer.valueOf(0xFF223344), restored.candidateTextColor);
        assertTrue(restored.autoContrastTopAndSpace);
    }
}
