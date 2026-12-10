package app.template.extension.zalo.navigation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.util.Random;
import java.util.WeakHashMap;

/**
 * Every so often the Ami cat shows up at the chat header avatar: it hugs the picture, the picture tips over and
 * the cat lets go and drops until it lands on the bottom dock, where the routine ends.
 *
 * <p>The run is scheduled at a random 30-120 s after the avatar appears, at most once per avatar view. The cat is
 * drawn into a non-interactive overlay on the window content view so it can fall outside the header bounds.
 */
final class AvatarCatDrop {
    private AvatarCatDrop() { }

    private static final long MIN_DELAY_MS = 30_000L;
    private static final long MAX_DELAY_MS = 120_000L;
    private static final long DURATION_MS = 2_400L;

    private static final WeakHashMap<View, Boolean> DONE = new WeakHashMap<>();
    private static final Random RANDOM = new Random();

    static void maybeSchedule(View avatar, View root) {
        if (avatar == null || DONE.containsKey(avatar)) return;
        DONE.put(avatar, Boolean.TRUE);
        WeakReference<View> avatarRef = new WeakReference<>(avatar);
        WeakReference<View> rootRef = new WeakReference<>(root);
        avatar.postDelayed(() -> {
            View view = avatarRef.get();
            if (view == null || !view.isAttachedToWindow() || !view.isShown()) return;
            play(view, rootRef.get());
        }, MIN_DELAY_MS + (long) (RANDOM.nextDouble() * (MAX_DELAY_MS - MIN_DELAY_MS)));
    }

