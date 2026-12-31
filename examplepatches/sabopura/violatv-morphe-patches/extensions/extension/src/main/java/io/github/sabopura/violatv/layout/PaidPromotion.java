package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.view.View;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * While a stream says it is sponsored, Twitch shows "Includes Paid Promotion" on or below the player, and as a
 * label among the stream's (or video's) details. While the switch is on, the banner stays hidden after each layout,
 * found by resource name or React Native testID. It comes back once the switch is off. The label is drawn from the
 * stream's model as the details are drawn: the part "Paid promotion in the details" (no switch of its own, as it needs
 * a place in Twitch's code) has the model say the stream is not sponsored where the details read it, so it follows the
 * switch from the next stream opened.
 */
public final class PaidPromotion {
    private static final int FEATURE = Features.INTERFACE_HIDE_PAID_PROMOTION;
    private static final int LABEL = Features.INTERFACE_HIDE_PAID_PROMOTION_LABEL;
    static final NamedViews BANNER = new NamedViews("sponsored_streams_container")
            .testIds("player-controls-branded-content-disclosure");

    private PaidPromotion() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, PaidPromotion::hide);
    }

    static void hide(Activity activity, View decor) {
        try {
            BANNER.look(activity, decor, on());
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            BANNER.putBack();
        }
    }

    /**
     * Hook (ReplaceReturn of the stream's and the video's model's reads of whether it is sponsored, which only the
     * details read): not sponsored while the switch is on.
     */
    public static Boolean label(Boolean sponsored) {
        try {
            return Boolean.TRUE.equals(sponsored) && on() && !Guard.failed(LABEL) ? Boolean.FALSE : sponsored;
        } catch (Throwable error) {
            Guard.failed(LABEL, error);
            return sponsored;
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
