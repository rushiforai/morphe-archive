package app.morphe.extension.chmate;

import android.graphics.Rect;
import android.view.View;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Reserves the native image-cache requests when a displayed response is recycled. */
public final class DisplayedResponseImages {
    static final String ENABLED = "continueDisplayedResponseImages";
    // The native download queue drops entries without a visible image listener.
    private static final Map<String, Long> reserved = new ConcurrentHashMap<>();
    private static final long RESERVATION_LIFETIME = TimeUnit.HOURS.toMillis(1);
    private static final Set<Object> displayed = Collections.newSetFromMap(new WeakHashMap<>());
    private static final ThreadPoolExecutor executor = new ThreadPoolExecutor(
            1, 1, 30, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
    static { executor.allowCoreThreadTimeOut(true); }

    private DisplayedResponseImages() {}

    public static void displayed(Object row) {
        if (!FeatureSwitches.enabled(ENABLED, false) || !(row instanceof View)) return;
        View view = (View) row;
        if (!displayed.contains(row) && view.isShown() && view.getGlobalVisibleRect(new Rect()))
            displayed.add(row);
    }

    public static void recycle(Object row) {
        if (!displayed.remove(row) || !FeatureSwitches.enabled(ENABLED, false)
                || !MobileMediaPolicy.allowed(MobileMediaPolicy.IMAGE)) return;
        try {
            Binding binding = Binding.forRow(row.getClass());
            if (binding == null) return;
            List<?> images = (List<?>) binding.images.get(row);
            if (images == null || images.isEmpty()) return;
            List<Request> requests = new ArrayList<>();
            for (Object image : images) {
                if (image == null || !binding.imageType.isInstance(image)) continue;
                // A previously classified response must not reserve any remaining photos.
                if (binding.ng.getBoolean(image) || binding.autoNg.getBoolean(image)
                        || ThumbnailAppearance.hasGoreVerdict(image)) return;
                String url = (String) binding.url.get(image);
                if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))
                        || DirectVideoUrls.supported(url) || GifAutoFetchPolicy.supported(url)) continue;
                if (!binding.autoLoad.getBoolean(image) || ThumbnailAppearance.sourceFrame(image) != null) continue;
                Object manager = binding.manager.get(image);
                if (manager != null)
                    requests.add(new Request(manager, url, binding.width.getInt(image),
                            binding.height.getInt(image), binding.query, binding.result, binding.status));
            }
            if (requests.isEmpty()) return;
            // Run after the native scrap callback has cleared its view-bound tasks.
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() ->
                    executor.execute(() -> {
                        for (Request request : requests) {
                            if (!FeatureSwitches.enabled(ENABLED, false)
                                    || !MobileMediaPolicy.allowed(MobileMediaPolicy.IMAGE)) return;
                            request.submit();
                        }
                    }));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The normal image request path remains available if a native binding is unavailable.
        }
    }

    /** Used only at the native queue's null-listener check, never as a listener object. */
    public static Object queuedListener(Map<?, ?> listeners, Object key) {
        Object listener = listeners.get(key);
        if (!(key instanceof String)) return listener;
        Long until = reserved.remove(key);
        if (listener != null) return listener;
        return until != null && until >= android.os.SystemClock.elapsedRealtime()
                && FeatureSwitches.enabled(ENABLED, false)
                && MobileMediaPolicy.allowed(MobileMediaPolicy.IMAGE) ? Boolean.TRUE : null;
    }

    private static final class Request {
        final Object manager;
        final String url;
        final int width, height;
        final Method query;
        final Constructor<?> result;
        final Field status;

        Request(Object manager, String url, int width, int height, Method query, Constructor<?> result, Field status) {
            this.manager = manager;
            this.url = url;
            this.width = width;
            this.height = height;
            this.query = query;
            this.result = result;
            this.status = status;
        }

        void submit() {
            long now = android.os.SystemClock.elapsedRealtime();
            for (Map.Entry<String, Long> entry : reserved.entrySet())
                if (entry.getValue() < now) reserved.remove(entry.getKey(), entry.getValue());
            reserved.put(url, now + RESERVATION_LIFETIME);
            try {
                Object requestResult = result.getParameterTypes().length == 0
                        ? result.newInstance() : result.newInstance(url);
                // Match the standard automatic thumbnail query, including its native
                // cache, download policy, duplicate-request handling and error checks.
                boolean accepted = Boolean.TRUE.equals(
                        query.invoke(manager, url, width, height, true, false, false, false, requestResult));
                if (!accepted || status.getInt(requestResult) != 0) reserved.remove(url);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                reserved.remove(url);
            }
        }
    }

    private static Binding cached;
    private static final class Binding {
        final Class<?> rowType, imageType;
        final Field images, url, width, height, autoLoad, ng, autoNg, manager, status;
        final Method query;
        final Constructor<?> result;

        Binding(Class<?> rowType, String imageName, String imagesName, String urlName,
                String widthName, String heightName, String loadName, String ngName,
                String autoNgName, String managerName, String queryName, String resultName,
                String statusName, boolean resultTakesUrl) throws ReflectiveOperationException {
            this.rowType = rowType;
            ClassLoader loader = rowType.getClassLoader();
            imageType = loader.loadClass(imageName);
            images = NativeFields.find(rowType, imagesName);
            url = NativeFields.find(imageType, urlName);
            width = NativeFields.find(imageType, widthName);
            height = NativeFields.find(imageType, heightName);
            autoLoad = NativeFields.find(imageType, loadName);
            ng = NativeFields.find(imageType, ngName);
            autoNg = NativeFields.find(imageType, autoNgName);
            manager = NativeFields.find(imageType, managerName);
            Class<?> resultType = loader.loadClass(resultName);
            status = NativeFields.find(resultType, statusName);
            result = resultTakesUrl ? resultType.getDeclaredConstructor(String.class)
                    : resultType.getDeclaredConstructor();
            result.setAccessible(true);
            query = manager.getType().getDeclaredMethod(queryName, String.class, int.class, int.class,
                    boolean.class, boolean.class, boolean.class, boolean.class, resultType);
            query.setAccessible(true);
        }

        static Binding forRow(Class<?> row) throws ReflectiveOperationException {
            if (cached != null && cached.rowType == row) return cached;
            switch (row.getName()) {
                case "o.qrExternalSyntheticLambda2":
                    cached = new Binding(row, "o.qaf", "f", "f", "K", "M", "u", "b", "D",
                            "H", "e", "o.r8lambdaGfBO6rYJt3TE6iaAn62xGRkuUwg", "c", false);
                    break;
                case "o.setCornerBottomRightRadius":
                    cached = new Binding(row, "o.TTRewardExpressVideoActivity", "e", "P", "K", "L",
                            "u", "c", "A", "B", "e", "o.GNkKjv", "e", true);
                    break;
                case "o.zzbhe":
                    cached = new Binding(row, "o.zzbes", "e", "u", "x", "w", "k", "b", "mIsNgAuto",
                            "q", "d", "o.getMinApkVersion", "a", true);
                    break;
                default: return null;
            }
            return cached;
        }
    }
}
