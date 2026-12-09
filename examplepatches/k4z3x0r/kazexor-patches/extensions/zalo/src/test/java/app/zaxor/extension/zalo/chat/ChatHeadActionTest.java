package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
    public void hideThenShowRestoresTouchableFlagsAndDimensionsCleanly() {
        Object viewToken = new Object();
        int[] fwh = { ChatHeadAction.FLAG_NOT_TOUCH_MODAL, 720, 960 };
        float[] alpha = { 1.0f };

        // 1) Hide active touchable Mini Chat overlay -> becomes NOT_TOUCHABLE | NOT_FOCUSABLE, alpha 0.0f
        ChatHeadAction.applyOverlaySanitization(viewToken, 35, 0.8f, false, false, fwh, alpha);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
        assertEquals(0.0f, alpha[0], 0.001f);
        assertEquals(720, fwh[1]);
        assertEquals(960, fwh[2]);

        // 2) Repeated hide does NOT overwrite saved pre-hidden flags
        ChatHeadAction.applyOverlaySanitization(viewToken, 35, 0.8f, false, false, fwh, alpha);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);

        // 3) Show again -> restores original touchable + focusable + NOT_TOUCH_MODAL flags, dimensions, and 1.0f alpha
        ChatHeadAction.applyOverlaySanitization(viewToken, 35, 0.8f, true, false, fwh, alpha);
        assertEquals(0, fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE);
        assertEquals(0, fwh[0] & ChatHeadAction.FLAG_NOT_FOCUSABLE);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCH_MODAL) != 0);
        assertEquals(720, fwh[1]);
        assertEquals(960, fwh[2]);
        assertEquals(1.0f, alpha[0], 0.001f);

        // 4) Plain View touch-proxy collapses to 0x0 while hidden/not-touchable and restores on show
        Object proxyToken = new Object();
        int[] pfwh = { 0, 1080, 2400 };
        float[] palpha = { 1.0f };
        ChatHeadAction.applyOverlaySanitization(proxyToken, 35, 0.8f, false, true, pfwh, palpha);
        assertEquals(0, pfwh[1]);
        assertEquals(0, pfwh[2]);
        ChatHeadAction.applyOverlaySanitization(proxyToken, 35, 0.8f, true, true, pfwh, palpha);
        assertEquals(1080, pfwh[1]);
        assertEquals(2400, pfwh[2]);
        assertEquals(0, pfwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE);
        assertEquals(1.0f, palpha[0], 0.001f);
    }

    private static final class FakeOverlayView extends View {
        final Map<Integer, Object> tags = new HashMap<>();
        final List<OnAttachStateChangeListener> attachListeners = new ArrayList<>();
        int vis = View.VISIBLE;
        ViewGroup.LayoutParams lp;

        FakeOverlayView() {
            super(null);
        }

        @Override public Object getTag(int key) { return tags.get(key); }
        @Override public void setTag(int key, Object tag) {
            if (tag == null) tags.remove(key); else tags.put(key, tag);
        }
        @Override public void addOnAttachStateChangeListener(OnAttachStateChangeListener l) {
            attachListeners.add(l);
        }
        @Override public int getVisibility() { return vis; }
        @Override public ViewGroup.LayoutParams getLayoutParams() { return lp; }
        @Override public void setLayoutParams(ViewGroup.LayoutParams params) { this.lp = params; }
    }

    @Test
    public void visiblePlainViewTouchProxySavesAndRestoresOriginalDimensionsViaTagAndDetach() {
        FakeOverlayView proxyView = new FakeOverlayView();
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.width = 720;
        lp.height = 1280;
        proxyView.setLayoutParams(lp);

        int[] fwh = { ChatHeadAction.FLAG_NOT_TOUCHABLE, 720, 1280 };
        float[] alpha = { 1.0f };

        // 1) Visible plain-View passthrough touch proxy zeros width/height AFTER saving in TAG_SAVED_PROXY_SIZE
        ChatHeadAction.applyOverlaySanitization(proxyView, 35, 0.8f, true, true, fwh, alpha);
        assertEquals(0, fwh[1]);
        assertEquals(0, fwh[2]);
        assertEquals(0.0f, alpha[0], 0.001f);
        Object savedTag = proxyView.getTag(ChatHeadAction.TAG_SAVED_PROXY_SIZE);
        assertNotNull("Original proxy size must be persisted in TAG_SAVED_PROXY_SIZE", savedTag);
        assertEquals(720, ((int[]) savedTag)[0]);
        assertEquals(1280, ((int[]) savedTag)[1]);

        // 2) Repeated pass while still visible+not-touchable preserves saved size and keeps 0x0
        ChatHeadAction.applyOverlaySanitization(proxyView, 35, 0.8f, true, true, fwh, alpha);
        assertEquals(0, fwh[1]);
        assertEquals(0, fwh[2]);

        // 3) Becoming touchable again while visible restores original 720x1280 and clears tag
        fwh[0] = 0;
        ChatHeadAction.applyOverlaySanitization(proxyView, 35, 0.8f, true, true, fwh, alpha);
        assertEquals(720, fwh[1]);
        assertEquals(1280, fwh[2]);
        assertEquals(1.0f, alpha[0], 0.001f);
        assertNull(proxyView.getTag(ChatHeadAction.TAG_SAVED_PROXY_SIZE));

        // 4) Detach/restore while zeroed restores original lp width/height from TAG_SAVED_PROXY_SIZE
        int[] fwh2 = { ChatHeadAction.FLAG_NOT_TOUCHABLE, 720, 1280 };
        ChatHeadAction.applyOverlaySanitization(proxyView, 35, 0.8f, true, true, fwh2, alpha);
        lp.width = fwh2[1];
        lp.height = fwh2[2];
        assertEquals(0, lp.width);
        assertEquals(0, lp.height);
        ChatHeadAction.clearSavedOverlayState(proxyView);
        assertEquals(720, lp.width);
        assertEquals(1280, lp.height);
        assertNull(proxyView.getTag(ChatHeadAction.TAG_SAVED_PROXY_SIZE));
    }

    @Test
    public void safeUpdateOverlayLayoutAttachesDetachCleanupAndGravityClampingRespectsAnchors() {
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

        // safeUpdateOverlayLayout registers detach cleanup listener once and clears saved state on detach
        FakeOverlayView view = new FakeOverlayView();
        view.vis = View.GONE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.type = ChatHeadAction.TYPE_APPLICATION_OVERLAY;
        lp.width = 640;
        lp.height = 800;
        view.setLayoutParams(lp);

        ViewManager fakeVm = new ViewManager() {
            @Override public void addView(View v, ViewGroup.LayoutParams p) { }
            @Override public void updateViewLayout(View v, ViewGroup.LayoutParams p) { }
            @Override public void removeView(View v) { }
        };

        ChatHeadAction.safeUpdateOverlayLayout(fakeVm, view, lp);
        assertEquals(1, view.attachListeners.size());
        assertTrue(ChatHeadAction.hasSavedOverlayStateForTest(view));

        ChatHeadAction.safeUpdateOverlayLayout(fakeVm, view, lp);
        assertEquals("Detach listener must be registered at most once", 1, view.attachListeners.size());

        view.attachListeners.get(0).onViewDetachedFromWindow(view);
        assertFalse(ChatHeadAction.hasSavedOverlayStateForTest(view));
    }

    @Test
    public void hideThenMutatedFlagThenShowNeverLeavesChatHeadFrozenUntouchable() {
        // Issue #30 regression: when Zalo opens Camera from Chat Head and collapses/restores
        // the floating avatar, Zalo may flip an unrelated WindowManager flag bit (e.g.
        // FLAG_WATCH_OUTSIDE_TOUCH = 0x40000) while hidden. Previously origFlags != appliedHiddenFlags
        // caused our injected FLAG_NOT_TOUCHABLE to remain stranded forever until force-stop.
        Object avatarToken = new Object();
        final int flagLayoutNoLimits = 0x00000200;
        final int flagWatchOutsideTouch = 0x00040000;
        int[] fwh = { ChatHeadAction.FLAG_NOT_FOCUSABLE | flagLayoutNoLimits, 160, 160 };
        float[] alpha = { 1.0f };

        // 1) Hide chat head avatar when Camera launches -> ChatHeadAction injects FLAG_NOT_TOUCHABLE
        ChatHeadAction.applyOverlaySanitization(avatarToken, 36, 0.8f, false, false, fwh, alpha);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
        assertEquals(0.0f, alpha[0], 0.001f);

        // 2) Zalo flips an unrelated flag bit on its persistent LayoutParams before re-showing
        fwh[0] |= flagWatchOutsideTouch;

        // 3) Exit Camera -> chat head becomes visible again: FLAG_NOT_TOUCHABLE must be cleared,
        // Zalo's own flagWatchOutsideTouch and FLAG_NOT_FOCUSABLE preserved, alpha restored to 1.0f
        ChatHeadAction.applyOverlaySanitization(avatarToken, 36, 0.8f, true, false, fwh, alpha);
        assertEquals("Chat head must be touchable again after camera exit", 0, fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE);
        assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
        assertTrue((fwh[0] & flagLayoutNoLimits) != 0);
        assertTrue((fwh[0] & flagWatchOutsideTouch) != 0);
        assertEquals(1.0f, alpha[0], 0.001f);
    }

    @Test
    public void preservesDragAndKeyboardFlagsAcrossRepeatedOpenCloseAndVisibleTouchProxyCycles() {
        final int FLAG_LAYOUT_NO_LIMITS = 0x00000200;
        final int FLAG_ALT_FOCUSABLE_IM = 0x00020000;
        Object chatToken = new Object();
        int[] fwh = { ChatHeadAction.FLAG_NOT_TOUCH_MODAL | FLAG_LAYOUT_NO_LIMITS, 720, 960 };
        float[] alpha = { 1.0f };

        // Repeated hide/reopen cycles while drag and IME keyboard flags change mid-lifecycle
        for (int cycle = 0; cycle < 10; cycle++) {
            // Minimize / hide
            ChatHeadAction.applyOverlaySanitization(chatToken, 35, 0.8f, false, false, fwh, alpha);
            assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE) != 0);
            assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_FOCUSABLE) != 0);
            assertEquals(0.0f, alpha[0], 0.001f);

            // Simulate Zalo toggling keyboard IME flag while hidden/repositioning
            if ((cycle % 2) == 0) {
                fwh[0] |= FLAG_ALT_FOCUSABLE_IM;
            } else {
                fwh[0] &= ~FLAG_ALT_FOCUSABLE_IM;
            }

            // Reopen / maximize -> must restore touchable & focusable AND keep drag/keyboard bits intact
            ChatHeadAction.applyOverlaySanitization(chatToken, 35, 0.8f, true, false, fwh, alpha);
            assertEquals(0, fwh[0] & ChatHeadAction.FLAG_NOT_TOUCHABLE);
            assertEquals(0, fwh[0] & ChatHeadAction.FLAG_NOT_FOCUSABLE);
            assertTrue((fwh[0] & ChatHeadAction.FLAG_NOT_TOUCH_MODAL) != 0);
            assertTrue((fwh[0] & FLAG_LAYOUT_NO_LIMITS) != 0);
            assertEquals((cycle % 2) == 0, (fwh[0] & FLAG_ALT_FOCUSABLE_IM) != 0);
            assertEquals(720, fwh[1]);
            assertEquals(960, fwh[2]);
            assertEquals(1.0f, alpha[0], 0.001f);
        }

        // Closing removes saved state so stale overlays never leak
        ChatHeadAction.applyOverlaySanitization(chatToken, 35, 0.8f, false, false, fwh, alpha);
        ChatHeadAction.clearSavedOverlayState(chatToken);

        // Visible plain-View touch proxy collapses to 0x0 while NOT_TOUCHABLE and restores dimensions when touchable again
        Object visibleProxy = new Object();
        int[] vfwh = { ChatHeadAction.FLAG_NOT_TOUCHABLE, 1080, 2400 };
        float[] valpha = { 1.0f };
        ChatHeadAction.applyOverlaySanitization(visibleProxy, 35, 0.8f, true, true, vfwh, valpha);
        assertEquals(0, vfwh[1]);
        assertEquals(0, vfwh[2]);
        assertEquals(0.0f, valpha[0], 0.001f);

        vfwh[0] &= ~ChatHeadAction.FLAG_NOT_TOUCHABLE;
        ChatHeadAction.applyOverlaySanitization(visibleProxy, 35, 0.8f, true, true, vfwh, valpha);
        assertEquals(1080, vfwh[1]);
        assertEquals(2400, vfwh[2]);
        assertEquals(1.0f, valpha[0], 0.001f);
    }
}
