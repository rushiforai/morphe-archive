package com.google.android.apps.camera.ui.shutterbutton;

import android.content.Context;
import android.view.View;

/** The app's own class, only here to compile against. */
public class ShutterButton extends View {
    public ShutterButton(Context context) { super(context); }

    /** Whether a click takes a photo right now. */
    public final native boolean p();
}
