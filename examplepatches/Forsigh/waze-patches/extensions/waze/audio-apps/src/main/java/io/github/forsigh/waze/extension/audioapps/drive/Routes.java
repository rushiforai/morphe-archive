package io.github.forsigh.waze.extension.audioapps.drive;

import android.content.Context;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import io.github.forsigh.waze.extension.audioapps.radars.RadarApi;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/**
 * Waze's routing answers, read and ordered as they arrive ({@code RoutingResponse} constructor hook),
 * and injected natively into Waze's own 3-route selection cards ({@code AltRoutesV2} Compose badges
 * + {@code TripOverview} XML cards):
 *
 * <ul>
 *   <li>Always orders alternatives consistently when route comparison is enabled:
 *       <b>1. Fastest</b> (minimum duration), <b>2. Economic</b> (lowest total cost = real Waze toll
 *       + speed/jam-adjusted fuel consumption), <b>3. Pleasure</b> (highest road twistiness).</li>
 *   <li>Economic fuel model uses a WLTP/ADEME speed-efficiency curve (130 km/h aerodynamic drag
 *       +20%, 80-90 km/h sweet spot -12%, urban stop-and-go +25%) plus traffic-jam idling surcharge
 *       (0.8 L/h) and Waze CO2 tie-breaking.</li>
 *   <li>Injects native Waze Compose badges ({@code com.waze.ui.a.ad}) into {@code RouteCardState.k()}
 *       so badges wrap cleanly in Waze's native {@code FlowRow} with zero truncation.</li>
 * </ul>
 */
public final class Routes {
    /** Value of one hour of driving for balanced comparisons, in the route's currency. */
    static final double HOUR_VALUE = 12.0;
    private static final String CARD_TAG = "forsigh_route_badge";
    private static volatile Constructor<?> composeBadgeCtor;
    private static volatile boolean composeBadgeChecked;

    /** One alternative, as compared and ordered. */
    static final class Alt {
        long id;
        String uuid = "";
        String name = "";
        long seconds;
        long meters;
        long jamSeconds;
        long co2Grams;
        double toll = -1;
        String currency = "";
        double fuel = -1;
        double fuelLitres = -1;
        double effectiveL100 = -1;
        double ecoSavings; // positive when cheaper than fastest route
        double twist; // heading change per km, degrees
        boolean hasToll;
        /** False when Waze sent the route without its attributes (alternatives during a drive): toll unknown. */
        boolean tollKnown;
        int role; // 1 = Fastest, 2 = Economic, 3 = Pleasure, 0 = other
        // alternatives offered during a drive: the route being driven is not in the list, so no rank
        boolean duringDrive;
        int checks; // likely mobile police checks (Waze police alert with no fixed camera nearby)
        int radars; // fixed speed cameras along this alternative
        int jamsCount;
        int roadworks;
        int accidents;
        int closures;
        int hazards;
        List<Object> events = new ArrayList<>();
        final List<String> tags = new ArrayList<>();

        double cost() {
            return Math.max(0, toll) + Math.max(0, fuel);
        }
    }

    private static final Object LOCK = new Object();
    private static volatile List<Alt> last = new ArrayList<>();
    private static final HashMap<String, Alt> byUuid = new HashMap<>();

    private Routes() {
    }

    /**
     * Hook: {@code com.waze.modules.routing.ef.<init>(proto, routes, ...)}.
     * Analyses alternatives, orders them 1=Fastest, 2=Economic, 3=Pleasure, and returns the
     * reordered {@code routes} list when route comparison is enabled (otherwise returns original).
     */
    public static List<?> onResponseAndOrder(Object proto, List<?> routes) {
        try {
            if (proto == null) return routes;
            Object list = call(proto, "getAlternativeResponseList");
            if (!(list instanceof List) || ((List<?>) list).isEmpty()) {
                // Responses built from the native routing call (the trip overview) carry an empty
                // list: each route (ax) keeps its own alternative proto, returned by ax.B().
                List<Object> own = new ArrayList<>();
                if (routes != null) {
                    for (Object rx : routes) {
                        Object ss = call(rx, "B");
                        if (ss != null) own.add(ss);
                    }
                }
                list = own;
            }

            // Index decoded geometry from Waze's Route objects (ax) by altId
            HashMap<Long, List<?>> geomByAlt = new HashMap<>();
            HashMap<Long, Object> routeObjByAlt = new HashMap<>();
            if (routes != null) {
                for (Object rx : routes) {
                    long aid = asLong(call(rx, "a"), Long.MIN_VALUE);
                    if (aid != Long.MIN_VALUE) {
                        routeObjByAlt.put(aid, rx);
                        Object geom = call(rx, "u");
                        if (geom instanceof List && !((List<?>) geom).isEmpty()) {
                            geomByAlt.put(aid, (List<?>) geom);
                        }
                    }
                }
            }

            final List<Alt> alts = new ArrayList<>();
            // During a drive Waze lists only the other routes: "fastest" among them would be wrong.
            boolean duringDrive = Stops.navigating();
            boolean filterTopLevel = routes != null && !routeObjByAlt.isEmpty();
            for (Object ss : (List<?>) list) {
                if (filterTopLevel) {
                    long aid = asLong(call(ss, "getAltId"), Long.MIN_VALUE);
                    if (aid != Long.MIN_VALUE && !routeObjByAlt.containsKey(aid)) continue;
                }
                Alt a = read(ss, geomByAlt, routeObjByAlt);
                if (a != null) {
                    a.duringDrive = duringDrive;
                    alts.add(a);
                }
            }
            if (alts.isEmpty()) {
                Drive.log("routes: none readable of " + ((List<?>) list).size() + " alternatives, "
                        + (routes == null ? 0 : routes.size()) + " routes, ids " + routeObjByAlt.keySet()
                        + (((List<?>) list).isEmpty() ? "" : " first " + describe(((List<?>) list).get(0))));
                return routes;
            }

            boolean routesOn = DriveConfig.on(DriveConfig.ROUTES);
            int avoid = DriveConfig.num(DriveConfig.AVOID_CHECKS);
            final List<Alt> ordered = orderAndLabel(alts, routesOn, avoid);
            last = ordered;
            synchronized (byUuid) {
                if (byUuid.size() > 30) byUuid.clear();
                for (Alt a : ordered) {
                    if (a.uuid != null && !a.uuid.isEmpty()) byUuid.put(a.uuid, a);
                }
            }

            List<?> shown = routes;
            if (routesOn && !duringDrive && routes != null && routes.size() >= 2 && ordered.size() >= 2) {
                List<Object> reordered = new ArrayList<>(routes.size());
                java.util.HashSet<Long> added = new java.util.HashSet<>();
                for (Alt a : ordered) {
                    Object rx = routeObjByAlt.get(a.id);
                    if (rx != null && added.add(a.id)) reordered.add(rx);
                }
                for (Object rx : routes) {
                    long aid = asLong(call(rx, "a"), Long.MIN_VALUE);
                    if (!added.contains(aid)) reordered.add(rx);
                }
                if (reordered.size() == routes.size()) shown = reordered;
            }
            // the car notice describes Waze's first card as it will show (our order only when applied)
            long firstShownId = shown != null && !shown.isEmpty() ? asLong(call(shown.get(0), "a"), Long.MIN_VALUE) : Long.MIN_VALUE;
            final Alt first = wazeFirst(ordered, firstShownId);

            Drive.MAIN.post(new Runnable() {
                @Override
                public void run() {
                    Drive.guard("routes", new Runnable() {
                        @Override
                        public void run() {
                            Events.onRoutes(ordered);
                            StringBuilder log = new StringBuilder("routes:");
                            String noticeLine = null;
                            synchronized (LOCK) {
                                for (Alt a : ordered) {
                                    log.append(String.format(Locale.ROOT,
                                            " [#%d id=%d %s %ds %dm jam=%ds toll=%.2f fuel=%.2f(%.1fL/100) co2=%dg twist=%.0f chk=%d rad=%d %s]",
                                            a.role, a.id, a.name, a.seconds, a.meters, a.jamSeconds,
                                            a.toll, a.fuel, a.effectiveL100, a.co2Grams, a.twist,
                                            a.checks, a.radars, a.tags));
                                }
                                if (Drive.carUp() && ordered.size() >= 2
                                        && (DriveConfig.on(DriveConfig.ROUTES) || DriveConfig.num(DriveConfig.AVOID_CHECKS) > 0)) {
                                    noticeLine = line(first, true);
                                }
                            }
                            Drive.log(log.toString());
                            if (noticeLine != null) {
                                CarNotice.show(T.f("%1$d routes compared", ordered.size()), noticeLine, 8000);
                            }
                        }
                    });
                }
            });
            if (shown != routes) return shown;
        } catch (Throwable t) {
            Drive.log("routes: " + t);
        }
        return routes;
    }

