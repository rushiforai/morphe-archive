package app.southstar21.extension.instagram.ads;

import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import app.southstar21.extension.shared.settings.SystemColors;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.Health;

/**
 * Hide ads patch: entry points for every hook and their settings.
 * <ul>
 *   <li>Sponsored content: Feed, Stories, Reels and the other feeds share one sponsored
 *       content controller. Each batch of ads it receives from the network is emptied here,
 *       which Instagram treats as a delivery with no ads.</li>
 *   <li>Home feed: ad units that arrive with the feed itself are dropped as they're parsed,
 *       like Disable Reels does with reels.</li>
 * </ul>
 */
public final class HideAdsPatch {
    /** Where its parts record that they stopped working. */
    private static final Health.Feature SPONSORED = Health.feature("Hide ads", "Sponsored posts"),
            AD_UNITS = Health.feature("Hide ads", "Ad units in the feed"),
            GROUP_CHAT = Health.feature("Hide ads", "Group chat button");

    private static final String TAG = "southstar21/HideAds";

    static final BooleanSetting HIDE_SPONSORED = new BooleanSetting("ads_hide_sponsored",
            "Sponsored posts", "Ads in the home feed, Stories, Reels and feeds opened from Explore.", false, true)
            .help("Sponsored posts, stories and reels are dropped before Instagram shows them, so the next post "
                    + "just moves up. It works on newly loaded posts: an ad loaded earlier may still show once.")
            .places("Home feed", "Stories", "Reels", "Feeds from Explore");
    static final BooleanSetting HIDE_FEED_UNITS = new BooleanSetting("ads_hide_feed_units",
            "Ad units in the feed", "Ad carousels, and \"Why am I seeing ads\" prompts.", false, true)
            .help("Takes the ad carousels out of the home feed, along with the \"Why am I seeing ads\" prompts "
                    + "between posts.")
            .places("Home feed");

    static final BooleanSetting HIDE_GROUP_CHAT = new BooleanSetting("ads_hide_group_chat",
            "Group chat button", "Hides \"Send to new group chat\" when you share with more than one person.",
            false, false)
            .help("When you pick more than one person in the share sheet, Instagram offers to start a new group "
                    + "chat with them under \"Send separately\". With this on, only \"Send separately\" is left, "
                    + "so a post can't end up in a new group by mistake.")
            .places("Share sheet");

    public static final PatchSettings SETTINGS = new PatchSettings("ads",
            "Hide ads",
            "Removes ads from Instagram, and can hide the share sheet's group chat button.",
            HideAdsPatch::isIncluded,
            new SettingsGroup("Hide",
                    "Changes apply to newly loaded posts. Ads loaded earlier may still show once.",
                    HIDE_SPONSORED, HIDE_FEED_UNITS),
            new SettingsGroup("Share sheet", HIDE_GROUP_CHAT))
            .scenes(AdsScene::create)
            .heroes(AdsHero::create, "Your feed, without the ads")
            .icon(Icons.Glyph.NO_ADS, SystemColors.ORANGE_LIGHT)
            .about("Removes sponsored posts, stories and reels, and the ad carousels and \"Why am I seeing ads\" "
                    + "prompts in the home feed. Each part can be switched off on its own. Ads Instagram had "
                    + "already loaded may still show once. It can also hide the share sheet's offer to start a "
                    + "new group chat.",
                    "So your feed only shows the people you follow and the posts you chose to see, without paid "
                    + "content in between.");

    /** The patch makes this return true, so the menu only shows patches that were applied. */
    @SuppressWarnings("unused")
    public static boolean isIncluded() {
        return false;
    }

    /** Overwritten by the patch to call FeedItem's type getter. */
    @SuppressWarnings("unused")
    public static Object feedItemType(Object feedItem) {
        return null;
    }

    /** Called with each batch of ads Instagram receives. An empty list means no ads. */
    @SuppressWarnings("unused")
    public static List<?> filterSponsoredContent(List<?> items) {
        if (items == null || items.isEmpty()) return items;
        try {
            if (SETTINGS.isActive() && HIDE_SPONSORED.get()) return new ArrayList<>();
        } catch (Throwable t) {
            Log.e(TAG, "Failed to filter sponsored content", t);
            Health.report(SPONSORED, t);
        }
        return items;
    }

    /** Feed units that are ads or about ads. */
    private static final String[] AD_FEED_ITEM_TYPES = {
            "AD",
            "INTENT_AWARE_AD_PIVOT",
            "STAND_ALONE_MULTI_AD_PIVOT",
            "ADS_FEEDBACK_INTERFACE",
            "ADS_FEEDBACK_INTERFACE_INTERESTS_PICKER",
            "ADS_FEEDBACK_INTERFACE_REPETITION",
    };

    /** Called with each feed item Instagram parses. Returning null drops it. */
    @SuppressWarnings("unused")
    public static Object filterFeedItem(Object item) {
        if (item == null) return null;
        try {
            if (SETTINGS.isActive() && HIDE_FEED_UNITS.get() && isAdFeedItem(item)) return null;
        } catch (Throwable t) {
            Log.e(TAG, "Failed to filter feed item", t);
            Health.report(AD_UNITS, t);
        }
        return item;
    }

    private static boolean isAdFeedItem(Object item) {
        Object type;
        try {
            type = feedItemType(item);
        } catch (Throwable ignored) {
            return false; // Instagram's getter throws if the item has no type yet.
        }
        if (!(type instanceof Enum)) return false;
        String name = ((Enum<?>) type).name();
        for (String adType : AD_FEED_ITEM_TYPES) {
            if (adType.equals(name)) return true;
        }
        return false;
    }

    private static final WeakHashMap<View, Boolean> groupButtons = new WeakHashMap<>();

    /** Called each time the share sheet sets up its group send button. Keeps it hidden if asked. */
    @SuppressWarnings("unused")
    public static void onGroupSendButton(View button) {
        try {
            if (button == null || !SETTINGS.isActive() || !HIDE_GROUP_CHAT.get()) return;
            button.setVisibility(View.GONE);
            if (groupButtons.put(button, Boolean.TRUE) != null) return;
            GroupButtonHider hider = new GroupButtonHider(button);
            button.addOnAttachStateChangeListener(hider);
            if (button.isAttachedToWindow()) hider.onViewAttachedToWindow(button);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to hide group chat button", t);
            Health.report(GROUP_CHAT, t);
        }
    }

    /**
     * Instagram shows the button again right after setting it up, so it's hidden again before
     * each frame. Only while the share sheet is attached: its window outlives the sheet.
     */
    private static final class GroupButtonHider
            implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final View button;

        GroupButtonHider(View button) {
            this.button = button;
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (button.getVisibility() != View.GONE && SETTINGS.isActive() && HIDE_GROUP_CHAT.get()) {
                    button.setVisibility(View.GONE);
                    return false;
                }
            } catch (Throwable t) {
                Log.e(TAG, "Failed to hide group chat button", t);
                Health.report(GROUP_CHAT, t);
            }
            return true;
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            v.getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            v.getViewTreeObserver().removeOnPreDrawListener(this);
        }
    }
}
