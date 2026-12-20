package dev.coloros17.gboard.extension.runtime;

import android.content.Context;
import java.lang.ref.WeakReference;
import dev.coloros17.gboard.extension.theme.ColorOs17Prefs;

/**
 * Runtime hook helper for Aqua Gboard features (clipboard character limit).
 */
public final class AquaClipboardRuntime {
    private static WeakReference<Context> appContextRef;

    private AquaClipboardRuntime() {
    }

    public static void setAppContext(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContextRef = new WeakReference<>(app != null ? app : context);
    }

    /**
     * Invoked before `return-wide` on Gboard's `text_clip_item_char_limit` flag getter.
     * Falls back to the stock value when disabled or before Direct Boot unlock.
     */
    public static long resolveCharLimit(long stockLimit) {
        try {
            Context ctx = appContextRef != null ? appContextRef.get() : null;
            if (ctx == null || !ColorOs17Prefs.isUserUnlocked(ctx)) {
                return stockLimit;
            }
            ColorOs17Prefs.Config cfg = ColorOs17Prefs.snapshot(ctx);
            if (!cfg.clipboardLimitEnabled || cfg.clipboardCharLimit <= 0) {
                return stockLimit;
            }
            return cfg.clipboardCharLimit;
        } catch (Throwable ignored) {
            return stockLimit;
        }
    }
}
