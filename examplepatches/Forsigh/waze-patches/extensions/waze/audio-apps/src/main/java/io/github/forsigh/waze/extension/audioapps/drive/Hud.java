package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The driving assistant's pills on the phone: individual Waze-styled rounded cards stacked cleanly
 * at the side of the map, never over Waze's top banner (turn, exits, lanes) nor its bottom bar.
 * Adapts to Waze's dark/light theme, uses a colored left accent bar per severity, and allows
 * tapping non-critical pills to dismiss them.
 */
public final class Hud {
    private static final int MAX_LINES = 4;
    private static final LinkedHashMap<String, Line> LINES = new LinkedHashMap<>();
    /** Pills the driver tapped away: kept off for {@link #DISMISS_MS}, though their feature sets them again. */
    private static final HashMap<String, Long> DISMISSED = new HashMap<>();
    private static final long DISMISS_MS = 60_000;
    private static Stack view;
    private static Activity host;

    public static final int WHITE = 0xFFFFFFFF;
    public static final int AMBER = 0xFFFFB300;
    public static final int RED = 0xFFFF5252;
    public static final int GREEN = 0xFF2ECC71;
    public static final int BLUE = 0xFF33B5FF;

    private Hud() {
    }

    static final class Line {
        final String id;
        final String text;
        final int color;
        final int prio;
        final long until;
        final float progress; // < 0 = none, 0..1 = progress bar at bottom of pill

        Line(String id, String text, int color, int prio, long until, float progress) {
            this.id = id;
            this.text = text;
            this.color = color;
            this.prio = prio;
            this.until = until;
            this.progress = progress;
        }
    }

    /**
     * Where the side column sits: {gravity, top margin px, side margin px, width px}. Below the top
     * banner (about a third of the screen in portrait, which holds Waze's turn card, exit signs and
     * lanes) and on the chosen side; the classic choice keeps the old top-centre card.
     */
    /**
     * Pure layout computation for the side column: {gravity, top margin px, side margin px, width px}.
     * Keeps the driver's chosen side (left or right) in both portrait and landscape.
     */
    static int[] computeSlot(int widthPx, int heightPx, int topInsetPx, int leftInsetPx,
                             int rightInsetPx, float density, int pos, int widthDp) {
        boolean landscape = widthPx > heightPx;
        int gravity = pos == 1 ? Gravity.TOP | Gravity.RIGHT : Gravity.TOP | Gravity.LEFT;
        int y = landscape ? topInsetPx + (int) (72 * density)
                : topInsetPx + Math.max((int) (200 * density), (int) (heightPx * 0.33f));
        int side = (int) (8 * density) + (landscape ? (pos == 1 ? rightInsetPx : leftInsetPx) : 0);
        return new int[] {gravity, y, side, (int) (widthDp * density)};
    }

    public static int[] slot(Activity activity, int widthDp) {
        float dp = activity.getResources().getDisplayMetrics().density;
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        int h = decor != null && decor.getHeight() > 0 ? decor.getHeight()
                : activity.getResources().getDisplayMetrics().heightPixels;
        int w = decor != null && decor.getWidth() > 0 ? decor.getWidth()
                : activity.getResources().getDisplayMetrics().widthPixels;
        WindowInsets insets = decor == null ? null : decor.getRootWindowInsets();
        int top = insets == null ? 0 : insets.getSystemWindowInsetTop();
        int left = insets == null ? 0 : insets.getSystemWindowInsetLeft();
        int right = insets == null ? 0 : insets.getSystemWindowInsetRight();
        int pos = DriveConfig.num(DriveConfig.RAD_CARD_POS);
        int[] s = computeSlot(w, h, top, left, right, dp, pos, widthDp);
        if (w > h && pos == 0 && !io.github.forsigh.waze.extension.audioapps.settings.PipUi.isInPip()) {
            int bannerBottom = io.github.forsigh.waze.extension.audioapps.settings.PipUi.bannerBottom(activity);
            if (bannerBottom > 0) {
                int minTop = bannerBottom + (int) (8 * dp);
                if (minTop > s[1]) s[1] = minTop;
            }
        }
        return s;
    }

