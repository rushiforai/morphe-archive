package io.github.jibrilfr.truequeue.extension.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Where everything is saved on the device. */
public final class Preferences {

    private static final String NAME = "truequeue";

    private Preferences() {
    }

    public static SharedPreferences of(Context context) {
        return context.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }
}
