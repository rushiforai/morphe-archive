package app.dutchpharaoh.extension.gearslip;

import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Android Auto asks the car for navigation focus (NavFocusRequest, control message 13) when it starts
 * navigating; the car then shows the projected turns on its dashboard. Gearslip sends the turns, but never
 * asks for the focus.
 */
@SuppressWarnings("unused")
public final class ClusterNavFocusPatch {
    private static final int NAV_FOCUS_REQUEST = 13;
    private static final int NAV_FOCUS_NATIVE = 1;
    private static final int NAV_FOCUS_PROJECTED = 2;

    private static final int STATUS_NOT_NAVIGATING = 2;

    private static final int NAVIGATION_NOTIFICATION = 0x8006;
    private static final int NAVIGATION_CURRENT_POSITION = 0x8007;

    private static boolean projected;
    /** The ClusterNav of the current car session: Gearslip makes a new one for every connection. */
    private static WeakReference<Object> session = new WeakReference<>(null);
    private static String sentStep;
    private static String sentPosition;
    private static long sentStepAt;
    private static long sentPositionAt;

    /** Unchanged turn data is sent again after this long, in case the car missed it (e.g. before it started the cluster). */
    private static final long RESEND_MS = 5000;

    private ClusterNavFocusPatch() {
    }

    /**
     * The car stops the cluster when a route ends and the focus goes back to it, and starts it again only
     * once it hands the focus to the phone. With the cluster stopped Gearslip sends no status, so a new route
     * asks for the focus here.
     */
    public static void beforeTick(Object clusterNav) {
        try {
            checkSession(clusterNav);
            if (projected) return;
            Class<?> type = clusterNav.getClass();
            if (!type.getField("running").getBoolean(clusterNav)) return;
            if (type.getField("updatesRequested").getBoolean(clusterNav)) return;
            Object current = currentTurn();
            if (current == null) return;
            requestFocus(clusterNav, true);
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "beforeTick", t);
        }
    }

    /** NavTurn.current(): current(boolean routeOnly) since Gearslip 0.5, current() before. */
    private static Object currentTurn() throws Exception {
        Class<?> companion = Class.forName("app.seb3thehacker.gearslip.car.NavTurn$Companion");
        try {
            return companion.getMethod("current", boolean.class).invoke(null, false);
        } catch (NoSuchMethodException e) {
            return companion.getMethod("current").invoke(null);
        }
    }

    /** @param status the navigation status just sent: 1 navigating, 2 not navigating, 3 rerouting */
    public static void statusSent(Object clusterNav, int status) {
        try {
            checkSession(clusterNav);
            // A status is sent when it changes, and again when the car (re)starts the cluster: send the turn data anew.
            sentStep = null;
            sentPosition = null;
            boolean navigating = status != STATUS_NOT_NAVIGATING;
            if (navigating == projected) return;
            requestFocus(clusterNav, navigating);
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "statusSent", t);
        }
    }

    /**
     * Gearslip keeps running between car connections, and so does this state. A new connection (a new
     * ClusterNav) starts without the focus: the car does not know about the old one, so a route that is
     * still running when the phone connects again must ask for the focus anew.
     */
    private static synchronized void checkSession(Object clusterNav) {
        if (session.get() == clusterNav) return;
        session = new WeakReference<>(clusterNav);
        projected = false;
        sentStep = null;
        sentPosition = null;
    }

    private static void requestFocus(Object clusterNav, boolean navigating) throws Exception {
        projected = navigating;
        sentStep = null;
        sentPosition = null;
        Object runner = runner(clusterNav);
        if (runner == null) return;
        int focus = navigating ? NAV_FOCUS_PROJECTED : NAV_FOCUS_NATIVE;
        byte[] message = {0x08, (byte) focus}; // field 1 (focus type), varint
        Method send = runner.getClass().getMethod("send", int.class, byte[].class, boolean.class, int.class, int.class);
        send.invoke(runner, NAV_FOCUS_REQUEST, message, true, 0, 0);
        log("cluster: -> NavFocusRequest(" + (navigating ? "PROJECTED" : "NATIVE") + ")");
    }

    /** The step as a NavigationNotification (0x8006): {1 step {1 maneuver {1 type, 2 exit, 3 angle}, 2 {1 cue}, 4 {1 road}}} */
    public static void sendStep(Object clusterNav, Object step) {
        try {
            if (step == null) return;
            Object maneuver = call(step, "getManeuver");
            ByteArrayOutputStream maneuverBytes = new ByteArrayOutputStream();
            int type = 0;
            if (maneuver != null) {
                type = (Integer) call(maneuver, "getType");
                varint(maneuverBytes, 1, type);
                int exit = (Integer) call(maneuver, "getRoundaboutExitNumber");
                if (exit > 0) varint(maneuverBytes, 2, exit);
                int angle = (Integer) call(maneuver, "getRoundaboutExitAngle");
                if (angle > 0) varint(maneuverBytes, 3, angle);
            }
            String cue = text(call(step, "getCue"));
            String road = text(call(step, "getRoad"));
            if (road.isEmpty()) road = cue;
            if (cue.isEmpty()) cue = road;

            String key = type + "|" + cue + "|" + road;
            long now = android.os.SystemClock.elapsedRealtime();
            if (key.equals(sentStep) && now - sentStepAt < RESEND_MS) return;
            boolean changed = !key.equals(sentStep);
            sentStep = key;
            sentStepAt = now;

            ByteArrayOutputStream stepBytes = new ByteArrayOutputStream();
            bytes(stepBytes, 1, maneuverBytes.toByteArray());
            bytes(stepBytes, 2, stringMessage(cue));
            bytes(stepBytes, 4, stringMessage(road));
            ByteArrayOutputStream message = new ByteArrayOutputStream();
            bytes(message, 1, stepBytes.toByteArray());
            send(clusterNav, NAVIGATION_NOTIFICATION, message.toByteArray());
            if (changed) log("cluster: -> step maneuver=" + type + " road=\"" + road + "\"");
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "sendStep", t);
        }
    }

    /** The distance to the step as a NavigationCurrentPosition (0x8007): {1 {1 {1 meters, 2 text, 3 unit}, 2 seconds}} */
    public static void sendPosition(Object clusterNav, Object distance, Long secondsToStep) {
        try {
            if (distance == null) return;
            double display = (Double) call(distance, "getDisplayDistance");
            int unit = (Integer) call(distance, "getDisplayUnit");
            double factor;
            switch (unit) {
                case 2: case 3: factor = 1000; break;
                case 4: case 5: factor = 1609.344; break;
                case 6: factor = 0.3048; break;
                case 7: factor = 0.9144; break;
                default: factor = 1; break;
            }
            int meters = (int) Math.round(display * factor);
            boolean oneDecimal = unit == 3 || unit == 5;
            String text = String.format(Locale.getDefault(), oneDecimal ? "%.1f" : "%.0f", display);
            long seconds = secondsToStep == null ? -1 : secondsToStep;

            String key = text + "|" + unit + "|" + seconds;
            long now = android.os.SystemClock.elapsedRealtime();
            if (key.equals(sentPosition) && now - sentPositionAt < RESEND_MS) return;
            sentPosition = key;
            sentPositionAt = now;

            ByteArrayOutputStream distanceBytes = new ByteArrayOutputStream();
            varint(distanceBytes, 1, meters);
            string(distanceBytes, 2, text);
            varint(distanceBytes, 3, unit);
            ByteArrayOutputStream stepDistance = new ByteArrayOutputStream();
            bytes(stepDistance, 1, distanceBytes.toByteArray());
            if (seconds >= 0) varint(stepDistance, 2, seconds);
            ByteArrayOutputStream message = new ByteArrayOutputStream();
            bytes(message, 1, stepDistance.toByteArray());
            send(clusterNav, NAVIGATION_CURRENT_POSITION, message.toByteArray());
        } catch (Throwable t) {
            Log.e("DutchPharaoh", "sendPosition", t);
        }
    }

    private static void send(Object clusterNav, int type, byte[] payload) throws Exception {
        Object lambda = clusterNav.getClass().getField("sendOnChannel").get(clusterNav);
        lambda.getClass().getMethod("invoke", Object.class, Object.class).invoke(lambda, type, payload);
    }

    private static Object call(Object target, String method) throws Exception {
        return target.getClass().getMethod(method).invoke(target);
    }

    private static String text(Object carText) {
        return carText == null ? "" : carText.toString();
    }

    private static byte[] stringMessage(String text) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        string(out, 1, text);
        return out.toByteArray();
    }

    private static void rawVarint(ByteArrayOutputStream out, long value) {
        while ((value & ~0x7FL) != 0) {
            out.write((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        out.write((int) value);
    }

    private static void varint(ByteArrayOutputStream out, int field, long value) {
        rawVarint(out, (long) field << 3);
        rawVarint(out, value);
    }

    private static void bytes(ByteArrayOutputStream out, int field, byte[] value) throws IOException {
        rawVarint(out, ((long) field << 3) | 2);
        rawVarint(out, value.length);
        out.write(value);
    }

    private static void string(ByteArrayOutputStream out, int field, String value) throws IOException {
        bytes(out, field, value.getBytes(StandardCharsets.UTF_8));
    }

    private static Object runner(Object clusterNav) throws Exception {
        Object lambda = clusterNav.getClass().getField("sendOnChannel").get(clusterNav);
        if (lambda == null) return null;
        for (Field field : lambda.getClass().getDeclaredFields()) {
            if (field.getType().getName().equals("app.seb3thehacker.gearslip.GearslipRunner")) {
                field.setAccessible(true);
                return field.get(lambda);
            }
        }
        return null;
    }

    private static void log(String message) {
        Log.i("DutchPharaoh", message);
        try {
            Class.forName("app.seb3thehacker.gearslip.GearslipLog")
                    .getMethod("write", String.class, String.class, String.class)
                    .invoke(null, "I", message, "APP");
        } catch (Throwable ignored) {
        }
    }
}
