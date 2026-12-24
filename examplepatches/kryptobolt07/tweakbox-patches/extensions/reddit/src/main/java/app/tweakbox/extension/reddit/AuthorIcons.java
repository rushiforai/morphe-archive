package app.tweakbox.extension.reddit;

import android.util.Log;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Authors' own avatars for recovered posts and comments, read the way Reddit reads them: its
 * {@code ProfileDetailsByNames} query, sent through the app's own network stack with the same request headers as the
 * reply being filled. Archive records carry no avatars. Accounts that no longer exist keep Reddit's default avatar.
 */
final class AuthorIcons implements ArchiveModel.Icons {
    private static final String LOG_TAG = "TweakboxRecover";
    private static final String OPERATION = "ProfileDetailsByNames";
    private static final String HASH = "d873db407c1e599ee5ffea7462bc82e53993c3fd9932baafd465d2c0c48fe671";
    private static final String SUB_OPERATION = "GetSubredditListByIds";
    private static final String SUB_HASH = "87a35a37b589730fc6c34e462b60996ec928e6d6b75e0498bb4e2107f73efdd1";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private static final int BATCH = 25;
    private static final int MAX_LOOKUPS = 75;
    /** Lower-case name to icon url; an empty string marks a name Reddit had no icon for. */
    private static final Map<String, String> KNOWN = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(256, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > 3000;
                }
            });
    private static final ThreadLocal<ArchiveModel.Icons> CURRENT = new ThreadLocal<>();

    /** Sends one lookup: with the reply being filled, or on its own for a picker. */
    interface Sender {
        Response proceed(Request request) throws java.io.IOException;
    }

    private final Sender chain;
    private final Request template;

    private AuthorIcons(Sender chain, Request template) {
        this.chain = chain;
        this.template = template;
    }

    /** The last signed-in request to Reddit, whose headers a picker's lookups reuse. Kept in memory only. */
    private static volatile Request signedIn;

    private static final class Own {
        static final okhttp3.OkHttpClient HTTP = SignedOutToken.plainClient(10);
        static final java.util.concurrent.ExecutorService POOL = java.util.concurrent.Executors.newSingleThreadExecutor(
                work -> {
                    Thread thread = new Thread(work, "tweakbox-name-icons");
                    thread.setDaemon(true);
                    return thread;
                });
    }

    static void learn(Request request) {
        String auth = request.header("Authorization");
        if (auth == null || auth.isEmpty() || request.header(SignedOutInterceptor.ROUTE_HEADER) != null) return;
        signedIn = request;
    }

    /** True once Reddit was asked for this author, whether or not they have an avatar. */
    static boolean asked(String author) { return KNOWN.containsKey(author.toLowerCase(Locale.ROOT)); }

    /** Looks up these authors, and the communities seen without an icon, then runs {@code done} if any were new. */
    static void load(Collection<String> authors, Runnable done) {
        Request source = signedIn;
        if (source == null || authors.isEmpty() && WANTED.isEmpty()) return;
        List<String> names = new ArrayList<>(authors);
        Own.POOL.execute(() -> {
            if (signedIn == null) return;
            int before = KNOWN.size() + COMMUNITIES.size();
            Request.Builder clean = source.newBuilder();
            for (String header : new String[]{"Content-Length", "Content-Encoding", "Host"}) clean.removeHeader(header);
            AuthorIcons lookups = new AuthorIcons(request -> Own.HTTP.newCall(request).execute(), clean.build());
            lookups.prefetch(names);
            lookups.prefetchCommunityIds(null);
            if (done != null && KNOWN.size() + COMMUNITIES.size() != before) done.run();
        });
    }

    /** Lookups for one intercepted reply, reusing its request's headers and account. */
    static AuthorIcons forRequest(Interceptor.Chain chain, Request template) {
        return new AuthorIcons(chain::proceed, template);
    }

    /** The lookups of the reply being built on this thread, or cached icons only. */
    static ArchiveModel.Icons current() {
        ArchiveModel.Icons icons = CURRENT.get();
        return icons != null ? icons : AuthorIcons::cached;
    }

    /** One other Reddit read with this reply's own request headers and account. Null when it is not answered. */
    JSONObject query(String op, String id, JSONObject vars) throws java.io.IOException, org.json.JSONException {
        return SavedPages.query(chain, template, op, id, vars);
    }

    /** Looks up avatars with the lookups of the reply being built on this thread, if any. */
    static void prefetchCurrent(Collection<String> names) {
        ArchiveModel.Icons icons = CURRENT.get();
        if (icons instanceof AuthorIcons) ((AuthorIcons) icons).prefetch(names);
    }

    /** Runs {@code work} with these lookups as {@link #current()}. */
    <T> T run(java.util.concurrent.Callable<T> work) throws Exception {
        CURRENT.set(this);
        try {
            return work.call();
        } finally {
            CURRENT.remove();
        }
    }

    static void clear() {
        signedIn = null;
        KNOWN.clear();
        COMMUNITIES.clear();
        CLOSED_COMMUNITIES.clear();
        WANTED.clear();
    }

    private static final Map<String, JSONObject> COMMUNITIES = Collections.synchronizedMap(
            new LinkedHashMap<String, JSONObject>(64, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, JSONObject> eldest) {
                    return size() > 600;
                }
            });
    /** Confirmed unavailable communities (t5_ ids and lower-case names) returned by GetSubredditListByIds. */
    private static final Map<String, Boolean> CLOSED_COMMUNITIES = Collections.synchronizedMap(
            new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > 256;
                }
            });
    private static final int COMMUNITY_BATCH = 50;
    /** Communities a profile's index has seen (t5_ id to name) whose icons Reddit has not been asked for yet. */
    private static final Map<String, String> WANTED = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(64, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > 400;
                }
            });
    /** Most communities added to one reply's lookups from {@link #WANTED}. */
    static final int WANTED_PER_REPLY = 100;

    /** Remembers a community seen in a profile's rows so a later reply can fetch its icon with the others. */
    static void wantCommunity(String id, String name) {
        if (id == null || name == null || name.isEmpty() || !id.matches("t5_[a-z0-9]{1,13}")) return;
        String lowerId = id.toLowerCase(Locale.ROOT);
        if (known(lowerId, name)) return;
        WANTED.put(lowerId, name);
    }

    private static boolean known(String lowerId, String name) {
        String lowerName = name.toLowerCase(Locale.ROOT);
        return community(lowerId) != null || community(lowerName) != null
                || CLOSED_COMMUNITIES.containsKey(lowerId) || CLOSED_COMMUNITIES.containsKey(lowerName)
                || COMMUNITIES.containsKey(lowerId);
    }

    /** Takes up to {@code max} wanted communities that are still unresolved, oldest first. */
    static Map<String, String> takeWanted(int max) {
        Map<String, String> out = new LinkedHashMap<>();
        synchronized (WANTED) {
            java.util.Iterator<Map.Entry<String, String>> it = WANTED.entrySet().iterator();
            while (it.hasNext() && out.size() < max) {
                Map.Entry<String, String> entry = it.next();
                it.remove();
                if (!known(entry.getKey(), entry.getValue())) out.put(entry.getKey(), entry.getValue());
            }
        }
        return out;
    }

    static void rememberIcon(String name, String raw) {
        if (name.isEmpty()) return;
        String url = ActivityCards.sanitizeRedditUrl(raw);
        if (!url.isEmpty()) COMMUNITIES.putIfAbsent(name.toLowerCase(Locale.ROOT),
                new JSONObject(Collections.singletonMap("community_icon", url)));
    }

    static JSONObject community(String nameOrId) {
        if (nameOrId == null || nameOrId.isEmpty()) return null;
        JSONObject found = COMMUNITIES.get(nameOrId.toLowerCase(Locale.ROOT));
        return found == null || found.length() == 0 ? null : found;
    }

    static boolean isClosedCommunity(String idOrName) {
        if (idOrName == null || idOrName.isEmpty()) return false;
        String value = idOrName.startsWith("r/") ? idOrName.substring(2) : idOrName;
        return Boolean.TRUE.equals(CLOSED_COMMUNITIES.get(value.toLowerCase(Locale.ROOT)));
    }

    /** Looks up communities by t5_ id (and optional display name map) using Reddit's native GraphQL query. */
    static void prefetchCommunityIdsCurrent(Map<String, String> idToName) {
        ArchiveModel.Icons icons = CURRENT.get();
        if (icons instanceof AuthorIcons) ((AuthorIcons) icons).prefetchCommunityIds(idToName);
    }

    void prefetchCommunityIds(Map<String, String> requested) {
        Map<String, String> idToName = new LinkedHashMap<>();
        if (requested != null) idToName.putAll(requested);
        idToName.putAll(takeWanted(WANTED_PER_REPLY));
        if (idToName.isEmpty()) return;
        List<String> wanted = new ArrayList<>();
        for (Map.Entry<String, String> entry : idToName.entrySet()) {
            String id = entry.getKey();
            if (id == null || !id.matches("t5_[a-z0-9]{1,13}")) continue;
            String lowerId = id.toLowerCase(Locale.ROOT);
            if (!COMMUNITIES.containsKey(lowerId) && !CLOSED_COMMUNITIES.containsKey(lowerId)
                    && !wanted.contains(lowerId)) {
                wanted.add(lowerId);
            }
        }
        for (List<String> batch : Archive.batches(wanted, COMMUNITY_BATCH)) {
            if (!lookupCommunities(batch, idToName)) break;
        }
    }

    private boolean lookupCommunities(List<String> ids, Map<String, String> idToName) {
        try {
            JSONObject body = new JSONObject()
                    .put("operationName", SUB_OPERATION)
                    .put("variables", new JSONObject().put("subredditIds", new JSONArray(ids)))
                    .put("extensions", new JSONObject().put("persistedQuery",
                            new JSONObject().put("version", 1).put("sha256Hash", SUB_HASH)));
            Request request = template.newBuilder()
                    .header("X-APOLLO-OPERATION-NAME", SUB_OPERATION)
                    .header("X-APOLLO-OPERATION-ID", SUB_HASH)
                    .removeHeader("Content-Encoding")
                    .removeHeader("Content-Length")
                    .post(RequestBody.create(body.toString(), JSON))
                    .build();
            JSONArray list;
            try (Response response = chain.proceed(request)) {
                ResponseBody reply = response.body();
                if (response.code() != 200 || reply == null) return false;
                JSONObject data = new JSONObject(TweakboxNetwork.readBoundedUtf8(reply, 2L * 1024 * 1024)).optJSONObject("data");
                list = data == null ? null : data.optJSONArray("subredditsInfoByIds");
            }
            if (list == null) return false;
            for (int i = 0; i < ids.size(); i++) {
                String id = ids.get(i);
                JSONObject item = i < list.length() ? list.optJSONObject(i) : null;
                String name = idToName.get(id);
                if (item != null && "Subreddit".equals(item.optString("__typename"))) {
                    JSONObject normalized = normalizeCommunity(item);
                    COMMUNITIES.put(id, normalized);
                    String resolvedName = normalized.optString("display_name", "");
                    if (!resolvedName.isEmpty()) COMMUNITIES.put(resolvedName.toLowerCase(Locale.ROOT), normalized);
                    if (name != null && !name.isEmpty()) COMMUNITIES.putIfAbsent(name.toLowerCase(Locale.ROOT), normalized);
                } else {
                    COMMUNITIES.putIfAbsent(id, new JSONObject());
                    if (item != null && "UnavailableSubreddit".equals(item.optString("__typename"))) {
                        CLOSED_COMMUNITIES.put(id, Boolean.TRUE);
                        if (name != null && !name.isEmpty()) {
                            CLOSED_COMMUNITIES.put(name.toLowerCase(Locale.ROOT), Boolean.TRUE);
                        }
                    }
                }
            }
            return true;
        } catch (Exception failed) {
            Log.w(LOG_TAG, "Community icons unavailable (" + failed.getClass().getSimpleName() + ")");
            return false;
        }
    }

    private static JSONObject normalizeCommunity(JSONObject sub) throws org.json.JSONException {
        JSONObject out = new JSONObject();
        String name = sub.optString("name", "");
        if (!name.isEmpty()) out.put("display_name", name);
        String title = sub.optString("title", "");
        if (!title.isEmpty()) out.put("title", title);
        String desc = sub.optString("publicDescriptionText", "");
        if (!desc.isEmpty()) out.put("public_description", desc);
        if (!sub.isNull("subscribersCount")) out.put("subscribers", sub.optDouble("subscribersCount", 0));
        JSONObject styles = sub.optJSONObject("styles");
        if (styles != null) {
            String icon = ArchiveModel.url(styles.optString("icon"));
            if (icon == null && styles.optJSONObject("legacyIcon") != null) {
                icon = ArchiveModel.url(styles.optJSONObject("legacyIcon").optString("url"));
            }
            if (icon != null) out.put("community_icon", icon);
            String primary = ActivityCards.validHex(styles.optString("primaryColor", ""));
            if (primary != null) out.put("primary_color", primary);
        }
        return out;
    }

    private static String cached(String lowerName) {
        String icon = KNOWN.get(lowerName);
        return icon == null || icon.isEmpty() ? null : icon;
    }

    @Override
    public String of(String lowerName) {
        return cached(lowerName);
    }

    /** Looks up the avatars of authors not seen yet. Blocks: never on the main thread. */
    void prefetch(Collection<String> names) {
        List<String> wanted = new ArrayList<>();
        for (String name : names) {
            if (ArchiveModel.deletedName(name) || !name.matches("[A-Za-z0-9_-]{2,20}")) continue;
            String lower = name.toLowerCase(Locale.ROOT);
            if (!KNOWN.containsKey(lower) && !wanted.contains(lower)) wanted.add(lower);
            if (wanted.size() >= MAX_LOOKUPS) break;
        }
        for (List<String> batch : Archive.batches(wanted, BATCH)) {
            if (!lookup(batch)) break;
        }
    }

    private boolean lookup(List<String> names) {
        try {
            JSONObject body = new JSONObject()
                    .put("operationName", OPERATION)
                    .put("variables", new JSONObject()
                            .put("profileNames", new JSONArray(names))
                            .put("includeRedditHandleInfo", true)
                            .put("includeVerificationStatus", true)
                            .put("includeAllowedCommentMedia", false))
                    .put("extensions", new JSONObject().put("persistedQuery",
                            new JSONObject().put("version", 1).put("sha256Hash", HASH)));
            Request request = template.newBuilder()
                    .header("X-APOLLO-OPERATION-NAME", OPERATION)
                    .header("X-APOLLO-OPERATION-ID", HASH)
                    .removeHeader("Content-Encoding")
                    .removeHeader("Content-Length")
                    .post(RequestBody.create(body.toString(), JSON))
                    .build();
            JSONArray profiles;
            try (Response response = chain.proceed(request)) {
                ResponseBody reply = response.body();
                if (response.code() != 200 || reply == null) return false;
                JSONObject data = new JSONObject(TweakboxNetwork.readBoundedUtf8(reply, 2L * 1024 * 1024)).optJSONObject("data");
                profiles = data == null ? null : data.optJSONArray("profilesByNames");
            }
            if (profiles == null) return false;
            for (String name : names) KNOWN.put(name, "");
            for (int i = 0; i < profiles.length(); i++) {
                JSONObject profile = profiles.optJSONObject(i);
                if (profile == null) continue;
                JSONObject redditor = profile.optJSONObject("redditorInfo");
                String prefixed = redditor == null ? "" : redditor.optString("prefixedName", "");
                String name = prefixed.startsWith("u/") ? prefixed.substring(2)
                        : profile.optString("name", "").replaceFirst("^u_", "");
                JSONObject styles = profile.optJSONObject("styles");
                String icon = styles == null ? null : ArchiveModel.url(styles.optString("icon"));
                if (icon == null && styles != null && styles.optJSONObject("legacyIcon") != null) {
                    icon = ArchiveModel.url(styles.optJSONObject("legacyIcon").optString("url"));
                }
                if (!name.isEmpty() && icon != null) KNOWN.put(name.toLowerCase(Locale.ROOT), icon);
            }
            return true;
        } catch (Exception failed) {
            Log.w(LOG_TAG, "Author icons unavailable (" + failed.getClass().getSimpleName() + ")");
            return false;
        }
    }
}
