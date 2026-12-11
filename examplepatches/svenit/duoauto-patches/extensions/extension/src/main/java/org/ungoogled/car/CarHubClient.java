package org.ungoogled.car;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.Consumer;

/**
 * Speed limit and signs ahead from the DuoAuto server, for the phone's own position: no Waze or WYN needed.
 * One instance serves every listener (the phone map and the car screen), so the server is asked once.
 * The fixes, speed, heading, probe timing, limit hold and the list of signs ahead follow the companion app.
 */
final class CarHubClient implements LocationListener {
    private static final String TAG = "UA-DUOAUTO";
    private static final String PROBE = CarHubAccount.BASE_URL + "/api/traffic-alerts/probe";
    private static final String PREFS = "ungoogled_duoauto_motion";
    private static final String FUSED = "fused";
    private static final float RADIUS_M = 500f;
    private static final long TICK_MS = 1_000L;
    private static final long ROUTE_CHANGE_FAST_REFRESH_MS = 8_000L;
    private static final float REFRESH_HEADING_DELTA_DEGREES = 30f;
    private static final float UPCOMING_REFRESH_DISTANCE_M = 250f;
    private static final long LOCATION_STALE_MS = 20_000L;
    private static final long MAX_LOCATION_AGE_MS = 30_000L;
    private static final float ROUTE_CHANGE_CONFIRM_DISTANCE_M = 10f;
    private static final long ROUTE_CHANGE_CONFIRM_TIME_MS = 5_000L;
    private static final int ROUTE_CHANGE_CONFIRM_PROBES = 2;
    private static CarHubClient instance;

    private final Context app;
    private final Set<Consumer<WazeData>> listeners = new CopyOnWriteArraySet<>();
    private final CarHubMotion motion;
    private final CarHubRoadMatch road = new CarHubRoadMatch();
    private CarHubVoice voice;
    private HandlerThread thread;
    private Handler worker;
    private String provider;
    private long generation;
    private volatile WazeData latest;

    private Location latestLocation;
    private long lastLocationAt;
    private boolean inFlight;
    private long requestId;
    private Location lastProbeLocation;
    private Float lastProbeHeading;
    private long lastProbeAt;
    private boolean probeRefreshRequired;
    private boolean upcomingRefreshTriggered;
    private float nearestUpcomingM = Float.POSITIVE_INFINITY;
    private long fastProbeUntil;

    private Float activeRouteHeading, pendingRouteHeading;
    private Location pendingRouteLocation;
    private long pendingRouteAt;
    private int pendingRouteProbes;

    private final CurrentLimitHold limitHold = new CurrentLimitHold();
    private List<CarHubUpcoming> upcoming = Collections.emptyList();
    private List<CarHubVoiceRules.Sign> currentSigns = Collections.emptyList();
    private Location upcomingFrom;
    private float upcomingTravelledM;
    private long upcomingContextAt;
    private Float upcomingContextHeading;

    static synchronized CarHubClient get(Context context) {
        if (instance == null) instance = new CarHubClient(context.getApplicationContext());
        return instance;
    }

    private CarHubClient(Context app) {
        this.app = app;
        SharedPreferences store = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        motion = new CarHubMotion(store);
    }

    synchronized void subscribe(Consumer<WazeData> listener) {
        if (!listeners.add(listener)) return;
        if (latest != null) listener.accept(latest);
        if (listeners.size() == 1) start();
    }

    synchronized void unsubscribe(Consumer<WazeData> listener) {
        if (listeners.remove(listener) && listeners.isEmpty()) stop();
    }

    @SuppressLint("MissingPermission")
    private void start() {
        thread = new HandlerThread("UA-duoauto");
        thread.start();
        Handler handler = new Handler(thread.getLooper());
        worker = handler;
        long started = ++generation;
        handler.post(() -> {
            if (started != generation) return;
            reset();
            voice = new CarHubVoice(app, handler, this::incomingContextValid);
            LocationManager locations = app.getSystemService(LocationManager.class);
            List<String> enabled = locations.getProviders(true);
            provider = enabled.contains(FUSED) ? FUSED
                    : enabled.contains(LocationManager.GPS_PROVIDER) ? LocationManager.GPS_PROVIDER : FUSED;
            try {
                locations.requestLocationUpdates(provider, TICK_MS, 0f, this, handler.getLooper());
                Location lastKnown = lastKnown(locations);
                if (lastKnown != null) {
                    latestLocation = new Location(lastKnown);
                    motion.restore(lastKnown);
                }
                Log.i(TAG, "started on " + provider);
            } catch (SecurityException | IllegalArgumentException e) {
                Log.w(TAG, "no location", e);
            }
            handler.post(poll);
        });
    }

