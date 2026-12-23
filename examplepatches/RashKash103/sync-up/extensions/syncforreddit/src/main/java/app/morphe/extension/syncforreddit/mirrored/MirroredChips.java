package app.morphe.extension.syncforreddit.mirrored;

import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.TextView;

import app.morphe.extension.shared.Utils;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * The chip under a mirrored post, which should not look like something to press.
 *
 * <p>Sync draws a post's score as an arrow, a number and another arrow. A mirrored post cannot be
 * voted on — the write is refused and the post is marked locked and archived — so the arrows
 * offer something that cannot happen, and the number beside them is a count of likes rather than
 * of votes. Both are corrected here.
 *
 * <p><b>One place, not six.</b> The arrows looked like layout work — one holder per view type,
 * which is the surface that made `richContent` draw into text rather than inject a view — and
 * they are not: `VotingChip` is a single class, it *is* the text view, and its `p` is handed the
 * post. The arrows are its own compound drawables, so taking them away is one call.
 *
 * @noinspection unused
 */
public final class MirroredChips {
    /** What a like count is called, which is not what a score is called. */
    private static final String LIKES = " likes";

    private MirroredChips() {}

    /**
     * Called as the chip finishes being filled in, with the post it is about.
     *
     * @param chip The chip itself, which is a text view.
     */
    public static void settle(Object chip, @Nullable xa.d post) {
        try {
            if (!(chip instanceof TextView) || post == null) {
                return;
            }
            if (!Mirrored.is(post.U())) {
                // A feed recycles its rows, so the chip that carried a heart is handed a
                // Reddit post a moment later. Sync fills the arrows and the number in again
                // itself, but the room the two arrows need is not in either of those: it is
                // the chip's own minimum width, and nothing of Sync's writes it twice.
                putBack((TextView) chip);
                return;
            }

            // **Deferred by a frame, for two reasons.** The call sits at the very top of the
            // method, because by the end the register the post arrived in has been reused for a
            // `Drawable` — reading it there failed verification and took the app down the moment
            // any feed was drawn. And the number is not written until further down, so there
            // would be nothing to read back from here anyway.
            ((TextView) chip).post(() -> apply((TextView) chip));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not settle the chip: " + ex);
        }
    }

