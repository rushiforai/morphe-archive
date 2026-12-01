package app.fontism.extension.orca;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The large icon of a push from a bot's home workspace is that bot's picture, drawn as the app
 * draws it. Pushes name the workspace only; the rebuilt bundle writes homes.json beside the
 * uploads it keeps ("<safe id>-<upload version>.png" under the app cache): "homes" maps a
 * workspace to its bot, "faces" each bot's current picture as layers (tile color, rim, mascot,
 * outfit cell, by bundled resource name), an upload, or its emoji or initial. A changed picture
 * is a changed face, so the next notification draws the new one.
 * Anything missing returns null, and the notification keeps Expo's own icon.
 */
public final class OrcaNotificationAvatars {
    private static final String TAG = "MorpheOrca";
    private static final String FOLDER = "morphe-bot-avatars";
    private static final String HOMES = "homes.json";
    private static final int SIZE = 192;
    // The app's text tile on its light theme.
    private static final int TEXT_TILE = 0xFFE9E9EC;
    private static final int TEXT_COLOR = 0xFF5B5B66;

    private static long homesStamp = -1;
    private static JSONObject root;
    // Drawn faces by their recipe: a replaced picture has a new key, the old entry ages out.
    private static final Map<String, Bitmap> DRAWN = new LinkedHashMap<String, Bitmap>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Bitmap> eldest) {
            return size() > 16;
        }
    };

    private OrcaNotificationAvatars() {
    }

    /**
     * {@code content} is Expo's notification content. A remote push keeps its FCM data in a
     * Map field; getBody() only parses a "body" JSON string, which Orca's pushes do not send.
     * Scheduled notifications carry their data in {@code body}.
     */
    public static Bitmap largeIcon(Context context, Object content, JSONObject body) {
        try {
            if (context == null) return null;
            String workspace = body == null ? null : workspace(body);
            if (workspace == null) workspace = remoteWorkspace(content);
            if (workspace == null) return null;
            File folder = new File(context.getCacheDir(), FOLDER);
            JSONObject state = state(new File(folder, HOMES));
            JSONObject homes = state == null ? null : state.optJSONObject("homes");
            String bot = homes == null ? null : homes.optString(workspace, null);
            if (bot == null || bot.isEmpty()) return null;
            JSONObject faces = state.optJSONObject("faces");
            JSONObject face = faces == null ? null : faces.optJSONObject(bot);
            String kind = face == null ? "upload" : face.optString("kind");
            if ("mascot".equals(kind)) return cached(face.toString(), () -> mascot(context, face));
            if ("upload".equals(kind)) {
                File picture = picture(folder, safe(bot) + "-");
                if (picture != null) {
                    final File kept = picture;
                    return cached(kept.getName(), () -> round(kept));
                }
            }
            String text = face == null ? "" : face.optString("text", "");
            return text.isEmpty() ? null : cached("text:" + text, () -> text(text));
        } catch (Throwable error) {
            Log.w(TAG, "Bot picture failed", error);
            return null;
        }
    }

    private interface Draw {
        Bitmap draw() throws Exception;
    }

    private static Bitmap cached(String key, Draw draw) throws Exception {
        synchronized (DRAWN) {
            Bitmap hit = DRAWN.get(key);
            if (hit != null && !hit.isRecycled()) return hit;
        }
        Bitmap drawn = draw.draw();
        if (drawn != null) {
            synchronized (DRAWN) {
                DRAWN.put(key, drawn);
            }
        }
        return drawn;
    }

    /** FCM data is flat; a payload that nests Orca's fields under "orca" is read too. */
    private static String workspace(JSONObject body) {
        String id = body.optString("worktreeId", "");
        if (id.isEmpty()) {
            JSONObject nested = body.optJSONObject("orca");
            if (nested != null) id = nested.optString("worktreeId", "");
        }
        return id.isEmpty() ? null : id;
    }

    private static String remoteWorkspace(Object content) throws IllegalAccessException {
        if (content == null) return null;
        for (Field field : content.getClass().getDeclaredFields()) {
            if (!Map.class.isAssignableFrom(field.getType()) || Modifier.isStatic(field.getModifiers())) continue;
            field.setAccessible(true);
            Map<?, ?> data = (Map<?, ?>) field.get(content);
            Object value = data == null ? null : data.get("worktreeId");
            if (value instanceof String && !((String) value).isEmpty()) return (String) value;
        }
        return null;
    }

    private static synchronized JSONObject state(File file) throws Exception {
        long stamp = file.lastModified();
        if (stamp == 0L) return null;
        if (stamp != homesStamp) {
            byte[] bytes = new byte[(int) Math.min(file.length(), 1 << 20)];
            InputStream in = new FileInputStream(file);
            try {
                int read = 0;
                while (read < bytes.length) {
                    int n = in.read(bytes, read, bytes.length - read);
                    if (n < 0) break;
                    read += n;
                }
                root = new JSONObject(new String(bytes, 0, read, StandardCharsets.UTF_8));
            } finally {
                in.close();
            }
            homesStamp = stamp;
        }
        return root;
    }

    /** One picture is kept per bot; the newest wins if a replaced one was not removed yet. */
    private static File picture(File folder, String prefix) {
        File[] entries = folder.listFiles();
        if (entries == null) return null;
        File best = null;
        for (File entry : entries) {
            String name = entry.getName();
            if (name.startsWith(prefix) && name.endsWith(".png") && entry.isFile()
                    && (best == null || entry.lastModified() > best.lastModified())) {
                best = entry;
            }
        }
        return best;
    }

    /** Matches safe() in bot-avatar-files.ts, which names the kept files. */
    private static String safe(String value) {
        String replaced = value.replaceAll("[^A-Za-z0-9._-]", "_");
        return replaced.length() > 120 ? replaced.substring(0, 120) : replaced;
    }

    private static Bitmap round(File file) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        int sample = 1;
        while (Math.min(bounds.outWidth, bounds.outHeight) / (sample * 2) >= SIZE) sample *= 2;
        options.inSampleSize = sample;
        Bitmap source = BitmapFactory.decodeFile(file.getAbsolutePath(), options);
        if (source == null) return null;
        // Centre-cropped into a circle, as the app draws bot pictures.
        Bitmap out = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        float scale = (float) SIZE / Math.min(source.getWidth(), source.getHeight());
        Matrix matrix = new Matrix();
        matrix.setScale(scale, scale);
        matrix.postTranslate((SIZE - source.getWidth() * scale) / 2f, (SIZE - source.getHeight() * scale) / 2f);
        BitmapShader shader = new BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        shader.setLocalMatrix(matrix);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        paint.setShader(shader);
        new Canvas(out).drawCircle(SIZE / 2f, SIZE / 2f, SIZE / 2f, paint);
        if (source != out) source.recycle();
        return out;
    }

    private static Bitmap circle() {
        return Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
    }

    private static Canvas clipped(Bitmap out) {
        Canvas canvas = new Canvas(out);
        Path path = new Path();
        path.addCircle(SIZE / 2f, SIZE / 2f, SIZE / 2f, Path.Direction.CW);
        canvas.clipPath(path);
        return canvas;
    }

    /** MobileBotAvatar's layers: tile color, the rim on a dark tile, the mascot, the outfit's cell. */
    private static Bitmap mascot(Context context, JSONObject face) {
        Bitmap out = circle();
        Canvas canvas = clipped(out);
        canvas.drawColor(Color.parseColor(face.optString("color", "#b3dbf4")));
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Rect whole = new Rect(0, 0, SIZE, SIZE);
        for (String layer : new String[] {"rim", "mascot"}) {
            Bitmap picture = bundled(context, face.optString(layer, ""));
            if (picture != null) {
                canvas.drawBitmap(picture, null, whole, paint);
                picture.recycle();
            }
        }
        JSONObject outfit = face.optJSONObject("outfit");
        if (outfit != null) {
            Bitmap sheet = bundled(context, outfit.optString("sheet", ""));
            if (sheet != null) {
                // The sheet drawn at SIZE per cell, shifted so this mascot's cell fills the tile.
                float left = (float) outfit.optDouble("left", 0) * SIZE;
                float top = (float) outfit.optDouble("top", 0) * SIZE;
                RectF placed = new RectF(left, top,
                        left + outfit.optInt("cols", 1) * SIZE, top + outfit.optInt("rows", 1) * SIZE);
                canvas.drawBitmap(sheet, null, placed, paint);
                sheet.recycle();
            }
        }
        return out;
    }

    /** A picture the bundle ships, by the resource name React Native resolved it to. */
    private static Bitmap bundled(Context context, String name) {
        if (name.isEmpty()) return null;
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        if (id == 0) return null;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        return BitmapFactory.decodeResource(context.getResources(), id, options);
    }

    /** The emoji or initial the app draws when a bot has no picture. */
    private static Bitmap text(String text) {
        Bitmap out = circle();
        Canvas canvas = clipped(out);
        canvas.drawColor(TEXT_TILE);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(TEXT_COLOR);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(SIZE * 0.5f);
        paint.setFakeBoldText(true);
        Paint.FontMetrics metrics = paint.getFontMetrics();
        canvas.drawText(text, SIZE / 2f, SIZE / 2f - (metrics.ascent + metrics.descent) / 2f, paint);
        return out;
    }
}
