/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-11-12
 * Written by lavinhoque33, 2026-11-07.
 */
package app.morphe.extension.music.patches.downloads;

import android.net.Uri;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.music.patches.CrossfadeTrace;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Replaces the stream only: the audio of a downloaded song, or the video of a music video that has a video copy. The
 * online response still owns radio, queue, lyrics, tracking and related content.
 */
@SuppressWarnings("unused")
public final class StreamSwap {
    /** Implemented on the stock response wrapper by the Downloads patch. */
    public interface Response {
        String rvxVideoId();
        byte[] rvxBytes();
        Object rvxWithBytes(byte[] bytes, boolean localStream);
        Object rvxStreams();
    }

    /** The response that answered, the online one it replaced and the sources whose files it plays. */
    private record Replacement(Object online, List<StreamSwapSources.Source> sources) {
        Replacement(Object online, StreamSwapSources.Source... sources) {
            this(online, List.of(sources));
        }

        boolean available() {
            for (StreamSwapSources.Source source : sources) {
                if (!source.available) return false;
            }
            return true;
        }
    }
    private static final Map<Object, Replacement> replacements = Collections.synchronizedMap(new WeakHashMap<>());

    /** The player request that was answered online last: its video id and when. */
    record OnlineDecision(String videoId, long at) {}

    private static volatile OnlineDecision lastOnline;

    private StreamSwap() {}

    /** The last online answer, null when none is held or the last request was answered from a copy. */
    @Nullable
    static OnlineDecision lastOnline() {
        return lastOnline;
    }

    static boolean playsLocal(String videoId) {
        return supported() && StreamSwapSources.playsLocal(videoId);
    }

    /** Enabled by the patch only after every required hook resolves. */
    public static boolean supported() {
        return false;
    }

    public static Object swap(Object original) {
        return swap(original, false);
    }

    /**
     * Swaps the audio of a response the offline replay read from the store, not one the server answered. The same
     * decision as {@link #swap}, except that the stored response is no online answer: it is not handed back to the
     * store and a declined swap does not count as an online request. The original itself is returned on a decline.
     */
    static Object swapStored(Object stored) {
        return swap(stored, true);
    }

    static void publishStored(Object response) {
        if (!(response instanceof Response)) return;
        Replacement accepted = replacements.get(response);
        if (accepted == null) return;

        StreamSwapSources.select(accepted.sources());
        lastOnline = null;
    }

    static boolean isVideoPair(Object response) {
        Replacement accepted = replacements.get(response);
        return accepted != null && accepted.sources().size() == 2;
    }

    static boolean needsWorker(Object value) {
        return supported() && onMainThread() && value instanceof Response response
                && mayPrepare(value, response);
    }

    private static boolean mayPrepare(Object value, Response response) {
        if (replacements.containsKey(value) || !LocalDownloadManager.downloadMode().streamCopy()) return false;
        String id = response.rvxVideoId();
        DownloadedRegistry markers = DownloadedMarkers.loadedRegistry();
        return OfflineReplay.mayHold(id) || markers != null && markers.isDownloaded(id);
    }

    static Object prepareOnline(Object value) {
        return supported() && value instanceof Response response && mayPrepare(value, response) ? swap(value) : value;
    }

    /** The transport result remains the winner while its matching media is resolved off main. */
    static void finishOnline(ReplayFuture target, Object value) {
        if (needsWorker(value)) {
            Utils.runOnBackgroundThread(() -> {
                if (!target.isDone()) target.set(prepareOnline(value));
            });
        } else target.set(prepareOnline(value));
    }

