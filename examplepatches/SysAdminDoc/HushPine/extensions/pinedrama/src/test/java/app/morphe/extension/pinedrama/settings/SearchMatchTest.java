package app.morphe.extension.pinedrama.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

/** The settings search's matching, over a few plain rows rather than eleven built pages. */
public class SearchMatchTest {
    /** One row as the search sees it: a title and a summary, and the key that identifies it. */
    private static final class Fixture implements SearchMatch.Row {
        final String key;
        private final String searched;
        private final String title;
        private final String other;

        Fixture(String title, String summary, String key) {
            this(title, summary, key, "");
        }

        Fixture(String title, String summary, String key, String other) {
            this.key = key;
            this.searched = SearchText.normalize(title + " " + summary);
            this.title = SearchText.normalize(title);
            this.other = SearchText.normalize(other);
        }

        @Override public String searchedText() {
            return searched;
        }

        @Override public String titleText() {
            return title;
        }

        @Override public String otherNameText() {
            return other;
        }
    }

    private static final List<Fixture> ROWS = Arrays.asList(
            new Fixture("Photo filename", "Name saved photos after Download original photos.", "photo_filename"),
            new Fixture("Ghost mode", "Keep your views and typing to yourself.", "ghost_mode"),
            new Fixture("Hide verified accounts", "Hide posts from accounts with a badge.", "hide_verified"),
            new Fixture("Download original photos", "Save photos at full size.", "download_original_photos"),
            new Fixture("Hide counts", "Hide like and comment counts.", "hide_counts"),
            new Fixture("Comment search", "Search the comments under a video.", "comment_search"));

    /** The same page in German, each row answering to its English title too. */
    private static final List<Fixture> TRANSLATED = Arrays.asList(
            new Fixture("Kommentarsuche", "Durchsucht die Kommentare.", "comment_search", "Comment search"),
            new Fixture("Suche behalten", "Die Lupe bleibt.", "keep_search", "Keep the search button"),
            new Fixture("Posteingang", "Farben und Posteingangsarchiv.", "inbox", "Inbox"),
            new Fixture("Archiv ausblenden", "Die Zeile verschwindet.", "hide_archive", "Hide archive"));

    private static List<String> keys(String query) {
        return keys(ROWS, query);
    }

    private static List<String> keys(List<Fixture> rows, String query) {
        List<String> keys = new ArrayList<>();
        for (Fixture row : SearchMatch.rank(rows, query)) keys.add(row.key);
        return keys;
    }

    @Test public void aTitleOrASummaryMatchesWhateverTheCase() {
        assertEquals(Arrays.asList("ghost_mode"), keys("GHOST"));
        assertEquals("the summary is searched as well as the title",
                Arrays.asList("ghost_mode"), keys("Typing"));
        assertEquals("accents are folded the same way on both sides",
                Arrays.asList("ghost_mode"), keys("gHóst MODE"));
    }

    @Test public void wholeWordsComeFirstAndATitleHitBeatsASummaryHit() {
        // "original photos" is a whole word in both rows, but only one says it in its title.
        assertEquals(Arrays.asList("download_original_photos", "photo_filename"), keys("original photos"));
        // "counts" is a word in Hide counts and only part of a word in Hide verified accounts.
        assertEquals(Arrays.asList("hide_counts", "hide_verified"), keys("counts"));
        // Inside a word: in a title first, then in a summary.
        assertEquals(Arrays.asList("comment_search", "hide_counts"), keys("comm"));
    }

    @Test public void aNameThatIsntShownFindsItsRowAfterTheRowsThatShowTheQuery() {
        // "arch" sits in "search" and "archive" too, which none of these rows show.
        assertEquals(Arrays.asList("hide_archive", "inbox", "comment_search", "keep_search"),
                keys(TRANSLATED, "arch"));
        assertEquals("a whole word of the other name comes before a part of one",
                Arrays.asList("keep_search", "comment_search"),
                keys(Arrays.asList(
                        new Fixture("Kommentarsuche", "", "comment_search", "Comment searches"),
                        new Fixture("Suche behalten", "", "keep_search", "Keep the search button")), "search"));
        assertEquals("the other name alone still finds its row",
                Arrays.asList("hide_archive"), keys(TRANSLATED, "hide archive"));
    }

    @Test public void aTitleTypedWholeComesFirst() {
        List<Fixture> english = Arrays.asList(
                new Fixture("Use a default playback speed", "", "use_speed"),
                new Fixture("Default playback speed", "", "speed"));
        assertEquals(Arrays.asList("speed", "use_speed"), keys(english, "default playback speed"));
        List<Fixture> german = Arrays.asList(
                new Fixture("Standardgeschwindigkeit verwenden", "", "use_speed", "Use a default playback speed"),
                new Fixture("Standardgeschwindigkeit", "", "speed", "Default playback speed"));
        assertEquals("the English title typed whole", Arrays.asList("speed", "use_speed"),
                keys(german, "default playback speed"));
        assertEquals("a part of it stays in page order", Arrays.asList("use_speed", "speed"),
                keys(german, "playback speed"));
        assertEquals("a row that shows the word still comes before a whole name that isn't shown",
                Arrays.asList("inbox_colors", "inbox"),
                keys(Arrays.asList(
                        new Fixture("Posteingang", "", "inbox", "Inbox"),
                        new Fixture("Inboxfarben", "", "inbox_colors", "Message colors")), "inbox"));
    }

    @Test public void anEmptyQueryAndANonMatchFindNothing() {
        assertTrue("clearing the field should leave no results", keys("").isEmpty());
        assertTrue("punctuation alone folds to nothing", keys("???").isEmpty());
        assertTrue(keys("nothing could match this").isEmpty());
    }
}
