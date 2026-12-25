// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.platinum;

import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * What rif's settings and theme screens lose once Enable golden platinum is on: settings of features whose servers are
 * gone, and the way to buy the paid app. rif crashes looking up a row that is gone, so the patches skip its lookups.
 */
public final class ProScreens {
    private ProScreens() {}

    private static final String GENERAL = "general_preferences";
    private static final String ABOUT = "about_preferences";
    private static final String HISTORY = "history_preferences";
    private static final String NOTIFICATIONS = "notification_preferences";
    /** The settings screens {@link #edit} changes, by their names in res/xml. */
    public static final List<String> SCREENS = Collections.unmodifiableList(Arrays.asList(GENERAL, ABOUT, HISTORY, NOTIFICATIONS));

    /**
     * The theme screen's list of downloadable themes, by the IDs of its views in res/layout/theme_activity, and the one
     * item of res/menu/themeshop, which refreshes it. They come from redditthemes.com, which has no address: the list
     * says "Refreshing theme list…" for good.
     */
    public static final List<String> SHOP_VIEWS =
            Collections.unmodifiableList(Arrays.asList("downloadable_themes_heading", "theme_count", "grid_for_sale"));
    public static final String SHOP_REFRESH = "menu_refresh";

    private static final String ADS = "ADS_ENABLED";
    private static final String SYNCCIT = "SYNCCIT_ENABLED";
    private static final String NEW_POSTS = "ENABLE_NEW_POST_NOTIFICATIONS";

    private static final String KEY = "android:key";
    private static final String DEPENDENCY = "android:dependency";
    private static final String VISIBILITY = "android:visibility";
    private static final String ROW = "Preference";
    private static final String SWITCH = "com.andrewshu.android.reddit.settings.CheckIfEnabledCheckBoxPreference";

    /** Changes one of the {@link #SCREENS}, given by its name and root. */
    public static void edit(String screen, XmlNode root) {
        if (screen.equals(GENERAL)) {
            XmlNode moderator = only(root, "MODERATOR_ENABLED", SWITCH);
            check(ADS.equals(moderator.get(DEPENDENCY)), "MODERATOR_ENABLED depends on " + moderator.get(DEPENDENCY) + ", not " + ADS);
            moderator.removeAttribute(DEPENDENCY);
        } else {
            for (XmlNode row : retiredRows(screen, root)) row.remove();
        }
    }

    /** Hides one of the {@link #SHOP_VIEWS}. */
    public static void hideShopView(XmlNode view) {
        check(view.get(VISIBILITY) == null, "The theme list already sets its visibility");
        view.set(VISIBILITY, "gone");
    }

    /** Hides {@link #SHOP_REFRESH}. */
    public static void hideShopRefresh(XmlNode item) {
        item.setBoolean("android:visible", false);
    }

    private static List<XmlNode> retiredRows(String screen, XmlNode root) {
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
                return Collections.singletonList(category);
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
        return root.only(KEY, key, tag);
    }

    private static void check(boolean expected, String problem) {
        if (!expected) throw new IllegalStateException(problem);
    }
}
