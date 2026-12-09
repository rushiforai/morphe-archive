package org.ungoogled.car;

import org.ungoogled.ui.Vi;

/** The native Android Auto settings row's reader and toggle callback. */
public final class OverspeedBorderPreference {
    public static CharSequence title() {
        return Vi.t("Flash red border when speeding");
    }

    public Object vs() {
        MapsCarScreen screen = CarVehicle.activeScreen();
        return screen != null && OverlaySettings.overspeedBorder(screen.getCarContext());
    }

    public void a(boolean checked) {
        MapsCarScreen screen = CarVehicle.activeScreen();
        if (screen != null) OverlaySettings.setOverspeedBorder(screen.getCarContext(), checked);
    }
}
