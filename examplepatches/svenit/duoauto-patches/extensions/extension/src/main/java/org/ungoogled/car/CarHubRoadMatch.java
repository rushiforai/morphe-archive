package org.ungoogled.car;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** The server's last road match and the recent fixes, written after the position in each probe. */
final class CarHubRoadMatch {
    private static final long TRACE_WINDOW_MS = 10_000L;
    private static final long MATCH_TTL_MS = 15_000L;
    private long segmentId;
    private int direction;
    private double latitude, longitude, matchedAtMs;
    private long receivedAtMs;
    private final ArrayDeque<double[]> trace = new ArrayDeque<>();

    void addLocation(double lat, double lng, float accuracyM, long elapsedMs) {
        if (!Double.isFinite(lat) || Math.abs(lat) > 90 || !Double.isFinite(lng) || Math.abs(lng) > 180
                || !Float.isFinite(accuracyM) || accuracyM <= 0 || elapsedMs <= 0) return;
        if (!trace.isEmpty() && elapsedMs <= trace.getLast()[3]) return;
        trace.addLast(new double[]{lat, lng, accuracyM, elapsedMs});
        while (!trace.isEmpty() && elapsedMs - trace.getFirst()[3] > TRACE_WINDOW_MS) trace.removeFirst();
        while (trace.size() > 32) trace.removeFirst();
    }

    void accept(long id, String travelDirection, double lat, double lng, double matchedAt, long receivedAt) {
        if (id <= 0 || id > 0xffffffffL || !("FWD".equals(travelDirection) || "REV".equals(travelDirection))
                || !Double.isFinite(lat) || Math.abs(lat) > 90 || !Double.isFinite(lng) || Math.abs(lng) > 180
                || !Double.isFinite(matchedAt) || matchedAt <= 0) {
            clear();
            return;
        }
        segmentId = id;
        direction = "FWD".equals(travelDirection) ? 1 : 2;
        latitude = lat;
        longitude = lng;
        matchedAtMs = matchedAt;
        receivedAtMs = receivedAt;
    }

    /** Position, radius, heading, speed, the road match, the accuracy, then up to 3 recent fixes. */
    byte[] encode(double lat, double lng, float radiusM, float heading, float speedKph, long nowMs, float accuracyM) {
        List<double[]> recent = new ArrayList<>();
        for (double[] point : trace) {
            if (nowMs >= point[3] && nowMs - point[3] <= TRACE_WINDOW_MS && (point[0] != lat || point[1] != lng)) {
                recent.add(point);
            }
        }
        if (recent.size() > 3) {
            List<double[]> sampled = new ArrayList<>();
            sampled.add(recent.get(0));
            sampled.add(recent.get(recent.size() / 2));
            sampled.add(recent.get(recent.size() - 1));
            recent = sampled;
        }
        ByteBuffer bytes = ByteBuffer.allocate(65 + recent.size() * 24).order(ByteOrder.LITTLE_ENDIAN);
        bytes.putDouble(lat).putDouble(lng).putFloat(radiusM).putFloat(heading).putFloat(speedKph);
        if (segmentId > 0 && nowMs >= receivedAtMs && nowMs - receivedAtMs <= MATCH_TTL_MS) {
            bytes.putInt((int) segmentId).putInt(direction);
            bytes.putDouble(latitude).putDouble(longitude).putDouble(matchedAtMs);
        }
        bytes.position(60);
        bytes.putFloat(accuracyM).put((byte) recent.size());
        for (double[] point : recent) {
            bytes.putDouble(point[0]).putDouble(point[1]);
            bytes.putFloat((float) (nowMs - point[3])).putFloat((float) point[2]);
        }
        return bytes.array();
    }

    void clear() {
        segmentId = 0;
        receivedAtMs = 0;
        trace.clear();
    }
}