    /** Sets (or replaces) a feature's pill for {@code ttlMs}. Main thread. */
    public static void set(String id, String text, int color, int prio, long ttlMs) {
        setProgress(id, text, color, prio, ttlMs, -1f);
    }

    /** Sets a pill with an optional bottom progress bar ({@code progress} in 0..1, or <0 for none). */
    public static void setProgress(String id, String text, int color, int prio, long ttlMs, float progress) {
        if (text == null || text.isEmpty()) {
            clear(id);
            return;
        }
        Long off = DISMISSED.get(id);
        if (off != null) {
            if (prio < 60 && Drive.now() < off) return;
            DISMISSED.remove(id);
        }
        float clamped = progress < 0 ? -1f : Math.max(0f, Math.min(1f, progress));
        Line old = LINES.get(id);
        LINES.put(id, new Line(id, text, color, prio, Drive.now() + ttlMs, clamped));
        if (old == null || !old.text.equals(text) || old.color != color || old.prio != prio
                || Math.abs(old.progress - clamped) >= 0.02f) {
            redraw();
        }
    }

    /** True when the HUD pill's header line is measured, wrapped, and drawn in bold. Pure. */
    static boolean isBoldHeader(int prio) {
        return prio >= 45;
    }

    /** The overspeed line is not a side pill: it sits on Waze's speedometer as a red badge. Pure. */
    static boolean isBadge(String id) {
        return "over".equals(id);
    }

    /** Only pills below priority 60 can be dismissed by tapping. Pure. */
    static boolean isDismissible(int prio) {
        return prio < 60;
    }

    /** True only for Waze's map screen, so HUD pills never cover Search or Settings screens. Pure. */
    static boolean isMapActivity(String className) {
        return "com.waze.MainActivity".equals(className);
    }

    public static void clear(String id) {
        if (LINES.remove(id) != null) redraw();
    }

    static void tick() {
        long now = Drive.now();
        boolean changed = false;
        for (java.util.Iterator<Map.Entry<String, Line>> it = LINES.entrySet().iterator(); it.hasNext(); ) {
            if (it.next().getValue().until < now) {
                it.remove();
                changed = true;
            }
        }
        boolean hidden = view == null || view.getVisibility() != View.VISIBLE;
        boolean shouldShow = !visible().isEmpty() && !RadarApi.carActive() && !StopsEtaUi.isDrawerExpanded();
        if (changed || hidden == shouldShow) redraw();
        else if (view != null) view.reposition();
        RadarApi.repositionCard();
        Badge.update(host, LINES.get("over"));
    }

    static List<Line> visible() {
        List<Line> list = new ArrayList<>();
        for (Line l : LINES.values()) if (!isBadge(l.id)) list.add(l);
        Collections.sort(list, new Comparator<Line>() {
            @Override
            public int compare(Line a, Line b) {
                return Integer.compare(b.prio, a.prio);
            }
        });
        return list.size() > MAX_LINES ? list.subList(0, MAX_LINES) : list;
    }

    static void attach(Activity activity) {
        host = activity;
        redraw();
    }

    static void detach() {
        if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
        view = null;
        Badge.update(null, null);
        host = null;
    }

    /** Hides or restores HUD overlays when entering or leaving Picture-in-Picture. */
    public static void setPip(boolean entering) {
        if (entering) {
            if (view != null) view.setVisibility(View.GONE);
            Badge.update(null, null);
        } else {
            redraw();
        }
    }

