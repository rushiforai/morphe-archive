package io.github.forsigh.waze.extension.audioapps.drive;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;
import io.github.forsigh.waze.extension.audioapps.radars.RouteTracker;
import io.github.forsigh.waze.extension.audioapps.settings.PipUi;

/**
 * Non-intrusive fuel-stop planner integrated with Waze's ETA drawer and map.
 *
 * <p>Never interrupts route start with a blocking {@code AlertDialog}:
 * <ul>
 *   <li>Long/fuel-requiring routes show a discreet card inside the ETA drawer ({@link StopsEtaUi}).</li>
 *   <li>Waze's Gas category during a drive opens the planner. Waze's own results stay when the driver
 *   asks for them in the planner, or when no country on the way has live prices: a small bottom pill
 *   then leads to the planner.</li>
 *   <li>{@link #openPlanner} shows a single Waze-themed bottom sheet with the range left, priority
 *   chips, live map pins, station preview card, and multi-leg refuel chaining.</li>
 * </ul>
 */
public final class FuelSearch {
    private static final String GAS = "gas_station";
    private static final String SEARCH_SCREEN = "SearchV2Activity";
    static final String TAG_SHEET = "forsigh_fuel_sheet";
    static final String TAG_SEARCH_PILL = "forsigh_fuel_search_pill";

    private static final int TRIES = 6;
    private static final long TRY_MS = 300;
    /** Waze's result list is replaced as soon as it is there: looked for more often. */
    private static final int DIRECT_TRIES = 60;
    private static final long DIRECT_TRY_MS = 30;
    private static final long NATIVE_ASKED_MS = 5_000;
    static final int CHEAPEST = 1, FASTEST = 2, BALANCED = 3;
    private static final long RANGE_SETTLE_MS = 600;

    private static int gen;
    /** When the driver asked for Waze's own results in the planner ({@link Drive#now}). */
    private static long nativeAskedAt = -1_000_000_000L;
    private static int searchGen;
    private static WeakReference<Activity> pillShownIn;
    private static WeakReference<Activity> pillDismissedIn;
    private static WeakReference<Activity> sheetHostRef;
    private static WeakReference<Activity> backHostRef;
    private static WeakReference<View> prevFocusRef;
    private static Object backCallback;
    private static volatile View fuelSheet;
    private static volatile View searchPill;
    private static volatile boolean tapRegistered;

    private static volatile boolean bannerDismissed;
    private static double[] lastRouteEnd;

    private static volatile List<Fuel.Station> allStations = new ArrayList<>();
    private static volatile List<Fuel.Station> mapStations = new ArrayList<>();
    private static final List<Fuel.Station> pickedStations = new ArrayList<>();
    private static volatile Fuel.Station selectedStation;
    private static volatile int activeLeg;
    private static volatile int totalLegs;
    private static volatile double searchAlong;
    private static volatile boolean isLoading;
    private static volatile boolean emptyResult;
    private static volatile boolean sheetOpen;
    private static volatile int activeRangeKm;
    private static volatile int activeMode;

    private static volatile FuelCorridor corridor;
    /** The legs shown are being planned again in the background (priority changed). */
    private static volatile boolean replanning;
    private static volatile double savedMoney;
    private static volatile int extraStops;

    private FuelSearch() {
    }

    /**
     * True when the ETA drawer should display the discreet fuel recommendation banner. Pure.
     */
    static boolean shouldShowBanner(boolean fuelOn, boolean navigating, boolean hasFuelStop,
                                    boolean dismissed, double routeLenM, double firstRangeKm) {
        if (!fuelOn || !navigating || hasFuelStop || dismissed || routeLenM <= 0) return false;
        return routeLenM > Fuel.reachM(Math.max(10, firstRangeKm));
    }

    static boolean shouldShowBanner() {
        RouteTracker.Route r = Drive.route;
        if (r == null || r.size() < 2) return false;
        return shouldShowBanner(
                DriveConfig.on(DriveConfig.FUEL_ON),
                Stops.navigating(),
                Stops.hasFuelStop(),
                bannerDismissed,
                r.length(),
                savedRangeKm());
    }

    static void dismissBannerForCurrentTrip() {
        bannerDismissed = true;
        StopsEtaUi.refresh();
    }

    /** Clamps low-fuel entries (1..9 km) to 10 km; falls back to saved range when empty/out-of-range. Pure. */
    static int sanitizeRangeKm(int km, int savedKm) {
        if (km <= 0 || km > 3000) return savedKm;
        return Math.max(10, km);
    }

    static int savedRangeKm() {
        int left = DriveConfig.num(DriveConfig.RANGE_LEFT);
        int fallback = DriveConfig.num(DriveConfig.RANGE_KM);
        return left > 0 ? left : (fallback > 0 ? fallback : 700);
    }

    /**
     * The range left one step up or down, in the unit shown: by 50, by 10 up to 100, never under 10
     * nor, going up, over a full tank. Pure.
     */
    static int stepRange(int value, boolean up, int fullTank) {
        int step = value < 100 || value == 100 && !up ? 10 : 50;
        if (up) return Math.max(value, Math.min(fullTank, (value / step + 1) * step));
        return Math.max(10, (value - 1) / step * step);
    }

    static int savedMode() {
        int m = DriveConfig.num(DriveConfig.FUEL_PICK);
        return m >= CHEAPEST && m <= BALANCED ? m : BALANCED;
    }

    static void clearMapPins() {
        allStations = new ArrayList<>();
        mapStations = new ArrayList<>();
        pickedStations.clear();
        selectedStation = null;
        RadarApi.mapLabels("fuel", null);
    }

    static void onRoute(RouteTracker.Route r) {
        if (r == null) {
            closePlanner();
            dismissSearchPill();
            bannerDismissed = false;
            lastRouteEnd = null;
            StopsEtaUi.refresh();
            return;
        }
        int n = r.size() - 1;
        double[] end = {r.lat[n], r.lon[n]};
        boolean sameDest = lastRouteEnd != null
                && Stops.dist(lastRouteEnd[0], lastRouteEnd[1], end[0], end[1]) < 1000;
        if (!sameDest) {
            bannerDismissed = false;
            lastRouteEnd = end;
        }
        // Never force a modal dialog on route start: just refresh the ETA drawer banner.
        StopsEtaUi.refresh();
    }

