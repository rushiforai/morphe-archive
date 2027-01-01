package com.zboard.extension.runtime;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.zboard.extension.blur.ZBoardBlurController;
import com.zboard.extension.calc.ZBoardCalculatorStripController;
import com.zboard.extension.drawable.CouiActionKeyDrawable;
import com.zboard.extension.drawable.CouiGlassKeyDrawable;
import com.zboard.extension.drawable.CouiVectorIcons;
import com.zboard.extension.guard.ZBoardGlitchGuards;
import com.zboard.extension.motion.DampedSpringEngine;
import com.zboard.extension.theme.ZBoardCorrectionThemeHelper;
import com.zboard.extension.theme.ZBoardUndoThemeHelper;
import com.zboard.extension.shader.CouiContourShaderEngine;
import com.zboard.extension.theme.ZBoardPalette;
import com.zboard.extension.theme.ZBoardPrefs;
import com.zboard.extension.theme.CouiTypefaceLoader;

/**
 * Main UI orchestrator hooked onto Gboard's InputView and AccessPointsPanelV2 lifecycles.
 *
 * <p>Applies live frosted-glass panel blur, AGSL contour keycaps, Monet Enter styling, Z-Board
 * outline icons and system typography, sub-panel glass theming (Toolbox, Emoji, Text Editing,
 * One-Handed), and cached neighbor key lookup for proximity glow animations.
 */
public final class ZBoardKeyboardRuntime {
    private static final String DOCKED_ROOT_TAG = ".keyboard-base-area.keyboard-outline";
    private static final String FLOATING_ROOT_TAG = ".keyboard-base-area";
    private static final long HIDE_GRACE_MS = 450L;

    private static final int KIND_SURFACE = 1;
    private static final int KIND_LETTER_KEY = 2;
    private static final int KIND_MODIFIER_KEY = 4;
    private static final int KIND_SPACE_KEY = 8;
    private static final int KIND_ACTION_KEY = 16;
    private static final int KIND_CIRCLE_PILL = 32;
    private static final int KIND_CHIP = 64;
    private static final int KIND_ACTION_FG = 128;
    private static final int KIND_HIDE_DECOR = 256;
    private static final int KIND_SOFTEN_VOICE_RING = 512;
    private static final int KIND_MENU_PILL = 1024;
    private static final int KIND_SELECTABLE_CIRCLE = 2048;
    private static final int KIND_EXPRESSION_TAB = 4096;
    private static final int KIND_AI_PILL = 8192;
    private static final int KIND_AI_PRIMARY_BTN = 16384;
    private static final int KIND_AI_TEXT = 32768;
    private static final int KIND_AI_BOTTOM_SQUIRCLE = 65536;

    private static final WeakHashMap<View, SessionState> SESSIONS = new WeakHashMap<>();
    private static final WeakHashMap<View, ViewTreeObserver.OnGlobalLayoutListener> PANEL_HOOKS = new WeakHashMap<>();
    private static WeakReference<SessionState> activeSessionRef;
    private static WeakReference<InputMethodService> sActiveServiceRef;
    private static EditorInfo sActiveEditorInfo;

    public static boolean isPointInSpacebar(float rawX, float rawY) {
        SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
        if (state == null || state.hiding) return false;
        View sb = state.spacebarView != null ? state.spacebarView.get() : null;
        if (sb == null || !sb.isAttachedToWindow() || sb.getVisibility() != View.VISIBLE) {
            sb = null;
            for (int i = 0, n = state.targets.size(); i < n; i++) {
                TaggedTarget t = state.targets.get(i);
                if (t.kind == KIND_SPACE_KEY) {
                    View cand = t.view.get();
                    if (cand != null && cand.isAttachedToWindow() && cand.getVisibility() == View.VISIBLE) {
                        sb = cand;
                        state.spacebarView = new WeakReference<>(cand);
                        break;
                    }
                }
            }
        }
        if (sb == null || sb.getWidth() <= 0 || sb.getHeight() <= 0) return false;
        int[] loc = new int[2];
        sb.getLocationOnScreen(loc);
        return rawX >= loc[0] && rawX <= loc[0] + sb.getWidth()
                && rawY >= loc[1] && rawY <= loc[1] + sb.getHeight();
    }

    public static View getActiveMicView() {
        SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
        if (state == null) return null;
        ImageView mic = state.micIconCanary != null ? state.micIconCanary.get() : null;
        if (mic != null && mic.isAttachedToWindow() && mic.getVisibility() == View.VISIBLE) {
            return mic;
        }
        return null;
    }

    public static View getActiveHeaderArea() {
        SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
        if (state == null || state.hiding) return null;
        View hdr = state.mainHeaderArea != null ? state.mainHeaderArea.get() : null;
        if (hdr != null && hdr.isAttachedToWindow()) {
            return hdr;
        }
        return null;
    }

    public static View getActiveInputView() {
        SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
        if (state == null) return null;
        View iv = state.observedInputView;
        if (iv != null && iv.isAttachedToWindow()) {
            return iv;
        }
        return null;
    }

