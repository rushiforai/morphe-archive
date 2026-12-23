package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.CommunityModel;
import app.ra1nify.f4t.extension.twitter.ListModel;
import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.UserModel;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Stock X backend implementation backed exclusively by StockHttpJsonEngine (signed OkHttpClient)
 * and TwitterJsonParser (lossless JSONObject parsing).
 */
public final class StockHarpyBackend implements HarpyBackend.Provider {

    public interface ActiveUserProvider {
        long getActiveUserId();

        boolean isHidePromotedEnabled();
    }

    private static final String ACCOUNT_SETTINGS_URL = "https://api.x.com/1.1/account/settings.json";
    private static final String MUTED_KEYWORDS_LIST_URL =
            "https://api.x.com/1.1/mutes/keywords/list.json";
    private static final String MUTED_KEYWORDS_CREATE_URL =
            "https://api.x.com/1.1/mutes/keywords/create.json";
    private static final String MUTED_KEYWORDS_UPDATE_URL =
            "https://api.x.com/1.1/mutes/keywords/update.json";
    private static final String MUTED_KEYWORDS_DESTROY_URL =
            "https://api.x.com/1.1/mutes/keywords/destroy.json";
    private static final String UPDATE_PROFILE_URL =
            "https://api.x.com/1.1/account/update_profile.json";
    private static final String UPDATE_PROFILE_IMAGE_URL =
            "https://api.x.com/1.1/account/update_profile_image.json";
    private static final String UPDATE_PROFILE_BANNER_URL =
            "https://api.x.com/1.1/account/update_profile_banner.json";
    private static final String REMOVE_PROFILE_BANNER_URL =
            "https://api.x.com/1.1/account/remove_profile_banner.json";
    private static final String POLL_CARD_CREATE_URL =
            "https://caps.twitter.com/v2/cards/create.json";
    private static final String TAG = "F4TStockP0";

    private final ActiveUserProvider env;
    private final BackendServices.TimelineService timelineService;
    private final BackendServices.TweetService tweetService;
    private final BackendServices.UserService userService;
    private final BackendServices.SearchService searchService;
    private final BackendServices.ListService listService;
    private final BackendServices.CommunityService communityService;
    private final BackendServices.ComposeService composeService;
    private final BackendServices.ArticleService articleService;
    private final BackendServices.MediaService mediaService;
    private final BackendServices.AccountSettingsService accountSettingsService;
    private final BackendServices.DmService dmService;

    public StockHarpyBackend(final ActiveUserProvider env,
                             final BackendServices.DmService dmService) {
        this.env = env;
        this.dmService = dmService;
        this.timelineService = new StockTimelineService();
        this.tweetService = new StockTweetService();
        this.userService = new StockUserService();
        this.searchService = new StockSearchService();
        this.listService = new StockListService();
        this.communityService = new StockCommunityService();
        this.composeService = new StockComposeService();
        this.articleService = new StockArticleService();
        this.mediaService = new StockMediaService();
        this.accountSettingsService = new StockAccountSettingsService();
    }

    @Override
    public boolean isReady() {
        return StockUserGraph.isReady() && OperationIdRegistry.registeredCount() > 0;
    }

    @Override
    public BackendServices.TimelineService timelines() {
        return timelineService;
    }

    @Override
    public BackendServices.TweetService tweets() {
        return tweetService;
    }

    @Override
    public BackendServices.UserService users() {
        return userService;
    }

    @Override
    public BackendServices.SearchService search() {
        return searchService;
    }

    @Override
    public BackendServices.ListService lists() {
        return listService;
    }

    @Override
    public BackendServices.CommunityService communities() {
        return communityService;
    }

    @Override
    public BackendServices.ComposeService compose() {
        return composeService;
    }

    @Override
    public BackendServices.ArticleService articles() {
        return articleService;
    }

    @Override
    public BackendServices.MediaService media() {
        return mediaService;
    }

    @Override
    public BackendServices.AccountSettingsService accountSettings() {
        return accountSettingsService;
    }

    @Override
    public BackendServices.DmService dm() {
        return dmService;
    }

    // ---- Timeline Service ----

    private final class StockTimelineService implements BackendServices.TimelineService {

