// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditHooks.java
// Java / Android API 26+ / Runtime bridge for all 30 Reddit X0R features (live toggles, AutoMod, Keyword & NSFW filters)

package app.zaxor.extension.reddit;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class RedditHooks {

    private RedditHooks() {
    }

    // ---- Live feature predicates ----
    public static boolean isRemoveAdsActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.REMOVE_ADS_TELEMETRY);
    }

    public static boolean isOpenLinksDirectlyActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.OPEN_LINKS_DIRECTLY);
    }

    public static boolean isSanitizeShareLinksActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.SANITIZE_SHARE_LINKS);
    }

    public static boolean isDisableScreenshotBannerActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.DISABLE_SCREENSHOT_BANNER);
    }

    public static boolean isDisableQuicActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.DISABLE_QUIC);
    }

    public static boolean filterQuicEnabled(boolean requested) {
        return isDisableQuicActive() ? false : requested;
    }

    public static boolean isBlockNsfwActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.BLOCK_NSFW_CONTENT);
    }

    public static boolean isHideRelatedPostsActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_RELATED_POSTS);
    }

    public static boolean isHideVideosForYouActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_VIDEOS_FOR_YOU);
    }

    public static boolean isHideViewCountsActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_VIEW_COUNTS);
    }

    public static boolean isHideAwardsActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_AWARDS);
    }

    public static boolean isHideCrosspostActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_CROSSPOST);
    }

    public static boolean isHideScoresActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_SCORES);
    }

    public static boolean isHideShareCountActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_SHARE_COUNT);
    }

    public static boolean isHideCommunityBadgesActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_COMMUNITY_BADGES);
    }

    public static boolean isHideUserFlairsActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_USER_FLAIRS);
    }

    public static boolean isHideCommunityHighlightsActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_COMMUNITY_HIGHLIGHTS);
    }

    public static boolean isHideCommunityMenuBadgeActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_COMMUNITY_MENU_BADGE);
    }

    public static boolean isHideAnswersAndAskActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.HIDE_ANSWERS_AND_ASK);
    }

    public static boolean isDisableBottomNavAutoHideActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.DISABLE_BOTTOM_NAV_AUTOHIDE);
    }

    public static boolean isDisableHomeRedirectActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.DISABLE_HOME_REDIRECT);
    }

    public static boolean isEnableGuestModeActive() {
        return RedditSettings.isFeatureActive(RedditPatchFeature.ENABLE_GUEST_MODE);
    }

    // ---- Field-override live filters (preserve original value when feature toggled off) ----
    public static boolean filterHideAwardsBool(boolean orig) {
        return isHideAwardsActive() ? false : orig;
    }

    public static boolean filterHideCrosspostBool(boolean orig) {
        return isHideCrosspostActive() ? false : orig;
    }

    public static boolean filterHideScoresBool(boolean orig) {
        return isHideScoresActive() ? true : orig;
    }

    public static int filterHideScoresInt(int orig) {
        return isHideScoresActive() ? 0 : orig;
    }

    public static Object filterHideScoresObj(Object orig) {
        return isHideScoresActive() ? null : orig;
    }

    public static Object filterHideCommunityBadgesObj(Object orig) {
        return isHideCommunityBadgesActive() ? null : orig;
    }

    public static boolean filterOpenLinksDirectlyBool(boolean orig) {
        return isOpenLinksDirectlyActive() ? false : orig;
    }

    public static Object filterOpenLinksDirectlyObj(Object orig) {
        return isOpenLinksDirectlyActive() ? null : orig;
    }

    public static Object filterHideShareCountObj(Object orig) {
        return isHideShareCountActive() ? null : orig;
    }

    public static Object filterHideViewCountsObj(Object orig) {
        return isHideViewCountsActive() ? null : orig;
    }

    public static Object filterHideUserFlairsObj(Object orig) {
        return isHideUserFlairsActive() ? null : orig;
    }

    public static Object filterHideCommunityHighlightsObj(Object orig) {
        return isHideCommunityHighlightsActive() ? null : orig;
    }

    public static boolean filterCommunityMenuBadgeBool(boolean orig) {
        return isHideCommunityMenuBadgeActive() ? false : orig;
    }

    // ---- AutoModerator & Bot Comment Filter (bridges filled at patch time, GPL-3.0 credit: bin0culars) ----
    private static boolean isComment(Object item) {
        return false;
    }

    private static String authorOf(Object comment) {
        return null;
    }

    private static int depthOf(Object item) {
        return 0;
    }

    private static void collapse(Object comment, boolean collapsed) {
    }

    private static Object accountTypeOf(Object comment) {
        return null;
    }

    private static Object appAccountType() {
        return null;
    }

    private static boolean isStickied(Object comment) {
        return false;
    }

    private static ArrayList<?> treeComments(Object tree) {
        return null;
    }

    public static boolean shouldFilterBotOrSticky(String author, boolean isAppBot, boolean stickied) {
        if (stickied || isAppBot) return true;
        if (author == null) return false;
        String lower = author.trim().toLowerCase(Locale.ROOT);
        return "automoderator".equals(lower) || lower.endsWith("bot") && (lower.contains("mod") || lower.contains("remindme"));
    }

    private static boolean isTargetComment(Object item) {
        try {
            if (!isComment(item)) return false;
            String author = authorOf(item);
            Object type = accountTypeOf(item);
            Object appType = appAccountType();
            boolean isAppBot = (type != null && appType != null && type.equals(appType));
            boolean stickied = isStickied(item);
            return shouldFilterBotOrSticky(author, isAppBot, stickied);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static List<?> filterComments(List<?> comments) {
        if (comments == null || comments.isEmpty()) return comments;
        if (!RedditSettings.isFeatureActive(RedditPatchFeature.AUTOMOD_COMMENTS)) return comments;
        String mode = RedditSettings.getAutoModMode();
        if ("off".equals(mode)) return comments;

        try {
            if ("collapse".equals(mode)) {
                for (Object item : comments) {
                    if (isTargetComment(item)) {
                        collapse(item, true);
                    }
                }
                return comments;
            }
            // Hide mode: drop matching comment and its deeper reply subtree
            List<Object> kept = new ArrayList<>(comments.size());
            int hideBelowDepth = -1;
            for (Object item : comments) {
                int depth = depthOf(item);
                if (hideBelowDepth >= 0) {
                    if (depth > hideBelowDepth) continue;
                    hideBelowDepth = -1;
                }
                if (isTargetComment(item)) {
                    hideBelowDepth = depth;
                    continue;
                }
                kept.add(item);
            }
            return kept;
        } catch (Throwable ignored) {
            return comments;
        }
    }

    public static List<?> filterTrees(List<?> trees) {
        if (trees == null || trees.isEmpty()) return trees;
        if (!RedditSettings.isFeatureActive(RedditPatchFeature.AUTOMOD_COMMENTS)) return trees;
        String mode = RedditSettings.getAutoModMode();
        if ("off".equals(mode)) return trees;

        try {
            List<Object> keptTrees = new ArrayList<>(trees.size());
            for (Object tree : trees) {
                ArrayList<?> comments = treeComments(tree);
                if (comments == null || comments.isEmpty()) {
                    keptTrees.add(tree);
                    continue;
                }
                if ("collapse".equals(mode)) {
                    for (Object item : comments) {
                        if (isTargetComment(item)) collapse(item, true);
                    }
                    keptTrees.add(tree);
                } else {
                    if (isTargetComment(comments.get(0))) {
                        continue; // drop entire bot/sticky tree
                    }
                    keptTrees.add(tree);
                }
            }
            return keptTrees;
        } catch (Throwable ignored) {
            return trees;
        }
    }

    // ---- Keyword / Subreddit / Author & NSFW Feed Filter ----
    public static boolean matchesContentFilter(
            String title,
            String subreddit,
            String author,
            boolean isNsfw,
            boolean blockNsfw,
            List<String> keywords,
            List<String> subreddits,
            List<String> authors
    ) {
        if (blockNsfw && isNsfw) return true;
        if (subreddit != null && !subreddits.isEmpty()) {
            String sub = subreddit.trim().toLowerCase(Locale.ROOT);
            if (sub.startsWith("r/")) sub = sub.substring(2);
            if (subreddits.contains(sub)) return true;
        }
        if (author != null && !authors.isEmpty()) {
            String auth = author.trim().toLowerCase(Locale.ROOT);
            if (auth.startsWith("u/")) auth = auth.substring(2);
            if (authors.contains(auth)) return true;
        }
        if (title != null && !keywords.isEmpty()) {
            String lowerTitle = title.toLowerCase(Locale.ROOT);
            for (String kw : keywords) {
                if (!kw.isEmpty() && lowerTitle.contains(kw)) return true;
            }
        }
        return false;
    }

    public static List<?> filterFeedList(List<?> items) {
        if (items == null || items.isEmpty()) return items;
        boolean blockNsfw = isBlockNsfwActive();
        boolean kwActive = RedditSettings.isFeatureActive(RedditPatchFeature.KEYWORD_CONTENT_FILTER);
        if (!blockNsfw && !kwActive) return items;

        List<String> keywords = kwActive ? RedditSettings.parseTokens(RedditSettings.getBlockedKeywordsCsv()) : java.util.Collections.emptyList();
        List<String> subreddits = kwActive ? RedditSettings.parseTokens(RedditSettings.getBlockedSubredditsCsv()) : java.util.Collections.emptyList();
        List<String> authors = kwActive ? RedditSettings.parseTokens(RedditSettings.getBlockedAuthorsCsv()) : java.util.Collections.emptyList();
        if (!blockNsfw && keywords.isEmpty() && subreddits.isEmpty() && authors.isEmpty()) {
            return items;
        }

        try {
            List<Object> kept = new ArrayList<>(items.size());
            for (Object item : items) {
                if (item == null) continue;
                if (shouldDropFeedItem(item, blockNsfw, keywords, subreddits, authors)) continue;
                kept.add(item);
            }
            return kept;
        } catch (Throwable ignored) {
            return items;
        }
    }

    private static boolean shouldDropFeedItem(
            Object item,
            boolean blockNsfw,
            List<String> keywords,
            List<String> subreddits,
            List<String> authors
    ) {
        String title = invokeStringGetter(item, "getTitle");
        String subreddit = invokeStringGetter(item, "getSubreddit");
        if (subreddit == null) subreddit = invokeStringGetter(item, "getSubredditNamePrefixed");
        String author = invokeStringGetter(item, "getAuthor");
        boolean isNsfw = invokeBooleanGetter(item, "getOver18") || invokeBooleanGetter(item, "isNsfw");
        if (title == null && subreddit == null && author == null && !isNsfw) {
            // Fallback lightweight inspection of data-class toString() for Compose FeedData items
            String repr = item.toString();
            if (repr != null && repr.length() < 4096) {
                String lower = repr.toLowerCase(Locale.ROOT);
                if (blockNsfw && (lower.contains("over18=true") || lower.contains("isnsfw=true") || lower.contains("nsfw=true"))) {
                    return true;
                }
                for (String kw : keywords) {
                    if (lower.contains(kw)) return true;
                }
                for (String sub : subreddits) {
                    if (lower.contains("r/" + sub) || lower.contains("subreddit=" + sub)) return true;
                }
                for (String auth : authors) {
                    if (lower.contains("u/" + auth) || lower.contains("author=" + auth)) return true;
                }
            }
            return false;
        }
        return matchesContentFilter(title, subreddit, author, isNsfw, blockNsfw, keywords, subreddits, authors);
    }

    private static String invokeStringGetter(Object obj, String methodName) {
        try {
            Method m = obj.getClass().getMethod(methodName);
            Object v = m.invoke(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean invokeBooleanGetter(Object obj, String methodName) {
        try {
            Method m = obj.getClass().getMethod(methodName);
            Object v = m.invoke(obj);
            return v instanceof Boolean && (Boolean) v;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
