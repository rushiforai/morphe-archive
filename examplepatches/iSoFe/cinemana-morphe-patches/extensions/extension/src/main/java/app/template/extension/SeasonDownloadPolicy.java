package app.template.extension;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pure rules, independently tested. Never silently upgrade quality or advance on enqueue. */
final class SeasonDownloadPolicy {
    private static final Pattern HEIGHT = Pattern.compile("(?:^|[^0-9])([0-9]{3,4})\\s*p?(?:$|[^0-9])");
    static int height(String resolution, String name) {
        for (String raw : new String[]{resolution, name}) {
            if (raw == null) continue;
            String s = raw.toLowerCase(Locale.ROOT).trim();
            if (s.contains("x") || s.contains("×")) {
                String[] pair = s.split("[x×]");
                if (pair.length == 2) s = pair[1].trim();
            }
            Matcher m = HEIGHT.matcher(s);
            if (m.find()) {
                int n = Integer.parseInt(m.group(1));
                if (n >= 144 && n <= 4320) return n;
            }
            if (s.equals("4k") || s.equals("uhd")) return 2160;
            if (s.equals("fhd") || s.equals("full hd")) return 1080;
            if (s.equals("hd")) return 720;
            if (s.equals("sd")) return 480;
        }
        return -1;
    }
    static boolean better(int candidate, int current, int wanted) {
        return candidate > 0 && candidate <= wanted && candidate > current;
    }
    enum Action { START, WAIT, NEXT, STOP }
    static Action status(String nativeStatus, boolean launched) {
        if (nativeStatus == null) return launched ? Action.WAIT : Action.START;
        switch (nativeStatus) {
            case "COMPLETED": return Action.NEXT;
            case "PENDING": case "STARTED": case "PROGRESS": case "RETRY": return Action.WAIT;
            default: return Action.STOP;
        }
    }
}
