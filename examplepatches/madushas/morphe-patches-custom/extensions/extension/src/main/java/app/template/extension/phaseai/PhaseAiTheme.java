package app.template.extension.phaseai;

import android.content.Context;

/**
 * Resolves the host application's accent for the Morphe settings screen.
 *
 * Settings activities are declared without a theme attribute, so they inherit the
 * host application theme: window background and default text colors already match
 * the app in both light and night configurations. What the stock widgets miss is
 * the app's accent, which Material apps expose as a color resource (usually
 * "colorPrimary"); this helper reads it by name.
 *
 * Every lookup fails open: unresolved values return 0 and callers keep the stock
 * widget styling, so a theme quirk can never crash the host app.
 */
public final class PhaseAiTheme {
    private PhaseAiTheme() {
    }

    /** Host color resolved by resource name (for example "colorPrimary"), or 0. */
    public static int hostColor(Context context, String name) {
        try {
            int id = context.getResources().getIdentifier(name, "color", context.getPackageName());
            if (id != 0) {
                return context.getColor(id);
            }
        } catch (Throwable ignored) {
            // Fail open: keep the stock styling.
        }
        return 0;
    }

    /** First non-zero host color from the given resource names, or 0. */
    public static int hostColor(Context context, String... names) {
        for (String name : names) {
            int color = hostColor(context, name);
            if (color != 0) {
                return color;
            }
        }
        return 0;
    }
}
