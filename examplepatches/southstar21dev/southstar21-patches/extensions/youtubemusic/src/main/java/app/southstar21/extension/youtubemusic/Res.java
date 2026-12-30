package app.southstar21.extension.youtubemusic;

import android.content.Context;
import android.content.res.Resources;

/** YouTube Music's resources, looked up by name. */
public final class Res {
    /** YouTube Music's own package name. */
    public static final String PACKAGE = "com.google.android.apps.youtube.music";

    private Res() {
    }

    /**
     * The id of YouTube Music's resource {@code name} of {@code type} ("id", "string", "dimen"...),
     * or 0 if it has none. Resources keep the original package name even when the app was renamed
     * (MicroG support), so that's tried first, then the app's own.
     */
    public static int id(Context context, String name, String type) {
        Resources res = context.getResources();
        int id = res.getIdentifier(name, type, PACKAGE);
        return id != 0 ? id : res.getIdentifier(name, type, context.getPackageName());
    }

    /** The id of YouTube Music's view id {@code name}, or 0 if it has none. */
    public static int id(Context context, String name) {
        return id(context, name, "id");
    }

    /** The first of these view ids YouTube Music has, or 0: some views have another id in some versions. */
    public static int firstId(Context context, String... names) {
        for (String name : names) {
            int id = id(context, name);
            if (id != 0) return id;
        }
        return 0;
    }
}