    private static Object swap(Object original, boolean stored) {
        if (!supported()) return original;
        Replacement cached = replacements.get(original);
        if (cached != null) {
            // A response cache may outlive the setting or downloaded file. This path never accesses storage.
            if (!cached.available()) {
                StreamSwapSources.selectOnline(cached.sources().get(0).videoId);
                return cached.online();
            }
            if (onMainThread()) {
                StreamSwapSources.select(cached.sources());
                return original;
            }
            original = cached.online();
        }
        if (!(original instanceof Response adapter)) return original;

        String videoId = "?";
        try {
            videoId = adapter.rvxVideoId();
            if (onMainThread()) return original;
            String gate = StreamSwapLogic.gate(false);
            if (gate != null) return unchanged(original, videoId, gate, stored);
            VideoCopyStore.Playable pair = videoPair(videoId, stored);
            if (pair != null) {
                byte[] onlineBytes = adapter.rvxBytes();
                PlayerResponse online = PlayerResponse.parseFrom(onlineBytes);
                VideoCopyFiles.Entry copy = pair.copy();
                if (StreamSwapLogic.matchesPair(online, videoId, copy.videoId(), copy.songId(), copy.durationMs())) {
                    Object video = swapVideo(original, adapter, pair, stored, onlineBytes, online);
                    if (video != null) return video;
                }
            }

            String copyId = videoId;
            RawAudioFiles.Entry raw = RawAudioStore.find(copyId);
            if (raw == null) {
                copyId = OfflineReplay.canonicalCopyId(videoId);
                if (!copyId.equals(videoId)) raw = RawAudioStore.find(copyId);
            }
            if (raw == null) return unchanged(original, videoId, "no current raw download", stored);
            // A music video the user switched to must stay the online video; audio only would replace it.
            if (!stored && AudioFirst.declinesForVideo(copyId)) {
                return unchanged(original, videoId, "video mode", false);
            }
            PlayerResponse online = PlayerResponse.parseFrom(adapter.rvxBytes());
            if (!online.hasStreamingData()) {
                // A downloaded item may have disappeared from Music. Only the player falls back to its
                // verified local response; the online queue, lyrics and other requests stay connected.
                if (!stored && copyId.equals(videoId) && LocalDownloadManager.downloadMode().streamCopy()) {
                    byte[] bytes = OfflineReplay.storedForPlayer(videoId, true);
                    if (bytes != null) {
                        Object saved = adapter.rvxWithBytes(bytes, true);
                        if (saved != null && saved != original) {
                            Object prepared = OfflineReplay.finishPlayer(saved, videoId);
                            if (prepared != null) return prepared;
                        }
                    }
                }
                return unchanged(original, videoId, "no StreamingData", stored);
            }
            // The online answer holds the video the Video pill may ask for; the swap keeps it only when it is direct.
            if (!stored) PillVideoSwitch.rememberOnlineVideo(videoId, online);
            Format live = VideoCopyLogic.adaptiveOf(online, raw.itag());
            Format selected = live;
            if (selected == null || StreamSwapLogic.mismatch(raw, selected, online) != null) {
                byte[] savedBytes = OfflineCopyStore.response(copyId);
                PlayerResponse savedResponse = savedBytes == null ? null : PlayerResponse.parseFrom(savedBytes);
                selected = StreamSwapLogic.savedAudio(videoId, copyId, raw, online, savedResponse);
            }
            if (selected == null) return unchanged(original, videoId, "no matching stored audio descriptor", stored);
            if (!stored && copyId.equals(videoId)) rememberOnlineResponse(videoId,
                    StreamSwapLogic.replaceAudio(online, selected).toByteArray(), raw.itag());

            StreamSwapSources.Source source = copyId.equals(videoId)
                    ? StreamSwapSources.issue(videoId, raw, VideoCopyLogic.fallbackUrl(selected, live))
                    : StreamSwapSources.issueAlias(videoId, copyId, raw);
            if (source == null) return unchanged(original, videoId, "raw file changed", stored);

            Format local = selected.toBuilder().setUrl(source.token).clearSignatureCipher().build();
            PlayerResponse hybrid = OnlineVideoHybrid.hybrid(online, local, videoId, stored);
            PlayerResponse replacement = hybrid != null ? hybrid : StreamSwapLogic.replaceAudio(online, local);
            if (stored) replacement = OfflinePlaybackArtwork.player(replacement, videoId);
            Object result = adapter.rvxWithBytes(replacement.toByteArray(), true);
            if (result == null || result == original) {
                return unchanged(original, videoId, "stock adapter declined", stored);
            }
            Replacement accepted = new Replacement(original, source);
            replacements.put(result, accepted);
            if (hybrid != null) OnlineVideoHybrid.accepted(result, videoId, source);
            if (!stored) {
                StreamSwapSources.select(accepted.sources());
                lastOnline = null;
            }
            String id = videoId;
            int itag = raw.itag();
            Logger.printDebug(() -> "StreamSwap: decision=SWAP v=" + id + " itag=" + itag);
            if (CrossfadeTrace.isTransitionObserved()) {
                CrossfadeTrace.event("SOURCE", null, () -> "videoId=" + id + " source=FILE itag=" + itag
                        + " kind=audio sabr=false");
            }
            return result;
        } catch (Exception ex) {
            return unchanged(original, videoId, "raw copy or response unavailable", stored);
        }
    }

