package io.github.wertos97.extension.hudview;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable route polyline with its total length in metres and traffic jam spans. */
final class RouteData {
    static final RouteData EMPTY = new RouteData(Collections.<Pt>emptyList(), Collections.<TrafficSpan>emptyList());

    final List<Pt> pts;
    final List<TrafficSpan> spans;
    final double totalMeters;

    RouteData(List<Pt> pts) {
        this(pts, Collections.<TrafficSpan>emptyList());
    }

    RouteData(List<Pt> pts, List<TrafficSpan> spans) {
        this.pts = Collections.unmodifiableList(new ArrayList<>(pts));
        this.spans = Collections.unmodifiableList(new ArrayList<>(spans));
        double total = 0.0;
        for (int i = 1; i < this.pts.size(); i++) {
            Pt a = this.pts.get(i - 1);
            Pt b = this.pts.get(i);
            total += Geo.distance(a.lat, a.lon, b.lat, b.lon);
        }
        this.totalMeters = total;
    }

    static final class Pt {
        final double lat;
        final double lon;

        Pt(double lat, double lon) {
            this.lat = lat;
            this.lon = lon;
        }
    }

    static final class TrafficSpan {
        final List<Pt> pts;
        /** 1 slow, 2 heavy, 3 standstill, 4 closed. */
        final int severity;

        TrafficSpan(List<Pt> pts, int severity) {
            this.pts = Collections.unmodifiableList(new ArrayList<>(pts));
            this.severity = severity;
        }
    }
}
