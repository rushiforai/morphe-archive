package io.github.forsigh.waze.extension.audioapps.radars;

import android.content.Context;

import java.lang.reflect.Method;

/**
 * The application object, without an Activity to hang it from. Waze is already running when any of
 * this code executes, so the initial application is set; reflection is wrapped because a failure
 * here must leave the camera feed off rather than take the app down.
 */
final class Contexts {

    private Contexts() {
    }

    static Context app() {
        try {
            Class<?> globals = Class.forName("android.app.AppGlobals");
            Method get = globals.getMethod("getInitialApplication");
            Object app = get.invoke(null);
            return app instanceof Context ? (Context) app : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
