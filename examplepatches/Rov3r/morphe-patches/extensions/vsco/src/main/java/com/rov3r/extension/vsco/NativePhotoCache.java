package com.rov3r.extension.vsco;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** VSCO 508's displayed photo source, not a screenshot or a transformed bitmap. */
@SuppressWarnings({"unused", "JavaReflectionMemberAccess"})
public final class NativePhotoCache {
    private static final String FEED_MODEL =
        "com.vsco.cam.explore.mediamodels.FeedImageMediaModel";
    private static final int MAX_BINDINGS = 64;
    private static final List<Binding> bindings = new ArrayList<>();

    private NativePhotoCache() {
    }

    public static String selectDetailUrl(View view, String nativeUrl, Object model) {
        return select(view, nativeUrl, model, false);
    }

    public static String selectFeedUrl(View view, String nativeUrl, Object model) {
        return select(view, nativeUrl, model, true);
    }

    private static String select(View view, String nativeUrl, Object model, boolean feed) {
        if (view == null) return nativeUrl;
        // Remove a prior binding for this recycled view even on non-photo binds.
        remember(view, null, null);
        if (model == null || (feed && !FEED_MODEL.equals(model.getClass().getName()))) {
            return nativeUrl;
        }
        try {
            if (Boolean.TRUE.equals(model.getClass().getMethod("isDsco").invoke(model))) {
                return nativeUrl;
            }
            String selected = nativeUrl;
            if (PatchSettings.enabled(view.getContext(), PatchSettings.FORCE_FULL_RESOLUTION, false)) {
                String original = (String) model.getClass().getMethod("getResponsiveImageUrl").invoke(model);
                String full = DownloadPostsPatch.fullQualityUrl(original, false);
                if (isHttps(full)) selected = full;
            }
            if (isHttps(selected)) remember(view, model, selected);
            return selected;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return nativeUrl;
        }
    }

    static boolean isHttps(String url) {
        if (url == null) return false;
        try {
            URI uri = URI.create(url);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                && uri.getRawUserInfo() == null;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static synchronized void remember(View view, Object model, String url) {
        Iterator<Binding> iterator = bindings.iterator();
        while (iterator.hasNext()) {
            Binding binding = iterator.next();
            View previous = binding.view.get();
            if (previous == null || previous == view || binding.model.get() == null) {
                iterator.remove();
            }
        }
        if (model != null && url != null) {
            if (bindings.size() >= MAX_BINDINGS) bindings.remove(0);
            bindings.add(new Binding(view, model, url));
        }
    }

    /** Capture the current bound request on the UI thread; never scan unrelated cache entries. */
    static synchronized String boundUrl(Context context, Object model, String originalUrl) {
        boolean force = PatchSettings.enabled(context, PatchSettings.FORCE_FULL_RESOLUTION, false);
        for (int i = bindings.size() - 1; i >= 0; i--) {
            Binding binding = bindings.get(i);
            View view = binding.view.get();
            if (binding.model.get() == model && view != null && view.isAttachedToWindow()
                && view.isShown() && (!force || binding.url.equals(originalUrl))) {
                return binding.url;
            }
        }
        return null;
    }

    /**
     * Cache-only lookup on the download worker. The 508 Glide source key is
     * OriginalKey(fetcher.getId(), EmptySignature); both HTTP fetchers use
     * GlideUrl's original URL as their id. Never run another Glide request.
     */
    static BufferedInputStream open(Context context, String url, String mimeType) {
        if (!isHttps(url)) return null;
        FileInputStream input = null;
        try {
            File file = sourceFile(context, url);
            if (file == null) return null;
            // Check encoded image type without allocating or re-encoding a bitmap.
            // The existing destination filename/MIME must still agree with the bytes.
            input = new FileInputStream(file);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFileDescriptor(input.getFD(), null, options);
            if (options.outWidth <= 0 || options.outHeight <= 0
                || !mimeType.equals(options.outMimeType)) {
                input.close();
                return null;
            }
            input.getChannel().position(0);
            return new BufferedInputStream(input);
        } catch (ReflectiveOperationException | IOException | RuntimeException | LinkageError ignored) {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignoredClose) {
                    // Cache eviction or unreadable data is a normal miss.
                }
            }
            return null;
        }
    }

