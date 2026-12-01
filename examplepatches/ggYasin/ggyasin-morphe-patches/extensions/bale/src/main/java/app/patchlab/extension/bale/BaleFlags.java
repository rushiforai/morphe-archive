package app.patchlab.extension.bale;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Forces Bale's remote ad feature flags off. Bale checks this override before the value the
 * server sends, so turning a flag off here gives the same app behaviour as being outside the
 * server's rollout for that ad.
 */
public final class BaleFlags {
    private static final Set<String> AD_FLAGS = new HashSet<>(Arrays.asList(
            "farokhi.sponsored_message.enabled",
            "messaging.display_ad_on_go_to_bottom.enabled",
            "nahang.ad_discount_promotion.enabled",
            "nahang.card_to_card_banner_ad.enabled",
            "nahang.dialog_banner_ad.enabled",
            "nahang.dialog_banner_ad_on_rpc.enabled",
            "nahang.dialog_peer_item_banner_ad.enabled",
            "nahang.non_zero_pin_placement_dialog_ad.enabled"
    ));

    private BaleFlags() {
    }

    /** Returns the forced value of a feature flag, or null to let the app decide. */
    public static Boolean override(String key) {
        return key != null && AD_FLAGS.contains(key) ? Boolean.FALSE : null;
    }
}
