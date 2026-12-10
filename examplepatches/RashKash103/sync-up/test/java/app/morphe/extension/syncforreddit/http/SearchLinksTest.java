package app.morphe.extension.syncforreddit.http;

import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.search.SearchLinks;

/**
 * Offline checks for what the search panel takes for an address.
 *
 * <p>Anything taken for one is opened rather than searched for, so the cost of a wrong yes is a
 * search the reader cannot run. That is why a host alone needs a common ending, and why words
 * with a space in them are never an address however they begin.
 */
public final class SearchLinksTest {
    private static int checks;

    public static void main(String[] args) {
        // A whole address is handed over exactly as it was typed.
        same("https://www.reddit.com/r/pics/comments/abc123/title/",
                "https://www.reddit.com/r/pics/comments/abc123/title/");
        same("http://example.com/x", "http://example.com/x");
        same("  https://imgur.com/a/abc  ", "https://imgur.com/a/abc");

        // The latter half of a Reddit address, with or without its leading slash.
        same("r/pics", "https://www.reddit.com/r/pics");
        same("/r/pics", "https://www.reddit.com/r/pics");
        same("r/pics/comments/abc123", "https://www.reddit.com/r/pics/comments/abc123");
        same("r/pics/comments/abc123/_/def456",
                "https://www.reddit.com/r/pics/comments/abc123/_/def456");
        same("u/some-name", "https://www.reddit.com/u/some-name");
        same("user/some_name/submitted", "https://www.reddit.com/user/some_name/submitted");
        same("comments/abc123", "https://www.reddit.com/comments/abc123");
        same("r/pics/s/AbCdEf", "https://www.reddit.com/r/pics/s/AbCdEf");

        // An address without its scheme.
        same("reddit.com/r/pics", "https://reddit.com/r/pics");
        same("old.reddit.com", "https://old.reddit.com");
        same("redd.it/abc123", "https://redd.it/abc123");
        same("i.imgur.com/abc.jpeg", "https://i.imgur.com/abc.jpeg");
        same("x.com/someone", "https://x.com/someone");
        same("instagram.com/p/AbC-123/", "https://instagram.com/p/AbC-123/");
        same("example.org:8080/a?b=c", "https://example.org:8080/a?b=c");

        // Searches that must stay searches.
        String[] searches = {
                "pics", "cute cats", "r/pics cats", "node.js", "e.g.", "version 1.2",
                "r/", "r/a", "ftp://example.com", "how do I fix reddit.com", "", "   ",
        };
        for (String search : searches) {
            check(SearchLinks.linkFor(search) == null, "Took a search for an address: " + search);
        }
        check(SearchLinks.linkFor(null) == null, "Took nothing for an address");

        // What the row says, which is the address without its scheme or the www.
        check("Open reddit.com/r/pics".equals(
                SearchLinks.rowSays("open-url###https://www.reddit.com/r/pics/")),
                "The row does not say the address it opens");
        check("Open link".equals(SearchLinks.rowSays("pics")),
                "The row says something other than Sync's own words for a key it does not know");
        check(SearchLinks.rowSays("open-url###https://" + "a".repeat(100) + ".com")
                        .length() <= "Open ".length() + 60,
                "The row is not shortened");

        // The key the row is built with is Sync's own, carrying the whole address.
        check("open-url###https://www.reddit.com/r/pics".equals(SearchLinks.openRowFor("r/pics")),
                "The row's key does not carry the whole address");

        // On by default, before the reader has touched the switch.
        check(SearchLinks.isLink("r/pics", "https://"), "Not on before the switch is set");
        check("Open URL".equals(SearchLinks.buttonSays()), "The button is not reworded by default");

        // Turned off, every answer is Sync's own.
        SyncUpSettings.SET.put("sync_up_search_links", false);
        check(!SearchLinks.isLink("r/pics", "https://"), "A partial address is a link while off");
        check(SearchLinks.buttonSays() == null, "The button is reworded while off");
        check(SearchLinks.isLink("https://example.com/a", "https://"),
                "A whole address is not Sync's own Open link row while off");
        check(SearchLinks.buttonSays() == null, "The button is reworded for a whole address while off");
        check("open-url###https://example.com/a".equals(
                SearchLinks.openRowFor("https://example.com/a")),
                "The row's key is not Sync's own while off");
        check("Open link".equals(SearchLinks.rowSays("open-url###https://example.com/a")),
                "The row does not say Sync's own words while off");
        check(!SearchLinks.isLink("http://example.com/a", "https://"),
                "Took more than Sync's own https:// for a link while off");
        check(!SearchLinks.opened((android.content.Context) null, "r/pics"),
                "Opened something while off");

        // And on again.
        SyncUpSettings.SET.put("sync_up_search_links", true);
        check(SearchLinks.isLink("r/pics", "https://"), "Not on again once the switch is");
        check("Open URL".equals(SearchLinks.buttonSays()), "The button is not reworded once on");

        System.out.println("Passed " + checks + " search link checks.");
    }

    private static void same(String typed, String expected) {
        String found = SearchLinks.linkFor(typed);
        check(expected.equals(found), "Read " + typed + " as " + found + ", not " + expected);
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
