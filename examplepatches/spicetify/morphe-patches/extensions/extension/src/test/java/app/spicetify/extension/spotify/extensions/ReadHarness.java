package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.PlayerBridgeTest.CEILING_SECONDS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowDialog;

/** Drives a library tool in a test: runs its menu action, answers its calls, and reads its sheets. */
final class ReadHarness {
    static final String LIBRARY = "sp://esperanto/spotify.your_library_esperanto.proto.YourLibraryService/All";
    static final String PLAYLIST_GET = "sp://esperanto/spotify.playlist_esperanto.proto.PlaylistDataService/Get";
    static final String GET_ENTITY = "sp://esperanto/spotify.metadata_esperanto.proto.ClassicMetadataService/GetEntity";
    static final String MULTIGET = "sp://esperanto/spotify.metadata_esperanto.proto.ClassicMetadataService/MultigetEntity";
    static final String PLAY = "sp://esperanto/spotify.player.esperanto.proto.ContextPlayer/Play";

    final PlayerBridgeTest.FakeRouter router = new PlayerBridgeTest.FakeRouter();
    final Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
    private int seen;

    ReadHarness() {
        Extensions.setAppContext(RuntimeEnvironment.getApplication());
        PlayerBridge.attach(router);
    }

    void run(Port.Action action) {
        action.run.accept(activity);
    }

