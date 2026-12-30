package app.morphe.extension.syncforreddit.ui.expressive;

import app.morphe.extension.syncforreddit.ui.Ids;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A thread's comments as Material 3 Expressive's segmented group, as the settings are: each
 * comment a segment on the container color, 2dp from the next, the thread's first and last
 * rounded large and the rest small, and the threads apart. Drawn behind the list as its
 * background, from where each row is drawn, while the comments' own fill is made clear through
 * the hook the glass look uses ({@link #clearsTheFill()}).
 *
 * <p>A comment's actions, shown under it once tapped, are a floating toolbar: a pill on the high
 * container, in from the sides.
 */
public final class Threads {
    private Threads() {}

    private static final String LIST = "fragment_comments_recycler_view";
    private static final String INFO = "comment_row_info";
    private static final String ACTIONS = "comment_actions";

    /** @return Whether a comment's own fill is made clear, so its segment shows. */
    public static boolean clearsTheFill() {
        return ExpressiveConfig.styled() && ExpressiveConfig.comments;
    }

    /**
     * Room inside a comment's card. Sync pads a row by its Padding style alone, 16dp at most and
     * 8dp or 10dp for the smallest two, and the card is drawn 8dp in from the screen, so the
     * words had 8dp of room at best and stood against the card's edge at worst. Each side is
     * made up to the card's inset and 16dp more, Material's own for a card, and never brought
     * in. Sync pads the row again every time it is bound, so this never adds up.
     */
    public static void padded(View row) {
        if (row == null || !clearsTheFill()) return;
        float density = row.getResources().getDisplayMetrics().density;
        int wanted = Math.round((8 + 16) * density);
        int side = row.getPaddingRight();
        int more = wanted - side;
        if (more <= 0) return;
        row.setPadding(row.getPaddingLeft() + more, row.getPaddingTop(), side + more,
                row.getPaddingBottom());
    }

    private static final Map<View, Integer> drawnFrom = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Integer> topLevel = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** Each actions row's background and margins before it was made a toolbar. */
    private static final Map<View, Object[]> actions = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return actions.isEmpty() && headers.isEmpty();
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        boolean wanted = on && ExpressiveConfig.comments;
        for (View list : ExpressiveLook.all(root, LIST)) {
            if (!(list instanceof ViewGroup)) continue;
            ViewGroup rows = (ViewGroup) list;
            if (!wanted) {
                if (ExpressiveLook.wearing(list)) ExpressiveLook.giveBack(list);
                apart(rows, false, density);
                continue;
            }
            ExpressiveLook.wear(list, () -> new Segments(dark, density));
            Drawable drawn = list.getBackground();
            if (drawn instanceof Segments && ((Segments) drawn).dark != dark) {
                ExpressiveLook.giveBack(list);
                ExpressiveLook.wear(list, () -> new Segments(dark, density));
            }
            apart(rows, true, density);
            follow(rows);
            headerInTheColumn(rows, wanted, density);
        }
        if (!wanted) {
            for (View list : ExpressiveLook.all(root, LIST)) {
                if (list instanceof ViewGroup) headerInTheColumn((ViewGroup) list, false, 0);
            }
        }
        for (View bar : ExpressiveLook.all(root, ACTIONS)) {
            Object[] had = actions.get(bar);
            if (!wanted) {
                if (had != null) {
                    actions.remove(bar);
                    bar.setBackground((Drawable) had[0]);
                    if (bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams at =
                                (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
                        int[] margins = (int[]) had[1];
                        at.setMargins(margins[0], margins[1], margins[2], margins[3]);
                        bar.setLayoutParams(at);
                    }
                }
                continue;
            }
            if (had == null) {
                int[] margins = new int[4];
                if (bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams at =
                            (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
                    margins = new int[] {at.leftMargin, at.topMargin, at.rightMargin,
                            at.bottomMargin};
                    int side = Math.round(16 * density);
                    at.setMargins(side, Math.round(4 * density), side, Math.round(8 * density));
                    bar.setLayoutParams(at);
                }
                actions.put(bar, new Object[] {bar.getBackground(), margins, 0});
                had = actions.get(bar);
            }
            followTheIndent(bar, density);
            // A step above the comment's segment, which in dark mode is the high container.
            int fill = dark ? Colors.containerHighest(true) : Colors.containerHigh(false);
            if (!(bar.getBackground() instanceof ButtonGroup) || (int) had[2] != fill) {
                bar.setBackground(new ButtonGroup(bar, fill, Colors.secondaryContainer(dark), density));
                had[2] = fill;
            }
            // Drawn again when a vote is cast or taken back, which Sync does without laying
            // anything out; and a cast vote's arrow in the color made for its fill.
            int votes = ButtonGroup.votes(bar, dark);
            if (had.length < 4) {
                had = new Object[] {had[0], had[1], had[2], -1};
                actions.put(bar, had);
            }
            if ((int) had[3] != votes) {
                had[3] = votes;
                bar.invalidate();
            }
        }
    }

    /**
     * The toolbar starts where its comment's words do. At a fixed 16dp it ran across a reply's
     * indent, cutting its line, and stood out of line with the reply it belongs to. Read each
     * frame, since a row is bound again at another depth as the list scrolls.
     */
    private static void followTheIndent(View bar, float density) {
        if (!(bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        // The list's row the bar is in.
        View row = bar;
        while (row.getParent() instanceof View
                && ((View) row.getParent()).getId() != ExpressiveLook.id(LIST)) {
            row = (View) row.getParent();
        }
        // How far in the bar's parent stands within the row.
        int offset = 0;
        for (View at = (View) bar.getParent(); at != null && at != row; ) {
            offset += at.getLeft();
            Object up = at.getParent();
            at = up instanceof View ? (View) up : null;
        }
        int indent = indentOf(row);
        if (indent < 0) return;
        int left = Math.max(Math.round(16 * density), indent - offset);
        ViewGroup.MarginLayoutParams at = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        if (at.leftMargin != left) {
            at.leftMargin = left;
            bar.setLayoutParams(at);
        }
    }

    /**
     * Draws Sync's highlight over a comment in the shape of its segment, rather than square.
     *
     * @param row The comment's {@code CommentRow}, whose canvas this is.
     * @return Whether it was drawn, or Sync's own rectangle is wanted.
     */
    public static boolean highlight(Canvas canvas, Paint paint, View row) {
        Path shape = shapeOf(row);
        if (shape == null) return false;
        canvas.drawPath(shape, paint);
        return true;
    }

    /** The comment whose indent Sync is drawing, between the start and the end of it. */
    @Nullable
    private static java.lang.ref.WeakReference<View> drawing;

    /** Called as Sync starts drawing a comment's indent, and with nothing as it finishes. */
    public static void drawing(@Nullable View row) {
        drawing = row == null ? null : new java.lang.ref.WeakReference<>(row);
    }

    /**
     * Keeps one of Sync's indent lines inside its comment's segment. The lines run the
     * comment's whole height, which put the first of them out past a thread's rounded foot.
     * Only the line is clipped, saved and given back around it: clipping the canvas for the
     * whole of Sync's drawing left rows blank after a thread was folded and opened again.
     *
     * @return Whether the canvas was clipped, so it has to be given back.
     */
    /**
     * A website preview row's panel, a step above what it is drawn on. Sync paints it in the
     * card's color, which in this style is the comment's own segment, so the row stood on the
     * segment with no panel at all and read as an address floating in the comment.
     */
    public static int previewPanel(int sync) {
        if (!ExpressiveConfig.styled()) return sync;
        boolean dark = ExpressiveLook.dark();
        // A see-through step of the words' color, laid over whatever the row stands on. An
        // opaque tone stood apart from an ordinary segment and vanished on a highlighted one,
        // which is what a comment opened from its own link is drawn as (seen on a Fold, dark
        // mode), and on a segment drawn in a color chosen in Theme management.
        return Colors.withAlpha(Colors.onSurface(dark), dark ? 0x24 : 0x14);
    }

    /**
     * The number badge on a preview's picture: the same step as the panel, but solid, since a
     * see-through badge laid over a picture all but disappears into it.
     */
    public static int previewBadge(int sync) {
        if (!ExpressiveConfig.styled()) return sync;
        boolean dark = ExpressiveLook.dark();
        return Colors.blend(Colors.segment(dark), Colors.onSurface(dark), dark ? 0.16f : 0.08f);
    }

    /** Whether replies step in rather than carry Sync's lines: comments as groups, and the switch. */
    public static boolean stepped() {
        return clearsTheFill() && ExpressiveConfig.steppedReplies;
    }

    /**
     * How far in a row's segment starts. Every comment's at the card's 8dp inset; a reply's, with
     * replies stepped, at its own depth, the step being how much further in its words start than
     * a comment at the top of the thread, which Sync's indent works out for each depth.
     */
    static float startOf(ViewGroup list, View row, float density) {
        float side = 8 * density;
        if (!stepped()) return side;
        Integer least = topLevel.get(list);
        int indent = indentOf(row);
        if (least == null || indent < 0) return side;
        return side + Math.max(0, indent - least);
    }

    public static boolean clipLine(Canvas canvas) {
        View row = drawing == null ? null : drawing.get();
        if (row == null) return false;
        Path shape = laidOutShapeOf(row);
        if (shape == null) return false;
        canvas.save();
        canvas.clipPath(shape);
        // Out of the thread's rounded ends altogether, rather than following their curve: the
        // last reply's line ran down into the block's rounded foot.
        canvas.clipRect(-10000f, endsAt[0], 10000f, endsAt[1]);
        return true;
    }

    /**
     * The rows each line clip was worked out for, with the corners it was given, so a row whose
     * corners change is drawn again. A row's drawing is recorded once and replayed, and a clip
     * read off the moment it was recorded stays with it until something asks it to draw again.
     */
    private static final Map<View, Object[]> cornered = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The comment's segment in its own coordinates, from where the list lays its rows out and
     * never from what an animation is doing to them. The collapse animation clips and moves rows
     * as they fold, and a clip worked out from one of those frames was recorded into the row's
     * drawing and kept: rows were left blank after a thread was folded and opened again.
     */
    @Nullable
    private static Path laidOutShapeOf(View row) {
        if (!clearsTheFill()) return null;
        View item = row;
        float x = 0;
        float y = 0;
        while (item.getParent() instanceof View
                && ((View) item.getParent()).getId() != ExpressiveLook.id(LIST)) {
            x += item.getLeft();
            y += item.getTop();
            item = (View) item.getParent();
        }
        if (!(item.getParent() instanceof ViewGroup)) return null;
        ViewGroup list = (ViewGroup) item.getParent();
        if (indentOf(item) < 0 || item.getHeight() <= 0) return null;
        float density = row.getResources().getDisplayMetrics().density;
        boolean first = beginsAThread(list, item, density);
        boolean last = endsAThread(list, item, density);
        cornered.put(item, new Object[] {first, last, row});
        RectF segment = new RectF();
        float[] radii = new float[8];
        shape(list, item, neighbour(list, item, -1, false), neighbour(list, item, 1, false), first,
                last, item.getLeft(), item.getTop(), item.getHeight(), density, segment, radii);
        segment.offset(-item.getLeft() - x, -item.getTop() - y);
        float big = 20 * density - 0.5f;
        endsAt[0] = segment.top + (Math.max(radii[1], radii[3]) >= big ? radii[1] : 0);
        endsAt[1] = segment.bottom - (Math.max(radii[5], radii[7]) >= big ? radii[7] : 0);
        Path shape = new Path();
        shape.addRoundRect(segment, radii, Path.Direction.CW);
        return shape;
    }

    /** Where the last shape worked out lets its lines run, top and bottom, past its rounded ends. */
    private static final float[] endsAt = new float[2];

    /** Whether the row laid out after this one begins a new thread, or there is none. */
    private static boolean endsAThread(ViewGroup list, View row, float density) {
        View next = null;
        for (int at = 0; at < list.getChildCount(); at++) {
            View other = list.getChildAt(at);
            if (other == row || other.getVisibility() != View.VISIBLE || other.getHeight() <= 0
                    || leavingBeside(row, other)
                    || other.getTop() <= row.getTop() || indentOf(other) < 0) {
                continue;
            }
            if (next == null || other.getTop() < next.getTop()) next = other;
        }
        return next == null || beginsAThread(list, next, density);
    }

    /** Draws again any row whose corners have changed since its lines were clipped. */
    private static void recornered(ViewGroup list, float density) {
        for (int at = 0; at < list.getChildCount(); at++) {
            View item = list.getChildAt(at);
            Object[] was = cornered.get(item);
            if (was == null || indentOf(item) < 0) continue;
            boolean first = beginsAThread(list, item, density);
            boolean last = endsAThread(list, item, density);
            if (first != (Boolean) was[0] || last != (Boolean) was[1]) {
                cornered.remove(item);
                ((View) was[2]).invalidate();
            }
        }
    }

    /** The comment's segment in its own coordinates, or nothing where none is drawn. */
    @Nullable
    private static Path shapeOf(View row) {
        if (!clearsTheFill()) return null;
        // The row of the list the comment belongs to, and how far into it the comment sits.
        View item = row;
        float x = 0;
        float y = 0;
        while (item.getParent() instanceof View
                && ((View) item.getParent()).getId() != ExpressiveLook.id(LIST)) {
            x += item.getLeft();
            y += item.getTop();
            item = (View) item.getParent();
        }
        if (!(item.getParent() instanceof ViewGroup)) return null;
        ViewGroup list = (ViewGroup) item.getParent();
        float density = row.getResources().getDisplayMetrics().density;
        float[] radii = new float[8];
        RectF segment = new RectF();
        if (!segmentOf(list, item, density, segment, radii)) return null;
        // In the comment's own coordinates.
        segment.offset(-item.getX() - x, -item.getY() - y);
        Path shape = new Path();
        shape.addRoundRect(segment, radii, Path.Direction.CW);
        return shape;
    }

    /**
     * Where a row's segment is drawn in the list, and how round each corner is: the thread's first
     * and last rounded large, the rest small, a little apart.
     *
     * @return Whether the row is a comment, and so has a segment.
     */
    static boolean segmentOf(ViewGroup list, View row, float density, RectF out, float[] radii) {
        if (indentOf(row) < 0 || row.getHeight() <= 0) return false;
        boolean first = beginsAThread(list, row, density);
        View next = null;
        View leaving = null;
        for (int at = 0; at < list.getChildCount(); at++) {
            View other = list.getChildAt(at);
            if (other == row || other.getVisibility() != View.VISIBLE || other.getHeight() <= 0
                    || other.getY() <= row.getY() || indentOf(other) < 0) {
                continue;
            }
            if (leavingBeside(row, other)) {
                if (leaving == null || other.getY() < leaving.getY()) leaving = other;
                continue;
            }
            if (next == null || other.getY() < next.getY()) next = other;
        }
        boolean last = next == null || beginsAThread(list, next, density);
        // How far this row's foot has rounded, in step with what a fold is doing beside it: the
        // replies folding away from under it fade out as it rounds, and replies being opened
        // under it fade in as it squares. Decided all at once, the corners snapped at one end of
        // the fold or the other, which read as a flash.
        float round = 0f;
        if (last && leaving != null && (next == null || leaving.getY() < next.getY())) {
            last = false;
            round = 1f - leaving.getAlpha();
        } else if (!last && next.getAlpha() < 0.999f) {
            round = 1f - next.getAlpha();
        }
        shape(list, row, first ? null : neighbour(list, row, -1, true), last ? null : next, first,
                last, row.getX(), row.getY(), drawnHeight(row), density, out, radii);
        if (round > 0f) {
            float big = 20 * density;
            for (int corner = 4; corner < 8; corner++) {
                radii[corner] = radii[corner] + (big - radii[corner]) * round;
            }
        }
        return true;
    }

    /**
     * Whether a row next to this one is being folded away while this one is not. It is left out
     * of what decides this row's corners: as it moved past the rows rising to meet it, the
     * comment above it and the comment below flipped between round and square corners from frame
     * to frame.
     */
    private static boolean leavingBeside(View row, View other) {
        try {
            return app.morphe.extension.syncforreddit.ui.comments.CollapseAnimation.isLeaving(other)
                    && !app.morphe.extension.syncforreddit.ui.comments.CollapseAnimation.isLeaving(row);
        } catch (Throwable ex) {
            return false;
        }
    }

    /** Whether a thread's replies are drawn as one block with a line between each. */
    static boolean joined() {
        return clearsTheFill() && ExpressiveConfig.joinedReplies;
    }

    /** How round the outer corner of a step is, where replies are joined and stepped. */
    private static final float STEP_DP = 12;

    /**
     * A row's segment, at {@code left}, {@code top} in the list, {@code height} tall, and how
     * round each corner is. Apart, the thread's first and last are rounded large and the rest
     * small, a little apart. Joined, the rows meet with square corners, and where replies are
     * stepped a row's corner that stands out past its neighbour's start is rounded, so the
     * thread reads as one stepped shape.
     */
    private static void shape(ViewGroup list, View row, @Nullable View above,
            @Nullable View below, boolean first, boolean last, float left, float top,
            float height, float density, RectF out, float[] radii) {
        boolean join = joined();
        float half = join ? 0 : density;
        float side = 8 * density;
        float start = startOf(list, row, density);
        out.set(left + start, top + (first ? 0 : half), left + row.getWidth() - side,
                top + height - (last ? 0 : half));
        float big = 20 * density;
        float small = join ? 0 : 4 * density;
        float topLeft = first ? big : small;
        float bottomLeft = last ? big : small;
        if (join && !first && above != null) {
            float by = startOf(list, above, density) - start;
            if (by > 0.5f) topLeft = Math.min(STEP_DP * density, by / 2f);
        }
        if (join && !last && below != null) {
            float by = startOf(list, below, density) - start;
            if (by > 0.5f) bottomLeft = Math.min(STEP_DP * density, by / 2f);
        }
        float topRight = first ? big : small;
        float bottomRight = last ? big : small;
        float[] corners = {topLeft, topLeft, topRight, topRight, bottomRight, bottomRight,
                bottomLeft, bottomLeft};
        System.arraycopy(corners, 0, radii, 0, 8);
    }

    /**
     * The comment row next above ({@code -1}) or below ({@code 1}) this one, by where it is
     * drawn ({@code drawn}) or laid out.
     */
    @Nullable
    private static View neighbour(ViewGroup list, View row, int way, boolean drawn) {
        float at = drawn ? row.getY() : row.getTop();
        View best = null;
        float bestAt = 0;
        for (int i = 0; i < list.getChildCount(); i++) {
            View other = list.getChildAt(i);
            if (other == row || other.getVisibility() != View.VISIBLE || other.getHeight() <= 0
                    || leavingBeside(row, other)
                    || indentOf(other) < 0) {
                continue;
            }
            float y = drawn ? other.getY() : other.getTop();
            if (way > 0 ? y <= at : y >= at) continue;
            if (best == null || (way > 0 ? y < bestAt : y > bestAt)) {
                best = other;
                bestAt = y;
            }
        }
        return best;
    }

    private static float drawnHeight(View row) {
        Rect clip = row.getClipBounds();
        return clip != null ? Math.min(row.getHeight(), clip.bottom) : row.getHeight();
    }

    /** The post's row at the head of a thread, and the outline it had, where it is rounded. */
    private static final Map<View, Object[]> headers = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The post at the head of a thread as a rounded card in line with the comments, where the
     * thread is a column in the middle of the screen: a thread opened on its own in tablet mode.
     * There it stood square-cornered and a little wider than the groups under it. On a phone it
     * runs from edge to edge as the page's own header, and is left so.
     */
    private static void headerInTheColumn(ViewGroup list, boolean wanted, float density) {
        for (int at = 0; at < list.getChildCount(); at++) {
            View row = list.getChildAt(at);
            if (indentOf(row) >= 0) continue;
            View buttons = row.findViewById(ExpressiveLook.id("holder_card_generic_buttons"));
            boolean post = buttons != null
                    || row.findViewById(ExpressiveLook.id("holder_card_generic_title")) != null;
            if (!post) continue;
            boolean column = wanted && row.getLeft() > 0 && row.getRight() < list.getWidth();
            Object[] had = headers.get(row);
            int side = Math.round(8 * density);
            if (column && had == null) {
                // Cut in to the groups' edges, which keeps the title where a comment's words
                // are; the buttons at its end are brought in by as much, or the cut took the
                // edge off the menu's chevron.
                Integer end = null;
                if (buttons != null) {
                    end = buttons.getPaddingRight();
                    buttons.setPadding(buttons.getPaddingLeft(), buttons.getPaddingTop(),
                            end + side, buttons.getPaddingBottom());
                }
                headers.put(row, new Object[] {row.getOutlineProvider(), row.getClipToOutline(),
                        buttons, end});
                float corner = 24 * density;
                row.setOutlineProvider(new android.view.ViewOutlineProvider() {
                    @Override
                    public void getOutline(View of, android.graphics.Outline outline) {
                        outline.setRoundRect(side, 0, of.getWidth() - side, of.getHeight(), corner);
                    }
                });
                row.setClipToOutline(true);
            } else if (!column && had != null) {
                headers.remove(row);
                row.setOutlineProvider((android.view.ViewOutlineProvider) had[0]);
                row.setClipToOutline((Boolean) had[1]);
                if (had[2] != null && had[3] != null) {
                    View held = (View) had[2];
                    held.setPadding(held.getPaddingLeft(), held.getPaddingTop(), (Integer) had[3],
                            held.getPaddingBottom());
                }
            }
        }
    }

    /** Redraws the segments where any row has moved since the last frame, and not otherwise. */
    private static void follow(ViewGroup list) {
        int hash = 17;
        for (int at = 0; at < list.getChildCount(); at++) {
            View row = list.getChildAt(at);
            Rect clip = row.getClipBounds();
            hash = 31 * hash + Math.round(row.getY());
            hash = 31 * hash + row.getHeight();
            hash = 31 * hash + (clip == null ? -1 : clip.bottom);
            hash = 31 * hash + (row.getVisibility() == View.VISIBLE ? 1 : 0);
        }
        Integer was = drawnFrom.put(list, hash);
        if (was == null || was != hash) {
            list.invalidate();
            recornered(list, list.getResources().getDisplayMetrics().density);
        }
    }

    /** @return How far in a comment's words begin, or -1 for a row that is not a comment. */
    static int indentOf(View row) {
        View info = row.findViewById(ExpressiveLook.id(INFO));
        if (info != null) {
            int left = 0;
            for (View at = info; at != null && at != row; ) {
                left += at.getLeft();
                Object up = at.getParent();
                at = up instanceof View ? (View) up : null;
            }
            return left;
        }
        if (row instanceof TextView && Ids.className(row).equals("LoadingTextView")) {
            return ((TextView) row).getTotalPaddingLeft();
        }
        return -1;
    }

    /** Each comment row's own top margin, before a thread was set apart from the one above. */
    private static final Map<View, Integer> topMargins = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The threads apart: a row that begins a thread is at least 8dp below the comment above it.
     * The segments only part by 2dp inside a thread and the first and last of a thread are drawn
     * flush with their rows, so where Sync leaves no room between top-level comments (its *Top
     * level comment padding* turned off) one thread ran straight into the next, and with every
     * thread collapsed the page read as one long block. Only what is missing is added, measured
     * from the room Sync already leaves: adding a fixed 12dp stacked on Sync's own padding where
     * that was on and set the threads far apart. A margin rather than a smaller segment, which
     * would have cut into the room above the author's name. Worked out every frame, since a
     * recycled row may begin a thread in one place and be a reply in the next; the row under the
     * post is left as it was.
     */
    private static void apart(ViewGroup list, boolean wanted, float density) {
        // Never while a fold or anything else is animating: a margin changed then sends the
        // list into another layout, which starts the animation over from somewhere else. That
        // was the collapse playing twice and the comments below jumping as a thread opened
        // (issue #78). The rows taken away are also laid out wherever the list likes then, so
        // the room between rows cannot be read until it settles.
        if (wanted && animating(list)) return;
        int least = Math.round(8 * density);
        View above = null;
        List<View> rows = new ArrayList<>();
        for (int at = 0; at < list.getChildCount(); at++) rows.add(list.getChildAt(at));
        java.util.Collections.sort(rows, (a, b) -> Integer.compare(a.getTop(), b.getTop()));
        List<Object[]> moved = new ArrayList<>();
        for (View row : rows) {
            if (!(row.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
                above = row;
                continue;
            }
            ViewGroup.MarginLayoutParams at = (ViewGroup.MarginLayoutParams) row.getLayoutParams();
            if (wanted && above == null) {
                // The top row on the screen has nothing above it to measure from, so its room
                // is left as it is. Taking it away as the row above scrolled off moved the list
                // by 8dp, which brought that row back and the room with it: a slow drag over
                // collapsed threads went back and forth on the spot (issue #95).
                above = row;
                continue;
            }
            Integer own = topMargins.get(row);
            int base = own != null ? own : at.topMargin;
            int want = base;
            if (wanted && indentOf(row) >= 0 && above != null && indentOf(above) >= 0
                    && beginsAThread(list, row, density)) {
                // The room Sync leaves, without what was added here.
                int sync = row.getTop() - (at.topMargin - base) - above.getBottom();
                want = base + Math.max(0, least - sync);
            }
            if (at.topMargin != want) {
                if (own == null) topMargins.put(row, base);
                if (wanted) moved.add(new Object[] {row, want - at.topMargin});
                at.topMargin = want;
                row.setLayoutParams(at);
            }
            if (!wanted && own != null && at.topMargin == base) topMargins.remove(row);
            above = row;
        }
        if (!moved.isEmpty()) slide(list, moved);
    }

    /**
     * Eases the rows a margin change moved into their new places, rather than letting them jump.
     * A row arriving during a fold still carries the margin of what it was last used for, and as
     * that is put right once the list is still, the rows below it moved by the difference in a
     * single frame. They are drawn where they were on the frame after the layout and slid home.
     */
    private static void slide(ViewGroup list, List<Object[]> moved) {
        list.getViewTreeObserver().addOnPreDrawListener(
                new android.view.ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        list.getViewTreeObserver().removeOnPreDrawListener(this);
                        for (int at = 0; at < list.getChildCount(); at++) {
                            View row = list.getChildAt(at);
                            int by = 0;
                            for (Object[] change : moved) {
                                View changed = (View) change[0];
                                if (changed.getParent() == list && row.getTop() >= changed.getTop()) {
                                    by += (Integer) change[1];
                                }
                            }
                            if (by == 0) continue;
                            row.setTranslationY(row.getTranslationY() - by);
                            row.animate().translationY(0f).setDuration(150)
                                    .setInterpolator(new android.view.animation.DecelerateInterpolator())
                                    .start();
                        }
                        return true;
                    }
                });
    }

    /** Whether any row is moved, faded, or cut short, as one is while the list animates. */
    private static boolean animating(ViewGroup list) {
        if (list.isLayoutRequested()) return true;
        for (int at = 0; at < list.getChildCount(); at++) {
            View row = list.getChildAt(at);
            if (row.getTranslationY() != 0f || row.getTranslationX() != 0f
                    || row.getAlpha() != 1f
                    || (android.os.Build.VERSION.SDK_INT >= 18 && row.getClipBounds() != null)) {
                return true;
            }
        }
        return false;
    }

    private static boolean beginsAThread(ViewGroup list, View row, float density) {
        int indent = indentOf(row);
        if (indent < 0) return false;
        Integer least = topLevel.get(list);
        if (least == null || indent < least) {
            topLevel.put(list, indent);
            least = indent;
        }
        return indent <= least + Math.round(2 * density);
    }

    private static final class Segments extends Drawable {
        final boolean dark;
        private final float density;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF segment = new RectF();

        /**
         * Holds no view: the drawing is kept in a weak map keyed by the list it is drawn behind,
         * and a value that held its own key would keep the list, and its screen, for good. The
         * list is the drawing's callback, which Android holds weakly.
         */
        Segments(boolean dark, float density) {
            this.dark = dark;
            this.density = density;
            fill.setColor(Colors.segment(dark));
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            if (!(getCallback() instanceof ViewGroup)) return;
            ViewGroup list = (ViewGroup) getCallback();
            List<View> rows = new ArrayList<>();
            for (int at = 0; at < list.getChildCount(); at++) {
                View row = list.getChildAt(at);
                if (row.getVisibility() == View.VISIBLE && row.getHeight() > 0
                        && indentOf(row) >= 0) {
                    rows.add(row);
                }
            }
            if (rows.isEmpty()) return;
            // The shallowest indent first, which says what begins a thread.
            for (View row : rows) beginsAThread(list, row, density);
            float[] radii = new float[8];
            int opaque = Colors.segment(dark) >>> 24;
            if (!joined()) {
                for (View row : rows) {
                    if (row.getAlpha() < 0.01f) continue;
                    if (!segmentOf(list, row, density, segment, radii)) continue;
                    path.reset();
                    path.addRoundRect(segment, radii, Path.Direction.CW);
                    // At the row's own opacity: a comment fading away as its thread folded left
                    // its segment behind at full strength, an odd box over the comments below.
                    fill.setAlpha(Math.round(opaque * row.getAlpha()));
                    canvas.drawPath(path, fill);
                }
                fill.setAlpha(opaque);
                return;
            }
            // Joined: each thread as one shape, so no seam shows where its rows meet while they
            // move, with the inside corners of its steps filled round and a fine line between
            // each comment.
            java.util.Collections.sort(rows, (a, b) -> Float.compare(a.getY(), b.getY()));
            // A divider in the outline variant, a dp thick: at 60% and half a dp it was too
            // faint to see where one comment ended.
            line.setColor(Colors.outlineVariant(dark) | 0xFF000000);
            float hair = Math.max(1f, density);
            View above = null;
            RectF aboveSegment = new RectF();
            path.reset();
            for (View row : rows) {
                if (row.getAlpha() < 0.999f) {
                    // Fading, as a fold does: drawn on its own at its own opacity, out of the
                    // thread's shape, so it fades with its words.
                    if (row.getAlpha() >= 0.01f && segmentOf(list, row, density, segment, radii)) {
                        Path alone = new Path();
                        alone.addRoundRect(segment, radii, Path.Direction.CW);
                        fill.setAlpha(Math.round(opaque * row.getAlpha()));
                        canvas.drawPath(alone, fill);
                        fill.setAlpha(opaque);
                        // Its line over it fades with it too, rather than going in one frame.
                        if (above != null && !beginsAThread(list, row, density)) {
                            dividers.add(new float[] {Math.max(segment.left, aboveSegment.left),
                                    segment.top, segment.right, list.indexOfChild(row),
                                    row.getAlpha()});
                        }
                    }
                    continue;
                }
                if (!segmentOf(list, row, density, segment, radii)) continue;
                boolean starts = above == null || beginsAThread(list, row, density);
                if (starts && !path.isEmpty()) {
                    canvas.drawPath(path, fill);
                    path.reset();
                }
                Path one = new Path();
                one.addRoundRect(segment, radii, Path.Direction.CW);
                path.op(one, Path.Op.UNION);
                if (!starts) {
                    float y = segment.top;
                    float r = STEP_DP * density;
                    if (segment.left > aboveSegment.left + 0.5f) {
                        // Stepping in: the corner under the comment above, left of this one.
                        float fillet = Math.min(r, (segment.left - aboveSegment.left) / 2f);
                        path.op(fillet(segment.left, y, fillet, true), Path.Op.UNION);
                    } else if (segment.left < aboveSegment.left - 0.5f) {
                        // Stepping out: the corner over this one, left of the comment above.
                        float fillet = Math.min(r, (aboveSegment.left - segment.left) / 2f);
                        path.op(fillet(aboveSegment.left, y, fillet, false), Path.Op.UNION);
                    }
                }
                if (!starts) dividers.add(new float[] {Math.max(segment.left, aboveSegment.left),
                        segment.top, segment.right, list.indexOfChild(row), 1f});
                above = row;
                aboveSegment.set(segment);
            }
            if (!path.isEmpty()) canvas.drawPath(path, fill);
            for (float[] at : dividers) {
                View row = list.getChildAt((int) at[3]);
                float from = stepped() ? at[0] + 16 * density
                        : Math.max(at[0], row.getX() + indentOf(row) - 4 * density);
                float to = at[2] - 12 * density;
                int was = line.getAlpha();
                line.setAlpha(Math.round(was * at[4]));
                if (to > from) canvas.drawRect(from, at[1] - hair / 2f, to, at[1] + hair / 2f, line);
                line.setAlpha(was);
            }
            dividers.clear();
        }

        private final Paint line = new Paint();
        private final List<float[]> dividers = new ArrayList<>();

        /**
         * The inside corner where two joined rows of different steps meet, at {@code x} on the
         * line between them: a square of {@code r} with a quarter circle taken out, below the
         * line where the lower row steps in, above it where it steps out.
         */
        private static Path fillet(float x, float y, float r, boolean below) {
            Path square = new Path();
            float top = below ? y : y - r;
            square.addRect(x - r, top, x, top + r, Path.Direction.CW);
            Path round = new Path();
            round.addCircle(x - r, below ? y + r : y - r, r, Path.Direction.CW);
            square.op(round, Path.Op.DIFFERENCE);
            return square;
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(@Nullable ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
