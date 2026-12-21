/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Modified by lavinhoque33, 2026-11-19.
 * Modified by lavinhoque33, 2026-11-18.
 * Modified by lavinhoque33, 2026-11-17.
 * Written by lavinhoque33, 2026-11-09.
 * Modified by lavinhoque33, 2026-11-10
 */
package app.morphe.extension.music.patches.downloads;

import static app.morphe.extension.shared.utils.StringRef.str;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import app.morphe.extension.music.patches.misc.SongVideoLookup;
import app.morphe.extension.music.patches.misc.requests.MusicBrowseRequest;
import app.morphe.extension.music.patches.spoof.SpoofVideoStreamsPatch;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;
import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.PlayerResponse;
import app.morphe.extension.shared.spoof.ClientType;
import app.morphe.extension.shared.spoof.requests.StreamOrDetailsDataRequest;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Saves the video copies of a downloaded playlist or album: for every song that has a music video, the adaptive pair
 * of that video, a video-only stream up to the chosen {@link VideoDownloadQuality} (360p unless the user raised it)
 * and its own selected-quality audio, which the app's own player flips between. Runs after the audio copies of the
 * list. The playlist queue supplies the video where possible; otherwise the song's official video is looked up
 * separately ({@link VideoPairingLogic}). Video copies are downloaded one at a time. If no client can supply
 * a usable pair with direct URLs, the song keeps its audio copy without failing the playlist.
 * Videos are saved within the playlist download or sync that needs them. A video that already has a copy is kept
 * as it is, whatever the cap now says.
 */
final class VideoCopyDownloader {
    /** What a list ended with: videos already saved, saved now, and tried but failed. */
    record Outcome(int present, int saved, int failed) {
        static final Outcome NONE = new Outcome(0, 0, 0);

        /** The videos the list has now. */
        int videos() {
            return present + saved;
        }
    }

    private enum Saving {
        SAVED,
        UNAVAILABLE,
        FAILED
    }

    /** More pages than any list needs; a queue that never ends is a radio, not the list. */
    private static final int MAX_QUEUE_PAGES = 12;

    private VideoCopyDownloader() {}

    /** The device has no room for this pair; a smaller pair may still fit. */
    private static final class NoRoomException extends IOException {
        NoRoomException(String message) {
            super(message);
        }
    }

    /**
     * Brings the videos of a list to the state its audio copies ask for. Never throws.
     *
     * @param songIds The downloaded (available) tracks of the list, in order.
     */
    static Outcome ensure(String sourceId, String title, List<String> songIds, DownloadQuality quality,
                          VideoDownloadQuality videoQuality, Function<String, String> copyId,
                          DownloadNetwork network, DownloadKeepAlive.Hold hold) {
        try {
            Utils.verifyOffMainThread();
            if (!StreamSwap.supported() || songIds.isEmpty()) return Outcome.NONE;

            VideoPairingLogic.Result pairing = network.transfer(() -> pairing(sourceId, songIds, network::stopped));
            if (pairing.skipReason() != null) {
                Logger.printWarn(() -> "VideoCopy: video pairing skipped: " + pairing.skipReason() + " list="
                        + sourceId);
                return Outcome.NONE;
            }
            logDecisions(sourceId, pairing);
            Set<VideoPairingLogic.Pair> pairs = new java.util.LinkedHashSet<>();
            for (VideoPairingLogic.Pair pair : pairing.pairs()) {
                String id = copyId.apply(pair.songId());
                pairs.add(new VideoPairingLogic.Pair(id, pair.videoId()));
            }
            return download(sourceId, title, pairs, quality, videoQuality, network, hold);
        } catch (Exception ex) {
            if (ex instanceof InterruptedException) Thread.currentThread().interrupt();
            Logger.printWarn(() -> "VideoCopy: video pairing failed, list=" + sourceId, ex);
            return Outcome.NONE;
        }
    }

