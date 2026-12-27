package tw.maps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import tw.maps.SpeedCameraData.Camera;

/**
 * What stands at one place along a route: one camera, or several of either list so close together that they are
 * shown and announced as one. No Android and nothing of Maps in here.
 */
final class CameraPlace {
    /** Each has its own icon. */
    enum Kind { SPEED, ENFORCEMENT, ZONE }

    /** The words of tech_enforcement.py, the most important first, with what to call them. */
    private static final String[][] NAMES = {
            {"red", "闖紅燈", "red light"}, {"speed", "測速", "speed"}, {"pedestrian", "未停讓行人", "yield to pedestrians"},
            {"wrongway", "逆向行駛", "wrong way"}, {"lane", "未依標線行駛", "lane markings"}, {"turn", "違規轉彎", "illegal turns"},
            {"ban", "禁行車種", "banned vehicles"}, {"box", "未淨空路口", "keep junction clear"},
            {"sidewalk", "占用人行道", "footpath"}, {"belt", "未繫安全帶", "seat belts"}, {"junction", "路口違規", "junction"},
    };
    private static final int MAX_NAMED = 2;

    /** Metres from the start of the route. */
    final double metres;
    /** The first is the one it is known by. */
    final List<Camera> cameras;
    final Kind kind;
    /** Whether speed is measured there, and the limit in km/h, or 0 when unknown. */
    final boolean speed;
    final int limit;
    /** Of which this is the start, or null: a zone whose length is not known is a place like any other. */
    final RouteZones.Match zone;
    /** Whether this is where [zone] ends: a mark on the map and nothing else, with no camera to warn of. */
    final boolean end;

    CameraPlace(double metres, List<Camera> cameras) { this(metres, cameras, null, false); }

    private CameraPlace(double metres, List<Camera> cameras, RouteZones.Match match, boolean end) {
        this.metres = metres;
        this.end = end;
        this.zone = match;
        this.cameras = Collections.unmodifiableList(cameras);
        Set<String> kinds = kinds();
        boolean zone = match != null || kinds.contains("average");
        speed = zone || kinds.contains("speed");
        kind = zone ? Kind.ZONE : kinds.size() == 1 && speed ? Kind.SPEED : Kind.ENFORCEMENT;
        int limit = match == null ? 0 : match.zone.limit;
        for (Camera c : cameras) if (limit == 0 && measures(c)) limit = c.limit;
        this.limit = limit;
    }

    private static boolean measures(Camera c) { return c.kinds.contains("speed") || c.kinds.contains("average"); }

    private Set<String> kinds() {
        Set<String> kinds = new LinkedHashSet<>();
        for (Camera c : cameras) kinds.addAll(c.kinds);
        return kinds;
    }

