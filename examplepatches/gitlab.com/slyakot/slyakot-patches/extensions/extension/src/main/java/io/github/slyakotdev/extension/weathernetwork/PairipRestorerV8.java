package io.github.slyakotdev.extension.weathernetwork;

import android.util.Base64;
import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

/**
 * Restores the static String fields that PairIP's VM startup program normally
 * fills at launch. Called once from StartupLauncher.launch; the PairIP VM and
 * libpairipcore have been stripped from the patched app.
 */
@SuppressWarnings("unused")
public final class PairipRestorerV8 {
    private static final String TAG = "SlyakotPairipV8";
    private static boolean restored;

    private PairipRestorerV8() {
    }

    public static synchronized void restore() {
        if (restored) {
            return;
        }
        restored = true;
        try {
            byte[] compressed = Base64.decode(PairipStringsDataV8.encoded(), Base64.DEFAULT);
            try (DataInputStream in = new DataInputStream(
                    new GZIPInputStream(new ByteArrayInputStream(compressed)))) {
                int classCount = in.readInt();
                ClassLoader loader = PairipRestorerV8.class.getClassLoader();
                int fieldsSet = 0;
                for (int i = 0; i < classCount; i++) {
                    String className = readString(in);
                    int fieldCount = in.readInt();
                    Class<?> type = Class.forName(className, false, loader);
                    for (int j = 0; j < fieldCount; j++) {
                        String fieldName = readString(in);
                        String value = readString(in);
                        try {
                            Field field = type.getDeclaredField(fieldName);
                            field.setAccessible(true);
                            field.set(null, value);
                            fieldsSet++;
                        } catch (Throwable t) {
                            Log.e(TAG, "Could not set " + className + "." + fieldName, t);
                        }
                    }
                }
                Log.i(TAG, "Restored " + fieldsSet + " PairIP strings");
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed to restore PairIP strings", t);
        }
    }

    private static String readString(DataInputStream in) throws IOException {
        int length = in.readInt();
        if (length < 0 || length > 1_000_000) {
            throw new IOException("Bad PairIP string length: " + length);
        }
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