    private static void redraw() {
        boolean inPip = io.github.forsigh.waze.extension.audioapps.settings.PipUi.isInPip();
        Badge.update(inPip ? null : host, inPip ? null : LINES.get("over"));
        Activity a = host;
        List<Line> lines = visible();
        // with a car screen up the phone shows Waze's step list: pills would cover it, the car shows them
        if (a == null || inPip || lines.isEmpty() || RadarApi.carActive() || StopsEtaUi.isDrawerExpanded()) {
            if (view != null) view.setVisibility(View.GONE);
            return;
        }
        View decor = a.getWindow() == null ? null : a.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        if (view == null || view.getParent() != root) {
            if (view != null && view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
            view = new Stack(a);
            root.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
        }
        view.setVisibility(View.VISIBLE);
        view.lines = lines;
        view.reposition();
        view.requestLayout();
        view.invalidate();
    }

    static final long FLASH_MS = 500L;

    /** {bgColor, borderColor, bigTextColor, smallTextColor} for the overspeed badge. Pure. */
    static int[] badgeColors(boolean whitePhase) {
        return whitePhase
                ? new int[] {0xFFFFFFFF, 0xFFD32F2F, 0xFFD32F2F, 0xFFB71C1C}
                : new int[] {0xFFD32F2F, 0xFFFFFFFF, 0xFFFFFFFF, 0xF0FFFFFF};
    }

    /**
     * The overspeed badge: a high-contrast card alternating red and white every {@value #FLASH_MS} ms,
     * stuck just above Waze's speedometer and aligned on it.
     */
    private static final class Badge extends View {
        private static Badge shown;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final float dp;
        private String big = "", small = "";
        private boolean flashWhite;
        private final Runnable flashTick = new Runnable() {
            @Override
            public void run() {
                if (!isAttachedToWindow()) return;
                flashWhite = !flashWhite;
                invalidate();
                postDelayed(this, FLASH_MS);
            }
        };

        private Badge(Context c) {
            super(c);
            dp = c.getResources().getDisplayMetrics().density;
            setElevation(12 * dp);
            setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            removeCallbacks(flashTick);
            flashWhite = false;
            postDelayed(flashTick, FLASH_MS);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(flashTick);
            super.onDetachedFromWindow();
        }

        /** Shows, moves or removes the badge for [line] on [a]'s map. Main thread. */
        static void update(Activity a, Line line) {
            View speedo = null;
            // the open ETA drawer covers the speedometer: the badge would float over the stops
            if (a != null && line != null && !RadarApi.carActive() && !StopsEtaUi.isDrawerExpanded()
                    && !io.github.forsigh.waze.extension.audioapps.settings.PipUi.isInPip()
                    && a.getWindow() != null) {
                int id = a.getResources().getIdentifier("Speedometer", "id", a.getPackageName());
                speedo = id == 0 ? null : a.findViewById(id);
            }
            View decor = a == null || a.getWindow() == null ? null : a.getWindow().getDecorView();
            if (speedo == null || !speedo.isShown() || speedo.getHeight() == 0 || !(decor instanceof FrameLayout)) {
                if (shown != null && shown.getParent() instanceof ViewGroup) ((ViewGroup) shown.getParent()).removeView(shown);
                shown = null;
                return;
            }
            if (shown == null || shown.getParent() != decor) {
                if (shown != null && shown.getParent() instanceof ViewGroup) ((ViewGroup) shown.getParent()).removeView(shown);
                shown = new Badge(a);
                ((FrameLayout) decor).addView(shown, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT));
            }
            shown.set(line.text);
            int[] at = new int[2];
            speedo.getLocationInWindow(at);
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) shown.getLayoutParams();
            int h = shown.getMeasuredHeight() > 0 ? shown.getMeasuredHeight() : (int) (58 * shown.dp);
            int left = at[0] + (int) (12 * shown.dp);
            int top = Math.max(0, at[1] - h - (int) (6 * shown.dp)); // clear of the limit sign on its top edge
            if (lp.leftMargin != left || lp.topMargin != top) {
                lp.leftMargin = left;
                lp.topMargin = top;
                shown.setLayoutParams(lp);
            }
        }

        /** "+24 km/h\nau-dessus de la limite": the excess big, the words small under it. */
        private void set(String text) {
            String[] parts = splitExcess(text);
            if (parts[0].equals(big) && parts[1].equals(small)) return;
            big = parts[0];
            small = parts[1];
            requestLayout();
            invalidate();
        }

        @Override
        protected void onMeasure(int w, int h) {
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(24 * dp);
            float wBig = p.measureText(big);
            p.setTypeface(Typeface.DEFAULT);
            p.setTextSize(11.5f * dp);
            float wSmall = small.isEmpty() ? 0 : p.measureText(small);
            float width = Math.max(wBig, wSmall) + 28 * dp;
            float height = (small.isEmpty() ? 38 : 54) * dp;
            setMeasuredDimension((int) Math.ceil(width), (int) Math.ceil(height));
        }

