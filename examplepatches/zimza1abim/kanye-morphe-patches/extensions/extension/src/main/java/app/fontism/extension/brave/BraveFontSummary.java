package app.fontism.extension.brave;

import android.content.Context;

import app.fontism.extension.chromium.FontStore;

/** Summary under Settings > Appearance > Font: the selected font, or Default. */
public final class BraveFontSummary {
    private BraveFontSummary() {}

    public static String summary() {
        try {
            Context context = BraveStrings.application();
            if (context != null
                    && FontStore.SOURCE_INTERNAL.equals(FontStore.source(context))
                    && FontStore.hasValidInternalFont(context)) {
                return FontStore.displayName(context);
            }
        } catch (Throwable ignored) {
            // Fall through to the browser default.
        }
        return BraveStrings.get(BraveStrings.application(), "fontism_font_default", "Default");
    }
}