    /** The tool's next call, running the main looper meanwhile. */
    PlayerBridgeTest.FakeRequest request() throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(CEILING_SECONDS);
        while (true) {
            shadowOf(Looper.getMainLooper()).idle();
            if (router.requests.size() > seen) {
                PlayerBridgeTest.FakeRequest request = router.requests.get(seen++);
                if (!"SUB".equals(request.action)) return request;
                continue;
            }
            assertTrue("no call within " + CEILING_SECONDS + " s", System.nanoTime() < deadline);
            Thread.sleep(5);
        }
    }

    /** Answers the next call, which must go to {@code uri}, and returns it. */
    PlayerBridgeTest.FakeRequest answer(String uri, byte[] body) throws InterruptedException {
        PlayerBridgeTest.FakeRequest request = request();
        assertEquals(uri, request.uri);
        request.callback.onResponse(200, body);
        return request;
    }

    /** The results sheet titled {@code title}, once it shows. */
    static Dialog results(String title) throws InterruptedException {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(CEILING_SECONDS);
        while (true) {
            shadowOf(Looper.getMainLooper()).idle();
            Dialog latest = ShadowDialog.getLatestDialog();
            if (latest != null && latest.isShowing() && list(latest.getWindow().getDecorView()) != null
                    && texts(latest.getWindow().getDecorView()).contains(title)) {
                return latest;
            }
            assertTrue("no results sheet within " + CEILING_SECONDS + " s", System.nanoTime() < deadline);
            Thread.sleep(5);
        }
    }

    /** Each row of {@code sheet}'s list, as its texts joined by " | ". */
    static List<String> rows(Dialog sheet) {
        ListView list = list(sheet.getWindow().getDecorView());
        ListAdapter adapter = list.getAdapter();
        List<String> rows = new ArrayList<>();
        for (int i = 0; i < adapter.getCount(); i++) rows.add(String.join(" | ", texts(adapter.getView(i, null, list))));
        return rows;
    }

    static void tap(Dialog sheet, int position) {
        ListView list = list(sheet.getWindow().getDecorView());
        ViewGroup holder = (ViewGroup) list.getAdapter().getView(position, null, list);
        holder.getChildAt(0).performClick();
        shadowOf(Looper.getMainLooper()).idle();
    }

    static List<String> texts(View view) {
        List<String> texts = new ArrayList<>();
        if (view instanceof TextView) texts.add(((TextView) view).getText().toString());
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) texts.addAll(texts(((ViewGroup) view).getChildAt(i)));
        }
        return texts;
    }

    static ListView list(View view) {
        if (view instanceof ListView) return (ListView) view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                ListView found = list(((ViewGroup) view).getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    // ---- Spotify's answers ----

    /** A Your Library answer holding the playlists {@code uriThenName}. */
    static byte[] library(String... uriThenName) {
        Wire.Writer response = new Wire.Writer();
        for (int i = 0; i < uriThenName.length; i += 2) {
            response.message(2, EsperantoTest.namedEntity(uriThenName[i], uriThenName[i + 1], null, 4));
        }
        response.varint(98, 200);
        return response.toByteArray();
    }

    /**
     * A page of a list {@code length} songs long, holding {@code uris}, the first added at second
     * {@code 1000000000}. {@code editable} null leaves the list's description out.
     */
    static byte[] page(Boolean editable, int length, String... uris) {
        Wire.Writer data = new Wire.Writer();
        for (int i = 0; i < uris.length; i++) {
            Wire.Writer item = new Wire.Writer();
            item.varint(2, 1_000_000_000L + i);
            item.string(18, uris[i]);
            data.message(1, item);
        }
        if (editable != null) {
            Wire.Writer metadata = new Wire.Writer();
            metadata.string(2, "A playlist");
            if (editable) metadata.bool(4, true);
            Wire.Writer playlist = new Wire.Writer();
            playlist.message(1, metadata);
            data.message(2, playlist);
        }
        data.varint(4, length);
        Wire.Writer status = new Wire.Writer();
        status.varint(1, 200);
        Wire.Writer response = new Wire.Writer();
        response.message(1, status);
        response.message(2, data);
        return response.toByteArray();
    }

    /** A {@code MultigetEntity} or {@code GetEntity} answer. */
    static byte[] entities(Wire.Writer... items) {
        Wire.Writer response = new Wire.Writer();
        for (Wire.Writer item : items) response.message(1, item);
        return response.toByteArray();
    }

    /** A track by one artist; a null {@code isrc} leaves it out. */
    static Wire.Writer track(int gid, String name, int artistGid, String artist, String album, long millis, String isrc) {
        Wire.Writer track = new Wire.Writer();
        track.bytes(1, RandomSongTest.gid(gid));
        track.string(2, name);
        track.message(3, named(99, album));
        track.message(4, named(artistGid, artist));
        track.varint(7, millis << 1); // sint32, zigzag
        if (isrc != null) {
            Wire.Writer external = new Wire.Writer();
            external.string(1, "isrc");
            external.string(2, isrc);
            track.message(10, external);
        }
        return item(4, track);
    }

    /** A release of {@code tracks}, of {@code type}, dated {@code year}-{@code month}-1. */
    static Wire.Writer album(int gid, String name, int type, int year, int month, int... tracks) {
        Wire.Writer date = new Wire.Writer();
        date.varint(1, (long) year << 1);
        date.varint(2, (long) month << 1);
        date.varint(3, 2);
        Wire.Writer disc = new Wire.Writer();
        for (int track : tracks) {
            Wire.Writer entry = new Wire.Writer();
            entry.bytes(1, RandomSongTest.gid(track));
            disc.message(3, entry);
        }
        Wire.Writer album = new Wire.Writer();
        album.bytes(1, RandomSongTest.gid(gid));
        album.string(2, name);
        album.varint(4, type);
        album.message(6, date);
        album.message(11, disc);
        return item(3, album);
    }

    /** An artist whose albums, singles, compilations and appearances are {@code releases}, one group each. */
    static Wire.Writer artist(int gid, String name, int[]... releases) {
        Wire.Writer artist = new Wire.Writer();
        artist.bytes(1, RandomSongTest.gid(gid));
        artist.string(2, name);
        for (int kind = 0; kind < releases.length; kind++) {
            for (int release : releases[kind]) {
                Wire.Writer group = new Wire.Writer();
                group.message(1, named(release, ""));
                artist.message(5 + kind, group);
            }
        }
        return item(2, artist);
    }

    static String trackUri(int gid) {
        return "spotify:track:" + Esperanto.base62(RandomSongTest.gid(gid));
    }

    static String albumUri(int gid) {
        return "spotify:album:" + Esperanto.base62(RandomSongTest.gid(gid));
    }

    static String artistUri(int gid) {
        return "spotify:artist:" + Esperanto.base62(RandomSongTest.gid(gid));
    }

    private static Wire.Writer named(int gid, String name) {
        Wire.Writer entity = new Wire.Writer();
        entity.bytes(1, RandomSongTest.gid(gid));
        entity.string(2, name);
        return entity;
    }

    private static Wire.Writer item(int kind, Wire.Writer entity) {
        Wire.Writer item = new Wire.Writer();
        item.message(kind, entity);
        return item;
    }
}
