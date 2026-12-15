package app.pcx.rev;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Locale;

/**
 * The rating row of the product page, made to look like the app's own: the app's star drawables (half steps) in its amber, the average and
 * "207 reviews" in the neighbouring price/caption text's typeface, size and colours (copied at runtime, so dark and light match), and the app's
 * own chevron. It is put under the product title (title and row share a wrapper that takes over the title's place in the summary card), so it
 * sits right above the price. A cached result shows with the first layout (no jump); a late one expands and fades in over 200 ms. Tapping opens
 * the reviews sheet.
 */
final class RevRow extends LinearLayout {
    private static final ArrayList<WeakReference<RevRow>> ROWS = new ArrayList<>();

    private final TextView title, unit;
    private final ViewGroup.MarginLayoutParams wrapLp;
    private final int baseBottom, trim;
    private final ImageView[] stars = new ImageView[5];
    private final TextView avgTv, countTv;
    private final ImageView chevron;
    private ValueAnimator anim;
    private String code;
    private double avg;
    private int n;
    private RevResult res;

    /** Called from the summary view holder's constructor: wraps the title and appends a hidden row below it. */
    static void attach(View itemView) {
        try {
            Context c = itemView.getContext();
            int tid = c.getResources().getIdentifier("product_title", "id", c.getPackageName());
            int uid = c.getResources().getIdentifier("product_unit", "id", c.getPackageName());
            View title = tid == 0 ? null : itemView.findViewById(tid);
            if (title == null || !(title.getParent() instanceof ViewGroup)) return;
            ViewGroup parent = (ViewGroup) title.getParent();
            if (parent.findViewWithTag("pcx_rev_row") != null) return;
            int idx = parent.indexOfChild(title);
            ViewGroup.LayoutParams lp = title.getLayoutParams();
            if (!(lp instanceof ViewGroup.MarginLayoutParams)) return;
            View unit = uid == 0 ? null : itemView.findViewById(uid);
            parent.removeViewAt(idx);
            LinearLayout wrap = new LinearLayout(c);
            wrap.setOrientation(VERTICAL);
            wrap.setClipChildren(false);
            wrap.setClipToPadding(false);
            wrap.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            RevRow row = new RevRow(c, title instanceof TextView ? (TextView) title : null, unit instanceof TextView ? (TextView) unit : null, (ViewGroup.MarginLayoutParams) lp);
            wrap.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            // the wrapper takes the title's place and constraints; the title keeps its side padding, so the row gets the same
            parent.addView(wrap, idx, lp);
            synchronized (ROWS) {
                ROWS.add(new WeakReference<>(row));
            }
        } catch (Throwable t) {
            android.util.Log.w("PCXREV", "row attach", t);
        }
    }

    /** Re-reads the current product's result in every row (main thread). */
    static void syncAll() {
        ArrayList<RevRow> rows = new ArrayList<>();
        synchronized (ROWS) {
            for (int i = ROWS.size() - 1; i >= 0; i--) {
                RevRow r = ROWS.get(i).get();
                if (r == null) ROWS.remove(i); else rows.add(r);
            }
        }
        for (RevRow r : rows) if (r.isAttachedToWindow()) r.sync();
    }

