package app.mapsvoice.extension.livecard.carinfo;

import android.content.SharedPreferences;
import android.os.Bundle;

import app.mapsvoice.extension.livecard.Order;

import java.util.ArrayList;
import java.util.List;

/**
 * The settings of "Car info" on a BYD Destroyer 05, and only there: the parts shown, the fuel in litres (its tank's
 * size is known), and the look of its drawing. Another car gets the card without any of this, and their preferences
 * have this car's name in them, so a car added later starts with its own.
 */
final class Destroyer05 {
    /** The car's name in BYD Destroyer Services (car_model); a trim may follow it. */
    private static final String MODEL = "BYD Destroyer 05";

    /** The parts of the page that can be turned off (on until then): id, name, description. Ids as in the module. */
    private static final String[][] PARTS = {
            {"levels", "Battery and fuel", "The level and range of each"},
            {"range", "Gear and range", "The gear (P R N D), and the electric and fuel range together"},
            {"tyres", "Tyre pressure", "On a drawing of the car, which also shows open doors"},
            {"fuel_use", "Fuel use", "Measured, and the car's own average"},
            {"distance", "Distance", "Total, electric and hybrid"},
            {"openings", "Doors and windows", "Which ones are open"},
    };
    /** The colours of the car's drawing, the first one until chosen: id, name. Ids as in the module. */
    private static final String[][] COLOURS = {
            {"cosmos_black", "Cosmos Black"},
            {"arctic_white", "Arctic White"},
            {"harbour_grey", "Harbour Grey"},
            {"quartz_blue", "Quartz Blue"},
    };
    private static final String PREFIX = "car_info_destroyer05_", SHOW = PREFIX + "show_", COLOUR = PREFIX + "colour",
            SUNROOF = PREFIX + "sunroof", LITRES = PREFIX + "litres", ORDER = PREFIX + "order";

    private Destroyer05() {
    }

    /** [info]: what {@link CarInfo#info} gave. */
    static boolean is(Bundle info) {
        String model = info == null ? null : info.getString("car_model");
        return model != null && (model.equals(MODEL) || model.startsWith(MODEL + " "));
    }

    static boolean isKey(String key) {
        return key != null && key.startsWith(PREFIX);
    }

    /** The settings, for the module, and what they don't say yet from [info]. */
    static Bundle values(SharedPreferences preferences, Bundle info) {
        List<String> hidden = new ArrayList<>();
        for (String[] part : PARTS) if (!preferences.getBoolean(SHOW + part[0], true)) hidden.add(part[0]);
        Bundle values = new Bundle();
        values.putStringArray("order", order(preferences).toArray(new String[0]));
        values.putStringArray("hidden", hidden.toArray(new String[0]));
        values.putString("colour", preferences.getString(COLOUR, COLOURS[0][0]));
        values.putBoolean("sunroof", preferences.getBoolean(SUNROOF, info.getBoolean("has_sunroof")));   // the trim has one (Premium), until chosen here
        values.putString("trim", info.getString("car_trim"));   // null before BYD Destroyer Services 1.3.0
        values.putBoolean("litres", preferences.getBoolean(LITRES, true));
        return values;
    }

    /** The parts' ids in the order chosen. */
    private static List<String> order(SharedPreferences preferences) {
        return Order.of(preferences.getString(ORDER, null), column(PARTS, 0));
    }

    /** The settings and their names, for the module's settings page. */
    static Bundle page(SharedPreferences preferences, Bundle info) {
        Bundle values = values(preferences, info);
        List<String> order = order(preferences);
        String[][] parts = PARTS.clone();
        java.util.Arrays.sort(parts, java.util.Comparator.comparingInt(part -> order.indexOf(part[0])));
        values.putStringArray("part_ids", column(parts, 0));
        values.putStringArray("part_names", column(parts, 1));
        values.putStringArray("part_notes", column(parts, 2));
        values.putStringArray("colour_ids", column(COLOURS, 0));
        values.putStringArray("colour_names", column(COLOURS, 1));
        return values;
    }

    private static String[] column(String[][] rows, int at) {
        String[] column = new String[rows.length];
        for (int i = 0; i < rows.length; i++) column[i] = rows[i][at];
        return column;
    }

    /** A change on the settings page: "colour:id", "sunroof:true", "litres:true", "show:part:true" or "move:part:up". */
    static void change(SharedPreferences preferences, String action) {
        String[] parts = action.split(":");
        boolean on = Boolean.parseBoolean(parts[parts.length - 1]);
        SharedPreferences.Editor editor = preferences.edit();
        switch (parts[0]) {
            case "colour":
                editor.putString(COLOUR, parts[1]);
                break;
            case "sunroof":
                editor.putBoolean(SUNROOF, on);
                break;
            case "litres":
                editor.putBoolean(LITRES, on);
                break;
            case "show":
                editor.putBoolean(SHOW + parts[1], on);
                break;
            case "move":
                editor.putString(ORDER, Order.moved(order(preferences), parts[1], "up".equals(parts[2]) ? -1 : 1));
                break;
        }
        editor.apply();
    }
}
