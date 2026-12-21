package dev.filmcraft.extension.spotify.mornye;

import android.util.Log;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Extracts Spotify track metadata from CollectionTrack objects via reflection and,
 * when Spotify's NativeRouter cosmos service is attached, enriches tracks and resolves
 * album / playlist tracklists over Esperanto.
 */
public final class SpotifyMetadataBridge {
    private static final String TAG = "FilmCraftMornye";
    private static final String METADATA_SERVICE = "spotify.metadata_esperanto.proto.ClassicMetadataService";
    private static final String PLAYLIST_SERVICE = "spotify.playlist_esperanto.proto.PlaylistDataService";
    private static final String LOCAL_FILES_SERVICE = "spotify.local_files_esperanto.proto.LocalFiles";
    private static final int DEFAULT_SOURCE_ANDROID_MEDIA_STORE = 5;
    private static final String LIKED_SONGS_URI = "spotify:playlist:37i9dQZF1F5p3rmiWPIYgZ";
    private static final String BASE62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final Set<Object> LIVE_CALLBACKS = ConcurrentHashMap.newKeySet();
    private static volatile ReflectiveRouter activeRouter;
    private static final java.util.concurrent.atomic.AtomicBoolean localFilesEnableInFlight =
            new java.util.concurrent.atomic.AtomicBoolean(false);

    private SpotifyMetadataBridge() {}

    public static void onCosmos(Object nativeRouter) {
        if (nativeRouter == null) return;
        try {
            activeRouter = new ReflectiveRouter(nativeRouter);
            Log.i(TAG, "Attached Spotify NativeRouter for metadata resolution");
            scheduleAutoEnableLocalFiles(MornyeAppHooks.getAppContext(), 2_500L);
        } catch (Throwable t) {
            Log.w(TAG, "Could not attach Spotify NativeRouter", t);
        }
    }

    public static void scheduleAutoEnableLocalFiles(final android.content.Context ctx, final long delayMs) {
        if (ctx == null || MornyeConfig.isLocalFilesAutoEnabled(ctx)) return;
        if (!localFilesEnableInFlight.compareAndSet(false, true)) return;
        Thread t = new Thread(() -> {
            try {
                if (delayMs > 0) Thread.sleep(delayMs);
                ensureLocalFilesDefaultEnabled(ctx);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                localFilesEnableInFlight.set(false);
            }
        }, "SongCraft-LocalFiles");
        t.setDaemon(true);
        t.start();
    }

    public static boolean ensureLocalFilesDefaultEnabled(android.content.Context ctx) {
        if (ctx == null || !isConnected()) return false;
        if (MornyeConfig.isLocalFilesAutoEnabled(ctx)) return true;
        try {
            MornyeWire.Writer req = new MornyeWire.Writer();
            req.int32(1, DEFAULT_SOURCE_ANDROID_MEDIA_STORE);
            req.bool(2, true);
            byte[] resp = callEsperanto(
                    "POST",
                    "sp://esperanto/" + LOCAL_FILES_SERVICE + "/MutateDefaultSource",
                    req.toByteArray(),
                    6_000
            );
            if (resp == null) {
                Log.w(TAG, "Local Files MutateDefaultSource returned null");
                return false;
            }
            MornyeConfig.setLocalFilesAutoEnabled(ctx, true);
            boolean refreshed = notifyLocalFilesSources();
            Log.i(TAG, "Enabled Spotify Local Files default source (ANDROID_MEDIA_STORE, refreshed=" + refreshed + ")");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not auto-enable Spotify Local Files: " + t.getMessage());
            return false;
        }
    }

    public static boolean notifyLocalFilesSources() {
        if (!isConnected()) return false;
        try {
            callEsperanto(
                    "POST",
                    "sp://esperanto/" + LOCAL_FILES_SERVICE + "/NotifyDefaultSources",
                    new byte[0],
                    5_000
            );
            Log.i(TAG, "Refreshed Spotify Local Files sources");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not notify Spotify Local Files sources: " + t.getMessage());
            return false;
        }
    }

    public static void onShutdown(Object nativeRouter) {
        if (nativeRouter == null) return;
        ReflectiveRouter gone = ReflectiveRouter.LIVE.remove(nativeRouter);
        if (gone != null) {
            gone.destroy();
            if (activeRouter == gone) {
                activeRouter = null;
            }
        }
    }

    public static boolean isConnected() {
        ReflectiveRouter r = activeRouter;
        return r != null && !r.destroyed;
    }

