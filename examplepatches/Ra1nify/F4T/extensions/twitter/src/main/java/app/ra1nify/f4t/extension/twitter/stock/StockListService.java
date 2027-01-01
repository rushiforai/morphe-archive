package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import app.ra1nify.f4t.extension.twitter.ListModel;
import app.ra1nify.f4t.extension.twitter.UserModel;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import org.json.JSONObject;

/** List backend using GraphQL list operations. */
final class StockListService implements BackendServices.ListService {

    private final StockHarpyBackend.ActiveUserProvider env;

    StockListService(StockHarpyBackend.ActiveUserProvider env) {
        this.env = env;
    }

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
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
        StockHarpyBackend.putVar(vars, "userId", userId != null ? userId : String.valueOf(env.getActiveUserId()));
        StockHarpyBackend.putVar(vars, "count", 50);
        if (cursor != null && !cursor.isEmpty()) StockHarpyBackend.putVar(vars, "cursor", cursor);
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
        StockHarpyBackend.putVar(vars, "count", 25);
        StockHarpyBackend.putVar(vars, "isMemberTargetUserId", String.valueOf(activeUid));
        StockHarpyBackend.putVar(vars, "autoplay_enabled", true);
        StockHarpyBackend.putVar(vars, "include_list_details", true);
        if (cursor != null && !cursor.isEmpty()) StockHarpyBackend.putVar(vars, "cursor", cursor);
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
    public void fetchListSubscribers(final String listId, final String cursor,
                                     final BackendTypes.Callback<BackendTypes.PageResult<UserModel>> callback) {
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "rest_id", listId != null ? listId : "");
        StockHarpyBackend.putVar(vars, "count", 25);
        StockHarpyBackend.putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
        if (cursor != null && !cursor.isEmpty()) StockHarpyBackend.putVar(vars, "cursor", cursor);
        runUserRead("listSubscribers", vars, callback);
    }

    @Override
    public void fetchListMemberships(final String userId, final String cursor,
                                     final BackendTypes.Callback<BackendTypes.PageResult<ListModel>> callback) {
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "rest_id", userId != null ? userId : "");
        StockHarpyBackend.putVar(vars, "count", 25);
        StockHarpyBackend.putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
        if (cursor != null && !cursor.isEmpty()) StockHarpyBackend.putVar(vars, "cursor", cursor);
        runListRead("listMembership", vars, callback);
    }

    @Override
    public void createList(final String name, final String description, final boolean isPrivate,
                           final BackendTypes.Callback<ListModel> callback) {
        final long uid = env.getActiveUserId();
        final JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_name", name != null ? name : "");
        StockHarpyBackend.putVar(vars, "is_private", isPrivate);
        StockHarpyBackend.putVar(vars, "description", description != null ? description : JSONObject.NULL);
        StockHarpyBackend.putVar(vars, "include_list_details", true);
        StockHarpyBackend.putVar(vars, "isMemberTargetUserId", String.valueOf(uid));
        StockHttpJsonEngine.runBackground(new Runnable() {
            @Override
            public void run() {
                try {
                    StockHttpJsonEngine.HttpJsonResult res =
                            StockHttpJsonEngine.executeGraphqlPost(uid, "listCreate", vars);
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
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
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        StockHarpyBackend.putVar(vars, "new_list_name", name != null ? name : JSONObject.NULL);
        StockHarpyBackend.putVar(vars, "new_list_description", description != null ? description : JSONObject.NULL);
        if (isPrivate != null) StockHarpyBackend.putVar(vars, "is_private", isPrivate);
        runListBooleanMutation("listUpdate", vars, null, true, callback);
    }

    @Override
    public void deleteList(final String listId, final BackendTypes.Callback<Boolean> callback) {
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        runListBooleanMutation("listDelete", vars, "list_delete", false, callback);
    }

    @Override
    public void addListMember(final String listId, final String userId,
                              final BackendTypes.Callback<Boolean> callback) {
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        StockHarpyBackend.putVar(vars, "user_id", userId != null ? userId : "");
        StockHarpyBackend.putVar(vars, "include_list_details", true);
        StockHarpyBackend.putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
        runListBooleanMutation("listMemberAdd", vars, null, true, callback);
    }

    @Override
    public void removeListMember(final String listId, final String userId,
                                 final BackendTypes.Callback<Boolean> callback) {
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        StockHarpyBackend.putVar(vars, "user_id", userId != null ? userId : "");
        StockHarpyBackend.putVar(vars, "include_list_details", true);
        StockHarpyBackend.putVar(vars, "isMemberTargetUserId", String.valueOf(env.getActiveUserId()));
        runListBooleanMutation("listMemberRemove", vars, null, true, callback);
    }

    @Override
    public void setListMuted(final String listId, final boolean muted,
                             final BackendTypes.Callback<Boolean> callback) {
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        runListBooleanMutation(muted ? "listMute" : "listUnmute", vars,
                muted ? "list_mute" : "list_unmute", false, callback);
    }

    @Override
    public void setListSubscribed(final String listId, final boolean subscribed,
                                  final BackendTypes.Callback<Boolean> callback) {
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        runListBooleanMutation(subscribed ? "listSubscribe" : "listUnsubscribe", vars,
                null, true, callback);
    }

    @Override
    public void setListBanner(final String listId, final String mediaId,
                              final BackendTypes.Callback<Boolean> callback) {
        // ListPutBannerMedia($list_id, $media_id) -> data.list
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        StockHarpyBackend.putVar(vars, "media_id", mediaId != null ? mediaId : "");
        runListBooleanMutation("listPutBannerMedia", vars, null, true, callback);
    }

    @Override
    public void removeListBanner(final String listId,
                                 final BackendTypes.Callback<Boolean> callback) {
        // ListDeleteBannerMedia($list_id) -> data.list
        JSONObject vars = new JSONObject();
        StockHarpyBackend.putVar(vars, "list_id", listId != null ? listId : "");
        runListBooleanMutation("listDeleteBannerMedia", vars, null, true, callback);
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
                    if (!res.ok || StockHarpyBackend.hasGraphqlErrors(res.json)) {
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
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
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
                    Log.w(StockHarpyBackend.TAG, "backend task failed", t);
                    StockHttpJsonEngine.postError(callback,
                            BackendTypes.Error.of(BackendTypes.ErrorKind.UNKNOWN,
                                    t.getMessage()));
                }
            }
        });
    }
}
