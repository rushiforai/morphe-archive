package app.southstar21.extension.instagram.community;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import app.southstar21.extension.instagram.PatchRegistry;
import app.southstar21.extension.instagram.BuildConfig;
import app.southstar21.extension.instagram.Crashes;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.compat.Compatibility;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.settings.TimeSetting;

/** What a bug report can carry about this phone and its patches, read only when asked. */
final class Diagnostics {
    static final String SETTINGS_MENU = "Settings menu", COMMUNITY = "Community", NOT_SURE = "Unknown patch";

    /** Piko's settings. */
    private static final String PIKO_PREFS = "piko_settings";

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

        /** "Instagram 459.0.0.47.68, patches v1.7.0-dev.9, Galaxy S26 Ultra, Android 16" */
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
        p.app = "Instagram " + (version != null && !version.isEmpty() ? version : "(version unknown)");
        String patches = BuildConfig.PATCHES_VERSION;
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

    /** The patch's settings as its page shows them, {title, value}. */
    static List<String[]> settingsOf(PatchSettings patch) {
        List<String[]> rows = new ArrayList<>();
        if (patch == null) return rows;
        try {
            Map<Setting, String> groups = groupTitles(patch);
            List<Setting> shown = new ArrayList<>();
            Set<String> keys = new HashSet<>();
            for (Setting s : patch.allSettings()) {
                if (s == patch.enabled || s.key == null || s.key.isEmpty() || !keys.add(s.key)) continue;
                if (s.shownWhen != null && !s.shownWhen.get()) continue;
                if (value(s) != null) shown.add(s);
            }
            // Two settings with one name (a blur for the bar and one for the header) say where they are.
            Map<String, Integer> names = new HashMap<>();
            for (Setting s : shown) names.put(s.title, names.containsKey(s.title) ? names.get(s.title) + 1 : 1);
            for (Setting s : shown) {
                String title = s.title;
                if (names.get(title) > 1) {
                    // The switch it hangs off says most (Glass text field); else its group (Sheets).
                    String where = s.shownWhen != null && s.shownWhen.title != null ? s.shownWhen.title : groups.get(s);
                    if (where != null) title += " (" + where + ")";
                }
                rows.add(new String[]{title, value(s)});
            }
        } catch (Throwable ignored) {
            // What was read so far.
        }
        return rows;
    }

    /** "Style, frost, drop size and 11 more values" */
    static String settingsSummary(PatchSettings patch) {
        List<String[]> rows = settingsOf(patch);
        if (rows.isEmpty()) return "No settings to send";
        List<String> names = new ArrayList<>();
        for (int i = 0; i < rows.size() && i < 3; i++) names.add(i == 0 ? rows.get(i)[0] : lower(rows.get(i)[0]));
        int more = rows.size() - names.size();
        if (more > 0) return String.join(", ", names) + " and " + more + (more == 1 ? " more value" : " more values");
        if (names.size() == 1) return names.get(0);
        return String.join(", ", names.subList(0, names.size() - 1)) + " and " + names.get(names.size() - 1);
    }

    /** Titles of the other included patches that are on. */
    static List<String> otherPatches(PatchSettings except) {
        List<String> titles = new ArrayList<>();
        try {
            for (PatchSettings p : PatchRegistry.includedPatches()) {
                if (p != except && p.isActive()) titles.add(p.title);
            }
        } catch (Throwable ignored) {
            // None known.
        }
        return titles;
    }

    /** The picker's list: included patches, then Community (themes and these reports), "Settings menu" and the unknown patch. */
    static List<String> patchTitles() {
        List<String> titles = new ArrayList<>();
        try {
            for (PatchSettings p : PatchRegistry.includedPatches()) titles.add(p.title);
        } catch (Throwable ignored) {
            // The ones below still fit.
        }
        if (!titles.contains(COMMUNITY)) titles.add(COMMUNITY);
        titles.add(SETTINGS_MENU);
        titles.add(NOT_SURE);
        return titles;
    }

    static PatchSettings patchNamed(String title) {
        if (title == null) return null;
        try {
            for (PatchSettings p : PatchRegistry.includedPatches()) if (title.equals(p.title)) return p;
        } catch (Throwable ignored) {
            // Not one of them.
        }
        return null;
    }

    /** A setting's value as the menu words it: "On", "62", "60 min", "22:30", "Liquid Glass"; null to leave out. */
    private static String value(Setting s) {
        if (s instanceof BooleanSetting) return ((BooleanSetting) s).get() ? "On" : "Off";
        if (s instanceof IntSetting) return format((IntSetting) s, ((IntSetting) s).get());
        if (s instanceof ChoiceSetting) {
            ChoiceSetting c = (ChoiceSetting) s;
            int i = c.get();
            return c.isCustom(i) ? String.format("#%06X", c.getCustomColor() & 0xFFFFFF) : c.labels[i];
        }
        if (s instanceof TimeSetting) return TimeSetting.format(((TimeSetting) s).get());
        // Typed text (a custom message) never goes, and buttons have no value.
        return null;
    }

