/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-16.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.youtube.testing.YouTubeTestApp;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "mdpi")
public class YouWideSearchBarTest {
    private static final int APP_BAR = View.generateViewId();
    private static final int TOOLBAR_CONTAINER = View.generateViewId();
    private static final int COLLAPSING_HEADER = View.generateViewId();

    @Before
    public void installHost() {
        YouTubeTestApp.install();
    }

    @Test
    public void regularPillUsesOnlyItsOwnNativeSearchAndLeavesHeadingAndActionsAlone() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Activity activity = controller.get();
            var pane = new Pane(activity);
            var otherPane = new Pane(activity);
            var root = new FrameLayout(activity);
            root.addView(pane.appBar);
            root.addView(otherPane.appBar, below(192));
            activity.setContentView(root);

            pane.bindYou();
            otherPane.bindSearch();
            layout(root, 320);
            assertEquals(0, pane.pill().getHeight());
            assertEquals(View.VISIBLE, otherPane.stockSearch.getVisibility());

            pane.bindSearch();
            assertEquals(View.VISIBLE, pane.stockSearch.getVisibility());
            layout(root, 320);
            TextView pill = pane.pill();
            assertTrue(pill.getBackground() instanceof GradientDrawable);
            assertEquals(pane.container.getBottom(), pill.getTop());
            assertSame(pane.collapsingHeader, pane.heading.getParent());
            assertSame(pane.collapsingHeader, pane.viewChannel.getParent());
            assertTrue(pane.heading.isShown());
            for (View control : new View[] {pane.viewChannel, pane.accounts, pane.notifications, pane.settings}) {
                assertTrue(control.isShown());
                assertTrue(control.performClick());
            }
            assertEquals(4, pane.nativeControlsOpened.get());
            assertEquals(View.GONE, pane.stockSearch.getVisibility());
            assertEquals(View.VISIBLE, otherPane.stockSearch.getVisibility());

