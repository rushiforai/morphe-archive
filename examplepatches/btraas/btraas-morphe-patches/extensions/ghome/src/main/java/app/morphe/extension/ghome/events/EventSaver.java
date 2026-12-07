package app.morphe.extension.ghome.events;

import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.ghome.settings.CameraSettings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Saves camera events as the app loads them: their details and snapshot images, and, within
 * the 3 hours the server allows, their video with the app's own downloader.
 */
@SuppressWarnings("unused")
public final class EventSaver {
    /** The server hands out event videos for this long after the event. */
    private static final long VIDEO_WINDOW_MILLIS = TimeUnit.HOURS.toMillis(3);
    /** A clip not downloadable yet this soon after its event started is still being recorded. */
    private static final long NOT_READY_MILLIS = TimeUnit.MINUTES.toMillis(15);

    /** Saves one at a time, oldest event first: older clips are the first to leave Google's window. */
    private static final java.util.concurrent.PriorityBlockingQueue<Runnable> QUEUE =
            new java.util.concurrent.PriorityBlockingQueue<>(16, (a, b) -> Long.compare(
                    a instanceof Ordered ? ((Ordered) a).start : 0, b instanceof Ordered ? ((Ordered) b).start : 0));

    private static final ExecutorService EXECUTOR = new java.util.concurrent.ThreadPoolExecutor(
            1, 1, 0, TimeUnit.MILLISECONDS, QUEUE, task -> {
        Thread thread = new Thread(task, "MorpheEventSaver");
        thread.setDaemon(true);
        return thread;
    });

    private static volatile long lastActive;

    /** A save task ordered by its event's start time. */
    private static final class Ordered implements Runnable {
        final long start;
        final Runnable task;

        Ordered(long start, Runnable task) {
            this.start = start;
            this.task = task;
        }

        @Override
        public void run() {
            // The list shows its events together: after a quiet moment, wait for the rest so the
            // oldest goes first.
            if (System.currentTimeMillis() - lastActive > 1000) {
                try {
                    Thread.sleep(400);
                } catch (InterruptedException ignored) {
                }
                lastActive = System.currentTimeMillis();
                Runnable next = QUEUE.peek();
                if (next instanceof Ordered && ((Ordered) next).start < start) {
                    QUEUE.add(this);
                    return;
                }
            }
            try {
                task.run();
            } finally {
                lastActive = System.currentTimeMillis();
            }
        }
    }

    /** Sessions handled in this process, so each is saved once. */
    private static final Set<String> handled = new HashSet<>();

    /** Saving settings changed: listed events are looked at again (a video now to save). */
    public static void settingsChanged() {
        synchronized (handled) {
            handled.clear();
        }
    }

    /** Receives the clip URL while we ask the app for one, or null. */
    private static volatile java.util.concurrent.CompletableFuture<String> pendingClipUrl;
    private static final Object clipUrlLock = new Object();
    /** Clip URLs still to come for requests that timed out. */
    private static final java.util.concurrent.atomic.AtomicInteger lateClipUrls = new java.util.concurrent.atomic.AtomicInteger();

    /** The app's event clip downloader, captured when the app creates it. */
    private static volatile Object downloader;

    /**
     * The event (Session) class field names by label: "sessionId=a;hgsDeviceId=b;...".
     * Modified during patching.
     */
    private static String sessionFields() {
        return "";
    }

    /** The downloader method (deviceId, sessionId, start Instant) returning a future. Modified during patching. */
    private static String downloadMethod() {
        return "";
    }

    private static Map<String, String> fieldNames;

    static String field(String label) {
        if (fieldNames == null) {
            Map<String, String> names = new HashMap<>();
            for (String pair : sessionFields().split(";")) {
                int split = pair.indexOf('=');
                if (split > 0) names.put(pair.substring(0, split), pair.substring(split + 1));
            }
            fieldNames = names;
        }
        return fieldNames.get(label);
    }

    /** The event (Session) id, or null. */
    static String sessionId(Object session) {
        try {
            return (String) value(session, "sessionId");
        } catch (Exception ex) {
            return null;
        }
    }

