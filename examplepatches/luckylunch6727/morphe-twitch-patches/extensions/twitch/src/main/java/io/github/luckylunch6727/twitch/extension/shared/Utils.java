package io.github.luckylunch6727.twitch.extension.shared;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.util.TypedValue;
import android.view.View;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class Utils {
    private static final Map<String, Integer> ID_CACHE = new HashMap<>();

    private Utils() {
    }

    /**
     * @return The id of an app resource found by its name, or 0 if it does not exist.
     * Resource ids change between app versions, names usually do not.
     */
    public static int resourceId(Context context, String type, String name) {
        String key = type + '/' + name;
        Integer cached = ID_CACHE.get(key);
        if (cached != null) return cached;
        int id = context.getResources().getIdentifier(name, type, context.getPackageName());
        ID_CACHE.put(key, id);
        return id;
    }

    public static View findViewByName(View root, String idName) {
        int id = resourceId(root.getContext(), "id", idName);
        return id == 0 ? null : root.findViewById(id);
    }

    public static boolean isLandscape(Context context) {
        return context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
    }

    public static int dp(Context context, float dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, context.getResources().getDisplayMetrics()));
    }

    public static float sp(Context context, float sp) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, sp, context.getResources().getDisplayMetrics());
    }

    public static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    /** Japanese text when the device language is Japanese, English otherwise. */
    public static String str(String japanese, String english) {
        return "ja".equals(Locale.getDefault().getLanguage()) ? japanese : english;
    }
}
