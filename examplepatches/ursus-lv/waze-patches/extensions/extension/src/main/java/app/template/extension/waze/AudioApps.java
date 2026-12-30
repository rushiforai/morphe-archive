package app.template.extension.waze;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Messenger;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lets Waze's audio player control apps that are not on the list of Waze's server.
 *
 * Waze plays through the media browser service of an app, which Android Auto uses too. Waze's own
 * partners also contain Waze's SDK, but only to answer that they are there. The patch gives that
 * answer for the apps that the user picks.
 *
 * Reflection is used because most of these names are minified and differ between Waze versions. The
 * patches write the ones of the patched version into {@link WazeNames}.
 */
@SuppressWarnings("unused")
public final class AudioApps {
    private static final String TAG = "AudioApps";

    private static final String PREFERENCES = "morphe_audio_apps";
    private static final String PICKED = "picked";
    private static final String MEDIA_SERVICE = "android.media.browse.MediaBrowserService";

    /** Waze connects to Spotify in a way of its own. */
    private static final String SPOTIFY = "com.spotify.music";
    /** Takes the place of a package name for the button that opens the page. */
    private static final String ADD_BUTTON = "morphe_add_audio_app";

    /** The right to be controlled by Waze, without any right to get data from Waze. */
    private static final int AUDIO_ONLY = 0x200000;
    /** For the buttons of the player, which are on a dark background. */
    private static final int PLAYER_COLOR = 0xFF33CCFF;

    /** How long a press of a button waits for the app to start. */
    private static final long PRESS_TIMEOUT_MS = 20_000;
    /** How long an app gets to answer before a press starts another attempt. */
    private static final long RECONNECT_TIMEOUT_MS = 5_000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** The packages that the patch answers for. Read without a lock from Waze's code. */
    private static final Set<String> active =
            Collections.newSetFromMap(new ConcurrentHashMap<>());
    /** Waze's objects for these packages. */
    private static final Map<String, Object> partners = new HashMap<>();
    /** Waze's own objects that were replaced because Waze does not show them. */
    private static final Map<String, Object> replaced = new HashMap<>();
    private static Object addButton;
    /** Whether Waze has its list, so is running. */
    private static volatile boolean isLoaded;

    // Only used on the main thread.
    private static Press press;
    private static Object pressedConnection;
    private static long pressedAt;
    private static long reconnectedAt;

    private AudioApps() {
    }

    interface Press {
        void run() throws Exception;
    }

    // region List of apps

