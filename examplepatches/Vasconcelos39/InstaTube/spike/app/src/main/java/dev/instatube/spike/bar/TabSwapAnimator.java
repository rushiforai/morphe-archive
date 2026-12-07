package dev.instatube.spike.bar;

import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * Animação da troca de ícone + rótulo de uma aba (~300 ms no total):
 * o ícone gira de lado até sumir (metade), troca, e volta girando.
 * O rótulo faz um crossfade junto.
 */
public final class TabSwapAnimator {

    private static final long HALF_MS = 150;

    private TabSwapAnimator() {
    }

    public static void swap(ImageView icon, TextView label, Drawable newIcon, CharSequence newLabel) {
        icon.animate().cancel();
        label.animate().cancel();

        icon.animate()
                .rotationY(90f)
                .alpha(0f)
                .setDuration(HALF_MS)
                .setInterpolator(new AccelerateInterpolator())
                .withEndAction(() -> {
                    icon.setImageDrawable(newIcon);
                    icon.setRotationY(-90f);
                    icon.animate()
                            .rotationY(0f)
                            .alpha(1f)
                            .setDuration(HALF_MS)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                })
                .start();

        label.animate()
                .alpha(0f)
                .setDuration(HALF_MS)
                .withEndAction(() -> {
                    label.setText(newLabel);
                    label.animate().alpha(1f).setDuration(HALF_MS).start();
                })
                .start();
    }

    /** Vibração curta para confirmar a troca de modo. */
    public static void confirmHaptic(View view) {
        int effect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? HapticFeedbackConstants.CONFIRM
                : HapticFeedbackConstants.LONG_PRESS;
        view.performHapticFeedback(effect);
    }
}
