package io.github.sabopura.violatv.appearance;

import android.app.Dialog;
import android.view.Window;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** Our secondary windows are outside the activity view tree. Never change a system chooser. */
public final class DialogStyle {
    private DialogStyle() {
    }

    public static void apply(Dialog dialog) {
        if (dialog == null) return;
        try {
            if (Settings.enabled(Features.INTERFACE_CUSTOM_FONTS)) {
                Window window = dialog.getWindow();
                if (window != null) CustomFonts.watch(window.getDecorView());
            }
        } catch (Throwable error) {
            Guard.failed(Features.INTERFACE_CUSTOM_FONTS, error);
        }
    }
}
