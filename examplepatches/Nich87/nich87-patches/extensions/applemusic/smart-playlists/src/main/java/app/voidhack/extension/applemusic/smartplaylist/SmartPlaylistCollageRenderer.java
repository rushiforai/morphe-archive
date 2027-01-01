package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.MusicLibrary;
import app.voidhack.extension.applemusic.shared.LibraryArtwork;
import app.voidhack.extension.applemusic.shared.AmpCatalog;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistCollage.Song;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistLibrary.Track;

final class SmartPlaylistCollageRenderer {
    private SmartPlaylistCollageRenderer() {}

    static List<Song> songs(Context app, SmartPlaylist rule, AtomicBoolean stop)
            throws IOException, ReflectiveOperationException {
        MusicLibrary music = new MusicLibrary(stop);
        List<Track> tracks = rule == null ? SmartPlaylistLibrary.allSongs(music, stop)
                : SmartPlaylistLibrary.read(rule, stop, System.nanoTime());
        List<Song> songs = new ArrayList<>(tracks.size());
        // Bound the number of native ItemInfo handles held by queryArtworkUrls.
        for (int start = 0; start < tracks.size(); start += 128) {
            music.checkCancelled();
            List<Track> batch = tracks.subList(start, Math.min(start + 128, tracks.size()));
            List<Long> ids = new ArrayList<>(batch.size());
            for (Track track : batch) ids.add(track.persistentId);
            Map<Long, String> urls = music.queryArtworkUrls(ids);
            for (int i = 0; i < batch.size(); i++) {
                music.checkCancelled();
                Track track = batch.get(i);
                long pid = ids.get(i);
                String url = urls.get(pid);
                if (url == null) url = track.label("getImageUrl");
                songs.add(song(app.getPackageName(), track, pid, url));
            }
        }
        return songs;
    }

    private static Song song(String pkg, Track track, long pid, String url) {
        String album = track.label("getCollectionName");
        String artist = track.label("getArtistName");
        String token = track.label("getArtworkToken");
        boolean video = "2".equals(track.label("getContentType"));
        long albumPid = 0;
        try {
            albumPid = Long.parseLong(track.label("getCollectionPersistentId"));
        } catch (NumberFormatException ignored) {
            // Some library entries have only track artwork.
        }
        String content = LibraryArtwork.contentArtworkUri(pkg, pid, albumPid, video, token);
        String fallback = albumPid == 0 || video ? ""
                : LibraryArtwork.contentArtworkUri(pkg, pid, 0, false, token);
        String key = albumPid != 0 ? "album:" + albumPid : url.startsWith("http") ? url
                : !album.isEmpty() ? artist + "\n" + album : !token.isEmpty() ? token : track.key;
        return new Song(track.key, track.label("getTitle"), artist, album, key, content, fallback, url);
    }

    static Bitmap load(Context app, Song song, int size) {
        Bitmap image = song.content.isEmpty() ? null
                : LibraryArtwork.decodeContentArtwork(app, song.content, size);
        if (image == null && !song.trackContent.isEmpty()) {
            image = LibraryArtwork.decodeContentArtwork(app, song.trackContent, size);
        }
        if (image != null) return image;
        String url = AmpCatalog.normalizeArtworkUrl(song.url, size, 1024);
        return url.isEmpty() ? null : LibraryArtwork.downloadBitmap(url);
    }

    static Bitmap render(Context app, List<Song> songs, AtomicBoolean stop) {
        int[] order = SmartPlaylistCollage.slotIndices(songs.size());
        int size = order.length == 1 ? 1024 : 512;
        Bitmap result = Bitmap.createBitmap(1024, 1024, Bitmap.Config.ARGB_8888);
        boolean complete = false;
        try {
            Canvas canvas = new Canvas(result);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            for (int i = 0; i < songs.size(); i++) {
                if (stop.get()) return null;
                Bitmap image = load(app, songs.get(i), size);
                try {
                    for (int j = 0; j < order.length; j++) {
                        if (order[j] != i) continue;
                        int x = j % 2 * size, y = j / 2 * size;
                        Rect target = new Rect(x, y, x + size, y + size);
                        if (image == null) {
                            int id = app.getResources().getIdentifier("placeholder_emptyplaylist", "drawable", app.getPackageName());
                            Drawable placeholder = id == 0 ? new SmartPlaylistIcon(SmartPlaylistIcon.Symbol.LIST,
                                    0xff8e8e93, size) : app.getDrawable(id);
                            placeholder.setBounds(target);
                            placeholder.draw(canvas);
                        } else {
                            int side = Math.min(image.getWidth(), image.getHeight());
                            int left = (image.getWidth() - side) / 2, top = (image.getHeight() - side) / 2;
                            canvas.drawBitmap(image, new Rect(left, top, left + side, top + side), target, paint);
                        }
                    }
                } finally {
                    if (image != null) image.recycle();
                }
            }
            complete = true;
            return result;
        } finally {
            if (!complete) result.recycle();
        }
    }
}
