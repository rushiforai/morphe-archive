/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Follows hxreborn/hxreborn-tiktok-patches (GPL-3.0).
 */
package app.morphe.extension.pinedrama.feedfilter;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.pinedrama.settings.Settings;

import com.ss.android.ugc.aweme.feed.model.Aweme;

/**
 * The things PineDrama slots into a feed that are not videos: the playlist bar along the
 * bottom of a video, the floating event badge, the friend recommendation card and its
 * bulletin board relatives, and the countdown lock on a short drama advert.
 *
 * These are stopped where they are built rather than filtered out of a list, because none
 * of them arrives as an ordinary feed item. The one exception is the inserted card, which
 * also shows up in the list as aweme type 105, so it gets a list filter too.
 */
public final class CardFilters {
    private CardFilters() {
    }

    /** The playlist bar PineDrama shows along the bottom of a video in a series. */
    public static boolean shouldHidePlaylistBar() {
        return Settings.HIDE_PLAYLIST_BAR.get();
    }

    /** The floating promotional event badge. */
    public static boolean shouldHideEventBadge() {
        return Settings.HIDE_EVENT_BADGE.get();
    }

    /** The friend recommendation card and the other cards inserted between videos. */
    public static boolean shouldHideInsertedCards() {
        return Settings.HIDE_INSERTED_CARDS.get();
    }

    /**
     * The share button's prompt to send a video to friends. PineDrama raises it through one
     * method for every trigger, a like ("like") among them, and hands it the trigger's name.
     */
    public static boolean shouldHideSharePrompt(String trigger) {
        return Settings.HIDE_SHARE_GUIDE.get();
    }

    /**
     * The Lemon8 install promo card is never asked for. Its request is the Lemon8 handler's
     * answer to the card-insert round, and an empty answer is the app's own "nothing to insert".
     * It rides Remove feed ads, like the same card's list filter in AdsFilter.
     */
    public static boolean shouldSkipLemon8PromoRequest() {
        return Settings.REMOVE_ADS.get();
    }

    /**
     * PineDrama locks scrolling until a short drama advert has counted down. It asks whether
     * the item is a blocking advert; answering no releases the scroll.
     */
    public static boolean shouldBlockForDramaAd(boolean isBlockingAd) {
        if (isBlockingAd && Settings.REMOVE_ADS.get()) {
            Logger.printInfo(() -> "Released the countdown lock on a short drama advert");
            return false;
        }
        return isBlockingAd;
    }

    /**
     * The series player asks PineDrama's ad server for an advert to drop in every so many episodes
     * (#286), and checks the answer with a validity test before it inserts one. With Remove feed
     * ads on, every answer fails that test, which is the path the app takes when the ad server
     * has nothing, and the player goes on to the next episode.
     */
    public static boolean shouldRefuseSeriesRealtimeAd() {
        return Settings.REMOVE_ADS.get();
    }
    /** The list side of {@link #shouldHideInsertedCards()}. */
    public static final class InsertedCardFilter implements IFilter {
        private static final int AWEME_TYPE_INSERT_CARD = 105;

        @Override
        public boolean getEnabled() {
            return shouldHideInsertedCards();
        }

        @Override
        public boolean getFiltered(Aweme item) {
            return item.getAwemeType() == AWEME_TYPE_INSERT_CARD;
        }
    }
}
