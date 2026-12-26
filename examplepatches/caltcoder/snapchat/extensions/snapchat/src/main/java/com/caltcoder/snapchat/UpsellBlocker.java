package com.caltcoder.snapchat;

import android.view.View;
import android.view.ViewGroup;

/**
 * Filters out Snapchat+ upsell banners, promo cards, and subscription badges.
 * (Morphe Request ID 1197 - 79 votes)
 */
public final class UpsellBlocker {
    private UpsellBlocker() {}

    /**
     * Called when binding feed items, settings rows, or profile badges.
     * Returns true if the item represents a Snapchat+ upsell and should be hidden.
     */
    public static boolean shouldHideUpsellItem(String itemTypeOrTag) {
        if (!Features.isHideUpsellsEnabled() || itemTypeOrTag == null) {
            return false;
        }

        String lower = itemTypeOrTag.toLowerCase();
        return lower.contains("snapchat_plus")
                || lower.contains("snapchatplus")
                || lower.contains("plus_upsell")
                || lower.contains("plus_banner")
                || lower.contains("subscription_banner")
                || lower.contains("try_plus")
                || lower.contains("subscribe_plus");
    }

    /**
     * Collapses an upsell view by hiding it and setting layout params to 0 height.
     */
    public static void collapseView(View view) {
        if (view == null || !Features.isHideUpsellsEnabled()) {
            return;
        }
        view.setVisibility(View.GONE);
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params != null) {
            params.height = 0;
            view.setLayoutParams(params);
        }
    }
}
