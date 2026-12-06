package app.southstar21.extension.instagram.settings;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.DashPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The menu's icons, drawn from shapes on a 24 unit grid so they stay crisp at any size.
 * <ul>
 * <li>{@link #tile}: a patch's icon: a soft squircle that falls from a light tint
 * to the patch's color, with a chunky two-tone white shape on it. No glass, so it costs a plain
 * draw.</li>
 * <li>{@link #line}: a thin line icon in one color, for the rows of settings and the round
 * buttons at the top of a page.</li>
 * </ul>
 */
public final class PatchIcons {
    private PatchIcons() {
    }

    // region Shapes

    /*
     * The shapes, as SVG elements (path, circle, rect). In a tile's shape "W" is solid white, "w"
     * see-through white and "C" the tile's own color, for cut-outs.
     */
    private static final Map<Icons.Glyph, String> TILES = new HashMap<>();
    private static final Map<String, String> LINES = new HashMap<>();

    static {
        TILES.put(Icons.Glyph.GLASS, "<rect x=\"5\" y=\"2.8\" width=\"14\" height=\"18\" rx=\"3.6\" fill=\"w\"/>"
                + "<rect x=\"2.8\" y=\"13.4\" width=\"18.4\" height=\"6.8\" rx=\"3.4\" fill=\"W\"/>"
                + "<circle cx=\"7.6\" cy=\"16.8\" r=\"1.15\" fill=\"C\"/><circle cx=\"12\" cy=\"16.8\" r=\"1.15\" fill=\"C\"/>"
                + "<circle cx=\"16.4\" cy=\"16.8\" r=\"1.15\" fill=\"C\"/>");
        TILES.put(Icons.Glyph.DROP, "<path d=\"M12 2.4c3.7 4.5 7 8.2 7 11.8a7 7 0 0 1-14 0c0-3.6 3.3-7.3 7-11.8z\" fill=\"W\"/>"
                + "<path d=\"M8.6 14.4a3.4 3.4 0 0 0 3.4 3.4\" stroke=\"C\" stroke-opacity=\".55\" stroke-width=\"1.9\"/>"
                + "<circle cx=\"18.6\" cy=\"5.4\" r=\"2.2\" fill=\"w\"/>");
        TILES.put(Icons.Glyph.TABS, "<rect x=\"3.6\" y=\"3.6\" width=\"7.6\" height=\"7.6\" rx=\"2.6\" fill=\"W\"/>"
                + "<rect x=\"12.8\" y=\"3.6\" width=\"7.6\" height=\"7.6\" rx=\"3.8\" fill=\"w\"/>"
                + "<rect x=\"3.6\" y=\"12.8\" width=\"7.6\" height=\"7.6\" rx=\"3.8\" fill=\"w\"/>"
                + "<rect x=\"12.8\" y=\"12.8\" width=\"7.6\" height=\"7.6\" rx=\"2.6\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.NO_ADS, "<path d=\"M12 2.6l7.3 2.8v5.8c0 4.7-3.1 8.4-7.3 10.3-4.2-1.9-7.3-5.6-7.3-10.3V5.4z\" fill=\"W\"/>"
                + "<path d=\"M8.4 10.3v3.2h1.9l3.9 2.7V7.6l-3.9 2.7z\" fill=\"C\"/>"
                + "<path d=\"M15.6 10.3a2 2 0 0 1 0 3.2\" stroke=\"C\" stroke-width=\"1.5\"/>");
        TILES.put(Icons.Glyph.NO_REELS, "<rect x=\"3.4\" y=\"3.4\" width=\"17.2\" height=\"17.2\" rx=\"5.6\" fill=\"w\"/>"
                + "<path d=\"M10 8.4l6.2 3.6-6.2 3.6z\" fill=\"W\"/>"
                + "<path d=\"M5.4 18.6L18.6 5.4\" stroke=\"C\" stroke-width=\"4.4\"/>"
                + "<path d=\"M5.4 18.6L18.6 5.4\" stroke=\"W\" stroke-width=\"2.2\"/>");
        TILES.put(Icons.Glyph.PICTURE, "<path d=\"M4.2 20.6c.9-4.1 4-6.5 7.8-6.5s6.9 2.4 7.8 6.5z\" fill=\"w\"/>"
                + "<circle cx=\"12\" cy=\"8.6\" r=\"4.3\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.HOURGLASS, "<path d=\"M7 5.2h10c0 3.5-3.1 5.2-3.1 6.8s3.1 3.3 3.1 6.8H7c0-3.5 3.1-5.2 3.1-6.8S7 8.7 7 5.2z\" fill=\"w\"/>"
                + "<rect x=\"4.8\" y=\"2.6\" width=\"14.4\" height=\"2.8\" rx=\"1.4\" fill=\"W\"/>"
                + "<rect x=\"4.8\" y=\"18.6\" width=\"14.4\" height=\"2.8\" rx=\"1.4\" fill=\"W\"/>"
                + "<path d=\"M8.9 18.7c.4-1.9 2.1-2.8 3.1-3.6 1 .8 2.7 1.7 3.1 3.6z\" fill=\"W\"/>"
                + "<path d=\"M9.3 7.1h5.4c-.6 1.4-1.8 2.1-2.7 2.9-.9-.8-2.1-1.5-2.7-2.9z\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.COMMUNITY, "<circle cx=\"15.6\" cy=\"8.4\" r=\"3.1\" fill=\"w\"/>"
                + "<path d=\"M10.4 19.2c.6-3.3 2.7-5.2 5.2-5.2s4.6 1.9 5.2 5.2z\" fill=\"w\"/>"
                + "<circle cx=\"8.8\" cy=\"9.4\" r=\"3.5\" fill=\"W\"/>"
                + "<path d=\"M2.8 20.6c.7-3.7 3.1-5.8 6-5.8s5.3 2.1 6 5.8z\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.MASCOT, "<rect x=\"5.2\" y=\"19.8\" width=\"13.6\" height=\"1.8\" rx=\".9\" fill=\"w\"/>"
                + "<path d=\"M4.6 17c-.4-6.2 3-10.6 7.4-10.6s7.8 4.4 7.4 10.6c-.1 1.4-1.1 2.2-2.4 2.2H7c-1.3 0-2.3-.8-2.4-2.2z\" fill=\"W\"/>"
                + "<circle cx=\"9.5\" cy=\"12.4\" r=\"1.35\" fill=\"C\"/><circle cx=\"14.5\" cy=\"12.4\" r=\"1.35\" fill=\"C\"/>"
                + "<path d=\"M10.9 15.2c.6.5 1.6.5 2.2 0\" stroke=\"C\" stroke-width=\"1.4\"/>"
                + "<circle cx=\"18.8\" cy=\"5\" r=\"1.7\" fill=\"w\"/>");
        // A chunky bug: a solid body, softer legs and feelers, a faint line down its back.
        TILES.put(Icons.Glyph.BUG, "<path d=\"M4 9.5l3 1.6M4 15h3M4.8 20l2.8-2.2M20 9.5l-3 1.6M20 15h-3M19.2 20l-2.8-2.2"
                + "M9.4 4.4l1.2 2M14.6 4.4l-1.2 2\" stroke=\"w\" stroke-width=\"2\"/>"
                + "<path d=\"M12 6.6c-2.9 0-5 2.4-5 5.6v2.6c0 3 2.2 5.4 5 5.4s5-2.4 5-5.4v-2.6c0-3.2-2.1-5.6-5-5.6z\" fill=\"W\"/>"
                + "<path d=\"M12 10v9.6\" stroke=\"C\" stroke-opacity=\".45\" stroke-width=\"1.4\"/>");
        // The rest, in the same style.
        TILES.put(Icons.Glyph.PATCH, "<rect x=\"3.4\" y=\"3.4\" width=\"17.2\" height=\"17.2\" rx=\"5.6\" fill=\"w\"/>"
                + "<path d=\"M12 7.6v8.8M7.6 12h8.8\" stroke=\"W\" stroke-width=\"3\"/>");
        TILES.put(Icons.Glyph.CHECK, "<circle cx=\"12\" cy=\"12\" r=\"9\" fill=\"W\"/>"
                + "<path d=\"M7.8 12.3l2.9 2.9 5.6-6\" stroke=\"C\" stroke-width=\"2.4\"/>");
        TILES.put(Icons.Glyph.WARNING, "<path d=\"M12 3.2c.8 0 1.5.4 1.9 1.1l7 12.4c.8 1.4-.2 3.1-1.9 3.1H5c-1.6 0-2.7-1.7-1.9-3.1l7-12.4c.4-.7 1.1-1.1 1.9-1.1z\" fill=\"W\"/>"
                + "<path d=\"M12 9v4.4\" stroke=\"C\" stroke-width=\"2.3\"/><circle cx=\"12\" cy=\"16.7\" r=\"1.3\" fill=\"C\"/>");
        TILES.put(Icons.Glyph.SHIELD, "<path d=\"M12 2.6l7.3 2.8v5.8c0 4.7-3.1 8.4-7.3 10.3-4.2-1.9-7.3-5.6-7.3-10.3V5.4z\" fill=\"W\"/>"
                + "<path d=\"M8.7 12.1l2.3 2.3 4.3-4.6\" stroke=\"C\" stroke-width=\"2.2\"/>");
        TILES.put(Icons.Glyph.RESTART, "<circle cx=\"12\" cy=\"12\" r=\"9\" fill=\"w\"/>"
                + "<path d=\"M16.6 12a4.6 4.6 0 1 1-1.4-3.3\" stroke=\"W\" stroke-width=\"2.6\"/>"
                + "<path d=\"M16.4 5.6v3.4H13\" stroke=\"W\" stroke-width=\"2.6\"/>");
        TILES.put(Icons.Glyph.RESET, "<circle cx=\"12\" cy=\"12\" r=\"9\" fill=\"w\"/>"
                + "<path d=\"M7.4 12a4.6 4.6 0 1 0 1.4-3.3\" stroke=\"W\" stroke-width=\"2.6\"/>"
                + "<path d=\"M7.6 5.6v3.4H11\" stroke=\"W\" stroke-width=\"2.6\"/>");
        TILES.put(Icons.Glyph.NEWS, "<rect x=\"6.4\" y=\"2.8\" width=\"14\" height=\"16.4\" rx=\"3.4\" fill=\"w\"/>"
                + "<rect x=\"3.6\" y=\"5.2\" width=\"14\" height=\"16\" rx=\"3.4\" fill=\"W\"/>"
                + "<path d=\"M7 10h7.2M7 13.4h7.2M7 16.8h4.4\" stroke=\"C\" stroke-width=\"1.8\"/>");

        // Thin line icons, stroked.
        LINES.put("back", "<path d=\"M15 4l-8 8 8 8\"/>");
        LINES.put("chev", "<path d=\"M9 5l7 7-7 7\"/>");
        LINES.put("close", "<path d=\"M6 6l12 12M18 6L6 18\"/>");
        LINES.put("search", "<circle cx=\"11\" cy=\"11\" r=\"6\"/><path d=\"M16 16l4 4\"/>");
        LINES.put("help", "<circle cx=\"12\" cy=\"12\" r=\"8.5\"/><path d=\"M9.6 9.6a2.5 2.5 0 1 1 3.4 2.3c-.7.3-1 .8-1 1.5v.4\"/>"
                + "<circle cx=\"12\" cy=\"16.8\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("home", "<path d=\"M4.5 10.6L12 4.6l7.5 6V19a1 1 0 0 1-1 1h-4v-5.2h-5V20h-4a1 1 0 0 1-1-1z\"/>");
        LINES.put("compass", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M15 9l-1.8 4.2L9 15l1.8-4.2z\"/>");
        LINES.put("scroll", "<rect x=\"7\" y=\"3.5\" width=\"10\" height=\"17\" rx=\"5\"/><path d=\"M12 7.6v3\"/>");
        LINES.put("block", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M6.1 6.1l11.8 11.8\"/>");
        LINES.put("reels", "<rect x=\"4\" y=\"4\" width=\"16\" height=\"16\" rx=\"4.6\"/><path d=\"M10.4 9.1l4.6 2.9-4.6 2.9z\"/>");
        LINES.put("stories", "<circle cx=\"12\" cy=\"12\" r=\"8.4\" stroke-dasharray=\"3.4 2.3\"/><circle cx=\"12\" cy=\"12\" r=\"3.6\"/>");
        LINES.put("calendar", "<rect x=\"4\" y=\"5.6\" width=\"16\" height=\"14.4\" rx=\"3.2\"/><path d=\"M4 10.2h16M8.5 3.6v3.6M15.5 3.6v3.6\"/>");
        LINES.put("sun", "<circle cx=\"12\" cy=\"12\" r=\"3.8\"/><path d=\"M12 3.5v2M12 18.5v2M3.5 12h2M18.5 12h2M6 6l1.4 1.4M16.6 16.6L18 18M6 18l1.4-1.4M16.6 7.4L18 6\"/>");
        LINES.put("sunrise", "<path d=\"M3.5 18h17M7.4 18a4.6 4.6 0 0 1 9.2 0M12 5v4M9.8 7l2.2-2.2L14.2 7M5.2 12.4l1.5 1M18.8 12.4l-1.5 1\"/>");
        LINES.put("moon", "<path d=\"M19.4 14.6A7.8 7.8 0 0 1 9.4 4.6a7.8 7.8 0 1 0 10 10z\"/>");
        LINES.put("clock", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M12 7.6V12l3 2\"/>");
        LINES.put("message", "<path d=\"M5.2 5.4h13.6a1.7 1.7 0 0 1 1.7 1.7v8.3a1.7 1.7 0 0 1-1.7 1.7h-8.4l-4.6 3.4v-3.4h-.6a1.7 1.7 0 0 1-1.7-1.7V7.1a1.7 1.7 0 0 1 1.7-1.7z\"/>");
        LINES.put("layers", "<path d=\"M12 4.2l8.2 4.3-8.2 4.3-8.2-4.3z\"/><path d=\"M3.8 12.4l8.2 4.3 8.2-4.3\"/><path d=\"M3.8 16.2l8.2 4.3 8.2-4.3\"/>");
        LINES.put("shrink", "<rect x=\"6\" y=\"14.2\" width=\"12\" height=\"5.6\" rx=\"2.8\"/><path d=\"M12 3.6v6.6M9.2 7.6l2.8 2.8 2.8-2.8\"/>");
        LINES.put("size", "<rect x=\"3.6\" y=\"10.4\" width=\"16.8\" height=\"8.6\" rx=\"4.3\" stroke-dasharray=\"2.6 2\"/><rect x=\"7.6\" y=\"12.8\" width=\"8.8\" height=\"3.8\" rx=\"1.9\"/>");
        LINES.put("video", "<rect x=\"3.4\" y=\"6.4\" width=\"12.4\" height=\"11.2\" rx=\"3\"/><path d=\"M15.8 10.6l4.8-2.8v8.4l-4.8-2.8\"/>");
        LINES.put("megaphone", "<path d=\"M4 10v4h3.2l7.3 4.6V5.4L7.2 10z\"/><path d=\"M17.6 9.4a3.6 3.6 0 0 1 0 5.2\"/>");
        LINES.put("grid", "<rect x=\"4\" y=\"4\" width=\"6.8\" height=\"6.8\" rx=\"2\"/><rect x=\"13.2\" y=\"4\" width=\"6.8\" height=\"6.8\" rx=\"2\"/>"
                + "<rect x=\"4\" y=\"13.2\" width=\"6.8\" height=\"6.8\" rx=\"2\"/><rect x=\"13.2\" y=\"13.2\" width=\"6.8\" height=\"6.8\" rx=\"2\"/>");
        LINES.put("blur", "<path d=\"M12 3.6c3.2 4 6 7.4 6 10.4a6 6 0 0 1-12 0c0-3 2.8-6.4 6-10.4z\"/><path d=\"M9.3 14.2a2.8 2.8 0 0 0 2.7 2.8\"/>");
        LINES.put("frost", "<path d=\"M12 3.2v17.6M4.4 7.6l15.2 8.8M4.4 16.4l15.2-8.8M9.6 4.6L12 6.6l2.4-2M9.6 19.4l2.4-2 2.4 2\"/>");
        LINES.put("restart", "<path d=\"M18.5 12a6.5 6.5 0 1 1-2-4.7\"/><path d=\"M17.3 3.6v4h-4\"/>");
        LINES.put("reset", "<path d=\"M5.5 12a6.5 6.5 0 1 0 2-4.7\"/><path d=\"M6.7 3.6v4h4\"/>");
        LINES.put("news", "<rect x=\"4.5\" y=\"5\" width=\"15\" height=\"14\" rx=\"3\"/><path d=\"M8 9.5h8M8 13h8M8 16.2h5\"/>");
        LINES.put("shield", "<path d=\"M12 3.2l7 2.7v5.5c0 4.5-3 8-7 9.9-4-1.9-7-5.4-7-9.9V5.9z\"/><path d=\"M8.9 12.1l2.2 2.2 4.1-4.4\"/>");
        LINES.put("warning", "<path d=\"M12 4.2l8.6 15H3.4z\"/><path d=\"M12 10v4\"/><circle cx=\"12\" cy=\"16.9\" r=\".9\" fill=\"1\"/>");
        LINES.put("timer", "<circle cx=\"12\" cy=\"13\" r=\"7.6\"/><path d=\"M12 9.2V13M9.6 2.8h4.8\"/>");
        LINES.put("plus", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M12 8.4v7.2M8.4 12h7.2\"/>");
        LINES.put("sparkle", "<path d=\"M12 3.6l1.9 5.2 5.3 1.9-5.3 1.9L12 17.8l-1.9-5.2-5.3-1.9 5.3-1.9z\"/><path d=\"M18.6 15.4v4.4M16.4 17.6h4.4\"/>");
        LINES.put("palette", "<path d=\"M12 3.6a8.4 8.4 0 0 0 0 16.8c1.2 0 1.8-.8 1.8-1.7 0-1.2-1-1.6-1-2.6 0-1 .8-1.7 1.8-1.7h2.1a3.7 3.7 0 0 0 3.7-3.7c0-4-3.8-7.1-8.4-7.1z\"/>"
                + "<circle cx=\"7.8\" cy=\"11.4\" r=\"1.1\" fill=\"1\"/><circle cx=\"10.6\" cy=\"7.8\" r=\"1.1\" fill=\"1\"/><circle cx=\"15\" cy=\"8.2\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("eye", "<path d=\"M2.5 12s3.5-6.5 9.5-6.5S21.5 12 21.5 12s-3.5 6.5-9.5 6.5S2.5 12 2.5 12z\"/><circle cx=\"12\" cy=\"12\" r=\"2.8\"/>");
        LINES.put("touch", "<path d=\"M9.6 11.4V5.8a1.6 1.6 0 0 1 3.2 0v5l4.4.9c1.2.3 2 1.4 1.8 2.6l-.7 4.4a2.4 2.4 0 0 1-2.4 2h-4.4a2.6 2.6 0 0 1-2.1-1l-3.2-4.2a1.5 1.5 0 0 1 2.2-2z\"/>");
        LINES.put("download", "<path d=\"M12 4v10.4M7.8 10.4L12 14.6l4.2-4.2M5 19.6h14\"/>");
        LINES.put("text", "<path d=\"M5 6.4V5h14v1.4M12 5v14M9.4 19h5.2\"/>");
        LINES.put("tabs", "<rect x=\"3.6\" y=\"14\" width=\"16.8\" height=\"6\" rx=\"3\"/><path d=\"M5 5h14M5 9h9\"/>");
        LINES.put("glass", "<rect x=\"3.5\" y=\"7\" width=\"17\" height=\"10\" rx=\"5\"/><path d=\"M7.5 10.5c1-1 2.2-1.4 3.5-1.4\"/>");
        LINES.put("community", "<circle cx=\"9\" cy=\"9\" r=\"3\"/><circle cx=\"16.5\" cy=\"10\" r=\"2.4\"/>"
                + "<path d=\"M3.5 19c.8-2.8 2.9-4.3 5.5-4.3s4.7 1.5 5.5 4.3M15 14.6c2.6-.3 4.6 1.2 5.3 3.8\"/>");
        LINES.put("dot", "<circle cx=\"12\" cy=\"12\" r=\"4.6\"/>");
        // More for the setting rows (LineIcons picks one per setting).
        LINES.put("create", "<rect x=\"4\" y=\"4\" width=\"16\" height=\"16\" rx=\"4.6\"/><path d=\"M12 8.4v7.2M8.4 12h7.2\"/>");
        LINES.put("send", "<path d=\"M20.4 3.8L3.8 10.4l7 2.8 2.8 7z\"/><path d=\"M20.4 3.8l-9.6 9.4\"/>");
        LINES.put("heart", "<path d=\"M12 19.6c-3.8-2.4-7.8-5.6-7.8-9.6a4 4 0 0 1 7.8-1.4 4 4 0 0 1 7.8 1.4c0 4-4 7.2-7.8 9.6z\"/>");
        LINES.put("rotate", "<path d=\"M4.8 12a7.2 7.2 0 0 1 12.4-5M19.2 12a7.2 7.2 0 0 1-12.4 5\"/><path d=\"M17.6 3.4v3.8h-3.8M6.4 20.6v-3.8h3.8\"/>");
        LINES.put("hourglass", "<path d=\"M7 3.6h10M7 20.4h10\"/><path d=\"M8.2 3.6c0 4.4 3.8 5.4 3.8 8.4s-3.8 4-3.8 8.4M15.8 3.6c0 4.4-3.8 5.4-3.8 8.4s3.8 4 3.8 8.4\"/>");
        LINES.put("pill", "<rect x=\"3.4\" y=\"7.6\" width=\"17.2\" height=\"8.8\" rx=\"4.4\"/><rect x=\"6.2\" y=\"10\" width=\"6.4\" height=\"4\" rx=\"2\"/>");
        LINES.put("type", "<path d=\"M5.4 6.4h13.2M12 6.4v12.2M9.4 18.6h5.2\"/>");
        LINES.put("buttons", "<circle cx=\"7.4\" cy=\"12\" r=\"3.8\"/><circle cx=\"16.6\" cy=\"12\" r=\"3.8\"/>");
        LINES.put("vibrate", "<rect x=\"8\" y=\"4\" width=\"8\" height=\"16\" rx=\"2.4\"/><path d=\"M4.6 9v6M19.4 9v6\"/>");
        LINES.put("share", "<path d=\"M12 14.4V4.2M8.4 7.6L12 4l3.6 3.6\"/><path d=\"M7.4 11H6.2a1.8 1.8 0 0 0-1.8 1.8v5.4A1.8 1.8 0 0 0 6.2 20h11.6a1.8 1.8 0 0 0 1.8-1.8v-5.4a1.8 1.8 0 0 0-1.8-1.8h-1.2\"/>");
        LINES.put("comment", "<path d=\"M12 4.2a7.8 7.8 0 0 0-6.7 11.8L4.2 19.8l3.9-1.1A7.8 7.8 0 1 0 12 4.2z\"/>");
        LINES.put("light", "<path d=\"M9.4 17.4h5.2M10.2 20.4h3.6\"/><path d=\"M12 3.6a5.6 5.6 0 0 0-3.3 10.1c.5.4.8 1 .8 1.7v.6h5v-.6c0-.7.3-1.3.8-1.7A5.6 5.6 0 0 0 12 3.6z\"/>");
        LINES.put("person", "<circle cx=\"12\" cy=\"8.6\" r=\"3.8\"/><path d=\"M4.8 20a7.2 7.2 0 0 1 14.4 0\"/>");
        LINES.put("bolt", "<path d=\"M13.2 3.4L5.8 13.2h5.4l-.6 7.4 7.6-9.8h-5.4z\"/>");
        LINES.put("expand", "<path d=\"M4.6 9V4.6H9M15 4.6h4.4V9M19.4 15v4.4H15M9 19.4H4.6V15\"/>");
        LINES.put("ring", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><circle cx=\"12\" cy=\"12\" r=\"5.4\" stroke-dasharray=\"1.6 2.2\"/>");
        LINES.put("contrast", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M12 3.6v16.8M12 7.4l4.8-2.4M12 11.6l7.8-3M12 15.8l7.4-2\"/>");
        LINES.put("margin", "<path d=\"M4 5v14M20 5v14\"/><rect x=\"7.4\" y=\"9\" width=\"9.2\" height=\"6\" rx=\"3\"/>");
        LINES.put("gap", "<rect x=\"4.6\" y=\"5.2\" width=\"14.8\" height=\"7.6\" rx=\"3.8\"/><path d=\"M4 19h16M12 13.8v3.4\"/>");
        LINES.put("corner", "<path d=\"M5 19.4v-7.8a6.6 6.6 0 0 1 6.6-6.6h7.8\"/>");
        LINES.put("tune", "<path d=\"M4.4 7.6h8.4M16.8 7.6h2.8M4.4 16.4h2.8M11.2 16.4h8.4\"/><circle cx=\"14.8\" cy=\"7.6\" r=\"2\"/><circle cx=\"9.2\" cy=\"16.4\" r=\"2\"/>");
        LINES.put("hand", "<path d=\"M9 12.2V5.8a1.5 1.5 0 0 1 3 0v5.4M12 11V4.6a1.5 1.5 0 0 1 3 0v6.6M15 11.2V6.4a1.5 1.5 0 0 1 3 0v7.4a6.4 6.4 0 0 1-6.4 6.4h-.6a6 6 0 0 1-4.6-2.2l-2.6-3.6a1.5 1.5 0 0 1 2.3-1.9L9 14.6\"/>");
        LINES.put("play", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M10.4 9.1l4.6 2.9-4.6 2.9z\"/>");
        LINES.put("snow", "<path d=\"M12 3.2v17.6M4.4 7.6l15.2 8.8M4.4 16.4l15.2-8.8\"/>");
        // Community's privacy: what's sent and kept, and why.
        LINES.put("nocam", "<rect x=\"4\" y=\"4\" width=\"16\" height=\"16\" rx=\"4.4\"/><circle cx=\"12\" cy=\"12\" r=\"3.6\"/><path d=\"M3.5 3.5l17 17\"/>");
        LINES.put("cloud", "<path d=\"M7.2 18.5h9.6a4 4 0 0 0 .7-7.94A5.8 5.8 0 0 0 6.4 11.2a3.7 3.7 0 0 0 .8 7.3z\"/>");
        LINES.put("code", "<path d=\"M8.5 7.5L4 12l4.5 4.5M15.5 7.5L20 12l-4.5 4.5M13.4 5.5l-2.8 13\"/>");
        LINES.put("hash", "<path d=\"M9.6 4L8 20M16 4l-1.6 16M4.8 9.2h15M4.2 14.8h15\"/>");
        LINES.put("lock", "<rect x=\"5\" y=\"10.5\" width=\"14\" height=\"10\" rx=\"2.8\"/><path d=\"M8.4 10.5V8a3.6 3.6 0 0 1 7.2 0v2.5\"/>");
        LINES.put("mail", "<rect x=\"3.5\" y=\"5.8\" width=\"17\" height=\"12.4\" rx=\"3\"/><path d=\"M4.6 7.4l7.4 5.4 7.4-5.4\"/>");
        LINES.put("server", "<rect x=\"4\" y=\"4.2\" width=\"16\" height=\"6.6\" rx=\"2.2\"/><rect x=\"4\" y=\"13.2\" width=\"16\" height=\"6.6\" rx=\"2.2\"/><path d=\"M7.6 7.5h.01M7.6 16.5h.01\"/>");
        LINES.put("list", "<path d=\"M9 6.5h11M9 12h11M9 17.5h11M4.6 6.5h.01M4.6 12h.01M4.6 17.5h.01\"/>");
        LINES.put("at", "<circle cx=\"12\" cy=\"12\" r=\"3.6\"/><path d=\"M15.6 12v1.4a2.6 2.6 0 0 0 5.2 0V12a8.8 8.8 0 1 0-3.5 7\"/>");
        LINES.put("trash", "<path d=\"M4.5 7h15M9.5 7V4.8h5V7M6.6 7l.9 12.4h9l.9-12.4\"/>");
        LINES.put("link", "<path d=\"M10.2 13.8a4 4 0 0 0 5.6 0l3-3a4 4 0 0 0-5.6-5.6l-1 1M13.8 10.2a4 4 0 0 0-5.6 0l-3 3a4 4 0 0 0 5.6 5.6l1-1\"/>");
        LINES.put("external", "<path d=\"M14 4.5h5.5V10M19.2 4.8l-8 8M17.5 13.5v5a1.5 1.5 0 0 1-1.5 1.5H6a1.5 1.5 0 0 1-1.5-1.5V8A1.5 1.5 0 0 1 6 6.5h5\"/>");
        LINES.put("stop", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M6.2 6.2l11.6 11.6\"/>");
        LINES.put("tick", "<path d=\"M5 12.5l4.5 4.5L19 7.5\"/>");
        // Bug reports.
        LINES.put("bug", "<path d=\"M12 7.2c-2.8 0-4.8 2.3-4.8 5.3v2.4c0 2.9 2.1 5.1 4.8 5.1s4.8-2.2 4.8-5.1v-2.4c0-3-2-5.3-4.8-5.3z\"/>"
                + "<path d=\"M12 11v9M9.6 4.6l1.2 2.2M14.4 4.6l-1.2 2.2M4.2 10.4l3 1.4M3.8 15h3.4M4.8 19.6l2.6-2"
                + "M19.8 10.4l-3 1.4M20.2 15h-3.4M19.2 19.6l-2.6-2\"/>");
        LINES.put("globe", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M3.8 12h16.4M12 3.6c2.3 2.4 3.4 5.2 3.4 8.4"
                + "s-1.1 6-3.4 8.4M12 3.6C9.7 6 8.6 8.8 8.6 12s1.1 6 3.4 8.4\"/>");
        LINES.put("image", "<rect x=\"3.5\" y=\"4.5\" width=\"17\" height=\"15\" rx=\"3\"/><circle cx=\"9\" cy=\"10\" r=\"1.8\"/>"
                + "<path d=\"M4 17l5-4.6 4 3.4 3-2.4 4.4 3.6\"/>");
        LINES.put("phone", "<rect x=\"6.5\" y=\"2.8\" width=\"11\" height=\"18.4\" rx=\"2.6\"/><path d=\"M10.6 18h2.8\"/>");
        LINES.put("nouser", "<circle cx=\"12\" cy=\"8.6\" r=\"3.6\"/><path d=\"M5 20a7 7 0 0 1 14 0\"/><path d=\"M4 4l16 16\"/>");
        LINES.put("leave", "<path d=\"M14 4.5h3.5A1.5 1.5 0 0 1 19 6v12a1.5 1.5 0 0 1-1.5 1.5H14\"/><path d=\"M10 8l-4 4 4 4M6 12h9\"/>");
        LINES.put("octocat", "<path d=\"M9 19c-4 1.3-4-2-5.5-2.5M14.5 21v-3.2c0-1 .1-1.4-.5-2 2.8-.3 5.5-1.4 5.5-6"
                + "a4.7 4.7 0 0 0-1.3-3.3 4.3 4.3 0 0 0-.1-3.3s-1-.3-3.4 1.3a11.7 11.7 0 0 0-6.2 0C6.1 2.9 5.1 3.2 5.1 3.2"
                + "a4.3 4.3 0 0 0-.1 3.3 4.7 4.7 0 0 0-1.3 3.3c0 4.6 2.7 5.7 5.5 6-.6.6-.6 1.2-.5 2V21\"/>");
    }

    // endregion

    // region API

    /** A patch's colored icon, {@code sizeDp} square. */
    public static Drawable tile(Icons.Glyph glyph, int color, float density, float sizeDp) {
        return new Tile(glyph, color, density, Math.round(sizeDp * density));
    }

    /** A patch's colored icon. */
    public static Drawable tile(PatchSettings patch, float density, float sizeDp) {
        return tile(patch.glyph, patch.color, density, sizeDp);
    }

    /**
     * A thin line icon in {@code color}, {@code sizeDp} square, {@code stroke} wide on the 24
     * unit grid (1.7 for rows, 2 to 2.2 for buttons). Null for a kind it doesn't know.
     */
    public static Drawable line(String kind, int color, float density, float sizeDp, float stroke) {
        if (!LINES.containsKey(kind)) return null;
        return new Line(kind, color, Math.round(sizeDp * density), stroke);
    }

    public static Drawable line(String kind, int color, float density, float sizeDp) {
        return line(kind, color, density, sizeDp, 1.7f);
    }

    /**
     * The line icon that fits a setting best: {@link LineIcons#forSetting}, so a setting shows the
     * same icon wherever it's listed.
     */
    public static String kindFor(Setting setting) {
        // One choice per setting, the same in search and on its page.
        return LineIcons.forSetting(setting);
    }

    // endregion

    // region Drawing

    /** One shape of an icon: what it is, and how it's painted. */
    private static final class Shape {
        Path path;
        /** For tiles: 'W', 'w' or 'C'; 0 for none. */
        char fill, stroke;
        float strokeWidth = 2f, strokeOpacity = 1f;
        DashPathEffect dash;
        /** For line icons: filled with the icon's color rather than stroked. */
        boolean solid;
    }

    private static final Pattern ELEMENT = Pattern.compile("<(path|circle|rect)\\s([^>]*?)/>");
    private static final Pattern ATTR = Pattern.compile("([a-zA-Z-]+)=\"([^\"]*)\"");
    private static final Map<String, List<Shape>> PARSED = new HashMap<>();

    private static synchronized List<Shape> shapes(String key, String svg) {
        List<Shape> cached = PARSED.get(key);
        if (cached != null) return cached;
        List<Shape> list = new ArrayList<>();
        Matcher m = ELEMENT.matcher(svg);
        while (m.find()) {
            Map<String, String> a = new HashMap<>();
            Matcher am = ATTR.matcher(m.group(2));
            while (am.find()) a.put(am.group(1), am.group(2));
            Shape s = new Shape();
            switch (m.group(1)) {
                case "circle":
                    s.path = new Path();
                    s.path.addCircle(f(a, "cx"), f(a, "cy"), f(a, "r"), Path.Direction.CW);
                    break;
                case "rect": {
                    s.path = new Path();
                    float x = f(a, "x"), y = f(a, "y"), rx = f(a, "rx");
                    s.path.addRoundRect(new RectF(x, y, x + f(a, "width"), y + f(a, "height")), rx, rx, Path.Direction.CW);
                    break;
                }
                default:
                    s.path = SvgPath.parse(a.get("d"));
                    break;
            }
            String fill = a.get("fill"), stroke = a.get("stroke");
            s.fill = fill != null && !fill.isEmpty() ? fill.charAt(0) : 0;
            s.stroke = stroke != null && !stroke.isEmpty() ? stroke.charAt(0) : 0;
            s.solid = "1".equals(fill);
            if (a.containsKey("stroke-width")) s.strokeWidth = f(a, "stroke-width");
            if (a.containsKey("stroke-opacity")) s.strokeOpacity = f(a, "stroke-opacity");
            if (a.containsKey("stroke-dasharray")) {
                String[] parts = a.get("stroke-dasharray").trim().split("\\s+");
                float[] dash = new float[parts.length];
                for (int i = 0; i < parts.length; i++) dash[i] = Float.parseFloat(parts[i]);
                s.dash = new DashPathEffect(dash, 0f);
            }
            list.add(s);
        }
        PARSED.put(key, list);
        return list;
    }

    private static float f(Map<String, String> a, String name) {
        String v = a.get(name);
        return v == null ? 0f : Float.parseFloat(v);
    }

    static int lighten(int color, float t) {
        int r = Color.red(color), g = Color.green(color), b = Color.blue(color);
        return Color.rgb(Math.round(r + (255 - r) * t), Math.round(g + (255 - g) * t), Math.round(b + (255 - b) * t));
    }

    /** A patch's icon: the soft squircle with its two-tone white shape. */
    private static final class Tile extends Drawable {
        private final Icons.Glyph glyph;
        private final int color, size;
        private final float density;
        private final List<Shape> shapes;
        private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path squircle = new Path(), light = new Path(), shade = new Path();
        private final RectF rect = new RectF();
        private int alpha = 255;
        private int builtFor = -1;

        Tile(Icons.Glyph glyph, int color, float density, int size) {
            this.glyph = glyph;
            this.color = color;
            this.density = density;
            this.size = size;
            String svg = TILES.get(glyph);
            this.shapes = shapes("tile:" + glyph, svg != null ? svg : TILES.get(Icons.Glyph.PATCH));
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
        }

        private void build(Rect b) {
            float s = Math.min(b.width(), b.height());
            if (Math.round(s) == builtFor) return;
            builtFor = Math.round(s);
            rect.set(0, 0, s, s);
            float r = s * 0.3f;
            squircle.reset();
            squircle.addRoundRect(rect, r, r, Path.Direction.CW);
            // Light falls from a soft tint at the top to the color: the CSS 170deg gradient.
            double a = Math.toRadians(170);
            float dx = (float) Math.sin(a), dy = (float) -Math.cos(a);
            float len = s * (Math.abs(dx) + Math.abs(dy)) / 2f;
            fill.setShader(new LinearGradient(s / 2 - dx * len, s / 2 - dy * len, s / 2 + dx * len, s / 2 + dy * len,
                    new int[]{lighten(color, 0.28f), color, color}, new float[]{0f, 0.7f, 1f}, Shader.TileMode.CLAMP));
            // A thin light along the top edge and a faint shade along the bottom, inside the shape.
            Path moved = new Path();
            squircle.offset(0, Math.max(1f, density), moved);
            light.reset();
            light.op(squircle, moved, Path.Op.DIFFERENCE);
            squircle.offset(0, -1.2f * density, moved);
            shade.reset();
            shade.op(squircle, moved, Path.Op.DIFFERENCE);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            build(b);
            float s = Math.min(b.width(), b.height());
            int save = canvas.save();
            canvas.translate(b.left + (b.width() - s) / 2f, b.top + (b.height() - s) / 2f);
            fill.setAlpha(alpha);
            canvas.drawPath(squircle, fill);
            ink.setShader(null);
            ink.setStyle(Paint.Style.FILL);
            ink.setColor(Color.WHITE);
            ink.setAlpha(Math.round(alpha * 0.35f));
            canvas.drawPath(light, ink);
            ink.setColor(Color.BLACK);
            ink.setAlpha(Math.round(alpha * 0.07f));
            canvas.drawPath(shade, ink);

            float g = s * 0.68f;
            canvas.translate((s - g) / 2f, (s - g) / 2f);
            canvas.scale(g / 24f, g / 24f);
            for (Shape shape : shapes) {
                if (shape.fill != 0) {
                    ink.setStyle(Paint.Style.FILL);
                    setInk(shape.fill, 1f);
                    canvas.drawPath(shape.path, ink);
                }
                if (shape.stroke != 0) {
                    ink.setStyle(Paint.Style.STROKE);
                    ink.setStrokeWidth(shape.strokeWidth);
                    setInk(shape.stroke, shape.strokeOpacity);
                    canvas.drawPath(shape.path, ink);
                }
            }
            canvas.restoreToCount(save);
        }

        private void setInk(char kind, float opacity) {
            int c = kind == 'C' ? color : Color.WHITE;
            float a = kind == 'w' ? 0.52f : 1f;
            ink.setColor(c);
            ink.setAlpha(Math.round(alpha * a * opacity));
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            this.alpha = alpha;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public ConstantState getConstantState() {
            return new ConstantState() {
                @Override
                public Drawable newDrawable() {
                    return new Tile(glyph, color, density, size);
                }

                @Override
                public int getChangingConfigurations() {
                    return 0;
                }
            };
        }
    }

    /** A thin line icon. */
    private static final class Line extends Drawable {
        private final String kind;
        private final int color, size;
        private final float stroke;
        private final List<Shape> shapes;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Line(String kind, int color, int size, float stroke) {
            this.kind = kind;
            this.color = color;
            this.size = size;
            this.stroke = stroke;
            this.shapes = shapes("line:" + kind, LINES.get(kind));
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float s = Math.min(b.width(), b.height());
            int save = canvas.save();
            canvas.translate(b.left + (b.width() - s) / 2f, b.top + (b.height() - s) / 2f);
            canvas.scale(s / 24f, s / 24f);
            for (Shape shape : shapes) {
                paint.setStyle(shape.solid ? Paint.Style.FILL : Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setPathEffect(shape.dash);
                canvas.drawPath(shape.path, paint);
            }
            canvas.restoreToCount(save);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(Math.round(Color.alpha(color) * alpha / 255f));
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public ConstantState getConstantState() {
            return new ConstantState() {
                @Override
                public Drawable newDrawable() {
                    return new Line(kind, color, size, stroke);
                }

                @Override
                public int getChangingConfigurations() {
                    return 0;
                }
            };
        }
    }

    // endregion

    // region SVG path data

    /** Reads SVG path data (M L H V C S Q T A Z, absolute and relative) into a {@link Path}. */
    static final class SvgPath {
        private final String d;
        private int i;

        private SvgPath(String d) {
            this.d = d;
        }

        static Path parse(String d) {
            Path path = new Path();
            if (d != null) new SvgPath(d).run(path);
            return path;
        }

        private void skip() {
            while (i < d.length()) {
                char c = d.charAt(i);
                if (c == ' ' || c == ',' || c == '\n' || c == '\t') i++;
                else break;
            }
        }

        private float num() {
            skip();
            int start = i;
            if (i < d.length() && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
            boolean dot = false, exp = false;
            while (i < d.length()) {
                char c = d.charAt(i);
                if (c >= '0' && c <= '9') {
                    i++;
                } else if (c == '.' && !dot && !exp) {
                    dot = true;
                    i++;
                } else if ((c == 'e' || c == 'E') && !exp) {
                    exp = true;
                    i++;
                    if (i < d.length() && (d.charAt(i) == '-' || d.charAt(i) == '+')) i++;
                } else {
                    break;
                }
            }
            return Float.parseFloat(d.substring(start, i));
        }

        private boolean flag() {
            skip();
            return d.charAt(i++) == '1';
        }

        private void run(Path p) {
            float x = 0, y = 0, sx = 0, sy = 0, cx = 0, cy = 0;
            char cmd = 0, last = 0;
            while (true) {
                skip();
                if (i >= d.length()) break;
                char c = d.charAt(i);
                if (Character.isLetter(c) && c != 'e' && c != 'E') {
                    cmd = c;
                    i++;
                } else if (cmd == 'M') {
                    cmd = 'L';
                } else if (cmd == 'm') {
                    cmd = 'l';
                }
                boolean rel = Character.isLowerCase(cmd);
                float ox = rel ? x : 0, oy = rel ? y : 0;
                switch (Character.toUpperCase(cmd)) {
                    case 'M':
                        x = ox + num();
                        y = oy + num();
                        p.moveTo(x, y);
                        sx = x;
                        sy = y;
                        break;
                    case 'L':
                        x = ox + num();
                        y = oy + num();
                        p.lineTo(x, y);
                        break;
                    case 'H':
                        x = ox + num();
                        p.lineTo(x, y);
                        break;
                    case 'V':
                        y = (rel ? y : 0) + num();
                        p.lineTo(x, y);
                        break;
                    case 'C': {
                        float x1 = ox + num(), y1 = oy + num(), x2 = ox + num(), y2 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.cubicTo(x1, y1, x2, y2, x, y);
                        cx = x2;
                        cy = y2;
                        break;
                    }
                    case 'S': {
                        boolean smooth = last == 'C' || last == 'S';
                        float x1 = smooth ? 2 * x - cx : x, y1 = smooth ? 2 * y - cy : y;
                        float x2 = ox + num(), y2 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.cubicTo(x1, y1, x2, y2, x, y);
                        cx = x2;
                        cy = y2;
                        break;
                    }
                    case 'Q': {
                        float x1 = ox + num(), y1 = oy + num();
                        x = ox + num();
                        y = oy + num();
                        p.quadTo(x1, y1, x, y);
                        cx = x1;
                        cy = y1;
                        break;
                    }
                    case 'T': {
                        boolean smooth = last == 'Q' || last == 'T';
                        float x1 = smooth ? 2 * x - cx : x, y1 = smooth ? 2 * y - cy : y;
                        x = ox + num();
                        y = oy + num();
                        p.quadTo(x1, y1, x, y);
                        cx = x1;
                        cy = y1;
                        break;
                    }
                    case 'A': {
                        float rx = num(), ry = num(), rot = num();
                        boolean large = flag(), sweep = flag();
                        float nx = ox + num(), ny = oy + num();
                        arc(p, x, y, nx, ny, rx, ry, rot, large, sweep);
                        x = nx;
                        y = ny;
                        break;
                    }
                    case 'Z':
                        p.close();
                        x = sx;
                        y = sy;
                        break;
                    default:
                        return;
                }
                last = Character.toUpperCase(cmd);
            }
        }

        /** An SVG elliptical arc as cubic curves (SVG spec, appendix F.6). */
        private static void arc(Path p, float x0, float y0, float x, float y, float rx, float ry, float angle,
                                boolean large, boolean sweep) {
            if (rx == 0 || ry == 0) {
                p.lineTo(x, y);
                return;
            }
            rx = Math.abs(rx);
            ry = Math.abs(ry);
            double phi = Math.toRadians(angle);
            double cos = Math.cos(phi), sin = Math.sin(phi);
            double dx = (x0 - x) / 2.0, dy = (y0 - y) / 2.0;
            double x1 = cos * dx + sin * dy, y1 = -sin * dx + cos * dy;
            double l = (x1 * x1) / (rx * rx) + (y1 * y1) / (ry * ry);
            if (l > 1) {
                rx *= Math.sqrt(l);
                ry *= Math.sqrt(l);
            }
            double num = rx * rx * ry * ry - rx * rx * y1 * y1 - ry * ry * x1 * x1;
            double den = rx * rx * y1 * y1 + ry * ry * x1 * x1;
            double k = Math.sqrt(Math.max(0, num / den)) * (large == sweep ? -1 : 1);
            double cxp = k * rx * y1 / ry, cyp = -k * ry * x1 / rx;
            double cx = cos * cxp - sin * cyp + (x0 + x) / 2.0, cy = sin * cxp + cos * cyp + (y0 + y) / 2.0;
            double t1 = Math.atan2((y1 - cyp) / ry, (x1 - cxp) / rx);
            double t2 = Math.atan2((-y1 - cyp) / ry, (-x1 - cxp) / rx);
            double dt = t2 - t1;
            if (sweep && dt < 0) dt += 2 * Math.PI;
            else if (!sweep && dt > 0) dt -= 2 * Math.PI;
            int segments = (int) Math.ceil(Math.abs(dt) / (Math.PI / 2) - 1e-6);
            if (segments < 1) segments = 1;
            double step = dt / segments;
            double alpha = 4.0 / 3.0 * Math.tan(step / 4);
            double t = t1;
            for (int s = 0; s < segments; s++) {
                double c1 = Math.cos(t), s1 = Math.sin(t), c2 = Math.cos(t + step), s2 = Math.sin(t + step);
                double ex1 = c1 - alpha * s1, ey1 = s1 + alpha * c1;
                double ex2 = c2 + alpha * s2, ey2 = s2 - alpha * c2;
                p.cubicTo((float) (cx + rx * (cos * ex1) - ry * (sin * ey1)), (float) (cy + rx * (sin * ex1) + ry * (cos * ey1)),
                        (float) (cx + rx * (cos * ex2) - ry * (sin * ey2)), (float) (cy + rx * (sin * ex2) + ry * (cos * ey2)),
                        (float) (cx + rx * (cos * c2) - ry * (sin * s2)), (float) (cy + rx * (sin * c2) + ry * (cos * s2)));
                t += step;
            }
        }
    }

    // endregion
}