        @Override
        protected void onDraw(Canvas c) {
            int[] cols = badgeColors(flashWhite);
            float inset = 1.5f * dp;
            r.set(inset, inset, getWidth() - inset, getHeight() - inset);
            p.setStyle(Paint.Style.FILL);
            p.setColor(cols[0]);
            c.drawRoundRect(r, 12 * dp, 12 * dp, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.5f * dp);
            p.setColor(cols[1]);
            c.drawRoundRect(r, 12 * dp, 12 * dp, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(cols[2]);
            p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(24 * dp);
            c.drawText(big, (getWidth() - p.measureText(big)) / 2f, 29 * dp, p);
            if (!small.isEmpty()) {
                p.setTypeface(Typeface.DEFAULT);
                p.setTextSize(11.5f * dp);
                p.setColor(cols[3]);
                c.drawText(small, (getWidth() - p.measureText(small)) / 2f, 45 * dp, p);
            }
        }
    }

    /** Splits the overspeed text at its line break: {"+24 km/h", "over the limit"}. Pure. */
    static String[] splitExcess(String text) {
        String t = text == null ? "" : text.trim();
        int nl = t.indexOf('\n');
        return nl < 0 ? new String[] {t, ""} : new String[] {t.substring(0, nl).trim(), t.substring(nl + 1).trim()};
    }

    /** Individual Waze-styled rounded pills, drawn by hand (an extension carries no layouts). */
    private static final class Stack extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final RectF bar = new RectF();
        private final float dp;
        List<Line> lines = new ArrayList<>();
        private final List<Float> bottoms = new ArrayList<>();

        Stack(Context c) {
            super(c);
            dp = c.getResources().getDisplayMetrics().density;
            setElevation(10 * dp);
            p.setTextSize(13f * dp);
        }

        void reposition() {
            Activity a = host;
            if (a == null || !(getLayoutParams() instanceof FrameLayout.LayoutParams)) return;
            int[] s = slot(a, 224);
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
            int below = RadarApi.phoneCardBottom();
            int top = Math.max(s[1], below > 0 ? below + (int) (8 * dp) : 0);
            if (lp.gravity != s[0] || lp.topMargin != top || lp.leftMargin != s[2] || lp.rightMargin != s[2]) {
                lp.gravity = s[0];
                lp.topMargin = top;
                lp.leftMargin = s[2];
                lp.rightMargin = s[2];
                setLayoutParams(lp);
            }
        }