            assertTrue(pill.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
            assertEquals(1, pane.searchesOpened.get());
            assertEquals(0, otherPane.searchesOpened.get());
        }
    }

    @Test
    public void repurposedToolbarSearchAndDetachedYouPaneRestoreNativeAction() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Activity activity = controller.get();
            var pane = new Pane(activity);
            var root = new FrameLayout(activity);
            root.addView(pane.appBar);
            activity.setContentView(root);

            pane.bindSearch();
            pane.bindYou();
            layout(root, 320);
            var pill = pane.pill();
            pane.bindYou();
            assertSame(pill, pane.pill());
            assertEquals(2, pane.appBar.getChildCount());

            pane.bind(false); // Channel or another tab reuses the same stock toolbar.
            assertEquals(1, pane.appBar.getChildCount());
            assertEquals(View.VISIBLE, pane.stockSearch.getVisibility());
            pane.bindYou(); // Back to the native You pane.
            layout(root, 320);
            assertEquals(View.GONE, pane.stockSearch.getVisibility());

            YouWideSearchBar.bindAction(pane.stockIcon, false); // Menu item view reused for a different action.
            layout(root, 320);
            assertEquals(View.VISIBLE, pane.stockSearch.getVisibility());
            pane.bindSearch();
            layout(root, 320);
            assertEquals(View.GONE, pane.stockSearch.getVisibility());

            root.removeView(pane.appBar);
            assertEquals(View.VISIBLE, pane.stockSearch.getVisibility());
            root.addView(pane.appBar);
            layout(root, 320);
            assertEquals(2, pane.appBar.getChildCount());
            assertEquals(View.GONE, pane.stockSearch.getVisibility());
        }
    }

    @Test
    public void legacyYouPlacesPillAboveFeedAndHidesOnlyTheDirectSearchAction() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Activity activity = controller.get();
            var pane = new Pane(activity, false, true);
            var browseLayout = new LinearLayout(activity);
            browseLayout.setOrientation(LinearLayout.VERTICAL);
            browseLayout.addView(pane.appBar, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            FrameLayout feedHeading = pane.collapsingHeader;
            browseLayout.addView(feedHeading, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                    88));
            var root = new FrameLayout(activity);
            root.addView(browseLayout);
            activity.setContentView(root);

            pane.bindSearch();
            pane.bind(false);
            layout(root, 320);
            assertEquals(1, pane.appBar.getChildCount());
            assertEquals(View.VISIBLE, pane.stockIcon.getVisibility());

            pane.bindYou();
            layout(root, 320);
            TextView pill = pane.pill();
            assertTrue(pill.getHeight() > 0);
            assertEquals(pane.container.getBottom(), pill.getTop());
            assertEquals(pill.getBottom(), feedHeading.getTop());
            assertEquals(View.GONE, pane.stockIcon.getVisibility());
            assertTrue(pane.toolbar.isShown());
            assertTrue(pane.heading.isShown());
            for (View control : new View[] {pane.viewChannel, pane.accounts, pane.notifications, pane.settings}) {
                assertTrue(control.isShown());
                assertTrue(control.performClick());
            }
            assertEquals(4, pane.nativeControlsOpened.get());
            assertTrue(pill.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
            assertEquals(1, pane.searchesOpened.get());

            pane.bind(false);
            assertEquals(View.VISIBLE, pane.stockIcon.getVisibility());
        }
    }

    @Test
    @Config(qualifiers = "ar-rEG-ldrtl-mdpi")
    public void glassInRtlRestoresFallbackWhenTooNarrowClippedOrTheNativeHeadingIsAbsent() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Activity activity = controller.get();
            activity.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
            var pane = new Pane(activity, true);
            var root = new FrameLayout(activity);
            root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            root.addView(pane.appBar);
            activity.setContentView(root);

            pane.bindSearch();
            pane.bindYou();
            layout(root, 96);
            TextView pill = pane.pill();
            assertEquals(0, pill.getHeight());
            assertEquals(View.VISIBLE, pane.stockSearch.getVisibility());

            layout(root, 320);
            assertEquals(View.GONE, pane.stockSearch.getVisibility());
            assertEquals(View.LAYOUT_DIRECTION_RTL, pill.getLayoutDirection());
            assertEquals(Gravity.RIGHT, Gravity.getAbsoluteGravity(pill.getGravity(), pill.getLayoutDirection())
                    & Gravity.HORIZONTAL_GRAVITY_MASK);
            assertTrue(pill.getBackground() instanceof InsetDrawable);
            assertTrue(pill.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
            assertEquals(1, pane.searchesOpened.get());

            pane.appBar.offsetTopAndBottom(-pill.getTop() - 1);
            root.getViewTreeObserver().dispatchOnPreDraw();
            assertEquals(View.VISIBLE, pane.stockSearch.getVisibility());
            pane.appBar.offsetTopAndBottom(pill.getTop() + 1);
            root.getViewTreeObserver().dispatchOnPreDraw();
            assertEquals(View.GONE, pane.stockSearch.getVisibility());

            pane.collapsingHeader.removeAllViews(); // An explicitly selected generic stock You model.
            pane.bindYou();
            layout(root, 320);
            assertEquals(0, pill.getHeight());
            assertEquals(View.VISIBLE, pane.stockSearch.getVisibility());
        }
    }

    @Test
    @Config(qualifiers = "ar-rEG-ldrtl-mdpi")
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void arabicSearchLabelRendersInsideBothRtlPills() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup().visible()) {
            Activity activity = controller.get();
            activity.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
            var root = new FrameLayout(activity);
            root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
            activity.setContentView(root);

            for (boolean glass : new boolean[] {false, true}) {
                var pane = new Pane(activity, glass);
                root.addView(pane.appBar);
                pane.bindSearch();
                pane.bindYou();
                TextView pill = pane.pill();
                int icon = android.R.drawable.ic_menu_search;
                pill.setCompoundDrawablesRelativeWithIntrinsicBounds(glass ? 0 : icon, 0, glass ? icon : 0, 0);

                pill.setText("\u200Fالبحث في YouTube");
                layout(root, 96);
                layout(root, 320);
                assertEquals(View.LAYOUT_DIRECTION_RTL, pill.getLayoutDirection());
                int textWidth = pill.getWidth() - pill.getCompoundPaddingLeft() - pill.getCompoundPaddingRight();
                assertTrue(pill.getLayout().getWidth() <= textWidth);
                Bitmap withLabel = drawLabelArea(pill);

                pill.setText("");
                layout(root, 320);
                Bitmap withoutLabel = drawLabelArea(pill);
                assertEquals(withLabel.getWidth(), withoutLabel.getWidth());
                assertEquals(withLabel.getHeight(), withoutLabel.getHeight());
                assertFalse("Arabic label must appear in the " + (glass ? "glass" : "regular") + " pill",
                        withLabel.sameAs(withoutLabel));
                root.removeView(pane.appBar);
            }
        }
    }

    private static Bitmap drawLabelArea(TextView pill) {
        int left = pill.getCompoundPaddingLeft();
        int width = pill.getWidth() - left - pill.getCompoundPaddingRight();
        Bitmap bitmap = Bitmap.createBitmap(width, pill.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.translate(-left, 0);
        pill.draw(canvas);
        return bitmap;
    }

    private static FrameLayout.LayoutParams below(int topMargin) {
        var params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = topMargin;
        return params;
    }

    private static void layout(FrameLayout root, int width) {
        int height = 480;
        int widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY);
        root.measure(widthSpec, heightSpec);
        root.layout(0, 0, width, height);
        root.getViewTreeObserver().dispatchOnPreDraw();
        // Search visibility owns a second layout, just as on the next real traversal.
        root.measure(widthSpec, heightSpec);
        root.layout(0, 0, width, height);
        root.getViewTreeObserver().dispatchOnPreDraw();
    }

    private static final class Pane {
        final AtomicInteger searchesOpened = new AtomicInteger();
        final AtomicInteger nativeControlsOpened = new AtomicInteger();
        final LinearLayout appBar;
        final FrameLayout container;
        final FrameLayout collapsingHeader;
        final FrameLayout toolbar;
        final View heading;
        final View viewChannel;
        final View accounts;
        final View settings;
        final View notifications;
        final FrameLayout stockSearch;
        final ImageView stockIcon;
        final boolean glass;
        final boolean legacy;

        Pane(Activity activity) {
            this(activity, false);
        }

        Pane(Activity activity, boolean glass) {
            this(activity, glass, false);
        }

        Pane(Activity activity, boolean glass, boolean legacy) {
            this.glass = glass;
            this.legacy = legacy;
            appBar = new LinearLayout(activity);
            appBar.setId(APP_BAR);
            appBar.setOrientation(LinearLayout.VERTICAL);
            container = new FrameLayout(activity);
            container.setId(TOOLBAR_CONTAINER);
            appBar.addView(container,
                    new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, legacy ? 56 : 144));

            collapsingHeader = new FrameLayout(activity);
            if (!legacy) {
                collapsingHeader.setId(COLLAPSING_HEADER);
                container.addView(collapsingHeader, below(56));
            }
            heading = new TextView(activity);
            collapsingHeader.addView(heading);
            viewChannel = addControl(collapsingHeader);

            toolbar = new FrameLayout(activity);
            container.addView(toolbar, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, 56));
            accounts = addControl(legacy ? collapsingHeader : toolbar);
            settings = addControl(toolbar);
            notifications = addControl(toolbar);
            stockSearch = new FrameLayout(activity);
            if (!legacy) {
                toolbar.addView(stockSearch);
            }
            stockIcon = new ImageView(activity);
            (legacy ? toolbar : stockSearch).addView(stockIcon);
            stockIcon.setOnClickListener(view -> searchesOpened.incrementAndGet());
        }

        private View addControl(FrameLayout parent) {
            View control = new View(parent.getContext());
            control.setOnClickListener(view -> nativeControlsOpened.incrementAndGet());
            parent.addView(control, new FrameLayout.LayoutParams(48, 48));
            return control;
        }

        void bindSearch() {
            YouWideSearchBar.bindAction(stockIcon, true);
        }

        void bindYou() {
            bind(true);
        }

        void bind(boolean isYou) {
            YouWideSearchBar.bindToolbar(toolbar, isYou, glass, legacy, TOOLBAR_CONTAINER, APP_BAR, COLLAPSING_HEADER);
        }

        TextView pill() {
            return (TextView) appBar.getChildAt(1);
        }
    }
}