    private static volatile String lastDeviceId;

    /** The start of the oldest event the app listed (from Google) in this run, per device. */
    private static final Map<String, Long> oldestListed = new java.util.concurrent.ConcurrentHashMap<>();

    static long oldestListed(String deviceId) {
        Long oldest = deviceId == null ? null : oldestListed.get(deviceId);
        return oldest == null ? Long.MAX_VALUE : oldest;
    }

    /** Whether the app listed this event (from Google) in this run. */
    static boolean listedByApp(String sessionId) {
        return listed.contains(sessionId);
    }

    /** Sessions the app listed in this process (not cleared when settings change). */
    private static final Set<String> listed = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** The camera of the latest event seen: the one whose list is shown. */
    public static String lastDeviceId() {
        return lastDeviceId;
    }

    /** Whether Google still hands out this event's clip (within 3 hours, download available). */
    static boolean cloudClipAvailable(Object session) {
        try {
            if (LocalRows.isLocal((String) value(session, "sessionId"))) return false;
            long start = millis(value(session, "startTimestamp"));
            return Boolean.TRUE.equals(value(session, "isDownloadAvailable"))
                    && System.currentTimeMillis() - start < VIDEO_WINDOW_MILLIS;
        } catch (Exception ex) {
            return true;
        }
    }

    // region Injection points

    /** Injection point. Called when the app creates its event clip downloader. */
    public static void setDownloader(Object instance) {
        downloader = instance;
    }

    /**
     * Injection point. Called with the clip URL the app's downloader is about to download.
     * While we ask for a clip, takes the URL and stops the app's own download (to the gallery,
     * with notifications): we download it to the app's private storage ourselves.
     */
    public static String clipUrl(String url) {
        if (url == null || url.isEmpty() || "failureclip".equals(url)) return url;
        java.util.concurrent.CompletableFuture<String> pending = pendingClipUrl;
        if (pending != null) {
            pending.complete(url);
            return "failureclip";
        }
        // A late URL of a request that timed out: not the app's own download either.
        if (lateClipUrls.getAndUpdate(n -> Math.max(0, n - 1)) > 0) return "failureclip";
        return url;
    }

    /** The app's latest Authorization header for camera images. */
    private static volatile String authorization;

    /** Injection point. Called with the headers the app's image loader sends, with its token. */
    public static void onAuthHeaders(Object headers) {
        try {
            if (!(headers instanceof Map)) return;
            Object value = ((Map<?, ?>) headers).get("Authorization");
            if (value instanceof String) authorization = (String) value;
        } catch (Exception ex) {
            Logger.printException(() -> "EventSaver onAuthHeaders failure", ex);
        }
    }

    /** Failures are shown once per app run; later ones are only logged. */
    private static volatile boolean failureShown;

    private static void failure(String message, Exception ex) {
        if (failureShown) {
            Logger.printInfo(() -> message, ex);
            return;
        }
        failureShown = true;
        Logger.printException(() -> message + " (later failures are only logged)", ex);
    }

    private static volatile boolean scheduled;

    /** Injection point. Called for each event (Session) the app creates. */
    public static void onSession(Object session) {
        try {
            // Rows made from saved events (LocalRows): already saved, not listed by Google.
            if (LocalRows.isLocal((String) value(session, "sessionId"))) return;
            String deviceId = (String) value(session, "hgsDeviceId");
            if (deviceId != null) EventFetch.remember(Utils.getContext(), deviceId);
            if (!scheduled && Utils.getContext() != null) {
                scheduled = true;
                BackgroundSaver.schedule(Utils.getContext());
            }
            if (deviceId != null) {
                lastDeviceId = deviceId;
                long start = millis(value(session, "startTimestamp"));
                if (start > 0) oldestListed.merge(deviceId, start, Math::min);
            }
            if (!CameraSettings.keepEventHistory(deviceId) && !CameraSettings.saveEventVideos(deviceId)) return;
            String sessionId = (String) value(session, "sessionId");
            if (sessionId == null || sessionId.isEmpty()) return;
            listed.add(sessionId);
            synchronized (handled) {
                if (!handled.add(sessionId)) return;
            }
            if (EventStore.cached(sessionId) == null) SaveStatus.event(sessionId, SaveStatus.State.WAITING);
            SavedEvent known = EventStore.cached(sessionId);
            if (CameraSettings.saveEventVideos(deviceId) && (known == null || known.videoUri == null)) {
                SaveStatus.video(sessionId, SaveStatus.State.WAITING, -1);
            }
            long start = millis(value(session, "startTimestamp"));
            EXECUTOR.execute(new Ordered(start, () -> save(session, sessionId)));
        } catch (Exception ex) {
            Logger.printException(() -> "EventSaver onSession failure", ex);
        }
    }

