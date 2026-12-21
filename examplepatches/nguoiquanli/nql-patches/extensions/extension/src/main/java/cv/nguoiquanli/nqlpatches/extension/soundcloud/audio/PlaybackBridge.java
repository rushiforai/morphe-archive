package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;

/**
 * Bridge between SoundCloud's hooked bytecode and our pure-Java DSP / Crossfade / UI engine.
 * Stub methods marked "REWRITTEN IN BYTECODE" have non-constant dummy bodies so D8/R8
 * keeps their signatures intact, and are completely replaced by AdvancedAudioSettingsPatch.
 */
@SuppressWarnings("unused")
public final class PlaybackBridge {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static boolean trackerRegistered;

    private static volatile WeakReference<Object> activeBaseExo = new WeakReference<>(null);
    private static volatile WeakReference<Object> queueManagerRef = new WeakReference<>(null);
    private static String lastTrackUrn;

    private static volatile Field mediaMetadataBundleField;
    private static volatile boolean mediaMetadataBundleSearched;

    private PlaybackBridge() {
    }

    // ---------------- Lifecycle & UI Entry ----------------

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

    public static void openAudioPanel() {
        final Activity act = currentActivity.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        act.runOnUiThread(() -> {
            Activity latest = currentActivity.get();
            if (latest == null || latest.isFinishing() || latest.isDestroyed()) return;
            AdvancedAudioBottomSheet.show(latest);
        });
    }

    // ---------------- Media3 AudioProcessor Chain ----------------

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

    // ---------------- Playback Lifecycle Hooks ----------------

    public static void onPlay(Object baseExoPlayer, Object playbackItem) {
        if (baseExoPlayer == null) return;
        activeBaseExo = new WeakReference<>(baseExoPlayer);
        String urn = extractItemUrn(playbackItem);
        boolean isNewTrack = (urn != null && !urn.equals(lastTrackUrn));
        if (urn != null) {
            lastTrackUrn = urn;
            if (isNewTrack) {
                AudioDspProcessor.notifyNewTrackAll();
                AudioProfileStore.onTrackChanged(urn);
            }
        }
        CrossfadeController.onPlay(baseExoPlayer, playbackItem);
    }

    public static void onAfterPlay(Object baseExoPlayer) {
        if (baseExoPlayer == null) return;
        applySpeedAndPitchToBase(baseExoPlayer);
        CrossfadeController.onAfterPlay(baseExoPlayer);
    }

    public static void onNativeSetPlaybackSpeed(Object baseExoPlayer) {
        if (baseExoPlayer == null) return;
        applySpeedAndPitchToBase(baseExoPlayer);
    }

    public static void onSeek(Object baseExoPlayer, long posMs) {
        if (baseExoPlayer != null) {
            CrossfadeController.onSeek();
        }
    }

    public static void onPause(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            CrossfadeController.onPause();
        }
    }

    public static void onResume(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            CrossfadeController.onResume();
            applySpeedAndPitchToBase(baseExoPlayer);
        }
    }

    public static void onStop(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            CrossfadeController.onStop(baseExoPlayer);
        }
    }

    public static void onDestroy(Object baseExoPlayer) {
        if (baseExoPlayer != null) {
            CrossfadeController.onDestroy(baseExoPlayer);
        }
    }

    public static void onPlayerStateChanged(Object listener, boolean playWhenReady, int state) {
        Object base = getBaseFromListener(listener);
        if (base != null) {
            CrossfadeController.onStateChanged(base, playWhenReady, state);
            if (playWhenReady && state == 3) {
                applySpeedAndPitchToBase(base);
            }
        }
    }

    public static Object getExoPlayerOverride(Object baseExoPlayer) {
        return CrossfadeController.getExoPlayerOverride(baseExoPlayer);
    }

    public static void onProgress(long posMs, long durMs) {
        CrossfadeController.onProgress(posMs, durMs);
    }

    public static void setQueueManager(Object qm) {
        if (qm != null) {
            queueManagerRef = new WeakReference<>(qm);
        }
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

    public static void onMediaMetadata(Object metadataCompat) {
        if (metadataCompat == null) return;
        try {
            Bundle b = extractBundle(metadataCompat);
            if (b == null) return;
            String title = b.getString("android.media.metadata.TITLE");
            String artist = b.getString("android.media.metadata.ARTIST");
            if (title != null && !title.trim().isEmpty()) {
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

    public static void onActiveSettingsChanged(
            AudioSettingsSnapshot settings,
            boolean speedOrPitchChanged,
            boolean sampleRateChanged
    ) {
        if (speedOrPitchChanged) {
            MAIN.post(() -> {
                Object base = activeBaseExo.get();
                if (base != null) applySpeedAndPitchToBase(base);
            });
        }
        if (sampleRateChanged) {
            MAIN.post(() -> {
                Object base = activeBaseExo.get();
                if (base == null) return;
                Object exo = getExoPlayerFromBase(base);
                if (exo == null) return;
                long pos = getExoPosition(exo);
                // Reprepare only when track is already playing/ready (not mid-initial play setup)
                if (pos > 0L) {
                    reprepareCurrentExo(exo, pos);
                    applySpeedAndPitchToBase(base);
                }
            });
        }
        MAIN.post(CrossfadeController::onSettingsChanged);
    }

    private static void applySpeedAndPitchToBase(Object baseExoPlayer) {
        try {
            Object exo = getExoPlayerFromBase(baseExoPlayer);
            if (exo == null) return;
            AudioSettingsSnapshot s = AudioProfileStore.getActiveSettings();
            float speed = AudioProfileStore.isAbBypass() ? 1.0f : s.speed;
            float pitch = AudioProfileStore.isAbBypass() ? 1.0f : s.pitch;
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

    public static void detachBaseListener(Object baseExoPlayer, Object exoPlayer) {
        if (baseExoPlayer == exoPlayer) System.identityHashCode(baseExoPlayer);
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

    public static boolean reprepareCurrentExo(Object exoPlayer, long posMs) {
        return exoPlayer != null && posMs >= 0L;
    }

    public static void emitPlaybackEnded(Object baseExoPlayer) {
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

    public static void onProgressEvent(Object progressEvent) {
        if (progressEvent != null && progressEvent.hashCode() == -3) {
            onProgress(0L, 0L);
        }
    }
}