    /** Use the playlist's existing pairing rules, but transfer only counterparts needed by new members. */
    static void ensureForSync(String sourceId, String title, List<String> songIds, Set<String> additions,
                              Function<String, String> copyId, DownloadQuality quality,
                              VideoDownloadQuality videoQuality, DownloadNetwork network,
                              DownloadKeepAlive.Hold hold) throws Exception {
        VideoPairingLogic.Result pairing = network.transfer(() -> {
            VideoPairingLogic.Result result = pairing(sourceId, songIds, network::stopped);
            if (result.skipReason() != null) throw new IOException(result.skipReason());
            return result;
        });

        Set<VideoPairingLogic.Pair> seen = new HashSet<>();
        List<VideoPairingLogic.Pair> pairs = new ArrayList<>();
        for (VideoPairingLogic.Pair pair : pairing.pairs()) {
            if (!additions.contains(pair.songId())) continue;
            String id = copyId.apply(pair.songId());
            VideoPairingLogic.Pair canonical = new VideoPairingLogic.Pair(id, pair.videoId());
            if (seen.add(canonical)) pairs.add(canonical);
        }
        if (!pairs.isEmpty()
                && download(sourceId, title, pairs, quality, videoQuality, network, hold).failed() > 0) {
            throw new IOException("An added playlist video could not be saved");
        }
    }

    private static VideoPairingLogic.Result pairing(String sourceId, List<String> songIds, BooleanSupplier stopped)
            throws Exception {
        List<VideoPairingLogic.Song> songs = songsOf(songIds);
        VideoPairingLogic.Result queued = VideoPairingLogic.pair(songs,
                queueOf(sourceId, songIds.get(0), songIds.size(), stopped), VideoCopyDownloader::savedVideoRow);
        return VideoPairingLogic.complete(queued, songs, VideoCopyDownloader::officialVideoOf, stopped);
    }

    private static VideoPairingLogic.Lookup officialVideoOf(VideoPairingLogic.Song song) throws Exception {
        SongVideoLookup.Found found = SongVideoLookup.officialVideoOf(song.videoId(), (int) song.durationSeconds());
        return new VideoPairingLogic.Lookup(found.videoId(), found.seconds(), found.how());
    }

    /**
     * The exact saved response can identify a video row (official music video, user video or shoulder video) when the
     * playlist queue omits its type or row. A response without a type, or an audio track's, does not.
     */
    private static boolean savedVideoRow(String id) {
        byte[] response = OfflineCopyStore.response(id);
        if (response == null) return false;

        try {
            var details = PlayerResponse.parseFrom(response).getVideoDetails();
            return id.equals(details.getVideoId()) && VideoPairingLogic.isVideoRowTypeCode(details.getMusicVideoType());
        } catch (IOException ex) {
            return false;
        }
    }

    private static List<VideoPairingLogic.Song> songsOf(List<String> songIds) {
        List<VideoPairingLogic.Song> songs = new ArrayList<>(songIds.size());
        for (String id : songIds) {
            OfflineCopyMetadata metadata = OfflineCopyStore.metadataOf(id);
            songs.add(metadata == null ? new VideoPairingLogic.Song(id, 0, "", "")
                    : new VideoPairingLogic.Song(id, metadata.durationMs() / 1000, metadata.title(),
                    metadata.artist()));
        }
        return songs;
    }

    /** The count of a list and its per-item table: index, song, video, both lengths, and how it was accepted. */
    private static void logDecisions(String sourceId, VideoPairingLogic.Result pairing) {
        for (VideoPairingLogic.Decision decision : pairing.decisions()) {
            Logger.printInfo(() -> "VideoCopy: video pairing: item " + decision.index() + " song="
                    + decision.songId() + " video=" + decision.videoId() + " songSeconds=" + decision.songSeconds()
                    + " videoSeconds=" + decision.videoSeconds() + " by=" + decision.by()
                    + (decision.reason() == null ? "" : " reason=" + decision.reason()));
            if (decision.differs() && !decision.paired()) {
                Logger.printWarn(() -> "VideoCopy: video pairing: item " + decision.index() + " "
                        + decision.videoId() + " not paired (" + decision.reason() + ")");
            }
        }
        Logger.printWarn(() -> "VideoCopy: video pairing: paired " + pairing.pairs().size() + " of "
                + pairing.decisions().size() + " tracks with a video list=" + sourceId);
    }

