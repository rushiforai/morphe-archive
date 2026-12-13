package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.graphics.Typeface;
import android.os.Build;
import android.preference.ListPreference;
import android.preference.CheckBoxPreference;
import android.widget.CompoundButton;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.util.AttributeSet;
import android.util.Xml;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import org.xmlpull.v1.XmlPullParserException;

/** Formats the summary of a value-bearing preference at the native row boundary. */
public final class SettingsValueStyle246 {
    private static final Map<Preference, Object> DEFAULTS = new WeakHashMap<>();
    private static final Map<Preference, Slider> SLIDERS = new WeakHashMap<>();
    private static final Map<Preference, Choice> CHOICES = new WeakHashMap<>();
    private static final Map<Preference, Row> ROWS = new WeakHashMap<>();
    private static final Map<Context, Map<String, String>> XML_DEFAULTS = new WeakHashMap<>();
    private static final Map<Preference, Boolean> CHECKS = new WeakHashMap<>();
    private static final int[] DEFAULT_ATTR = {android.R.attr.defaultValue};
    private static final int ACCENT = 0x7f03005e;

    private SettingsValueStyle246() {}

    public static void setDefault(Preference preference, Object value) {
        preference.setDefaultValue(value);
        DEFAULTS.put(preference, value);
    }

    private static Map<String, String> xmlDefaults(Context context) {
        Map<String, String> result = XML_DEFAULTS.get(context);
        if (result != null) return result;
        result = new HashMap<>();
        int resource = context.getResources().getIdentifier("pref", "xml", context.getPackageName());
        if (resource != 0) {
            XmlResourceParser parser = context.getResources().getXml(resource);
            try {
                while (parser.next() != XmlResourceParser.END_DOCUMENT) {
                    if (parser.getEventType() != XmlResourceParser.START_TAG) continue;
                    AttributeSet attrs = Xml.asAttributeSet(parser);
                    String key = attrs.getAttributeValue("http://schemas.android.com/apk/res/android", "key");
                    if (key == null) continue;
                    TypedArray value = context.obtainStyledAttributes(attrs, DEFAULT_ATTR);
                    try {
                        if ("CheckBoxPreference".equals(parser.getName()))
                            result.put(key, Boolean.toString(value.getBoolean(0, false)));
                        else if (value.hasValue(0)) result.put(key, value.getString(0));
                    } finally {
                        value.recycle();
                    }
                }
            } catch (IOException | XmlPullParserException invalid) {
                throw new IllegalStateException("Cannot read bundled preference defaults", invalid);
            } finally {
                parser.close();
            }
        }
        XML_DEFAULTS.put(context, result);
        return result;
    }

    private static String fullscreenFlag(String key) {
        if ("videolist_tap".equals(key)) return "nicoid_fullscreen_tap262";
        if ("intent_type".equals(key)) return "nicoid_fullscreen_link262";
        return null;
    }

    static boolean changed(Object current, Object initial) {
        return current != null && initial != null && !current.equals(initial);
    }

    public static void slider(Preference preference, int minimum, int maximum,
                              int initial, String suffix) {
        SLIDERS.put(preference, new Slider(minimum, maximum, initial, suffix));
    }

    private static final class Slider {
        final int minimum, maximum, initial;
        final String suffix;

        Slider(int minimum, int maximum, int initial, String suffix) {
            this.minimum = minimum;
            this.maximum = maximum;
            this.initial = initial;
            this.suffix = suffix;
        }
    }

    public static void hold(Preference preference, float actual, String summary) {
        int boundary = summary.indexOf('：');
        if (boundary < 0) boundary = summary.indexOf(": ");
        String label = boundary < 0 ? summary : summary.substring(0, boundary);
        String description = boundary < 0 ? "" : summary.substring(boundary + 1).trim();
        update(preference, label, description, changed(actual, 2.0f));
    }

    public static void choice(Preference preference, String key, String description,
                              String[] entries, int[] values, int initial) {
        CHOICES.put(preference, new Choice(key, description, entries, values, initial));
    }

    private static final class Choice {
        final String key, description;
        final String[] entries;
        final int[] values;
        final int initial;

        Choice(String key, String description, String[] entries, int[] values, int initial) {
            this.key = key;
            this.description = description;
            this.entries = entries;
            this.values = values;
            this.initial = initial;
        }

        String label(int current) {
            if (values == null) return entries[current != 0 ? 1 : 0];
            for (int i = 0; i < values.length; i++) if (current == values[i]) return entries[i];
            return entries[0];
        }
    }

    private static String withoutValue(String summary, String label) {
        if (summary.equals(label)) return "";
        if (summary.startsWith(label + "：") || summary.startsWith(label + ":")) {
            return summary.substring(label.length() + 1).trim();
        }
        return summary;
    }

