package dev.jason.gboardpatches.extension.keyeffects;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import dev.jason.gboardpatches.extension.keypresshaptics.GboardSamsungHapticsEngine;
import android.view.inputmethod.InputConnection;
import android.view.ActionMode;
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
import android.widget.ImageView;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassRuntime;
import dev.jason.gboardpatches.extension.liquidglass.GboardLiquidGlassKeyDrawable;
import dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarKeyHitTester;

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

    // Issue #81: synchronized repeated sound/haptic feedback while holding Delete/Backspace
    private static final long DELETE_HOLD_INITIAL_DELAY_MS = 320L;
    private static final long DELETE_HOLD_POLL_INTERVAL_MS = 40L;
    private static final long DELETE_HOLD_MIN_PULSE_MS = 55L;
    private static final int DELETE_TEXT_WINDOW = 64;
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static boolean deleteHoldActive = false;
    private static int deletePointerId = MotionEvent.INVALID_POINTER_ID;
    private static long deleteLastPulseMs = 0L;
    private static CharSequence deleteLastTextBefore = null;
    private static WeakReference<ViewGroup> deleteHostRef = new WeakReference<>(null);
    private static final Runnable DELETE_HOLD_POLL_RUNNABLE = GboardKeyEffectsRuntime::pollDeleteHoldTick;

    private GboardKeyEffectsRuntime() {
    }

    public static void onInputSessionStarted(Object inputMethodService) {
        if (!(inputMethodService instanceof InputMethodService ims)) {
            return;
        }
        serviceRef = new WeakReference<>(ims);
        installWindowCallbackIfNeeded(ims);
        GboardKeySoundsEngine.preloadIfEnabled(ims);
    }

    public static void onWindowHidden() {
        try {
            stopDeleteHoldFeedback();
        } catch (Throwable ignored) {
        }
    }

    private static volatile boolean callbackInstallLogged;
    private static volatile boolean touchErrorLogged;

    private static void installWindowCallbackIfNeeded(InputMethodService ims) {
        try {
            Dialog dialog = ims.getWindow();
            if (dialog == null) return;
            Window window = dialog.getWindow();
            if (window == null) return;
            Window.Callback existing = window.getCallback();
            if (existing == null || existing instanceof ObservingWindowCallback) return;
            window.setCallback(new ObservingWindowCallback(existing, ims));
            if (!callbackInstallLogged) {
                callbackInstallLogged = true;
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                        "KeyEffects", "window callback installed");
            }
        } catch (Throwable t) {
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                    "KeyEffects", "installWindowCallback failed", t);
        }
    }

    private static void onTouchDown(InputMethodService ims, MotionEvent event) {
        if (ims == null || event == null) return;
        try {
            boolean effectsOn = GboardKeyEffectsSettings.isEffectsMasterEnabled(ims);
            boolean soundOn = GboardKeyEffectsSettings.isCustomSoundEnabled(ims);
            boolean samsungHapticsOn = GboardSamsungHapticsEngine.isActive(ims);
            boolean deleteHoldOn = GboardKeyEffectsSettings.isDeleteHoldSoundEnabled(ims)
                    || GboardKeyEffectsSettings.isDeleteHoldHapticEnabled(ims);
            if (!effectsOn && !soundOn && !samsungHapticsOn && !deleteHoldOn) {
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
            int actionIndex = event.getActionIndex();
            float rawX = getRawX(event, actionIndex);
            float rawY = getRawY(event, actionIndex);
            if (rawX < hostLoc[0] || rawY < hostLoc[1]
                    || rawX > hostLoc[0] + host.getWidth()
                    || rawY > hostLoc[1] + host.getHeight()) {
                return;
            }

            View hitKey = findKeyViewAt(host, rawX, rawY);
            // Issue #80: ignore taps on empty gaps/areas or non-actionable placeholder key views
            if (hitKey == null || !isActionableKey(hitKey)) {
                return;
            }

            int role = classifySoundRole(hitKey, host);

            // Issue #81: start synchronized repeat feedback poller when holding Delete/Backspace
            if (role == GboardKeySoundsEngine.ROLE_BACK && deleteHoldOn) {
                int pointerId = event.getPointerId(actionIndex);
                startDeleteHoldFeedback(ims, host, pointerId);
            }

            // 1. Synchronized Custom Key Sound + Samsung Haptic Profile (key / backspace / function)
            if (soundOn) {
                GboardKeySoundsEngine.play(ims, role);
            }
            if (samsungHapticsOn) {
                GboardSamsungHapticsEngine.play(ims, role);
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
                    if (!tryTriggerLiquidGlassKeyColor(existingBg, keyColorMode, c1, c2, intensity)) {
                        GboardKeyCapEffectDrawable capDrawable =
                                ensureKeyCapDrawable(target.view, target.isInnerChild);
                        if (capDrawable != null) {
                            capDrawable.trigger(keyColorMode, c1, c2, intensity);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            if (!touchErrorLogged) {
                touchErrorLogged = true;
                dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.logError(
                        "KeyEffects", "onTouchDown failed", t);
            }
        }
    }

    private static float getRawX(MotionEvent event, int pointerIndex) {
        if (pointerIndex > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return event.getRawX(pointerIndex);
        }
        return event.getRawX();
    }

    private static float getRawY(MotionEvent event, int pointerIndex) {
        if (pointerIndex > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return event.getRawY(pointerIndex);
        }
        return event.getRawY();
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
            dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                    "KeyEffects", "skipped wrapping FrostedGlass root");
            return null;
        }
        GboardKeyEffectsBackgroundDrawable wrapped =
                new GboardKeyEffectsBackgroundDrawable(existing, target);
        target.setBackground(wrapped);
        dev.jason.gboardpatches.extension.diagnostics.GboardLogManager.log(
                "KeyEffects", "wrapped root background: "
                        + (existing == null ? "null" : existing.getClass().getSimpleName()));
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

    private static boolean tryTriggerLiquidGlassKeyColor(
            Drawable existingBg, int keyColorMode, int c1, int c2, int intensity) {
        if (Build.VERSION.SDK_INT < 31 || existingBg == null) {
            return false;
        }
        try {
            if (existingBg instanceof GboardLiquidGlassKeyDrawable glassDrawable) {
                glassDrawable.triggerKeyColorEffect(keyColorMode, c1, c2, intensity);
                return true;
            }
        } catch (Throwable ignored) {
            // Issue #83: prevent Android 11 ART verification/resolution crashes on RuntimeShader class
        }
        return false;
    }

    private static boolean isActionableKey(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) {
            return false;
        }
        CharSequence desc = view.getContentDescription();
        if (desc != null && desc.length() > 0) {
            return true;
        }
        return hasVisibleKeyContent(view, 0);
    }

    private static boolean hasVisibleKeyContent(View view, int depth) {
        if (view == null || view.getVisibility() != View.VISIBLE || depth > 5) {
            return false;
        }
        if (depth > 0) {
            CharSequence desc = view.getContentDescription();
            if (desc != null && desc.length() > 0) {
                return true;
            }
        }
        if (view instanceof TextView tv) {
            CharSequence text = tv.getText();
            if (text != null && text.length() > 0) {
                return true;
            }
        }
        if (view instanceof ImageView iv) {
            if (iv.getDrawable() != null) {
                return true;
            }
        }
        if (view instanceof ViewGroup group) {
            int count = group.getChildCount();
            for (int i = 0; i < count; i++) {
                if (hasVisibleKeyContent(group.getChildAt(i), depth + 1)) {
                    return true;
                }
            }
        }
        return false;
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

    private static int classifySoundRole(View hitKey, ViewGroup host) {
        if (hitKey != null) {
            // Issue #94: classify by real KeyEvent keycode first so non-EN/RU locales match reliably.
            int keycode = GboardSpacebarKeyHitTester.extractPressKeycode(hitKey);
            if (keycode == KeyEvent.KEYCODE_DEL || keycode == KeyEvent.KEYCODE_FORWARD_DEL) {
                return GboardKeySoundsEngine.ROLE_BACK;
            }
            if (keycode == KeyEvent.KEYCODE_SPACE
                    || keycode == KeyEvent.KEYCODE_ENTER
                    || keycode == KeyEvent.KEYCODE_SHIFT_LEFT
                    || keycode == KeyEvent.KEYCODE_SHIFT_RIGHT
                    || keycode == KeyEvent.KEYCODE_SEARCH
                    || keycode == KeyEvent.KEYCODE_TAB) {
                return GboardKeySoundsEngine.ROLE_FUNCTION;
            }
            CharSequence desc = hitKey.getContentDescription();
            if (desc != null) {
                String lower = desc.toString().toLowerCase(Locale.ROOT);
                if (lower.contains("delete") || lower.contains("backspace")
                        || lower.contains("удалить") || lower.contains("стереть")
                        || lower.contains("حذف") || lower.contains("مسح")) {
                    return GboardKeySoundsEngine.ROLE_BACK;
                }
                if (lower.contains("space") || lower.contains("пробел")
                        || lower.contains("enter") || lower.contains("ввод")
                        || lower.contains("search") || lower.contains("поиск")
                        || lower.contains("shift") || lower.contains("caps")
                        || lower.contains("symbol") || lower.contains("emoji")
                        || lower.contains("send") || lower.contains("отправить")
                        || lower.contains("مسافة") || lower.contains("إدخال")
                        || lower.contains("بحث") || lower.contains("تحويل")
                        || lower.contains("رموز") || lower.contains("إرسال")) {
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
        if (cached != null && cached.isAttachedToWindow() && cached.isShown()
                && cached.getWidth() > 0 && cached.getHeight() > 0) {
            return cached;
        }
        Dialog dialog = ims.getWindow();
        if (dialog == null || dialog.getWindow() == null) return null;
        View decor = dialog.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup root)) return null;
        ViewGroup found = findKeyboardBaseArea(root);
        if (found == null) {
            View softKb = findVisibleSoftKeyboardView(root);
            if (softKb instanceof ViewGroup vg) {
                found = vg;
            } else if (softKb != null && softKb.getParent() instanceof ViewGroup parentVg) {
                found = parentVg;
            }
        }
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

    private static void startDeleteHoldFeedback(
            InputMethodService ims, ViewGroup host, int pointerId) {
        stopDeleteHoldFeedback();
        deleteHoldActive = true;
        deletePointerId = pointerId;
        deleteHostRef = new WeakReference<>(host);
        deleteLastPulseMs = SystemClock.uptimeMillis();
        deleteLastTextBefore = safeReadTextBeforeCursor(ims);
        MAIN_HANDLER.postDelayed(DELETE_HOLD_POLL_RUNNABLE, DELETE_HOLD_INITIAL_DELAY_MS);
    }

    private static void stopDeleteHoldFeedback() {
        deleteHoldActive = false;
        deletePointerId = MotionEvent.INVALID_POINTER_ID;
        deleteLastTextBefore = null;
        deleteHostRef = new WeakReference<>(null);
        MAIN_HANDLER.removeCallbacks(DELETE_HOLD_POLL_RUNNABLE);
    }

    private static void pollDeleteHoldTick() {
        if (!deleteHoldActive) {
            return;
        }
        InputMethodService ims = serviceRef.get();
        ViewGroup host = deleteHostRef.get();
        if (ims == null || host == null || !host.isShown()) {
            stopDeleteHoldFeedback();
            return;
        }
        CharSequence curr = safeReadTextBeforeCursor(ims);
        if (curr == null || curr.length() == 0) {
            stopDeleteHoldFeedback();
            return;
        }
        CharSequence prev = deleteLastTextBefore;
        deleteLastTextBefore = curr;
        boolean deleted = prev != null && (curr.length() < prev.length()
                || (curr.length() == DELETE_TEXT_WINDOW
                    && prev.length() == DELETE_TEXT_WINDOW
                    && !TextUtils.equals(curr, prev)));
        long now = SystemClock.uptimeMillis();
        if (deleted && now - deleteLastPulseMs >= DELETE_HOLD_MIN_PULSE_MS) {
            deleteLastPulseMs = now;
            emitDeleteHoldPulse(ims, host);
        }
        if (deleteHoldActive) {
            MAIN_HANDLER.postDelayed(DELETE_HOLD_POLL_RUNNABLE, DELETE_HOLD_POLL_INTERVAL_MS);
        }
    }

    private static CharSequence safeReadTextBeforeCursor(InputMethodService ims) {
        try {
            InputConnection ic = ims.getCurrentInputConnection();
            if (ic == null) {
                return null;
            }
            return ic.getTextBeforeCursor(DELETE_TEXT_WINDOW, 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void emitDeleteHoldPulse(InputMethodService ims, ViewGroup host) {
        if (GboardKeyEffectsSettings.isDeleteHoldSoundEnabled(ims)) {
            if (GboardKeyEffectsSettings.isCustomSoundEnabled(ims)) {
                GboardKeySoundsEngine.playRepeatBack(ims);
            } else if (isSystemSettingEnabled(ims, Settings.System.SOUND_EFFECTS_ENABLED, 1)) {
                try {
                    AudioManager am = (AudioManager) ims.getSystemService(Context.AUDIO_SERVICE);
                    if (am != null && am.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
                        am.playSoundEffect(AudioManager.FX_KEYPRESS_DELETE, -1.0f);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        if (GboardKeyEffectsSettings.isDeleteHoldHapticEnabled(ims)
                && isSystemSettingEnabled(ims, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1)) {
            try {
                if (GboardSamsungHapticsEngine.isActive(ims)) {
                    GboardSamsungHapticsEngine.playDeleteHold(ims);
                } else {
                    host.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isSystemSettingEnabled(Context ctx, String key, int def) {
        try {
            return Settings.System.getInt(ctx.getContentResolver(), key, def) != 0;
        } catch (Throwable ignored) {
            return true;
        }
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
            boolean isDown = event != null && (event.getActionMasked() == MotionEvent.ACTION_DOWN
                    || event.getActionMasked() == MotionEvent.ACTION_POINTER_DOWN);
            if (event != null && event.getActionMasked() == MotionEvent.ACTION_DOWN) {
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
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    stopDeleteHoldFeedback();
                } else if (action == MotionEvent.ACTION_POINTER_UP
                        && event.getPointerId(event.getActionIndex()) == deletePointerId) {
                    stopDeleteHoldFeedback();
                }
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
        @Override public void onWindowFocusChanged(boolean hasFocus) {
            if (!hasFocus) {
                stopDeleteHoldFeedback();
            }
            delegate.onWindowFocusChanged(hasFocus);
        }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() {
            stopDeleteHoldFeedback();
            delegate.onDetachedFromWindow();
        }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }
    }
}
