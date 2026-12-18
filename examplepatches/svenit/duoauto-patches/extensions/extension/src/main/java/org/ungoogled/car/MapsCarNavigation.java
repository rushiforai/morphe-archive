package org.ungoogled.car;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import android.content.Context;

import androidx.car.app.CarContext;
import androidx.car.app.model.DateTimeWithZone;
import androidx.car.app.model.Distance;
import androidx.car.app.navigation.NavigationManager;
import androidx.car.app.navigation.NavigationManagerCallback;
import androidx.car.app.navigation.model.Destination;
import androidx.car.app.navigation.model.Maneuver;
import androidx.car.app.navigation.model.Step;
import androidx.car.app.navigation.model.TravelEstimate;
import androidx.car.app.navigation.model.Trip;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.TimeZone;

/** Publishes Maps' live directions through Android Auto's navigation API. */
public final class MapsCarNavigation implements NavigationManagerCallback {
    private static final String TAG = "UA-CAR-NAV";
    private static volatile MapsCarNavigation connected;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final NavigationManager manager;
    private final Runnable stopNavigation;
    private final Context context;
    private final DirectionsFormat formats = new DirectionsFormat();
    private volatile GuidanceFields fields;
    private boolean started;
    private boolean stoppedByHost;
    private boolean readError;
    private Trip lastTrip;
    /** The speed limit (km/h) the alert source reads, put before each instruction; 0: none. */
    private volatile int speedLimit;

    MapsCarNavigation(CarContext context, Runnable stopNavigation) {
        manager = context.getCarService(NavigationManager.class);
        this.context = context.getApplicationContext();
        this.stopNavigation = stopNavigation;
    }

    void start() {
        manager.setNavigationManagerCallback(this);
        connected = this;
    }

    void close() {
        if (connected == this) connected = null;
        main.removeCallbacksAndMessages(null);
        end();
        manager.clearNavigationManagerCallback();
    }

    @Override public void onStopNavigation() {
        // The host has ended its session. Suppress trip updates until Maps clears the route.
        started = false;
        stoppedByHost = true;
        lastTrip = null;
        Log.i(TAG, "Android Auto requested to stop navigation");
        stopNavigation.run();
    }

    /** From the alert source (Waze Mod, WYN, VIETMAP): the limit shown before the instruction. */
    void speedLimit(int kmh) {
        speedLimit = kmh >= 10 && kmh <= 160 ? kmh : 0;
    }

    /** Called by Maps' navigation state publisher. A null route means guidance ended. */
    public static void publish(Object route) {
        DuoAutoGuidance.publish(route);
        MapsCarNavigation target = connected;
        if (target == null) return;
        Trip trip = target.read(route);
        target.main.post(() -> {
            if (connected == target) target.send(trip);
        });
    }

