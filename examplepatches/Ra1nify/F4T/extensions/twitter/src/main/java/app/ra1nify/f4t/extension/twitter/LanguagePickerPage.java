package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

/**
 * Translate target language picker containing System default plus Harpy's 104
 * kTranslateLanguages entries.
 */
final class LanguagePickerPage implements HarpyPage {

    interface Host {
        void onLanguageSelected(String code);

        void onLanguagePickerBack();
    }

    static final String CODE_SYSTEM = "system";

    private static final String[] CODES = {
            "af", "sq", "am", "ar", "hy", "az", "eu", "be", "bn", "bs",
            "bg", "ca", "ceb", "ny", "zh-cn", "zh-tw", "co", "hr", "cs", "da",
            "nl", "en", "eo", "et", "tl", "fi", "fr", "fy", "gl", "ka",
            "de", "el", "gu", "ht", "ha", "haw", "iw", "hi", "hmn", "hu",
            "is", "ig", "id", "ga", "it", "ja", "jw", "kn", "kk", "km",
            "ko", "ku", "ky", "lo", "la", "lv", "lt", "lb", "mk", "mg",
            "ms", "ml", "mt", "mi", "mr", "mn", "my", "ne", "no", "ps",
            "fa", "pl", "pt", "pa", "ro", "ru", "sm", "gd", "sr", "st",
            "sn", "sd", "si", "sk", "sl", "so", "es", "su", "sw", "sv",
            "tg", "ta", "te", "th", "tr", "uk", "ur", "uz", "vi", "cy",
            "xh", "yi", "yo", "zu"
    };

    private static final String[] NAMES = {
            "Afrikaans", "Albanian", "Amharic", "Arabic", "Armenian",
            "Azerbaijani", "Basque", "Belarusian", "Bengali", "Bosnian",
            "Bulgarian", "Catalan", "Cebuano", "Chichewa", "Chinese Simplified",
            "Chinese Traditional", "Corsican", "Croatian", "Czech", "Danish",
            "Dutch", "English", "Esperanto", "Estonian", "Filipino",
            "Finnish", "French", "Frisian", "Galician", "Georgian",
            "German", "Greek", "Gujarati", "Haitian Creole", "Hausa",
            "Hawaiian", "Hebrew", "Hindi", "Hmong", "Hungarian",
            "Icelandic", "Igbo", "Indonesian", "Irish", "Italian",
            "Japanese", "Javanese", "Kannada", "Kazakh", "Khmer",
            "Korean", "Kurdish (Kurmanji)", "Kyrgyz", "Lao", "Latin",
            "Latvian", "Lithuanian", "Luxembourgish", "Macedonian", "Malagasy",
            "Malay", "Malayalam", "Maltese", "Maori", "Marathi",
            "Mongolian", "Myanmar (Burmese)", "Nepali", "Norwegian", "Pashto",
            "Persian", "Polish", "Portuguese", "Punjabi", "Romanian",
            "Russian", "Samoan", "Scots Gaelic", "Serbian", "Sesotho",
            "Shona", "Sindhi", "Sinhala", "Slovak", "Slovenian",
            "Somali", "Spanish", "Sundanese", "Swahili", "Swedish",
            "Tajik", "Tamil", "Telugu", "Thai", "Turkish",
            "Ukrainian", "Urdu", "Uzbek", "Vietnamese", "Welsh",
            "Xhosa", "Yiddish", "Yoruba", "Zulu"
    };

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;
    private String selectedCode;
    private String query = "";

    private LinearLayout rootView;
    private LinearLayout listBox;

    LanguagePickerPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                       String currentCode) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.selectedCode = (currentCode == null || currentCode.isEmpty())
                ? CODE_SYSTEM : currentCode;
    }

    static String displayName(String code) {
        if (code == null || code.isEmpty() || CODE_SYSTEM.equals(code)) {
            return systemLabel();
        }
        for (int i = 0; i < CODES.length; i++) {
            if (CODES[i].equals(code)) return NAMES[i];
        }
        return systemLabel();
    }

    private static String systemLabel() {
        Locale locale;
        try {
            locale = Locale.forLanguageTag(HarpyI18n.getResolvedLang());
        } catch (Throwable ignored) {
            locale = Locale.getDefault();
        }
        if (locale == null) locale = Locale.ENGLISH;
        String lang = locale.getLanguage() != null ? locale.getLanguage() : "en";
        String resolved = null;
        if ("zh".equals(lang)) {
            String script = locale.getScript();
            String country = locale.getCountry();
            boolean traditional = "Hant".equalsIgnoreCase(script)
                    || (script == null || script.isEmpty())
                    && ("TW".equals(country) || "HK".equals(country)
                    || "MO".equals(country));
            resolved = traditional ? "Chinese Traditional" : "Chinese Simplified";
        } else {
            for (int i = 0; i < CODES.length; i++) {
                if (CODES[i].equals(lang)) {
                    resolved = NAMES[i];
                    break;
                }
            }
        }
        if (resolved == null) {
            resolved = !locale.getDisplayLanguage().isEmpty()
                    ? locale.getDisplayLanguage() : "English";
        }
        return HarpyI18n.t("settings.lang_system", "system default") + " (" + resolved + ")";
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildContent();
        return rootView;
    }

    private void buildContent() {
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(topSpacer);

        LinearLayout headerWrap = new LinearLayout(activity);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        headerWrap.setPadding(dp(16), 0, dp(16), dp(8));
        headerWrap.addView(buildHeader(), topMarginParams(4));
        headerWrap.addView(buildSearchField(), topMarginParams(10));
        rootView.addView(headerWrap, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(activity);
        listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        listBox.setPadding(dp(16), dp(4), dp(16), dp(24));
        scroll.addView(listBox, new ScrollView.LayoutParams(-1, -2));
        rootView.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        renderList();
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);
        header.setMinimumHeight(dp(56));

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setScaleType(ImageView.ScaleType.CENTER);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onLanguagePickerBack();
            }
        });
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        header.addView(back, new FrameLayout.LayoutParams(
                dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("lang.translate_title",
                "change the language used to translate tweets"));
        title.setTextSize(18);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dp(48), dp(6), dp(48), dp(6));
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(title, new FrameLayout.LayoutParams(
                -1, -2, Gravity.CENTER));
        return header;
    }

    private View buildSearchField() {
        final LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setBackground(outlinedBox(false));

        final EditText field = new EditText(activity);
        field.setHint(HarpyI18n.t("lang.filter_hint", "filter languages"));
        field.setHintTextColor(theme.subtext);
        field.setTextColor(theme.text);
        field.setTextSize(15);
        field.setTypeface(Fonts.openSans(activity, false));
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT);
        field.setBackground(null);
        field.setPadding(dp(14), dp(11), dp(4), dp(11));
        if (!query.isEmpty()) {
            field.setText(query);
            field.setSelection(query.length());
        }
        field.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                box.setBackground(outlinedBox(hasFocus));
            }
        });
        box.addView(field, new LinearLayout.LayoutParams(0, -2, 1f));

        final ImageView clear = HarpyIcons.create(
                activity, HarpyIcons.Icon.CLOSE, dp(18), theme.subtext);
        clear.setScaleType(ImageView.ScaleType.CENTER);
        clear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                field.setText("");
            }
        });
        box.addView(clear, new LinearLayout.LayoutParams(dp(36), dp(36)));

        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s != null ? s.toString().trim().toLowerCase(Locale.ROOT) : "";
                clear.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                renderList();
            }
        });
        return box;
    }

    private GradientDrawable outlinedBox(boolean focused) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(focused ? 2 : 1)),
                focused ? theme.primary : theme.divider);
        return bg;
    }

    private void renderList() {
        if (listBox == null) return;
        listBox.removeAllViews();
        String sysLabel = systemLabel();
        int added = 0;
        if (query.isEmpty() || sysLabel.toLowerCase(Locale.ROOT).contains(query)) {
            listBox.addView(buildRow(CODE_SYSTEM, sysLabel));
            added++;
        }
        for (int i = 0; i < CODES.length; i++) {
            String name = NAMES[i];
            if (!query.isEmpty()
                    && !name.toLowerCase(Locale.ROOT).contains(query)
                    && !CODES[i].toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            listBox.addView(buildRow(CODES[i], name));
            added++;
        }
        if (added == 0) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("lang.no_languages_found", "no languages found"));
            empty.setTextSize(15);
            empty.setTypeface(Fonts.comfortaaLight(activity));
            empty.setTextColor(theme.subtext);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(24), 0, dp(24));
            listBox.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private View buildRow(final String code, String labelText) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(48));
        row.setPadding(dp(8), dp(8), dp(8), dp(8));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    v.performHapticFeedback(
                            android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                } catch (Throwable ignored) {
                }
                if (code.equals(selectedCode)) {
                    host.onLanguagePickerBack();
                    return;
                }
                selectedCode = code;
                host.onLanguageSelected(code);
            }
        });
        HarpyA11y.tab(row, labelText, code.equals(selectedCode));

        View radio = buildRadio(code.equals(selectedCode));
        HarpyA11y.decorative(radio);
        row.addView(radio);

        TextView label = new TextView(activity);
        label.setText(labelText);
        label.setTextSize(15);
        label.setTypeface(Fonts.comfortaaLight(activity));
        label.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(12);
        row.addView(label, lp);
        return row;
    }

    private View buildRadio(boolean selected) {
        FrameLayout radio = new FrameLayout(activity);
        GradientDrawable outer = new GradientDrawable();
        outer.setShape(GradientDrawable.OVAL);
        outer.setColor(Color.TRANSPARENT);
        outer.setStroke(Math.max(1, dp(2)), selected ? theme.primary : theme.subtext);
        radio.setBackground(outer);
        radio.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        if (selected) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.primary);
            dot.setBackground(dotBg);
            radio.addView(dot, new FrameLayout.LayoutParams(
                    dp(10), dp(10), Gravity.CENTER));
        }
        return radio;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (rootView == null) return;
        rootView.removeAllViews();
        buildContent();
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
