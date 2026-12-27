package app.morphe.extension.chmate;

import android.content.Context;

public final class ThreadTextSizeLimit {
    static final String KEY = "threadTextSizeMaximum50";

    private ThreadTextSizeLimit() {}

    // The 191 picker represents sizes as 5 + progress / 4.
    public static int progressMaximum(int original) {
        return maximum(25f) == 50f ? 180 : original;
    }

    public static float maximum(float original) {
        Context context = Haiagaru.applicationContextForExtension();
        if (context == null) return original;
        return context.getSharedPreferences(Haiagaru.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY, true) ? 50f : original;
    }
}
