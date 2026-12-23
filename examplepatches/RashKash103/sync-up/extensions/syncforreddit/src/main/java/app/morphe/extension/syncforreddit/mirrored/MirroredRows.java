package app.morphe.extension.syncforreddit.mirrored;

import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import com.laurencedawson.reddit_sync.ui.views.images.CustomImageView;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Logger;

/**
 * A post as it is drawn in a feed, in every one of the shapes a feed can take.
 *
 * <p><b>There are six, and they do not share their views.</b> List, Compact, Smaller cards,
 * Small cards, Cards and Slides each have their own holder, and the vote, save and reply
 * buttons on them are different classes from the ones on a `Simple` row — so the work that
 * took the arrows and the bookmark off a mirrored post reached three of the six and no more.
 * Found by sweeping all six on a device rather than by reading, which is the only reason it
 * was found at all.
 *
 * <p>Rather than name a field on each of the six holders, the buttons are found <b>by the type
 * of the view</b>. Each is its own class under `ui/views/buttons` or `ui/views/posts/simple`
 * and those names survive the minifier, because the layouts name them — so a shape of feed
 * nobody has thought of yet is covered as long as it reuses Sync's own buttons.
 *
 * @noinspection unused
 */
public final class MirroredRows {
    /**
     * Buttons that send something to Reddit about a post it has never had, by class name.
     *
     * <p>`SaveButton` names two classes in two packages, which is the whole reason this is done
     * by name rather than by descriptor: the simple row's and the card row's are unrelated.
     *
     * <p>What is left alone: `ShareButton` and `MoreButton`, which work; `ExpandButton`,
     * `TypeButton` and `ProfileButton`, which go somewhere rather than do something; and
     * `CommentButton`, which opens the thread.
     */
    private static final String[] CANNOT_PRESS = {
            "UpvoteButton", "DownvoteButton", "SaveButton", "ReplyButton",
            "HideButton", "ModButton",
    };

    /**
     * The chips a simple row and a slide keep their counts in, which are not buttons.
     *
     * <p>They are taken away only where the number in them is nought, for the same reason the
     * card's stats view is: a grid of posts carries no counts, and a chip reading `0 likes`
     * asserts that nobody liked it. In a thread the figures are real and the chips stay.
     */
    private static final String A_SCORE_CHIP = "VotingChip";
    private static final String A_COMMENT_CHIP = "CommentChip";

    /** How far up to look for the row, so that a walk can never reach the whole screen. */
    private static final int AS_FAR_AS_THE_ROW = 8;

    /** What Sync calls a score, and what a mirror's is. */
    private static final String POINTS = " points";
    private static final String POINT = " point";
    private static final String LIKES = " likes";
    private static final String LIKE = " like";

    /**
     * The views this bundle hid, so that nothing else is ever shown again.
     *
     * <p>**Only what we hid is put back.** A feed's rows are recycled, so a row hidden for a
     * mirrored post can be handed a Reddit one — but Sync hides some of these itself, a `Mod`
     * button to anybody who is not a moderator above all, and showing those again would offer
     * a reader something they are not allowed. Weak keys, so a view that has gone takes its
     * entry with it.
     */
    private static final Map<View, Boolean> OURS = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private MirroredRows() {}

    /**
     * Called as a post's description is written, which every shape of row has.
     *
     * <p>The description is the one view all six holders bind and it is handed the post, so it
     * is the way to reach a row without knowing which shape it is.
     */
    public static void settleRow(Object description, @Nullable xa.d post) {
        try {
            if (!(description instanceof View) || post == null) {
                return;
            }
            boolean mirrored = Mirrored.is(post.U());
            ViewGroup row = rowAround((View) description);
            if (row != null) {
                settle(row, mirrored, post);
            }
            // **Deferred, because the line is not written yet.** This runs at the top of the
            // method that writes it, which is the only place the post is still in a register
            // that can be read -- so the words are corrected a frame later, where they exist.
            // Only where the block was kept: a post with nothing to say has no line to reword.
            if (mirrored && !saysNothingOfItsOwn(post) && description instanceof TextView) {
                ((TextView) description).post(() -> reword((TextView) description));
            }
        } catch (Throwable ex) {
            // A row drawn with a button too many is far better than a feed that will not draw.
            Logger.printInfo(() -> "mirrored: could not settle the row: " + ex);
        }
    }

