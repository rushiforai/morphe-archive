/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
/*
 * Modified for Heval's Morphe Patches on 2026-12-17 from hxreborn/morphe-patches (commit 51cd782),
 * extensions/shared/src/test/java/app/hxreborn/extension/shared/glass/SelectionSettingTest.java and
 * NavigationBarPageTest.java: the cases that do not need Robolectric (defaults, the Switch tabs
 * while dragging requirement, distinct keys, reset keeps other values), as plain JUnit with an
 * in-memory SharedPreferences; plus checks that the defaults are the GlassConfig constants.
 * 2026-12-18: presets, My preset, the look choices and the three labels modes.
 * 2026-12-18: the Hide on scroll switch (#279).
 * 2026-12-18: the Search button switch and side (#279).
 * 2026-12-25: run as Android 12, and the solid bar before it (#278).
 */
package app.template.extension.truecaller.glass;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class NavigationBarSettingsTest {

    private MemoryPreferences preferences;

    @Before
    public void usePreferences() {
        this.preferences = new MemoryPreferences();
        FloatingBarSetting.testPreferences = this.preferences;
        GlassUnits.testSdk = 31;
    }

    @After
    public void clearPreferences() {
        FloatingBarSetting.testPreferences = null;
        GlassUnits.testSdk = 0;
    }

    @Test
    public void unsavedValuesAreTheShippedLook() {
        assertEquals(GlassConfig.HEIGHT_PERCENT, FloatingBarSetting.HEIGHT.value(null));
        assertEquals(GlassConfig.WIDTH_STEP, FloatingBarSetting.WIDTH.value(null));
        assertEquals(GlassConfig.BUTTON_SPACING_DP, FloatingBarSetting.BUTTON_SPACING.value(null));
        assertEquals(GlassConfig.BOTTOM_MARGIN_DP, FloatingBarSetting.BOTTOM_MARGIN.value(null));
        assertEquals(GlassConfig.EDGE_PERCENT, FloatingBarSetting.EDGE.value(null));
        assertEquals(GlassConfig.BLUR_STRENGTH_DP, GlassSetting.blurStrengthDp(null));
        assertEquals(GlassConfig.TINT_ALPHA, GlassSetting.tintAlpha(null));
        assertEquals(GlassConfig.SHOW_LABELS, LabelsSetting.isShown(null));
        assertEquals(GlassConfig.SWIPE_BETWEEN_TABS, SelectionSetting.SWIPE.isEnabled(null));
        assertEquals(GlassConfig.HAPTIC_FEEDBACK, SelectionSetting.HAPTICS.isEnabled(null));
        assertEquals(GlassConfig.SWITCH_WHILE_DRAGGING, SelectionSetting.SWITCH_WHILE_DRAGGING.isEnabled(null));
        assertEquals(GlassConfig.GLASS_LENS, SelectionSetting.LENS.isEnabled(null));
        assertEquals(GlassConfig.SHOW_SELECTION, SelectionSetting.SHOW.isEnabled(null));
        assertTrue(SelectionSetting.SHOW.isEnabledByDefault());
        assertTrue(SelectionSetting.SHOW.key().endsWith("show_selection"));
        assertTrue(this.preferences.values.isEmpty());
    }

    @Test
    public void unavailablePreferencesReadAsTheirDefaults() {
        FloatingBarSetting.testPreferences = null;
        // No context: the preferences cannot be opened, so every value is the default.
        assertEquals(GlassConfig.HEIGHT_PERCENT, FloatingBarSetting.HEIGHT.value(null));
        assertEquals(GlassConfig.TINT_ALPHA, GlassSetting.tintAlpha(null));
        assertTrue(LabelsSetting.isShown(null));
        assertTrue(SelectionSetting.SWIPE.isEnabled(null));
    }

    @Test
    public void heightIsSavedAsUpstreamAndShownAsPercent() {
        FloatingBarSetting.HEIGHT.write(null, FloatingBarSetting.HEIGHT.max());
        assertEquals(100, this.preferences.getInt(FloatingBarSetting.HEIGHT.key(), 0));
        assertEquals(160, FloatingBarSetting.HEIGHT.value(null));
        assertEquals("160%", FloatingBarSetting.HEIGHT.label(FloatingBarSetting.HEIGHT.max()));
    }

    @Test
    public void heightGoesDownToSixtyPercentAndKeepsTheDefault() {
        assertEquals(GlassConfig.HEIGHT_PERCENT,
                FloatingBarSetting.HEIGHT.defaultValue() + 60);
        assertEquals("100%", FloatingBarSetting.HEIGHT.label(FloatingBarSetting.HEIGHT.defaultValue()));
        FloatingBarSetting.HEIGHT.write(null, 0);
        assertEquals(0, this.preferences.getInt(FloatingBarSetting.HEIGHT.key(), -1));
        assertEquals(60, FloatingBarSetting.HEIGHT.value(null));
        assertEquals("60%", FloatingBarSetting.HEIGHT.label(0));
        // A value saved by the 100..160% slider still reads the same.
        this.preferences.edit().putInt(FloatingBarSetting.HEIGHT.key(), 40).apply();
        assertEquals(100, FloatingBarSetting.HEIGHT.value(null));
    }

    @Test
    public void savedValuesAreClampedToTheSliderRange() {
        this.preferences.edit().putInt(FloatingBarSetting.BOTTOM_MARGIN.key(), 500).apply();
        this.preferences.edit().putInt(GlassSetting.BLUR_RADIUS.key(), -3).apply();
        assertEquals(48, FloatingBarSetting.BOTTOM_MARGIN.value(null));
        assertEquals(0, GlassSetting.blurStrengthDp(null));
    }

    @Test
    public void autoSpacingAndBlurOffHaveTheirLabels() {
        assertEquals("Auto", FloatingBarSetting.BUTTON_SPACING.label(0));
        assertEquals("12 dp", FloatingBarSetting.BUTTON_SPACING.label(12));
        assertEquals("Off", GlassSetting.BLUR_RADIUS.label(0));
        assertEquals("50%", FloatingBarSetting.WIDTH.label(25));
    }

    @Test
    public void opacityMapsToTintAlpha() {
        assertEquals(0, GlassSetting.tintAlpha(0));
        assertEquals(255, GlassSetting.tintAlpha(100));
        assertEquals(GlassConfig.TINT_ALPHA, GlassSetting.tintAlpha(GlassConfig.TINT_OPACITY_PERCENT));
    }

    @Test
    public void labelsSwitchSavesUpstreamModes() {
        LabelsSetting.setShown(null, false);
        assertEquals(LabelsSetting.NONE, this.preferences.getString(LabelsSetting.key(), null));
        assertFalse(LabelsSetting.isShown(null));
        LabelsSetting.reset(null);
        assertTrue(LabelsSetting.isShown(null));
    }

    @Test
    public void switchingWhileDraggingIsOffByDefaultAndRequiresSwipe() {
        assertFalse(SelectionSetting.SWITCH_WHILE_DRAGGING.isEnabledByDefault());
        assertEquals(SelectionSetting.SWIPE, SelectionSetting.SWITCH_WHILE_DRAGGING.requiredSetting());
        assertEquals("Requires Swipe between tabs", SelectionSetting.SWITCH_WHILE_DRAGGING.requirement());
        SelectionSetting.SWITCH_WHILE_DRAGGING.setEnabled(null, true);
        assertTrue(SelectionSetting.SWITCH_WHILE_DRAGGING.isActive(null));
        SelectionSetting.SWIPE.setEnabled(null, false);
        assertFalse(SelectionSetting.SWITCH_WHILE_DRAGGING.isActive(null));
    }

    @Test
    public void onlySwitchingWhileDraggingHasARequiredSetting() {
        for (SelectionSetting setting : SelectionSetting.values()) {
            if (setting != SelectionSetting.SWITCH_WHILE_DRAGGING) {
                assertNull(setting.requiredSetting());
                assertNull(setting.requirement());
            }
        }
    }

    @Test
    public void lensIsUnsupportedWithoutShaders() {
        // The JVM reports API 0, below Android 13.
        assertFalse(SelectionSetting.LENS.isSupported());
        assertFalse(SelectionSetting.LENS.isActive(null));
        assertEquals("Requires Android 13 or later", SelectionSetting.LENS.description());
    }

    @Test
    public void keysAreDistinct() {
        Set<String> keys = new HashSet<>();
        for (FloatingBarSetting setting : FloatingBarSetting.values()) {
            assertTrue(keys.add(setting.key()));
        }
        for (GlassSetting setting : GlassSetting.values()) {
            assertTrue(keys.add(setting.key()));
        }
        for (SelectionSetting setting : SelectionSetting.values()) {
            assertTrue(keys.add(setting.key()));
        }
        for (BehaviourSetting setting : BehaviourSetting.values()) {
            assertTrue(keys.add(setting.key()));
        }
        assertTrue(keys.add(LabelsSetting.key()));
    }

    @Test
    public void hideOnScrollIsOffByDefaultAndSaved() {
        assertEquals("floating_navigation_bar_hide_on_scroll", BehaviourSetting.HIDE_ON_SCROLL.key());
        assertEquals("Hide on scroll", BehaviourSetting.HIDE_ON_SCROLL.title());
        assertFalse(BehaviourSetting.HIDE_ON_SCROLL.isEnabledByDefault());
        assertFalse(BehaviourSetting.HIDE_ON_SCROLL.isEnabled(null));
        BehaviourSetting.HIDE_ON_SCROLL.setEnabled(null, true);
        assertTrue(BehaviourSetting.HIDE_ON_SCROLL.isEnabled(null));
        FloatingBarSetting.testPreferences = null;
        assertFalse(BehaviourSetting.HIDE_ON_SCROLL.isEnabled(null));
    }

    @Test
    public void presetsLeaveHideOnScrollAlone() {
        for (GlassPreset.Entry entry : GlassPreset.entries()) {
            assertFalse(entry.key().equals(BehaviourSetting.HIDE_ON_SCROLL.key()));
        }
        BehaviourSetting.HIDE_ON_SCROLL.setEnabled(null, true);
        for (GlassPreset preset : GlassPreset.values()) {
            preset.apply(null);
            assertTrue(preset + " changed Hide on scroll", BehaviourSetting.HIDE_ON_SCROLL.isEnabled(null));
        }
        GlassPreset.saveMyPreset(null);
        BehaviourSetting.HIDE_ON_SCROLL.setEnabled(null, false);
        GlassPreset.apply(null, GlassPreset.myPreset(null));
        assertFalse(BehaviourSetting.HIDE_ON_SCROLL.isEnabled(null));
    }

    @Test
    public void resetTurnsHideOnScrollOff() {
        BehaviourSetting.HIDE_ON_SCROLL.setEnabled(null, true);
        NavigationBarPage.resetAll(null);
        assertFalse(BehaviourSetting.HIDE_ON_SCROLL.isEnabled(null));
    }

    @Test
    public void searchButtonIsNotOfferedOnTruecaller() {
        // Truecaller's main screen has its own search field: no search screen, no switch on the page.
        assertNull(GlassConfig.SEARCH_ACTIVITY);
        assertFalse(BehaviourSetting.SEARCH_BUTTON.isAvailable());
        assertTrue(BehaviourSetting.HIDE_ON_SCROLL.isAvailable());
        BehaviourSetting.SEARCH_BUTTON.setEnabled(null, true);
        assertFalse(GlassConfig.showsSearchButton(GlassConfig.SEARCH_ACTIVITY,
                BehaviourSetting.SEARCH_BUTTON.isEnabled(null)));
        assertFalse(BehaviourSetting.SEARCH_BUTTON.isEnabledByDefault());
        assertEquals("end", GlassChoice.SEARCH_SIDE.defaultValue());
    }

    @Test
    public void presetsLeaveTheSearchButtonAlone() {
        for (GlassPreset.Entry entry : GlassPreset.entries()) {
            assertFalse(entry.key().equals(BehaviourSetting.SEARCH_BUTTON.key()));
            assertFalse(entry.key().equals(GlassChoice.SEARCH_SIDE.key()));
        }
        BehaviourSetting.SEARCH_BUTTON.setEnabled(null, true);
        GlassChoice.SEARCH_SIDE.write(null, GlassChoice.START);
        for (GlassPreset preset : GlassPreset.values()) {
            preset.apply(null);
            assertTrue(preset + " changed the search button", BehaviourSetting.SEARCH_BUTTON.isEnabled(null));
            assertTrue(preset + " changed the search side", GlassChoice.searchAtStart(null));
        }
        // The search values do not count as look values: the default look still reads as Default.
        GlassPreset.DEFAULT.apply(null);
        assertEquals("Default", GlassPreset.summary(null));
    }

    @Test
    public void resetTurnsTheSearchButtonOffAndBackToTheEnd() {
        BehaviourSetting.SEARCH_BUTTON.setEnabled(null, true);
        GlassChoice.SEARCH_SIDE.write(null, GlassChoice.START);
        NavigationBarPage.resetAll(null);
        assertFalse(BehaviourSetting.SEARCH_BUTTON.isEnabled(null));
        assertFalse(GlassChoice.searchAtStart(null));
    }

    @Test
    public void searchButtonSideAndRoom() {
        assertFalse(GlassConfig.searchButtonOnLeft(false, false)); // End, left to right: right of the bar
        assertTrue(GlassConfig.searchButtonOnLeft(true, false));
        assertTrue(GlassConfig.searchButtonOnLeft(false, true));
        assertFalse(GlassConfig.searchButtonOnLeft(true, true));
        // Room enough: a button of the bar's height, and the bar keeps its width.
        assertEquals(64, GlassConfig.searchButtonSize(1000, 200, 64, 48, 8));
        assertEquals(300, GlassConfig.barWidthBesideButton(300, 1000, 64, 8));
        // A full-width bar gives up the button and the gap.
        assertEquals(1000 - 64 - 8, GlassConfig.barWidthBesideButton(1000, 1000, 64, 8));
        // Narrowest fit 380 + gap 8 + 64 > 420: the bar-height button does not fit; the 48 touch size
        // does not either (436 > 420), so the button is hidden for that layout.
        assertEquals(0, GlassConfig.searchButtonSize(420, 380, 64, 48, 8));
        // With 440 the touch-size button fits beside the narrowest bar, and the bar never runs past it.
        assertEquals(48, GlassConfig.searchButtonSize(440, 380, 64, 48, 8));
        assertEquals(440 - 48 - 8, GlassConfig.barWidthBesideButton(440, 440, 48, 8));
        // Whatever the sizes, bar + gap + button never exceed the width when a size is returned.
        for (int width = 200; width <= 1200; width += 7) {
            for (int minimum = 100; minimum <= width; minimum += 13) {
                final int size = GlassConfig.searchButtonSize(width, minimum, 72, 48, 8);
                if (size > 0) {
                    assertTrue(GlassConfig.barWidthBesideButton(width, width, size, 8) + 8 + size <= width);
                    assertTrue(GlassConfig.barWidthBesideButton(width, width, size, 8) >= minimum);
                }
            }
        }
    }

    @Test
    public void searchButtonFitsBesideFiveLabelledTabsOnPhones() {
        // dp sizes (density 1): 5 compact labelled tabs, 4 dp insets each side, labelled bar 64 dp high.
        final int compact = GlassConfig.compactBarWidth(5, GlassConfig.COMPACT_TAB_DP, 8);
        for (int width : new int[] { 360, 393, 411 }) {
            final int size = GlassConfig.searchButtonSize(width, compact, 64, 48, GlassConfig.SEARCH_GAP_DP);
            assertTrue(width + " dp: button hidden", size >= 48);
            // A full-width bar (Width 0% gives the natural fit, which can be the whole screen) gives up the room.
            final int bar = GlassConfig.barWidthBesideButton(width, width, size, GlassConfig.SEARCH_GAP_DP);
            assertTrue(width + " dp: overlap", bar + GlassConfig.SEARCH_GAP_DP + size <= width);
            assertTrue(width + " dp: bar below compact", bar >= compact);
        }
        // Only truly crowded bars hide it: 7 tabs on a 360 dp screen.
        assertEquals(0, GlassConfig.searchButtonSize(360, GlassConfig.compactBarWidth(7, GlassConfig.COMPACT_TAB_DP, 8),
                64, 48, GlassConfig.SEARCH_GAP_DP));
    }

    @Test
    public void resetRestoresBarValuesAndKeepsOtherSettings() {
        this.preferences.edit().putInt(GlassSetting.BLUR_RADIUS.key(), 20).putBoolean("unrelated", true).apply();
        FloatingBarSetting.WIDTH.write(null, 30);
        LabelsSetting.setShown(null, false);
        SelectionSetting.HAPTICS.setEnabled(null, false);

        NavigationBarPage.resetAll(null);

        assertEquals(GlassConfig.BLUR_STRENGTH_DP, GlassSetting.blurStrengthDp(null));
        assertEquals(GlassConfig.WIDTH_STEP, FloatingBarSetting.WIDTH.value(null));
        assertTrue(LabelsSetting.isShown(null));
        assertTrue(SelectionSetting.HAPTICS.isEnabled(null));
        assertTrue(this.preferences.getBoolean("unrelated", false));
    }

    @Test
    public void unsavedLookIsTheDefaultPreset() {
        assertEquals("Default", GlassPreset.summary(null));
        assertEquals(GlassPreset.DEFAULT, GlassPreset.matching(GlassPreset.current(null)));
        assertTrue(GlassChoice.isFrosted(null));
        assertTrue(GlassChoice.hasRoundEnds(null));
        assertEquals("auto", GlassChoice.TINT.read(null));
        assertEquals(1f, GlassSetting.refraction(null), 0f);
        assertEquals(0, GlassSetting.SHINE.read(null));
        assertEquals(0, GlassSetting.GRAIN.read(null));
        assertEquals(LabelsMode.ALWAYS, LabelsSetting.mode(null));
        assertTrue(this.preferences.values.isEmpty());
    }

    @Test
    public void iosPresetSetsItsValuesAndIsShownUntilAValueChanges() {
        GlassPreset.IOS.apply(null);
        assertEquals("iOS", GlassPreset.summary(null));
        assertEquals(19, GlassSetting.blurStrengthDp(null));
        assertEquals(45, GlassSetting.OPACITY.read(null));
        assertEquals(30, GlassSetting.REFRACTION.read(null));
        assertEquals(70, GlassSetting.SHINE.read(null));
        assertEquals(10, GlassSetting.GRAIN.read(null));
        assertEquals(40, FloatingBarSetting.WIDTH.read(null));
        assertEquals(8, FloatingBarSetting.BOTTOM_MARGIN.value(null));
        assertTrue(GlassChoice.hasRoundEnds(null));
        assertEquals(LabelsMode.ALWAYS, LabelsSetting.mode(null));

        GlassSetting.SHINE.write(null, 60);
        assertEquals(GlassPreset.CUSTOM_TITLE, GlassPreset.summary(null));

        GlassPreset.DEFAULT.apply(null);
        assertEquals("Default", GlassPreset.summary(null));
        assertEquals(GlassConfig.BLUR_STRENGTH_DP, GlassSetting.blurStrengthDp(null));
        assertEquals(GlassConfig.WIDTH_STEP, FloatingBarSetting.WIDTH.value(null));
    }

    @Test
    public void eachPresetMatchesOnlyItself() {
        for (GlassPreset preset : GlassPreset.values()) {
            assertEquals(preset, GlassPreset.matching(preset.look()));
            preset.apply(null);
            assertEquals(preset.title(), GlassPreset.summary(null));
        }
    }

    @Test
    public void solidPresetIsTintedAndOpaque() {
        GlassPreset.SOLID.apply(null);
        assertFalse(GlassChoice.isFrosted(null));
        assertEquals(0, GlassSetting.blurStrengthDp(null));
        assertEquals(255, GlassSetting.tintAlpha(null));
    }

    @Test
    public void materialPresetIsFlatOpaqueAndRound() {
        GlassPreset.MATERIAL.apply(null);
        assertFalse(GlassChoice.isFrosted(null));
        assertEquals(0, GlassSetting.blurStrengthDp(null));
        assertEquals(255, GlassSetting.tintAlpha(null));
        assertEquals("Material", GlassPreset.summary(null));
    }

    @Test
    public void tintedStyleTurnsTheBlurOffAndKeepsItsValue() {
        GlassSetting.BLUR_RADIUS.write(null, 12);
        GlassChoice.STYLE.write(null, GlassChoice.TINTED);
        assertEquals(0, GlassSetting.blurStrengthDp(null));
        GlassChoice.STYLE.write(null, GlassChoice.FROSTED);
        assertEquals(12, GlassSetting.blurStrengthDp(null));
    }

    @Test
    public void choicesIgnoreUnknownValues() {
        GlassChoice.TINT.write(null, "purple");
        assertNull(this.preferences.getString(GlassChoice.TINT.key(), null));
        this.preferences.edit().putString(GlassChoice.ROUND_ENDS.key(), "oval").commit();
        assertTrue(GlassChoice.hasRoundEnds(null));
        GlassChoice.ROUND_ENDS.write(null, "corners");
        assertFalse(GlassChoice.hasRoundEnds(null));
    }

    @Test
    public void tintColourDecidesDarkGlass() {
        assertTrue(GlassChoice.isDarkGlass("auto", true));
        assertFalse(GlassChoice.isDarkGlass("auto", false));
        assertTrue(GlassChoice.isDarkGlass(GlassChoice.DARK, false));
        assertFalse(GlassChoice.isDarkGlass(GlassChoice.LIGHT, true));
        assertTrue(GlassChoice.isDarkGlass(null, true));
    }

    @Test
    public void myPresetRoundTrips() {
        assertNull(GlassPreset.myPreset(null));
        GlassSetting.SHINE.write(null, 30);
        GlassChoice.ROUND_ENDS.write(null, "corners");
        GlassChoice.TINT.write(null, GlassChoice.DARK);
        LabelsSetting.setMode(null, LabelsMode.SELECTED);
        FloatingBarSetting.HEIGHT.write(null, 20);
        final Map<String, String> saved = GlassPreset.current(null);
        assertEquals(GlassPreset.CUSTOM_TITLE, GlassPreset.summary(null));

        GlassPreset.saveMyPreset(null);
        assertEquals(GlassPreset.MY_PRESET_TITLE, GlassPreset.summary(null));
        assertEquals(saved, GlassPreset.myPreset(null));

        GlassPreset.DEFAULT.apply(null);
        assertEquals("Default", GlassPreset.summary(null));

        GlassPreset.apply(null, GlassPreset.myPreset(null));
        assertEquals(GlassPreset.MY_PRESET_TITLE, GlassPreset.summary(null));
        assertEquals(30, GlassSetting.SHINE.read(null));
        assertFalse(GlassChoice.hasRoundEnds(null));
        assertEquals(LabelsMode.SELECTED, LabelsSetting.mode(null));
        assertEquals(80, FloatingBarSetting.HEIGHT.value(null));

        GlassPreset.removeMyPreset(null);
        assertNull(GlassPreset.myPreset(null));
        assertEquals(GlassPreset.CUSTOM_TITLE, GlassPreset.summary(null));
    }

    @Test
    public void myPresetEncodingDropsUnknownAndMalformedPairs() {
        final Map<String, String> look = GlassPreset.IOS.look();
        assertEquals(look, GlassPreset.decode(GlassPreset.encode(look)));
        assertNull(GlassPreset.decode(null));
        assertNull(GlassPreset.decode(""));
        assertNull(GlassPreset.decode("unknown=1;;=2;broken"));
        final Map<String, String> one = GlassPreset.decode("unknown=1;" + GlassSetting.SHINE.key() + "=40;broken");
        assertEquals(1, one.size());
        assertEquals("40", one.get(GlassSetting.SHINE.key()));

        // A saved preset with fewer values sets the others to their defaults.
        GlassSetting.OPACITY.write(null, 10);
        GlassPreset.apply(null, one);
        assertEquals(40, GlassSetting.SHINE.read(null));
        assertEquals(GlassConfig.TINT_OPACITY_PERCENT, GlassSetting.OPACITY.read(null));
        assertTrue(GlassPreset.same(GlassPreset.current(null), one));
    }

    @Test
    public void labelsModesParseAndDecide() {
        for (LabelsMode mode : LabelsMode.values()) {
            assertEquals(mode, LabelsMode.parse(mode.saved));
        }
        assertNull(LabelsMode.parse("bogus"));
        assertNull(LabelsMode.parse(null));
        assertEquals(LabelsSetting.ALWAYS, LabelsMode.ALWAYS.saved);
        assertEquals(LabelsSetting.SELECTED, LabelsMode.SELECTED.saved);
        assertEquals(LabelsSetting.NONE, LabelsMode.NONE.saved);
        assertEquals(LabelsMode.NONE, LabelsSetting.resolve(null, true));
        assertEquals(LabelsMode.ALWAYS, LabelsSetting.resolve(null, false));
        assertEquals(LabelsMode.SELECTED, LabelsSetting.resolve("selected", true));
        assertEquals(LabelsMode.ALWAYS, LabelsSetting.resolve("bogus", true));
        assertTrue(LabelsMode.SELECTED.showsLabels());
        assertTrue(LabelsMode.SELECTED.showsLabel(true));
        assertFalse(LabelsMode.SELECTED.showsLabel(false));
        assertTrue(LabelsMode.ALWAYS.showsLabel(false));
        assertFalse(LabelsMode.NONE.showsLabel(true));
        assertEquals(-1, LabelsMode.ALWAYS.materialMode());
        assertEquals(0, LabelsMode.SELECTED.materialMode());
        assertEquals(GlassConfig.LABEL_VISIBILITY_UNLABELED, LabelsMode.NONE.materialMode());
        assertEquals(NavigationBarPage.LABELS_MODE_TITLES.length, LabelsMode.values().length);

        LabelsSetting.setMode(null, LabelsMode.SELECTED);
        assertEquals("selected", this.preferences.getString(LabelsSetting.key(), null));
        assertTrue(LabelsSetting.isShown(null));
    }

    @Test
    public void newLookKeysAreDistinct() {
        final Set<String> keys = new HashSet<>();
        for (GlassPreset.Entry entry : GlassPreset.entries()) {
            assertTrue(entry.key(), keys.add(entry.key()));
        }
        assertTrue(keys.add(GlassPreset.myPresetKey()));
        for (SelectionSetting selection : SelectionSetting.values()) {
            assertTrue(selection.key(), keys.add(selection.key()));
        }
    }

    @Test
    public void resetRestoresTheNewLookValues() {
        GlassPreset.IOS.apply(null);
        GlassChoice.TINT.write(null, GlassChoice.LIGHT);
        GlassChoice.ROUND_ENDS.write(null, "corners");
        LabelsSetting.setMode(null, LabelsMode.SELECTED);
        GlassPreset.saveMyPreset(null);

        NavigationBarPage.resetAll(null);

        assertEquals("Default", GlassPreset.summary(null));
        assertTrue(GlassPreset.myPreset(null) != null);
    }

    @Test
    public void beforeAndroid12TheBarStartsSolidWithoutBlur() {
        for (int sdk : new int[] { 23, 26, 29, 30 }) {
            GlassUnits.testSdk = sdk;
            assertTrue(GlassUnits.drawsSolid());
            // Frosted is still the saved default, but there is nothing to frost with.
            assertEquals(GlassChoice.FROSTED, GlassChoice.STYLE.read(null));
            assertFalse(GlassChoice.isFrosted(null));
            assertEquals(0, GlassSetting.blurStrengthDp(null));
            assertEquals(255, GlassSetting.tintAlpha(null));
            assertEquals("Default", GlassPreset.summary(null));
        }
        GlassSetting.BLUR_RADIUS.write(null, 25);
        GlassChoice.STYLE.write(null, GlassChoice.FROSTED);
        assertEquals("a saved blur is not used either", 0, GlassSetting.blurStrengthDp(null));
        GlassUnits.testSdk = 31;
        assertEquals("and works again after an Android update", 25, GlassSetting.blurStrengthDp(null));
    }

    @Test
    public void beforeAndroid12BarOpacityStillWorks() {
        GlassUnits.testSdk = 30;
        GlassSetting.OPACITY.write(null, 40);
        assertEquals(102, GlassSetting.tintAlpha(null));
        NavigationBarPage.resetAll(null);
        assertEquals(255, GlassSetting.tintAlpha(null));
    }

    @Test
    public void beforeAndroid12OnlyPresetsWithoutBlurAreOffered() {
        GlassUnits.testSdk = 30;
        assertEquals(Arrays.asList("Default", "Material"), GlassPreset.titles());
        for (GlassPreset preset : GlassPreset.offered()) {
            preset.apply(null);
            assertEquals(preset.title(), GlassPreset.summary(null));
            assertEquals(255, GlassSetting.tintAlpha(null));
        }
    }

    @Test
    public void fromAndroid12TheGlassLookIsUnchanged() {
        for (int sdk : new int[] { 31, 32, 33, 36 }) {
            GlassUnits.testSdk = sdk;
            assertFalse(GlassUnits.drawsSolid());
            assertTrue(GlassChoice.isFrosted(null));
            assertEquals(GlassConfig.BLUR_STRENGTH_DP, GlassSetting.blurStrengthDp(null));
            assertEquals(GlassConfig.TINT_ALPHA, GlassSetting.tintAlpha(null));
            assertEquals(Arrays.asList(GlassPreset.values()), GlassPreset.offered());
            assertEquals(Arrays.asList("Default", "iOS", "Clear", "Solid", "Material"), GlassPreset.titles());
        }
    }

    /** A synchronous in-memory SharedPreferences. */
    private static final class MemoryPreferences implements SharedPreferences {
        final Map<String, Object> values = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(this.values);
        }

        @Override
        public String getString(String key, String defValue) {
            Object value = this.values.get(key);
            return value != null ? (String) value : defValue;
        }

        @Override
        public Set<String> getStringSet(String key, Set<String> defValues) {
            return defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object value = this.values.get(key);
            return value != null ? (Integer) value : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            return defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            return defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object value = this.values.get(key);
            return value != null ? (Boolean) value : defValue;
        }

        @Override
        public boolean contains(String key) {
            return this.values.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new Editor() {
                @Override
                public Editor putString(String key, String value) {
                    MemoryPreferences.this.values.put(key, value);
                    return this;
                }

                @Override
                public Editor putStringSet(String key, Set<String> values) {
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) {
                    MemoryPreferences.this.values.put(key, value);
                    return this;
                }

                @Override
                public Editor putLong(String key, long value) {
                    return this;
                }

                @Override
                public Editor putFloat(String key, float value) {
                    return this;
                }

                @Override
                public Editor putBoolean(String key, boolean value) {
                    MemoryPreferences.this.values.put(key, value);
                    return this;
                }

                @Override
                public Editor remove(String key) {
                    MemoryPreferences.this.values.remove(key);
                    return this;
                }

                @Override
                public Editor clear() {
                    MemoryPreferences.this.values.clear();
                    return this;
                }

                @Override
                public boolean commit() {
                    return true;
                }

                @Override
                public void apply() {
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }
    }
    @Test
    public void widthGoesBelowZeroAndPositionsAreStoredValues() {
        assertEquals(-GlassConfig.WIDTH_NARROW_STEPS, FloatingBarSetting.WIDTH.min());
        assertEquals(GlassConfig.WIDTH_STEPS, FloatingBarSetting.WIDTH.max());
        FloatingBarSetting.WIDTH.write(null, -10);
        assertEquals(-10, FloatingBarSetting.WIDTH.read(null));
        assertEquals(-10, FloatingBarSetting.WIDTH.value(null));
        assertEquals(-10, this.preferences.getInt(FloatingBarSetting.WIDTH.key(), 0));
        FloatingBarSetting.WIDTH.write(null, -99);
        assertEquals(-GlassConfig.WIDTH_NARROW_STEPS, FloatingBarSetting.WIDTH.read(null));
        assertEquals("-100%", FloatingBarSetting.WIDTH.label(-GlassConfig.WIDTH_NARROW_STEPS));
        assertEquals("0%", FloatingBarSetting.WIDTH.label(0));
        assertEquals("50%", FloatingBarSetting.WIDTH.label(25));
        for (FloatingBarSetting setting : FloatingBarSetting.values()) {
            if (setting != FloatingBarSetting.WIDTH) {
                assertEquals(setting + " min", 0, setting.min());
            }
        }
    }
}
