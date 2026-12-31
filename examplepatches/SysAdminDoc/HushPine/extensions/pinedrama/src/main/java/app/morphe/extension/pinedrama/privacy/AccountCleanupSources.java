/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.privacy;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.pinedrama.SignedInUser;
import app.morphe.extension.pinedrama.blockauthor.Reflect;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.End;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.Failure;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.Page;
import app.morphe.extension.pinedrama.privacy.CleanupRunner.Source;

/**
 * The account's reposts, Favorites and Activity notifications as lists a {@link CleanupRunner}
 * can empty, read and changed through PineDrama's own request services so every request is
 * signed and sent the way PineDrama's own screens send it.
 *
 * <p>The repost service has a real name. The Favorites service and the one that clears the
 * unavailable Favorites are renamed in every build, so the patch fills {@link #favoritesService()}
 * and {@link #unavailableFavoritesService()} with the code PineDrama itself uses to make them.</p>
 *
 * <p>The Activity page's notifications and their delete go out through PineDrama's general
 * request service instead, made on the same client as the Favorites service (Hushfeed #622).</p>
 *
 * <p>Hushfeed's likes, comments and unfollow lists stay out: their services don't resolve on
 * PineDrama 48.3.4, or nobody has checked them there.</p>
 */
public final class AccountCleanupSources {
    /** Items asked for a page, what PineDrama's own lists ask for. */
    static final int PAGE = 20;

    static final String REPOST_LIST = "tiktok/v1/upvote/item/list";
    static final String REPOST_DELETE = "tiktok/v1/upvote/delete";
    static final String FAVORITES_LIST = "/aweme/v1/aweme/listcollection/";
    static final String COLLECT = "/aweme/v1/aweme/collect/";
    static final String REMOVE_UNAVAILABLE = "/aweme/v1/aweme/collect/removeinvalid";
    /** What the Activity page reads its notifications with (48.3.4 NotificationApi, Hushfeed #622). */
    static final String NOTICE_LIST = "/aweme/v1/notice/multi/";
    /** What deleting one notification sends, its id in the query (48.3.4 NotificationApi). */
    static final String NOTICE_DELETE = "/aweme/v1/notice/del/";
    /**
     * The notice group the Activity page's "All activity" list asks for: every kind of
     * notification in one list (48.3.4 maps FilterTypeAllExceptFollowAndShop to it).
     */
    static final int ALL_ACTIVITY_GROUP = 602;

    static final String UPVOTE_API = "com.ss.android.ugc.aweme.upvote.api.UpvoteApi";

    /** What a run empties. */
    public enum Kind { REPOSTS, FAVORITES, NOTIFICATIONS }

    /** The services a run talks to, so a test can stand in for PineDrama's. */
    interface Services {
        Object reposts() throws Failure;

        /**
         * What PineDrama's own Reposts tab adds to its list request on your own profile, by query
         * name. Only a list asked for that way says when you made each repost (Hushfeed #598).
         */
        Map<String, Object> repostTab() throws Failure;

        Object favorites() throws Failure;

        Object unavailableFavorites() throws Failure;

        /** PineDrama's general request service, for requests no service of the app declares. */
        Object network() throws Failure;
    }

    private AccountCleanupSources() {
    }

    /** Filled by the patch: PineDrama's Favorites service, which lists and removes. Null unpatched. */
    public static Object favoritesService() {
        return null;
    }

    /**
     * Filled by the patch: the service behind the Favorites page's "unavailable" notice, whose
     * Remove clears saved videos that were deleted since. Null unpatched.
     */
    public static Object unavailableFavoritesService() {
        return null;
    }

    /**
     * Filled by the patch: PineDrama's general request service ({@code doGet}, {@code doPost}) on
     * the API host, made the way the Favorites service is. Null unpatched.
     */
    public static Object networkService() {
        return null;
    }

    /**
     * Filled by the patch: the upvote_scene the Reposts tab sends on your own profile, read from
     * PineDrama's own scene list. 0 unpatched.
     */
    public static int ownRepostsTabScene() {
        return 0;
    }

