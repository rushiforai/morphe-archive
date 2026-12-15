package app.streamiocast.extension;

import android.content.Context;
import android.content.res.Resources;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Fixes the resource ids that the bundled libraries (Cast, MediaRouter and their AndroidX
 * dependencies) read.
 * <p>
 * Library code reads its resources through its own R classes, for example
 * {@code androidx.mediarouter.R.string.mr_system_route_name}. The extension brings those classes,
 * so their fields hold the ids of the extension build, which mean nothing in Stremio's resource table.
 * The resource patch adds the libraries' value resources to Stremio. This class then sets every
 * field to the id that Stremio's resource table has for the same type and name, or to 0 if there is
 * none, so a missing resource fails with Resources.NotFoundException instead of silently loading an
 * unrelated one.
 * <p>
 * Only R classes that the extension added are remapped, and R classes of Stremio's that the patch added
 * fields to (only their non-final fields, which are the added ones). The patch writes that list into
 * {@link #rClassNames()}.
 */
public final class LibraryResources {
    private static volatile boolean done;

    private LibraryResources() {
    }

    /**
     * Comma separated binary names, such as {@code androidx.mediarouter.R$string}.
     * The "Cast to Chromecast" patch replaces the return value.
     */
    public static String rClassNames() {
        return "";
    }

    public static synchronized void remap(Context context) {
        if (done) return;
        done = true;

        long start = System.nanoTime();
        Resources resources = context.getResources();
        String packageName = context.getPackageName();
        int found = 0, zeroed = 0;

        for (String className : rClassNames().split(",")) {
            if (className.isEmpty()) continue;
            int dollar = className.lastIndexOf('$');
            if (dollar < 0) continue;
            String type = className.substring(dollar + 1);
            if ("styleable".equals(type)) continue; // int[] attribute lists, used only when inflating views.

            Class<?> rClass;
            try {
                rClass = Class.forName(className);
            } catch (Throwable e) {
                continue;
            }
            for (Field field : rClass.getDeclaredFields()) {
                // Final fields are the app's own, with the app's ids; the others came with the extension.
                int modifiers = field.getModifiers();
                if (field.getType() != int.class || !Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) continue;
                try {
                    field.setAccessible(true);
                    int id = resources.getIdentifier(field.getName(), type, packageName);
                    field.setInt(null, id);
                    if (id != 0) found++;
                    else zeroed++;
                } catch (Throwable t) {
                    Log.w(CastHook.TAG, "Cannot remap " + className + "." + field.getName(), t);
                }
            }
        }
        Log.i(CastHook.TAG, "Library resources remapped in " + (System.nanoTime() - start) / 1_000_000
                + " ms: " + found + " found, " + zeroed + " not in the app");
    }
}
