package io.github.sabopura.violatv.layout;

import android.app.Activity;
import android.app.Application;
import android.view.View;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature G6. The player's controls carry a Clip button, a Cast button and a Share button. While the switch
 * is on, the ticked ones stay hidden after each layout, found by their resource names (a button Twitch
 * shows again is hidden at the next layout).
 */
public final class PlayerButtons {
    private static final int FEATURE = Features.PLAYBACK_HIDE_BUTTONS;
    /** Each button's resource names: the portrait player's overlay and the other players name Clip and Cast differently. */
    static final String[] CLIP = {"create_clip_button_compose_view", "create_clip_text_button"};
    static final String[] CAST = {"media_route_button", "cast_button"};
    static final String[] SHARE = {"share_button"};

    private PlayerButtons() {
    }

    /** From the app's start (see AppStart): looks at every screen after its layouts. */
    public static void start(Application app) {
        ScreenWatch.add(app, PlayerButtons::hide);
    }

    static void hide(Activity activity, View decor) {
        try {
            if (!on()) return;
            if (Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP)) gone(activity, decor, CLIP);
            if (Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST)) gone(activity, decor, CAST);
            if (Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE)) gone(activity, decor, SHARE);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static void gone(Activity activity, View decor, String[] names) {
        for (String name : names) {
            int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
            View view = id == 0 ? null : decor.findViewById(id);
            if (view != null && view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
