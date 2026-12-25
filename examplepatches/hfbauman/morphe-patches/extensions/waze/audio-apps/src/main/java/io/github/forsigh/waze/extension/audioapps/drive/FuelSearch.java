package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;

import java.lang.ref.WeakReference;
import java.util.List;

/**
 * Fuel on demand. During a drive, Waze's gas station search (search screen, ETA drawer, side menu)
 * first asks how far the car can still go and what matters most (cheapest, fastest or a mix), then
 * proposes the best station within that range minus a safety margin, as far along the route as
 * safely possible, and adds it as a stop of the trip. Waze's own results stay behind the dialog.
 * Outside a drive, or where no open price data exists, Waze's search works as usual.
 */
public final class FuelSearch {
    private static final String GAS = "gas_station";
    private static final String SEARCH_SCREEN = "SearchV2Activity";
    private static final int TRIES = 12;
    private static final long TRY_MS = 400;
    static final int CHEAPEST = 1, FASTEST = 2, BALANCED = 3;

    /** Generation of the active retry loop, so a new tap replaces any pending retry. */
    private static int gen;
    /**
     * The search screen already asked once. Waze builds the gas category again on every reload of
     * its results (map moved, list refreshed), so asking only once per screen keeps the dialog from
     * coming back after the driver chose Waze's results; a new search screen asks again.
     */
    private static WeakReference<Activity> askedIn;
    /** The screen showing one of our dialogs; a closed screen frees it by itself. */
    private static WeakReference<Activity> busyIn;
    private static volatile List<Fuel.Station> mapStations = new java.util.ArrayList<>();
    private static final List<Fuel.Station> pickedStations = new java.util.ArrayList<>();
    private static volatile View pickerBar;
    private static volatile boolean picking;
    private static volatile boolean tapRegistered;
    private static volatile boolean longTripPrompted;
    private static double[] lastPromptEnd;

    private FuelSearch() {
    }

    /** True when a trip exceeds 100 km and has not been prompted yet. Pure. */
    static boolean shouldPromptForTrip(double routeLengthM, boolean alreadyPrompted) {
        return routeLengthM > 100_000.0 && !alreadyPrompted;
    }

    static void clearMapPins() {
        picking = false;
        pickedStations.clear();
        mapStations = new java.util.ArrayList<>();
        RadarApi.mapLabels("fuel", null);
        dismissPickerBar();
    }

