package app.spicetify.extension.spotify.extensions;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import app.spicetify.extension.spotify.settings.SpotifySheet;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * One long read for a library tool, such as every song of a playlist. {@link #start} runs it on a
 * thread of its own, so neither Spotify's main thread nor the bridge thread waits for it, shows how
 * far it is in a sheet whose Stop button ends it, and then shows what it found in a sheet whose rows
 * play or open. Of each answer from Spotify only the parsed values are kept, and the sheet makes
 * views only for the rows on screen, so a big library fits.
 */
final class LibraryRead {
    /** A list is read this many songs at a time. */
    static final int PAGE = 500;
    /** Songs and releases are looked up this many at a time. */
    static final int SONG_BATCH = 100;
    private static final int ALBUM_BATCH = 50;
    private static final long ANSWER_SECONDS = 60;

    /** The read itself, on its own thread. Stop interrupts it. */
    interface Work {
        Found run(LibraryRead read) throws Exception;
    }

    /** Hears a page of a list, whose first song is number {@code start} from 0; false ends the read. */
    interface Pages {
        boolean page(Esperanto.PlaylistPage page, int start);
    }

    /** What the results sheet shows: a line under its title, and its rows. */
    static final class Found {
        final String message;
        final List<Row> rows;

        Found(String message, List<Row> rows) {
            this.message = message;
            this.rows = rows;
        }
    }

    /** A row of the results sheet. */
    static final class Row {
        final String title;
        final String detail;
        /** What a tap does, given the sheet; null makes the row a heading. */
        final Consumer<Dialog> tap;

        Row(String title, String detail, Consumer<Dialog> tap) {
            this.title = title;
            this.detail = detail;
            this.tap = tap;
        }

        /** A song's row: its title, then its artists and {@code more}. */
        static Row song(Catalog.Song song, String uri, String more, Consumer<Dialog> tap) {
            if (song == null) return new Row(uri, more, tap);
            String artists = TextUtils.join(", ", song.artists);
            return new Row(song.name.isEmpty() ? uri : song.name, artists.isEmpty() ? more : artists + " · " + more, tap);
        }
    }

    private final Context app;
    private final LinearLayout line;
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile boolean stopped;

    private LibraryRead(Context app, LinearLayout line) {
        this.app = app;
        this.line = line;
    }

    /** Runs {@code work} for extension {@code id}, with a sheet titled {@code title}. Main thread only. */
    static void start(Activity activity, String id, String title, Work work) {
        SpotifySheet sheet = new SpotifySheet(activity, title, null);
        LinearLayout line = SpotifyStyle.column(sheet.getContext());
        line.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LibraryRead read = new LibraryRead(activity.getApplicationContext(), line);
        Thread thread = new Thread(() -> read.run(activity, sheet, id, title, work), "Spicetify library read");
        thread.setDaemon(true);
        sheet.setOnCancelListener(dialog -> {
            read.stopped = true;
            thread.interrupt();
        });
        read.progress("Starting");
        sheet.view(line).secondary("Stop").show();
        // Stop and Back end the read; a stray tap beside the sheet doesn't.
        sheet.setCanceledOnTouchOutside(false);
        thread.start();
    }

    private void run(Activity activity, Dialog progress, String id, String title, Work work) {
        try {
            Found found = work.run(this);
            Extensions.status(id, found.message);
            main.post(() -> {
                if (stopped) return;
                try {
                    progress.dismiss();
                    show(activity, id, title, found);
                } catch (Throwable e) {
                    failed(id, title, e);
                }
            });
        } catch (Throwable e) {
            if (stopped) {
                Extensions.status(id, "Stopped");
                return;
            }
            main.post(() -> {
                try {
                    progress.dismiss();
                } catch (Throwable gone) {
                    Log.w("Spicetify", "Couldn't close the progress sheet", gone);
                }
            });
            failed(id, title, e);
        }
    }

    private void failed(String id, String title, Throwable e) {
        Log.w("Spicetify", title + " failed", e);
        RandomSong.tell(app, id, title + " failed: " + (e.getMessage() != null ? e.getMessage() : e));
    }

    /** Shows {@code text} as how far the read is. */
    void progress(String text) {
        main.post(() -> {
            try {
                line.removeAllViews();
                SpotifyStyle.infoRow(line, text, null);
            } catch (Throwable e) {
                Log.w("Spicetify", "Couldn't show the progress", e);
            }
        });
    }

    /** One call to Spotify's core, waited for. */
    byte[] ask(String service, String method, byte[] request) throws IOException, InterruptedException {
        CompletableFuture<byte[]> answer = new CompletableFuture<>();
        PlayerBridge.post(() -> PlayerBridge.call(service, method, request, new PlayerBridge.Result() {
            @Override
            public void done(byte[] body) {
                answer.complete(body);
            }

            @Override
            public void failed(String reason) {
                answer.completeExceptionally(new IOException(reason));
            }
        }));
        return await(answer);
    }

    private static <T> T await(CompletableFuture<T> answer) throws IOException, InterruptedException {
        try {
            return answer.get(ANSWER_SECONDS, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            throw new IOException(e.getCause().getMessage(), e.getCause());
        } catch (TimeoutException e) {
            throw new IOException("Spotify didn't answer", e);
        }
    }

    /** Liked Songs, then each saved playlist, as Your Library names them. */
    List<Library.Item> playlists() throws IOException, InterruptedException {
        progress("Reading your library");
        CompletableFuture<List<Library.Item>> answer = new CompletableFuture<>();
        Library.fetch(app, new Library.Callback() {
            @Override
            public void loaded(List<Library.Item> items) {
                answer.complete(items);
            }

            @Override
            public void failed(String reason) {
                answer.completeExceptionally(new IOException(reason));
            }
        });
        List<Library.Item> playlists = new ArrayList<>(await(answer));
        playlists.removeIf(item -> item.album);
        return playlists;
    }

    /** Reads the playlist or Liked Songs {@code uri} a page at a time, until {@code pages} has enough. */
    void readPlaylist(String uri, Pages pages) throws IOException, InterruptedException {
        String list = Esperanto.isLikedSongs(uri) ? Esperanto.LIKED_SONGS : uri;
        int start = 0;
        int retries = 0;
        while (true) {
            Esperanto.PlaylistPage page = Esperanto.parsePlaylistGet(
                    ask(Esperanto.PLAYLIST, "Get", Esperanto.playlistContents(list, start, PAGE)));
            if (page.loading) {
                if (retries++ == RandomSong.LOADING_RETRIES) throw new IOException("the playlist is still loading");
                Thread.sleep(RandomSong.LOADING_RETRY_MILLIS);
                continue;
            }
            if (!pages.page(page, start)) return;
            start += page.uris.size();
            if (page.uris.isEmpty() || start >= page.length) return;
        }
    }

    /** Every song of the playlist or Liked Songs {@code uri}, in its order, repeats and all. */
    List<String> entries(String uri) throws IOException, InterruptedException {
        List<String> uris = new ArrayList<>();
        readPlaylist(uri, (page, start) -> {
            uris.addAll(page.uris);
            progress("Reading songs " + uris.size() + " of " + Math.max(uris.size(), page.length));
            return true;
        });
        return uris;
    }

    /** The songs of {@code uris} that {@code keep} wants, by URI. Local files are read from their URI. */
    Map<String, Catalog.Song> songs(Collection<String> uris, Predicate<Catalog.Song> keep)
            throws IOException, InterruptedException {
        Map<String, Catalog.Song> songs = new HashMap<>();
        List<String> tracks = new ArrayList<>();
        for (String uri : new LinkedHashSet<>(uris)) {
            if (uri.startsWith("spotify:track:")) {
                tracks.add(uri);
            } else {
                Catalog.Song local = Catalog.local(uri);
                if (local != null && keep.test(local)) songs.put(uri, local);
            }
        }
        for (int start = 0; start < tracks.size(); start += SONG_BATCH) {
            progress("Looking up songs " + start + " of " + tracks.size());
            List<String> batch = tracks.subList(start, Math.min(start + SONG_BATCH, tracks.size()));
            for (Catalog.Song song : Catalog.songs(ask(Esperanto.METADATA, "MultigetEntity", Catalog.multiget(batch)))) {
                if (song.uri != null && keep.test(song)) songs.put(song.uri, song);
            }
        }
        return songs;
    }

    /** The releases of {@code uris}, in that order, leaving out any Spotify knows nothing of. */
    List<Catalog.Album> albums(Collection<String> uris) throws IOException, InterruptedException {
        List<String> asked = new ArrayList<>(uris);
        Map<String, Catalog.Album> found = new HashMap<>();
        for (int start = 0; start < asked.size(); start += ALBUM_BATCH) {
            progress("Reading releases " + start + " of " + asked.size());
            List<String> batch = asked.subList(start, Math.min(start + ALBUM_BATCH, asked.size()));
            for (Catalog.Album album : Catalog.albums(ask(Esperanto.METADATA, "MultigetEntity", Catalog.multiget(batch)))) {
                found.put(album.uri, album);
            }
        }
        List<Catalog.Album> albums = new ArrayList<>();
        for (String uri : asked) {
            Catalog.Album album = found.get(uri);
            if (album != null) albums.add(album);
        }
        return albums;
    }

    /** Throws why Spotify didn't take a play command, given {@link Esperanto#parseResult}'s answer. */
    static void checkPlayed(int result) throws IOException {
        if (result == Esperanto.FORBIDDEN) throw new IOException("Spotify refused (free accounts can't choose songs)");
        if (result != Esperanto.OK) throw new IOException("Spotify answered error " + result);
    }

    /** A row's tap that plays: sends {@code request}, a PlayRequest, and says why if Spotify won't. */
    static void play(Context context, String id, byte[] request) {
        PlayerCommand.send(context, id, "Play", request, "Couldn't play it", () -> {});
    }

    /** The results sheet, which every library tool shares. */
    static void show(Activity activity, String id, String title, Found found) {
        SpotifySheet sheet = new SpotifySheet(activity, title, found.message);
        Context context = sheet.getContext();
        Context app = activity.getApplicationContext();
        ListView list = new ListView(context);
        list.setDivider(null);
        list.setSelector(new ColorDrawable(Color.TRANSPARENT)); // the rows draw their own ripple
        list.setItemsCanFocus(true); // so a keyboard can reach the rows
        list.setAdapter(new BaseAdapter() {
            @Override
            public int getCount() {
                return found.rows.size();
            }

            @Override
            public Object getItem(int position) {
                return found.rows.get(position);
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View recycled, ViewGroup parent) {
                LinearLayout holder = recycled instanceof LinearLayout ? (LinearLayout) recycled : SpotifyStyle.column(context);
                try {
                    holder.removeAllViews();
                    Row row = found.rows.get(position);
                    if (row.tap == null) {
                        SpotifyStyle.infoRow(holder, row.title, row.detail);
                        return holder;
                    }
                    SpotifyStyle.actionRow(holder, row.title, row.detail, view -> {
                        try {
                            row.tap.accept(sheet);
                        } catch (Throwable e) {
                            Log.w("Spicetify", "A result row failed", e);
                            RandomSong.tell(app, id, "Couldn't do that: " + e);
                        }
                    });
                    // actionRow describes a row by its title alone.
                    if (row.detail != null) holder.getChildAt(0).setContentDescription(row.title + ", " + row.detail);
                } catch (Throwable e) {
                    Log.w("Spicetify", "Couldn't make a result row", e);
                }
                return holder;
            }
        });
        sheet.view(list).secondary("Close");
        // As SpotifySheet.scrolling does: it wraps its rows while they fit, and shrinks when they don't.
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) list.getLayoutParams();
        params.height = 0;
        params.weight = 1;
        sheet.show();
    }
}
