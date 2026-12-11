package org.ungoogled.car;

import org.ungoogled.ui.Vi;

/** A switch in Maps' native Android Auto settings. */
public final class CarDisplayPreference {
    private final boolean oled;

    public CarDisplayPreference(boolean oled) {
        this.oled = oled;
    }

    public CharSequence title() {
        return Vi.t(oled ? "OLED mode" : "Flash red border when speeding");
    }

    public Object vs() {
        MapsCarScreen screen = CarVehicle.activeScreen();
        if (screen == null) return false;
        return oled ? OverlaySettings.oledMode(screen.getCarContext())
                : OverlaySettings.overspeedBorder(screen.getCarContext());
    }

    public void a(boolean checked) {
        MapsCarScreen screen = CarVehicle.activeScreen();
        if (screen == null) return;
        if (oled) OverlaySettings.setOledMode(screen.getCarContext(), checked);
        else OverlaySettings.setOverspeedBorder(screen.getCarContext(), checked);
    }
}
