package org.ungoogled.car;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import java.util.function.Consumer;

/**
 * Carhub reads the signs whenever Maps is open on screen and Carhub is the source, with or without navigation:
 * this holds the client open from the first of Maps' screens shown to the last one hidden. Nothing runs in the
 * background.
 */
final class CarHubForeground {
    private static final Consumer<WazeData> KEEP_OPEN = data -> { };
    private static Context app;
    private static int shown;
    private static boolean subscribed;
    private static final SharedPreferences.OnSharedPreferenceChangeListener SOURCE_CHANGED = (p, key) -> {
        if (WazeModSource.KEY.equals(key)) update();
    };

    private CarHubForeground() { }

    static void started(Activity activity) {
        if (app == null) {
            app = activity.getApplicationContext();
            WazeModSource.preferences(app).registerOnSharedPreferenceChangeListener(SOURCE_CHANGED);
        }
        shown++;
        update();
    }

    static void stopped() {
        if (shown > 0) shown--;
        update();
    }

    private static void update() {
        if (app == null) return;
        boolean wanted = shown > 0 && WazeModSource.DUOAUTO.equals(WazeModSource.selected(app));
        if (wanted == subscribed) return;
        subscribed = wanted;
        if (wanted) CarHubClient.get(app).subscribe(KEEP_OPEN);
        else CarHubClient.get(app).unsubscribe(KEEP_OPEN);
    }
}
