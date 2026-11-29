package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.view.View;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G5. Twitch's Android screens offer Bits in a few views: the Bits button and picker by the chat's
 * input, the spending trays, and the buttons to buy them. While the switch is on, those views stay hidden
 * after each layout. A view found by its resource name, so a view Twitch removes is simply not there.
 */
public final class Bits {
    private static final int FEATURE = Features.INTERFACE_HIDE_BITS;
    /** The views that offer Bits, by resource name. */
    static final String[] VIEWS = {"bits_button", "bit_picker", "bits_picker", "bits_spending_container", "one_chat_bits_spending_view_container",
            "one_chat_bits_spend_progress", "bits_spend_progress", "promo_bits_button", "buy_bits_button", "chat_bits_container"};
    private static int[] ids;

    private Bits() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, Bits::hide);
    }

    static void hide(Activity activity, View decor) {
        try {
            if (!on()) return;
            for (int id : ids(activity)) {
                View view = decor.findViewById(id);
                if (view != null && view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** The ids of [VIEWS] in the app (0 for a name it doesn't have is left out), found once. */
    static synchronized int[] ids(Activity activity) {
        if (ids != null) return ids;
        int[] found = new int[VIEWS.length];
        int count = 0;
        for (String name : VIEWS) {
            int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
            if (id != 0) found[count++] = id;
        }
        ids = java.util.Arrays.copyOf(found, count);
        return ids;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
