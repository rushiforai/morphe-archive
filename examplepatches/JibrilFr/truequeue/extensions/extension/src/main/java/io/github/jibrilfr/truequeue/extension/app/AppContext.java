package io.github.jibrilfr.truequeue.extension.app;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;

import androidx.annotation.Nullable;

/** The context of the app, which is available before any screen opens. */
public final class AppContext {

    @Nullable
    private static volatile Application application;

    private AppContext() {
    }

    @Nullable
    @SuppressLint({"PrivateApi", "DiscouragedPrivateApi"})
    public static Context get() {
        if (application == null) {
            try {
                application = (Application) Class.forName("android.app.ActivityThread")
                        .getMethod("currentApplication").invoke(null);
            } catch (ReflectiveOperationException ex) {
                Log.error("Could not get the context of the app", ex);
            }
        }
        return application;
    }
}
