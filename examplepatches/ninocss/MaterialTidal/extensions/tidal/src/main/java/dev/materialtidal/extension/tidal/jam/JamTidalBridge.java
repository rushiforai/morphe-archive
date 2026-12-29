package dev.materialtidal.extension.tidal.jam;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Runtime &amp; Dalvik bridge between MaterialTidal Jam Session and obfuscated TIDAL internals.
 * Every {@code native*} method body is replaced at patch time with fingerprinted Dalvik bytecode
 * inside {@code JamSessionPatch}.
 */
@SuppressWarnings("unused")
public final class JamTidalBridge {

    private static final String TAG = "MaterialTidalJam";
    static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    public static final int MENU_MODE_OPEN_SHEET = 0;
    public static final int MENU_MODE_ADD_TO_JAM = 1;
    public static final int MENU_MODE_PLAY_NEXT_IN_JAM = 2;

    public static final int PLAYBACK_PLAY = 0;
    public static final int PLAYBACK_PAUSE = 1;
    public static final int PLAYBACK_TOGGLE = 2;
    public static final int PLAYBACK_NEXT = 3;
    public static final int PLAYBACK_PREVIOUS = 4;
    public static final int PLAYBACK_SEEK = 5;
    public static final int PLAYBACK_TOGGLE_SHUFFLE = 6;
    public static final int PLAYBACK_CYCLE_REPEAT = 7;
    public static final int PLAYBACK_REPEAT_OFF = 8;
    public static final int PLAYBACK_REPEAT_ALL = 9;
    public static final int PLAYBACK_REPEAT_ONE = 10;

    private static volatile WeakReference<Application> appRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered;

    private static volatile String pendingDeepLinkUri;
    private static volatile String lastConsumedUri;
    private static volatile long lastConsumedAtMs;

    private static volatile int cachedJamIconRes;
    private static volatile int cachedAddIconRes;
    private static volatile int cachedNextIconRes;
    private static volatile int cachedCyanColorRes;
    private static volatile int cachedDefaultColorRes;

    private JamTidalBridge() {
    }

