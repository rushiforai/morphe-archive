package app.mapsvoice.extension.maps.byd;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.mapsvoice.extension.settings.RestartPrompt;
import app.mapsvoice.extension.settings.SettingsPage;

/**
 * Maps' own electric-car planner, fed the car's battery, for a plug-in hybrid (owner, 2026-12-19: only the stock planner's
 * look and elements).
 * <p>
 * BYD Settings → EV/Hybrid chooses Off (stock Maps: no electric car, no battery shown), EV (Maps' planner as it is, with
 * the car's battery from BYD Destroyer Services: {@link EnergyFeed}) or Hybrid (the same, with two changes for a DM-i):
 * <ul>
 * <li>battery on arrival: Maps' figure assumes the battery is the car's only power, so it is right until the battery
 * reaches the level the car keeps in hybrid mode; from there the engine holds that level. The figure is Maps', never
 * below that level (or below the battery now, when it is already lower). Maps shows every battery-on-arrival percentage
 * (guidance card, stops, search) through one constructor; the patch passes its text through {@link #arrivalText};</li>
 * <li>charging stops: Maps adds them by itself on a route longer than the battery. With "Don't add" (the default) Google's
 * flag for that is off ({@link #daisyChain}), so Maps plans without them; a charger can still be added by search.</li>
 * </ul>
 * Hybrid, fuel on arrival (owner, 2026-12-20: fuel and charge percentages in place of the battery estimate): Maps'
 * figure, read as an electric car's, says how much battery the trip needs; what it needs below the level the car keeps,
 * the engine makes, from fuel. That energy becomes kilometres through the car's own electric range, and the kilometres
 * fuel through the car's own fuel range, so the text reads "25% · ⛽ 62%" ({@link #fuelOnArrival}). Off in BYD Settings →
 * Battery → Fuel on arrival.
 * <p>
 * The search card's station shortcut (owner, 2026-12-20): Maps shows charging stations there for an electric car, which
 * it thinks this is once the planner is on, and fuel stations otherwise. BYD Settings → EV/Hybrid → Station shortcut
 * chooses Automatic (Maps' choice), Fuel or Charging, whatever the Battery choice ({@link #shortcutElectric},
 * {@link #shortcutHybrid}).
 * Off, and the charging stops choice, apply after Maps restarts. Logcat tag {@code MapsHybridBattery}.
 */
@SuppressWarnings("unused")
public final class HybridBattery {
    private static final String TAG = "MapsHybridBattery";
    /** The page name (owner, 2026-12-20: "EV/Hybrid"; it was "Battery"). */
    public static final String TITLE = "EV/Hybrid";
    private static final String PREFS = "byd_hybrid_battery";
    private static final String KEY_MODE = "mode", KEY_OLD_ON = "on", KEY_HOLD = "hold", KEY_STOPS = "maps_adds_stops",
            KEY_SHORTCUT = "station_shortcut", KEY_FUEL = "fuel_on_arrival";
    static final int OFF = 0, EV = 1, HYBRID = 2;
    private static final String[] MODE_LABELS = {"Off", "EV", "Hybrid"};
    private static final String[] STOP_LABELS = {"Don't add", "Maps adds them"};
    static final int SHORTCUT_AUTO = 0, SHORTCUT_FUEL = 1, SHORTCUT_CHARGING = 2;
    private static final String[] SHORTCUT_LABELS = {"Automatic", "Fuel", "Charging"};
    private static volatile int lastShortcut = -1;
    private static final String[] FUEL_LABELS = {"Hide", "Show"};
    /** The car's last good figures, for when a reading lacks one (no electric range at the kept level, say). */
    private static volatile double whPerKm = Double.NaN, kmPerFuelPercent = Double.NaN;
    /** The levels to choose from (%), and the one before a choice. */
    static final int[] HOLDS = {15, 20, 25, 30, 40, 50};
    /** The Destroyer 05 keeps 20% in Auto (owner, 2026-12-20; standing it may dip to 18% before the engine charges). */
    private static final int DEFAULT_HOLD = 20;
    /** Before anything is learned: Services' starting guess (Wh of driving per litre at the kept level), the 05's tank. */
    private static final double GUESS_WH_PER_LITRE = 2900, DEFAULT_TANK = 48;
    /** A percentage in Maps' text: "66%", "-12 %", "−12%". */
    private static final Pattern PERCENT = Pattern.compile("([-−]?)(\\d+)(\\s*%)");

