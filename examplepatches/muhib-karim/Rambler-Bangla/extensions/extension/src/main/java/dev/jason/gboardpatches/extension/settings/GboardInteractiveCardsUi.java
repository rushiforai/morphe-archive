package dev.jason.gboardpatches.extension.settings;

import android.content.*;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.*;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.util.List;
import dev.jason.gboardpatches.extension.R;

public final class GboardInteractiveCardsUi {
    public static final int DEFAULT_BATCH_SIZE = 60;
    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private GboardInteractiveCardsUi() { }

    public static final class Palette {
        public final boolean night;
        public final int surface, surfaceAlt, stroke, primaryText, secondaryText, accent, accentContainer, onAccentContainer;
        public final int codeBackground, codeText, ripple, positiveBg, positiveText, warningBg, warningText, dangerBg, dangerText, neutralBg, neutralText;
        private Palette(boolean night, int[] c) {
            this.night = night; surface = c[0]; surfaceAlt = c[1]; stroke = c[2]; primaryText = c[3];
            secondaryText = c[4]; accent = c[5]; accentContainer = c[6]; onAccentContainer = c[7];
            codeBackground = c[8]; codeText = c[9]; ripple = c[10]; positiveBg = c[11]; positiveText = c[12];
            warningBg = c[13]; warningText = c[14]; dangerBg = c[15]; dangerText = c[16]; neutralBg = c[17]; neutralText = c[18];
        }
        public static Palette from(Context context) {
            boolean n = context != null && context.getResources() != null
                    && (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            return forNightMode(n);
        }
        public static Palette forNightMode(boolean night) {
            return new Palette(night, night
                    ? new int[] {0xFF1D2126, 0xFF2A2E34, 0x24E2E2E6, 0xFFE2E2E6, 0xFFC4C6D0, 0xFFA8C7FA, 0xFF435174, 0xFFD6E2FF, 0xFF13171C, 0xFFE6EDF3, 0x26A8C7FA, 0xFF1E3A29, 0xFFA8E6BE, 0xFF443218, 0xFFFFD599, 0xFF4C1F1D, 0xFFFFDAD6, 0xFF2A2E34, 0xFFC4C6D0}
                    : new int[] {0xFFFFFFFF, 0xFFE3E7EE, 0x1F44474E, 0xFF191C20, 0xFF44474E, 0xFF0B57D0, 0xFFD3E3FD, 0xFF0842A0, 0xFFF3F5F8, 0xFF1F2328, 0x1A0B57D0, 0xFFD7F5E3, 0xFF146C2E, 0xFFFFE8C2, 0xFF8C4A00, 0xFFFFDAD6, 0xFF8C1D18, 0xFFE3E7EE, 0xFF44474E});
        }
    }

    public static final class FilterTab {
        public final String id, label;
        public FilterTab(String id, String label) { this.id = id != null ? id : ""; this.label = label != null ? label : ""; }
    }

    public interface QueryListener { void onQueryChanged(String query); }
    public interface TabListener { void onTabSelected(String tabId); }

    public static LinearLayout buildSearchBar(Context ctx, String hint, String initQ, Palette p, QueryListener listener) {
        int minTouch = dp(ctx, 48);
        LinearLayout box = new LinearLayout(ctx); box.setOrientation(LinearLayout.HORIZONTAL); box.setGravity(Gravity.CENTER_VERTICAL);
        box.setMinimumHeight(minTouch); box.setPaddingRelative(dp(ctx, 16), dp(ctx, 2), dp(ctx, 10), dp(ctx, 2));
        box.setBackground(roundedBox(p.surface, p.stroke, dp(ctx, 1), dp(ctx, 999)));
        EditText in = new EditText(ctx); in.setBackground(null); in.setSingleLine(true); in.setHint(hint);
        in.setHintTextColor(p.secondaryText); in.setTextColor(p.primaryText); in.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        in.setMinHeight(minTouch); in.setMinimumHeight(minTouch); in.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        if (!TextUtils.isEmpty(initQ)) { in.setText(initQ); in.setSelection(initQ.length()); }
        box.addView(in, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView clear = tv(ctx, "\u2715", 14f, p.secondaryText, null); clear.setGravity(Gravity.CENTER);
        clear.setContentDescription(GboardSettingsText.get(ctx, R.string.gboard_patches_search_clear));
        clear.setPaddingRelative(dp(ctx, 8), dp(ctx, 6), dp(ctx, 8), dp(ctx, 6)); applyTouchTarget(clear, minTouch);
        clear.setVisibility(TextUtils.isEmpty(initQ) ? View.GONE : View.VISIBLE); clear.setOnClickListener(v -> in.setText(""));
        box.addView(clear, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        in.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { String v = s != null ? s.toString() : ""; clear.setVisibility(v.isEmpty() ? View.GONE : View.VISIBLE); if (listener != null) listener.onQueryChanged(v); }
        });
        return box;
    }

