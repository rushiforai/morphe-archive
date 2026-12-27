package tw.maps;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the average speed zones out of the two lists SpeedCameraData reads the points from. Neither has a column for
 * the length or the end: they are worked out from the kilometre posts in the address and from the other positions
 * known on the same road. What cannot be worked out is left out, and stays the single point it is.
 */
final class SpeedZones {
    /** Written alike to this many kilometres, two stretches are the same one. */
    private static final double SAME_KM = 0.15;
    /** Posts this close are not told apart when asking at which one a position is. */
    private static final double NEAR_KM = 0.5;
    /** The same pole in both lists, and the two ends of a stretch. */
    private static final double SAME_PLACE_M = 50, ENDS_M = 300;
    private static final double MIN_M = 200, MAX_M = 20_000;
    /** Other posts tell which way the kilometres rise, and check a route, from no further away than this. */
    private static final double NEIGHBOUR_M = 10_000, STRAIGHT = 0.9;

    final List<SpeedZone> zones;

    SpeedZones(List<SpeedZone> zones) { this.zones = Collections.unmodifiableList(zones); }

    // ---- what the lists say --------------------------------------------------------------

    private static final class Row {
        boolean tech;
        int line, limit;
        String county, text, direct;
        double[] at;
        /** Of the traffic, or -1; and whether it is the bearing from the start to the end, which the source had. */
        int heading;
        boolean bearing;
        final List<Part> parts = new ArrayList<>();
        /** Official metres by the heading they are for. */
        final Map<Integer, Double> metres = new LinkedHashMap<>();
        Place place;
        /** For the table a person checks. */
        final List<String> outcome = new ArrayList<>();
    }

    /** One stretch as one row has it, [a] to [b] as written. */
    private static final class Part {
        Row row;
        String key, road;
        double a, b;
        /** -1 for both ways or unknown. */
        int heading;
        /** 1 when it is for rising kilometres, -1 for falling, 0 for both or unknown. */
        int sign;

        double low() { return Math.min(a, b); }

        double high() { return Math.max(a, b); }
    }

    /** A position, of a zone or a fixed camera, and the posts it may be at in the order they are named. */
    private static final class Place {
        String key = "";
        final double[] at;
        List<Double> posts;
        double post = Double.NaN;
        final List<Part> parts = new ArrayList<>();

        Place(double[] at) { this.at = at; }
    }

    private static final String DIGITS = "一二三四五六七八九";
    private static final Pattern IN_WORDS = Pattern.compile("台([" + DIGITS + "])(?=[甲乙丙丁戊己庚辛壬癸]?線)");
    private static final String NUMBERED = "台\\d+[甲乙丙丁戊己庚辛壬癸]?線?|國道\\d+號|[縣市]道\\d{3}[甲乙丙丁戊己庚辛壬癸]?[號線]?|(?<!\\d)\\d{3}[甲乙丙丁戊己庚辛壬癸]?(?:線|[縣市]道)|[\\u4e00-\\u9fff]\\d{2,3}線";
    private static final Pattern ROAD = Pattern.compile(NUMBERED);
    private static final String KM = "(\\d+(?:\\.\\d+)?) ?(K|公里)?(?: ?\\+ ?(\\d{1,3}(?:\\.\\d+)?) ?(?:M|公尺)?)?";
    /** "5.3K至8.1K", "68K+600M至56K+600M", "429.5-433K", "21.4K主線至23.2K", "110K+960M至蘇澳鎮台9線108K+224M". */
    private static final Pattern STRETCH = Pattern.compile("(?<![\\d.])" + KM + "(?:主線|處)?(?:至|到|~|-|–|—|〜)"
            + "(?:[\\u4e00-\\u9fff]*(?:" + NUMBERED + "))?" + KM);
    private static final Pattern POST = Pattern.compile("(" + NUMBERED + ")[^\\d]{0,8}?(\\d+(?:\\.\\d+)?) ?(?:K|公里)(?: ?\\+ ?(\\d{1,3}))?");
    private static final String POINT = "[東西南北]{1,2}";
    /** "北往南", "往西" (but not "往西湖"), "北向". */
    private static final Pattern WAY = Pattern.compile(POINT + "[向往]" + POINT + "|往" + POINT + "(?![\\u4e00-\\u9fff])|" + POINT + "向");
    private static final Pattern OFFICIAL = Pattern.compile("(" + POINT + "[往向]" + POINT + ")[^、;,。]*?偵測距離(\\d+(?:\\.\\d+)?)公尺");
    private static final Pattern BRACKETS = Pattern.compile("\\([^)]*\\)?");

