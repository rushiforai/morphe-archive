package app.voidhack.extension.applemusic.recommendations;

import app.voidhack.extension.applemusic.shared.MusicReflection;
import app.voidhack.extension.applemusic.shared.MusicLibrary;
import app.voidhack.extension.applemusic.shared.AmpCatalog;
import app.voidhack.extension.applemusic.shared.LibraryArtwork;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static app.voidhack.extension.applemusic.shared.MusicReflection.call;

final class RecentPlayback {
    private static final String AMP = "https://amp-api.music.apple.com";
    private static final String PLAYED = "/v1/me/recent/played";
    private static final String TRACKS = PLAYED + "/tracks";

    static final class Item {
        final String id, title, artist, album, artwork, url, type;

        Item(String id, String title, String artist, String album, String artwork, String url, String type) {
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.artwork = artwork;
            this.url = url;
            this.type = type;
        }

        boolean enabled() { return !id.isEmpty() || !url.isEmpty(); }
    }

    final List<Item> items;
    final int nextOffset;

    private RecentPlayback(List<Item> items, int nextOffset) {
        this.items = items;
        this.nextOffset = nextOffset;
    }

    static RecentPlayback device(String packageName, AtomicBoolean cancelled)
            throws IOException, ReflectiveOperationException {
        List<Item> items = new ArrayList<>();
        new MusicLibrary(cancelled).forEachHistorySong(song -> {
            String title = MusicReflection.text(song, "getTitle").trim();
            if (title.isEmpty()) return;
            String id = MusicReflection.text(song, "getSubscriptionStoreId").trim();
            if (!id.matches("[1-9][0-9]{0,18}")) id = "";
            String artwork = LibraryArtwork.contentArtworkUri(packageName,
                    (Long) call(song, "getPersistentId"), (Long) call(song, "getCollectionPersistentId"),
                    false, MusicReflection.text(song, "getArtworkToken").trim());
            items.add(new Item(id, title, MusicReflection.text(song, "getArtistName"),
                    MusicReflection.text(song, "getCollectionName"), artwork, "", "songs"));
        });
        // The native queue places the most recent history entry immediately above Now Playing.
        Collections.reverse(items);
        return new RecentPlayback(items, -1);
    }

    static String url(boolean collections, int offset) {
        return AMP + (collections ? PLAYED + "?types=albums,playlists,stations&limit=10"
                : TRACKS + "?types=songs&limit=30") + (offset > 0 ? "&offset=" + offset : "");
    }

    static RecentPlayback parse(byte[] json, boolean collections, int offset) throws IOException {
        if (json == null) throw new IOException("Missing recent playback response");
        try {
            JSONTokener input = new JSONTokener(new String(json, StandardCharsets.UTF_8));
            JSONObject root = new JSONObject(input);
            if (input.nextClean() != 0) throw new IOException("Trailing recent playback data");
            JSONArray data = root.getJSONArray("data");
            List<Item> items = new ArrayList<>();
            for (int i = 0; i < data.length(); i++) {
                JSONObject row = data.optJSONObject(i);
                if (row == null) continue;
                JSONObject attrs = row.optJSONObject("attributes");
                String id = text(row, "id");
                String type = text(row, "type");
                String title = text(attrs, "name");
                if (id.isEmpty() || title.isEmpty()) continue;
                String link = "";
                if (collections) {
                    if (!"albums".equals(type) && !"playlists".equals(type) && !"stations".equals(type)) continue;
                    link = text(attrs, "url");
                    if (!musicLink(link)) continue;
                } else {
                    if (!"songs".equals(type) || !id.matches("[1-9][0-9]{0,18}")) continue;
                    if (!id.equals(text(attrs.optJSONObject("playParams"), "id"))) id = "";
                }
                String artist = text(attrs, "artistName");
                if (artist.isEmpty()) artist = text(attrs, "curatorName");
                items.add(new Item(id, title, artist, text(attrs, "albumName"),
                        AmpCatalog.normalizeArtworkUrl(text(attrs.optJSONObject("artwork"), "url"), 160),
                        link, type));
            }
            return new RecentPlayback(items, nextOffset(text(root, "next"), collections, offset));
        } catch (JSONException e) {
            throw new IOException("Invalid recent playback response", e);
        }
    }

    private static String text(JSONObject object, String key) {
        Object value = object == null ? null : object.opt(key);
        return value instanceof String ? ((String) value).trim() : "";
    }

    private static boolean musicLink(String value) {
        try {
            URI uri = new URI(value);
            return "https".equalsIgnoreCase(uri.getScheme()) && "music.apple.com".equalsIgnoreCase(uri.getRawAuthority())
                    && !uri.getRawPath().isEmpty();
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private static int nextOffset(String next, boolean collections, int current) {
        String prefix = (collections ? PLAYED : TRACKS) + "?";
        if (!next.startsWith(prefix) && !next.startsWith(AMP + prefix)) return -1;
        try {
            URI uri = new URI(next);
            if (uri.getRawFragment() != null) return -1;
            int offset = -1;
            for (String param : uri.getRawQuery().split("&")) {
                if (!param.startsWith("offset=")) continue;
                if (offset != -1 || !param.matches("offset=[0-9]+")) return -1;
                offset = Integer.parseInt(param.substring("offset=".length()));
            }
            return offset > current ? offset : -1;
        } catch (URISyntaxException | NumberFormatException e) {
            return -1;
        }
    }
}
