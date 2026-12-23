package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A row of Sync's buttons as Material 3 Expressive's connected button group: each button its own
 * segment, 2dp from the next, round at the group's two ends and 8dp at the corners between,
 * and a cast vote filled in the secondary container and rounded all round. One drawable on
 * the row, read from where its buttons are laid out, so a button Sync hides takes its
 * segment with it.
 */
public final class ButtonGroup extends Drawable {
    private final android.graphics.Paint paint =
            new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final float[] radii = new float[8];
    private final java.lang.ref.WeakReference<View> bar;
    private final int fill;
    private final int chosen;
    private final float density;

    ButtonGroup(View bar, int fill, int chosen, float density) {
        this.bar = new java.lang.ref.WeakReference<>(bar);
        this.fill = fill;
        this.chosen = chosen;
        this.density = density;
    }

    static boolean isSave(View button) {
        return button.getClass().getSimpleName().equals("SaveButton");
    }

    static boolean isVote(View button) {
        String name = button.getClass().getSimpleName();
        return name.equals("UpvoteButton") || name.equals("DownvoteButton");
    }

    @Override
    public void draw(@NonNull android.graphics.Canvas canvas) {
        View row = bar.get();
        if (!(row instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) row;
        java.util.List<View> shown = new java.util.ArrayList<>();
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0) shown.add(child);
        }
        float gap = 2 * density;
        float inner = 8 * density;
        for (int at = 0; at < shown.size(); at++) {
            View child = shown.get(at);
            float tall = Math.min(child.getHeight(), 40 * density);
            float top = child.getTop() + (child.getHeight() - tall) / 2f;
            rect.set(child.getLeft() + (at > 0 ? gap / 2f : 0f), top,
                    child.getRight() - (at < shown.size() - 1 ? gap / 2f : 0f), top + tall);
            boolean voted = isVote(child)
                    && app.morphe.extension.syncforreddit.ui.glass.GlassVotes.isVoted(child);
            float full = tall / 2f;
            float start = at == 0 || voted ? full : inner;
            float end = at == shown.size() - 1 || voted ? full : inner;
            radii[0] = radii[1] = radii[6] = radii[7] = start;
            radii[2] = radii[3] = radii[4] = radii[5] = end;
            path.reset();
            path.addRoundRect(rect, radii, Path.Direction.CW);
            paint.setColor(voted ? chosen : fill);
            canvas.drawPath(path, paint);
        }
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(@Nullable android.graphics.ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return android.graphics.PixelFormat.TRANSLUCENT;
    }

    /**
     * The buttons that are votes in a group, as a bitmask of which are cast, with each cast
     * vote's arrow inked for its fill. Asked each frame, so the group is drawn again only when
     * a vote changes, which Sync does without laying anything out.
     */
    static int votes(View bar, boolean dark) {
        int votes = 0;
        if (!(bar instanceof ViewGroup)) return 0;
        ViewGroup group = (ViewGroup) bar;
        for (int at = 0; at < group.getChildCount(); at++) {
            View button = group.getChildAt(at);
            if (!isVote(button)) continue;
            boolean voted = app.morphe.extension.syncforreddit.ui.glass.GlassVotes.isVoted(button);
            if (voted) votes |= 1 << at;
            Votes.inkOnTheFill(button, voted, dark);
        }
        // The rest of the row in the same color as an arrow at rest, or the arrows read as a
        // different gray from their neighbors. A saved bookmark is Sync's gold, told by its
        // filter differing from the others', and kept.
        android.graphics.ColorFilter plain = null;
        for (int at = 0; at < group.getChildCount() && plain == null; at++) {
            View button = group.getChildAt(at);
            if (button instanceof android.widget.ImageView && !isVote(button) && !isSave(button)) {
                plain = Votes.syncFilter(button);
            }
        }
        for (int at = 0; at < group.getChildCount(); at++) {
            View button = group.getChildAt(at);
            if (!(button instanceof android.widget.ImageView) || isVote(button)) continue;
            boolean saved = isSave(button) && plain != null && !plain.equals(Votes.syncFilter(button));
            if (saved) Votes.giveBack(button);
            else Votes.inkOnTheFill(button, false, dark);
        }
        return votes;
    }
}
