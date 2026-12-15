package app.streamiocast.extension;

import android.net.Uri;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/**
 * Called from the player libraries inside Stremio when a stream starts or ends. Their class and
 * method names are fixed (native code calls them by name), so the patch finds them without
 * Stremio's obfuscated names. Everything here goes through reflection, and a failure only hides
 * the cast button.
 */
@SuppressWarnings("unused")
public final class PlayerHook {
    private PlayerHook() {
    }

    // region libVLC: org.videolan.libvlc.MediaPlayer, through its native methods

    /** Before {@code MediaPlayer.nativeSetMedia(media)} and {@code nativeNewFromMedia(media, window)}. */
    public static void onVlcMedia(Object player, Object media) {
        try {
            if (player == null) return;
            if (media == null) {
                CastButton.onStreamEnded(player);
                return;
            }
            // nativeGetMrl is native, so R8 kept its name; getUri is the fallback.
            Object mrl = callDeclared(media, "nativeGetMrl");
            Uri uri = mrl instanceof String ? Uri.parse((String) mrl) : null;
            if (uri == null) {
                Object value = callDeclared(media, "getUri");
                if (value instanceof Uri) uri = (Uri) value;
            }
            if (uri == null || uri.getScheme() == null || !uri.getScheme().startsWith("http")) return;
            CastButton.onStream(uri, new VlcAdapter(player));
        } catch (Throwable t) {
            Log.w(CastHook.TAG, "libVLC hook failed", t);
        }
    }

    /** Before {@code MediaPlayer.nativeStop()} and {@code nativeRelease()}. */
    public static void onVlcStop(Object player) {
        CastButton.onStreamEnded(player);
    }

    /** Calls a method declared in the object's class or a superclass, private ones included. */
    private static Object callDeclared(Object target, String name, Object... args) throws Exception {
        Method method = findDeclared(target.getClass(), name, args.length);
        if (method == null) return null;
        method.setAccessible(true);
        return method.invoke(target, args);
    }

    private static Method findDeclared(Class<?> type, String name, int parameters) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            for (Method method : c.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getParameterTypes().length == parameters) return method;
            }
        }
        return null;
    }

    private static final class VlcAdapter implements PlayerAdapter {
        private final WeakReference<Object> player;

        VlcAdapter(Object player) {
            this.player = new WeakReference<>(player);
        }

        @Override
        public long positionMs() {
            Object result = call("getTime");
            return result instanceof Long ? (Long) result : -1;
        }

        @Override
        public void pause() {
            call("pause");
        }

        @Override
        public void play() {
            call("nativePlay");
        }

        @Override
        public void seekTo(long positionMs) {
            call("nativeSetTime", positionMs, true);
        }

        @Override
        public boolean isReleased() {
            // nativeStop and nativeRelease end the stream through onVlcStop.
            return player.get() == null;
        }

        @Override
        public boolean owns(Object p) {
            return p != null && p == player.get();
        }

        private Object call(String name, Object... args) {
            Object p = player.get();
            if (p == null) return null;
            try {
                return callDeclared(p, name, args);
            } catch (Throwable t) {
                Log.w(CastHook.TAG, "libVLC " + name + " failed", t);
                return null;
            }
        }
    }

    // endregion

    // region mpv: MPVLib, called with static methods

    /** Before every {@code MPVLib.command(String[])} call. */
    public static void onMpvCommand(String[] args) {
        try {
            if (args == null || args.length == 0) return;
            if ("loadfile".equals(args[0]) && args.length > 1 && args[1] != null && args[1].contains("://")) {
                Class<?> mpvLib = Class.forName(CastConfig.mpvLibClass());
                CastButton.onStream(Uri.parse(args[1]), new MpvAdapter(mpvLib));
            } else if ("stop".equals(args[0]) || "quit".equals(args[0])) {
                CastButton.onStreamEnded(null);
            }
        } catch (Throwable t) {
            Log.w(CastHook.TAG, "mpv hook failed", t);
        }
    }

    /** Before every {@code MPVLib.destroy()} call. */
    public static void onMpvDestroy() {
        CastButton.onStreamEnded(null);
    }

    private static final class MpvAdapter implements PlayerAdapter {
        private final Class<?> mpvLib;

        MpvAdapter(Class<?> mpvLib) {
            this.mpvLib = mpvLib;
        }

        @Override
        public long positionMs() {
            try {
                Object seconds = mpvLib.getMethod("getPropertyDouble", String.class).invoke(null, "time-pos");
                return seconds instanceof Number ? Math.round(((Number) seconds).doubleValue() * 1000) : -1;
            } catch (Throwable t) {
                Log.w(CastHook.TAG, "mpv time-pos failed", t);
                return -1;
            }
        }

        @Override
        public void pause() {
            setPause(true);
        }

        @Override
        public void play() {
            setPause(false);
        }

        private void setPause(boolean pause) {
            try {
                Method set = find("setPropertyBoolean", String.class, boolean.class, Boolean.class);
                set.invoke(null, "pause", pause);
            } catch (Throwable t) {
                Log.w(CastHook.TAG, "mpv pause failed", t);
            }
        }

        @Override
        public boolean owns(Object player) {
            // MPVLib is static: there is one mpv player.
            return true;
        }

        @Override
        public void seekTo(long positionMs) {
            try {
                mpvLib.getMethod("command", String[].class).invoke(null,
                        (Object) new String[]{"seek", String.valueOf(positionMs / 1000.0), "absolute"});
            } catch (Throwable t) {
                Log.w(CastHook.TAG, "mpv seek failed", t);
            }
        }

        @Override
        public boolean isReleased() {
            // The stop and destroy hooks end the stream; idle-active is true once no file is loaded.
            try {
                Object idle = mpvLib.getMethod("getPropertyBoolean", String.class).invoke(null, "idle-active");
                return idle instanceof Boolean && (Boolean) idle;
            } catch (Throwable t) {
                return false;
            }
        }

        private Method find(String name, Class<?> first, Class<?>... secondOptions) throws NoSuchMethodException {
            for (Class<?> second : secondOptions) {
                try {
                    return mpvLib.getMethod(name, first, second);
                } catch (NoSuchMethodException ignored) {
                    // Try the next signature.
                }
            }
            throw new NoSuchMethodException(name);
        }
    }

    // endregion
}
