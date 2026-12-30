package app.southstar21.extension.shared.community;

import android.graphics.drawable.Drawable;

import java.util.HashMap;
import java.util.Map;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.IconArt;
import app.southstar21.extension.shared.settings.Icons;

/** The icons of Community's pages, as SVG shapes: colored tiles and thin lines on a 24 unit grid. */
public final class CommunityIcons {
    /** "W" is solid white, "w" see-through white and "C" the tile's own color, for cut-outs. */
    private static final Map<Icons.Glyph, String> TILES = new HashMap<>();
    private static final Map<String, String> LINES = new HashMap<>();

    static {
        TILES.put(Icons.Glyph.PATCH, "<rect x=\"3.4\" y=\"3.4\" width=\"17.2\" height=\"17.2\" rx=\"5.6\" fill=\"w\"/>"
                + "<path d=\"M12 7.6v8.8M7.6 12h8.8\" stroke=\"W\" stroke-width=\"3\"/>");
        TILES.put(Icons.Glyph.GLASS, "<rect x=\"5\" y=\"2.8\" width=\"14\" height=\"18\" rx=\"3.6\" fill=\"w\"/>"
                + "<rect x=\"2.8\" y=\"13.4\" width=\"18.4\" height=\"6.8\" rx=\"3.4\" fill=\"W\"/>"
                + "<circle cx=\"7.6\" cy=\"16.8\" r=\"1.15\" fill=\"C\"/><circle cx=\"12\" cy=\"16.8\" r=\"1.15\" fill=\"C\"/>"
                + "<circle cx=\"16.4\" cy=\"16.8\" r=\"1.15\" fill=\"C\"/>");
        TILES.put(Icons.Glyph.SHIELD, "<path d=\"M12 2.6l7.3 2.8v5.8c0 4.7-3.1 8.4-7.3 10.3-4.2-1.9-7.3-5.6-7.3-10.3V5.4z\" fill=\"W\"/>"
                + "<path d=\"M8.7 12.1l2.3 2.3 4.3-4.6\" stroke=\"C\" stroke-width=\"2.2\"/>");
        TILES.put(Icons.Glyph.COMMUNITY, "<circle cx=\"15.6\" cy=\"8.4\" r=\"3.1\" fill=\"w\"/>"
                + "<path d=\"M10.4 19.2c.6-3.3 2.7-5.2 5.2-5.2s4.6 1.9 5.2 5.2z\" fill=\"w\"/>"
                + "<circle cx=\"8.8\" cy=\"9.4\" r=\"3.5\" fill=\"W\"/>"
                + "<path d=\"M2.8 20.6c.7-3.7 3.1-5.8 6-5.8s5.3 2.1 6 5.8z\" fill=\"W\"/>");
        // A chunky bug: a solid body, softer legs and feelers, a faint line down its back.
        TILES.put(Icons.Glyph.BUG, "<path d=\"M4 9.5l3 1.6M4 15h3M4.8 20l2.8-2.2M20 9.5l-3 1.6M20 15h-3M19.2 20l-2.8-2.2"
                + "M9.4 4.4l1.2 2M14.6 4.4l-1.2 2\" stroke=\"w\" stroke-width=\"2\"/>"
                + "<path d=\"M12 6.6c-2.9 0-5 2.4-5 5.6v2.6c0 3 2.2 5.4 5 5.4s5-2.4 5-5.4v-2.6c0-3.2-2.1-5.6-5-5.6z\" fill=\"W\"/>"
                + "<path d=\"M12 10v9.6\" stroke=\"C\" stroke-opacity=\".45\" stroke-width=\"1.4\"/>");

        TILES.put(Icons.Glyph.IDEA, "<path d=\"M9.2 18.2h5.6v1.4a1.4 1.4 0 0 1-1.4 1.4h-2.8a1.4 1.4 0 0 1-1.4-1.4z\" fill=\"w\"/>"
                + "<path d=\"M12 2.8a6.4 6.4 0 0 0-3.8 11.6c.6.5 1 1.2 1 2v.4h5.6v-.4c0-.8.4-1.5 1-2A6.4 6.4 0 0 0 12 2.8z\" fill=\"W\"/>"
                + "<path d=\"M12 16.6v-4.4M9.9 10.2l2.1 2 2.1-2\" stroke=\"C\" stroke-width=\"1.4\"/>");
        LINES.put("at", "<circle cx=\"12\" cy=\"12\" r=\"3.6\"/><path d=\"M15.6 12v1.4a2.6 2.6 0 0 0 5.2 0V12a8.8 8.8 0 1 0-3.5 7\"/>");
        LINES.put("back", "<path d=\"M15 4l-8 8 8 8\"/>");
        LINES.put("bug", "<path d=\"M12 7.2c-2.8 0-4.8 2.3-4.8 5.3v2.4c0 2.9 2.1 5.1 4.8 5.1s4.8-2.2 4.8-5.1v-2.4c0-3-2-5.3-4.8-5.3z\"/>"
                + "<path d=\"M12 11v9M9.6 4.6l1.2 2.2M14.4 4.6l-1.2 2.2M4.2 10.4l3 1.4M3.8 15h3.4M4.8 19.6l2.6-2"
                + "M19.8 10.4l-3 1.4M20.2 15h-3.4M19.2 19.6l-2.6-2\"/>");
        LINES.put("clock", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M12 7.6V12l3 2\"/>");
        LINES.put("cloud", "<path d=\"M7.2 18.5h9.6a4 4 0 0 0 .7-7.94A5.8 5.8 0 0 0 6.4 11.2a3.7 3.7 0 0 0 .8 7.3z\"/>");
        LINES.put("code", "<path d=\"M8.5 7.5L4 12l4.5 4.5M15.5 7.5L20 12l-4.5 4.5M13.4 5.5l-2.8 13\"/>");
        LINES.put("external", "<path d=\"M14 4.5h5.5V10M19.2 4.8l-8 8M17.5 13.5v5a1.5 1.5 0 0 1-1.5 1.5H6a1.5 1.5 0 0 1-1.5-1.5V8A1.5 1.5 0 0 1 6 6.5h5\"/>");
        LINES.put("eye", "<path d=\"M2.5 12s3.5-6.5 9.5-6.5S21.5 12 21.5 12s-3.5 6.5-9.5 6.5S2.5 12 2.5 12z\"/><circle cx=\"12\" cy=\"12\" r=\"2.8\"/>");
        LINES.put("globe", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M3.8 12h16.4M12 3.6c2.3 2.4 3.4 5.2 3.4 8.4"
                + "s-1.1 6-3.4 8.4M12 3.6C9.7 6 8.6 8.8 8.6 12s1.1 6 3.4 8.4\"/>");
        LINES.put("grid", "<rect x=\"4\" y=\"4\" width=\"6.8\" height=\"6.8\" rx=\"2\"/><rect x=\"13.2\" y=\"4\" width=\"6.8\" height=\"6.8\" rx=\"2\"/>"
                + "<rect x=\"4\" y=\"13.2\" width=\"6.8\" height=\"6.8\" rx=\"2\"/><rect x=\"13.2\" y=\"13.2\" width=\"6.8\" height=\"6.8\" rx=\"2\"/>");
        LINES.put("hash", "<path d=\"M9.6 4L8 20M16 4l-1.6 16M4.8 9.2h15M4.2 14.8h15\"/>");
        LINES.put("image", "<rect x=\"3.5\" y=\"4.5\" width=\"17\" height=\"15\" rx=\"3\"/><circle cx=\"9\" cy=\"10\" r=\"1.8\"/>"
                + "<path d=\"M4 17l5-4.6 4 3.4 3-2.4 4.4 3.6\"/>");
        LINES.put("leave", "<path d=\"M14 4.5h3.5A1.5 1.5 0 0 1 19 6v12a1.5 1.5 0 0 1-1.5 1.5H14\"/><path d=\"M10 8l-4 4 4 4M6 12h9\"/>");
        LINES.put("link", "<path d=\"M10.2 13.8a4 4 0 0 0 5.6 0l3-3a4 4 0 0 0-5.6-5.6l-1 1M13.8 10.2a4 4 0 0 0-5.6 0l-3 3a4 4 0 0 0 5.6 5.6l1-1\"/>");
        LINES.put("list", "<path d=\"M9 6.5h11M9 12h11M9 17.5h11M4.6 6.5h.01M4.6 12h.01M4.6 17.5h.01\"/>");
        LINES.put("lock", "<rect x=\"5\" y=\"10.5\" width=\"14\" height=\"10\" rx=\"2.8\"/><path d=\"M8.4 10.5V8a3.6 3.6 0 0 1 7.2 0v2.5\"/>");
        LINES.put("mail", "<rect x=\"3.5\" y=\"5.8\" width=\"17\" height=\"12.4\" rx=\"3\"/><path d=\"M4.6 7.4l7.4 5.4 7.4-5.4\"/>");
        LINES.put("nocam", "<rect x=\"4\" y=\"4\" width=\"16\" height=\"16\" rx=\"4.4\"/><circle cx=\"12\" cy=\"12\" r=\"3.6\"/><path d=\"M3.5 3.5l17 17\"/>");
        LINES.put("nouser", "<circle cx=\"12\" cy=\"8.6\" r=\"3.6\"/><path d=\"M5 20a7 7 0 0 1 14 0\"/><path d=\"M4 4l16 16\"/>");
        LINES.put("octocat", "<path d=\"M9 19c-4 1.3-4-2-5.5-2.5M14.5 21v-3.2c0-1 .1-1.4-.5-2 2.8-.3 5.5-1.4 5.5-6"
                + "a4.7 4.7 0 0 0-1.3-3.3 4.3 4.3 0 0 0-.1-3.3s-1-.3-3.4 1.3a11.7 11.7 0 0 0-6.2 0C6.1 2.9 5.1 3.2 5.1 3.2"
                + "a4.3 4.3 0 0 0-.1 3.3 4.7 4.7 0 0 0-1.3 3.3c0 4.6 2.7 5.7 5.5 6-.6.6-.6 1.2-.5 2V21\"/>");
        LINES.put("palette", "<path d=\"M12 3.6a8.4 8.4 0 0 0 0 16.8c1.2 0 1.8-.8 1.8-1.7 0-1.2-1-1.6-1-2.6 0-1 .8-1.7 1.8-1.7h2.1a3.7 3.7 0 0 0 3.7-3.7c0-4-3.8-7.1-8.4-7.1z\"/>"
                + "<circle cx=\"7.8\" cy=\"11.4\" r=\"1.1\" fill=\"1\"/><circle cx=\"10.6\" cy=\"7.8\" r=\"1.1\" fill=\"1\"/><circle cx=\"15\" cy=\"8.2\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("people", "<circle cx=\"9\" cy=\"8.8\" r=\"3.4\"/><path d=\"M2.8 19.6a6.2 6.2 0 0 1 12.4 0\"/>"
                + "<path d=\"M15.6 5.6a3.2 3.2 0 0 1 0 6.2M17.4 14.2a5.8 5.8 0 0 1 3.8 5.4\"/>");
        LINES.put("person", "<circle cx=\"12\" cy=\"8.6\" r=\"3.8\"/><path d=\"M4.8 20a7.2 7.2 0 0 1 14.4 0\"/>");
        LINES.put("phone", "<rect x=\"6.5\" y=\"2.8\" width=\"11\" height=\"18.4\" rx=\"2.6\"/><path d=\"M10.6 18h2.8\"/>");
        LINES.put("pulse", "<path d=\"M3 12.5h4l2.4-6.2 4.2 11.4 2.4-5.2H21\"/>");
        LINES.put("restart", "<path d=\"M18.5 12a6.5 6.5 0 1 1-2-4.7\"/><path d=\"M17.3 3.6v4h-4\"/>");
        LINES.put("send", "<path d=\"M20.4 3.8L3.8 10.4l7 2.8 2.8 7z\"/><path d=\"M20.4 3.8l-9.6 9.4\"/>");
        LINES.put("server", "<rect x=\"4\" y=\"4.2\" width=\"16\" height=\"6.6\" rx=\"2.2\"/><rect x=\"4\" y=\"13.2\" width=\"16\" height=\"6.6\" rx=\"2.2\"/><path d=\"M7.6 7.5h.01M7.6 16.5h.01\"/>");
        LINES.put("share", "<path d=\"M12 14.4V4.2M8.4 7.6L12 4l3.6 3.6\"/><path d=\"M7.4 11H6.2a1.8 1.8 0 0 0-1.8 1.8v5.4A1.8 1.8 0 0 0 6.2 20h11.6a1.8 1.8 0 0 0 1.8-1.8v-5.4a1.8 1.8 0 0 0-1.8-1.8h-1.2\"/>");
        LINES.put("shield", "<path d=\"M12 3.2l7 2.7v5.5c0 4.5-3 8-7 9.9-4-1.9-7-5.4-7-9.9V5.9z\"/><path d=\"M8.9 12.1l2.2 2.2 4.1-4.4\"/>");
        LINES.put("stop", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M6.2 6.2l11.6 11.6\"/>");
        LINES.put("tick", "<path d=\"M5 12.5l4.5 4.5L19 7.5\"/>");
        LINES.put("timer", "<circle cx=\"12\" cy=\"13\" r=\"7.6\"/><path d=\"M12 9.2V13M9.6 2.8h4.8\"/>");
        LINES.put("trash", "<path d=\"M4.5 7h15M9.5 7V4.8h5V7M6.6 7l.9 12.4h9l.9-12.4\"/>");
        LINES.put("tune", "<path d=\"M4.4 7.6h8.4M16.8 7.6h2.8M4.4 16.4h2.8M11.2 16.4h8.4\"/><circle cx=\"14.8\" cy=\"7.6\" r=\"2\"/><circle cx=\"9.2\" cy=\"16.4\" r=\"2\"/>");
        LINES.put("warning", "<path d=\"M12 4.2l8.6 15H3.4z\"/><path d=\"M12 10v4\"/><circle cx=\"12\" cy=\"16.9\" r=\".9\" fill=\"1\"/>");
        LINES.put("bulb", "<path d=\"M9.4 17.4h5.2M10.2 20.4h3.6\"/><path d=\"M12 3.6a5.6 5.6 0 0 0-3.3 10.1c.5.4.8 1 .8 1.7v.6h5v-.6"
                + "c0-.7.3-1.3.8-1.7A5.6 5.6 0 0 0 12 3.6z\"/>");
    }

    private CommunityIcons() {
    }

    /** A colored tile, {@code sizeDp} square. A glyph it doesn't have gets the plain patch shape. */
    public static Drawable tile(Icons.Glyph glyph, int color, float density, float sizeDp) {
        return IconArt.tile("community:" + glyph, shape(glyph), color, density, Dims.dp(density, sizeDp));
    }

    public static String shape(Icons.Glyph glyph) {
        String svg = TILES.get(glyph);
        return svg != null ? svg : TILES.get(Icons.Glyph.PATCH);
    }

    /** A thin line icon, {@code stroke} wide on the 24 unit grid. Null for a kind it doesn't know. */
    public static Drawable line(String kind, int color, float density, float sizeDp, float stroke) {
        if (!LINES.containsKey(kind)) return null;
        // The one that points turns around when the menu is laid out right to left.
        return IconArt.line("community:" + kind, LINES.get(kind), color, Dims.dp(density, sizeDp), stroke, "back".equals(kind));
    }

    public static Drawable line(String kind, int color, float density, float sizeDp) {
        return line(kind, color, density, sizeDp, 1.7f);
    }
}
