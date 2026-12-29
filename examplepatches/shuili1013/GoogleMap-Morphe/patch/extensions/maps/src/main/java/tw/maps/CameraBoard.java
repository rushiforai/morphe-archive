package tw.maps;

import tw.maps.CameraAheadView.Average;
import tw.maps.CameraAheadView.Badge;

/**
 * What there is to show at the speedometer, out of the next camera and the average speed zones: up to two badges, the
 * average and the limit. A zone has a badge of its own that stays from before its start until after its end, whatever
 * cameras come and go meanwhile. Nothing of Maps in here, and nothing of how it is drawn.
 */
final class CameraBoard {
    /** The metres to a zone, or what is left of it, or that it has ended; and those to the next camera. Null for none. */
    final Badge zone, camera;
    /** Null where it is not known. */
    final Average average;
    /** Or -1. */
    final int limit;

    CameraBoard(CameraAhead ahead, ZoneWatch zones, boolean chinese) {
        ZoneWatch.Inside in = zones.inside;
        ZoneWatch.Ended ended = zones.ended;
        // Inside a zone another camera is what matters only once it has been announced.
        CameraAhead.Item next = in == null || ahead.announced ? ahead.next : null;
        boolean start = next != null && next.place.kind == CameraPlace.Kind.ZONE;
        // One zone after another: that begins where this one ends, which is shown.
        if (in != null && start) next = null;
        Badge at = next == null ? null : away(next.place.kind, next.place.spoken(chinese), ahead.distance, chinese);
        if (in != null) zone = away(CameraPlace.Kind.ZONE, chinese ? "區間測速終點" : "End of the average speed check", in.remaining, chinese);
        else if (ended != null) zone = chinese ? new Badge(CameraPlace.Kind.ZONE, "區間", "結束", true, "區間測速結束") : new Badge(CameraPlace.Kind.ZONE, "Zone", "end", true, "Average speed check ended");
        else zone = start ? at : null;
        camera = at == zone ? null : at;
        average = in != null ? average(in.average, in.sure, in.over, chinese) : ended != null ? average(ended.average, ended.sure, ended.over, chinese) : null;
        int limit = sign(ahead, zones);
        this.limit = limit <= 0 && ended != null && ended.match.zone.limit > 0 ? ended.match.zone.limit : limit;
    }

    /** The limit that applies, all through a zone that of the zone; or -1. */
    static int sign(CameraAhead ahead, ZoneWatch zones) {
        ZoneWatch.Inside in = zones.inside;
        return in != null && in.match.zone.limit > 0 ? in.match.zone.limit : ahead.limit;
    }

    private static Badge away(CameraPlace.Kind kind, String what, int metres, boolean chinese) {
        String text = CameraAhead.text(metres, chinese);
        String[] away = text.split(" ");
        return new Badge(kind, away[0], away[1], false, what + ", " + text);
    }

    private static Average average(int average, boolean sure, boolean over, boolean chinese) {
        return average < 0 ? null : new Average(average, chinese ? sure ? "平均" : "約平均" : sure ? "average" : "approx.", over);
    }
}
