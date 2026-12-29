package app.spotifybyd.extension.widget;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** The last song and the home page's covers, kept so that the widgets aren't empty after a restart. */
final class Saved {
    private final File folder;
    String title, artist = "";

    Saved(Context context) {
        folder = new File(context.getFilesDir(), "byd-widgets");
    }

    void load(Now now) {
        try {
            JSONObject o = new JSONObject(read("song.json"));
            title = o.optString("title", null);
            artist = o.optString("artist", "");
            now.title = title;
            now.artist = artist;
            now.cover = BitmapFactory.decodeFile(new File(folder, "cover.webp").getPath());
        } catch (java.io.IOException none) {
            // The first start.
        } catch (Throwable t) {
            Log.w(MusicWidgets.TAG, "Could not read the last song", t);
        }
        try {
            JSONArray a = new JSONArray(read("picks.json"));
            List<Now.Item> items = new ArrayList<>();
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Now.Item item = new Now.Item();
                item.title = o.optString("title");
                item.subtitle = o.optString("subtitle");
                item.art = o.optString("art", null);
                item.video = o.optString("video", null);
                item.list = o.optString("list", null);
                item.mediaId = o.optString("mediaId", null);
                // Before the reset to 1.0.0 (old 1.8.1 and older) Spotify's picks were saved without their media ID: a tap can't play those.
                if (item.mediaId == null && item.video == null && item.list == null) continue;
                items.add(item);
            }
            now.picks = items;
        } catch (java.io.IOException none) {
            // The home page wasn't loaded yet.
        } catch (Throwable t) {
            Log.w(MusicWidgets.TAG, "Could not read the picks", t);
        }
    }

    void song(String title, String artist, Bitmap cover) {
        this.title = title;
        this.artist = artist;
        try {
            write("song.json", new JSONObject().put("title", title).put("artist", artist).toString().getBytes(StandardCharsets.UTF_8));
            File file = new File(folder, "cover.webp");
            if (cover == null) file.delete();
            else try (OutputStream out = new FileOutputStream(file)) {
                cover.compress(Bitmap.CompressFormat.WEBP, 85, out);
            }
        } catch (Throwable t) {
            Log.w(MusicWidgets.TAG, "Could not save the song", t);
        }
    }

    void picks(List<Now.Item> items) {
        try {
            JSONArray a = new JSONArray();
            for (Now.Item i : items) {
                a.put(new JSONObject().put("title", i.title).put("subtitle", i.subtitle).putOpt("art", i.art).putOpt("video", i.video).putOpt("list", i.list).putOpt("mediaId", i.mediaId));
            }
            write("picks.json", a.toString().getBytes(StandardCharsets.UTF_8));
        } catch (Throwable t) {
            Log.w(MusicWidgets.TAG, "Could not save the picks", t);
        }
    }

    private String read(String name) throws java.io.IOException {
        File file = new File(folder, name);
        try (InputStream in = new FileInputStream(file)) {
            byte[] b = new byte[(int) file.length()];
            int at = 0;
            for (int n; at < b.length && (n = in.read(b, at, b.length - at)) > 0; ) at += n;
            return new String(b, 0, at, StandardCharsets.UTF_8);
        }
    }

    private void write(String name, byte[] bytes) throws java.io.IOException {
        folder.mkdirs();
        File part = new File(folder, name + ".new");
        try (OutputStream out = new FileOutputStream(part)) {
            out.write(bytes);
        }
        if (!part.renameTo(new File(folder, name))) throw new java.io.IOException("could not rename " + part);
    }
}
