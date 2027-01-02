package dev.jason.gboardpatches.extension.liquidglass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableContainer;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.VibrationAttributes;
import android.os.Vibrator;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.text.Layout;
import android.text.TextUtils;
import android.util.SparseArray;
import android.view.HapticFeedbackConstants;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Applies Liquid Glass keycaps directly on SoftKeyView, repositions secondary hint labels
 * inside each glass cap, and reconciles Gboard skin refreshes before draw.
 */
public final class GboardLiquidGlassRuntime {
    private static final String CANDIDATES_AREA_TAG = ".candidates-area";
    private static final String CANDIDATE_KEY_TAG = ".for-candidate-key";
    private static final String CLIPBOARD_ITEM_TAG = ".keyboard-clipboard-item";
    private static final String ACCESS_POINT_BAR_BG_TAG = ".access-point-bar-item-ripple-background";
    private static final String ACCESS_POINT_ITEM_BG_TAG = ".access-point-item-background";
    private static final String BACKGROUND_ICON_TAG = ".background-icon";
    private static final String ACTION_KEY_BG_TAG = ".background-icon.for-action-key";
    private static final String SPACE_BAR_TAG = ".space_bar";
    private static final String KEYTOP_TAG = ".keytop";
    private static final String MIC_BG_TAG = ".background-icon.for-mic";
    private static final String MENU_ICON_TAG = ".access-point-menu-icon";
    private static final String MENU_ENTRY_ICON_TAG = ".access-point-entry-menu-icon";
    private static final String SIDE_FRAME_TAG = ".side-frame-button";

    private static final long CONFIG_CACHE_TTL_MS = 250L;
    private static final long PERIODIC_RECONCILE_INTERVAL_MS = 250L;
    private static final int DARK_ICON_TINT = 0xFFF1F3F4;
    private static final int LIGHT_ICON_TINT = 0xFF1F2329;
    private static final PorterDuffColorFilter DARK_ICON_FILTER =
            new PorterDuffColorFilter(DARK_ICON_TINT, PorterDuff.Mode.SRC_IN);
    private static final PorterDuffColorFilter LIGHT_ICON_FILTER =
            new PorterDuffColorFilter(LIGHT_ICON_TINT, PorterDuff.Mode.SRC_IN);

    private static final Map<View, Drawable> SAVED_ORIGINAL_BACKGROUNDS = new WeakHashMap<>();
    private static final Map<View, Drawable> SAVED_ORIGINAL_FOREGROUNDS = new WeakHashMap<>();
    private static final Map<ImageView, Drawable> SAVED_ORIGINAL_IMAGE_DRAWABLES = new WeakHashMap<>();
    private static final Map<ImageView, ColorFilter> SAVED_ORIGINAL_IMAGE_FILTERS = new WeakHashMap<>();
    private static final Map<View, HintSig> SAVED_HINT_SIGS = new WeakHashMap<>();
    private static final Map<TextView, ColorStateList> SAVED_HINT_COLORS = new WeakHashMap<>();
    private static final Map<View, Boolean> TRACKED_SOFT_KEYS = new WeakHashMap<>();
    private static final Map<View, Boolean> TRACKED_EXTRA_VIEWS = new WeakHashMap<>();
    private static final Map<TextView, String> CENTERED_CAND_SIG = new WeakHashMap<>();
    private static final Map<TextView, Float> CENTERED_CAND_TY = new WeakHashMap<>();
    private static final Map<View, RootWatcher> WATCHED_ROOTS = new WeakHashMap<>();

    private static Bitmap inkBitmap;

    private GboardLiquidGlassRuntime() {
    }

    private static final int[] TMP_BG_LOC = new int[2];
    private static final int[] TMP_KEY_LOC = new int[2];
    private static final RectF TMP_CAP_RECT = new RectF();
    private static final SparseArray<View> DOWN_KEYS = new SparseArray<>();
    private static final SparseArray<float[]> DOWN_META = new SparseArray<>();
    private static View activeTouchRoot;
    private static Vibrator cachedVibrator;
    private static Boolean cachedPrimitivesReady;

