// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.ultra;

import app.edbfi.behaviour.xml.nodes.XmlNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** What the patched settings screens say about Ultra: no cloud backup, and tags and paints that stay on this device. */
public final class UltraScreens {
    private UltraScreens() {}

    private static final String BACKUP = "cat_backup";
    private static final String ULTRA = "cat_ultra";
    private static final String SETTINGS = "cat_root";
    /** The settings screens {@link #edit} changes, by their names in res/xml. */
    public static final List<String> SCREENS = Collections.unmodifiableList(Arrays.asList(BACKUP, ULTRA, SETTINGS));

    /** Keys the screens' code looks up too. */
    public static final List<String> LOCAL_BACKUP = Collections.unmodifiableList(Arrays.asList("backup_dir", "backup_all", "backup_restore"));
    public static final List<String> CLOUD_BACKUP =
            Collections.unmodifiableList(Arrays.asList("ultra_backup_all", "ultra_backup_restore", "ultra_backup_delete"));
    private static final String CLOUD_BACKUP_DIVIDER = "ultra_backup_divider";
    private static final String SUBSCRIBER_SECTION = "ultra_cloud_section";
    public static final String CLOUD_SHORTCUT = "ultra_cloud";
    public static final String MANAGE_CARD = "ultra_manage_preference";
    public static final String WEBSITE_PREVIEWS = "ultra_website_previews";

    private static final String GUEST_SECTION = "ultra_perks";

    private static final String CATEGORY = "PreferenceCategory";
    private static final String PREFERENCES = "com.laurencedawson.reddit_sync.ui.preferences.";
    private static final String ROW = PREFERENCES + "defaults.SyncPreference";
    private static final String HEADER = PREFERENCES + "defaults.CategoryHeaderPreference";
    private static final String INFO = PREFERENCES + "CategoryInfoHeaderPreference";
    private static final String DIVIDER = PREFERENCES + "custom.DividerPreference";
    private static final String ENTRY = PREFERENCES + "custom.RootPreference";
    private static final String SWITCH = PREFERENCES + "defaults.SyncCheckBoxPreference";

    private static final String KEY = "android:key";
    private static final String SUMMARY = "android:summary";
    private static final String DEFAULT = "android:defaultValue";
    private static final String CATEGORY_TITLE = "app:categoryTitle";
    private static final String INFO_TITLE = "app:categoryInfoTitle";

    private static final String TERMS_TITLE = "Terms and conditions";
    private static final List<String> TERMS = Arrays.asList(
            described(HEADER, CATEGORY_TITLE, TERMS_TITLE),
            described(INFO, INFO_TITLE, "Monthly and yearly subscriptions will automatically renew and can be cancelled any time."),
            described(INFO, INFO_TITLE, "Cloud backups are available for the duration of your subscription and will be automatically removed "
                    + "when your subscription expires. Backups can also be manually removed from the backups page of the settings."),
            described(INFO, INFO_TITLE, ""));

    /** Changes one of the {@link #SCREENS}, given by its name and root. */
    public static void edit(String name, XmlNode root) {
        Screen screen = new Screen(name, root);
        switch (name) {
            case BACKUP: editBackup(screen); break;
            case ULTRA: editUltra(screen); break;
            case SETTINGS: editSettings(screen); break;
            default: throw new IllegalArgumentException(name);
        }
    }

    /** Removes the cloud backup section and the divider above it. */
    private static void editBackup(Screen screen) {
        XmlNode category = screen.only(KEY, "ultra_backup", CATEGORY);
        XmlNode divider = screen.only(KEY, CLOUD_BACKUP_DIVIDER, DIVIDER);
        screen.check(isTopLevel(category) && isTopLevel(divider) && divider.children().isEmpty(), "cloud backup layout");
        List<String> rows = new ArrayList<>(Arrays.asList(HEADER, INFO));
        for (String key : CLOUD_BACKUP) {
            screen.only(KEY, key, ROW);
            rows.add(described(ROW, KEY, key));
        }
        screen.check(describe(category.children(), KEY).equals(rows), "preferences in the cloud backup category");
        for (String key : LOCAL_BACKUP) {
            XmlNode parent = screen.only(KEY, key, ROW).parent();
            screen.check(isTopLevel(parent) && parent.tag().equals(CATEGORY) && parent.get(KEY) == null, "place for " + key);
        }
        category.remove();
        divider.remove();
    }

