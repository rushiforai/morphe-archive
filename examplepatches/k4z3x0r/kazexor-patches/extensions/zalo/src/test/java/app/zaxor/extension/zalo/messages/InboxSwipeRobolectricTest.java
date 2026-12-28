package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Verifies horizontal swipe tab switching on an R8-obfuscated {@code RecyclerView} inside a
 * {@code ViewPager} + intermediate pull-to-refresh container: blocks ONLY the ancestor
 * {@code ViewPager} on touch down, switches custom & built-in {@link InboxFilter} tabs on
 * horizontal swipe, preserves vertical scrolling and horizontally-scrollable children (Stories),
 * and yields back to the {@code ViewPager} when disabled.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class InboxSwipeRobolectricTest {

    /** Simulates Zalo's outer MainTabView ViewPager. */
    public static final class FakeViewPager extends FrameLayout {
        boolean disallowIntercept;

        public FakeViewPager(Context context) {
            super(context);
        }

        @Override
        public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
            this.disallowIntercept = disallowIntercept;
            super.requestDisallowInterceptTouchEvent(disallowIntercept);
        }
    }

    /** Simulates an intermediate PullToRefresh / SwipeRefreshLayout inside MessagesView. */
    public static final class FakePullRefreshLayout extends FrameLayout {
        boolean disallowIntercept;

        public FakePullRefreshLayout(Context context) {
            super(context);
        }

        @Override
        public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
            this.disallowIntercept = disallowIntercept;
            super.requestDisallowInterceptTouchEvent(disallowIntercept);
        }
    }

    /** Simulates R8-obfuscated RecyclerView.OnItemTouchListener (3 methods, obfuscated names). */
    public interface ObfuscatedItemTouchListener {
        boolean a(FakeObfuscatedRecyclerView rv, MotionEvent e);
        void b(FakeObfuscatedRecyclerView rv, MotionEvent e);
        void c(boolean disallow);
    }

    /** Simulates R8-obfuscated RecyclerView where remove(x) appears before add(y). */
    public static final class FakeObfuscatedRecyclerView extends FrameLayout {
        private final ArrayList<ObfuscatedItemTouchListener> listeners = new ArrayList<>();
        private ObfuscatedItemTouchListener intercepting;

        public FakeObfuscatedRecyclerView(Context context) {
            super(context);
        }

        /** Deliberately listed first as removeOnItemTouchListener to verify structural probe skips it. */
        public void a(ObfuscatedItemTouchListener listener) {
            listeners.remove(listener);
        }

        /** Obfuscated addOnItemTouchListener. */
        public void b(ObfuscatedItemTouchListener listener) {
            listeners.add(listener);
        }

        int listenerCount() {
            return listeners.size();
        }

        boolean dispatchSimulatedTouch(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                intercepting = null;
            }
            if (intercepting != null) {
                intercepting.b(this, ev);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    intercepting = null;
                }
                return true;
            }
            for (int i = 0; i < listeners.size(); i++) {
                ObfuscatedItemTouchListener l = listeners.get(i);
                if (l.a(this, ev)) {
                    intercepting = l;
                    return true;
                }
            }
            return false;
        }
    }

    /** Simulates a horizontal Stories carousel inside the Messages RecyclerView. */
    public static final class FakeHorizontalCarousel extends View {
        public FakeHorizontalCarousel(Context context) {
            super(context);
        }

        @Override
        public boolean canScrollHorizontally(int direction) {
            return true;
        }
    }

    private ActivityController<Activity> controller;
    private Activity activity;
    private FakeViewPager pager;
    private FakePullRefreshLayout pullRefresh;
    private FakeObfuscatedRecyclerView recycler;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();

        ZaxorPrefs.of(activity).edit().clear().commit();
        ChatTags.invalidateCache();
        InboxFilter.resetSessionDefault();
        InboxFilter.setEnabled(activity, true);
        InboxFilter.setSwipeTabsEnabled(activity, true);
        InboxFilter.setVisibleModes(activity, InboxFilter.defaultVisibleModes());

        // Seed 3 custom tabs matching user scenario: Quan trọng -> Công việc -> abcxyz
        List<ChatTags.Tag> tags = Arrays.asList(
            new ChatTags.Tag("imp", "Quan tr\u1ecdng", 0xFFEF4444),
            new ChatTags.Tag("work", "C\u00f4ng vi\u1ec7c", 0xFF3B82F6),
            new ChatTags.Tag("abc", "abcxyz", 0xFF10B981)
        );
        ChatTags.setEnabled(activity, true);
        ChatTags.saveTags(activity, tags);

        pager = new FakeViewPager(activity);
        pullRefresh = new FakePullRefreshLayout(activity);
        recycler = new FakeObfuscatedRecyclerView(activity);

        View row = new View(activity);
        row.setClickable(true);
        recycler.addView(row, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        pullRefresh.addView(recycler, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        pager.addView(pullRefresh, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        activity.setContentView(pager);

        pager.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.EXACTLY));
        pager.layout(0, 0, 1080, 2000);
    }

    @Test public void rowBadgesSurviveFilterTabsOffAndPreservePreview() {
        ChatTags.testPatchAppliedOverride = Boolean.TRUE;
        ChatTags.testAccountOverride = "test_acct";
        assertFalse(ChatTags.isRowBadgeEnabled(activity));
        ChatTags.setConversationTags(activity, "fixture", Arrays.asList("work"));
        String preview = "hello";
        assertEquals(preview, ChatTags.decoratePreviewWithTags(activity, "fixture", preview, false));
        ChatTags.setRowBadgeEnabled(activity, true);
        CharSequence result = ChatTags.decoratePreviewWithTags(activity, "fixture", preview, false);
        assertTrue(result instanceof android.text.Spanned);
        assertEquals(1, ((android.text.Spanned) result).getSpans(0, result.length(), ChatTags.TagPillSpan.class).length);
        assertTrue(result.toString().endsWith(preview));
        assertEquals(result, ChatTags.decoratePreviewWithTags(activity, "fixture", result, false));
        assertEquals(preview, ChatTags.decoratePreviewWithTags(activity, "other", preview, false));
        // Tags and row badges are independent of the filter tabs (issue #404).
        InboxFilter.setEnabled(activity, false);
        CharSequence filterOff = ChatTags.decoratePreviewWithTags(activity, "fixture", preview, false);
        assertEquals(result.toString(), filterOff.toString());
        assertEquals(1, ((android.text.Spanned) filterOff)
            .getSpans(0, filterOff.length(), ChatTags.TagPillSpan.class).length);
        InboxFilter.setEnabled(activity, true);
        assertTrue(ChatTags.isEnabled(activity));
        ChatTags.setEnabled(activity, false);
        assertEquals(preview, ChatTags.decoratePreviewWithTags(activity, "fixture", preview, false));
    }

    @After
    public void tearDown() {
        ChatTags.testPatchAppliedOverride = null;
        ChatTags.testAccountOverride = null;
        InboxFilter.resetSessionDefault();
        ChatTags.invalidateCache();
        controller.pause().stop().destroy();
    }

    private void swipe(float startX, float startY, float endX, float endY) {
        long downTime = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, startX, startY, 0);
        recycler.dispatchSimulatedTouch(down);
        down.recycle();

        int steps = 4;
        for (int i = 1; i <= steps; i++) {
            float frac = i / (float) steps;
            float x = startX + (endX - startX) * frac;
            float y = startY + (endY - startY) * frac;
            MotionEvent move = MotionEvent.obtain(
                downTime, downTime + i * 16L, MotionEvent.ACTION_MOVE, x, y, 0);
            recycler.dispatchSimulatedTouch(move);
            move.recycle();
        }

        MotionEvent up = MotionEvent.obtain(
            downTime, downTime + (steps + 1) * 16L, MotionEvent.ACTION_UP, endX, endY, 0);
        recycler.dispatchSimulatedTouch(up);
        up.recycle();
    }

    @Test
    public void structuralBridgeFindsObfuscatedAddAndSwitchesTabsOnSwipeWithoutBlockingPullRefresh() {
        assertTrue(InboxFilter.attachSwipeTabSwitcher(recycler));
        assertEquals(1, recycler.listenerCount());
        // Re-attaching is idempotent
        assertTrue(InboxFilter.attachSwipeTabSwitcher(recycler));
        assertEquals(1, recycler.listenerCount());

        // On ACTION_DOWN, ONLY ancestor ViewPager is disallowed; intermediate pull-to-refresh stays free
        long t0 = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t0, t0, MotionEvent.ACTION_DOWN, 540f, 800f, 0);
        assertFalse(recycler.dispatchSimulatedTouch(down));
        down.recycle();
        assertTrue("Ancestor ViewPager must be disallowed on ACTION_DOWN", pager.disallowIntercept);
        assertFalse("Intermediate pull-to-refresh must NOT be blocked on ACTION_DOWN", pullRefresh.disallowIntercept);
        MotionEvent cancel = MotionEvent.obtain(t0, t0 + 10L, MotionEvent.ACTION_CANCEL, 540f, 800f, 0);
        recycler.dispatchSimulatedTouch(cancel);
        cancel.recycle();

        // Start on ALL -> swipe left -> Quan trọng -> Công việc -> abcxyz -> Ưu tiên -> Khác
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.activeMode());
        assertNull(InboxFilter.activeTagId());

        swipe(800f, 800f, 250f, 810f);
        assertEquals("imp", InboxFilter.activeTagId());

        swipe(800f, 800f, 250f, 805f);
        assertEquals("work", InboxFilter.activeTagId());

        swipe(800f, 800f, 250f, 800f);
        assertEquals("abc", InboxFilter.activeTagId());

        swipe(800f, 800f, 250f, 800f);
        assertNull(InboxFilter.activeTagId());
        assertEquals(InboxFilter.Mode.PRIORITY, InboxFilter.activeMode());

        swipe(800f, 800f, 250f, 800f);
        assertEquals(InboxFilter.Mode.OTHER, InboxFilter.activeMode());

        // Swiping right steps back: Khác -> Ưu tiên -> abcxyz
        swipe(250f, 800f, 800f, 800f);
        assertEquals(InboxFilter.Mode.PRIORITY, InboxFilter.activeMode());

        swipe(250f, 800f, 800f, 800f);
        assertEquals("abc", InboxFilter.activeTagId());

        // Vertical scroll does NOT switch tabs
        swipe(540f, 1200f, 560f, 400f);
        assertEquals("abc", InboxFilter.activeTagId());
    }

    @Test
    public void horizontalChildCarouselAndDisabledSettingYieldCleanly() {
        FakeHorizontalCarousel stories = new FakeHorizontalCarousel(activity);
        recycler.addView(stories, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 300));
        pager.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.EXACTLY));
        pager.layout(0, 0, 1080, 2000);

        assertTrue(InboxFilter.attachSwipeTabSwitcher(recycler));
        // Swiping inside y=150 (Stories carousel) must NOT switch inbox tabs
        swipe(800f, 150f, 200f, 150f);
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.activeMode());
        assertNull(InboxFilter.activeTagId());

        // Turning off swipe tabs stops blocking ViewPager and stops switching
        InboxFilter.setSwipeTabsEnabled(activity, false);
        pager.disallowIntercept = false;
        swipe(800f, 800f, 200f, 800f);
        assertFalse(pager.disallowIntercept);
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.activeMode());
        assertNull(InboxFilter.activeTagId());
    }

    @Test
    public void emptyTabAndWhitespaceSwipeWorksWhenOnInterceptMoveIsSkipped() {
        // Remove all rows to simulate an empty classifier tab / empty space (mFirstTouchTarget == null).
        recycler.removeAllViews();
        assertTrue(InboxFilter.attachSwipeTabSwitcher(recycler));
        assertEquals(InboxFilter.Mode.ALL, InboxFilter.activeMode());

        // Simulate real Android ViewGroup with mFirstTouchTarget == null:
        // ACTION_DOWN hits onInterceptTouchEvent, then ACTION_MOVE/UP go straight to OnTouchListener.
        long downTime = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, 800f, 1400f, 0);
        recycler.dispatchSimulatedTouch(down);
        recycler.dispatchTouchEvent(down);
        down.recycle();
        assertTrue("ViewPager must stay blocked on empty-space ACTION_DOWN", pager.disallowIntercept);

        for (int step = 1; step <= 6; step++) {
            float x = 800f + (200f - 800f) * (step / 6f);
            MotionEvent move = MotionEvent.obtain(downTime, downTime + step * 16L, MotionEvent.ACTION_MOVE, x, 1400f, 0);
            recycler.dispatchTouchEvent(move);
            move.recycle();
        }
        MotionEvent up = MotionEvent.obtain(downTime, downTime + 112L, MotionEvent.ACTION_UP, 200f, 1400f, 0);
        recycler.dispatchTouchEvent(up);
        up.recycle();

        assertEquals("Empty-space swipe left must switch ALL -> Quan trọng", "imp", InboxFilter.activeTagId());
    }
}
