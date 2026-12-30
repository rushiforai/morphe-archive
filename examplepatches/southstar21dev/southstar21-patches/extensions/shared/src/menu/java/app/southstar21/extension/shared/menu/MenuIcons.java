package app.southstar21.extension.shared.menu;

import android.graphics.drawable.Drawable;

import java.util.HashMap;
import java.util.Map;

import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.CommunityIcons;
import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.IconArt;

/** The menu's thin line icons, drawn from shapes on a 24 unit grid so they stay sharp at any size. */
public final class MenuIcons {
    private static final Map<String, String> LINES = new HashMap<>();

    static {
        LINES.put("back", "<path d=\"M15 4l-8 8 8 8\"/>");
        LINES.put("globe", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M3.8 12h16.4M12 3.6c2.3 2.4 3.4 5.2 3.4 8.4"
                + "s-1.1 6-3.4 8.4M12 3.6C9.7 6 8.6 8.8 8.6 12s1.1 6 3.4 8.4\"/>");
        LINES.put("tick", "<path d=\"M5 12.5l4.5 4.5L19 7.5\"/>");
        LINES.put("close", "<path d=\"M6 6l12 12M18 6L6 18\"/>");
        LINES.put("search", "<circle cx=\"11\" cy=\"11\" r=\"6\"/><path d=\"M16 16l4 4\"/>");
        LINES.put("help", "<circle cx=\"12\" cy=\"12\" r=\"8.5\"/><path d=\"M9.6 9.6a2.5 2.5 0 1 1 3.4 2.3c-.7.3-1 .8-1 1.5v.4\"/>"
                + "<circle cx=\"12\" cy=\"16.8\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("restart", "<path d=\"M18.5 12a6.5 6.5 0 1 1-2-4.7\"/><path d=\"M17.3 3.6v4h-4\"/>");
        LINES.put("reset", "<path d=\"M5.5 12a6.5 6.5 0 1 0 2-4.7\"/><path d=\"M6.7 3.6v4h4\"/>");
        LINES.put("shield", "<path d=\"M12 3.2l7 2.7v5.5c0 4.5-3 8-7 9.9-4-1.9-7-5.4-7-9.9V5.9z\"/><path d=\"M8.9 12.1l2.2 2.2 4.1-4.4\"/>");
        LINES.put("warning", "<path d=\"M12 4.2l8.6 15H3.4z\"/><path d=\"M12 10v4\"/><circle cx=\"12\" cy=\"16.9\" r=\".9\" fill=\"1\"/>");
        LINES.put("palette", "<path d=\"M12 3.6a8.4 8.4 0 0 0 0 16.8c1.2 0 1.8-.8 1.8-1.7 0-1.2-1-1.6-1-2.6 0-1 .8-1.7 1.8-1.7h2.1a3.7 3.7 0 0 0 3.7-3.7c0-4-3.8-7.1-8.4-7.1z\"/>"
                + "<circle cx=\"7.8\" cy=\"11.4\" r=\"1.1\" fill=\"1\"/><circle cx=\"10.6\" cy=\"7.8\" r=\"1.1\" fill=\"1\"/><circle cx=\"15\" cy=\"8.2\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("vibrate", "<rect x=\"8\" y=\"4\" width=\"8\" height=\"16\" rx=\"2.4\"/><path d=\"M4.6 9v6M19.4 9v6\"/>");
        LINES.put("shrink", "<rect x=\"6\" y=\"14.2\" width=\"12\" height=\"5.6\" rx=\"2.8\"/><path d=\"M12 3.6v6.6M9.2 7.6l2.8 2.8 2.8-2.8\"/>");
        LINES.put("size", "<rect x=\"3.6\" y=\"10.4\" width=\"16.8\" height=\"8.6\" rx=\"4.3\" stroke-dasharray=\"2.6 2\"/><rect x=\"7.6\" y=\"12.8\" width=\"8.8\" height=\"3.8\" rx=\"1.9\"/>");
        LINES.put("frost", "<path d=\"M12 3.2v17.6M4.4 7.6l15.2 8.8M4.4 16.4l15.2-8.8M9.6 4.6L12 6.6l2.4-2M9.6 19.4l2.4-2 2.4 2\"/>");
        LINES.put("ring", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><circle cx=\"12\" cy=\"12\" r=\"5.4\" stroke-dasharray=\"1.6 2.2\"/>");
        LINES.put("glass", "<rect x=\"3.5\" y=\"7\" width=\"17\" height=\"10\" rx=\"5\"/><path d=\"M7.5 10.5c1-1 2.2-1.4 3.5-1.4\"/>");
        LINES.put("tabs", "<rect x=\"3.6\" y=\"14\" width=\"16.8\" height=\"6\" rx=\"3\"/><path d=\"M5 5h14M5 9h9\"/>");
        LINES.put("tune", "<path d=\"M4.4 7.6h8.4M16.8 7.6h2.8M4.4 16.4h2.8M11.2 16.4h8.4\"/><circle cx=\"14.8\" cy=\"7.6\" r=\"2\"/><circle cx=\"9.2\" cy=\"16.4\" r=\"2\"/>");
        LINES.put("light", "<path d=\"M9.4 17.4h5.2M10.2 20.4h3.6\"/><path d=\"M12 3.6a5.6 5.6 0 0 0-3.3 10.1c.5.4.8 1 .8 1.7v.6h5v-.6c0-.7.3-1.3.8-1.7A5.6 5.6 0 0 0 12 3.6z\"/>");
        LINES.put("gap", "<rect x=\"4.6\" y=\"5.2\" width=\"14.8\" height=\"7.6\" rx=\"3.8\"/><path d=\"M4 19h16M12 13.8v3.4\"/>");
        LINES.put("corner", "<path d=\"M5 19.4v-7.8a6.6 6.6 0 0 1 6.6-6.6h7.8\"/>");
        LINES.put("margin", "<path d=\"M4 5v14M20 5v14\"/><rect x=\"7.4\" y=\"9\" width=\"9.2\" height=\"6\" rx=\"3\"/>");
        LINES.put("pill", "<rect x=\"3.4\" y=\"7.6\" width=\"17.2\" height=\"8.8\" rx=\"4.4\"/><rect x=\"6.2\" y=\"10\" width=\"6.4\" height=\"4\" rx=\"2\"/>");
        LINES.put("contrast", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M12 3.6v16.8M12 7.4l4.8-2.4M12 11.6l7.8-3M12 15.8l7.4-2\"/>");
        LINES.put("image", "<rect x=\"3.8\" y=\"4.6\" width=\"16.4\" height=\"14.8\" rx=\"3.4\"/><circle cx=\"9\" cy=\"9.8\" r=\"1.7\"/><path d=\"M4.4 17.2l4.8-4.4 3.4 3 2.8-2.4 4.4 3.8\"/>");
        LINES.put("touch", "<path d=\"M9.6 11.4V5.8a1.6 1.6 0 0 1 3.2 0v5l4.4.9c1.2.3 2 1.4 1.8 2.6l-.7 4.4a2.4 2.4 0 0 1-2.4 2h-4.4a2.6 2.6 0 0 1-2.1-1l-3.2-4.2a1.5 1.5 0 0 1 2.2-2z\"/>");
        LINES.put("expand", "<path d=\"M4.6 9V4.6H9M15 4.6h4.4V9M19.4 15v4.4H15M9 19.4H4.6V15\"/>");
        LINES.put("order", "<path d=\"M8 4.6v14.8M4.8 7.8L8 4.6l3.2 3.2M16 19.4V4.6M12.8 16.2l3.2 3.2 3.2-3.2\"/>");
        LINES.put("dot", "<circle cx=\"12\" cy=\"12\" r=\"4.6\"/>");
        LINES.put("sparkle", "<path d=\"M12 3.6l1.9 5.2 5.3 1.9-5.3 1.9L12 17.8l-1.9-5.2-5.3-1.9 5.3-1.9z\"/><path d=\"M18.6 15.4v4.4M16.4 17.6h4.4\"/>");
        LINES.put("send", "<path d=\"M20.4 3.8L3.8 10.4l7 2.8 2.8 7z\"/><path d=\"M20.4 3.8l-9.6 9.4\"/>");
        LINES.put("info", "<circle cx=\"12\" cy=\"12\" r=\"8.4\"/><path d=\"M12 11.2v5\"/>"
                + "<circle cx=\"12\" cy=\"8\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("code", "<path d=\"M8.4 7.4L3.8 12l4.6 4.6M15.6 7.4l4.6 4.6-4.6 4.6\"/>");
        LINES.put("copy", "<rect x=\"8.4\" y=\"8.4\" width=\"11.2\" height=\"11.2\" rx=\"3\"/>"
                + "<path d=\"M15.6 5.6a2 2 0 0 0-2-1.2H7a2.6 2.6 0 0 0-2.6 2.6v6.6a2 2 0 0 0 1.2 2\"/>");
        LINES.put("sliders", "<path d=\"M4 7h9.4M17.8 7H20M4 12h2.2M10.6 12H20M4 17h7.4M15.8 17H20\"/>"
                + "<circle cx=\"15.6\" cy=\"7\" r=\"2.2\"/><circle cx=\"8.4\" cy=\"12\" r=\"2.2\"/>"
                + "<circle cx=\"13.6\" cy=\"17\" r=\"2.2\"/>");
    }

