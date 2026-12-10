package app.morphe.extension.syncforreddit.mirrored;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * The chip row on a mirrored account's own profile.
 *
 * <p>A mirrored feed is reached from inside the app now — a tapped mention opens it rather than
 * handing the address to the service itself — so the way out has to be offered somewhere, and
 * the chip
 * row beside <i>About</i> is where a profile keeps the things that are about the profile.
 *
 * <p>The chip is declared in Sync's own layout beside its own, so it costs nothing to find and
 * nothing to build; it is simply hidden on every profile that is not a mirror, which is all of
 * Reddit's.
 *
 * @noinspection unused
 */
public final class MirroredProfile {
    /** The chip's own id, declared where it is used in the layout. */
    private static final String THE_CHIP = "sync_up_instagram_open";

    /**
     * Chips of Sync's own that cannot work on a mirror.
     *
     * <p>All five are Reddit's and are carried on the account rather than on the post, so
     * there is nothing at the other end of any of them — and three are writes, which would be
     * sent to Reddit about a username it has never had. `Trophies` has nothing to list.
     *
     * <p>What stays: `About`, which the interceptor answers; `Share`, which is swapped back for
     * the service's own address on the way out; `Paint user`, which is kept in the per-account
     * settings and so works on any name at all; and the two that choose the section and the
     * order, which are answered elsewhere.
     *
     * <p>Found by what each says, and the words are the layout's own — the app writes no other
     * wording for any of them, so there is no `Unfollow` or `Unblock` to allow for. Checked
     * against the strings of the build rather than assumed.
     */
    private static final String[] CANNOT_WORK = {
            "Message", "Trophies", "Follow", "Friend", "Block",
    };

    private MirroredProfile() {}

    /**
     * Called as the profile's chip row is dressed, with the feed it is about.
     *
     * <p>Injected at the top, because `p1` is overwritten with the section chip's own text a
     * few instructions in — and the row is dressed again on every change of sort, so this runs
     * more than once and must be safe to run more than once.
     *
     * @param group The chip row itself.
     * @param feed  What the row is about, as `user###Overview###&lt;name&gt;###null`.
     */
    public static void settleChips(Object group, @Nullable String feed) {
        try {
            if (!(group instanceof View)) {
                return;
            }
            View row = (View) group;
            View chip = chipIn(row);
            if (chip == null) {
                return;
            }

            String handle = handleOf(feed);
            if (handle == null) {
                chip.setVisibility(View.GONE);
                return;
            }
            chip.setVisibility(View.VISIBLE);
            chip.setOnClickListener(whatever -> open(whatever, handle));
            hideWhatCannotWork(row);
        } catch (Throwable ex) {
            // A profile that will not draw is far worse than one with no way out of it.
            Logger.printInfo(() -> "mirrored: could not settle the profile chips: " + ex);
        }
    }

    /**
     * Takes away the chips that have nothing to reach on a mirror.
     *
     * <p>Each is a chip of Sync's own, so it is found by what it says — the ids on that row are
     * Sync's own too, but a name read off the screen survives a rebuild of the app where an id
     * does not. Only the row's own children are looked at, since every one of them is a chip
     * carrying a single word.
     */
    private static void hideWhatCannotWork(View row) {
        if (!(row instanceof ViewGroup)) {
            return;
        }
        ViewGroup chips = (ViewGroup) row;
        for (int each = 0; each < chips.getChildCount(); each++) {
            View chip = chips.getChildAt(each);
            String says = saidBy(chip);
            if (says == null) {
                continue;
            }
            for (String dead : CANNOT_WORK) {
                if (dead.equalsIgnoreCase(says)) {
                    chip.setVisibility(View.GONE);
                    break;
                }
            }
        }
    }

    /** @return What a chip reads, taken from the first words inside it. */
    @Nullable
    private static String saidBy(View chip) {
        if (chip instanceof TextView) {
            CharSequence said = ((TextView) chip).getText();
            return said == null ? null : said.toString().trim();
        }
        if (!(chip instanceof ViewGroup)) {
            return null;
        }
        ViewGroup group = (ViewGroup) chip;
        for (int each = 0; each < group.getChildCount(); each++) {
            String said = saidBy(group.getChildAt(each));
            if (said != null && !said.isEmpty()) {
                return said;
            }
        }
        return null;
    }

    /**
     * @return The account a profile feed is about, or nothing where it is a Reddit one.
     *
     *         <p>Read out of the feed descriptor rather than from the screen, since the name
     *         drawn on it is the same string and the descriptor is what the row is handed.
     */
    @Nullable
    private static String handleOf(@Nullable String feed) {
        if (feed == null) {
            return null;
        }
        // `user###Overview###<name>###null`, and the name is the one part worth having. Cut
        // here rather than through the app's own accessor, which is `protected` on the base
        // class and so out of reach from an extension.
        String[] parts = feed.split("###");
        if (parts.length < 3) {
            return null;
        }
        return Mirrored.handleIn(parts[2]);
    }

    @Nullable
    private static View chipIn(View row) {
        int id = row.getResources().getIdentifier(
                THE_CHIP, "id", row.getContext().getPackageName());
        return id == 0 ? null : row.findViewById(id);
    }

    /**
     * Hands the account over with no package named.
     *
     * <p>Not forced into a browser: the service's own address offered to whoever will take it is
     * taken by that service's own app where it is installed, which is where somebody asking to
     * see the real account wants to end up, and by a browser where it is not. It is the same
     * way out that <i>Open in browser</i> already takes on a mirrored post.
     */
    private static void open(View from, String handle) {
        try {
            Mirrored.Source source = Mirrored.sourceOfHandle(handle);
            if (source == null) {
                // Nothing read says whose this is, which is only reachable where the row was
                // drawn by one mirror and the account noted by neither. Left alone rather than
                // guessed at: a wrong service is worse than no way out.
                Logger.printInfo(() -> "mirrored: nothing says what service @" + handle + " is");
                return;
            }
            String address = source.accountAt(handle);
            Logger.printInfo(() -> "mirrored: opening @" + handle + " on " + source.named);
            y7.a.X(from.getContext(), address);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not open @" + handle + ": " + ex);
        }
    }
}
