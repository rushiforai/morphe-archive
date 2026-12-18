package app.packpatches.extension.deliveries;

import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class ColisPrivePatch {
    // The history cells now carry a headers attribute, which the app's parser does not expect.
    private static final Pattern HISTORY_CELL = Pattern.compile("<td class=\"tdText\"[^>]+>");

    private ColisPrivePatch() {
    }

    public static String detailPage(String html) {
        return html == null ? null : HISTORY_CELL.matcher(html).replaceAll("<td class=\"tdText\">");
    }
}
