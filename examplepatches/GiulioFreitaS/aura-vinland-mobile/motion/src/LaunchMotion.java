package app.aura.launch;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.PathInterpolator;

public final class LaunchMotion implements Application.ActivityLifecycleCallbacks {
    private static final long DURATION_MS = 450;
    private static final long FIRST_FRAME_TIMEOUT_MS = 1200;

    private static boolean prepared;

    private final Activity activity;
    private final Runnable timeout = this::finish;
    private View host;
    private ViewTreeObserver observer;
    private ViewTreeObserver.OnPreDrawListener preDraw;
    private ValueAnimator animation;
    private Reflection reflection;
    private View miniPlayer;
    private float baseTranslation;
    private float expectedTranslation;
    private boolean stopped;

    private LaunchMotion(Activity activity) {
        this.activity = activity;
    }

    public static void prepare(Activity activity) {
        if (prepared) return;
        prepared = true;
        Intent intent = activity.getIntent();
        if (intent == null || !Intent.ACTION_MAIN.equals(intent.getAction())
                || !ValueAnimator.areAnimatorsEnabled()) return;
        activity.getApplication().registerActivityLifecycleCallbacks(new LaunchMotion(activity));
    }

    @Override public void onActivityResumed(Activity resumed) {
        if (resumed != activity || host != null) return;
        host = activity.findViewById(android.R.id.content);
        if (host == null) {
            finish();
            return;
        }

        int mainId = resourceId("main_content");
        int playerId = resourceId("now_playing_bar_layout");
        if (mainId == 0) {
            finish();
            return;
        }
        observer = host.getViewTreeObserver();
        preDraw = () -> {
            View content = host.findViewById(mainId);
            if (host.isShown() && host.getWidth() > 0 && host.getHeight() > 0
                    && content instanceof ViewGroup && content.isShown()
                    && content.getWidth() > 0 && content.getHeight() > 0
                    && ((ViewGroup) content).getChildCount() > 0) {
                removeListener();
                if (ValueAnimator.areAnimatorsEnabled()) animate(content, playerId);
                else finish();
            }
            return true;
        };
        observer.addOnPreDrawListener(preDraw);
        host.postDelayed(timeout, FIRST_FRAME_TIMEOUT_MS);
    }

    private int resourceId(String name) {
        return activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    private void animate(View content, int playerId) {
        host.removeCallbacks(timeout);
        reflection = new Reflection();
        int[] hostPosition = new int[2];
        int[] contentPosition = new int[2];
        host.getLocationInWindow(hostPosition);
        content.getLocationInWindow(contentPosition);
        int left = contentPosition[0] - hostPosition[0];
        int top = contentPosition[1] - hostPosition[1];
        reflection.setBounds(left, top, left + content.getWidth(), top + content.getHeight());
        host.getOverlay().add(reflection);

        float lift = 6 * host.getResources().getDisplayMetrics().density;
        View candidate = playerId == 0 ? null : host.findViewById(playerId);
        if (candidate != null && candidate.isShown() && candidate.getHeight() > 0) {
            miniPlayer = candidate;
            baseTranslation = expectedTranslation = candidate.getTranslationY();
        }
        animation = ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(DURATION_MS);
        animation.setInterpolator(new PathInterpolator(0.18f, 0.72f, 0.28f, 1f));
        animation.addUpdateListener(frame -> {
            float progress = (float) frame.getAnimatedValue();
            reflection.update(progress);
            if (miniPlayer != null) {
                if (miniPlayer.getTranslationY() != expectedTranslation) {
                    // Spotify started its own movement. Let it take over the view.
                    miniPlayer = null;
                } else {
                    expectedTranslation = baseTranslation + lift * (1 - progress);
                    miniPlayer.setTranslationY(expectedTranslation);
                }
            }
        });
        animation.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator ended) {
                finish();
            }
        });
        animation.start();
    }

    private void removeListener() {
        if (preDraw == null) return;
        ViewTreeObserver current = observer.isAlive() ? observer : host.getViewTreeObserver();
        if (current.isAlive()) current.removeOnPreDrawListener(preDraw);
        preDraw = null;
    }

    private void finish() {
        if (stopped) return;
        stopped = true;
        activity.getApplication().unregisterActivityLifecycleCallbacks(this);
        if (host == null) return;
        host.removeCallbacks(timeout);
        removeListener();
        if (animation != null) {
            animation.removeAllListeners();
            animation.removeAllUpdateListeners();
            animation.cancel();
        }
        if (reflection != null) host.getOverlay().remove(reflection);
        if (miniPlayer != null && miniPlayer.getTranslationY() == expectedTranslation) {
            miniPlayer.setTranslationY(baseTranslation);
        }
    }

    @Override public void onActivityPaused(Activity paused) {
        if (paused == activity) finish();
    }

    @Override public void onActivityDestroyed(Activity destroyed) {
        if (destroyed == activity) finish();
    }

    @Override public void onActivityCreated(Activity created, Bundle state) {}
    @Override public void onActivityStarted(Activity started) {}
    @Override public void onActivityStopped(Activity stoppedActivity) {}
    @Override public void onActivitySaveInstanceState(Activity saved, Bundle state) {}

    private static final class Reflection extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix shift = new Matrix();
        private Shader shader;
        private float position;

        @Override protected void onBoundsChange(Rect bounds) {
            shader = new LinearGradient(0, 0, Math.max(1, bounds.width()) * 0.5f,
                    Math.max(1, bounds.height()) * 0.12f,
                    new int[] {0x00F4D394, 0x32F4D394, 0x00F4D394},
                    new float[] {0f, 0.48f, 1f}, Shader.TileMode.CLAMP);
            paint.setShader(shader);
        }

        void update(float progress) {
            position = progress;
            invalidateSelf();
        }

        @Override public void draw(Canvas canvas) {
            if (shader == null) return;
            Rect bounds = getBounds();
            shift.setTranslate(bounds.left + bounds.width() * (1.7f * position - 0.60f), bounds.top);
            shader.setLocalMatrix(shift);
            canvas.drawRect(bounds, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
