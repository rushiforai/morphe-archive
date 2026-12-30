package app.southstar21.extension.shared.bar;

import android.graphics.drawable.Drawable;

import java.util.HashMap;
import java.util.Map;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.IconArt;

/** The line icons of the garages' categories, as SVG elements on a 24 unit grid. */
final class GarageIcons {
    private static final Map<String, String> LINES = new HashMap<>();

    static {
        LINES.put("grid", "<rect x=\"4\" y=\"4\" width=\"6.8\" height=\"6.8\" rx=\"2\"/><rect x=\"13.2\" y=\"4\" width=\"6.8\" height=\"6.8\" rx=\"2\"/>"
                + "<rect x=\"4\" y=\"13.2\" width=\"6.8\" height=\"6.8\" rx=\"2\"/><rect x=\"13.2\" y=\"13.2\" width=\"6.8\" height=\"6.8\" rx=\"2\"/>");
        LINES.put("glass", "<rect x=\"3.5\" y=\"7\" width=\"17\" height=\"10\" rx=\"5\"/><path d=\"M7.5 10.5c1-1 2.2-1.4 3.5-1.4\"/>");
        LINES.put("light", "<path d=\"M9.4 17.4h5.2M10.2 20.4h3.6\"/><path d=\"M12 3.6a5.6 5.6 0 0 0-3.3 10.1c.5.4.8 1 .8 1.7v.6h5v-.6c0-.7.3-1.3.8-1.7A5.6 5.6 0 0 0 12 3.6z\"/>");
        LINES.put("palette", "<path d=\"M12 3.6a8.4 8.4 0 0 0 0 16.8c1.2 0 1.8-.8 1.8-1.7 0-1.2-1-1.6-1-2.6 0-1 .8-1.7 1.8-1.7h2.1a3.7 3.7 0 0 0 3.7-3.7c0-4-3.8-7.1-8.4-7.1z\"/>"
                + "<circle cx=\"7.8\" cy=\"11.4\" r=\"1.1\" fill=\"1\"/><circle cx=\"10.6\" cy=\"7.8\" r=\"1.1\" fill=\"1\"/><circle cx=\"15\" cy=\"8.2\" r=\"1.1\" fill=\"1\"/>");
        LINES.put("corner", "<path d=\"M5 19.4v-7.8a6.6 6.6 0 0 1 6.6-6.6h7.8\"/>");
        LINES.put("pill", "<rect x=\"3.4\" y=\"7.6\" width=\"17.2\" height=\"8.8\" rx=\"4.4\"/><rect x=\"6.2\" y=\"10\" width=\"6.4\" height=\"4\" rx=\"2\"/>");
        LINES.put("touch", "<path d=\"M9.6 11.4V5.8a1.6 1.6 0 0 1 3.2 0v5l4.4.9c1.2.3 2 1.4 1.8 2.6l-.7 4.4a2.4 2.4 0 0 1-2.4 2h-4.4a2.6 2.6 0 0 1-2.1-1l-3.2-4.2a1.5 1.5 0 0 1 2.2-2z\"/>");
        LINES.put("tabs", "<rect x=\"3.6\" y=\"14\" width=\"16.8\" height=\"6\" rx=\"3\"/><path d=\"M5 5h14M5 9h9\"/>");
        LINES.put("resize", "<path d=\"M13.8 4.2h6v6M19.8 4.2l-6.6 6.6M10.2 19.8h-6v-6M4.2 19.8l6.6-6.6\"/>");
        LINES.put("bolt", "<path d=\"M13.2 3.4L5.8 13.2h5.4l-.6 7.4 7.6-9.8h-5.4z\"/>");
        LINES.put("note", "<path d=\"M9.4 17.2V5.4l9.4-1.9v11.6\"/><circle cx=\"6.9\" cy=\"17.2\" r=\"2.5\"/><circle cx=\"16.3\" cy=\"15.1\" r=\"2.5\"/>");
        LINES.put("edge", "<rect x=\"6\" y=\"3.2\" width=\"12\" height=\"17.6\" rx=\"3\"/><path d=\"M6 14.2h12M9 17.6h6\"/>");
        LINES.put("chev", "<path d=\"M9 5l7 7-7 7\"/>");
    }

    private GarageIcons() {
    }

    static Drawable line(String kind, int color, float density, float sizeDp, float stroke) {
        String svg = LINES.get(kind);
        return svg == null ? null : IconArt.line("line:" + kind, svg, color, Dims.dp(density, sizeDp), stroke, "chev".equals(kind));
    }
}
