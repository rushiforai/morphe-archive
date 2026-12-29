package app.morphe.extension.swiftkey.mods.theme;

import android.content.Context;
import android.os.Looper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ThemeStudioPersistenceTest {

    private static final class FakeNativeThemeManager implements ThemeStudioRuntime.NativeThemePreview {
        final List<String> previewed = new ArrayList<>();
        final List<String> selected = new ArrayList<>();

        @Override
        public void patch_previewTheme(String id) {
            previewed.add(id);
            ThemeStudioRuntime.rememberNativeTheme(this, id);
        }

        @Override
        public void patch_selectTheme(String id) {
            selected.add(id);
            ThemeStudioRuntime.rememberNativeTheme(this, id);
        }
    }

    @Test
    public void galleryThemeEditsSurviveSaveAndReopenWithNativeThemeActive() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);
        File root = ThemeStudioRuntime.getStudioDir(context);

        FakeNativeThemeManager manager = new FakeNativeThemeManager();
        ThemeStudioRuntime.rememberNativeTheme(manager, "light_dark_theme");

        String styleJson = "{\"palette\":{\"main_text\":-1},\"name\":\"Custom Gallery Theme\"}";
        ThemeGallery gallery = new ThemeGallery(root);
        gallery.add("Custom Gallery Theme", styleJson, Collections.emptyMap(), null, null);
        ThemeStudioRuntime.reloadFromDisk(context);

        // Opening Theme Studio must keep the active gallery theme instead of switching to light_dark_theme.
        ThemeStudioRuntime.selectActiveThemeOnOpen(context);
        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = true;
        cfg.fontScalePercent = 114;
        cfg.labelSizes.put("6", 120);
        cfg.labelOffsetsY.put("6", -7);
        cfg.boundLayoutPreset = "kirhe_tufi_arr";
        assertTrue(ThemeStudioRuntime.saveConfig(context, cfg));

        assertEquals(1.20f, ThemeStudioRuntime.labelScale("6"), 0.001f);
        assertEquals(-0.07f, ThemeStudioRuntime.labelOffsetY("6"), 0.001f);
        assertEquals("kirhe_tufi_arr", ThemeStudioRuntime.getActiveBoundLayoutPreset());

        // Reloading from disk and reopening Theme Studio must preserve every saved value.
        ThemeStudioRuntime.reloadFromDisk(context);
        ThemeStudioRuntime.selectActiveThemeOnOpen(context);
        ThemeStudioEngine.ThemeConfig reloaded = ThemeStudioRuntime.loadConfig(context);
        assertTrue(reloaded.enabled);
        assertEquals(114, reloaded.fontScalePercent);
        assertEquals(1.20f, reloaded.labelScale("6"), 0.001f);
        assertEquals(-7, reloaded.labelOffsetY("6"));
        assertEquals("kirhe_tufi_arr", reloaded.boundLayoutPreset);
        assertEquals(1.20f, ThemeStudioRuntime.labelScale("6"), 0.001f);
        assertEquals("kirhe_tufi_arr", ThemeStudioRuntime.getActiveBoundLayoutPreset());
    }

    @Test
    public void builtInThemePreviewCommitPersistsSelectionAndEdits() {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);

        FakeNativeThemeManager manager = new FakeNativeThemeManager();
        ThemeStudioRuntime.rememberNativeTheme(manager, "light_dark_theme");

        ThemeStudioRuntime.ThemeSlot slot = new ThemeStudioRuntime.ThemeSlot(
                "tufi_grey_fioled", "Tufi Grey Fioled", "tufi_grey_fioled", false, false);
        ThemeStudioRuntime.selectTheme(context, slot.id);
        ThemeStudioRuntime.tryOnTheme(slot);

        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = true;
        cfg.labelSizes.put("6", 120);
        cfg.labelOffsetsY.put("6", -7);
        cfg.boundLayoutPreset = "kirhe_tufi_arr";

        ThemeStudioRuntime.commitThemePreview();
        assertTrue(ThemeStudioRuntime.saveConfig(context, cfg));
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertTrue("Expected commitThemePreview to persist selection via patch_selectTheme",
                manager.selected.contains("tufi_grey_fioled"));
        assertEquals(1.20f, ThemeStudioRuntime.labelScale("6"), 0.001f);
        assertEquals(-0.07f, ThemeStudioRuntime.labelOffsetY("6"), 0.001f);
        assertEquals("kirhe_tufi_arr", ThemeStudioRuntime.getActiveBoundLayoutPreset());
    }

    @Test
    public void selectingBuiltInThemeLeavesGallerySoSavesGoToBuiltInProfile() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);
        File root = ThemeStudioRuntime.getStudioDir(context);

        String styleJson = "{\"palette\":{},\"name\":\"Gallery One\"}";
        ThemeGallery gallery = new ThemeGallery(root);
        gallery.add("Gallery One", styleJson, Collections.emptyMap(), null, null);
        String gid = gallery.active();
        ThemeStudioRuntime.reloadFromDisk(context);

        ThemeStudioRuntime.selectTheme(context, "tufi_grey_fioled");
        assertFalse(ThemeStudioRuntime.hasCustomStyle(context));

        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = true;
        cfg.labelSizes.put("1", 124);
        assertTrue(ThemeStudioRuntime.saveConfig(context, cfg));

        // Verify built-in theme profile has the edit, and gallery slot was not overwritten with it.
        assertTrue(ThemeStudioRuntime.hasThemeOverride(context, "tufi_grey_fioled"));
        File galleryCfg = new File(gallery.dir(gid), "gallery-config.json");
        ThemeStudioEngine.ThemeConfig savedGallery = ThemeStudioEngine.configFromJson(
                ThemeStudioRuntime.readTextFile(galleryCfg));
        assertEquals(1.0f, savedGallery.labelScale("1"), 0.001f);
    }

    @Test
    public void perKeyHintOverridesPersistAndApplyToRuntime() {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);

        ThemeStudioRuntime.selectTheme(context, "tufi_grey_fioled");
        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = true;
        cfg.hintSizes.put("1", 160);
        cfg.hintOffsetsX.put("1", -6);
        cfg.hintOffsetsY.put("1", 8);
        assertTrue(ThemeStudioRuntime.saveConfig(context, cfg));

        assertTrue(ThemeStudioRuntime.hasLabelOverrides());
        assertEquals(1.60f, ThemeStudioRuntime.hintScale("1"), 0.001f);
        assertEquals(-0.06f, ThemeStudioRuntime.hintOffsetX("1"), 0.001f);
        assertEquals(0.08f, ThemeStudioRuntime.hintOffsetY("1"), 0.001f);
        assertEquals(1.0f, ThemeStudioRuntime.hintScale("2"), 0.001f);

        ThemeStudioRuntime.reloadFromDisk(context);
        ThemeStudioEngine.ThemeConfig reloaded = ThemeStudioRuntime.loadConfig(context);
        assertEquals(1.60f, reloaded.hintScale("1"), 0.001f);
        assertEquals(-6, reloaded.hintOffsetX("1"));
        assertEquals(8, reloaded.hintOffsetY("1"));

        reloaded.resetSecondary();
        assertTrue(reloaded.hintSizes.isEmpty());
        assertTrue(reloaded.hintOffsetsX.isEmpty());
        assertTrue(reloaded.hintOffsetsY.isEmpty());
    }

    @Test
    public void seamlessPreservesNinePatchTexturesUnlessForceFlatEnabled() throws Exception {
        String raw = "{"
                + "\"palette\":{\"dark_background_color\":-14671840},"
                + "\"assets\":{\"tufi_key\":{\"resolutions\":{\"xhdpi\":\"key.9.png\"},\"fallback_color\":{\"color\":\"dark_background_color\"}}},"
                + "\"primary_layout\":{\"keyboard_keys\":{\"base\":{\"background\":{\"unpressed\":{\"asset\":\"tufi_key\"}}}}}"
                + "}";
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.seamless = ThemeStudioEngine.ON;
        cfg.forceFlatColors = false;

        String out = ThemeStudioEngine.applyTweaks(raw, cfg);
        assertTrue("Expected textured .9.png key asset to be preserved under seamless",
                out.contains("\"tufi_key\""));
        assertTrue("Expected seamless flag to be written on base key",
                out.contains("\"seamless\":true"));
    }

    @Test
    public void effectOnlyQuickStartPresetPreservesActiveThemeAndBoundLayout() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);
        File root = ThemeStudioRuntime.getStudioDir(context);

        String styleJson = "{\"palette\":{\"main_text\":-1},\"name\":\"User Gallery Theme\"}";
        ThemeGallery gallery = new ThemeGallery(root);
        gallery.add("User Gallery Theme", styleJson, Collections.emptyMap(), null, null);
        ThemeStudioRuntime.reloadFromDisk(context);

        ThemeStudioRuntime.selectActiveThemeOnOpen(context);
        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = true;
        cfg.boundLayoutPreset = "kirhe_tufi_arr";
        assertTrue(ThemeStudioRuntime.saveConfig(context, cfg));

        // Applying an effect-only preset (Liquid Glass / Full FX / Minimal) must keep theme and layout.
        assertTrue(ThemeStudioRuntime.applyQuickStartPreset(context, null, null, true));
        assertTrue(ThemeStudioRuntime.hasCustomStyle(context));
        assertEquals("kirhe_tufi_arr", ThemeStudioRuntime.getActiveBoundLayoutPreset());
        assertTrue(ThemeStudioRuntime.loadConfig(context).autoContrastTopAndSpace);

        // Seamless border color persists and exposes to runtime only when seamless is ON.
        ThemeStudioEngine.ThemeConfig sc = ThemeStudioRuntime.loadConfig(context);
        sc.seamless = ThemeStudioEngine.ON;
        sc.seamlessBorderColor = 0x88A855F7;
        assertTrue(ThemeStudioRuntime.saveConfig(context, sc));
        assertEquals(Integer.valueOf(0x88A855F7), ThemeStudioRuntime.seamlessBorderColor());
    }

    @Test
    public void importGalleryThemeCreatesGallerySlotWithoutOverwritingLegacyRoot() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);
        File root = ThemeStudioRuntime.getStudioDir(context);

        String skinXml = "<skin name=\"Neon Skin\"><background><color>#101218</color></background>"
                + "<key-text><color>#FFFFFF</color></key-text></skin>";
        MyKeyboardSkinConverter.ConversionResult conv = MyKeyboardSkinConverter.convert(
                skinXml, Collections.emptyMap(), MyKeyboardSkinConverter.ImageProcessor.PASSTHROUGH);
        assertTrue(conv != null && ThemeStudioEngine.isValidStyleJson(conv.styleJson));

        int beforeCount = new ThemeGallery(root).ids().size();
        String imported = ThemeStudioRuntime.importGalleryTheme(context, null, conv.styleJson, conv.assets);
        assertEquals("Neon Skin", imported);
        assertFalse("Legacy root custom_style.json must not be created by gallery import",
                new File(root, "custom_style.json").exists());

        ThemeGallery gallery = new ThemeGallery(root);
        assertEquals(beforeCount + 1, gallery.ids().size());
        assertEquals("Neon Skin", gallery.name(gallery.active()));
        assertTrue(ThemeStudioRuntime.hasCustomStyle(context));
    }

    @Test
    public void resetOverridesPreservesGalleryThemes() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        ThemeStudioRuntime.resetAllThemes(context);
        File root = ThemeStudioRuntime.getStudioDir(context);

        String styleJson = "{\"palette\":{\"main_text\":-1},\"name\":\"Kept Theme\"}";
        String imported = ThemeStudioRuntime.importGalleryTheme(context, null, styleJson, Collections.emptyMap());
        assertEquals("Kept Theme", imported);
        int countAfterImport = new ThemeGallery(root).ids().size();

        ThemeStudioEngine.ThemeConfig cfg = ThemeStudioRuntime.loadConfig(context);
        cfg.enabled = true;
        cfg.fontScalePercent = 122;
        assertTrue(ThemeStudioRuntime.saveConfig(context, cfg));
        assertEquals(122, ThemeStudioRuntime.loadConfig(context).fontScalePercent);

        assertTrue(ThemeStudioRuntime.resetAllOverrides(context));
        assertEquals(100, ThemeStudioRuntime.loadConfig(context).fontScalePercent);
        ThemeGallery gallery = new ThemeGallery(root);
        assertEquals("Gallery theme must survive resetAllOverrides", countAfterImport, gallery.ids().size());
        assertTrue(ThemeStudioRuntime.hasCustomStyle(context));
    }

    @Test
    public void accentColorOverridesTufiBlueAndVioletSlotsGlobally() throws Exception {
        String tufiLike = "{"
                + "\"palette\":{\"accent_color\":-4473925,\"FF62599A\":-10331750,\"background_color_2\":-14247438,\"background_color_3\":-10331750},"
                + "\"emoji_panel\":{\"accent_color\":{\"color\":\"FF62599A\"}},"
                + "\"toolbar\":{\"button_color\":{\"color\":\"FF62599A\"}},"
                + "\"text_styles\":{\"FF62599A\":{\"color\":{\"color\":\"FF62599A\"}}},"
                + "\"primary_layout\":{"
                + "  \"candidates\":{\"top\":{\"text_style\":{\"pressed\":\"FF62599A\",\"unpressed\":\"FF62599A\"}}},"
                + "  \"composing_buffer\":{\"background\":{\"color\":\"background_color_3\"}},"
                + "  \"floating_and_compact\":{\"paddle_background_color\":{\"color\":\"background_color_2\"}},"
                + "  \"flow\":{\"colors\":[{\"color\":\"FF62599A\"}]},"
                + "  \"keyboard_keys\":{"
                + "    \"go\":{\"icon_color\":{\"pressed\":{\"color\":\"FF62599A\"},\"unpressed\":{\"color\":\"FF62599A\"}}},"
                + "    \"arrow\":{\"icon_color\":{\"pressed\":{\"color\":\"FF62599A\"},\"unpressed\":{\"color\":\"FF62599A\"}}}"
                + "  }"
                + "}}";
        ThemeStudioEngine.ThemeConfig cfg = new ThemeStudioEngine.ThemeConfig();
        cfg.enabled = true;
        cfg.accentColor = 0xFFFF5500;

        String out = ThemeStudioEngine.applyTweaks(tufiLike, cfg);
        org.json.JSONObject root = new org.json.JSONObject(out);
        org.json.JSONObject pal = root.getJSONObject("palette");
        assertEquals(0xFFFF5500, pal.getInt("accent_color"));
        assertEquals(0xFFFF5500, pal.getInt(root.getJSONObject("emoji_panel").getJSONObject("accent_color").getString("color")));
        assertEquals(0xFFFF5500, pal.getInt(root.getJSONObject("toolbar").getJSONObject("button_color").getString("color")));
        org.json.JSONObject pl = root.getJSONObject("primary_layout");
        assertEquals(0xFFFF5500, pal.getInt(pl.getJSONObject("floating_and_compact").getJSONObject("paddle_background_color").getString("color")));
        assertEquals(0xFFFF5500, pal.getInt(pl.getJSONObject("composing_buffer").getJSONObject("background").getString("color")));
        assertEquals(0xFFFF5500, pal.getInt(pl.getJSONObject("flow").getJSONArray("colors").getJSONObject(0).getString("color")));
        assertEquals(0xFFFF5500, pal.getInt(pl.getJSONObject("keyboard_keys").getJSONObject("go").getJSONObject("icon_color").getJSONObject("unpressed").getString("color")));
        String topStyleId = pl.getJSONObject("candidates").getJSONObject("top").getJSONObject("text_style").getString("unpressed");
        assertEquals(0xFFFF5500, pal.getInt(root.getJSONObject("text_styles").getJSONObject(topStyleId).getJSONObject("color").getString("color")));
    }
}
