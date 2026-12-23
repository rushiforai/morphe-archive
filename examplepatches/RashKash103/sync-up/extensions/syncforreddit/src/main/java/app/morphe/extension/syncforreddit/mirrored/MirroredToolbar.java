package app.morphe.extension.syncforreddit.mirrored;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.mirror.MirrorAddress;
import app.morphe.extension.syncforreddit.mirror.MirrorServer;
import app.morphe.extension.syncforreddit.mirror.MirrorSite;
import app.morphe.extension.syncforreddit.mirror.MirrorSites;

/**
 * The bar above a mirrored thread.
 *
 * <p>Sync draws a comments screen's heading out of the feed it was opened from: the subreddit's
 * icon, its name, and the order the comments are in. None of the three is right above a mirror.
 * There is no subreddit, so the icon falls back to the generic letter Sync draws for one it has
 * no picture of; the order is one this bundle refuses to change; and the name is whatever the
 * thread was asked for under until the post itself lands.
 *
 * <p><b>Everything here is undone as well as done.</b> One toolbar is reused from screen to
 * screen, so a view hidden above a mirror is a view missing above the next subreddit, and a
 * name blanked is a name blanked for good. What was changed is remembered against the bar
 * itself and put back the first time this is handed one that is not ours.
 *
 * @noinspection unused
 */
public final class MirroredToolbar {
    /** What the bar calls the name of the feed, the line under it, and the picture beside. */
    private static final String A_TITLE = "toolbar_title_small";

    private static final String AN_ORDER = "toolbar_sort_small";

    private static final String A_PICTURE = "subview";

    /** The first of the bar's own buttons, which ours is put in front of. */
    private static final String A_SEARCH = "menu_search";

    /**
     * The one button on the bar that can do nothing here.
     *
     * <p><b>Search stays and sort does not.</b> Measured on a mirrored thread: searching the
     * comments works exactly as it does on Reddit's own — it reads what is already loaded,
     * finds the mirrored comments and highlights the matches — because nothing about it asks
     * Reddit anything. Sorting does ask, and the answer comes in one order the instance
     * decided, so tapping it only ever says that it cannot be changed. A button whose whole
     * behaviour is to explain itself is worse than no button, and taking it away gives the
     * handle back the width the service's mark costs.
     */
    private static final String A_SORT = "menu_sort";

    /** What the tag on our own button is, so that it is added once and found again. */
    private static final int OURS = "sync_up_brand_button".hashCode();

    /**
     * How much larger the name is drawn with nothing under it.
     *
     * <p>The two lines are laid out one above the other, so taking the order away leaves the
     * name sitting against the top of a space meant for two — which reads as a heading that has
     * lost something rather than as one line. It is centred and given some of the room back.
     */
    private static final float LARGER = 1.2f;

    /** How long to go on waiting for the post, in frames rather than in milliseconds. */
    private static final int FRAMES_TO_WAIT = 90;

    /** The text size each bar's name was given before we made it larger. */
    private static final WeakHashMap<TextView, Float> WAS_SIZED = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private MirroredToolbar() {}

