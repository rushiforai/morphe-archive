/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import android.net.Uri;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;

/**
 * Hide ads: promoted pins leave the lists Pinterest shows, and the views that only ever hold an ad
 * stay folded away.
 *
 * <p>A promoted pin is told apart by what Pinterest's server sends with it, read by JSON name
 * ({@link ModelFields}). A pin can be an ad with every flag false and only its ad payload set, so the
 * payload counts on its own. Fields that describe a pin rather than mark it as paid
 * ({@code promoter}, {@code sponsorship}, {@code is_eligible_for_*}, {@code has_been_promoted}) are
 * left out: an ordinary pin can carry them.
 */
public final class Ads {
    private Ads() {}

    /** Flags that are true only on a paid placement. */
    static final String[] AD_FLAGS = {
            "is_promoted",
            "is_promoted_pin",
            "is_promoted_carousel_pin",
            "is_promoted_video",
            "is_third_party_ad",
            "is_active_ad",
            "is_cpc_ad",
            "is_downstream_promotion",
            "promoted_is_lead_ad",
            "promoted_is_catalog_carousel_ad",
            "promoted_is_max_video",
            "promoted_is_quiz",
            "promoted_is_showcase",
    };

    /**
     * Text fields that only an ad fills in. 14.39.0's pin has no plain {@code pin_promotion_id}; it
     * keeps the promotion and campaign as the two reformatted ids its own ads debugger shows (#6).
     */
    static final String[] AD_TEXT = {
            "pin_promotion_id",
            "pin_promotion_id_reformatted",
            "campaign_id_reformatted",
            "ad_destination_url",
            "promoted_android_deep_link",
    };

    /** The ad payload: present only on an ad, whatever its flags say. */
    static final String AD_PAYLOAD = "ad_data";

    /**
     * A featured board keeps its placement details in this object. Most featured boards are Pinterest's
     * own picks, so only the flag inside it marks one as paid, the board Pinterest labels Sponsored.
     */
    static final String FEATURED_BOARD = "featured_board_metadata";
    static final String SPONSORED_CONTENT = "is_sponsored_content";

    /**
     * A feed module whose whole content is a shopping placement. Some models keep {@code story_type}
     * as its JSON text, others as Pinterest's own enum, whose constant keeps this name upper-cased.
     */
    static final String STORY_TYPE = "story_type";
    static final String SHOPPING_SPOTLIGHT = "shopping_spotlight";
    static final String SHOPPING_SPOTLIGHT_CONSTANT = SHOPPING_SPOTLIGHT.toUpperCase(Locale.ROOT);

    /**
     * Story types of a module that holds nothing but ads, drawn as a row of its own in Search and
     * under a pin (#48). Pinterest names each one for its placement, so any other type, an ad
     * loader or an editorial header included, stays. 14.46.0 draws the related pins ones with the
     * same ads-only module as Search's, and loads the shop-the-ad ones above, below and over a pin.
     */
    private static final Set<String> AD_ONLY_STORIES = new HashSet<>(Arrays.asList(
            "search_sta_ads_module", "search_1p_ad_only_module", "search_3p_ad_only_module",
            "search_branded_ads_only_module", "search_premium_merchant_ads_only_module",
            "search_grid_ads_only_module", "related_pins_premium_merchant_ads_only_module",
            "related_pins_1p_ads_module", "related_pins_3p_ads_module", "related_pins_3p_ads_module_qcm",
            "related_pins_grid_ads_only_module", "related_pins_sta_ads_module",
            "related_pins_sta_above_pin_ads_module", "related_pins_sta_overlay_ads_module",
            "closeup_stl_3p_ads_only_module"));

    /**
     * What a Search story says it came from when it's one of Pinterest's holiday and season promos,
     * in its {@code referring_source} or as {@code rs} in the link it opens (#67). Nothing else on
     * the story marks it as one.
     */
    static final String SEASONAL_PROMO = "slp_rec_seasonal";
    private static final String SOURCE_PARAMETER = "rs";