    /** Filled by the patch: the carrier_type list the Reposts tab sends, as PineDrama works it out. Null unpatched. */
    public static String repostsTabCarriers() {
        return null;
    }

    /** Filled by the patch: the experiment_map the Reposts tab sends, as PineDrama works it out. Null unpatched. */
    public static String repostsTabExperiments() {
        return null;
    }

    static final Services PINEDRAMA = new Services() {
        @Override
        public Object reposts() throws Failure {
            return TikTokCalls.singleton(UPVOTE_API);
        }

        @Override
        public Map<String, Object> repostTab() throws Failure {
            int scene = ownRepostsTabScene();
            if (scene == 0) throw new Failure(End.UNSUPPORTED, "no Reposts tab scene");
            Map<String, Object> tab = new HashMap<>();
            tab.put("upvote_scene", scene);
            tab.put("carrier_type", repostsTabCarriers());
            tab.put("experiment_map", repostsTabExperiments());
            return tab;
        }

        @Override
        public Object favorites() throws Failure {
            return built(favoritesService(), "Favorites");
        }

        @Override
        public Object unavailableFavorites() throws Failure {
            return built(unavailableFavoritesService(), "unavailable Favorites");
        }

        @Override
        public Object network() throws Failure {
            return built(networkService(), "general request");
        }
    };

    private static Object built(Object service, String what) throws Failure {
        if (service == null) throw new Failure(End.UNSUPPORTED, "no " + what + " service");
        return service;
    }

    /**
     * The list {@code kind} names for the account signed in now, or a failure when nobody is.
     * Every request first checks the account is still the same one, so a switch mid-run stops it.
     */
    static Source sourceFor(Kind kind, Services services) throws Failure {
        String uid = SignedInUser.id();
        if (uid == null) throw new Failure(End.STOPPED, "signed out");
        Source source;
        switch (kind) {
            case REPOSTS:
                source = reposts(services, uid);
                break;
            case NOTIFICATIONS:
                source = notifications(services);
                break;
            default:
                source = favorites(services);
                break;
        }
        return sameAccount(uid, source);
    }

    static Source sameAccount(String uid, Source source) {
        return new Source() {
            @Override
            public Page fetch(long cursor) throws Failure {
                check();
                return source.fetch(cursor);
            }

            @Override
            public void remove(String id) throws Failure {
                check();
                source.remove(id);
            }

            @Override
            public CleanupRunner.Request again(String id) {
                CleanupRunner.Request again = source.again(id);
                if (again == null) return null;
                return () -> {
                    check();
                    again.send();
                };
            }

            @Override
            public CleanupRunner.Request last() {
                CleanupRunner.Request last = source.last();
                if (last == null) return null;
                return () -> {
                    check();
                    last.send();
                };
            }

            private void check() throws Failure {
                if (!uid.equals(SignedInUser.id())) throw new Failure(End.STOPPED, "the account changed");
            }
        };
    }

    /**
     * Reposts are listed by offset with the request the profile's Reposts tab sends on your own
     * profile, the one list that says when you made each repost (the plain list leaves that out,
     * Hushfeed #598), and taken back with the delete PineDrama's own Remove repost sends for a video.
     */
    static Source reposts(Services services, String uid) {
        return new Source() {
            @Override
            public Page fetch(long offset) throws Failure {
                Map<String, Object> query = new HashMap<>(services.repostTab());
                query.put("user_id", uid);
                query.put("offset", offset);
                query.put("count", PAGE);
                query.put("scene", 0);
                Object body = TikTokCalls.await(TikTokCalls.call(
                        services.reposts(), REPOST_LIST, "getRepostVideoListMerged", query));
                TikTokCalls.checkStatus(body);
                List<?> videos = TikTokCalls.listIn(body, "repostList");
                return new Page(ids(videos), repostTimes(body, uid), captions(videos),
                        offset + PAGE, TikTokCalls.flagIn(body, "hasMore"));
            }

            @Override
            public void remove(String id) throws Failure {
                Map<String, Object> form = new HashMap<>();
                form.put("item_id", id);
                // A video, as opposed to a comment (1).
                form.put("carrier_type", 0);
                Object body = TikTokCalls.await(TikTokCalls.call(
                        services.reposts(), REPOST_DELETE, "deleteUpvote", form));
                TikTokCalls.checkStatus(body);
            }
        };
    }

