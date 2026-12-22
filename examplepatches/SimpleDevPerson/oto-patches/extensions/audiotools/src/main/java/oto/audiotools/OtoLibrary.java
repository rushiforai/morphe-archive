package oto.audiotools;

import android.net.Uri;
import android.os.CancellationSignal;
import android.provider.MediaStore;

import java.io.IOException;
import java.lang.reflect.Method;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

final class OtoLibrary {
    private static final Pattern ACCENTS = Pattern.compile("\\p{M}+");

    private OtoLibrary() {}

    static List<Song> snapshot(CancellationSignal cancellation) throws IOException {
        try {
            List<?> indexed = current();
            if (indexed == null) throw new IOException("La libreria di Oto si sta ancora caricando. Riprova tra poco.");
            Class<?> type = Class.forName("com.piyush.music.models.Song");
            Method uri = type.getMethod("getSongUri");
            Method path = type.getMethod("getPath");
            Method title = type.getMethod("getTitle");
            Method artist = type.getMethod("getDisplayArtistName");
            Method album = type.getMethod("getAlbumName");
            Map<Uri, Song> songs = new LinkedHashMap<>();
            for (Object item : indexed) {
                if (cancellation != null) cancellation.throwIfCanceled();
                if (!type.isInstance(item)) continue;
                Uri file = (Uri) uri.invoke(item);
                String local = (String) path.invoke(item);
                if (file == null || !MediaStore.AUTHORITY.equals(file.getAuthority())
                        || local == null || !local.startsWith("/")) continue;
                songs.putIfAbsent(file, new Song(item, file, local, (String) title.invoke(item),
                        (String) artist.invoke(item), (String) album.invoke(item)));
            }
            return new ArrayList<>(songs.values());
        } catch (ReflectiveOperationException | LinkageError error) {
            throw new IOException("Impossibile leggere la libreria di Oto", error);
        }
    }

    // Linked to the same repository snapshot that Oto passes to native search.
    private static List<?> current() {
        return null;
    }

    static String normalize(CharSequence text) {
        return ACCENTS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("")
                .toLowerCase(Locale.ROOT).trim();
    }

    static final class Song {
        final Object nativeSong;
        final Uri uri;
        final String path;
        final String title;
        final String detail;
        final String search;

        Song(Object nativeSong, Uri uri, String path, String title, String artist, String album) {
            this.nativeSong = nativeSong;
            this.uri = uri;
            this.path = path;
            this.title = title == null || title.isEmpty() ? path.substring(path.lastIndexOf('/') + 1) : title;
            artist = artist == null ? "" : artist;
            album = album == null ? "" : album;
            detail = artist.isEmpty() || album.isEmpty() ? artist + album : artist + " · " + album;
            search = normalize(this.title + " " + artist + " " + album);
        }
    }
}
