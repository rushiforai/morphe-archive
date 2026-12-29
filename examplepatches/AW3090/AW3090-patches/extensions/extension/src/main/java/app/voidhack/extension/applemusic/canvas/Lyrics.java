package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import app.voidhack.extension.applemusic.library.AppleLyricsSource;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

/** Lời có mốc thời gian của bài đang phát, ưu tiên Apple Music rồi tới LRCLIB, lưu lại để xem offline. */
final class Lyrics {
    static final class Line {
        final long time;
        final String text;
        /** null nếu nguồn chỉ có mốc theo dòng. */
        final List<long[]> words;
        Line(long time, String text) { this(time, text, null); }
        Line(long time, String text, List<long[]> words) { this.time = time; this.text = text; this.words = words; }
    }

    private static final Pattern LINE = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)\\](.*)");
    static volatile List<Line> current = new ArrayList<>();
    private static volatile String wanted = "";

    static void load(Context context, String mediaId, String title, String artist, long durationMs) {
        String key = title + "\n" + artist;
        wanted = key;
        current = new ArrayList<>();
        Context app = context.getApplicationContext();
        if (!CanvasSettings.preferences(app).getBoolean("lyric_line", true)) return;
        new Thread(() -> {
            try {
                File folder = new File(app.getFilesDir(), "voidhack_lyrics");
                folder.mkdirs();
                File saved = new File(folder, Integer.toHexString(key.hashCode()) + "_" + durationMs / 1000 + ".lrc");
                File official = new File(folder, saved.getName().replace(".lrc", ".ttml"));
                List<Line> apple = apple(official, mediaId, title, artist, durationMs);
                if (!apple.isEmpty()) {
                    if (key.equals(wanted)) current = apple;
                    return;
                }
                String lrc;
                if (saved.exists() && (saved.length() > 0
                        || System.currentTimeMillis() - saved.lastModified() < 14L * 86400000)) {
                    try (InputStream in = new FileInputStream(saved)) { lrc = read(in); }
                } else {
                    lrc = fetch(title, artist, durationMs);
                    try (OutputStream out = new FileOutputStream(saved)) { out.write(lrc.getBytes(StandardCharsets.UTF_8)); }
                }
                List<Line> lines = parse(lrc);
                if (key.equals(wanted)) current = lines;
            } catch (Exception e) {
                android.util.Log.w("Canvas", "lyrics failed", e);
            }
        }, "canvas-lyrics").start();
    }

    // Lỗi ở nguồn Apple không được chặn nguồn dự phòng.
    private static List<Line> apple(File saved, String mediaId, String title, String artist, long durationMs) {
        try {
            if (saved.length() > 0) {
                try (InputStream in = new FileInputStream(saved)) { return AppleTtml.parse(read(in)); }
            }
            String ttml = AppleLyricsSource.fetch(mediaId, title, artist, durationMs);
            List<Line> lines = AppleTtml.parse(ttml);
            if (!lines.isEmpty()) {
                try (OutputStream out = new FileOutputStream(saved)) { out.write(ttml.getBytes(StandardCharsets.UTF_8)); }
            }
            return lines;
        } catch (Exception e) {
            android.util.Log.w("Canvas", "Apple lyrics failed", e);
            return new ArrayList<>();
        }
    }

    // Chuỗi rỗng nghĩa là LRCLIB không có lời đồng bộ cho bài này.
    private static String fetch(String title, String artist, long durationMs) throws Exception {
        String url = "https://lrclib.net/api/get?track_name=" + URLEncoder.encode(title, "UTF-8")
            + "&artist_name=" + URLEncoder.encode(artist, "UTF-8")
            + (durationMs > 0 ? "&duration=" + durationMs / 1000 : "");
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", "aw3090-patches-canvas");
        try {
            if (c.getResponseCode() == 404) return "";
            if (c.getResponseCode() != 200) throw new IOException("lyrics HTTP " + c.getResponseCode());
            try (InputStream in = c.getInputStream()) {
                JSONObject result = new JSONObject(read(in));
                return result.isNull("syncedLyrics") ? "" : result.optString("syncedLyrics");
            }
        } finally {
            c.disconnect();
        }
    }

    private static String read(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    private static List<Line> parse(String lrc) {
        List<Line> lines = new ArrayList<>();
        for (String raw : lrc.split("\n")) {
            Matcher m = LINE.matcher(raw.trim());
            if (m.matches()) lines.add(new Line(
                Long.parseLong(m.group(1)) * 60000 + (long) (Double.parseDouble(m.group(2)) * 1000), m.group(3).trim()));
        }
        return lines;
    }
}
