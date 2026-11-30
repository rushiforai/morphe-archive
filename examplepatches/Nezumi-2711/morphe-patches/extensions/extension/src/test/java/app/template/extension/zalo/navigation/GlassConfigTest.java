package app.template.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.template.extension.zalo.navigation.LiquidGlassNav.GlassConfig;

public class GlassConfigTest {
    @Test
    public void defaultsReproduceTheShippedLook() {
        GlassConfig config = GlassConfig.defaults();
        assertEquals(2, config.blurDp);
        assertEquals(14, config.refractDp);
        assertEquals(0x48, config.tintAlpha(true));
        assertEquals(0x60, config.tintAlpha(false));
        assertEquals(0.22f, config.dispersionValue(), 0f);
        assertTrue(config.drop && config.drag && config.press);
        assertEquals(GlassConfig.PRESET_BALANCED, config.preset());
    }

    @Test
    public void tintPercentMapsToRoundedAlpha() {
        GlassConfig config = GlassConfig.defaults();
        config.tintLight = 65;
        config.tintDark = 0;
        assertEquals(166, config.tintAlpha(false));
        assertEquals(0, config.tintAlpha(true));
        config.tintDark = 80;
        assertEquals(204, config.tintAlpha(true));
    }

    @Test
    public void presetsMatchOnlyOnAllLookValues() {
        GlassConfig config = GlassConfig.defaults();
        config.applyPreset(GlassConfig.PRESET_FROSTED);
        assertEquals(GlassConfig.PRESET_FROSTED, config.preset());
        config.drop = false;
        assertEquals("switches are not part of a style", GlassConfig.PRESET_FROSTED, config.preset());
        config.dispersion = 16;
        assertEquals(-1, config.preset());
        config.applyPreset(GlassConfig.PRESET_CLEAR);
        assertEquals(GlassConfig.PRESET_CLEAR, config.preset());
        assertEquals(0.3f, config.dispersionValue(), 1e-6f);
    }
}
