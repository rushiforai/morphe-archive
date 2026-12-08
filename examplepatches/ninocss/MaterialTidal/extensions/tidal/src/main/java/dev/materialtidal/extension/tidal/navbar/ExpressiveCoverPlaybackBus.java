package dev.materialtidal.extension.tidal.navbar;

import android.os.Handler;
import android.os.Looper;

import java.util.Locale;

import dev.materialtidal.extension.tidal.home.ExpressiveHomeBridge;

/**
 * Lightweight process-wide playback state bus for expressive cover shape rotation & morphing.
 * Updated from {@link ExpressiveScaffoldBridge} (mini-player) and
 * {@link dev.materialtidal.extension.tidal.player.ExpressivePlayerBridge} (full player) and
 * consulted by Android View and Jetpack Compose cover renderers.
 */
public final class ExpressiveCoverPlaybackBus {

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile boolean playing;
    private static volatile String currentTitle = "";
    private static volatile String currentArtist = "";
    private static volatile String currentCoverId = "";
    private static volatile String currentSourceName = "";

    private static volatile String normTitle = "";
    private static volatile String normArtist = "";
    private static volatile String normSource = "";
    private static volatile int generation;

    private ExpressiveCoverPlaybackBus() {
    }

    public static void updateFromMiniPlayer(String title, String artist, String coverId, String playState) {
        boolean isPlay = playState != null && playState.toUpperCase(Locale.ROOT).contains("PLAY");
        updateInternal(title, artist, coverId, null, isPlay);
    }

    public static void updateFromFullPlayer(
            String title,
            String artist,
            String coverId,
            String playState,
            String sourceName
    ) {
        boolean isPlay = playState != null && playState.toUpperCase(Locale.ROOT).contains("PLAY");
        updateInternal(title, artist, coverId, sourceName, isPlay);
    }

    public static void setActiveSourceHint(String sourceName) {
        String s = normalize(sourceName);
        if (s.isEmpty() || s.equals(normSource)) {
            return;
        }
        currentSourceName = sourceName.trim();
        normSource = s;
        generation++;
        dispatchChanged();
    }

    private static void updateInternal(
            String title,
            String artist,
            String coverId,
            String sourceName,
            boolean isPlay
    ) {
        String tRaw = title != null ? title.trim() : "";
        String aRaw = artist != null ? artist.trim() : "";
        String cRaw = coverId != null ? coverId.trim() : "";
        String sRaw = sourceName != null ? sourceName.trim() : null;

        String nt = normalize(tRaw);
        String na = normalize(aRaw);
        String ns = sRaw != null ? normalize(sRaw) : normSource;

        boolean changed = (playing != isPlay)
                || !nt.equals(normTitle)
                || !na.equals(normArtist)
                || (!cRaw.isEmpty() && !cRaw.equals(currentCoverId))
                || (sRaw != null && !ns.equals(normSource));

        playing = isPlay;
        currentTitle = tRaw;
        currentArtist = aRaw;
        if (!cRaw.isEmpty()) {
            currentCoverId = cRaw;
        }
        if (sRaw != null) {
            currentSourceName = sRaw;
            normSource = ns;
        }
        normTitle = nt;
        normArtist = na;

        if (changed) {
            generation++;
            dispatchChanged();
        }
    }

    private static void dispatchChanged() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            notifyListenersOnUiThread();
        } else {
            MAIN_HANDLER.post(ExpressiveCoverPlaybackBus::notifyListenersOnUiThread);
        }
    }

    private static void notifyListenersOnUiThread() {
        try {
            ExpressiveCoverShapeViews.onPlaybackStateChanged();
        } catch (Throwable ignored) {
        }
        try {
            ExpressiveHomeBridge.onPlaybackStateChanged();
        } catch (Throwable ignored) {
        }
    }

    public static boolean isPlaying() {
        return playing;
    }

    public static int getGeneration() {
        return generation;
    }

    public static String getCurrentTitle() {
        return currentTitle;
    }

    public static String getCurrentArtist() {
        return currentArtist;
    }

    public static String getCurrentCoverId() {
        return currentCoverId;
    }

    public static String getCurrentSourceName() {
        return currentSourceName;
    }

    public static boolean matchesCurrentTrack(CharSequence title, CharSequence artist) {
        if (normTitle.isEmpty()) {
            return false;
        }
        String nt = normalize(title);
        if (nt.isEmpty() || !nt.equals(normTitle)) {
            return false;
        }
        if (normArtist.isEmpty()) {
            return true;
        }
        String na = normalize(artist);
        if (na.isEmpty()) {
            return true;
        }
        return na.equals(normArtist) || na.contains(normArtist) || normArtist.contains(na);
    }

    public static boolean matchesCurrentSource(CharSequence title) {
        if (normSource.isEmpty()) {
            return false;
        }
        String nt = normalize(title);
        return !nt.isEmpty() && nt.equals(normSource);
    }

    public static boolean matchesCurrentCoverId(Object candidate) {
        String cid = currentCoverId;
        if (candidate == null || cid == null || cid.isEmpty()) {
            return false;
        }
        return candidate.toString().contains(cid);
    }

    private static String normalize(CharSequence cs) {
        if (cs == null) {
            return "";
        }
        return cs.toString().trim().toLowerCase(Locale.ROOT);
    }
}
