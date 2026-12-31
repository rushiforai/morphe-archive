package io.github.sabopura.violatv.chat;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature chat.message_menu, the chat features' shared hooks. Each time Twitch binds a live chat row it is told
 * which message the row shows (through chat.mentions' hook of the row's bind), and keeps that as [Seen] by the row's
 * view, which nothing else holds, and tells the features that draw on rows (chat.translate, chat.user_notes). When
 * the viewer long-presses a message, Twitch opens its menu (Reply, Copy) as a popup under the row: the rows of the
 * features that are in and on (chat.translate, chat.search, chat.user_notes) are added under
 * Twitch's, in Twitch's own row of an action sheet with Twitch's icons, and the popup is sized again to hold them, no
 * wider than the screen. Each row is its feature's: an error making it or of its tap stops that feature alone.
 * Twitch makes the menu again each time it binds the row; a menu shown once with ViolaTV's rows and then again with
 * the features off has them taken away, and its size given back.
 *
 * <p>A message a moderator deleted, while Twitch shows "<message deleted>" in its place (chat.deleted_messages off),
 * is told to the features as hidden: it is not translated, and it leaves the search.
 */
public final class MessageMenu {
    private static final int FEATURE = Features.CHAT_MESSAGE_MENU;
    /** Marks the rows ViolaTV added to a menu. */
    static final String MARK = "violatv.message_menu";
    /** Room Twitch adds under its menu's measured height. */
    static final int ROOM = 20;
    static final int MAX_USER_ID_DIGITS = 20;

    /** What a live message says and who sent it, as ViolaTV keeps it: strings only, no object of Twitch's. */
    static final class Seen {
        final String id;
        /** The sender's numeric Twitch ID, separate from the message ID. */
        String userId;
        final String login;
        final String name;
        /** The whole text, as it reads ("" for none), and the words alone, which are translated. */
        final String text;
        final String words;
        final String room;
        /** When it was sent (its "tmi-sent-ts"), 0 when unknown. */
        final long sent;
        /** Whether a moderator deleted it and Twitch shows "<message deleted>" in its place. */
        boolean hidden;
        /** The sender's Twitch colour (0xFFRRGGBB from the "color" tag), or 0 when absent. */
        int color;

        Seen(String id, String login, String name, String text, String words, String room, long sent) {
            this.id = id;
            this.login = login;
            this.name = name;
            this.text = text;
            this.words = words;
            this.room = room;
            this.sent = sent;
        }
    }

    /** One row [feature] adds to the menu: its text, Twitch's icon, and what a tap does (the menu closes first). */
    static final class Row {
        final int feature;
        final String text;
        final int icon;
        final Runnable tap;

        Row(int feature, String text, int icon, Runnable tap) {
            this.feature = feature;
            this.text = text;
            this.icon = icon;
            this.tap = tap;
        }
    }

    /** A feature's making of its rows for a message. */
    interface Rows {
        List<Row> of(Seen seen, Context context);
    }

    /** The message each row on screen shows, by the row's view. */
    static final Map<View, Seen> ROWS = new WeakHashMap<>();
    /**
     * The settling of the menu shown last with the features' rows, by the menu's view; held weakly, as the menu holds
     * it (it holds the popup, and so the menu).
     */
    static final Map<View, WeakReference<Settler>> SETTLING = new WeakHashMap<>();
    /** Each menu's own size, as Twitch made it, by the menu's view. */
    static final Map<View, int[]> SIZES = new WeakHashMap<>();
    static Patched patched;

    private MessageMenu() {
    }

