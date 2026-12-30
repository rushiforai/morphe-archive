package app.southstar21.extension.reddit;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;

/** Reddit's resources, looked up by name. */
public final class Res {
    /** Reddit's own package name. */
    public static final String PACKAGE = "com.reddit.frontpage";

    private Res() {
    }

    /**
     * The id of Reddit's resource {@code name} of {@code type} ("id", "string"...), or 0 if it has none.
     * Resources keep the original package name even when the app was renamed, so that's tried first,
     * then the app's own.
     */
    public static int id(Context context, String name, String type) {
        Resources res = context.getResources();
        int id = res.getIdentifier(name, type, PACKAGE);
        return id != 0 ? id : res.getIdentifier(name, type, context.getPackageName());
    }

    public static Drawable drawable(Context context, String name) {
        int id = id(context, name, "drawable");
        return id == 0 ? null : context.getDrawable(id);
    }
}
