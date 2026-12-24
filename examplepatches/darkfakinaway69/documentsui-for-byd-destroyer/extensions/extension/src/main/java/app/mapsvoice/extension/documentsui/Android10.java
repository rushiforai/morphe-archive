package app.mapsvoice.extension.documentsui;

import android.Manifest;
import android.app.Activity;
import android.app.Application;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.Outline;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.os.UserHandle;
import android.os.ext.SdkExtensions;
import android.provider.DocumentsContract;
import android.util.Log;
import android.view.Display;
import android.view.RoundedCorner;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * "Android 10 support" patch for Google's Files (DocumentsUI): stands in for what Android 10 lacks.
 *
 * The app is built for Android 12 and newer, so the "is this Android 11/12?" checks of its libraries were compiled
 * away and it calls newer Android code directly. The patch sends each of those calls to the method here with the same
 * name, which does the same where Android has it and the closest thing on Android 10 where it doesn't.
 */
@SuppressWarnings("unused")
public final class Android10 {
    private static final String TAG = "FilesAndroid10";
    private static final int REQUEST_STORAGE = 0x5D0C;
    private static final String[] STORAGE = {
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE,
    };
    /** AndroidX's own key for a state description on Android 10 and older. */
    private static final String STATE_DESCRIPTION =
            "androidx.view.accessibility.AccessibilityNodeInfoCompat.STATE_DESCRIPTION_KEY";

    private static Context application;

    private Android10() {
    }

    // Start-up.

    /**
     * Injection point: before anything else in the app. As a system app it may use Android's hidden methods; as an
     * ordinary app it may not. This lifts that limit for this app's process.
     */
    public static void allowHiddenMethods() {
        try {
            Method forName = Class.class.getDeclaredMethod("forName", String.class);
            Method getMethod = Class.class.getDeclaredMethod("getDeclaredMethod", String.class, Class[].class);
            Class<?> vm = (Class<?>) forName.invoke(null, "dalvik.system.VMRuntime");
            Method getRuntime = (Method) getMethod.invoke(vm, "getRuntime", new Class<?>[0]);
            Method exempt = (Method) getMethod.invoke(vm, "setHiddenApiExemptions", new Class<?>[]{String[].class});
            exempt.invoke(getRuntime.invoke(null), (Object) new String[]{"L"});
        } catch (Throwable error) {
            Log.e(TAG, "hidden methods stay blocked", error);
        }
    }

