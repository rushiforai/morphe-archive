package io.github.jordanwoodson.extension.shared.twitch;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.CharacterStyle;
import android.text.style.ClickableSpan;
import android.text.style.MetricAffectingSpan;
import android.text.style.ReplacementSpan;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.LurkHttp;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * 7TV name paints in native chat (switch {@code paints_7tv}): a chatter's name drawn with the gradient, image and
 * glow they chose on 7TV. Paints arrive on the event connection {@link TwitchSevenTvBadges} keeps for badges, so no
 * chatter is looked up. Animated paints show their still image.
 */
@SuppressWarnings("unused")
public final class TwitchSevenTvPaints {
    static final String KEY = "paints_7tv";
    /** My 7TV name paint: look up the signed-in account's own paint, which the event service never reports to it. */
    static final String KEY_SELF = "paints_7tv_self";

    private static final String IMAGE_HOST = "https://cdn.7tv.app/";
    private static final int MAX_USERS = 20_000;
    private static final int MAX_PAINTS = 2_000;
    private static final int MAX_IMAGES = 64;
    private static final int MAX_IMAGE_BYTES = 512 * 1024;
    private static final int MAX_LAYERS = 8;
    private static final int MAX_STOPS = 64;
    /** How often the signed-in account's own paint is looked up again while chat is open, to notice a change. */
    private static final long SELF_MS = 5 * 60_000L;
    private static final long RETRY_MS = 60_000L;

    /** 7TV paint ID -> the paint. */
    private static final Map<String, NamePaint> PAINTS = bounded(MAX_PAINTS);
    /** Twitch user ID -> the ID of the paint they have on; a newer event replaces it. */
    private static final Map<Long, String> USERS = bounded(MAX_USERS);
    /** Image URL -> the decoded image of an image paint. */
    private static final Map<String, Bitmap> IMAGES = bounded(MAX_IMAGES);
    /** Image URL -> when it may be asked for: never while it loads or once 7TV says it doesn't exist. */
    private static final ConcurrentHashMap<String, Long> NEXT_TRY = new ConcurrentHashMap<>();
    private static final ThreadPoolExecutor LOADER = TwitchThirdParty.lane("7tv-paints", 1, 64);

    /** The sender's Twitch user ID while a line is being built, null when the line isn't painted. */
    private static final ThreadLocal<Long> LINE = new ThreadLocal<>();

    /** The account whose own paint was looked up last, and when it is due again. Guarded by the class. */
    private static long selfUser;
    private static long selfDueAt;
    private static boolean loggedFailure;

    static {
        // The event connection reaches paints through this, so it doesn't load the drawing code itself.
        TwitchSevenTvBadges.paints = new TwitchSevenTvBadges.Paints() {
            @Override public boolean enabled() {
                return TwitchSevenTvPaints.enabled();
            }

            @Override public void event(String type, JSONObject object, long user) {
                TwitchSevenTvPaints.event(type, object, user);
            }
        };
    }

    private TwitchSevenTvPaints() {
    }

