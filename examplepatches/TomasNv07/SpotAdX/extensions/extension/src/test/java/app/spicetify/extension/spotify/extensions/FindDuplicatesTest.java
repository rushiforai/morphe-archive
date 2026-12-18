package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.view.View;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class FindDuplicatesTest {
    @Test
    public void portsTheDesktopExtensionOnSongMenus() {
        assertEquals(FindDuplicates.ID,
                Extensions.port("Konsl/spicetify-extensions/find-duplicates/dist/find-duplicates.js"));
        Port port = new FindDuplicates();

        assertEquals(Collections.singletonList("View duplicates"),
                LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertTrue(port.artistActions("spotify:artist:a1").isEmpty());
    }

    @Test
    public void listsEveryReleaseWithTheSongsIsrcAcrossPagesAndARowOpensIt() throws Exception {
        Activity activity = LinksTest.activity();
        String next = "https://api.spotify.com/v1/search?offset=10";

        List<String> asked = InfoSheetTest.answer(new FindDuplicates().trackActions("spotify:track:t1").get(0), activity,
                "{\"name\":\"Creep\",\"external_ids\":{\"isrc\":\"GBAYE9200070\"}}",
                "{\"tracks\":{\"items\":[" + release("t1", "Pablo Honey", "album", "1993-02-22", "day") + "],"
                        + "\"next\":\"" + next + "\"}}",
                "{\"tracks\":{\"items\":[" + release("t2", "Creep", "single", "1992", "year") + "],\"next\":null}}");

        assertEquals(Arrays.asList("https://api.spotify.com/v1/tracks/t1",
                "https://api.spotify.com/v1/search?q=isrc%3AGBAYE9200070&type=track&limit=10&market=from_token", next),
                asked);
        Dialog sheet = InfoSheetTest.sheet();
        assertEquals(Arrays.asList("Creep", "Pablo Honey", "Album, February 22, 1993, Radiohead",
                "Creep", "Single, 1992, Radiohead", "Close"), ExtensionMenusTest.texts(sheet));
        ArrayList<View> rows = new ArrayList<>();
        sheet.getWindow().getDecorView().findViewsWithText(rows, "Pablo Honey, Album, February 22, 1993, Radiohead",
                View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
        assertEquals("TalkBack reads the type and date too", 1, rows.size());

        ExtensionMenusTest.tap(sheet, "Pablo Honey");
        Intent opened = shadowOf(activity).getNextStartedActivity();
        assertEquals("spotify:track:t1", opened.getDataString());
        assertEquals("inside this app", activity.getPackageName(), opened.getPackage());
    }

    @Test
    public void aSongWithoutAnIsrcSaysSo() throws Exception {
        InfoSheetTest.answer(new FindDuplicates().trackActions("spotify:track:t1").get(0), LinksTest.activity(),
                "{\"name\":\"Creep\"}");

        RandomSongTest.awaitStatus(FindDuplicates.ID, "Couldn't look it up: it has no ISRC");
    }

    private static String release(String id, String album, String type, String date, String precision) {
        return "{\"uri\":\"spotify:track:" + id + "\",\"artists\":[{\"name\":\"Radiohead\"}],\"album\":{\"name\":\""
                + album + "\",\"album_type\":\"" + type + "\",\"release_date\":\"" + date
                + "\",\"release_date_precision\":\"" + precision + "\"}}";
    }
}
