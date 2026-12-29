package tw.maps;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Places of traffic enforcement in Taiwan and a grid over them to look up those nearby: the fixed speed
 * cameras as published by the National Police Agency (data.gov.tw dataset 7320), or the technology
 * enforcement points put together by patch/tools/tech_enforcement.py. Read once, never changed, so any
 * thread may use it.
 */
final class SpeedCameraData {
    /** Rows with an unusable position that are tolerated before the whole file is distrusted. */
    private static final double MAX_BAD_SHARE = 0.05;
    private static final int MIN_CAMERAS = 1000, MAX_CAMERAS = 10_000;
    /** Side of a grid square in degrees, about 1.1 km: more than SpeedCameraAlerter.MAX_REACH_M either way. */
    private static final double CELL = 0.011;

    enum Type { FIXED_SPEED, RED_LIGHT, RED_LIGHT_AND_SPEED, ZONE, OTHER }

    static final class Camera {
        /** The same for the same place after a refresh of the data, and different between the two lists. */
        final String id;
        final Type type;
        final double lat, lng;
        /** Heading of the traffic it watches in degrees, or -1 for both directions or unknown. */
        final int heading;
        /** How far off [heading] that traffic may be, in degrees: more where the source is vague. */
        final int width;
        /** The road it watches, as in "文化一路" or "台61線", or "" when the source names none or several. */
        final String road;
        /** Whether that is up on an expressway or down in the streets. */
        final CameraRoad level;
        /** km/h, or 0 when unknown. */
        final int limit;
        /** What is enforced there, in the words of tech_enforcement.py: "red lane speed". Of the national list, "speed" or "average". */
        final List<String> kinds;
        /** Whether it is of a local list, shown with technology enforcement, and not of the national one of speed cameras. */
        final boolean local;
        /** Whose data it is, to be named with it: of the national police, of a county's or of both. */
        final boolean national, county;
        /** Whether users reported it, or something about it, which is to be said with it. */
        final boolean reported;
        /** The limit of the slow lane in km/h where it has its own, or 0. The other is that of the fast lane. */
        final int slow;

        Camera(String id, boolean local, double lat, double lng, int heading, int width, int limit, String road, CameraRoad level, List<String> kinds) {
            this(id, local, !local, local, lat, lng, heading, width, limit, road, level, kinds);
        }

        Camera(String id, boolean local, boolean national, boolean county, double lat, double lng, int heading, int width, int limit, String road,
               CameraRoad level, List<String> kinds) {
            this(id, local, national, county, false, lat, lng, heading, width, limit, 0, road, level, kinds);
        }

        Camera(String id, boolean local, boolean national, boolean county, boolean reported, double lat, double lng, int heading, int width, int limit,
               int slow, String road, CameraRoad level, List<String> kinds) {
            this.id = id; this.local = local; this.national = national; this.county = county; this.reported = reported; this.slow = slow; this.type = type(kinds); this.lat = lat; this.lng = lng;
            this.heading = heading; this.width = width; this.limit = limit; this.road = road; this.level = level;
            this.kinds = Collections.unmodifiableList(kinds);
        }

        /** Whether it watches traffic heading [degrees]. */
        boolean watches(double degrees) {
            return heading < 0 || Math.abs(((degrees - heading) % 360 + 540) % 360 - 180) <= width;
        }
    }

    static final SpeedCameraData EMPTY = new SpeedCameraData(new ArrayList<>(), 0, 0);

    final List<Camera> cameras;
    /** Data rows, and those left out for their position. */
    final int rows, bad;
    private final Map<Long, List<Camera>> grid = new HashMap<>();

    SpeedCameraData(List<Camera> cameras, int rows, int bad) {
        this.cameras = Collections.unmodifiableList(cameras);
        this.rows = rows;
        this.bad = bad;
        for (Camera c : cameras) {
            grid.computeIfAbsent(cell(row(c.lat), row(c.lng)), k -> new ArrayList<>(2)).add(c);
        }
    }

    private static int row(double degrees) { return (int) Math.floor(degrees / CELL); }

