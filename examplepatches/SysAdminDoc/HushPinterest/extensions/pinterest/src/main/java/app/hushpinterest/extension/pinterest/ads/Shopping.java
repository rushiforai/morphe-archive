/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Reads the commercial labels Pinterest ships with pins, stories and boards. A board's featured
 * details (cover, subtitle, creator tag) aren't one: Pinterest features your own boards on your
 * profile with them, and a paid featured board is Hide ads' to take (#60).
 */
public final class Shopping {
    private Shopping() {}

    // Shopping story types, as the String a feed story carries or the typed enum's constant name.
    // Editorial idea, recipe and creator stories are deliberately absent. shop_the_look is the
    // Shop the look section under a pin closeup (#6): Pinterest builds that section only for a
    // story of this type (ShopTheLookFixtureTest). Search draws a row of products for a shopping
    // query and a shop's article from the next two, and a pin's product module from the last (#48).
    private static final Set<String> STORIES = new HashSet<>(Arrays.asList(
            "shopping_spotlight", "search_product_collage_story", "product_category",
            "shop_brand_story", "shop_brand_affinity_story", "board_shop_the_look", "shop_the_look",
            "board_ideas_shopping_card_compact", "board_shop_your_board_story_type",
            "board_shop_your_board_empty_state_story_type", "related_products_button_footer",
            "related_products_feed_header", "related_products_collage",
            "board_shop_related_products_header", "board_shop_category", "board_shop_saved_products",
            "homefeed_shopping_retargeted_products", "creator_class_products",
            "search_1p_related_products_module", "shop_article_story", "feed_product_module_story"));

    static boolean active() {
        try {
            return Utils.settingsReady() && Settings.HIDE_SHOPPING.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_SHOPPING, "switch read", t);
            return false;
        }
    }

    /** What the list filter names a pin tagged Paid link, which Hide shopping counts apart (#6). */
    static final String PAID_LINK = "Paid link pin";

    /** Whether Hide Paid link pins is on and the settings can be read; never throws. */
    static boolean paidLinksActive() {
        try {
            return Utils.settingsReady() && Settings.HIDE_PAID_LINKS.get();
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_SHOPPING, "switch read", t);
            return false;
        }
    }

    /**
     * True when [item] is a pin Pinterest tags Paid link (#6): one with an affiliate link, or one whose
     * story data says it holds affiliate products. Pinterest draws the tag from exactly these two
     * (PaidLinkFixtureTest), and a creator's own disclosure text only changes what the tag says.
     */
    static boolean hasPaidLink(Object item) {
        if (item == null) return false;
        Map<String, Field> fields = ModelFields.of(item.getClass());
        if (!PinWords.isPin(fields)) return false;
        if (ModelFields.hasText(fields, item, "affiliate_link")) return true;
        Object story = ModelFields.read(fields, item, "story_pin_data");
        return story != null && ModelFields.isTrue(ModelFields.of(story.getClass()), story, "has_affiliate_products");
    }

    static boolean isShopping(Object item) {
        if (item == null) return false;
        Map<String, Field> fields = ModelFields.of(item.getClass());
        if (ModelFields.isTrue(fields, item, "is_shoppable")) return true;
        if (ModelFields.isTrue(fields, item, "is_sponsored")) return true;
        // A retailer's product pin that opens as a product page, drawn with the shop's name and a tag.
        // Pinterest's own pin checks set it beside is_promoted; ordinary pins never carry it (#6).
        if (ModelFields.isTrue(fields, item, "is_eligible_for_pdp")) return true;
        Object story = ModelFields.read(fields, item, "story_type");
        String name = story instanceof Enum ? ((Enum<?>) story).name()
                : story instanceof String ? (String) story : null;
        return name != null && STORIES.contains(name.toLowerCase(Locale.ROOT));
    }

    /**
     * What Pinterest's server calls the Deal Board, a board of store deals it can add to the tabs
     * along the top of Home. Tabs for your own boards come as board_more_ideas and aren't touched.
     */
    static final String DEAL_BOARD = "deal_ads_board";

    /** What a Deal Board tab taken out of Home is counted as. English, for the report. */
    static final String DEAL_BOARD_REMOVED = "Deal Board tab removed";

    /**
     * Called first thing as Pinterest builds its answer with Home's extra tabs, which it keeps, compares
     * and draws the tabs from. Returns [tabs] itself unless a Deal Board leaves. Never throws.
     */
    public static List<?> withoutDealBoards(List<?> tabs) {
        try {
            if (tabs == null || !PatchFamily.Capability.DEAL_BOARD_TAB.installed()) return tabs;
            HookStatus.invoked(FamilyNames.HIDE_SHOPPING);
            if (!active()) return tabs;
            List<Object> kept = new ArrayList<>(tabs.size());
            for (Object tab : tabs) {
                if (tab == null || !DEAL_BOARD.equals(ModelFields.read(ModelFields.of(tab.getClass()), tab, "tab_type"))) kept.add(tab);
            }
            if (kept.size() == tabs.size()) return tabs;
            HookStatus.counted(FamilyNames.HIDE_SHOPPING, DEAL_BOARD_REMOVED);
            return kept;
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.HIDE_SHOPPING, "Home tabs", t);
            return tabs;
        }
    }
}
