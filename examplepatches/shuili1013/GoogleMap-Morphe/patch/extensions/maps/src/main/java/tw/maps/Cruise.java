package tw.maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tw.maps.SpeedCameraData.Camera;

/**
 * What is ahead while driving without a destination. There is no route to look along, so it is what stands on the line
 * being driven and watches that direction, as in {@link SpeedCameraAlerter}. The metres are those driven so far, which
 * makes it look like a route to {@link CameraAhead}. No Android and nothing of Maps in here.
 */
final class Cruise {
    /** Without news for this long, or further on by this much at once, it begins anew. */
    private static final long GAP_MS = 10_000;
    private static final double JUMP_M = 300;
    /** So close it is not looked for any more: the pole beside the road is no longer ahead, and only driving on counts. */
    private static final double CLOSE_M = 60;
    /** It stays this long after it was passed, so that this can be told. */
    private static final double BEHIND_M = 60;
    /** Turned by more than this, it was another road. */
    private static final double TURNED = 50;
    /** The start of a zone is where its first camera is, give or take this. */
    private static final double START_M = 60;
    /** 250 km/h. In a zone a tunnel is no new beginning, as long as this could have been driven in it. */
    private static final double MAX_SPEED = 250 / 3.6;
    private static final long TUNNEL_MS = 600_000;

    private static final class Held {
        final CameraAhead.Item item;
        final double heading;

        Held(CameraAhead.Item item, double heading) {
            this.item = item; this.heading = heading;
        }
    }

    private double lat = Double.NaN, lng, heading = Double.NaN;
    private long before;
    private Set<String> seen = new HashSet<>();
    private List<Held> held = new ArrayList<>();
    /** How many metres have been driven. */
    double driven;
    /** The zone whose start was driven past, in those metres, until its end has been told or another road was taken; or null. */
    RouteZones.Match zone;
    /** How near its end was the last time, in a straight line. */
    private double toEnd;

    void clear() {
        lat = heading = Double.NaN;
        driven = 0;
        seen = new HashSet<>();
        held = new ArrayList<>();
        zone = null;
    }

    /**
     * Either list may be null, when it is switched off, and so may [zones]. [speed] in m/s and [towards] in degrees, or
     * NaN; in order of distance.
     */
    List<CameraAhead.Item> update(SpeedCameraData cameras, SpeedCameraData tech, SpeedZones zones, double lat, double lng, double speed, double towards, long now) {
        double moved = Double.isNaN(this.lat) ? 0 : SpeedCameraAlerter.metres(this.lat, this.lng, lat, lng);
        boolean gap = now - before > GAP_MS || moved > JUMP_M;
        if (gap && (zone == null || now - before > TUNNEL_MS || moved > JUMP_M + MAX_SPEED * (now - before) / 1000)) {
            clear();
            moved = 0;
        }
        if (zone != null && (zones == null || driven >= zone.to)) zone = null;
        before = now;
        this.lat = lat;
        this.lng = lng;
        driven += moved;
        // Standing still there is no direction, and it is the one from before.
        if (!Double.isNaN(towards) && (speed >= 2 || Double.isNaN(heading))) heading = towards;
        if (Double.isNaN(heading)) return new ArrayList<>();

        Set<String> found = new HashSet<>();
        List<CameraPlace> places = CameraPlace.of(
                ahead(cameras, speed, SpeedCameraAlerter.SECONDS_AHEAD, SpeedCameraAlerter.MIN_REACH_M, SpeedCameraAlerter.MAX_REACH_M, found),
                ahead(tech, speed, SpeedCameraAlerter.TECH_SECONDS_AHEAD, SpeedCameraAlerter.TECH_MIN_REACH_M, SpeedCameraAlerter.TECH_MAX_REACH_M, found));
        seen = found;

        Map<Long, Held> next = new HashMap<>();
        for (CameraPlace place : places) {
            long id = id(place);
            next.put(id, new Held(new CameraAhead.Item(id, (int) Math.round(place.metres), place), heading));
        }
        for (Held old : held) {
            double left = old.item.metres - driven;
            if (left > CLOSE_M || left < -BEHIND_M || turned(old.heading, heading) > TURNED) continue;
            next.put(old.item.id, old);
        }
        inside(zones);
        // Its other cameras say nothing new in there.
        if (zone != null) next.values().removeIf(h -> h.item.metres > driven && within(h.item.place));
        held = new ArrayList<>(next.values());
        held.sort((a, b) -> Integer.compare(a.item.metres, b.item.metres));
        List<CameraAhead.Item> items = new ArrayList<>();
        for (Held h : held) items.add(h.item);
        return items;
    }

