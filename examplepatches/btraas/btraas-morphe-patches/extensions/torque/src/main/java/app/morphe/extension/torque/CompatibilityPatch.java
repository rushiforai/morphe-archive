package app.morphe.extension.torque;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import android.graphics.RectF;
import android.graphics.Rect;
import android.graphics.Paint;
import android.graphics.Canvas;
import android.widget.TextView;
import android.widget.CheckedTextView;
import android.view.ViewGroup;
import android.view.View;
import android.graphics.Color;
import android.content.res.TypedArray;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.util.Log;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Replaces behavior that Torque relied on and that current Android versions removed. */
@SuppressWarnings({"unused", "deprecation"})
public final class CompatibilityPatch {
    private static final String TAG = "morphe: torque";

    /** Permissions that were granted on install when the app was written, and the Android version that added them. */
    private static final Object[][] RUNTIME_PERMISSIONS = {
            {Manifest.permission.ACCESS_FINE_LOCATION, 23},
            {Manifest.permission.ACCESS_COARSE_LOCATION, 23},
            {Manifest.permission.WRITE_EXTERNAL_STORAGE, 23},
            {Manifest.permission.READ_PHONE_STATE, 23},
            // Only asked for when the target SDK patch declares them.
            {"android.permission.BLUETOOTH_CONNECT", 31},
            {"android.permission.BLUETOOTH_SCAN", 31},
            {"android.permission.POST_NOTIFICATIONS", 33},
            {"android.permission.ACCESS_LOCAL_NETWORK", 37},
    };

    private static final String STORAGE_PERMISSION = Manifest.permission.WRITE_EXTERNAL_STORAGE;

    private CompatibilityPatch() {
    }

    /** Replaced by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    private static final String PREFERENCES = "morphe";
    private static final String PERMISSIONS_ASKED = "permissionsAsked";

    /** The main screen that was closed to ask for permissions first. */
    private static volatile Activity deferredMainScreen;

    /** The user chose to start the app without all the permissions. */
    private static volatile boolean startWithoutPermissions;

    /**
     * Injection point. Called by the main screen after super.onCreate(). Returns true if the main
     * screen closed itself to ask for permissions first, as the app sets itself up only when it starts.
     */
    public static boolean deferStartup(Activity mainScreen) {
        try {
            if (startWithoutPermissions || !needsPermissions(mainScreen)) return false;

            deferredMainScreen = mainScreen;
            Intent ask = new Intent(mainScreen, PermissionActivity.class);
            ask.putExtra(PermissionActivity.EXTRA_START_INTENT, new Intent(mainScreen.getIntent()));
            mainScreen.startActivity(ask);
            mainScreen.finish();
            return true;
        } catch (Exception ex) {
            Log.e(TAG, "Could not ask for permissions", ex);
            return false;
        }
    }

    /** Injection point. Called by the main screen before onDestroy(). True if it closed itself before setting up. */
    public static boolean isDeferred(Activity mainScreen) {
        return mainScreen == deferredMainScreen;
    }

    private static boolean needsPermissions(Activity activity) throws PackageManager.NameNotFoundException {
        if (!hasStorage(activity)) return true;
        boolean asked = activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(PERMISSIONS_ASKED, false);
        return !asked && !missingPermissions(activity).isEmpty();
    }

    /** Called when the user has answered, or chosen to go on without the permissions. */
    static void startWithPermissionsAsked(Activity activity) {
        activity.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putBoolean(PERMISSIONS_ASKED, true).apply();
        startWithoutPermissions = true;
    }

    /** Runtime permissions that were granted on install when the app was written, and are not granted. */
    static List<String> missingPermissions(Context context) throws PackageManager.NameNotFoundException {
        boolean allFilesAccess = usesAllFilesAccess(context);
        List<String> declared = declaredPermissions(context);

        List<String> missing = new ArrayList<>();
        for (Object[] permission : RUNTIME_PERMISSIONS) {
            String name = (String) permission[0];
            if (Build.VERSION.SDK_INT < (Integer) permission[1] || !declared.contains(name)) continue;
            // Has no effect once the app targets Android 11.
            if (allFilesAccess && name.equals(STORAGE_PERMISSION)) continue;
            if (context.checkSelfPermission(name) != PackageManager.PERMISSION_GRANTED) missing.add(name);
        }
        return missing;
    }

    /** Android 11 and later only give shared storage to apps with "All files access". */
    static boolean usesAllFilesAccess(Context context) {
        return Build.VERSION.SDK_INT >= 30 && context.getApplicationInfo().targetSdkVersion >= 30;
    }

