package dev.jason.gboardpatches.extension.liquidglass;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.TextAppearanceSpan;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.RequiresApi;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Applies Liquid Glass styling to Gboard key preview bubbles, long-press accent pickers,
 * and dragged toolbar tiles (adapted from LiquidGboard's GlassPopup).
 */
final class GboardLiquidGlassPopup {
    private static final long CONFIG_CACHE_TTL_MS = 400L;
    private static final Map<View, PopupState> STATES = new WeakHashMap<>();
    private static final Map<View, MarkerState> MARKERS = new WeakHashMap<>();

    private GboardLiquidGlassPopup() {
    }

    static void onWindowHidden() {
        try {
            for (PopupState state : STATES.values()) {
                if (state != null && state.showing) {
                    state.exit();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static void onPopupAttached(final View v) {
        if (v == null) return;
        try {
            Context ctx = v.getContext();
            if (ctx == null) return;
            String clsName = v.getClass().getName();
            if (clsName.contains("DecorView")
                    || clsName.contains("SoftInputWindow")
                    || isInsideKeyboardHost(v)) {
                return;
            }
            PopupState existing = STATES.get(v);
            GboardLiquidGlassRuntime.ConfigSnapshot cfg = existing != null
                    ? existing.getConfig(ctx)
                    : GboardLiquidGlassRuntime.readConfigSnapshot(ctx);
            if (!cfg.enabled && existing == null) {
                return;
            }
            v.post(() -> {
                try {
                    stylePopup(v);
                } catch (Throwable ignored) {
                }
            });
            if (existing != null) return;

            final PopupState state = new PopupState(v);
            STATES.put(v, state);
            v.addOnAttachStateChangeListener(state);
            if (v.isAttachedToWindow()) {
                state.onViewAttachedToWindow(v);
            }
            v.addOnLayoutChangeListener((x, l, t, r, b, ol, ot, or, ob) -> {
                if (r - l != or - ol || b - t != ob - ot) {
                    try {
                        stylePopup(v);
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void stylePopup(View v) {
        if (v.getWidth() == 0 || !v.isShown() || v.getWindowVisibility() != View.VISIBLE) return;
        if (isInsideKeyboardHost(v)) return;
        Context c = v.getContext();
        if (c == null) return;
        float guardDp = c.getResources().getDisplayMetrics().density;
        boolean isHorizontalStrip = v.getWidth() > v.getHeight() * 2.5f && v.getHeight() <= Math.round(96f * guardDp);
        if (!isHorizontalStrip && countSoftKeys(v, 0) > 12) return;
        PopupState state = STATES.get(v);
        if (state == null) {
            state = new PopupState(v);
            STATES.put(v, state);
        }
        GboardLiquidGlassRuntime.ConfigSnapshot cfg = state.getConfig(c);
        if (!cfg.enabled) {
            state.labels.reconcile(v, 0, false, true);
            if (state.target != null) {
                restoreMarkers(state.target);
                if (state.target.getBackground() instanceof GboardLiquidGlassKeyDrawable) {
                    state.target.setBackground(state.origBg);
                }
            }
            state.origBg = null;
            state.target = null;
            state.sig = null;
            state.targetSize = null;
            return;
        }

        boolean dark = GboardLiquidGlassRuntime.isDarkTheme(c);
        float dp = c.getResources().getDisplayMetrics().density;
        boolean isPicker = v.getClass().getName().contains("Rectangular") || countVisibleTexts(v, 0) >= 2;
        if (isPicker) {
            GboardLiquidGlassGoo.releaseAllDown();
        }
        int labelColor = dark ? Color.WHITE : 0xFF111827;
        state.labels.reconcile(v, labelColor, isPicker, !isHorizontalStrip);

        String sig = dp + ":" + dark + ":" + v.getWidth() + "x" + v.getHeight();
        View curTarget = state.target;
        if (curTarget != null) {
            if (!isInside(curTarget, v) || !(curTarget.getBackground() instanceof GboardLiquidGlassKeyDrawable)) {
                state.sig = null;
            }
        }
        if (sig.equals(state.sig) && curTarget != null) {
            String curSize = curTarget.getWidth() + "x" + curTarget.getHeight();
            if (!curSize.equals(state.targetSize)) {
                state.sig = null;
            }
        }
        if (sig.equals(state.sig) && curTarget != null
                && curTarget.getBackground() instanceof GboardLiquidGlassKeyDrawable kd) {
            kd.updateConfig(cfg.edgePct, cfg.tintPct, cfg.dispPct, false, false);
            kd.updateFineTune(cfg.thicknessPct, cfg.depthPct);
            kd.updatePopupOpacity(cfg.popupOpacityEnabled, cfg.popupOpacityPct);
            if (isPicker) {
                updateMarkers(curTarget, dark, cfg);
            }
            return;
        }

        state.sig = sig;
        View bubble = null;
        if (curTarget != null && curTarget != v && isInside(curTarget, v) && curTarget.getWidth() > 0) {
            bubble = curTarget;
        }
        if (bubble == null) {
            int rootArea = Math.max(1, v.getWidth() * v.getHeight());
            bubble = bubbleOf(v, 0, rootArea);
        }
        int screenArea = c.getResources().getDisplayMetrics().widthPixels
                * c.getResources().getDisplayMetrics().heightPixels;
        boolean largeContainer = v.getWidth() * v.getHeight() > screenArea * 0.35f;
        if (largeContainer) {
            View strip = findStripBubble(v, 0, dp, screenArea);
            if (strip != null) {
                bubble = strip;
                isHorizontalStrip = true;
            } else if (bubble != null
                    && bubble.getWidth() > bubble.getHeight() * 2.2f
                    && bubble.getHeight() <= Math.round(96f * dp)) {
                isHorizontalStrip = true;
            } else if (!v.getClass().getName().contains("DragPopupView")) {
                return;
            } else {
                if (bubble == null) {
                    bubble = smallestKey(v);
                    if (bubble == null) {
                        bubble = smallestWithBackground(v, screenArea);
                    }
                }
                if (bubble == null) return;
            }
        }

        View root = v.getRootView();
        if (!largeContainer
                && root != null
                && root != v
                && root.getBackground() != null
                && !root.getClass().getName().contains("DecorView")
                && root.getWidth() * root.getHeight() <= screenArea * 0.35f) {
            root.setBackground(null);
        }

        View target = bubble != null ? bubble : v;
        if (curTarget != null && curTarget != target) {
            restoreMarkers(curTarget);
        }
        if (bubble != null) {
            Drawable bg = bubble.getBackground();
            if (bg != null && !(bg instanceof GboardLiquidGlassKeyDrawable) && state.origBg == null) {
                state.origBg = bg;
            }
            clearAncestorFills(bubble, v);
            if (isHorizontalStrip) {
                stripChildBackgrounds(bubble);
            }
        } else {
            stripPopup(v, isPicker);
        }
        if (Build.VERSION.SDK_INT >= 23 && target.getForeground() != null) {
            target.setForeground(null);
        }

        state.target = target;
        state.targetSize = target.getWidth() + "x" + target.getHeight();

        GboardLiquidGlassKeyDrawable kd = new GboardLiquidGlassKeyDrawable(
                target, null, dark, false, false,
                cfg.edgePct, cfg.tintPct, cfg.dispPct, false, false);
        float panelRadius = isHorizontalStrip
                ? Math.min(24f * dp, Math.min(target.getWidth(), target.getHeight()) * 0.5f)
                : Math.min(22f * dp, Math.min(target.getWidth(), target.getHeight()) / 2.0f);
        kd.updateFineTune(cfg.thicknessPct, cfg.depthPct);
        kd.updatePopupOpacity(cfg.popupOpacityEnabled, cfg.popupOpacityPct);
        kd.setPopupPanelMode(panelRadius);
        target.setBackground(kd);

        if (isPicker) {
            updateMarkers(target, dark, cfg);
        }
    }

    private static void clearAncestorFills(View bubble, View stopAt) {
        for (View cur = bubble.getParent() instanceof View p ? p : null;
             cur != null;
             cur = cur.getParent() instanceof View p ? p : null) {
            if (cur.getBackground() != null && !(cur.getBackground() instanceof GboardLiquidGlassKeyDrawable)) {
                cur.setBackground(null);
            }
            if (Build.VERSION.SDK_INT >= 23 && cur.getForeground() != null) {
                cur.setForeground(null);
            }
            if (cur == stopAt) break;
        }
    }

    private static int countSoftKeys(View v, int depth) {
        if (depth > 8) return 0;
        if (v.getClass().getName().endsWith("SoftKeyView")) return 1;
        int count = 0;
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                count += countSoftKeys(g.getChildAt(i), depth + 1);
                if (count > 12) return count;
            }
        }
        return count;
    }

    private static int countVisibleTexts(View v, int depth) {
        if (depth > 5 || v.getVisibility() != View.VISIBLE) return 0;
        if (v instanceof TextView tv) {
            CharSequence s = tv.getText();
            return (s != null && s.length() > 0 && tv.getWidth() > 0) ? 1 : 0;
        }
        int count = 0;
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                count += countVisibleTexts(g.getChildAt(i), depth + 1);
                if (count >= 2) return count;
            }
        }
        return count;
    }

    private static boolean isInsideKeyboardHost(View v) {
        for (View cur = v; cur != null; cur = cur.getParent() instanceof View p ? p : null) {
            String n = cur.getClass().getName();
            if (n.contains("InputView")
                    || n.contains("KeyboardViewHolder")
                    || n.contains("KeyboardHolder")
                    || n.contains("ProactiveSuggestions")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInside(View child, View ancestor) {
        for (View x = child; x != null; x = x.getParent() instanceof View p ? p : null) {
            if (x == ancestor) return true;
        }
        return false;
    }

    private static View findStripBubble(View v, int depth, float dp, int screenArea) {
        if (!(v instanceof ViewGroup g) || depth > 6) return null;
        for (int i = 0; i < g.getChildCount(); i++) {
            View ch = g.getChildAt(i);
            if (ch.getVisibility() != View.VISIBLE || ch.getWidth() == 0 || ch.getHeight() == 0) continue;
            if (ch instanceof TextView || ch instanceof ImageView || ch.getClass().getName().endsWith("SoftKeyView")) {
                continue;
            }
            int cw = ch.getWidth();
            int chH = ch.getHeight();
            if (ch.getBackground() != null
                    && cw > chH * 2.2f
                    && chH >= Math.round(28f * dp)
                    && chH <= Math.round(96f * dp)
                    && cw * chH <= screenArea * 0.25f
                    && !canBeMarker(ch)) {
                return ch;
            }
            View nested = findStripBubble(ch, depth + 1, dp, screenArea);
            if (nested != null) return nested;
        }
        return null;
    }

    private static View bubbleOf(View v, int depth, int rootArea) {
        if (!(v instanceof ViewGroup g) || depth > 3) return null;
        View best = null;
        for (int i = 0; i < g.getChildCount(); i++) {
            View ch = g.getChildAt(i);
            if (ch.getVisibility() != View.VISIBLE || ch.getWidth() == 0 || ch.getHeight() == 0) continue;
            if (ch instanceof TextView || ch instanceof ImageView || ch.getClass().getName().endsWith("SoftKeyView")) {
                continue;
            }
            int area = ch.getWidth() * ch.getHeight();
            if (ch.getBackground() != null && area >= rootArea * 0.18f && !canBeMarker(ch)) {
                if (best == null || area > best.getWidth() * best.getHeight()) {
                    best = ch;
                }
            }
            View nested = bubbleOf(ch, depth + 1, rootArea);
            if (nested != null && (best == null || nested.getWidth() * nested.getHeight() > best.getWidth() * best.getHeight())) {
                best = nested;
            }
        }
        return best;
    }

    private static View smallestKey(View v) {
        if (v.getClass().getName().contains("SoftKeyView")
                && v.getVisibility() == View.VISIBLE && v.getWidth() > 0) {
            return v;
        }
        View best = null;
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View r = smallestKey(g.getChildAt(i));
                if (r != null && (best == null || r.getWidth() * r.getHeight() < best.getWidth() * best.getHeight())) {
                    best = r;
                }
            }
        }
        return best;
    }

    private static View smallestWithBackground(View v, int screenArea) {
        View best = null;
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View ch = g.getChildAt(i);
                if (ch.getVisibility() != View.VISIBLE || ch.getWidth() == 0) continue;
                View r = ch.getBackground() != null
                        && ch.getWidth() * ch.getHeight() < screenArea * 0.3f
                        && !(ch instanceof TextView)
                        ? ch
                        : smallestWithBackground(ch, screenArea);
                if (r != null && (best == null || r.getWidth() * r.getHeight() > best.getWidth() * best.getHeight())) {
                    best = r;
                }
            }
        }
        return best;
    }

    private static void stripPopup(View v, boolean keepMarker) {
        Drawable bg = v.getBackground();
        if (bg != null && !(bg instanceof GboardLiquidGlassKeyDrawable)) {
            v.setBackground(null);
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View ch = g.getChildAt(i);
                if (ch.getClass().getName().endsWith("SoftKeyView")) {
                    stripViewTreeBackgrounds(ch);
                    continue;
                }
                if (keepMarker && canBeMarker(ch)) continue;
                if (!(ch instanceof TextView) && !(ch instanceof ImageView)) {
                    ch.setBackground(null);
                    stripPopup(ch, false);
                } else if (ch.getWidth() >= v.getWidth() * 0.8f) {
                    ch.setBackground(null);
                }
            }
        }
    }

    private static void stripChildBackgrounds(View bubble) {
        if (!(bubble instanceof ViewGroup g)) return;
        for (int i = 0; i < g.getChildCount(); i++) {
            stripViewTreeBackgrounds(g.getChildAt(i));
        }
    }

    private static void stripViewTreeBackgrounds(View v) {
        if (v.getBackground() != null && !(v.getBackground() instanceof GboardLiquidGlassKeyDrawable)) {
            v.setBackground(null);
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                stripViewTreeBackgrounds(g.getChildAt(i));
            }
        }
    }

    private static boolean canBeMarker(View view) {
        return !(view instanceof TextView || view instanceof ImageView)
                && (!(view instanceof ViewGroup g) || g.getChildCount() == 0);
    }

    private static void updateMarkers(View bubble, boolean dark, GboardLiquidGlassRuntime.ConfigSnapshot cfg) {
        if (!(bubble instanceof ViewGroup group)) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View marker = group.getChildAt(i);
            if (!canBeMarker(marker) || marker.getVisibility() != View.VISIBLE || marker.getWidth() == 0) {
                continue;
            }
            Drawable background = marker.getBackground();
            if (background == null) continue;
            MarkerState owned = MARKERS.get(marker);
            boolean ours = owned != null && owned.lens == background;
            if (ours && owned.lens.matches(dark, false, false)) {
                owned.lens.updateConfig(cfg.edgePct, cfg.tintPct, cfg.dispPct, false, false);
                continue;
            }
            if (!ours && background instanceof GboardLiquidGlassKeyDrawable) continue;
            GboardLiquidGlassKeyDrawable lens = new GboardLiquidGlassKeyDrawable(
                    marker, null, dark, false, false,
                    cfg.edgePct, cfg.tintPct, cfg.dispPct, false, false);
            int accent = (0x66 << 24) | (GboardLiquidGlassKeyDrawable.resolveAccentTint(marker.getContext(), dark) & 0x00ffffff);
            lens.setRoundAccentMode(accent);
            MARKERS.put(marker, new MarkerState(ours ? owned.original : background, lens));
            marker.setBackground(lens);
        }
    }

    private static void restoreMarkers(View bubble) {
        if (!(bubble instanceof ViewGroup group)) return;
        for (int i = 0; i < group.getChildCount(); i++) {
            View marker = group.getChildAt(i);
            MarkerState owned = MARKERS.remove(marker);
            if (owned == null) continue;
            if (marker.getBackground() == owned.lens) {
                marker.setBackground(owned.original);
            }
        }
    }

    private static final class MarkerState {
        final Drawable original;
        final GboardLiquidGlassKeyDrawable lens;

        MarkerState(Drawable original, GboardLiquidGlassKeyDrawable lens) {
            this.original = original;
            this.lens = lens;
        }
    }

    @RequiresApi(34)
    private static final class WindowVisibilityBridge implements ViewTreeObserver.OnWindowVisibilityChangeListener {
        private final PopupState owner;

        WindowVisibilityBridge(PopupState owner) {
            this.owner = owner;
        }

        void attach(ViewTreeObserver tree) {
            tree.addOnWindowVisibilityChangeListener(this);
        }

        void detach(ViewTreeObserver tree) {
            tree.removeOnWindowVisibilityChangeListener(this);
        }

        @Override
        public void onWindowVisibilityChanged(int visibility) {
            if (visibility != View.VISIBLE) {
                owner.exit();
            }
        }
    }

    private static final class PopupState implements
            ViewTreeObserver.OnPreDrawListener,
            View.OnAttachStateChangeListener {
        final View view;
        final PopupLabels labels = new PopupLabels();
        ViewTreeObserver tree;
        Object visibilityBridge;
        boolean showing;
        View target;
        Drawable origBg;
        String sig;
        String targetSize;

        GboardLiquidGlassRuntime.ConfigSnapshot cachedCfg;
        long cachedAtMs = -1L;

        PopupState(View view) {
            this.view = view;
        }

        GboardLiquidGlassRuntime.ConfigSnapshot getConfig(Context ctx) {
            long now = SystemClock.uptimeMillis();
            if (cachedCfg != null && cachedAtMs >= 0L && (now - cachedAtMs) < CONFIG_CACHE_TTL_MS) {
                return cachedCfg;
            }
            cachedCfg = GboardLiquidGlassRuntime.readConfigSnapshot(ctx);
            cachedAtMs = now;
            return cachedCfg;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            tree = v.getViewTreeObserver();
            if (tree != null && tree.isAlive()) {
                tree.addOnPreDrawListener(this);
                if (Build.VERSION.SDK_INT >= 34) {
                    WindowVisibilityBridge bridge = new WindowVisibilityBridge(this);
                    visibilityBridge = bridge;
                    bridge.attach(tree);
                }
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            if (tree != null && tree.isAlive()) {
                tree.removeOnPreDrawListener(this);
                if (Build.VERSION.SDK_INT >= 34 && visibilityBridge instanceof WindowVisibilityBridge bridge) {
                    bridge.detach(tree);
                }
            }
            visibilityBridge = null;
            tree = null;
            exit();
        }

        private void exit() {
            labels.reconcile(view, 0, false, true);
            if (target != null) {
                restoreMarkers(target);
            }
            showing = false;
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (!view.isShown() || view.getWindowVisibility() != View.VISIBLE) {
                    if (showing) exit();
                    return true;
                }
                showing = true;
                stylePopup(view);
            } catch (Throwable ignored) {
            }
            return true;
        }
    }

    private static final class PopupLabels {
        private final IdentityHashMap<TextView, Choice> choices = new IdentityHashMap<>();
        private final IdentityHashMap<ImageView, Icon> icons = new IdentityHashMap<>();
        private int pass;

        void reconcile(View root, int color, boolean picker, boolean tintImages) {
            pass++;
            if (color != 0) {
                visit(root, color, picker, tintImages);
            }
            Iterator<Choice> it = choices.values().iterator();
            while (it.hasNext()) {
                Choice c = it.next();
                if (c.pass != pass) {
                    c.restore();
                    it.remove();
                }
            }
            Iterator<Map.Entry<ImageView, Icon>> imgIt = icons.entrySet().iterator();
            while (imgIt.hasNext()) {
                Map.Entry<ImageView, Icon> entry = imgIt.next();
                if (entry.getValue().pass != pass) {
                    entry.getValue().restore(entry.getKey());
                    imgIt.remove();
                }
            }
        }

        private void visit(View view, int color, boolean picker, boolean tintImages) {
            if (view instanceof TextView text) {
                Choice c = choices.get(text);
                if (c == null) {
                    c = new Choice(text);
                    choices.put(text, c);
                }
                c.pass = pass;
                if (picker) {
                    c.reconcileGlyph(color);
                }
                if (text.getCurrentTextColor() != color) {
                    text.setTextColor(color);
                }
            } else if (view instanceof ImageView image) {
                if (!tintImages) return;
                Icon icon = icons.get(image);
                if (icon == null) {
                    icon = new Icon(image);
                    icons.put(image, icon);
                }
                icon.pass = pass;
                if (icon.appliedColor != color) {
                    image.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
                    icon.appliedColor = color;
                }
            } else if (view instanceof ViewGroup group && !view.getClass().getName().endsWith("CardView")) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    visit(group.getChildAt(i), color, picker, tintImages);
                }
            }
        }
    }

    private static final class Icon {
        int pass;
        int appliedColor;
        final android.graphics.ColorFilter origFilter;

        Icon(ImageView image) {
            this.origFilter = image.getColorFilter();
        }

        void restore(ImageView image) {
            if (appliedColor != 0) {
                image.setColorFilter(origFilter);
                appliedColor = 0;
            }
        }
    }

    private static final class Choice {
        final TextView view;
        final int origColor;
        int pass;
        CharSequence original;
        CharSequence applied;
        int spanColor;
        float alpha = 1f;

        Choice(TextView view) {
            this.view = view;
            this.origColor = view.getCurrentTextColor();
        }

        void reconcileGlyph(int color) {
            if (view.getAlpha() > 0f && view.getAlpha() < 1f) {
                alpha = view.getAlpha();
                view.setAlpha(1f);
            }
            CharSequence current = view.getText();
            if (current == applied && spanColor == color) return;
            if (applied == null || current != applied) {
                original = current;
            }
            applied = null;
            if (!(original instanceof Spanned spans)) return;
            ForegroundColorSpan[] foreground = spans.getSpans(0, spans.length(), ForegroundColorSpan.class);
            TextAppearanceSpan[] appearances = spans.getSpans(0, spans.length(), TextAppearanceSpan.class);
            if (foreground.length == 0 && appearances.length == 0) return;
            SpannableString styled = new SpannableString(original);
            for (ForegroundColorSpan span : foreground) {
                styled.removeSpan(span);
            }
            for (TextAppearanceSpan span : appearances) {
                styled.removeSpan(span);
                styled.setSpan(new TextAppearanceSpan(
                                span.getFamily(), span.getTextStyle(), span.getTextSize(),
                                null, span.getLinkTextColor()),
                        spans.getSpanStart(span), spans.getSpanEnd(span), spans.getSpanFlags(span));
            }
            view.setText(styled);
            applied = view.getText();
            spanColor = color;
        }

        void restore() {
            if (applied != null && view.getText() == applied) {
                view.setText(original);
            }
            if (alpha != 1f && view.getAlpha() == 1f) {
                view.setAlpha(alpha);
            }
            view.setTextColor(origColor);
        }
    }
}
