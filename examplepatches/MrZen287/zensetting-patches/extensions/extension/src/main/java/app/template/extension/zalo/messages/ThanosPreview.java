package app.template.extension.zalo.messages;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.template.extension.zalo.ui.ZaloUi;

public final class ThanosPreview extends FrameLayout {
    private final LinearLayout samples;
    private final Runnable replay = () -> play(false);
    private ValueAnimator motion;
    private ThanosEffect.ChatDissolve dissolve;
    private Bitmap snapshot;

    public ThanosPreview(Context context, boolean dark, boolean vietnamese) {
        super(context);
        setBackground(surface(ZaloUi.section(context, dark)));
        setContentDescription(vietnamese ? "Xem lại hiệu ứng Thanos" : "Replay Thanos preview");
        setOnClickListener(view -> restartWithHaptic());
        setFocusable(true);

        samples = new LinearLayout(context);
        samples.setOrientation(LinearLayout.VERTICAL);
        samples.setGravity(Gravity.START);
        addView(samples, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        samples.setPadding(dp(12), dp(12), dp(12), dp(12));

        View photo = new DemoArtwork(context);
        photo.setBackground(surface(0xff40305d));
        photo.setClipToOutline(true);
        photo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        samples.addView(photo, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(136)));
        addSample(vietnamese ? "đây là chữ sẽ biến mất" : "Sample message", dark, false);
        addSample("PDF  ·  " + (vietnamese ? "Tệp mẫu.pdf" : "Sample.pdf"), dark, true);
    }

    public void restart() {
        removeCallbacks(replay);
        postOnAnimation(replay);
    }

    public void restartWithHaptic() {
        removeCallbacks(replay);
        postOnAnimation(() -> play(true));
    }

    private void play(boolean withHaptic) {
        stop();
        int width = samples.getWidth(), height = samples.getHeight();
        if (width <= 0 || height <= 0 || !isShown() || !ValueAnimator.areAnimatorsEnabled()) return;
        if (snapshot == null || snapshot.isRecycled() || snapshot.getWidth() != width || snapshot.getHeight() != height) {
            // [Antigravity 2026-12-06] Recycle previous preview bitmap before reallocating
            if (snapshot != null && !snapshot.isRecycled()) snapshot.recycle();
            snapshot = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            samples.draw(new Canvas(snapshot));
        }
        dissolve = new ThanosEffect.ChatDissolve(snapshot, getContext());
        dissolve.setBounds(samples.getLeft(), samples.getTop(), samples.getRight(), samples.getBottom());
        getOverlay().add(dissolve);
        samples.setAlpha(0f);
        motion = ValueAnimator.ofFloat(0f, 1f);
        motion.setDuration(dissolve.durationMs);
        motion.setInterpolator(new LinearInterpolator());
        motion.addUpdateListener(animation -> {
            dissolve.progress = (float) animation.getAnimatedValue();
            dissolve.invalidateSelf();
        });
        motion.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                if (animation == motion) stop();
            }
        });
        motion.start();
        if (withHaptic) ThanosEffect.playDissolveHaptic(getContext(), dissolve.durationMs, 1f);
    }

    private void stop() {
        ValueAnimator previous = motion;
        motion = null;
        if (previous != null) previous.cancel();
        if (dissolve != null) {
            getOverlay().remove(dissolve);
            dissolve = null;
        }
        ThanosEffect.cancelActiveHaptic(getContext());
        samples.setAlpha(1f);
    }

    @Override protected void onDetachedFromWindow() {
        removeCallbacks(replay);
        stop();
        // [Antigravity 2026-12-06] Recycle preview snapshot on detach
        if (snapshot != null && !snapshot.isRecycled()) snapshot.recycle();
        snapshot = null;
        super.onDetachedFromWindow();
    }

    private void addSample(String text, boolean dark, boolean file) {
        TextView bubble = new TextView(getContext());
        bubble.setText(text);
        bubble.setTextColor(ZaloUi.primaryText(getContext(), dark));
        bubble.setTextSize(14);
        bubble.setPadding(dp(10), dp(6), dp(10), dp(6));
        bubble.setBackground(surface(file ? (dark ? 0xff343942 : 0xffedf0f5)
            : (dark ? 0xff24466a : 0xffdeefff)));
        LinearLayout.LayoutParams placement = new LinearLayout.LayoutParams(
            LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        placement.topMargin = dp(4);
        samples.addView(bubble, placement);
    }

    private GradientDrawable surface(int color) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(9));
        return background;
    }

    private static final class DemoArtwork extends View {
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private final android.graphics.Path path = new android.graphics.Path();
        private final android.graphics.Shader sky = new android.graphics.LinearGradient(0, 0, 0, 140,
            new int[] {0xff212768, 0xffaa4292, 0xffff9a70},
            new float[] {0f, .58f, 1f}, android.graphics.Shader.TileMode.CLAMP);

        DemoArtwork(Context context) { super(context); }

        @Override protected void onDraw(Canvas canvas) {
            int saved = canvas.save();
            canvas.scale(getWidth() / 320f, getHeight() / 140f);
            paint.setShader(sky);
            canvas.drawRect(0, 0, 320, 140, paint);
            paint.setShader(null);
            paint.setColor(0xffffdb91);
            canvas.drawCircle(224, 49, 23, paint);
            paint.setColor(0xfffce0bd);
            canvas.drawCircle(39, 24, 2, paint);
            canvas.drawCircle(81, 41, 1.5f, paint);
            canvas.drawCircle(273, 16, 1.5f, paint);
            ridge(canvas, 0xff694583, 102, 48, 64, 92, 100, 120, 45, 156, 109, 218, 85, 268, 109, 320, 71);
            ridge(canvas, 0xff294765, 126, 55, 88, 107, 114, 178, 91, 251, 128, 307, 105, 320, 111);
            ridge(canvas, 0xff177f80, 133, 70, 119, 118, 131, 185, 111, 254, 132, 320, 119);
            canvas.restoreToCount(saved);
        }

        private void ridge(Canvas canvas, int color, float startY, float... points) {
            path.reset();
            path.moveTo(0, startY);
            for (int i = 0; i + 1 < points.length; i += 2) {
                path.lineTo(points[i], points[i + 1]);
            }
            path.lineTo(320, 140);
            path.lineTo(0, 140);
            path.close();
            paint.setColor(color);
            canvas.drawPath(path, paint);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
