package app.morphe.extension.pinedrama.privacy;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PineDrama 48.3.4's request services the way a test stands them in: interfaces whose methods
 * carry the request path and every parameter's name in annotations with a {@code value()},
 * answered by a proxy, with answers shaped as the build's own Rx sources (X.0VT7 with onNext,
 * X.0VSy with onSuccess) or a call to execute. Every method, parameter and field name a cleanup
 * reads is the one the 48.3.4 dex has.
 */
final class FakePineDrama {
    private FakePineDrama() {
    }

    /** 48.3.4's X.0QtG and X.0SBN: a GET path. */
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
    public @interface Get { String value(); }

    /** 48.3.4's X.0QtI and X.0SBR: a POST path. */
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
    public @interface Post { String value(); }

    /** A marker with no value(), as a form body's is (48.3.4's X.0SBW). */
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.METHOD)
    public @interface FormUrlEncoded { }

    /** 48.3.4's X.0SBE and X.0SBJ. */
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.PARAMETER)
    public @interface Query { String value(); }

    /** 48.3.4's X.0SBC and X.0SBH. */
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.PARAMETER)
    public @interface Field { String value(); }

    /** A parameter that has no name (48.3.4's X.00cq and X.08iH). */
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.PARAMETER)
    public @interface Unnamed { }

    /** com.ss.android.ugc.aweme.upvote.api.UpvoteApi's list and delete, as 48.3.4 declares them. */
    public interface UpvoteApi {
        @Get("tiktok/v1/upvote/item/list")
        Object getRepostVideoList(@Query("user_id") String userId, @Query("offset") long offset,
                @Query("count") int count, @Query("scene") Integer scene,
                @Query("carrier_type") String carrierType, @Query("experiment_map") String experiments,
                @Unnamed Object extra, @Unnamed List<Object> headers);

        /**
         * The profile's Reposts tab's own list request: the same path with the tab's scene,
         * carrier types and experiment flags, and two parameters without a name.
         */
        @Get("tiktok/v1/upvote/item/list")
        Object getRepostVideoListMerged(@Query("user_id") String userId, @Query("offset") long offset,
                @Query("count") int count, @Query("scene") Integer scene,
                @Query("carrier_type") String carrierType, @Unnamed Object extra,
                @Unnamed List<Object> headers, @Query("upvote_scene") Integer upvoteScene,
                @Query("is_non_personalized") boolean nonPersonalized,
                @Query("experiment_map") String experiments);

        @FormUrlEncoded
        @Post("tiktok/v1/upvote/delete")
        Object deleteUpvote(@Field("item_id") String itemId, @Field("carrier_type") Integer carrierType,
                @Field("repost_id") String repostId, @Field("experiment_map") String experiments);
    }

    /** The Favorites service (48.3.4's X.05LJ, renamed in every build). */
    public interface FavoritesApi {
        @Get("/aweme/v1/aweme/listcollection/")
        Object LJIIIZ(@Query("cursor") long cursor, @Query("count") int count);

        @Get("/aweme/v1/aweme/collect/")
        Object LJIIJ(@Query("aweme_id") String awemeId, @Query("action") int action);
    }

    /** The Favorites page's "unavailable" notice's Remove, on its own service (48.3.4's X.0WtG). */
    public interface UnavailableFavoritesApi {
        @FormUrlEncoded
        @Post("/aweme/v1/aweme/collect/removeinvalid")
        Object LIZ(@Field("cursor") long cursor);
    }

    /** What a fake service answers a request with, by method name and named arguments. */
    interface Answer {
        Object answer(String method, Map<String, Object> arguments) throws Throwable;
    }

    /** A service object answering through {@code answer}, logging each request it gets. */
    static <T> T service(Class<T> api, List<String> log, Answer answer) {
        return api.cast(Proxy.newProxyInstance(api.getClassLoader(), new Class<?>[]{api},
                (proxy, method, arguments) -> {
                    if (method.getDeclaringClass() == Object.class) return objectMethod(proxy, method, arguments);
                    Map<String, Object> named = new LinkedHashMap<>();
                    Annotation[][] annotations = method.getParameterAnnotations();
                    for (int index = 0; index < annotations.length; index++) {
                        for (Annotation annotation : annotations[index]) {
                            if (annotation instanceof Query) named.put(((Query) annotation).value(), arguments[index]);
                            if (annotation instanceof Field) named.put(((Field) annotation).value(), arguments[index]);
                        }
                    }
                    synchronized (log) {
                        log.add(method.getName() + " " + named);
                    }
                    return answer.answer(method.getName(), named);
                }));
    }

    private static Object objectMethod(Object proxy, Method method, Object[] arguments) {
        switch (method.getName()) {
            case "equals":
                return proxy == arguments[0];
            case "hashCode":
                return System.identityHashCode(proxy);
            default:
                return "fake service";
        }
    }

    /** A Retrofit-like call (48.3.4's X.0S9H): execute() answers the response, or throws what the request failed with. */
    public static final class Call {
        private final Object response;
        private final RuntimeException failure;

        Call(Object response) {
            this(response, null);
        }

        Call(Object response, RuntimeException failure) {
            this.response = response;
            this.failure = failure;
        }

        public Object execute() {
            if (failure != null) throw failure;
            return response;
        }
    }

    /** A response that hands its body out through body(). */
    public static final class Response {
        private final Object body;

        Response(Object body) {
            this.body = body;
        }

        public Object body() {
            return body;
        }
    }

    static Call call(Object body) {
        return new Call(new Response(body));
    }

    /**
     * The response as PineDrama's general request service hands it back (48.3.4's X.0QXl): no
     * body(), its fields renamed, the body the one held as a plain Object.
     */
    public static final class RenamedResponse {
        private final Status LIZ = new Status(200);
        private final Object LIZIZ;

        RenamedResponse(Object body) {
            this.LIZIZ = body;
        }
    }

    /**
     * PineDrama's general request service (com.bytedance.ttnet.INetworkApi): any path, with the
     * query and form as maps, its answer's body a JSON string. It carries no request
     * annotations, so each request logs its path and maps.
     */
    public static final class Network {
        private final Account account;

        Network(Account account) {
            this.account = account;
        }

        public Call doGet(boolean addCommonParam, int maxLength, String url, Map<String, String> query,
                List<Object> headers, Object extraInfo) {
            account.log("doGet " + url + " " + query + (addCommonParam ? "" : " without the app's query"));
            if (account.dropping.getAsBoolean()) return new Call(null, Account.dropped());
            if (!"/aweme/v1/notice/multi/".equals(url)) throw new AssertionError("asked " + url);
            return new Call(new RenamedResponse(account.noticeList(query)));
        }

        public Call doPost(int maxLength, String url, Map<String, String> query, Map<String, String> fields,
                List<Object> headers, Object extraInfo) {
            account.log("doPost " + url + " " + fields + (query.isEmpty() ? "" : " query " + query));
            if (account.dropping.getAsBoolean()) return new Call(null, Account.dropped());
            if (!"/aweme/v1/notice/del/".equals(url)) throw new AssertionError("posted " + url);
            if (!fields.isEmpty()) throw new AssertionError("a notice delete has no form: " + fields);
            return new Call(new RenamedResponse(account.deleteNotice(query.get("notice_id"))));
        }
    }

    /** The observer X.0VT7 takes (48.3.4's X.0J3C): the cleanup subscribes with a proxy of it. */
    public interface Observer {
        void onSubscribe(Object disposable);

        void onNext(Object value);

        void onError(Throwable error);

        void onComplete();
    }

    /** What X.0VT7 implements (48.3.4's X.0AxH), its subscribe renamed LIZ. */
    public interface ObservableSource {
        void LIZ(Observer observer);
    }

    /** The observer X.0VSy takes (48.3.4's X.0VQE), answering once with onSuccess. */
    public interface SingleObserver {
        void onSubscribe(Object disposable);

        void onSuccess(Object value);

        void onError(Throwable error);
    }

    /** What X.0VSy implements (48.3.4's X.0VQ6), its subscribe renamed LIZ. */
    public interface SingleSource {
        void LIZ(SingleObserver observer);
    }

    /** An X.0VT7 that answers {@code value} or fails with {@code error}, now or from another thread. */
    public static final class Observable implements ObservableSource {
        private final Object value;
        private final Throwable error;
        private final long laterMs;

        Observable(Object value, Throwable error, long laterMs) {
            this.value = value;
            this.error = error;
            this.laterMs = laterMs;
        }

        @Override
        public void LIZ(Observer observer) {
            observer.onSubscribe(null);
            later(laterMs, () -> {
                if (error != null) {
                    observer.onError(error);
                    return;
                }
                if (value != null) observer.onNext(value);
                observer.onComplete();
            });
        }
    }

    /** An X.0VSy that answers {@code value} with onSuccess, or fails with {@code error}. */
    public static final class Single implements SingleSource {
        private final Object value;
        private final Throwable error;

        Single(Object value, Throwable error) {
            this.value = value;
            this.error = error;
        }

        @Override
        public void LIZ(SingleObserver observer) {
            observer.onSubscribe(null);
            if (error != null) {
                observer.onError(error);
            } else {
                observer.onSuccess(value);
            }
        }
    }

    private static void later(long ms, Runnable answer) {
        if (ms <= 0) {
            answer.run();
            return;
        }
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException ignored) {
                return;
            }
            answer.run();
        });
        thread.setDaemon(true);
        thread.start();
    }

    static Observable observable(Object value) {
        return new Observable(value, null, 0);
    }

    static Single single(Object value) {
        return new Single(value, null);
    }

    /** A video (com.ss.android.ugc.aweme.feed.model.Aweme), with when it was posted (0 when the list doesn't say). */
    public static final class Aweme {
        public final String aid;
        private final long createTime;
        private final String desc;

        Aweme(String aid) {
            this(aid, 0L);
        }

        Aweme(String aid, long createTime) {
            this(aid, createTime, null);
        }

        Aweme(String aid, long createTime, String desc) {
            this.aid = aid;
            this.createTime = createTime;
            this.desc = desc;
        }

        public String getAid() {
            return aid;
        }

        public long getCreateTime() {
            return createTime;
        }

        public String getDesc() {
            return desc;
        }
    }

    /** An entry that holds a video rather than being one, as other lists in the app keep them. */
    public static final class Entry {
        private final Aweme aweme;

        Entry(String aid) {
            this.aweme = new Aweme(aid);
        }

        public Aweme getAweme() {
            return aweme;
        }
    }

    /** A stand-in for the upvote_scene the Reposts tab sends on your own profile (its MY_UPVOTE_TAB). */
    static final int OWN_REPOSTS_TAB = 201;

    /** com.ss.android.ugc.aweme.base.api.BaseResponse: its status code as a field, with no getter. */
    public static class Status {
        public int status_code;

        Status(int code) {
            status_code = code;
        }
    }

    /** com.ss.android.ugc.aweme.upvote.model.RepostListResponse. */
    public static final class RepostListResponse extends Status {
        public List<Object> repostList;
        public boolean hasMore;
        /** Each listed video's reposts, as the Reposts tab reads them (UpvoteList). */
        public List<Object> upvoteLists;

        RepostListResponse() {
            super(0);
        }
    }

    /** One video's reposts (UpvoteList): the video's id and each repost of it, with who made it and when. */
    public static final class UpvoteList {
        public String itemId;
        public List<Object> upvotes = new ArrayList<>();
    }

    /** One repost (UpvoteStruct). */
    public static final class UpvoteStruct {
        public long createTime;
        public User user;

        UpvoteStruct(String uid, long createTime) {
            this.user = new User(uid);
            this.createTime = createTime;
        }
    }

    /** The account that made a repost (com.ss.android.ugc.aweme.profile.model.User), by its id. */
    public static final class User {
        private final String uid;

        User(String uid) {
            this.uid = uid;
        }

        public String getUid() {
            return uid;
        }
    }

    /** The Favorites list body (AllFavoriteContentResponse), its cursor and flag boxed as 48.3.4 keeps them. */
    public static final class AllFavoriteContentResponse extends Status {
        public List<Object> items;
        public Long maxCursor;
        public Integer hasMore;

        AllFavoriteContentResponse() {
            super(0);
        }
    }

    /**
     * An account with reposts, Favorites and Activity notifications behind the services a
     * cleanup uses. Lists are read by offset; a removal takes the item off. Removing
     * {@link #refuse} answers a non-zero status code instead. Unavailable Favorites never show in
     * the Favorites list and only go with the request that clears them all.
     */
    static final class Account implements AccountCleanupSources.Services {
        final List<String> reposts = new ArrayList<>();
        final List<String> favorites = new ArrayList<>();
        final List<String> unavailable = new ArrayList<>();
        /** Your Activity page's notifications, newest first, each made a minute before the one above. */
        final List<String> notices = new ArrayList<>();
        /** When each notification was made, by nid, in seconds. */
        final Map<String, Long> noticeTimes = new java.util.concurrent.ConcurrentHashMap<>();
        /** What deleting a notification answers instead of deleting it, by nid, as a JSON body. */
        final Map<String, String> noticeDeleteAnswers = new java.util.concurrent.ConcurrentHashMap<>();
        final List<String> requests = new ArrayList<>();
        volatile String refuse;
        volatile boolean refuseUnavailable;
        /** When each video was posted, by id, in seconds; the lists give none for the rest. */
        final Map<String, Long> posted = new java.util.concurrent.ConcurrentHashMap<>();
        /** Each video's caption, by id; the lists give none for the rest. */
        final Map<String, String> captions = new java.util.concurrent.ConcurrentHashMap<>();
        /**
         * When you made each repost, by id, in seconds. A repost with none has only
         * {@link #othersRepostTime}'s repost listed.
         */
        final Map<String, Long> made = new java.util.concurrent.ConcurrentHashMap<>();
        /** When another account reposted each listed video, which is never yours to go by. */
        volatile long othersRepostTime = 1_749_200_000L;
        /**
         * Whether PineDrama drops the requests sent through its general request service now, as
         * its network layer does once the app has been in the background a minute.
         */
        volatile java.util.function.BooleanSupplier dropping = () -> false;

        /** What PineDrama's network layer fails a dropped request with. */
        static RuntimeException dropped() {
            return new IllegalStateException("Drop background requests when went background for 1 minutes");
        }

        /**
         * What the Reposts tab adds to its list request on your own profile. Only a list asked
         * for with all of it says who reposted each video and when; the plain list leaves
         * upvote_lists out, as the server does.
         */
        @Override
        public Map<String, Object> repostTab() {
            Map<String, Object> tab = new LinkedHashMap<>();
            tab.put("upvote_scene", OWN_REPOSTS_TAB);
            tab.put("carrier_type", "[0,1]");
            tab.put("experiment_map", "{\"repost_tab_data_merge\":\"true\"}");
            return tab;
        }

        Account withReposts(int count) {
            for (int index = 0; index < count; index++) reposts.add("r" + index);
            return this;
        }

        Account withFavorites(int count) {
            for (int index = 0; index < count; index++) favorites.add("f" + index);
            return this;
        }

        Account withUnavailableFavorites(int count) {
            for (int index = 0; index < count; index++) unavailable.add("u" + index);
            return this;
        }

        Account withNotices(int count, long newest) {
            for (int index = 0; index < count; index++) {
                notices.add("n" + index);
                noticeTimes.put("n" + index, newest - index * 60L);
            }
            return this;
        }

        /**
         * The Activity page's list as notice/multi answers it: the asked-for group's notifications
         * older than max_time (all of them for 0), a page of the size asked for, with the oldest
         * one's time as min_time for the next page.
         */
        String noticeList(Map<String, String> query) {
            if (!"0".equals(query.get("scenario"))) throw new AssertionError("scenario " + query);
            org.json.JSONObject asked;
            try {
                asked = new org.json.JSONArray(query.get("group_list")).getJSONObject(0);
            } catch (org.json.JSONException notAList) {
                throw new AssertionError("group_list " + query.get("group_list"));
            }
            int group = asked.optInt("group");
            long maxTime = asked.optLong("max_time");
            int count = asked.optInt("count");
            List<String> older = new ArrayList<>();
            synchronized (notices) {
                for (String nid : notices) {
                    if (maxTime == 0 || noticeTimes.get(nid) < maxTime) older.add(nid);
                }
            }
            List<String> shown = older.subList(0, Math.min(count, older.size()));
            StringBuilder list = new StringBuilder();
            long oldest = 0;
            for (String nid : shown) {
                if (list.length() > 0) list.append(',');
                long time = noticeTimes.get(nid);
                oldest = time;
                list.append("{\"nid\":\"").append(nid).append("\",\"type\":31,\"create_time\":").append(time).append('}');
            }
            return "{\"status_code\":0,\"notice_lists\":[{\"group\":" + group + ",\"notice_list\":[" + list
                    + "],\"has_more\":" + (older.size() > shown.size()) + ",\"min_time\":" + oldest
                    + ",\"max_time\":" + maxTime + "}]}";
        }

        String deleteNotice(String nid) {
            String answer = noticeDeleteAnswers.get(nid);
            if (answer != null) return answer;
            Status status = remove(notices, nid);
            return "{\"status_code\":" + status.status_code + "}";
        }

        void log(String request) {
            synchronized (requests) {
                requests.add(request);
            }
        }

        @Override
        public Object network() {
            return new Network(this);
        }

        @Override
        public Object reposts() {
            return service(UpvoteApi.class, requests, (method, arguments) -> {
                if (method.equals("getRepostVideoList") || method.equals("getRepostVideoListMerged")) {
                    int offset = (int) (long) (Long) arguments.get("offset");
                    int count = (Integer) arguments.get("count");
                    boolean asTheTab = method.equals("getRepostVideoListMerged")
                            && arguments.entrySet().containsAll(repostTab().entrySet());
                    RepostListResponse body = new RepostListResponse();
                    body.repostList = new ArrayList<>();
                    body.upvoteLists = asTheTab ? new ArrayList<>() : null;
                    for (String id : page(reposts, offset, count)) {
                        body.repostList.add(new Aweme(id, posted.getOrDefault(id, 0L), captions.get(id)));
                        if (!asTheTab) continue;
                        UpvoteList upvotes = new UpvoteList();
                        upvotes.itemId = id;
                        upvotes.upvotes.add(new UpvoteStruct("8123", othersRepostTime));
                        Long yours = made.get(id);
                        if (yours != null) upvotes.upvotes.add(new UpvoteStruct((String) arguments.get("user_id"), yours));
                        body.upvoteLists.add(upvotes);
                    }
                    body.hasMore = offset + count < reposts.size();
                    return observable(body);
                }
                if (method.equals("deleteUpvote")) return single(remove(reposts, (String) arguments.get("item_id")));
                throw new AssertionError("asked " + method);
            });
        }

        @Override
        public Object favorites() {
            return service(FavoritesApi.class, requests, (method, arguments) -> {
                if (method.equals("LJIIIZ")) {
                    return observable(videoList(favorites, (int) (long) (Long) arguments.get("cursor"),
                            (Integer) arguments.get("count")));
                }
                return observable(remove(favorites, (String) arguments.get("aweme_id")));
            });
        }

        @Override
        public Object unavailableFavorites() {
            return service(UnavailableFavoritesApi.class, requests, (method, arguments) -> {
                if (refuseUnavailable) return observable(new Status(2149));
                synchronized (unavailable) {
                    unavailable.clear();
                }
                return observable(new Status(0));
            });
        }

        private Status remove(List<String> list, String id) {
            if (id != null && id.equals(refuse)) return new Status(2149);
            synchronized (list) {
                list.remove(id);
            }
            return new Status(0);
        }

        private static List<String> page(List<String> list, int offset, int count) {
            synchronized (list) {
                if (offset >= list.size()) return new ArrayList<>();
                return new ArrayList<>(list.subList(offset, Math.min(list.size(), offset + count)));
            }
        }

        private AllFavoriteContentResponse videoList(List<String> list, int cursor, int count) {
            AllFavoriteContentResponse body = new AllFavoriteContentResponse();
            body.items = new ArrayList<>();
            for (String id : page(list, cursor, count)) {
                body.items.add(new Aweme(id, posted.getOrDefault(id, 0L), captions.get(id)));
            }
            body.maxCursor = (long) (cursor + count);
            body.hasMore = cursor + count < list.size() ? 1 : 0;
            return body;
        }
    }
}
