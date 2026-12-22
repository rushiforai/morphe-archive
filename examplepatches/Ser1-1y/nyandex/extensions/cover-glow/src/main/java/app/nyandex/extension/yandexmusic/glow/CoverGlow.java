/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.glow;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioFormat;
import android.media.AudioTimestamp;
import android.media.AudioTrack;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;

/**
 * A glow behind the cover of the full-screen player that pulses with the music.
 *
 * <p>Two hooks of the patch end here. The player's {@code AudioTrack.write} calls go through
 * {@link #write}: that is the sound exactly as the sound card gets it, and the same
 * {@code AudioTrack} tells which frame is being heard, so the picture is in time with the sound.
 * The cover carousel of the player goes through {@link #bind}, which gives Compose the factory
 * of the {@link GlowView} drawn behind the cover, and {@link #span}, the height of that view.
 *
 * <p>Nothing here may break playback or the player screen, so every hook catches its own errors.
 */
@SuppressWarnings("unused")
public final class CoverGlow {
    static final String TAG = "NyandexCoverGlow";
    /** The preferences of the Nyandex settings page (NyandexSettings). */
    static final String PREFERENCES = "nyandex";
    static final String ENABLED_KEY = "cover_glow";

    /** Used while the sound card gives no timestamp: its usual delay after the playback head. */
    private static final long OUTPUT_DELAY_MS = 80;
    /** A frame is on the screen about this long after it was drawn. */
    private static final long DISPLAY_DELAY_MS = 30;
    private static final long CLOCK_PERIOD_NANOS = 100_000_000L;
    private static final long SECOND_NANOS = 1_000_000_000L;
    /** Another AudioTrack takes over only when the current one was silent this long. */
    private static final long TRACK_IDLE_NANOS = 300_000_000L;
    /** The glow view's height in covers: 2 x (cover + rings + carousel padding). */
    static final float SPAN = 4.4f;

    private static final GlowEnvelope ENVELOPE = new GlowEnvelope();
    private static final AudioTimestamp STAMP = new AudioTimestamp();

    private static volatile WeakReference<AudioTrack> track = new WeakReference<>(null);
    /** Another track that writes while the current one still plays, and the bytes it took so far. */
    private static WeakReference<AudioTrack> other = new WeakReference<>(null);
    private static long otherBytes;
    private static volatile boolean pcm;
    private static volatile int rate;
    private static volatile long lastWriteNanos;
    /** Whether a glow is on the screen, that is, whether the sound has to be measured. */
    private static volatile boolean listening;
    /** The view that stopped redrawing itself until sound is written again. */
    private static volatile GlowView sleeper;

    private static volatile Object factory;
    private static volatile boolean factoryFailed;
    private static volatile Object unit;
    private static volatile WeakReference<GlowView> shown = new WeakReference<>(null);
    /** The colour of the current cover (ARGB, 0 when the app gave none) and the side of the cover in dp. */
    private static volatile int coverColor;
    private static volatile float coverSide;

    // The playback clock; UI thread only.
    private static AudioTrack clockTrack;
    private static long clockNanos;
    private static long clockFrame;

    private CoverGlow() {
    }

    /**
     * Replaces {@code audioTrack.write(data, size, mode)} in the player. The original call is made
     * first and its result is returned whatever happens after it.
     */
    public static int write(AudioTrack audioTrack, ByteBuffer data, int size, int mode) {
        int position = -1;
        try {
            if (data != null) position = data.position();
        } catch (Throwable ignored) {
        }
        int written = audioTrack.write(data, size, mode);
        if (written > 0 && position >= 0) {
            try {
                heard(audioTrack, data, position, written);
            } catch (Throwable throwable) {
                Log.e(TAG, "Sound was not measured", throwable);
            }
        }
        return written;
    }

    private static void heard(AudioTrack audioTrack, ByteBuffer data, int position, int written) {
        long now = System.nanoTime();
        AudioTrack current = track.get();
        if (current != audioTrack) {
            // The position in a track is counted from its first write, also while another one plays.
            long before = other.get() == audioTrack ? otherBytes : 0;
            // Two tracks at once (a short sound over the music): stay with the one that plays.
            if (current != null && now - lastWriteNanos < TRACK_IDLE_NANOS && playing(current)) {
                if (before == 0) other = new WeakReference<>(audioTrack);
                otherBytes = before + written;
                return;
            }
            other = new WeakReference<>(null);
            int channels = audioTrack.getChannelCount();
            int sampleRate = audioTrack.getSampleRate();
            pcm = audioTrack.getAudioFormat() == AudioFormat.ENCODING_PCM_16BIT && channels >= 1 && sampleRate >= 8000;
            if (pcm) {
                ENVELOPE.configure(sampleRate, channels);
                ENVELOPE.skip(before);
            }
            rate = sampleRate;
            track = new WeakReference<>(audioTrack);
        }
        lastWriteNanos = now;
        if (!pcm) return;
        if (listening) {
            ENVELOPE.write(data, position, written);
        } else {
            ENVELOPE.skip(written);
        }
        GlowView waiting = sleeper;
        if (waiting != null) {
            sleeper = null;
            waiting.wake();
        }
    }

    private static boolean playing(AudioTrack audioTrack) {
        try {
            return audioTrack.getPlayState() == AudioTrack.PLAYSTATE_PLAYING;
        } catch (Throwable throwable) {
            return false;
        }
    }

