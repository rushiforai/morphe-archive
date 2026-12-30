package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import android.net.Uri;
import app.voidhack.extension.applemusic.library.CanvasDownloads;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;

/** Video Canvas lưu trong bộ nhớ riêng của app, đặt tên theo bài và nghệ sĩ. */
public final class CanvasCache {
    private static final long RETRY_MISS_MS = 14L * 24 * 60 * 60 * 1000;

    private static File folder(Context c) {
        File folder = new File(c.getFilesDir(), "voidhack_canvas");
        folder.mkdirs();
        return folder;
    }

    private static File file(Context c, String title, String artist, String suffix) {
        try {
            String key = (title.trim() + "\n" + artist.trim()).toLowerCase(Locale.ROOT);
            byte[] hash = MessageDigest.getInstance("SHA-1").digest(key.getBytes(StandardCharsets.UTF_8));
            return new File(folder(c), new java.math.BigInteger(1, hash).toString(16) + suffix);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    static String get(Context c, String title, String artist) {
        File saved = file(c, title, artist, ".mp4");
        if (saved.length() == 0) return null;
        saved.setLastModified(System.currentTimeMillis());
        return Uri.fromFile(saved).toString();
    }

    static void save(Context c, String title, String artist, String url) throws IOException {
        File target = file(c, title, artist, ".mp4");
        if (target.length() > 0) return;
        File part = File.createTempFile("canvas", ".part", folder(c));
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(15000);
        try {
            if (connection.getResponseCode() != 200) throw new IOException("download HTTP " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream(); OutputStream out = new FileOutputStream(part)) {
                byte[] buffer = new byte[16384];
                for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            }
            if (!part.renameTo(target)) throw new IOException("cannot save Canvas");
            trim(c);
        } finally {
            part.delete();
            connection.disconnect();
        }
    }

    /** Tra và lưu một bài cho việc tải hàng loạt. Gọi ngoài main thread. */
    static void fetch(Context c, String token, String title, String artist, long durationMs) throws Exception {
        File miss = file(c, title, artist, ".none");
        if (get(c, title, artist) != null || System.currentTimeMillis() - miss.lastModified() < RETRY_MISS_MS) return;
        String url = SpotifyCanvasClient.find(token, title, artist, durationMs);
        if (url != null) save(c, title, artist, url);
        else try (OutputStream out = new FileOutputStream(miss)) { out.write(1); }
        Thread.sleep(2000); // đi chậm để Spotify không chặn
    }

    private static Set<String> downloadedNames;
    private static long namesAt;

    static int limitMb(Context c) {
        return CanvasSettings.preferences(c).getInt("limit_mb", 500);
    }

    // Tên file của các bài đã tải về. Đọc cả thư viện nên chỉ gọi ngoài main thread.
    private static Set<String> downloaded(Context c, boolean fresh) throws Exception {
        if (fresh || downloadedNames == null || System.currentTimeMillis() - namesAt > 60_000) {
            Set<String> names = new HashSet<>();
            for (String[] song : CanvasDownloads.downloaded()) {
                names.add(file(c, song[0], song[1], ".mp4").getName());
                names.add(file(c, song[0], song[1], ".none").getName());
            }
            downloadedNames = names;
            namesAt = System.currentTimeMillis();
        }
        return downloadedNames;
    }

    private static List<File> files(Context c, Set<String> downloaded, boolean wantDownloaded) {
        List<File> result = new ArrayList<>();
        File[] all = folder(c).listFiles();
        if (all != null) for (File f : all)
            if (!f.getName().endsWith(".part") && downloaded.contains(f.getName()) == wantDownloaded) result.add(f);
        return result;
    }

    private static long total(List<File> files) {
        long total = 0;
        for (File f : files) total += f.length();
        return total;
    }

    /** Dung lượng Canvas của nhạc trực tuyến. */
    static synchronized long onlineSize(Context c) throws Exception {
        return total(files(c, downloaded(c, true), false));
    }

    /** Xoá một nhóm, trả về số byte đã giải phóng. */
    static synchronized long clear(Context c, boolean downloadedSongs) throws Exception {
        long freed = 0;
        for (File f : files(c, downloaded(c, true), downloadedSongs)) {
            long length = f.length();
            if (f.delete()) freed += length;
        }
        return freed;
    }

    /** Vượt giới hạn thì xoá Canvas trực tuyến lâu chưa xem nhất. Không đụng bài đã tải. */
    static synchronized void trim(Context c) {
        // Decimal megabytes, the unit Android's Formatter shows as "In use". The top step is 1 GB.
        long limit = Math.min(limitMb(c), 1000) * 1_000_000L;
        File[] all = folder(c).listFiles();
        if (all == null || total(Arrays.asList(all)) <= limit) return;
        try {
            List<File> online = files(c, downloaded(c, false), false);
            online.sort(Comparator.comparingLong(File::lastModified));
            long used = total(online);
            for (File f : online) {
                if (used <= limit) break;
                long length = f.length();
                // File .none rỗng ghi nhớ bài không có Canvas, giữ lại.
                if (f.getName().endsWith(".mp4") && f.delete()) used -= length;
            }
        } catch (Exception e) {
            // Không biết bài nào đã tải thì không xoá gì.
            android.util.Log.w("Canvas", "trim failed", e);
        }
    }
}