    /**
     * The items of the list's queue, as many as {@code expected} when the server pages it. The stop signal is asked
     * before every page request.
     */
    private static List<WatchQueueLogic.NextItem> queueOf(String sourceId, String firstSongId, int expected,
                                                          BooleanSupplier stopped) throws Exception {
        return WatchQueueLogic.collect(expected, MAX_QUEUE_PAGES, stopped, (continuation, firstIndex) -> {
            JSONObject request = continuation == null
                    ? new JSONObject().put("videoId", firstSongId).put("playlistId", sourceId)
                    : new JSONObject().put("continuation", continuation);
            return WatchQueueLogic.readNext(MusicBrowseRequest.nextWith(Utils.getContext(), request), firstIndex);
        });
    }

    private static Outcome download(String sourceId, String title, java.util.Collection<VideoPairingLogic.Pair> pairs,
                                    DownloadQuality quality, VideoDownloadQuality videoQuality,
                                    DownloadNetwork network, DownloadKeepAlive.Hold hold)
            throws InterruptedException {
        Set<String> audioCopies = RawAudioStore.copyIds();
        int present = 0;
        int saved = 0;
        int failed = 0;
        int index = 0;
        for (VideoPairingLogic.Pair pair : pairs) {
            int position = index++;
            if (!audioCopies.contains(pair.songId())) continue;

            VideoCopyStore.Playable existing = VideoCopyStore.playable(pair.videoId());
            var job = StreamTransfers.current();
            boolean replace = job != null && job.replaceVideo.contains(pair.songId());
            if (!replace && existing != null && (pair.videoId().equals(pair.songId())
                    || existing.copy().songId().equals(pair.songId()))) {
                present++;
                continue;
            }

            if (network.stopped()) break;

            hold.progress(title, position * 100 / pairs.size(),
                    str("morphe_music_playlist_video_progress", position + 1, pairs.size()));
            try {
                Saving result = network.transfer(() -> {
                    Saving attempt = saveOne(pair, sourceId, title, quality, videoQuality, network::attemptUsable);
                    if (attempt == Saving.FAILED) throw new IOException("Video copy not saved: " + pair.videoId());
                    return attempt;
                });
                if (result == Saving.SAVED) saved++;
            } catch (InterruptedException ex) {
                throw ex;
            } catch (Exception ex) {
                failed++;
            }
        }
        Outcome outcome = new Outcome(present, saved, failed);
        Logger.printWarn(() -> "VideoCopy: list=" + sourceId + " videos present=" + outcome.present() + " saved="
                + outcome.saved() + " failed=" + outcome.failed());
        return outcome;
    }

