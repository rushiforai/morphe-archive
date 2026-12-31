package app.mapsvoice.extension;

import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Google Maps Automotive: "navigate home / to work" requests from other apps (google.navigation:place=home|work, or
 * et=eth|etw) go to the saved Home or Work.
 *
 * Maps looks the saved place up in a list it keeps in memory. That list is filled a moment after Maps starts (or
 * after its account is ready); a request that arrives before then finds no Home, and Maps falls back to a text search
 * for "Home". This holds such a request back and hands it to Maps again every {@link #STEP_MS} ms until the saved
 * place is there, for up to {@link #WAIT_MS} ms; after that Maps handles it as before.
 */
@SuppressWarnings("unused")
public final class SavedPlaces {
    private static final String TAG = "SavedPlaces";
    private static final long WAIT_MS = 8_000;
    private static final long STEP_MS = 400;
    private static final Pattern HOME = Pattern.compile("[?&:/]place=home(?:&|$)|[?&:/]et=eth(?:&|$)");
    private static final Pattern WORK = Pattern.compile("[?&:/]place=work(?:&|$)|[?&:/]et=etw(?:&|$)");

    private static final Handler main = new Handler(Looper.getMainLooper());
    /** The request being held back (only the newest one is retried). */
    private static Intent waiting;
    private static long deadline;

    private SavedPlaces() {
    }

    /** The name of Maps' intent handler method: the patch puts it here. */
    private static String handlerName() {
        return "";
    }

    /**
     * Injection point: the start of Maps' intent handler. [home] / [work]: Maps' saved Home / Work right now (null
     * while unknown). True = the request is held back; Maps gets it again later.
     */
    public static boolean holdBack(Object handler, Intent intent, Uri referrer, Object home, Object work) {
        try {
            String wanted = wanted(intent);
            if (wanted == null || ("home".equals(wanted) ? home : work) != null) {
                waiting = null;
                return false;
            }
            long now = SystemClock.uptimeMillis();
            if (waiting != intent) {
                waiting = intent;
                deadline = now + WAIT_MS;
                Log.i(TAG, "Saved " + wanted + " not loaded yet: waiting for it");
            }
            if (now >= deadline) {
                Log.w(TAG, "Saved " + wanted + " still unknown: letting Maps search instead");
                waiting = null;
                return false;
            }
            main.postDelayed(() -> replay(handler, intent, referrer), STEP_MS);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "holdBack", t);
            waiting = null;
            return false;
        }
    }

    /** "home", "work", or null for any other request. */
    private static String wanted(Intent intent) {
        Uri data = intent == null ? null : intent.getData();
        if (data == null) return null;
        String s = data.toString().toLowerCase(Locale.ROOT);
        if (!s.startsWith("google.navigation:")) return null;
        if (HOME.matcher(s).find()) return "home";
        if (WORK.matcher(s).find()) return "work";
        return null;
    }

    /** Gives the request to Maps' handler again (it calls holdBack first, which checks the saved place again). */
    private static void replay(Object handler, Intent intent, Uri referrer) {
        if (waiting != intent) return;          // a newer request came, or this one is done
        try {
            // By its name: Maps' class can have another method that takes the same.
            for (Class<?> c = handler.getClass(); c != null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (m.getReturnType() == boolean.class && p.length == 2 && p[0] == Intent.class && p[1] == Uri.class
                            && m.getName().equals(handlerName())) {
                        m.setAccessible(true);
                        m.invoke(handler, intent, referrer);
                        return;
                    }
                }
            }
            Log.e(TAG, "Maps' intent handler not found");
        } catch (InvocationTargetException e) {
            // Maps closed meanwhile (its handler refuses to run after that).
            Log.w(TAG, "replay", e.getCause());
        } catch (Throwable t) {
            Log.e(TAG, "replay", t);
        }
        waiting = null;
    }
}
