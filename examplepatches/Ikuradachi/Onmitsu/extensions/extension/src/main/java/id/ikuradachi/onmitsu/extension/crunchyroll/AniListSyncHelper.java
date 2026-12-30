package id.ikuradachi.onmitsu.extension.crunchyroll;

import android.app.Application;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Updates AniList progress when an episode is mostly watched. All work runs on one background
 * thread and does nothing until the user connects an account.
 */
@SuppressWarnings("unused")
public final class AniListSyncHelper {
    private static final String TAG = "OnmitsuAniList";
    private static final long TIMEOUT_SECONDS = 60;

    private static final String CLIENT_ID = "61622";
    private static final String LOGIN_URL =
            "https://anilist.co/api/v2/oauth/authorize?client_id=" + CLIENT_ID + "&response_type=token";

    private static final double WATCHED = 0.8;
    static final String OFF = AniListStore.OFF;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Executor WORKER = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new PriorityBlockingQueue<>(), task -> {
        Thread thread = new Thread(task, TAG);
        thread.setDaemon(true);
        return thread;
    });
    private static final Executor DISK = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, TAG + "Disk");
        thread.setDaemon(true);
        return thread;
    });

    private static final AniListStore STORE = new AniListStore(
            AniListSyncHelper::file, DISK, System::currentTimeMillis, (m, t) -> Log.w(TAG, m, t));
    private static final AniListClient CLIENT = new AniListClient(
            AniListClient.API_URL, AniListClient.EPISODES_URL,
            () -> STORE.get(AniListStore.TOKEN),
            AniListClient.API_TIMEOUT_MS, AniListClient.ANIZIP_TIMEOUT_MS,
            System::currentTimeMillis, (m, t) -> Log.w(TAG, m, t));
    private static final AniListSyncQueue QUEUE = new AniListSyncQueue(
            STORE,
            CLIENT::syncMedia,
            () -> {
                disconnect();
                toast("AniList disconnected, connect again");
            },
            synced -> {
                if (synced.progress > 0) {
                    toast("AniList: " + synced.title + " \u2192 episode " + synced.progress);
                }
            },
            System::currentTimeMillis,
            (m, t) -> Log.w(TAG, m, t));

    private static volatile Object contentService;

    // Used only on the worker thread.
    private static final Map<String, Object> PANELS = new HashMap<>();
    private static final Map<String, Exception> CHECKED = new HashMap<>();
    private static final Runnable RETRY = () -> WORKER.execute(new Job(true, () -> {
        try {
            Object service = contentService;
            if (service == null || STORE.get(AniListStore.TOKEN) == null) return;
            sync(service);
        } catch (Throwable t) {
            Log.w(TAG, "retry failed", t);
        }
    }));

    private AniListSyncHelper() {}

    /** Work for the background thread. Syncing goes before anything the user asked to see. */
    private static final class Job implements Runnable, Comparable<Job> {
        private static final AtomicLong COUNT = new AtomicLong();

        private final boolean sync;
        private final long order = COUNT.incrementAndGet();
        private final Runnable work;

        Job(boolean sync, Runnable work) {
            this.sync = sync;
            this.work = work;
        }

        @Override
        public void run() {
            work.run();
        }

        @Override
        public int compareTo(Job other) {
            return sync != other.sync ? (sync ? -1 : 1) : Long.compare(order, other.order);
        }
    }

    /** An AniList title the user can choose. */
    static final class Option {
        final int id;
        final String text;

        Option(int id, String text) {
            this.id = id;
            this.text = text;
        }
    }

    /** Receives a result on the main thread, or the reason there is none. */
    interface Callback<T> {
        void done(T result, String error);
    }

    private static final class Season {
        String id;
        String series;
        String title;
        String original;
        final List<String> ids = new ArrayList<>();
        final List<AniListMatcher.Episode> episodes = new ArrayList<>();
    }

    // Hooks. They must return immediately and never throw.

    /** Called on every playhead save: on play, on pause and every 10 seconds. */
    public static void onSavePlayhead(Object service, Object body) {
        contentService = service;
        WORKER.execute(new Job(true, () -> {
            try {
                if (STORE.get(AniListStore.TOKEN) == null) return;
                onPositions(service, Collections.singletonMap(
                        (String) get(body, "getContentId"), (Long) get(body, "getPlayhead")));
            } catch (Throwable t) {
                Log.w(TAG, "playhead failed", t);
            }
        }));
    }

    /** Called when positions from offline viewing are uploaded. */
    public static void onSavePlayheadBatch(Object service, Object body) {
        contentService = service;
        WORKER.execute(new Job(true, () -> {
            try {
                if (STORE.get(AniListStore.TOKEN) == null) return;
                Map<String, Long> positions = new HashMap<>();
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) get(body, "getBatch")).entrySet()) {
                    positions.put((String) entry.getKey(), (Long) get(entry.getValue(), "getPlayhead"));
                }
                onPositions(service, positions);
            } catch (Throwable t) {
                Log.w(TAG, "playhead batch failed", t);
            }
        }));
    }

    /** Called when an anime page loads a season; keeps the service for checks before playback. */
    public static void onGetEpisodes(Object service) {
        contentService = service;
    }

    /** Called when an episode, season, or series is marked as watched. */
    public static void onMarkAsWatched(Object service, String contentIds) {
        contentService = service;
        if (contentIds == null || contentIds.isEmpty()) return;
        WORKER.execute(new Job(true, () -> {
            try {
                if (STORE.get(AniListStore.TOKEN) == null) return;
                // Saved first, so a failed Crunchyroll request or a closed app does not lose the mark.
                STORE.record(Collections.singletonMap(
                        AniListStore.MARK + contentIds, Long.toString(System.currentTimeMillis())));
                QUEUE.clearMarkBackoff(contentIds);
                sync(service);
            } catch (Throwable t) {
                Log.w(TAG, "mark as watched failed", t);
            }
        }));
    }

    /** Saves the marked episodes as pending; throws if some could not be loaded. */
    private static void onMarked(Object service, String contentIds) throws Exception {
        List<String> ids = new ArrayList<>();
        List<?> panels = null;
        Exception failure = null;
        try {
            panels = data(call(service, "getPanels", contentIds, null));
        } catch (Exception e) {
            if (contentIds.contains(",")) throw e;
            Log.w(TAG, "getPanels failed for " + contentIds + ", trying as series", e);
            failure = e;
        }
        if (panels == null || panels.isEmpty()) {
            if (!contentIds.contains(",")) {
                Exception skipped = collectSeries(service, contentIds, ids);
                if (skipped != null || !ids.isEmpty()) failure = skipped;
            }
        } else {
            for (Object panel : panels) {
                String id = (String) get(panel, "getId");
                String type = String.valueOf(get(panel, "getResourceType"));
                if ("episode".equals(type)) {
                    if (id != null && !id.isEmpty()) {
                        PANELS.put(id, panel);
                        ids.add(id);
                    }
                } else if ("series".equals(type)) {
                    if (id != null && !id.isEmpty()) {
                        Exception skipped = collectSeries(service, id, ids);
                        if (skipped != null) failure = skipped;
                    }
                }
            }
        }
        Map<String, String> newlyPending = new HashMap<>();
        for (String id : ids) {
            if (id == null || id.isEmpty() || STORE.isUnmatched(id)
                    || STORE.get(AniListStore.DONE + id) != null
                    || STORE.get(AniListStore.PENDING + id) != null) {
                continue;
            }
            newlyPending.put(AniListStore.PENDING + id, "");
        }
        if (!newlyPending.isEmpty()) {
            CHECKED.clear();
            STORE.record(newlyPending);
        }
        if (failure != null) throw failure;
    }

    /** Returns the failure of a season that could not be loaded, or null. */
    private static Exception collectSeries(Object service, String seriesId, List<String> ids) throws Exception {
        Exception failure = null;
        for (Object season : data(call(service, "getSeasons", seriesId))) {
            String seasonId = (String) get(season, "getId");
            if (seasonId == null || seasonId.isEmpty()) continue;
            try {
                ids.addAll(loadSeason(service, seasonId).ids);
            } catch (Exception e) {
                Log.w(TAG, "could not load season " + seasonId + " of series " + seriesId, e);
                failure = e;
            }
        }
        return failure;
    }

    private static void sync(Object service) {
        CHECKED.values().removeIf(Objects::nonNull);
        long marksRetryAt = QUEUE.expandMarks(contentIds -> onMarked(service, contentIds));
        long retryAt = AniListSyncQueue.earliest(
                QUEUE.syncPending(id -> findMatch(service, id)), marksRetryAt);
        MAIN.removeCallbacks(RETRY);
        if (retryAt > 0) MAIN.postDelayed(RETRY, Math.max(1L, retryAt - System.currentTimeMillis()));
    }

    private static void onPositions(Object service, Map<String, Long> seconds) {
        Map<String, String> newlyPending = new HashMap<>();
        for (Map.Entry<String, Long> position : seconds.entrySet()) {
            String id = position.getKey();
            if (id == null || STORE.isUnmatched(id)
                    || STORE.get(AniListStore.DONE + id) != null
                    || STORE.get(AniListStore.PENDING + id) != null) {
                continue;
            }
            try {
                long duration = (Long) get(metadata(service, id), "getDurationMs");
                if (duration > 0 && position.getValue() * 1000 >= duration * WATCHED) {
                    newlyPending.put(AniListStore.PENDING + id, "");
                }
            } catch (AniListClient.PermanentSyncException e) {
                Log.w(TAG, "no duration for " + id, e);
                STORE.markUnmatched(id);
            } catch (Exception e) {
                Log.w(TAG, "no duration for " + id, e);
            }
        }
        if (!newlyPending.isEmpty()) {
            CHECKED.clear();
            STORE.record(newlyPending);
        }

        sync(service);
    }

    // Matching.

    /** Returns "mediaId:episode:season", or null if the episode has no clear match. */
    private static String findMatch(Object service, String id) throws Exception {
        Object meta = metadata(service, id);
        String season = (String) get(meta, "getSeasonId");
        if (season == null || season.isEmpty()) return null;
        Object original = original(meta);
        String origSeason = null;
        if (original != null) {
            String origId = (String) get(original, "getAssetId");
            String candidateSeason = (String) get(original, "getSeasonId");
            if (origId != null && !origId.isEmpty() && candidateSeason != null && !candidateSeason.isEmpty()) {
                id = origId;
                origSeason = candidateSeason;
            }
        }
        String canonicalSeason = origSeason != null ? origSeason : season;
        STORE.recordOriginal(season, canonicalSeason);
        season = canonicalSeason;
        if (OFF.equals(STORE.get(AniListStore.CHOICE + season))) return null;
        if (STORE.get(AniListStore.MATCH + id) == null && !STORE.isUnmatchedSeason(season)) {
            if (CHECKED.containsKey(season)) {
                Exception failure = CHECKED.get(season);
                if (failure != null) throw failure;
            } else {
                try {
                    matchSeason(loadSeason(service, season));
                    CHECKED.put(season, null);
                } catch (Exception e) {
                    CHECKED.put(season, e);
                    throw e;
                }
            }
        }
        return STORE.get(AniListStore.MATCH + id);
    }

    /** The original-language version of an episode. Dubs can have other names and dates. */
    private static Object original(Object meta) throws Exception {
        List<?> versions = (List<?>) get(meta, "getVersions");
        if (versions != null) {
            for (Object version : versions) {
                if (Boolean.TRUE.equals(get(version, "getOriginal"))) return version;
            }
        }
        return null;
    }

    private static Season loadSeason(Object service, String seasonId) throws Exception {
        Season season = new Season();
        season.id = seasonId;
        season.original = seasonId;
        List<String> ids = new ArrayList<>();
        for (Object episode : data(call(service, "getEpisodes", seasonId))) {
            ids.add((String) get(episode, "getId"));
        }
        // Only panels have the air date.
        Map<String, Object> panels = new HashMap<>();
        if (!ids.isEmpty()) {
            for (Object panel : data(call(service, "getPanels", String.join(",", ids), null))) {
                panels.put((String) get(panel, "getId"), panel);
            }
            PANELS.putAll(panels);
        }
        for (String id : ids) {
            Object panel = panels.get(id);
            if (panel == null) continue;
            Object meta = get(panel, "getEpisodeMetadata");
            if (season.ids.isEmpty()) {
                season.series = (String) get(meta, "getParentTitle");
                season.title = (String) get(meta, "getSeasonTitle");
            }
            Object original = original(meta);
            if (original != null && season.original.equals(seasonId)) {
                String origSeason = (String) get(original, "getSeasonId");
                if (origSeason != null && !origSeason.isEmpty()) season.original = origSeason;
            }
            season.ids.add(id);
            season.episodes.add(new AniListMatcher.Episode((String) get(panel, "getTitle"),
                    AniListClient.parseDate((String) get(meta, "getEpisodeAirDate"))));
        }
        if (season.ids.isEmpty()) throw new IOException("no episodes in season " + seasonId);
        return season;
    }

    private static void matchSeason(Season season) throws Exception {
        String choice = STORE.get(AniListStore.CHOICE + season.id);
        Map<Integer, AniListMatcher.Ref> matches = choice == null
                ? CLIENT.matchEpisodes(season.episodes, season.series, season.title)
                : CLIENT.matchChosen(season.episodes, choice);
        Map<String, String> saved = new HashMap<>();
        Set<String> media = new LinkedHashSet<>();
        int matched = 0;
        for (int i = 0; i < season.ids.size(); i++) {
            String key = AniListStore.MATCH + season.ids.get(i);
            AniListMatcher.Ref ref = matches.get(i);
            // The user may have seen the saved match, so a new episode must not change it.
            String match = STORE.get(key);
            if (match == null && ref != null) {
                match = ref.id + ":" + ref.number + ":" + season.id;
                String title = CLIENT.title(ref.id);
                if (title != null) saved.put(AniListStore.TITLE + ref.id, title);
            }
            if (match == null) continue;
            matched++;
            media.add(match.split(":")[0]);
            saved.put(key, match);
        }
        Log.i(TAG, "season " + season.id + ": matched " + matched + " of " + season.ids.size());
        // Without ani.zip a partial match can be shifted by an episode, and saved matches never change.
        if (matched < season.ids.size() && CLIENT.episodeDataMissing()) {
            throw new IOException("ani.zip unavailable for season " + season.id);
        }
        if (!media.isEmpty()) {
            saved.put(AniListStore.SUMMARY + season.id,
                    String.join(",", media) + ":" + matched + ":" + season.ids.size());
        }
        STORE.replaceSeasonMatches(season.id, saved);
    }

    // The AniList line on the anime page. These methods are called on the main thread.

    static boolean isDecided(String seasonId) {
        return STORE.isDecided(seasonId);
    }

    static String describe(String seasonId) {
        return STORE.describe(seasonId);
    }

    static boolean isOff(String seasonId) {
        return STORE.isOff(seasonId);
    }

    static Set<Integer> currentEntries(String seasonId) {
        return STORE.currentEntries(seasonId);
    }

    static void check(String seasonId, Callback<Void> callback) {
        lookUp(callback, () -> {
            matchSeason(originalSeason(seasonId));
            return null;
        });
    }

    /** Titles to choose from: what AniList finds for this season, and the current ones. */
    static void options(String seasonId, Callback<List<Option>> callback) {
        lookUp(callback, () -> {
            Season season = originalSeason(seasonId);
            Map<Integer, Option> options = new LinkedHashMap<>();
            for (String query : AniListMatcher.queries(season.series, season.title == null ? "" : season.title)) {
                CLIENT.addOptions(options, query);
            }
            for (int id : currentEntries(seasonId)) {
                String title = STORE.get(AniListStore.TITLE + id);
                if (!options.containsKey(id)) options.put(id, new Option(id, title == null ? "AniList " + id : title));
            }
            return new ArrayList<>(options.values());
        });
    }

    static void searchTitles(String query, Callback<List<Option>> callback) {
        lookUp(callback, () -> {
            Map<Integer, Option> options = new LinkedHashMap<>();
            CLIENT.addOptions(options, query);
            return new ArrayList<>(options.values());
        });
    }

    /** Saves the user's choice: media IDs separated by commas, OFF, or null to decide automatically again. */
    static void choose(String seasonId, String choice, Callback<Void> callback) {
        lookUp(callback, () -> {
            CHECKED.clear();
            if (OFF.equals(choice)) {
                String target = STORE.offlineOffTarget(seasonId);
                if (target == null) {
                    try {
                        target = originalSeason(seasonId).id;
                    } catch (Exception e) {
                        if (seasonId == null) throw e;
                        Log.w(TAG, "could not resolve original season for " + seasonId + ", disabling directly", e);
                        // The failed lookup may still have found the original season.
                        target = STORE.canonical(seasonId);
                    }
                }
                STORE.forgetMatches(target);
                STORE.clearUnmatched();
                STORE.record(Collections.singletonMap(AniListStore.CHOICE + target, OFF));
                QUEUE.clearItemBackoffs();
                return null;
            }
            Season season = originalSeason(seasonId);
            // Forget first, so a failed lookup cannot leave the old match in use.
            STORE.forgetMatches(season.id);
            STORE.clearUnmatched();
            if (choice == null) {
                CLIENT.clearSearches();
                STORE.remove(AniListStore.CHOICE + season.id);
            } else {
                STORE.record(Collections.singletonMap(AniListStore.CHOICE + season.id, choice));
            }
            QUEUE.clearItemBackoffs();
            matchSeason(season);
            return null;
        });
    }

    private static <T> void lookUp(Callback<T> callback, Callable<T> lookup) {
        WORKER.execute(new Job(false, () -> {
            T result = null;
            String error = null;
            try {
                result = lookup.call();
            } catch (AniListClient.RateLimitException e) {
                error = "AniList: busy, try again in " + (e.waitMs / 1000 + 1) + " s";
            } catch (Exception e) {
                Log.w(TAG, "lookup failed", e);
                error = "AniList: check failed \u00b7 tap to retry or turn off";
            }
            T done = result;
            String reason = error;
            MAIN.post(() -> callback.done(done, reason));
        }));
    }

    private static Season originalSeason(String seasonId) throws Exception {
        Object service = contentService;
        if (service == null) throw new IOException("page not loaded yet");
        String original = STORE.get(AniListStore.ORIGINAL + seasonId);
        Season season = loadSeason(service, original == null ? seasonId : original);
        if (original == null) {
            STORE.recordOriginal(seasonId, season.original);
            if (!season.original.equals(seasonId)) season = loadSeason(service, season.original);
        }
        return season;
    }

    // Login.

    static String user() {
        return STORE.user();
    }

    static void startLogin(Context context) {
        STORE.put(AniListStore.LOGIN_STARTED, Long.toString(System.currentTimeMillis()));
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(LOGIN_URL))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException e) {
            STORE.remove(AniListStore.LOGIN_STARTED);
            toast("No browser found to open AniList");
        }
    }

    /** Accepts a token only shortly after the user tapped Connect, and only once. */
    static void finishLogin(Uri redirect) {
        String started = STORE.get(AniListStore.LOGIN_STARTED);
        STORE.remove(AniListStore.LOGIN_STARTED);
        String token = AniListStore.extractAccessToken(
                redirect == null ? null : redirect.getEncodedFragment());
        if (token == null || !AniListStore.isLoginWindowValid(started, System.currentTimeMillis())) {
            toast("AniList was not connected");
            return;
        }
        WORKER.execute(new Job(true, () -> {
            boolean connected = false;
            try {
                String user = CLIENT.fetchViewer(token);
                STORE.connect(token, user);
                CLIENT.reset();
                QUEUE.resetRetry();
                toast("AniList connected as " + user);
                connected = true;
            } catch (Exception e) {
                Log.w(TAG, "login failed", e);
                toast("AniList was not connected");
            }
            MAIN.post(AniListLoginActivity::refreshRow);
            if (connected) {
                Object service = contentService;
                if (service != null) {
                    try {
                        sync(service);
                    } catch (Throwable t) {
                        Log.w(TAG, "post-login sync failed", t);
                    }
                }
            }
        }));
    }

    private static void disconnect() {
        MAIN.removeCallbacks(RETRY);
        STORE.disconnect();
        MAIN.post(AniListLoginActivity::refreshRow);
    }

    static void deleteAll() {
        MAIN.removeCallbacks(RETRY);
        QUEUE.resetRetry();
        STORE.deleteAll();
        WORKER.execute(new Job(true, () -> {
            PANELS.clear();
            CHECKED.clear();
            CLIENT.reset();
        }));
    }

    // Android helpers.

    private static Application app() throws Exception {
        return (Application) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
    }

    private static File file() throws Exception {
        return new File(app().getNoBackupFilesDir(), "onmitsu_anilist.properties");
    }

    private static void toast(String text) {
        MAIN.post(() -> {
            try {
                Toast.makeText(app(), text, Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Log.w(TAG, "could not show message", e);
            }
        });
    }

    // Crunchyroll service calls.

    private static Object metadata(Object service, String id) throws Exception {
        Object panel = PANELS.get(id);
        if (panel == null) {
            List<?> panels = data(call(service, "getPanels", id, null));
            if (panels.isEmpty()) throw new AniListClient.PermanentSyncException("no panel for " + id);
            panel = panels.get(0);
            PANELS.put(id, panel);
        }
        return get(panel, "getEpisodeMetadata");
    }

    private static Object get(Object target, String getter) throws Exception {
        return target.getClass().getMethod(getter).invoke(target);
    }

    private static List<?> data(Object response) throws Exception {
        return (List<?>) get(response, "getData");
    }

    /** Calls a Kotlin suspend function and blocks until it has a result. */
    private static Object call(Object service, String name, Object... args) throws Exception {
        for (Method method : service.getClass().getMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (!method.getName().equals(name) || types.length != args.length + 1) continue;

            BlockingQueue<Object> result = new LinkedBlockingQueue<>();
            Class<?> continuationType = types[args.length];
            Object[] callArgs = new Object[types.length];
            System.arraycopy(args, 0, callArgs, 0, args.length);
            callArgs[args.length] = continuation(continuationType, result);

            Object value;
            try {
                value = method.invoke(service, callArgs);
            } catch (InvocationTargetException e) {
                throw new IllegalStateException(name + " threw", e.getCause());
            }
            // Anything but a response means COROUTINE_SUSPENDED: wait for resumeWith.
            if (!isResponse(value)) value = result.poll(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!isResponse(value)) throw new IllegalStateException(name + " returned " + value);
            return value;
        }
        throw new NoSuchMethodException(name);
    }

    private static boolean isResponse(Object value) {
        return value != null && value.getClass().getSimpleName().equals("ContentApiResponse");
    }

    /** Continuation is obfuscated in the app, so implement it by method name. */
    private static Object continuation(Class<?> type, BlockingQueue<Object> result) throws Exception {
        Object context = emptyContext(type.getMethod("getContext").getReturnType());
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "getContext":
                    return context;
                case "resumeWith":
                    result.add(args[0] == null ? "null" : args[0]);
                    return null;
                default:
                    return objectMethod(proxy, method, args);
            }
        });
    }

    /** Behaves like EmptyCoroutineContext. */
    private static Object emptyContext(Class<?> type) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "fold":
                case "plus":
                    return args[0];
                case "get":
                    return null;
                case "minusKey":
                    return proxy;
                default:
                    return objectMethod(proxy, method, args);
            }
        });
    }

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        switch (method.getName()) {
            case "hashCode":
                return System.identityHashCode(proxy);
            case "equals":
                return proxy == args[0];
            case "toString":
                return TAG;
            default:
                throw new UnsupportedOperationException(method.getName());
        }
    }
}
