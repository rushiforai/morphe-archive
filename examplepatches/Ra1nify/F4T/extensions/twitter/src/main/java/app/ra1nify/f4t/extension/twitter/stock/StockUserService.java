package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.UserModel;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

final class StockUserService implements BackendServices.UserService {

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

    private final StockHarpyBackend.ActiveUserProvider env;

    StockUserService(StockHarpyBackend.ActiveUserProvider env) {
        this.env = env;
    }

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
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
    public void setFollowRetweets(String userId, boolean show,
                                  BackendTypes.Callback<Boolean> callback) {
        // FollowRetweets/UnfollowRetweets: union Success/Failure, no GraphQL errors on failure.
        runFollowRetweetsMutation(show ? "followRetweets" : "unfollowRetweets",
                show ? "follow_retweets" : "unfollow_retweets", userId, callback);
    }

    private void runFollowRetweetsMutation(final String opKey, final String dataField,
                                           final String targetUserId,
                                           final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                JSONObject vars = new JSONObject();
                try {
                    vars.put("target_user_id", targetUserId != null ? targetUserId : "");
                } catch (Throwable ignored) {
                }
                StockHttpJsonEngine.HttpJsonResult res =
                        StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                    StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                    return;
                }
                JSONObject data = res.json != null ? res.json.optJSONObject("data") : null;
                JSONObject union = data != null ? data.optJSONObject(dataField) : null;
                if (union == null) {
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                    opKey + " returned no result"));
                    return;
                }
                String typename = StockHarpyBackend.jsonString(union, "__typename");
                if (typename.contains("Success")) {
                    StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                    return;
                }
                String reason = StockHarpyBackend.firstNonEmpty(
                        StockHarpyBackend.jsonString(union, "failure_reason"),
                        typename);
                StockHttpJsonEngine.postError(callback,
                        BackendTypes.Error.of(BackendTypes.ErrorKind.SERVER,
                                opKey + " failed" + (reason.isEmpty() ? "" : ": " + reason)));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                    t.getMessage()));
                }
            }
        });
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
                if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                    StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                    return;
                }
                StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                String timelineId = StockHarpyBackend.extractConnectionTimelineId(res.json, targetSegmentId);
                if (timelineId.isEmpty()) {
                    if (StockHarpyBackend.hasGraphqlErrors(res.json)) {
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
                if (parsed.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(tlRes.json)) {
                    StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(tlRes));
                    return;
                }
                StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    if (page.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, page);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    StockHarpyBackend.putVar(vars, "screen_name", clean);
                    StockHarpyBackend.putVar(vars, "initial_page", "Following");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "profileConnections", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    if (StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    List<BackendTypes.ConnectionTab> tabs =
                            TwitterJsonParser.parseConnectionTabs(res.json);
                    Log.d(StockHarpyBackend.TAG, "connectionTabs count=" + tabs.size());
                    StockHttpJsonEngine.postSuccess(callback, tabs);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    StockHarpyBackend.putVar(vars, "screen_name", clean);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "aboutProfile", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    if (StockHarpyBackend.hasGraphqlErrors(res.json)) {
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
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    StockHarpyBackend.putVar(vars, "count", 30);
                    if (cursor != null && !cursor.isEmpty()) StockHarpyBackend.putVar(vars, "cursor", cursor);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(uid, "incomingFollowRequests", vars);
                    if (!res.ok) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.PageResult<UserModel> page =
                            TwitterJsonParser.parseUserPage(res.json);
                    if (page.items.isEmpty() && StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback, StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    StockHttpJsonEngine.postSuccess(callback, page);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    StockHarpyBackend.putVar(vars, varName, userId != null ? userId : "");
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, opKey, vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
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
                    String typename = StockHarpyBackend.jsonString(union, "__typename");
                    if (typename.contains("Success")) {
                        StockHttpJsonEngine.postSuccess(callback, Boolean.TRUE);
                        return;
                    }
                    String reason = StockHarpyBackend.firstNonEmpty(
                            StockHarpyBackend.jsonString(union, "accept_follow_request_success_reason"),
                            StockHarpyBackend.jsonString(union, "deny_follow_request_success_reason"),
                            StockHarpyBackend.jsonString(union, "accept_follow_request_failed_reason"),
                            StockHarpyBackend.jsonString(union, "deny_follow_request_failed_reason"),
                            StockHarpyBackend.jsonString(union, "accept_follow_request_invalid_request_reason"),
                            StockHarpyBackend.jsonString(union, "deny_follow_request_invalid_request_reason"),
                            StockHarpyBackend.jsonString(union, "cancel_follow_request_invalid_request_reason"));
                    StringBuilder msg = new StringBuilder(opKey).append(" failed");
                    if (!typename.isEmpty()) msg.append(": ").append(typename);
                    if (!reason.isEmpty()) msg.append(" (").append(reason).append(")");
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN, msg.toString()));
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    if (!StockHarpyBackend.isRestSuccess(res)) {
                        StockHttpJsonEngine.postError(callback, StockHarpyBackend.toRestBackendError(res));
                        return;
                    }
                    String raw = res.rawBody != null
                            ? res.rawBody : (res.json != null ? res.json.toString() : null);
                    List<BackendTypes.MutedKeyword> items =
                            TwitterJsonParser.parseMutedKeywords(raw);
                    StockHttpJsonEngine.postSuccess(callback, items);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
        StockHarpyBackend.runRestFormPost(uid, MUTED_KEYWORDS_CREATE_URL, params, callback);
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
        StockHarpyBackend.runRestFormPost(uid, MUTED_KEYWORDS_UPDATE_URL, params, callback);
    }

    @Override
    public void deleteMutedKeyword(final String id, final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        final Map<String, String> params = new HashMap<>();
        params.put("ids", id != null ? id : "");
        StockHarpyBackend.runRestFormPost(uid, MUTED_KEYWORDS_DESTROY_URL, params, callback);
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
        StockHarpyBackend.runRestFormPost(uid, UPDATE_PROFILE_URL, params, callback);
    }

    @Override
    public void updateProfileImage(final File imageFile,
                                   final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHarpyBackend.runRestMultipartPost(uid, UPDATE_PROFILE_IMAGE_URL, "image", "image.jpg",
                imageFile, callback);
    }

    @Override
    public void updateProfileBanner(final File bannerFile,
                                    final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHarpyBackend.runRestMultipartPost(uid, UPDATE_PROFILE_BANNER_URL, "banner", "banner.jpg",
                bannerFile, callback);
    }

    @Override
    public void removeProfileBanner(final BackendTypes.Callback<Boolean> callback) {
        final long uid = env.getActiveUserId();
        StockHarpyBackend.runRestFormPost(uid, REMOVE_PROFILE_BANNER_URL,
                new HashMap<String, String>(), callback);
    }

    @Override
    public void fetchProfileAnalytics(
            final int windowDays,
            final BackendTypes.Callback<BackendTypes.ProfileAnalyticsResult> callback) {
        final long uid = env.getActiveUserId();
        final int days = Math.max(1, windowDays);
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    SimpleDateFormat fmt = new SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
                    fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
                    long nowMs = System.currentTimeMillis();
                    long fromMs = nowMs - (days * 86400000L);
                    String toTime = fmt.format(new Date(nowMs));
                    String fromTime = fmt.format(new Date(fromMs));
                    JSONArray metrics = new JSONArray();
                    metrics.put("Impressions");
                    JSONObject vars = new JSONObject();
                    vars.put("rest_id", String.valueOf(uid));
                    vars.put("requested_metrics", metrics);
                    vars.put("to_time", toTime);
                    vars.put("from_time", fromTime);
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPostRead(
                                    uid, "profileAnalytics", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
                        StockHttpJsonEngine.postError(callback,
                                StockHttpJsonEngine.toBackendError(res));
                        return;
                    }
                    BackendTypes.ProfileAnalyticsResult parsed =
                            TwitterJsonParser.parseProfileAnalytics(
                                    res.json, String.valueOf(uid), days);
                    StockHttpJsonEngine.postSuccess(callback, parsed);
                } catch (Throwable t) {
                    Log.w(StockHarpyBackend.TAG, "fetchProfileAnalytics failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                    t.getMessage()));
                }
            }
        });
    }
}