    private void stop() {
        generation++;
        try {
            app.getSystemService(LocationManager.class).removeUpdates(this);
        } catch (RuntimeException ignored) {
        }
        Handler handler = worker;
        CarHubVoice speaking = voice;
        voice = null;
        if (handler != null && speaking != null) handler.post(speaking::close);
        if (thread != null) thread.quitSafely();
        thread = null;
        worker = null;
        latest = null;
        Log.i(TAG, "stopped");
    }

    private void reset() {
        motion.reset();
        road.clear();
        limitHold.reset();
        latestLocation = null;
        lastLocationAt = 0L;
        inFlight = false;
        lastProbeLocation = null;
        lastProbeHeading = null;
        lastProbeAt = 0L;
        probeRefreshRequired = false;
        upcomingRefreshTriggered = false;
        nearestUpcomingM = Float.POSITIVE_INFINITY;
        fastProbeUntil = 0L;
        activeRouteHeading = null;
        clearPendingRouteChange();
        upcoming = Collections.emptyList();
        currentSigns = Collections.emptyList();
        upcomingFrom = null;
        upcomingTravelledM = 0f;
        upcomingContextAt = 0L;
        upcomingContextHeading = null;
    }

    private final Runnable poll = new Runnable() {
        @Override public void run() {
            Handler handler = worker;
            if (handler == null) return;
            Location lastKnown = null;
            try {
                lastKnown = provider == null ? null
                        : usable(app.getSystemService(LocationManager.class).getLastKnownLocation(provider));
            } catch (SecurityException | IllegalArgumentException ignored) {
            }
            if (lastKnown != null && shouldAccept(lastKnown, latestLocation)) {
                onLocationChanged(lastKnown);
            } else {
                advanceUpcoming(latestLocation);
                publishState();
            }
            scheduleProbe();
            enforceSpeedStaleness();
            enforceLimitStaleness();
            handler.postDelayed(this, TICK_MS);
        }
    };

    private final Runnable probeReady = new Runnable() {
        @Override public void run() {
            Handler handler = worker;
            if (handler == null || inFlight) return;
            Location location = latestLocation;
            if (usable(location) == null) return;
            long elapsed = SystemClock.elapsedRealtime() - lastProbeAt;
            if (lastProbeLocation != null && !CarHubProbePolicy.canDispatch(elapsed)) {
                handler.postDelayed(this, CarHubProbePolicy.MIN_DISPATCH_INTERVAL_MS - elapsed);
            } else if (shouldProbe(location)) {
                probe(location);
            } else {
                handler.postDelayed(this, Math.max(1L, refreshIntervalMs() - elapsed));
            }
        }
    };

    private void scheduleProbe() {
        Handler handler = worker;
        if (handler == null) return;
        handler.removeCallbacks(probeReady);
        handler.post(probeReady);
    }

    @Override public void onLocationChanged(Location location) {
        if (worker == null) return;
        Location current = latestLocation;
        if (!shouldAccept(location, current)) return;
        latestLocation = new Location(location);
        road.addLocation(location.getLatitude(), location.getLongitude(),
                hasAccuracy(location) ? location.getAccuracy() : 1000f,
                location.getElapsedRealtimeNanos() / 1_000_000L);
        lastLocationAt = System.currentTimeMillis();
        motion.accept(location, current);
        activateFastRefreshForHeadingChange();
        advanceUpcoming(location);
        enforceLimitStaleness();
        if (voice != null) voice.updateSpeed(speedKph(), limitHold.limit());
        publishState();
        scheduleProbe();
    }

    @Override public void onProviderEnabled(String provider) { }
    @Override public void onProviderDisabled(String provider) { }
    @Override public void onStatusChanged(String provider, int status, android.os.Bundle extras) { }

