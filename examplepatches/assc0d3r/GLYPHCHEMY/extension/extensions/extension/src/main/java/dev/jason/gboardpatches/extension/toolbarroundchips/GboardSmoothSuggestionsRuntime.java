package dev.jason.gboardpatches.extension.toolbarroundchips;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;

/**
 * Adds selectable Keys Cafe-inspired GPU micro-animations (Soft wave, Bounce, Shrink pop,
 * Zoom pop, Wobble tilt, Slide wave) when suggestion words update in Gboard's top strip.
 * Zero layout mutations and zero touch interception.
 */
public final class GboardSmoothSuggestionsRuntime {
    static final long ANIMATION_DURATION_MS = 290L;
    static final long STAGGER_STEP_MS = 30L;
    static final float START_ALPHA = 0.0f;
    static final float START_SCALE = 0.86f;
    static final float SLIDE_DP = 2.0f;

    private static final int TAG_LAST_CANDIDATE_TEXT = 0x7A4B1901;
    private static volatile Interpolator iosSpring;
    private static final OvershootInterpolator SPRING_BOUNCE = new OvershootInterpolator(2.2f);
    private static final OvershootInterpolator SPRING_POP = new OvershootInterpolator(2.4f);

    private GboardSmoothSuggestionsRuntime() {
    }

    private static Interpolator iosSpring() {
        Interpolator cached = iosSpring;
        if (cached == null) {
            cached = new PathInterpolator(0.16f, 1.0f, 0.28f, 1.0f);
            iosSpring = cached;
        }
        return cached;
    }