    @Nullable
    private static VideoCopyStore.Playable videoPair(String id, boolean stored) {
        VideoCopyStore.Playable exact = VideoCopyStore.playable(id);
        if (exact != null || stored) return exact;

        String videoId = VideoCopyStore.videoOf(id);
        return videoId == null || videoId.equals(id) ? null : VideoCopyStore.playable(videoId);
    }

    private record Soundtrack(Format format, StreamSwapSources.Source source) {}

    @Nullable
    private static Soundtrack preferredSong(String id, VideoCopyFiles.Entry copy, Format soundtrack) {
        if (!Settings.PREFER_DOWNLOADED_SONG.get() || copy.videoId().equals(copy.songId())) return null;
        try {
            RawAudioFiles.Entry raw = RawAudioStore.find(copy.songId());
            if (raw == null) return null;
            byte[] bytes = OfflineCopyStore.response(copy.songId());
            if (bytes == null) return null;
            Format audio = StreamSwapLogic.songAudio(copy.songId(), copy.videoId(), raw,
                    PlayerResponse.parseFrom(bytes), soundtrack);
            if (audio == null) return null;
            var source = StreamSwapSources.issueSong(id, copy.songId(), raw);
            return source == null ? null : new Soundtrack(audio, source);
        } catch (java.io.IOException ex) {
            Logger.printDebug(() -> "StreamSwap: unreadable song descriptor, keeping video audio", ex);
            return null;
        }
    }

    /**
     * Answers the video or its song from the same committed adaptive pair. The native response retains its ID
     * and online metadata so that the playlist, lyrics and radio are still owned by the selected queue item.
     * Its adaptive formats are exactly the copy's video-only stream and one soundtrack, each announced by a local
     * token, so the app's own player plays and switches them. Every mode is answered: the Song display plays the
     * audio stream alone, and the app's own switch flips between the two on the same streams. A failure here is a
     * decline: the caller can still try the independently verified raw copy.
     */
    @Nullable
    private static Object swapVideo(Object original, Response adapter, VideoCopyStore.Playable pair, boolean stored,
                                    byte[] liveBytes, PlayerResponse online) throws Exception {
        VideoCopyFiles.Entry copy = pair.copy();
        VideoCopyLogic.Stored formats = pair.formats();
        String videoId = adapter.rvxVideoId();
        boolean alias = !videoId.equals(copy.videoId());
        String mode = AudioFirst.liveMode();

        // The song's online formats may have the same itags but contain entirely different bytes.
        String videoUrl = alias ? null : VideoCopyLogic.fallbackUrl(
                formats.video(), VideoCopyLogic.adaptiveOf(online, copy.video().itag()));
        StreamSwapSources.Source video = StreamSwapSources.issueVideo(videoId, copy, videoUrl);
        if (video == null) return null;

        // Decide once, before ExoPlayer prepares the clip. A pill press only changes the video renderer.
        Soundtrack song = preferredSong(videoId, copy, formats.audio());
        Format soundtrack = song == null ? formats.audio() : song.format();
        StreamSwapSources.Source audio = song == null
                ? StreamSwapSources.issueVideoAudio(videoId, copy, alias ? null : VideoCopyLogic.fallbackUrl(
                        soundtrack, VideoCopyLogic.adaptiveOf(online, copy.audio().itag())))
                : song.source();
        if (audio == null) return null;

        Format localVideo = VideoCopyLogic.local(formats.video(), video.token, copy.video().length(),
                copy.durationMs());
        Format localAudio = VideoCopyLogic.local(soundtrack, audio.token, audio.served.length(), copy.durationMs());
        PlayerResponse replacement = StreamSwapLogic.replacePair(online, localVideo, localAudio,
                alias ? copy.durationMs() : 0);
        PlayerResponse answer = stored ? OfflinePlaybackArtwork.player(replacement, videoId) : replacement;
        Object result = adapter.rvxWithBytes(answer.toByteArray(), true);
        if (result == null || result == original) return null;

        Replacement accepted = new Replacement(original, video, audio);
        replacements.put(result, accepted);
        if (!stored) StreamSwapSources.select(accepted.sources());
        if (CrossfadeTrace.isTransitionObserved()) {
            CrossfadeTrace.event("SOURCE", null, () -> "videoId=" + videoId + " source=FILE"
                    + " kind=video itag=" + copy.video().itag() + " audioItag=" + audio.served.itag()
                    + " mode=" + mode + " sabr=false");
        }
        Logger.printDebug(() -> "StreamSwap: source=FILE v=" + videoId + " kind=video itag=" + copy.video().itag()
                + " length=" + copy.video().length() + " audioItag=" + audio.served.itag()
                + " audioLength=" + audio.served.length() + " audioId=" + audio.copyId);
        // The files go to the app's own player; the display decides whether its video renderer is enabled.
        Logger.printDebug(() -> "StreamSwap: decision=SWAP v=" + videoId + " itag=" + copy.video().itag()
                + "+" + audio.served.itag() + " kind=video copy=" + copy.videoId() + " song=" + copy.songId()
                + " soundtrack=" + (song == null ? "video" : "song")
                + " identity=" + (alias ? "song" : "video") + " mode=" + mode
                + " surface=" + surfaceOf(mode) + " formats=" + replacement.getStreamingData().getFormatsCount()
                + " onlineUrl=" + (video.online != null) + " stored=" + stored
                + " onlineAdaptive=" + online.getStreamingData().getAdaptiveFormatsCount()
                + " onlineSabr=" + online.getStreamingData().hasServerAbrStreamingUrl()
                + " inputAudioGate=" + online.getPlayerConfig().getAudioConfig().getExoAudioGate()
                + " inputForceAudioOnly=" + online.getPlayerConfig().getExoPlayerConfig().getForceAudioOnly()
                + " pairAudioGate=" + answer.getPlayerConfig().getAudioConfig().getExoAudioGate());
        if (!stored && !alias) Utils.runOnBackgroundThread(() -> {
            VideoCopyStore.keepLive(videoId, liveBytes);
            LiveTemplate.rememberFrom(videoId, liveBytes, online);
        });
        return result;
    }

