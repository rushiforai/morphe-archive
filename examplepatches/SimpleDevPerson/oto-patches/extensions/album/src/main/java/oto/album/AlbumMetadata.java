package oto.album;

import android.util.Log;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public final class AlbumMetadata {
    private static final ThreadLocal<AlbumMetadata> PARSING = new ThreadLocal<>();
    private static final int MAX_TRACKS = 1000;
    private static volatile JsonReader api;

    private String artist = "";
    private final List<Tracklist.CatalogTrack> tracks = new ArrayList<>();

    private AlbumMetadata() {}

    public static void begin() {
        PARSING.set(new AlbumMetadata());
        Log.d("OtoAlbumTracks", "Lettura risposta album");
    }

    public static void finish(String title) {
        AlbumMetadata album = PARSING.get();
        PARSING.remove();
        if (album != null) Log.d("OtoAlbumTracks", "Tracce ricevute: " + album.tracks.size());
        if (album != null && !album.tracks.isEmpty()) {
            AlbumRuntime.publish(title, album.artist, album.tracks);
        }
    }

    // Called at the generated Moshi adapter's unknown-field branch. The previous
    // selectName left the current property buffered, so we can test it again.
    public static boolean readField(Object reader) {
        AlbumMetadata album = PARSING.get();
        if (album == null) return false;
        JsonReader input = input(reader);
        switch (input.select(reader, input.albumFields)) {
            case 0:
                album.artist = input.artist(reader);
                return true;
            case 1:
                input.tracks(reader, album.tracks);
                return true;
            default:
                return false;
        }
    }

    private static JsonReader input(Object reader) {
        JsonReader current = api;
        if (current != null) return current;
        try {
            current = new JsonReader(reader.getClass().getClassLoader());
            api = current;
            return current;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Lettore dei metadati Oto non disponibile", e);
        }
    }

    private static final class JsonReader {
        private final Method beginArray, endArray, beginObject, endObject, more;
        private final Method nextString, peek, selectName, skipName, skipValue;
        private final Object albumFields, trackListFields, trackFields, nameField, rankField;

        JsonReader(ClassLoader loader) throws ReflectiveOperationException {
            Class<?> type = Class.forName("і٘", false, loader);
            Class<?> options = Class.forName("іٖ", false, loader);
            Method of = options.getMethod("a\u0300", String[].class);
            albumFields = fields(of, "artist", "tracks");
            trackListFields = fields(of, "track");
            trackFields = fields(of, "name", "artist", "duration", "@attr");
            nameField = fields(of, "name");
            rankField = fields(of, "rank");
            beginArray = type.getMethod("a\u0300");
            beginObject = type.getMethod("a\u0308");
            endArray = type.getMethod("a\u030e");
            endObject = type.getMethod("a\u0316");
            more = type.getMethod("a\u0317");
            nextString = type.getMethod("a\u033f");
            peek = type.getMethod("a\u0340");
            selectName = type.getMethod("a\u0343", options);
            skipName = type.getMethod("a\u0345");
            skipValue = type.getMethod("a\u0346");
        }

        private Object fields(Method factory, String... names) throws ReflectiveOperationException {
            return factory.invoke(null, (Object) names);
        }

        private Object call(Method method, Object reader, Object... args) {
            try {
                return method.invoke(reader, args);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException) throw (RuntimeException) cause;
                throw new IllegalStateException(cause);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }

        private String token(Object reader) { return ((Enum<?>) call(peek, reader)).name(); }
        private int select(Object reader, Object fields) { return (int) call(selectName, reader, fields); }
        private boolean more(Object reader) { return (boolean) call(more, reader); }

        private String text(Object reader) {
            String token = token(reader);
            if (token.equals("STRING") || token.equals("NUMBER")) return (String) call(nextString, reader);
            call(skipValue, reader);
            return "";
        }

        private int number(Object reader) {
            try { return Math.max(0, Integer.parseInt(text(reader))); }
            catch (NumberFormatException ignored) { return 0; }
        }

        private void skipField(Object reader) {
            call(skipName, reader);
            call(skipValue, reader);
        }

        private String artist(Object reader) {
            if (!token(reader).equals("BEGIN_OBJECT")) return text(reader);
            call(beginObject, reader);
            String artist = "";
            while (more(reader)) {
                if (select(reader, nameField) == 0) artist = text(reader);
                else skipField(reader);
            }
            call(endObject, reader);
            return artist;
        }

        private int rank(Object reader) {
            if (!token(reader).equals("BEGIN_OBJECT")) return number(reader);
            call(beginObject, reader);
            int rank = 0;
            while (more(reader)) {
                if (select(reader, rankField) == 0) rank = number(reader);
                else skipField(reader);
            }
            call(endObject, reader);
            return rank;
        }

        private void tracks(Object reader, List<Tracklist.CatalogTrack> tracks) {
            if (!token(reader).equals("BEGIN_OBJECT")) {
                call(skipValue, reader);
                return;
            }
            call(beginObject, reader);
            while (more(reader)) {
                if (select(reader, trackListFields) != 0) {
                    skipField(reader);
                    continue;
                }
                if (token(reader).equals("BEGIN_ARRAY")) {
                    call(beginArray, reader);
                    while (more(reader)) track(reader, tracks);
                    call(endArray, reader);
                } else {
                    track(reader, tracks);
                }
            }
            call(endObject, reader);
        }

        private void track(Object reader, List<Tracklist.CatalogTrack> tracks) {
            if (tracks.size() >= MAX_TRACKS || !token(reader).equals("BEGIN_OBJECT")) {
                call(skipValue, reader);
                return;
            }
            call(beginObject, reader);
            String title = "", artist = "";
            int rank = 0, seconds = 0;
            while (more(reader)) {
                switch (select(reader, trackFields)) {
                    case 0: title = text(reader); break;
                    case 1: artist = artist(reader); break;
                    case 2: seconds = number(reader); break;
                    case 3: rank = rank(reader); break;
                    default: skipField(reader); break;
                }
            }
            call(endObject, reader);
            if (!Tracklist.normalize(title).isEmpty()) {
                tracks.add(new Tracklist.CatalogTrack(title, artist, rank > 0 ? rank : tracks.size() + 1, seconds * 1000L));
            }
        }
    }
}
