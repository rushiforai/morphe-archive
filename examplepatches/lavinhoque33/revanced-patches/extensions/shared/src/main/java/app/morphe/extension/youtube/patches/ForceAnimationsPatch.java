/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3872
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-10-24
 * Modified by lavinhoque33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import android.animation.ValueAnimator;
import android.widget.PopupWindow;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.patches.glassmenus.FloatingMenuEntrance;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public final class ForceAnimationsPatch {

    /**
     * The stock animation styles of reusable popups while this patch supplies their exit animation.
     */
    private static final Map<PopupWindow, Integer> originalPopupAnimationStyles = new WeakHashMap<>();

    private static int floatingMenuAnimationStyle;

    public enum AnimationsMode {
        /**
         * The server decides.
         */
        DEFAULT(null),
        ALWAYS_ON("ANIMATION_DECISION_ON"),
        ALWAYS_OFF("ANIMATION_DECISION_OFF");

        /**
         * Name of the YouTube animation decision this mode uses.
         */
        @Nullable
        private final String decisionName;

        /**
         * The YouTube animation decision constant, looked up on first use.
         */
        @Nullable
        private Enum<?> decision;
        private boolean decisionLookedUp;

        AnimationsMode(@Nullable String decisionName) {
            this.decisionName = decisionName;
        }

        /**
         * @param anyDecision Any constant of the YouTube animation decision enum.
         * @return The decision of this mode, or null to keep the decision of the server.
         */
        @Nullable
        private synchronized Enum<?> getDecision(Enum<?> anyDecision) {
            if (decisionName != null && !decisionLookedUp) {
                decisionLookedUp = true;
                try {
                    for (Object constant : anyDecision.getDeclaringClass().getEnumConstants()) {
                        if (decisionName.equals(((Enum<?>) constant).name())) {
                            decision = (Enum<?>) constant;
                            break;
                        }
                    }

                    if (decision == null) {
                        Logger.printException(() -> "Animation decision not found: " + decisionName);
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "getDecision failure", ex);
                }
            }

            return decision;
        }
    }

    /**
     * Injection point.
     * <p>
     * Decision of YouTube's adaptive animation hints for an animation category, such as the
     * watch transitions, the page transitions or the animated images. The server can throttle
     * or turn off each category, and then the app skips its animations.
     *
     * @param decision The animation decision enum constant.
     */
    public static Object getAnimationDecision(Object decision) {
        AnimationsMode mode = Settings.FORCE_ANIMATIONS.get();
        if (mode == AnimationsMode.DEFAULT || !(decision instanceof Enum<?> original)) {
            return decision;
        }

        Enum<?> forced = mode.getDecision(original);
        return forced != null ? forced : decision;
    }

    /**
     * Injection point.
     * <p>
     * A/B tests that make some animations, such as the page transitions,
     * use their animations without asking for the animation decision.
     */
    public static boolean useAnimationDecision(boolean original) {
        return original || Settings.FORCE_ANIMATIONS.get() != AnimationsMode.DEFAULT;
    }

    /**
     * Whether the floating menus fade and zoom. Only when the animations are always on, and not while the system
     * has its animations turned off (the reduced motion setting), which the animators of the app follow as well.
     */
    static boolean animatesFloatingMenus(AnimationsMode mode, boolean animatorsEnabled) {
        return mode == AnimationsMode.ALWAYS_ON && animatorsEnabled;
    }

    /**
     * Injection point.
     * <p>
     * Called right before the popup window of a floating menu is shown, such as the menu of a feed video on a tablet.
     * The menu has no animation of its own. When the animations are always on, the popup gets the exit animation of
     * the system window animation, and a popup that the app keeps gets its stock animation back otherwise.
     */
    public static void setFloatingMenuAnimation(PopupWindow popup) {
        try {
            if (animatesFloatingMenus(Settings.FORCE_ANIMATIONS.get(), ValueAnimator.areAnimatorsEnabled())) {
                if (floatingMenuAnimationStyle == 0) {
                    floatingMenuAnimationStyle = Utils.getResourceIdentifierOrThrow(
                            "morphe_floating_menu_animation", "style");
                }

                final int currentStyle = popup.getAnimationStyle();
                if (currentStyle != floatingMenuAnimationStyle) {
                    originalPopupAnimationStyles.put(popup, currentStyle);
                    popup.setAnimationStyle(floatingMenuAnimationStyle);
                }
            } else {
                final Integer originalStyle = originalPopupAnimationStyles.remove(popup);
                if (originalStyle != null && popup.getAnimationStyle() == floatingMenuAnimationStyle) {
                    popup.setAnimationStyle(originalStyle);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setFloatingMenuAnimation failure", ex);
        }
    }

    /**
     * Injection point.
     * <p>
     * Called right after the popup window of a floating menu was shown. The menu fades and zooms in, in step with
     * its glass blur when it has one.
     */
    public static void onFloatingMenuShown(PopupWindow popup) {
        if (originalPopupAnimationStyles.containsKey(popup)) {
            FloatingMenuEntrance.arm(popup);
        }
    }
}
