package dev.jason.gboardpatches.extension.manualincognito;

import android.view.inputmethod.EditorInfo;

public final class GboardManualIncognitoPolicy {
    static final int IME_FLAG_NO_PERSONALIZED_LEARNING = 0x01000000;
    private GboardManualIncognitoPolicy() {}
    static boolean stockRequested(EditorInfo i) { return i != null && (i.imeOptions & IME_FLAG_NO_PERSONALIZED_LEARNING) != 0; }
    static boolean effectiveIncognito(boolean s, boolean m) { return s || m; }
    static boolean blocked(boolean e, boolean a) { return e && !a; }
}