    private RevRow(Context c, TextView title, TextView unit, ViewGroup.MarginLayoutParams wrapLp) {
        super(c);
        this.title = title;
        this.unit = unit;
        this.wrapLp = wrapLp;
        baseBottom = wrapLp.bottomMargin;
        trim = RevViews.dp(c, 8);
        setTag("pcx_rev_row");
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setPadding(RevViews.dp(c, 16), RevViews.dp(c, 6), RevViews.dp(c, 12), RevViews.dp(c, 8));
        setVisibility(GONE);
        setClickable(true);
        setFocusable(true);
        TypedValue tv = new TypedValue();
        if (c.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true)) setBackgroundResource(tv.resourceId);
        int sz = RevViews.dp(c, 16);
        for (int i = 0; i < 5; i++) {
            stars[i] = new ImageView(c);
            stars[i].setScaleType(ImageView.ScaleType.FIT_CENTER);
            stars[i].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(stars[i], new LayoutParams(sz, sz));
        }
        avgTv = new TextView(c);
        avgTv.setIncludeFontPadding(false);
        addView(avgTv, lp(8, 0));
        countTv = new TextView(c);
        countTv.setIncludeFontPadding(false);
        addView(countTv, lp(6, 0));
        chevron = new ImageView(c);
        chevron.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        int cid = c.getResources().getIdentifier("ic_chevron_right", "drawable", c.getPackageName());
        if (cid != 0) chevron.setImageResource(cid);
        addView(chevron, lp(2, 0));
        setOnClickListener(new OnClickListener() {
            @Override public void onClick(View v) {
                Activity act = RevViews.activity(getContext());
                if (act != null && res != null) RevSheet.open(act, res, avg, n);
            }
        });
    }

    private LayoutParams lp(int startDp, int endDp) {
        LayoutParams p = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(RevViews.dp(getContext(), startDp), 0, RevViews.dp(getContext(), endDp), 0);
        return p;
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        sync();
    }

    private void sync() {
        RevResult r = PcxRev.rowResult(this);
        if (r == null) {
            hide();
            return;
        }
        double[] cmb = PcxRev.combined(r);
        boolean same = getVisibility() == VISIBLE && r.code.equals(code) && cmb[0] == avg && (int) cmb[1] == n;
        code = r.code;
        res = r;
        avg = cmb[0];
        n = (int) cmb[1];
        if (same) return;
        bind();
        if (getVisibility() != VISIBLE) reveal();
    }

    /** Stars in half steps, text in the neighbours' typeface, size and colours. */
    private void bind() {
        Context c = getContext();
        RevViews.Theme t = RevViews.theme(c);
        int muted = unit != null ? unit.getCurrentTextColor() : t.sec;
        int primary = title != null ? title.getCurrentTextColor() : t.text;
        Typeface tf = unit != null ? unit.getTypeface() : Typeface.DEFAULT;
        float px = unit != null ? unit.getTextSize() : RevViews.dp(c, 14);
        double half = Math.round(avg * 2) / 2.0;
        for (int i = 0; i < 5; i++) {
            double f = half - i;
            String name = f >= 1 ? "ic_star_filled" : f >= 0.5 ? "ic_star_half" : "ic_star_outline";
            int id = c.getResources().getIdentifier(name, "drawable", c.getPackageName());
            if (id != 0) stars[i].setImageResource(id);
            stars[i].setColorFilter(t.nativeStar, PorterDuff.Mode.SRC_IN);
        }
        avgTv.setText(String.format(Locale.CANADA, "%.1f", avg));
        avgTv.setTypeface(tf);
        avgTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
        avgTv.setTextColor(primary);
        countTv.setText("· " + RevViews.count(n));
        countTv.setTypeface(tf);
        countTv.setTextSize(TypedValue.COMPLEX_UNIT_PX, px);
        countTv.setTextColor(muted);
        chevron.setColorFilter(muted, PorterDuff.Mode.SRC_IN);
        setContentDescription(String.format(Locale.CANADA, "Rating %.1f out of 5 stars, %s. Opens the reviews.", avg, RevViews.count(n)));
    }

    private void hide() {
        if (anim != null) anim.cancel();
        if (getVisibility() == GONE) return;
        setVisibility(GONE);
        setAlpha(1f);
        ViewGroup.LayoutParams p = getLayoutParams();
        p.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        wrapLp.bottomMargin = baseBottom;
        code = null;
        res = null;
        requestLayout();
    }

    /** Visible at once when the page is not on screen yet (cache hit at bind: no layout jump); else it grows and fades in over 200 ms. */
    private void reveal() {
        final ViewGroup.LayoutParams p = getLayoutParams();
        View host = (View) getParent();
        if (!isLaidOutBefore(host)) {
            wrapLp.bottomMargin = baseBottom - trim;
            setAlpha(1f);
            setVisibility(VISIBLE);
            return;
        }
        measure(MeasureSpec.makeMeasureSpec(Math.max(host.getWidth(), 1), MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        final int h = getMeasuredHeight();
        p.height = 0;
        setAlpha(0f);
        setVisibility(VISIBLE);
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(200);
        anim.setInterpolator(new DecelerateInterpolator(1.6f));
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                float f = (Float) a.getAnimatedValue();
                p.height = Math.round(h * f);
                wrapLp.bottomMargin = baseBottom - Math.round(trim * f);
                setAlpha(f);
                requestLayout();
            }
        });
        anim.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator a) {
                if (getVisibility() != VISIBLE) return;
                p.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                wrapLp.bottomMargin = baseBottom - trim;
                setAlpha(1f);
                requestLayout();
            }
        });
        anim.start();
    }

    private static boolean isLaidOutBefore(View host) {
        return host != null && host.isLaidOut() && host.getWidth() > 0 && host.getVisibility() == VISIBLE;
    }
}
