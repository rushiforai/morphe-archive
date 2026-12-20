package dev.jason.gboardpatches.extension.secondtoolbar;

import android.app.Dialog;
import android.content.Context;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.Function;
import dev.jason.gboardpatches.extension.core.GboardReflect;

/** Persistent Second Toolbar Row mounted inside Gboard's vertical KeyboardHolder. */
public final class GboardSecondToolbarRuntime {
    static final String TOOLBAR_TAG = "gboard-second-toolbar-row",
            SURFACE_TAG = "gboard-second-toolbar-surface.keyboard-header-area",
            BUTTONS_CONTAINER_TAG = "gboard-second-toolbar-buttons";
    private static final String HEADER_HOLDER_ENTRY_NAME = "keyboard_header_view_holder",
            HEADER_AREA_TAG_MARKER = ".keyboard-header-area", ACCESS_POINT_ICON_TAG_MARKER = ".icon.for-access-point-icon";
    private static final int DEFAULT_BAR_HEIGHT_DP = 44, MIN_BASE_BAR_HEIGHT_DP = 36, MAX_BASE_BAR_HEIGHT_DP = 56,
            MIN_CUSTOM_BAR_HEIGHT_DP = 14, MAX_CUSTOM_BAR_HEIGHT_DP = 72, MIN_FALLBACK_ICON_SIZE_DP = 20, MAX_FALLBACK_ICON_SIZE_DP = 24,
            MIN_OFFICIAL_ICON_SIZE_DP = 16, MAX_OFFICIAL_ICON_SIZE_DP = 32, MIN_CUSTOM_ICON_SIZE_DP = 10, MAX_CUSTOM_ICON_SIZE_DP = 44,
            SCROLL_BUTTON_WIDTH_DP = 51, EVEN_DISTRIBUTE_MAX_BUTTONS = 7, MAX_ATTACH_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 140L;
    private static final long[] REFRESH_STEP_DELAYS_MS = {150L, 250L, 500L, 900L};

    private static final Object LOCK = new Object(), CALLBACK_TOKEN = new Object();
    private static volatile Handler mainHandler;
    private static volatile ToolbarHost toolbarHost;
    private static volatile int cachedHeaderHolderId, cachedOfficialIconSizePx, cachedIconTintUiMode = -1;
    private static volatile float cachedOfficialIconDensity = -1f;
    private static volatile HeaderAlignment cachedHeaderAlignment;
    private static volatile Integer cachedIconTintColor;
    private static long sessionGeneration;
    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<EditorInfo> activeEditor = new WeakReference<>(null);
    private static WeakReference<View> activeBar = new WeakReference<>(null), activeHeaderHolder = new WeakReference<>(null), observedHeaderHolder = new WeakReference<>(null);
    private static ToolbarState activeState;
    private static String activeButtonSignature = "";
    private static View.OnLayoutChangeListener headerLayoutListener;

    public interface ToolbarHost {
        ToolbarState loadState(Context context);
        boolean triggerButton(InputMethodService service, String token);
        default void maybeSyncCatalog(Context context) {}
        default void setEnabled(Context context, boolean enabled) {}
    }

    public static final class ToolbarButton {
        public final String token, label; public final Drawable icon; public final boolean disabled;
        public ToolbarButton(String token, String label, Drawable icon, boolean disabled) {
            this.token = token != null ? token.trim() : "";
            String clean = label != null ? label.trim() : "";
            this.label = clean.isEmpty() ? this.token : clean;
            this.icon = icon; this.disabled = disabled;
        }
    }

    public static final class ToolbarState {
        public final boolean enabled, positionAbove, catalogReady;
        public final String alignment;
        public final int visibleCount, iconScalePercent, rowHeightPercent, expectedButtonCount;
        public final List<ToolbarButton> buttons;

