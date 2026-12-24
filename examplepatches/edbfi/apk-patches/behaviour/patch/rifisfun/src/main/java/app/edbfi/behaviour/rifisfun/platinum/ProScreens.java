// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.platinum;

import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * What rif's settings and theme screens hide once Enable golden platinum is on: settings of features whose servers are
 * gone, and the way to buy the paid app. Code can still look a hidden preference up by its key.
 */
public final class ProScreens {
    private ProScreens() {}

    private static final String GENERAL = "general_preferences";
    private static final String ABOUT = "about_preferences";
    private static final String HISTORY = "history_preferences";
    private static final String NOTIFICATIONS = "notification_preferences";
    /** The settings screens {@link #edit} changes, by their names in res/xml. */
    public static final List<String> SCREENS = Collections.unmodifiableList(Arrays.asList(GENERAL, ABOUT, HISTORY, NOTIFICATIONS));

    /** The namespace of {@link #HIDDEN}, which a screen must declare as {@code app} before its edit runs. */
    public static final String APP_NAMESPACE = "http://schemas.android.com/apk/res-auto";
    private static final String HIDDEN = "app:isPreferenceVisible";

    /**
     * The theme screen's list of downloadable themes, by the IDs of its views in res/layout/theme_activity, and the one
     * item of res/menu/themeshop, which refreshes it. They come from redditthemes.com, which has no address: the list
     * says "Refreshing theme list…" for good.
     */
    public static final List<String> SHOP_VIEWS =
            Collections.unmodifiableList(Arrays.asList("downloadable_themes_heading", "theme_count", "grid_for_sale"));
    public static final String SHOP_REFRESH = "menu_refresh";

    public static final String ADS = "ADS_ENABLED";
    public static final String SYNCCIT = "SYNCCIT_ENABLED";
    public static final String NEW_POSTS = "ENABLE_NEW_POST_NOTIFICATIONS";

    private static final String KEY = "android:key";
    private static final String DEPENDENCY = "android:dependency";
    private static final String VISIBILITY = "android:visibility";
    private static final String ROW = "Preference";
    private static final String SWITCH = "com.andrewshu.android.reddit.settings.CheckIfEnabledCheckBoxPreference";

    /** Checks one of the {@link #SCREENS}, given by its name and root, and returns the edit that changes it. */
    public static Runnable edit(String screen, XmlNode root) {
        if (screen.equals(GENERAL)) {
            XmlNode moderator = only(root, "MODERATOR_ENABLED", SWITCH);
            check(ADS.equals(moderator.get(DEPENDENCY)), "MODERATOR_ENABLED depends on " + moderator.get(DEPENDENCY) + ", not " + ADS);
            return () -> moderator.removeAttribute(DEPENDENCY);
        }
        List<XmlNode> rows = hiddenRows(screen, root);
        return () -> {
            for (XmlNode row : rows) row.setBoolean(HIDDEN, false);
        };
    }

    /** Checks the {@link #SHOP_VIEWS} and {@link #SHOP_REFRESH}, and returns the edit that hides them. */
    public static Runnable hideShop(List<XmlNode> views, XmlNode refresh) {
        for (XmlNode view : views) check(view.get(VISIBILITY) == null, "The theme list already sets its visibility");
        return () -> {
            for (XmlNode view : views) view.set(VISIBILITY, "gone");
            refresh.setBoolean("android:visible", false);
        };
    }

    private static List<XmlNode> hiddenRows(String screen, XmlNode root) {
        switch (screen) {
            case ABOUT:
                // Opens the paid app's Play Store page.
                return Collections.singletonList(only(root, "UPGRADE", ROW));
            case HISTORY:
                return Arrays.asList(only(root, SYNCCIT, SWITCH), only(root, "SYNCCIT_PREFS", ROW));
            case NOTIFICATIONS:
                XmlNode newPosts = only(root, NEW_POSTS, SWITCH);
                XmlNode manage = only(root, "MANAGE_NEW_POST_NOTIFICATIONS", ROW);
                XmlNode category = newPosts.parent();
                check(category != null && category.tag().equals("PreferenceCategory") && category.children().size() == 2
                        && keys(category).containsAll(Arrays.asList(newPosts.get(KEY), manage.get(KEY))),
                        "New post notifications have no category of their own, for their switch and subscriptions");
                // Settings Search lists preferences, not categories: hiding the category doesn't keep its rows out.
                return Arrays.asList(category, newPosts, manage);
            default:
                throw new IllegalArgumentException(screen);
        }
    }

    private static List<String> keys(XmlNode parent) {
        List<String> keys = new ArrayList<>();
        for (XmlNode child : parent.children()) keys.add(child.get(KEY));
        return keys;
    }

    /** The one preference with this key, which must have this tag. */
    private static XmlNode only(XmlNode root, String key, String tag) {
        List<XmlNode> found = new ArrayList<>();
        for (XmlNode node : root.all()) {
            if (key.equals(node.get(KEY))) found.add(node);
        }
        check(found.size() == 1, "Expected one preference " + key + ", found " + found.size());
        check(found.get(0).tag().equals(tag), "Expected " + tag + " for preference " + key + ", found " + found.get(0).tag());
        return found.get(0);
    }

    private static void check(boolean expected, String problem) {
        if (!expected) throw new IllegalStateException(problem);
    }
}