    private boolean shouldProbe(Location location) {
        Location previous = lastProbeLocation;
        long now = SystemClock.elapsedRealtime();
        if (previous == null || lastProbeAt <= 0L) return true;
        if (!CarHubProbePolicy.canDispatch(now - lastProbeAt)) return false;
        if (probeRefreshRequired) return true;
        float speed = Math.max(0f, speedKph());
        if (now - lastProbeAt >= refreshIntervalMs()) return true;
        if (previous.distanceTo(location) >= CarHubProbePolicy.refreshDistanceM(speed)) return true;
        if (nearestUpcomingM > UPCOMING_REFRESH_DISTANCE_M) upcomingRefreshTriggered = false;
        if (nearestUpcomingM <= UPCOMING_REFRESH_DISTANCE_M && !upcomingRefreshTriggered) return true;
        Float heading = motion.heading();
        return heading != null && lastProbeHeading != null
                && CarHubProbePolicy.headingDelta(heading, lastProbeHeading) >= REFRESH_HEADING_DELTA_DEGREES;
    }

    private long refreshIntervalMs() {
        return CarHubProbePolicy.refreshIntervalMs(speedKph(), nearestUpcomingM,
                SystemClock.elapsedRealtime() < fastProbeUntil);
    }

    private void activateFastRefreshForHeadingChange() {
        Float heading = motion.heading();
        if (activeRouteHeading != null && heading != null
                && CarHubProbePolicy.headingDelta(activeRouteHeading, heading) >= REFRESH_HEADING_DELTA_DEGREES) {
            fastProbeUntil = SystemClock.elapsedRealtime() + ROUTE_CHANGE_FAST_REFRESH_MS;
        }
    }

    private void probe(Location location) {
        String token = CarHubAccount.token(app);
        if (token == null) {
            publish(null);
            return;
        }
        inFlight = true;
        long id = ++requestId;
        long started = generation;
        Location requested = new Location(location);
        Float heading = motion.heading();
        long requestedAt = SystemClock.elapsedRealtime();
        lastProbeLocation = requested;
        lastProbeHeading = heading;
        lastProbeAt = requestedAt;
        probeRefreshRequired = false;
        upcomingRefreshTriggered = nearestUpcomingM <= UPCOMING_REFRESH_DISTANCE_M;
        float speed = speedKph();
        byte[] payload = road.encode(location.getLatitude(), location.getLongitude(), RADIUS_M,
                heading == null ? -1f : heading, Float.isFinite(speed) && speed >= 0f ? speed : -1f,
                requestedAt, hasAccuracy(location) ? location.getAccuracy() : 1000f);
        Handler handler = worker;
        // the request blocks: off the location thread, back on it with the answer
        new Thread(() -> {
            JSONObject answer = send(payload, token);
            if (handler != null) handler.post(() -> {
                if (started != generation || id != requestId) return;
                inFlight = false;
                complete(requested, heading, requestedAt, answer);
                scheduleProbe();
            });
        }, "UA-duoauto-probe").start();
    }

    private JSONObject send(byte[] payload, String token) {
        String deviceId = CarHubAccount.deviceId(app);
        String timestamp = CarHubCrypto.timestamp();
        try {
            byte[] body = CarHubCrypto.seal(payload, token, deviceId, timestamp);
            CarHubHttp.Response response = CarHubHttp.postProbe(PROBE, body, timestamp, deviceId);
            if (response.code < 200 || response.code >= 300) {
                Log.w(TAG, "probe HTTP " + response.code + " " + response.text());
                return null;
            }
            return new JSONObject(new String(CarHubCrypto.open(response.body, token, deviceId, timestamp),
                    StandardCharsets.UTF_8));
        } catch (Exception e) {
            Log.w(TAG, "probe failed", e);
            return null;
        }
    }

    private void complete(Location requested, Float requestedHeading, long requestedAt, JSONObject answer) {
        Location newest = latestLocation;
        if (answer == null) {
            enforceLimitStaleness();
            advanceUpcoming(newest);
            publishState();
        } else if (usable(newest) == null || isStale(newest, requested, requestedHeading, requestedAt)) {
            probeRefreshRequired = true;
        } else {
            accept(requested, new Location(newest), requestedHeading, answer, requestedAt);
        }
    }

    private boolean isStale(Location newest, Location requested, Float requestedHeading, long requestedAt) {
        Float heading = motion.heading();
        float delta = heading != null && requestedHeading != null
                ? CarHubProbePolicy.headingDelta(heading, requestedHeading) : 0f;
        return CarHubProbePolicy.isResponseStale(SystemClock.elapsedRealtime() - requestedAt,
                requested.distanceTo(newest), delta);
    }

