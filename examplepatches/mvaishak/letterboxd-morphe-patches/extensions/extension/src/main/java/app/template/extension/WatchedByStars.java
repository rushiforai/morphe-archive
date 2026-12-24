package app.template.extension;

import android.content.res.Resources;
import android.view.View;

import app.template.extension.settings.Prefs;

/** Selects the Watched-by star resource when the native rating view is created. */
public final class WatchedByStars {
    private WatchedByStars() {}

    public static int colorResource(View view, int resource) {
        try {
            Resources resources = view.getResources();
            if (!"morphe_watched_by_stars".equals(resources.getResourceEntryName(resource))) return resource;
            Prefs.load(view.getContext());
            String color = Prefs.getBoolean(Prefs.KEY_BRIGHTER_WATCHED_BY_STARS, true)
                    ? "gray99AABB" : "gray445566";
            int selected = resources.getIdentifier(color, "color", view.getContext().getPackageName());
            return selected != 0 ? selected : resource;
        } catch (RuntimeException ignored) {
            return resource;
        }
    }
}