    public static MornyeModels.TrackSpec extractTrack(Object collectionTrack) {
        MornyeModels.TrackSpec spec = new MornyeModels.TrackSpec();
        if (collectionTrack == null) return spec;
        try {
            Object link = readField(collectionTrack, "link_");
            if (link instanceof String && !((String) link).isEmpty()) {
                spec.spotifyUri = (String) link;
            }
            Object cover = readField(collectionTrack, "cover_");
            if (cover instanceof String && !((String) cover).isEmpty()) {
                spec.coverUrl = normalizeSpotifyImageUri((String) cover);
            }
            Object meta = readField(collectionTrack, "trackMetadata_");
            if (meta != null) {
                String mLink = invokeString(meta, "getLink");
                if (mLink == null || mLink.isEmpty()) mLink = readStringField(meta, "link_");
                if (mLink != null && !mLink.isEmpty()) spec.spotifyUri = mLink;

                String name = invokeString(meta, "getName");
                if (name == null || name.isEmpty()) name = readStringField(meta, "name_");
                if (name != null) spec.title = name;

                Object artists = readField(meta, "artist_");
                if (artists instanceof List<?>) {
                    StringBuilder joined = new StringBuilder();
                    for (Object a : (List<?>) artists) {
                        String aName = invokeString(a, "getName");
                        if (aName == null || aName.isEmpty()) aName = readStringField(a, "name_");
                        if (aName != null && !aName.isEmpty()) {
                            if (joined.length() > 0) joined.append(", ");
                            joined.append(aName);
                        }
                    }
                    spec.artist = joined.toString();
                }

                Object album = readField(meta, "album_");
                if (album != null) {
                    String albName = invokeString(album, "getName");
                    if (albName == null || albName.isEmpty()) albName = readStringField(album, "name_");
                    if (albName != null) spec.album = albName;

                    String albLink = invokeString(album, "getLink");
                    if (albLink == null || albLink.isEmpty()) albLink = readStringField(album, "link_");
                    if (albLink != null) spec.albumUri = albLink;

                    Object albArtist = readField(album, "artist_");
                    if (albArtist != null) {
                        String aaName = invokeString(albArtist, "getName");
                        if (aaName == null || aaName.isEmpty()) aaName = readStringField(albArtist, "name_");
                        if (aaName != null) spec.albumArtist = aaName;
                    }
                    Object covers = readField(album, "covers_");
                    if (covers != null && (spec.coverUrl == null || spec.coverUrl.isEmpty())) {
                        String img = extractImageGroupUrl(covers);
                        if (img != null) spec.coverUrl = img;
                    }
                }

                spec.durationMs = readIntField(meta, "length_");
                spec.trackNumber = readIntField(meta, "trackNumber_");
                spec.discNumber = readIntField(meta, "discNumber_");
                spec.explicit = readBoolField(meta, "isExplicit_");
            }
            Object collectionAlbum = readField(collectionTrack, "album_");
            if (collectionAlbum != null) {
                if (spec.albumUri.isEmpty()) {
                    String caLink = invokeString(collectionAlbum, "getLink");
                    if (caLink == null || caLink.isEmpty()) caLink = readStringField(collectionAlbum, "link_");
                    if (caLink != null && !caLink.isEmpty()) spec.albumUri = caLink;
                }
                Object caMeta = readField(collectionAlbum, "albumMetadata_");
                if (caMeta != null) {
                    if (spec.albumUri.isEmpty()) {
                        String amLink = invokeString(caMeta, "getLink");
                        if (amLink == null || amLink.isEmpty()) amLink = readStringField(caMeta, "link_");
                        if (amLink != null && !amLink.isEmpty()) spec.albumUri = amLink;
                    }
                    if (spec.album.isEmpty()) {
                        String amName = invokeString(caMeta, "getName");
                        if (amName == null || amName.isEmpty()) amName = readStringField(caMeta, "name_");
                        if (amName != null) spec.album = amName;
                    }
                    if (spec.albumArtist.isEmpty()) {
                        Object amArtists = readField(caMeta, "artists_");
                        if (amArtists instanceof List<?> && !((List<?>) amArtists).isEmpty()) {
                            Object first = ((List<?>) amArtists).get(0);
                            String aaName = invokeString(first, "getName");
                            if (aaName == null || aaName.isEmpty()) aaName = readStringField(first, "name_");
                            if (aaName != null) spec.albumArtist = aaName;
                        }
                    }
                    if (spec.coverUrl.isEmpty()) {
                        Object covers = readField(caMeta, "covers_");
                        if (covers != null) {
                            String img = extractImageGroupUrl(covers);
                            if (img != null) spec.coverUrl = img;
                        }
                    }
                }
            }
            if (spec.spotifyUri.startsWith("spotify:track:")) {
                spec.spotifyId = spec.spotifyUri.substring("spotify:track:".length());
            }
            if (spec.albumArtist.isEmpty() && !spec.artist.isEmpty()) {
                int comma = spec.artist.indexOf(',');
                spec.albumArtist = comma > 0 ? spec.artist.substring(0, comma).trim() : spec.artist;
            }
        } catch (Throwable t) {
            Log.w(TAG, "Partial CollectionTrack extraction failure", t);
        }
        return spec;
    }

