package io.github.jibrilfr.truequeue.extension.app;

import android.content.Context;
import android.widget.Toast;

/** Short messages at the bottom of the screen. */
public final class Messages {

    private Messages() {
    }

    /** @param name The name of the text, as for {@link AppResources#text}. */
    public static void show(String name) {
        Context context = AppContext.get();
        if (context != null) Toast.makeText(context, AppResources.text(context, name), Toast.LENGTH_SHORT).show();
    }
}
