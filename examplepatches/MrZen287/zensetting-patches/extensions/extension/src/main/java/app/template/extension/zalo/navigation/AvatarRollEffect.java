package app.template.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.lang.ref.WeakReference;
import java.util.Random;
import java.util.WeakHashMap;

/**
 * Plays the chat-header avatar's little routine once per screen: it shakes hard, rolls off to the left until it
 * vanishes, then pops back in small-and-faint, growing and solidifying.
 *
 * <p>Timing mirrors the demo approved on device: 0.30-1.10s shake, 1.10-1.92s uniform roll to the left, a short
 * gap, 2.02-2.55s reappearance, then the properties are restored. The run is scheduled at a random moment between
 * 30 and 120 seconds after the avatar appears, at most once per avatar view.
 */
final class AvatarRollEffect {
    private AvatarRollEffect() { }

    private static final long MIN_DELAY_MS = 30_000L;
    private static final long MAX_DELAY_MS = 120_000L;
    private static final long DURATION_MS = 2_600L;

    /** Avatar views that already have (or had) their one shot, so recycled headers can still get theirs. */
    private static final WeakHashMap<View, Boolean> DONE = new WeakHashMap<>();
    private static final Random RANDOM = new Random();

    static void maybeSchedule(View avatar) {
        if (avatar == null || DONE.containsKey(avatar)) return;
        DONE.put(avatar, Boolean.TRUE);
        WeakReference<View> ref = new WeakReference<>(avatar);
        avatar.postDelayed(() -> {
            View view = ref.get();
            if (view == null || !view.isAttachedToWindow() || !view.isShown()) return;
            play(view);
        }, MIN_DELAY_MS + (long) (RANDOM.nextDouble() * (MAX_DELAY_MS - MIN_DELAY_MS)));
    }

    private static void play(View avatar) {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        float density = avatar.getResources().getDisplayMetrics().density;
        float radius = Math.max(1f, avatar.getWidth() * 0.5f);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(DURATION_MS);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            float seconds = (float) animation.getAnimatedValue() * (DURATION_MS / 1000f);
            apply(avatar, seconds, density, radius);
        });
        animator.addListener(new android.animation.AnimatorListenerAdapter() {
            private boolean restored;

            @Override public void onAnimationEnd(android.animation.Animator animation) {
                restore();
            }

            @Override public void onAnimationCancel(android.animation.Animator animation) {
                restore();
            }

            private void restore() {
                if (restored) return;
                restored = true;
                avatar.setTranslationX(0f);
                avatar.setTranslationY(0f);
                avatar.setRotation(0f);
                avatar.setScaleX(1f);
                avatar.setScaleY(1f);
                avatar.setAlpha(1f);
            }
        });
        animator.start();
    }

    /** Maps one moment of the routine onto the avatar's transform, phase by phase. */
    private static void apply(View avatar, float seconds, float density, float radius) {
        if (seconds < 0.30f) {
            avatar.setTranslationX(0f);
            avatar.setTranslationY(0f);
            avatar.setRotation(0f);
            avatar.setScaleX(1f);
            avatar.setScaleY(1f);
            avatar.setAlpha(1f);
            return;
        }

        if (seconds < 1.10f) {                                   // violent shake
            float u = (seconds - 0.30f) / 0.80f;
            float envelope = (float) Math.pow(Math.sin(u * Math.PI), 0.7);
            float phase = seconds - 0.30f;
            avatar.setTranslationX(11f * density * envelope * (float) Math.sin(phase * 58f));
            avatar.setTranslationY(8f * density * envelope * (float) Math.cos(phase * 48f));
            avatar.setRotation(19f * envelope * (float) Math.sin(phase * 62f));
            float pulse = 1f + 0.07f * (float) Math.sin(phase * 46f);
            avatar.setScaleX(pulse);
            avatar.setScaleY(pulse);
            avatar.setAlpha(1f);
            return;
        }

        if (seconds < 1.92f) {                                   // uniform roll to the left
            float k = (seconds - 1.10f) / 0.82f;
            float travel = 268f * density * k;
            avatar.setTranslationX(-travel);
            avatar.setTranslationY(0f);
            avatar.setRotation(-(float) Math.toDegrees(travel / (radius * 0.62f)));
            avatar.setScaleX(1f);
            avatar.setScaleY(1f);
            float fade = k <= 0.78f ? 0f : (k - 0.78f) / 0.22f;
            avatar.setAlpha(Math.max(0f, 1f - fade * fade));
            return;
        }

        if (seconds < 2.02f) {                                   // gone
            avatar.setAlpha(0f);
            return;
        }

        float k = Math.min(1f, (seconds - 2.02f) / 0.53f);       // pops back: small -> full, faint -> solid
        float overshoot;
        float c = 2.4f;
        overshoot = 1f + (c + 1f) * (float) Math.pow(k - 1f, 3) + c * (float) Math.pow(k - 1f, 2);
        float scale = 0.18f + 0.82f * overshoot;
        float alpha = Math.min(1f, (seconds - 2.02f) / 0.36f);
        avatar.setTranslationX(0f);
        avatar.setTranslationY(0f);
        avatar.setRotation(10f * (1f - k));
        avatar.setScaleX(scale);
        avatar.setScaleY(scale);
        avatar.setAlpha(alpha * alpha * (3f - 2f * alpha));
    }
}
