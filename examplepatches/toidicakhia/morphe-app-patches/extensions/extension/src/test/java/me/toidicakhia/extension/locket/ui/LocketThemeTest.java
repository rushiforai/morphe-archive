/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.graphics.drawable.Drawable;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class LocketThemeTest {

    @Test
    void paletteTokensMatchLocketDesignSystem() {
        assertEquals(0x99000000, LocketTheme.COLOR_BACKDROP);
        assertEquals(0xFF171717, LocketTheme.COLOR_SHEET_BG);
        assertEquals(0xFF1B1A1D, LocketTheme.COLOR_SUBCARD_BG);
        assertEquals(0xFF242326, LocketTheme.COLOR_CARD_BG);
        assertEquals(0xFFFFB800, LocketTheme.COLOR_GOLD);
        assertEquals(0xFFFFE399, LocketTheme.COLOR_GOLD_LIGHT);
        assertEquals(0x1AFFB800, LocketTheme.COLOR_GOLD_TINT);
        assertEquals(0x4DFFB800, LocketTheme.COLOR_GOLD_STROKE);
        assertEquals(0xFF4ADE80, LocketTheme.COLOR_LIVE_TEXT);
        assertEquals(0x264ADE80, LocketTheme.COLOR_LIVE_BG);
        assertEquals(0xFFFF453A, LocketTheme.COLOR_DANGER);
        assertEquals(0x1AFF453A, LocketTheme.COLOR_DANGER_TINT);
        assertEquals(0xFFFFFFFF, LocketTheme.COLOR_WHITE);
    }

    @Test
    void proximaSoftFontResourceNamesMatchBundledAssets() {
        assertEquals("proxima_soft_bold", LocketTheme.FONT_RES_BOLD);
        assertEquals("proxima_soft_semibold", LocketTheme.FONT_RES_SEMIBOLD);
        assertEquals("proxima_soft_medium", LocketTheme.FONT_RES_MEDIUM);
    }

    @Test
    void toggleModesHaveExpectedBadgeColorsAndRestartFlags() {
        assertEquals("LIVE", LocketSheetComponents.ToggleMode.LIVE.label);
        assertEquals(LocketTheme.COLOR_LIVE_TEXT, LocketSheetComponents.ToggleMode.LIVE.textColor);
        assertFalse(LocketSheetComponents.ToggleMode.LIVE.needsRestart);

        assertEquals("RESTART", LocketSheetComponents.ToggleMode.RESTART.label);
        assertEquals(LocketTheme.COLOR_GOLD, LocketSheetComponents.ToggleMode.RESTART.textColor);
        assertTrue(LocketSheetComponents.ToggleMode.RESTART.needsRestart);

        assertEquals("PATCH-TIME", LocketSheetComponents.ToggleMode.PATCH_TIME.label);
        assertFalse(LocketSheetComponents.ToggleMode.PATCH_TIME.needsRestart);
    }

    @Test
    void numericValidatorEnforcesBoundsAndWholeNumbers() {
        assertNull(LocketOptionPickerDialog.validateNumeric("80", 50, 100));
        assertNull(LocketOptionPickerDialog.validateNumeric("50", 50, 100));
        assertNull(LocketOptionPickerDialog.validateNumeric("100", 50, 100));
        assertNull(LocketOptionPickerDialog.validateNumeric("  -2 ", -2, 2));

        assertNotNull(LocketOptionPickerDialog.validateNumeric(null, 50, 100));
        assertNotNull(LocketOptionPickerDialog.validateNumeric("   ", 50, 100));
        assertNotNull(LocketOptionPickerDialog.validateNumeric("49", 50, 100));
        assertNotNull(LocketOptionPickerDialog.validateNumeric("101", 50, 100));
        assertNotNull(LocketOptionPickerDialog.validateNumeric("80.5", 50, 100));
        assertNotNull(LocketOptionPickerDialog.validateNumeric("abc", 50, 100));
    }

    @Test
    void zoomStopsParserValidatesSortsDeduplicatesAndFormats() {
        assertEquals(
                Arrays.asList(0.5d, 1.0d, 2.0d, 3.0d),
                LocketOptionPickerDialog.parseZoomStops("3x, 0.5×, 1, 2.0, 1.0")
        );
        assertEquals(
                "0.5× · 1× · 3×",
                LocketOptionPickerDialog.formatZoomStopsDisplay("0.5, 1, 3")
        );
        assertEquals(
                "0.5, 1, 2, 3",
                LocketOptionPickerDialog.formatZoomStopsEditable("[0.5x; 1x; 2x; 3x]")
        );
        assertNull(LocketOptionPickerDialog.validateZoomStops("0.5, 1, 2, 3, 5"));

        // Edge cases & rejections
        assertNotNull(LocketOptionPickerDialog.validateZoomStops(""));
        assertNotNull(LocketOptionPickerDialog.validateZoomStops("1"));
        assertNotNull(LocketOptionPickerDialog.validateZoomStops("1, 1.0"));
        assertNotNull(LocketOptionPickerDialog.validateZoomStops("0.4, 1, 2"));
        assertNotNull(LocketOptionPickerDialog.validateZoomStops("0.5, 1, 10.5"));
        assertNotNull(LocketOptionPickerDialog.validateZoomStops("0.5, 1, 2, 3, 4, 5, 6, 7, 8"));
        assertNotNull(LocketOptionPickerDialog.validateZoomStops("0.5, foo, 2"));
        assertThrows(
                IllegalArgumentException.class,
                () -> LocketOptionPickerDialog.parseZoomStops("invalid")
        );
    }

    @Test
    void emojiParserHandlesGraphemeClustersAndCounts() {
        assertEquals(20, LocketOptionPickerDialog.MAX_EMOJIS);

        List<String> parsed = LocketOptionPickerDialog.parseEmojis("❤️ 🔥 😂 😭 💀", 1, 20);
        assertEquals(5, parsed.size());
        assertEquals("❤️", parsed.get(0));
        assertEquals("💀", parsed.get(4));

        // Up to 20 quick-reaction emojis are allowed (matching LocketSettings.setCustomQuickReactions)
        String twentyEmojis = "😀 😁 😂 🤣 😃 😄 😅 😆 😉 😊 😋 😎 😍 😘 🥰 😗 😙 😚 🙂 🤗";
        String twentyOneTokens = "a b c d e f g h i j k l m n o p q r s t u";
        assertEquals(20, LocketOptionPickerDialog.parseEmojis(twentyEmojis, 1, 20).size());
        assertNull(LocketOptionPickerDialog.validateEmojis(twentyEmojis, 1, 20));
        assertNotNull(LocketOptionPickerDialog.validateEmojis(twentyOneTokens, 1, 20));

        // Unspaced & ZWJ sequences stay intact
        List<String> zwj = LocketOptionPickerDialog.parseEmojis("👨‍👩‍👧‍👦 👍🏽 ✨", 1, 5);
        assertEquals(3, zwj.size());
        assertEquals("👨‍👩‍👧‍👦", zwj.get(0));
        assertEquals("👍🏽", zwj.get(1));

        assertEquals("❤️ 🔥", LocketOptionPickerDialog.formatEmojisDisplay("❤️|🔥", 1, 20));
        assertNull(LocketOptionPickerDialog.validateEmojis("❤️", 1, 1));

        assertNotNull(LocketOptionPickerDialog.validateEmojis("", 1, 20));
        assertNotNull(LocketOptionPickerDialog.validateEmojis("❤️ 🔥", 1, 1));
        assertNotNull(LocketOptionPickerDialog.validateEmojis("1 2 3 4 5 6 7 8 9 0", 1, 9));
    }

    @Test
    void folderPathValidatorNormalizesPicturesDcimMoviesAndRejectsTraversal() {
        assertEquals("Pictures/image", LocketOptionPickerDialog.normalizeFolderPath("Pictures/image/"));
        assertEquals("Pictures/image", LocketOptionPickerDialog.normalizeFolderPath("Pictures/image"));
        assertEquals("DCIM/Locket", LocketOptionPickerDialog.normalizeFolderPath("dcim\\Locket"));
        assertEquals("Movies/Locket", LocketOptionPickerDialog.normalizeFolderPath("Movies/Locket"));
        assertEquals("Movies/Clips", LocketOptionPickerDialog.normalizeFolderPath("movies\\Clips/"));
        assertEquals("Pictures/Locket/VIP", LocketOptionPickerDialog.normalizeFolderPath("Locket/VIP"));
        assertEquals("Pictures/Locket", LocketOptionPickerDialog.normalizeFolderPath("Pictures"));
        assertEquals("Pictures/Locket", LocketOptionPickerDialog.normalizeFolderPath("pictures/"));
        assertEquals("DCIM/Locket", LocketOptionPickerDialog.normalizeFolderPath("DCIM"));
        assertEquals("Movies/Locket", LocketOptionPickerDialog.normalizeFolderPath("Movies"));
        assertNull(LocketOptionPickerDialog.validateFolderPath("Pictures/image"));
        assertNull(LocketOptionPickerDialog.validateFolderPath("DCIM/Locket"));
        assertNull(LocketOptionPickerDialog.validateFolderPath("Movies/Locket"));
        assertNull(LocketOptionPickerDialog.validateFolderPath("image"));
        assertNull(LocketOptionPickerDialog.validateFolderPath("Pictures/a/b/c/d"));

        assertNotNull(LocketOptionPickerDialog.validateFolderPath(null));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("   "));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("../etc/passwd"));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("Pictures/../Download"));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("Pictures/a..b"));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("Pictures/bad*name"));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("/"));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("Pictures/a/b/c/d/e"));
        assertNotNull(LocketOptionPickerDialog.validateFolderPath("a/b/c/d/e"));
    }

    @Test
    void uiComponentsUseDynamicPackageNameWeakRefsAndDisableHapticsSetting() throws Exception {
        String themeSrc = readSource("LocketTheme.java");
        assertTrue(themeSrc.contains("context.getPackageName()"),
                "LocketTheme must resolve resources via context.getPackageName() first");
        assertTrue(themeSrc.contains("\"com.locket.Locket\""),
                "LocketTheme must fall back to com.locket.Locket for cloned APKs when host id == 0");
        assertTrue(themeSrc.contains("LocketIcons.create("),
                "LocketTheme must fall back to LocketIcons.create when native drawable id == 0");

        String baseSrc = readSource("LocketBaseSheetDialog.java");
        assertTrue(baseSrc.contains("WeakReference<Activity>"),
                "LocketBaseSheetDialog must guard Activity with WeakReference");
        assertTrue(baseSrc.contains("isFinishing()") && baseSrc.contains("isDestroyed()"),
                "LocketBaseSheetDialog must guard against finishing/destroyed host activities");
        assertTrue(baseSrc.contains("private boolean dismissed;") && baseSrc.contains("private boolean isDismissing;"),
                "LocketBaseSheetDialog must guard against duplicate dismiss and touch races");

        String toggleSrc = readSource("LocketToggleView.java");
        assertTrue(toggleSrc.contains("LocketSettings.DISABLE_HAPTICS"),
                "LocketToggleView must check LocketSettings.DISABLE_HAPTICS");

        String componentsSrc = readSource("LocketSheetComponents.java");
        assertTrue(componentsSrc.contains("LocketSettings.DISABLE_HAPTICS"),
                "LocketSheetComponents must check LocketSettings.DISABLE_HAPTICS");
        assertFalse(componentsSrc.contains("showChoiceSheet"),
                "Dead showChoiceSheet should be removed from LocketSheetComponents");
        assertFalse(componentsSrc.contains("return 48f;"),
                "LocketModalSheetDialog must use theme.dp(48) rather than raw pixels");
        assertFalse(componentsSrc.contains("theme.dp(8), theme.dp(8)"),
                "LocketSheetComponents must never fall back to an 8dp dot");
        assertFalse(componentsSrc.contains("Typeface.DEFAULT"),
                "LocketSheetComponents must use LocketFonts/theme typefaces, never Roboto Typeface.DEFAULT");
    }

    @Test
    void everyIconReferencedInExtraDialogAndSheetUiIsCoveredByNative252OrLocketIcons() throws Exception {
        String extraDialogSrc = readRelSource(
                "src/main/java/me/toidicakhia/extension/locket/extra/LocketExtraDialog.java");
        String sheetComponentsSrc = readSource("LocketSheetComponents.java");
        String optionPickerSrc = readSource("LocketOptionPickerDialog.java");

        Pattern iconPattern = Pattern.compile("\"(ic_[a-zA-Z0-9_]+|media3_icon_[a-zA-Z0-9_]+)\"");
        Set<String> referencedIcons = new LinkedHashSet<>();
        for (String src : Arrays.asList(extraDialogSrc, sheetComponentsSrc, optionPickerSrc)) {
            Matcher matcher = iconPattern.matcher(src);
            while (matcher.find()) {
                referencedIcons.add(matcher.group(1));
            }
        }
        assertFalse(referencedIcons.isEmpty(), "Expected icon references in UI sources");

        List<String> unmapped = new ArrayList<>();
        for (String iconName : referencedIcons) {
            if (!LocketIcons.isCovered(iconName)) {
                unmapped.add(iconName);
            }
        }
        assertTrue(unmapped.isEmpty(),
                "Every icon referenced in LocketExtraDialog/UI must be a verified 2.5.2 drawable or registered in LocketIcons; unmapped: " + unmapped);

        // Guard against null or empty icon names passed into row/badge factories in LocketExtraDialog.
        assertFalse(
                Pattern.compile("(?:addToggleRow|addActionRow|addModeChoiceRow)\\s*\\(\\s*\\w+\\s*,\\s*(?:null|\"\")")
                        .matcher(extraDialogSrc).find(),
                "LocketExtraDialog must never pass null or empty icon names to addToggleRow/addActionRow/addModeChoiceRow");
        assertFalse(
                Pattern.compile("addFeatureToggle\\s*\\([^;]*?,\\s*(?:null|\"\")\\s*,\\s*(?:true|false)")
                        .matcher(extraDialogSrc).find(),
                "LocketExtraDialog must never pass null or empty icon names to addFeatureToggle");
        assertFalse(
                Pattern.compile("(?:buildIconBadge|buildTintedIcon|buildIconTouchButton)\\s*\\(\\s*(?:null|\"\")")
                        .matcher(extraDialogSrc).find(),
                "LocketExtraDialog must never pass null or empty icon names to buildIconBadge/buildTintedIcon/buildIconTouchButton");
    }

    @Test
    void locketIconsCreatesValidNonNullDrawablesWithPositiveBoundsForEveryRegisteredIcon() {
        List<String> requiredIcons = Arrays.asList(
                "ic_locket_logomark", "ic_stat_locket", "ic_eye_slash", "ic_eye",
                "ic_search", "ic_save", "ic_delete", "ic_settings", "ic_checkmark",
                "ic_dialog_check", "ic_shield_locked", "ic_shield_verified", "ic_photo_library",
                "ic_activity_sparkles", "ic_sparkle", "media3_icon_bookmark_unfilled",
                "media3_icon_bookmark_filled", "ic_bookmark", "ic_bookmark_filled",
                "ic_star", "ic_grid", "ic_timer", "ic_mic", "ic_draft", "ic_font",
                "ic_clock", "ic_location", "ic_crown", "ic_pause", "ic_refresh",
                "ic_reset", "ic_bug", "ic_info", "ic_chevron_down", "ic_chevron_right",
                "ic_close_v2", "ic_github", "ic_discord", "ic_kofi"
        );
        for (String name : requiredIcons) {
            assertTrue(LocketIcons.hasIcon(name), "Missing required vector icon: " + name);
        }

        Set<String> allRegistered = LocketIcons.registeredNames();
        assertTrue(allRegistered.size() >= requiredIcons.size());
        for (String name : allRegistered) {
            assertTrue(LocketIcons.hasIcon(name));
            Drawable drawable = LocketIcons.create(name, 3.0f);
            assertNotNull(drawable, "LocketIcons.create returned null for " + name);
            assertTrue(drawable.getIntrinsicWidth() > 0, "Non-positive width for " + name);
            assertTrue(drawable.getIntrinsicHeight() > 0, "Non-positive height for " + name);
            assertEquals(72, drawable.getIntrinsicWidth(), "Expected 24dp * 3.0f = 72px width for " + name);
            assertEquals(72, drawable.getIntrinsicHeight(), "Expected 24dp * 3.0f = 72px height for " + name);

            Drawable mutated = drawable.mutate();
            assertNotNull(mutated, "mutate() returned null for " + name);
            mutated.setTint(LocketTheme.COLOR_GOLD);
            mutated.setAlpha(210);
            assertEquals(210, mutated.getAlpha(), "Alpha round-trip failed for " + name);

            LocketIcons.IconSpec spec = LocketIcons.specFor(name);
            assertNotNull(spec, "IconSpec missing for " + name);
            boolean hasGeometry = false;
            if (spec.fillData != null) {
                List<LocketIcons.PathOp> ops = LocketIcons.parseCommands(spec.fillData);
                assertFalse(ops.isEmpty(), "Empty fill path for " + name);
                assertFiniteOps(name, ops);
                hasGeometry = true;
            }
            if (spec.strokeData != null) {
                List<LocketIcons.PathOp> ops = LocketIcons.parseCommands(spec.strokeData);
                assertFalse(ops.isEmpty(), "Empty stroke path for " + name);
                assertFiniteOps(name, ops);
                assertTrue(spec.strokeWidth > 0f, "Stroke width must be positive for " + name);
                hasGeometry = true;
            }
            assertTrue(hasGeometry, "IconSpec has neither fill nor stroke geometry for " + name);
        }

        assertFalse(LocketIcons.hasIcon(null));
        assertFalse(LocketIcons.hasIcon(""));
        assertFalse(LocketIcons.hasIcon("ic_nonexistent_icon_xyz"));
        assertNull(LocketIcons.create("ic_nonexistent_icon_xyz", 3.0f));

        assertNotNull(LocketIcons.buildGitHubDrawable(3.0f, LocketTheme.COLOR_GOLD));
        assertNotNull(LocketIcons.buildDiscordDrawable(3.0f, LocketTheme.COLOR_WHITE));
        assertNotNull(LocketIcons.buildKofiDrawable(3.0f, LocketTheme.COLOR_WHITE));
    }

    @Test
    void locketThemeResolvesHostPackageThenStockFallbackThenVectorRegistry() {
        List<String> queriedPackages = new ArrayList<>();
        int hostHit = LocketTheme.resolveDrawableResId((name, type, pkg) -> {
            queriedPackages.add(pkg);
            return "com.locket.Locket.morphe".equals(pkg) ? 0x7f070123 : 0;
        }, "ic_flash_small", "com.locket.Locket.morphe");
        assertEquals(0x7f070123, hostHit);
        assertEquals(Arrays.asList("com.locket.Locket.morphe"), queriedPackages);

        queriedPackages.clear();
        int stockFallbackHit = LocketTheme.resolveDrawableResId((name, type, pkg) -> {
            queriedPackages.add(pkg);
            return "com.locket.Locket".equals(pkg) ? 0x7f070456 : 0;
        }, "ic_flash_small", "com.locket.Locket.morphe");
        assertEquals(0x7f070456, stockFallbackHit);
        assertEquals(Arrays.asList("com.locket.Locket.morphe", "com.locket.Locket"), queriedPackages);

        queriedPackages.clear();
        int bothMiss = LocketTheme.resolveDrawableResId((name, type, pkg) -> {
            queriedPackages.add(pkg);
            return 0;
        }, "ic_eye_slash", "com.locket.Locket");
        assertEquals(0, bothMiss);
        assertEquals(Arrays.asList("com.locket.Locket"), queriedPackages);

        // When context is unavailable or resource id is 0, loadLocketDrawable falls back to LocketIcons.
        Drawable fallback = LocketTheme.loadLocketDrawable(null, "ic_eye_slash");
        assertNotNull(fallback);
        assertTrue(fallback.getIntrinsicWidth() > 0);
        assertTrue(fallback.getIntrinsicHeight() > 0);
    }

    @Test
    void locketExtraDialogHasParityControlsAndZeroProModeOrRobotoFallbacks() throws Exception {
        String extraSrc = readRelSource(
                "src/main/java/me/toidicakhia/extension/locket/extra/LocketExtraDialog.java");

        assertFalse(extraSrc.contains("PRO_MODE"), "PRO_MODE must be completely absent");
        assertFalse(extraSrc.contains("LocketProMode"), "LocketProMode must be completely absent");
        assertFalse(extraSrc.contains("Typeface.DEFAULT"),
                "LocketExtraDialog must use LocketFonts.resolveUiTypeface/theme fonts, never Roboto");

        // MASTER -> Viewfinder icons + 3 drawer toggles
        assertTrue(extraSrc.contains("isViewfinderDrawerPatchApplied()"));
        assertTrue(extraSrc.contains("VIEWFINDER_ICONS_VISIBLE"));
        assertFalse(extraSrc.contains("DRAWER_SHOW_EXPOSURE"));
        assertTrue(extraSrc.contains("DRAWER_SHOW_GRID"));
        assertTrue(extraSrc.contains("DRAWER_SHOW_TIMER"));
        assertFalse(extraSrc.contains("DRAWER_SHOW_MIC"));
        assertFalse(extraSrc.contains("LocketMicrophone"));
        assertTrue(extraSrc.contains("DRAWER_SHOW_DRAFTS"));
        assertTrue(extraSrc.contains("LocketViewfinderDrawer.refresh()"));

        // CAMERA -> Always-on flash + sub-tray
        assertTrue(extraSrc.contains("isAlwaysOnFlashPatchApplied()"));
        assertTrue(extraSrc.contains("ALWAYS_ON_FLASH"));
        assertTrue(extraSrc.contains("TORCH_HOLD_DELAY_MS"));
        assertTrue(extraSrc.contains("TORCH_AUTO_OFF_AFTER_CAPTURE"));
        assertTrue(extraSrc.contains("TORCH_FRONT_BRIGHTNESS_BOOST"));
        assertTrue(extraSrc.contains("LocketAlwaysOnFlash.refresh()"));

        // CAMERA -> Extended zoom tap stops LIVE with 0.5, 1, 2, 3 default
        assertTrue(extraSrc.contains("\"Extended zoom tap stops\""));
        assertTrue(extraSrc.contains(".defaultValue(\"0.5, 1, 2, 3\")"));

        // CAPTIONS -> Custom captions studio LIVE
        assertTrue(extraSrc.contains("LocketCaptionPresets.pushLiveCustomCaptions()"));

        // PRIVACY -> Ghost Lockets & Ghost Chat LIVE + Show Mark as Viewed / Read icon (ic_eye)
        assertTrue(extraSrc.contains("GHOST_SHOW_MARK_ICON"));
        assertTrue(extraSrc.contains("\"Show Mark as Viewed / Read icon\""));
        assertTrue(extraSrc.contains("\"ic_eye\""));
        assertTrue(extraSrc.contains("LocketGhostMode.install(host)"));

        // Credits render crisp GitHub & Ko-fi icons from LocketIcons
        assertTrue(extraSrc.contains("LocketIcons.buildGitHubDrawable("));
        assertTrue(extraSrc.contains("LocketIcons.buildKofiDrawable("));
    }

    private static void assertFiniteOps(String iconName, List<LocketIcons.PathOp> ops) {
        for (LocketIcons.PathOp op : ops) {
            assertTrue(Float.isFinite(op.x1) && Float.isFinite(op.y1)
                            && Float.isFinite(op.x2) && Float.isFinite(op.y2)
                            && Float.isFinite(op.x3) && Float.isFinite(op.y3),
                    "Non-finite coordinate in path for " + iconName);
        }
    }

    private static String readSource(String fileName) throws Exception {
        return readRelSource("src/main/java/me/toidicakhia/extension/locket/ui/" + fileName);
    }

    private static String readRelSource(String relPath) throws Exception {
        Path path = Paths.get(relPath);
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
    }
}