    private static <K, V> Map<K, V> bounded(int limit) {
        return Collections.synchronizedMap(new LinkedHashMap<K, V>(64, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > limit;
            }
        });
    }

    static boolean enabled() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    // ---------------------------------------------------------------------------------------------
    // Injection points

    /** Injection point: the start of the chat line builder, with the line's sender. */
    public static void beginLine(Object user) {
        Long id = null;
        try {
            if (user != null && enabled()) {
                TwitchSevenTvBadges.ensure();
                ensureSelf();
                long found = TwitchBadges.userId(user);
                if (found > 0) id = found;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
        }
        LINE.set(id);
    }

    /** Injection point: the end of the chat line builder, with the line's sender span. */
    public static CharSequence sender(CharSequence sender) {
        Long id = LINE.get();
        LINE.remove();
        if (id == null || sender == null) return sender;
        try {
            NamePaint paint = paintOf(id);
            return paint == null ? sender : painted(sender, paint);
        } catch (RuntimeException e) {
            fail(e);
            return sender;
        }
    }

    private static NamePaint paintOf(long user) {
        String id = USERS.get(user);
        return id == null ? null : PAINTS.get(id);
    }

    /** {@code sender} with its name painted; the colon and spaces after the name stay as they are. */
    static CharSequence painted(CharSequence sender, NamePaint paint) {
        int start = 0;
        int end = sender.length();
        while (end > 0 && (sender.charAt(end - 1) == ':' || Character.isWhitespace(sender.charAt(end - 1)))) end--;
        while (start < end && Character.isWhitespace(sender.charAt(start))) start++;
        if (start >= end) return sender;
        Spannable out = sender instanceof Spannable ? (Spannable) sender : new SpannableString(sender);
        // A name that is already drawn by a span of its own (an image, say) is left alone.
        if (out.getSpans(start, end, ReplacementSpan.class).length > 0) return sender;
        out.setSpan(new Name(paint, nameColor(out, start, end)), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }

    /** The color Twitch gives the name, 0 if it sets none: a replacement span isn't told it when it draws. */
    private static int nameColor(Spanned text, int start, int end) {
        TextPaint probe = new TextPaint();
        probe.setColor(0);
        for (CharacterStyle style : text.getSpans(start, end, CharacterStyle.class)) {
            if (style instanceof ClickableSpan || style instanceof MetricAffectingSpan) continue;
            style.updateDrawState(probe);
        }
        return probe.getColor();
    }

    private static void fail(Exception e) {
        if (loggedFailure) return;
        loggedFailure = true;
        Logger.w("7TV name paints: failed: " + e.getClass().getSimpleName());
    }

    // ---------------------------------------------------------------------------------------------
    // Events

    /** A PAINT event of the 7TV event connection, with the Twitch user ID an entitlement is for. */
    static void event(String type, JSONObject object, long user) {
        if (!enabled()) return;
        if (type.startsWith("cosmetic.")) {
            JSONObject data = object.optJSONObject("data");
            String id = data == null ? "" : data.optString("id", "");
            if (!validId(id)) return;
            if (type.equals("cosmetic.delete")) {
                PAINTS.remove(id);
            } else {
                put(id, parse(data));
            }
        } else if (type.startsWith("entitlement.")) {
            String id = object.optString("ref_id", "");
            if (user <= 0 || !validId(id)) return;
            if (type.equals("entitlement.delete")) {
                USERS.remove(user, id);
            } else {
                USERS.put(user, id);
            }
        }
    }

    private static boolean validId(String id) {
        return id.matches("[0-9A-Za-z]{1,64}");
    }

    private static void put(String id, NamePaint paint) {
        if (paint == null) return;
        PAINTS.put(id, paint);
        // Loaded ahead, so the image is usually there for the holder's first message.
        for (Layer layer : paint.layers) {
            if (layer.image != null) image(layer.image);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // My 7TV name paint

    /** Looks up the paint the signed-in account has on, on the first chat line and every {@link #SELF_MS} after. */
    private static void ensureSelf() {
        if (!Settings.isRegistered(KEY_SELF) || !Settings.isEnabled(KEY_SELF)) return;
        long user = TwitchSevenTvBadges.signedInUser.getAsLong();
        if (user <= 0) return;
        long now = SystemClock.elapsedRealtime();
        synchronized (TwitchSevenTvPaints.class) {
            if (user == selfUser && now < selfDueAt) return;
            selfUser = user;
            selfDueAt = now + SELF_MS;
        }
        Thread thread = new Thread(Guarded.task("7TV name paint", () -> lookupSelf(user)), "lurk-7tv-paint");
        thread.setDaemon(true);
        thread.start();
    }

    static void lookupSelf(long user) {
        try {
            String query = new JSONObject().put("query", "query($id:String!){users{userByConnection(platform:TWITCH," +
                    "platformId:$id){style{activePaint{id data{layers{opacity ty{__typename " +
                    "... on PaintLayerTypeSingleColor{color{hex}} " +
                    "... on PaintLayerTypeLinearGradient{angle repeating stops{at color{hex}}} " +
                    "... on PaintLayerTypeRadialGradient{repeating shape stops{at color{hex}}} " +
                    "... on PaintLayerTypeImage{images{url mime scale frameCount}}}} " +
                    "shadows{color{hex} offsetX offsetY blur}}}}}}}")
                    .put("variables", new JSONObject().put("id", Long.toString(user))).toString();
            String answer = TwitchSevenTvBadges.fetch.get("https://7tv.io/v4/gql", query);
            JSONObject found = answer == null ? null : new JSONObject(answer).optJSONObject("data");
            found = found == null ? null : found.optJSONObject("users");
            // Not an answer about the account: keep the paint that is shown now.
            if (found == null) throw new IOException("unexpected answer");
            for (String key : new String[]{"userByConnection", "style", "activePaint"}) {
                found = found == null ? null : found.optJSONObject(key);
            }
            String id = found == null ? "" : found.optString("id", "");
            JSONObject data = found == null ? null : found.optJSONObject("data");
            NamePaint paint = data == null || !validId(id) ? null : parseV4(data);
            if (paint == null) {
                USERS.remove(user);
                Logger.d("7TV name paints: none chosen for your account");
                return;
            }
            put(id, paint);
            USERS.put(user, id);
            Logger.d("7TV name paints: yours is loaded");
        } catch (IOException | JSONException | RuntimeException e) {
            Logger.d("7TV name paints: your paint lookup failed: " + e);
            synchronized (TwitchSevenTvPaints.class) {
                if (selfUser == user) selfDueAt = SystemClock.elapsedRealtime() + RETRY_MS;
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Parsing

    /**
     * A paint from a cosmetic event: { "function": "LINEAR_GRADIENT" | "RADIAL_GRADIENT" | "URL", "color", "repeat",
     * "angle", "shape", "image_url", "stops": [ { "at", "color" } ], "shadows": [ { "x_offset", "y_offset", "radius",
     * "color" } ] }. Colors are RGBA in a signed integer.
     */
    static NamePaint parse(JSONObject data) {
        NamePaint paint = new NamePaint();
        String function = data.optString("function", "");
        if (function.equals("URL")) {
            String url = data.optString("image_url", "");
            // Every paint image has a still version beside it.
            url = url.replaceFirst("/1x(_static)?\\.(webp|png|gif|avif)$", "/3x_static.webp");
            if (url.startsWith(IMAGE_HOST)) paint.layers.add(Layer.image(url, 1));
        } else if (function.endsWith("_GRADIENT")) {
            JSONArray stops = data.optJSONArray("stops");
            int count = stops == null ? 0 : Math.min(stops.length(), MAX_STOPS);
            float[] at = new float[count];
            int[] colors = new int[count];
            for (int i = 0; i < count; i++) {
                JSONObject stop = stops.optJSONObject(i);
                if (stop == null) return null;
                at[i] = (float) stop.optDouble("at", 0);
                colors[i] = argb(stop.optInt("color"));
            }
            Layer layer = Layer.gradient(function.equals("LINEAR_GRADIENT"), at, colors, data.optBoolean("repeat"),
                    (float) data.optDouble("angle", 0), !data.optString("shape").equalsIgnoreCase("ellipse"), 1);
            if (layer != null) paint.layers.add(layer);
        }
        if (paint.layers.isEmpty() && !data.isNull("color")) {
            int color = argb(data.optInt("color"));
            if (color != 0) paint.layers.add(Layer.color(color, 1));
        }
        JSONArray shadows = data.optJSONArray("shadows");
        for (int i = 0; shadows != null && i < Math.min(shadows.length(), MAX_LAYERS); i++) {
            JSONObject shadow = shadows.optJSONObject(i);
            if (shadow != null) {
                paint.shadows.add(new Shadow((float) shadow.optDouble("x_offset", 0), (float) shadow.optDouble("y_offset", 0),
                        (float) shadow.optDouble("radius", 0), argb(shadow.optInt("color"))));
            }
        }
        return paint.layers.isEmpty() && paint.shadows.isEmpty() ? null : paint;
    }

    /** A paint from 7TV's v4 API: layers of one kind each, and colors as hex text. */
    static NamePaint parseV4(JSONObject data) {
        NamePaint paint = new NamePaint();
        JSONArray layers = data.optJSONArray("layers");
        for (int i = 0; layers != null && i < Math.min(layers.length(), MAX_LAYERS); i++) {
            JSONObject entry = layers.optJSONObject(i);
            JSONObject type = entry == null ? null : entry.optJSONObject("ty");
            if (type == null) continue;
            float opacity = (float) entry.optDouble("opacity", 1);
            String kind = type.optString("__typename");
            Layer layer = null;
            if (kind.endsWith("SingleColor")) {
                layer = Layer.color(hex(type.optJSONObject("color")), opacity);
            } else if (kind.endsWith("Gradient")) {
                JSONArray stops = type.optJSONArray("stops");
                int count = stops == null ? 0 : Math.min(stops.length(), MAX_STOPS);
                float[] at = new float[count];
                int[] colors = new int[count];
                for (int s = 0; s < count; s++) {
                    JSONObject stop = stops.optJSONObject(s);
                    if (stop == null) continue;
                    at[s] = (float) stop.optDouble("at", 0);
                    colors[s] = hex(stop.optJSONObject("color"));
                }
                layer = Layer.gradient(kind.endsWith("LinearGradient"), at, colors, type.optBoolean("repeating"),
                        (float) type.optDouble("angle", 0), !type.optString("shape").equalsIgnoreCase("ellipse"), opacity);
            } else if (kind.endsWith("Image")) {
                String url = stillImage(type.optJSONArray("images"));
                if (url != null) layer = Layer.image(url, opacity);
            }
            if (layer != null) paint.layers.add(layer);
        }
        JSONArray shadows = data.optJSONArray("shadows");
        for (int i = 0; shadows != null && i < Math.min(shadows.length(), MAX_LAYERS); i++) {
            JSONObject shadow = shadows.optJSONObject(i);
            if (shadow != null) {
                paint.shadows.add(new Shadow((float) shadow.optDouble("offsetX", 0), (float) shadow.optDouble("offsetY", 0),
                        (float) shadow.optDouble("blur", 0), hex(shadow.optJSONObject("color"))));
            }
        }
        return paint.layers.isEmpty() && paint.shadows.isEmpty() ? null : paint;
    }

    /** The largest still WebP up to 3x. */
    private static String stillImage(JSONArray images) {
        String url = null;
        int scale = 0;
        for (int i = 0; images != null && i < images.length(); i++) {
            JSONObject image = images.optJSONObject(i);
            if (image == null || image.optInt("frameCount", 1) > 1 || !image.optString("mime").equals("image/webp")) continue;
            String candidate = image.optString("url");
            int size = image.optInt("scale", 0);
            if (size <= scale || size > 3 || !candidate.startsWith(IMAGE_HOST)) continue;
            url = candidate;
            scale = size;
        }
        return url;
    }

    /** 7TV's RGBA integer as Android's ARGB. */
    static int argb(int rgba) {
        return rgba >>> 8 | rgba << 24;
    }

    /** { "hex": "#RRGGBB" or "#RRGGBBAA" } as ARGB; 0 (transparent) when it is neither. */
    static int hex(JSONObject color) {
        String text = color == null ? "" : color.optString("hex", "");
        if (text.startsWith("#")) text = text.substring(1);
        try {
            if (text.length() == 6) return 0xFF000000 | (int) Long.parseLong(text, 16);
            if (text.length() == 8) return argb((int) Long.parseLong(text, 16));
        } catch (NumberFormatException e) {
            // Not a color.
        }
        return 0;
    }

    // ---------------------------------------------------------------------------------------------
    // Images

    /** The decoded image, or null while it loads or when it can't be loaded. */
    private static Bitmap image(String url) {
        Bitmap bitmap = IMAGES.get(url);
        if (bitmap != null) return bitmap;
        Long next = NEXT_TRY.get(url);
        if (next != null && SystemClock.elapsedRealtime() < next) return null;
        if (next == null ? NEXT_TRY.putIfAbsent(url, Long.MAX_VALUE) != null : !NEXT_TRY.replace(url, next, Long.MAX_VALUE)) {
            return null;
        }
        try {
            LOADER.execute(() -> {
                try {
                    Bitmap loaded = download(url);
                    // A few paints have no still copy; Android then draws the first frame of the moving one.
                    if (loaded == null && !movingCopy(url).equals(url)) loaded = download(movingCopy(url));
                    if (loaded == null) {
                        Logger.d("7TV name paints: an image doesn't exist");
                        return;
                    }
                    IMAGES.put(url, loaded);
                    NEXT_TRY.remove(url);
                } catch (IOException | RuntimeException e) {
                    Logger.d("7TV name paints: image failed: " + e);
                    NEXT_TRY.put(url, SystemClock.elapsedRealtime() + RETRY_MS);
                }
            });
        } catch (RejectedExecutionException e) {
            NEXT_TRY.remove(url);
        }
        return null;
    }

    static String movingCopy(String url) {
        return url.replace("_static.", ".");
    }

    private static Bitmap download(String url) throws IOException {
        LurkHttp.Request request = new LurkHttp.Request(url).header("User-Agent", LurkHttp.USER_AGENT)
                .timeouts(15_000, 15_000);
        try (LurkHttp.Response response = LurkHttp.open(request)) {
            if (response.status == 404) return null;
            if (response.status != 200) throw new IOException("HTTP " + response.status);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int read; (read = response.body.read(buffer)) != -1; ) {
                out.write(buffer, 0, read);
                if (out.size() > MAX_IMAGE_BYTES) throw new IOException("image too large");
            }
            Bitmap bitmap = BitmapFactory.decodeByteArray(out.toByteArray(), 0, out.size());
            if (bitmap == null) throw new IOException("not an image");
            return bitmap;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Drawing

    static final class NamePaint {
        final List<Layer> layers = new ArrayList<>();
        final List<Shadow> shadows = new ArrayList<>();
    }

    /** A drop shadow, in CSS pixels. */
    static final class Shadow {
        final float x;
        final float y;
        final float blur;
        final int color;

        Shadow(float x, float y, float blur, int color) {
            this.x = x;
            this.y = y;
            this.blur = blur;
            this.color = color;
        }
    }

    /** One fill of a name: a color, a gradient (with the geometry of CSS gradients) or an image. */
    static final class Layer {
        final int alpha;
        int color;
        String image;
        int[] colors;
        float[] at;
        boolean linear;
        boolean repeat;
        boolean circle;
        float angle;

        private Layer(float opacity) {
            alpha = Math.round(255 * Math.max(0, Math.min(1, opacity)));
        }

        static Layer color(int color, float opacity) {
            Layer layer = new Layer(opacity);
            layer.color = color;
            return layer;
        }

        static Layer image(String url, float opacity) {
            Layer layer = new Layer(opacity);
            layer.image = url;
            return layer;
        }

        static Layer gradient(boolean linear, float[] at, int[] colors, boolean repeat, float angle, boolean circle,
                              float opacity) {
            if (at.length == 0) return null;
            if (at.length == 1) return color(colors[0], opacity);
            // In order, as Android wants them; 7TV's nearly always are.
            for (int i = 1; i < at.length; i++) {
                for (int j = i; j > 0 && at[j] < at[j - 1]; j--) {
                    float position = at[j];
                    at[j] = at[j - 1];
                    at[j - 1] = position;
                    int color = colors[j];
                    colors[j] = colors[j - 1];
                    colors[j - 1] = color;
                }
            }
            Layer layer = new Layer(opacity);
            layer.linear = linear;
            layer.at = at;
            layer.colors = colors;
            layer.angle = angle;
            layer.circle = circle;
            float first = linear ? at[0] : 0;
            layer.repeat = repeat && at[at.length - 1] - first > 0.001f;
            return layer;
        }

        /** The fill of a box at 0,0, or null for a plain color and for an image that isn't there yet. */
        Shader shader(float width, float height) {
            if (image != null) {
                Bitmap bitmap = TwitchSevenTvPaints.image(image);
                if (bitmap == null) return null;
                Shader shader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                Matrix fit = new Matrix();
                fit.setScale(width / bitmap.getWidth(), height / bitmap.getHeight());
                shader.setLocalMatrix(fit);
                return shader;
            }
            if (colors == null) return null;
            // A repeating gradient's tile is the stretch between its first and last stop.
            float from = repeat && linear ? at[0] : 0;
            float to = repeat ? at[at.length - 1] : 1;
            float[] positions = new float[at.length];
            for (int i = 0; i < at.length; i++) {
                positions[i] = Math.max(0, Math.min(1, (at[i] - from) / (to - from)));
            }
            Shader.TileMode mode = repeat ? Shader.TileMode.REPEAT : Shader.TileMode.CLAMP;
            float middleX = width / 2;
            float middleY = height / 2;
            if (linear) {
                // CSS: 0 degrees points up, and the line is long enough for the corners to get the end colors.
                double radians = Math.toRadians(angle);
                float dx = (float) Math.sin(radians);
                float dy = (float) -Math.cos(radians);
                float length = Math.abs(width * dx) + Math.abs(height * dy);
                float a = (from - 0.5f) * length;
                float b = (to - 0.5f) * length;
                return new LinearGradient(middleX + dx * a, middleY + dy * a, middleX + dx * b, middleY + dy * b,
                        colors, positions, mode);
            }
            // CSS's default size: out to the farthest corner.
            float radius = circle ? (float) Math.hypot(middleX, middleY) : middleX * (float) Math.sqrt(2);
            Shader shader = new RadialGradient(middleX, middleY, Math.max(1, radius * to), colors, positions, mode);
            if (!circle) {
                Matrix squash = new Matrix();
                squash.setScale(1, height / width, middleX, middleY);
                shader.setLocalMatrix(squash);
            }
            return shader;
        }
    }

    /** A painted name: as wide as the plain one, drawn in Twitch's color, then its glows, then its fills. */
    static final class Name extends ReplacementSpan {
        private final NamePaint paint;
        private final int color;
        private final TextPaint work = new TextPaint();
        private final Matrix matrix = new Matrix();

        Name(NamePaint paint, int color) {
            this.paint = paint;
            this.color = color;
        }

        @Override
        public int getSize(Paint text, CharSequence chars, int start, int end, Paint.FontMetricsInt metrics) {
            if (metrics != null) text.getFontMetricsInt(metrics);
            return (int) Math.ceil(text.measureText(chars, start, end));
        }

        @Override
        public void draw(Canvas canvas, CharSequence chars, int start, int end, float x, int top, int y, int bottom,
                         Paint text) {
            int plain = Color.alpha(color) == 0 ? text.getColor() : color;
            try {
                work.set(text);
                work.setColor(plain);
                work.setShader(null);
                float density = Resources.getSystem().getDisplayMetrics().density;
                for (Shadow shadow : paint.shadows) {
                    // A radius of 0 would mean no shadow at all.
                    work.setShadowLayer(Math.max(0.5f, shadow.blur * density), shadow.x * density, shadow.y * density,
                            shadow.color);
                    canvas.drawText(chars, start, end, x, y, work);
                }
                work.clearShadowLayer();
                // Under see-through fills 7TV shows the name's own color.
                canvas.drawText(chars, start, end, x, y, work);
                float width = work.measureText(chars, start, end);
                float ascent = work.ascent();
                float height = work.descent() - ascent;
                if (width < 1 || height < 1) return;
                // Like CSS backgrounds, the first layer is the top one.
                for (int i = paint.layers.size() - 1; i >= 0; i--) {
                    Layer layer = paint.layers.get(i);
                    Shader shader = layer.shader(width, height);
                    if (shader == null) {
                        if (layer.image != null) continue;
                        work.setShader(null);
                        work.setColor(layer.color);
                        work.setAlpha(Color.alpha(layer.color) * layer.alpha / 255);
                    } else {
                        matrix.reset();
                        shader.getLocalMatrix(matrix);
                        matrix.postTranslate(x, y + ascent);
                        shader.setLocalMatrix(matrix);
                        work.setColor(Color.BLACK);
                        work.setAlpha(layer.alpha);
                        work.setShader(shader);
                    }
                    canvas.drawText(chars, start, end, x, y, work);
                }
            } catch (RuntimeException e) {
                // Drawn inside Twitch's text view: a failure leaves the name plain, never the chat broken.
                fail(e);
                work.set(text);
                work.setShader(null);
                work.clearShadowLayer();
                work.setColor(plain);
                canvas.drawText(chars, start, end, x, y, work);
            } finally {
                work.setShader(null);
            }
        }
    }
}