    /**
     * Favorites are listed and removed through the one service the Favorites page uses. Saved
     * videos that were deleted since never come back from that list, and the page shows them as
     * a notice with a Remove button instead, so the run ends with the request that Remove sends.
     */
    static Source favorites(Services services) {
        return new Source() {
            @Override
            public Page fetch(long cursor) throws Failure {
                Map<String, Object> query = new HashMap<>();
                query.put("cursor", cursor);
                query.put("count", PAGE);
                Object body = TikTokCalls.await(TikTokCalls.call(
                        services.favorites(), FAVORITES_LIST, null, query));
                TikTokCalls.checkStatus(body);
                List<?> items = TikTokCalls.listIn(body, "items");
                return new Page(ids(items), videoTimes(items), captions(items),
                        TikTokCalls.longIn(body, "maxCursor", cursor), TikTokCalls.flagIn(body, "hasMore"));
            }

            @Override
            public void remove(String id) throws Failure {
                Map<String, Object> query = new HashMap<>();
                query.put("aweme_id", id);
                // 1 adds to Favorites, 0 removes.
                query.put("action", 0);
                Object body = TikTokCalls.await(TikTokCalls.call(services.favorites(), COLLECT, null, query));
                TikTokCalls.checkStatus(body);
            }

            @Override
            public CleanupRunner.Request last() {
                return () -> {
                    Map<String, Object> query = new HashMap<>();
                    // Where PineDrama's own Remove starts once it has cleared them: the whole list.
                    query.put("cursor", 0L);
                    Object body = TikTokCalls.await(TikTokCalls.call(
                            services.unavailableFavorites(), REMOVE_UNAVAILABLE, null, query));
                    TikTokCalls.checkStatus(body);
                };
            }
        };
    }

    /**
     * Notifications are listed newest first the way the Activity page's "All activity" list reads
     * them, a page at a time by the time of the oldest one so far, and deleted one at a time with
     * the request PineDrama's own delete sends (Hushfeed #622). There's no request that clears
     * them all.
     */
    static Source notifications(Services services) {
        return new Source() {
            @Override
            public Page fetch(long maxTime) throws Failure {
                return noticePage(activityNotices(services, maxTime));
            }

            @Override
            public void remove(String nid) throws Failure {
                deleteNotice(services, nid);
            }
        };
    }

    private static JSONObject activityNotices(Services services, long maxTime) throws Failure {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("group_list", noticeGroupList(ALL_ACTIVITY_GROUP, maxTime));
        query.put("scenario", "0");
        return noticeGroup(answered(get(services.network(), NOTICE_LIST, query)), ALL_ACTIVITY_GROUP);
    }

    private static Page noticePage(JSONObject group) {
        List<String> nids = new ArrayList<>();
        Map<String, Long> times = new HashMap<>();
        long oldest = 0L;
        JSONArray list = group == null ? null : group.optJSONArray("notice_list");
        if (list != null) {
            for (int index = 0; index < list.length(); index++) {
                JSONObject notice = list.optJSONObject(index);
                if (notice == null) continue;
                String nid = notice.optString("nid", "");
                if (nid.isEmpty()) continue;
                nids.add(nid);
                long time = noticeSeconds(notice.optLong("create_time", 0L));
                if (time <= 0) continue;
                times.put(nid, time);
                if (oldest == 0L || time < oldest) oldest = time;
            }
        }
        if (group == null) return new Page(nids, times, 0, false);
        // The next page starts where this one's oldest left off, as the page's own Load more asks.
        long next = group.optLong("min_time", 0L);
        if (next <= 0) next = oldest;
        return new Page(nids, times, next, flag(group.opt("has_more")));
    }