    private static long cell(int y, int x) { return (long) y << 32 | (x & 0xffffffffL); }

    /** The cameras in the grid square of this position and the eight around it: all within 1.1 km, and some more. */
    List<Camera> near(double lat, double lng) {
        List<Camera> out = new ArrayList<>();
        int y = row(lat), x = row(lng);
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                List<Camera> c = grid.get(cell(y + dy, x + dx));
                if (c != null) out.addAll(c);
            }
        }
        return out;
    }

    /** Whether this may replace a file that had [before] cameras: enough of them, few unusable, no sudden loss. */
    boolean plausible(int before) {
        return cameras.size() >= Math.max(MIN_CAMERAS, before * 0.7) && cameras.size() <= MAX_CAMERAS
                && bad <= rows * MAX_BAD_SHARE;
    }

    // ---- the CSV -----------------------------------------------------------------------

    /** As below, without knowing more about the directions. */
    static SpeedCameraData parse(byte[] csv) { return parse(csv, null); }

    /**
     * Reads either CSV. Throws IllegalArgumentException when it is not such a file at all.
     *
     * [directions] is directions.csv, or null: for some rows of the national list, known by their position and
     * the text of their direction, which way they really look, and where they really are if that is wrong. It
     * keeps for rows unchanged by a refresh.
     */
    static SpeedCameraData parse(byte[] csv, byte[] directions) {
        Map<String, String[]> known = new HashMap<>();
        if (directions != null) {
            for (String[] row : csv(decode(directions))) {
                if (row.length == 7 && !row[0].equals("Longitude")) known.put(row[0] + "," + row[1] + "," + row[2], row);
            }
        }
        return read(csv(decode(csv)), known);
    }

    /** The same of a [table] already split, the names of the columns first. */
    static SpeedCameraData parse(List<String[]> table) { return read(table, new HashMap<>()); }

    private static SpeedCameraData read(List<String[]> table, Map<String, String[]> known) {
        if (table.isEmpty()) throw new IllegalArgumentException("empty file");
        List<String> header = new ArrayList<>();
        for (String name : table.get(0)) header.add(name.trim());
        int lngAt = header.indexOf("Longitude"), latAt = header.indexOf("Latitude"),
                limitAt = header.indexOf("limit"), addressAt = header.indexOf("Address"),
                // In the national list only, and in that of technology enforcement only.
                directAt = header.indexOf("direct"),
                kindsAt = header.indexOf("kinds"), headingAt = header.indexOf("heading"), widthAt = header.indexOf("width");
        boolean tech = kindsAt >= 0 && headingAt >= 0 && widthAt >= 0;
        if (lngAt < 0 || latAt < 0 || limitAt < 0 || addressAt < 0 || directAt < 0 && !tech) {
            throw new IllegalArgumentException("unexpected columns");
        }
        int columns = Collections.max(Arrays.asList(lngAt, latAt, directAt, limitAt, addressAt, kindsAt, headingAt, widthAt)) + 1;
        Map<String, Camera> cameras = new LinkedHashMap<>();  // some are listed twice
        int rows = 0, bad = 0;
        for (int i = 1; i < table.size(); i++) {
            String[] row = table.get(i);
            // The second line repeats the column names in Chinese.
            if (i == 1 && row.length > lngAt && row[lngAt].trim().equals("經度")) continue;
            rows++;
            double lat = row.length < columns ? Double.NaN : number(row[latAt]);
            double lng = row.length < columns ? Double.NaN : number(row[lngAt]);
            if (!inTaiwan(lat, lng)) {
                double swap = lat;
                lat = lng;
                lng = swap;
            }
            if (!inTaiwan(lat, lng)) {
                bad++;
                continue;
            }
            int limit = limit(row[limitAt]);
            String place = Math.round(lat * 1e5) + "," + Math.round(lng * 1e5) + ",", address = row[addressAt];
            if (tech) {
                int heading = (int) number(row[headingAt]);
                String id = "tech:" + place + heading;
                cameras.putIfAbsent(id, new Camera(id, true, lat, lng, heading,
                        (int) number(row[widthAt]), limit, road("", address), level(address), words(row[kindsAt])));
                continue;
            }
            String direct = row[directAt], road = road(direct, address);
            CameraRoad level = level(address);
            // Some rows say so in the address only.
            boolean zone = direct.contains("區間") || address.contains("區間");
            List<String> kinds = words(zone ? "average" : "speed");
            // "North" on a numbered road is where the whole of it goes: Freeway 1 northbound runs west past
            // Taipei, Freeway 3 even south-west. On other roads only a bend has to be allowed for.
            int width = NUMBERED_ROAD.matcher(address).find() ? 135 : 90;
            Matcher each = LIMIT_EACH_WAY.matcher(plain(direct));
            if (each.matches()) {
                for (int g = 1; g <= 3; g += 2) {
                    int heading = compass(each.group(g));
                    String id = (zone ? "zone:" : "speed:") + place + heading;
                    cameras.putIfAbsent(id, new Camera(id, false, lat, lng, heading, width, limit(each.group(g + 1)), road, level, kinds));
                }
                continue;
            }
            int heading = address.contains("雙向") ? ANY : heading(direct);
            // The id is from what the list says, so that knowing better does not change it. At the start of a zone
            // there may be a fixed camera too.
            String id = (zone ? "zone:" : "speed:") + place + heading;
            String[] better = known.get(row[lngAt].trim() + "," + row[latAt].trim() + "," + direct.trim());
            if (better != null) {
                heading = (int) number(better[3]);
                width = (int) number(better[4]);
                if (!better[5].isEmpty()) {
                    lng = number(better[5]);
                    lat = number(better[6]);
                    if (!inTaiwan(lat, lng)) {
                        bad++;
                        continue;
                    }
                }
            }
            // Two ways of saying "towards" at one place are two cameras.
            if (heading >= 0 && cameras.containsKey(id) && cameras.get(id).heading != heading) id += "," + direct.trim();
            cameras.putIfAbsent(id, new Camera(id, false, lat, lng, heading, width, limit, road, level, kinds));
        }
        return new SpeedCameraData(new ArrayList<>(cameras.values()), rows, bad);
    }

    private static List<String> words(String kinds) { return Arrays.asList(kinds.trim().split(" +")); }

    private static Type type(List<String> kinds) {
        if (kinds.contains("average")) return Type.ZONE;
        if (kinds.contains("red")) return kinds.contains("speed") ? Type.RED_LIGHT_AND_SPEED : Type.RED_LIGHT;
        return kinds.size() == 1 && kinds.contains("speed") ? Type.FIXED_SPEED : Type.OTHER;
    }

    /** By the whole address, county and district included. */
    static CameraRoad level(String address) { return CameraRoad.of(place(address)); }

    /** Taiwan with Penghu, Kinmen and Matsu. False for NaN. */
    static boolean inTaiwan(double lat, double lng) {
        return lat > 21.5 && lat < 26.6 && lng > 118.0 && lng < 122.6;
    }

    private static double number(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private static int limit(String s) { return limit(number(s)); }

    /** 0 for what cannot be a limit. */
    static int limit(double v) {
        return v >= 10 && v <= 130 ? (int) v : 0;
    }

    /** UTF-8 as published (with a byte order mark), or Big5, which older government files use. */
    static String decode(byte[] b) {
        for (Charset charset : Arrays.asList(StandardCharsets.UTF_8, Charset.forName("Big5"))) {
            try {
                String s = charset.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(b)).toString();
                return s.startsWith("\uFEFF") ? s.substring(1) : s;
            } catch (CharacterCodingException e) {
                // the next one
            }
        }
        throw new IllegalArgumentException("unknown text encoding");
    }

    static List<String[]> csv(String text) {
        List<String[]> table = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i <= text.length(); i++) {
            char c = i < text.length() ? text.charAt(i) : '\n';
            if (quoted && i < text.length()) {
                if (c != '"') cell.append(c);
                else if (i + 1 < text.length() && text.charAt(i + 1) == '"') cell.append(text.charAt(++i));
                else quoted = false;
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',' || c == '\n') {
                row.add(cell.toString());
                cell.setLength(0);
                if (c == ',') continue;
                if (row.size() > 1 || !row.get(0).trim().isEmpty()) table.add(row.toArray(new String[0]));
                row.clear();
            } else if (c != '\r') {
                cell.append(c);
            }
        }
        return table;
    }

    // ---- the road ------------------------------------------------------------------------

    private static final Pattern ROAD = Pattern.compile("國道[一二三四五六七八九十\\d]+號?(?:甲線?)?|[台臺縣市]道?[一二三四五六七八九十\\d]+ ?[甲乙丙丁戊己庚辛壬癸]?線"
            + "|\\d+ ?[甲乙丙丁戊己庚辛壬癸]?(?:線|縣道|市道)|[\\u4e00-\\u9fff]{1,6}?(?:大道|公路|路|街)(?:[一二三四五六七八九十\\d]+段)?");
    private static final Pattern NUMBERED_EXPRESSWAY = Pattern.compile("([台臺]\\d+[甲乙丙丁戊己庚辛壬癸]?線)(?:西濱|萬瑞)?快速(?:公路|道路)");
    /** A county, a district or both: "西屯區" of "西屯區市政路", but nothing of "環市路", "園區三路" and "工業區一路". */
    private static final String DISTRICT = "(?:[東西南北中]區|[\\u4e00-\\u9fff]{2,3}?(?<![路街道段業])[區鄉鎮市]|前鎮)";
    private static final Pattern AREA = Pattern.compile("^(?:..[縣市])?" + DISTRICT + "?(?![路街])(?=[\\u4e00-\\u9fff]{2})");
    /** The same where a name begins further on, a park, and two districts of Kaohsiung written without 區. */
    private static final Pattern AREAS = Pattern.compile("[\\u4e00-\\u9fff]{0,3}科學(?:工業)?園區|(?<![\\u4e00-\\u9fff\\d])(?:"
            + "(?:..[縣市]" + DISTRICT + "?|" + DISTRICT + ")(?![路街])(?=[\\u4e00-\\u9fff]{2})|(?:三民|楠梓)(?=[\\u4e00-\\u9fff]{2}[一二三四五六七八九十]?(?:公路|路|街)))");
    private static final Pattern BETWEEN = Pattern.compile("(與)|(?<=\\d)公[里尺]");
    /** A road as well, but not written so that its name is sure: "台61乙", "市道188號", "南崗一(二)路". */
    private static final Pattern ANOTHER = Pattern.compile("[台臺]\\d+(?![\\d線甲乙丙丁戊己庚辛壬癸])|[台臺]\\d+[甲乙丙丁戊己庚辛壬癸](?!線)|[縣市]道\\d+號|中山高|便道"
            + "|(?<![\\u4e00-\\u9fff])[路街](?![口段邊旁])");
    /** Not the name of a street: "高架道和平東路", "鄉道路", "字路", "一路". */
    private static final Pattern NO_NAME = Pattern.compile("高架(?!道路$)|[岔字]路|下坡路|快道路|^(?:號|[鄉縣市]道路|[一二三四五六七八九十]+[路街])");

    /** The road named with the direction ("文化一路雙向"), or else the only one in the address. */
    static String road(String direct, String address) {
        List<String> found = roads(plain(direct).replaceAll("往.*", ""));
        if (found.isEmpty()) found = roads(plain(place(address)));
        return found.size() == 1 ? found.get(0) : "";
    }

    /** An address without county and district. */
    private static String place(String address) { return AREA.matcher(address.trim()).replaceFirst(""); }

    /** The roads named in a text, and "" for one whose name is in doubt: better none than a wrong one. */
    private static List<String> roads(String text) {
        List<String> found = new ArrayList<>();
        // "台64線快速公路" is one road.
        String s = NUMBERED_EXPRESSWAY.matcher(text).replaceAll("$1");
        s = AREAS.matcher(BETWEEN.matcher(s).replaceAll(" $1 ")).replaceAll(" ");
        Matcher m = ROAD.matcher(s);
        for (int end = 0; m.find(); end = m.end()) {
            String name = m.group();
            // Longer than a name is: only the end of it was found.
            boolean cut = m.start() > end && isChinese(name.charAt(0)) && isChinese(s.charAt(m.start() - 1)) && STREET_END.matcher(name).find();
            // "中華路與中華路1483巷口" is as much in the lane.
            boolean lane = found.contains(name) && s.substring(0, m.start()).trim().endsWith("與");
            if (cut || lane || NO_NAME.matcher(name).find()) name = "";
            if (!found.contains(name)) found.add(name);
        }
        if (ANOTHER.matcher(s).find() && !found.contains("")) found.add("");
        return found;
    }

    private static final Pattern STREET_END = Pattern.compile("(?:大道|公路|路|街)(?:[一二三四五六七八九十\\d]+段)?$");

    private static boolean isChinese(char c) { return c >= '\u4e00' && c <= '\u9fff'; }

    // ---- the direction, free text --------------------------------------------------------

    private static final String POINT = "([東西南北]{1,2})";
    /** "南向60北向70": two cameras in one row. */
    private static final Pattern LIMIT_EACH_WAY = Pattern.compile(POINT + "向(\\d{2,3})" + POINT + "向(\\d{2,3})");
    /** "北向南", "北往南", "東往西向". */
    private static final Pattern FROM_TO = Pattern.compile(POINT + "[向往]" + POINT + "向?");
    /** "南向", "往南", "往南方向", "南下車道", "往北上方向", "介壽路往北", "南北向", "往南北". */
    private static final Pattern TOWARDS = Pattern.compile("(?:.*往)?" + POINT + "(?:下|上)?(?:向|方向|車道)?");
    /** "國道一號", "台61線", "158 縣道", "台64線快速公路". As in tech_enforcement.py. */
    private static final Pattern NUMBERED_ROAD = Pattern.compile("國道|[省縣市鄉]道|\\d ?[甲乙丙丁戊己庚辛壬癸]?線|快速");
    private static final Pattern BOTH = Pattern.compile("雙向|多向|相向");
    private static final int UNKNOWN = -2, ANY = -1;

    /** The heading of the traffic watched, or -1 for both directions and for text that does not say. */
    static int heading(String direct) { return Math.max(ANY, read(direct)); }

    /** Whether the text says which way, "both" included. "往大溪方向" (towards a town) does not. */
    static boolean understood(String direct) { return read(direct) != UNKNOWN; }

    private static int read(String direct) {
        if (BOTH.matcher(direct).find() || LIMIT_EACH_WAY.matcher(plain(direct)).matches()) return ANY;
        int found = UNKNOWN;
        for (String part : plain(direct).split("\\s+")) {
            int one = one(part);
            if (one == UNKNOWN) return UNKNOWN;
            found = found == UNKNOWN || found == one ? one : ANY;
        }
        return found;
    }

    private static int one(String s) {
        Matcher m = FROM_TO.matcher(s);
        if (m.matches()) {
            int from = compass(m.group(1)), to = compass(m.group(2));
            return from >= 0 && to >= 0 && (from + 180) % 360 == to ? to : UNKNOWN;
        }
        m = TOWARDS.matcher(s);
        return m.matches() ? compass(m.group(1)) : UNKNOWN;
    }

    /** Without notes in brackets such as "(區間測速)". */
    private static String plain(String direct) { return direct.replaceAll("[(（].*?[)）]", " ").trim(); }

    /** Degrees for "南" or "西南"; -1 for an axis such as "南北". */
    private static int compass(String s) {
        switch (s) {
            case "北": return 0;
            case "東": return 90;
            case "南": return 180;
            case "西": return 270;
            case "東北": case "北東": return 45;
            case "東南": case "南東": return 135;
            case "西南": case "南西": return 225;
            case "西北": case "北西": return 315;
            case "南北": case "北南": case "東西": case "西東": return ANY;
            default: return UNKNOWN;
        }
    }
}
