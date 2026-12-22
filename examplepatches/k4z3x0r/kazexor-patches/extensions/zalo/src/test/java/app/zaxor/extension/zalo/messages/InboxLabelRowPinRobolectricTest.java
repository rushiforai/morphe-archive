package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import app.zaxor.extension.zalo.navigation.LiquidGlassNav;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

import com.zing.zalo.zdesign.component.tab.ZdsTabBar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * Zalo's "Ưu tiên | Khác" row and the inbox tab dock ("Tất cả / Quan trọng / Công việc / … / +")
 * in overlay mode under it. On Zalo 26.12.01 that row is not built yet when the dock is attached at
 * the end of {@code MessagesView}'s onCreateView: it sits behind
 * {@code ViewStub stub_conversation_label_tab}, which {@code MessagesView.x7()} inflates later.
 * So the dock is mounted as a strip at the top of {@code layout_container}, and its top margin
 * keeps it under the row once the row is laid out.
 *
 * <p>When the conversation list is scrolled, Zalo's hide-on-scroll animation
 * ({@code MessagesView.R6/S6}) slides the row up by its height with {@code translationY}, with no
 * layout pass. With the dock shown, the row stays put like a header, so the dock stays under it
 * and no band of the scrolling list opens above the dock. With the dock hidden, Zalo slides the
 * row as before.
 *
 * <p>The fake views copy the parts of {@code messageslist.xml} and
 * {@code layout_conversation_label_tab.xml} the dock reads. Zalo's view ids do not exist in a
 * test, so the views are built with a context whose resources resolve the id names it looks up.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "w400dp-h800dp-xxhdpi")
public class InboxLabelRowPinRobolectricTest {
    private static final String BAR_TAG = "zaxor-inbox-filter-bar";
    /** Height of Zalo's "Ưu tiên | Khác" row and its tab bar. */
    private static final int ROW_DP = 44;
    /** Height of Zalo's floating top action bar in the Full-Bleed tests. */
    private static final int ACTION_BAR_DP = 56;
    private static final Map<String, Integer> IDS = new HashMap<>();

    private static int id(String name) {
        Integer known = IDS.get(name);
        if (known == null) {
            known = View.generateViewId();
            IDS.put(name, known);
        }
        return known;
    }

    /** Resolves Zalo's id names to ids made up for the test, like Zalo's own resources would. */
    private static final class ZaloIds extends ContextWrapper {
        private final Resources resources;

        @SuppressWarnings("deprecation")
        ZaloIds(Context base) {
            super(base);
            Resources real = base.getResources();
            resources = new Resources(real.getAssets(), real.getDisplayMetrics(), real.getConfiguration()) {
                @Override
                public int getIdentifier(String name, String defType, String defPackage) {
                    Integer known = "id".equals(defType) ? IDS.get(name) : null;
                    return known != null ? known : super.getIdentifier(name, defType, defPackage);
                }
            };
        }

        @Override
        public Resources getResources() {
            return resources;
        }
    }

    private ActivityController<Activity> controller;
    private Activity activity;
    private Context context;
    private FrameLayout root;
    private FrameLayout container;
    private ViewStub stub;
    private RecyclerView list;
    /** Set when Zalo's row is inflated. */
    private ViewGroup row;
    private ZdsTabBar tabs;
    /** Top overlap of the Full-Bleed action bar, 0 without Full-Bleed. */
    private int fullBleedTop;

    @Before
    public void setUp() {
        IDS.clear();
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        context = new ZaloIds(activity);
        assertTrue(ZaxorPrefs.of(context).edit().putBoolean(ZaxorPrefs.INBOX_FILTER_CHIPS, true).commit());
    }

    @After
    public void tearDown() {
        if (controller != null) controller.pause().stop().destroy();
    }

    @Test
    public void dockSitsUnderZalosRowAtRest() {
        openMessagesTab();
        zaloShowsLabelRow();

        assertEquals(restTop(), top(theOnlyStrip()));
        assertTrue("the dock is below Zalo's row, not behind it", top(theOnlyStrip()) >= row.getBottom());
        assertTrue(theOnlyDock().isShown());
        assertTrue("Zalo's own tabs stay usable", tabs.isShown());
    }