    public static void prepare(Preference preference, Map<String, ?> values,
                               String description, String label) {
        String key = preference.getKey();
        if (key == null) return;
        Object actual = values.get(key);
        Object initial = DEFAULTS.get(preference);
        if (preference instanceof CheckBoxPreference) {
            if (!(initial instanceof Boolean)) {
                String stock = xmlDefaults(preference.getContext()).get(key);
                if ("true".equals(stock) || "false".equals(stock)) initial = Boolean.valueOf(stock);
            }
            CHECKS.put(preference, changed(((CheckBoxPreference) preference).isChecked(),
                    initial instanceof Boolean ? initial : null));
        }
        Choice choice = CHOICES.get(preference);
        Slider slider = SLIDERS.get(preference);
        if (slider != null) {
            int current = CommentOptions.value(preference.getContext(), key,
                    slider.initial, slider.minimum, slider.maximum);
            initial = slider.initial;
            actual = current;
            if ("nicoid_scrolling_comment_max_chars".equals(key)) {
                String summary = NgCommentSettings.lengthSummary(preference.getContext(), current);
                applyLegacySummary(preference, summary, changed(actual, initial));
                return;
            }
            label = CommentOptions.label(current, slider.suffix);
            CharSequence summary = preference.getSummary();
            CharSequence previous = summary == null ? "" : summary;
            String text = previous.toString();
            int divider = text.indexOf('：');
            if (divider < 0) divider = text.indexOf(": ");
            description = divider < 0 ? "" : text.substring(divider + 1).trim();
        } else if (choice != null) {
            Object saved = values.get(choice.key);
            int current = saved instanceof Integer ? (Integer) saved
                    : saved instanceof Boolean ? (Boolean) saved ? 1 : 0 : choice.initial;
            initial = choice.initial;
            actual = current;
            label = choice.label(current);
            description = choice.description;
        } else if (preference instanceof ListPreference) {
            ListPreference list = (ListPreference) preference;
            if (initial == null) initial = xmlDefaults(list.getContext()).get(key);
            if (actual == null && !list.isPersistent()) actual = list.getValue();
            if (actual == null) actual = initial == null ? list.getValue() : initial;
            String flag = fullscreenFlag(key);
            if (flag != null && Boolean.TRUE.equals(values.get(flag))) actual = "nicoid_fullscreen262";
            CharSequence[] entries = list.getEntries();
            int index = actual instanceof String ? list.findIndexOfValue((String) actual) : -1;
            if (entries != null && index >= 0 && index < entries.length && entries[index] != null) {
                label = entries[index].toString();
            }
            if (description == null) {
                CharSequence summary = list.getSummary();
                description = summary == null ? "" : summary.toString();
                CharSequence bound = list.getEntry();
                if (bound != null) description = withoutValue(description, bound.toString());
                if (label != null) description = withoutValue(description, label);
            }
        } else if ("default_playback_speed".equals(key)) {
            initial = 20;
            try {
                float speed = Float.parseFloat(String.valueOf(actual));
                actual = Float.isNaN(speed) || Float.isInfinite(speed) ? initial
                        : Math.max(2, Math.min(60, Math.round(speed * 20)));
            } catch (NumberFormatException invalid) {
                actual = initial;
            }
        } else if ("hold_playback_speed".equals(key)) {
            return;
        } else if ("app_theme".equals(key)) {
            initial = "light";
            actual = ThemeRules.mode(actual instanceof String ? (String) actual : null,
                    Boolean.TRUE.equals(values.get("material_you_mode")));
            label = ThemeChoice.displayName(preference.getContext(), (String) actual);
            description = "";
        } else if ("nicoid_exit_mode".equals(key)
                || "nicoid_ambient_settings".equals(key)
                || "custom_palette".equals(key)
                || "nicoid_app_tab_layout".equals(key)
                || "player_controls_visibility_mode".equals(key)) {
            boolean modified;
            if ("nicoid_exit_mode".equals(key)) {
                modified = changed(actual, 2);
            } else if ("nicoid_ambient_settings".equals(key)) {
                modified = Boolean.FALSE.equals(values.get("nicoid_ambient_enabled"));
            } else if ("custom_palette".equals(key)) {
                modified = Boolean.TRUE.equals(values.get("custom_palette_enabled"));
            } else if ("nicoid_app_tab_layout".equals(key)) {
                Object layout = actual == null && Boolean.TRUE.equals(values.get("multiple_video_tabs_at_bottom"))
                        ? Integer.valueOf(2) : actual;
                modified = changed(layout, 0) || changed(values.get("multiple_video_tabs_height_dp"), 32);
            } else {
                if (actual == null && Boolean.TRUE.equals(values.get("player_controls_outside_video")))
                    actual = "normal";
                modified = changed(actual, "off");
            }
            CharSequence summary = preference.getSummary();
            if (summary != null) applyLegacySummary(preference, summary.toString(), modified);
            return;
        } else if ("local_watch_history_limit".equals(key)) {
            initial = 0;
        } else if ("show_watch_progress".equals(key)) {
            initial = true;
        }
        if (label == null || label.isEmpty()) {
            ROWS.remove(preference);
            CharSequence old = preference.getSummary();
            if (description != null && !description.isEmpty() && !description.contentEquals(old == null ? "" : old))
                preference.setSummary(description);
            return;
        }
        if (description == null) description = "";
        update(preference, label, description, changed(actual, initial));
    }

