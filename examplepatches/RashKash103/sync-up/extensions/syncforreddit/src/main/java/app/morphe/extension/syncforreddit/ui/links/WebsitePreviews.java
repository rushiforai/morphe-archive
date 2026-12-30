package app.morphe.extension.syncforreddit.ui.links;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextPaint;
import android.text.TextUtils;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * How large a website preview is drawn, and in what shape.
 *
 * <p><b>Sync draws one card and offers no say in it.</b> The card is a `ReplacementSpan` as wide
 * as the text it sits in, and its height follows from that width — a little under half of it, or
 * rather more for the wider shape a GitHub address is drawn in. A picture that size under every
 * link means a comment carrying a few of them is mostly pictures, which is what issue #64 asked
 * to be able to turn down. The reader pointed at the small row Sync already draws for a link
 * straight to a picture — a thumbnail at the left with the address beside it — and asked for the
 * preview to be offered in that shape as well.
 *
 * <p><b>So the shapes are a ladder, and all but the smallest keep the whole width.</b> Making the
 * card narrower was tried first and is the wrong answer: a preview is a thing to glance at beside
 * the words, so what wants turning down is its height, not the column it sits in.
 *
 * <ul>
 *   <li><b>A card across the width</b> — Sync's own, and what a reader who says nothing keeps.
 *   <li><b>A row with a large picture</b> — the whole width, the picture a square at the left of
 *       it, the address beside that.
 *   <li><b>A row with a small picture</b> — the same, at the size Sync draws its own picture
 *       rows, which is the one the reader asked for.
 *   <li><b>Just the pictures, side by side</b> — the squares alone, with no address written
 *       beside them, run together on one line at the end of the body where everything laid out
 *       goes. Each carries the number Sync wrote as a superscript beside its link, which is what
 *       says which link it belongs to now that there is no address to read.
 * </ul>
 *
 * <p><b>The row shapes are drawn here rather than borrowed.</b> Sync's own picture row is a span
 * of its own with its size settled in two places, one of them the Glide request another class
 * makes — so bending it to a second size would bend Sync's own picture rows with it. Standing in
 * for the card's own drawing touches nothing else: the card is only ever built for a website
 * preview.
 *
 * @noinspection unused
 */
public final class WebsitePreviews {
    /** Which of the shapes below a preview is drawn in. */
    private static final String HOW_LARGE = "sync_up_website_preview_size";

    /** Sync's own, and the answer until a reader says otherwise. */
    public static final String A_CARD = "card";

    public static final String A_WIDE_ROW = "wide_row";

    public static final String A_ROW = "row";

    public static final String A_THUMBNAIL = "thumbnail";

    /** The side of the picture in the larger of the two rows. */
    private static final int A_LARGE_PICTURE = 88;

    /**
     * The side of the picture in the smaller row, and of one drawn on its own.
     *
     * <p>56 because that is what Sync draws its own picture rows at, which is the row the reader
     * asked for: the two then sit in a comment at the same size rather than a few pixels apart.
     */
    private static final int A_SMALL_PICTURE = 56;

    /** What Sync rounds its own cards and picture rows by. */
    private static final int ROUNDED_BY = 12;

    /** The room left either side of the address. */
    private static final int BESIDE_THE_WORDS = 12;

    /**
     * The room between one picture and the next, where they are drawn in a row.
     *
     * <p>Asked for as part of the width each picture is measured at rather than written into the
     * text between them: the space the parse writes is drawn in whatever the words are drawn in,
     * which is a few pixels and leaves the pictures all but touching. Measured on a body carrying
     * four links, where the first two met with nothing between them at all.
     */
    private static final int BETWEEN_PICTURES = 6;

    /** How much of the words' own size the number in a picture's corner is written at. */
    private static final float SMALLER = 0.7f;

