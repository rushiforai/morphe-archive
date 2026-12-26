package app.nogoogle.gboard;

import android.content.pm.PackageManager;
import android.view.inputmethod.EditorInfo;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** The toolbar's Autocorrect button (ToolbarButton): no autocorrect in the app it's tapped in, until it's tapped there again. */
@SuppressWarnings("unused")
public final class AppAutocorrect {
    private AppAutocorrect() {
    }

    /** Called before Gboard decides whether to autocorrect in a text field: true when it must not. */
    public static boolean off(EditorInfo field) {
        return field != null && NoGoogleSettings.bool(NoGoogleSettings.EDIT_BUTTONS) && apps().contains(field.packageName);
    }

    static void toggle() {
        EditorInfo field = KeyboardNote.field();
        if (field == null) return;
        if (!KeyboardExtras.gboardSettings().getBoolean("pref_key_auto_correction", true)) {
            KeyboardNote.show("Auto-correction is off in Gboard's settings");
            return;
        }
        Set<String> apps = apps();
        boolean off = apps.add(field.packageName);
        if (!off) apps.remove(field.packageName);
        NoGoogleSettings.put(NoGoogleSettings.NO_AUTOCORRECT, String.join(" ", apps));
        KeyboardNote.restartField(); // Gboard decides about it when a field starts
        KeyboardNote.show((off ? "No autocorrect in " : "Autocorrect in ") + name(field.packageName));
    }

    private static Set<String> apps() {
        return new HashSet<>(Arrays.asList(NoGoogleSettings.str(NoGoogleSettings.NO_AUTOCORRECT).split(" ")));
    }

    private static String name(String app) {
        PackageManager apps = NoGoogleSettings.context().getPackageManager();
        try {
            return apps.getApplicationLabel(apps.getApplicationInfo(app, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return app;
        }
    }
}
