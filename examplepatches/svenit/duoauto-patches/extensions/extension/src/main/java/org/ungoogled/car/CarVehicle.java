package org.ungoogled.car;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.CarToast;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.CarColor;
import androidx.car.app.model.CarIcon;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;
import androidx.core.graphics.drawable.IconCompat;

import org.ungoogled.ui.Vi;

import java.util.regex.Pattern;

/** The selected vehicle applies to routes requested from the projected Maps UI. */
public final class CarVehicle {
    private static final String PREFS = "car_vehicle";
    private static final String MOTORCYCLE = "motorcycle";
    private static final Pattern MODE_PARAMETER = Pattern.compile("(^|[?&])mode=[^&]*");
    private static volatile MapsCarScreen activeScreen;
    private static volatile SharedPreferences preferences;

    private CarVehicle() {}

    static void attach(MapsCarScreen screen) {
        preferences = screen.getCarContext().getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        activeScreen = screen;
    }

    static void detach(MapsCarScreen screen) {
        if (activeScreen == screen) activeScreen = null;
    }

    static MapsCarScreen activeScreen() {
        return activeScreen;
    }

    /** Read by Maps' car vehicle provider. Zero leaves stock behavior in other sessions. */
    public static int mode() {
        return activeScreen == null ? 0 : preferences.getBoolean(MOTORCYCLE, false) ? 2 : 1;
    }

    public static boolean twoWheelerAvailable(boolean available) {
        return available || mode() == 2;
    }

    public static CharSequence title() {
        return Vi.t("Navigation vehicle");
    }

    public static Runnable openSettings() {
        return () -> {
            MapsCarScreen screen = activeScreen;
            if (screen != null && screen.getScreenManager().getTop() == screen) {
                screen.getScreenManager().push(new VehicleSettings(screen.getCarContext(), preferences));
            }
        };
    }

    static Intent applyTo(Intent intent) {
        if (mode() != 2) return intent;
        Uri uri = intent.getData();
        String data = uri.getEncodedSchemeSpecificPart();
        java.util.regex.Matcher existing = MODE_PARAMETER.matcher(data);
        if (existing.find()) {
            data = existing.replaceAll("$1mode=l");
        } else {
            data += "geo".equals(uri.getScheme()) && !data.contains("?") ? "?mode=l" : "&mode=l";
        }
        return new Intent(intent).setData(uri.buildUpon().encodedOpaquePart(data).build());
    }

    private static final class VehicleSettings extends Screen {
        private final SharedPreferences prefs;

        VehicleSettings(CarContext context, SharedPreferences prefs) {
            super(context);
            this.prefs = prefs;
        }

        private Row vehicleRow(String label, String drawable) {
            CarContext context = getCarContext();
            Row.Builder row = new Row.Builder().setTitle(Vi.t(label));
            int iconId = context.getResources().getIdentifier(drawable, "drawable", context.getPackageName());
            if (iconId != 0) {
                CarIcon icon = new CarIcon.Builder(IconCompat.createWithResource(context, iconId))
                        .setTint(CarColor.DEFAULT)
                        .build();
                row.setImage(icon, Row.IMAGE_TYPE_ICON);
            }
            return row.build();
        }

        @NonNull
        @Override
        public Template onGetTemplate() {
            ItemList items = new ItemList.Builder()
                    .addItem(vehicleRow("Car", "gs_directions_car_vd_theme_24"))
                    .addItem(vehicleRow("Motorcycle", "gs_two_wheeler_vd_theme_24"))
                    .setSelectedIndex(prefs.getBoolean(MOTORCYCLE, false) ? 1 : 0)
                    .setOnSelectedListener(index -> {
                        prefs.edit().putBoolean(MOTORCYCLE, index == 1).apply();
                        CarToast.makeText(getCarContext(), Vi.t("Applies to the next route"), CarToast.LENGTH_SHORT).show();
                        finish();
                    }).build();
            return new ListTemplate.Builder().setTitle(title()).setHeaderAction(Action.BACK)
                    .setSingleList(items).build();
        }
    }
}