    /**
     * Rewords tags and paints, removes the cloud backup shortcut, its perk and the terms, which are the subscription's and
     * the cloud backup's, and shows website previews off until the user turns them on.
     */
    private static void editUltra(Screen screen) {
        for (String key : Arrays.asList(SUBSCRIBER_SECTION, GUEST_SECTION)) {
            screen.check(isTopLevel(screen.only(KEY, key, CATEGORY)), key + " section");
        }
        XmlNode shortcut = screen.row(CLOUD_SHORTCUT, SUBSCRIBER_SECTION, "Backup and restore settings per-account to the cloud");
        XmlNode perk = screen.row("ultra_disabled_cloud", GUEST_SECTION, "Backup setting to the cloud and share across devices");
        List<XmlNode> paints = Arrays.asList(
                screen.row("ultra_paint", SUBSCRIBER_SECTION, "Highlight users with custom colors and built-in automatic cloud-sync"),
                screen.row("ultra_disabled_paint", GUEST_SECTION, "Tag users with custom colors and automatically sync across devices"));
        List<XmlNode> tags = Arrays.asList(
                screen.row("ultra_tag", SUBSCRIBER_SECTION, "Tag users with custom text and built-in automatic cloud-sync"),
                screen.row("ultra_disabled_tag", GUEST_SECTION, "Tag users with custom tags and automatically sync across devices"));
        XmlNode header = screen.only(CATEGORY_TITLE, "Cloud services", HEADER);
        screen.check(isIn(header, SUBSCRIBER_SECTION), "Cloud services header");
        XmlNode terms = screen.only(CATEGORY_TITLE, TERMS_TITLE, HEADER).parent();
        screen.check(isTopLevel(terms) && terms.tag().equals(CATEGORY) && terms.get(KEY) == null
                && describe(terms.children(), CATEGORY_TITLE, INFO_TITLE).equals(TERMS), "terms");
        XmlNode previews = screen.only(KEY, WEBSITE_PREVIEWS, SWITCH);
        screen.check(previews.get(DEFAULT) != null, "website previews switch without a default");
        previews.setBoolean(DEFAULT, false);
        shortcut.remove();
        perk.remove();
        terms.remove();
        header.set(CATEGORY_TITLE, "On this device");
        for (XmlNode paint : paints) paint.set(SUMMARY, "Highlight users with colors saved on this device");
        for (XmlNode tag : tags) tag.set(SUMMARY, "Add custom tags saved on this device");
    }

    /** Makes the entry for Sync Ultra name what the page holds without cloud backup. */
    private static void editSettings(Screen screen) {
        XmlNode entry = screen.only(SUMMARY, "Website previews, cloud backup, translation & more", ENTRY);
        XmlNode parent = entry.parent();
        screen.check("Sync Ultra".equals(entry.get("android:title")) && entry.children().isEmpty() && isIn(entry, "ultra_wrapper")
                && parent.tag().equals(CATEGORY) && isTopLevel(parent), "Sync Ultra entry");
        entry.set(SUMMARY, "Website previews, translation & more");
    }

    /** Whether the element sits directly under the screen's root. */
    private static boolean isTopLevel(XmlNode node) {
        XmlNode parent = node.parent();
        return parent != null && parent.parent() == null;
    }

    private static boolean isIn(XmlNode node, String section) {
        return node.parent() != null && section.equals(node.parent().get(KEY));
    }

    /** Each element's tag, with those of these attributes it has. */
    private static List<String> describe(List<XmlNode> nodes, String... attributes) {
        List<String> rows = new ArrayList<>();
        for (XmlNode node : nodes) {
            String row = node.tag();
            for (String attribute : attributes) {
                String value = node.get(attribute);
                if (value != null) row = described(row, attribute, value);
            }
            rows.add(row);
        }
        return rows;
    }

    private static String described(String row, String attribute, String value) {
        return row + " " + attribute + "=" + value;
    }

    private static final class Screen {
        private final String name;
        private final XmlNode root;

        Screen(String name, XmlNode root) {
            this.name = name;
            this.root = root;
            check(root.tag().equals("PreferenceScreen"), "root " + root.tag());
        }

        void check(boolean expected, String what) {
            if (!expected) throw new IllegalStateException("Unexpected " + what + " in " + name);
        }

        /** The one element whose attribute has this value, which must have this tag. */
        XmlNode only(String attribute, String value, String tag) {
            try {
                return root.only(attribute, value, tag);
            } catch (IllegalStateException error) {
                throw new IllegalStateException(error.getMessage() + " in " + name, error);
            }
        }

        /** The one row with this key, which must sit in this section and have this summary. */
        XmlNode row(String key, String section, String summary) {
            XmlNode row = only(KEY, key, ROW);
            check(isIn(row, section) && row.children().isEmpty() && summary.equals(row.get(SUMMARY)), key + " row");
            return row;
        }
    }
}