    /** Whether the player shows the video of the file for the mode it holds: the Song display plays it unseen. */
    private static String surfaceOf(@Nullable String mode) {
        return AudioFirstLogic.isVideoMode(mode) ? "on" : "off";
    }

    /**
     * The copy has been verified against this response: keep the response for offline replay when the copy has none
     * yet. Never changes the swap; the store works in the background and a failure here is only logged.
     */
    private static void rememberOnlineResponse(String videoId, byte[] onlineBytes, int itag) {
        try {
            OfflineCopyStore.storeOnline(videoId, onlineBytes, itag);
        } catch (Exception ex) {
            Logger.printException(() -> "StreamSwap: could not hand the online response to the store v=" + videoId,
                    ex);
        }
    }

    static boolean onMainThread() {
        return Looper.myLooper() == Looper.getMainLooper();
    }

    private static Object unchanged(Object original, String videoId, String reason, boolean stored) {
        if (!"?".equals(videoId)) StreamSwapSources.selectOnline(videoId);
        // "?" is the answer of a thread that cannot know the id; a stored response is no online decision.
        if (!stored && !"?".equals(videoId)) lastOnline = new OnlineDecision(videoId, SystemClock.elapsedRealtime());
        if (CrossfadeTrace.isTransitionObserved()) {
            CrossfadeTrace.event("SOURCE", null, () -> "videoId=" + videoId + " source=ONLINE"
                    + " reason=" + reason + " stored=" + stored);
        }

        Logger.printDebug(() -> "StreamSwap: decision=ONLINE v=" + videoId + " reason=" + reason);
        return original;
    }

    /** Keep the stock guard's exact answer except for tokens issued by this process. No storage work. */
    public static boolean blocksLoopback(Uri uri) {
        if (!StreamSwapLogic.isGuardedHost(uri.getHost())) return false;
        try {
            return StreamSwapSources.find(uri) == null;
        } catch (Exception ex) {
            return true;
        }
    }
}
