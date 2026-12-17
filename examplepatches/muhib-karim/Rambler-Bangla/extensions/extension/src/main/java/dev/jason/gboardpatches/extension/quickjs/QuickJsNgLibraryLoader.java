package dev.jason.gboardpatches.extension.quickjs;

import android.content.Context;
import android.os.Build;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.security.MessageDigest;
import java.util.zip.GZIPInputStream;

import dev.jason.gboardpatches.extension.toprowswipe.quickjs.QuickJsNgNativePayload;

final class QuickJsNgLibraryLoader {
    private static final String SUPPORTED_ABI = "arm64-v8a";
    private static final String PAYLOAD_DIR = "quickjs-ng";
    private static final int IO_BUFFER_BYTES = 16 * 1024;
    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    private static boolean loaded;

    private QuickJsNgLibraryLoader() {
    }

    static synchronized void load() {
        if (loaded) {
            return;
        }
        verifySupportedAbi();
        try {
            System.loadLibrary("gboardpatches_quickjs");
            loaded = true;
            return;
        } catch (UnsatisfiedLinkError ignored) {
            // Fall back to streaming the compressed asset into private read-only storage.
        }
        Context context = applicationContext();
        if (context == null) {
            throw new UnsatisfiedLinkError("Application context unavailable for QuickJS payload");
        }
        File payloadFile = materializePayload(context);
        System.load(payloadFile.getAbsolutePath());
        loaded = true;
    }

    private static void verifySupportedAbi() {
        String[] supportedAbis = Build.SUPPORTED_ABIS;
        if (supportedAbis == null) {
            throw new UnsatisfiedLinkError("SUPPORTED_ABIS unavailable");
        }
        for (String abi : supportedAbis) {
            if (SUPPORTED_ABI.equals(abi)) {
                return;
            }
        }
        throw new UnsatisfiedLinkError("QuickJS payload only supports " + SUPPORTED_ABI);
    }

    private static Context applicationContext() {
        Context context = reflectedApplicationContext(
                "android.app.ActivityThread",
                "currentApplication");
        if (context != null) {
            return context.getApplicationContext() != null
                    ? context.getApplicationContext() : context;
        }
        context = reflectedApplicationContext(
                "android.app.AppGlobals",
                "getInitialApplication");
        if (context != null) {
            return context.getApplicationContext() != null
                    ? context.getApplicationContext() : context;
        }
        return null;
    }

    private static Context reflectedApplicationContext(String className, String methodName) {
        try {
            Class<?> owner = Class.forName(className);
            Method method = owner.getDeclaredMethod(methodName);
            Object application = method.invoke(null);
            return application instanceof Context context ? context : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static File materializePayload(Context context) {
        File payloadDirectory = new File(context.getDir(PAYLOAD_DIR, Context.MODE_PRIVATE),
                QuickJsNgNativePayload.abi());
        if (!payloadDirectory.exists() && !payloadDirectory.mkdirs()) {
            throw new UnsatisfiedLinkError("Failed to create QuickJS payload directory");
        }
        File targetFile = new File(payloadDirectory, QuickJsNgNativePayload.libraryName());
        if (targetFile.isFile() && QuickJsNgNativePayload.sha256().equals(sha256(targetFile))) {
            return requireReadOnly(targetFile);
        }

        File tempFile = new File(payloadDirectory,
                QuickJsNgNativePayload.libraryName() + ".tmp");
        deleteForReplacement(tempFile, "stale QuickJS temporary payload");
        try (InputStream rawStream = openPayloadStream(context);
                GZIPInputStream gzipStream = new GZIPInputStream(rawStream, IO_BUFFER_BYTES);
                FileOutputStream outputStream = new FileOutputStream(tempFile, false)) {
            requireReadOnly(tempFile);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[IO_BUFFER_BYTES];
            int read;
            while ((read = gzipStream.read(buffer)) != -1) {
                if (read > 0) {
                    digest.update(buffer, 0, read);
                    outputStream.write(buffer, 0, read);
                }
            }
            outputStream.flush();
            String actualSha256 = toHex(digest.digest());
            if (!QuickJsNgNativePayload.sha256().equals(actualSha256)) {
                throw new UnsatisfiedLinkError("QuickJS payload SHA-256 mismatch");
            }
        } catch (Throwable throwable) {
            deleteQuietly(tempFile);
            if (throwable instanceof UnsatisfiedLinkError error) {
                throw error;
            }
            throw new UnsatisfiedLinkError("Failed to write QuickJS payload: "
                    + throwable.getMessage());
        }
        deleteForReplacement(targetFile, "existing QuickJS payload");
        if (!tempFile.renameTo(targetFile)) {
            deleteQuietly(tempFile);
            throw new UnsatisfiedLinkError("Failed to finalize QuickJS payload");
        }
        return requireReadOnly(targetFile);
    }

    private static InputStream openPayloadStream(Context context) {
        String assetPath = QuickJsNgNativePayload.assetPath();
        if (context != null) {
            try {
                InputStream assetStream = context.getAssets().open(assetPath);
                if (assetStream != null) {
                    return assetStream;
                }
            } catch (Throwable ignored) {
                // Fall back to classpath resource in unit tests or bundled environments.
            }
        }
        InputStream resourceStream = QuickJsNgLibraryLoader.class.getResourceAsStream("/" + assetPath);
        if (resourceStream == null) {
            throw new UnsatisfiedLinkError("QuickJS native asset not found: " + assetPath);
        }
        return resourceStream;
    }

    private static File requireReadOnly(File file) {
        if (file.canWrite() && !file.setReadOnly()) {
            throw new UnsatisfiedLinkError("Failed to mark QuickJS payload read-only");
        }
        if (file.canWrite()) {
            throw new UnsatisfiedLinkError("QuickJS payload remains writable");
        }
        return file;
    }

    private static void deleteForReplacement(File file, String description) {
        if (!file.exists()) {
            return;
        }
        if (!file.setWritable(true) || !file.delete()) {
            throw new UnsatisfiedLinkError("Failed to replace " + description);
        }
    }

    private static void deleteQuietly(File file) {
        if (file != null && file.exists()) {
            file.setWritable(true);
            file.delete();
        }
    }

    private static String sha256(File file) {
        try (InputStream inputStream = new FileInputStream(file)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[IO_BUFFER_BYTES];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                if (read > 0) {
                    digest.update(buffer, 0, read);
                }
            }
            return toHex(digest.digest());
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String toHex(byte[] digest) {
        char[] out = new char[digest.length * 2];
        for (int index = 0; index < digest.length; index++) {
            int value = digest[index] & 0xFF;
            out[index * 2] = HEX_DIGITS[value >>> 4];
            out[index * 2 + 1] = HEX_DIGITS[value & 0x0F];
        }
        return new String(out);
    }
}
