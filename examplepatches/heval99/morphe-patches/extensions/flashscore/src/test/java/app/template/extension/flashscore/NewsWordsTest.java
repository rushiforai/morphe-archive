package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import org.junit.After;
import org.junit.Test;

import app.template.extension.hevalcontrols.SettingsOn;

public class NewsWordsTest {
    private static final List<Object> NEWS = Collections.unmodifiableList(new ArrayList<Object>(Arrays.asList(
            "Transfer news: who moves in January", "Arsenal win again", "Transfers are closed", "VAR: what went wrong")));

    @After
    public void stop() {
        SettingsOn.reset();
    }

    private static void words(String... words) {
        SettingsOn.start(NewsWords.FEATURE_ID, new HashSet<>(Arrays.asList(words)));
    }

    @Test
    public void onlyHeadlinesWithAWholeWordGo() {
        words("transfer", "VAR");
        assertEquals(Arrays.<Object>asList("Arsenal win again", "Transfers are closed"), NewsWords.keep(NEWS));
        assertEquals("the app's list stays complete", 4, NEWS.size());
        words("arsenal win", "january", "closed", "wrong");
        assertEquals(Collections.emptyList(), NewsWords.keep(NEWS));
    }

    @Test
    public void nothingToHideGivesTheSameList() {
        assertSame("settings not started", NEWS, NewsWords.keep(NEWS));
        words();
        assertSame(NEWS, NewsWords.keep(NEWS));
        words("tennis");
        assertSame(NEWS, NewsWords.keep(NEWS));
        assertNull(NewsWords.keep(null));
        List<Object> untitled = Arrays.asList(null, 5);
        assertSame("an article without a title stays", untitled, NewsWords.keep(untitled));
    }
}
