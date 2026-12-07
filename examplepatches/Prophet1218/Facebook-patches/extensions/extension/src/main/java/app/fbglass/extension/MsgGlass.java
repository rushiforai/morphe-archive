package app.fbglass.extension;

import android.app.Activity;

/** Messenger's entry point, injected at the start of its main screen's onCreate. */
public final class MsgGlass {
    static final String MAIN_SCREEN = "com.facebook.messenger.neue.MainActivity";

    private MsgGlass() { }

    public static void onCreate(Activity activity) {
        GlassBar.attach(activity, MAIN_SCREEN, DrawnTabs.MESSENGER);
    }
}
