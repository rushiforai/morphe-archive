package app.morphe.extension.syncforreddit.ui.expressive;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.Ids;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Sync's Cards view drawn the Expressive way, where its switch on the style's page is on. It is
 * still Sync's Cards, so everything a card does is still Sync's, drawn the way Material 3
 * Expressive draws a card: rounded 24dp, the picture inset and rounded 16dp
 * inside it, and the row under it rebuilt as Material's controls, the arrows a connected button
 * group with the score between them, then the comments as a tonal pill that opens the thread,
 * and Sync's save and menu at the end.
 *
 * <p>The card's own background is never replaced: Sync colors it as it binds a row and expects
 * its own drawing there. The card is cut to its new corners instead. Sync's points and comments
 * are still written by Sync, unseen, and read for the score and the pill, so they are always
 * Sync's numbers in Sync's own shortened form. Everything changed is noted per row and put back
 * when the view or the style is not chosen.
 */
final class Cards {
    private Cards() {}


    private static final String CARD = "holder_card_generic_wrapper";
    private static final String PICTURE = "holder_card_image_preview_wrapper";
    private static final String TITLE = "holder_card_generic_title";
    private static final String DESC = "holder_card_generic_desc";
    private static final String STATS = "holder_card_generic_buttons_stats";
    private static final String BUTTONS = "holder_card_generic_buttons";
    private static final String UP = "holder_card_buttons_up";
    private static final String DOWN = "holder_card_buttons_down";
    private static final String SLIDE = "root";
    private static final String MORE = "holder_card_buttons_more";
    private static final String THUMBNAIL = "holder_card_link_thumbnail_wrapper";

    /** What a row had before it was made an Expressive card. */
    private static final class Kept {
        ViewOutlineProvider outline;
        boolean clip;
        float elevation;
        View picture;
        int[] pictureMargins;
        @Nullable View thumbnail;
        ViewOutlineProvider thumbnailOutline;
        boolean thumbnailClip;
        ViewOutlineProvider pictureOutline;
        boolean pictureClip;
        View title;
        int[] titlePadding;
        View desc;
        int[] descPadding;
        TextView stats;
        float statsAlpha;
        LinearLayout buttons;
        int buttonsEnd;
        int gravity;
        final List<View> order = new ArrayList<>();
        TextView score;
        TextView comments;
        View spacer;
        int colors;
        /** Sync's buttons after the comments, and what each wore, to be given back. */
        final Map<View, Drawable> trailing = new java.util.LinkedHashMap<>();
        @Nullable View more;
        @Nullable Drawable moreIcon;
        String trailingKey = "";
        /** The chevron, turned over while the menu it opened is up. */
        @Nullable android.graphics.drawable.RotateDrawable chevron;
        boolean turned;
        boolean watchingFocus;
        /** A slide's chips, and what each wore. */
        final Map<View, Drawable> chips = new java.util.LinkedHashMap<>();
        /** The row of save and the menu's height before it was made taller, or none. */
        @Nullable Integer rightHeight;
        @Nullable View right;
        /** Each chip's height before it was made as tall as the cards' buttons. */
        final Map<View, Integer> chipHeights = new java.util.HashMap<>();
        String chipsKey = "";
        /** Each of a slide's buttons' width and margins before they were joined. */
        final Map<View, int[]> sizes = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    }

    private static final Map<View, Kept> rows = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The buttons the cards draw as a group of their own, which nothing else dresses. */
    private static final Map<View, Boolean> owned = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean owns(View button) {
        return owned.containsKey(button);
    }

    /** Whether Cards are drawn as Expressive cards: the view's own switch on the style's page. */
    static boolean chosen() {
        return ExpressiveConfig.viewCards;
    }

    static boolean nothingWorn() {
        return rows.isEmpty() && slides.isEmpty() && comments.isEmpty() && headers.isEmpty()
                && swipeBars.isEmpty();
    }

    /** The post at the top of a thread drawn with a card's buttons, and what it had. */
    private static final Map<View, Kept> headers = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The post at the top of a thread, where its buttons are a card's: save and the menu as the
     * cards' split button, the menu a chevron that drops its menu down, as a card in the feed
     * has them. Sync's score and comment count stay where they are written beside them.
     */
    static void threadHeader(View root, boolean on, boolean dark, float density) {
        for (View strip : ExpressiveLook.all(root, BUTTONS)) {
            if (!(strip instanceof ViewGroup) || inPostsList(strip)) continue;
            Kept kept = headers.get(strip);
            if (!(on && ExpressiveConfig.threadPost)) {
                if (kept != null) {
                    headers.remove(strip);
                    giveBackSlide(kept);
                }
                continue;
            }
            try {
                if (kept == null) {
                    kept = new Kept();
                    ViewGroup group = (ViewGroup) strip;
                    int up = ExpressiveLook.id(UP);
                    int down = ExpressiveLook.id(DOWN);
                    for (int at = 0; at < group.getChildCount(); at++) {
                        View button = group.getChildAt(at);
                        if (button.getId() == up || button.getId() == down) continue;
                        if (ExpressiveLook.wearing(button)) ExpressiveLook.giveBack(button);
                        kept.trailing.put(button, button.getBackground());
                        owned.put(button, Boolean.TRUE);
                    }
                    View more = strip.findViewById(ExpressiveLook.id(MORE));
                    if (more instanceof android.widget.ImageView && kept.trailing.containsKey(more)) {
                        kept.more = more;
                        kept.moreIcon = ((android.widget.ImageView) more).getDrawable();
                    }
                    headers.put(strip, kept);
                }
                trailing(strip, kept, dark, density);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not draw a thread's post buttons: " + ex);
            }
        }
    }

    private static final String COMMENT_CARD = "root";