    /**
     * Called when the player composes its cover carousel.
     *
     * @param color the app's colour of the current cover, an {@code Integer} ARGB or RGB; null if none
     * @param side  the side of the square cover in dp; the carousel is as high as the cover
     * @return a {@code kotlin.jvm.functions.Function1} for Compose's {@code AndroidView}, both its
     * view factory and its update block; null if it cannot be made, and then no view is added
     */
    public static Object bind(Object color, float side) {
        try {
            int argb = color instanceof Integer ? opaque((Integer) color) : 0;
            boolean changed = argb != coverColor || side != coverSide;
            coverColor = argb;
            coverSide = side;
            GlowView view = shown.get();
            if (changed && view != null) view.coverChanged();
        } catch (Throwable throwable) {
            Log.e(TAG, "Cover was not read", throwable);
        }
        return factory();
    }

    /** The cover colour without transparency; 0 stays "no colour". The app may give it without alpha. */
    static int opaque(int color) {
        return color == 0 ? 0 : color | 0xFF000000;
    }

    /**
     * The height of the glow view in dp for a cover of this side. The view is centred on the top of
     * the cover and reaches past its bottom by the room the rings need and the carousel's top padding.
     */
    public static float span(float side) {
        return side * SPAN;
    }

    static int coverColor() {
        return coverColor;
    }

    static float coverSide() {
        return coverSide;
    }

    /**
     * The app's own Kotlin runtime provides {@code Function1}, so it is implemented with a dynamic
     * proxy. Compose calls it with a Context to make the view and with the view to update it.
     */
    private static Object factory() {
        Object current = factory;
        if (current != null || factoryFailed) return current;
        try {
            Class<?> function1 = Class.forName("kotlin.jvm.functions.Function1", false, CoverGlow.class.getClassLoader());
            current = Proxy.newProxyInstance(function1.getClassLoader(), new Class<?>[]{function1},
                    (proxy, method, arguments) -> {
                        if (method.getDeclaringClass() == Object.class) {
                            switch (method.getName()) {
                                case "hashCode":
                                    return System.identityHashCode(proxy);
                                case "equals":
                                    return arguments != null && proxy == arguments[0];
                                default:
                                    return "NyandexCoverGlow";
                            }
                        }
                        Object argument = arguments != null && arguments.length == 1 ? arguments[0] : null;
                        if (argument instanceof Context) return new GlowView((Context) argument);
                        return unit();
                    });
            factory = current;
        } catch (Throwable throwable) {
            factoryFailed = true;
            Log.e(TAG, "The glow view cannot be added", throwable);
        }
        return current;
    }

    /** {@code kotlin.Unit}, the result Kotlin expects from the update block. */
    private static Object unit() {
        Object current = unit;
        if (current != null) return current;
        try {
            Class<?> type = Class.forName("kotlin.Unit", false, CoverGlow.class.getClassLoader());
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == type) {
                    field.setAccessible(true);
                    current = field.get(null);
                    break;
                }
            }
            unit = current;
        } catch (Throwable ignored) {
        }
        return current;
    }

    /** The view is on the screen and wants the sound measured (or not any more). */
    static void listen(GlowView view, boolean on) {
        if (on) {
            shown = new WeakReference<>(view);
            listening = true;
        } else if (shown.get() == view || shown.get() == null) {
            listening = false;
            if (sleeper == view) sleeper = null;
        }
    }

    /** The view has nothing to animate; {@link GlowView#wake} is called when sound is written again. */
    static void sleep(GlowView view) {
        sleeper = view;
    }

    /**
     * Follow the sound up to what is heard now. UI thread.
     *
     * @return whether music plays on this device and its level is known
     */
    static boolean follow(long nanos) {
        try {
            AudioTrack current = track.get();
            if (current == null || !pcm || rate <= 0) return false;
            if (current.getPlayState() != AudioTrack.PLAYSTATE_PLAYING) return false;
            long frame = heardFrame(current, nanos) + DISPLAY_DELAY_MS * rate / 1000;
            return ENVELOPE.advance(frame);
        } catch (Throwable throwable) {
            // A released track throws; the next write brings a new one.
            return false;
        }
    }

    /**
     * The frame at the speaker. The sound card's timestamp is exact; without one the playback head
     * minus a usual output delay is used. Either is read ten times a second and extended by the clock.
     */
    private static long heardFrame(AudioTrack current, long nanos) {
        if (current != clockTrack || nanos - clockNanos > CLOCK_PERIOD_NANOS || nanos < clockNanos) {
            long head = current.getPlaybackHeadPosition() & 0xFFFFFFFFL;
            long frame = head - OUTPUT_DELAY_MS * rate / 1000;
            if (current.getTimestamp(STAMP)) {
                long age = nanos - STAMP.nanoTime;
                long stamped = STAMP.framePosition + age * rate / SECOND_NANOS;
                if (age >= 0 && age < SECOND_NANOS && stamped <= head + rate / 10 && stamped >= head - rate) {
                    frame = stamped;
                }
            }
            clockTrack = current;
            clockNanos = nanos;
            clockFrame = frame;
        }
        return clockFrame + (nanos - clockNanos) * rate / SECOND_NANOS;
    }

    static float pulse(int blocksAgo) {
        return ENVELOPE.pulse(blocksAgo);
    }

    static float body() {
        return ENVELOPE.body();
    }

    /** The switch of the Nyandex settings page; on unless turned off there. */
    static boolean enabled(Context context) {
        try {
            SharedPreferences preferences = context.getApplicationContext()
                    .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
            return preferences.getBoolean(ENABLED_KEY, true);
        } catch (Throwable throwable) {
            return true;
        }
    }
}
