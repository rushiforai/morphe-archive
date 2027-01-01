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

    private static String current = "";

    static void apply(Activity a) {
        TreeMap<Integer, Integer> colors = wanted(a);
        String key = colors.toString();
        try {
            a.getResources().addLoaders(LOADER);
            if (key.equals(current) || (colors.isEmpty() && current.isEmpty())) return;
            ResourcesProvider old = provider;
            provider = colors.isEmpty() ? null : build(a, colors);
            LOADER.setProviders(provider == null
                    ? Collections.emptyList() : Collections.singletonList(provider));
            if (old != null) old.close();
            current = key;
        } catch (Exception e) {
            android.util.Log.e("KH Patches", "Color override failed", e);
            android.widget.Toast.makeText(a, "KH Patches colors failed: " + e, android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private static TreeMap<Integer, Integer> wanted(Activity a) {
        TreeMap<Integer, Integer> colors = new TreeMap<>();
        if (Morphe.amoled(a) || AmazeSkin.on(a)) {
            for (String name : Morphe.names(a, "morphe_amoled_colors")) put(a, colors, name, Color.BLACK);
        }
        String[] accents = Morphe.names(a, "morphe_accent");
        if (accents.length == 0 || !Morphe.prefs(a).contains("accent")) return colors;
        int color = Morphe.prefs(a).getInt("accent", 0);
        if (accents[0].equals("md3")) {
            material3(a, colors, color);
            return colors;
        }
        for (String name : accents) {
            // Selection backgrounds stay translucent.
            put(a, colors, name, name.endsWith("_background") ? (color & 0xffffff) | 0x33000000 : color);
        }
        put(a, colors, "onPrimary", Color.luminance(color) > 0.35f ? Color.BLACK : Color.WHITE);
        return colors;
    }

    /** Material 3 apps such as Aegis name a light and a dark set of color roles. */
    private static void material3(Activity a, TreeMap<Integer, Integer> colors, int color) {
        for (String mode : new String[]{"light", "dark"}) {
            boolean dark = mode.equals("dark");
            int container = mix(color, dark ? Color.BLACK : Color.WHITE, dark ? 0.55f : 0.75f);
            int onContainer = mix(color, dark ? Color.WHITE : Color.BLACK, 0.75f);
            for (String role : new String[]{"primary", "secondary", "tertiary"}) {
                String name = "md_theme_" + mode + "_";
                String upper = Character.toUpperCase(role.charAt(0)) + role.substring(1);
                put(a, colors, name + role, color);
                put(a, colors, name + "on" + upper, textOn(color));
                put(a, colors, name + role + "Container", container);
                put(a, colors, name + "on" + upper + "Container", onContainer);
            }
        }
    }

    private static int textOn(int color) {
        return Color.luminance(color) > 0.35f ? Color.BLACK : Color.WHITE;
    }

    private static int mix(int from, int to, float amount) {
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * amount),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * amount),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * amount));
    }

    private static ResourcesProvider build(Activity a, TreeMap<Integer, Integer> colors) throws Exception {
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
