package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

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
    private static final String POLL_VOTE_URL = "https://caps.twitter.com/v2/capi/passthrough/1";
    static final String TAG = "F4TStockP0";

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
        this.userService = new StockUserService(env);
        this.searchService = new StockSearchService();
        this.listService = new StockListService(env);
        this.communityService = new StockCommunityService(env);
        this.composeService = new StockComposeService(env);
        this.articleService = new StockArticleService(env);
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
                            case USER_PHOTOS:
                                opKey = "userProfilePhotos";
                                vars.put("rest_id", targetId);
                                break;
                            case USER_VIDEOS:
                                opKey = "userProfileVideos";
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

        @Override
        public void setPinned(long tweetId, boolean pinned,
                              BackendTypes.Callback<Boolean> callback) {
            // PinPost/UnpinPost: data.pin_tweet|unpin_tweet { success }
            runTweetMutationChecked(pinned ? "pinPost" : "unpinPost", tweetId,
                    pinned ? "pin_tweet" : "unpin_tweet", callback);
        }

        @Override
        public void setHighlighted(long tweetId, boolean highlighted,
                                   BackendTypes.Callback<Boolean> callback) {
            // PostHighlightsAdd/Delete: data.tweet_highlights_put|delete { success, message }
            runTweetMutationChecked(highlighted ? "postHighlightsAdd" : "postHighlightsDelete",
                    tweetId, highlighted ? "tweet_highlights_put" : "tweet_highlights_delete",
                    callback);
        }

        @Override
        public void isHighlighted(final long tweetId,
                                  final BackendTypes.Callback<Boolean> callback) {
            if (tweetId <= 0L) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, "invalid tweetId"));
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("postId", String.valueOf(tweetId));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(
                                        uid, "isPostHighlighted", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        boolean highlighted = false;
                        JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                        JSONObject tweetResult = data != null
                                ? data.optJSONObject("tweet_result") : null;
                        JSONObject result = tweetResult != null
                                ? tweetResult.optJSONObject("result") : null;
                        JSONObject info = result != null
                                ? result.optJSONObject("highlights_info") : null;
                        if (info != null) {
                            highlighted = info.optBoolean("highlighted", false);
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.valueOf(highlighted));
                    } catch (Throwable t) {
                        Log.w(TAG, "isHighlighted failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void clearAllBookmarks(final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                    // BookmarkAllDeleteMutation takes no variables.
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "bookmarkAllDelete",
                                    new JSONObject());
                    if (!res.ok || hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                    if (data != null && data.has("bookmark_all_delete")
                            && !data.isNull("bookmark_all_delete")) {
                        Object v = data.opt("bookmark_all_delete");
                        if (v instanceof Boolean && !((Boolean) v).booleanValue()) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "bookmarkAllDelete returned false"));
                            return;
                        }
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

        private void runTweetMutationChecked(final String opKey, final long tweetId,
                                             final String dataField,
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
                    JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                    JSONObject result = data != null ? data.optJSONObject(dataField) : null;
                    if (result != null && result.has("success") && !result.isNull("success")) {
                        Object v = result.opt("success");
                        boolean ok = v instanceof Boolean
                                ? ((Boolean) v).booleanValue()
                                : !"false".equalsIgnoreCase(String.valueOf(v));
                        if (!ok) {
                            String msg = jsonString(result, "message");
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            opKey + " failed"
                                                    + (msg.isEmpty() ? "" : ": " + msg)));
                            return;
                        }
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

        @Override
        public void votePoll(final long tweetId, final String cardUri, final String cardName,
                             final int choiceIndexZeroBased,
                             final BackendTypes.Callback<Boolean> callback) {
            final String cleanUri = cardUri != null ? cardUri.trim() : "";
            if (tweetId <= 0L || cleanUri.isEmpty()
                    || choiceIndexZeroBased < 0 || choiceIndexZeroBased > 3) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "invalid poll vote parameters"));
                return;
            }
            final long uid = env.getActiveUserId();
            final String cleanName = cardName != null ? cardName.trim() : "";
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        Map<String, String> params = new HashMap<>();
                        params.put("twitter:string:card_uri", cleanUri);
                        params.put("twitter:long:original_tweet_id", String.valueOf(tweetId));
                        if (!cleanName.isEmpty()) {
                            params.put("twitter:string:card_name", cleanName);
                            params.put("twitter:string:response_card_name", cleanName);
                        }
                        params.put("twitter:string:cards_platform", "Web-12");
                        // X capi/passthrough poll voting expects a 1-based choice string.
                        params.put("twitter:string:selected_choice",
                                String.valueOf(choiceIndexZeroBased + 1));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeRestPostFormSigned(
                                        uid, POLL_VOTE_URL, params);
                        if (!isRestSuccess(res)) {
                            Log.w(TAG, "votePoll failed code=" + res.code + " err=" + res.error);
                            StockHttpJsonEngine.postError(callback, toRestBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        Log.w(TAG, "votePoll failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void submitNegativeFeedback(final String encodedFeedbackRequest,
                                           final String feedbackUrl,
                                           final String feedbackMetadata,
                                           final BackendTypes.Callback<Boolean> callback) {
            final long uid = env.getActiveUserId();
            final String encoded = encodedFeedbackRequest != null
                    ? encodedFeedbackRequest.trim() : "";
            final String rawUrl = feedbackUrl != null ? feedbackUrl.trim() : "";
            final String metadata = feedbackMetadata != null ? feedbackMetadata.trim() : "";
            if (encoded.isEmpty() && rawUrl.isEmpty()) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "no feedback token"));
                return;
            }
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (!encoded.isEmpty()) {
                            JSONObject vars = new JSONObject();
                            vars.put("encoded_feedback_request", encoded);
                            vars.put("is_undo", false);
                            StockHttpJsonEngine.HttpJsonResult res =
                                    StockHttpJsonEngine.executeGraphqlPost(
                                            uid, "sendUrtFeedback", vars);
                            if (!res.ok || hasGraphqlErrors(res.json)) {
                                StockHttpJsonEngine.postError(callback,
                                        StockHttpJsonEngine.toBackendError(res));
                                return;
                            }
                            if (isExplicitFalse(res.json, "timelines_feedback")) {
                                StockHttpJsonEngine.postError(callback,
                                        BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                                "sendUrtFeedback returned false"));
                                return;
                            }
                            StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                            return;
                        }
                        String url = rawUrl;
                        if (url.startsWith("/")) {
                            url = "https://api.x.com" + url;
                        } else if (!url.startsWith("http://") && !url.startsWith("https://")) {
                            url = "https://api.x.com/" + url;
                        }
                        StockHttpJsonEngine.HttpJsonResult res;
                        if (url.contains("feedback.json")) {
                            Map<String, String> params = new HashMap<>();
                            if (!metadata.isEmpty()) {
                                params.put("feedback_metadata", metadata);
                            }
                            res = StockHttpJsonEngine.executeRestPostFormSigned(uid, url, params);
                        } else {
                            res = StockHttpJsonEngine.executeRestGetSigned(uid, url);
                        }
                        if (!isRestSuccess(res)) {
                            Log.w(TAG, "feedback REST failed code=" + res.code
                                    + " err=" + res.error);
                            StockHttpJsonEngine.postError(callback, toRestBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        Log.w(TAG, "submitNegativeFeedback failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchBookmarkCollections(
                final String cursor, final String tweetId,
                final BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.BookmarkCollection>> callback) {
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("count", 20);
                        if (cursor != null && !cursor.isEmpty()) {
                            vars.put("cursor", cursor);
                        }
                        if (tweetId != null && !tweetId.trim().isEmpty()) {
                            vars.put("tweet_id", tweetId.trim());
                        }
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(
                                        uid, "bookmarkCollections", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<BackendTypes.BookmarkCollection> page =
                                TwitterJsonParser.parseBookmarkCollections(res.json);
                        if (page.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, page);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchBookmarkCollections failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void createBookmarkCollection(
                final String name,
                final BackendTypes.Callback<BackendTypes.BookmarkCollection> callback) {
            final String cleanName = name != null ? name.trim() : "";
            if (cleanName.isEmpty()) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "collection name required"));
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("name", cleanName);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(
                                        uid, "createBookmarkCollection", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.BookmarkCollection col =
                                TwitterJsonParser.parseBookmarkCollectionResult(
                                        res.json, "bookmark_collection_create");
                        if (col == null) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "createBookmarkCollection returned no result"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, col);
                    } catch (Throwable t) {
                        Log.w(TAG, "createBookmarkCollection failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void renameBookmarkCollection(
                final String collectionId, final String name,
                final BackendTypes.Callback<BackendTypes.BookmarkCollection> callback) {
            final String cleanId = collectionId != null ? collectionId.trim() : "";
            final String cleanName = name != null ? name.trim() : "";
            if (cleanId.isEmpty() || cleanName.isEmpty()) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "collection id and name required"));
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("bookmark_collection_id", cleanId);
                        vars.put("name", cleanName);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(
                                        uid, "updateBookmarkCollection", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.BookmarkCollection col =
                                TwitterJsonParser.parseBookmarkCollectionResult(
                                        res.json, "bookmark_collection_update");
                        if (col == null) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "updateBookmarkCollection returned no result"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, col);
                    } catch (Throwable t) {
                        Log.w(TAG, "renameBookmarkCollection failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void deleteBookmarkCollection(final String collectionId,
                                             final BackendTypes.Callback<Boolean> callback) {
            final String cleanId = collectionId != null ? collectionId.trim() : "";
            if (cleanId.isEmpty()) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "collection id required"));
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("bookmark_collection_id", cleanId);
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(
                                        uid, "deleteBookmarkCollection", vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        if (isExplicitFalse(res.json, "bookmark_collection_delete")) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            "deleteBookmarkCollection returned false"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        Log.w(TAG, "deleteBookmarkCollection failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void addTweetToBookmarkCollection(final String collectionId, final long tweetId,
                                                 final BackendTypes.Callback<Boolean> callback) {
            runBookmarkCollectionTweetMutation(
                    "addToBookmarkCollection", "bookmark_collection_tweet_put",
                    collectionId, tweetId, callback);
        }

        @Override
        public void removeTweetFromBookmarkCollection(final String collectionId, final long tweetId,
                                                      final BackendTypes.Callback<Boolean> callback) {
            runBookmarkCollectionTweetMutation(
                    "bookmarkCollectionTweetDelete", "bookmark_collection_tweet_delete",
                    collectionId, tweetId, callback);
        }

        private void runBookmarkCollectionTweetMutation(
                final String opKey, final String dataField,
                final String collectionId, final long tweetId,
                final BackendTypes.Callback<Boolean> callback) {
            final String cleanId = collectionId != null ? collectionId.trim() : "";
            if (cleanId.isEmpty() || tweetId <= 0L) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "collection id and tweet id required"));
                return;
            }
            final long uid = env.getActiveUserId();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("bookmark_collection_id", cleanId);
                        vars.put("tweet_id", String.valueOf(tweetId));
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                        if (!res.ok || hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        if (isExplicitFalse(res.json, dataField)) {
                            StockHttpJsonEngine.postError(callback,
                                    BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                            opKey + " returned false"));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    } catch (Throwable t) {
                        Log.w(TAG, opKey + " failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
        }

        @Override
        public void fetchBookmarkCollectionTimeline(
                final String collectionId, final String cursor,
                final BackendTypes.Callback<BackendTypes.PageResult<TweetModel>> callback) {
            final String cleanId = collectionId != null ? collectionId.trim() : "";
            if (cleanId.isEmpty()) {
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                "collection id required"));
                return;
            }
            final long uid = env.getActiveUserId();
            final boolean hidePromoted = env.isHidePromotedEnabled();
            StockHttpJsonEngine.runBackground(new Runnable() {
                @Override
                public void run() {
                    try {
                        JSONObject vars = new JSONObject();
                        vars.put("collectionId", cleanId);
                        vars.put("count", 30);
                        vars.put("cursor", cursor != null && !cursor.isEmpty()
                                ? cursor : JSONObject.NULL);
                        vars.put("autoplay_enabled", false);
                        vars.put("context", "cards_platform");
                        StockHttpJsonEngine.HttpJsonResult res =
                                StockHttpJsonEngine.executeGraphqlPostRead(
                                        uid, "bookmarkCollectionTimeline", vars);
                        if (!res.ok) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        BackendTypes.PageResult<TweetModel> page =
                                TwitterJsonParser.parseTweetPage(res.json, hidePromoted);
                        if (page.items.isEmpty() && hasGraphqlErrors(res.json)) {
                            StockHttpJsonEngine.postError(callback,
                                    StockHttpJsonEngine.toBackendError(res));
                            return;
                        }
                        StockHttpJsonEngine.postSuccess(callback, page);
                    } catch (Throwable t) {
                        Log.w(TAG, "fetchBookmarkCollectionTimeline failed", t);
                        StockHttpJsonEngine.postError(callback,
                                BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                        t.getMessage()));
                    }
                }
            });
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

        @Override
        public void fetchAiTrend(
                final String trendId,
                final BackendTypes.Callback<app.ra1nify.f4t.extension.twitter.backend.ExploreTypes.ExploreFeed> callback) {
            StockExploreService.fetchAiTrend(env, trendId, callback);
        }

        @Override
        public void fetchTopicPage(
                final String timelineId,
                final BackendTypes.Callback<app.ra1nify.f4t.extension.twitter.backend.ExploreTypes.ExploreFeed> callback) {
            StockExploreService.fetchTopicPage(env, timelineId, callback);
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

    static boolean hasGraphqlErrors(JSONObject json) {
        if (json == null) return false;
        JSONArray errs = json.optJSONArray("errors");
        return errs != null && errs.length() > 0;
    }

    static String extractConnectionTimelineId(JSONObject root, String targetSegmentId) {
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

    static String findFirstStringByKey(Object node, String targetKey, int depth) {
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

    static void putVar(JSONObject vars, String key, Object value) {
        if (vars == null || key == null || value == null) return;
        try {
            vars.put(key, value);
        } catch (Throwable ignored) {
        }
    }

    static String jsonString(JSONObject obj, String key) {
        if (obj == null || key == null || !obj.has(key) || obj.isNull(key)) return "";
        String s = obj.optString(key, "");
        return "null".equals(s) ? "" : s;
    }

    static String firstNonEmpty(String... values) {
        if (values == null) return "";
        for (int i = 0; i < values.length; i++) {
            String v = values[i];
            if (v != null && !v.isEmpty() && !"null".equals(v)) return v;
        }
        return "";
    }

    static boolean isRestSuccess(StockHttpJsonEngine.HttpJsonResult res) {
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

    static BackendTypes.Error toRestBackendError(StockHttpJsonEngine.HttpJsonResult res) {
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

    static void runRestFormPost(final long uid, final String url,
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

    static void runRestMultipartPost(final long uid, final String url,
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

    static JSONObject buildPostTweetRequestInput(String text, long replyToTweetId,
                                                         String quoteUrl, List<String> mediaIds)
            throws Exception {
        return buildPostTweetRequestInput(text, replyToTweetId, quoteUrl, mediaIds,
                "", "", "", false);
    }

    // Extended PostTweetRequestInput for draft/scheduled writes. The 12.53
    // schema (PostTweetRequestInput) defines status/attachment_url/media_ids/
    // possibly_sensitive; card/geo/control have no slot there, so they are
    // accepted here for callers but only emitted when set (CreatePost-style
    // keys) - verify server leniency before wiring StockComposeService.
    static JSONObject buildPostTweetRequestInput(String text, long replyToTweetId,
                                                         String quoteUrl, List<String> mediaIds,
                                                         String cardUri, String placeId,
                                                         String conversationControl,
                                                         boolean possiblySensitive)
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
        if (possiblySensitive) {
            post.put("possibly_sensitive", true);
        }
        if (cardUri != null && !cardUri.trim().isEmpty()) {
            post.put("card_uri", cardUri.trim());
        }
        if (placeId != null && !placeId.trim().isEmpty()) {
            JSONObject geo = new JSONObject();
            geo.put("place_id", placeId.trim());
            post.put("geo", geo);
        }
        if (conversationControl != null && !conversationControl.trim().isEmpty()) {
            String mode = conversationControl.trim();
            if ("Followers".equals(mode)) mode = "Community";
            JSONObject cc = new JSONObject();
            cc.put("mode", mode);
            post.put("conversation_control", cc);
        }
        return post;
    }

    static JSONObject buildPostTweetRequestInput(BackendTypes.ComposeRequest req)
            throws Exception {
        if (req == null) return buildPostTweetRequestInput("", 0L, "", null);
        return buildPostTweetRequestInput(req.text, req.replyToTweetId, req.quoteUrl,
                req.mediaIds, req.cardUri, req.placeId, req.conversationControl,
                req.possiblySensitive);
    }

    static JSONObject buildPostTweetRequestInput(BackendTypes.DraftPostItem item)
            throws Exception {
        if (item == null) return buildPostTweetRequestInput("", 0L, "", null);
        return buildPostTweetRequestInput(item.text, item.replyToTweetId, item.quoteUrl,
                item.mediaIds, item.cardUri, item.placeId, item.conversationControl,
                item.possiblySensitive);
    }

    static JSONObject buildPostTweetRequestInput(BackendTypes.ScheduledPostItem item)
            throws Exception {
        if (item == null) return buildPostTweetRequestInput("", 0L, "", null);
        return buildPostTweetRequestInput(item.text, item.replyToTweetId, item.quoteUrl,
                item.mediaIds, item.cardUri, item.placeId, item.conversationControl,
                item.possiblySensitive);
    }

    static String[] validatePollChoices(List<String> choices) {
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

    static boolean isExplicitFalse(JSONObject root, String key) {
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
