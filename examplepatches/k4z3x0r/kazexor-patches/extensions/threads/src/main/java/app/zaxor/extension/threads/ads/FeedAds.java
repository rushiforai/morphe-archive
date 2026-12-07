/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
package app.zaxor.extension.threads.ads;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.threads.feed.FeedPostFilter;
import app.zaxor.extension.threads.settings.FamilyNames;
import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.diagnostics.HookStatus;

/**
 * Applies all selected local feed rules before BarcelonaFeedCache merges or writes feed pages:
 * ads, suggested users, trends/communities/upsells/cross-app units, Meta AI feed units,
 * and custom post filters (keywords, #hashtags, @users, /regex/, reposts, quotes, links, AI, ghost).
 */
public final class FeedAds {
    private FeedAds() {}

    private enum Rule {
        ADS(FamilyNames.HIDE_ADS, "ad posts taken out") {
            @Override boolean selected() { return SettingsStatus.hideAds(); }
            @Override boolean enabled() { return Settings.HIDE_ADS.get(); }
            @Override boolean matches(Object item) { return isAdItem(item); }
        },
        SUGGESTED_USERS(FamilyNames.HIDE_SUGGESTED_USERS, "suggestion cards taken out") {
            @Override boolean selected() { return SettingsStatus.hideSuggestedUsers(); }
            @Override boolean enabled() { return Settings.HIDE_SUGGESTED_USERS.get(); }
            @Override boolean matches(Object item) { return isSuggestedUserItem(item); }
        },
        TRENDS_PROMO(FamilyNames.HIDE_FEED_TRENDS_PROMO, "trend/promo cards taken out") {
            @Override boolean selected() { return SettingsStatus.hideFeedTrendsPromo(); }
            @Override boolean enabled() {
                return Settings.HIDE_FEED_TRENDS.get()
                        || Settings.HIDE_FEED_COMMUNITIES.get()
                        || Settings.HIDE_FEED_UPSELLS.get()
                        || Settings.HIDE_FEED_CROSS_APP.get();
            }
            @Override boolean matches(Object item) { return isTrendOrPromoItem(item); }
        },
        META_AI(FamilyNames.HIDE_META_AI_PROMPTS, "Meta AI feed units taken out") {
            @Override boolean selected() { return SettingsStatus.hideMetaAiPrompts(); }
            @Override boolean enabled() { return Settings.HIDE_META_AI_PROMPTS.get(); }
            @Override boolean matches(Object item) { return isUnitIn(itemUnitType(item), META_AI_UNIT_TYPES); }
        },
        FILTER_POSTS(FamilyNames.FILTER_FEED_POSTS, "filtered posts taken out") {
            @Override boolean selected() { return SettingsStatus.filterFeedPosts(); }
            @Override boolean enabled() { return FeedPostFilter.anyRuleEnabled(); }
            @Override boolean matches(Object item) {
                Object media = item == null ? null : itemMedia(item);
                return media != null && FeedPostFilter.shouldFilterMedia(media);
            }
        };

        final String family;
        final String outcome;

        Rule(String family, String outcome) {
            this.family = family;
            this.outcome = outcome;
        }

        abstract boolean selected();
        abstract boolean enabled();
        abstract boolean matches(Object item);
    }

    public static List<?> filter(List<?> items) {
        return filter(items, PAGES, "feed page");
    }

    public static List<?> forYouWrite(List<?> items) {
        return filter(items, FOR_YOU_WRITES, "For You cache write");
    }

    public static boolean forYouItem(Object item) {
        return dropped(item, FOR_YOU_ITEMS, "For You item write");
    }

    private static final String PAGES = "feed pages checked";
    private static final String FOR_YOU_WRITES = "For You cache writes checked";
    private static final String FOR_YOU_ITEMS = "For You item writes checked";

    private static boolean dropped(Object item, String checked, String hook) {
        List<?> kept = filter(item == null ? null : Collections.singletonList(item), checked, hook);
        return kept != null && kept.isEmpty();
    }

