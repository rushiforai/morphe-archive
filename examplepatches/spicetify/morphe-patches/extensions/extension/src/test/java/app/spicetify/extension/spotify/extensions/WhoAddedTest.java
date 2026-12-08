package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.onBridge;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class WhoAddedTest {
    private static final String PLAYLIST_GET =
            "sp://esperanto/spotify.playlist_esperanto.proto.PlaylistDataService/Get";

    private final Context context = RuntimeEnvironment.getApplication();
    private final PlayerBridgeTest.FakeRouter router = new PlayerBridgeTest.FakeRouter();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        PlayerBridge.attach(router);
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, WhoAdded.ID, false);
    }

    @Test
    public void portsTheDesktopExtensionOnSongMenus() {
        assertEquals(WhoAdded.ID, Extensions.port("GentlyTech/spicetify-extensions/WhoAdded/who-added.js"));
        Port port = new WhoAdded();

        assertEquals(Collections.singletonList("Who added this"),
                LinksTest.titles(port.trackActions("spotify:track:t1")));
        assertTrue(port.playlistActions("spotify:playlist:p").isEmpty());
    }

    @Test
    public void readsThePlayingPlaylistUntilTheSongAndShowsWhoAddedIt() throws Exception {
        playing("spotify:playlist:p");
        Activity activity = LinksTest.activity();

        ask(activity, "spotify:track:wanted");

        PlayerBridgeTest.FakeRequest first = router.next();
        assertEquals(PLAYLIST_GET, first.uri);
        assertArrayEquals(Esperanto.playlistAdders("spotify:playlist:p", 0, 500), first.body);
        first.callback.onResponse(200, loading());
        router.next().callback.onResponse(200, page("Road trip", 2, item("spotify:track:other", "Bo")));
        PlayerBridgeTest.FakeRequest rest = router.next();
        assertArrayEquals(Esperanto.playlistAdders("spotify:playlist:p", 1, 500), rest.body);
        rest.callback.onResponse(200, page("Road trip", 2, item("spotify:track:wanted", "Ana")));

        Dialog sheet = InfoSheetTest.sheet();
        assertEquals(Arrays.asList("Who added this", "Road trip", "Playing from", "Ana", "Added by", "Close"),
                ExtensionMenusTest.texts(sheet));
        ExtensionMenusTest.tap(sheet, "Ana");
        Intent opened = shadowOf(activity).getNextStartedActivity();
        assertEquals("spotify:user:Ana", opened.getDataString());
        assertEquals(context.getPackageName(), opened.getPackage());
    }

    @Test
    public void saysWhenTheSongIsntInItOrNoOneIsNamed() throws Exception {
        playing("spotify:playlist:p");
        byte[] list = page("Mix", 2, item("spotify:track:unnamed", null), item("spotify:track:handle", ""));

        assertEquals(Collections.singletonList("Spotify doesn't say who added it"),
                adder("spotify:track:unnamed", list));
        assertEquals(Collections.singletonList("This song isn't in it"), adder("spotify:track:missing", list));
        assertEquals("the username, with no display name", Arrays.asList("id-", "Added by"),
                adder("spotify:track:handle", list));
    }

    @Test
    public void saysWhenNoPlaylistIsPlaying() throws Exception {
        ask(LinksTest.activity(), "spotify:track:t1");
        RandomSongTest.awaitToast("Spotify hasn't said what's playing yet; try again in a moment");

        playing("spotify:album:a");
        ask(LinksTest.activity(), "spotify:track:t1");
        RandomSongTest.awaitToast("Spotify isn't playing from a playlist");
        assertEquals("only the state stream", 1, router.requests.size());
    }

    /** What the sheet says about who added {@code track}, below the playlist's row, in a list answered {@code list}. */
    private List<String> adder(String track, byte[] list) throws Exception {
        ask(LinksTest.activity(), track);
        router.next().callback.onResponse(200, list);
        Dialog sheet = InfoSheetTest.sheet();
        List<String> texts = ExtensionMenusTest.texts(sheet);
        sheet.dismiss();
        assertEquals(Arrays.asList("Who added this", "Mix", "Playing from"), texts.subList(0, 3));
        return texts.subList(3, texts.size() - 1);
    }

    private static void ask(Activity activity, String track) {
        new WhoAdded().trackActions(track).get(0).run.accept(activity);
    }

    /** Turns WhoAdded on, which opens the state stream, and answers it with {@code contextUri} playing. */
    private void playing(String contextUri) throws Exception {
        Extensions.setOn(context, WhoAdded.ID, true);
        router.next().callback.onResponse(200, ShufflePlusTest.state(contextUri));
        onBridge(PlayerBridge::lastState);
    }

    private static byte[] loading() {
        Wire.Writer data = new Wire.Writer();
        data.bool(6, true);
        return response(data);
    }

    private static byte[] page(String name, int length, Wire.Writer... items) {
        Wire.Writer metadata = new Wire.Writer();
        metadata.string(2, name);
        Wire.Writer playlist = new Wire.Writer();
        playlist.message(1, metadata);
        Wire.Writer data = new Wire.Writer();
        for (Wire.Writer item : items) data.message(1, item);
        data.message(2, playlist);
        data.varint(4, length);
        return response(data);
    }

    private static byte[] response(Wire.Writer data) {
        Wire.Writer status = new Wire.Writer();
        status.varint(1, 200);
        Wire.Writer response = new Wire.Writer();
        response.message(1, status);
        response.message(2, data);
        return response.toByteArray();
    }

    /** A song of the list, added by the user {@code addedBy}, or by no one named when it's null. */
    private static Wire.Writer item(String uri, String addedBy) {
        Wire.Writer item = new Wire.Writer();
        if (addedBy != null) {
            Wire.Writer user = new Wire.Writer();
            user.string(1, "spotify:user:" + addedBy);
            user.string(2, "id-" + addedBy);
            user.string(3, addedBy);
            item.message(3, user);
        }
        item.string(18, uri);
        return item;
    }
}