    private void accept(Location requested, Location now, Float requestedHeading, JSONObject answer, long requestedAt) {
        JSONObject context = answer.optJSONObject("road_context");
        if (context != null) road.accept(context.optLong("segment_id", 0), context.optString("direction", ""),
                context.optDouble("latitude", Double.NaN), context.optDouble("longitude", Double.NaN),
                context.optDouble("matched_at_ms", 0), SystemClock.elapsedRealtime());
        enforceLimitStaleness();
        JSONObject current = answer.optJSONObject("current");
        int candidate = current == null || current.isNull("speed_limit_kph") ? -1 : current.optInt("speed_limit_kph", -1);
        long wall = System.currentTimeMillis();
        Float observed = motion.heading() != null ? motion.heading() : requestedHeading;
        boolean routeChanged = confirmRouteChange(observed, now, wall);
        if (routeChanged) {
            limitHold.forget();
            fastProbeUntil = SystemClock.elapsedRealtime() + ROUTE_CHANGE_FAST_REFRESH_MS;
        }
        int limit = limitHold.accept(candidate, routeChanged, now, motion.heading(), wall, voiceKey(current));

        float travelled = directedTravel(requested, now, requestedHeading);
        JSONArray coming = answer.optJSONArray("comming");
        List<CarHubUpcoming> parsed = new ArrayList<>();
        for (int i = 0; coming != null && i < coming.length(); i++) {
            JSONObject alert = coming.optJSONObject(i);
            if (alert == null) continue;
            String kind = alert.optString("alert_type", "unknown");
            String category = "speed_limit".equals(kind) || "speed_sign".equals(kind) ? "speed_limit"
                    : alert.optString("street_sign_code", "").isEmpty() ? kind : alert.optString("street_sign_code", "");
            if (limit > 0 && "speed_limit".equals(category) && alert.optInt("speed_limit_kph", -1) == limit) continue;
            double distance = alert.optDouble("distance_m", Double.NaN);
            if (!Double.isFinite(distance) || distance <= 0 || distance > RADIUS_M) continue;
            if (!Double.isFinite(alert.optDouble("latitude", Double.NaN))
                    || !Double.isFinite(alert.optDouble("longitude", Double.NaN))) continue;
            String id = alert.optString("alert_id", "");
            if (id.isEmpty() || alert.optString("approach_key", "").isEmpty()) continue;
            int type = CarHubAlertTypes.type(kind);
            parsed.add(new CarHubUpcoming(id, category, type, Math.max(0.0, distance - travelled),
                    alert.optInt("speed_limit_kph", -1), voiceKey(alert), alert.optString("approach_key", "")));
        }
        List<CarHubUpcoming> existing = CarHubUpcoming.within(
                CarHubUpcoming.withoutCurrentLimit(upcoming, limit), RADIUS_M);
        List<CarHubUpcoming> kept;
        if (routeChanged) kept = CarHubUpcoming.reconcile(parsed);
        else if (coming == null) kept = CarHubUpcoming.advanced(existing, upcomingTravelledM);
        else if (coming.length() == 0) kept = new ArrayList<>();
        else kept = CarHubUpcoming.reconcile(parsed);
        upcomingTravelledM = 0f;
        upcomingFrom = new Location(now);
        upcoming = kept;
        if (coming != null) {
            upcomingContextAt = requestedAt;
            upcomingContextHeading = requestedHeading;
        }
        currentSigns = readCurrentSigns(current);
        nearestUpcomingM = Float.POSITIVE_INFINITY;
        for (CarHubUpcoming alert : kept) {
            if (alert.distanceM >= CarHubUpcoming.PASSED_DISTANCE_M) {
                nearestUpcomingM = Math.min(nearestUpcomingM, (float) alert.distanceM);
            }
        }
        if (voice != null) {
            voice.updateIncoming(kept, upcomingContextAt);
            voice.updateCurrentSigns(currentSigns, upcomingContextAt);
            voice.update(limit > 0 ? limitHold.voiceKey() : null, kept, routeChanged, upcomingContextAt);
            voice.updateSpeed(speedKph(), limit);
        }
        publishState();
    }

