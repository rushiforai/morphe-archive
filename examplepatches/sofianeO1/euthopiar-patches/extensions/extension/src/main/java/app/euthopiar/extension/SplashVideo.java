package app.euthopiar.extension;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.Animatable2;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

/**
 * Plays the custom intro animation (animated WebP) on top of the app at a cold start.
 * The original launch animation keeps running underneath, hidden by the intro.
 */
@SuppressWarnings("unused")
public final class SplashVideo {

    private static final String ANIMATION_RESOURCE = "euth_splash_anim";
    private static final long SAFETY_TIMEOUT_MS = 6000L;
    private static final long FADE_MS = 250L;

    private static boolean shownInProcess;

    private SplashVideo() {
    }

    /**
     * Called at the end of MainActivity.onCreate.
     */
    public static void show(Activity activity, Bundle savedInstanceState) {
        try {
            if (shownInProcess || savedInstanceState != null) return;
            shownInProcess = true;

            int id = activity.getResources().getIdentifier(ANIMATION_RESOURCE, "raw", activity.getPackageName());
            if (id == 0) return;

            Drawable drawable = ImageDecoder.decodeDrawable(
                    ImageDecoder.createSource(activity.getResources(), id)
            );
            if (!(drawable instanceof AnimatedImageDrawable)) return;
            final AnimatedImageDrawable animation = (AnimatedImageDrawable) drawable;
            animation.setRepeatCount(0);

            ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();

            final FrameLayout overlay = new FrameLayout(activity);
            overlay.setBackgroundColor(Color.BLACK);
            overlay.setClickable(true); // Blocks touches while the intro plays.

            ImageView image = new ImageView(activity);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageDrawable(animation);
            overlay.addView(image, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            decor.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            final Handler handler = new Handler(Looper.getMainLooper());
            final boolean[] dismissed = {false};
            final Runnable dismiss = () -> {
                if (dismissed[0]) return;
                dismissed[0] = true;
                overlay.animate()
                        .alpha(0f)
                        .setDuration(FADE_MS)
                        .withEndAction(() -> {
                            animation.stop();
                            ViewGroup parent = (ViewGroup) overlay.getParent();
                            if (parent != null) parent.removeView(overlay);
                        })
                        .start();
            };

            animation.registerAnimationCallback(new Animatable2.AnimationCallback() {
                @Override
                public void onAnimationEnd(Drawable d) {
                    handler.post(dismiss);
                }
            });
            animation.start();

            // Never keep the app covered if the animation stalls.
            handler.postDelayed(dismiss, SAFETY_TIMEOUT_MS);
        } catch (Throwable ignored) {
            // Never break the app start because of the intro.
        }
    }
}
