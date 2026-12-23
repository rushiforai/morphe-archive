/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Built on SysAdminDoc/Hushfacebook (GPL-3.0). The hook's place, the feed cache's merge, is the one
 * zeldrisho/morphe-patches found: https://github.com/zeldrisho/morphe-patches
 * The feed unit types read as ads are the ones MrxSiN/ThreadsHideAds named (2.0.0, GPL-3.0):
 * https://github.com/MrxSiN/ThreadsHideAds
 */
package app.morphe.extension.hushthreads.ads;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.hushthreads.comments.CommentFilter;
import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.hushthreads.settings.SettingsStatus;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;

/**
 * Applies selected local rules to each feed page before the feed cache merges it.
 *
 * <p>The pages Threads fetches for the feed, For You and Following alike, go through one merge
 * method of {@code BarcelonaFeedCache} before anything is cached or drawn. The patch hands that
 * method's page of items to {@link #filter} first and merges what comes back. Only selected,
 * enabled rules remove items, so unrelated feed items keep their original order.
 *
 * <p>For You also writes feed items into the cache four more ways that pass no merge: the
 * refresh's write, the paging flow's, an append to the page it holds, and a page it rebuilds. Each
 * of the cache's writes hands its items to {@link #forYouWrite} first, which applies the same rules
 * and counts the writes apart from the pages. Its writes of one item (one it adds, puts after a
 * post or swaps in) ask {@link #forYouItem} the same way, and an item the rules take out isn't
 * written.
 *
 * <p>An item is an ad when the post it carries is one: Threads' own check reads the post's
 * "injected" data, the block the server attaches to a sponsored post, and this asks that same check.
 * A thread unit counts by its first post, which is the one the feed shows, the same post Threads'
 * own item reads for its media. An item also counts as an ad by its unit type: every feed item
 * carries an enum saying what kind of unit it is, Threads keeps that enum's constant names, and the
 * ad kinds in {@link #AD_UNIT_TYPES} come out whatever they carry. Suggestion units (the NETEGO and
 * SUGGESTED kinds) and ordinary posts aren't ad kinds.
 *
 * <p>An item is a repost when its post holds a reposted post, the shape Threads keeps every repost
 * in: a post by the person who reposted, carrying the original, which Threads draws under a
 * "reposted" line naming that person. With accounts listed in {@link RepostSettings#ACCOUNTS}, only
 * a repost by one of them counts. A quote holds a quoted post instead, and stays.
 *
 * <p>An item is AI-labeled when its post, or the post it reposts, carries an AI label the server says
 * to show, or was found to be made with AI in one of the ways in {@link #MADE_WITH_AI}. Threads sends
 * both with the post, so nothing is guessed from what a post says or looks like.
 *
 * <p>A post matches Filter feed posts when its text, its caption or the address of a link preview
 * it carries holds one of the patterns Filter comments saves ({@link CommentFilter#matchesSaved}),
 * and a repost when the post it reposts does. That rule reads only the items the others keep, so an ad or a repost is counted under its own
 * rule alone.
 *
 * <p>Trending topic cards are feed items of the kinds in {@link #TREND_UNIT_TYPES}, which Hide trends
 * and promo cards drops by their type's name. The ticker and the welcome card above the feed don't
 * come with its pages ({@link FeedTrends}).
 *
 * <p>An opened post fetches its own ads to show among its replies, apart from the feed. Those come
 * through {@link #permalinkAds}, where every item is an ad.
 *
 * <p>Threads can also insert one item into a For You page the cache already holds, which is how it
 * places an ad it got on its own, and that passes no merge. The insert asks {@link #insertedAd}
 * first.
 *
 * <p>The typed methods at the bottom have no body of their own here. Their answers are Threads'
 * obfuscated names, which change with every build, so the patch finds them by what they do and
 * writes the calls in when you patch. Unpatched they answer nothing and every item stays.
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
        LIVE_CHATS(FamilyNames.HIDE_LIVE_CHATS, "live chat cards taken out") {
            @Override boolean selected() { return SettingsStatus.hideLiveChats(); }
            @Override boolean enabled() { return Settings.HIDE_LIVE_CHATS.get(); }
            @Override boolean matches(Object item) { return isLiveChatItem(item); }
        },
        REPOSTS(FamilyNames.HIDE_REPOSTS, "reposts taken out") {
            @Override boolean selected() { return SettingsStatus.hideReposts(); }
            @Override boolean enabled() { return Settings.HIDE_REPOSTS.get(); }
            @Override boolean matches(Object item) { return isHiddenRepost(item, RepostSettings.accounts()); }
        },
        AI_LABELED(FamilyNames.HIDE_AI_LABELED_POSTS, "AI-labeled posts taken out") {
            @Override boolean selected() { return SettingsStatus.hideAiLabeledPosts(); }
            @Override boolean enabled() { return Settings.HIDE_AI_LABELED_POSTS.get(); }
            @Override boolean matches(Object item) { return isAiLabeledItem(item); }
        },
        TRENDS(FamilyNames.HIDE_TRENDS, "trending topic cards taken out") {
            @Override boolean selected() { return SettingsStatus.hideTrends(); }
            @Override boolean enabled() { return Settings.HIDE_TRENDS.get(); }
            @Override boolean matches(Object item) { return isTrendItem(item); }
        },
        // Last, so a post's text is read only when every rule above keeps the post.
        WORDS(FamilyNames.FILTER_FEED_POSTS, "matching posts taken out") {
            @Override boolean selected() { return SettingsStatus.filterFeedPosts(); }
            @Override boolean enabled() { return Settings.FILTER_FEED_POSTS.get() && CommentFilter.hasSavedPatterns(); }
            @Override boolean matches(Object item) { return isMatchingPost(item); }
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

    /**
     * Injected at the start of the feed cache's merge, with the page it was given. Answers the page
     * after its selected rules, or the same list when no rule removes an item, all switches are off,
     * HushThreads is paused or anything goes wrong. Never throws.
     */
    public static List<?> filter(List<?> items) {
        return filter(items, PAGES, "feed page");
    }

    /**
     * Injected at the start of For You's other writes into the feed cache, with the items each was
     * given. The same as {@link #filter}, counted as a For You cache write instead of a page. A
     * resumed write passes no list. Never throws.
     */
    public static List<?> forYouWrite(List<?> items) {
        return filter(items, FOR_YOU_WRITES, "For You cache write");
    }

    /**
     * Injected at the start of For You's writes of one feed item into the feed cache: an item it
     * adds, puts after a post or swaps in for one it holds. Answers true when a selected rule takes
     * the item out, and the patch then answers the write's own "done" without writing it. False
     * when every rule keeps it, all switches are off, HushThreads is paused or anything goes wrong.
     * A resumed write passes no item, and that isn't a check. Never throws.
     */
    public static boolean forYouItem(Object item) {
        return dropped(item, FOR_YOU_ITEMS, "For You item write");
    }

    private static final String PAGES = "feed pages checked";
    private static final String FOR_YOU_WRITES = "For You cache writes checked";
    private static final String FOR_YOU_ITEMS = "For You item writes checked";

    /** One item through the page rules: whether they took it out. Kept on every failure, as a page is. */
    private static boolean dropped(Object item, String checked, String hook) {
        List<?> kept = filter(item == null ? null : Collections.singletonList(item), checked, hook);
        return kept != null && kept.isEmpty();
    }

    /**
     * Counts each completed check as {@code checked}. A failure is reported against {@code hook}, so
     * the report names the write that threw.
     */
    private static List<?> filter(List<?> items, String checked, String hook) {
        // The rule being asked when something throws. Null while walking the page itself, where a
        // failure belongs to every rule that was going to read it.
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
                // The first rule that matches takes the item, so it's counted once.
                boolean remove = false;
                for (int r = 0; r < active.size() && !remove; r++) {
                    checking = active.get(r);
                    remove = checking.matches(item);
                    if (remove) removed[r]++;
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
                // Count only completed checks, including pages the server sent without matches.
                HookStatus.counted(rule.family, checked);
                HookStatus.counted(rule.family, "feed items checked", index);
                if (removed[r] == 0) continue;
                int count = removed[r];
                HookStatus.counted(rule.family, rule.outcome, count);
                Logger.printDebug(() -> rule.family + ": took " + count + " of " + items.size() + " feed items out");
            }
            return kept == null ? items : kept;
        } catch (Throwable t) {
            // One bad item keeps the whole page as Threads sent it rather than dropping posts blind.
            if (checking != null) {
                HookStatus.threw(checking.family, hook, t);
            } else {
                for (Rule rule : active) HookStatus.threw(rule.family, hook, t);
            }
            return items;
        }
    }

    /**
     * Injected where Threads' fetcher for the ads under an opened post's replies hands them on, with
     * the ads it read. Every item there is an ad, so with Hide ads on this answers an empty list and
     * the post opens without them. Answers the same list when the switch is off, HushThreads is
     * paused or anything goes wrong. Never throws.
     */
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

    /**
     * Injected in For You's insert of one item into a page the cache already holds, the way Threads
     * places an ad it got apart from a page fetch. Answers true for an ad with Hide ads on, and the
     * insert then goes the way it goes when there's no page, so nothing goes in. False when
     * the switch is off, HushThreads is paused, the item isn't an ad or anything goes wrong. Never
     * throws.
     */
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

    /**
     * The feed unit types that are ads, matched whole: an ad, an ad for ads, the two ad pivots and
     * the ads feedback prompts.
     */
    static final Set<String> AD_UNIT_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "AD", "AD4AD", "INTENT_AWARE_AD_PIVOT", "STAND_ALONE_MULTI_AD_PIVOT", "ADS_FEEDBACK_INTERFACE",
            "ADS_FEEDBACK_INTERFACE_INTERESTS_PICKER", "ADS_FEEDBACK_INTERFACE_REPETITION")));

    /** Whether this feed item is an ad unit, or the post it carries is an ad. */
    static boolean isAdItem(Object item) {
        if (item == null) return false;
        if (isAdUnitType(itemUnitType(item))) return true;
        Object media = itemMedia(item);
        return media != null && isAd(media);
    }

    /** Whether a feed item's unit type is one of the ad kinds. Anything but an enum constant isn't. */
    static boolean isAdUnitType(Object unitType) {
        return unitType instanceof Enum && AD_UNIT_TYPES.contains(((Enum<?>) unitType).name());
    }

    /** The feed unit types for Live Chats cards inserted into the feed (#43). */
    static final Set<String> LIVE_CHAT_UNIT_TYPES =
            Collections.unmodifiableSet(Collections.singleton("LIVE_CHAT_IN_FEED_UNIT"));

    /** Whether this feed item is a Live Chats card. */
    static boolean isLiveChatItem(Object item) {
        return item != null && isLiveChatUnitType(itemUnitType(item));
    }

    /** Whether a feed item's unit type is a Live Chats card. Anything but an enum constant isn't. */
    static boolean isLiveChatUnitType(Object unitType) {
        return unitType instanceof Enum && LIVE_CHAT_UNIT_TYPES.contains(((Enum<?>) unitType).name());
    }

    /** The feed unit types of the trending topic cards Threads puts between posts. */
    static final Set<String> TREND_UNIT_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "TRENDING_TOPICS", "TRENDING_TOPICS_INSPIRATION")));

    /** Whether this feed item is a trending topic card, by its unit type alone. */
    static boolean isTrendItem(Object item) {
        return item != null && isTrendUnitType(itemUnitType(item));
    }

    /** Whether a feed item's unit type is a trending topic kind, matched whole. Anything but an enum constant isn't. */
    static boolean isTrendUnitType(Object unitType) {
        return unitType instanceof Enum && TREND_UNIT_TYPES.contains(((Enum<?>) unitType).name());
    }

    /**
     * The feed item's unit type, an enum constant, or null for an item of another class or one whose
     * type isn't set. The patch writes the read of the item's field in.
     */
    static Object itemUnitType(Object item) {
        return null;
    }

    /**
     * The post a feed item carries ({@code com.instagram.feed.media.Media}), or null for an item
     * that carries none. The patch writes the item class's own getter in.
     */
    static Object itemMedia(Object item) {
        return null;
    }

    /** Threads' own check of whether a post is an ad. The patch writes the call in. */
    static boolean isAd(Object media) {
        return false;
    }

    /**
     * A typed server suggestion card, or the suggested-accounts row Threads builds itself under a
     * post after a follow (its id starts with "suggested_users_chaining_"). Media and
     * unknown/fallback card types never match. The patch writes the check in.
     */
    static boolean isSuggestedUserItem(Object item) {
        return false;
    }

    /**
     * Whether this feed item is a repost Hide reposts takes out: its post holds a reposted post, and
     * [accounts] is empty or holds the post's own author, the person who reposted, by username in
     * lower case. A repost whose author can't be read stays while accounts are listed.
     */
    static boolean isHiddenRepost(Object item, Set<String> accounts) {
        if (item == null) return false;
        Object media = itemMedia(item);
        if (media == null || repostedPost(media) == null) return false;
        if (accounts.isEmpty()) return true;
        String author = postAuthor(media);
        return author != null && accounts.contains(author.toLowerCase(Locale.ROOT));
    }

    /**
     * The post a post reposts, or null for a post that isn't a repost. The patch writes the reads
     * of the post's Threads info, its share info and the share info's reposted post in.
     */
    static Object repostedPost(Object media) {
        return null;
    }

    /** The username of the post's author, or null when it has none. The patch writes the reads in. */
    static String postAuthor(Object media) {
        return null;
    }

    /**
     * The ways a post is found to be made with AI, by Threads' own names: its author said so, someone
     * at Meta set the label, Meta's tools made it, or its file carries a C2PA or IPTC tag or Meta's
     * invisible watermark. The names for a post only edited with AI, for a classifier's guess and for
     * a label taken off aren't here, so those posts stay unless Threads shows a label on them.
     */
    static final Set<String> MADE_WITH_AI = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "SELF_DISCLOSURE_FLOW", "MANUAL_OVERRIDE_LABEL_ON", "AI_CREATED", "C2PA_METADATA", "IPTC_METADATA",
            "META_INVISIBLE_WATERMARK")));

    /** Whether the post this feed item carries is AI-labeled, or the post it reposts, which is the one the feed draws. */
    static boolean isAiLabeledItem(Object item) {
        if (item == null) return false;
        Object media = itemMedia(item);
        if (media == null) return false;
        if (isAiLabeled(media)) return true;
        Object reposted = repostedPost(media);
        return reposted != null && isAiLabeled(reposted);
    }

    /** Whether a post carries an AI label that shows, or was found to be made with AI. */
    private static boolean isAiLabeled(Object media) {
        String label = aiLabelText(media);
        if (label != null && !label.trim().isEmpty()) return true;
        String method = aiDetectionMethod(media);
        return method != null && MADE_WITH_AI.contains(method);
    }

    /**
     * The text of a post's AI label, or null when it has none or the server says not to show it. The
     * patch writes the reads in.
     */
    static String aiLabelText(Object media) {
        return null;
    }

    /** Threads' name for how a post was found to be made with AI, or null when it wasn't. The patch writes the reads in. */
    static String aiDetectionMethod(Object media) {
        return null;
    }

    /**
     * Whether the post this feed item carries holds one of the saved patterns, or the post it
     * reposts, which is the one the feed draws. A repost has no text of its own.
     */
    static boolean isMatchingPost(Object item) {
        if (item == null) return false;
        Object media = itemMedia(item);
        if (media == null) return false;
        if (CommentFilter.matchesSaved(postText(media))) return true;
        Object reposted = repostedPost(media);
        return reposted != null && CommentFilter.matchesSaved(postText(reposted));
    }

    /**
     * What a post says, a line each for its text, caption and link preview address. Filter feed
     * posts writes the reads into {@link CommentFilter}, as Filter comments does.
     */
    static String postText(Object media) {
        return CommentFilter.postText(media);
    }
}
