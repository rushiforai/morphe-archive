package dev.jason.gboardpatches.extension.keyeffects;

import android.app.Dialog;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.ActionMode;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputConnection;
import android.widget.ImageView;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassRuntime;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassKeyDrawable;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Observes IME window touch-down events strictly AFTER Gboard handles them, driving Keys Cafe-style
 * 2-layer visual effects with true Keys Cafe Z-order (including the suggestion strip underlay):
 *  - Layer 1 (Keyboard): GboardKeyEffectsBackgroundDrawable attached to SoftKeyboardView / header
 *    background so all 8 Keyboard effects render UNDERNEATH the keys and predicted words.
 *  - Layer 2 (Key Color): GboardKeyCapEffectDrawable attached to the pressed SoftKeyView's
 *    background so all 6 Key Color effects render ON the keycap UNDER the crisp key label.
 *  - Standalone Custom Key Sounds (key / backspace / function).
 */
public final class GboardKeyEffectsRuntime {
    private static volatile WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static volatile WeakReference<ViewGroup> hostRef = new WeakReference<>(null);
    private static int keyColorStep = 0;

    // Issue #81: repeated sound + haptic while holding Delete, synced with actual text deletion
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final long DELETE_REPEAT_INITIAL_DELAY_MS = 320L;
    private static final long DELETE_REPEAT_POLL_MS = 35L;
    private static final long DELETE_REPEAT_MIN_PULSE_MS = 45L;
    private static volatile boolean deleteHoldActive = false;
    private static volatile WeakReference<View> deleteHoldKeyRef = new WeakReference<>(null);
    private static volatile String deleteLastBeforeText = null;
    private static volatile long deleteLastPulseMs = 0L;
    private static final Runnable DELETE_REPEAT_POLL_RUNNABLE = GboardKeyEffectsRuntime::pollDeleteRepeat;

    private GboardKeyEffectsRuntime() {
    }

    public static void onInputSessionStarted(Object inputMethodService) {
        if (!(inputMethodService instanceof InputMethodService ims)) {
            return;
        }
        serviceRef = new WeakReference<>(ims);
        installWindowCallbackIfNeeded(ims);
    }

    private static void installWindowCallbackIfNeeded(InputMethodService ims) {
        try {
            Dialog dialog = ims.getWindow();
            if (dialog == null) return;
            Window window = dialog.getWindow();
            if (window == null) return;
            Window.Callback existing = window.getCallback();
            if (existing == null || existing instanceof ObservingWindowCallback) return;
            window.setCallback(new ObservingWindowCallback(existing, ims));
        } catch (Throwable ignored) {
        }
    }

