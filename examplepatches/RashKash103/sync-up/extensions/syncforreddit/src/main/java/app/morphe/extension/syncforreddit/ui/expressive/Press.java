package app.morphe.extension.syncforreddit.ui.expressive;

import android.view.View;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Icon buttons that change shape as they are pressed: a round state layer that squeezes toward a
 * rounded square under the finger and springs back, as Material 3 Expressive's buttons do. The
 * header's buttons, the buttons under a post, and the viewer's.
 */
final class Press {
    private Press() {}

    /** The header's round buttons, and those under a post that are not votes. */
    static final String[] BUTTONS = {
            "menu_search", "menu_sort", "menu_more", "menu_comments_more",
            "holder_card_buttons_save", "holder_card_buttons_more",
    };

    /** The vote arrows, which are pressed this way where they are not a group of their own. */
    static final String[] VOTES = {"holder_card_buttons_up", "holder_card_buttons_down"};

    private static final Map<View, Boolean> worn = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return worn.isEmpty();
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        for (String name : BUTTONS) {
            for (View button : ExpressiveLook.all(root, name)) {
                // An Expressive card draws its own buttons as a connected group, and the two
                // taking turns at one button kept the whole feed redrawing every frame.
                if (Cards.owns(button)) {
                    worn.remove(button);
                    continue;
                }
                press(button, on, dark, density);
            }
        }
        boolean votesAlone = on && !ExpressiveConfig.votes;
        for (String name : VOTES) {
            for (View button : ExpressiveLook.all(root, name)) {
                if (ExpressiveConfig.styled() && ExpressiveConfig.votes) continue;
                press(button, votesAlone, dark, density);
            }
        }
    }

    /** Gives a button its shape, or takes it back. */
    static void press(View button, boolean on, boolean dark, float density) {
        if (!on) {
            if (worn.remove(button) != null) ExpressiveLook.giveBack(button);
            return;
        }
        worn.put(button, Boolean.TRUE);
        ExpressiveLook.wear(button, () -> shape(dark, density, 40));
    }

    /** A round state layer 40dp across, pressed to a rounded square. */
    static Morph shape(boolean dark, float density, float acrossDp) {
        Morph morph = new Morph();
        morph.square = acrossDp * density;
        for (int corner = 0; corner < 4; corner++) {
            morph.rest[corner] = 0.5f;
            morph.chosenRadii[corner] = 0.5f;
            morph.pressed[corner] = 0.2f;
        }
        morph.layer = Colors.stateLayer(dark);
        return morph;
    }
}