    /**
     * Called each time the bar is filled in, which Sync does more than once per screen.
     *
     * <p><b>Deferred.</b> The name is written after the call this is injected at, so a question
     * asked now is asked of the name the last screen had.
     */
    public static void settle(Object toolbar) {
        try {
            if (!(toolbar instanceof View)) {
                return;
            }
            View bar = (View) toolbar;
            bar.post(() -> {
                try {
                    dress(bar);
                } catch (Throwable ex) {
                    Logger.printInfo(() -> "mirrored: could not dress the toolbar: " + ex);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not reach the toolbar: " + ex);
        }
    }

    private static void dress(View bar) {
        TextView named = text(bar, A_TITLE);
        TextView order = text(bar, AN_ORDER);
        if (named == null || order == null) {
            return;
        }

        String ours = idOfOurThread(bar);
        CharSequence says = named.getText();
        boolean handled = says != null && Mirrored.isAHandle(says.toString());
        if (ours == null && !handled) {
            putBack(bar, named, order);
            return;
        }

        // The order Instagram and X answer in is not one of Sync's, and a reader who taps the
        // line is told it cannot be changed — so it is emptied rather than left claiming an
        // order that was refused a moment ago.
        order.setText("");
        order.setVisibility(View.GONE);
        oneLine(named, true);

        // **The name is borrowed until the post lands.** A thread of ours is asked for as
        // `/r/x/comments/xt…`, so until then Sync draws the word it asked for. Blank reads as
        // loading; a borrowed subreddit reads as the wrong post.
        if (!handled) {
            named.setText("");
        }

        picture(bar, ours);
        sort(bar, false);
        brand(bar, ours, named.getCurrentTextColor(), named.getText());
    }

    /** Gives the bar back everything it had before a mirror was shown in it. */
    private static void putBack(View bar, TextView named, TextView order) {
        order.setVisibility(View.VISIBLE);
        oneLine(named, false);

        View picture = within(bar, A_PICTURE);
        if (picture != null) {
            picture.setVisibility(View.VISIBLE);
        }
        sort(bar, true);
        View button = bar.getRootView().findViewWithTag(OURS);
        if (button != null) {
            button.setVisibility(View.GONE);
        }
    }

    /** Shows or hides the bar's sort button, which a mirror has no use for. */
    private static void sort(View bar, boolean wanted) {
        try {
            View button = within(bar.getRootView(), A_SORT);
            if (button != null) {
                button.setVisibility(wanted ? View.VISIBLE : View.GONE);
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not settle the sort button: " + ex);
        }
    }

    /**
     * Draws the name as one line rather than as the upper of two.
     *
     * <p>The size it had is remembered against the view, because this bar is handed a feed with
     * an order a moment later and a name left enlarged is a name that does not match the one on
     * every other screen.
     */
    private static void oneLine(TextView named, boolean alone) {
        try {
            Float was = WAS_SIZED.get(named);
            if (was == null) {
                was = named.getTextSize();
                WAS_SIZED.put(named, was);
            }
            named.setTextSize(TypedValue.COMPLEX_UNIT_PX, alone ? was * LARGER : was);

            // The two lines sit in a column of their own, so where only one is left it is that
            // column that has to centre it: the name itself has no room of its own to move in.
            if (named.getParent() instanceof LinearLayout) {
                LinearLayout line = (LinearLayout) named.getParent();
                line.setGravity(alone ? android.view.Gravity.CENTER_VERTICAL
                        : android.view.Gravity.NO_GRAVITY);
                if (line.getParent() instanceof LinearLayout) {
                    ((LinearLayout) line.getParent()).setGravity(
                            alone ? android.view.Gravity.CENTER_VERTICAL
                                    : android.view.Gravity.NO_GRAVITY);
                }
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not size the name: " + ex);
        }
    }

    // region The author's own picture

    /**
     * Puts the author's picture where Sync would draw a subreddit's.
     *
     * <p><b>Hidden first, and only then filled in.</b> Sync asks its own store for the feed's
     * icon, and for a mirror there is none — so what a reader saw was the real `r/instagram`
     * subreddit's logo for as long as the thread took to arrive, then the generic letter once
     * the name became a handle. Two wrong pictures in a row, the second of which stays. Taking
     * it away at once and bringing it back with the right one leaves a gap rather than a lie.
     *
     * <p>The picture is noted as the thread is built, so it is not there on the first frame.
     * It is asked for again before each frame until it is, which costs a map lookup.
     */
    private static void picture(View bar, @Nullable String ours) {
        View found = within(bar, A_PICTURE);
        if (!(found instanceof ImageView)) {
            return;
        }
        ImageView picture = (ImageView) found;
        // **Taken away first, whatever happens next.** Measured: left as it was while the
        // picture was asked for, the generic letter stayed on the screen throughout — and
        // where the instance cannot answer for the picture it stays for good. A gap says
        // nothing; the letter says this thread belongs to a subreddit, which it does not.
        picture.setVisibility(View.INVISIBLE);
        String address = ours == null ? null : MirroredCounts.pictureOf(ours);
        if (address == null || address.isEmpty()) {
            if (ours != null) {
                waitForIt(picture, ours);
            }
            return;
        }
        fetchInto(picture, address);
    }

    private static void waitForIt(ImageView picture, String ours) {
        ViewTreeObserver watching = picture.getViewTreeObserver();
        if (!watching.isAlive()) {
            return;
        }
        watching.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private int frames;

            @Override
            public boolean onPreDraw() {
                try {
                    String address = MirroredCounts.pictureOf(ours);
                    if (address == null || address.isEmpty()) {
                        if (++frames < FRAMES_TO_WAIT) {
                            return true;
                        }
                        stop();
                        return true;
                    }
                    stop();
                    fetchInto(picture, address);
                } catch (Throwable ex) {
                    stop();
                    Logger.printInfo(() -> "mirrored: could not wait for the picture: " + ex);
                }
                return true;
            }

            private void stop() {
                ViewTreeObserver alive = picture.getViewTreeObserver();
                if (alive.isAlive()) {
                    alive.removeOnPreDrawListener(this);
                }
            }
        });
    }

    /**
     * Fetches the picture and draws it in, round, as the app draws every other one.
     *
     * <p>Not through Glide. Sync registers its own loader on a client of its own and Glide's
     * own members are renamed, so reaching it from here would mean naming them; a picture this
     * small is one request and one decode. It goes through the instance, so it is offered that
     * instance's password and client certificate the way everything else of ours is.
     */
    static void fetchInto(ImageView picture, String address) {
        // **A feed row is bound again every time it scrolls past**, so a picture asked for on
        // each bind is the same request over and over -- and on a mirrored timeline every row
        // wants the same one. Kept by address, which is the account's own picture, so a feed
        // of one account costs a single fetch however far it is scrolled.
        Bitmap kept = keptFor(address);
        if (kept != null) {
            drawInto(picture, kept);
            return;
        }
        new Thread(() -> {
            Bitmap drawn = null;
            try {
                HttpURLConnection asking =
                        (HttpURLConnection) new URL(address).openConnection();
                asking.setRequestMethod("GET");
                asking.setConnectTimeout(5000);
                asking.setReadTimeout(5000);
                for (MirrorSite site : MirrorSites.all()) {
                    if (MirrorAddress.isOurAddress(site, address)) {
                        MirrorServer.offerOn(site, asking);
                        String said = MirrorServer.authorization(site);
                        if (said != null && !said.isEmpty()) {
                            asking.setRequestProperty("Authorization", said);
                        }
                        break;
                    }
                }
                try (InputStream answered = asking.getInputStream()) {
                    drawn = BitmapFactory.decodeStream(answered);
                } finally {
                    asking.disconnect();
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "mirrored: no picture for the toolbar: " + ex);
            }

            Bitmap settled = drawn;
            if (settled == null) {
                return;
            }
            keep(address, settled);
            drawInto(picture, settled);
        }, "sync-up-face").start();
    }

    /**
     * @return The picture as a circle, which is how Sync draws the one beside a feed's name.
     *
     *         <p>Drawn rather than clipped, since a view that is not told to clip simply draws
     *         the square and a square picture in a row of round ones reads as a mistake.
     */
    private static Bitmap round(Bitmap from) {
        int side = Math.min(from.getWidth(), from.getHeight());
        Bitmap circle = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
        Canvas onto = new Canvas(circle);
        Paint with = new Paint(Paint.ANTI_ALIAS_FLAG);
        with.setShader(new BitmapShader(from, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        // Centred, so that a picture taller than it is wide is cropped from both ends rather
        // than from the bottom alone.
        onto.translate(-(from.getWidth() - side) / 2f, -(from.getHeight() - side) / 2f);
        onto.drawCircle((from.getWidth()) / 2f, (from.getHeight()) / 2f, side / 2f, with);
        return circle;
    }

    // endregion

    // region The service's own mark

    /**
     * Puts the service's own mark in the bar, in front of the buttons that were there.
     *
     * <p>It says where the thread came from, which the name alone does not — a handle is a
     * handle on either service — and tapping it opens the post where it really lives, which is
     * the one thing a reader cannot do from a mirror.
     *
     * <p>Added once and hidden rather than removed, because the bar is reused: a button taken
     * out is a button added again on the next mirrored thread, and the two would accumulate.
     */
    private static void brand(View bar, @Nullable String ours, int colour,
            @Nullable CharSequence handle) {
        try {
            Mirrored.Source source = ours == null ? null : Mirrored.sourceOf(ours);

            // **Not from the bar.** What this is handed is the header view — the picture and
            // the two lines of words — and the bar's own buttons are its siblings rather than
            // its children, so asking the header for the search button found nothing and the
            // mark was silently never added. Asked of the whole window instead.
            View search = within(bar.getRootView(), A_SEARCH);
            if (search == null || !(search.getParent() instanceof ViewGroup)) {
                return;
            }
            ViewGroup buttons = (ViewGroup) search.getParent();

            // **Looked for where it was put, not where this was called with.** Asked of the
            // header view it is never found, so each of the three writes of the bar added
            // another: measured as four marks in a row, with the name squeezed out of the
            // space they took.
            ImageButton button = (ImageButton) buttons.findViewWithTag(OURS);
            if (source == null) {
                if (button != null) {
                    button.setVisibility(View.GONE);
                }
                return;
            }

            Drawable mark = marked(bar.getContext(), source, colour, iconSizeOf(search));
            if (mark == null) {
                return;
            }

            if (button == null) {
                button = new ImageButton(bar.getContext());
                button.setTag(OURS);
                // **Centred by the view, not by borrowed padding.** The bar's own buttons are
                // menu items whose padding is not symmetrical, and copying it put our glyph
                // five pixels right of the middle of its cell — measured as ink from 744 to
                // 796 in a cell running 702 to 828. Drawn at its own size and centred instead,
                // which lands it exactly where every other icon in the row lands.
                button.setScaleType(ImageView.ScaleType.CENTER);
                button.setPadding(0, 0, 0, 0);
                Drawable background = search.getBackground();
                if (background != null && background.getConstantState() != null) {
                    button.setBackground(background.getConstantState().newDrawable().mutate());
                }
                buttons.addView(button, buttons.indexOfChild(search));
                sameShapeAs(button, search);
            }
            button.setImageDrawable(mark);
            button.setVisibility(View.VISIBLE);
            button.setContentDescription("Open on " + source.named);

            String id = ours;
            String who = handle == null ? null : handle.toString();
            button.setOnClickListener(view -> outwards(view.getContext(), id, who));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not mark the toolbar: " + ex);
        }
    }

    /** Copies the figures off the button beside, since the parent makes the parameters. */
    private static void sameShapeAs(View ours, View beside) {
        try {
            ViewGroup.LayoutParams mine = ours.getLayoutParams();
            ViewGroup.LayoutParams theirs = beside.getLayoutParams();
            if (mine == null || theirs == null) {
                return;
            }
            mine.width = theirs.width;
            mine.height = theirs.height;
            if (mine instanceof ViewGroup.MarginLayoutParams
                    && theirs instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams gaps = (ViewGroup.MarginLayoutParams) mine;
                ViewGroup.MarginLayoutParams beyond = (ViewGroup.MarginLayoutParams) theirs;
                gaps.setMargins(beyond.leftMargin, beyond.topMargin,
                        beyond.rightMargin, beyond.bottomMargin);
                gaps.setMarginStart(beyond.getMarginStart());
                gaps.setMarginEnd(beyond.getMarginEnd());
            }
            if (beside.getMinimumWidth() > 0) {
                ours.setMinimumWidth(beside.getMinimumWidth());
            }
            if (beside.getMinimumHeight() > 0) {
                ours.setMinimumHeight(beside.getMinimumHeight());
            }
            ours.setLayoutParams(mine);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not shape the mark: " + ex);
        }
    }

    /**
     * @return The service's own mark, tinted to match the words beside it, or null where this
     *         build does not carry one.
     *
     *         <p>Looked up by name rather than by a number, because the drawing is written into
     *         the app by the patch and has no id anything here could be compiled against. A
     *         build carrying one patch and not the other therefore finds one mark and not the
     *         other, and simply goes without.
     */
    /**
     * @return How big the bar draws its own icons, read off the button ours stands beside, or
     *         nought where it cannot be read.
     *
     *         <p><b>Measured, because the boxes agree and the drawings do not.</b> The cells are
     *         identical — 126 pixels each, side by side at 702, 828 and 954 — so nothing about
     *         the layout explains why ours read as crowding its neighbour. The ink does: Sync's
     *         magnifier draws 45 pixels square and a mark left at its own intrinsic 24dp drew
     *         53, which closes the gap on one side by eight pixels and nothing on the other.
     *         The bar's buttons are menu items, so the icon is a compound drawable and its
     *         intrinsic size is exactly the figure wanted.
     */
    private static int iconSizeOf(View beside) {
        try {
            if (!(beside instanceof TextView)) {
                return 0;
            }
            TextView menuItem = (TextView) beside;
            // **Relatively, first.** A menu item sets its icon with the start/end form, which
            // `getCompoundDrawables` does not answer for at all — so reading only that one
            // found nothing, the mark fell back to its own 24dp, and it drew 53 pixels where
            // the bar draws 45.
            for (Drawable each : menuItem.getCompoundDrawablesRelative()) {
                if (each != null && each.getIntrinsicWidth() > 0) {
                    return each.getIntrinsicWidth();
                }
            }
            for (Drawable each : menuItem.getCompoundDrawables()) {
                if (each != null && each.getIntrinsicWidth() > 0) {
                    return each.getIntrinsicWidth();
                }
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not read the icon size: " + ex);
        }
        return 0;
    }

    @Nullable
    private static Drawable marked(Context context, Mirrored.Source source, int colour,
            int side) {
        try {
            int which = context.getResources().getIdentifier(
                    source.mark, "drawable", context.getPackageName());
            if (which == 0) {
                return null;
            }
            Drawable mark = context.getDrawable(which);
            if (mark == null) {
                return null;
            }
            mark = mark.mutate();
            // The marks are one flat shape each, so they would be drawn black on black in the
            // dark theme. Taken from the words beside them, which Sync colours from the theme.
            mark.setColorFilter(new PorterDuffColorFilter(colour, PorterDuff.Mode.SRC_IN));
            return side > 0 ? atTheSameSize(context, mark, side) : mark;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: no mark for " + source.named + ": " + ex);
            return null;
        }
    }

    /**
     * @return The mark drawn into a square of exactly that side.
     *
     *         <p>Rasterised rather than scaled by the view: a view asked to fit a drawing inside
     *         itself scales it against the room it happens to have, which is the cell rather
     *         than the figure wanted, and the result is a mark that is the right shape and the
     *         wrong weight beside its neighbours.
     */
    private static Drawable atTheSameSize(Context context, Drawable mark, int side) {
        try {
            Bitmap drawn = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888);
            mark.setBounds(0, 0, side, side);
            mark.draw(new Canvas(drawn));
            return new BitmapDrawable(context.getResources(), drawn);
        } catch (Throwable ex) {
            Logger.printDebug(() -> "mirrored: could not size the mark: " + ex);
            return mark;
        }
    }

    /** Opens the post where it really lives, in whatever the device opens that service with. */
    private static void outwards(Context context, String ours, @Nullable String handle) {
        try {
            String address = Mirrored.onTheService(ours, handle);
            Logger.printInfo(() -> "mirrored: opening " + address);
            if (address == null) {
                return;
            }
            Intent going = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
            going.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                context.startActivity(going);
            } catch (android.content.ActivityNotFoundException nothing) {
                // A device with neither the service's app nor a browser. Saying so is far
                // better than a tap that does nothing, which reads as a broken button.
                gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said("Nothing on this device can open " + address));
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not open it there: " + ex);
        }
    }

    // endregion

    /**
     * @return The id of the mirrored thread this bar belongs to, or null where it is Reddit's.
     *
     *         <p>Read off what the screen was started with, because the post does not exist
     *         yet: the thread arrives before its post does. Measured — the screen is started
     *         with `SUB` and `POST_ID` rather than with an address — so every string it was
     *         handed is looked at rather than one key by name, the key being Sync's own.
     */
    @Nullable
    private static String idOfOurThread(View bar) {
        try {
            Activity where = activityOf(bar);
            if (where == null || where.getIntent() == null) {
                return null;
            }
            Intent started = where.getIntent();
            String said = ourIdIn(started.getDataString());
            if (said != null) {
                return said;
            }
            Bundle extras = started.getExtras();
            if (extras == null) {
                return null;
            }
            for (String key : extras.keySet()) {
                Object held = extras.get(key);
                if (held instanceof String) {
                    said = ourIdIn((String) held);
                    if (said != null) {
                        return said;
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "mirrored: could not read what the screen shows: " + ex);
        }
        return null;
    }

    /** @return The id of ours inside this, whether it is one on its own or inside a link. */
    @Nullable
    private static String ourIdIn(@Nullable String said) {
        if (said == null || said.isEmpty()) {
            return null;
        }
        if (Mirrored.is(said)) {
            return said;
        }
        return Mirrored.idInThread(said);
    }

    @Nullable
    private static Activity activityOf(View view) {
        Context context = view.getContext();
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    @Nullable
    private static TextView text(View bar, String named) {
        View found = within(bar, named);
        return found instanceof TextView ? (TextView) found : null;
    }

    /** @return The view this one holds under that name, by the name rather than a number. */
    @Nullable
    // region The pictures already fetched

    /** How many accounts' pictures are worth keeping. A screen shows one or two. */
    private static final int PICTURES_KEPT = 16;

    private static final Map<String, Bitmap> kept =
            new LinkedHashMap<String, Bitmap>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
                    return size() > PICTURES_KEPT;
                }
            };

    private static synchronized Bitmap keptFor(String address) {
        Bitmap held = kept.get(address);
        return held == null || held.isRecycled() ? null : held;
    }

    private static synchronized void keep(String address, Bitmap drawn) {
        kept.put(address, drawn);
    }

    /** Draws it in, round, as the app draws every other one, on the drawing thread. */
    private static void drawInto(ImageView picture, Bitmap drawn) {
        picture.post(() -> {
            try {
                picture.setImageDrawable(new BitmapDrawable(
                        picture.getResources(), round(drawn)));
                picture.setVisibility(View.VISIBLE);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "mirrored: could not draw the picture: " + ex);
            }
        });
    }

    // endregion

    static View within(View root, String named) {
        int which = root.getResources().getIdentifier(
                named, "id", root.getContext().getPackageName());
        return which == 0 ? null : root.findViewById(which);
    }
}
