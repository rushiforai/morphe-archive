package dev.syrup.tekelsilen.extension;

import android.content.Context;

import app.reseam.runtime.Export;

/** Opens the app's own links, such as vfss://app/MARKETPLACE/WHEEL. */
@SuppressWarnings("unused")
public final class Links {
    private Links() {
    }

    /** Opens an app link on top of the screen of the context. The patch writes the body, because the router is obfuscated. */
    @Export
    public static native void open(Object link, Context context);
}
