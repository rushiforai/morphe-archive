package app.pcx.ext;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * "Mod settings": a full-screen settings page built from plain Views (declared in the manifest by the Mod settings patch, opened from the
 * hamburger drawer). Colours follow the app's own palette and its day / night state (PcxDarkTheme.night(), which already honours the in-app
 * Auto / Light / Dark choice), the type is the app's Poppins from assets. Every switch writes PcxPrefs at once; rows whose effect needs a
 * fresh page load say "Applies after restart" and the Restart app button at the bottom restarts the process.
 */
public final class PcxSettingsActivity extends Activity {
    private boolean night;
    private int bg, surface, text, subtext, divider, accent, onAccent, track;
    private Typeface regular, medium, semi;
    private float dp;
    private boolean restartPending;
    private TextView restartCaption;
    private TextView restartButton;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dp = getResources().getDisplayMetrics().density;
        night = PcxDarkTheme.night();
        bg = night ? 0xFF121212 : 0xFFFAFAFA;
        surface = night ? 0xFF1C1C1C : 0xFFFFFFFF;
        text = night ? 0xFFE6E6E6 : 0xFF1E1E1E;
        subtext = night ? 0xFFB8B8B8 : 0xFF666B73;
        divider = night ? 0xFF2E2E2E : 0xFFE3E3E3;
        accent = night ? 0xFF3DA4A1 : 0xFF00817F;
        onAccent = night ? 0xFF00201F : 0xFFFFFFFF;
        track = night ? 0xFF8A8A8A : 0xFF8E9399;
        try {
            regular = Typeface.createFromAsset(getAssets(), "fonts/poppins_regular.ttf");
            medium = Typeface.createFromAsset(getAssets(), "fonts/poppins_medium.ttf");
            semi = Typeface.createFromAsset(getAssets(), "fonts/poppins_semi_bold.ttf");
        } catch (Throwable t) {
            regular = medium = semi = Typeface.DEFAULT;
        }
        getWindow().setBackgroundDrawable(new ColorDrawable(bg));
        setBars();

