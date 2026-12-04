// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.tests.reseam;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Looper;

import dalvik.system.PathClassLoader;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Runs rif 5.6.22's own Settings Search reader, from a patched APK, over that APK's settings screens, and checks that it
 * leaves out the rows Enable golden platinum hides and keeps the others.
 */
public final class RifSearchTest {
    private static final String PACKAGE = "com.andrewshu.android.reddit";
    private static final Set<String> HIDDEN = Set.of("UPGRADE", "SYNCCIT_ENABLED", "SYNCCIT_PREFS",
            "ENABLE_NEW_POST_NOTIFICATIONS", "MANAGE_NEW_POST_NOTIFICATIONS");
    // A row each screen still shows, the ads switch among them.
    private static final Map<String, String> SHOWN = Map.of("general_preferences", "ADS_ENABLED",
            "history_preferences", "SAVE_HISTORY", "notification_preferences", "MAIL_NOTIFICATION_STYLE",
            "about_preferences", "VIEW_STORE_PAGE");

    public static void main(String[] args) {
        // app_process kills itself on an uncaught throwable before stderr reaches adb: report it here.
        try {
            run(args[0]);
        } catch (Throwable failure) {
            failure.printStackTrace(System.out);
            System.out.println("FAILED: " + failure);
            System.out.flush();
            System.exit(1);
        }
    }

    private static void run(String apk) throws Exception {
        Looper.prepareMainLooper();
        Class<?> thread = Class.forName("android.app.ActivityThread");
        Object activityThread = thread.getMethod("systemMain").invoke(null);
        Context platform = (Context) thread.getMethod("getSystemContext").invoke(activityThread);
        PackageManager packages = platform.getPackageManager();
        ApplicationInfo app = packages.getPackageArchiveInfo(apk, 0).applicationInfo;
        app.sourceDir = apk;
        app.publicSourceDir = apk;
        Resources resources = packages.getResourcesForApplication(app);
        Context rif = new ContextWrapper(platform) {
            @Override public Resources getResources() { return resources; }
        };
        ClassLoader loader = new PathClassLoader(apk, RifSearchTest.class.getClassLoader());

        // R8 named the reader r4.d. Its method that reads one screen takes (Context, query, XML id, screen).
        Class<?> reader = loader.loadClass("r4.d");
        Constructor<?> constructor = reader.getConstructor(Context.class);
        Method readScreen = null;
        for (Method method : reader.getDeclaredMethods()) {
            if (List.of(method.getParameterTypes()).equals(List.of(Context.class, String.class, int.class, String.class))
                    && method.getReturnType() == ArrayList.class) {
                check(readScreen == null, "one screen reader");
                readScreen = method;
            }
        }
        check(readScreen != null, "a screen reader");
        readScreen.setAccessible(true);
        Object search = constructor.newInstance(rif);

        List<String> failures = new ArrayList<>();
        for (Map.Entry<String, String> screen : SHOWN.entrySet()) {
            try {
                readScreen(readScreen, search, rif, resources, screen.getKey(), screen.getValue());
            } catch (Throwable failure) {
                Throwable cause = failure instanceof InvocationTargetException ? failure.getCause() : failure;
                failures.add(screen.getKey());
                System.out.println("FAIL " + screen.getKey() + ": " + cause);
                for (Throwable inner = cause.getCause(); inner != null; inner = inner.getCause()) {
                    System.out.println("  caused by " + inner);
                }
            }
        }
        if (!failures.isEmpty()) {
            System.out.println("FAILED: rif Settings Search fails on " + String.join(", ", failures) + ".");
            System.out.flush();
            System.exit(1);
        }
        System.out.println("PASSED: rif Settings Search leaves out the hidden rows and keeps the others.");
    }

    private static void readScreen(Method readScreen, Object search, Context rif, Resources resources, String screen,
            String shown) throws Exception {
        int id = resources.getIdentifier(screen, "xml", PACKAGE);
        check(id != 0, "rif has " + screen);
        // Every row with a title or summary holds the empty query.
        List<?> results = (List<?>) readScreen.invoke(search, rif, "", id, screen);
        Set<String> found = new HashSet<>();
        for (Object result : results) found.addAll(strings(result));
        check(found.contains(shown), screen + " lists " + shown);
        for (String key : HIDDEN) check(!found.contains(key), screen + " leaves out " + key);
        System.out.println(screen + ": " + results.size() + " rows, " + shown + " among them");
    }

    /** The texts of a search result: its screen, key, title and summary. */
    private static List<String> strings(Object result) throws IllegalAccessException {
        List<String> values = new ArrayList<>();
        for (Field field : result.getClass().getDeclaredFields()) {
            if (field.getType() != String.class) continue;
            field.setAccessible(true);
            values.add((String) field.get(result));
        }
        return values;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
