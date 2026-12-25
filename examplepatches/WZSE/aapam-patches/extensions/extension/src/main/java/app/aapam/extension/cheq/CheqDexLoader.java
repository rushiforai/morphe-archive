package app.aapam.extension.cheq;

import android.content.Context;
import android.content.res.AssetManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

import dalvik.system.BaseDexClassLoader;

/**
 * Loads decrypted asset DEX payloads into the application's BaseDexClassLoader
 * so CheQ can run without libcachehandler.so.
 */
public final class CheqDexLoader {
    private static boolean loaded;

    private CheqDexLoader() {}

    public static synchronized void load(Context context) {
        if (loaded || context == null) {
            return;
        }
        try {
            AssetManager assets = context.getAssets();
            String[] names = assets.list("");
            if (names == null) {
                return;
            }
            Arrays.sort(names);

            ClassLoader classLoader = context.getClassLoader();
            if (!(classLoader instanceof BaseDexClassLoader)) {
                return;
            }

            Field pathListField = BaseDexClassLoader.class.getDeclaredField("pathList");
            pathListField.setAccessible(true);
            Object pathList = pathListField.get(classLoader);
            if (pathList == null) {
                return;
            }
            Method addDexPath = pathList.getClass().getDeclaredMethod(
                    "addDexPath", String.class, File.class);
            addDexPath.setAccessible(true);

            File cacheDir = new File(context.getCodeCacheDir(), "cheq_dex");
            if (!cacheDir.exists()) {
                cacheDir.mkdirs();
            }

            byte[] buffer = new byte[16384];
            for (String name : names) {
                if (!name.startsWith("image_cache_") || !name.endsWith(".webp")) {
                    continue;
                }
                File outFile = new File(cacheDir, name + ".dex");
                if (!outFile.exists() || outFile.length() == 0) {
                    File tmpFile = new File(cacheDir, name + ".tmp");
                    try (InputStream in = assets.open(name);
                         FileOutputStream out = new FileOutputStream(tmpFile)) {
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                    }
                    tmpFile.setReadOnly();
                    if (outFile.exists()) {
                        outFile.delete();
                    }
                    tmpFile.renameTo(outFile);
                    outFile.setReadOnly();
                } else {
                    outFile.setReadOnly();
                }
                addDexPath.invoke(pathList, outFile.getAbsolutePath(), null);
            }
            loaded = true;
        } catch (Throwable t) {
            throw new RuntimeException("CheqDexLoader failed", t);
        }
    }
}
