/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.feedfilter;

import app.morphe.extension.pinedrama.blockauthor.Reflect;
import com.ss.android.ugc.aweme.feed.model.Aweme;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Shape-based classification and capture helpers for PineDrama search result cards
 * (paid search ads, Shop product blocks, and alaSrc source identifiers).
 */
final class SearchCardClassifier {
    /** The card shapes PineDrama uses for a bought search result. */
    static final String[] SEARCH_AD_FIELDS = {"multiAdCard", "aiAdCard", "brandZoneCard"};
    /** The feed type PineDrama gives a single Shop product card in search results. */
    static final int SHOP_PRODUCT_FEED_TYPE = 96;

    interface AdVideoCheck {
        boolean isAd(Aweme video);
    }

    private SearchCardClassifier() {}

    /**
     * Records a search page for the feed capture once it's settled what the grid shows: each card
     * by its shape, kept when it's in {@code shown}, otherwise hidden as an advert or a Shop card.
     */
    @SuppressWarnings("rawtypes")
    static void captureSearchPage(
            String source,
            List items,
            List shown,
            boolean ads,
            boolean shop,
            String note,
            AdVideoCheck adVideoCheck
    ) {
        FeedCapture.Batch capture = FeedCapture.batch(source, items.size());
        if (capture == null) return;
        capture.rules(ads && shop ? "searchAd,searchShop" : ads ? "searchAd" : "searchShop");
        if (note != null) capture.note(note);
        Set<Object> stays = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        stays.addAll(shown);
        for (Object card : items) {
            Object video = Reflect.readField(card, "aweme");
            String reason = stays.contains(card) ? null
                    : ads && isSearchAd(card, adVideoCheck) ? "searchAd" : "searchShop";
            capture.entry(searchCardKind(card), video instanceof Aweme ? (Aweme) video : null, reason);
        }
        capture.finish(shown.size());
    }

    /**
     * A Shop card in search results (issue #21): the Products block drawn from a Shop dynamic
     * patch, a single product card, or a product or shop card that is not a video.
     */
    static boolean isSearchShopProduct(Object card) {
        if (card == null) return false;
        Object patch = Reflect.readField(card, "dynamicPatch");
        if (patch != null && Boolean.TRUE.equals(Reflect.readField(patch, "isEcom"))) return true;
        Object type = Reflect.readField(card, "feedType");
        if (type instanceof Integer && (Integer) type == SHOP_PRODUCT_FEED_TYPE) return true;
        if (Reflect.readField(card, "aweme") != null) return false;
        return Reflect.readField(card, "productStruct") != null || Reflect.readField(card, "shopCard") != null;
    }

    /**
     * What a search card is made of, by shape alone, for the export: its feed type and which of
     * the video, Shop and advert shapes it carries. Never anything the card says.
     */
    static String searchCardKind(Object card) {
        if (card == null) return "none";
        Object type = Reflect.readField(card, "feedType");
        StringBuilder kind = new StringBuilder("type ").append(type instanceof Integer ? type : "?");
        if (Reflect.readField(card, "aweme") != null) kind.append(" video");
        if (Reflect.readField(card, "productStruct") != null) kind.append(" product");
        if (Reflect.readField(card, "shopCard") != null) kind.append(" shop card");
        Object patch = Reflect.readField(card, "dynamicPatch");
        if (patch != null) {
            kind.append(Boolean.TRUE.equals(Reflect.readField(patch, "isEcom")) ? " Shop patch" : " patch");
            String source = searchCardSource(Reflect.readField(patch, "alaSrc"));
            if (source != null) kind.append(" ").append(source);
        }
        if (Reflect.readField(card, "minis") != null) kind.append(" minis");
        if (Reflect.readField(card, "miniGame") != null) kind.append(" mini game");
        if (Reflect.readField(card, "entityCard") != null) kind.append(" hub");
        if (Reflect.readField(card, "nimbleCardInfo") != null) kind.append(" nimble");
        if (Reflect.readField(card, "commonAladdin") != null) kind.append(" aladdin");
        if (patch == null) {
            String source = searchCardSource(Reflect.readField(card, "mAlaSrc"));
            if (source != null) kind.append(" ").append(source);
        }
        for (String name : SEARCH_AD_FIELDS) {
            if (Reflect.readField(card, name) != null) {
                kind.append(" advert");
                break;
            }
        }
        return kind.toString();
    }

    /**
     * A search card's source type (its alaSrc): only letters, digits and underscores are kept,
     * and at most 40 of them.
     */
    static String searchCardSource(Object alaSrc) {
        if (!(alaSrc instanceof String)) return null;
        StringBuilder out = new StringBuilder();
        for (char c : ((String) alaSrc).toCharArray()) {
            if (out.length() == 40) break;
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_') {
                out.append(c);
            }
        }
        return out.length() == 0 ? null : "src " + out;
    }

    /** True when the card is an advert, by its own admission or by the video it wraps. */
    static boolean isSearchAd(Object card, AdVideoCheck adVideoCheck) {
        if (card == null) return false;
        if (Boolean.TRUE.equals(Reflect.required(card, "isAdOrContainAd"))) return true;

        for (String name : SEARCH_AD_FIELDS) {
            if (Reflect.readField(card, name) != null) return true;
        }

        Object aweme = Reflect.readField(card, "aweme");
        return aweme instanceof Aweme && adVideoCheck.isAd((Aweme) aweme);
    }
}