    /**
     * How much of the picture's own side the icon standing in for a missing picture is drawn at.
     *
     * <p>Sync draws its own at a flat 36dp, which is right on a card several hundred pixels across
     * and most of the width of a 56dp square. It is a share of the square here instead, so that
     * the two row shapes and the small picture all read the same way.
     */
    private static final float ICON_OF_THE_SQUARE = 0.5f;

    /**
     * What the card is about, told a moment before it is drawn.
     *
     * <p><b>Handed over rather than read back.</b> Everything the card keeps is a private field
     * with a name of the minifier's, so the patch reads the field off the card's own bytecode and
     * hands each one over as the drawing begins — which costs no reflection and cannot go quietly
     * wrong when the app is built again under different names.
     *
     * <p>Both calls are injected at the top of the very method that draws, so what is held here
     * belongs to the card about to be drawn and to nothing else. Drawing is the drawing thread's
     * alone, so one set is enough.
     */
    private static Drawable picture;

    /**
     * What to draw where there is no picture, which is the card's own link icon.
     *
     * <p>Sync builds two icons with every card and centres one of them over the panel where it has
     * nothing to show — a link while it is still being fetched, and a picture with a line through
     * it once the fetch has failed. Only the link is used, in every shape and in Sync's own card
     * alike: a crossed-out picture reads as something broken, where what it means is that the page
     * has no picture to offer, and a preview that is still a link to the page says that plainly.
     * Drawing a bare panel instead is what a reader reads as the patches having broken something,
     * so the card's own icon is borrowed rather than a shape of our own being invented. It is
     * tinted and mutated by the card as it is built, so there is nothing to do to it but give it
     * bounds.
     */
    private static Drawable placeholder;

    private static int width;

    private static int height;

    private static String address;

    private static Integer number;

    private static int words;

    private static int panel;
    /** The number badge's color: the panel's, but always solid. */
    private static int badge;

