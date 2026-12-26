/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.util.ReflectionHelpers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class AmoledBlackTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    /** Pinterest's sema_color_background_elevation at night, the bar's warm gray. */
    private static final int ELEVATION = 0xFF33332E;
    /** A pin page's own dark gray, which the strip behind the gesture handle takes there. */
    private static final int PAGE = 0xFF18181B;
    /** Pinterest's sema_color_background_secondary at night, the See more and See less cards' gray. */
    private static final int SECONDARY = 0xFF494943;
    /** The same color at night in 14.42.0's deniminkhc theme, a 40% gray the sheet shows through. */
    private static final int SEE_THROUGH_SECONDARY = 0x66A1A1AF;
    /** The reactions header's gray on a video pin's comments in 14.42.0. */
    private static final int REACTIONS = 0xFF222226;
    /** navigation_bar_background's id in 14.39.0. A sheet's fills use 1 to 3. */
    private static final int STRIP = 0x7f0a0dae;

    @After public void restore() {
        PauseForTests.resume();
        Settings.BLACK_BOTTOM_BAR.resetToDefault();
        Settings.BLACK_GESTURE_STRIP.resetToDefault();
        Settings.TRANSPARENT_GESTURE_BAR.resetToDefault();
        Settings.TRANSPARENT_STATUS_BAR.resetToDefault();
        AmoledPinPage.pinWindowTopForTests = -1;
        Settings.BLACK_COMMENTS.resetToDefault();
        Settings.BLACK_PIN_MENU.resetToDefault();
        Settings.BLACK_SAVE_SHEET.resetToDefault();
        Settings.BLACK_SHEETS.resetToDefault();
        Settings.BLACK_BOARDS.resetToDefault();
        Settings.BLACK_TOASTS.resetToDefault();
        Settings.BLACK_BUTTONS.resetToDefault();
        HookStatus.clear();
        AmoledBottomBar.tabRoot = -1;
        AmoledBottomBar.searchText = -1;
        AmoledBottomBar.searchContainer = -1;
        AmoledStrip.gestureStrip = -1;
        AmoledLaunch.launchLogo = -1;
        AmoledSystemBars.statusStrip = -1;
        AmoledPinPage.pinFrame = -1;
        AmoledPinPage.pinContainer = -1;
        AmoledPinPage.pinList = -1;
        AmoledPinPage.pinScroller = -1;
        AmoledPinPage.pinTopBar = -1;
        AmoledPinPage.pinGradient = -1;
        AmoledPinPage.pinOverflowStub = -1;
        AmoledPinPage.pinOverflow = -1;
        AmoledBoards.headerImage = -1;
        AmoledBoards.headerBlur = -1;
    }

    /** Pinterest's button grays over black go to Black buttons; colors, white and none don't. */
    @Test public void onlyDarkGraysCountAsButtonGrays() {
        assertTrue("night secondary gray", AmoledGrays.darkGray(0x4D72727E));
        assertTrue("an opaque dark gray", AmoledGrays.darkGray(0xFF333333));
        assertTrue(AmoledGrays.darkGray(SECONDARY));
        assertFalse("red", AmoledGrays.darkGray(0xFFE60023));
        assertFalse("a dark red", AmoledGrays.darkGray(0xFF661010));
        assertFalse("white", AmoledGrays.darkGray(0xFFFFFFFF));
        assertFalse("light gray", AmoledGrays.darkGray(0xFFE9E9E9));
        assertFalse("none", AmoledGrays.darkGray(0x00000000));
    }

    /** A search guide like Pinterest's: its fill a shape of its own, under an outline in a layer when [outlined]. */
    private static LinearLayout searchGuide(boolean night, int fill, boolean outlined) {
        Context base = RuntimeEnvironment.getApplication();
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.uiMode = (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO)
                | (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        LinearLayout guide = new LinearLayout(base.createConfigurationContext(configuration));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(ColorStateList.valueOf(fill));
        shape.setCornerRadius(48f);
        if (!outlined) {
            guide.setBackground(shape);
            return guide;
        }
        GradientDrawable outline = new GradientDrawable();
        outline.setStroke(2, Color.WHITE);
        guide.setBackground(new LayerDrawable(new Drawable[] {shape, outline}));
        return guide;
    }

    private static int guideFill(View guide) {
        Drawable background = guide.getBackground();
        if (background instanceof LayerDrawable) background = ((LayerDrawable) background).getDrawable(0);
        return ((GradientDrawable) background).getColor().getDefaultColor();
    }

    /**
     * #48: the chips over search results, Filter among them, fill a shape of their own with
     * Pinterest's secondary gray, solid or see-through by theme. With Black buttons on in dark mode
     * that fill turns pure black, which the levels curve alone doesn't reach, under an outline too. A picked chip's light fill, a colored chip, a gradient and light mode keep their look,
     * and off or Pause give the gray back on the chip's next look.
     */
    @Test public void blackButtonsTurnTheSearchChipsBlack() {
        LinearLayout filter = searchGuide(true, SECONDARY, false);
        AmoledBlack.searchGuide(filter);
        assertEquals("off, Pinterest's gray", SECONDARY, guideFill(filter));

        Settings.BLACK_BUTTONS.save(true);
        AmoledBlack.searchGuide(filter);
        assertEquals(Color.BLACK, guideFill(filter));
        assertEquals("the pressed state goes through the same curve", Color.BLACK,
                ((GradientDrawable) filter.getBackground()).getColor().getColorForState(new int[] {android.R.attr.state_pressed}, 0));
        assertTrue(String.join("\n", HookStatus.report()).contains("search guide tinted black"));
        LinearLayout outlined = searchGuide(true, SEE_THROUGH_SECONDARY, true);
        AmoledBlack.searchGuide(outlined);
        assertEquals("under an outline", Color.BLACK, guideFill(outlined));

        LinearLayout picked = searchGuide(true, 0xFFE9E9E9, false);
        AmoledBlack.searchGuide(picked);
        assertEquals("a picked chip's light fill stays", 0xFFE9E9E9, guideFill(picked));
        LinearLayout colored = searchGuide(true, 0xFF2B6E5A, false);
        AmoledBlack.searchGuide(colored);
        assertEquals("a colored chip stays", 0xFF2B6E5A, guideFill(colored));
        LinearLayout gradient = searchGuide(true, SECONDARY, false);
        ((GradientDrawable) gradient.getBackground()).setColors(new int[] {0xFF333333, 0xFF444444});
        AmoledBlack.searchGuide(gradient);
        assertArrayEquals("a gradient stays", new int[] {0xFF333333, 0xFF444444},
                ((GradientDrawable) gradient.getBackground()).getColors());
        LinearLayout day = searchGuide(false, SECONDARY, false);
        AmoledBlack.searchGuide(day);
        assertEquals("light mode stays", SECONDARY, guideFill(day));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        AmoledBlack.searchGuide(outlined);
        assertEquals("paused gives the gray back", SEE_THROUGH_SECONDARY, guideFill(outlined));
        PauseForTests.resume();
        Settings.BLACK_BUTTONS.save(false);
        AmoledBlack.searchGuide(filter);
        assertEquals("off gives the gray back", SECONDARY, guideFill(filter));
    }

    /** Pinterest's opaque scrim gray at night on a Galaxy S22, a Refine your search row's fill (14.45.0). */
    private static final int SCRIM = 0xFF3A3A36;
    /** Pinterest's subtle gray at night on a Galaxy S22, the settings account card's fill (14.45.0). */
    private static final int SUBTLE = 0xFF242421;

    private static Context themed(boolean night) {
        Context base = RuntimeEnvironment.getApplication();
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.uiMode = (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO)
                | (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        return base.createConfigurationContext(configuration);
    }

    /**
     * #48: each "Refine your search" row is a shape every row shares from one resource. With Black
     * buttons on in dark mode the row's own copy turns pure black and the rows Pinterest hasn't
     * handed over keep the shared gray. Off, Pause and light mode give the gray back on the row's
     * next layout, and a colored or gradient fill keeps its look.
     */
    @Test public void blackButtonsTurnTheRefineYourSearchRowsBlack() {
        GradientDrawable resource = new GradientDrawable();
        resource.setColor(ColorStateList.valueOf(SCRIM));
        resource.setCornerRadius(24f);
        LinearLayout row = new LinearLayout(themed(true));
        row.setBackground(resource.getConstantState().newDrawable());
        LinearLayout other = new LinearLayout(themed(true));
        other.setBackground(resource.getConstantState().newDrawable());
        AmoledBlack.searchBubble(row);
        assertEquals("off, Pinterest's gray", SCRIM, guideFill(row));

        Settings.BLACK_BUTTONS.save(true);
        row.layout(0, 0, 320, 96);
        assertEquals("the next layout paints it", Color.BLACK, guideFill(row));
        assertEquals("a row not handed over keeps the shared gray", SCRIM, guideFill(other));
        assertTrue(String.join("\n", HookStatus.report()).contains("search bubble tinted black"));
        LinearLayout built = new LinearLayout(themed(true));
        built.setBackground(resource.getConstantState().newDrawable());
        AmoledBlack.searchBubble(built);
        assertEquals("a row built with the switch on", Color.BLACK, guideFill(built));
        assertEquals("the resource keeps its gray", SCRIM, resource.getColor().getDefaultColor());

        LinearLayout colored = new LinearLayout(themed(true));
        GradientDrawable green = new GradientDrawable();
        green.setColor(0xFF2B6E5A);
        colored.setBackground(green);
        AmoledBlack.searchBubble(colored);
        assertEquals("a colored row stays", 0xFF2B6E5A, guideFill(colored));
        LinearLayout gradient = new LinearLayout(themed(true));
        GradientDrawable blend = new GradientDrawable();
        blend.setColors(new int[] {0xFF333333, 0xFF444444});
        gradient.setBackground(blend);
        AmoledBlack.searchBubble(gradient);
        assertArrayEquals("a gradient stays", new int[] {0xFF333333, 0xFF444444}, blend.getColors());
        LinearLayout day = new LinearLayout(themed(false));
        day.setBackground(resource.getConstantState().newDrawable());
        AmoledBlack.searchBubble(day);
        assertEquals("light mode stays", SCRIM, guideFill(day));

        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        row.layout(0, 0, 320, 97);
        assertEquals("paused gives the gray back", SCRIM, guideFill(row));
        PauseForTests.resume();
        row.layout(0, 0, 320, 98);
        assertEquals(Color.BLACK, guideFill(row));
        Settings.BLACK_BUTTONS.save(false);
        built.layout(0, 0, 320, 96);
        assertEquals("off gives the gray back", SCRIM, guideFill(built));
    }

    /**
     * #48: the account card at the top of Pinterest's settings takes a black tint with Black
     * buttons on in dark mode, and off, Pause or light mode give back the tint it had on its next
     * layout. A card with no background is left alone.
     */
    @Test public void blackButtonsTurnTheSettingsAccountCardBlack() {
        View card = new View(themed(true));
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(SUBTLE);
        card.setBackground(fill);
        AmoledBlack.settingsCard(card);
        assertNull("off, Pinterest's own look", card.getBackgroundTintList());

        Settings.BLACK_BUTTONS.save(true);
        card.layout(0, 0, 320, 160);
        assertEquals(Color.BLACK, card.getBackgroundTintList().getDefaultColor());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        card.layout(0, 0, 320, 161);
        assertNull("paused gives its look back", card.getBackgroundTintList());
        PauseForTests.resume();
        AmoledBlack.settingsCard(card);
        assertEquals(Color.BLACK, card.getBackgroundTintList().getDefaultColor());
        Settings.BLACK_BUTTONS.save(false);
        card.layout(0, 0, 320, 162);
        assertNull("off gives its look back", card.getBackgroundTintList());

        Settings.BLACK_BUTTONS.save(true);
        View day = new View(themed(false));
        day.setBackground(new GradientDrawable());
        AmoledBlack.settingsCard(day);
        assertNull("light mode stays", day.getBackgroundTintList());
        View bare = new View(themed(true));
        AmoledBlack.settingsCard(bare);
        assertNull("no background, nothing to tint", bare.getBackgroundTintList());
    }

    @Test public void separateTabsTintedGrayTurnBlackAndOffGivesTheTintBack() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledBottomBar.tabRoot = View.generateViewId();
        LinearLayout bar = bar(true);
        LinearLayout row = (LinearLayout) bar.getChildAt(0);
        row.setBackground(null);
        View pill = tab(row, ELEVATION);
        View glass = tab(row, 0x8033332E);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, pill.getBackgroundTintList().getDefaultColor());
        assertEquals("the rounded shape under the tint stays", Color.WHITE,
                ((GradientDrawable) pill.getBackground()).getColor().getDefaultColor());
        assertEquals("a see-through tab keeps its look", 0x8033332E, glass.getBackgroundTintList().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        AmoledBlack.bottomBar(bar);
        assertEquals(ELEVATION, pill.getBackgroundTintList().getDefaultColor());
    }

    @Test public void aTabBuiltAfterTheBarsLastDrawTurnsBlackOnTheNextLayout() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledBottomBar.tabRoot = View.generateViewId();
        LinearLayout bar = bar(true);
        LinearLayout row = (LinearLayout) bar.getChildAt(0);
        AmoledBlack.bottomBar(bar);
        // Pinterest builds a tab on a navigation change. Only the row redraws, so the bar's draw hook doesn't run.
        View late = tab(row, ELEVATION);
        bar.layout(0, 0, 320, 64);
        assertEquals(Color.BLACK, late.getBackgroundTintList().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        bar.layout(0, 0, 320, 72);
        assertEquals("a layout pass with the switch off gives the tint back", ELEVATION, late.getBackgroundTintList().getDefaultColor());
    }

    @Test public void glassUnderTheBarWashesBlackAndOtherGlassKeepsItsColor() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        int wash = 0x80242421;
        LinearLayout bar = bar(true);
        FrameLayout tab = new FrameLayout(bar.getContext());
        View glass = new View(bar.getContext());
        tab.addView(glass);
        ((LinearLayout) bar.getChildAt(0)).addView(tab);
        assertEquals("a bar that hasn't drawn yet isn't known", wash, AmoledBlack.blurFill(glass, wash));
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, AmoledBlack.blurFill(glass, wash));
        assertEquals("glass anywhere else keeps Pinterest's wash", wash, AmoledBlack.blurFill(new View(bar.getContext()), wash));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals("Pause gives the wash back on the next frame", wash, AmoledBlack.blurFill(glass, wash));
        PauseForTests.resume();
        LinearLayout light = bar(false);
        View lightGlass = new View(light.getContext());
        light.addView(lightGlass);
        AmoledBlack.bottomBar(light);
        assertEquals("light mode is left alone", wash, AmoledBlack.blurFill(lightGlass, wash));
        Settings.BLACK_BOTTOM_BAR.save(false);
        assertEquals("off gives the wash back on the next frame", wash, AmoledBlack.blurFill(glass, wash));
    }

    @Test public void aSearchTabsPillTurnsBlackWhereverItKeepsItsFill() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledBottomBar.tabRoot = View.generateViewId();
        AmoledBottomBar.searchText = View.generateViewId();
        AmoledBottomBar.searchContainer = View.generateViewId();
        LinearLayout bar = bar(true);
        LinearLayout row = (LinearLayout) bar.getChildAt(0);
        GradientDrawable onPill = searchTab(row, false);
        GradientDrawable onContainer = searchTab(row, true);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, onPill.getColor().getDefaultColor());
        assertEquals(Color.BLACK, onContainer.getColor().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        AmoledBlack.bottomBar(bar);
        assertEquals(ELEVATION, onPill.getColor().getDefaultColor());
        assertEquals(ELEVATION, onContainer.getColor().getDefaultColor());
    }

    /**
     * Where the bar floats over the page and the phone doesn't blur, the pill is Pinterest's
     * searchfield_bg_transparent, a shape filled with its half see-through wash. On an API 36
     * emulator it stayed gray over the page beside a black Home and Saved.
     */
    @Test public void aSearchTabsSeeThroughPillTurnsBlackAndOffGivesItsWashBack() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledBottomBar.tabRoot = View.generateViewId();
        AmoledBottomBar.searchText = View.generateViewId();
        AmoledBottomBar.searchContainer = View.generateViewId();
        int wash = 0x80242421;
        LinearLayout bar = bar(true);
        LinearLayout row = (LinearLayout) bar.getChildAt(0);
        GradientDrawable onPill = searchTab(row, false);
        onPill.setColor(wash);
        GradientDrawable onContainer = searchTab(row, true);
        onContainer.setColor(wash);
        GradientDrawable underGlass = searchTab(row, false);
        underGlass.setColor(Color.TRANSPARENT);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, onPill.getColor().getDefaultColor());
        assertEquals(Color.BLACK, onContainer.getColor().getDefaultColor());
        assertEquals("a pill with no fill of its own was given one", Color.TRANSPARENT, underGlass.getColor().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        AmoledBlack.bottomBar(bar);
        assertEquals(wash, onPill.getColor().getDefaultColor());
        assertEquals(wash, onContainer.getColor().getDefaultColor());
    }

    /**
     * #48, Galaxy S22 on 14.45.0: after a pin's menu closed, the bar's tabs went back to Pinterest's
     * gray, and on search results the search pill kept its #242421 beside a black Home. Pinterest
     * tints a tab again and fills the pill again without the bar drawing or laying out, since only
     * the view that changed redraws. The bar's next frame turns them black, and off or on while the
     * bar is on show takes effect on the next frame too.
     */
    @Test public void aTabOrPillPinterestRestylesWithoutTheBarDrawingTurnsBlackOnTheNextFrame() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledBottomBar.tabRoot = View.generateViewId();
        AmoledBottomBar.searchText = View.generateViewId();
        AmoledBottomBar.searchContainer = View.generateViewId();
        LinearLayout bar = bar(true);
        LinearLayout row = (LinearLayout) bar.getChildAt(0);
        View profile = tab(row, ELEVATION);
        GradientDrawable pill = searchTab(row, false);
        FrameLayout window = window(bar);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, profile.getBackgroundTintList().getDefaultColor());
        assertEquals(Color.BLACK, pill.getColor().getDefaultColor());
        profile.setBackgroundTintList(ColorStateList.valueOf(SUBTLE));
        pill.setColor(SUBTLE);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("a tab Pinterest tinted again", Color.BLACK, profile.getBackgroundTintList().getDefaultColor());
        assertEquals("a pill Pinterest filled again", Color.BLACK, pill.getColor().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("off gives back the gray Pinterest gave last", SUBTLE, profile.getBackgroundTintList().getDefaultColor());
        assertEquals(SUBTLE, pill.getColor().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(true);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("on with the bar on show", Color.BLACK, profile.getBackgroundTintList().getDefaultColor());
        assertEquals(Color.BLACK, pill.getColor().getDefaultColor());
    }

    /**
     * #31 and #48, Galaxy S22 on 14.45.0: with Black Save to sheet on, a board with fewer than three
     * pins kept Pinterest's #494943 in its tile's empty cover slots, and the Profile tile kept it
     * too. Pinterest binds a tile as the list scrolls, with no layout pass of the sheet, and its
     * rounded image view turns the gray it's given into a small bitmap. The Profile tile is drawn
     * by Compose with no fill on a view.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theSaveSheetsEmptySlotsAndProfileTileTurnBlackOnTheNextFrameAndOffGivesTheGrayBack() {
        Settings.BLACK_SAVE_SHEET.save(true);
        FrameLayout root = sheet(true, "draggable_sheet");
        FrameLayout list = new FrameLayout(root.getContext());
        root.addView(list);
        BoardRep tile = new BoardRep(root.getContext());
        FrameLayout cover = new FrameLayout(root.getContext());
        tile.addView(cover);
        List<WebImageView> slots = new ArrayList<>();
        for (int index = 0; index < 3; index++) {
            WebImageView slot = new WebImageView(root.getContext());
            slot.setBackgroundColor(SECONDARY);
            cover.addView(slot);
            slots.add(slot);
        }
        Drawable picture = new ColorDrawable(0xFF3366AA);
        slots.get(0).setImageDrawable(picture);
        View badge = new View(root.getContext());
        badge.setBackgroundColor(SECONDARY);
        tile.addView(badge);
        list.addView(tile);
        BoardPickerProfileSaveRowView profile = new BoardPickerProfileSaveRowView(root.getContext());
        list.addView(profile);
        Robolectric.buildActivity(Activity.class).setup().get().setContentView(root);
        AmoledBlack.saveSheet(root);
        root.getViewTreeObserver().dispatchOnPreDraw();
        for (WebImageView slot : slots) assertEquals("an empty slot turns black", Color.BLACK, shown(slot));
        assertSame("a slot's picture stays", picture, slots.get(0).getDrawable());
        assertEquals("a gray outside the cover stays", SECONDARY, color(badge));
        assertEquals(View.LAYER_TYPE_HARDWARE, profile.getLayerType());
        ColorMatrix levels = levelsOf(profile);
        assertEquals("the Profile tile's gray goes black", Color.BLACK, throughLevels(levels, SECONDARY));
        assertEquals("its icon, label and check box stay white", Color.WHITE, throughLevels(levels, Color.WHITE));
        // Pinterest binds the tile to another board as the list scrolls.
        slots.get(1).setBackgroundColor(SECONDARY);
        assertEquals(SECONDARY, shown(slots.get(1)));
        root.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("a slot bound again turns black on the next frame", Color.BLACK, shown(slots.get(1)));
        Drawable settled = slots.get(1).getBackground();
        root.getViewTreeObserver().dispatchOnPreDraw();
        assertSame("a black slot isn't swapped again on every frame", settled, slots.get(1).getBackground());
        Settings.BLACK_SAVE_SHEET.save(false);
        root.getViewTreeObserver().dispatchOnPreDraw();
        for (WebImageView slot : slots) assertEquals("off gives the gray back", SECONDARY, shown(slot));
        assertEquals(View.LAYER_TYPE_NONE, profile.getLayerType());

        Settings.BLACK_SAVE_SHEET.save(true);
        FrameLayout light = sheet(false, "draggable_sheet");
        BoardRep lightTile = new BoardRep(light.getContext());
        WebImageView lightSlot = new WebImageView(light.getContext());
        lightSlot.setBackgroundColor(0xFFE9E9E9);
        lightTile.addView(lightSlot);
        light.addView(lightTile);
        Robolectric.buildActivity(Activity.class).setup().get().setContentView(light);
        AmoledBlack.saveSheet(light);
        light.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("light mode is left alone", 0xFFE9E9E9, shown(lightSlot));
    }

    /** Stands in for Pinterest's board tile, which is known by its name. */
    private static final class BoardRep extends FrameLayout {
        BoardRep(Context context) {
            super(context);
        }
    }

    /**
     * Stands in for Pinterest's rounded image view as a board tile's cover makes it (14.45.0): any
     * plain color it's given as a background becomes a small rounded bitmap of that color.
     */
    private static final class WebImageView extends ImageView {
        WebImageView(Context context) {
            super(context);
        }

        @Override public void setBackground(Drawable background) {
            if (!(background instanceof ColorDrawable)) {
                super.setBackground(background);
                return;
            }
            Bitmap small = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888);
            small.eraseColor(((ColorDrawable) background).getColor());
            super.setBackground(new BitmapDrawable(getResources(), small));
        }
    }

    /** Stands in for the Save to sheet's Profile tile, a Compose view known by its name. */
    private static final class BoardPickerProfileSaveRowView extends FrameLayout {
        BoardPickerProfileSaveRowView(Context context) {
            super(context);
        }
    }

    /** The color a cover slot shows where no picture covers it. */
    private static int shown(View slot) {
        return ((BitmapDrawable) slot.getBackground()).getBitmap().getPixel(0, 0);
    }

    /** The levels the view's layer is drawn through. */
    private static ColorMatrix levelsOf(View view) {
        Paint paint = ReflectionHelpers.getField(view, "mLayerPaint");
        ColorMatrix levels = new ColorMatrix();
        ((ColorMatrixColorFilter) paint.getColorFilter()).getColorMatrix(levels);
        return levels;
    }

    /** [color] as the levels draw it. */
    private static int throughLevels(ColorMatrix levels, int color) {
        float[] matrix = levels.getArray();
        int[] in = {Color.red(color), Color.green(color), Color.blue(color), Color.alpha(color)};
        int[] out = new int[4];
        for (int channel = 0; channel < 4; channel++) {
            float sum = matrix[channel * 5 + 4];
            for (int from = 0; from < 4; from++) sum += matrix[channel * 5 + from] * in[from];
            out[channel] = Math.max(0, Math.min(255, Math.round(sum)));
        }
        return Color.argb(out[3], out[0], out[1], out[2]);
    }

    /**
     * #56, OnePlus Nord CE4: with the bar black, the strip behind the gesture handle and the
     * window's own navigation band turned black with it, so after a relaunch the whole bottom of
     * the screen was black instead of only the tab tray. The bar's draws, its layout passes and the
     * frames after them leave both at Pinterest's color, a strip added late included.
     */
    @Test public void aBlackBarLeavesTheStripAndTheWindowsBandAtPinterestsColor() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        GradientDrawable row = rowFill(bar);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        View band = new View(bar.getContext());
        band.setId(android.R.id.navigationBarBackground);
        band.setBackgroundColor(0xFF222226);
        window.addView(band);
        for (int frame = 0; frame < 12; frame++) {
            AmoledBlack.bottomBar(bar);
            bar.layout(0, 0, 320, 80 + frame);
            window.getViewTreeObserver().dispatchOnPreDraw();
        }
        assertEquals("the tray itself turns black", Color.BLACK, row.getColor().getDefaultColor());
        assertEquals("the bar painted the strip behind the gesture handle", PAGE, color(strip));
        assertEquals("the bar painted the window's navigation band", 0xFF222226, color(band));
        View late = new View(bar.getContext());
        window.removeView(strip);
        late.setId(STRIP);
        late.setBackgroundColor(PAGE);
        window.addView(late);
        AmoledBlack.bottomBar(bar);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("a strip added after the bar's first draw turned black", PAGE, color(late));
    }

    /**
     * #48 asked for no gray strip at the bottom at all, and #56 for only the tray of tabs. The strip
     * has a switch of its own: on, the strip and the window's band over it turn black with the
     * bar's draws and stay black when Pinterest colors them again; off gives their color back.
     */
    @Test @Config(qualifiers = "night")
    public void theStripSwitchTurnsTheStripAndTheWindowsBandBlackAndOffGivesThemBack() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        GradientDrawable row = rowFill(bar);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        View band = new View(bar.getContext());
        band.setId(android.R.id.navigationBarBackground);
        band.setBackgroundColor(0xFF222226);
        window.addView(band);
        AmoledBlack.bottomBar(bar);
        assertEquals("the bar's own switch is off", ELEVATION, row.getColor().getDefaultColor());
        assertEquals(Color.BLACK, color(strip));
        assertEquals(Color.BLACK, color(band));
        // Pinterest colors both again as pages change.
        strip.setBackgroundColor(PAGE);
        band.setBackgroundColor(0xFF222226);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, color(strip));
        assertEquals(Color.BLACK, color(band));
        Settings.BLACK_GESTURE_STRIP.save(false);
        AmoledBlack.bottomBar(bar);
        assertEquals(PAGE, color(strip));
        assertEquals(0xFF222226, color(band));
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("the switch is off and the strip turned black anyway", PAGE, color(strip));
        assertEquals("the switch is off and the band turned black anyway", 0xFF222226, color(band));
    }

    @Test @Config(qualifiers = "night")
    public void aStripAddedAfterTheBarsFirstDrawStillTurnsBlackWithTheStripSwitch() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        window.removeView(window.findViewById(STRIP));
        AmoledBlack.bottomBar(bar);
        View late = new View(bar.getContext());
        late.setId(STRIP);
        late.setBackgroundColor(PAGE);
        window.addView(late);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, color(late));
    }

    /** With both on, the page showing through behind the gesture handle wins. */
    @Test @Config(qualifiers = "night")
    public void transparentGestureBarWinsOverTheStripSwitch() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        View strip = window(bar).findViewById(STRIP);
        AmoledBlack.bottomBar(bar);
        assertEquals(PAGE, color(strip));
    }

    @Test public void theStripSwitchLeavesTheStripInLightMode() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(false);
        View strip = window(bar).findViewById(STRIP);
        AmoledBlack.bottomBar(bar);
        assertEquals(PAGE, color(strip));
    }

    /** Pinterest's main screen, which the extension tells apart by its simple name. */
    public static final class MainActivity extends Activity {}

    /** The gray the window gives its own navigation bar band as Pinterest starts. */
    private static final int STARTING_BAND = 0xFF222226;

    /** A screen just started, its window holding the strip behind the gesture handle and its own band, both gray, and no bar yet. */
    private static <T extends Activity> T starting(Class<T> screen) {
        T activity = Robolectric.buildActivity(screen).setup().get();
        FrameLayout content = new FrameLayout(activity);
        View strip = new View(activity);
        strip.setId(STRIP);
        strip.setBackgroundColor(PAGE);
        content.addView(strip);
        View band = new View(activity);
        band.setId(android.R.id.navigationBarBackground);
        band.setBackgroundColor(STARTING_BAND);
        content.addView(band);
        activity.setContentView(content);
        return activity;
    }

    private static View root(Activity activity) {
        return activity.getWindow().getDecorView();
    }

    private static void nextFrame(Activity activity) {
        root(activity).getViewTreeObserver().dispatchOnPreDraw();
    }

    /**
     * #48, Galaxy S25: the bar's first frame takes about a second on a cold start, and until then
     * the bottom of the screen was Pinterest's gray. With Black gesture strip on, the main screen's
     * bands are black from its first frame and stay black once the bar draws.
     */
    @Test @Config(qualifiers = "night")
    public void theMainScreensBandsAreBlackFromItsFirstFrameWithTheStripSwitch() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity main = starting(MainActivity.class);
        View strip = root(main).findViewById(STRIP), band = root(main).findViewById(android.R.id.navigationBarBackground);
        AmoledBlack.mainScreenStarting(main);
        nextFrame(main);
        assertEquals(Color.BLACK, color(band));
        assertEquals(Color.BLACK, color(strip));
        // Pinterest colors the window again before its bar draws.
        band.setBackgroundColor(STARTING_BAND);
        nextFrame(main);
        assertEquals("gray again before the bar drew", Color.BLACK, color(band));
        LinearLayout bar = bar(true);
        ((FrameLayout) strip.getParent()).addView(bar);
        AmoledBlack.bottomBar(bar);
        nextFrame(main);
        assertEquals(Color.BLACK, color(band));
        assertEquals(Color.BLACK, color(strip));
        Settings.BLACK_GESTURE_STRIP.save(false);
        AmoledBlack.bottomBar(bar);
        nextFrame(main);
        assertEquals(PAGE, color(strip));
        assertEquals(STARTING_BAND, color(band));
    }

    /** A main screen that never shows a bar, like signing in, stops being watched once the hold runs out. */
    @Test @Config(qualifiers = "night")
    public void theStartHoldEndsAndTheBandsKeepersCarryOn() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity main = starting(MainActivity.class);
        View band = root(main).findViewById(android.R.id.navigationBarBackground);
        AmoledBlack.mainScreenStarting(main);
        nextFrame(main);
        ShadowSystemClock.advanceBy(AmoledBlack.START_HOLD_MS + 1, TimeUnit.MILLISECONDS);
        nextFrame(main);
        band.setBackgroundColor(STARTING_BAND);
        nextFrame(main);
        assertEquals("the switch is still on", Color.BLACK, color(band));
        Settings.BLACK_GESTURE_STRIP.save(false);
        band.setBackgroundColor(STARTING_BAND);
        nextFrame(main);
        assertEquals("off, and the band turned black anyway", STARTING_BAND, color(band));
    }

    @Test @Config(qualifiers = "night")
    public void anotherScreenTheSwitchOffOrAPauseKeepsTheStartingGray() {
        AmoledStrip.gestureStrip = STRIP;
        Settings.BLACK_BOTTOM_BAR.save(true);
        MainActivity off = starting(MainActivity.class);
        AmoledBlack.mainScreenStarting(off);
        nextFrame(off);
        assertEquals("Black bottom bar alone", STARTING_BAND, color(root(off).findViewById(android.R.id.navigationBarBackground)));
        assertEquals(PAGE, color(root(off).findViewById(STRIP)));

        Settings.BLACK_GESTURE_STRIP.save(true);
        Activity other = starting(Activity.class);
        AmoledBlack.mainScreenStarting(other);
        nextFrame(other);
        assertEquals(STARTING_BAND, color(root(other).findViewById(android.R.id.navigationBarBackground)));
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        MainActivity seeThrough = starting(MainActivity.class);
        AmoledBlack.mainScreenStarting(seeThrough);
        nextFrame(seeThrough);
        assertEquals("Transparent gesture bar", STARTING_BAND, color(root(seeThrough).findViewById(android.R.id.navigationBarBackground)));
        Settings.TRANSPARENT_GESTURE_BAR.save(false);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        MainActivity paused = starting(MainActivity.class);
        AmoledBlack.mainScreenStarting(paused);
        nextFrame(paused);
        assertEquals("paused", STARTING_BAND, color(root(paused).findViewById(android.R.id.navigationBarBackground)));
    }

    /** splash_screen_animation_container's id in 14.46.0, the frame Pinterest animates its launch logo away in. */
    private static final int LAUNCH_LOGO = 0x7f0a14cd;
    /** The color of the frame Pinterest's launch logo sits on, its launch screen's background. */
    private static final int LOGO_FRAME = 0xFF111111;

    /** A main screen just started, with Pinterest's launch logo frame in its layout, hidden for now. */
    private static FrameLayout launchLogo(MainActivity main) {
        FrameLayout logo = new FrameLayout(main);
        logo.setId(LAUNCH_LOGO);
        logo.setBackgroundColor(LOGO_FRAME);
        logo.setVisibility(View.GONE);
        ((FrameLayout) root(main).findViewById(STRIP).getParent()).addView(logo, 0);
        return logo;
    }

    /**
     * #48, items 4 and 5: on a cold start Pinterest animates its logo away in a frame of its launch
     * screen's color, and the bands drawn over that frame showed as a line across the bottom of the
     * launch screen, black when painted and gray in Pinterest's own. While the logo shows they take
     * the frame's own color, the bar's first draws included, and turn black as it leaves.
     */
    @Test @Config(qualifiers = "night")
    public void theBandsWaitForTheLaunchLogoToLeave() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledLaunch.launchLogo = LAUNCH_LOGO;
        MainActivity main = starting(MainActivity.class);
        View strip = root(main).findViewById(STRIP), band = root(main).findViewById(android.R.id.navigationBarBackground);
        FrameLayout logo = launchLogo(main);
        AmoledBlack.mainScreenStarting(main);
        nextFrame(main);
        assertEquals("under Android's launch window, before the logo shows", Color.BLACK, color(band));
        logo.setVisibility(View.VISIBLE);
        nextFrame(main);
        assertEquals("under the launch logo", LOGO_FRAME, color(band));
        assertEquals("under the launch logo", LOGO_FRAME, color(strip));
        LinearLayout bar = bar(true);
        ((FrameLayout) strip.getParent()).addView(bar);
        AmoledBlack.bottomBar(bar);
        nextFrame(main);
        assertEquals("the bar drew under the launch logo", LOGO_FRAME, color(strip));
        assertEquals("the bar drew under the launch logo", LOGO_FRAME, color(band));
        logo.setVisibility(View.GONE);
        nextFrame(main);
        assertEquals(Color.BLACK, color(band));
        assertEquals(Color.BLACK, color(strip));
        logo.setVisibility(View.VISIBLE);
        nextFrame(main);
        assertEquals("the launch is over, so the frame showing again holds nothing", Color.BLACK, color(strip));
    }

    /** A launch logo Pinterest never hides holds the bands only so long. */
    @Test @Config(qualifiers = "night")
    public void aLaunchLogoLeftShowingHoldsTheBandsOnlySoLong() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledLaunch.launchLogo = LAUNCH_LOGO;
        MainActivity main = starting(MainActivity.class);
        View band = root(main).findViewById(android.R.id.navigationBarBackground);
        launchLogo(main).setVisibility(View.VISIBLE);
        AmoledBlack.mainScreenStarting(main);
        nextFrame(main);
        assertEquals(LOGO_FRAME, color(band));
        ShadowSystemClock.advanceBy(AmoledLaunch.LAUNCH_HOLD_MS + 1, TimeUnit.MILLISECONDS);
        nextFrame(main);
        assertEquals(Color.BLACK, color(band));
    }

    /**
     * #48, item 4: Android's launch screen hands over to Pinterest's logo, and the frame between
     * the two ended the launch, so the bands turned black across Pinterest's logo. The launch lasts
     * until Pinterest's own logo has come and gone. Under Android's screen the bands keep
     * Pinterest's color, and the switch going off under the logo gives that color back too.
     */
    @Test @Config(qualifiers = "night")
    public void theBandsFollowPinterestsLogoAfterAndroidsLaunchScreen() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledLaunch.launchLogo = LAUNCH_LOGO;
        MainActivity main = starting(MainActivity.class);
        View strip = root(main).findViewById(STRIP), band = root(main).findViewById(android.R.id.navigationBarBackground);
        FrameLayout logo = launchLogo(main);
        SplashScreenView launch = new SplashScreenView(main);
        ((FrameLayout) root(main)).addView(launch);
        AmoledBlack.mainScreenStarting(main);
        nextFrame(main);
        assertEquals("under Android's launch screen", STARTING_BAND, color(band));
        assertEquals("under Android's launch screen", PAGE, color(strip));
        ((FrameLayout) root(main)).removeView(launch);
        nextFrame(main);
        logo.setVisibility(View.VISIBLE);
        nextFrame(main);
        assertEquals("under Pinterest's logo, after Android's screen", LOGO_FRAME, color(band));
        assertEquals("under Pinterest's logo, after Android's screen", LOGO_FRAME, color(strip));
        Settings.BLACK_GESTURE_STRIP.save(false);
        nextFrame(main);
        assertEquals("off under the logo", STARTING_BAND, color(band));
        assertEquals("off under the logo", PAGE, color(strip));
        Settings.BLACK_GESTURE_STRIP.save(true);
        nextFrame(main);
        assertEquals(LOGO_FRAME, color(band));
        logo.setVisibility(View.GONE);
        nextFrame(main);
        assertEquals(Color.BLACK, color(band));
        assertEquals(Color.BLACK, color(strip));
    }

    /** Pinterest's bottom bar, which the extension tells apart by its simple name. */
    public static final class FloatingBottomNavBar extends LinearLayout {
        public FloatingBottomNavBar(Context context) {
            super(context);
        }
    }

    /** A bar just inflated into the main screen, its tab row in the bar's gray, not drawn yet. */
    private static FloatingBottomNavBar floatingBar(Activity activity) {
        FloatingBottomNavBar bar = new FloatingBottomNavBar(activity);
        LinearLayout tabs = new LinearLayout(activity);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(48f);
        shape.setColor(ELEVATION);
        tabs.setBackground(shape);
        bar.addView(tabs);
        ((FrameLayout) root(activity).findViewById(STRIP).getParent()).addView(bar);
        return bar;
    }

    /**
     * #48, item 2: the bar's tabs showed gray for a moment as Pinterest started, since the bar was
     * painted in its own first draw. With Black bottom bar on in dark mode the main screen looks for
     * its bar before each frame, so the bar is black on its first. Light mode, the switch off and
     * other screens are left alone.
     */
    @Test @Config(qualifiers = "night")
    public void theBarIsBlackOnItsFirstFrame() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity main = starting(MainActivity.class);
        AmoledBlack.windowStarting(main);
        nextFrame(main);
        FloatingBottomNavBar bar = floatingBar(main);
        nextFrame(main);
        assertEquals("before the bar's own first draw", Color.BLACK, rowFill(bar).getColor().getDefaultColor());
        assertEquals("no launch logo, so it shows", 1f, bar.getAlpha(), 0f);

        Activity other = starting(Activity.class);
        AmoledBlack.windowStarting(other);
        FloatingBottomNavBar elsewhere = floatingBar(other);
        nextFrame(other);
        assertEquals("another screen", ELEVATION, rowFill(elsewhere).getColor().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        MainActivity off = starting(MainActivity.class);
        AmoledBlack.windowStarting(off);
        FloatingBottomNavBar unpainted = floatingBar(off);
        nextFrame(off);
        assertEquals("the switch off", ELEVATION, rowFill(unpainted).getColor().getDefaultColor());
    }

    @Test public void aBarInLightModeKeepsItsGrayOnItsFirstFrame() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity light = starting(MainActivity.class);
        AmoledBlack.windowStarting(light);
        FloatingBottomNavBar bar = floatingBar(light);
        nextFrame(light);
        assertEquals(ELEVATION, rowFill(bar).getColor().getDefaultColor());
        assertEquals(1f, bar.getAlpha(), 0f);
    }

    /**
     * #48, item 2: the bar drew over Pinterest's launch logo on a cold start. With Black bottom bar
     * on, a bar under the logo is kept out of sight, already black, and shows the moment the logo
     * leaves. The switch going off under the logo shows it again, in its gray.
     */
    @Test @Config(qualifiers = "night")
    public void theBarWaitsOutOfSightUnderTheLaunchLogo() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledLaunch.launchLogo = LAUNCH_LOGO;
        MainActivity main = starting(MainActivity.class);
        FrameLayout logo = launchLogo(main);
        logo.setVisibility(View.VISIBLE);
        AmoledBlack.windowStarting(main);
        FloatingBottomNavBar bar = floatingBar(main);
        nextFrame(main);
        assertEquals(Color.BLACK, rowFill(bar).getColor().getDefaultColor());
        assertEquals("out of sight over the logo", 0f, bar.getAlpha(), 0f);
        AmoledBlack.bottomBar(bar);
        nextFrame(main);
        assertEquals("its own draws keep it out of sight", 0f, bar.getAlpha(), 0f);
        logo.setVisibility(View.GONE);
        nextFrame(main);
        assertEquals(1f, bar.getAlpha(), 0f);
        assertEquals(Color.BLACK, rowFill(bar).getColor().getDefaultColor());

        MainActivity again = starting(MainActivity.class);
        launchLogo(again).setVisibility(View.VISIBLE);
        AmoledBlack.windowStarting(again);
        FloatingBottomNavBar veiled = floatingBar(again);
        nextFrame(again);
        assertEquals(0f, veiled.getAlpha(), 0f);
        Settings.BLACK_BOTTOM_BAR.save(false);
        nextFrame(again);
        assertEquals("off under the logo", 1f, veiled.getAlpha(), 0f);
        assertEquals("off under the logo", ELEVATION, rowFill(veiled).getColor().getDefaultColor());
    }

    /** Pinterest's background_lilypad_scrim on 14.47.0: clear at the top, darkest along the bottom edge. */
    private static GradientDrawable lilypadScrim() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0x00000000, 0x2E000000, 0x66000000});
    }

    /**
     * #70: with Transparent gesture bar on, Pinterest's see-through bar experiment gives the floating
     * bar a scrim as its own background, a gradient that darkens toward the bottom edge, and a dark
     * band stayed around the gesture handle under the tabs. The scrim draws nothing from the bar's
     * first frame, and so does one Pinterest builds again as the bar lays out or restyles, while the
     * tab row keeps its fill. Off or paused, the scrim is Pinterest's again.
     */
    @Test @Config(sdk = {30, 36}, qualifiers = "night")
    public void transparentGestureBarClearsTheFloatingBarsScrim() {
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity main = starting(MainActivity.class);
        AmoledBlack.windowStarting(main);
        FloatingBottomNavBar bar = floatingBar(main);
        GradientDrawable scrim = lilypadScrim();
        bar.setBackground(scrim);
        nextFrame(main);
        assertEquals("before the bar's own first draw", 0, scrim.getAlpha());
        assertEquals("the tab row keeps its fill", ELEVATION, rowFill(bar).getColor().getDefaultColor());
        AmoledBlack.bottomBar(bar);
        assertEquals(0, scrim.getAlpha());
        // Pinterest builds the scrim again as the bar lays out, inset in a layer.
        LayerDrawable inset = new LayerDrawable(new Drawable[] {lilypadScrim()});
        bar.setBackground(inset);
        bar.layout(0, 0, 1080, 300);
        assertEquals("on the bar's layout pass", 0, inset.getAlpha());
        GradientDrawable restyled = lilypadScrim();
        bar.setBackground(restyled);
        nextFrame(main);
        assertEquals("before its next frame", 0, restyled.getAlpha());
        Settings.TRANSPARENT_GESTURE_BAR.save(false);
        nextFrame(main);
        assertEquals("off", 255, restyled.getAlpha());
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        nextFrame(main);
        assertEquals("on again", 0, restyled.getAlpha());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        nextFrame(main);
        assertEquals("paused", 255, restyled.getAlpha());
    }

    /** The scrim goes in light mode too, where nothing of the bar turns black. */
    @Test public void transparentGestureBarClearsTheScrimInLightMode() {
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity light = starting(MainActivity.class);
        AmoledBlack.windowStarting(light);
        FloatingBottomNavBar bar = floatingBar(light);
        GradientDrawable scrim = lilypadScrim();
        bar.setBackground(scrim);
        nextFrame(light);
        assertEquals(0, scrim.getAlpha());
        assertEquals(ELEVATION, rowFill(bar).getColor().getDefaultColor());
    }

    /**
     * Black bottom bar alone leaves the scrim as Pinterest draws it, and a bar whose own background
     * is a solid fill, its tray where it spans the screen, has no scrim to clear.
     */
    @Test @Config(qualifiers = "night")
    public void theScrimStaysWithoutTransparentGestureBarAndASolidTrayIsNoScrim() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity main = starting(MainActivity.class);
        AmoledBlack.windowStarting(main);
        FloatingBottomNavBar bar = floatingBar(main);
        GradientDrawable scrim = lilypadScrim();
        bar.setBackground(scrim);
        nextFrame(main);
        AmoledBlack.bottomBar(bar);
        nextFrame(main);
        assertEquals("Black bottom bar alone", 255, scrim.getAlpha());
        assertArrayEquals(new int[] {0x00000000, 0x2E000000, 0x66000000}, scrim.getColors());
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        GradientDrawable tray = solid();
        bar.setBackground(tray);
        nextFrame(main);
        assertEquals("a solid tray", 255, tray.getAlpha());
    }

    /**
     * Pinterest's bars and the window's, described: the window's colors, contrast and icons, and
     * each band's fill and alpha.
     */
    private static String bars(Activity activity) {
        Window window = activity.getWindow();
        View root = root(activity);
        StringBuilder out = new StringBuilder()
                .append("nav ").append(Integer.toHexString(window.getNavigationBarColor()))
                .append(" status ").append(Integer.toHexString(window.getStatusBarColor()))
                .append(" contrast ").append(window.isNavigationBarContrastEnforced())
                .append('/').append(window.isStatusBarContrastEnforced())
                .append(" flags ").append(Integer.toHexString(root.getSystemUiVisibility()))
                .append(" look ").append(Integer.toHexString(window.getInsetsController().getSystemBarsAppearance()))
                .append(" decor fits ").append(root.getFitsSystemWindows());
        for (int id : new int[] {STRIP, STATUS_STRIP, android.R.id.navigationBarBackground, android.R.id.statusBarBackground}) {
            View view = root.findViewById(id);
            out.append(" | ").append(Integer.toHexString(id));
            if (view == null) {
                out.append(" none");
                continue;
            }
            Drawable fill = view.getBackground();
            out.append(fill instanceof ColorDrawable ? " #" + Integer.toHexString(((ColorDrawable) fill).getColor()) : " " + fill)
                    .append(" alpha ").append(view.getAlpha())
                    .append(" pad ").append(view.getPaddingTop()).append('/').append(view.getPaddingBottom());
        }
        return out.toString();
    }

    /**
     * #64 (vivo V2425A, Android 17, three-button navigation) and #56: with no AMOLED black switch
     * on, the strip behind the buttons came out filled. That fill is Pinterest's own strip, and
     * nothing of the bars changes while the switches are off: not the window's colors, contrast,
     * icons or insets, not Pinterest's strip behind the buttons or its band under the clock, not
     * the bar, whatever of AMOLED black runs as the main screen starts and draws.
     */
    @Test @Config(sdk = {30, 36}, qualifiers = "night")
    public void withTheSwitchesOffNothingOfTheBarsChanges() {
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        MainActivity main = starting(MainActivity.class);
        statusStrip(main);
        Window window = main.getWindow();
        window.setNavigationBarColor(ELEVATION);
        window.setStatusBarColor(PAGE);
        String before = bars(main);
        AmoledBlack.mainScreenStarting(main);
        AmoledBlack.windowStarting(main);
        FloatingBottomNavBar bar = floatingBar(main);
        nextFrame(main);
        AmoledBlack.bottomBar(bar);
        for (int frame = 0; frame < 3; frame++) nextFrame(main);
        assertEquals(before, bars(main));
        assertEquals(ELEVATION, rowFill(bar).getColor().getDefaultColor());
        assertEquals(1f, bar.getAlpha(), 0f);
    }

    /** Every see-through and black bar switch on but paused changes nothing either. */
    @Test @Config(sdk = {30, 36}, qualifiers = "night")
    public void pausedNothingOfTheBarsChanges() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        Settings.BLACK_GESTURE_STRIP.save(true);
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        MainActivity main = starting(MainActivity.class);
        statusStrip(main);
        Window window = main.getWindow();
        window.setNavigationBarColor(ELEVATION);
        window.setStatusBarColor(PAGE);
        String before = bars(main);
        AmoledBlack.mainScreenStarting(main);
        AmoledBlack.windowStarting(main);
        FloatingBottomNavBar bar = floatingBar(main);
        nextFrame(main);
        AmoledBlack.bottomBar(bar);
        for (int frame = 0; frame < 3; frame++) nextFrame(main);
        assertEquals(before, bars(main));
        assertEquals(ELEVATION, rowFill(bar).getColor().getDefaultColor());
    }

    /** status_bar_background's id in 14.46.0, the band Pinterest draws under the status bar on some pages. */
    private static final int STATUS_STRIP = 0x7f0a152f;

    /** Pinterest's band under the status bar, in the page's gray, added behind the rest of the screen. */
    private static View statusStrip(Activity activity) {
        View band = new View(activity);
        band.setId(STATUS_STRIP);
        band.setBackgroundColor(PAGE);
        ((FrameLayout) root(activity).findViewById(STRIP).getParent()).addView(band, 0);
        return band;
    }

    /**
     * #59, item 3 (Android 11) and #56: Transparent gesture bar answers Pinterest's own experiment,
     * yet on Android 14 and older Pinterest still gives the window an opaque navigation bar color,
     * and some pages draw their own strip behind the buttons. With the switch on, before each frame
     * the window's band is clear, Android's contrast scrim is off and Pinterest's strip is
     * see-through. Off or paused, each goes back as Pinterest last set it. Android 15 and up ignore
     * the window's color, so it's left as it is there.
     */
    @Test @Config(sdk = {30, 36})
    public void transparentGestureBarClearsTheBandBehindTheButtons() {
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity main = starting(MainActivity.class);
        Window window = main.getWindow();
        window.setNavigationBarColor(ELEVATION);
        window.setNavigationBarContrastEnforced(true);
        int first = window.getNavigationBarColor();
        boolean colored = Build.VERSION.SDK_INT < 35;
        View strip = root(main).findViewById(STRIP);
        AmoledBlack.windowStarting(main);
        nextFrame(main);
        assertEquals(colored ? Color.TRANSPARENT : first, window.getNavigationBarColor());
        assertFalse(window.isNavigationBarContrastEnforced());
        assertEquals(0f, strip.getAlpha(), 0f);
        assertEquals("the strip keeps its color", PAGE, color(strip));
        // Pinterest colors the window again as pages change.
        window.setNavigationBarColor(SECONDARY);
        int latest = window.getNavigationBarColor();
        window.setNavigationBarContrastEnforced(true);
        nextFrame(main);
        assertEquals(colored ? Color.TRANSPARENT : latest, window.getNavigationBarColor());
        assertFalse(window.isNavigationBarContrastEnforced());
        Settings.TRANSPARENT_GESTURE_BAR.save(false);
        nextFrame(main);
        assertEquals("Pinterest's latest color", latest, window.getNavigationBarColor());
        assertTrue(window.isNavigationBarContrastEnforced());
        assertEquals(1f, strip.getAlpha(), 0f);
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        nextFrame(main);
        assertEquals(0f, strip.getAlpha(), 0f);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        nextFrame(main);
        assertEquals("paused", latest, window.getNavigationBarColor());
        assertTrue("paused", window.isNavigationBarContrastEnforced());
        assertEquals("paused", 1f, strip.getAlpha(), 0f);
    }

    /**
     * #59, item 3: on Android 11 with Transparent gesture bar on and Black Save to sheet on, the
     * report shows the strip behind the buttons painted black ("Gesture strip #ff18181b painted
     * black"). A black sheet left the page no room to show through. A black sheet leaves the strip
     * and the window's band to Transparent gesture bar, and the sheet itself still turns black.
     */
    @Test @Config(qualifiers = "night")
    public void aBlackSheetLeavesTheStripToTransparentGestureBar() {
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        Settings.BLACK_PIN_MENU.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        View band = new View(bar.getContext());
        band.setId(android.R.id.navigationBarBackground);
        band.setBackgroundColor(STARTING_BAND);
        window.addView(band);
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        View list = fill(menu, 2, new ColorDrawable(ELEVATION));
        AmoledBlack.pinMenu(menu);
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("the menu itself", Color.BLACK, color(list));
        assertEquals(PAGE, color(strip));
        assertEquals(STARTING_BAND, color(band));
        AmoledBlack.bottomBar(bar);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(PAGE, color(strip));
        assertEquals(STARTING_BAND, color(band));
    }

    /**
     * #56: Transparent status bar lets the page show under the clock. With it on, before each frame
     * the window's status band is clear on Android 14 and older, Android's contrast scrim is off and
     * Pinterest's own band under the status bar is see-through, with the icons light over a dark
     * page. Headers keep their top inset, and the gesture bar keeps its own switch. Off or paused,
     * each goes back as Pinterest last set it.
     */
    @Test @Config(sdk = {30, 36}, qualifiers = "night")
    public void transparentStatusBarClearsTheBandUnderTheClock() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        MainActivity main = starting(MainActivity.class);
        Window window = main.getWindow();
        window.setStatusBarColor(ELEVATION);
        window.setStatusBarContrastEnforced(true);
        int pinterest = window.getStatusBarColor();
        WindowInsetsController insets = window.getInsetsController();
        int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
        insets.setSystemBarsAppearance(light, light);
        boolean colored = Build.VERSION.SDK_INT < 35;
        View band = statusStrip(main);
        View header = new View(main);
        header.setPadding(0, 63, 0, 0);
        ((FrameLayout) band.getParent()).addView(header);
        AmoledBlack.windowStarting(main);
        nextFrame(main);
        assertEquals(colored ? Color.TRANSPARENT : pinterest, window.getStatusBarColor());
        assertFalse(window.isStatusBarContrastEnforced());
        assertEquals(0f, band.getAlpha(), 0f);
        assertEquals("light icons over the dark page", 0, insets.getSystemBarsAppearance() & light);
        assertEquals("the header keeps its inset", 63, header.getPaddingTop());
        assertEquals("the gesture bar has its own switch", 1f, root(main).findViewById(STRIP).getAlpha(), 0f);
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        nextFrame(main);
        assertEquals(pinterest, window.getStatusBarColor());
        assertTrue(window.isStatusBarContrastEnforced());
        assertEquals(1f, band.getAlpha(), 0f);
        assertEquals("Pinterest's icons back", light, insets.getSystemBarsAppearance() & light);
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        nextFrame(main);
        assertEquals(0f, band.getAlpha(), 0f);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        nextFrame(main);
        assertEquals("paused", 1f, band.getAlpha(), 0f);
        assertTrue("paused", window.isStatusBarContrastEnforced());
        assertEquals("paused", pinterest, window.getStatusBarColor());
    }

    /** Over a light page the icons are dark, and off gives Pinterest's back. */
    @Test @Config(sdk = {30, 36})
    public void transparentStatusBarKeepsDarkIconsOverALightPage() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        MainActivity main = starting(MainActivity.class);
        WindowInsetsController insets = main.getWindow().getInsetsController();
        int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS;
        insets.setSystemBarsAppearance(0, light);
        AmoledBlack.windowStarting(main);
        nextFrame(main);
        assertEquals(light, insets.getSystemBarsAppearance() & light);
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        nextFrame(main);
        assertEquals(0, insets.getSystemBarsAppearance() & light);
    }

    /**
     * Android 10 has no insets controller, so the icons' look is the decor's flag: light over a dark
     * page, and off or paused gives Pinterest's back. The decor's other flags are left as they were.
     */
    @SuppressWarnings("deprecation") // The decor's light-icon flag is what Android 10 reads.
    @Test @Config(sdk = 29, qualifiers = "night")
    public void transparentStatusBarSetsTheIconsThroughTheDecorOnAndroid10() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        MainActivity main = starting(MainActivity.class);
        View decor = root(main);
        int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        int other = View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        decor.setSystemUiVisibility(light | other);
        AmoledBlack.windowStarting(main);
        nextFrame(main);
        assertEquals("light icons over the dark page", other, decor.getSystemUiVisibility() & (light | other));
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        nextFrame(main);
        assertEquals("Pinterest's icons back", light | other, decor.getSystemUiVisibility() & (light | other));
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        nextFrame(main);
        assertEquals(other, decor.getSystemUiVisibility() & (light | other));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        nextFrame(main);
        assertEquals("paused", light | other, decor.getSystemUiVisibility() & (light | other));
    }

    /**
     * The listeners of one kind, named by class, that run before each frame of the window [view]
     * is in. ViewTreeObserver keeps them in a list of its own and has no way to count them.
     */
    private static List<Object> frameListeners(View view, String kind) {
        List<Object> found = new ArrayList<>();
        Object listeners = ReflectionHelpers.getField(view.getViewTreeObserver(), "mOnPreDrawListeners");
        if (listeners == null) return found;
        List<?> all = ReflectionHelpers.getField(listeners, "mData");
        for (Object listener : all) if (listener.getClass().getSimpleName().equals(kind)) found.add(listener);
        return found;
    }

    private static int seeThroughWatchers(Activity activity) {
        return frameListeners(root(activity), "SeeThrough").size();
    }

    /**
     * The see-through bars cost a look before every frame of every window that started with one of
     * their switches on, for as long as the window lived. Once both are off and Pinterest has its
     * bars back, the window's frames are left alone. A switch turned on again, or the window
     * started again with one on, has them looked after again from the next frame, once.
     */
    @Test @Config(sdk = {30, 36}, qualifiers = "night")
    public void theSeeThroughBarsStopWatchingFramesOnceBothSwitchesAreOff() {
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        MainActivity main = starting(MainActivity.class);
        View band = statusStrip(main), strip = root(main).findViewById(STRIP);
        Window window = main.getWindow();
        window.setNavigationBarColor(ELEVATION);
        window.setStatusBarColor(PAGE);
        int nav = window.getNavigationBarColor(), status = window.getStatusBarColor();
        boolean colored = Build.VERSION.SDK_INT < 35;
        AmoledBlack.windowStarting(main);
        // Back from another screen: the same window starts again.
        AmoledBlack.windowStarting(main);
        nextFrame(main);
        assertEquals("one watcher however often the window starts", 1, seeThroughWatchers(main));
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        nextFrame(main);
        assertEquals(1f, band.getAlpha(), 0f);
        assertEquals("the gesture bar still wants its frames", 1, seeThroughWatchers(main));
        Settings.TRANSPARENT_GESTURE_BAR.save(false);
        nextFrame(main);
        assertEquals(nav, window.getNavigationBarColor());
        assertEquals(status, window.getStatusBarColor());
        assertEquals(1f, strip.getAlpha(), 0f);
        assertEquals("both off and the bars given back", 0, seeThroughWatchers(main));
        Settings.TRANSPARENT_GESTURE_BAR.save(true);
        assertEquals("on again, watched again", 1, seeThroughWatchers(main));
        nextFrame(main);
        assertEquals(colored ? Color.TRANSPARENT : nav, window.getNavigationBarColor());
        assertEquals(0f, strip.getAlpha(), 0f);
        assertEquals("the status bar's switch is still off", 1f, band.getAlpha(), 0f);
        // A pause read at the window's next start has no switch write to wake it: the start does.
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        nextFrame(main);
        assertEquals(1f, strip.getAlpha(), 0f);
        assertEquals(0, seeThroughWatchers(main));
        AmoledBlack.windowStarting(main);
        assertEquals("paused, a start leaves the window alone", 0, seeThroughWatchers(main));
        PauseForTests.resume();
        AmoledBlack.windowStarting(main);
        assertEquals("started again with a switch on", 1, seeThroughWatchers(main));
        assertEquals("looked after as it starts", 0f, strip.getAlpha(), 0f);
        AmoledBlack.windowStarting(main);
        assertEquals(1, seeThroughWatchers(main));
    }

    /**
     * The see-through bars find Pinterest's band under the clock once and keep it rather than
     * searching the window every frame. A page that swaps in a band of its own has that one
     * see-through on the next frame, and the one that left gets its alpha back with the switch off.
     */
    @Test @Config(qualifiers = "night")
    public void aBandUnderTheClockPinterestSwapsInIsSeeThroughOnTheNextFrame() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        MainActivity main = starting(MainActivity.class);
        View first = statusStrip(main);
        AmoledBlack.windowStarting(main);
        nextFrame(main);
        assertEquals(0f, first.getAlpha(), 0f);
        ((ViewGroup) first.getParent()).removeView(first);
        View next = statusStrip(main);
        nextFrame(main);
        assertEquals(0f, next.getAlpha(), 0f);
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        nextFrame(main);
        assertEquals(1f, next.getAlpha(), 0f);
        assertEquals(1f, first.getAlpha(), 0f);
    }

    // 14.46.0's ids on a pin page.
    private static final int PIN_FRAME = 0x7f0a0988;
    private static final int PIN_CONTAINER = 0x7f0a0c62;
    private static final int PIN_LIST = 0x7f0a0526;
    private static final int PIN_SCROLLER = 0x7f0a11c9;
    private static final int PIN_TOP_BAR = 0x7f0a051e;
    private static final int PIN_GRADIENT = 0x7f0a1530;
    private static final int PIN_OVERFLOW_STUB = 0x7f0a1895;
    private static final int PIN_OVERFLOW = 0x7f0a0eda;
    /** The status bar's height, which Pinterest pads a pin page by here. */
    private static final int CLOCK = 63;
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    /**
     * Pinterest's main screen started with the bars' switches as saved, the pin page ids known, in
     * a window with a status bar at its top.
     */
    private static MainActivity pinWindow() {
        AmoledPinPage.pinWindowTopForTests = CLOCK;
        AmoledStrip.gestureStrip = STRIP;
        AmoledSystemBars.statusStrip = STATUS_STRIP;
        AmoledPinPage.pinFrame = PIN_FRAME;
        AmoledPinPage.pinContainer = PIN_CONTAINER;
        AmoledPinPage.pinList = PIN_LIST;
        AmoledPinPage.pinScroller = PIN_SCROLLER;
        AmoledPinPage.pinTopBar = PIN_TOP_BAR;
        AmoledPinPage.pinGradient = PIN_GRADIENT;
        AmoledPinPage.pinOverflowStub = PIN_OVERFLOW_STUB;
        AmoledPinPage.pinOverflow = PIN_OVERFLOW;
        MainActivity main = starting(MainActivity.class);
        AmoledBlack.windowStarting(main);
        return main;
    }

    /**
     * A pin page like 14.46.0's fragment_pin_closeup, not on screen yet: fragment_pin holding the
     * closeup container, which holds Pinterest's list view (the list that scrolls inside it draws
     * past its padding), the gradient, the floating bar with the back button and the stub of the
     * "..." button. Under the swipe-down-to-close layout ([pulled]) fragment_pin sits in a frame.
     */
    private static FrameLayout pinPage(Activity activity, boolean pulled) {
        FrameLayout pin = new FrameLayout(activity);
        pin.setId(PIN_FRAME);
        FrameLayout container = new FrameLayout(activity);
        container.setId(PIN_CONTAINER);
        container.setClipToPadding(false);
        pin.addView(container, new FrameLayout.LayoutParams(MATCH, MATCH));
        LinearLayout list = new LinearLayout(activity);
        list.setId(PIN_LIST);
        FrameLayout scroller = new FrameLayout(activity);
        scroller.setId(PIN_SCROLLER);
        scroller.setClipToPadding(false);
        list.addView(scroller, new LinearLayout.LayoutParams(MATCH, MATCH));
        container.addView(list, new FrameLayout.LayoutParams(MATCH, MATCH));
        View gradient = new View(activity);
        gradient.setId(PIN_GRADIENT);
        container.addView(gradient, new FrameLayout.LayoutParams(MATCH, 140));
        FrameLayout bar = new FrameLayout(activity);
        bar.setId(PIN_TOP_BAR);
        container.addView(bar, new FrameLayout.LayoutParams(MATCH, WRAP));
        ViewStub overflow = new ViewStub(activity);
        overflow.setId(PIN_OVERFLOW_STUB);
        overflow.setInflatedId(PIN_OVERFLOW);
        container.addView(overflow, new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.END));
        if (!pulled) return pin;
        FrameLayout page = new FrameLayout(activity);
        page.addView(pin, new FrameLayout.LayoutParams(MATCH, MATCH));
        return page;
    }

    private static void show(Activity activity, View page) {
        ((FrameLayout) root(activity).findViewById(STRIP).getParent()).addView(page, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    /** One frame of the window: true when something held it back for the next one. */
    private static boolean skipped(Activity activity) {
        return root(activity).getViewTreeObserver().dispatchOnPreDraw();
    }

    private static ViewGroup.MarginLayoutParams margins(View view) {
        return (ViewGroup.MarginLayoutParams) view.getLayoutParams();
    }

    /** What a stub does as Pinterest shows it: the view it brings in takes its place, with its layout. */
    private static View bringIn(View stub, int id) {
        ViewGroup parent = (ViewGroup) stub.getParent();
        int at = parent.indexOfChild(stub);
        ViewGroup.LayoutParams layout = stub.getLayoutParams();
        View shown = new View(stub.getContext());
        shown.setId(id);
        parent.removeViewInLayout(stub);
        parent.addView(shown, at, layout);
        return shown;
    }

    /**
     * #56: with Transparent status bar on, a pin scrolls up under the clock. Pinterest pads the pin
     * page by the status bar's height. Before the page's first frame that height moves to the top
     * padding of the list inside it, which the list draws past, and the floating bar, the gradient
     * and the "..." button move down by as much, so the page still looks as Pinterest laid it out
     * until it scrolls. No frame is held back for it. Each time the window's insets come in,
     * Pinterest pads the page again and it moves again, never twice. A "..." button brought in
     * later from its stub moves once, and a taller status bar moves everything by its own height.
     * Pinterest's own padding on the list stays under it.
     */
    @Test @Config(sdk = {29, 30, 36})
    public void transparentStatusBarLetsAPinScrollUnderTheClock() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        MainActivity main = pinWindow();
        FrameLayout page = pinPage(main, false);
        View scroller = page.findViewById(PIN_SCROLLER), bar = page.findViewById(PIN_TOP_BAR);
        View gradient = page.findViewById(PIN_GRADIENT), stub = page.findViewById(PIN_OVERFLOW_STUB);
        AmoledBlack.pinPage(page);
        // Pinterest pads the page for both system bars as it sets the view up.
        page.setPaddingRelative(0, CLOCK, 0, 48);
        show(main, page);
        assertFalse("the first frame draws", skipped(main));
        assertEquals(0, page.getPaddingTop());
        assertEquals("the bottom inset stays", 48, page.getPaddingBottom());
        assertEquals(CLOCK, scroller.getPaddingTop());
        assertFalse("the list draws past its padding", ((ViewGroup) scroller).getClipToPadding());
        assertEquals(CLOCK, margins(bar).topMargin);
        assertEquals(CLOCK, margins(gradient).topMargin);
        assertEquals(CLOCK, margins(stub).topMargin);
        assertFalse("the next frame draws", skipped(main));
        // The window's insets come in again, and Pinterest pads the page again.
        page.setPaddingRelative(0, CLOCK, 0, 48);
        assertFalse(skipped(main));
        assertEquals(0, page.getPaddingTop());
        assertEquals("not twice", CLOCK, scroller.getPaddingTop());
        assertEquals("not twice", CLOCK, margins(bar).topMargin);
        assertFalse(skipped(main));
        // The "..." button comes in from its stub with the stub's layout.
        View overflow = bringIn(stub, PIN_OVERFLOW);
        assertFalse("nothing more moves", skipped(main));
        assertEquals(CLOCK, margins(overflow).topMargin);
        // A taller status bar, with the phone turned or a cutout.
        page.setPaddingRelative(0, 80, 0, 48);
        assertFalse(skipped(main));
        assertEquals(0, page.getPaddingTop());
        assertEquals(80, scroller.getPaddingTop());
        assertEquals(80, margins(bar).topMargin);
        assertEquals(80, margins(gradient).topMargin);
        assertEquals(80, margins(overflow).topMargin);
        assertFalse("nothing more moves", skipped(main));
        // Pinterest pads the list itself.
        scroller.setPaddingRelative(0, 12, 0, 0);
        assertFalse(skipped(main));
        assertEquals(92, scroller.getPaddingTop());
        // Padded again on the very next frame: it moves again, and that frame draws too.
        page.setPaddingRelative(0, 80, 0, 48);
        assertFalse(skipped(main));
        assertEquals(0, page.getPaddingTop());
        assertEquals(92, scroller.getPaddingTop());
        assertEquals(80, margins(bar).topMargin);
    }

    /** A frame's layout pass over the whole window, at a phone's size, as it comes before the frame's pre-draw. */
    private static void layoutPass(Activity activity) {
        View window = root(activity);
        window.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2400, View.MeasureSpec.EXACTLY));
        window.layout(0, 0, 1080, 2400);
    }

    /** How far [view] was laid out below the top of [outer], which holds it. */
    private static int laidOutBelow(View view, View outer) {
        int top = 0;
        for (View at = view; at != outer; at = (View) at.getParent()) top += at.getTop();
        return top;
    }

    /**
     * #56 (OnePlus Nord CE4): with Transparent status bar on, the band under the clock dropped in
     * from the top of a pin page and went away again, opening a pin and tapping share. Pinterest
     * pads the page again whenever the window's insets come in, which can be on frames in a row.
     * Each of those frames was laid out with Pinterest's padding, and one in two drew that way,
     * the page pushed down a status bar's height. Every frame now draws the page already moved,
     * its content at the top under the clock and the list holding the height, and none is held
     * back for it, under the swipe-down-to-close layout too.
     */
    @Test @Config(sdk = {30, 36})
    public void aPinPageNeverDrawsPinterestsPaddingWhenItComesBackFrameAfterFrame() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        for (boolean pulled : new boolean[] {false, true}) {
            MainActivity main = pinWindow();
            FrameLayout page = pinPage(main, pulled);
            View pin = page.findViewById(PIN_FRAME), container = page.findViewById(PIN_CONTAINER);
            View scroller = page.findViewById(PIN_SCROLLER);
            AmoledBlack.pinPage(page);
            show(main, page);
            View content = (View) page.getParent();
            int held = 0;
            for (int frame = 0; frame < 4; frame++) {
                // The window's insets come in again, and Pinterest pads the page again before the frame's layout.
                if (pulled) {
                    margins(pin).topMargin = CLOCK;
                    pin.requestLayout();
                } else {
                    page.setPaddingRelative(0, CLOCK, 0, 48);
                }
                layoutPass(main);
                String what = (pulled ? "swipe-down-to-close, frame " : "frame ") + frame;
                if (skipped(main)) {
                    held++;
                    continue;
                }
                assertEquals(what + " drew the pin pushed down below the clock", 0, laidOutBelow(container, content));
                assertEquals(what, CLOCK, scroller.getPaddingTop());
            }
            assertEquals((pulled ? "swipe-down-to-close: " : "") + "frames held back", 0, held);
        }
    }

    /**
     * Under Pinterest's swipe-down-to-close layout the status bar's height is fragment_pin's top
     * margin rather than the page's padding. It moves to the list the same way, every time the
     * insets come in, and off gives fragment_pin its margin back.
     */
    @Test
    public void underSwipeDownToCloseAPinScrollsUnderTheClockToo() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        MainActivity main = pinWindow();
        FrameLayout page = pinPage(main, true);
        View pin = page.findViewById(PIN_FRAME), scroller = page.findViewById(PIN_SCROLLER), bar = page.findViewById(PIN_TOP_BAR);
        AmoledBlack.pinPage(page);
        margins(pin).topMargin = CLOCK;
        margins(pin).bottomMargin = 48;
        show(main, page);
        assertFalse(skipped(main));
        assertEquals(0, margins(pin).topMargin);
        assertEquals("the bottom inset stays", 48, margins(pin).bottomMargin);
        assertEquals(0, page.getPaddingTop());
        assertEquals(CLOCK, scroller.getPaddingTop());
        assertEquals(CLOCK, margins(bar).topMargin);
        assertFalse("nothing more moves", skipped(main));
        margins(pin).topMargin = CLOCK;
        pin.requestLayout();
        assertFalse(skipped(main));
        assertEquals(0, margins(pin).topMargin);
        assertEquals("not twice", CLOCK, scroller.getPaddingTop());
        assertFalse(skipped(main));
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        assertFalse("the frame that gives Pinterest's margin back draws", skipped(main));
        assertEquals(CLOCK, margins(pin).topMargin);
        assertEquals(0, scroller.getPaddingTop());
        assertEquals(0, margins(bar).topMargin);
        assertFalse(skipped(main));
    }

    /**
     * A window that loses its top inset, full screen or the lower half of a split screen, is padded
     * by nothing: Pinterest sets the page's padding to none, and the list and the floating pieces
     * give up the status bar's height they held, on that frame, rather than leave a gap at the
     * top. When the status bar is back, Pinterest pads again and the height moves again.
     */
    @Test @Config(sdk = {29, 30, 36})
    public void aPinPageHoldsNoInsetInAWindowWithoutOne() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        MainActivity main = pinWindow();
        FrameLayout page = pinPage(main, false);
        View scroller = page.findViewById(PIN_SCROLLER), bar = page.findViewById(PIN_TOP_BAR);
        View gradient = page.findViewById(PIN_GRADIENT);
        AmoledBlack.pinPage(page);
        page.setPaddingRelative(0, CLOCK, 0, 48);
        show(main, page);
        assertFalse(skipped(main));
        assertEquals(CLOCK, scroller.getPaddingTop());
        assertFalse(skipped(main));
        // Full screen: the window has no top inset, and Pinterest pads the page by nothing.
        AmoledPinPage.pinWindowTopForTests = 0;
        page.setPaddingRelative(0, 0, 0, 48);
        assertFalse("the frame that lets the old height go draws", skipped(main));
        assertEquals(0, page.getPaddingTop());
        assertEquals(0, scroller.getPaddingTop());
        assertEquals(0, margins(bar).topMargin);
        assertEquals(0, margins(gradient).topMargin);
        assertFalse("nothing more moves", skipped(main));
        // The status bar is back.
        AmoledPinPage.pinWindowTopForTests = CLOCK;
        page.setPaddingRelative(0, CLOCK, 0, 48);
        assertFalse(skipped(main));
        assertEquals(0, page.getPaddingTop());
        assertEquals(CLOCK, scroller.getPaddingTop());
        assertEquals(CLOCK, margins(bar).topMargin);
        assertFalse(skipped(main));
        // Under the swipe-down-to-close layout the height sat on fragment_pin's margin, and goes the same way.
        MainActivity other = pinWindow();
        FrameLayout pulled = pinPage(other, true);
        View pin = pulled.findViewById(PIN_FRAME), pulledScroller = pulled.findViewById(PIN_SCROLLER);
        AmoledBlack.pinPage(pulled);
        margins(pin).topMargin = CLOCK;
        show(other, pulled);
        assertFalse(skipped(other));
        assertEquals(CLOCK, pulledScroller.getPaddingTop());
        assertFalse(skipped(other));
        AmoledPinPage.pinWindowTopForTests = 0;
        assertFalse(skipped(other));
        assertEquals(0, margins(pin).topMargin);
        assertEquals(0, pulledScroller.getPaddingTop());
        assertFalse(skipped(other));
    }

    /** Off, or on but paused, a pin page keeps Pinterest's padding and nothing in it moves. */
    @Test
    public void offOrPausedAPinPageKeepsPinterestsLayout() {
        for (boolean paused : new boolean[] {false, true}) {
            String what = paused ? "paused" : "off";
            Settings.TRANSPARENT_STATUS_BAR.save(paused);
            if (paused) PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            MainActivity main = pinWindow();
            FrameLayout page = pinPage(main, false);
            AmoledBlack.pinPage(page);
            page.setPaddingRelative(0, CLOCK, 0, 0);
            show(main, page);
            for (int frame = 0; frame < 2; frame++) assertFalse(what, skipped(main));
            assertEquals(what, CLOCK, page.getPaddingTop());
            assertEquals(what, 0, page.findViewById(PIN_SCROLLER).getPaddingTop());
            assertEquals(what, 0, margins(page.findViewById(PIN_TOP_BAR)).topMargin);
            assertEquals(what, 0, margins(page.findViewById(PIN_GRADIENT)).topMargin);
            PauseForTests.resume();
        }
    }

    /**
     * Turned off or paused with a pin page open, the page gets Pinterest's padding back and the
     * list and the floating pieces lose what they got, and on again the pin scrolls under the
     * clock again.
     */
    @Test
    public void offOrPausedOnAnOpenPinPageGivesPinterestsPaddingBack() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        MainActivity main = pinWindow();
        FrameLayout page = pinPage(main, false);
        View scroller = page.findViewById(PIN_SCROLLER), bar = page.findViewById(PIN_TOP_BAR), stub = page.findViewById(PIN_OVERFLOW_STUB);
        AmoledBlack.pinPage(page);
        page.setPaddingRelative(0, CLOCK, 0, 0);
        show(main, page);
        assertFalse(skipped(main));
        assertFalse("nothing more moves", skipped(main));
        Settings.TRANSPARENT_STATUS_BAR.save(false);
        assertFalse(skipped(main));
        assertEquals("off", CLOCK, page.getPaddingTop());
        assertEquals("off", 0, scroller.getPaddingTop());
        assertEquals("off", 0, margins(bar).topMargin);
        assertEquals("off", 0, margins(stub).topMargin);
        assertFalse(skipped(main));
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        assertFalse(skipped(main));
        assertEquals("on again", 0, page.getPaddingTop());
        assertEquals("on again", CLOCK, scroller.getPaddingTop());
        assertEquals("on again", CLOCK, margins(bar).topMargin);
        assertFalse(skipped(main));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(skipped(main));
        assertEquals("paused", CLOCK, page.getPaddingTop());
        assertEquals("paused", 0, scroller.getPaddingTop());
        assertEquals("paused", 0, margins(bar).topMargin);
        assertFalse("paused", skipped(main));
    }

    /**
     * Left as Pinterest lays them out: a pin page Pinterest gives no top inset (the drawer a pin
     * opens in, a full-screen ad), a page whose list sits in a sheet rather than the closeup
     * container (the drawer's own layout), and any page in a window started with the switch off,
     * whose status bar keeps Pinterest's color.
     */
    @Test
    public void pinPagesWithoutTheInsetOrTheFloatingLayoutStayAsPinterestLaysThemOut() {
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        MainActivity main = pinWindow();
        FrameLayout bare = pinPage(main, false);
        AmoledBlack.pinPage(bare);
        bare.setPaddingRelative(0, 0, 0, 48);
        show(main, bare);
        assertFalse("no inset", skipped(main));
        assertEquals("no inset", 0, bare.findViewById(PIN_SCROLLER).getPaddingTop());
        assertEquals("no inset", 0, margins(bare.findViewById(PIN_TOP_BAR)).topMargin);

        FrameLayout drawer = pinPage(main, false);
        View list = drawer.findViewById(PIN_LIST);
        ViewGroup container = drawer.findViewById(PIN_CONTAINER);
        container.removeView(list);
        FrameLayout sheet = new FrameLayout(main);
        sheet.addView(list);
        container.addView(sheet, 0);
        AmoledBlack.pinPage(drawer);
        drawer.setPaddingRelative(0, CLOCK, 0, 0);
        show(main, drawer);
        assertFalse("list in a sheet", skipped(main));
        assertEquals("list in a sheet", CLOCK, drawer.getPaddingTop());
        assertEquals("list in a sheet", 0, drawer.findViewById(PIN_SCROLLER).getPaddingTop());

        Settings.TRANSPARENT_STATUS_BAR.save(false);
        MainActivity plain = pinWindow();
        Settings.TRANSPARENT_STATUS_BAR.save(true);
        FrameLayout page = pinPage(plain, false);
        AmoledBlack.pinPage(page);
        page.setPaddingRelative(0, CLOCK, 0, 0);
        show(plain, page);
        assertFalse("a window started with the switch off", skipped(plain));
        assertEquals("a window started with the switch off", CLOCK, page.getPaddingTop());
        assertEquals("a window started with the switch off", 0, page.findViewById(PIN_SCROLLER).getPaddingTop());
    }

    /** Android's launch screen, which Android 12 and up hands to the main screen's window as Pinterest starts. */
    public static final class SplashScreenView extends FrameLayout {
        public SplashScreenView(Context context) {
            super(context);
        }
    }

    @Test @Config(qualifiers = "night")
    public void theBandsWaitForAndroidsLaunchScreenHandedToTheWindow() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity main = starting(MainActivity.class);
        View strip = root(main).findViewById(STRIP), band = root(main).findViewById(android.R.id.navigationBarBackground);
        SplashScreenView launch = new SplashScreenView(main);
        ((FrameLayout) root(main)).addView(launch);
        AmoledBlack.mainScreenStarting(main);
        nextFrame(main);
        assertEquals(STARTING_BAND, color(band));
        assertEquals(PAGE, color(strip));
        ((FrameLayout) root(main)).removeView(launch);
        nextFrame(main);
        assertEquals(Color.BLACK, color(band));
        assertEquals(Color.BLACK, color(strip));
    }

    @Test public void aMainScreenInLightModeKeepsItsBands() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        MainActivity light = starting(MainActivity.class);
        AmoledBlack.mainScreenStarting(light);
        nextFrame(light);
        assertEquals(STARTING_BAND, color(root(light).findViewById(android.R.id.navigationBarBackground)));
    }

    @Test public void offByDefaultTheBarKeepsPinterestsGray() {
        LinearLayout bar = bar(true);
        GradientDrawable row = rowFill(bar);
        AmoledBlack.bottomBar(bar);
        assertEquals(ELEVATION, row.getColor().getDefaultColor());
    }

    @Test public void onInDarkModeTheTabRowTurnsBlackAndOffGivesTheGrayBack() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        LinearLayout bar = bar(true);
        GradientDrawable row = rowFill(bar);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, row.getColor().getDefaultColor());
        assertSame("the row keeps its own drawable, so its rounded shape stays", row, bar.getChildAt(0).getBackground());
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, row.getColor().getDefaultColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        AmoledBlack.bottomBar(bar);
        assertEquals(ELEVATION, row.getColor().getDefaultColor());
    }

    @Test public void pauseBringsTheGrayBackOnTheNextFrame() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        LinearLayout bar = bar(true);
        GradientDrawable row = rowFill(bar);
        AmoledBlack.bottomBar(bar);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        AmoledBlack.bottomBar(bar);
        assertEquals(ELEVATION, row.getColor().getDefaultColor());
    }

    @Test public void lightModeIsLeftAlone() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        LinearLayout bar = bar(false);
        GradientDrawable row = rowFill(bar);
        row.setColor(Color.WHITE);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.WHITE, row.getColor().getDefaultColor());
    }

    @Test public void theBarsOwnSolidFillTurnsBlackToo() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        LinearLayout bar = bar(true);
        bar.setBackgroundColor(ELEVATION);
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, ((ColorDrawable) bar.getBackground()).getColor());
        Settings.BLACK_BOTTOM_BAR.save(false);
        AmoledBlack.bottomBar(bar);
        assertEquals(ELEVATION, ((ColorDrawable) bar.getBackground()).getColor());
    }

    @Test public void gradientsTranslucentFillsAndOtherViewsKeepTheirLook() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        LinearLayout bar = bar(true);
        // The scrim behind a floating bar and the shadow strip above an anchored one are gradients.
        GradientDrawable scrim = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0x0A000000, 0});
        bar.setBackground(scrim);
        View shadow = new View(bar.getContext());
        GradientDrawable strip = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0x0A000000, 0});
        shadow.setBackground(strip);
        bar.addView(shadow);
        FrameLayout upload = new FrameLayout(bar.getContext());
        upload.setBackgroundColor(ELEVATION);
        bar.addView(upload);
        LinearLayout veil = new LinearLayout(bar.getContext());
        veil.setBackgroundColor(0x8033332E);
        bar.addView(veil);
        AmoledBlack.bottomBar(bar);
        assertSame(scrim, bar.getBackground());
        assertEquals(null, scrim.getColor());
        assertEquals(null, strip.getColor());
        assertEquals(ELEVATION, ((ColorDrawable) upload.getBackground()).getColor());
        assertEquals(0x8033332E, ((ColorDrawable) veil.getBackground()).getColor());
    }

    @Test public void anotherDrawableFromTheSameResourceKeepsItsGray() {
        Settings.BLACK_BOTTOM_BAR.save(true);
        LinearLayout bar = bar(true);
        GradientDrawable row = rowFill(bar);
        Drawable menu = row.getConstantState().newDrawable();
        AmoledBlack.bottomBar(bar);
        assertEquals(Color.BLACK, row.getColor().getDefaultColor());
        assertEquals(ELEVATION, ((GradientDrawable) menu).getColor().getDefaultColor());
    }

    @Test public void aPinsMenuTurnsBlackAndTheNextMenuPinterestBuildsStartsGray() {
        Settings.BLACK_PIN_MENU.save(true);
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        View header = fill(menu, 1, card());
        View list = fill(menu, 2, new ColorDrawable(ELEVATION));
        // Android keeps the first card it loads and builds each later one from it.
        Drawable.ConstantState loaded = header.getBackground().getConstantState();
        AmoledBlack.pinMenu(menu);
        assertEquals(Color.BLACK, cardColor(header.getBackground()));
        assertEquals(Color.BLACK, ((ColorDrawable) list.getBackground()).getColor());
        assertEquals("the next menu's card comes out of Android's copy gray", ELEVATION, cardColor(loaded.newDrawable()));
        Settings.BLACK_PIN_MENU.save(false);
        menu.layout(0, 0, 320, 480);
        assertEquals("a layout pass with the switch off gives the gray back", ELEVATION, cardColor(header.getBackground()));
        assertEquals(ELEVATION, ((ColorDrawable) list.getBackground()).getColor());
    }

    /**
     * Seen on Pinterest 14.42.0 (#21): a pin's menu shows See more and See less on rounded cards its
     * builder makes apart from the sheet, so the sheet's own fills never reached them.
     */
    @Test public void aPinMenusSeeMoreCardTurnsBlackAndOffOrLightModeKeepsItsGray() {
        Settings.BLACK_PIN_MENU.save(true);
        LinearLayout card = seeMoreCard(true);
        Drawable.ConstantState loaded = card.getBackground().getConstantState();
        AmoledBlack.pinMenuCard(card);
        assertEquals(Color.BLACK, rippleColor(card.getBackground()));
        assertEquals("a card built from the same resource keeps its own gray", SECONDARY, rippleColor(loaded.newDrawable()));
        Settings.BLACK_PIN_MENU.save(false);
        card.layout(0, 0, 160, 96);
        assertEquals("a layout pass with the switch off gives the gray back", SECONDARY, rippleColor(card.getBackground()));
        Settings.BLACK_PIN_MENU.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        LinearLayout paused = seeMoreCard(true);
        AmoledBlack.pinMenuCard(paused);
        assertEquals("Pause keeps the gray", SECONDARY, rippleColor(paused.getBackground()));
        PauseForTests.resume();
        LinearLayout light = seeMoreCard(false);
        AmoledBlack.pinMenuCard(light);
        assertEquals("light mode is left alone", SECONDARY, rippleColor(light.getBackground()));
        Settings.BLACK_COMMENTS.save(true);
        Settings.BLACK_PIN_MENU.save(false);
        LinearLayout other = seeMoreCard(true);
        AmoledBlack.pinMenuCard(other);
        assertEquals("the comments switch leaves the cards alone", SECONDARY, rippleColor(other.getBackground()));
    }

    /**
     * Seen on Pinterest 14.42.0 on a phone (#21): the cards came out #3a3a41 over the black sheet,
     * since the theme there gives them a see-through gray that only an opaque fill check passed over.
     */
    @Test public void aSeeMoreCardsSeeThroughGrayTurnsBlackAndOffGivesItBack() {
        Settings.BLACK_PIN_MENU.save(true);
        LinearLayout card = seeMoreCard(true, SEE_THROUGH_SECONDARY);
        AmoledBlack.pinMenuCard(card);
        assertEquals(Color.BLACK, rippleColor(card.getBackground()));
        Settings.BLACK_PIN_MENU.save(false);
        card.layout(0, 0, 160, 96);
        assertEquals(SEE_THROUGH_SECONDARY, rippleColor(card.getBackground()));
        Settings.BLACK_PIN_MENU.save(true);
        LinearLayout clear = seeMoreCard(true, Color.TRANSPARENT);
        AmoledBlack.pinMenuCard(clear);
        assertEquals("a card with no fill at all stays clear", Color.TRANSPARENT, rippleColor(clear.getBackground()));
    }

    @Test public void theCommentsScreenTurnsBlackAndAFillPinterestSwapsInLaterFollowsOnTheNextLayout() {
        Settings.BLACK_COMMENTS.save(true);
        FrameLayout screen = sheet(true, "comments_feed", "comment_bottom_bar", "floating_comment_view");
        View feed = fill(screen, 1, card());
        GradientDrawable replyBar = solid();
        fill(screen, 2, replyBar);
        View floating = fill(screen, 3, new ColorDrawable(ELEVATION));
        View photo = fill(screen, View.NO_ID, new ColorDrawable(ELEVATION));
        AmoledBlack.comments(screen);
        assertEquals(Color.BLACK, cardColor(feed.getBackground()));
        assertEquals(Color.BLACK, replyBar.getColor().getDefaultColor());
        assertEquals(Color.BLACK, ((ColorDrawable) floating.getBackground()).getColor());
        assertEquals("a view the screen isn't painted by keeps its color", ELEVATION, ((ColorDrawable) photo.getBackground()).getColor());
        // A full-height sheet gets a plain shape after the screen was handed over.
        GradientDrawable fullHeight = solid();
        feed.setBackground(fullHeight);
        screen.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, fullHeight.getColor().getDefaultColor());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        screen.layout(0, 0, 320, 520);
        assertEquals("Pause gives the gray back on the next layout", ELEVATION, fullHeight.getColor().getDefaultColor());
        assertEquals(ELEVATION, replyBar.getColor().getDefaultColor());
        assertEquals(ELEVATION, ((ColorDrawable) floating.getBackground()).getColor());
    }

    /**
     * Seen on Pinterest 14.42.0 on a phone (#12): opening a video pin's comments showed a gray band
     * across the top of the black list for about a quarter of a second. Pinterest shows a reactions
     * header there in its own gray while the comments load, then hides it. The screen has two of
     * them, one above the list and one laid over its top, and the second one is the band.
     */
    @Test public void theReactionsHeadersShownWhileTheCommentsLoadTurnBlackAndOffGivesTheirGrayBack() {
        Settings.BLACK_COMMENTS.save(true);
        FrameLayout screen = sheet(true, "comments_feed", "comment_bottom_bar", "floating_comment_view",
                "comment_reaction_header", "community_insight_comment_header");
        View reactions = fill(screen, 4, new ColorDrawable(REACTIONS));
        View overList = fill(screen, 5, new ColorDrawable(REACTIONS));
        AmoledBlack.comments(screen);
        assertEquals(Color.BLACK, ((ColorDrawable) reactions.getBackground()).getColor());
        assertEquals("the header over the list", Color.BLACK, ((ColorDrawable) overList.getBackground()).getColor());
        Settings.BLACK_COMMENTS.save(false);
        screen.layout(0, 0, 320, 480);
        assertEquals(REACTIONS, ((ColorDrawable) reactions.getBackground()).getColor());
        assertEquals(REACTIONS, ((ColorDrawable) overList.getBackground()).getColor());
        Settings.BLACK_PIN_MENU.save(true);
        FrameLayout menu = sheet(true, "modal_header", "modal_container", "unused", "comment_reaction_header");
        View inMenu = fill(menu, 4, new ColorDrawable(REACTIONS));
        AmoledBlack.pinMenu(menu);
        assertEquals("a pin's menu doesn't paint the header", REACTIONS, ((ColorDrawable) inMenu.getBackground()).getColor());
    }

    /**
     * The Save to sheet (#31) is handed over before it has a background. Pinterest then gives it a
     * transition between a rounded gray card, while it's part way up, and a square one all the way up.
     * Both turn black on the next layout pass, and the red Create new board button stays red while
     * the gray footer row under it turns black. Painting mutates the transition, which rebuilds its
     * layers, so they're read back from the view.
     */
    @Test public void theSaveToSheetTurnsBlackOnceItHasItsBackgroundAndOffGivesTheGrayBack() {
        Settings.BLACK_SAVE_SHEET.save(true);
        FrameLayout root = sheet(true, "draggable_sheet", "gestalt_sheet_header", "footer_container");
        View draggable = fill(root, 1, null);
        View header = fill(root, 2, null);
        View footer = fill(root, 3, new ColorDrawable(REACTIONS));
        View button = fill(root, View.NO_ID, new ColorDrawable(0xFFE60023));
        AmoledBlack.saveSheet(root);
        GradientDrawable partWay = solid();
        partWay.setCornerRadius(32f);
        GradientDrawable allTheWay = solid();
        draggable.setBackground(new TransitionDrawable(new Drawable[] {partWay, allTheWay}));
        header.setBackground(new ColorDrawable(ELEVATION));
        root.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, layer(draggable, 0));
        assertEquals("all the way up too", Color.BLACK, layer(draggable, 1));
        assertEquals("still rounded part way up", 32f, ((GradientDrawable) ((LayerDrawable) draggable.getBackground()).getDrawable(0)).getCornerRadius(), 0f);
        assertEquals(Color.BLACK, ((ColorDrawable) header.getBackground()).getColor());
        assertEquals("the row under the button", Color.BLACK, ((ColorDrawable) footer.getBackground()).getColor());
        assertEquals("the Create new board button keeps its red", 0xFFE60023, ((ColorDrawable) button.getBackground()).getColor());
        Settings.BLACK_SAVE_SHEET.save(false);
        root.layout(0, 0, 320, 520);
        assertEquals(ELEVATION, layer(draggable, 0));
        assertEquals(ELEVATION, layer(draggable, 1));
        assertEquals(ELEVATION, ((ColorDrawable) header.getBackground()).getColor());
        assertEquals(REACTIONS, ((ColorDrawable) footer.getBackground()).getColor());
        Settings.BLACK_SAVE_SHEET.save(true);
        FrameLayout light = sheet(false, "draggable_sheet");
        View lightSheet = fill(light, 1, new TransitionDrawable(new Drawable[] {solid(), solid()}));
        AmoledBlack.saveSheet(light);
        light.layout(0, 0, 320, 480);
        assertEquals("light mode stays as it is", ELEVATION, layer(lightSheet, 0));
    }

    /** A light red Pinterest tints with, as its search field's clear button and its Create board icon use. */
    private static final int LIGHT_RED = 0xFFFF5A5F;

    /**
     * #48, item 1 (Android 15): the Save to sheet Pinterest opens as a list, and the one for picking
     * a board's section, stayed gray with Black Save to sheet on. Their background, header, search
     * field, list, empty-state footer and loading frame turn black when the sheet is built, its
     * search field's gray parts with them, while a light red tint inside the search field and the
     * red Create board button keep their reds (painting them black was the trap with the grays
     * as Pinterest tints them). Off gives each its color back, and light mode is left alone.
     */
    /**
     * #67, item 3: the Create board row Pinterest pins under the list Save to sheet's boards once
     * they load (create_board_cell_id, a plain color) comes in after the sheet is handed over, and
     * it stayed gray with Black Save to sheet on. It turns black on the sheet's next layout pass,
     * and off gives its color back.
     */
    @Test public void theListSaveSheetsCreateBoardRowTurnsBlackWhenItComesIn() {
        Settings.BLACK_SAVE_SHEET.save(true);
        FrameLayout root = sheet(true, "board_picker_bottom_sheet_view", "create_board_cell_id");
        View outer = fill(root, 1, new ColorDrawable(ELEVATION));
        FrameLayout boards = new FrameLayout(root.getContext());
        root.addView(boards);
        AmoledBlack.listSaveSheet(root);
        assertEquals(Color.BLACK, color(outer));
        LinearLayout row = new LinearLayout(root.getContext());
        row.setId(2);
        row.setBackground(new ColorDrawable(ELEVATION));
        boards.addView(row);
        root.layout(0, 0, 320, 480);
        assertEquals("the Create board row", Color.BLACK, color(row));
        Settings.BLACK_SAVE_SHEET.save(false);
        root.layout(0, 0, 320, 520);
        assertEquals("off", ELEVATION, color(row));
    }

    @Test public void theListSaveSheetTurnsBlackAndKeepsItsReds() {
        Settings.BLACK_SAVE_SHEET.save(true);
        FrameLayout root = sheet(true, "board_picker_bottom_sheet_view", "bottom_sheet_view", "header_view",
                "fl_empty_state_footer_text", "p_recycler_view", "loading_container", "board_picker_search_bar");
        View outer = fill(root, 1, new ColorDrawable(ELEVATION));
        GradientDrawable rounded = solid();
        rounded.setCornerRadius(32f);
        View inner = fill(root, 2, rounded);
        View header = fill(root, 3, new ColorDrawable(ELEVATION));
        View footer = fill(root, 4, new ColorDrawable(REACTIONS));
        View list = fill(root, 5, new ColorDrawable(ELEVATION));
        View loading = fill(root, 6, new ColorDrawable(ELEVATION));
        FrameLayout search = new FrameLayout(root.getContext());
        search.setId(7);
        search.setBackground(solid());
        View field = new View(root.getContext());
        field.setBackground(solid());
        field.setBackgroundTintList(ColorStateList.valueOf(SECONDARY));
        View clear = new View(root.getContext());
        clear.setBackground(solid());
        ColorStateList red = ColorStateList.valueOf(LIGHT_RED);
        clear.setBackgroundTintList(red);
        search.addView(field);
        search.addView(clear);
        root.addView(search);
        View button = fill(root, View.NO_ID, new ColorDrawable(0xFFE60023));
        AmoledBlack.listSaveSheet(root);
        for (View view : new View[] {outer, header, list, loading}) assertEquals(Color.BLACK, color(view));
        assertEquals("the empty-state footer", Color.BLACK, color(footer));
        assertEquals("the rounded card", Color.BLACK, ((GradientDrawable) inner.getBackground()).getColor().getDefaultColor());
        assertEquals("still rounded", 32f, ((GradientDrawable) inner.getBackground()).getCornerRadius(), 0f);
        assertEquals("the search field", Color.BLACK, ((GradientDrawable) search.getBackground()).getColor().getDefaultColor());
        assertEquals("its gray part", Color.BLACK, field.getBackgroundTintList().getDefaultColor());
        assertSame("a light red tint stays", red, clear.getBackgroundTintList());
        assertEquals("the Create board button keeps its red", 0xFFE60023, color(button));
        // The fills come back on a layout pass and keep their black.
        root.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(outer));
        assertSame(red, clear.getBackgroundTintList());
        Settings.BLACK_SAVE_SHEET.save(false);
        root.layout(0, 0, 320, 520);
        assertEquals(ELEVATION, color(outer));
        assertEquals(REACTIONS, color(footer));
        assertEquals(ELEVATION, ((GradientDrawable) inner.getBackground()).getColor().getDefaultColor());
        assertEquals(ELEVATION, ((GradientDrawable) search.getBackground()).getColor().getDefaultColor());
        assertEquals(SECONDARY, field.getBackgroundTintList().getDefaultColor());
        assertSame(red, clear.getBackgroundTintList());

        Settings.BLACK_SAVE_SHEET.save(true);
        FrameLayout light = sheet(false, "board_picker_bottom_sheet_view");
        View lightSheet = fill(light, 1, new ColorDrawable(0xFFFFFFFF));
        AmoledBlack.listSaveSheet(light);
        assertEquals("light mode stays as it is", 0xFFFFFFFF, color(lightSheet));
    }

    /** The color of [view]'s background layer [index], a solid shape. */
    private static int layer(View view, int index) {
        return ((GradientDrawable) ((LayerDrawable) view.getBackground()).getDrawable(index)).getColor().getDefaultColor();
    }

    /** The views of a Gestalt sheet as 14.44.0 builds them, in the order gestaltSheet reads them. */
    private static FrameLayout gestalt(boolean night) {
        return sheet(night, "draggable_sheet", "gestalt_sheet_header", "gestalt_sheet_container", "sheet_overlay_container",
                "sheet_scroll_view", "sheet_scroll_inner_layout", "gestalt_sheet_footer", "footer_container");
    }

    /** The views of a lego menu as 14.44.0 builds them, in the order legoModal reads them. */
    private static FrameLayout lego(boolean night) {
        return sheet(night, "modal_header", "modal_container", "lego_modal_scroll_view", "lego_modal_container",
                "lego_modal_content_container", "lego_close_container", "lego_close_container_sticky");
    }

    /** A sheet inside [outer] that finds the same ids. */
    private static FrameLayout inside(FrameLayout outer) {
        Resources resources = outer.getResources();
        FrameLayout inner = new FrameLayout(outer.getContext()) {
            @Override public Resources getResources() { return resources; }
        };
        outer.addView(inner);
        return inner;
    }

    /** Pinterest's #3a3a41 buttons and Create's tiles, which keep their gray. */
    private static final int BUTTON = 0xFF3A3A41;

    @Test public void theOtherSheetsTurnBlackOnTheirOwnSwitchAndKeepTheirButtonsGray() {
        Settings.BLACK_SHEETS.save(true);
        FrameLayout create = gestalt(true);
        View card = fill(create, 1, card());
        View footer = fill(create, 7, new ColorDrawable(REACTIONS));
        View tile = fill(create, View.NO_ID, new ColorDrawable(BUTTON));
        AmoledBlack.gestaltSheet(create);
        assertEquals(Color.BLACK, cardColor(card.getBackground()));
        assertEquals("the row holding its buttons", Color.BLACK, color(footer));
        assertEquals("Create's tiles keep their gray", BUTTON, color(tile));
        Settings.BLACK_SHEETS.save(false);
        create.layout(0, 0, 320, 480);
        assertEquals(ELEVATION, cardColor(card.getBackground()));
        assertEquals(REACTIONS, color(footer));
        Settings.BLACK_SHEETS.save(true);
        FrameLayout light = gestalt(false);
        View lightCard = fill(light, 1, card());
        AmoledBlack.gestaltSheet(light);
        light.layout(0, 0, 320, 480);
        assertEquals("light mode stays as it is", ELEVATION, cardColor(lightCard.getBackground()));
    }

    /**
     * Seen on a Galaxy S25 (14.44.0): Add collaborators showed its board as a #222226 card on the
     * black sheet. The card is Pinterest's see-through secondary gray, set as a plain color once the
     * board is in, and it read as the sheet's own gray before.
     */
    @Test public void addCollaboratorsBoardCardTurnsBlackWithItsSheetAndOffGivesItsGrayBack() {
        Settings.BLACK_SHEETS.save(true);
        FrameLayout collaborators = sheet(true, "draggable_sheet", "gestalt_sheet_header", "gestalt_sheet_container",
                "sheet_overlay_container", "sheet_scroll_view", "sheet_scroll_inner_layout", "gestalt_sheet_footer",
                "footer_container", "collab_board_rep");
        AmoledBlack.gestaltSheet(collaborators);
        View board = fill(collaborators, 9, new ColorDrawable(0x4D72727E));
        View other = fill(collaborators, View.NO_ID, new ColorDrawable(0x4D72727E));
        collaborators.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(board));
        assertEquals("other see-through grays keep theirs", 0x4D72727E, color(other));
        Settings.BLACK_SHEETS.save(false);
        collaborators.layout(0, 0, 320, 490);
        assertEquals(0x4D72727E, color(board));
    }

    /** A pin's details drawer as 14.45.0 builds it, in the order pinDetails reads its views. */
    private static FrameLayout pinDetails(boolean night) {
        return sheet(night, "metadata_drawer_bottom_sheet", "drag_handle_container", "metadata_drawer_footer",
                "footer_container", "metadata_drawer_footer_fade");
    }

    /** The fade over the drawer's buttons, Pinterest's sheet_footer_background: the gray at the bottom, clear on top. */
    private static GradientDrawable footerFade() {
        return new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[] {ELEVATION, 0x0033332E});
    }

    /**
     * Seen on a Galaxy S25 (14.45.0, #21): the drawer a pin's chevron slides up stayed gray under
     * every black switch. Its fade is a gradient, which would leave a gray band over the buttons.
     */
    @Test public void aPinsDetailsDrawerTurnsBlackFadeIncludedAndOffGivesItAllBack() {
        Settings.BLACK_SHEETS.save(true);
        FrameLayout drawer = pinDetails(true);
        GradientDrawable sheet = solid();
        GradientDrawable handle = solid();
        GradientDrawable fade = footerFade();
        fill(drawer, 1, sheet);
        fill(drawer, 2, handle);
        View footer = fill(drawer, 4, new ColorDrawable(REACTIONS));
        fill(drawer, 5, fade);
        View button = fill(drawer, View.NO_ID, new ColorDrawable(BUTTON));
        AmoledBlack.pinDetails(drawer);
        assertEquals(Color.BLACK, sheet.getColor().getDefaultColor());
        assertEquals("the strip with the drag handle", Color.BLACK, handle.getColor().getDefaultColor());
        assertEquals("the row holding its buttons", Color.BLACK, color(footer));
        assertArrayEquals("still a fade, from black", new int[] {Color.BLACK, Color.TRANSPARENT}, fade.getColors());
        assertEquals("Visit site and Save keep their gray", BUTTON, color(button));
        Settings.BLACK_SHEETS.save(false);
        drawer.layout(0, 0, 320, 480);
        assertEquals(ELEVATION, sheet.getColor().getDefaultColor());
        assertEquals(REACTIONS, color(footer));
        assertArrayEquals(new int[] {ELEVATION, 0x0033332E}, fade.getColors());
    }

    @Test public void aPinsDetailsDrawerStaysAsItIsInLightMode() {
        Settings.BLACK_SHEETS.save(true);
        FrameLayout drawer = pinDetails(false);
        GradientDrawable sheet = solid();
        GradientDrawable fade = footerFade();
        fill(drawer, 1, sheet);
        fill(drawer, 5, fade);
        AmoledBlack.pinDetails(drawer);
        drawer.layout(0, 0, 320, 480);
        assertEquals(ELEVATION, sheet.getColor().getDefaultColor());
        assertArrayEquals(new int[] {ELEVATION, 0x0033332E}, fade.getColors());
    }

    @Test public void aSheetWithASwitchOfItsOwnKeepsItWhicheverIsHandedOverFirst() {
        Settings.BLACK_SHEETS.save(true);
        FrameLayout save = gestalt(true);
        View saveCard = fill(save, 1, card());
        AmoledBlack.saveSheet(save);
        AmoledBlack.gestaltSheet(save);
        save.layout(0, 0, 320, 480);
        assertEquals("Black Save to sheet is off", ELEVATION, cardColor(saveCard.getBackground()));
        Settings.BLACK_SHEETS.save(false);
        Settings.BLACK_SAVE_SHEET.save(true);
        save.layout(0, 0, 320, 520);
        assertEquals(Color.BLACK, cardColor(saveCard.getBackground()));

        Settings.BLACK_SAVE_SHEET.save(false);
        Settings.BLACK_SHEETS.save(true);
        FrameLayout menu = lego(true);
        GradientDrawable rounded = new GradientDrawable();
        rounded.setColor(REACTIONS);
        menu.setBackground(rounded);
        AmoledBlack.legoModal(menu);
        assertEquals(Color.BLACK, rounded.getColor().getDefaultColor());
        FrameLayout pin = inside(menu);
        View list = fill(pin, 2, new ColorDrawable(ELEVATION));
        AmoledBlack.pinMenu(pin);
        menu.layout(0, 0, 320, 480);
        assertEquals("Black pin menu is off, so the menu around it is gray again", REACTIONS, rounded.getColor().getDefaultColor());
        assertEquals(ELEVATION, color(list));
        Settings.BLACK_SHEETS.save(false);
        Settings.BLACK_PIN_MENU.save(true);
        menu.layout(0, 0, 320, 520);
        assertEquals(Color.BLACK, rounded.getColor().getDefaultColor());
        assertEquals(Color.BLACK, color(list));
    }

    @Test public void aLegoMenuTurnsBlackWithItsOwnCardOnceItsViewsAreInAndKeepsCloseGray() {
        Settings.BLACK_SHEETS.save(true);
        FrameLayout menu = lego(true);
        GradientDrawable rounded = new GradientDrawable();
        rounded.setColor(REACTIONS);
        rounded.setCornerRadius(32f);
        menu.setBackground(rounded);
        AmoledBlack.legoModal(menu);
        View sticky = fill(menu, 7, new ColorDrawable(REACTIONS));
        View scroll = fill(menu, 3, new ColorDrawable(REACTIONS));
        View close = fill(menu, View.NO_ID, new ColorDrawable(BUTTON));
        menu.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, rounded.getColor().getDefaultColor());
        assertEquals("still rounded", 32f, rounded.getCornerRadius(), 0f);
        assertEquals(Color.BLACK, color(sticky));
        assertEquals(Color.BLACK, color(scroll));
        assertEquals("Close keeps its gray", BUTTON, color(close));
        Settings.BLACK_SHEETS.save(false);
        menu.layout(0, 0, 320, 520);
        assertEquals(REACTIONS, rounded.getColor().getDefaultColor());
        assertEquals(REACTIONS, color(sticky));
        assertEquals(REACTIONS, color(scroll));
    }

    @Test public void theBarOverABoardTurnsBlackThroughItsTintAndOffGivesBackTheTintItHad() {
        Settings.BLACK_BOARDS.save(true);
        View bar = fill(sheet(true), View.NO_ID, solid());
        AmoledBlack.boardToolBar(bar);
        assertEquals(Color.BLACK, bar.getBackgroundTintList().getDefaultColor());
        Settings.BLACK_BOARDS.save(false);
        bar.layout(0, 0, 320, 64);
        assertNull("it had none", bar.getBackgroundTintList());
        Settings.BLACK_BOARDS.save(true);
        View light = fill(sheet(false), View.NO_ID, solid());
        AmoledBlack.boardToolBar(light);
        assertNull("light mode stays as it is", light.getBackgroundTintList());
    }

    /**
     * Seen on a Galaxy S22 (14.44.0): a hardware layer with a color filter on the row left the
     * buttons gray, so each button's own tint is what changes. The row is handed over before
     * Compose puts its buttons in, and Pinterest tints a button again when it's picked.
     */
    @Test public void theProfileFilterButtonsTurnBlackThroughTheirTintAndThePickedOneStaysWhite() {
        Settings.BLACK_BOARDS.save(true);
        FrameLayout row = sheet(true);
        AmoledBlack.profileFilters(row);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.setContentView(row);
        ColorStateList gray = toggleTint();
        View button = filterButton(row, gray);
        row.layout(0, 0, 320, 48);
        ColorStateList tint = button.getBackgroundTintList();
        assertEquals("the buttons' gray", Color.BLACK, tint.getDefaultColor());
        assertEquals("a picked button", Color.WHITE, tint.getColorForState(PICKED, Color.TRANSPARENT));
        // Picking a button: Pinterest hands it its tint again.
        button.setBackgroundTintList(gray);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("black again by the next frame", Color.BLACK, button.getBackgroundTintList().getDefaultColor());
        Settings.BLACK_BOARDS.save(false);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertSame("off gives back Pinterest's tint", gray, button.getBackgroundTintList());
        Settings.BLACK_BOARDS.save(true);
        FrameLayout light = sheet(false);
        AmoledBlack.profileFilters(light);
        View lightButton = filterButton(light, gray);
        light.layout(0, 0, 320, 48);
        assertSame("light mode stays as it is", gray, lightButton.getBackgroundTintList());
    }

    private static final int[] PRESSED = {android.R.attr.state_pressed};

    /**
     * #48, seen on the API 36 emulator (14.45.0): the filter buttons on a profile's Collages tab
     * are Pinterest's opaque secondary gray, which the levels curve alone left #0C0C04. At rest the
     * gray turns pure black, while a pressed button's lighter gray keeps the curve so a press still
     * shows, and a picked one stays white.
     */
    @Test public void anOpaqueFilterGrayTurnsPureBlackAndAPressStillShows() {
        Settings.BLACK_BOARDS.save(true);
        FrameLayout row = sheet(true);
        AmoledBlack.profileFilters(row);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        activity.setContentView(row);
        ColorStateList gray = new ColorStateList(new int[][] {PICKED, PRESSED, new int[0]},
                new int[] {Color.WHITE, 0xFF6A6A64, SECONDARY});
        View button = filterButton(row, gray);
        row.layout(0, 0, 320, 48);
        ColorStateList tint = button.getBackgroundTintList();
        assertEquals("at rest", Color.BLACK, tint.getDefaultColor());
        assertEquals("at rest, asked by state", Color.BLACK, tint.getColorForState(new int[0], Color.TRANSPARENT));
        assertEquals("a press keeps the curve", AmoledGrays.leveled(0xFF6A6A64), tint.getColorForState(PRESSED, Color.TRANSPARENT));
        assertTrue("and still shows", tint.getColorForState(PRESSED, Color.TRANSPARENT) != Color.BLACK);
        assertEquals("a picked button", Color.WHITE, tint.getColorForState(PICKED, Color.TRANSPARENT));
        Settings.BLACK_BOARDS.save(false);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertSame("off gives back Pinterest's tint", gray, button.getBackgroundTintList());
    }

    private static final int[] PICKED = {android.R.attr.state_selected};

    /**
     * A filter button's tint the way Pinterest's default button toggle gives it at night (14.44.0):
     * white when picked, otherwise base_color_grayscale_translucent_400, a light gray at 30% that
     * reads #333339 over the page.
     */
    private static ColorStateList toggleTint() {
        return new ColorStateList(new int[][] {PICKED, new int[0]}, new int[] {Color.WHITE, 0x4D72727E});
    }

    /** One of the row's buttons, a rounded fill under a tint, added after the row was handed over. */
    private static View filterButton(FrameLayout row, ColorStateList tint) {
        View button = fill(row, View.NO_ID, solid());
        button.setBackgroundTintList(tint);
        return button;
    }

    /**
     * Seen on a Galaxy S25 (14.44.0): the empty header on Edit board stayed #333339. Its gray is
     * sema_color_background_secondary, a light gray at 30% at night that reads #333339 over the page,
     * and Pinterest's rounded image view keeps it as a small bitmap, not as a color.
     */
    @Test public void theEmptyBoardHeaderTurnsBlackOnceItsViewsAreInAndOffGivesTheGrayBack() {
        Bitmap gray = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        gray.eraseColor(0x4D72727E);
        Drawable rounded = new BitmapDrawable(null, gray);
        Drawable roundedBlur = new BitmapDrawable(null, gray);
        // Another test class in this sandbox may have read the ids from resources of its own.
        AmoledBoards.headerImage = -1;
        AmoledBoards.headerBlur = -1;
        Settings.BLACK_BOARDS.save(true);
        FrameLayout header = sheet(true, "board_header_image", "board_header_image_blur");
        AmoledBlack.boardHeader(header);
        View image = fill(header, 1, rounded);
        View blur = fill(header, 2, roundedBlur);
        header.layout(0, 0, 320, 180);
        assertEquals(Color.BLACK, color(image));
        assertEquals("its blurred copy", Color.BLACK, color(blur));
        header.layout(0, 0, 320, 190);
        assertEquals("a second pass keeps it black", Color.BLACK, color(image));
        Settings.BLACK_BOARDS.save(false);
        header.layout(0, 0, 320, 200);
        assertSame(rounded, image.getBackground());
        assertSame(roundedBlur, blur.getBackground());
    }

    @Test public void eachSheetFollowsItsOwnSwitchAndLightModeIsLeftAlone() {
        Settings.BLACK_COMMENTS.save(true);
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        View list = fill(menu, 2, new ColorDrawable(ELEVATION));
        AmoledBlack.pinMenu(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals("the comments switch leaves a pin's menu alone", ELEVATION, ((ColorDrawable) list.getBackground()).getColor());
        FrameLayout light = sheet(false, "comments_feed", "comment_bottom_bar", "floating_comment_view");
        View floating = fill(light, 3, new ColorDrawable(ELEVATION));
        AmoledBlack.comments(light);
        light.layout(0, 0, 320, 480);
        assertEquals(ELEVATION, ((ColorDrawable) floating.getBackground()).getColor());
    }

    /**
     * Seen on Pinterest 14.43.0 (#21): the quick replies above the reply box (the emoji and "Love
     * it!" buttons) stayed #222226 on the black comments sheet. Each is a small Gestalt button whose
     * gray is a background tint (set on the button and again on the ripple's shape), so the shape's
     * own color never shows, and Pinterest adds them to their row after the screen is built.
     */
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theQuickRepliesAddedAfterTheCommentsAreBuiltTurnBlackAndOffGivesTheirGrayBack() {
        Settings.BLACK_COMMENTS.save(true);
        FrameLayout screen = sheet(true, "comments_feed", "comment_bottom_bar", "floating_comment_view",
                "comment_reaction_header", "community_insight_comment_header", "comment_starters");
        LinearLayout row = new LinearLayout(screen.getContext());
        row.setId(6);
        screen.addView(row);
        View early = quickReply(true);
        row.addView(early);
        AmoledBlack.comments(screen);
        assertEquals("a quick reply already in the row turns black with the sheet", Color.BLACK, shownTint(early));
        View later = quickReply(true);
        row.addView(later);
        screen.layout(0, 0, 320, 480);
        assertEquals("one added after the build turns black on the next layout", Color.BLACK, shownTint(later));
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        screen.layout(0, 0, 320, 520);
        assertEquals("Pause gives the gray back", REACTIONS, shownTint(later));
        PauseForTests.resume();
        screen.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, shownTint(later));
        Settings.BLACK_COMMENTS.save(false);
        screen.layout(0, 0, 320, 520);
        assertEquals("the switch off gives the gray back", REACTIONS, shownTint(early));
        assertEquals(REACTIONS, shownTint(later));

        Settings.BLACK_COMMENTS.save(true);
        Settings.BLACK_PIN_MENU.save(true);
        FrameLayout menu = sheet(true, "modal_header", "modal_container", "comment_starters");
        LinearLayout menuRow = new LinearLayout(menu.getContext());
        menuRow.setId(3);
        menu.addView(menuRow);
        View inMenu = quickReply(true);
        menuRow.addView(inMenu);
        AmoledBlack.pinMenu(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals("a pin's menu doesn't paint a row of buttons", REACTIONS, shownTint(inMenu));
        FrameLayout light = sheet(false, "comments_feed", "comment_bottom_bar", "floating_comment_view",
                "comment_reaction_header", "community_insight_comment_header", "comment_starters");
        LinearLayout lightRow = new LinearLayout(light.getContext());
        lightRow.setId(6);
        light.addView(lightRow);
        View day = quickReply(false);
        lightRow.addView(day);
        AmoledBlack.comments(light);
        light.layout(0, 0, 320, 480);
        assertEquals("light mode is left alone", REACTIONS, shownTint(day));
    }

    /** A quick reply the way 14.43.0's GestaltButton colors one: a ripple over a shape, tinted on the button and on the shape. */
    private static View quickReply(boolean night) {
        LinearLayout chip = seeMoreCard(night, Color.WHITE);
        ColorStateList gray = ColorStateList.valueOf(REACTIONS);
        chip.setBackgroundTintList(gray);
        ((LayerDrawable) chip.getBackground()).getDrawable(0).mutate().setTintList(gray);
        return chip;
    }

    /** The color the chip's background draws in its middle, which is what a viewer sees. */
    private static int shownTint(View chip) {
        Drawable background = chip.getBackground();
        background.setBounds(0, 0, 40, 40);
        Bitmap drawn = Bitmap.createBitmap(40, 40, Bitmap.Config.ARGB_8888);
        background.draw(new Canvas(drawn));
        return drawn.getPixel(20, 20);
    }

    /**
     * Seen on Pinterest 14.41.0 (#12): the comments screen fills the window, keeps the status bar's
     * height as its top padding and draws nothing there, so the window's #18181B stayed a gray band
     * above the black list.
     */
    @Test public void theBandUnderTheStatusBarGoesBlackWithTheCommentsAndOnlyWhileTheyAre() {
        Settings.BLACK_COMMENTS.save(true);
        Settings.BLACK_PIN_MENU.save(true);
        FrameLayout screen = sheet(true, "comments_feed", "comment_bottom_bar", "floating_comment_view");
        screen.setPadding(0, 136, 0, 0);
        AmoledBlack.comments(screen);
        screen.layout(0, 0, 320, 480);
        assertEquals(Arrays.asList(new Rect(0, 0, 320, 136)), blackDrawn(screen));
        screen.setPadding(0, 96, 0, 0);
        screen.layout(0, 0, 360, 480);
        assertEquals("the band follows the padding on the next layout", Arrays.asList(new Rect(0, 0, 360, 96)), blackDrawn(screen));
        AmoledBlack.comments(screen);
        assertEquals("handing the same screen over again adds no second band", 1, blackDrawn(screen).size());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        screen.layout(0, 0, 320, 480);
        assertEquals("Pause takes the band away", 0, blackDrawn(screen).size());
        PauseForTests.resume();
        screen.layout(0, 0, 320, 520);
        assertEquals(1, blackDrawn(screen).size());
        Settings.BLACK_COMMENTS.save(false);
        screen.layout(0, 0, 320, 480);
        assertEquals("the switch off takes the band away", 0, blackDrawn(screen).size());
        Settings.BLACK_COMMENTS.save(true);
        screen.setBackground(new ColorDrawable(PAGE));
        screen.layout(0, 0, 320, 520);
        assertEquals("a screen with its own background keeps it", 0, blackDrawn(screen).size());

        FrameLayout light = sheet(false, "comments_feed", "comment_bottom_bar", "floating_comment_view");
        light.setPadding(0, 136, 0, 0);
        AmoledBlack.comments(light);
        light.layout(0, 0, 320, 480);
        assertEquals("light mode is left alone", 0, blackDrawn(light).size());
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        menu.setPadding(0, 136, 0, 0);
        AmoledBlack.pinMenu(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals("a pin's menu gets no band", 0, blackDrawn(menu).size());
    }

    /**
     * Seen on an API 36 emulator: under a black pin menu and a black comments sheet the strip behind
     * the gesture handle stayed the pin page's #18181B, a gray band across the sheet's last rows.
     */
    @Test public void theStripUnderABlackSheetTurnsBlackAndGetsItsColorBackWhenTheSheetLeaves() {
        Settings.BLACK_PIN_MENU.save(true);
        AmoledStrip.gestureStrip = STRIP;
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        fill(menu, 2, new ColorDrawable(ELEVATION));
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        AmoledBlack.pinMenu(menu);
        assertEquals("a menu that isn't open yet painted the strip", PAGE, color(strip));
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(strip));
        AmoledBlack.bottomBar(bar);
        assertEquals("a bar that isn't black took the strip from the open menu", Color.BLACK, color(strip));
        window.removeView(menu);
        assertEquals("the menu left and the strip kept its black", PAGE, color(strip));
    }

    /** A black bar doesn't hold the strip: once the black menu leaves, the strip is Pinterest's again. */
    @Test public void aSheetLeavingABlackBarsWindowGivesTheStripItsColorBack() {
        Settings.BLACK_PIN_MENU.save(true);
        Settings.BLACK_BOTTOM_BAR.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        AmoledBlack.bottomBar(bar);
        assertEquals(PAGE, color(strip));
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        AmoledBlack.pinMenu(menu);
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(strip));
        window.removeView(menu);
        assertEquals("the black bar kept the strip black after the menu left", PAGE, color(strip));
        strip.getViewTreeObserver().dispatchOnPreDraw();
        AmoledBlack.bottomBar(bar);
        assertEquals(PAGE, color(strip));
    }

    /**
     * #56: a screen holding two black sheets is taken out of the window in one go. Each sheet still
     * looked open to the other on its way out, so the strip was painted black as they left and Home
     * kept a black strip until its bar next drew.
     */
    @Test public void blackSheetsLeavingTogetherGiveTheStripItsColorBack() {
        Settings.BLACK_PIN_MENU.save(true);
        Settings.BLACK_SHEETS.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        FrameLayout screen = new FrameLayout(bar.getContext());
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        FrameLayout drawer = pinDetails(true);
        AmoledBlack.pinMenu(menu);
        AmoledBlack.pinDetails(drawer);
        screen.addView(menu);
        screen.addView(drawer);
        window.addView(screen);
        menu.layout(0, 0, 320, 480);
        drawer.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(strip));
        window.removeView(screen);
        assertEquals("two sheets leaving together left the strip black", PAGE, color(strip));
    }

    /**
     * #56: Pinterest hides a black sheet and keeps it in the window. Nothing left the window, so the
     * strip kept the sheet's black over the page until the bar next drew.
     */
    @Test public void aBlackSheetHiddenInItsWindowGivesTheStripItsColorBackOnTheNextFrame() {
        Settings.BLACK_PIN_MENU.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        AmoledBlack.pinMenu(menu);
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(strip));
        menu.setVisibility(View.GONE);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("a hidden sheet kept the strip black", PAGE, color(strip));
        menu.setVisibility(View.VISIBLE);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("shown again, with no layout pass", Color.BLACK, color(strip));
    }

    /** Pinterest gives the strip each page's own color, and the color it had under the sheet isn't that page's. */
    @Test public void aStripPinterestRecoloredSinceItWasPaintedKeepsPinterestsColor() {
        Settings.BLACK_PIN_MENU.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        strip.setBackgroundColor(0xFF222226);
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        AmoledBlack.pinMenu(menu);
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(strip));
        strip.setBackgroundColor(PAGE);
        window.removeView(menu);
        assertEquals("the color the strip had under the menu was put on another page", PAGE, color(strip));
    }

    @Test public void aStripPinterestColorsAgainAfterABlackSheetLeftKeepsPinterestsColor() {
        Settings.BLACK_PIN_MENU.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP);
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        AmoledBlack.pinMenu(menu);
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        strip.setBackgroundColor(0xFF222226);
        strip.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("the open menu lost its black strip", Color.BLACK, color(strip));
        window.removeView(menu);
        strip.setBackgroundColor(0xFF2B2B2F);
        strip.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(0xFF2B2B2F, color(strip));
    }

    /**
     * Seen on a Galaxy S25 with three-button navigation: the window draws its own navigation bar
     * band over the strip, in the gray Pinterest gives the window for each page and sheet.
     */
    @Test public void theWindowsOwnNavigationBarBandGoesBlackWithTheStripUnderABlackSheet() {
        Settings.BLACK_PIN_MENU.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View band = new View(bar.getContext());
        band.setId(android.R.id.navigationBarBackground);
        band.setBackgroundColor(0xFF222226);
        window.addView(band);
        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        AmoledBlack.pinMenu(menu);
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(band));
        // Pinterest gives the window the sheet's page gray while it's open.
        band.setBackgroundColor(PAGE);
        band.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, color(band));
        window.removeView(menu);
        assertEquals(PAGE, color(band));
        band.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("the menu left and the band turned black anyway", PAGE, color(band));
    }

    private static int keepers(View window) {
        return frameListeners(window, "Keeper").size();
    }

    /** The window's own navigation bar band, in the gray the window gives it. */
    private static View windowBand(FrameLayout window) {
        View band = new View(window.getContext());
        band.setId(android.R.id.navigationBarBackground);
        band.setBackgroundColor(STARTING_BAND);
        window.addView(band);
        return band;
    }

    /**
     * Each band painted black once was looked at before every frame for the rest of the window's
     * life, searching the open sheets each time. Once neither Black gesture strip nor a black sheet
     * in the window could want it black, its keeper stops. A black sheet painting it again starts
     * the keeper again, the way it first started, and so does a switch turned on again.
     */
    @Test @Config(qualifiers = "night")
    public void theStripsKeepersStopOnceNothingCouldWantTheStripBlack() {
        Settings.BLACK_PIN_MENU.save(true);
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View strip = window.findViewById(STRIP), band = windowBand(window);
        AmoledBlack.bottomBar(bar);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, color(strip));
        assertEquals("one keeper for the strip and one for the window's band", 2, keepers(window));
        AmoledBlack.bottomBar(bar);
        assertEquals("one each however often they're painted", 2, keepers(window));

        Settings.BLACK_GESTURE_STRIP.save(false);
        AmoledBlack.bottomBar(bar);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(PAGE, color(strip));
        assertEquals(STARTING_BAND, color(band));
        assertEquals("nothing could want the strip black", 0, keepers(window));
        strip.setBackgroundColor(0xFF2B2B2F);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("Pinterest's colors are its own", 0xFF2B2B2F, color(strip));

        FrameLayout menu = sheet(true, "modal_header", "modal_container");
        AmoledBlack.pinMenu(menu);
        window.addView(menu);
        menu.layout(0, 0, 320, 480);
        assertEquals(Color.BLACK, color(strip));
        assertEquals("the black menu kept them again", 2, keepers(window));
        strip.setBackgroundColor(PAGE);
        menu.setVisibility(View.INVISIBLE);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("a hidden menu doesn't want the strip black", PAGE, color(strip));
        assertEquals("a black menu in the window could again", 2, keepers(window));
        menu.setVisibility(View.VISIBLE);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("shown again, with no layout pass", Color.BLACK, color(strip));
        window.removeView(menu);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(PAGE, color(strip));
        assertEquals(0, keepers(window));

        Settings.BLACK_GESTURE_STRIP.save(true);
        assertEquals("the switch on again", 2, keepers(window));
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("black again with no draw of the bar", Color.BLACK, color(strip));
        assertEquals(Color.BLACK, color(band));
    }

    /**
     * Pinterest swaps the window's band for a new one, and the one painted before is gone. Its keeper
     * stops rather than running before every frame with nothing to look at.
     */
    @Test @Config(qualifiers = "night")
    public void aKeeperWhoseBandIsGoneStops() {
        Settings.BLACK_GESTURE_STRIP.save(true);
        AmoledStrip.gestureStrip = STRIP;
        LinearLayout bar = bar(true);
        FrameLayout window = window(bar);
        View band = windowBand(window);
        AmoledBlack.bottomBar(bar);
        assertEquals(2, keepers(window));
        window.removeView(band);
        // The band is collected: what its keeper holds of it is cleared.
        for (Object keeper : frameListeners(window, "Keeper")) {
            java.lang.ref.WeakReference<?> held = ReflectionHelpers.getField(keeper, "band");
            if (held.get() == band) held.clear();
        }
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("only the strip's keeper is left", 1, keepers(window));
        View strip = window.findViewById(STRIP);
        strip.setBackgroundColor(PAGE);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(Color.BLACK, color(strip));
    }

    /** A window on show holding the bar and the strip behind the gesture handle, in a pin page's gray. */
    private static FrameLayout window(LinearLayout bar) {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout window = new FrameLayout(bar.getContext());
        window.addView(bar);
        View strip = new View(bar.getContext());
        strip.setId(STRIP);
        strip.setBackgroundColor(PAGE);
        window.addView(strip);
        activity.setContentView(window);
        return window;
    }

    private static int color(View strip) {
        return ((ColorDrawable) strip.getBackground()).getColor();
    }

    /** The black rectangles the view draws, in its own coordinates, overlay included. */
    private static List<Rect> blackDrawn(View view) {
        List<Rect> drawn = new ArrayList<>();
        view.draw(new Canvas(Bitmap.createBitmap(400, 600, Bitmap.Config.ARGB_8888)) {
            @Override public void drawRect(Rect rect, Paint paint) {
                if (paint.getColor() == Color.BLACK) drawn.add(new Rect(rect));
            }
        });
        return drawn;
    }

    /**
     * A sheet like the ones Pinterest hands over, in dark mode or light. Its resources know the ids
     * its fills are found by, numbered from 1 in the order given.
     */
    private static FrameLayout sheet(boolean night, String... names) {
        Context base = RuntimeEnvironment.getApplication();
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.uiMode = (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO)
                | (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        Context themed = base.createConfigurationContext(configuration);
        Resources original = themed.getResources();
        List<String> known = Arrays.asList(names);
        Resources resources = new Resources(themed.getAssets(), original.getDisplayMetrics(), original.getConfiguration()) {
            @Override public int getIdentifier(String name, String type, String owner) {
                return known.indexOf(name) + 1;
            }
        };
        return new FrameLayout(themed) {
            @Override public Resources getResources() { return resources; }
        };
    }

    /** A view in the sheet with one of its ids and a background. */
    private static View fill(FrameLayout sheet, int id, Drawable background) {
        View view = new View(sheet.getContext());
        view.setId(id);
        view.setBackground(background);
        sheet.addView(view);
        return view;
    }

    /** A sheet's rounded card the way Pinterest's layer list builds it: a clear layer under the gray shape. */
    private static LayerDrawable card() {
        GradientDrawable clear = new GradientDrawable();
        clear.setColor(Color.TRANSPARENT);
        return new LayerDrawable(new Drawable[] {clear, solid()});
    }

    private static GradientDrawable solid() {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(ELEVATION);
        return shape;
    }

    private static int cardColor(Drawable card) {
        return ((GradientDrawable) ((LayerDrawable) card).getDrawable(1)).getColor().getDefaultColor();
    }

    /** A See more card the way 14.42.0's bento_card_background builds it: a rounded shape in the secondary gray under a ripple. */
    private static LinearLayout seeMoreCard(boolean night) {
        return seeMoreCard(night, SECONDARY);
    }

    private static LinearLayout seeMoreCard(boolean night, int fill) {
        LinearLayout card = new LinearLayout(sheet(night).getContext());
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(16f);
        shape.setColor(fill);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), shape, null));
        return card;
    }

    private static int rippleColor(Drawable ripple) {
        return ((GradientDrawable) ((LayerDrawable) ripple).getDrawable(0)).getColor().getDefaultColor();
    }

    /** A bar like Pinterest's, holding a plain tab row with the gray rounded shape. */
    private static LinearLayout bar(boolean night) {
        Context base = RuntimeEnvironment.getApplication();
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.uiMode = (night ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO)
                | (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK);
        LinearLayout bar = new LinearLayout(base.createConfigurationContext(configuration));
        LinearLayout tabs = new LinearLayout(bar.getContext());
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(48f);
        shape.setColor(ELEVATION);
        tabs.setBackground(shape);
        bar.addView(tabs);
        return bar;
    }

    private static GradientDrawable rowFill(LinearLayout bar) {
        return (GradientDrawable) bar.getChildAt(0).getBackground();
    }

    /**
     * A search tab like Pinterest's: a plain frame around the search pill, whose gray sits on the
     * pill itself or on the container inside it. Answers the shape that carries it.
     */
    private static GradientDrawable searchTab(LinearLayout row, boolean inContainer) {
        FrameLayout tab = new FrameLayout(row.getContext());
        FrameLayout pill = new FrameLayout(row.getContext());
        FrameLayout container = new FrameLayout(row.getContext());
        container.setId(AmoledBottomBar.searchContainer);
        View text = new View(row.getContext());
        text.setId(AmoledBottomBar.searchText);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(24f);
        shape.setColor(ELEVATION);
        (inContainer ? container : pill).setBackground(shape);
        container.addView(text);
        pill.addView(container);
        tab.addView(pill);
        row.addView(tab);
        return shape;
    }

    /** A tab like those of the bar that shows them apart: a white rounded shape under a tint. */
    private static View tab(LinearLayout row, int tint) {
        FrameLayout tab = new FrameLayout(row.getContext());
        FrameLayout root = new FrameLayout(row.getContext());
        root.setId(AmoledBottomBar.tabRoot);
        GradientDrawable shape = new GradientDrawable();
        shape.setCornerRadius(24f);
        shape.setColor(Color.WHITE);
        root.setBackground(shape);
        root.setBackgroundTintList(ColorStateList.valueOf(tint));
        tab.addView(root);
        row.addView(tab);
        return root;
    }
}
