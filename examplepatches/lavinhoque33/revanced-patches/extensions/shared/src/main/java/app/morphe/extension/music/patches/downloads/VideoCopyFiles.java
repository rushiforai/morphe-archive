/*
 * Modified by lavin33, 2026-12-04.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Modified by lavinhoque33, 2026-11-26.
 * Written by lavinhoque33, 2026-11-09.
 * Modified by lavinhoque33, 2026-11-09.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The video copies of songs, in a directory of their own beside the raw audio copies: the adaptive pair of the song's
 * music video (a video-only stream of any supported kind, whatever rung the user's cap chose, and the video's
 * selected-quality audio), filed under the music video's id and tied to the song (the downloaded audio copy) it
 * belongs to. A copy is {@code <video>.video}, {@code <video>.audio}, {@code <video>.resp} (the stored player
 * response of the video) and {@code <video>.json}, the commit record, which names the song, the itag, mime, length
 * and checksum of each stream and the length of the response, and is published last. The pairs (video to song) are
 * the commit records, read into memory once by {@link #ensureLoaded}, so that {@link #has} never touches the disk.
 * All other disk access belongs to a worker thread. A record of an earlier format
 * ({@link VideoCopyLogic#COPY_FORMAT}) is no copy.
 * <p>
 * A copy of high rungs is tens of megabytes, so its files are hashed once: the hash that publishing took is
 * remembered beside the copy ({@code <video>.ok}, with the length and modification time of both files), and a later
 * open of unchanged files trusts it instead of reading the files again.
 */
final class VideoCopyFiles {
    /** One stream file of a copy, as its commit records it. */
    record Part(File file, int itag, String mime, long length, long modified, String digest, long fileModified) {}

    /** A committed copy. {@code sourceId} is the playlist or album it was downloaded from, null when unknown. */
    record Entry(Part video, Part audio, File response, String videoId, String songId, @Nullable String sourceId,
                 long durationMs) {}

    /** What the directory holds: committed copies and the bytes of their videos. */
    record Stats(int count, long bytes) {}

    /** A committed copy with the file state that was hashed: another length or mtime is hashed again. */
    private record Candidate(Entry entry, long videoFileLength, long videoFileModified, long audioFileLength,
                             long audioFileModified) {}

    /** A whole response of the saving request is tens of kilobytes; the limit only keeps a wrong file out. */
    static final int MAX_RESPONSE_BYTES = 256 * 1024;

    private static final String VIDEO = ".video";
    private static final String AUDIO = ".audio";
    private static final String RESPONSE = ".resp";
    private static final String LIVE = ".live";
    private static final String COMMIT = ".json";
    private static final String PENDING = ".part";
    private static final long MAX_COMMIT_BYTES = 8192;
    private static final String VERIFIED = ".ok";
    private static final long MAX_VERIFIED_BYTES = 1024;

    private final File directory;
    private final Map<String, Candidate> verified = new HashMap<>();
    /** The committed copies: video id to the id of the song it belongs to. */
    private final Map<String, String> songOf = new ConcurrentHashMap<>();
    private volatile boolean loaded;

    VideoCopyFiles(File directory) {
        this.directory = directory;
    }