    /** Called by {@link PipUi} on PiP enter/exit. Never throws. */
    public static void setPip(final boolean entering) {
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                View s = fuelSheet;
                if (s != null) {
                    s.setVisibility(entering ? View.GONE : View.VISIBLE);
                    if (entering) RadarApi.followCar();
                    else focusLeg(mapStations);
                }
                View p = searchPill;
                if (p != null) p.setVisibility(entering ? View.GONE : View.VISIBLE);
            }
        });
    }

    /** Hook: {@code com.waze.bb.c.d.<init>(String categoryGroupId)}, any thread. Never throws. */
    public static void onCategory(String group) {
        try {
            if (!GAS.equals(group) || !DriveConfig.on(DriveConfig.FUEL_ON)) return;
            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    if (!Stops.navigating() || Drive.route == null) return;
                    final int myGen = ++gen;
                    if (opensPlanner(Drive.now(), nativeAskedAt, countriesAhead(Drive.route))) {
                        tryReplaceSearch(DIRECT_TRIES, myGen);
                    } else {
                        tryShowSearchPill(TRIES, myGen);
                    }
                }
            });
        } catch (Throwable t) {
            Drive.log("fuel search: hook failed " + t);
        }
    }

    /** Whether the Gas category leads straight to the planner. Pure. */
    static boolean opensPlanner(long now, long nativeAskedAt, List<String> countries) {
        if (now - nativeAskedAt < NATIVE_ASKED_MS) return false;
        for (String cc : countries) if (Fuel.COUNTRIES.contains(cc)) return true;
        return false;
    }

    private static List<String> countriesAhead(RouteTracker.Route r) {
        List<String> out = new ArrayList<>();
        RouteTracker.Fit at = Drive.onRoute;
        double from = at == null ? 0 : at.along;
        for (int i = 0; i <= 20; i++) {
            double[] p = RouteTracker.pointAt(r, from + (r.length() - from) * i / 20);
            for (String cc : RadarApi.countryAt(p[0], p[1])) if (!out.contains(cc)) out.add(cc);
        }
        return out;
    }

    /** Waze's own results, without the planner taking their place. */
    private static void openNativeSearch() {
        nativeAskedAt = Drive.now();
        closePlanner();
        StopsEtaUi.openNativeCategorySearch(GAS);
    }

    private static void tryReplaceSearch(final int left, final int myGen) {
        if (myGen != gen || Drive.route == null || !Stops.navigating()) return;
        Activity a = Drive.screen();
        if (a != null && a.getClass().getName().endsWith(SEARCH_SCREEN) && !a.isFinishing() && !a.isDestroyed()) {
            leaveSearch(a);
            a.overridePendingTransition(0, 0);
            openPlannerOnMain(10);
        } else if (left > 0) {
            Drive.MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    tryReplaceSearch(left - 1, myGen);
                }
            }, DIRECT_TRY_MS);
        }
    }

    private static void tryShowSearchPill(final int left, final int myGen) {
        if (myGen != gen || Drive.route == null || !Stops.navigating()) return;
        Activity a = Drive.screen();
        if (a == null || !a.getClass().getName().endsWith(SEARCH_SCREEN) || a.isFinishing() || a.isDestroyed()) {
            if (left > 0) {
                Drive.MAIN.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        tryShowSearchPill(left - 1, myGen);
                    }
                }, TRY_MS);
            }
            return;
        }
        Activity shown = pillShownIn == null ? null : pillShownIn.get();
        if (shown == a && searchPill != null && searchPill.getParent() != null) return;
        Activity dismissed = pillDismissedIn == null ? null : pillDismissedIn.get();
        if (dismissed == a) return;
        showSearchPill(a);
    }

    private static void showSearchPill(final Activity a) {
        dismissSearchPill();
        if (a == null || a.isFinishing() || a.isDestroyed() || a.getWindow() == null) return;
        View decor = a.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        final StopsEtaUi.ThemeTokens theme = StopsEtaUi.resolveTheme(a);

        LinearLayout pill = new LinearLayout(a);
        pill.setTag(TAG_SEARCH_PILL);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(DriveUi.dp(a, 24));
        bg.setColor(theme.accent);
        pill.setBackground(bg);
        pill.setElevation(DriveUi.dp(a, 8));
        int pH = DriveUi.dp(a, 16), pV = DriveUi.dp(a, 10);
        pill.setPadding(pH, pV, DriveUi.dp(a, 8), pV);

        TextView label = new TextView(a);
        label.setText("⛽ " + T.t("Plan fuel along route"));
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        label.setTextColor(Color.WHITE);
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView close = new TextView(a);
        close.setText("✕");
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setTextColor(0xDDFFFFFF);
        close.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(DriveUi.dp(a, 28), DriveUi.dp(a, 28));
        clp.leftMargin = DriveUi.dp(a, 8);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pillDismissedIn = new WeakReference<>(a);
                dismissSearchPill();
            }
        });
        pill.addView(close, clp);

        pill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissSearchPill();
                if (!a.isFinishing() && !a.isDestroyed()) leaveSearch(a);
                openPlannerOnMain(10);
            }
        });

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        int baseBottom = DriveUi.dp(a, 18);
        flp.setMargins(DriveUi.dp(a, 16), 0, DriveUi.dp(a, 16), baseBottom + bottomInset(decor));
        applyBottomInsetListener(pill, baseBottom);

        ((FrameLayout) decor).addView(pill, flp);
        pillShownIn = new WeakReference<>(a);
        searchPill = pill;
        if (PipUi.isInPip()) pill.setVisibility(View.GONE);
    }

    private static void openPlannerOnMain(final int triesLeft) {
        if (triesLeft <= 0 || Drive.route == null) return;
        Drive.MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                Activity main = Drive.screen();
                if (main != null && !main.getClass().getName().endsWith(SEARCH_SCREEN)
                        && !main.isFinishing() && !main.isDestroyed()) {
                    openPlanner(main);
                } else {
                    openPlannerOnMain(triesLeft - 1);
                }
            }
        }, 150);
    }

    /**
     * Back to the map after a stop chosen in Waze's search: Waze only leaves it when its own route
     * changes, which a stop queued behind the others, or already there, does not do. Looked at again
     * {@code more} times: Waze may have opened the search twice. Main thread.
     */
    static void closeSearch(final int more) {
        Activity a = RadarApi.foreground();
        if (a != null && a.getClass().getName().endsWith(SEARCH_SCREEN) && !a.isFinishing()) {
            leaveSearch(a);
        }
        if (more <= 0) return;
        Drive.MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                closeSearch(more - 1);
            }
        }, 400);
    }

    /** Closes Waze's result list with what Waze answers itself: the search page under it closes too, the map is back. */
    private static void leaveSearch(Activity a) {
        a.setResult(3, new android.content.Intent().putExtra("RESULT_STARTED_NAVIGATION", true));
        a.finish();
    }

    private static void dismissSearchPill() {
        final View p = searchPill;
        searchPill = null;
        pillShownIn = null;
        if (p != null && p.getParent() instanceof ViewGroup) {
            ((ViewGroup) p.getParent()).removeView(p);
        }
    }

    /** Opens the single unified fuel-stop planner bottom sheet over the map and starts searching. */
    static void openPlanner(final Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed() || Drive.route == null) return;
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (a.isFinishing() || a.isDestroyed() || Drive.route == null) return;
                sheetHostRef = new WeakReference<>(a);
                sheetOpen = true;
                activeRangeKm = savedRangeKm();
                activeMode = savedMode();
                pickedStations.clear();
                allStations = new ArrayList<>();
                mapStations = new ArrayList<>();
                selectedStation = null;
                activeLeg = 0;
                totalLegs = 0;
                emptyResult = false;
                renderSheet(a);
                startSearch(a, activeRangeKm, activeMode);
            }
        });
    }

    static void closePlanner() {
        sheetOpen = false;
        searchGen++;
        isLoading = false;
        replanning = false;
        corridor = null;
        clearMapPins();
        RadarApi.followCar();
        final View s = fuelSheet;
        fuelSheet = null;
        sheetHostRef = null;
        final Object cb = backCallback;
        backCallback = null;
        final Activity backHost = backHostRef == null ? null : backHostRef.get();
        backHostRef = null;
        final View prevFocus = prevFocusRef == null ? null : prevFocusRef.get();
        prevFocusRef = null;
        Drive.MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (cb != null && backHost != null && Build.VERSION.SDK_INT >= 33) {
                    try {
                        backHost.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                                (android.window.OnBackInvokedCallback) cb);
                    } catch (Throwable ignored) {
                    }
                }
                if (s != null && s.getParent() instanceof ViewGroup) {
                    ((ViewGroup) s.getParent()).removeView(s);
                }
                if (prevFocus != null && prevFocus.isAttachedToWindow()) {
                    try {
                        prevFocus.requestFocus();
                    } catch (Throwable ignored) {
                    }
                }
            }
        });
    }

    /** Plans the whole trip again, from the car and with nothing picked. */
    private static void startSearch(Activity a, int rangeKm, int mode) {
        RouteTracker.Route r = Drive.route;
        if (r == null || !sheetOpen) return;
        RouteTracker.Fit at = Drive.onRoute;
        if (at == null && Drive.fix != null) {
            at = RouteTracker.locateReadOnly(r, Drive.fix.getLatitude(), Drive.fix.getLongitude(), Double.NaN, 15_000);
        }
        searchAlong = at == null ? 0 : at.along;
        pickedStations.clear();
        activeLeg = 0;
        totalLegs = Math.max(1, Fuel.estimateStopsNeeded(Math.max(0, r.length() - searchAlong), rangeKm, maxRangeKm()));
        Drive.log("fuel planner: range=" + rangeKm + " km, mode=" + mode + ", early=" + DriveConfig.on(DriveConfig.FUEL_EARLY)
                + ", along=" + Math.round(searchAlong / 1000) + " km");
        plan(a, null, mapStations.isEmpty()); // otherwise the sheet keeps its height under the driver's finger
    }

    private static int maxRangeKm() {
        return Math.max(10, DriveConfig.num(DriveConfig.RANGE_KM));
    }

    /**
     * Plans the legs after {@code from}, the last station picked (null: from the car); legs before it
     * still to pick are kept. With {@code loading} the sheet waits for the result, otherwise the
     * current legs stay until it is there.
     */
    private static void plan(final Activity a, final Fuel.Station from, boolean loading) {
        final RouteTracker.Route r = Drive.route;
        if (r == null || !sheetOpen) return;
        final int myGen = ++searchGen;
        final int type = DriveConfig.num(DriveConfig.FUEL_TYPE);
        final double litres = Math.max(5, DriveConfig.num(DriveConfig.FUEL_TANK));
        final double l100 = Math.max(1, DriveConfig.num(DriveConfig.FUEL_L100) / 10.0);
        final int maxKm = maxRangeKm(), rangeKm = from == null ? activeRangeKm : maxKm, mode = activeMode;
        final double along = from == null ? searchAlong : from.along;
        final boolean early = DriveConfig.on(DriveConfig.FUEL_EARLY);
        final List<Fuel.Station> kept = new ArrayList<>();
        if (from != null) for (Fuel.Station st : mapStations) if (st.leg < from.leg) kept.add(st);
        if (corridor == null || corridor.route != r || corridor.type != type) corridor = new FuelCorridor(r, type, litres, l100);
        final FuelCorridor stations = corridor;

        emptyResult = false;
        replanning = true;
        if (loading || isLoading) {
            isLoading = true;
            selectedStation = null;
        }
        renderSheet(a);

        Drive.fastIo(new Runnable() {
            @Override
            public void run() {
                FuelPlan.Plan p = null;
                try {
                    p = FuelPlan.make(stations, along, r.length(), rangeKm, maxKm, mode, early, from != null, litres, l100);
                } catch (Throwable t) {
                    Drive.log("fuel planner: " + t);
                }
                final FuelPlan.Plan found = p == null ? new FuelPlan.Plan() : p;
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        if (myGen != searchGen || !sheetOpen || a.isFinishing() || a.isDestroyed()) return;
                        showPlan(a, from, kept, found);
                    }
                });
            }
        });
    }

    private static void showPlan(final Activity a, Fuel.Station from, List<Fuel.Station> kept, FuelPlan.Plan found) {
        isLoading = false;
        replanning = false;
        savedMoney = found.saved;
        extraStops = found.extraStops;
        List<Fuel.Station> all = new ArrayList<>(kept);
        int minLeg = Integer.MAX_VALUE;
        for (Fuel.Station st : found.stations) {
            if (from != null) st.leg += from.leg + 1;
            all.add(st);
            Drive.log("fuel planner: leg " + st.leg + " " + (st.planned ? "* " : "  ") + formatLog(st));
        }
        if (all.isEmpty() && from != null) {
            commitPickedStations(); // no other stop is needed after the one just picked
            return;
        }
        if (all.isEmpty()) {
            emptyResult = true;
            allStations = new ArrayList<>();
            mapStations = new ArrayList<>();
            selectedStation = null;
            RadarApi.mapLabels("fuel", null);
            renderSheet(a);
            return;
        }
        allStations = new ArrayList<>(all);
        java.util.Set<Integer> legs = new java.util.HashSet<>();
        for (Fuel.Station st : all) {
            legs.add(st.leg);
            if (st.leg < minLeg) minLeg = st.leg;
        }
        activeLeg = from == null ? minLeg : nextRemainingLeg(all, from.leg);
        totalLegs = pickedStations.size() + legs.size();
        final List<Fuel.Station> legCands = stationsForLeg(all, activeLeg);
        selectedStation = plannedOf(legCands);
        showMapPins(all);
        focusLeg(legCands);
        // Re-apply once after Activity transition settles (e.g. closing SearchV2Activity).
        final int myGen = searchGen;
        Drive.MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (myGen != searchGen || !sheetOpen || a.isFinishing() || a.isDestroyed()) return;
                focusLeg(stationsForLeg(allStations, activeLeg));
            }
        }, 700);
        renderSheet(a);
    }

    private static String formatLog(Fuel.Station st) {
        return Math.round(st.along / 1000) + " km " + st.price + " +" + st.detourMin + " min";
    }

    /** The station the plan stops at, else the one the priority prefers. */
    private static Fuel.Station plannedOf(List<Fuel.Station> leg) {
        for (Fuel.Station st : leg) if (st.planned) return st;
        return Fuel.pickByMode(leg, activeMode);
    }

    private static List<Fuel.Station> stationsForLeg(List<Fuel.Station> source, int leg) {
        List<Fuel.Station> out = new ArrayList<>();
        if (source == null) return out;
        for (Fuel.Station st : source) {
            if (st != null && st.leg == leg) out.add(st);
        }
        return out;
    }

    private static int nextRemainingLeg(List<Fuel.Station> remaining, int afterLeg) {
        int best = Integer.MAX_VALUE;
        for (Fuel.Station st : remaining) {
            if (st != null && st.leg > afterLeg && st.leg < best) best = st.leg;
        }
        if (best != Integer.MAX_VALUE) return best;
        for (Fuel.Station st : remaining) {
            if (st != null && st.leg < best) best = st.leg;
        }
        return best == Integer.MAX_VALUE ? -1 : best;
    }

    private static void ensureTapRegistered() {
        if (tapRegistered) return;
        tapRegistered = true;
        RadarApi.onMapLabelTap(new RadarApi.LabelTap() {
            @Override
            public void onTap(String key) {
                if (key == null || !key.startsWith("fuel|")) return;
                final int idx;
                try {
                    idx = Integer.parseInt(key.substring(5));
                } catch (Throwable t) {
                    return;
                }
                Drive.MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        List<Fuel.Station> list = mapStations;
                        if (idx < 0 || idx >= list.size()) return;
                        Fuel.Station st = list.get(idx);
                        if (sheetOpen) {
                            Activity a = sheetHostRef == null ? null : sheetHostRef.get();
                            if (selectedStation == st) {
                                pickSelectedAndAdvance(a);
                            } else {
                                selectedStation = st;
                                activeLeg = st.leg;
                                showMapPins(list);
                                if (a != null) renderSheet(a);
                            }
                        } else {
                            Stops.addStop(toFuelStop(st), false);
                            showMapPins(Fuel.removeLegStations(list, st));
                        }
                    }
                });
            }
        });
    }

    private static void showMapPins(List<Fuel.Station> stations) {
        ensureTapRegistered();
        List<Fuel.Station> list = stations == null ? new ArrayList<Fuel.Station>() : new ArrayList<>(stations);
        mapStations = list;
        if (list.isEmpty()) {
            RadarApi.mapLabels("fuel", null);
            return;
        }
        List<Object[]> labels = new ArrayList<>(list.size());
        Fuel.Station sel = selectedStation;
        for (int i = 0; i < list.size(); i++) {
            Fuel.Station st = list.get(i);
            String txt = Fuel.formatPinText(st);
            if (sheetOpen && st == sel) txt = "▸ " + txt;
            labels.add(new Object[] {
                    (int) Math.round(st.lat * 1e6),
                    (int) Math.round(st.lon * 1e6),
                    Fuel.pinColor(st.role),
                    txt,
                    "fuel|" + i
            });
        }
        RadarApi.mapLabels("fuel", labels);
    }

    /**
     * Extends a bounding box southward so candidate stations stay centered in the visible upper
     * map area above the bottom sheet rather than behind it. Pure.
     */
    static List<double[]> padFitPointsForSheet(List<double[]> raw) {
        List<double[]> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        double minLat = Double.POSITIVE_INFINITY, maxLat = Double.NEGATIVE_INFINITY;
        double minLon = Double.POSITIVE_INFINITY, maxLon = Double.NEGATIVE_INFINITY;
        for (double[] pt : raw) {
            if (pt == null || pt.length < 2 || Double.isNaN(pt[0]) || Double.isNaN(pt[1])) continue;
            out.add(pt);
            if (pt[0] < minLat) minLat = pt[0];
            if (pt[0] > maxLat) maxLat = pt[0];
            if (pt[1] < minLon) minLon = pt[1];
            if (pt[1] > maxLon) maxLon = pt[1];
        }
        if (out.isEmpty()) return out;
        double latSpan = Math.max(0.18, maxLat - minLat);
        double midLon = (minLon + maxLon) / 2.0;
        // Pad ~85% of the visible span southward so the bottom ~40% covered by the sheet holds empty margin.
        out.add(new double[] {minLat - latSpan * 0.85, midLon});
        return out;
    }

    private static void focusLeg(List<Fuel.Station> legStations) {
        List<double[]> pts = new ArrayList<>();
        if (legStations != null && !legStations.isEmpty()) {
            for (Fuel.Station st : legStations) pts.add(new double[] {st.lat, st.lon});
        } else {
            double[] car = Stops.carPosition();
            if (!Double.isNaN(car[0])) pts.add(car);
            for (Fuel.Station st : pickedStations) pts.add(new double[] {st.lat, st.lon});
            double[] end = Stops.destination();
            if (end != null) pts.add(end);
        }
        List<double[]> framed = padFitPointsForSheet(pts);
        if (!framed.isEmpty()) RadarApi.fitMapArea(framed);
    }

    private static void pickSelectedAndAdvance(Activity a) {
        Fuel.Station st = selectedStation;
        if (st == null) return;
        pickedStations.add(st);
        if (changesPlan(st)) {
            plan(a, st, true);
            return;
        }
        List<Fuel.Station> remaining = Fuel.removeLegStations(mapStations, st);
        int nextLeg = nextRemainingLeg(remaining, st.leg);
        if (nextLeg < 0) {
            showMapPins(remaining);
            commitPickedStations();
            return;
        }
        activeLeg = nextLeg;
        List<Fuel.Station> nextCands = stationsForLeg(remaining, nextLeg);
        selectedStation = plannedOf(nextCands);
        showMapPins(remaining);
        focusLeg(nextCands);
        if (a != null && !a.isFinishing() && !a.isDestroyed()) renderSheet(a);
    }

    /** True when the legs after {@code st} were planned from another station of its leg. */
    private static boolean changesPlan(Fuel.Station st) {
        for (Fuel.Station p : pickedStations) if (p.leg > st.leg) return false; // already picked by the driver
        return !st.planned || replanning;
    }

    /** True when the driver has another station to choose after {@code st}. */
    private static boolean moreAfter(Fuel.Station st, List<Fuel.Station> remaining) {
        boolean planned = nextRemainingLeg(Fuel.removeLegStations(remaining, st), st.leg) >= 0;
        FuelCorridor c = corridor;
        if (c == null || !changesPlan(st) || DriveConfig.on(DriveConfig.FUEL_EARLY)) return planned;
        for (Fuel.Station x : remaining) if (x.leg < st.leg) return true;
        return Fuel.estimateStopsNeeded(c.route.length() - st.along, maxRangeKm(), maxRangeKm()) > 0;
    }

    private static void commitPickedStations() {
        List<Stops.Stop> batch = new ArrayList<>(pickedStations.size());
        for (Fuel.Station st : pickedStations) batch.add(toFuelStop(st));
        closePlanner();
        if (!batch.isEmpty()) {
            Stops.addStops(batch, false);
        }
    }

    private static Stops.Stop toFuelStop(Fuel.Station st) {
        String name = st.name == null || st.name.isEmpty() ? T.t("Fuel") : st.name;
        String priceStr = Fuel.price(st.price, st.cc);
        String detourStr = st.detourMin <= 0 ? T.t("On the route") : "+" + st.detourMin + " min";
        return new Stops.Stop(name, st.lat, st.lon, Stops.KIND_FUEL, priceStr + " · " + detourStr);
    }

    // region bottom sheet UI

    private static void renderSheet(final Activity a) {
        if (!sheetOpen || a == null || a.isFinishing() || a.isDestroyed() || a.getWindow() == null) return;
        View decor = a.getWindow().getDecorView();
        if (!(decor instanceof FrameLayout)) return;
        FrameLayout root = (FrameLayout) decor;
        final StopsEtaUi.ThemeTokens theme = StopsEtaUi.resolveTheme(a);

        View old = fuelSheet;
        if (old == null) {
            View curFocus = a.getCurrentFocus();
            prevFocusRef = curFocus == null ? null : new WeakReference<>(curFocus);
        } else if (old.getParent() instanceof ViewGroup) {
            ((ViewGroup) old.getParent()).removeView(old);
        }
        registerBackHandler(a);

        LinearLayout sheet = new LinearLayout(a);
        sheet.setTag(TAG_SHEET);
        sheet.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        float topR = DriveUi.dp(a, 20);
        bg.setCornerRadii(new float[] {topR, topR, topR, topR, 0, 0, 0, 0});
        bg.setColor(theme.bgCard);
        if (theme.needsBorder()) bg.setStroke(DriveUi.dp(a, 1), theme.stroke);
        sheet.setBackground(bg);
        sheet.setElevation(DriveUi.dp(a, 14));
        sheet.setClickable(true); // prevent taps falling through to map behind sheet
        sheet.setFocusable(true);
        sheet.setFocusableInTouchMode(true);
        sheet.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    if (event.getAction() == KeyEvent.ACTION_UP) {
                        closePlanner();
                    }
                    return true;
                }
                return false;
            }
        });


        // Drag handle pill
        View handle = new View(a);
        GradientDrawable hbg = new GradientDrawable();
        hbg.setCornerRadius(DriveUi.dp(a, 2));
        hbg.setColor(theme.separator);
        handle.setBackground(hbg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(DriveUi.dp(a, 36), DriveUi.dp(a, 4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.bottomMargin = DriveUi.dp(a, 10);
        sheet.addView(handle, hlp);

        // Header row: title + "Waze" native gas search chip + close ✕
        LinearLayout header = new LinearLayout(a);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(a);
        String titleStr = totalLegs > 1 && !emptyResult && !isLoading
                ? T.f("Refuel %1$d of %2$d", pickedStations.size() + 1, Math.max(pickedStations.size() + 1, totalLegs))
                : T.t("Plan fuel stops");
        title.setText(titleStr);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(theme.textPrimary);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView wazeBtn = smallPill(a, theme, T.t("Waze"), theme.textSecondary, false);
        wazeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openNativeSearch();
            }
        });
        header.addView(wazeBtn);

        TextView close = new TextView(a);
        close.setText("✕");
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        close.setTypeface(Typeface.DEFAULT_BOLD);
        close.setTextColor(theme.textSecondary);
        close.setGravity(Gravity.CENTER);
        GradientDrawable cbg = new GradientDrawable();
        cbg.setShape(GradientDrawable.OVAL);
        cbg.setColor(theme.bgSurface);
        if (theme.needsBorder()) cbg.setStroke(DriveUi.dp(a, 1), theme.stroke);
        close.setBackground(cbg);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(DriveUi.dp(a, 32), DriveUi.dp(a, 32));
        clp.leftMargin = DriveUi.dp(a, 8);
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closePlanner();
            }
        });
        header.addView(close, clp);
        sheet.addView(header);

        sheet.addView(buildRangeRow(a, theme));

        // Priority segmented chips
        sheet.addView(buildModeRow(a, theme));
        sheet.addView(buildEarlyRow(a, theme));

        // Dynamic body: loading / empty / candidates + selected preview + actions
        if (isLoading) {
            LinearLayout loading = new LinearLayout(a);
            loading.setOrientation(LinearLayout.HORIZONTAL);
            loading.setGravity(Gravity.CENTER_VERTICAL);
            loading.setPadding(0, DriveUi.dp(a, 18), 0, DriveUi.dp(a, 12));
            ProgressBar pb = new ProgressBar(a);
            loading.addView(pb, new LinearLayout.LayoutParams(DriveUi.dp(a, 24), DriveUi.dp(a, 24)));
            TextView msg = new TextView(a);
            msg.setText(T.t("Searching for stations…"));
            msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            msg.setTextColor(theme.textSecondary);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.leftMargin = DriveUi.dp(a, 12);
            loading.addView(msg, mlp);
            sheet.addView(loading);
        } else if (emptyResult || mapStations.isEmpty()) {
            TextView msg = new TextView(a);
            msg.setText(T.t("No live fuel prices on this route"));
            msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            msg.setTextColor(theme.textSecondary);
            msg.setPadding(0, DriveUi.dp(a, 12), 0, DriveUi.dp(a, 12));
            sheet.addView(msg);

            TextView wazeSearch = primaryButton(a, theme, T.t("Search gas stations in Waze"));
            wazeSearch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openNativeSearch();
                }
            });
            sheet.addView(wazeSearch);
        } else {
            List<Fuel.Station> legCands = stationsForLeg(mapStations, activeLeg);
            if (legCands.isEmpty()) legCands = mapStations;
            if (selectedStation == null || !legCands.contains(selectedStation)) {
                selectedStation = plannedOf(legCands);
            }
            if (legCands.size() > 1) {
                sheet.addView(buildCandidatePillsRow(a, theme, legCands));
            }
            if (selectedStation != null) {
                sheet.addView(buildSelectedCard(a, theme, selectedStation));
            }
            sheet.addView(buildActionRow(a, theme, mapStations, selectedStation));
        }

        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.LEFT);
        sheet.setLayoutParams(flp);
        placeSheet(sheet, decor.getRootWindowInsets());
        sheet.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                placeSheet(v, insets); // rotation
                return insets;
            }
        });
        root.addView(sheet);
        fuelSheet = sheet;
        if (PipUi.isInPip()) {
            sheet.setVisibility(View.GONE);
        } else {
            sheet.requestFocus();
        }
    }

    private static void registerBackHandler(Activity a) {
        if (Build.VERSION.SDK_INT < 33 || a == null) return;
        Activity prevHost = backHostRef == null ? null : backHostRef.get();
        if (backCallback != null && prevHost == a) return;
        if (backCallback != null && prevHost != null) {
            try {
                prevHost.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (android.window.OnBackInvokedCallback) backCallback);
            } catch (Throwable ignored) {
            }
            backCallback = null;
            backHostRef = null;
        }
        try {
            android.window.OnBackInvokedCallback cb = new android.window.OnBackInvokedCallback() {
                @Override
                public void onBackInvoked() {
                    closePlanner();
                }
            };
            a.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY, cb);
            backCallback = cb;
            backHostRef = new WeakReference<>(a);
        } catch (Throwable ignored) {
        }
    }

    /** The fuel left, one value: − and + step it, a tap on it types it. */
    private static View buildRangeRow(final Activity a, StopsEtaUi.ThemeTokens theme) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(DriveUi.dp(a, 44));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = DriveUi.dp(a, 6);
        row.setLayoutParams(rlp);

        TextView title = new TextView(a);
        title.setText(T.t("Range left"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTextColor(theme.textPrimary);
        row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        boolean imperial = RadarApi.imperial();
        row.addView(stepButton(a, theme, "−", false), new LinearLayout.LayoutParams(DriveUi.dp(a, 40), DriveUi.dp(a, 40)));
        TextView value = new TextView(a);
        value.setText(imperial ? Math.round(activeRangeKm / 1.609344) + " mi" : activeRangeKm + " km");
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        value.setTypeface(Typeface.DEFAULT_BOLD);
        value.setTextColor(theme.accent);
        value.setGravity(Gravity.CENTER);
        value.setMinWidth(DriveUi.dp(a, 84));
        value.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                promptCustomRange(a);
            }
        });
        row.addView(value, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, DriveUi.dp(a, 40)));
        row.addView(stepButton(a, theme, "+", true), new LinearLayout.LayoutParams(DriveUi.dp(a, 40), DriveUi.dp(a, 40)));
        return row;
    }

    private static TextView stepButton(final Activity a, StopsEtaUi.ThemeTokens theme, String sign, final boolean up) {
        TextView tv = new TextView(a);
        tv.setText(sign);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        tv.setTextColor(theme.textPrimary);
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.bgSurface);
        if (theme.needsBorder()) bg.setStroke(DriveUi.dp(a, 1), theme.stroke);
        tv.setBackground(bg);
        tv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                double unit = RadarApi.imperial() ? 1.609344 : 1;
                int shown = stepRange((int) Math.round(activeRangeKm / unit), up, (int) Math.round(maxRangeKm() / unit));
                setRange(a, (int) Math.round(shown * unit), RANGE_SETTLE_MS);
            }
        });
        return tv;
    }

    /** Keeps the range left and plans again after {@code delayMs} without another change. */
    private static void setRange(final Activity a, final int km, long delayMs) {
        if (km == activeRangeKm) return;
        activeRangeKm = km;
        DriveConfig.set(DriveConfig.RANGE_LEFT, km);
        renderSheet(a);
        Drive.MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (sheetOpen && activeRangeKm == km) startSearch(a, activeRangeKm, activeMode);
            }
        }, delayMs);
    }

    private static View buildModeRow(final Activity a, StopsEtaUi.ThemeTokens theme) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, DriveUi.dp(a, 34));
        rlp.topMargin = DriveUi.dp(a, 8);
        row.setLayoutParams(rlp);

        final int[] modes = {CHEAPEST, BALANCED, FASTEST};
        final String[] labels = {T.t("Cheapest"), T.t("Balanced"), T.t("Fastest")};
        for (int i = 0; i < modes.length; i++) {
            final int mode = modes[i];
            boolean selected = activeMode == mode;
            TextView pill = new TextView(a);
            pill.setText(labels[i]);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setGravity(Gravity.CENTER);
            pill.setMaxLines(1);
            pill.setEllipsize(TextUtils.TruncateAt.END);
            pill.setTextColor(selected ? Color.WHITE : theme.textPrimary);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(DriveUi.dp(a, 17));
            bg.setColor(selected ? modeColor(mode) : theme.bgSurface);
            if (!selected && theme.needsBorder()) bg.setStroke(DriveUi.dp(a, 1), theme.stroke);
            pill.setBackground(bg);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    activeMode = mode;
                    DriveConfig.set(DriveConfig.FUEL_PICK, mode);
                    if (!mapStations.isEmpty()) {
                        List<Fuel.Station> legCands = stationsForLeg(mapStations, activeLeg);
                        if (legCands.isEmpty()) legCands = mapStations;
                        selectedStation = Fuel.pickByMode(legCands, mode);
                        showMapPins(mapStations);
                    }
                    plan(a, lastPicked(), false);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            if (i > 0) lp.leftMargin = DriveUi.dp(a, 6);
            row.addView(pill, lp);
        }
        return row;
    }

    private static Fuel.Station lastPicked() {
        Fuel.Station last = null;
        for (Fuel.Station st : pickedStations) if (last == null || st.leg > last.leg) last = st;
        return last;
    }

    /** The "refuel earlier" option, a switch, and what it brings on this trip. "Fastest" means fewest stops: it turns the switch off. */
    private static View buildEarlyRow(final Activity a, StopsEtaUi.ThemeTokens theme) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(DriveUi.dp(a, 44));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = DriveUi.dp(a, 6);
        row.setLayoutParams(rlp);

        final boolean on = DriveConfig.on(DriveConfig.FUEL_EARLY) && activeMode != FASTEST;
        LinearLayout texts = new LinearLayout(a);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(a);
        title.setText(T.t("Refuel earlier if cheaper"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        title.setTextColor(theme.textPrimary);
        texts.addView(title);

        // after a station is picked, only a saving still to come is worth a word
        if (on && !isLoading && !replanning && !emptyResult && !mapStations.isEmpty()
                && (savedMoney > 0 || pickedStations.isEmpty())) {
            TextView result = new TextView(a);
            result.setText(savedMoney <= 0 ? T.t("No saving on this trip")
                    : T.f("~%1$s saved", amount(savedMoney, mapStations.get(0).cc))
                    + (extraStops > 0 ? " · " + T.f("+%1$d stop", extraStops) : ""));
            result.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            result.setTextColor(theme.textSecondary);
            texts.addView(result);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // the settings panel's switch, a little smaller
        FrameLayout toggle = new FrameLayout(a);
        GradientDrawable track = new GradientDrawable();
        track.setCornerRadius(DriveUi.dp(a, 13));
        track.setColor(on ? theme.accent : (theme.night ? 0xFF5F6368 : 0xFFBDC1C6));
        toggle.setBackground(track);
        View thumb = new View(a);
        GradientDrawable knob = new GradientDrawable();
        knob.setShape(GradientDrawable.OVAL);
        knob.setColor(Color.WHITE);
        thumb.setBackground(knob);
        FrameLayout.LayoutParams tlp = new FrameLayout.LayoutParams(DriveUi.dp(a, 18), DriveUi.dp(a, 18),
                Gravity.CENTER_VERTICAL | (on ? Gravity.END : Gravity.START));
        tlp.leftMargin = tlp.rightMargin = DriveUi.dp(a, 4);
        toggle.addView(thumb, tlp);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(DriveUi.dp(a, 44), DriveUi.dp(a, 26));
        glp.leftMargin = DriveUi.dp(a, 12);
        row.addView(toggle, glp);

        row.setSelected(on);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DriveConfig.set(DriveConfig.FUEL_EARLY, !on);
                if (!on && activeMode == FASTEST) {
                    activeMode = BALANCED;
                    DriveConfig.set(DriveConfig.FUEL_PICK, BALANCED);
                }
                plan(a, lastPicked(), true);
            }
        });
        return row;
    }

    private static String amount(double money, String cc) {
        String cur = Fuel.currencyFor(cc);
        String sym = "GBP".equals(cur) ? "£" : "EUR".equals(cur) ? "€" : cur;
        return Math.round(money) + (sym.isEmpty() ? "" : " " + sym);
    }

    private static int modeColor(int mode) {
        if (mode == CHEAPEST) return 0xFF2E7D32;
        if (mode == FASTEST) return 0xFF1565C0;
        return 0xFFEF6C00;
    }

    private static View buildCandidatePillsRow(final Activity a, StopsEtaUi.ThemeTokens theme,
                                               List<Fuel.Station> legCands) {
        HorizontalScrollView scroll = new HorizontalScrollView(a);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = DriveUi.dp(a, 10);
        scroll.setLayoutParams(slp);

        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (final Fuel.Station st : legCands) {
            boolean sel = st == selectedStation;
            String det = st.detourMin <= 0 ? T.t("On the route") : "+" + st.detourMin + " min";
            String label = Fuel.price(st.price, st.cc) + " · " + det;
            TextView pill = smallPill(a, theme, label, sel ? Color.WHITE : theme.textPrimary, sel);
            if (sel) {
                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(DriveUi.dp(a, 16));
                bg.setColor(Fuel.pinColor(st.role));
                pill.setBackground(bg);
            }
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedStation = st;
                    showMapPins(mapStations);
                    List<double[]> pt = new ArrayList<>(1);
                    pt.add(new double[] {st.lat, st.lon});
                    RadarApi.fitMapArea(pt);
                    renderSheet(a);
                }
            });
            row.addView(pill, pillMarginLp(a, row.getChildCount() > 0));
        }
        scroll.addView(row);
        return scroll;
    }

    private static View buildSelectedCard(Context c, StopsEtaUi.ThemeTokens theme, Fuel.Station st) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(theme.cornerPx);
        bg.setColor(theme.bgSurface);
        if (theme.needsBorder()) bg.setStroke(DriveUi.dp(c, 1), theme.stroke);
        card.setBackground(bg);
        int pH = DriveUi.dp(c, 12), pV = DriveUi.dp(c, 10);
        card.setPadding(pH, pV, pH, pV);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = DriveUi.dp(c, 10);
        card.setLayoutParams(clp);

        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(c);
        name.setText(st.name == null || st.name.isEmpty() ? T.t("Fuel") : st.name);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(theme.textPrimary);
        name.setMaxLines(1);
        name.setEllipsize(TextUtils.TruncateAt.END);
        top.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (st.badge != null && !st.badge.isEmpty()) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = DriveUi.dp(c, 8);
            top.addView(DriveUi.chip(c, st.badge, Fuel.pinColor(st.role), Color.WHITE), blp);
        }
        card.addView(top);

        String det = st.detourMin <= 0 ? T.t("On the route")
                : "+" + st.detourMin + " min";
        String distAlong = T.f("at %1$s", RadarApi.distance((int) Math.max(0, st.along - searchAlong)));
        String estCost = st.cost > 0 ? " · ~" + amount(st.cost, st.cc) : "";
        TextView line = new TextView(c);
        line.setText(Fuel.price(st.price, st.cc) + "/L · " + distAlong + " · " + det + estCost);
        line.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        line.setTextColor(theme.textSecondary);
        line.setMaxLines(1);
        line.setEllipsize(TextUtils.TruncateAt.END);
        line.setPadding(0, DriveUi.dp(c, 3), 0, 0);
        card.addView(line);
        return card;
    }

    private static View buildActionRow(final Activity a, StopsEtaUi.ThemeTokens theme,
                                       List<Fuel.Station> remaining, Fuel.Station selected) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = DriveUi.dp(a, 10);
        row.setLayoutParams(rlp);

        boolean hasMoreLegs = selected != null && moreAfter(selected, remaining);
        String primaryLabel;
        if (hasMoreLegs) {
            int nextStep = pickedStations.size() + 1;
            int total = Math.max(nextStep + 1, totalLegs);
            primaryLabel = T.f("Select & next refuel (%1$d/%2$d)", nextStep, total);
        } else if (!pickedStations.isEmpty()) {
            primaryLabel = T.f("Add %1$d fuel stops", pickedStations.size() + 1);
        } else {
            primaryLabel = "+ " + T.t("Add fuel stop");
        }

        if (!pickedStations.isEmpty() && hasMoreLegs) {
            TextView done = smallPill(a, theme, T.f("Done (%1$d)", pickedStations.size()), theme.textPrimary, false);
            done.setMinimumHeight(DriveUi.dp(a, 46));
            done.setGravity(Gravity.CENTER);
            done.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    commitPickedStations();
                }
            });
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, DriveUi.dp(a, 46));
            dlp.rightMargin = DriveUi.dp(a, 8);
            row.addView(done, dlp);
        }

        TextView primary = primaryButton(a, theme, primaryLabel);
        primary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickSelectedAndAdvance(a);
            }
        });
        row.addView(primary, new LinearLayout.LayoutParams(0, DriveUi.dp(a, 46), 1f));
        return row;
    }

    private static void promptCustomRange(final Activity a) {
        try {
            boolean imperial = RadarApi.imperial();
            final EditText input = new EditText(a);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            input.setText(String.valueOf(imperial ? Math.round(activeRangeKm / 1.609344) : activeRangeKm));
            input.setSelectAllOnFocus(true);
            AlertDialog dlg = new AlertDialog.Builder(a, DriveUi.dialogTheme(a))
                    .setTitle(T.t("Range left"))
                    .setMessage(T.f("How far can the car still go before the tank is empty (%1$s)?", imperial ? "mi" : "km"))
                    .setView(DriveUi.wrapInput(a, input))
                    .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int which) {
                            int v = (int) Fuel.parseNumber(input.getText().toString());
                            if (RadarApi.imperial()) v = (int) Math.round(v * 1.609344);
                            setRange(a, sanitizeRangeKm(v, savedRangeKm()), 0);
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
            DriveUi.styleDialog(a, dlg);
        } catch (Throwable t) {
            Drive.log("fuel planner: custom range dialog failed " + t);
        }
    }

    private static TextView smallPill(Context c, StopsEtaUi.ThemeTokens theme, String label, int textColor, boolean filled) {
        TextView tv = new TextView(c);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(textColor);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(DriveUi.dp(c, 16));
        bg.setColor(filled ? theme.accent : theme.bgSurface);
        if (!filled && theme.needsBorder()) bg.setStroke(DriveUi.dp(c, 1), theme.stroke);
        tv.setBackground(bg);
        int h = DriveUi.dp(c, 12), v = DriveUi.dp(c, 6);
        tv.setPadding(h, v, h, v);
        return tv;
    }

    private static TextView primaryButton(Context c, StopsEtaUi.ThemeTokens theme, String label) {
        TextView tv = new TextView(c);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setTextColor(Color.WHITE);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(DriveUi.dp(c, 23));
        bg.setColor(theme.accent);
        tv.setBackground(bg);
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, DriveUi.dp(c, 46)));
        return tv;
    }

    private static LinearLayout.LayoutParams pillMarginLp(Context c, boolean addLeft) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, DriveUi.dp(c, 32));
        if (addLeft) lp.leftMargin = DriveUi.dp(c, 6);
        return lp;
    }

    private static int bottomInset(View decor) {
        try {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets == null) return 0;
            if (Build.VERSION.SDK_INT >= 30) {
                return insets.getInsets(WindowInsets.Type.systemBars()).bottom;
            }
            return insets.getSystemWindowInsetBottom();
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static void applyBottomInsetListener(final View target, final int baseBottomPx) {
        target.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int b = Build.VERSION.SDK_INT >= 30
                        ? insets.getInsets(WindowInsets.Type.systemBars()).bottom
                        : insets.getSystemWindowInsetBottom();
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                if (lp instanceof FrameLayout.LayoutParams) {
                    FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                    if (flp.bottomMargin != baseBottomPx + b) {
                        flp.bottomMargin = baseBottomPx + b;
                        v.setLayoutParams(flp);
                    }
                }
                return insets;
            }
        });
    }

    /** Keeps the sheet clear of the system bars; in landscape it takes the left half, the map stays visible. */
    private static void placeSheet(View sheet, WindowInsets insets) {
        Context c = sheet.getContext();
        boolean landscape = c.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        int left = 0, right = 0, bottom = 0;
        if (insets != null && Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            left = bars.left;
            right = bars.right;
            bottom = insets.getInsets(WindowInsets.Type.systemBars()).bottom;
        } else if (insets != null) {
            left = insets.getSystemWindowInsetLeft();
            right = insets.getSystemWindowInsetRight();
            bottom = insets.getSystemWindowInsetBottom();
        }
        int side = DriveUi.dp(c, 16);
        sheet.setPadding(side + left, DriveUi.dp(c, 8), side + (landscape ? 0 : right), DriveUi.dp(c, 14) + bottom);
        ViewGroup.LayoutParams lp = sheet.getLayoutParams();
        int width = landscape ? c.getResources().getDisplayMetrics().widthPixels / 2 : ViewGroup.LayoutParams.MATCH_PARENT;
        if (lp.width != width) {
            lp.width = width;
            sheet.setLayoutParams(lp);
        }
    }

    // endregion
}
