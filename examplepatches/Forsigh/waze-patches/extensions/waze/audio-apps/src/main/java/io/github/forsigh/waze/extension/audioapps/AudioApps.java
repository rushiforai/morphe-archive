package io.github.forsigh.waze.extension.audioapps;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The audio apps the user picked inside Waze, kept in Waze's own storage. Called from injected smali.
 *
 * Waze only offers audio partners from its server roster. A picked app is added to Waze's partner map
 * at runtime ({@link #addTo}), answered as installed ({@link #isCustom}), and drawn with its own icon.
 * A synthetic "Add app" entry sits in the same list; tapping it opens the picker instead of connecting.
 */
public final class AudioApps {

    /** Not a real package: the marker of the "Add app" row. */
    public static final String ADD_ENTRY = "forsigh.audioapps.add";

    /** Audio-only scope flag (no transport bits, so no partner consent dialog). */
    private static final int SCOPE_AUDIO = 0x200000;

    private static final String TAG = "AudioApps";
    private static final String PREFS = "forsigh_audio_apps";
    private static final String KEY_PACKAGES = "packages";
    static final String MEDIA_BROWSER_ACTION = "android.media.browse.MediaBrowserService";
    private static final Map<String, Object> ENTRIES = new HashMap<>();

    private AudioApps() {
    }

    static Context appContext() {
        try {
            return (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static Set<String> enabled(Context context) {
        return new HashSet<>(prefs(context).getStringSet(KEY_PACKAGES, Collections.<String>emptySet()));
    }

    static void setEnabled(Context context, String packageName, boolean on) {
        Set<String> set = enabled(context);
        if (on) {
            set.add(packageName);
        } else {
            set.remove(packageName);
        }
        prefs(context).edit().putStringSet(KEY_PACKAGES, set).commit();
    }

    /**
     * Settings-page list: the "Add app" tile belongs to the audio panel only, and a tile that does
     * nothing there would only confuse, so it is dropped from the list the page is about to show.
     * Never throws.
     */
    @SuppressWarnings("rawtypes")
    public static void hideTile(List list) {
        if (list == null) {
            return;
        }
        try {
            for (int i = list.size() - 1; i >= 0; i--) {
                Object entry = list.get(i);
                java.lang.reflect.Field packageName = entry.getClass().getDeclaredField("a");
                packageName.setAccessible(true);
                if (ADD_ENTRY.equals(packageName.get(entry))) {
                    list.remove(i);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not hide the Add app tile", t);
        }
    }

    /** Whether this package is one of ours: a picked app, or the "Add app" row. */

    /**
     * Appends one partner entry to a list Waze is about to return, skipping duplicates. Called from
     * the patch for the package typed into the row's options, which is not in the picker's list.
     */
    public static void addIfMissing(List list, Object entry) {
        try {
            if (list == null || entry == null) {
                return;
            }
            if (!list.contains(entry)) {
                list.add(entry);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not append the manual audio app", t);
        }
    }

    public static boolean isCustom(String packageName) {
        if (packageName == null) {
            return false;
        }
        if (ADD_ENTRY.equals(packageName)) {
            return true;
        }
        try {
            Context context = appContext();
            return context != null && enabled(context).contains(packageName);
        } catch (Throwable t) {
            return false;
        }
    }

    /** A player button pressed while the picked app was gone, replayed once Waze is connected again. */
    private static final long WAKE_TIMEOUT_MS = 20_000;
    private static final Object WAKE_LOCK = new Object();
    private static String wakePackage;
    private static String wakeCommand;
    private static long wakeAt;

    /**
     * Player button hook: {@code current} is the audio app Waze shows, {@code connected} whether its
     * media service is still bound, {@code command} the name of the call the button makes. When the
     * picked app's process is gone, the press is remembered and true tells the caller to reconnect
     * instead; {@link #onTransportReady} then replays it. Never throws.
     */
    public static boolean wake(String current, boolean connected, String command) {
        try {
            if (connected || current == null || command == null || ADD_ENTRY.equals(current) || !isCustom(current)) {
                return false;
            }
            synchronized (WAKE_LOCK) {
                wakePackage = current;
                wakeCommand = command;
                wakeAt = android.os.SystemClock.elapsedRealtime();
            }
            Log.i(TAG, "Reconnecting " + current + " for a player button");
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not reconnect the audio app", t);
            return false;
        }
    }

    /**
     * Media connection hook: {@code connection} (package {@code packageName}) has its transport controls
     * again. Replays the button pressed while the app was gone, if it was for this app. Never throws.
     */
    public static void onTransportReady(Object connection, String packageName) {
        String command;
        synchronized (WAKE_LOCK) {
            command = wakeCommand;
            boolean fresh = android.os.SystemClock.elapsedRealtime() - wakeAt <= WAKE_TIMEOUT_MS;
            if (command == null || !fresh || packageName == null || !packageName.equals(wakePackage)) {
                if (!fresh) {
                    wakeCommand = null;
                    wakePackage = null;
                }
                return;
            }
            wakeCommand = null;
            wakePackage = null;
        }
        try {
            connection.getClass().getMethod(command).invoke(connection);
        } catch (Throwable t) {
            Log.w(TAG, "Could not replay the player button", t);
        }
    }

    /** Whether a tap on this tile is a tap on the picked app Waze is connected to right now. */
    public static boolean isCurrent(String tapped, String current) {
        return tapped != null && tapped.equals(current) && !ADD_ENTRY.equals(tapped) && isCustom(tapped);
    }

    static String labelOf(Context context, String packageName) {
        try {
            PackageManager pm = context.getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString();
        } catch (Throwable t) {
            return packageName;
        }
    }

    /**
     * Put every picked app, then the "Add app" tile, into Waze's partner map. Never throws: this runs
     * inside Waze's own list building, so a failure here must cost the entries, not the app.
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void addTo(Map map) {
        try {
            Context context = appContext();
            if (context == null || map == null) {
                return;
            }
            for (String packageName : enabled(context)) {
                if (!isInstalled(context, packageName)) {
                    continue;
                }
                map.put(packageName, entry(packageName, labelOf(context, packageName),
                        "https://play.google.com/store/apps/details?id=" + packageName));
            }
            map.put(ADD_ENTRY, entry(ADD_ENTRY, Texts.addTile(), ""));
        } catch (Throwable t) {
            Log.w(TAG, "Could not add the audio apps to Waze's partner list", t);
        }
    }

    /**
     * One entry per package for the whole process. Each new entry asks Waze's server for an icon it
     * does not have, and the list is rebuilt every time the panel shows. Only called under Waze's
     * partner model lock, like the map itself.
     */
    private static Object entry(String packageName, String appName, String installUrl)
            throws ReflectiveOperationException {
        synchronized (ENTRIES) {
            Object entry = ENTRIES.get(packageName);
            if (entry == null) {
                entry = newEntry(packageName, appName, installUrl);
                ENTRIES.put(packageName, entry);
            }
            return entry;
        }
    }

    /** Waze's partner entry (com.waze.sdk.av on 5.29). Its constructor is package-private, hence reflection. */
    private static Object newEntry(String packageName, String appName, String installUrl)
            throws ReflectiveOperationException {
        Constructor<?> constructor = Class.forName("com.waze.sdk.av").getDeclaredConstructor(
                String.class, String.class, int.class, String.class, byte[].class);
        constructor.setAccessible(true);
        return constructor.newInstance(packageName, appName, SCOPE_AUDIO, installUrl, null);
    }

    private static boolean isInstalled(Context context, String packageName) {
        try {
            context.getPackageManager().getPackageInfo(packageName, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /** Media apps on this phone (those Android Auto could browse): package to label, sorted by label. */
    static Map<String, String> installedMediaApps(Context context) {
        TreeMap<String, String> sorted = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        List<ResolveInfo> services = context.getPackageManager()
                .queryIntentServices(new Intent(MEDIA_BROWSER_ACTION), 0);
        for (ResolveInfo info : services) {
            String packageName = info.serviceInfo.packageName;
            if (packageName.equals(context.getPackageName())) {
                continue;
            }
            // Label first so the order is alphabetical; the package keeps equal labels apart.
            sorted.put(labelOf(context, packageName) + "\u0000" + packageName, packageName);
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            String key = entry.getKey();
            result.put(entry.getValue(), key.substring(0, key.indexOf('\u0000')));
        }
        return result;
    }

    /** Tap on a partner row. Returns true when the tap was ours and Waze must do nothing. */
    public static boolean handleClick(String packageName) {
        if (!ADD_ENTRY.equals(packageName)) {
            return false;
        }
        try {
            Context context = appContext();
            if (context != null) {
                Intent intent = new Intent(context, AudioAppPickerActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not open the audio app picker", t);
        }
        // Ours either way: the tile must never be handed to Waze's connect code.
        return true;
    }

    /** Launcher icon of an installed app, or null. */
    static Drawable launcherIcon(Context context, String packageName) {
        try {
            return context.getPackageManager().getApplicationIcon(packageName);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Ordering hook for Waze's list comparator: the "Add app" tile always comes last. Returns a
     * non-zero comparison result when one of the two entries is the tile, 0 to let Waze decide.
     */
    public static int addTileOrder(String first, String second) {
        if (ADD_ENTRY.equals(first)) {
            return ADD_ENTRY.equals(second) ? 0 : 1;
        }
        return ADD_ENTRY.equals(second) ? -1 : 0;
    }

    /** Icon for a row of ours, or null to let Waze draw its own. */
    public static Drawable iconFor(Context context, String packageName) {
        try {
            if (!isCustom(packageName)) {
                return null;
            }
            return ADD_ENTRY.equals(packageName) ? addTileIcon(context) : launcherIcon(context, packageName);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * The "Add app" tile, in the language of Waze's own "+ New" chip: a dark disc, a Waze-blue ring and
     * a Waze-blue plus with round caps.
     */
    private static Drawable addTileIcon(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(96 * density);
        float center = size / 2f;
        float ring = 3f * density;
        int blue = Color.parseColor("#0099FF");
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.parseColor("#303134"));
        canvas.drawCircle(center, center, center, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(ring);
        paint.setColor(blue);
        canvas.drawCircle(center, center, center - ring / 2f, paint);
        paint.setStrokeWidth(5f * density);
        paint.setStrokeCap(Paint.Cap.ROUND);
        float arm = size * 0.19f;
        canvas.drawLine(center - arm, center, center + arm, center, paint);
        canvas.drawLine(center, center - arm, center, center + arm, paint);
        return new BitmapDrawable(context.getResources(), bitmap);
    }
}