    /**
     * @return Whether this post is drawn as a mirror, which answers the flag that names the
     *         feed in the line under the title.
     *
     *         <p><b>The feed does not belong under one, because it is the author.</b> On a
     *         profile Sync names the subreddit each post is in as well as who wrote it, which
     *         on a mirror is the same account twice: `@natgeo • @natgeo • 14d • instagram`.
     *         The flag that gates the subreddit is read in exactly one place, so answering it
     *         takes that segment and its trailing bullet away and nothing else.
     */
    public static boolean drawsAsAMirror(@Nullable xa.d post) {
        try {
            return post != null && Mirrored.is(post.U());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not read the post: " + ex);
            return false;
        }
    }

    /**
     * @return Whether this mirrored post has counts worth writing under its title.
     *
     *         <p><b>Asked of the post rather than assumed from it being a mirror, which is
     *         what three of the six shapes were losing.</b> Sync writes the score and the
     *         comment count into the line under the title, and that whole block -- the line
     *         break, the score, the bullet and the count together -- is gated by one flag. It
     *         was answered for every mirrored post, because an Instagram grid item is a
     *         thinner thing than a post and gives neither, so the line read
     *         `0 points • 0 comments` and asserted that nobody had liked or said anything.
     *
     *         <p>An X timeline is not thin: the instance writes the likes, the replies and the
     *         reposts into every row. So answering the flag there threw real figures away, and
     *         because List, Compact and Smaller cards keep their counts in that line while the
     *         other three keep them in a view of their own, it threw them away in exactly half
     *         the shapes and nowhere else. Measured across all six on a mirrored profile
     *         against a Reddit feed in the same shape, which reads `7 points • 25 comments`.
     *
     *         <p>So the question is the one the reasoning always meant: has this post anything
     *         to say? Where it has, the block stands and the word is corrected to the
     *         service's; where it has not, it goes, exactly as before.
     */
    public static boolean saysNothingOfItsOwn(@Nullable xa.d post) {
        try {
            return post == null || (post.L0() <= 0 && post.q0() <= 0);
        } catch (Throwable ex) {
            // A row that says nothing is a better outcome than one asserting nought.
            Logger.printInfo(() -> "mirrored: could not read the counts: " + ex);
            return true;
        }
    }

    /**
     * Called as the view that carries a card's or a slide's counts finishes being written.
     *
     * <p>That view is not the description, and the counts in it are real where the post has
     * been read as a thread — measured at `8324 points` and `59 comments` on a mirrored post
     * in Cards. So it is taken away only where there is nothing to say, and otherwise it is
     * left standing and the word is corrected.
     */
    public static void settleStats(Object stats, @Nullable xa.d post) {
        try {
            if (!(stats instanceof TextView) || post == null) {
                return;
            }
            TextView view = (TextView) stats;
            if (!Mirrored.is(post.U())) {
                show(view);
                return;
            }
            int reposts = MirroredCounts.repostsOf(post.U());
            if (post.L0() <= 0 && post.q0() <= 0 && reposts <= 0) {
                hide(view);
                return;
            }
            show(view);
            reword(view);
            alsoReposts(view, reposts);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not settle the counts: " + ex);
        }
    }

    /** Says likes where Sync says points, keeping the spans it has just laid over them. */
    /**
     * Adds the reposts to a card's or a slide's counts.
     *
     * <p><b>Two of the six shapes have no chips to stand a chip beside.</b> Measured across all
     * six: List, Compact, Smaller cards, and Slides draw their counts as `VotingChip` and
     * `CommentChip`, so the repost chip goes beside the second of those — but Small cards and
     * Cards draw theirs as one text view instead, which is this one. So in those two the count
     * is written rather than drawn, as its own line, which is how Sync separates the score from
     * the comments there: measured as `180k likes\n2 comments`.
     */
    private static void alsoReposts(TextView view, int reposts) {
        try {
            if (reposts <= 0) {
                return;
            }
            CharSequence said = view.getText();
            String now = said == null ? "" : said.toString();
            String line = saying(reposts) + (reposts == 1 ? " repost" : " reposts");
            // A row is written again every time it is reused, so this has to be able to tell
            // its own work from a fresh line.
            if (now.endsWith(line)) {
                return;
            }
            view.setText(now.isEmpty() ? line : now + "\n" + line);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not add the reposts: " + ex);
        }
    }