    /** Exact encoded-source lookup shared by post downloads and the profile viewer. */
    private static File sourceFile(Context context, String url) throws ReflectiveOperationException {
        Class<?> glide = Class.forName("com.bumptech.glide.Glide");
        Object instance = glide.getDeclaredMethod("c", Context.class).invoke(null, context);
        Object engine = getField(instance, "b");
        Object provider = getField(engine, "g");
        Method getDisk = provider.getClass().getDeclaredMethod("a");
        getDisk.setAccessible(true);
        Object disk = getDisk.invoke(provider);
        Class<?> key = Class.forName("com.bumptech.glide.load.Key");
        Class<?> signature = Class.forName("com.bumptech.glide.signature.EmptySignature");
        Field empty = signature.getDeclaredField("a");
        empty.setAccessible(true);
        Class<?> originalKey = Class.forName("com.bumptech.glide.load.engine.OriginalKey");
        Constructor<?> constructor = originalKey.getDeclaredConstructor(String.class, key);
        constructor.setAccessible(true);
        Object sourceKey = constructor.newInstance(url, empty.get(null));
        Class<?> diskCache = Class.forName("com.bumptech.glide.load.engine.cache.DiskCache");
        File file = (File) diskCache.getMethod("b", key).invoke(disk, sourceKey);
        return file != null && file.isFile() && file.length() > 0 ? file : null;
    }

    /**
     * The profile header normally loads a small avatar. Only an explicit viewer
     * gesture requests the unsized URL; use VSCO 508's native Glide downloadOnly
     * path (GlideUtil.c, RequestManager.i, DrawableTypeRequest.r). Its source
     * strategy writes the original bytes to the same disk cache used by open().
     * Run on a worker and never retry via a separate HTTP client.
     */
    static File requestProfileSource(Context context, String url) {
        if (!isHttps(url) || Thread.currentThread().isInterrupted()) return null;
        Future<?> target = null;
        try {
            Context app = context.getApplicationContext();
            File cached = sourceFile(app, url);
            if (cached != null) return cached;
            Class<?> util = Class.forName("com.vsco.cam.utility.imagecache.glide.GlideUtil");
            Object manager = util.getMethod("c", Context.class, boolean.class).invoke(null, app, true);
            Class<?> requestManager = Class.forName("com.bumptech.glide.RequestManager");
            Object request = requestManager.getMethod("i", String.class).invoke(manager, url);
            Class<?> typeRequest = Class.forName("com.bumptech.glide.DrawableTypeRequest");
            // Glide Target.SIZE_ORIGINAL. The verified native method returns a File, not a bitmap.
            target = (Future<?>) typeRequest.getMethod("r", int.class, int.class)
                .invoke(request, Integer.MIN_VALUE, Integer.MIN_VALUE);
            Object result = target.get(60, TimeUnit.SECONDS);
            if (!(result instanceof File) || Thread.currentThread().isInterrupted()) return null;
            // Verify the exact source key is now available for a cache-only Save.
            return sourceFile(app, url);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
        } catch (ReflectiveOperationException | ExecutionException | TimeoutException
                 | RuntimeException | LinkageError ignored) {
            return null;
        } finally {
            try {
                if (target != null) {
                    if (!target.isDone()) {
                        target.cancel(true);
                    } else if (target instanceof Runnable) {
                        // In 508 RequestFutureTarget.run() clears its native request.
                        new Handler(Looper.getMainLooper()).post((Runnable) target);
                    }
                }
            } catch (RuntimeException | LinkageError ignored) {
                // Cleanup must not crash the host if the native request is already gone.
            }
        }
    }

    private static Object getField(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static final class Binding {
        final WeakReference<View> view;
        final WeakReference<Object> model;
        final String url;

        Binding(View view, Object model, String url) {
            this.view = new WeakReference<>(view);
            this.model = new WeakReference<>(model);
            this.url = url;
        }
    }
}
