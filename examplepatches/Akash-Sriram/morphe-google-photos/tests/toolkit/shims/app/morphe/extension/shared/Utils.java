package app.morphe.extension.shared;

import android.content.Context;

public final class Utils {
    private static volatile Context context;

    private Utils() {}

    public static void setContext(Context ctx) { context = ctx; }
    public static Context getContext() { return context; }
    public static Context getContextOrNull() { return context; }
    public static void restartApp(Context ctx) {}
}