    @Test
    public void zalosRowStaysPutWhenZaloSlidesItAway() {
        openMessagesTab();
        zaloShowsLabelRow();
        int rowRest = top(row);
        int dockRest = top(theOnlyStrip());

        zaloSlidesLabelRowBy(20);
        assertEquals(rowRest, top(row));
        assertEquals(dockRest, top(theOnlyStrip()));

        zaloSlidesLabelRowBy(ROW_DP);
        assertEquals("the row stays where it is laid out", rowRest, top(row));
        assertEquals("and the dock stays under it", dockRest, top(theOnlyStrip()));
        assertTrue(tabs.isShown());
        assertTrue(theOnlyDock().isShown());
    }

    @Test
    public void rowIsBackInPlaceBeforeTheFrameIsDrawn() {
        openMessagesTab();
        zaloShowsLabelRow();

        // One animation frame of R6: the animator moves the row, then the window's pre-draw runs.
        // No layout, no posted work.
        row.setTranslationY(-dp(30));
        preDraw();

        assertEquals(0f, row.getTranslationY(), 0f);
    }

    @Test
    public void zaloSlidesTheRowAsBeforeWhenTheChipsAreOff() {
        openMessagesTab();
        zaloShowsLabelRow();

        InboxFilter.setEnabled(context, false);
        frame();
        zaloSlidesLabelRowBy(ROW_DP);
        assertEquals("with the dock hidden the row is left to Zalo", -dp(ROW_DP), row.getTranslationY(), 0f);

        InboxFilter.setEnabled(context, true);
        frame();
        assertEquals("with the dock shown again the row is back in place", 0f, row.getTranslationY(), 0f);
    }

    @Test
    public void aHiddenRowIsLeftAlone() {
        openMessagesTab();
        zaloShowsLabelRow();
        // MessagesView.E7 hides the row when both of Zalo's label features are off.
        row.setVisibility(View.GONE);
        frame();

        zaloSlidesLabelRowBy(ROW_DP);

        assertEquals(-dp(ROW_DP), row.getTranslationY(), 0f);
    }

    @Test
    public void listKeepsItsRoomWhileZaloTriesToSlideTheRow() {
        openMessagesTab();
        zaloShowsLabelRow();
        int restPadding = list.getPaddingTop();
        assertTrue("the list is padded down below the dock", restPadding >= restTop() + dp(InboxTabDock.DOCK_HEIGHT_DP));

        zaloSlidesLabelRowBy(ROW_DP);
        // A new message, or any change in the list, lays the list out.
        list.requestLayout();
        frame();

        assertEquals(restPadding, list.getPaddingTop());
    }

    @Test
    public void inFullBleedTheRowStaysPutToo() {
        openMessagesTabFullBleed();
        zaloShowsLabelRow();
        int rowRest = top(row);
        int dockRest = top(theOnlyStrip());
        assertEquals(restTop(), dockRest);

        zaloSlidesLabelRowBy(ROW_DP);

        assertEquals(rowRest, top(row));
        assertEquals(dockRest, top(theOnlyStrip()));
    }

    @Test
    public void dockInsideZalosRowIsLeftToMoveWithIt() {
        // The row already exists when the dock is attached: the dock takes the tab bar's place
        // inside Zalo's row, there is no second row above it, and Zalo slides the row as before.
        openMessagesTabWithRowBuilt();
        View dock = theOnlyStrip();
        assertTrue("mounted inside Zalo's row", isInside(dock, row));
        int[] at = new int[2];
        dock.getLocationInWindow(at);
        int restY = at[1];

        zaloSlidesLabelRowBy(ROW_DP);

        assertEquals(-dp(ROW_DP), row.getTranslationY(), 0f);
        dock.getLocationInWindow(at);
        assertEquals("moves with the row", restY - dp(ROW_DP), at[1]);
    }

    // ---------------------------------------------------------------- Zalo's side

