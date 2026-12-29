package app.yair.extension.runcam;

import android.bluetooth.le.ScanRecord;
import android.bluetooth.le.ScanResult;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * A short log of the camera connection steps, shown on the Privacy patches screen for troubleshooting.
 * Kept only in the app's memory: never saved to storage and never sent anywhere. It stays until Android stops the app,
 * which can be a while after the user closes it.
 */
@SuppressWarnings("unused")
public final class ConnectionLog {
    private static final int MAX_LINES = 80;
    private static final int MAX_DEVICES = 20;

    /** A step repeated within this many lines is counted on its old line instead of added again. */
    private static final int REPEAT_WINDOW = 4;

    private static final class Line {
        final String time;
        final String message;
        int count = 1;

        Line(String time, String message) {
            this.time = time;
            this.message = message;
        }
    }

    private static final ArrayDeque<Line> lines = new ArrayDeque<>();
    private static final Set<String> devicesSeen = new HashSet<>();

    private ConnectionLog() {
    }

    public static synchronized void add(String message) {
        int checked = 0;
        for (Iterator<Line> latest = lines.descendingIterator(); latest.hasNext() && checked < REPEAT_WINDOW; checked++) {
            Line line = latest.next();
            if (line.message.equals(message)) {
                line.count++;
                return;
            }
        }
        String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        lines.addLast(new Line(time, message));
        while (lines.size() > MAX_LINES) lines.removeFirst();
    }

    public static synchronized String text() {
        if (lines.isEmpty()) return "Nothing yet. Try connecting to the camera, then come back here.";
        StringBuilder text = new StringBuilder();
        for (Line line : lines) {
            text.append(line.time).append("  ").append(line.message);
            if (line.count > 1) text.append(" (").append(line.count).append(" times)");
            text.append('\n');
        }
        return text.toString();
    }

    // region Bluetooth (flutter_blue_plus plugin)

    /** flutter_blue_plus onMethodCall(): logs the Bluetooth action the app asked for. */
    public static void bluetoothCall(Object methodCall) {
        try {
            String method = FlutterCall.method(methodCall);
            if ("startScan".equals(method)) {
                synchronized (ConnectionLog.class) {
                    devicesSeen.clear();
                }
                add("Bluetooth: searching for the camera");
            } else if ("stopScan".equals(method)) {
                add("Bluetooth: search stopped (" + devicesSeen.size() + " devices seen)");
            } else if ("connect".equals(method)) {
                add("Bluetooth: connecting to the camera");
            } else if ("disconnect".equals(method)) {
                add("Bluetooth: disconnected");
            } else if ("discoverServices".equals(method)) {
                add("Bluetooth: connected, reading camera services");
            } else if ("writeCharacteristic".equals(method)) {
                add("Bluetooth: sent a command to the camera");
            }
        } catch (Throwable ignored) {
        }
    }

    public static void bluetoothResult(ScanResult result) {
        try {
            String address = result.getDevice().getAddress();
            synchronized (ConnectionLog.class) {
                if (devicesSeen.contains(address) || devicesSeen.size() >= MAX_DEVICES) return;
                devicesSeen.add(address);
            }
            ScanRecord record = result.getScanRecord();
            String name = record == null ? null : record.getDeviceName();
            add("Bluetooth: found \"" + (name == null ? "(no name)" : name) + "\", signal " + result.getRssi());
        } catch (Throwable ignored) {
        }
    }

    public static void bluetoothScanFailed(int errorCode) {
        add("Bluetooth: search failed, Android error " + errorCode);
    }

    public static void permissionsAsked(List<String> permissions) {
        add("Asking Android for: " + permissions);
    }

    public static void permissionsAnswered(String[] permissions, int[] results) {
        try {
            StringBuilder text = new StringBuilder("Android answered: ");
            for (int i = 0; i < permissions.length; i++) {
                String name = permissions[i].substring(permissions[i].lastIndexOf('.') + 1);
                boolean granted = i < results.length && results[i] == 0;
                text.append(name).append(granted ? " allowed" : " DENIED").append(i < permissions.length - 1 ? ", " : "");
            }
            add(text.toString());
        } catch (Throwable ignored) {
            add("Android answered: " + Arrays.toString(permissions));
        }
    }

    // endregion
}
