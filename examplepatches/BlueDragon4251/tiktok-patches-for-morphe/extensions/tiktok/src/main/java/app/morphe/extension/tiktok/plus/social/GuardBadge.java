package app.morphe.extension.tiktok.plus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.Toast;

import app.morphe.extension.tiktok.plus.BlueTools;

/**
 * An in-window, clearly labelled confirmation button directly on the native action.
 * A tap can ONLY reveal the original button. No synthetic clicks or message sends.
 * History and identity labels are non-interactive and never take over native gestures.
 */
final class GuardBadge extends View implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
    static final int CONFIRM = 0, IDENTITY = 1, HISTORY = 2, REPEAT = 3;
    final View target, commentBar;
    final int kind;
    private final String label, identity, account, scope;
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Rect clip = new Rect();
    private final Rect part = new Rect(), gap = new Rect(), trailing = new Rect();
    private final int[] origin = new int[2];
    private final float dp;
    private final int background;
    private long releaseAt;

    GuardBadge(Context context, View target, int kind, String label, String identity,
               String account, String scope, int color) {
        this(context, target, kind, label, identity, account, scope, color, null);
    }

    GuardBadge(Context context, View target, int kind, String label, String identity,
               String account, String scope, int color, View commentBar) {
        super(context);
        this.target = target;
        this.commentBar = commentBar;
        this.kind = kind;
        this.label = label;
        this.identity = identity;
        this.account = account;
        this.scope = scope;
        background = color;
        dp = getResources().getDisplayMetrics().density;
        ink.setTextAlign(Paint.Align.CENTER);
        ink.setFakeBoldText(true);
        setElevation(16 * dp);
        setContentDescription(label + (requiresConfirmation() ? " · " + identity : ""));
        if (requiresConfirmation()) {
            setFocusable(true);
            setOnClickListener(v -> {
                if (!target.isShown() || !target.isEnabled() || !target.hasWindowFocus()
                        || !account.equals(BlueTools.account())) return;
                releaseAt = SystemClock.uptimeMillis() + 5000;
                setVisibility(INVISIBLE);
                Toast.makeText(context, "Tap the original button within 5 seconds to confirm as "
                        + identity + ".", Toast.LENGTH_SHORT).show();
                postDelayed(this::rearm, 5000);
            });
        }
    }

    private boolean requiresConfirmation() { return kind == CONFIRM || kind == REPEAT; }

    private void rearm() {
        // An older timer must not shorten a later confirmation.
        if (SystemClock.uptimeMillis() < releaseAt) return;
        releaseAt = 0;
        if (getParent() != null) refresh();
    }

    void recipientRebound(View row) {
        if (releaseAt == 0) return;
        // A post-save send button may be nested inside the recycled row.
        View view = target;
        while (view != null) {
            if (view == row) {
                releaseAt = 0;
                // The holder may be mid-layout. Pre-draw updates its bounds.
                setVisibility(target.isEnabled() ? VISIBLE : INVISIBLE);
                return;
            }
            android.view.ViewParent parent = view.getParent();
            view = parent instanceof View ? (View) parent : null;
        }
    }

    boolean matches(int kind, String text, String alias, String scope, int color) {
        return kind == this.kind && text.equals(label) && identity.equals(alias)
                && this.scope.equals(scope) && background == color;
    }

    void install(FrameLayout parent) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(1, 1, Gravity.TOP | Gravity.LEFT);
        parent.addView(this, lp);
        refresh();
    }

    void remove() {
        if (getParent() instanceof FrameLayout) ((FrameLayout) getParent()).removeView(this);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnPreDrawListener(this);
        if (requiresConfirmation()) target.addOnAttachStateChangeListener(this);
    }

    @Override protected void onDetachedFromWindow() {
        releaseAt = 0;
        if (requiresConfirmation()) target.removeOnAttachStateChangeListener(this);
        getViewTreeObserver().removeOnPreDrawListener(this);
        super.onDetachedFromWindow();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (!focused) releaseAt = 0;
    }

    @Override public void onViewAttachedToWindow(View view) {}

    @Override public void onViewDetachedFromWindow(View view) {
        releaseAt = 0;
        setVisibility(INVISIBLE);
    }

    @Override public boolean onPreDraw() {
        refresh();
        return true;
    }

    private void refresh() {
        // Keep the overlay measured while the native button is disabled. A
        // change to enabled must be covered on its first draw, without polling.
        boolean show = place() && target.getAlpha() > .1f
                && (!requiresConfirmation() || target.isEnabled());
        if (!show) releaseAt = 0;
        int desired = show && SystemClock.uptimeMillis() >= releaseAt ? VISIBLE : INVISIBLE;
        if (getVisibility() != desired) setVisibility(desired);
    }

    // Reserve the gap between the toolbar icons and the (possibly disabled)
    // send arrow. Never place the expanded alias above the emoji strip.
    private boolean toolbarGap() {
        if (!(commentBar instanceof ViewGroup) || !commentBar.isShown()
                || commentBar.getRootView() != getRootView()
                || !commentBar.getGlobalVisibleRect(gap) || !gap.intersect(clip)) return false;
        ViewGroup row = (ViewGroup) commentBar;
        View spacer = SocialTools.find(row, "v_spacer");
        View send = SocialTools.find(row, "fgb");
        if (send == null || send.getParent() != row || !send.getGlobalVisibleRect(part)) return false;
        boolean right = part.centerX() >= gap.centerX();
        if (right) gap.right = Math.min(gap.right, part.left);
        else gap.left = Math.max(gap.left, part.right);
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            if (child == spacer && !child.isClickable() && !child.isLongClickable()
                    && !(child instanceof ViewGroup)) continue;
            if (child.getVisibility() != VISIBLE || !child.getGlobalVisibleRect(part)
                    || !Rect.intersects(gap, part)) continue;
            if (right) gap.left = Math.max(gap.left, part.right);
            else gap.right = Math.min(gap.right, part.left);
        }
        gap.inset(Math.round(3 * dp), 0);
        return !gap.isEmpty();
    }

    // The sort button is a sibling of the title; the close button is on a
    // separate overlay above the whole sheet. Check both before using either
    // side. Empty overlay hosts themselves do not paint a button.
    private void reserveHeaderSpace(View view, int pad, int depth) {
        if (view.getVisibility() != VISIBLE || view.getAlpha() <= .1f || !view.getGlobalVisibleRect(part)
                || (!Rect.intersects(gap, part) && !Rect.intersects(trailing, part))) return;
        if (view instanceof ViewGroup && depth < 3 && (SocialTools.hasId(view, "gwm")
                || SocialTools.hasId(view, "n8l") || SocialTools.hasId(view, "gzb"))) {
            ViewGroup group = (ViewGroup) view;
            if (group.getChildCount() <= 20) {
                for (int i = 0; i < group.getChildCount(); i++)
                    reserveHeaderSpace(group.getChildAt(i), pad, depth + 1);
                return;
            }
        }
        // Keep the larger contiguous span when a control sits inside a margin.
        subtract(gap, part, pad);
        subtract(trailing, part, pad);
    }

    private void subtract(Rect free, Rect used, int pad) {
        if (!Rect.intersects(free, used)) return;
        // The A56 search action row and its overlay can extend a few pixels
        // into the title row. Keep the space underneath when the *entire*
        // alias fits there, never extending into the comment list below.
        if (used.top <= free.top && free.bottom - used.bottom >= pad + (int) (18 * dp)) {
            free.top = used.bottom + pad;
            return;
        }
        if (used.bottom >= free.bottom && used.top - free.top >= pad + (int) (18 * dp)) {
            free.bottom = used.top - pad;
            return;
        }
        if (used.left - free.left >= free.right - used.right) free.right = used.left - pad;
        else free.left = used.right + pad;
    }

    private boolean headerGap() {
        if (!commentBar.isShown() || commentBar.getRootView() != getRootView()
                || !commentBar.getGlobalVisibleRect(gap)
                || gap.height() > 72 * dp) return false;
        if (target == commentBar.getParent() && SocialTools.hasId(target, "yl5")) {
            if (!gap.intersect(clip)) return false;
        } else if (gap.bottom > clip.top) return false;
        View branch = commentBar;
        if (gap.width() > clip.width() * .65f) {
            View title = commentBar.findViewById(android.R.id.text1);
            if (title == null || !title.isShown() || !title.getGlobalVisibleRect(gap)) return false;
            branch = title;
        }
        if (Math.abs(gap.centerX() - clip.centerX()) > clip.width() / 8) return false;
        int pad = Math.round(5 * dp);
        trailing.set(gap.right + pad, gap.top, clip.right - pad, gap.bottom);
        gap.right = gap.left - pad;
        gap.left = clip.left + pad;
        for (int i = 0; i < 10 && branch.getParent() instanceof ViewGroup; i++) {
            ViewGroup group = (ViewGroup) branch.getParent();
            if (group.getChildCount() > 20) return false;
            for (int j = 0; j < group.getChildCount(); j++) {
                View sibling = group.getChildAt(j);
                if (sibling != branch) reserveHeaderSpace(sibling, pad, 0);
            }
            if (SocialTools.hasId(group, "ku8")) {
                if (trailing.width() > gap.width()) gap.set(trailing);
                return !gap.isEmpty() && group.getGlobalVisibleRect(part) && part.contains(gap);
            }
            branch = group;
        }
        return false;
    }

    private boolean place() {
        if (!(getParent() instanceof FrameLayout) || !target.isAttachedToWindow()
                || target.getRootView() != getRootView() || !target.isShown()
                || !target.getGlobalVisibleRect(clip)) return false;
        boolean header = commentBar != null && (SocialTools.hasId(commentBar, "tab_layout")
                || SocialTools.hasId(commentBar, "yl4"));
        boolean inGap = commentBar != null && (header ? headerGap() : toolbarGap());
        if (commentBar != null && !inGap) return false;
        FrameLayout host = (FrameLayout) getParent();
        host.getLocationInWindow(origin);
        clip.offset(-origin[0], -origin[1]);
        if (clip.isEmpty()) return false;
        int x = clip.left, y = clip.top, width = clip.width(), height = clip.height();
        if (!requiresConfirmation()) {
            ink.setTextSize((kind == IDENTITY ? 12 : 10) * dp);
            height = (int) (18 * dp);
            width = Math.min((int) Math.ceil(ink.measureText(label) + 10 * dp),
                    kind == HISTORY ? clip.width() : host.getWidth());
            if (inGap && gap.height() >= height && gap.width() >= width * .75f) {
                width = Math.min(width, gap.width());
                x = gap.left - origin[0] + (gap.width() - width) / 2;
                y = gap.top - origin[1] + (gap.height() - height) / 2;
            } else if (commentBar != null) {
                return false;
            } else {
                x = Math.max(0, Math.min(clip.centerX() - width / 2, host.getWidth() - width));
                y = kind == HISTORY ? clip.top :
                        (clip.top >= height + 26 * dp ? clip.top - height : clip.bottom);
            }
        }
        if (width <= 0 || height <= 0) return false;
        if (!(getLayoutParams() instanceof FrameLayout.LayoutParams)) return false;
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) getLayoutParams();
        if (lp.width != width || lp.height != height) {
            lp.width = width;
            lp.height = height;
            setLayoutParams(lp);
        }
        if (getX() != x) setX(x);
        if (getY() != y) setY(y);
        return true;
    }

    @Override protected void onDraw(Canvas canvas) {
        rect.set(0, 0, getWidth(), getHeight());
        ink.setColor(background);
        if (kind == REPEAT) {
            // Leave both the recipient and the last-send time visible.
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeWidth(2 * dp);
            canvas.drawRoundRect(rect, 9 * dp, 9 * dp, ink);
            ink.setStyle(Paint.Style.FILL);
            float center = rect.centerY();
            rect.top = center - 9 * dp;
            rect.bottom = center + 9 * dp;
        }
        float radius = Math.min(rect.height() / 2f, 16 * dp);
        canvas.drawRoundRect(rect, radius, radius, ink);
        ink.setTextSize((kind == HISTORY ? 10 : 12) * dp);
        String words = label;
        float allowed = Math.max(1f, getWidth() - 6 * dp);
        if (kind == CONFIRM && ink.measureText(words) > allowed) words = "?";
        float natural = ink.measureText(words);
        if (natural > allowed) ink.setTextSize(ink.getTextSize() * allowed / natural);
        ink.setColor(Color.WHITE);
        canvas.drawText(words, rect.centerX(), rect.centerY() - (ink.ascent() + ink.descent()) / 2, ink);
    }
}