    /** Called from IME onWindowShown / onInputViewStarted to re-arm watchers while visible. */
    public static void onWindowShown(Object receiver) {
        try {
            for (RootWatcher watcher : WATCHED_ROOTS.values()) {
                if (watcher != null) {
                    watcher.onWindowShown();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Called from IME onWindowHidden to immediately stop sensors, Choreographer loops,
     * animations, and ViewTreeObserver listeners while the keyboard is hidden.
     */
    public static void onWindowHidden(Object receiver) {
        try {
            Context ctx = receiver instanceof Context c ? c : null;
            DOWN_KEYS.clear();
            DOWN_META.clear();
            activeTouchRoot = null;
            GboardLiquidGlassGoo.cancel(null);
            GboardLiquidGlassShader.stopAllTiltLight(ctx);
            GboardLiquidGlassAiGlow.stopImmediately();
            GboardLiquidGlassPopup.onWindowHidden();
            for (View key : TRACKED_SOFT_KEYS.keySet()) {
                if (key != null && key.getBackground() instanceof GboardLiquidGlassKeyDrawable glass) {
                    glass.stopAnimations();
                }
            }
            for (RootWatcher watcher : WATCHED_ROOTS.values()) {
                if (watcher != null) {
                    watcher.onWindowHidden();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onWindowTouch(Object imsObj, MotionEvent ev) {
        if (ev == null) return;
        try {
            View root = resolveActiveTouchRoot(ev);
            if (root == null) return;
            Context context = root.getContext();
            if (context == null) return;
            RootWatcher watcher = WATCHED_ROOTS.get(root);
            ConfigSnapshot cfg = watcher != null
                    ? watcher.getConfig(context)
                    : readConfigSnapshot(context);
            if (!cfg.enabled || !cfg.jellyEnabled) {
                if (DOWN_KEYS.size() > 0) {
                    DOWN_KEYS.clear();
                    GboardLiquidGlassGoo.cancel(root);
                }
                return;
            }
            if (!cfg.jellyEnabled && GboardLiquidGlassGoo.owns(activeTouchRoot)) {
                GboardLiquidGlassGoo.cancel(root);
            }
            float dispFactor = cfg.dispPct / 100f;
            float refractionFactor = Math.max(0f, cfg.refractionPct / 30f);
            float squishFactor = Math.max(0f, cfg.squishPct / 60f);
            int[] rootLoc = new int[2];
            root.getLocationOnScreen(rootLoc);
            float rawDeltaX = ev.getRawX() - ev.getX();
            float rawDeltaY = ev.getRawY() - ev.getY();
            int action = ev.getActionMasked();
            int idx = ev.getActionIndex();
            int id = ev.getPointerId(idx);

            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                float rx = (ev.getX(idx) + rawDeltaX) - rootLoc[0];
                float ry = (ev.getY(idx) + rawDeltaY) - rootLoc[1];
                View k = findSoftKeyAt(root, rx, ry);
                if (action == MotionEvent.ACTION_DOWN) {
                    for (int i = 0; i < DOWN_KEYS.size(); i++) {
                        View old = DOWN_KEYS.valueAt(i);
                        if (old != null && old != k) {
                            GboardLiquidGlassGoo.up(old);
                        }
                    }
                    DOWN_KEYS.clear();
                    activeTouchRoot = root;
                }
                View prev = DOWN_KEYS.get(id);
                if (prev != null && prev != k) {
                    GboardLiquidGlassGoo.up(prev);
                }
                DOWN_KEYS.put(id, k);
                DOWN_META.put(id, new float[]{ev.getX(idx), ev.getY(idx), SystemClock.uptimeMillis()});
                if (k != null && cfg.jellyEnabled && !isNoGooKey(k)) {
                    GboardLiquidGlassGoo.down(root, k, rx, ry, cfg.lensEnabled, dispFactor,
                            refractionFactor, squishFactor);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
                View k = DOWN_KEYS.get(id);
                float[] meta = DOWN_META.get(id);
                DOWN_KEYS.remove(id);
                DOWN_META.remove(id);
                if (k != null) {
                    if (cfg.jellyEnabled && !isNoGooKey(k)) {
                        GboardLiquidGlassGoo.up(k);
                    }
                }
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (cfg.jellyEnabled) {
                    View touchRoot = activeTouchRoot != null && activeTouchRoot.isAttachedToWindow()
                            ? activeTouchRoot : root;
                    int[] tLoc = new int[2];
                    touchRoot.getLocationOnScreen(tLoc);
                    for (int i = 0; i < ev.getPointerCount(); i++) {
                        View k = DOWN_KEYS.get(ev.getPointerId(i));
                        if (k != null) {
                            float rx = (ev.getX(i) + rawDeltaX) - tLoc[0];
                            float ry = (ev.getY(i) + rawDeltaY) - tLoc[1];
                            GboardLiquidGlassGoo.move(touchRoot, k, rx, ry, cfg.lensEnabled, dispFactor,
                                    refractionFactor, squishFactor);
                        }
                    }
                }
            } else if (action == MotionEvent.ACTION_CANCEL) {
                for (int i = 0; i < DOWN_KEYS.size(); i++) {
                    View k = DOWN_KEYS.valueAt(i);
                    if (k != null) {
                        GboardLiquidGlassGoo.up(k);
                    }
                }
                DOWN_KEYS.clear();
                DOWN_META.clear();
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean isCleanTapRelease(View root, MotionEvent ev, int idx, float[] meta) {
        if (meta == null) return true;
        long held = SystemClock.uptimeMillis() - (long) meta[2];
        if (held > 450L) return false;
        float dx = ev.getX(idx) - meta[0];
        float dy = ev.getY(idx) - meta[1];
        float slop = 24f * root.getResources().getDisplayMetrics().density;
        return (dx * dx + dy * dy) <= (slop * slop);
    }

    private static void performReleaseClick(View key, int strengthPct) {
        try {
            Context ctx = key.getContext();
            if (ctx != null) {
                if (cachedVibrator == null) {
                    cachedVibrator = (Vibrator) ctx.getApplicationContext()
                            .getSystemService(Context.VIBRATOR_SERVICE);
                }
                if (cachedVibrator != null && cachedVibrator.hasVibrator()) {
                    float t = Math.max(0.10f, Math.min(1.0f, strengthPct / 100f));
                    VibrationEffect effect = null;
                    if (Build.VERSION.SDK_INT >= 30
                            && cachedVibrator.areAllPrimitivesSupported(
                                    VibrationEffect.Composition.PRIMITIVE_TICK)) {
                        effect = VibrationEffect.startComposition()
                                .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, t)
                                .compose();
                    } else if (Build.VERSION.SDK_INT >= 29) {
                        int id = strengthPct <= 70
                                ? VibrationEffect.EFFECT_TICK
                                : VibrationEffect.EFFECT_CLICK;
                        effect = VibrationEffect.createPredefined(id);
                    }
                    if (effect == null) {
                        long durationMs = 4L + Math.round(t * 6f);
                        int amplitude = Math.max(25, Math.min(220, Math.round(25f + t * 195f)));
                        effect = VibrationEffect.createOneShot(durationMs, amplitude);
                    }
                    if (Build.VERSION.SDK_INT >= 33) {
                        VibrationAttributes attrs = new VibrationAttributes.Builder()
                                .setUsage(VibrationAttributes.USAGE_TOUCH)
                                .build();
                        cachedVibrator.vibrate(effect, attrs);
                    } else {
                        cachedVibrator.vibrate(effect);
                    }
                    return;
                }
            }
            key.performHapticFeedback(
                    HapticFeedbackConstants.KEYBOARD_TAP,
                    HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
                            | HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
        } catch (Throwable ignored) {
        }
    }

    private static View resolveActiveTouchRoot(MotionEvent ev) {
        float rawX = ev.getRawX();
        float rawY = ev.getRawY();
        View fallback = null;
        int[] loc = new int[2];
        for (View root : WATCHED_ROOTS.keySet()) {
            if (root == null || !root.isAttachedToWindow() || !root.isShown()
                    || root.getWidth() <= 0 || root.getHeight() <= 0) {
                continue;
            }
            if (fallback == null) fallback = root;
            root.getLocationOnScreen(loc);
            if (rawX >= loc[0] && rawY >= loc[1]
                    && rawX <= loc[0] + root.getWidth()
                    && rawY <= loc[1] + root.getHeight()) {
                return root;
            }
        }
        return activeTouchRoot != null && activeTouchRoot.isAttachedToWindow() ? activeTouchRoot : fallback;
    }

    private static View findSoftKeyAt(View root, float xInRoot, float yInRoot) {
        for (View k : TRACKED_SOFT_KEYS.keySet()) {
            if (k == null || k.getRootView() != root || !k.isShown()
                    || k.getWidth() <= 0 || k.getHeight() <= 0
                    || isNoGooKey(k) || isCandidateKey(k)
                    || !(k.getBackground() instanceof GboardLiquidGlassKeyDrawable)) {
                continue;
            }
            float[] p = GboardLiquidGlassGoo.local(root, k, xInRoot, yInRoot);
            if (p[0] >= 0f && p[0] <= k.getWidth() && p[1] >= 0f && p[1] <= k.getHeight()) {
                return k;
            }
        }
        return null;
    }

    public static boolean appendVisibleKeyCapsToPath(View bgTarget, Path outPath) {
        if (bgTarget == null || outPath == null || TRACKED_SOFT_KEYS.isEmpty()) {
            return false;
        }
        boolean added = false;
        try {
            bgTarget.getLocationInWindow(TMP_BG_LOC);
            View targetRoot = bgTarget.getRootView();
            for (View key : TRACKED_SOFT_KEYS.keySet()) {
                if (key == null
                        || !key.isShown()
                        || !key.isAttachedToWindow()
                        || key.getRootView() != targetRoot
                        || key.getWidth() <= 0
                        || key.getHeight() <= 0
                        || isCandidateKey(key)
                        || isInHeader(key)) {
                    continue;
                }
                Drawable bg = key.getBackground();
                if (!(bg instanceof GboardLiquidGlassKeyDrawable glass)) {
                    continue;
                }
                RectF cap = glass.getCapRect();
                if (cap == null || cap.isEmpty()) {
                    continue;
                }
                key.getLocationInWindow(TMP_KEY_LOC);
                float dx = TMP_KEY_LOC[0] - TMP_BG_LOC[0];
                float dy = TMP_KEY_LOC[1] - TMP_BG_LOC[1];
                TMP_CAP_RECT.set(cap.left + dx, cap.top + dy, cap.right + dx, cap.bottom + dy);
                float r = glass.getCornerRadius();
                outPath.addRoundRect(TMP_CAP_RECT, r, r, Path.Direction.CW);
                added = true;
            }
        } catch (Throwable ignored) {
            return false;
        }
        return added;
    }

    public static void onPopupAttached(View popupView) {
        GboardLiquidGlassPopup.onPopupAttached(popupView);
    }

    public static void afterSoftKeyBind(View softKeyView) {
        if (softKeyView == null) return;
        try {
            Context context = softKeyView.getContext();
            if (context == null) return;
            View root = softKeyView.getRootView();
            RootWatcher watcher = root != null ? WATCHED_ROOTS.get(root) : null;
            ConfigSnapshot cfg = watcher != null
                    ? watcher.getConfig(context)
                    : readConfigSnapshot(context);
            if (!cfg.enabled) {
                if (softKeyView.getBackground() instanceof GboardLiquidGlassKeyDrawable
                        || SAVED_ORIGINAL_BACKGROUNDS.containsKey(softKeyView)) {
                    restoreSoftKey(softKeyView);
                }
                if (cfg.translateGlow && root != null) {
                    ensureRootWatcher(softKeyView);
                }
                return;
            }
            TRACKED_SOFT_KEYS.put(softKeyView, Boolean.TRUE);
            watcher = ensureRootWatcher(softKeyView);
            if (watcher != null) {
                watcher.markKeyBound();
            }
            if (isExcludedContainer(softKeyView)) {
                restoreSoftKey(softKeyView);
                return;
            }
            boolean hintsOn = watcher != null && watcher.hintsOn;
            float stdKeyW = watcher != null ? watcher.stdKeyW : 0f;
            reconcileSoftKey(softKeyView, context, cfg, isDarkTheme(context, softKeyView), hintsOn, stdKeyW);
        } catch (Throwable ignored) {
            // Visual key styling must never disrupt typing or key binding.
        }
    }

    private static void reconcileSoftKey(
            View softKeyView,
            Context context,
            ConfigSnapshot cfg,
            boolean dark,
            boolean hintsOn,
            float stdKeyW) {
        boolean clipboardItem = isClipboardItem(softKeyView);
        boolean accessPointItem = !clipboardItem && isAccessPointItem(softKeyView);
        boolean candidateKey = !clipboardItem && !accessPointItem && isCandidateKey(softKeyView);
        boolean wideHeader = !clipboardItem && !accessPointItem && !candidateKey
                && isInHeader(softKeyView) && isWideHeaderKey(softKeyView);
        if (wideHeader) {
            if (softKeyView.getBackground() instanceof GboardLiquidGlassKeyDrawable oldGlass) {
                oldGlass.detach();
                softKeyView.setBackground(SAVED_ORIGINAL_BACKGROUNDS.get(softKeyView));
            }
            stripKeyForeground(softKeyView);
            return;
        }
        Target target = (candidateKey || clipboardItem)
                ? new Target(softKeyView, false, candidateKey)
                : resolveKeycapTarget(softKeyView, context);
        if (target == null) {
            return;
        }
        float dp = softKeyView.getResources().getDisplayMetrics().density;
        Drawable currentBg = softKeyView.getBackground();
        if (currentBg instanceof GboardLiquidGlassKeyDrawable existing
                && existing.matches(dark, target.actionKey, target.pillShape)
                && !hasPaintedForeground(softKeyView)
                && !hasPaintedInnerFills(softKeyView, context)) {
            existing.updateConfig(
                    cfg.edgePct, cfg.tintPct, cfg.dispPct,
                    cfg.lensEnabled && !clipboardItem && !accessPointItem,
                    cfg.jellyEnabled && !clipboardItem && !accessPointItem);
            existing.updateFineTune(cfg.thicknessPct, cfg.depthPct);
            existing.setHintsOn(hintsOn);
            existing.setDenseGrid(cfg.denseGrid);
            if (clipboardItem) {
                existing.setPanelMode(14f * dp);
            } else if (accessPointItem) {
                existing.setAccessPointItemMode(14f * dp);
            } else if (candidateKey) {
                reconcileCandidatePill(softKeyView, existing);
            } else {
                ensureHeaderIconContrast(softKeyView, target, dark);
                applyEdgeKeyWidth(softKeyView, existing, target, stdKeyW);
                nudgeMainContentY(softKeyView, target, dp);
                placeHintsIfNeeded(softKeyView, existing, target, hintsOn, dark);
            }
            GboardLiquidGlassShader.trackKey(softKeyView);
            return;
        }

        if (currentBg != null && !(currentBg instanceof GboardLiquidGlassKeyDrawable)) {
            SAVED_ORIGINAL_BACKGROUNDS.putIfAbsent(softKeyView, currentBg);
        } else if (currentBg == null && !SAVED_ORIGINAL_BACKGROUNDS.containsKey(softKeyView)) {
            SAVED_ORIGINAL_BACKGROUNDS.put(softKeyView, null);
        }

        stripKeyForeground(softKeyView);
        stripInnerFills(softKeyView, context);

        GboardLiquidGlassKeyDrawable drawable;
        if (currentBg instanceof GboardLiquidGlassKeyDrawable existing
                && existing.matches(dark, target.actionKey, target.pillShape)) {
            drawable = existing;
            drawable.updateConfig(
                    cfg.edgePct, cfg.tintPct, cfg.dispPct, cfg.lensEnabled, cfg.jellyEnabled);
        } else {
            if (currentBg instanceof GboardLiquidGlassKeyDrawable oldGlass) {
                oldGlass.detach();
            }
            drawable = new GboardLiquidGlassKeyDrawable(
                    softKeyView, softKeyView, dark, target.actionKey, target.pillShape,
                    cfg.edgePct, cfg.tintPct, cfg.dispPct,
                    cfg.lensEnabled && !clipboardItem && !accessPointItem,
                    cfg.jellyEnabled && !clipboardItem && !accessPointItem);
            softKeyView.setBackground(drawable);
        }
        drawable.updateFineTune(cfg.thicknessPct, cfg.depthPct);
        drawable.setHintsOn(hintsOn);
        drawable.setDenseGrid(cfg.denseGrid);
        if (clipboardItem) {
            drawable.setPanelMode(14f * dp);
        } else if (accessPointItem) {
            drawable.setAccessPointItemMode(14f * dp);
        } else if (candidateKey) {
            reconcileCandidatePill(softKeyView, drawable);
        } else {
            ensureHeaderIconContrast(softKeyView, target, dark);
            applyEdgeKeyWidth(softKeyView, drawable, target, stdKeyW);
            nudgeMainContentY(softKeyView, target, dp);
            placeHintsIfNeeded(softKeyView, drawable, target, hintsOn, dark);
        }
        GboardLiquidGlassShader.trackKey(softKeyView);
    }

    private static void applyEdgeKeyWidth(
            View softKeyView,
            GboardLiquidGlassKeyDrawable drawable,
            Target target,
            float stdKeyW) {
        if (target.pillShape || target.actionKey || softKeyView.getWidth() <= 0) {
            drawable.setHorizontalCapOverride(Float.NaN, Float.NaN);
            return;
        }
        float w = softKeyView.getWidth();
        float dp = softKeyView.getResources().getDisplayMetrics().density;
        float ix = Math.min(3.0f * dp, w * 0.08f);
        View host = findHostChild(softKeyView);
        if (host != null && host != softKeyView && host.getWidth() > 0 && host.getWidth() < w * 0.92f) {
            Rect hr = new Rect();
            host.getDrawingRect(hr);
            ((ViewGroup) softKeyView).offsetDescendantRectToMyCoords(host, hr);
            drawable.setHorizontalCapOverride(Math.max(0f, hr.left + ix), Math.min(w, hr.right - ix));
            return;
        }
        float left = ix;
        float right = w - ix;
        boolean overridden = false;
        if (stdKeyW > 0f && w > stdKeyW * 1.3f && singleLetter(softKeyView)) {
            float labelCx = mainLabelCenterX(softKeyView);
            if (!Float.isNaN(labelCx) && Math.abs(labelCx - w * 0.5f) > w * 0.12f) {
                float cw = stdKeyW - 2f * ix;
                if (cw > 8f * dp) {
                    left = Math.max(0f, Math.min(w - cw, labelCx - cw * 0.5f));
                    right = left + cw;
                    overridden = true;
                }
            }
        }
        if (softKeyView instanceof ViewGroup group) {
            TextView main = mainText(group);
            ArrayList<View> all = new ArrayList<>();
            collectAll(group, all);
            Rect vr = new Rect();
            for (int i = 0; i < all.size(); i++) {
                View v = all.get(i);
                if (!(v instanceof TextView t) || v == main || v.getVisibility() != View.VISIBLE || v.getWidth() == 0) {
                    continue;
                }
                if (t.getText() == null || t.getText().length() == 0 || t.getLayout() == null || t.getLayout().getLineCount() <= 0) {
                    continue;
                }
                Layout lay = t.getLayout();
                t.getDrawingRect(vr);
                group.offsetDescendantRectToMyCoords(t, vr);
                float x0 = vr.left + t.getTotalPaddingLeft() + lay.getLineLeft(0) - t.getScrollX();
                float x1 = vr.left + t.getTotalPaddingLeft() + lay.getLineRight(0) - t.getScrollX();
                float gLeft = Math.max(0f, x0 - 2.5f * dp);
                float gRight = Math.min(w, x1 + 2.5f * dp);
                if (gLeft < left) {
                    left = gLeft;
                    overridden = true;
                }
                if (gRight > right) {
                    right = gRight;
                    overridden = true;
                }
            }
        }
        if (overridden) {
            drawable.setHorizontalCapOverride(left, right);
        } else {
            drawable.setHorizontalCapOverride(Float.NaN, Float.NaN);
        }
    }

    private static void applyIconFilterIfNeeded(ImageView iv, boolean dark) {
        PorterDuffColorFilter target = dark ? DARK_ICON_FILTER : LIGHT_ICON_FILTER;
        if (iv.getColorFilter() == target) {
            return;
        }
        SAVED_ORIGINAL_IMAGE_FILTERS.putIfAbsent(iv, iv.getColorFilter());
        iv.setColorFilter(target);
    }

    private static void applyTextColorIfNeeded(TextView tv, int color) {
        if (tv.getCurrentTextColor() == color) {
            return;
        }
        SAVED_HINT_COLORS.putIfAbsent(tv, tv.getTextColors());
        tv.setTextColor(color);
    }

    private static void ensureHeaderIconContrast(View softKeyView, Target target, boolean dark) {
        if (!target.pillShape || !target.actionKey || !isInHeaderOrPanel(softKeyView)
                || !(softKeyView instanceof ViewGroup group)) {
            return;
        }
        ensureHeaderIconContrastInGroup(group, dark);
    }

    private static void ensureHeaderIconContrastInGroup(ViewGroup group, boolean dark) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View v = group.getChildAt(i);
            if (v instanceof ImageView iv && iv.getVisibility() == View.VISIBLE
                    && iv.getDrawable() != null && !isBackgroundIconImage(iv)) {
                applyIconFilterIfNeeded(iv, dark);
            } else if (v instanceof ViewGroup sub) {
                ensureHeaderIconContrastInGroup(sub, dark);
            }
        }
    }

    private static void nudgeMainContentY(View softKeyView, Target target, float dp) {
        if (target.pillShape || isInHeader(softKeyView) || !(softKeyView instanceof ViewGroup group)) {
            return;
        }
        TextView main = mainText(group);
        float textNudgeY = 3.0f * dp;
        float iconNudgeY = (main != null || target.actionKey) ? 3.0f * dp : 1.5f * dp;
        if (main != null && Math.abs(main.getTranslationY() - textNudgeY) > 0.25f) {
            main.setTranslationY(textNudgeY);
        }
        ArrayList<View> all = new ArrayList<>();
        collectAll(group, all);
        for (int i = 0; i < all.size(); i++) {
            View v = all.get(i);
            if (v instanceof ImageView iv && iv.getVisibility() == View.VISIBLE
                    && iv.getDrawable() != null && !isBackgroundIconImage(iv)) {
                if (Math.abs(iv.getTranslationY() - iconNudgeY) > 0.25f) {
                    iv.setTranslationY(iconNudgeY);
                }
            }
        }
    }

    private static void placeHintsIfNeeded(
            View softKeyView,
            GboardLiquidGlassKeyDrawable drawable,
            Target target,
            boolean hintsOn,
            boolean dark) {
        if (target.pillShape || !(softKeyView instanceof ViewGroup group)) return;
        RectF cap = drawable.getCapRect();
        if (cap == null || cap.isEmpty()) return;
        float radius = drawable.getCornerRadius();
        if (hintCurrent(softKeyView, cap, radius, hintsOn)) {
            return;
        }
        placeHints(group, cap, radius, hintsOn, dark);
    }

    private static void placeHints(ViewGroup key, RectF cap, float radius, boolean hintsOn, boolean dark) {
        float dp = key.getResources().getDisplayMetrics().density;
        boolean pending = false;
        try {
            TextView main = mainText(key);
            ArrayList<View> all = new ArrayList<>();
            collectAll(key, all);
            Rect vr = new Rect();
            float e = 2.0f * dp;
            float gap = 1.0f * dp;
            RectF letter = null;
            for (int i = 0; i < all.size(); i++) {
                View v = all.get(i);
                if (!(v instanceof TextView t) || v == main || v.getVisibility() != View.VISIBLE || v.getWidth() == 0) {
                    continue;
                }
                CharSequence text = t.getText();
                if (text == null || text.length() == 0) continue;
                if (t.getLayout() == null) {
                    pending = true;
                    continue;
                }
                RectF ink = glyphBox(key, t, vr);
                if (ink == null || ink.width() <= 0f || ink.height() <= 0f) continue;
                if (letter == null && main != null) {
                    letter = renderedInk(key, main);
                    if (letter == null) {
                        pending = true;
                        break;
                    }
                    letter.inset(-gap, -gap);
                }
                float l0 = cap.left + e;
                float t0 = cap.top + e;
                float r0 = cap.right - e;
                float rr = Math.max(0f, radius - e);
                float ax = (r0 - rr) + rr * 0.7071f - 0.5f * dp;
                float ay = (t0 + rr) - rr * 0.7071f + 0.5f * dp;
                float bestDx = ax - ink.right;
                float bestDy = ay - ink.top;
                float scale = 1.0f;
                float[] scales = {1.12f, 1.00f, 0.90f, 0.80f, 0.70f};
                for (float sc : scales) {
                    scale = sc;
                    float bx0 = ax - (ink.right - ink.left) * sc;
                    float by1 = ay + (ink.bottom - ink.top) * sc;
                    boolean hit = letter != null
                            && bx0 < letter.right && ax > letter.left
                            && ay < letter.bottom && by1 > letter.top;
                    if (!hit && bx0 >= l0) {
                        break;
                    }
                }
                t.setPivotX(ink.right - vr.left);
                t.setPivotY(ink.top - vr.top);
                if (Math.abs(t.getScaleX() - scale) > 0.01f) {
                    t.setScaleX(scale);
                    t.setScaleY(scale);
                }
                if (Math.abs(t.getTranslationX() - bestDx) > 0.5f) {
                    t.setTranslationX(bestDx);
                }
                if (Math.abs(t.getTranslationY() - bestDy) > 0.5f) {
                    t.setTranslationY(bestDy);
                }
                int curColor = t.getCurrentTextColor();
                int alpha = (curColor >>> 24) & 0xFF;
                if (alpha < 0xCC) {
                    SAVED_HINT_COLORS.putIfAbsent(t, t.getTextColors());
                    int boosted = (dark ? 0xD8FFFFFF : 0xCC000000);
                    t.setTextColor((boosted & 0xFF000000) | (curColor & 0x00FFFFFF));
                }
            }
        } catch (Throwable ignored) {
            pending = true;
        }
        HintSig prev = SAVED_HINT_SIGS.get(key);
        int tries = prev != null ? prev.tries : 0;
        if (pending && tries + 1 < 6) {
            HintSig retrySig = new HintSig(null, null, hintsOn, 0L, 0f, tries + 1);
            SAVED_HINT_SIGS.put(key, retrySig);
        } else {
            TextView main = mainText(key);
            CharSequence label = main != null ? main.getText() : null;
            SAVED_HINT_SIGS.put(key, new HintSig(
                    new RectF(cap),
                    label != null ? label.toString() : null,
                    hintsOn,
                    hintGeometrySignature(key, main),
                    radius,
                    0));
        }
    }

    private static boolean hintCurrent(View key, RectF cap, float radius, boolean hintsOn) {
        HintSig sig = SAVED_HINT_SIGS.get(key);
        if (sig == null || sig.cap == null) return false;
        if (sig.hintsOn != hintsOn || Math.abs(sig.radius - radius) > 0.25f) return false;
        if (!sig.cap.equals(cap)) return false;
        TextView main = mainText(key);
        CharSequence label = main != null ? main.getText() : null;
        return TextUtils.equals(sig.mainLabel, label)
                && sig.geometrySig == hintGeometrySignature(key, main);
    }

    private static long hintGeometrySignature(View v, TextView main) {
        long sig = v.getVisibility();
        if (v.getVisibility() != View.VISIBLE) return sig;
        sig = 31 * sig + v.getLeft();
        sig = 31 * sig + v.getTop();
        sig = 31 * sig + v.getWidth();
        sig = 31 * sig + v.getHeight();
        if (v instanceof TextView text) {
            sig = 31 * sig + (text == main ? 1 : 0);
            if (text == main) {
                sig = 31 * sig + Math.round(text.getTranslationY() * 10f);
            }
            sig = 31 * sig + Float.floatToIntBits(text.getTextSize());
            sig = 31 * sig + text.getTotalPaddingLeft();
            sig = 31 * sig + text.getTotalPaddingTop();
            sig = 31 * sig + text.getTotalPaddingBottom();
            sig = 31 * sig + text.getScrollX();
            sig = 31 * sig + text.getScrollY();
            CharSequence value = text.getText();
            if (text != main && value != null) {
                sig = 31 * sig + System.identityHashCode(text);
                for (int i = 0; i < value.length(); i++) {
                    sig = 31 * sig + value.charAt(i);
                }
            }
            Layout layout = text.getLayout();
            if (text != main && value != null && value.length() > 0 && layout != null && layout.getLineCount() > 0) {
                sig = 31 * sig + Float.floatToIntBits(layout.getLineLeft(0));
                sig = 31 * sig + Float.floatToIntBits(layout.getLineRight(0));
                sig = 31 * sig + layout.getLineBaseline(0);
            }
        } else if (v instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                sig = 31 * sig + hintGeometrySignature(group.getChildAt(i), main);
            }
        }
        return sig;
    }

    private static RectF glyphBox(ViewGroup key, TextView t, Rect tmp) {
        if (t == null || t.getLayout() == null || t.getText() == null || t.getText().length() == 0) {
            return null;
        }
        Layout lay = t.getLayout();
        if (lay.getLineCount() <= 0) return null;
        t.getDrawingRect(tmp);
        key.offsetDescendantRectToMyCoords(t, tmp);
        float ox = tmp.left + t.getTotalPaddingLeft() + lay.getLineLeft(0) - t.getScrollX();
        float base = tmp.top + t.getTotalPaddingTop() + lay.getLineBaseline(0) - t.getScrollY();
        CharSequence s = t.getText();
        int end = lay.getLineEnd(0);
        Rect ink = new Rect();
        t.getPaint().getTextBounds(s.toString(), 0, Math.max(1, Math.min(end, s.length())), ink);
        return new RectF(ox + ink.left, base + ink.top, ox + ink.right, base + ink.bottom);
    }

    private static RectF renderedInk(ViewGroup key, View label) {
        int w = label.getWidth();
        int h = label.getHeight();
        if (w <= 0 || h <= 0 || w > 2000 || h > 2000) return null;
        if (inkBitmap == null || inkBitmap.getWidth() < w || inkBitmap.getHeight() < h) {
            inkBitmap = Bitmap.createBitmap(Math.max(w, 160), Math.max(h, 200), Bitmap.Config.ARGB_8888);
        }
        inkBitmap.eraseColor(0);
        Canvas cv = new Canvas(inkBitmap);
        Drawable bg = label.getBackground();
        if (bg != null) label.setBackground(null);
        try {
            label.draw(cv);
        } finally {
            if (bg != null) label.setBackground(bg);
        }
        int minX = w;
        int minY = h;
        int maxX = -1;
        int maxY = -1;
        int[] row = new int[w];
        for (int y = 0; y < h; y++) {
            inkBitmap.getPixels(row, 0, w, 0, y, w, 1);
            for (int x = 0; x < w; x++) {
                if ((row[x] >>> 24) > 60) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < 0) return null;
        Rect pos = new Rect();
        label.getDrawingRect(pos);
        key.offsetDescendantRectToMyCoords(label, pos);
        float tx = label.getTranslationX();
        float ty = label.getTranslationY();
        return new RectF(pos.left + minX + tx, pos.top + minY + ty, pos.left + maxX + 1 + tx, pos.top + maxY + 1 + ty);
    }

    private static boolean detectHints(List<View> keys) {
        int seen = 0;
        for (int i = 0; i < keys.size(); i++) {
            View k = keys.get(i);
            if (!(k instanceof ViewGroup group) || !k.isShown() || isExcludedContainer(k) || isCandidateKey(k)) continue;
            int texts = 0;
            ArrayList<View> all = new ArrayList<>();
            collectAll(group, all);
            for (int j = 0; j < all.size(); j++) {
                View v = all.get(j);
                if (v instanceof TextView t && v.getVisibility() == View.VISIBLE
                        && t.getText() != null && t.getText().length() > 0) {
                    texts++;
                }
            }
            if (texts >= 2) return true;
            if (++seen > 30) break;
        }
        return false;
    }

    private static float measureStdKeyWidth(List<View> keys) {
        ArrayList<Integer> widths = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            View k = keys.get(i);
            if (!k.isShown() || k.getWidth() <= 0 || isExcludedContainer(k) || isCandidateKey(k)) continue;
            if (singleLetter(k)) {
                widths.add(k.getWidth());
            }
        }
        if (widths.size() < 5) return 0f;
        Collections.sort(widths);
        return widths.get(widths.size() / 2);
    }

    private static boolean singleLetter(View k) {
        TextView t = mainText(k);
        CharSequence s = t != null ? t.getText() : null;
        return s != null && s.length() > 0 && Character.codePointCount(s, 0, s.length()) == 1;
    }

    private static float mainLabelCenterX(View k) {
        if (!(k instanceof ViewGroup group)) return Float.NaN;
        TextView main = mainText(k);
        if (main == null || main.getWidth() <= 0) return Float.NaN;
        Rect r = new Rect();
        main.getDrawingRect(r);
        group.offsetDescendantRectToMyCoords(main, r);
        return r.exactCenterX();
    }

    private static View findHostChild(View k) {
        if (!(k instanceof ViewGroup group)) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            int id = child.getId();
            if (id != View.NO_ID && id != 0) {
                try {
                    String name = child.getResources().getResourceEntryName(id);
                    if ("host".equals(name)) {
                        return child;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (child instanceof ViewGroup) {
                View nested = findHostChild(child);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static TextView mainText(View v) {
        if (v instanceof TextView t) return t;
        if (!(v instanceof ViewGroup group)) return null;
        TextView best = null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View ch = group.getChildAt(i);
            if (ch.getVisibility() != View.VISIBLE) continue;
            TextView t = mainText(ch);
            if (t != null && t.getText() != null && t.getText().length() > 0
                    && (best == null || t.getTextSize() > best.getTextSize())) {
                best = t;
            }
        }
        return best;
    }

    private static void collectAll(ViewGroup group, ArrayList<View> out) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View ch = group.getChildAt(i);
            out.add(ch);
            if (ch instanceof ViewGroup sub) {
                collectAll(sub, out);
            }
        }
    }

    private static RootWatcher ensureRootWatcher(View softKeyView) {
        View root = softKeyView.getRootView();
        if (root == null) return null;
        RootWatcher existing = WATCHED_ROOTS.get(root);
        if (existing != null) {
            existing.attachIfNeeded();
            return existing;
        }
        RootWatcher created = new RootWatcher(root);
        WATCHED_ROOTS.put(root, created);
        created.install();
        return created;
    }

    private static void sweepSoftKeys(View view, List<View> out) {
        if (view == null || view.getVisibility() != View.VISIBLE) return;
        String cls = view.getClass().getName();
        if (cls.endsWith("SoftKeyView")) {
            out.add(view);
            return;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                sweepSoftKeys(group.getChildAt(i), out);
            }
        }
    }

    private static void restoreSoftKey(View view) {
        if (view == null) return;
        SAVED_HINT_SIGS.remove(view);
        if (view.getBackground() instanceof GboardLiquidGlassKeyDrawable glass) {
            glass.detach();
            if (SAVED_ORIGINAL_BACKGROUNDS.containsKey(view)) {
                view.setBackground(SAVED_ORIGINAL_BACKGROUNDS.remove(view));
            } else {
                view.setBackground(null);
            }
        } else if (SAVED_ORIGINAL_BACKGROUNDS.containsKey(view)) {
            Drawable orig = SAVED_ORIGINAL_BACKGROUNDS.remove(view);
            if (orig != null) {
                view.setBackground(orig);
            }
        }
        if (SAVED_ORIGINAL_FOREGROUNDS.containsKey(view)) {
            view.setForeground(SAVED_ORIGINAL_FOREGROUNDS.remove(view));
        }
        if (view instanceof TextView tv) {
            if (SAVED_HINT_COLORS.containsKey(tv)) {
                ColorStateList origColor = SAVED_HINT_COLORS.remove(tv);
                if (origColor != null) {
                    tv.setTextColor(origColor);
                }
            }
            if (tv.getTranslationX() != 0f || tv.getTranslationY() != 0f) {
                tv.setTranslationX(0f);
                tv.setTranslationY(0f);
            }
            if (tv.getScaleX() != 1f || tv.getScaleY() != 1f) {
                tv.setScaleX(1f);
                tv.setScaleY(1f);
            }
        }
        if (view instanceof ImageView img) {
            if (SAVED_ORIGINAL_IMAGE_DRAWABLES.containsKey(img)) {
                img.setImageDrawable(SAVED_ORIGINAL_IMAGE_DRAWABLES.remove(img));
            }
            if (SAVED_ORIGINAL_IMAGE_FILTERS.containsKey(img)) {
                img.setColorFilter(SAVED_ORIGINAL_IMAGE_FILTERS.remove(img));
            }
            if (img.getTranslationX() != 0f || img.getTranslationY() != 0f) {
                img.setTranslationX(0f);
                img.setTranslationY(0f);
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                restoreSoftKey(group.getChildAt(i));
            }
        }
    }

    private static void restoreAllInRoot(View root) {
        if (root == null) return;
        List<View> keys = new ArrayList<>(TRACKED_SOFT_KEYS.keySet());
        for (View key : keys) {
            if (key != null && key.getRootView() == root) {
                restoreSoftKey(key);
            }
        }
        List<View> extras = new ArrayList<>(TRACKED_EXTRA_VIEWS.keySet());
        for (View extra : extras) {
            if (extra != null && extra.getRootView() == root) {
                restoreSoftKey(extra);
                TRACKED_EXTRA_VIEWS.remove(extra);
            }
        }
    }

    private static boolean isExcludedContainer(View softKeyView) {
        return false;
    }

    private static boolean isClipboardItem(View softKeyView) {
        return hasSemanticToken(softKeyView, CLIPBOARD_ITEM_TAG);
    }

    private static boolean isAccessPointItem(View softKeyView) {
        return findTaggedChild(softKeyView, ACCESS_POINT_ITEM_BG_TAG, 4) != null;
    }

    private static boolean isNoGooKey(View softKeyView) {
        return isClipboardItem(softKeyView) || isAccessPointItem(softKeyView);
    }

    private static boolean isCandidateKey(View softKeyView) {
        if (hasSemanticToken(softKeyView, CANDIDATE_KEY_TAG)
                || hasSemanticToken(softKeyView, ".bg-chip-item-suggestion")
                || hasSemanticToken(softKeyView, ".bg-chip-item-suggestion-widget")) {
            return true;
        }
        ViewParent parent = softKeyView.getParent();
        int depth = 0;
        while (parent instanceof View view && depth < 8) {
            String cls = view.getClass().getName();
            if (cls.contains("ReadingText")) {
                return false;
            }
            if (hasSemanticToken(view, CANDIDATES_AREA_TAG) || cls.contains("CandidatesHolder")) {
                return true;
            }
            parent = view.getParent();
            depth++;
        }
        return false;
    }

    private static int countVisibleTextViews(View v) {
        if (!(v instanceof ViewGroup group)) {
            if (v instanceof TextView tv && tv.getVisibility() == View.VISIBLE && tv.getText() != null && tv.getText().length() > 0) {
                return 1;
            }
            return 0;
        }
        int count = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            count += countVisibleTextViews(group.getChildAt(i));
        }
        return count;
    }

    private static void reconcileCandidatePill(View softKeyView, GboardLiquidGlassKeyDrawable drawable) {
        TextView label = mainText(softKeyView);
        String word = label == null || label.getText() == null ? "" : label.getText().toString();
        if (word.trim().isEmpty()) {
            drawable.setCustomPillRect(null);
            return;
        }
        float w = softKeyView.getWidth();
        float h = softKeyView.getHeight();
        if (w <= 0f || h <= 0f) return;
        float dp = softKeyView.getResources().getDisplayMetrics().density;
        RectF u = new RectF();
        if (softKeyView instanceof ViewGroup group) {
            leafUnion(group, 0f, 0f, u, 0);
        }
        Layout lay = label.getLayout();
        int lineCount = lay != null ? lay.getLineCount() : (word.contains("\n") ? 2 : 1);
        boolean multiLine = lineCount > 1 || countVisibleTextViews(softKeyView) > 1;
        if (multiLine) {
            float textW = !u.isEmpty() ? u.width() : label.getPaint().measureText(word);
            float contentH = !u.isEmpty() ? u.height()
                    : (lay != null ? lay.getHeight() : (label.getLineHeight() * lineCount));
            float pillW = Math.max(56f * dp, Math.min(w - 2f * dp, textW + 24f * dp));
            float pillH = Math.max(38f * dp, Math.min(h - 2f * dp, contentH + 6f * dp));
            float cx = !u.isEmpty()
                    ? Math.max(pillW * 0.5f + dp, Math.min(w - pillW * 0.5f - dp, u.centerX()))
                    : w * 0.5f;
            float cy = !u.isEmpty()
                    ? Math.max(pillH * 0.5f + dp, Math.min(h - pillH * 0.5f - dp, u.centerY()))
                    : h * 0.5f;
            drawable.setCustomPillRect(new RectF(
                    cx - pillW * 0.5f,
                    cy - pillH * 0.5f,
                    cx + pillW * 0.5f,
                    cy + pillH * 0.5f), 14f * dp);
            return;
        }
        Rect wordBounds = new Rect();
        label.getPaint().getTextBounds(word, 0, word.length(), wordBounds);
        float inkH = !wordBounds.isEmpty() ? wordBounds.height() : label.getTextSize();
        float pillW = Math.max(0f, Math.min(w - 2f * dp,
                Math.max(label.getPaint().measureText(word) + 32f * dp, 56f * dp)));
        float pillH = Math.max(30f * dp, Math.min(h - 6f * dp, Math.min(36f * dp, inkH + 20f * dp)));
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        drawable.setCustomPillRect(new RectF(
                cx - pillW * 0.5f,
                cy - pillH * 0.5f,
                cx + pillW * 0.5f,
                cy + pillH * 0.5f));
        if (softKeyView instanceof ViewGroup candGroup) {
            centerCandidateInkExactly(label, candGroup, cy, word);
        }
    }

    private static Target resolveKeycapTarget(View softKeyView, Context context) {
        boolean isImeAction = isImeActionId(softKeyView) || isActionTag(softKeyView);
        if (isMediaTabKey(softKeyView)) {
            return new Target(softKeyView, false, true);
        }
        View actionHost = findTaggedChild(softKeyView, ACTION_KEY_BG_TAG, 4);
        if (actionHost != null) {
            return new Target(actionHost, true, isInHeader(softKeyView));
        }
        View spaceHost = findTaggedChild(softKeyView, SPACE_BAR_TAG, 4);
        if (spaceHost != null) {
            return new Target(spaceHost, false, false);
        }
        View keytopHost = findTaggedChild(softKeyView, KEYTOP_TAG, 4);
        if (keytopHost != null) {
            return new Target(keytopHost, isImeAction, false);
        }
        View micHost = findTaggedChild(softKeyView, MIC_BG_TAG, 4);
        if (micHost != null) {
            return new Target(micHost, true, true);
        }
        View menuHost = findTaggedChild(softKeyView, MENU_ICON_TAG, 4);
        if (menuHost == null) {
            menuHost = findTaggedChild(softKeyView, MENU_ENTRY_ICON_TAG, 4);
        }
        if (menuHost != null) {
            return new Target(menuHost, false, true);
        }
        View sideHost = findTaggedChild(softKeyView, SIDE_FRAME_TAG, 4);
        if (sideHost != null) {
            return new Target(sideHost, false, false);
        }
        View apBarBg = findTaggedChild(softKeyView, ACCESS_POINT_BAR_BG_TAG, 4);
        if (apBarBg != null) {
            return new Target(apBarBg, false, true);
        }
        View apBg = findTaggedChild(softKeyView, ACCESS_POINT_ITEM_BG_TAG, 4);
        if (apBg != null) {
            return new Target(apBg, false, false);
        }
        boolean headerIcon = isInHeaderOrPanel(softKeyView)
                && mainText(softKeyView) == null
                && softKeyView.getWidth() > 0
                && softKeyView.getHeight() > 0
                && softKeyView.getWidth() <= softKeyView.getHeight() * 1.4f;
        boolean accentAction = isImeAction || (headerIcon && !softKeyView.isSelected() && !softKeyView.isActivated());
        View innerBgChild = findVisibleBgChild(softKeyView);
        if (innerBgChild != null) {
            return new Target(innerBgChild, accentAction, headerIcon);
        }
        if (softKeyView.getBackground() != null
                || softKeyView.getForeground() != null
                || (softKeyView.getWidth() > 0 && softKeyView.getHeight() > 0)) {
            return new Target(softKeyView, accentAction, headerIcon);
        }
        return null;
    }

    private static boolean isInHeader(View softKeyView) {
        ViewParent parent = softKeyView.getParent();
        int depth = 0;
        while (parent instanceof View view && depth < 8) {
            Object tag = view.getTag();
            if (tag instanceof String s && s.contains("keyboard-header-area")) {
                return true;
            }
            parent = view.getParent();
            depth++;
        }
        return false;
    }

    private static boolean isInHeaderOrPanel(View softKeyView) {
        if (isInHeader(softKeyView)) {
            return true;
        }
        String selfId = entryName(softKeyView);
        if (selfId.contains("done") || selfId.contains("close")
                || selfId.contains("back") || selfId.contains("confirm")
                || selfId.contains("check") || selfId.contains("finish")) {
            return true;
        }
        ViewParent parent = softKeyView.getParent();
        int depth = 0;
        while (parent instanceof View view && depth < 10) {
            String idName = entryName(view);
            if (idName.contains("keyboard_body") || idName.contains("keyboard_area")) {
                return false;
            }
            if (idName.contains("access_points") || idName.contains("header")
                    || idName.contains("toolbar") || idName.contains("editor")
                    || idName.contains("customize")) {
                return true;
            }
            Object tag = view.getTag();
            if (tag instanceof String s && (s.contains("keyboard-header-area")
                    || s.contains("access-point") || s.contains("access_point")
                    || s.contains("toolbar"))) {
                return true;
            }
            parent = view.getParent();
            depth++;
        }
        return false;
    }

    private static String entryName(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id == 0) return "";
        try {
            return view.getResources().getResourceEntryName(id).toLowerCase(java.util.Locale.ROOT);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean isImeActionId(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id == 0) return false;
        try {
            String name = view.getResources().getResourceEntryName(id);
            return name != null && name.endsWith("ime_action");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static View findVisibleBgChild(View root) {
        if (!(root instanceof ViewGroup group)) return null;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE
                    && !(child instanceof TextView)
                    && !(child instanceof ImageView)
                    && child.getBackground() != null) {
                return child;
            }
        }
        return null;
    }

    private static boolean hasPaintedInnerFills(View view, Context context) {
        if (!(view instanceof ViewGroup group)) return false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getClass().getName().endsWith("CardView")) continue;
            if (child.getBackground() != null && !(child.getBackground() instanceof GboardLiquidGlassKeyDrawable)) {
                if (!isToolbarChipProtected(child, context)) {
                    return true;
                }
            }
            if (child instanceof ImageView img && isBackgroundIconImage(child) && img.getDrawable() != null) {
                return true;
            }
            if (child instanceof ViewGroup && !(child instanceof TextView)) {
                if (hasPaintedInnerFills(child, context)) return true;
            }
        }
        return false;
    }

    private static void stripInnerFills(View view, Context context) {
        if (!(view instanceof ViewGroup group)) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getClass().getName().endsWith("CardView")) continue;
            Drawable bg = child.getBackground();
            if (bg != null && !(bg instanceof GboardLiquidGlassKeyDrawable)
                    && !isToolbarChipProtected(child, context)) {
                SAVED_ORIGINAL_BACKGROUNDS.putIfAbsent(child, bg);
                child.setBackground(null);
            }
            if (child instanceof ImageView img && isBackgroundIconImage(child)) {
                Drawable d = img.getDrawable();
                if (d != null) {
                    SAVED_ORIGINAL_IMAGE_DRAWABLES.putIfAbsent(img, d);
                    img.setImageDrawable(null);
                }
            }
            if (child instanceof ViewGroup && !(child instanceof TextView)) {
                stripInnerFills(child, context);
            }
        }
    }

    private static boolean isToolbarChipProtected(View child, Context context) {
        return false;
    }

    private static boolean isBackgroundIconImage(View view) {
        return hasSemanticToken(view, BACKGROUND_ICON_TAG)
                || hasSemanticToken(view, ACTION_KEY_BG_TAG)
                || hasSemanticToken(view, MIC_BG_TAG);
    }

    private static boolean hasPaintedForeground(View softKeyView) {
        Drawable fg = softKeyView.getForeground();
        return fg != null && paintsShape(fg, 0);
    }

    private static void stripKeyForeground(View softKeyView) {
        Drawable fg = softKeyView.getForeground();
        if (fg == null || !paintsShape(fg, 0)) return;
        SAVED_ORIGINAL_FOREGROUNDS.putIfAbsent(softKeyView, fg);
        if (isShapeDrawable(fg)) {
            softKeyView.setForeground(null);
            return;
        }
        fg.mutate();
        hideShapeLayers(fg, 0);
        fg.invalidateSelf();
    }

    private static boolean isShapeDrawable(Drawable d) {
        return d instanceof GradientDrawable || d instanceof ShapeDrawable;
    }

    private static boolean paintsShape(Drawable d, int depth) {
        if (d == null || depth > 6) return false;
        if (d instanceof RippleDrawable || d.getClass().getName().endsWith("FocusRingDrawable")) {
            return false;
        }
        if (isShapeDrawable(d)) return d.getAlpha() > 0;
        if (d instanceof DrawableWrapper wrapper) {
            return paintsShape(wrapper.getDrawable(), depth + 1);
        }
        if (d instanceof LayerDrawable layer) {
            for (int i = 0; i < layer.getNumberOfLayers(); i++) {
                if (paintsShape(layer.getDrawable(i), depth + 1)) return true;
            }
            return false;
        }
        if (d instanceof DrawableContainer) {
            Drawable current = d.getCurrent();
            return current != d && paintsShape(current, depth + 1);
        }
        return false;
    }

    private static void hideShapeLayers(Drawable d, int depth) {
        if (d == null || depth > 6) return;
        if (d instanceof RippleDrawable || d.getClass().getName().endsWith("FocusRingDrawable")) {
            return;
        }
        if (isShapeDrawable(d)) {
            d.setAlpha(0);
            return;
        }
        if (d instanceof DrawableWrapper wrapper) {
            hideShapeLayers(wrapper.getDrawable(), depth + 1);
            return;
        }
        if (d instanceof LayerDrawable layer) {
            for (int i = 0; i < layer.getNumberOfLayers(); i++) {
                hideShapeLayers(layer.getDrawable(i), depth + 1);
            }
            return;
        }
        if (d instanceof DrawableContainer) {
            Drawable current = d.getCurrent();
            if (current != d) {
                hideShapeLayers(current, depth + 1);
            }
        }
    }

    private static View findTaggedChild(View view, String token, int maxDepth) {
        if (hasSemanticToken(view, token)) {
            return view;
        }
        if (maxDepth <= 0 || !(view instanceof ViewGroup group)) {
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View match = findTaggedChild(group.getChildAt(i), token, maxDepth - 1);
            if (match != null) {
                return match;
            }
        }
        return null;
    }

    private static boolean hasSemanticToken(View view, String token) {
        if (view == null) return false;
        Object tag = view.getTag();
        if (!(tag instanceof String s)) return false;
        return s.equals(token) || s.contains(token + ".") || s.endsWith(token);
    }

    private static boolean isActionTag(View view) {
        Object tag = view.getTag();
        return tag instanceof String s && s.contains("action-key");
    }

    private static volatile boolean lastKnownDark = true;

    static boolean isDarkTheme(Context context) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return (night == Configuration.UI_MODE_NIGHT_YES) || lastKnownDark;
    }

    static boolean isDarkTheme(Context context, View softKeyView) {
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        if (night == Configuration.UI_MODE_NIGHT_YES) {
            lastKnownDark = true;
            return true;
        }
        TextView tv = softKeyView != null ? mainText(softKeyView) : null;
        if (tv != null) {
            int color = tv.getCurrentTextColor();
            float r = android.graphics.Color.red(color) / 255f;
            float g = android.graphics.Color.green(color) / 255f;
            float b = android.graphics.Color.blue(color) / 255f;
            float lum = 0.2126f * r + 0.7152f * g + 0.0722f * b;
            lastKnownDark = lum > 0.55f;
            return lastKnownDark;
        }
        return lastKnownDark;
    }

    static ConfigSnapshot readConfigSnapshot(Context context) {
        return GboardPatchesSettings.readRuntimeSetting(
                context,
                prefs -> new ConfigSnapshot(
                        GboardLiquidGlassSettings.readEnabled(prefs),
                        GboardLiquidGlassSettings.readEdgeIntensity(prefs),
                        GboardLiquidGlassSettings.readTintIntensity(prefs),
                        GboardLiquidGlassSettings.readDispersion(prefs),
                        GboardLiquidGlassSettings.readLensEnabled(prefs),
                        GboardLiquidGlassSettings.readJellyEnabled(prefs),
                        GboardLiquidGlassSettings.readTiltLightEnabled(prefs),
                        GboardLiquidGlassSettings.readReleaseClick(prefs),
                GboardLiquidGlassSettings.readReleaseClickStrength(prefs),
                        GboardLiquidGlassSettings.readTranslateGlow(prefs),
                        GboardLiquidGlassSettings.readFrost(prefs),
                        GboardLiquidGlassSettings.readBackdropOpacity(prefs),
                        GboardLiquidGlassSettings.readPopupOpacityEnabled(prefs),
                        GboardLiquidGlassSettings.readPopupOpacity(prefs),
                        GboardLiquidGlassSettings.readThickness(prefs),
                        GboardLiquidGlassSettings.readDepth(prefs),
                        GboardLiquidGlassSettings.readRefraction(prefs),
                        GboardLiquidGlassSettings.readPressSquish(prefs),
                        GboardLiquidGlassSettings.readDenseGrid(prefs)),
                ConfigSnapshot.DISABLED);
    }

    private static final class HintSig {
        final RectF cap;
        final String mainLabel;
        final boolean hintsOn;
        final long geometrySig;
        final float radius;
        final int tries;

        HintSig(RectF cap, String mainLabel, boolean hintsOn, long geometrySig, float radius, int tries) {
            this.cap = cap;
            this.mainLabel = mainLabel;
            this.hintsOn = hintsOn;
            this.geometrySig = geometrySig;
            this.radius = radius;
            this.tries = tries;
        }
    }

    private static final class RootWatcher implements View.OnAttachStateChangeListener {
        private final WeakReference<View> rootRef;
        private ViewTreeObserver registeredObserver;
        private ConfigSnapshot cachedConfig;
        private long cachedAtMs = -1L;
        private int cachedVersion = -1;
        private boolean wasEnabled;
        private int lastTreeSig;
        private boolean structureDirty = true;
        private boolean keysDirty = true;
        private boolean hidden;
        private long lastPeriodicCheckMs;
        private int lastReconciledConfigVersion = -1;
        volatile boolean hintsOn;
        volatile float stdKeyW;

        private final ViewTreeObserver.OnPreDrawListener preDrawListener = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                onBeforeDraw();
                return true;
            }
        };

        private final ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                onLayoutPass();
            }
        };