    private static void reword(TextView view) {
        CharSequence said = view.getText();
        if (said == null || said.length() == 0) {
            return;
        }
        // Already done, which happens because a row is written again every time it is reused.
        if (said.toString().contains(LIKE)) {
            return;
        }
        SpannableStringBuilder words = new SpannableStringBuilder(said);
        // The plural first: `point` is inside `points`, and replacing it first would leave an
        // `s` behind.
        swap(words, POINTS, LIKES);
        swap(words, POINT, LIKE);
        view.setText(words, TextView.BufferType.SPANNABLE);
    }

    private static void swap(SpannableStringBuilder words, String from, String to) {
        int at = words.toString().indexOf(from);
        while (at >= 0) {
            words.replace(at, at + from.length(), to);
            at = words.toString().indexOf(from, at + to.length());
        }
    }

    /**
     * @return The row this view belongs to, or nothing where it cannot be found.
     *
     *         <p>Walks up and stops short of whatever is holding the rows, so a search can
     *         never reach a neighbour's buttons. A feed is a `RecyclerView` and Slides is a
     *         pager, and both keep their names.
     */
    @Nullable
    private static ViewGroup rowAround(View view) {
        View below = view;
        for (int step = 0; step < AS_FAR_AS_THE_ROW; step++) {
            ViewParent above = below.getParent();
            if (!(above instanceof ViewGroup)) {
                return below instanceof ViewGroup ? (ViewGroup) below : null;
            }
            String named = above.getClass().getName();
            if (named.contains("RecyclerView") || named.contains("ViewPager")) {
                return below instanceof ViewGroup ? (ViewGroup) below : null;
            }
            below = (View) above;
        }
        return below instanceof ViewGroup ? (ViewGroup) below : null;
    }

    private static void settle(ViewGroup within, boolean mirrored, xa.d post) {
        for (int each = 0; each < within.getChildCount(); each++) {
            View child = within.getChildAt(each);
            String named = child.getClass().getSimpleName();

            if (isOneOfSync(named)) {
                if (mirrored) {
                    hideOurs(child);
                } else {
                    showOurs(child);
                }
                continue;
            }
            if (A_SCORE_CHIP.equals(named)) {
                settleChip(child, mirrored && post.L0() <= 0);
                continue;
            }
            if (A_COMMENT_CHIP.equals(named)) {
                settleChip(child, mirrored && post.q0() <= 0);
                repostChip(within, child, mirrored, post);
                continue;
            }
            if (child instanceof ViewGroup) {
                settle((ViewGroup) child, mirrored, post);
            }
        }
    }

    /**
     * Called as Sync settles the circle at the head of a row, which it draws a subreddit's
     * picture in.
     *
     * @return Whether this account's own picture was asked for instead, in which case the app's
     *         own letter-on-a-circle must not be drawn over it.
     *
     *         <p><b>That circle is not the author's picture, and nothing answered reaches
     *         it.</b> Sync fills it from the subreddits the reader is subscribed to, and an
     *         account on another service is in none of them — so every row on a mirrored
     *         timeline drew a grey circle with an `r` in it while the heading a few pixels
     *         above drew the account's own picture. Answering `/r/@handle/about` does not help:
     *         measured on a device, the app never asks for one.
     *
     *         <p><b>Drawing a bitmap into it does not work either, and that was measured
     *         too.</b> The view is Sync's own `CustomImageView`, which is driven by the app's
     *         Glide pipeline and by an event the app raises whenever its subreddit icons
     *         change, so a drawable set by hand is replaced the moment either of those
     *         speaks — the picture was fetched, drawn, and gone, with nothing logged.
     *
     *         <p>So the app is asked to fetch it: the same loader, on the same client, which
     *         means the instance's password and client certificate are offered, the picture is
     *         cached on disk like every other, and the request is cancelled with the row.
     */
    public static boolean settlePicture(@Nullable CustomImageView circle,
                                        @Nullable String feed) {
        try {
            if (circle == null || feed == null) {
                return false;
            }
            // **Asked of what was noted rather than of the name.** A picture is only ever noted
            // against a feed this bundle minted, so finding one is itself the proof that this
            // is a mirror -- and asking `Mirrored.is` instead answered no for every account,
            // since that reads a post's id and a feed is not one. Measured: the address was
            // found and thrown away on the line below it.
            String address = MirroredCounts.pictureOf(feed);
            if (address == null || address.isEmpty()) {
                return false;
            }
            // Whatever the row held before, including the colour filter the app lays over its
            // own letter: a recycled row otherwise draws the account's picture tinted flat.
            circle.f();
            circle.clearColorFilter();
            circle.setBackgroundColor(Color.TRANSPARENT);
            circle.setScaleType(ImageView.ScaleType.CENTER_CROP);
            circle.o(address);
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not settle the row's picture: " + ex);
            return false;
        }
    }

