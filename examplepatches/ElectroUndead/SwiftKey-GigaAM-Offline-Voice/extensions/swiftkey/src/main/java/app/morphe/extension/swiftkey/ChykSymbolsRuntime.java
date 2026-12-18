package app.morphe.extension.swiftkey;

import android.content.res.Resources;
import android.util.Log;

import app.morphe.extension.swiftkey.mods.settings.ModSettings;

/**
 * Runtime switch for the Chyk typography & BB-codes 123/symbols panel.
 * Controlled from "Mods" settings ({@link ModSettings#chykSymbolsPanel()}); off by default.
 */
@SuppressWarnings("unused")
public final class ChykSymbolsRuntime {
    private static final String TAG = "SwiftKeyChykSymbols";

    private static volatile boolean initialized = false;
    private static int stockSymbolsId;
    private static int stockSymbolsCompactId;
    private static int stockSymbolsTopRowId;
    private static int stockSymbolsTopRowCompactId;
    private static int stockSymbolsAltId;
    private static int stockSymbolsAltCompactId;

    private static int customSymbolsId;
    private static int customSymbolsTopRowId;
    private static int customSymbolsAltId;

    private ChykSymbolsRuntime() {}

    public static int resolveRawId(Resources res, int resId) {
        if (res == null || resId == 0 || resId == -1) {
            return resId;
        }
        if (!ModSettings.chykSymbolsPanel()) {
            return resId;
        }
        ensureInitialized(res, resId);
        if ((resId == stockSymbolsId || resId == stockSymbolsCompactId) && customSymbolsId != 0) {
            return customSymbolsId;
        }
        if ((resId == stockSymbolsTopRowId || resId == stockSymbolsTopRowCompactId) && customSymbolsTopRowId != 0) {
            return customSymbolsTopRowId;
        }
        if ((resId == stockSymbolsAltId || resId == stockSymbolsAltCompactId) && customSymbolsAltId != 0) {
            return customSymbolsAltId;
        }
        return resId;
    }

    private static synchronized void ensureInitialized(Resources res, int sampleResId) {
        if (initialized) {
            return;
        }
        try {
            String pkg = res.getResourcePackageName(sampleResId);
            stockSymbolsId = res.getIdentifier("keyboard_layout_symbols", "raw", pkg);
            stockSymbolsCompactId = res.getIdentifier("keyboard_layout_symbols_compact", "raw", pkg);
            stockSymbolsTopRowId = res.getIdentifier("keyboard_layout_symbols_top_row", "raw", pkg);
            stockSymbolsTopRowCompactId = res.getIdentifier("keyboard_layout_symbols_top_row_compact", "raw", pkg);
            stockSymbolsAltId = res.getIdentifier("keyboard_layout_symbols_alt", "raw", pkg);
            stockSymbolsAltCompactId = res.getIdentifier("keyboard_layout_symbols_alt_compact", "raw", pkg);

            customSymbolsId = res.getIdentifier("keyboard_layout_custom_chyk_symbols", "raw", pkg);
            customSymbolsTopRowId = res.getIdentifier("keyboard_layout_custom_chyk_symbols_top_row", "raw", pkg);
            customSymbolsAltId = res.getIdentifier("keyboard_layout_custom_chyk_symbols_alt", "raw", pkg);

            initialized = true;
            Log.i(TAG, "Resolved Chyk symbols IDs (pkg=" + pkg + "): sym=" + customSymbolsId
                    + " top=" + customSymbolsTopRowId + " alt=" + customSymbolsAltId);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to resolve Chyk symbols resource IDs", t);
        }
    }
}