    /** The bar's settings that have an icon of their own, in search. The rest get the look's. */
    private static final Map<String, String> BY_KEY = new HashMap<>();

    static {
        String[][] keys = {{"bar_on", "tabs"}, {"liquid_glass_shrink_on_scroll", "shrink"},
                {"liquid_glass_scroll_action", "shrink"}, {"liquid_glass_shrunk_size", "size"},
                {"liquid_glass_switch_after_glide", "touch"}, {"liquid_glass_haptics", "vibrate"},
                {"liquid_glass_frosted_edges", "frost"}, {"glass_look_edge_only", "ring"},
                {"liquid_glass_tint", "palette"}, {"liquid_glass_height", "size"},
                {"liquid_glass_side_margin", "margin"}, {"liquid_glass_bottom_gap", "gap"},
                {"liquid_glass_roundness", "corner"}, {"liquid_glass_shadow", "contrast"},
                {"liquid_glass_rim", "pill"}, {"liquid_glass_tilt_light", "light"},
                {"expressive_bar_colors", "palette"}};
        for (String[] key : keys) BY_KEY.put(key[0], key[1]);
    }

    private MenuIcons() {
    }

    /**
     * A line icon in {@code color}, {@code sizeDp} square, {@code stroke} wide on the 24 unit grid (1.7 for
     * rows, 2 to 2.2 for buttons). One it doesn't know is a dot.
     */
    static Drawable line(String kind, int color, float density, float sizeDp, float stroke) {
        Drawable shared = LINES.containsKey(kind) ? null : CommunityIcons.line(kind, color, density, sizeDp, stroke);
        if (shared != null) return shared;
        String name = LINES.containsKey(kind) ? kind : "dot";
        // The one that points turns around when the menu is laid out right to left.
        return IconArt.line("menu:" + name, LINES.get(name), color, Dims.dp(density, sizeDp), stroke, "back".equals(name));
    }

    static Drawable line(String kind, int color, float density, float sizeDp) {
        return line(kind, color, density, sizeDp, 1.7f);
    }

    static boolean knows(String kind) {
        return LINES.containsKey(kind);
    }

    static String of(Setting setting) {
        String kind = BY_KEY.get(setting.key);
        return kind != null ? kind : "tune";
    }
}
