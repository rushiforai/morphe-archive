package app.morphe.extension.youtube.patches.fullscreen;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Adds a customizable crisp outline shadow or soft drop shadow around all icons
 * (and optionally tab labels) inside YouTube's navigation bar (PivotBar and tablet NavigationRail).
 *
 * When disabled, performs zero work and cleanly unwraps all modified drawables,
 * clipping overrides, and label shadow layers back to their exact native state.
 */
final class YouTubeNavIconShadowHelper {

    static final String STYLE_OUTLINE_GLOW = "OUTLINE_GLOW";
    static final String STYLE_STRONG_OUTLINE = "STRONG_OUTLINE";
    static final String STYLE_SOFT_DROP = "SOFT_DROP";

    static final String COLOR_AUTO = "AUTO";
    static final String COLOR_BLACK = "BLACK";
    static final String COLOR_WHITE = "WHITE";

    private static final int MIN_ICON_DP = 14;
    private static final int MAX_ICON_DP = 56;
    private static final int MAX_SCAN_DEPTH = 10;
    private static final int MAX_UNCLIP_HOPS = 6;
    private static final int EXTRA_PADDING_PX = 4;
    private static final float MIN_VISIBLE_ALPHA = 0.01f;
    private static final int OUTLINE_RING_STEPS_GLOW = 8;
    private static final int OUTLINE_RING_STEPS_STRONG = 12;
    private static final int OUTLINE_INNER_STEPS_STRONG = 6;
    private static final float GLOW_OUTLINE_OFFSET_RATIO = 0.42f;
    private static final float STRONG_OUTER_OFFSET_RATIO = 0.65f;
    private static final float STRONG_INNER_OFFSET_RATIO = 0.34f;
    private static final float STRONG_SOFT_BLUR_RATIO = 0.55f;
    private static final float DROP_OFFSET_Y_RATIO = 0.45f;
    private static final float LIGHT_THEME_DROP_ALPHA_SCALE = 0.65f;
    private static final float LABEL_DROP_OFFSET_RATIO = 0.35f;

    private static final double[] COS_8 = buildTrigTable(OUTLINE_RING_STEPS_GLOW, true);
    private static final double[] SIN_8 = buildTrigTable(OUTLINE_RING_STEPS_GLOW, false);
    private static final double[] COS_12 = buildTrigTable(OUTLINE_RING_STEPS_STRONG, true);
    private static final double[] SIN_12 = buildTrigTable(OUTLINE_RING_STEPS_STRONG, false);
    private static final double[] COS_6 = buildTrigTable(OUTLINE_INNER_STEPS_STRONG, true);
    private static final double[] SIN_6 = buildTrigTable(OUTLINE_INNER_STEPS_STRONG, false);

    private static volatile int settingsRevision = 0;
    private static volatile String lastDebugSignature = "";

    private static final Set<View> TRACKED_TAB_VIEWS =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<View> OBSERVED_NAV_VIEWS =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Set<ImageView> WRAPPED_IMAGE_VIEWS =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<ViewGroup, ClipState> MODIFIED_CLIP_GROUPS =
            new WeakHashMap<>();
    private static final Map<TextView, LabelShadowState> MODIFIED_LABELS =
            new WeakHashMap<>();
    private static final int MAX_SEARCH_SHADOW_CACHE = 4;
    private static final float SEARCH_ICON_CIRCLE_OFFSET_RATIO = 0.22f;
    private static final float SEARCH_ICON_HANDLE_START_RATIO = 0.72f;
    private static final float SEARCH_ICON_HANDLE_END_RATIO = 1.50f;
    private static final float SEARCH_ICON_MAX_EXTENT_RATIO = 1.35f;
    private static final int SEARCH_ICON_COLOR_DARK = Color.WHITE;
    private static final int SEARCH_ICON_COLOR_LIGHT = 0xFF0F172A;

    private static final Set<View> TRACKED_CUSTOM_ICON_VIEWS =
            Collections.newSetFromMap(new WeakHashMap<>());
    private static final List<SearchShadowCacheEntry> SEARCH_SHADOW_CACHE =
            new ArrayList<>(MAX_SEARCH_SHADOW_CACHE);
    private static final Paint SEARCH_SHADOW_BITMAP_PAINT =
            new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

    private static final class ScanStats {
        int wrapped;
        int alreadyWrapped;
        int nullDrawable;
        int invisibleOrFaded;
        int excluded;
        int badSize;
        int customViews;
        int labels;
        final StringBuilder notes = new StringBuilder();

        void note(String entry) {
            if (notes.length() < 240) {
                if (notes.length() > 0) notes.append("; ");
                notes.append(entry);
            }
        }

        String summary() {
            return "wrapped=" + wrapped
                    + " already=" + alreadyWrapped
                    + " custom=" + customViews
                    + " labels=" + labels
                    + " skipNull=" + nullDrawable
                    + " skipInvis=" + invisibleOrFaded
                    + " skipExcl=" + excluded
                    + " skipSize=" + badSize
                    + (notes.length() > 0 ? " notes=[" + notes + "]" : "");
        }
    }

    private YouTubeNavIconShadowHelper() {
    }

    private static void logDebugOnce(String sig, String msg) {
        if (!sig.equals(lastDebugSignature)) {
            lastDebugSignature = sig;
            Logger.printDebug(() -> "[NavIconShadow] " + msg);
        }
    }

    private static double[] buildTrigTable(int steps, boolean cosine) {
        double[] values = new double[steps];
        for (int i = 0; i < steps; i++) {
            final double angle = (2.0 * Math.PI * i) / steps;
            values[i] = cosine ? Math.cos(angle) : Math.sin(angle);
        }
        return values;
    }

    static boolean isActive() {
        return YouTubeFullscreenFilter.navIconShadowEnabled
                && YouTubeAddonSettings.NAV_ICON_SHADOW_ENABLED.get();
    }

    static int getSettingsRevision() {
        return settingsRevision;
    }