    private static List<?> filter(List<?> items, String checked, String hook) {
        Rule checking = null;
        List<Rule> active = new ArrayList<>(Rule.values().length);
        try {
            for (Rule rule : Rule.values()) {
                checking = rule;
                if (!rule.selected()) continue;
                HookStatus.invoked(rule.family);
                if (items != null && !items.isEmpty() && Utils.settingsReady() && rule.enabled()) {
                    active.add(rule);
                }
            }
            checking = null;
            if (items == null || items.isEmpty() || active.isEmpty()) return items;
            int[] removed = new int[active.size()];
            List<Object> kept = null;
            int index = 0;
            for (Object item : items) {
                boolean remove = false;
                for (int r = 0; r < active.size(); r++) {
                    checking = active.get(r);
                    if (checking.matches(item)) {
                        removed[r]++;
                        remove = true;
                        break;
                    }
                }
                checking = null;
                if (remove) {
                    if (kept == null) {
                        kept = new ArrayList<>(items.size());
                        kept.addAll(items.subList(0, index));
                    }
                } else if (kept != null) {
                    kept.add(item);
                }
                index++;
            }
            for (int r = 0; r < active.size(); r++) {
                Rule rule = active.get(r);
                HookStatus.counted(rule.family, checked);
                HookStatus.counted(rule.family, "feed items checked", index);
                if (removed[r] == 0) continue;
                int count = removed[r];
                HookStatus.counted(rule.family, rule.outcome, count);
                Logger.printDebug(() -> rule.family + ": took " + count + " of " + items.size() + " feed items out");
            }
            return kept == null ? items : kept;
        } catch (Throwable t) {
            if (checking != null) {
                HookStatus.threw(checking.family, hook, t);
            } else {
                for (Rule rule : active) HookStatus.threw(rule.family, hook, t);
            }
            return items;
        }
    }

    public static List<?> permalinkAds(List<?> ads) {
        Rule rule = Rule.ADS;
        try {
            if (!rule.selected()) return ads;
            HookStatus.invoked(rule.family);
            if (ads == null || ads.isEmpty() || !Utils.settingsReady() || !rule.enabled()) return ads;
            int count = ads.size();
            HookStatus.counted(rule.family, "opened post ads taken out", count);
            Logger.printDebug(() -> rule.family + ": took " + count + " ads out from under an opened post");
            return new ArrayList<>(0);
        } catch (Throwable t) {
            HookStatus.threw(rule.family, "opened post ads", t);
            return ads;
        }
    }

    public static boolean insertedAd(Object item) {
        Rule rule = Rule.ADS;
        try {
            if (!rule.selected()) return false;
            HookStatus.invoked(rule.family);
            if (item == null || !Utils.settingsReady() || !rule.enabled()) return false;
            boolean ad = rule.matches(item);
            HookStatus.counted(rule.family, "inserted items checked");
            if (!ad) return false;
            HookStatus.counted(rule.family, "inserted ads taken out");
            Logger.printDebug(() -> rule.family + ": kept an inserted ad out of For You");
            return true;
        } catch (Throwable t) {
            HookStatus.threw(rule.family, "inserted item", t);
            return false;
        }
    }

    static final Set<String> AD_UNIT_TYPES = setOf(
            "AD", "AD4AD", "INTENT_AWARE_AD_PIVOT", "STAND_ALONE_MULTI_AD_PIVOT",
            "ADS_FEEDBACK_INTERFACE", "ADS_FEEDBACK_INTERFACE_INTERESTS_PICKER",
            "ADS_FEEDBACK_INTERFACE_REPETITION");

    static final Set<String> TREND_UNIT_TYPES = setOf(
            "TRENDING_TOPICS", "TRENDING_TOPICS_INSPIRATION", "ALTERNATIVE_TOPIC_NUDGE",
            "SUGGESTED_HASHTAGS", "FOLLOW_HASHTAG_STORY", "VERTICALS_IN_FEED_UNIT");

