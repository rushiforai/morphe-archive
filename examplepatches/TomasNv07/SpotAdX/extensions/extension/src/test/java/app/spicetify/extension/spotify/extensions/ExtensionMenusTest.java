package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.onBridge;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRequest;
import app.spicetify.extension.spotify.extensions.PlayerBridgeTest.FakeRouter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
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
public class ExtensionMenusTest {
    private static final String PLAY = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/Play";
    private static final String PLAYLIST_GET =
            "sp://esperanto/spotify.playlist_esperanto.proto.PlaylistDataService/Get";

    private final Context context = RuntimeEnvironment.getApplication();

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        TrashBin.clear(context);
        // The status outlives a test, so no test may pass on the line the last one left.
        Extensions.status(Extensions.TRASH_BIN, "not run");
        Extensions.status(Extensions.SHUFFLE_PLUS, "not run");
    }

    private final List<String> ran = new ArrayList<>();
    private Port port;

    @After
    public void tearDown() {
        Extensions.setOn(context, Extensions.TRASH_BIN, false);
        Extensions.setOn(context, Extensions.SHUFFLE_PLUS, false);
        Extensions.setOn(context, "test_menu", false);
        Extensions.PORTS.remove(port);
    }

    @Test
    public void aSongThatIsNotTrashedCanBeThrownToTrash() {
        Extensions.setOn(context, Extensions.TRASH_BIN, true);

        assertEquals(Collections.singletonList("trash_song|Throw song to trash"),
                rows(ExtensionMenus.trackItems(new Track(new Metadata("spotify:track:a")))));
    }

    @Test
    public void aTrashedSongCanBeTakenOut() {
        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        TrashBin.setSong(context, "spotify:track:a", true);

        assertEquals(Collections.singletonList("trash_song|Take song out of trash"),
                rows(ExtensionMenus.trackItems(new Track(new Metadata("spotify:track:a")))));
    }

    @Test
    public void withTrashBinOffBothMenusGetNothing() {
        assertTrue(ExtensionMenus.trackItems(new Track(new Metadata("spotify:track:a"))).isEmpty());
        assertTrue(ExtensionMenus.artistItems(new Artist(new Metadata("spotify:artist:z"))).isEmpty());
    }

    @Test
    public void withoutAUriThereIsNoTrashItemAndTheTapDoesNothing() throws Exception {
        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        Object[] noUri = {new Object(), new Track(null), new Track(new Metadata(""))};

        for (Object track : noUri) {
            assertTrue(ExtensionMenus.trackItems(track).isEmpty());
            ExtensionMenus.onTrackItem("trash_song", track);
        }
        assertTrue(ExtensionMenus.artistItems(new Object()).isEmpty());
        ExtensionMenus.onArtistItem("trash_artist", new Artist(new Metadata("")));

        JSONObject trash = new JSONObject(TrashBin.exportJson());
        assertEquals("no song was trashed", 0, trash.getJSONObject("songs").length());
        assertEquals("no artist was trashed", 0, trash.getJSONObject("artists").length());
        // artistItems(new Object()) was the last reflection failure.
        assertEquals("Couldn't read the menu's artistMetadata_: java.lang.NoSuchFieldException: artistMetadata_",
                Extensions.latestStatus(Extensions.TRASH_BIN));
    }

    @Test
    public void aGetLinkThatThrowsDropsTheTrashItem() {
        Extensions.setOn(context, Extensions.TRASH_BIN, true);

        assertTrue(ExtensionMenus.trackItems(new Track(new ThrowingMetadata())).isEmpty());
    }

    @Test
    public void theTrashSongItemTogglesTheMenusSong() {
        Track track = new Track(new Metadata("spotify:track:a"));

        ExtensionMenus.onTrackItem("trash_song", track);
        assertTrue(TrashBin.isSongTrashed("spotify:track:a"));

        ExtensionMenus.onTrackItem("trash_song", track);
        assertFalse(TrashBin.isSongTrashed("spotify:track:a"));
    }

    @Test
    public void anotherIdDoesNothing() {
        Track track = new Track(new Metadata("spotify:track:a"));

        ExtensionMenus.onTrackItem("trash_artist", track);
        ExtensionMenus.onArtistItem("trash_song", new Artist(new Metadata("spotify:artist:z")));

        assertFalse(TrashBin.isSongTrashed("spotify:track:a"));
        assertFalse(TrashBin.isArtistTrashed("spotify:artist:z"));
    }

    @Test
    public void theArtistMenuThrowsTheArtistToTrashAndTakesItBack() {
        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        Artist artist = new Artist(new Metadata("spotify:artist:z"));

        assertEquals(Collections.singletonList("trash_artist|Throw artist to trash"),
                rows(ExtensionMenus.artistItems(artist)));
        ExtensionMenus.onArtistItem("trash_artist", artist);
        assertTrue(TrashBin.isArtistTrashed("spotify:artist:z"));
        assertEquals(Collections.singletonList("trash_artist|Take artist out of trash"),
                rows(ExtensionMenus.artistItems(artist)));

        ExtensionMenus.onArtistItem("trash_artist", artist);
        assertFalse(TrashBin.isArtistTrashed("spotify:artist:z"));
    }

    @Test
    public void thePlaylistMenuOffersShufflePlusForAPlaylistOrLikedSongsWhileShufflePlusIsOn() {
        Extensions.setOn(context, Extensions.SHUFFLE_PLUS, true);
        String[] lists = {"spotify:playlist:p", Esperanto.LIKED_SONGS, "spotify:collection:tracks",
                "spotify:internal:collection:tracks", "spotify:user:someone:collection"};

        for (String uri : lists) {
            assertArrayEquals(uri, new String[] {"shuffle_playlist", "Shuffle+ this playlist"},
                    ExtensionMenus.playlistItem(uri));
        }
    }

    @Test
    public void thePlaylistMenuOffersNothingForAnAlbumOrAnArtistOrWithShufflePlusOff() {
        Extensions.setOn(context, Extensions.SHUFFLE_PLUS, true);
        for (String uri : new String[] {"spotify:album:a", "spotify:artist:z", "", null}) {
            assertNull(uri, ExtensionMenus.playlistItem(uri));
        }

        Extensions.setOn(context, Extensions.SHUFFLE_PLUS, false);
        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        assertNull(ExtensionMenus.playlistItem("spotify:playlist:p"));
        assertNull(ExtensionMenus.playlistItem("spotify:collection:tracks"));
    }

    @Test
    public void aTapOnThePlaylistItemListsAndPlaysThatPlaylistWithNothingPlaying() throws Exception {
        FakeRouter router = new FakeRouter();
        PlayerBridge.attach(router);
        Extensions.setOn(context, Extensions.SHUFFLE_PLUS, true);
        FakeRequest stream = router.next();
        assertEquals("SUB", stream.action);
        stream.callback.onResponse(200, ShufflePlusTest.state(null)); // nothing loaded
        String playlist = "spotify:playlist:p";

        ExtensionMenus.onPlaylistItem("shuffle_playlist", playlist);

        FakeRequest get = router.next();
        assertEquals(PLAYLIST_GET, get.uri);
        assertArrayEquals(Esperanto.playlistGet(playlist, 0, 500), get.body);
        assertEquals("the tap only posts the run", "Spicetify player bridge", get.thread);
        get.callback.onResponse(200, RandomSongTest.playlistPage(2, "spotify:track:a", "spotify:track:b"));
        FakeRequest play = router.next();
        assertEquals(PLAY, play.uri);
        // The menu's run shuffles with SecureRandom, so either order of the two songs is right.
        assertTrue("plays that playlist in a shuffled order",
                Arrays.equals(Esperanto.playOrder(playlist, Arrays.asList("spotify:track:a", "spotify:track:b")), play.body)
                        || Arrays.equals(Esperanto.playOrder(playlist,
                                Arrays.asList("spotify:track:b", "spotify:track:a")), play.body));
        play.callback.onResponse(200, new byte[0]);
        ShufflePlusTest.awaitStatus("Shuffled 2 songs");
    }

    @Test
    public void anotherIdOrATargetThatIsNotAUriDoesNothingFromThePlaylistMenu() throws Exception {
        FakeRouter router = new FakeRouter();
        PlayerBridge.attach(router);
        Extensions.setOn(context, Extensions.SHUFFLE_PLUS, true); // so only the id and the target can stop a run
        assertEquals("SUB", router.next().action);

        ExtensionMenus.onPlaylistItem("trash_song", "spotify:playlist:p");
        ExtensionMenus.onPlaylistItem("shuffle_playlist", new Object());

        onBridge(() -> null); // runs after anything a tap posted
        assertEquals("only the stream: nothing listed or played", 1, router.requests.size());
    }

    // ---- Ports' actions ----

    @Test
    public void aPortThatIsOnAddsOneSpicetifyItemBesideTheTrashItem() {
        Track track = new Track(new Metadata("spotify:track:a"));
        Artist artist = new Artist(new Metadata("spotify:artist:z"));
        addPort();
        assertTrue("off, it adds nothing", ExtensionMenus.trackItems(track).isEmpty());

        Extensions.setOn(context, "test_menu", true);
        assertEquals(Collections.singletonList("more|Spicetify"), rows(ExtensionMenus.trackItems(track)));
        assertEquals(Collections.singletonList("more|Spicetify"), rows(ExtensionMenus.artistItems(artist)));
        assertTrue("no URI, no item", ExtensionMenus.trackItems(new Track(null)).isEmpty());

        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        assertEquals(Arrays.asList("trash_song|Throw song to trash", "more|Spicetify"),
                rows(ExtensionMenus.trackItems(track)));
    }

    @Test
    public void theSpicetifyItemListsTheActionsAndATapRunsOneOnTheItem() {
        ActivityTracker.install(context);
        Robolectric.buildActivity(Activity.class).setup();
        addPort();
        Extensions.setOn(context, "test_menu", true);

        ExtensionMenus.onTrackItem("more", new Track(new Metadata("spotify:track:a")));
        shadowOf(Looper.getMainLooper()).idle();
        Dialog sheet = ShadowDialog.getLatestDialog();
        assertEquals(Arrays.asList("Spicetify", "Track action", "Cancel"), texts(sheet));
        tap(sheet, "Track action");
        assertFalse(sheet.isShowing());

        ExtensionMenus.onArtistItem("more", new Artist(new Metadata("spotify:artist:z")));
        shadowOf(Looper.getMainLooper()).idle();
        tap(ShadowDialog.getLatestDialog(), "Artist action");

        assertEquals(Arrays.asList("track spotify:track:a", "artist spotify:artist:z"), ran);
    }

    @Test
    public void aPortsPlaylistActionMovesShufflePlusIntoTheSpicetifySheet() {
        ActivityTracker.install(context);
        Robolectric.buildActivity(Activity.class).setup();
        addPort();
        Extensions.setOn(context, Extensions.SHUFFLE_PLUS, true);
        assertArrayEquals(new String[] {"shuffle_playlist", "Shuffle+ this playlist"},
                ExtensionMenus.playlistItem("spotify:playlist:p"));

        Extensions.setOn(context, "test_menu", true);
        assertArrayEquals(new String[] {"more", "Spicetify"}, ExtensionMenus.playlistItem("spotify:playlist:p"));
        assertNull("only lists get the playlist menu's item", ExtensionMenus.playlistItem("spotify:album:a"));
        ExtensionMenus.onPlaylistItem("more", "spotify:collection:tracks");
        shadowOf(Looper.getMainLooper()).idle();
        Dialog sheet = ShadowDialog.getLatestDialog();
        assertEquals(Arrays.asList("Spicetify", "Shuffle+ this playlist", "Playlist action", "Cancel"), texts(sheet));
        tap(sheet, "Playlist action");

        assertEquals("Liked Songs always comes as one URI",
                Collections.singletonList("playlist " + Esperanto.LIKED_SONGS), ran);
    }

    @Test
    public void aPortWhoseActionsThrowIsLeftOutAndAnActionThatThrowsBecomesItsStatus() {
        ActivityTracker.install(context);
        Robolectric.buildActivity(Activity.class).setup();
        port = new Port("test_menu", null, "Broken", "A port that fails.") {
            @Override
            List<Action> trackActions(String uri) {
                throw new IllegalStateException("no actions");
            }

            @Override
            List<Action> artistActions(String uri) {
                return Collections.singletonList(new Action("Break", activity -> {
                    throw new IllegalStateException("broke");
                }));
            }
        };
        Extensions.add(() -> port);
        Extensions.setOn(context, "test_menu", true);
        Extensions.setOn(context, Extensions.TRASH_BIN, true);

        assertEquals(Collections.singletonList("trash_song|Throw song to trash"),
                rows(ExtensionMenus.trackItems(new Track(new Metadata("spotify:track:a")))));
        assertEquals("Couldn't list its menu actions: java.lang.IllegalStateException: no actions",
                Extensions.latestStatus("test_menu"));

        ExtensionMenus.onArtistItem("more", new Artist(new Metadata("spotify:artist:z")));
        shadowOf(Looper.getMainLooper()).idle();
        tap(ShadowDialog.getLatestDialog(), "Break");
        assertEquals("Break failed: java.lang.IllegalStateException: broke", Extensions.latestStatus("test_menu"));
    }

    @Test
    public void aMenusNamesLabelWhatTheExtensionsSave() {
        Extensions.setOn(context, Extensions.TRASH_BIN, true);
        ExtensionMenus.trackItems(new Track(new NamedMetadata("spotify:track:named", "Song", "Singer")));
        ExtensionMenus.artistItems(new Artist(new NamedMetadata("spotify:artist:named", "Band", null)));

        assertArrayEquals(new String[] {"Song", "Singer"}, ExtensionMenus.label("spotify:track:named"));
        assertArrayEquals(new String[] {"Band", null}, ExtensionMenus.label("spotify:artist:named"));
        assertArrayEquals("no menu named it", new String[] {"Unnamed song", null},
                ExtensionMenus.label("spotify:track:other"));
        assertArrayEquals(new String[] {"Unnamed artist", null}, ExtensionMenus.label("spotify:artist:other"));
    }

    /** A port with one action in each menu, which records the item it ran on. */
    private void addPort() {
        port = new Port("test_menu", null, "Menu port", "A port with menu actions.") {
            @Override
            List<Action> trackActions(String uri) {
                return Collections.singletonList(new Action("Track action", activity -> ran.add("track " + uri)));
            }

            @Override
            List<Action> artistActions(String uri) {
                return Collections.singletonList(new Action("Artist action", activity -> ran.add("artist " + uri)));
            }

            @Override
            List<Action> playlistActions(String uri) {
                return Collections.singletonList(new Action("Playlist action", activity -> ran.add("playlist " + uri)));
            }
        };
        Extensions.add(() -> port);
    }

    /** Every text in {@code sheet}, in order. */
    static List<String> texts(Dialog sheet) {
        return texts(sheet.getWindow().getDecorView());
    }

    static List<String> texts(View root) {
        List<String> texts = new ArrayList<>();
        for (TextView view : textViews(root, new ArrayList<>())) texts.add(view.getText().toString());
        return texts;
    }

    /** Taps the row of {@code sheet} that shows {@code text}. */
    static void tap(Dialog sheet, String text) {
        tap(sheet.getWindow().getDecorView(), text);
    }

    static void tap(View root, String text) {
        for (TextView view : textViews(root, new ArrayList<>())) {
            if (!view.getText().toString().equals(text)) continue;
            View row = view;
            while (!row.hasOnClickListeners()) row = (View) row.getParent();
            row.performClick();
            shadowOf(Looper.getMainLooper()).idle();
            return;
        }
        throw new AssertionError("No " + text + " in " + texts(root));
    }

    private static List<TextView> textViews(View view, List<TextView> found) {
        if (view instanceof TextView) found.add((TextView) view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) textViews(group.getChildAt(i), found);
        }
        return found;
    }

    private static List<String> rows(List<String[]> items) {
        List<String> rows = new ArrayList<>();
        for (String[] item : items) rows.add(String.join("|", item));
        return rows;
    }

    /** Stands in for CollectionTrack: R8 renamed its getter, but protobuf-lite needs the field's name. */
    static final class Track {
        @SuppressWarnings({"unused", "FieldCanBeLocal"})
        private final Object trackMetadata_;

        Track(Object metadata) {
            trackMetadata_ = metadata;
        }
    }

    /** Stands in for CollectionArtist, the same way. */
    static final class Artist {
        @SuppressWarnings({"unused", "FieldCanBeLocal"})
        private final Object artistMetadata_;

        Artist(Object metadata) {
            artistMetadata_ = metadata;
        }
    }

    /** Stands in for TrackMetadata and ArtistMetadata, whose getLink() keeps its name. */
    public static final class Metadata {
        private final String link;

        Metadata(String link) {
            this.link = link;
        }

        public String getLink() {
            return link;
        }
    }

    /** Metadata with a name too, and a track's {@code artist_} list. */
    public static final class NamedMetadata {
        private final String link;
        private final String name;
        @SuppressWarnings({"unused", "FieldCanBeLocal"})
        private final List<NamedMetadata> artist_;

        NamedMetadata(String link, String name, String artist) {
            this.link = link;
            this.name = name;
            artist_ = artist == null ? Collections.emptyList()
                    : Collections.singletonList(new NamedMetadata("spotify:artist:by", artist, null));
        }

        public String getLink() {
            return link;
        }

        public String getName() {
            return name;
        }
    }

    /** Metadata whose getLink() throws. */
    public static final class ThrowingMetadata {
        public String getLink() {
            throw new IllegalStateException("boom");
        }
    }
}
