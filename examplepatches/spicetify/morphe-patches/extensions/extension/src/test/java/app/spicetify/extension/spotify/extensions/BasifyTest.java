package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.SkipsTest.playing;
import static app.spicetify.extension.spotify.extensions.SkipsTest.settle;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

import android.content.Context;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class BasifyTest {
    private static final String DISTRIBUTORS = "export const BLOCKED_DISTRIBUTORS = [\n"
            + "  \"0TO8\",\n  // \"NOTED\",\n  \"A+\",\n  \"ADVANCE\", // a note\n];\n";

    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void portsBasify() {
        assertEquals(Basify.ID, Extensions.port("Phonkers-Base-Organization/Basify/Basify.js"));
    }

    @Test
    public void fetchesEveryPageOfEachLabel_andBasifysDistributors() throws Exception {
        List<String> asked = new ArrayList<>();
        Map<String, String> list = download(asked);

        assertEquals(Arrays.asList(
                Basify.ARTISTS_URL + "blocked&offset=0", Basify.ARTISTS_URL + "blocked&offset=200",
                Basify.ARTISTS_URL + "warning&offset=0", Basify.ARTISTS_URL + "unknown&offset=0",
                Basify.DISTRIBUTORS_URL), asked);
        assertEquals("blocked Bad", list.get("a:bad"));
        assertEquals("blocked Late", list.get("a:late"));
        assertEquals("both labels", "unknown,blocked Bad Two", list.get("a:two"));
        assertEquals("ADVANCE", list.get("d:advance"));
        assertEquals("0TO8", list.get("d:0to8"));
        assertFalse("a commented line", list.containsKey("d:noted"));
        assertFalse("too short to match by substring", list.containsKey("d:a"));
    }

    @Test
    public void comparesDistributorsAsDesktopDoes() throws Exception {
        Map<String, String> list = download(new ArrayList<>());

        assertEquals("advance music", Basify.normalize("℗ 2021 Advance Music!"));
        assertEquals("ADVANCE", Basify.named(Collections.singletonList("(C) 2021 Advanced Sounds"), list));
        assertEquals("", Basify.named(Collections.singletonList("Warner"), list));
    }

    @Test
    public void skipsArtistsByTheFiltersThatAreOn() throws Exception {
        Basify basify = new Basify();
        basify.list.keep(context, download(new ArrayList<>()), System.currentTimeMillis());

        assertEquals("Bad is blocked", basify.reason(context, by("bad")));
        assertNull("warning is off", basify.reason(context, by("careful")));
        assertEquals("Bad is blocked", basify.reason(context, by("fine", "bad")));
        Extensions.preferences(context).edit().putBoolean("basify:warning", true).commit();
        assertEquals("Careful has a warning", basify.reason(context, by("careful")));
    }

    @Test
    public void asksSpotifyForTheAlbumsLabelAndCopyrightOnce() throws Exception {
        FakeRouter router = new FakeRouter();
        PlayerBridge.attach(router);
        Basify basify = new Basify();
        basify.list.keep(context, download(new ArrayList<>()), System.currentTimeMillis());
        Esperanto.PlayerState song = by("fine");
        song.albumUri = "spotify:album:x";

        assertEquals(Skips.UNDECIDED, basify.reason(context, song));
        assertEquals(Skips.UNDECIDED, basify.reason(context, song));
        FakeRequest request = onlyLookup(router);
        Wire.Writer copyright = new Wire.Writer();
        copyright.string(2, "(P) 2020 Advance Music");
        Wire.Writer album = new Wire.Writer();
        album.string(5, "Some Label");
        album.message(13, copyright);
        Wire.Writer item = new Wire.Writer();
        item.message(3, album);
        Wire.Writer response = new Wire.Writer();
        response.message(1, item);
        request.callback.onResponse(200, response.toByteArray());
        settle();

        assertEquals("distributor ADVANCE is blocked", basify.reason(context, song));
        onlyLookup(router);
    }

    private static FakeRequest onlyLookup(FakeRouter router) {
        List<FakeRequest> lookups = new ArrayList<>();
        for (FakeRequest request : router.requests) {
            if (request.uri.equals("sp://esperanto/" + Esperanto.METADATA + "/GetEntity")) lookups.add(request);
        }
        assertEquals(1, lookups.size());
        return lookups.get(0);
    }

    private static Esperanto.PlayerState by(String... artists) {
        Esperanto.PlayerState state = playing("a", "Song");
        String[] uris = new String[artists.length];
        for (int i = 0; i < artists.length; i++) uris[i] = "spotify:artist:" + artists[i];
        state.artistUris = Arrays.asList(uris);
        return state;
    }

    /** Two pages of blocked artists, one of warning and one of unknown ones, as Phonkersbase answers. */
    private static Map<String, String> download(List<String> asked) throws Exception {
        return Basify.download(url -> {
            asked.add(url);
            if (url.equals(Basify.DISTRIBUTORS_URL)) return DISTRIBUTORS;
            if (url.endsWith("blocked&offset=0")) return page(201, artist("bad", "Bad"), artist("two", "Bad Two"));
            if (url.endsWith("blocked&offset=200")) return page(201, artist("late", "Late"));
            if (url.contains("warning")) return page(1, artist("careful", "Careful"));
            return page(1, artist("two", "Bad Two"));
        });
    }

    private static String artist(String id, String name) {
        return "{\"spotifyId\":\"" + id + "\",\"name\":\"" + name + "\"}";
    }

    private static String page(int total, String... artists) {
        return "{\"items\":[" + String.join(",", artists) + "],\"info\":{\"total\":" + total + "}}";
    }
}
