package io.github.supsugam.extension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/** Completes Analytics2 upload batches cleanly with an empty response and no network I/O. */
@SuppressWarnings("unused")
public final class TelemetryHelper {
    private static final Writer NULL_WRITER = new Writer() {
        @Override
        public void write(char[] buf, int off, int len) {}

        @Override
        public void flush() {}

        @Override
        public void close() {}
    };

    private static volatile boolean initialized;
    private static Field kvfPayloadField;
    private static Method ezmMethod;
    private static Method mmzCompleteMethod;
    private static Method mmzFailMethod;

    private TelemetryHelper() {}

    public static void completeBatch(Object mmz, Object kvf, String packedConfig) {
        ensureInit(packedConfig);
        if (!initialized || mmz == null) return;
        try {
            if (kvf != null) {
                Object payload = kvfPayloadField.get(kvf);
                if (payload != null) {
                    ezmMethod.invoke(payload, NULL_WRITER);
                }
            }
            InputStream emptyJson = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
            mmzCompleteMethod.invoke(mmz, emptyJson, 200);
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IOException && mmzFailMethod != null) {
                try {
                    mmzFailMethod.invoke(mmz, cause);
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    private static void ensureInit(String packedConfig) {
        if (initialized || packedConfig == null) return;
        try {
            String[] p = packedConfig.split("\\|", -1);
            ClassLoader cl = TelemetryHelper.class.getClassLoader();
            kvfPayloadField = cl.loadClass(p[0]).getField(p[1]);
            ezmMethod = cl.loadClass(p[2]).getMethod(p[3], Writer.class);
            Class<?> mmzClass = cl.loadClass(p[4]);
            mmzCompleteMethod = mmzClass.getMethod(p[5], InputStream.class, int.class);
            mmzFailMethod = mmzClass.getMethod(p[6], IOException.class);
            initialized = true;
        } catch (Throwable ignored) {}
    }
}
