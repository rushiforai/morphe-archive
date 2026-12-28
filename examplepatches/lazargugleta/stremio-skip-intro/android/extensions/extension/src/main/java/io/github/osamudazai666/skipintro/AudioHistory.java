package io.github.osamudazai666.skipintro;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Small, disposable app-cache records. No URLs, titles, raw samples or plain catalog IDs. */
final class AudioHistory {
    private static final long MAX_AGE = 30L * 86400000;
    private final File directory;
    private final String season, episode;

    private AudioHistory(File cache, String id, int number) {
        directory = new File(cache, "skip-intro-fingerprints-v1");
        season = hash(id);
        episode = hash(id + ":" + number);
    }

    static AudioHistory forVideo(File cache, VideoId video) {
        if (cache == null || video.episode <= 0 || video.season == 0
            || (video.season < 0 && (video.imdb != null || video.tmdb > 0))) return null;
        String id;
        if (video.imdb != null) id = "imdb:" + video.imdb;
        else if (video.tmdb > 0) id = "tmdb:" + video.tmdb;
        else if (video.kitsu > 0) id = "kitsu:" + video.kitsu;
        else if (video.mal > 0) id = "mal:" + video.mal;
        else if (video.anilist > 0) id = "anilist:" + video.anilist;
        else return null;
        return new AudioHistory(cache, id + ":" + video.season, video.episode);
    }

    private static String hash(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder key = new StringBuilder();
            for (int i = 0; i < 16; i++) key.append(Integer.toHexString(256 + (bytes[i] & 255)), 1, 3);
            return key.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    AudioMatch remember(boolean opening, byte[] current) throws IOException, InterruptedException {
        if (current.length < 480 || current.length > 5400) return null;
        if (!directory.isDirectory() && !directory.mkdir()) return null;
        String prefix = season + (opening ? "-i-" : "-e-");
        File dest = new File(directory, prefix + episode);
        File[] entries = directory.listFiles();
        if (entries == null) return null;
        Arrays.sort(entries, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        long now = System.currentTimeMillis();
        int kept = 0, compared = 0;
        AudioMatch best = null, confirmed = null;
        List<AudioMatch> matches = new ArrayList<>();
        for (File f : entries) {
            if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
            if (f.equals(dest)) continue;
            long age = now - f.lastModified(), size = f.length() - 4;
            if (age < 0 || age > MAX_AGE || size < 480 || size > 5400 || size % 3 != 0 || kept >= 31) {
                f.delete();
                continue;
            }
            kept++;
            if (compared >= 3 || !f.getName().startsWith(prefix)) continue;
            try (DataInputStream in = new DataInputStream(new FileInputStream(f))) {
                if (in.readInt() != size) continue;
                byte[] previous = new byte[(int) size];
                in.readFully(previous);
                compared++;
                AudioMatch match = AudioMatch.compare(current, previous);
                if (match == null) continue;
                for (AudioMatch other : matches) {
                    if (confirmed == null) confirmed = match.confirm(other);
                }
                matches.add(match);
                if (best == null || match.score > best.score) best = match;
            } catch (IOException ignored) {
                // Android may evict cache files at any time.
            }
        }
        if (Thread.currentThread().isInterrupted()) throw new InterruptedException();
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(dest))) {
            out.writeInt(current.length);
            out.write(current);
        }
        return confirmed != null ? confirmed : best;
    }
}
