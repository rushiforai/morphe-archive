package app.prism.integration.twitter.settings;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** The optional patch bridge binds these methods to Piko's public settings widgets. */
final class PrismSettingsWidgets {
    private PrismSettingsWidgets() {}

    static int backgroundColor(Context context) {
        throw unavailable();
    }

    static TextView titleText(Context context) {
        throw unavailable();
    }

    static TextView summaryText(Context context) {
        throw unavailable();
    }

    static EditText textInput(Context context, CharSequence hint, int inputType) {
        throw unavailable();
    }

    static TextView sheetButton(Context context, CharSequence label) {
        throw unavailable();
    }

    static TextView dialogButton(Context context, CharSequence label) {
        throw unavailable();
    }

    static void add(LinearLayout body, View view, int top) {
        var params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(body.getContext(), top);
        body.addView(view, params);
    }

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static String text(Context context, String name, Object... values) {
        int id = context.getResources().getIdentifier("prism_settings_" + name, "string", context.getPackageName());
        return context.getString(id, values);
    }

    private static IllegalStateException unavailable() {
        return new IllegalStateException("The Piko Settings bridge is missing.");
    }
}
