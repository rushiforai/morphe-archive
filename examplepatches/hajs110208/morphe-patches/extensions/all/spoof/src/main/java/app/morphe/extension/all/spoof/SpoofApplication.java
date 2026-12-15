package app.morphe.extension.all.spoof;

import android.app.Application;

/** Used when the app does not declare its own Application class. */
public class SpoofApplication extends Application {
    static {
        SpoofOriginalApp.init();
    }
}
