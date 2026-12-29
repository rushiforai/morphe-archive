package org.telegram.ui.ActionBar;

import android.content.Context;
import android.content.DialogInterface;

/**
 * Compile-time-only shape of Telegram's AlertDialog.Builder verified in
 * Telegram Android 13.4.6 (build 74211). Never packaged into extension DEX.
 *
 * Methods taking/returning obfuscated unnamed-package types (Lod;, Lrd;)
 * are invoked via reflection in VibeGramDialogs to preserve exact descriptors.
 */
public class AlertDialog {
    public static class Builder {
        public Builder(Context context) {
        }

        public final void k(CharSequence title) {
        }

        public final void f(CharSequence message) {
        }

        public final void e(CharSequence[] items, DialogInterface.OnClickListener listener) {
        }
    }
}
