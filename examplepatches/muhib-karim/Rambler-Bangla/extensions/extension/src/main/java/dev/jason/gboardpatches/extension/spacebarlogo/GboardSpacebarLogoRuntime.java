package dev.jason.gboardpatches.extension.spacebarlogo;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

public final class GboardSpacebarLogoRuntime {
    private static final String TAG = "GboardPatches", OVERLAY_TAG = "gboard-patches:spacebar-logo";
    private static final Map<View, Integer> ORIGINAL_LABEL_VISIBILITIES = new WeakHashMap<>();
    private static final Map<View, BoundSpacebar> BOUND_SPACEBARS = new WeakHashMap<>();
    private static String lastThemeColorLog;

    private GboardSpacebarLogoRuntime() {}

    public static void beforeSoftKeyBound(View softKeyView, ViewBindings bindings) {
        try { ViewGroup root = spacebarRoot(softKeyView, bindings); if (root != null) safeRestoreStockAppearance(root, bindings); }
        catch (Throwable t) { logWarningSafely("Failed to restore spacebar before bind", t); }
    }

    public static void afterSoftKeyBound(View softKeyView, boolean isSpaceAction,
            SettingsSnapshot settings, ViewBindings bindings) {
        try {
            ViewGroup root = spacebarRoot(softKeyView, bindings);
            if (root == null || settings == null) return;
            synchronized (BOUND_SPACEBARS) { BOUND_SPACEBARS.put(softKeyView, new BoundSpacebar(softKeyView, isSpaceAction, bindings)); }
            apply(root, isSpaceAction, settings, bindings, false);
        } catch (Throwable t) { logWarningSafely("Failed to bind spacebar logo", t); }
    }

    public static void refreshBoundSpacebars(SettingsSnapshot settings) {
        try {
            if (settings == null) return;
            List<BoundSpacebar> bound;
            synchronized (BOUND_SPACEBARS) { bound = new ArrayList<>(BOUND_SPACEBARS.values()); }
            for (BoundSpacebar item : bound) {
                try {
                    View softKeyView = item == null ? null : item.softKeyView.get();
                    if (softKeyView != null && !softKeyView.post(() -> refreshBoundSpacebarSafely(item, settings))) {
                        logWarningSafely("Failed to schedule bound spacebar refresh", null);
                    }
                } catch (Throwable t) { logWarningSafely("Failed to schedule bound spacebar refresh", t); }
            }
        } catch (Throwable t) { logWarningSafely("Failed to refresh bound spacebars", t); }
    }

    private static void refreshBoundSpacebarSafely(BoundSpacebar item, SettingsSnapshot settings) {
        try {
            View v = item == null ? null : item.softKeyView.get();
            ViewGroup root = spacebarRoot(v, item == null ? null : item.bindings);
            if (root != null) apply(root, item.isSpaceAction, settings, item.bindings, true);
        } catch (Throwable t) { logWarningSafely("Failed to refresh bound spacebar", t); }
    }

    private static void apply(ViewGroup root, boolean isSpaceAction,
            SettingsSnapshot settings, ViewBindings bindings, boolean restoreFirst) {
        if (restoreFirst) safeRestoreStockAppearance(root, bindings);
        if (!settings.enabled || !isSpaceAction) { safeRestoreStockAppearance(root, bindings); return; }
        try {
            Drawable drawable = GboardSpacebarLogoContract.ICON_GOOGLE_G_COLOR.equals(settings.iconValue)
                    ? GboardSpacebarLogoImages.googleDrawable(root.getResources())
                    : GboardSpacebarLogoContract.ICON_CUSTOM_IMAGE.equals(settings.iconValue)
                    ? GboardSpacebarLogoImages.customDrawable(root.getResources(), settings.customImage)
                    : root.getContext().getDrawable(bindings.drawableResourceIdForIcon(settings.iconValue));
            if (drawable == null) { safeRestoreStockAppearance(root, bindings); return; }
            drawable = drawable.mutate();
            if (settings.shouldTint()) drawable.setTint(settings.color);
            else if (settings.shouldTintWithThemeColor()) { Integer tc = themeIconColor(root, bindings); if (tc != null) drawable.setTint(tc); }
            View label = root.findViewById(bindings.primaryLabelViewId);
            if (label != null) {
                synchronized (ORIGINAL_LABEL_VISIBILITIES) {
                    if (!ORIGINAL_LABEL_VISIBILITIES.containsKey(label)) ORIGINAL_LABEL_VISIBILITIES.put(label, label.getVisibility());
                }
                label.setVisibility(View.INVISIBLE);
            }
            ImageView overlay = ensureOverlay(root, settings.sizePercent);
            overlay.setImageDrawable(drawable); overlay.setVisibility(View.VISIBLE);
        } catch (Throwable t) { safeRestoreStockAppearance(root, bindings); logWarningSafely("Failed to apply spacebar logo", t); }
    }

