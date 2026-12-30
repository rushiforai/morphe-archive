package app.southstar21.extension.youtubemusic.settings;

import android.graphics.drawable.Drawable;

import app.southstar21.extension.shared.community.CommunityIcons;
import app.southstar21.extension.shared.settings.Dims;
import java.util.HashMap;
import java.util.Map;

import app.southstar21.extension.shared.settings.IconArt;
import app.southstar21.extension.shared.settings.Icons;

/**
 * The menu's icons, drawn from shapes on a 24 unit grid so they stay crisp at any size.
 * <ul>
 * <li>{@link #tile}: a patch's icon: a soft squircle that falls from a light tint
 * to the patch's color, with a chunky two-tone white shape on it, as in the Instagram patches'
 * menu. No glass, so it costs a plain draw.</li>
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
        // YouTube Music's patches.
        TILES.put(Icons.Glyph.NO_ASK_MUSIC, "<path d=\"M11 2.8l2.2 6 6 2.2-6 2.2-2.2 6-2.2-6-6-2.2 6-2.2z\" fill=\"W\"/>"
                + "<circle cx=\"18.4\" cy=\"5.2\" r=\"2\" fill=\"w\"/>"
                + "<path d=\"M5.4 18.6L18.6 5.4\" stroke=\"C\" stroke-width=\"4.4\"/>"
                + "<path d=\"M5.4 18.6L18.6 5.4\" stroke=\"W\" stroke-width=\"2.2\"/>");
        TILES.put(Icons.Glyph.PLAYER, "<rect x=\"3.4\" y=\"2.8\" width=\"17.2\" height=\"13\" rx=\"4\" fill=\"w\"/>"
                + "<path d=\"M10.2 6.2l5 3.1-5 3.1z\" fill=\"W\"/>"
                + "<rect x=\"3.4\" y=\"18.4\" width=\"17.2\" height=\"2.8\" rx=\"1.4\" fill=\"w\"/>"
                + "<rect x=\"3.4\" y=\"18.4\" width=\"10\" height=\"2.8\" rx=\"1.4\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.BELL, "<path d=\"M12 2.8a6.3 6.3 0 0 0-6.3 6.3v3.7l-1.6 2.7c-.5.8.1 1.8 1 1.8h13.8c.9 0 1.5-1 1-1.8l-1.6-2.7V9.1A6.3 6.3 0 0 0 12 2.8z\" fill=\"W\"/>"
                + "<path d=\"M9.3 18.6a2.7 2.7 0 0 0 5.4 0z\" fill=\"w\"/>"
                + "<path d=\"M12.6 6.8v5.4\" stroke=\"C\" stroke-width=\"1.6\"/><circle cx=\"11.3\" cy=\"12.3\" r=\"1.5\" fill=\"C\"/>"
                + "<path d=\"M12.6 6.8l2.4.9\" stroke=\"C\" stroke-width=\"1.6\"/>");
        TILES.put(Icons.Glyph.HOME, "<rect x=\"2.6\" y=\"2.6\" width=\"18.8\" height=\"9\" rx=\"3.4\" fill=\"w\"/>"
                + "<path d=\"M12 5.4l7.6 6.2v8a1.4 1.4 0 0 1-1.4 1.4h-3.8v-5.2H9.6V21H5.8a1.4 1.4 0 0 1-1.4-1.4v-8z\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.SHELVES, "<rect x=\"3.2\" y=\"3.2\" width=\"17.6\" height=\"4.6\" rx=\"2.3\" fill=\"W\"/>"
                + "<rect x=\"3.2\" y=\"9.7\" width=\"17.6\" height=\"4.6\" rx=\"2.3\" fill=\"w\"/>"
                + "<rect x=\"3.2\" y=\"16.2\" width=\"17.6\" height=\"4.6\" rx=\"2.3\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.LIBRARY, "<rect x=\"2.15\" y=\"3.6\" width=\"4\" height=\"16.8\" rx=\"1.5\" fill=\"W\"/>"
                + "<rect x=\"7.75\" y=\"3.6\" width=\"4\" height=\"16.8\" rx=\"1.5\" fill=\"w\"/>"
                + "<path d=\"M13.35 5.3l3.4-1a1.3 1.3 0 0 1 1.6.9l3.5 13.2a1.3 1.3 0 0 1-.9 1.6l-3.4 1a1.3 1.3 0 0 1-1.6-.9L13.7 6.9a1.3 1.3 0 0 1 .9-1.6z\" fill=\"W\"/>");
        TILES.put(Icons.Glyph.LIST_COVERS, "<rect x=\"2.8\" y=\"3\" width=\"8\" height=\"8\" rx=\"2.2\" fill=\"W\"/>"
                + "<rect x=\"2.8\" y=\"13\" width=\"8\" height=\"8\" rx=\"2.2\" fill=\"W\"/>"
                + "<rect x=\"13\" y=\"4.6\" width=\"8.2\" height=\"2.4\" rx=\"1.2\" fill=\"w\"/>"
                + "<rect x=\"13\" y=\"8.2\" width=\"5.6\" height=\"1.8\" rx=\".9\" fill=\"w\"/>"
                + "<rect x=\"13\" y=\"14.6\" width=\"8.2\" height=\"2.4\" rx=\"1.2\" fill=\"w\"/>"
                + "<rect x=\"13\" y=\"18.2\" width=\"5.6\" height=\"1.8\" rx=\".9\" fill=\"w\"/>");
        TILES.put(Icons.Glyph.LOGO, "<circle cx=\"8.6\" cy=\"12\" r=\"6.2\" fill=\"W\"/>"
                + "<path d=\"M7 9.2l4.6 2.8L7 14.8z\" fill=\"C\"/>"
                + "<rect x=\"16.4\" y=\"8.6\" width=\"5.4\" height=\"2.6\" rx=\"1.3\" fill=\"w\"/>"
                + "<rect x=\"16.4\" y=\"13\" width=\"3.8\" height=\"2.2\" rx=\"1.1\" fill=\"w\"/>");
        // The rest, in the same style.
        TILES.put(Icons.Glyph.PATCH, "<rect x=\"3.4\" y=\"3.4\" width=\"17.2\" height=\"17.2\" rx=\"5.6\" fill=\"w\"/>"
                + "<path d=\"M12 7.6v8.8M7.6 12h8.8\" stroke=\"W\" stroke-width=\"3\"/>");
        TILES.put(Icons.Glyph.SHIELD, "<path d=\"M12 2.6l7.3 2.8v5.8c0 4.7-3.1 8.4-7.3 10.3-4.2-1.9-7.3-5.6-7.3-10.3V5.4z\" fill=\"W\"/>"
                + "<path d=\"M8.7 12.1l2.3 2.3 4.3-4.6\" stroke=\"C\" stroke-width=\"2.2\"/>");
        TILES.put(Icons.Glyph.RESTART, "<circle cx=\"12\" cy=\"12\" r=\"9\" fill=\"w\"/>"
                + "<path d=\"M16.6 12a4.6 4.6 0 1 1-1.4-3.3\" stroke=\"W\" stroke-width=\"2.6\"/>"
                + "<path d=\"M16.4 5.6v3.4H13\" stroke=\"W\" stroke-width=\"2.6\"/>");
        TILES.put(Icons.Glyph.RESET, "<circle cx=\"12\" cy=\"12\" r=\"9\" fill=\"w\"/>"
                + "<path d=\"M7.4 12a4.6 4.6 0 1 0 1.4-3.3\" stroke=\"W\" stroke-width=\"2.6\"/>"
                + "<path d=\"M7.6 5.6v3.4H11\" stroke=\"W\" stroke-width=\"2.6\"/>");

        // Thin line icons, stroked.
        LINES.put("back", "<path d=\"M15 4l-8 8 8 8\"/>");
        LINES.put("chev", "<path d=\"M9 5l7 7-7 7\"/>");
        // The menu's language: its row, and the tick on the chosen one.
        LINES.put("globe", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M3.8 12h16.4M12 3.6c2.3 2.4 3.4 5.2 3.4 8.4"
                + "s-1.1 6-3.4 8.4M12 3.6C9.7 6 8.6 8.8 8.6 12s1.1 6 3.4 8.4\"/>");
        LINES.put("tick", "<path d=\"M5 12.5l4.5 4.5L19 7.5\"/>");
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
        LINES.put("bold", "<path d=\"M7.6 5.2h5.1a3.3 3.3 0 010 6.6H7.6zM7.6 11.8h5.9a3.5 3.5 0 010 7H7.6z\"/>");
        LINES.put("seekbar", "<path d=\"M3.6 12h4.2M14.2 12h6.2\"/><circle cx=\"11\" cy=\"12\" r=\"3.2\"/>");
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
        LINES.put("info", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M12 11.2v5\"/>"
                + "<circle cx=\"12\" cy=\"8\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("code", "<path d=\"M8.4 7.4L3.8 12l4.6 4.6M15.6 7.4l4.6 4.6-4.6 4.6\"/>");
        LINES.put("copy", "<rect x=\"8.4\" y=\"8.4\" width=\"11.2\" height=\"11.2\" rx=\"3\"/>"
                + "<path d=\"M15.6 5.6a2 2 0 0 0-2-1.2H7a2.6 2.6 0 0 0-2.6 2.6v6.6a2 2 0 0 0 1.2 2\"/>");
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
        // YouTube Music's settings.
        // The full player: a screen with its album art and seek bar.
        LINES.put("playerbg", "<rect x=\"5.6\" y=\"2.8\" width=\"12.8\" height=\"18.4\" rx=\"3\"/><rect x=\"8.6\" y=\"6\" width=\"6.8\" height=\"6.8\" rx=\"1.4\"/><path d=\"M8.6 16.2h6.8\"/>");
        LINES.put("queue", "<path d=\"M4 6.4h12M4 10.8h12M4 15.2h7\"/><path d=\"M15.4 13.6l4.8 3-4.8 3z\"/>");
        LINES.put("lyrics", "<path d=\"M4.4 6h15.2M4.4 10.4h15.2M4.4 14.8h8\"/><path d=\"M17.6 13v5.4\"/><circle cx=\"15.9\" cy=\"18.6\" r=\"1.7\"/>");
        LINES.put("dislike", "<path d=\"M9.8 14.6l-.9 4.1a1.7 1.7 0 0 0 1.7 2.1h.3l4.2-6.2V4.4H7.7a2 2 0 0 0-2 1.6l-1.3 6.4a1.8 1.8 0 0 0 1.8 2.2z\"/><path d=\"M15.1 4.4h4.1v10.2h-4.1\"/>");
        LINES.put("rain", "<path d=\"M7.4 14.6a4 4 0 0 1-.4-8 5.2 5.2 0 0 1 10 1.2 3.4 3.4 0 0 1 .2 6.8z\"/><path d=\"M8.6 17.4l-.8 2.2M12.2 17.4l-.8 2.2M15.8 17.4l-.8 2.2\"/>");
        LINES.put("lock", "<rect x=\"5\" y=\"10.4\" width=\"14\" height=\"9.8\" rx=\"2.6\"/><path d=\"M8.2 10.4V8a3.8 3.8 0 0 1 7.6 0v2.4\"/>");
        LINES.put("image", "<rect x=\"3.8\" y=\"4.6\" width=\"16.4\" height=\"14.8\" rx=\"3.4\"/><circle cx=\"9\" cy=\"9.8\" r=\"1.7\"/><path d=\"M4.4 17.2l4.8-4.4 3.4 3 2.8-2.4 4.4 3.8\"/>");
        LINES.put("like", "<path d=\"M9.8 9.4l-.9-4.1a1.7 1.7 0 0 1 1.7-2.1h.3l4.2 6.2v10.2H7.7a2 2 0 0 1-2-1.6l-1.3-6.4a1.8 1.8 0 0 1 1.8-2.2z\"/><path d=\"M15.1 19.6h4.1V9.4h-4.1\"/>");
        LINES.put("save", "<path d=\"M4.4 6h12M4.4 10.4h12M4.4 14.8h7\"/><path d=\"M17.2 13.2v6.4M14 16.4h6.4\"/>");
        LINES.put("handle", "<path d=\"M5 8.6h14M5 12h14M5 15.4h14\"/>");
        LINES.put("mix", "<path d=\"M4 7h3c3.4 0 4.8 10 8.6 10H20M4 17h3c1.4 0 2.4-1.6 3.2-3.6M13.6 10.6c.8-2 1.8-3.6 3.2-3.6H20\"/><path d=\"M17.6 4.6L20 7l-2.4 2.4M17.6 14.6L20 17l-2.4 2.4\"/>");
        LINES.put("order", "<path d=\"M8 4.6v14.8M4.8 7.8L8 4.6l3.2 3.2M16 19.4V4.6M12.8 16.2l3.2 3.2 3.2-3.2\"/>");
        LINES.put("seek", "<path d=\"M4.4 6.6L9.8 12l-5.4 5.4M11.8 6.6l5.4 5.4-5.4 5.4M19.8 6.4v11.2\"/>");
        LINES.put("fadein", "<path d=\"M3.8 19h16.4M4.8 18c6.6-.8 10.6-5.2 14.4-12.4\"/>");
        LINES.put("fadeout", "<path d=\"M3.8 19h16.4M4.8 5.6C8.6 12.8 12.6 17.2 19.2 18\"/>");
        LINES.put("volume", "<path d=\"M4 9.6v4.8h3.4l5 4V5.6l-5 4z\"/><path d=\"M15.6 9.2a4 4 0 0 1 0 5.6M18.2 6.8a7.4 7.4 0 0 1 0 10.4\"/>");
        LINES.put("repeat", "<path d=\"M5 11V9.6A2.6 2.6 0 0 1 7.6 7H19M16.4 4.4L19 7l-2.6 2.6M19 13v1.4a2.6 2.6 0 0 1-2.6 2.6H5M7.6 19.6L5 17l2.6-2.6\"/>");
        LINES.put("filter", "<path d=\"M4.4 5.2h15.2l-5.8 7.2v5.4l-3.6 1.8v-7.2z\"/>");
        LINES.put("list", "<rect x=\"3.8\" y=\"4.4\" width=\"6\" height=\"6\" rx=\"1.6\"/><rect x=\"3.8\" y=\"13.6\" width=\"6\" height=\"6\" rx=\"1.6\"/><path d=\"M13 7.4h7.2M13 16.6h7.2\"/>");
        LINES.put("shelf", "<rect x=\"3.8\" y=\"4.2\" width=\"16.4\" height=\"6.4\" rx=\"2.2\"/><rect x=\"3.8\" y=\"13.4\" width=\"16.4\" height=\"6.4\" rx=\"2.2\"/>");
        LINES.put("hue", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><circle cx=\"12\" cy=\"7.6\" r=\"1.6\"/><circle cx=\"8.2\" cy=\"14.2\" r=\"1.6\"/><circle cx=\"15.8\" cy=\"14.2\" r=\"1.6\"/>");
        LINES.put("buttonrow", "<circle cx=\"5.2\" cy=\"12\" r=\"2.6\"/><circle cx=\"12\" cy=\"12\" r=\"2.6\"/><circle cx=\"18.8\" cy=\"12\" r=\"2.6\"/>");
        LINES.put("artsize", "<rect x=\"7.4\" y=\"7.4\" width=\"9.2\" height=\"9.2\" rx=\"2.2\"/><path d=\"M3.8 8V3.8H8M16 3.8h4.2V8M20.2 16v4.2H16M8 20.2H3.8V16\"/>");
    }

    // endregion

    // region API

    /** A patch's colored icon, {@code sizeDp} square. */
    public static Drawable tile(Icons.Glyph glyph, int color, float density, float sizeDp) {
        return tileOf(glyph, color, density, Dims.dp(density, sizeDp));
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
        if (!LINES.containsKey(kind)) return CommunityIcons.line(kind, color, density, sizeDp, stroke);
        // The icons that point turn around when the menu is laid out right to left.
        boolean mirrors = "back".equals(kind) || "chev".equals(kind);
        return IconArt.line("line:" + kind, LINES.get(kind), color, Dims.dp(density, sizeDp), stroke, mirrors);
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

    /** A patch's tile; a glyph without a shape of its own gets the plain patch shape. */
    private static Drawable tileOf(Icons.Glyph glyph, int color, float density, int size) {
        String svg = TILES.get(glyph);
        return IconArt.tile("tile:" + glyph, svg != null ? svg : TILES.get(Icons.Glyph.PATCH), color, density, size);
    }

    // endregion
}
