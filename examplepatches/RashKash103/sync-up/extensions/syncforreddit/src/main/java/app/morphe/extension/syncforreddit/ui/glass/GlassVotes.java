package app.morphe.extension.syncforreddit.ui.glass;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.haptics.Haptics;

import com.laurencedawson.reddit_sync.ui.views.buttons.DownvoteButton;
import com.laurencedawson.reddit_sync.ui.views.buttons.UpvoteButton;

/**
 * A vote on a card, shown the moment it is tapped.
 *
 * <p>Sync plays its flash first and only then votes and colors the arrow, so a vote showed
 * a beat after the tap, and the haptic, played as the request went out, came with it. With the
 * glass look the flash is the ripple, and the arrow, the ripple, and the haptic all happen on
 * the tap itself. Sync catches up a moment later and draws what it already shows. Where the
 * vote fails, Sync draws the row again from its own record, which puts the arrow back, and says
 * so itself.
 */
public final class GlassVotes {
    private GlassVotes() {}

    /** What each vote button was last colored for, as Sync last colored it. */
    private static final Map<View, Boolean> voted = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** @return Whether a vote arrow was last colored for a vote. */
    public static boolean isVoted(View button) {
        return Boolean.TRUE.equals(voted.get(button)) || button.isActivated();
    }

    /** Called as Sync colors a vote arrow for a vote, or for none. */
    public static void colored(View button, boolean on) {
        if (button != null) voted.put(button, on);
    }

    /** Called the moment a button on a card is tapped, before Sync plays its flash. */
    public static void tapped(View button) {
        try {
            if (!(button instanceof ImageButton)) return;
            boolean glass = GlassLook.isWatching() && GlassConfig.on && GlassConfig.feed;
            boolean up = button instanceof UpvoteButton;
            boolean down = button instanceof DownvoteButton;
            // Expressive's vote halves show the vote on the tap as well: Sync says it only once
            // its own animation of the arrow is over, a moment the half sat unfilled.
            boolean expressive = (up || down) && expressiveVotes();
            if (!glass && !expressive) return;
            if (!up && !down) {
                listTapped(button);
                return;
            }
            boolean on = !Boolean.TRUE.equals(voted.get(button));
            color(button, on);
            if (on) {
                // A vote one way takes back a vote the other.
                View other = partner(button, up);
                if (other != null) color(other, false);
            }
            if (!glass) return;
            Haptics.ahead(button, on ? (up ? Haptics.RISE : Haptics.FALL) : Haptics.TOGGLE_OFF);
            GlassLook.rippleFrom(button);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not show a vote early: " + ex);
        }
    }

    /**
     * A vote from the buttons that open under a row in List, Compact, and Smaller cards. Sync
     * folds them away at once and draws the vote when Reddit answers, so what is shown on the
     * tap is the ripple and the haptic. Whether it is a vote or one taken back is read off the
     * arrow, which Sync colors while voted.
     */
    private static void listTapped(View button) {
        String name;
        try {
            name = button.getResources().getResourceEntryName(button.getId());
        } catch (Throwable ex) {
            return;
        }
        boolean up = "holder_list_upvote".equals(name);
        boolean down = "holder_list_downupvote".equals(name);
        if (!up && !down) return;
        boolean on = !GlassLook.isColorful(button);
        Haptics.ahead(button, on ? (up ? Haptics.RISE : Haptics.FALL) : Haptics.TOGGLE_OFF);
        GlassLook.rippleFrom(button, on ? (up ? 0xFFFF7500 : 0xFF8A94FF) : 0);
    }

    private static boolean expressiveVotes() {
        try {
            return app.morphe.extension.syncforreddit.ui.expressive.ExpressiveConfig.votesOn();
        } catch (Throwable ex) {
            return false;
        }
    }

    private static void color(View button, boolean on) {
        if (button instanceof UpvoteButton) ((UpvoteButton) button).f(on);
        else if (button instanceof DownvoteButton) ((DownvoteButton) button).f(on);
        voted.put(button, on);
        button.setActivated(on);
    }

    private static View partner(View button, boolean up) {
        if (!(button.getParent() instanceof ViewGroup)) return null;
        ViewGroup row = (ViewGroup) button.getParent();
        for (int at = 0; at < row.getChildCount(); at++) {
            View child = row.getChildAt(at);
            if (up ? child instanceof DownvoteButton : child instanceof UpvoteButton) return child;
        }
        return null;
    }
}
