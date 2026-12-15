package app.pcx.rev;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

/**
 * The reviews bottom sheet: rounded top corners, drag handle, drag-down (or scrim tap / back) to dismiss with a smooth slide, header with
 * the big average, star histogram whose rows filter the list, filter chips and review cards with their full text. The cards are added in batches as the list is scrolled towards its end (no button). No source is named anywhere: one merged
 * histogram and one review list. The header shows the numbers of the row that opened it; sources that only brought average and count load their
 * histogram and reviews when the sheet opens.
 * Built from plain Android views, in the app's night or light colours.
 */
final class RevSheet {
    private static RevSheet current;

    private final Activity act;
    private final RevResult r;
    private final double hAvg;
    private final int hCount;
    private final RevViews.Theme t;
    private final Dialog dialog;
    private final FrameLayout host;
    private final View scrim;
    private final Frame sheet;
    private final ScrollView scroll;
    private final LinearLayout content;
    private final LinearLayout cards;
    private final TextView[] chips = new TextView[6];
    private final LinearLayout[] rows = new LinearLayout[6];
    private int selected;
    /** Reviews of the selected filter, and how many of them have a card so far (cards are added BATCH at a time near the end of the list). */
    private final ArrayList<RevResult.Review> list = new ArrayList<>();
    private int added;
    private static final int BATCH = 20;
    /** The reviews in list (by identity), so a page that arrives later adds only the new ones; a page is being fetched / the last fetch failed. */
    private final java.util.Set<RevResult.Review> listed = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<RevResult.Review, Boolean>());
    private boolean paging, pageFailed;
    private float progress;
    private ValueAnimator anim;
    private boolean closing;
    private int inset;
    /** The content shows the spinner (histogram and reviews not in yet). */
    private boolean spinner;

    static void open(Activity act, RevResult r, double avg, int count) {
        dismissNow();
        try {
            current = new RevSheet(act, r, avg, count);
            current.show();
        } catch (Throwable t) {
            current = null;
        }
    }

    /** Closes any open sheet at once (the page it belonged to is going away). */
    static void dismissNow() {
        RevSheet s = current;
        current = null;
        if (s != null) {
            try {
                if (s.anim != null) s.anim.cancel();
                s.dialog.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    private int dp(float v) {
        return RevViews.dp(act, v);
    }

    private RevSheet(Activity act, RevResult r, double avg, int count) {
        this.act = act;
        this.r = r;
        // the header shows the same combined rating and count as the product page row (the bars and the list below hold the outside ratings)
        hAvg = avg;
        hCount = count;
        this.t = RevViews.theme(act);
        final RevSheet self = this;
        dialog = new Dialog(act, android.R.style.Theme_Translucent_NoTitleBar) {
            @Override public void onBackPressed() {
                self.close(0);
            }
        };
        host = new FrameLayout(act);
        scrim = new View(act);
        scrim.setBackgroundColor(Color.BLACK);
        scrim.setAlpha(0f);
        scrim.setOnClickListener(v -> close(0));
        host.addView(scrim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        sheet = new Frame(act);
        float top = dp(22);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(t.bg);
        bg.setCornerRadii(new float[] {top, top, top, top, 0, 0, 0, 0});
        sheet.setBackground(bg);
        sheet.setElevation(dp(16));
        sheet.setClickable(true);

        LinearLayout col = new LinearLayout(act);
        col.setOrientation(LinearLayout.VERTICAL);
        FrameLayout handleZone = new FrameLayout(act);
        View handle = new View(act);
        handle.setBackground(RevViews.round(t.night ? 0xFF5A5A5A : 0xFFC4C4C8, dp(3)));
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(dp(40), dp(5), Gravity.CENTER);
        handleZone.addView(handle, hp);
        col.addView(handleZone, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(28)));
        sheet.handleHeight = dp(28);

        scroll = new ScrollView(act);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setFillViewport(false);
        scroll.setOnScrollChangeListener((v, x, y, ox, oy) -> more());
        content = new LinearLayout(act);
        content.setOrientation(LinearLayout.VERTICAL);
        // after every layout of the list (new cards measured, sheet resized): look again whether the end is near, so a list too short to scroll fills up too
        content.addOnLayoutChangeListener((v, l, tp, rt, b, ol, ot, or, ob) -> scroll.post(this::more));
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        col.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sheet.scroll = scroll;
        sheet.owner = this;
        sheet.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(sheet, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        cards = new LinearLayout(act);
        cards.setOrientation(LinearLayout.VERTICAL);
        buildContent();

        host.setOnApplyWindowInsetsListener((v, ins) -> {
            int b = ins.getSystemWindowInsetBottom();
            if (b != inset) {
                inset = b;
                content.setPadding(dp(20), 0, dp(20), dp(28) + inset);
            }
            return ins;
        });
    }

    private void show() {
        dialog.setContentView(host);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setWindowAnimations(0);
            if (!t.night) w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        dialog.show();
        host.requestApplyInsets();
        sheet.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                sheet.getViewTreeObserver().removeOnPreDrawListener(this);
                setProgress(0f);
                animateTo(1f, 320, new DecelerateInterpolator(2.2f), null);
                animateBars();
                loadDetails();
                return true;
            }
        });
    }

    // ---- motion ----

    /** 0 = sheet fully below the screen, 1 = fully open. */
    void setProgress(float p) {
        progress = Math.max(0f, Math.min(1f, p));
        sheet.setTranslationY(sheet.getHeight() * (1f - progress));
        scrim.setAlpha(0.55f * progress);
    }

    private void animateTo(final float target, long ms, android.animation.TimeInterpolator ip, final Runnable end) {
        if (anim != null) anim.cancel();
        sheet.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        anim = ValueAnimator.ofFloat(progress, target);
        anim.setDuration(Math.max(100L, (long) (ms * Math.max(0.4f, Math.abs(target - progress)))));
        anim.setInterpolator(ip);
        anim.addUpdateListener(a -> setProgress((Float) a.getAnimatedValue()));
        anim.addListener(new AnimatorListenerAdapter() {
            private boolean canceled;
            @Override public void onAnimationCancel(Animator a) { canceled = true; }
            @Override public void onAnimationEnd(Animator a) {
                sheet.setLayerType(View.LAYER_TYPE_NONE, null);
                if (!canceled && end != null) end.run();
            }
        });
        anim.start();
    }

    /** Dismiss with a slide; velocity (px/s, downwards) shortens the animation. */
    void close(float velocity) {
        if (closing) return;
        closing = true;
        current = current == this ? null : current;
        long ms = velocity > 2500 ? 140 : 230;
        animateTo(0f, ms, new AccelerateInterpolator(1.6f), () -> {
            try {
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
        });
    }

    /** Called by the frame when a drag ends. */
    void release(boolean fling, float velocity) {
        if (fling || progress < 0.72f) close(velocity);
        else animateTo(1f, 260, new DecelerateInterpolator(2f), null);
    }

    float progress() {
        return progress;
    }

    // ---- content ----

    private TextView text(CharSequence s, float sp, int color, boolean bold) {
        TextView v = new TextView(act);
        v.setText(s);
        v.setTextSize(sp);
        v.setTextColor(color);
        v.setIncludeFontPadding(false);
        if (bold) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return v;
    }

    private LinearLayout.LayoutParams lp(int w, int h, int l, int tp, int rt, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(dp(l), dp(tp), dp(rt), dp(b));
        return p;
    }

    private void buildContent() {
        content.setPadding(dp(20), 0, dp(20), dp(28) + inset);
        final int wrap = ViewGroup.LayoutParams.WRAP_CONTENT, match = ViewGroup.LayoutParams.MATCH_PARENT;

        // header: big average, stars and count
        LinearLayout head = new LinearLayout(act);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView avg = text(String.format(Locale.CANADA, "%.1f", hAvg), 46, t.text, true);
        head.addView(avg, new LinearLayout.LayoutParams(wrap, wrap));
        LinearLayout side = new LinearLayout(act);
        side.setOrientation(LinearLayout.VERTICAL);
        side.addView(new RevViews.Stars(act, dp(20), dp(3), hAvg, t.star, t.starOff), new LinearLayout.LayoutParams(wrap, wrap));
        side.addView(text(RevViews.count(hCount), 13, t.sec, false), lp(wrap, wrap, 0, 6, 0, 0));
        head.addView(side, lp(wrap, wrap, 14, 2, 0, 0));
        content.addView(head, lp(match, wrap, 0, 4, 0, 0));
        spinner = r.needsDetail();
        if (spinner) {
            // average and count only so far: the histogram and the reviews are being read from the product page
            ProgressBar pb = new ProgressBar(act);
            pb.setIndeterminate(true);
            pb.setIndeterminateTintList(ColorStateList.valueOf(t.sec));
            content.addView(pb, lp(dp(28), dp(28), 0, 28, 0, 28));
            ((LinearLayout.LayoutParams) pb.getLayoutParams()).gravity = Gravity.CENTER_HORIZONTAL;
            return;
        }

        // histogram (rows filter the list)
        LinearLayout hist = new LinearLayout(act);
        hist.setOrientation(LinearLayout.VERTICAL);
        int max = 1;
        for (int s = 1; s <= 5; s++) max = Math.max(max, r.hist[s]);
        int total = 0;
        for (int s = 1; s <= 5; s++) total += r.hist[s];
        for (int s = 5; s >= 1; s--) {
            final int star = s;
            LinearLayout row = new LinearLayout(act);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(30));
            TextView lab = text(s + " ★", 13, t.sec, false);
            lab.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(lab, new LinearLayout.LayoutParams(dp(34), wrap));
            FrameLayout track = new FrameLayout(act);
            track.setBackground(RevViews.round(t.track, dp(4)));
            View fill = new View(act);
            fill.setBackground(RevViews.round(t.star, dp(4)));
            fill.setPivotX(0f);
            fill.setTag(total == 0 ? 0f : (float) r.hist[s] / total);
            fill.setScaleX(0f);
            track.addView(fill, new FrameLayout.LayoutParams(match, match));
            row.addView(track, lp(0, dp(8), 6, 0, 10, 0));
            ((LinearLayout.LayoutParams) track.getLayoutParams()).weight = 1f;
            row.addView(text(String.valueOf(r.hist[s]), 12, t.sec, false), new LinearLayout.LayoutParams(dp(40), wrap));
            ((TextView) row.getChildAt(2)).setGravity(Gravity.END);
            row.setContentDescription(s + " stars: " + r.hist[s] + " ratings. Tap to show only these.");
            row.setOnClickListener(v -> select(selected == star ? 0 : star));
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22808080), null, RevViews.round(0xFFFFFFFF, dp(8))));
            rows[s] = row;
            hist.addView(row, new LinearLayout.LayoutParams(match, wrap));
        }
        content.addView(hist, lp(match, wrap, 0, 18, 0, 0));

        // filter chips
        HorizontalScrollView hs = new HorizontalScrollView(act);
        hs.setHorizontalScrollBarEnabled(false);
        hs.setOverScrollMode(View.OVER_SCROLL_NEVER);
        LinearLayout chipRow = new LinearLayout(act);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int s = 0; s <= 5; s++) {
            final int sel = s == 0 ? 0 : 6 - s;
            TextView c = text(sel == 0 ? "All" : sel + "★", 14, t.text, true);
            c.setGravity(Gravity.CENTER);
            c.setPadding(dp(16), dp(8), dp(16), dp(8));
            c.setOnClickListener(v -> select(sel));
            chips[sel] = c;
            chipRow.addView(c, lp(wrap, wrap, 0, 0, 8, 0));
        }
        hs.addView(chipRow);
        content.addView(hs, lp(match, wrap, 0, 16, 0, 0));
        styleChips();
        styleRows();

        content.addView(cards, lp(match, wrap, 0, 14, 0, 0));
        renderCards();
    }

    /**
     * The sheet opened on the spinner: the product page's prefetch is still running (waited for) or never ran, so the per-star counts and review
     * texts are fetched now; the sheet is rebuilt when they are in (also when the prefetch finished between the build and this call).
     */
    private void loadDetails() {
        if (!spinner) return;
        final RevResult src = r;
        Thread th = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    PcxRev.details(src);
                    act.runOnUiThread(new Runnable() {
                        @Override public void run() {
                            if (current != RevSheet.this || closing) return;
                            content.removeAllViews();
                            buildContent();
                            animateBars();
                        }
                    });
                } catch (Throwable ignored) {
                }
            }
        }, "pcx-reviews-page");
        th.setDaemon(true);
        th.start();
    }

    /** Histogram bars grow in when the sheet opens (the rows exist only when the content was built without the spinner). */
    private void animateBars() {
        if (spinner) return;
        for (int s = 1; s <= 5; s++) {
            View track = ((ViewGroup) rows[s].getChildAt(1));
            final View fill = ((ViewGroup) track).getChildAt(0);
            final float to = (Float) fill.getTag();
            ValueAnimator a = ValueAnimator.ofFloat(0f, Math.max(to, to > 0 ? 0.02f : 0f));
            a.setStartDelay(120 + (5 - s) * 40);
            a.setDuration(420);
            a.setInterpolator(new DecelerateInterpolator(2f));
            a.addUpdateListener(x -> fill.setScaleX((Float) x.getAnimatedValue()));
            a.start();
        }
    }

    private void select(int s) {
        if (s == selected) return;
        selected = s;
        styleChips();
        styleRows();
        cards.animate().cancel();
        cards.setAlpha(0f);
        renderCards();
        cards.animate().alpha(1f).setDuration(180).start();
    }

    private void styleChips() {
        for (int s = 0; s <= 5; s++) {
            boolean on = s == selected;
            chips[s].setBackground(RevViews.round(on ? t.chipOn : t.chipOff, dp(20)));
            chips[s].setTextColor(on ? t.chipOnText : t.text);
        }
    }

    private void styleRows() {
        for (int s = 1; s <= 5; s++) rows[s].animate().alpha(selected == 0 || selected == s ? 1f : 0.38f).setDuration(160).start();
    }

    private void renderCards() {
        cards.removeAllViews();
        list.clear();
        listed.clear();
        added = 0;
        appendNew();
        if (list.isEmpty()) {
            TextView e = text("No " + selected + "★ reviews to show.", 14, t.sec, false);
            e.setPadding(dp(4), dp(12), dp(4), dp(12));
            e.setLineSpacing(0, 1.15f);
            cards.addView(e);
            return;
        }
        addBatch();
    }

    private void addBatch() {
        int end = Math.min(list.size(), added + BATCH);
        for (; added < end; added++) cards.addView(card(list.get(added)), lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 10));
    }

    /** Adds the reviews of the merged list that match the filter and are not in list yet (at its end). */
    private void appendNew() {
        ArrayList<RevResult.Review> all;
        synchronized (r) {
            all = new ArrayList<>(r.reviews);
        }
        for (RevResult.Review x : all) if ((selected == 0 || x.stars == selected) && listed.add(x)) list.add(x);
    }

    /**
     * Adds the next batch of cards when the end of what is shown is less than one and a half screens away (also when the list is too short to
     * scroll at all); when every review in hand has its card and a source has more, its next page is fetched first.
     */
    private void more() {
        if (closing || spinner || scroll.getChildCount() == 0) return;
        int left = scroll.getChildAt(0).getHeight() - (scroll.getScrollY() + scroll.getHeight());
        if (left > scroll.getHeight() * 3 / 2) return;
        if (added < list.size()) addBatch();
        else if (!paging && !pageFailed && r.hasMore()) fetchPage();
    }

    /** Fetches the next page of the paged sources in the background (a small spinner below the last card meanwhile), then lists what is new. */
    private void fetchPage() {
        paging = true;
        final ProgressBar pb = new ProgressBar(act);
        pb.setIndeterminate(true);
        pb.setIndeterminateTintList(ColorStateList.valueOf(t.sec));
        cards.addView(pb, lp(dp(24), dp(24), 0, 6, 0, 12));
        ((LinearLayout.LayoutParams) pb.getLayoutParams()).gravity = Gravity.CENTER_HORIZONTAL;
        Thread th = new Thread(new Runnable() {
            @Override public void run() {
                final boolean ok = PcxRev.morePages(r);
                act.runOnUiThread(new Runnable() {
                    @Override public void run() {
                        paging = false;
                        cards.removeView(pb);
                        if (current != RevSheet.this || closing) return;
                        if (!ok) {
                            pageFailed = true;
                            return;
                        }
                        boolean none = list.isEmpty();
                        appendNew();
                        if (none && !list.isEmpty()) cards.removeAllViews();   // the "No N★ reviews" line
                        scroll.post(RevSheet.this::more);
                    }
                });
            }
        }, "pcx-reviews-more");
        th.setDaemon(true);
        th.start();
    }

    private View card(RevResult.Review x) {
        final int wrap = ViewGroup.LayoutParams.WRAP_CONTENT, match = ViewGroup.LayoutParams.MATCH_PARENT;
        LinearLayout c = new LinearLayout(act);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(RevViews.round(t.card, dp(14)));
        c.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout top = new LinearLayout(act);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(new RevViews.Stars(act, dp(14), dp(2), x.stars, t.star, t.starOff), new LinearLayout.LayoutParams(wrap, wrap));
        View sp = new View(act);
        top.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));
        top.addView(text(RevViews.date(x.time), 12, t.sec, false), new LinearLayout.LayoutParams(wrap, wrap));
        c.addView(top, new LinearLayout.LayoutParams(match, wrap));
        if (!x.title.isEmpty()) {
            TextView ti = text(x.title, 15, t.text, true);
            ti.setLineSpacing(0, 1.1f);
            c.addView(ti, lp(match, wrap, 0, 10, 0, 0));
        }
        if (!x.text.isEmpty()) {
            TextView body = text(x.text, 14, t.text, false);
            body.setLineSpacing(0, 1.18f);
            c.addView(body, lp(match, wrap, 0, x.title.isEmpty() ? 10 : 6, 0, 0));
        }
        String who = RevViews.firstName(x.who);
        if (!who.isEmpty() || x.verified) {
            String meta = who.isEmpty() ? "Verified purchase" : x.verified ? who + " · Verified purchase" : who;
            c.addView(text(meta, 12, t.sec, false), lp(match, wrap, 0, 10, 0, 0));
        }
        return c;
    }

    // ---- the sheet itself: height cap and drag to dismiss ----

    private static final class Frame extends FrameLayout {
        ScrollView scroll;
        RevSheet owner;
        int handleHeight;
        private final int slop;
        private float downRawY;
        private boolean downInHandle, dragging;
        private VelocityTracker vt;

        Frame(Context c) {
            super(c);
            slop = ViewConfiguration.get(c).getScaledTouchSlop();
        }

        @Override protected void onMeasure(int w, int h) {
            int max = (int) (getResources().getDisplayMetrics().heightPixels * 0.88f);
            super.onMeasure(w, MeasureSpec.makeMeasureSpec(Math.min(max, MeasureSpec.getSize(h) > 0 ? MeasureSpec.getSize(h) : max), MeasureSpec.AT_MOST));
        }

        private void track(MotionEvent e) {
            if (vt == null) vt = VelocityTracker.obtain();
            // the sheet is translated under the finger, so local Y barely changes: track screen (raw) coordinates
            MotionEvent c = MotionEvent.obtain(e);
            c.setLocation(e.getRawX(), e.getRawY());
            vt.addMovement(c);
            c.recycle();
        }

        private void end() {
            if (vt != null) {
                vt.recycle();
                vt = null;
            }
            dragging = false;
        }

        @Override public boolean onInterceptTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    end();
                    downRawY = e.getRawY();
                    downInHandle = e.getY() < handleHeight;
                    track(e);
                    break;
                case MotionEvent.ACTION_MOVE:
                    track(e);
                    if (!dragging && e.getRawY() - downRawY > slop && (downInHandle || scroll.getScrollY() == 0)) {
                        dragging = true;
                        return true;
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    end();
                    break;
                default:
                    break;
            }
            return dragging;
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    end();
                    downRawY = e.getRawY();
                    downInHandle = e.getY() < handleHeight;
                    track(e);
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    track(e);
                    float dy = e.getRawY() - downRawY;
                    if (!dragging && dy > slop && (downInHandle || scroll.getScrollY() == 0)) dragging = true;
                    if (dragging) owner.setProgress(1f - Math.max(0f, dy - slop) / Math.max(1, getHeight()));
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    float v = 0;
                    if (vt != null) {
                        track(e);
                        vt.computeCurrentVelocity(1000);
                        v = vt.getYVelocity();
                    }
                    boolean was = dragging;
                    end();
                    if (was) owner.release(v > 1800f * getResources().getDisplayMetrics().density / 2f, v);
                    return true;
                }
                default:
                    return true;
            }
        }
    }
}