        @Override
        protected void onMeasure(int wSpec, int hSpec) {
            float maxW = 224 * dp;
            float width = 0;
            float padX = 28 * dp; // left accent bar + padding
            for (Line l : lines) {
                p.setTypeface(isBoldHeader(l.prio) ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                for (String part : l.text.split("\n")) {
                    width = Math.max(width, Math.min(maxW, p.measureText(part) + padX));
                }
            }
            float w = Math.max(96 * dp, width);
            float h = 0;
            for (int i = 0; i < lines.size(); i++) {
                Line l = lines.get(i);
                p.setTypeface(isBoldHeader(l.prio) ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                int rows = Math.max(1, wrap(l.text, w - padX).size());
                h += rows * 17.5f * dp + (l.progress >= 0 ? 22 * dp : 14 * dp);
                if (i + 1 < lines.size()) h += 6 * dp;
            }
            setMeasuredDimension((int) Math.ceil(w), (int) Math.ceil(h + 2 * dp));
        }

        private List<String> wrap(String text, float max) {
            List<String> out = new ArrayList<>(2);
            for (String part : text.split("\n")) {
                String rest = part;
                while (!rest.isEmpty() && out.size() < 4) {
                    int n = p.breakText(rest, true, max, null);
                    if (n <= 0) break;
                    if (n < rest.length()) {
                        int space = rest.lastIndexOf(' ', n);
                        if (space > n / 2) n = space + 1;
                    }
                    out.add(rest.substring(0, n).trim());
                    rest = rest.substring(n);
                }
            }
            return out;
        }

        @Override
        protected void onDraw(Canvas c) {
            if (lines.isEmpty()) return;
            bottoms.clear();
            boolean night = DriveUi.isNight(getContext());
            int bgCol = DriveUi.pillBg(getContext());
            int strokeCol = DriveUi.pillStroke(getContext());
            int mainText = DriveUi.textPrimary(getContext());
            int subText = DriveUi.textMuted(getContext());
            float padX = 28 * dp;
            float y = 1 * dp;

            for (int i = 0; i < lines.size(); i++) {
                Line l = lines.get(i);
                p.setTypeface(isBoldHeader(l.prio) ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                List<String> rows = wrap(l.text, getWidth() - padX);
                if (rows.isEmpty()) continue;
                float cardH = rows.size() * 17.5f * dp + (l.progress >= 0 ? 22 * dp : 14 * dp);

                // Card background
                r.set(1 * dp, y, getWidth() - 1 * dp, y + cardH);
                p.setStyle(Paint.Style.FILL);
                p.setColor(bgCol);
                c.drawRoundRect(r, 14 * dp, 14 * dp, p);

                // Subtle hairline border
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(1 * dp);
                p.setColor(strokeCol);
                c.drawRoundRect(r, 14 * dp, 14 * dp, p);

                // Colored left accent bar
                p.setStyle(Paint.Style.FILL);
                p.setColor(l.color == WHITE ? DriveUi.accent(getContext()) : l.color);
                bar.set(7 * dp, y + 7 * dp, 11 * dp, y + cardH - 7 * dp);
                c.drawRoundRect(bar, 2 * dp, 2 * dp, p);

                // Text lines (first line colored/bold for high-prio alerts, muted for secondary lines)
                float ty = y + 7 * dp + 13 * dp;
                for (int j = 0; j < rows.size(); j++) {
                    boolean urgent = j == 0 && l.prio >= 60 && (l.color == RED || l.color == AMBER);
                    p.setColor(urgent ? (night ? l.color : (l.color == RED ? 0xFFD32F2F : 0xFFE65100))
                            : (j == 0 ? mainText : subText));
                    p.setTypeface(j == 0 && isBoldHeader(l.prio) ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    c.drawText(rows.get(j), 18 * dp, ty, p);
                    ty += 17.5f * dp;
                }
                if (l.progress >= 0) {
                    float bx0 = 18 * dp, bx1 = getWidth() - 10 * dp;
                    float by0 = y + cardH - 9 * dp, by1 = y + cardH - 5 * dp;
                    p.setStyle(Paint.Style.FILL);
                    p.setColor(night ? 0x33FFFFFF : 0x1A000000);
                    bar.set(bx0, by0, bx1, by1);
                    c.drawRoundRect(bar, 2 * dp, 2 * dp, p);
                    p.setColor(l.color == WHITE ? DriveUi.accent(getContext()) : l.color);
                    bar.set(bx0, by0, bx0 + (bx1 - bx0) * l.progress, by1);
                    c.drawRoundRect(bar, 2 * dp, 2 * dp, p);
                }
                y += cardH;
                bottoms.add(y);
                y += 6 * dp;
            }
        }

        private Line dismissibleAt(float ty) {
            for (int i = 0; i < bottoms.size() && i < lines.size(); i++) {
                float top = i == 0 ? 0f : bottoms.get(i - 1) + 6 * dp;
                if (ty >= top && ty <= bottoms.get(i)) {
                    Line tapped = lines.get(i);
                    return isDismissible(tapped.prio) ? tapped : null;
                }
            }
            return null;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN) {
                return dismissibleAt(event.getY()) != null;
            }
            if (action == MotionEvent.ACTION_UP) {
                Line tapped = dismissibleAt(event.getY());
                if (tapped != null) {
                    DISMISSED.put(tapped.id, Drive.now() + DISMISS_MS);
                    clear(tapped.id);
                    return true;
                }
                return false;
            }
            return false;
        }
    }
}
