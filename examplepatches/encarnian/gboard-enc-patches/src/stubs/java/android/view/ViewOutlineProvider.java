package android.view;

import android.graphics.Outline;

/**
 * Compile-only Android API 21+ stub for {@link android.view.ViewOutlineProvider}.
 * Used solely during javac compilation against legacy android.jar; NEVER packaged into gboard_ui.dex.
 */
public abstract class ViewOutlineProvider {
    public static final ViewOutlineProvider BACKGROUND = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {}
    };

    public abstract void getOutline(View view, Outline outline);
}
