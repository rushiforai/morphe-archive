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
 * <li>battery and fuel on arrival: Maps' figure assumes the battery is the car's only power. Here it only says how much energy the trip
 * takes; what that leaves of the battery and the fuel is worked out by BYD Destroyer Services, from what it learned of this car
 * ({@link EnergyFeed#arrival}; owner, 2026-12-27: nothing about the hybrid is worked out or set in Maps). Maps shows every
 * battery-on-arrival percentage (guidance card, stops, search) through one constructor; the patch passes its text through
 * {@link #arrivalText};</li>
 * <li>charging stops: Maps adds them by itself on a route longer than the battery. With "By fuel" (the default; was "Don't add") Google's
 * flag for that is off ({@link #daisyChain}), so Maps plans without them; a charger can still be added by search.</li>
 * </ul>
 * The text reads "🔋 25% · ⛽ 62%"; the fuel can be hidden in BYD Settings → EV/Hybrid → Fuel on arrival.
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
    private static final String KEY_MODE = "mode", KEY_MODE_V2 = "mode_v2", KEY_OLD_ON = "on", KEY_STOPS = "maps_adds_stops",
            KEY_SHORTCUT = "station_shortcut", KEY_FUEL = "fuel_on_arrival", KEY_RETURN = "return_with", KEY_WAS_EV = "was_ev";
    static final int OFF = 0, GOOGLE = 1, SERVICES = 2;
    private static final String[] MODE_LABELS = {"Off", "Google Maps original", "BYD Destroyer Services"};
    /** The setting for a hybrid (was "Charging stops", which said half of what it does). */
    private static final String WARNINGS = "Low range warnings";
    private static final String[] STOP_LABELS = {"By fuel", "Like an EV"};
    static final int SHORTCUT_AUTO = 0, SHORTCUT_FUEL = 1, SHORTCUT_CHARGING = 2;
    private static final String[] SHORTCUT_LABELS = {"Automatic", "Fuel", "Charging"};
    private static volatile int lastShortcut = -1;
    private static final String[] FUEL_LABELS = {"Hide", "Show"};
    /** Maps' figure when it has none ("no battery information"). */
    private static final int NO_FIGURE = Integer.MIN_VALUE;
    /** Arriving with this much fuel (%) or less is worth a warning: about 2 litres, less than the estimate can be off on a long trip. */
    private static final int LOW_FUEL = 5;
    /** A percentage in Maps' text: "66%", "-12 %", "−12%", and on a far trip "-1,125%" (with the language's own separator). */
    private static final Pattern PERCENT = Pattern.compile("([-−]?)(\\d{1,3}(?:[.,'\u2019\\u00A0\\u202F]\\d{3})+|\\d+)(\\s*%)");

    private static volatile String lastLog;
    /** Whether Maps adds charging stops, as this process read it first (null before). */
    private static volatile Boolean stopsAtStart;
    private static volatile int googleStops = -1;
    private static volatile boolean alertLogged;
    /** Maps' own reader of a route's battery on arrival (kept for the patched alert check, which asks it). */
    private static volatile Object figures;
    /** What the route being driven leaves, {battery, fuel}, when that is too little fuel; null otherwise. */
    private static volatile int[] shortOfFuel;
    /** Whether the alert Maps made last is the fuel warning. */
    private static volatile boolean fuelAlert;

    private HybridBattery() {
    }

    /** Turned on by the patch: its settings are in BYD Settings. */
    public static boolean patched() {
        return false;
    }

    private static SharedPreferences prefs() {
        Context c = BydCar.context();
        if (c == null) c = EnergyFeed.startContext();   // while Maps starts
        return c == null ? null : c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Whether Services said "full EV" the last time (no when never told). */
    static boolean wasEv() {
        SharedPreferences p = prefs();
        return p != null && p.getBoolean(KEY_WAS_EV, false);
    }

    /** Keeps it for Maps' next start. */
    static void rememberEv(boolean ev) {
        SharedPreferences p = prefs();
        if (p != null && (!p.contains(KEY_WAS_EV) || p.getBoolean(KEY_WAS_EV, false) != ev)) p.edit().putBoolean(KEY_WAS_EV, ev).apply();
    }

    static int mode() {
        return mode(prefs());
    }

    /** The choice, read through [context] (Maps' Application at its start, before BydCar.context() works). */
    static int mode(Context context) {
        return mode(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE));
    }

    private static int mode(SharedPreferences p) {
        // Off until the person chooses: no battery or range calculations in Maps.
        if (p == null) return OFF;
        if (p.contains(KEY_MODE_V2)) {
            int m = p.getInt(KEY_MODE_V2, OFF);
            return m >= OFF && m <= SERVICES ? m : OFF;
        }
        // Migrate earlier installs: old EV (1) and Hybrid (2) both read from BYD Destroyer Services.
        if (p.contains(KEY_MODE)) {
            int old = p.getInt(KEY_MODE, OFF);
            return old == 1 || old == 2 ? SERVICES : OFF;
        }
        if (p.contains(KEY_OLD_ON)) return SERVICES;
        return OFF;
    }

    /** True when using BYD Destroyer Services and Services reports a hybrid (has a fuel tank). */
    private static boolean useHybrid() {
        return mode() == SERVICES && EnergyFeed.isHybrid();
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

    /** Whether the place card has its "Return with" row (owner, 2026-12-27: to be turned off; default: yes, as Maps has it). */
    static boolean showReturn() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_RETURN, true);
    }

    /** {battery, fuel} on arrival (%) for Maps' figure [maps], as Services says; the fuel -1 when hidden or not known. Null: Services said nothing. */
    private static int[] arrival(int maps) {
        int[] left = EnergyFeed.arrival(maps);
        return left == null ? null : new int[]{Math.min(100, left[0]), showFuel() ? left[1] : -1};
    }

    /** Maps' figure in its text: "-12%" is -12, "-1,125%" is -1125. */
    private static int number(Matcher m) {
        int n = Integer.parseInt(m.group(2).replaceAll("\\D", ""));
        return m.group(1).isEmpty() ? n : -n;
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

    /** The end of Maps' battery-on-arrival constructor: its percentage text, in Hybrid with Services' figures. */
    public static CharSequence arrivalText(Object icon, CharSequence text) {
        return arrivalText(text, true);
    }

    /** [route]: a figure of Maps' own for a route, which Services compares with what the car really uses (not the alert's, from Google's server). */
    private static CharSequence arrivalText(CharSequence text, boolean route) {
        try {
            if (text == null || !useHybrid()) return text;
            String s = text.toString();
            Matcher m = PERCENT.matcher(s);
            if (!m.find()) return text;
            int maps = number(m);
            if (route) EnergyFeed.seen(maps);
            int[] left = arrival(maps);
            if (left == null) return text;
            int estimate = left[0], fuel = left[1];
            if (estimate == maps && fuel < 0) return text;
            String note = "Maps " + maps + "% -> " + estimate + "% (battery now " + EnergyFeed.percent() + "%)"
                    + (fuel < 0 ? "" : ", fuel " + fuel + "%");
            if (!note.equals(lastLog)) {
                lastLog = note;
                Log.i(TAG, note);
            }
            // The battery first, then the fuel (owner, 2026-12-27), each with its icon before its number. Maps' own battery icon
            // comes right after the text, where it would now stand beside the fuel: it is left out then ({@link #arrivalIcon}).
            if (fuel < 0) return s.substring(0, m.start()) + estimate + m.group(3) + s.substring(m.end());
            android.text.SpannableStringBuilder b = new android.text.SpannableStringBuilder(s.substring(0, m.start()));
            icon(b, BatteryGlyph.FALLBACK, new BatteryGlyph(estimate));
            b.append(" ").append(String.valueOf(estimate)).append(m.group(3)).append(s.substring(m.end())).append(" \u00B7 ");
            icon(b, FuelIcon.FALLBACK, new FuelIcon());
            b.append(" ").append(String.valueOf(fuel)).append(m.group(3));
            return b;
        } catch (Throwable t) {
            return text;
        }
    }

    private static void icon(android.text.SpannableStringBuilder b, String character, Object drawn) {
        int at = b.length();
        b.append(character);
        b.setSpan(drawn, at, b.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    /** After {@link #arrivalText}: Maps' battery icon, or none where the text has one beside its battery percentage. */
    public static Object arrivalIcon(Object icon, CharSequence text) {
        try {
            if (text instanceof android.text.Spanned
                    && ((android.text.Spanned) text).getSpans(0, text.length(), BatteryGlyph.class).length > 0) return null;
        } catch (Throwable ignored) {
        }
        return icon;
    }

    /**
     * The place card's sentences, "Arrive with 20%" and "Return with 9%" (owner's photo, 2026-12-20: on a hybrid the
     * engine keeps the battery, so 9% never happens): in Hybrid the same figures as [arrivalText],
     * with the fuel after it ("Arrive with 25% · ⛽ 52%"). Plain text: these are Strings; {@link ArrivalRows} draws the
     * icons, with the battery's beside its percentage instead of before the words. With "Return with" turned off, that sentence is
     * marked, and {@link ArrivalRows} takes its row away.
     */
    public static String arrivalSentence(String text) {
        try {
            if (text == null || mode() != SERVICES) return text;
            if (!showReturn() && ArrivalRows.on() && ArrivalRows.isReturn(text)) {
                ArrivalRows.written();
                return ArrivalRows.HIDDEN + text;
            }
            if (!EnergyFeed.isHybrid()) return text;
            Matcher m = PERCENT.matcher(text);
            if (!m.find()) return text;
            int maps = number(m);
            int[] left = arrival(maps);
            if (left == null) return text;
            int estimate = left[0], fuel = left[1];
            if (estimate == maps && fuel < 0) return text;
            boolean drawn = fuel >= 0 && ArrivalRows.on();
            if (drawn) ArrivalRows.written();
            return text.substring(0, m.start()) + (drawn ? BatteryGlyph.FALLBACK + " " : "") + estimate + m.group(3)
                    + (fuel < 0 ? "" : " \u00B7 " + FuelIcon.FALLBACK + " " + fuel + "%") + text.substring(m.end());
        } catch (Throwable t) {
            return text;
        }
    }

    /**
     * The low-battery alert's text, from Google's server ("Arriving with 6% battery", owner's photo 2026-12-21, with
     * "Add charging stop"): in Hybrid the same as the other figures, with the fuel after it
     * ("Arriving with 20% battery · ⛽ 49%"). Only a text with a percentage changes; the alert's other texts pass as they are.
     */
    public static CharSequence alertText(CharSequence text) {
        try {
            if (text == null || !useHybrid() || text.toString().indexOf('%') < 0) return text;
            // A sentence, without an icon: the battery, the words after it, then the fuel.
            CharSequence changed = arrivalText(text, false);
            if (!(changed instanceof android.text.SpannableStringBuilder)) return changed;
            android.text.SpannableStringBuilder b = (android.text.SpannableStringBuilder) changed;
            BatteryGlyph[] glyph = b.getSpans(0, b.length(), BatteryGlyph.class);
            if (glyph.length == 1) {
                int at = b.getSpanStart(glyph[0]), end = b.getSpanEnd(glyph[0]) + 1;
                b.removeSpan(glyph[0]);
                b.delete(at, end);
            }
            return b;
        } catch (Throwable t) {
            return text;
        }
    }

    /**
     * Maps shows no figure below -99%, which a hybrid reaches in about 100 km: [maps], whether it leaves this one out. Never on a hybrid, whose
     * figure is worked out from it.
     */
    public static boolean figureHidden(boolean maps) {
        try {
            return maps && !useHybrid();
        } catch (Throwable t) {
            return maps;
        }
    }

    /**
     * Whether a figure of Maps' ([maps] %) says nothing about needing to charge: always on a hybrid with "By fuel". Maps then leaves out "Charging
     * required" and "Out of battery range"; the figures themselves say when the fuel doesn't last.
     */
    public static boolean noCharging(int maps) {
        try {
            return maps != NO_FIGURE && useHybrid() && dontAddStops();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether the map leaves out "End of battery range": on a hybrid with "By fuel" the drive goes on there. */
    public static boolean hideRangeEnd() {
        try {
            return dontAddStops();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void keepFigures(Object reader) {
        figures = reader;
    }

    public static Object figures() {
        return figures;
    }

    /** Before each battery alert: Maps' figure [maps] for the end of the route being driven. */
    public static void routeFigure(int maps) {
        try {
            int[] left = maps == NO_FIGURE || !useHybrid() ? null : EnergyFeed.arrival(maps);
            boolean isShort = left != null && left[1] >= 0 && left[1] <= LOW_FUEL;
            if (isShort != (shortOfFuel != null)) Log.i(TAG, isShort ? "Not enough fuel for this route (Maps " + maps + "% -> fuel " + left[1] + "%)" : "Enough fuel for this route");
            shortOfFuel = isShort ? left : null;
        } catch (Throwable t) {
            shortOfFuel = null;
        }
    }

    /** {@link #silenceBatteryAlert} for the alert of a route: on a hybrid it comes only when the fuel is too little, and is then about the fuel. */
    public static boolean silenceRouteAlert(boolean maps) {
        return shortOfFuel != null ? maps : silenceBatteryAlert(maps);
    }

    private static boolean warnsOfFuel() {
        try {
            return shortOfFuel != null && dontAddStops();
        } catch (Throwable t) {
            return false;
        }
    }

    /** A new alert of Maps', of Google's [kind]: 5 out of range, 6 low battery on arrival, others are about something else. Said before its texts are asked for. */
    public static void newAlert(int kind) {
        fuelAlert = (kind == 5 || kind == 6) && warnsOfFuel();
    }

    /** The battery alert's button: "Gas stations" (Maps' own words) instead of "Add charging stop" ([maps]) when it is about the fuel. */
    public static int alertButton(int maps) {
        try {
            if (!warnsOfFuel()) return maps;
            Context c = BydCar.context();
            int id = c == null ? 0 : c.getResources().getIdentifier("CAR_SEARCH_CATEGORY_GAS_TITLE", "string", "com.google.android.apps.maps");
            if (id == 0 && c != null) id = c.getResources().getIdentifier("CAR_SEARCH_CATEGORY_GAS_TITLE", "string", c.getPackageName());
            return id == 0 ? maps : id;
        } catch (Throwable t) {
            return maps;
        }
    }

    /** What that button searches, or null: Maps' charging stations. */
    public static String fuelSearch() {
        return fuelAlert ? "Gas stations" : null;
    }

    private static String fuelTitle() {
        int[] left = shortOfFuel;
        return left == null || left[1] <= 0 ? "Not enough fuel to get there" : "Low fuel on arrival: about " + left[1] + "%";
    }

    /** What the guidance voice reads for an alert. */
    public static String alertSpoken(String maps) {
        return fuelAlert ? fuelTitle() + ". Consider a stop for fuel." : maps;
    }

    /** The alert's title, when it is about the fuel. */
    public static CharSequence alertTitle(CharSequence maps) {
        return fuelAlert ? fuelTitle() : alertText(maps);
    }

    /** The line under it. */
    public static CharSequence alertLine(CharSequence maps) {
        return !fuelAlert ? alertText(maps) : maps == null ? null : "Consider a stop for fuel";
    }

    /** Google's "add charging stops" flag at each of its returns: off when Off or Hybrid with "By fuel", else Google's. */
    public static boolean daisyChain(boolean google) {
        try {
            if (mode() == OFF) return false;
            boolean result = google && !dontAddStops();
            int value = (google ? 1 : 0) | (result ? 2 : 0);
            if (googleStops != value) {
                googleStops = value;
                Log.i(TAG, "Google's automatic charging stops " + (google ? "on" : "off")
                        + (result == google ? "" : ", turned off (by fuel)"));
            }
            return result;
        } catch (Throwable t) {
            return google;
        }
    }

    /**
     * Whether Maps keeps its battery alert to itself ("won't reach", "Arriving with 6% battery": read aloud by the guidance voice, with "Add
     * charging stop"): [maps], its own answer, or always on a hybrid with "By fuel" (owner, 2026-12-28): the engine takes over.
     */
    public static boolean silenceBatteryAlert(boolean maps) {
        try {
            boolean silent = dontAddStops();
            if (silent && !alertLogged) {
                alertLogged = true;
                Log.i(TAG, "Maps' battery alert kept silent (by fuel)");
            }
            return maps || silent;
        } catch (Throwable t) {
            return maps;
        }
    }

    /** A hybrid with "By fuel". Asked while Maps starts too, before Services answers (1.5.1-dev.1 to dev.4 said no then, for the whole run). */
    private static boolean dontAddStops() {
        if (!EnergyFeed.isOn() || EnergyFeed.isEvOrWas()) return false;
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
            case GOOGLE:
                return "Google Maps original";
            default:
                if (EnergyFeed.isEv()) return "BYD Destroyer Services (Full EV)";
                if (EnergyFeed.isHybrid()) return "BYD Destroyer Services (Hybrid, warnings " + (mapsAddsStops() ? "like an EV" : "by fuel") + ")";
                return "BYD Destroyer Services";
        }
    }

    private static String modeText(int mode) {
        switch (mode) {
            case OFF:
                return "No battery or range calculations in Maps";
            case GOOGLE:
                return "Uses Google Maps' built-in range calculator as it is";
            default:
                return "Uses what BYD Destroyer Services learned from your driving";
        }
    }

    private static String shortcutText(int shortcut) {
        switch (shortcut) {
            case SHORTCUT_FUEL:
                return "The search card's shortcut finds fuel stations";
            case SHORTCUT_CHARGING:
                return "The search card's shortcut finds charging stations";
            default:
                return "Maps' choice: charging stations when electric, fuel stations when off";
        }
    }

    public static void openPage(Activity host) {
        SettingsPage.open(host, null, TITLE, () -> {
            List<SettingsPage.Row> rows = new ArrayList<>();
            SharedPreferences p = prefs();
            // Read once as Maps starts (EnergyFeed decides then): Maps asks to restart (owner, 2026-12-20).
            rows.add(SettingsPage.Row.segmented("Mode", modeText(mode()), MODE_LABELS, mode(), i -> {
                if (p == null || i == mode()) return;
                p.edit().putInt(KEY_MODE_V2, i).commit();
                RestartPrompt.ask(host, TITLE, "Maps uses " + MODE_LABELS[i] + " after it restarts.");
            }));
            if (mode() == SERVICES) {
                // Which car it is, and only what does something for it (owner, 2026-12-28: the options were taken for the other car's).
                boolean ev = EnergyFeed.isEvOrWas();
                rows.add(SettingsPage.Row.header(ev ? "Your car: Full EV" : "Your car: Hybrid"));
                rows.add(SettingsPage.Row.info("From BYD Destroyer Services", EnergyFeed.source()));
                if (ev) {
                    rows.add(SettingsPage.Row.info(WARNINGS, "Google's own: battery warnings, and charging stops on long routes"));
                } else {
                    rows.add(SettingsPage.Row.segmented(WARNINGS,
                            mapsAddsStops() ? "Google's battery warnings, and charging stops on long routes"
                                    : "Warns only when your fuel won't last. No charging stops are added",
                            STOP_LABELS, mapsAddsStops() ? 1 : 0, i -> {
                                if (p == null || (i == 1) == mapsAddsStops()) return;
                                p.edit().putBoolean(KEY_STOPS, i == 1).commit();
                                RestartPrompt.ask(host, WARNINGS, "Maps reads this when it starts.");
                            }));
                    rows.add(SettingsPage.Row.segmented("Fuel on arrival",
                            showFuel() ? "Shows the fuel left after the battery, as \"25% \u00B7 \u26FD 62%\"" : "Only the battery on arrival",
                            FUEL_LABELS, showFuel() ? 1 : 0,
                            i -> { if (p != null) p.edit().putBoolean(KEY_FUEL, i == 1).apply(); }));
                }
            }
            rows.add(SettingsPage.Row.header("Places and search"));
            if (mode() == SERVICES) {
                rows.add(SettingsPage.Row.segmented("\u201CReturn with\u201D on a place",
                        showReturn() ? "What is left if you drive there and back, under \"Arrive with\"" : "Only \"Arrive with\"",
                        FUEL_LABELS, showReturn() ? 1 : 0,
                        i -> { if (p != null) p.edit().putBoolean(KEY_RETURN, i == 1).apply(); }));
            }
            int shortcut = shortcut();
            rows.add(SettingsPage.Row.segmented("Station shortcut", shortcutText(shortcut), SHORTCUT_LABELS, shortcut, i -> {
                if (p == null || i == shortcut()) return;
                p.edit().putInt(KEY_SHORTCUT, i).commit();
                RestartPrompt.ask(host, "Station shortcut", "Maps keeps its search card's shortcuts until it restarts.");
            }));
            rows.add(SettingsPage.Row.note(mode() == SERVICES ? "Full EV or Hybrid is chosen in BYD Destroyer Services, and Maps follows it."
                    : "Choose BYD Destroyer Services for the battery and fuel your own car will have left."));
            return rows;
        });
    }
}
