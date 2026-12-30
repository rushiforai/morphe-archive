package app.morphe.extension.tiktok.stickers;

import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Loads encoded sticker bytes through TikTok's own Fresco/Lighten image pipeline, so signed,
 * expiring and encrypted image URLs are handled exactly as the app handles them.
 */
final class StickerImageLoader {
    private static final String TAG = "MorpheStickers";
    private static final int MAX_ENCODED_BYTES = 32 * 1024 * 1024;
    private static final long TIMEOUT_MS = 45_000L;

    private StickerImageLoader() {}

    static byte[] fetch(Context context, List<String> urls, int stickerType,
                        StickerCancellation cancellation) throws Exception {
        if (urls == null || urls.isEmpty()) {
            throw new StickerException("This sticker has no available image.");
        }
        Exception last = null;
        for (String url : urls) {
            cancellation.throwIfCancelled();
            if (url == null || url.isEmpty()) continue;
            try {
                return fetchOne(context, url, stickerType, cancellation);
            } catch (StickerCancelledException cancelled) {
                throw cancelled;
            } catch (StickerException error) {
                last = error;
            } catch (Throwable error) {
                last = new StickerException("Could not load sticker image.", error);
            }
        }
        Log.w(TAG, "Unable to fetch sticker image"
                + (last != null && last.getCause() != null
                ? " (" + last.getCause().getClass().getSimpleName() + ")" : ""));
        throw new StickerException("Could not load sticker image.", last);
    }

    private static byte[] fetchOne(Context context, String url, int stickerType,
                                   StickerCancellation cancellation) throws Exception {
        Uri uri = Uri.parse(url);
        if (uri.getScheme() == null || uri.getHost() == null) {
            throw new StickerException("Sticker image address is invalid.");
        }
        if (!"https".equalsIgnoreCase(uri.getScheme())
                && !"http".equalsIgnoreCase(uri.getScheme())) {
            throw new StickerException("Sticker image address is invalid.");
        }

        Class<?> factoryClass = Class.forName("X.05NB");
        Object factory = factoryClass.getMethod("LJIILJJIL").invoke(null);
        if (factory == null) throw new StickerException("Image loader is not ready.");
        Object pipeline = factoryClass.getMethod("LJIILIIL").invoke(factory);
        if (pipeline == null) throw new StickerException("Image loader is not ready.");

        Class<?> builderClass = Class.forName("com.facebook.imagepipeline.request.ImageRequestBuilder");
        Object builder = builderClass.getMethod("LIZLLL", Uri.class).invoke(null, uri);
        try {
            Class<?> cacheChoiceClass = Class.forName("X.07dq");
            Object custom = cacheChoiceClass.getField("CUSTOM").get(null);
            Field cacheChoice = builderClass.getField("LJI");
            cacheChoice.set(builder, custom);
        } catch (Throwable ignored) {
            // Default cache choice still fetches the encoded image.
        }
        try {
            Class<?> spaceClass = Class.forName("X.0Ma6");
            Object space = spaceClass.getMethod("LIZ", Integer.class)
                    .invoke(null, Integer.valueOf(stickerType));
            Object spaceName = space == null ? null : space.getClass().getMethod("getSpace").invoke(space);
            if (spaceName instanceof String && !((String) spaceName).isEmpty()) {
                builderClass.getMethod("LJFF", String.class).invoke(builder, spaceName);
            }
        } catch (Throwable ignored) {
            // No custom cache space: the request still fetches.
        }
        Object request = builderClass.getMethod("LIZ").invoke(builder);

        Method fetchEncoded = findMethod(pipeline.getClass(), "LJIIIIZZ", 2);
        if (fetchEncoded == null) throw new StickerException("Image loader is unavailable.");
        Object source = fetchEncoded.invoke(pipeline, request, new Object());
        if (source == null) throw new StickerException("Could not load sticker image.");

        Object reference = null;
        Object memory = null;
        boolean sourceClosed = false;
        try {
            long deadline = SystemClock.elapsedRealtime() + TIMEOUT_MS;
            Method hasResult = findMethod(source.getClass(), "LIZLLL", 0);
            Method failure = findMethod(source.getClass(), "LIZIZ", 0);
            if (hasResult == null || failure == null) {
                throw new StickerException("Image loader is incompatible.");
            }
            while (true) {
                cancellation.throwIfCancelled();
                Object done = hasResult.invoke(source);
                if (done instanceof Boolean && (Boolean) done) break;
                Object error = failure.invoke(source);
                if (error instanceof Throwable) {
                    throw new StickerException("Could not load sticker image.", (Throwable) error);
                }
                if (SystemClock.elapsedRealtime() > deadline) {
                    throw new StickerException("Timed out loading sticker image.");
                }
                try {
                    // Fresco completes asynchronously; poll finely so parallel fetches do not
                    // lose tens of milliseconds per sticker to polling granularity.
                    Thread.sleep(5);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new StickerCancelledException();
                }
            }

            Method getResult = findMethod(source.getClass(), "getResult", 0);
            if (getResult == null) throw new StickerException("Image loader is incompatible.");
            reference = getResult.invoke(source);
            if (reference == null) throw new StickerException("Could not load sticker image.");

            Method get = reference.getClass().getMethod("get");
            memory = get.invoke(reference);
            if (memory == null) throw new StickerException("Could not load sticker image.");

            Class<?> memoryInterface = Class.forName("X.09gU");
            Method sizeMethod = memoryInterface.getMethod("size");
            Method readMethod = memoryInterface.getMethod("read", int.class, byte[].class, int.class, int.class);
            Object sizeValue = sizeMethod.invoke(memory);
            if (!(sizeValue instanceof Integer)) throw new StickerException("Could not load sticker image.");
            int size = (Integer) sizeValue;
            if (size <= 0) throw new StickerException("Sticker image is empty.");
            if (size > MAX_ENCODED_BYTES) throw new StickerException("Sticker image is too large.");
            byte[] bytes = new byte[size];
            byte[] chunk = new byte[Math.min(64 * 1024, size)];
            int offset = 0;
            while (offset < size) {
                cancellation.throwIfCancelled();
                int length = Math.min(chunk.length, size - offset);
                Object gotValue = readMethod.invoke(memory, offset, chunk, 0, length);
                int got = gotValue instanceof Integer ? (Integer) gotValue : -1;
                if (got <= 0 || got > length) throw new StickerException("Could not load sticker image.");
                System.arraycopy(chunk, 0, bytes, offset, got);
                offset += got;
            }
            return bytes;
        } finally {
            // Never close the PooledByteBuffer object directly: Fresco's EncodedImage and
            // disk-cache writer share it through CloseableReference refcounts. Close only our
            // reference; closing the underlying buffer here crashes Fresco's background thread.
            closeQuietly(reference, "close");
            if (!sourceClosed) closeQuietly(source, "close");
        }
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        for (Method method : type.getMethods()) {
            if ((name.equals(method.getName()) || matchesObfuscated(type, method, name))
                    && method.getParameterTypes().length == parameterCount) {
                method.setAccessible(true);
                return method;
            }
        }
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) {
                method.setAccessible(true);
                return method;
            }
        }
        return null;
    }

    private static boolean matchesObfuscated(Class<?> type, Method method, String name) {
        return false;
    }

    private static void closeQuietly(Object target, String method) {
        if (target == null) return;
        try {
            Method close = target.getClass().getMethod(method);
            close.setAccessible(true);
            close.invoke(target);
        } catch (Throwable ignored) {
            // Best-effort cleanup of Fresco handles.
        }
    }
}