    /** The same words as the menu's slider: "62", "83%", "1.2×" and "60 min". */
    private static String format(IntSetting s, int value) {
        // No unit, or an empty one (the glass steps): the bare number, without a space after it.
        if (s.unit == null || s.unit.isEmpty()) return String.valueOf(value);
        if (":00".equals(s.unit)) return TimeSetting.format(value * 60);
        boolean attached = "%".equals(s.unit) || s.unit.startsWith(":") || "×".equals(s.unit);
        return attached ? value + s.unit : value + " " + s.unit;
    }

    private static Map<Setting, String> groupTitles(PatchSettings patch) {
        Map<Setting, String> out = new HashMap<>();
        List<SettingsGroup> all = new ArrayList<>(patch.groups);
        for (PatchSettings.CustomizePage page : patch.customizePages) {
            for (SettingsGroup g : page.groups) {
                all.add(g);
                for (Setting s : g.settings) if (g.title == null && !out.containsKey(s)) out.put(s, page.title);
            }
        }
        all.addAll(patch.studioGroups);
        for (SettingsGroup g : all) {
            if (g.title == null) continue;
            for (Setting s : g.settings) if (!out.containsKey(s)) out.put(s, g.title);
        }
        return out;
    }

    /** "Drop size" to "drop size" in a list, leaving names like "AMOLED" alone. */
    private static String lower(String title) {
        if (title.length() > 1 && Character.isUpperCase(title.charAt(1))) return title;
        return title.substring(0, 1).toLowerCase(Locale.US) + title.substring(1);
    }

    // endregion

    // region What stopped working

    /** Frames of ours a report carries per feature, after the one it was thrown at. */
    static final int REPORT_FRAMES = 6;
    /** Frames a crash carries: where it crashed in Instagram, then ours. */
    static final int CRASH_FRAMES = 10;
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
    static final class Stopped {
        final String feature, patch, error;
        final List<String> frames;
        final boolean lastSession;

        Stopped(String feature, String patch, String error, List<String> frames, boolean lastSession) {
            this.feature = feature;
            this.patch = patch;
            this.error = error;
            this.frames = frames;
            this.lastSession = lastSession;
        }

        /** "Glow on posts (Look)", and when it was if not now. */
        String title() {
            return feature + " (" + patch + ")" + (lastSession ? ", last session" : "");
        }
    }

    /** What stopped working in this session and the last, as a report carries it. Never throws. */
    static List<Stopped> stopped() {
        List<Stopped> out = new ArrayList<>();
        try {
            for (Health.Failure f : Health.snapshot()) out.add(stopped(f));
            // And Instagram's crashes of the last day: the reason a report is sent, often.
            for (Health.Failure f : Crashes.recent()) out.add(stopped(f));
        } catch (Throwable ignored) {
            // What was read so far.
        }
        return out;
    }

    static Stopped stopped(Health.Failure f) {
        String safe = safeMessage(f.message);
        // A crash keeps the frames where it happened, Instagram's too: they're what says why.
        List<String> frames = Crashes.isCrash(f) ? crashFrames(f.frames) : topFrames(f.frames);
        // A crash's context is our own words (the glass parts drawing then): safe to send as it is.
        String context = Crashes.isCrash(f) && f.context != null ? "; " + f.context : "";
        return new Stopped(f.feature, f.patch, f.typeLine() + (safe != null ? ": " + safe : "") + context, frames,
                f.lastSession);
    }

    /** A crash's frames as kept (see Crashes#keep), without the gaps, at most {@link #CRASH_FRAMES}. */
    static List<String> crashFrames(List<String> frames) {
        List<String> out = new ArrayList<>();
        for (int i = 0; frames != null && i < frames.size() && out.size() < CRASH_FRAMES; i++) {
            String frame = frames.get(i);
            if (frame != null && !"...".equals(frame)) out.add(frame);
        }
        return out;
    }

    /** Where it was thrown, then our frames under it: the ones that say which of our code it was. */
    static List<String> topFrames(List<String> frames) {
        List<String> out = new ArrayList<>();
        for (int i = 0; frames != null && i < frames.size() && out.size() < REPORT_FRAMES + 1; i++) {
            String frame = frames.get(i);
            if (frame == null || "...".equals(frame)) continue;
            if (i == 0 || frame.startsWith(Health.OURS)) out.add(frame);
        }
        return out;
    }