    private static void onTouchDown(InputMethodService ims, MotionEvent event) {
        if (ims == null || event == null) return;
        try {
            boolean effectsOn = GboardKeyEffectsSettings.isEffectsMasterEnabled(ims);
            boolean soundOn = GboardKeyEffectsSettings.isCustomSoundEnabled(ims);
            if (!effectsOn && !soundOn) {
                return;
            }
            int bgMode = effectsOn ? GboardKeyEffectsSettings.getEffectMode(ims)
                    : GboardKeyEffectsSettings.EFFECT_OFF;
            int keyColorMode = effectsOn ? GboardKeyEffectsSettings.getKeyColorMode(ims)
                    : GboardKeyEffectsSettings.KEY_COLOR_OFF;

            ViewGroup host = resolveKeyboardHost(ims);
            if (host == null || !host.isShown()) {
                return;
            }
            int[] hostLoc = new int[2];
            host.getLocationOnScreen(hostLoc);
            float rawX = event.getRawX();
            float rawY = event.getRawY();
            if (rawX < hostLoc[0] || rawY < hostLoc[1]
                    || rawX > hostLoc[0] + host.getWidth()
                    || rawY > hostLoc[1] + host.getHeight()) {
                return;
            }

            View hitKey = findKeyViewAt(host, rawX, rawY);
            boolean actionableKey = isActionableKey(hitKey);
            int role = actionableKey ? classifySoundRole(hitKey, host) : GboardKeySoundsEngine.ROLE_KEY;

            // 1. Standalone Custom Key Sound (key / backspace / function) — only on real keys (issue #80)
            if (soundOn && actionableKey) {
                GboardKeySoundsEngine.play(ims, role);
            }

            // Issue #81: start delete-hold feedback watcher if user pressed Delete/Backspace
            if (actionableKey && role == GboardKeySoundsEngine.ROLE_BACK) {
                startDeleteHold(ims, hitKey);
            } else {
                stopDeleteHold();
            }

            if (!effectsOn) {
                return;
            }

            int palette = GboardKeyEffectsSettings.getEffectPalette(ims);
            int intensity = GboardKeyEffectsSettings.getEffectIntensity(ims);

            // 2. Layer 1: Keyboard Underlay Effect (drawn UNDERNEATH all keys & suggestion strip)
            if (bgMode != GboardKeyEffectsSettings.EFFECT_OFF) {
                View bgTarget = resolveKeyboardGridContainer(hitKey, host);
                if (bgTarget != null && bgTarget.getWidth() > 0 && bgTarget.getHeight() > 0) {
                    GboardKeyEffectsBackgroundDrawable bgDrawable = ensureBackgroundDrawable(bgTarget);
                    if (bgDrawable != null) {
                        int[] bgLoc = new int[2];
                        bgTarget.getLocationOnScreen(bgLoc);
                        float lx = rawX - bgLoc[0];
                        float ly = rawY - bgLoc[1];
                        if (hitKey != null) {
                            int[] kLoc = new int[2];
                            hitKey.getLocationOnScreen(kLoc);
                            lx = (kLoc[0] - bgLoc[0]) + GboardKeyCapEffectDrawable.resolveVisualCenterX(hitKey);
                            ly = (kLoc[1] - bgLoc[1]) + hitKey.getHeight() * 0.5f;
                        }
                        bgDrawable.spawn(lx, ly, bgMode, palette, intensity);
                    }
                }
            }

            // 3. Layer 2: Key Color Effect (drawn ON the keycap, UNDER the crisp letter)
            if (keyColorMode != GboardKeyEffectsSettings.KEY_COLOR_OFF && hitKey != null) {
                KeyCapTarget target = resolveKeycapTarget(hitKey);
                if (target != null && target.view != null) {
                    int step = keyColorStep++;
                    int keyPalette = GboardKeyEffectsSettings.getKeyColorPalette(ims);
                    int c1 = GboardKeyEffectsBackgroundDrawable.pickColor(ims, keyPalette, step, true);
                    int c2 = GboardKeyEffectsBackgroundDrawable.pickColor(ims, keyPalette, step + 1, true);
                    Drawable existingBg = target.view.getBackground();
                    if (existingBg instanceof GboardLiquidGlassKeyDrawable glassDrawable) {
                        glassDrawable.triggerKeyColorEffect(keyColorMode, c1, c2, intensity);
                    } else {
                        GboardKeyCapEffectDrawable capDrawable =
                                ensureKeyCapDrawable(target.view, target.isInnerChild);
                        capDrawable.trigger(keyColorMode, c1, c2, intensity);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static View resolveKeyboardGridContainer(View hitKey, ViewGroup host) {
        if (hitKey != null) {
            ViewParent p = hitKey.getParent();
            View best = null;
            int depth = 0;
            while (p instanceof View v && depth < 10) {
                String cls = v.getClass().getSimpleName();
                if (cls != null && (cls.contains("SoftKeyboardView")
                        || cls.contains("KeyboardView")
                        || cls.contains("KeyboardHolder"))) {
                    best = v;
                    if (cls.contains("SoftKeyboardView")) {
                        return v;
                    }
                }
                if (v == host) {
                    break;
                }
                p = v.getParent();
                depth++;
            }
            if (best != null) {
                return best;
            }
            if (hitKey.getParent() instanceof View parentView) {
                return parentView;
            }
        }
        View bodyFallback = findVisibleSoftKeyboardView(host);
        return bodyFallback != null ? bodyFallback : host;
    }

    private static View findVisibleSoftKeyboardView(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return null;
        String cls = view.getClass().getSimpleName();
        if (cls != null && cls.contains("SoftKeyboardView")
                && view.getWidth() > 0 && view.getHeight() > 0) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View match = findVisibleSoftKeyboardView(group.getChildAt(i));
                if (match != null) return match;
            }
        }
        return null;
    }

    private static boolean isFrostedGlassRoot(View target, Drawable existing) {
        if (existing != null && existing.getClass().getName().contains("FrostedGlass")) {
            return true;
        }
        Object tag = target.getTag();
        return tag instanceof String s
                && (".keyboard-base-area.keyboard-outline".equals(s) || ".keyboard-base-area".equals(s));
    }

    private static GboardKeyEffectsBackgroundDrawable ensureBackgroundDrawable(View target) {
        Drawable existing = target.getBackground();
        if (existing instanceof GboardKeyEffectsBackgroundDrawable bg) {
            return bg;
        }
        if (isFrostedGlassRoot(target, existing)) {
            return null;
        }
        GboardKeyEffectsBackgroundDrawable wrapped =
                new GboardKeyEffectsBackgroundDrawable(existing, target);
        target.setBackground(wrapped);
        return wrapped;
    }

    private static KeyCapTarget resolveKeycapTarget(View softKeyView) {
        if (softKeyView == null) return null;
        if (softKeyView instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE
                        && !(child instanceof TextView)
                        && !(child instanceof ImageView)
                        && child.getBackground() != null
                        && child.getWidth() > 0 && child.getHeight() > 0) {
                    return new KeyCapTarget(child, true);
                }
            }
        }
        return new KeyCapTarget(softKeyView, false);
    }

    private static GboardKeyCapEffectDrawable ensureKeyCapDrawable(View target, boolean isInnerChild) {
        Drawable existing = target.getBackground();
        if (existing instanceof GboardKeyCapEffectDrawable cap) {
            return cap;
        }
        GboardKeyCapEffectDrawable wrapped =
                new GboardKeyCapEffectDrawable(existing, target, isInnerChild);
        target.setBackground(wrapped);
        return wrapped;
    }

    private static boolean isActionableKey(View hitKey) {
        if (hitKey == null || hitKey.getVisibility() != View.VISIBLE) {
            return false;
        }
        CharSequence desc = hitKey.getContentDescription();
        if (desc != null && desc.length() > 0) {
            return true;
        }
        if (hitKey instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child.getVisibility() != View.VISIBLE) continue;
                if (child instanceof TextView tv && tv.getText() != null && tv.getText().length() > 0) {
                    return true;
                }
                if (child instanceof ImageView iv && iv.getDrawable() != null) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void startDeleteHold(InputMethodService ims, View deleteKey) {
        stopDeleteHold();
        if (ims == null || deleteKey == null) return;
        deleteHoldActive = true;
        deleteHoldKeyRef = new WeakReference<>(deleteKey);
        deleteLastBeforeText = readBeforeCursor(ims);
        deleteLastPulseMs = SystemClock.uptimeMillis();
        MAIN_HANDLER.postDelayed(DELETE_REPEAT_POLL_RUNNABLE, DELETE_REPEAT_INITIAL_DELAY_MS);
    }

    private static void stopDeleteHold() {
        deleteHoldActive = false;
        deleteHoldKeyRef = new WeakReference<>(null);
        deleteLastBeforeText = null;
        MAIN_HANDLER.removeCallbacks(DELETE_REPEAT_POLL_RUNNABLE);
    }

    private static void pollDeleteRepeat() {
        if (!deleteHoldActive) return;
        InputMethodService ims = serviceRef.get();
        View deleteKey = deleteHoldKeyRef.get();
        if (ims == null || deleteKey == null || !deleteKey.isAttachedToWindow()) {
            stopDeleteHold();
            return;
        }
        String currentBefore = readBeforeCursor(ims);
        if (currentBefore == null || currentBefore.isEmpty()) {
            // Text field is now empty — stop pulsing
            stopDeleteHold();
            return;
        }
        String prevBefore = deleteLastBeforeText;
        long now = SystemClock.uptimeMillis();
        if (prevBefore != null && !currentBefore.equals(prevBefore)
                && (now - deleteLastPulseMs) >= DELETE_REPEAT_MIN_PULSE_MS) {
            deleteLastBeforeText = currentBefore;
            deleteLastPulseMs = now;
            if (GboardKeyEffectsSettings.isCustomSoundEnabled(ims)) {
                GboardKeySoundsEngine.play(ims, GboardKeySoundsEngine.ROLE_BACK);
            }
            try {
                deleteKey.performHapticFeedback(
                        HapticFeedbackConstants.KEYBOARD_TAP,
                        HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
            } catch (Throwable ignored) {
            }
        } else if (prevBefore == null) {
            deleteLastBeforeText = currentBefore;
        }
        if (deleteHoldActive) {
            MAIN_HANDLER.postDelayed(DELETE_REPEAT_POLL_RUNNABLE, DELETE_REPEAT_POLL_MS);
        }
    }

    private static String readBeforeCursor(InputMethodService ims) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) return null;
            CharSequence seq = ic.getTextBeforeCursor(48, 0);
            return seq == null ? "" : seq.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int classifySoundRole(View hitKey, ViewGroup host) {
        if (hitKey != null) {
            CharSequence desc = hitKey.getContentDescription();
            if (desc != null) {
                String lower = desc.toString().toLowerCase(Locale.ROOT);
                if (lower.contains("delete") || lower.contains("backspace")
                        || lower.contains("удалить") || lower.contains("стереть")) {
                    return GboardKeySoundsEngine.ROLE_BACK;
                }
                if (lower.contains("space") || lower.contains("пробел")
                        || lower.contains("enter") || lower.contains("ввод")
                        || lower.contains("search") || lower.contains("поиск")
                        || lower.contains("shift") || lower.contains("caps")
                        || lower.contains("symbol") || lower.contains("emoji")
                        || lower.contains("send") || lower.contains("отправить")) {
                    return GboardKeySoundsEngine.ROLE_FUNCTION;
                }
            }
            if (host != null && hitKey.getWidth() > host.getWidth() * 0.25f) {
                return GboardKeySoundsEngine.ROLE_FUNCTION;
            }
        }
        return GboardKeySoundsEngine.ROLE_KEY;
    }

    private static View findKeyViewAt(View root, float rawX, float rawY) {
        if (root == null || root.getVisibility() != View.VISIBLE) return null;
        int[] loc = new int[2];
        root.getLocationOnScreen(loc);
        int w = root.getWidth();
        int h = root.getHeight();
        if (w <= 0 || h <= 0
                || rawX < loc[0] || rawX > loc[0] + w
                || rawY < loc[1] || rawY > loc[1] + h) {
            return null;
        }
        String clsName = root.getClass().getSimpleName();
        if (clsName != null && clsName.contains("SoftKeyView")) {
            return root;
        }
        if (root instanceof ViewGroup group) {
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View match = findKeyViewAt(group.getChildAt(i), rawX, rawY);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static ViewGroup resolveKeyboardHost(InputMethodService ims) {
        ViewGroup cached = hostRef.get();
        if (cached != null && cached.isAttachedToWindow() && cached.getWidth() > 0) {
            return cached;
        }
        Dialog dialog = ims.getWindow();
        if (dialog == null || dialog.getWindow() == null) return null;
        View decor = dialog.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup root)) return null;
        ViewGroup found = findKeyboardBaseArea(root);
        if (found != null) hostRef = new WeakReference<>(found);
        return found;
    }

    private static ViewGroup findKeyboardBaseArea(View view) {
        if (view == null) return null;
        Object tag = view.getTag();
        if (view instanceof ViewGroup vg && tag instanceof String s
                && s.contains("keyboard-base-area")) {
            return vg;
        }
        int id = view.getId();
        if (view instanceof ViewGroup vg && id != View.NO_ID && id != 0) {
            try {
                String name = view.getResources().getResourceEntryName(id);
                if ("keyboard_holder".equals(name) || "input_area".equals(name)) {
                    return vg;
                }
            } catch (Throwable ignored) {
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                ViewGroup match = findKeyboardBaseArea(group.getChildAt(i));
                if (match != null) return match;
            }
        }
        return null;
    }

    private static final class KeyCapTarget {
        final View view;
        final boolean isInnerChild;

        KeyCapTarget(View view, boolean isInnerChild) {
            this.view = view;
            this.isInnerChild = isInnerChild;
        }
    }

    private static final class ObservingWindowCallback implements Window.Callback {
        private final Window.Callback delegate;
        private final WeakReference<InputMethodService> imsRef;

        ObservingWindowCallback(Window.Callback delegate, InputMethodService ims) {
            this.delegate = delegate;
            this.imsRef = new WeakReference<>(ims);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            int action = event != null ? event.getActionMasked() : -1;
            boolean isDown = action == MotionEvent.ACTION_DOWN
                    || action == MotionEvent.ACTION_POINTER_DOWN;
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                stopDeleteHold();
            }
            if (action == MotionEvent.ACTION_DOWN) {
                InputMethodService ims = imsRef.get();
                if (ims != null) {
                    try {
                        dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime
                                .refreshLocalizedLabelsIfNeeded(ims);
                    } catch (Throwable ignored) {
                    }
                }
            }
            boolean handled = delegate.dispatchTouchEvent(event);
            if (event != null) {
                GboardLiquidGlassRuntime.onWindowTouch(imsRef.get(), event);
            }
            if (isDown) {
                InputMethodService ims = imsRef.get();
                onTouchDown(ims, event);
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    try {
                        dev.jason.gboardpatches.extension.typingstats.GboardTypingStatsRuntime
                                .onTouchDown(ims, event);
                    } catch (Throwable ignored) {
                    }
                }
            }
            return handled;
        }

        @Override public boolean dispatchKeyEvent(KeyEvent event) { return delegate.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }
    }
}