    private static List<CarHubVoiceRules.Sign> readCurrentSigns(JSONObject current) {
        JSONArray signs = current == null ? null : current.optJSONArray("signs");
        List<CarHubVoiceRules.Sign> kept = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        for (int i = 0; signs != null && i < signs.length() && kept.size() < 3; i++) {
            JSONObject sign = signs.optJSONObject(i);
            if (sign == null || sign.isNull("alert_id") || sign.isNull("alert_type")) continue;
            String id = sign.optString("alert_id", "");
            String type = sign.optString("alert_type", "");
            if (id.isEmpty() || type.isEmpty() || ids.contains(id)) continue;
            ids.add(id);
            kept.add(new CarHubVoiceRules.Sign(id, type, voiceKey(sign), CarHubAlertTypes.type(type)));
        }
        return kept;
    }

    private static String voiceKey(JSONObject alert) {
        if (alert == null || alert.isNull("voice_key")) return null;
        String value = alert.optString("voice_key", "").trim();
        return value.isEmpty() ? null : value;
    }

    /** The distance driven towards the signs since [start], moving and roughly along the heading. */
    private float directedTravel(Location start, Location end, Float expectedHeading) {
        float movedM = start.distanceTo(end);
        if (movedM < 2f || movedM > 100f || speedKph() < CarHubMotion.MIN_DERIVED_SPEED_KPH) return 0f;
        float bearing = start.bearingTo(end);
        if (bearing < 0f) bearing += 360f;
        if (expectedHeading != null && CarHubProbePolicy.headingDelta(expectedHeading, bearing) > 60f) return 0f;
        return movedM;
    }

    /** Whether the answer of [requestedAt] is still the one in use, and fresh: what the voice may read. */
    private boolean incomingContextValid(long requestedAt) {
        return worker != null && requestedAt == upcomingContextAt && incomingContextValid();
    }

    private boolean incomingContextValid() {
        float delta = upcomingContextHeading == null || motion.heading() == null
                ? 0f : CarHubProbePolicy.headingDelta(upcomingContextHeading, motion.heading());
        return usable(latestLocation) != null && CarHubProbePolicy.isIncomingContextFresh(
                SystemClock.elapsedRealtime() - upcomingContextAt, delta);
    }

    /** Between answers: the signs ahead come closer as the car moves, and expire with the answer. */
    private void advanceUpcoming(Location location) {
        if (!currentSigns.isEmpty() && !incomingContextValid()) {
            currentSigns = Collections.emptyList();
            probeRefreshRequired = true;
        }
        if (voice != null) voice.updateCurrentSigns(currentSigns, upcomingContextAt);
        if (location == null || upcoming.isEmpty()) return;
        if (!incomingContextValid()) {
            upcoming = Collections.emptyList();
            upcomingTravelledM = 0f;
            probeRefreshRequired = true;
        }
        Location previous = upcomingFrom;
        if (previous != null) {
            float movedM = previous.distanceTo(location);
            if (speedKph() >= CarHubMotion.MIN_DERIVED_SPEED_KPH && movedM >= 2f && movedM <= 100f) {
                Float heading = motion.heading();
                float bearing = previous.bearingTo(location);
                if (bearing < 0f) bearing += 360f;
                if (heading == null || CarHubProbePolicy.headingDelta(heading, bearing) <= 60f) {
                    upcomingTravelledM += movedM;
                }
            }
        }
        upcomingFrom = new Location(location);
        float nearest = Float.POSITIVE_INFINITY;
        List<CarHubUpcoming> visible = CarHubUpcoming.advanced(upcoming, upcomingTravelledM);
        for (CarHubUpcoming alert : visible) nearest = Math.min(nearest, (float) alert.distanceM);
        nearestUpcomingM = nearest;
        if (voice != null) voice.updateIncoming(visible, upcomingContextAt);
    }

