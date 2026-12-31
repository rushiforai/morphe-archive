package io.github.jibrilfr.truequeue.extension.app;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Finds the resources of the app by their name, and the translated texts that the patch adds to them. */
public final class AppResources {

    /** Looking for a resource by its name is slow. */
    private static final Map<String, Integer> IDS = new ConcurrentHashMap<>();

    private AppResources() {
    }

    /**
     * @param context The screen the text is shown on, which has the language of the app.
     * @param name    The name of the text, without its prefix.
     * @param values  What the text is filled with.
     */
    public static String text(Context context, String name, Object... values) {
        int id = id(context, "truequeue_" + name, "string");
        return id == 0 ? "" : context.getString(id, values);
    }

    /** @return A text of the app itself, or an empty text if it does not have it. */
    public static String textOfApp(Context context, String name) {
        int id = id(context, name, "string");
        return id == 0 ? "" : context.getString(id);
    }

    /** @return The id of the views of the app with this name, or {@link View#NO_ID}. */
    public static int viewId(Context context, String name) {
        int id = id(context, name, "id");
        return id == 0 ? View.NO_ID : id;
    }

    /** @return A copy of a picture of the app, or null if it does not have it. */
    @Nullable
    public static Drawable drawable(Context context, String name) {
        int id = id(context, name, "drawable");
        Drawable drawable = id == 0 ? null : context.getDrawable(id);
        return drawable == null ? null : drawable.mutate();
    }

    @SuppressLint("DiscouragedApi")
    private static int id(Context context, String name, String type) {
        return IDS.computeIfAbsent(type + "/" + name, key -> {
            Resources resources = context.getResources();
            // The app can be installed with another package name, but its resources keep the original one.
            String packageName = resources.getResourcePackageName(context.getApplicationInfo().icon);
            return resources.getIdentifier(name, type, packageName);
        });
    }
}
