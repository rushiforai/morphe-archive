/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-08
 */

package app.morphe.extension.youtube.patches.feed;

import android.content.res.Resources;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.patches.components.ContextInterface;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Narrows the vertical channel rail of the Subscriptions page when the channel names are hidden.
 * <p>
 * On a large screen the parent pane of a browse page is as wide as the dimen
 * {@code parent_view_width_in_wide_mode} (240dp). Without the names the avatars are left in a wide empty column.
 * <p>
 * The pane has a rail controller, which the browse fragment of the page creates and binds, on a narrow screen
 * too. The fragment gives the controller its page right after it creates it and before each bind, and the width
 * is only read from that page, so a controller that never had a page keeps the stock width.
 * <p>
 * The list of channels in the pane is as wide as the stock pane (its width is 100%) whatever the width of the
 * pane, so its rows would be cut by the narrow pane. The list gets a maximum width of the narrow pane when
 * its component is built, and keeps its own width of 100% below that.
 * <p>
 * The browse fragment sizes its feed from the width of its container minus the stock pane until the feed has a
 * width, so that width is the narrow pane too.
 * <p>
 * All of this runs on the UI thread.
 */
@SuppressWarnings("unused")
public final class SubscriptionsRailPatch {
    private static final String SUBSCRIPTIONS_BROWSE_ID = "FEsubscriptions";

    /**
     * The sort button ("Most relevant", 117dp) and the "Featured channels" header (116dp including the start
     * inset) are wider than the avatar rows, so the pane keeps the room of the text, not the room of the names.
     */
    private static final int COMPACT_WIDTH_DP = 144;

    private static final String STOCK_WIDTH_DIMEN = "parent_view_width_in_wide_mode";

    // The path of the list is the bar, the vertical list in it, and its first collection.
    private static final String BAR_ELEMENT = "subscriptions_channel_bar.e";
    private static final String VERTICAL_LIST_ELEMENT = "subscriptions_channel_bar_vertical.e";
    private static final String LIST_COLLECTION = "CellType|CollectionType|";

    /** The bits of the style of a component that say which widths are set. A percent width is the bit 2. */
    private static final int WIDTH_BITS_MASK = 0x3f;
    private static final int PERCENT_WIDTH_BIT = 0x2;
    private static final float FULL_WIDTH_PERCENT = 100f;

    /** Whether the page of each rail controller is the Subscriptions page. The controllers are held weakly. */
    private static final Map<Object, Boolean> railOnSubscriptions = new WeakHashMap<>();

    private SubscriptionsRailPatch() {
    }

    /**
     * Injection point: the browse fragment gives a rail controller the page that it is shown for.
     */
    public static void onRailOwner(Object rail, @Nullable String browseId) {
        railOnSubscriptions.put(rail, SUBSCRIPTIONS_BROWSE_ID.equals(browseId));
    }

    /**
     * Injection point: the width of the parent pane in the wide layout.
     *
     * @param stockWidth The width the app uses, in pixels.
     * @param pane       The parent pane.
     * @param rail       The rail controller of the pane.
     */
    public static int getRailWidth(int stockWidth, View pane, Object rail) {
        if (!Boolean.TRUE.equals(railOnSubscriptions.get(rail)) || !namesAreHidden()) {
            return stockWidth;
        }

        Resources resources = pane.getResources();
        return compactWidth(stockWidth, resources.getDisplayMetrics().density, resources.getConfiguration().fontScale);
    }

    /**
     * Injection point: the width of the parent pane that the browse fragment subtracts from the width of its
     * container to size the feed, before the feed has a width of its own. The first layout of the feed has to be
     * as wide as the narrow pane leaves it, not as the stock pane does, or the feed is laid out for a narrower
     * width than it has.
     *
     * @param stockWidth The width the app takes off, in pixels.
     * @param browseId   The id of the page of the fragment, which can be null.
     */
    public static int getSeedRailWidth(int stockWidth, @Nullable String browseId) {
        if (!SUBSCRIPTIONS_BROWSE_ID.equals(browseId) || !namesAreHidden()) {
            return stockWidth;
        }

        Resources resources = Utils.getResources();
        return compactWidth(stockWidth, resources.getDisplayMetrics().density, resources.getConfiguration().fontScale);
    }