    // endregion

    private static void save(Object session, String sessionId) {
        try {
            Context context = Utils.getContext();
            if (context == null) return;
            EventStore.cleanUp(context);

            String deviceId = (String) value(session, "hgsDeviceId");
            long start = millis(value(session, "startTimestamp"));
            long end = millis(value(session, "endTimestamp"));
            SavedEvent event = EventStore.find(context, sessionId);
            // Saved while it was still recording: its details are final now.
            if (event != null && event.videoUri == null && end > event.endMillis) event = null;
            if (event == null) {
                SaveStatus.event(sessionId, SaveStatus.State.ACTIVE);
                event = EventStore.save(context, sessionId, deviceId == null ? "" : deviceId,
                        string(value(session, "title")), string(value(session, "subtitle")), start, end);
                Logger.printDebug(() -> "EventSaver saved " + sessionId);
            }
            if (!event.snapshot().exists()) download(value(session, "snapshotImageUrl"), event.snapshot());
            if (!event.climax().exists()) download(value(session, "climaxSnapshotImageUrl"), event.climax());
            SaveStatus.event(sessionId, SaveStatus.State.DONE);

            boolean downloadable = Boolean.TRUE.equals(value(session, "isDownloadAvailable"));
            boolean saveVideos = CameraSettings.saveEventVideos(deviceId);
            if (saveVideos && event.videoUri == null) {
                if (!downloadable && deviceId != null && System.currentTimeMillis() - start < NOT_READY_MILLIS) {
                    // Still recording: its clip comes later. Seen again on the next fetch.
                    SaveStatus.video(sessionId, SaveStatus.State.WAITING, -1);
                    synchronized (handled) {
                        handled.remove(sessionId);
                    }
                    BackgroundSaver.checkAgain(context);
                } else if (!downloadable || deviceId == null
                        || System.currentTimeMillis() - start >= VIDEO_WINDOW_MILLIS) {
                    SaveStatus.video(sessionId, SaveStatus.State.EXPIRED, -1);
                } else if (app.morphe.extension.ghome.settings.Settings.VIDEOS_WIFI_ONLY.get() && !onWifi(context)) {
                    // Waits for Wi-Fi (or a tap on its icon).
                    sessions.put(sessionId, session);
                    paused.add(sessionId);
                    SaveStatus.video(sessionId, SaveStatus.State.PAUSED, -1);
                    watchNetwork(context);
                } else {
                    sessions.put(sessionId, session);
                    saveVideo(context, session, event, deviceId, start, true);
                }
            }
        } catch (Exception ex) {
            SaveStatus status = SaveStatus.peek(sessionId);
            if (status != null && status.event != SaveStatus.State.DONE) {
                SaveStatus.event(sessionId, SaveStatus.State.FAILED);
            }
            failure("EventSaver save failure", ex);
        }
    }

    /** Events with a video to save, kept for retries. */
    private static final Map<String, Object> sessions = new java.util.concurrent.ConcurrentHashMap<>();

