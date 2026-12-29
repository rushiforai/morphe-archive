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

    @Test
    public void opaqueImagesAutoFillAndNeverTintWhiteWhileTransparentPngsTint() {
        // Opaque photo-like bitmap (no transparent pixels)
        byte[] opaquePng = makePngBytes(64, 48, 0xFF336699);
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "Й", opaquePng));

        // Transparent glyph PNG (transparent background with a solid center square)
        Bitmap glyph = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888);
        glyph.eraseColor(0x00000000);
        for (int y = 16; y < 48; y++) {
            for (int x = 16; x < 48; x++) {
                glyph.setPixel(x, y, 0xFF000000);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        glyph.compress(Bitmap.CompressFormat.PNG, 100, out);
        glyph.recycle();
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "Ц", out.toByteArray()));

        assertTrue(ThemeStudioRuntime.setTintLangKeyIcon(context, true));

        ThemeStudioRuntime.KeyIconRule photoRule = ThemeStudioRuntime.findKeyIconRuleForLabel("Й");
        assertNotNull(photoRule);
        assertFalse(photoRule.hasAlpha);
        assertTrue(photoRule.fillKey);
        assertFalse(ThemeStudioRuntime.shouldTintIconRule(photoRule));

        ThemeStudioRuntime.KeyIconRule iconRule = ThemeStudioRuntime.findKeyIconRuleForLabel("Ц");
        assertNotNull(iconRule);
        assertTrue(iconRule.hasAlpha);
        assertFalse(iconRule.fillKey);
        assertTrue(ThemeStudioRuntime.shouldTintIconRule(iconRule));

        // Switching transparent icon to Fill-key disables tint; switching photo to Icon mode still keeps it untinted.
        assertTrue(ThemeStudioRuntime.setKeyIconFillKey(context, iconRule.id, true));
        ThemeStudioRuntime.KeyIconRule iconFilled = ThemeStudioRuntime.findKeyIconRuleForLabel("Ц");
        assertTrue(iconFilled.fillKey);
        assertFalse(ThemeStudioRuntime.shouldTintIconRule(iconFilled));

        assertTrue(ThemeStudioRuntime.setKeyIconFillKey(context, photoRule.id, false));
        ThemeStudioRuntime.KeyIconRule photoAsIcon = ThemeStudioRuntime.findKeyIconRuleForLabel("Й");
        assertFalse(photoAsIcon.fillKey);
        assertFalse(photoAsIcon.keepLabel);
        assertFalse(ThemeStudioRuntime.shouldTintIconRule(photoAsIcon));
    }

    @Test
    public void bgTextModeAndAutoContrastChooseReadableLabelColors() {
        byte[] darkPhoto = makePngBytes(64, 64, 0xFF1A2233);
        byte[] lightPhoto = makePngBytes(64, 64, 0xFFF2E9D8);
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "Й", darkPhoto));
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "Ц", lightPhoto));
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "SwiftKey", darkPhoto));

        ThemeStudioRuntime.KeyIconRule darkRule = ThemeStudioRuntime.findKeyIconRuleForLabel("Й");
        assertNotNull(darkRule);
        assertEquals(ThemeStudioRuntime.ICON_MODE_BG_TEXT, darkRule.displayMode());
        assertTrue(darkRule.fillKey);
        assertTrue(darkRule.keepLabel);
        assertTrue(darkRule.darkImage);
        assertEquals(Integer.valueOf(0xFFFFFFFF), ThemeStudioRuntime.resolveRuleLabelColor(darkRule));

        ThemeStudioRuntime.KeyIconRule lightRule = ThemeStudioRuntime.findKeyIconRuleForLabel("Ц");
        assertNotNull(lightRule);
        assertEquals(ThemeStudioRuntime.ICON_MODE_BG_TEXT, lightRule.displayMode());
        assertTrue(lightRule.fillKey);
        assertTrue(lightRule.keepLabel);
        assertFalse(lightRule.darkImage);
        assertEquals(Integer.valueOf(0xFF141414), ThemeStudioRuntime.resolveRuleLabelColor(lightRule));

        // Spacebar opaque photo defaults to Fill (no "SwiftKey" text stamped over banner), but can switch to Bg + text.
        ThemeStudioRuntime.KeyIconRule spaceRule = ThemeStudioRuntime.findKeyIconRuleForLabel("SwiftKey");
        assertNotNull(spaceRule);
        assertEquals(ThemeStudioRuntime.ICON_MODE_FILL, spaceRule.displayMode());
        assertFalse(spaceRule.keepLabel);
        assertTrue(ThemeStudioRuntime.setKeyIconMode(context, spaceRule.id, ThemeStudioRuntime.ICON_MODE_BG_TEXT));
        spaceRule = ThemeStudioRuntime.findKeyIconRuleForLabel("SwiftKey");
        assertEquals(ThemeStudioRuntime.ICON_MODE_BG_TEXT, spaceRule.displayMode());
        assertTrue(spaceRule.keepLabel);

        // Manual label color overrides (White, Black, Theme, Auto)
        assertTrue(ThemeStudioRuntime.setKeyIconLabelColorMode(context, lightRule.id, ThemeStudioRuntime.LABEL_COLOR_WHITE));
        assertEquals(Integer.valueOf(0xFFFFFFFF),
                ThemeStudioRuntime.resolveRuleLabelColor(ThemeStudioRuntime.findKeyIconRuleForLabel("Ц")));
        assertTrue(ThemeStudioRuntime.setKeyIconLabelColorMode(context, darkRule.id, ThemeStudioRuntime.LABEL_COLOR_BLACK));
        assertEquals(Integer.valueOf(0xFF141414),
                ThemeStudioRuntime.resolveRuleLabelColor(ThemeStudioRuntime.findKeyIconRuleForLabel("Й")));
        assertTrue(ThemeStudioRuntime.setKeyIconLabelColorMode(context, darkRule.id, ThemeStudioRuntime.LABEL_COLOR_THEME));
        assertNull(ThemeStudioRuntime.resolveRuleLabelColor(ThemeStudioRuntime.findKeyIconRuleForLabel("Й")));

        // Persistence across reloadFromDisk
        ThemeStudioRuntime.reloadFromDisk(context);
        ThemeStudioRuntime.KeyIconRule reloadedDark = ThemeStudioRuntime.findKeyIconRuleForLabel("Й");
        ThemeStudioRuntime.KeyIconRule reloadedLight = ThemeStudioRuntime.findKeyIconRuleForLabel("Ц");
        assertNotNull(reloadedDark);
        assertNotNull(reloadedLight);
        assertTrue(reloadedDark.keepLabel);
        assertEquals(ThemeStudioRuntime.LABEL_COLOR_THEME, reloadedDark.labelColorMode);
        assertTrue(reloadedLight.keepLabel);
        assertEquals(ThemeStudioRuntime.LABEL_COLOR_WHITE, reloadedLight.labelColorMode);
    }

    @Test
    public void batchTargetsCreateSingleRuleOverrideConflictsAndCanClear() {
        byte[] oldImg = makePngBytes(64, 64, 0xFF111111);
        byte[] batchImg = makePngBytes(64, 64, 0xFFF4F0E0);
        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "ц", oldImg));
        assertNotNull(ThemeStudioRuntime.findKeyIconRuleForLabel("ц"));

        java.util.List<String> group = java.util.Arrays.asList("й", "ц", "у", "к", "1", "sym:2", "-");
        assertTrue(ThemeStudioRuntime.addKeyIconRuleForTargets(context, group, batchImg));

        // Old conflicting single-key rule for 'ц' was cleanly replaced, leaving 1 compact batch rule.
        List<ThemeStudioRuntime.KeyIconRule> rules = ThemeStudioRuntime.listKeyIconRules(context);
        assertEquals(1, rules.size());
        ThemeStudioRuntime.KeyIconRule batch = rules.get(0);
        assertEquals(7, batch.matchKeys.length);
        assertFalse(batch.darkImage);
        assertTrue(batch.fillKey);
        assertTrue(batch.keepLabel);

        for (String key : new String[]{"й", "ц", "у", "к", "1", "2", "-"}) {
            ThemeStudioRuntime.KeyIconRule hit = ThemeStudioRuntime.findKeyIconRuleForLabel(key);
            assertNotNull("Expected match for " + key, hit);
            assertEquals(batch.id, hit.id);
        }

        // Clearing subset strips only those keys and keeps the rest.
        assertTrue(ThemeStudioRuntime.removeKeyIconRulesForTargets(context, java.util.Arrays.asList("ц", "у")));
        assertNull(ThemeStudioRuntime.findKeyIconRuleForLabel("ц"));
        assertNull(ThemeStudioRuntime.findKeyIconRuleForLabel("у"));
        assertNotNull(ThemeStudioRuntime.findKeyIconRuleForLabel("й"));
        assertNotNull(ThemeStudioRuntime.findKeyIconRuleForLabel("к"));

        // Persist and reload keeps explicit key list intact.
        ThemeStudioRuntime.reloadFromDisk(context);
        assertNull(ThemeStudioRuntime.findKeyIconRuleForLabel("ц"));
        assertNotNull(ThemeStudioRuntime.findKeyIconRuleForLabel("й"));
        assertNotNull(ThemeStudioRuntime.findKeyIconRuleForLabel("-"));
    }

    @Test
    public void perIconTintColorPersistsOverridesAutoTintAndClearsToDefault() {
        byte[] png = makePngBytes(32, 32, 0x00000000);
        // Add a transparent icon with a single visible pixel so hasAlpha is true.
        Bitmap bmp = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
        bmp.setPixel(16, 16, 0xFFFFFFFF);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
        bmp.recycle();

        assertTrue(ThemeStudioRuntime.addKeyIconRule(context, "En / Ru", out.toByteArray(), false));
        ThemeStudioRuntime.KeyIconRule rule = ThemeStudioRuntime.findSavedKeyIconRule("En");
        assertNotNull(rule);
        assertNull(rule.tintColor);
        // Auto tint off -> null; auto tint on -> fallback color.
        assertNull(ThemeStudioRuntime.resolveIconTintColor(rule, 0xFF7B6CA8));
        assertTrue(ThemeStudioRuntime.setTintLangKeyIcon(context, true));
        assertEquals(Integer.valueOf(0xFF7B6CA8), ThemeStudioRuntime.resolveIconTintColor(rule, 0xFF7B6CA8));

        // Explicit tint overrides fallback and survives reload from disk.
        int violet = 0xFF8B72CF;
        assertTrue(ThemeStudioRuntime.setKeyIconTintColor(context, rule.id, violet));
        ThemeStudioRuntime.reloadFromDisk(context);
        ThemeStudioRuntime.KeyIconRule reloaded = ThemeStudioRuntime.findSavedKeyIconRule("En");
        assertNotNull(reloaded);
        assertEquals(Integer.valueOf(violet), reloaded.tintColor);
        assertEquals(Integer.valueOf(violet), ThemeStudioRuntime.resolveIconTintColor(reloaded, 0xFF000000));

        // Mode toggle preserves tintColor.
        assertTrue(ThemeStudioRuntime.setKeyIconMode(context, reloaded.id, ThemeStudioRuntime.ICON_MODE_FILL));
        assertNull(ThemeStudioRuntime.resolveIconTintColor(ThemeStudioRuntime.findSavedKeyIconRule("En"), 0xFF000000));
        assertTrue(ThemeStudioRuntime.setKeyIconMode(context, reloaded.id, ThemeStudioRuntime.ICON_MODE_ICON));
        assertEquals(Integer.valueOf(violet), ThemeStudioRuntime.findSavedKeyIconRule("En").tintColor);

        // Clearing tintColor returns to default fallback.
        assertTrue(ThemeStudioRuntime.setKeyIconTintColor(context, reloaded.id, null));
        ThemeStudioRuntime.reloadFromDisk(context);
        ThemeStudioRuntime.KeyIconRule cleared = ThemeStudioRuntime.findSavedKeyIconRule("En");
        assertNull(cleared.tintColor);
        assertEquals(Integer.valueOf(0xFF123456), ThemeStudioRuntime.resolveIconTintColor(cleared, 0xFF123456));
    }
}