    public static void forceRefreshActiveSession() {
        try {
            SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
            if (state == null) return;
            state.appliedConfigVersion = -1;
            state.structureDirty = true;
            View iv = state.observedInputView;
            if (iv != null && iv.isAttachedToWindow()) {
                iv.post(() -> {
                    try {
                        if (!state.hiding && iv.isAttachedToWindow()) {
                            applyIfReady(iv, state);
                            iv.invalidate();
                        }
                    } catch (Throwable ignored) {
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onServiceStartInputView(InputMethodService service, EditorInfo info) {
        try {
            sActiveServiceRef = service != null ? new WeakReference<>(service) : null;
            sActiveEditorInfo = info;
            if (service != null) {
                ensureEmojiFastAccessEnabled(service);
            }
            // Reset transient blur failures on every fresh keyboard open/resume so blur never locks opaque.
            ZBoardBlurController.resetBlurFailures();
            // Re-bind the active skin/blur session when Gboard recycles or re-inflates views
            // without unnecessarily clearing shader caches on every text-field focus.
            SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
            if (state != null && state.observedInputView != null
                    && state.observedInputView.isAttachedToWindow()) {
                cancelPendingCleanup(state);
                state.hiding = false;
                state.structureDirty = true;
                installObservers(state.observedInputView, state);
                applyIfReady(state.observedInputView, state);
            }
            refreshInlineCalculator();
        } catch (Throwable ignored) {
        }
    }

    public static void onServiceUpdateSelection(InputMethodService service) {
        if (service != null) {
            sActiveServiceRef = new WeakReference<>(service);
        }
        refreshInlineCalculator();
    }

    public static void onServiceFinishInputView() {
        sActiveEditorInfo = null;
        sActiveServiceRef = null;
        DampedSpringEngine.get().resetAll();
        com.zboard.extension.rambler.ZBoardRamblerOverlay.hide();
        try {
            SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
            if (state != null) {
                state.hiding = true;
                state.blurController.clearWindowSwitchTransition();
                detachPreDraw(state);
                View hdr = state.mainHeaderArea != null ? state.mainHeaderArea.get() : null;
                if (hdr instanceof ViewGroup vg) {
                    ZBoardCalculatorStripController.hideIfPresent(vg);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void refreshInlineCalculator() {
        try {
            SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
            InputMethodService service = sActiveServiceRef != null ? sActiveServiceRef.get() : null;
            if (state == null || service == null) return;
            View hdr = state.mainHeaderArea != null ? state.mainHeaderArea.get() : null;
            if (!(hdr instanceof ViewGroup vg) || !vg.isAttachedToWindow()) return;
            InputConnection ic = service.getCurrentInputConnection();
            Context ctx = vg.getContext();
            if (!ZBoardPrefs.isUserUnlocked(ctx)) return;
            ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(ctx);
            if (!cfg.enabled) return;
            ZBoardPalette palette = ZBoardPalette.resolve(ctx, cfg);
            ZBoardCorrectionThemeHelper.Palette corrPalette =
                    palette.dark ? ZBoardCorrectionThemeHelper.DARK : ZBoardCorrectionThemeHelper.LIGHT;
            int calcGlowColor = palette.dark ? 0xFFFFFFFF : 0xFF14171D;
            ZBoardCalculatorStripController.updateStrip(
                    vg, ic, sActiveEditorInfo,
                    true, true, cfg.contourEnabled, true,
                    cfg.visualTier, calcGlowColor, corrPalette);
        } catch (Throwable ignored) {
        }
    }

    private ZBoardKeyboardRuntime() {
    }

    public static void onAccessPointsPanelAttached(View panelView) {
        try {
            if (panelView == null) return;
            ensurePanelLayoutHook(panelView);
            styleAccessPointsPanel(panelView);
            panelView.post(() -> styleAccessPointsPanel(panelView));
        } catch (Throwable ignored) {
        }
    }

    public static void onAccessPointsPanelVisibilityChanged(View panelView, int visibility) {
        try {
            if (panelView == null) return;
            if (visibility != View.VISIBLE) {
                detachPanelLayoutHook(panelView);
                return;
            }
            ensurePanelLayoutHook(panelView);
            styleAccessPointsPanel(panelView);
            panelView.post(() -> styleAccessPointsPanel(panelView));
        } catch (Throwable ignored) {
        }
    }

    private static void ensurePanelLayoutHook(View panelView) {
        if (PANEL_HOOKS.containsKey(panelView)) return;
        try {
            ViewTreeObserver vto = panelView.getViewTreeObserver();
            if (vto == null || !vto.isAlive()) return;
            ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                try {
                    if (!panelView.isAttachedToWindow() || panelView.getVisibility() != View.VISIBLE) {
                        detachPanelLayoutHook(panelView);
                        return;
                    }
                    styleAccessPointsPanel(panelView);
                } catch (Throwable ignored) {
                }
            };
            vto.addOnGlobalLayoutListener(listener);
            PANEL_HOOKS.put(panelView, listener);
            panelView.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    detachPanelLayoutHook(v);
                    v.removeOnAttachStateChangeListener(this);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void detachPanelLayoutHook(View panelView) {
        if (panelView == null) return;
        ViewTreeObserver.OnGlobalLayoutListener listener = PANEL_HOOKS.remove(panelView);
        if (listener == null) return;
        try {
            ViewTreeObserver vto = panelView.getViewTreeObserver();
            if (vto != null && vto.isAlive()) {
                vto.removeOnGlobalLayoutListener(listener);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Themes Gboard's toolbox overflow menu (AccessPointsPanelV2) in matching frosted glass pills.
     */
    private static void styleAccessPointsPanel(View panelView) {
        try {
            if (panelView == null || !panelView.isAttachedToWindow()) return;
            Context context = panelView.getContext();
            if (!ZBoardPrefs.isUserUnlocked(context)) return;
            ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(context);
            if (!cfg.enabled) return;

            ZBoardPalette palette = ZBoardPalette.resolve(context, cfg);
            float density = context.getResources().getDisplayMetrics().density;
            boolean keyContour = cfg.contourEnabled && cfg.keyContourEnabled;
            float lineAlpha = keyContour ? palette.keyContourLineAlpha * 0.95f : 0f;
            float glowAlpha = keyContour ? palette.keyInnerGlowAlpha * 0.90f : 0f;
            Typeface tf = resolveActiveKeyTypeface(context, cfg);

            // Make panel & immediate opaque wrapper transparent so the blurred keyboard glass shows through.
            panelView.setBackgroundColor(Color.TRANSPARENT);
            if (panelView.getParent() instanceof View parentView
                    && !(parentView.getTag() instanceof String s && s.contains(".keyboard-base-area"))) {
                Drawable pbg = parentView.getBackground();
                if (pbg != null && !(pbg instanceof ColorDrawable cd && cd.getColor() == Color.TRANSPARENT)) {
                    parentView.setBackgroundColor(Color.TRANSPARENT);
                }
            }

            if (panelView instanceof ViewGroup vg) {
                stylePanelTreeRecursive(vg, palette, cfg, tf, density, lineAlpha, glowAlpha);
                ZBoardUndoThemeHelper.applyRecursive(vg, palette.dark);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void stylePanelTreeRecursive(
            ViewGroup group,
            ZBoardPalette palette,
            ZBoardPrefs.Config cfg,
            Typeface tf,
            float density,
            float lineAlpha,
            float glowAlpha) {
        for (int i = 0, c = group.getChildCount(); i < c; i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || ZBoardUndoThemeHelper.isEmojiOrMediaView(child)) continue;
            String cls = child.getClass().getName();
            if (cls.endsWith(".SoftKeyView") || cls.endsWith(".AccessPointsBarItemSoftKeyView")) {
                if (child.getWidth() > 0 && child.getHeight() > 0) {
                    clearPanelPillChildrenBg(child);
                    child.setBackgroundTintList(null);
                    Drawable cur = child.getBackground();
                    CouiGlassKeyDrawable glass;
                    if (cur instanceof CouiGlassKeyDrawable existing) {
                        glass = existing;
                    } else {
                        Rect inset = new Rect();
                        int pad = Math.round(3f * density);
                        inset.set(pad, pad, pad, pad);
                        Rect origPad = new Rect();
                        boolean hasPad = cur != null && cur.getPadding(origPad);
                        glass = new CouiGlassKeyDrawable(
                                cur, CouiGlassKeyDrawable.ROLE_CHIP, density, inset, origPad, hasPad);
                        child.setBackground(glass);
                    }
                    glass.updateStyle(
                            palette.chipFill,
                            palette.modifierActivatedFill,
                            999f,
                            lineAlpha,
                            glowAlpha,
                            palette.dark,
                            palette.keyShadowColor,
                            false,
                            palette.configVersion);
                    stylePanelTextAndIcons(child, palette, cfg, tf);
                }
                continue;
            }
            if (child.getBackground() != null
                    && !(child.getBackground() instanceof ColorDrawable cd && cd.getColor() == Color.TRANSPARENT)) {
                child.setBackgroundColor(Color.TRANSPARENT);
            }
            if (child instanceof ViewGroup sub) {
                stylePanelTreeRecursive(sub, palette, cfg, tf, density, lineAlpha, glowAlpha);
            }
        }
    }

    private static void clearPanelPillChildrenBg(View root) {
        if (!(root instanceof ViewGroup vg)) return;
        for (int i = 0, c = vg.getChildCount(); i < c; i++) {
            View ch = vg.getChildAt(i);
            if (ZBoardUndoThemeHelper.isEmojiOrMediaView(ch)) continue;
            if (ch.getBackground() != null) {
                ch.setBackgroundColor(Color.TRANSPARENT);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && ch.getForeground() != null) {
                ch.setForeground(null);
            }
            if (ch instanceof ViewGroup sub) {
                clearPanelPillChildrenBg(sub);
            }
        }
    }

    private static void stylePanelTextAndIcons(
            View view,
            ZBoardPalette palette,
            ZBoardPrefs.Config cfg,
            Typeface tf) {
        if (ZBoardUndoThemeHelper.isEmojiOrMediaView(view)) return;
        if (view instanceof TextView tv) {
            if (tf != null && tv.getTypeface() != tf) {
                tv.setTypeface(tf);
            }
            if (cfg.themeMode != ZBoardPrefs.THEME_AUTO) {
                tv.setTextColor(palette.primaryText);
            }
        } else if (view instanceof ImageView img) {
            if (cfg.writingToolsGradientEnabled && isWritingToolsIcon(img)) {
                float density = img.getResources().getDisplayMetrics().density;
                Drawable cur = img.getDrawable();
                if (!(cur instanceof CouiVectorIcons.CouiIconDrawable existing
                        && existing.getIconType() == CouiVectorIcons.ICON_WRITING_TOOLS_GRADIENT)) {
                    img.clearColorFilter();
                    img.setImageTintList(null);
                    img.setImageDrawable(CouiVectorIcons.create(
                            CouiVectorIcons.ICON_WRITING_TOOLS_GRADIENT, density, palette.primaryText, 23f));
                }
                return;
            }
            if (cfg.themeMode != ZBoardPrefs.THEME_AUTO) {
                img.setImageTintList(ColorStateList.valueOf(palette.primaryText));
                img.setColorFilter(palette.primaryText, PorterDuff.Mode.SRC_IN);
            }
        } else if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                stylePanelTextAndIcons(vg.getChildAt(i), palette, cfg, tf);
            }
        }
    }

    public static void onInputViewAttached(View inputView) {
        try {
            if (inputView == null) return;
            ZBoardBlurController.resetBlurFailures();
            ensureEmojiFastAccessEnabled(inputView.getContext());
            SessionState state = getOrCreateSession(inputView);
            activeSessionRef = new WeakReference<>(state);
            cancelPendingCleanup(state);
            state.hiding = false;
            state.structureDirty = true;
            installObservers(inputView, state);
            applyIfReady(inputView, state);
        } catch (Throwable ignored) {
        }
    }

    private static String sCachedCustomFontPath = "";
    private static Typeface sCachedCustomFont;
    private static String sCachedEmojiFontPath = "";
    private static Typeface sCachedEmojiFont;

    public static void clearFontCache() {
        sCachedCustomFontPath = "";
        sCachedCustomFont = null;
        sCachedEmojiFontPath = "";
        sCachedEmojiFont = null;
        sFastAccessChecked = false;
        ZBoardPrefs.notifyChanged();
    }

    private static Typeface resolveActiveKeyTypeface(Context context, ZBoardPrefs.Config cfg) {
        if (context != null) {
            try {
                android.content.SharedPreferences sp = ZBoardPrefs.prefs(context);
                String path = sp != null ? sp.getString("active_keycap_font_path", "") : "";
                if (path == null || path.isEmpty()) {
                    sCachedCustomFontPath = "";
                    sCachedCustomFont = null;
                } else {
                    if (path.equals(sCachedCustomFontPath) && sCachedCustomFont != null) {
                        return sCachedCustomFont;
                    }
                    java.io.File f = new java.io.File(path);
                    if (f.exists()) {
                        Typeface custom = Typeface.createFromFile(f);
                        if (custom != null) {
                            sCachedCustomFontPath = path;
                            sCachedCustomFont = custom;
                            return custom;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return cfg.oppoFontEnabled ? CouiTypefaceLoader.getKeyTypeface() : null;
    }

    private static Typeface resolveActiveEmojiTypeface(Context context) {
        if (context == null) return null;
        try {
            android.content.SharedPreferences sp = ZBoardPrefs.prefs(context);
            String path = sp != null ? sp.getString("active_emoji_pack_path", "") : "";
            if (path == null || path.isEmpty()) {
                sCachedEmojiFontPath = "";
                sCachedEmojiFont = null;
                return null;
            }
            if (path.equals(sCachedEmojiFontPath) && sCachedEmojiFont != null) {
                return sCachedEmojiFont;
            }
            java.io.File f = new java.io.File(path);
            if (f.exists()) {
                Typeface custom = Typeface.createFromFile(f);
                if (custom != null) {
                    sCachedEmojiFontPath = path;
                    sCachedEmojiFont = custom;
                    return custom;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static volatile boolean sFastAccessChecked;

    private static void ensureEmojiFastAccessEnabled(Context context) {
        if (sFastAccessChecked || context == null) return;
        try {
            // Retry on a later callback if the user has not unlocked the device yet.
            if (!ZBoardPrefs.isUserUnlocked(context)) return;
            android.content.SharedPreferences gboardPrefs = context.getSharedPreferences(
                    context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
            if (!gboardPrefs.getBoolean("zboard_fast_access_init", false)) {
                gboardPrefs.edit()
                        .putBoolean("zboard_fast_access_init", true)
                        .putBoolean("enable_fast_access_bar", true)
                        .apply();
            }
            // Preserve subsequent changes made by the user.
            sFastAccessChecked = true;
        } catch (Throwable ignored) {
            // Leave the check pending so a later callback can retry.
        }
    }

    public static void onInputViewDetached(View inputView) {
        try {
            if (inputView == null) return;
            DampedSpringEngine.get().resetAll();
            com.zboard.extension.rambler.ZBoardRamblerOverlay.hide();
            SessionState state = SESSIONS.remove(inputView);
            if (state != null) {
                teardownSession(inputView, state);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onInputViewWindowVisibilityChanged(View inputView, int visibility) {
        try {
            if (inputView == null) return;
            if (visibility == View.VISIBLE) {
                SessionState state = getOrCreateSession(inputView);
                activeSessionRef = new WeakReference<>(state);
                cancelPendingCleanup(state);
                state.hiding = false;
                state.structureDirty = true;
                state.appliedConfigVersion = -1; // refresh Monet / theme on every keyboard open
                ZBoardBlurController.resetBlurFailures();
                installObservers(inputView, state);
                applyIfReady(inputView, state);
            } else {
                DampedSpringEngine.get().resetAll();
                com.zboard.extension.rambler.ZBoardRamblerOverlay.hide();
                SessionState state = SESSIONS.get(inputView);
                if (state != null) {
                    detachPreDraw(state);
                    scheduleHideGrace(inputView, state);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Ultra-fast cached neighbor lookup called by DampedSpringEngine on key press.
     * Iterates the already-discovered key targets (~35 views, zero hierarchy traversal) to find
     * adjacent keys within radiusPx of the touch point.
     */
    public static void collectNeighborKeyViews(
            View pressedKey,
            float touchScreenX,
            float touchScreenY,
            float radiusPx,
            List<View> out) {
        SessionState state = activeSessionRef != null ? activeSessionRef.get() : null;
        if (state == null || state.hiding) return;

        int keyMask = KIND_LETTER_KEY | KIND_MODIFIER_KEY | KIND_SPACE_KEY | KIND_ACTION_KEY;
        int[] loc = new int[2];
        float rSq = radiusPx * radiusPx;
        for (int i = 0, n = state.targets.size(); i < n; i++) {
            TaggedTarget t = state.targets.get(i);
            if ((t.kind & keyMask) == 0) continue;
            View v = t.view.get();
            if (v == null || v == pressedKey || !v.isAttachedToWindow() || v.getVisibility() != View.VISIBLE) {
                continue;
            }
            // Skip if v is a child inside pressedKey (e.g. .space_bar or .keytop.for-action-key)
            if (isDescendantOf(v, pressedKey) || isDescendantOf(pressedKey, v)) continue;
            int w = v.getWidth();
            int h = v.getHeight();
            if (w <= 0 || h <= 0) continue;
            v.getLocationOnScreen(loc);
            // Measure distance from touch point to closest point on key rect (more accurate for wide keys).
            float closestX = Math.max(loc[0], Math.min(touchScreenX, loc[0] + w));
            float closestY = Math.max(loc[1], Math.min(touchScreenY, loc[1] + h));
            float dx = closestX - touchScreenX;
            float dy = closestY - touchScreenY;
            if (dx * dx + dy * dy <= rSq) {
                out.add(v);
            }
        }
    }

    private static boolean isDescendantOf(View child, View possibleAncestor) {
        if (child == null || possibleAncestor == null) return false;
        android.view.ViewParent p = child.getParent();
        for (int depth = 0; depth < 4 && p != null; depth++) {
            if (p == possibleAncestor) return true;
            p = p.getParent();
        }
        return false;
    }

    private static SessionState getOrCreateSession(View inputView) {
        SessionState state = SESSIONS.get(inputView);
        if (state == null) {
            state = new SessionState();
            state.observedInputView = inputView;
            SESSIONS.put(inputView, state);
        }
        return state;
    }

    private static void installObservers(View inputView, SessionState state) {
        ViewTreeObserver vto = inputView.getViewTreeObserver();
        if (state.vto != vto) {
            detachPreDraw(state);
            ViewTreeObserver.OnPreDrawListener preDraw = () -> {
                try {
                    if (!state.hiding) {
                        applyIfReady(inputView, state);
                    }
                } catch (Throwable ignored) {
                }
                return true;
            };
            ViewTreeObserver.OnGlobalLayoutListener globalLayout = () -> {
                if (!state.hiding && inputView.isAttachedToWindow() && inputView.getVisibility() == View.VISIBLE) {
                    View curRoot = state.keyboardRoot != null ? state.keyboardRoot.get() : null;
                    int bodySig = computeBodyIdentitySignature(state);
                    boolean pageSwapped = bodySig != state.lastBodyIdentitySignature;
                    boolean rootOrDimChanged = curRoot == null || !curRoot.isAttachedToWindow()
                            || curRoot.getWidth() != state.appliedRootW
                            || curRoot.getHeight() != state.appliedRootH;
                    if (pageSwapped || rootOrDimChanged) {
                        state.lastBodyIdentitySignature = bodySig;
                        state.structureDirty = true;
                        // Apply synchronously on ABC <-> ?123/symbols swaps so keys never flash stock for a frame.
                        try {
                            applyIfReady(inputView, state);
                        } catch (Throwable ignored) {
                        }
                    } else {
                        long now = android.os.SystemClock.uptimeMillis();
                        if ((now - state.lastGlobalLayoutDirtyMs) >= 320L) {
                            state.lastGlobalLayoutDirtyMs = now;
                            state.structureDirty = true;
                        }
                    }
                }
            };
            vto.addOnPreDrawListener(preDraw);
            vto.addOnGlobalLayoutListener(globalLayout);
            state.vto = vto;
            state.preDrawListener = preDraw;
            state.globalLayoutListener = globalLayout;
        }
        if (state.layoutListener == null) {
            View.OnLayoutChangeListener layout = (v, l, t, r, b, ol, ot, or, ob) -> {
                if (!state.hiding && (l != ol || t != ot || r != or || b != ob)) {
                    state.structureDirty = true;
                }
            };
            inputView.addOnLayoutChangeListener(layout);
            state.layoutListener = layout;
        }
    }

    private static void applyIfReady(View inputView, SessionState state) {
        if (!inputView.isAttachedToWindow()) return;
        Context context = inputView.getContext();
        if (!ZBoardPrefs.isUserUnlocked(context)) return;

        ZBoardPrefs.Config cfg = ZBoardPrefs.snapshot(context);
        if (!cfg.enabled) {
            if (state.wasApplied) {
                restoreAllVisuals(state);
                state.wasApplied = false;
            }
            return;
        }

        ZBoardPalette palette = ZBoardPalette.resolve(context, cfg);

        // Fast steady-state check: skip work on idle typing frames.
        View cachedRoot = state.keyboardRoot != null ? state.keyboardRoot.get() : null;
        boolean forceTextColors = cfg.themeMode != ZBoardPrefs.THEME_AUTO;
        boolean canaryStale = false;
        if (forceTextColors) {
            TextView canary = state.tintCanary != null ? state.tintCanary.get() : null;
            if (canary == null || !canary.isAttachedToWindow()
                    || canary.getCurrentTextColor() != palette.primaryText) {
                canaryStale = true;
            }
            if (!canaryStale) {
                ImageView iconCanary = state.iconTintCanary != null ? state.iconTintCanary.get() : null;
                if (iconCanary != null && iconCanary.isAttachedToWindow()
                        && !(iconCanary.getDrawable() instanceof CouiVectorIcons.CouiIconDrawable)
                        && iconCanary.getColorFilter() == null) {
                    canaryStale = true;
                }
            }
        }
        if (!canaryStale && cfg.oppoIconsEnabled) {
            ImageView micCanary = state.micIconCanary != null ? state.micIconCanary.get() : null;
            if (micCanary != null && micCanary.isAttachedToWindow()
                    && !(micCanary.getDrawable() instanceof CouiVectorIcons.CouiIconDrawable)) {
                canaryStale = true;
            }
            if (!canaryStale) {
                ImageView entryCanary = state.entryIconCanary != null ? state.entryIconCanary.get() : null;
                if (entryCanary != null && entryCanary.isAttachedToWindow()
                        && !(entryCanary.getDrawable() instanceof CouiVectorIcons.CouiIconDrawable)) {
                    canaryStale = true;
                }
            }
            if (!canaryStale) {
                ImageView shiftCanary = state.shiftIconCanary != null ? state.shiftIconCanary.get() : null;
                if (shiftCanary != null && shiftCanary.isAttachedToWindow()
                        && !(shiftCanary.getDrawable() instanceof CouiVectorIcons.CouiIconDrawable)) {
                    canaryStale = true;
                }
            }
            if (!canaryStale) {
                ImageView actionCanary = state.actionIconCanary != null ? state.actionIconCanary.get() : null;
                if (actionCanary != null && actionCanary.isAttachedToWindow()
                        && !(actionCanary.getDrawable() instanceof CouiVectorIcons.CouiIconDrawable)) {
                    canaryStale = true;
                }
            }
            if (!canaryStale) {
                TextView caseCanary = state.letterCaseCanary != null ? state.letterCaseCanary.get() : null;
                if (caseCanary != null && caseCanary.isAttachedToWindow()) {
                    boolean nowUpper = isTextViewUppercase(caseCanary);
                    if (nowUpper != state.appliedLettersUppercase) {
                        canaryStale = true;
                    }
                }
            }
        }

        if (!state.structureDirty
                && !canaryStale
                && cachedRoot != null
                && cachedRoot.isAttachedToWindow()
                && cachedRoot.getVisibility() == View.VISIBLE
                && state.appliedConfigVersion == cfg.version
                && state.appliedDark == palette.dark
                && state.appliedTier == palette.tier
                && state.appliedAccent == palette.enterAccent
                && state.appliedEnterMode == cfg.enterAccentMode
                && state.appliedSidePaddingDp == cfg.sidePaddingDp
                && state.appliedFontScalePct == cfg.keyFontScalePct
                && state.appliedRootW == cachedRoot.getWidth()
                && state.appliedRootH == cachedRoot.getHeight()) {
            // Steady-state idle frame: do NOT walk the view tree or post layout aligners here,
            // or preDraw will re-trigger itself at 60-120fps and drain battery.
            return;
        }

        View root = findKeyboardRoot(inputView);
        if (root == null || root.getWidth() <= 0 || root.getHeight() <= 0) {
            return;
        }
        // Reset in-flight spring animations when swapping between QWERTY and ?123/symbols layouts
        // so scale/translation transforms never conflict with the incoming layout pass.
        if (cachedRoot != root
                || (state.appliedRootW > 0 && state.appliedRootW != root.getWidth())
                || (state.appliedRootH > 0 && state.appliedRootH != root.getHeight())) {
            DampedSpringEngine.get().resetAll();
        }
        // Keep the root skin/blur host at base Z-order so header & emoji strip always render above it.
        if (root.getTranslationZ() != 0f) {
            root.setTranslationZ(0f);
        }
        boolean isDocked = DOCKED_ROOT_TAG.equals(root.getTag());
        float density = context.getResources().getDisplayMetrics().density;

        if (state.appliedDark != palette.dark
                || (state.appliedConfigVersion >= 0 && state.appliedConfigVersion != cfg.version)) {
            CouiContourShaderEngine.clearCache();
        }

        // 1. Apply backdrop blur, rounded top panel outline, seamless nav bar & top contour rim
        state.blurController.apply(inputView, root, isDocked, cfg, palette, density);

        // 2. Discover & style inner surfaces, keycaps, toolbar pills, Enter button, Toolbox menu, icons & font
        int prevBodySig = state.lastBodyIdentitySignature;
        boolean rediscovered = false;
        if (state.structureDirty || canaryStale || cachedRoot != root) {
            discoverTargets(inputView, root, state);
            state.structureDirty = false;
            rediscovered = true;
        }
        applyTargets(root, state, cfg, palette, density);

        int nextBodySig = computeBodyIdentitySignature(state);
        // Trigger smooth 0.5s fade-blur transition ONLY on actual keyboard window/panel swaps
        // (ABC <-> ?123 <-> Symbols <-> Emoji <-> Toolbox <-> Writing Tools), never on idle frames.
        if (state.wasApplied && rediscovered && prevBodySig != 0 && nextBodySig != 0 && prevBodySig != nextBodySig) {
            state.blurController.triggerWindowSwitchTransition(root, state.bodyAreas, cfg, palette);
        }

        state.keyboardRoot = new WeakReference<>(root);
        state.appliedConfigVersion = cfg.version;
        state.appliedDark = palette.dark;
        state.appliedTier = palette.tier;
        state.appliedAccent = palette.enterAccent;
        state.appliedEnterMode = cfg.enterAccentMode;
        state.appliedSidePaddingDp = cfg.sidePaddingDp;
        state.appliedFontScalePct = cfg.keyFontScalePct;
        state.appliedRootW = root.getWidth();
        state.appliedRootH = root.getHeight();
        state.lastBodyIdentitySignature = nextBodySig;
        state.wasApplied = true;
    }

    private static int computeBodyIdentitySignature(SessionState state) {
        int h = 17;
        for (int i = 0, n = state.bodyAreas.size(); i < n; i++) {
            View b = state.bodyAreas.get(i).get();
            if (b == null || b.getVisibility() != View.VISIBLE) continue;
            h = 31 * h + System.identityHashCode(b);
            if (b instanceof ViewGroup vg) {
                int c = vg.getChildCount();
                h = 31 * h + c;
                for (int j = 0; j < c; j++) {
                    View ch = vg.getChildAt(j);
                    if (ch != null && ch.getVisibility() == View.VISIBLE) {
                        h = 31 * h + System.identityHashCode(ch);
                    }
                }
            }
        }
        return h;
    }

    private static void discoverTargets(View inputView, View root, SessionState state) {
        state.targets.clear();
        state.wrapperClearTargets.clear();
        state.bodyAreas.clear();
        state.accessPointsBar = null;
        state.mainHeaderArea = null;
        collectTargets(root, root, state);
        if (inputView != null && inputView != root) {
            collectOverlayPanels(inputView, root, state);
        }
    }

    /**
     * Scans visible siblings of .keyboard-base-area inside InputView (such as AccessPointsPanelV2
     * and one-handed side controls) so overlay panels match the frosted glass theme.
     */
    private static void collectOverlayPanels(View view, View skipSubtree, SessionState state) {
        if (view == null || view == skipSubtree || view.getVisibility() != View.VISIBLE) return;
        Object rawTag = view.getTag();
        if (rawTag instanceof String tag && hasToken(tag, ".side-frame-button")) {
            state.targets.add(new TaggedTarget(view, tag, KIND_CIRCLE_PILL));
            return;
        }
        String clsName = view.getClass().getName();
        if (clsName.endsWith(".AccessPointsPanelV2")
                || clsName.endsWith(".AccessPointsPanelViewPager")
                || clsName.endsWith(".AccessPointsPanelViewPage")
                || clsName.endsWith(".AccessPointsPanelEditPage")) {
            state.targets.add(new TaggedTarget(view, ".access-points-panel", KIND_SURFACE));
            if (view instanceof ViewGroup panelVg) {
                collectAccessPointsPanelTargets(panelVg, state);
            }
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                collectOverlayPanels(vg.getChildAt(i), skipSubtree, state);
            }
        }
    }

    private static void collectTargets(View view, View keyboardRoot, SessionState state) {
        if (view == null || view.getVisibility() != View.VISIBLE || ZBoardUndoThemeHelper.isEmojiOrMediaView(view)) return;

        // Detect Gboard's unobfuscated AccessPointsBar for right-aligned Z-Board toolbar layout
        String clsName = view.getClass().getName();
        if (view instanceof ViewGroup vg && clsName.endsWith(".AccessPointsBar")) {
            state.accessPointsBar = new WeakReference<>(vg);
        }

        // Detect Gboard's Toolbox Overflow Menu (AccessPointsPanelV2: Settings, Sticker, GIF, Theme,
        // One-handed, Text editing, Edit button) so the entire menu matches our Z-Board glass theme!
        if (clsName.endsWith(".AccessPointsPanelV2")
                || clsName.endsWith(".AccessPointsPanelViewPager")
                || clsName.endsWith(".AccessPointsPanelViewPage")
                || clsName.endsWith(".AccessPointsPanelEditPage")) {
            state.targets.add(new TaggedTarget(view, ".access-points-panel", KIND_SURFACE));
            if (view instanceof ViewGroup panelVg) {
                collectAccessPointsPanelTargets(panelVg, state);
            }
            return;
        }

        int startIndex = state.targets.size();
        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                collectTargets(group.getChildAt(i), keyboardRoot, state);
            }
        }
        // Fallback match for Writing Tools "Use this" button (0x7f0b0458) even if its tag changes on recycle
        if (view.getId() == 0x7f0b0458 && view.getClass().getName().endsWith("MaterialButton")) {
            state.targets.add(new TaggedTarget(view, ".writing-tools-replace-button", KIND_AI_PRIMARY_BTN));
            return;
        }
        Object rawTag = view.getTag();
        if (rawTag instanceof String tag) {
            if (tag.contains(".keyboard-header-area") && view.getHeight() > 0 && view.getHeight() < 480) {
                state.mainHeaderArea = new WeakReference<>(view);
            }
            if (tag.equals(".keyboard-body-area") || tag.startsWith(".keyboard-body-area.")) {
                state.bodyAreas.add(new WeakReference<>(view));
            }
            int kind = classifyTag(tag, view == keyboardRoot);
            if (kind != 0) {
                if (kind == KIND_HIDE_DECOR || kind == KIND_SOFTEN_VOICE_RING) {
                    state.targets.add(new TaggedTarget(view, tag, kind));
                    return;
                }
                boolean isKeyContainer = (kind & (KIND_LETTER_KEY | KIND_MODIFIER_KEY | KIND_SPACE_KEY
                        | KIND_ACTION_KEY | KIND_CIRCLE_PILL | KIND_CHIP
                        | KIND_SELECTABLE_CIRCLE | KIND_EXPRESSION_TAB
                        | KIND_AI_PILL | KIND_AI_PRIMARY_BTN | KIND_AI_BOTTOM_SQUIRCLE)) != 0;
                if (isKeyContainer && hasKeyDescendant(state.targets, startIndex)) {
                    if (view.getBackground() != null) {
                        state.wrapperClearTargets.add(new WeakReference<>(view));
                    }
                    return;
                }
                if (kind == KIND_ACTION_KEY && view instanceof ImageView
                        && (view.getWidth() < 32 || view.getHeight() < 32)) {
                    return;
                }
                boolean isNonActionKey = (kind & (KIND_LETTER_KEY | KIND_MODIFIER_KEY | KIND_SPACE_KEY
                        | KIND_CIRCLE_PILL | KIND_CHIP
                        | KIND_SELECTABLE_CIRCLE | KIND_EXPRESSION_TAB
                        | KIND_AI_PILL | KIND_AI_PRIMARY_BTN | KIND_AI_BOTTOM_SQUIRCLE)) != 0;
                if (isNonActionKey && isSoftKeyWrapper(view) && view.getBackground() == null) {
                    return;
                }
                state.targets.add(new TaggedTarget(view, tag, kind));
            }
        }
    }

    private static void collectAccessPointsPanelTargets(ViewGroup group, SessionState state) {
        for (int i = 0, c = group.getChildCount(); i < c; i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || ZBoardUndoThemeHelper.isEmojiOrMediaView(child)) continue;
            String cls = child.getClass().getName();
            if (cls.endsWith(".SoftKeyView") || cls.endsWith(".AccessPointsBarItemSoftKeyView")) {
                if (child.getWidth() > 0 && child.getHeight() > 0) {
                    state.targets.add(new TaggedTarget(child, ".access-points-panel-pill", KIND_MENU_PILL));
                }
                continue;
            }
            if (child.getBackground() != null) {
                state.targets.add(new TaggedTarget(child, ".access-points-panel-bg", KIND_SURFACE));
            }
            if (child instanceof ViewGroup sub) {
                collectAccessPointsPanelTargets(sub, state);
            }
        }
    }

    private static void clearAllBackgroundAndForegroundForChildren(View root, SessionState state) {
        if (!(root instanceof ViewGroup vg)) return;
        for (int i = 0, c = vg.getChildCount(); i < c; i++) {
            View child = vg.getChildAt(i);
            if (ZBoardUndoThemeHelper.isEmojiOrMediaView(child)) continue;
            clearAllBackgroundAndForeground(child, state);
            if (child instanceof ViewGroup sub) {
                clearAllBackgroundAndForegroundForChildren(sub, state);
            }
        }
    }

    private static boolean isSoftKeyWrapper(View view) {
        String name = view.getClass().getName();
        return name.endsWith(".SoftKeyView") || name.endsWith(".EnterSoftKeyView")
                || name.endsWith(".ShadowedSoftKeyView") || name.endsWith(".SplittableSoftKeyView")
                || name.endsWith(".AccessPointsBarItemSoftKeyView");
    }

    private static boolean hasKeyDescendant(List<TaggedTarget> list, int fromIndex) {
        int mask = KIND_LETTER_KEY | KIND_MODIFIER_KEY | KIND_SPACE_KEY
                | KIND_ACTION_KEY | KIND_CIRCLE_PILL | KIND_CHIP
                | KIND_SELECTABLE_CIRCLE | KIND_EXPRESSION_TAB
                | KIND_AI_PILL | KIND_AI_PRIMARY_BTN | KIND_AI_BOTTOM_SQUIRCLE;
        for (int i = fromIndex, n = list.size(); i < n; i++) {
            if ((list.get(i).kind & mask) != 0) return true;
        }
        return false;
    }

    private static int classifyTag(String tag, boolean isRoot) {
        if (tag == null || tag.isEmpty()) return 0;
        if (hasToken(tag, ".for-candidate-key")) return 0;

        // Hide stock horizontal header/body dividers & opaque mic-protection discs.
        if (tag.contains(".divider.horizontal")
                || tag.equals(".background-icon.for-mic-protection")
                || tag.startsWith(".background-icon.for-mic-protection.")
                || tag.equals(".background.text-editing-separator")
                || tag.startsWith(".background.text-editing-separator.")) {
            return KIND_HIDE_DECOR;
        }

        // Soften active voice-mic pulse rings so they do not stack harshly over circular glass pills.
        if (tag.equals(".voice-active-mic-circle")
                || tag.startsWith(".voice-active-mic-circle.")
                || tag.contains(".for-voice-ring-animation")) {
            return KIND_SOFTEN_VOICE_RING;
        }

        // Action / Enter key background or keytop
        if (hasToken(tag, ".for-action-key") || hasToken(tag, ".for-action-key-holder")) {
            if (tag.contains(".icon.") || tag.startsWith(".icon")) {
                return KIND_ACTION_FG;
            }
            return KIND_ACTION_KEY;
        }

        // Inner surfaces (header/body/candidates/expression footer) stay transparent over backdrop blur.
        if (!isRoot && isInnerSurfaceTag(tag)) {
            return KIND_SURFACE;
        }

        // AI Writer / Writing Tools primary CTA buttons ("Use this" / Replace).
        // Keep ALL AI Writer / Writing Tools checks BEFORE ".icon.for-access-point-icon." because
        // Gboard's style_0x7f15118b puts ".icon.for-access-point-icon." on Writing Tools style cards!
        if (tag.contains(".writing-tools-replace-button")
                || tag.contains(".writing-tools-replace-and-report-button")) {
            return KIND_AI_PRIMARY_BTN;
        }

        // AI Writer bottom style squircle cards (Proofread, Rephrase, Professional, Friendly, etc.)
        // covers res/Sk-.xml (style_0x7f15118f), res/Jn2.xml (style_0x7f15118c), and
        // res/fic.xml / res/Kus.xml (.jarvis-keyboard-bottom-button).
        if ((tag.contains(".writing-tools-style-item")
                && !tag.contains(".writing-tools-style-item-v2"))
                || (tag.contains(".jarvis-keyboard-bottom-button")
                    && !tag.contains(".jarvis-keyboard-bottom-button-text"))) {
            return KIND_AI_BOTTOM_SQUIRCLE;
        }

        // AI Writer / Writing Tools frosted glass pills, v2 horizontal buttons, show-more & prompt input.
        // NOTE: Do NOT match .jarvis-instruction-placeholder-border (that is a full-width loading/result
        // frame — giving it an opaque fill obscures the AI output!).
        if (tag.contains(".writing-tools-style-item-v2")
                || tag.equals(".writing-tools-show-more")
                || tag.startsWith(".writing-tools-show-more.")
                || tag.contains(".jarvis-instruction-suggestion-item")
                || tag.contains(".jarvis-prompt-pop-up-menu-item")
                || tag.contains(".jarvis-prompt-edit-text-holder")
                || tag.contains(".jarvis-prompt-search-box")
                || tag.contains(".jarvis-prompt-notice-popup-button")) {
            return KIND_AI_PILL;
        }

        // AI Writer result / input text & action icons contrast guard
        if (tag.contains(".jarvis-prompt_result-text")
                || tag.contains(".writing-tools-search-input-text")
                || tag.contains(".jarvis-hint-icon")
                || tag.contains(".jarvis-prompt-more-button-icon")
                || tag.contains(".jarvis_prompt-function-icon")
                || tag.contains(".jarvis_prompt-shortcut-icon")) {
            return KIND_AI_TEXT;
        }

        // Top toolbar circular buttons, back buttons, mic pills, and one-handed side controls.
        if (tag.equals(".access-point-menu-icon")
                || tag.startsWith(".access-point-menu-icon.")
                || tag.equals(".access-point-entry-menu-icon")
                || tag.startsWith(".access-point-entry-menu-icon.")
                || tag.equals(".access-point-bar-item-ripple-background")
                || tag.startsWith(".access-point-bar-item-ripple-background.")
                || tag.equals(".icon.for-access-point-icon")
                || tag.startsWith(".icon.for-access-point-icon.")
                || hasToken(tag, ".access-point-item-background")
                || tag.equals(".background-icon.for-mic")
                || tag.startsWith(".background-icon.for-mic.")
                || tag.equals(".background-icon.for-sticky-mic")
                || tag.startsWith(".background-icon.for-sticky-mic.")
                || tag.equals(".nav_back_key")
                || tag.startsWith(".nav_back_key.")
                || tag.equals(".writing-tools-back-button")
                || tag.startsWith(".writing-tools-back-button.")
                || tag.equals(".jarvis-prompt-more-button")
                || tag.startsWith(".jarvis-prompt-more-button.")
                || tag.contains(".jarvis_prompt-action-icon-background")
                || hasToken(tag, ".side-frame-button")) {
            return KIND_CIRCLE_PILL;
        }

        // Emoji / expression header category circles (rendered only when selected).
        if (tag.equals(".icon.for-category-key")
                || tag.startsWith(".icon.for-category-key.")
                || tag.equals(".expression-category-item-tablet")
                || tag.startsWith(".expression-category-item-tablet.")
                || tag.equals(".expression-category-item-cn")
                || tag.startsWith(".expression-category-item-cn.")) {
            return KIND_SELECTABLE_CIRCLE;
        }

        // Expression bottom footer tabs (Emoji, GIF, Sticker, Emoticon, Star) & Backspace button
        if (tag.equals(".scrollable-expression-tab")
                || tag.startsWith(".scrollable-expression-tab.")
                || tag.equals(".expression-navigation-del-button")
                || tag.startsWith(".expression-navigation-del-button.")) {
            return KIND_EXPRESSION_TAB;
        }

        // Spacebar
        if (tag.equals(".space_bar") || tag.startsWith(".space_bar.")
                || hasToken(tag, ".for-space-bar")) {
            return KIND_SPACE_KEY;
        }

        // Modifier keys (Shift, Backspace, ?123, Symbols, Globe, Comma, Period)
        if (tag.startsWith(".keytop") && (hasToken(tag, ".dark")
                || hasToken(tag, ".for-modifier-key")
                || hasToken(tag, ".for-capslock-key")
                || hasToken(tag, ".for-capslock-key-holder"))) {
            return KIND_MODIFIER_KEY;
        }

        // Standard alphanumeric keycaps
        if (tag.equals(".keytop") || tag.startsWith(".keytop.")) {
            if (hasToken(tag, ".transparent") || hasToken(tag, ".for-action-key-holder")) {
                return 0;
            }
            return KIND_LETTER_KEY;
        }

        // Suggestion chips, Undo pill, Translate language pills, clipboard cards & Text Editing tiles
        if (hasToken(tag, ".bg-chip-item-suggestion")
                || hasToken(tag, ".bg-chip-item-suggestion-widget")
                || hasToken(tag, ".keyboard-clipboard-item")
                || tag.equals(".expression-search-box")
                || tag.startsWith(".expression-search-box.")
                || tag.startsWith(".translate.language.bg")
                || tag.startsWith(".translate.language.panel.bg")
                || tag.equals(".keyboard-textediting-btn-bg")
                || tag.startsWith(".keyboard-textediting-btn-bg.")
                || tag.equals(".keyboard-textediting-function-btn-bg")
                || tag.startsWith(".keyboard-textediting-function-btn-bg.")
                || tag.equals(".background.text-editing-selected-key")
                || tag.startsWith(".background.text-editing-selected-key.")) {
            return KIND_CHIP;
        }

        return 0;
    }

    private static boolean isInnerSurfaceTag(String tag) {
        return tag.contains(".keyboard-header-area")
                || tag.contains(".keyboard-body-area")
                || tag.startsWith(".candidates-area")
                || tag.equals(".navbar.for-expression-footer")
                || tag.startsWith(".navbar.for-expression-footer.")
                || tag.equals(".bg.expression-keyboard-background")
                || tag.contains(".jarvis-prompt-content-holder")
                || tag.contains(".writing-tools-scan-view-holder");
    }

    private static boolean hasToken(String tag, String token) {
        return tag.equals(token) || tag.endsWith(token) || tag.contains(token + ".");
    }

    private static void applyTargets(
            View root,
            SessionState state,
            ZBoardPrefs.Config cfg,
            ZBoardPalette palette,
            float density) {
        float keyRadiusPx = cfg.keyCornerDp * density;
        boolean keyContour = cfg.contourEnabled && cfg.keyContourEnabled;
        float keyLine = keyContour ? palette.keyContourLineAlpha : 0f;
        float keyGlow = keyContour ? palette.keyInnerGlowAlpha : 0f;
        float circleLine = keyContour ? palette.circleContourLineAlpha : 0f;
        float circleGlow = keyContour ? palette.circleInnerGlowAlpha : 0f;
        float actionLine = keyContour ? palette.actionContourLineAlpha : 0f;

        boolean forceTextColors = cfg.themeMode != ZBoardPrefs.THEME_AUTO;
        if (!forceTextColors) {
            restoreTintedViews(state);
        }
        if (!cfg.oppoIconsEnabled) {
            for (Map.Entry<TextView, Float> e : state.originalTextSizes.entrySet()) {
            try {
                e.getKey().setTextSize(TypedValue.COMPLEX_UNIT_PX, e.getValue());
            } catch (Throwable ignored) {
            }
        }
        state.originalTextSizes.clear();

        restoreCustomIcons(state);
        }
        if (!cfg.oppoFontEnabled) {
            restoreTypefaces(state);
        }
        state.tintCanary = null;
        state.iconTintCanary = null;
        state.micIconCanary = null;
        state.spacebarView = null;
        state.entryIconCanary = null;
        state.shiftIconCanary = null;
        state.actionIconCanary = null;
        state.letterCaseCanary = null;

        boolean lettersUppercase = detectLettersUppercase(state);
        state.appliedLettersUppercase = lettersUppercase;

        // 1. Apply authentic Z-Board breathing room at top & user-configurable side padding (width)
        applyRootTopBreathingRoom(root, density, state);
        View headerArea = state.mainHeaderArea != null ? state.mainHeaderArea.get() : null;
        if (headerArea != null && headerArea.isAttachedToWindow()) {
            applyHeaderPadding(headerArea, cfg.sidePaddingDp, density, state);
        }
        applyBodySidePadding(state, cfg.sidePaddingDp, density);

        // 2. Right-align pinned draggable tools inside AccessPointsBar next to Mic (with toolbox left)
        ViewGroup bar = state.accessPointsBar != null ? state.accessPointsBar.get() : null;
        if (bar != null && bar.isAttachedToWindow()) {
            configureAccessPointsBarAlignment(bar, cfg.rightAlignToolbar, density, state);
        }

        // 3. Clear duplicate stock backgrounds on outer SoftKeyView wrappers whose inner child is styled
        for (int i = 0, n = state.wrapperClearTargets.size(); i < n; i++) {
            View wrapper = state.wrapperClearTargets.get(i).get();
            if (wrapper == null || !wrapper.isAttachedToWindow()) continue;
            clearRedundantBackground(wrapper, state);
        }

        Typeface keyTypeface = resolveActiveKeyTypeface(root.getContext(), cfg);
        int iconColor = palette.primaryText;
        Map<View, Boolean> claimedPillHosts = new IdentityHashMap<>();

        // 4. Style all targets
        for (int i = 0, n = state.targets.size(); i < n; i++) {
            TaggedTarget t = state.targets.get(i);
            View v = t.view.get();
            if (v == null || !v.isAttachedToWindow()) continue;

            switch (t.kind) {
                case KIND_HIDE_DECOR:
                    if (v.getAlpha() > 0.005f) {
                        if (!state.originalAlphas.containsKey(v)) {
                            state.originalAlphas.put(v, v.getAlpha());
                        }
                        v.setAlpha(0f);
                    }
                    break;

                case KIND_SOFTEN_VOICE_RING:
                    if (v.getAlpha() > 0.16f) {
                        if (!state.originalAlphas.containsKey(v)) {
                            state.originalAlphas.put(v, v.getAlpha());
                        }
                        v.setAlpha(0.14f);
                    }
                    break;

                case KIND_SURFACE:
                    if (!state.blurController.isCoexistingWithExternalBlur()) {
                        makeInnerSurfaceTransparent(v, state);
                    }
                    if (t.tag.contains(".keyboard-header-area")) {
                        styleHeaderDescendants(v, forceTextColors, cfg.oppoIconsEnabled,
                                cfg.writingToolsGradientEnabled, lettersUppercase,
                                keyTypeface, iconColor, palette.secondaryText, density, state);
                    }
                    break;

                case KIND_LETTER_KEY:
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_LETTER,
                            palette.letterKeyFill, palette.modifierActivatedFill,
                            keyRadiusPx, keyLine, keyGlow, false, palette, density, state);
                    styleKeyContent(v, false, forceTextColors, lettersUppercase, cfg, keyTypeface,
                            palette.primaryText, palette.secondaryText, density, state);
                    break;

                case KIND_MODIFIER_KEY:
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_MODIFIER,
                            palette.modifierKeyFill, palette.modifierActivatedFill,
                            keyRadiusPx, keyLine * 0.90f, keyGlow * 0.85f, false, palette, density, state);
                    styleKeyContent(v, false, forceTextColors, lettersUppercase, cfg, keyTypeface,
                            palette.primaryText, palette.secondaryText, density, state);
                    break;

                case KIND_SPACE_KEY:
                    state.spacebarView = new WeakReference<>(v);
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_SPACE,
                            palette.spaceKeyFill, palette.modifierActivatedFill,
                            keyRadiusPx, keyLine, keyGlow, cfg.spacebarWaveformEnabled && cfg.zRamblerEnabled, palette, density, state);
                    styleKeyContent(v, true, forceTextColors, lettersUppercase, cfg, keyTypeface,
                            palette.secondaryText, palette.secondaryText, density, state);
                    break;

                case KIND_CIRCLE_PILL: {
                    View pillTarget = resolveCirclePillTarget(v, t.tag, density);
                    if (isAlreadyClaimedPillChain(pillTarget, claimedPillHosts)) {
                        if (v != pillTarget) {
                            clearAllBackgroundAndForeground(v, state);
                        }
                        break;
                    }
                    claimedPillHosts.put(pillTarget, Boolean.TRUE);
                    clearToolbarNestedDrawables(pillTarget, t.tag, state);
                    // Voice sticky-mic uses an ImageView src solid disc; clear it so the glass circle renders cleanly.
                    if (pillTarget instanceof ImageView stickyImg
                            && t.tag.startsWith(".background-icon.for-sticky-mic")
                            && stickyImg.getDrawable() != null) {
                        com.zboard.extension.rambler.ZBoardRamblerRuntime.registerMicButton(pillTarget);
                        if (!state.replacedImageDrawables.containsKey(stickyImg)) {
                            state.replacedImageDrawables.put(stickyImg, stickyImg.getDrawable());
                        }
                        stickyImg.setImageDrawable(null);
                    } else if (t.tag.contains("mic") || t.tag.contains("voice")) {
                        com.zboard.extension.rambler.ZBoardRamblerRuntime.registerMicButton(pillTarget);
                    }
                    applyGlassKey(pillTarget, CouiGlassKeyDrawable.ROLE_CIRCLE_PILL,
                            palette.circlePillFill, palette.modifierActivatedFill,
                            999f, circleLine, circleGlow, false, palette, density, state);
                    if (forceTextColors) {
                        styleKeyContent(pillTarget, false, true, lettersUppercase, cfg, keyTypeface,
                                palette.primaryText, palette.secondaryText, density, state);
                    } else if (cfg.oppoIconsEnabled || cfg.writingToolsGradientEnabled) {
                        applyOppoIconsInScope(pillTarget, iconColor, cfg.oppoIconsEnabled,
                                cfg.writingToolsGradientEnabled, lettersUppercase, density, state);
                    }
                    break;
                }

                case KIND_CHIP: {
                    boolean isTextEdit = t.tag.startsWith(".keyboard-textediting-")
                            || t.tag.startsWith(".background.text-editing-");
                    boolean isTextEditFn = t.tag.startsWith(".keyboard-textediting-function-btn-bg")
                            || t.tag.startsWith(".background.text-editing-selected-key");
                    float chipRadius = (t.tag.startsWith(".translate.language."))
                            ? 999f
                            : (isTextEdit ? keyRadiusPx : Math.max(keyRadiusPx, 16f * density));
                    int chipFill = isTextEdit
                            ? (isTextEditFn ? palette.modifierKeyFill : palette.letterKeyFill)
                            : palette.chipFill;
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_CHIP,
                            chipFill, palette.modifierActivatedFill,
                            chipRadius,
                            isTextEdit ? keyLine : keyLine * 0.9f,
                            isTextEdit ? keyGlow : keyGlow * 0.85f,
                            false, palette, density, state);
                    styleKeyContent(v, false, true, lettersUppercase, cfg, keyTypeface,
                            palette.primaryText, palette.secondaryText, density, state);
                    break;
                }

                case KIND_SELECTABLE_CIRCLE: {
                    View pillTarget = resolveCirclePillTarget(v, t.tag, density);
                    if (isAlreadyClaimedPillChain(pillTarget, claimedPillHosts)) {
                        if (v != pillTarget) {
                            clearAllBackgroundAndForeground(v, state);
                        }
                        break;
                    }
                    claimedPillHosts.put(pillTarget, Boolean.TRUE);
                    clearToolbarNestedDrawables(pillTarget, t.tag, state);
                    applyGlassKey(pillTarget, CouiGlassKeyDrawable.ROLE_CIRCLE_PILL,
                            Color.TRANSPARENT, palette.modifierActivatedFill,
                            999f, circleLine, circleGlow, false, palette, density, state);
                    boolean active = pillTarget.isSelected() || pillTarget.isActivated()
                            || v.isSelected() || v.isActivated()
                            || (pillTarget.getParent() instanceof View p && (p.isSelected() || p.isActivated()));
                    if (pillTarget.getBackground() instanceof CouiGlassKeyDrawable glass) {
                        glass.setState(pillTarget.getDrawableState());
                        if (active) {
                            glass.setForceActivated(true);
                        }
                    }
                    tintSelectableTabContent(pillTarget, palette.primaryText, palette.secondaryText, state);
                    break;
                }

                case KIND_EXPRESSION_TAB: {
                    clearRedundantForeground(v, state);
                    float tabRadius = Math.max(keyRadiusPx, 14f * density);
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_CHIP,
                            palette.modifierKeyFill, palette.modifierActivatedFill,
                            tabRadius, keyLine * 0.95f, keyGlow * 0.90f, false, palette, density, state);
                    tintSelectableTabContent(v, palette.primaryText, palette.secondaryText, state);
                    if (cfg.oppoIconsEnabled) {
                        applyOppoIconsInScope(v, iconColor, true, false, lettersUppercase, density, state);
                    }
                    break;
                }

                case KIND_MENU_PILL:
                    clearAllBackgroundAndForegroundForChildren(v, state);
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_CHIP,
                            palette.chipFill, palette.modifierActivatedFill,
                            999f, keyLine * 0.95f, keyGlow * 0.90f, false, palette, density, state);
                    styleKeyContent(v, false, true, lettersUppercase, cfg, keyTypeface,
                            palette.primaryText, palette.secondaryText, density, state);
                    break;

                case KIND_AI_PILL: {
                    boolean isSearchBox = t.tag.contains("edit-text-holder")
                            || t.tag.contains("search-box");
                    boolean isStyleItem = t.tag.contains("writing-tools-style-item")
                            || t.tag.contains("writing-tools-show-more");
                    clearRedundantForeground(v, state);
                    if (!isSearchBox && !isStyleItem) {
                        clearAllBackgroundAndForegroundForChildren(v, state);
                    }
                    if (isStyleItem) {
                        // Horizontal v2 style pills (res/35c.xml, res/bRr.xml, res/7OD.xml).
                        if (v.getAlpha() < 0.99f) {
                            v.setAlpha(1.0f);
                        }
                        if (v.getWidth() > 0 && v.getHeight() > 0) {
                            boolean active = isAiSquircleSelected(v);
                            com.zboard.extension.nativecore.ZBoardNativeCore.computeAiSquircleColors(
                                    palette.enterAccent, palette.chipFill, palette.dark, active, state.aiColorBuf);
                            int itemFill = state.aiColorBuf[0];
                            int itemFg = state.aiColorBuf[1];
                            int itemIcon = state.aiColorBuf[3];
                            float r = Math.max(keyRadiusPx * 1.25f, 16f * density);
                            applyGlassKey(v, CouiGlassKeyDrawable.ROLE_CHIP,
                                    itemFill, active ? itemFill : palette.modifierActivatedFill,
                                    r, keyLine * (active ? 1.4f : 1.0f), keyGlow,
                                    false, palette, density, state);
                            clearMaterialButtonBgTint(v, state);
                            applyMaterialButtonChrome(v, itemIcon);
                            forceAiWhiteTextAndIcons(v, itemFg, itemIcon, keyTypeface, state);
                            break;
                        }
                        styleAiStyleItemContent(v, keyTypeface, palette, state);
                        break;
                    }
                    float aiRadius = isSearchBox ? Math.max(keyRadiusPx, 18f * density) : 999f;
                    int aiFill = isSearchBox ? palette.modifierKeyFill : palette.chipFill;
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_CHIP,
                            aiFill, palette.modifierActivatedFill,
                            aiRadius, keyLine * 1.05f, keyGlow * 0.95f, false, palette, density, state);
                    applyMaterialButtonChrome(v, palette.primaryText);
                    styleKeyContent(v, false, true, lettersUppercase, cfg, keyTypeface,
                            palette.primaryText, palette.secondaryText, density, state);
                    break;
                }

                case KIND_AI_BOTTOM_SQUIRCLE:
                    applyAiBottomSquircle(v, keyRadiusPx, keyLine, keyGlow, keyTypeface, palette, density, state);
                    break;

                case KIND_AI_PRIMARY_BTN: {
                    clearRedundantForeground(v, state);
                    clearAllBackgroundAndForegroundForChildren(v, state);
                    clearMaterialButtonBgTint(v, state);
                    if (v.getAlpha() < 0.99f) {
                        v.setAlpha(1.0f);
                    }
                    com.zboard.extension.nativecore.ZBoardNativeCore.computeAiSquircleColors(
                            palette.enterAccent, palette.letterKeyFill, palette.dark, true, state.aiColorBuf);
                    int ctaFill = state.aiColorBuf[0];
                    int ctaFg = state.aiColorBuf[1];
                    int ctaIcon = state.aiColorBuf[3];
                    applyGlassKey(v, CouiGlassKeyDrawable.ROLE_CHIP,
                            ctaFill, ctaFill,
                            999f, actionLine, keyGlow * 0.6f, false, palette, density, state);
                    clearMaterialButtonBgTint(v, state);
                    applyMaterialButtonChrome(v, ctaIcon);
                    forceAiWhiteTextAndIcons(v, ctaFg, ctaIcon, keyTypeface, state);
                    break;
                }

                case KIND_AI_TEXT:
                    if (v instanceof TextView tv) {
                        if (keyTypeface != null) applyKeyTypeface(tv, keyTypeface, state);
                        if (!state.originalTextColors.containsKey(tv)) {
                            state.originalTextColors.put(tv, tv.getTextColors());
                        }
                        tv.setTextColor(palette.primaryText);
                    } else if (v instanceof ImageView img && !isWritingToolsIcon(img)) {
                        if (!state.originalImageTints.containsKey(img)) {
                            state.originalImageTints.put(img, img.getImageTintList());
                        }
                        img.setImageTintList(ColorStateList.valueOf(palette.primaryText));
                        img.setColorFilter(palette.primaryText, PorterDuff.Mode.SRC_IN);
                    }
                    break;

                case KIND_ACTION_KEY:
                    applyActionKey(v, keyRadiusPx, keyLine, keyGlow, actionLine, cfg, palette,
                            keyTypeface, density, state);
                    break;

                case KIND_ACTION_FG:
                    tintActionForeground(v, palette.enterForeground, cfg.oppoIconsEnabled,
                            keyTypeface, density, state);
                    break;
            }
        }
        // Also ensure Z-Board header/Undo contrast runs ONCE after glass styling (no-op if already styled)
        ZBoardUndoThemeHelper.forceTopStripContrast(root, root, palette.dark);
        ZBoardUndoThemeHelper.applyRecursive(root, palette.dark);
        com.zboard.extension.rambler.ZBoardRamblerOverlay.enforceIfActive();
    }

    /**
     * Styles every AI Writer bottom style button (Proofread, Rephrase, Professional, Friendly, etc.)
     * as a uniform full rounded squircle frosted-glass card wrapping BOTH icon and label neatly.
     */
    // Cached reflection handles for R8-obfuscated MaterialButton (zero per-call lookup cost = better battery).
    private static boolean sMbReflectInit;
    private static java.lang.reflect.Method sMbIsChecked;
    private static java.lang.reflect.Method sMbSetIconTint;
    private static java.lang.reflect.Method sMbSetRippleColor;
    private static java.lang.reflect.Method sMbSetStrokeWidth;
    private static java.lang.reflect.Method sMbSetBgTint;
    private static java.lang.reflect.Field sMbIconDrawable;
    private static java.lang.reflect.Field sMbEndIconDrawable;
    private static java.lang.reflect.Field sMbIconTintField;
    private static java.lang.reflect.Field sMbHelperField;
    private static java.lang.reflect.Field sMbHelperBgTintField;

    private static void ensureMaterialButtonReflect(Class<?> cls) {
        if (sMbReflectInit) return;
        sMbReflectInit = true;
        try { sMbIsChecked = cls.getMethod("isChecked"); } catch (Throwable ignored) {}
        try { sMbSetIconTint = cls.getMethod("setIconTint", ColorStateList.class); }
        catch (Throwable t) {
            try { sMbSetIconTint = cls.getMethod("r", ColorStateList.class); } catch (Throwable ignored) {}
        }
        try { sMbSetRippleColor = cls.getMethod("setRippleColor", ColorStateList.class); }
        catch (Throwable t) {
            try { sMbSetRippleColor = cls.getMethod("v", ColorStateList.class); } catch (Throwable ignored) {}
        }
        try { sMbSetStrokeWidth = cls.getMethod("setStrokeWidth", int.class); } catch (Throwable ignored) {}
        try { sMbSetBgTint = cls.getMethod("setBackgroundTintList", ColorStateList.class); } catch (Throwable ignored) {}
        try {
            sMbIconDrawable = cls.getDeclaredField("d");
            sMbIconDrawable.setAccessible(true);
        } catch (Throwable ignored) {}
        try {
            sMbEndIconDrawable = cls.getDeclaredField("z");
            sMbEndIconDrawable.setAccessible(true);
        } catch (Throwable ignored) {}
        try {
            sMbIconTintField = cls.getDeclaredField("c");
            sMbIconTintField.setAccessible(true);
        } catch (Throwable ignored) {}
        try {
            sMbHelperField = cls.getDeclaredField("b");
            sMbHelperField.setAccessible(true);
            Class<?> hCls = sMbHelperField.getType();
            sMbHelperBgTintField = hCls.getDeclaredField("k");
            sMbHelperBgTintField.setAccessible(true);
        } catch (Throwable ignored) {}
    }

    private static boolean isAiSquircleSelected(View card) {
        if (card.isSelected() || card.isActivated() || isMaterialButtonChecked(card)) {
            return true;
        }
        if (card.getParent() instanceof View p && (p.isSelected() || p.isActivated())) {
            return true;
        }
        // Gboard often marks the currently-active Writing Tools mode disabled (!isEnabled())
        // while keeping sibling style options enabled. Guard against loading state where ALL are disabled.
        if (!card.isEnabled() && card.getParent() instanceof ViewGroup vg) {
            for (int i = 0, n = vg.getChildCount(); i < n; i++) {
                View sib = vg.getChildAt(i);
                if (sib != card && sib.getVisibility() == View.VISIBLE && sib.isEnabled()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void clearMaterialButtonBgTint(View view, SessionState state) {
        clearBackgroundTint(view, state);
        if (view == null || !view.getClass().getName().endsWith("MaterialButton")) return;
        ensureMaterialButtonReflect(view.getClass());
        try {
            if (sMbSetBgTint != null) sMbSetBgTint.invoke(view, (Object) null);
        } catch (Throwable ignored) {
        }
        try {
            if (sMbHelperField != null && sMbHelperBgTintField != null) {
                Object helper = sMbHelperField.get(view);
                if (helper != null) sMbHelperBgTintField.set(helper, null);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void forceAiWhiteTextAndIcons(
            View view, int fgColor, int iconColor, Typeface keyTypeface, SessionState state) {
        if (view == null || ZBoardUndoThemeHelper.isEmojiOrMediaView(view)) return;
        if (view.getAlpha() < 0.99f) view.setAlpha(1.0f);
        if (view instanceof TextView tv) {
            if (keyTypeface != null) applyKeyTypeface(tv, keyTypeface, state);
            if (!state.originalTextColors.containsKey(tv)) {
                state.originalTextColors.put(tv, tv.getTextColors());
            }
            // Single-state ColorStateList ensures disabled/selected states never darken the label!
            tv.setTextColor(ColorStateList.valueOf(fgColor));
            tv.getPaint().setColor(fgColor);
            tv.setIncludeFontPadding(false);
            tv.setSingleLine(true);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Drawable[] cds = tv.getCompoundDrawablesRelative();
                ColorStateList iconCsl = ColorStateList.valueOf(iconColor);
                boolean hasCompound = false;
                for (Drawable cd : cds) {
                    if (cd != null) {
                        hasCompound = true;
                        Drawable mut = cd.mutate();
                        mut.clearColorFilter();
                        mut.setTintMode(PorterDuff.Mode.SRC_IN);
                        mut.setTintList(iconCsl);
                    }
                }
                if (hasCompound) {
                    tv.setCompoundDrawableTintMode(PorterDuff.Mode.SRC_IN);
                    tv.setCompoundDrawableTintList(iconCsl);
                }
            }
        } else if (view instanceof ImageView img) {
            Drawable d = img.getDrawable();
            if (!(d instanceof android.graphics.drawable.BitmapDrawable) && !isWritingToolsIcon(img)) {
                if (!state.originalImageTints.containsKey(img)) {
                    state.originalImageTints.put(img, img.getImageTintList());
                }
                img.clearColorFilter();
                img.setImageTintMode(PorterDuff.Mode.SRC_IN);
                img.setImageTintList(ColorStateList.valueOf(iconColor));
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                forceAiWhiteTextAndIcons(vg.getChildAt(i), fgColor, iconColor, keyTypeface, state);
            }
        }
    }

    private static void applyAiBottomSquircle(
            View card,
            float keyRadiusPx,
            float keyLine,
            float keyGlow,
            Typeface keyTypeface,
            ZBoardPalette palette,
            float density,
            SessionState state) {
        if (card == null || card.getVisibility() != View.VISIBLE
                || card.getWidth() <= 0 || card.getHeight() <= 0) {
            return;
        }
        // Strip Gboard's Material background tint, foreground mask & nested child backgrounds so only
        // a clean uniform frosted-glass squircle renders around both icon and label.
        clearMaterialButtonBgTint(card, state);
        clearRedundantForeground(card, state);
        clearAllBackgroundAndForegroundForChildren(card, state);
        if (card.getAlpha() < 0.99f) {
            card.setAlpha(1.0f);
        }
        if (card instanceof ViewGroup vg) {
            vg.setClipToPadding(false);
            vg.setClipChildren(false);
        }
        int padH = Math.round(8f * density);
        int padV = Math.round(9f * density);
        if (card.getPaddingTop() < padV || card.getPaddingBottom() < padV
                || card.getPaddingLeft() < padH || card.getPaddingRight() < padH) {
            if (!state.originalPaddings.containsKey(card)) {
                state.originalPaddings.put(card, new Rect(
                        card.getPaddingLeft(), card.getPaddingTop(),
                        card.getPaddingRight(), card.getPaddingBottom()));
            }
            card.setPadding(
                    Math.max(card.getPaddingLeft(), padH),
                    Math.max(card.getPaddingTop(), padV),
                    Math.max(card.getPaddingRight(), padH),
                    Math.max(card.getPaddingBottom(), padV));
        }

        // Crisp OneUI/ColorOS squircle geometry sized cleanly to the card bounds.
        int insetX = Math.round(1.5f * density);
        int insetY = Math.round(2f * density);
        float effW = Math.max(1f, card.getWidth() - insetX * 2f);
        float effH = Math.max(1f, card.getHeight() - insetY * 2f);
        float squircleRadius = Math.min(Math.max(keyRadiusPx * 1.45f, 18f * density), Math.min(effW, effH) * 0.34f);

        boolean active = isAiSquircleSelected(card);
        // Compute vibrant blue background + pure white foreground for selected option in Rust!
        com.zboard.extension.nativecore.ZBoardNativeCore.computeAiSquircleColors(
                palette.enterAccent, palette.letterKeyFill, palette.dark, active, state.aiColorBuf);
        int fill = state.aiColorBuf[0];
        int fgColor = state.aiColorBuf[1];
        int iconTint = state.aiColorBuf[3];

        Drawable cur = card.getBackground();
        CouiGlassKeyDrawable glass;
        if (cur instanceof CouiGlassKeyDrawable existing) {
            glass = existing;
        } else {
            Rect inset = new Rect(insetX, insetY, insetX, insetY);
            Rect origPad = new Rect();
            boolean hasPad = cur != null && cur.getPadding(origPad);
            glass = new CouiGlassKeyDrawable(cur, CouiGlassKeyDrawable.ROLE_CHIP, density, inset, origPad, hasPad);
            if (!state.replacedBackgrounds.containsKey(card)) {
                state.replacedBackgrounds.put(card, cur);
            }
            card.setBackground(glass);
        }
        // Re-assert null backgroundTintList after setBackground() for MaterialButton compatibility.
        clearMaterialButtonBgTint(card, state);
        glass.updateStyle(
                fill,
                active ? fill : palette.modifierActivatedFill,
                squircleRadius,
                keyLine * (active ? 1.55f : 1.05f),
                keyGlow * (active ? 1.25f : 0.95f),
                palette.dark,
                palette.keyShadowColor,
                false,
                palette.configVersion);

        applyMaterialButtonChrome(card, iconTint);
        // Keep selected icon & label crisp pure WHITE (never black or dimmed!)
        forceAiWhiteTextAndIcons(card, fgColor, iconTint, keyTypeface, state);
    }

    private static boolean isMaterialButtonChecked(View view) {
        if (view == null || !view.getClass().getName().endsWith("MaterialButton")) return false;
        ensureMaterialButtonReflect(view.getClass());
        try {
            return sMbIsChecked != null && Boolean.TRUE.equals(sMbIsChecked.invoke(view));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void applyMaterialButtonChrome(View view, int iconColor) {
        if (view == null || !view.getClass().getName().endsWith("MaterialButton")) return;
        ensureMaterialButtonReflect(view.getClass());
        ColorStateList iconCsl = ColorStateList.valueOf(iconColor);
        try {
            if (sMbSetIconTint != null) sMbSetIconTint.invoke(view, iconCsl);
        } catch (Throwable ignored) {
        }
        try {
            if (sMbIconTintField != null) sMbIconTintField.set(view, iconCsl);
        } catch (Throwable ignored) {
        }
        try {
            if (sMbIconDrawable != null) {
                Object obj = sMbIconDrawable.get(view);
                if (obj instanceof Drawable iconDrawable) {
                    Drawable mut = iconDrawable.mutate();
                    mut.clearColorFilter();
                    mut.setTintMode(PorterDuff.Mode.SRC_IN);
                    mut.setTintList(iconCsl);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            if (sMbEndIconDrawable != null) {
                Object obj = sMbEndIconDrawable.get(view);
                if (obj instanceof Drawable endDrawable) {
                    Drawable mut = endDrawable.mutate();
                    mut.clearColorFilter();
                    mut.setTintMode(PorterDuff.Mode.SRC_IN);
                    mut.setTintList(iconCsl);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            if (sMbSetRippleColor != null) {
                sMbSetRippleColor.invoke(view, ColorStateList.valueOf(Color.TRANSPARENT));
            }
        } catch (Throwable ignored) {
        }
        try {
            if (sMbSetStrokeWidth != null) sMbSetStrokeWidth.invoke(view, 0);
        } catch (Throwable ignored) {
        }
    }

    private static void styleAiStyleItemContent(
            View view,
            Typeface keyTypeface,
            ZBoardPalette palette,
            SessionState state) {
        if (view == null || ZBoardUndoThemeHelper.isEmojiOrMediaView(view)) return;
        if (view.getAlpha() < 0.99f) {
            view.setAlpha(1.0f);
        }
        if (view instanceof TextView tv) {
            if (keyTypeface != null) applyKeyTypeface(tv, keyTypeface, state);
            if (!state.originalTextColors.containsKey(tv)) {
                state.originalTextColors.put(tv, tv.getTextColors());
            }
            // High-contrast label: never let Gboard paint dark text on dark OLED glass
            boolean selected = tv.isSelected() || tv.isActivated()
                    || (tv.getParent() instanceof View p && (p.isSelected() || p.isActivated()));
            int color = selected ? palette.enterAccent : palette.primaryText;
            tv.setTextColor(color);
            tv.setIncludeFontPadding(false);
        } else if (view instanceof ImageView img) {
            Drawable d = img.getDrawable();
            if (!(d instanceof android.graphics.drawable.BitmapDrawable) && !isWritingToolsIcon(img)) {
                if (!state.originalImageTints.containsKey(img)) {
                    state.originalImageTints.put(img, img.getImageTintList());
                }
                boolean selected = img.isSelected() || img.isActivated()
                        || (img.getParent() instanceof View p && (p.isSelected() || p.isActivated()));
                int tint = selected ? palette.enterAccent : palette.primaryText;
                img.clearColorFilter();
                img.setImageTintMode(PorterDuff.Mode.SRC_IN);
                img.setImageTintList(ColorStateList.valueOf(tint));
            }
        } else if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                styleAiStyleItemContent(vg.getChildAt(i), keyTypeface, palette, state);
            }
        }
    }

    private static void applyRootTopBreathingRoom(View root, float density, SessionState state) {
        if (!state.originalPaddings.containsKey(root)) {
            state.originalPaddings.put(root, new Rect(
                    root.getPaddingLeft(), root.getPaddingTop(),
                    root.getPaddingRight(), root.getPaddingBottom()));
        }
        Rect orig = state.originalPaddings.get(root);
        if (orig == null) return;
        int padTop = Math.max(orig.top, Math.round(7f * density));
        if (root.getPaddingTop() != padTop) {
            root.setPadding(orig.left, padTop, orig.right, orig.bottom);
        }
    }

    private static void applyHeaderTextColorRecursive(View view, int color) {
        if (view == null) return;
        try {
            if (view instanceof TextView tv) {
                tv.setTextColor(color);
                tv.setIncludeFontPadding(false);
            } else if (view instanceof ImageView iv) {
                iv.setImageTintList(ColorStateList.valueOf(color));
                iv.setImageTintMode(PorterDuff.Mode.SRC_IN);
                iv.setAlpha(1.0f);
            } else if (view instanceof ViewGroup vg) {
                for (int i = 0, n = vg.getChildCount(); i < n; i++) {
                    applyHeaderTextColorRecursive(vg.getChildAt(i), color);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyHeaderPadding(View header, int sidePaddingDp, float density, SessionState state) {
        if (!state.originalPaddings.containsKey(header)) {
            state.originalPaddings.put(header, new Rect(
                    header.getPaddingLeft(), header.getPaddingTop(),
                    header.getPaddingRight(), header.getPaddingBottom()));
        }
        Rect orig = state.originalPaddings.get(header);
        if (orig == null) return;
        int padTop = Math.max(orig.top, Math.round(3f * density));
        int padBot = Math.max(orig.bottom, Math.round(5f * density));
        int desiredSide = Math.round(Math.max(7f, sidePaddingDp + 3f) * density);
        int padH = Math.max(orig.left, desiredSide);
        int padR = Math.max(orig.right, desiredSide);
        if (header.getPaddingTop() != padTop || header.getPaddingBottom() != padBot
                || header.getPaddingLeft() != padH || header.getPaddingRight() != padR) {
            header.setPadding(padH, padTop, padR, padBot);
        }
        if (header instanceof ViewGroup vg) {
            vg.setClipToPadding(false);
            vg.setClipChildren(false);
            int safeMinH = Math.max(Math.round(40f * density),
                    ZBoardGlitchGuards.computeSafeToolbarHeightPx(header.getContext(), 1.0f));
            ZBoardGlitchGuards.applyToolbarMinHeight(header, safeMinH);
            for (int i = 0, n = vg.getChildCount(); i < n; i++) {
                View child = vg.getChildAt(i);
                if (child instanceof TextView tv) {
                    tv.setIncludeFontPadding(false);
                }
            }
        }
    }

    /**
     * Applies user-configurable left/right side margins to .keyboard-body-area cleanly
     * without altering vertical key row spacing.
     */
    private static void applyBodySidePadding(SessionState state, int sidePaddingDp, float density) {
        int extraSidePx = Math.round(Math.max(0, sidePaddingDp) * density);
        for (int i = 0, n = state.bodyAreas.size(); i < n; i++) {
            View body = state.bodyAreas.get(i).get();
            if (body == null || !body.isAttachedToWindow()) continue;
            if (!state.originalPaddings.containsKey(body)) {
                state.originalPaddings.put(body, new Rect(
                        body.getPaddingLeft(), body.getPaddingTop(),
                        body.getPaddingRight(), body.getPaddingBottom()));
            }
            Rect orig = state.originalPaddings.get(body);
            if (orig == null) continue;
            int padL = orig.left + extraSidePx;
            int padR = orig.right + extraSidePx;
            if (body.getPaddingLeft() != padL || body.getPaddingRight() != padR || body.getPaddingTop() != orig.top) {
                body.setPadding(padL, orig.top, padR, orig.bottom);
            }
        }
    }

    private static void configureAccessPointsBarAlignment(
            ViewGroup bar,
            boolean rightAlign,
            float density,
            SessionState state) {
        bar.setClipChildren(false);
        bar.setClipToPadding(false);

        if (!rightAlign) {
            removeBarLayoutListener(state);
            bar.requestLayout();
            return;
        }

        if (state.observedBar != bar || state.barLayoutListener == null) {
            removeBarLayoutListener(state);
            View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> {
                if (v instanceof ViewGroup vg) {
                    applyRightAlignedToolbarLayout(vg, density);
                }
            };
            bar.addOnLayoutChangeListener(listener);
            state.observedBar = bar;
            state.barLayoutListener = listener;
        }
        applyRightAlignedToolbarLayout(bar, density);
    }

    private static void applyRightAlignedToolbarLayout(ViewGroup bar, float density) {
        int barW = bar.getWidth();
        int barH = bar.getHeight();
        if (barW <= 0 || barH <= 0) return;

        List<View> items = new ArrayList<>(6);
        for (int i = 0, c = bar.getChildCount(); i < c; i++) {
            View child = bar.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0) continue;
            // Do not interfere while user is dragging an item or when an expanded text label is shown
            if (Math.abs(child.getTranslationX()) > 1f || Math.abs(child.getTranslationY()) > 1f) {
                return;
            }
            if (hasVisibleExpandLabel(child)) {
                return;
            }
            String cls = child.getClass().getName();
            if (cls.endsWith("SoftKeyView") || child.isClickable()) {
                items.add(child);
            }
        }
        int count = items.size();
        if (count == 0) return;

        // Sort by existing left edge so user's custom drag order is always preserved
        Collections.sort(items, (a, b) -> Integer.compare(a.getLeft(), b.getLeft()));

        // Even ~7dp gaps between right-side 43.5dp circles.
        int slotW = Math.round(50.5f * density);
        int availW = barW - bar.getPaddingLeft() - bar.getPaddingRight();
        if (count * slotW > availW) {
            slotW = Math.max(Math.round(44.5f * density), availW / count);
        }
        int rightEdge = barW - bar.getPaddingRight() - Math.round(4.0f * density);
        int startX = Math.max(bar.getPaddingLeft(), rightEdge - count * slotW);

        for (int i = 0; i < count; i++) {
            View child = items.get(i);
            int targetL = startX + i * slotW;
            int targetR = targetL + slotW;
            int targetT = child.getTop();
            int targetB = child.getBottom();
            int childH = Math.max(1, targetB - targetT);
            if (child.getLeft() != targetL || child.getRight() != targetR) {
                child.measure(
                        View.MeasureSpec.makeMeasureSpec(slotW, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(childH, View.MeasureSpec.EXACTLY));
                child.layout(targetL, targetT, targetR, targetB);
            }
        }
    }

    private static boolean hasVisibleExpandLabel(View view) {
        Object tag = view.getTag();
        if (tag instanceof String s && s.contains(".label.access-point-item") && view.getVisibility() == View.VISIBLE) {
            if (view instanceof TextView tv && tv.getText() != null && tv.getText().length() > 0) {
                return true;
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                if (hasVisibleExpandLabel(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static void removeBarLayoutListener(SessionState state) {
        if (state.observedBar != null && state.barLayoutListener != null) {
            try {
                state.observedBar.removeOnLayoutChangeListener(state.barLayoutListener);
            } catch (Throwable ignored) {
            }
        }
        state.observedBar = null;
        state.barLayoutListener = null;
    }

    private static boolean isAlreadyClaimedPillChain(View candidate, Map<View, Boolean> claimed) {
        if (claimed.containsKey(candidate)) return true;
        // Check ancestors up to 4 levels
        android.view.ViewParent p = candidate.getParent();
        for (int i = 0; i < 4 && p instanceof View pv; i++) {
            if (claimed.containsKey(pv)) return true;
            p = pv.getParent();
        }
        // Check if any already-claimed pill is a descendant of candidate
        for (View existing : claimed.keySet()) {
            if (isDescendantOf(existing, candidate)) return true;
        }
        return false;
    }

    private static void clearAllBackgroundAndForeground(View v, SessionState state) {
        if (ZBoardUndoThemeHelper.isEmojiOrMediaView(v)) return;
        Drawable bg = v.getBackground();
        if (bg != null && !(bg instanceof ColorDrawable cd && cd.getColor() == Color.TRANSPARENT)) {
            if (bg instanceof CouiGlassKeyDrawable glass) {
                if (!state.replacedBackgrounds.containsKey(v)) {
                    state.replacedBackgrounds.put(v, glass.getOriginal());
                }
            } else if (!state.replacedBackgrounds.containsKey(v)) {
                state.replacedBackgrounds.put(v, bg);
            }
            v.setBackgroundColor(Color.TRANSPARENT);
        }
        clearRedundantForeground(v, state);
    }

    /**
     * Clears nested Gboard ripple/circle backgrounds and foregrounds inside toolbar buttons
     * so only a single circular glass pill is rendered per button.
     */
    private static void clearToolbarNestedDrawables(View pillTarget, String sourceTag, SessionState state) {
        clearRedundantForeground(pillTarget, state);

        // If this is the Mic button (.background-icon.for-mic), clear sibling .item-ripple foreground
        if (sourceTag.startsWith(".background-icon.for-mic") && pillTarget.getParent() instanceof ViewGroup parent) {
            clearAllBackgroundAndForeground(parent, state);
            for (int i = 0, c = parent.getChildCount(); i < c; i++) {
                View sib = parent.getChildAt(i);
                if (sib == pillTarget) continue;
                Object st = sib.getTag();
                if (st instanceof String s && s.contains(".item-ripple")) {
                    clearAllBackgroundAndForeground(sib, state);
                }
            }
        }

        // Clear nested child backgrounds/foregrounds inside the pill slot.
        if (pillTarget instanceof ViewGroup vg) {
            clearChildContainerDrawables(vg, state);
        }

        // Also clear any duplicate background on an immediate non-bar parent wrapper inside AccessPointsBar
        if (pillTarget.getParent() instanceof View parent) {
            String pCls = parent.getClass().getName();
            if (pCls.endsWith(".AccessPointsBarItemSoftKeyView")) {
                clearAllBackgroundAndForeground(parent, state);
            }
        }
    }

    private static void clearChildContainerDrawables(ViewGroup group, SessionState state) {
        for (int i = 0, c = group.getChildCount(); i < c; i++) {
            View child = group.getChildAt(i);
            if (ZBoardUndoThemeHelper.isEmojiOrMediaView(child)) continue;
            Object rawTag = child.getTag();
            String tag = rawTag instanceof String s ? s : "";
            if (tag.contains(".for-voice-animation") || tag.contains(".for-voice-ring")) {
                continue;
            }
            clearAllBackgroundAndForeground(child, state);
            if (child instanceof ViewGroup sub) {
                clearChildContainerDrawables(sub, state);
            }
        }
    }

    private static void clearRedundantBackground(View v, SessionState state) {
        Drawable bg = v.getBackground();
        if (bg == null) return;
        if (bg instanceof CouiGlassKeyDrawable || bg instanceof CouiActionKeyDrawable) return;
        if (bg instanceof ColorDrawable cd && cd.getColor() == Color.TRANSPARENT) return;
        if (!state.replacedBackgrounds.containsKey(v)) {
            state.replacedBackgrounds.put(v, bg);
        }
        v.setBackgroundColor(Color.TRANSPARENT);
    }

    private static void clearRedundantForeground(View v, SessionState state) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        Drawable fg = v.getForeground();
        if (fg == null) return;
        if (!state.replacedForegrounds.containsKey(v)) {
            state.replacedForegrounds.put(v, fg);
        }
        v.setForeground(null);
    }

    private static void makeInnerSurfaceTransparent(View v, SessionState state) {
        Drawable bg = v.getBackground();
        if (bg == null) return;
        if (bg instanceof ColorDrawable cd && cd.getColor() == Color.TRANSPARENT) return;
        if (!state.originalSurfaceBackgrounds.containsKey(v)) {
            state.originalSurfaceBackgrounds.put(v, bg);
        }
        v.setBackgroundColor(Color.TRANSPARENT);
    }

    private static void applyGlassKey(
            View view,
            int role,
            int fillArgb,
            int activatedFillArgb,
            float radiusPx,
            float lineAlpha,
            float innerGlowAlpha,
            boolean showSpacebarWaveform,
            ZBoardPalette palette,
            float density,
            SessionState state) {
        Drawable current = view.getBackground();
        if (view.getVisibility() != View.VISIBLE || view.getWidth() <= 0 || view.getHeight() <= 0) {
            return;
        }
        boolean isPrimaryKey = (role == CouiGlassKeyDrawable.ROLE_LETTER
                || role == CouiGlassKeyDrawable.ROLE_MODIFIER
                || role == CouiGlassKeyDrawable.ROLE_SPACE
                || role == CouiGlassKeyDrawable.ROLE_CIRCLE_PILL
                || role == CouiGlassKeyDrawable.ROLE_CHIP);
        if (current == null && !isPrimaryKey) {
            return;
        }

        CouiGlassKeyDrawable glass;
        if (current instanceof CouiGlassKeyDrawable existing) {
            glass = existing;
        } else {
            Rect visualInset = extractVisualInset(current, role, density);
            if (role == CouiGlassKeyDrawable.ROLE_LETTER
                    || role == CouiGlassKeyDrawable.ROLE_MODIFIER
                    || role == CouiGlassKeyDrawable.ROLE_SPACE) {
                // Uniform horizontal key spacing across letters, spacebar, and modifiers.
                normalizeKeyVisualInset(visualInset, view, role, density);
            } else if (role == CouiGlassKeyDrawable.ROLE_CHIP && visualInset.isEmpty()) {
                int p = Math.round(3.5f * density);
                visualInset.set(p, p, p, p);
            }
            Rect pad = new Rect();
            boolean hasPad = current != null && current.getPadding(pad);
            glass = new CouiGlassKeyDrawable(current, role, density, visualInset, pad, hasPad);
            state.replacedBackgrounds.put(view, current);
            view.setBackground(glass);
        }

        // Guard against stuck-pressed state after switching keyboard panels (e.g. Emoji -> QWERTY),
        // without wiping active spring bounces or neighbor proximity glows!
        if (!view.isPressed() && !DampedSpringEngine.get().isKeyAnimating(view)) {
            if (view.getScaleX() != 1f || view.getScaleY() != 1f) {
                view.setScaleX(1f);
                view.setScaleY(1f);
            }
            glass.clearDynamicEffects();
        }

        // Clear Gboard's Material backgroundTintList so it does not paint an opaque veil over glass.
        clearBackgroundTint(view, state);

        // Remove Gboard's rectangular foreground ripple overlay so spotlight and neighbor glow read cleanly.
        if (role == CouiGlassKeyDrawable.ROLE_LETTER
                || role == CouiGlassKeyDrawable.ROLE_MODIFIER
                || role == CouiGlassKeyDrawable.ROLE_SPACE) {
            clearRedundantForeground(view, state);
        }

        glass.updateStyle(
                fillArgb,
                activatedFillArgb,
                radiusPx,
                lineAlpha,
                innerGlowAlpha,
                palette.dark,
                palette.keyShadowColor,
                showSpacebarWaveform,
                palette.configVersion);
    }

    /**
     * Preserves Gboard's native vertical insets (keeping Enter aligned with the bottom row,
     * spacebar full-height, and labels vertically centered) while normalizing horizontal gaps
     * and widening the Shift-to-Z and M-to-Backspace breathing gap.
     */
    private static void normalizeKeyVisualInset(Rect inset, View view, int role, float density) {
        if (role == CouiGlassKeyDrawable.ROLE_SPACE) {
            // Gboard's .space_bar already has ~3dp horizontal margin inside its SoftKeyView slot;
            // adding uniformH on top doubled the gap next to Emoji and Period (~23px vs 14px).
            inset.left = 0;
            inset.right = 0;
            return;
        }
        int uniformH = Math.round(2.65f * density);
        inset.left = uniformH;
        inset.right = uniformH;
        // Preserve Gboard's extracted vertical insets; only supply a safe fallback if empty
        if (inset.top == 0 && inset.bottom == 0 && role != CouiGlassKeyDrawable.ROLE_SPACE) {
            int fallbackV = Math.round(4.8f * density);
            inset.top = fallbackV;
            inset.bottom = fallbackV;
        }

        if (role == CouiGlassKeyDrawable.ROLE_MODIFIER && view != null) {
            Object rawTag = view.getTag();
            String tag = rawTag instanceof String s ? s : "";
            String desc = resolveKeyContentDescription(view);
            int extraGap = Math.round(5.3f * density); // 2x total gap between Shift<->Z & M<->Backspace
            if (tag.contains(".for-capslock-key") || tag.contains(".for-shift-key")
                    || desc.contains("shift") || desc.contains("caps")) {
                inset.right += extraGap;
            } else if (desc.contains("delete") || desc.contains("backspace")) {
                inset.left += extraGap;
            }
        }
    }

    private static void clearBackgroundTint(View view, SessionState state) {
        ColorStateList tint = view.getBackgroundTintList();
        if (tint != null) {
            if (!state.originalBackgroundTints.containsKey(view)) {
                state.originalBackgroundTints.put(view, tint);
            }
            view.setBackgroundTintList(null);
        }
    }

    private static void applyActionKey(
            View view,
            float radiusPx,
            float keyLineAlpha,
            float keyGlowAlpha,
            float actionLineAlpha,
            ZBoardPrefs.Config cfg,
            ZBoardPalette palette,
            Typeface keyTypeface,
            float density,
            SessionState state) {
        boolean matchNormalKeys = cfg.enterAccentMode == ZBoardPrefs.ACCENT_MATCH_KEYS;
        clearRedundantForeground(view, state);
        clearBackgroundTint(view, state);

        if (matchNormalKeys) {
            // Render Enter/Search in normal key glass while preserving its native inset bounds.
            if (view instanceof ImageView img && img.getDrawable() != null) {
                Drawable currentImg = img.getDrawable();
                CouiGlassKeyDrawable glass;
                if (currentImg instanceof CouiGlassKeyDrawable existing) {
                    glass = existing;
                } else {
                    Drawable orig = (currentImg instanceof CouiActionKeyDrawable act)
                            ? act.getOriginal() : currentImg;
                    Rect visualInset = extractVisualInset(orig, CouiGlassKeyDrawable.ROLE_LETTER, density);
                    Rect pad = new Rect();
                    boolean hasPad = orig != null && orig.getPadding(pad);
                    glass = new CouiGlassKeyDrawable(
                            orig, CouiGlassKeyDrawable.ROLE_LETTER, density, visualInset, pad, hasPad);
                    if (!state.replacedImageDrawables.containsKey(img)) {
                        state.replacedImageDrawables.put(img, orig);
                    }
                    img.setImageDrawable(glass);
                    img.setScaleType(ImageView.ScaleType.FIT_XY);
                }
                glass.updateStyle(
                        palette.letterKeyFill,
                        palette.modifierActivatedFill,
                        radiusPx,
                        keyLineAlpha,
                        keyGlowAlpha,
                        palette.dark,
                        palette.keyShadowColor,
                        false,
                        palette.configVersion);
            } else {
                Drawable currentBg = view.getBackground();
                if (currentBg == null) return;
                CouiGlassKeyDrawable glass;
                if (currentBg instanceof CouiGlassKeyDrawable existing) {
                    glass = existing;
                } else {
                    Drawable orig = (currentBg instanceof CouiActionKeyDrawable act)
                            ? act.getOriginal() : currentBg;
                    Rect visualInset = extractVisualInset(orig, CouiGlassKeyDrawable.ROLE_LETTER, density);
                    Rect pad = new Rect();
                    boolean hasPad = orig != null && orig.getPadding(pad);
                    glass = new CouiGlassKeyDrawable(
                            orig, CouiGlassKeyDrawable.ROLE_LETTER, density, visualInset, pad, hasPad);
                    if (!state.replacedBackgrounds.containsKey(view)) {
                        state.replacedBackgrounds.put(view, orig);
                    }
                    view.setBackground(glass);
                }
                glass.updateStyle(
                        palette.letterKeyFill,
                        palette.modifierActivatedFill,
                        radiusPx,
                        keyLineAlpha,
                        keyGlowAlpha,
                        palette.dark,
                        palette.keyShadowColor,
                        false,
                        palette.configVersion);
            }
        } else if (view instanceof ImageView img && img.getDrawable() != null) {
            Drawable currentImg = img.getDrawable();
            CouiActionKeyDrawable action;
            if (currentImg instanceof CouiActionKeyDrawable existing) {
                action = existing;
            } else {
                Drawable orig = (currentImg instanceof CouiGlassKeyDrawable gl)
                        ? gl.getOriginal() : currentImg;
                Rect visualInset = extractVisualInset(orig, CouiGlassKeyDrawable.ROLE_LETTER, density);
                Rect pad = new Rect();
                boolean hasPad = orig != null && orig.getPadding(pad);
                action = new CouiActionKeyDrawable(orig, density, visualInset, pad, hasPad);
                if (!state.replacedImageDrawables.containsKey(img)) {
                    state.replacedImageDrawables.put(img, orig);
                }
                img.setImageDrawable(action);
                img.setScaleType(ImageView.ScaleType.FIT_XY);
            }
            action.updateStyle(
                    palette.enterAccent,
                    radiusPx,
                    actionLineAlpha,
                    palette.dark,
                    palette.configVersion);
            if (view.getBackground() != null && !(view.getBackground() instanceof ColorDrawable)) {
                state.replacedBackgrounds.putIfAbsent(view, view.getBackground());
                view.setBackground(null);
            }
        } else {
            Drawable currentBg = view.getBackground();
            if (currentBg == null) return;
            CouiActionKeyDrawable action;
            if (currentBg instanceof CouiActionKeyDrawable existing) {
                action = existing;
            } else {
                Drawable orig = (currentBg instanceof CouiGlassKeyDrawable gl)
                        ? gl.getOriginal() : currentBg;
                Rect visualInset = extractVisualInset(orig, CouiGlassKeyDrawable.ROLE_LETTER, density);
                Rect pad = new Rect();
                boolean hasPad = orig != null && orig.getPadding(pad);
                action = new CouiActionKeyDrawable(orig, density, visualInset, pad, hasPad);
                if (!state.replacedBackgrounds.containsKey(view)) {
                    state.replacedBackgrounds.put(view, orig);
                }
                view.setBackground(action);
            }
            action.updateStyle(
                    palette.enterAccent,
                    radiusPx,
                    actionLineAlpha,
                    palette.dark,
                    palette.configVersion);
        }

        // Also style foreground icon/label inside the Enter SoftKeyView
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                tintActionForeground(vg.getChildAt(i), palette.enterForeground,
                        cfg.oppoIconsEnabled, keyTypeface, density, state);
            }
        }
        if (view.getParent() instanceof ViewGroup parent) {
            for (int i = 0, c = parent.getChildCount(); i < c; i++) {
                View sibling = parent.getChildAt(i);
                if (sibling != view) {
                    tintActionForeground(sibling, palette.enterForeground,
                            cfg.oppoIconsEnabled, keyTypeface, density, state);
                }
            }
        }
    }

    private static void tintActionForeground(
            View view,
            int fgColor,
            boolean oppoIconsEnabled,
            Typeface typeface,
            float density,
            SessionState state) {
        if (view instanceof TextView tv) {
            tv.setTextColor(fgColor);
            applyKeyTypeface(tv, typeface, state);
        } else if (view instanceof ImageView img) {
            Object tag = view.getTag();
            if (tag instanceof String s && s.contains(".background-icon")) return;
            Drawable d = img.getDrawable();
            if (d instanceof CouiActionKeyDrawable || d instanceof CouiGlassKeyDrawable) return;
            if (oppoIconsEnabled && tryApplyActionIcon(img, fgColor, density, state)) {
                return;
            }
            img.setImageTintList(ColorStateList.valueOf(fgColor));
            img.setColorFilter(fgColor, PorterDuff.Mode.SRC_IN);
        } else if (view instanceof ViewGroup group) {
            for (int i = 0, c = group.getChildCount(); i < c; i++) {
                tintActionForeground(group.getChildAt(i), fgColor, oppoIconsEnabled,
                        typeface, density, state);
            }
        }
    }

    private static boolean tryApplyActionIcon(
            ImageView img,
            int fgColor,
            float density,
            SessionState state) {
        String desc = resolveKeyContentDescription(img);
        int iconType = 0;
        float sizeDp = 23f;
        if (desc.contains("search")) {
            iconType = CouiVectorIcons.ICON_SEARCH;
            sizeDp = 23f;
        } else if (desc.contains("done")) {
            iconType = CouiVectorIcons.ICON_DONE;
            sizeDp = 23.5f;
        } else if (desc.contains("next") || desc.equals("go")) {
            iconType = CouiVectorIcons.ICON_NEXT;
            sizeDp = 23f;
        } else if (desc.contains("enter") || desc.contains("return")
                || desc.contains("newline") || desc.contains("new line") || desc.contains("line")) {
            iconType = CouiVectorIcons.ICON_RETURN;
            sizeDp = 23.5f;
        }
        if (iconType == 0) return false;

        state.actionIconCanary = new WeakReference<>(img);
        Drawable cur = img.getDrawable();
        if (cur instanceof CouiVectorIcons.CouiIconDrawable existing && existing.getIconType() == iconType) {
            existing.setIconColor(fgColor);
            img.clearColorFilter();
            img.setImageTintList(null);
            return true;
        }
        if (!state.replacedIconDrawables.containsKey(img)) {
            state.replacedIconDrawables.put(img, cur);
        }
        if (!state.originalImageTints.containsKey(img)) {
            state.originalImageTints.put(img, img.getImageTintList());
        }
        img.clearColorFilter();
        img.setImageTintList(null);
        img.setImageDrawable(CouiVectorIcons.create(iconType, density, fgColor, sizeDp));
        return true;
    }

    private static View resolveCirclePillTarget(View iconOrPill, String tag, float density) {
        // Canonicalize pinned toolbar items onto AccessPointsBarItemSoftKeyView so nested
        // shapes cannot stack inside the same button.
        View scan = iconOrPill;
        for (int depth = 0; depth < 4 && scan != null; depth++) {
            if (scan.getClass().getName().endsWith(".AccessPointsBarItemSoftKeyView")) {
                return scan;
            }
            if (scan.getParent() instanceof View pv) {
                scan = pv;
            } else {
                break;
            }
        }
        if (tag.startsWith(".background-icon.for-mic") || tag.startsWith(".background-icon.for-sticky-mic")) {
            // Promote mic pill to its outer FrameLayout slot so it matches the 43.5dp toolbar circles.
            if (iconOrPill.getParent() instanceof View parent) {
                int pw = parent.getWidth();
                int ph = parent.getHeight();
                int maxSlot = Math.round(64f * density);
                if (pw > 0 && ph > 0 && pw <= maxSlot && ph <= maxSlot
                        && Math.min(pw, ph) > Math.min(iconOrPill.getWidth(), iconOrPill.getHeight())) {
                    return parent;
                }
            }
            return iconOrPill;
        }
        if (!tag.startsWith(".icon.for-access-point-icon")
                && !tag.startsWith(".icon.for-category-key")) {
            return iconOrPill;
        }
        int minSlot = Math.round(34f * density);
        int maxSlotW = Math.round(80f * density);
        int maxSlotH = Math.round(64f * density);
        View best = iconOrPill;
        View cur = iconOrPill;
        for (int depth = 0; depth < 3; depth++) {
            if (!(cur.getParent() instanceof View parent)) break;
            Object pTag = parent.getTag();
            if (pTag instanceof String s && isInnerSurfaceTag(s)) break;
            int pw = parent.getWidth();
            int ph = parent.getHeight();
            if (pw > maxSlotW || ph > maxSlotH) break;
            if (parent instanceof ViewGroup vg && countVisibleChildren(vg) > 2) break;
            if (Math.min(pw, ph) >= minSlot) {
                best = parent;
                if (Math.min(pw, ph) >= Math.round(38f * density)) {
                    break;
                }
            }
            cur = parent;
        }
        return best;
    }

    private static int countVisibleChildren(ViewGroup group) {
        int visible = 0;
        for (int i = 0, c = group.getChildCount(); i < c; i++) {
            if (group.getChildAt(i).getVisibility() == View.VISIBLE) visible++;
        }
        return visible;
    }

    private static void tintSelectableTabContent(View root, int activeColor, int inactiveColor, SessionState state) {
        ColorStateList csl = new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_selected},
                        new int[]{android.R.attr.state_activated},
                        new int[]{}
                },
                new int[]{activeColor, activeColor, inactiveColor}
        );
        applySelectableTintRecursive(root, csl, state);
    }

    private static void applySelectableTintRecursive(View v, ColorStateList csl, SessionState state) {
        if (ZBoardUndoThemeHelper.isEmojiOrMediaView(v)) return;
        if (v instanceof ImageView iv) {
            if (!state.originalImageTints.containsKey(iv)) {
                state.originalImageTints.put(iv, iv.getImageTintList());
            }
            iv.setImageTintList(csl);
        } else if (v instanceof TextView tv) {
            if (!state.originalTextColors.containsKey(tv)) {
                state.originalTextColors.put(tv, tv.getTextColors());
            }
            tv.setTextColor(csl);
        }
        if (v instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                applySelectableTintRecursive(vg.getChildAt(i), csl, state);
            }
        }
    }

    private static void styleKeyContent(
            View keyBgView,
            boolean isSpaceBar,
            boolean forceTextColors,
            boolean lettersUppercase,
            ZBoardPrefs.Config cfg,
            Typeface keyTypeface,
            int primaryColor,
            int secondaryColor,
            float density,
            SessionState state) {
        View scope = keyBgView;
        if (!isSoftKeyWrapper(scope)) {
            View cur = scope;
            for (int depth = 0; depth < 2; depth++) {
                if (cur.getParent() instanceof View parent) {
                    if (isSoftKeyWrapper(parent)) {
                        scope = parent;
                        break;
                    }
                    cur = parent;
                } else {
                    break;
                }
            }
        }
        styleKeyScopeRecursive(scope, keyBgView, isSpaceBar, forceTextColors, lettersUppercase, cfg,
                keyTypeface, primaryColor, secondaryColor, density, state);
    }

    private static void styleKeyScopeRecursive(
            View view,
            View keyBgView,
            boolean isSpaceBar,
            boolean forceTextColors,
            boolean lettersUppercase,
            ZBoardPrefs.Config cfg,
            Typeface keyTypeface,
            int primaryColor,
            int secondaryColor,
            float density,
            SessionState state) {
        if (view == null || view.getVisibility() != View.VISIBLE || ZBoardUndoThemeHelper.isEmojiOrMediaView(view)) return;
        Object rawTag = view.getTag();
        String tag = rawTag instanceof String s ? s : "";
        if (com.zboard.extension.rambler.ZBoardRamblerOverlay.OVERLAY_TAG.equals(tag)) return;
        if (tag.contains(".for-action-key")) return;

        if (view instanceof TextView tv) {
            boolean isSubLabel = tag.contains(".label.secondary") || tag.contains("sub_label");
            if (isSubLabel) {
                float targetAlpha = cfg.hideSubLabels ? 0f : 1f;
                if (Math.abs(tv.getAlpha() - targetAlpha) > 0.01f) {
                    tv.setAlpha(targetAlpha);
                }
                state.subLabelViews.put(tv, Boolean.TRUE);
            } else if (isSpaceBar && cfg.spacebarWaveformEnabled && tag.contains(".label.for-space-key")) {
                // Hide Gboard's "English" language text when user enables the Z-Board spacebar waveform
                if (tv.getAlpha() > 0.01f) {
                    tv.setAlpha(0f);
                }
                state.subLabelViews.put(tv, Boolean.TRUE);
            } else if (isSpaceBar && !cfg.spacebarWaveformEnabled && tag.contains(".label.for-space-key")) {
                if (tv.getAlpha() < 0.99f) {
                    tv.setAlpha(1f);
                }
            }

            if (keyTypeface != null) {
                applyKeyTypeface(tv, keyTypeface, state);
            }
            if (!isSubLabel) {
                applyKeyFontScale(tv, cfg.keyFontScalePct, state);
            }
            if (forceTextColors) {
                int color = isSubLabel ? secondaryColor : primaryColor;
                if (!state.originalTextColors.containsKey(tv)) {
                    state.originalTextColors.put(tv, tv.getTextColors());
                }
                tv.setTextColor(color);
                if (tag.contains(".label.for-function-key")
                        || (state.tintCanary == null && !isSubLabel && tv.getText() != null && tv.getText().length() > 0)) {
                    state.tintCanary = new WeakReference<>(tv);
                }
            }
        } else if (view instanceof ImageView img) {
            if (isBackgroundOrBorderImageView(img, view == keyBgView, tag, isSpaceBar)) {
                return;
            }
            // Swap native Z-Board outline icons (Toolbox, Mic, Shift/Caps, Backspace, Emoji, Writing Tools)
            if ((cfg.oppoIconsEnabled || cfg.writingToolsGradientEnabled)
                    && tryApplyOppoIcon(img, tag, primaryColor, cfg.oppoIconsEnabled,
                    cfg.writingToolsGradientEnabled, lettersUppercase, density, state)) {
                return;
            }
            if (forceTextColors) {
                if (!state.originalImageTints.containsKey(img)) {
                    state.originalImageTints.put(img, img.getImageTintList());
                }
                img.setImageTintList(ColorStateList.valueOf(primaryColor));
                img.setColorFilter(primaryColor, PorterDuff.Mode.SRC_IN);
                if (tag.contains(".icon.for-function-key")) {
                    state.iconTintCanary = new WeakReference<>(img);
                }
            }
        } else if (view instanceof ViewGroup group) {
            for (int i = 0, c = group.getChildCount(); i < c; i++) {
                styleKeyScopeRecursive(group.getChildAt(i), keyBgView, isSpaceBar, forceTextColors,
                        lettersUppercase, cfg, keyTypeface, primaryColor, secondaryColor, density, state);
            }
        }
    }

    private static void applyKeyTypeface(TextView tv, Typeface tf, SessionState state) {
        if (tf == null) return;
        CharSequence cs = tv.getText();
        if (cs != null && cs.length() > 0 && containsEmojiCodepoint(cs) && tf != sCachedEmojiFont) {
            return;
        }
        if (!state.originalTypefaces.containsKey(tv)) {
            state.originalTypefaces.put(tv, tv.getTypeface());
        }
        if (tv.getTypeface() != tf) {
            tv.setTypeface(tf);
        }
    }

    private static void applyKeyFontScale(TextView tv, int scalePct, SessionState state) {
        if (scalePct == ZBoardPrefs.DEFAULT_FONT_SCALE_PCT && !state.originalTextSizes.containsKey(tv)) {
            return;
        }
        if (!state.originalTextSizes.containsKey(tv)) {
            state.originalTextSizes.put(tv, tv.getTextSize());
        }
        Float origPx = state.originalTextSizes.get(tv);
        if (origPx == null || origPx <= 1f) return;
        float targetPx = origPx * (scalePct / 100f);
        if (Math.abs(tv.getTextSize() - targetPx) > 0.35f) {
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, targetPx);
        }
    }

    private static void applyOppoIconsInScope(
            View view,
            int iconColor,
            boolean oppoIconsEnabled,
            boolean writingToolsGradient,
            boolean lettersUppercase,
            float density,
            SessionState state) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof ImageView img) {
            Object rawTag = view.getTag();
            String tag = rawTag instanceof String s ? s : "";
            tryApplyOppoIcon(img, tag, iconColor, oppoIconsEnabled, writingToolsGradient,
                    lettersUppercase, density, state);
        } else if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                applyOppoIconsInScope(vg.getChildAt(i), iconColor, oppoIconsEnabled,
                        writingToolsGradient, lettersUppercase, density, state);
            }
        }
    }

    private static boolean detectLettersUppercase(SessionState state) {
        for (int i = 0, n = state.targets.size(); i < n; i++) {
            TaggedTarget t = state.targets.get(i);
            if (t.kind != KIND_LETTER_KEY) continue;
            View v = t.view.get();
            if (v == null || !v.isAttachedToWindow()) continue;
            TextView tv = findFirstPrimaryLetterTextView(v);
            if (tv != null) {
                state.letterCaseCanary = new WeakReference<>(tv);
                return isTextViewUppercase(tv);
            }
        }
        return false;
    }

    private static TextView findFirstPrimaryLetterTextView(View view) {
        if (view == null || view.getVisibility() != View.VISIBLE) return null;
        if (view instanceof TextView tv) {
            Object rawTag = tv.getTag();
            String tag = rawTag instanceof String s ? s : "";
            if (!tag.contains(".label.secondary") && !tag.contains("sub_label")) {
                CharSequence cs = tv.getText();
                if (cs != null && cs.length() == 1 && Character.isLetter(cs.charAt(0))) {
                    return tv;
                }
            }
            return null;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                TextView found = findFirstPrimaryLetterTextView(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static boolean isTextViewUppercase(TextView tv) {
        CharSequence cs = tv.getText();
        if (cs == null || cs.length() == 0) return false;
        return Character.isUpperCase(cs.charAt(0));
    }

    private static boolean isWritingToolsIcon(ImageView img) {
        Object rawTag = img.getTag();
        String tag = rawTag instanceof String s ? s.toLowerCase(Locale.US) : "";
        if (tag.contains("background-icon") || tag.contains("chevron") || tag.contains("arrow")) {
            return false;
        }
        String desc = resolveKeyContentDescription(img);
        if (desc.contains("writing") || desc.contains("proofread") || desc.contains("rewrite")
                || tag.contains("jarvis") || tag.contains("writing_tools") || tag.contains("writing-tools")) {
            return true;
        }
        if (img.getParent() instanceof ViewGroup parent) {
            for (int i = 0, c = parent.getChildCount(); i < c; i++) {
                View sib = parent.getChildAt(i);
                if (sib instanceof TextView tv && tv.getText() != null) {
                    String txt = tv.getText().toString().toLowerCase(Locale.US);
                    if (txt.contains("writing") || txt.contains("proofread")) {
                        if (img.getLeft() <= parent.getWidth() / 2) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Replaces Gboard's stock Material Toolbox, Mic, Emoji, 3-state Shift/CapsLock, Backspace,
     * and optional Gradient Writing Tools icons with pixel-calibrated Z-Board vector drawables.
     */
    private static boolean tryApplyOppoIcon(
            ImageView img,
            String tag,
            int iconColor,
            boolean oppoIconsEnabled,
            boolean writingToolsGradient,
            boolean lettersUppercase,
            float density,
            SessionState state) {
        int iconType = 0;
        float sizeDp = 21f;

        if (writingToolsGradient && isWritingToolsIcon(img)) {
            iconType = CouiVectorIcons.ICON_WRITING_TOOLS_GRADIENT;
            sizeDp = 23f;
        } else if (!oppoIconsEnabled) {
            return false;
        } else if (tag.contains(".icon.for-access-point-icon.entry")) {
            // Top-left toolbox briefcase icon
            iconType = CouiVectorIcons.ICON_TOOLBOX;
            sizeDp = 22.5f;
            state.entryIconCanary = new WeakReference<>(img);
        } else if (tag.contains(".icon.for-header-icon.for-mic")) {
            String desc = resolveKeyContentDescription(img);
            int[] loc = new int[2];
            img.getLocationOnScreen(loc);
            int screenW = img.getResources().getDisplayMetrics().widthPixels;
            boolean isLeftSide = loc[0] > 0 && screenW > 0 && loc[0] < (screenW / 2);
            if (isLeftSide || desc.contains("close") || desc.contains("cancel") || desc.contains("dismiss")) {
                iconType = CouiVectorIcons.ICON_CLOSE;
                sizeDp = 21f;
            } else if (isActiveVoiceMicButton(img, tag, desc)) {
                Drawable orig = state.replacedImageDrawables.remove(img);
                if (orig != null) {
                    img.setImageDrawable(orig);
                }
                return false;
            } else {
                iconType = CouiVectorIcons.ICON_MIC;
                sizeDp = 22.5f;
                state.micIconCanary = new WeakReference<>(img);
                com.zboard.extension.rambler.ZBoardRamblerRuntime.registerMicButton(img);
            }
        } else if (tag.contains(".for-capslock-key") || tag.contains(".for-shift-key")) {
            // 3-state Shift / Shifted / Caps Lock detection (layout tag + contentDescription + letter case)
            String desc = resolveKeyContentDescription(img);
            boolean parentCapsTag = false;
            boolean parentSelected = false;
            if (img.getParent() instanceof View parent) {
                Object pt = parent.getTag();
                if (pt instanceof String ps && ps.contains(".for-capslock-active")) {
                    parentCapsTag = true;
                }
                parentSelected = parent.isSelected();
            }
            boolean isCapsLocked = tag.contains(".for-capslock-active")
                    || parentCapsTag
                    || desc.contains("caps")
                    || desc.contains("lock")
                    || img.isSelected()
                    || parentSelected;
            boolean isShifted = lettersUppercase
                    || desc.contains("shift on")
                    || desc.contains("upper")
                    || img.isActivated();

            if (isCapsLocked) {
                iconType = CouiVectorIcons.ICON_SHIFT_LOCKED;
            } else if (isShifted) {
                iconType = CouiVectorIcons.ICON_SHIFT_ON;
            } else {
                iconType = CouiVectorIcons.ICON_SHIFT;
            }
            sizeDp = 26.5f; // +8% larger Shift icon
            // Visually center inside the narrower Shift keycap (inset.right has +5.3dp extra gap)
            img.setTranslationX(-2.65f * density);
            state.shiftIconCanary = new WeakReference<>(img);
        } else if (isNavBackIcon(img)) {
            iconType = CouiVectorIcons.ICON_BACK_ARROW;
            sizeDp = 22.5f;
        } else if (tag.contains(".icon.for-function-key")) {
            String desc = resolveKeyContentDescription(img);
            if (desc.contains("emoji") || desc.contains("emoticon") || desc.contains("smiley")) {
                iconType = CouiVectorIcons.ICON_EMOJI;
                sizeDp = 23.5f;
            } else if (desc.contains("delete") || desc.contains("backspace")) {
                iconType = CouiVectorIcons.ICON_BACKSPACE;
                sizeDp = 26.5f; // +4% larger Backspace icon
                // Visually center inside the narrower Backspace keycap (inset.left has +5.3dp extra gap)
                img.setTranslationX(2.65f * density);
            } else {
                // Fallback identification for bottom-row Emoji key (.keytop.for-bottom-key without .dark)
                if (img.getParent() instanceof View parent) {
                    Object pt = parent.getTag();
                    if (pt instanceof String pTag
                            && pTag.equals(".keytop.for-bottom-key")
                            && img.getWidth() > 0 && img.getHeight() > 0) {
                        iconType = CouiVectorIcons.ICON_EMOJI;
                        sizeDp = 23.5f;
                    }
                }
            }
        }

        if (iconType == 0) return false;

        Drawable cur = img.getDrawable();
        if (cur instanceof CouiVectorIcons.CouiIconDrawable existing && existing.getIconType() == iconType) {
            existing.setIconColor(iconColor);
            img.clearColorFilter();
            img.setImageTintList(null);
            return true;
        }

        if (!state.replacedIconDrawables.containsKey(img)) {
            state.replacedIconDrawables.put(img, cur);
        }
        if (!state.originalImageTints.containsKey(img)) {
            state.originalImageTints.put(img, img.getImageTintList());
        }
        CouiVectorIcons.CouiIconDrawable replacement = CouiVectorIcons.create(iconType, density, iconColor, sizeDp);
        img.clearColorFilter();
        img.setImageTintList(null);
        img.setImageDrawable(replacement);
        return true;
    }

    private static boolean isActiveVoiceMicButton(ImageView img, String tag, String desc) {
        if (tag.contains(".for-sticky-mic")
                || desc.contains("pause")
                || desc.contains("stop")
                || desc.contains("listening")) {
            return true;
        }
        View cur = img;
        for (int depth = 0; depth < 3 && cur != null; depth++) {
            if (cur.getParent() instanceof ViewGroup parent) {
                Object pt = parent.getTag();
                if (pt instanceof String ps && ps.contains(".for-sticky-mic")) {
                    return true;
                }
                for (int i = 0, c = parent.getChildCount(); i < c; i++) {
                    View sib = parent.getChildAt(i);
                    if (sib.getVisibility() != View.VISIBLE) continue;
                    Object st = sib.getTag();
                    if (st instanceof String s && (s.contains(".for-sticky-mic")
                            || s.contains(".voice-active-mic-circle")
                            || s.contains(".for-voice-ring")
                            || s.contains(".for-voice-animation"))) {
                        return true;
                    }
                }
                cur = parent;
            } else {
                break;
            }
        }
        return false;
    }

    private static boolean isNavBackIcon(ImageView img) {
        if (img.getParent() instanceof View parent) {
            Object pTag = parent.getTag();
            if (pTag instanceof String s
                    && (s.startsWith(".nav_back_key") || s.startsWith(".writing-tools-back-button"))) {
                String desc = resolveKeyContentDescription(img);
                if (desc.isEmpty() || desc.contains("back") || desc.contains("close")
                        || desc.contains("return") || desc.contains("exit")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String resolveKeyContentDescription(View view) {
        View cur = view;
        for (int depth = 0; depth < 3 && cur != null; depth++) {
            CharSequence cd = cur.getContentDescription();
            if (cd != null && cd.length() > 0) {
                return cd.toString().toLowerCase(Locale.US);
            }
            if (cur.getParent() instanceof View parent) {
                cur = parent;
            } else {
                break;
            }
        }
        return "";
    }

    private static boolean isBackgroundOrBorderImageView(
            ImageView img,
            boolean isKeyBgTarget,
            String tag,
            boolean isSpaceBar) {
        Drawable d = img.getDrawable();
        if (d == null || d instanceof CouiActionKeyDrawable || d instanceof CouiGlassKeyDrawable) {
            return true;
        }
        if (tag.contains(".background-icon") || tag.contains(".space_bar") || tag.contains(".keytop")
                || tag.contains(".for-voice-animation") || tag.contains(".for-voice-ring")) {
            return true;
        }
        if (isKeyBgTarget && !tag.contains(".icon")) {
            return true;
        }
        if (isSpaceBar && img.getHeight() > 0 && img.getWidth() > img.getHeight() * 1.6f) {
            return true;
        }
        return false;
    }

    private static void styleHeaderDescendants(
            View view,
            boolean forceTextColors,
            boolean oppoIconsEnabled,
            boolean writingToolsGradient,
            boolean lettersUppercase,
            Typeface keyTypeface,
            int primaryColor,
            int secondaryColor,
            float density,
            SessionState state) {
        if (view == null || view.getVisibility() != View.VISIBLE || ZBoardUndoThemeHelper.isEmojiOrMediaView(view)) return;
        Object rawTag = view.getTag();
        String tag = rawTag instanceof String s ? s : "";
        if (com.zboard.extension.rambler.ZBoardRamblerOverlay.OVERLAY_TAG.equals(tag)) return;
        if (tag.contains(".for-action-key")) return;
        if (view instanceof TextView tv) {
            if (keyTypeface != null) {
                applyKeyTypeface(tv, keyTypeface, state);
            }
            if (forceTextColors) {
                if (!state.originalTextColors.containsKey(tv)) {
                    state.originalTextColors.put(tv, tv.getTextColors());
                }
                tv.setTextColor(primaryColor);
            }
        } else if (view instanceof ImageView img) {
            if ((oppoIconsEnabled || writingToolsGradient)
                    && tryApplyOppoIcon(img, tag, primaryColor, oppoIconsEnabled,
                    writingToolsGradient, lettersUppercase, density, state)) {
                return;
            }
            if (forceTextColors && !isBackgroundOrBorderImageView(img, false, tag, false)) {
                if (!state.originalImageTints.containsKey(img)) {
                    state.originalImageTints.put(img, img.getImageTintList());
                }
                img.setImageTintList(ColorStateList.valueOf(primaryColor));
                img.setColorFilter(primaryColor, PorterDuff.Mode.SRC_IN);
            }
        } else if (view instanceof ViewGroup group) {
            for (int i = 0, c = group.getChildCount(); i < c; i++) {
                styleHeaderDescendants(group.getChildAt(i), forceTextColors, oppoIconsEnabled,
                        writingToolsGradient, lettersUppercase, keyTypeface, primaryColor,
                        secondaryColor, density, state);
            }
        }
    }

    private static void restoreTintedViews(SessionState state) {
        if (!state.originalTextColors.isEmpty()) {
            for (Map.Entry<TextView, ColorStateList> e : state.originalTextColors.entrySet()) {
                try {
                    if (e.getValue() != null) {
                        e.getKey().setTextColor(e.getValue());
                    }
                } catch (Throwable ignored) {
                }
            }
            state.originalTextColors.clear();
        }
        if (!state.originalImageTints.isEmpty()) {
            for (Map.Entry<ImageView, ColorStateList> e : state.originalImageTints.entrySet()) {
                try {
                    ImageView img = e.getKey();
                    if (!(img.getDrawable() instanceof CouiVectorIcons.CouiIconDrawable)) {
                        img.clearColorFilter();
                        img.setImageTintList(e.getValue());
                    }
                } catch (Throwable ignored) {
                }
            }
            state.originalImageTints.clear();
        }
    }

    private static void restoreCustomIcons(SessionState state) {
        if (!state.replacedIconDrawables.isEmpty()) {
            for (Map.Entry<ImageView, Drawable> e : state.replacedIconDrawables.entrySet()) {
                try {
                    e.getKey().setTranslationX(0f);
                    e.getKey().setImageDrawable(e.getValue());
                } catch (Throwable ignored) {
                }
            }
            state.replacedIconDrawables.clear();
        }
    }

    private static void restoreTypefaces(SessionState state) {
        if (!state.originalTypefaces.isEmpty()) {
            for (Map.Entry<TextView, Typeface> e : state.originalTypefaces.entrySet()) {
                try {
                    e.getKey().setTypeface(e.getValue());
                } catch (Throwable ignored) {
                }
            }
            state.originalTypefaces.clear();
        }
    }

    private static Rect extractVisualInset(Drawable drawable, int role, float density) {
        Rect out = new Rect();
        Drawable cur = drawable;
        for (int depth = 0; depth < 8 && cur != null; depth++) {
            if (cur instanceof InsetDrawable inset) {
                Rect pad = new Rect();
                if (inset.getPadding(pad)) {
                    out.left += pad.left;
                    out.top += pad.top;
                    out.right += pad.right;
                    out.bottom += pad.bottom;
                }
                cur = inset.getDrawable();
            } else if (cur instanceof StateListDrawable sld) {
                cur = sld.getCurrent();
            } else if (cur instanceof RippleDrawable ripple) {
                Drawable bg = ripple.findDrawableByLayerId(android.R.id.background);
                if (bg == null || bg == cur) break;
                cur = bg;
            } else if (cur instanceof DrawableWrapper wrapper) {
                cur = wrapper.getDrawable();
            } else {
                break;
            }
        }
        if (role == CouiGlassKeyDrawable.ROLE_CIRCLE_PILL && out.isEmpty()) {
            int p = Math.round(0.5f * density);
            out.set(p, p, p, p);
        }
        return out;
    }

    private static View findKeyboardRoot(View scope) {
        View docked = findVisibleByTag(scope, DOCKED_ROOT_TAG);
        return docked != null ? docked : findVisibleByTag(scope, FLOATING_ROOT_TAG);
    }

    private static View findVisibleByTag(View view, String expectedTag) {
        if (view == null) return null;
        if (expectedTag.equals(view.getTag())
                && view.getVisibility() == View.VISIBLE
                && view.getWidth() > 0 && view.getHeight() > 0) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0, c = group.getChildCount(); i < c; i++) {
                View match = findVisibleByTag(group.getChildAt(i), expectedTag);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static void scheduleHideGrace(View inputView, SessionState state) {
        state.hiding = true;
        cancelPendingCleanup(state);
        float scale = 1f;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                scale = android.animation.ValueAnimator.getDurationScale();
            }
        } catch (Throwable ignored) {
        }
        long delay = scale <= 0f ? 0L : Math.round(HIDE_GRACE_MS * scale);
        Runnable cleanup = () -> {
            state.hideCleanup = null;
            if (state.hiding) {
                detachPreDraw(state);
            }
        };
        state.hideCleanup = cleanup;
        if (delay <= 0L) {
            cleanup.run();
        } else {
            inputView.postDelayed(cleanup, delay);
        }
    }

    private static void cancelPendingCleanup(SessionState state) {
        if (state.hideCleanup != null && state.observedInputView != null) {
            state.observedInputView.removeCallbacks(state.hideCleanup);
        }
        state.hideCleanup = null;
    }

    private static void detachPreDraw(SessionState state) {
        if (state.vto != null) {
            try {
                if (state.vto.isAlive()) {
                    if (state.preDrawListener != null) {
                        state.vto.removeOnPreDrawListener(state.preDrawListener);
                    }
                    if (state.globalLayoutListener != null) {
                        state.vto.removeOnGlobalLayoutListener(state.globalLayoutListener);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        state.vto = null;
        state.preDrawListener = null;
        state.globalLayoutListener = null;
    }

    private static void restoreAllVisuals(SessionState state) {
        DampedSpringEngine.get().resetAll();
        removeBarLayoutListener(state);
        state.blurController.clearAll();

        for (Map.Entry<View, Rect> e : state.originalPaddings.entrySet()) {
            try {
                Rect r = e.getValue();
                e.getKey().setPadding(r.left, r.top, r.right, r.bottom);
            } catch (Throwable ignored) {
            }
        }
        state.originalPaddings.clear();

        for (Map.Entry<View, Drawable> e : state.originalSurfaceBackgrounds.entrySet()) {
            try {
                e.getKey().setBackground(e.getValue());
            } catch (Throwable ignored) {
            }
        }
        state.originalSurfaceBackgrounds.clear();

        for (Map.Entry<View, Drawable> e : state.replacedBackgrounds.entrySet()) {
            try {
                e.getKey().setBackground(e.getValue());
            } catch (Throwable ignored) {
            }
        }
        state.replacedBackgrounds.clear();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            for (Map.Entry<View, Drawable> e : state.replacedForegrounds.entrySet()) {
                try {
                    e.getKey().setForeground(e.getValue());
                } catch (Throwable ignored) {
                }
            }
        }
        state.replacedForegrounds.clear();

        for (Map.Entry<ImageView, Drawable> e : state.replacedImageDrawables.entrySet()) {
            try {
                e.getKey().setImageDrawable(e.getValue());
            } catch (Throwable ignored) {
            }
        }
        state.replacedImageDrawables.clear();

        for (Map.Entry<View, Float> e : state.originalAlphas.entrySet()) {
            try {
                e.getKey().setAlpha(e.getValue());
            } catch (Throwable ignored) {
            }
        }
        state.originalAlphas.clear();

        for (Map.Entry<View, ColorStateList> e : state.originalBackgroundTints.entrySet()) {
            try {
                e.getKey().setBackgroundTintList(e.getValue());
            } catch (Throwable ignored) {
            }
        }
        state.originalBackgroundTints.clear();

        for (TextView tv : state.subLabelViews.keySet()) {
            try {
                tv.setAlpha(1f);
            } catch (Throwable ignored) {
            }
        }
        state.subLabelViews.clear();

        for (Map.Entry<TextView, Float> e : state.originalTextSizes.entrySet()) {
            try {
                e.getKey().setTextSize(TypedValue.COMPLEX_UNIT_PX, e.getValue());
            } catch (Throwable ignored) {
            }
        }
        state.originalTextSizes.clear();

        restoreCustomIcons(state);
        restoreTypefaces(state);
        restoreTintedViews(state);

        state.tintCanary = null;
        state.iconTintCanary = null;
        state.micIconCanary = null;
        state.spacebarView = null;
        state.entryIconCanary = null;
        state.shiftIconCanary = null;
        state.actionIconCanary = null;
        state.letterCaseCanary = null;
        state.appliedLettersUppercase = false;
        state.targets.clear();
        state.wrapperClearTargets.clear();
        state.bodyAreas.clear();
    }

    private static void applyEmojiTypefaceRecursive(View view, Typeface emojiTf, SessionState state) {
        if (view == null || emojiTf == null || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof TextView tv) {
            CharSequence cs = tv.getText();
            if (cs != null && cs.length() > 0 && containsEmojiCodepoint(cs)) {
                if (!state.originalTypefaces.containsKey(tv)) {
                    state.originalTypefaces.put(tv, tv.getTypeface());
                }
                if (tv.getTypeface() != emojiTf) {
                    tv.setTypeface(emojiTf);
                }
            }
            return;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0, c = vg.getChildCount(); i < c; i++) {
                applyEmojiTypefaceRecursive(vg.getChildAt(i), emojiTf, state);
            }
        }
    }

    private static boolean containsEmojiCodepoint(CharSequence cs) {
        for (int i = 0, n = cs.length(); i < n; ) {
            int cp = Character.codePointAt(cs, i);
            if (cp >= 0x1F000 || (cp >= 0x2600 && cp <= 0x27BF)) {
                return true;
            }
            i += Character.charCount(cp);
        }
        return false;
    }

    private static void teardownSession(View inputView, SessionState state) {
        cancelPendingCleanup(state);
        detachPreDraw(state);
        state.blurController.clearWindowSwitchTransition();
        if (inputView != null && state.layoutListener != null) {
            try {
                inputView.removeOnLayoutChangeListener(state.layoutListener);
            } catch (Throwable ignored) {
            }
            state.layoutListener = null;
        }
        restoreAllVisuals(state);
    }

    private static final class TaggedTarget {
        final WeakReference<View> view;
        final String tag;
        final int kind;

        TaggedTarget(View view, String tag, int kind) {
            this.view = new WeakReference<>(view);
            this.tag = tag;
            this.kind = kind;
        }
    }

    private static final class SessionState {
        final ZBoardBlurController blurController = new ZBoardBlurController();
        final int[] aiColorBuf = new int[4];
        final List<TaggedTarget> targets = new ArrayList<>(64);
        final List<WeakReference<View>> wrapperClearTargets = new ArrayList<>(8);
        final List<WeakReference<View>> bodyAreas = new ArrayList<>(4);
        final Map<View, Rect> originalPaddings = new IdentityHashMap<>();
        final Map<View, Float> originalAlphas = new IdentityHashMap<>();
        final Map<View, ColorStateList> originalBackgroundTints = new IdentityHashMap<>();
        final Map<View, Drawable> originalSurfaceBackgrounds = new IdentityHashMap<>();
        final Map<View, Drawable> replacedBackgrounds = new IdentityHashMap<>();
        final Map<View, Drawable> replacedForegrounds = new IdentityHashMap<>();
        final Map<ImageView, Drawable> replacedImageDrawables = new IdentityHashMap<>();
        final Map<ImageView, Drawable> replacedIconDrawables = new IdentityHashMap<>();
        final Map<TextView, ColorStateList> originalTextColors = new IdentityHashMap<>();
        final Map<ImageView, ColorStateList> originalImageTints = new IdentityHashMap<>();
        final Map<TextView, Typeface> originalTypefaces = new IdentityHashMap<>();
        final Map<TextView, Float> originalTextSizes = new IdentityHashMap<>();
        final Map<TextView, Boolean> subLabelViews = new IdentityHashMap<>();

        View observedInputView;
        ViewGroup observedBar;
        View.OnLayoutChangeListener barLayoutListener;
        WeakReference<ViewGroup> accessPointsBar;
        WeakReference<View> mainHeaderArea;

        ViewTreeObserver vto;
        ViewTreeObserver.OnPreDrawListener preDrawListener;
        ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener;
        View.OnLayoutChangeListener layoutListener;
        WeakReference<View> keyboardRoot;
        WeakReference<TextView> tintCanary;
        WeakReference<ImageView> iconTintCanary;
        WeakReference<ImageView> micIconCanary;
        WeakReference<View> spacebarView;
        WeakReference<ImageView> entryIconCanary;
        WeakReference<ImageView> shiftIconCanary;
        WeakReference<ImageView> actionIconCanary;
        WeakReference<TextView> letterCaseCanary;

        boolean structureDirty = true;
        boolean hiding;
        boolean wasApplied;
        boolean appliedLettersUppercase;
        Runnable hideCleanup;

        int appliedConfigVersion = -1;
        boolean appliedDark;
        int appliedTier = -1;
        int appliedAccent;
        int appliedEnterMode = -1;
        int appliedSidePaddingDp = -1;
        int appliedFontScalePct = -1;
        int appliedRootW = -1;
        int appliedRootH = -1;
        int lastBodyIdentitySignature = 0;
        long lastGlobalLayoutDirtyMs = 0L;
    }
}
