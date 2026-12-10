package oto.sources;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.UUID;

final class CanvasFiles {
    private static final long MAX_BYTES = 16L * 1024 * 1024;
    private static final int MAX_CLIPS = 4;

    private CanvasFiles() {}

    // Called on the resolver thread so neither downloading nor cache writes block the player UI.
    static String download(Context context, String clip) throws IOException {
        String address = CatalogLinks.canvasVideo(clip);
        if (address.isEmpty() || Thread.currentThread().isInterrupted()) return "";
        File directory = new File(context.getCacheDir(), "oto_canvas");
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Canvas cache unavailable");
        File saved = new File(directory, UUID.nameUUIDFromBytes(address.getBytes(StandardCharsets.UTF_8)) + ".mp4");
        if (!saved.isFile()) save(address, saved);
        saved.setLastModified(System.currentTimeMillis());
        File[] clips = directory.listFiles((dir, name) -> name.endsWith(".mp4"));
        if (clips != null && clips.length > MAX_CLIPS) {
            Arrays.sort(clips, Comparator.comparingLong(File::lastModified).reversed());
            int kept = 1;
            for (File file : clips) {
                if (saved.equals(file)) continue;
                if (kept < MAX_CLIPS) kept++;
                else file.delete();
            }
        }
        return saved.getPath();
    }

    private static void save(String address, File destination) throws IOException {
        File temporary = File.createTempFile("canvas-", ".part", destination.getParentFile());
        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(address).toURL().openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(8000);
            long total = 0;
            try {
                int status = connection.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) throw new IOException("Canvas CDN: HTTP " + status);
                if (connection.getContentLengthLong() > MAX_BYTES) throw new IOException("Canvas too large");
                try (InputStream input = connection.getInputStream(); FileOutputStream output = new FileOutputStream(temporary)) {
                    byte[] buffer = new byte[16 * 1024];
                    for (int length; (length = input.read(buffer)) != -1; ) {
                        if (Thread.currentThread().isInterrupted()) throw new IOException("Canvas canceled");
                        total += length;
                        if (total > MAX_BYTES) throw new IOException("Canvas too large");
                        output.write(buffer, 0, length);
                    }
                }
            } finally {
                connection.disconnect();
            }
            if (total == 0 || !temporary.renameTo(destination)) throw new IOException("Canvas file incomplete");
        } finally {
            temporary.delete();
        }
    }
}
