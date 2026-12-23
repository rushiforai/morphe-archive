package dev.syrup.tekelsilen.extension;

import android.animation.ArgbEvaluator;
import android.content.res.Resources;
import android.graphics.Color;
import android.util.Log;

import app.reseam.runtime.Export;

import dev.syrup.tekelsilen.vodafone.settings.OtherSettings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

/**
 * Colors a usage bar by how much of it is left: green when most is, through amber, to red when little is.
 * The app's own bars, the home screen's usage and the widget all use it once the patch is in the app.
 */
@SuppressWarnings("unused")
public final class UsageColors {
    private static final int RED = 0xFFE53935;
    private static final int AMBER = 0xFFFFA000;
    private static final int GREEN = 0xFF43A047;
    private static final ArgbEvaluator BLEND = new ArgbEvaluator();
    private static final String TAG = "TekelSilen";

    /** The animation of the usage page's unlimited bars, in the app's red. */
    private static final String UNLIMITED_BAR = "limitlessbar";
    /** The red that the animation's colors are shades of. */
    private static final float ANIMATION_RED = 0xE6 / 255f;

    /** The transparency of a Compose color that is not transparent. */
    private static final long OPAQUE = 0xFF00000000000000L;

    /** The color of the bar whose fill the app is creating on this thread, while it does. */
    private static final ThreadLocal<Integer> FILLING = new ThreadLocal<>();

    /** Set when the app starts, if the patch is in the app. */
    private static boolean installed;

    private UsageColors() {
    }

    @Export
    public static void install() {
        installed = true;
    }

    /** Whether bars take their color from what is left. */
    static boolean enabled() {
        return installed && OtherSettings.usageColors.getValue();
    }

    /** The color of a bar with this share left, from 0 to 1. */
    static int of(double left) {
        float share = (float) Math.max(0, Math.min(1, left));
        if (share < 0.5f) return (int) BLEND.evaluate(share * 2, RED, AMBER);
        return (int) BLEND.evaluate((share - 0.5f) * 2, AMBER, GREEN);
    }

    /** The faint glow behind the fill, in the bar's color with the app's transparency. */
    @Export
    public static long glow(float left, long original) {
        return composeColor(of(left), original);
    }

    /** Called before the fill of a bar of the usage page is created, with the color of its glow. */
    @Export
    public static void beginFill(long glow) {
        FILLING.set((int) (glow >>> 32) | 0xFF000000);
    }

    @Export
    public static void endFill() {
        FILLING.remove();
    }

    /** Whether a gradient that is created now belongs to the fill of a bar. */
    @Export
    public static boolean isFilling() {
        return FILLING.get() != null;
    }

    /** The darker color where the fill starts, as the app's red starts at #970000 and ends at #E60000. */
    @Export
    public static long fillStart() {
        return composeColor(UsageBar.darker(FILLING.get()), OPAQUE);
    }

    /** The color where the fill ends, in place of the app's red. */
    @Export
    public static long fillEnd() {
        return composeColor(FILLING.get(), OPAQUE);
    }

    /** The colors of a gradient, as the app passes them. */
    @Export
    public static List<Object> gradient(Object start, Object end) {
        return Arrays.asList(start, end);
    }

    /**
     * A Compose color with the red, green and blue of {@code color} and the transparency of {@code original}.
     * A Compose color in sRGB keeps its ARGB in the upper 32 bits.
     */
    private static long composeColor(int color, long original) {
        long alpha = original & OPAQUE;
        return alpha | ((long) (color & 0x00FFFFFF) << 32);
    }

    /**
     * Opens a raw resource for the app. The unlimited bar's animation comes back green, as an unlimited
     * package never runs out; everything else is the app's own.
     */
    @Export
    public static InputStream openRawResource(Resources resources, int id) {
        InputStream original = resources.openRawResource(id);
        if (!enabled() || !isUnlimitedBar(resources, id)) return original;
        try (InputStream input = original) {
            JSONObject animation = new JSONObject(read(input));
            recolor(animation, of(1));
            return new ByteArrayInputStream(animation.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException | JSONException error) {
            Log.w(TAG, "Usage colors: could not color the unlimited bar", error);
            return resources.openRawResource(id);
        }
    }

    private static boolean isUnlimitedBar(Resources resources, int id) {
        try {
            return "raw".equals(resources.getResourceTypeName(id))
                    && UNLIMITED_BAR.equals(resources.getResourceEntryName(id));
        } catch (Resources.NotFoundException error) {
            return false;
        }
    }

    private static String read(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int count; (count = input.read(buffer)) != -1; ) output.write(buffer, 0, count);
        return output.toString(StandardCharsets.UTF_8.name());
    }

    /**
     * Gives every color of a Lottie animation the hue of {@code color}: the solid colors of fills and strokes,
     * and the color stops of gradients, also where they are animated.
     */
    private static void recolor(Object node, int color) throws JSONException {
        if (node instanceof JSONArray) {
            JSONArray array = (JSONArray) node;
            for (int index = 0; index < array.length(); index++) recolor(array.get(index), color);
            return;
        }
        if (!(node instanceof JSONObject)) return;
        JSONObject object = (JSONObject) node;
        String type = object.optString("ty");
        if (("fl".equals(type) || "st".equals(type)) && object.has("c")) recolorValue(object.getJSONObject("c"), 1, false, color);
        if (("gf".equals(type) || "gs".equals(type)) && object.has("g")) {
            JSONObject gradient = object.getJSONObject("g");
            recolorValue(gradient.getJSONObject("k"), gradient.getInt("p"), true, color);
        }
        for (Iterator<String> keys = object.keys(); keys.hasNext(); ) recolor(object.get(keys.next()), color);
    }

    /** A color property, still or animated: a solid color, or a gradient's {@code stops} color stops. */
    private static void recolorValue(JSONObject property, int stops, boolean gradient, int color)
            throws JSONException {
        Object value = property.get("k");
        if (property.optInt("a") == 0) {
            recolorStops((JSONArray) value, stops, gradient, color);
            return;
        }
        JSONArray frames = (JSONArray) value;
        for (int index = 0; index < frames.length(); index++) {
            JSONObject frame = frames.getJSONObject(index);
            if (frame.has("s")) recolorStops(frame.getJSONArray("s"), stops, gradient, color);
            if (frame.has("e")) recolorStops(frame.getJSONArray("e"), stops, gradient, color);
        }
    }

    /**
     * A gradient's color stops are a position and red, green and blue each, before its opacity stops; a solid
     * color is red, green, blue and opacity.
     */
    private static void recolorStops(JSONArray values, int stops, boolean gradient, int color)
            throws JSONException {
        for (int stop = 0; stop < stops; stop++) {
            int at = gradient ? stop * 4 + 1 : 0;
            double red = values.getDouble(at);
            double white = Math.min(values.getDouble(at + 1), values.getDouble(at + 2));
            double shade = white >= 1 ? 0 : Math.min(1, (red - white) / (1 - white) / ANIMATION_RED);
            values.put(at, channel(Color.red(color), shade, white));
            values.put(at + 1, channel(Color.green(color), shade, white));
            values.put(at + 2, channel(Color.blue(color), shade, white));
        }
    }

    /**
     * The app's colors are its red, darkened by {@code shade} and mixed with {@code white}; the new one is
     * {@code channel} darkened and mixed the same way.
     */
    private static double channel(int channel, double shade, double white) {
        return channel / 255.0 * shade * (1 - white) + white;
    }
}
