package io.github.wunderwungiel.patches.eduvulcan.runtime;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/** Maps the links returned in authorized message details for the app's existing external URL launcher. */
public final class AttachmentReader {
    /** Shown instead of a link that must not be opened. */
    private static final String PORTAL = "https://eduvulcan.pl/";
    /** Browsers escape these themselves, so the portal may contain them. */
    private static final String UNESCAPED = " \"<>\\^`{|}";

    private AttachmentReader() { }

    public static JsonArray links(JsonArray rows) {
        JsonArray answer = new JsonArray();
        for (JsonElement item : rows) {
            JsonObject row = item.getAsJsonObject();
            String name = text(row, "nazwaPliku");
            if (name.trim().isEmpty()) name = "Załącznik";
            // An attachment is an external web link in both clients. Never pass a local file, intent or embedded
            // credentials to the launcher. No portal cookies or verification headers accompany these links.
            String link = escape(text(row, "url"));
            if (!allowed(link)) {
                name += " (otwórz na eduvulcan.pl)";
                link = PORTAL;
            }
            JsonObject attachment = new JsonObject();
            attachment.addProperty("Name", name);
            attachment.addProperty("Link", link);
            answer.add(attachment);
        }
        return answer;
    }

    private static boolean allowed(String link) {
        try {
            URI uri = new URI(link);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getRawUserInfo() == null &&
                (uri.getPort() == -1 || uri.getPort() == 443);
        } catch (URISyntaxException ex) {
            return false;
        }
    }

    private static String escape(String link) {
        StringBuilder text = new StringBuilder();
        for (char c : link.trim().toCharArray()) {
            if (UNESCAPED.indexOf(c) < 0) text.append(c);
            else text.append(String.format(Locale.ROOT, "%%%02X", (int) c));
        }
        return text.toString();
    }

    private static String text(JsonObject row, String name) {
        JsonElement value = row.get(name);
        return value == null || !value.isJsonPrimitive() ? "" : value.getAsString();
    }
}
