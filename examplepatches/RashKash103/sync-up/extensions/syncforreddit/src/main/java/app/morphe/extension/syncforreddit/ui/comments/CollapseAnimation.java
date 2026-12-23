package app.morphe.extension.syncforreddit.ui.comments;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.TimeInterpolator;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * The comments that go and the comments that arrive when a thread is folded, animated so that the
 * block being folded compresses into the space actually left for it rather than dissolving at its
 * full height.
 *
 * <p><b>The ghosting is not caused by the phases overlapping.</b> Sync's animator base class
 * dispatches a fold as three sets at once -- the subtree, the rows below it being moved, and the
 * handful entering or leaving at the screen edge -- and the moved rows are handled correctly: it
 * pre-translates each to where it came from and animates the translation back to zero. What it
 * does with the subtree is the fault. {@code CommentsCollapseAnimator.getRemoveAnimator} fades it
 * and moves it nowhere, so it stands at its full height while every row below slides straight
 * through it. {@code CommentsExpandAnimator.getAddAnimator} is the same mistake unfolding. Those
 * are the only two halves of the two animators that fade a row where it stands.
 *
 * <p><b>Translating the block is not the answer, though it reads as one.</b> Moved up by its own
 * height it abuts the rows rising to meet it and covers the parent comment above instead -- the
 * same double-drawn text, one row further up. Compressing it keeps it inside the space there is.
 *
 * <p><b>A fold has two ends, and each is read from whichever of the two layouts can be trusted
 * for it.</b> The recycler lays a disappearing row out where it was last drawn and an arriving row
 * out where it is going, so a collapse knows exactly where it begins and an unfold knows exactly
 * where it must end. The other end of each is the comment the fold has to meet: the first row
 * below it, which the base class is moving. Reading both ends off the block itself is what drew a
 * collapse at its laid-out place when the two disagreed, and reading both off the anchor is what
 * left an unfold a divider's width short of where it belonged and snapped it the rest of the way
 * when the animator finished.
 *
 * <p><b>The row below the fold is told by how far it travels, not by where it is.</b> Everything
 * below a fold travels the block's whole height and a little more -- the spacing the subtree takes
 * with it -- while everything above it travels only what the tapped comment's own body was worth,
 * or nothing at all. Ranking by position instead picked the tapped comment, whose 126 pixels of
 * body stood in for a 645 pixel fold: the children were drawn off the top of the screen on the
 * first frame, which is a thread that collapses before it animates. So a candidate must carry at
 * least the block's own height, in the direction the fold is going, and the nearest such row is
 * the one to meet. The rows arriving at the far edge are candidates on the same terms, since Sync
 * starts those exactly the block's height away.
 *
 * <p><b>Nothing is read off the block but its rows' heights and their order.</b> Where no row
 * qualifies -- a subtree running past the bottom of the screen, or a whole thread folding with
 * nothing below it -- the block keeps its own top and the fold collects upwards into the comment
 * that was tapped, which is where the space is going either way.
 *
 * <p><b>The rows below have to be taken down before the pass begins, because the base class
 * throws them away halfway through it.</b> {@code runPendingAnimations} builds the removals, then
 * <i>clears the moves it is holding</i>, and only then builds the additions -- so a collapse,
 * which is built in the first of those, can read them and an expand, which is built in the last,
 * finds nothing. Unfolding was therefore pinned to its own bottom edge and grew upwards out of
 * it, which is precisely backwards and is what a reader sees. {@code remembering} is called as
 * the pass opens, and keeps two numbers a row rather than the row, so there is no view held
 * between one fold and the next.
 *
 * <p><b>The clip cannot be stranded on a recycled row</b>, which is the only thing here that
 * would matter -- a leftover clip is a comment that never draws again. It is applied solely from
 * a running animator's own update, and an animator that has started always ends or cancels; both
 * release it. The base class's own teardown restores alpha, translationX and translationY and
 * nothing else, so the clip is this class's to undo and nothing else is.
 */
public final class CollapseAnimation {
    /** {@code RecyclerView.ViewHolder.itemView}, whose name survives the minifier. */
    @Nullable
    private static Field theRowsView;

    /**
     * Where each row the base class is moving has been laid out and how far it still has to
     * travel, in pairs, as the pass opened. Numbers rather than rows, so nothing of a thread that
     * has been folded is held until the next one is.
     */
    @Nullable
    private static float[] theRowsBelow;