    /**
     * Injection point: a component is about to be built, and this is the style that it has so far.
     *
     * @param conversionContext The conversion context of the component.
     * @param styleMask         The bits of the style that say which values of it are set.
     * @param widthPercent      The percent width of the style, which is only set when its bit is.
     * @return The maximum width of the component in pixels, or 0 to keep the style as it is.
     */
    public static int getVerticalListMaxWidth(Object conversionContext, int styleMask, float widthPercent) {
        if (!isFullWidthOnly(styleMask, widthPercent) || !namesAreHidden()
                || !(conversionContext instanceof ContextInterface context)
                || !isVerticalListPath(context.patch_getPathBuilder())) {
            return 0;
        }

        int stockWidthId = ResourceUtils.getDimenIdentifier(STOCK_WIDTH_DIMEN);
        if (stockWidthId == 0) {
            return 0;
        }

        Resources resources = Utils.getResources();
        return listMaxWidth(resources.getDimensionPixelSize(stockWidthId),
                resources.getDisplayMetrics().density, resources.getConfiguration().fontScale);
    }

    private static boolean namesAreHidden() {
        // The whole bar is gone when it is hidden, and its names are not a separate choice anymore.
        return Settings.HIDE_SUBSCRIBED_CHANNELS_BAR_NAMES.get() && !Settings.HIDE_SUBSCRIBED_CHANNELS_BAR.get();
    }

    /**
     * The text of the pane grows with the font size, so the pane grows with it, up to the stock width.
     * A font smaller than the default does not make the pane narrower than the text of the default.
     */
    static int compactWidth(int stockWidth, float density, float fontScale) {
        int compactWidth = Math.round(COMPACT_WIDTH_DP * density * Math.max(1f, fontScale));
        return Math.min(stockWidth, compactWidth);
    }

    /** The width of the narrow pane, or 0 when the pane is not narrower than the stock one. */
    static int listMaxWidth(int stockWidth, float density, float fontScale) {
        int compactWidth = compactWidth(stockWidth, density, fontScale);
        return compactWidth < stockWidth ? compactWidth : 0;
    }

    /** Only the style that the list has in the app is changed: a width of 100% and no other width. */
    static boolean isFullWidthOnly(int styleMask, float widthPercent) {
        return (styleMask & WIDTH_BITS_MASK) == PERCENT_WIDTH_BIT && widthPercent == FULL_WIDTH_PERCENT;
    }

    /**
     * Whether the path is exactly the first collection of the vertical list of the bar:
     * {@code subscriptions_channel_bar.eml-fe|<id>|subscriptions_channel_bar_vertical.eml-fe|<id>|}
     * followed by {@code CellType|CollectionType|}.
     * The path is matched in place, because this runs for every component with a width of 100%.
     */
    static boolean isVerticalListPath(StringBuilder path) {
        int index = skipElement(path, 0, BAR_ELEMENT);
        if (index < 0) {
            return false;
        }

        index = skipElement(path, index, VERTICAL_LIST_ELEMENT);
        return index >= 0 && path.length() - index == LIST_COLLECTION.length()
                && startsWith(path, index, LIST_COLLECTION);
    }

    /** Skips {@code <name>...|<hex id>|} at the start index and returns the index after it, or -1. */
    private static int skipElement(StringBuilder path, int start, String name) {
        if (!startsWith(path, start, name)) {
            return -1;
        }

        int index = start + name.length();
        while (index < path.length() && path.charAt(index) != '|') {
            index++;
        }

        int idStart = ++index;
        while (index < path.length() && Character.digit(path.charAt(index), 16) >= 0) {
            index++;
        }

        return index > idStart && index < path.length() && path.charAt(index) == '|' ? index + 1 : -1;
    }

    private static boolean startsWith(StringBuilder text, int start, String prefix) {
        if (start + prefix.length() > text.length()) {
            return false;
        }

        for (int i = 0; i < prefix.length(); i++) {
            if (text.charAt(start + i) != prefix.charAt(i)) {
                return false;
            }
        }
        return true;
    }
}
