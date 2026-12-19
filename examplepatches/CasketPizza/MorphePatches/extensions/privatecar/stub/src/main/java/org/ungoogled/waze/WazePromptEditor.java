package org.ungoogled.waze;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;

/** Compile-only interface to the controls included by wazeCustomizationPatch. */
public final class WazePromptEditor {
    public static native ColorStateList controlTint(Context context);
    public static native ColorStateList trackTint(Context context);
    public static native void tintActions(AlertDialog dialog);
}