    /** Backwards-compatible wrapper. */
    public static void onResponse(Object proto, Object routes) {
        onResponseAndOrder(proto, routes instanceof List ? (List<?>) routes : null);
    }

    /**
     * Hook: {@code com.waze.ui.a.bc.<init>(uuid, ..., viaName, badges, ...)} (Waze's Compose
     * AltRoutesV2 "Carte / Liste" screen). Runs once per card at construction time (zero Compose
     * recomposition churn) and prepends native Waze {@code com.waze.ui.a.ad} badge chips so our
     * route rank (1 Fastest, 2 Economic, 3 Pleasure), savings, and cost breakdown render natively
     * in Waze's wrapping {@code FlowRow} with zero text truncation.
     */
    public static List<?> decorateRouteCardBadgesInit(String uuid, String via, List<?> orig) {
        try {
            boolean routesOn = DriveConfig.on(DriveConfig.ROUTES);
            int avoid = DriveConfig.num(DriveConfig.AVOID_CHECKS);
            if (!routesOn && avoid <= 0) return orig;
            List<Alt> alts = last;
            if (alts.isEmpty()) return orig;
            List<String> existingLabels = new ArrayList<>();
            if (orig != null) {
                for (Object b : orig) {
                    Object lbl = call(b, "a");
                    String s = lbl instanceof String ? (String) lbl : (b == null ? "" : String.valueOf(b));
                    if (!s.isEmpty()) existingLabels.add(s);
                }
            }
            List<Object> extra = new ArrayList<>();
            Alt match;
            synchronized (LOCK) {
                refreshFuelAndLabels(alts, routesOn, avoid);
                match = matchByUuidOrVia(uuid, via, alts);
                if (match == null) {
                    Drive.log("routes badges: no match for uuid=" + uuid + " via=" + via);
                    return orig;
                }
                if (!alts.contains(match)) {
                    refreshFuelAndLabels(java.util.Collections.singletonList(match), routesOn, avoid);
                }
                if (!match.tags.isEmpty()) {
                    String tagLbl = join(match.tags);
                    if (!badgeAlreadyShown(tagLbl, via, existingLabels)) {
                        Object b = newComposeBadge(tagLbl);
                        if (b != null) extra.add(b);
                    }
                }
                if (routesOn) {
                    String costChip = costSummaryChip(match);
                    if (!costChip.isEmpty() && !badgeAlreadyShown(costChip, via, existingLabels)) {
                        Object b = newComposeBadge(costChip);
                        if (b != null) extra.add(b);
                    }
                    String incChip = incidentsChip(match);
                    if (!incChip.isEmpty() && !badgeAlreadyShown(incChip, via, existingLabels)) {
                        Object b = newComposeBadge(incChip);
                        if (b != null) extra.add(b);
                    }
                }
                if (avoid > 0 || (DriveConfig.on(DriveConfig.POLICE_CHECK) && match.checks > 0)) {
                    String chk = match.checks == 0 ? T.t("No checks") : T.n(match.checks, "1 check", "%1$d checks");
                    if (avoid == 2) chk += " · " + T.n(match.radars, "1 radar", "%1$d radars");
                    if (!match.tags.contains(chk) && !(match.checks == 0 && checksTagged(match.tags))
                            && !badgeAlreadyShown(chk, via, existingLabels)) {
                        Object b = newComposeBadge(chk);
                        if (b != null) extra.add(b);
                    }
                }
            }
            Drive.log("routes badges: #" + match.role + " via=" + via + " added=" + extra.size());
            if (extra.isEmpty()) return orig;

            List<Object> combined = new ArrayList<>(extra.size() + (orig == null ? 0 : orig.size()));
            combined.addAll(extra);
            if (orig != null) combined.addAll(orig);
            return combined;
        } catch (Throwable t) {
            Drive.log("routes badges err: " + t);
            return orig;
        }
    }

