/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.Collection;
import java.util.Set;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.shared.utils.Logger;

/** Debug-only trace at the native filter boundary. Never logs URIs or remote playback. */
@SuppressWarnings("unused")
public final class PairTrackSelection {
    public interface Track {
        Uri rvxPairTrackUri();
    }

    private PairTrackSelection() {}

    public static void input(@Nullable Collection<?> videos, @Nullable Collection<?> audios,
                             @Nullable Object limits, @Nullable Set<?> videoItags, @Nullable Set<?> audioItags) {
        if (!BaseSettings.DEBUG.get()) return;

        StreamSwapSources.Source video = pairIn(videos);
        StreamSwapSources.Source audio = pairIn(audios);
        String id = id(video, audio);
        if (id == null) return;

        Logger.printDebug(() -> "filter input v=" + id + " mode=" + AudioFirst.liveMode()
                + " localVideo=" + itag(video) + " localAudio=" + itag(audio)
                + " videoAllowed=" + allowed(videoItags, video) + " audioAllowed=" + allowed(audioItags, audio));
    }

    public static void output(Object[] videos, Object[] audios) {
        if (!BaseSettings.DEBUG.get()) return;

        StreamSwapSources.Source video = pairIn(videos);
        StreamSwapSources.Source audio = pairIn(audios);
        String id = id(video, audio);
        if (id == null) return;

        Logger.printDebug(() -> "filter output v=" + id + " mode=" + AudioFirst.liveMode()
                + " localVideo=" + itag(video) + " localAudio=" + itag(audio)
                + " videoCount=" + videos.length + " audioCount=" + audios.length);
    }

    @Nullable
    private static StreamSwapSources.Source pairIn(@Nullable Collection<?> formats) {
        if (formats == null) return null;
        for (Object format : formats) {
            StreamSwapSources.Source source = pairIn(format);
            if (source != null) return source;
        }
        return null;
    }

    @Nullable
    private static StreamSwapSources.Source pairIn(Object[] formats) {
        for (Object format : formats) {
            StreamSwapSources.Source source = pairIn(format);
            if (source != null) return source;
        }
        return null;
    }

    @Nullable
    private static StreamSwapSources.Source pairIn(Object format) {
        if (!(format instanceof Track track)) return null;

        Uri uri = track.rvxPairTrackUri();
        StreamSwapSources.Source source = uri == null ? null : StreamSwapSources.find(uri);
        return source == null || StreamSwapSources.KIND_RAW.equals(source.served.kind()) ? null : source;
    }

    @Nullable
    private static String id(@Nullable StreamSwapSources.Source video, @Nullable StreamSwapSources.Source audio) {
        return video != null ? video.videoId : audio != null ? audio.videoId : null;
    }

    private static int itag(@Nullable StreamSwapSources.Source source) {
        return source == null ? -1 : source.served.itag();
    }

    private static String allowed(@Nullable Set<?> itags, @Nullable StreamSwapSources.Source source) {
        if (source == null) return "n/a";
        return itags == null ? "unset" : Boolean.toString(itags.contains(source.served.itag()));
    }
}