    static void onNavigationTabLoaded(@Nullable final View tabView) {
        YouTubeAddonSettings.ensureRegisteredAndListening();
        if (!YouTubeFullscreenFilter.navIconShadowEnabled || tabView == null) {
            return;
        }
        try {
            TRACKED_TAB_VIEWS.add(tabView);
            observeTabLifecycle(tabView);
            if (!isActive()) {
                return;
            }
            applyShadowToTabTree(tabView);
            final WeakReference<View> tabRef = new WeakReference<>(tabView);
            tabView.post(() -> {
                View t = tabRef.get();
                if (t != null && t.isAttachedToWindow() && isActive()) {
                    applyShadowToTabTree(t);
                }
            });
            tabView.postDelayed(() -> {
                View t = tabRef.get();
                if (t != null && t.isAttachedToWindow() && isActive()) {
                    applyShadowToTabTree(t);
                }
            }, 220L);
        } catch (Exception ex) {
            Logger.printException(() -> "NavIconShadow onNavigationTabLoaded failure", ex);
        }
    }

    static void onPivotTabSelected(@Nullable final View tabView) {
        YouTubeAddonSettings.ensureRegisteredAndListening();
        if (!YouTubeFullscreenFilter.navIconShadowEnabled || tabView == null) {
            return;
        }
        try {
            TRACKED_TAB_VIEWS.add(tabView);
            observeTabLifecycle(tabView);
            if (!isActive()) {
                return;
            }
            applyShadowToTabTree(tabView);
            final WeakReference<View> tabRef = new WeakReference<>(tabView);
            Runnable resync = () -> {
                View t = tabRef.get();
                if (t == null || !t.isAttachedToWindow() || !isActive()) {
                    return;
                }
                ViewParent parent = t.getParent();
                if (parent instanceof ViewGroup) {
                    applyShadowToNavBar((ViewGroup) parent);
                } else {
                    applyShadowToTabTree(t);
                }
            };
            tabView.post(resync);
            tabView.postDelayed(resync, 180L);
        } catch (Exception ex) {
            Logger.printException(() -> "NavIconShadow onPivotTabSelected failure", ex);
        }
    }

