package org.ungoogled.car;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;

import org.ungoogled.ui.Vi;

/** Display options in Maps' native Android Auto settings. */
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

    public static CharSequence alertPositionTitle() {
        return Vi.t(OverlaySettings.ALERT_POSITION_TITLE);
    }

    public static Runnable openAlertPositionSettings() {
        return () -> {
            MapsCarScreen screen = CarVehicle.activeScreen();
            if (screen != null && screen.getScreenManager().getTop() == screen) {
                screen.getScreenManager().push(new AlertPositionSettings(screen.getCarContext()));
            }
        };
    }

    private static final class AlertPositionSettings extends Screen {
        AlertPositionSettings(CarContext context) {
            super(context);
        }

        @NonNull
        @Override public Template onGetTemplate() {
            CarContext context = getCarContext();
            ItemList.Builder items = new ItemList.Builder();
            for (String label : OverlaySettings.ALERT_POSITION_LABELS) {
                items.addItem(new Row.Builder().setTitle(Vi.t(label)).build());
            }
            return new ListTemplate.Builder().setTitle(alertPositionTitle()).setHeaderAction(Action.BACK)
                    .setSingleList(items.setSelectedIndex(OverlaySettings.alertPosition(context))
                            .setOnSelectedListener(position -> {
                                OverlaySettings.setAlertPosition(context, position);
                                finish();
                            }).build()).build();
        }
    }
}
