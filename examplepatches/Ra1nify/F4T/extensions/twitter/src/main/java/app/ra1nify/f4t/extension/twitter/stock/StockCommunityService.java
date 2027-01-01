package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.CommunityModel;
import app.ra1nify.f4t.extension.twitter.TweetModel;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

/** Community backend using GraphQL community operations. */
final class StockCommunityService implements BackendServices.CommunityService {

    private final StockHarpyBackend.ActiveUserProvider env;

    StockCommunityService(StockHarpyBackend.ActiveUserProvider env) {
        this.env = env;
    }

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
                    if (parsed.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchJoined communities failed", t);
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
                        StockHttpJsonEngine.postError(callback, StockHarpyBackend.hasGraphqlErrors(res.json)
                                ? StockHttpJsonEngine.toBackendError(res)
                                : BackendTypes.Error.of(BackendTypes.ErrorKind.NOT_FOUND,
                                        "community not found"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchCommunityById failed", t);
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
                    if (parsed.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchCommunityTimeline failed", t);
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
                    if (parsed.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchCommunityMedia failed", t);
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
                    if (parsed.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "searchCommunities failed", t);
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
                    if (parsed.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "searchCommunityPosts failed", t);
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
                    if (topics.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, topics);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchCommunityTopics failed", t);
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
                    if (parsed.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchPopularCommunitiesByTopic failed", t);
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
                        StockHttpJsonEngine.postError(callback, StockHarpyBackend.hasGraphqlErrors(res.json)
                                ? StockHttpJsonEngine.toBackendError(res)
                                : BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                        opKey + " returned no community"));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, opKey + " failed", t);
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
