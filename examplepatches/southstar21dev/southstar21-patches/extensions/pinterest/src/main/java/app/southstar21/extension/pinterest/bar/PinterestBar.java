package app.southstar21.extension.pinterest.bar;

import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import app.southstar21.extension.pinterest.Res;

import java.util.ArrayList;
import java.util.List;

/**
 * Pinterest's own bar (FloatingBottomNavBar), read through its view ids, which keep their names.
 *
 * The bar is a vertical LinearLayout at the bottom of the main activity's coordinator layout, over
 * the page. In it: the row of tabs, the upload progress bar, and, for the full width look, a
 * divider. Pinterest's servers pick one of three looks (full width, a floating pill on tablets,
 * separate round buttons over a scrim), all with the same tabs, so nothing here depends on the look.
 */
public final class PinterestBar {
    /** The tabs Pinterest knows. Which of them there are, and in which order, is up to its servers. */
    public enum Kind {
        HOME("bottom_nav_home_icon", "tab_bar_home_icon", "tab_bar_home_icon_selected", "home"),
        SEARCH("menu_search", "tab_bar_search", "tab_bar_search_selected", "search"),
        /** Opens the create sheet and never becomes the selected tab. */
        CREATE("menu_creation", "ic_plus_create_unselected_nonpds", null, "create"),
        NOTIFICATIONS("menu_notifications", "ic_notifs_minors_nonpds", "ic_notifs_selected_minors_nonpds",
                "notifications"),
        /** The account's picture, or a person when it has none. */
        PROFILE("profile_menu_view", "tab_bar_profile", "tab_bar_profile_selected", "saved");

        final String viewId;
        /** Its drawables, outlined and filled. */
        final String icon, selectedIcon;
        /** The end of its name's string, nav_bar_tab_label_... */
        final String label;

        Kind(String viewId, String icon, String selectedIcon, String label) {
            this.viewId = viewId;
            this.icon = icon;
            this.selectedIcon = selectedIcon;
            this.label = label;
        }

        /** The kind of the tab whose view id is called {@code viewId}, or null. */
        static Kind of(String viewId) {
            for (Kind kind : values()) {
                if (kind.viewId.equals(viewId)) return kind;
            }
            return null;
        }
    }

    /** One tab. Pinterest swaps a tab's view (Search turns into a field on some pages), so don't keep these. */
    public static final class Tab {
        /** Null for a tab this version doesn't know yet. */
        public final Kind kind;
        /** Takes the clicks and long clicks, and holds {@link View#isSelected()}. */
        public final View view;
        /** Its place in the row. */
        private final int index;

        Tab(Kind kind, View view, int index) {
            this.kind = kind;
            this.view = view;
            this.index = index;
        }

        /** What the floating bar knows it by. */
        public String id() {
            return kind != null ? kind.name() : "tab" + index;
        }

        /** Something new behind it. */
        public boolean hasBadge() {
            View badge = Res.find(view, "empty_badge");
            return badge != null && shownInside(badge, view);
        }

        /** Whether {@code icon}, from {@link #icon()}, is the account's picture. */
        public boolean isAvatar(ImageView icon) {
            return icon == Res.find(view, "tab_avatar");
        }

        public boolean selected() {
            return view.isSelected();
        }

        /** The tab's name for its label. */
        public CharSequence label() {
            View label = Res.find(view, "tab_label");
            CharSequence text = label instanceof TextView ? ((TextView) label).getText() : null;
            return TextUtils.isEmpty(text) ? view.getContentDescription() : text;
        }

        /** The icon as Pinterest shows it now, outlined or filled, or the account's picture. Null while Search is a field. */
        public ImageView icon() {
            for (String name : new String[]{"tab_icon", "tab_avatar"}) {
                View icon = Res.find(view, name);
                if (icon instanceof ImageView && shownInside(icon, view)) return (ImageView) icon;
            }
            return null;
        }

        /** Whether {@code child} and everything between it and {@code root} is visible. */
        private static boolean shownInside(View child, View root) {
            for (View v = child; v != root; ) {
                if (v.getVisibility() != View.VISIBLE) return false;
                if (!(v.getParent() instanceof View)) return false;
                v = (View) v.getParent();
            }
            return true;
        }
    }

    public final ViewGroup view;

    public PinterestBar(ViewGroup view) {
        this.view = view;
    }

    /** The row the tabs sit in. Null while the bar has no tabs yet. */
    public ViewGroup row() {
        for (Kind kind : Kind.values()) {
            View tab = Res.find(view, kind.viewId);
            if (tab != null && tab.getParent() instanceof ViewGroup) return (ViewGroup) tab.getParent();
        }
        return null;
    }

    /** The tabs in their order. */
    public List<Tab> tabs() {
        List<Tab> tabs = new ArrayList<>();
        ViewGroup row = row();
        if (row == null) return tabs;
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            // Every tab has a click listener (the bar itself), spacers don't.
            if (child.hasOnClickListeners()) tabs.add(new Tab(kindOf(child), child, i));
        }
        return tabs;
    }

    private static Kind kindOf(View tab) {
        if (tab.getId() == View.NO_ID) return null;
        try {
            return Kind.of(tab.getResources().getResourceEntryName(tab.getId()));
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Pinterest took its bar away at once, as it does over its viewers, by itself or with all it is in. */
    public boolean gone() {
        // Not up to the window's own root: that's hidden while the app is in the background, which isn't the bar's doing.
        for (View v = view; v.getParent() instanceof View; v = (View) v.getParent()) {
            if (v.getVisibility() != View.VISIBLE) return true;
        }
        return view.getVisibility() != View.VISIBLE;
    }

    /**
     * How far Pinterest has slid its bar out of the way, 0 (there) to 1 (gone): the whole of it, or
     * while scrolling only the row of tabs, which fades too.
     */
    public float slid() {
        float hidden = fraction(view.getTranslationY(), view.getHeight());
        ViewGroup row = row();
        if (row != null) {
            hidden = Math.max(hidden, fraction(row.getTranslationY(), row.getHeight()));
            hidden = Math.max(hidden, 1f - row.getAlpha());
        }
        return hidden;
    }

    static float fraction(float moved, int height) {
        return height <= 0 ? 0f : Math.max(0f, Math.min(1f, moved / height));
    }

    /** The strip that shows an upload's progress, on the bar's edge. Null before the bar is filled. */
    public View upload() {
        for (int i = 0; i < view.getChildCount(); i++) {
            if (view.getChildAt(i).getClass().getSimpleName().equals("UploadProgressBarLayout")) return view.getChildAt(i);
        }
        return null;
    }
}