    public static void afterSoftKeyBind(View softKeyView) {
        if (softKeyView == null) {
            return;
        }
        try {
            if (!GboardPatchesFeatureAvailability.hasFeature(
                    softKeyView.getContext(),
                    GboardPatchesFeatureAvailability.FEATURE_SMOOTH_SUGGESTIONS)) {
                resetState(softKeyView);
                return;
            }
            if (!isCandidateView(softKeyView)) {
                return;
            }
            if (!GboardToolbarRoundChipsSettings.isSmoothSuggestionsEnabled(softKeyView.getContext())) {
                resetState(softKeyView);
                return;
            }
            String text = extractCandidateText(softKeyView);
            Object previous = softKeyView.getTag(TAG_LAST_CANDIDATE_TEXT);
            if (text == null || text.isEmpty()) {
                softKeyView.setTag(TAG_LAST_CANDIDATE_TEXT, null);
                resetState(softKeyView);
                return;
            }
            if (text.equals(previous)) {
                return;
            }
            softKeyView.setTag(TAG_LAST_CANDIDATE_TEXT, text);
            if (!softKeyView.isAttachedToWindow() || softKeyView.getWidth() <= 0) {
                return;
            }

            int style = GboardToolbarRoundChipsSettings.getSmoothSuggestionsStyle(softKeyView.getContext());
            int slotIdx = resolveSlotIndex(softKeyView);
            long delayMs = Math.min(slotIdx, 3) * STAGGER_STEP_MS;
            float density = softKeyView.getResources().getDisplayMetrics().density;

            softKeyView.animate().cancel();
            softKeyView.setPivotX(softKeyView.getWidth() * 0.5f);
            softKeyView.setPivotY(softKeyView.getHeight() * 0.6f);
            // Reset all transform channels cleanly before applying the chosen style
            softKeyView.setAlpha(1f);
            softKeyView.setScaleX(1f);
            softKeyView.setScaleY(1f);
            softKeyView.setTranslationX(0f);
            softKeyView.setTranslationY(0f);
            softKeyView.setRotation(0f);

            switch (style) {
                case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_BOUNCE:
                    softKeyView.setAlpha(0.25f);
                    softKeyView.setTranslationY(-8.5f * density);
                    softKeyView.setScaleX(1.08f);
                    softKeyView.setScaleY(1.08f);
                    softKeyView.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setStartDelay(delayMs)
                            .setDuration(300L)
                            .setInterpolator(SPRING_BOUNCE)
                            .start();
                    break;
                case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SHRINK:
                    softKeyView.setAlpha(0.20f);
                    softKeyView.setScaleX(0.72f);
                    softKeyView.setScaleY(0.72f);
                    softKeyView.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setStartDelay(delayMs)
                            .setDuration(290L)
                            .setInterpolator(SPRING_POP)
                            .start();
                    break;
                case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_GROW:
                    softKeyView.setAlpha(0.20f);
                    softKeyView.setScaleX(1.22f);
                    softKeyView.setScaleY(1.22f);
                    softKeyView.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setStartDelay(delayMs)
                            .setDuration(290L)
                            .setInterpolator(SPRING_BOUNCE)
                            .start();
                    break;
                case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_TILT: {
                    float angle = (slotIdx % 2 == 0) ? -9f : 9f;
                    softKeyView.setAlpha(0.25f);
                    softKeyView.setRotation(angle);
                    softKeyView.setScaleX(0.88f);
                    softKeyView.setScaleY(0.88f);
                    softKeyView.animate()
                            .alpha(1f)
                            .rotation(0f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setStartDelay(delayMs)
                            .setDuration(310L)
                            .setInterpolator(SPRING_POP)
                            .start();
                    break;
                }
                case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SLIDE:
                    softKeyView.setAlpha(0f);
                    softKeyView.setTranslationX(10f * density);
                    softKeyView.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .setStartDelay(delayMs)
                            .setDuration(290L)
                            .setInterpolator(iosSpring())
                            .start();
                    break;
                case GboardToolbarRoundChipsSettings.SUGGESTION_STYLE_SOFT_WAVE:
                default:
                    softKeyView.setAlpha(START_ALPHA);
                    softKeyView.setScaleX(START_SCALE);
                    softKeyView.setScaleY(START_SCALE);
                    softKeyView.setTranslationY(SLIDE_DP * density);
                    softKeyView.animate()
                            .alpha(1f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .translationY(0f)
                            .setStartDelay(delayMs)
                            .setDuration(ANIMATION_DURATION_MS)
                            .setInterpolator(iosSpring())
                            .start();
                    break;
            }
        } catch (Throwable ignored) {
            // Never disrupt candidate binding or typing latency.
        }
    }

    private static int resolveSlotIndex(View view) {
        if (view.getParent() instanceof ViewGroup parent) {
            int idx = parent.indexOfChild(view);
            if (idx > 0) {
                return idx;
            }
        }
        return 0;
    }

    public static boolean isCandidateView(View view) {
        if (hasCandidateTag(view.getTag())) {
            return true;
        }
        ViewParent parent = view.getParent();
        for (int depth = 0; depth < 3 && parent instanceof View parentView; depth++) {
            if (hasCandidateTag(parentView.getTag())) {
                return true;
            }
            String cls = parentView.getClass().getSimpleName();
            if (cls != null && cls.contains("Candidate")) {
                return true;
            }
            parent = parentView.getParent();
        }
        return false;
    }

    static boolean hasCandidateTag(Object tag) {
        if (!(tag instanceof String s)) {
            return false;
        }
        return s.contains(".for-candidate-key") || s.contains(".candidates-area");
    }

    private static String extractCandidateText(View view) {
        if (view instanceof TextView tv && tv.getVisibility() == View.VISIBLE) {
            CharSequence cs = tv.getText();
            if (cs != null && cs.length() > 0) {
                return cs.toString();
            }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                String found = extractCandidateText(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void resetState(View view) {
        if (view.getAlpha() < 0.99f || view.getScaleX() < 0.99f
                || view.getTranslationY() != 0f || view.getTranslationX() != 0f
                || view.getRotation() != 0f) {
            view.animate().cancel();
            view.setAlpha(1f);
            view.setScaleX(1f);
            view.setScaleY(1f);
            view.setTranslationX(0f);
            view.setTranslationY(0f);
            view.setRotation(0f);
        }
    }
}
