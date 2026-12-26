package app.nogoogle.gboard.gif;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ImageDecoder;
import android.graphics.Paint;
import android.graphics.RectF;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import app.nogoogle.gboard.KeyboardNote;
import app.nogoogle.gboard.NoGoogleSettings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The user's own stickers and GIFs as a GIF source. Pictures picked in No-Google settings are copied
 * into this app's files, so they need no network and stay when the original goes. A file is named
 * "(time added)_(width)x(height)_(name).(png, gif or webp)"; the time is its id.
 */
public final class MyPictures {
    static final String ID = "mine";
    /** A picture's address, "(id).(type)" after it: only GifBridge ever sees it. */
    static final String BASE = "https://mine.nogoogle.invalid/";
    private static final int STICKER_SIZE = 512; // WhatsApp's; larger still pictures are scaled down to it
    private static final int STICKER_BYTES = 100 << 10; // the most WhatsApp takes for a still sticker
    private static final String WHATSAPP_STICKER = "image/webp.wasticker";
    private static final String SENT = "nogoogle_"; // the names of the WebPs made for sending
    private static final int PAGE = 50;

    private MyPictures() {
    }

    private static File dir() {
        Context c = NoGoogleSettings.context();
        return c == null ? null : new File(c.getFilesDir(), "nogoogle_pictures");
    }

    /** Newest first. */
    public static File[] list() {
        File dir = dir();
        File[] files = dir == null ? null : dir.listFiles();
        if (files == null) return new File[0];
        Arrays.sort(files, Comparator.comparing(File::getName).reversed());
        return files;
    }

    private static File find(String id) {
        for (File f : list()) if (f.getName().startsWith(id + "_")) return f;
        return null;
    }

    public static String title(File picture) {
        String name = picture.getName().split("_", 3)[2];
        return name.substring(0, name.lastIndexOf('.'));
    }

