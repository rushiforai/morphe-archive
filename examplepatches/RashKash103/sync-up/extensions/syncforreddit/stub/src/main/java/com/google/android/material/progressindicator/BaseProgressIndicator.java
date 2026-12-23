package com.google.android.material.progressindicator;

/**
 * Material's progress indicator, whose class keeps its name while its setters do not.
 *
 * <p>Compile only.
 */
public abstract class BaseProgressIndicator extends android.widget.ProgressBar {
    public BaseProgressIndicator(android.content.Context context) {
        super(context);
    }

    /** The colors the indicator is drawn in. */
    public void s(int... colors) {
    }

    /** The color of the track the indicator runs along. */
    public void u(int color) {
    }
}