    public static void enrichTrack(MornyeModels.TrackSpec spec) {
        if (spec == null || spec.spotifyUri == null || !spec.spotifyUri.startsWith("spotify:track:")) {
            return;
        }
        if (!isConnected()) return;
        try {
            MornyeWire.Writer req = new MornyeWire.Writer();
            req.string(1, spec.spotifyUri);
            byte[] body = callEsperanto(
                    "POST",
                    "sp://esperanto/" + METADATA_SERVICE + "/GetEntity",
                    req.toByteArray(),
                    6_000
            );
            if (body == null || body.length == 0) return;
            List<MornyeModels.TrackSpec> parsed = parseTracksFromMetadataResponse(body, 1);
            if (!parsed.isEmpty()) {
                mergeTrack(spec, parsed.get(0));
                Log.i(TAG, "Enriched " + spec.spotifyUri
                        + " (isrcPresent=" + !spec.isrc.isEmpty()
                        + ", release=" + spec.releaseDate
                        + ", track=" + spec.trackNumber
                        + ", disc=" + spec.discNumber
                        + ", durMs=" + spec.durationMs + ")");
            } else {
                Log.w(TAG, "Metadata enrichment returned no track payload for " + spec.spotifyUri
                        + " (bytes=" + body.length + ")");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Metadata enrichment failed for " + spec.spotifyUri + ": " + t.getMessage());
        }
    }

    public static final class PlaylistResult {
        public final List<MornyeModels.TrackSpec> tracks;
        public final int duplicatesSkipped;
        public final int unavailableSkipped;
        public final String playlistName;

        PlaylistResult(List<MornyeModels.TrackSpec> tracks, int duplicatesSkipped,
                       int unavailableSkipped, String playlistName) {
            this.tracks = tracks;
            this.duplicatesSkipped = duplicatesSkipped;
            this.unavailableSkipped = unavailableSkipped;
            this.playlistName = playlistName;
        }
    }

    public static List<MornyeModels.TrackSpec> resolveAlbumTracks(String albumUri) throws IOException {
        if (albumUri == null || !albumUri.startsWith("spotify:album:")) {
            throw new IOException("Invalid Spotify album URI");
        }
        if (!isConnected()) {
            throw new IOException("Spotify metadata router is not ready yet; open Spotify home and try again.");
        }
        MornyeWire.Writer req = new MornyeWire.Writer();
        req.string(1, albumUri);
        byte[] body = callEsperanto(
                "POST",
                "sp://esperanto/" + METADATA_SERVICE + "/GetEntity",
                req.toByteArray(),
                10_000
        );
        if (body == null || body.length == 0) {
            throw new IOException("Empty album metadata response from Spotify");
        }
        AlbumInfo info = parseAlbumFromEntityResponse(body);
        if (info.discs.isEmpty()) {
            throw new IOException("No tracks found in album " + albumUri);
        }
        java.util.Collections.sort(info.discs, (a, b) -> Integer.compare(a.number, b.number));
        List<String> orderedUris = new ArrayList<>();
        List<Integer> orderedDiscs = new ArrayList<>();
        List<Integer> orderedTracks = new ArrayList<>();
        int totalDiscs = info.discs.size();
        for (int dIdx = 0; dIdx < info.discs.size(); dIdx++) {
            DiscInfo disc = info.discs.get(dIdx);
            int discNum = disc.number > 0 ? disc.number : (dIdx + 1);
            for (int tIdx = 0; tIdx < disc.trackUris.size(); tIdx++) {
                orderedUris.add(disc.trackUris.get(tIdx));
                orderedDiscs.add(discNum);
                orderedTracks.add(tIdx + 1);
            }
        }
        if (orderedUris.isEmpty()) {
            throw new IOException("No tracks found in album " + albumUri);
        }
        List<MornyeModels.TrackSpec> fetched = multigetTracks(orderedUris);
        Map<String, MornyeModels.TrackSpec> byUri = new java.util.HashMap<>();
        for (MornyeModels.TrackSpec spec : fetched) {
            if (!spec.spotifyUri.isEmpty()) byUri.put(spec.spotifyUri, spec);
        }
        List<MornyeModels.TrackSpec> ordered = new ArrayList<>(orderedUris.size());
        int totalTracks = orderedUris.size();
        for (int i = 0; i < orderedUris.size(); i++) {
            String uri = orderedUris.get(i);
            MornyeModels.TrackSpec s = byUri.get(uri);
            if (s == null) {
                s = new MornyeModels.TrackSpec();
                s.spotifyUri = uri;
                s.spotifyId = uri.startsWith("spotify:track:") ? uri.substring("spotify:track:".length()) : "";
            }
            if (s.album.isEmpty()) s.album = info.name;
            if (s.albumUri.isEmpty()) s.albumUri = albumUri;
            if (s.albumArtist.isEmpty() && !info.albumArtist.isEmpty()) s.albumArtist = info.albumArtist;
            if (s.coverUrl.isEmpty() && !info.coverUrl.isEmpty()) s.coverUrl = info.coverUrl;
            if (s.releaseDate.isEmpty() && !info.releaseDate.isEmpty()) s.releaseDate = info.releaseDate;
            if (s.discNumber <= 0) s.discNumber = orderedDiscs.get(i);
            if (s.totalDiscs <= 0) s.totalDiscs = totalDiscs;
            if (s.trackNumber <= 0) s.trackNumber = orderedTracks.get(i);
            if (s.totalTracks <= 0) s.totalTracks = totalTracks;
            ordered.add(s);
        }
        int withIsrc = 0;
        int withDate = 0;
        for (MornyeModels.TrackSpec s : ordered) {
            if (!s.isrc.isEmpty()) withIsrc++;
            if (!s.releaseDate.isEmpty()) withDate++;
        }
        String sample = "";
        int preview = Math.min(3, ordered.size());
        for (int i = 0; i < preview; i++) {
            MornyeModels.TrackSpec s = ordered.get(i);
            sample += (i > 0 ? ", " : "") + "d" + s.discNumber + "t" + s.trackNumber + ":" + s.title;
        }
        Log.i(TAG, "Resolved album " + albumUri + " (name=" + info.name
                + ", tracks=" + ordered.size() + ", discs=" + totalDiscs
                + ", isrc=" + withIsrc + "/" + ordered.size()
                + ", releaseDate=" + withDate + "/" + ordered.size()
                + ", release=" + info.releaseDate + ", first=[" + sample + "])");
        return ordered;
    }

    public static PlaylistResult resolvePlaylistTracks(String playlistUri) throws IOException {
        if (playlistUri == null || playlistUri.isEmpty()) {
            throw new IOException("Invalid playlist URI");
        }
        String targetUri = "spotify:collection:tracks".equals(playlistUri) ? LIKED_SONGS_URI : playlistUri;
        if (!isConnected()) {
            throw new IOException("Spotify metadata router is not ready yet; open Spotify home and try again.");
        }
        List<String> uris = new ArrayList<>();
        Set<String> seen = new java.util.LinkedHashSet<>();
        String playlistName = "";
        int duplicates = 0;
        int unavailable = 0;
        int offset = 0;
        int pageSize = 200;
        int loadingRetries = 0;
        while (true) {
            byte[] reqBytes = buildPlaylistGetRequest(targetUri, offset, pageSize);
            byte[] body = callEsperanto(
                    "POST",
                    "sp://esperanto/" + PLAYLIST_SERVICE + "/Get",
                    reqBytes,
                    12_000
            );
            if (body == null || body.length == 0) break;
            PlaylistPage page = parsePlaylistResponse(body);
            if (page.loadingContents && page.rawItemCount == 0 && loadingRetries < 3) {
                loadingRetries++;
                try {
                    Thread.sleep(600);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("Interrupted waiting for playlist contents");
                }
                continue;
            }
            loadingRetries = 0;
            if (playlistName.isEmpty() && !page.name.isEmpty()) playlistName = page.name;
            for (String u : page.trackUris) {
                if (u != null && u.startsWith("spotify:track:")) {
                    if (seen.add(u)) {
                        uris.add(u);
                    } else {
                        duplicates++;
                    }
                } else {
                    unavailable++;
                }
            }
            if (page.rawItemCount == 0 || (page.unrangedLength > 0 && offset + page.rawItemCount >= page.unrangedLength)) {
                break;
            }
            offset += page.rawItemCount;
            if (offset >= 5000) break; // safety cap
        }
        if (uris.isEmpty()) {
            throw new IOException("No downloadable Spotify tracks found in playlist");
        }
        List<MornyeModels.TrackSpec> fetched = multigetTracks(uris);
        Map<String, MornyeModels.TrackSpec> byUri = new java.util.HashMap<>();
        for (MornyeModels.TrackSpec spec : fetched) {
            if (!spec.spotifyUri.isEmpty()) byUri.put(spec.spotifyUri, spec);
        }
        List<MornyeModels.TrackSpec> ordered = new ArrayList<>(uris.size());
        for (String uri : uris) {
            MornyeModels.TrackSpec s = byUri.get(uri);
            if (s == null) {
                unavailable++;
                continue;
            }
            s.playlistName = playlistName;
            ordered.add(s);
        }
        if (ordered.isEmpty()) {
            throw new IOException("Could not resolve track metadata for playlist items");
        }
        int withIsrc = 0;
        int withDate = 0;
        for (MornyeModels.TrackSpec s : ordered) {
            if (!s.isrc.isEmpty()) withIsrc++;
            if (!s.releaseDate.isEmpty()) withDate++;
        }
        String sample = "";
        int preview = Math.min(3, ordered.size());
        for (int i = 0; i < preview; i++) {
            MornyeModels.TrackSpec s = ordered.get(i);
            sample += (i > 0 ? ", " : "") + (i + 1) + ":" + s.title;
        }
        Log.i(TAG, "Resolved playlist " + targetUri + " (name=" + playlistName
                + ", tracks=" + ordered.size() + ", dupSkipped=" + duplicates
                + ", unavailSkipped=" + unavailable
                + ", isrc=" + withIsrc + "/" + ordered.size()
                + ", releaseDate=" + withDate + "/" + ordered.size()
                + ", first=[" + sample + "])");
        return new PlaylistResult(ordered, duplicates, unavailable, playlistName);
    }

    private static List<MornyeModels.TrackSpec> multigetTracks(List<String> uris) throws IOException {
        List<MornyeModels.TrackSpec> result = new ArrayList<>(uris.size());
        for (int start = 0; start < uris.size(); start += 50) {
            int end = Math.min(uris.size(), start + 50);
            MornyeWire.Writer req = new MornyeWire.Writer();
            for (int i = start; i < end; i++) {
                req.string(1, uris.get(i));
            }
            byte[] body = callEsperanto(
                    "POST",
                    "sp://esperanto/" + METADATA_SERVICE + "/MultigetEntity",
                    req.toByteArray(),
                    12_000
            );
            if (body != null && body.length > 0) {
                result.addAll(parseTracksFromMetadataResponse(body, 4));
            }
        }
        return result;
    }

    private static byte[] buildPlaylistGetRequest(String uri, int start, int length) {
        MornyeWire.Writer range = new MornyeWire.Writer();
        range.int32(1, start);
        range.int32(2, length);

        MornyeWire.Writer query = new MornyeWire.Writer();
        // NOT_BANNED (4), ARTIST_NOT_BANNED (3), NOT_RECOMMENDATION (7), NOT_EPISODE (6)
        query.bytes(1, new byte[] { 4, 3, 7, 6 });
        query.message(4, range);
        query.bool(8, false);

        MornyeWire.Writer playlistPolicy = new MornyeWire.Writer();
        playlistPolicy.bool(3, true); // NAME
        playlistPolicy.bool(49, true); // UNRANGED_LENGTH

        MornyeWire.Writer itemPolicy = new MornyeWire.Writer();
        itemPolicy.bool(1, true); // URI

        MornyeWire.Writer policy = new MornyeWire.Writer();
        policy.message(1, playlistPolicy);
        policy.message(4, itemPolicy);

        MornyeWire.Writer req = new MornyeWire.Writer();
        req.string(1, uri);
        req.message(2, query);
        req.message(3, policy);
        return req.toByteArray();
    }

    private static final class DiscInfo {
        int number;
        final List<String> trackUris = new ArrayList<>();
    }

    private static final class AlbumInfo {
        String name = "";
        String albumArtist = "";
        String coverUrl = "";
        String releaseDate = "";
        final List<DiscInfo> discs = new ArrayList<>();
    }

    private static AlbumInfo parseAlbumFromEntityResponse(byte[] responseBytes) throws IOException {
        AlbumInfo info = new AlbumInfo();
        StringBuilder artists = new StringBuilder();
        MornyeWire.Reader response = new MornyeWire.Reader(responseBytes);
        while (response.next()) {
            if (response.field() != 1) {
                response.skip();
                continue;
            }
            MornyeWire.Reader item = response.message();
            while (item.next()) {
                if (item.field() != 3) {
                    item.skip();
                    continue;
                }
                MornyeWire.Reader album = item.message();
                while (album.next()) {
                    switch (album.field()) {
                        case 2:
                            info.name = album.string();
                            break;
                        case 3:
                            String artistName = readName(album.message());
                            if (!artistName.isEmpty()) {
                                if (artists.length() > 0) artists.append(", ");
                                artists.append(artistName);
                            }
                            break;
                        case 6:
                            info.releaseDate = parseDate(album.message());
                            break;
                        case 11:
                            DiscInfo disc = new DiscInfo();
                            MornyeWire.Reader discReader = album.message();
                            while (discReader.next()) {
                                if (discReader.field() == 1) {
                                    disc.number = (int) discReader.varint();
                                } else if (discReader.field() == 3) {
                                    String gid = readGid(discReader.message());
                                    if (gid != null) disc.trackUris.add("spotify:track:" + gid);
                                } else {
                                    discReader.skip();
                                }
                            }
                            info.discs.add(disc);
                            break;
                        case 17:
                            String cover = parseCoverGroupUrl(album.message());
                            if (!cover.isEmpty()) info.coverUrl = cover;
                            break;
                        default:
                            album.skip();
                    }
                }
            }
        }
        info.albumArtist = artists.toString();
        return info;
    }

    private static final class PlaylistPage {
        String name = "";
        int unrangedLength;
        int rawItemCount;
        boolean loadingContents;
        final List<String> trackUris = new ArrayList<>();
    }

    private static PlaylistPage parsePlaylistResponse(byte[] bytes) throws IOException {
        PlaylistPage page = new PlaylistPage();
        MornyeWire.Reader resp = new MornyeWire.Reader(bytes);
        while (resp.next()) {
            if (resp.field() != 2) {
                resp.skip();
                continue;
            }
            MornyeWire.Reader data = resp.message();
            while (data.next()) {
                switch (data.field()) {
                    case 1:
                        page.rawItemCount++;
                        MornyeWire.Reader item = data.message();
                        while (item.next()) {
                            if (item.field() == 18) {
                                page.trackUris.add(item.string());
                            } else {
                                item.skip();
                            }
                        }
                        break;
                    case 2:
                        MornyeWire.Reader pl = data.message();
                        while (pl.next()) {
                            if (pl.field() == 1) {
                                MornyeWire.Reader md = pl.message();
                                while (md.next()) {
                                    if (md.field() == 2) page.name = md.string();
                                    else md.skip();
                                }
                            } else {
                                pl.skip();
                            }
                        }
                        break;
                    case 4:
                        page.unrangedLength = (int) data.varint();
                        break;
                    case 6:
                        page.loadingContents = data.varint() != 0;
                        break;
                    default:
                        data.skip();
                }
            }
        }
        return page;
    }

    private static List<MornyeModels.TrackSpec> parseTracksFromMetadataResponse(byte[] bytes, int fieldHint)
            throws IOException {
        List<MornyeModels.TrackSpec> out = new ArrayList<>();
        MornyeWire.Reader root = new MornyeWire.Reader(bytes);
        while (root.next()) {
            if (root.field() != 1) {
                root.skip();
                continue;
            }
            MornyeWire.Reader item = root.message();
            while (item.next()) {
                if (item.field() == 4 || (fieldHint == 1 && item.field() == 4)) {
                    out.add(parseTrack(item.message()));
                } else {
                    item.skip();
                }
            }
        }
        return out;
    }

    private static MornyeModels.TrackSpec parseTrack(MornyeWire.Reader track) throws IOException {
        MornyeModels.TrackSpec spec = new MornyeModels.TrackSpec();
        StringBuilder artists = new StringBuilder();
        while (track.next()) {
            switch (track.field()) {
                case 1:
                    String gid = base62(track.bytes());
                    spec.spotifyId = gid;
                    spec.spotifyUri = "spotify:track:" + gid;
                    break;
                case 2:
                    spec.title = track.string();
                    break;
                case 3:
                    readAlbumSummary(track.message(), spec);
                    break;
                case 4:
                    String artistName = readName(track.message());
                    if (!artistName.isEmpty()) {
                        if (artists.length() > 0) artists.append(", ");
                        artists.append(artistName);
                    }
                    break;
                case 5:
                    spec.trackNumber = (int) track.zigzag();
                    break;
                case 6:
                    spec.discNumber = (int) track.zigzag();
                    break;
                case 7:
                    spec.durationMs = track.zigzag();
                    break;
                case 9:
                    spec.explicit = track.varint() != 0;
                    break;
                case 10:
                    readExternalId(track.message(), spec);
                    break;
                default:
                    track.skip();
            }
        }
        spec.artist = artists.toString();
        if (spec.albumArtist.isEmpty() && !spec.artist.isEmpty()) {
            int comma = spec.artist.indexOf(',');
            spec.albumArtist = comma > 0 ? spec.artist.substring(0, comma).trim() : spec.artist;
        }
        return spec;
    }

    private static void readAlbumSummary(MornyeWire.Reader album, MornyeModels.TrackSpec spec) throws IOException {
        while (album.next()) {
            switch (album.field()) {
                case 1:
                    spec.albumUri = "spotify:album:" + base62(album.bytes());
                    break;
                case 2:
                    spec.album = album.string();
                    break;
                case 3:
                    String aa = readName(album.message());
                    if (!aa.isEmpty() && spec.albumArtist.isEmpty()) spec.albumArtist = aa;
                    break;
                case 6:
                    spec.releaseDate = parseDate(album.message());
                    break;
                case 17:
                    String cover = parseCoverGroupUrl(album.message());
                    if (!cover.isEmpty() && spec.coverUrl.isEmpty()) spec.coverUrl = cover;
                    break;
                default:
                    album.skip();
            }
        }
    }

    private static String parseCoverGroupUrl(MornyeWire.Reader group) throws IOException {
        byte[] bestFileId = null;
        long bestArea = -1;
        while (group.next()) {
            if (group.field() != 1) {
                group.skip();
                continue;
            }
            MornyeWire.Reader img = group.message();
            byte[] fileId = null;
            long width = 0;
            long height = 0;
            int sizeEnum = 0;
            while (img.next()) {
                switch (img.field()) {
                    case 1: fileId = img.bytes(); break;
                    case 2: sizeEnum = (int) img.varint(); break;
                    case 3: width = img.varint(); break;
                    case 4: height = img.varint(); break;
                    default: img.skip();
                }
            }
            long score = (width > 0 && height > 0) ? (width * height) : sizeEnum;
            if (fileId != null && fileId.length > 0 && score >= bestArea) {
                bestArea = score;
                bestFileId = fileId;
            }
        }
        return bestFileId != null ? "https://i.scdn.co/image/" + toHex(bestFileId) : "";
    }

    private static String toHex(byte[] bytes) {
        char[] digits = "0123456789abcdef".toCharArray();
        char[] out = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xff;
            out[i * 2] = digits[v >>> 4];
            out[i * 2 + 1] = digits[v & 0x0f];
        }
        return new String(out);
    }