    /** Reused, because this is the drawing path and an allocation per frame is not free. */
    private static final Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);

    private static final RectF box = new RectF();

    private static final Path shaped = new Path();

    private static final float[] corners = new float[8];

    /** Read once, since it cannot change without the process being rebuilt. */
    private static float density;

    /**
     * What class a preview card is, learnt from the first one built.
     *
     * <p>Needed because the parse lays out every card, picture row and icon it has gathered in one
     * loop, and only a preview card's line break is this bundle's to answer. The class is the
     * minifier's, so it cannot be written down — it is noted as the card is built instead, which
     * is always before anything is laid out.
     */
    private static Class<?> theCard;

    /**
     * Which preview each card is, noted as it is built.
     *
     * <p>The number is the card's own 1-based place in the list of things the parse has gathered
     * to lay out — Sync builds it as `gathered.size() + 1` — which is the same list, in the same
     * order, that the layout then walks. So two cards whose numbers run on are two cards side by
     * side in that walk, and that is the whole of how the first picture of a run is told from the
     * rest. It is handed over as the card is built rather than read back off it, for the same
     * reason everything else here is: the field holding it is named by the minifier.
     *
     * <p>Weak keys, since a card lives exactly as long as the text that carries it.
     */
    private static final Map<Object, Integer> numbers = new WeakHashMap<>();

    /**
     * The number of the card laid out a moment ago, or nothing where that was not a card.
     *
     * <p>Only ever read a line later in the same walk, and a wrong answer puts a line break where
     * a space belonged, so nothing here needs to be safe against two parses at once.
     */
    private static Integer lastLaidOut;

    /** How many more times a picture that failed to arrive is asked for before giving up. */
    private static final int TRIES_AGAIN = 2;

    /** How long to wait before the first try again, doubled for the next. */
    private static final long WAIT_FIRST_MS = 1500;

    /**
     * How many times each card has failed, kept by card.
     *
     * <p>Not by address: Sync builds a body's text more than once as a screen settles, and each
     * build makes cards of its own that ask for the same picture at the same moment. Counted by
     * address, the cards for one link used up one another's tries and gave up after a single
     * round — measured as four tries logged inside a second and a half. A card that is built again
     * later starts its tries again, which costs little: a page that genuinely names no picture is
     * answered from memory by the interceptor rather than read again.
     *
     * <p>Weak keys, since a card lives exactly as long as the text that carries it. Only ever
     * touched on the drawing thread, where Glide reports and where the tries are posted, so it
     * needs no lock.
     */
    private static final Map<Object, Integer> failures = new WeakHashMap<>();

    private static Handler handler;

    private WebsitePreviews() {}

    /**
     * Called where Glide tells a card its picture could not be fetched, before the card does
     * anything about it.
     *
     * <p><b>Sync gives up on the first refusal.</b> A preview that failed on a slow moment — a
     * page that took too long, a connection changing over — then stays a placeholder for as long
     * as the text is on the screen. So it is asked for twice more, a little apart, and only then
     * left as the link icon.
     *
     * @param card    The card, which the patch has made a {@link Runnable} that asks Glide again
     *                exactly as Sync first did.
     * @param address The link the card is a preview of, which is only said in the log.
     * @return Whether it is being tried again, in which case the card must not mark itself as
     *         having failed.
     */
    public static boolean tryAgain(Object card, String address) {
        try {
            if (!(card instanceof Runnable) || address == null) {
                return false;
            }
            Integer before = failures.get(card);
            int failed = before == null ? 1 : before + 1;
            failures.put(card, failed);
            if (failed > TRIES_AGAIN) {
                Logger.printInfo(() -> "previews: giving up on the picture for " + address
                        + " after " + failed + " tries");
                return false;
            }
            if (handler == null) {
                handler = new Handler(Looper.getMainLooper());
            }
            long wait = WAIT_FIRST_MS << (failed - 1);
            Logger.printInfo(() -> "previews: the picture for " + address + " failed, trying again in "
                    + wait + "ms");
            Runnable askAgain = (Runnable) card;
            handler.postDelayed(() -> {
                try {
                    askAgain.run();
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "previews: could not ask again for " + address + ": " + ex);
                }
            }, wait);
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "previews: could not tell whether to try again: " + ex);
            return false;
        }
    }

    /**
     * @return Which shape the reader asked for, or Sync's own where they have not said.
     *
     * <p><b>Anything unrecognised is Sync's own card.</b> The list this is written by offers four
     * answers and nothing else can write it — but a reader's settings outlive any one build of
     * these patches, and a value left behind by a build that offered different answers would
     * otherwise be read as "not a card" and drawn as a row of whatever height the card had worked
     * out. Measured on a device, where a value left over from a shelved way of doing this drew a
     * picture the height of the whole card.
     */
    private static String shape() {
        try {
            String asked = SyncUpSettings.word(HOW_LARGE, A_CARD);
            if (A_WIDE_ROW.equals(asked) || A_ROW.equals(asked) || A_THUMBNAIL.equals(asked)) {
                return asked;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "previews: could not tell which shape to draw: " + ex);
        }
        return A_CARD;
    }

    /** @return The side of the picture in the chosen shape, in pixels. */
    private static int side() {
        String shape = shape();
        if (A_WIDE_ROW.equals(shape)) {
            return pixels(A_LARGE_PICTURE);
        }
        if (A_ROW.equals(shape) || A_THUMBNAIL.equals(shape)) {
            return pixels(A_SMALL_PICTURE);
        }
        return 0;
    }

    private static int pixels(int dp) {
        if (density <= 0) {
            Context context = Utils.getContext();
            density = context == null
                    ? 2f
                    : context.getResources().getDisplayMetrics().density;
        }
        return Math.round(dp * density);
    }

    /**
     * Called with the width a preview is about to be built at.
     *
     * @param room How wide the text it sits in may be drawn, which is what Sync passes.
     * @return The same, except for a picture drawn on its own: that one is a square sitting beside
     *         its neighbours rather than a block across the line, so it is as wide as it is tall
     *         and a little over, which is the room between it and the next.
     */
    public static int widthFor(int room) {
        try {
            if (room > 0 && A_THUMBNAIL.equals(shape())) {
                return pixels(A_SMALL_PICTURE) + pixels(BETWEEN_PICTURES);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "previews: could not tell how wide to draw one: " + ex);
        }
        return room;
    }

    /**
     * Called with the height the card has just worked out for itself, which is its width in the
     * shape it is drawn in.
     *
     * @return The same for a card, and the picture's own side for anything drawn as a row, where
     *         the picture fills the height and the address is written beside it.
     */
    public static int heightFor(int theirs) {
        try {
            int side = side();
            if (side > 0) {
                return side;
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "previews: could not tell how tall to draw one: " + ex);
        }
        return theirs;
    }

    /**
     * Called as a preview card is built, so that one can be told from Sync's own spans and so that
     * which preview it is can be read back when it is laid out.
     */
    public static void cardIsA(Object card, Integer number) {
        if (card == null) {
            return;
        }
        theCard = card.getClass();
        if (number != null) {
            numbers.put(card, number);
        }
    }

    /**
     * Called with each thing the parse is about to lay out, in place of the line break Sync puts
     * in front of all of them.
     *
     * <p><b>A space between one picture and the next, and a line break in front of the first.</b>
     * Pictures drawn on their own are a row, so they run on together — but the row belongs at the
     * end of the body with everything else that is laid out, rather than joined onto the last line
     * of the words. So the break is answered only for a picture that follows another, which is the
     * card whose number runs straight on from the one laid out before it.
     *
     * @return What to write in front of this one: a space for a picture following a picture, and
     *         the line break for everything else — every other shape, the first of a row, and each
     *         of Sync's own spans in that same list.
     */
    public static String between(Object laidOut) {
        try {
            if (laidOut != null && laidOut.getClass() == theCard && A_THUMBNAIL.equals(shape())) {
                Integer number = numbers.get(laidOut);
                boolean followsOne = number != null
                        && lastLaidOut != null
                        && number == lastLaidOut + 1;
                lastLaidOut = number;
                if (followsOne) {
                    return " ";
                }
                return "\n";
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "previews: could not tell what to put in front of one: " + ex);
        }
        // Anything that is not a picture of ours breaks the run, so the next one begins a row of
        // its own rather than reading as a continuation of a row several lines up.
        lastLaidOut = null;
        return "\n";
    }

    /**
     * Called as the drawing begins, with the link icon the card draws where it has no picture,
     * whether that is because the picture is still on its way or because it never came.
     */
    public static void missing(Drawable link) {
        placeholder = link;
    }

    /** Called as the drawing begins, with the picture and the room it has. */
    public static void showing(Drawable picture, int width, int height) {
        WebsitePreviews.picture = picture;
        WebsitePreviews.width = width;
        WebsitePreviews.height = height;
    }

    /** Called as the drawing begins, with the address and the colours the card was dressed in. */
    public static void saying(String address, Integer number, int words, int panel) {
        WebsitePreviews.address = address;
        WebsitePreviews.number = number;
        WebsitePreviews.words = words;
        WebsitePreviews.panel = panel;
        WebsitePreviews.badge = panel;
        try {
            WebsitePreviews.panel =
                    app.morphe.extension.syncforreddit.ui.expressive.Threads.previewPanel(panel);
            WebsitePreviews.badge =
                    app.morphe.extension.syncforreddit.ui.expressive.Threads.previewBadge(panel);
        } catch (Throwable ex) {
            // Expressive is not in the build.
        }
    }

    /**
     * Stands in for the card's own drawing.
     *
     * @return Whether it was drawn here. Answering false leaves Sync to draw its card exactly as
     *         it always has, which is what a reader who has chosen nothing gets.
     */
    public static boolean drawInstead(Canvas canvas, CharSequence text, int start, int end,
                                      float x, int top, int y, int bottom, Paint paint) {
        String shape;
        boolean alone;
        Drawable drawn = picture;
        int across = width;
        int tall = height;
        boolean card;
        try {
            shape = shape();
            if (across <= 0 || tall <= 0) {
                return false;
            }
            // Sync's own card is drawn here too, in the same color. Sync fills a square and
            // paints the page's color over its corners, which leaves notches wherever the card
            // stands on anything but the page, as it does in a comment; and in Expressive, where
            // Sync's card color is the comment's own segment, the card vanished into it.
            card = A_CARD.equals(shape);
            alone = A_THUMBNAIL.equals(shape);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "previews: could not tell what to draw: " + ex);
            return false;
        }

        // Everything that could fail has been asked already, so from here the canvas is left as
        // it was found whatever happens. Half a row is a better answer than a row drawn twice:
        // Sync's own drawing would be laid over ours rather than instead of it.
        int saved = canvas.save();
        try {
            if (card) {
                acrossTheWidth(canvas, paint, drawn, x, bottom - tall, across, tall);
                return true;
            }

            // The square itself. A picture drawn on its own was measured a little wider than it
            // is tall, and that difference is the room before the next one, so it is left empty.
            float side = Math.min(tall, across);
            float radius = pixels(ROUNDED_BY);
            canvas.translate(x, bottom - tall);

            brush.setStyle(Paint.Style.FILL);
            brush.setColor(panel);
            if (!alone) {
                // The whole row, rounded on all four corners. Sync fakes its card's corners by
                // painting the page's own colour over them, which it has to because it fills a
                // plain rectangle first; rounding the fill itself leaves whatever is behind the
                // text showing through, which is the same thing done properly.
                box.set(0, 0, across, tall);
                canvas.drawRoundRect(box, radius, radius, brush);
            }

            // The picture's own corners: all four where it is the whole of what is drawn, and the
            // left-hand pair where it sits against the address.
            corners[0] = radius;
            corners[1] = radius;
            corners[2] = alone ? radius : 0f;
            corners[3] = alone ? radius : 0f;
            corners[4] = alone ? radius : 0f;
            corners[5] = alone ? radius : 0f;
            corners[6] = radius;
            corners[7] = radius;
            box.set(0, 0, side, side);
            shaped.rewind();
            shaped.addRoundRect(box, corners, Path.Direction.CW);

            if (drawn == null) {
                // Nothing fetched yet, or nothing to fetch. A picture on its own would be
                // invisible without something standing in its place.
                if (alone) {
                    canvas.drawPath(shaped, brush);
                }
                insteadOfOne(canvas, side);
            } else {
                fill(drawn, side);
                rounded(canvas, drawn);
            }

            if (alone) {
                numbered(canvas, paint, side);
            } else {
                beside(canvas, paint, side, across, tall);
            }
            return true;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "previews: could not draw one: " + ex);
            return true;
        } finally {
            canvas.restoreToCount(saved);
        }
    }

    /**
     * Sync's card, drawn here in its own color, or Expressive's: the picture across the top with its upper
     * corners rounded, or the card's icon in its place, and the address along the foot. The
     * panel is rounded itself, so none of Sync's corner notches, which paint the page's color
     * over a square fill, are drawn.
     */
    private static void acrossTheWidth(Canvas canvas, Paint paint, Drawable drawn, float x,
                                       int top, int across, int tall) {
        float radius = pixels(ROUNDED_BY);
        float pad = pixels(BESIDE_THE_WORDS);
        Paint.FontMetrics how = paint.getFontMetrics();
        float line = how.descent - how.ascent;
        float pictureTall = Math.max(0, tall - line - pad - pad);
        canvas.translate(x, top);

        brush.setStyle(Paint.Style.FILL);
        brush.setColor(panel);
        box.set(0, 0, across, tall);
        canvas.drawRoundRect(box, radius, radius, brush);

        if (drawn != null && pictureTall > 0) {
            corners[0] = radius;
            corners[1] = radius;
            corners[2] = radius;
            corners[3] = radius;
            corners[4] = 0f;
            corners[5] = 0f;
            corners[6] = 0f;
            corners[7] = 0f;
            box.set(0, 0, across, pictureTall);
            shaped.rewind();
            shaped.addRoundRect(box, corners, Path.Direction.CW);
            covering(drawn, across, pictureTall);
            rounded(canvas, drawn);
        } else if (placeholder != null) {
            // The size Sync centres its own icon at.
            int wide = Math.min(pixels(36), Math.round(pictureTall));
            int left = Math.round((across - wide) / 2f);
            int from = Math.round((pictureTall - wide) / 2f);
            placeholder.setBounds(left, from, left + wide, from + wide);
            placeholder.draw(canvas);
        }

        if (address == null) {
            return;
        }
        String said = number == null ? address : "(" + number + ") " + address;
        TextPaint measuring = paint instanceof TextPaint ? (TextPaint) paint : new TextPaint(paint);
        CharSequence shown = TextUtils.ellipsize(said, measuring, Math.max(0, across - pad - pad),
                TextUtils.TruncateAt.END);
        int was = paint.getColor();
        try {
            paint.setColor(words);
            canvas.drawText(shown.toString(), pad, tall - pad - how.descent, paint);
        } finally {
            paint.setColor(was);
        }
    }

    /** The shape a picture is cut to, drawn smoothly. */
    private static final Paint mask = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Lays the picture over that shape, keeping it only where the shape was drawn. */
    private static final Paint within = new Paint();

    static {
        within.setXfermode(new android.graphics.PorterDuffXfermode(
                android.graphics.PorterDuff.Mode.SRC_IN));
    }

    /**
     * Draws the picture cut to {@link #shaped}, with smooth corners. Clipping to a path is drawn
     * without anti-aliasing, which left the picture's curve jagged against the panel's. Instead
     * the shape is drawn, smoothly, into a layer of its own, and the picture into a second layer
     * laid over it source-in, so the picture is kept only where the shape is, edges and all.
     */
    private static void rounded(Canvas canvas, Drawable picture) {
        shaped.computeBounds(box, true);
        int layer = canvas.saveLayer(box, null);
        try {
            canvas.drawPath(shaped, mask);
            canvas.saveLayer(box, within);
            picture.draw(canvas);
        } finally {
            canvas.restoreToCount(layer);
        }
    }

    /** Sizes the picture to cover a box of the given size without being stretched to it. */
    private static void covering(Drawable picture, float wideAs, float tallAs) {
        int wide = picture.getIntrinsicWidth();
        int high = picture.getIntrinsicHeight();
        if (wide <= 0 || high <= 0) {
            picture.setBounds(0, 0, Math.round(wideAs), Math.round(tallAs));
            return;
        }
        float scale = Math.max(wideAs / wide, tallAs / high);
        int drawnWide = Math.round(wide * scale);
        int drawnHigh = Math.round(high * scale);
        int left = Math.round((wideAs - drawnWide) / 2);
        int top = Math.round((tallAs - drawnHigh) / 2);
        picture.setBounds(left, top, left + drawnWide, top + drawnHigh);
    }

    /**
     * Draws the card's own icon in the middle of the square where there is no picture to draw.
     *
     * <p>An empty panel reads as something having gone wrong with the patches rather than as a
     * preview with nothing to show, which is what a reader reported of the row shapes: Sync's card
     * has always drawn an icon here and the smaller shapes were drawing a plain grey box.
     */
    private static void insteadOfOne(Canvas canvas, float side) {
        Drawable icon = placeholder;
        if (icon == null) {
            return;
        }
        int wide = Math.round(side * ICON_OF_THE_SQUARE);
        int from = Math.round((side - wide) / 2f);
        icon.setBounds(from, from, from + wide, from + wide);
        icon.draw(canvas);
    }

    /**
     * Sizes the picture to cover a square without being stretched to it.
     *
     * <p>Sync asks Glide for a picture cropped to the card's own shape, which is a wide one, and
     * then draws it into the box whole — right for a card and wrong for a square, where it would
     * be squeezed. The middle of it is taken instead, which is what cropping to a square means.
     */
    private static void fill(Drawable picture, float side) {
        int whole = Math.round(side);
        int wide = picture.getIntrinsicWidth();
        int high = picture.getIntrinsicHeight();
        if (wide <= 0 || high <= 0) {
            picture.setBounds(0, 0, whole, whole);
            return;
        }
        float scale = Math.max(side / wide, side / high);
        int drawnWide = Math.round(wide * scale);
        int drawnHigh = Math.round(high * scale);
        int left = (whole - drawnWide) / 2;
        int top = (whole - drawnHigh) / 2;
        picture.setBounds(left, top, left + drawnWide, top + drawnHigh);
    }

    /**
     * Writes which preview this is in the corner of a picture standing on its own.
     *
     * <p>Without it the shape is a row of pictures and nothing saying which link each belongs to:
     * the number Sync writes as a superscript stays beside the link, a paragraph or more above the
     * row, and there is no address here to read instead.
     */
    private static void numbered(Canvas canvas, Paint paint, float side) {
        if (number == null) {
            return;
        }
        String said = String.valueOf(number);
        int wasColour = paint.getColor();
        float wasSize = paint.getTextSize();
        try {
            paint.setTextSize(wasSize * SMALLER);
            Paint.FontMetrics how = paint.getFontMetrics();
            float pad = pixels(3);
            float high = how.descent - how.ascent + pad;
            float wide = Math.max(high, paint.measureText(said) + high / 2f + high / 2f);
            // A pill set into the picture's corner so that its curve runs parallel to the
            // picture's: in from the corner by the difference between the two radii. A badge
            // with corners of its own size read as a second, unrelated shape.
            float edge = Math.max(pixels(2), pixels(ROUNDED_BY) - high / 2f);
            box.set(side - edge - wide, side - edge - high, side - edge, side - edge);

            brush.setColor(badge);
            canvas.drawRoundRect(box, high / 2f, high / 2f, brush);
            paint.setColor(words);
            canvas.drawText(said, box.centerX() - paint.measureText(said) / 2f,
                    box.bottom - pad / 2 - how.descent, paint);
        } finally {
            paint.setColor(wasColour);
            paint.setTextSize(wasSize);
        }
    }

    /** Writes the address beside the picture, cut off at the end where there is not room. */
    private static void beside(Canvas canvas, Paint paint, float side, int across, int tall) {
        if (address == null) {
            return;
        }
        float from = side + pixels(BESIDE_THE_WORDS);
        float room = across - from - pixels(BESIDE_THE_WORDS);
        if (room <= 0) {
            return;
        }
        String said = number == null ? address : "(" + number + ") " + address;
        TextPaint measuring = paint instanceof TextPaint
                ? (TextPaint) paint
                : new TextPaint(paint);
        CharSequence shown =
                TextUtils.ellipsize(said, measuring, room, TextUtils.TruncateAt.END);

        // Down the middle of the row rather than on the card's own baseline, which is the one
        // difference between this and the card: the address is the row's only line.
        Paint.FontMetrics how = paint.getFontMetrics();
        float baseline = tall / 2f - (how.ascent + how.descent) / 2f;

        int was = paint.getColor();
        try {
            // The colour the words around it were drawn in. The paint handed over carries the
            // link colour, since the characters the card covers are a link as well, and an
            // address written in it would read as a second link inside the row.
            paint.setColor(words);
            canvas.drawText(shown.toString(), from, baseline, paint);
        } finally {
            paint.setColor(was);
        }
    }
}