    /**
     * The longest any row in this pass has to travel, which is what everything below the fold
     * travels: the block's own height and the tapped comment's body besides.
     */
    private static float theWholeWay;

    private CollapseAnimation() {}

    /**
     * Takes down the rows being moved while the base class is still holding them. It is the only
     * chance: the list is cleared between the removals being built and the additions being built,
     * so one of the two directions would otherwise find nothing below the block at all.
     *
     * @param moving Every row the base class is about to move in this pass.
     */
    public static void remembering(@Nullable List<?> moving) {
        float[] rows = travels(moving);
        theRowsBelow = rows;

        float furthest = 0f;
        if (rows != null) {
            for (int at = 1; at < rows.length; at += 2) {
                furthest = Math.max(furthest, Math.abs(rows[at]));
            }
        }
        theWholeWay = furthest;
    }

    /**
     * **Sync sends the rows at the edges of a fold the block's height, where they travel the
     * block and the tapped comment's body together.** An arriving row is started at
     * {@code mRemovalHeight} and a departing one is sent to {@code mAdditionsHeight}, so with
     * *Collapse parent comment* on, those rows are the body's height out of step with the rows
     * beside them for the whole fold -- two comments drawn over each other, measured at 92 to
     * 162 pixels mid-screen on a thread whose parent carried a code block. They are given the
     * same distance as the rows the base class is moving instead.
     *
     * @param asSync What Sync was about to use, which is kept wherever this pass has nothing
     *               longer to offer -- a fold with no body taken away, or one where no row is
     *               being moved at all.
     * @return How far that row really has to go.
     */
    public static float asFarAsTheRest(float asSync) {
        float whole = theWholeWay;
        return whole > asSync + 1f ? whole : asSync;
    }