    /** Whether the switch is on and the settings can be read; never throws. */
    static boolean active() {
        try {
            return Utils.settingsReady() && Settings.HIDE_ADS.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ADS, "switch read", t);
            return false;
        }
    }

    /** True when [item] is a paid placement by what the server sent with it. */
    static boolean isAd(Object item) {
        if (item == null) return false;
        if (isSeasonalPromo(item)) return true;
        Map<String, Field> fields = ModelFields.of(item.getClass());
        if (fields.isEmpty()) return false;
        for (String flag : AD_FLAGS) {
            if (ModelFields.isTrue(fields, item, flag)) return true;
        }
        for (String text : AD_TEXT) {
            if (ModelFields.hasText(fields, item, text)) return true;
        }
        if (ModelFields.isSet(fields, item, AD_PAYLOAD)) return true;
        if (isSponsoredBoard(ModelFields.read(fields, item, FEATURED_BOARD))) return true;
        Object story = ModelFields.read(fields, item, STORY_TYPE);
        return isSpotlight(story) || isAdOnlyModule(story);
    }

    /** True for a Search story whose source or link names exactly the seasonal promos. */
    private static boolean isSeasonalPromo(Object item) {
        if (SEASONAL_PROMO.equals(storySource(item, false))) return true;
        String link = storySource(item, true);
        if (link == null || !link.contains(SEASONAL_PROMO)) return false;
        Uri address = Uri.parse(link);
        return address.isHierarchical() && SEASONAL_PROMO.equals(address.getQueryParameter(SOURCE_PARAMETER));
    }

    /**
     * A Search story's {@code referring_source}, or with [link] the address it opens, and null for
     * anything else. Pinterest reads the story's JSON by hand, so its fields carry no JSON name, and
     * the patch writes this method to read them. Until then it reads the pair a test hands it.
     */
    @Nullable
    private static String storySource(Object item, boolean link) {
        return item instanceof String[] ? ((String[]) item)[link ? 1 : 0] : null;
    }

    /** True for a module story whose type says it holds only ads, as JSON text or an enum constant. */
    static boolean isAdOnlyModule(@Nullable Object story) {
        String name = story instanceof Enum ? ((Enum<?>) story).name()
                : story instanceof String ? (String) story : null;
        return name != null && AD_ONLY_STORIES.contains(name.toLowerCase(Locale.ROOT));
    }

    /** True when a board's featured placement says an advertiser paid for it. */
    private static boolean isSponsoredBoard(@Nullable Object featured) {
        return featured != null && ModelFields.isTrue(ModelFields.of(featured.getClass()), featured, SPONSORED_CONTENT);
    }

    /**
     * True only for the shopping spotlight story: the exact JSON text, or an enum constant of exactly
     * that name. Every other story, editorial or unknown, is not an ad by its type alone.
     */
    static boolean isSpotlight(@Nullable Object story) {
        if (story instanceof String) return SHOPPING_SPOTLIGHT.equals(story);
        return story instanceof Enum && SHOPPING_SPOTLIGHT_CONSTANT.equals(((Enum<?>) story).name());
    }

    /**
     * Injected at the start of Pinterest's launch step that starts Google's mobile ads SDK. True
     * returns before it asks for consent or starts the SDK, so Pinterest's own "started" check keeps
     * every Google ad load idle. Never throws.
     */
    public static boolean skipGoogleAds() {
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        if (!active()) return false;
        HookStatus.counted(FamilyNames.HIDE_ADS, "Google ad SDK start skipped");
        return true;
    }

    /** The consent vendor Pinterest names for Meta's Audience Network, an enum constant. */
    static final String META_AUDIENCE_NETWORK = "META_AUDIENCE_NETWORK";

    /**
     * Injected at the start of Pinterest's third-party SDK consent check, handed the vendor it asks
     * about. True only for Meta's Audience Network while the switch is on, and the check then answers
     * that consent isn't given: Pinterest never starts Meta's ad SDK, sends an empty Meta bidder token
     * and fails each Meta ad slot as "consent_revoked", the path it already takes when someone turns
     * that consent off. Every other vendor gets Pinterest's own answer. Never throws.
     */
    public static boolean skipMetaConsent(@Nullable Object vendor) {
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        try {
            if (!(vendor instanceof Enum) || !META_AUDIENCE_NETWORK.equals(((Enum<?>) vendor).name()) || !active()) return false;
            HookStatus.counted(FamilyNames.HIDE_ADS, "Meta ad SDK consent withheld");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ADS, "Meta ad SDK consent", t);
            return false;
        }
    }

    /**
     * Injected at the start of Pinterest's interstitial killswitch read, which asks whether the
     * server has switched its full-screen ads off. True while the switch is on, and the read then
     * answers that it has: tapping a pin opens it at once down Pinterest's own killswitch path, the
     * launch prefetch returns first, and a running prefetcher is stopped. Never throws.
     */
    public static boolean killInterstitials() {
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        if (!active()) return false;
        HookStatus.counted(FamilyNames.HIDE_ADS, "Interstitial killswitch read as on");
        return true;
    }

    /**
     * Injected at the start of Pinterest's interstitial experiment check, asked about the house kind
     * and the Google kind. True while the switch is on, and the check then answers that neither
     * applies, so nothing behind it prefetches one. Never throws.
     */
    public static boolean skipInterstitials() {
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        if (!active()) return false;
        HookStatus.counted(FamilyNames.HIDE_ADS, "Interstitial experiment answered no");
        return true;
    }

    /**
     * Injected at the start of {@code setVisibility} in each view Pinterest only builds for an ad.
     * Returns GONE while the switch is on, so the view stays folded away however often Pinterest
     * shows it again, and the visibility Pinterest asked for otherwise. Never throws.
     */
    public static int adViewVisibility(int requested) {
        HookStatus.invoked(FamilyNames.HIDE_ADS);
        try {
            if (!active()) return requested;
            if (requested != View.GONE) HookStatus.counted(FamilyNames.HIDE_ADS, "ad view kept folded away");
            return View.GONE;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ADS, "ad view", t);
            return requested;
        }
    }

    /**
     * Injected at the start of {@code onMeasure} in the same views, once for each dimension. While
     * the switch is on the view is measured at exactly zero, so a parent that lays out a hidden
     * child anyway leaves no gap. Never throws.
     */
    public static int adViewMeasureSpec(int spec) {
        try {
            return active() ? View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.EXACTLY) : spec;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_ADS, "ad view size", t);
            return spec;
        }
    }
}
