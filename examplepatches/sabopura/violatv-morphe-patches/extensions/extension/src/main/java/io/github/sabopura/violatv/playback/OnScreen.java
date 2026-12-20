package io.github.sabopura.violatv.playback;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.danmaku.Danmaku;

/**
 * The player on the stream screen (not a preview in a feed), as the player's shared hooks saw it take its
 * view, and a tick every [TICK_MILLIS] while its view stays in the window, which the features that watch the
 * player share. Held weakly, so a closed player goes away.
 */
final class OnScreen {
    private static final int FEATURE = Features.CORE_PLAYER_HOOKS;
    static final long TICK_MILLIS = 2_000;
    /** Live streams are told apart from videos by length: IVS knows none (or a month or more) for live. */
    static final long LIVE_LENGTH = 30L * 24 * 60 * 60 * 1000;
    private static WeakReference<Object> presenter = new WeakReference<>(null);
    private static WeakReference<View> view = new WeakReference<>(null);
    private static boolean ticking;
    private static Handler main;

    private OnScreen() {
    }

    /** A player took its view: once laid out, it's the one on screen if it sits in the stream screen. */
    static void attached(Object player, View shown) {
        shown.post(() -> {
            try {
                ViewGroup theatre = theatre(shown);
                if (theatre == null) return;
                presenter = new WeakReference<>(player);
                view = new WeakReference<>(shown);
                if (PlayerEvents.applied(Features.DANMAKU_CHAT)) Danmaku.player(shown, theatre);
                if (PlayerEvents.applied(Features.PLAYBACK_LANDSCAPE)) Landscape.turn(shown);
                if (PlayerEvents.applied(Features.PLAYBACK_RELOAD)) Reload.reset();
                if (PlayerEvents.applied(Features.PLAYBACK_AUDIO_ONLY)) AudioOnly.attached(shown);
                if (PlayerEvents.applied(Features.PLAYBACK_HIDE_LENGTH)) HideLength.tick(player, shown);
                if (PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)) ChannelMemory.volume(player, shown.getContext());
                if (PlayerEvents.applied(Features.PLAYBACK_STREAM_RHYTHM)) StreamRhythm.tick(player, shown);
                if (PlayerEvents.applied(Features.PLAYBACK_IGNORE_CUTOUT)) Fill.sync(shown);
                if (PlayerEvents.applied(Features.PLAYBACK_LIVE_CAPTIONS)) LiveCaptions.attached(shown, theatre);
                if (!ticking) {
                    ticking = true;
                    main().postDelayed(OnScreen::tick, TICK_MILLIS);
                }
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        });
    }

    static void tick() {
        Object player = presenter();
        View shown = view();
        if (player == null || shown == null || !shown.isAttachedToWindow()) {
            ticking = false;
            if (PlayerEvents.applied(Features.PLAYBACK_EVEN_SOUND)) EvenSound.left();
            if (PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)) ChannelMemory.left(shown == null ? null : shown.getContext());
            if (PlayerEvents.applied(Features.PLAYBACK_IGNORE_CUTOUT)) Fill.left();
            if (PlayerEvents.applied(Features.PLAYBACK_GESTURES)) Gestures.tick(null);
            if (PlayerEvents.applied(Features.PLAYBACK_LIVE_CAPTIONS)) LiveCaptions.left();
            return;
        }
        if (PlayerEvents.applied(Features.PLAYBACK_RELOAD)) Reload.tick(player, shown);
        if (PlayerEvents.applied(Features.PLAYBACK_SPEED)) Speed.tick(player, shown);
        if (PlayerEvents.applied(Features.PLAYBACK_KEEP_LATENCY)) KeepLatency.tick(player);
        if (PlayerEvents.applied(Features.PLAYBACK_AUDIO_ONLY)) AudioOnly.tick(shown);
        if (PlayerEvents.applied(Features.PLAYBACK_WEAK_NETWORK)) WeakNetwork.tick(player, shown);
        if (PlayerEvents.applied(Features.PLAYBACK_KEEP_PLACE)) KeepPlace.tick(player, shown.getContext());
        if (PlayerEvents.applied(Features.PLAYBACK_EVEN_SOUND)) EvenSound.tick(player);
        if (PlayerEvents.applied(Features.PLAYBACK_SKIP_MUTED)) MutedParts.tick(player, shown.getContext());
        if (PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)) ChannelMemory.tick(player, shown.getContext());
        if (PlayerEvents.applied(Features.PLAYBACK_HIDE_LENGTH)) HideLength.tick(player, shown);
        if (PlayerEvents.applied(Features.PLAYBACK_STREAM_RHYTHM)) StreamRhythm.tick(player, shown);
        if (PlayerEvents.applied(Features.PLAYBACK_IGNORE_CUTOUT)) Fill.sync(shown);
        if (PlayerEvents.applied(Features.PLAYBACK_GESTURES)) Gestures.tick(shown);
        if (PlayerEvents.applied(Features.PLAYBACK_LANDSCAPE)) Landscape.tick();
        if (PlayerEvents.applied(Features.PLAYBACK_LIVE_CAPTIONS)) LiveCaptions.tick(player, shown);
        main().postDelayed(OnScreen::tick, TICK_MILLIS);
    }

    /** The presenter of the player on screen, or null. */
    static Object presenter() {
        Object player = presenter.get();
        View shown = view.get();
        return shown != null && shown.isAttachedToWindow() ? player : null;
    }

    /** The presenter of the last player on screen, even while its view is out of the window (the app in the background). */
    static Object last() {
        return presenter.get();
    }

    static View view() {
        return view.get();
    }

    /** The IVS player of [player]'s presenter, or null (none yet, or a player that isn't IVS). */
    static Object media(Object player) {
        if (player == null) return null;
        try {
            Object wrapper = PlayerEvents.wrapperOf(player);
            return wrapper == null ? null : PlayerEvents.mediaOf(wrapper);
        } catch (ClassCastException notIvs) {
            return null;
        }
    }

    /** Whether [player]'s presenter plays a live stream. */
    static boolean live(Object player) {
        Object media = media(player);
        if (media == null) return false;
        long length = PlayerEvents.durationOf(media);
        return length <= 0 || length >= LIVE_LENGTH;
    }

    /** Whether [view] sits in the stream screen's video container (not a feed preview or a clip editor). */
    static boolean inTheatre(View view) {
        return theatre(view) != null;
    }

    /** The stream screen's video container [view] sits in, or null for a feed preview or a clip editor. */
    static ViewGroup theatre(View view) {
        int container = PlayerEvents.id(view, "video_presenter_container");
        if (container == 0) return null;
        for (ViewParent parent = view.getParent(); parent instanceof ViewGroup; parent = parent.getParent()) {
            if (((View) parent).getId() == container) return (ViewGroup) parent;
        }
        return null;
    }

    static synchronized Handler main() {
        if (main == null) main = new Handler(Looper.getMainLooper());
        return main;
    }
}
