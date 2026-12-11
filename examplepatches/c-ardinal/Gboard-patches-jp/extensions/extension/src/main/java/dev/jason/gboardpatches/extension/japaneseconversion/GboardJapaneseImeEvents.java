package dev.jason.gboardpatches.extension.japaneseconversion;

import android.util.Log;

import dev.jason.gboardpatches.extension.japaneseqwertyglide.GboardJapaneseQwertyGlideSpacing;

/** SimpleJapaneseIme.p(ojj) entry hook: sees every key event before Gboard handles it. */
public final class GboardJapaneseImeEvents {
    private GboardJapaneseImeEvents() {
    }

    /** Returns true when the event was consumed and Gboard must not handle it. Never throws. */
    public static boolean onEvent(Object ime, Object event) {
        try {
            GboardJapaneseQwertyGlideSpacing.observeIme(ime, event);
        } catch (Throwable failure) {
            Log.w(GboardJapaneseCandidatePipeline.TAG, "glide observer failed", failure);
        }
        try {
            GboardJapaneseCandidatePipeline.instance().observeIme(ime);
            return GboardLiveConversion.instance().onKey(ime, event);
        } catch (Throwable failure) {
            Log.w(GboardJapaneseCandidatePipeline.TAG, "live conversion key handling failed", failure);
            return false;
        }
    }
}
