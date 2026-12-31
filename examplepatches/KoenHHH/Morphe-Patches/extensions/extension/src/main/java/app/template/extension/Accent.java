package app.template.extension;

import android.app.Activity;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.graphics.Color;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Collections;
import java.util.TreeMap;

/** Overrides the app's color resources with a generated resource table (Android 11+). */
final class Accent {
    private static final ResourcesLoader LOADER = new ResourcesLoader();
    private static ResourcesProvider provider;
    private static Integer current;

    static void apply(Activity a) {
        if (Morphe.res(a, "morphe_accent", "string") == 0) return;
        Integer color = Morphe.prefs(a).contains("accent") ? Morphe.prefs(a).getInt("accent", 0) : null;
        try {
            a.getResources().addLoaders(LOADER);
            if (color == null ? current == null : color.equals(current)) return;
            ResourcesProvider old = provider;
            provider = color == null ? null : build(a, color);
            LOADER.setProviders(provider == null
                    ? Collections.emptyList() : Collections.singletonList(provider));
            if (old != null) old.close();
            current = color;
        } catch (Exception e) {
            android.util.Log.e("Morphe", "Accent color failed", e);
            android.widget.Toast.makeText(a, "Accent failed: " + e, android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private static ResourcesProvider build(Activity a, int color) throws Exception {
        TreeMap<Integer, Integer> colors = new TreeMap<>();
        int text = Color.luminance(color) > 0.35f ? Color.BLACK : Color.WHITE;
        put(a, colors, "primary", color);
        put(a, colors, "primaryVariant", color);
        put(a, colors, "onPrimary", text);
        File file = new File(a.getCacheDir(), "morphe_accent.arsc");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(ArscTable.colors(a.getPackageName(), colors));
        }
        try (ParcelFileDescriptor fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)) {
            return ResourcesProvider.loadFromTable(fd, null);
        }
    }

    private static void put(Activity a, TreeMap<Integer, Integer> colors, String name, int value) {
        int id = Morphe.res(a, name, "color");
        if (id != 0) colors.put(id, value);
    }
}
