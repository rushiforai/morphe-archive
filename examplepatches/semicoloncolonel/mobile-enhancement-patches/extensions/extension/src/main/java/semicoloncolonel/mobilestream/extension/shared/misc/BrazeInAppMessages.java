package semicoloncolonel.mobilestream.extension.shared.misc;

import android.util.Log;

/**
 * Hides Braze in-app messages in any app that bundles Braze's UI SDK.
 *
 * BrazeInAppMessageManager asks the app's listener, default or custom, what to
 * do with each message before it shows it. The patch passes the listener's
 * answer through override(): DISPLAY_NOW becomes DISCARD, and DISPLAY_LATER
 * and DISCARD are kept. The listener still runs, so an app that uses messages
 * as commands still gets them; nothing is drawn.
 *
 * InAppMessageOperation is Braze's enum, read by name so no Braze classes are
 * needed to build this.
 */
@SuppressWarnings("unused")
public final class BrazeInAppMessages {
    private static final String TAG = "MSP-UNIVERSAL";

    private BrazeInAppMessages() {
    }

    /** Called with the listener's answer; returns the answer the manager acts on. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object override(Object operation) {
        try {
            if (operation instanceof Enum && "DISPLAY_NOW".equals(((Enum<?>) operation).name())) {
                Log.i(TAG, "Braze in-app message discarded");
                return Enum.valueOf(((Enum) operation).getDeclaringClass(), "DISCARD");
            }
        } catch (Throwable t) {
            Log.w(TAG, "Braze in-app message left as is", t);
        }
        return operation;
    }
}
