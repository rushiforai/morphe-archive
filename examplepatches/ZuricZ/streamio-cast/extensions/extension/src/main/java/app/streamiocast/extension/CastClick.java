package app.streamiocast.extension;

import android.util.Log;

/**
 * The cast button's click handler. Stremio's icon button takes Kotlin's {@code Function0}, which
 * R8 renamed in the app, so the patch replaces {@link Function0Placeholder} in this class's
 * interfaces with the app's name for it.
 */
public final class CastClick implements Function0Placeholder {
    public static final CastClick INSTANCE = new CastClick();

    private CastClick() {
    }

    @Override
    public Object invoke() {
        try {
            CastButton.onClick();
        } catch (Throwable t) {
            Log.e(CastHook.TAG, "Cast button failed", t);
        }
        // Kotlin's Unit; Stremio's button ignores the result.
        return null;
    }
}