    List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (Camera c : cameras) ids.add(c.id);
        return ids;
    }

    /** Whether it is still to be shown with only one of the two switched on. */
    boolean wanted(boolean speedCameras, boolean enforcement) {
        if (zone != null) return speedCameras;
        for (Camera c : cameras) if (c.local ? enforcement : speedCameras) return true;
        return false;
    }

    String title(boolean chinese) {
        if (end) return chinese ? "區間測速終點" : "End of the average speed check";
        String title;
        switch (kind) {
            case ZONE: title = chinese ? "區間測速" : "Average speed check"; break;
            case SPEED: title = chinese ? "測速照相" : "Speed camera"; break;
            default: title = enforcement(chinese);
        }
        return speed && limit > 0 ? title + (chinese ? " 速限 " : " ") + limit + " km/h" : title;
    }

    private String enforcement(boolean chinese) {
        Set<String> kinds = kinds();
        List<String> named = new ArrayList<>();
        for (String[] name : NAMES) if (kinds.contains(name[0])) named.add(name[chinese ? 1 : 2]);
        if (!chinese) {
            return named.isEmpty() ? "Traffic enforcement" : "Enforcement: "
                    + String.join(", ", named.subList(0, Math.min(MAX_NAMED, named.size()))) + (named.size() > MAX_NAMED ? " etc." : "");
        }
        if (named.isEmpty()) return "科技執法";
        // As people call them; the others are what one is caught for.
        if (kinds.contains("red") && named.size() == 1) return "科技執法 闖紅燈照相";
        if (kinds.contains("red") && speed && named.size() == 2) return "科技執法 闖紅燈測速照相";
        return "科技執法 " + named.get(0) + (named.size() > 1 ? "等 " + named.size() + " 項" : "");
    }

    /** Whose data it is, as its licence asks for. */
    String source(boolean chinese) {
        boolean national = false, local = false;
        for (Camera c : cameras) {
            national |= c.national;
            local |= c.county;
        }
        return (chinese ? "資料來源：" : "Source: ") + (national ? "警政署" : "") + (national && local ? "、" : "") + (local ? "縣市警察局" : "");
    }

    /** The line under the title: how long a zone is, and the source. */
    String about(boolean chinese) {
        if (zone == null) return source(chinese);
        double length = Double.isNaN(zone.zone.length) ? zone.to - zone.from : zone.zone.length;
        return (chinese ? "全長 " : "") + CameraAhead.text((int) length, chinese) + (chinese ? " · " : " long · ")
                + source(chinese).replace("資料來源", "來源");  // or it takes two lines
    }

    /** The start of a zone on the route, with the [rows] it was made from. */
    static CameraPlace start(RouteZones.Match match, List<Camera> rows) { return new CameraPlace(match.from, rows, match, false); }

    /** The end of one, or null where the route does not get there. */
    static CameraPlace end(RouteZones.Match match, List<Camera> rows, double routeLength) {
        return match.leaves || match.to >= routeLength || rows.isEmpty() ? null : new CameraPlace(match.to, rows, match, true);
    }

    /** As below, with the [starts] of zones; what else stands there is one place with them. */
    static List<CameraPlace> of(List<CameraPlace> starts, List<RouteCameras.Pass> cameras, List<RouteCameras.Pass> tech) {
        List<CameraPlace> out = new ArrayList<>();
        List<List<RouteCameras.Pass>> rest = Arrays.asList(new ArrayList<>(cameras), new ArrayList<>(tech));
        for (CameraPlace start : starts) {
            Set<Camera> all = new LinkedHashSet<>(start.cameras);
            for (List<RouteCameras.Pass> list : rest) {
                for (RouteCameras.Pass p : list) if (start.at(p)) all.add(p.camera);
                list.removeIf(start::at);
            }
            out.add(new CameraPlace(start.metres, new ArrayList<>(all), start.zone, false));
        }
        out.addAll(of(rest.get(0), rest.get(1)));
        out.sort((a, b) -> Double.compare(a.metres, b.metres));
        return out;
    }

    private boolean at(RouteCameras.Pass p) { return Math.abs(p.metres - metres) <= SpeedCameraAlerter.TECH_SAME_PLACE_M; }

    /** Every camera in order along the route, those of a place together. */
    static List<CameraPlace> of(List<RouteCameras.Pass> cameras, List<RouteCameras.Pass> tech) {
        // Speed cameras first, which are the ones the other list repeats.
        List<List<RouteCameras.Pass>> places = new ArrayList<>();
        for (List<RouteCameras.Pass> list : Arrays.asList(cameras, tech)) {
            for (RouteCameras.Pass p : list) {
                List<RouteCameras.Pass> here = null;
                for (List<RouteCameras.Pass> place : places) {
                    if (Math.abs(place.get(0).metres - p.metres) <= SpeedCameraAlerter.TECH_SAME_PLACE_M) {
                        here = place;
                        break;
                    }
                }
                if (here == null) places.add(here = new ArrayList<>());
                here.add(p);
            }
        }
        List<CameraPlace> out = new ArrayList<>();
        for (List<RouteCameras.Pass> place : places) {
            Set<Camera> each = new LinkedHashSet<>();
            for (RouteCameras.Pass p : place) each.add(p.camera);
            out.add(new CameraPlace(place.get(0).metres, new ArrayList<>(each)));
        }
        out.sort((a, b) -> Double.compare(a.metres, b.metres));
        return out;
    }
}