    private static Integer themeIconColor(ViewGroup root, ViewBindings bindings) {
        try {
            if (root.findViewById(bindings.primaryLabelViewId) instanceof TextView text) {
                int c = text.getCurrentTextColor();
                if (Color.alpha(c) != 0) { logThemeColor("label", c); return c; }
            }
        } catch (Throwable t) { logWarningSafely("Space label color is unavailable; trying the stock icon", t); }
        try {
            Integer c = GboardSpacebarLogoImages.sampleIconColor(
                    root.getContext().getDrawable(bindings.drawableResourceIdForIcon(GboardSpacebarLogoContract.ICON_GOOGLE_G)));
            if (c == null) logWarningSafely("Stock spacebar icon has no visible pixels; keeping image colors", null);
            else logThemeColor("stock icon", c);
            return c;
        } catch (Throwable t) { logWarningSafely("Stock spacebar icon color is unavailable; keeping image colors", t); return null; }
    }

    private static synchronized void logThemeColor(String source, int color) {
        try { String m = String.format("Automatic image color from %s: #%08X", source, color); if (!m.equals(lastThemeColorLog)) { lastThemeColorLog = m; Log.i(TAG, m); } }
        catch (Throwable ignored) {}
    }

    private static ViewGroup spacebarRoot(View v, ViewBindings b) { return v instanceof ViewGroup g && b != null && v.getId() == b.spacebarViewId ? g : null; }

