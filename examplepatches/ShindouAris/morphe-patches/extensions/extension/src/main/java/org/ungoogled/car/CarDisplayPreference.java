package org.ungoogled.car;

import org.ungoogled.ui.Vi;

/** A switch in Maps' native Android Auto settings. */
public final class CarDisplayPreference {
    private final boolean rotaryControls;

    public CarDisplayPreference(boolean rotaryControls) {
        this.rotaryControls = rotaryControls;
    }

    public CharSequence title() {
        return Vi.t(rotaryControls ? "Rotary controls" : "Flash red border when speeding");
    }

    public Object vs() {
        MapsCarScreen screen = CarVehicle.activeScreen();
        if (screen == null) return false;
        return rotaryControls ? screen.rotaryControlsEnabled()
                : OverlaySettings.overspeedBorder(screen.getCarContext());
    }

    public void a(boolean checked) {
        MapsCarScreen screen = CarVehicle.activeScreen();
        if (screen == null) return;
        if (rotaryControls) screen.setRotaryControlsEnabled(checked);
        else OverlaySettings.setOverspeedBorder(screen.getCarContext(), checked);
    }
}