    public static void initApplication(Application app) {
        if (app == null) {
            return;
        }
        appRef = new WeakReference<>(app);
        synchronized (JamTidalBridge.class) {
            if (!lifecycleRegistered) {
                lifecycleRegistered = true;
                app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override
                    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                        currentActivityRef = new WeakReference<>(activity);
                        onActivityIntent(activity, activity.getIntent());
                    }

                    @Override
                    public void onActivityStarted(Activity activity) {
                        currentActivityRef = new WeakReference<>(activity);
                    }

                    @Override
                    public void onActivityResumed(Activity activity) {
                        currentActivityRef = new WeakReference<>(activity);
                        onActivityIntent(activity, activity.getIntent());
                        if (activity != null
                                && "com.aspiro.wamp.MainActivity".equals(activity.getClass().getName())
                                && pendingDeepLinkUri != null) {
                            schedulePendingDeepLink(activity);
                        }
                    }

                    @Override
                    public void onActivityPaused(Activity activity) {
                    }

                    @Override
                    public void onActivityStopped(Activity activity) {
                    }

                    @Override
                    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                    }

                    @Override
                    public void onActivityDestroyed(Activity activity) {
                        Activity cur = currentActivityRef.get();
                        if (cur == activity) {
                            currentActivityRef = new WeakReference<>(null);
                        }
                    }
                });
                MAIN_HANDLER.postDelayed(JamSessionManager::preloadTidalUserProfile, 1500L);
            }
        }
    }

    public static Application getAppContext() {
        Application app = appRef.get();
        if (app != null) {
            return app;
        }
        try {
            Context ctx = nativeGetAppContext();
            if (ctx instanceof Application) {
                appRef = new WeakReference<>((Application) ctx);
                return (Application) ctx;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static Context getSafeContext() {
        Activity act = currentActivityRef.get();
        if (act != null && !act.isDestroyed()) {
            return act;
        }
        Application app = getAppContext();
        if (app != null) {
            return app;
        }
        try {
            return nativeGetAppContext();
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Activity getCurrentActivity() {
        Activity act = currentActivityRef.get();
        return (act != null && !act.isFinishing() && !act.isDestroyed()) ? act : null;
    }

    public static void onActivityCreatedIntent(Activity activity) {
        if (activity != null) {
            onActivityIntent(activity, activity.getIntent());
        }
    }

    public static void onActivityIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) {
            return;
        }
        try {
            Uri data = intent.getData();
            if (data == null) {
                return;
            }
            String uriStr = data.toString();
            if (!JamModels.isAppJamDeepLinkUri(uriStr)) {
                return;
            }
            pendingDeepLinkUri = uriStr;
            // Clear intent data so TIDAL's stock deep-link router ignores our custom Jam URI.
            intent.setData(null);
            if ("com.aspiro.wamp.MainActivity".equals(activity.getClass().getName())) {
                schedulePendingDeepLink(activity);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Error handling Jam deep-link intent", t);
        }
    }

    private static void schedulePendingDeepLink(Activity activity) {
        MAIN_HANDLER.postDelayed(() -> {
            String uri = pendingDeepLinkUri;
            if (uri == null || uri.isEmpty()) {
                return;
            }
            long now = System.currentTimeMillis();
            if (uri.equals(lastConsumedUri) && (now - lastConsumedAtMs) < 3000L) {
                pendingDeepLinkUri = null;
                return;
            }
            Activity target = getCurrentActivity();
            if (target == null || !"com.aspiro.wamp.MainActivity".equals(target.getClass().getName())) {
                target = activity;
            }
            if (target == null || target.isFinishing() || target.isDestroyed()) {
                return;
            }
            pendingDeepLinkUri = null;
            lastConsumedUri = uri;
            lastConsumedAtMs = now;
            if (uri.contains("open=1")) {
                JamBottomSheet.show(target);
                return;
            }
            JamModels.JoinTarget jt = JamModels.parseJoinInput(uri);
            if (jt.isValid() && JamSessionManager.matchesCurrentSession(jt)) {
                JamBottomSheet.show(target);
            } else {
                JamBottomSheet.showAndJoin(target, uri);
            }
        }, 250L);
    }

    public static void onMusicServiceDestroyed() {
        // Intentionally do NOT stop Jam when TIDAL's MusicService is torn down during pause or
        // background sleep — JamForegroundService keeps the session alive until the user ends it.
        Log.d(TAG, "MusicService destroyed; keeping active Jam alive via JamForegroundService");
    }

    public static void openJamSheetFromAnyContext() {
        MAIN_HANDLER.post(() -> {
            Activity act = getCurrentActivity();
            if (act != null) {
                JamBottomSheet.show(act);
            }
        });
    }

    public static void handleContextMenuClick(Object trackObj, int mode) {
        if (mode == MENU_MODE_ADD_TO_JAM && trackObj != null) {
            JamSessionManager.enqueueTrackFromGuestApp(trackObj, false);
            return;
        }
        if (mode == MENU_MODE_PLAY_NEXT_IN_JAM && trackObj != null) {
            JamSessionManager.enqueueTrackFromGuestApp(trackObj, true);
            return;
        }
        openJamSheetFromAnyContext();
    }

    public static void addTrackContextMenuItems(List<Object> menuItems, Object trackObj) {
        if (menuItems == null || trackObj == null) {
            return;
        }
        boolean de = "de".equals(Locale.getDefault().getLanguage());
        int mode = JamSessionManager.getMode();
        int jamIcon = resolveDrawable("ic_broadcast_audio", cachedJamIconRes);
        if (jamIcon != 0) cachedJamIconRes = jamIcon;
        int addIcon = resolveDrawable("ic_add_to_queue_last", cachedAddIconRes);
        if (addIcon != 0) cachedAddIconRes = addIcon;
        int nextIcon = resolveDrawable("ic_play_next", cachedNextIconRes);
        if (nextIcon != 0) cachedNextIconRes = nextIcon;
        int cyanColor = resolveColor("cyan", cachedCyanColorRes);
        if (cyanColor != 0) cachedCyanColorRes = cyanColor;
        int defColor = resolveColor("context_menu_default_color", cachedDefaultColorRes);
        if (defColor != 0) cachedDefaultColorRes = defColor;

        try {
            if (mode == JamModels.MODE_GUEST) {
                JamModels.JamSessionState st = JamSessionManager.getCurrentState();
                String hostName = (st != null && st.hostName != null && !st.hostName.isEmpty()) ? st.hostName : "Jam";
                String openTitle = "Jam \u00B7 " + hostName;
                Object openItem = nativeCreateContextMenuItem(trackObj, openTitle, jamIcon, cyanColor, MENU_MODE_OPEN_SHEET);
                if (openItem != null) {
                    menuItems.add(openItem);
                }
            } else if (mode == JamModels.MODE_HOST) {
                int count = JamSessionManager.getParticipantCount();
                String title = de ? ("Jam · Live (" + count + ")") : ("Jam · Live (" + count + ")");
                Object item = nativeCreateContextMenuItem(trackObj, title, jamIcon, cyanColor, MENU_MODE_OPEN_SHEET);
                if (item != null) {
                    menuItems.add(item);
                }
            } else {
                String title = de ? "Jam starten" : "Start Jam";
                Object item = nativeCreateContextMenuItem(trackObj, title, jamIcon, defColor, MENU_MODE_OPEN_SHEET);
                if (item != null) {
                    menuItems.add(item);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed adding Jam context menu items", t);
        }
    }

    private static int resolveDrawable(String name, int cached) {
        if (cached != 0) return cached;
        return resolveIdentifier(name, "drawable");
    }

    private static int resolveColor(String name, int cached) {
        if (cached != 0) return cached;
        return resolveIdentifier(name, "color");
    }

    private static int resolveIdentifier(String name, String defType) {
        Context ctx = getSafeContext();
        if (ctx == null) return 0;
        try {
            return ctx.getResources().getIdentifier(name, defType, ctx.getPackageName());
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Converts string AudioMode/MediaMetadata$Tag names from the TIDAL API into genuine enum
     * instances before delegating to {@link #nativeBuildTrack}.
     */
    public static Object buildTrack(
            String[] fields,
            int[] nums,
            boolean explicit,
            List<String> audioModeNames,
            List<String> mediaTagNames
    ) {
        try {
            List<Object> parsedModes = new ArrayList<>();
            if (audioModeNames != null) {
                for (String name : audioModeNames) {
                    if (name == null) continue;
                    String clean = name.trim();
                    if (clean.isEmpty()) continue;
                    Object mode = nativeParseAudioMode(clean);
                    if (mode != null) {
                        parsedModes.add(mode);
                    }
                }
            }
            if (parsedModes.isEmpty()) {
                Object stereo = nativeParseAudioMode("STEREO");
                if (stereo != null) {
                    parsedModes.add(stereo);
                }
            }

            List<Object> parsedTags = new ArrayList<>();
            if (mediaTagNames != null) {
                for (String name : mediaTagNames) {
                    if (name == null) continue;
                    String clean = name.trim();
                    if (clean.isEmpty()) continue;
                    Object tag = nativeParseMediaMetadataTag(clean);
                    if (tag != null) {
                        parsedTags.add(tag);
                    }
                }
            }

            return nativeBuildTrack(
                    fields,
                    nums,
                    explicit,
                    parsedModes.isEmpty() ? null : parsedModes,
                    parsedTags.isEmpty() ? null : parsedTags
            );
        } catch (Throwable t) {
            Log.e(TAG, "Failed building Jam Track model", t);
            return null;
        }
    }

    /**
     * Thread-safely switches TIDAL's {@code AudioPlayer} to the given {@link JamGuestPlaybackAdapter}.
     * Must be called on the Android Main Thread.
     */
    public static void switchToJamPlayback(Object playbackAdapter) {
        Object lock = nativeGetAudioPlayerLock();
        if (lock != null) {
            synchronized (lock) {
                nativePerformSwitchToJamPlayback(playbackAdapter);
            }
        } else {
            nativePerformSwitchToJamPlayback(playbackAdapter);
        }
    }

    /**
     * Thread-safely switches TIDAL's {@code AudioPlayer} back to {@code LocalPlayback} without
     * overwriting the user's pre-Jam local play queue.
     * Must be called on the Android Main Thread.
     */
    public static void switchToLocalPlayback() {
        Object lock = nativeGetAudioPlayerLock();
        if (lock != null) {
            synchronized (lock) {
                nativePerformSwitchToLocalPlayback();
            }
        } else {
            nativePerformSwitchToLocalPlayback();
        }
    }

    // ---- Patch-time replaced Dalvik stubs ----

    public static Object nativeGetAudioPlayerLock() {
        return null;
    }

    public static void nativePerformSwitchToJamPlayback(Object playbackAdapter) {
    }

    public static void nativePerformSwitchToLocalPlayback() {
    }

    public static Object nativeCreateLocalPlayQueue() {
        return null;
    }

    public static Object nativeCreateJamSource(String title) {
        return null;
    }

    public static Object nativeCreatePlayQueueItem(String uid, Object trackObj, boolean isActive, Object sourceObj) {
        return null;
    }

    public static void nativeBulkSetLocalPlayQueue(
            Object localQueue,
            Object sourceObj,
            List<?> pqItems,
            int currentIndex,
            String repeatModeName,
            boolean isShuffled
    ) {
    }

    public static void nativeNotifyQueueChanged(Object localQueue, String repeatModeName, boolean isShuffled) {
    }

    public static void nativeNotifyItemUpdated() {
    }

    public static void nativeNotifyPlaybackState(String stateName) {
    }

    public static Object nativeMapStateNameToEnum(String stateName) {
        return null;
    }

    public static Object nativeMapRepeatModeNameToEnum(String repeatModeName) {
        return null;
    }

    public static void nativeStartProgress(int posMs, int durMs) {
    }

    public static void nativeUpdateProgress(int posMs, int durMs) {
    }

    public static void nativeResetProgress() {
    }

    public static Object nativeQueueGetCurrentItem(Object queue) {
        return null;
    }

    public static Object nativeCreateEmptyObservable() {
        return null;
    }

    public static List<Object> nativeExtractTracksFromSource(Object sourceObj) {
        return null;
    }

    public static int nativeReadPrepareStartIndex(Object prepareParams) {
        return 0;
    }

    /** Must be called on the Android Main Thread. */
    public static boolean nativeEnqueueTracks(List<?> tracks, boolean playNext) {
        return false;
    }

    /** Must be called on the Android Main Thread. */
    public static boolean nativeReorderQueue(List<?> reorderedQueueItems, int currentPos) {
        return false;
    }

    public static Object nativeParseAudioMode(String name) {
        return null;
    }

    public static Object nativeParseMediaMetadataTag(String name) {
        return null;
    }

    public static Context nativeGetAppContext() {
        return null;
    }

    /** Returns {@code [accessToken, clientToken]}. Must be called off the main thread. */
    public static String[] nativeGetAuthTokens() {
        return null;
    }

    public static String nativeGetCountryCode() {
        return null;
    }

    public static int nativeGetUserId() {
        return 0;
    }

    /**
     * Returns {@code [stateName(String), positionMs(Integer), durationMs(Integer), currentIndex(Integer), items(List<?>), isShuffled(Boolean), repeatModeName(String), hasPrevNextFlags(Integer)]}.
     */
    public static Object[] nativeGetPlaybackSnapshot() {
        return null;
    }

    /**
     * Extracts metadata from a {@code PlayQueueItem}.
     *
     * @return {@code [uid, trackId, title, artist, album, coverUuid, durationSec, explicit("1"/"0"), isActive("1"/"0")]}
     */
    public static String[] nativeExtractQueueItem(Object queueItem) {
        return null;
    }

    /**
     * Extracts metadata from a {@code com.aspiro.wamp.model.Track}.
     *
     * @return {@code [trackId, title, version, artist, album, coverUuid, durationSec, explicit("1"/"0"), albumId, artistId, trackNum, volNum]}
     */
    public static String[] nativeExtractTrackMetadata(Object trackObj) {
        return null;
    }

    /**
     * Constructs a genuine TIDAL {@code Track} model ready for {@link #nativeEnqueueTrack}.
     *
     * @param fields {@code [title, version, albumTitle, albumCover, artistName]}
     * @param nums   {@code [trackId, durationSec, trackNumber, volumeNumber, albumId, artistId]}
     */
    public static Object nativeBuildTrack(
            String[] fields,
            int[] nums,
            boolean explicit,
            List<?> audioModes,
            List<?> mediaTags
    ) {
        return null;
    }

    /** Must be called on the Android Main Thread. */
    public static boolean nativeEnqueueTrack(Object trackObj, boolean playNext) {
        return false;
    }

    /** Must be called on the Android Main Thread. */
    public static boolean nativeRemoveQueueItem(int position) {
        return false;
    }

    /** Must be called on the Android Main Thread. */
    public static boolean nativePlayQueuePosition(int position) {
        return false;
    }

    /** Must be called on the Android Main Thread. */
    public static boolean nativePlaybackAction(int actionCode, int argMs) {
        return false;
    }

    private static Object nativeCreateContextMenuItem(
            Object trackObj,
            String title,
            int iconRes,
            int colorRes,
            int mode
    ) {
        return null;
    }
}