    /** One way of writing for all: "（", "ｋ" and "臺", and "台三線" with a digit. */
    private static String plain(String s) {
        String t = Normalizer.normalize(s, Normalizer.Form.NFKC).replace('臺', '台').toUpperCase(Locale.ROOT).trim();
        Matcher m = IN_WORDS.matcher(t);
        if (!m.find()) return t;
        m.reset();
        StringBuffer out = new StringBuffer();
        while (m.find()) m.appendReplacement(out, "台" + (DIGITS.indexOf(m.group(1)) + 1));
        return m.appendTail(out).toString();
    }

    private static double km(String whole, String metres) {
        return Double.parseDouble(whole) + (metres == null ? 0 : Double.parseDouble(metres) / 1000);
    }

    /** County roads count their kilometres anew in the next county. */
    private static String key(String road, String county) {
        String key = RoadNames.key(road);
        return key.isEmpty() || key.startsWith("S") ? "?" + county + road : key.startsWith("C") ? key + county : key;
    }

    private static int way(String text) {
        Matcher m = WAY.matcher(text);
        int found = -1;
        while (m.find()) found = SpeedCameraData.heading(m.group());
        return found;
    }

    private static void readParts(Row row) {
        Matcher m = STRETCH.matcher(row.text), official = OFFICIAL.matcher(row.text);
        while (official.find()) {
            int way = way(official.group(1));
            if (way >= 0) row.metres.put(way, Double.parseDouble(official.group(2)));
        }
        String road = "";
        int end = 0;
        while (m.find()) {
            if (m.group(2) == null && m.group(5) == null) continue;  // "12-5號"
            Part p = new Part();
            p.row = row;
            p.a = km(m.group(1), m.group(3));
            p.b = km(m.group(4), m.group(6));
            String before = row.text.substring(end, m.start()).replaceFirst("^\\([^)]*\\)", ""), after = row.text.substring(m.end());
            Matcher r = ROAD.matcher(before);
            while (r.find()) road = r.group();
            p.road = road;
            p.key = key(road, row.county);
            // The direction is written before the stretch or in brackets behind it, or it is that of the row.
            int close = after.indexOf(')');
            p.heading = way(before);
            if (p.heading < 0 && after.startsWith("(") && close > 0) p.heading = way(after.substring(0, close));
            if (p.heading < 0) p.heading = row.heading;
            p.sign = p.heading < 0 ? 0 : p.b > p.a ? 1 : -1;
            if (p.a != p.b) row.parts.add(p);
            end = m.end();
        }
        // A two-way row with one stretch written up and one down has one for each way.
        boolean up = false, down = false;
        for (Part p : row.parts) if (p.b > p.a) up = true; else down = true;
        if (up && down) for (Part p : row.parts) p.sign = p.b > p.a ? 1 : -1;
    }

