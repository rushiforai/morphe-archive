package tw.maps;

import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Tells whether two names are surely of different roads, whichever way each is written. */
final class RoadNames {
    private static final String DIGITS = "一二三四五六七八九";
    private static final Pattern FREEWAY = Pattern.compile("國道(\\d+)|(中山高)|(福爾摩沙高|北二高|二高)|(蔣渭水高|北宜高)");
    private static final Pattern PROVINCIAL = Pattern.compile("(?:台|省道)(\\d+)([甲乙丙丁戊己庚辛壬癸]?)");
    private static final Pattern COUNTY = Pattern.compile("(?:[縣市]道?)?(\\d{3})([甲乙丙丁戊己庚辛壬癸]?)(?:線|縣道|市道|號)?");
    private static final Pattern SECTION = Pattern.compile("[\\d" + DIGITS + "十]+段.*$");
    private static final Pattern CHINESE = Pattern.compile("[\\u4e00-\\u9fff]");

    /** 2A is how 2甲 is written in English. Maps has 台1己線 and 台2庚線 too. */
    private static final String BRANCHES = "甲乙丙丁戊己庚辛壬癸";
    private static final Pattern FREEWAY_BRANCH = Pattern.compile("國道(\\d+)號?([甲乙丙丁戊己庚辛壬癸])");
    private static final Pattern NUMBER = Pattern.compile("國道[\\d" + DIGITS + "]+號?[甲乙丙丁戊己庚辛壬癸]?|(?:[台臺]|省道)[\\d" + DIGITS + "]+[甲乙丙丁戊己庚辛壬癸]?(?=線)");
    private static final Pattern FREEWAY_EN = Pattern.compile(
            "\\b(?:(?:national|nat'?l\\.?)\\s+(?:freeway|fwy\\.?|highway|hwy\\.?)|freeway|fwy\\.?)\\s*(?:no\\.?\\s*)?(\\d+)([a-j]?)\\b"
            + "|\\b(?:(sun yat-?sen|zhongshan)|(formosa)|(chiang wei-?shui))\\s+(?:freeway|fwy\\b|expressway)", Pattern.CASE_INSENSITIVE);
    private static final Pattern PROVINCIAL_EN = Pattern.compile(
            "\\b(?:provincial\\s+(?:highway|hwy\\.?|road|rd\\.?)|prov\\.?\\s+(?:highway|hwy\\.?|rd\\.?)|expressway|expy\\.?|highway|hwy\\.?|taiwan)\\s*(?:no\\.?\\s*)?(\\d{1,2})([a-j]?)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern COUNTY_EN = Pattern.compile(
            "\\b(?:county|city)\\s+(?:route|road|rd\\.?|highway|hwy\\.?)\\s*(?:no\\.?\\s*)?(\\d{3})([a-j]?)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern SECTION_EN = Pattern.compile("\\b(?:section|sec\\.?)\\s*\\d+\\b", Pattern.CASE_INSENSITIVE);
    /** What Maps draws around the number: a plum blossom, a triangle or a rectangle, as on the signs. */
    private static final Pattern SHIELD = Pattern.compile("/shield-(flower|triangle|rectangle)[^?]*.*[?&]text=([^&]+)");

    private RoadNames() {}

    /** As [key], and for names in English too: E and the name for a street, which is never the same as one in Chinese. */
    static String read(String name) {
        if (name == null) return "";
        if (CHINESE.matcher(name).find()) {
            String s = digits(name);
            Matcher m = FREEWAY_BRANCH.matcher(s);
            return m.find() ? "N" + m.group(1) + m.group(2) : key(name);
        }
        String number = english(name);
        if (!number.isEmpty()) return number;
        String s = SECTION_EN.matcher(name).replaceAll(" ").toLowerCase(Locale.ROOT).replaceAll("\\broad\\b", "rd").replaceAll("\\bstreet\\b", "st")
                .replaceAll("\\bboulevard\\b", "blvd").replaceAll("\\bavenue\\b", "ave").replaceAll("[^a-z0-9]+", "");
        return s.isEmpty() ? "" : "E" + s;
    }

    /** The road of the number in a name in English, or "". */
    private static String english(String name) {
        Matcher m = FREEWAY_EN.matcher(name);
        if (m.find()) return m.group(1) != null ? "N" + m.group(1) + branch(m.group(2)) : m.group(3) != null ? "N1" : m.group(4) != null ? "N3" : "N5";
        m = COUNTY_EN.matcher(name);
        if (m.find()) return "C" + m.group(1) + branch(m.group(2));
        m = PROVINCIAL_EN.matcher(name);
        return m.find() ? "T" + m.group(1) + branch(m.group(2)) : "";
    }

    private static String branch(String letter) {
        return letter.isEmpty() ? "" : String.valueOf(BRANCHES.charAt(Character.toLowerCase(letter.charAt(0)) - 'a'));
    }

    /** The road of a shield, from the address Maps loads it from; or "". */
    static String shield(String address) {
        if (address == null) return "";
        Matcher m = SHIELD.matcher(address);
        if (!m.find()) return "";
        String text;
        try {
            text = URLDecoder.decode(m.group(2), "UTF-8");
        } catch (Exception e) {
            return "";
        }
        if (text.matches("\\d+[A-Ja-j]")) text = text.substring(0, text.length() - 1) + branch(text.substring(text.length() - 1));
        if (!text.matches("\\d+[甲乙丙丁戊己庚辛壬癸]?")) return "";
        // A district road has a rectangle as well, but with the name of its county before the number.
        return (m.group(1).equals("flower") ? "N" : m.group(1).equals("triangle") ? "T" : "C") + text;
    }

    /** Every freeway and provincial road named in a text. */
    static List<String> numbers(String text) {
        List<String> found = new ArrayList<>();
        if (text == null) return found;
        Matcher m = NUMBER.matcher(text);
        while (m.find()) found.add(read(m.group().startsWith("國") ? m.group() : m.group() + "線"));
        for (Pattern p : new Pattern[] {FREEWAY_EN, PROVINCIAL_EN}) {
            m = p.matcher(text);
            while (m.find()) found.add(english(m.group()));
        }
        return found;
    }

    static boolean numbered(String key) { return !key.isEmpty() && "NTC".indexOf(key.charAt(0)) >= 0; }

    /** A freeway or an expressway: nobody is on it but by a ramp, and streets run beneath and beside it. */
    static boolean limited(String key) { return key.startsWith("N") || key.matches("T(6[1-8]|7[2-8]|8[2-8])[甲乙丙丁戊己庚辛壬癸]?"); }

    private static String digits(String name) {
        String s = name.replace('臺', '台').replaceAll("\\s", "").replace("國道十號", "國道10號");
        for (int d = 1; d <= 9; d++) {
            char digit = DIGITS.charAt(d - 1);
            s = s.replace("國道" + digit, "國道" + d).replace("台" + digit + "線", "台" + d + "線");
        }
        return s;
    }

    /**
     * False whenever in doubt: a name missing or not Chinese, a street that may well carry the numbered road, or a branch
     * and its main road: Maps names a step 台2庚線 that goes on along 台2線 for kilometres.
     * A freeway is no other road at all.
     */
    static boolean differ(String a, String b) {
        String x = main(key(a)), y = main(key(b));
        if (x.isEmpty() || y.isEmpty() || x.equals(y)) return false;
        char k = x.charAt(0), l = y.charAt(0);
        return k == 'N' || l == 'N' || k == l;
    }

    private static String main(String key) { return numbered(key) ? key.replaceFirst("[" + BRANCHES + "]$", "") : key; }

    /** N1 for a freeway, T17甲 for a provincial and C191 for a county road, S and the name without section for a street. */
    static String key(String name) {
        if (name == null || !CHINESE.matcher(name).find()) return "";
        String s = digits(name);
        Matcher m = FREEWAY.matcher(s);
        if (m.find()) return m.group(1) != null ? "N" + m.group(1) : m.group(2) != null ? "N1" : m.group(3) != null ? "N3" : "N5";
        m = PROVINCIAL.matcher(s);
        if (m.find()) return "T" + m.group(1) + m.group(2);
        m = COUNTY.matcher(s);
        if (m.find()) return "C" + m.group(1) + m.group(2);
        s = SECTION.matcher(s).replaceFirst("");
        return s.isEmpty() ? "" : "S" + s;
    }
}
