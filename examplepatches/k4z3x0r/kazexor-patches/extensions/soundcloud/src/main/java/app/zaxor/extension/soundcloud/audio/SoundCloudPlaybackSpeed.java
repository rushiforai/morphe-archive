// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudPlaybackSpeed.java
// Java / Android API 26+ / Media3 playback speed, vinyl/podcast pitch & player volume control (sleep fade-out)
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.audio;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerEngine;

@SuppressWarnings("unused")
public final class SoundCloudPlaybackSpeed {

    private static final Pattern RETIMED_TITLE = Pattern.compile(
            "(?<![\\p{L}\\p{N}])(?:slowed|slow\\s*(?:\\+|&|and|n)\\s*reverb|sped[\\s-]*up|speed[\\s-]*up|speedup|"
                    + "nightcore|daycore|8d|reverb\\s*version)(?![\\p{L}\\p{N}])",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final Object LOCK = new Object();
    private static WeakReference<Object> activePlayer = new WeakReference<>(null);
    private static Handler playerHandler;
    private static String currentUrn;
    private static String currentTitle;
    private static String currentArtist;
    private static volatile long currentPositionMs;
    private static volatile long currentDurationMs;
    private static final Set<Object> MODIFIED_PLAYERS = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Class<?>, Method> MEDIA3_PLAYER_GETTER = new HashMap<>();
    private static final Map<Class<?>, Method> URN_GETTER = new HashMap<>();
    private static final Map<Class<?>, Method> ARTIST_GETTER = new HashMap<>();
    private static Method setParametersMethod;
    private static Method getParametersMethod;
    private static Constructor<?> parametersCtor;
    private static volatile long lastReassertMs;
    private static volatile float savedVolumeBeforeFade = -1f;

    private SoundCloudPlaybackSpeed() {
    }

    public static boolean isRetimedTitle(String title) {
        return title != null && RETIMED_TITLE.matcher(title).find();
    }

    /** Injection point at BaseExoPlayer.<play>(PlaybackItem). */
    public static void onPlay(Object baseExoPlayer, Object playbackItem) {
        if (baseExoPlayer == null) return;
        try {
            String urn = extractUrn(playbackItem);
            String title = extractTitle(playbackItem);
            String artist = extractArtist(playbackItem);
            Handler target;
            boolean newTrack;
            synchronized (LOCK) {
                newTrack = urn == null || !urn.equals(currentUrn);
                if (playerHandler == null || activePlayer.get() != baseExoPlayer) {
                    Looper looper = Looper.myLooper();
                    playerHandler = new Handler(looper != null ? looper : Looper.getMainLooper());
                }
                activePlayer = new WeakReference<>(baseExoPlayer);
                currentUrn = urn;
                if (title != null) currentTitle = title;
                if (artist != null) currentArtist = artist;
                else if (newTrack) currentArtist = null;
                if (newTrack) {
                    currentPositionMs = 0L;
                    currentDurationMs = 0L;
                }
                target = playerHandler;
            }
            if (newTrack) {
                SoundCloudAudioStudio.onNewTrack();
                SoundCloudAudioStudio.publish();
                SoundCloudAbLoop.onTrackChanged(urn);
                SleepTimerEngine.onTrackChanged(SoundCloudSettings.getAppContext(), urn);
                SoundCloudMixResume.onTrackMetadata(urn, title, artist);
                SoundCloudMixResume.onNewTrack(urn);
                SoundCloudTrashBin.onPlay(urn, title, artist);
            }
            SoundCloudListeningStats.onPlaybackItem(urn, title);
            if (title != null && artist != null) {
                SoundCloudListeningStats.updateActiveTrackMetadata(title, artist);
            }
            SoundCloudLyrics.setCurrentTrackUrn(urn);
            // Restore any previous sleep-timer fade BEFORE Crossfade starts a new fade-in.
            restoreVolumeIfFaded();
            SoundCloudCrossfade.onNewTrack(newTrack);
            SoundCloudPreviewSkipper.onPlay(urn, playbackItem);
            SoundCloudTrackBlocklist.onTrackStarted(urn, title);
            if (target != null) {
                target.post(() -> apply(false));
            }
        } catch (Throwable t) {
            SoundCloudLogger.warn("PlaybackSpeed.onPlay failed", t);
        }
    }

    /** Injection point at LocalPlayback progress callback to drive crossfade, foreground guard & speed pin. */
    public static void onProgress(long positionMs, long durationMs) {
        currentPositionMs = Math.max(0L, positionMs);
        if (durationMs > 0L) currentDurationMs = durationMs;
        String urn;
        synchronized (LOCK) {
            urn = currentUrn;
        }
        SoundCloudPreviewSkipper.onProgress(urn, positionMs, durationMs);
        SoundCloudMixResume.onProgress(urn, positionMs, durationMs);
        SoundCloudAbLoop.onProgress(positionMs, durationMs);
        SoundCloudLyrics.onProgress(positionMs, durationMs);
        SoundCloudCrossfade.onProgress(positionMs, durationMs);
        SoundCloudEarHealthGuard.onProgressTick();
        SoundCloudForegroundGuard.repinIfVisible();
        if (!SoundCloudSettings.isActive("playback_speed_pitch")) return;
        if (SoundCloudSettings.getSpeedPercent() == 100) return;
        long now = SystemClock.elapsedRealtime();
        if (now - lastReassertMs < 3000L) return;
        lastReassertMs = now;
        Handler target;
        synchronized (LOCK) {
            target = playerHandler;
        }
        if (target != null) {
            target.post(() -> apply(true));
        }
    }

    /** Direct volume helper used by Smooth Crossfade without clobbering Sleep Timer saved volume. */
    public static void setDirectPlayerVolume(float volume) {
        final float clamped = Math.max(0.02f, Math.min(1f, volume));
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return;
        target.post(() -> {
            try {
                base.getClass().getMethod("setVolume", float.class).invoke(base, clamped);
            } catch (Throwable ignored) {
            }
        });
    }

    public static void seekTo(long positionMs) {
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return;
        target.post(() -> {
            try {
                Object exo = unwrapMedia3Player(base);
                if (exo == null) return;
                exo.getClass().getMethod("seekTo", long.class).invoke(exo, Math.max(0L, positionMs));
            } catch (Throwable ignored) {
            }
        });
    }

    public static void seekRelative(long deltaMs) {
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return;
        target.post(() -> {
            try {
                Object exo = unwrapMedia3Player(base);
                if (exo == null) return;
                Object curObj = exo.getClass().getMethod("getCurrentPosition").invoke(exo);
                long cur = curObj instanceof Number ? ((Number) curObj).longValue() : 0L;
                long dur = -1L;
                try {
                    Object durObj = exo.getClass().getMethod("getDuration").invoke(exo);
                    if (durObj instanceof Number) dur = ((Number) durObj).longValue();
                } catch (Throwable ignored) {
                }
                long next = Math.max(0L, cur + deltaMs);
                if (dur > 0L && next > dur - 500L) {
                    next = Math.max(0L, dur - 500L);
                }
                exo.getClass().getMethod("seekTo", long.class).invoke(exo, next);
            } catch (Throwable ignored) {
            }
        });
    }

    public static void skipToNext() {
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return;
        target.post(() -> {
            try {
                Object exo = unwrapMedia3Player(base);
                if (exo == null) return;
                try {
                    exo.getClass().getMethod("seekToNextMediaItem").invoke(exo);
                } catch (NoSuchMethodException e) {
                    exo.getClass().getMethod("seekToNext").invoke(exo);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static void skipToPrevious() {
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return;
        target.post(() -> {
            try {
                Object exo = unwrapMedia3Player(base);
                if (exo == null) return;
                try {
                    exo.getClass().getMethod("seekToPreviousMediaItem").invoke(exo);
                } catch (NoSuchMethodException e) {
                    exo.getClass().getMethod("seekToPrevious").invoke(exo);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static String getCurrentUrn() {
        synchronized (LOCK) { return currentUrn; }
    }

    public static String getCurrentTitle() {
        synchronized (LOCK) { return currentTitle; }
    }

    public static String getCurrentArtist() {
        synchronized (LOCK) { return currentArtist; }
    }

    public static long getCurrentPositionMs() {
        return currentPositionMs;
    }

    public static long getCurrentDurationMs() {
        return currentDurationMs;
    }
    public static void togglePlayPause() {
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return;
        target.post(() -> {
            try {
                Object exo = unwrapMedia3Player(base);
                if (exo == null) return;
                Object playing = exo.getClass().getMethod("isPlaying").invoke(exo);
                if (Boolean.TRUE.equals(playing)) {
                    exo.getClass().getMethod("pause").invoke(exo);
                } else {
                    exo.getClass().getMethod("play").invoke(exo);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static void onSettingChanged() {
        Handler target;
        synchronized (LOCK) {
            target = playerHandler;
        }
        if (target != null) {
            target.post(() -> apply(false));
        }
    }

    /** Adjusts SoundCloud's BaseExoPlayer volume directly (used by Sleep Timer fade-out). */
    public static boolean setPlayerVolume(float volume) {
        final float clamped = Math.max(0f, Math.min(1f, volume));
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return false;
        target.post(() -> {
            try {
                if (savedVolumeBeforeFade < 0f) {
                    try {
                        Object cur = base.getClass().getMethod("getVolume").invoke(base);
                        if (cur instanceof Float && (Float) cur > 0.05f) {
                            savedVolumeBeforeFade = (Float) cur;
                        } else {
                            savedVolumeBeforeFade = 1f;
                        }
                    } catch (Throwable ignored) {
                        savedVolumeBeforeFade = 1f;
                    }
                }
                base.getClass().getMethod("setVolume", float.class).invoke(base, clamped);
            } catch (Throwable t) {
                SoundCloudLogger.warn("PlaybackSpeed.setPlayerVolume failed", t);
            }
        });
        return true;
    }

    public static void restoreVolumeIfFaded() {
        final float restore = savedVolumeBeforeFade;
        if (restore < 0f) return;
        savedVolumeBeforeFade = -1f;
        final Object base;
        final Handler target;
        synchronized (LOCK) {
            base = activePlayer.get();
            target = playerHandler;
        }
        if (base == null || target == null) return;
        target.post(() -> {
            try {
                base.getClass().getMethod("setVolume", float.class).invoke(base, Math.max(0.1f, Math.min(1f, restore)));
            } catch (Throwable ignored) {
            }
        });
    }

    private static void apply(boolean quiet) {
        Object base;
        String title;
        synchronized (LOCK) {
            base = activePlayer.get();
            title = currentTitle;
        }
        if (base == null) return;

        boolean active = SoundCloudSettings.isActive("playback_speed_pitch");
        int pct = active ? SoundCloudSettings.getSpeedPercent() : 100;
        if (pct != 100 && SoundCloudSettings.isSkipRetimedTitles() && isRetimedTitle(title)) {
            pct = 100;
        }
        boolean wantModified = pct != 100;
        boolean wasModified;
        synchronized (LOCK) {
            wasModified = MODIFIED_PLAYERS.contains(base);
        }
        if (!wantModified && !wasModified) {
            return;
        }
        float speed = pct / 100f;
        float pitch = (wantModified && SoundCloudSettings.isPitchLinked()) ? speed : 1f;
        try {
            Object exo = unwrapMedia3Player(base);
            if (exo == null) return;
            if (setParametersMethod == null) {
                resolveMedia3Methods(exo.getClass().getClassLoader());
            }
            Object params = parametersCtor.newInstance(speed, pitch);
            if (getParametersMethod != null && params.equals(getParametersMethod.invoke(exo))) {
                synchronized (LOCK) {
                    if (wantModified) MODIFIED_PLAYERS.add(base);
                    else MODIFIED_PLAYERS.remove(base);
                }
                return;
            }
            setParametersMethod.invoke(exo, params);
            synchronized (LOCK) {
                if (wantModified) MODIFIED_PLAYERS.add(base);
                else MODIFIED_PLAYERS.remove(base);
            }
            if (!quiet) {
                SoundCloudLogger.info("Playback speed set to " + pct + "% (pitch=" + pitch + ")");
            }
        } catch (Throwable t) {
            if (!quiet) {
                SoundCloudLogger.warn("PlaybackSpeed.apply failed", t);
            }
        }
    }

    private static Object unwrapMedia3Player(Object base) throws Exception {
        Method method;
        synchronized (MEDIA3_PLAYER_GETTER) {
            method = MEDIA3_PLAYER_GETTER.get(base.getClass());
        }
        if (method == null) {
            Class<?> playerType = Class.forName("androidx.media3.common.Player", false, base.getClass().getClassLoader());
            Class<?> owner = base.getClass();
            while (owner != null && !owner.getName().equals("com.soundcloud.android.exoplayer.BaseExoPlayer")) {
                owner = owner.getSuperclass();
            }
            if (owner == null) return null;
            for (Method candidate : owner.getDeclaredMethods()) {
                int mods = candidate.getModifiers();
                if (candidate.getParameterTypes().length == 0
                        && playerType.isAssignableFrom(candidate.getReturnType())
                        && Modifier.isPublic(mods) && !Modifier.isAbstract(mods)) {
                    method = candidate;
                    break;
                }
            }
            if (method == null) return null;
            synchronized (MEDIA3_PLAYER_GETTER) {
                MEDIA3_PLAYER_GETTER.put(base.getClass(), method);
            }
        }
        return method.invoke(base);
    }

    private static void resolveMedia3Methods(ClassLoader loader) throws Exception {
        Class<?> playerType = Class.forName("androidx.media3.common.Player", false, loader);
        Class<?> paramsType = Class.forName("androidx.media3.common.PlaybackParameters", false, loader);
        Method setter = null;
        Method getter = null;
        for (Method m : playerType.getMethods()) {
            Class<?>[] pt = m.getParameterTypes();
            if (pt.length == 1 && pt[0] == paramsType && m.getReturnType() == void.class) {
                setter = m;
            } else if (pt.length == 0 && m.getReturnType() == paramsType) {
                getter = m;
            }
        }
        if (setter == null) throw new NoSuchMethodException("Player.setPlaybackParameters");
        parametersCtor = paramsType.getConstructor(float.class, float.class);
        getParametersMethod = getter;
        setParametersMethod = setter;
    }

    public static String extractUrn(Object playbackItem) {
        if (playbackItem == null) return null;
        try {
            Object urn = resolveUrnObject(playbackItem);
            if (urn != null) {
                try {
                    Method getContent = urn.getClass().getMethod("getContent");
                    getContent.setAccessible(true);
                    Object content = getContent.invoke(urn);
                    if (content instanceof String) return (String) content;
                } catch (Throwable ignored) {
                }
                return urn.toString();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object resolveUrnObject(Object playbackItem) throws Exception {
        Class<?> cls = playbackItem.getClass();
        Method getter;
        boolean known;
        synchronized (URN_GETTER) {
            known = URN_GETTER.containsKey(cls);
            getter = URN_GETTER.get(cls);
        }
        if (!known) {
            getter = findUrnGetter(cls);
            if (getter != null) {
                try {
                    getter.setAccessible(true);
                } catch (Throwable ignored) {
                }
            }
            synchronized (URN_GETTER) {
                URN_GETTER.put(cls, getter);
            }
        }
        return getter != null ? getter.invoke(playbackItem) : null;
    }

    private static Method findUrnGetter(Class<?> cls) {
        try {
            return cls.getMethod("getUrn");
        } catch (Throwable ignored) {
        }
        for (Method m : cls.getMethods()) {
            if (m.getParameterTypes().length != 0 || Modifier.isStatic(m.getModifiers())) continue;
            Class<?> rt = m.getReturnType();
            if (rt == null || rt.isPrimitive() || rt == Object.class) continue;
            String name = rt.getName();
            if (name.endsWith(".Urn") || name.endsWith("$Urn") || name.endsWith("TrackUrn")) {
                return m;
            }
        }
        return null;
    }

    private static String extractTitle(Object playbackItem) {
        if (playbackItem == null) return null;
        for (String name : new String[]{"getTitle", "getTrackTitle"}) {
            try {
                Object val = playbackItem.getClass().getMethod(name).invoke(playbackItem);
                if (val instanceof String && !((String) val).isEmpty()) {
                    return (String) val;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    public static void onLiveTrackMetadata(String title, String artist) {
        String urn;
        String effectiveTitle;
        boolean triggerTrash = false;
        synchronized (LOCK) {
            urn = currentUrn;
            if (title != null && !title.trim().isEmpty()) currentTitle = title.trim();
            if (artist != null && !artist.trim().isEmpty()) {
                boolean wasEmpty = (currentArtist == null || currentArtist.isEmpty());
                currentArtist = artist.trim();
                triggerTrash = wasEmpty && urn != null;
            }
            effectiveTitle = currentTitle;
        }
        if (urn != null && effectiveTitle != null && artist != null && !artist.trim().isEmpty()) {
            SoundCloudMixResume.onTrackMetadata(urn, effectiveTitle, artist.trim());
        }
        if (triggerTrash) {
            SoundCloudTrashBin.onPlay(urn, effectiveTitle, artist.trim());
        }
    }

    private static String extractArtist(Object playbackItem) {
        if (playbackItem == null) return null;
        Class<?> cls = playbackItem.getClass();
        Method getter;
        boolean known;
        synchronized (ARTIST_GETTER) {
            known = ARTIST_GETTER.containsKey(cls);
            getter = ARTIST_GETTER.get(cls);
        }
        if (!known) {
            for (String name : new String[]{"getCreatorName", "getArtist", "getUserName", "getUsername"}) {
                try {
                    Method m = cls.getMethod(name);
                    if (m.getParameterTypes().length == 0 && m.getReturnType() == String.class) {
                        getter = m;
                        break;
                    }
                } catch (Throwable ignored) {}
            }
            synchronized (ARTIST_GETTER) {
                ARTIST_GETTER.put(cls, getter);
            }
        }
        if (getter != null) {
            try {
                Object val = getter.invoke(playbackItem);
                if (val instanceof String && !((String) val).trim().isEmpty()) {
                    return ((String) val).trim();
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }
}