    static final Set<String> COMMUNITY_UNIT_TYPES = setOf(
            "COMMUNITIES_IN_FEED_UNIT", "COMMUNITIES_TO_JOIN_IN_FEED_UNIT",
            "COMMUNITY_INTRO_CARDS_IN_FEED_UNIT", "SUGGESTED_SHAREABLE_LISTS",
            "NETEGO_IGD_CHANNELS", "SPORT_GAME_IN_FEED_UNIT",
            "LIVE_CHAT_IN_FEED_UNIT", "RINGS_CREATOR_IN_FEED");

    static final Set<String> UPSELL_UNIT_TYPES = setOf(
            "FEED_SURVEY", "QP_NATIVE_NETEGO", "BLOKS_NETEGO", "SIMPLE_BANNER",
            "SIMPLE_ACTION", "FB_UPSELL_NON_USER", "FB_UPSELL_STALE_USER",
            "INVITE_FROM_FB", "BUSINESS_CONVERSION_NETEGO", "GIZMO_NETEGO",
            "TAKE_A_BREAK_NUDGE", "SCROLL_BREAK", "SCROLL_PIVOT",
            "PRODUCTIVE_PAUSE_6090", "PRODUCTIVE_PAUSE_PROJECTS",
            "PARENTAL_AWARENESS_IN_FEED", "SMSL_IN_FEED_UNIT",
            "KICKSTART_FEED_UNIT", "TYA_SUGGESTIONS_IN_FEED_UNIT");

    static final Set<String> CROSS_APP_UNIT_TYPES = setOf(
            "CLIPS_NETEGO", "STORIES_NETEGO", "HIGHLIGHTS_NETEGO", "SINGLE_STORY_PREVIEW",
            "SHOPPING_RECOMMENDATION_UNIT", "SUGGESTED_SHOPS", "PRODUCT_PIVOTS",
            "GUIDES_NETEGO", "LIVE_SHOPPING_NETEGO", "HATCH_IMMERSIVE_IN_FEED_UNIT",
            "EXPLORE_STORY", "TIFU_IN_EXPLORE", "EOF_TIFU",
            "THREADS_IN_FEED_UNIT", "IMMERSIVE_SEGUE_ITEM");

    static final Set<String> META_AI_UNIT_TYPES = setOf(
            "MEMU_IN_FEED_UNIT", "VIBES_IN_FEED_UNIT", "THREADS_IN_FEED_UNIT_MUSE");

    private static Set<String> setOf(String... names) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(names)));
    }

    static boolean isTrendOrPromoItem(Object item) {
        if (item == null) return false;
        Object unit = itemUnitType(item);
        if (!(unit instanceof Enum)) return false;
        String name = ((Enum<?>) unit).name();
        if (Settings.HIDE_FEED_TRENDS.get() && TREND_UNIT_TYPES.contains(name)) return true;
        if (Settings.HIDE_FEED_COMMUNITIES.get() && COMMUNITY_UNIT_TYPES.contains(name)) return true;
        if (Settings.HIDE_FEED_UPSELLS.get() && UPSELL_UNIT_TYPES.contains(name)) return true;
        if (Settings.HIDE_FEED_CROSS_APP.get() && CROSS_APP_UNIT_TYPES.contains(name)) return true;
        return false;
    }

    static boolean isUnitIn(Object unitType, Set<String> set) {
        return unitType instanceof Enum && set.contains(((Enum<?>) unitType).name());
    }

    static boolean isAdItem(Object item) {
        if (item == null) return false;
        if (isAdUnitType(itemUnitType(item))) return true;
        Object media = itemMedia(item);
        return media != null && isAd(media);
    }

    static boolean isAdUnitType(Object unitType) {
        return isUnitIn(unitType, AD_UNIT_TYPES);
    }

    static Object itemUnitType(Object item) { return null; }
    static Object itemMedia(Object item) { return null; }
    static boolean isAd(Object media) { return false; }
    static boolean isSuggestedUserItem(Object item) { return false; }
}
