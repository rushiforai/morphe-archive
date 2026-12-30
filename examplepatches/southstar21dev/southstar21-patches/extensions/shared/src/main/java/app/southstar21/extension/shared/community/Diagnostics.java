package app.southstar21.extension.shared.community;

import android.content.Context;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** What a report can carry about this phone and its patches, read only when asked. */
public final class Diagnostics {
    static final String SETTINGS_MENU = "Settings menu", COMMUNITY = "Community", NOT_SURE = "Unknown patch";

    /**
     * A stored value that reads like a choice: a choice's name (ON_REELS, liquid_glass), a color,
     * or a short list of names. Never text someone typed: no spaces, slashes, @, dots, and no
     * mixed-case words like a name or a tag.
     */
    private static final String NAME = "(?:[A-Z][A-Z0-9_]*|[a-z][a-z0-9_]*)";
    private static final Pattern CHOICE = Pattern.compile("#[0-9A-Fa-f]{6}(?:[0-9A-Fa-f]{2})?|" + NAME + "(?:," + NAME + ")*");
    private static final Pattern NUMBER = Pattern.compile("-?\\d{1,9}(\\.\\d{1,4})?");
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9_-]{1,24}");
    /** Keys that keep a patch set's own bookkeeping rather than a setting. */
    private static final Pattern INTERNAL = Pattern.compile(
            ".*(migrat|first_time|first_run|last_seen|_last_|^last_|_version|timestamp|_history|_cache|_id$|token"
                    + "|install_|backup|onboard|changelog|_dismissed).*");
    /** Keys that may hold who someone is: never reported, whatever the value looks like. */
    private static final Pattern PERSONAL = Pattern.compile(
            ".*(account|user|uid|fbid|_pk$|^pk_|email|phone|login|session|cookie|password|name$).*");
    /** Keys of a text setting: whatever is stored there was typed, so it never goes, one word or not. */
    private static final Pattern TYPED = Pattern.compile(
            ".*(^|_)(text|texts|message|caption|nick|nickname|tag|tags|label|bio|note|notes|search|query|keyword|"
                    + "keywords|word|words|custom|prefix|suffix|emoji|signature|url|link|path|string)(_|$).*");
    /** A long run of digits: an account, a phone number or a time, not a setting. */
    private static final Pattern DIGITS = Pattern.compile(".*\\d{7,}.*");
    /** Words written their own way in titles made from keys. */
    private static final Map<String, String> WORDS = new HashMap<>();

    static {
        WORDS.put("amoled", "AMOLED");
        WORDS.put("dm", "DM");
        WORDS.put("dms", "DMs");
        WORDS.put("ui", "UI");
        WORDS.put("gif", "GIF");
        WORDS.put("gifs", "GIFs");
        WORDS.put("hd", "HD");
        WORDS.put("ai", "AI");
        WORDS.put("url", "URL");
        WORDS.put("instagram", "Instagram");
        WORDS.put("reels", "Reels");
    }

    private Diagnostics() {
    }

    // region This phone

    static final class Phone {
        String app, patches, model, android;

        /** "Instagram 460.0.0.45.74, patches v1.7.0-dev.9, Galaxy S26 Ultra, Android 16" */
        String line() {
            return app + ", patches " + patches + ", " + model + ", " + android;
        }
    }

    static Phone phone(Context c) {
        Phone p = new Phone();
        String version = null;
        try {
            version = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Throwable ignored) {
            // Said as unknown below.
        }
        p.app = CommunityApp.get().name() + " " + (version != null && !version.isEmpty() ? version : "(version unknown)");
        String patches = CommunityApp.get().patchesVersion();
        p.patches = patches.startsWith("v") ? patches : "v" + patches;
        p.model = model();
        p.android = "Android " + Build.VERSION.RELEASE;
        return p;
    }

    /** "Samsung SM-S948B", or the name it's sold under where the phone says it ("Xiaomi 14T"). */
    private static String model() {
        String maker = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.trim();
        String model = Build.MODEL == null ? "" : Build.MODEL.trim();
        String market = marketName();
        if (market != null) model = market;
        if (!maker.isEmpty()) maker = maker.substring(0, 1).toUpperCase(Locale.US) + maker.substring(1);
        if (model.toLowerCase(Locale.US).startsWith(maker.toLowerCase(Locale.US))) return model;
        return (maker + " " + model).trim();
    }

    /** The marketing name some makers put in a system property; null where there's none. */
    private static String marketName() {
        try {
            Class<?> props = Class.forName("android.os.SystemProperties");
            java.lang.reflect.Method get = props.getMethod("get", String.class);
            for (String key : new String[]{"ro.product.marketname", "ro.config.marketing_name",
                    "ro.product.vendor.marketname"}) {
                Object value = get.invoke(null, key);
                if (value instanceof String) {
                    String name = ((String) value).trim();
                    if (!name.isEmpty() && name.length() <= 40) return name;
                }
            }
        } catch (Throwable ignored) {
            // The model's code it is.
        }
        return null;
    }

    // endregion

    // region These patches

    /** "Style, frost, drop size and 11 more values" */
    static String settingsSummary(List<String[]> rows) {
        if (rows.isEmpty()) return "No settings to send";
        List<String> names = new ArrayList<>();
        for (int i = 0; i < rows.size() && i < 3; i++) names.add(i == 0 ? rows.get(i)[0] : lower(rows.get(i)[0]));
        int more = rows.size() - names.size();
        if (more > 0) return String.join(", ", names) + " and " + more + (more == 1 ? " more value" : " more values");
        if (names.size() == 1) return names.get(0);
        return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
    }

    /** The app's patches in this build; none if they can't be read. */
    private static List<CommunityApp.Subject> subjects() {
        try {
            return CommunityApp.get().subjects();
        } catch (Throwable ignored) {
            return new ArrayList<>();
        }
    }

    /** Titles of the other patches of ours that are on. */
    static List<String> otherPatches(CommunityApp.Subject except) {
        List<String> titles = new ArrayList<>();
        for (CommunityApp.Subject p : subjects()) {
            if (p.on && (except == null || !p.title.equals(except.title))) titles.add(p.title);
        }
        return titles;
    }

    /** The picker's list: the patches in this build, then Community (themes and these reports), "Settings menu" and the unknown patch. */
    static List<String> patchTitles() {
        List<String> titles = new ArrayList<>();
        for (CommunityApp.Subject p : subjects()) titles.add(p.title);
        if (!titles.contains(COMMUNITY)) titles.add(COMMUNITY);
        titles.add(SETTINGS_MENU);
        titles.add(NOT_SURE);
        return titles;
    }

    static CommunityApp.Subject subject(String title) {
        for (CommunityApp.Subject p : subjects()) if (p.title.equals(title)) return p;
        return null;
    }

    /** "Drop size" to "drop size" in a list, leaving names like "AMOLED" alone. */
    private static String lower(String title) {
        if (title.length() > 1 && Character.isUpperCase(title.charAt(1))) return title;
        return title.substring(0, 1).toLowerCase(Locale.US) + title.substring(1);
    }

    // endregion

    // region What stopped working

    static final int MAX_SAFE_MESSAGE = 100;
    /** A code name in quotes, as Java's own messages quote them: 'int android.view.View.getWidth()'. */
    private static final Pattern CODE_NAME = Pattern.compile(
            "(?:[\\w$\\[\\]<>]+ )?[\\w$]+(?:\\.[\\w$<>]+)+(?:\\([\\w$.,\\[\\] ]*\\))?");
    private static final Pattern DOUBLE_QUOTED = Pattern.compile("\"[^\"]*\"?");
    private static final Pattern SINGLE_QUOTED = Pattern.compile("'([^']*)'");
    private static final Pattern WEB = Pattern.compile("\\S*(?:://|www\\.|@)\\S*");
    private static final Pattern PATH = Pattern.compile("(?<![\\w.])/\\S+");
    private static final Pattern LONG_NUMBER = Pattern.compile("\\d{5,}");

    /** A feature that stopped working, as a report carries it: never view text or anything typed. */
    public static final class Stopped {
        final String feature, patch;
        public final String error;
        public final List<String> frames;
        final boolean lastSession;

        public Stopped(String feature, String patch, String error, List<String> frames, boolean lastSession) {
            this.feature = feature;
            this.patch = patch;
            this.error = error;
            this.frames = frames;
            this.lastSession = lastSession;
        }

        /** "Glow on posts (Look)", and when it was if not now. */
        public String title() {
            return feature + " (" + patch + ")" + (lastSession ? ", last session" : "");
        }
    }

    /**
     * An exception's message as a public issue may show it, or null. Messages can hold anything,
     * text from a view or a link included, so only Java's own kind of message is kept: its first
     * line, anything quoted dropped unless it's a code name, no links, paths or long numbers, no
     * letters outside plain ASCII, and short.
     */
    public static String safeMessage(String message) {
        if (message == null) return null;
        int nl = message.indexOf('\n');
        String s = (nl >= 0 ? message.substring(0, nl) : message).trim();
        if (s.isEmpty()) return null;
        // Text in another script, or emoji: most likely something a person wrote.
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 || c > 0x7E) return null;
        }
        s = DOUBLE_QUOTED.matcher(s).replaceAll("\"...\"");
        java.util.regex.Matcher quoted = SINGLE_QUOTED.matcher(s);
        StringBuffer kept = new StringBuffer();
        while (quoted.find()) {
            String inside = quoted.group(1);
            String replacement = CODE_NAME.matcher(inside).matches() ? "'" + inside + "'" : "'...'";
            quoted.appendReplacement(kept, java.util.regex.Matcher.quoteReplacement(replacement));
        }
        quoted.appendTail(kept);
        s = kept.toString();
        s = WEB.matcher(s).replaceAll("...");
        s = PATH.matcher(s).replaceAll("...");
        s = LONG_NUMBER.matcher(s).replaceAll("#");
        s = s.trim();
        if (s.isEmpty()) return null;
        return s.length() > MAX_SAFE_MESSAGE ? s.substring(0, MAX_SAFE_MESSAGE - 3).trim() + "..." : s;
    }

    // endregion

    // region Other patch sets

    /** A patch set other than ours, found in the app. */
    public static final class OtherSet {
        final String name;
        /** Changed settings only, {title, value, "clash" or ""}. */
        final List<String[]> settings;
        /** The form's choice: send these settings with the report. */
        boolean sent;

        public OtherSet(String name, List<String[]> settings) {
            this.name = name;
            this.settings = settings;
        }

        /** The issue's label names only these two. */
        boolean labelled() {
            return "Piko".equals(name) || "HushGram".equals(name);
        }

        int clashes() {
            int n = 0;
            for (String[] s : settings) if (s.length > 2 && "clash".equals(s[2])) n++;
            return n;
        }
    }

    public static List<String> sorted(Set<String> keys) {
        List<String> list = new ArrayList<>();
        for (String k : keys) if (k != null) list.add(k);
        Collections.sort(list);
        return list;
    }

    /** A stored value in words, or null if it isn't a plain setting (or might be something typed). */
    public static String word(String key, Object value) {
        String lower = key.toLowerCase(Locale.US);
        if (INTERNAL.matcher(lower).matches() || PERSONAL.matcher(lower).matches()) return null;
        if (value instanceof Boolean) return (Boolean) value ? "On" : "Off";
        // Bigger numbers are a time or an id, not a setting.
        if (value instanceof Integer) return Math.abs((long) (Integer) value) < 1_000_000L ? String.valueOf(value) : null;
        if (value instanceof Long) {
            long l = (Long) value;
            return Math.abs(l) < 1_000_000L ? String.valueOf(l) : null;
        }
        if (value instanceof Float) {
            float f = (Float) value;
            return Float.isNaN(f) || Float.isInfinite(f) ? null : NUMBER.matcher(String.valueOf(f)).matches()
                    ? String.valueOf(f) : null;
        }
        if (value instanceof String) {
            String s = ((String) value).trim();
            if (s.isEmpty() || s.length() > 40 || TYPED.matcher(lower).matches()) return null;
            if (DIGITS.matcher(s).matches()) return null;
            if (NUMBER.matcher(s).matches()) return s;
            if (!CHOICE.matcher(s).matches()) return null;
            // NEVER, ON_REELS: the choice's name in words.
            return s.matches("[A-Z][A-Z0-9_]*") || s.matches("[a-z][a-z0-9_]*") ? readable(s) : s;
        }
        if (value instanceof Set) {
            if (TYPED.matcher(lower).matches()) return null;
            List<String> items = new ArrayList<>();
            for (Object o : (Set<?>) value) {
                if (!(o instanceof String) || !TOKEN.matcher((String) o).matches()) return null;
                items.add(readable((String) o));
            }
            if (items.isEmpty()) return "None";
            Collections.sort(items);
            String out = String.join(", ", items);
            return out.length() > 120 ? null : out;
        }
        return null;
    }

    /** "hushgram_hide_tab_bar_reels" to "Hide tab bar reels". */
    public static String title(String key, String prefix) {
        String k = key.startsWith(prefix) ? key.substring(prefix.length()) : key;
        String t = readable(k);
        return t.isEmpty() ? key : t;
    }

    /** "ON_REELS" or "on_reels" to "On reels", keeping words like AMOLED and DMs. */
    public static String readable(String s) {
        StringBuilder out = new StringBuilder();
        for (String w : s.toLowerCase(Locale.US).split("[_\\-]+")) {
            if (w.isEmpty()) continue;
            String known = WORDS.get(w);
            if (out.length() > 0) out.append(' ');
            out.append(known != null ? known : w);
        }
        if (out.length() > 0) out.setCharAt(0, Character.toUpperCase(out.charAt(0)));
        return out.toString();
    }

    // endregion
}
