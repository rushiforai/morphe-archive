package app.prism.integration.twitter.api;

import android.content.Context;
import android.content.SharedPreferences;

/** Local title preferences, shared by the settings screen and the capture worker. */
public final class PrismTitlePreferences {
    private static final String KEY = "title_template";

    private PrismTitlePreferences() {}

    public static String load(Context context) {
        try {
            String template = preferences(context).getString(KEY, PrismTitleTemplate.DEFAULT);
            return PrismTitleTemplate.isValid(template) ? template : PrismTitleTemplate.DEFAULT;
        } catch (ClassCastException invalid) {
            return PrismTitleTemplate.DEFAULT;
        }
    }

    public static boolean save(Context context, String template) {
        if (!PrismTitleTemplate.isValid(template)) return false;
        return preferences(context).edit().putString(KEY, template).commit();
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("app.prism.integration.twitter.settings", Context.MODE_PRIVATE);
    }
}