    /** Called by the patch when Waze makes or reads its list, with the lock for it. */
    public static synchronized void addTo(Map<String, Object> list) {
        if (list == null) return;
        isLoaded = true;
        try {
            Context context = PatchSettings.application();
            Set<String> picked = picked(context);
            for (String app : new HashSet<>(partners.keySet())) {
                if (!picked.contains(app) || !hasPlayer(context, app)) remove(list, app);
            }
            for (String app : picked) {
                try {
                    add(context, list, app);
                } catch (Throwable t) {
                    remove(list, app);
                    Log.e(TAG, "Could not add " + app, t);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Could not add the audio apps", t);
        }
    }

    private static void add(Context context, Map<String, Object> list, String app) throws Exception {
        Object partner = partners.get(app);
        Object current = list.get(app);
        if (current != null && current == partner) return;
        if (!hasPlayer(context, app)) return;

        // Waze has made a new list. The patch must not answer for the app while this is checked.
        active.remove(app);
        replaced.remove(app);
        if (current != null) {
            if (isShownByWaze(context, current)) {
                partners.remove(app);
                return;
            }
            replaced.put(app, current);
        }
        // Before the object is made, because that asks Waze's server for an icon otherwise.
        active.add(app);
        if (partner == null) {
            partner = partner(app, label(context, app), AUDIO_ONLY,
                    bitmap(context, context.getPackageManager().getApplicationIcon(app)));
            partners.put(app, partner);
        }
        list.put(app, partner);
    }

    private static void remove(Map<String, Object> list, String app) {
        active.remove(app);
        Object partner = partners.remove(app);
        Object original = replaced.remove(app);
        if (partner == null || list.get(app) != partner) return;
        if (original != null) {
            list.put(app, original);
        } else {
            list.remove(app);
        }
    }

    /** Waze shows an app if its server allows that and the app contains Waze's SDK. */
    private static boolean isShownByWaze(Context context, Object partner) throws Exception {
        Object app = WazeTypes.property(partner, "Partner.package");
        return (Boolean) WazeNames.type("Partners")
                .getMethod(WazeNames.get("Partners.isShown"), int.class, String.class)
                .invoke(null, WazeTypes.property(partner, "Partner.rights"), app)
                && (Boolean) partner.getClass()
                .getMethod(WazeNames.get("Partner.isInstalled"), Context.class).invoke(partner, context);
    }

    private static Object partner(String app, String name, int rights, Drawable icon) throws Exception {
        Class<?> type = WazeNames.type("Partner");
        Constructor<?> constructor = type.getDeclaredConstructor(
                String.class, String.class, int.class, String.class, byte[].class);
        constructor.setAccessible(true);
        Object partner = constructor.newInstance(app, name, rights, null, null);
        Field field = type.getDeclaredField(WazeNames.get("Partner.icon"));
        field.setAccessible(true);
        field.set(partner, icon);
        return partner;
    }

    /** Called by the patch with the sorted apps that the audio player shows. */
    public static synchronized void addButton(List<Object> apps) {
        try {
            if (addButton == null) {
                Context context = PatchSettings.application();
                addButton = partner(ADD_BUTTON, "Add app", 0, addIcon(context));
            }
            apps.add(addButton);
        } catch (Throwable t) {
            Log.e(TAG, "Could not add the button", t);
        }
    }

    /** Called by the patch when an app in the audio player is tapped. */
    public static boolean openPage(View view, String app) {
        if (!ADD_BUTTON.equals(app)) return false;
        try {
            Context context = view.getContext();
            context.startActivity(new Intent(context, AudioAppsActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Throwable t) {
            Log.e(TAG, "Could not open the page", t);
        }
        return true;
    }

    /** Waze reads the size of a bitmap, which not every icon of an app has. */
    private static Drawable bitmap(Context context, Drawable icon) {
        int size = Math.round(96 * context.getResources().getDisplayMetrics().density);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        icon.setBounds(0, 0, size, size);
        icon.draw(new Canvas(bitmap));
        return new BitmapDrawable(context.getResources(), bitmap);
    }

    private static Drawable addIcon(Context context) {
        BitmapDrawable icon = (BitmapDrawable) bitmap(context,
                new PatchIcon("M 12 7 L 12 17 M 7 12 L 17 12", 0xFFFFFFFF, 24));
        Bitmap plus = icon.getBitmap();
        Bitmap result = Bitmap.createBitmap(plus.getWidth(), plus.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xFF0075E3);
        float radius = plus.getWidth() / 2f;
        canvas.drawCircle(radius, radius, radius, paint);
        canvas.drawBitmap(plus, 0, 0, null);
        return new BitmapDrawable(context.getResources(), result);
    }

    // endregion

    // region Choice

    /** An app on the phone that can be controlled. */
    static final class App {
        final String id;
        final String name;
        final Drawable icon;
        final boolean isPicked;
        /** Waze already offers the app without the patch. */
        final boolean isShownByWaze;

        App(String id, String name, Drawable icon, boolean isPicked, boolean isShownByWaze) {
            this.id = id;
            this.name = name;
            this.icon = icon;
            this.isPicked = isPicked;
            this.isShownByWaze = isShownByWaze;
        }
    }

    /** Sorted by name. Slow, because it loads the icons. */
    static Iterable<App> installed() throws Exception {
        Application context = PatchSettings.application();
        PackageManager packages = context.getPackageManager();
        Set<String> picked = picked(context);
        Map<String, App> apps = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (ResolveInfo service : packages.queryIntentServices(new Intent(MEDIA_SERVICE), 0)) {
            String id = service.serviceInfo.packageName;
            if (!service.serviceInfo.exported || id.equals(context.getPackageName())
                    || id.equals(SPOTIFY)) {
                continue;
            }
            String name = label(context, id);
            // Two apps can have the same name.
            apps.put(name + "\n" + id, new App(id, name, packages.getApplicationIcon(id),
                    picked.contains(id), isShownByWaze(context, id)));
        }
        return apps.values();
    }

    private static boolean isShownByWaze(Context context, String app) {
        if (!isLoaded || active.contains(app)) return false;
        try {
            Object partner = WazeNames.type("Partners")
                    .getMethod(WazeNames.get("Partners.get"), String.class).invoke(null, app);
            // Waze returns an object without a package for an app that it does not know.
            return partner != null && app.equals(WazeTypes.property(partner, "Partner.package"))
                    && isShownByWaze(context, partner);
        } catch (Throwable t) {
            Log.e(TAG, "Could not check " + app, t);
            return false;
        }
    }

    /** Must be called on the main thread. */
    static void pick(String app, boolean isPicked) {
        try {
            SharedPreferences preferences = preferences(PatchSettings.application());
            Set<String> picked = new HashSet<>(preferences.getStringSet(PICKED, Collections.emptySet()));
            if (isPicked) picked.add(app);
            else picked.remove(app);
            preferences.edit().putStringSet(PICKED, picked).apply();

            if (!isLoaded) return;
            Object partner;
            synchronized (AudioApps.class) {
                partner = partners.get(app);
            }
            // Stops the app if Waze is connected to it.
            if (!isPicked && partner != null) {
                WazeTypes.call(partner, WazeNames.get("Partner.disconnect"));
            }
            // Waze reads its list again, and the patch changes it then.
            Object manager = manager();
            WazeTypes.call(manager, WazeNames.get("Manager.refresh"));
        } catch (Throwable t) {
            Log.e(TAG, "Could not change the audio apps", t);
            ThemePacks.toast("Could not change the audio apps");
        }
    }

    private static Set<String> picked(Context context) {
        return preferences(context).getStringSet(PICKED, Collections.emptySet());
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static boolean hasPlayer(Context context, String app) {
        return !context.getPackageManager()
                .queryIntentServices(new Intent(MEDIA_SERVICE).setPackage(app), 0).isEmpty();
    }

    private static String label(Context context, String app) throws Exception {
        PackageManager packages = context.getPackageManager();
        return packages.getApplicationLabel(packages.getApplicationInfo(app, 0)).toString();
    }

    // endregion

    // region Connection

    /** Whether the patch answers for the app. Called by the patch where Waze looks for its SDK. */
    public static boolean isActive(String app) {
        return app != null && active.contains(app);
    }

    /** Called by the patch instead of asking the app to connect. Does what Waze does on its answer. */
    public static boolean connect(String app, String token) {
        try {
            Bundle options = new Bundle();
            options.putInt("themeColor", PLAYER_COLOR);
            Object manager = manager();
            Method connect = manager.getClass().getDeclaredMethod(WazeNames.get("Manager.connect"),
                    Resources.class, String.class, String.class, Bundle.class, Messenger.class);
            connect.setAccessible(true);
            return (Boolean) connect.invoke(manager, PatchSettings.application().getResources(),
                    app, token, options, null);
        } catch (Throwable t) {
            Log.e(TAG, "Could not connect to " + app, t);
            return false;
        }
    }

    private static Object manager() throws Exception {
        return WazeNames.type("Manager").getMethod(WazeNames.get("Manager.instance")).invoke(null);
    }

    // Android can stop an app that is not playing. Waze then keeps a connection that does nothing.
    // The methods below are called by the patch when Waze sends something to an app.

    public static void onPlay(Object connection) {
        onPress(connection, "Connection.play");
    }

    /** Waze still shows the pause button when an app was stopped while it played. */
    public static void onPause(Object connection) {
        onPress(connection, "Connection.play");
    }

    public static void onNext(Object connection) {
        onPress(connection, "Connection.next");
    }

    public static void onPrevious(Object connection) {
        onPress(connection, "Connection.previous");
    }

    public static void onPlayItem(Object connection, String id, Bundle extras) {
        onPress(connection, () -> {
            Method play = connection.getClass()
                    .getMethod(WazeNames.get("Connection.playItem"), String.class, Bundle.class);
            play.setAccessible(true);
            play.invoke(connection, id, extras);
        });
    }

    private static void onPress(Object connection, String key) {
        onPress(connection, () -> WazeTypes.call(connection, WazeNames.get(key)));
    }

    /** Connects again if the app is gone, and then does what was pressed. */
    private static void onPress(Object connection, Press action) {
        try {
            if (!isActive(connection)
                    || WazeTypes.property(connection, "Connection.controls") != null) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            boolean isConnecting = connection == pressedConnection
                    && now - reconnectedAt < RECONNECT_TIMEOUT_MS;
            press = action;
            pressedConnection = connection;
            pressedAt = now;
            if (isConnecting) return;
            reconnectedAt = now;
            WazeTypes.call(connection, WazeNames.get("Connection.close"));
            WazeTypes.call(connection, WazeNames.get("Connection.open"));
        } catch (Throwable t) {
            Log.e(TAG, "Could not connect again", t);
        }
    }

    /** Called by the patch when an app has accepted the connection, before Waze gets its controls. */
    public static void onConnected(Object callback) {
        MAIN.post(() -> {
            try {
                Object connection = WazeTypes.property(callback, "ConnectionCallback.connection");
                if (press == null || connection != pressedConnection) return;
                Press action = press;
                press = null;
                pressedConnection = null;
                if (SystemClock.elapsedRealtime() - pressedAt < PRESS_TIMEOUT_MS
                        && WazeTypes.property(connection, "Connection.controls") != null) {
                    action.run();
                }
            } catch (Throwable t) {
                Log.e(TAG, "Could not repeat the press", t);
            }
        });
    }

    /** Called by the patch when an app has refused the connection, which Waze does not show. */
    public static void onRefused(Object callback) {
        try {
            Object connection = WazeTypes.property(callback, "ConnectionCallback.connection");
            if (!isActive(connection)) return;
            press = null;
            pressedConnection = null;
            String app = (String) WazeTypes.property(connection, "Connection.package");
            ThemePacks.toast(label(PatchSettings.application(), app) + " does not let Waze control it");
        } catch (Throwable t) {
            Log.e(TAG, "Could not show that the app refused", t);
        }
    }

    static boolean isActive(Object connection) throws Exception {
        return isActive((String) WazeTypes.property(connection, "Connection.package"));
    }

    // endregion
}
