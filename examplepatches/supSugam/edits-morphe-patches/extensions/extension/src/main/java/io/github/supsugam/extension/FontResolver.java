package io.github.supsugam.extension;

import android.content.Context;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** Resolves native, downloadable, resource, and custom font descriptors to raw font bytes. */
final class FontResolver {
    private static final long DOWNLOAD_TIMEOUT_SECONDS = 15L;
    private static final ThreadLocal<Boolean> CAPTURING = new ThreadLocal<>();
    private static final ThreadLocal<Object> CAPTURED_DESCRIPTOR = new ThreadLocal<>();

    static volatile boolean isConfigured;
    static volatile Class<?> actionInterfaceClass;
    private static Field itemStyleField;
    private static Field itemKeyField;
    private static Field itemLabelResField;
    private static Field itemPathField;
    private static Method repoFactoryMethod;
    private static Method styleToTypefaceMethod;
    private static Method ensureDownloadMethod;
    private static Field downloadMapField;
    private static Field assetSpecField;
    private static Field resIdField;
    private static Class<?> customFontClass;
    private static Field customFontPathField;
    private static Method assetResolveMethod;
    private static Field assetFutureRefField;

    private FontResolver() {}

    static void configure(String packedConfig) {
        if (isConfigured || packedConfig == null) return;
        try {
            String[] config = packedConfig.split("\\|", -1);
            ClassLoader cl = FontResolver.class.getClassLoader();
            Class<?> itemCls = cl.loadClass(config[0]);
            itemStyleField = itemCls.getField(config[1]);
            itemKeyField = itemCls.getField(config[2]);
            itemLabelResField = itemCls.getField(config[3]);
            itemPathField = itemCls.getField(config[4]);
            repoFactoryMethod = cl.loadClass(config[5]).getMethod(config[6], Context.class);

            Class<?> resolverCls = cl.loadClass(config[7]);
            Class<?> repoCls = cl.loadClass(config[8]);
            styleToTypefaceMethod = resolverCls.getMethod(config[10], repoCls, cl.loadClass(config[9]), String.class);

            Class<?> descCls = cl.loadClass(config[11]);
            ensureDownloadMethod = repoCls.getMethod(config[12], descCls);
            downloadMapField = repoCls.getField(config[13]);
            assetSpecField = descCls.getField(config[14]);
            resIdField = descCls.getField(config[15]);

            customFontClass = cl.loadClass(config[16]);
            customFontPathField = customFontClass.getField(config[17]);

            Class<?> handleCls = cl.loadClass(config[18]);
            assetResolveMethod = handleCls.getMethod(config[19]);
            assetFutureRefField = handleCls.getField(config[20]);
            actionInterfaceClass = cl.loadClass(config[21]);
            isConfigured = true;
        } catch (Throwable ignored) {}
    }

    static boolean isCapturingDescriptor(Object fontDescriptor) {
        if (Boolean.TRUE.equals(CAPTURING.get())) {
            CAPTURED_DESCRIPTOR.set(fontDescriptor);
            return true;
        }
        return false;
    }

    static FontFileUtils.FontData extractFontData(Context appContext, Object fontItem) throws Exception {
        Object style = itemStyleField.get(fontItem);
        String fontKey = String.valueOf(itemKeyField.get(fontItem));
        int labelRes = itemLabelResField.getInt(fontItem);
        String customPath = (String) itemPathField.get(fontItem);
        String fallbackLabel = resolveFallbackLabel(appContext, labelRes, fontKey);

        Object repo = repoFactoryMethod.invoke(null, appContext);
        CAPTURED_DESCRIPTOR.remove();
        CAPTURING.set(Boolean.TRUE);
        try {
            styleToTypefaceMethod.invoke(null, repo, style, customPath != null ? customPath : "");
        } finally {
            CAPTURING.remove();
        }
        Object descriptor = CAPTURED_DESCRIPTOR.get();
        CAPTURED_DESCRIPTOR.remove();
        byte[] rawBytes = descriptor != null ? loadRawFontBytes(appContext, repo, descriptor) : null;
        return rawBytes != null ? FontSfntParser.parseFont(rawBytes, fallbackLabel) : null;
    }

    private static byte[] loadRawFontBytes(Context appContext, Object repo, Object descriptor) throws Exception {
        if (customFontClass.isInstance(descriptor)) {
            String path = (String) customFontPathField.get(descriptor);
            if (path != null && !path.isEmpty() && new File(path).isFile()) {
                return FontFileUtils.readFileBytes(new File(path));
            }
        }
        if (assetSpecField.get(descriptor) != null) {
            ensureDownloadMethod.invoke(repo, descriptor);
            Map<?, ?> cacheMap = (Map<?, ?>) downloadMapField.get(repo);
            Object handle = cacheMap != null ? cacheMap.get(descriptor) : null;
            if (handle != null) {
                File file = resolveDownloadedFile(handle);
                if (file != null && file.isFile()) {
                    return FontFileUtils.readFileBytes(file);
                }
            }
        }
        Integer resId = (Integer) resIdField.get(descriptor);
        if (resId != null && resId != 0) {
            try (InputStream in = appContext.getResources().openRawResource(resId)) {
                return FontFileUtils.readStreamBytes(in);
            }
        }
        return null;
    }

    private static File resolveDownloadedFile(Object handle) throws Exception {
        File file = (File) assetResolveMethod.invoke(handle);
        if (file == null) {
            AtomicReference<?> futureRef = (AtomicReference<?>) assetFutureRefField.get(handle);
            Future<?> future = futureRef != null ? (Future<?>) futureRef.get() : null;
            if (future != null) {
                future.get(DOWNLOAD_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                file = (File) assetResolveMethod.invoke(handle);
            }
        }
        return file;
    }

    private static String resolveFallbackLabel(Context context, int labelRes, String fontKey) {
        if (labelRes != 0) {
            try {
                return context.getString(labelRes);
            } catch (Throwable ignored) {
            }
        }
        return fontKey;
    }
}