    private static Alt matchByUuidOrVia(String uuid, String via, List<Alt> alts) {
        String u = uuid == null ? "" : uuid.trim();
        if (!u.isEmpty()) {
            for (Alt a : alts) {
                if (u.equals(a.uuid)) return a;
            }
            synchronized (byUuid) {
                Alt cached = byUuid.get(u);
                if (cached != null) return cached;
            }
        }
        String v = via == null ? "" : via.trim();
        if (!v.isEmpty()) {
            for (Alt a : alts) {
                if (v.equalsIgnoreCase(a.name)) return a;
            }
            for (Alt a : alts) {
                if (a.name != null && a.name.length() >= 3 && v.contains(a.name)) return a;
            }
        }
        return null;
    }

    /** True when a badge text is already present in existing badges (bc.copy) or AA-decorated via. Pure. */
    static boolean badgeAlreadyShown(String label, String via, List<String> existingLabels) {
        if (label == null || label.isEmpty()) return true;
        if (via != null && via.contains(label)) return true;
        if (existingLabels != null) {
            for (String e : existingLabels) {
                if (label.equals(e)) return true;
            }
        }
        return false;
    }

    private static Object newComposeBadge(String label) {
        if (label == null || label.isEmpty()) return null;
        if (!composeBadgeChecked) {
            composeBadgeChecked = true;
            try {
                Class<?> c = Class.forName("com.waze.ui.a.ad");
                Constructor<?> ctor = c.getConstructor(String.class);
                ctor.setAccessible(true);
                composeBadgeCtor = ctor;
            } catch (Throwable t) {
                Drive.log("routes compose badge ctor: " + t);
            }
        }
        Constructor<?> ctor = composeBadgeCtor;
        if (ctor == null) return null;
        try {
            return ctor.newInstance(label);
        } catch (Throwable t) {
            return null;
        }
    }

    /** A total is shown only when it sums a known toll and a fuel cost. Pure. */
    static boolean showTotal(double toll, double fuel) {
        return toll > 0 && fuel > 0;
    }

    private static String costSummaryChip(Alt a) {
        StringBuilder sb = new StringBuilder();
        // a total only adds something with a known toll; without one it would just repeat the fuel
        if (showTotal(a.toll, a.fuel)) appendDot(sb, T.t("total") + " " + money(a.cost(), a.currency));
        if (a.fuel > 0) {
            appendDot(sb, T.t("fuel") + " ~" + money(a.fuel, a.currency));
        } else if (a.tollKnown && !a.hasToll && a.toll <= 0) {
            appendDot(sb, T.t("No toll"));
        }
        return sb.toString();
    }

    private static String incidentsChip(Alt a) {
        StringBuilder sb = new StringBuilder();
        long jamMin = Math.round(a.jamSeconds / 60.0);
        if (jamMin >= 2) appendDot(sb, T.f("%1$d min jam", (int) jamMin));
        if (a.roadworks > 0) appendDot(sb, T.n(a.roadworks, "1 roadwork", "%1$d roadworks"));
        if (a.accidents > 0) appendDot(sb, T.n(a.accidents, "1 accident", "%1$d accidents"));
        if (a.closures > 0) appendDot(sb, T.n(a.closures, "1 closure", "%1$d closures"));
        if (a.hazards > 0) appendDot(sb, T.n(a.hazards, "1 hazard", "%1$d hazards"));
        if (sb.length() == 0) return T.t("No incidents");
        return sb.toString();
    }

    private static final ThreadLocal<Object> PENDING_DESC_ROUTE = new ThreadLocal<>();
    /** Last logged AA description per route role: Waze asks for it many times a second. */
    private static final java.util.Map<Integer, String> LOGGED_DESC = new java.util.concurrent.ConcurrentHashMap<>();

    /** Hook: entry of {@code com.waze.modules.routing.ax.p()} before its lone register is overwritten. */
    public static void beginDescription(Object routeObj) {
        PENDING_DESC_ROUTE.set(routeObj);
    }

    /** Hook: return of {@code com.waze.modules.routing.ax.p()}. Pops the captured route and decorates. */
    public static String finishDescription(String orig) {
        Object routeObj = PENDING_DESC_ROUTE.get();
        PENDING_DESC_ROUTE.remove();
        return decorateDescription(routeObj, orig);
    }

    /**
     * Hook: {@code com.waze.modules.routing.ax.p()} (the route's "Via ..." description used in
     * Android Auto and legacy lists). Leaves {@code viaName} concise.
     */
    public static String decorateDescription(Object routeObj, String orig) {
        try {
            boolean routesOn = DriveConfig.on(DriveConfig.ROUTES);
            int avoid = DriveConfig.num(DriveConfig.AVOID_CHECKS);
            if ((!routesOn && avoid <= 0) || routeObj == null) return orig;
            List<Alt> alts = last;
            if (alts.isEmpty()) return orig;
            // Only append when Android Auto is active (phone uses native Compose badges / XML card)
            if (!Drive.carUp()) return orig;
            long id = asLong(call(routeObj, "a"), Long.MIN_VALUE);
            Object uuidObj = call(routeObj, "o");
            String out;
            int role;
            synchronized (LOCK) {
                refreshFuelAndLabels(alts, routesOn, avoid);
                Alt match = null;
                for (Alt a : alts) {
                    if (a.id == id) {
                        match = a;
                        break;
                    }
                }
                if (match == null) {
                    match = matchByUuidOrVia(uuidObj == null ? "" : String.valueOf(uuidObj), orig, alts);
                }
                if (match == null) return orig;
                role = match.role;
                out = formatVia(match, orig, routesOn, avoid);
            }
            if (!out.equals(LOGGED_DESC.put(role, out))) Drive.log("aa route desc: #" + role + " -> " + out);
            return out;
        } catch (Throwable t) {
            return orig;
        }
    }

    private static void refreshFuelAndLabels(List<Alt> alts, boolean routesOn, int avoid) {
        double price1 = Fuel.pricePerLitre();
        double l100 = DriveConfig.num(DriveConfig.FUEL_L100) / 10.0;
        for (Alt a : alts) {
            if (a.fuel < 0 && price1 > 0 && l100 > 0 && a.meters > 0) applyFuelModel(a, l100, price1);
        }
        // The roles stay as ordered: Waze's cards are already in that order, so a new rank number here
        // would no longer match the card's place. A #2 that turns out dearer just loses its tag.
        labelInPlace(alts, routesOn, avoid);
    }

