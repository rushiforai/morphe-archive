package app.streamiocast.extension;

import android.net.Uri;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hooks in Stremio's own player interface, which its ExoPlayer, libVLC and mpv engines all
 * implement. Its names are obfuscated, so the patch finds them and hands them over in
 * {@link CastConfig#stremioPlayer()}, as {@code method=name;...|field=name;...}:
 * <ul>
 *   <li>methods: load (Uri, long), tracks (list), track (track), subDelay (long), position, play,
 *       pause, seek (long);</li>
 *   <li>fields of the track class: type (an enum: AUDIO, TEXT, VIDEO), id, uri, label, language.</li>
 * </ul>
 * Every hook only reads, and a failure only hides the cast button or the subtitles.
 */
@SuppressWarnings("unused")
public final class StremioPlayer {
    private static Map<String, String> methods;
    private static Map<String, String> fields;

    private StremioPlayer() {
    }

    /** Start of {@code load(Uri uri, long startMs)}. */
    public static void onLoad(Object player, Uri uri, long startMs) {
        try {
            if (player == null || uri == null || uri.getScheme() == null || !uri.getScheme().startsWith("http")) return;
            // Stremio's YouTube engine gets a page link, not a video the Chromecast can play.
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            if (host.endsWith("youtube.com") || host.endsWith("youtu.be")) return;
            Adapter adapter = Adapter.of(player);
            adapter.released = false;
            CastButton.onStream(uri, adapter);
        } catch (Throwable t) {
            Log.w(CastHook.TAG, "Player load hook failed", t);
        }
    }

    /** Start of {@code tracks(list)}: the addon subtitles, with their links. */
    public static void onTracks(Object player, Object list) {
        try {
            if (player == null || !(list instanceof List)) return;
            Adapter adapter = Adapter.of(player);
            for (Object track : (List<?>) list) {
                String id = string(track, "id");
                String url = uriString(track);
                if (id != null && url != null) adapter.subtitleLinks.put(id, url);
            }
        } catch (Throwable t) {
            Log.w(CastHook.TAG, "Player tracks hook failed", t);
        }
    }

    /** Start of {@code track(track)}: an audio or subtitle track is selected; null turns subtitles off. */
    public static void onTrack(Object player, Object track) {
        try {
            if (player == null) return;
            Adapter adapter = Adapter.of(player);
            if (track == null) {
                adapter.subtitle = null;
                Log.i(CastHook.TAG, "Subtitles off");
                return;
            }
            Object type = value(track, "type");
            if (!(type instanceof Enum) || !"TEXT".equals(((Enum<?>) type).name())) return;
            String id = string(track, "id");
            String url = uriString(track);
            // ExoPlayer selects addon subtitles by id, without the link; embedded ones keep their own.
            if (url == null && id != null && !Boolean.TRUE.equals(value(track, "embedded"))) {
                url = adapter.subtitleLinks.get(id);
            }
            if (url == null) {
                // A subtitle inside the video file: the Chromecast cannot be sent it.
                adapter.subtitle = null;
                Log.i(CastHook.TAG, "Subtitles: embedded track " + id + ", not castable");
                return;
            }
            adapter.subtitle = new Subtitle(url, string(track, "label"), string(track, "language"), 0);
            Log.i(CastHook.TAG, "Subtitles: " + url);
        } catch (Throwable t) {
            Log.w(CastHook.TAG, "Player track hook failed", t);
        }
    }

    /** Start of {@code subDelay(long ms)}. */
    public static void onSubtitleDelay(Object player, long delayMs) {
        try {
            if (player == null) return;
            // Stremio may set the delay before or after it selects the subtitle.
            Adapter.of(player).subtitleDelayMs = delayMs;
        } catch (Throwable t) {
            Log.w(CastHook.TAG, "Player subtitle delay hook failed", t);
        }
    }

    /** Start of {@code release()}. (Not stop(): libVLC's stop() only pauses.) */
    public static void onRelease(Object player) {
        if (player == null) return;
        Adapter adapter = Adapter.existing(player);
        if (adapter != null) {
            adapter.released = true;
            // Stremio sets the subtitles of the next stream again, before or after loading it.
            adapter.subtitle = null;
            adapter.subtitleDelayMs = 0;
            adapter.subtitleLinks.clear();
        }
        CastButton.onStreamEnded(player);
    }

    // region Names from the patch

    private static synchronized String method(String role) {
        if (methods == null) parse();
        return methods.get(role);
    }

    private static synchronized String field(String role) {
        if (fields == null) parse();
        return fields.get(role);
    }

    private static void parse() {
        methods = new HashMap<>();
        fields = new HashMap<>();
        String[] parts = CastConfig.stremioPlayer().split("\\|", -1);
        parseInto(methods, parts[0]);
        if (parts.length > 1) parseInto(fields, parts[1]);
    }

    static void parseInto(Map<String, String> map, String spec) {
        for (String entry : spec.split(";")) {
            int eq = entry.indexOf('=');
            if (eq > 0 && eq < entry.length() - 1) map.put(entry.substring(0, eq), entry.substring(eq + 1));
        }
    }

    private static Object value(Object target, String role) throws Exception {
        String name = field(role);
        if (name == null || target == null) return null;
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                // Look in the superclass.
            }
        }
        return null;
    }

    private static String string(Object target, String role) throws Exception {
        Object v = value(target, role);
        return v == null ? null : v.toString();
    }

    private static String uriString(Object track) throws Exception {
        Object uri = value(track, "uri");
        if (uri == null) return null;
        String s = uri.toString();
        return s.startsWith("http://") || s.startsWith("https://") ? s : null;
    }

    // endregion

    /** A subtitle the player shows, to send to the Chromecast. */
    static final class Subtitle {
        final String url;
        final String label;
        final String language;
        final long delayMs;

        Subtitle(String url, String label, String language, long delayMs) {
            this.url = url;
            this.label = label;
            this.language = language;
            this.delayMs = delayMs;
        }
    }

    /**
     * Controls one of Stremio's player objects, for the cast button: hands over the position and
     * subtitle, pauses it, and moves it to where casting stopped. One per player; the player keeps
     * it alive.
     */
    static final class Adapter {
        private static final Map<Object, Adapter> ALL = new WeakHashMap<>();

        private final WeakReference<Object> player;
        final Map<String, String> subtitleLinks = new ConcurrentHashMap<>();
        /** The selected subtitle, without the delay (that is {@link #subtitleDelayMs}). */
        volatile Subtitle subtitle;
        volatile long subtitleDelayMs;
        volatile boolean released;

        private Adapter(Object player) {
            this.player = new WeakReference<>(player);
        }

        static synchronized Adapter of(Object player) {
            Adapter a = ALL.get(player);
            if (a == null) {
                a = new Adapter(player);
                ALL.put(player, a);
            }
            return a;
        }

        static synchronized Adapter existing(Object player) {
            return ALL.get(player);
        }

        /** @return The playback position in ms, or -1 if unknown. */
        long positionMs() {
            Object v = call("position");
            return v instanceof Long ? (Long) v : -1;
        }

        void pause() {
            call("pause");
        }

        void play() {
            call("play");
        }

        void seekTo(long positionMs) {
            call("seek", positionMs);
        }

        boolean isReleased() {
            return released || player.get() == null;
        }

        boolean owns(Object p) {
            return p != null && p == player.get();
        }

        /** @return The subtitle on screen with a link the Chromecast can load, or null. */
        Subtitle subtitle() {
            Subtitle s = subtitle;
            return s == null ? null : new Subtitle(s.url, s.label, s.language, subtitleDelayMs);
        }

        private Object call(String role, Object... args) {
            Object p = player.get();
            String name = method(role);
            if (p == null || name == null) return null;
            try {
                for (Method m : p.getClass().getMethods()) {
                    if (!m.getName().equals(name) || m.getParameterTypes().length != args.length) continue;
                    if (args.length == 1 && m.getParameterTypes()[0] != long.class) continue;
                    return m.invoke(p, args);
                }
                Log.w(CastHook.TAG, "Player has no method " + name + " (" + role + ")");
            } catch (Throwable t) {
                Log.w(CastHook.TAG, "Player " + role + " failed", t);
            }
            return null;
        }
    }
}