    /**
     * The {@code group_list} the Activity page sends: one group's request as a JSON list, newest
     * first from {@code maxTime} (0 for the newest), with the page size its own list asks for.
     * Listing items for a date range must not mark the rest read.
     */
    static String noticeGroupList(int group, long maxTime) {
        try {
            JSONObject request = new JSONObject();
            request.put("count", PAGE);
            request.put("group", group);
            request.put("is_mark_read", 0);
            request.put("max_time", maxTime);
            request.put("min_time", 0);
            return new JSONArray().put(request).toString();
        } catch (JSONException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** The answer's list for {@code group}, or its only list when none names a group. */
    static JSONObject noticeGroup(JSONObject body, int group) {
        JSONArray lists = body.optJSONArray("notice_lists");
        if (lists == null) return null;
        JSONObject unnamed = null;
        for (int index = 0; index < lists.length(); index++) {
            JSONObject list = lists.optJSONObject(index);
            if (list == null) continue;
            if (list.optInt("group", -1) == group) return list;
            if (!list.has("group") && unnamed == null) unnamed = list;
        }
        return unnamed;
    }

    /** A notification's time in seconds, from seconds or, should a list give them, milliseconds. */
    static long noticeSeconds(long time) {
        return time > 100_000_000_000L ? time / 1000L : time;
    }

    /** The earliest time an id is read as: 2014, before TikTok and musical.ly's ids carried one. */
    static final long EARLIEST_ID_SECONDS = 1_388_534_400L;

    /**
     * The time PineDrama's ids carry in their top 32 bits, in seconds: the moment the video was
     * made. 0 for an id that isn't a number or holds no believable time.
     */
    static long idSeconds(String id) {
        if (id == null || id.isEmpty() || id.length() > 19) return 0L;
        long value;
        try {
            value = Long.parseLong(id);
        } catch (NumberFormatException notNumber) {
            return 0L;
        }
        if (value <= 0) return 0L;
        long seconds = value >>> 32;
        long latest = System.currentTimeMillis() / 1000L + 86_400L;
        return seconds >= EARLIEST_ID_SECONDS && seconds <= latest ? seconds : 0L;
    }

    /**
     * Deletes one notification with the request PineDrama's own delete sends: a POST with the
     * notification's id in the query and no form. A code PineDrama answers for that notification
     * alone lets the run skip it.
     */
    static void deleteNotice(Services services, String nid) throws Failure {
        Map<String, String> query = new LinkedHashMap<>();
        query.put("notice_id", nid);
        try {
            answered(post(services.network(), NOTICE_DELETE, query, new HashMap<>()));
        } catch (Failure refused) {
            throw aboutThisItemOnly(refused) ? refused.forThisItemOnly() : refused;
        }
    }

    /** The status code PineDrama answers a request with when nobody is signed in. */
    static final int SIGNED_OUT_STATUS = 8;

    /** Whether PineDrama's refusal names a code about the notification asked for, not the account. */
    static boolean aboutThisItemOnly(Failure refused) {
        return refused.end() == End.REFUSED && refused.code() != 0 && refused.code() != SIGNED_OUT_STATUS;
    }

    /** A GET through the general request service, with the app's usual query added. */
    private static Object get(Object network, String path, Map<String, String> query) throws Failure {
        // addCommonParam, maxLength (none), url, query, headers, extra info.
        return TikTokCalls.await(invoke(network, "doGet", true, -1, path, query, null, null));
    }

    /** A POST through the general request service with a query and a form. */
    private static Object post(Object network, String path, Map<String, String> query, Map<String, String> form)
            throws Failure {
        // maxLength (none), url, query, form fields, headers, extra info.
        return TikTokCalls.await(invoke(network, "doPost", -1, path, query, form, null, null));
    }

    private static Object invoke(Object service, String name, Object... arguments) throws Failure {
        Method method = null;
        for (Method candidate : service.getClass().getMethods()) {
            if (candidate.getName().equals(name) && candidate.getParameterTypes().length == arguments.length) {
                method = candidate;
                break;
            }
        }
        if (method == null) throw new Failure(End.UNSUPPORTED, "no " + name + " on " + service.getClass().getName());
        try {
            method.setAccessible(true);
            return method.invoke(service, arguments);
        } catch (InvocationTargetException thrown) {
            throw TikTokCalls.failureOf(thrown.getTargetException());
        } catch (IllegalAccessException | IllegalArgumentException wrongShape) {
            throw new Failure(End.UNSUPPORTED, "couldn't call " + name + ": " + wrongShape);
        }
    }

    /** A JSON answer whose status code is zero, or the refusal it says instead. */
    static JSONObject answered(Object body) throws Failure {
        JSONObject json;
        try {
            json = new JSONObject(String.valueOf(body));
        } catch (JSONException notJson) {
            throw new Failure(End.REFUSED, "the answer wasn't JSON");
        }
        int status = json.optInt("status_code", 0);
        if (status != 0) {
            throw new Failure(End.REFUSED, "status code " + status + " " + json.optString("status_msg", ""), status);
        }
        return json;
    }

    private static boolean flag(Object value) {
        if (value instanceof Boolean) return (Boolean) value;
        if (value instanceof Number) return ((Number) value).intValue() != 0;
        return value instanceof String && ("true".equals(value) || "1".equals(value));
    }

    static List<String> ids(List<?> items) {
        List<String> ids = new ArrayList<>();
        if (items == null) return ids;
        for (Object item : items) {
            String id = TikTokCalls.idOf(item);
            if (id != null) ids.add(id);
        }
        return ids;
    }

    /**
     * When each video was posted, by id. The Favorites list says nothing of when you saved a
     * video, so a date range goes by this for it (Hushfeed #598). A video whose object gives no
     * time goes by the time in its id (Hushfeed #650).
     */
    static Map<String, Long> videoTimes(List<?> items) {
        Map<String, Long> times = new HashMap<>();
        if (items == null) return times;
        for (Object item : items) {
            String id = TikTokCalls.idOf(item);
            if (id == null) continue;
            Object video = Reflect.property(item, "getAweme", "aweme");
            long time = seconds(Reflect.property(video != null ? video : item, "getCreateTime", "createTime"));
            if (time <= 0) time = idSeconds(id);
            if (time > 0) times.put(id, time);
        }
        return times;
    }

    /** Each video's caption by id, for the run's log (Hushfeed #650). Videos with none are left out. */
    static Map<String, String> captions(List<?> items) {
        Map<String, String> captions = new HashMap<>();
        if (items == null) return captions;
        for (Object item : items) {
            String id = TikTokCalls.idOf(item);
            if (id == null) continue;
            Object video = Reflect.property(item, "getAweme", "aweme");
            String caption = Reflect.string(video != null ? video : item, "getDesc", "desc");
            if (caption != null) captions.put(id, caption);
        }
        return captions;
    }

    /**
     * When you reposted each video, by id. The list's {@code upvoteLists} hold each video's
     * reposts with the time each was made, which is what the Reposts tab reads, and yours is the
     * one by your account; the latest when there's more than one. A video with none of yours
     * there has no time.
     */
    static Map<String, Long> repostTimes(Object body, String uid) {
        Map<String, Long> times = new HashMap<>();
        Object lists = Reflect.readField(body, "upvoteLists");
        if (!(lists instanceof List)) return times;
        for (Object list : (List<?>) lists) {
            String id = Reflect.string(list, "getItemId", "itemId");
            Object upvotes = Reflect.property(list, "getUpvotes", "upvotes");
            if (id == null || !(upvotes instanceof List)) continue;
            for (Object upvote : (List<?>) upvotes) {
                Object user = Reflect.property(upvote, "getUser", "user");
                if (user == null || !uid.equals(Reflect.string(user, "getUid", "uid"))) continue;
                long time = seconds(Reflect.property(upvote, "getCreateTime", "createTime"));
                Long known = times.get(id);
                if (time > 0 && (known == null || time > known)) times.put(id, time);
            }
        }
        return times;
    }

    private static long seconds(Object value) {
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }
}