    /**
     * Called as the save button beside the chip is filled in.
     *
     * <p>Taken away rather than left to fail: saving is stored by Reddit against the account,
     * so it can hold nothing of Instagram's, and the row is the one place a reader would try it
     * without opening a menu first. Deferred for the same reason as the chip — by the end of
     * that method the post's register has been put to other use.
     */
    public static void settleSave(Object button, @Nullable xa.d post) {
        try {
            if (!(button instanceof View) || post == null || !Mirrored.is(post.U())) {
                return;
            }
            ((View) button).post(() -> {
                try {
                    ((View) button).setVisibility(View.GONE);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "mirrored: could not take the save away: " + ex);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not settle the save: " + ex);
        }
    }

    private static void apply(TextView said) {
        try {

            // **A heart, which is what both services count.** Neither has anything an arrow
            // means, so the chip read `3551 likes` between an up arrow and a down one -- which
            // invites a tap that is refused. The heart says what the number is without the
            // word, which also leaves the row saying each thing once: a heart, a bubble and a
            // repeat sign, each with its own figure.
            // **Measured once and remembered, because the second reading is of our own
            // heart.** The box is read off whatever the chip is carrying, which is Sync's own
            // arrows the first time and the heart this put there every time after — and the
            // heart is three quarters of the box by design. So a chip dressed twice drew a
            // heart of 37, then 28, then 21, then 16, shrinking on every pass while the number
            // beside it stayed where it was. The post screen does exactly that: opening the
            // picture and closing it again binds the chip afresh, so a reader who opens the
            // media four times is left with a heart a quarter of the size. Reported on an
            // Instagram post and confirmed on an X one, which is the same code either way.
            int side = remembered(said);
            if (side <= 0) {
                for (Drawable beside : said.getCompoundDrawables()) {
                    if (beside != null && beside.getBounds().width() > 0) {
                        side = beside.getBounds().width();
                        break;
                    }
                }
            }
            if (side <= 0) {
                for (Drawable beside : said.getCompoundDrawablesRelative()) {
                    if (beside != null && beside.getBounds().width() > 0) {
                        side = beside.getBounds().width();
                        break;
                    }
                }
            }
            if (side <= 0) {
                side = Math.round(said.getTextSize());
            }

            // The arrows are the chip's own compound drawables, so they go without touching a
            // layout.
            said.setCompoundDrawables(null, null, null, null);
            said.setCompoundDrawablesRelative(null, null, null, null);

            Drawable heart = heartFor(said, side);
            if (heart != null) {
                remember(said, side);
                said.setCompoundDrawables(heart, null, null, null);
                said.setCompoundDrawablePadding(gapBeside(said, side));

                // **The room the two arrows needed is a minimum width, and it is what made
                // the chip read wrongly.** Measured on a device: the chip asks for 231 pixels
                // whatever is in it, which is what `[arrow][gap][42][gap][arrow]` comes to, and
                // it draws its content centred. Take one arrow away and the content is 104
                // pixels narrower than the chip, so the heart sits 52 pixels in from the left
                // and the number 52 in from the right -- an icon-to-number gap of 73 against
                // the comment chip's 25 beside it, which is what reads as the heart being
                // spaced unlike everything else. Nothing re-measures it, because wrap_content
                // cannot go below a minimum. So the minimum goes, and the chip wraps what it
                // now holds exactly as the comment chip beside it does.
                said.setMinimumWidth(0);
                said.setMinWidth(0);
                said.requestLayout();
                return;
            }

            // Where there is no heart to draw -- an older build of this bundle, or a drawable
            // that would not load -- the word does the saying instead, as it always did.
            CharSequence number = said.getText();
            if (number != null && number.length() > 0 && !endsWithLikes(number)) {
                said.setText(number + LIKES);
            }
        } catch (Throwable ex) {
            // A chip that reads oddly is far better than a feed that will not draw.
            Logger.printInfo(() -> "mirrored: could not word the chip: " + ex);
        }
    }

    /**
     * How much of its box one of Sync's own chip icons draws in, measured from a screenshot of
     * the row: 37 inked pixels against the 49 a filled icon takes.
     */
    private static final float INK_OF_SYNCS_OWN = 0.75f;

    /** The gap Sync leaves between a chip's icon and its number, as a share of the icon. */
    private static final float A_GAP = 0.25f;

    /** What a chip asked for before the heart took the second arrow's room away. */
    private static final java.util.Map<TextView, int[]> WAS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Remembers what the chip asked for, once, so a recycled row can be given it back.
     *
     * @param side The box one of Sync's own icons took in this chip, kept because it cannot be
     *             measured a second time: by then the only icon in the chip is the heart, which
     *             is deliberately smaller than the box it was drawn for.
     */
    private static void remember(TextView said, int side) {
        if (!WAS.containsKey(said)) {
            // Both minimums, because which of the two an `android:minWidth` lands in is a
            // TextView detail rather than something to reason about: the one measured here was
            // the View's.
            WAS.put(said, new int[] { said.getMinimumWidth(), said.getMinWidth(),
                    said.getCompoundDrawablePadding(), side });
        }
    }

    /**
     * @return The box this chip's own icon took, from the one time it could be measured, or 0
     *         where this chip has not carried a heart before.
     */
    private static int remembered(TextView said) {
        int[] was = WAS.get(said);
        return was == null || was.length < 4 ? 0 : was[3];
    }

    /**
     * Gives a chip back the room and the gap it had before a heart was drawn in it.
     *
     * <p>Only what was taken: a chip this bundle never touched is left exactly as it is.
     */
    private static void putBack(TextView said) {
        int[] was = WAS.get(said);
        if (was == null) {
            return;
        }
        said.setMinimumWidth(was[0]);
        said.setMinWidth(was[1]);
        said.setCompoundDrawablePadding(was[2]);
        said.requestLayout();
    }

    /**
     * @return The gap to leave between the heart and the number, so that what a reader sees
     *         matches the chips standing beside it.
     *
     *         <p><b>Taken off the row rather than guessed, and corrected for the ink.</b> Sync's
     *         own comment chip carries a gap of 10 and draws its bubble well inside a box of 63,
     *         so what is actually seen between the bubble and its number is that 10 plus the
     *         empty edge of the box. The heart is scaled so that it <i>inks</i> what the bubble
     *         inks, which leaves it next to no empty edge of its own -- so copying the 10
     *         straight across would draw the heart tighter to its number than the bubble is to
     *         its own. The box's own margin is added back instead.
     *
     *         <p>Falls back to a share of the icon where the row has no other chip to ask,
     *         which is the figure this used before the row was consulted at all.
     */
    private static int gapBeside(TextView said, int side) {
        try {
            android.view.ViewParent above = said.getParent();
            if (above instanceof android.view.ViewGroup) {
                android.view.ViewGroup row = (android.view.ViewGroup) above;
                for (int at = 0; at < row.getChildCount(); at++) {
                    View kid = row.getChildAt(at);
                    if (kid == said || !(kid instanceof TextView)) {
                        continue;
                    }
                    TextView other = (TextView) kid;
                    boolean carries = false;
                    for (Drawable beside : other.getCompoundDrawables()) {
                        carries |= beside != null && beside.getBounds().width() > 0;
                    }
                    if (carries) {
                        return other.getCompoundDrawablePadding()
                                + Math.round(side * (1f - INK_OF_SYNCS_OWN) / 2f);
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not read the gap beside the chip: " + ex);
        }
        return Math.round(side * A_GAP);
    }

    /**
     * @return The heart, sized and tinted to sit among Sync's own, or null where this build has
     *         none to draw.
     *
     *         <p>Ours, written into the app by the patch: Sync's own
     *         `outline_favorite_border_24` is one of the shrinker's stubs and answers
     *         `Resources$NotFoundException`, which is measured rather than assumed.
     */
    @Nullable
    private static Drawable heartFor(TextView said, int side) {
        try {
            int which = said.getResources().getIdentifier(
                    "sync_up_heart", "drawable", said.getContext().getPackageName());
            if (which == 0) {
                return null;
            }
            Drawable drawn = said.getContext().getDrawable(which);
            if (drawn == null) {
                return null;
            }
            drawn = drawn.mutate();
            drawn.setColorFilter(new PorterDuffColorFilter(
                    said.getCurrentTextColor(), PorterDuff.Mode.SRC_IN));
            int ink = Math.round(side * INK_OF_SYNCS_OWN);
            drawn.setBounds(0, 0, ink, ink);
            return drawn;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: no heart for the chip: " + ex);
            return null;
        }
    }

    /**
     * @return Whether this has been said already. The chip is filled in again whenever its row
     *         is reused, and a feed scrolled far enough would otherwise read `12 likes likes`.
     */
    private static boolean endsWithLikes(CharSequence said) {
        int at = said.length() - LIKES.length();
        return at >= 0 && said.subSequence(at, said.length()).toString().equals(LIKES);
    }
}
