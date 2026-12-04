/*
 * Copyright 2026 Save Instants contributors
 */
package app.saveinstants.extension;

import android.content.Context;

/**
 * Where text would be translated. HushGram carries a large translation table; this patch ships
 * English only, so the call sites stay as they were and answer their own text.
 */
public final class L10n {
    private L10n() {
    }

    public static String t(Context context, String text) {
        return text;
    }

    public static String t(String text) {
        return text;
    }
}