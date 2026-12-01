package dev.jason.gboardpatches.extension.toolbarroundchips;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;
import android.widget.TextView;

/**
 * Adds a visible, silky iOS-inspired spring wave animation (220ms, scale 0.86->1.0, 2dp micro-lift,
 * 24ms slot stagger) when suggestion words update in Gboard's top strip.
 */
public final class GboardSmoothSuggestionsRuntime {
    static final long ANIMATION_DURATION_MS = 290L;
    static final long STAGGER_STEP_MS = 30L;
    static final float START_ALPHA = 0.0f;
    static final float START_SCALE = 0.86f;
    static final float SLIDE_DP = 2.0f;

    private static final int TAG_LAST_CANDIDATE_TEXT = 0x7A4B1901;
    private static volatile Interpolator iosSpring;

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
            long delayMs = resolveSlotStaggerMs(softKeyView);
            float slidePx = SLIDE_DP * softKeyView.getResources().getDisplayMetrics().density;
            softKeyView.animate().cancel();
            softKeyView.setPivotX(softKeyView.getWidth() * 0.5f);
            softKeyView.setPivotY(softKeyView.getHeight() * 0.65f);
            softKeyView.setAlpha(START_ALPHA);
            softKeyView.setScaleX(START_SCALE);
            softKeyView.setScaleY(START_SCALE);
            softKeyView.setTranslationY(slidePx);
            softKeyView.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .translationY(0f)
                    .setStartDelay(delayMs)
                    .setDuration(ANIMATION_DURATION_MS)
                    .setInterpolator(iosSpring())
                    .start();
        } catch (Throwable ignored) {
            // Never disrupt candidate binding or typing latency.
        }
    }

    private static long resolveSlotStaggerMs(View view) {
        if (view.getParent() instanceof ViewGroup parent) {
            int idx = parent.indexOfChild(view);
            if (idx > 0) {
                return Math.min(idx, 3) * STAGGER_STEP_MS;
            }
        }
        return 0L;
    }

    static boolean isCandidateView(View view) {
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
        if (view.getAlpha() < 0.99f || view.getScaleX() < 0.99f || view.getTranslationY() != 0f) {
            view.animate().cancel();
            view.setAlpha(1f);
            view.setScaleX(1f);
            view.setScaleY(1f);
            view.setTranslationY(0f);
        }
    }
}
