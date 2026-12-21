package app.template.extension.xswipe;

import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * "Duck other audio" patch: when an X video with sound plays, other apps
 * (music, YouTube...) are lowered instead of stopped, and come back up when
 * the video pauses or closes. That is Android's AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK:
 * the system ducks the other app while we hold focus and restores it on abandon.
 *
 * The patch redirects every AudioManager focus call in X here, same as
 * AudioFocusBypass, but instead of swallowing the request it re-issues it as
 * a ducking request. X only asks for focus when a video actually plays with
 * sound, so muted timeline autoplay does not duck anything.
 */
public final class AudioDuck {
    private AudioDuck() { }

    /** Active lease surfaces ("video", "spaces", ...). Duck only for video alone. */
    private static final java.util.Set<String> SURFACES =
            Collections.synchronizedSet(new java.util.HashSet<>());
    private static volatile AudioManager lastAm;
    private static volatile AudioFocusRequest lastOriginal;
    private static volatile AudioFocusRequest duckHeld;

    public static void onLeaseAcquire(Object lease) { onLeaseAcquire(surfaceOf(lease)); }

    private static String surfaceOf(Object lease) {
        try {
            Object v = lease.getClass().getField("a").get(lease);
            return v instanceof String ? (String) v : null;
        } catch (Throwable t) { return null; }
    }

    private static void onLeaseAcquire(String surface) {
        android.util.Log.d("XSwipe", "duck: lease acquire " + surface + " active=" + SURFACES);
        if (surface == null) return;
        SURFACES.add(surface);
        // Spaces (or anything non-video) joined while we hold a ducking request:
        // upgrade to the original request so Spaces is never ducked / ducking.
        if (!"video".equals(surface) && duckHeld != null && lastAm != null && lastOriginal != null) {
            try { lastAm.requestAudioFocus(lastOriginal); } catch (Throwable ignored) { }
            duckHeld = null;
        }
    }

    public static void onLeaseRelease(Object lease) { onLeaseRelease(surfaceOf(lease)); }

    private static void onLeaseRelease(String surface) {
        android.util.Log.d("XSwipe", "duck: lease release " + surface + " active=" + SURFACES);
        if (surface != null) SURFACES.remove(surface);
    }

    private static boolean videoOnly() {
        synchronized (SURFACES) {
            return SURFACES.size() == 1 && SURFACES.contains("video");
        }
    }

    /** Our ducking request for each original request object, so abandon matches. */
    private static final Map<AudioFocusRequest, AudioFocusRequest> OURS =
            Collections.synchronizedMap(new IdentityHashMap<>());

    public static int requestAudioFocus(AudioManager am,
                                        AudioManager.OnAudioFocusChangeListener listener,
                                        int streamType, int durationHint) {
        try {
            return am.requestAudioFocus(listener, streamType,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK);
        } catch (Throwable t) {
            return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
    }

    public static int requestAudioFocus(AudioManager am, AudioFocusRequest request) {
        lastAm = am;
        lastOriginal = request;
        android.util.Log.d("XSwipe", "duck: focus request surfaces=" + SURFACES + " videoOnly=" + videoOnly());
        if (!videoOnly()) {
            try { return am.requestAudioFocus(request); }
            catch (Throwable t) { return AudioManager.AUDIOFOCUS_REQUEST_GRANTED; }
        }
        try {
            AudioFocusRequest ours = new AudioFocusRequest.Builder(
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                            .build())
                    .setOnAudioFocusChangeListener(
                            change -> { })
                    .build();
            OURS.put(request, ours);
            duckHeld = ours;
            int result = am.requestAudioFocus(ours);
            android.util.Log.d("XSwipe", "duck: request result=" + result);
            return result;
        } catch (Throwable t) {
            android.util.Log.d("XSwipe", "duck: request failed " + t);
            return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
    }

    public static int abandonAudioFocus(AudioManager am,
                                        AudioManager.OnAudioFocusChangeListener listener) {
        android.util.Log.d("XSwipe", "duck: abandon legacy surfaces=" + SURFACES);
        try {
            return am.abandonAudioFocus(listener);
        } catch (Throwable t) {
            return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
    }

    public static int abandonAudioFocusRequest(AudioManager am, AudioFocusRequest request) {
        android.util.Log.d("XSwipe", "duck: abandon request surfaces=" + SURFACES);
        try {
            AudioFocusRequest ours = OURS.remove(request);
            if (ours == duckHeld) duckHeld = null;
            return am.abandonAudioFocusRequest(ours != null ? ours : request);
        } catch (Throwable t) {
            return AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
        }
    }
}