    /**
     * Copies a picked picture in. Moving ones stay as they are; the others become PNGs of at most 512
     * pixels, which every app takes, without the photo's metadata.
     */
    public static void add(Context c, Uri picked) throws IOException {
        byte[] bytes;
        try (InputStream in = c.getContentResolver().openInputStream(picked)) {
            bytes = GifBridge.readAll(in);
        }
        String[] type = {"png"};
        Bitmap first = ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(bytes)), (decoder, info, source) -> {
            String mime = info.getMimeType();
            if (info.isAnimated() && (mime.equals("image/gif") || mime.equals("image/webp"))) {
                type[0] = mime.substring("image/".length());
                return;
            }
            int width = info.getSize().getWidth(), height = info.getSize().getHeight();
            float scale = Math.min(1, STICKER_SIZE / (float) Math.max(width, height));
            decoder.setTargetSize(Math.max(1, Math.round(width * scale)), Math.max(1, Math.round(height * scale)));
            decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
        });
        File dir = dir();
        if (dir == null || !dir.isDirectory() && !dir.mkdirs()) throw new IOException("no folder for pictures");
        long id = System.currentTimeMillis();
        while (find(String.valueOf(id)) != null) id++;
        File written = File.createTempFile("picture", null, c.getCacheDir());
        try (OutputStream out = new FileOutputStream(written)) {
            if (type[0].equals("png")) first.compress(Bitmap.CompressFormat.PNG, 100, out);
            else out.write(bytes);
        }
        String name = id + "_" + first.getWidth() + "x" + first.getHeight() + "_" + name(c, picked) + "." + type[0];
        if (!written.renameTo(new File(dir, name))) throw new IOException("cannot keep the picture");
    }

    private static String name(Context c, Uri picked) {
        String name = null;
        try (Cursor cursor = c.getContentResolver().query(picked, new String[]{OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) name = cursor.getString(0);
        }
        if (name == null) return "";
        name = name.replaceFirst("\\.\\w{1,5}$", "").replaceAll("[/\\p{Cntrl}]", " ").trim();
        return name.substring(0, Math.min(50, name.length()));
    }

    /** Tenor's "featured" lists all of them, "search" those with the words in their name. */
    static GifBridge.Result answer(String endpoint, Uri tenor) throws Exception {
        JSONArray results = new JSONArray();
        String next = "";
        if (endpoint.equals("posts")) {
            String ids = tenor.getQueryParameter("ids");
            for (String id : ids == null ? new String[0] : ids.split(",")) {
                File f = find(id);
                if (f != null) results.put(result(f));
            }
        } else if (endpoint.equals("search") || endpoint.equals("featured")) {
            String q = endpoint.equals("search") ? tenor.getQueryParameter("q") : null;
            String words = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
            int from = WikimediaGifs.parse(tenor.getQueryParameter("pos"), 0);
            int seen = 0;
            for (File f : list()) {
                if (!title(f).toLowerCase(Locale.ROOT).contains(words) || seen++ < from) continue;
                if (results.length() == PAGE) {
                    next = String.valueOf(from + PAGE);
                    break;
                }
                results.put(result(f));
            }
        }
        return GifBridge.Result.ok(new JSONObject().put("results", results).put("next", next).toString());
    }

    /**
     * Gboard takes "png_transparent" for a still sticker, "gif_transparent" for a moving one and
     * "tinygif" for a GIF, and sends the file with the type its name ends in.
     */
    private static JSONObject result(File f) throws Exception {
        String[] parts = f.getName().split("_", 3);
        String[] size = parts[1].split("x");
        String type = f.getName().substring(f.getName().lastIndexOf('.') + 1);
        JSONArray flags = new JSONArray();
        if (!type.equals("gif")) flags.put("sticker");
        if (type.equals("png")) flags.put("static");
        JSONObject picture = new JSONObject()
                .put("url", GifBridge.proxied(BASE + parts[0] + "." + type))
                .put("dims", new JSONArray().put(Integer.parseInt(size[0])).put(Integer.parseInt(size[1])));
        return new JSONObject().put("id", ID + "~" + parts[0]).put("title", title(f))
                .put("content_description", title(f)).put("url", "").put("flags", flags)
                .put("media_formats", new JSONObject().put("tinygif", picture).put("gif_transparent", picture)
                        .put("png_transparent", picture));
    }

    /** The field the keyboard is open for names this type among the pictures it takes. */
    private static boolean fieldTakes(String type) {
        EditorInfo field = KeyboardNote.field();
        return field != null && field.contentMimeTypes != null && Arrays.asList(field.contentMimeTypes).contains(type);
    }

    /**
     * Patched in where Gboard has the files of the picture to send, by type: it sends the first one the field
     * takes. WhatsApp takes a sticker only as a WebP and Telegram sends a PNG as a photo, so both get a WebP here.
     * Recents keep the picture itself. Gboard has its own converter for WhatsApp, but only for square pictures.
     */
    public static void toSend(Map<String, Uri> files) {
        String type = fieldTakes(WHATSAPP_STICKER) ? WHATSAPP_STICKER : "image/webp";
        Uri still = files.get("image/png"), picture = still != null ? still : files.get("image/webp");
        Context c = NoGoogleSettings.context();
        if (c == null || picture == null || files.containsKey(type) || !fieldTakes(type)) return;
        File dir = new File(c.getFilesDir(), "share_content/sticker"), file = new File(dir, picture.getLastPathSegment());
        if (!file.isFile()) return; // not a sticker
        try {
            byte[] webp = still != null ? sticker(BitmapFactory.decodeFile(file.getPath())) : moving(file);
            if (webp == null) return;
            File[] sent = dir.listFiles((d, name) -> name.startsWith(SENT));
            for (File f : sent == null ? new File[0] : sent) {
                //noinspection ResultOfMethodCallIgnored
                if (f.lastModified() < System.currentTimeMillis() - 60 * 60 * 1000) f.delete();
            }
            File sticker = File.createTempFile(SENT, type.equals(WHATSAPP_STICKER) ? ".wasticker_webp" : ".webp", dir);
            try (OutputStream out = new FileOutputStream(sticker)) {
                out.write(webp);
            }
            Map<String, Uri> others = new LinkedHashMap<>(files);
            files.clear();
            files.put(type, Uri.parse(picture.toString().replace(file.getName(), sticker.getName())));
            files.putAll(others);
        } catch (IOException | RuntimeException e) {
            Log.w("NoGoogleGif", "sent as it is", e);
        }
    }

    /** A moving WebP as it is, if it has the size WhatsApp takes. */
    private static byte[] moving(File picture) throws IOException {
        BitmapFactory.Options size = new BitmapFactory.Options();
        size.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(picture.getPath(), size);
        if (size.outWidth != STICKER_SIZE || size.outHeight != STICKER_SIZE) return null;
        try (InputStream in = new FileInputStream(picture)) {
            return GifBridge.readAll(in);
        }
    }

    private static byte[] sticker(Bitmap picture) {
        float scale = STICKER_SIZE / (float) Math.max(picture.getWidth(), picture.getHeight());
        float left = (STICKER_SIZE - picture.getWidth() * scale) / 2, top = (STICKER_SIZE - picture.getHeight() * scale) / 2;
        Bitmap sticker = Bitmap.createBitmap(STICKER_SIZE, STICKER_SIZE, Bitmap.Config.ARGB_8888);
        new Canvas(sticker).drawBitmap(picture, null, new RectF(left, top, STICKER_SIZE - left, STICKER_SIZE - top),
                new Paint(Paint.FILTER_BITMAP_FLAG));
        ByteArrayOutputStream webp = new ByteArrayOutputStream();
        for (int quality = 90; quality > 0; quality -= 20) {
            webp.reset();
            sticker.compress(Bitmap.CompressFormat.WEBP_LOSSY, quality, webp);
            if (webp.size() <= STICKER_BYTES) break;
        }
        return webp.toByteArray();
    }

    /** @param file "(id).(type)" */
    static GifBridge.Result read(String file) throws IOException {
        File f = find(file.substring(0, file.indexOf('.')));
        if (f == null) return new GifBridge.Result(404, null);
        try (InputStream in = new FileInputStream(f)) {
            return new GifBridge.Result(200, GifBridge.readAll(in));
        }
    }
}
