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
    /** The nearest alert ahead, or null. */
    final Alert alert;
    final List<Alert> upcoming;
    final List<Alert> upcomingList;
    static final int RAIL_ALERT_LIMIT = 3;
    static final int RAIL_HORIZON_METERS = 1000;
    private static final int LIST_HORIZON_METERS = 2000;

    static final class Alert {
        final int type;
        final int distance;   // meters
        final int value;      // the new limit of a speed limit alert (type 8); 0 otherwise
        final int severity;   // of a traffic jam (type 6), 1 to 5; 0 otherwise
        final String icon;

        Alert(int type, int distance, int value, int severity) {
            this(type, distance, value, severity, null);
        }

        Alert(int type, int distance, int value, int severity, String icon) {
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
                    && Objects.equals(icon, a.icon);
        }

        @Override public int hashCode() {
            return (((type * 31 + distance) * 31 + value) * 31 + severity) * 31 + Objects.hashCode(icon);
        }
    }

    private WazeData(int speed, int limit, boolean overspeed, boolean averageZone, Alert alert, List<Alert> upcomingList) {
        this.averageZone = averageZone;
        this.speed = speed;
        this.limit = limit;
        this.overspeed = overspeed;
        this.alert = alert;
        this.upcomingList = upcomingList;
        int count = 0;
        while (count < upcomingList.size() && upcomingList.get(count).distance <= RAIL_HORIZON_METERS) count++;
        upcoming = upcomingList.subList(0, count);
    }

    /** No Waze Mod data: the overlay then draws only what other sources (xADAS) give. */
    static final WazeData NONE = new WazeData(-1, 0, false, false, null, Collections.emptyList());

    static WazeData from(Bundle snapshot) {
        int speed = snapshot.containsKey("speed") ? Math.max(0, snapshot.getInt("speed")) : -1;
        int limit = snapshot.getInt("speed_limit", 0);
        List<Alert> alerts = new ArrayList<>();
        Parcelable[] items = snapshot.getParcelableArray("alerts");
        if (items != null) {
            for (Parcelable item : items) {
                if (!(item instanceof Bundle)) continue;
                Bundle alert = (Bundle) item;
                int type = alert.getInt("type", 0);
                int distance = alert.getInt("distance_m", -1);
                if (type <= 0 || distance < 0) continue;
                String icon = alert.getString("icon_base64");
                if (icon != null && (icon.isEmpty() || icon.length() > 16_384)) icon = null;
                alerts.add(new Alert(type, distance, alert.getInt("value", 0), alert.getInt("jam_severity", 0), icon));
            }
        }
        return of(speed, limit, snapshot.getBoolean("overspeed", false), snapshot.getBoolean("avg_zone", false), alerts);
    }

    /** [alerts] in any order; the nearest is kept, and the list keeps one of each kind within 2 km. */
    static WazeData of(int speed, int limit, boolean overspeed, boolean averageZone, List<Alert> alerts) {
        Alert nearest = null;
        List<Alert> candidates = new ArrayList<>(RAIL_ALERT_LIMIT);
        for (Alert entry : alerts) {
            if (nearest == null || entry.distance < nearest.distance) nearest = entry;
            if (entry.distance > LIST_HORIZON_METERS) continue;
            if (entry.type == 8 && (entry.value < 10 || entry.value > 160 || entry.value == limit)) continue;
            candidates.add(entry);
        }
        candidates.sort(Comparator.comparingInt(entry -> entry.distance));
        List<Alert> upcoming = new ArrayList<>(RAIL_ALERT_LIMIT);
        Set<Integer> types = new HashSet<>();
        Set<String> icons = new HashSet<>();
        for (Alert entry : candidates) {
            if (entry.icon != null ? icons.add(entry.icon) : types.add(entry.type)) upcoming.add(entry);
            if (upcoming.size() == RAIL_ALERT_LIMIT) break;
        }
        return new WazeData(speed, limit, overspeed, averageZone, nearest, Collections.unmodifiableList(upcoming));
    }
}