    private static List<Row> read(byte[] csv, boolean tech, Map<String, List<Place>> posts) {
        List<String[]> table = SpeedCameraData.csv(SpeedCameraData.decode(csv));
        List<Row> out = new ArrayList<>();
        if (table.isEmpty()) return out;
        Map<String, Integer> column = new HashMap<>();
        for (int i = 0; i < table.get(0).length; i++) column.put(table.get(0)[i].trim(), i);
        for (String name : new String[] {"Longitude", "Latitude", "limit", "Address", tech ? "kinds" : "direct", tech ? "heading" : "CityName", tech ? "county" : "limit"}) {
            if (!column.containsKey(name)) throw new IllegalArgumentException("unexpected columns");
        }
        for (int i = 1; i < table.size(); i++) {
            String[] cells = table.get(i);
            if (cells.length < table.get(0).length) continue;
            String address = cells[column.get("Address")];
            boolean zone = tech ? cells[column.get("kinds")].contains("average") : cells[column.get("direct")].contains("區間") || address.contains("區間");
            // Most rows end here, before what takes time.
            if (!zone && !posted(address)) continue;
            Row row = new Row();
            row.tech = tech;
            row.line = i + 1;
            row.county = plain(cells[column.get(tech ? "county" : "CityName")]);
            row.text = plain(address);
            row.direct = tech ? "" : cells[column.get("direct")];
            row.at = new double[] {number(cells[column.get("Latitude")]), number(cells[column.get("Longitude")])};
            if (!(row.at[0] > 21.5 && row.at[0] < 26.6 && row.at[1] > 118.0 && row.at[1] < 122.6)) continue;
            if (!zone) {
                Matcher m = POST.matcher(row.text);
                if (m.find()) {
                    Place p = new Place(row.at);
                    p.key = key(m.group(1), row.county);
                    p.post = km(m.group(2), m.group(3));
                    p.posts = Collections.singletonList(p.post);
                    posts.computeIfAbsent(p.key, k -> new ArrayList<>()).add(p);
                }
                continue;
            }
            double limit = number(cells[column.get("limit")]), heading = tech ? number(cells[column.get("heading")]) : -1;
            row.limit = limit >= 10 && limit <= 130 ? (int) limit : 0;
            row.heading = tech ? heading >= 0 ? (int) heading : -1 : SpeedCameraData.heading(row.direct);
            // tech_enforcement.py takes the bearing where the source has both ends; from words it is a compass point.
            row.bearing = tech && row.heading >= 0 && row.heading % 45 != 0;
            readParts(row);
            out.add(row);
        }
        return out;
    }

    /** Whether kilometres may be named in it. */
    private static boolean posted(String address) {
        for (int i = 0; i < address.length(); i++) if ("KkＫｋ㎞".indexOf(address.charAt(i)) >= 0) return true;
        return address.contains("公里");
    }