    /** Where each of these rows is going and how far it has to come, which is all that is wanted. */
    @Nullable
    private static float[] travels(@Nullable List<?> rows) {
        try {
            if (rows == null || rows.isEmpty()) {
                return null;
            }
            float[] room = new float[rows.size() * 2];
            int at = 0;
            for (Object holder : rows) {
                View row = viewOf(holder);
                if (row != null) {
                    room[at++] = row.getTop();
                    room[at++] = row.getTranslationY();
                }
            }
            return at == room.length ? room : Arrays.copyOf(room, at);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "collapse: could not read the rows being moved: " + ex);
            return null;
        }
    }

    /**
     * The subtree being folded away: compresses into the space left for it while it fades, so the
     * rows rising to fill that space are always against its bottom edge and never over it.
     *
     * @param view    The row's own view.
     * @param folding Every row being folded away in this pass.
     * @param ease    The curve the base class is giving the rows it is moving.
     */
    public static ObjectAnimator leaving(
            View view,
            @Nullable List<?> folding,
            @Nullable TimeInterpolator ease
    ) {
        ObjectAnimator fade = fold(view, folding, ease, false);
        LEAVING.put(view, Boolean.TRUE);
        fade.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                LEAVING.remove(view);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                LEAVING.remove(view);
            }
        });
        return fade;
    }

    /** The rows being folded away right now, so what is drawn beside them can leave them out. */
    private static final java.util.Map<View, Boolean> LEAVING = new java.util.WeakHashMap<>();

    /**
     * Whether a row is being folded away. A style deciding a comment's corners from the comment
     * below it asks this, or the corners flip between round and square from frame to frame as the
     * folding rows move past the rows rising to meet them.
     */
    public static boolean isLeaving(@Nullable View row) {
        return row != null && LEAVING.containsKey(row);
    }

    /** The subtree being unfolded: grows out of the folded comment's bottom as the rows below go. */
    public static ObjectAnimator arriving(
            View view,
            @Nullable List<?> unfolding,
            @Nullable TimeInterpolator ease
    ) {
        return fold(view, unfolding, ease, true);
    }

    /**
     * @return The fade Sync already did, carrying the compression as well wherever the block's
     *         geometry can be read -- so the worst this can do is leave the animation as it was.
     */
    private static ObjectAnimator fold(
            View view,
            @Nullable List<?> rows,
            @Nullable TimeInterpolator ease,
            boolean growing
    ) {
        ObjectAnimator fade = ObjectAnimator.ofFloat(
                view, View.ALPHA, growing ? 0f : 1f, growing ? 1f : 0f
        );

        try {
            // Anything a cancelled pass left behind, before this row's own height is read.
            release(view);

            if (rows == null || rows.isEmpty()) {
                return fade;
            }

            int runsFrom = Integer.MAX_VALUE;
            int runsTo = Integer.MIN_VALUE;
            for (Object holder : rows) {
                View row = viewOf(holder);
                if (row == null) {
                    continue;
                }
                runsFrom = Math.min(runsFrom, row.getTop());
                runsTo = Math.max(runsTo, row.getTop() + row.getHeight());
            }

            final int top = runsFrom;
            final int bottom = runsTo;
            final int height = view.getHeight();
            final int width = view.getWidth();
            final int laidOut = view.getTop();
            final int offset = laidOut - top;
            final int span = bottom - top;

            if (height <= 0 || width <= 0 || span <= 0 || offset < 0) {
                return fade;
            }

            // **The first row below the fold, told by its travel rather than by where it sits.**
            // Everything below a fold is carried the block's whole height and the spacing the
            // subtree takes with it; everything above is carried the tapped comment's own body or
            // nothing. So a candidate is a row going the fold's way by at least the block's
            // height, and the nearest of those is the one the block has to meet. Ranking by
            // position alone picked the tapped comment -- 126 pixels of body standing in for a 645
            // pixel fold -- and drew the children off the top of the screen on the first frame.
            boolean pinned = false;
            float anchorGoesTo = 0f;
            float anchorComesFrom = 0f;

            float[] candidates = theRowsBelow;
            if (candidates != null) {
                for (int at = 0; at + 1 < candidates.length; at += 2) {
                    float goesTo = candidates[at];
                    float carried = candidates[at + 1];
                    // **The travel is the whole of the test, and asking where the block is laid
                    // out as well is what got this wrong again.** A disappearing row is usually
                    // laid out where it was last drawn, but not always: measured with the block
                    // laid out at 1887 while it was being drawn at 1128, the body's height away,
                    // which left every row below it looking as though it were above. Nothing
                    // above a fold travels the block's own height, so the travel alone says which
                    // side of it a row is on.
                    boolean below = growing
                            ? carried <= -(span - 1f)
                            : carried >= span - 1f;
                    if (below && (!pinned || goesTo < anchorGoesTo)) {
                        pinned = true;
                        anchorGoesTo = goesTo;
                        anchorComesFrom = goesTo + carried;
                    }
                }
            }

            // **Each end of the fold is read from the layout that can be trusted for it.** A
            // disappearing row is laid out where it was last drawn, so a collapse begins at its
            // own laid-out bottom -- clamped to the row below it, which is the one thing that must
            // never be overlapped. An arriving row is laid out where it is going, so an unfold
            // ends exactly there, which is what keeps a divider's worth of spacing from being left
            // over and snapped away as the animator finishes.
            // Held rather than captured, because a collapse whose rows below are arriving at the
            // edge of the list cannot know where they are coming from until Sync has started
            // them, which is after every animator in the pass has been built.
            final float[] pin = new float[3];
            settle(pin, growing, pinned, anchorGoesTo, anchorComesFrom, top, bottom, span);

            // **Unfolding, the tapped comment's own body comes back in a single frame while the
            // rows below have the whole duration to move down for it.** Sync restores it in the
            // layout pass, so a comment whose body is a picture is drawn whole from the first
            // frame and the comment below is drawn straight over the middle of it -- which is
            // what a reader sees as the picture appearing behind the comment underneath. It is
            // the mirror of the gap a collapse leaves, and unlike that one it can be answered,
            // because the body is in the view: the row above the fold is clipped back to the
            // height it had while it was folded and let out again on the fold's own curve. The
            // block comes up with it, so the three move as one.
            final float slack = pinned
                    ? Math.max(0f, Math.abs(anchorComesFrom - anchorGoesTo) - span)
                    : 0f;
            final View above = growing && slack > 1f && offset == 0
                    ? theRowAbove(view, top)
                    : null;
            final int aboveHeight = above == null ? 0 : above.getHeight();
            final int aboveWidth = above == null ? 0 : above.getWidth();

            if (ease != null) {
                fade.setInterpolator(ease);
            }

            final Rect showing = new Rect();

            // **Where the block belongs is settled now, not on the animator's first update.**
            // An animator does not run until a frame or two after the pass is built, and the
            // layout it is correcting is drawn in the meantime -- measured as three frames of a
            // 51px overlap before anything of ours had been applied.
            place(view, showing, growing, pin[1], pin[2], top, span, offset, laidOut, width,
                    height, growing ? slack : 0f, above, aboveWidth, aboveHeight, 0f);

            final boolean[] lookedAgain = {pin[0] > 0f || growing};

            fade.addUpdateListener(animation -> {
                try {
                    // The interpolated fraction, which is what keeps this against the rows the
                    // base class is moving on the same curve.
                    float through = animation.getAnimatedFraction();

                    if (!lookedAgain[0]) {
                        lookedAgain[0] = true;
                        lookAgain(view, pin, top, bottom, span, through);
                    }

                    place(view, showing, growing, pin[1], pin[2], top, span, offset, laidOut,
                            width, height, growing ? slack : 0f, above, aboveWidth, aboveHeight,
                            through);
                } catch (Throwable ignored) {
                    // A frame that cannot be drawn is not worth taking the thread down for.
                }
            });
            fade.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    release(view);
                    unclip(above);
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                    release(view);
                    unclip(above);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "collapse: could not compress the fold: " + ex);
        }

        return fade;
    }

    /**
     * **Each end of the fold is read from the layout that can be trusted for it.** A disappearing
     * row is laid out where it was last drawn, so a collapse begins at its own laid-out bottom --
     * clamped to the row below it, which is the one thing that must never be overlapped. An
     * arriving row is laid out where it is going, so an unfold ends exactly there, which is what
     * keeps a divider's worth of spacing from being left over and snapped away as the animator
     * finishes.
     */
    private static void settle(
            float[] pin,
            boolean growing,
            boolean pinned,
            float goesTo,
            float comesFrom,
            int top,
            int bottom,
            int span
    ) {
        pin[0] = pinned ? 1f : 0f;
        if (growing) {
            pin[1] = pinned ? Math.min(bottom + (comesFrom - goesTo), comesFrom) : bottom - span;
            pin[2] = bottom;
        } else {
            pin[1] = pinned ? Math.min(bottom, comesFrom) : bottom;
            // The row below keeps the room it had above it, a thread's gap above the next
            // thread's first comment, so the block folds to that room's top rather than the
            // row's. Folding to the row's own top squeezed the block by the gap on the first
            // frame, and the replies dropped by it before folding at all.
            pin[2] = pinned ? goesTo - Math.max(0f, comesFrom - bottom) : top;
        }
    }

    /**
     * **A collapse whose rows below are arriving rather than moving cannot be settled when it is
     * built.** Sync gives an arriving row its starting translation in the half of the animator
     * that is built after ours, so at that moment every one of them is still sitting at nought
     * and the fold reads as having nothing below it -- which left a subtree drawn across the
     * comment rising to meet it for the whole of the fold, measured at 67 pixels on a thread
     * whose replies had been recycled. They are therefore looked for once more on the first
     * frame, live, where what Sync did to them can be seen: a row still carrying most of the
     * block's height is one that is coming from below it, and its travel is read back out of
     * what is left of that.
     */
    private static void lookAgain(View view, float[] pin, int top, int bottom, int span,
            float through) {
        try {
            if (through > 0.5f || !(view.getParent() instanceof ViewGroup)) {
                return;
            }
            ViewGroup list = (ViewGroup) view.getParent();
            float left = 1f - through;

            boolean pinned = false;
            float goesTo = 0f;
            float comesFrom = 0f;

            for (int at = 0; at < list.getChildCount(); at++) {
                View row = list.getChildAt(at);
                float carried = row.getTranslationY();
                if (row.getClipBounds() != null || carried < (span - 1f) * left) {
                    continue;
                }
                float itsTop = row.getTop();
                float travel = carried / Math.max(0.01f, left);
                if (!pinned || itsTop < goesTo) {
                    pinned = true;
                    goesTo = itsTop;
                    comesFrom = itsTop + travel;
                }
            }

            if (pinned) {
                settle(pin, false, true, goesTo, comesFrom, top, bottom, span);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "collapse: could not look again for the row below: " + ex);
        }
    }

    /**
     * Draws this row of the block where it belongs at this point of the fold.
     *
     * <p><b>The block takes only the room there is, which is not always its share of the fold.</b>
     * Sync takes the tapped comment's own body away, and puts it back, in a single frame, while
     * the rows below it have the whole duration to travel -- so unfolding, the body is drawn whole
     * before the rows below have moved down to make room for it, and a block given its
     * proportional height would be drawn across the body for the first third of the fold.
     * Collapsing, the same difference is a gap rather than an overlap: the block keeps its bottom
     * against the rows rising to meet it and its top comes down to the folded comment as the fold
     * ends, so the space the body left closes as the children move into it.
     */
    private static void place(
            View view,
            Rect showing,
            boolean growing,
            float nowEdge,
            float endEdge,
            int top,
            int span,
            int offset,
            int laidOut,
            int width,
            int height,
            float body,
            @Nullable View above,
            int aboveWidth,
            int aboveHeight,
            float through
    ) {
        final float edge = nowEdge + (endEdge - nowEdge) * through;
        final float held = body * (1f - through);

        // The tapped comment's own body, let out at the pace the rows below are making room for
        // it. Only the topmost row of the block is given this to do, so it happens once.
        if (above != null) {
            Rect revealing = new Rect(0, 0, aboveWidth, Math.round(aboveHeight - held));
            above.setClipBounds(revealing);
        }

        final float drawn;
        final float blockTop;
        if (growing) {
            // Its own laid-out top, less whatever of the body is still held back, downwards, as
            // far as its share of the fold or the room the rows below have left it.
            blockTop = top - held;
            drawn = Math.max(0f, Math.min(span * through, edge - blockTop));
        } else {
            // The rows rising to meet it, upwards, and never past the comment it folds into.
            drawn = Math.max(0f, Math.min(span * (1f - through), edge - endEdge));
            blockTop = edge - drawn;
        }

        final float scale = drawn / span;

        showing.set(0, 0, width, Math.round(height * scale));
        view.setClipBounds(showing);
        view.setTranslationY(blockTop + offset * scale - laidOut);
    }

    /**
     * @return The comment the fold belongs to: the row sitting immediately above the block in the
     *         layout it is unfolding into, or nothing where there is no such row to be sure of.
     */
    @Nullable
    private static View theRowAbove(View view, int top) {
        try {
            if (!(view.getParent() instanceof ViewGroup)) {
                return null;
            }
            ViewGroup list = (ViewGroup) view.getParent();

            View nearest = null;
            int nearestBottom = Integer.MIN_VALUE;
            for (int at = 0; at < list.getChildCount(); at++) {
                View row = list.getChildAt(at);
                int bottom = row.getTop() + row.getHeight();
                if (bottom <= top + 2 && bottom > nearestBottom) {
                    nearest = row;
                    nearestBottom = bottom;
                }
            }

            // Immediately above, rather than merely the nearest thing there happens to be: a
            // block with nothing laid out above it has nobody's body to let out.
            return nearest != null && top - nearestBottom <= 48 ? nearest : null;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "collapse: could not find the comment the fold belongs to: "
                    + ex);
            return null;
        }
    }

    /**
     * Hands a row that is not ours back whole. Only the clip is taken off: the comment the fold
     * belongs to may be being moved by the base class, and writing its translation would be to
     * put it somewhere of our own choosing.
     */
    private static void unclip(@Nullable View view) {
        try {
            if (view != null) {
                view.setClipBounds(null);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Hands the row back whole. The base class resets the translation as well; this is cheap. */
    private static void release(@Nullable View view) {
        try {
            if (view == null) {
                return;
            }
            view.setClipBounds(null);
            view.setTranslationY(0f);
        } catch (Throwable ignored) {
        }
    }

    /**
     * @return The view a holder the base class is carrying stands for, or nothing where it cannot
     *         be reached.
     */
    @Nullable
    private static View viewOf(@Nullable Object holder) throws Exception {
        if (holder == null) {
            return null;
        }
        if (theRowsView == null) {
            theRowsView = holder.getClass().getField("itemView");
        }
        Object row = theRowsView.get(holder);
        return row instanceof View ? (View) row : null;
    }
}
