/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.refresh;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.jellyfinsta.extension.instagram.settings.Settings;
import app.jellyfinsta.extension.instagram.settings.SharedPref;
import app.jellyfinsta.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class RefreshPullGuardTest {
    private static final int FEED_TAB_ID = 0x7f0b1001;
    private static final int CLIPS_TAB_ID = 0x7f0b1002;
    private static final int ROOT_CLIPS_LAYOUT_ID = 0x7f0b1003;

    private Activity activity;
    private FrameLayout homeRoot;
    private View homeRefreshView;
    private AtomicInteger refreshableCalls;
    private AtomicInteger swipeCalls;
    private AtomicReference<String> sourceIdRef;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SharedPref.setBooleanPref(Settings.REFRESH_PULL_GUARD.key, true);
        SharedPref.setBooleanPref(Settings.HOME_REFRESH_UNDO.key, true);
        SharedPref.setBooleanPref(Settings.REELS_REFRESH_CONFIRM.key, true);
        SharedPref.setStringPref(Settings.REFRESH_UNDO_TIMEOUT.key, "5");
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_RIM.key, "0");

        RefreshPullGuard.resetForTest();
        RefreshPullGuard.setResourceIdsForTest(FEED_TAB_ID, CLIPS_TAB_ID, ROOT_CLIPS_LAYOUT_ID);

        refreshableCalls = new AtomicInteger();
        swipeCalls = new AtomicInteger();
        sourceIdRef = new AtomicReference<>();

        RefreshPullGuard.setTestBridge(new RefreshPullGuard.TestBridge() {
            @Nullable
            @Override
            public String getRefreshSourceId(@Nullable View view) {
                return sourceIdRef.get();
            }

            @Override
            public void invokeRefreshableListener(@Nullable Object listener) {
                refreshableCalls.incrementAndGet();
            }

            @Override
            public void invokeSwipeRefreshListener(@Nullable Object listener) {
                swipeCalls.incrementAndGet();
            }
        });

        activity = Robolectric.buildActivity(Activity.class).setup().get();
        homeRoot = new FrameLayout(activity);
        homeRefreshView = new View(activity);
        homeRoot.addView(homeRefreshView);
        activity.setContentView(homeRoot);
    }

    @After
    public void tearDown() {
        RefreshPullGuard.resetForTest();
    }

    @Test
    public void defaultsEnableReelsOnlyAndDisableHomeAndSetTimerToThreeSeconds() {
        assertTrue(Settings.REFRESH_PULL_GUARD.defaultValue);
        assertFalse(Settings.HOME_REFRESH_UNDO.defaultValue);
        assertTrue(Settings.REELS_REFRESH_CONFIRM.defaultValue);
        assertEquals("3", Settings.REFRESH_UNDO_TIMEOUT.defaultValue);

        SharedPref.setStringPref(Settings.REFRESH_UNDO_TIMEOUT.key, "0");
        assertEquals(1, Pref.refreshUndoTimeoutSeconds());
        SharedPref.setStringPref(Settings.REFRESH_UNDO_TIMEOUT.key, "99");
        assertEquals(10, Pref.refreshUndoTimeoutSeconds());
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key, false);
        assertTrue(Pref.liquidGlassDockReelsLift());
    }

    @Test
    public void homePullShowsBottomRightDropletUndoAndCancelsWhenTapped() {
        sourceIdRef.set(RefreshPullGuard.HOME_SOURCE_ID);

        assertTrue(RefreshPullGuard.interceptRefreshablePull(homeRefreshView, new Object()));
        assertTrue(RefreshPullGuard.hasPendingHomeRefreshForTest());
        assertEquals(0, refreshableCalls.get());

        View undoBtn = RefreshPullGuard.getUndoButtonForTest();
        assertNotNull(undoBtn);
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) undoBtn.getLayoutParams();
        assertEquals(Gravity.BOTTOM | Gravity.END, lp.gravity);
        assertTrue(lp.bottomMargin > 0);
        assertEquals(0f, undoBtn.getElevation(), 0.001f);
        assertTrue(undoBtn.getClipToOutline());
        assertTrue(undoBtn.getBackground() instanceof RefreshPullGuard.LiquidGlassSurfaceDrawable);
        assertNotNull(homeRoot.getRootView().findViewWithTag("jellyfinsta_home_refresh_undo_blob"));

        undoBtn.performClick();
        assertFalse(RefreshPullGuard.hasPendingHomeRefreshForTest());

        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(6000));
        assertEquals(0, refreshableCalls.get());
    }

    @Test
    public void homePullRespectsCustomTimerSlider() {
        SharedPref.setStringPref(Settings.REFRESH_UNDO_TIMEOUT.key, "8");
        SharedPref.flush();
        long expectedTimeout = RefreshPullGuard.getUndoTimeoutMs();
        assertEquals(8000L, expectedTimeout);
        sourceIdRef.set(RefreshPullGuard.HOME_SOURCE_ID);

        final long[] firedAtMs = {-1L};
        RefreshPullGuard.setTestBridge(new RefreshPullGuard.TestBridge() {
            @Nullable
            @Override
            public String getRefreshSourceId(@Nullable View view) {
                return sourceIdRef.get();
            }

            @Override
            public void invokeRefreshableListener(@Nullable Object listener) {
                firedAtMs[0] = SystemClock.uptimeMillis();
                refreshableCalls.incrementAndGet();
            }

            @Override
            public void invokeSwipeRefreshListener(@Nullable Object listener) {
                swipeCalls.incrementAndGet();
            }
        });

        assertTrue(RefreshPullGuard.interceptRefreshablePull(homeRefreshView, new Object()));
        long afterPostMs = SystemClock.uptimeMillis();
        // Robolectric 4.17 advances past the 8s ValueAnimator during idleFor(), so verify exact elapsed delay
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(8000));
        assertEquals(1, refreshableCalls.get());
        assertTrue(
                "Expected refresh to wait at least 8000ms, got " + (firedAtMs[0] - afterPostMs),
                firedAtMs[0] - afterPostMs >= 8000L
        );
        assertFalse(RefreshPullGuard.hasPendingHomeRefreshForTest());
    }

    @Test
    public void homeTabRetapShowsUndoAndReplaysAfterTimeout() {
        View homeTab = new View(activity);
        homeTab.setId(FEED_TAB_ID);
        homeTab.setSelected(true);
        homeTab.layout(0, 0, 120, 120);
        homeRoot.addView(homeTab);

        AtomicBoolean replayedUp = new AtomicBoolean(false);
        homeTab.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                replayedUp.set(true);
            }
            return false;
        });

        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 60f, 60f, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 30L, MotionEvent.ACTION_UP, 60f, 60f, 0);

        assertFalse(RefreshPullGuard.onTabChildTouch(homeTab, down));
        assertTrue(RefreshPullGuard.onTabChildTouch(homeTab, up));
        assertFalse(replayedUp.get());
        assertNotNull(RefreshPullGuard.getUndoButtonForTest());

        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(5000));
        assertTrue(replayedUp.get());

        down.recycle();
        up.recycle();
    }

    @Test
    public void reelsOverlayAnchorsAboveBottomDockWithZeroWindowBlurAndConfirms() {
        FrameLayout clipsRoot = new FrameLayout(activity);
        clipsRoot.setId(ROOT_CLIPS_LAYOUT_ID);
        View reelsRefresh = new View(activity);
        clipsRoot.addView(reelsRefresh);
        homeRoot.addView(clipsRoot);

        assertTrue(RefreshPullGuard.interceptRefreshablePull(reelsRefresh, new Object()));
        ViewGroup overlay = RefreshPullGuard.getActiveReelsOverlayForTest();
        View card = RefreshPullGuard.getActiveReelsCardForTest();
        assertNotNull(overlay);
        assertNotNull(card);

        FrameLayout.LayoutParams cardLp = (FrameLayout.LayoutParams) card.getLayoutParams();
        assertEquals(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, cardLp.gravity);
        assertTrue(cardLp.bottomMargin > 0);
        assertEquals(0f, card.getElevation(), 0.001f);
        assertTrue(card.getClipToOutline());
        assertTrue(card.getBackground() instanceof RefreshPullGuard.LiquidGlassSurfaceDrawable);
        SharedPref.setStringPref(Settings.LIQUID_GLASS_DOCK_RIM.key, "80");
        SharedPref.flush();
        RefreshPullGuard.LiquidGlassSurfaceDrawable cardGlass =
                (RefreshPullGuard.LiquidGlassSurfaceDrawable) card.getBackground();
        assertEquals(0f, cardGlass.getEffectiveRimForTest(), 0.0001f);
        assertNotNull(overlay.findViewWithTag("jellyfinsta_reels_refresh_blob"));
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        int fallbackMaxW = Math.max(
                Math.round(240f * activity.getResources().getDisplayMetrics().density),
                screenW - Math.round(28f * activity.getResources().getDisplayMetrics().density)
        );
        float dockRatio = Math.max(0.75f, Math.min(1f, Pref.liquidGlassDockMaxWidthPercent() / 100f));
        int expectedFallbackW = Math.round(fallbackMaxW * dockRatio);
        assertEquals(expectedFallbackW, cardLp.width);
        assertEquals(0, refreshableCalls.get());

        TextView titleTv = (TextView) findTextView(card, "Refresh Reels?");
        TextView msgTv = (TextView) findTextView(
                card,
                "Reload your Reels feed and lose your current position?"
        );
        TextView cancelBtn = (TextView) findTextView(card, "Cancel");
        TextView refreshBtn = (TextView) findTextView(card, "Refresh");
        assertNotNull(titleTv);
        assertNotNull(msgTv);
        assertNotNull(cancelBtn);
        assertNotNull(refreshBtn);
        assertEquals(Typeface.create(Typeface.DEFAULT, Typeface.BOLD), titleTv.getTypeface());
        assertEquals(Typeface.DEFAULT, msgTv.getTypeface());
        assertEquals(Typeface.create(Typeface.DEFAULT, Typeface.BOLD), cancelBtn.getTypeface());
        assertEquals(Typeface.create(Typeface.DEFAULT, Typeface.BOLD), refreshBtn.getTypeface());

        refreshBtn.performClick();
        assertEquals(1, refreshableCalls.get());
    }

    interface FakeOnRefreshListener {
        void onRefresh();
    }

    @Test
    public void swipeRefreshProxyInterceptsReelsAndAvoidsDoublePopup() {
        FrameLayout clipsRoot = new FrameLayout(activity);
        clipsRoot.setId(ROOT_CLIPS_LAYOUT_ID);
        View swipeView = new View(activity);
        clipsRoot.addView(swipeView);
        homeRoot.addView(clipsRoot);

        AtomicInteger realCalls = new AtomicInteger();
        FakeOnRefreshListener real = realCalls::incrementAndGet;
        FakeOnRefreshListener wrapped = (FakeOnRefreshListener) RefreshPullGuard.wrapSwipeRefreshListener(
                swipeView, real, FakeOnRefreshListener.class
        );
        assertNotNull(wrapped);
        assertEquals(real.hashCode(), wrapped.hashCode());
        assertTrue(wrapped.equals(real));
        // Double-wrap is idempotent
        assertTrue(wrapped == RefreshPullGuard.wrapSwipeRefreshListener(
                swipeView, wrapped, FakeOnRefreshListener.class
        ));
        // Passing wrapped proxy directly into onAnimationEnd hook skips duplicate interception
        assertFalse(RefreshPullGuard.interceptSwipeRefreshPull(swipeView, wrapped));

        // Invoking proxy.onRefresh() intercepts and shows popup without calling real listener
        wrapped.onRefresh();
        assertEquals(0, realCalls.get());
        assertEquals(0, swipeCalls.get());
        View card = RefreshPullGuard.getActiveReelsCardForTest();
        assertNotNull(card);

        View refreshBtn = findTextView(card, "Refresh");
        assertNotNull(refreshBtn);
        refreshBtn.performClick();
        assertEquals(1, swipeCalls.get());
    }

    @Test
    public void swipeRefreshProxyForwardsNonReelsDirectly() {
        View nonReelsSwipe = new View(activity);
        homeRoot.addView(nonReelsSwipe);

        AtomicInteger realCalls = new AtomicInteger();
        FakeOnRefreshListener real = realCalls::incrementAndGet;
        FakeOnRefreshListener wrapped = (FakeOnRefreshListener) RefreshPullGuard.wrapSwipeRefreshListener(
                nonReelsSwipe, real, FakeOnRefreshListener.class
        );
        assertNotNull(wrapped);
        wrapped.onRefresh();
        assertEquals(1, realCalls.get());
        assertNull(RefreshPullGuard.getActiveReelsOverlayForTest());
    }

    @Test
    public void swipeRefreshWrappingRootClipsLayoutIsRecognizedAsReels() {
        FrameLayout swipeWrapper = new FrameLayout(activity);
        FrameLayout clipsRoot = new FrameLayout(activity);
        clipsRoot.setId(ROOT_CLIPS_LAYOUT_ID);
        swipeWrapper.addView(clipsRoot);
        homeRoot.addView(swipeWrapper);

        assertTrue(RefreshPullGuard.isReelsSwipeRefreshView(swipeWrapper));
        assertTrue(RefreshPullGuard.interceptSwipeRefreshPull(swipeWrapper, new Object()));
        assertNotNull(RefreshPullGuard.getActiveReelsOverlayForTest());
    }

    @Test
    public void reelsTabRetapTriggersFullRefreshInsteadOfReplayingTabTap() {
        FrameLayout clipsRoot = new FrameLayout(activity);
        clipsRoot.setId(ROOT_CLIPS_LAYOUT_ID);
        View swipeView = new View(activity);
        clipsRoot.addView(swipeView);
        homeRoot.addView(clipsRoot);

        // Register listener before tab re-tap (simulates fragment setup)
        FakeOnRefreshListener real = () -> { };
        RefreshPullGuard.wrapSwipeRefreshListener(swipeView, real, FakeOnRefreshListener.class);

        View reelsTab = new View(activity);
        reelsTab.setId(CLIPS_TAB_ID);
        reelsTab.setSelected(true);
        reelsTab.layout(0, 0, 120, 120);
        homeRoot.addView(reelsTab);

        AtomicBoolean replayedTabTap = new AtomicBoolean(false);
        reelsTab.setOnTouchListener((v, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                replayedTabTap.set(true);
            }
            return false;
        });

        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 60f, 60f, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 30L, MotionEvent.ACTION_UP, 60f, 60f, 0);

        assertFalse(RefreshPullGuard.onTabChildTouch(reelsTab, down));
        assertTrue(RefreshPullGuard.onTabChildTouch(reelsTab, up));
        View card = RefreshPullGuard.getActiveReelsCardForTest();
        assertNotNull(card);

        View refreshBtn = findTextView(card, "Refresh");
        assertNotNull(refreshBtn);
        refreshBtn.performClick();

        // Must fire the real Reels swipe refresh listener instead of replaying tab tap!
        assertEquals(1, swipeCalls.get());
        assertFalse(replayedTabTap.get());

        down.recycle();
        up.recycle();
    }

    @Test
    public void jellySpringResponseStartsAtZeroOvershootsAndSettlesAtOne() {
        assertEquals(0f, RefreshPullGuard.springResponseForTest(0f, 19f, 0.56f), 0.0001f);
        float peak = 0f;
        for (int i = 1; i <= 50; i++) {
            float v = RefreshPullGuard.springResponseForTest(i * 0.01f, 19f, 0.56f);
            if (v > peak) peak = v;
        }
        assertTrue("Expected spring overshoot > 1.05, got " + peak, peak > 1.05f);
        float settled = RefreshPullGuard.springResponseForTest(0.54f, 19f, 0.56f);
        assertTrue("Expected spring to settle near 1.0, got " + settled, Math.abs(settled - 1f) < 0.02f);
    }

    @Test
    public void mergedDropPathBuildsCleanContoursAcrossAllPhases() {
        android.graphics.Path path = new android.graphics.Path();

        // Merged flush onto capsule edge (smooth concave fillets)
        RefreshPullGuard.buildMergedDropPath(
                path, 20f, 380f, 200f, 80f, 320f, 90f, 200f, 28f, 22f, 0f, false
        );
        assertFalse(path.isEmpty());

        // Stretching pinched neck before snap
        RefreshPullGuard.buildMergedDropPath(
                path, 20f, 380f, 200f, 80f, 320f, 70f, 180f, 28f, 22f, 0.7f, false
        );
        assertFalse(path.isEmpty());

        // Detached rounded drop
        RefreshPullGuard.buildMergedDropPath(
                path, 20f, 380f, 200f, 40f, 360f, 50f, 168f, 28f, 22f, 0f, true
        );
        assertFalse(path.isEmpty());
    }

    @Test
    public void reelsOverlayFitsCleanlyInsideHostInEdgeToEdgeDockMode() {
        SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, true);
        SharedPref.flush();
        try {
            FrameLayout clipsRoot = new FrameLayout(activity);
            clipsRoot.setId(ROOT_CLIPS_LAYOUT_ID);
            View reelsRefresh = new View(activity);
            clipsRoot.addView(reelsRefresh);
            homeRoot.addView(clipsRoot);

            assertTrue(RefreshPullGuard.interceptRefreshablePull(reelsRefresh, new Object()));
            ViewGroup overlay = RefreshPullGuard.getActiveReelsOverlayForTest();
            View card = RefreshPullGuard.getActiveReelsCardForTest();
            assertNotNull(overlay);
            assertNotNull(card);

            int screenW = activity.getResources().getDisplayMetrics().widthPixels;
            FrameLayout.LayoutParams cardLp = (FrameLayout.LayoutParams) card.getLayoutParams();
            assertTrue("Expected edge-to-edge card width < screenW, got " + cardLp.width, cardLp.width < screenW);

            View morph = overlay.findViewWithTag("jellyfinsta_reels_refresh_blob");
            assertNotNull(morph);
            assertTrue("Expected morph width <= screenW, got " + morph.getLayoutParams().width,
                    morph.getLayoutParams().width <= screenW);
        } finally {
            SharedPref.setBooleanPref(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key, false);
            SharedPref.flush();
        }
    }

    @Test
    public void reelsSwipeRefreshPullIsInterceptedForClipsLayout() {
        FrameLayout clipsRoot = new FrameLayout(activity);
        clipsRoot.setId(ROOT_CLIPS_LAYOUT_ID);
        View swipeView = new View(activity);
        clipsRoot.addView(swipeView);
        homeRoot.addView(clipsRoot);

        assertTrue(RefreshPullGuard.interceptSwipeRefreshPull(swipeView, new Object()));
        assertNotNull(RefreshPullGuard.getActiveReelsOverlayForTest());
        assertEquals(0, swipeCalls.get());
    }

    @Test
    public void reelsTabDragDoesNotTriggerOverlay() {
        View reelsTab = new View(activity);
        reelsTab.setId(CLIPS_TAB_ID);
        reelsTab.setSelected(true);
        reelsTab.layout(0, 0, 120, 120);
        homeRoot.addView(reelsTab);

        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 60f, 60f, 0);
        MotionEvent move = MotionEvent.obtain(now, now + 10L, MotionEvent.ACTION_MOVE, 240f, 60f, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 20L, MotionEvent.ACTION_UP, 60f, 60f, 0);

        assertFalse(RefreshPullGuard.onTabChildTouch(reelsTab, down));
        assertFalse(RefreshPullGuard.onTabChildTouch(reelsTab, move));
        assertFalse(RefreshPullGuard.onTabChildTouch(reelsTab, up));
        assertNull(RefreshPullGuard.getActiveReelsOverlayForTest());

        down.recycle();
        move.recycle();
        up.recycle();
    }

    @Nullable
    private static View findTextView(View root, String text) {
        if (root instanceof TextView) {
            TextView tv = (TextView) root;
            if (text.contentEquals(tv.getText())) {
                return tv;
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View found = findTextView(vg.getChildAt(i), text);
                if (found != null) return found;
            }
        }
        return null;
    }
}
