// Based on bearinmindcat/morphe-patches (GPL-3.0) @ 5f79152, extensions/samsungkeyboard/src/main/java/org/ungoogled/samsungkeyboard/LocalClipboard.java.
// Modified for Heval's Morphe Patches on 2026-11-13: package renamed to app.template.extension.samsungkeyboard.
// Modified on 2026-11-30: the clipboard feed and the self checks moved to ClipboardHistory.

package app.template.extension.samsungkeyboard;

import android.content.Context;

import com.samsung.android.content.clipboard.SemClipboardManager;

/**
 * The keyboard's clipboard service off One UI. On a Galaxy phone Samsung's clipboard service hands the keyboard every
 * copy; elsewhere there is no such service, so the keyboard hid its clipboard. This stands in for the service
 * (Services answers "semclipboard" with it only where the phone has none): it says the clipboard is on, and
 * ClipboardHistory adds each copied text to the keyboard's history.
 */
public final class LocalClipboard extends SemClipboardManager {
    private static LocalClipboard instance;

    private LocalClipboard() {
    }

    /** The one stand-in for the process; the first call starts the clipboard feed. */
    static synchronized LocalClipboard get(Context context) {
        if (instance == null) {
            instance = new LocalClipboard();
            ClipboardHistory.start(context);
        }
        return instance;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
