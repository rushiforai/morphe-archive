package e.e.a;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.content.res.XmlResourceParser;
import android.graphics.Typeface;
import android.os.Build;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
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
                        if (value.hasValue(0)) result.put(key, value.getString(0));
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
        applyLegacySummary(preference, summary);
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

    static void removeEmptyLanguageCategory(PreferenceGroup screen) {
        Preference category = screen.findPreference("nicoid_group_205_3");
        if (category instanceof PreferenceGroup && ((PreferenceGroup) category).getPreferenceCount() == 0) {
            screen.removePreference(category);
        }
    }

    public static void prepare(Preference preference, Map<String, ?> values,
                               String description, String label) {
        String key = preference.getKey();
        if (key == null) return;
        Object actual = values.get(key);
        Object initial = DEFAULTS.get(preference);
        Choice choice = CHOICES.get(preference);
        Slider slider = SLIDERS.get(preference);
        if (slider != null) {
            int current = CommentOptions.value(preference.getContext(), key,
                    slider.initial, slider.minimum, slider.maximum);
            if ("nicoid_scrolling_comment_max_chars".equals(key)) {
                String summary = NgCommentSettings.lengthSummary(preference.getContext(), current);
                applyLegacySummary(preference, summary);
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
            if ("app_lang".equals(key)) {
                Context context = list.getContext();
                String title = PanelUi.tr(context, "言語", "Language", "語言");
                if (!title.contentEquals(list.getTitle())) list.setTitle(title);
                list.setDialogTitle(title);
                description = PanelUi.tr(context, "アプリの表示言語を変更します",
                        "Change the app's display language", "變更應用程式的顯示語言");
            }
            if (description == null) {
                CharSequence summary = list.getSummary();
                description = summary == null ? "" : summary.toString();
                CharSequence bound = list.getEntry();
                if (bound != null) description = withoutValue(description, bound.toString());
                if (label != null) description = withoutValue(description, label);
            }
        } else if ("login".equals(key)) {
            CharSequence summary = preference.getSummary();
            if (summary != null && ("ログイン情報を保存済み".contentEquals(summary)
                    || "Sign-in details saved".contentEquals(summary)
                    || "已儲存登入資料".contentEquals(summary))) {
                update(preference, summary.toString(), "", "", false);
            } else {
                ROWS.remove(preference);
            }
            return;
        } else if ("hold_playback_speed".equals(key)) {
            return;
        } else if ("app_theme".equals(key)) {
            String theme = ThemeRules.mode(actual instanceof String ? (String) actual : null,
                    Boolean.TRUE.equals(values.get("material_you_mode")));
            label = ThemeChoice.displayName(preference.getContext(), theme);
            description = "";
        } else if ("popup_info_position".equals(key)) {
            Context context = preference.getContext();
            label = Revision196.infoLeft(context)
                    ? PanelUi.tr(context, "左側", "Left", "左側")
                    : PanelUi.tr(context, "右側", "Right", "右側");
            description = PanelUi.tr(context, "動画情報ボタンを表示する側を選択します",
                    "Choose which side shows the video information button", "選擇顯示影片資訊按鈕的一側");
        } else if ("cache_dir".equals(key) || "mp4_tree_uri".equals(key)) {
            CharSequence summary = preference.getSummary();
            if (summary != null) storageSummary(preference, summary.toString());
            return;
        } else if ("nicoid_app_tab_layout".equals(key)) {
            CharSequence summary = preference.getSummary();
            if (summary != null) update(preference, summary.toString(), "", "", false);
            return;
        } else if ("nicoid_exit_mode".equals(key)
                || "nicoid_ambient_settings".equals(key)
                || "custom_palette".equals(key)
                || "player_controls_visibility_mode".equals(key)
                || "nicoid_filter_list".equals(key)
                || "double_tap_seek_seconds".equals(key)) {
            CharSequence summary = preference.getSummary();
            if (summary != null) applyLegacySummary(preference, summary.toString());
            return;
        }
        if (label == null || label.isEmpty()) {
            ROWS.remove(preference);
            CharSequence old = preference.getSummary();
            if (description != null && !description.isEmpty() && !description.contentEquals(old == null ? "" : old))
                preference.setSummary(description);
            return;
        }
        if (description == null) description = "";
        update(preference, label, description, "", false);
    }

    private static void applyLegacySummary(Preference preference, String summary) {
        int boundary = summary.indexOf('：');
        if (boundary < 0) boundary = summary.indexOf(": ");
        String label = boundary < 0 ? summary : summary.substring(0, boundary);
        String description = boundary < 0 ? "" : summary.substring(boundary + 1).trim();
        update(preference, label, description, "", false);
    }

    private static void storageSummary(Preference preference, String summary) {
        int end = summary.indexOf('\n');
        if (end < 0) end = summary.length();
        String first = summary.substring(0, end);
        int boundary = first.indexOf(": ");
        if (boundary < 0) boundary = first.indexOf('：');
        int start = boundary < 0 ? 0 : boundary + 1;
        while (start < end && Character.isWhitespace(first.charAt(start))) start++;
        String prefix = first.substring(0, start);
        if (prefix.isEmpty() && "mp4_tree_uri".equals(preference.getKey())) {
            prefix = PanelUi.tr(preference.getContext(), "保存先: ", "Save location: ", "儲存位置: ");
        }
        String suffix = summary.substring(end);
        update(preference, first.substring(start), suffix, prefix, true);
    }

    private static void update(Preference preference, String label, String description,
                               String prefix, boolean storage) {
        Row previous = ROWS.get(preference);
        if (previous == null || previous.storage != storage || !prefix.equals(previous.prefix)
                || !label.equals(previous.label) || !description.equals(previous.description)) {
            ROWS.put(preference, new Row(label, description, prefix, storage));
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
            Row row = ROWS.get(item);
            if (row == null) continue;
            View view = container.findViewById(android.R.id.summary);
            if (view instanceof TextView) row.bind((TextView) view);
        }
    }

    private static final class Row {
        final String label;
        final String description;
        final String prefix;
        final boolean storage;
        private SpannableString summary;
        private int valueColor, descriptionColor;

        Row(String label, String description, String prefix, boolean storage) {
            this.label = label;
            this.description = description;
            this.prefix = prefix;
            this.storage = storage;
        }

        void bind(TextView view) {
            int secondary = view.getCurrentTextColor();
            int value = color(view.getContext(), ACCENT, view, secondary);
            if (summary == null || value != valueColor || secondary != descriptionColor) {
                valueColor = value;
                descriptionColor = secondary;
                summary = new SpannableString(storage ? prefix + label + description
                        : description.isEmpty() ? label : label + " │ " + description);
                span(summary, new TextStyle(value, 500), prefix.length(), prefix.length() + label.length());
                if (!storage && !description.isEmpty()) {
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
        static Typeface weight(Typeface font, int weight) {
            return Typeface.create(font, weight, false);
        }
    }
}
