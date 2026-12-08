package app.patchlab.music.aidj;

import android.content.Context;

/**
 * Compatibility facade preserving existing callers while presenting the new
 * native Android Mixer Console ("Mezclador DJ").
 */
public final class DjFeedbackDialog {

    private DjFeedbackDialog() {}

    public static void show(final Context ctx) {
        DjConsoleSheet.show(ctx);
    }
}
