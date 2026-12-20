package app.tweakbox.extension.reddit;

import java.util.LinkedHashMap;
import java.util.Map;

/** Only fixed control roles and numeric state. Preserve a missed layout even after a successful rebind. */
final class ControlReport {
    private final Map<String, String> latest = new LinkedHashMap<>();
    private final Map<String, String> failures = new LinkedHashMap<>();

    static String state(boolean shown, boolean enabled, boolean clickable, boolean delegated,
                        int width, int height, int visibleWidth, int visibleHeight) {
        if (!shown) return "hidden";
        if (width <= 0 || height <= 0) return "empty";
        if (visibleWidth <= 0 || visibleHeight <= 0) return "clipped";
        if (!enabled) return "disabled";
        if (delegated) return "delegated";
        return clickable ? "ready" : "no-click";
    }

    void sample(String role, String state, String details) {
        String summary = state + " " + details;
        remember(latest, role, summary, 96);
        if ("empty".equals(state) || "no-click".equals(state)) remember(failures, role, summary, 24);
    }

    private static void remember(Map<String, String> rows, String role, String summary, int limit) {
        rows.remove(role);
        if (rows.size() == limit) rows.remove(rows.keySet().iterator().next());
        rows.put(role, summary);
    }

    String text() {
        StringBuilder out = new StringBuilder();
        if (!failures.isEmpty()) append(out, "Check these controls", failures);
        append(out, "Latest control samples in pixels", latest);
        return out.toString();
    }

    private static void append(StringBuilder out, String title, Map<String, String> rows) {
        out.append('\n').append(title).append('\n');
        for (Map.Entry<String, String> row : rows.entrySet()) {
            out.append(row.getKey()).append("  ").append(row.getValue()).append('\n');
        }
    }
}
