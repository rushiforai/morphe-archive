package app.morphe.extension.swiftkey.mods.theme;

import android.content.Context;
import android.graphics.Bitmap;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ThemeStudioIconRulesTest {

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        ThemeStudioRuntime.saveConfig(context, cfg);
        for (ThemeStudioRuntime.KeyIconRule rule : ThemeStudioRuntime.listKeyIconRules(context)) {
            ThemeStudioRuntime.removeKeyIconRule(context, rule.id);
        }
        ThemeStudioRuntime.setKeyIconScalePercent(context, 62);
        ThemeStudioRuntime.setTintLangKeyIcon(context, false);
    }

    private static byte[] makePngBytes(int w, int h, int color) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bmp.eraseColor(color);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
        bmp.recycle();
        return out.toByteArray();
    }

    @Test
    public void langFamilyRuleMatchesAllVariants() {
        byte[] png = makePngBytes(32, 32, 0xFF00AAFF);
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "En / Ru", png));

        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("En"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("Ru"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("EN"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("RU"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("En/Ru"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("Ru / En"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("ENG"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("RUS"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("РУС"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("АНГ"));
        assertNull(ThemeStudioRuntime.findKeyIconForLabel("123"));
        assertNull(ThemeStudioRuntime.findKeyIconForLabel(""));
    }

    @Test
    public void customLabelAndAliasRuleMatches() {
        byte[] png = makePngBytes(24, 24, 0xFFFF5500);
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "123, ?123", png));

        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("123"));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("?123"));
        assertNull(ThemeStudioRuntime.findKeyIconForLabel("ABC"));
    }

    @Test
    public void addRemoveAndScaleClampWork() {
        byte[] png = makePngBytes(40, 40, 0xFF22CC44);
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "ABC", png));
        List<ThemeStudioRuntime.KeyIconRule> rules = ThemeStudioRuntime.listKeyIconRules(context);
        assertEquals(1, rules.size());
        assertEquals("ABC", rules.get(0).label);

        assertTrue(ThemeStudioRuntime.setKeyIconScalePercent(context, 200));
        assertEquals(100, ThemeStudioRuntime.keyIconScalePercent());
        assertTrue(ThemeStudioRuntime.setKeyIconScalePercent(context, 10));
        assertEquals(40, ThemeStudioRuntime.keyIconScalePercent());
        assertTrue(ThemeStudioRuntime.setKeyIconScalePercent(context, 74));
        assertEquals(74, ThemeStudioRuntime.keyIconScalePercent());

        assertTrue(ThemeStudioRuntime.setTintLangKeyIcon(context, true));
        assertTrue(ThemeStudioRuntime.tintLangKeyIcon());

        assertTrue(ThemeStudioRuntime.removeKeyIconRule(context, rules.get(0).id));
        assertTrue(ThemeStudioRuntime.listKeyIconRules(context).isEmpty());
        assertNull(ThemeStudioRuntime.findKeyIconForLabel("ABC"));
        assertFalse(ThemeStudioRuntime.hasCustomKeyIcons());
    }

    @Test
    public void disabledStudioHidesCustomIcons() {
        byte[] png = makePngBytes(32, 32, 0xFF112233);
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "En / Ru", png));
        assertNotNull(ThemeStudioRuntime.findKeyIconForLabel("En"));

        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = false;
        ThemeStudioRuntime.saveConfig(context, cfg);

        assertNull(ThemeStudioRuntime.findKeyIconForLabel("En"));
    }
}
