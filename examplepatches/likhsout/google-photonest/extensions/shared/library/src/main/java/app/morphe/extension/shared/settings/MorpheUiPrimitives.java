package app.morphe.extension.shared.settings;

import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Build;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;
import java.util.Map;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.toolkit.ToolkitBindings;

/** Shared Material 3 UI primitives, semantic tokens, edge-to-edge inset handlers, and Hub Switcher. */
public final class MorpheUiPrimitives {

    public static final int HUB_SETTINGS = 0, HUB_TOOLKIT = 1, HUB_QUEUE = 2;
    private static final String UI_PREFS = "morphe_ui_prefs", KEY_PHOTOS_M3_THEME = "use_photos_m3_theme";
    public static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT, WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    public interface BoolCallback { void onChanged(boolean value); }
    private MorpheUiPrimitives() {}

    public static int dangerFg(Theme t) { return t.isDark ? 0xFFFF8A80 : 0xFFB3261E; }
    public static int dangerBg(Theme t) { return t.isDark ? 0xFF331416 : 0xFFFDECEC; }
    public static int successFg(Theme t) { return t.isDark ? 0xFF6EE7B7 : 0xFF146C43; }
    public static int successBg(Theme t) { return t.isDark ? 0xFF102C22 : 0xFFE6F4EC; }
    public static int hairlineColor(Theme t) { return t.isDark ? 0x26FFFFFF : 0x16000000; }
    public static int dp(float density, float dp) { return (int) (dp * density); }

    public static void toast(Context c, String msg) { toast(c, msg, false); }
    public static void toast(Context c, String msg, boolean lng) {
        if (c != null && msg != null) Toast.makeText(c, msg, lng ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT).show();
    }

    public static void clickable(View v, Runnable onClick) {
        v.setClickable(true); v.setFocusable(true);
        if (onClick != null) v.setOnClickListener(x -> onClick.run());
    }

    public static void singleLine(TextView v) { v.setSingleLine(true); v.setEllipsize(TextUtils.TruncateAt.END); }

    public static void setLeftIcon(TextView v, int type, int tint, float d, int sizeDp, int padDp) {
        Drawable ic = new MaterialVectorDrawable(type, tint);
        ic.setBounds(0, 0, dp(d, sizeDp), dp(d, sizeDp));
        v.setCompoundDrawables(ic, null, null, null);
        v.setCompoundDrawablePadding(dp(d, padDp));
    }

    public static void applyWindowChrome(Window w, Theme t) {
        if (w == null || t == null) return;
        w.setBackgroundDrawable(new ColorDrawable(t.surface));
        if (Build.VERSION.SDK_INT >= 21) {
            w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            w.setStatusBarColor(t.surface); w.setNavigationBarColor(t.surface);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            View decor = w.getDecorView(); int flags = decor.getSystemUiVisibility();
            int lf = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (Build.VERSION.SDK_INT >= 26 ? View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0);
            decor.setSystemUiVisibility(t.isDark ? (flags & ~lf) : (flags | lf));
        }
    }

    public static void applyEdgeToEdgeInsets(View root, View topBar, View scrollTarget,
                                             int sidePad, int topBase, int botBase, int fbStatus) {
        applyEdgeToEdgeInsets(root, topBar, scrollTarget, null, sidePad, topBase, botBase, fbStatus);
    }