    /** Downloads the video; on failure tries once more after a few seconds, then waits for a tap. */
    private static void saveVideo(Context context, Object session, SavedEvent event, String deviceId, long start,
                                  boolean retry) {
        try {
            downloadVideo(context, event, deviceId, start, imageHeaders(session));
            sessions.remove(event.sessionId);
        } catch (Exception ex) {
            Logger.printDebug(() -> "EventSaver video failure (retry " + retry + ")", ex);
            new File(event.folder, "video.mp4.part").delete();
            if (retry) {
                SaveStatus.video(event.sessionId, SaveStatus.State.WAITING, -1);
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {
                }
                saveVideo(context, session, event, deviceId, start, false);
            } else {
                SaveStatus.video(event.sessionId, SaveStatus.State.FAILED, -1);
            }
        }
    }

    /** Videos waiting for Wi-Fi. */
    private static final Set<String> paused = java.util.Collections.synchronizedSet(new java.util.LinkedHashSet<>());
    private static volatile boolean watching;

    /** Whether the phone is on Wi-Fi (or Ethernet). */
    static boolean onWifi(Context context) {
        try {
            android.net.ConnectivityManager manager = context.getSystemService(android.net.ConnectivityManager.class);
            android.net.NetworkCapabilities capabilities = manager.getNetworkCapabilities(manager.getActiveNetwork());
            return capabilities != null
                    && (capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
                    || capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET));
        } catch (Exception ex) {
            // Unknown: don't hold videos back.
            return true;
        }
    }

    /** Whether nothing is being saved or waiting to be saved. */
    static boolean idle() {
        return QUEUE.isEmpty() && ((java.util.concurrent.ThreadPoolExecutor) EXECUTOR).getActiveCount() == 0;
    }

    /** Downloads the waiting videos once the phone is on Wi-Fi. */
    private static void watchNetwork(Context context) {
        // While the app is closed: a job that runs on Wi-Fi.
        BackgroundSaver.waitForWifi(context);
        if (watching) return;
        watching = true;
        try {
            android.net.ConnectivityManager manager = context.getSystemService(android.net.ConnectivityManager.class);
            manager.registerDefaultNetworkCallback(new android.net.ConnectivityManager.NetworkCallback() {
                @Override
                public void onCapabilitiesChanged(android.net.Network network, android.net.NetworkCapabilities capabilities) {
                    if (capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
                            || capabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)) {
                        resumePaused();
                    }
                }
            });
        } catch (Exception ex) {
            watching = false;
            Logger.printException(() -> "EventSaver network watch failure", ex);
        }
    }

    /** Downloads the videos waiting for Wi-Fi, oldest first (on Wi-Fi, or the setting was turned off). */
    public static void resumePaused() {
        String[] ids;
        synchronized (paused) {
            ids = paused.toArray(new String[0]);
            paused.clear();
        }
        for (String id : ids) {
            Object session = sessions.get(id);
            if (session == null) continue;
            try {
                long start = millis(value(session, "startTimestamp"));
                SaveStatus.video(id, SaveStatus.State.WAITING, -1);
                EXECUTOR.execute(new Ordered(start, () -> downloadNow(id)));
            } catch (Exception ex) {
                Logger.printException(() -> "EventSaver resume failure", ex);
            }
        }
    }

    /** Tap to retry: downloads a failed video again, or a video waiting for Wi-Fi now. Main thread. */
    static void retryVideo(String sessionId) {
        Object session = sessions.get(sessionId);
        if (session == null) return;
        paused.remove(sessionId);
        SaveStatus.video(sessionId, SaveStatus.State.WAITING, -1);
        EXECUTOR.execute(() -> downloadNow(sessionId));
    }

    /** Downloads a waiting video now (background thread). */
    private static void downloadNow(String sessionId) {
        Object session = sessions.get(sessionId);
        if (session == null) return;
        try {
            Context context = Utils.getContext();
            SavedEvent event = EventStore.find(context, sessionId);
            // Already saved (a second tap, or Wi-Fi came back meanwhile).
            if (event == null || event.videoUri != null) return;
            String deviceId = (String) value(session, "hgsDeviceId");
            long start = millis(value(session, "startTimestamp"));
            if (System.currentTimeMillis() - start >= VIDEO_WINDOW_MILLIS) {
                SaveStatus.video(sessionId, SaveStatus.State.EXPIRED, -1);
                return;
            }
            saveVideo(context, session, event, deviceId, start, false);
        } catch (Exception ex) {
            Logger.printDebug(() -> "EventSaver retry failure", ex);
            SaveStatus.video(sessionId, SaveStatus.State.FAILED, -1);
        }
    }

    /** The app's auth headers for this camera's images, from the event's snapshot URL. The clip host is the same. */
    private static Map<String, String> imageHeaders(Object session) throws Exception {
        Object url = value(session, "snapshotImageUrl");
        if (url == null) url = value(session, "climaxSnapshotImageUrl");
        return url == null ? new HashMap<>() : headers(url);
    }

    /** Gets the event's clip URL from the app, and downloads it into the event's private folder. */
    private static void downloadVideo(Context context, SavedEvent event, String deviceId, long start,
                                      Map<String, String> authHeaders) throws Exception {
        Object instance = downloader;
        if (instance == null) {
            throw new IllegalStateException("No clip downloader yet");
        }
        // The app uses desugared java.time: j$.time.Instant.
        ClassLoader loader = instance.getClass().getClassLoader();
        Class<?> instantClass = Class.forName("j$.time.Instant", true, loader);
        Object instant = instantClass.getMethod("ofEpochMilli", long.class).invoke(null, start);
        Method method = instance.getClass().getMethod(downloadMethod(), String.class, String.class, instantClass);
        SaveStatus.video(event.sessionId, SaveStatus.State.ACTIVE, 0);
        String url;
        // One request at a time: the URL the app hands back is for the event asked for.
        synchronized (clipUrlLock) {
            java.util.concurrent.CompletableFuture<String> pending = new java.util.concurrent.CompletableFuture<>();
            pendingClipUrl = pending;
            try {
                method.invoke(instance, deviceId, event.sessionId, instant);
                url = pending.get(60, TimeUnit.SECONDS);
            } catch (java.util.concurrent.TimeoutException ex) {
                lateClipUrls.incrementAndGet();
                throw ex;
            } finally {
                pendingClipUrl = null;
            }
        }
        File target = new File(event.folder, "video.mp4");
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        for (Map.Entry<String, String> header : authHeaders.entrySet()) {
            connection.setRequestProperty(header.getKey(), header.getValue());
        }
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(120000);
        try {
            int code = connection.getResponseCode();
            if (code != 200) throw new java.io.IOException("Clip HTTP " + code);
            readClip(context, connection, event, deviceId, target);
        } finally {
            connection.disconnect();
        }
    }

    private static void readClip(Context context, HttpURLConnection connection, SavedEvent event, String deviceId,
                                 File target) throws Exception {
        long total = connection.getContentLengthLong();
        // The clip is made on request, without a size: estimate it from the event's length and
        // this camera's bytes per second so far. Progress stays below 100 until it is done.
        long seconds = Math.max(5, (event.endMillis - event.startMillis) / 1000);
        android.content.SharedPreferences rates = context.getSharedPreferences("morphe_ghome_clip_rates", Context.MODE_PRIVATE);
        long estimate = Math.max(1, total > 0 ? total : seconds * rates.getLong(deviceId, 300_000L));
        SaveStatus.video(event.sessionId, SaveStatus.State.ACTIVE, 0);
        File partial = new File(target.getPath() + ".part");
        try (InputStream in = connection.getInputStream();
             java.io.OutputStream out = new java.io.FileOutputStream(partial)) {
            byte[] buffer = new byte[64 * 1024];
            long done = 0;
            int lastPercent = -1;
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                done += read;
                int percent = (int) Math.min(total > 0 ? 100 : 99, done * 100 / estimate);
                if (percent != lastPercent) {
                    lastPercent = percent;
                    SaveStatus.video(event.sessionId, SaveStatus.State.ACTIVE, percent);
                }
            }
        }
        if (!partial.renameTo(target)) throw new java.io.IOException("Could not move " + partial);
        long rate = Math.max(1, target.length() / seconds);
        long previous = rates.getLong(deviceId, 0);
        rates.edit().putLong(deviceId, previous == 0 ? rate : (previous + rate) / 2).apply();
        SaveStatus.video(event.sessionId, SaveStatus.State.DONE, 100);
        EventStore.setVideoUri(context, event, Uri.fromFile(target).toString());
    }

    /** Downloads an image URL (an image loader URL with the app's auth headers) to a file. */
    private static void download(Object imageUrl, File file) {
        if (imageUrl == null) return;
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(imageUrl.toString()).openConnection();
            for (Map.Entry<String, String> header : headers(imageUrl).entrySet()) {
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            try {
                if (connection.getResponseCode() != 200) return;
                try (InputStream in = connection.getInputStream()) {
                    EventStore.writeFile(file, in);
                }
            } finally {
                connection.disconnect();
            }
        } catch (Exception ex) {
            failure("EventSaver image download failure", ex);
        }
    }

    /** The headers of an image loader URL (Glide's GlideUrl), found by type: a Map getter. */
    private static Map<String, String> headers(Object imageUrl) {
        return authorize(rawHeaders(imageUrl));
    }

    private static final String NEST_SCOPE = "oauth2:https://www.googleapis.com/auth/nest-account";

    /**
     * Replaces the app's image loader markers (glide-oauth-auth-key, glide-oauth-account-key) with
     * the real header, as the app does: a Google account OAuth token for the Nest scope.
     */
    private static Map<String, String> authorize(Map<String, String> raw) {
        Map<String, String> headers = new HashMap<>(raw);
        if (!headers.containsKey("glide-oauth-auth-key")) return headers;
        // The app's own token helper (it caches and refreshes tokens), as the app's images get theirs.
        String own = EventFetch.authorization(Utils.getContext(), new HashMap<>(raw));
        String accountName = headers.remove("glide-oauth-account-key");
        headers.remove("glide-oauth-auth-key");
        if (own != null) {
            headers.put("Authorization", own);
            return headers;
        }
        // Else the one the app last used (saving runs off the main thread: give the list's
        // thumbnails a moment to get one).
        for (int i = 0; authorization == null && i < 50; i++) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
                break;
            }
        }
        if (authorization != null) {
            headers.put("Authorization", authorization);
            return headers;
        }
        // Else GmsCore's, for the image's own account only.
        try {
            android.accounts.AccountManager manager = android.accounts.AccountManager.get(Utils.getContext());
            for (android.accounts.Account account : manager.getAccountsByType("com.google")) {
                if (!account.name.equals(accountName)) continue;
                String token = manager.blockingGetAuthToken(account, NEST_SCOPE, true);
                if (token != null) headers.put("Authorization", "Bearer " + token);
            }
        } catch (Exception ex) {
            Logger.printDebug(() -> "EventSaver token failure", ex);
        }
        return headers;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> rawHeaders(Object imageUrl) {
        try {
            for (Field field : imageUrl.getClass().getDeclaredFields()) {
                field.setAccessible(true);
                Object headers = field.get(imageUrl);
                if (headers == null || headers instanceof String || headers instanceof URL) continue;
                for (Method method : headers.getClass().getMethods()) {
                    if (method.getParameterTypes().length == 0 && Map.class.isAssignableFrom(method.getReturnType())) {
                        return (Map<String, String>) method.invoke(headers);
                    }
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "EventSaver headers failure", ex);
        }
        return new HashMap<>();
    }

    private static Object value(Object session, String label) throws Exception {
        String name = field(label);
        if (name == null) return null;
        Field field = session.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(session);
    }

    private static String string(Object value) {
        return value == null ? "" : value.toString();
    }

    /** Milliseconds of a protobuf Timestamp: its long seconds and int nanos fields. */
    private static long millis(Object timestamp) {
        if (timestamp == null) return 0;
        long seconds = 0;
        int nanos = 0;
        try {
            for (Field field : timestamp.getClass().getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                field.setAccessible(true);
                if (field.getType() == long.class) seconds = field.getLong(timestamp);
                else if (field.getType() == int.class && nanos == 0) nanos = field.getInt(timestamp);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "EventSaver timestamp failure", ex);
        }
        return seconds * 1000 + nanos / 1_000_000;
    }
}
