package app.template.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import java.util.WeakHashMap;

/** Runtime part of the AdAway patches. init() is called from AdAwayApplication.onCreate. */
public final class Morphe implements Application.ActivityLifecycleCallbacks {
    private final WeakHashMap<Activity, String> applied = new WeakHashMap<>();

    private static boolean started;

    public static void init(Application app) {
        if (started) return;
        started = true;
        AmazeSkin.sync(app);
        app.registerActivityLifecycleCallbacks(new Morphe());
    }

    /** For apps without their own Application class. */
    public static void init(Activity a) {
        init(a.getApplication());
    }

    /** Comma separated color names a patch stored in a string resource. */
    static String[] names(Context c, String string) {
        int id = res(c, string, "string");
        return id == 0 ? new String[0] : c.getString(id).split(",");
    }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("morphe", Context.MODE_PRIVATE);
    }

    static int res(Context c, String name, String type) {
        return c.getResources().getIdentifier(name, type, c.getPackageName());
    }

    static boolean amoled(Activity a) {
        boolean night = (a.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        return night && res(a, "MorpheAmoled", "style") != 0 && prefs(a).getBoolean("amoled", true);
    }

    /** What a screen was drawn with; screens further back are redrawn when it changes. */
    private static String look(Activity a) {
        return amoled(a) + ":" + prefs(a).getInt("accent", 0);
    }

    @Override
    public void onActivityCreated(Activity a, Bundle state) {
        // Runs inside super.onCreate(), before the app inflates its layout.
        if (Build.VERSION.SDK_INT >= 30) Accent.apply(a);
        boolean on = amoled(a);
        applied.put(a, look(a));
        if (on) a.getTheme().applyStyle(res(a, "MorpheAmoled", "style"), true);
    }

    @Override
    public void onActivityResumed(Activity a) {
        String was = applied.get(a);
        if (was != null && !was.equals(look(a))) {
            a.recreate();
            return;
        }
        if (!amoled(a)) return;
        // The home header uses colorPrimary, so blacken it separately.
        View header = a.findViewById(res(a, "headerFrameLayout", "id"));
        if (header == null) return;
        // AdAway repaints it once its data has loaded, so check again before every draw.
        if (header.getTag() == null) {
            header.setTag("morphe");
            header.getViewTreeObserver().addOnPreDrawListener(() -> {
                blacken(header);
                return true;
            });
        }
        blacken(header);
        for (String id : new String[]{"appNameTextView", "versionTextView", "appDescriptionTextView"}) {
            View v = a.findViewById(res(a, id, "id"));
            if (v instanceof TextView) ((TextView) v).setTextColor(Color.WHITE);
        }
    }

    private static void blacken(View v) {
        Drawable background = v.getBackground();
        if (!(background instanceof ColorDrawable)
                || ((ColorDrawable) background).getColor() != Color.BLACK) {
            v.setBackgroundColor(Color.BLACK);
        }
    }

    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
    @Override public void onActivityDestroyed(Activity a) {}
}