    private static double number(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    // ---- where on the road a position is -------------------------------------------------

    static double metres(double[] a, double[] b) {
        return Math.hypot((b[0] - a[0]) * 110_750, (b[1] - a[1]) * 111_320 * Math.cos(Math.toRadians(a[0])));
    }

    private static double bearing(double[] a, double[] b) {
        double d = Math.toDegrees(Math.atan2((b[1] - a[1]) * Math.cos(Math.toRadians(a[0])), b[0] - a[0]));
        return (d + 360) % 360;
    }

    private static double off(double a, double b) { return Math.abs(((a - b) % 360 + 540) % 360 - 180); }

    /** What a straight line may be longer than the road by the posts: they are rounded, and so are the positions. */
    static double tolerance(double road) { return 100 + 0.02 * road; }

    /**
     * How strongly it speaks against two posts [road] metres apart that their positions are [line] metres apart: no
     * road is shorter than the straight line, and none winds back and forth more than threefold. Of 842 pairs of fixed
     * cameras on one road 49 fail the first, nearly all for a position that is plainly wrong, so it takes several.
     */
    private static int against(double road, double line) {
        double over = line - road - tolerance(road);
        if (over > 0) return over > 500 ? 2 : 1;
        return road > 8 * line + 200 ? 2 : road > 3 * line + 100 ? 1 : 0;
    }

    private static int against(Place p, double post, List<Place> road) {
        int sum = 0;
        for (Place other : road) {
            if (other == p) continue;
            int least = 2;
            double line = metres(p.at, other.at);
            if (Double.isNaN(other.post)) {
                for (double o : other.posts) least = Math.min(least, against(Math.abs(o - post) * 1000, line));
            } else {
                least = against(Math.abs(other.post - post) * 1000, line);
            }
            sum += least;
        }
        return sum;
    }

    /** Which of its posts a position is at, or NaN when the others on the road do not tell. */
    private static double locate(Place p, List<Place> road) {
        double near = NEAR_KM;
        for (double a : p.posts) for (double b : p.posts) if (a != b && Math.abs(a - b) > SAME_KM * 2) near = Math.min(near, Math.abs(a - b) / 3 + SAME_KM);
        double best = Double.NaN;
        int least = Integer.MAX_VALUE, second = Integer.MAX_VALUE;
        for (double post : p.posts) {
            int sum = against(p, post, road);
            if (sum < least) {
                least = sum;
                best = post;
            }
        }
        for (double post : p.posts) if (Math.abs(post - best) > near) second = Math.min(second, against(p, post, road));
        return second < Integer.MAX_VALUE && second >= 2 && second >= 3 * least ? best : Double.NaN;
    }

    /** Whether two positions so far apart by the road and in a straight line tell of each other: near, or on a straight road. */
    private static boolean neighbours(double road, double line) {
        return (road <= NEIGHBOUR_M || line > STRAIGHT * road) && against(road, line) == 0;
    }

    /** The bearing in which kilometres rise at [p] if it is at [post], by the nearest posts either side; or -1. */
    private static double rising(Place p, double post, List<Place> road) {
        Place low = null, high = null;
        for (Place o : road) {
            double away = o.post - post;
            if (o == p || Math.abs(away) < 0.25 || !neighbours(Math.abs(away) * 1000, metres(p.at, o.at))) continue;
            if (away < 0 && (low == null || o.post > low.post)) low = o;
            if (away > 0 && (high == null || o.post < high.post)) high = o;
        }
        if (low == null && high == null) return -1;
        if (low == null) return bearing(p.at, high.at);
        if (high == null) return bearing(low.at, p.at);
        double a = Math.toRadians(bearing(low.at, p.at)), b = Math.toRadians(bearing(p.at, high.at));
        return (Math.toDegrees(Math.atan2(Math.sin(a) + Math.sin(b), Math.cos(a) + Math.cos(b))) + 360) % 360;
    }

    // ---- putting it together -------------------------------------------------------------

    /** Reads cameras.csv and points.csv; the latter may be null. Throws as SpeedCameraData.parse does. */
    static SpeedZones parse(byte[] cameras, byte[] tech) { return parse(cameras, tech, null); }

    /** As above; [table], unless null, gets a line for every row about average speed: what became of it and why. */
    static SpeedZones parse(byte[] cameras, byte[] tech, List<String> table) {
        Map<String, List<Place>> posts = new HashMap<>();
        List<Row> rows = read(cameras, false, posts);
        if (tech != null) rows.addAll(read(tech, true, posts));
        List<SpeedZone> zones = new ArrayList<>();
        place(rows, posts);
        List<List<Part>> stretches = stretches(rows);
        for (List<Part> s : stretches) {
            String why = conflict(s, stretches);
            if (why == null) why = zones(s, posts.get(s.get(0).key), zones);
            if (why != null) for (Part p : s) p.row.outcome.add("POINT  " + text(p) + ": " + why);
        }
        withoutPosts(rows, zones);
        if (table != null) {
            for (Row r : rows) {
                for (String o : r.outcome) {
                    table.add(String.format(Locale.ROOT, "%s:%d\t%s\t%.6f,%.6f\t%s\t%s", r.tech ? "points.csv" : "cameras.csv",
                            r.line, r.text, r.at[0], r.at[1], r.tech ? String.valueOf(r.heading) : r.direct, o));
                }
            }
        }
        return new SpeedZones(zones);
    }

    private static String text(Part p) { return String.format(Locale.ROOT, "%s %.3f-%.3f", p.road, p.a, p.b); }

    /** Gives every row its place, shared by those at one pole, and finds the post of each place. */
    private static void place(List<Row> rows, Map<String, List<Place>> posts) {
        List<Place> places = new ArrayList<>();
        for (Row row : rows) {
            if (row.parts.isEmpty()) continue;
            String key = row.parts.get(0).key;
            List<Double> named = new ArrayList<>();
            for (Part p : row.parts) if (p.key.equals(key)) Collections.addAll(named, p.a, p.b);
            for (Place p : places) if (p.key.equals(key) && metres(p.at, row.at) <= SAME_PLACE_M) row.place = p;
            if (row.place == null) {
                places.add(row.place = new Place(row.at));
                row.place.key = key;
                row.place.posts = named;
                posts.computeIfAbsent(key, k -> new ArrayList<>()).add(row.place);
            } else {
                // Where one list names two stretches at a pole and the other only one, that is the one.
                List<Double> both = new ArrayList<>();
                for (double a : row.place.posts) for (double b : named) if (Math.abs(a - b) <= SAME_KM && !both.contains(a)) both.add(a);
                if (both.size() >= 2) row.place.posts = both;
            }
            row.place.parts.addAll(row.parts);
        }
        // Twice, as one that is found helps with the next.
        for (int i = 0; i < 2; i++) for (Place p : places) p.post = locate(p, posts.get(p.key));
    }

    private static List<List<Part>> stretches(List<Row> rows) {
        List<List<Part>> out = new ArrayList<>();
        for (Row row : rows) {
            for (Part p : row.parts) {
                List<Part> same = null;
                for (List<Part> s : out) {
                    Part first = s.get(0);
                    if (first.key.equals(p.key) && Math.abs(first.low() - p.low()) <= SAME_KM && Math.abs(first.high() - p.high()) <= SAME_KM) same = s;
                }
                if (same == null) out.add(same = new ArrayList<>());
                same.add(p);
            }
        }
        return out;
    }

    /** The two lists giving different lengths for what must be one stretch: nobody knows which is right. */
    private static String conflict(List<Part> stretch, List<List<Part>> all) {
        for (List<Part> other : all) {
            if (other == stretch || !other.get(0).key.equals(stretch.get(0).key)) continue;
            for (Part p : stretch) {
                for (Part o : other) {
                    double shared = Math.min(p.high(), o.high()) - Math.max(p.low(), o.low());
                    if (shared > SAME_KM && p.row != o.row && p.sign * o.sign >= 0) return "the lists disagree, " + text(o);
                }
            }
        }
        return null;
    }

    private static boolean goes(Part p, double bearing) { return p.heading < 0 || off(p.heading, bearing) < 90; }

    /** Adds the zones of one stretch, one for each way it is watched, or returns why there are none. */
    private static String zones(List<Part> stretch, List<Place> road, List<SpeedZone> zones) {
        double km = stretch.get(0).high() - stretch.get(0).low();
        if (km * 1000 < MIN_M || km * 1000 > MAX_M) return "no plausible length";
        // Two positions in one list are the two ends.
        for (Part p : stretch) {
            for (Part q : stretch) {
                if (p.row.tech != q.row.tech || p.row.place == q.row.place) continue;
                double line = metres(p.row.at, q.row.at);
                if (line < ENDS_M) continue;
                if (against(km * 1000, line) > 1) return "the two positions do not fit the posts";
                boolean any = add(stretch, p.row, q.row, line, zones);
                return add(stretch, q.row, p.row, line, zones) || any ? null : "the directions do not fit the positions";
            }
        }
        boolean oneWay = true;
        for (Part p : stretch) oneWay &= p.sign != 0 && p.sign == stretch.get(0).sign;
        for (Part p : stretch) {
            Place place = p.row.place;
            if (oneWay && p.row.bearing && Double.isNaN(place.post)) {
                // It is at the start then, and the way the kilometres rise tells which post that is.
                double up = rising(place, p.low(), road), down = rising(place, p.high(), road);
                boolean isUp = up >= 0 && off(up, p.heading) < 90, isDown = down >= 0 && off(down, p.heading) > 90;
                if (isUp != isDown) place.post = isUp ? p.low() : p.high();
                if (isUp == isDown) {
                    SpeedZone z = zone(stretch, null, km * 1000, p.heading, p.row.at, 0, null, 0, false);
                    zones.add(z);
                    told(stretch, z, "start given by the source");
                    return null;
                }
            }
        }
        for (Part p : stretch) {
            Place place = p.row.place;
            if (place.post >= p.low() - NEAR_KM && place.post <= p.high() + NEAR_KM) return add(stretch, place, road, zones);
        }
        return "the other posts do not tell at which end it is";
    }

    /** The zone from [from] to [to], the positions of its two ends, if traffic is watched that way. */
    private static boolean add(List<Part> stretch, Row from, Row to, double line, List<SpeedZone> zones) {
        double way = bearing(from.at, to.at);
        Part here = null, back = null;
        for (Part p : stretch) {
            if (goes(p, way) && (here == null || here.heading < 0 || official(p, way) > 0)) here = p;
            if (goes(p, way + 180) && (back == null || back.heading < 0)) back = p;
        }
        if (here == null) return false;
        double length = Math.abs(here.a - here.b) * 1000, apart = length;
        // Each way may begin a little before the other ends.
        if (back != null && (here.b > here.a) != (back.b > back.a)) apart = Math.abs(here.a - back.a) * 1000;
        for (Part p : stretch) if (official(p, way) > 0) length = official(p, way);
        SpeedZone z = zone(stretch, null, length, way, from.at, 0, to.at, apart, against(length, line) == 0);
        zones.add(z);
        told(stretch, z, String.format(Locale.ROOT, "both ends known, %.0f m in a straight line", line));
        return true;
    }

    private static double official(Part p, double way) {
        for (Map.Entry<Integer, Double> e : p.row.metres.entrySet()) if (off(e.getKey(), way) < 90) return e.getValue();
        return 0;
    }

    /** The zones of a stretch of which one position is known, at a post that is known. */
    private static String add(List<Part> stretch, Place place, List<Place> road, List<SpeedZone> zones) {
        double up = rising(place, place.post, road);
        if (up < 0) {  // as in "南向103.2公里至108公里"
            for (Part p : place.parts) {
                if (p.heading < 0 || p.sign == 0) continue;
                double says = (p.heading + (p.sign > 0 ? 0 : 180)) % 360;
                if (up >= 0 && off(up, says) > 90) return "the directions contradict each other";
                up = says;
            }
        }
        if (up < 0) return "at " + place.post + ", but which way the kilometres rise is not known";
        for (int sign = 1; sign >= -1; sign -= 2) {
            double way = sign > 0 ? up : (up + 180) % 360;
            Part here = null;
            for (Part p : stretch) {
                // The compass point of a bending road is a rough one: off by up to 135, but nearer than the way back.
                boolean goes = p.heading < 0 ? p.sign == 0 || p.sign == sign : off(p.heading, way) < 90;
                if (goes && (here == null || here.sign == 0)) here = p;
            }
            if (here == null) continue;
            double start = sign > 0 ? here.low() : here.high(), length = (here.high() - here.low()) * 1000;
            double at = sign * (place.post - start) * 1000, other = at < length / 2 ? length : 0;
            Place far = null;
            for (Place o : road) {
                double farAt = sign * (o.post - start) * 1000, between = Math.abs(farAt - at), straight = metres(place.at, o.at);
                if (!(between >= ENDS_M) || (farAt > at) != (other > at) || against(between, straight) > 0
                        || Math.abs(farAt - other) > NEIGHBOUR_M && straight <= STRAIGHT * between) continue;
                if (far == null || Math.abs(farAt - other) < Math.abs(sign * (far.post - start) * 1000 - other)) far = o;
            }
            SpeedZone z = zone(stretch, sign > 0 ? "up" : "down", length, way, place.at, at, far == null ? null : far.at,
                    far == null ? 0 : sign * (far.post - start) * 1000, false);
            zones.add(z);
            told(stretch, z, String.format(Locale.ROOT, "position is at %.3f by the other posts, %s", place.post,
                    Math.abs(at) < 1 ? "the start" : Math.abs(at - length) < 1 ? "the end" : Math.round(at) + " m from the start"));
        }
        return null;
    }

    private static SpeedZone zone(List<Part> stretch, String way, double length, double heading, double[] here, double at,
                                  double[] far, double farAt, boolean checked) {
        List<Row> rows = new ArrayList<>();
        for (Part p : stretch) rows.add(p.row);
        Part first = stretch.get(0);
        String id = first.key + ":" + Math.round(first.low() * 1000) + "-" + Math.round(first.high() * 1000) + ":"
                + (way != null ? way : String.valueOf(Math.round(heading / 45) % 8));
        return zone(rows, id, first.road, length, heading, here, at, far, farAt, checked);
    }

    private static SpeedZone zone(List<Row> rows, String id, String road, double length, double heading, double[] here, double at,
                                  double[] far, double farAt, boolean checked) {
        int limit = 0;
        List<double[]> positions = new ArrayList<>();
        for (Row r : rows) {
            if (r.limit > 0 && (limit == 0 || r.limit < limit)) limit = r.limit;
            positions.add(r.at);
        }
        return new SpeedZone(id, road, length, limit, (int) Math.round(heading) % 360, here, at, far, farAt, checked, positions);
    }

    private static void told(List<Part> stretch, SpeedZone z, String how) {
        List<Row> rows = new ArrayList<>();
        for (Part p : stretch) if (!rows.contains(p.row)) rows.add(p.row);
        for (Row r : rows) {
            r.outcome.add(String.format(Locale.ROOT, "ZONE   %s heading %d, %.0f m, limit %d: %s%s", z.id, z.heading, z.length, z.limit, how,
                    r == rows.get(0) ? "" : "; same as " + (rows.get(0).tech ? "points.csv:" : "cameras.csv:") + rows.get(0).line));
        }
    }

    /** Rows without kilometres: zones only where one list has an end for each way. */
    private static void withoutPosts(List<Row> rows, List<SpeedZone> zones) {
        List<Row> left = new ArrayList<>();
        for (Row r : rows) if (r.parts.isEmpty()) left.add(r);
        for (Row a : left) {
            for (Row b : left) {
                double line = metres(a.at, b.at), way = bearing(a.at, b.at);
                if (a == b || a.tech != b.tech || a.heading < 0 || b.heading < 0 || line < ENDS_M || line > MAX_M
                        || off(a.heading, way) >= 90 || off(b.heading, way) <= 90
                        || !BRACKETS.matcher(a.text).replaceAll("").equals(BRACKETS.matcher(b.text).replaceAll(""))) continue;
                List<Row> same = new ArrayList<>();
                for (Row r : left) if (metres(r.at, a.at) <= 2 * SAME_PLACE_M || metres(r.at, b.at) <= 2 * SAME_PLACE_M) same.add(r);
                String place = Math.round(a.at[0] * 1e4) + "," + Math.round(a.at[1] * 1e4);
                SpeedZone z = zone(same, place + ":" + Math.round(way / 45) % 8, SpeedCameraData.road("", a.text), Double.NaN, way, a.at, 0, b.at, Double.NaN, false);
                zones.add(z);
                for (Row r : same) r.outcome.add(String.format(Locale.ROOT, "ZONE   %s heading %d, limit %d: both ends known, %.0f m in a straight line, length by the route", z.id, z.heading, z.limit, line));
            }
        }
        for (Row r : left) {
            if (!r.outcome.isEmpty()) continue;
            String same = "";
            for (Row o : left) if (o != r && metres(o.at, r.at) <= 2 * SAME_PLACE_M && left.indexOf(o) < left.indexOf(r) && same.isEmpty()) same = "; same as " + (o.tech ? "points.csv:" : "cameras.csv:") + o.line;
            r.outcome.add("POINT  no kilometres and no other end" + same);
        }
    }
}