        final LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);

        final FrameLayout bar = new FrameLayout(this);
        bar.setBackgroundColor(surface);
        FrameLayout toolbar = new FrameLayout(this);
        toolbar.addView(backButton(), new FrameLayout.LayoutParams(px(56), px(56), Gravity.START | Gravity.CENTER_VERTICAL));
        TextView title = label("Mod settings", semi, 18, text);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.CENTER_VERTICAL);
        tp.leftMargin = px(60);
        toolbar.addView(title, tp);
        bar.addView(toolbar, new FrameLayout.LayoutParams(-1, px(56)));
        root.addView(bar, new LinearLayout.LayoutParams(-1, -2));
        root.addView(spacer(divider, 1), new LinearLayout.LayoutParams(-1, Math.max(1, px(1))));

        ScrollView scroll = new ScrollView(this);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setVerticalScrollBarEnabled(false);
        final LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(px(16), px(4), px(16), px(24));
        scroll.addView(col, new ScrollView.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        section(col, "Appearance");
        LinearLayout a = card(col);
        themeRow(a);
        divide(a);
        toggle(a, PcxPrefs.DARK_IMAGES, "Dark product photos", "Photos blend into the dark theme.", null, false);
        section(col, "Shopping");
        LinearLayout s = card(col);
        toggle(s, PcxPrefs.SPONSORED, "Hide sponsored listings", "Remove ads and sponsored products.", "Applies after restart", true);
        divide(s);
        toggle(s, PcxPrefs.CLEAN_HOME, "Clean home page", "Home: the header and My Shop only.", "Applies after restart", true);
        divide(s);
        toggle(s, PcxPrefs.KEEP_SCROLL, "Keep scroll position", "Return to your place after Back.", null, false);
        divide(s);
        toggle(s, PcxPrefs.REMEMBER_TIP, "Remember last tip", "Preselect the tip you saved last.", null, false);
        section(col, "Product page");
        LinearLayout p = card(col);
        toggle(p, PcxPrefs.RELATED, "Show Related Items", "Similar products under a product.", null, false);
        divide(p);
        toggle(p, PcxPrefs.BESTSELLERS, "Show Bestsellers", "Popular products under a product.", null, false);
        divide(p);
        toggle(p, PcxPrefs.RECENT, "Show Recently Viewed", "Products you looked at before.", null, false);
        divide(p);
        toggle(p, PcxPrefs.DISCLAIMERS, "Hide disclaimers", "Disclaimer row and price notice.", null, false);
        divide(p);
        toggle(p, PcxPrefs.REVIEWS, "Outside reviews", "Extra stars and reviews for products.", null, false);
        divide(p);
        toggle(p, PcxPrefs.ZERO_TAG, "Zero Sugar title tag", "Mark zero sugar drinks and sweets in titles.", null, false);
        section(col, "Navigation");
        LinearLayout n = card(col);
        toggle(n, PcxPrefs.TAB_BROWSE, "Show Browse tab", "Bottom bar tab. Links still work.", null, false);
        divide(n);
        toggle(n, PcxPrefs.TAB_DEALS, "Show Deals tab", "Bottom bar tab. Links still work.", null, false);
        section(col, "Privacy");
        LinearLayout v = card(col);
        toggle(v, PcxPrefs.TRACKERS, "Block trackers", "Stop analytics, ad and survey SDKs.", "Applies after restart", true);

        restartCaption = label("Some changes apply after the app restarts.", regular, 12.5f, subtext);
        restartCaption.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = px(24);
        col.addView(restartCaption, cp);
        restartButton = label("Restart app", semi, 14.5f, accent);
        restartButton.setGravity(Gravity.CENTER);
        restartButton.setClickable(true);
        restartButton.setFocusable(true);
        restartButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) { restart(); }
        });
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, px(48));
        rp.topMargin = px(10);
        col.addView(restartButton, rp);
        styleRestart();

        setContentView(root);
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View view, WindowInsets in) {
                bar.setPadding(0, in.getSystemWindowInsetTop(), 0, 0);
                col.setPadding(px(16) + in.getSystemWindowInsetLeft(), px(4), px(16) + in.getSystemWindowInsetRight(), px(24) + in.getSystemWindowInsetBottom());
                return in;
            }
        });
        root.requestApplyInsets();
    }

    // ---- window --------------------------------------------------------------------------------------------------------------

    private void setBars() {
        try {
            getWindow().setStatusBarColor(surface);
            getWindow().setNavigationBarColor(bg);
            int f = getWindow().getDecorView().getSystemUiVisibility();
            if (night) f &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | 0x10 /* LIGHT_NAVIGATION_BAR */);
            else f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | 0x10;
            getWindow().getDecorView().setSystemUiVisibility(f);
        } catch (Throwable ignored) {
        }
    }

    // ---- building blocks -----------------------------------------------------------------------------------------------------

    private int px(float v) { return Math.round(v * dp); }

    private TextView label(String s, Typeface f, float sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTypeface(f);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        return t;
    }

    private View spacer(int color, int h) {
        View v = new View(this);
        v.setBackgroundColor(color);
        return v;
    }

    private void section(LinearLayout col, String name) {
        TextView t = label(name, semi, 13, accent);
        t.setPadding(px(8), 0, 0, px(8));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(24);
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        col.addView(t, lp);
    }

    private LinearLayout card(LinearLayout col) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g = new GradientDrawable();
        g.setColor(surface);
        g.setCornerRadius(px(14));
        g.setStroke(Math.max(1, px(1)), divider);
        c.setBackground(g);
        c.setClipToOutline(true);
        col.addView(c, new LinearLayout.LayoutParams(-1, -2));
        return c;
    }

    private void divide(LinearLayout card) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, px(1)));
        lp.leftMargin = px(16);
        card.addView(spacer(divider, 1), lp);
    }

    private Drawable ripple(Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(night ? 0x33FFFFFF : 0x1F000000), content, new ColorDrawable(Color.WHITE));
    }

    private View backButton() {
        ImageButton b = new ImageButton(this);
        b.setImageDrawable(new ArrowDrawable(text, dp));
        b.setBackground(ripple(null));
        b.setContentDescription("Navigate up");
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        return b;
    }

    /** One switch row: title, one-line description, optional "Applies after restart", the switch on the right. */
    private void toggle(LinearLayout card, final String key, final String title, String desc, String note, final boolean restart) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(px(16), px(12), px(16), px(12));
        row.setMinimumHeight(px(68));
        row.setBackground(ripple(null));
        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.addView(label(title, medium, 15, text));
        TextView d = label(desc, regular, 12.5f, subtext);
        d.setLineSpacing(0, 1.1f);
        LinearLayout.LayoutParams dp1 = new LinearLayout.LayoutParams(-2, -2);
        dp1.topMargin = px(3);
        tx.addView(d, dp1);
        if (note != null) {
            TextView r = label(note, medium, 11.5f, restart ? accent : subtext);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-2, -2);
            rp.topMargin = px(4);
            tx.addView(r, rp);
        }
        row.addView(tx, new LinearLayout.LayoutParams(0, -2, 1f));
        final SwitchView sw = new SwitchView(this, PcxPrefs.get(key));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(px(52), px(32));
        sp.leftMargin = px(16);
        row.addView(sw, sp);
        final String full = title + ". " + desc;
        row.setClickable(true);
        row.setFocusable(true);
        row.setContentDescription(full);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(sw.on);
            }
        });
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                boolean now = !sw.on;
                sw.set(now, true);
                PcxPrefs.set(key, now);
                v.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);
                if (restart) { restartPending = true; styleRestart(); }
            }
        });
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    /** Theme row: title, description, a three-way Auto / Light / Dark control (the same choice as the toolbar button). */
    private void themeRow(LinearLayout card) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(px(16), px(14), px(16), px(16));
        row.addView(label("Theme", medium, 15, text));
        TextView d = label("Follow the phone, or always light or dark.", regular, 12.5f, subtext);
        LinearLayout.LayoutParams dp1 = new LinearLayout.LayoutParams(-2, -2);
        dp1.topMargin = px(3);
        row.addView(d, dp1);
        final String[] names = {"Auto", "Light", "Dark"};
        final TextView[] seg = new TextView[3];
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable gb = new GradientDrawable();
        gb.setColor(night ? 0xFF242424 : 0xFFEFEFEF);
        gb.setCornerRadius(px(20));
        group.setBackground(gb);
        group.setPadding(px(3), px(3), px(3), px(3));
        for (int i = 0; i < 3; i++) {
            final int mode = i;
            TextView t = label(names[i], medium, 13.5f, text);
            t.setGravity(Gravity.CENTER);
            t.setClickable(true);
            t.setFocusable(true);
            t.setContentDescription("Theme " + names[i]);
            t.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (PcxDarkTheme.mode() == mode) return;
                    PcxDarkTheme.setMode(PcxSettingsActivity.this, mode);
                    recreate();
                }
            });
            seg[i] = t;
            group.addView(t, new LinearLayout.LayoutParams(0, px(38), 1f));
        }
        for (int i = 0; i < 3; i++) {
            boolean sel = PcxDarkTheme.mode() == i;
            GradientDrawable sbg = new GradientDrawable();
            sbg.setCornerRadius(px(17));
            sbg.setColor(sel ? accent : Color.TRANSPARENT);
            seg[i].setBackground(sel ? sbg : ripple(sbg));
            seg[i].setTextColor(sel ? onAccent : text);
            seg[i].setSelected(sel);
        }
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, px(44));
        gp.topMargin = px(12);
        row.addView(group, gp);
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private void styleRestart() {
        GradientDrawable g = new GradientDrawable();
        g.setCornerRadius(px(24));
        if (restartPending) {
            g.setColor(accent);
            restartButton.setTextColor(onAccent);
            restartCaption.setText("Restart the app to apply your changes.");
        } else {
            g.setColor(Color.TRANSPARENT);
            g.setStroke(Math.max(1, px(1.5f)), accent);
            restartButton.setTextColor(accent);
        }
        restartButton.setBackground(ripple(g));
    }

    private void restart() {
        try {
            startActivity(new Intent(this, PcxSettingsRestart.class).putExtra("pid", Process.myPid()));
        } catch (Throwable ignored) {
        }
    }

    // ---- custom views ----------------------------------------------------------------------------------------------------------

    /** Back arrow, drawn by hand so it needs no resource. */
    private static final class ArrowDrawable extends Drawable {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float dp;
        ArrowDrawable(int color, float dp) {
            this.dp = dp;
            p.setColor(color);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2f * dp);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
        }
        @Override public void draw(Canvas c) {
            float cx = getBounds().exactCenterX(), cy = getBounds().exactCenterY(), s = 8f * dp;
            c.drawLine(cx - s + 1f * dp, cy, cx + s, cy, p);
            c.drawLine(cx - s + 1f * dp, cy, cx - 1f * dp, cy - s + 1f * dp, p);
            c.drawLine(cx - s + 1f * dp, cy, cx - 1f * dp, cy + s - 1f * dp, p);
        }
        @Override public void setAlpha(int a) { p.setAlpha(a); }
        @Override public void setColorFilter(android.graphics.ColorFilter f) { p.setColorFilter(f); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        @Override public int getIntrinsicWidth() { return (int) (24 * dp); }
        @Override public int getIntrinsicHeight() { return (int) (24 * dp); }
    }

    /** Material-style switch: 52 x 32 dp track, thumb grows from 16 to 24 dp, slides and fades colour in 160 ms. */
    private final class SwitchView extends View {
        boolean on;
        private float t;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private ValueAnimator anim;

        SwitchView(Context c, boolean value) {
            super(c);
            on = value;
            t = value ? 1f : 0f;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void set(boolean value, boolean animate) {
            on = value;
            if (anim != null) anim.cancel();
            if (!animate) { t = value ? 1f : 0f; invalidate(); return; }
            anim = ValueAnimator.ofFloat(t, value ? 1f : 0f);
            anim.setDuration(160);
            anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) { t = (Float) a.getAnimatedValue(); invalidate(); }
            });
            anim.start();
        }

        private int mix(int a, int b, float f) {
            return Color.argb(
                (int) (Color.alpha(a) + (Color.alpha(b) - Color.alpha(a)) * f), (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * f),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * f), (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
        }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), r = h / 2f, stroke = 2f * dp;
            // track: outline only when off, filled when on
            p.setStyle(Paint.Style.FILL);
            p.setColor(mix(night ? 0xFF242424 : 0xFFEFEFEF, accent, t));
            c.drawRoundRect(0, 0, w, h, r, r, p);
            if (t < 1f) {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(stroke);
                p.setColor(mix(track, accent, t));
                c.drawRoundRect(stroke / 2, stroke / 2, w - stroke / 2, h - stroke / 2, r - stroke / 2, r - stroke / 2, p);
            }
            float rad = (8f + 4f * t) * dp;
            float x = r + (w - h) * t;
            p.setStyle(Paint.Style.FILL);
            p.setColor(mix(track, onAccent, t));
            c.drawCircle(x, r, rad, p);
        }
    }
}
