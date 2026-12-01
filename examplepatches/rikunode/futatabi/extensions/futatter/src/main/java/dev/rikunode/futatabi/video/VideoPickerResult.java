package dev.rikunode.futatabi.video;

import android.app.Activity;
import android.net.Uri;
import android.os.Looper;
import android.widget.Toast;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** Adapt the verified stock FilePicker result, before Dart sees its size/path. */
public final class VideoPickerResult {
    public static final String ERROR = "動画を上限以下に圧縮できませんでした。短い動画を選択してください。";
    public static final class Failure { private Failure() {} }
    private static final Failure FAILURE = new Failure();
    private VideoPickerResult() {}

    /** Do not intercept generic file/backup import or image-only requests. */
    public static boolean attachmentPicker(String type, String[] filters) {
        if ("video/*".equals(type) || "image/*,video/*".equals(type)) return true;
        if (!"*/*".equals(type) || filters == null) return false;
        boolean video = false, image = false;
        for (String mime : filters) {
            if ("video/mp4".equals(mime) || "video/webm".equals(mime)
                    || "video/*".equals(mime)) video = true;
            if (mime != null && mime.startsWith("image/")) image = true;
        }
        return video && image;
    }

    private static void toast(Activity activity, String message) {
        try {
            activity.runOnUiThread(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed())
                    Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
            });
        } catch (RuntimeException ignored) {}
    }

    public static Object prepare(Activity activity, Object result) {
        if (!(result instanceof ArrayList) || ((ArrayList<?>) result).size() != 1) return result;
        Object item = ((ArrayList<?>) result).get(0);
        if (!(item instanceof Map)) return result;
        Map<?, ?> map = (Map<?, ?>) item;
        Object rawName = map.get("name"), rawPath = map.get("path");
        if (!(rawName instanceof String) || !(rawPath instanceof String)) return result;
        String name = ((String) rawName).toLowerCase(Locale.ROOT);
        if (!name.endsWith(".mp4") && !name.endsWith(".webm")) return result;
        File dir = null, output = null;
        boolean success = false;
        try {
            File input = new File((String) rawPath).getCanonicalFile();
            if (activity == null) return FAILURE;
            File root = new File(activity.getCacheDir(), "file_picker").getCanonicalFile();
            if (!input.isFile() || !input.getPath().startsWith(root.getPath() + File.separator))
                throw new IOException("Unexpected picker cache path");
            Object originalSize = map.get("size");
            long size = input.length();
            if (!(originalSize instanceof Number) || ((Number) originalSize).longValue() != size || size <= 0)
                throw new IOException("Invalid picker size");
            if (!VideoBudget.needsCompression(size, 0)) return result;
            if (Looper.myLooper() == Looper.getMainLooper())
                throw new IOException("Compression requires background picker");
            toast(activity, "動画を圧縮しています…");
            dir = new File(root, "futatabi-" + UUID.randomUUID());
            if (!dir.mkdir()) throw new IOException("Cannot create temporary directory");
            output = new File(dir, "futatabi-video.mp4");
            VideoTranscoder.compress(input, output, 0);
            long bytes = output.length();
            if (!VideoBudget.accepts(bytes, 0)) throw new IOException("Invalid output size");
            HashMap<Object,Object> compressed = new HashMap<>();
            compressed.putAll(map);
            compressed.put("path", output.getAbsolutePath());
            compressed.put("name", output.getName());
            compressed.put("size", bytes);
            compressed.put("identifier", Uri.fromFile(output).toString());
            compressed.put("bytes", map.get("bytes") == null ? null : readExact(output, (int) bytes));
            ArrayList<Object> prepared = new ArrayList<>(1);
            prepared.add(compressed);
            success = true;
            return prepared;
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            if (activity != null) toast(activity, ERROR);
            return FAILURE;
        } finally {
            if (!success) {
                if (output != null && output.exists()) output.delete();
                if (dir != null) dir.delete();
            }
        }
    }

    private static byte[] readExact(File file, int size) throws IOException {
        byte[] result = new byte[size];
        try (FileInputStream in = new FileInputStream(file)) {
            int at = 0;
            while (at < size) {
                int count = in.read(result, at, size - at);
                if (count <= 0) throw new IOException("Truncated compressed video");
                at += count;
            }
            if (in.read() != -1) throw new IOException("Compressed video changed");
        }
        return result;
    }
}
