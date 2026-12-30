package app.morphe.extension.syncforreddit.ui.expressive;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * The score chip Slides and a thread's own post carry, drawn as the cards' vote group: the up
 * arrow, the score, and the down arrow as three segments 2dp apart, round at the group's ends
 * and 8dp between, and a cast vote's arrow filled in the secondary container and rounded all
 * round. Sync draws the chip as one text view, its arrows as the text's start and end
 * drawables, and tells a tap on its left half from one on its right; its own press is a ripple
 * in the whole chip turned to the vote's color, which is masked away so the half to be voted is
 * pressed instead.
 */
final class ChipVotes extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();
    private final float[] radii = new float[8];
    private final java.lang.ref.WeakReference<TextView> chip;
    private final int fill;
    private final int chosen;
    private final int layer;
    private final int ink;
    /** An arrow not voted, in the color every view's icons are. */
    private final int rest;
    private final float density;
    /** Which half is held: 0 the up arrow's, 1 the down arrow's, -1 neither. */
    int held = -1;
    /** The votes the arrows were last inked for, so a filter is set only when one changes. */
    private int inked = -1;

    private ChipVotes(TextView chip, boolean dark, float density) {
        this.chip = new java.lang.ref.WeakReference<>(chip);
        this.fill = Colors.containerHigh(dark);
        this.chosen = Colors.secondaryContainer(dark);
        this.layer = Colors.stateLayer(dark);
        this.ink = Colors.onSecondaryContainer(dark);
        this.rest = Colors.onSurfaceVariant(dark);
        this.density = density;
    }

    /** Each chip's foreground before it was taken off, given back where the style is off. */
    private static final Map<View, Object[]> had = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean isVoting(View view) {
        return view instanceof TextView && view.getClass().getSimpleName().equals("VotingChip");
    }

    @SuppressLint("ClickableViewAccessibility")
    static void wear(TextView chip, boolean dark, float density) {
        if (!had.containsKey(chip)) {
            had.put(chip, new Object[] {chip.getForeground(), chip.getCompoundDrawablePadding()});
        }
        // Room for the score inside its own segment. Each arrow's segment reaches past the arrow
        // by the chip's padding, and Sync leaves only 8dp between an arrow and the score, so the
        // number stood hard against its segment's sides.
        int room = chip.getPaddingLeft() + Math.round(12 * density);
        if (chip.getCompoundDrawablePadding() != room) chip.setCompoundDrawablePadding(room);
        ChipVotes worn = new ChipVotes(chip, dark, density);
        chip.setBackground(worn);
        // Sync turns its foreground ripple to the vote's color as it is touched, and reads which
        // half was touched only where the foreground is a ripple: with none, a tap voted nothing.
        // So it keeps a ripple, masked by nothing, which Sync colors and which never shows.
        chip.setForeground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0), null,
                new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT)));
        chip.setOnTouchListener((view, event) -> {
            if (!(view.getBackground() instanceof ChipVotes)) return false;
            ChipVotes votes = (ChipVotes) view.getBackground();
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                // Sync's own split: the right half votes down.
                votes.held = event.getX() > view.getWidth() / 2f ? 1 : 0;
                votes.invalidateSelf();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                view.postDelayed(() -> {
                    votes.held = -1;
                    votes.invalidateSelf();
                }, 120);
            }
            return false;
        });
    }

    /** Each chip's own icons, start and end, before the views' shared ones were put in. */
    private static final Map<View, Drawable[]> icons = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** The icons put in, to tell whether Sync has put its own back. */
    private static final Map<View, Drawable[]> given = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The icons the cards' buttons wear, in the chip: Sync draws the chip's votes as chevrons
     * and its comment count as a round bubble, beside cards whose buttons are arrows and a
     * square bubble, so the same post read as two different controls from one view to the next.
     * These are the drawables the icon sets stand in for, so the two agree in any set. Asked
     * each frame, and put back only where Sync has given the chip its own again.
     */
    static void icons(TextView chip, float density) {
        boolean voting = isVoting(chip);
        Drawable[] now = chip.getCompoundDrawables();
        Drawable[] ours = given.get(chip);
        if (ours != null && now[0] == ours[0] && now[2] == ours[2]) return;
        if (!icons.containsKey(chip)) icons.put(chip, now.clone());
        Drawable start;
        Drawable end;
        if (voting) {
            start = Cards.icon(chip.getContext(), "outline_arrow_upward_24", 20 * density);
            end = Cards.icon(chip.getContext(), "outline_arrow_downward_24", 20 * density);
        } else {
            start = Cards.icon(chip.getContext(), Cards.COMMENT_ICON, 18 * density);
            end = now[2];
        }
        if (start == null) return;
        chip.setCompoundDrawables(start, now[1], end, now[3]);
        given.put(chip, new Drawable[] {start, null, end, null});
        if (chip.getBackground() instanceof ChipVotes) {
            ((ChipVotes) chip.getBackground()).inked = -1;
        }
    }

    /** Each chip's text color, size, and typeface before it was given the cards'. */
    private static final Map<View, Object[]> looks = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The words as the cards' controls have them: 14sp in the medium weight, on the surface's
     * color, and a score in the vote's own color once one is cast, with the comment icon in
     * Material's icon color. Sync's slide draws its score bold in its accent and sizes both by
     * the slide's own description size. Asked each frame, since Sync colors the chip again as it
     * binds a post.
     */
    static void look(TextView chip, boolean dark) {
        if (!looks.containsKey(chip)) {
            looks.put(chip, new Object[] {chip.getTextColors(), chip.getTextSize(),
                    chip.getTypeface(), chip.getCompoundDrawableTintList(),
                    chip.getCompoundDrawablePadding(), chip.getPaddingLeft(), chip.getPaddingRight()});
        }
        int color = Colors.onSurface(dark);
        if (isVoting(chip)) {
            xa.d post = postOf(chip);
            try {
                if (post != null && post.Z()) color = Colors.primary(dark);
                else if (post != null && post.W()) color = Colors.onTertiaryContainer(dark);
            } catch (Throwable ignored) {
                // Drawn as not voted.
            }
        } else {
            // Spaced as the cards' comment pill is: 8dp between the bubble and the count, 14dp
            // before the bubble, and 16dp after the count. Sync's slide sat them closer.
            float density = chip.getResources().getDisplayMetrics().density;
            int gap = Math.round(8 * density);
            int start = Math.round(14 * density);
            int end = Math.round(16 * density);
            if (chip.getCompoundDrawablePadding() != gap) chip.setCompoundDrawablePadding(gap);
            if (chip.getPaddingLeft() != start || chip.getPaddingRight() != end) {
                chip.setPadding(start, chip.getPaddingTop(), end, chip.getPaddingBottom());
            }
            android.content.res.ColorStateList icon =
                    android.content.res.ColorStateList.valueOf(Colors.onSurfaceVariant(dark));
            if (chip.getCompoundDrawableTintList() == null
                    || chip.getCompoundDrawableTintList().getDefaultColor() != icon.getDefaultColor()) {
                chip.setCompoundDrawableTintList(icon);
            }
        }
        if (chip.getCurrentTextColor() != color) chip.setTextColor(color);
        float size = 14 * chip.getResources().getDisplayMetrics().scaledDensity;
        if (Math.abs(chip.getTextSize() - size) > 0.5f) {
            chip.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14);
        }
        // Sync's own medium, which the Fonts patch answers with the app font. The system's
        // sans-serif-medium was asked for here once, and the Fonts patch gives any text in the
        // system's sans the app font: the two took turns on every layout pass, which kept the
        // post's header laying itself out and stopped a slow swipe right from closing the post.
        android.graphics.Typeface medium;
        try {
            medium = t7.r0.d(2);
        } catch (Throwable ex) {
            medium = android.graphics.Typeface.create("sans-serif-medium",
                    android.graphics.Typeface.NORMAL);
        }
        if (medium != null && (chip.getTypeface() == null || !chip.getTypeface().equals(medium))) {
            chip.setTypeface(medium);
        }
    }

    /** Sync's own colors and type back on a chip, where the views are not matched in them. */
    static void ownLook(TextView words) {
        Object[] look = looks.remove(words);
        if (look == null) return;
        words.setTextColor((android.content.res.ColorStateList) look[0]);
        words.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, (Float) look[1]);
        words.setTypeface((android.graphics.Typeface) look[2]);
        words.setCompoundDrawableTintList((android.content.res.ColorStateList) look[3]);
        if (look.length > 6 && !isVoting(words)) {
            words.setCompoundDrawablePadding((Integer) look[4]);
            words.setPadding((Integer) look[5], words.getPaddingTop(), (Integer) look[6],
                    words.getPaddingBottom());
        }
        if (words.getBackground() instanceof ChipVotes) ((ChipVotes) words.getBackground()).inked = -1;
    }

    /** Sync's own icons back on a chip, where the views are not matched in them. */
    static void ownIcons(TextView words) {
        Drawable[] own = icons.remove(words);
        given.remove(words);
        if (own != null) words.setCompoundDrawables(own[0], own[1], own[2], own[3]);
    }

    static void giveBack(View chip) {
        if (chip instanceof TextView) {
            ownLook((TextView) chip);
            ownIcons((TextView) chip);
        }
        Object[] was = had.remove(chip);
        if (was == null) return;
        chip.setForeground((Drawable) was[0]);
        if (chip instanceof TextView && was.length > 1) {
            ((TextView) chip).setCompoundDrawablePadding((Integer) was[1]);
        }
        chip.setOnTouchListener(null);
        if (chip instanceof TextView) {
            for (Drawable arrow : ((TextView) chip).getCompoundDrawables()) {
                if (arrow != null) arrow.clearColorFilter();
            }
        }
    }

    /** The post the chip was bound to: its one field of Sync's post type. */
    @Nullable
    private static xa.d postOf(View chip) {
        try {
            for (Class<?> type = chip.getClass(); type != null && type != TextView.class;
                 type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (field.getType() != xa.d.class) continue;
                    field.setAccessible(true);
                    return (xa.d) field.get(chip);
                }
            }
        } catch (Throwable ignored) {
            // Drawn as not voted.
        }
        return null;
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        TextView view = chip.get();
        if (view == null) return;
        android.graphics.Rect bounds = getBounds();
        float width = bounds.width();
        float tall = Math.min(40 * density, bounds.height());
        float top = bounds.top + (bounds.height() - tall) / 2f;
        Drawable[] arrows = view.getCompoundDrawables();
        int upWide = wide(arrows[0]);
        int downWide = wide(arrows[2]);
        // Each arrow centered in its own segment, as wide as its padding on both sides.
        float upEnd = bounds.left + view.getPaddingLeft() * 2f + upWide;
        float downStart = bounds.right - view.getPaddingRight() * 2f - downWide;
        float gap = 2 * density;
        boolean three = downStart - upEnd > 8 * density;
        if (!three) {
            upEnd = bounds.left + width / 2f;
            downStart = upEnd;
        }
        xa.d post = postOf(view);
        boolean up = false;
        boolean down = false;
        try {
            if (post != null) {
                up = post.Z();
                down = post.W();
            }
        } catch (Throwable ignored) {
            // Drawn as not voted.
        }
        inkArrows(arrows, up, down);
        float full = tall / 2f;
        float inner = 8 * density;
        // The up arrow's segment.
        segment(canvas, bounds.left, upEnd - gap / 2f, top, tall, full, up ? full : inner,
                up ? chosen : fill, held == 0);
        if (three) {
            segment(canvas, upEnd + gap / 2f, downStart - gap / 2f, top, tall, inner, inner,
                    fill, false);
        }
        segment(canvas, downStart + gap / 2f, bounds.right, top, tall, down ? full : inner, full,
                down ? chosen : fill, held == 1);
    }

    /** An arrow's width, read from its bounds or, where those are not set yet, its own size. */
    private static int wide(@Nullable Drawable arrow) {
        if (arrow == null) return 0;
        return Math.max(arrow.getBounds().width(), Math.max(0, arrow.getIntrinsicWidth()));
    }

    private void segment(Canvas canvas, float left, float right, float top, float tall,
                         float start, float end, int color, boolean pressed) {
        if (right - left <= 0) return;
        rect.set(left, top, right, top + tall);
        start = Math.min(start, rect.width() / 2f);
        end = Math.min(end, rect.width() / 2f);
        radii[0] = radii[1] = radii[6] = radii[7] = start;
        radii[2] = radii[3] = radii[4] = radii[5] = end;
        path.reset();
        path.addRoundRect(rect, radii, Path.Direction.CW);
        paint.setColor(color);
        canvas.drawPath(path, paint);
        if (pressed) {
            paint.setColor(layer);
            canvas.drawPath(path, paint);
        }
    }

    /** A cast vote's arrow in the color made for its fill, as the cards' halves are inked. */
    private void inkArrows(Drawable[] arrows, boolean up, boolean down) {
        int votes = (up ? 1 : 0) | (down ? 2 : 0) | (ExpressiveConfig.matchLook() ? 4 : 0);
        if (votes == inked) return;
        inked = votes;
        ink(arrows[0], up);
        ink(arrows[2], down);
    }

    private void ink(@Nullable Drawable arrow, boolean voted) {
        if (arrow == null) return;
        if (voted) {
            arrow.mutate().setColorFilter(new PorterDuffColorFilter(this.ink, PorterDuff.Mode.SRC_IN));
        } else if (ExpressiveConfig.matchLook()) {
            arrow.mutate().setColorFilter(new PorterDuffColorFilter(this.rest, PorterDuff.Mode.SRC_IN));
        } else {
            arrow.clearColorFilter();
        }
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
