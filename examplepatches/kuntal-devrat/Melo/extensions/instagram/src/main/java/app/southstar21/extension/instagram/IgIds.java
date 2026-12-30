package app.southstar21.extension.instagram;

import android.app.Activity;

/** Looks up Instagram's view ids by name. */
public final class IgIds {
    /** Instagram's own package, which its resources keep even in a clone. */
    public static final String PACKAGE = "com.instagram.android";

    private IgIds() {
    }

    /** The id named {@code name}, or 0. Falls back to the activity's package for a cloned or renamed app. */
    public static int find(Activity activity, String name) {
        android.content.res.Resources res = activity.getResources();
        int id = res.getIdentifier(name, "id", PACKAGE);
        if (id == 0) id = res.getIdentifier(name, "id", activity.getPackageName());
        return id;
    }
}
