package app.aurorabackends.aurora;

import android.content.Context;

/**
 * Text slot Function2 callback for Title (2), Subtitle (3), and live accent dot (4) (arity=2).
 */
public final class AccentTextCallback {
    public final int mode;
    public final Context context;

    public AccentTextCallback(int mode, Context context) {
        this.mode = mode;
        this.context = context;
    }
}