        RootWatcher(View root) {
            this.rootRef = new WeakReference<>(root);
        }

        void install() {
            View root = rootRef.get();
            if (root == null) return;
            root.addOnAttachStateChangeListener(this);
            attachIfNeeded();
        }

        void markKeyBound() {
            keysDirty = true;
            if (hidden) {
                hidden = false;
                attachIfNeeded();
            }
        }

        void onWindowShown() {
            hidden = false;
            structureDirty = true;
            keysDirty = true;
            attachIfNeeded();
        }

        void onWindowHidden() {
            hidden = true;
            detachObservers();
            View root = rootRef.get();
            if (root != null) {
                GboardLiquidGlassShader.setTiltLightActive(root, root.getContext(), false);
            }
        }

        void attachIfNeeded() {
            if (hidden) return;
            View root = rootRef.get();
            if (root == null) return;
            ViewTreeObserver vto = root.getViewTreeObserver();
            if (vto != null && vto.isAlive() && vto != registeredObserver) {
                detachObservers();
                vto.addOnPreDrawListener(preDrawListener);
                vto.addOnGlobalLayoutListener(globalLayoutListener);
                registeredObserver = vto;
            }
            if (root.isAttachedToWindow() && root.isShown()
                    && root.getWindowVisibility() == View.VISIBLE) {
                updateTiltSensor(root, getConfig(root.getContext()));
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            hidden = false;
            structureDirty = true;
            keysDirty = true;
            attachIfNeeded();
            updateTiltSensor(v, getConfig(v.getContext()));
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            hidden = true;
            GboardLiquidGlassGoo.cancel(v);
            detachObservers();
            GboardLiquidGlassShader.setTiltLightActive(v, v.getContext(), false);
            GboardLiquidGlassAiGlow.update(v, false);
        }

        private void detachObservers() {
            if (registeredObserver != null && registeredObserver.isAlive()) {
                registeredObserver.removeOnPreDrawListener(preDrawListener);
                registeredObserver.removeOnGlobalLayoutListener(globalLayoutListener);
            }
            registeredObserver = null;
        }

        ConfigSnapshot getConfig(Context context) {
            long now = SystemClock.uptimeMillis();
            int version = GboardLiquidGlassSettings.getConfigVersion();
            if (cachedConfig != null
                    && cachedVersion == version
                    && cachedAtMs >= 0L
                    && (now - cachedAtMs) < CONFIG_CACHE_TTL_MS) {
                return cachedConfig;
            }
            ConfigSnapshot next = readConfigSnapshot(context);
            cachedConfig = next;
            cachedVersion = version;
            cachedAtMs = now;
            return next;
        }

        private void onLayoutPass() {
            try {
                View root = rootRef.get();
                if (root == null || hidden || !root.isShown()
                        || root.getWindowVisibility() != View.VISIBLE) {
                    return;
                }
                Context context = root.getContext();
                if (context == null) return;
                structureDirty = true;
                keysDirty = true;
                try {
                    dev.jason.gboardpatches.extension.accesspoint.GboardAccessPointContributionsRuntime
                            .refreshLocalizedLabelsIfNeeded(context);
                } catch (Throwable ignored) {
                }
                ConfigSnapshot cfg = getConfig(context);
                if (!cfg.enabled) {
                    updateTranslateGlow(root, cfg.translateGlow);
                    structureDirty = false;
                    return;
                }
                int sig = computeTreeSig(root);
                if (sig != lastTreeSig) {
                    lastTreeSig = sig;
                    List<View> found = new ArrayList<>();
                    sweepSoftKeys(root, found);
                    hintsOn = detectHints(found);
                    stdKeyW = measureStdKeyWidth(found);
                    boolean dark = isDarkTheme(context, found.isEmpty() ? null : found.get(0));
                    GboardLiquidGlassGoo.setKeys(found);
                    for (int i = 0; i < found.size(); i++) {
                        View key = found.get(i);
                        TRACKED_SOFT_KEYS.put(key, Boolean.TRUE);
                        reconcileSoftKey(key, context, cfg, dark, hintsOn, stdKeyW);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        private final List<View> scratchKeys = new ArrayList<>();

        private void onBeforeDraw() {
            try {
                View root = rootRef.get();
                if (root == null) return;
                if (hidden || !root.isShown() || root.getWindowVisibility() != View.VISIBLE) {
                    GboardLiquidGlassShader.setTiltLightActive(root, root.getContext(), false);
                    return;
                }
                Context context = root.getContext();
                if (context == null) return;
                ConfigSnapshot cfg = getConfig(context);
                if (!cfg.enabled) {
                    if (wasEnabled) {
                        wasEnabled = false;
                        GboardLiquidGlassGoo.cancel(root);
                        restoreAllInRoot(root);
                        GboardLiquidGlassShader.setTiltLightActive(root, context, false);
                    }
                    if (structureDirty) {
                        structureDirty = false;
                        updateTranslateGlow(root, cfg.translateGlow);
                    }
                    return;
                }
                wasEnabled = true;
                int configVersion = GboardLiquidGlassSettings.getConfigVersion();
                boolean configChanged = configVersion != lastReconciledConfigVersion;
                long now = SystemClock.uptimeMillis();
                boolean periodicDue = (now - lastPeriodicCheckMs) >= PERIODIC_RECONCILE_INTERVAL_MS;
                if (!structureDirty && !keysDirty && !configChanged && !periodicDue) {
                    return;
                }
                boolean runFullPass = structureDirty || configChanged;
                structureDirty = false;
                keysDirty = false;
                lastReconciledConfigVersion = configVersion;
                lastPeriodicCheckMs = now;

                updateTiltSensor(root, cfg);
                boolean dark = isDarkTheme(context);
                scratchKeys.clear();
                for (View key : TRACKED_SOFT_KEYS.keySet()) {
                    if (key != null
                            && key.getRootView() == root
                            && key.isShown()
                            && key.getWidth() > 0
                            && key.getHeight() > 0) {
                        scratchKeys.add(key);
                    }
                }
                if (runFullPass) {
                    GboardLiquidGlassGoo.setKeys(scratchKeys);
                    hintsOn = detectHints(scratchKeys);
                    stdKeyW = measureStdKeyWidth(scratchKeys);
                }
                for (int i = 0; i < scratchKeys.size(); i++) {
                    reconcileSoftKey(scratchKeys.get(i), context, cfg, dark, hintsOn, stdKeyW);
                }
                if (runFullPass || periodicDue) {
                    reconcileExtraGlassViews(root, cfg, dark);
                    updateTranslateGlow(root, cfg.translateGlow);
                }
            } catch (Throwable ignored) {
            }
        }

        private static int computeTreeSig(View root) {
            int hash = root.getWidth() * 31 + root.getHeight();
            if (root instanceof ViewGroup group) {
                int count = group.getChildCount();
                hash = hash * 31 + count;
                for (int i = 0; i < count; i++) {
                    View child = group.getChildAt(i);
                    hash = hash * 31 + System.identityHashCode(child);
                }
            }
            return hash;
        }

        private static void updateTiltSensor(View root, ConfigSnapshot cfg) {
            if (root == null) return;
            Context ctx = root.getContext();
            if (ctx == null) return;
            boolean active = root.isAttachedToWindow()
                    && root.isShown()
                    && root.getWindowVisibility() == View.VISIBLE
                    && cfg.enabled
                    && cfg.tiltLightEnabled;
            GboardLiquidGlassShader.setTiltLightActive(root, ctx, active);
        }
    }

    private static boolean isMediaTabKey(View v) {
        if (v == null || isImeActionId(v)) return false;
        String id = entryName(v);
        if (id.contains("tab") || id.contains("category")) return true;
        if (hasSemanticToken(v, ".bg-tab-in-keyboard") || hasSemanticToken(v, ".tab")) return true;
        if (v.isSelected() || v.isActivated()) {
            ViewParent p = v.getParent();
            if (p instanceof View pv) {
                String pId = entryName(pv);
                if (pId.contains("tab") || pId.contains("category") || pId.contains("emoji")
                        || pId.contains("gif") || pId.contains("sticker")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isEmojiCategoryTab(View v) {
        if (!(v instanceof ViewGroup || v instanceof ImageView) || !v.isClickable()) return false;
        String cls = v.getClass().getName();
        if (cls.contains("SoftKeyView")) return false;
        float dp = v.getResources().getDisplayMetrics().density;
        int w = v.getWidth();
        int h = v.getHeight();
        if (h < Math.round(24f * dp) || h > Math.round(52f * dp)) return false;
        if (w < Math.round(24f * dp) || w > Math.round(h * 1.45f)) return false;
        ViewParent p = v.getParent();
        if (!(p instanceof View pv)) return false;
        String pCls = pv.getClass().getName();
        String pId = entryName(pv);
        if (!pCls.contains("RecyclerView") && !pId.contains("category") && !pId.contains("tab")) {
            return false;
        }
        if (v instanceof ImageView iv) return iv.getDrawable() != null;
        if (v instanceof ViewGroup g) {
            boolean hasImg = false;
            for (int i = 0; i < g.getChildCount(); i++) {
                View ch = g.getChildAt(i);
                if (ch instanceof TextView) return false;
                if (ch instanceof ImageView iv && iv.getDrawable() != null) hasImg = true;
            }
            return hasImg;
        }
        return false;
    }

    private static boolean isWideHeaderKey(View k) {
        if (k == null || k.getHeight() <= 0) return false;
        String cls = k.getClass().getName();
        return k.getWidth() > k.getHeight() * 2.2f
                && !isCandidateKey(k)
                && !cls.contains("AccessPoint");
    }

    private static void centerCandidateInkExactly(TextView tv, ViewGroup candGroup, float cy, String word) {
        if (tv == null || candGroup == null || tv.getVisibility() != View.VISIBLE) return;
        String sig = word + ":" + candGroup.getWidth() + "x" + candGroup.getHeight() + ":" + Math.round(cy * 10f);
        String prevSig = CENTERED_CAND_SIG.get(tv);
        Float prevTy = CENTERED_CAND_TY.get(tv);
        if (sig.equals(prevSig) && prevTy != null) {
            if (Math.abs(tv.getTranslationY() - prevTy) > 0.25f) {
                tv.setTranslationY(prevTy);
            }
            return;
        }
        RectF ink = renderedInk(candGroup, tv);
        if (ink != null && !ink.isEmpty()) {
            float dy = cy - ink.centerY();
            float newTy = tv.getTranslationY() + dy;
            if (Math.abs(dy) > 0.25f) {
                tv.setTranslationY(newTy);
            }
            CENTERED_CAND_SIG.put(tv, sig);
            CENTERED_CAND_TY.put(tv, newTy);
            return;
        }
        centerTextInkVertically(tv, candGroup, cy);
    }

    private static void centerTextInkVertically(TextView tv, ViewGroup ancestor, float targetCenterY) {
        if (tv == null || ancestor == null || tv.getVisibility() != View.VISIBLE) return;
        Layout lay = tv.getLayout();
        int baseline = tv.getBaseline();
        CharSequence cs = tv.getText();
        if (lay == null || baseline < 0 || cs == null || cs.length() == 0) return;
        Rect tb = new Rect();
        String word = cs.toString();
        tv.getPaint().getTextBounds(word, 0, word.length(), tb);
        if (tb.isEmpty()) {
            tv.getPaint().getTextBounds("Ср", 0, 2, tb);
        }
        if (tb.isEmpty()) return;
        float tvTop = offsetTopInAncestor(tv, ancestor) + tv.getTranslationY();
        float inkCenterY = tvTop + baseline + (tb.top + tb.bottom) * 0.5f;
        float dy = targetCenterY - inkCenterY;
        if (Math.abs(dy) > 0.25f) {
            tv.setTranslationY(tv.getTranslationY() + dy);
        }
    }

    private static boolean containsCardView(ViewGroup group, int depth) {
        if (depth > 5) return false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View c = group.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            if (c.getClass().getName().endsWith("CardView")) return true;
            if (c instanceof ViewGroup sub && containsCardView(sub, depth + 1)) return true;
        }
        return false;
    }

    private static float offsetTopInAncestor(View child, ViewGroup ancestor) {
        float top = 0f;
        View cur = child;
        int guard = 0;
        while (cur != null && cur != ancestor && guard < 8) {
            top += cur.getTop();
            ViewParent p = cur.getParent();
            if (!(p instanceof View pv)) break;
            if (pv != ancestor) {
                top += pv.getTranslationY();
            }
            cur = pv;
            guard++;
        }
        return top;
    }

    private static boolean containsSoftKeyView(ViewGroup group, int depth) {
        if (depth > 4) return false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View c = group.getChildAt(i);
            if (c.getClass().getName().endsWith("SoftKeyView")) return true;
            if (c instanceof ViewGroup sub && containsSoftKeyView(sub, depth + 1)) return true;
        }
        return false;
    }

    private static boolean isSuggestionPillContainer(View v) {
        if (!(v instanceof ViewGroup group) || !v.isClickable()) return false;
        String cls = v.getClass().getName();
        if (cls.contains("SoftKeyView")
                || cls.endsWith("CardView")
                || cls.contains("AccessPoint")
                || cls.contains("Candidates")
                || cls.contains("Holder")
                || cls.contains("RecyclerView")
                || cls.contains("ScrollView")) {
            return false;
        }
        if (containsSoftKeyView(group, 0)) return false;
        float dp = v.getResources().getDisplayMetrics().density;
        int w = v.getWidth();
        int h = v.getHeight();
        if (h < Math.round(28f * dp) || h > Math.round(54f * dp)) return false;
        if (w < Math.round(h * 1.4f) || w > Math.round(320f * dp)) return false;
        ViewParent p = v.getParent();
        boolean inHeader = false;
        int depth = 0;
        while (p instanceof View pv && depth < 6) {
            String pCls = pv.getClass().getName();
            if (hasSemanticToken(pv, CANDIDATES_AREA_TAG)
                    || pCls.contains("Candidates")
                    || pCls.contains("Suggestion")
                    || pCls.contains("Proactive")
                    || pCls.contains("AccessPoints")) {
                inHeader = true;
                break;
            }
            p = pv.getParent();
            depth++;
        }
        if (!inHeader) return false;
        boolean hasText = false;
        boolean hasImage = false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View c = group.getChildAt(i);
            if (!c.isShown()) continue;
            if (c instanceof TextView) hasText = true;
            else if (c instanceof ImageView || c.getClass().getName().endsWith("CardView")) hasImage = true;
        }
        return hasText && hasImage;
    }

    private static RectF computePillRect(View v, float dp, RectF outContentUnion) {
        RectF full = new RectF(0f, 0f, v.getWidth(), v.getHeight());
        if (!(v instanceof ViewGroup group) || group.getChildCount() == 0) {
            return full;
        }
        RectF u = new RectF();
        leafUnion(group, 0f, 0f, u, 0);
        if (u.isEmpty()) {
            return full;
        }
        if (outContentUnion != null) {
            outContentUnion.set(u);
        }
        float desiredH = Math.max(36f * dp, u.height() + 6f * dp);
        float maxH = Math.min(v.getHeight(), 40f * dp);
        float targetH = Math.min(maxH, desiredH);
        if (targetH < 24f * dp) {
            targetH = v.getHeight();
        }
        float cy = v.getHeight() * 0.5f;
        float padX = 10f * dp;
        float desiredW = Math.max(targetH, u.width() + 2f * padX);
        float left;
        float right;
        if (desiredW >= full.width()) {
            left = 0f;
            right = full.width();
        } else {
            left = u.centerX() - desiredW * 0.5f;
            right = u.centerX() + desiredW * 0.5f;
            if (left < 0f) {
                right -= left;
                left = 0f;
            }
            if (right > full.width()) {
                left -= (right - full.width());
                right = full.width();
            }
        }
        RectF r = new RectF(left, cy - targetH * 0.5f, right, cy + targetH * 0.5f);
        r.intersect(full);
        return r.isEmpty() ? full : r;
    }

    private static void leafUnion(ViewGroup g, float ox, float oy, RectF u, int depth) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View ch = g.getChildAt(i);
            if (ch.getVisibility() != View.VISIBLE || ch.getWidth() <= 0 || ch.getHeight() <= 0 || ch.getAlpha() < 0.05f) {
                continue;
            }
            RectF b = new RectF(0f, 0f, ch.getWidth(), ch.getHeight());
            ch.getMatrix().mapRect(b);
            b.offset(ch.getLeft() + ox, ch.getTop() + oy);
            boolean isCard = ch.getClass().getName().endsWith("CardView");
            boolean leaf = ch instanceof TextView || ch instanceof ImageView || isCard
                    || !(ch instanceof ViewGroup sub) || sub.getChildCount() == 0 || depth > 6;
            if (leaf) {
                if (ch instanceof TextView t) {
                    CharSequence tx = t.getText();
                    if (tx == null || tx.length() == 0) tx = t.getHint();
                    if (tx == null || tx.length() == 0) continue;
                    Layout lay = t.getLayout();
                    if (lay != null && lay.getLineCount() > 0) {
                        float lineL = b.left + t.getTotalPaddingLeft() + lay.getLineLeft(0) - t.getScrollX();
                        float lineR = b.left + t.getTotalPaddingLeft() + lay.getLineRight(0) - t.getScrollX();
                        if (lineR > lineL) {
                            b.left = lineL;
                            b.right = lineR;
                        }
                    } else {
                        float w = t.getPaint().measureText(tx, 0, tx.length());
                        if (w < b.width()) {
                            int grav = Gravity.getAbsoluteGravity(t.getGravity(), t.getLayoutDirection()) & Gravity.HORIZONTAL_GRAVITY_MASK;
                            if (grav == Gravity.CENTER_HORIZONTAL) {
                                b.inset((b.width() - w) * 0.5f, 0f);
                            } else if (grav == Gravity.RIGHT) {
                                b.left = b.right - w;
                            } else {
                                b.left += t.getTotalPaddingLeft();
                                b.right = b.left + w;
                            }
                        }
                    }
                } else if (ch instanceof ImageView iv) {
                    if (iv.getDrawable() == null) continue;
                    b.left += iv.getPaddingLeft();
                    b.right -= iv.getPaddingRight();
                    if (b.right <= b.left) {
                        b.left -= iv.getPaddingLeft();
                        b.right += iv.getPaddingRight();
                    }
                } else if (!isCard) {
                    continue;
                }
                if (u.isEmpty()) u.set(b);
                else u.union(b);
            } else {
                leafUnion((ViewGroup) ch, b.left, b.top, u, depth + 1);
            }
        }
    }

    private static void reconcileExtraGlassViews(View v, ConfigSnapshot cfg, boolean dark) {
        if (v == null || !v.isShown() || v.getWidth() <= 0 || v.getHeight() <= 0) return;
        if (TRACKED_SOFT_KEYS.containsKey(v)) return;
        boolean secondToolbarBtn = v.getParent() instanceof ViewGroup parentGroup
                && "gboard-second-toolbar-buttons".equals(parentGroup.getTag());
        boolean clip = !secondToolbarBtn && hasSemanticToken(v, CLIPBOARD_ITEM_TAG);
        boolean trashBtn = !secondToolbarBtn && !clip
                && ("gboard_patches_clipboard_clear_all_btn".equals(v.getTag())
                        || "gboard_patches_clipboard_search_btn".equals(v.getTag()));
        boolean emojiTab = !secondToolbarBtn && !clip && !trashBtn && isEmojiCategoryTab(v);
        boolean chip = !secondToolbarBtn && !clip && !trashBtn && !emojiTab && (hasSemanticToken(v, ".bg-chip-item-suggestion")
                || hasSemanticToken(v, ".bg-chip-item-suggestion-widget")
                || isSuggestionPillContainer(v));
        if (clip || chip || trashBtn || secondToolbarBtn || emojiTab) {
            TRACKED_EXTRA_VIEWS.put(v, Boolean.TRUE);
            Drawable currentBg = v.getBackground();
            if (currentBg != null && !(currentBg instanceof GboardLiquidGlassKeyDrawable)) {
                SAVED_ORIGINAL_BACKGROUNDS.putIfAbsent(v, currentBg);
            } else if (currentBg == null && !SAVED_ORIGINAL_BACKGROUNDS.containsKey(v)) {
                SAVED_ORIGINAL_BACKGROUNDS.put(v, null);
            }
            boolean pill = chip || trashBtn || secondToolbarBtn || emojiTab;
            GboardLiquidGlassKeyDrawable drawable;
            if (currentBg instanceof GboardLiquidGlassKeyDrawable existing
                    && existing.matches(dark, false, pill)) {
                drawable = existing;
                drawable.updateConfig(cfg.edgePct, cfg.tintPct, cfg.dispPct, false, false);
            } else {
                if (currentBg instanceof GboardLiquidGlassKeyDrawable oldGlass) {
                    oldGlass.detach();
                }
                drawable = new GboardLiquidGlassKeyDrawable(
                        v, v, dark, false, pill,
                        cfg.edgePct, cfg.tintPct, cfg.dispPct, false, false);
                v.setBackground(drawable);
            }
            drawable.updateFineTune(cfg.thicknessPct, cfg.depthPct);
            float dp = v.getResources().getDisplayMetrics().density;
            if (clip) {
                drawable.setPanelMode(14f * dp);
            } else if (trashBtn) {
                drawable.setRoundAccentMode(0);
                if (v instanceof android.widget.ImageView iv) {
                    applyIconFilterIfNeeded(iv, dark);
                }
            } else if (emojiTab) {
                stripInnerFills(v, v.getContext());
                drawable.setRoundAccentMode(0);
                if (v instanceof ImageView iv && iv.getDrawable() != null) {
                    applyIconFilterIfNeeded(iv, dark);
                } else if (v instanceof ViewGroup tabGroup) {
                    for (int i = 0; i < tabGroup.getChildCount(); i++) {
                        View ch = tabGroup.getChildAt(i);
                        if (ch instanceof ImageView iv && iv.getDrawable() != null) {
                            applyIconFilterIfNeeded(iv, dark);
                        }
                    }
                }
            } else if (secondToolbarBtn) {
                drawable.setRoundAccentMode(0);
                if (v instanceof ViewGroup btnGroup) {
                    int tint = dark ? DARK_ICON_TINT : LIGHT_ICON_TINT;
                    for (int i = 0; i < btnGroup.getChildCount(); i++) {
                        View ch = btnGroup.getChildAt(i);
                        if (ch instanceof ImageView iv && iv.getDrawable() != null) {
                            applyIconFilterIfNeeded(iv, dark);
                        } else if (ch instanceof TextView tv) {
                            applyTextColorIfNeeded(tv, tint);
                        }
                    }
                }
            } else {
                stripInnerFills(v, v.getContext());
                RectF contentUnion = new RectF();
                RectF pillRect = computePillRect(v, dp, contentUnion);
                drawable.setCustomPillRect(pillRect);
                if (v instanceof ViewGroup pillGroup) {
                    boolean hasCardThumb = containsCardView(pillGroup, 0);
                    if (!contentUnion.isEmpty()) {
                        float dx = pillRect.centerX() - contentUnion.centerX();
                        if (hasCardThumb && contentUnion.right + dx + 6f * dp <= pillRect.right) {
                            float opt = Math.min(1.5f * dp, pillRect.right - 6f * dp - (contentUnion.right + dx));
                            if (opt > 0f) dx += opt;
                        }
                        if (Math.abs(dx) > 0.5f) {
                            for (int i = 0; i < pillGroup.getChildCount(); i++) {
                                View ch = pillGroup.getChildAt(i);
                                if (ch.getVisibility() == View.VISIBLE) {
                                    ch.setTranslationX(ch.getTranslationX() + dx);
                                }
                            }
                        }
                    }
                    ArrayList<View> leaves = new ArrayList<>();
                    collectAll(pillGroup, leaves);
                    for (int i = 0; i < leaves.size(); i++) {
                        if (leaves.get(i) instanceof TextView tv && tv.getVisibility() == View.VISIBLE) {
                            CharSequence tx = tv.getText();
                            String word = tx != null ? tx.toString() : "";
                            if (!word.trim().isEmpty()) {
                                centerCandidateInkExactly(tv, pillGroup, pillRect.centerY(), word);
                            } else {
                                centerTextInkVertically(tv, pillGroup, pillRect.centerY());
                            }
                        }
                    }
                }
            }
            return;
        }
        if (v instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                reconcileExtraGlassViews(group.getChildAt(i), cfg, dark);
            }
        }
    }

    private static void updateTranslateGlow(View root, boolean enabled) {
        if (!enabled) {
            GboardLiquidGlassAiGlow.update(root, false);
            clearTranslateFieldStrokes(root);
            return;
        }
        boolean active = hasVisibleTranslateBar(root);
        GboardLiquidGlassAiGlow.update(root, active);
        if (active) {
            attachTranslateFieldStrokes(root);
        } else {
            clearTranslateFieldStrokes(root);
        }
    }

    private static boolean hasVisibleTranslateBar(View v) {
        if (v == null || !v.isShown()) return false;
        String cls = v.getClass().getName();
        if (cls.endsWith("TranslateLanguageBar") || cls.contains("TranslateInput")) {
            return true;
        }
        if (v instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (hasVisibleTranslateBar(group.getChildAt(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void attachTranslateFieldStrokes(View v) {
        if (v == null || !v.isShown()) return;
        if (v instanceof EditText) {
            GboardLiquidGlassAiGlow.attachFieldStroke(v);
            return;
        }
        if (v instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                attachTranslateFieldStrokes(group.getChildAt(i));
            }
        }
    }

    private static void clearTranslateFieldStrokes(View v) {
        if (v == null) return;
        if (v instanceof EditText) {
            GboardLiquidGlassAiGlow.clearFieldStroke(v);
            return;
        }
        if (v instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                clearTranslateFieldStrokes(group.getChildAt(i));
            }
        }
    }

    static final class ConfigSnapshot {
        static final ConfigSnapshot DISABLED = new ConfigSnapshot(
                false,
                GboardLiquidGlassSettings.DEFAULT_EDGE_INTENSITY,
                GboardLiquidGlassSettings.DEFAULT_TINT_INTENSITY,
                GboardLiquidGlassSettings.DEFAULT_DISPERSION,
                GboardLiquidGlassSettings.DEFAULT_LENS_ENABLED,
                GboardLiquidGlassSettings.DEFAULT_JELLY_ENABLED,
                GboardLiquidGlassSettings.DEFAULT_TILT_LIGHT_ENABLED,
                GboardLiquidGlassSettings.DEFAULT_RELEASE_CLICK,
                GboardLiquidGlassSettings.DEFAULT_RELEASE_CLICK_STRENGTH,
                GboardLiquidGlassSettings.DEFAULT_TRANSLATE_GLOW,
                GboardLiquidGlassSettings.DEFAULT_FROST,
                GboardLiquidGlassSettings.DEFAULT_BACKDROP_OPACITY,
                GboardLiquidGlassSettings.DEFAULT_POPUP_OPACITY_ENABLED,
                GboardLiquidGlassSettings.DEFAULT_POPUP_OPACITY,
                GboardLiquidGlassSettings.DEFAULT_THICKNESS,
                GboardLiquidGlassSettings.DEFAULT_DEPTH,
                GboardLiquidGlassSettings.DEFAULT_REFRACTION,
                GboardLiquidGlassSettings.DEFAULT_PRESS_SQUISH,
                GboardLiquidGlassSettings.DEFAULT_DENSE_GRID);

        final boolean enabled;
        final int edgePct;
        final int tintPct;
        final int dispPct;
        final boolean lensEnabled;
        final boolean jellyEnabled;
        final boolean tiltLightEnabled;
        final boolean releaseClick;
        final int releaseClickStrength;
        final boolean translateGlow;
        final int frostPct;
        final int backdropOpacityPct;
        final boolean popupOpacityEnabled;
        final int popupOpacityPct;
        final int thicknessPct;
        final int depthPct;
        final int refractionPct;
        final int squishPct;
        final boolean denseGrid;

        ConfigSnapshot(
                boolean enabled,
                int edgePct,
                int tintPct,
                int dispPct,
                boolean lensEnabled,
                boolean jellyEnabled,
                boolean tiltLightEnabled,
                boolean releaseClick,
                int releaseClickStrength,
                boolean translateGlow,
                int frostPct,
                int backdropOpacityPct,
                boolean popupOpacityEnabled,
                int popupOpacityPct,
                int thicknessPct,
                int depthPct,
                int refractionPct,
                int squishPct,
                boolean denseGrid) {
            this.enabled = enabled;
            this.edgePct = edgePct;
            this.tintPct = tintPct;
            this.dispPct = dispPct;
            this.lensEnabled = lensEnabled;
            this.jellyEnabled = jellyEnabled;
            this.tiltLightEnabled = tiltLightEnabled;
            this.releaseClick = releaseClick;
            this.releaseClickStrength = releaseClickStrength;
            this.translateGlow = translateGlow;
            this.frostPct = frostPct;
            this.backdropOpacityPct = backdropOpacityPct;
            this.popupOpacityEnabled = popupOpacityEnabled;
            this.popupOpacityPct = popupOpacityPct;
            this.thicknessPct = thicknessPct;
            this.depthPct = depthPct;
            this.refractionPct = refractionPct;
            this.squishPct = squishPct;
            this.denseGrid = denseGrid;
        }
    }

    private static final class Target {
        final View host;
        final boolean actionKey;
        final boolean pillShape;

        Target(View host, boolean actionKey, boolean pillShape) {
            this.host = host;
            this.actionKey = actionKey;
            this.pillShape = pillShape;
        }
    }
}