    private static void applyLegacySummary(Preference preference, String summary, boolean modified) {
        int boundary = summary.indexOf('：');
        if (boundary < 0) boundary = summary.indexOf(": ");
        String label = boundary < 0 ? summary : summary.substring(0, boundary);
        String description = boundary < 0 ? "" : summary.substring(boundary + 1).trim();
        update(preference, label, description, modified);
    }

    private static int midpoint(int title, int description) {
        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            result |= ((((title >>> shift) & 255) + ((description >>> shift) & 255)) / 2) << shift;
        }
        return result;
    }

    private static void update(Preference preference, String label, String description, boolean modified) {
        Row previous = ROWS.get(preference);
        if (previous == null || previous.modified != modified || !label.equals(previous.label)
                || !description.equals(previous.description)) {
            ROWS.put(preference, new Row(label, description, modified));
        }
    }

    public static void bind(PreferenceActivity activity) {
        ListView list = activity.getListView();
        if (list == null || list.getAdapter() == null) return;
        int first = list.getFirstVisiblePosition();
        for (int i = 0; i < list.getChildCount(); i++) {
            Object item = list.getItemAtPosition(first + i);
            if (!(item instanceof Preference)) continue;
            View container = list.getChildAt(i);
            Boolean modified = CHECKS.get(item);
            if (modified != null && Build.VERSION.SDK_INT >= 21) {
                View widget = container.findViewById(android.R.id.checkbox);
                if (widget instanceof CompoundButton)
                    Api28.tint((CompoundButton) widget, modified);
            }
            Row row = ROWS.get(item);
            if (row == null) continue;
            View view = container.findViewById(android.R.id.summary);
            View title = container.findViewById(android.R.id.title);
            if (view instanceof TextView) row.bind((TextView) view, title);
        }
    }

    private static final class Row {
        final String label;
        final String description;
        final boolean modified;
        private SpannableString summary;
        private int valueColor, descriptionColor;

        Row(String label, String description, boolean modified) {
            this.label = label;
            this.description = description;
            this.modified = modified;
        }

        void bind(TextView view, View title) {
            Context context = view.getContext();
            int secondary = view.getCurrentTextColor();
            int primary = title instanceof TextView ? ((TextView) title).getCurrentTextColor()
                    : color(context, android.R.attr.textColorPrimary, view, secondary);
            int neutral = midpoint(primary, secondary);
            int value = modified ? color(context, ACCENT, view, neutral) : neutral;
            if (summary == null || value != valueColor || secondary != descriptionColor) {
                valueColor = value;
                descriptionColor = secondary;
                summary = new SpannableString(description.isEmpty() ? label : label + " │ " + description);
                span(summary, new TextStyle(value, 500), 0, label.length());
                if (!description.isEmpty()) {
                    int start = label.length() + 1;
                    int alpha = (secondary >>> 24) * 3 / 5;
                    int divider = (secondary & 0xffffff) | (alpha << 24);
                    span(summary, new TextStyle(divider, 400), start, start + 1);
                    span(summary, new TextStyle(secondary, 400), start + 2, summary.length());
                }
            }
            if (!summary.equals(view.getText())) view.setText(summary);
            if (view.getVisibility() != View.VISIBLE) view.setVisibility(View.VISIBLE);
        }
    }

    private static void span(SpannableString text, TextStyle style, int from, int to) {
        text.setSpan(style, from, to, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private static int color(Context context, int attribute, View view, int fallback) {
        TypedArray array = context.obtainStyledAttributes(new int[]{attribute});
        try {
            ColorStateList colors = array.getColorStateList(0);
            return colors == null ? fallback : colors.getColorForState(view.getDrawableState(),
                    colors.getDefaultColor());
        } finally {
            array.recycle();
        }
    }

    private static final class TextStyle extends android.text.style.MetricAffectingSpan {
        private static final Typeface REGULAR = Typeface.create("sans-serif", Typeface.NORMAL);
        private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
        private final int color;
        private final Typeface font;
        TextStyle(int color, int weight) {
            this.color = color;
            this.font = Build.VERSION.SDK_INT >= 28 ? Api28.weight(REGULAR, weight)
                    : weight == 500 ? MEDIUM : REGULAR;
        }
        @Override public void updateMeasureState(TextPaint paint) { paint.setTypeface(font); }
        @Override public void updateDrawState(TextPaint paint) {
            updateMeasureState(paint);
            paint.setColor(color);
        }
    }

    private static final class Api28 {
        static void tint(CompoundButton button, boolean modified) {
            Context context = button.getContext();
            int neutral = color(context, android.R.attr.textColorSecondary, button,
                    button.getCurrentTextColor());
            int target = modified && button.isEnabled()
                    ? color(context, ACCENT, button, neutral) : neutral;
            ColorStateList tint = button.getButtonTintList();
            if (tint == null || tint.isStateful() || tint.getDefaultColor() != target)
                button.setButtonTintList(ColorStateList.valueOf(target));
        }

        static Typeface weight(Typeface font, int weight) {
            return Typeface.create(font, weight, false);
        }
    }
}