    private static String parseDate(MornyeWire.Reader date) throws IOException {
        int y = 0, m = 0, d = 0;
        while (date.next()) {
            switch (date.field()) {
                case 1: y = (int) date.zigzag(); break;
                case 2: m = (int) date.zigzag(); break;
                case 3: d = (int) date.zigzag(); break;
                default: date.skip();
            }
        }
        if (y <= 0) return "";
        if (m <= 0) return String.valueOf(y);
        if (d <= 0) return String.format(java.util.Locale.US, "%04d-%02d", y, m);
        return String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m, d);
    }

    private static void readExternalId(MornyeWire.Reader ext, MornyeModels.TrackSpec spec) throws IOException {
        String type = "";
        String id = "";
        while (ext.next()) {
            if (ext.field() == 1) type = ext.string();
            else if (ext.field() == 2) id = ext.string();
            else ext.skip();
        }
        if ("isrc".equalsIgnoreCase(type) && !id.isEmpty()) {
            spec.isrc = id.toUpperCase(java.util.Locale.US);
        }
    }

    private static String readGid(MornyeWire.Reader msg) throws IOException {
        String gid = null;
        while (msg.next()) {
            if (msg.field() == 1) gid = base62(msg.bytes());
            else msg.skip();
        }
        return gid;
    }

    private static String readName(MornyeWire.Reader msg) throws IOException {
        String name = "";
        while (msg.next()) {
            if (msg.field() == 2) name = msg.string();
            else msg.skip();
        }
        return name;
    }

    private static String base62(byte[] raw) {
        if (raw == null || raw.length == 0) return "";
        BigInteger n = new BigInteger(1, raw);
        char[] out = new char[22];
        BigInteger base = BigInteger.valueOf(62);
        for (int i = 21; i >= 0; i--) {
            BigInteger[] dr = n.divideAndRemainder(base);
            out[i] = BASE62.charAt(dr[1].intValue());
            n = dr[0];
        }
        return new String(out);
    }

    private static void mergeTrack(MornyeModels.TrackSpec dst, MornyeModels.TrackSpec src) {
        if (dst.title.isEmpty() && !src.title.isEmpty()) dst.title = src.title;
        if (dst.artist.isEmpty() && !src.artist.isEmpty()) dst.artist = src.artist;
        if (dst.album.isEmpty() && !src.album.isEmpty()) dst.album = src.album;
        if (dst.albumArtist.isEmpty() && !src.albumArtist.isEmpty()) dst.albumArtist = src.albumArtist;
        if (dst.albumUri.isEmpty() && !src.albumUri.isEmpty()) dst.albumUri = src.albumUri;
        if (dst.isrc.isEmpty() && !src.isrc.isEmpty()) dst.isrc = src.isrc;
        if (dst.releaseDate.isEmpty() && !src.releaseDate.isEmpty()) dst.releaseDate = src.releaseDate;
        if (dst.durationMs <= 0 && src.durationMs > 0) dst.durationMs = src.durationMs;
        if (dst.spotifyId.isEmpty() && !src.spotifyId.isEmpty()) dst.spotifyId = src.spotifyId;
        if (dst.coverUrl.isEmpty() && !src.coverUrl.isEmpty()) dst.coverUrl = src.coverUrl;
        if (dst.trackNumber <= 0 && src.trackNumber > 0) dst.trackNumber = src.trackNumber;
        if (dst.discNumber <= 0 && src.discNumber > 0) dst.discNumber = src.discNumber;
        if (!dst.explicit && src.explicit) dst.explicit = true;
    }

    private static byte[] callEsperanto(String method, String uri, byte[] body, long timeoutMs) throws IOException {
        ReflectiveRouter router = activeRouter;
        if (router == null || router.destroyed) {
            throw new IOException("Spotify NativeRouter unavailable");
        }
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<byte[]> ok = new AtomicReference<>();
        AtomicReference<String> err = new AtomicReference<>();
        ReflectiveRouter.Handle handle = router.resolve(method, uri, body, new Callback() {
            @Override
            public void onResponse(int status, byte[] responseBody) {
                if (status >= 200 && status < 300) ok.set(responseBody != null ? responseBody : new byte[0]);
                else err.set("HTTP/Esperanto status " + status);
                latch.countDown();
            }

            @Override
            public void onError(Throwable error) {
                err.set(error != null ? error.getMessage() : "Esperanto error");
                latch.countDown();
            }
        });
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                throw new IOException("Timed out calling " + uri);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted calling " + uri);
        } finally {
            handle.release();
        }
        if (err.get() != null) throw new IOException(err.get());
        return ok.get();
    }

    private interface Callback {
        void onResponse(int status, byte[] body);
        void onError(Throwable error);
    }

    private static final class ReflectiveRouter {
        static final Map<Object, ReflectiveRouter> LIVE =
                Collections.synchronizedMap(new IdentityHashMap<>());

        private final ClassLoader loader;
        private final Object nativeRouter;
        private final Class<?> callbackClass;
        private final Constructor<?> newRequest;
        private final Method resolve;
        private final Method getStatus;
        private final Method getBody;
        private final Method release;
        private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
        volatile boolean destroyed;

        ReflectiveRouter(Object nativeRouter) throws ReflectiveOperationException {
            this.nativeRouter = nativeRouter;
            this.loader = nativeRouter.getClass().getClassLoader();
            Class<?> reqClass = Class.forName("com.spotify.cosmos.cosmos.Request", false, loader);
            this.callbackClass = Class.forName("com.spotify.cosmos.cosmos.ResolveCallback", false, loader);
            Class<?> respClass = Class.forName("com.spotify.cosmos.cosmos.Response", false, loader);
            this.newRequest = reqClass.getConstructor(String.class, String.class, byte[].class);
            this.resolve = nativeRouter.getClass().getMethod("resolve", reqClass, callbackClass);
            this.getStatus = respClass.getMethod("getStatus");
            this.getBody = respClass.getMethod("getBody");
            this.release = Class.forName("com.spotify.cosmos.cosmos.Lifetime", false, loader).getMethod("release");
            LIVE.put(nativeRouter, this);
        }

        final class Handle {
            private final Object lifetime;
            private final Object proxy;
            private final java.util.concurrent.atomic.AtomicBoolean released =
                    new java.util.concurrent.atomic.AtomicBoolean(false);

            Handle(Object lifetime, Object proxy) {
                this.lifetime = lifetime;
                this.proxy = proxy;
            }

            void release() {
                if (!released.compareAndSet(false, true)) return;
                LIVE_CALLBACKS.remove(proxy);
                if (lifetime != null) {
                    try {
                        release.invoke(lifetime);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        Handle resolve(String action, String uri, byte[] body, Callback cb) throws IOException {
            final Object[] proxyHolder = new Object[1];
            Object proxy = Proxy.newProxyInstance(loader, new Class<?>[] { callbackClass }, (self, method, args) -> {
                String name = method.getName();
                if ("onResolved".equals(name) && args != null && args.length == 1) {
                    LIVE_CALLBACKS.remove(proxyHolder[0]);
                    try {
                        int status = (Integer) getStatus.invoke(args[0]);
                        byte[] respBody = (byte[]) getBody.invoke(args[0]);
                        cb.onResponse(status, respBody);
                    } catch (Throwable t) {
                        cb.onError(t);
                    }
                    return null;
                }
                if ("onError".equals(name)) {
                    LIVE_CALLBACKS.remove(proxyHolder[0]);
                    cb.onError(args != null && args.length > 0 && args[0] instanceof Throwable ? (Throwable) args[0] : null);
                    return null;
                }
                if ("toString".equals(name)) return "FilmCraftCosmosCallback";
                if ("hashCode".equals(name)) return System.identityHashCode(self);
                if ("equals".equals(name)) return args != null && args.length == 1 && self == args[0];
                return null;
            });
            proxyHolder[0] = proxy;
            LIVE_CALLBACKS.add(proxy);
            try {
                Object req = newRequest.newInstance(action, uri, body);
                Object lifetime;
                lock.readLock().lock();
                try {
                    if (destroyed) {
                        LIVE_CALLBACKS.remove(proxy);
                        throw new IOException("Spotify router destroyed");
                    }
                    lifetime = resolve.invoke(nativeRouter, req, proxy);
                } finally {
                    lock.readLock().unlock();
                }
                return new Handle(lifetime, proxy);
            } catch (InvocationTargetException e) {
                LIVE_CALLBACKS.remove(proxy);
                throw new IOException("Cosmos resolve failed", e.getCause());
            } catch (ReflectiveOperationException e) {
                LIVE_CALLBACKS.remove(proxy);
                throw new IOException("Cosmos reflection failed", e);
            }
        }

        void destroy() {
            lock.writeLock().lock();
            try {
                destroyed = true;
            } finally {
                lock.writeLock().unlock();
            }
        }
    }

    private static Object readField(Object obj, String name) {
        if (obj == null) return null;
        Class<?> c = obj.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static String readStringField(Object obj, String name) {
        Object v = readField(obj, name);
        return v instanceof String ? (String) v : "";
    }

    private static int readIntField(Object obj, String name) {
        Object v = readField(obj, name);
        return v instanceof Number ? ((Number) v).intValue() : 0;
    }

    private static boolean readBoolField(Object obj, String name) {
        Object v = readField(obj, name);
        return v instanceof Boolean && (Boolean) v;
    }

    private static String invokeString(Object obj, String method) {
        if (obj == null) return null;
        try {
            Method m = obj.getClass().getMethod(method);
            Object res = m.invoke(obj);
            return res instanceof String ? (String) res : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String extractImageGroupUrl(Object imageGroup) {
        for (String field : new String[] { "xlargeLink_", "largeLink_", "standardLink_", "smallLink_" }) {
            String v = readStringField(imageGroup, field);
            if (!v.isEmpty()) return normalizeSpotifyImageUri(v);
        }
        return null;
    }

    private static String normalizeSpotifyImageUri(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        if (raw.startsWith("http://") || raw.startsWith("https://")) return raw;
        if (raw.startsWith("spotify:image:")) {
            return "https://i.scdn.co/image/" + raw.substring("spotify:image:".length());
        }
        return raw;
    }
}
