package app.template.extension.hevalcontrols.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class PreviewPicturesTest {
    private static final List<String> FILES = Arrays.asList(
            "hide_team_logos_dark_on.webp", "hide_main_tab_dark_on.webp", "hide_main_tab_games_dark_on.webp", "hide_tab_dark_on.webp");

    @Test
    public void anOptionHasItsOwnPictures() {
        assertEquals("hide_team_logos", PreviewPictures.nameOf("sofascore.hide_team_logos", FILES));
        assertEquals("hide_main_tab_games", PreviewPictures.nameOf("sofascore.hide_main_tab_games", FILES));
    }

    @Test
    public void optionsOfOneKindShareThem() {
        assertEquals("hide_main_tab", PreviewPictures.nameOf("sofascore.hide_main_tab_favorites", FILES));
        assertEquals("hide_tab", PreviewPictures.nameOf("sofascore.hide_tab_cup_tree", FILES));
    }

    @Test
    public void otherOptionsHaveNone() {
        assertNull(PreviewPictures.nameOf("sofascore.hide_table", FILES));
        assertNull(PreviewPictures.nameOf("sofascore.hide_team", FILES));
        assertNull(PreviewPictures.nameOf("sofascore.hide_team_logos", Collections.<String>emptyList()));
        assertNull(PreviewPictures.nameOf(null, FILES));
    }
}