    static boolean hasStorage(Context context) {
        if (usesAllFilesAccess(context)) return Environment.isExternalStorageManager();
        return context.checkSelfPermission(STORAGE_PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    private static List<String> declaredPermissions(Context context) throws PackageManager.NameNotFoundException {
        String[] requested = context.getPackageManager()
                .getPackageInfo(context.getPackageName(), PackageManager.GET_PERMISSIONS).requestedPermissions;
        return requested == null ? new ArrayList<>() : Arrays.asList(requested);
    }

    static void openAllFilesAccessSettings(Activity activity) {
        try {
            activity.startActivity(new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                    Uri.parse("package:" + activity.getPackageName())));
        } catch (Exception ex) {
            activity.startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
        }
    }

    /**
     * Injection point. Replaces Notification.setLatestEventInfo(), removed in Android 6.
     * Returns a new notification, as a built one can no longer be given a title.
     */
    public static Notification setLatestEventInfo(Notification original, Context context,
                                                  CharSequence title, CharSequence text,
                                                  PendingIntent intent) {
        Notification notification = new Notification.Builder(context)
                .setSmallIcon(original.icon)
                .setTicker(original.tickerText)
                .setWhen(original.when)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(intent)
                .build();
        notification.flags |= original.flags;
        return notification;
    }

    /** Injection point. Replaces Uri.fromFile() where the app shares a file. */
    public static Uri shareUri(File file) {
        Context context = Network.context();
        return context == null ? Uri.fromFile(file) : ShareProvider.uriFor(context, file);
    }

    /** Injection point. Replaces Intent.createChooser(), so the chosen app can read shared files. */
    public static Intent createChooser(Intent target, CharSequence title) {
        target.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return Intent.createChooser(target, title);
    }

    // region Map position

    private static volatile boolean mapHasFix;
    private static Method mapDraw;
    private static Paint mapWaitingPaint;

    /**
     * Injection point. The dashboard map waits for three GPS fixes before it moves,
     * so it knows from the GPS latitude whether there is a position to show yet.
     *
     * @param value the GPS latitude, or null when there is none yet.
     */
    public static Object mapLatitude(Object value) {
        mapHasFix = value != null;
        return value;
    }

    /**
     * Injection point. Replaces the map view's draw call in the dashboard map. Until there is
     * a GPS position, the map would show the sea off Africa (0, 0), so it shows a spinner instead.
     */
    public static void drawMap(Object mapView, Canvas canvas) throws Throwable {
        if (mapHasFix) {
            try {
                if (mapDraw == null) {
                    mapDraw = mapView.getClass().getMethod("\u02ca", Canvas.class);
                }
                mapDraw.invoke(mapView, canvas);
            } catch (InvocationTargetException ex) {
                throw ex.getCause();
            }
            return;
        }

        Rect area = canvas.getClipBounds();
        float size = Math.min(area.width(), area.height());
        if (size <= 0) return;
        if (mapWaitingPaint == null) {
            mapWaitingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            mapWaitingPaint.setTextAlign(Paint.Align.CENTER);
        }
        Paint paint = mapWaitingPaint;
        float cx = area.exactCenterX(), cy = area.exactCenterY();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF202124);
        canvas.drawRect(area, paint);

        float radius = size / 10f;
        float spinnerY = cy - size / 14f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(radius / 4f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0x33FFFFFF);
        canvas.drawCircle(cx, spinnerY, radius, paint);
        paint.setColor(0xFF8AB4F8);
        float start = (System.currentTimeMillis() % 1000) * 360f / 1000f;
        canvas.drawArc(new RectF(cx - radius, spinnerY - radius, cx + radius, spinnerY + radius),
                start, 90f, false, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFE8EAED);
        paint.setTextSize(size / 13f);
        canvas.drawText("Waiting for GPS", cx, spinnerY + radius + size / 9f, paint);
    }

    // endregion

    // region Bluetooth device list

    /** Darker than the app's cyan, which is hard to read on a light dialog. */
    private static final int DEVICE_ADDRESS_COLOR = 0xFF0277BD;
    private static final int TORQUE_ADDRESS_COLOR = 0xFF00C4FF;

    /**
     * Injection point. Replaces View.setBackgroundColor() on the rows of the Bluetooth device list.
     * The rows were made for a dark dialog, white on near black, but the dialog is light,
     * so they take the dialog's own background and text colors instead.
     */
    public static void styleDeviceRow(View row, int color) {
        row.setBackgroundColor(Color.TRANSPARENT);
        TypedArray theme = row.getContext().obtainStyledAttributes(new int[]{android.R.attr.textColorPrimary});
        ColorStateList primary = theme.getColorStateList(0);
        theme.recycle();
        recolor(row, primary);
    }

    private static void recolor(View view, ColorStateList primary) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) recolor(group.getChildAt(i), primary);
        } else if (view instanceof TextView && !(view instanceof CheckedTextView)) {
            TextView text = (TextView) view;
            // The name is white, the address cyan.
            if (text.getCurrentTextColor() == Color.WHITE) {
                if (primary != null) text.setTextColor(primary);
            } else if (text.getCurrentTextColor() == TORQUE_ADDRESS_COLOR) {
                text.setTextColor(DEVICE_ADDRESS_COLOR);
            }
        }
    }

    // endregion
}
