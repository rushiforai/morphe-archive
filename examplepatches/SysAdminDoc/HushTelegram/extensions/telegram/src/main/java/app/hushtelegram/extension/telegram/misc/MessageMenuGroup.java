/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.ui.Dim;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Keeps a message's long-press menu short (#171). With the switch on, the rows HushTelegram adds
 * leave the menu's three lists and one More row takes the place of the first. More opens them as a
 * second page of the same popup, the way Telegram opens who read a message, with Telegram's own
 * Back row and its swipe back. Telegram's own rows never move, and a row that is alone stays where
 * it was, since More would only cost a tap.
 *
 * <p>Telegram builds the menu in one go on the main thread: it fills the lists, makes the popup,
 * then makes a row for each entry. The three hooks here follow that order, so what the first takes
 * out waits in {@link #held} for the other two.
 */
public final class MessageMenuGroup {
    private MessageMenuGroup() {}

    /** The number of the More row, past the ones {@link MessageMenuTools} answers. */
    static final int MORE = 0x48544d18;

    /** The popup flag that gives Telegram's menu its pages. */
    static final int PAGES = 1;

    /** Telegram's height for a Back row, and for the gap under it. */
    private static final int BACK_HEIGHT = 44;
    private static final int GAP_HEIGHT = 8;
    /** The least width Telegram gives a row of this menu. */
    private static final int ROW_WIDTH = 200;

    /** The rows taken out of a menu that is still being built. */
    static final class Held {
        /** The menu's own list of option numbers, which now holds {@link #MORE}. */
        final List<Object> menu;
        final List<Integer> icons = new ArrayList<>();
        final List<CharSequence> items = new ArrayList<>();
        final List<Integer> options = new ArrayList<>();

        Held(List<Object> menu) {
            this.menu = menu;
        }
    }

    /** Main thread only, from the lists being filled to the More row being made. */
    static Held held;

    /** Telegram's side of the page, through the stubs below; tests swap it. */
    interface Host {
        View row(Object chat, Context context, boolean first, boolean last);
        void label(View row, int icon, CharSequence text);
        void height(View row, int dp);
        void arrow(View row);
        View gap(Object chat, Context context);
        int add(Object popup, View page);
        void open(Object popup, int page);
        void close(Object popup);
        boolean ready(Object chat);
        void choose(Object chat, int option);
    }

    static final Host TELEGRAM = new Host() {
        @Override public View row(Object chat, Context context, boolean first, boolean last) {
            return rowView(chat, context, first, last);
        }

        @Override public void label(View row, int icon, CharSequence text) {
            rowLabel(row, icon, text);
        }

        @Override public void height(View row, int dp) {
            rowHeight(row, dp);
        }

        @Override public void arrow(View row) {
            rowArrow(row, arrowIcon());
        }

        @Override public View gap(Object chat, Context context) {
            return gapView(chat, context);
        }

        @Override public int add(Object popup, View page) {
            return pageAdd(popup, page);
        }

        @Override public void open(Object popup, int page) {
            pageOpen(popup, page);
        }

        @Override public void close(Object popup) {
            pageClose(popup);
        }

        @Override public boolean ready(Object chat) {
            return MessageMenu.selected(chat) != null;
        }

        @Override public void choose(Object chat, int option) {
            pick(chat, option);
        }
    };

    static Host host = TELEGRAM;

    /** Whether an option number is one of HushTelegram's: the message menu's own range, or its translation. */
    static boolean ours(Object option) {
        return option instanceof Integer
                && (((Integer) option & 0xffffff00) == 0x48544d00 || (Integer) option == OutsideTranslate.MENU_OPTION);
    }

    /** Injection point: Telegram's builder, and every hook in it, has just filled the menu's lists. */
    public static void group(ArrayList<Object> icons, ArrayList<Object> items, ArrayList<Object> options) {
        held = null;
        try {
            if (MessageMenu.on(Settings.MESSAGE_MENU_GROUP)) held = take(icons, items, options, moreIcon(), L10n.t("More"));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "grouped menu", failure);
        }
    }

    /**
     * Takes HushTelegram's rows out of the lists and puts one More row where the first was. Null,
     * with the lists as they were, when there are fewer than two or the lists aren't in step.
     */
    static Held take(List<Object> icons, List<Object> items, List<Object> options, int icon, String label) {
        if (icons == null || items == null || options == null || icons.size() != items.size() || items.size() != options.size()) return null;
        int first = -1;
        int count = 0;
        for (int i = 0; i < options.size(); i++) {
            if (!ours(options.get(i))) continue;
            if (!(icons.get(i) instanceof Integer) || !(items.get(i) instanceof CharSequence)) return null;
            if (first < 0) first = i;
            count++;
        }
        if (count < 2) return null;
        Held taken = new Held(options);
        for (int i = first; i < options.size(); ) {
            if (!ours(options.get(i))) {
                i++;
                continue;
            }
            taken.icons.add((Integer) icons.remove(i));
            taken.items.add((CharSequence) items.remove(i));
            taken.options.add((Integer) options.remove(i));
        }
        icons.add(first, icon);
        items.add(first, label);
        options.add(first, MORE);
        return taken;
    }

    /** Injection point: the flags Telegram is about to make the popup with. A menu with a More row needs its pages. */
    public static int flags(int flags) {
        Held page = held;
        return page != null && page.menu.contains(MORE) ? flags | PAGES : flags;
    }

    /** Injection point: Telegram has just made the row at an index of the menu, and its click. */
    public static void row(Object chat, Object popup, Object cell, Object options, int index) {
        Held page = held;
        if (page == null) return;
        try {
            if (!Integer.valueOf(MORE).equals(((List<?>) options).get(index))) return;
            held = null;
            View more = (View) cell;
            int at = host.add(popup, page(chat, popup, more.getContext(), page));
            host.arrow(more);
            more.setOnClickListener(view -> {
                try {
                    host.open(popup, at);
                    HookStatus.counted(FamilyNames.MESSAGE_MENU_REPEAT, "More opened");
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "More", failure);
                }
            });
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "grouped menu page", failure);
            // Without its page the row would close the menu and do nothing.
            if (cell instanceof View) ((View) cell).setOnClickListener(view ->
                    MessageMenu.feedback(view.getContext(), L10n.t(view.getContext(), "Couldn't complete that action. Try again.")));
        }
    }

    private static View page(Object chat, Object popup, Context context, Held held) {
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        View back = host.row(chat, context, true, false);
        host.height(back, BACK_HEIGHT);
        host.label(back, backIcon(), L10n.t("Back"));
        back.setOnClickListener(view -> {
            try {
                host.close(popup);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "Back from More", failure);
            }
        });
        page.addView(back, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(host.gap(chat, context), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dim.dp(GAP_HEIGHT)));

        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < held.options.size(); i++) {
            int option = held.options.get(i);
            View row = host.row(chat, context, false, i == held.options.size() - 1);
            row.setMinimumWidth(Dim.dp(ROW_WIDTH));
            host.label(row, held.icons.get(i), held.items.get(i));
            row.setOnClickListener(view -> {
                try {
                    // Telegram's own rows do nothing either once the menu has let go of its message.
                    if (host.ready(chat)) host.choose(chat, option);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.MESSAGE_MENU_REPEAT, "choice under More", failure);
                }
            });
            rows.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        // More rows than fit scroll under Back, which stays put.
        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(rows, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        page.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return page;
    }

    /** Telegram's own menu row, rounded at the top or the bottom of the popup. Replaced when patching. */
    public static View rowView(Object chat, Context context, boolean first, boolean last) { return null; }

    /** The icon and text of such a row. Replaced when patching. */
    public static void rowLabel(View row, int icon, CharSequence text) {}

    /** The height of such a row, in dp. Replaced when patching. */
    public static void rowHeight(View row, int dp) {}

    /** The icon at the far end of such a row. Replaced when patching. */
    public static void rowArrow(View row, int icon) {}

    /** The strip Telegram draws between groups of rows. Replaced when patching. */
    public static View gapView(Object chat, Context context) { return null; }

    /** Adds a page to the popup and answers its number. Replaced when patching. */
    public static int pageAdd(Object popup, View page) { return 0; }

    /** Slides a page of the popup in. Replaced when patching. */
    public static void pageOpen(Object popup, int page) {}

    /** Slides the open page back out. Replaced when patching. */
    public static void pageClose(Object popup) {}

    /** Hands a chosen option to the chat, as Telegram's own rows do. Replaced when patching. */
    public static void pick(Object chat, int option) {}

    /** The icon beside More. Replaced when patching. */
    public static int moreIcon() { return 0; }

    /** Telegram's Back arrow. Replaced when patching. */
    public static int backIcon() { return 0; }

    /** Telegram's arrow for a row that opens a page. Replaced when patching. */
    public static int arrowIcon() { return 0; }
}
