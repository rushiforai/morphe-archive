package semicoloncolonel.mobilestream.extension.amcplus.ads;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * AMC+ for Android TV (2.1.0): skips each server-side ad as it starts. The
 * phone app (3.10.0) uses the same Doris player and the same approach.
 *
 * AMC+ plays through DICE's Doris player (com.diceplatform.doris). Its ads
 * are stitched into the stream by Yospace or AWS MediaTailor, so the ad
 * segments cannot be dropped from the request. Both Doris extensions already
 * implement a skip, used by the skip button on skippable ads: it seeks to the
 * end of the current ad and tells the ad SDK the ad was skipped.
 *
 * {@link #register} runs at the end of every ExoDoris constructor and maps the
 * player's DorisAdHandler to the player. {@link #onAdEvent} runs at the top of
 * DorisAdHandler.handleAdEvent, which every ad extension reports through. On
 * an AdStarted event it posts ExoDoris.skipAd() to the main thread, so each ad
 * in a break is skipped as soon as it begins.
 */
@SuppressWarnings("unused")
public final class AmcPlusSkipAds {
    private static final String TAG = "AmcPlusSkipAds";

    // Values are weak too: a WeakHashMap holds its values strongly, and each
    // player references its own handler, which would keep the key alive and
    // every past player in memory.
    private static final Map<Object, WeakReference<Object>> PLAYERS = new WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private AmcPlusSkipAds() {
    }

    /** Called with the ExoDoris instance at the end of its constructor. */
    public static void register(Object player) {
        try {
            Object handler = findAdHandler(player);
            if (handler == null) {
                Log.w(TAG, "no ad handler on " + player.getClass().getName());
                return;
            }
            synchronized (PLAYERS) {
                PLAYERS.put(handler, new WeakReference<>(player));
            }
        } catch (Throwable t) {
            Log.w(TAG, "register failed: " + t);
        }
    }

    /** Called with the DorisAdHandler and the event at the top of handleAdEvent. */
    public static void onAdEvent(Object handler, Object event) {
        try {
            if (event == null || !event.getClass().getName().endsWith("$AdStarted")) {
                return;
            }
            final Object player;
            synchronized (PLAYERS) {
                WeakReference<Object> ref = PLAYERS.get(handler);
                player = ref == null ? null : ref.get();
            }
            if (player == null) {
                return;
            }
            MAIN.post(() -> skip(player));
        } catch (Throwable t) {
            Log.w(TAG, "onAdEvent failed: " + t);
        }
    }

    private static void skip(Object player) {
        try {
            Method skipAd = player.getClass().getMethod("skipAd");
            skipAd.invoke(player);
            Log.i(TAG, "skipped an ad");
        } catch (Throwable t) {
            Log.w(TAG, "skip failed: " + t);
        }
    }

    // ExoDoris keeps the handler in a field named adHandler. Fall back to the
    // field's type in case the name changes.
    private static Object findAdHandler(Object player) throws IllegalAccessException {
        for (Class<?> c = player.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getName().equals("adHandler") || f.getType().getName().endsWith(".DorisAdHandler")) {
                    f.setAccessible(true);
                    Object value = f.get(player);
                    if (value != null) {
                        return value;
                    }
                }
            }
        }
        return null;
    }
}
