package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.net.Uri;
import android.os.Bundle;
import android.os.Looper;
import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.jvm.internal.ContinuationImpl;

/**
 * Serves SoundCloud's phone Home sections to the car media browser's Home tab.
 */
public final class HomeSections {
    private static final String TAG = "MorpheSoundCloudHome";
    private static final String GROUP_TITLE = "android.media.browse.CONTENT_STYLE_GROUP_TITLE_HINT";
    private static final String DISCOVERY_COLLECTION = "discover";
    private static final long TIMEOUT_SECONDS = 8;
    private static final long CACHE_MILLIS = 5 * 60 * 1000;

    private static final Object FETCH_LOCK = new Object();
    private static volatile Object serviceProvider;
    private static Object service;
    private static List<Object> cached;
    private static long cachedAt;

    private static volatile Field cachedDescField;
    private static volatile Field cachedExtrasField;

    private HomeSections() {}

    public static void setServiceProvider(Object provider) {
        if (provider != null && provider != serviceProvider) {
            synchronized (HomeSections.class) {
                serviceProvider = provider;
                service = null;
                cached = null;
            }
        }
    }

    public static List<Object> load(Object mediaItemBuilder) {
        if (mediaItemBuilder == null || Looper.myLooper() == Looper.getMainLooper()) return null;
        try {
            synchronized (HomeSections.class) {
                if (cached != null && System.currentTimeMillis() - cachedAt < CACHE_MILLIS) return cached;
            }
            synchronized (FETCH_LOCK) {
                synchronized (HomeSections.class) {
                    if (cached != null && System.currentTimeMillis() - cachedAt < CACHE_MILLIS) return cached;
                }
                Object result = fetch();
                if (result == null) return null;
                List<Object> items = SduiHomeMapper.map(result, new AppItems(mediaItemBuilder));
                if (items.isEmpty()) return null;
                synchronized (HomeSections.class) {
                    cached = items;
                    cachedAt = System.currentTimeMillis();
                }
                return items;
            }
        } catch (Throwable failure) {
            Log.w(TAG, "Home sections unavailable; keeping SoundCloud's car Home", failure);
            return null;
        }
    }

    private static Object fetch() throws Exception {
        Object sections = sectionsService();
        if (sections == null) return null;
        Waiter waiter = new Waiter();
        Object value = queryHome(sections, new Frame(waiter));
        if (isSuspended(value)) {
            if (!waiter.latch.await(TIMEOUT_SECONDS, TimeUnit.SECONDS)) return null;
            value = waiter.value;
        }
        if (value == null || value.getClass().getName().equals("kotlin.Result$Failure")) return null;
        return sectionsResult(value);
    }

    private static synchronized Object sectionsService() throws Exception {
        if (service != null) return service;
        Object provider = serviceProvider;
        if (provider == null) return null;
        service = provider.getClass().getMethod("get").invoke(provider);
        return service;
    }

    static Object sectionsResult(Object response) throws IllegalAccessException {
        if (response.getClass().getName().endsWith(".ApiSDUIResponse")) return response;
        if (!response.getClass().getName().endsWith("GraphQlResult$Success")) return null;
        for (Class<?> type = response.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                field.setAccessible(true);
                Object value = field.get(response);
                if (value != null && value.getClass().getName().endsWith(".ApiSDUIResponse")) return value;
            }
        }
        return null;
    }

    static boolean isSuspended(Object value) {
        return value instanceof Enum && "COROUTINE_SUSPENDED".equals(((Enum<?>) value).name());
    }

    static Object queryHome(Object sectionsService, Continuation<Object> continuation) {
        return null;
    }

    static Object playable(Object builder, String mediaId, String title, String subtitle, String artwork) {
        return null;
    }

    static Object browsable(Object builder, String mediaId, String title, String subtitle, String artwork, boolean grid) {
        return null;
    }

    private static final class AppItems implements HomeMapper.Items {
        private final Object builder;

        AppItems(Object builder) {
            this.builder = builder;
        }

        @Override public Object playable(String mediaId, String title, String subtitle, String artwork) {
            return cover(HomeSections.playable(builder, mediaId, title, subtitle, artwork));
        }

        @Override public Object browsable(String mediaId, String title, String subtitle, String artwork) {
            return cover(HomeSections.browsable(builder, mediaId, title, subtitle, artwork, false));
        }

        @Override public String mediaId(String urnContent) {
            return new Uri.Builder().scheme("mediaId").path(urnContent)
                    .appendQueryParameter("collection", DISCOVERY_COLLECTION).build().toString();
        }

        @Override public void group(Object item, String title) {
            Bundle extras = extras(item);
            if (extras != null) extras.putString(GROUP_TITLE, title);
        }
    }

    private static Object cover(Object item) {
        Bundle extras = extras(item);
        if (extras != null) {
            extras.remove(GROUP_TITLE);
            extras.putInt("android.media.browse.CONTENT_STYLE_SINGLE_ITEM_HINT", 2);
            extras.putInt("android.media.browse.CONTENT_STYLE_PLAYABLE_HINT", 1);
        }
        return item;
    }

    static Bundle extras(Object item) {
        if (item == null) return null;
        try {
            Field df = cachedDescField;
            if (df == null) {
                df = findFieldOfType(item.getClass(), "android.support.v4.media.MediaDescriptionCompat");
                if (df != null) cachedDescField = df;
            }
            Object description = df != null ? df.get(item) : null;
            if (description == null) return null;

            Field ef = cachedExtrasField;
            if (ef == null) {
                ef = findFieldOfType(description.getClass(), Bundle.class.getName());
                if (ef != null) cachedExtrasField = ef;
            }
            Object extras = ef != null ? ef.get(description) : null;
            return extras instanceof Bundle ? (Bundle) extras : null;
        } catch (IllegalAccessException | RuntimeException unavailable) {
            return null;
        }
    }

    private static Field findFieldOfType(Class<?> ownerClass, String typeName) {
        for (Class<?> type = ownerClass; type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !field.getType().getName().equals(typeName)) continue;
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }

    private static final class Waiter implements Continuation<Object> {
        final CountDownLatch latch = new CountDownLatch(1);
        volatile Object value;

        @Override public CoroutineContext getContext() {
            return EmptyCoroutineContext.INSTANCE;
        }

        @Override public void resumeWith(Object result) {
            value = result;
            latch.countDown();
        }
    }

    private static final class Frame extends ContinuationImpl {
        Frame(Continuation<Object> completion) {
            super(completion);
        }

        @Override protected Object invokeSuspend(Object result) {
            return result;
        }
    }
}