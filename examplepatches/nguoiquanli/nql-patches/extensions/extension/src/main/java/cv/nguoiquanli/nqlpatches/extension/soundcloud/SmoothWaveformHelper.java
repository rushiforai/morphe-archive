package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.animation.ObjectAnimator;
import android.provider.Settings;
import android.view.View;

@SuppressWarnings("unused")
public final class SmoothWaveformHelper {

    public static boolean shouldUseSmoothAnimator(View view) {
        if (view == null || view.getContext() == null) return true;
        try {
            float scale = Settings.Global.getFloat(
                    view.getContext().getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f);
            return scale > 0.0f;
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void compensateAnimatorScale(ObjectAnimator anim) {
        if (anim == null) return;
        Object target = anim.getTarget();
        if (!(target instanceof View)) return;

        long rawDuration = anim.getDuration();
        long rawElapsed = anim.getCurrentPlayTime();
        long clampedElapsed = Math.max(0L, Math.min(rawDuration, rawElapsed));

        float scale = 1.0f;
        try {
            scale = Settings.Global.getFloat(
                    ((View) target).getContext().getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f);
        } catch (Throwable ignored) {
        }

        if (scale <= 0.0f) return;
        if (Math.abs(scale - 1.0f) >= 0.01f) {
            anim.setDuration(Math.max(1L, Math.round(rawDuration / scale)));
            anim.setCurrentPlayTime(Math.round(clampedElapsed / scale));
        } else if (clampedElapsed != rawElapsed) {
            anim.setCurrentPlayTime(clampedElapsed);
        }
    }

    private SmoothWaveformHelper() {}
}