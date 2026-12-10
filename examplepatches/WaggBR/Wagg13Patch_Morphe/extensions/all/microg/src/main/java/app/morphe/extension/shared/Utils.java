package app.morphe.extension.shared;

import android.app.Dialog;
import android.content.Context;

/**
 * Stub mínimo da classe Utils para permitir compilação do módulo microg.
 * Implementações reais devem ser providas pelo módulo extensions/openprime/shared.
 */
public final class Utils {
    private Utils() {
    }

    public static Context getContext() {
        return null;
    }

    public static void runOnMainThreadDelayed(java.lang.Runnable runnable, long delayMillis) {
        // no-op stub
    }

    public static void showDialog(Context context, Dialog dialog) {
        // no-op stub
    }

    public static void showToastLong(String message) {
        // no-op stub
    }

    public static void runOnBackgroundThread(java.lang.Runnable runnable) {
        // no-op stub
    }
}