    public static HorizontalScrollView createChipScrollView(Context ctx) {
        HorizontalScrollView sc = new HorizontalScrollView(ctx); sc.setHorizontalScrollBarEnabled(false);
        sc.setHorizontalFadingEdgeEnabled(true); sc.setFadingEdgeLength(dp(ctx, 16));
        sc.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS); sc.setClipToPadding(true); sc.setClipChildren(true); return sc;
    }

    public static void populateFilterChips(Context ctx, HorizontalScrollView scroll, LinearLayout row, List<FilterTab> tabs, String selId, Palette p, TabListener listener) {
        row.removeAllViews(); View activeChip = null; int minTouch = dp(ctx, 48);
        for (int i = 0; i < tabs.size(); i++) {
            FilterTab tab = tabs.get(i); boolean act = tab.id.equals(selId);
            TextView chip = pillView(ctx, tab.label, 13f, act ? p.onAccentContainer : p.secondaryText, minTouch,
                    act ? p.accentContainer : p.surface, act ? Color.TRANSPARENT : p.stroke, act ? 0 : dp(ctx, 1), p.ripple);
            chip.setOnClickListener(v -> { if (!tab.id.equals(selId)) { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); if (listener != null) listener.onTabSelected(tab.id); } });
            var lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(dp(ctx, 8)); row.addView(chip, lp); if (act) activeChip = chip;
        }
        if (scroll != null && activeChip != null) { final View t = activeChip; scroll.post(() -> centerChildInScroll(scroll, row, t)); }
    }

    private static void centerChildInScroll(HorizontalScrollView sc, LinearLayout row, View c) {
        int vw = sc.getWidth(), cw = row.getWidth(); if (vw <= 0 || cw <= vw) return;
        sc.smoothScrollTo(Math.max(0, Math.min(c.getLeft() + c.getWidth() / 2 - vw / 2, Math.max(0, cw - vw))), 0);
    }

    public static TextView buildCountCaption(Context ctx, Palette p) { return tv(ctx, null, 12.5f, p.secondaryText, null); }

    public static LinearLayout buildCard(Context ctx, Palette p) {
        LinearLayout card = new LinearLayout(ctx); card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedBox(p.surface, p.stroke, dp(ctx, 1), dp(ctx, 18)));
        card.setPadding(dp(ctx, 16), dp(ctx, 14), dp(ctx, 16), dp(ctx, 14)); return card;
    }

    public static TextView buildBadge(Context ctx, String text, int bg, int tc, boolean mono) {
        TextView b = tv(ctx, text, 11f, tc, mono ? Typeface.MONOSPACE : MEDIUM); b.setSingleLine(true);
        b.setPadding(dp(ctx, 8), dp(ctx, 3), dp(ctx, 8), dp(ctx, 3)); b.setBackground(roundedBox(bg, Color.TRANSPARENT, 0, dp(ctx, 999))); return b;
    }

    public static HorizontalScrollView buildCodeBlock(Context ctx, String code, Palette p, TextView[] outTv) {
        HorizontalScrollView sc = new HorizontalScrollView(ctx); sc.setHorizontalScrollBarEnabled(true); sc.setClipToPadding(true);
        sc.setBackground(roundedBox(p.codeBackground, p.stroke, dp(ctx, 1), dp(ctx, 10))); sc.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        TextView tv = tv(ctx, code != null ? code : "", 12f, p.codeText, Typeface.MONOSPACE);
        tv.setHorizontallyScrolling(true); tv.setTextIsSelectable(true);
        sc.addView(tv, new HorizontalScrollView.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (outTv != null && outTv.length > 0) outTv[0] = tv; return sc;
    }

    public static TextView buildActionPill(Context ctx, String text, boolean primary, Palette p) {
        return pillView(ctx, text, 12.5f, primary ? p.onAccentContainer : p.primaryText, dp(ctx, 48),
                primary ? p.accentContainer : p.surface, primary ? Color.TRANSPARENT : p.stroke, primary ? 0 : dp(ctx, 1), p.ripple);
    }

    public static TextView buildShowMorePill(Context ctx, String label, Palette p, Runnable onClick) {
        TextView pill = buildActionPill(ctx, label, true, p); pill.setMinimumHeight(dp(ctx, 48));
        pill.setOnClickListener(v -> { v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); if (onClick != null) onClick.run(); });
        return pill;
    }

    public static TextView buildEmptyState(Context ctx, String msg, Palette p) {
        TextView e = tv(ctx, msg, 14f, p.secondaryText, null); e.setGravity(Gravity.CENTER);
        e.setPadding(dp(ctx, 16), dp(ctx, 28), dp(ctx, 16), dp(ctx, 28)); return e;
    }

    public static void copyToClipboard(Context ctx, String label, String content, String copiedMsg, String unavailableMsg) {
        if (ctx == null) return;
        android.content.ClipboardManager cm = ctx.getSystemService(android.content.ClipboardManager.class);
        if (cm != null) try {
            cm.setPrimaryClip(ClipData.newPlainText(label != null ? label : "", content != null ? content : ""));
            if (!TextUtils.isEmpty(copiedMsg)) Toast.makeText(ctx, copiedMsg, Toast.LENGTH_SHORT).show(); return;
        } catch (RuntimeException ignored) {}
        if (!TextUtils.isEmpty(unavailableMsg)) Toast.makeText(ctx, unavailableMsg, Toast.LENGTH_SHORT).show();
    }

    private static TextView pillView(Context ctx, String text, float sp, int tc, int minTouch, int fill, int stroke, int strokeW, int ripple) {
        TextView v = tv(ctx, text, sp, tc, MEDIUM); v.setSingleLine(true); v.setGravity(Gravity.CENTER); v.setEllipsize(TextUtils.TruncateAt.END);
        v.setPaddingRelative(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8)); applyTouchTarget(v, minTouch);
        v.setBackground(rippleBox(fill, stroke, strokeW, dp(ctx, 999), ripple)); return v;
    }
    private static TextView tv(Context c, CharSequence txt, float sp, int color, Typeface tf) {
        TextView v = new TextView(c); if (txt != null) v.setText(txt);
        v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); v.setTextColor(color); if (tf != null) v.setTypeface(tf); return v;
    }
    private static void applyTouchTarget(TextView tv, int min) { tv.setMinHeight(min); tv.setMinimumHeight(min); tv.setMinWidth(min); tv.setMinimumWidth(min); tv.setClickable(true); tv.setFocusable(true); }
    public static Drawable roundedBox(int fill, int stroke, int sw, int r) {
        GradientDrawable d = new GradientDrawable(); d.setShape(GradientDrawable.RECTANGLE); d.setColor(fill); d.setCornerRadius(r);
        if (sw > 0 && stroke != Color.TRANSPARENT) d.setStroke(sw, stroke); return d;
    }
    public static Drawable rippleBox(int fill, int stroke, int sw, int r, int ripple) {
        return new RippleDrawable(ColorStateList.valueOf(ripple), roundedBox(fill, stroke, sw, r), roundedBox(Color.WHITE, Color.TRANSPARENT, 0, r));
    }
    public static int dp(Context ctx, int val) { return Math.round(val * (ctx != null && ctx.getResources() != null ? ctx.getResources().getDisplayMetrics().density : 1f)); }
}