    private Trip read(Object route) {
        if (route == null) return null;
        try {
            GuidanceFields reader = fields;
            if (reader == null) fields = reader = new GuidanceFields(route.getClass());
            return reader.trip(route, speedLimit, DirectionsFormat.style(context), formats);
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!readError) {
                readError = true;
                Log.w(TAG, "Cannot read Maps guidance", e);
            }
            return new Trip.Builder().setLoading(true).build();
        }
    }

    private void send(Trip trip) {
        if (trip == null) {
            stoppedByHost = false;
            end();
            return;
        }
        if (stoppedByHost || trip.equals(lastTrip)) return;
        try {
            if (!started) {
                started = true;
                manager.navigationStarted();
            }
            manager.updateTrip(trip);
            lastTrip = trip;
            Log.d(TAG, "Updated vehicle guidance: steps=" + trip.getSteps().size()
                    + ", destinations=" + trip.getDestinations().size() + ", loading=" + trip.isLoading());
        } catch (RuntimeException e) {
            Log.w(TAG, "Android Auto could not receive guidance", e);
        }
    }

    private void end() {
        lastTrip = null;
        if (!started) return;
        started = false;
        try {
            manager.navigationEnded();
            Log.d(TAG, "Ended vehicle guidance");
        } catch (RuntimeException e) {
            Log.w(TAG, "Android Auto could not end guidance", e);
        }
    }

    private static TravelEstimate estimate(int meters, long seconds, long now) {
        return new TravelEstimate.Builder(distance(meters),
                DateTimeWithZone.create(now + seconds * 1000L, TimeZone.getDefault()))
                .setRemainingTimeSeconds(seconds)
                .build();
    }

    /**
     * Rounded as Maps shows it: every metre under 500 m, then steps of 50 m (550 m), then kilometres
     * with one decimal (1.2 km), and whole kilometres from 10 km (123 km).
     */
    private static Distance distance(int meters) {
        if (meters < 500) return Distance.create(meters, Distance.UNIT_METERS);
        int rounded = Math.round(meters / 50f) * 50;
        if (rounded < 1000) return Distance.create(rounded, Distance.UNIT_METERS);
        if (meters < 9950) return Distance.create(Math.round(meters / 100f) / 10.0, Distance.UNIT_KILOMETERS_P1);
        return Distance.create(Math.round(meters / 1000f), Distance.UNIT_KILOMETERS);
    }

    static int maneuver(String type, String side, String turn) {
        boolean left = "SIDE_LEFT".equals(side);
        boolean right = "SIDE_RIGHT".equals(side);
        boolean directional = left || right;
        switch (type) {
            case "DEPART": return Maneuver.TYPE_DEPART;
            case "NAME_CHANGE": return Maneuver.TYPE_NAME_CHANGE;
            case "STRAIGHT": return Maneuver.TYPE_STRAIGHT;
            case "LANE_CHANGE":
                return directional ? (left ? Maneuver.TYPE_KEEP_LEFT : Maneuver.TYPE_KEEP_RIGHT) : Maneuver.TYPE_UNKNOWN;
            case "TURN": case "COUNTED_TURN":
                if ("TURN_STRAIGHT".equals(turn)) return Maneuver.TYPE_STRAIGHT;
                if (!directional) return Maneuver.TYPE_UNKNOWN;
                switch (turn) {
                    case "TURN_SLIGHT": return left ? Maneuver.TYPE_TURN_SLIGHT_LEFT : Maneuver.TYPE_TURN_SLIGHT_RIGHT;
                    case "TURN_SHARP": return left ? Maneuver.TYPE_TURN_SHARP_LEFT : Maneuver.TYPE_TURN_SHARP_RIGHT;
                    case "TURN_KEEP": return left ? Maneuver.TYPE_KEEP_LEFT : Maneuver.TYPE_KEEP_RIGHT;
                    case "TURN_UTURN": return left ? Maneuver.TYPE_U_TURN_LEFT : Maneuver.TYPE_U_TURN_RIGHT;
                    case "TURN_MERGE": return left ? Maneuver.TYPE_MERGE_LEFT : Maneuver.TYPE_MERGE_RIGHT;
                    case "TURN_FORK": return left ? Maneuver.TYPE_FORK_LEFT : Maneuver.TYPE_FORK_RIGHT;
                    case "TURN_NORMAL": return left ? Maneuver.TYPE_TURN_NORMAL_LEFT : Maneuver.TYPE_TURN_NORMAL_RIGHT;
                    default: return Maneuver.TYPE_UNKNOWN;
                }
            case "UTURN":
                return directional ? (left ? Maneuver.TYPE_U_TURN_LEFT : Maneuver.TYPE_U_TURN_RIGHT) : Maneuver.TYPE_UNKNOWN;
            case "ON_RAMP":
                if (!directional) return Maneuver.TYPE_UNKNOWN;
                switch (turn) {
                    case "TURN_SLIGHT": return left ? Maneuver.TYPE_ON_RAMP_SLIGHT_LEFT : Maneuver.TYPE_ON_RAMP_SLIGHT_RIGHT;
                    case "TURN_SHARP": return left ? Maneuver.TYPE_ON_RAMP_SHARP_LEFT : Maneuver.TYPE_ON_RAMP_SHARP_RIGHT;
                    case "TURN_UTURN": return left ? Maneuver.TYPE_ON_RAMP_U_TURN_LEFT : Maneuver.TYPE_ON_RAMP_U_TURN_RIGHT;
                    default: return left ? Maneuver.TYPE_ON_RAMP_NORMAL_LEFT : Maneuver.TYPE_ON_RAMP_NORMAL_RIGHT;
                }
            case "OFF_RAMP":
                if (!directional) return Maneuver.TYPE_UNKNOWN;
                if ("TURN_SLIGHT".equals(turn)) return left ? Maneuver.TYPE_OFF_RAMP_SLIGHT_LEFT : Maneuver.TYPE_OFF_RAMP_SLIGHT_RIGHT;
                return left ? Maneuver.TYPE_OFF_RAMP_NORMAL_LEFT : Maneuver.TYPE_OFF_RAMP_NORMAL_RIGHT;
            case "FORK":
                return directional ? (left ? Maneuver.TYPE_FORK_LEFT : Maneuver.TYPE_FORK_RIGHT) : Maneuver.TYPE_UNKNOWN;
            case "MERGE":
                return left ? Maneuver.TYPE_MERGE_LEFT : right ? Maneuver.TYPE_MERGE_RIGHT : Maneuver.TYPE_MERGE_SIDE_UNSPECIFIED;
            case "FERRY": return Maneuver.TYPE_FERRY_BOAT;
            case "FERRY_TRAIN": return Maneuver.TYPE_FERRY_TRAIN;
            case "DESTINATION":
                return left ? Maneuver.TYPE_DESTINATION_LEFT : right ? Maneuver.TYPE_DESTINATION_RIGHT : Maneuver.TYPE_DESTINATION;
            default: return Maneuver.TYPE_UNKNOWN;
        }
    }

    /** Reads the same route progress and maneuver fields used by Maps' legacy car projection. */
    static final class GuidanceFields {
        private final Method progress;
        private final Field rerouting, route, step, stepMeters, stepSeconds, remainingMeters, remainingDuration;
        private final Field maneuverType, turnSide, turnShape, cue;
        private final Method destination, destinationName, duration, seconds;

        GuidanceFields(Class<?> guidedRoute) throws ReflectiveOperationException {
            progress = method(guidedRoute, "e");
            rerouting = field(guidedRoute, "g");
            Class<?> progressType = progress.getReturnType();
            route = field(progressType, "b");
            step = field(progressType, "d");
            stepMeters = field(progressType, "i");
            stepSeconds = field(progressType, "j");
            remainingMeters = field(progressType, "m");
            remainingDuration = field(progressType, "o");
            Class<?> stepType = step.getType();
            maneuverType = field(stepType, "c");
            turnSide = field(stepType, "d");
            turnShape = field(stepType, "e");
            cue = field(stepType, "q");
            destination = method(route.getType(), "v");
            destinationName = method(destination.getReturnType(), "ak", boolean.class);
            duration = method(remainingDuration.getType(), "a");
            seconds = method(duration.getReturnType(), "getSeconds");
        }

        Trip trip(Object guidedRoute, int limit, int format, DirectionsFormat formats) throws ReflectiveOperationException {
            Object progressState = progress.invoke(guidedRoute);
            Trip.Builder trip = new Trip.Builder();
            if (progressState == null || rerouting.getBoolean(guidedRoute)) return trip.setLoading(true).build();

            long now = System.currentTimeMillis() / 1000L * 1000L;
            Object routeState = route.get(progressState);
            Object durationState = remainingDuration.get(progressState);
            int meters = remainingMeters.getInt(progressState);
            if (routeState != null && durationState != null && meters >= 0) {
                Object end = destination.invoke(routeState);
                Object time = duration.invoke(durationState);
                if (end != null && time != null) {
                    String name = (String) destinationName.invoke(end, false);
                    long remaining = (Long) seconds.invoke(time);
                    if (name != null && !name.isEmpty() && remaining >= 0) {
                        trip.addDestination(new Destination.Builder().setName(name).build(), estimate(meters, remaining, now));
                    }
                }
            }

            Object next = step.get(progressState);
            int distance = stepMeters.getInt(progressState);
            int eta = stepSeconds.getInt(progressState);
            if (next == null || distance < 0 || eta < 0) return trip.setLoading(true).build();
            int turn = maneuver(enumName(maneuverType.get(next)), enumName(turnSide.get(next)), enumName(turnShape.get(next)));
            Maneuver.Builder maneuver = new Maneuver.Builder(turn);
            androidx.car.app.model.CarIcon picture = formats.maneuverIcon(format, limit, turn);
            if (picture != null) maneuver.setIcon(picture);
            Step.Builder instruction = new Step.Builder().setManeuver(maneuver.build());
            Object text = cue.get(next);
            String said = text == null ? "" : text.toString();
            // the limit the alert source reads, before Maps' instruction, as the directions format says
            CharSequence shown = formats.cue(format, limit, said);
            if (shown.length() > 0) {
                try {
                    instruction.setCue(shown);
                } catch (IllegalArgumentException e) {
                    // a host library that refuses the sign inside the text: the text form instead
                    instruction.setCue(formats.cue(DirectionsFormat.TEXT, limit, said));
                }
            }
            return trip.addStep(instruction.build(), estimate(distance, eta, now)).build();
        }

        /**
         * The next step as plain values, for DuoAuto: {maneuver type (Maneuver.TYPE_*), metres to
         * it, seconds to it, metres left, seconds left}, and the cue in {@code cueOut[0]}; null
         * while Maps is rerouting or has no step.
         */
        long[] raw(Object guidedRoute, String[] cueOut) throws ReflectiveOperationException {
            Object progressState = progress.invoke(guidedRoute);
            if (progressState == null || rerouting.getBoolean(guidedRoute)) return null;
            Object next = step.get(progressState);
            int distance = stepMeters.getInt(progressState);
            int eta = stepSeconds.getInt(progressState);
            if (next == null || distance < 0 || eta < 0) return null;
            int turn = maneuver(enumName(maneuverType.get(next)), enumName(turnSide.get(next)), enumName(turnShape.get(next)));
            long left = -1;
            Object durationState = remainingDuration.get(progressState);
            if (durationState != null) {
                Object time = duration.invoke(durationState);
                if (time != null) left = (Long) seconds.invoke(time);
            }
            Object text = cue.get(next);
            cueOut[0] = text == null ? "" : text.toString();
            return new long[] {turn, distance, eta, remainingMeters.getInt(progressState), left};
        }

        private static Field field(Class<?> type, String name) throws ReflectiveOperationException {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }

        private static Method method(Class<?> type, String name, Class<?>... args) throws ReflectiveOperationException {
            Method method = type.getDeclaredMethod(name, args);
            method.setAccessible(true);
            return method;
        }

        private static String enumName(Object value) {
            return value instanceof Enum<?> ? ((Enum<?>) value).name() : "";
        }
    }
}