    /**
     * An exception's message as a public issue may show it, or null. Messages can hold anything,
     * text from a view or a link included, so only Java's own kind of message is kept: its first
     * line, anything quoted dropped unless it's a code name, no links, paths or long numbers, no
     * letters outside plain ASCII, and short.
     */
    static String safeMessage(String message) {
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

    /** A patch set other than ours, found in this Instagram. */
    static final class OtherSet {
        final String name;
        /** Changed settings only, {title, value, "clash" or ""}. */
        final List<String[]> settings;
        /** The form's choice: send these settings with the report. */
        boolean sent;

        OtherSet(String name, List<String[]> settings) {
            this.name = name;
            this.settings = settings;
        }

        int clashes() {
            int n = 0;
            for (String[] s : settings) if (s.length > 2 && "clash".equals(s[2])) n++;
            return n;
        }
    }

    /** Patch sets other than ours found in this Instagram; empty when none. Never throws. */
    static List<OtherSet> otherSets(Context c) {
        List<OtherSet> sets = new ArrayList<>();
        try {
            // As Compatibility tells: the status class alone is in other Morphe sets too.
            if (Compatibility.Source.PIKO.installed()) sets.add(new OtherSet("Piko", piko(c)));
        } catch (Throwable ignored) {
            // Not listed.
        }
        try {
            if (Compatibility.hushGramInstalled()) sets.add(new OtherSet("HushGram", hushGram()));
        } catch (Throwable ignored) {
            // Not listed.
        }
        return sets;
    }

    /**
     * Piko's changed settings. It stores a setting once it's been changed, so what's stored is
     * what was touched; a switch stored off is taken as back at its default, since its switches
     * start off.
     */
    private static List<String[]> piko(Context c) {
        List<String[]> rows = new ArrayList<>();
        Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        SharedPreferences prefs = app.getSharedPreferences(PIKO_PREFS, Context.MODE_PRIVATE);
        Map<String, ?> all = prefs.getAll();
        for (String key : sorted(all.keySet())) {
            Object value = all.get(key);
            if (Boolean.FALSE.equals(value)) continue;
            String worded = "navigation_tabs".equals(key) ? pikoTabs(value) : word(key, value);
            if (worded == null) continue;
            rows.add(new String[]{title(key, ""), worded, Compatibility.clashOn(key) ? "clash" : ""});
        }
        return rows;
    }

    /** "v2|home:1,reels:0,search:1|home" to "Home, Search": the tabs that show, in order. */
    private static String pikoTabs(Object value) {
        if (!(value instanceof String)) return null;
        String[] parts = ((String) value).split("\\|");
        String list = parts.length >= 2 ? parts[1] : parts[0];
        List<String> shown = new ArrayList<>();
        for (String tab : list.split(",")) {
            String[] kv = tab.split(":");
            if (kv.length != 2 || !TOKEN.matcher(kv[0]).matches()) return null;
            if ("1".equals(kv[1])) shown.add(readable(kv[0]));
        }
        String out = String.join(", ", shown);
        return shown.isEmpty() || out.length() > 120 ? null : out;
    }

    /** HushGram's changed settings, the known clashes named as its settings name them. */
    private static List<String[]> hushGram() {
        List<String[]> rows = new ArrayList<>();
        Map<String, ?> changed = Compatibility.hushGramChanged();
        Map<String, String[]> byTitle = new LinkedHashMap<>();
        for (String key : sorted(changed.keySet())) {
            String worded = word(key, changed.get(key));
            if (worded == null) continue;
            String named = Compatibility.clashTitle(key);
            String title = named != null ? named : title(key, "hushgram_");
            byTitle.put(title, new String[]{title, worded, Compatibility.clashOn(key) ? "clash" : ""});
        }
        rows.addAll(byTitle.values());
        // Clashes first: they're what the person is asked about.
        Collections.sort(rows, (a, b) -> Boolean.compare("clash".equals(b[2]), "clash".equals(a[2])));
        return rows;
    }

    private static List<String> sorted(Set<String> keys) {
        List<String> list = new ArrayList<>();
        for (String k : keys) if (k != null) list.add(k);
        Collections.sort(list);
        return list;
    }

    /** A stored value in words, or null if it isn't a plain setting (or might be something typed). */
    static String word(String key, Object value) {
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
    private static String title(String key, String prefix) {
        String k = key.startsWith(prefix) ? key.substring(prefix.length()) : key;
        String t = readable(k);
        return t.isEmpty() ? key : t;
    }

    /** "ON_REELS" or "on_reels" to "On reels", keeping words like AMOLED and DMs. */
    private static String readable(String s) {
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