    private boolean confirmRouteChange(Float observed, Location at, long now) {
        if (observed == null) return false;
        if (activeRouteHeading == null) {
            activeRouteHeading = observed;
            clearPendingRouteChange();
            return false;
        }
        if (CarHubProbePolicy.headingDelta(activeRouteHeading, observed) < REFRESH_HEADING_DELTA_DEGREES) {
            clearPendingRouteChange();
            return false;
        }
        if (pendingRouteHeading == null
                || CarHubProbePolicy.headingDelta(pendingRouteHeading, observed) > REFRESH_HEADING_DELTA_DEGREES / 2f) {
            pendingRouteHeading = observed;
            pendingRouteLocation = new Location(at);
            pendingRouteAt = now;
            pendingRouteProbes = 1;
            return false;
        }
        pendingRouteProbes += 1;
        float movedM = pendingRouteLocation == null ? 0f : pendingRouteLocation.distanceTo(at);
        if (!CarHubProbePolicy.isRouteChangeConfirmed(pendingRouteProbes, movedM, Math.max(0L, now - pendingRouteAt),
                speedKph(), ROUTE_CHANGE_CONFIRM_PROBES, ROUTE_CHANGE_CONFIRM_DISTANCE_M,
                ROUTE_CHANGE_CONFIRM_TIME_MS)) {
            return false;
        }
        activeRouteHeading = pendingRouteHeading;
        clearPendingRouteChange();
        return true;
    }

    private void clearPendingRouteChange() {
        pendingRouteHeading = null;
        pendingRouteLocation = null;
        pendingRouteAt = 0L;
        pendingRouteProbes = 0;
    }

    /** Maps' own speedometer while it shows a speed (in navigation), else the speed worked out from the fixes. */
    private float speedKph() {
        int maps = org.ungoogled.ui.SpeedAlerts.mapsSpeedKph();
        return maps >= 0 ? maps : motion.speedKph();
    }

    private void enforceSpeedStaleness() {
        if (lastLocationAt <= 0L || System.currentTimeMillis() - lastLocationAt < LOCATION_STALE_MS) return;
        if (motion.speedKph() < 0f) return;
        motion.stale();
        publishState();
    }

    private void enforceLimitStaleness() {
        long now = System.currentTimeMillis();
        Location location = usable(latestLocation);
        boolean fresh = location != null && lastLocationAt > 0L && now >= lastLocationAt
                && now - lastLocationAt <= MAX_LOCATION_AGE_MS;
        if (limitHold.expire(fresh ? location : null, now) && voice != null) {
            voice.update(null, CarHubUpcoming.advanced(upcoming, upcomingTravelledM), false, upcomingContextAt);
            voice.updateSpeed(speedKph(), -1);
        }
    }

    private void publishState() {
        if (CarHubAccount.token(app) == null) {
            publish(null);
            return;
        }
        float speedKph = speedKph();
        int speed = speedKph >= 0f ? Math.round(speedKph) : -1;
        int limit = limitHold.limit();
        List<WazeData.Alert> alerts = new ArrayList<>();
        for (CarHubVoiceRules.Sign sign : currentSigns) {
            if (sign.overlayType > 0) alerts.add(new WazeData.Alert(sign.overlayType, 0, 0, 0));
        }
        for (CarHubUpcoming alert : CarHubUpcoming.advanced(upcoming, upcomingTravelledM)) {
            if (alert.type <= 0) continue;
            int value = alert.type == 8 && alert.limit > 0 ? alert.limit : 0;
            alerts.add(new WazeData.Alert(alert.type, (int) Math.round(alert.distanceM), value, 0));
        }
        publish(WazeData.of(speed, Math.max(0, limit), limit >= 10 && speed > limit, false, alerts));
    }

    private void publish(WazeData data) {
        latest = data;
        for (Consumer<WazeData> listener : listeners) listener.accept(data);
    }

    private boolean shouldAccept(Location candidate, Location current) {
        if (usable(candidate) == null) return false;
        if (current == null) return true;
        if (CarHubMotion.ageMs(current) > 10_000L) return true;
        if (isNewer(candidate, current)) {
            long elapsedMs = CarHubMotion.elapsedBetween(current, candidate,
                    Math.max(1L, candidate.getTime() - current.getTime()));
            float previousAccuracy = hasAccuracy(current) ? current.getAccuracy() : 0f;
            float candidateAccuracy = hasAccuracy(candidate) ? candidate.getAccuracy() : 0f;
            if (candidateAccuracy > 200f && previousAccuracy > 0f && previousAccuracy <= 50f) return false;
            return CarHubProbePolicy.isPlausibleLocationJump(current.distanceTo(candidate), elapsedMs,
                    previousAccuracy, candidateAccuracy);
        }
        return CarHubMotion.ageMs(current) > 5_000L && CarHubMotion.ageMs(candidate) < CarHubMotion.ageMs(current);
    }