    /** What our own chip is tagged with, so a recycled row finds the one it already has. */
    private static final int A_REPOST_CHIP = "sync_up_reposts".hashCode();

    /**
     * Puts a chip for the reposts beside the one for the replies.
     *
     * <p><b>Reddit has no field for a repost</b>, so there is nothing in the shape Sync parses
     * to carry one and nothing of Sync's that draws it. The count is kept beside the post and
     * the chip is built here, out of the comment chip standing next to it — its background, its
     * padding, its colours and its text size are copied, so it is the app's own chip in
     * everything but what it says, whatever theme is on and whatever a reader has set.
     *
     * <p>Built once and kept: a feed recycles its rows, so the chip is tagged and found again
     * rather than added a second time. A row handed a Reddit post hides it, exactly as the
     * other chips are hidden, rather than taking it out — the same view may be handed a
     * mirrored post a moment later.
     */
    private static void repostChip(ViewGroup row, View commentChip, boolean mirrored,
                                   xa.d post) {
        try {
            int count = mirrored ? MirroredCounts.repostsOf(post.U()) : 0;
            View already = row.findViewWithTag(A_REPOST_CHIP);
            if (count <= 0) {
                if (already != null) {
                    already.setVisibility(View.GONE);
                    standsLast(commentChip, true);
                }
                return;
            }
            if (already != null) {
                ((TextView) already).setText(saying(count));
                already.setVisibility(View.VISIBLE);
                standsLast(commentChip, false);
                return;
            }
            if (!(commentChip instanceof TextView)) {
                return;
            }
            TextView like = (TextView) commentChip;
            TextView chip = new TextView(row.getContext());
            chip.setTag(A_REPOST_CHIP);
            chip.setText(saying(count));
            chip.setTextSize(TypedValue.COMPLEX_UNIT_PX, like.getTextSize());
            chip.setTypeface(like.getTypeface());
            chip.setTextColor(like.getTextColors());
            chip.setGravity(like.getGravity());
            chip.setPadding(like.getPaddingLeft(), like.getPaddingTop(),
                    like.getPaddingRight(), like.getPaddingBottom());
            Drawable background = like.getBackground();
            if (background != null && background.getConstantState() != null) {
                chip.setBackground(background.getConstantState().newDrawable().mutate());
            }
            icon(chip, like);

            row.addView(chip, row.indexOfChild(commentChip) + 1);
            matchTheOneBeside(chip, like, row);
            standsLast(commentChip, false);
        } catch (Throwable ex) {
            // A post without the chip is a far better outcome than a feed that will not draw.
            Logger.printInfo(() -> "mirrored: could not add the repost chip: " + ex);
        }
    }