    /** Reads the committed pairs off the disk once; later calls do nothing. */
    synchronized void ensureLoaded() {
        if (loaded) return;

        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (!file.getName().endsWith(COMMIT)) continue;

                String id = idOf(file.getName());
                try {
                    Entry entry = committed(id);
                    if (entry != null) songOf.put(id, entry.songId());
                } catch (Exception ignored) {
                    // A malformed commit is not a copy; the orphan cleanup removes its files.
                }
            }
        }
        loaded = true;
    }

    boolean loaded() {
        return loaded;
    }

    /** Whether the video has a committed copy. False until loaded. No disk access. */
    boolean has(String videoId) {
        return songOf.containsKey(videoId);
    }

    /** The raw copy backing this committed video, or null. No disk access. */
    @Nullable
    String songOf(String videoId) {
        return songOf.get(videoId);
    }

    /** The committed pairs, video id to song id. No disk access. */
    Map<String, String> pairs() {
        return new HashMap<>(songOf);
    }

    /** The id of the video copy that belongs to the song, or null. No disk access. */
    @Nullable
    String videoOf(String songId) {
        for (Map.Entry<String, String> pair : songOf.entrySet()) {
            if (pair.getValue().equals(songId)) return pair.getKey();
        }
        return null;
    }

    /**
     * Resolves the pair for artwork only. Cold lookup reads at most this video's commit; reverse lookup is
     * in-memory only and declines ambiguous matches. Never loads the whole video-copy store.
     */
    @Nullable
    String artworkPartner(String id, @Nullable String aliasSong) {
        if (!RawAudioFiles.validId(id)) return null;

        boolean ready = loaded;
        String song = songOf.get(id);
        if (!ready && song == null) song = committedSong(id);
        if (aliasSong != null) return song == null || aliasSong.equals(song) ? aliasSong : null;
        if (song != null || !ready) return song;

        String video = null;
        for (Map.Entry<String, String> pair : songOf.entrySet()) {
            if (!id.equals(pair.getValue())) continue;
            if (video != null) return null;
            video = pair.getKey();
        }
        return video;
    }

    @Nullable
    private String committedSong(String videoId) {
        try {
            Entry entry = committed(videoId);
            return entry == null ? null : entry.songId();
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Publishes the copy, replacing what was stored. The temporary files are private to the download and are moved.
     *
     * @return Whether the copy was published; false when the arguments cannot describe a playable copy.
     */
    boolean retain(String videoId, String songId, @Nullable String sourceId, File videoTemporary,
                   File audioTemporary, VideoCopyLogic.Download download) throws Exception {
        VideoCopyLogic.Stream video = download.video();
        VideoCopyLogic.Stream audio = download.audio();
        byte[] response = download.response();
        if (!RawAudioFiles.validId(videoId) || !RawAudioFiles.validId(songId)
                || !VideoCopyLogic.supportedVideo(video.itag(), video.mime())
                || !StreamSwapLogic.supportedAudio(audio.itag(), audio.mime())
                || video.length() <= 0 || videoTemporary.length() != video.length()
                || audio.length() <= 0 || audioTemporary.length() != audio.length()
                || response.length == 0 || response.length > MAX_RESPONSE_BYTES) return false;

        // Hash the private files before taking the monitor playback needs.
        JSONObject commit = new JSONObject()
                .put("video", streamJson(video, digest(videoTemporary)))
                .put("audio", streamJson(audio, digest(audioTemporary)))
                .put("format", VideoCopyLogic.COPY_FORMAT)
                .put("durationMs", download.durationMs()).put("songId", songId)
                .put("responseBytes", response.length);
        if (sourceId != null) commit.put("sourceId", sourceId);
        synchronized (this) {
            String owner = videoId.equals(songId) ? existingOwner(videoId) : null;
            if (owner != null) commit.put("songId", owner);

            if (existingOwner(videoId) != null) {
                String previous = existingOwner(videoId);
                try {
                    MediaReplacement.publish(() -> publish(videoId, videoTemporary, audioTemporary, response, commit),
                            file(videoId, VIDEO), file(videoId, AUDIO), file(videoId, RESPONSE), file(videoId, COMMIT));
                } catch (Exception failure) {
                    songOf.put(videoId, previous);
                    throw failure;
                }
            } else {
                publish(videoId, videoTemporary, audioTemporary, response, commit);
            }
            songOf.put(videoId, owner == null ? songId : owner);
            rememberVerified(videoId);
        }
        return true;
    }

    @Nullable
    private String existingOwner(String videoId) {
        String owner = songOf.get(videoId);
        if (owner != null) return owner;

        try {
            JSONObject commit = readCommit(videoId);
            owner = commit == null ? null : commit.optString("songId", null);
            return owner != null && RawAudioFiles.validId(owner) ? owner : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static JSONObject streamJson(VideoCopyLogic.Stream stream, String digest) throws Exception {
        return new JSONObject().put("itag", stream.itag()).put("mime", stream.mime()).put("length", stream.length())
                .put("lmt", stream.modified()).put("sha256", digest);
    }

    private void publish(String videoId, File videoTemporary, File audioTemporary, byte[] response,
                         JSONObject commit) throws Exception {
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("No video copy directory");

        verified.remove(videoId);
        songOf.remove(videoId);
        File video = file(videoId, VIDEO);
        File audio = file(videoId, AUDIO);
        File responseFile = file(videoId, RESPONSE);
        File commitFile = file(videoId, COMMIT);
        File pendingResponse = file(videoId, RESPONSE + PENDING);
        File pendingCommit = file(videoId, COMMIT + PENDING);
        // Invalidate a previous commit before replacing any bytes, even if the new write later fails.
        Files.deleteIfExists(commitFile.toPath());
        try {
            Files.write(pendingResponse.toPath(), response);
            Files.write(pendingCommit.toPath(), commit.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(videoTemporary.toPath(), video.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Files.move(audioTemporary.toPath(), audio.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Files.move(pendingResponse.toPath(), responseFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Files.move(pendingCommit.toPath(), commitFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ex) {
            Files.deleteIfExists(video.toPath());
            Files.deleteIfExists(audio.toPath());
            Files.deleteIfExists(responseFile.toPath());
            throw ex;
        } finally {
            Files.deleteIfExists(pendingResponse.toPath());
            Files.deleteIfExists(pendingCommit.toPath());
        }
    }

    /**
     * The committed copy that may be played, or null. The SHA-256 is computed outside the monitor (it reads the
     * whole file) and re-checked under it; files that were hashed before with the same path, length and mtime, in
     * this run or recorded beside the copy by an earlier one, are not hashed again.
     */
    @Nullable
    Entry find(String videoId) {
        try {
            Candidate candidate;
            synchronized (this) {
                candidate = candidate(videoId);
                if (candidate == null) return null;
                if (candidate.equals(verified.get(videoId))) return candidate.entry();
            }

            Entry hashed = candidate.entry();
            boolean recorded = recordedVerified(videoId, candidate);
            String videoActual = recorded ? hashed.video().digest() : digest(hashed.video().file());
            String audioActual = recorded ? hashed.audio().digest() : digest(hashed.audio().file());
            synchronized (this) {
                // A concurrent retain, delete or replacement while hashing makes this result stale.
                if (!candidate.equals(candidate(videoId)) || !hashed.video().digest().equals(videoActual)
                        || !hashed.audio().digest().equals(audioActual)) return null;

                verified.put(videoId, candidate);
                if (!recorded) recordVerified(videoId, candidate);
                return candidate.entry();
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    /** The files of the commit just published were hashed by {@link #retain}: they are verified as published. */
    private void rememberVerified(String videoId) {
        try {
            Candidate candidate = candidate(videoId);
            if (candidate == null) return;

            verified.put(videoId, candidate);
            recordVerified(videoId, candidate);
        } catch (Exception ignored) {
            // Only an optimisation: the next open hashes the files.
        }
    }

    /** Whether an earlier hash of exactly these files, with the digests the commit names, was recorded. */
    private boolean recordedVerified(String videoId, Candidate candidate) {
        try {
            File record = file(videoId, VERIFIED);
            if (!record.isFile() || record.length() > MAX_VERIFIED_BYTES) return false;

            JSONObject json = new JSONObject(new String(Files.readAllBytes(record.toPath()), StandardCharsets.UTF_8));
            Entry entry = candidate.entry();
            return recordedPart(json.getJSONObject("video"), candidate.videoFileLength(),
                    candidate.videoFileModified(), entry.video().digest())
                    && recordedPart(json.getJSONObject("audio"), candidate.audioFileLength(),
                    candidate.audioFileModified(), entry.audio().digest());
        } catch (Exception ignored) {
            return false;
        }
    }

    private static boolean recordedPart(JSONObject part, long length, long modified, String digest) {
        return part.optLong("length", -1) == length && part.optLong("modified", -1) == modified
                && digest.equals(part.optString("sha256"));
    }

    /** Records that the files of the candidate were hashed and matched the commit; a failure only costs a re-hash. */
    private void recordVerified(String videoId, Candidate candidate) {
        File pending = file(videoId, VERIFIED + PENDING);
        try {
            Entry entry = candidate.entry();
            JSONObject json = new JSONObject()
                    .put("video", verifiedPart(candidate.videoFileLength(), candidate.videoFileModified(),
                            entry.video().digest()))
                    .put("audio", verifiedPart(candidate.audioFileLength(), candidate.audioFileModified(),
                            entry.audio().digest()));
            Files.write(pending.toPath(), json.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(pending.toPath(), file(videoId, VERIFIED).toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ignored) {
            // Only an optimisation.
        } finally {
            pending.delete();
        }
    }

    private static JSONObject verifiedPart(long length, long modified, String digest) throws Exception {
        return new JSONObject().put("length", length).put("modified", modified).put("sha256", digest);
    }

    /** The stored response of a committed copy, or null. */
    @Nullable
    byte[] response(String videoId) {
        try {
            Entry entry = committed(videoId);
            return entry == null ? null : Files.readAllBytes(entry.response().toPath());
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * The response the app itself got online for the video, without its streaming data and ad placements, or null
     * when none was kept ({@link #keepLive}). Only for a committed copy.
     */
    @Nullable
    byte[] live(String videoId) {
        try {
            if (committed(videoId) == null) return null;

            File live = file(videoId, LIVE);
            return live.isFile() && live.length() <= MAX_RESPONSE_BYTES ? Files.readAllBytes(live.toPath()) : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Keeps the response the app got online for the video of a committed copy, replacing what was kept. Written
     * beside the copy and never part of its commit: a copy works without it, and the replay lays it over the stored
     * response when it answers offline.
     *
     * @return Whether the response was kept.
     */
    synchronized boolean keepLive(String videoId, byte[] live) throws Exception {
        if (live.length == 0 || live.length > MAX_RESPONSE_BYTES || committed(videoId) == null) return false;

        File target = file(videoId, LIVE);
        File pending = file(videoId, LIVE + PENDING);
        try {
            Files.write(pending.toPath(), live);
            Files.move(pending.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(pending.toPath());
        }
        return true;
    }

    private Candidate candidate(String videoId) throws Exception {
        Entry entry = committed(videoId);
        if (entry == null) return null;

        return new Candidate(entry, entry.video().length(), entry.video().fileModified(),
                entry.audio().length(), entry.audio().fileModified());
    }

    /** The commit's claim, checked structurally: files of the recorded lengths exist. Never hashes. */
    @Nullable
    private Entry committed(String videoId) throws Exception {
        if (!RawAudioFiles.validId(videoId)) return null;

        JSONObject commit = readCommit(videoId);
        if (commit == null) return null;

        String songId = commit.getString("songId");
        long responseBytes = commit.getLong("responseBytes");
        Part video = part(videoId, VIDEO, commit.getJSONObject("video"));
        Part audio = part(videoId, AUDIO, commit.getJSONObject("audio"));
        File response = file(videoId, RESPONSE);
        if (!VideoCopyLogic.supportedVideo(video.itag(), video.mime())
                || !StreamSwapLogic.supportedAudio(audio.itag(), audio.mime())
                || video.length() <= 0 || !video.file().isFile() || video.file().length() != video.length()
                || audio.length() <= 0 || !audio.file().isFile() || audio.file().length() != audio.length()
                || !RawAudioFiles.validId(songId) || responseBytes <= 0 || response.length() != responseBytes) {
            return null;
        }

        return new Entry(video, audio, response, videoId, songId, commit.optString("sourceId", null),
                commit.optLong("durationMs"));
    }

    @Nullable
    private JSONObject readCommit(String videoId) throws Exception {
        File commitFile = file(videoId, COMMIT);
        if (!commitFile.isFile() || commitFile.length() > MAX_COMMIT_BYTES) return null;

        JSONObject commit = new JSONObject(new String(Files.readAllBytes(commitFile.toPath()),
                StandardCharsets.UTF_8));
        return VideoCopyLogic.currentFormat(commit.optInt("format")) ? commit : null;
    }

    private Part part(String videoId, String suffix, JSONObject json) throws Exception {
        File file = file(videoId, suffix);
        return new Part(file, json.getInt("itag"), json.getString("mime"), json.getLong("length"),
                json.optLong("lmt"), json.getString("sha256"), file.lastModified());
    }

    /** The committed copies and the bytes of their two streams. */
    Stats stats() {
        int count = 0;
        long bytes = 0;
        File[] files = directory.listFiles();
        if (files == null) return new Stats(0, 0);

        for (File file : files) {
            if (!file.getName().endsWith(COMMIT)) continue;

            try {
                Entry entry = committed(idOf(file.getName()));
                if (entry == null) continue;

                count++;
                bytes += entry.video().length() + entry.audio().length();
            } catch (Exception ignored) {
                // A malformed commit is not a copy.
            }
        }
        return new Stats(count, bytes);
    }

    synchronized void delete(String videoId) {
        if (!RawAudioFiles.validId(videoId)) return;

        verified.remove(videoId);
        songOf.remove(videoId);
        File[] files = directory.listFiles((parent, name) -> name.startsWith(videoId + "."));
        if (files != null) for (File file : files) file.delete();
    }

    /** Removes every file of the directory, copies and leftovers alike. @return How many copies were committed. */
    synchronized int clear() {
        int count = stats().count();
        verified.clear();
        songOf.clear();
        File[] files = directory.listFiles();
        if (files != null) for (File file : files) file.delete();
        return count;
    }

    /**
     * Removes the copies of songs that are not in {@code songIds}, uncommitted and broken entries, and leftovers of
     * interrupted writes. Files modified after {@code notAfterMillis} are kept: they were published after the song
     * ids were read.
     *
     * @return The ids of the video copies that were removed.
     */
    synchronized Set<String> retainOnly(Set<String> songIds, long notAfterMillis) {
        Set<String> removed = new HashSet<>();
        File[] files = directory.listFiles();
        if (files == null) return removed;

        Set<String> keep = new HashSet<>();
        for (File file : files) {
            if (!file.getName().endsWith(COMMIT)) continue;

            String id = idOf(file.getName());
            try {
                Entry entry = committed(id);
                if (entry != null && songIds.contains(entry.songId())) keep.add(id);
            } catch (Exception ignored) {
                // A malformed commit is not kept.
            }
        }
        for (File file : files) {
            String id = idOf(file.getName());
            if ((keep.contains(id) && isCopyFile(file.getName())) || file.lastModified() > notAfterMillis) continue;

            if (!keep.contains(id)) {
                verified.remove(id);
                if (songOf.remove(id) != null) removed.add(id);
            }
            file.delete();
        }
        return removed;
    }

    private File file(String videoId, String suffix) {
        return new File(directory, videoId + suffix);
    }

    private static boolean isCopyFile(String name) {
        return name.endsWith(VIDEO) || name.endsWith(AUDIO) || name.endsWith(RESPONSE) || name.endsWith(LIVE)
                || name.endsWith(COMMIT) || name.endsWith(VERIFIED);
    }

    private static String idOf(String fileName) {
        int dot = fileName.indexOf('.');
        return dot < 0 ? fileName : fileName.substring(0, dot);
    }

    private static String digest(File file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
        StringBuilder hex = new StringBuilder();
        for (byte value : digest.digest()) hex.append(String.format("%02x", value & 0xff));
        return hex.toString();
    }
}