    private static boolean isNewer(Location candidate, Location current) {
        long candidateElapsed = candidate.getElapsedRealtimeNanos();
        long currentElapsed = current.getElapsedRealtimeNanos();
        if (candidateElapsed > 0L && currentElapsed > 0L && candidateElapsed != currentElapsed) {
            return candidateElapsed > currentElapsed;
        }
        long timeDelta = candidate.getTime() - current.getTime();
        if (timeDelta != 0L) return timeDelta > 0L;
        if (hasAccuracy(candidate) && hasAccuracy(current)) return candidate.getAccuracy() < current.getAccuracy();
        return true;
    }

    /** [location] when it has a position no older than 30 s; null otherwise. */
    private static Location usable(Location location) {
        if (location == null || !Double.isFinite(location.getLatitude())
                || !Double.isFinite(location.getLongitude())) return null;
        if (location.getElapsedRealtimeNanos() <= 0L) return location;
        long ageMs = (SystemClock.elapsedRealtimeNanos() - location.getElapsedRealtimeNanos()) / 1_000_000L;
        return ageMs >= 0L && ageMs <= MAX_LOCATION_AGE_MS ? location : null;
    }

    private Location lastKnown(LocationManager locations) {
        for (String name : new String[]{provider, FUSED, LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
            try {
                Location location = usable(locations.getLastKnownLocation(name));
                if (location != null) return location;
            } catch (SecurityException | IllegalArgumentException ignored) {
            }
        }
        return null;
    }

    private static boolean hasAccuracy(Location location) {
        return location != null && location.hasAccuracy() && Float.isFinite(location.getAccuracy());
    }

    /** The limit on show: a new one confirmed twice in a row, held for 5 min and 500 m without a new answer. */
    private static final class CurrentLimitHold {
        private int stable = -1, pending = -1, pendingCount;
        private boolean confirmed;
        private int matched = -1;
        private Location matchedAt;
        private Float matchedHeading;
        private long matchedWhen;
        private String matchedVoice;

        int accept(int candidate, boolean routeChanged, Location at, Float heading, long now, String voiceKey) {
            int limit = candidate > 0 ? stabilize(candidate, routeChanged) : -1;
            if (candidate > 0 && candidate == limit) {
                matched = candidate;
                matchedVoice = voiceKey;
                matchedAt = new Location(at);
                matchedHeading = heading;
                matchedWhen = now;
            }
            if (limit <= 0 && matched > 0 && matchedAt != null && CarHubProbePolicy.canHoldCurrentLimit(now,
                    matchedWhen, matchedAt.distanceTo(at),
                    matchedHeading == null || heading == null ? 0f : CarHubProbePolicy.headingDelta(matchedHeading, heading),
                    routeChanged)) {
                limit = matched;
            }
            if (limit <= 0) forget();
            return limit;
        }

        private int stabilize(int candidate, boolean routeChanged) {
            if (!confirmed || stable <= 0 || routeChanged || candidate == stable) {
                stable = candidate;
                confirmed = true;
                pending = -1;
                pendingCount = 0;
                return stable;
            }
            if (candidate == pending) pendingCount += 1;
            else {
                pending = candidate;
                pendingCount = 1;
            }
            if (pendingCount >= 2) {
                stable = pending;
                pending = -1;
                pendingCount = 0;
            }
            return stable;
        }

        /** Without a fresh position, or 5 min / 500 m on, the held limit goes; true when it went. */
        boolean expire(Location location, long now) {
            if (matched <= 0) return false;
            if (location != null && matchedAt != null
                    && CarHubProbePolicy.canHoldCurrentLimit(now, matchedWhen, matchedAt.distanceTo(location), 0f, false)) {
                return false;
            }
            forget();
            return true;
        }

        int limit() {
            return matched > 0 ? matched : -1;
        }

        String voiceKey() {
            return matched > 0 ? matchedVoice : null;
        }

        void forget() {
            confirmed = false;
            pending = -1;
            pendingCount = 0;
            matched = -1;
            matchedAt = null;
            matchedHeading = null;
            matchedWhen = 0L;
            matchedVoice = null;
        }

        void reset() {
            stable = -1;
            forget();
        }
    }
}
