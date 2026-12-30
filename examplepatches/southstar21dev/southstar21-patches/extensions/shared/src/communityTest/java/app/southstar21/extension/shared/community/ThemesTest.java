package app.southstar21.extension.shared.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Whose themes are asked for and shown first, what the server says it takes, and links to a theme. */
public class ThemesTest {
    @Before
    public void app() {
        CommunityApp.init(new TestCommunity("reddit", "Reddit"));
    }

    @After
    public void none() {
        CommunityApp.init(null);
    }

    private static Api.Theme theme(String app, String month) {
        Api.Theme theme = new Api.Theme();
        theme.app = app;
        theme.month = month;
        return theme;
    }

    @Test
    public void aCodeSaysItsApp() {
        assertEquals("instagram", ThemeCodes.app("SS21-G1-0000-1K4W"));
        assertEquals("reddit", ThemeCodes.app("Look at this: ss21 rg1 0000 1K4W"));
        assertEquals("x", ThemeCodes.app("SS21-XG1-0000-1K4W"));
        assertEquals("youtube", ThemeCodes.app("SS21-YG1-0000-1K4W"));
        assertEquals("pinterest", ThemeCodes.app("SS21-PG1-0000-1K4W"));
        assertEquals("youtubemusic", ThemeCodes.app("SS21-MG1-0000-R38G"));
        // The Expressive bars' looks are no themes, and a name is no code.
        assertNull(ThemeCodes.app("SS21-RE1-0001-T3R"));
        assertNull(ThemeCodes.app("SS21 Gold"));
        assertNull(ThemeCodes.app(null));
    }

    @Test
    public void whatLooksLikeACode() {
        assertTrue(ThemeCodes.looksLikeCode("SS21-G"));
        assertTrue(ThemeCodes.looksLikeCode("SS21-RG2-0000"));
        assertFalse(ThemeCodes.looksLikeCode("SS21 Gold"));
        assertFalse(ThemeCodes.looksLikeCode("Glass"));
    }

    @Test
    public void youTubeMusicKeepsToItself() {
        assertTrue(ThemeCodes.others("youtubemusic").isEmpty());
        assertEquals(Arrays.asList("instagram", "x", "youtube", "pinterest"), ThemeCodes.others("reddit"));
        assertFalse(ThemeCodes.others("instagram").contains("youtubemusic"));
    }

    @Test
    public void theOwnPagesComeFirstThenTheOthers() {
        assertEquals(2, Api.nextPart(1, true, true));
        assertEquals(-1, Api.nextPart(2, false, true));
        assertEquals(0, Api.nextPart(2, false, false));
        assertEquals(-2, Api.nextPart(-1, true, true));
        assertEquals(0, Api.nextPart(-2, false, true));
    }

    @Test
    public void aWholeListHasTheOwnFirst() {
        Api.Theme x = theme("x", ""), own = theme("reddit", ""), other = theme("instagram", ""), second = theme("reddit", "");
        List<Api.Theme> sorted = Api.ownFirst(new ArrayList<>(Arrays.asList(x, own, other, second)));
        assertEquals(Arrays.asList(own, second, x, other), sorted);
    }

    @Test
    public void theLatestThemeOfTheMonthOfTheOwnGroup() {
        Api.Theme own = theme("reddit", "2026-11"), group = theme("x", "2026-12"), instagram = theme("instagram", "2026-12");
        assertEquals(group, Api.latest(Arrays.asList(instagram, own, group)));
        assertEquals(own, Api.latest(Arrays.asList(own, theme("x", "2026-11"))));
        assertNull(Api.latest(Collections.emptyList()));
    }

    @Test
    public void anOlderServerTakesNoThemesFromHere() {
        assertFalse(Api.takesThemes(Collections.emptyMap(), "reddit"));
        assertFalse(Api.takesThemes(Collections.singletonMap("themes", Arrays.asList("instagram")), "reddit"));
        assertTrue(Api.takesThemes(Collections.singletonMap("themes", Arrays.asList("instagram", "reddit")), "reddit"));
        CommunityApp.init(new TestCommunity("instagram", "Instagram"));
        assertEquals(Boolean.TRUE, Api.themesTaken());
    }

    @Test
    public void onlyAnIdIsReadFromALink() {
        assertEquals("abc123def456ghi", ThemeLinks.id("southstar21-reddit://theme/abc123def456ghi?code=SS21-RG1-0000-1K4W"));
        assertEquals("abc123def456ghi", ThemeLinks.id("southstar21://theme/abc123def456ghi"));
        assertNull(ThemeLinks.id("southstar21://theme/abc123def456ghi/../x"));
        assertNull(ThemeLinks.id("southstar21://theme/abc%27||1"));
        assertNull(ThemeLinks.id("southstar21://other/abc123def456ghi"));
        assertNull(ThemeLinks.id("https://theme/abc123def456ghi"));
        assertNull(ThemeLinks.id(null));
    }

    @Test
    public void aLinkIsShownOnceAndNotLate() {
        ThemeLinks.keep("abc123def456ghi", 1000);
        assertEquals("abc123def456ghi", ThemeLinks.next(2000));
        assertNull(ThemeLinks.next(2000));
        ThemeLinks.keep("abc123def456ghi", 1000);
        assertNull(ThemeLinks.next(1001 + ThemeLinks.KEPT_MS));
        assertNull(ThemeLinks.next(1000));
    }

    @Test
    public void sentencesWithTheAppsName() {
        assertEquals("the Reddit app", CommunityApp.named("Instagram", "the %s app"));
        assertEquals("Google, the Reddit app", CommunityApp.named("%s, Instagram", "%1$s, the %2$s app", "Google"));
        CommunityApp.init(new TestCommunity("instagram", "Instagram"));
        assertEquals("Google, Instagram", CommunityApp.named("%s, Instagram", "%1$s, the %2$s app", "Google"));
    }
}
