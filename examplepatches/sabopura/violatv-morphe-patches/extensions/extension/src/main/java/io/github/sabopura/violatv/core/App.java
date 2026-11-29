package io.github.sabopura.violatv.core;

import android.content.Context;

/** The app's context, kept from the start hook for code that runs where Twitch passes none. */
public final class App {
    private static volatile Context context;

    private App() {
    }

    static void set(Context application) {
        context = application.getApplicationContext();
    }

    /** Null only before Twitch's Application.onCreate, which runs before any screen. */
    public static Context context() {
        return context;
    }
}
