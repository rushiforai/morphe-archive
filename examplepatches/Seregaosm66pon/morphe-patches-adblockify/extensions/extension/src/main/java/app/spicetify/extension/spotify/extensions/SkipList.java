package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.text.format.DateUtils;
import android.util.AtomicFile;
import android.util.Log;
import android.widget.LinearLayout;
import app.spicetify.extension.spotify.settings.Marketplace;
import app.spicetify.extension.spotify.settings.SpotifyStyle;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A public list a skip rule downloads: its entries are cached in a file of the app's own with the time
 * they were fetched, and fetched again once they're {@code maxAgeMillis} old or when the sheet asks. A
 * failed fetch keeps the cached ones. Every request is a plain GET of the whole list, so nothing about
 * the user or what plays goes out.
 */
final class SkipList {
    /** One GET of a public file. */
    interface Fetch {
        String get(String url) throws IOException;
    }

    /** Fetches the list's files and builds its entries. */
    interface Download {
        Map<String, String> run(Fetch fetch) throws Exception;
    }

    private static final int MAX_BYTES = 16 * 1024 * 1024;
    /** After a fetch, a failed one too, a list that's still old waits this long for the next. */
    private static final long RETRY_MILLIS = 10 * 60_000;
    private static final Fetch HTTP = url -> new String(Marketplace.download(url, MAX_BYTES), StandardCharsets.UTF_8);

    private final String id;
    private final long maxAgeMillis;
    private final Download download;
    // Guarded by this.
    private final List<Runnable> waiting = new ArrayList<>();
    private Map<String, String> entries;
    private long fetchedAt;
    private long attemptedAt;
    private boolean read;
    private boolean fetching;

    SkipList(String id, long maxAgeMillis, Download download) {
        this.id = id;
        this.maxAgeMillis = maxAgeMillis;
        this.download = download;
    }

    /** The id at the end of a Spotify uri. */
    static String id(String uri) {
        return uri.substring(uri.lastIndexOf(':') + 1);
    }

    /** The entries, or null while there are none; an old or missing list is fetched in the background. */
    synchronized Map<String, String> entries(Context context) {
        read(context);
        long now = System.currentTimeMillis();
        if ((entries == null || now - fetchedAt > maxAgeMillis) && now - attemptedAt > RETRY_MILLIS) {
            refresh(context, null);
        }
        return entries;
    }

    /** Fetches the list on a thread of its own, then runs {@code done}, if there's one, on that thread. */
    synchronized void refresh(Context context, Runnable done) {
        if (done != null) waiting.add(done);
        if (fetching) return;
        fetching = true;
        attemptedAt = System.currentTimeMillis();
        Context application = context.getApplicationContext();
        new Thread(() -> fetch(application), "Spicetify list of " + id).start();
    }

    private void fetch(Context context) {
        String line;
        try {
            Map<String, String> fresh = download.run(HTTP);
            if (fresh.isEmpty()) throw new IOException("it's empty");
            keep(context, fresh, System.currentTimeMillis());
            line = "Updated the list: " + fresh.size() + " entries";
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't update the list of " + id, e);
            line = "Couldn't update the list: " + e.getMessage();
        }
        Extensions.status(id, line);
        List<Runnable> done;
        synchronized (this) {
            fetching = false;
            done = new ArrayList<>(waiting);
            waiting.clear();
        }
        PlayerBridge.post(Skips::retry); // the playing song may have waited for the list
        for (Runnable run : done) run.run();
    }

    /** Keeps {@code fresh}, fetched at {@code at}, here and in the file. */
    synchronized void keep(Context context, Map<String, String> fresh, long at) throws IOException {
        StringBuilder text = new StringBuilder().append(at).append('\n');
        for (Map.Entry<String, String> entry : fresh.entrySet()) {
            text.append(oneLine(entry.getKey())).append('\t').append(oneLine(entry.getValue())).append('\n');
        }
        AtomicFile file = file(context);
        FileOutputStream output = file.startWrite();
        try {
            output.write(text.toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(output);
        } catch (IOException e) {
            file.failWrite(output);
            throw e;
        }
        entries = fresh;
        fetchedAt = at;
        read = true;
    }

    private static String oneLine(String field) {
        return field.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    /** Reads the cached file once. Called with this locked. */
    private void read(Context context) {
        if (read) return;
        read = true;
        try {
            String[] lines = new String(file(context).readFully(), StandardCharsets.UTF_8).split("\n");
            long at = Long.parseLong(lines[0]);
            Map<String, String> cached = new HashMap<>(lines.length * 2);
            for (int i = 1; i < lines.length; i++) {
                int tab = lines[i].indexOf('\t');
                if (tab > 0) cached.put(lines[i].substring(0, tab), lines[i].substring(tab + 1));
            }
            if (cached.isEmpty()) return;
            entries = cached;
            fetchedAt = at;
        } catch (FileNotFoundException none) {
            // Nothing fetched yet.
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't read the list of " + id, e);
        }
    }

    private AtomicFile file(Context context) {
        return new AtomicFile(new File(context.getApplicationContext().getFilesDir(), "spicetify_" + id + ".list"));
    }

    /** Where the list comes from and, while on, how old the cached one is, with a row to fetch it now. */
    void rows(LinearLayout rows, LinearLayout whileOn, String from) {
        SpotifyStyle.infoRow(rows, "Where the list comes from", from);
        LinearLayout update = SpotifyStyle.column(whileOn.getContext());
        whileOn.addView(update);
        updateRow(update);
    }

    private void updateRow(LinearLayout holder) {
        Context context = holder.getContext();
        String cached;
        synchronized (this) {
            read(context);
            cached = fetching ? "Updating…"
                    : entries == null ? "Not downloaded yet"
                    : entries.size() + " entries, updated " + DateUtils.getRelativeTimeSpanString(fetchedAt);
        }
        holder.removeAllViews();
        SpotifyStyle.actionRow(holder, "Update the list", cached, view -> Skips.tap(id, () -> {
            refresh(context, () -> holder.post(() -> Skips.tap(id, () -> updateRow(holder))));
            updateRow(holder);
        }));
    }
}
