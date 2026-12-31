/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-25.
 * Modified by lavinhoque33, 2026-11-29.
 * Modified by lavinhoque33, 2026-11-30.
 * Written by lavinhoque33, 2026-11-24.
 */

package app.morphe.extension.shared.patches.glassmenus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.ColorStateListDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.SurfaceView;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Consumer;

import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
public class GlassMenuRenderingTest {
    @Test
    public void copiesOnlyThePaddedPanelInsideTheOwningWindow() {
        Rect result = new Rect();
        assertTrue(BlurRegion.copyArea(new Rect(30, 400, 270, 600), 300, 620, 40, result));
        assertEquals(new Rect(0, 360, 300, 620), result);
        assertFalse(BlurRegion.copyArea(new Rect(), 300, 620, 40, result));
    }

    @Test
    public void snapshotsYouTubeWindowsWithNestedSurfaceViewsWithoutDependingOnTheirBounds() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout decor = new FrameLayout(context);
        FrameLayout player = new FrameLayout(context);
        decor.addView(new View(context));
        decor.addView(player);
        assertFalse(BlurRegion.requiresWindowSnapshot(decor, true));

        player.addView(new SurfaceView(context));
        assertTrue(BlurRegion.requiresWindowSnapshot(decor, true));
        assertFalse(BlurRegion.requiresWindowSnapshot(decor, false));
    }

    @Test
    public void clipsTallQualityPanelToTheActivitySurfaceInPixels() {
        Rect logicalPanel = new Rect(20, 112, 1060, 1375);
        Rect panelOnSource = new Rect(logicalPanel);
        panelOnSource.offset(0, 1100);
        Rect visiblePanel = new Rect(panelOnSource);
        Rect sample = new Rect();

        assertTrue(BlurRegion.clipToSource(visiblePanel, 1080, 2400));
        assertEquals(new Rect(20, 1212, 1060, 2400), visiblePanel);
        assertTrue(BlurRegion.copyArea(panelOnSource, 1080, 2400, 120, sample));
        assertEquals(new Rect(0, 1092, 1080, 2400), sample);
        assertTrue(sample.contains(visiblePanel));
        assertFalse(sample.contains(panelOnSource));
        visiblePanel.offset(0, -1100);
        assertEquals(new Rect(20, 112, 1060, 1300), visiblePanel);

        panelOnSource.offsetTo(20, 2400);
        assertFalse(BlurRegion.copyArea(panelOnSource, 1080, 2400, 120, sample));
        assertTrue(sample.isEmpty());
    }

    @Test
    public void mapsLetterboxedVideoCropToBothTheSurfaceAndTheDownsampledPanel() {
        Rect playerBounds = new Rect(240, 0, 2160, 1080);
        Rect sample = new Rect(650, 40, 1750, 1080);
        Rect visibleVideo = new Rect(720, 121, 1681, 1061);
        Rect crop = new Rect();

        BlurRegion.mapVideoCrop(visibleVideo, playerBounds, 1280, 720, crop);
        assertEquals(new Rect(320, 80, 961, 708), crop);

        BlurRegion.mapVideoCrop(visibleVideo, sample, 550, 520, crop);
        assertEquals(new Rect(35, 40, 516, 511), crop);
    }

    @Test
    public void glassTintStandsInForTheStockFillOnlyWhileACopyIsInFlightAndNotLost() {
        assertTrue(BlurRegion.isAwaitingSnapshot(true, 1_000, 1_000));
        assertTrue(BlurRegion.isAwaitingSnapshot(true, 1_000, 2_500));
        assertFalse(BlurRegion.isAwaitingSnapshot(true, 1_000, 2_501));
        assertFalse(BlurRegion.isAwaitingSnapshot(false, 1_000, 1_001));
    }

    @Test
    public void windowCopyCoversTheWholeWindowSoALaterPanelGrowthNeedsNoNewCopy() {
        Rect window = new Rect();
        assertTrue(BlurRegion.windowArea(1080, 2400, window));
        assertEquals(new Rect(0, 0, 1080, 2400), window);

        // A feed menu gains a row after it opens and outgrows the padding of a copy taken around its first size.
        Rect firstPanel = new Rect(300, 560, 1020, 1380);
        Rect paddedCopy = new Rect();
        assertTrue(BlurRegion.copyArea(firstPanel, 1080, 2400, 126, paddedCopy));
        Rect grownPanel = new Rect(300, 560, 1020, 1510);
        assertFalse(paddedCopy.contains(grownPanel));
        assertTrue(window.contains(grownPanel));

        assertFalse(BlurRegion.windowArea(0, 2400, window));
    }

    @Test
    public void previousSnapshotKeepsDrawingOnlyWhileItsReplacementIsInFlight() {
        assertTrue(BlurRegion.keepsPreviousSnapshot(true, true, true));
        // A copy that failed or was lost returns the stock fill; the first copy has nothing to keep.
        assertFalse(BlurRegion.keepsPreviousSnapshot(true, false, true));
        assertFalse(BlurRegion.keepsPreviousSnapshot(true, true, false));
        assertFalse(BlurRegion.keepsPreviousSnapshot(false, true, true));
    }

    @Test
    public void videoCountsAsLiveBehindThePanelOrWithinTheBlurReachOfItOnly() {
        Rect video = new Rect(0, 0, 1080, 608);
        Rect overVideo = new Rect(0, 400, 1080, 1200);
        Rect justBelow = new Rect(0, 650, 1080, 2400);
        Rect farBelow = new Rect(0, 900, 1080, 2400);

        assertTrue(BlurRegion.isVideoNearPanel(video, overVideo, 126));
        assertTrue(BlurRegion.isVideoNearPanel(video, justBelow, 126));
        assertFalse(BlurRegion.isVideoNearPanel(video, farBelow, 126));
        assertFalse(BlurRegion.isVideoNearPanel(video, new Rect(), 126));
    }

    @Test
    public void onlyMarkedLandscapeSheetUsesTheInnerPanelAndGlassDefaultsOff() {
        Context app = RuntimeEnvironment.getApplication();
        Utils.setContext(app);
        Context landscape = oriented(app, Configuration.ORIENTATION_LANDSCAPE);
        FrameLayout host = new FrameLayout(landscape);
        LinearLayout panel = gearPanel(landscape, host);
        FrameLayout root = (FrameLayout) panel.getParent();

        assertFalse(SharedYouTubeSettings.GLASS_MENUS.get());
        GlassMenusPatch.markLandscapePlayerSheetView(root);
        assertNull(GlassMenusPatch.landscapePlayerSheetPanel(host));

        SharedYouTubeSettings.GLASS_MENUS.save(true);
        assertNull(GlassMenusPatch.landscapePlayerSheetPanel(host));
        GlassMenusPatch.markLandscapePlayerSheetView(root);
        assertSame(panel, GlassMenusPatch.landscapePlayerSheetPanel(host));
        assertSame(root, panel.getParent());

        Context portrait = oriented(app, Configuration.ORIENTATION_PORTRAIT);
        FrameLayout portraitHost = new FrameLayout(portrait);
        LinearLayout portraitPanel = gearPanel(portrait, portraitHost);
        GlassMenusPatch.markLandscapePlayerSheetView((View) portraitPanel.getParent());
        assertNull(GlassMenusPatch.landscapePlayerSheetPanel(portraitHost));

        SharedYouTubeSettings.GLASS_MENUS.save(false);
    }

    private static Context oriented(Context context, int orientation) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.orientation = orientation;
        return context.createConfigurationContext(config);
    }

    private static LinearLayout gearPanel(Context context, FrameLayout host) {
        FrameLayout root = new FrameLayout(context);
        LinearLayout panel = new LinearLayout(context);
        panel.setBackgroundColor(Color.BLACK);
        panel.setClipToOutline(true);
        root.addView(panel);
        host.addView(root);
        return panel;
    }

    @Test
    public void alertDialogPanelIsTheSolidContentRootAndNothingElse() {
        Context context = RuntimeEnvironment.getApplication();
        Dialog dialog = new Dialog(context);
        Window window = dialog.getWindow();
        assertNull(GlassMenusPatch.alertDialogPanel(window));

        LinearLayout panel = new LinearLayout(context);
        panel.setBackground(new ColorDrawable(0xFF202020));
        dialog.setContentView(panel);
        assertSame(panel, GlassMenusPatch.alertDialogPanel(window));

        panel.setBackground(new ColorDrawable(0x80202020));
        assertNull(GlassMenusPatch.alertDialogPanel(window));

        panel.setBackground(null);
        assertNull(GlassMenusPatch.alertDialogPanel(window));
    }

    @Test
    public void adjoiningFillsDoNotPaintAcrossInsetsOrDisjointAreas() {
        Rect panel = new Rect(18, 90, 282, 400);
        GlassSurface.extendJoinedPanel(panel, new Rect(18, 60, 282, 90));
        GlassSurface.extendJoinedPanel(panel, new Rect(0, 10, 300, 55));
        GlassSurface.extendJoinedPanel(panel, new Rect(0, 160, 300, 180));
        assertEquals(new Rect(18, 60, 282, 400), panel);
    }

    @Test
    public void notificationRowsCanOverpaintEitherSideInsetWithoutEnlargingTheSheet() {
        Rect panel = new Rect(23, 44, 1197, 958);
        Rect options = new Rect(23, 394, 1220, 734);
        Rect unsubscribe = new Rect(0, 800, 1197, 936);
        GlassSurface.Shape sheet = GlassSurface.Shape.BOTTOM_SHEET;

        assertTrue(GlassSurface.coversFill(sheet, panel, options, 1220));
        assertTrue(GlassSurface.coversFill(sheet, panel, unsubscribe, 1220));
        assertFalse(GlassSurface.coversFill(GlassSurface.Shape.POPUP, panel, options, 1220));
        assertFalse(GlassSurface.coversFill(sheet, panel, new Rect(0, 400, 1220, 450), 1220));
        assertFalse(GlassSurface.coversFill(sheet, panel, new Rect(23, 900, 1220, 980), 1220));
        assertEquals(new Rect(23, 44, 1197, 958), panel);
    }

    @Test
    public void clickableSheetRowsExposeOnlyTheSolidContentNotTheRippleOrMask() {
        ColorStateList pressed = ColorStateList.valueOf(Color.GRAY);
        ColorDrawable paint = new ColorDrawable(Color.BLACK);
        ColorDrawable mask = new ColorDrawable(Color.WHITE);
        RippleDrawable row = new RippleDrawable(pressed, paint, mask);

        assertSame(paint, GlassSurface.rowFill(GlassSurface.Shape.BOTTOM_SHEET, row));
        assertNull(GlassSurface.rowFill(GlassSurface.Shape.POPUP, row));
        assertNull(GlassSurface.rowFill(GlassSurface.Shape.BOTTOM_SHEET,
                new RippleDrawable(pressed, null, new ColorDrawable(Color.BLACK))));
    }

    @Test
    public void notificationListClearsMountedRowsAndUnderlayEvenWhenTheLastRowIsClipped() {
        Context context = RuntimeEnvironment.getApplication();
        ScrollView viewport = new ScrollView(context);
        FrameLayout list = new FrameLayout(context);
        viewport.addView(list);
        viewport.layout(21, 1616, 1059, 2316);
        list.layout(0, 0, 1038, 784);

        ColorDrawable underlay = new ColorDrawable(Color.WHITE);
        list.setBackground(underlay);
        ColorDrawable pressed = new ColorDrawable(Color.GRAY);
        ColorDrawable resting = new ColorDrawable(Color.WHITE);
        ColorDrawable mask = new ColorDrawable(Color.WHITE);
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[]{android.R.attr.state_pressed}, pressed);
        selector.addState(new int[0], resting);
        RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(Color.GRAY), selector, mask);
        ripple.setBounds(0, 0, 1038, 126);
        ripple.setState(new int[]{android.R.attr.state_pressed});

        class MountedRow extends FrameLayout implements GlassMenusPatch.SheetDrawableHost {
            MountedRow(Context context) {
                super(context);
            }

            @Override
            public void rvxVisitSheetDrawables(Consumer<Drawable> visitor) {
                visitor.accept(ripple);
            }
        }
        View row = new MountedRow(context);
        list.addView(row);
        row.layout(0, 655, 1038, 781);
        View divider = new View(context);
        list.addView(divider);
        divider.layout(0, 652, 1038, 655);
        divider.setBackgroundColor(Color.WHITE);
        View checkmark = new View(context);
        list.addView(checkmark);
        checkmark.layout(933, 432, 996, 495);
        checkmark.setBackgroundColor(Color.WHITE);

        GlassSurface.SheetRows rows = new GlassSurface.SheetRows(new int[]{Color.WHITE}, 63);
        rows.list = list;
        rows.collect();
        IdentityHashMap<Drawable, View> wanted = new IdentityHashMap<>();
        rows.addWanted(wanted);
        assertSame(list, wanted.get(underlay));
        assertSame(row, wanted.get(resting));
        assertSame(pressed, selector.getCurrent());
        assertFalse(wanted.containsKey(pressed));
        assertFalse(wanted.containsKey(mask));
        assertFalse(wanted.containsKey(divider.getBackground()));
        assertFalse(wanted.containsKey(checkmark.getBackground()));

        list.removeView(row);
        rows.collect();
        wanted.clear();
        rows.addWanted(wanted);
        assertFalse(wanted.containsKey(resting));
    }

    @Test
    public void notificationRowUsesItsMountedHostWhenElementsReportsTheColorBeforeAttachment() {
        Context context = RuntimeEnvironment.getApplication();
        Drawable direct = new BitmapDrawable(context.getResources());
        Drawable nested = new BitmapDrawable(context.getResources());
        class Feedback extends ColorDrawable implements GlassMenusPatch.SheetRowFeedback {
            Feedback() {
                super(Color.BLACK);
            }

            @Override
            public Drawable rvxRowBackground() {
                return nested;
            }
        }
        Feedback feedback = new Feedback();
        Drawable mounted = new DrawableContainer() {
            @Override
            public Drawable getCurrent() {
                return feedback;
            }
        };
        FrameLayout list = new FrameLayout(context);
        class Row extends FrameLayout implements GlassMenusPatch.SheetDrawableHost {
            Row(Context context) {
                super(context);
            }

            @Override
            public void rvxVisitSheetDrawables(Consumer<Drawable> visitor) {
                visitor.accept(direct);
                visitor.accept(mounted);
            }
        }
        Row row = new Row(context);
        list.addView(row);
        list.layout(0, 0, 1040, 240);
        row.layout(0, 0, 1040, 240);
        direct.setBounds(0, 0, 1040, 120);
        mounted.setBounds(0, 120, 1040, 240);
        feedback.setBounds(0, 0, 1040, 120);
        nested.setBounds(feedback.getBounds());
        GlassSurface.SheetRows rows = new GlassSurface.SheetRows(new int[]{Color.BLACK}, 60);
        rows.list = list;
        rows.collect();
        LithoFills.onColor(direct, Color.BLACK);
        LithoFills.onColor(nested, Color.BLACK);
        assertNull(LithoFills.hostOf(direct));
        assertNull(LithoFills.hostOf(nested));
        rows.collect();
        IdentityHashMap<Drawable, View> wanted = new IdentityHashMap<>();
        rows.addWanted(wanted);
        assertSame(row, wanted.get(direct));
        assertSame(row, wanted.get(nested));
        assertFalse(wanted.containsKey(feedback));
        assertFalse(wanted.containsKey(mounted));

        LithoFills.onColor(direct, Color.TRANSPARENT);
        LithoFills.onColor(nested, Color.TRANSPARENT);
        rows.collect();
        wanted.clear();
        rows.addWanted(wanted);
        assertTrue(wanted.isEmpty());
    }

    @Test
    public void selectedRowColorIsRestoredWithoutWaitingForAnotherLayout() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout list = new FrameLayout(context);
        list.layout(0, 0, 320, 96);
        ColorStateListDrawable fill = new ColorStateListDrawable(new ColorStateList(
                new int[][]{{android.R.attr.state_selected}, {}}, new int[]{Color.GRAY, Color.WHITE}));
        list.setBackground(fill);

        GlassSurface.SheetRows rows = new GlassSurface.SheetRows(new int[]{Color.WHITE, Color.GRAY}, 24);
        rows.list = list;
        rows.collect();
        IdentityHashMap<Drawable, View> wanted = new IdentityHashMap<>();
        rows.addWanted(wanted);
        assertSame(list, wanted.get(fill));

        list.setSelected(true);
        wanted.clear();
        rows.addWanted(wanted);
        assertFalse(wanted.containsKey(fill));
        list.setSelected(false);
        assertTrue(rows.stateChanged(new IdentityHashMap<>()));
        rows.addWanted(wanted);
        assertSame(list, wanted.get(fill));
    }

    @Test
    public void preservesStateListsAndRipplesButRecognizesInsetSolidFills() {
        int[][] states = {{android.R.attr.state_selected}, {}};
        ColorStateList stateful = new ColorStateList(states, new int[]{Color.RED, Color.BLACK});
        assertNull(SolidColors.leafOf(new ColorStateListDrawable(stateful)));
        assertNull(SolidColors.leafOf(new RippleDrawable(stateful, new ColorDrawable(Color.BLACK), null)));

        ColorDrawable fill = new ColorDrawable(Color.BLACK);
        InsetDrawable inset = new InsetDrawable(fill, 12);
        assertSame(fill, SolidColors.leafOf(inset));
        assertEquals(Color.BLACK, SolidColors.colorOf(inset));
    }

    @Test
    public void unknownAndTranslucentDrawablesAreNotTreatedAsEmptyBackgrounds() {
        assertTrue(SolidColors.isTransparent(null));
        assertTrue(SolidColors.isTransparent(new ColorDrawable(Color.TRANSPARENT)));
        assertFalse(SolidColors.isTransparent(new ColorDrawable(0x99000000)));
        assertFalse(SolidColors.isTransparent(new RippleDrawable(
                ColorStateList.valueOf(Color.WHITE), null, null)));
    }

    @Test
    public void glassDimRestoresStockWithoutOverwritingLaterAppDimOrAddingAScrim() {
        Window window = new Dialog(RuntimeEnvironment.getApplication()).getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0.6f);

        GlassSurface.WindowDim dim = new GlassSurface.WindowDim(window);
        dim.apply(0.2f);
        dim.apply(0.2f);
        assertEquals(0.2f, window.getAttributes().dimAmount, 0);
        dim.restore();
        assertEquals(0.6f, window.getAttributes().dimAmount, 0);

        dim.apply(0.2f);
        window.setDimAmount(0.4f);
        dim.restore();
        assertEquals(0.4f, window.getAttributes().dimAmount, 0);

        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        dim.apply(0.2f);
        assertEquals(0.4f, window.getAttributes().dimAmount, 0);
        assertEquals(0, window.getAttributes().flags & WindowManager.LayoutParams.FLAG_DIM_BEHIND);
    }

    @Test
    public void mountedLithoFillsAreScopedAndTranslucentReplacementsAreNotHidden() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout panel = new FrameLayout(context);
        View host = new View(context);
        panel.addView(host);
        ColorDrawable fill = new ColorDrawable(Color.BLACK);
        host.setBackground(new InsetDrawable(fill, 4));
        LithoFills.onColor(fill, Color.BLACK);

        View unrelated = new View(context);
        ColorDrawable unrelatedFill = new ColorDrawable(Color.BLACK);
        unrelated.setBackground(unrelatedFill);
        LithoFills.onColor(unrelatedFill, Color.BLACK);

        List<Drawable> found = new ArrayList<>();
        LithoFills.visitInside(panel, (drawable, color, mountedHost) -> {
            assertSame(host, mountedHost);
            assertEquals(Color.BLACK, color);
            found.add(drawable);
        });
        assertEquals(List.of(fill), found);

        LithoFills.onColor(fill, 0x70FFFFFF);
        found.clear();
        LithoFills.visitInside(panel, (drawable, color, mountedHost) -> found.add(drawable));
        assertTrue(found.isEmpty());
    }

    @Test
    public void sheetContentCountsOnlyOnceAVisibleChildHasBeenMeasured() {
        Context context = RuntimeEnvironment.getApplication();
        FrameLayout host = new FrameLayout(context);
        assertFalse(GlassSurface.hasLaidOutContent(host));
        assertFalse(GlassSurface.hasLaidOutContent(new View(context)));

        View content = new View(context);
        host.addView(content);
        assertFalse(GlassSurface.hasLaidOutContent(host));

        content.layout(0, 0, 100, 40);
        assertTrue(GlassSurface.hasLaidOutContent(host));

        content.setVisibility(View.GONE);
        assertFalse(GlassSurface.hasLaidOutContent(host));
    }

    @Test
    public void fillThatWasNeverDrawnIsSizedLikeItsFirstDrawSoItCanBeHiddenFromTheFirstFrame() {
        Context context = RuntimeEnvironment.getApplication();
        ColorDrawable leaf = new ColorDrawable(Color.BLACK);
        View host = new View(context);
        host.setBackground(new InsetDrawable(leaf, 5, 0, 5, 7));
        host.layout(0, 0, 100, 50);
        assertTrue(leaf.getBounds().isEmpty());

        GlassSurface.sizeBackground(host);
        assertEquals(new Rect(5, 0, 95, 43), leaf.getBounds());
        assertSame(leaf, SolidColors.leafOf(host.getBackground()));

        ColorDrawable unsizedLeaf = new ColorDrawable(Color.BLACK);
        View unsized = new View(context);
        unsized.setBackground(new InsetDrawable(unsizedLeaf, 5, 0, 5, 7));
        GlassSurface.sizeBackground(unsized);
        GlassSurface.sizeBackground(new View(context));
        assertTrue(unsizedLeaf.getBounds().isEmpty());
    }

    @Test
    public void backgroundOfAViewThatGrewIsSizedBeforeItsNextDrawSoThePanelCoversTheNewHeight() {
        Context context = RuntimeEnvironment.getApplication();
        ColorDrawable stock = new ColorDrawable(Color.BLACK);
        View sheet = new View(context);
        sheet.layout(0, 0, 1008, 845);
        GlassSurface.sizeBackground(stock, sheet);
        assertEquals(new Rect(0, 0, 1008, 845), stock.getBounds());

        sheet.layout(0, 0, 1008, 870);
        assertEquals("the draw has not sized it yet", new Rect(0, 0, 1008, 845), stock.getBounds());

        GlassSurface.sizeBackground(stock, sheet);
        assertEquals(new Rect(0, 0, 1008, 870), stock.getBounds());

        GlassSurface.sizeBackground(null, sheet);
        GlassSurface.sizeBackground(stock, new View(context));
        assertEquals("no stock and no size leave it alone", new Rect(0, 0, 1008, 870), stock.getBounds());
    }

    @Test
    public void aNarrowRowIsHiddenOnlyWhenItHasThePanelsOwnColor() {
        int panelColor = Color.BLACK;

        assertTrue("as wide as the panel", GlassSurface.hidesFill(1008, 1008, 0xFF272727, panelColor));
        assertTrue("exactly half the panel", GlassSurface.hidesFill(504, 1008, 0xFF272727, panelColor));
        assertFalse("a raised chip stays", GlassSurface.hidesFill(503, 1008, 0xFF272727, panelColor));
        assertTrue("a speed row in the panel color", GlassSurface.hidesFill(384, 1008, Color.BLACK, panelColor));
        assertTrue("a row within the color tolerance", GlassSurface.hidesFill(384, 1008, 0xFF050505, panelColor));
        assertFalse("no opaque panel color", GlassSurface.hidesFill(384, 1008, Color.BLACK, Color.TRANSPARENT));
        assertFalse("a translucent fill", GlassSurface.hidesFill(384, 1008, 0x80000000, panelColor));
    }
}
