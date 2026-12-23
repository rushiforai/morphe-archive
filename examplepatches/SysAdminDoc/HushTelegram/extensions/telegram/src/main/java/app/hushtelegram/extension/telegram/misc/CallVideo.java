/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Record video too (#131): while {@link CallRecorder} records a video chat, a live stream or a
 * private video call, the video that comes in is recorded with it, into one .mp4. This decides
 * whose video that is and has Telegram send it here as well as to the screen. {@link CallFilm}
 * turns it into the film.
 *
 * <p>The film follows the screen. The camera or shared screen somebody put on stage is the one
 * recorded. With several on and none on stage, starting the recording from the record button asks
 * which one, or for the sound only, and a recording that started by itself takes the first. When a
 * video ends, the next one that's on follows, and with none the film goes black until one starts.
 * What this phone's own camera sends isn't recorded.
 *
 * <p>Only video that's already in the call is taken, at the size Telegram gets it, so nothing more
 * is asked of Telegram's servers. Everything here runs on the main thread, except {@link #open} and
 * the frames themselves. While the switch is on, the record button shows on every call, red for as
 * long as the call is recorded.
 */
public final class CallVideo {
    private CallVideo() {}

    private static final String FAMILY = CallRecorder.FAMILY;
    static final String FILMED = "call videos recorded";
    /** How often a recording looks again at which videos are on. */
    static final long LOOK_MS = 1_000;
    /** The film waits this long for the chooser, then takes the first video until it's answered. */
    static final long ANSWER_MS = 15_000;
    /** The chooser's answer for no video at all, which no video of Telegram's is called. */
    static final String SOUND_ONLY = "";

    /** One video that's on in the call. */
    static final class Source {
        /** Telegram's own name for the video, one for each camera and each shared screen. */
        final String key;
        /** Whose it is, empty when there's no name to give. */
        final String name;
        final boolean screen;
        /** Telegram's participant in a voice chat or stream, null in a private call. */
        @Nullable final Object participant;

        Source(String key, String name, boolean screen, @Nullable Object participant) {
            this.key = key;
            this.name = name;
            this.screen = screen;
            this.participant = participant;
        }
    }

    /** Telegram's side: {@link CallVideoHost} on a phone. */
    interface Host {
        /** The call that's on, or null. */
        @Nullable Object service() throws ReflectiveOperationException;

        /** The videos coming in on [service], in the order Telegram shows them. */
        List<Source> live(Object service) throws ReflectiveOperationException;

        /** A receiver of video that hands each frame to [taker]. */
        Object sink(Consumer<Object> taker) throws ReflectiveOperationException;

        /** Has [source]'s frames go to [sink] too. False when the call can't, for now. */
        boolean add(Object service, Source source, Object sink) throws ReflectiveOperationException;

        void remove(Object service, Source source, Object sink) throws ReflectiveOperationException;

        /** The graphics context the call's frames are drawn in. */
        Object graphics() throws ReflectiveOperationException;
    }

    interface Films {
        CallFilm film(File picture, Consumer<CallFilm> over) throws ReflectiveOperationException;
    }

    /** One stretch of one source. Nothing gets through once it's closed, even if the call still holds the receiver. */
    private static final class Tap implements Consumer<Object> {
        final Object service;
        final Source source;
        @Nullable Object sink;
        @Nullable private volatile CallFilm film;

        Tap(Object service, Source source, CallFilm film) {
            this.service = service;
            this.source = source;
            this.film = film;
        }

        @Override public void accept(Object frame) {
            CallFilm into = film;
            if (into != null) into.take(frame);
        }

        void close() {
            film = null;
        }
    }

    private static final CallVideoHost TELEGRAM = new CallVideoHost();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable LOOK = CallVideo::look;

    // Swapped by tests.
    static Host host = TELEGRAM;
    static Films films = CallVideo::film;

    // The main thread's, but for [graphics], which the film's thread reads once a frame has come.
    @Nullable private static CallFilm film;
    @Nullable private static Tap tap;
    /** The video on stage, kept whether or not a recording is on, since one may start later. */
    @Nullable private static String stage;
    @Nullable private static String picked;
    /** Until when the film waits for the chooser's answer, on the phone's clock. */
    private static long waitUntil;
    @Nullable private static volatile Object graphics;

    /** Whether calls are recorded with their video. */
    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.RECORD_CALLS_VIDEO.get() && !HushTelegramPause.isPaused()
                    && PatchFamily.Capability.CALL_VIDEO_RECORDING.installed();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "record video switch read", failure);
            return false;
        }
    }

    /**
     * Telegram putting a participant's camera ([screencast] 0) or shared screen (1) on stage
     * ([full] 1), or taking it off (0), as it asks for that video in full or in part.
     */
    public static void stage(@Nullable Object participant, int full, int screencast) {
        HookStatus.invoked(FAMILY);
        try {
            String key = participant == null ? null : key(participant, screencast != 0);
            if (key == null) return;
            if (full != 0) {
                stage = key;
            } else if (key.equals(stage)) {
                stage = null;
            }
            // Telegram takes one off right before it puts the next on, so look once both are done.
            if (film != null) again(0);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "video on stage", failure);
        }
    }

    /** Telegram's name for the participant's camera or shared screen, null while it's off. */
    @Nullable
    static String key(Object participant, boolean screen) {
        return CallPeer.text(CallPeer.read(participant, screen ? "presentationEndpoint" : "videoEndpoint"));
    }

    /** The recorder's thread, as a call's file is opened: the film for it, or null to record the sound alone. */
    @Nullable
    static CallRecorder.Film open(File sound) {
        if (!on()) return null;
        try {
            CallFilm opened = films.film(new File(sound.getParentFile(), sound.getName().replace(".m4a", ".mp4")),
                    over -> MAIN.post(() -> stop(over)));
            MAIN.post(() -> start(opened));
            return opened;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "call video start", failure);
            return null;
        }
    }

    private static CallFilm film(File picture, Consumer<CallFilm> over) {
        return new CallFilm(picture, TELEGRAM, (file, width, height) -> {
            Object shared = graphics;
            if (shared == null) throw new IllegalStateException("A frame came before the call's graphics");
            return new CallVideoEncoder(file, width, height, shared);
        }, CallVideoFile::join, CallRecorder.clock, over);
    }

    private static void start(CallFilm opened) {
        letGo();
        film = opened;
        again(0);
    }

    private static void stop(CallFilm over) {
        if (film != over) return;
        letGo();
        film = null;
        picked = null;
        waitUntil = 0;
        MAIN.removeCallbacks(LOOK);
    }

    private static void again(long after) {
        MAIN.removeCallbacks(LOOK);
        MAIN.postDelayed(LOOK, after);
    }

    /** Finds the video to record now and moves the film over to it, then looks again in a second. */
    private static void look() {
        CallFilm into = film;
        if (into == null) return;
        try {
            Object service = on() ? host.service() : null;
            List<Source> live = service == null ? Collections.emptyList() : host.live(service);
            Tap now = tap;
            Source next = CallRecorder.clock.getAsLong() < waitUntil ? null : choose(live, stage, picked, now == null ? null : now.source.key);
            if (now != null && (next == null || now.service != service || !now.source.key.equals(next.key))) {
                letGo();
                now = null;
                if (next == null) into.black();
            }
            if (next != null && now == null) take(service, next, into);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "call video source", failure);
        } finally {
            again(LOOK_MS);
        }
    }

    private static void take(Object service, Source source, CallFilm into) throws ReflectiveOperationException {
        if (graphics == null) graphics = host.graphics();
        Tap next = new Tap(service, source, into);
        next.sink = host.sink(next);
        if (host.add(service, source, next.sink)) tap = next;
    }

    /** Takes the receiver back, unless the call it was in is over and took it along. */
    private static void letGo() {
        Tap old = tap;
        tap = null;
        if (old == null) return;
        old.close();
        try {
            if (host.service() == old.service) host.remove(old.service, old.source, old.sink);
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "call video release", failure);
        }
    }

    /** The video on stage, or the one picked, or the one already being recorded, or the first that's on. */
    @Nullable
    static Source choose(List<Source> live, @Nullable String stage, @Nullable String picked, @Nullable String current) {
        if (SOUND_ONLY.equals(picked)) return null;
        for (String key : new String[]{stage, picked, current}) {
            for (Source source : live) if (source.key.equals(key)) return source;
        }
        return live.isEmpty() ? null : live.get(0);
    }

    /** The record button started a recording: with several videos on and none on stage, asks which one to record. */
    static void ask(Context context) {
        if (!on()) return;
        try {
            picked = null;
            Object service = host.service();
            List<Source> live = service == null ? Collections.emptyList() : host.live(service);
            if (live.size() < 2) return;
            List<String> keys = new ArrayList<>();
            List<String> labels = new ArrayList<>();
            for (Source source : live) {
                if (source.key.equals(stage)) return;
                keys.add(source.key);
                labels.add(label(context, source));
            }
            keys.add(SOUND_ONLY);
            labels.add(L10n.t(context, "Sound only"));
            Dialog dialog = MessageMenu.choices(context, L10n.t(context, "Video to record"), labels, index -> picked = keys.get(index));
            dialog.setOnDismissListener(closed -> {
                waitUntil = 0;
                if (film != null) again(0);
            });
            dialog.show();
            waitUntil = CallRecorder.clock.getAsLong() + ANSWER_MS;
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "call video choice", failure);
        }
    }

    private static String label(Context context, Source source) {
        String name = source.name.isEmpty() ? L10n.t(context, "Unknown") : L10n.isolate(source.name);
        return source.screen ? L10n.f(context, "%1$s, shared screen", name) : L10n.f(context, "%1$s, camera", name);
    }

    static void resetForTests() {
        MAIN.removeCallbacks(LOOK);
        film = null;
        tap = null;
        stage = null;
        picked = null;
        waitUntil = 0;
        graphics = null;
    }
}
