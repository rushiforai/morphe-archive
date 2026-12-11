package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.WeakHashMap;

import app.zaxor.extension.zalo.navigation.liquidglass.LiquidGlassView;

/**
 * Verifies chat header Liquid Glass title padding alignment (converges cleanly without overlapping
 * the left curved capsule rim and restores original padding when glass is disabled).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ChatHeaderPaddingRobolectricTest {
    private ActivityController<Activity> controller;
    private Activity activity;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    private void layout(View root, int width, int height) {
        root.measure(
            View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        root.layout(0, 0, width, height);
    }

    @Test
    public void dedicatedMiddleContainerGetsExactStartInsetConvergesAndRestoresCleanly() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);

        View backBtn = new View(activity);
        header.addView(backBtn, new LinearLayout.LayoutParams(144, 144));

        LinearLayout middle = new LinearLayout(activity);
        middle.setOrientation(LinearLayout.VERTICAL);
        middle.setPaddingRelative(6, 0, 0, 0);

        TextView title = new TextView(activity);
        title.setText("TO\u1ea2N KEO");
        middle.addView(title, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(activity);
        subtitle.setText("Truy c\u1eadp 5 ph\u00fat tr\u01b0\u1edbc");
        middle.addView(subtitle, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        header.addView(middle, new LinearLayout.LayoutParams(0, 144, 1f));

        View rightBtn = new View(activity);
        header.addView(rightBtn, new LinearLayout.LayoutParams(144, 144));

        activity.setContentView(header);
        layout(header, 1080, 144);

        // Suppose the center glass capsule starts at window X = 159 (overlapping title at X = 150)
        float density = 3f;
        int pillLeftWin = 159;
        WeakHashMap<View, int[]> state = new WeakHashMap<>();
        int[] scratch = new int[2];

        ChatScreenGlass.alignHeaderTitleInset(
            header, backBtn, rightBtn, title, subtitle, pillLeftWin, density, state, scratch);
        layout(header, 1080, 144);

        int[] titlePos = new int[2];
        title.getLocationInWindow(titlePos);
        int expectedMinLeft = pillLeftWin + Math.round(ChatScreenGlass.HEADER_TITLE_START_INSET_DP * density);
        assertEquals("Title left edge must sit cleanly at pillLeft + 14dp", expectedMinLeft, titlePos[0]);
        int appliedStart = middle.getPaddingStart();
        assertTrue(appliedStart > 6);

        // Second pre-draw pass must converge with ZERO drift or accumulation
        ChatScreenGlass.alignHeaderTitleInset(
            header, backBtn, rightBtn, title, subtitle, pillLeftWin, density, state, scratch);
        assertEquals("Repeated pre-draw must not accumulate padding", appliedStart, middle.getPaddingStart());

        // Disabling glass restores original paddingStart = 6
        ChatScreenGlass.restoreHeaderStartPaddings(state);
        assertEquals(6, middle.getPaddingStart());
    }

    @Test
    public void flatHeaderPadsTitleAndSubtitleDirectlyWhenNoDedicatedContainerExists() {
        FrameLayout header = new FrameLayout(activity);

        View backBtn = new View(activity);
        header.addView(backBtn, new FrameLayout.LayoutParams(144, 144));

        TextView title = new TextView(activity);
        title.setText("TO\u1ea2N KEO");
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(600, 72);
        tlp.leftMargin = 150;
        header.addView(title, tlp);

        TextView subtitle = new TextView(activity);
        subtitle.setText("Online");
        FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(600, 60);
        slp.leftMargin = 150;
        slp.topMargin = 72;
        header.addView(subtitle, slp);

        View rightBtn = new View(activity);
        FrameLayout.LayoutParams rlp = new FrameLayout.LayoutParams(144, 144);
        rlp.leftMargin = 936;
        header.addView(rightBtn, rlp);

        activity.setContentView(header);
        layout(header, 1080, 144);

        float density = 3f;
        int pillLeftWin = 159;
        WeakHashMap<View, int[]> state = new WeakHashMap<>();
        int[] scratch = new int[2];

        ChatScreenGlass.alignHeaderTitleInset(
            header, backBtn, rightBtn, title, subtitle, pillLeftWin, density, state, scratch);
        layout(header, 1080, 144);

        int expectedPad = (pillLeftWin + Math.round(ChatScreenGlass.HEADER_TITLE_START_INSET_DP * density)) - 150;
        assertEquals(expectedPad, title.getPaddingStart());
        assertEquals(expectedPad, subtitle.getPaddingStart());

        // Second pass converges with zero accumulation
        ChatScreenGlass.alignHeaderTitleInset(
            header, backBtn, rightBtn, title, subtitle, pillLeftWin, density, state, scratch);
        assertEquals(expectedPad, title.getPaddingStart());
        assertEquals(expectedPad, subtitle.getPaddingStart());

        ChatScreenGlass.restoreHeaderStartPaddings(state);
        assertEquals(0, title.getPaddingStart());
        assertEquals(0, subtitle.getPaddingStart());
    }

    @Test
    public void iconOnlyDockActiveDropStaysCompactAndCenteredDespiteWeightedSelectedTab() {
        float density = activity.getResources().getDisplayMetrics().density;
        int dockWidth = Math.round(294f * density);
        int dockHeight = Math.round(52f * density);

        LiquidGlassView pill = new LiquidGlassView(activity);
        FrameLayout tabBar = new FrameLayout(activity);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        // Simulate Zalo's CustomMainTab: selected tab 0 has weight 1.7 while tabs 1..3 have weight 1.0
        for (int i = 0; i < 4; i++) {
            FrameLayout tab = new FrameLayout(activity);
            tab.addView(new View(activity), new FrameLayout.LayoutParams(
                Math.round(24f * density), Math.round(24f * density)));
            row.addView(tab, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, i == 0 ? 1.7f : 1f));
        }
        tabBar.addView(row, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pill.addView(tabBar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View pager = new View(activity);
        FrameLayout root = new FrameLayout(activity);
        root.addView(pager, new FrameLayout.LayoutParams(dockWidth, dockHeight));
        root.addView(pill, new FrameLayout.LayoutParams(dockWidth, dockHeight));
        activity.setContentView(root);

        GlassTabIndicator indicator = GlassTabIndicator.attach(pill, tabBar, pager, 0xFF1E1E1E, true);
        assertTrue(indicator != null);

        layout(root, dockWidth, dockHeight);
        indicator.onPreDraw();

        // Host is child 0 inside pill; drop is child 0 inside host.
        ViewGroup host = (ViewGroup) pill.getChildAt(0);
        View drop = host.getChildAt(0);
        int expectedDropWidth = Math.round(GlassTabIndicator.MAX_COMPACT_DROP_WIDTH_DP * density);
        int expectedPadY = Math.round(GlassTabIndicator.COMPACT_PAD_Y_DP * density);
        int expectedDropHeight = dockHeight - expectedPadY * 2;
        float expectedSlot0Center = dockWidth / 8f;
        float actualDropCenter = drop.getLeft() + drop.getWidth() / 2f;

        assertEquals("Drop width must stay compact (56dp), not bloated 1.7x tab width",
            expectedDropWidth, drop.getWidth(), 2f);
        assertEquals("Drop height must keep 7dp concentric top/bottom margin (38dp in 52dp dock)",
            expectedDropHeight, drop.getHeight(), 2f);
        assertEquals("Drop center must align directly with equal-width slot 0 icon center",
            expectedSlot0Center, actualDropCenter, 2f);
    }

    @Test
    public void dockBadgeCenteringStripsStalePaddingAndShapesSecondaryBadgesUniformly() {
        float density = activity.getResources().getDisplayMetrics().density;
        int dockWidth = Math.round(300f * density);
        int dockHeight = Math.round(52f * density);

        LiquidGlassView pill = new LiquidGlassView(activity);
        FrameLayout tabBar = new FrameLayout(activity);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        // Tab 0: has crookedly-padded "5+" badge; Tab 1: plain label "Bạn" (no bg); Tab 2: tall "N" badge
        TextView msgBadge = new TextView(activity);
        msgBadge.setText("5+");
        msgBadge.setPadding(12, 4, 2, 10);
        msgBadge.setBackground(new android.graphics.drawable.ColorDrawable(0xFFFF0000));

        TextView plainLabel = new TextView(activity);
        plainLabel.setText("B\u1ea1n");

        TextView feedBadge = new TextView(activity);
        feedBadge.setText("N");
        feedBadge.setPadding(0, 8, 0, 8);
        feedBadge.setBackground(new android.graphics.drawable.ColorDrawable(0xFFFF0000));

        for (int i = 0; i < 3; i++) {
            FrameLayout tab = new FrameLayout(activity);
            FrameLayout iconGroup = new FrameLayout(activity);
            iconGroup.addView(new View(activity), new FrameLayout.LayoutParams(
                Math.round(24f * density), Math.round(24f * density)));
            tab.addView(iconGroup, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            if (i == 0) {
                tab.addView(msgBadge, new FrameLayout.LayoutParams(
                    Math.round(18f * density), Math.round(18f * density)));
            } else if (i == 1) {
                tab.addView(plainLabel, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            } else {
                tab.addView(feedBadge, new FrameLayout.LayoutParams(
                    Math.round(12f * density), Math.round(22f * density)));
            }
            row.addView(tab, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        tabBar.addView(row, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pill.addView(tabBar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View pager = new View(activity);
        FrameLayout root = new FrameLayout(activity);
        root.addView(pager, new FrameLayout.LayoutParams(dockWidth, dockHeight));
        root.addView(pill, new FrameLayout.LayoutParams(dockWidth, dockHeight));
        activity.setContentView(root);

        GlassTabIndicator indicator = GlassTabIndicator.attach(pill, tabBar, pager, 0xFFFFFFFF, false);
        assertTrue(indicator != null);

        layout(root, dockWidth, dockHeight);
        indicator.onPreDraw();

        // "5+" badge must have zero residual uneven padding, centered gravity, and 19x16dp pill size
        assertEquals(0, msgBadge.getPaddingLeft());
        assertEquals(0, msgBadge.getPaddingTop());
        assertEquals(0, msgBadge.getPaddingRight());
        assertEquals(0, msgBadge.getPaddingBottom());
        assertEquals(android.view.Gravity.CENTER, msgBadge.getGravity());
        assertEquals(Math.round(19f * density), msgBadge.getLayoutParams().width);
        assertEquals(Math.round(16f * density), msgBadge.getLayoutParams().height);

        // "N" secondary badge must be normalized into a crisp 16x16dp circle with zero padding
        assertEquals(0, feedBadge.getPaddingTop());
        assertEquals(0, feedBadge.getPaddingBottom());
        assertEquals(Math.round(16f * density), feedBadge.getLayoutParams().width);
        assertEquals(Math.round(16f * density), feedBadge.getLayoutParams().height);

        // Plain label without badge background must NOT be turned into a red pill
        assertEquals(0f, plainLabel.getAlpha(), 0.001f);
        assertEquals(null, plainLabel.getBackground());
    }
}
