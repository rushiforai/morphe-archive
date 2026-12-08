package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.tap;
import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.texts;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Looper;
import android.widget.LinearLayout;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class StarRatingsTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        StarRatings.RATINGS.clear(context);
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, StarRatings.ID, false);
        StarRatings.RATINGS.clear(context);
    }

    @Test
    public void portsBrimellsStarRatings() {
        assertEquals(StarRatings.ID, Extensions.port("brimell/spicetify-star-ratings/dist/star-ratings.js"));
    }

    @Test
    public void aSongIsRatedFromItsMenuUnderTheNameTheMenuShowed() throws JSONException {
        ActivityTracker.install(context);
        Robolectric.buildActivity(Activity.class).setup();
        Extensions.setOn(context, StarRatings.ID, true);

        ExtensionMenus.onTrackItem("more", new ExtensionMenusTest.Track(
                new ExtensionMenusTest.NamedMetadata("spotify:track:a", "Song", "Singer")));
        shadowOf(Looper.getMainLooper()).idle();
        tap(ShadowDialog.getLatestDialog(), "Rate this song");
        Dialog sheet = ShadowDialog.getLatestDialog();
        assertEquals(Arrays.asList("Rate this song", "Song by Singer", "5 stars", "★★★★★", "4 stars", "★★★★☆",
                "3 stars", "★★★☆☆", "2 stars", "★★☆☆☆", "1 star", "★☆☆☆☆", "Cancel"), texts(sheet));
        tap(sheet, "4 stars");

        JSONObject rated = StarRatings.RATINGS.get(context, "spotify:track:a");
        assertEquals(4, rated.getInt("stars"));
        assertEquals("Song", rated.getString("name"));
        assertEquals("Singer", rated.getString("by"));
        assertEquals("Change rating (4 stars)", new StarRatings().trackActions("spotify:track:a").get(0).title);
        assertTrue("only songs", new StarRatings().trackActions("spotify:episode:e").isEmpty());
    }

    @Test
    public void ratedSongsAreListedMostStarsFirstAndCanBeRemoved() throws JSONException {
        rate("spotify:track:ok", 3, "Fine");
        rate("spotify:track:best", 5, "Best");
        rate("spotify:track:newer", 3, "Newer");
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout rows = new LinearLayout(activity);
        new StarRatings().settingsRows(rows, new LinearLayout(activity));
        assertEquals(Arrays.asList("Rated songs", "3 songs", "Delete all ratings"), texts(rows));

        tap(rows, "Rated songs");
        Dialog list = ShadowDialog.getLatestDialog();
        assertEquals(Arrays.asList("Rated songs", "Best", "5 stars", "Newer", "3 stars", "Fine", "3 stars", "Close"),
                texts(list));
        tap(list, "Best");
        tap(ShadowDialog.getLatestDialog(), "Remove rating");

        assertNull(StarRatings.RATINGS.get(context, "spotify:track:best"));
        assertEquals(Arrays.asList("Rated songs", "Newer", "3 stars", "Fine", "3 stars", "Close"), texts(list));
        assertEquals("2 songs", texts(rows).get(1));

        tap(rows, "Delete all ratings");
        tap(ShadowDialog.getLatestDialog(), "Clear");
        assertEquals(0, StarRatings.RATINGS.all(context).size());
    }

    private void rate(String uri, int stars, String name) throws JSONException {
        StarRatings.RATINGS.put(context, uri, new JSONObject().put("stars", stars).put("name", name));
    }
}