    private static void play(View avatar, View root) {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        Context ctx = avatar.getContext();
        ViewGroup content = contentOf(avatar);
        if (content == null) return;

        FrameLayout overlay = new FrameLayout(ctx);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        overlay.setClipChildren(false);
        CatView cat = new CatView(ctx);
        int size = Math.max(1, Math.round(avatar.getHeight() * 0.95f));
        overlay.addView(cat, new FrameLayout.LayoutParams(size, size));
        content.addView(overlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        int[] avatarLoc = new int[2];
        int[] contentLoc = new int[2];
        avatar.getLocationInWindow(avatarLoc);
        content.getLocationInWindow(contentLoc);
        float avatarX = avatarLoc[0] - contentLoc[0];
        float avatarY = avatarLoc[1] - contentLoc[1];
        float avatarSize = avatar.getWidth();

        int dockTop = content.getHeight();
        View dock = findDock(root);
        if (dock != null && dock.isShown()) {
            int[] dockLoc = new int[2];
            dock.getLocationInWindow(dockLoc);
            dockTop = dockLoc[1] - contentLoc[1];
        }
        float targetY = Math.max(avatarY + avatarSize, dockTop - size * 0.55f);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(DURATION_MS);
        animator.setInterpolator(new android.view.animation.LinearInterpolator());
        final float startX = avatarX + avatarSize * 0.55f;
        final float startY = avatarY - size * 0.12f;
        final float endY = targetY;
        final float width = avatarSize;
        animator.addUpdateListener(animation -> {
            float t = (float) animation.getAnimatedValue() * DURATION_MS / 1000f;
            frame(avatar, cat, t, startX, startY, endY, width, size);
        });
        animator.addListener(new AnimatorListenerAdapter() {
            private boolean cleaned;

            @Override public void onAnimationEnd(Animator animation) {
                cleanup();
            }

            @Override public void onAnimationCancel(Animator animation) {
                cleanup();
            }

            private void cleanup() {
                if (cleaned) return;
                cleaned = true;
                avatar.setRotation(0f);
                if (overlay.getParent() instanceof ViewGroup parent) parent.removeView(overlay);
            }
        });
        animator.start();
    }

    /** One moment of the routine: hug, tip over, then fall onto the dock. */
    private static void frame(View avatar, CatView cat, float seconds,
            float startX, float startY, float endY, float avatarWidth, int size) {
        if (seconds < 0.55f) {                       // slides out and hugs the avatar
            float k = Math.min(1f, seconds / 0.55f);
            cat.setAlpha(k);
            cat.setTranslationX(startX + avatarWidth * 0.20f * k);
            cat.setTranslationY(startY);
            cat.setRotation(0f);
            avatar.setRotation(0f);
            return;
        }
        if (seconds < 1.05f) {                       // the avatar tips over
            float k = (seconds - 0.55f) / 0.50f;
            cat.setAlpha(1f);
            cat.setTranslationX(startX + avatarWidth * 0.20f);
            cat.setTranslationY(startY);
            cat.setRotation(-8f * k);
            avatar.setRotation(22f * k);
            return;
        }
        float k = Math.min(1f, (seconds - 1.05f) / (DURATION_MS / 1000f - 1.05f));
        float eased = k * k;                          // falls faster and faster
        cat.setTranslationX(startX + avatarWidth * 0.20f + avatarWidth * 0.12f * eased);
        cat.setTranslationY(startY + (endY - startY) * eased);
        cat.setRotation(-8f - 200f * eased);           // tumbles while it drops
        avatar.setRotation(22f * (1f - Math.min(1f, k * 2f)));
        if (k > 0.88f) cat.setAlpha(Math.max(0f, 1f - (k - 0.88f) / 0.12f));
    }

    private static ViewGroup contentOf(View view) {
        Context ctx = view.getContext();
        android.app.Activity activity = app.template.extension.zalo.shared.ZaloEnv.activityOf(ctx);
        if (activity == null) return null;
        View decor = activity.getWindow().getDecorView();
        View content = decor.findViewById(android.R.id.content);
        return content instanceof ViewGroup group ? group : null;
    }

    private static View findDock(View view) {
        if (view == null) return null;
        if (view.getClass().getName().endsWith("CustomMainTab") && view.isShown()) return view;
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findDock(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The Ami cat, drawn with the same palette the floating menu uses. */
    private static final class CatView extends View {
        private static final int WHITE = 0xFFFFFFFF;
        private static final int HOOD = 0xFFA3988C;
        private static final int STRIPE = 0xFF3E2D24;
        private static final int OUTLINE = 0xFF2A221E;
        private static final int NOSE = 0xFFE58C8C;

        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF oval = new RectF();

        CatView(Context context) {
            super(context);
            stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeJoin(Paint.Join.ROUND);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setColor(OUTLINE);
        }

        @Override protected void onDraw(Canvas canvas) {
            float s = Math.min(getWidth(), getHeight()) / 100f;
            if (s <= 0f) return;
            float cx = getWidth() * 0.5f;
            float cy = getHeight() * 0.5f;
            stroke.setStrokeWidth(3.4f * s);

            // ears
            for (int side = -1; side <= 1; side += 2) {
                canvas.save();
                canvas.translate(cx + side * 22f * s, cy - 34f * s);
                canvas.rotate(side * 12f);
                path.reset();
                path.moveTo(-12f * s, 9f * s);
                path.lineTo(0f, -17f * s);
                path.lineTo(12f * s, 9f * s);
                path.close();
                fill.setColor(side == 1 ? 0xFFEDEAE6 : HOOD);
                canvas.drawPath(path, fill);
                canvas.drawPath(path, stroke);
                canvas.restore();
            }

            // head + hood + stripes
            oval.set(cx - 34f * s, cy - 32f * s, cx + 34f * s, cy + 28f * s);
            fill.setColor(WHITE);
            canvas.drawOval(oval, fill);
            canvas.save();
            Path clip = new Path();
            clip.addOval(oval, Path.Direction.CW);
            canvas.clipPath(clip);
            path.reset();
            path.moveTo(cx - 40f * s, cy - 4f * s);
            path.quadTo(cx - 16f * s, cy + 4f * s, cx, cy - 6f * s);
            path.quadTo(cx + 16f * s, cy - 14f * s, cx + 40f * s, cy - 4f * s);
            path.lineTo(cx + 40f * s, cy - 40f * s);
            path.lineTo(cx - 40f * s, cy - 40f * s);
            path.close();
            fill.setColor(HOOD);
            canvas.drawPath(path, fill);
            fill.setColor(STRIPE);
            for (int i = 0; i < 3; i++) {
                float sx = cx + (-14f + i * 11f) * s;
                oval.set(sx, cy - 34f * s, sx + 6f * s, cy - 10f * s);
                canvas.drawOval(oval, fill);
            }
            canvas.restore();

            // eyes, nose, whiskers
            fill.setColor(OUTLINE);
            canvas.drawOval(new RectF(cx - 21f * s, cy - 6f * s, cx - 8f * s, cy + 4f * s), fill);
            canvas.drawOval(new RectF(cx + 8f * s, cy - 6f * s, cx + 21f * s, cy + 4f * s), fill);
            fill.setColor(NOSE);
            path.reset();
            path.moveTo(cx - 4f * s, cy + 9f * s);
            path.lineTo(cx + 4f * s, cy + 9f * s);
            path.lineTo(cx, cy + 15f * s);
            path.close();
            canvas.drawPath(path, fill);
            stroke.setStrokeWidth(2.6f * s);
            for (int side = -1; side <= 1; side += 2) {
                path.reset();
                path.moveTo(cx + side * 18f * s, cy + 12f * s);
                path.lineTo(cx + side * 42f * s, cy + 5f * s);
                path.moveTo(cx + side * 18f * s, cy + 17f * s);
                path.lineTo(cx + side * 42f * s, cy + 21f * s);
                canvas.drawPath(path, stroke);
            }

            // gripping paws
            fill.setColor(0xFFFAF8F5);
            stroke.setStrokeWidth(3.2f * s);
            for (int side = -1; side <= 1; side += 2) {
                oval.set(cx + side * 30f * s - 8f * s, cy + 22f * s, cx + side * 30f * s + 8f * s, cy + 38f * s);
                canvas.drawOval(oval, fill);
                canvas.drawOval(oval, stroke);
            }
        }
    }
}
