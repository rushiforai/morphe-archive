/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.extension.yandexmusic.fcensor;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The extra button of the bottom bar. The patch adds one more value to the app's tab enum; the
 * bar draws it like its own tabs, and a tap opens the album from {@link FcensorCatalog}.
 */
@SuppressWarnings("unused")
public final class FcensorTab {
    /** The name of the enum value the patch adds. */
    private static final String TAB_NAME = "NYANDEX_FCENSOR";
    private static final String TITLE = "nyandex_fcensor_tab";
    private static final String ICON = "nyandex_fcensor_24";
    private static final long DOUBLE_TAP_MS = 700;
    /** The longest wait for all details on the first tap. After it the album opens with a part. */
    private static final long FIRST_LOAD_MS = 8000;

    private static final AtomicBoolean LOADING = new AtomicBoolean();
    private static long openedAt;

    private FcensorTab() {
    }

    /** The label's string resource, added by the patch. */
    public static int title() {
        return resource(TITLE, "string");
    }

    private static int resource(String name, String type) {
        Context context = Fcensor.context();
        if (context == null) return 0;
        return context.getResources().getIdentifier(name, type, context.getPackageName());
    }

    /** The tab's icon provider: the app's {@code (state) -> drawable id} function. */
    public static Object icon(Class<?> function) {
        final Integer icon = resource(ICON, "drawable");
        return Proxy.newProxyInstance(function.getClassLoader(), new Class<?>[]{function},
                (proxy, method, arguments) -> {
                    switch (method.getName()) {
                        case "equals":
                            return proxy == arguments[0];
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "toString":
                            return "NyandexFcensorIcon";
                        default:
                            return icon;
                    }
                });
    }

    /** The bar's navigation listener that keeps taps on the added tab from the app. */
    public static Object listener(final Object original, Class<?> type) {
        if (original == null) return null;
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy, method, arguments) -> {
                    if (arguments != null && arguments.length == 1 && isTab(arguments[0])) {
                        open();
                        return method.getReturnType() == boolean.class ? false : null;
                    }
                    try {
                        return method.invoke(original, arguments);
                    } catch (InvocationTargetException e) {
                        throw e.getCause() != null ? e.getCause() : e;
                    }
                });
    }

    private static boolean isTab(Object value) {
        return value instanceof Enum && TAB_NAME.equals(((Enum<?>) value).name());
    }

    private static void open() {
        long now = SystemClock.elapsedRealtime();
        if (now - openedAt < DOUBLE_TAP_MS) return;
        openedAt = now;
        final Context context = Fcensor.context();
        if (context == null) return;
        if (!Fcensor.enabled()) {
            toast(context, "Включите F_ckCensor в настройках Nyandex");
            return;
        }
        if (!LOADING.compareAndSet(false, true)) return;

        // The cache file is read off the main thread too.
        new Thread(() -> {
            try {
                if (FcensorCatalog.complete()) {
                    // New and old details are loaded behind the open album, for the next time.
                    show(context);
                    FcensorCatalog.fill(true);
                    return;
                }
                toast(context, "Загружаю список…");
                Future<Boolean> fill = FcensorCatalog.fill(true);
                try {
                    fill.get(FIRST_LOAD_MS, TimeUnit.MILLISECONDS);
                } catch (TimeoutException e) {
                    if (!FcensorCatalog.ready()) fill.get();
                }
                if (FcensorCatalog.ready()) {
                    show(context);
                } else {
                    toast(context, "Не удалось загрузить список, проверьте интернет");
                }
            } catch (Throwable t) {
                Log.w(Fcensor.TAG, "Cannot open the track list", t);
            } finally {
                LOADING.set(false);
            }
        }, "nyandex-fcensor-tab").start();
    }

    /** The tab's tracks that match a query, for {@link #query} to tell from the app's own list. */
    private static final class Found extends ArrayList<Object> {
    }

    private static volatile Field trackId;

    /**
     * Called by the app's search inside an album, off the main thread, before it goes through the
     * album's tracks. For the tab's album these are only the tracks where every word of the query
     * is in the title, the artists or the album title. Any other album, and any error, keeps the
     * given tracks, and with them the app's own search.
     */
    public static Iterable<?> found(String albumId, String query, Iterable<?> tracks) {
        if (tracks == null || !String.valueOf(FcensorCatalog.ALBUM_ID).equals(albumId)) return tracks;
        try {
            String text = FcensorSearch.normalize(query);
            Map<String, String> texts = FcensorCatalog.searchTexts();
            if (text.isEmpty()) return tracks;
            Found found = new Found();
            for (Object track : tracks) {
                Field id = trackId;
                // The patch checks that the track model keeps its id in this field.
                if (id == null) trackId = id = track.getClass().getField("a");
                String known = texts.get((String) id.get(track));
                if (known == null) return tracks;
                if (FcensorSearch.matches(known, text)) found.add(track);
            }
            return found;
        } catch (Throwable t) {
            Log.w(Fcensor.TAG, "Cannot search the tab", t);
            return tracks;
        }
    }

    /** The query the app compares with each track: {@link #found} has compared its tracks already. */
    public static String query(Iterable<?> tracks, String query) {
        return tracks instanceof Found ? "" : query;
    }

    private static void show(Context context) {
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                context.startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("yandexmusic://album/" + FcensorCatalog.ALBUM_ID + "/"))
                        .setPackage(context.getPackageName())
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Throwable t) {
                Log.w(Fcensor.TAG, "Cannot open the album screen", t);
            }
        });
    }

    private static void toast(Context context, String text) {
        new Handler(Looper.getMainLooper()).post(
                () -> Toast.makeText(context, text, Toast.LENGTH_SHORT).show());
    }
}
