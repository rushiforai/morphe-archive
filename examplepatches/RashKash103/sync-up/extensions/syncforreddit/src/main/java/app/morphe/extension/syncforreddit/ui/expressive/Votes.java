package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.drawable.Drawable;
import android.view.View;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The up and down arrows under a post as Material 3 Expressive's connected button group: two
 * halves 2dp apart on the tonal container, round at the group's ends and 8dp at the inner
 * corners, squeezing to 4dp as one is pressed and rounding fully once its vote is cast.
 */
final class Votes {
    private Votes() {}

    private static final Map<View, Boolean> worn = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return worn.isEmpty() && inked.isEmpty() && flashes.isEmpty() && strips.isEmpty();
    }

    /**
     * Sync's own vote flash: a view behind the buttons as wide as the card, revealed as an
     * orange disc from the arrow and faded out. Cut flat at the strip's top and bottom, it is
     * the old square shape showing through the rounded halves at every vote, so it is hidden
     * while the halves are worn; the chosen half's fill says the vote instead.
     */
    private static final String FLASH = "holder_card_generic_buttons_expand";

    /** Each flash hidden, with the alpha it had. */
    private static final Map<View, Float> flashes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The buttons List, Compact, and Smaller cards open under a row: a flat strip of Sync's
     * across the card's foot, made the same connected group as a comment's actions, inset 8dp
     * from the card's sides and foot. Each strip's background and margins before it was worn.
     */
    private static final String STRIP = "holder_list_expanded_wrapper";
    private static final Map<View, Object[]> strips = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void strips(View root, boolean on, boolean dark, float density) {
        for (View bar : ExpressiveLook.all(root, STRIP)) {
            Object[] had = strips.get(bar);
            if (!on) {
                if (had != null) {
                    strips.remove(bar);
                    bar.setBackground((Drawable) had[0]);
                    if (bar.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams) {
                        android.view.ViewGroup.MarginLayoutParams at =
                                (android.view.ViewGroup.MarginLayoutParams) bar.getLayoutParams();
                        int[] margins = (int[]) had[1];
                        at.setMargins(margins[0], margins[1], margins[2], margins[3]);
                        bar.setLayoutParams(at);
                    }
                }
                continue;
            }
            if (had == null) {
                int[] margins = new int[4];
                if (bar.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams) {
                    android.view.ViewGroup.MarginLayoutParams at =
                            (android.view.ViewGroup.MarginLayoutParams) bar.getLayoutParams();
                    margins = new int[] {at.leftMargin, at.topMargin, at.rightMargin, at.bottomMargin};
                }
                had = new Object[] {bar.getBackground(), margins, 0, -1};
                strips.put(bar, had);
            }
            stripPlace(bar, (int[]) had[1], density);
            int fill = dark ? Colors.containerHighest(true) : Colors.containerHigh(false);
            if (!(bar.getBackground() instanceof ButtonGroup) || (int) had[2] != fill) {
                bar.setBackground(new ButtonGroup(bar, fill, Colors.secondaryContainer(dark), density));
                had[2] = fill;
            }
            int votes = ButtonGroup.votes(bar, dark);
            if ((int) had[3] != votes) {
                had[3] = votes;
                bar.invalidate();
            }
        }
    }

    /**
     * Where the strip stands. In List and Compact the row above it is a rounded card of its own,
     * set in from the sides, and the strip is lined up with it; in Smaller cards the strip is
     * inside the card, and stands 8dp in from its sides and its foot. Asked each frame, since the
     * row is given its margins as it is dressed.
     */
    private static void stripPlace(View bar, int[] was, float density) {
        if (!(bar.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams)) return;
        android.view.ViewGroup.MarginLayoutParams at =
                (android.view.ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        int left = was[0] + Math.round(8 * density);
        int right = was[2] + Math.round(8 * density);
        int top = was[1];
        int bottom = was[3] + Math.round(8 * density);
        View row = bar.getParent() instanceof View
                ? ((View) bar.getParent()).findViewById(ExpressiveLook.id("holder_list_wrapper")) : null;
        if (row != null && row.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams) {
            android.view.ViewGroup.MarginLayoutParams beside =
                    (android.view.ViewGroup.MarginLayoutParams) row.getLayoutParams();
            if (beside.leftMargin > 0 || beside.rightMargin > 0) {
                left = beside.leftMargin;
                right = beside.rightMargin;
                top = was[1] + Math.round(2 * density);
                bottom = was[3] + Math.round(4 * density);
            }
        }
        if (at.leftMargin != left || at.rightMargin != right || at.topMargin != top
                || at.bottomMargin != bottom) {
            at.setMargins(left, top, right, bottom);
            bar.setLayoutParams(at);
        }
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        strips(root, on, dark, density);
        for (View flash : ExpressiveLook.all(root, FLASH)) {
            if (on) {
                if (!flashes.containsKey(flash)) flashes.put(flash, flash.getAlpha());
                if (flash.getAlpha() != 0f) flash.setAlpha(0f);
            } else {
                Float had = flashes.remove(flash);
                if (had != null) flash.setAlpha(had);
            }
        }
        for (int side = 0; side < 2; side++) {
            boolean up = side == 0;
            for (View button : ExpressiveLook.all(root, Press.VOTES[side])) {
                if (!on) {
                    if (worn.remove(button) != null) ExpressiveLook.giveBack(button);
                    // Sync paints the arrow again the next time it binds the post.
                    inked.remove(button);
                    continue;
                }
                boolean fresh = !worn.containsKey(button);
                worn.put(button, Boolean.TRUE);
                ExpressiveLook.wear(button, () -> half(up, dark, density));
                Drawable worn = button.getBackground();
                if (worn instanceof Morph) {
                    boolean voted = app.morphe.extension.syncforreddit.ui.glass.GlassVotes
                            .isVoted(button);
                    if (fresh) ((Morph) worn).settleChosen(voted);
                    else ((Morph) worn).chosen(voted);
                    inkOnTheFill(button, voted, dark);
                }
            }
        }
    }

    /** The filter each voted arrow was given, so it is set once rather than every frame. */
    private static final Map<View, android.graphics.ColorFilter> inked =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * A cast vote's arrow in the color made for the fill behind it. Sync paints it in its own
     * vote color, orange by default, which on the chosen half's secondary container sat beside a
     * score in the theme's color: three accents in one control. An arrow not voted is left as
     * Sync draws it, since Sync paints it again as the vote is taken back.
     */
    static void inkOnTheFill(View button, boolean voted, boolean dark) {
        if (!(button instanceof android.widget.ImageView)) return;
        android.widget.ImageView arrow = (android.widget.ImageView) button;
        android.graphics.ColorFilter ours = inked.get(button);
        // Not voted, in Material's color for an icon on a container, as every view's comment
        // icon is: Sync's own gray was lighter on a card than on a slide.
        if (!voted && !ExpressiveConfig.matchLook()) {
            // Sync's own gray, put back where ours was laid over it.
            if (ours != null) {
                inked.remove(button);
                inkedAs.remove(button);
                android.graphics.ColorFilter sync = theirs.remove(button);
                if (arrow.getColorFilter() == ours) arrow.setColorFilter(sync);
            }
            return;
        }
        int color = voted ? Colors.onSecondaryContainer(dark) : Colors.onSurfaceVariant(dark);
        int[] was = inkedAs.get(button);
        if (ours != null && arrow.getColorFilter() == ours && was != null && was[0] == color) return;
        if (arrow.getColorFilter() != ours) theirs.put(button, arrow.getColorFilter());
        ours = new android.graphics.PorterDuffColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN);
        inked.put(button, ours);
        inkedAs.put(button, new int[] {color});
        arrow.setColorFilter(ours);
    }

    /** The filter Sync last put on a button, whether or not ours is over it now. */
    static android.graphics.ColorFilter syncFilter(View button) {
        if (!(button instanceof android.widget.ImageView)) return null;
        android.graphics.ColorFilter now = ((android.widget.ImageView) button).getColorFilter();
        android.graphics.ColorFilter ours = inked.get(button);
        return ours != null && now == ours ? theirs.get(button) : now;
    }

    /** Puts Sync's own filter back on a button ours was laid over. */
    static void giveBack(View button) {
        android.graphics.ColorFilter ours = inked.remove(button);
        inkedAs.remove(button);
        android.graphics.ColorFilter sync = theirs.remove(button);
        if (ours != null && button instanceof android.widget.ImageView
                && ((android.widget.ImageView) button).getColorFilter() == ours) {
            ((android.widget.ImageView) button).setColorFilter(sync);
        }
    }

    /** The filter Sync had on each arrow before ours, to give back. */
    private static final Map<View, android.graphics.ColorFilter> theirs =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The color each arrow was last inked in. */
    private static final Map<View, int[]> inkedAs = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static Morph half(boolean up, boolean dark, float density) {
        Morph morph = new Morph();
        morph.shares = false;
        float tall = 40 * density;
        float full = tall / 2f;
        float innerRest = 8 * density;
        float innerPressed = 4 * density;
        // Top-left, top-right, bottom-right, bottom-left.
        int[] outer = up ? new int[] {0, 3} : new int[] {1, 2};
        int[] inner = up ? new int[] {1, 2} : new int[] {0, 3};
        for (int corner : outer) {
            morph.rest[corner] = full;
            morph.pressed[corner] = full;
            morph.chosenRadii[corner] = full;
        }
        for (int corner : inner) {
            morph.rest[corner] = innerRest;
            morph.pressed[corner] = innerPressed;
            morph.chosenRadii[corner] = full;
        }
        morph.fill = Colors.containerHigh(dark);
        morph.chosenFill = Colors.secondaryContainer(dark);
        morph.layer = Colors.stateLayer(dark);
        // 40dp tall, centered down the button, and 1dp in from the side the two meet on.
        float gap = density;
        if (up) {
            morph.inset[0] = 4 * density;
            morph.inset[2] = gap;
        } else {
            morph.inset[0] = gap;
            morph.inset[2] = 4 * density;
        }
        morph.tallest = tall;
        return morph;
    }
}
