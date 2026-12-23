package app.dka.extension.bridge;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * Sends the id of the video that starts playing in the patched YouTube / YouTube Music app to the
 * DKA-Kizzy app (explicit broadcast to its package). DKA-Kizzy turns the id into the video link and
 * the original thumbnail for its Discord Rich Presence.
 * <p>
 * The id comes from the "video changed" callbacks that the Morphe patches already provide, found by
 * reflection so this extension needs no compile-time dependency on them and no bytecode hook:
 * <ul>
 *   <li>YouTube: the public add-on API, AddOnApi.addVideoIdListener(Consumer&lt;String&gt;).</li>
 *   <li>YouTube Music: VideoInformation.addVideoIdListener(VideoIdListener), implemented with a proxy.</li>
 * </ul>
 * If none of these classes exists in the app (no Morphe patch that uses video information was
 * applied), nothing is registered and nothing is sent.
 */
public final class DkaBridge {
    static final String TAG = "DkaBridge";

    private static final String TARGET_PACKAGE = "com.dka.kizzy";
    private static final String ACTION = "com.dka.kizzy.YOUTUBE_VIDEO";
    private static final String EXTRA_VIDEO_ID = "video_id";
    private static final String EXTRA_PACKAGE = "package";

    private static final String YOUTUBE_ADD_ON_API = "app.morphe.extension.youtube.addon.AddOnApi";
    private static final String MUSIC_VIDEO_INFORMATION = "app.morphe.extension.music.shared.VideoInformation";

    private static final Pattern VIDEO_ID = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final long SAME_ID_MIN_INTERVAL_MS = 2000;

    /**
     * Classes that hold Morphe's own "Discord Rich Presence" switch (DISCORD_RPC_ENABLED). Newer
     * Morphe keeps one switch shared by YouTube and YouTube Music; older YouTube Music had its own.
     */
    private static final String[] MORPHE_DISCORD_RPC_SETTINGS = {
            "app.morphe.extension.shared.settings.SharedYouTubeSettings",
            "app.morphe.extension.music.settings.Settings",
    };

    private static volatile Context context;
    private static String lastVideoId = "";
    private static long lastSentAt;
    private static boolean checkedMorpheDiscordRpc;

    private DkaBridge() {
    }

    static void register(Context providerContext) {
        if (providerContext == null) return;
        Context app = providerContext.getApplicationContext();
        context = app != null ? app : providerContext;

        if (registerYouTube()) {
            Log.i(TAG, "registered with the YouTube add-on API");
        } else if (registerMusic()) {
            Log.i(TAG, "registered with the YouTube Music video information");
        } else {
            Log.w(TAG, "no Morphe video id API found; apply a Morphe patch that uses video information");
        }
    }

    private static boolean registerYouTube() {
        try {
            Class<?> api = Class.forName(YOUTUBE_ADD_ON_API);
            Method add = api.getMethod("addVideoIdListener", Consumer.class);
            Consumer<String> listener = DkaBridge::send;
            add.invoke(null, listener);
            return true;
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            return false;
        } catch (Throwable t) {
            Log.w(TAG, "YouTube add-on registration failed", t);
            return false;
        }
    }

    private static boolean registerMusic() {
        try {
            Class<?> information = Class.forName(MUSIC_VIDEO_INFORMATION);
            Class<?> listenerType = Class.forName(MUSIC_VIDEO_INFORMATION + "$VideoIdListener");
            Object listener = Proxy.newProxyInstance(
                    listenerType.getClassLoader(),
                    new Class<?>[]{listenerType},
                    new VideoIdHandler());
            information.getMethod("addVideoIdListener", listenerType).invoke(null, listener);
            return true;
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            return false;
        } catch (Throwable t) {
            Log.w(TAG, "YouTube Music registration failed", t);
            return false;
        }
    }

    /** Implements VideoInformation.VideoIdListener.newVideoId(String) through a proxy. */
    private static final class VideoIdHandler implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            String name = method.getName();
            if ("newVideoId".equals(name) && args != null && args.length == 1 && args[0] instanceof String) {
                send((String) args[0]);
                return null;
            }
            // java.lang.Object methods of the proxy.
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("equals".equals(name)) return args != null && args.length == 1 && proxy == args[0];
            if ("toString".equals(name)) return "DkaBridge.VideoIdHandler";
            return null;
        }
    }

    /**
     * Morphe's YouTube and YouTube Music have their own built-in Discord Rich Presence patch. With it
     * switched on together with DKA-Kizzy, two presences would be put on the same Discord profile, so
     * this logs a warning (once). It is checked on the first video, never at app start: Morphe's
     * Settings classes need the app context, and touching them earlier could break Morphe's own
     * start-up. Everything here is reflection and failures are ignored, so it works with any Morphe
     * version.
     */
    private static void warnIfMorpheDiscordRpcIsOn() {
        synchronized (DkaBridge.class) {
            if (checkedMorpheDiscordRpc) return;
            checkedMorpheDiscordRpc = true;
        }
        for (String settingsClass : MORPHE_DISCORD_RPC_SETTINGS) {
            try {
                Object setting = Class.forName(settingsClass).getField("DISCORD_RPC_ENABLED").get(null);
                Object value = setting.getClass().getMethod("get").invoke(setting);
                if (Boolean.TRUE.equals(value)) {
                    Log.w(TAG, "Morphe's own Discord Rich Presence is also on. Both it and DKA-Kizzy show a "
                            + "presence on your Discord profile: switch one of them off.");
                    return;
                }
            } catch (Throwable ignored) {
                // this class or setting does not exist in this Morphe version: try the next one
            }
        }
    }

    /** Sends the id to DKA-Kizzy. The same id is not sent again within two seconds. */
    static void send(String videoId) {
        try {
            Context ctx = context;
            if (ctx == null || videoId == null || !VIDEO_ID.matcher(videoId).matches()) return;

            long now = System.currentTimeMillis();
            synchronized (DkaBridge.class) {
                if (videoId.equals(lastVideoId) && now - lastSentAt < SAME_ID_MIN_INTERVAL_MS) return;
                lastVideoId = videoId;
                lastSentAt = now;
            }

            warnIfMorpheDiscordRpcIsOn();

            Intent intent = new Intent(ACTION);
            intent.setPackage(TARGET_PACKAGE);
            intent.putExtra(EXTRA_VIDEO_ID, videoId);
            intent.putExtra(EXTRA_PACKAGE, ctx.getPackageName());
            ctx.sendBroadcast(intent);
        } catch (Throwable t) {
            Log.w(TAG, "could not send the video id", t);
        }
    }
}
