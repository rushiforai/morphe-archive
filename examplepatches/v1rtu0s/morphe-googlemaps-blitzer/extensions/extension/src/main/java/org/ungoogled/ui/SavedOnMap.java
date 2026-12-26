package org.ungoogled.ui;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The places kept on the phone, on Maps' own map (issue #36). Signed in, Maps draws the account's
 * personal places through one label generator: Home and Work, labels, and each saved place with
 * its list's icon -- a heart for Favorites, a flag for Want to go, a suitcase for Travel plans, a
 * star for Starred places, a pin for any other list. The patch routes that generator's place list
 * through withLocal(), so Local saved is drawn the same way, among the map's own labels, and asks
 * it to draw again whenever Local saved changes. A list set to "Hide on map" is left out.
 *
 * The speed cameras', Flock cameras' and Waze alerts' pins go the same way, in microG Maps too
 * (issue #55) -- where the account's own places are Maps' to draw, so Local saved's copies of them
 * are not added there.
 *
 * Upgraded in v7 with aggressive reference-stable instance caching for listInfo() and item(),
 * coalesced redraws, and multi-generator tracking + Navigation mode persistence so GL map icons
 * stay visible directly on the road throughout Turn-by-Turn Navigation.
 */
public final class SavedOnMap {
    private SavedOnMap() {}

    private static final int NONE = 0, HOME = 1, WORK = 2, LABEL = 3;
    private static final int MAX_CACHED_ITEMS = 8192;
    private static final int MAX_GENERATORS = 12;
    private static final int FAILSAFE_MISS_THRESHOLD = 3;
    private static final long[] POST_TRANSITION_DELAYS_MS = {150L, 550L, 1_400L};

    private static final List<WeakReference<Object>> generators = new ArrayList<>(6);
    /** Our synthetic places per generator instance: taken out before the next ones go in. */
    private static final Map<Object, Set<Object>> oursByGenerator = new WeakHashMap<>();
    /** Generators Maps wants hidden for a route (Directions / Navigation), kept shown for warning pins. */
    private static final Set<Object> routeOnly = Collections.newSetFromMap(new WeakHashMap<Object, Boolean>());
    /** Generators currently turned on (to avoid redundant redraws while visible() keeps them on). */
    private static final Set<Object> generatorsOn = Collections.newSetFromMap(new WeakHashMap<Object, Boolean>());
    /** Each generator's own Maps places (stripped of ours), restored by placesFor() when the route closes. */
    private static final Map<Object, Object> mapsPlaces = new WeakHashMap<>();
    private static final Map<String, Object> cachedListInfos = new HashMap<>();
    private static final Map<String, Object> cachedItems = new HashMap<>();
    private static final Map<Object, String> listInfoToKey = new IdentityHashMap<>();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final RedrawRunnable REDRAW_RUNNABLE = new RedrawRunnable();
    private static final VerifyRunnable VERIFY_RUNNABLE = new VerifyRunnable();
    private static volatile boolean refreshPending;
    private static volatile long lastDisabledShownRefreshElapsed;
    private static volatile long withLocalInjectSeq;
    private static volatile long lastRedrawWithoutInjectElapsed;
    private static volatile boolean waitingForInjectAfterHeal;
    private static volatile long healWaitSinceSeq;
    private static volatile long healWaitStartedElapsed;
    private static volatile int consecutiveHealMisses;
    private static volatile int missingGeneratorTicks;
    private static volatile boolean nativeFailsafeEngaged;
    private static volatile int postTransitionStep;

    private static final class RedrawRunnable implements Runnable {
        @Override
        public void run() {
            refreshPending = false;
            boolean expectPins = hasExpectableMapPins();
            long beforeSeq = withLocalInjectSeq;
            List<Object> live = liveGenerators();
            boolean attempted = false;
            for (int i = 0; i < live.size(); i++) {
                Object labels = live.get(i);
                if (labels == null) continue;
                attempted = true;
                try {
                    redraw(labels);
                } catch (Throwable t) {
                    android.util.Log.w("UA", "saved places on the map", t);
                }
            }
            if (expectPins && attempted && withLocalInjectSeq == beforeSeq) {
                lastRedrawWithoutInjectElapsed = SystemClock.elapsedRealtime();
            } else if (withLocalInjectSeq != beforeSeq) {
                lastRedrawWithoutInjectElapsed = 0L;
            }
        }
    }

    private static final class VerifyRunnable implements Runnable {
        @Override
        public void run() {
            runSafetyWatchdog();
            int next = postTransitionStep + 1;
            if (next < POST_TRANSITION_DELAYS_MS.length) {
                postTransitionStep = next;
                main.removeCallbacks(VERIFY_RUNNABLE);
                main.postDelayed(VERIFY_RUNNABLE, POST_TRANSITION_DELAYS_MS[next]);
            }
        }
    }

    private static boolean trackGenerator(Object labels) {
        if (labels == null) return false;
        synchronized (oursByGenerator) {
            boolean found = false;
            Iterator<WeakReference<Object>> it = generators.iterator();
            while (it.hasNext()) {
                Object g = it.next().get();
                if (g == null) {
                    it.remove();
                } else if (g == labels) {
                    found = true;
                    it.remove();
                }
            }
            if (!found && generators.size() >= MAX_GENERATORS) {
                int evictIdx = -1;
                synchronized (routeOnly) {
                    for (int i = 0; i < generators.size(); i++) {
                        Object cand = generators.get(i).get();
                        Set<Object> ours = cand != null ? oursByGenerator.get(cand) : null;
                        boolean active = cand != null && (generatorsOn.contains(cand) || (ours != null && !ours.isEmpty()));
                        if (!active) {
                            evictIdx = i;
                            break;
                        }
                    }
                }
                if (evictIdx < 0) {
                    evictIdx = 0;
                }
                generators.remove(evictIdx);
            }
            generators.add(new WeakReference<>(labels));
            return !found;
        }
    }

    private static List<Object> liveGenerators() {
        synchronized (oursByGenerator) {
            List<Object> out = new ArrayList<>(generators.size());
            Iterator<WeakReference<Object>> it = generators.iterator();
            while (it.hasNext()) {
                Object g = it.next().get();
                if (g == null) {
                    it.remove();
                } else if (!out.contains(g)) {
                    out.add(g);
                }
            }
            return out;
        }
    }

    private static boolean hasLiveGenerator() {
        synchronized (oursByGenerator) {
            Iterator<WeakReference<Object>> it = generators.iterator();
            while (it.hasNext()) {
                if (it.next().get() != null) return true;
                it.remove();
            }
            return false;
        }
    }

    private static Set<Object> oursSetFor(Object labels) {
        Set<Object> set = oursByGenerator.get(labels);
        if (set == null) {
            set = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
            oursByGenerator.put(labels, set);
        }
        return set;
    }

    private static boolean isOursEmpty(Object labels) {
        synchronized (oursByGenerator) {
            Set<Object> set = oursByGenerator.get(labels);
            return set == null || set.isEmpty();
        }
    }

    private static boolean isNavActiveNow() {
        return MobileSpeedCameras.isNavigating()
                || (Shapes.speedCamerasPatched() && SpeedCameras.navigatingNow())
                || (Shapes.navCamAt > 0L && (SystemClock.uptimeMillis() - Shapes.navCamAt) < 10_000L);
    }

    private static boolean isRoutePreviewActiveNow() {
        return Steer.sessionOpen() || isRouteDrawn();
    }

    /** True whenever Google Maps' own route-visibility toggle has marked a route as drawn. */
    static boolean isRouteDrawn() {
        synchronized (routeOnly) {
            return !routeOnly.isEmpty();
        }
    }

    /** Clears Maps route-drawn tracking when transitioning back to the main browse map. */
    static boolean clearRouteDrawn() {
        boolean changed;
        synchronized (routeOnly) {
            changed = !routeOnly.isEmpty();
            routeOnly.clear();
        }
        if (changed) {
            refresh();
            schedulePostTransitionVerify();
        }
        return changed;
    }

    private static boolean hasExpectableMapPins() {
        return keepGeneratorEnabledOnRoute()
                && Shapes.mobileSpeedCamerasPatched()
                && !MobileSpeedCameras.isRealNavPinOverlayActive()
                && MobileSpeedCameras.hasAnyActiveMapCameras();
    }

    /** True when native pin recovery repeatedly failed so the overlay renderer must step in as a failsafe. */
    static boolean isNativePinsFailsafeActive() {
        return nativeFailsafeEngaged
                && keepGeneratorEnabledOnRoute()
                && Shapes.mobileSpeedCamerasPatched()
                && !MobileSpeedCameras.useOverlayMarkers();
    }

    /** Schedules a short multi-step verification burst after exiting directions/transit/route views. */
    static void schedulePostTransitionVerify() {
        if (!keepGeneratorEnabledOnRoute()) return;
        postTransitionStep = 0;
        main.removeCallbacks(VERIFY_RUNNABLE);
        main.postDelayed(VERIFY_RUNNABLE, POST_TRANSITION_DELAYS_MS[0]);
    }

    /** Clears watchdog counters between JVM unit tests. */
    static void resetWatchdogForTest() {
        main.removeCallbacks(VERIFY_RUNNABLE);
        withLocalInjectSeq = 0L;
        lastRedrawWithoutInjectElapsed = 0L;
        waitingForInjectAfterHeal = false;
        healWaitSinceSeq = 0L;
        healWaitStartedElapsed = 0L;
        consecutiveHealMisses = 0;
        missingGeneratorTicks = 0;
        nativeFailsafeEngaged = false;
        postTransitionStep = 0;
        lastDisabledShownRefreshElapsed = 0L;
    }

    /**
     * Multi-layer safety watchdog: heals disabled, empty, or stale native label generators, and
     * automatically engages the self-hosted overlay failsafe if Google Maps stops calling withLocal().
     */
    static void runSafetyWatchdog() {
        if (!hasExpectableMapPins()) {
            consecutiveHealMisses = 0;
            missingGeneratorTicks = 0;
            waitingForInjectAfterHeal = false;
            lastRedrawWithoutInjectElapsed = 0L;
            nativeFailsafeEngaged = false;
            return;
        }
        long now = SystemClock.elapsedRealtime();
        List<Object> live = liveGenerators();
        if (live.isEmpty()) {
            missingGeneratorTicks++;
            if (missingGeneratorTicks >= FAILSAFE_MISS_THRESHOLD) {
                nativeFailsafeEngaged = true;
            }
            return;
        }
        missingGeneratorTicks = 0;

        boolean disabled = hasDisabledLiveGenerator();
        boolean empty = hasEmptyLiveGenerator();
        boolean redrawMissed = lastRedrawWithoutInjectElapsed > 0L
                && (now - lastRedrawWithoutInjectElapsed) >= 1_200L;

        if (disabled || empty || redrawMissed) {
            if (waitingForInjectAfterHeal && withLocalInjectSeq == healWaitSinceSeq
                    && (now - healWaitStartedElapsed) >= 800L) {
                consecutiveHealMisses++;
                waitingForInjectAfterHeal = false;
            } else if (withLocalInjectSeq != healWaitSinceSeq) {
                consecutiveHealMisses = 0;
                waitingForInjectAfterHeal = false;
            }

            if (consecutiveHealMisses >= FAILSAFE_MISS_THRESHOLD) {
                nativeFailsafeEngaged = true;
            }
            if (!waitingForInjectAfterHeal) {
                waitingForInjectAfterHeal = true;
                healWaitSinceSeq = withLocalInjectSeq;
                healWaitStartedElapsed = now;
            }
            if (Shapes.mobileSpeedCamerasPatched()) {
                MobileSpeedCameras.invalidateMemoizedLists();
            }
            refresh();
            return;
        }

        if (waitingForInjectAfterHeal && withLocalInjectSeq != healWaitSinceSeq) {
            waitingForInjectAfterHeal = false;
            consecutiveHealMisses = 0;
            nativeFailsafeEngaged = false;
        }
    }

    /** True if any tracked generator is disabled while main-map, route, or nav pins should be shown. */
    static boolean hasDisabledLiveGenerator() {
        if (!shouldKeepGeneratorEnabledNow()) return false;
        List<Object> live = liveGenerators();
        if (live.isEmpty()) return false;
        synchronized (routeOnly) {
            for (int i = 0; i < live.size(); i++) {
                if (!generatorsOn.contains(live.get(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** True if any live generator holds zero synthetic pins while map traps are available to show. */
    static boolean hasEmptyLiveGenerator() {
        if (!hasExpectableMapPins()) return false;
        List<Object> live = liveGenerators();
        for (int i = 0; i < live.size(); i++) {
            if (isOursEmpty(live.get(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether PersonalPlaceLabelGenerator must stay enabled whenever a route is drawn.
     * Deliberately NOT gated on transit/mode state: if visible() ever returned false, Maps would
     * call owner.disable() and switching back to the main map could leave the generator disabled.
     * Map pins act as a standard map layer across browse/preview/transit modes.
     */
    private static boolean keepGeneratorEnabledOnRoute() {
        return (Shapes.mobileSpeedCamerasPatched() && MobileSpeedCameras.ON
                    && (MobileSpeedCameras.MAP || MobileSpeedCameras.NAV || MobileSpeedCameras.WATCHER
                        || MobileSpeedCameras.hasScannedInSession()))
                || (Shapes.speedCamerasPatched() && ((SpeedCameras.ON && SpeedCameras.MAP)
                    || (SpeedCameras.FLOCK && SpeedCameras.FLOCK_MAP)))
                || (Shapes.wazeAlertsPatched() && WazeAlerts.ON && WazeAlerts.MAP);
    }

    private static boolean shouldForceNavMarkers() {
        return (Shapes.mobileSpeedCamerasPatched() && MobileSpeedCameras.ON && MobileSpeedCameras.NAV)
                || (Shapes.speedCamerasPatched() && ((SpeedCameras.ON && SpeedCameras.MAP)
                    || (SpeedCameras.FLOCK && SpeedCameras.FLOCK_MAP)))
                || (Shapes.wazeAlertsPatched() && WazeAlerts.ON && WazeAlerts.MAP);
    }

    static boolean shouldForceRoutePreviewMarkers() {
        return keepGeneratorEnabledOnRoute();
    }

    private static boolean shouldForceKeepShownNow() {
        return (isNavActiveNow() && shouldForceNavMarkers())
                || (isRoutePreviewActiveNow() && shouldForceRoutePreviewMarkers());
    }

    private static boolean shouldKeepGeneratorEnabledNow() {
        if (isNavActiveNow()) {
            return shouldForceNavMarkers();
        }
        if (isRoutePreviewActiveNow()) {
            return shouldForceRoutePreviewMarkers();
        }
        return keepGeneratorEnabledOnRoute() || Shapes.localSavedPatched();
    }

    /** Called after PersonalPlaceLabelGenerator construction so nav/preview/browse instances are captured immediately. */
    public static void registerGenerator(Object labels) {
        try {
            boolean added = trackGenerator(labels);
            if (shouldKeepGeneratorEnabledNow() && (added || isOursEmpty(labels))) {
                refresh();
            }
        } catch (Throwable ignored) {}
    }

    /**
     * From the start of Google Maps' route-visibility toggle controller ((Z)V): Maps [wanted] the
     * personal-place layer shown, or hidden because a route is drawn (Directions preview or Navigation).
     * Returns true whenever warning pins can be drawn so Maps calls owner.enable() instead of
     * owner.disable(), while recording the generator in routeOnly so withLocal() strips personal saved places.
     */
    public static boolean visible(Object labels, boolean wanted) {
        if (labels == null) {
            if (!wanted) return false;
            try {
                boolean hadRoute = clearRouteDrawn();
                if (Shapes.flockAvoidPatched() || Shapes.mobileSpeedCamerasPatched()) {
                    Steer.onRouteClosedByMaps();
                } else if (hadRoute) {
                    refresh();
                }
            } catch (Throwable t) {
                android.util.Log.w("UA", "saved places on the map", t);
            }
            return true;
        }
        try {
            trackGenerator(labels);
            boolean changed;
            synchronized (routeOnly) {
                if (wanted) {
                    changed = !routeOnly.isEmpty();
                    routeOnly.clear();
                } else if (keepGeneratorEnabledOnRoute()) {
                    changed = routeOnly.add(labels);
                } else {
                    changed = routeOnly.remove(labels);
                    if (changed) {
                        refresh();
                    }
                    if (Shapes.flockAvoidPatched() || Shapes.mobileSpeedCamerasPatched()) {
                        Steer.onRouteDrawnByMaps();
                    }
                    return false;
                }
            }
            if (changed) {
                refresh();
            }
            if (wanted) {
                schedulePostTransitionVerify();
            }
            if (Shapes.flockAvoidPatched() || Shapes.mobileSpeedCamerasPatched()) {
                if (wanted) {
                    Steer.onRouteClosedByMaps();
                } else {
                    Steer.onRouteDrawnByMaps();
                }
            }
            return true;
        } catch (Throwable t) {
            android.util.Log.w("UA", "saved places on the map", t);
            return wanted;
        }
    }

    /** From uaRefresh(): returns true if the generator was disabled while main/route/nav pins need it ON. */
    public static boolean needsEnable(Object labels) {
        if (labels == null) return false;
        if (!shouldKeepGeneratorEnabledNow()) return false;
        synchronized (routeOnly) {
            return !generatorsOn.contains(labels);
        }
    }

    /** From uaRefresh(): returns Maps' own places list rather than a route-only list so saved places return. */
    public static Object placesFor(Object labels, Object current) {
        synchronized (routeOnly) {
            Object kept = mapsPlaces.get(labels);
            return kept != null ? kept : current;
        }
    }

    /**
     * Defense-in-depth hook at entry of PersonalPlaceLabelGenerator.<switch>(boolean): prevents any
     * secondary controller (including Transit/layer teardowns) from turning the generator off while
     * warning pins are active. Only marks routeOnly during active Navigation or Route Preview so
     * personal saved places remain visible on the main browse map.
     */
    public static boolean overrideShown(Object labels, boolean on) {
        try {
            boolean added = trackGenerator(labels);
            if (!on) {
                boolean navOrPreview = (isNavActiveNow() && shouldForceNavMarkers())
                        || (isRoutePreviewActiveNow() && shouldForceRoutePreviewMarkers());
                if (navOrPreview || keepGeneratorEnabledOnRoute()) {
                    boolean routeChanged = false;
                    if (navOrPreview) {
                        synchronized (routeOnly) {
                            routeChanged = routeOnly.add(labels);
                        }
                    }
                    if (added || routeChanged || isOursEmpty(labels)) {
                        refresh();
                    }
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return on;
    }

    /**
     * From the start of the generator's place setter: [places] (the account's) with the phone's added --
     * only the warning pins while a route is drawn.
     */
    public static Object withLocal(Object labels, Object places) {
        try {
            trackGenerator(labels);
            boolean route;
            synchronized (routeOnly) {
                route = routeOnly.contains(labels);
            }
            List<Object> mine = !route && Shapes.localSavedPatched() ? localPlaces() : Collections.emptyList();
            List<Object> cameras = Shapes.speedCamerasPatched() ? SpeedCameras.mapItems() : Collections.emptyList();
            boolean navOverlayOwnsMobile = Shapes.mobileSpeedCamerasPatched()
                    && MobileSpeedCameras.isRealNavPinOverlayActive();
            List<Object> mobile = (Shapes.mobileSpeedCamerasPatched() && !navOverlayOwnsMobile)
                    ? MobileSpeedCameras.mapItems()
                    : Collections.emptyList();
            List<Object> waze = Shapes.wazeAlertsPatched() ? WazeAlerts.mapItems() : Collections.emptyList();

            List<Object> maps = new ArrayList<>();
            synchronized (oursByGenerator) {
                Set<Object> ours = oursSetFor(labels);
                if (places instanceof Iterable) {
                    for (Object o : (Iterable<?>) places) {
                        if (!ours.contains(o)) maps.add(o);
                    }
                }
                ours.clear();
                ours.addAll(mine);
                ours.addAll(cameras);
                ours.addAll(mobile);
                ours.addAll(waze);
            }
            synchronized (routeOnly) {
                // Never overwrite saved Maps places with an empty list during route/transit transitions.
                if (!route || !maps.isEmpty() || !mapsPlaces.containsKey(labels)) {
                    mapsPlaces.put(labels, immutable(new ArrayList<>(maps)));
                }
            }
            List<Object> out = route ? new ArrayList<Object>() : maps;
            out.addAll(mine);
            out.addAll(cameras);
            out.addAll(mobile);
            out.addAll(waze);
            if (!cameras.isEmpty() || !mobile.isEmpty() || !waze.isEmpty()) {
                withLocalInjectSeq++;
                lastRedrawWithoutInjectElapsed = 0L;
                waitingForInjectAfterHeal = false;
                consecutiveHealMisses = 0;
                missingGeneratorTicks = 0;
                nativeFailsafeEngaged = false;
            }
            return immutable(out);
        } catch (Throwable t) {
            android.util.Log.w("UA", "saved places on the map", t);
            return places;
        }
    }

    /** From the generator turning on or off, with the map: on, it draws the phone's places too. */
    public static void shown(Object labels, boolean on) {
        trackGenerator(labels);
        synchronized (routeOnly) {
            if (on ? !generatorsOn.add(labels) : !generatorsOn.remove(labels)) return;
        }
        if (!on) {
            if (keepGeneratorEnabledOnRoute()) {
                long now = SystemClock.elapsedRealtime();
                if (lastDisabledShownRefreshElapsed == 0L || (now - lastDisabledShownRefreshElapsed) >= 400L) {
                    lastDisabledShownRefreshElapsed = now;
                    refresh();
                }
            }
            return;
        }
        refresh();
    }

    /** Ensures live nav/preview generators are refreshed if they currently hold zero synthetic items. */
    static void refreshIfEmptyInNav() {
        if (Shapes.mobileSpeedCamerasPatched() && MobileSpeedCameras.isRealNavPinOverlayActive()) return;
        if (!shouldForceKeepShownNow()) return;
        List<Object> live = liveGenerators();
        for (int i = 0; i < live.size(); i++) {
            if (isOursEmpty(live.get(i))) {
                refresh();
                return;
            }
        }
    }

    /** Draws the phone's places again: coalesced on the main thread so rapid updates never thrash. */
    static void refresh() {
        if (!hasLiveGenerator()) return;
        if (refreshPending) return;
        refreshPending = true;
        main.removeCallbacks(REDRAW_RUNNABLE);
        main.postDelayed(REDRAW_RUNNABLE, 45L);
    }

    /** Immediate redraw used when the user explicitly taps the Scan button, enters Nav, or scan finishes. */
    static void refreshNow() {
        if (!hasLiveGenerator()) return;
        main.removeCallbacks(REDRAW_RUNNABLE);
        if (Looper.myLooper() == Looper.getMainLooper()) {
            REDRAW_RUNNABLE.run();
        } else {
            refreshPending = true;
            main.post(REDRAW_RUNNABLE);
        }
    }

    /** Rewritten by the patch: the generator draws its place list again (through withLocal). */
    static void redraw(Object labels) {}

    /** Rewritten by the patch: Maps' own immutable list of [places]. */
    static Object immutable(List<Object> places) { return places; }

    /**
     * Rewritten by the patch: Maps' description of the list [id] -- [type] is its kind's name (FAVORITES,
     * CUSTOM, ...); a CUSTOM list with an [emoji] is drawn with it.
     */
    static Object listInfo(String id, String type, String name, String emoji) { return null; }

    /**
     * Rewritten by the patch: one of Maps' personal places at [lat],[lng] with feature id [high]:[low]
     * (0:0 for a bare spot), named [title]; [alias] Home, Work or a label, [list] a listInfo or null,
     * [starred] for Starred places.
     */
    static Object item(long high, long low, double lat, double lng, String title, String subtitle, int alias, Object list, boolean starred) {
        return null;
    }

    /** Cached wrapper around listInfo() so identical list descriptors share a single instance. */
    static Object cachedListInfo(String id, String type, String name, String emoji) {
        String key = (id != null ? id : "") + "|" + (type != null ? type : "") + "|"
                + (name != null ? name : "") + "|" + (emoji != null ? emoji : "");
        synchronized (cachedListInfos) {
            Object existing = cachedListInfos.get(key);
            if (existing != null) return existing;
            Object created = listInfo(id, type, name, emoji);
            if (created != null) {
                cachedListInfos.put(key, created);
                listInfoToKey.put(created, key);
            }
            return created;
        }
    }

    /** Cached wrapper around item() so identical pins keep stable object identity across map pans. */
    static Object cachedItem(long high, long low, double lat, double lng, String title, String subtitle, int alias, Object list, boolean starred) {
        String listKey;
        synchronized (cachedListInfos) {
            listKey = list != null ? listInfoToKey.get(list) : "";
            if (listKey == null) listKey = String.valueOf(System.identityHashCode(list));
        }
        long qLat = Math.round(lat * 1e6);
        long qLng = Math.round(lng * 1e6);
        String key = high + ":" + low + ":" + qLat + ":" + qLng + ":" + alias + ":" + (starred ? 1 : 0)
                + ":" + listKey + ":" + (title != null ? title : "") + ":" + (subtitle != null ? subtitle : "");
        synchronized (cachedItems) {
            Object existing = cachedItems.get(key);
            if (existing != null) return existing;
            Object created = item(high, low, lat, lng, title, subtitle, alias, list, starred);
            if (created != null) {
                if (cachedItems.size() >= MAX_CACHED_ITEMS) {
                    cachedItems.clear();
                }
                cachedItems.put(key, created);
            }
            return created;
        }
    }

    /** Home, Work, the labels and every saved place in a list shown on the map, once each. */
    private static List<Object> localPlaces() {
        List<Object> out = new ArrayList<>();
        Context c = Shapes.appContext();
        if (c == null) return out;
        SavedStore.load(c);
        Set<String> drawn = new HashSet<>();
        synchronized (SavedStore.class) {
            if (SavedStore.home != null) add(out, drawn, SavedStore.home, I18n.tr("Home", "Zuhause"), HOME, null, null, null, false);
            if (SavedStore.work != null) add(out, drawn, SavedStore.work, I18n.tr("Work", "Arbeit"), WORK, null, null, null, false);
            for (Map.Entry<String, SavedStore.Place> e : SavedStore.labels.entrySet()) {
                add(out, drawn, e.getValue(), e.getKey(), LABEL, null, null, null, false);
            }
            for (SavedStore.Place p : SavedStore.places.values()) {
                String list = shownList(p);
                if (list == null) continue;
                String name = SavedStore.lists.get(list);
                if (SavedStore.FAVOURITES.equals(list)) add(out, drawn, p, p.name, NONE, list, "FAVORITES", name, false);
                else if (SavedStore.WANT_TO_GO.equals(list)) add(out, drawn, p, p.name, NONE, list, "WANT_TO_GO", name, false);
                else if (SavedStore.TRAVEL.equals(list)) add(out, drawn, p, p.name, NONE, list, "TRAVEL_PLANS", name, false);
                else if (SavedStore.STARRED.equals(list)) add(out, drawn, p, p.name, NONE, null, null, null, true);
                else if (list.isEmpty()) add(out, drawn, p, p.name, NONE, "saved", "JUST_SAVE", I18n.tr("Saved", "Gespeichert"), false);
                else add(out, drawn, p, p.name, NONE, list, "CUSTOM", name, false);
            }
        }
        return out;
    }

    /** The list [p] is drawn with: "" when it is saved in no list, null when all its lists are hidden. */
    private static String shownList(SavedStore.Place p) {
        if (p.lists.isEmpty()) return "";
        for (String l : new String[]{SavedStore.FAVOURITES, SavedStore.WANT_TO_GO, SavedStore.TRAVEL, SavedStore.STARRED}) {
            if (p.lists.contains(l) && !SavedStore.hiddenOnMap.contains(l)) return l;
        }
        for (String l : p.lists) if (!SavedStore.hiddenOnMap.contains(l) && SavedStore.lists.containsKey(l)) return l;
        return null;
    }

    private static void add(List<Object> out, Set<String> drawn, SavedStore.Place p, String title, int alias,
            String listId, String listType, String listName, boolean starred) {
        if (p == null || !p.located() || !drawn.add(p.key())) return;
        long high = 0, low = 0;
        int colon = p.ftid == null ? -1 : p.ftid.indexOf(':');
        if (colon > 2 && p.ftid.startsWith("0x") && p.ftid.startsWith("0x", colon + 1)) {
            high = Long.parseUnsignedLong(p.ftid.substring(2, colon), 16);
            low = Long.parseUnsignedLong(p.ftid.substring(colon + 3), 16);
        }
        String name = title != null && !title.isEmpty() ? title : p.name != null ? p.name : "";
        String emoji = "CUSTOM".equals(listType) ? SavedStore.emojis.get(listId) : null;
        Object list = listType == null ? null : cachedListInfo("ungoogled:" + listId, listType, listName != null ? listName : "", emoji);
        Object item = cachedItem(high, low, p.lat, p.lng, name, name, alias, list, starred);
        if (item != null) out.add(item);
    }
}
