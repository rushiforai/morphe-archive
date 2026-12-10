package app.template.extension.zalo.messages;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.graphics.drawable.ColorDrawable;
import android.view.View;

/** The surface revealed underneath a Fold transition. */
public final class FoldReveal {
    private static final int ENTRANCE_TAG = 0x7e0f0332;
    private final View view;
    private static final float INITIAL_SCALE = .84f;
    private static final int INITIAL_SHADE_ALPHA = 72;
    private final ColorDrawable shade = new ColorDrawable(0xFF000000);
    private boolean active;
    private android.graphics.RuntimeShader edgeShader;

    public FoldReveal(View view) {
        this.view = view;
    }

    public void update(float progress) {
        if (view == null) return;
        float remaining = 1f - Math.max(0f, Math.min(1f, progress));
        if (android.os.Build.VERSION.SDK_INT >= 33 && view.isHardwareAccelerated()
                && view.getWidth() > 0 && view.getHeight() > 0) {
            if (edgeShader == null) {
                edgeShader = new android.graphics.RuntimeShader(
                    "uniform shader surface; uniform float2 size; uniform float scale; uniform float dark;"
                    + "half4 main(float2 p) { float2 center = size * 0.5;"
                    + "float2 samplePoint = clamp(center + (p - center) / scale,"
                    + "float2(0.5), size - float2(0.5));"
                    + "half4 color = surface.eval(samplePoint);"
                    + "return half4(color.rgb * (1.0 - dark), color.a); }");
            }
            if (active) {
                view.getOverlay().remove(shade);
                active = false;
            }
            edgeShader.setFloatUniform("size", view.getWidth(), view.getHeight());
            edgeShader.setFloatUniform("scale", 1f - (1f - INITIAL_SCALE) * remaining);
            edgeShader.setFloatUniform("dark", (INITIAL_SHADE_ALPHA / 255f) * remaining);
            view.setRenderEffect(android.graphics.RenderEffect.createRuntimeShaderEffect(edgeShader, "surface"));
            return;
        }
        if (!active) {
            view.getOverlay().add(shade);
            active = true;
        }
        shade.setBounds(0, 0, view.getWidth(), view.getHeight());
        shade.setAlpha(Math.round(INITIAL_SHADE_ALPHA * remaining));
    }

    public void clear() {
        if (edgeShader != null) {
            view.setRenderEffect(null);
            edgeShader = null;
        }
        if (active) {
            view.getOverlay().remove(shade);
            active = false;
        }
    }

    public static void cancelEntrance(View view) {
        view.clearAnimation();
        Object running = view.getTag(ENTRANCE_TAG);
        if (running instanceof ValueAnimator) ((ValueAnimator) running).cancel();
    }

    static void animateIn(View view, long duration) {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        Object previous = view.getTag(ENTRANCE_TAG);
        if (previous instanceof ValueAnimator) ((ValueAnimator) previous).cancel();
        FoldReveal reveal = new FoldReveal(view);
        reveal.update(0f);
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(duration);
        animator.addUpdateListener(frame -> reveal.update((Float) frame.getAnimatedValue()));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                reveal.clear();
                if (view.getTag(ENTRANCE_TAG) == animation) view.setTag(ENTRANCE_TAG, null);
            }
        });
        view.setTag(ENTRANCE_TAG, animator);
        animator.start();
    }
}