    public static void applyEdgeToEdgeInsets(View root, View topBar, View scrollTarget, View bottomDock,
                                             int sidePad, int topBase, int botBase, int fbStatus) {
        if (root == null || Build.VERSION.SDK_INT < 20) return;
        int barL = topBar != null && topBar.getPaddingLeft() > 0 ? topBar.getPaddingLeft() : sidePad;
        int barR = topBar != null && topBar.getPaddingRight() > 0 ? topBar.getPaddingRight() : sidePad;
        int barB = topBar != null ? Math.max(topBar.getPaddingBottom(), topBase) : topBase;
        int dockL = bottomDock != null ? bottomDock.getPaddingLeft() : sidePad, dockT = bottomDock != null ? bottomDock.getPaddingTop() : 0;
        int dockR = bottomDock != null ? bottomDock.getPaddingRight() : sidePad;
        int[] loc = new int[2], lastTop = {0};

        Runnable applyTop = () -> {
            if (topBar == null) return;
            root.getLocationInWindow(loc);
            int want = Math.max(0, lastTop[0] - loc[1]) + topBase;
            if (topBar.getPaddingTop() != want) topBar.setPadding(barL, want, barR, barB);
        };
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = fbStatus, bot;
            if (Build.VERSION.SDK_INT >= 30) {
                top = Math.max(top, Math.max(insets.getInsets(WindowInsets.Type.statusBars()).top, insets.getInsets(WindowInsets.Type.displayCutout()).top));
                bot = Math.max(insets.getInsets(WindowInsets.Type.navigationBars()).bottom, insets.getInsets(WindowInsets.Type.displayCutout()).bottom);
            } else if (Build.VERSION.SDK_INT >= 28 && insets.getDisplayCutout() != null) {
                top = Math.max(top, Math.max(insets.getSystemWindowInsetTop(), insets.getDisplayCutout().getSafeInsetTop()));
                bot = Math.max(insets.getSystemWindowInsetBottom(), insets.getDisplayCutout().getSafeInsetBottom());
            } else {
                top = Math.max(top, insets.getSystemWindowInsetTop());
                bot = insets.getSystemWindowInsetBottom();
            }
            lastTop[0] = top; applyTop.run();
            if (scrollTarget != null) scrollTarget.setPadding(sidePad, scrollTarget.getPaddingTop(), sidePad, bot + botBase);
            if (bottomDock != null) bottomDock.setPadding(dockL, dockT, dockR, bot + botBase);
            return insets;
        });
        root.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> { if (lastTop[0] > 0) applyTop.run(); });
    }

    public static AlertDialog showStyledAlertDialog(Context c, AlertDialog.Builder b) {
        AlertDialog d = b.create(); styleAlertDialog(c, d); d.show(); applyAlertDialogButtonColors(c, d); return d;
    }

    public static void styleAlertDialog(Context c, AlertDialog d) {
        if (d == null) return;
        Window w = d.getWindow(); View decor = w != null ? w.getDecorView() : null;
        if (decor != null) decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { applyAlertDialogButtonColors(c, d); }
            @Override public void onViewDetachedFromWindow(View v) {}
        });
    }

    private static void applyAlertDialogButtonColors(Context c, AlertDialog d) {
        try {
            Theme t = Theme.get(c); int dis = (t.textSecondary & 0x00FFFFFF) | 0x61000000;
            int[][] st = {new int[]{-android.R.attr.state_enabled}, new int[0]};
            ColorStateList pos = new ColorStateList(st, new int[]{dis, t.primary}), sec = new ColorStateList(st, new int[]{dis, t.textSecondary});
            for (int id : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
                Button b = d.getButton(id);
                if (b != null) b.setTextColor(id == AlertDialog.BUTTON_POSITIVE ? pos : sec);
            }
        } catch (Throwable ignored) {}
    }

    public static int resolveFallbackStatusBarHeight(Activity a, float d) {
        try {
            int id = a.getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (id > 0) { int h = a.getResources().getDimensionPixelSize(id); if (h > 0) return h; }
        } catch (Throwable ignored) {}
        return dp(d, 24);
    }

    public static GradientDrawable roundedDrawable(int c, float r) { return outlinedDrawable(c, Color.TRANSPARENT, 0, r); }

    public static GradientDrawable outlinedDrawable(int fill, int stroke, int strokePx, float r) {
        GradientDrawable gd = new GradientDrawable(); gd.setCornerRadius(r); gd.setColor(fill);
        if (strokePx > 0 && stroke != Color.TRANSPARENT) gd.setStroke(strokePx, stroke);
        return gd;
    }

    public static Drawable ripplePillDrawable(int fill, int ripple, int stroke, int strokePx, float r) {
        GradientDrawable content = outlinedDrawable(fill, stroke, strokePx, r);
        return Build.VERSION.SDK_INT >= 21 ? new RippleDrawable(ColorStateList.valueOf(ripple), content, roundedDrawable(Color.WHITE, r)) : content;
    }

    public static Drawable rowRippleDrawable(Theme t) {
        int r = t.isDark ? 0x1E5AE3CF : 0x16006A60;
        return Build.VERSION.SDK_INT >= 21 ? new RippleDrawable(ColorStateList.valueOf(r), null, roundedDrawable(Color.WHITE, 0f)) : new ColorDrawable(Color.TRANSPARENT);
    }

    public static Drawable circularRippleDrawable(Theme t) {
        int r = t.isDark ? 0x26FFFFFF : 0x18000000;
        GradientDrawable gd = new GradientDrawable(); gd.setShape(GradientDrawable.OVAL);
        if (Build.VERSION.SDK_INT >= 21) { gd.setColor(Color.WHITE); return new RippleDrawable(ColorStateList.valueOf(r), null, gd); }
        gd.setColor(t.surfaceContainer); return gd;
    }

    public static void clipToRoundedRect(View v, float r) {
        if (v != null && Build.VERSION.SDK_INT >= 21) {
            v.setOutlineProvider(new ViewOutlineProvider() { @Override public void getOutline(View view, Outline o) { o.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r); } });
            v.setClipToOutline(true);
        }
    }

    // ─── Fluent Layout & Component Builders ─────────────────────────────────
    public static LinearLayout col(Context c) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.VERTICAL); return l; }
    public static LinearLayout col(Context c, ViewGroup.LayoutParams p) { LinearLayout l = col(c); l.setLayoutParams(p); return l; }
    public static LinearLayout row(Context c) { return row(c, Gravity.CENTER_VERTICAL); }
    public static LinearLayout row(Context c, int g) { LinearLayout l = new LinearLayout(c); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(g); return l; }
    public static LinearLayout row(Context c, int g, ViewGroup.LayoutParams p) { LinearLayout l = row(c, g); l.setLayoutParams(p); return l; }

    public static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    public static LinearLayout.LayoutParams lp(int w, int h, float wt) { return new LinearLayout.LayoutParams(w, h, wt); }
    public static LinearLayout.LayoutParams margins(float d, int l, int t, int r, int b) { return margins(lp(MATCH, WRAP), dp(d, l), dp(d, t), dp(d, r), dp(d, b)); }
    public static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) { p.setMargins(l, t, r, b); return p; }
    public static <V extends View> V margins(V v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams raw = v.getLayoutParams();
        ViewGroup.MarginLayoutParams mlp = raw instanceof ViewGroup.MarginLayoutParams ? (ViewGroup.MarginLayoutParams) raw : lp(WRAP, WRAP);
        mlp.setMargins(l, t, r, b); v.setLayoutParams(mlp); return v;
    }

    public static <V extends View> V pad(V v, int h, int vp) { v.setPadding(h, vp, h, vp); return v; }
    public static <V extends View> V pad(V v, int l, int t, int r, int b) { v.setPadding(l, t, r, b); return v; }
    public static <V extends View> V pad(V v, float d, int l, int t, int r, int b) { return pad(v, dp(d, l), dp(d, t), dp(d, r), dp(d, b)); }

    public static TextView tv(Context c, CharSequence txt, float sp, int color) { return tv(c, txt, sp, color, false); }
    public static TextView tv(Context c, CharSequence txt, float sp, int color, boolean bold) {
        TextView t = new TextView(c); if (txt != null) t.setText(txt); t.setTextSize(sp); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD); return t;
    }
    public static TextView mediumTv(Context c, CharSequence txt, float sp, int color) {
        TextView t = tv(c, txt, sp, color, false); t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL)); return t;
    }
    public static TextView bodyTv(Context c, CharSequence txt, float sp, int color) {
        TextView t = tv(c, txt, sp, color, false); t.setLineSpacing(0f, 1.25f); return t;
    }

    public static ScrollView fadedScroll(Activity a, float d) { return fadedScroll(a, d, 0); }
    public static ScrollView fadedScroll(Activity a, float d, int heightDp) {
        ScrollView sv = new ScrollView(a); sv.setVerticalFadingEdgeEnabled(true); sv.setFadingEdgeLength(dp(d, 18));
        sv.setLayoutParams(lp(MATCH, heightDp > 0 ? dp(d, heightDp) : MATCH)); return sv;
    }

    public static LinearLayout createOutlinedCard(Activity a, float d, Theme t) {
        LinearLayout card = col(a, margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 12)));
        float r = 18 * d; card.setBackground(outlinedDrawable(t.surfaceContainer, t.cardBorder, (int) Math.max(1, d), r)); clipToRoundedRect(card, r);
        return card;
    }

    public static TextView[] addAccentCard(Activity a, LinearLayout p, float d, Theme th, String title, String sub) {
        LinearLayout card = pad(col(a), dp(d, 13), dp(d, 13));
        card.setBackground(outlinedDrawable(th.isDark ? 0x224CDAC6 : 0x16006A60, th.primary, (int) Math.max(1, d), 14 * d));
        TextView t = mediumTv(a, title, 14f, th.primary), s = bodyTv(a, sub, 12f, th.textSecondary); s.setLineSpacing(0f, 1.2f);
        card.addView(t); card.addView(s, margins(lp(MATCH, WRAP), 0, dp(d, 4), 0, 0));
        if (p != null) p.addView(card, margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 12)));
        return new TextView[]{t, s};
    }

    public static LinearLayout addSurfaceCard(Activity a, LinearLayout p, float d, Theme th, float radDp, int padDp, int botMarginDp) {
        LinearLayout card = pad(col(a), dp(d, padDp), dp(d, padDp)); float r = radDp * d;
        card.setBackground(outlinedDrawable(th.surfaceContainer, hairlineColor(th), (int) Math.max(1, d), r));
        if (radDp >= 16f) clipToRoundedRect(card, r);
        card.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, botMarginDp)));
        if (p != null) p.addView(card);
        return card;
    }

    public static TextView addInfoCard(Activity a, LinearLayout p, float d, Theme th, String title, String body) {
        LinearLayout card = addSurfaceCard(a, p, d, th, 12f, 13, 10);
        card.addView(mediumTv(a, title, 14f, th.primary));
        TextView b = bodyTv(a, body, 12.2f, th.textPrimary);
        b.setLayoutParams(margins(lp(MATCH, WRAP), 0, dp(d, 4), 0, 0)); card.addView(b); return b;
    }

    public static TextView addSectionHeader(Context c, LinearLayout p, float d, Theme t, String title) {
        TextView h = pad(mediumTv(c, title, 13f, t.primary), dp(d, 16), dp(d, 16), dp(d, 16), dp(d, 6));
        if (p != null) p.addView(h); return h;
    }

    public static View addDivider(Context c, LinearLayout p, float d, Theme t, int lDp, int rDp) {
        View div = new View(c); div.setBackgroundColor(t.isDark ? 0x14FFFFFF : 0x0A000000);
        div.setLayoutParams(margins(lp(MATCH, (int) Math.max(1, 0.75f * d)), dp(d, lDp), 0, dp(d, rDp), 0));
        if (p != null) p.addView(div); return div;
    }

    public static FrameLayout iconWell(Context c, float d, Drawable ic, int bg, float radDp, int boxDp, int icDp) {
        FrameLayout box = new FrameLayout(c); int bs = dp(d, boxDp), is = dp(d, icDp);
        box.setLayoutParams(lp(bs, bs)); box.setBackground(roundedDrawable(bg, radDp * d));
        ImageView iv = new ImageView(c); iv.setImageDrawable(ic);
        box.addView(iv, new FrameLayout.LayoutParams(is, is, Gravity.CENTER));
        return box;
    }

    public static TextView pillButton(Activity c, float d, Theme t, String label, boolean primary, Runnable onClick) {
        return pillButton(c, d, t, label, primary ? t.primary : t.surfaceContainer, primary ? t.onPrimary : t.primary,
                primary ? Color.TRANSPARENT : t.primary, 18f, onClick);
    }

    public static TextView pillButton(Activity c, float d, Theme t, String label, int fill, int fg, int stroke, float radDp, Runnable onClick) {
        TextView b = tv(c, label, 13f, fg, false); b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setGravity(Gravity.CENTER); b.setSingleLine(true); pad(b, dp(d, 14), dp(d, 10));
        b.setBackground(ripplePillDrawable(fill, t.isDark ? 0x26FFFFFF : 0x18000000, stroke, stroke == Color.TRANSPARENT ? 0 : (int) Math.max(1, d), radDp * d));
        clickable(b, onClick); return b;
    }

    public static Switch addSwitchRow(Activity c, LinearLayout p, float d, Theme t, String title, String sub, boolean chk, int vPadDp, BoolCallback cb) {
        LinearLayout r = pad(row(c), 0, dp(d, vPadDp)), tc = col(c, lp(0, WRAP, 1f));
        tc.addView(mediumTv(c, title, 14.5f, t.textPrimary));
        Switch sw = new Switch(c); sw.setChecked(chk); sw.setLayoutParams(margins(lp(WRAP, WRAP), dp(d, 10), 0, 0, 0));
        if (sub != null && !sub.isEmpty()) { TextView ts = tv(c, sub, 12f, t.textSecondary, false); ts.setLineSpacing(0f, 1.15f); tc.addView(ts); sw.setTag(ts); }
        if (cb != null) sw.setOnCheckedChangeListener((btn, v) -> cb.onChanged(v));
        r.addView(tc); r.addView(sw); r.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        if (p != null) p.addView(r); return sw;
    }

    public static LinearLayout optionCard(Activity c, float d, Theme t, int iconType, String title, String desc, boolean sel, Runnable onClick) {
        LinearLayout card = pad(row(c), dp(d, 14), dp(d, 12));
        card.setLayoutParams(margins(lp(MATCH, WRAP), 0, 0, 0, dp(d, 10)));
        card.setBackground(ripplePillDrawable(sel ? t.cardActive : t.card, t.isDark ? 0x225AE3CF : 0x16006A60,
                sel ? t.cardBorderActive : t.cardBorder, dp(d, sel ? 1.5f : 1f), 14 * d));
        clickable(card, onClick);
        card.addView(margins(iconWell(c, d, new MaterialVectorDrawable(iconType, sel ? t.primary : t.textSecondary),
                sel ? t.primaryContainer : t.surfaceContainer, 11f, 36, 18), 0, 0, dp(d, 12), 0));
        LinearLayout tc = col(c, lp(0, WRAP, 1f)); tc.addView(mediumTv(c, title, 14.5f, t.textPrimary));
        if (desc != null && !desc.isEmpty()) { TextView td = bodyTv(c, desc, 12f, t.textSecondary); td.setLineSpacing(0f, 1.15f); tc.addView(td); }
        card.addView(tc);
        if (sel) {
            ImageView chk = new ImageView(c); chk.setImageDrawable(new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CHECK, t.primary));
            int cs = dp(d, 20); card.addView(chk, margins(lp(cs, cs), dp(d, 8), 0, 0, 0));
        }
        return card;
    }

    public static Dialog createM3Dialog(Activity a, String title, View customView) {
        float d = a.getResources().getDisplayMetrics().density; Theme t = Theme.get(a);
        Dialog dlg = new Dialog(a); dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout root = col(a); float r = 28 * d;
        root.setBackground(outlinedDrawable(t.surface, t.cardBorder, (int) Math.max(1, d), r)); clipToRoundedRect(root, r);
        LinearLayout hdr = pad(row(a), dp(d, 20), dp(d, 20), dp(d, 20), dp(d, 8));
        hdr.addView(tv(a, title, 17.5f, t.textPrimary, true), lp(0, WRAP, 1f));
        View btnClose = createHeaderIconButton(a, new MaterialVectorDrawable(MaterialVectorDrawable.TYPE_CLOSE, t.textSecondary), d, t, "Close", dlg::dismiss);
        margins(btnClose, 0, 0, dp(d, -8), 0);
        hdr.addView(btnClose); root.addView(hdr);
        if (customView != null) root.addView(customView);
        dlg.setContentView(root);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(Math.min((int) (a.getResources().getDisplayMetrics().widthPixels * 0.90f), dp(d, 460)), WRAP);
            w.setGravity(Gravity.CENTER);
        }
        return dlg;
    }

    public static Dialog createM3ActionDialog(Activity a, String title, View v, String okText, Runnable onOk) {
        return createM3ActionDialog(a, title, v, okText, onOk, false);
    }

    public static Dialog createM3ActionDialog(Activity a, String title, View v, String okText, Runnable onOk, boolean destructive) {
        float d = a.getResources().getDisplayMetrics().density; Theme t = Theme.get(a);
        Dialog dlg = createM3Dialog(a, title, v);
        LinearLayout acts = pad(row(a, Gravity.END | Gravity.CENTER_VERTICAL), dp(d, 20), dp(d, 8), dp(d, 20), dp(d, 18));
        TextView bCancel = pad(pillButton(a, d, t, "Cancel", t.surfaceContainer, t.primary, Color.TRANSPARENT, 18f, dlg::dismiss), dp(d, 16), dp(d, 9.5f));
        bCancel.setTextSize(13.5f); acts.addView(bCancel, margins(lp(WRAP, WRAP), 0, 0, dp(d, 10), 0));
        TextView bOk = pad(pillButton(a, d, t, okText, destructive ? (t.isDark ? 0xFFBA1A1A : 0xFFB3261E) : t.primary, t.onPrimary, Color.TRANSPARENT, 18f,
                () -> { dlg.dismiss(); if (onOk != null) onOk.run(); }), dp(d, 20), dp(d, 9.5f));
        bOk.setTextSize(13.5f); acts.addView(bOk, lp(WRAP, WRAP));
        ((LinearLayout) ((ViewGroup) dlg.findViewById(android.R.id.content)).getChildAt(0)).addView(acts);
        return dlg;
    }

    public static Dialog createM3MessageDialog(Activity a, String title, CharSequence msg, String okText, Runnable onOk, boolean destructive) {
        float d = a.getResources().getDisplayMetrics().density;
        LinearLayout l = pad(col(a), dp(d, 22), dp(d, 4), dp(d, 22), dp(d, 12));
        l.addView(bodyTv(a, msg, 13.5f, Theme.get(a).textPrimary));
        return createM3ActionDialog(a, title, l, okText, onOk, destructive);
    }

    public static void copyToClipboard(Context c, String label, CharSequence txt, String toastMsg) {
        if (c == null || txt == null) return;
        try {
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText(label, txt));
            toast(c, toastMsg);
        } catch (Throwable ignored) {}
    }

    public static String readClipboardText(Context c) {
        if (c == null) return null;
        try {
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return null;
            ClipData clip = cm.getPrimaryClip();
            CharSequence t = (clip != null && clip.getItemCount() > 0) ? clip.getItemAt(0).getText() : null;
            return t != null ? t.toString() : null;
        } catch (Throwable ignored) { return null; }
    }

    public static View createHeaderIconButton(Activity a, Drawable ic, float d, Theme t, String desc, Runnable onClick) {
        FrameLayout btn = new FrameLayout(a); int sz = dp(d, 48), isz = dp(d, 22);
        btn.setLayoutParams(lp(sz, sz)); btn.setTag("toolkit_no_avatar");
        if (desc != null) btn.setContentDescription(desc);
        btn.setBackground(circularRippleDrawable(t));
        ImageView iv = new ImageView(a); iv.setImageDrawable(ic);
        btn.addView(iv, new FrameLayout.LayoutParams(isz, isz, Gravity.CENTER));
        clickable(btn, onClick); return btn;
    }

    public static LinearLayout buildHubSwitcher(Activity a, float d, Theme t, int activeTab, int queueRem, boolean paused,
                                                Runnable onSettings, Runnable onToolkit, Runnable onQueue) {
        int p = dp(d, 4); LinearLayout bar = pad(row(a), p, p);
        bar.setBackground(outlinedDrawable(t.card, t.cardBorder, (int) Math.max(1, d), 16 * d));
        bar.addView(createHubTab(a, d, t, MaterialVectorDrawable.TYPE_TUNE, "Settings", activeTab == HUB_SETTINGS, null, false, onSettings));
        if (ToolkitBindings.isPatchIncluded()) {
            bar.addView(createHubTab(a, d, t, MaterialVectorDrawable.TYPE_TOOLKIT, "Toolkit", activeTab == HUB_TOOLKIT, null, false, onToolkit));
            bar.addView(createHubTab(a, d, t, MaterialVectorDrawable.TYPE_QUEUE, "Queue", activeTab == HUB_QUEUE,
                    queueRem > 0 ? String.valueOf(queueRem) : null, paused, onQueue));
        }
        return bar;
    }

    private static View createHubTab(Activity a, float d, Theme t, int icType, String lbl, boolean sel, String badgeTxt, boolean paused, Runnable onClick) {
        LinearLayout tab = pad(row(a, Gravity.CENTER), dp(d, 8), dp(d, 6));
        tab.setMinimumHeight(dp(d, 42)); tab.setLayoutParams(lp(0, WRAP, 1f));
        int fg = sel ? t.onPrimary : t.textSecondary;
        tab.setBackground(ripplePillDrawable(sel ? t.primary : Color.TRANSPARENT, t.isDark ? 0x225AE3CF : 0x16006A60,
                sel ? t.primary : Color.TRANSPARENT, sel ? (int) Math.max(1, d) : 0, 12 * d));
        ImageView iv = new ImageView(a); iv.setImageDrawable(new MaterialVectorDrawable(icType, fg)); int is = dp(d, 16);
        tab.addView(iv, margins(lp(is, is), 0, 0, dp(d, 6), 0));
        TextView lv = mediumTv(a, lbl, 13f, fg); if (sel) lv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        singleLine(lv); tab.addView(lv);
        if (badgeTxt != null && !badgeTxt.isEmpty()) {
            TextView b = pad(tv(a, badgeTxt, 10f, sel ? t.primary : (paused ? t.onPrimaryContainer : t.onPrimary), true), dp(d, 5), dp(d, 1));
            b.setBackground(roundedDrawable(sel ? t.onPrimary : (paused ? t.surfaceContainer : t.primary), 9 * d));
            tab.addView(b, margins(lp(WRAP, WRAP), dp(d, 5), 0, 0, 0));
        }
        clickable(tab, (!sel && onClick != null) ? onClick : null); return tab;
    }

    public static TextView createChipPill(Activity a, float d, Theme t, String txt, boolean active, Runnable onClick) {
        TextView chip = pad(tv(a, txt, 12.5f, active ? t.onPrimary : t.textPrimary, false), dp(d, 14), dp(d, 8));
        chip.setTypeface(Typeface.create("sans-serif-medium", active ? Typeface.BOLD : Typeface.NORMAL));
        chip.setGravity(Gravity.CENTER); chip.setSingleLine(true); chip.setMinimumHeight(dp(d, 40));
        chip.setBackground(ripplePillDrawable(active ? t.primary : t.surfaceContainer, t.isDark ? 0x225AE3CF : 0x16006A60,
                active ? t.primary : t.cardBorder, (int) Math.max(1, d), 14 * d));
        clickable(chip, onClick); return chip;
    }

    // ─── Programmatic Material 3 Vector Icons ───────────────────────────────
    public static class MaterialVectorDrawable extends Drawable {
        public static final int TYPE_TUNE = 1, TYPE_LOGS = 2, TYPE_SEARCH = 3, TYPE_ADD = 4, TYPE_MORE = 5,
                TYPE_CLOSE = 6, TYPE_CHEVRON_DOWN = 7, TYPE_CHEVRON_UP = 8, TYPE_SYNC = 9, TYPE_REFRESH = 9,
                TYPE_EXPAND = 10, TYPE_COLLAPSE = 11, TYPE_IMPORT = 12, TYPE_PASTE = 13, TYPE_EXPORT = 14,
                TYPE_CLIPBOARD = 15, TYPE_PRESETS = 16, TYPE_DIAGNOSTICS = 17, TYPE_DELETE = 18, TYPE_RESTART = 19,
                TYPE_CHECK = 20, TYPE_TOOLKIT = 21, TYPE_LOCK = 22, TYPE_FOLDER = 23, TYPE_STAR = 24,
                TYPE_CALENDAR = 25, TYPE_SORT = 26, TYPE_ARCHIVE = 27, TYPE_PHOTO = 28, TYPE_VIDEO = 29,
                TYPE_DOWNLOAD = 30, TYPE_GRID = 31, TYPE_LIST = 32, TYPE_TAG = 33, TYPE_SHIELD = 34,
                TYPE_SHARE = 35, TYPE_CHEVRON_RIGHT = 36, TYPE_ARROW_BACK = 37, TYPE_FILTER = 38, TYPE_CLOUD = 39,
                TYPE_STORAGE = 40, TYPE_QUEUE = 41, TYPE_CHEVRON_LEFT = 42, TYPE_CHEVRON_FIRST = 43,
                TYPE_CHEVRON_LAST = 44, TYPE_PLAY = 45;

        private final int type; private final Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG), fp = new Paint(Paint.ANTI_ALIAS_FLAG);

        public MaterialVectorDrawable(int type, int color) {
            this.type = type;
            sp.setColor(color); sp.setStyle(Paint.Style.STROKE); sp.setStrokeCap(Paint.Cap.ROUND); sp.setStrokeJoin(Paint.Join.ROUND);
            fp.setColor(color); fp.setStyle(Paint.Style.FILL);
        }

        private void ln(Canvas c, float w, float h, float x1, float y1, float x2, float y2) { c.drawLine(w * x1, h * y1, w * x2, h * y2, sp); }
        private void rr(Canvas c, float w, float h, float l, float t, float r, float b, float rx, float ry) { c.drawRoundRect(new RectF(w * l, h * t, w * r, h * b), w * rx, h * ry, sp); }
        private void dot(Canvas c, float w, float h, float m, float cx, float cy, float rm, boolean fill) { c.drawCircle(w * cx, h * cy, m * rm, fill ? fp : sp); }
        private void poly(Canvas c, float w, float h, boolean closed, boolean fill, float... xy) {
            Path p = new Path(); p.moveTo(w * xy[0], h * xy[1]);
            for (int i = 2; i < xy.length; i += 2) p.lineTo(w * xy[i], h * xy[i + 1]);
            if (closed) p.close(); c.drawPath(p, fill ? fp : sp);
        }

        @Override public void draw(Canvas c) {
            Rect b = getBounds(); if (b.isEmpty()) return;
            float w = b.width(), h = b.height(), m = Math.min(w, h);
            sp.setStrokeWidth(Math.max(2.2f, m * 0.095f));
            c.save(); c.translate(b.left, b.top);
            switch (type) {
                case TYPE_TUNE:
                    ln(c, w, h, .12f, .28f, .88f, .28f); dot(c, w, h, m, .38f, .28f, .12f, true);
                    ln(c, w, h, .12f, .50f, .88f, .50f); dot(c, w, h, m, .68f, .50f, .12f, true);
                    ln(c, w, h, .12f, .72f, .88f, .72f); dot(c, w, h, m, .32f, .72f, .12f, true); break;
                case TYPE_LOGS: case TYPE_DIAGNOSTICS:
                    rr(c, w, h, .14f, .18f, .86f, .82f, .12f, .12f);
                    poly(c, w, h, false, false, .28f, .37f, .43f, .50f, .28f, .63f);
                    ln(c, w, h, .51f, .63f, .72f, .63f); dot(c, w, h, m, .71f, .35f, .065f, true); break;
                case TYPE_SEARCH: dot(c, w, h, m, .42f, .42f, .26f, false); ln(c, w, h, .60f, .60f, .86f, .86f); break;
                case TYPE_ADD: ln(c, w, h, .50f, .18f, .50f, .82f); ln(c, w, h, .18f, .50f, .82f, .50f); break;
                case TYPE_MORE: dot(c, w, h, m, .50f, .24f, .085f, true); dot(c, w, h, m, .50f, .50f, .085f, true); dot(c, w, h, m, .50f, .76f, .085f, true); break;
                case TYPE_CLOSE: ln(c, w, h, .24f, .24f, .76f, .76f); ln(c, w, h, .24f, .76f, .76f, .24f); break;
                case TYPE_CHEVRON_DOWN: poly(c, w, h, false, false, .24f, .38f, .50f, .64f, .76f, .38f); break;
                case TYPE_CHEVRON_UP: poly(c, w, h, false, false, .24f, .64f, .50f, .38f, .76f, .64f); break;
                case TYPE_CHEVRON_RIGHT: poly(c, w, h, false, false, .38f, .26f, .62f, .50f, .38f, .74f); break;
                case TYPE_CHEVRON_LEFT: poly(c, w, h, false, false, .62f, .26f, .38f, .50f, .62f, .74f); break;
                case TYPE_SYNC:
                    c.drawArc(new RectF(w * .18f, h * .18f, w * .82f, h * .82f), 45, 275, false, sp);
                    poly(c, w, h, true, true, .74f, .38f, .92f, .38f, .74f, .56f); break;
                case TYPE_EXPAND: ln(c, w, h, .50f, .44f, .50f, .72f); // fall through
                case TYPE_COLLAPSE:
                    poly(c, w, h, true, false, .16f, .28f, .42f, .28f, .52f, .38f, .84f, .38f, .84f, .78f, .16f, .78f);
                    ln(c, w, h, .34f, .58f, .66f, .58f); break;
                case TYPE_IMPORT:
                    rr(c, w, h, .22f, .16f, .78f, .84f, .10f, .10f); ln(c, w, h, .50f, .30f, .50f, .66f);
                    poly(c, w, h, false, false, .34f, .52f, .50f, .68f, .66f, .52f); break;
                case TYPE_PASTE:
                    rr(c, w, h, .22f, .24f, .78f, .84f, .08f, .08f); rr(c, w, h, .36f, .16f, .64f, .30f, .04f, .04f);
                    ln(c, w, h, .34f, .46f, .66f, .46f); ln(c, w, h, .34f, .62f, .56f, .62f); break;
                case TYPE_EXPORT:
                    rr(c, w, h, .22f, .16f, .78f, .84f, .10f, .10f); ln(c, w, h, .50f, .68f, .50f, .32f);
                    poly(c, w, h, false, false, .34f, .46f, .50f, .30f, .66f, .46f); break;
                case TYPE_CLIPBOARD: rr(c, w, h, .30f, .16f, .82f, .70f, .08f, .08f); rr(c, w, h, .18f, .30f, .70f, .84f, .08f, .08f); break;
                case TYPE_PRESETS: {
                    Path st = new Path(); float cx = w * .50f, cy = h * .50f;
                    st.moveTo(cx, h * .16f); st.quadTo(cx, cy, w * .84f, cy); st.quadTo(cx, cy, cx, h * .84f);
                    st.quadTo(cx, cy, w * .16f, cy); st.quadTo(cx, cy, cx, h * .16f); st.close(); c.drawPath(st, fp); break;
                }
                case TYPE_DELETE:
                    ln(c, w, h, .20f, .28f, .80f, .28f); ln(c, w, h, .38f, .20f, .62f, .20f);
                    poly(c, w, h, false, false, .26f, .28f, .30f, .82f, .70f, .82f, .74f, .28f);
                    ln(c, w, h, .42f, .40f, .42f, .72f); ln(c, w, h, .58f, .40f, .58f, .72f); break;
                case TYPE_RESTART: c.drawArc(new RectF(w * .20f, h * .20f, w * .80f, h * .80f), 125, 290, false, sp); ln(c, w, h, .50f, .12f, .50f, .46f); break;
                case TYPE_CHECK: poly(c, w, h, false, false, .20f, .50f, .42f, .72f, .80f, .28f); break;
                case TYPE_TOOLKIT: // gear: ring, hub and eight teeth
                    dot(c, w, h, m, .50f, .50f, .25f, false); dot(c, w, h, m, .50f, .50f, .07f, true);
                    for (int tooth = 0; tooth < 8; tooth++) {
                        double ang = Math.PI * tooth / 4.0;
                        float cx = (float) Math.cos(ang), cy = (float) Math.sin(ang);
                        ln(c, w, h, .50f + cx * .23f, .50f + cy * .23f, .50f + cx * .37f, .50f + cy * .37f);
                    }
                    break;
                case TYPE_LOCK:
                    c.drawArc(new RectF(w * .32f, h * .16f, w * .68f, h * .52f), 180, 180, false, sp);
                    ln(c, w, h, .32f, .34f, .32f, .50f); ln(c, w, h, .68f, .34f, .68f, .50f);
                    rr(c, w, h, .22f, .48f, .78f, .84f, .08f, .08f); dot(c, w, h, m, .50f, .64f, .06f, true); break;
                case TYPE_FOLDER: poly(c, w, h, true, false, .16f, .28f, .42f, .28f, .50f, .36f, .84f, .36f, .84f, .78f, .16f, .78f); break;
                case TYPE_STAR: {
                    Path st = new Path(); float cx = w * .50f, cy = h * .50f, rO = m * .36f, rI = rO * .45f;
                    for (int si = 0; si < 10; si++) {
                        float r = (si % 2 == 0) ? rO : rI; double a = -Math.PI / 2 + si * Math.PI / 5;
                        float x = (float) (cx + r * Math.cos(a)), y = (float) (cy + r * Math.sin(a));
                        if (si == 0) st.moveTo(x, y); else st.lineTo(x, y);
                    }
                    st.close(); c.drawPath(st, sp); break;
                }
                case TYPE_CALENDAR:
                    rr(c, w, h, .20f, .24f, .80f, .82f, .08f, .08f); ln(c, w, h, .20f, .42f, .80f, .42f);
                    ln(c, w, h, .34f, .16f, .34f, .28f); ln(c, w, h, .66f, .16f, .66f, .28f); break;
                case TYPE_SORT:
                    ln(c, w, h, .35f, .76f, .35f, .24f); poly(c, w, h, false, false, .22f, .38f, .35f, .24f, .48f, .38f);
                    ln(c, w, h, .65f, .24f, .65f, .76f); poly(c, w, h, false, false, .52f, .62f, .65f, .76f, .78f, .62f); break;
                case TYPE_ARCHIVE:
                    rr(c, w, h, .18f, .34f, .82f, .82f, .06f, .06f); rr(c, w, h, .14f, .20f, .86f, .34f, .04f, .04f); ln(c, w, h, .38f, .54f, .62f, .54f); break;
                case TYPE_PHOTO:
                    rr(c, w, h, .16f, .20f, .84f, .80f, .08f, .08f);
                    poly(c, w, h, false, false, .22f, .72f, .44f, .46f, .58f, .60f, .68f, .50f, .78f, .72f); dot(c, w, h, m, .36f, .36f, .06f, true); break;
                case TYPE_VIDEO:
                    rr(c, w, h, .16f, .24f, .64f, .76f, .08f, .08f); poly(c, w, h, true, false, .66f, .40f, .84f, .26f, .84f, .74f, .66f, .60f); break;
                case TYPE_DOWNLOAD:
                    ln(c, w, h, .50f, .18f, .50f, .62f); poly(c, w, h, false, false, .32f, .46f, .50f, .64f, .68f, .46f); ln(c, w, h, .22f, .78f, .78f, .78f); break;
                case TYPE_GRID:
                    rr(c, w, h, .18f, .18f, .45f, .45f, .04f, .04f); rr(c, w, h, .55f, .18f, .82f, .45f, .04f, .04f);
                    rr(c, w, h, .18f, .55f, .45f, .82f, .04f, .04f); rr(c, w, h, .55f, .55f, .82f, .82f, .04f, .04f); break;
                case TYPE_LIST: ln(c, w, h, .20f, .30f, .80f, .30f); ln(c, w, h, .20f, .50f, .80f, .50f); ln(c, w, h, .20f, .70f, .80f, .70f); break;
                case TYPE_TAG: poly(c, w, h, true, false, .20f, .24f, .54f, .24f, .82f, .52f, .52f, .82f, .20f, .50f); dot(c, w, h, m, .34f, .38f, .06f, true); break;
                case TYPE_SHIELD: {
                    Path s = new Path(); s.moveTo(w * .50f, h * .18f); s.lineTo(w * .80f, h * .28f);
                    s.quadTo(w * .80f, h * .64f, w * .50f, h * .84f); s.quadTo(w * .20f, h * .64f, w * .20f, h * .28f); s.close(); c.drawPath(s, sp); break;
                }
                case TYPE_SHARE:
                    dot(c, w, h, m, .72f, .28f, .07f, false); dot(c, w, h, m, .28f, .50f, .07f, false); dot(c, w, h, m, .72f, .72f, .07f, false);
                    ln(c, w, h, .34f, .46f, .66f, .32f); ln(c, w, h, .34f, .54f, .66f, .68f); break;
                case TYPE_ARROW_BACK: ln(c, w, h, .22f, .50f, .78f, .50f); poly(c, w, h, false, false, .46f, .26f, .22f, .50f, .46f, .74f); break;
                case TYPE_FILTER: ln(c, w, h, .16f, .28f, .84f, .28f); ln(c, w, h, .28f, .50f, .72f, .50f); ln(c, w, h, .40f, .72f, .60f, .72f); break;
                case TYPE_CLOUD: {
                    Path cl = new Path(); cl.moveTo(w * .28f, h * .72f); cl.lineTo(w * .74f, h * .72f);
                    cl.cubicTo(w * .86f, h * .72f, w * .88f, h * .52f, w * .75f, h * .48f);
                    cl.cubicTo(w * .74f, h * .30f, w * .52f, h * .24f, w * .40f, h * .36f);
                    cl.cubicTo(w * .22f, h * .36f, w * .14f, h * .72f, w * .28f, h * .72f); cl.close(); c.drawPath(cl, sp); break;
                }
                case TYPE_STORAGE:
                    rr(c, w, h, .18f, .22f, .82f, .46f, .08f, .08f); rr(c, w, h, .18f, .54f, .82f, .78f, .08f, .08f);
                    dot(c, w, h, m, .31f, .34f, .045f, true); dot(c, w, h, m, .31f, .66f, .045f, true); break;
                case TYPE_QUEUE: ln(c, w, h, .18f, .30f, .82f, .30f); ln(c, w, h, .18f, .50f, .60f, .50f); ln(c, w, h, .18f, .70f, .60f, .70f); poly(c, w, h, true, true, .68f, .48f, .86f, .60f, .68f, .72f); break;
                case TYPE_CHEVRON_FIRST: ln(c, w, h, .28f, .26f, .28f, .74f); poly(c, w, h, false, false, .72f, .26f, .46f, .50f, .72f, .74f); break;
                case TYPE_CHEVRON_LAST: poly(c, w, h, false, false, .28f, .26f, .54f, .50f, .28f, .74f); ln(c, w, h, .72f, .26f, .72f, .74f); break;
                case TYPE_PLAY: poly(c, w, h, true, true, .30f, .22f, .78f, .50f, .30f, .78f); break;
            }
            c.restore();
        }
        @Override public void setAlpha(int a) { sp.setAlpha(a); fp.setAlpha(a); }
        @Override public void setColorFilter(ColorFilter cf) { sp.setColorFilter(cf); fp.setColorFilter(cf); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    public static final class Theme {
        public final boolean isDark;
        public final int bg, surface, surfaceContainer, headerCardBg, card, cardActive, cardBorder, cardBorderActive,
                primary, primaryContainer, onPrimary, onPrimaryContainer, textPrimary, textSecondary, textTertiary, outline,
                searchInputBg, disableAllText, disableAllBg, enableAllText, enableAllBg;

        private static final Theme DARK_FALLBACK = new Theme(true, 0xFF07090A, 0xFF0C0F10, 0xFF161B1D, 0xFF1A2123,
                0xFF111517, 0xFF174E47, 0xFF273033, 0xFF5AE3CF, 0xFF5AE3CF, 0xFF19524B, 0xFF00241F, 0xFFB8FFF3,
                0xFFF2F5F4, 0xFFA7B3B0, 0xFF83908D, 0xFF2B3538, 0xFF14191B, 0xFFA7B3B0, 0xFF1C2325, 0xFFB8FFF3, 0xFF19524B);
        private static final Theme LIGHT_FALLBACK = new Theme(false, 0xFFF2F5F4, 0xFFF8FAFA, 0xFFFFFFFF, 0xFFEDF4F2,
                0xFFEEF3F2, 0xFFC7EFE7, 0xFFCFE0DC, 0xFF006A60, 0xFF006A60, 0xFFB8EBE1, 0xFFFFFFFF, 0xFF00332D,
                0xFF141918, 0xFF43514E, 0xFF5D6B68, 0xFFD2DFDC, 0xFFEAF0EE, 0xFF43514E, 0xFFE6ECEA, 0xFF00332D, 0xFFB8EBE1);

        public Theme(boolean isDark, int bg, int surface, int surfaceContainer, int headerCardBg, int card, int cardActive,
                     int cardBorder, int cardBorderActive, int primary, int primaryContainer, int onPrimary, int onPrimaryContainer,
                     int textPrimary, int textSecondary, int textTertiary, int outline, int searchInputBg,
                     int disableAllText, int disableAllBg, int enableAllText, int enableAllBg) {
            this.isDark = isDark; this.bg = bg; this.surface = surface; this.surfaceContainer = surfaceContainer;
            this.headerCardBg = headerCardBg; this.card = card; this.cardActive = cardActive; this.cardBorder = cardBorder;
            this.cardBorderActive = cardBorderActive; this.primary = primary; this.primaryContainer = primaryContainer;
            this.onPrimary = onPrimary; this.onPrimaryContainer = onPrimaryContainer; this.textPrimary = textPrimary;
            this.textSecondary = textSecondary; this.textTertiary = textTertiary; this.outline = outline;
            this.searchInputBg = searchInputBg; this.disableAllText = disableAllText; this.disableAllBg = disableAllBg;
            this.enableAllText = enableAllText; this.enableAllBg = enableAllBg;
        }

        public static Theme get(Context context) {
            boolean dark = isDarkTheme(context);
            if (context != null && isPhotosM3ThemeEnabled(context)) {
                Map<PhotosPalette.PaletteRole, Integer> m = PhotosPalette.resolveFromContext(context);
                if (m != null) return new Theme(dark, m.get(PhotosPalette.PaletteRole.BACKGROUND), m.get(PhotosPalette.PaletteRole.SURFACE),
                        m.get(PhotosPalette.PaletteRole.SURFACE_CONTAINER), m.get(PhotosPalette.PaletteRole.HEADER_CARD),
                        m.get(PhotosPalette.PaletteRole.CARD), m.get(PhotosPalette.PaletteRole.CARD_ACTIVE),
                        m.get(PhotosPalette.PaletteRole.CARD_BORDER), m.get(PhotosPalette.PaletteRole.CARD_BORDER_ACTIVE),
                        m.get(PhotosPalette.PaletteRole.PRIMARY), m.get(PhotosPalette.PaletteRole.PRIMARY_CONTAINER),
                        m.get(PhotosPalette.PaletteRole.ON_PRIMARY), m.get(PhotosPalette.PaletteRole.ON_PRIMARY_CONTAINER),
                        m.get(PhotosPalette.PaletteRole.TEXT_PRIMARY), m.get(PhotosPalette.PaletteRole.TEXT_SECONDARY),
                        m.get(PhotosPalette.PaletteRole.TEXT_TERTIARY), m.get(PhotosPalette.PaletteRole.OUTLINE),
                        m.get(PhotosPalette.PaletteRole.SEARCH_INPUT), m.get(PhotosPalette.PaletteRole.DISABLE_ALL_TEXT),
                        m.get(PhotosPalette.PaletteRole.DISABLE_ALL_BACKGROUND), m.get(PhotosPalette.PaletteRole.ENABLE_ALL_TEXT),
                        m.get(PhotosPalette.PaletteRole.ENABLE_ALL_BACKGROUND));
            }
            return dark ? DARK_FALLBACK : LIGHT_FALLBACK;
        }
    }

    public static boolean isPhotosM3ThemeEnabled(Context c) {
        if (c == null) return true;
        try { return c.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE).getBoolean(KEY_PHOTOS_M3_THEME, true); } catch (Throwable ignored) { return true; }
    }

    public static void setPhotosM3ThemeEnabled(Context c, boolean en) {
        if (c != null) try { c.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_PHOTOS_M3_THEME, en).apply(); } catch (Throwable ignored) {}
    }

    public static boolean isDarkTheme(Context c) {
        if (c != null) try {
            int m = c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (m == Configuration.UI_MODE_NIGHT_YES) return true;
            if (m == Configuration.UI_MODE_NIGHT_NO) return false;
        } catch (Throwable ignored) {}
        return Utils.isDarkModeEnabled();
    }
}
