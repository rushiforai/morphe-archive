package app.fontism.extension.brave;

import android.content.Context;

/** Summary under Settings > Appearance > Font: the selected font, or Default. */
public final class BraveFontSummary {
    private BraveFontSummary() {}

    public static String summary() {
        try {
            Context context = BraveStrings.application();
            if (context != null
                    && BraveFontStore.SOURCE_INTERNAL.equals(BraveFontStore.source(context))
                    && BraveFontStore.hasValidInternalFont(context)) {
                return BraveFontStore.displayName(context);
            }
        } catch (Throwable ignored) {
            // Fall through to the browser default.
        }
        return BraveStrings.get(BraveStrings.application(), "fontism_font_default", "Default");
    }
}