        @Override
        public void fetchTimeline(final BackendServices.TimelineKind kind,
                                  final String targetId,
                                  final String cursor,
                                  final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    String opKey;
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("count", 25);
                        vars.put("autoplay_enabled", true);
                        if (cursor != null && !cursor.isEmpty()) {
                            vars.put("cursor", cursor);
                        }
                        switch (kind) {
                            case HOME_FOR_YOU:
                                opKey = "homeTimeline";
                                break;
                            case HOME_FOLLOWING:
                                // 12.53 HomeTimelineLatest (home_latest_timeline) is the
                                // chronological Following feed; HomeTimeline is For You.
                                opKey = "homeTimelineLatest";
                                break;
                            case BOOKMARKS:
                                opKey = "bookmarks";
                                break;
                            case USER_TWEETS:
                                opKey = "userTweets";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_MEDIA:
                                opKey = "userMedia";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_LIKES:
                                opKey = "userFavorites";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_SUPER_FOLLOWERS:
                                opKey = "userSuperFollowers";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_REPLIES:
                                opKey = "userReplies";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_REPOSTS:
                                opKey = "userReposts";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_HIGHLIGHTS:
                                opKey = "userHighlights";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_ARTICLES:
                                opKey = "userArticles";
                                vars.put("rest_id", targetId);
                                break;
                            case LIST_TIMELINE:
                                opKey = "listTimeline";
                                vars.put("rest_id", targetId);
                                break;
                            case COMMUNITIES_HOME:
                                opKey = "communitiesTimeline";
                                vars.put("count", 30);
                                break;
                            case COMMUNITIES_RANKED:
                                opKey = "rankedCommunitiesTimeline";
                                vars.put("count", 30);
                                break;
                            case COMMUNITIES_EXPLORE:
                                opKey = "exploreCommunitiesTimeline";
                                vars.put("count", 30);
                                if (targetId != null && !targetId.isEmpty()) {
                                    vars.put("topic_id", targetId);
                                }
                                break;
                            case COMMUNITY_DETAIL:
                                opKey = "communityDetailTimeline";
                                vars.put("rest_id", targetId);
                                vars.put("community_timeline_display_location", "Community");
                                vars.put("ranking_mode", "Relevance");
                                vars.put("count", 30);
                                break;
                            case COMMUNITY_MEDIA:
                                opKey = "communityMediaTimeline";
                                vars.put("rest_id", targetId);
                                vars.put("community_timeline_display_location", "Community");
                                vars.put("count", 30);
                                break;
                            case COMMUNITY_SEARCH:
                                opKey = "communityHashtagSearch";
                                vars.put("rest_id", targetId);
                                vars.put("hashtag", new JSONArray());
                                vars.put("timeline_ranking_mode", "Recency");
                                vars.put("count", 30);
                                break;
                            case NOTIFICATIONS_ALL:
                            case NOTIFICATIONS_MENTIONS:
                            case NOTIFICATIONS_PRIORITY:
                            case NOTIFICATIONS_SUPER_FOLLOWERS:
                                opKey = "notificationTimeline";
                                vars.put("userId", String.valueOf(uid));
                                vars.put("notificationTimelineType",
                                        kind == BackendServices.TimelineKind.NOTIFICATIONS_MENTIONS
                                                ? "Mentions"
                                                : kind == BackendServices.TimelineKind.NOTIFICATIONS_PRIORITY
                                                ? "Priority"
                                                : kind == BackendServices.TimelineKind.NOTIFICATIONS_SUPER_FOLLOWERS
                                                ? "SuperFollowers" : "All");
                                break;
                            default:
                                StockHttpJsonEngine.postError(callback,
                                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNSUPPORTED,
                                                "Unsupported timeline kind: " + kind));
                                return;
                        }
                    } catch (Throwable t) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                        return;
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, opKey, vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.PageResult<TweetModel> parsed =
                            TwitterJsonParser.parseTweetPage(res.json, hidePromoted);
                    if (parsed.items.isEmpty() && hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    if (!parsed.items.isEmpty()) {
                        TweetModel first = parsed.items.get(0);
                        Log.d(TAG, "timeline kind=" + kind + " first reply=" + first.replyCount
                                + " retweet=" + first.retweetCount + " like=" + first.likeCount);
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchConversation(final long tweetId,
                                      final String cursor,
                                      final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("postId", String.valueOf(tweetId));
                        vars.put("ranking_mode", "Relevance");
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "conversation", vars);
                    int bodyLen = res.rawBody != null ? res.rawBody.length() : 0;
                    if (!res.ok) {
                        Log.w(TAG, "conversation http=" + res.code + " err=" + res.error
                                + " url=" + res.url + " bodyLen=" + bodyLen);
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.PageResult<TweetModel> page =
                            TwitterJsonParser.parseTweetPage(res.json, hidePromoted);
                    Log.i(TAG, "conversation ok http=" + res.code
                            + " items=" + page.items.size() + " bodyLen=" + bodyLen);
                    StockHttpJsonEngine.postSuccess(callback, page);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }
    }

    // ---- Tweet Service ----

    private final class StockTweetService implements BackendServices.TweetService {

        @Override
        public void setLiked(long tweetId, boolean liked, BackendTypes.Callback<Boolean> callback) {
            runTweetMutation(liked ? "favorite" : "unfavorite", tweetId, callback);
        }

        @Override
        public void setRetweeted(long tweetId, boolean retweeted, BackendTypes.Callback<Boolean> callback) {
            runTweetMutation(retweeted ? "createRepost" : "deleteRepost", tweetId, callback);
        }

        @Override
        public void setBookmarked(long tweetId, boolean bookmarked, BackendTypes.Callback<Boolean> callback) {
            runTweetMutation(bookmarked ? "bookmarkAdd" : "bookmarkRemove", tweetId, callback);
        }

        @Override
        public void deleteTweet(long tweetId, BackendTypes.Callback<Boolean> callback) {
            runTweetMutation("deletePost", tweetId, callback);
        }

        private void runTweetMutation(final String opKey, final long tweetId,
                                      final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("tweet_id", String.valueOf(tweetId));
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                    if (!res.ok || hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void translateTweet(final long tweetId,
                                   final String destinationLang,
                                   final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("tweet_id", String.valueOf(tweetId));
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "translatePost", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.TranslationResult tr = TwitterJsonParser.parseTranslation(res.json);
                    if (tr == null) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND, "empty translation"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, tr);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchReposters(final long tweetId,
                                   final String cursor,
                                   final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("postId", String.valueOf(tweetId));
                        vars.put("count", 25);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "reposters", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, TwitterJsonParser.parseUserPage(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchLikers(final long tweetId,
                                final String cursor,
                                final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("postId", String.valueOf(tweetId));
                        vars.put("count", 25);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "likers", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, TwitterJsonParser.parseUserPage(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void translateText(final String text, final String destinationLang,
                                  final BackendTypes.Callback<BackendTypes.TranslationResult> callback) {
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    BackendTypes.TranslationResult tr =
                            translateTextViaGoogle(text, destinationLang);
                    if (tr == null) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        "translation unavailable"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, tr);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }
    }

    // ---- User Service ----

    private final class StockUserService implements BackendServices.UserService {

        @Override
        public void fetchByScreenName(final String screenName,
                                      final BackendTypes.Callback<UserModel> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    String clean = screenName != null ? screenName.trim() : "";
                    if (clean.startsWith("@")) clean = clean.substring(1);
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("screen_name", clean);
                        vars.put("include_profile_info", true);
                        vars.put("include_can_pay", false);
                        vars.put("include_work_experience", false);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "userByScreenName", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    JSONObject data = res.json.optJSONObject("data");
                    UserModel user = TwitterJsonParser.parseUser(data != null ? data.optJSONObject("user_result") : null);
                    if (user == null) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND, "user not found"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, user);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchByUserId(final String userId,
                                  final BackendTypes.Callback<UserModel> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        JSONArray ids = new JSONArray();
                        ids.put(userId != null ? userId : "");
                        vars.put("ids", ids);
                        vars.put("include_profile_info", true);
                        vars.put("include_can_pay", false);
                        vars.put("include_work_experience", false);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "userProfilesByIds", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<UserModel> users = TwitterJsonParser.parseUsersByRestIds(res.json);
                    if (users.isEmpty()) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND, "user not found"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, users.get(0));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void setFollowing(String userId, boolean follow, BackendTypes.Callback<Boolean> callback) {
            runUserMutation(follow ? "followUser" : "unfollowUser", userId, callback);
        }

        @Override
        public void setMuting(String userId, boolean mute, BackendTypes.Callback<Boolean> callback) {
            runUserMutation(mute ? "muteUser" : "unmuteUser", userId, callback);
        }

        @Override
        public void setBlocking(String userId, boolean block, BackendTypes.Callback<Boolean> callback) {
            runUserMutation(block ? "blockUser" : "unblockUser", userId, callback);
        }

        private void runUserMutation(final String opKey, final String targetUserId,
                                     final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("target_user_id", targetUserId);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                    if (!res.ok || hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchConnections(final String screenName,
                                     final BackendServices.ConnectionKind kind,
                                     final String cursor,
                                     final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    String clean = screenName != null ? screenName.trim() : "";
                    if (clean.startsWith("@")) clean = clean.substring(1);
                    if (clean.isEmpty()) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND,
                                        "Missing screen_name for connections"));
                        return;
                    }
                    String initialPage;
                    String targetSegmentId;
                    switch (kind) {
                        case FOLLOWERS:
                            initialPage = "Followers";
                            targetSegmentId = "followers";
                            break;
                        case FOLLOWERS_YOU_FOLLOW:
                            initialPage = "FollowersYouFollow";
                            targetSegmentId = "followers_you_follow";
                            break;
                        case VERIFIED_FOLLOWERS:
                            initialPage = "VerifiedFollowers";
                            targetSegmentId = "verified_followers";
                            break;
                        case SUBSCRIBERS:
                            initialPage = "Subscribers";
                            targetSegmentId = "subscribers";
                            break;
                        case SUBSCRIPTIONS:
                            initialPage = "Subscriptions";
                            targetSegmentId = "subscriptions";
                            break;
                        default:
                            initialPage = "Following";
                            targetSegmentId = "following";
                            break;
                    }
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("screen_name", clean);
                        vars.put("initial_page", initialPage);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "profileConnections", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    // Extract the inner timeline.id for the matching segment tab in UrpPageFragment.
                    String timelineId = extractConnectionTimelineId(res.json, targetSegmentId);
                    if (timelineId.isEmpty()) {
                        if (hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        } else {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND,
                                            "connection segment not found: " + targetSegmentId));
                        }
                        return;
                    }
                    JSONObject tlVars = new JSONObject();
                    try {
                        tlVars.put("timelineId", timelineId);
                        tlVars.put("count", 25);
                        if (cursor != null && !cursor.isEmpty()) tlVars.put("cursor", cursor);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult tlRes =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "timelineById", tlVars);
                    if (!tlRes.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(tlRes));
                        return;
                    }
                    BackendTypes.PageResult<UserModel> parsed = TwitterJsonParser.parseUserPage(tlRes.json);
                    if (parsed.items.isEmpty() && hasGraphqlErrors(tlRes.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(tlRes));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchBlockedUsers(final String cursor,
                                      final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            fetchModerationUsers("blockedUsers", cursor, callback);
        }

        @Override
        public void fetchMutedUsers(final String cursor,
                                    final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            fetchModerationUsers("mutedUsers", cursor, callback);
        }

        private void fetchModerationUsers(final String opKey, final String cursor,
                                          final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        try {
                            vars.put("count", 25);
                            vars.put("autoplay_enabled", true);
                            if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        } catch (Throwable ignored) {
                        }
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, opKey, vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<UserModel> page = TwitterJsonParser.parseUserPage(res.json);
                        if (page.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, page);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchConnectionTabs(final String screenName,
                                         final BackendTypes.Callback<List<BackendTypes.ConnectionTab>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        String clean = screenName != null ? screenName.trim() : "";
                        if (clean.startsWith("@")) clean = clean.substring(1);
                        if (clean.isEmpty()) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND,
                                            "Missing screen_name for connection tabs"));
                            return;
                        }
                        JSONObject vars = new JSONObject();
                        putVar(vars, "screen_name", clean);
                        putVar(vars, "initial_page", "Following");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "profileConnections", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        if (hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        List<BackendTypes.ConnectionTab> tabs =
                                TwitterJsonParser.parseConnectionTabs(res.json);
                        Log.d(TAG, "connectionTabs count=" + tabs.size());
                        StockHttpJsonEngine.postSuccess(callback, tabs);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchAboutProfile(final String screenName,
                                      final BackendTypes.Callback<BackendTypes.AboutProfile> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        String clean = screenName != null ? screenName.trim() : "";
                        if (clean.startsWith("@")) clean = clean.substring(1);
                        if (clean.isEmpty()) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND,
                                            "Missing screen_name for about profile"));
                            return;
                        }
                        JSONObject vars = new JSONObject();
                        putVar(vars, "screen_name", clean);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "aboutProfile", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        if (hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.AboutProfile profile = TwitterJsonParser.parseAboutProfile(res.json);
                        if (profile == null) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND,
                                            "about profile not found"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, profile);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchFollowRequests(final String cursor,
                                        final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        putVar(vars, "count", 30);
                        if (cursor != null && !cursor.isEmpty()) putVar(vars, "cursor", cursor);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "incomingFollowRequests", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<UserModel> page =
                                TwitterJsonParser.parseUserPage(res.json);
                        if (page.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, page);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void acceptFollowRequest(String userId, BackendTypes.Callback<Boolean> callback) {
            runFollowRequestMutation("acceptFollowRequest", "user_id",
                    "accept_follow_request", userId, callback);
        }

        @Override
        public void denyFollowRequest(String userId, BackendTypes.Callback<Boolean> callback) {
            runFollowRequestMutation("denyFollowRequest", "user_id",
                    "deny_follow_request", userId, callback);
        }

        @Override
        public void cancelFollowRequest(String userId, BackendTypes.Callback<Boolean> callback) {
            runFollowRequestMutation("cancelFollowRequest", "target_user_id",
                    "cancel_follow_request", userId, callback);
        }

        private void runFollowRequestMutation(final String opKey, final String varName,
                                              final String dataField, final String userId,
                                              final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        putVar(vars, varName, userId != null ? userId : "");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                        JSONObject union = data != null ? data.optJSONObject(dataField) : null;
                        if (union == null && data != null) {
                            union = data.optJSONObject("result");
                        }
                        if (union == null) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                            opKey + " returned no result"));
                            return;
                        }
                        String typename = jsonString(union, "__typename");
                        if (typename.contains("Success")) {
                            StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                            return;
                        }
                        String reason = firstNonEmpty(
                                jsonString(union, "accept_follow_request_success_reason"),
                                jsonString(union, "deny_follow_request_success_reason"),
                                jsonString(union, "accept_follow_request_failed_reason"),
                                jsonString(union, "deny_follow_request_failed_reason"),
                                jsonString(union, "accept_follow_request_invalid_request_reason"),
                                jsonString(union, "deny_follow_request_invalid_request_reason"),
                                jsonString(union, "cancel_follow_request_invalid_request_reason"));
                        StringBuilder msg = new StringBuilder(opKey).append(" failed");
                        if (!typename.isEmpty()) msg.append(": ").append(typename);
                        if (!reason.isEmpty()) msg.append(" (").append(reason).append(")");
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, msg.toString()));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchMutedKeywords(final BackendTypes.Callback<List<BackendTypes.MutedKeyword>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeRestGetSigned(uid, MUTED_KEYWORDS_LIST_URL);
                        if (!isRestSuccess(res)) {
                            StockHttpJsonEngine.postError(callback, toRestBackendError(res));
                            return;
                        }
                        String raw = res.rawBody != null
                                ? res.rawBody : (res.json != null ? res.json.toString() : null);
                        List<BackendTypes.MutedKeyword> items =
                                TwitterJsonParser.parseMutedKeywords(raw);
                        StockHttpJsonEngine.postSuccess(callback, items);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void createMutedKeyword(final String keyword, final String muteSurfaces,
                                       final String muteOptions, final String duration,
                                       final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            final Map<String, String> params = new HashMap<>();
            params.put("keyword", keyword != null ? keyword : "");
            params.put("mute_surfaces", muteSurfaces != null ? muteSurfaces : "");
            params.put("mute_options", muteOptions != null ? muteOptions : "");
            params.put("duration", duration != null ? duration : "");
            runRestFormPost(uid, MUTED_KEYWORDS_CREATE_URL, params, callback);
        }

        @Override
        public void updateMutedKeyword(final String id, final String muteSurfaces,
                                       final String muteOptions, final String validFrom,
                                       final String duration,
                                       final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            final Map<String, String> params = new HashMap<>();
            params.put("id", id != null ? id : "");
            params.put("mute_surfaces", muteSurfaces != null ? muteSurfaces : "");
            params.put("mute_options", muteOptions != null ? muteOptions : "");
            params.put("valid_from", validFrom != null ? validFrom : "");
            params.put("duration", duration != null ? duration : "");
            runRestFormPost(uid, MUTED_KEYWORDS_UPDATE_URL, params, callback);
        }

        @Override
        public void deleteMutedKeyword(final String id, final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            final Map<String, String> params = new HashMap<>();
            params.put("ids", id != null ? id : "");
            runRestFormPost(uid, MUTED_KEYWORDS_DESTROY_URL, params, callback);
        }

        @Override
        public void updateProfile(final String name, final String description,
                                  final String location, final String url,
                                  final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            final Map<String, String> params = new HashMap<>();
            if (name != null) params.put("name", name);
            if (description != null) params.put("description", description);
            if (location != null) params.put("location", location);
            if (url != null) params.put("url", url);
            runRestFormPost(uid, UPDATE_PROFILE_URL, params, callback);
        }

        @Override
        public void updateProfileImage(final File imageFile,
                                       final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            runRestMultipartPost(uid, UPDATE_PROFILE_IMAGE_URL, "image", "image.jpg",
                    imageFile, callback);
        }

        @Override
        public void updateProfileBanner(final File bannerFile,
                                        final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            runRestMultipartPost(uid, UPDATE_PROFILE_BANNER_URL, "banner", "banner.jpg",
                    bannerFile, callback);
        }

        @Override
        public void removeProfileBanner(final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            runRestFormPost(uid, REMOVE_PROFILE_BANNER_URL,
                    new HashMap<String, String>(), callback);
        }
    }