    /**
     * Builds {@code messageslist}'s {@code layout_container}: the label-row stub first, then the
     * conversation list, attaches the dock the way the onCreateView hook does, and shows it.
     */
    private void openMessagesTab() {
        buildMessagesView(false);
        InboxFilter.attachFilterBar(root);
        activity.setContentView(root);
        frame();
    }

    private void openMessagesTabWithRowBuilt() {
        buildMessagesView(true);
        InboxFilter.attachFilterBar(root);
        activity.setContentView(root);
        frame();
    }

    private void buildMessagesView(boolean rowBuilt) {
        root = new FrameLayout(context);
        container = new FrameLayout(context);
        container.setId(id("layout_container"));
        stub = new ViewStub(context);
        stub.setId(id("stub_conversation_label_tab"));
        stub.setLayoutResource(android.R.layout.simple_list_item_1);
        stub.setLayoutInflater(new LayoutInflater(context) {
            @Override
            public LayoutInflater cloneInContext(Context newContext) {
                return this;
            }

            @Override
            public View inflate(int resource, ViewGroup parent, boolean attachToRoot) {
                return buildLabelRow();
            }
        });
        container.addView(stub, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        list = new RecyclerView(context);
        list.setId(id("recycler_view_msgList"));
        container.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(container, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (rowBuilt) {
            stub.inflate();
            row.bringToFront();
            list.setPadding(list.getPaddingLeft(), dp(ROW_DP), list.getPaddingRight(), list.getPaddingBottom());
        }
    }

    /**
     * The Messages tab inside Zalo's {@code MainTabFrameLayout} with the opt-in Full-Bleed
     * floating glass on: {@code pager} starts at the top, behind the floating action bar.
     */
    private void openMessagesTabFullBleed() {
        ZaxorPrefs.of(context).edit()
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_NAV, true)
            .putBoolean(ZaxorPrefs.LIQUID_GLASS_FULL_BLEED, true)
            .commit();
        FrameLayout mainFrame = new FrameLayout(context);
        FrameLayout pager = new FrameLayout(context);
        pager.setId(id("pager"));
        mainFrame.addView(pager, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View actionBar = new View(context);
        actionBar.setId(id("zalo_action_bar"));
        mainFrame.addView(actionBar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(ACTION_BAR_DP)));
        LinearLayout bottomTabs = new LinearLayout(context);
        bottomTabs.setId(id("sliding_tabs"));
        mainFrame.addView(bottomTabs, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(52), Gravity.BOTTOM));
        LiquidGlassNav.wrap(mainFrame);
        activity.setContentView(mainFrame);
        frame();

        openMessagesTab();
        ((ViewGroup) root.getParent()).removeView(root);
        pager.addView(root, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        activity.setContentView(mainFrame);
        frame();
        fullBleedTop = LiquidGlassNav.topOverlapFor(container);
        assertTrue("full-bleed mode is on for this screen", fullBleedTop > 0);
    }

    /** {@code layout_conversation_label_tab}: tab bar on the left (weight 6), funnel on the right (weight 4). */
    private ViewGroup buildLabelRow() {
        LinearLayout labelRow = new LinearLayout(context);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setMinimumHeight(dp(ROW_DP));
        labelRow.setBackground(new ColorDrawable(0xFF1B1C1F));
        FrameLayout left = new FrameLayout(context);
        tabs = new ZdsTabBar(context);
        left.addView(tabs, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(ROW_DP)));
        labelRow.addView(left, new LinearLayout.LayoutParams(0, dp(ROW_DP), 6f));
        LinearLayout right = new LinearLayout(context);
        ImageView funnel = new ImageView(context);
        right.addView(funnel, new LinearLayout.LayoutParams(dp(24), dp(24)));
        labelRow.addView(right, new LinearLayout.LayoutParams(0, dp(ROW_DP), 4f));
        row = labelRow;
        return labelRow;
    }