    /**
     * Saves the best pair of the video's clients that fits: a pair whose download failed leaves its urls out of the
     * search, a pair that no longer fits the free space is left for a smaller one, and the next candidates are the
     * same response's before the next client's unless a later client could offer a better pair.
     */
    private static Saving saveOne(VideoPairingLogic.Pair pair, String sourceId, String title, DownloadQuality quality,
                                  VideoDownloadQuality videoQuality, BooleanSupplier canTransfer) {
        Set<String> refusedUrls = new HashSet<>();
        VideoSearchReport report = new VideoSearchReport();
        DownloadCandidates<VideoCopyLogic.Candidate> candidates = videoCandidates(
                pair.videoId(), quality, videoQuality, refusedUrls, report, canTransfer);
        boolean tried = false;
        while (canTransfer.getAsBoolean()) {
            VideoCopyLogic.Candidate candidate = candidates.next();
            if (candidate == null) break;
            tried = true;
            try {
                if (save(pair, sourceId, title, candidate, videoQuality, refusedUrls)) return Saving.SAVED;
            } catch (NoRoomException ex) {
                if (!PlaylistDownloads.quietTransfer()) Utils.showToastShort(str("morphe_music_transfer_space"));
                Logger.printWarn(() -> "VideoCopy: v=" + pair.videoId() + " video=" + candidate.video().rung()
                        + "p not saved: " + ex.getMessage());
            } catch (Exception ex) {
                Logger.printWarn(() -> "VideoCopy: v=" + pair.videoId() + " client=" + candidate.source()
                        + " failed: " + ex);
            }
        }
        if (!tried && canTransfer.getAsBoolean() && report.definitelyUnavailable()) {
            Logger.printWarn(() -> "VideoCopy: v=" + pair.videoId() + " song=" + pair.songId()
                    + " stays audio-only reason=" + report.reason());
            return Saving.UNAVAILABLE;
        }

        boolean attempted = tried;
        Logger.printWarn(() -> "VideoCopy: v=" + pair.videoId() + " song=" + pair.songId() + " not saved reason="
                + (attempted ? "every offered pair failed" : report.reason()));
        return Saving.FAILED;
    }

    /** The clients are asked one at a time, and no further one once {@code canTransfer} turns false. */
    private static DownloadCandidates<VideoCopyLogic.Candidate> videoCandidates(
            String videoId, DownloadQuality quality, VideoDownloadQuality videoQuality, Set<String> refusedUrls,
            VideoSearchReport report, BooleanSupplier canTransfer) {
        Iterator<ClientType> clients = clients().iterator();
        return VideoCopyLogic.search(new Iterator<>() {
            @Override
            public boolean hasNext() {
                return clients.hasNext();
            }

            @Override
            public List<VideoCopyLogic.Candidate> next() {
                ClientType client = clients.next();
                try {
                    return resolve(videoId, client, quality, videoQuality, report);
                } catch (Exception ex) {
                    Logger.printWarn(() -> "VideoCopy: v=" + videoId + " client=" + client + " failed: " + ex);
                    report.failed(client.name(), ex.toString());
                    return List.of();
                }
            }
        }, quality, videoQuality, () -> Utils.getContext().getFilesDir().getUsableSpace(), refusedUrls,
                () -> !canTransfer.getAsBoolean());
    }

    private static List<ClientType> clients() {
        List<ClientType> order = StreamOrDetailsDataRequest.buildClientOrder(
                SpoofVideoStreamsPatch.getAvailableClients(), Settings.SPOOF_VIDEO_STREAMS_CLIENT_TYPE.get());
        order.removeIf(client -> client.requireSABR);
        return order;
    }

    private static List<VideoCopyLogic.Candidate> resolve(String videoId, ClientType client, DownloadQuality quality,
                                                          VideoDownloadQuality videoQuality, VideoSearchReport report)
            throws Exception {
        StreamOrDetailsDataRequest.StreamData stream = StreamOrDetailsDataRequest
                .fetchRequestForDownload(videoId, List.of(client), client).getStream();
        if (stream == null) {
            String outcome = StreamOrDetailsDataRequest.downloadOutcome(videoId, client);
            Logger.printDebug(() -> "VideoCopy: v=" + videoId + " client=" + client + " no stream: " + outcome);
            report.streamMissing(client.name(), outcome);
            return List.of();
        }

        PlayerResponse response = PlayerResponse.parseFrom(stream.streamingData());
        if (!videoId.equals(response.getVideoDetails().getVideoId())) {
            report.failed(client.name(), "its details do not identify the requested video");
            return List.of();
        }

        List<VideoCopyLogic.Candidate> candidates = VideoCopyLogic.candidates(
                response, quality, videoQuality, VideoDecoderProbe.INSTANCE, client.name());
        if (candidates.isEmpty()) {
            String reason = VideoCopyLogic.emptyReason(response, videoQuality);
            Logger.printDebug(() -> "VideoCopy: v=" + videoId + " client=" + client + " offers no pair: " + reason);
            report.declined(client.name(), reason);
        } else {
            report.offered(client.name());
        }
        return candidates;
    }