        public ToolbarState(boolean en, boolean posAbove, boolean ready, List<ToolbarButton> btns) {
            this(en, posAbove, GboardSecondToolbarConfig.DEFAULT_ALIGNMENT, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT,
                    GboardSecondToolbarConfig.DEFAULT_ICON_SCALE_PERCENT, GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT, ready, btns == null ? 0 : btns.size(), btns);
        }
        public ToolbarState(boolean en, boolean posAbove, String align, int iPct, int rPct, boolean ready, List<ToolbarButton> btns) {
            this(en, posAbove, align, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT, iPct, rPct, ready, btns == null ? 0 : btns.size(), btns);
        }
        public ToolbarState(boolean en, boolean posAbove, String align, int iPct, int rPct, boolean ready, int expected, List<ToolbarButton> btns) {
            this(en, posAbove, align, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT, iPct, rPct, ready, expected, btns);
        }
        public ToolbarState(boolean en, boolean posAbove, String align, int vis, int iPct, int rPct, boolean ready, int expected, List<ToolbarButton> btns) {
            this.enabled = en; this.positionAbove = posAbove; this.alignment = GboardSecondToolbarConfig.sanitizeAlignment(align);
            this.visibleCount = GboardSecondToolbarConfig.sanitizeVisibleCount(vis);
            this.iconScalePercent = GboardSecondToolbarConfig.sanitizeIconScalePercent(iPct);
            this.rowHeightPercent = GboardSecondToolbarConfig.sanitizeRowHeightPercent(rPct);
            this.catalogReady = ready;
            this.buttons = btns == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(btns));
            this.expectedButtonCount = Math.max(this.buttons.size(), expected);
        }
    }

    private GboardSecondToolbarRuntime() {}
    public static void setToolbarHost(ToolbarHost host) { toolbarHost = host; }

    public static void requestLiveRefresh() {
        runSafely(() -> {
            InputMethodService s; EditorInfo e; long gen;
            synchronized (LOCK) { s = activeService.get(); e = activeEditor.get(); gen = sessionGeneration; }
            if (s != null && e != null && isAttached()) postToMain(() -> attachIfReady(s, e, gen, 0), 0L);
        });
    }

    public static void onInputViewStarted(Object receiver) {
        runSafely(() -> {
            long gen; InputMethodService s = null; EditorInfo e = null;
            synchronized (LOCK) {
                gen = ++sessionGeneration;
                if (receiver instanceof InputMethodService ims) { s = ims; e = ims.getCurrentInputEditorInfo(); activeService = new WeakReference<>(ims); activeEditor = new WeakReference<>(e); }
                else { activeService.clear(); activeEditor.clear(); }
            }
            if (s == null || e == null) { detach(gen); return; }
            cancelPendingCallbacks();
            final InputMethodService fs = s; final EditorInfo fe = e;
            if (Looper.myLooper() == Looper.getMainLooper()) attachIfReady(fs, fe, gen, 0);
            else postToMain(() -> attachIfReady(fs, fe, gen, 0), 0L);
        });
    }

    public static void onSessionEnded() {
        runSafely(() -> { long gen; synchronized (LOCK) { gen = ++sessionGeneration; activeService.clear(); activeEditor.clear(); } cancelPendingCallbacks(); detach(gen); });
    }

    public static boolean toggleLive() {
        if (Looper.myLooper() == Looper.getMainLooper()) return toggleLiveOnMain();
        postToMain(GboardSecondToolbarRuntime::toggleLiveOnMain, 0L);
        return true;
    }

    private static boolean toggleLiveOnMain() {
        try {
            InputMethodService s; EditorInfo e; long gen;
            synchronized (LOCK) { s = activeService.get(); e = activeEditor.get(); gen = ++sessionGeneration; }
            cancelPendingCallbacks(); ToolbarHost host = toolbarHost;
            if (s == null || e == null || s.getCurrentInputEditorInfo() != e || host == null) return false;
            if (isAttached()) { host.setEnabled(s, false); detachNow(); return true; }
            ToolbarState cur = host.loadState(s);
            if (cur != null && cur.enabled && cur.buttons.isEmpty() && cur.catalogReady) { host.setEnabled(s, false); detachNow(); return true; }
            host.setEnabled(s, true); attachIfReady(s, e, gen, 0);
            return isAttached();
        } catch (Throwable ignored) { return false; }
    }

    static boolean isAttached() { View cur; synchronized (LOCK) { cur = activeBar.get(); } return cur != null && cur.getParent() != null; }

    static void attachIfReady(InputMethodService service, EditorInfo editor, long gen, int attempt) {
        try {
            if (!isSessionStillValid(service, editor, gen)) return;
            ToolbarHost host = toolbarHost; if (host == null) { detachNow(); return; }
            ToolbarState state = host.loadState(service);
            if (state == null || !state.enabled) { detachNow(); host.maybeSyncCatalog(service); return; }
            host.maybeSyncCatalog(service);
            if (state.buttons.isEmpty()) {
                if ((!state.catalogReady || state.expectedButtonCount > 0) && attempt < MAX_ATTACH_RETRIES) {
                    postToMain(() -> attachIfReady(service, editor, gen, attempt + 1), attempt == 0 ? 0L : RETRY_DELAY_MS * (attempt + 1));
                } else detachNow();
                return;
            }
            HeaderMountTarget target = resolveHeaderMountTarget(service);
            if (target == null) {
                if (attempt < MAX_ATTACH_RETRIES) postToMain(() -> attachIfReady(service, editor, gen, attempt + 1), attempt == 0 ? 0L : RETRY_DELAY_MS * (attempt + 1));
                else detachNow();
                return;
            }
            detachNow(); removeTaggedChildren(target.keyboardHolder);
            HeaderMetrics metrics = measureHeaderMetrics(target.keyboardHolder.getContext(), target.headerHolder, state.iconScalePercent, state.rowHeightPercent);
            View bar = buildToolbarView(target.keyboardHolder.getContext(), service, editor, gen, state, metrics, host);
            int hdrIdx = Math.max(0, target.keyboardHolder.indexOfChild(target.headerHolder));
            target.keyboardHolder.addView(bar, clamp(state.positionAbove ? hdrIdx : hdrIdx + 1, 0, target.keyboardHolder.getChildCount()), new LinearLayout.LayoutParams(-1, metrics.barHeightPx));
            String sig = buttonStateSignature(state);
            synchronized (LOCK) { activeBar = new WeakReference<>(bar); activeHeaderHolder = new WeakReference<>(target.headerHolder); activeState = state; activeButtonSignature = sig; }
            syncHeaderAppearance(bar, target.headerHolder, state);
            installHeaderLayoutObserver(bar, target.headerHolder, service, editor, gen, state);
            postToMain(() -> {
                if (!isSessionStillValid(service, editor, gen) || bar.getParent() != target.keyboardHolder) return;
                ToolbarState cur = currentActiveState();
                if (!syncHeaderAppearance(bar, target.headerHolder, cur != null ? cur : state)) {
                    postToMain(() -> {
                        if (isSessionStillValid(service, editor, gen) && bar.getParent() == target.keyboardHolder) {
                            ToolbarState latest = currentActiveState(); syncHeaderAppearance(bar, target.headerHolder, latest != null ? latest : state);
                        }
                    }, 120L);
                }
            }, 0L);
            if (needsButtonRefresh(state)) scheduleButtonRefresh(service, editor, gen, 0);
        } catch (Throwable ignored) { detachNow(); }
    }

    static boolean needsButtonRefresh(ToolbarState state) {
        if (state == null || !state.enabled) return false;
        if (!state.catalogReady || state.buttons.size() < state.expectedButtonCount) return true;
        for (ToolbarButton b : state.buttons) if (b.disabled) return true;
        return false;
    }

    static String buttonStateSignature(ToolbarState state) {
        if (state == null || state.buttons.isEmpty()) return "";
        StringBuilder sb = new StringBuilder(state.buttons.size() * 28);
        for (ToolbarButton b : state.buttons) sb.append(b.token).append(':').append(b.disabled ? '0' : '1').append(':').append(b.icon != null ? 'i' : 't').append(':').append(b.label).append('|');
        return sb.toString();
    }

    private static ToolbarState currentActiveState() { synchronized (LOCK) { return activeState; } }

    private static void scheduleButtonRefresh(InputMethodService s, EditorInfo e, long gen, int step) {
        if (step < 0 || step >= REFRESH_STEP_DELAYS_MS.length) return;
        postToMain(() -> {
            if (!isSessionStillValid(s, e, gen) || !needsButtonRefresh(currentActiveState())) return;
            ToolbarState latest = refreshMountedToolbarIfChanged(s, e, gen);
            if (latest != null && needsButtonRefresh(latest) && step + 1 < REFRESH_STEP_DELAYS_MS.length) scheduleButtonRefresh(s, e, gen, step + 1);
        }, REFRESH_STEP_DELAYS_MS[step]);
    }

    private static ToolbarState refreshMountedToolbarIfChanged(InputMethodService service, EditorInfo editor, long gen) {
        if (!isSessionStillValid(service, editor, gen)) return null;
        View bar, holder; ToolbarState prev; String prevSig;
        synchronized (LOCK) { bar = activeBar.get(); holder = activeHeaderHolder.get(); prev = activeState; prevSig = activeButtonSignature; }
        ToolbarHost host = toolbarHost;
        if (bar == null || bar.getParent() == null || prev == null || host == null) return null;
        ToolbarState next;
        try { next = host.loadState(service); } catch (Throwable ignored) { return prev; }
        if (next == null || !next.enabled) { detachNow(); return null; }
        try { host.maybeSyncCatalog(service); } catch (Throwable ignored) {}
        if (next.buttons.isEmpty()) return prev;
        if (next.positionAbove != prev.positionAbove) { attachIfReady(service, editor, gen, 0); return null; }
        if (!isSessionStillValid(service, editor, gen)) return null;
        String nextSig = buttonStateSignature(next);
        boolean styleChanged = !next.alignment.equals(prev.alignment) || next.visibleCount != prev.visibleCount
                || next.iconScalePercent != prev.iconScalePercent || next.rowHeightPercent != prev.rowHeightPercent;
        synchronized (LOCK) { if (sessionGeneration != gen || activeBar.get() != bar) return null; activeState = next; activeButtonSignature = nextSig; }
        if (!nextSig.equals(prevSig)) {
            if (bar.findViewWithTag(BUTTONS_CONTAINER_TAG) instanceof LinearLayout buttonsRow) {
                View surface = bar.findViewWithTag(SURFACE_TAG);
                HeaderMetrics m = measureHeaderMetrics(bar.getContext(), holder, next.iconScalePercent, next.rowHeightPercent);
                populateButtonsRow(bar.getContext(), surface instanceof HorizontalScrollView hsv ? hsv : null, buttonsRow, service, editor, gen, next, m, host);
                if (holder != null) syncHeaderAppearance(bar, holder, next); else applyHeaderMetrics(bar, m);
            }
        } else if (styleChanged && holder != null) syncHeaderAppearance(bar, holder, next);
        return next;
    }

    private static void installHeaderLayoutObserver(View bar, View holder, InputMethodService service, EditorInfo editor, long gen, ToolbarState state) {
        detachHeaderLayoutObserver();
        if (holder == null) return;
        WeakReference<InputMethodService> sRef = new WeakReference<>(service); WeakReference<View> bRef = new WeakReference<>(bar);
        View.OnLayoutChangeListener listener = (v, l, t, r, b, ol, ot, or, ob) -> runSafely(() -> {
            int newW = r - l; if ((newW == or - ol && (b - t) == (ob - ot)) || newW <= 0) return;
            InputMethodService cs = sRef.get(); View cb = bRef.get();
            if (cs == null || cb == null || !isSessionStillValid(cs, editor, gen) || cb.getParent() == null) { detachHeaderLayoutObserver(); return; }
            ToolbarState cur = currentActiveState();
            if (needsButtonRefresh(cur)) { ToolbarState ref = refreshMountedToolbarIfChanged(cs, editor, gen); if (ref != null) cur = ref; }
            if (cb.getParent() != null) syncHeaderAppearance(cb, v, cur != null ? cur : state);
        });
        holder.addOnLayoutChangeListener(listener);
        synchronized (LOCK) { observedHeaderHolder = new WeakReference<>(holder); headerLayoutListener = listener; }
    }

    private static void detachHeaderLayoutObserver() {
        View holder; View.OnLayoutChangeListener listener;
        synchronized (LOCK) { holder = observedHeaderHolder.get(); listener = headerLayoutListener; observedHeaderHolder.clear(); headerLayoutListener = null; }
        if (holder != null && listener != null) try { holder.removeOnLayoutChangeListener(listener); } catch (Throwable ignored) {}
    }

    private static void detach(long expectedGen) {
        if (Looper.myLooper() == Looper.getMainLooper()) detachIfGenerationMatches(expectedGen);
        else postToMain(() -> detachIfGenerationMatches(expectedGen), 0L);
    }

    private static void detachIfGenerationMatches(long expectedGen) { synchronized (LOCK) { if (sessionGeneration != expectedGen) return; } detachNow(); }

    private static void detachNow() {
        cancelPendingCallbacks(); detachHeaderLayoutObserver();
        View cur; synchronized (LOCK) { cur = activeBar.get(); activeBar.clear(); activeHeaderHolder.clear(); activeState = null; activeButtonSignature = ""; }
        if (cur != null && cur.getParent() instanceof ViewGroup g) { g.removeView(cur); g.requestLayout(); }
    }

    static HeaderMountTarget resolveHeaderMountTarget(InputMethodService service) {
        if (service == null) return null;
        try {
            Dialog d = service.getWindow(); Window w = d == null ? null : d.getWindow(); View decor = w == null ? null : w.getDecorView();
            if (decor == null) return null;
            View root = decor.findViewById(android.R.id.inputArea), hh = findHeaderHolder(root != null ? root : decor);
            ViewParent p = hh == null ? null : hh.getParent();
            return (p instanceof LinearLayout kh && kh.getOrientation() == LinearLayout.VERTICAL) ? new HeaderMountTarget(kh, hh) : null;
        } catch (Throwable ignored) { return null; }
    }

    private static <T> T walkTree(View cur, boolean reqVis, int maxDepth, int depth, Function<View, T> fn) {
        if (cur == null || depth > maxDepth || (reqVis && cur.getVisibility() != View.VISIBLE)) return null;
        T hit = fn.apply(cur);
        if (hit != null) return hit;
        if (cur instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) {
            T childHit = walkTree(g.getChildAt(i), reqVis, maxDepth, depth + 1, fn);
            if (childHit != null) return childHit;
        }
        return null;
    }

    private static View findHeaderHolder(View root) {
        if (root == null) return null;
        int cachedId = cachedHeaderHolderId;
        if (cachedId != 0) { View f = root.findViewById(cachedId); if (f != null && f.getVisibility() == View.VISIBLE && isHeaderHolderView(f)) return f; }
        Function<View, View> matcher = v -> { if (isHeaderHolderView(v)) { cachedHeaderHolderId = v.getId(); return v; } return null; };
        View vis = walkTree(root, true, 20, 0, matcher);
        if (vis != null) return vis;
        if (cachedId != 0) { View f = root.findViewById(cachedId); if (f != null && isHeaderHolderView(f)) return f; cachedHeaderHolderId = 0; }
        return walkTree(root, false, 20, 0, matcher);
    }

    private static boolean isHeaderHolderView(View view) {
        if (view == null || view.getId() == View.NO_ID) return false;
        try { return HEADER_HOLDER_ENTRY_NAME.equals(view.getResources().getResourceEntryName(view.getId())); } catch (Throwable ignored) { return false; }
    }

    static HeaderMetrics measureHeaderMetrics(Context ctx, View headerHolder) {
        return measureHeaderMetrics(ctx, headerHolder, GboardSecondToolbarConfig.DEFAULT_ICON_SCALE_PERCENT, GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT);
    }

    static HeaderMetrics measureHeaderMetrics(Context ctx, View headerHolder, int iconScalePct, int rowHeightPct) {
        int baseBarH = dp(ctx, DEFAULT_BAR_HEIGHT_DP);
        if (headerHolder != null) {
            int measured = headerHolder.getHeight();
            if (measured <= 0 && headerHolder.getLayoutParams() != null) measured = headerHolder.getLayoutParams().height;
            if (measured > 0) baseBarH = clamp(measured, dp(ctx, MIN_BASE_BAR_HEIGHT_DP), dp(ctx, MAX_BASE_BAR_HEIGHT_DP));
        }
        int baseIcon = resolveBaseIconSizePx(ctx, headerHolder, baseBarH);
        int safeRow = GboardSecondToolbarConfig.sanitizeRowHeightPercent(rowHeightPct), safeIcon = GboardSecondToolbarConfig.sanitizeIconScalePercent(iconScalePct);
        int iconSize = clamp(Math.round(baseIcon * (safeIcon / 100f)), dp(ctx, MIN_CUSTOM_ICON_SIZE_DP), dp(ctx, MAX_CUSTOM_ICON_SIZE_DP));
        int tightH = Math.max(dp(ctx, MIN_CUSTOM_BAR_HEIGHT_DP), iconSize), refH = Math.max(tightH, baseBarH);
        int rawH = safeRow <= GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT ? Math.round(tightH + (refH - tightH) * (safeRow / 100f)) : Math.round(refH * (safeRow / 100f));
        return new HeaderMetrics(clamp(rawH, tightH, Math.max(tightH, dp(ctx, MAX_CUSTOM_BAR_HEIGHT_DP))), iconSize);
    }

    private static int resolveBaseIconSizePx(Context ctx, View headerHolder, int baseBarH) {
        float density = ctx != null ? ctx.getResources().getDisplayMetrics().density : 1f;
        if (headerHolder != null) {
            int minPx = dp(ctx, MIN_OFFICIAL_ICON_SIZE_DP), maxPx = dp(ctx, 34);
            Integer m = findMatchingIconSize(headerHolder, minPx, maxPx, true, true);
            if (m == null) m = findMatchingIconSize(headerHolder, minPx, maxPx, true, false);
            if (m == null) m = findMatchingIconSize(headerHolder, minPx, maxPx, false, false);
            if (m != null) { int c = clamp(m, minPx, dp(ctx, MAX_OFFICIAL_ICON_SIZE_DP)); cachedOfficialIconSizePx = c; cachedOfficialIconDensity = density; return c; }
        }
        if (cachedOfficialIconSizePx > 0 && Math.abs(cachedOfficialIconDensity - density) < 0.01f) return cachedOfficialIconSizePx;
        return clamp(Math.round(baseBarH * 0.50f), dp(ctx, MIN_FALLBACK_ICON_SIZE_DP), dp(ctx, MAX_FALLBACK_ICON_SIZE_DP));
    }

    private static Integer findMatchingIconSize(View root, int minPx, int maxPx, boolean reqApTag, boolean excludeEntry) {
        return walkTree(root, true, 14, 0, cur -> {
            if (!(cur instanceof ImageView iv) || iv.getDrawable() == null) return null;
            String tag = iv.getTag() instanceof String s ? s : "";
            if ((!reqApTag || tag.contains(ACCESS_POINT_ICON_TAG_MARKER)) && (!excludeEntry || !tag.contains(".entry"))) {
                int size = measureImageViewVisualSizePx(iv);
                if (size >= minPx && size <= maxPx) return size;
            }
            return null;
        });
    }

    private static int measureImageViewVisualSizePx(ImageView iv) {
        ViewGroup.LayoutParams lp = iv.getLayoutParams();
        int h = iv.getHeight() - iv.getPaddingTop() - iv.getPaddingBottom();
        if (h <= 0 && lp != null && lp.height > 0) h = lp.height - iv.getPaddingTop() - iv.getPaddingBottom();
        int w = iv.getWidth() - iv.getPaddingLeft() - iv.getPaddingRight();
        if (w <= 0 && lp != null && lp.width > 0) w = lp.width - iv.getPaddingLeft() - iv.getPaddingRight();
        int content = (h > 0 && w > 0) ? Math.min(h, w) : Math.max(h, w);
        if (content <= 0) return 0;
        ImageView.ScaleType st = iv.getScaleType();
        if ((st == ImageView.ScaleType.CENTER_INSIDE || st == ImageView.ScaleType.CENTER) && iv.getDrawable() != null) {
            int max = Math.max(iv.getDrawable().getIntrinsicHeight(), iv.getDrawable().getIntrinsicWidth());
            if (max > 0 && max < content) return max;
        }
        return content;
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }

    static boolean syncHeaderAppearance(View v, View h, int iconSizePx) {
        if (v == null || h == null) return false;
        syncHeaderBackground(v, h);
        return syncHeaderAlignment(v, h, iconSizePx, GboardSecondToolbarConfig.DEFAULT_ALIGNMENT) && syncHeaderIconTint(v, h) && h.getWidth() > 0;
    }

    static boolean syncHeaderAppearance(View toolbarView, View headerHolder, ToolbarState state) {
        if (toolbarView == null || headerHolder == null) return false;
        int iconScale = state != null ? state.iconScalePercent : GboardSecondToolbarConfig.DEFAULT_ICON_SCALE_PERCENT;
        int rowScale = state != null ? state.rowHeightPercent : GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT;
        String align = state != null ? state.alignment : GboardSecondToolbarConfig.DEFAULT_ALIGNMENT;
        int visible = state != null ? state.visibleCount : GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT;
        HeaderMetrics metrics = measureHeaderMetrics(toolbarView.getContext(), headerHolder, iconScale, rowScale);
        applyHeaderMetrics(toolbarView, metrics);
        syncHeaderBackground(toolbarView, headerHolder);
        return syncHeaderAlignment(toolbarView, headerHolder, metrics.iconSizePx, align, visible) && syncHeaderIconTint(toolbarView, headerHolder) && headerHolder.getWidth() > 0;
    }

    static void applyHeaderMetrics(View toolbarView, HeaderMetrics metrics) {
        if (toolbarView == null || metrics == null) return;
        ViewGroup.LayoutParams barLp = toolbarView.getLayoutParams();
        if (barLp != null && barLp.height != metrics.barHeightPx) { barLp.height = metrics.barHeightPx; toolbarView.setLayoutParams(barLp); }
        if (!(toolbarView.findViewWithTag(BUTTONS_CONTAINER_TAG) instanceof ViewGroup buttonsRow)) return;
        int buttonH = Math.max(dp(toolbarView.getContext(), MIN_CUSTOM_BAR_HEIGHT_DP), metrics.barHeightPx);
        boolean changed = false;
        for (int i = 0; i < buttonsRow.getChildCount(); i++) {
            View item = buttonsRow.getChildAt(i); ViewGroup.LayoutParams itemLp = item.getLayoutParams();
            if (itemLp != null && itemLp.height != buttonH) { itemLp.height = buttonH; item.setLayoutParams(itemLp); changed = true; }
            if (item instanceof ViewGroup g && g.getChildCount() > 0 && g.getChildAt(0) instanceof ImageView iv) {
                ViewGroup.LayoutParams ilp = iv.getLayoutParams();
                if (ilp != null && (ilp.width != metrics.iconSizePx || ilp.height != metrics.iconSizePx)) { ilp.width = metrics.iconSizePx; ilp.height = metrics.iconSizePx; iv.setLayoutParams(ilp); changed = true; }
            }
        }
        if (changed) buttonsRow.requestLayout();
    }

    static void syncHeaderBackground(View toolbarView, View headerHolder) {
        if (toolbarView == null || headerHolder == null) return;
        Resources res = toolbarView.getResources();
        toolbarView.setBackground(cloneDrawable(headerHolder.getBackground(), res));
        View surface = toolbarView.findViewWithTag(SURFACE_TAG);
        if (surface != null) {
            Drawable src = findHeaderAreaBackground(headerHolder), bg = cloneDrawable(src, res);
            if (bg == null && src != null) {
                Integer c = extractSolidColor(src);
                if (c != null) { ColorDrawable solid = new ColorDrawable(c); solid.setAlpha(src.getAlpha()); bg = solid; }
            }
            surface.setBackground(bg);
        }
    }

    static boolean syncHeaderAlignment(View v, View h, int iconPx) { return syncHeaderAlignment(v, h, iconPx, GboardSecondToolbarConfig.DEFAULT_ALIGNMENT, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT); }
    static boolean syncHeaderAlignment(View v, View h, int iconPx, String align) { return syncHeaderAlignment(v, h, iconPx, align, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT); }

    static boolean syncHeaderAlignment(View toolbarView, View headerHolder, int iconSizePx, String alignmentMode, int visibleCount) {
        if (toolbarView == null || headerHolder == null) return false;
        String mode = GboardSecondToolbarConfig.sanitizeAlignment(alignmentMode);
        int safeVisible = GboardSecondToolbarConfig.sanitizeVisibleCount(visibleCount), headerW = headerHolder.getWidth();
        if (safeVisible != GboardSecondToolbarConfig.VISIBLE_COUNT_MATCH_PRIMARY) {
            if (headerW <= 0) return false;
            int slotW = resolveIndependentSlotWidthPx(toolbarView.getContext(), headerW, iconSizePx, safeVisible);
            applyHeaderAlignment(toolbarView, new HeaderAlignment(headerW, slotW * 0.5f, slotW), iconSizePx, mode, safeVisible);
            return true;
        }
        HeaderAlignment live = measureHeaderAlignment(headerHolder), eff = live;
        if (live != null) cachedHeaderAlignment = live;
        else if (cachedHeaderAlignment != null && headerW > 0 && cachedHeaderAlignment.headerWidthPx == headerW) eff = cachedHeaderAlignment;
        if (eff != null) applyHeaderAlignment(toolbarView, eff, iconSizePx, mode, safeVisible);
        else if (!GboardSecondToolbarConfig.ALIGNMENT_LEFT.equals(mode)) {
            int step = Math.max(dp(toolbarView.getContext(), SCROLL_BUTTON_WIDTH_DP), iconSizePx + dp(toolbarView.getContext(), 24));
            applyHeaderAlignment(toolbarView, new HeaderAlignment(headerW, step * 0.5f, step), iconSizePx, mode, safeVisible);
        }
        return live != null;
    }

    static int resolveIndependentSlotWidthPx(Context ctx, int viewportW, int iconPx, int visibleCount) {
        int safeIcon = Math.max(0, iconPx), safeVis = GboardSecondToolbarConfig.sanitizeVisibleCount(visibleCount);
        int minSlot = Math.max(dp(ctx, 32), safeIcon + dp(ctx, 8)), fallback = Math.max(dp(ctx, SCROLL_BUTTON_WIDTH_DP), safeIcon + dp(ctx, 24));
        if (viewportW <= 0 || safeVis <= GboardSecondToolbarConfig.VISIBLE_COUNT_MATCH_PRIMARY) return Math.max(minSlot, fallback);
        int usable = Math.max(0, viewportW - dp(ctx, 4) * 2);
        return usable <= 0 ? Math.max(minSlot, fallback) : Math.max(minSlot, usable / safeVis);
    }

    static HeaderAlignment measureHeaderAlignment(View headerHolder) {
        if (headerHolder == null || headerHolder.getWidth() <= 0) return null;
        int headerW = headerHolder.getWidth(); Context ctx = headerHolder.getContext();
        List<Float> raw = new ArrayList<>();
        walkTree(headerHolder, true, 14, 0, cur -> {
            if (cur instanceof ImageView iv && iv.getDrawable() != null && iv.getWidth() > 0 && iv.getHeight() > 0) {
                String tag = iv.getTag() instanceof String s ? s : "";
                if (tag.contains(".icon") && !tag.contains(".background-icon")) {
                    float x = iv.getWidth() * 0.5f; View c = iv;
                    for (int g = 0; c != null && c != headerHolder && g++ < 24; c = c.getParent() instanceof View p ? p : null) {
                        if (c.getVisibility() != View.VISIBLE) { c = null; break; }
                        x += c.getLeft() + c.getTranslationX();
                    }
                    if (c == headerHolder && x > 0f && x < headerW) raw.add(x);
                }
            }
            return null;
        });
        if (raw.size() < 2) return null;
        Collections.sort(raw);
        float minDist = dp(ctx, 16); List<Float> centers = new ArrayList<>(raw.size());
        for (float cx : raw) if (centers.isEmpty() || cx - centers.get(centers.size() - 1) >= minDist) centers.add(cx);
        if (centers.size() < 2) return null;
        float minStep = dp(ctx, 32), maxStep = dp(ctx, 96); List<Float> deltas = new ArrayList<>(centers.size() - 1);
        for (int i = 0; i < centers.size() - 1; i++) { float d = centers.get(i + 1) - centers.get(i); if (d >= minStep && d <= maxStep) deltas.add(d); }
        if (deltas.isEmpty()) return null;
        Collections.sort(deltas);
        int stepPx = Math.max(dp(ctx, 36), Math.round(deltas.get(deltas.size() / 2)));
        float firstX = centers.get(0);
        while (firstX - stepPx >= stepPx * 0.25f) firstX -= stepPx;
        return (firstX < dp(ctx, 12) || firstX >= headerW) ? null : new HeaderAlignment(headerW, firstX, stepPx);
    }

    static void applyHeaderAlignment(View v, HeaderAlignment a, int iconPx) { applyHeaderAlignment(v, a, iconPx, GboardSecondToolbarConfig.DEFAULT_ALIGNMENT, GboardSecondToolbarConfig.VISIBLE_COUNT_MATCH_PRIMARY); }
    static void applyHeaderAlignment(View v, HeaderAlignment a, int iconPx, String align) { applyHeaderAlignment(v, a, iconPx, align, GboardSecondToolbarConfig.VISIBLE_COUNT_MATCH_PRIMARY); }

    static void applyHeaderAlignment(View toolbarView, HeaderAlignment alignment, int iconSizePx, String alignmentMode, int visibleCount) {
        if (toolbarView == null || alignment == null || alignment.stepPx <= 0) return;
        View surface = toolbarView.findViewWithTag(SURFACE_TAG);
        if (!(toolbarView.findViewWithTag(BUTTONS_CONTAINER_TAG) instanceof LinearLayout row) || row.getChildCount() == 0) return;
        String mode = GboardSecondToolbarConfig.sanitizeAlignment(alignmentMode);
        int safeVis = GboardSecondToolbarConfig.sanitizeVisibleCount(visibleCount), stepPx = alignment.stepPx, count = row.getChildCount();
        boolean syncPrimary = safeVis == GboardSecondToolbarConfig.VISIBLE_COUNT_MATCH_PRIMARY;
        Context ctx = toolbarView.getContext();
        int viewportW = alignment.headerWidthPx > 0 ? alignment.headerWidthPx : (surface != null ? surface.getWidth() : 0);

        if (GboardSecondToolbarConfig.ALIGNMENT_CENTER.equals(mode)) {
            boolean fits = viewportW <= 0 ? count <= (syncPrimary ? EVEN_DISTRIBUTE_MAX_BUTTONS : safeVis) : (syncPrimary || count <= safeVis) && (long) count * stepPx <= viewportW;
            applyAlignmentCommon(surface, row, fits, fits ? Gravity.CENTER : (Gravity.CENTER_VERTICAL | Gravity.START), fits ? 0 : dp(ctx, 4), stepPx, false);
        } else if (GboardSecondToolbarConfig.ALIGNMENT_EVEN.equals(mode)) {
            int padH = dp(ctx, 4), minSlot = syncPrimary ? Math.max(dp(ctx, 44), iconSizePx + dp(ctx, 16)) : Math.max(dp(ctx, 32), iconSizePx + dp(ctx, 8));
            boolean fits = syncPrimary ? (viewportW <= 0 ? count <= EVEN_DISTRIBUTE_MAX_BUTTONS : count * minSlot + padH * 2 <= viewportW)
                    : (count <= safeVis && (viewportW <= 0 || count * minSlot + padH * 2 <= viewportW));
            applyAlignmentCommon(surface, row, fits, Gravity.CENTER_VERTICAL | Gravity.START, padH, stepPx, fits);
        } else if (!syncPrimary) {
            applyAlignmentCommon(surface, row, false, Gravity.CENTER_VERTICAL | Gravity.START, dp(ctx, 4), stepPx, false);
        } else {
            int startOffset = Math.round(alignment.firstCenterX - stepPx * 0.5f);
            if (startOffset >= 0) { applyAlignmentCommon(surface, row, false, Gravity.CENTER_VERTICAL | Gravity.START, startOffset, stepPx, false); return; }
            boolean changed = setFillViewport(surface, false);
            row.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            if (setPad(row, 0, 0)) changed = true;
            int shift = Math.min(-startOffset, Math.max(0, (stepPx - iconSizePx - dp(ctx, 4)) / 2));
            for (int i = 0; i < count; i++) {
                View c = row.getChildAt(i);
                if (setPad(c, 0, i == 0 ? shift : 0)) changed = true;
                if (updateChildLayout(c, i == 0 ? stepPx - shift : stepPx, 0f)) changed = true;
            }
            if (changed) row.requestLayout();
        }
    }

    private static void applyAlignmentCommon(View surface, LinearLayout row, boolean fillViewport, int gravity, int padH, int slotW, boolean evenWeight) {
        boolean changed = setFillViewport(surface, fillViewport);
        row.setGravity(gravity);
        if (setPad(row, padH, padH)) changed = true;
        for (int i = 0; i < row.getChildCount(); i++) {
            View c = row.getChildAt(i);
            if (setPad(c, 0, 0)) changed = true;
            if (updateChildLayout(c, evenWeight ? 0 : slotW, evenWeight ? 1f : 0f)) changed = true;
        }
        if (changed) row.requestLayout();
    }

    private static boolean setFillViewport(View s, boolean fill) {
        if (s instanceof HorizontalScrollView hsv && hsv.isFillViewport() != fill) { hsv.setFillViewport(fill); return true; }
        return false;
    }

    private static boolean setPad(View v, int start, int end) {
        if (v.getPaddingStart() == start && v.getPaddingEnd() == end) return false;
        v.setPaddingRelative(start, 0, end, 0); return true;
    }

    private static boolean updateChildLayout(View child, int widthPx, float weight) {
        ViewGroup.LayoutParams lp = child.getLayoutParams();
        if (lp instanceof LinearLayout.LayoutParams llp) {
            if (llp.width != widthPx || llp.weight != weight) { llp.width = widthPx; llp.weight = weight; child.setLayoutParams(llp); return true; }
        } else if (lp != null && lp.width != widthPx && weight == 0f) { lp.width = widthPx; child.setLayoutParams(lp); return true; }
        return false;
    }

    static boolean syncHeaderIconTint(View toolbarView, View headerHolder) {
        if (toolbarView == null || headerHolder == null) return false;
        int uiMode = nightUiMode(toolbarView.getContext());
        Integer liveTint = extractOfficialIconTint(headerHolder), eff = liveTint;
        if (liveTint != null) { cachedIconTintColor = liveTint; cachedIconTintUiMode = uiMode; }
        else if (cachedIconTintUiMode == uiMode) eff = cachedIconTintColor;
        if (eff != null) applyToolbarIconTint(toolbarView, eff);
        return liveTint != null;
    }

    private static int nightUiMode(Context ctx) {
        return ctx == null ? Configuration.UI_MODE_NIGHT_UNDEFINED : (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK);
    }

    static Integer extractOfficialIconTint(View headerHolder) {
        if (headerHolder == null) return null;
        ImageView preferred = findApIcon(headerHolder, true);
        Integer color = preferred == null ? null : extractImageViewTintColor(preferred);
        if (color != null) return color;
        ImageView fallback = findApIcon(headerHolder, false);
        return (fallback != null && fallback != preferred) ? extractImageViewTintColor(fallback) : null;
    }

    private static ImageView findApIcon(View root, boolean excludeEntry) {
        return walkTree(root, true, 14, 0, cur -> {
            if (cur instanceof ImageView iv && iv.getDrawable() != null) {
                String tag = iv.getTag() instanceof String s ? s : "";
                if (tag.contains(ACCESS_POINT_ICON_TAG_MARKER) && (!excludeEntry || (!tag.contains(".entry") && iv.isEnabled() && iv.getAlpha() >= 0.85f))) return iv;
            }
            return null;
        });
    }

    static Integer extractImageViewTintColor(ImageView iv) {
        if (iv == null) return null;
        ColorStateList tintList = iv.getImageTintList();
        if (tintList != null) {
            int color = tintList.getColorForState(iv.getDrawableState(), tintList.getDefaultColor());
            if (Color.alpha(color) >= 32) return color;
        }
        ColorFilter filter = iv.getColorFilter(); Drawable drawable = iv.getDrawable();
        if (filter == null && drawable != null) filter = drawable.getColorFilter();
        if (filter != null) { Integer f = extractColorFromFilter(filter); if (f != null) return f; }
        if (drawable != null) {
            Integer direct = extractSolidColor(drawable);
            return (direct != null && Color.alpha(direct) >= 32) ? direct : sampleDrawableForegroundColor(drawable);
        }
        return null;
    }

    private static Integer extractColorFromFilter(ColorFilter filter) {
        if (filter == null) return null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && filter instanceof BlendModeColorFilter b && Color.alpha(b.getColor()) >= 32) return b.getColor();
        Bitmap probe = null;
        try {
            probe = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            Paint p = new Paint(); p.setColor(Color.WHITE); p.setColorFilter(filter);
            new Canvas(probe).drawRect(0f, 0f, 1f, 1f, p);
            int px = probe.getPixel(0, 0);
            return Color.alpha(px) >= 32 ? px : null;
        } catch (Throwable ignored) { return null; }
        finally { if (probe != null) probe.recycle(); }
    }

    private static Integer sampleDrawableForegroundColor(Drawable drawable) {
        final int size = 24;
        Bitmap bitmap = null; Drawable copy = cloneDrawable(drawable, null);
        Drawable target = copy != null ? copy : drawable;
        Rect saved = copy != null ? null : new Rect(drawable.getBounds());
        try {
            bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            target.setBounds(0, 0, size, size); target.draw(new Canvas(bitmap));
            int[] pixels = new int[size * size]; bitmap.getPixels(pixels, 0, size, 0, 0, size, size);
            int maxAlpha = 0; for (int p : pixels) maxAlpha = Math.max(maxAlpha, Color.alpha(p));
            if (maxAlpha < 32) return null;
            int thresh = Math.max(32, Math.round(maxAlpha * 0.75f)), count = 0;
            long r = 0, g = 0, b = 0, a = 0;
            for (int p : pixels) { int al = Color.alpha(p); if (al >= thresh) { r += Color.red(p); g += Color.green(p); b += Color.blue(p); a += al; count++; } }
            return count == 0 ? null : Color.argb((int) (a / count), (int) (r / count), (int) (g / count), (int) (b / count));
        } catch (Throwable ignored) { return null; }
        finally { if (saved != null) try { drawable.setBounds(saved); } catch (Throwable ignored) {} if (bitmap != null) bitmap.recycle(); }
    }

    private static Integer extractSolidColor(Drawable src) {
        for (int depth = 0; depth < 8 && src != null; depth++) {
            if (src instanceof ColorDrawable cd) return cd.getColor();
            if (src instanceof GradientDrawable gd && gd.getColor() != null) return gd.getColor().getColorForState(gd.getState(), gd.getColor().getDefaultColor());
            if (src instanceof DrawableWrapper w) src = w.getDrawable(); else break;
        }
        return null;
    }

    private static void applyToolbarIconTint(View toolbarView, int tintColor) {
        if (!(toolbarView.findViewWithTag(BUTTONS_CONTAINER_TAG) instanceof ViewGroup buttonsRow)) return;
        int rippleColor = (tintColor & 0x00FFFFFF) | 0x26000000, rippleRadius = dp(toolbarView.getContext(), 18);
        ColorStateList rippleColors = ColorStateList.valueOf(rippleColor);
        for (int i = 0; i < buttonsRow.getChildCount(); i++) {
            View item = buttonsRow.getChildAt(i);
            if (item.getBackground() instanceof RippleDrawable r) r.setColor(rippleColors); else item.setBackground(circleRipple(rippleColor, rippleRadius));
            if (item instanceof ViewGroup g && g.getChildCount() > 0) {
                View c = g.getChildAt(0);
                if (c instanceof ImageView iv && iv.getDrawable() != null) { iv.getDrawable().mutate().setColorFilter(tintColor, PorterDuff.Mode.SRC_IN); iv.invalidate(); }
                else if (c instanceof TextView tv && tv.getCurrentTextColor() != tintColor) tv.setTextColor(tintColor);
            }
        }
    }

    static Drawable findHeaderAreaBackground(View headerHolder) {
        if (headerHolder == null) return null;
        Drawable d = findBgByRule(headerHolder, true);
        return d != null ? d : findBgByRule(headerHolder, false);
    }

    private static Drawable findBgByRule(View root, boolean reqTag) {
        return walkTree(root, true, 10, 0, cur -> {
            if (cur == root) return null;
            Drawable bg = cur.getBackground();
            if (bg == null || bg instanceof RippleDrawable) return null;
            String tag = cur.getTag() instanceof String s ? s : "";
            return (reqTag ? tag.contains(HEADER_AREA_TAG_MARKER) : (!(cur instanceof ImageView) && !(cur instanceof TextView) && !tag.contains(".for-access-point"))) ? bg : null;
        });
    }

    private static Drawable cloneDrawable(Drawable source, Resources resources) {
        if (source == null) return null;
        try {
            Drawable.ConstantState st = source.getConstantState();
            Drawable copy = st != null ? (resources != null ? st.newDrawable(resources) : st.newDrawable())
                    : (source instanceof ColorDrawable cd ? new ColorDrawable(cd.getColor()) : null);
            if (copy == null) return null;
            copy = copy.mutate();
            if (copy.getAlpha() != source.getAlpha()) copy.setAlpha(source.getAlpha());
            if (source.getColorFilter() != null) copy.setColorFilter(source.getColorFilter());
            return copy;
        } catch (Throwable ignored) {
            if (source instanceof ColorDrawable cd) { ColorDrawable copy = new ColorDrawable(cd.getColor()); copy.setAlpha(source.getAlpha()); return copy; }
            return null;
        }
    }

    private static View buildToolbarView(Context ctx, InputMethodService s, EditorInfo e, long gen, ToolbarState st, HeaderMetrics m, ToolbarHost host) {
        LinearLayout outer = new LinearLayout(ctx); outer.setTag(TOOLBAR_TAG); outer.setOrientation(LinearLayout.VERTICAL); outer.setBackgroundColor(Color.TRANSPARENT);
        HorizontalScrollView scroll = new HorizontalScrollView(ctx); scroll.setTag(SURFACE_TAG); scroll.setHorizontalScrollBarEnabled(false); scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        LinearLayout buttonsRow = new LinearLayout(ctx); buttonsRow.setTag(BUTTONS_CONTAINER_TAG); buttonsRow.setOrientation(LinearLayout.HORIZONTAL);
        populateButtonsRow(ctx, scroll, buttonsRow, s, e, gen, st, m, host);
        scroll.addView(buttonsRow, new HorizontalScrollView.LayoutParams(-2, -1));
        outer.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        return outer;
    }

    private static void populateButtonsRow(Context ctx, HorizontalScrollView scroll, LinearLayout row, InputMethodService s, EditorInfo e, long gen, ToolbarState st, HeaderMetrics m, ToolbarHost host) {
        int uiMode = nightUiMode(ctx); Integer tintCached = cachedIconTintColor;
        int iconTint = (tintCached != null && cachedIconTintUiMode == uiMode) ? tintCached : (uiMode == Configuration.UI_MODE_NIGHT_YES ? 0xFFE8EAED : 0xFF444746);
        int ripple = (tintCached != null && cachedIconTintUiMode == uiMode) ? ((iconTint & 0x00FFFFFF) | 0x26000000) : (uiMode == Configuration.UI_MODE_NIGHT_YES ? 0x33FFFFFF : 0x22000000);
        boolean center = GboardSecondToolbarConfig.ALIGNMENT_CENTER.equals(st.alignment), even = GboardSecondToolbarConfig.ALIGNMENT_EVEN.equals(st.alignment);
        boolean fits = st.buttons.size() <= (st.visibleCount > 0 ? st.visibleCount : EVEN_DISTRIBUTE_MAX_BUTTONS);
        if (scroll != null) scroll.setFillViewport((center || even) && fits);
        row.removeAllViews();
        row.setGravity(center && fits ? Gravity.CENTER : (Gravity.CENTER_VERTICAL | Gravity.START));
        int hPad = (center && fits) ? 0 : dp(ctx, 4); row.setPadding(hPad, 0, hPad, 0);
        int iconSz = m.iconSizePx, btnH = Math.max(dp(ctx, MIN_CUSTOM_BAR_HEIGHT_DP), m.barHeightPx);
        int rippleRad = Math.min(dp(ctx, 18), Math.max(dp(ctx, 8), btnH / 2)), btnW = Math.max(dp(ctx, SCROLL_BUTTON_WIDTH_DP), iconSz + dp(ctx, 24));
        for (ToolbarButton btn : st.buttons) {
            row.addView(buildButtonView(ctx, iconTint, ripple, btn, iconSz, rippleRad, s, e, gen, host),
                    even && fits ? new LinearLayout.LayoutParams(0, btnH, 1f) : new LinearLayout.LayoutParams(btnW, btnH));
        }
    }

    private static View buildButtonView(Context ctx, int iconTint, int ripple, ToolbarButton btn, int iconPx, int ripplePx,
            InputMethodService s, EditorInfo e, long gen, ToolbarHost host) {
        FrameLayout c = new FrameLayout(ctx); c.setTag(btn.token); c.setContentDescription(btn.label);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) c.setTooltipText(btn.label);
        c.setClickable(!btn.disabled); c.setEnabled(!btn.disabled); c.setFocusable(false); c.setAlpha(btn.disabled ? 0.38f : 1f);
        c.setBackground(circleRipple(ripple, ripplePx));
        if (btn.icon != null) {
            ImageView iv = new ImageView(ctx); iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            Drawable tinted = btn.icon.mutate(); tinted.setColorFilter(iconTint, PorterDuff.Mode.SRC_IN); iv.setImageDrawable(tinted);
            c.addView(iv, new FrameLayout.LayoutParams(iconPx, iconPx, Gravity.CENTER));
        } else {
            TextView tv = new TextView(ctx);
            tv.setText("rambler_bangla_ai".equals(btn.token) ? "AI" : (btn.label.isEmpty() ? "?" : btn.label.substring(0, btn.label.offsetByCodePoints(0, Math.min(2, btn.label.codePointCount(0, btn.label.length()))))));
            tv.setSingleLine(true); tv.setEllipsize(TextUtils.TruncateAt.END); tv.setGravity(Gravity.CENTER);
            tv.setTextColor(iconTint); tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f); tv.setTypeface(Typeface.DEFAULT_BOLD);
            c.addView(tv, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        }
        String badge = readReflectiveBadge(ctx, btn.token);
        if (badge != null) {
            TextView pill = new TextView(ctx); pill.setText(badge); pill.setSingleLine(true); pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f);
            pill.setTypeface(Typeface.DEFAULT_BOLD); pill.setTextColor(iconTint);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL); lp.bottomMargin = dp(ctx, 1);
            c.addView(pill, lp);
        }
        c.setOnClickListener(view -> {
            try {
                if (btn.disabled) return;
                if (!isSessionStillValid(s, e, gen)) {
                    for (ViewParent p = view.getParent(); p instanceof View pv; p = pv.getParent()) {
                        if (TOOLBAR_TAG.equals(pv.getTag())) { if (pv.getParent() instanceof ViewGroup g) g.removeView(pv); break; }
                    }
                    return;
                }
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                host.triggerButton(s, btn.token);
            } catch (Throwable ignored) {}
        });
        c.setOnLongClickListener(view -> { try { Toast.makeText(ctx, btn.label, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {} return true; });
        return c;
    }

    private static String readReflectiveBadge(Context ctx, String token) {
        if (ctx == null) return null;
        boolean translate = "rambler_voice_translate".equals(token), ai = "rambler_bangla_ai".equals(token);
        if (!translate && !ai) return null;
        try {
            Class<?> cls = GboardReflect.classOrNull(translate ? "dev.abotmaker.ramblerenhancements.RamblerVoiceTranslateSettings"
                    : "dev.abotmaker.ramblerenhancements.RamblerBanglaAiSettings", ctx.getClassLoader());
            Method snapM = cls == null ? null : GboardReflect.findMethod(cls, "snapshot", Context.class);
            Object snap = snapM == null ? null : snapM.invoke(null, ctx);
            if (snap == null) return null;
            if (translate) {
                Field f = GboardReflect.findField(snap.getClass(), "enabled");
                if (f == null || !f.getBoolean(snap)) return null;
                Method bm = GboardReflect.findMethod(cls, "formatCompactBadge", Context.class);
                return bm != null && bm.invoke(null, ctx) instanceof String s ? s : null;
            }
            Method anyM = GboardReflect.findMethod(snap.getClass(), "anyEnabled");
            return (anyM != null && Boolean.TRUE.equals(anyM.invoke(snap))) ? "\u0985\u00B7AI" : null;
        } catch (Throwable ignored) { return null; }
    }

    private static boolean isSessionStillValid(InputMethodService expS, EditorInfo expE, long gen) {
        synchronized (LOCK) { if (sessionGeneration != gen || activeService.get() != expS || activeEditor.get() != expE) return false; }
        return expS != null && expS.getCurrentInputEditorInfo() == expE;
    }

    private static void removeTaggedChildren(ViewGroup container) {
        if (container != null) for (int i = container.getChildCount() - 1; i >= 0; i--) if (TOOLBAR_TAG.equals(container.getChildAt(i).getTag())) container.removeViewAt(i);
    }

    static void resetForTests() {
        detachNow();
        synchronized (LOCK) { sessionGeneration = 0L; activeService.clear(); activeEditor.clear(); activeBar.clear(); activeHeaderHolder.clear(); activeState = null; activeButtonSignature = ""; }
        cachedHeaderHolderId = 0; cachedHeaderAlignment = null; cachedOfficialIconSizePx = 0; cachedOfficialIconDensity = -1f; cachedIconTintColor = null; cachedIconTintUiMode = -1; toolbarHost = null;
    }

    private static void cancelPendingCallbacks() { try { if (mainHandler != null) mainHandler.removeCallbacksAndMessages(CALLBACK_TOKEN); } catch (Throwable ignored) {} }

    private static void postToMain(Runnable action, long delayMs) {
        if (action == null) return;
        try {
            if (mainHandler == null) { Looper l = Looper.getMainLooper(); if (l == null) return; mainHandler = new Handler(l); }
            Message m = Message.obtain(mainHandler, () -> runSafely(action)); m.obj = CALLBACK_TOKEN;
            if (delayMs <= 0L) mainHandler.sendMessage(m); else mainHandler.sendMessageAtTime(m, SystemClock.uptimeMillis() + delayMs);
        } catch (Throwable ignored) {}
    }

    private static void runSafely(Runnable r) { try { r.run(); } catch (Throwable ignored) {} }
    private static int dp(Context ctx, int v) { return ctx == null ? v : Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, ctx.getResources().getDisplayMetrics())); }

    private static Drawable circleRipple(int rippleColor, int radiusPx) {
        GradientDrawable mask = new GradientDrawable(); mask.setShape(GradientDrawable.RECTANGLE); mask.setColor(Color.WHITE); mask.setCornerRadius(radiusPx);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
    }

    static final class HeaderMetrics { final int barHeightPx, iconSizePx; HeaderMetrics(int b, int i) { barHeightPx = b; iconSizePx = i; } }
    static final class HeaderAlignment { final int headerWidthPx, stepPx; final float firstCenterX; HeaderAlignment(int w, float f, int s) { headerWidthPx = w; firstCenterX = f; stepPx = s; } }
    static final class HeaderMountTarget { final LinearLayout keyboardHolder; final View headerHolder; HeaderMountTarget(LinearLayout k, View h) { keyboardHolder = k; headerHolder = h; } }
}
