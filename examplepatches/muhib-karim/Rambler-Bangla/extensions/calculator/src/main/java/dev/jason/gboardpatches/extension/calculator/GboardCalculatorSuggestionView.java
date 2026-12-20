package dev.jason.gboardpatches.extension.calculator;

import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

/** Owns calculator suggestion placement and rendering. */
final class GboardCalculatorSuggestionView {
    static final String SUGGESTION_TAG = "gboard-patches-calculator-suggestion";
    private GboardCalculatorSuggestionView() {}

    interface Actions { void accept(boolean insertEquation); void copy(); }

    static Placement resolvePlacement(View inputView) {
        if (!(inputView instanceof FrameLayout host)) return null;
        int[] loc = new int[2]; host.getLocationOnScreen(loc);
        int top = findKeyboardPanelTop(host, host, loc[1], Integer.MAX_VALUE, 0);
        return top == Integer.MAX_VALUE ? null : new Placement(host, Math.max(0, top - loc[1] + dp(host.getContext(), 4)));
    }

    static Handle show(Placement placement, GboardCalculatorSuggestion.Candidate candidate, Actions actions) {
        FrameLayout host = placement.host; Context ctx = host.getContext(); Palette pal = Palette.from(ctx, host);
        LinearLayout root = new LinearLayout(ctx);
        root.setTag(SUGGESTION_TAG); root.setOrientation(LinearLayout.HORIZONTAL); root.setGravity(Gravity.CENTER); root.setElevation(dp(ctx, 24));
        Handle handle = new Handle(host, root, actions);
        LinearLayout.LayoutParams eqP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1.7f); eqP.setMarginEnd(dp(ctx, 4));
        LinearLayout.LayoutParams resP = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f); resP.setMarginStart(dp(ctx, 4));
        root.addView(equationSuggestion(ctx, pal, candidate, handle), eqP);
        root.addView(resultSuggestion(ctx, pal, candidate, handle), resP);
        removeFrom(host);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(computeAvailableWidth(host.getWidth(), dp(ctx, 240), dp(ctx, 96)), dp(ctx, 44));
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL; p.topMargin = placement.topMargin;
        host.addView(root, p); root.bringToFront();
        return handle;
    }

    static int computeAvailableWidth(int hostWidth, int minWidthPx, int sideMarginPx) {
        int desired = Math.max(minWidthPx, hostWidth - sideMarginPx);
        return hostWidth > 0 ? Math.min(hostWidth, desired) : desired;
    }

    static void removeFrom(FrameLayout host) {
        if (host == null) return;
        for (int i = host.getChildCount() - 1; i >= 0; i--) {
            View c = host.getChildAt(i); if (c != null && SUGGESTION_TAG.equals(c.getTag())) host.removeViewAt(i);
        }
    }

    private static HorizontalScrollView equationSuggestion(Context ctx, Palette pal, GboardCalculatorSuggestion.Candidate c, Handle h) {
        HorizontalScrollView scroll = new HorizontalScrollView(ctx);
        scroll.setFillViewport(true); scroll.setHorizontalScrollBarEnabled(false); scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        styleAndBind(scroll, ctx, pal, h, true, GboardCalculatorText.localized(
                "算式 " + c.getEquation() + "，可左右捲動，點擊輸入完整算式，長按複製答案",
                "সমীকরণ " + c.getEquation() + ", ডানে-বামে স্ক্রল করুন, সম্পূর্ণ সমীকরণ বসাতে ট্যাপ করুন, উত্তর কপি করতে চেপে ধরুন",
                "Equation " + c.getEquation() + ", scroll horizontally, tap to enter the complete equation, long press to copy the answer"));
        TextView lbl = label(ctx, c.getEquation(), 17f, pal.primaryText);
        lbl.setGravity(Gravity.CENTER_VERTICAL | Gravity.START); lbl.setSingleLine(true); lbl.setPadding(dp(ctx, 14), 0, dp(ctx, 14), 0);
        bindActions(lbl, h, true);
        scroll.addView(lbl, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        scroll.post(() -> GboardCalculatorSafety.run(() -> scroll.fullScroll(View.FOCUS_RIGHT)));
        return scroll;
    }

    private static TextView resultSuggestion(Context ctx, Palette pal, GboardCalculatorSuggestion.Candidate c, Handle h) {
        TextView res = label(ctx, c.getResult(), 18f, pal.primaryText);
        res.setGravity(Gravity.CENTER); res.setMaxLines(1); res.setHorizontallyScrolling(false); res.setPadding(dp(ctx, 12), 0, dp(ctx, 12), 0);
        res.setAutoSizeTextTypeUniformWithConfiguration(10, 18, 1, TypedValue.COMPLEX_UNIT_SP);
        styleAndBind(res, ctx, pal, h, false, GboardCalculatorText.localized(
                "答案 " + c.getResult() + "，點擊輸入答案，長按複製",
                "উত্তর " + c.getResult() + ", উত্তর বসাতে ট্যাপ করুন, কপি করতে চেপে ধরুন",
                "Answer " + c.getResult() + ", tap to enter the answer, long press to copy"));
        return res;
    }

    private static void bindActions(View v, Handle h, boolean insertEq) {
        v.setOnClickListener(x -> h.accept(insertEq));
        v.setOnLongClickListener(x -> { h.copy(); return true; });
    }

    private static void styleAndBind(View v, Context ctx, Palette pal, Handle h, boolean insertEq, String desc) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(pal.surface); if (pal.stroke != 0) bg.setStroke(dp(ctx, 1), pal.stroke); bg.setCornerRadius(dp(ctx, 20));
        v.setBackground(bg); v.setElevation(dp(ctx, 24)); v.setClickable(true); v.setFocusable(true); v.setContentDescription(desc);
        bindActions(v, h, insertEq);
    }

    private static int findKeyboardPanelTop(FrameLayout host, View cur, int hostTop, int bestTop, int depth) {
        if (cur == null || depth > 16 || cur.getVisibility() != View.VISIBLE || !cur.isAttachedToWindow()) return bestTop;
        if (cur != host && cur.getWidth() >= Math.round(host.getWidth() * 0.85f) && cur.getHeight() >= dp(host.getContext(), 160)) {
            int[] loc = new int[2]; cur.getLocationOnScreen(loc);
            if (loc[1] >= hostTop + host.getHeight() / 3 && loc[1] + cur.getHeight() >= hostTop + host.getHeight() - dp(host.getContext(), 48)) {
                bestTop = Math.min(bestTop, loc[1]);
            }
        }
        if (cur instanceof ViewGroup g) for (int i = 0; i < g.getChildCount(); i++) bestTop = findKeyboardPanelTop(host, g.getChildAt(i), hostTop, bestTop, depth + 1);
        return bestTop;
    }

    private static TextView label(Context ctx, String value, float sp, int color) {
        TextView v = new TextView(ctx); v.setText(value); v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        v.setTextColor(color); v.setTypeface(Typeface.DEFAULT); v.setSingleLine(false); return v;
    }

    private static int dp(Context ctx, int v) { return Math.max(1, Math.round(v * (ctx != null ? ctx.getResources().getDisplayMetrics().density : 1f))); }

    static final class Placement {
        private final FrameLayout host; private final int topMargin;
        private Placement(FrameLayout host, int topMargin) { this.host = host; this.topMargin = topMargin; }
        FrameLayout host() { return host; }
    }

    static final class Handle {
        private final FrameLayout host; private final LinearLayout root; private final Actions actions;
        private Handle(FrameLayout host, LinearLayout root, Actions actions) { this.host = host; this.root = root; this.actions = actions; }
        private void accept(boolean eq) { GboardCalculatorSafety.run(() -> actions.accept(eq)); }
        private void copy() { GboardCalculatorSafety.run(actions::copy); }
        boolean isAttachedTo(FrameLayout expectedHost) { return host == expectedHost && root.getParent() == host; }
        void close() { GboardCalculatorSafety.run(() -> { if (root.getParent() instanceof ViewGroup p) p.removeView(root); }); }
    }

    static final class Palette {
        private static final String RAMBLER_PREF_FILE = "rambler_enhancements_prefs", PREF_KEY_AMOLED = "pref_rambler_amoled_dark_keyboard";
        final int surface, stroke, primaryText;
        private Palette(int surface, int stroke, int primaryText) { this.surface = surface; this.stroke = stroke; this.primaryText = primaryText; }
        static Palette from(Context ctx) { return from(ctx, null); }
        static Palette from(Context ctx, View host) {
            if (!isDarkSurface(ctx, host)) return new Palette(0xfff1f3f4, 0, 0xff202124);
            return isAmoledDarkEnabled(ctx) ? new Palette(Color.BLACK, 0xff2a2b2e, Color.WHITE) : new Palette(0xff303134, 0, Color.WHITE);
        }
        static boolean isDarkSurface(Context ctx, View host) {
            Boolean dark = detectDarkHostSurface(host);
            return dark != null ? dark : ctx != null && (ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        }
        static Boolean detectDarkHostSurface(View host) {
            if (host == null) return null;
            try { Integer c = findKeyboardSurfaceColor(host, host, 0); return c == null ? null : isDarkColor(c); } catch (Throwable ignored) { return null; }
        }
        static boolean isDarkColor(int argb) { return (299 * Color.red(argb) + 587 * Color.green(argb) + 114 * Color.blue(argb)) / 1000 < 128; }

        private static Integer findKeyboardSurfaceColor(View root, View cur, int depth) {
            if (cur == null || depth > 8 || cur.getVisibility() != View.VISIBLE || SUGGESTION_TAG.equals(cur.getTag())) return null;
            int rw = root.getWidth(), rh = root.getHeight(); boolean measured = rw > 0 && rh > 0;
            if (cur instanceof ViewGroup g) {
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    if (c == null || c.getVisibility() != View.VISIBLE || SUGGESTION_TAG.equals(c.getTag())) continue;
                    if (measured && (c.getWidth() < Math.round(rw * 0.70f) || c.getHeight() < Math.round(rh * 0.20f))) continue;
                    Integer cc = findKeyboardSurfaceColor(root, c, depth + 1);
                    if (cc != null) return cc;
                }
            }
            return extractDrawableColor(cur.getBackground(), 0);
        }

        private static Integer extractDrawableColor(Drawable d, int depth) {
            if (d == null || depth > 4 || d.getAlpha() < 64) return null;
            if (d instanceof ColorDrawable cd) return Color.alpha(cd.getColor()) >= 64 ? cd.getColor() : null;
            if (d instanceof GradientDrawable gd) {
                ColorStateList csl = gd.getColor();
                if (csl != null && Color.alpha(csl.getDefaultColor()) >= 64) return csl.getDefaultColor();
                int[] cols = gd.getColors(); return cols != null && cols.length > 0 && Color.alpha(cols[0]) >= 64 ? cols[0] : null;
            }
            if (d instanceof DrawableWrapper w) return extractDrawableColor(w.getDrawable(), depth + 1);
            if (d instanceof LayerDrawable ld) {
                for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) { Integer lc = extractDrawableColor(ld.getDrawable(i), depth + 1); if (lc != null) return lc; }
                return null;
            }
            Drawable cur = d.getCurrent(); return cur != null && cur != d ? extractDrawableColor(cur, depth + 1) : null;
        }

        private static boolean isAmoledDarkEnabled(Context ctx) {
            return GboardCalculatorSafety.booleanValue(() -> {
                if (ctx == null) return false;
                Context app = ctx.getApplicationContext(), lookup = app != null ? app : ctx;
                SharedPreferences prefs;
                try { prefs = lookup.getSharedPreferences(RAMBLER_PREF_FILE, Context.MODE_PRIVATE); }
                catch (IllegalStateException locked) { prefs = lookup.createDeviceProtectedStorageContext().getSharedPreferences(RAMBLER_PREF_FILE, Context.MODE_PRIVATE); }
                return prefs != null && prefs.contains(PREF_KEY_AMOLED) && prefs.getBoolean(PREF_KEY_AMOLED, false);
            }, false);
        }
    }
}
