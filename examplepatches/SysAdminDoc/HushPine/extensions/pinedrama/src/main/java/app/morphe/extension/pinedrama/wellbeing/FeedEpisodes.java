/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.wellbeing;

import android.app.Activity;
import android.os.Bundle;

import app.morphe.extension.pinedrama.blockauthor.FeedVisibility;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The episode player when it carries on from the feed.
 *
 * <p>PineDrama plays a drama's episodes in an activity of its own. "Play all" opens it, and so does
 * the end of an episode in the feed, by itself: the next one starts there with nobody touching the
 * screen (S22, 48.3.3, 2026-12-22). To the reader that's still the feed, so what covers the feed
 * has to follow. Without it a spent budget went on through the whole drama, and the last video's
 * end led straight past the hold it was waiting for.
 *
 * <p>Only an episode that came from the feed counts. One opened from Discover, My list, a profile
 * or search was picked by the reader and keeps playing, as the settings say.
 */
public final class FeedEpisodes {
    /** The player's own name, kept in every build so far. */
    static final String PLAYER = "com.ss.android.ugc.aweme.series.innerfeed.activity.SeriesInnerFeedActivity";
    /** Carries the mark over a rotation or a return after Android closed the screen. */
    private static final String FROM_FEED = "hushpine_episode_from_feed";
    /** The same for an opener that was certainly the feed. */
    private static final String FROM_FEED_TAB = "hushpine_episode_from_feed_tab";

    private static final Set<Activity> FROM_THE_FEED = Collections.newSetFromMap(new WeakHashMap<>());
    /** The ones among them the feed lock may cover, which asks for more than the budget does. */
    private static final Set<Activity> FROM_THE_FEED_TAB = Collections.newSetFromMap(new WeakHashMap<>());

    private FeedEpisodes() {
    }

    /** Called as each of PineDrama's screens is created, while the one that opened it is in front. */
    public static void onCreated(Activity created, Bundle state) {
        try {
            if (!isPlayer(created)) return;
            boolean fromFeed;
            boolean fromFeedTab;
            if (state != null) {
                fromFeed = state.getBoolean(FROM_FEED);
                fromFeedTab = state.getBoolean(FROM_FEED_TAB);
            } else {
                Activity opener = Utils.getVisibleActivity();
                boolean main = opener != null && opener == Utils.getActivity();
                // One series opened from another carries on from wherever the first came from.
                fromFeed = FROM_THE_FEED.contains(opener) || main && FeedVisibility.isOnFeed(opener);
                fromFeedTab = FROM_THE_FEED_TAB.contains(opener) || main && FeedVisibility.onFeedTab(opener);
            }
            if (fromFeed) FROM_THE_FEED.add(created);
            if (fromFeed && fromFeedTab) FROM_THE_FEED_TAB.add(created);
        } catch (Throwable failure) {
            Logger.printException(() -> "Could not tell where an episode was opened from", failure);
        }
    }

    public static void onSaveState(Activity saved, Bundle state) {
        if (state == null || !FROM_THE_FEED.contains(saved)) return;
        state.putBoolean(FROM_FEED, true);
        if (FROM_THE_FEED_TAB.contains(saved)) state.putBoolean(FROM_FEED_TAB, true);
    }

    /** A closed screen takes the fade drawn on it along, with nothing left holding on to it. */
    public static void onDestroyed(Activity destroyed) {
        try {
            HoldRamp.onDestroyed(destroyed);
        } catch (Throwable failure) {
            Logger.printException(() -> "Could not take the fade off a closed screen", failure);
        }
    }

    /**
     * An episode from the feed came up, or the feed came back from one: whatever covers the feed
     * moves over with it now, not a tick later. Posted, so every other follower of the resume has
     * the new screen in front first.
     */
    public static void onResumed(Activity resumed) {
        if (FROM_THE_FEED.contains(resumed) || !FROM_THE_FEED.isEmpty() && resumed == Utils.getActivity()) {
            resumed.getWindow().getDecorView().post(SessionLockOverlay::sync);
        }
    }

    /** Whether this screen is an episode player that carries on from the feed. */
    static boolean carriesOn(Activity activity) {
        return activity != null && FROM_THE_FEED.contains(activity);
    }

    /**
     * Whether it certainly carries on from the feed, which is what the feed lock asks for. The
     * budget takes an unknown Home tab, or a video page over the feed, for the feed; the lock never
     * covers either, so it doesn't cover the episode they open.
     */
    static boolean certainlyCarriesOn(Activity activity) {
        return activity != null && FROM_THE_FEED_TAB.contains(activity);
    }

    /** The screen the feed is on: an episode player carrying it on while in front, else the main one. */
    static Activity feedScreen() {
        Activity front = Utils.getVisibleActivity();
        return carriesOn(front) ? front : Utils.getActivity();
    }

    private static boolean isPlayer(Activity activity) {
        return activity != null && PLAYER.equals(activity.getClass().getName());
    }

    static void resetForTests() {
        FROM_THE_FEED.clear();
        FROM_THE_FEED_TAB.clear();
    }
}
