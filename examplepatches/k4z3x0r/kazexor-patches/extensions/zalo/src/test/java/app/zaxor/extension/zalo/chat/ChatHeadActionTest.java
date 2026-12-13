package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.WindowManager;

import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

public class ChatHeadActionTest {
    @Test
    public void redirectsLivePhotoAndVideoCameraOnAndroid11Plus() {
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            30, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 1, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 2, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 3, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 7, ChatHeadAction.DEFAULT_EDITOR_MODES));
    }

    @Test
    public void keepsGalleryPhotoAndVideoEditorInsideMiniChat() {
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 4, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 5, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 9, new int[] { 4, 5, 9 }));
    }

    @Test
    public void ignoresPreAndroid11AndNonCameraViews() {
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            29, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, "com.zing.zalo.ui.chat.ChatView", 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
        assertFalse(ChatHeadAction.shouldRedirectCamera(
            35, null, 0, ChatHeadAction.DEFAULT_EDITOR_MODES));
    }

    @Test
    public void handlesNullEditorModesDefensively() {
        assertTrue(ChatHeadAction.shouldRedirectCamera(
            35, ChatHeadAction.ZALO_CAMERA_VIEW_CLASS, 0, null));
    }

    @Test
    public void passthroughMiniChatOverlayCapsAlphaOnAndroid12PlusSoSurroundingControlsStayInteractive() {
        // Minimized floating chat head: HostFrameLayout is FLAG_NOT_TOUCHABLE full-screen.
        // Android 12+ (API 31+) blocks underlying taps when alpha > maxObscuringOpacity (0.8f).
        float alphaA15 = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.8f, true, true, false);
        assertEquals(0.8f, alphaA15, 0.001f);

        // Respects stricter OEM/system max obscuring opacity if < 0.8f
        float strictAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.6f, true, true, false);
        assertEquals(0.6f, strictAlpha, 0.001f);

        // Pre-Android 12 (API 30) retains 1.0f
        float alphaA11 = ChatHeadAction.computeSafeOverlayAlpha(
            30, 1.0f, 0.8f, true, true, false);
        assertEquals(1.0f, alphaA11, 0.001f);

        // Invisible empty touch-proxy view (sdVar when maximized) gets 0.0f alpha
        float proxyAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.8f, true, true, true);
        assertEquals(0.0f, proxyAlpha, 0.001f);

        // Maximized active Mini Chat restores crisp 1.0f alpha when touchable again
        float activeAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 0.8f, 0.8f, false, true, false);
        assertEquals(1.0f, activeAlpha, 0.001f);

        // Hidden Mini Chat overlay drops to 0.0f alpha
        float hiddenAlpha = ChatHeadAction.computeSafeOverlayAlpha(
            35, 1.0f, 0.8f, false, false, false);
        assertEquals(0.0f, hiddenAlpha, 0.001f);

        // Hidden-then-shown overlay (0.0f -> visible) restores visible opacity cleanly
        assertEquals(0.8f, ChatHeadAction.computeSafeOverlayAlpha(35, 0.0f, 0.8f, true, true, false), 0.001f);
        assertEquals(1.0f, ChatHeadAction.computeSafeOverlayAlpha(30, 0.0f, 0.8f, true, true, false), 0.001f);
        assertEquals(1.0f, ChatHeadAction.computeSafeOverlayAlpha(35, 0.0f, 0.8f, false, true, false), 0.001f);
    }

    @Test
    public void overlayFlagsEnforceNonTouchModalAndHiddenPassthrough() {
        // Hidden overlay MUST become NOT_TOUCHABLE | NOT_FOCUSABLE
        int hiddenFlags = ChatHeadAction.computeSafeOverlayFlags(
            ChatHeadAction.FLAG_NOT_TOUCH_MODAL, ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT, false);
        assertTrue((hiddenFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertTrue((hiddenFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);

        // Non-fullscreen focusable floating chat MUST include FLAG_NOT_TOUCH_MODAL so outside taps pass through
        int floatingFlags = ChatHeadAction.computeSafeOverlayFlags(0, 600, 800, true);
        assertTrue((floatingFlags & ChatHeadAction.FLAG_NOT_TOUCH_MODAL) != 0);
        assertEquals(0, floatingFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE);

        // Passthrough (NOT_TOUCHABLE) overlay must also be NOT_FOCUSABLE
        int passthroughFlags = ChatHeadAction.computeSafeOverlayFlags(
            ChatHeadAction.FLAG_NOT_TOUCHABLE, ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT, true);
        assertTrue((passthroughFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
    }

    @Test
    public void hideThenShowSendsPassthroughOnlyWhileHiddenAndKeepsZalosParams() {
        FakeOverlayView chat = new FakeOverlayView();
        WindowManager.LayoutParams lp = overlayParams(ChatHeadAction.FLAG_NOT_TOUCH_MODAL, 720, 960);
        chat.setLayoutParams(lp);
        RecordingViewManager vm = new RecordingViewManager();

        // 1) Hidden: the window is sent NOT_TOUCHABLE | NOT_FOCUSABLE at alpha 0; Zalo's params keep
        // Zalo's flags and size, so there is nothing to restore later.
        chat.vis = View.GONE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, chat, lp);
        assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
        assertEquals(0.0f, vm.sentAlpha, 0.001f);
        assertEquals(720, vm.sentWidth);
        assertEquals(960, vm.sentHeight);
        assertEquals(ChatHeadAction.FLAG_NOT_TOUCH_MODAL, lp.flags);

        // 2) A repeated hide sends the same.
        ChatHeadAction.safeUpdateOverlayLayout(vm, chat, lp);
        assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertEquals(ChatHeadAction.FLAG_NOT_TOUCH_MODAL, lp.flags);

        // 3) Shown: touchable, focusable and NOT_TOUCH_MODAL again, with Zalo's size and alpha.
        chat.vis = View.VISIBLE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, chat, lp);
        assertEquals(0, vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE);
        assertEquals(0, vm.sentFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE);
        assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCH_MODAL) != 0);
        assertEquals(720, vm.sentWidth);
        assertEquals(960, vm.sentHeight);
        assertEquals(1.0f, vm.sentAlpha, 0.001f);

        // 4) A plain View touch proxy is sent 0x0 while it is passthrough; Zalo's params keep its size,
        // so it is sent at full size again once Zalo makes it touchable.
        View proxy = new View(null);
        WindowManager.LayoutParams plp = overlayParams(ChatHeadAction.FLAG_NOT_TOUCHABLE, 1080, 2400);
        ChatHeadAction.safeUpdateOverlayLayout(vm, proxy, plp);
        assertEquals(0, vm.sentWidth);
        assertEquals(0, vm.sentHeight);
        assertEquals(1080, plp.width);
        assertEquals(2400, plp.height);
        plp.flags &= ~ChatHeadAction.FLAG_NOT_TOUCHABLE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, proxy, plp);
        assertEquals(1080, vm.sentWidth);
        assertEquals(2400, vm.sentHeight);
        assertEquals(0, vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE);
    }

    private static WindowManager.LayoutParams overlayParams(int flags, int width, int height) {
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.type = ChatHeadAction.TYPE_APPLICATION_OVERLAY;
        lp.flags = flags;
        lp.width = width;
        lp.height = height;
        lp.alpha = 1.0f;
        return lp;
    }

    private static final class FakeOverlayView extends View {
        final Map<Integer, Object> tags = new HashMap<>();
        int vis = View.VISIBLE;
        ViewGroup.LayoutParams lp;

        FakeOverlayView() {
            super(null);
        }

        @Override public Object getTag(int key) { return tags.get(key); }
        @Override public void setTag(int key, Object tag) {
            if (tag == null) tags.remove(key); else tags.put(key, tag);
        }
        @Override public int getVisibility() { return vis; }
        @Override public ViewGroup.LayoutParams getLayoutParams() { return lp; }
        @Override public void setLayoutParams(ViewGroup.LayoutParams params) { this.lp = params; }
    }

    @Test
    public void safeUpdateOverlayLayoutKeepsZalosParamsAndGravityClampingRespectsAnchors() {
        // Gravity-aware bounds clamping
        int[] leftTop = WaveVZaloSuite.clampOverlayCoordinates(
                -100, -40, 160, 160, 1080, 2400, 120, Gravity.TOP | Gravity.LEFT);
        assertEquals(0, leftTop[0]);
        assertEquals(0, leftTop[1]);

        int[] center = WaveVZaloSuite.clampOverlayCoordinates(
                -900, 1800, 160, 160, 1080, 2400, 120, Gravity.CENTER);
        assertEquals(-540, center[0]);
        assertEquals(1200, center[1]);

        int[] centerInBounds = WaveVZaloSuite.clampOverlayCoordinates(
                -220, -310, 160, 160, 1080, 2400, 120, Gravity.CENTER);
        assertEquals(-220, centerInBounds[0]);
        assertEquals(-310, centerInBounds[1]);

        int[] rightEnd = WaveVZaloSuite.clampOverlayCoordinates(
                -140, -80, 160, 160, 1080, 2400, 120, Gravity.END | Gravity.BOTTOM);
        assertEquals(-140, rightEnd[0]);
        assertEquals(-80, rightEnd[1]);

        // A hidden window is sent passthrough flags, while Zalo's LayoutParams keep Zalo's own flags
        // and size.
        FakeOverlayView view = new FakeOverlayView();
        view.vis = View.GONE;
        WindowManager.LayoutParams lp = overlayParams(0, 640, 800);
        view.setLayoutParams(lp);

        RecordingViewManager fakeVm = new RecordingViewManager();

        ChatHeadAction.safeUpdateOverlayLayout(fakeVm, view, lp);
        assertTrue((fakeVm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertEquals(0, lp.flags);
        assertEquals(640, lp.width);
        assertEquals(800, lp.height);
    }

    /** Records what each WindowManager call sends, before the hook hands Zalo its params back. */
    private static final class RecordingViewManager implements ViewManager {
        int calls;
        int sentFlags;
        int sentWidth;
        int sentHeight;
        float sentAlpha;

        private void record(ViewGroup.LayoutParams p) {
            calls++;
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) p;
            sentFlags = lp.flags;
            sentWidth = lp.width;
            sentHeight = lp.height;
            sentAlpha = lp.alpha;
        }

        @Override public void addView(View v, ViewGroup.LayoutParams p) { record(p); }
        @Override public void updateViewLayout(View v, ViewGroup.LayoutParams p) { record(p); }
        @Override public void removeView(View v) { }
    }

    @Test
    public void chatOpenedWhileTheWindowIsHiddenComesBackTouchable() {
        // Mini Chat bubble host: Zalo's collapsed flags (NOT_FOCUSABLE | NOT_TOUCHABLE | LAYOUT_IN_SCREEN
        // | LAYOUT_INSET_DECOR). The user opens the Zalo app, so Zalo hides the window, and opens the
        // chat while it is hidden with bit operations on the same LayoutParams.
        final int collapsed = 0x10118;
        final int notTouchModal = 0x20;
        FakeOverlayView host = new FakeOverlayView();
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.type = ChatHeadAction.TYPE_APPLICATION_OVERLAY;
        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.flags = collapsed;
        host.setLayoutParams(lp);
        RecordingViewManager vm = new RecordingViewManager();

        ChatHeadAction.safeUpdateOverlayLayout(vm, host, lp);
        assertEquals(collapsed, vm.sentFlags);

        host.vis = View.GONE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, host, lp);
        assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertEquals("Zalo's params keep Zalo's flags while hidden", collapsed, lp.flags);

        lp.flags &= ~(ChatHeadAction.FLAG_NOT_FOCUSABLE | ChatHeadAction.FLAG_NOT_TOUCHABLE);
        lp.flags |= notTouchModal;
        ChatHeadAction.safeUpdateOverlayLayout(vm, host, lp);
        assertTrue("A hidden window stays passthrough", (vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertEquals("The opened chat survives in Zalo's params", 0x10120, lp.flags);

        host.vis = View.VISIBLE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, host, lp);
        assertEquals("The open chat is touchable and focusable again", 0x10120, vm.sentFlags);
        assertEquals(0x10120, lp.flags);
    }

    @Test
    public void hideThenMutatedFlagThenShowNeverLeavesChatHeadFrozenUntouchable() {
        // Issue #30 regression: when Zalo opens Camera from Chat Head and collapses/restores
        // the floating avatar, Zalo may flip an unrelated WindowManager flag bit (e.g.
        // FLAG_WATCH_OUTSIDE_TOUCH = 0x40000) while hidden. Previously origFlags != appliedHiddenFlags
        // caused our injected FLAG_NOT_TOUCHABLE to remain stranded forever until force-stop.
        final int flagLayoutNoLimits = 0x00000200;
        final int flagWatchOutsideTouch = 0x00040000;
        FakeOverlayView avatar = new FakeOverlayView();
        WindowManager.LayoutParams lp = overlayParams(ChatHeadAction.FLAG_NOT_FOCUSABLE | flagLayoutNoLimits, 160, 160);
        avatar.setLayoutParams(lp);
        RecordingViewManager vm = new RecordingViewManager();

        // 1) Hide chat head avatar when Camera launches -> the window is sent FLAG_NOT_TOUCHABLE
        avatar.vis = View.GONE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, avatar, lp);
        assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertEquals(0.0f, vm.sentAlpha, 0.001f);

        // 2) Zalo flips an unrelated flag bit on its persistent LayoutParams before re-showing
        lp.flags |= flagWatchOutsideTouch;

        // 3) Exit Camera -> chat head becomes visible again: FLAG_NOT_TOUCHABLE must be cleared,
        // Zalo's own flagWatchOutsideTouch and FLAG_NOT_FOCUSABLE preserved, alpha restored to 1.0f
        avatar.vis = View.VISIBLE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, avatar, lp);
        assertEquals("Chat head must be touchable again after camera exit", 0, vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE);
        assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
        assertTrue((vm.sentFlags & flagLayoutNoLimits) != 0);
        assertTrue((vm.sentFlags & flagWatchOutsideTouch) != 0);
        assertEquals(1.0f, vm.sentAlpha, 0.001f);
    }

    @Test
    public void preservesDragAndKeyboardFlagsAcrossRepeatedOpenCloseCycles() {
        final int FLAG_LAYOUT_NO_LIMITS = 0x00000200;
        final int FLAG_ALT_FOCUSABLE_IM = 0x00020000;
        FakeOverlayView chat = new FakeOverlayView();
        WindowManager.LayoutParams lp = overlayParams(ChatHeadAction.FLAG_NOT_TOUCH_MODAL | FLAG_LAYOUT_NO_LIMITS, 720, 960);
        chat.setLayoutParams(lp);
        RecordingViewManager vm = new RecordingViewManager();

        // Repeated hide/reopen cycles while drag and IME keyboard flags change mid-lifecycle
        for (int cycle = 0; cycle < 10; cycle++) {
            // Minimize / hide
            chat.vis = View.GONE;
            ChatHeadAction.safeUpdateOverlayLayout(vm, chat, lp);
            assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
            assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
            assertEquals(0.0f, vm.sentAlpha, 0.001f);

            // Simulate Zalo toggling keyboard IME flag while hidden/repositioning
            if ((cycle % 2) == 0) {
                lp.flags |= FLAG_ALT_FOCUSABLE_IM;
            } else {
                lp.flags &= ~FLAG_ALT_FOCUSABLE_IM;
            }

            // Reopen / maximize -> must be touchable & focusable AND keep drag/keyboard bits intact
            chat.vis = View.VISIBLE;
            ChatHeadAction.safeUpdateOverlayLayout(vm, chat, lp);
            assertEquals(0, vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCHABLE);
            assertEquals(0, vm.sentFlags & ChatHeadAction.FLAG_NOT_FOCUSABLE);
            assertTrue((vm.sentFlags & ChatHeadAction.FLAG_NOT_TOUCH_MODAL) != 0);
            assertTrue((vm.sentFlags & FLAG_LAYOUT_NO_LIMITS) != 0);
            assertEquals((cycle % 2) == 0, (vm.sentFlags & FLAG_ALT_FOCUSABLE_IM) != 0);
            assertEquals(720, vm.sentWidth);
            assertEquals(960, vm.sentHeight);
            assertEquals(1.0f, vm.sentAlpha, 0.001f);
        }
    }

    @Test
    public void passthroughBudgetKeepsCombinedOpacityBelowTheSystemMaximum() {
        // Android 12+ combines every passthrough window of one app above a touch as
        // 1 - (1 - a1)(1 - a2)... and drops the touch when that exceeds the maximum (0.8 by default).
        for (int windows = 1; windows <= 5; windows++) {
            float alpha = ChatHeadAction.passthroughAlphaBudget(0.8f, windows);
            double combined = 1.0 - Math.pow(1.0 - alpha, windows);
            assertTrue("combined opacity " + combined + " for " + windows + " windows", combined <= 0.75 + 1e-6);
            assertTrue(alpha > 0.0f);
        }
        // A single bubble window stays clearly visible.
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(0.8f, 1), 0.001f);
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(0.8f, 0), 0.001f);
        // Two stacked windows (the case a per-window 0.8 cap still blocks: 1 - 0.2 * 0.2 = 0.96).
        assertEquals(0.5f, ChatHeadAction.passthroughAlphaBudget(0.8f, 2), 0.001f);
        // Stricter OEM maximum and invalid values.
        assertEquals(0.55f, ChatHeadAction.passthroughAlphaBudget(0.6f, 1), 0.001f);
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(Float.NaN, 1), 0.001f);
        assertEquals(0.75f, ChatHeadAction.passthroughAlphaBudget(1.5f, 1), 0.001f);
    }

    @Test
    public void overlayWindowAlphaOnlyLimitsPassthroughWindowsThatDraw() {
        float budget = ChatHeadAction.passthroughAlphaBudget(0.8f, 2);
        // Touchable windows receive their own touches and keep Zalo's alpha.
        assertEquals(1.0f, ChatHeadAction.resolveOverlayWindowAlpha(37, 1.0f, false, false, budget), 0.001f);
        assertEquals(0.4f, ChatHeadAction.resolveOverlayWindowAlpha(37, 0.4f, false, false, budget), 0.001f);
        // Passthrough window that draws: shares the budget, never exceeds Zalo's own alpha.
        assertEquals(budget, ChatHeadAction.resolveOverlayWindowAlpha(37, 1.0f, true, false, budget), 0.001f);
        assertEquals(0.3f, ChatHeadAction.resolveOverlayWindowAlpha(37, 0.3f, true, false, budget), 0.001f);
        assertEquals(budget, ChatHeadAction.resolveOverlayWindowAlpha(37, Float.NaN, true, false, budget), 0.001f);
        // Passthrough window that draws nothing: alpha 0 never counts as occluding.
        assertEquals(0.0f, ChatHeadAction.resolveOverlayWindowAlpha(37, 1.0f, true, true, budget), 0.001f);
        // Before Android 12 there is no occlusion rule.
        assertEquals(1.0f, ChatHeadAction.resolveOverlayWindowAlpha(30, 1.0f, true, false, budget), 0.001f);
    }

    @Test
    public void miniChatKeyboardHeightReachesTheTopOfTheKeyboard() {
        // 1440x3200 screen, the chat reaches the screen bottom, a 1240 px keyboard from the screen
        // bottom. Zalo took the 160 px navigation bar out of its height; the composer must sit on the
        // keyboard, 1240 px above the chat's bottom.
        assertEquals(1240, ChatHeadAction.keyboardHeightFromGeometry(1080, 3200, 1960, 3200));
        // Zalo's height already right: unchanged.
        assertEquals(1240, ChatHeadAction.keyboardHeightFromGeometry(1240, 3200, 1960, 3200));
        // Zalo found no keyboard but one is up: the composer still goes above it.
        assertEquals(1240, ChatHeadAction.keyboardHeightFromGeometry(0, 3200, 1960, 3200));
        // A chat that ends above the screen bottom measures from its own bottom.
        assertEquals(1000, ChatHeadAction.keyboardHeightFromGeometry(1080, 2960, 1960, 3200));
    }

    @Test
    public void miniChatKeyboardHeightKeepsZalosWithoutAKeyboard() {
        // Keyboard closed: below the visible frame is only the navigation bar.
        assertEquals(0, ChatHeadAction.keyboardHeightFromGeometry(0, 3200, 3040, 3200));
        assertEquals(0, ChatHeadAction.keyboardHeightFromGeometry(0, 3200, 3200, 3200));
        // Chat not laid out yet, or not inside the window.
        assertEquals(1080, ChatHeadAction.keyboardHeightFromGeometry(1080, Integer.MIN_VALUE, 1960, 3200));
        // More than Zalo accepts as a keyboard, or a window with no height.
        assertEquals(1080, ChatHeadAction.keyboardHeightFromGeometry(1080, 3200, 200, 3200));
        assertEquals(1080, ChatHeadAction.keyboardHeightFromGeometry(1080, 3200, 1960, 0));
    }

    @Test
    public void miniChatRelaysOutOnlyWhenTheKeyboardChanges() {
        ChatHeadAction.OverlayWindow window = new ChatHeadAction.OverlayWindow(null, 1.0f, 1.0f);
        // The first frame is laid out by Zalo itself.
        assertFalse(ChatHeadAction.keyboardChanged(window, 0, 3200));
        assertFalse(ChatHeadAction.keyboardChanged(window, 0, 3200));
        // The keyboard opens: the inset and the visible frame change, together or one frame apart.
        assertTrue(ChatHeadAction.keyboardChanged(window, 1283, 3200));
        assertTrue(ChatHeadAction.keyboardChanged(window, 1283, 1917));
        assertFalse(ChatHeadAction.keyboardChanged(window, 1283, 1917));
        // It closes.
        assertTrue(ChatHeadAction.keyboardChanged(window, 0, 3200));
        assertFalse(ChatHeadAction.keyboardChanged(window, 0, 3200));
    }

    @Test
    public void requestedAlphaIsClampedToValidRange() {
        assertEquals(1.0f, ChatHeadAction.sanitizeRequestedAlpha(Float.NaN), 0.0f);
        assertEquals(1.0f, ChatHeadAction.sanitizeRequestedAlpha(3.0f), 0.0f);
        assertEquals(0.0f, ChatHeadAction.sanitizeRequestedAlpha(-1.0f), 0.0f);
        assertEquals(0.6f, ChatHeadAction.sanitizeRequestedAlpha(0.6f), 0.0f);
    }

    @Test
    public void dimBehindIsNeverSentForHiddenOrPassthroughWindows() {
        int hiddenDim = ChatHeadAction.computeSafeOverlayFlags(
            ChatHeadAction.FLAG_DIM_BEHIND | ChatHeadAction.FLAG_NOT_TOUCH_MODAL, 720, 960, false);
        assertEquals(0, hiddenDim & ChatHeadAction.FLAG_DIM_BEHIND);
        assertTrue((hiddenDim & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);

        int passthroughDim = ChatHeadAction.computeSafeOverlayFlags(
            ChatHeadAction.FLAG_NOT_TOUCHABLE | ChatHeadAction.FLAG_DIM_BEHIND, 720, 960, true);
        assertEquals(0, passthroughDim & ChatHeadAction.FLAG_DIM_BEHIND);
        assertTrue((passthroughDim & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);

        // Through the WindowManager hook: a hidden window is sent without FLAG_DIM_BEHIND while Zalo's
        // params keep it, so the window dims again once it is shown.
        FakeOverlayView chat = new FakeOverlayView();
        WindowManager.LayoutParams lp = overlayParams(
            ChatHeadAction.FLAG_DIM_BEHIND | ChatHeadAction.FLAG_NOT_TOUCH_MODAL, 720, 960);
        chat.setLayoutParams(lp);
        RecordingViewManager vm = new RecordingViewManager();
        chat.vis = View.GONE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, chat, lp);
        assertEquals(0, vm.sentFlags & ChatHeadAction.FLAG_DIM_BEHIND);
        assertTrue((lp.flags & ChatHeadAction.FLAG_DIM_BEHIND) != 0);
        chat.vis = View.VISIBLE;
        ChatHeadAction.safeUpdateOverlayLayout(vm, chat, lp);
        assertTrue("FLAG_DIM_BEHIND must restore cleanly on visible touchable window",
            (vm.sentFlags & ChatHeadAction.FLAG_DIM_BEHIND) != 0);
    }

    @Test
    public void legacyMiniChatToggleRestoresNativeAndroidBubblesWhenDisabledOrPaused() {
        assertTrue(ChatHeadAction.DEFAULT_USE_LEGACY_MINI_CHAT);
        assertTrue(ChatHeadAction.resolveLegacyChatHeadsMode(true, false));
        assertFalse("Turning off legacy Mini Chat must keep native Android Bubbles (#77)",
            ChatHeadAction.resolveLegacyChatHeadsMode(false, false));
        assertFalse("Global Master Pause must bypass legacy Mini Chat override (#77)",
            ChatHeadAction.resolveLegacyChatHeadsMode(true, true));
        assertTrue("USE_LEGACY_MINI_CHAT must be portable in SettingsBackup",
            app.zaxor.extension.zalo.settings.SettingsBackup.isBackupableKey(
                app.zaxor.extension.zalo.settings.ZaxorPrefs.USE_LEGACY_MINI_CHAT));
    }

    @Test
    public void autoExpandIncomingBubbleRespectsSdkPermissionsAndPrivacy() {
        assertFalse(ChatHeadAction.DEFAULT_AUTO_EXPAND_INCOMING_BUBBLES);
        assertTrue(ChatHeadAction.shouldAutoExpandIncomingBubble(
            36, true, false, true, true, true, false, false));
        assertFalse("API 29 must not auto-expand",
            ChatHeadAction.shouldAutoExpandIncomingBubble(29, true, false, true, true, true, false, false));
        assertFalse("Disabled pref must not auto-expand",
            ChatHeadAction.shouldAutoExpandIncomingBubble(36, false, false, true, true, true, false, false));
        assertFalse("Master pause must bypass auto-expand",
            ChatHeadAction.shouldAutoExpandIncomingBubble(36, true, true, true, true, true, false, false));
        assertFalse("OS notifications disabled must be respected",
            ChatHeadAction.shouldAutoExpandIncomingBubble(36, true, false, false, true, true, false, false));
        assertFalse("OS bubbles disabled must be respected",
            ChatHeadAction.shouldAutoExpandIncomingBubble(36, true, false, true, false, true, false, false));
        assertFalse("Notification without BubbleMetadata must stay untouched",
            ChatHeadAction.shouldAutoExpandIncomingBubble(36, true, false, true, true, false, false, false));
        assertFalse("Exempt call/ongoing notifications must not auto-expand",
            ChatHeadAction.shouldAutoExpandIncomingBubble(36, true, false, true, true, true, true, false));
        assertFalse("Stealth/locked chats must never auto-expand bubbles",
            ChatHeadAction.shouldAutoExpandIncomingBubble(36, true, false, true, true, true, false, true));
        assertTrue("AUTO_EXPAND_INCOMING_BUBBLES must be portable in SettingsBackup",
            app.zaxor.extension.zalo.settings.SettingsBackup.isBackupableKey(
                app.zaxor.extension.zalo.settings.ZaxorPrefs.AUTO_EXPAND_INCOMING_BUBBLES));
    }
}
