/*
 * The widget set, per-widget options and row/countdown rules follow Calendula by Jean-Luc Makiola
 * (https://codeberg.org/jlmakiola/calendula, GPL-3.0-or-later), reimplemented in Java for TDTU.
 */
package me.toidicakhia.extension.tdtu.widget;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Locale;

import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets.Kind;

/** Settings of one placed widget, stored as a JSON string per widget id. */
public final class TdtuWidgetOptions {

    /**
     * Holds {@code w_<kind>_<id>} (these options) and, for Month widgets, {@code m_<id>} (month
     * shown, {@code year*12+month0}). Restoring a backup renumbers each kind on its own, so the
     * keys of different kinds must never meet.
     */
    public static final String PREFS_NAME = "tdtu_widget_prefs";

    // Allowed values; the first one is the default.
    public static final String[] BACKGROUNDS = {"tinted", "solid", "transparent"};
    public static final String[] THEMES = {"app", "light", "dark"};
    public static final String[] CONTENTS = {"both", "classes", "exams"};
    public static final String[] TEXT_SIZES = {"s", "m", "l", "xl"};
    public static final String[] PASTS = {"dim", "show", "hide"};
    public static final String[] STYLES = {"cards", "classic"};
    public static final String[] DAY_LABELS = {"side", "inline"};
    public static final String[] DENSITIES = {"comfortable", "compact"};
    public static final String[] RANGES = {"month", "day", "week", "two_weeks", "this_week", "this_month"};
    public static final String[] HEADERS = {"top", "bottom", "hidden"};

    public String background = BACKGROUNDS[0];
    /** Percent, 20 to 100 in tens. */
    public int opacity = 100;
    public String theme = THEMES[0];
    public String content = CONTENTS[0];
    public boolean hideAbsent = TdtuRuntimeConfig.m3eScheduleHideAbsent;
    public boolean showMonth = true;
    public String textSize = TEXT_SIZES[0];
    public String past = PASTS[0];
    public String style = STYLES[0];
    public String dayLabels = DAY_LABELS[0];
    public String density = DENSITIES[0];
    public String range = RANGES[0];
    public boolean showToday = true;
    public boolean emptyDays = false;
    public String header = HEADERS[0];
    public boolean invertText = false;
    /** Course code to count down to; empty = whatever comes next. */
    public String target = "";

    static String key(Kind kind, int id) {
        return "w_" + kind.name().toLowerCase(Locale.ROOT) + "_" + id;
    }

    public static TdtuWidgetOptions load(Context ctx, Kind kind, int id) {
        String raw = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(key(kind, id), null);
        TdtuWidgetOptions o = fromJson(raw);
        if (raw == null && kind == Kind.TODAY) {
            o.past = "hide"; // It has room for one or two rows: start with what comes next.
        }
        return o;
    }

    public void save(Context ctx, Kind kind, int id) {
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit().putString(key(kind, id), toJson()).apply();
    }

    /** Never fails: every unknown, missing or malformed value keeps its default. */
    public static TdtuWidgetOptions fromJson(String raw) {
        TdtuWidgetOptions o = new TdtuWidgetOptions();
        if (raw == null) {
            return o;
        }
        JSONObject json;
        try {
            json = new JSONObject(raw);
        } catch (JSONException e) {
            return o;
        }
        o.background = choice(json, "background", BACKGROUNDS);
        Object opacity = json.opt("opacity");
        if (opacity instanceof Integer) {
            int percent = (Integer) opacity;
            if (percent >= 20 && percent <= 100 && percent % 10 == 0) {
                o.opacity = percent;
            }
        }
        o.theme = choice(json, "theme", THEMES);
        o.content = choice(json, "content", CONTENTS);
        o.hideAbsent = flag(json, "hideAbsent", o.hideAbsent);
        o.showMonth = flag(json, "showMonth", o.showMonth);
        o.textSize = choice(json, "textSize", TEXT_SIZES);
        o.past = choice(json, "past", PASTS);
        o.style = choice(json, "style", STYLES);
        o.dayLabels = choice(json, "dayLabels", DAY_LABELS);
        o.density = choice(json, "density", DENSITIES);
        o.range = choice(json, "range", RANGES);
        o.showToday = flag(json, "showToday", o.showToday);
        o.emptyDays = flag(json, "emptyDays", o.emptyDays);
        o.header = choice(json, "header", HEADERS);
        o.invertText = flag(json, "invertText", o.invertText);
        Object target = json.opt("target");
        if (target instanceof String) {
            o.target = ((String) target).trim();
        }
        return o;
    }

    public String toJson() {
        try {
            return new JSONObject()
                    .put("background", background)
                    .put("opacity", opacity)
                    .put("theme", theme)
                    .put("content", content)
                    .put("hideAbsent", hideAbsent)
                    .put("showMonth", showMonth)
                    .put("textSize", textSize)
                    .put("past", past)
                    .put("style", style)
                    .put("dayLabels", dayLabels)
                    .put("density", density)
                    .put("range", range)
                    .put("showToday", showToday)
                    .put("emptyDays", emptyDays)
                    .put("header", header)
                    .put("invertText", invertText)
                    .put("target", target)
                    .toString();
        } catch (JSONException e) {
            // put() only throws for null keys and non-finite numbers.
            throw new IllegalStateException(e);
        }
    }

    private static String choice(JSONObject json, String key, String[] allowed) {
        Object value = json.opt(key);
        for (String candidate : allowed) {
            if (candidate.equals(value)) {
                return candidate;
            }
        }
        return allowed[0];
    }

    private static boolean flag(JSONObject json, String key, boolean fallback) {
        Object value = json.opt(key);
        return value instanceof Boolean ? (Boolean) value : fallback;
    }
}