    /** A profile's comments, each a card of Sync's, and the outline each had. */
    private static final Map<View, Object[]> comments = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * A comment on a profile, drawn from a layout of Sync's for each view, in the same list as
     * the posts, and dressed as the posts of that view are, under the same switch. In Cards,
     * Small cards, and Smaller cards it is a {@code CardView}, cut to that view's corners with no
     * new fill, since Sync colors the card as it binds. In List and Compact it is a flat row run
     * edge to edge between rules, and it wears the rows' rounded container, inset and a little
     * apart, where a profile's comments read as another app's list under rounded posts. Slides'
     * is flat, as its posts are, and is left alone.
     */
    static void profileComments(View root, boolean on, boolean dark, float density) {
        int mode = defaultMode();
        for (View card : ExpressiveLook.all(root, COMMENT_CARD)) {
            if (!inPostsList(card)) continue;
            String kind = Ids.className(card);
            boolean isCard = kind.endsWith("CardView");
            boolean isRow = kind.equals("ContentBackgroundLinearLayout");
            if (!isCard && !isRow) continue;
            boolean smaller = isCard && card instanceof ViewGroup
                    && ((ViewGroup) card).getChildCount() > 0
                    && !(((ViewGroup) card).getChildAt(0).getLayoutParams()
                            instanceof ViewGroup.MarginLayoutParams
                            && ((ViewGroup.MarginLayoutParams) ((ViewGroup) card).getChildAt(0)
                                    .getLayoutParams()).leftMargin > 0);
            boolean wanted;
            float corner;
            if (isRow) {
                wanted = mode == 0 ? ExpressiveConfig.viewList
                        : mode == 1 ? ExpressiveConfig.viewCompact
                        : ExpressiveConfig.viewList || ExpressiveConfig.viewCompact;
                corner = 16 * density;
            } else if (smaller) {
                wanted = ExpressiveConfig.viewSmallerCards;
                corner = 20 * density;
            } else {
                // Cards and Small cards share the layout: the default view says which.
                boolean small = mode == SMALL_CARDS_VIEW;
                wanted = small ? ExpressiveConfig.viewSmallCards : ExpressiveConfig.viewCards;
                corner = (small ? 20 : 24) * density;
            }
            wanted &= on;
            Object[] had = comments.get(card);
            if (wanted && had == null) {
                int[] margins = null;
                if (isRow && card.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams at =
                            (ViewGroup.MarginLayoutParams) card.getLayoutParams();
                    margins = new int[] {at.leftMargin, at.topMargin, at.rightMargin,
                            at.bottomMargin};
                    int side = Math.round(12 * density);
                    int apart = Math.round(3 * density);
                    at.setMargins(side, apart, side, apart);
                    card.setLayoutParams(at);
                }
                had = new Object[] {card.getOutlineProvider(), card.getClipToOutline(),
                        card.getBackground(), margins, null, null};
                comments.put(card, had);
                card.setOutlineProvider(rounded(corner));
                card.setClipToOutline(true);
            } else if (!wanted && had != null) {
                comments.remove(card);
                card.setOutlineProvider((ViewOutlineProvider) had[0]);
                card.setClipToOutline((Boolean) had[1]);
                if (had[4] != null) card.setBackground((android.graphics.drawable.Drawable) had[2]);
                if (had[3] != null && card.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    int[] was = (int[]) had[3];
                    ViewGroup.MarginLayoutParams at =
                            (ViewGroup.MarginLayoutParams) card.getLayoutParams();
                    at.setMargins(was[0], was[1], was[2], was[3]);
                    card.setLayoutParams(at);
                }
            }
            if (wanted && isRow) {
                // The rows' container, worn again where Sync paints the row as it binds it.
                int fill = Colors.container(dark);
                if (had[4] == null || card.getBackground() != had[4]
                        || !Integer.valueOf(fill).equals(had[5])) {
                    android.graphics.drawable.GradientDrawable ground =
                            new android.graphics.drawable.GradientDrawable();
                    ground.setCornerRadius(corner);
                    ground.setColor(fill);
                    had[4] = ground;
                    had[5] = fill;
                    card.setBackground(ground);
                }
            }
        }
    }

    /** Sync's default view, 0 List to 5 Slides, or -1 where it cannot be asked. */
    private static int defaultMode() {
        try {
            return com.laurencedawson.reddit_sync.singleton.c.a().e();
        } catch (Throwable ex) {
            return -1;
        }
    }

    private static final String SWIPE_BAR = "button_wrapper";