    static void onRoute(final RouteTracker.Route r) {
        if (r == null) {
            clearMapPins();
            longTripPrompted = false;
            lastPromptEnd = null;
            return;
        }
        int n = r.size() - 1;
        double[] end = {r.lat[n], r.lon[n]};
        boolean sameDest = lastPromptEnd != null && Stops.dist(lastPromptEnd[0], lastPromptEnd[1], end[0], end[1]) < 1000;
        if (!sameDest) {
            longTripPrompted = false;
            lastPromptEnd = end;
        }
        if (!DriveConfig.on(DriveConfig.FUEL_ON) || !Stops.navigating()) return;
        if (Stops.chaining()) return; // a leg of a trip already planned with its stops
        if (!shouldPromptForTrip(r.length(), longTripPrompted)) return;
        longTripPrompted = true;
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (busy() || Drive.route == null || !Stops.navigating()) return;
                Activity a = Drive.screen();
                if (a != null && !a.isFinishing() && !a.isDestroyed()) ask(a);
            }
        });
    }

    private static void ensureTapRegistered() {
        if (tapRegistered) return;
        tapRegistered = true;
        RadarApi.onMapLabelTap(new RadarApi.LabelTap() {
            @Override
            public void onTap(String key) {
                if (key == null || !key.startsWith("fuel|")) return;
                int idx;
                try {
                    idx = Integer.parseInt(key.substring(5));
                } catch (Throwable t) {
                    return;
                }
                List<Fuel.Station> list = mapStations;
                if (idx < 0 || idx >= list.size()) return;
                Fuel.Station st = list.get(idx);
                if (picking) {
                    pickedStations.add(st);
                    Hud.set("fuelstop", T.f("Stop added: %1$s (%2$d queued)", st.name.isEmpty() ? Fuel.price(st.price, st.cc) : st.name, pickedStations.size()), Hud.GREEN, 45, 5000);
                    showMapPins(Fuel.removeLegStations(list, st));
                    updatePickerBar();
                    focusNextLeg();
                } else {
                    String label = st.name.isEmpty() ? Fuel.price(st.price, st.cc) : st.name + " (" + Fuel.price(st.price, st.cc) + ")";
                    Stops.addStop(new Stops.Stop(label, st.lat, st.lon), false);
                    showMapPins(Fuel.removeLegStations(list, st));
                }
            }
        });
    }

    private static void showMapPins(List<Fuel.Station> stations) {
        ensureTapRegistered();
        List<Fuel.Station> list = stations == null ? new java.util.ArrayList<Fuel.Station>() : new java.util.ArrayList<>(stations);
        mapStations = list;
        if (list.isEmpty()) {
            RadarApi.mapLabels("fuel", null);
            return;
        }
        List<Object[]> labels = new java.util.ArrayList<>(list.size());
        for (int i = 0; i < list.size(); i++) {
            Fuel.Station st = list.get(i);
            labels.add(new Object[] {
                    (int) Math.round(st.lat * 1e6),
                    (int) Math.round(st.lon * 1e6),
                    Fuel.pinColor(st.role),
                    Fuel.formatPinText(st),
                    "fuel|" + i
            });
        }
        RadarApi.mapLabels("fuel", labels);
    }

    /** Hook: {@code com.waze.ba.c.d.<init>(String categoryGroupId)}, any thread. Never throws. */
    public static void onCategory(String group) {
        try {
            if (!GAS.equals(group) || !DriveConfig.on(DriveConfig.FUEL_ON)) return;
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    if (busy()) return;
                    final int myGen = ++gen;
                    tryAsk(TRIES, myGen);
                }
            });
        } catch (Throwable t) {
            Drive.log("fuel search: hook failed " + t);
        }
    }

    /** Waits for the search screen to come to the front (it may still be opening). Main thread. */
    private static void tryAsk(final int left, final int myGen) {
        // Waze's own drive state: the route outlives an arrival until the car drives off it
        if (myGen != gen || busy() || Drive.route == null || !Stops.navigating()) return;
        Activity a = Drive.screen();
        if (a == null || !a.getClass().getName().endsWith(SEARCH_SCREEN) || a.isFinishing() || a.isDestroyed()) {
            if (left > 0) {
                Drive.MAIN.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        tryAsk(left - 1, myGen);
                    }
                }, TRY_MS);
            }
            return;
        }
        Activity asked = askedIn == null ? null : askedIn.get();
        if (asked == a) return;
        askedIn = new WeakReference<>(a);
        ask(a);
    }

    private static boolean busy() {
        Activity b = busyIn == null ? null : busyIn.get();
        return b != null && !b.isFinishing() && !b.isDestroyed();
    }

    private static void done(Activity a) {
        Activity cur = busyIn == null ? null : busyIn.get();
        if (cur == null || cur == a) busyIn = null;
    }

    /** Clamps low-fuel entries (1..9 km) to 10 km; falls back to saved range only when empty/out-of-range. Pure. */
    static int sanitizeRangeKm(int km, int savedKm) {
        if (km <= 0 || km > 3000) return savedKm;
        return Math.max(10, km);
    }

    private static int savedRangeKm() {
        int left = DriveConfig.num(DriveConfig.RANGE_LEFT);
        return left > 0 ? left : DriveConfig.num(DriveConfig.RANGE_KM);
    }

    private static int savedMode() {
        int m = DriveConfig.num(DriveConfig.FUEL_PICK);
        return m >= CHEAPEST && m <= BALANCED ? m : BALANCED;
    }

    private static void ask(final Activity a) {
        try {
            busyIn = new WeakReference<>(a);
            boolean imperial = RadarApi.imperial();
            int range = savedRangeKm();
            final EditText input = new EditText(a);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            input.setText(String.valueOf(imperial ? Math.round(range / 1.609344) : range));
            input.setSelectAllOnFocus(true);

            LinearLayout box = new LinearLayout(a);
            box.setOrientation(LinearLayout.VERTICAL);
            box.addView(DriveUi.wrapInput(a, input));

            TextView what = new TextView(a);
            what.setText(T.t("What matters most?"));
            what.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            what.setTypeface(Typeface.DEFAULT_BOLD);
            what.setTextColor(DriveUi.textPrimary(a));
            int hPad = DriveUi.dp(a, 24);
            what.setPadding(hPad, DriveUi.dp(a, 14), hPad, DriveUi.dp(a, 2));
            box.addView(what);

            final RadioGroup modes = new RadioGroup(a);
            modes.setPadding(hPad - DriveUi.dp(a, 4), 0, hPad, 0);
            String[] labels = {T.t("Cheapest"), T.t("Fastest"), T.t("Balanced")};
            int saved = savedMode();
            for (int i = 0; i < labels.length; i++) {
                RadioButton b = new RadioButton(a);
                b.setId(View.generateViewId());
                b.setTag(i + 1);
                b.setText(labels[i]);
                b.setTextColor(DriveUi.textPrimary(a));
                b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                modes.addView(b);
                if (i + 1 == saved) modes.check(b.getId());
            }
            box.addView(modes);

            AlertDialog dlg = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                    .setTitle(T.t("Fuel within reach"))
                    .setMessage(T.f("How far can the car still go before the tank is empty (%1$s)?", imperial ? "mi" : "km"))
                    .setView(box)
                    .setPositiveButton(T.t("Find the best station"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            int v = (int) Fuel.parseNumber(input.getText().toString());
                            if (RadarApi.imperial()) v = (int) Math.round(v * 1.609344);
                            v = sanitizeRangeKm(v, savedRangeKm());
                            DriveConfig.set(DriveConfig.RANGE_LEFT, v);
                            View checked = modes.findViewById(modes.getCheckedRadioButtonId());
                            int mode = checked != null && checked.getTag() instanceof Integer ? (Integer) checked.getTag() : BALANCED;
                            DriveConfig.set(DriveConfig.FUEL_PICK, mode);
                            search(a, v, mode);
                        }
                    })
                    .setNegativeButton(a.getClass().getName().endsWith(SEARCH_SCREEN) ? T.t("Waze search") : T.t("Direct trip (no stops)"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            if (!a.getClass().getName().endsWith(SEARCH_SCREEN)) {
                                LongTrip.skipThisTrip();
                                clearMapPins();
                            }
                            done(a);
                        }
                    })
                    .setOnCancelListener(new DialogInterface.OnCancelListener() {
                        @Override
                        public void onCancel(DialogInterface d) {
                            done(a);
                        }
                    })
                    .create();
            dlg.show();
            DriveUi.styleDialog(a, dlg);
        } catch (Throwable t) {
            done(a);
            Drive.log("fuel search: dialog failed " + t);
        }
    }

    private static void search(final Activity a, final int rangeKm, final int mode) {
        final RouteTracker.Route r = Drive.route;
        if (r == null) {
            done(a);
            return;
        }
        RouteTracker.Fit at = Drive.onRoute;
        if (at == null && Drive.fix != null) {
            // Parked on a rest area or slightly off the route: project with a wider tolerance
            at = RouteTracker.locateReadOnly(r, Drive.fix.getLatitude(), Drive.fix.getLongitude(), Double.NaN, 15_000);
        }
        final double along = at == null ? 0 : at.along;
        final double[] w = Fuel.window(along, r.length(), rangeKm);
        final int type = DriveConfig.num(DriveConfig.FUEL_TYPE);
        final double litres = Math.max(5, DriveConfig.num(DriveConfig.FUEL_TANK));
        final double l100 = Math.max(1, DriveConfig.num(DriveConfig.FUEL_L100) / 10.0);
        final AlertDialog wait;
        try {
            wait = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                    .setMessage(T.t("Searching for stations…"))
                    .setCancelable(true)
                    .create();
            wait.show();
            DriveUi.styleDialog(a, wait);
        } catch (Throwable t) {
            done(a);
            return;
        }
        Drive.log("fuel search: range " + rangeKm + " km, mode " + mode + ", window "
                + Math.round(w[0] / 1000) + "-" + Math.round(w[1] / 1000) + " km" + (w[2] > 0 ? " (destination within reach)" : ""));
        Drive.fastIo(new Runnable() {
            @Override
            public void run() {
                List<Fuel.Station> found = null;
                try {
                    found = Fuel.candidatesForTrip(r, along, rangeKm, DriveConfig.num(DriveConfig.RANGE_KM), mode, type, litres, l100);
                } catch (Throwable t) {
                    Drive.log("fuel search: " + t);
                }
                final List<Fuel.Station> cands = found;
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        boolean cancelled = !wait.isShowing();
                        try {
                            wait.dismiss();
                        } catch (Throwable ignored) {
                        }
                        if (cancelled || a.isFinishing() || a.isDestroyed()) {
                            done(a);
                            return;
                        }
                        if (cands == null || cands.isEmpty()) {
                            clearMapPins();
                            Drive.log("fuel search: no station with a price in the window");
                            message(a, T.t("No station with a price found within reach: Waze's results stay on screen."));
                            return;
                        }
                        showMapPins(cands);
                        Fuel.Station best = Fuel.pickByMode(cands, mode);
                        Drive.log("fuel search: " + cands.size() + " station(s) on map, best '" + best.name + "' " + best.price + " at " + Math.round(best.along / 1000) + " km");
                        if (!a.getClass().getName().endsWith(SEARCH_SCREEN)) {
                            // Long-trip flow: let the driver browse the map, tap stations across legs, then Start trip
                            done(a);
                            startPickerMode(a);
                        } else {
                            showBest(a, best, cands, along, w, rangeKm);
                        }
                    }
                });
            }
        });
    }

    private static void message(final Activity a, String text) {
        try {
            AlertDialog dlg = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                    .setTitle(T.t("Fuel within reach"))
                    .setMessage(text)
                    .setPositiveButton(android.R.string.ok, null)
                    .setOnDismissListener(new DialogInterface.OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface d) {
                            done(a);
                        }
                    })
                    .create();
            dlg.show();
            DriveUi.styleDialog(a, dlg);
        } catch (Throwable t) {
            done(a);
        }
    }

    private static void showBest(final Activity a, final Fuel.Station best, final List<Fuel.Station> cands,
                                 final double along, double[] w, int rangeKm) {
        try {
            LinearLayout root = page(a);
            root.addView(card(a, best, along, null), cardParams(a));
            TextView note = new TextView(a);
            note.setText(w[2] > 0
                    ? T.f("The destination is within reach: stations in the next %1$s.", RadarApi.distance((int) Fuel.WINDOW_M))
                    : T.f("Safe reach: %1$s (a margin is kept for the detour).", RadarApi.distance((int) Fuel.reachM(rangeKm))));
            note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            note.setTextColor(DriveUi.textMuted(a));
            note.setPadding(0, DriveUi.dp(a, 10), 0, 0);
            root.addView(note);

            AlertDialog.Builder b = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                    .setTitle(T.t("Best station within reach"))
                    .setView((View) root.getParent())
                    .setPositiveButton(T.t("Add stop"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            add(a, best);
                        }
                    })
                    .setNegativeButton(a.getClass().getName().endsWith(SEARCH_SCREEN) ? T.t("Waze search") : T.t("Direct trip (no stops)"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            if (!a.getClass().getName().endsWith(SEARCH_SCREEN)) {
                                LongTrip.skipThisTrip();
                                clearMapPins();
                            }
                            done(a);
                        }
                    })
                    .setOnCancelListener(new DialogInterface.OnCancelListener() {
                        @Override
                        public void onCancel(DialogInterface d) {
                            done(a);
                        }
                    });
            if (cands.size() > 1) {
                b.setNeutralButton(T.t("Other stations"), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        showAll(a, cands, along);
                    }
                });
            }
            AlertDialog dlg = b.create();
            dlg.show();
            DriveUi.styleDialog(a, dlg);
        } catch (Throwable t) {
            done(a);
            Drive.log("fuel search: result dialog failed " + t);
        }
    }

    private static void showAll(final Activity a, List<Fuel.Station> cands, double along) {
        try {
            LinearLayout root = page(a);
            final AlertDialog[] holder = new AlertDialog[1];
            for (final Fuel.Station st : cands) {
                root.addView(card(a, st, along, new Runnable() {
                    @Override
                    public void run() {
                        if (holder[0] != null) holder[0].dismiss();
                        add(a, st);
                    }
                }), cardParams(a));
            }
            AlertDialog dlg = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                    .setTitle(T.t("Other stations"))
                    .setView((View) root.getParent())
                    .setNegativeButton(a.getClass().getName().endsWith(SEARCH_SCREEN) ? T.t("Waze search") : T.t("Direct trip (no stops)"), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            if (!a.getClass().getName().endsWith(SEARCH_SCREEN)) {
                                LongTrip.skipThisTrip();
                                clearMapPins();
                            }
                            done(a);
                        }
                    })
                    .setOnCancelListener(new DialogInterface.OnCancelListener() {
                        @Override
                        public void onCancel(DialogInterface d) {
                            done(a);
                        }
                    })
                    .create();
            holder[0] = dlg;
            dlg.show();
            DriveUi.styleDialog(a, dlg);
        } catch (Throwable t) {
            done(a);
            Drive.log("fuel search: list failed " + t);
        }
    }

    /** Adds the station as a stop of the trip and goes back to the map. */
    private static void add(Activity a, Fuel.Station st) {
        done(a);
        String label = (st.name.isEmpty() ? T.t("Fuel") : st.name) + " (" + Fuel.price(st.price, st.cc) + ")";
        Stops.addStop(new Stops.Stop(label, st.lat, st.lon), true);
        Hud.set("fuelstop", T.f("Fuel stop added: %1$s", label), Hud.GREEN, 45, 7000);
        Drive.log("fuel search: '" + label + "' added as a stop");
        List<Fuel.Station> next = Fuel.removeLegStations(mapStations, st);
        showMapPins(next);
        if (a.getClass().getName().endsWith(SEARCH_SCREEN) && !a.isFinishing()) a.finish();
    }

    private static void startPickerMode(final Activity a) {
        picking = true;
        pickedStations.clear();
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                showPickerBar(a);
                focusNextLeg();
            }
        });
    }

    private static void focusNextLeg() {
        List<Fuel.Station> list = mapStations;
        List<double[]> pts = new java.util.ArrayList<>();
        if (!list.isEmpty()) {
            int minLeg = Integer.MAX_VALUE;
            for (Fuel.Station s : list) {
                if (s.leg < minLeg) minLeg = s.leg;
            }
            for (Fuel.Station s : list) {
                if (s.leg == minLeg) pts.add(new double[] {s.lat, s.lon});
            }
        } else {
            RouteTracker.Route r = Drive.route;
            if (Drive.fix != null) pts.add(new double[] {Drive.fix.getLatitude(), Drive.fix.getLongitude()});
            else if (r != null && r.size() > 0) pts.add(new double[] {r.lat[0], r.lon[0]});
            for (Fuel.Station s : pickedStations) pts.add(new double[] {s.lat, s.lon});
            double[] end = Stops.destination();
            if (end != null) pts.add(end);
        }
        if (!pts.isEmpty()) RadarApi.fitMapArea(pts);
    }

    private static void dismissPickerBar() {
        final View bar = pickerBar;
        pickerBar = null;
        if (bar == null) return;
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (bar.getParent() instanceof ViewGroup) {
                    ((ViewGroup) bar.getParent()).removeView(bar);
                }
            }
        });
    }

    private static void updatePickerBar() {
        final View bar = pickerBar;
        if (bar == null) return;
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                TextView title = bar.findViewWithTag("fuel_picker_title");
                TextView sub = bar.findViewWithTag("fuel_picker_sub");
                if (title != null) {
                    title.setText(pickedStations.isEmpty()
                            ? T.t("Tap stations on the map")
                            : T.f("Queued stops (%1$d)", pickedStations.size()));
                }
                if (sub != null) {
                    List<Stops.Stop> stList = new java.util.ArrayList<>(pickedStations.size());
                    for (Fuel.Station st : pickedStations) {
                        String lbl = st.name.isEmpty() ? Fuel.price(st.price, st.cc) : st.name;
                        stList.add(new Stops.Stop(lbl, st.lat, st.lon));
                    }
                    double[] end = Stops.destination();
                    RouteTracker.Route r = Drive.route;
                    double carLa = Drive.fix != null ? Drive.fix.getLatitude() : (r != null && r.size() > 0 ? r.lat[0] : Double.NaN);
                    double carLo = Drive.fix != null ? Drive.fix.getLongitude() : (r != null && r.size() > 0 ? r.lon[0] : Double.NaN);
                    double endLa = end != null ? end[0] : Double.NaN;
                    double endLo = end != null ? end[1] : Double.NaN;
                    double avgKmh = r != null ? Weather.averageKmh(r) : 90.0;
                    sub.setText(Stops.formatTimeline(stList, carLa, carLo, endLa, endLo, avgKmh, 0, 15, 10));
                }
            }
        });
    }

    private static void showPickerBar(final Activity a) {
        dismissPickerBar();
        if (a == null || a.isFinishing() || a.isDestroyed() || a.getWindow() == null) return;
        View decor = a.getWindow().getDecorView();
        if (!(decor instanceof android.widget.FrameLayout)) return;
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(DriveUi.dp(a, 16));
        bg.setColor(DriveUi.cardSurface(a));
        bg.setStroke(DriveUi.dp(a, 1), DriveUi.isNight(a) ? 0x33FFFFFF : 0x22000000);
        bar.setBackground(bg);
        bar.setElevation(DriveUi.dp(a, 10));
        int p = DriveUi.dp(a, 14);
        bar.setPadding(p, p, p, p);

        TextView title = new TextView(a);
        title.setTag("fuel_picker_title");
        title.setText(T.t("Tap stations on the map"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(DriveUi.textPrimary(a));
        bar.addView(title);

        TextView sub = new TextView(a);
        sub.setTag("fuel_picker_sub");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setTextColor(DriveUi.textMuted(a));
        sub.setPadding(0, DriveUi.dp(a, 2), 0, DriveUi.dp(a, 8));
        bar.addView(sub);

        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END);
        TextView cancel = DriveUi.chip(a, a.getString(android.R.string.cancel), 0xFF607D8B, Color.WHITE);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearMapPins();
            }
        });
        TextView start = DriveUi.chip(a, T.t("Start the trip"), 0xFF2E7D32, Color.WHITE);
        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                commitPickedStations();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = DriveUi.dp(a, 10);
        row.addView(cancel);
        row.addView(start, lp);
        bar.addView(row);

        android.widget.FrameLayout.LayoutParams flp = new android.widget.FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        int m = DriveUi.dp(a, 12);
        flp.setMargins(m, 0, m, DriveUi.dp(a, 112));
        ((android.widget.FrameLayout) decor).addView(bar, flp);
        pickerBar = bar;
        updatePickerBar();
    }

    private static void commitPickedStations() {
        List<Fuel.Station> chosen = new java.util.ArrayList<>(pickedStations);
        clearMapPins();
        for (Fuel.Station st : chosen) {
            String label = (st.name.isEmpty() ? T.t("Fuel") : st.name) + " (" + Fuel.price(st.price, st.cc) + ")";
            Stops.addStop(new Stops.Stop(label, st.lat, st.lon), true);
        }
        if (!chosen.isEmpty()) {
            Hud.set("fuelstop", T.f("Queued stops (%1$d)", chosen.size()), Hud.GREEN, 45, 7000);
        }
    }

    /** A padded column inside a scroll view (the scroll view is its parent). */
    private static LinearLayout page(Activity a) {
        ScrollView scroll = new ScrollView(a);
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = DriveUi.dp(a, 20);
        root.setPadding(pad, DriveUi.dp(a, 8), pad, DriveUi.dp(a, 8));
        scroll.addView(root);
        return root;
    }

    private static LinearLayout.LayoutParams cardParams(Activity a) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = DriveUi.dp(a, 8);
        return lp;
    }

    private static View card(Activity a, Fuel.Station st, double along, final Runnable onTap) {
        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(DriveUi.dp(a, 12));
        bg.setColor(DriveUi.cardSurface(a));
        bg.setStroke(DriveUi.dp(a, 1), DriveUi.isNight(a) ? 0x33FFFFFF : 0x1A000000);
        card.setBackground(bg);
        int cp = DriveUi.dp(a, 12);
        card.setPadding(cp, DriveUi.dp(a, 10), cp, DriveUi.dp(a, 10));

        LinearLayout top = new LinearLayout(a);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView price = new TextView(a);
        price.setText(Fuel.price(st.price, st.cc));
        price.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        price.setTypeface(Typeface.DEFAULT_BOLD);
        price.setTextColor(DriveUi.textPrimary(a));
        top.addView(price);
        if (st.badge != null && !st.badge.isEmpty()) {
            int chipBg = st.badge.equals(T.t("Cheapest")) ? 0xFF2E7D32
                    : st.badge.equals(T.t("Balanced")) ? 0xFF00897B : 0xFF0077CC;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.leftMargin = DriveUi.dp(a, 8);
            top.addView(DriveUi.chip(a, st.badge, chipBg, Color.WHITE), lp);
        }
        card.addView(top);

        TextView meta = new TextView(a);
        String detour = st.detourMin <= 0 ? T.t("On the route")
                : "+" + st.detourMin + " min (+" + RadarApi.distance((int) st.detourM) + ")";
        meta.setText(T.f("at %1$s", RadarApi.distance((int) Math.max(0, st.along - along))) + " · " + detour);
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        meta.setTextColor(DriveUi.accent(a));
        meta.setPadding(0, DriveUi.dp(a, 2), 0, 0);
        card.addView(meta);

        if (!st.name.isEmpty()) {
            TextView name = new TextView(a);
            name.setText(st.name);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            name.setTextColor(DriveUi.textMuted(a));
            card.addView(name);
        }
        if (onTap != null) {
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onTap.run();
                }
            });
        }
        return card;
    }
}