    /** Injection point: the start of the app's onCreate. Asks for storage access when a file screen opens. */
    public static void onCreate(Application app) {
        application = app;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            private boolean asked;
            private boolean granted = hasStorage(app);

            @Override
            public void onActivityResumed(Activity activity) {
                String name = activity.getClass().getSimpleName();
                if (granted || !(name.equals("FilesActivity") || name.equals("PickActivity"))) return;
                if (hasStorage(activity)) {
                    granted = true;
                    StorageProvider.changed(activity);
                } else if (!asked) {
                    asked = true;
                    activity.requestPermissions(STORAGE, REQUEST_STORAGE);
                }
            }

            @Override public void onActivityCreated(Activity activity, Bundle state) { }
            @Override public void onActivityStarted(Activity activity) { }
            @Override public void onActivityPaused(Activity activity) { }
            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
            @Override public void onActivityDestroyed(Activity activity) { }
        });
    }

    static boolean hasStorage(Context context) {
        for (String permission : STORAGE) {
            if (context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    /**
     * Injection point: a storage provider the app is about to read. Reading another app's needs MANAGE_DOCUMENTS,
     * which Android gives only to its own file picker; without it, trying stops the app. Null: skip it.
     */
    public static ProviderInfo readable(ProviderInfo provider) {
        if (provider == null || provider.applicationInfo == null) return provider;
        if (provider.applicationInfo.uid == Process.myUid()) return provider;
        Context context = application;
        return context != null && context.checkSelfPermission("android.permission.MANAGE_DOCUMENTS")
                == PackageManager.PERMISSION_GRANTED ? provider : null;
    }

    /** Injection point: "is this older than Android 11?", in front of library code that needs Android 11. */
    public static boolean beforeAndroid11() {
        return Build.VERSION.SDK_INT < 30;
    }

    /** Injection point: "is this older than Android 12?", in front of library code that needs Android 12. */
    public static boolean beforeAndroid12() {
        return Build.VERSION.SDK_INT < 31;
    }

    // System-only calls an ordinary app isn't allowed to make. The app works without them.

    public static Bundle getCache(ContentResolver resolver, Uri key) {
        return null;
    }

    public static void putCache(ContentResolver resolver, Uri key, Bundle value) {
    }

    public static void setDetectNotResponding(ContentProviderClient client, long timeout) {
    }

    public static void setDetectNotRespondingOnCancel(ContentProviderClient client, long timeout, long cancel) {
    }

    /** The "user@" part is only for another user's files; the app only ever shows this user's. */
    public static Uri buildDocumentUriAsUser(String authority, String documentId, UserHandle user) {
        Uri uri = DocumentsContract.buildDocumentUri(authority, documentId);
        if (user == null || user.equals(Process.myUserHandle())) return uri;
        return uri.buildUpon().encodedAuthority(user.hashCode() + "@" + authority).build();
    }

    // Java collections (Android 11).

    public static List<Object> of(Object a) {
        return Collections.singletonList(a);
    }

    public static List<Object> of(Object a, Object b) {
        return Collections.unmodifiableList(Arrays.asList(a, b));
    }

    public static List<Object> of(Object[] items) {
        return Collections.unmodifiableList(Arrays.asList(items.clone()));
    }

    public static Map<Object, Object> of(Object k1, Object v1, Object k2, Object v2) {
        Map<Object, Object> map = new HashMap<>();
        map.put(k1, v1);
        map.put(k2, v2);
        return Collections.unmodifiableMap(map);
    }

    public static Set<Object> setOf(Object a, Object b, Object c, Object d) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(a, b, c, d)));
    }

    // Screens.

    public static int getExtensionVersion(int extension) {
        return Build.VERSION.SDK_INT < 30 ? 0 : SdkExtensions.getExtensionVersion(extension);
    }

    public static int fontWeightAdjustment(Configuration configuration) {
        // Integer.MAX_VALUE: not set.
        return Build.VERSION.SDK_INT < 31 ? Integer.MAX_VALUE : configuration.fontWeightAdjustment;
    }

    public static void close(TypedArray array) {
        array.recycle();
    }

    @SuppressWarnings("deprecation")
    public static void setPath(Outline outline, Path path) {
        if (Build.VERSION.SDK_INT >= 30) {
            outline.setPath(path);
            return;
        }
        try {
            outline.setConvexPath(path);
        } catch (IllegalArgumentException ignored) {
            // Not convex: no shadow, as Google's library does on Android 10.
        }
    }

    public static RoundedCorner getRoundedCorner(Display display, int position) {
        return Build.VERSION.SDK_INT < 31 ? null : display.getRoundedCorner(position);
    }

    public static RoundedCorner getRoundedCorner(WindowInsets insets, int position) {
        return Build.VERSION.SDK_INT < 31 ? null : insets.getRoundedCorner(position);
    }

    public static CharSequence getStateDescription(View view) {
        return Build.VERSION.SDK_INT < 30 ? null : view.getStateDescription();
    }

    public static void setStateDescription(View view, CharSequence text) {
        if (Build.VERSION.SDK_INT >= 30) view.setStateDescription(text);
    }

    public static CharSequence getStateDescription(AccessibilityNodeInfo node) {
        return Build.VERSION.SDK_INT < 30 ? node.getExtras().getCharSequence(STATE_DESCRIPTION)
                : node.getStateDescription();
    }

    public static void setStateDescription(AccessibilityNodeInfo node, CharSequence text) {
        if (Build.VERSION.SDK_INT < 30) node.getExtras().putCharSequence(STATE_DESCRIPTION, text);
        else node.setStateDescription(text);
    }

    public static AccessibilityAction pressAndHold() {
        return Build.VERSION.SDK_INT < 30 ? null : AccessibilityAction.ACTION_PRESS_AND_HOLD;
    }

    public static AccessibilityAction imeEnter() {
        return Build.VERSION.SDK_INT < 30 ? null : AccessibilityAction.ACTION_IME_ENTER;
    }

    public static void setDecorFitsSystemWindows(Window window, boolean fits) {
        // Before Android 11 the system UI flags, which the library sets as well, do this.
        if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(fits);
    }

    public static WindowInsetsController getInsetsController(Window window) {
        return Build.VERSION.SDK_INT < 30 ? null : window.getInsetsController();
    }

    @SuppressWarnings("deprecation")
    public static boolean isVisible(WindowInsets insets, int types) {
        // The app only asks about the navigation bar.
        return Build.VERSION.SDK_INT < 30 ? insets.getSystemWindowInsetBottom() > 0 : insets.isVisible(types);
    }

    @SuppressWarnings("deprecation")
    public static Rect getCurrentWindowBounds(WindowManager manager) {
        if (Build.VERSION.SDK_INT >= 30) return manager.getCurrentWindowMetrics().getBounds();
        Point size = new Point();
        manager.getDefaultDisplay().getRealSize(size);
        return new Rect(0, 0, size.x, size.y);
    }

    @SuppressWarnings({"deprecation", "rawtypes", "unchecked"})
    public static ArrayList getParcelableArrayListExtra(Intent intent, String name, Class type) {
        return Build.VERSION.SDK_INT < 33 ? intent.getParcelableArrayListExtra(name)
                : intent.getParcelableArrayListExtra(name, type);
    }
}