    /**
     * Makes the chip the same shape as the ones it stands beside.
     *
     * <p><b>Measured rather than guessed, three times over.</b> Copying the padding alone left a
     * pill 63 pixels tall against its neighbour's 84, because a chip's height comes from the
     * layout as well as from its padding. Copying the neighbour's margins still left the chip
     * flush against it — `[294,697][425,781]` beside `[425,697][608,781]` — and so did reading
     * the gap off the row as drawn, because a row is bound before it is laid out and every
     * position is nought at that moment.
     *
     * <p>What the row says, logged from the device, is the whole of it: the likes chip carries
     * `r=21 e=21 pl=15 pr=15` and the comment chip `r=0 e=0 pl=15 pr=26`. So <b>a chip keeps its
     * gap behind it rather than in front, and the last one keeps wider padding instead of a
     * margin</b>. A chip copying the last one therefore inherits the end of the row while no
     * longer being the end of it, which is exactly how ours came to sit flush. Ours takes the
     * last treatment and {@link #standsLast} hands the comment chip the middle one.
     *
     * <p>The parent makes the layout parameters, so they are read back off the chip after it
     * has been added and only the figures are copied across — a parameters object taken from
     * another chip would be of the right class only by luck.
     */
    private static void matchTheOneBeside(TextView chip, TextView like, ViewGroup row) {
        try {
            ViewGroup.LayoutParams mine = chip.getLayoutParams();
            ViewGroup.LayoutParams theirs = like.getLayoutParams();
            if (mine == null) {
                return;
            }
            if (theirs != null) {
                mine.height = theirs.height;
            }
            if (mine instanceof ViewGroup.MarginLayoutParams) {
                // Ours is the end of the row, so it keeps no gap behind it.
                ViewGroup.MarginLayoutParams gaps = (ViewGroup.MarginLayoutParams) mine;
                gaps.setMargins(0, 0, 0, 0);
                gaps.setMarginStart(0);
                gaps.setMarginEnd(0);
            }
            chip.setMinimumHeight(like.getMinimumHeight());
            chip.setMinimumWidth(like.getMinimumWidth());
            chip.setLayoutParams(mine);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not shape the repost chip: " + ex);
        }
    }

    /** What a chip's spacing was before ours took the end of the row from it. */
    private static final java.util.WeakHashMap<View, int[]> WAS_LAST =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Tells a chip whether it is the last of the row, and gives it that row's own spacing for
     * the answer: the last keeps wider padding and no margin, a middle one the reverse.
     *
     * <p>What it was is remembered, because a feed recycles its rows: the same comment chip is
     * handed a mirrored post and then a Reddit one, and a row whose spacing was left in the
     * middle form with nothing after it reads as a chip with a gap off the end.
     */
    private static void standsLast(View chip, boolean last) {
        try {
            ViewGroup.LayoutParams params = chip.getLayoutParams();
            if (!(params instanceof ViewGroup.MarginLayoutParams)) {
                return;
            }
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            int[] was = WAS_LAST.get(chip);
            if (was == null) {
                was = new int[] { margins.getMarginEnd(), margins.rightMargin,
                        chip.getPaddingRight() };
                WAS_LAST.put(chip, was);
            }
            if (last) {
                margins.rightMargin = was[1];
                margins.setMarginEnd(was[0]);
                chip.setPadding(chip.getPaddingLeft(), chip.getPaddingTop(), was[2],
                        chip.getPaddingBottom());
            } else {
                int gap = Math.max(Math.max(was[0], was[1]), gapTheRowKeeps(chip));
                margins.rightMargin = Math.max(0, gap);
                margins.setMarginEnd(Math.max(0, gap));
                chip.setPadding(chip.getPaddingLeft(), chip.getPaddingTop(),
                        chip.getPaddingLeft(), chip.getPaddingBottom());
            }
            chip.setLayoutParams(margins);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not re-space the comment chip: " + ex);
        }
    }

    /**
     * @return The gap the row keeps between its chips, read off whichever of them has one.
     *
     *         <p>The last chip carries none, so its own margin says nothing — and working one
     *         out from the difference between its two paddings gives 11 where the row's real
     *         gap is 21. Asked of the siblings instead, which is where the figure lives.
     */
    private static int gapTheRowKeeps(View chip) {
        try {
            ViewGroup row = (ViewGroup) chip.getParent();
            if (row == null) {
                return 0;
            }
            int widest = 0;
            for (int at = 0; at < row.getChildCount(); at++) {
                View kid = row.getChildAt(at);
                if (kid == chip) {
                    continue;
                }
                ViewGroup.LayoutParams params = kid.getLayoutParams();
                if (params instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                    widest = Math.max(widest,
                            Math.max(margins.rightMargin, margins.getMarginEnd()));
                }
            }
            return widest;
        } catch (Throwable ex) {
            return 0;
        }
    }

