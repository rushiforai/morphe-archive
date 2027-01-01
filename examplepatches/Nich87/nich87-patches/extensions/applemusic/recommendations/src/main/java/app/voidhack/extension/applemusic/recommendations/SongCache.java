package app.voidhack.extension.applemusic.recommendations;

import org.json.JSONException;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;
import java.util.zip.CheckedOutputStream;

import app.voidhack.extension.applemusic.recommendations.AppleMusicSearch.Song;

final class SongCache {
    private static final int MAX_FILES = 96;
    private static final int MAX_BYTES = 64 * 1024;
    private final File directory;
    private final AppleMusicSearch search;

    SongCache(File cacheDir, AppleMusicSearch search) {
        directory = cacheDir == null ? null : new File(cacheDir, "voidhack-songs-v1");
        this.search = search;
    }

    List<Song> find(String artist, String album) throws IOException, JSONException, InterruptedException {
        if (directory == null) return search.find(artist, album);
        File file = entry(AppleMusicSearch.key(artist) + "\n" + AppleMusicSearch.albumKey(album));
        List<Song> songs = read(file, TimeUnit.DAYS.toMillis(7));
        if (songs != null) return songs;
        songs = search.find(artist, album);
        if (!songs.isEmpty()) write(file, songs);
        return songs;
    }

    List<Song> chart(String genre) throws IOException, JSONException, InterruptedException {
        if (directory == null) return search.chart(genre);
        File file = entry("chart:" + AppleMusicSearch.genreId(genre));
        List<Song> songs = read(file, TimeUnit.DAYS.toMillis(1));
        if (songs != null) return songs;
        songs = search.chart(genre);
        if (!songs.isEmpty()) write(file, songs);
        return songs;
    }

    private File entry(String seed) {
        byte[] key = (search.country + "\n" + AppleMusicSearch.CANDIDATE_LIMIT + "\n" + seed)
                .getBytes(StandardCharsets.UTF_8);
        return new File(directory, UUID.nameUUIDFromBytes(key).toString());
    }

    private List<Song> read(File file, long ttl) {
        try {
            long age = System.currentTimeMillis() - file.lastModified();
            if (age < 0 || age >= ttl || file.length() > MAX_BYTES) return null;
            CRC32 crc = new CRC32();
            try (DataInputStream in = new DataInputStream(new CheckedInputStream(
                    new BufferedInputStream(new FileInputStream(file)), crc))) {
                if (!file.getName().equals(in.readUTF())) return null;
                int count = in.readUnsignedByte();
                if (count < 1 || count > AppleMusicSearch.CANDIDATE_LIMIT) return null;
                List<Song> songs = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    String id = in.readUTF();
                    songs.add(new Song(id, in.readUTF(), in.readUTF(), in.readUTF(), in.readUTF(),
                            in.readUTF(), search.songUrl(id)));
                }
                long checksum = crc.getValue();
                return checksum == in.readLong() && in.read() == -1 ? songs : null;
            }
        } catch (IOException | SecurityException ignored) {
            return null;
        }
    }

    // Serialize publication and eviction across feeds. Network requests never hold this lock.
    private static synchronized void write(File file, List<Song> songs) {
        File dir = file.getParentFile();
        try {
            if (!dir.isDirectory() && !dir.mkdirs()) return;
            File temp = File.createTempFile("songs", ".tmp", dir);
            try {
                CRC32 crc = new CRC32();
                try (DataOutputStream out = new DataOutputStream(new CheckedOutputStream(
                        new BufferedOutputStream(new FileOutputStream(temp)), crc))) {
                    out.writeUTF(file.getName());
                    out.writeByte(songs.size());
                    for (Song song : songs) {
                        out.writeUTF(song.id);
                        out.writeUTF(song.title);
                        out.writeUTF(song.artist);
                        out.writeUTF(song.genre);
                        out.writeUTF(song.album);
                        out.writeUTF(song.artwork);
                    }
                    out.writeLong(crc.getValue());
                }
                if (temp.length() > MAX_BYTES || !temp.renameTo(file)) return;
            } finally {
                temp.delete();
            }
            File[] files = dir.listFiles();
            if (files == null || files.length <= MAX_FILES) return;
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
            for (int i = 0; i < files.length - MAX_FILES; i++) files[i].delete();
        } catch (IOException | SecurityException ignored) {
            // Android may reclaim the cache directory at any time.
        }
    }
}