    /** Swipe mode's strips of buttons, and their ground and margins before the style. */
    private static final Map<View, Object[]> swipeBars = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Swipe mode, one post to a page: the strip of buttons under each post as a floating
     * toolbar, a pill on the high container set in from the edges, as a comment's actions are,
     * where it was a flat row of six icons across the post's whole width. Under the Slides
     * switch, the view swipe mode draws its posts most like.
     */
    static void swipeBar(android.app.Activity activity, View root, boolean on, boolean dark,
            float density) {
        if (!Ids.className(activity).equals("SwipeActivity")) return;
        for (View bar : ExpressiveLook.all(root, SWIPE_BAR)) {
            Object[] had = swipeBars.get(bar);
            if (!on) {
                if (had != null) {
                    swipeBars.remove(bar);
                    bar.setBackground((Drawable) had[0]);
                    if (bar.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                        int[] was = (int[]) had[1];
                        ViewGroup.MarginLayoutParams at =
                                (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
                        at.setMargins(was[0], was[1], was[2], was[3]);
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
                    at.setMargins(side, Math.round(4 * density), side, Math.round(12 * density));
                    bar.setLayoutParams(at);
                }
                had = new Object[] {bar.getBackground(), margins, 0};
                swipeBars.put(bar, had);
            }
            int fill = dark ? Colors.containerHighest(true) : Colors.containerHigh(false);
            if (!(bar.getBackground() instanceof android.graphics.drawable.GradientDrawable)
                    || (int) had[2] != fill) {
                android.graphics.drawable.GradientDrawable pill =
                        new android.graphics.drawable.GradientDrawable();
                pill.setColor(fill);
                pill.setCornerRadius(100 * density);
                bar.setBackground(pill);
                had[2] = fill;
            }
        }
    }

    private static final String SLIDE_RIGHT = "buttons_wrapper_right";
    private static final String SLIDE_LEFT = "buttons_wrapper_left";
    private static final String SLIDE_MORE = "more";

    /** The strips under slides and under a thread's post, by their right-hand half. */
    private static final Map<View, Kept> slides = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Slides, and the post at the head of a thread, which is drawn the same way: Sync's voting
     * chip and comment chip as Material's pills on the tonal container, and save and the menu as
     * the cards' split button, the menu a chevron that opens a dropdown and turns while it is up.
     * The voting chip is one view of Sync's, arrows and score together, so it stays one pill.
     */
    static void slides(View root, boolean on, boolean dark, float density) {
        for (View right : ExpressiveLook.all(root, SLIDE_RIGHT)) {
            if (!(right instanceof ViewGroup) || !(right.getParent() instanceof View)) continue;
            View strip = (View) right.getParent();
            boolean feed = inPostsList(strip);
            boolean wanted = on && (feed ? ExpressiveConfig.viewSlides : ExpressiveConfig.threadPost);
            Kept kept = slides.get(right);
            if (!wanted) roundSlide(strip, false, dark, density);
            if (!wanted) {
                if (kept != null) {
                    slides.remove(right);
                    giveBackSlide(kept);
                }
                continue;
            }
            try {
                if (kept == null) {
                    kept = new Kept();
                    ViewGroup group = (ViewGroup) right;
                    for (int at = 0; at < group.getChildCount(); at++) {
                        View button = group.getChildAt(at);
                        if (ExpressiveLook.wearing(button)) ExpressiveLook.giveBack(button);
                        kept.trailing.put(button, button.getBackground());
                        owned.put(button, Boolean.TRUE);
                        // Sync's slide buttons are narrower than tall and set apart: as a
                        // connected group they are the cards' width and 2dp apart.
                        if (button.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                            ViewGroup.MarginLayoutParams size =
                                    (ViewGroup.MarginLayoutParams) button.getLayoutParams();
                            kept.sizes.put(button, new int[] {size.width, size.leftMargin,
                                    size.rightMargin, size.height});
                            size.width = Math.round(44 * density);
                            // As tall as the cards' buttons: Sync's slide controls are 32dp, and
                            // beside a card's 40dp group they read as a different control.
                            size.height = Math.round(40 * density);
                            size.leftMargin = 0;
                            size.rightMargin = 0;
                            button.setLayoutParams(size);
                        }
                    }
                    // Sync gives the row a fixed 32dp, which cut the foot off the taller buttons.
                    ViewGroup.LayoutParams row = right.getLayoutParams();
                    if (row != null) {
                        kept.rightHeight = row.height;
                    kept.right = right;
                        row.height = Math.round(40 * density);
                        right.setLayoutParams(row);
                    }
                    View more = right.findViewById(ExpressiveLook.id(SLIDE_MORE));
                    if (more instanceof android.widget.ImageView) {
                        kept.more = more;
                        kept.moreIcon = ((android.widget.ImageView) more).getDrawable();
                    }
                    View left = strip.findViewById(ExpressiveLook.id(SLIDE_LEFT));
                    if (left instanceof ViewGroup) {
                        ViewGroup chips = (ViewGroup) left;
                        for (int at = 0; at < chips.getChildCount(); at++) {
                            View chip = chips.getChildAt(at);
                            kept.chips.put(chip, chip.getBackground());
                            ViewGroup.LayoutParams tall = chip.getLayoutParams();
                            if (tall != null) {
                                kept.chipHeights.put(chip, tall.height);
                                tall.height = Math.round(40 * density);
                                chip.setLayoutParams(tall);
                            }
                        }
                    }
                    slides.put(right, kept);
                }
                trailing(strip, kept, dark, density);
                chips(kept, dark, density);
                roundSlide(strip, feed && ExpressiveConfig.roundSlides, dark, density);
                for (View chip : kept.chips.keySet()) {
                    if (chip instanceof android.widget.TextView) {
                        android.widget.TextView words = (android.widget.TextView) chip;
                        if (ExpressiveConfig.matchIcons()) ChipVotes.icons(words, density);
                        else ChipVotes.ownIcons(words);
                        if (ExpressiveConfig.matchLook()) ChipVotes.look(words, dark);
                        else ChipVotes.ownLook(words);
                    }
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not draw a slide's controls: " + ex);
            }
        }
    }

    /**
     * Each slide's row, by the row, with its margins, outline, clipping, and ground before it was
     * made a rounded card, and the ground and color it was given (issue #88).
     */
    private static final Map<View, Object[]> slideRows =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * A slide as a rounded card on the container, set in from the edges and a little apart from
     * the next, as Cards' posts are. The row is the one under the posts list that holds the
     * slide's strip; it is recycled, so what it had is noted and given back where it stops being
     * a slide or the switch is turned off, and its ground is put on again where Sync paints the
     * row as it binds it.
     */
    private static void roundSlide(View strip, boolean wanted, boolean dark, float density) {
        View row = strip;
        while (row.getParent() instanceof View && !(row.getParent() instanceof
                androidx.recyclerview.widget.RecyclerView)) {
            row = (View) row.getParent();
        }
        if (!(row.getParent() instanceof androidx.recyclerview.widget.RecyclerView)) return;
        Object[] had = slideRows.get(row);
        if (!wanted) {
            if (had == null) return;
            slideRows.remove(row);
            row.setOutlineProvider((ViewOutlineProvider) had[1]);
            row.setClipToOutline((Boolean) had[2]);
            if (row.getBackground() == had[4]) row.setBackground((Drawable) had[3]);
            if (had[6] != null && had[7] != null) cornerPainter(had[6], had[7]);
            return;
        }
        float corner = 24 * density;
        // Drawn set in on the row rather than by narrowing it: Sync sizes a slide's picture
        // from the full width as it binds the row, so a narrower row fitted the picture inside
        // a frame too tall for it and left a band above it.
        int side = Math.round(6 * density);
        int apart = Math.round(3 * density);
        if (had == null) {
            int[] margins = new int[4];
            // Sync rounds a slide's picture by painting its corners in the feed's color, from a
            // painter the picture's frame holds and calls after drawing, and a video under it is
            // a surface no clip reaches. Clipping took the painted corners away, and painting
            // over them was painted over in turn, so the painter itself is swapped for one in
            // the card's color, and Sync's given back with the row.
            View picture = row.findViewById(ExpressiveLook.id("image_wrapper"));
            had = new Object[] {margins, row.getOutlineProvider(), row.getClipToOutline(),
                    row.getBackground(), null, 0, picture, null};
            slideRows.put(row, had);
            row.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(side, apart, view.getWidth() - side,
                            view.getHeight() - apart, corner);
                }
            });
            row.setClipToOutline(true);
        }
        int fill = Colors.container(dark);
        if (had[4] == null || row.getBackground() != had[4] || (int) had[5] != fill) {
            // Drawn set in by hand: an InsetDrawable reports its insets as padding, which took the
            // place of the row's own and ran the words to the card's edge.
            Drawable ground = new SlideCard(fill, corner, side, apart);
            had[4] = ground;
            had[5] = fill;
            row.setBackground(ground);
            Object painter = had[6] == null ? null : corners(fill, 16 * density);
            if (painter != null) {
                Object was = cornerPainter(had[6], painter);
                if (had[7] == null) had[7] = was;
            }
        }
    }