    private static void observeTabLifecycle(View target) {
        if (target == null || !OBSERVED_NAV_VIEWS.add(target)) {
            return;
        }
        final WeakReference<View> ref = new WeakReference<>(target);
        target.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (isActive()) {
                    v.post(() -> {
                        View cur = ref.get();
                        if (cur != null && cur.isAttachedToWindow() && isActive()) {
                            applyShadowToTabTree(cur);
                        }
                    });
                }
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
        target.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (!isActive()) {
                return;
            }
            if (v instanceof ViewGroup || (v instanceof ImageView && !(((ImageView) v).getDrawable() instanceof OutlineShadowDrawable))) {
                // Defer wrapper swaps out of onLayoutChange so setImageDrawable never mutates
                // the view hierarchy synchronously mid-layout pass.
                v.post(() -> {
                    try {
                        View cur = ref.get();
                        if (cur != null && cur.isAttachedToWindow() && isActive()) {
                            applyShadowToTabTree(cur);
                        }
                    } catch (Throwable ex) {
                        Logger.printException(() -> "NavIconShadow deferred layout sync failure", ex);
                    }
                });
            }
        });
    }

    static void syncNavBarFromDecor(
            @Nullable View decor,
            @Nullable YouTubeFullscreenFilter.ActivityState state
    ) {
        if (!isActive() || decor == null) {
            return;
        }
        try {
            ViewGroup navBar = state != null
                    ? YouTubeScrollToolbarHelper.findNavBarFast(decor, state)
                    : null;
            if (navBar != null) {
                applyShadowToNavBar(navBar);
            }
            if (!TRACKED_TAB_VIEWS.isEmpty()) {
                List<View> tabs = new ArrayList<>(TRACKED_TAB_VIEWS);
                for (int i = 0; i < tabs.size(); i++) {
                    View tab = tabs.get(i);
                    if (tab != null && tab.isAttachedToWindow()) {
                        applyShadowToTabTree(tab);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "syncNavBarFromDecor failed: " + ex.getMessage());
        }
    }

    static void refreshFromSettings() {
        settingsRevision++;
        lastDebugSignature = "";
        YouTubeFullscreenFilter.MAIN_HANDLER.post(() -> {
            try {
                if (!isActive()) {
                    restoreAll();
                    return;
                }
                Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                    Window w = act.getWindow();
                    View decor = w != null ? w.getDecorView() : null;
                    YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);
                    syncNavBarFromDecor(decor, state);
                } else if (!TRACKED_TAB_VIEWS.isEmpty()) {
                    List<View> tabs = new ArrayList<>(TRACKED_TAB_VIEWS);
                    for (int i = 0; i < tabs.size(); i++) {
                        View tab = tabs.get(i);
                        if (tab != null && tab.isAttachedToWindow()) {
                            applyShadowToTabTree(tab);
                        }
                    }
                }
                invalidateWrappedViews();
            } catch (Exception ex) {
                Logger.printException(() -> "YouTubeNavIconShadowHelper.refreshFromSettings failure", ex);
            }
        });
    }

    static void registerCustomIconView(@Nullable View view) {
        if (view == null) {
            return;
        }
        TRACKED_CUSTOM_ICON_VIEWS.add(view);
        if (isActive()) {
            unclipAncestorsForShadow(view, null);
        }
    }

    static void drawSearchIconShadow(
            @Nullable Canvas canvas,
            @Nullable Paint paint,
            float centerX,
            float centerY,
            float radius,
            float strokeWidth,
            boolean isDark
    ) {
        if (!isActive() || canvas == null
                || !Float.isFinite(centerX) || !Float.isFinite(centerY)
                || !Float.isFinite(radius) || !Float.isFinite(strokeWidth)
                || radius <= 0f || strokeWidth <= 0f) {
            return;
        }
        try {
            final float density = resolveDensity(null);
            final float radiusPx = Math.max(1f, getShadowRadiusDp() * density);
            final String style = getShadowStyle();
            final int shadowColor = resolveShadowColor(isDark, style);
            final int rev = settingsRevision;
            final int radiusKey = Math.round(radius * 10f);
            final int strokeKey = Math.round(strokeWidth * 10f);
            final int radiusPxKey = Math.round(radiusPx * 10f);
            final int styleKey = style.hashCode();
            final Paint.Cap cap = (paint != null && paint.getStrokeCap() != null)
                    ? paint.getStrokeCap()
                    : Paint.Cap.ROUND;
            final Paint.Join join = (paint != null && paint.getStrokeJoin() != null)
                    ? paint.getStrokeJoin()
                    : Paint.Join.MITER;
            final int capOrdinal = cap.ordinal();
            final int joinOrdinal = join.ordinal();

            synchronized (SEARCH_SHADOW_CACHE) {
                SearchShadowCacheEntry entry = getOrBuildSearchShadowLocked(
                        radius, strokeWidth, radiusPx, style, isDark, shadowColor,
                        rev, radiusKey, strokeKey, radiusPxKey, styleKey, cap, join, capOrdinal, joinOrdinal
                );
                if (entry != null && entry.bitmap != null && !entry.bitmap.isRecycled()) {
                    canvas.drawBitmap(
                            entry.bitmap,
                            centerX - entry.halfSize,
                            centerY - entry.halfSize,
                            SEARCH_SHADOW_BITMAP_PAINT
                    );
                }
            }
        } catch (Throwable t) {
            Logger.printException(() -> "drawSearchIconShadow failure", t);
        }
    }

    @Nullable
    private static SearchShadowCacheEntry getOrBuildSearchShadowLocked(
            float radius,
            float strokeWidth,
            float radiusPx,
            String style,
            boolean isDark,
            int shadowColor,
            int rev,
            int radiusKey,
            int strokeKey,
            int radiusPxKey,
            int styleKey,
            Paint.Cap cap,
            Paint.Join join,
            int capOrdinal,
            int joinOrdinal
    ) {
        for (int i = SEARCH_SHADOW_CACHE.size() - 1; i >= 0; i--) {
            SearchShadowCacheEntry existing = SEARCH_SHADOW_CACHE.get(i);
            if (existing.rev == rev
                    && existing.radiusKey == radiusKey
                    && existing.strokeKey == strokeKey
                    && existing.radiusPxKey == radiusPxKey
                    && existing.styleKey == styleKey
                    && existing.colorKey == shadowColor
                    && existing.capOrdinal == capOrdinal
                    && existing.joinOrdinal == joinOrdinal
                    && existing.bitmap != null
                    && !existing.bitmap.isRecycled()) {
                if (i != SEARCH_SHADOW_CACHE.size() - 1) {
                    SEARCH_SHADOW_CACHE.remove(i);
                    SEARCH_SHADOW_CACHE.add(existing);
                }
                return existing;
            }
        }

        final int halfIcon = (int) Math.ceil(radius * SEARCH_ICON_MAX_EXTENT_RATIO + strokeWidth * 0.5f) + 1;
        final int pad = (int) Math.ceil(radiusPx * 1.4f) + EXTRA_PADDING_PX;
        final int halfSize = halfIcon + pad;
        final int totalSize = halfSize * 2;
        if (totalSize <= 0 || totalSize > 768) {
            logDebugOnce("skip_search_cache_bounds_" + totalSize,
                    "Skipped search icon shadow cache size=" + totalSize + "x" + totalSize);
            return null;
        }

        Bitmap iconBmp = null;
        try {
            iconBmp = Bitmap.createBitmap(totalSize, totalSize, Bitmap.Config.ARGB_8888);
            Canvas iconCanvas = new Canvas(iconBmp);
            Paint srcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            srcPaint.setStyle(Paint.Style.STROKE);
            srcPaint.setStrokeCap(cap);
            srcPaint.setStrokeJoin(join);
            srcPaint.setStrokeWidth(strokeWidth);
            srcPaint.setColor(isDark ? SEARCH_ICON_COLOR_DARK : SEARCH_ICON_COLOR_LIGHT);

            final float circleX = halfSize - radius * SEARCH_ICON_CIRCLE_OFFSET_RATIO;
            final float circleY = halfSize - radius * SEARCH_ICON_CIRCLE_OFFSET_RATIO;
            iconCanvas.drawCircle(circleX, circleY, radius, srcPaint);
            iconCanvas.drawLine(
                    circleX + radius * SEARCH_ICON_HANDLE_START_RATIO,
                    circleY + radius * SEARCH_ICON_HANDLE_START_RATIO,
                    circleX + radius * SEARCH_ICON_HANDLE_END_RATIO,
                    circleY + radius * SEARCH_ICON_HANDLE_END_RATIO,
                    srcPaint
            );

            Bitmap shadowBmp = buildShadowBitmapFromIcon(iconBmp, pad, radiusPx, style, shadowColor);
            if (shadowBmp == null) {
                return null;
            }
            if (SEARCH_SHADOW_CACHE.size() >= MAX_SEARCH_SHADOW_CACHE) {
                SearchShadowCacheEntry evicted = SEARCH_SHADOW_CACHE.remove(0);
                evicted.recycle();
            }
            SearchShadowCacheEntry created = new SearchShadowCacheEntry(
                    shadowBmp, halfSize, rev, radiusKey, strokeKey, radiusPxKey,
                    styleKey, shadowColor, capOrdinal, joinOrdinal
            );
            SEARCH_SHADOW_CACHE.add(created);
            return created;
        } catch (OutOfMemoryError oom) {
            Logger.printDebug(() -> "drawSearchIconShadow OOM skipped");
            return null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "drawSearchIconShadow rebuild failed: " + ex.getMessage());
            return null;
        } finally {
            if (iconBmp != null && !iconBmp.isRecycled()) {
                iconBmp.recycle();
            }
        }
    }

    private static void clearSearchIconShadowCache() {
        synchronized (SEARCH_SHADOW_CACHE) {
            for (int i = 0; i < SEARCH_SHADOW_CACHE.size(); i++) {
                SEARCH_SHADOW_CACHE.get(i).recycle();
            }
            SEARCH_SHADOW_CACHE.clear();
        }
    }

    private static void invalidateNavBarViews() {
        if (!OBSERVED_NAV_VIEWS.isEmpty()) {
            List<View> views = new ArrayList<>(OBSERVED_NAV_VIEWS);
            for (int i = 0; i < views.size(); i++) {
                View v = views.get(i);
                if (v != null && v.isAttachedToWindow() && isNavBarContainer(v)) {
                    v.invalidate();
                }
            }
        }
        Activity act = YouTubeFullscreenFilter.currentActivityRef.get();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            Window w = act.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            YouTubeFullscreenFilter.ActivityState state = YouTubeFullscreenFilter.getState(act);
            ViewGroup navBar = (decor != null && state != null)
                    ? YouTubeScrollToolbarHelper.findNavBarFast(decor, state)
                    : null;
            if (navBar != null && navBar.isAttachedToWindow()) {
                navBar.invalidate();
            }
        }
    }

    private static void invalidateWrappedViews() {
        boolean applyLabels = YouTubeAddonSettings.NAV_ICON_SHADOW_LABELS.get();
        clearSearchIconShadowCache();
        if (!WRAPPED_IMAGE_VIEWS.isEmpty()) {
            List<ImageView> views = new ArrayList<>(WRAPPED_IMAGE_VIEWS);
            for (int i = 0; i < views.size(); i++) {
                ImageView iv = views.get(i);
                if (iv == null) {
                    continue;
                }
                Drawable d = iv.getDrawable();
                if (d instanceof OutlineShadowDrawable) {
                    ((OutlineShadowDrawable) d).invalidateShadowCache();
                }
                iv.invalidate();
            }
        }
        if (!TRACKED_CUSTOM_ICON_VIEWS.isEmpty()) {
            List<View> custom = new ArrayList<>(TRACKED_CUSTOM_ICON_VIEWS);
            for (int i = 0; i < custom.size(); i++) {
                View v = custom.get(i);
                if (v != null && v.isAttachedToWindow()) {
                    v.invalidate();
                }
            }
        }
        invalidateNavBarViews();
        if (!applyLabels && !MODIFIED_LABELS.isEmpty()) {
            restoreAllLabels();
        }
    }

    private static void restoreAll() {
        clearSearchIconShadowCache();
        if (!WRAPPED_IMAGE_VIEWS.isEmpty()) {
            List<ImageView> views = new ArrayList<>(WRAPPED_IMAGE_VIEWS);
            WRAPPED_IMAGE_VIEWS.clear();
            for (int i = 0; i < views.size(); i++) {
                ImageView iv = views.get(i);
                if (iv == null) {
                    continue;
                }
                Drawable d = iv.getDrawable();
                if (d instanceof OutlineShadowDrawable) {
                    OutlineShadowDrawable wrapper = (OutlineShadowDrawable) d;
                    Drawable original = wrapper.getDrawable();
                    wrapper.releaseCache();
                    if (original != null) {
                        iv.setImageDrawable(original);
                    }
                }
            }
        }
        restoreAllLabels();
        if (!MODIFIED_CLIP_GROUPS.isEmpty()) {
            List<Map.Entry<ViewGroup, ClipState>> entries = new ArrayList<>(MODIFIED_CLIP_GROUPS.entrySet());
            MODIFIED_CLIP_GROUPS.clear();
            for (int i = 0; i < entries.size(); i++) {
                Map.Entry<ViewGroup, ClipState> entry = entries.get(i);
                ViewGroup vg = entry.getKey();
                ClipState orig = entry.getValue();
                if (vg != null && orig != null) {
                    vg.setClipChildren(orig.clipChildren);
                    vg.setClipToPadding(orig.clipToPadding);
                }
            }
        }
        if (!TRACKED_CUSTOM_ICON_VIEWS.isEmpty()) {
            List<View> custom = new ArrayList<>(TRACKED_CUSTOM_ICON_VIEWS);
            for (int i = 0; i < custom.size(); i++) {
                View v = custom.get(i);
                if (v != null) {
                    v.invalidate();
                }
            }
        }
        invalidateNavBarViews();
    }

    private static void restoreAllLabels() {
        if (MODIFIED_LABELS.isEmpty()) {
            return;
        }
        List<Map.Entry<TextView, LabelShadowState>> entries = new ArrayList<>(MODIFIED_LABELS.entrySet());
        MODIFIED_LABELS.clear();
        for (int i = 0; i < entries.size(); i++) {
            Map.Entry<TextView, LabelShadowState> entry = entries.get(i);
            TextView tv = entry.getKey();
            LabelShadowState orig = entry.getValue();
            if (tv != null && orig != null) {
                tv.setShadowLayer(orig.radius, orig.dx, orig.dy, orig.color);
            }
        }
    }

    private static void applyShadowToNavBar(ViewGroup navBar) {
        if (navBar == null) {
            return;
        }
        observeTabLifecycle(navBar);
        ScanStats stats = new ScanStats();
        scanAndApply(navBar, navBar, 0, stats);
        String summary = stats.summary();
        logDebugOnce("nav_" + navBar.getClass().getSimpleName() + "_" + summary,
                "NavBar scan cls=" + navBar.getClass().getSimpleName() + " " + summary);
    }

    private static void applyShadowToTabTree(View tabRoot) {
        if (tabRoot == null) {
            return;
        }
        ScanStats stats = new ScanStats();
        scanAndApply(tabRoot, tabRoot, 0, stats);
        if (stats.wrapped > 0 || stats.nullDrawable > 0 || stats.badSize > 0
                || (stats.alreadyWrapped == 0 && stats.customViews == 0)) {
            String summary = stats.summary();
            logDebugOnce("tab_" + tabRoot.getClass().getSimpleName() + "_" + summary,
                    "Tab scan cls=" + tabRoot.getClass().getSimpleName() + " " + summary);
        }
    }

    private static void scanAndApply(View node, View stopRoot, int depth, ScanStats stats) {
        if (node == null || depth > MAX_SCAN_DEPTH || node.getVisibility() == View.GONE) {
            return;
        }
        if (node instanceof ImageView) {
            maybeWrapIconImageView((ImageView) node, stopRoot, stats);
            return;
        }
        if (node instanceof TextView) {
            if (maybeApplyLabelShadow((TextView) node)) {
                stats.labels++;
            }
            return;
        }
        if (TRACKED_CUSTOM_ICON_VIEWS.contains(node)) {
            unclipAncestorsForShadow(node, stopRoot);
            node.invalidate();
            stats.customViews++;
            return;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            final int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                scanAndApply(vg.getChildAt(i), stopRoot, depth + 1, stats);
            }
        }
    }

    private static void maybeWrapIconImageView(ImageView iv, View stopRoot, ScanStats stats) {
        observeTabLifecycle(iv);
        if (iv.getVisibility() != View.VISIBLE || iv.getAlpha() <= MIN_VISIBLE_ALPHA) {
            stats.invisibleOrFaded++;
            return;
        }
        Drawable current = iv.getDrawable();
        if (current == null) {
            stats.nullDrawable++;
            stats.note("null:" + iv.getClass().getSimpleName());
            return;
        }
        if (isExcludedNavView(iv)) {
            stats.excluded++;
            return;
        }
        if (!isIconSizedImageView(iv, current)) {
            stats.badSize++;
            stats.note("size:" + iv.getClass().getSimpleName()
                    + "=" + iv.getWidth() + "x" + iv.getHeight()
                    + "/d=" + current.getIntrinsicWidth() + "x" + current.getIntrinsicHeight());
            return;
        }
        unclipAncestorsForShadow(iv, stopRoot);
        if (current instanceof OutlineShadowDrawable) {
            OutlineShadowDrawable existing = (OutlineShadowDrawable) current;
            existing.attachHost(iv);
            if (existing.cachedRevision != settingsRevision) {
                existing.invalidateShadowCache();
                iv.invalidate();
            }
            WRAPPED_IMAGE_VIEWS.add(iv);
            stats.alreadyWrapped++;
            return;
        }
        OutlineShadowDrawable wrapper = new OutlineShadowDrawable(current, iv);
        WRAPPED_IMAGE_VIEWS.add(iv);
        iv.setImageDrawable(wrapper);
        stats.wrapped++;
    }

    private static boolean maybeApplyLabelShadow(TextView tv) {
        if (!YouTubeAddonSettings.NAV_ICON_SHADOW_LABELS.get()) {
            LabelShadowState orig = MODIFIED_LABELS.remove(tv);
            if (orig != null) {
                tv.setShadowLayer(orig.radius, orig.dx, orig.dy, orig.color);
            }
            return false;
        }
        if (tv.getVisibility() != View.VISIBLE || isExcludedNavView(tv)) {
            return false;
        }
        CharSequence text = tv.getText();
        if (text == null || text.length() == 0) {
            return false;
        }
        if (!MODIFIED_LABELS.containsKey(tv)) {
            MODIFIED_LABELS.put(tv, new LabelShadowState(
                    tv.getShadowRadius(),
                    tv.getShadowDx(),
                    tv.getShadowDy(),
                    tv.getShadowColor()
            ));
        }
        final float density = resolveDensity(tv.getResources());
        final float radiusPx = Math.max(1f, getShadowRadiusDp() * density);
        final String style = getShadowStyle();
        final float dy = STYLE_SOFT_DROP.equals(style) ? Math.max(1f, radiusPx * LABEL_DROP_OFFSET_RATIO) : 0f;
        final int textColor = tv.getCurrentTextColor();
        final boolean lightForeground = isLightColor(textColor, tv.getContext());
        final int shadowColor = resolveShadowColor(lightForeground, style);
        tv.setShadowLayer(radiusPx, 0f, dy, shadowColor);
        return true;
    }

    private static boolean isExcludedNavView(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id == 0) {
            return false;
        }
        try {
            Resources res = view.getResources();
            if (res == null) {
                return false;
            }
            String entry = res.getResourceEntryName(id).toLowerCase(Locale.US);
            return entry.contains("badge")
                    || entry.contains("dot")
                    || entry.contains("count")
                    || entry.contains("indicator")
                    || entry.contains("ripple")
                    || entry.contains("background")
                    || entry.contains("divider")
                    || entry.contains("scrim")
                    || entry.contains("shadow")
                    || entry.contains("border")
                    || entry.contains("ring");
        } catch (Resources.NotFoundException ignored) {
            return false;
        }
    }

    private static boolean isIconSizedImageView(ImageView iv, Drawable drawable) {
        Resources res = iv.getResources();
        final int minPx = YouTubeFullscreenFilter.dpToPx(res, MIN_ICON_DP);
        final int maxPx = YouTubeFullscreenFilter.dpToPx(res, MAX_ICON_DP);

        int w = iv.getWidth();
        int h = iv.getHeight();
        if (w <= 0 || h <= 0) {
            ViewGroup.LayoutParams lp = iv.getLayoutParams();
            if (lp != null && lp.width > 0 && lp.height > 0) {
                w = lp.width;
                h = lp.height;
            }
        }
        if (w <= 0 || h <= 0) {
            w = drawable.getIntrinsicWidth();
            h = drawable.getIntrinsicHeight();
        }
        if (w <= 0 || h <= 0) {
            return true;
        }
        final int contentW = Math.max(1, w - iv.getPaddingLeft() - iv.getPaddingRight());
        final int contentH = Math.max(1, h - iv.getPaddingTop() - iv.getPaddingBottom());
        final int maxDim = Math.max(contentW, contentH);
        final int minDim = Math.min(contentW, contentH);
        return maxDim >= minPx && maxDim <= maxPx && minDim >= (minPx / 2);
    }

    private static void unclipAncestorsForShadow(View iconView, @Nullable View stopRoot) {
        ViewParent parent = iconView.getParent();
        int hops = 0;
        while (parent instanceof ViewGroup && hops < MAX_UNCLIP_HOPS) {
            ViewGroup vg = (ViewGroup) parent;
            if (vg.getClipChildren() || vg.getClipToPadding()) {
                if (!MODIFIED_CLIP_GROUPS.containsKey(vg)) {
                    MODIFIED_CLIP_GROUPS.put(vg, new ClipState(vg.getClipChildren(), vg.getClipToPadding()));
                }
                if (vg.getClipChildren()) {
                    vg.setClipChildren(false);
                }
                if (vg.getClipToPadding()) {
                    vg.setClipToPadding(false);
                }
            }
            if (vg == stopRoot || isNavBarContainer(vg)) {
                break;
            }
            parent = vg.getParent();
            hops++;
        }
    }

    private static boolean isNavBarContainer(View v) {
        String clsName = v.getClass().getName();
        if (clsName.contains("PivotBar") || clsName.contains("NavigationRail")) {
            return true;
        }
        int id = v.getId();
        if (id != View.NO_ID && id != 0) {
            int[] ids = YouTubeFullscreenFilter.navBarIds;
            for (int i = 0; i < ids.length; i++) {
                if (ids[i] == id) {
                    return true;
                }
            }
        }
        return false;
    }

    static float resolveDensity(@Nullable Resources res) {
        if (res != null && res.getDisplayMetrics() != null && res.getDisplayMetrics().density > 0f) {
            return res.getDisplayMetrics().density;
        }
        return YouTubeFullscreenFilter.appDensity > 0f ? YouTubeFullscreenFilter.appDensity : 2.0f;
    }

    static int getShadowRadiusDp() {
        return Math.max(1, Math.min(8, YouTubeAddonSettings.NAV_ICON_SHADOW_RADIUS_DP.get()));
    }

    static int getShadowOpacityPercent() {
        return Math.max(20, Math.min(100, YouTubeAddonSettings.NAV_ICON_SHADOW_OPACITY.get()));
    }

    static String getShadowStyle() {
        String style = YouTubeAddonSettings.NAV_ICON_SHADOW_STYLE.get();
        return style != null ? style : STYLE_OUTLINE_GLOW;
    }

    static String getShadowColorMode() {
        String mode = YouTubeAddonSettings.NAV_ICON_SHADOW_COLOR.get();
        return mode != null ? mode : COLOR_AUTO;
    }

    static boolean isDarkUiMode(@Nullable Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static boolean isLightColor(int color, @Nullable Context context) {
        if ((color >>> 24) < 0x20) {
            return isDarkUiMode(context);
        }
        return Color.luminance(color) >= 0.5f;
    }

    static int resolveShadowColor(boolean lightForegroundIcon, String style) {
        final String mode = getShadowColorMode();
        final int baseRgb;
        float alphaScale = 1.0f;
        if (COLOR_BLACK.equals(mode)) {
            baseRgb = Color.BLACK;
        } else if (COLOR_WHITE.equals(mode)) {
            baseRgb = Color.WHITE;
        } else {
            if (lightForegroundIcon) {
                baseRgb = Color.BLACK;
            } else if (STYLE_SOFT_DROP.equals(style)) {
                baseRgb = Color.BLACK;
                alphaScale = LIGHT_THEME_DROP_ALPHA_SCALE;
            } else {
                baseRgb = Color.WHITE;
            }
        }
        final int opacityPct = getShadowOpacityPercent();
        final int alpha = Math.max(1, Math.min(255, Math.round((opacityPct / 100f) * 255f * alphaScale)));
        return (alpha << 24) | (baseRgb & 0x00FFFFFF);
    }

    /**
     * Renders an outline/drop shadow bitmap from an already-rendered icon source bitmap.
     * Used by {@link OutlineShadowDrawable} so navigation icons share a consistent shadow pipeline.
     */
    @Nullable
    static Bitmap buildShadowBitmapFromIcon(
            Bitmap iconBitmap,
            int padPx,
            float radiusPx,
            String style,
            int shadowColor
    ) {
        if (iconBitmap == null || iconBitmap.isRecycled()) {
            return null;
        }
        final int totalW = iconBitmap.getWidth();
        final int totalH = iconBitmap.getHeight();
        if (totalW <= 0 || totalH <= 0) {
            return null;
        }
        Bitmap alphaMask = null;
        try {
            alphaMask = iconBitmap.extractAlpha();
            if (alphaMask == null) {
                return null;
            }
            Bitmap out = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(out);

            final int fullAlpha = Color.alpha(shadowColor);
            final int rgb = shadowColor & 0x00FFFFFF;

            if (STYLE_SOFT_DROP.equals(style)) {
                Paint blurPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                blurPaint.setColorFilter(new PorterDuffColorFilter(shadowColor, PorterDuff.Mode.SRC_IN));
                blurPaint.setMaskFilter(new BlurMaskFilter(Math.max(1f, radiusPx), BlurMaskFilter.Blur.NORMAL));
                final float dy = Math.max(1f, radiusPx * DROP_OFFSET_Y_RATIO);
                c.drawBitmap(alphaMask, 0f, dy, blurPaint);
                return out;
            }

            if (STYLE_STRONG_OUTLINE.equals(style)) {
                final int outlineColor = (fullAlpha << 24) | rgb;
                Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                ringPaint.setColorFilter(new PorterDuffColorFilter(outlineColor, PorterDuff.Mode.SRC_IN));

                final float outerOff = Math.max(1.25f, radiusPx * STRONG_OUTER_OFFSET_RATIO);
                for (int i = 0; i < OUTLINE_RING_STEPS_STRONG; i++) {
                    c.drawBitmap(
                            alphaMask,
                            (float) (COS_12[i] * outerOff),
                            (float) (SIN_12[i] * outerOff),
                            ringPaint
                    );
                }
                final float innerOff = Math.max(0.75f, radiusPx * STRONG_INNER_OFFSET_RATIO);
                for (int i = 0; i < OUTLINE_INNER_STEPS_STRONG; i++) {
                    c.drawBitmap(
                            alphaMask,
                            (float) (COS_6[i] * innerOff),
                            (float) (SIN_6[i] * innerOff),
                            ringPaint
                    );
                }
                final int softAlpha = Math.max(1, Math.round(fullAlpha * 0.60f));
                Paint softPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                softPaint.setColorFilter(new PorterDuffColorFilter((softAlpha << 24) | rgb, PorterDuff.Mode.SRC_IN));
                softPaint.setMaskFilter(new BlurMaskFilter(
                        Math.max(1f, radiusPx * STRONG_SOFT_BLUR_RATIO),
                        BlurMaskFilter.Blur.NORMAL
                ));
                c.drawBitmap(alphaMask, 0f, 0f, softPaint);
                return out;
            }

            // Default: STYLE_OUTLINE_GLOW - tight omnidirectional outline + smooth outer shadow glow.
            final int haloAlpha = Math.max(1, Math.round(fullAlpha * 0.85f));
            Paint blurPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            blurPaint.setColorFilter(new PorterDuffColorFilter((haloAlpha << 24) | rgb, PorterDuff.Mode.SRC_IN));
            blurPaint.setMaskFilter(new BlurMaskFilter(Math.max(1f, radiusPx), BlurMaskFilter.Blur.NORMAL));
            c.drawBitmap(alphaMask, 0f, 0f, blurPaint);

            final int edgeAlpha = Math.max(1, Math.round(fullAlpha * 0.72f));
            Paint edgePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            edgePaint.setColorFilter(new PorterDuffColorFilter((edgeAlpha << 24) | rgb, PorterDuff.Mode.SRC_IN));
            final float edgeOff = Math.max(1.0f, radiusPx * GLOW_OUTLINE_OFFSET_RATIO);
            for (int i = 0; i < OUTLINE_RING_STEPS_GLOW; i++) {
                c.drawBitmap(
                        alphaMask,
                        (float) (COS_8[i] * edgeOff),
                        (float) (SIN_8[i] * edgeOff),
                        edgePaint
                );
            }
            return out;
        } catch (OutOfMemoryError oom) {
            Logger.printDebug(() -> "buildShadowBitmapFromIcon OOM skipped");
            return null;
        } catch (Exception ex) {
            Logger.printDebug(() -> "buildShadowBitmapFromIcon failed: " + ex.getMessage());
            return null;
        } finally {
            if (alphaMask != null && !alphaMask.isRecycled()) {
                alphaMask.recycle();
            }
        }
    }

    /**
     * Estimates average foreground luminance of an already-rendered icon bitmap so AUTO shadow
     * color adapts accurately even when YouTube forces white icons on Shorts in light theme.
     */
    static boolean isRenderedBitmapLight(Bitmap iconBitmap, @Nullable Context fallbackContext) {
        if (iconBitmap == null || iconBitmap.isRecycled()) {
            return isDarkUiMode(fallbackContext);
        }
        final int w = iconBitmap.getWidth();
        final int h = iconBitmap.getHeight();
        if (w <= 0 || h <= 0) {
            return isDarkUiMode(fallbackContext);
        }
        final int stepX = Math.max(1, w / 16);
        final int stepY = Math.max(1, h / 16);
        double lumSum = 0.0;
        int samples = 0;
        for (int y = 0; y < h; y += stepY) {
            for (int x = 0; x < w; x += stepX) {
                final int px = iconBitmap.getPixel(x, y);
                if ((px >>> 24) >= 0x60) {
                    lumSum += Color.luminance(px);
                    samples++;
                }
            }
        }
        if (samples == 0) {
            return isDarkUiMode(fallbackContext);
        }
        return (lumSum / samples) >= 0.48;
    }

    /**
     * Hardware-friendly DrawableWrapper that caches a pre-rendered alpha outline shadow bitmap
     * behind any navigation icon drawable (VectorDrawable, StateListDrawable, AnimatedVectorDrawable,
     * LottieDrawable, or profile BitmapDrawable) with zero layout shift.
     */
    private static final class OutlineShadowDrawable extends DrawableWrapper {
        private WeakReference<ImageView> hostRef;
        @Nullable
        private Bitmap cachedShadow;
        private int cachedPadPx = 0;
        private int cachedWidth = 0;
        private int cachedHeight = 0;
        private int cachedRevision = -1;
        private int cachedStateHash = 0;
        private int cachedCurrentId = 0;
        private boolean cachedDarkMode = false;
        private boolean cacheDirty = true;

        OutlineShadowDrawable(Drawable inner, ImageView host) {
            super(inner);
            this.hostRef = new WeakReference<>(host);
        }

        void attachHost(ImageView host) {
            this.hostRef = new WeakReference<>(host);
        }

        void invalidateShadowCache() {
            cacheDirty = true;
            invalidateSelf();
        }

        void releaseCache() {
            if (cachedShadow != null && !cachedShadow.isRecycled()) {
                cachedShadow.recycle();
            }
            cachedShadow = null;
            cacheDirty = true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            cacheDirty = true;
            return super.onStateChange(state);
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            cacheDirty = true;
            super.onBoundsChange(bounds);
        }

        @Override
        public void setAlpha(int alpha) {
            cacheDirty = true;
            super.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable android.graphics.ColorFilter colorFilter) {
            cacheDirty = true;
            super.setColorFilter(colorFilter);
        }

        @Override
        public void setTint(int tintColor) {
            cacheDirty = true;
            super.setTint(tintColor);
        }

        @Override
        public void setTintList(@Nullable android.content.res.ColorStateList tint) {
            cacheDirty = true;
            super.setTintList(tint);
        }

        @Override
        public void setTintMode(@Nullable PorterDuff.Mode tintMode) {
            cacheDirty = true;
            super.setTintMode(tintMode);
        }

        @Override
        public void draw(Canvas canvas) {
            Drawable inner = getDrawable();
            if (inner == null) {
                return;
            }
            if (!isActive()) {
                inner.draw(canvas);
                return;
            }
            try {
                Rect bounds = getBounds();
                final int w = bounds.width();
                final int h = bounds.height();
                if (w <= 0 || h <= 0) {
                    inner.draw(canvas);
                    return;
                }

                ImageView host = hostRef != null ? hostRef.get() : null;
                Context ctx = host != null ? host.getContext() : null;
                Resources res = host != null ? host.getResources() : null;
                final boolean darkMode = isDarkUiMode(ctx);
                final int rev = settingsRevision;
                final int stateHash = Arrays.hashCode(getState());
                Drawable currentFrame = inner.getCurrent();
                final int currentId = System.identityHashCode(currentFrame);
                final boolean animating = (inner instanceof Animatable && ((Animatable) inner).isRunning())
                        || (currentFrame instanceof Animatable && ((Animatable) currentFrame).isRunning());

                if (cacheDirty
                        || animating
                        || cachedShadow == null
                        || cachedShadow.isRecycled()
                        || cachedWidth != w
                        || cachedHeight != h
                        || cachedRevision != rev
                        || cachedStateHash != stateHash
                        || cachedCurrentId != currentId
                        || cachedDarkMode != darkMode) {
                    rebuildShadowCache(inner, bounds, w, h, res, ctx, rev, stateHash, currentId, darkMode);
                }

                if (cachedShadow != null && !cachedShadow.isRecycled()) {
                    canvas.drawBitmap(cachedShadow, bounds.left - cachedPadPx, bounds.top - cachedPadPx, null);
                }
            } catch (Throwable t) {
                Logger.printDebug(() -> "OutlineShadowDrawable draw skipped: " + t.getMessage());
            }
            inner.draw(canvas);
        }

        private void rebuildShadowCache(
                Drawable inner,
                Rect bounds,
                int w,
                int h,
                @Nullable Resources res,
                @Nullable Context ctx,
                int rev,
                int stateHash,
                int currentId,
                boolean darkMode
        ) {
            releaseCache();
            final float density = resolveDensity(res);
            final float radiusPx = Math.max(1f, getShadowRadiusDp() * density);
            final String style = getShadowStyle();
            final int pad = (int) Math.ceil(radiusPx * 1.4f) + EXTRA_PADDING_PX;
            final int totalW = w + pad * 2;
            final int totalH = h + pad * 2;
            if (totalW <= 0 || totalH <= 0 || totalW > 768 || totalH > 768) {
                logDebugOnce("skip_cache_bounds_" + totalW + "x" + totalH,
                        "Skipped shadow cache bounds=" + totalW + "x" + totalH
                                + " inner=" + inner.getClass().getSimpleName());
                return;
            }

            Bitmap iconBmp = null;
            try {
                iconBmp = Bitmap.createBitmap(totalW, totalH, Bitmap.Config.ARGB_8888);
                Canvas iconCanvas = new Canvas(iconBmp);
                iconCanvas.translate(pad - bounds.left, pad - bounds.top);
                inner.draw(iconCanvas);

                final boolean lightIcon = isRenderedBitmapLight(iconBmp, ctx);
                final int shadowColor = resolveShadowColor(lightIcon, style);
                cachedShadow = buildShadowBitmapFromIcon(iconBmp, pad, radiusPx, style, shadowColor);
                cachedPadPx = pad;
                cachedWidth = w;
                cachedHeight = h;
                cachedRevision = rev;
                cachedStateHash = stateHash;
                cachedCurrentId = currentId;
                cachedDarkMode = darkMode;
                cacheDirty = false;
            } catch (OutOfMemoryError oom) {
                Logger.printDebug(() -> "OutlineShadowDrawable cache OOM skipped");
            } catch (Exception ex) {
                Logger.printDebug(() -> "OutlineShadowDrawable rebuild failed: " + ex.getMessage());
            } finally {
                if (iconBmp != null && !iconBmp.isRecycled()) {
                    iconBmp.recycle();
                }
            }
        }
    }

    private static final class ClipState {
        final boolean clipChildren;
        final boolean clipToPadding;

        ClipState(boolean clipChildren, boolean clipToPadding) {
            this.clipChildren = clipChildren;
            this.clipToPadding = clipToPadding;
        }
    }

    private static final class LabelShadowState {
        final float radius;
        final float dx;
        final float dy;
        final int color;

        LabelShadowState(float radius, float dx, float dy, int color) {
            this.radius = radius;
            this.dx = dx;
            this.dy = dy;
            this.color = color;
        }
    }

    private static final class SearchShadowCacheEntry {
        @Nullable
        Bitmap bitmap;
        final int halfSize;
        final int rev;
        final int radiusKey;
        final int strokeKey;
        final int radiusPxKey;
        final int styleKey;
        final int colorKey;
        final int capOrdinal;
        final int joinOrdinal;

        SearchShadowCacheEntry(
                Bitmap bitmap,
                int halfSize,
                int rev,
                int radiusKey,
                int strokeKey,
                int radiusPxKey,
                int styleKey,
                int colorKey,
                int capOrdinal,
                int joinOrdinal
        ) {
            this.bitmap = bitmap;
            this.halfSize = halfSize;
            this.rev = rev;
            this.radiusKey = radiusKey;
            this.strokeKey = strokeKey;
            this.radiusPxKey = radiusPxKey;
            this.styleKey = styleKey;
            this.colorKey = colorKey;
            this.capOrdinal = capOrdinal;
            this.joinOrdinal = joinOrdinal;
        }

        void recycle() {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
            bitmap = null;
        }
    }
}
