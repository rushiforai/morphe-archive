package org.ungoogled.car;

import android.os.Bundle;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** What the overlay shows of a Waze Mod Data API snapshot (the keys of its Bundle). */
final class WazeData {
    /** km/h; -1 when unknown. */
    final int speed;
    /** km/h; 0 when none. */
    final int limit;
    final boolean overspeed;
    /** In an average speed zone. */
    final boolean averageZone;
    final List<Alert> upcoming;
    final List<Alert> upcomingList;
    final List<Alert> nearest;
    final List<Alert> phoneRail;
    final int jamLevel;
    static final int RAIL_ALERT_LIMIT = 3;
    static final int RAIL_HORIZON_METERS = 1000;
    private static final int LIST_HORIZON_METERS = 2000;

    static final class Alert {
        final int type;
        final int distance;   // meters
        final int value;      // the new limit of a speed limit alert (type 8); 0 otherwise
        final int severity;   // of a traffic jam (type 6), 1 to 5; 0 otherwise
        final int delayMinutes;
        final String icon;

        Alert(int type, int distance, int value, int severity, String icon, int delayMinutes) {
            this.delayMinutes = delayMinutes;
            this.type = type;
            this.distance = distance;
            this.value = value;
            this.severity = severity;
            this.icon = icon;
        }

        @Override public boolean equals(Object other) {
            if (!(other instanceof Alert)) return false;
            Alert a = (Alert) other;
            return type == a.type && distance == a.distance && value == a.value && severity == a.severity
                    && delayMinutes == a.delayMinutes && Objects.equals(icon, a.icon);
        }

        @Override public int hashCode() {
            return ((((type * 31 + distance) * 31 + value) * 31 + severity) * 31 + delayMinutes) * 31 + Objects.hashCode(icon);
        }
    }

    private WazeData(int speed, int limit, boolean overspeed, boolean averageZone, List<Alert> entries,
                     List<Alert> nearest) {
        this.nearest = Collections.unmodifiableList(nearest);
        this.averageZone = averageZone;
        this.speed = speed;
        this.limit = limit;
        this.overspeed = overspeed;
        List<Alert> list = new ArrayList<>(RAIL_ALERT_LIMIT);
        List<Alert> rail = new ArrayList<>(RAIL_ALERT_LIMIT);
        List<Alert> points = new ArrayList<>(RAIL_ALERT_LIMIT);
        Alert jam = null;
        for (Alert entry : entries) {
            if (entry.type == 6 && jam == null) jam = entry;
            if (list.size() < RAIL_ALERT_LIMIT) list.add(entry);
            if (entry.distance > RAIL_HORIZON_METERS) continue;
            if (rail.size() < RAIL_ALERT_LIMIT) rail.add(entry);
            if (entry.type != 6 && points.size() < RAIL_ALERT_LIMIT) points.add(entry);
        }
        // Waze reserves the last list slot for traffic and tints the phone's V2 line instead.
        if (jam != null && !list.contains(jam)) list.set(RAIL_ALERT_LIMIT - 1, jam);
        jamLevel = jam == null ? 0 : Math.max(1, Math.min(4, jam.severity));
        upcomingList = Collections.unmodifiableList(list);
        upcoming = Collections.unmodifiableList(rail);
        phoneRail = Collections.unmodifiableList(points);
    }

    /** No Waze Mod data: the overlay then draws only what other sources (xADAS) give. */
    static final WazeData NONE = new WazeData(-1, 0, false, false, Collections.emptyList(), Collections.emptyList());

    static WazeData from(Bundle snapshot) {
        return from(snapshot, true);
    }

    static WazeData fromWidget(Bundle snapshot) {
        // The widget has already selected specific signs, including signs that repeat a limit.
        return from(snapshot, false);
    }

    private static WazeData from(Bundle snapshot, boolean filterRepeats) {
        int speed = snapshot.containsKey("speed") ? Math.max(0, snapshot.getInt("speed")) : -1;
        int limit = snapshot.getInt("speed_limit", 0);
        List<Alert> candidates = new ArrayList<>(RAIL_ALERT_LIMIT);
        Parcelable[] alerts = snapshot.getParcelableArray("alerts");
        if (alerts != null) {
            for (Parcelable item : alerts) {
                if (!(item instanceof Bundle)) continue;
                Bundle alert = (Bundle) item;
                int type = alert.getInt("type", 0);
                int distance = alert.getInt("distance_m", -1);
                if (type <= 0 || distance < 0) continue;
                String icon = alert.getString("icon_base64");
                if (icon != null && (icon.isEmpty() || icon.length() > 16_384)) icon = null;
                Alert entry = new Alert(type, distance, alert.getInt("value", 0),
                        alert.getInt("jam_severity", 0), icon, alert.getInt("jam_delay_min", 0));
                if (distance > LIST_HORIZON_METERS) continue;
                if (type == 8 && (entry.value < 10 || entry.value > 160 || filterRepeats && entry.value == limit)) continue;
                candidates.add(entry);
            }
        }
        candidates.sort(Comparator.comparingInt(entry -> entry.distance));
        // V3 can show two successive cameras or limits of the same type.
        List<Alert> nearest = new ArrayList<>(2);
        List<Alert> upcoming = new ArrayList<>(RAIL_ALERT_LIMIT);
        Set<Integer> types = new HashSet<>();
        Set<String> icons = new HashSet<>();
        for (Alert entry : candidates) {
            if (nearest.size() < 2 && !nearest.contains(entry)) nearest.add(entry);
            boolean byIcon = entry.icon != null && entry.type != 6 && entry.type != 8;
            if (!filterRepeats || (byIcon ? icons.add(entry.icon) : types.add(entry.type))) upcoming.add(entry);
        }
        return new WazeData(speed, limit, snapshot.getBoolean("overspeed", false),
                snapshot.getBoolean("avg_zone", false), upcoming, nearest);
    }
}
