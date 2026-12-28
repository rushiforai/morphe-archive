package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Bridge between SoundCloud's hooked bytecode and our pure-Java DSP / Crossfade / A-B Loop / Export engine.
 */
@SuppressWarnings("unused")
public final class PlaybackBridge {

    private static final long SPEED_COALESCE_MS = 95L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static boolean trackerRegistered;

    private static volatile WeakReference<Object> activeBaseExo = new WeakReference<>(null);
    private static volatile WeakReference<Object> activePlaybackItem = new WeakReference<>(null);
    private static volatile WeakReference<Object> queueManagerRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> playbackItemOpsRef = new WeakReference<>(null);
    private static String lastTrackUrn;

    private static volatile Field mediaMetadataBundleField;
    private static volatile boolean mediaMetadataBundleSearched;

    private static long lastSpeedApplyMs;
    private static WeakReference<Object> lastSpeedExoRef = new WeakReference<>(null);
    private static float lastAppliedSpeed = 1.0f;
    private static float lastAppliedPitch = 1.0f;
    private static final Runnable SPEED_APPLY_TASK = PlaybackBridge::applySpeedAndPitchNow;

    private PlaybackBridge() {
    }

    public static void attachApplication(Application app) {
        if (app == null) return;
        appContext = app.getApplicationContext();
        AudioProfileStore.init(appContext);
        synchronized (PlaybackBridge.class) {
            if (!trackerRegistered) {
                app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityCreated(Activity a, Bundle b) {
                        currentActivity = new WeakReference<>(a);
                    }
                    @Override public void onActivityStarted(Activity a) {
                        currentActivity = new WeakReference<>(a);
                    }
                    @Override public void onActivityResumed(Activity a) {
                        currentActivity = new WeakReference<>(a);
                    }
                    @Override public void onActivityPaused(Activity a) {}
                    @Override public void onActivityStopped(Activity a) {}
                    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
                    @Override public void onActivityDestroyed(Activity a) {
                        if (currentActivity.get() == a) {
                            currentActivity = new WeakReference<>(null);
                        }
                    }
                });
                trackerRegistered = true;
            }
        }
    }

    public static void setPlaybackItemOperations(Object ops) {
        if (ops != null) {
            playbackItemOpsRef = new WeakReference<>(ops);
        }
    }

    /**
     * Resolves the normal online PlaybackItem via SoundCloud's TrackRepository + PlaybackItemRepository
     * when the active item is an offline-downloaded FileStream (does NOT decrypt or touch file_enc).
     * Must be called on a background thread.
     */
    private static volatile String lastOnlineResolveError = "";

    public static String getLastOnlineResolveError() {
        return lastOnlineResolveError;
    }

    public static String[] resolveOnlineWebStream(Object offlinePlaybackItem) {
        lastOnlineResolveError = "";
        if (offlinePlaybackItem == null) { lastOnlineResolveError = "NO_ITEM"; return null; }
        Object ops = playbackItemOpsRef.get();
        if (ops == null) { lastOnlineResolveError = "NO_OPS"; return null; }

        Object trackUrn = extractItemTrackUrn(offlinePlaybackItem);
        if (trackUrn == null) { lastOnlineResolveError = "NO_URN:" + offlinePlaybackItem.getClass().getSimpleName(); return null; }
        Object sourceInfo = extractItemSourceInfo(offlinePlaybackItem);
        if (sourceInfo == null) { lastOnlineResolveError = "NO_SRCINFO"; return null; }

        Class<?>[] rxClasses = getRxObserverClasses();
        if (rxClasses == null || rxClasses.length < 2 || rxClasses[0] == null || rxClasses[1] == null) {
            lastOnlineResolveError = "NO_RX_CLS";
            return null;
        }

        Object trackObs = fetchTrackObservable(ops, trackUrn);
        if (trackObs == null) { lastOnlineResolveError = "NO_TRACK_OBS"; return null; }
        String[] err = new String[1];
        Object response = RxWaitProxy.awaitFirstObservable(trackObs, rxClasses[0], 12_000L, err);
        if (response == null) {
            lastOnlineResolveError = "TRACK_" + (err[0] != null ? err[0] : "NULL");
            return null;
        }
        Object track = unwrapFoundTrack(response);
        if (track == null) {
            lastOnlineResolveError = "UNWRAP_NULL:" + response.getClass().getSimpleName();
            return null;
        }

        Object onlineMaybe = fetchOnlinePlaybackItemMaybe(ops, sourceInfo, track);
        if (onlineMaybe == null) { lastOnlineResolveError = "NO_ONLINE_MAYBE"; return null; }
        err[0] = null;
        Object onlineItem = RxWaitProxy.awaitMaybe(onlineMaybe, rxClasses[1], 12_000L, err);
        if (onlineItem == null) {
            lastOnlineResolveError = "MAYBE_" + (err[0] != null ? err[0] : "NULL");
            return null;
        }

        String[] res = getWebStreamFallback(onlineItem);
        if (res == null) {
            lastOnlineResolveError = "NO_WEB:" + onlineItem.getClass().getSimpleName();
        }
        return res;
    }
  
    public static String[] resolveOnlineWebStreamForUrn(Object trackUrn, long[] durOut) {
        lastOnlineResolveError = "";
        if (trackUrn == null) { lastOnlineResolveError = "NO_URN"; return null; }
        Object ops = playbackItemOpsRef.get();
        if (ops == null) { lastOnlineResolveError = "NO_OPS"; return null; }

        Object activeItem = activePlaybackItem.get();
        Object sourceInfo = activeItem != null ? extractItemSourceInfo(activeItem) : null;
        if (sourceInfo == null) { lastOnlineResolveError = "NO_SRCINFO"; return null; }

        Class<?>[] rxClasses = getRxObserverClasses();
        if (rxClasses == null || rxClasses.length < 2 || rxClasses[0] == null || rxClasses[1] == null) {
            lastOnlineResolveError = "NO_RX_CLS";
            return null;
        }

        Object trackObs = fetchTrackObservable(ops, trackUrn);
        if (trackObs == null) { lastOnlineResolveError = "NO_TRACK_OBS"; return null; }
        String[] err = new String[1];
        Object response = RxWaitProxy.awaitFirstObservable(trackObs, rxClasses[0], 12_000L, err);
        if (response == null) {
            lastOnlineResolveError = "TRACK_" + (err[0] != null ? err[0] : "NULL");
            return null;
        }
        Object track = unwrapFoundTrack(response);
        if (track == null) {
            lastOnlineResolveError = "UNWRAP_NULL:" + response.getClass().getSimpleName();
            return null;
        }

        Object onlineMaybe = fetchOnlinePlaybackItemMaybe(ops, sourceInfo, track);
        if (onlineMaybe == null) { lastOnlineResolveError = "NO_ONLINE_MAYBE"; return null; }
        err[0] = null;
        Object onlineItem = RxWaitProxy.awaitMaybe(onlineMaybe, rxClasses[1], 12_000L, err);
        if (onlineItem == null) {
            lastOnlineResolveError = "MAYBE_" + (err[0] != null ? err[0] : "NULL");
            return null;
        }
        if (durOut != null && durOut.length > 0) {
            durOut[0] = extractItemDuration(onlineItem);
        }
        String[] res = getWebStreamFallback(onlineItem);
        if (res == null) {
            lastOnlineResolveError = "NO_WEB:" + onlineItem.getClass().getSimpleName();
        }
        return res;
    }

    public static void attachActivity(Activity activity) {
        if (activity == null) return;
        currentActivity = new WeakReference<>(activity);
        Application app = activity.getApplication();
        if (app != null) {
            attachApplication(app);
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static Activity getCurrentActivity() {
        return currentActivity.get();
    }

    public static Object getActiveBaseExo() {
        return activeBaseExo.get();
    }

    public static Object getActivePlaybackItem() {
        return activePlaybackItem.get();
    }

    public static void openAudioPanelForFragment(Object fragment) {
        final Object urnObj = fragment != null ? extractUrnFromTrackSheet(fragment) : null;
        final String urnStr = urnObj != null ? urnObj.toString() : null;
        final String title = fragment != null ? extractTitleFromTrackSheet(fragment) : null;
        final Activity act = currentActivity.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        act.runOnUiThread(() -> {
            Activity latest = currentActivity.get();
            if (latest == null || latest.isFinishing() || latest.isDestroyed()) return;
            AdvancedAudioBottomSheet.show(latest, urnObj, urnStr, title);
        });
    }

    public static void download(Activity host,Object urn,String title) {
        if (urn!=null) AdvancedAudioBottomSheet.download(host,urn,title);
    }

    public static void showSettings(Activity host) {
        if (host != null && !host.isFinishing() && !host.isDestroyed())
            AdvancedAudioBottomSheet.show(host);
    }

    public static void openAudioPanel() {
        final Activity act = currentActivity.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        act.runOnUiThread(() -> {
            Activity latest = currentActivity.get();
            if (latest == null || latest.isFinishing() || latest.isDestroyed()) return;
            AdvancedAudioBottomSheet.show(latest);
        });
    }

    public static Object[] prependDspProcessor(Object[] orig) {
        Class<?> iface = (orig != null && orig.length >= 0)
                ? orig.getClass().getComponentType()
                : getAudioProcessorClass();
        if (iface == null) return orig;

        AudioDspProcessor dsp = new AudioDspProcessor();
        CrossfadeController.bindActiveDsp(dsp);
        Object proxy = DspMedia3ProxyFactory.create(iface, dsp);
        if (proxy == null) return orig;

        int len = orig != null ? orig.length : 0;
        Object[] extended = (Object[]) Array.newInstance(iface, len + 1);
        extended[0] = proxy;
        if (orig != null && len > 0) {
            System.arraycopy(orig, 0, extended, 1, len);
        }
        return extended;
    }

    public static void onPlay(Object baseExoPlayer, Object playbackItem) {
        if (baseExoPlayer == null) return;
        String urn = extractItemUrn(playbackItem);
        Object prevItem = activePlaybackItem.get();
        boolean isNewTrack = (urn != null && !urn.equals(lastTrackUrn));

        // Trigger faster manual crossfade BEFORE notifyNewTrackAll()/onTrackChanged() so:
        // 1) we check the outgoing track's crossfade & A-B Loop state;
        // 2) oldDsp enters DECK_FADE_OUT and is skipped by notifyNewTrackAll().
        if (isNewTrack && lastTrackUrn != null) {
            CrossfadeController.prepareManualCrossfadeIfNeeded(baseExoPlayer, prevItem, playbackItem);
        }

        activeBaseExo = new WeakReference<>(baseExoPlayer);
        activePlaybackItem = new WeakReference<>(playbackItem);
        if (urn != null) {
            lastTrackUrn = urn;
            if (isNewTrack) {
                AudioDspProcessor.notifyNewTrackAll();
                AudioProfileStore.onTrackChanged(urn);
            }
        }
        AbLoopController.onPlay(baseExoPlayer, playbackItem);
        CrossfadeController.onPlay(baseExoPlayer, playbackItem);
    }
  
    public static boolean onPlayOrConsumeHandoff(Object baseExoPlayer, Object playbackItem) {
        if (baseExoPlayer == null) return false;
        String urn = extractItemUrn(playbackItem);
        if (CrossfadeController.consumeSeamlessHandoff(baseExoPlayer, playbackItem, urn)) {
            setBasePlaybackItem(baseExoPlayer, playbackItem);
            activeBaseExo = new WeakReference<>(baseExoPlayer);
            activePlaybackItem = new WeakReference<>(playbackItem);
            if (urn != null) {
                lastTrackUrn = urn;
                AudioProfileStore.onTrackChanged(urn);
            }
            AbLoopController.onPlay(baseExoPlayer, playbackItem);
            emitPlayerReady(baseExoPlayer);
            return true;
        }
        onPlay(baseExoPlayer, playbackItem);
        return false;
    }

    public static void onAfterPlay(Object baseExoPlayer) {
        if (baseExoPlayer == null) return;
        applySpeedAndPitchToBase(baseExoPlayer, false);
        CrossfadeController.onAfterPlay(baseExoPlayer);
    }

    public static void onNativeSetPlaybackSpeed(Object baseExoPlayer) {
        if (baseExoPlayer == null) return;
        applySpeedAndPitchToBase(baseExoPlayer, true);
    }

    public static long clampAndNotifySeek(Object baseExoPlayer, long posMs) {
        if (baseExoPlayer != null) {
            CrossfadeController.onSeek(baseExoPlayer);
            return AbLoopController.clampAndNotifySeek(baseExoPlayer, posMs);
        }
        return posMs;
    }

    public static void onPause(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            AbLoopController.onPause(baseExoPlayer);
            CrossfadeController.onPause(baseExoPlayer);
        }
    }

    public static void onResume(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            AbLoopController.onResume(baseExoPlayer);
            CrossfadeController.onResume(baseExoPlayer);
            applySpeedAndPitchToBase(baseExoPlayer, false);
        }
    }

    public static void onStop(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            AbLoopController.onStop(baseExoPlayer);
            CrossfadeController.onStop(baseExoPlayer);
        }
    }

    public static void onDestroy(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            AbLoopController.onDestroy(baseExoPlayer);
            CrossfadeController.onDestroy(baseExoPlayer);
        }
    }

    public static void onPlayerStateChanged(Object listener, boolean playWhenReady, int state) {
        Object base = getBaseFromListener(listener);
        if (base != null) {
            AbLoopController.onStateChanged(base, playWhenReady, state);
            CrossfadeController.onStateChanged(base, playWhenReady, state);
            if (playWhenReady && state == 3) {
                applySpeedAndPitchToBase(base, false);
            }
        }
    }

    public static Object getExoPlayerOverride(Object baseExoPlayer) {
        Object ab = AbLoopController.getExoPlayerOverride(baseExoPlayer);
        if (ab != null) return ab;
        return CrossfadeController.getExoPlayerOverride(baseExoPlayer);
    }

    public static void onProgress(long posMs, long durMs) {
        AbLoopController.onProgress(posMs, durMs);
        CrossfadeController.onProgress(posMs, durMs);
    }

    public static void onBindPlayerPage(View pageView, Object playerTrackState) {
        if (pageView == null) return;
        try {
            Object item = extractTrackItem(playerTrackState);
            boolean isCurrent = extractIsCurrentTrack(playerTrackState);
            long dur = item != null ? extractTrackDuration(item) : 0L;
            String urn = item != null ? extractTrackUrn(item) : null;
            if (isCurrent && item != null) {
                String title = extractTrackTitle(item);
                if (title != null && !title.trim().isEmpty()) {
                    AudioProfileStore.setCurrentTrackTitle(title.trim());
                }
            }
            AbLoopWaveformOverlay.attachToPage(pageView, isCurrent, dur, urn);
        } catch (Throwable ignored) {
        }
    }

    public static void onPageSelected(View pageView) {
        AbLoopWaveformOverlay.onPageSelected(pageView);
    }

    public static void onPageDeselected(View pageView) {
        AbLoopWaveformOverlay.onPageDeselected(pageView);
    }

    public static void setQueueManager(Object qm) {
        if (qm != null) {
            queueManagerRef = new WeakReference<>(qm);
        }
    }

    static boolean queueMatches(Object item) {
        Object qm = queueManagerRef.get();
        if (qm==null || item==null) return false;
        Object queue = getPlayQueue(qm);
        if (queue==null) return false;
        int index = getQueuePosition(queue);
        if (index<0 || index>=getQueueSize(queue)) return false;
        Object queued = getQueueTrackUrnAt(queue,index);
        Object playing = extractItemTrackUrn(item);
        return queued!=null && playing!=null && queued.toString().equals(playing.toString());
    }

    public static boolean hasNextInQueue() {
        Object qm = queueManagerRef.get();
        if (qm == null) return true;
        Object q = getPlayQueue(qm);
        if (q == null) return true;
        int size = getQueueSize(q);
        if (size <= 0) return false;
        int pos = getQueuePosition(q);
        String rep = getQueueRepeatName(q);
        if ("REPEAT_ONE".equals(rep)) return false;
        if (pos + 1 < size) return true;
        return rep != null && !"REPEAT_NONE".equals(rep);
    }

    public static Object getNextTrackUrnInQueue() {
        Object qm = queueManagerRef.get();
        if (qm == null) return null;
        Object q = getPlayQueue(qm);
        if (q == null) return null;
        int size = getQueueSize(q);
        if (size <= 0) return null;
        int pos = getQueuePosition(q);
        String rep = getQueueRepeatName(q);
        if ("REPEAT_ONE".equals(rep)) return null;
        int nextIdx;
        if (pos + 1 < size) {
            nextIdx = pos + 1;
        } else if ("REPEAT_ALL".equals(rep)) {
            nextIdx = 0;
        } else {
            return null;
        }
        return getQueueTrackUrnAt(q, nextIdx);
    }

    /** Must be called on a background thread. */
    public static Object resolvePlaybackItemForUrn(Object trackUrn, Object sourceInfo) {
        if (trackUrn == null || sourceInfo == null) return null;
        Object ops = playbackItemOpsRef.get();
        if (ops == null) return null;
        Class<?>[] rxClasses = getRxObserverClasses();
        if (rxClasses == null || rxClasses.length < 2 || rxClasses[0] == null || rxClasses[1] == null) {
            return null;
        }
        Object trackObs = fetchTrackObservable(ops, trackUrn);
        if (trackObs == null) return null;
        Object response = RxWaitProxy.awaitFirstObservable(trackObs, rxClasses[0], 10_000L, new String[1]);
        Object track = unwrapFoundTrack(response);
        if (track == null) return null;
        Object maybe = fetchOnlinePlaybackItemMaybe(ops, sourceInfo, track);
        if (maybe == null) return null;
        return RxWaitProxy.awaitMaybe(maybe, rxClasses[1], 10_000L, new String[1]);
    }

    public static void onMediaMetadata(Object metadataCompat) {
        if (metadataCompat == null) return;
        try {
            Bundle b = extractBundle(metadataCompat);
            if (b == null) return;
            String title = b.getString("android.media.metadata.TITLE");
            String artist = b.getString("android.media.metadata.ARTIST");
            if (title != null && !title.trim().isEmpty()) {
                AudioProfileStore.setCurrentTrackTitle(title.trim());
                String label = (artist != null && !artist.trim().isEmpty())
                        ? (artist.trim() + " — " + title.trim())
                        : title.trim();
                AudioProfileStore.setCurrentTrackLabel(label);
            }
        } catch (Throwable ignored) {
        }
    }

    private static Bundle extractBundle(Object obj) {
        Field f = mediaMetadataBundleField;
        if (!mediaMetadataBundleSearched) {
            synchronized (PlaybackBridge.class) {
                if (!mediaMetadataBundleSearched) {
                    Class<?> cls = obj.getClass();
                    while (cls != null && cls != Object.class) {
                        for (Field cand : cls.getDeclaredFields()) {
                            if (cand.getType() == Bundle.class) {
                                cand.setAccessible(true);
                                mediaMetadataBundleField = cand;
                                f = cand;
                                break;
                            }
                        }
                        if (f != null) break;
                        cls = cls.getSuperclass();
                    }
                    mediaMetadataBundleSearched = true;
                }
            }
        }
        if (f == null) return null;
        try {
            return (Bundle) f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void onTrackSettingsChanged(AudioSettingsSnapshot settings, boolean speedOrPitchChanged) {
        if (speedOrPitchChanged) {
            scheduleSpeedAndPitchUpdate(true);
        }
        MAIN.post(() -> {
            AbLoopController.onSettingsChanged(settings);
            CrossfadeController.onSettingsChanged();
        });
    }

    public static void onActiveSettingsChanged(AudioSettingsSnapshot settings, boolean speedOrPitchChanged) {
        if (speedOrPitchChanged) {
            scheduleSpeedAndPitchUpdate(AudioProfileStore.isAbBypass());
        }
        MAIN.post(CrossfadeController::onSettingsChanged);
    }

    static void commitSpeedAndPitch() {
        scheduleSpeedAndPitchUpdate(true);
    }

    static void applySpeedAndPitchToExoNow(Object exo) {
        if (exo == null) return;
        try {
            AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
            float speed = AudioProfileStore.isAbBypass() ? 1.0f : s.speed;
            float pitch = AudioProfileStore.isAbBypass() ? 1.0f : s.pitch;
            if (Math.abs(speed - 1.0f) >= 0.0005f || Math.abs(pitch - 1.0f) >= 0.0005f) {
                setExoPlaybackParams(exo, speed, pitch);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void scheduleSpeedAndPitchUpdate(boolean immediate) {
        MAIN.removeCallbacks(SPEED_APPLY_TASK);
        if (immediate) {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                applySpeedAndPitchNow();
            } else {
                MAIN.post(SPEED_APPLY_TASK);
            }
            return;
        }
        long elapsed = SystemClock.uptimeMillis() - lastSpeedApplyMs;
        if (elapsed >= SPEED_COALESCE_MS) {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                applySpeedAndPitchNow();
            } else {
                MAIN.post(SPEED_APPLY_TASK);
            }
        } else {
            MAIN.postDelayed(SPEED_APPLY_TASK, SPEED_COALESCE_MS - elapsed);
        }
    }

    private static void applySpeedAndPitchNow() {
        Object base = activeBaseExo.get();
        if (base != null) {
            applySpeedAndPitchToBase(base, false);
        }
    }

    private static void applySpeedAndPitchToBase(Object baseExoPlayer, boolean force) {
        try {
            Object exo = getExoPlayerFromBase(baseExoPlayer);
            if (exo == null) return;
            AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
            float speed = AudioProfileStore.isAbBypass() ? 1.0f : s.speed;
            float pitch = AudioProfileStore.isAbBypass() ? 1.0f : s.pitch;

            boolean isDefault = Math.abs(speed - 1.0f) < 0.0005f && Math.abs(pitch - 1.0f) < 0.0005f;
            boolean sameExo = (exo == lastSpeedExoRef.get());
            boolean prevWasDefault = Math.abs(lastAppliedSpeed - 1.0f) < 0.0005f
                    && Math.abs(lastAppliedPitch - 1.0f) < 0.0005f;

            if (!force) {
                if (isDefault && (!sameExo || prevWasDefault)) {
                    lastSpeedExoRef = new WeakReference<>(exo);
                    lastAppliedSpeed = speed;
                    lastAppliedPitch = pitch;
                    return;
                }
                if (sameExo
                        && Math.abs(speed - lastAppliedSpeed) < 0.0005f
                        && Math.abs(pitch - lastAppliedPitch) < 0.0005f) {
                    return;
                }
            } else if (isDefault && prevWasDefault) {
                lastSpeedExoRef = new WeakReference<>(exo);
                lastAppliedSpeed = speed;
                lastAppliedPitch = pitch;
                return;
            }

            lastSpeedApplyMs = SystemClock.uptimeMillis();
            lastSpeedExoRef = new WeakReference<>(exo);
            lastAppliedSpeed = speed;
            lastAppliedPitch = pitch;
            setExoPlaybackParams(exo, speed, pitch);
        } catch (Throwable ignored) {
        }
    }

    // ---------------- Stubs REWRITTEN IN BYTECODE by AdvancedAudioSettingsPatch ----------------

    public static Class<?> getAudioProcessorClass() {
        return PlaybackBridge.class.getName().isEmpty() ? null : Object.class;
    }

    public static ByteBuffer getEmptyByteBuffer() {
        return ByteBuffer.allocateDirect(Math.max(0, PlaybackBridge.class.getName().length() - 100));
    }

    public static Object getNotSetAudioFormat() {
        return PlaybackBridge.class.getName().isEmpty() ? null : new Object();
    }

    public static void readAudioFormat(Object audioFormat, int[] out3) {
        if (audioFormat != null && out3 != null && out3.length >= 3) {
            out3[0] = System.identityHashCode(audioFormat);
            out3[1] = 2;
            out3[2] = 2;
        }
    }

    public static Object newAudioFormat(int sampleRate, int channels, int encoding) {
        return new int[]{sampleRate, channels, encoding};
    }

    public static Object getExoPlayerFromBase(Object baseExoPlayer) {
        return baseExoPlayer == null ? null : baseExoPlayer.toString();
    }

    public static Object createNewExoPlayer(Object baseExoPlayer) {
        return baseExoPlayer == null ? null : new Object();
    }

    public static Object createDetachedExoPlayer(Object baseExoPlayer) {
        return baseExoPlayer == null ? null : new Object();
    }

    public static void attachBaseListener(Object baseExoPlayer, Object exoPlayer) {
        if (baseExoPlayer == exoPlayer) System.identityHashCode(baseExoPlayer);
    }

    public static void detachBaseListener(Object baseExoPlayer, Object exoPlayer) {
        if (baseExoPlayer == exoPlayer) System.identityHashCode(baseExoPlayer);
    }

    public static Object getCurrentMediaItem(Object exoPlayer) {
        return exoPlayer == null ? null : new Object();
    }

    public static boolean prepareExoAt(Object exoPlayer, Object mediaItem, long posMs, boolean playWhenReady) {
        return exoPlayer != null && mediaItem != null && posMs >= 0L && playWhenReady;
    }

    public static void seekExo(Object exoPlayer, long posMs) {
        if (exoPlayer != null && posMs >= 0L) System.identityHashCode(exoPlayer);
    }

    public static void setExoPlayWhenReady(Object exoPlayer, boolean playWhenReady) {
        if (exoPlayer != null && playWhenReady) System.identityHashCode(exoPlayer);
    }

    public static int getExoPlaybackState(Object exoPlayer) {
        return exoPlayer == null ? 0 : System.identityHashCode(exoPlayer);
    }

    public static void setExoPlaybackParams(Object exoPlayer, float speed, float pitch) {
        if (exoPlayer != null && speed > 0f && pitch > 0f) System.identityHashCode(exoPlayer);
    }

    public static void setExoVolume(Object exoPlayer, float volume) {
        if (exoPlayer != null && volume >= 0f) System.identityHashCode(exoPlayer);
    }

    public static void stopAndReleaseExo(Object exoPlayer) {
        if (exoPlayer != null) System.identityHashCode(exoPlayer);
    }

    public static long getExoPosition(Object exoPlayer) {
        return exoPlayer == null ? 0L : System.identityHashCode(exoPlayer);
    }

    public static long getExoDuration(Object exoPlayer) {
        return exoPlayer == null ? 0L : System.identityHashCode(exoPlayer);
    }

    public static void emitPlaybackEnded(Object baseExoPlayer) {
        if (baseExoPlayer != null) System.identityHashCode(baseExoPlayer);
    }

    public static void emitPlayerReady(Object baseExoPlayer) {
        if (baseExoPlayer != null) System.identityHashCode(baseExoPlayer);
    }

    public static Object getBaseFromListener(Object listener) {
        return listener == null ? null : listener.toString();
    }

    public static String extractItemUrn(Object playbackItem) {
        return playbackItem == null ? null : playbackItem.toString();
    }

    public static long extractItemDuration(Object playbackItem) {
        return playbackItem == null ? 0L : System.identityHashCode(playbackItem);
    }

    public static boolean hasItemBuiltInFade(Object playbackItem) {
        return playbackItem != null && playbackItem.hashCode() == -1;
    }

    public static boolean isAdItem(Object playbackItem) {
        return playbackItem != null && playbackItem.hashCode() == -2;
    }

    public static boolean isMediaItemDrm(Object mediaItem) {
        return mediaItem != null && mediaItem.hashCode() == -4;
    }

    public static String[] getStreamDescriptor(Object baseExoPlayer, Object playbackItem) {
        return baseExoPlayer == null && playbackItem == null ? null : new String[4];
    }

    public static String stripCacheKey(String uriStr) {
        return uriStr == null ? null : uriStr.trim();
    }

    public static Object[] getStreamCaches(Object baseExoPlayer, Object mediaItem) {
        return baseExoPlayer == null && mediaItem == null ? null : new Object[4];
    }

    public static long cacheContentLength(Object simpleCache, String key) {
        return simpleCache == null && key == null ? -1L : System.identityHashCode(key);
    }

    public static long cacheQuerySpan(Object simpleCache, String key, long offset, long length) {
        return simpleCache == null || key == null ? 0L : (offset ^ length);
    }

    public static InputStream openStreamInput(Object cacheDsFactory, String uriStr, long offset, long length) {
        return cacheDsFactory == null && uriStr == null && offset == length ? null : null;
    }

    public static InputStream openDirectStreamInput(Object dsFactory, String uriStr, long offset, long length) {
        return dsFactory == null && uriStr == null && offset == length ? null : null;
    }

    public static String[] getWebStreamFallback(Object playbackItem) {
        return playbackItem == null ? null : new String[4];
    }
  
    public static Object extractTrackItem(Object playerTrackState) {
        return playerTrackState == null ? null : new Object();
    }

    public static boolean extractIsCurrentTrack(Object playerTrackState) {
        return System.nanoTime() == 0L && playerTrackState != null;
    }

    public static long extractTrackDuration(Object trackItem) {
        return trackItem == null ? -1L : 0L;
    }

    public static String extractTrackUrn(Object trackItem) {
        return trackItem == null ? null : "";
    }

    public static String extractTrackTitle(Object trackItem) {
        return trackItem == null ? null : "";
    }

    public static Object getPlayQueue(Object queueManager) {
        return queueManager == null ? null : queueManager.toString();
    }

    public static int getQueuePosition(Object playQueue) {
        return playQueue == null ? 0 : System.identityHashCode(playQueue);
    }

    public static int getQueueSize(Object playQueue) {
        return playQueue == null ? 0 : System.identityHashCode(playQueue);
    }

    public static String getQueueRepeatName(Object playQueue) {
        return playQueue == null ? "REPEAT_NONE" : playQueue.getClass().getSimpleName();
    }

    public static Object extractItemSourceInfo(Object playbackItem) {
        return playbackItem == null ? null : new Object();
    }

    public static Object extractItemTrackUrn(Object playbackItem) {
        return playbackItem == null ? null : new Object();
    }

    public static Object fetchTrackObservable(Object playbackItemOps, Object trackUrn) {
        return playbackItemOps == null && trackUrn == null ? null : new Object();
    }

    public static Object unwrapFoundTrack(Object singleItemResponse) {
        return singleItemResponse == null ? null : new Object();
    }

    public static Object fetchOnlinePlaybackItemMaybe(Object playbackItemOps, Object sourceInfo, Object track) {
        return playbackItemOps == null && sourceInfo == null && track == null ? null : new Object();
    }

    public static void subscribeObservable(Object observable, Object observer) {
        if (observable == observer) System.identityHashCode(observable);
    }

    public static void subscribeMaybe(Object maybe, Object maybeObserver) {
        if (maybe == maybeObserver) System.identityHashCode(maybe);
    }

    public static Class<?>[] getRxObserverClasses() {
        return PlaybackBridge.class.getName().isEmpty() ? null : new Class<?>[2];
    }

    public static Object extractUrnFromTrackSheet(Object fragment) {
        return fragment == null ? null : new Object();
    }

    public static String extractTitleFromTrackSheet(Object fragment) {
        return fragment == null ? null : "";
    }

    public static void onProgressEvent(Object progressEvent) {
        if (progressEvent != null && progressEvent.hashCode() == -3) {
            onProgress(0L, 0L);
        }
    }

    public static void setBasePlaybackItem(Object baseExoPlayer, Object playbackItem) {
        if (baseExoPlayer == playbackItem) System.identityHashCode(baseExoPlayer);
    }

    public static boolean prepareExoWithPlaybackItem(Object baseExoPlayer, Object exoPlayer, Object playbackItem) {
        return baseExoPlayer != null && exoPlayer != null && playbackItem != null;
    }

    public static Object getQueueTrackUrnAt(Object playQueue, int index) {
        return playQueue == null && index < 0 ? null : new Object();
    }
}