    static String formatVia(Alt match, String orig, boolean routesOn, int avoid) {
        StringBuilder extra = new StringBuilder();
        if (!match.tags.isEmpty()) extra.append(join(match.tags));
        String details = cardDetails(match, routesOn, avoid);
        if (!details.isEmpty()) {
            if (extra.length() > 0) extra.append(" · ");
            extra.append(details);
        }
        if (extra.length() == 0) return orig;
        String base = orig == null ? "" : orig.trim();
        return base.isEmpty() ? extra.toString() : base + " · " + extra;
    }

    /**
     * Hook: end of {@code com.waze.tripoverview.mobile.ui.views.k.i(boolean, RoutePresent, long)}.
     * Injects native-styled route badges and cost breakdown directly into each Waze XML route card.
     */
    public static void decorateCard(View cardView, Object routePresent) {
        try {
            if (cardView == null || routePresent == null) return;
            ViewGroup alerts = findAlertsContainer(cardView);
            if (alerts == null) return;
            View existing = alerts.findViewWithTag(CARD_TAG);
            if (existing != null) alerts.removeView(existing);

            boolean routesOn = DriveConfig.on(DriveConfig.ROUTES);
            int avoid = DriveConfig.num(DriveConfig.AVOID_CHECKS);
            if (!routesOn && avoid <= 0) return;

            List<Alt> alts = last;
            if (alts.isEmpty()) return;
            long id = asLong(call(routePresent, "b"), Long.MIN_VALUE);
            long distM = asLong(call(routePresent, "a"), -1);
            List<String> tagsCopy;
            String details;
            synchronized (LOCK) {
                refreshFuelAndLabels(alts, routesOn, avoid);
                Alt match = null;
                for (Alt a : alts) {
                    if (a.id == id) {
                        match = a;
                        break;
                    }
                }
                if (match == null && distM > 0) {
                    long bestDiff = 500;
                    for (Alt a : alts) {
                        long d = Math.abs(a.meters - distM);
                        if (d < bestDiff) {
                            bestDiff = d;
                            match = a;
                        }
                    }
                }
                if (match == null) return;
                tagsCopy = new ArrayList<>(match.tags);
                details = cardDetails(match, routesOn, avoid);
            }

            Context c = cardView.getContext();
            LinearLayout box = new LinearLayout(c);
            box.setTag(CARD_TAG);
            box.setOrientation(LinearLayout.VERTICAL);

            if (!tagsCopy.isEmpty()) {
                LinearLayout chips = new LinearLayout(c);
                chips.setOrientation(LinearLayout.HORIZONTAL);
                chips.setGravity(Gravity.CENTER_VERTICAL);
                for (int i = 0; i < tagsCopy.size(); i++) {
                    String tag = tagsCopy.get(i);
                    TextView chip = DriveUi.chip(c, tag, tagColor(tag), Color.WHITE);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (i > 0) lp.leftMargin = DriveUi.dp(c, 6);
                    chips.addView(chip, lp);
                }
                box.addView(chips);
            }

            if (!details.isEmpty()) {
                TextView info = new TextView(c);
                info.setText(details);
                info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                info.setTextColor(DriveUi.textMuted(c));
                info.setPadding(0, tagsCopy.isEmpty() ? 0 : DriveUi.dp(c, 4), 0, 0);
                box.addView(info);
            }

            if (box.getChildCount() == 0) return;
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.topMargin = alerts.getChildCount() > 0 ? DriveUi.dp(c, 8) : DriveUi.dp(c, 4);
            alerts.addView(box, blp);
            alerts.setVisibility(View.VISIBLE);
        } catch (Throwable t) {
            Drive.log("routes card: " + t);
        }
    }