    /** What {@code MessagesView.x7()} and {@code J7()} do when the row is first needed. */
    private void zaloShowsLabelRow() {
        stub.inflate();
        row.bringToFront();
        row.setVisibility(View.VISIBLE);
        if (list.getPaddingTop() != dp(ROW_DP)) {
            list.setPadding(list.getPaddingLeft(), dp(ROW_DP), list.getPaddingRight(), list.getPaddingBottom());
        }
        frame();
        assertNotNull(row);
    }

    /** What Zalo's hide-on-scroll animation (MessagesView.R6/S6) leaves on the row. */
    private void zaloSlidesLabelRowBy(int dpUp) {
        row.setTranslationY(-dp(dpUp));
        frame();
    }

    // ---------------------------------------------------------------- helpers

    /** Where the dock rests under Zalo's shown row, as InboxFilter places it. */
    private int restTop() {
        return InboxFilter.resolveOverlayDockTopMargin(true, fullBleedTop, dp(ROW_DP), px(4), px(2));
    }

    private static boolean isInside(View view, View ancestor) {
        for (Object p = view.getParent(); p instanceof View; p = ((View) p).getParent()) {
            if (p == ancestor) return true;
        }
        return false;
    }

    private static int top(View view) {
        return Math.round(view.getTop() + view.getTranslationY());
    }

    private View theOnlyStrip() {
        List<View> tagged = new ArrayList<>();
        collectTagged(root, tagged);
        assertEquals("exactly one dock should be mounted", 1, tagged.size());
        return tagged.get(0);
    }

    private InboxTabDock theOnlyDock() {
        InboxTabDock dock = findDock(theOnlyStrip());
        assertNotNull(dock);
        return dock;
    }

    private static void collectTagged(View view, List<View> out) {
        if (BAR_TAG.equals(view.getTag())) out.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collectTagged(group.getChildAt(i), out);
        }
    }

    private static InboxTabDock findDock(View view) {
        if (view instanceof InboxTabDock) return (InboxTabDock) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                InboxTabDock hit = findDock(group.getChildAt(i));
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private void frame() {
        ShadowLooper.idleMainLooper();
        for (int pass = 0; pass < 3; pass++) {
            layoutOnly();
            ShadowLooper.idleMainLooper();
        }
    }

    @Test
    public void nativeLabelRowIsHiddenWhenPriorityAndOtherAreDisabled() {
        InboxFilter.setVisibleModes(context, java.util.EnumSet.of(InboxFilter.Mode.UNREAD));
        openMessagesTab();
        zaloShowsLabelRow();

        assertEquals(View.GONE, row.getVisibility());
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) theOnlyStrip().getLayoutParams();
        assertEquals(0, lp.topMargin);

        InboxFilter.setVisibleModes(context, java.util.EnumSet.of(InboxFilter.Mode.PRIORITY));
        InboxFilter.refreshAllBars(false);
        frame();
        assertEquals(View.VISIBLE, row.getVisibility());

        InboxFilter.setHideNativeTabsEnabled(context, true);
        frame();
        assertEquals(View.GONE, row.getVisibility());

        InboxFilter.setHideNativeTabsEnabled(context, false);
        frame();
        assertEquals(View.VISIBLE, row.getVisibility());
    }

    /** One measure and layout of the window, and its pre-draw, with no posted work run. */
    private void layoutOnly() {
        View decor = activity.getWindow().getDecorView();
        int width = activity.getResources().getDisplayMetrics().widthPixels;
        int height = activity.getResources().getDisplayMetrics().heightPixels;
        decor.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        RecyclerView.windowInLayout = true;
        try {
            decor.layout(0, 0, width, height);
        } finally {
            RecyclerView.windowInLayout = false;
        }
        decor.getViewTreeObserver().dispatchOnGlobalLayout();
        decor.getViewTreeObserver().dispatchOnPreDraw();
    }

    /** The window's pre-draw only: no layout, no posted work. */
    private void preDraw() {
        activity.getWindow().getDecorView().getViewTreeObserver().dispatchOnPreDraw();
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** ZaloUi.px rounding, which InboxFilter uses for its gaps. */
    private int px(int value) {
        return app.zaxor.extension.zalo.ui.ZaloUi.px(context, value);
    }
}
