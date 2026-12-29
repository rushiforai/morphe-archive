/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushpinterest.extension.pinterest.settings;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Fragment;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushpinterest.extension.shared.SettingsContextRule;

/**
 * WCAG 2.2 AA for what HushPinterest draws itself: the settings screen, its dialogs and its
 * switches, on the black page. Text needs 4.5:1 against what it sits on, a switch 3:1 against the
 * page (success criteria 1.4.3 and 1.4.11).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class ScreenColorsTest {
    /** WCAG 2.2 AA for text smaller than 18pt, or 14pt bold. */
    static final double TEXT = 4.5;
    /** WCAG 2.2 AA for large text and for the parts of a control that show its state. */
    static final double NON_TEXT = 3.0;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @After
    public void restore() {
        PatchFamily.inBuildForTests = null;
        RuntimeEnvironment.setFontScale(1f);
    }

    /** WCAG's relative luminance of an opaque sRGB colour, 0 for black to 1 for white. */
    static double luminance(int color) {
        double[] channels = new double[3];
        for (int shift = 16, i = 0; i < 3; shift -= 8, i++) {
            double value = ((color >> shift) & 0xFF) / 255.0;
            channels[i] = value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * channels[0] + 0.7152 * channels[1] + 0.0722 * channels[2];
    }

    /** The WCAG contrast ratio of two opaque colours, 1 to 21. */
    static double contrast(int one, int two) {
        double a = luminance(one) + 0.05;
        double b = luminance(two) + 0.05;
        return Math.max(a, b) / Math.min(a, b);
    }

    /** [color] at [alpha] of 255 laid over the opaque [under]. */
    static int over(int color, int alpha, int under) {
        int out = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int top = (color >> shift) & 0xFF;
            int bottom = (under >> shift) & 0xFF;
            out |= Math.round((top * alpha + bottom * (255 - alpha)) / 255f) << shift;
        }
        return out;
    }

    /** Every pair on the screen and in its dialogs, by where it's drawn. */
    static Map<String, int[]> pairs(ScreenColors c) {
        Map<String, int[]> text = new LinkedHashMap<>();
        text.put("row title on its card", new int[]{c.title, c.card});
        text.put("title of a row a tap acts on, on its card", new int[]{c.heading, c.card});
        text.put("row summary on its card", new int[]{c.summary, c.card});
        text.put("search hint in its card", new int[]{c.hint, c.card});
        text.put("field hint on the dialog", new int[]{c.hint, c.dialog});
        text.put("section title on the page", new int[]{c.summary, c.background});
        // A greyed-out row's line says what to turn on first, so it still reads at 75%.
        text.put("a resting row's line on its card", new int[]{over(c.summary, 0xBF, c.card), c.card});
        text.put("a resting row's title on its card", new int[]{over(c.title, 0x99, c.card), c.card});
        text.put("title bar and back arrow on the page", new int[]{c.title, c.background});
        text.put("dialog title on the dialog", new int[]{c.title, c.dialog});
        text.put("dialog message on the dialog", new int[]{c.summary, c.dialog});
        // A dialog's choice cards are outlined cards in the card tone (ChoiceCards), so their text
        // is read against that.
        text.put("dialog choice's name on its card", new int[]{c.title, c.card});
        text.put("dialog choice's detail on its card", new int[]{c.summary, c.card});
        text.put("primary action text on its fill", new int[]{c.onAccent, c.actionFill});
        text.put("secondary action on the dialog", new int[]{c.secondaryActionText(), c.dialog});
        text.put("secondary recovery action on its card", new int[]{c.secondaryActionText(), c.card});
        text.put("the red line of a switch Pinterest can see, on its card", new int[]{c.danger, c.card});
        text.put("a group's name over its card, on the page", new int[]{c.summary, c.background});
        return text;
    }

    static Map<String, int[]> controls(ScreenColors c) {
        Map<String, int[]> parts = new LinkedHashMap<>();
        parts.put("switch on, against its card", new int[]{c.switchOn, c.card});
        parts.put("switch off, against its card", new int[]{c.switchOff, c.card});
        // The knob shows where the switch is, so it needs 3:1 against the track it sits on.
        parts.put("switch off's knob, against its track", new int[]{c.offThumb(), c.switchOff});
        parts.put("switch on's knob, against its track", new int[]{c.onAccent, c.switchOn});
        parts.put("the red ! of a switch Pinterest can see, against its card", new int[]{c.danger, c.card});
        parts.put("chevron of a row a tap opens something from, against its card", new int[]{c.summary, c.card});
        parts.put("icon against its blue badge", new int[]{c.heading, c.iconBadge});
        return parts;
    }

    /** Fails naming the pair when a ratio is under what it needs. */
    static void assertMeets(String palette, Map<String, int[]> pairs, double needed) {
        for (Map.Entry<String, int[]> pair : pairs.entrySet()) {
            double ratio = contrast(pair.getValue()[0], pair.getValue()[1]);
            if (ratio < needed) {
                fail(String.format(java.util.Locale.ROOT, "%s: %s is %.2f:1, under %.1f:1 (#%08X on #%08X)",
                        palette, pair.getKey(), ratio, needed, pair.getValue()[0], pair.getValue()[1]));
            }
        }
    }

    /** The black page. Its dialogs' Cancel once read at 3.4:1, accent blue on the dialog's grey. */
    @Test
    public void theBlackPageMeetsAa() {
        assertMeets("black page", pairs(ScreenColors.DEFAULT), TEXT);
        assertMeets("black page", controls(ScreenColors.DEFAULT), NON_TEXT);
    }

    /** What the ratios actually are, so a reader of a failure elsewhere knows the margin. */
    @Test
    public void theBlackPagesRatios() {
        ScreenColors page = ScreenColors.DEFAULT;
        assertEquals(19.29, contrast(page.title, page.background), 0.01);
        assertEquals(8.16, contrast(page.summary, page.background), 0.01);
        assertEquals(8.92, contrast(page.heading, page.background), 0.01);
        assertEquals(4.73, contrast(page.onAccent, page.actionFill), 0.01);
        assertEquals(3.35, contrast(page.offThumb(), page.switchOff), 0.01);
        assertEquals(3.44, contrast(page.onAccent, page.switchOn), 0.01);
        assertEquals(5.90, contrast(page.danger, page.card), 0.01);
        assertEquals(5.74, contrast(page.hint, page.card), 0.01);
    }

    /**
     * A card's edge is all that marks where one dark card ends and the next begins, so it reads
     * at 2:1 against the card and more against the page.
     */
    @Test
    public void aCardsEdgeStandsOutFromItsCard() {
        ScreenColors page = ScreenColors.DEFAULT;
        assertTrue(contrast(page.outline, page.card) >= 2.0);
        assertTrue(contrast(page.outline, page.background) >= 2.0);
        assertTrue(contrast(page.outline, page.dialog) >= 2.0);
    }

    @Test
    public void interactiveBoundariesMeetAaOnEveryAdjacentSurface() {
        ScreenColors page = ScreenColors.DEFAULT;
        for (int surface : new int[]{page.background, page.card, page.dialog, page.selectedCard, page.statusEnd}) {
            assertTrue("control boundary blends into " + Integer.toHexString(surface),
                    contrast(page.controlOutline, surface) >= NON_TEXT);
            assertTrue("focused boundary blends into " + Integer.toHexString(surface),
                    contrast(page.heading, surface) >= NON_TEXT);
        }
        assertTrue("the primary action's focused boundary blends into its fill",
                contrast(page.onAccent, page.actionFill) >= NON_TEXT);
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void preferenceFocusKeyboardSelectionAndPressHaveVisibleBoundaries() {
        android.content.Context context = RuntimeEnvironment.getApplication();
        View row = new View(context);
        row.setFocusableInTouchMode(true);
        ScreenColors.DEFAULT.paintSurface(row, new android.preference.Preference(context), true, true);
        // A row's edge is its card's own color until focus outlines it, so the rows of one card
        // meet without a line between their fills.
        assertEquals(ScreenColors.DEFAULT.card, drawnEdge(row.getBackground()));
        assertTrue(row.requestFocus());
        assertEquals(ScreenColors.DEFAULT.heading, drawnEdge(row.getBackground()));
        row.setFocusable(false);
        row.clearFocus();
        row.setSelected(true);
        assertEquals(ScreenColors.DEFAULT.heading, drawnEdge(row.getBackground()));
        row.setSelected(false);
        row.setPressed(true);
        assertEquals(ScreenColors.DEFAULT.heading, drawnEdge(row.getBackground()));
        row.setEnabled(false);
        assertTrue("a disabled row retained its active boundary",
                ScreenColors.DEFAULT.heading != drawnEdge(row.getBackground()));
        // Greyed out, the edge stays the card's color: a dimmed stroke let the black page through
        // as a dark seam above and below the row.
        assertEquals(ScreenColors.DEFAULT.card, drawnEdge(row.getBackground()));
        row.setPressed(false);
        row.setEnabled(true);
        assertEquals(ScreenColors.DEFAULT.card, drawnEdge(row.getBackground()));
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void filledAndOutlinedActionsKeepFocusSeparateFromDisabledState() {
        android.content.Context context = RuntimeEnvironment.getApplication();
        for (boolean primary : new boolean[]{false, true}) {
            Button button = new Button(context);
            button.setFocusableInTouchMode(true);
            button.setBackground(ScreenColors.actionBackground(button, primary));
            int normal = primary ? ScreenColors.DEFAULT.actionFill : ScreenColors.DEFAULT.controlOutline;
            int focus = primary ? ScreenColors.DEFAULT.onAccent : ScreenColors.DEFAULT.heading;
            assertEquals(normal, drawnEdge(button.getBackground()));
            assertTrue(button.requestFocus());
            assertEquals(focus, drawnEdge(button.getBackground()));
            button.setEnabled(false);
            assertTrue("a disabled action retained its focus boundary", focus != drawnEdge(button.getBackground()));
            button.setEnabled(true);
            assertTrue(button.requestFocus());
            assertEquals(focus, drawnEdge(button.getBackground()));
            button.setFocusable(false);
            button.clearFocus();
            assertEquals(normal, drawnEdge(button.getBackground()));
        }
    }

    @Test
    public void boundedSwitchShapesKeepTheNativeCheckedActionAndTouchTarget() {
        android.content.Context context = RuntimeEnvironment.getApplication();
        android.widget.LinearLayout row = new android.widget.LinearLayout(context);
        Switch toggle = new Switch(context);
        toggle.setId(android.R.id.switch_widget);
        row.addView(toggle);
        ScreenColors.DEFAULT.paintRow(row, new android.preference.SwitchPreference(context));
        android.graphics.drawable.LayerDrawable thumb = (android.graphics.drawable.LayerDrawable) toggle.getThumbDrawable();
        android.graphics.drawable.LayerDrawable track = (android.graphics.drawable.LayerDrawable) toggle.getTrackDrawable();
        float density = context.getResources().getDisplayMetrics().density;
        // A round 24 dp knob in a 52 by 32 dp pill.
        assertEquals(GradientDrawable.OVAL, ((GradientDrawable) thumb.getDrawable(0)).getShape());
        assertEquals(Math.round(24 * density), thumb.getLayerWidth(0));
        assertEquals(Math.round(24 * density), thumb.getLayerHeight(0));
        GradientDrawable pill = (GradientDrawable) track.getDrawable(0);
        assertEquals(Math.round(52 * density), pill.getIntrinsicWidth());
        assertEquals(Math.round(32 * density), pill.getIntrinsicHeight());
        assertEquals(Math.round(16 * density), pill.getCornerRadius(), 0.01f);
        int[] on = {android.R.attr.state_enabled, android.R.attr.state_checked};
        int[] off = {android.R.attr.state_enabled};
        assertEquals(ScreenColors.DEFAULT.switchOn, toggle.getTrackTintList().getColorForState(on, 0));
        assertEquals(ScreenColors.DEFAULT.switchOff, toggle.getTrackTintList().getColorForState(off, 0));
        assertEquals(ScreenColors.DEFAULT.onAccent, toggle.getThumbTintList().getColorForState(on, 0));
        assertEquals(ScreenColors.DEFAULT.offThumb(), toggle.getThumbTintList().getColorForState(off, 0));
        assertTrue(toggle.getMinimumWidth() >= Math.round(48 * density));
        assertTrue(toggle.getMinimumHeight() >= Math.round(48 * density));
        int[] changes = {0};
        toggle.setOnCheckedChangeListener((view, checked) -> changes[0]++);
        toggle.performClick();
        assertTrue(toggle.isChecked());
        assertEquals(1, changes[0]);
        assertTrue(toggle.createAccessibilityNodeInfo().isCheckable());
        assertTrue(toggle.createAccessibilityNodeInfo().isChecked());
        toggle.performClick();
        assertFalse(toggle.isChecked());
        assertEquals(2, changes[0]);
    }

    /** Reads the painted straight edge, outside its rounded corners and the animated ripple. */
    private static int drawnEdge(Drawable background) {
        return drawnPixel(background, 0);
    }

    private static int drawnPixel(Drawable background, int x) {
        Drawable surface = background;
        if (surface instanceof RippleDrawable) surface = ((RippleDrawable) surface).getDrawable(0);
        if (surface instanceof InsetDrawable) surface = ((InsetDrawable) surface).getDrawable();
        Bitmap pixels = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888);
        try {
            surface.setBounds(0, 0, pixels.getWidth(), pixels.getHeight());
            surface.draw(new Canvas(pixels));
            return pixels.getPixel(x, pixels.getHeight() / 2);
        } finally {
            pixels.recycle();
        }
    }

    /** The hero's blue gathers on the end side: the right in English, the left in a right-to-left language. */
    @Test
    public void theStatusCardsBlueSitsAtTheEndSide() {
        assertEquals(GradientDrawable.Orientation.LEFT_RIGHT, statusGradient().getOrientation());
    }

    @Test
    @Config(qualifiers = "ar-rXB-ldrtl")
    public void theStatusCardsBlueMirrorsInARightToLeftLanguage() {
        assertEquals(GradientDrawable.Orientation.RIGHT_LEFT, statusGradient().getOrientation());
    }

    @Test
    @Config(qualifiers = "ar-rXB-ldrtl")
    public void aRowKeptLeftToRightKeepsItsBlueOnTheRight() {
        View row = new View(RuntimeEnvironment.getApplication());
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        row.measure(0, 0);
        assertTrue("the control: the row's direction is resolved", row.isLayoutDirectionResolved());
        assertEquals(GradientDrawable.Orientation.LEFT_RIGHT, statusGradient(row).getOrientation());
    }

    private static GradientDrawable statusGradient() {
        return statusGradient(new View(RuntimeEnvironment.getApplication()));
    }

    private static GradientDrawable statusGradient(View row) {
        ScreenColors.DEFAULT.paintStatusSurface(row);
        return (GradientDrawable) ((InsetDrawable) row.getBackground()).getDrawable();
    }

    /**
     * The negative control: a low-contrast pair has to fail the same check. Grey 40% on grey 50%
     * is legible to nobody.
     */
    @Test
    public void aLowContrastPairFails() {
        Map<String, int[]> weak = new LinkedHashMap<>();
        weak.put("#666666 on #808080", new int[]{0xFF666666, 0xFF808080});
        try {
            assertMeets("control", weak, TEXT);
        } catch (AssertionError expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("#666666 on #808080"));
            // A pair that clears 3:1 and not 4.5:1 passes as a control and fails as text.
            Map<String, int[]> between = new LinkedHashMap<>();
            between.put("#808080 on white", new int[]{0xFF808080, Color.WHITE});
            assertMeets("control", between, NON_TEXT);
            try {
                assertMeets("control", between, TEXT);
            } catch (AssertionError alsoExpected) {
                return;
            }
            fail("#808080 on white passed as text at " + contrast(0xFF808080, Color.WHITE));
        }
        fail("a pair at " + contrast(0xFF666666, 0xFF808080) + ":1 passed");
    }

    /**
     * The screen is black, built on the dark Material theme, and every row it draws takes the
     * page's colours: titles and summaries that read on it, and switches green while on.
     */
    @Test
    public void theScreenIsBlackAndEveryRowTakesItsColours() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        assertEquals(android.R.style.Theme_Material_NoActionBar, ScreenColors.THEME);
        ScreenColors colors = ScreenColors.DEFAULT;
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SettingsDialog dialog = show(controller.get());
            assertEquals(Color.BLACK, ((ColorDrawable) dialog.getView().getBackground()).getColor());

            int titles = 0;
            int switches = 0;
            for (View row : rows(dialog)) {
                TextView title = row.findViewById(android.R.id.title);
                if (title == null) continue;
                int drawn = title.getCurrentTextColor();
                int enabledColor = drawn | 0xFF000000;
                assertTrue("\"" + title.getText() + "\" is " + Integer.toHexString(drawn),
                        enabledColor == colors.title || enabledColor == colors.heading || enabledColor == colors.summary);
                // A resting row's title at 60%, so it still outranks the line under it at 75%.
                assertEquals(title.getText().toString(),
                        title.isEnabled() || !title.getTextColors().isStateful() ? 255 : 0x99, Color.alpha(drawn));
                assertTrue(contrast(enabledColor, colors.background) >= TEXT);
                titles++;
                TextView summary = row.findViewById(android.R.id.summary);
                if (summary != null && summary.getVisibility() == View.VISIBLE) {
                    int expected = summary.isEnabled() ? colors.summary : (colors.summary & 0x00FFFFFF) | 0xBF000000;
                    assertEquals(expected, summary.getCurrentTextColor());
                }
                View widget = row.findViewById(android.R.id.switch_widget);
                if (widget instanceof Switch) {
                    assertNotNull(((Switch) widget).getThumbTintList());
                    assertEquals(colors.onAccent, ((Switch) widget).getThumbTintList()
                            .getColorForState(new int[]{android.R.attr.state_enabled, android.R.attr.state_checked}, 0));
                    assertEquals(colors.switchOn, ((Switch) widget).getTrackTintList()
                            .getColorForState(new int[]{android.R.attr.state_enabled, android.R.attr.state_checked}, 0));
                    assertEquals(ScreenColors.half(colors.switchOn), ((Switch) widget).getTrackTintList()
                            .getColorForState(new int[]{android.R.attr.state_checked}, 0));
                    int touch = Math.round(48 * widget.getResources().getDisplayMetrics().density);
                    assertTrue("switch width below 48dp", widget.getWidth() >= touch);
                    assertTrue("switch height below 48dp", widget.getHeight() >= touch);
                    switches++;
                }
            }
            assertTrue("only " + titles + " row titles were painted", titles > 10);
            // Hide ads, Hide AI-labeled pins, the release check, Pause and Debug logging.
            assertTrue("only " + switches + " switches were painted", switches >= 5);
        }
    }

    /**
     * The filled primary action keeps the framework button's own insets, 4dp at the sides and 6dp
     * above and below, like every Material button. The fill used to take the button's whole
     * bounds, which left it about 3dp from the dialog's bottom edge against 11dp at the side.
     */
    @Test
    public void theFilledDialogActionKeepsItsInsets() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(controller.get())
                    .setTitle("Import settings").setPositiveButton("Import", null).setNegativeButton("Cancel", null).create();
            dialog.show();
            try {
                ScreenColors.DEFAULT.paint(dialog);
                for (int which : new int[]{android.app.AlertDialog.BUTTON_POSITIVE, android.app.AlertDialog.BUTTON_NEGATIVE}) {
                    Button button = dialog.getButton(which);
                    RippleDrawable background = (RippleDrawable) button.getBackground();
                    float density = button.getResources().getDisplayMetrics().density;
                    assertEquals(Math.round(4 * density), background.getLayerInsetStart(0));
                    assertEquals(Math.round(6 * density), background.getLayerInsetTop(0));
                    assertEquals(Math.round(4 * density), background.getLayerInsetEnd(0));
                    assertEquals(Math.round(6 * density), background.getLayerInsetBottom(0));
                }
            } finally {
                dialog.dismiss();
            }
        }
    }

    /**
     * Rows of one section share a card: the first rounds its top and the last its bottom, both
     * 14 dp, with 6 dp of page above and below the card and 18 dp at either side. Rows in between
     * meet square, and every row but the first draws a hairline from where its text starts.
     */
    @Test
    public void rowsOfOneSectionShareACardWithHairlinesBetween() {
        android.content.Context context = RuntimeEnvironment.getApplication();
        android.preference.Preference preference = new android.preference.Preference(context);
        float density = context.getResources().getDisplayMetrics().density;
        // 16 dp in from the screen's sides, with 12 dp outer corners (the 2026-12-28 redesign).
        int side = Math.round(16 * density);
        int gap = Math.round(6 * density);
        float round = Math.round(12 * density);
        for (boolean first : new boolean[]{false, true}) {
            for (boolean last : new boolean[]{false, true}) {
                View row = new View(context);
                ScreenColors.DEFAULT.paintSurface(row, preference, first, last);
                InsetDrawable inset = (InsetDrawable) ((RippleDrawable) row.getBackground()).getDrawable(0);
                Rect padding = new Rect();
                inset.getPadding(padding);
                assertEquals(new Rect(side, first ? gap : 0, side, last ? gap : 0), padding);
                GradientDrawable surface = (GradientDrawable) inset.getDrawable();
                float[] corners = surface.getCornerRadii();
                float top = first ? round : 0;
                float bottom = last ? round : 0;
                assertArrayEquals(new float[]{top, top, top, top, bottom, bottom, bottom, bottom}, corners, 0.01f);
                assertEquals(ScreenColors.DEFAULT.card, surface.getColor().getDefaultColor());
                if (first) {
                    assertNull("the first row of a card draws no line above it", row.getForeground());
                } else {
                    assertTrue(row.getForeground() instanceof ScreenColors.Hairline);
                }
            }
        }
    }

    /** The hairline starts where the text does, after the icon, and stops short of the card's end. */
    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void theHairlineStartsAtTheTextAndMirrorsRightToLeft() {
        ScreenColors.Hairline line = new ScreenColors.Hairline(0xFFFF0000, 40, 18, 2);
        for (boolean rtl : new boolean[]{false, true}) {
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(200, 10, android.graphics.Bitmap.Config.ARGB_8888);
            line.setBounds(0, 0, 200, 10);
            line.setLayoutDirection(rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
            line.draw(new android.graphics.Canvas(bitmap));
            int startEdge = rtl ? 200 - 40 : 40;
            int endEdge = rtl ? 18 : 200 - 18;
            int inside = rtl ? startEdge - 1 : startEdge;
            int outside = rtl ? startEdge : startEdge - 1;
            assertEquals(0xFFFF0000, bitmap.getPixel(inside, 0));
            assertEquals(0, bitmap.getPixel(outside, 0));
            assertEquals(0, bitmap.getPixel(rtl ? endEdge - 1 : endEdge, 0));
            assertEquals(0, bitmap.getPixel(100, 5));
        }
    }

    @Test
    @Config(qualifiers = "w390dp-h844dp-xhdpi")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void styledRadioChoicesKeepTheirSelectionAndNativeClickListener() {
        RuntimeEnvironment.setFontScale(2f);
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            int[] clicked = {-1};
            AlertDialog dialog = new AlertDialog.Builder(controller.get(), ScreenColors.THEME)
                    .setTitle("Choose a layout")
                    .setSingleChoiceItems(new String[]{"Compact", "A comfortable layout with more space for each pin"},
                            1, (shown, which) -> clicked[0] = which).create();
            dialog.create();
            ScreenColors.choices(dialog);
            android.widget.ListAdapter adapter = dialog.getListView().getAdapter();
            assertTrue(adapter instanceof DialogChoices);
            assertEquals(1, dialog.getListView().getCheckedItemPosition());
            dialog.show();
            try {
                ScreenColors.DEFAULT.paint(dialog);
                ShadowLooper.idleMainLooper();
                assertSame("choices were wrapped twice", adapter, dialog.getListView().getAdapter());
                ListView list = dialog.getListView();
                int width = dialog.getWindow().getAttributes().width;
                list.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(1600, View.MeasureSpec.EXACTLY));
                list.layout(0, 0, width, 1600);
                CheckedTextView selected = (CheckedTextView) list.getChildAt(1);
                assertTrue(selected.isChecked());
                selected.setSelected(true);
                assertEquals(ScreenColors.DEFAULT.heading, drawnEdge(selected.getBackground()));
                assertTrue("keyboard selection changed the chosen radio option", selected.isChecked());
                selected.setSelected(false);
                assertEquals(ScreenColors.DEFAULT.accent, drawnEdge(selected.getBackground()));
                assertEquals(ScreenColors.DEFAULT.selectedCard, drawnPixel(selected.getBackground(), 60));
                assertTrue("the long choice did not wrap", selected.getLineCount() > 1);
                assertNotNull(selected.getLayout());
                for (int line = 0; line < selected.getLayout().getLineCount(); line++) {
                    assertEquals(0, selected.getLayout().getEllipsisCount(line));
                }
                assertEquals(ScreenColors.DEFAULT.accent, selected.getCheckMarkTintList().getColorForState(
                        new int[]{android.R.attr.state_enabled, android.R.attr.state_checked}, 0));
                list.performItemClick(list.getChildAt(0), 0, adapter.getItemId(0));
                assertEquals(0, clicked[0]);
                assertEquals(0, list.getCheckedItemPosition());
            } finally {
                dialog.dismiss();
            }
        }
    }

    @Test
    public void styledCheckboxChoicesKeepTheFrameworksSelectionArrayAndCallback() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            boolean[] selected = {true, false};
            int[] clicked = {-1};
            AlertDialog dialog = new AlertDialog.Builder(controller.get(), ScreenColors.THEME)
                    .setTitle("Choose actions")
                    .setMultiChoiceItems(new String[]{"Download", "Copy link"}, selected,
                            (shown, which, checked) -> clicked[0] = which).create();
            dialog.create();
            ScreenColors.choices(dialog);
            dialog.show();
            try {
                ScreenColors.DEFAULT.paint(dialog);
                ListView list = dialog.getListView();
                list.measure(View.MeasureSpec.makeMeasureSpec(780, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(1600, View.MeasureSpec.EXACTLY));
                list.layout(0, 0, 780, 1600);
                assertTrue(list.getAdapter() instanceof DialogChoices);
                assertTrue(list.isItemChecked(0));
                assertFalse(list.isItemChecked(1));
                list.performItemClick(list.getChildAt(1), 1, list.getAdapter().getItemId(1));
                assertEquals(1, clicked[0]);
                assertTrue(selected[0]);
                assertTrue(selected[1]);
                assertTrue(list.isItemChecked(0));
                assertTrue(list.isItemChecked(1));
            } finally {
                dialog.dismiss();
            }
        }
    }

    /**
     * A choice dialog is as tall as its rows. The list measures each row before the row is attached,
     * when its radio or checkbox at the start edge didn't count yet, so on the S22 four rows measured
     * 152 px, laid out at 172 px, and the last one was cut in half (#52's Hide seen pins for).
     */
    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void everyChoiceRowFitsWholeInItsDialog() {
        String[] names = {"A day", "A week", "A month",
                "Forever, and long enough that a choice like this one has to wrap onto a second line"};
        for (boolean multiple : new boolean[]{false, true}) {
            try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
                AlertDialog.Builder builder = new AlertDialog.Builder(controller.get(), ScreenColors.THEME)
                        .setTitle("Hide seen pins for")
                        .setNegativeButton("Cancel", null);
                if (multiple) builder.setMultiChoiceItems(names, new boolean[names.length], null);
                else builder.setSingleChoiceItems(names, names.length - 1, null);
                AlertDialog dialog = builder.create();
                HushDialogs.prepareChoices(dialog);
                dialog.show();
                try {
                    HushDialogs.paint(dialog);
                    ShadowLooper.idleMainLooper();
                    ListView list = dialog.getListView();
                    assertTrue("the dialog was never laid out", list.getHeight() > 0);
                    assertEquals((multiple ? "checkboxes" : "radios") + ": rows on show", names.length, list.getChildCount());
                    int floor = list.getHeight() - list.getPaddingBottom();
                    for (int index = 0; index < list.getChildCount(); index++) {
                        View row = list.getChildAt(index);
                        assertTrue((multiple ? "checkboxes" : "radios") + ": \"" + names[index] + "\" ends at "
                                + row.getBottom() + " of " + floor, row.getBottom() <= floor);
                    }
                } finally {
                    dialog.dismiss();
                }
            }
        }
    }

    /**
     * The recovery page's title and message are centred, and so is the space they're centred in.
     * Wrapping its own text, the message sat at the start while the title, wide enough to fill the
     * row, looked centred.
     */
    @Test
    public void theRecoveryMessageIsCentredAcrossTheRow() {
        android.widget.RelativeLayout row = new android.widget.RelativeLayout(RuntimeEnvironment.getApplication());
        TextView title = new TextView(row.getContext());
        title.setId(android.R.id.title);
        TextView summary = new TextView(row.getContext());
        summary.setId(android.R.id.summary);
        row.addView(title, new android.widget.RelativeLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(summary, new android.widget.RelativeLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        ScreenColors.recoveryMessage(row);
        for (TextView text : new TextView[]{title, summary}) {
            assertEquals(android.view.ViewGroup.LayoutParams.MATCH_PARENT, text.getLayoutParams().width);
            assertEquals(android.view.Gravity.CENTER, text.getGravity() & android.view.Gravity.CENTER);
        }
    }

    /**
     * From 2x text Samsung builds a switch row from tw_preference_switch_large, which puts a 16dp
     * end padding on the icon itself and leaves out the -4dp start margin preference_material gives
     * the icon's frame, which it nests in a line of its own. On an S25 the padding squeezed the
     * glyph to a third of its box and the text started 11px right of its neighbors'. Painted, both
     * shapes draw a full main page glyph its gap before the text and start their text at the same place.
     */
    @Test
    public void samsungsLargeTextSwitchRowKeepsItsIconAndTextEdge() {
        android.content.Context context = RuntimeEnvironment.getApplication();
        android.preference.Preference preference = new android.preference.Preference(context);
        preference.setTitle("Hide ads");
        preference.setIcon(new ColorDrawable(Color.WHITE));
        int dp = Math.round(context.getResources().getDisplayMetrics().density);
        int[] textStart = new int[2];
        for (int shape = 0; shape < 2; shape++) {
            boolean samsungLarge = shape == 1;
            android.widget.LinearLayout row = new android.widget.LinearLayout(context);
            row.setOrientation(samsungLarge ? android.widget.LinearLayout.VERTICAL : android.widget.LinearLayout.HORIZONTAL);
            android.widget.LinearLayout line = samsungLarge ? new android.widget.LinearLayout(context) : row;
            line.setGravity(android.view.Gravity.CENTER_VERTICAL);
            android.widget.LinearLayout frame = new android.widget.LinearLayout(context);
            frame.setId(android.R.id.icon_frame);
            android.widget.ImageView icon = new android.widget.ImageView(context);
            icon.setId(android.R.id.icon);
            icon.setImageDrawable(preference.getIcon());
            android.widget.LinearLayout.LayoutParams frameSize = new android.widget.LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            if (samsungLarge) {
                icon.setPaddingRelative(0, 0, 16 * dp, 0);
            } else {
                frameSize.setMarginStart(-4 * dp);
                frame.setMinimumWidth(60 * dp);
                frame.setPaddingRelative(0, 4 * dp, 12 * dp, 4 * dp);
            }
            frame.addView(icon);
            line.addView(frame, frameSize);
            android.widget.RelativeLayout text = new android.widget.RelativeLayout(context);
            TextView title = new TextView(context);
            title.setId(android.R.id.title);
            title.setText(preference.getTitle());
            text.addView(title);
            TextView summary = new TextView(context);
            summary.setId(android.R.id.summary);
            summary.setText("A longer summary\nthat takes several lines\nand keeps the icon\nbeside the title.");
            android.widget.RelativeLayout.LayoutParams under = new android.widget.RelativeLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            under.addRule(android.widget.RelativeLayout.BELOW, android.R.id.title);
            text.addView(summary, under);
            line.addView(text, new android.widget.LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            if (samsungLarge) {
                row.addView(line);
                Switch toggle = new Switch(context);
                toggle.setId(android.R.id.switch_widget);
                row.addView(toggle);
            }

            ScreenColors.DEFAULT.paintRow(row, preference);
            row.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            row.layout(0, 0, 1080, row.getMeasuredHeight());

            String which = samsungLarge ? "the large-text row" : "the standard row";
            assertEquals(which + "'s icon padding", 0, icon.getPaddingStart());
            assertEquals(which + "'s icon padding", 0, icon.getPaddingEnd());
            assertEquals(which + "'s glyph box", ScreenColors.GLYPH_DP * dp, icon.getWidth());
            assertEquals(which + "'s glyph box", ScreenColors.GLYPH_DP * dp, icon.getHeight());
            assertNull(which + " draws its line icon with no badge behind it", icon.getBackground());
            assertTrue(which + " moves its icon past the edge of the line that clips it", frame.getLeft() >= 0);
            int iconTop = 0;
            for (View at = icon; at != line; at = (View) at.getParent()) iconTop += at.getTop();
            assertTrue(which + " is too short to say where its icon sits", line.getHeight() > 48 * dp);
            assertEquals(which + " centers its icon down a multiline card",
                    (line.getHeight() + line.getPaddingTop() - line.getPaddingBottom()) / 2f,
                    iconTop + icon.getHeight() / 2f, 1.5f);
            int x = 0;
            for (View at = title; at != row; at = (View) at.getParent()) x += at.getLeft();
            int iconLeft = 0;
            for (View at = icon; at != row; at = (View) at.getParent()) iconLeft += at.getLeft();
            assertEquals(which + "'s gap after the icon", ScreenColors.GLYPH_GAP_DP * dp, x - iconLeft - icon.getWidth());
            textStart[shape] = x;
        }
        assertEquals("the large-text row's text starts somewhere else", textStart[0], textStart[1]);
    }

    private static SettingsDialog show(Activity activity) {
        SettingsDialog dialog = new SettingsDialog();
        dialog.show(activity.getFragmentManager(), "hushpinterest_settings");
        activity.getFragmentManager().executePendingTransactions();
        ShadowLooper.idleMainLooper();
        Fragment page = dialog.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
        assertTrue("no preference page", page instanceof HushPinterestPreferenceFragment);
        return dialog;
    }

    /** Every row the list draws, laid out tall enough that none is left off. */
    private static List<View> rows(SettingsDialog dialog) {
        ListView list = dialog.getView().findViewById(android.R.id.list);
        assertNotNull("no list in the dialog", list);
        HushPinterestPreferenceFragment page = (HushPinterestPreferenceFragment) dialog.getChildFragmentManager()
                .findFragmentById(SettingsDialog.CONTAINER_ID);
        // Verify every preference row independently of the category shell.
        list.setAdapter(page.getPreferenceScreen().getRootAdapter());
        list.setOnItemClickListener(page.getPreferenceScreen());
        list.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(40000, View.MeasureSpec.EXACTLY));
        list.layout(0, 0, 1080, 40000);
        List<View> rows = new ArrayList<>();
        for (int index = 0; index < list.getChildCount(); index++) rows.add(list.getChildAt(index));
        return rows;
    }
}
