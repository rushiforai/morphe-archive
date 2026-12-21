package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

/**
 * Native Reddit-themed pulsing shimmer skeletons for chats, messages, and media tiles,
 * plus a drawable-aware media ImageView that fades in loaded images and keeps stickers transparent.
 */
final class ChatSkeletons {
    private static final long PULSE_HALF_MS = 700L;
    private static final long FADE_IN_MS = 180L;

    private ChatSkeletons() {}

    static View chatRow(Context ctx) {
        LinearLayout row = new PulseLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(ctx, 58));
        row.setPaddingRelative(dp(ctx, 16), dp(ctx, 9), dp(ctx, 16), dp(ctx, 9));

        row.addView(block(ctx, true, 0), new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40)));

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPaddingRelative(dp(ctx, 12), 0, 0, 0);

        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(dp(ctx, 140), dp(ctx, 13));
        col.addView(block(ctx, false, 6), titleLp);

        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(dp(ctx, 200), dp(ctx, 11));
        subLp.topMargin = dp(ctx, 7);
        col.addView(block(ctx, false, 5), subLp);

        row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    static View messageRow(Context ctx) {
        LinearLayout row = new PulseLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);
        row.setPaddingRelative(dp(ctx, 16), dp(ctx, 10), dp(ctx, 16), dp(ctx, 10));

        LinearLayout.LayoutParams avLp = new LinearLayout.LayoutParams(dp(ctx, 40), dp(ctx, 40));
        avLp.topMargin = dp(ctx, 2);
        row.addView(block(ctx, true, 0), avLp);

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPaddingRelative(dp(ctx, 12), 0, 0, 0);

        LinearLayout head = new LinearLayout(ctx);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(block(ctx, false, 6), new LinearLayout.LayoutParams(dp(ctx, 112), dp(ctx, 12)));
        head.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
        head.addView(block(ctx, false, 5), new LinearLayout.LayoutParams(dp(ctx, 46), dp(ctx, 10)));
        col.addView(head, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout.LayoutParams line1 = new LinearLayout.LayoutParams(-1, dp(ctx, 12));
        line1.topMargin = dp(ctx, 8);
        line1.setMarginEnd(dp(ctx, 24));
        col.addView(block(ctx, false, 6), line1);

        LinearLayout.LayoutParams line2 = new LinearLayout.LayoutParams(dp(ctx, 172), dp(ctx, 11));
        line2.topMargin = dp(ctx, 6);
        col.addView(block(ctx, false, 5), line2);

        row.addView(col, new LinearLayout.LayoutParams(0, -2, 1f));
        return row;
    }

    static View mediaRow(Context ctx) {
        LinearLayout row = new PulseLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        int pad = dp(ctx, 16);
        int gap = dp(ctx, 6);
        row.setPaddingRelative(pad, gap, pad, gap);
        for (int i = 0; i < ChatMediaRows.MOST; i++) {
            SquareView tile = new SquareView(ctx);
            tile.setBackground(surface(ctx, false, 12));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
            lp.setMargins(i == 0 ? 0 : gap, 0, i == ChatMediaRows.MOST - 1 ? 0 : gap, 0);
            row.addView(tile, lp);
        }
        return row;
    }

    static View shimmerSurface(Context ctx, int cornerDp) {
        PulseView view = new PulseView(ctx);
        view.setBackground(surface(ctx, false, cornerDp));
        return view;
    }

    private static View block(Context ctx, boolean circle, int cornerDp) {
        View view = new View(ctx);
        view.setBackground(surface(ctx, circle, cornerDp));
        return view;
    }

    private static GradientDrawable surface(Context ctx, boolean circle, int cornerDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color(ctx, "rdt_field_color"));
        if (circle) bg.setShape(GradientDrawable.OVAL);
        else bg.setCornerRadius(dp(ctx, cornerDp));
        return bg;
    }

    /** ImageView that hides its backing shimmer and fades in smoothly once Glide supplies a drawable. */
    static final class MediaImageView extends ImageView {
        private View shimmer;
        private boolean transparent;

        MediaImageView(Context context) {
            super(context);
        }

        void attachShimmer(View shimmerView) {
            this.shimmer = shimmerView;
        }

        void prepare(boolean sticker, boolean hasUrl) {
            transparent = sticker;
            animate().cancel();
            if (sticker) {
                setAlpha(1f);
                if (shimmer != null) shimmer.setVisibility(GONE);
            } else {
                setAlpha(hasUrl ? 0f : 1f);
                if (shimmer != null) shimmer.setVisibility(hasUrl ? VISIBLE : GONE);
            }
        }

        @Override
        public void setImageDrawable(Drawable drawable) {
            super.setImageDrawable(drawable);
            if (drawable == null) return;
            if (shimmer != null) shimmer.setVisibility(GONE);
            animate().cancel();
            if (transparent || !ValueAnimator.areAnimatorsEnabled()) {
                setAlpha(1f);
            } else if (getAlpha() < 1f) {
                animate().alpha(1f).setDuration(FADE_IN_MS).start();
            }
        }
    }

    private static ObjectAnimator pulse(View target) {
        ObjectAnimator anim = ObjectAnimator.ofFloat(target, View.ALPHA, 1f, 0.45f);
        anim.setDuration(PULSE_HALF_MS);
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.setRepeatMode(ValueAnimator.REVERSE);
        anim.setInterpolator(new AccelerateDecelerateInterpolator());
        return anim;
    }

    private static final class PulseLayout extends LinearLayout {
        private ObjectAnimator anim;

        PulseLayout(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            sync();
        }

        @Override protected void onVisibilityChanged(View changed, int visibility) {
            super.onVisibilityChanged(changed, visibility);
            sync();
        }

        @Override protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            sync();
        }

        @Override protected void onDetachedFromWindow() {
            stop();
            super.onDetachedFromWindow();
        }

        private void sync() {
            if (isShown() && getWindowVisibility() == VISIBLE && ValueAnimator.areAnimatorsEnabled()) {
                if (anim == null) anim = pulse(this);
                if (!anim.isStarted()) anim.start();
            } else {
                stop();
            }
        }

        private void stop() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            setAlpha(1f);
        }
    }

    private static final class PulseView extends View {
        private ObjectAnimator anim;

        PulseView(Context context) {
            super(context);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            sync();
        }

        @Override protected void onVisibilityChanged(View changed, int visibility) {
            super.onVisibilityChanged(changed, visibility);
            sync();
        }

        @Override protected void onWindowVisibilityChanged(int visibility) {
            super.onWindowVisibilityChanged(visibility);
            sync();
        }

        @Override protected void onDetachedFromWindow() {
            stop();
            super.onDetachedFromWindow();
        }

        private void sync() {
            if (isShown() && getWindowVisibility() == VISIBLE && ValueAnimator.areAnimatorsEnabled()) {
                if (anim == null) anim = pulse(this);
                if (!anim.isStarted()) anim.start();
            } else {
                stop();
            }
        }

        private void stop() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            setAlpha(1f);
        }
    }

    private static final class SquareView extends FrameLayout {
        SquareView(Context context) { super(context); }
        @Override protected void onMeasure(int w, int h) { super.onMeasure(w, w); }
    }
}