    /**
     * Gives the chip the one repeat icon the shrinker left whole, tinted with the words'
     * own colour — a surviving vector may carry a literal black fill, which disappears in one
     * of the two themes.
     */
    /**
     * How much of its box one of Sync's own chip icons actually draws in, measured from a
     * screenshot of the row: 37 inked pixels against the 49 a filled icon takes.
     */
    private static final float INK_OF_SYNCS_OWN = 0.75f;

    private static void icon(TextView chip, TextView like) {
        try {
            int which = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "baseline_repeat_24");
            if (which == 0) {
                return;
            }
            Drawable drawing = chip.getContext().getDrawable(which);
            if (drawing == null) {
                return;
            }
            drawing = drawing.mutate();
            drawing.setColorFilter(new PorterDuffColorFilter(
                    like.getCurrentTextColor(), PorterDuff.Mode.SRC_IN));

            // The same size and the same gap as the chip it stands beside, taken off that chip
            // rather than guessed: its own icon is what a reader is comparing this one against.
            int side = 0;
            for (Drawable beside : like.getCompoundDrawables()) {
                if (beside != null && beside.getBounds().width() > 0) {
                    side = beside.getBounds().width();
                    break;
                }
            }
            if (side <= 0) {
                side = Math.round(like.getTextSize());
            }
            // **The box is not the icon.** Sync's own comment bubble is drawn well inside its
            // box, and Material's `baseline_repeat_24` fills its own to the edge — so the two
            // given the same box do not read as the same size. Measured off a screenshot of
            // the row: the bubble inks 37 pixels square where the repeat inked 47 by 51, which
            // is what made ours look a third too big. Scaled so that what is drawn matches
            // what is drawn beside it rather than so that the boxes match.
            int drawn = Math.round(side * INK_OF_SYNCS_OWN);
            drawing.setBounds(0, 0, drawn, drawn);
            chip.setCompoundDrawables(drawing, null, null, null);
            // **The gap is corrected for the ink the same way the heart's is**, and for the
            // same reason: the chip beside this one draws its bubble well inside its box, so
            // what a reader sees is its gap plus that empty edge. Ours is scaled to ink what
            // the bubble inks and so has next to no edge of its own, and copying the gap
            // straight across drew it tighter than its neighbour -- measured on a device at 18
            // pixels against the comment chip's 26.
            chip.setCompoundDrawablePadding(like.getCompoundDrawablePadding()
                    + Math.round(side * (1f - INK_OF_SYNCS_OWN) / 2f));
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: no repeat icon for the chip: " + ex);
        }
    }

    /**
     * @return How the count reads: the number alone, shortened the way Sync shortens its own.
     *
     *         <p><b>No word after it.</b> The chip it stands beside is the comment one, which
     *         is an icon and a number and nothing else — `190k reposts` next to a bare `2` made
     *         the row read as two different kinds of thing and stretched the pill to twice the
     *         width of its neighbours. The icon says what the number is.
     */
    private static String saying(int count) {
        try {
            return t7.e0.d(count);
        } catch (Throwable ex) {
            return Integer.toString(count);
        }
    }

    private static void settleChip(View chip, boolean saysNothing) {
        if (saysNothing) {
            hideOurs(chip);
        } else {
            showOurs(chip);
        }
    }

    private static boolean isOneOfSync(String named) {
        for (String each : CANNOT_PRESS) {
            if (each.equals(named)) {
                return true;
            }
        }
        return false;
    }

    private static void hideOurs(View view) {
        if (view.getVisibility() == View.GONE) {
            return;
        }
        OURS.put(view, Boolean.TRUE);
        view.setVisibility(View.GONE);
    }

    private static void showOurs(View view) {
        if (OURS.remove(view) != null) {
            view.setVisibility(View.VISIBLE);
        }
    }

    private static void hide(View view) {
        hideOurs(view);
    }

    private static void show(View view) {
        showOurs(view);
    }
}
