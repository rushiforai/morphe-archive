/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-29.
 */

package app.morphe.extension.youtube.patches.general;

import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The toolbar buttons that the toolbar button order setting can arrange.
 * <p>
 * The {@link #getId() id} is what the setting stores, so an id never changes once released.
 * The declaration order is the order the toolbar shows these buttons without a custom order.
 */
public enum ToolbarButton {
    CAST("cast", "revanced_toolbar_button_order_cast"),
    MESSAGES("messages", "revanced_toolbar_button_order_messages",
            "MESSAGE_BUBBLE_OVERLAP"),
    CREATE("create", "revanced_toolbar_button_order_create",
            "CREATION_ENTRY", // Phone layout.
            "FAB_CAMERA"), // Tablet layout.
    NOTIFICATIONS("notifications", "revanced_toolbar_button_order_notifications",
            "TAB_ACTIVITY_CAIRO", // New layout.
            "TAB_ACTIVITY"), // Old layout.
    GHOST("ghost", "revanced_toolbar_button_order_ghost"),
    SEARCH("search", "revanced_toolbar_button_order_search",
            "SEARCH",
            "SEARCH_CAIRO", // New layout.
            "SEARCH_BOLD"), // Shorts.
    SETTINGS("settings", "revanced_toolbar_button_order_settings",
            "SETTINGS_CAIRO"),
    DOWNLOADS("downloads", "revanced_toolbar_button_order_downloads",
            "OFFLINE_DOWNLOAD");

    private static final Map<String, ToolbarButton> BY_ID = new HashMap<>();
    private static final Map<String, ToolbarButton> BY_ICON_NAME = new HashMap<>();

    static {
        for (ToolbarButton button : values()) {
            BY_ID.put(button.id, button);
            for (String iconName : button.iconNames) {
                BY_ICON_NAME.put(iconName, button);
            }
        }
    }

    private final String id;
    private final String labelKey;
    private final String[] iconNames;

    ToolbarButton(String id, String labelKey, String... iconNames) {
        this.id = id;
        this.labelKey = labelKey;
        this.iconNames = iconNames;
    }

    /** The stable id that is stored in the setting. */
    public String getId() {
        return id;
    }

    /** The name of the string resource with the label of this button. */
    public String getLabelKey() {
        return labelKey;
    }

    /** The buttons in the order the toolbar shows them without a custom order. */
    public static List<ToolbarButton> defaultOrder() {
        return List.of(values());
    }

    @Nullable
    public static ToolbarButton fromId(@Nullable String id) {
        return id == null ? null : BY_ID.get(id);
    }

    /**
     * @param iconName The name of the {@code YTIconType} enum that YouTube draws the toolbar button with.
     * @return The button that the icon belongs to, or null for a button this setting does not manage.
     */
    @Nullable
    public static ToolbarButton fromIconName(@Nullable String iconName) {
        return iconName == null ? null : BY_ICON_NAME.get(iconName);
    }

    /** @return If the icon is one of the icons YouTube draws this button with. */
    public boolean matchesIconName(@Nullable String iconName) {
        return fromIconName(iconName) == this;
    }
}
