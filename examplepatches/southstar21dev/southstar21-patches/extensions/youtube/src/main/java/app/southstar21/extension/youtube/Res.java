package app.southstar21.extension.youtube;

import android.content.Context;
import android.content.res.Resources;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** YouTube's resources, looked up by name. */
public final class Res {
    /** YouTube's own package name. */
    private static final String PACKAGE = "com.google.android.youtube";
    private static final Map<String, Integer> IDS = new ConcurrentHashMap<>();

    private Res() {
    }

    /**
     * The id of YouTube's resource {@code name} of {@code type} ("id", "string", "dimen"...), or 0
     * if it has none. Resources keep the original package name even when the app was renamed
     * (MicroG support), so that's tried first, then the app's own. Kept: asked again every frame.
     */
    public static int id(Context context, String name, String type) {
        String key = type + '/' + name;
        Integer known = IDS.get(key);
        if (known != null) return known;
        Resources res = context.getResources();
        int id = res.getIdentifier(name, type, PACKAGE);
        if (id == 0) id = res.getIdentifier(name, type, context.getPackageName());
        IDS.put(key, id);
        return id;
    }

    /** The id of YouTube's view id {@code name}, or 0 if it has none. */
    public static int id(Context context, String name) {
        return id(context, name, "id");
    }
}
