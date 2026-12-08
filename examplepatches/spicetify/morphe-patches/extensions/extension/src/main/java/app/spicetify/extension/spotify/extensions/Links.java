package app.spicetify.extension.spotify.extensions;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * What the ports with link actions share (WikiFy, What It Means, YT Video, Extended copy and Image
 * opener): which menu items they take, looking one up in the Web API, and opening or copying what
 * comes of it. The information ports look things up and open them here too.
 */
final class Links {
    static final String TRACK = "track";
    static final String ARTIST = "artist";
    static final String PLAYLIST = "playlist";

    /** The Web API's GET; a test puts its own here. */
    static WebApi.Http http = WebApi.HTTP;

    /** Reads what's wanted, such as the address to open, from a Web API answer. */
    interface Value<T> {
        T of(JSONObject item) throws Exception;
    }

    private Links() {}

    /**
     * The id in {@code uri} when it's a catalog {@code spotify:<type>:<id>}, else null: a local file or
     * Liked Songs has nothing to look up.
     */
    static String id(String uri, String type) {
        String prefix = "spotify:" + type + ":";
        if (uri == null || !uri.startsWith(prefix) || Esperanto.isLikedSongs(uri)) return null;
        String id = uri.substring(prefix.length());
        return id.matches("[0-9A-Za-z]+") ? id : null;
    }

    /** The one action of {@code port} on a {@code type}'s menu: it opens what {@code address} makes of the item. */
    static List<Port.Action> opens(String port, String uri, String type, String title, Value<String> address) {
        if (id(uri, type) == null) return Collections.emptyList();
        return Collections.singletonList(new Port.Action(title, activity ->
                lookUp(activity, port, uri, address, found -> open(activity, port, found))));
    }

    /**
     * Gets the item of {@code uri}, one {@link #id} took, from the Web API, then hands what
     * {@code value} reads from it to {@code then} on the main thread. It returns at once; a failure
     * becomes {@code port}'s status and a Toast.
     */
    static <T> void lookUp(Context context, String port, String uri, Value<T> value, Consumer<T> then) {
        String[] parts = uri.split(":");
        String url = "https://api.spotify.com/v1/" + parts[1] + "s/" + parts[2]
                // Without this, a playlist comes with its first hundred songs.
                + (PLAYLIST.equals(parts[1]) ? "?fields=name,images" : "");
        get(context, port, url, value, then);
    }

    /** As {@link #lookUp}, for any Web API address. */
    static <T> void get(Context context, String port, String url, Value<T> value, Consumer<T> then) {
        Context app = context.getApplicationContext();
        WebApi.getJson(http, url, new WebApi.Json() {
            @Override
            public void done(JSONObject item) throws Exception {
                T found = value.of(item);
                new Handler(Looper.getMainLooper()).post(() -> {
                    try {
                        then.accept(found);
                    } catch (Throwable e) {
                        failed(String.valueOf(e));
                    }
                });
            }

            @Override
            public void failed(String reason) {
                RandomSong.tell(app, port, "Couldn't look it up: " + reason);
            }
        });
    }

    /** Opens {@code url} in whichever app takes it, such as the browser or YouTube. A spotify: one stays here. */
    static void open(Context context, String port, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (url.startsWith("spotify:")) intent.setPackage(context.getPackageName());
        try {
            context.startActivity(intent);
            Extensions.status(port, "Opened " + url);
        } catch (ActivityNotFoundException noApp) {
            RandomSong.tell(context, port, "Nothing on this phone opens " + url);
        }
    }

    static void copy(Context context, String port, String text) {
        context.getSystemService(ClipboardManager.class).setPrimaryClip(ClipData.newPlainText("Spotify", text));
        // From Android 13 the system shows what was copied.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) Extensions.status(port, "Copied " + text);
        else RandomSong.tell(context, port, "Copied " + text);
    }

    static String name(JSONObject item) throws IOException {
        String name = item.optString("name");
        if (name.isEmpty()) throw new IOException("it has no name");
        return name;
    }

    /** A track's first artist. */
    static String artist(JSONObject track) throws JSONException {
        return track.getJSONArray("artists").getJSONObject(0).getString("name");
    }

    /** The widest of {@code images}, which the Web API lists first. */
    static String image(JSONArray images) throws IOException {
        JSONObject widest = images == null ? null : images.optJSONObject(0);
        String url = widest == null ? "" : widest.optString("url");
        if (!url.startsWith("https://")) throw new IOException("it has no image");
        return url;
    }
}