    private boolean within(CameraPlace place) {
        if (place.kind != CameraPlace.Kind.ZONE) return false;
        for (Camera c : place.cameras) if (zone.zone.covers(c)) return true;
        return false;
    }

    /** Enters the zone whose start has just been passed, and leaves the one whose road this can no longer be. */
    private void inside(SpeedZones zones) {
        if (zones == null) return;
        for (Held h : held) {
            // Passed since the last time, on the same road: [held] is still what was ahead then.
            double left = h.item.metres - driven;
            if (left > 0 || left < -JUMP_M || h.item.place.kind != CameraPlace.Kind.ZONE || turned(h.heading, heading) > TURNED) continue;
            if (zone != null && zone.from >= h.item.metres) continue;
            SpeedZone from = from(h, zones);
            if (from == null) continue;
            zone = new RouteZones.Match(from, h.item.metres, h.item.metres + from.length, false, false);
            toEnd = Double.NaN;
        }
        if (zone == null) return;
        SpeedZone z = zone.zone;
        double at = driven - zone.from;
        // The posts are rounded, and the road is as long as it was driven: the end is where it stands.
        boolean here = Math.abs(z.at - z.length) <= START_M;
        if (here || Math.abs(z.farAt - z.length) <= START_M) {
            double before = toEnd;
            toEnd = SpeedCameraAlerter.metres(lat, lng, here ? z.lat : z.farLat, here ? z.lng : z.farLng);
            if (before <= START_M && toEnd > before && driven < zone.to) {
                zone = new RouteZones.Match(z, zone.from, driven, false, false);
                return;
            }
        }
        if (off(z, at, z.lat, z.lng, z.at) || off(z, at, z.farLat, z.farLng, z.farAt)) zone = null;
    }

    /** Whether a position [road] metres from the start is further off than the road to it is long. */
    private boolean off(SpeedZone z, double at, double lat, double lng, double road) {
        return SpeedCameraAlerter.metres(this.lat, this.lng, lat, lng) > Math.abs(road - at) + SpeedZones.tolerance(z.length);
    }

    /** The zone that begins at this place and is driven this way, or null; also where too little is known of it. */
    private static SpeedZone from(Held h, SpeedZones zones) {
        for (SpeedZone z : zones.zones) {
            // Without a second position nothing would tell that the road was left.
            if (Double.isNaN(z.length) || Double.isNaN(z.farAt) || turned(z.heading, h.heading) > 90) continue;
            boolean here = Math.abs(z.at) <= START_M;
            if (!here && Math.abs(z.farAt) > START_M) continue;
            double lat = here ? z.lat : z.farLat, lng = here ? z.lng : z.farLng;
            for (Camera c : h.item.place.cameras) {
                if (c.type == SpeedCameraData.Type.ZONE && SpeedCameraAlerter.metres(lat, lng, c.lat, c.lng) <= START_M) return z;
            }
        }
        return null;
    }

    /** Those that were ahead the last time as well: at a bend many are for a moment. */
    private List<RouteCameras.Pass> ahead(SpeedCameraData data, double speed, double seconds, double least, double most, Set<String> found) {
        List<RouteCameras.Pass> out = new ArrayList<>();
        double reach = Double.isNaN(speed) ? least : Math.max(least, Math.min(most, speed * seconds));
        // Once it is there it does not go away because the car gets slower.
        for (Camera c : SpeedCameraAlerter.ahead(data, lat, lng, heading, most)) {
            double metres = SpeedCameraAlerter.ahead(c, lat, lng, heading);
            boolean known = seen.contains(c.id);
            if (metres > reach && !known) continue;
            found.add(c.id);
            if (known) out.add(new RouteCameras.Pass(c, driven + metres, 0, heading));
        }
        return out;
    }

    /** The same for the same place as long as one camera of it is the same, and above 0. */
    private static long id(CameraPlace place) {
        String first = null;
        for (String id : place.ids()) if (first == null || id.compareTo(first) < 0) first = id;
        return (first.hashCode() & 0x7FFFFFFFL) + 1;
    }

    private static double turned(double a, double b) { return Math.abs(((a - b) % 360 + 540) % 360 - 180); }
}
