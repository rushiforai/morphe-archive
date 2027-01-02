package tw.maps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * On which level a camera stands, by its address: up on an expressway or a freeway, or on the streets beneath. Both only
 * where that is beyond doubt; junctions, ramps and bridges mostly are not.
 *
 * With the steps of a route it says whether that passes on the other level. Whenever in doubt it does not, and the
 * camera is announced: an expressway may have crossings of its own, and a street may be another name for it.
 */
final class CameraRoad {
    static final CameraRoad UNKNOWN = new CameraRoad("", "", Collections.emptyList());

    /** The steps this far before and after the camera count too, as nobody knows how exactly they begin. */
    private static final double AROUND_M = 150;
    /** A step up a ramp begins down in the street. */
    private static final double RAMP_M = 300;

    private static final Pattern EXPRESSWAY = Pattern.compile("國道[一二三四五六七八九十\\d]+號?[甲乙]?|[台臺](?:6[1-8]|7[2-8]|8[2-8])(?!\\d)[甲乙丙丁戊己庚辛壬癸]?線?");
    private static final Pattern STREET = Pattern.compile("[\\u4e00-\\u9fff]{1,6}?(?:大道|公路|路|街)(?:[一二三四五六七八九十\\d]+段)?|(?:[台臺縣市]道?)\\d+ ?[甲乙丙丁戊己庚辛壬癸]?線|\\d+ ?[甲乙丙丁戊己庚辛壬癸]?(?:縣道|市道)");
    /** What may be on either level, or between them. */
    private static final Pattern BETWEEN = Pattern.compile("匝道|交流道|閘道|聯絡道|連絡道|環道|隧道|上方|橋(?!墩)|涵洞");
    private static final Pattern BENEATH = Pattern.compile("高架下|高架道路下|線下|下方|橋墩");
    private static final Pattern CROSSING = Pattern.compile("口|平面|側|慢車道|與|、");
    /** Streets that may be the expressway by another name, in either language. */
    private static final Pattern ALIAS = Pattern.compile("快速|高架|公路|西濱|濱海|環道|express|expwy|freeway|highway|elevated|viaduct|xibin|binhai|coast");
    /** Those with traffic lights somewhere, by OpenStreetMap in December 2026; branches have them as well. */
    private static final Pattern CROSSINGS = Pattern.compile("T(?:61|63|66|72|76|82|84|86|\\d\\d[甲乙丙丁戊己庚辛壬癸])");

    /** What only a road above the streets is called, in either language. */
    private static final Pattern ABOVE = Pattern.compile("快速|高架|express|expwy|freeway|elevated|viaduct");

    /** The expressway it is up on, as RoadNames writes it, or "". */
    final String expressway;
    /** The expressway it is said to be beneath, or "". */
    final String beneath;
    /** The streets it is on, or none if it may be up on an expressway. */
    final List<String> streets;

    private CameraRoad(String expressway, String beneath, List<String> streets) {
        this.expressway = expressway; this.beneath = beneath; this.streets = streets;
    }

    /** [place] is the address without county and district. */
    static CameraRoad of(String place) {
        // Where the traffic goes is not where the camera is.
        String s = place.replaceAll("往[^)）]*", "").replaceAll("\\s", "");
        Set<String> up = new LinkedHashSet<>(), streets = new LinkedHashSet<>();
        Matcher m = EXPRESSWAY.matcher(s);
        while (m.find()) up.add(RoadNames.read(m.group().startsWith("國") || m.group().endsWith("線") ? m.group() : m.group() + "線"));
        m = STREET.matcher(EXPRESSWAY.matcher(s).replaceAll(" ").replaceAll("(?:西濱|萬瑞)?快速(?:公路|道路)", " "));
        while (m.find()) streets.add(RoadNames.read(m.group().replaceFirst("^[與及和、]", "")));
        streets.remove("");
        boolean between = BETWEEN.matcher(s).find();
        if (up.size() > 1 || between) return UNKNOWN;
        if (BENEATH.matcher(s).find()) {
            return up.isEmpty() || streets.isEmpty() ? UNKNOWN : new CameraRoad("", up.iterator().next(), new ArrayList<>(streets));
        }
        if (!up.isEmpty()) return streets.isEmpty() && !CROSSING.matcher(s).find() ? new CameraRoad(up.iterator().next(), "", Collections.emptyList()) : UNKNOWN;
        if (streets.isEmpty() || ALIAS.matcher(s).find()) return UNKNOWN;
        return new CameraRoad("", "", new ArrayList<>(streets));
    }

    /** Whether a road of this name, as RoadNames writes it, runs above the streets where there are two. */
    private static boolean aboveKey(String key) { return ABOVE.matcher(key).find() || RoadNames.limited(key) && !CROSSINGS.matcher(key).matches(); }

    /** Whether the route is surely on a road above the streets [at] metres along it, and not on a ramp. */
    static boolean above(List<RouteCameras.Road> roads, double[] begins, double at) {
        boolean any = false;
        for (int i = 0; i < roads.size(); i++) {
            if (begins[i] > at + AROUND_M || begins[i + 1] < at - AROUND_M || begins[i + 1] <= begins[i]) continue;
            RouteCameras.Road r = roads.get(i);
            boolean up = false;
            for (String k : r.keys) up |= aboveKey(k);
            if (!up || r.kind.equals("OFF_RAMP") || r.kind.equals("ON_RAMP") && at - begins[i] < RAMP_M) return false;
            any = true;
        }
        return any;
    }

    /** Whether the route surely passes on the other level [at] metres along it. [begins] is where each step does. */
    boolean elsewhere(List<RouteCameras.Road> roads, double[] begins, double at) {
        if (expressway.isEmpty() && streets.isEmpty()) return false;
        boolean any = false;
        for (int i = 0; i < roads.size(); i++) {
            if (begins[i] > at + AROUND_M || begins[i + 1] < at - AROUND_M || begins[i + 1] <= begins[i]) continue;
            RouteCameras.Road r = roads.get(i);
            if (r.keys.isEmpty() || !(expressway.isEmpty() ? above(r, at - begins[i]) : below(r))) return false;
            any = true;
        }
        return any;
    }

    /** Whether a step is on none but other roads than the expressway of the camera. */
    private boolean below(RouteCameras.Road r) {
        if (r.kind.endsWith("_RAMP")) return false;
        for (String k : r.keys) if (k.equals(expressway) || ALIAS.matcher(k).find()) return false;
        return true;
    }

    /** Whether a step is up on an expressway that no street of the camera crosses, [on] metres after it began. */
    private boolean above(RouteCameras.Road r, double on) {
        if (r.kind.equals("OFF_RAMP") || r.kind.equals("ON_RAMP") && on < RAMP_M) return false;
        boolean up = false;
        for (String k : r.keys) {
            if (RoadNames.limited(k)) up |= k.equals(beneath) || !CROSSINGS.matcher(k).matches();
            for (String s : streets) {
                if (s.charAt(0) == 'S' && k.charAt(0) == 'S' ? k.contains(s.substring(1)) || s.contains(k.substring(1)) : s.equals(k)) return false;
            }
        }
        return up;
    }
}