    private static ImageView ensureOverlay(ViewGroup root, int sizePercent) {
        ImageView existing = findOverlay(root);
        if (existing instanceof SizedOverlay sized) { sized.setSizePercent(sizePercent); return sized; }
        SizedOverlay overlay = new SizedOverlay(root);
        overlay.setTag(OVERLAY_TAG); overlay.setScaleType(ImageView.ScaleType.FIT_CENTER);
        overlay.setClickable(false); overlay.setLongClickable(false); overlay.setFocusable(false); overlay.setFocusableInTouchMode(false);
        overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO); overlay.setDuplicateParentStateEnabled(true);
        root.addView(overlay, new FrameLayout.LayoutParams(1, 1, Gravity.CENTER));
        overlay.setSizePercent(sizePercent); return overlay;
    }

    private static void safeRestoreStockAppearance(ViewGroup root, ViewBindings bindings) {
        try {
            View label = root.findViewById(bindings.primaryLabelViewId);
            if (label != null) { Integer vis; synchronized (ORIGINAL_LABEL_VISIBILITIES) { vis = ORIGINAL_LABEL_VISIBILITIES.remove(label); } if (vis != null) label.setVisibility(vis); }
            ImageView overlay = findOverlay(root);
            if (overlay != null) { if (overlay instanceof SizedOverlay sized) root.removeOnLayoutChangeListener(sized); root.removeView(overlay); }
        } catch (Throwable t) { logWarningSafely("Failed to restore stock spacebar appearance", t); }
    }

    private static void logWarningSafely(String msg, Throwable t) { try { Log.w(TAG, msg, t); } catch (Throwable ignored) {} }

    private static final class SizedOverlay extends ImageView implements View.OnLayoutChangeListener {
        private final ViewGroup root; private int sizePercent = GboardSpacebarLogoContract.DEFAULT_SIZE_PERCENT;
        SizedOverlay(ViewGroup root) { super(root.getContext()); this.root = root; root.addOnLayoutChangeListener(this); }
        void setSizePercent(int sizePercent) { this.sizePercent = GboardSpacebarLogoContract.normalizeSizePercent(sizePercent); fitWithinKey(); }
        private void fitWithinKey() {
            int w = scaled(root.getWidth() - root.getPaddingLeft() - root.getPaddingRight()),
                    h = scaled(root.getHeight() - root.getPaddingTop() - root.getPaddingBottom());
            ViewGroup.LayoutParams p = getLayoutParams();
            if (p != null && (p.width != w || p.height != h)) { p.width = w; p.height = h; setLayoutParams(p); }
        }
        private int scaled(int innerPx) { return innerPx <= 0 ? 1 : Math.max(1, Math.round(innerPx * sizePercent / 100f)); }
        @Override public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
            try { fitWithinKey(); } catch (Throwable failure) { logWarningSafely("Failed to resize spacebar image", failure); }
        }
    }

    private static ImageView findOverlay(ViewGroup root) {
        for (int i = root.getChildCount() - 1; i >= 0; i--) if (root.getChildAt(i) instanceof ImageView iv && OVERLAY_TAG.equals(iv.getTag())) return iv;
        return null;
    }

    public static final class SettingsSnapshot {
        public final boolean enabled, useFixedColor, customImageTint;
        public final int color, sizePercent;
        public final String iconValue, customImage;

        public SettingsSnapshot(boolean enabled, boolean useFixedColor, int color, String iconValue) {
            this(enabled, useFixedColor, color, iconValue, "", false);
        }
        public SettingsSnapshot(boolean enabled, boolean useFixedColor, int color, String iconValue, String customImage, boolean customImageTint) {
            this(enabled, useFixedColor, color, iconValue, customImage, customImageTint, GboardSpacebarLogoContract.DEFAULT_SIZE_PERCENT);
        }
        public SettingsSnapshot(boolean enabled, boolean useFixedColor, int color,
                String iconValue, String customImage, boolean customImageTint, int sizePercent) {
            this.enabled = enabled; this.useFixedColor = useFixedColor; this.color = color;
            this.iconValue = GboardSpacebarLogoContract.normalizeIcon(iconValue);
            this.customImage = GboardSpacebarLogoContract.boundedImageValue(customImage);
            this.customImageTint = customImageTint; this.sizePercent = GboardSpacebarLogoContract.normalizeSizePercent(sizePercent);
        }
        public boolean shouldTint() {
            return useFixedColor && !GboardSpacebarLogoContract.ICON_GOOGLE_G_COLOR.equals(iconValue)
                    && (!GboardSpacebarLogoContract.ICON_CUSTOM_IMAGE.equals(iconValue) || customImageTint);
        }
        public boolean shouldTintWithThemeColor() {
            return !useFixedColor && GboardSpacebarLogoContract.ICON_CUSTOM_IMAGE.equals(iconValue) && customImageTint;
        }
    }

    public static final class ViewBindings {
        public final int spacebarViewId, primaryLabelViewId; private final int googleGDrawableId, heartDrawableId, emojiDrawableId;
        public ViewBindings(int spacebarId, int labelId, int googleId, int heartId, int emojiId) {
            spacebarViewId = spacebarId; primaryLabelViewId = labelId;
            googleGDrawableId = googleId; heartDrawableId = heartId; emojiDrawableId = emojiId;
        }
        public int drawableResourceIdForIcon(String iconValue) {
            String n = GboardSpacebarLogoContract.normalizeIcon(iconValue);
            return GboardSpacebarLogoContract.ICON_HEART.equals(n) ? heartDrawableId
                    : GboardSpacebarLogoContract.ICON_EMOJI.equals(n) ? emojiDrawableId : googleGDrawableId;
        }
    }

    private static final class BoundSpacebar {
        final WeakReference<View> softKeyView; final boolean isSpaceAction; final ViewBindings bindings;
        BoundSpacebar(View v, boolean s, ViewBindings b) { softKeyView = new WeakReference<>(v); isSpaceAction = s; bindings = b; }
    }
}
