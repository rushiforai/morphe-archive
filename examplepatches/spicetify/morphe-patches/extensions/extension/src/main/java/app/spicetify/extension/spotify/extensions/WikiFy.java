package app.spicetify.extension.spotify.extensions;

import android.net.Uri;
import java.util.List;
import java.util.Locale;

/**
 * WikiFy: View Wiki in an artist's menu opens their Wikipedia page, in the phone's language. The
 * desktop one shows the page's text in a popup, on songs' menus too.
 */
final class WikiFy extends Port {
    static final String ID = "wikify";

    WikiFy() {
        super(ID, "rxri/spicetify-extensions/wikify/wikify.js", "WikiFy",
                "Opens an artist's Wikipedia page from the Spicetify item in their menu.");
    }

    @Override
    List<Action> artistActions(String uri) {
        return Links.opens(ID, uri, Links.ARTIST, "View Wiki",
                artist -> page(Locale.getDefault(), Links.name(artist)));
    }

    /** The article titled {@code name} in {@code locale}'s Wikipedia, or its search results when there's none. */
    static String page(Locale locale, String name) {
        // The language tag, since getLanguage() can give an old code such as iw for Hebrew.
        String language = locale.toLanguageTag().split("-")[0];
        return "https://" + language + ".wikipedia.org/wiki/Special:Search?go=Go&search=" + Uri.encode(name);
    }
}
