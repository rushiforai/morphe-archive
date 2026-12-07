package app.fbglass.extension;

import android.app.Activity;

/** Facebook's entry point, injected at the start of its main screen's onCreate. */
public final class FbGlass {
    static final String MAIN_SCREEN = "com.facebook.katana.activity.FbMainTabActivity";

    private FbGlass() { }

    public static void onCreate(Activity activity) {
        GlassBar.attach(activity, MAIN_SCREEN, ViewTabs.FACEBOOK);
    }
}
