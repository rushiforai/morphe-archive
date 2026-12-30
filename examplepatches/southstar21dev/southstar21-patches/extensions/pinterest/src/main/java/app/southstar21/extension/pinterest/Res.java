package app.southstar21.extension.pinterest;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.util.TypedValue;
import android.view.View;

import java.util.concurrent.ConcurrentHashMap;

/** Pinterest's resources, looked up by name. */
public final class Res {
    /** Pinterest's own package name. */
    public static final String PACKAGE = "com.pinterest";

    /** View ids by name: the bar asks for the same few on every frame, and a lookup by name is slow. */
    private static final ConcurrentHashMap<String, Integer> VIEW_IDS = new ConcurrentHashMap<>();

    private Res() {
    }

    /**
     * The id of Pinterest's resource {@code name} of {@code type} ("id", "string", "dimen"...), or 0
     * if it has none. Resources keep the original package name even when the app was renamed, so
     * that's tried first, then the app's own.
     */
    public static int id(Context context, String name, String type) {
        Resources res = context.getResources();
        int id = res.getIdentifier(name, type, PACKAGE);
        return id != 0 ? id : res.getIdentifier(name, type, context.getPackageName());
    }

    /** The view called {@code name} inside {@code root}, or null. */
    public static View find(View root, String name) {
        Integer id = VIEW_IDS.get(name);
        if (id == null) {
            id = id(root.getContext(), name, "id");
            VIEW_IDS.put(name, id);
        }
        return id != 0 ? root.findViewById(id) : null;
    }

    /** The color Pinterest's theme {@code context} has gives its attribute {@code name}, or 0 if it has none. */
    public static int themeColor(Context context, String name) {
        TypedValue value = new TypedValue();
        int id = id(context, name, "attr");
        if (id == 0 || !context.getTheme().resolveAttribute(id, value, true)) return 0;
        return value.resourceId != 0 ? context.getColor(value.resourceId) : value.data;
    }

    /** The activity {@code context} belongs to, or null. */
    public static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