    /** A slide's card: a rounded rectangle set in from the row's edges, with no padding. */
    private static final class SlideCard extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final float corner;
        private final int side;
        private final int apart;

        SlideCard(int color, float corner, int side, int apart) {
            paint.setColor(color);
            this.corner = corner;
            this.side = side;
            this.apart = apart;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            rect.set(bounds.left + side, bounds.top + apart, bounds.right - side,
                    bounds.bottom - apart);
            canvas.drawRoundRect(rect, corner, corner, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /**
     * Sync's corner painter on a picture's frame, swapped for another.
     *
     * @return The painter it held, or null where it has none or cannot be reached.
     */
    @Nullable
    private static Object cornerPainter(Object frame, Object painter) {
        try {
            Class<?> kind = Class.forName("jb.c");
            for (java.lang.reflect.Field field : frame.getClass().getDeclaredFields()) {
                if (field.getType() != kind) continue;
                field.setAccessible(true);
                Object was = field.get(frame);
                // Told the size first, which Sync's own painter is only told as the frame changes.
                if (frame instanceof View) {
                    View view = (View) frame;
                    kind.getMethod("a", int.class, int.class, int.class, int.class)
                            .invoke(painter, view.getWidth(), view.getHeight(), 0, 0);
                }
                field.set(frame, painter);
                if (frame instanceof View) ((View) frame).invalidate();
                return was;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not paint a slide's picture's corners: " + ex);
        }
        return null;
    }

    /** A corner painter in Sync's own shape: told the frame's size, then asked to paint. */
    @Nullable
    private static Object corners(int color, float radius) {
        try {
            Class<?> kind = Class.forName("jb.c");
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(color);
            android.graphics.Path path = new android.graphics.Path();
            return java.lang.reflect.Proxy.newProxyInstance(kind.getClassLoader(),
                    new Class<?>[] {kind}, (proxy, method, args) -> {
                        if ("a".equals(method.getName()) && args != null && args.length == 4) {
                            int w = (Integer) args[0];
                            int h = (Integer) args[1];
                            path.rewind();
                            if (w > 0 && h > 0) {
                                path.setFillType(android.graphics.Path.FillType.INVERSE_WINDING);
                                path.addRoundRect(new RectF(0, 0, w, h), radius, radius,
                                        android.graphics.Path.Direction.CW);
                            }
                        } else if ("b".equals(method.getName()) && args != null
                                && args[0] instanceof Canvas && !path.isEmpty()) {
                            ((Canvas) args[0]).drawPath(path, paint);
                        } else if ("hashCode".equals(method.getName())) {
                            return System.identityHashCode(proxy);
                        } else if ("equals".equals(method.getName())) {
                            return args != null && proxy == args[0];
                        }
                        return null;
                    });
        } catch (Throwable ex) {
            return null;
        }
    }

    /** Each chip's outline and clipping before it was cut to the pill. */
    private static final Map<View, Object[]> pills = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The chips as pills, put back where Sync paints them again as it binds the row. */
    private static void chips(Kept kept, boolean dark, float density) {
        StringBuilder key = new StringBuilder(dark ? "d" : "l");
        for (View chip : kept.chips.keySet()) {
            if (!(chip.getBackground() instanceof Lozenge)
                    && !(chip.getBackground() instanceof ChipVotes)) {
                key.append('!');
            }
        }
        String now = key.toString();
        if (now.equals(kept.chipsKey)) return;
        kept.chipsKey = now.replace("!", "");
        for (View chip : kept.chips.keySet()) {
            if (ChipVotes.isVoting(chip)) {
                // The score chip as the same up, score, and down group the cards draw, where
                // Sync draws its arrows and score as one view.
                ChipVotes.wear((android.widget.TextView) chip, dark, density);
            } else {
                chip.setBackground(new Lozenge(Colors.containerHigh(dark), 20 * density,
                        20 * density, 40 * density, 0, Colors.stateLayer(dark)));
            }
            // Cut to the pill. A vote on the score chip is shown by Sync as the chip's own
            // press ripple turned to the vote's color, which Material draws in Sync's chip
            // shape, a rectangle with small corners, standing out of the pill at every vote.
            if (!pills.containsKey(chip)) {
                pills.put(chip, new Object[] {chip.getOutlineProvider(), chip.getClipToOutline()});
            }
            float tall = 40 * density;
            chip.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View of, android.graphics.Outline outline) {
                    float height = Math.min(tall, of.getHeight());
                    int top = Math.round((of.getHeight() - height) / 2f);
                    outline.setRoundRect(0, top, of.getWidth(), top + Math.round(height), height / 2f);
                }
            });
            chip.setClipToOutline(true);
        }
    }