    // ---- Search Service ----

    private final class StockSearchService implements BackendServices.SearchService {

        @Override
        public void searchTweets(final String query,
                                 final BackendServices.SearchProduct product,
                                 final String cursor,
                                 final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = buildSearchVars(query, product, cursor);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "search", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseTweetPage(res.json, hidePromoted));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void searchUsers(final String query,
                                final String cursor,
                                final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = buildSearchVars(query, BackendServices.SearchProduct.PEOPLE, cursor);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "search", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, TwitterJsonParser.parseUserPage(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void searchBookmarks(final String query, final String cursor,
                                    final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        try {
                            vars.put("query", query != null ? query : "");
                            vars.put("count", 25);
                            if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        } catch (Throwable ignored) {
                        }
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "bookmarksSearch", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback,
                                TwitterJsonParser.parseTweetPage(res.json, hidePromoted));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        private void fetchWorldwideTrends(final BackendTypes.Callback<List<BackendTypes.TrendItem>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "explore", new JSONObject());
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    // The Explore fragment (12.53) only selects page_body timeline ids,
                    // not trend entries; those arrive via TimelineByIdQuery per segment.
                    List<BackendTypes.TrendItem> trends = TwitterJsonParser.parseTrends(res.json);
                    if (trends.isEmpty()) {
                        java.util.Set<String> seenIds = new java.util.HashSet<>();
                        java.util.Set<String> seenNames = new java.util.HashSet<>();
                        for (String timelineId : extractAllTimelineIds(res.json)) {
                            if (trends.size() > 0 && seenIds.size() >= 6) break;
                            JSONObject tlVars = new JSONObject();
                            try {
                                tlVars.put("timelineId", timelineId);
                                tlVars.put("count", 25);
                            } catch (Throwable ignored) {
                            }
                            StockHttpJsonEngine.HttpJsonResult tlRes =
                                    StockHttpJsonEngine.executeGraphqlPostRead(uid, "timelineById", tlVars);
                            if (!tlRes.ok) continue;
                            seenIds.add(timelineId);
                            for (BackendTypes.TrendItem item : TwitterJsonParser.parseTrends(tlRes.json)) {
                                String key = item.name != null
                                        ? item.name.toLowerCase(java.util.Locale.ROOT) : "";
                                if (seenNames.add(key)) trends.add(item);
                            }
                            if (seenIds.size() >= 6) break;
                        }
                    }
                    StockHttpJsonEngine.postSuccess(callback, trends);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchTrendsByWoeid(final int woeid,
                                       final BackendTypes.Callback<List<BackendTypes.TrendItem>> callback) {
            if (woeid == 1) {
                fetchWorldwideTrends(callback);
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    String url = "https://api.x.com/1.1/trends/place.json?id=" + woeid;
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestGet(uid, url);
                    // Top-level array responses parse to a null JSONObject in the
                    // engine but carry the body; judge success by the HTTP code.
                    if (res.code < 200 || res.code >= 300 || res.rawBody == null) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parsePlaceTrends(res.rawBody));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void suggestTypeahead(final String query, final int count,
                                     final BackendTypes.Callback<List<BackendTypes.SearchSuggestion>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        String clean = query != null ? query : "";
                        if (clean.trim().isEmpty()) {
                            StockHttpJsonEngine.postSuccess(callback,
                                    new java.util.ArrayList<BackendTypes.SearchSuggestion>());
                            return;
                        }
                        JSONObject vars = new JSONObject();
                        putVar(vars, "query", clean);
                        putVar(vars, "max_count", count);
                        putVar(vars, "include_profile_info", false);
                        putVar(vars, "include_can_pay", false);
                        putVar(vars, "include_work_experience", false);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "searchTypeahead", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        List<BackendTypes.SearchSuggestion> suggestions =
                                TwitterJsonParser.parseSearchSuggestions(res.json);
                        if (suggestions.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, suggestions);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchExploreTabs(
                final BackendTypes.Callback<List<app.ra1nify.f4t.extension.twitter.backend.ExploreTypes.ExploreTab>> callback) {
            StockExploreService.fetchTabs(env, callback);
        }

        @Override
        public void fetchExploreTimeline(
                final String timelineId, final String cursor,
                final BackendTypes.Callback<app.ra1nify.f4t.extension.twitter.backend.ExploreTypes.ExploreFeed> callback) {
            StockExploreService.fetchTimeline(env, timelineId, cursor, callback);
        }

        private JSONObject buildSearchVars(String query, BackendServices.SearchProduct product, String cursor) {
            JSONObject vars = new JSONObject();
            String type = "Latest";
            if (product == BackendServices.SearchProduct.TOP) type = "Top";
            else if (product == BackendServices.SearchProduct.PEOPLE) type = "People";
            else if (product == BackendServices.SearchProduct.MEDIA) type = "Media";
            try {
                vars.put("query", query != null ? query : "");
                vars.put("timeline_type", type);
                vars.put("query_source", "typed_query");
                vars.put("count", 25);
                if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
            } catch (Throwable ignored) {
            }
            return vars;
        }
    }

    // ---- List Service ----

    private final class StockCommunityService implements BackendServices.CommunityService {

        @Override
        public void fetchJoined(final String cursor,
                                final BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("user_id", String.valueOf(uid));
                        vars.put("count", 40);
                        if (cursor != null && !cursor.isEmpty()) {
                            vars.put("cursor", cursor);
                        }
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "joinedCommunities", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<CommunityModel> parsed =
                                TwitterJsonParser.parseCommunityPage(res.json);
                        if (parsed.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchJoined communities failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchById(final String communityId,
                              final BackendTypes.Callback<CommunityModel> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (communityId == null || communityId.trim().isEmpty()) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND, "empty community id"));
                            return;
                        }
                        JSONObject vars = new JSONObject();
                        vars.put("community_rest_id", communityId.trim());
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "communityById", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        CommunityModel parsed = TwitterJsonParser.parseCommunity(res.json);
                        if (parsed == null) {
                            StockHttpJsonEngine.postError(callback, hasGraphqlErrors(res.json)
                                    ? StockHttpJsonEngine.toBackendError(res)
                                    : BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND,
                                            "community not found"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchCommunityById failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchTimeline(final String communityId,
                                  final BackendServices.CommunityRankingMode ranking,
                                  final BackendServices.CommunityTimeFilter timeFilter,
                                  final String cursor,
                                  final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("rest_id", communityId != null ? communityId.trim() : "");
                        vars.put("community_timeline_display_location", "Community");
                        vars.put("ranking_mode", rankingModeString(ranking));
                        String tf = timeFilterString(timeFilter);
                        if (tf != null) vars.put("time_filter", tf);
                        vars.put("count", 30);
                        vars.put("autoplay_enabled", true);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "communityDetailTimeline", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<TweetModel> parsed =
                                TwitterJsonParser.parseTweetPage(res.json, hidePromoted);
                        if (parsed.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchCommunityTimeline failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchMedia(final String communityId, final String cursor,
                               final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("rest_id", communityId != null ? communityId.trim() : "");
                        vars.put("community_timeline_display_location", "Community");
                        vars.put("count", 30);
                        vars.put("autoplay_enabled", true);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "communityMediaTimeline", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<TweetModel> parsed =
                                TwitterJsonParser.parseTweetPage(res.json, hidePromoted);
                        if (parsed.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchCommunityMedia failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void searchCommunities(final String query, final String cursor,
                                      final BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("query", query != null ? query.trim() : "");
                        vars.put("count", 25);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "communitiesSearch", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<CommunityModel> parsed =
                                TwitterJsonParser.parseCommunityPage(res.json);
                        if (parsed.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "searchCommunities failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void searchPosts(final String communityId, final String query,
                                final List<String> hashtags,
                                final BackendServices.CommunityRankingMode ranking,
                                final String cursor,
                                final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("rest_id", communityId != null ? communityId.trim() : "");
                        JSONArray tags = new JSONArray();
                        if (hashtags != null) {
                            for (String h : hashtags) {
                                if (h != null && !h.trim().isEmpty()) {
                                    String clean = h.trim();
                                    if (clean.startsWith("#")) clean = clean.substring(1);
                                    if (!clean.isEmpty()) tags.put(clean);
                                }
                            }
                        }
                        vars.put("hashtag", tags);
                        if (query != null && !query.trim().isEmpty()) {
                            vars.put("query_string", query.trim());
                        }
                        vars.put("timeline_ranking_mode", rankingModeString(ranking));
                        vars.put("count", 30);
                        vars.put("autoplay_enabled", true);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "communityHashtagSearch", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<TweetModel> parsed =
                                TwitterJsonParser.parseTweetPage(res.json, hidePromoted);
                        if (parsed.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "searchCommunityPosts failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchTopics(final BackendTypes.Callback<List<CommunityModel.Topic>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "communityTopics", new JSONObject());
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        List<CommunityModel.Topic> topics =
                                TwitterJsonParser.parseCommunityTopics(res.json);
                        if (topics.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, topics);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchCommunityTopics failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchPopularByTopic(final String topicId, final String cursor,
                                        final BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("topicId", topicId != null ? topicId.trim() : "");
                        vars.put("count", 25);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "popularCommunitiesByTopic", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<CommunityModel> parsed =
                                TwitterJsonParser.parseCommunityPage(res.json);
                        if (parsed.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchPopularCommunitiesByTopic failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void join(final String communityId,
                         final BackendTypes.Callback<CommunityModel> callback) {
            mutateMembership("joinCommunity", communityId, callback);
        }

        @Override
        public void leave(final String communityId,
                          final BackendTypes.Callback<CommunityModel> callback) {
            mutateMembership("leaveCommunity", communityId, callback);
        }

        private void mutateMembership(final String opKey, final String communityId,
                                      final BackendTypes.Callback<CommunityModel> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("community_id", communityId != null ? communityId.trim() : "");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        CommunityModel parsed = TwitterJsonParser.parseCommunity(res.json);
                        if (parsed == null) {
                            StockHttpJsonEngine.postError(callback, hasGraphqlErrors(res.json)
                                    ? StockHttpJsonEngine.toBackendError(res)
                                    : BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            opKey + " returned no community"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, parsed);
                    } catch (Throwable t) {
                        Log.w(TAG, opKey + " failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        private String rankingModeString(BackendServices.CommunityRankingMode mode) {
            if (mode == BackendServices.CommunityRankingMode.RECENCY) return "Recency";
            if (mode == BackendServices.CommunityRankingMode.LIKES) return "Likes";
            return "Relevance";
        }

        private String timeFilterString(BackendServices.CommunityTimeFilter filter) {
            if (filter == null || filter == BackendServices.CommunityTimeFilter.ALL) return null;
            if (filter == BackendServices.CommunityTimeFilter.DAY) return "Day";
            if (filter == BackendServices.CommunityTimeFilter.WEEK) return "Week";
            if (filter == BackendServices.CommunityTimeFilter.MONTH) return "Month";
            if (filter == BackendServices.CommunityTimeFilter.YEAR) return "Year";
            return null;
        }
    }

    private final class StockListService implements BackendServices.ListService {

        @Override
        public void fetchListById(final String listId,
                                  final BackendTypes.Callback<ListModel> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("rest_id", listId != null ? listId : "");
                        vars.put("include_list_details", true);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "listById", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                    ListModel list = TwitterJsonParser.parseListObject(
                            data != null ? data.optJSONObject("list") : null);
                    if (list == null) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND, "list not found"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, list);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchSubscribedLists(final String cursor,
                                         final BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback) {
            fetchSubscribedListsForUser(String.valueOf(env.getActiveUserId()), cursor, callback);
        }

        @Override
        public void fetchSubscribedListsForUser(final String userId, final String cursor,
                                                final BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "userId", userId != null ? userId : String.valueOf(env.getActiveUserId()));
            putVar(vars, "count", 50);
            if (cursor != null && !cursor.isEmpty()) putVar(vars, "cursor", cursor);
            runListRead("subscribedLists", vars, callback);
        }

        @Override
        public void fetchListManagement(final String cursor,
                                        final BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback) {
            JSONObject vars = buildListTimelineVars(cursor);
            runListRead("listManagement", vars, callback);
        }

        @Override
        public void fetchSuggestedLists(final String cursor,
                                        final BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback) {
            JSONObject vars = buildListTimelineVars(cursor);
            runListRead("suggestedLists", vars, callback);
        }

        private JSONObject buildListTimelineVars(String cursor) {
            JSONObject vars = new JSONObject();
            long activeUid = env.getActiveUserId();
            putVar(vars, "count", 25);
            putVar(vars, "isMemberTargetUserId", String.valueOf(activeUid));
            putVar(vars, "autoplay_enabled", true);
            putVar(vars, "include_list_details", true);
            if (cursor != null && !cursor.isEmpty()) putVar(vars, "cursor", cursor);
            return vars;
        }

        private void runListRead(final String opKey, final JSONObject vars,
                                 final BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, opKey, vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<ListModel> page =
                                TwitterJsonParser.parseListPage(res.json);
                        if (page.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, page);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        private void runUserRead(final String opKey, final JSONObject vars,
                                 final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, opKey, vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<UserModel> page =
                                TwitterJsonParser.parseUserPage(res.json);
                        if (page.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, page);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchListSubscribers(final String listId, final String cursor,
                                         final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "rest_id", listId != null ? listId : "");
            putVar(vars, "count", 25);
            putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
            if (cursor != null && !cursor.isEmpty()) putVar(vars, "cursor", cursor);
            runUserRead("listSubscribers", vars, callback);
        }

        @Override
        public void fetchListMemberships(final String userId, final String cursor,
                                         final BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "rest_id", userId != null ? userId : "");
            putVar(vars, "count", 25);
            putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
            if (cursor != null && !cursor.isEmpty()) putVar(vars, "cursor", cursor);
            runListRead("listMembership", vars, callback);
        }

        @Override
        public void createList(final String name, final String description, final boolean isPrivate,
                               final BackendTypes.Callback<ListModel> callback) {
            final long uid = env.getActiveUserId();
            final JSONObject vars = new JSONObject();
            putVar(vars, "list_name", name != null ? name : "");
            putVar(vars, "is_private", isPrivate);
            putVar(vars, "description", description != null ? description : JSONObject.NULL);
            putVar(vars, "include_list_details", true);
            putVar(vars, "isMemberTargetUserId", String.valueOf(uid));
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "listCreate", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                        JSONObject listObj = data != null ? data.optJSONObject("list") : null;
                        ListModel list = TwitterJsonParser.parseListObject(listObj);
                        if (list == null) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "listCreate returned no list"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, list);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void updateList(final String listId, final String name, final String description,
                               final Boolean isPrivate,
                               final BackendTypes.Callback<Boolean> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "list_id", listId != null ? listId : "");
            putVar(vars, "new_list_name", name != null ? name : JSONObject.NULL);
            putVar(vars, "new_list_description", description != null ? description : JSONObject.NULL);
            if (isPrivate != null) putVar(vars, "is_private", isPrivate);
            runListBooleanMutation("listUpdate", vars, null, true, callback);
        }

        @Override
        public void deleteList(final String listId, final BackendTypes.Callback<Boolean> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "list_id", listId != null ? listId : "");
            runListBooleanMutation("listDelete", vars, "list_delete", false, callback);
        }

        @Override
        public void addListMember(final String listId, final String userId,
                                  final BackendTypes.Callback<Boolean> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "list_id", listId != null ? listId : "");
            putVar(vars, "user_id", userId != null ? userId : "");
            putVar(vars, "include_list_details", true);
            putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
            runListBooleanMutation("listMemberAdd", vars, null, true, callback);
        }

        @Override
        public void removeListMember(final String listId, final String userId,
                                     final BackendTypes.Callback<Boolean> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "list_id", listId != null ? listId : "");
            putVar(vars, "user_id", userId != null ? userId : "");
            putVar(vars, "include_list_details", true);
            putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
            runListBooleanMutation("listMemberRemove", vars, null, true, callback);
        }

        @Override
        public void setListMuted(final String listId, final boolean muted,
                                 final BackendTypes.Callback<Boolean> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "list_id", listId != null ? listId : "");
            runListBooleanMutation(muted ? "listMute" : "listUnmute", vars,
                    muted ? "list_mute" : "list_unmute", false, callback);
        }

        @Override
        public void setListSubscribed(final String listId, final boolean subscribed,
                                      final BackendTypes.Callback<Boolean> callback) {
            JSONObject vars = new JSONObject();
            putVar(vars, "list_id", listId != null ? listId : "");
            runListBooleanMutation(subscribed ? "listSubscribe" : "listUnsubscribe", vars,
                    null, true, callback);
        }

        private void runListBooleanMutation(final String opKey, final JSONObject vars,
                                            final String successField, final boolean expectList,
                                            final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        boolean ok = true;
                        JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                        if (data != null) {
                            if (expectList && data.has("list") && data.isNull("list")) ok = false;
                            if (successField != null && data.has(successField)
                                    && !data.isNull(successField)) {
                                Object v = data.opt(successField);
                                if (v instanceof Boolean) {
                                    ok = ((Boolean) v).booleanValue();
                                } else if (v instanceof String
                                        && "false".equalsIgnoreCase((String) v)) {
                                    ok = false;
                                }
                            }
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.valueOf(ok));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchListMembers(final String listId,
                                     final String cursor,
                                     final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    JSONObject vars = new JSONObject();
                    try {
                        vars.put("rest_id", listId);
                        vars.put("count", 25);
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                    } catch (Throwable ignored) {
                    }
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "listMembers", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, TwitterJsonParser.parseUserPage(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }
    }

    // ---- Compose Service (StockMediaUploader + CreatePost GraphQL JSON) ----

    private final class StockComposeService implements BackendServices.ComposeService {

        @Override
        public void uploadMedia(final File file, final String mimeType, final String mediaCategory,
                                final String altText, final BackendTypes.UploadProgressListener progress,
                                final BackendTypes.Callback<BackendTypes.MediaUploadResult> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackgroundMedia(new Runnable() {
                @Override
                public void run() {
                    try {
                    try {
                        BackendTypes.MediaUploadResult res = StockMediaUploader.uploadSync(
                                uid, file, mimeType, mediaCategory, altText, progress);
                        StockHttpJsonEngine.postSuccess(callback, res);
                    } catch (Throwable t) {
                        Log.w(TAG, "uploadMedia failed: " + t.getMessage(), t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.NETWORK, t.getMessage()));
                    }
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void createPost(final String text, final long replyToTweetId,
                               final String quoteUrl, final List<String> mediaIds,
                               final String cardUri,
                               final BackendTypes.Callback<Long> callback) {
            createPostInCommunity(text, replyToTweetId, quoteUrl, mediaIds, cardUri,
                    null, false, callback);
        }

        @Override
        public void createPostInCommunity(final String text, final long replyToTweetId,
                                          final String quoteUrl, final List<String> mediaIds,
                                          final String cardUri, final String communityId,
                                          final boolean broadcastToFollowers,
                                          final BackendTypes.Callback<Long> callback) {
            BackendTypes.ComposeRequest req = new BackendTypes.ComposeRequest();
            req.text = text != null ? text : "";
            req.replyToTweetId = replyToTweetId;
            req.quoteUrl = quoteUrl != null ? quoteUrl : "";
            req.cardUri = cardUri != null ? cardUri : "";
            req.communityId = communityId != null ? communityId : "";
            req.broadcastToFollowers = broadcastToFollowers;
            if (mediaIds != null) req.mediaIds.addAll(mediaIds);
            createPostEx(req, callback);
        }

        private JSONObject buildCreatePostVars(BackendTypes.ComposeRequest req) throws Exception {
            JSONObject vars = new JSONObject();
            vars.put("post_text", req.text != null ? req.text : "");
            if (req.replyToTweetId > 0L) {
                JSONObject replyObj = new JSONObject();
                replyObj.put("in_reply_to_tweet_id", String.valueOf(req.replyToTweetId));
                replyObj.put("exclude_reply_user_ids", new JSONArray());
                vars.put("reply", replyObj);
            }
            if (req.quoteUrl != null && !req.quoteUrl.trim().isEmpty()) {
                vars.put("attachment_url", req.quoteUrl.trim());
            }
            if (req.cardUri != null && !req.cardUri.trim().isEmpty()) {
                vars.put("card_uri", req.cardUri.trim());
            }
            if (req.communityId != null && !req.communityId.trim().isEmpty()) {
                JSONArray annotations = new JSONArray();
                JSONObject ann = new JSONObject();
                ann.put("domain_id", "31");
                ann.put("entity_id", req.communityId.trim());
                ann.put("group_id", "8");
                annotations.put(ann);
                vars.put("semantic_core_ids", annotations);
                if (req.broadcastToFollowers) {
                    vars.put("broadcast_to_followers", true);
                }
            }
            if (req.conversationControl != null && !req.conversationControl.trim().isEmpty()) {
                String mode = req.conversationControl.trim();
                if ("Followers".equals(mode)) mode = "Community";
                JSONObject cc = new JSONObject();
                cc.put("mode", mode);
                vars.put("conversation_control", cc);
            }
            if (req.paidPartnership || req.madeWithAi) {
                JSONObject disclosure = new JSONObject();
                if (req.paidPartnership) {
                    JSONObject advertising = new JSONObject();
                    advertising.put("is_paid_promotion", true);
                    disclosure.put("advertising_disclosure", advertising);
                }
                if (req.madeWithAi) {
                    JSONObject ai = new JSONObject();
                    ai.put("has_ai_generated_media", true);
                    ai.put("ai_generated_detection_source", "UserDeclared");
                    disclosure.put("ai_generated_disclosure", ai);
                }
                vars.put("content_disclosure_options", disclosure);
            }
            if (req.editPreviousTweetId != null && !req.editPreviousTweetId.trim().isEmpty()) {
                JSONObject editOpt = new JSONObject();
                editOpt.put("previous_tweet_id", req.editPreviousTweetId.trim());
                vars.put("edit_options", editOpt);
            }
            if (req.placeId != null && !req.placeId.trim().isEmpty()) {
                JSONObject geo = new JSONObject();
                geo.put("place_id", req.placeId.trim());
                vars.put("geo", geo);
            }
            JSONObject mediaObj = new JSONObject();
            JSONArray entities = new JSONArray();
            if (req.mediaEntities != null && !req.mediaEntities.isEmpty()) {
                for (BackendTypes.MediaEntitySpec spec : req.mediaEntities) {
                    if (spec == null || spec.mediaId == null || spec.mediaId.isEmpty()) continue;
                    JSONObject ent = new JSONObject();
                    ent.put("media_id", spec.mediaId);
                    JSONArray tags = new JSONArray();
                    if (spec.taggedUserIds != null) {
                        for (String tid : spec.taggedUserIds) {
                            if (tid != null && !tid.trim().isEmpty()) tags.put(tid.trim());
                        }
                    }
                    ent.put("tagged_users", tags);
                    entities.put(ent);
                }
            } else if (req.mediaIds != null) {
                for (String mid : req.mediaIds) {
                    if (mid == null || mid.isEmpty()) continue;
                    JSONObject ent = new JSONObject();
                    ent.put("media_id", mid);
                    ent.put("tagged_users", new JSONArray());
                    entities.put(ent);
                }
            }
            mediaObj.put("media_entities", entities);
            mediaObj.put("possibly_sensitive", req.possiblySensitive);
            vars.put("media", mediaObj);
            return vars;
        }

        private long executeCreatePostSync(long uid, BackendTypes.ComposeRequest req,
                                           BackendTypes.Error[] errOut) {
            try {
                if (req.mediaEntities != null) {
                    for (BackendTypes.MediaEntitySpec spec : req.mediaEntities) {
                        if (spec == null || spec.mediaId == null || spec.mediaId.isEmpty()) continue;
                        if ((spec.altText != null && !spec.altText.trim().isEmpty())
                                || (spec.sensitiveWarnings != null && !spec.sensitiveWarnings.isEmpty())) {
                            StockMediaUploader.attachMetadataSync(uid, spec.mediaId,
                                    spec.altText, spec.sensitiveWarnings);
                        }
                    }
                }
                JSONObject vars = buildCreatePostVars(req);
                String opKey = req.isNoteTweet ? "createNotePost" : "createPost";
                StockHttpJsonEngine.HttpJsonResult res =
                        StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                if (!res.ok || hasGraphqlErrors(res.json)) {
                    if (errOut != null && errOut.length > 0) {
                        errOut[0] = StockHttpJsonEngine.toBackendError(res);
                    }
                    return 0L;
                }
                String restId = findFirstStringByKey(res.json, "rest_id", 0);
                long parsedId = 0L;
                try {
                    if (restId != null && !restId.isEmpty()) parsedId = Long.parseLong(restId);
                } catch (Throwable ignored) {
                }
                if (parsedId <= 0L && errOut != null && errOut.length > 0) {
                    errOut[0] = BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                            opKey + " returned no rest_id");
                }
                return parsedId;
            } catch (Throwable t) {
                if (errOut != null && errOut.length > 0) {
                    errOut[0] = BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                            t.getMessage());
                }
                return 0L;
            }
        }

        @Override
        public void createPostEx(final BackendTypes.ComposeRequest request,
                                 final BackendTypes.Callback<Long> callback) {
            if (request == null) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "empty request"));
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    BackendTypes.Error[] err = new BackendTypes.Error[1];
                    long id = executeCreatePostSync(uid, request, err);
                    if (id > 0L) {
                        StockHttpJsonEngine.postSuccess(callback, Long.valueOf(id));
                    } else {
                        StockHttpJsonEngine.postError(callback,
                                err[0] != null ? err[0]
                                        : BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                        "createPost failed"));
                    }
                }
            });
        }

        @Override
        public void createThread(final List<BackendTypes.ComposeRequest> posts,
                                 final BackendTypes.Callback<List<Long>> callback) {
            if (posts == null || posts.isEmpty()) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "empty thread"));
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    List<Long> postedIds = new ArrayList<>();
                    long prevId = 0L;
                    for (int i = 0; i < posts.size(); i++) {
                        BackendTypes.ComposeRequest item = posts.get(i);
                        if (item == null) continue;
                        if (i > 0 && prevId > 0L) {
                            item.replyToTweetId = prevId;
                        }
                        BackendTypes.Error[] err = new BackendTypes.Error[1];
                        long id = executeCreatePostSync(uid, item, err);
                        if (id <= 0L) {
                            String msg = err[0] != null && err[0].message != null
                                    ? err[0].message : ("thread step " + (i + 1) + " failed");
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(
                                            err[0] != null ? err[0].kind : BackendTypes.ErrorKind.SERVER,
                                            msg + " (" + postedIds.size() + "/" + posts.size() + " posted)"));
                            return;
                        }
                        postedIds.add(Long.valueOf(id));
                        prevId = id;
                    }
                    StockHttpJsonEngine.postSuccess(callback, postedIds);
                }
            });
        }

        @Override
        public void fetchEditHistory(final long tweetId,
                                     final BackendTypes.Callback<List<TweetModel>> callback) {
            if (tweetId <= 0L) {
                StockHttpJsonEngine.postSuccess(callback, new ArrayList<TweetModel>());
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("rest_id", String.valueOf(tweetId));
                        vars.put("count", 30);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "editHistory", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<TweetModel> page =
                                TwitterJsonParser.parseTweetPage(res.json, false);
                        List<TweetModel> items = page != null && page.items != null
                                ? page.items : new ArrayList<TweetModel>();
                        if (items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, items);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchEditHistory failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchTrendingGifs(
                final BackendTypes.Callback<List<BackendTypes.GifItem>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("category", "trending");
                        vars.put("image_format", "Mp4");
                        vars.put("product", "X");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "gifTrending", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        List<BackendTypes.GifItem> items = TwitterJsonParser.parseGifItems(res.json);
                        StockHttpJsonEngine.postSuccess(callback, items);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchTrendingGifs failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void searchGifs(final String query,
                               final BackendTypes.Callback<List<BackendTypes.GifItem>> callback) {
            final String q = query != null ? query.trim() : "";
            if (q.isEmpty()) {
                fetchTrendingGifs(callback);
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("query", q);
                        vars.put("image_format", "Mp4");
                        vars.put("product", "X");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "gifSearch", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        List<BackendTypes.GifItem> items = TwitterJsonParser.parseGifItems(res.json);
                        StockHttpJsonEngine.postSuccess(callback, items);
                    } catch (Throwable t) {
                        Log.w(TAG, "searchGifs failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void searchPlaces(final String query,
                                 final BackendTypes.Callback<List<BackendTypes.PlaceItem>> callback) {
            final String q = query != null ? query.trim() : "";
            if (q.isEmpty()) {
                StockHttpJsonEngine.postSuccess(callback, new ArrayList<BackendTypes.PlaceItem>());
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("place_name", q);
                        vars.put("latitude", JSONObject.NULL);
                        vars.put("longitude", JSONObject.NULL);
                        vars.put("max_places", 20);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(
                                        uid, "searchPlaceName", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback,
                                TwitterJsonParser.parsePlaceItems(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "searchPlaces failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void attachMediaMetadata(final String mediaId, final String altText,
                                        final List<String> sensitiveWarnings,
                                        final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    boolean ok = StockMediaUploader.attachMetadataSync(
                            uid, mediaId, altText, sensitiveWarnings);
                    if (ok) {
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } else {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                        "metadata update failed"));
                    }
                }
            });
        }

        @Override
        public void createPollCard(final List<String> choices,
                                   final List<String> choiceImageMediaIds,
                                   final int durationMinutes,
                                   final BackendTypes.Callback<String> callback) {
            final String[] cleaned = validatePollChoices(choices);
            if (cleaned == null) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "Poll requires 2-4 non-empty choices"));
                return;
            }
            boolean hasImages = false;
            final String[] imageIds = new String[cleaned.length];
            if (choiceImageMediaIds != null) {
                for (int i = 0; i < cleaned.length && i < choiceImageMediaIds.size(); i++) {
                    String id = choiceImageMediaIds.get(i);
                    if (id != null && !id.trim().isEmpty()) {
                        imageIds[i] = id.trim();
                        hasImages = true;
                    }
                }
            }
            final boolean useImageCard = hasImages;
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        String cardType;
                        if (useImageCard) {
                            cardType = "1906814671912599552:poll_choice_images";
                        } else if (cleaned.length == 2) {
                            cardType = "poll2choice_text_only";
                        } else if (cleaned.length == 3) {
                            cardType = "poll3choice_text_only";
                        } else {
                            cardType = "poll4choice_text_only";
                        }
                        JSONObject cardData = new JSONObject();
                        cardData.put("twitter:card", cardType);
                        cardData.put("twitter:api:api:endpoint", "1");
                        for (int i = 0; i < cleaned.length; i++) {
                            cardData.put("twitter:string:choice" + (i + 1) + "_label", cleaned[i]);
                            if (useImageCard && imageIds[i] != null) {
                                String id = imageIds[i].startsWith("mis://")
                                        ? imageIds[i] : "mis://" + imageIds[i];
                                cardData.put("twitter:image:choice" + (i + 1)
                                        + "_image:src:id", id);
                                cardData.put("twitter:image:choice" + (i + 1)
                                        + "_image:src:category", "card_image");
                            }
                        }
                        cardData.put("twitter:long:duration_minutes", durationMinutes);
                        Map<String, String> params = new HashMap<>();
                        params.put("card_data", cardData.toString());
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeRestPostFormSigned(
                                        uid, POLL_CARD_CREATE_URL, params);
                        if (!isRestSuccess(res)) {
                            StockHttpJsonEngine.postError(callback, toRestBackendError(res));
                            return;
                        }
                        String cardUri = "";
                        if (res.json != null) {
                            cardUri = findFirstStringByKey(res.json, "card_uri", 0);
                        } else if (res.rawBody != null) {
                            String raw = res.rawBody.trim();
                            try {
                                Object root = raw.startsWith("[")
                                        ? new JSONArray(raw) : new JSONObject(raw);
                                cardUri = findFirstStringByKey(root, "card_uri", 0);
                            } catch (Throwable ignored) {
                            }
                        }
                        if (cardUri == null || cardUri.trim().isEmpty()) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "cards/create returned no card_uri"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, cardUri.trim());
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchDraftPosts(final BackendTypes.Callback<List<BackendTypes.DraftPostItem>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "draftList", new JSONObject());
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        List<BackendTypes.DraftPostItem> items =
                                TwitterJsonParser.parseDraftPosts(res.json);
                        if (items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, items);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void createDraftPost(final String text, final long replyToTweetId,
                                    final String quoteUrl, final List<String> mediaIds,
                                    final BackendTypes.Callback<String> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("post", buildPostTweetRequestInput(
                                text, replyToTweetId, quoteUrl, mediaIds));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "draftCreate", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                        JSONObject postObj = data != null ? data.optJSONObject("post") : null;
                        String id = "";
                        if (postObj != null) {
                            id = firstNonEmpty(
                                    jsonString(postObj, "id"),
                                    jsonString(postObj, "rest_id"));
                        }
                        if (id.isEmpty() && data != null) {
                            String hit = findFirstStringByKey(data, "id", 0);
                            if (hit != null) id = hit;
                            if (id.isEmpty()) {
                                hit = findFirstStringByKey(data, "rest_id", 0);
                                if (hit != null) id = hit;
                            }
                        }
                        if (id.isEmpty()) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "draftCreate returned no id"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, id);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void editDraftPost(final String draftId, final String text, final long replyToTweetId,
                                  final String quoteUrl, final List<String> mediaIds,
                                  final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        putVar(vars, "post_id", draftId != null ? draftId : "");
                        vars.put("data", buildPostTweetRequestInput(
                                text, replyToTweetId, quoteUrl, mediaIds));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "draftEdit", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback,
                                Boolean.valueOf(!isExplicitFalse(res.json, "result")));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void deleteDraftPosts(final List<String> ids, final BackendTypes.Callback<Boolean> callback) {
            if (ids == null || ids.isEmpty()) {
                StockHttpJsonEngine.postSuccess(callback, Boolean.FALSE);
                return;
            }
            JSONArray postIds = new JSONArray();
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.get(i);
                if (id != null && !id.trim().isEmpty()) postIds.put(id.trim());
            }
            if (postIds.length() == 0) {
                StockHttpJsonEngine.postSuccess(callback, Boolean.FALSE);
                return;
            }
            final long uid = env.getActiveUserId();
            final JSONObject vars = new JSONObject();
            putVar(vars, "post_ids", postIds);
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "draftDelete", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback,
                                Boolean.valueOf(!isExplicitFalse(res.json, "result")));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchScheduledPosts(
                final BackendTypes.Callback<List<BackendTypes.ScheduledPostItem>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        putVar(vars, "states", new JSONArray());
                        // ScheduledPostList $limit is a GraphQL Short; 100 fits.
                        putVar(vars, "limit", 100);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "scheduledList", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        List<BackendTypes.ScheduledPostItem> items =
                                TwitterJsonParser.parseScheduledPosts(res.json);
                        if (items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, items);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void createScheduledPost(final String text, final long replyToTweetId,
                                        final String quoteUrl, final List<String> mediaIds,
                                        final long executeAtMs,
                                        final BackendTypes.Callback<String> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("post", buildPostTweetRequestInput(
                                text, replyToTweetId, quoteUrl, mediaIds));
                        // In 12.53 the app passes kotlin.time.Instant.a (epoch seconds) as
                        // execute_at (Int53) the same way CreateScheduledPost does.
                        vars.put("execute_at", Long.valueOf(executeAtMs / 1000L));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "scheduledCreate", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                        JSONObject created = data != null ? data.optJSONObject("created") : null;
                        String id = created != null
                                ? firstNonEmpty(jsonString(created, "rest_id"),
                                        jsonString(created, "id")) : "";
                        if (id.isEmpty() && data != null) {
                            String hit = findFirstStringByKey(data, "rest_id", 0);
                            if (hit != null) id = hit;
                        }
                        if (id.isEmpty()) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "scheduledCreate returned no rest_id"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, id);
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void editScheduledPost(final String scheduledId, final String text,
                                      final long replyToTweetId, final String quoteUrl,
                                      final List<String> mediaIds, final long executeAtMs,
                                      final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        putVar(vars, "scheduled_tweet_id",
                                scheduledId != null ? scheduledId : "");
                        vars.put("post", buildPostTweetRequestInput(
                                text, replyToTweetId, quoteUrl, mediaIds));
                        vars.put("execute_at", Long.valueOf(executeAtMs / 1000L));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "scheduledEdit", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback,
                                Boolean.valueOf(!isExplicitFalse(res.json, "status")));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void deleteScheduledPost(final String scheduledId,
                                        final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        putVar(vars, "scheduled_tweet_id",
                                scheduledId != null ? scheduledId : "");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "scheduledDelete", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback,
                                Boolean.valueOf(!isExplicitFalse(res.json, "status")));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }
    }

    // ---- Media Service (signed binary download) ----

    private final class StockMediaService implements BackendServices.MediaService {

        @Override
        public void downloadToFile(final String url, final File dest,
                                   final BackendTypes.Callback<BackendTypes.BinaryDownloadResult> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackgroundMedia(new Runnable() {
                @Override
                public void run() {
                    try {
                    BackendTypes.BinaryDownloadResult res =
                            StockHttpJsonEngine.downloadBinaryToFile(uid, url, dest);
                    if (res.code >= 200 && res.code < 300 && res.bytesWritten > 0L) {
                        StockHttpJsonEngine.postSuccess(callback, res);
                    } else {
                        String message = res.error != null && !res.error.isEmpty()
                                ? res.error : ("HTTP " + res.code);
                        StockHttpJsonEngine.postError(callback,
                                new BackendTypes.Error(BackendTypes.ErrorKind.NETWORK,
                                        res.code, 0, message));
                    }
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public byte[] fetchBytesSync(String url) {
            if (url != null) {
                String lower = url.toLowerCase(Locale.US);
                if (lower.contains("://ton.twitter.com/")
                        || lower.contains("://ton.x.com/")
                        || lower.contains("://api.x.com/")) {
                    long uid = env.getActiveUserId();
                    if (uid > 0L) {
                        StockUserGraph.UserTransport transport = StockUserGraph.resolveTransport(uid);
                        if (transport != null && transport.callFactory != null) {
                            byte[] signed = StockHttpJsonEngine.fetchBytesViaOkHttp(
                                    transport.callFactory, url);
                            if (signed != null && signed.length > 0) {
                                return signed;
                            }
                        }
                    }
                }
            }
            return StockHttpJsonEngine.fetchUnsignedBytes(url);
        }
    }

    // ---- Account Settings Service (/1.1/account/settings.json) ----

    private final class StockAccountSettingsService implements BackendServices.AccountSettingsService {

        @Override
        public void fetchSettings(final BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestGet(uid, ACCOUNT_SETTINGS_URL);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseAccountSettings(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void updateBooleanSetting(String key, boolean value,
                                         BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
            updateStringSetting(key, value ? "true" : "false", callback);
        }

        @Override
        public void updateStringSetting(final String key, final String value,
                                        final BackendTypes.Callback<BackendTypes.AccountSettings> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    Map<String, String> params = new HashMap<>();
                    params.put(key, value);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostForm(uid, ACCOUNT_SETTINGS_URL, params);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback,
                            TwitterJsonParser.parseAccountSettings(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "backend task failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }
    }

    // ---- Helpers ----

    private static BackendTypes.TranslationResult translateTextViaGoogle(String text,
                                                                         String targetLang) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            String tl = normalizeGoogleTargetLang(targetLang);
            String urlStr = "https://translate.googleapis.com/translate_a/single"
                    + "?client=gtx&sl=auto&tl=" + java.net.URLEncoder.encode(tl, "UTF-8")
                    + "&dt=t&ie=UTF-8&oe=UTF-8&q=" + java.net.URLEncoder.encode(text, "UTF-8");
            byte[] bytes = StockHttpJsonEngine.fetchUnsignedBytes(urlStr);
            if (bytes == null) return null;
            JSONArray root = new JSONArray(
                    new String(bytes, java.nio.charset.StandardCharsets.UTF_8));
            JSONArray segments = root.optJSONArray(0);
            if (segments == null || segments.length() == 0) return null;
            StringBuilder translated = new StringBuilder();
            for (int i = 0; i < segments.length(); i++) {
                JSONArray seg = segments.optJSONArray(i);
                if (seg != null) {
                    String piece = seg.optString(0, "");
                    if (!piece.isEmpty() && !"null".equals(piece)) translated.append(piece);
                }
            }
            String finalText = translated.toString().trim();
            if (finalText.isEmpty()) return null;
            String src = root.optString(2, "");
            return new BackendTypes.TranslationResult(
                    finalText, "null".equals(src) ? "" : src);
        } catch (Throwable t) {
            return null;
        }
    }

    private static String normalizeGoogleTargetLang(String lang) {
        if (lang == null || lang.trim().isEmpty()) return "en";
        String l = lang.trim().replace('_', '-');
        String lower = l.toLowerCase(java.util.Locale.ROOT);
        if (lower.startsWith("zh-tw") || lower.startsWith("zh-hk") || lower.contains("hant")) {
            return "zh-TW";
        }
        if (lower.startsWith("zh")) return "zh-CN";
        int dash = l.indexOf('-');
        return dash > 0 ? l.substring(0, dash) : l;
    }

    private static boolean hasGraphqlErrors(JSONObject json) {
        if (json == null) return false;
        JSONArray errs = json.optJSONArray("errors");
        return errs != null && errs.length() > 0;
    }

    private static String extractConnectionTimelineId(JSONObject root, String targetSegmentId) {
        JSONObject pageBody = findObjectByKey(root, "page_body", 0);
        if (pageBody == null) return "";
        JSONArray timelines = pageBody.optJSONArray("timelines");
        if (timelines != null && timelines.length() > 0) {
            String onlyId = "";
            for (int i = 0; i < timelines.length(); i++) {
                JSONObject seg = timelines.optJSONObject(i);
                if (seg == null) continue;
                JSONObject tl = seg.optJSONObject("timeline");
                String innerId = tl != null ? tl.optString("id", "").trim() : "";
                if (innerId.isEmpty()) continue;
                onlyId = innerId;
                String segId = seg.optString("id", "").trim();
                JSONObject scribe = seg.optJSONObject("scribe_config");
                String section = scribe != null ? scribe.optString("section", "").trim() : "";
                String label = seg.optString("label_text", "").trim().toLowerCase(java.util.Locale.ROOT);
                boolean labelMatches;
                if (targetSegmentId.equalsIgnoreCase("followers")) {
                    labelMatches = label.contains("follower") && !label.contains("you follow")
                            && !label.contains("verified");
                } else if (targetSegmentId.equalsIgnoreCase("followers_you_follow")) {
                    labelMatches = label.contains("you follow") || label.contains("followed by you");
                } else if (targetSegmentId.equalsIgnoreCase("verified_followers")) {
                    labelMatches = label.contains("verified") && label.contains("follower");
                } else if (targetSegmentId.equalsIgnoreCase("subscribers")) {
                    labelMatches = label.contains("subscriber");
                } else if (targetSegmentId.equalsIgnoreCase("subscriptions")) {
                    labelMatches = label.contains("subscription");
                } else {
                    labelMatches = label.contains("following");
                }
                if (targetSegmentId.equalsIgnoreCase(segId)
                        || targetSegmentId.equalsIgnoreCase(section)
                        || labelMatches) {
                    return innerId;
                }
            }
            // A single segment is unambiguous; with several, never guess another tab.
            return timelines.length() == 1 ? onlyId : "";
        }
        return pageBody.optString("id", "").trim();
    }

    private static List<String> extractAllTimelineIds(JSONObject root) {
        List<String> out = new java.util.ArrayList<>();
        JSONObject pageBody = findObjectByKey(root, "page_body", 0);
        if (pageBody == null) return out;
        JSONArray timelines = pageBody.optJSONArray("timelines");
        if (timelines != null) {
            for (int i = 0; i < timelines.length(); i++) {
                JSONObject seg = timelines.optJSONObject(i);
                if (seg == null) continue;
                JSONObject tl = seg.optJSONObject("timeline");
                String innerId = tl != null ? tl.optString("id", "").trim() : "";
                if (!innerId.isEmpty() && !out.contains(innerId)) out.add(innerId);
            }
        }
        if (out.isEmpty()) {
            String fallbackId = pageBody.optString("id", "").trim();
            if (!fallbackId.isEmpty()) out.add(fallbackId);
        }
        return out;
    }

    private static JSONObject findObjectByKey(Object node, String targetKey, int depth) {
        if (depth > 64) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            JSONObject direct = obj.optJSONObject(targetKey);
            if (direct != null) return direct;
            java.util.Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                JSONObject hit = findObjectByKey(obj.opt(it.next()), targetKey, depth + 1);
                if (hit != null) return hit;
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject hit = findObjectByKey(arr.opt(i), targetKey, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static String findFirstStringByKey(Object node, String targetKey, int depth) {
        if (depth > 64) return null;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            if (obj.has(targetKey)) {
                String v = obj.optString(targetKey, "");
                if (!v.isEmpty()) return v;
            }
            java.util.Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String hit = findFirstStringByKey(obj.opt(it.next()), targetKey, depth + 1);
                if (hit != null && !hit.isEmpty()) return hit;
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                String hit = findFirstStringByKey(arr.opt(i), targetKey, depth + 1);
                if (hit != null && !hit.isEmpty()) return hit;
            }
        }
        return "";
    }

    private static void putVar(JSONObject vars, String key, Object value) {
        if (vars == null || key == null || value == null) return;
        try {
            vars.put(key, value);
        } catch (Throwable ignored) {
        }
    }

    private static String jsonString(JSONObject obj, String key) {
        if (obj == null || key == null || !obj.has(key) || obj.isNull(key)) return "";
        String s = obj.optString(key, "");
        return "null".equals(s) ? "" : s;
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) return "";
        for (int i = 0; i < values.length; i++) {
            String v = values[i];
            if (v != null && !v.isEmpty() && !"null".equals(v)) return v;
        }
        return "";
    }

    private static boolean isRestSuccess(StockHttpJsonEngine.HttpJsonResult res) {
        if (res == null) return false;
        if (res.code < 200 || res.code >= 300) return false;
        if (res.json != null) {
            if (hasGraphqlErrors(res.json)) return false;
            if (res.json.has("error") && !res.json.isNull("error")) {
                String err = res.json.optString("error", "");
                if (!err.isEmpty()) return false;
            }
            return true;
        }
        if (res.rawBody == null) return true;
        String t = res.rawBody.trim();
        if (t.isEmpty()) return true;
        try {
            if (t.startsWith("{")) {
                JSONObject obj = new JSONObject(t);
                if (hasGraphqlErrors(obj)) return false;
                if (obj.has("error") && !obj.isNull("error")) {
                    String err = obj.optString("error", "");
                    if (!err.isEmpty()) return false;
                }
                return true;
            }
            if (t.startsWith("[")) {
                new JSONArray(t);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static BackendTypes.Error toRestBackendError(StockHttpJsonEngine.HttpJsonResult res) {
        if (res == null) {
            return BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "null response");
        }
        if (res.json != null && hasGraphqlErrors(res.json)) {
            return StockHttpJsonEngine.toBackendError(res);
        }
        if (res.code == 0 || res.code == 401 || res.code == 403 || res.code == 404
                || res.code == 429 || res.code == 999 || res.code >= 500) {
            return StockHttpJsonEngine.toBackendError(res);
        }
        String message = null;
        if (res.json != null) {
            String err = res.json.optString("error", "");
            if (!err.isEmpty()) message = err;
        }
        if (message == null || message.isEmpty()) {
            message = res.error != null && !res.error.isEmpty()
                    ? res.error : ("HTTP " + res.code);
        }
        return new BackendTypes.Error(BackendTypes.ErrorKind.UNKNOWN, res.code, 0, message);
    }

    private static void runRestFormPost(final long uid, final String url,
                                        final Map<String, String> params,
                                        final BackendTypes.Callback<Boolean> callback) {
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostFormSigned(uid, url, params);
                    if (!isRestSuccess(res)) {
                        Log.w(TAG, "REST form failed url=" + url + " code=" + res.code
                                + " err=" + res.error);
                        StockHttpJsonEngine.postError(callback, toRestBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    Log.w(TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    private static void runRestMultipartPost(final long uid, final String url,
                                             final String partName, final String fileName,
                                             final File file,
                                             final BackendTypes.Callback<Boolean> callback) {
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeRestPostMultipartSigned(
                                    uid, url, null, partName, fileName, "image/jpeg", file);
                    if (!isRestSuccess(res)) {
                        Log.w(TAG, "REST multipart failed url=" + url + " code=" + res.code
                                + " err=" + res.error);
                        StockHttpJsonEngine.postError(callback, toRestBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    Log.w(TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                }
            }
        });
    }

    private static JSONObject buildPostTweetRequestInput(String text, long replyToTweetId,
                                                         String quoteUrl, List<String> mediaIds)
            throws Exception {
        JSONObject post = new JSONObject();
        post.put("status", text != null ? text : "");
        if (replyToTweetId > 0L) {
            post.put("in_reply_to_status_id", String.valueOf(replyToTweetId));
        }
        if (quoteUrl != null && !quoteUrl.trim().isEmpty()) {
            post.put("attachment_url", quoteUrl.trim());
        }
        if (mediaIds != null) {
            JSONArray arr = new JSONArray();
            for (int i = 0; i < mediaIds.size(); i++) {
                String id = mediaIds.get(i);
                if (id == null || id.isEmpty()) continue;
                arr.put(id);
            }
            if (arr.length() > 0) post.put("media_ids", arr);
        }
        return post;
    }

    private static String[] validatePollChoices(List<String> choices) {
        if (choices == null) return null;
        int n = choices.size();
        if (n < 2 || n > 4) return null;
        String[] out = new String[n];
        for (int i = 0; i < n; i++) {
            String c = choices.get(i);
            if (c == null) return null;
            String t = c.trim();
            if (t.isEmpty()) return null;
            out[i] = t;
        }
        return out;
    }

    private final class StockArticleService implements BackendServices.ArticleService {

        @Override
        public void fetchArticles(final String lifecycle, final String cursor, final int count,
                                  final BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.ArticleEntityItem>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("lifecycle", lifecycle != null && !lifecycle.isEmpty() ? lifecycle : "Draft");
                        if (cursor != null && !cursor.isEmpty()) vars.put("cursor", cursor);
                        vars.put("count", count > 0 ? count : 20);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "articleEntitiesSlice", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback,
                                TwitterJsonParser.parseArticleSlice(res.json));
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchArticles failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchArticleById(final String articleId,
                                     final BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("article_id", articleId != null ? articleId : "");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(uid, "articleById", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.ArticleEntityItem item = TwitterJsonParser.parseSingleArticle(res.json);
                        if (item == null) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND, "article not found"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, item);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchArticleById failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        private JSONObject buildDraftJsContentState(List<String> blockTypes,
                                                    List<String> blockTexts) throws Exception {
            JSONObject state = new JSONObject();
            JSONArray blocks = new JSONArray();
            int count = blockTexts != null ? blockTexts.size() : 0;
            for (int i = 0; i < count; i++) {
                String text = blockTexts.get(i);
                if (text == null) text = "";
                String type = (blockTypes != null && i < blockTypes.size() && blockTypes.get(i) != null)
                        ? blockTypes.get(i) : "unstyled";
                JSONObject block = new JSONObject();
                block.put("key", "b" + (i + 1));
                block.put("type", type);
                block.put("text", text);
                block.put("entity_ranges", new JSONArray());
                block.put("inline_style_ranges", new JSONArray());
                blocks.put(block);
            }
            if (blocks.length() == 0) {
                JSONObject empty = new JSONObject();
                empty.put("key", "b1");
                empty.put("type", "unstyled");
                empty.put("text", "");
                empty.put("entity_ranges", new JSONArray());
                empty.put("inline_style_ranges", new JSONArray());
                blocks.put(empty);
            }
            state.put("blocks", blocks);
            state.put("entity_map", new JSONArray());
            return state;
        }

        @Override
        public void createDraft(final String title, final List<String> blockTypes,
                                final List<String> blockTexts, final String coverMediaId,
                                final BackendTypes.Callback<BackendTypes.ArticleEntityItem> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("title", title != null ? title : "");
                        vars.put("content_state", buildDraftJsContentState(blockTypes, blockTexts));
                        if (coverMediaId != null && !coverMediaId.trim().isEmpty()) {
                            JSONObject cover = new JSONObject();
                            cover.put("media_category", "TweetImage");
                            cover.put("media_id", coverMediaId.trim());
                            vars.put("cover_media", cover);
                        } else {
                            vars.put("cover_media", JSONObject.NULL);
                        }
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "articleCreateDraft", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.ArticleEntityItem item = TwitterJsonParser.parseSingleArticle(res.json);
                        if (item == null) {
                            item = new BackendTypes.ArticleEntityItem();
                            String rid = findFirstStringByKey(res.json, "rest_id", 0);
                            item.restId = rid != null ? rid : "";
                            item.title = title != null ? title : "";
                        }
                        StockHttpJsonEngine.postSuccess(callback, item);
                    } catch (Throwable t) {
                        Log.w(TAG, "createDraft article failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void updateTitle(final String articleId, final String title,
                                final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("article_entity", articleId != null ? articleId : "");
                        vars.put("title", title != null ? title : "");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "articleUpdateTitle", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void updateContent(final String articleId, final List<String> blockTypes,
                                  final List<String> blockTexts,
                                  final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("article_entity", articleId != null ? articleId : "");
                        vars.put("content_state", buildDraftJsContentState(blockTypes, blockTexts));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "articleUpdateContent", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void updateCoverMedia(final String articleId, final String coverMediaId,
                                     final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("article_entity", articleId != null ? articleId : "");
                        if (coverMediaId != null && !coverMediaId.trim().isEmpty()) {
                            JSONObject cover = new JSONObject();
                            cover.put("media_category", "TweetImage");
                            cover.put("media_id", coverMediaId.trim());
                            vars.put("cover_media", cover);
                        } else {
                            vars.put("cover_media", JSONObject.NULL);
                        }
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "articleUpdateCover", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void publish(final String articleId, final String conversationControl,
                            final String tweetText,
                            final BackendTypes.Callback<String> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("article_entity", articleId != null ? articleId : "");
                        if (conversationControl != null && !conversationControl.trim().isEmpty()) {
                            String mode = conversationControl.trim();
                            if ("Followers".equals(mode)) mode = "Community";
                            JSONObject cc = new JSONObject();
                            cc.put("mode", mode);
                            vars.put("conversation_control", cc);
                        }
                        if (tweetText != null && !tweetText.trim().isEmpty()) {
                            vars.put("tweet_text", tweetText.trim());
                        }
                        vars.put("visibility_setting", "Public");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "articlePublish", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        String tid = "";
                        if (res.json != null) {
                            JSONObject data = res.json.optJSONObject("data");
                            JSONObject pub = data != null ? data.optJSONObject("articleentity_publish") : null;
                            JSONObject tweetResults = pub != null ? pub.optJSONObject("tweet_results") : null;
                            if (tweetResults != null) {
                                tid = tweetResults.optString("rest_id", "");
                            }
                        }
                        if (tid == null || tid.isEmpty()) {
                            tid = findFirstStringByKey(res.json, "rest_id", 0);
                        }
                        StockHttpJsonEngine.postSuccess(callback, tid != null ? tid : "");
                    } catch (Throwable t) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void unpublish(final String articleId,
                              final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("article_entity", articleId != null ? articleId : "");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "articleUnpublish", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void deleteArticle(final String articleId,
                                  final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("article_entity", articleId != null ? articleId : "");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, "articleDelete", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, t.getMessage()));
                    }
                }
            });
        }
    }

    private static boolean isExplicitFalse(JSONObject root, String key) {
        if (root == null || key == null) return false;
        JSONObject data = root.optJSONObject("data");
        if (data == null || !data.has(key) || data.isNull(key)) return false;
        Object v = data.opt(key);
        if (v instanceof Boolean) return !((Boolean) v).booleanValue();
        if (v instanceof String) return "false".equalsIgnoreCase(((String) v).trim());
        if (v instanceof JSONObject) {
            JSONObject obj = (JSONObject) v;
            if (obj.has("status") && !obj.isNull("status")) {
                Object s = obj.opt("status");
                if (s instanceof Boolean) return !((Boolean) s).booleanValue();
                if (s instanceof String) return "false".equalsIgnoreCase(((String) s).trim());
            }
        }
        return false;
    }
}
