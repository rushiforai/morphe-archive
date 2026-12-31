package app.mapsvoice.extension.livecard.carinfo;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.function.Consumer;

import app.mapsvoice.extension.maps.speed.FasterMaps;

/**
 * Loads the cards drawn with Jetpack Compose (prebuilt/livecards: a small package of its own, which the patch puts in
 * Maps' assets). It gets its own class loader, which sees only itself and Android, and its own resources, so its Compose
 * and Maps' own (renamed) one never meet. Only Android's own types cross over (see the module's Entry).
 */
final class CardModule {
    private static final String ASSET = "mapsvoice/livecards.bin", ENTRY = "app.mapsvoice.cards.Entry";
    private static volatile CardModule loaded;

    private final ClassLoader loader;
    private final Resources resources;
    private final Class<?> entry;
    private final String packageName;

    private CardModule(ClassLoader loader, Resources resources, String packageName) throws ClassNotFoundException {
        this.loader = loader;
        this.resources = resources;
        this.packageName = packageName;
        this.entry = loader.loadClass(ENTRY);
    }

    /**
     * Google Sans (Flex, OFL; owner, 2026-12-21: every card in Google Sans) from the module's resources, at 400, 500 or
     * 700; null if it isn't there.
     */
    android.graphics.Typeface googleSans(int weight) {
        try {
            int id = resources.getIdentifier("google_sans_" + weight, "font", packageName);
            return id == 0 ? null : resources.getFont(id);
        } catch (Throwable t) {
            return null;
        }
    }

    /** The module, loaded once while Maps runs. Not on the main thread: the first time it copies the file. */
    static synchronized CardModule load(Context context) throws Exception {
        if (loaded != null) return loaded;
        Context app = context.getApplicationContext();
        File file = copy(app);
        PackageInfo info = app.getPackageManager().getPackageArchiveInfo(file.getPath(), 0);
        if (info == null || info.applicationInfo == null) throw new IOException("unreadable " + file);
        ApplicationInfo source = info.applicationInfo;
        source.sourceDir = source.publicSourceDir = file.getPath();
        Resources resources = app.getPackageManager().getResourcesForApplication(source);
        // The parent is Android's own class loader, not Maps'.
        ClassLoader loader = new dalvik.system.DexClassLoader(file.getPath(), null, null,
                Activity.class.getClassLoader());
        loaded = new CardModule(loader, resources, info.packageName);
        FasterMaps.cardsLoaded(app);
        return loaded;
    }

    /** Out of Maps' assets into its private storage, once for each install of Maps. */
    private static File copy(Context app) throws Exception {
        long installed = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).lastUpdateTime;
        File folder = new File(app.getCodeCacheDir(), "mapsvoice-livecards");
        File file = new File(folder, installed + ".apk");
        if (file.isFile()) return file;
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("no " + folder);
        File[] old = folder.listFiles();
        if (old != null) for (File f : old) f.delete();
        File part = new File(folder, installed + ".part");
        try (InputStream in = app.getAssets().open(ASSET); OutputStream out = new FileOutputStream(part)) {
            byte[] buffer = new byte[1 << 16];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
        }
        // Android 14 and newer only run code from files that can't be written any more.
        if (!part.setReadOnly() || !part.renameTo(file)) throw new IOException("could not place " + file);
        return file;
    }

    View createCarCard(Context context, Consumer<String> actions) throws Exception {
        return create("createCarCard", context, actions);
    }

    View createCarSettings(Context context, Consumer<String> actions) throws Exception {
        return create("createCarSettings", context, actions);
    }

    private View create(String method, Context context, Consumer<String> actions) throws Exception {
        configure(context);
        final Resources.Theme theme = resources.newTheme();
        theme.applyStyle(android.R.style.Theme_DeviceDefault, true);
        Context own = new ContextWrapper(context) {
            @Override
            public Resources getResources() {
                return resources;
            }

            @Override
            public AssetManager getAssets() {
                return resources.getAssets();
            }

            @Override
            public Resources.Theme getTheme() {
                return theme;
            }

            @Override
            public ClassLoader getClassLoader() {
                return loader;
            }
        };
        return (View) entry.getMethod(method, Context.class, Consumer.class).invoke(null, own, actions);
    }

    void update(View view, Bundle values) throws Exception {
        entry.getMethod("update", View.class, Bundle.class).invoke(null, view, values);
    }

    /** The card's background in [theme] (may be null), once the module is loaded; else [otherwise]. */
    static int background(String theme, boolean dark, int otherwise) {
        CardModule m = loaded;
        if (m == null) return otherwise;
        try {
            return (Integer) m.entry.getMethod("background", String.class, boolean.class).invoke(null, theme, dark);
        } catch (Throwable error) {
            return otherwise;
        }
    }

    void setFont(View view, Typeface regular, Typeface medium) throws Exception {
        entry.getMethod("setFont", View.class, Typeface.class, Typeface.class).invoke(null, view, regular, medium);
    }

    /** The module's resources follow Maps' screen: its density (Display size), text size and day or night. */
    @SuppressWarnings("deprecation")
    void configure(Context context) {
        Resources maps = context.getResources();
        resources.updateConfiguration(maps.getConfiguration(), maps.getDisplayMetrics());
    }
}