    private static void giveBackSlide(Kept kept) {
        try {
            for (Map.Entry<View, Drawable> button : kept.trailing.entrySet()) {
                button.getKey().setBackground(button.getValue());
                owned.remove(button.getKey());
                int[] size = kept.sizes.get(button.getKey());
                if (size != null && button.getKey().getLayoutParams()
                        instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams at =
                            (ViewGroup.MarginLayoutParams) button.getKey().getLayoutParams();
                    at.width = size[0];
                    at.leftMargin = size[1];
                    at.rightMargin = size[2];
                    if (size.length > 3) at.height = size[3];
                    button.getKey().setLayoutParams(at);
                }
            }
            if (kept.right != null && kept.rightHeight != null
                    && kept.right.getLayoutParams() != null) {
                ViewGroup.LayoutParams row = kept.right.getLayoutParams();
                row.height = kept.rightHeight;
                kept.right.setLayoutParams(row);
            }
            for (Map.Entry<View, Drawable> chip : kept.chips.entrySet()) {
                chip.getKey().setBackground(chip.getValue());
                Integer tall = kept.chipHeights.get(chip.getKey());
                ViewGroup.LayoutParams params = chip.getKey().getLayoutParams();
                if (tall != null && params != null) {
                    params.height = tall;
                    chip.getKey().setLayoutParams(params);
                }
                ChipVotes.giveBack(chip.getKey());
                Object[] had = pills.remove(chip.getKey());
                if (had != null) {
                    chip.getKey().setOutlineProvider((android.view.ViewOutlineProvider) had[0]);
                    chip.getKey().setClipToOutline((Boolean) had[1]);
                }
            }
            if (kept.more instanceof android.widget.ImageView) {
                ((android.widget.ImageView) kept.more).setImageDrawable(kept.moreIcon);
                ((android.widget.ImageView) kept.more).setImageTintList(null);
                kept.more.setOnTouchListener(null);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not give a slide's controls back: " + ex);
        }
    }

    /** Whether a view is in a feed's list of posts, rather than a thread's. */
    private static boolean inPostsList(View view) {
        for (ViewParent up = view.getParent(); up != null; up = up.getParent()) {
            if (up.getClass().getName().endsWith("RecyclerView")) {
                return up.getClass().getName().contains("PostsRecyclerView");
            }
        }
        return false;
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        for (View card : ExpressiveLook.all(root, CARD)) {
            Kept kept = rows.get(card);
            int kind = on ? kindOf(card) : -1;
            boolean ours = kind == CARDS_VIEW ? ExpressiveConfig.viewCards
                    : kind == SMALL_CARDS_VIEW && ExpressiveConfig.viewSmallCards;
            if (!ours) {
                if (kept != null) {
                    rows.remove(card);
                    giveBack(card, kept);
                }
                continue;
            }
            try {
                if (kept == null) {
                    kept = dressFirst(card, kind, density);
                    if (kept == null) continue;
                    rows.put(card, kept);
                }
                refresh(card, kept, dark, density);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not draw an Expressive card: " + ex);
            }
        }
    }

    /**
     * Whether a card is a row of a feed drawn as Cards: bound through one of Sync's card holders
     * in a list of posts, and not a slide, which shares those holders.
     */
    private static final int CARDS_VIEW = 4;
    private static final int SMALL_CARDS_VIEW = 3;

    /** Cards or Small cards, by the holder the row was bound through, or -1 for neither. */
    private static int kindOf(View card) {
        if (!isCardsRow(card)) return -1;
        tb.a holder = app.morphe.extension.syncforreddit.ui.navigation.PillTarget.holderOf(rowOf(card));
        if (holder == null) return -1;
        String name = Ids.className(holder);
        return name.startsWith("SmallCard") ? SMALL_CARDS_VIEW : CARDS_VIEW;
    }

    private static boolean isCardsRow(View card) {
        View row = card;
        ViewParent parent = card.getParent();
        while (parent instanceof View && !isList(parent)) {
            row = (View) parent;
            parent = parent.getParent();
        }
        if (!(parent instanceof View) || !parent.getClass().getName().contains("PostsRecyclerView")) {
            return false;
        }
        if (row.findViewById(ExpressiveLook.id(SLIDE)) != null) return false;
        tb.a holder = app.morphe.extension.syncforreddit.ui.navigation.PillTarget.holderOf(row);
        if (holder == null) return false;
        String name = Ids.className(holder);
        return name.startsWith("Card") || name.startsWith("SmallCard");
    }

    private static boolean isList(ViewParent view) {
        return view.getClass().getName().endsWith("RecyclerView");
    }

    @Nullable
    private static Kept dressFirst(View card, int kind, float density) {
        LinearLayout buttons = card.findViewById(ExpressiveLook.id(BUTTONS));
        View up = card.findViewById(ExpressiveLook.id(UP));
        View down = card.findViewById(ExpressiveLook.id(DOWN));
        if (buttons == null || up == null || down == null || up.getParent() != buttons
                || down.getParent() != buttons) {
            return null;
        }
        Kept kept = new Kept();
        kept.outline = card.getOutlineProvider();
        kept.clip = card.getClipToOutline();
        kept.elevation = card.getElevation();
        float corner = (kind == SMALL_CARDS_VIEW ? 20 : 24) * density;
        card.setOutlineProvider(rounded(corner));
        card.setClipToOutline(true);
        // A link's thumbnail at the side, in Small cards and in a link's card.
        View thumbnail = card.findViewById(ExpressiveLook.id(THUMBNAIL));
        if (thumbnail != null) {
            kept.thumbnail = thumbnail;
            kept.thumbnailOutline = thumbnail.getOutlineProvider();
            kept.thumbnailClip = thumbnail.getClipToOutline();
            thumbnail.setOutlineProvider(rounded(12 * density));
            thumbnail.setClipToOutline(true);
        }

        View picture = card.findViewById(ExpressiveLook.id(PICTURE));
        if (picture != null && picture.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams at =
                    (ViewGroup.MarginLayoutParams) picture.getLayoutParams();
            kept.picture = picture;
            kept.pictureMargins = new int[] {at.leftMargin, at.topMargin, at.rightMargin};
            kept.pictureOutline = picture.getOutlineProvider();
            kept.pictureClip = picture.getClipToOutline();
            int inset = Math.round(8 * density);
            at.leftMargin = inset;
            at.topMargin = inset;
            at.rightMargin = inset;
            picture.setLayoutParams(at);
            picture.setOutlineProvider(rounded(16 * density));
            picture.setClipToOutline(true);
        }

        int side = Math.round(16 * density);
        // The title and the line under it start where the rest of the card's words do. Small
        // cards already set their words in from the card's edge, by as much as the flair, the
        // buttons, and the thumbnail are; in Cards the flair and a post's text start 10dp in.
        // 16dp put the title out of line with both, and 12dp above it put it below the
        // thumbnail's top in Small cards.
        int start = kind == SMALL_CARDS_VIEW ? 0 : Math.round(10 * density);
        View title = card.findViewById(ExpressiveLook.id(TITLE));
        if (title != null) {
            kept.title = title;
            kept.titlePadding = paddingOf(title);
            // In Small cards its top in line with the thumbnail's, which the same inset sets.
            title.setPadding(start, kind == SMALL_CARDS_VIEW ? 0 : Math.round(12 * density), side,
                    title.getPaddingBottom());
        }
        View desc = card.findViewById(ExpressiveLook.id(DESC));
        if (desc != null) {
            kept.desc = desc;
            kept.descPadding = paddingOf(desc);
            desc.setPadding(start, desc.getPaddingTop(), side, desc.getPaddingBottom());
        }

        View stats = card.findViewById(ExpressiveLook.id(STATS));
        if (stats instanceof TextView) {
            kept.stats = (TextView) stats;
            kept.statsAlpha = stats.getAlpha();
        }

        kept.buttons = buttons;
        // Sync's strip lays its buttons out at its end; its own gravity is read where Android
        // can say it, from Android 7.
        kept.gravity = android.os.Build.VERSION.SDK_INT >= 24 ? buttons.getGravity()
                : Gravity.END | Gravity.CENTER_VERTICAL;
        for (int at = 0; at < buttons.getChildCount(); at++) kept.order.add(buttons.getChildAt(at));
        Context context = card.getContext();
        kept.score = new TextView(context);
        kept.score.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        kept.score.setGravity(Gravity.CENTER);
        kept.score.setMinWidth(Math.round(36 * density));
        kept.score.setPadding(Math.round(10 * density), 0, Math.round(10 * density), 0);
        kept.score.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.NORMAL));
        kept.score.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        kept.comments = new TextView(context);
        kept.comments.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        kept.comments.setGravity(Gravity.CENTER_VERTICAL);
        int pill = Math.round(14 * density);
        kept.comments.setPadding(pill, 0, Math.round(16 * density), 0);
        kept.comments.setCompoundDrawablePadding(Math.round(8 * density));
        kept.comments.setTypeface(android.graphics.Typeface.create("sans-serif-medium",
                android.graphics.Typeface.NORMAL));
        kept.comments.setClickable(true);
        kept.comments.setFocusable(true);
        View rowOf = rowOf(card);
        kept.comments.setOnClickListener(view -> {
            tb.a holder = app.morphe.extension.syncforreddit.ui.navigation.PillTarget.holderOf(rowOf);
            if (holder != null) {
                // Its comments, as tapping the card does.
                app.morphe.extension.syncforreddit.ui.navigation.PillTarget.openPost(holder,
                        false, true);
            }
        });
        kept.spacer = new View(context);

