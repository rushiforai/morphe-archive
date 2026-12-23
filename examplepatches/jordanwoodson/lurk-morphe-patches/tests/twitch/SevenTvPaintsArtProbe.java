import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.ImageSpan;
import android.text.style.ReplacementSpan;
import android.util.DisplayMetrics;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

/**
 * 7TV name paints on ART, with the patched APK's extension and Android's own text drawing: paint and entitlement
 * events from the 7TV event connection, the paint formats, the sender span a chat line gets, and the painted name's
 * pixels. Each with the switch on and off; off must leave the event store and every line alone.
 */
public final class SevenTvPaintsArtProbe {
    private static final String PAINTS = "io.github.jordanwoodson.extension.shared.twitch.TwitchSevenTvPaints";
    private static final String BADGES = "io.github.jordanwoodson.extension.shared.twitch.TwitchSevenTvBadges";
    private static final Map<String, Object> settings = new HashMap<>();
    private static Context context;

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void install() throws Exception {
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                Object value = settings.getOrDefault((String) values[0], values[1]);
                if (method.getName().equals("getBoolean") || method.getName().equals("getString")) return value;
                throw new UnsupportedOperationException(method.getName());
            });
        Resources system = Resources.getSystem();
        Resources resources = new Resources(system.getAssets(), new DisplayMetrics(), new Configuration());
        context = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
            @Override public Resources getResources() { return resources; }
        };
        for (String type : new String[]{"io.github.jordanwoodson.extension.shared.settings.Settings",
                "io.github.jordanwoodson.extension.shared.twitch.TwitchContext"}) {
            Field field = Class.forName(type).getDeclaredField(type.endsWith("Settings") ? "context" : "application");
            field.setAccessible(true);
            field.set(null, context);
        }
    }

    private static Object call(String name, Class<?>[] types, Object... args) throws Exception {
        Method method = Class.forName(PAINTS).getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(null, args);
    }

    private static Map<?, ?> store(String name) throws Exception {
        Field field = Class.forName(PAINTS).getDeclaredField(name);
        field.setAccessible(true);
        return (Map<?, ?>) field.get(null);
    }

    private static Object field(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    /** A paint event as TwitchSevenTvBadges hands it on: the event type, its object, the Twitch user it is for. */
    private static void event(String type, String object, long user) throws Exception {
        call("event", new Class<?>[]{String.class, JSONObject.class, long.class}, type, new JSONObject(object), user);
    }

    /** 7TV's colors are RGBA in a signed integer. */
    private static int rgba(int red, int green, int blue) {
        return red << 24 | green << 16 | blue << 8 | 0xFF;
    }

    /** A left-to-right red-to-blue gradient with a glow, as a cosmetic event's object carries it. */
    private static String gradient(String id) {
        return "{\"kind\":\"PAINT\",\"data\":{\"id\":\"" + id + "\",\"function\":\"LINEAR_GRADIENT\",\"angle\":90,"
            + "\"repeat\":false,\"stops\":[{\"at\":0,\"color\":" + rgba(255, 0, 0) + "},{\"at\":1,\"color\":" + rgba(0, 0, 255)
            + "}],\"shadows\":[{\"x_offset\":0,\"y_offset\":0,\"radius\":2,\"color\":" + rgba(0, 255, 0) + "}]}}";
    }

    private static String entitlement(String paint) {
        return "{\"kind\":\"PAINT\",\"ref_id\":\"" + paint + "\"}";
    }

    private static void reset() throws Exception {
        settings.clear();
        store("PAINTS").clear();
        store("USERS").clear();
    }

    /** The sender span of a line from Twitch user {@code user}, as the line builder's two hooks see it. */
    private static CharSequence sender(long user, CharSequence sender) throws Exception {
        Field line = Class.forName(PAINTS).getDeclaredField("LINE");
        line.setAccessible(true);
        ((ThreadLocal<Long>) line.get(null)).set(user);
        return (CharSequence) Class.forName(PAINTS).getMethod("sender", CharSequence.class).invoke(null, sender);
    }

    private static ReplacementSpan name(CharSequence sender) {
        if (!(sender instanceof Spanned)) return null;
        Spanned spanned = (Spanned) sender;
        for (ReplacementSpan span : spanned.getSpans(0, spanned.length(), ReplacementSpan.class)) {
            if (span.getClass().getName().equals(PAINTS + "$Name")) return span;
        }
        return null;
    }

    private static Spanned colored(String text, int color) {
        SpannableString spanned = new SpannableString(text);
        spanned.setSpan(new ForegroundColorSpan(color), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return spanned;
    }

    private static void events() throws Exception {
        reset();
        // Off: the connection may still be open for badges, and paint events change nothing.
        event("cosmetic.create", gradient("01PAINT"), 0);
        event("entitlement.create", entitlement("01PAINT"), 42);
        check(store("PAINTS").isEmpty() && store("USERS").isEmpty(), "Off keeps no paint");

        settings.put("paints_7tv", true);
        event("cosmetic.create", gradient("01PAINT"), 0);
        event("entitlement.create", entitlement("01PAINT"), 42);
        check(store("PAINTS").containsKey("01PAINT") && "01PAINT".equals(store("USERS").get(42L)), "A paint and its holder");
        event("entitlement.create", entitlement("01PAINT"), 0);
        event("entitlement.create", entitlement("../x"), 43);
        event("cosmetic.create", gradient("bad id"), 0);
        check(store("USERS").size() == 1 && store("PAINTS").size() == 1, "No user, or an ID that isn't one, is ignored");
        event("entitlement.delete", entitlement("01OTHER"), 42);
        check("01PAINT".equals(store("USERS").get(42L)), "Removing another paint keeps the one on");
        event("entitlement.delete", entitlement("01PAINT"), 42);
        check(store("USERS").isEmpty(), "Removed");
        event("cosmetic.delete", gradient("01PAINT"), 0);
        check(store("PAINTS").isEmpty(), "Paint deleted");

        // The event connection hands PAINT objects on once this class is loaded; badges keep their own path.
        Field listener = Class.forName(BADGES).getDeclaredField("paints");
        listener.setAccessible(true);
        check(listener.get(null) != null, "The event connection reaches paints");
        Method enabled = Class.forName(BADGES).getDeclaredMethod("enabled");
        enabled.setAccessible(true);
        check((boolean) enabled.invoke(null), "Paints on keep the event connection wanted without badges");
        settings.put("paints_7tv", false);
        check(!(boolean) enabled.invoke(null), "Both off: no event connection");
    }

    private static void formats() throws Exception {
        reset();
        Method parse = Class.forName(PAINTS).getDeclaredMethod("parse", JSONObject.class);
        parse.setAccessible(true);
        Object paint = parse.invoke(null, new JSONObject(gradient("01PAINT")).getJSONObject("data"));
        List<?> layers = (List<?>) field(paint, "layers");
        List<?> shadows = (List<?>) field(paint, "shadows");
        check(layers.size() == 1 && shadows.size() == 1, "A gradient with a glow: " + layers.size() + ", " + shadows.size());
        int[] colors = (int[]) field(layers.get(0), "colors");
        check(colors[0] == 0xFFFF0000 && colors[1] == 0xFF0000FF, "RGBA becomes ARGB");
        check((int) field(shadows.get(0), "color") == 0xFF00FF00, "The glow's color");

        Object image = parse.invoke(null, new JSONObject("{\"id\":\"01IMG\",\"function\":\"URL\","
            + "\"image_url\":\"https://cdn.7tv.app/paint/01IMG/layer/01L/1x.webp\"}"));
        check("https://cdn.7tv.app/paint/01IMG/layer/01L/3x_static.webp".equals(field(((List<?>) field(image, "layers")).get(0), "image")),
            "An image paint loads the still 3x copy");
        Method moving = Class.forName(PAINTS).getDeclaredMethod("movingCopy", String.class);
        moving.setAccessible(true);
        check("https://cdn.7tv.app/paint/01IMG/layer/01L/3x.webp".equals(moving.invoke(null, "https://cdn.7tv.app/paint/01IMG/layer/01L/3x_static.webp")),
            "A paint without a still copy uses the moving one");
        check(parse.invoke(null, new JSONObject("{\"id\":\"01EVIL\",\"function\":\"URL\",\"image_url\":\"https://example.com/1x.webp\"}")) == null,
            "Images only from cdn.7tv.app");
        Object plain = parse.invoke(null, new JSONObject("{\"id\":\"01C\",\"color\":" + rgba(0, 128, 0) + "}"));
        check((int) field(((List<?>) field(plain, "layers")).get(0), "color") == 0xFF008000, "A plain color paint");
        check(parse.invoke(null, new JSONObject("{\"id\":\"01N\",\"function\":\"LINEAR_GRADIENT\",\"color\":null}")) == null,
            "Nothing to draw: no paint");

        // My 7TV name paint: the v4 answer for the signed-in account.
        Method v4 = Class.forName(PAINTS).getDeclaredMethod("parseV4", JSONObject.class);
        v4.setAccessible(true);
        Object own = v4.invoke(null, new JSONObject("{\"layers\":[{\"opacity\":1,\"ty\":{\"__typename\":\"PaintLayerTypeSingleColor\","
            + "\"color\":{\"hex\":\"#FF8800\"}}}],\"shadows\":[]}"));
        check(own != null && (int) field(((List<?>) field(own, "layers")).get(0), "color") == 0xFFFF8800, "A v4 single color");
    }

    private static void lines() throws Exception {
        reset();
        Spanned plain = colored("Viewer: ", 0xFF00AAFF);
        check(sender(42, plain) == plain, "Off: the line is left alone");
        settings.put("paints_7tv", true);
        event("cosmetic.create", gradient("01PAINT"), 0);
        event("entitlement.create", entitlement("01PAINT"), 42);
        CharSequence painted = sender(42, colored("Viewer: ", 0xFF00AAFF));
        ReplacementSpan span = name(painted);
        check(span != null, "A holder's name gets the paint");
        Spanned out = (Spanned) painted;
        check(out.getSpanStart(span) == 0 && out.getSpanEnd(span) == 6, "Only the name, not its colon and space");
        check((int) field(span, "color") == 0xFF00AAFF, "Twitch's name color is kept for under see-through fills");
        check(name(sender(7, colored("Other: ", 0xFF00AAFF))) == null, "Someone without a paint stays plain");
        SpannableString badge = new SpannableString("Viewer: ");
        badge.setSpan(new ImageSpan(new android.graphics.drawable.ColorDrawable(Color.RED)), 0, 6, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        check(name(sender(42, badge)) == null, "A name drawn by a span of its own is left alone");
        Class.forName(PAINTS).getMethod("beginLine", Object.class).invoke(null, (Object) null);
        check(sender(0, plain) == plain, "No sender: left alone");
    }

    /** The painted name's pixels: red on the left, blue on the right, as wide as the plain name. */
    private static void drawing() throws Exception {
        reset();
        settings.put("paints_7tv", true);
        event("cosmetic.create", gradient("01PAINT"), 0);
        event("entitlement.create", entitlement("01PAINT"), 42);
        CharSequence painted = sender(42, colored("WWWWWWWW: ", Color.WHITE));
        ReplacementSpan span = name(painted);
        Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        text.setTextSize(60);
        text.setColor(Color.WHITE);
        int width = span.getSize(text, painted, 0, 8, null);
        check(width == (int) Math.ceil(text.measureText("WWWWWWWW")), "As wide as the plain name");
        Bitmap bitmap = Bitmap.createBitmap(width + 20, 100, Bitmap.Config.ARGB_8888);
        span.draw(new Canvas(bitmap), painted, 0, 8, 10, 0, 70, 100, text);
        int[] left = tally(bitmap, 10, 10 + width / 4), right = tally(bitmap, 10 + width * 3 / 4, 10 + width);
        check(left[0] > 50 && left[0] > left[2] * 3, "Red on the left: " + left[0] + " red, " + left[2] + " blue");
        check(right[2] > 50 && right[2] > right[0] * 3, "Blue on the right: " + right[0] + " red, " + right[2] + " blue");
    }

    /** Pixels between x {@code from} and {@code to} that are mostly red, green or blue. */
    private static int[] tally(Bitmap bitmap, int from, int to) {
        int[] counts = new int[3];
        for (int x = from; x < to; x++) {
            for (int y = 0; y < bitmap.getHeight(); y++) {
                int pixel = bitmap.getPixel(x, y);
                if (Color.alpha(pixel) < 128) continue;
                int r = Color.red(pixel), g = Color.green(pixel), b = Color.blue(pixel);
                if (r > g + 60 && r > b + 60) counts[0]++;
                else if (g > r + 60 && g > b + 60) counts[1]++;
                else if (b > r + 60 && b > g + 60) counts[2]++;
            }
        }
        return counts;
    }

    private interface Section {
        void run() throws Exception;
    }

    private static int failures;

    private static void section(String name, Section section) {
        try {
            section.run();
            System.out.println("ok   " + name);
        } catch (Throwable failure) {
            Throwable cause = failure instanceof InvocationTargetException ? failure.getCause() : failure;
            System.out.println("FAIL " + name + ": " + cause);
            failures++;
        }
        System.out.flush();
    }

    public static void main(String[] args) throws Exception {
        ProbeLocators.load(args[0]);
        install();
        ProbeFonts.install();
        section("7TV name paints: paint and entitlement events, bad IDs, removal, the shared event connection",
            SevenTvPaintsArtProbe::events);
        section("7TV name paints: gradient, image, color and v4 formats", SevenTvPaintsArtProbe::formats);
        section("7TV name paints: the sender span of a chat line, on and off", SevenTvPaintsArtProbe::lines);
        section("7TV name paints: a gradient name's pixels and width", SevenTvPaintsArtProbe::drawing);
        if (failures > 0) {
            System.out.println("FAILED: " + failures + " section(s)");
            System.exit(1);
        }
        System.out.println("PASS: 7TV name paints with the switch on and off");
    }
}