    private static volatile String lastLog;
    /** Whether Maps adds charging stops, as this process read it first (null before). */
    private static volatile Boolean stopsAtStart;
    private static volatile int googleStops = -1;

    private HybridBattery() {
    }

    /** Turned on by the patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    private static SharedPreferences prefs() {
        Context c = BydCar.context();
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static int mode() {
        return mode(prefs());
    }

    /** The choice, read through [context] (Maps' Application at its start, before BydCar.context() works). */
    static int mode(Context context) {
        return mode(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE));
    }

    private static int mode(SharedPreferences p) {
        // Off until the person chooses (owner, 2026-12-19): stock Maps, like every other new feature.
        if (p == null) return OFF;
        if (!p.contains(KEY_MODE) && p.contains(KEY_OLD_ON))                          // 1.2.8-dev.1's switch
            return p.getBoolean(KEY_OLD_ON, false) ? HYBRID : EV;
        int m = p.getInt(KEY_MODE, OFF);
        return m >= OFF && m <= HYBRID ? m : OFF;
    }

    static int hold() {
        SharedPreferences p = prefs();
        return p == null ? DEFAULT_HOLD : p.getInt(KEY_HOLD, DEFAULT_HOLD);
    }

    /**
     * The level the car keeps now (owner, 2026-12-19: the car has Auto, its own choice, and Save, a level the driver
     * sets). In Save the car's own level, read from BYD Destroyer Services (API 10: drive_mode "keep", battery_hold);
     * in Auto, or with an older Services, the level chosen here, until drive logs show what Auto keeps.
     */
    static int levelKept() {
        int car = EnergyFeed.carHold();
        return "keep".equals(EnergyFeed.driveMode()) && car >= 0 ? car : hold();
    }

    /** Whether {@link #levelKept} is the car's own Save level now. */
    static boolean carSaveLevel() {
        return "keep".equals(EnergyFeed.driveMode()) && EnergyFeed.carHold() >= 0;
    }

    /** The stored choice: whether Maps adds charging stops by itself (default: no). */
    static boolean mapsAddsStops() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_STOPS, false);
    }

    /** The station shortcut choice (Automatic until chosen). */
    static int shortcut() {
        SharedPreferences p = prefs();
        int s = p == null ? SHORTCUT_AUTO : p.getInt(KEY_SHORTCUT, SHORTCUT_AUTO);
        return s >= SHORTCUT_AUTO && s <= SHORTCUT_CHARGING ? s : SHORTCUT_AUTO;
    }

    /** Whether Hybrid shows the fuel on arrival beside the battery (default: yes). */
    static boolean showFuel() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_FUEL, true);
    }

    /**
     * The fuel on arrival (%), or -1 when it can't be worked out. [maps]: Maps' battery on arrival as for an electric car;
     * [now]: the battery now; [kept]: the level the car keeps. The battery Maps' figure goes below that level (or below the
     * battery now, when that is lower) is made by the engine. It becomes kilometres at the car's own Wh per km (its battery
     * above the kept level over its electric range) and fuel at the car's own km per fuel percent (its fuel range over
     * its fuel). Both from BYD Destroyer Services; the last good ones are kept for readings without them.
     */
    static int fuelOnArrival(int maps, int now, int kept) {
        int fuel = EnergyFeed.fuel();
        if (fuel < 0) return -1;
        int energy = EnergyFeed.energyWh(), capacity = EnergyFeed.capacityWh();
        int electric = EnergyFeed.rangeElectric(), rangeFuel = EnergyFeed.rangeFuel();
        if (energy >= 0 && capacity > 0 && electric >= 10) {
            double above = energy - capacity * kept / 100.0;
            if (above > 0) whPerKm = above / electric;
        }
        if (rangeFuel > 0 && fuel > 0) kmPerFuelPercent = (double) rangeFuel / fuel;
        int floor = now >= 0 ? Math.min(now, kept) : kept;
        double wh = whPerKm, km = kmPerFuelPercent;
        // What Services learned while driving comes first (API 12): Wh/km on electricity, and L/100 km with the tank.
        double learnedWh = EnergyFeed.learnedWhPerKm(), learnedFuel = EnergyFeed.learnedFuelUse(), tank = EnergyFeed.tank();
        if (learnedWh > 0) wh = learnedWh;
        if (learnedFuel > 0 && tank > 0) km = tank / 100 / (learnedFuel / 100);   // km per 1% of the tank
        // Above the kept level the car drives on the battery, but its engine still helps at times (owner's drive log,
        // 2026-12-20: 1% of fuel over 5 "electric" km): the fuel Services learned for those km (API 13), when it has.
        double help = 0;
        double evFuel = EnergyFeed.learnedEvFuelUse();
        if (evFuel > 0 && capacity > 0 && wh > 0 && tank > 0 && now >= 0) {
            double electricKm = Math.max(0, now - Math.max(maps, floor)) / 100.0 * capacity / wh;
            help = electricKm * evFuel / 100 / tank * 100;                         // percent of the tank
        }
        if (maps >= floor) return (int) Math.max(0, Math.round(fuel - help));   // the battery covers the rest
        // Services 1.5.0.dev-8 (API 14) learned how much driving a litre gives with the battery at the kept level: the
        // energy Maps' figure goes below that level (it already holds the speed, the A/C and the hills) over that.
        double perLitre = EnergyFeed.learnedWhPerLitre();
        if (perLitre > 0 && capacity > 0 && tank > 0) {
            double litres = (floor - maps) / 100.0 * capacity / perLitre;
            return (int) Math.max(0, Math.min(100, Math.round(fuel - help - litres / tank * 100)));
        }
        if (!(capacity > 0)) return -1;
        if (!(wh > 0) || !(km > 0)) {
            // Nothing learned yet and no electric range to work from (the car shows 0 km near the kept level, owner's
            // photo 2026-12-21): BYD Destroyer Services' starting guess, 2.9 kWh of driving per litre at the kept level.
            if (!(tank > 0)) tank = DEFAULT_TANK;
            double litres = (floor - maps) / 100.0 * capacity / GUESS_WH_PER_LITRE;
            return (int) Math.max(0, Math.min(100, Math.round(fuel - help - litres / tank * 100)));
        }
        double neededKm = (floor - maps) / 100.0 * capacity / wh;
        return (int) Math.max(0, Math.min(100, Math.round(fuel - help - neededKm / km)));
    }

    // ---- Injection points ----

    /**
     * The search card's shortcut row, Maps' first question: is the car electric only (its row with charging stations)?
     * Fuel: no; Charging: yes; Automatic: Maps' answer.
     */
    public static boolean shortcutElectric(boolean maps) {
        try {
            int s = shortcut();
            boolean result = s == SHORTCUT_FUEL ? false : s == SHORTCUT_CHARGING || maps;
            if (lastShortcut != s) {
                lastShortcut = s;
                Log.i(TAG, "Station shortcut: " + SHORTCUT_LABELS[s] + " (Maps' car electric only: " + maps + ")");
            }
            return result;
        } catch (Throwable t) {
            return maps;
        }
    }

    /**
     * Its second question, asked when the first says no: is the car a plug-in hybrid (the hybrid row)? With Fuel no, so
     * Maps takes its regular row, with fuel stations; otherwise Maps' answer.
     */
    public static boolean shortcutHybrid(boolean maps) {
        try {
            return shortcut() != SHORTCUT_FUEL && maps;
        } catch (Throwable t) {
            return maps;
        }
    }

    /** The end of Maps' battery-on-arrival constructor: its percentage text, in Hybrid never below the kept level. */
    public static CharSequence arrivalText(Object icon, CharSequence text) {
        try {
            if (text == null || mode() != HYBRID) return text;
            String s = text.toString();
            Matcher m = PERCENT.matcher(s);
            if (!m.find()) return text;
            int maps = Integer.parseInt(m.group(2)) * (m.group(1).isEmpty() ? 1 : -1);
            int now = EnergyFeed.percent();
            int kept = levelKept();
            int estimate = estimate(maps, now, kept);
            int fuel = showFuel() ? fuelOnArrival(maps, now, kept) : -1;
            if (estimate == maps && fuel < 0) return text;
            String note = "Maps " + maps + "% -> " + estimate + "% (battery now " + now + "%, kept " + kept + "%"
                    + (carSaveLevel() ? ", the car's Save level)" : ")") + (fuel < 0 ? "" : ", fuel " + fuel + "%");
            if (!note.equals(lastLog)) {
                lastLog = note;
                Log.i(TAG, note);
            }
            // Fuel first, then the battery: Maps draws its battery icon right after the text (owner's photo, 2026-12-20:
            // "35% · ⛽ 53% 🔋" read as a 53% battery). The fuel gets a plain pump in the text's colour ([FuelIcon]).
            if (fuel < 0) return s.substring(0, m.start()) + estimate + m.group(3) + s.substring(m.end());
            android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder(s.substring(0, m.start()));
            int at = b.length();
            b.append(FuelIcon.FALLBACK);
            b.setSpan(new FuelIcon(), at, b.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            b.append(" ").append(String.valueOf(fuel)).append(m.group(3)).append(" \u00B7 ")
                    .append(String.valueOf(estimate)).append(m.group(3)).append(s.substring(m.end()));
            return b;
        } catch (Throwable t) {
            return text;
        }
    }

    /**
     * The place card's sentences, "Arrive with 20%" and "Return with 9%" (owner's photo, 2026-12-20: on a hybrid the
     * engine keeps the battery, so 9% never happens): in Hybrid the same as [arrivalText], never below the kept level,
     * with the fuel after it ("Arrive with 25% · ⛽ 52%"). Plain text: these are Strings.
     */
    public static String arrivalSentence(String text) {
        try {
            if (text == null || mode() != HYBRID) return text;
            Matcher m = PERCENT.matcher(text);
            if (!m.find()) return text;
            int maps = Integer.parseInt(m.group(2)) * (m.group(1).isEmpty() ? 1 : -1);
            int now = EnergyFeed.percent();
            int kept = levelKept();
            int estimate = estimate(maps, now, kept);
            int fuel = showFuel() ? fuelOnArrival(maps, now, kept) : -1;
            if (estimate == maps && fuel < 0) return text;
            return text.substring(0, m.start()) + estimate + m.group(3)
                    + (fuel < 0 ? "" : " \u00B7 " + FuelIcon.FALLBACK + " " + fuel + "%") + text.substring(m.end());
        } catch (Throwable t) {
            return text;
        }
    }

    /**
     * The low-battery alert's text, from Google's server ("Arriving with 6% battery", owner's photo 2026-12-21, with
     * "Add charging stop"): in Hybrid the same as the other figures, never below the kept level, with the fuel first
     * ("Arriving with ⛽ 49% · 20% battery"). Only a text with a percentage changes; the alert's other texts pass as they are.
     */
    public static CharSequence alertText(CharSequence text) {
        try {
            if (text == null || mode() != HYBRID || text.toString().indexOf('%') < 0) return text;
            return arrivalText(null, text);
        } catch (Throwable t) {
            return text;
        }
    }

    /**
     * [maps]: Maps' battery on arrival as for an electric car; [now]: the battery now (-1 unknown); [hold]: the level the
     * car keeps in hybrid mode. Maps' figure until it reaches that level, then that level; already below it, about where
     * it is now.
     */
    static int estimate(int maps, int now, int hold) {
        int floor = now >= 0 ? Math.min(now, hold) : hold;
        return Math.min(100, Math.max(maps, floor));
    }

    /** Google's "add charging stops" flag at each of its returns: off in Hybrid with "Don't add", else Google's. */
    public static boolean daisyChain(boolean google) {
        try {
            boolean result = google && !dontAddStops();
            int value = (google ? 1 : 0) | (result ? 2 : 0);
            if (googleStops != value) {
                googleStops = value;
                Log.i(TAG, "Google's automatic charging stops " + (google ? "on" : "off")
                        + (result == google ? "" : ", turned off (Don't add)"));
            }
            return result;
        } catch (Throwable t) {
            return google;
        }
    }

    private static boolean dontAddStops() {
        if (!EnergyFeed.isOn() || mode() != HYBRID) return false;
        Boolean adds = stopsAtStart;
        if (adds == null) {
            if (prefs() == null) return false;
            adds = mapsAddsStops();
            stopsAtStart = adds;
        }
        return !adds;
    }

    // ---- Settings ----

    public static String summary(Context context) {
        int s = shortcut();
        return modeSummary() + (s == SHORTCUT_FUEL ? " · fuel shortcut" : s == SHORTCUT_CHARGING ? " · charging shortcut" : "");
    }

    private static String modeSummary() {
        switch (mode()) {
            case OFF:
                return "Off";
            case EV:
                return "EV: Maps' own planner";
            default:
                return "Hybrid: never below " + (carSaveLevel() ? levelKept() + "% (car's Save)" : hold() + "%")
                        + (mapsAddsStops() ? "" : ", no charging stops");
        }
    }

    private static String modeText(int mode) {
        switch (mode) {
            case OFF:
                return "Stock Maps: no electric car, no battery shown";
            case EV:
                return "Maps' electric-car planner with the car's battery. On a hybrid it can go below 0%";
            default:
                return "Maps' planner, but the battery on arrival stops at the level the car keeps";
        }
    }

    private static String shortcutText(int shortcut) {
        switch (shortcut) {
            case SHORTCUT_FUEL:
                return "The search card's shortcut finds fuel stations";
            case SHORTCUT_CHARGING:
                return "The search card's shortcut finds charging stations";
            default:
                return "Maps' choice: charging stations while Battery is on, fuel stations when it is off";
        }
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            SharedPreferences p = prefs();
            // Read once as Maps starts (EnergyFeed decides then): Maps asks to restart (owner, 2026-12-20).
            rows.add(SettingsPage.Row.segmented("Mode", modeText(mode()), MODE_LABELS, mode(), i -> {
                if (p == null || i == mode()) return;
                p.edit().putInt(KEY_MODE, i).commit();
                RestartPrompt.ask(host, TITLE, "Maps uses " + MODE_LABELS[i] + " after it restarts.");
            }));
            if (mode() == HYBRID) {
                String[] labels = new String[HOLDS.length];
                int chosen = 0;
                for (int i = 0; i < HOLDS.length; i++) {
                    labels[i] = HOLDS[i] + "%";
                    if (HOLDS[i] == hold()) chosen = i;
                }
                rows.add(SettingsPage.Row.segmented("Battery the car keeps in Auto",
                        carSaveLevel() ? "The car is in Save now: its own " + levelKept() + "% is used instead"
                                : "In the car's Auto energy mode the engine keeps the battery at about this level. "
                                + "In Save mode the level set in the car is used", labels, chosen,
                        i -> { if (p != null) p.edit().putInt(KEY_HOLD, HOLDS[i]).apply(); }));
                rows.add(SettingsPage.Row.segmented("Charging stops",
                        mapsAddsStops() ? "Maps adds charging stops on long routes, as for an electric car"
                                : "Maps doesn't add charging stops: the engine takes over. Chargers can still be searched",
                        STOP_LABELS, mapsAddsStops() ? 1 : 0, i -> {
                            if (p == null || (i == 1) == mapsAddsStops()) return;
                            p.edit().putBoolean(KEY_STOPS, i == 1).commit();
                            RestartPrompt.ask(host, "Charging stops", "Maps reads this when it starts.");
                        }));
                rows.add(SettingsPage.Row.segmented("Fuel on arrival",
                        showFuel() ? "Before the battery on arrival, the fuel left, as \"\u26FD 62% \u00B7 25%\": the engine makes "
                                + "what the trip needs below the kept level, at the car's own electric and fuel ranges"
                                : "Only the battery on arrival", FUEL_LABELS, showFuel() ? 1 : 0,
                        i -> { if (p != null) p.edit().putBoolean(KEY_FUEL, i == 1).apply(); }));
            }
            int shortcut = shortcut();
            rows.add(SettingsPage.Row.segmented("Station shortcut", shortcutText(shortcut), SHORTCUT_LABELS, shortcut, i -> {
                if (p == null || i == shortcut()) return;
                p.edit().putInt(KEY_SHORTCUT, i).commit();
                RestartPrompt.ask(host, "Station shortcut", "Maps keeps its search card's shortcuts until it restarts.");
            }));
            rows.add(SettingsPage.Row.note("Uses the battery and its size from BYD Destroyer Services (set the size "
                    + "there: Dynamic, Premium or your own). Everything shown is Maps' own. The mode, the charging stops "
                    + "and the station shortcut apply after Maps restarts: it asks when you change them."));
            return rows;
        });
    }
}
