package app.southstar21.extension.youtube.bar;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.southstar21.extension.youtube.Colors;
import app.southstar21.extension.youtube.Res;

/**
 * YouTube's bottom bar, read from its views. {@code bottom_bar_container} (which YouTube slides
 * away and hides) holds {@code pivot_bar}, a sideways scroller around one row with a view per tab.
 * The bar finds the tab under a finger itself and performs a click on its view, so clicking the
 * view is all a tap is. The tabs are made again when the server sends them; {@link #changed} runs before
 * every frame, so it only compares what it knows, and searches a tab's views once the row was laid out anew.
 */
final class YouTubeBar {
    private final int iconId;
    private final int avatarId;
    private final int labelId;
    private final int dotId;
    private final int countId;

    final ViewGroup container;
    final ViewGroup bar;

    /** The tabs that show, in the order of the row. The same list all along. */
    private final List<Tab> tabs = new ArrayList<>();
    /** Every tab of the row, hidden ones too. */
    private final List<Tab> all = new ArrayList<>();
    private ViewGroup row;
    /** The row was laid out since the tabs' views were searched: there may be others in them. */
    private boolean laidOut;
    private final View.OnLayoutChangeListener rowLaidOut =
            (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> laidOut = true;

    /** One tab, as it was when last looked at. */
    static final class Tab {
        /** Its place in the row, hidden ones counted. */
        final int index;
        final String id;
        final View view;
        /** The icon or the account picture. Null for a tab whose layout has neither. */
        ImageView icon;
        boolean avatar;
        /** Null for the tabs without a label (Create, or all of them on some accounts). */
        TextView label;
        boolean dot;
        /** The number on the tab, or null. */
        CharSequence count;

        private boolean visible;
        private CharSequence text;
        private CharSequence description;
        private View iconView, avatarView, dotView, countView;

        Tab(int index, View view) {
            this.index = index;
            this.id = String.valueOf(index);
            this.view = view;
        }

        boolean selected() {
            return view.isSelected();
        }

        /** What it's called: its label, or what TalkBack says for it. */
        CharSequence name() {
            if (text != null && text.length() > 0) return text;
            return description != null ? description : "";
        }

        /** What TalkBack says for it, with what's new in it. */
        CharSequence spoken() {
            return description != null && description.length() > 0 ? description : name();
        }

        /** Whether anything that shows is different from last time, but for which tab is open and what its icon draws. */
        boolean look() {
            boolean isVisible = view.getVisibility() == View.VISIBLE;
            boolean isAvatar = shown(avatarView) && avatarView instanceof ImageView;
            ImageView theIcon = isAvatar ? (ImageView) avatarView
                    : shown(iconView) && iconView instanceof ImageView ? (ImageView) iconView : null;
            boolean hasDot = shown(dotView);
            CharSequence number = shown(countView) && countView instanceof TextView ? ((TextView) countView).getText() : null;
            CharSequence words = label != null ? label.getText() : null;
            CharSequence says = view.getContentDescription();
            if (isVisible == visible && isAvatar == avatar && theIcon == icon && hasDot == dot
                    && same(number, count) && same(words, text) && same(says, description)) return false;
            visible = isVisible;
            avatar = isAvatar;
            icon = theIcon;
            dot = hasDot;
            count = number;
            text = words;
            description = says;
            return true;
        }

        private static boolean shown(View view) {
            return view != null && view.getVisibility() == View.VISIBLE;
        }

        private static boolean same(CharSequence a, CharSequence b) {
            return a == b || a != null && a.equals(b);
        }
    }

    private YouTubeBar(Activity activity, ViewGroup container, ViewGroup bar) {
        this.container = container;
        this.bar = bar;
        iconId = Res.id(activity, "image");
        avatarId = Res.id(activity, "pivot_bar_thumbnail");
        labelId = Res.id(activity, "text");
        dotId = Res.id(activity, "new_content_dot");
        countId = Res.id(activity, "new_content_count");
    }

    /** The bar of this screen, or null while it has none. */
    static YouTubeBar of(Activity activity) {
        View container = find(activity, "bottom_bar_container");
        View bar = find(activity, "pivot_bar");
        return container instanceof ViewGroup && bar instanceof ViewGroup && bar.getParent() == container
                ? new YouTubeBar(activity, (ViewGroup) container, (ViewGroup) bar) : null;
    }

    private static View find(Activity activity, String name) {
        int id = Res.id(activity, name);
        return id == 0 ? null : activity.findViewById(id);
    }

    /** The tabs that show as of the last {@link #changed}. Morphe Patches hides tabs by taking their view away. */
    List<Tab> tabs() {
        return tabs;
    }

    /** Looks at the tabs again. Whether anything about them is different, but for the open one. */
    boolean changed() {
        View now = bar.getChildCount() > 0 ? bar.getChildAt(0) : null;
        if (now != row) {
            if (row != null) row.removeOnLayoutChangeListener(rowLaidOut);
            row = now instanceof ViewGroup ? (ViewGroup) now : null;
            if (row != null) row.addOnLayoutChangeListener(rowLaidOut);
            laidOut = true;
        }
        boolean changed = false;
        if (sameViews()) {
            if (laidOut) for (int i = 0; i < all.size(); i++) if (search(all.get(i))) changed = true;
        } else {
            changed = true;
            all.clear();
            for (int i = 0; row != null && i < row.getChildCount(); i++) {
                Tab tab = new Tab(i, row.getChildAt(i));
                search(tab);
                all.add(tab);
            }
        }
        laidOut = false;
        for (int i = 0; i < all.size(); i++) if (all.get(i).look()) changed = true;
        if (!changed) return false;
        tabs.clear();
        for (int i = 0; i < all.size(); i++) if (all.get(i).visible) tabs.add(all.get(i));
        return true;
    }

    private boolean sameViews() {
        int n = row == null ? 0 : row.getChildCount();
        if (n != all.size()) return false;
        for (int i = 0; i < n; i++) if (row.getChildAt(i) != all.get(i).view) return false;
        return true;
    }

    /** Finds what {@code tab} is made of. Whether its label is another one: the rest {@link Tab#look} sees. */
    private boolean search(Tab tab) {
        tab.avatarView = find(tab.view, avatarId);
        tab.iconView = find(tab.view, iconId);
        tab.dotView = find(tab.view, dotId);
        tab.countView = find(tab.view, countId);
        // Hidden or not: some of our bars show the names whatever YouTube's does.
        View label = find(tab.view, labelId);
        TextView before = tab.label;
        tab.label = label instanceof TextView ? (TextView) label : null;
        return tab.label != before;
    }

    private static View find(View tab, int id) {
        return id == 0 ? null : tab.findViewById(id);
    }

    /**
     * Whether the bar's content is light, on a dark bar: the dark theme, or the bar Shorts makes
     * dark in the light one. Told by the color YouTube gives the labels, which follows both. Null
     * without a label to tell by.
     */
    static Boolean dark(List<Tab> tabs) {
        for (int i = 0; i < tabs.size(); i++) {
            TextView label = tabs.get(i).label;
            if (label != null) return Colors.light(label.getCurrentTextColor());
        }
        return null;
    }

    /** The number on a badge: 9 for "9+", 0 for none. */
    static int count(CharSequence text) {
        if (text == null) return 0;
        int number = 0;
        for (int i = 0; i < text.length() && number < 1000; i++) {
            int digit = Character.digit(text.charAt(i), 10);
            if (digit >= 0) number = number * 10 + digit;
        }
        return number;
    }
}
