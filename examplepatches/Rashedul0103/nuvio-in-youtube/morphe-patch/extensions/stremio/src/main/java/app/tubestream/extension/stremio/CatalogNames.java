package app.tubestream.extension.stremio;

import java.util.Locale;

/** Readable names for catalogs that only come with an internal id. Plain Java. */
final class CatalogNames {
    private CatalogNames() {}

    /** "streaming_netflix_originals_series" becomes "Netflix Originals". */
    static String fromId(String catalogId) {
        if (catalogId == null) return "";
        StringBuilder out = new StringBuilder();
        String[] words = catalogId.split("[._:\\-\\s]+");
        for (int i = 0; i < words.length; i++) {
            String w = words[i].toLowerCase(Locale.US);
            if (w.isEmpty() || (i == 0 && words.length > 1 && (w.equals("streaming") || w.equals("collection")))) continue;
            if (i == words.length - 1 && i > 0
                    && (w.equals("series") || w.equals("movie") || w.equals("movies"))) continue;
            if (out.length() > 0) out.append(' ');
            if (w.equals("tv") || w.equals("tmdb") || w.equals("imdb")) out.append(w.toUpperCase(Locale.US));
            else out.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return out.toString();
    }
}
