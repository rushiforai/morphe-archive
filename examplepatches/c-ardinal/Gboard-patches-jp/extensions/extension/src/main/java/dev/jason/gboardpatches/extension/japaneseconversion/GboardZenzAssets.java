package dev.jason.gboardpatches.extension.japaneseconversion;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.res.AssetManager;
import android.os.Build;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Copies the zenz library and model, bundled as APK assets by the Japanese conversion patch, into
 * the app's private storage. The copy is redone only when the installed APK changes.
 */
final class GboardZenzAssets {
    static final String ABI = "arm64-v8a";
    static final String ASSET_DIR = "zenz";
    static final String LIBRARY_NAME = "libgboardpatches_zenz.so";
    static final String MODEL_NAME = "zenz-v3.2-xsmall-q5_k_m.gguf";
    private static final String STAMP_NAME = "installed.stamp";

    private GboardZenzAssets() {
    }

    /** The installed files, or an exception naming what is missing. */
    static final class Installed {
        final File library;
        final File model;

        Installed(File library, File model) {
            this.library = library;
            this.model = model;
        }
    }

    static boolean supportsAbi() {
        String[] abis = Build.SUPPORTED_ABIS;
        if (abis == null) {
            return false;
        }
        for (String abi : abis) {
            if (ABI.equals(abi)) {
                return true;
            }
        }
        return false;
    }

    static synchronized Installed install(Context context) throws IOException {
        File directory = context.getDir(ASSET_DIR, Context.MODE_PRIVATE);
        File library = new File(directory, LIBRARY_NAME);
        File model = new File(directory, MODEL_NAME);
        File stamp = new File(directory, STAMP_NAME);
        String expected = apkStamp(context);
        if (library.isFile() && model.isFile() && expected.equals(read(stamp))) {
            return new Installed(library, model);
        }
        AssetManager assets = context.getAssets();
        copy(assets, ASSET_DIR + "/" + ABI + "/" + LIBRARY_NAME, library);
        copy(assets, ASSET_DIR + "/" + MODEL_NAME, model);
        // Android 14+ refuses to System.load a writable file.
        if (!library.setReadOnly()) {
            throw new IOException("Failed to mark " + library + " read-only");
        }
        write(stamp, expected);
        return new Installed(library, model);
    }

    private static String apkStamp(Context context) {
        try {
            PackageInfo info = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            return info.lastUpdateTime + ":" + info.versionName;
        } catch (Exception failure) {
            return "unknown";
        }
    }

    private static void copy(AssetManager assets, String assetPath, File target) throws IOException {
        InputStream input;
        try {
            input = assets.open(assetPath, AssetManager.ACCESS_STREAMING);
        } catch (FileNotFoundException missing) {
            throw new FileNotFoundException("zenz asset is not bundled: " + assetPath);
        }
        File temp = new File(target.getParentFile(), target.getName() + ".tmp");
        try {
            replaceable(temp);
            OutputStream output = new FileOutputStream(temp, false);
            try {
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = input.read(buffer)) > 0) {
                    output.write(buffer, 0, read);
                }
            } finally {
                output.close();
            }
        } finally {
            input.close();
        }
        replaceable(target);
        if (!temp.renameTo(target)) {
            throw new IOException("Failed to finalize " + target);
        }
    }

    private static void replaceable(File file) throws IOException {
        if (file.exists() && (!file.setWritable(true) || !file.delete())) {
            throw new IOException("Failed to replace " + file);
        }
    }

    private static String read(File file) {
        if (!file.isFile()) {
            return null;
        }
        try {
            FileInputStream input = new FileInputStream(file);
            try {
                byte[] bytes = new byte[(int) Math.min(file.length(), 256)];
                int length = input.read(bytes);
                return length <= 0 ? "" : new String(bytes, 0, length, StandardCharsets.UTF_8);
            } finally {
                input.close();
            }
        } catch (IOException failure) {
            return null;
        }
    }

    private static void write(File file, String text) throws IOException {
        FileOutputStream output = new FileOutputStream(file, false);
        try {
            output.write(text.getBytes(StandardCharsets.UTF_8));
        } finally {
            output.close();
        }
    }
}