    private static boolean save(VideoPairingLogic.Pair pair, String sourceId, String title,
                                VideoCopyLogic.Candidate candidate, VideoDownloadQuality videoQuality,
                                Set<String> refusedUrls) throws Exception {
        String videoId = pair.videoId();
        PlayerResponse response = candidate.response();
        VideoCopyLogic.Selection selection = candidate.selection();

        long length = candidate.bytes();
        long free = Utils.getContext().getFilesDir().getUsableSpace();
        if (!VideoCopyLogic.hasRoomFor(free, length)) {
            throw new NoRoomException("only " + free + " bytes free, " + length + " + "
                    + VideoCopyLogic.MIN_FREE_BYTES_AFTER + " are needed");
        }

        Logger.printInfo(() -> "VideoCopy: " + VideoCopyLogic.describeChoice(candidate, videoQuality) + " v=" + videoId
                + " client=" + candidate.source());
        File videoTemporary = File.createTempFile("rvx-video-", ".part", Utils.getContext().getCacheDir());
        File audioTemporary = File.createTempFile("rvx-videoaudio-", ".part", Utils.getContext().getCacheDir());
        try {
            long start = System.currentTimeMillis();
            // The notification key is the song's: its progress joins the song's own.
            download(pair.songId(), title, selection.video(), videoTemporary, refusedUrls);
            download(pair.songId(), title, selection.audio(), audioTemporary, refusedUrls);
            long durationMs = durationOf(selection.video(), response);
            byte[] stored = OfflineResponseTrim.fromVideoDownload(response, selection);
            boolean kept = PlaylistDownloads.publishMedia(() -> VideoCopyStore.retain(videoId, pair.songId(), sourceId,
                    videoTemporary, audioTemporary, new VideoCopyLogic.Download(VideoCopyLogic.Stream.of(
                            selection.video()), VideoCopyLogic.Stream.of(selection.audio()), durationMs, stored)));
            Logger.printWarn(() -> "VideoCopy: v=" + videoId + " song=" + pair.songId() + " client="
                    + candidate.source()
                    + " video=" + selection.video().getItag() + ":" + selection.video().getContentLength()
                    + " audio=" + selection.audio().getItag() + ":" + selection.audio().getContentLength()
                    + " served-type=" + (response.getVideoDetails().hasMusicVideoType()
                    ? response.getVideoDetails().getMusicVideoType() : "none")
                    + " stored=" + stored.length + "B " + OfflineResponseTrim.gateFacts(stored)
                    + " ms=" + (System.currentTimeMillis() - start)
                    + " kept=" + kept);
            return kept;
        } finally {
            videoTemporary.delete();
            audioTemporary.delete();
        }
    }

    /** Downloads one stream; a stream whose download failed is left out of the rest of this video's search. */
    private static void download(String songId, String title, Format format, File temporary,
                                 Set<String> refusedUrls) throws Exception {
        try {
            LocalDownloadManager.downloadWithResume(songId, title, format.getUrl(),
                    new NativeAudioStore.Destination(null, temporary, format.getMimeType()),
                    format.getContentLength());
        } catch (Exception ex) {
            refusedUrls.add(format.getUrl());
            throw ex;
        }
    }

    private static long durationOf(Format format, PlayerResponse response) {
        return format.getApproxDurationMs() > 0
                ? format.getApproxDurationMs() : response.getVideoDetails().getLengthSeconds() * 1000L;
    }
}