    private static ViewGroup findAlertsContainer(View root) {
        if (root.getClass().getSimpleName().contains("TripOverviewAlertsContainer") && root instanceof ViewGroup) {
            return (ViewGroup) root;
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                ViewGroup found = findAlertsContainer(vg.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static int tagColor(String tag) {
        if (tag.contains(T.t("Fastest"))) return 0xFF0077CC;
        if (tag.contains(T.t("Economic")) || tag.contains(T.t("Cheapest"))) return 0xFF2E7D32;
        if (tag.contains(T.t("Pleasure"))) return 0xFF7B1FA2;
        return 0xFF3949AB;
    }

    private static String cardDetails(Alt a, boolean routesOn, int avoid) {
        StringBuilder sb = new StringBuilder();
        if (routesOn) {
            String cost = costSummaryChip(a);
            if (!cost.isEmpty()) appendDot(sb, cost);
            String inc = incidentsChip(a);
            if (!inc.isEmpty()) appendDot(sb, inc);
        }
        if (avoid > 0 || (DriveConfig.on(DriveConfig.POLICE_CHECK) && a.checks > 0)) {
            appendDot(sb, T.n(a.checks, "1 check", "%1$d checks"));
        }
        if (avoid == 2) {
            appendDot(sb, T.n(a.radars, "1 radar", "%1$d radars"));
        }
        return sb.toString();
    }

    private static void appendDot(StringBuilder sb, String part) {
        if (part == null || part.isEmpty()) return;
        if (sb.length() > 0) sb.append(" · ");
        sb.append(part);
    }

    static List<Alt> last() {
        return last;
    }

    static void dismiss() {
    }

    private static Alt read(Object ss, HashMap<Long, List<?>> geomByAlt, HashMap<Long, Object> routeObjByAlt) {
        Alt a = new Alt();
        a.id = asLong(call(ss, "getAltId"), 0);
        Object uuid = call(ss, "getAlternativeRouteUuid");
        a.uuid = uuid == null ? "" : String.valueOf(uuid).trim();
        Object desc = call(ss, "getAltDescription");
        a.name = desc == null ? "" : String.valueOf(desc).trim();
        a.seconds = asLong(call(ss, "getTotalSeconds"), 0);
        a.meters = asLong(call(ss, "getTotalLength"), 0);
        a.co2Grams = asLong(call(ss, "getCarbonEmissionsGrams"), 0);
        Object rx = routeObjByAlt.get(a.id);
        if (rx != null && a.seconds <= 0 && a.meters <= 0) {
            // 5.29 trip overview: the route's proto comes without its totals; the Route (ax) holds
            // them: c() = length in metres, b() = duration as a Kotlin Duration, m() = CO2 grams.
            a.meters = asLong(call(rx, "c"), 0);
            a.seconds = durationSeconds(asLong(call(rx, "b"), 0));
            if (a.co2Grams <= 0) a.co2Grams = asLong(call(rx, "m"), 0);
        }
        if (a.seconds <= 0 && a.meters <= 0) return null;
        readToll(ss, a);
        Object attrs = call(ss, "getRouteAttrList");
        if (attrs instanceof List && !((List<?>) attrs).isEmpty()) a.tollKnown = true;
        if (a.toll > 0) a.tollKnown = true;
        if (attrs instanceof List) {
            for (Object attr : (List<?>) attrs) {
                if (attr != null && String.valueOf(attr).toUpperCase(Locale.ROOT).contains("TOLL")) a.hasToll = true;
            }
        }
        if (a.toll <= 0 && !a.hasToll) a.toll = 0;
        Object events = call(ss, "getEventOnRouteList");
        if (events instanceof List) a.events = new ArrayList<Object>((List<?>) events);
        if (a.events.isEmpty() && rx != null) a.events = routeEvents(rx);
        a.jamSeconds = countJamSeconds(a.events);
        Object pts = call(ss, "getRoutePointList");
        if (!(pts instanceof List) || ((List<?>) pts).isEmpty()) {
            List<?> decoded = geomByAlt.get(a.id);
            if (decoded != null) pts = decoded;
        }
        a.twist = twist(pts, a.meters);
        a.checks = countChecks(a.events);
        countIncidents(a);
        if (DriveConfig.num(DriveConfig.AVOID_CHECKS) == 2 || DriveConfig.on(DriveConfig.POLICE_CHECK)) {
            a.radars = countRadars(pts);
        }
        double price1 = Fuel.pricePerLitre();
        double l100 = DriveConfig.num(DriveConfig.FUEL_L100) / 10.0;
        if (price1 > 0 && l100 > 0 && a.meters > 0) {
            applyFuelModel(a, l100, price1);
        }
        return a;
    }

    /**
     * WLTP/ADEME-based speed consumption multiplier relative to the driver's mixed L/100 rating:
     * - Urban stop-and-go (<= 30 km/h): 1.25x (+25%)
     * - Peri-urban (50 km/h): 1.00x (baseline)
     * - National road (80 km/h): 0.88x (-12%, thermodynamic & aero sweet spot)
     * - Fast road (100 km/h): 0.96x
     * - Expressway (115 km/h): 1.08x
     * - Motorway (>= 130 km/h): 1.20x (+20%, quadratic aerodynamic drag)
     */
    static double speedConsumptionFactor(double kmh) {
        if (kmh <= 30.0) return 1.25;
        if (kmh <= 50.0) return lerp(30.0, 1.25, 50.0, 1.00, kmh);
        if (kmh <= 80.0) return lerp(50.0, 1.00, 80.0, 0.88, kmh);
        if (kmh <= 100.0) return lerp(80.0, 0.88, 100.0, 0.96, kmh);
        if (kmh <= 115.0) return lerp(100.0, 0.96, 115.0, 1.08, kmh);
        if (kmh <= 130.0) return lerp(115.0, 1.08, 130.0, 1.20, kmh);
        return 1.20 + Math.min(0.25, (kmh - 130.0) * 0.008);
    }

    private static double lerp(double x0, double y0, double x1, double y1, double x) {
        return y0 + (y1 - y0) * ((x - x0) / (x1 - x0));
    }

    /**
     * Estimates fuel litres for a route using distance, free-flow speed efficiency curve, and
     * traffic-jam idling/stop-and-go surcharge (0.8 L/h). Pure method for unit testing.
     */
    static double estimateFuelLitres(long meters, long seconds, long jamSeconds, double baseL100) {
        if (meters <= 0 || baseL100 <= 0) return 0;
        double km = meters / 1000.0;
        long movingSecs = Math.max(1L, seconds - Math.min(seconds / 2, Math.max(0L, jamSeconds)));
        double avgKmh = seconds > 0 ? Math.max(20.0, Math.min(145.0, km / (movingSecs / 3600.0))) : 75.0;
        double factor = speedConsumptionFactor(avgKmh);
        double cruiseLitres = km * (baseL100 / 100.0) * factor;
        double jamExtra = Math.max(0L, jamSeconds) / 3600.0 * 0.8;
        return cruiseLitres + jamExtra;
    }

    private static void applyFuelModel(Alt a, double baseL100, double pricePerLitre) {
        double litres = estimateFuelLitres(a.meters, a.seconds, a.jamSeconds, baseL100);
        a.fuelLitres = litres;
        a.effectiveL100 = a.meters > 0 ? (litres / (a.meters / 1000.0) * 100.0) : baseL100;
        a.fuel = litres * pricePerLitre;
    }

    /** Reads toll price & currency from Waze 5.29's TollPriceInfo first, falling back to legacy fields. Pure. */
    static void readToll(Object ss, Alt a) {
        if (ss == null || a == null) return;
        if (Boolean.TRUE.equals(call(ss, "hasTollPriceInfo"))) {
            Object info = call(ss, "getTollPriceInfo");
            if (info != null) {
                if (Boolean.TRUE.equals(call(info, "hasTollPrice"))) {
                    Object p = call(info, "getTollPrice");
                    if (p instanceof Number) a.toll = ((Number) p).doubleValue();
                }
                if (Boolean.TRUE.equals(call(info, "hasTollPriceCurrencyCode"))) {
                    Object c = call(info, "getTollPriceCurrencyCode");
                    if (c != null) a.currency = String.valueOf(c);
                }
            }
        }
        if (a.toll < 0) {
            Object has = call(ss, "hasTollPrice");
            Object price = call(ss, "getTollPrice");
            if (Boolean.TRUE.equals(has) && price instanceof Number) a.toll = ((Number) price).doubleValue();
        }
        if (a.currency == null || a.currency.isEmpty()) {
            Object cur = call(ss, "getCurrency");
            a.currency = cur == null ? "" : String.valueOf(cur);
        }
    }

    /**
     * A slowdown with Waze's measured length, time and delay: TRAFFIC_INFO. A driver's JAM report has
     * none of them (all 0), so it counts only as a report. Pure.
     */
    static boolean isTraffic(String type) {
        return type != null && (type.contains("TRAFFIC_INFO") || type.contains("JAM"));
    }

    private static long countJamSeconds(List<Object> events) {
        if (events == null || events.isEmpty()) return 0;
        long total = 0;
        for (Object ev : events) {
            Object type = call(ev, "getAlertType");
            String t = type == null ? "" : String.valueOf(type).toUpperCase(Locale.ROOT);
            if (!isTraffic(t)) continue;
            long d = asLong(call(ev, "getDelaySeconds"), 0);
            if (d <= 0) d = asLong(call(ev, "getDuration"), 0);
            if (d > 0 && d < 18_000) total += d;
        }
        return total;
    }

    /** Reads {lat, lon} from either proto RoutePoint (getLatTimes1000000) or Waze Coord (a/b). */
    private static double[] readCoord(Object pt) {
        if (pt == null) return null;
        Object la = call(pt, "getLatTimes1000000");
        if (la instanceof Number) {
            long laV = ((Number) la).longValue();
            long loV = asLong(call(pt, "getLonTimes1000000"), 0);
            if (laV == 0 && loV == 0) return null;
            return new double[] {laV / 1e6, loV / 1e6};
        }
        Object da = call(pt, "a");
        Object db = call(pt, "b");
        if (da instanceof Number && db instanceof Number) {
            double lat = ((Number) da).doubleValue();
            double lon = ((Number) db).doubleValue();
            if (lat == 0 && lon == 0) return null;
            return new double[] {lat, lon};
        }
        return null;
    }

    /** Degrees of heading change per km over the route's points (0 when there are none). */
    static double twist(Object points, long meters) {
        if (!(points instanceof List) || meters <= 0) return 0;
        List<?> pts = (List<?>) points;
        if (pts.size() < 3) return 0;
        double total = 0, prevB = Double.NaN;
        double pLat = Double.NaN, pLon = Double.NaN;
        for (Object pt : pts) {
            double[] c = readCoord(pt);
            if (c == null) continue;
            double lat = c[0], lon = c[1];
            if (!Double.isNaN(pLat)) {
                double dx = (lon - pLon) * Math.cos(Math.toRadians(lat)), dy = lat - pLat;
                if (Math.abs(dx) + Math.abs(dy) > 1e-5) { // ~1 m: skip repeated points
                    double b = Math.toDegrees(Math.atan2(dx, dy));
                    if (!Double.isNaN(prevB)) {
                        double d = Math.abs(((b - prevB) % 360 + 540) % 360 - 180);
                        if (d < 150) total += d; // a U-turn point is not a bend
                    }
                    prevB = b;
                }
            }
            pLat = lat;
            pLon = lon;
        }
        return total / (meters / 1000.0);
    }

    /** True for Waze 5.29 road/turn/lane closure alert types. Pure. */
    static boolean isClosureAlert(String upperType) {
        return upperType != null && (upperType.contains("CLOSED") || upperType.contains("CLOSURE"));
    }

    /** Reads {latE6, lonE6} from getLocation(), falling back to getPosStart() when (0,0) default instance. Pure. */
    static long[] eventCoordE6(Object ev) {
        if (ev == null) return null;
        Object loc = call(ev, "getLocation");
        long la = loc == null ? 0 : asLong(call(loc, "getLatTimes1000000"), 0);
        long lo = loc == null ? 0 : asLong(call(loc, "getLonTimes1000000"), 0);
        if (la == 0 && lo == 0) {
            Object pos = call(ev, "getPosStart");
            la = pos == null ? 0 : asLong(call(pos, "getLatTimes1000000"), 0);
            lo = pos == null ? 0 : asLong(call(pos, "getLonTimes1000000"), 0);
        }
        return (la == 0 && lo == 0) ? null : new long[] {la, lo};
    }

    /** Counts jams, roadworks, accidents, closures and hazards along an alternative. */
    static void countIncidents(Alt a) {
        if (a == null || a.events == null || a.events.isEmpty()) return;
        java.util.HashSet<Long> seen = new java.util.HashSet<>();
        for (Object ev : a.events) {
            Object type = call(ev, "getAlertType");
            String t = type == null ? "" : String.valueOf(type).toUpperCase(Locale.ROOT);
            if (t.isEmpty() || t.contains("POLICE")) continue;
            long id = asLong(call(ev, "getAlertId"), 0);
            long[] c = eventCoordE6(ev);
            long key = id != 0 ? id : (c != null ? c[0] * 31L + c[1] : System.identityHashCode(ev));
            if (!seen.add(key)) continue;
            if (t.contains("JAM")) a.jamsCount++;
            else if (t.contains("CONSTRUCTION") || t.contains("ROADWORK")) a.roadworks++;
            else if (t.contains("ACCIDENT")) a.accidents++;
            else if (isClosureAlert(t)) a.closures++;
            else if (t.contains("HAZARD")) a.hazards++;
        }
    }

    /** Counts Waze police reports on an alternative that have no known fixed camera nearby. */
    static int countChecks(List<Object> events) {
        if (events == null || events.isEmpty()) return 0;
        java.util.HashSet<Long> seen = new java.util.HashSet<>();
        int count = 0;
        for (Object ev : events) {
            Object type = call(ev, "getAlertType");
            String t = type == null ? "" : String.valueOf(type).toUpperCase(Locale.ROOT);
            if (!t.contains("POLICE")) continue;
            long[] c = eventCoordE6(ev);
            if (c == null) continue;
            long la = c[0], lo = c[1];
            long id = asLong(call(ev, "getAlertId"), 0);
            long key = id != 0 ? id : la * 31L + lo;
            if (!seen.add(key)) continue;
            if (!RadarApi.hasCameraNear(la / 1e6, lo / 1e6, Events.FIXED_CAM_MATCH_M)) count++;
        }
        return count;
    }

    /** Counts unique known fixed cameras within 60 m of sampled points along an alternative. */
    private static int countRadars(Object points) {
        if (!(points instanceof List)) return 0;
        List<?> pts = (List<?>) points;
        if (pts.size() < 2) return 0;
        java.util.HashSet<Long> cams = new java.util.HashSet<>();
        double lastLat = Double.NaN, lastLon = Double.NaN;
        for (Object pt : pts) {
            double[] c = readCoord(pt);
            if (c == null) continue;
            double lat = c[0], lon = c[1];
            if (!Double.isNaN(lastLat)) {
                double dy = (lat - lastLat) * 110_574.0;
                double dx = (lon - lastLon) * 111_320.0 * Math.cos(Math.toRadians(lat));
                if (dx * dx + dy * dy < 150.0 * 150.0) continue;
            }
            lastLat = lat;
            lastLon = lon;
            long k = RadarApi.nearestCameraKey(lat, lon, 60);
            if (k != 0L) cams.add(k);
        }
        return cams.size();
    }

    /**
     * Orders alternatives strictly into:
     * 1. Fastest (minimum duration),
     * 2. Economic (lowest total cost = toll + speed/jam-adjusted fuel, CO2 tie-break),
     * 3. Pleasure (highest twistiness deg/km among remaining),
     * then any extra routes. Assigns clear numbered badges.
     */
    static List<Alt> orderAndLabel(List<Alt> input, int avoidMode) {
        return orderAndLabel(input, true, avoidMode);
    }

    static List<Alt> orderAndLabel(List<Alt> input, boolean routesOn, int avoidMode) {
        List<Alt> pool = new ArrayList<>(input);
        List<Alt> out = new ArrayList<>(pool.size());
        if (pool.isEmpty()) return out;

        // 1. Fastest
        Alt fast = null;
        for (Alt a : pool) {
            if (fast == null || a.seconds < fast.seconds
                    || (a.seconds == fast.seconds && a.cost() < fast.cost())) {
                fast = a;
            }
        }
        if (fast != null) {
            fast.role = 1;
            out.add(fast);
            pool.remove(fast);
        }

        // 2. Economic (cheapest total cost among remaining; CO2 & duration tie-break)
        if (!pool.isEmpty()) {
            Alt eco = null;
            for (Alt a : pool) {
                if (eco == null || isMoreEconomic(a, eco)) eco = a;
            }
            if (eco != null) {
                eco.role = 2;
                out.add(eco);
                pool.remove(eco);
            }
        }

        // 3. Pleasure (most twisty among remaining; fallback to longest scenic/non-highway)
        if (!pool.isEmpty()) {
            Alt fun = null;
            for (Alt a : pool) {
                if (fun == null || a.twist > fun.twist + 0.5
                        || (Math.abs(a.twist - fun.twist) <= 0.5 && a.seconds < fun.seconds)) {
                    fun = a;
                }
            }
            if (fun != null) {
                fun.role = 3;
                out.add(fun);
                pool.remove(fun);
            }
        }

        // Any 4th+ routes
        for (Alt rest : pool) {
            rest.role = 0;
            out.add(rest);
        }

        labelInPlace(out, routesOn, avoidMode);
        return out;
    }

    private static boolean isMoreEconomic(Alt a, Alt b) {
        if (Math.abs(a.cost() - b.cost()) > 0.05) return a.cost() < b.cost();
        if (a.co2Grams > 0 && b.co2Grams > 0 && a.co2Grams != b.co2Grams) return a.co2Grams < b.co2Grams;
        return a.seconds < b.seconds;
    }

    /** Backwards-compatible label entry point (also used by unit tests). */
    static void label(List<Alt> alts) {
        label(alts, 0);
    }

    static void label(List<Alt> alts, int avoidMode) {
        List<Alt> ordered = orderAndLabel(alts, avoidMode);
        alts.clear();
        alts.addAll(ordered);
    }

    private static void labelInPlace(List<Alt> alts, boolean routesOn, int avoidMode) {
        if (alts.isEmpty()) return;
        Alt fast = alts.get(0);
        for (Alt a : alts) {
            a.tags.clear();
            a.ecoSavings = fast.cost() - a.cost();
            if (!routesOn || a.duringDrive) continue;
            if (a.role == 1) {
                a.tags.add("1 · " + T.t("Fastest"));
            } else if (a.role == 2) {
                // only a route that really costs less than the fastest is called economic
                if (a.ecoSavings < 0.05) continue;
                String lbl = "2 · " + T.t("Economic");
                if (a.ecoSavings >= 0.50) {
                    lbl += " (-" + money(a.ecoSavings, a.currency) + ")";
                }
                a.tags.add(lbl);
            } else if (a.role == 3) {
                a.tags.add("3 · " + T.t("Pleasure"));
            }
        }
        if (avoidMode > 0 && alts.size() >= 2) {
            Alt clean = null;
            int minScore = Integer.MAX_VALUE, maxScore = -1;
            for (Alt a : alts) {
                int score = avoidMode == 2 ? (a.checks + a.radars) : a.checks;
                if (score > maxScore) maxScore = score;
                if (score < minScore || (score == minScore && clean != null
                        && (a.checks < clean.checks || (a.checks == clean.checks && a.seconds < clean.seconds)))) {
                    minScore = score;
                    clean = a;
                }
            }
            if (clean != null && maxScore > minScore) {
                if (minScore == 0) {
                    clean.tags.add(avoidMode == 2 ? T.t("No checks or radars") : T.t("No checks"));
                } else {
                    clean.tags.add(T.t("Fewest checks"));
                }
            }
        }
    }

    /** "2 h 05 · 212 km · toll 18.40 € · fuel 22.10 € · 40.50 €". */
    static String line(Alt a, boolean withTags) {
        StringBuilder sb = new StringBuilder();
        sb.append(duration(a.seconds)).append(" · ").append(RadarApi.distance((int) a.meters));
        if (a.toll > 0) sb.append(" · ").append(T.t("toll")).append(' ').append(money(a.toll, a.currency));
        else if (a.hasToll) sb.append(" · ").append(T.t("toll"));
        if (a.fuel > 0) sb.append(" · ").append(T.t("fuel")).append(' ').append(money(a.fuel, a.currency));
        if (showTotal(a.toll, a.fuel)) sb.append(" · ").append(T.t("total")).append(' ').append(money(a.cost(), a.currency));
        int avoid = DriveConfig.num(DriveConfig.AVOID_CHECKS);
        if (avoid > 0 || (DriveConfig.on(DriveConfig.POLICE_CHECK) && a.checks > 0)) {
            sb.append(" · ").append(T.n(a.checks, "1 check", "%1$d checks"));
        }
        if (avoid == 2) {
            sb.append(" · ").append(T.n(a.radars, "1 radar", "%1$d radars"));
        }
        if (withTags && !a.tags.isEmpty()) sb.append("  ").append(join(a.tags));
        return sb.toString();
    }

    static String duration(long seconds) {
        long m = Math.round(seconds / 60.0);
        return m >= 60 ? String.format(Locale.ROOT, "%d h %02d", m / 60, m % 60) : m + " min";
    }

    static String money(double value, String currency) {
        String cur = currency == null || currency.isEmpty() ? Fuel.currency() : currency;
        String symbol = "EUR".equalsIgnoreCase(cur) ? "€" : "GBP".equalsIgnoreCase(cur) ? "£"
                : "USD".equalsIgnoreCase(cur) ? "$" : cur;
        return T.decimal(String.format(Locale.ROOT, "%.2f %s", value, symbol).trim());
    }

    /** The ranked route that Waze shows first (by its alternative id), else the first ranked one. Pure. */
    static Alt wazeFirst(List<Alt> ordered, long firstShownId) {
        for (Alt a : ordered) {
            if (a.id == firstShownId) return a;
        }
        return ordered.get(0);
    }

    /** True when a tag already says the route has no checks, so a 'No checks' count badge would repeat it. Pure. */
    static boolean checksTagged(List<String> tags) {
        return tags.contains(T.t("No checks")) || tags.contains(T.t("No checks or radars"));
    }

    private static String join(List<String> tags) {
        StringBuilder sb = new StringBuilder();
        for (String t : tags) sb.append(sb.length() == 0 ? "" : " · ").append(t);
        return sb.toString();
    }

    /**
     * The reports on a Route (ax) whose proto came without them (5.29 trip overview). The Route keeps
     * them as {@code EventOnRoute} data objects with obfuscated getters, so they are read from their
     * {@code toString()} (stable: Kotlin data class names) into {@link RouteEvent}s.
     */
    private static List<Object> routeEvents(Object rx) {
        List<Object> out = new ArrayList<>();
        for (String getter : new String[] {"t", "s", "v", "w", "x", "y", "z"}) {
            Object v = call(rx, getter);
            if (!(v instanceof List) || ((List<?>) v).isEmpty()) continue;
            Object first = ((List<?>) v).get(0);
            if (first == null || !String.valueOf(first).startsWith("EventOnRoute(")) continue;
            for (Object ev : (List<?>) v) {
                RouteEvent re = ev == null ? null : RouteEvent.parse(String.valueOf(ev));
                if (re != null) out.add(re);
            }
            break;
        }
        return out;
    }

    /** A report on a route, read from Waze's {@code EventOnRoute} text; same getters as the proto. */
    public static final class RouteEvent {
        private static final java.util.regex.Pattern LOC =
                java.util.regex.Pattern.compile("location=(-?[0-9.E]+),(-?[0-9.E]+)");

        final String type;
        final long id, delay, secs, len;
        final Loc loc;

        private RouteEvent(String type, long id, long delay, long secs, long len, Loc loc) {
            this.type = type;
            this.id = id;
            this.delay = delay;
            this.secs = secs;
            this.len = len;
            this.loc = loc;
        }

        /** Null when {@code text} is not an {@code EventOnRoute(...)}. Pure. */
        public static RouteEvent parse(String text) {
            if (text == null || !text.startsWith("EventOnRoute(")) return null;
            Loc loc = null;
            java.util.regex.Matcher m = LOC.matcher(text);
            if (m.find()) {
                try {
                    long la = Math.round(Double.parseDouble(m.group(1)) * 1e6);
                    long lo = Math.round(Double.parseDouble(m.group(2)) * 1e6);
                    if (la != 0 || lo != 0) loc = new Loc(la, lo);
                } catch (NumberFormatException ignored) {
                }
            }
            return new RouteEvent(field(text, "alertType"), num(text, "id"), num(text, "delaySeconds"),
                    num(text, "totalTimeSeconds"), num(text, "totalLengthMeters"), loc);
        }

        private static String field(String text, String name) {
            int at = text.startsWith(name + "=", 13) ? 13 : text.indexOf(", " + name + "=");
            if (at < 0) return "";
            int from = text.indexOf('=', at) + 1;
            int end = from;
            while (end < text.length() && text.charAt(end) != ',' && text.charAt(end) != ')') end++;
            String v = text.substring(from, end).trim();
            return "null".equals(v) ? "" : v;
        }

        private static long num(String text, String name) {
            try {
                String v = field(text, name);
                return v.isEmpty() ? 0 : Long.parseLong(v);
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        public String getAlertType() {
            return type;
        }

        public long getAlertId() {
            return id;
        }

        public long getDelaySeconds() {
            return delay;
        }

        public long getTotalTimeSeconds() {
            return secs;
        }

        public long getTotalLengthMeters() {
            return len;
        }

        public Loc getLocation() {
            return loc;
        }
    }

    /** A point in the proto's E6 form. */
    public static final class Loc {
        final long lat, lon;

        Loc(long lat, long lon) {
            this.lat = lat;
            this.lon = lon;
        }

        public long getLatTimes1000000() {
            return lat;
        }

        public long getLonTimes1000000() {
            return lon;
        }
    }

    /**
     * Seconds in a Kotlin {@code Duration}'s raw long: the low bit tells the unit (0 = nanoseconds,
     * 1 = milliseconds), the rest is the value.
     */
    public static long durationSeconds(long raw) {
        if (raw <= 0) return 0;
        long v = raw >> 1;
        return (raw & 1) == 0 ? v / 1_000_000_000L : v / 1_000L;
    }

    /** Diagnostics for an alternative that could not be read. */
    private static String describe(Object ss) {
        if (ss == null) return "null";
        return ss.getClass().getName() + " alt=" + call(ss, "getAltId") + " s=" + call(ss, "getTotalSeconds")
                + " m=" + call(ss, "getTotalLength");
    }

    static Object call(Object target, String name) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable t) {
            return null;
        }
    }

    static long asLong(Object v, long fallback) {
        return v instanceof Number ? ((Number) v).longValue() : fallback;
    }
}