    /**
     * Shared hook (chat.mentions' hook of the regular row's bind, after Twitch's bind): notes the message the row now
     * shows, and tells chat.translate and chat.user_notes.
     */
    public static void bound(Object holder, Object item) {
        try {
            if (!applied(FEATURE) || Guard.failed(FEATURE)) return;
            View row = itemView(holder);
            Object message = message(item);
            if (row == null) return;
            Seen seen = message == null ? null : seen(message);
            if (seen != null) seen.hidden = deletedOf(item) && !deletedShown();
            if (seen == null) ROWS.remove(row);
            else ROWS.put(row, seen);
            if (seen != null && seen.hidden && applied(Features.CHAT_SEARCH)) ChatSearch.deleted(seen);
            if (applied(Features.CHAT_SEARCH)) ChatSearch.bound(row, seen);
            if (applied(Features.CHAT_TRANSLATE)) Translate.bound(row, seen);
            if (applied(Features.CHAT_USER_NOTES)) UserNotes.bound(row, seen);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * Hook (ReplaceCalls of the PopupWindow.showAsDropDown that opens Twitch's menu of a long-pressed message): adds
     * the features' rows, then shows it, once. An error of the showing goes on to Twitch as it would without
     * ViolaTV; one of a feature's rows stops that feature, one of the menu's sizing the shared hooks.
     */
    public static void show(PopupWindow popup, View anchor, int x, int y, int gravity) {
        int shown = y;
        boolean filled = false;
        try {
            // Stopped, a menu that had rows is given back as Twitch made it.
            if (fill(popup, Guard.failed(FEATURE) ? null : ROWS.get(anchor))) {
                shown = y + lift(anchor, popup.getHeight());
                filled = true;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        popup.showAsDropDown(anchor, x, shown, gravity);
        try {
            settling(popup, anchor, x, y, filled);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /**
     * While the menu with the features' rows ([filled]) shows, settles it once laid out and again each time it is laid
     * out anew (see [Settler]). A menu shown again, or without the rows, stops the last menu's settling.
     */
    static void settling(PopupWindow popup, View anchor, int x, int y, boolean filled) {
        View menu = popup.getContentView();
        WeakReference<Settler> last = SETTLING.get(menu);
        if (last != null && last.get() != null) last.get().stop();
        SETTLING.remove(menu);
        if (!filled) return;
        Settler settler = new Settler(popup, anchor, x, y);
        SETTLING.put(menu, new WeakReference<>(settler));
        settler.start();
    }

    /**
     * Settles a menu with the features' rows while it shows: Twitch's rows grow after the menu shows (from 115 to 127
     * pixels a row on the gates' emulator), which squeezed the last row of a menu settled once (Q8-12). Each layout of
     * the menu asks for a settling on the main thread's next turn, never in the layout itself (measuring the rows there
     * changed their sizes in the middle of it). A size asked for is not asked again: a window too small for the menu
     * gives it less, and asking again would lay it out again and again. Once the menu leaves the screen (dismissed) the
     * settler lets go of the menu, and the menu of it and its row.
     */
    static final class Settler implements View.OnLayoutChangeListener, View.OnAttachStateChangeListener, Runnable {
        private final PopupWindow popup;
        private final View menu;
        private final View anchor;
        private final int x, y;
        private boolean posted;
        private int askedWidth = -1, askedHeight = -1;

        Settler(PopupWindow popup, View anchor, int x, int y) {
            this.popup = popup;
            this.menu = popup.getContentView();
            this.anchor = anchor;
            this.x = x;
            this.y = y;
        }

        void start() {
            menu.addOnLayoutChangeListener(this);
            menu.addOnAttachStateChangeListener(this);
            post();
        }

        void stop() {
            menu.removeOnLayoutChangeListener(this);
            menu.removeOnAttachStateChangeListener(this);
            WeakReference<Settler> held = SETTLING.get(menu);
            if (held != null && held.get() == this) SETTLING.remove(menu);
        }

        private void post() {
            if (posted) return;
            posted = true;
            menu.post(this);
        }

        @Override
        public void onLayoutChange(View laid, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
            try {
                post();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        @Override
        public void onViewAttachedToWindow(View view) {
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                stop();
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }

        /** The settling, on the main thread's next turn after a layout. */
        @Override
        public void run() {
            posted = false;
            try {
                if (!popup.isShowing()) {
                    stop();
                    return;
                }
                int[] wanted = wanted(popup);
                if (wanted == null || (wanted[0] == askedWidth && wanted[1] == askedHeight)) return;
                askedWidth = wanted[0];
                askedHeight = wanted[1];
                popup.update(anchor, x, y + lift(anchor, wanted[1]), wanted[0], wanted[1]);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        }
    }

    /**
     * The size a shown menu wants, {width, height}, or null when it has it: as tall as its rows really are and as wide
     * as its longest row (within the screen). Twitch's row lays its text out taller than it measures before it is
     * shown, a few pixels a row, which Twitch's own room covers for its two rows but not for more. The rows are measured
     * again, each at its full height: in a menu too short, the last row is laid out squeezed into what is left, so its
     * bottom is the menu's and the menu seemed tall enough ("Add a note" was cut by a quarter, Q8-12). A row Twitch
     * left out (gone) takes no room. A menu only widened keeps its height, and is placed for it.
     */
    static int[] wanted(PopupWindow popup) {
        if (!(popup.getContentView() instanceof ViewGroup)) return null;
        ViewGroup menu = (ViewGroup) popup.getContentView();
        int sides = menu.getPaddingLeft() + menu.getPaddingRight();
        int screen = menu.getContext().getResources().getDisplayMetrics().widthPixels;
        int width = popup.getWidth();
        int rows = 0;
        View lastShown = null;
        for (int i = 0; i < menu.getChildCount(); i++) {
            View row = menu.getChildAt(i);
            if (row.getVisibility() == View.GONE) continue;
            lastShown = row;
            row.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            width = Math.max(width, Math.min(row.getMeasuredWidth() + sides, screen));
        }
        if (lastShown == null) return null;
        for (int i = 0; i < menu.getChildCount(); i++) {
            View row = menu.getChildAt(i);
            if (row.getVisibility() == View.GONE) continue;
            row.measure(View.MeasureSpec.makeMeasureSpec(Math.max(0, width - sides), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            rows += row.getMeasuredHeight();
        }
        int laid = lastShown.getBottom() + menu.getPaddingBottom();
        int needed = Math.max(laid, menu.getPaddingTop() + rows + menu.getPaddingBottom()) + ROOM;
        if (needed <= popup.getHeight() && width <= popup.getWidth()) return null;
        return new int[] {width, Math.max(needed, popup.getHeight())};
    }

    /**
     * How far up a menu [height] pixels tall goes so that it shows whole: 0 when it fits under [anchor] on the screen;
     * over the row when there is more room above it. Twitch's menu, two rows, fits under any row; with more rows a menu
     * under a row near the bottom would be cut.
     */
    static int lift(View anchor, int height) {
        android.graphics.Rect frame = new android.graphics.Rect();
        anchor.getWindowVisibleDisplayFrame(frame);
        int[] at = new int[2];
        anchor.getLocationOnScreen(at);
        int below = frame.bottom - (at[1] + anchor.getHeight());
        int above = at[1] - frame.top;
        return height <= below || above <= below ? 0 : -(anchor.getHeight() + Math.min(height, above));
    }

    /** Puts the rows of the features that are on for [seen] (null: none) in [popup]'s menu, and sizes it; whether it has any. */
    static boolean fill(PopupWindow popup, Seen seen) {
        if (!(popup.getContentView() instanceof ViewGroup)) return false;
        ViewGroup menu = (ViewGroup) popup.getContentView();
        Context context = menu.getContext();
        int[] size = SIZES.get(menu);
        if (size == null) {
            size = new int[] {popup.getWidth(), popup.getHeight()};
            SIZES.put(menu, size);
        }
        for (int i = menu.getChildCount() - 1; i >= 0; i--) {
            if (MARK.equals(menu.getChildAt(i).getTag())) menu.removeViewAt(i);
        }
        List<Row> rows = new ArrayList<>();
        if (seen != null) {
            rows.addAll(rowsOf(Features.CHAT_TRANSLATE, (message, in) -> Translate.rows(message), seen, context));
            rows.addAll(rowsOf(Features.CHAT_SEARCH, ChatSearch::rows, seen, context));
            rows.addAll(rowsOf(Features.CHAT_USER_NOTES, UserNotes::rows, seen, context));
        }
        int added = 0;
        for (Row row : rows) {
            if (add(popup, menu, context, row)) added++;
        }
        if (added == 0) {
            popup.setWidth(size[0]);
            popup.setHeight(size[1]);
            return false;
        }
        // Measured at the width it shows at: measured without one, Twitch's rows come out lower than they are. A row's
        // text may be long (a name): the menu is never wider than the screen, where Twitch's row ends the text in "…".
        menu.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int width = Math.max(size[0], Math.min(menu.getMeasuredWidth(), context.getResources().getDisplayMetrics().widthPixels));
        menu.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        popup.setWidth(width);
        popup.setHeight(menu.getMeasuredHeight() + ROOM);
        return true;
    }

    /** [feature]'s rows for [seen], while it is in and has not failed; an error of their making stops [feature] alone. */
    static List<Row> rowsOf(int feature, Rows rows, Seen seen, Context context) {
        if (!applied(feature) || Guard.failed(feature)) return new ArrayList<>();
        try {
            return rows.of(seen, context);
        } catch (Throwable error) {
            Guard.failed(feature, error);
            return new ArrayList<>();
        }
    }

    /** Adds [row] to [menu] as Twitch's row of an action sheet; whether it went in. An error stops the row's feature alone. */
    static boolean add(PopupWindow popup, ViewGroup menu, Context context, Row row) {
        if (Guard.failed(row.feature)) return false;
        try {
            View view = (View) tableRow(context);
            rowText(view, row.text);
            Drawable icon = context.getDrawable(row.icon);
            if (icon != null) rowIcon(view, icon);
            wrapRow(view);
            view.setTag(MARK);
            view.setOnClickListener(tapped -> {
                try {
                    popup.dismiss();
                    row.tap.run();
                } catch (Throwable error) {
                    Guard.failed(row.feature, error);
                }
            });
            menu.addView(view, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return true;
        } catch (Throwable error) {
            Guard.failed(row.feature, error);
            return false;
        }
    }

    /** Whether chat.deleted_messages shows a deleted message's text (struck through) in place of "<message deleted>". */
    static boolean deletedShown() {
        int deleted = Features.CHAT_DELETED_MESSAGES;
        return applied(deleted) && Settings.working(deleted) && !Guard.failed(deleted);
    }

    /** What [message] says and who sent it. */
    static Seen seen(Object message) {
        Map<?, ?> tags = tagsOf(message);
        Object sender = senderOf(message);
        String login = sender == null ? null : usernameOf(sender);
        String name = sender == null ? null : displayNameOf(sender);
        if (name == null || name.isEmpty()) name = login == null ? "" : login;
        List<?> tokens = tokensOf(message);
        long sent = 0;
        Object at = tags == null ? null : tags.get("tmi-sent-ts");
        if (at != null) {
            try {
                sent = Long.parseLong(String.valueOf(at));
            } catch (NumberFormatException notATime) {
                sent = 0;
            }
        }
        Object room = tags == null ? null : tags.get("room-id");
        Seen seen = new Seen(idOf(message), login == null ? "" : login, name, ChatText.of(tokens), ChatText.words(tokens),
                room == null ? null : String.valueOf(room), sent);
        seen.userId = userId(tags == null ? null : tags.get("user-id"));
        seen.color = colorOf(tags == null ? null : tags.get("color"));
        return seen;
    }

    static String userId(Object raw) {
        if (!(raw instanceof String)) return null;
        String id = (String) raw;
        if (id.isEmpty() || id.length() > MAX_USER_ID_DIGITS || id.charAt(0) == '0') return null;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if (c < '0' || c > '9') return null;
        }
        return id;
    }

    /** Lets ViolaTV's action-sheet rows measure their real text width and wrap up to two lines on narrow screens. */
    static void wrapRow(View row) {
        if (!(row instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) row;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof TextView) {
                ViewGroup.LayoutParams lp = child.getLayoutParams();
                if (lp != null && lp.width == ViewGroup.LayoutParams.MATCH_PARENT) {
                    lp.width = ViewGroup.LayoutParams.WRAP_CONTENT;
                    child.setLayoutParams(lp);
                }
                ((TextView) child).setSingleLine(false);
                ((TextView) child).setMaxLines(2);
            }
        }
    }

    /** A "#RRGGBB" tag as 0xFFRRGGBB, or 0 when absent or malformed. */
    static int colorOf(Object raw) {
        if (raw == null) return 0;
        String text = String.valueOf(raw).trim();
        if (text.length() != 7 || text.charAt(0) != '#') return 0;
        try {
            return 0xFF000000 | Integer.parseInt(text.substring(1), 16);
        } catch (NumberFormatException bad) {
            return 0;
        }
    }

    /** The live message behind a row item, or null for a row of another kind. */
    static Object message(Object item) {
        try {
            return messageOf(makerOf(item));
        } catch (ClassCastException notALiveMessage) {
            return null;
        }
    }

    /** Whether the patches put [feature] in this app. */
    static boolean applied(int feature) {
        Patched known = patched;
        if (known == null) patched = known = Patched.read();
        return known.applied(feature);
    }

    /** A bridge: the patch fills this with a read of a row holder's view. */
    static View itemView(Object holder) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a row item's maker of its text (a lambda over the live message). */
    static Object makerOf(Object item) {
        return null;
    }

    /** A bridge: the patch fills this with a read of that lambda's live message (a cast that fails for other lambdas). */
    static Object messageOf(Object maker) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a row item's "hasBeenDeleted". */
    static boolean deletedOf(Object item) {
        return false;
    }

    /** A bridge: the patch fills this with a read of a live message's ID. */
    static String idOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's tags. */
    static Map<?, ?> tagsOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's sender. */
    static Object senderOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a live message's tokens. */
    static List<?> tokensOf(Object message) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's user name. */
    static String usernameOf(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a read of a sender's display name. */
    static String displayNameOf(Object sender) {
        return null;
    }

    /** A bridge: the patch fills this with a new row of Twitch's action sheet (ActionSheetTableRow). */
    static Object tableRow(Context context) {
        return null;
    }

    /** A bridge: the patch fills this with the row's setting of its text. */
    static void rowText(Object row, String text) {
    }

    /** A bridge: the patch fills this with the row's setting of its icon. */
    static void rowIcon(Object row, Drawable icon) {
    }
}