        // Up, the score, down, the comments, room, then whatever else Sync had: save and more.
        buttons.removeAllViews();
        int tall = ViewGroup.LayoutParams.MATCH_PARENT;
        buttons.addView(up);
        buttons.addView(kept.score, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, tall));
        buttons.addView(down);
        LinearLayout.LayoutParams around = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, tall);
        around.leftMargin = Math.round(8 * density);
        buttons.addView(kept.comments, around);
        buttons.addView(kept.spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        for (View child : kept.order) {
            if (child != up && child != down) {
                buttons.addView(child);
                // Sync's own drawing, not the press shape another part may have given it.
                if (ExpressiveLook.wearing(child)) ExpressiveLook.giveBack(child);
                kept.trailing.put(child, child.getBackground());
                owned.put(child, Boolean.TRUE);
            }
        }
        // The menu as the trailing half of a split button with save: a chevron, not a "⋮".
        View more = card.findViewById(ExpressiveLook.id(MORE));
        if (more instanceof android.widget.ImageView && kept.trailing.containsKey(more)) {
            kept.more = more;
            kept.moreIcon = ((android.widget.ImageView) more).getDrawable();
        }
        buttons.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        // As far in at the end as at the start: the menu's half of the split button ran to the
        // card's very edge while the vote group stood 8dp in.
        kept.buttonsEnd = buttons.getPaddingRight();
        buttons.setPadding(Math.round(4 * density), buttons.getPaddingTop(),
                Math.round(4 * density), buttons.getPaddingBottom());
        return kept;
    }

    /** Each frame: Sync's numbers read into the score and the pill, and the colors. */
    private static void refresh(View card, Kept kept, boolean dark, float density) {
        if (kept.stats != null && kept.stats.getAlpha() != 0f) kept.stats.setAlpha(0f);
        if (card.getElevation() != 0f) card.setElevation(0f);
        String[] numbers = numbersIn(kept.stats);
        setText(kept.score, numbers[0]);
        setText(kept.comments, numbers[1]);
        kept.score.setVisibility(numbers[0].isEmpty() ? View.GONE : View.VISIBLE);
        kept.comments.setVisibility(numbers[1].isEmpty() ? View.GONE : View.VISIBLE);

        View up = card.findViewById(ExpressiveLook.id(UP));
        View down = card.findViewById(ExpressiveLook.id(DOWN));
        boolean upVoted = up != null
                && app.morphe.extension.syncforreddit.ui.glass.GlassVotes.isVoted(up);
        boolean downVoted = down != null
                && app.morphe.extension.syncforreddit.ui.glass.GlassVotes.isVoted(down);
        int ink = upVoted ? Colors.primary(dark) : downVoted ? Colors.onTertiaryContainer(dark)
                : Colors.onSurface(dark);
        trailing(card, kept, dark, density);
        int key = (dark ? 1 : 0) * 31 + ink + Colors.containerHigh(dark)
                + (ExpressiveConfig.matchIcons() ? 7 : 0);
        if (kept.colors == key) return;
        kept.colors = key;
        kept.score.setTextColor(ink);
        kept.score.setBackground(new Lozenge(Colors.containerHigh(dark), 8 * density,
                8 * density, 40 * density, density, null));
        int onTone = Colors.onSurface(dark);
        kept.comments.setTextColor(onTone);
        // The comment icon the icon sets stand in for, so the card's and a slide's agree.
        Drawable bubble = icon(card.getContext(),
                ExpressiveConfig.matchIcons() ? COMMENT_ICON : "outline_mode_comment_24", 18 * density);
        if (bubble != null) {
            bubble.setTintList(ColorStateList.valueOf(Colors.onSurfaceVariant(dark)));
            kept.comments.setCompoundDrawablesRelative(bubble, null, null, null);
        }
        kept.comments.setBackground(new Lozenge(Colors.containerHigh(dark), 20 * density,
                20 * density, 40 * density, 0, Colors.stateLayer(dark)));
    }

    /**
     * Sync's buttons after the comments, as one connected group: round at the group's ends,
     * 8dp where two meet, 2dp apart. Save and the menu by default, and whichever others Sync
     * shows, kept to as one is shown or hidden. The menu's "⋮" is a chevron, so save and it read
     * as Material's split button.
     */
    /** Each trailing button's own color filter and image alpha. */
    private static final Map<View, Object[]> filters = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The icon color the views are matched in, told from Sync's own filter. */
    private static final class Matched extends android.graphics.PorterDuffColorFilter {
        final int color;

        Matched(int color) {
            super(color, android.graphics.PorterDuff.Mode.SRC_IN);
            this.color = color;
        }
    }

    /** Each trailing button's own alpha, given back where the views are not matched. */
    private static final Map<View, Float> alphas = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void trailing(View card, Kept kept, boolean dark, float density) {
        List<View> shown = new ArrayList<>();
        for (View button : kept.trailing.keySet()) {
            if (button.getVisibility() == View.VISIBLE) shown.add(button);
            // A card draws its save and menu faded where a slide draws them whole, so with the
            // views matched in their colors they are whole in both.
            if (ExpressiveConfig.matchLook()) {
                if (!alphas.containsKey(button)) alphas.put(button, button.getAlpha());
                if (button.getAlpha() != 1f) button.setAlpha(1f);
                if (button instanceof android.widget.ImageView) {
                    android.widget.ImageView image = (android.widget.ImageView) button;
                    if (!filters.containsKey(button)) {
                        filters.put(button, new Object[] {image.getColorFilter(), image.getImageAlpha()});
                    }
                    if (image.getImageAlpha() != 255) image.setImageAlpha(255);
                    int ink = Colors.onSurfaceVariant(dark);
                    if (!(image.getColorFilter() instanceof Matched)
                            || ((Matched) image.getColorFilter()).color != ink) {
                        image.setColorFilter(new Matched(ink));
                    }
                }
            } else {
                Float had = alphas.remove(button);
                if (had != null) button.setAlpha(had);
                Object[] was = filters.remove(button);
                if (was != null && button instanceof android.widget.ImageView) {
                    ((android.widget.ImageView) button).setColorFilter(
                            (android.graphics.ColorFilter) was[0]);
                    ((android.widget.ImageView) button).setImageAlpha((Integer) was[1]);
                }
            }
        }
        StringBuilder key = new StringBuilder(dark ? "d" : "l");
        for (View button : shown) {
            key.append(System.identityHashCode(button));
            if (!(button.getBackground() instanceof Lozenge)) key.append('!');
        }
        String now = key.toString();
        if (now.equals(kept.trailingKey)) return;
        kept.trailingKey = now.replace("!", "");
        float full = 20 * density;
        float inner = 8 * density;
        for (int at = 0; at < shown.size(); at++) {
            View button = shown.get(at);
            float left = at == 0 ? full : inner;
            float right = at == shown.size() - 1 ? full : inner;
            button.setBackground(new Lozenge(Colors.containerHigh(dark), left, right,
                    40 * density, density, Colors.stateLayer(dark)));
        }
        if (kept.more instanceof android.widget.ImageView && kept.chevron != null
                && ((android.widget.ImageView) kept.more).getDrawable() == kept.chevron) {
            // Kept, not made again: the row is dressed again whenever Sync touches a button,
            // which is as the menu opens, and a new chevron at the end of its turn replaced the
            // one being turned, so the turn was never seen.
            ColorStateList ink = ColorStateList.valueOf(Colors.onSurfaceVariant(dark));
            if (kept.chevron.getDrawable() != null) kept.chevron.getDrawable().setTintList(ink);
            ((android.widget.ImageView) kept.more).setImageTintList(ink);
        } else if (kept.more instanceof android.widget.ImageView) {
            Drawable chevron = icon(card.getContext(), "outline_expand_more_24", 24 * density);
            if (chevron != null) {
                chevron.setTintList(ColorStateList.valueOf(Colors.onSurfaceVariant(dark)));
                android.widget.ImageView more = (android.widget.ImageView) kept.more;
                // Turned in its drawing rather than as a view, so the button's shape, round at
                // one end only, stays where it is.
                android.graphics.drawable.RotateDrawable turning =
                        new android.graphics.drawable.RotateDrawable();
                turning.setDrawable(chevron);
                turning.setFromDegrees(0f);
                turning.setToDegrees(180f);
                turning.setLevel(kept.turned ? 10000 : 0);
                kept.chevron = turning;
                more.setImageDrawable(turning);
                more.setImageTintList(ColorStateList.valueOf(Colors.onSurfaceVariant(dark)));
                more.setContentDescription("More");
                turnWithTheMenu(card, kept, more);
            }
        }
    }

    /**
     * Turns the chevron over as its menu opens and back as it closes, as Material's split button
     * does. The menu is a window of Sync's, so it is known to be up by the card's window losing
     * focus, and gone by its having it again. Where no menu came up, the chevron turns back.
     */
    private static void turnWithTheMenu(View card, Kept kept, View more) {
        more.setOnTouchListener((touched, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP) {
                int[] at = new int[2];
                touched.getLocationOnScreen(at);
                chevronAt = new android.graphics.Rect(at[0], at[1], at[0] + touched.getWidth(),
                        at[1] + touched.getHeight());
                chevronWhen = android.os.SystemClock.uptimeMillis();
                turn(kept, true);
                card.postDelayed(() -> {
                    if (card.hasWindowFocus() && kept.turned) turn(kept, false);
                }, 700);
            }
            return false;
        });
        if (kept.watchingFocus) return;
        kept.watchingFocus = true;
        card.getViewTreeObserver().addOnWindowFocusChangeListener(focused -> {
            if (focused && kept.turned) turn(kept, false);
        });
    }

    /** Where a chevron was last tapped, and when, for the menu it opens to drop down from. */
    @Nullable private static android.graphics.Rect chevronAt;
    private static long chevronWhen;

    /**
     * @return Where a chevron was tapped, where the menu opening now is the one it asked for, or
     *         null. Taken once, so a sheet opened later some other way is not mistaken for it.
     */
    @Nullable
    static android.graphics.Rect lastChevron() {
        android.graphics.Rect at = chevronAt;
        chevronAt = null;
        if (at == null || android.os.SystemClock.uptimeMillis() - chevronWhen > 1500) return null;
        return at;
    }

    private static void turn(Kept kept, boolean over) {
        kept.turned = over;
        if (kept.chevron == null) return;
        android.animation.ValueAnimator turning =
                android.animation.ValueAnimator.ofInt(kept.chevron.getLevel(), over ? 10000 : 0);
        turning.setDuration(over ? 300 : 200);
        turning.setInterpolator(new android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f));
        // A drawable's level changing does not redraw it by itself: only the view's own setter
        // does, so without this the turn was drawn only once something else redrew the row.
        // Whichever chevron the row holds now, which is turned at each step.
        turning.addUpdateListener(animation -> {
            android.graphics.drawable.RotateDrawable chevron = kept.chevron;
            if (chevron == null) return;
            chevron.setLevel((int) animation.getAnimatedValue());
            chevron.invalidateSelf();
        });
        turning.start();
    }

    private static void setText(TextView view, String words) {
        if (!words.contentEquals(view.getText())) view.setText(words);
    }

    /**
     * The score and the comment count, out of Sync's own line under the post, which says
     * "482 points" and "10 comments" on lines of their own, shortened as Sync shortens them.
     */
    private static String[] numbersIn(@Nullable TextView stats) {
        String score = "";
        String comments = "";
        if (stats != null && stats.getText() != null) {
            for (String line : stats.getText().toString().split("\n")) {
                String trimmed = line.trim();
                int space = trimmed.indexOf(' ');
                if (space <= 0) continue;
                String number = trimmed.substring(0, space);
                String word = trimmed.substring(space + 1).toLowerCase(java.util.Locale.US);
                if (word.startsWith("point") || word.startsWith("vote")) score = number;
                else if (word.startsWith("comment")) comments = number;
            }
        }
        return new String[] {score, comments};
    }

    private static void giveBack(View card, Kept kept) {
        try {
            card.setOutlineProvider(kept.outline);
            card.setClipToOutline(kept.clip);
            card.setElevation(kept.elevation);
            if (kept.picture != null) {
                ViewGroup.MarginLayoutParams at =
                        (ViewGroup.MarginLayoutParams) kept.picture.getLayoutParams();
                at.leftMargin = kept.pictureMargins[0];
                at.topMargin = kept.pictureMargins[1];
                at.rightMargin = kept.pictureMargins[2];
                kept.picture.setLayoutParams(at);
                kept.picture.setOutlineProvider(kept.pictureOutline);
                kept.picture.setClipToOutline(kept.pictureClip);
            }
            if (kept.thumbnail != null) {
                kept.thumbnail.setOutlineProvider(kept.thumbnailOutline);
                kept.thumbnail.setClipToOutline(kept.thumbnailClip);
            }
            if (kept.title != null) setPadding(kept.title, kept.titlePadding);
            if (kept.desc != null) setPadding(kept.desc, kept.descPadding);
            if (kept.stats != null) kept.stats.setAlpha(kept.statsAlpha);
            for (Map.Entry<View, Drawable> button : kept.trailing.entrySet()) {
                button.getKey().setBackground(button.getValue());
                owned.remove(button.getKey());
            }
            if (kept.more instanceof android.widget.ImageView) {
                ((android.widget.ImageView) kept.more).setImageDrawable(kept.moreIcon);
                ((android.widget.ImageView) kept.more).setImageTintList(null);
                kept.more.setOnTouchListener(null);
            }
            LinearLayout buttons = kept.buttons;
            buttons.removeAllViews();
            for (View child : kept.order) buttons.addView(child);
            buttons.setGravity(kept.gravity);
            buttons.setPadding(0, buttons.getPaddingTop(), kept.buttonsEnd,
                    buttons.getPaddingBottom());
        } catch (Throwable ex) {
            Logger.printInfo(() -> "expressive: could not give a card back: " + ex);
        }
    }

    private static View rowOf(View card) {
        View row = card;
        ViewParent parent = card.getParent();
        while (parent instanceof View && !isList(parent)) {
            row = (View) parent;
            parent = parent.getParent();
        }
        return row;
    }

    private static int[] paddingOf(View view) {
        return new int[] {view.getPaddingLeft(), view.getPaddingTop(), view.getPaddingRight(),
                view.getPaddingBottom()};
    }

    private static void setPadding(View view, int[] padding) {
        view.setPadding(padding[0], padding[1], padding[2], padding[3]);
    }

    private static ViewOutlineProvider rounded(float corner) {
        return new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
            }
        };
    }

    @Nullable
    /** The comment icon every view's comment count wears, one the icon sets replace. */
    static final String COMMENT_ICON = "outline_comments";

    static Drawable icon(Context context, String name, float size) {
        try {
            int id = app.morphe.extension.shared.ResourceUtils.getIdentifier(
                    app.morphe.extension.shared.ResourceType.DRAWABLE, name);
            if (id == 0) return null;
            Drawable icon = context.getDrawable(id).mutate();
            icon.setBounds(0, 0, Math.round(size), Math.round(size));
            return icon;
        } catch (Throwable ex) {
            return null;
        }
    }

    /**
     * A control's shape at Material's 40dp, centered down a taller row, inset a little from
     * its sides so neighbors in a group stand 2dp apart, and pressed with a ripple where asked.
     */
    private static final class Lozenge extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float corner;
        private final float right;
        private final float tall;
        private final android.graphics.Path path = new android.graphics.Path();
        private final float side;
        @Nullable private final Integer pressed;
        @Nullable private RippleDrawable ripple;
        private final RectF shape = new RectF();

        /** {@code corner} rounds its start, {@code right} its end. */
        Lozenge(int fill, float corner, float right, float tall, float side,
                @Nullable Integer pressed) {
            paint.setColor(fill);
            this.corner = corner;
            this.right = right;
            this.tall = tall;
            this.side = side;
            this.pressed = pressed;
        }

        @Override
        protected void onBoundsChange(@NonNull Rect bounds) {
            float height = Math.min(tall, bounds.height());
            float top = bounds.top + (bounds.height() - height) / 2f;
            shape.set(bounds.left + side, top, bounds.right - side, top + height);
            if (pressed != null) {
                android.graphics.drawable.GradientDrawable mask =
                        new android.graphics.drawable.GradientDrawable();
                mask.setColor(0xFFFFFFFF);
                mask.setCornerRadii(radii(height));
                ripple = new RippleDrawable(ColorStateList.valueOf(pressed), null, mask);
                ripple.setCallback(getCallback());
                ripple.setBounds((int) shape.left, (int) shape.top, (int) shape.right,
                        (int) shape.bottom);
                ripple.setState(getState());
            }
        }

        private float[] radii(float height) {
            float start = Math.min(corner, height / 2f);
            float end = Math.min(right, height / 2f);
            return new float[] {start, start, end, end, end, end, start, start};
        }

        @Override
        public boolean isStateful() {
            return pressed != null;
        }

        @Override
        protected boolean onStateChange(@NonNull int[] state) {
            if (ripple != null) {
                boolean changed = ripple.setState(state);
                invalidateSelf();
                return changed;
            }
            return false;
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            path.reset();
            path.addRoundRect(shape, radii(shape.height()), android.graphics.Path.Direction.CW);
            canvas.drawPath(path, paint);
            if (ripple != null) ripple.draw(canvas);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public void jumpToCurrentState() {
            if (ripple != null) ripple.jumpToCurrentState();
        }

        @Override
        public void setHotspot(float x, float y) {
            if (ripple != null) ripple.setHotspot(x, y);
        }
    }
}
