package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

/**
 * Font family picker for Settings -> Display (body font / display font).
 * Structure follows vol 26 section 3: info row, search filter, then the
 * built-in families, each rendered in its own typeface. Offline build only
 * ships the bundled families; no Google Fonts download happens here.
 */
final class FontSelectionPage implements HarpyPage {

    interface Host {
        void onFontSelected(String mode, String family);

        void onFontSelectionBack();
    }

    static final String MODE_BODY = "body";
    static final String MODE_DISPLAY = "display";

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private final String mode;
    private HarpyTheme theme;
    private String selectedFamily;
    private String query = "";

    private ScrollView rootView;
    private LinearLayout content;
    private LinearLayout listBox;

    FontSelectionPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                      String mode, String currentFamily) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.mode = MODE_DISPLAY.equals(mode) ? MODE_DISPLAY : MODE_BODY;
        this.selectedFamily = currentFamily != null ? currentFamily
                : (MODE_DISPLAY.equals(this.mode)
                        ? Fonts.FAMILY_COMFORTAA : Fonts.FAMILY_OPEN_SANS);
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView = scroll;
        buildContent();
        return rootView;
    }

    private void buildContent() {
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        String title = MODE_DISPLAY.equals(mode)
                ? HarpyI18n.t("fonts.title_display", "select a display font")
                : HarpyI18n.t("fonts.title_body", "select a body font");
        content.addView(buildHeader(title), topMarginParams(16));

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.HORIZONTAL);
        info.setGravity(Gravity.TOP);
        info.setPadding(dp(4), dp(8), dp(4), dp(2));
        ImageView infoIcon = HarpyIcons.create(activity,
                HarpyIcons.Icon.INFO, dp(20), theme.accent);
        infoIcon.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        info.addView(infoIcon);
        TextView infoText = new TextView(activity);
        infoText.setText(HarpyI18n.t("fonts.preview_hint", "preview fonts on fonts.google.com"));
        infoText.setTextSize(14);
        infoText.setTypeface(Fonts.openSans(activity, false));
        infoText.setTextColor(theme.subtext);
        LinearLayout.LayoutParams infoParams =
                new LinearLayout.LayoutParams(0, -2, 1f);
        infoParams.leftMargin = dp(12);
        info.addView(infoText, infoParams);
        content.addView(info, topMarginParams(12));

        content.addView(buildBuiltInRow(), topMarginParams(12));

        content.addView(buildSearchField(), topMarginParams(12));

        listBox = new LinearLayout(activity);
        listBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(listBox, topMarginParams(12));
        renderList();
    }

    private View buildBuiltInRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        String[] families = {Fonts.FAMILY_OPEN_SANS, Fonts.FAMILY_COMFORTAA};
        for (int i = 0; i < families.length; i++) {
            final String family = families[i];
            boolean selected = family.equals(selectedFamily);
            TextView card = new TextView(activity);
            card.setText(family);
            card.setTextSize(16 + theme.fontDelta);
            card.setTypeface(Fonts.forFamily(activity, family, false, false));
            card.setGravity(Gravity.CENTER);
            card.setTextColor(selected ? theme.primary : theme.text);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.TRANSPARENT);
            bg.setCornerRadius(dp(12));
            bg.setStroke(Math.max(1, dp(selected ? 2 : 1)),
                    selected ? theme.primary : theme.divider);
            card.setBackground(bg);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedFamily = family;
                    host.onFontSelected(mode, family);
                }
            });
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(0, dp(48), 1f);
            if (i > 0) lp.leftMargin = dp(12);
            row.addView(card, lp);
        }
        return row;
    }

    private View buildSearchField() {
        EditText field = new EditText(activity);
        field.setHint(HarpyI18n.t("fonts.search_hint", "search"));
        field.setHintTextColor(theme.subtext);
        field.setTextColor(theme.text);
        field.setTextSize(15);
        field.setTypeface(Fonts.openSans(activity, false));
        field.setSingleLine(true);
        field.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        HarpyInputs.styleField(activity, field, theme, 12, true);
        if (!query.isEmpty()) {
            field.setText(query);
            field.setSelection(query.length());
        }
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
                renderList();
            }
        });
        return field;
    }

    private void renderList() {
        if (listBox == null) return;
        listBox.removeAllViews();
        int added = 0;
        for (String family : Fonts.FAMILIES) {
            if (!query.isEmpty()
                    && !family.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            listBox.addView(buildFontRow(family),
                    new LinearLayout.LayoutParams(-1, -2));
            added++;
        }
        if (added == 0) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("fonts.no_fonts_found", "no fonts found"));
            empty.setTextSize(15);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(24), 0, dp(24));
            listBox.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private View buildHeader(String titleText) {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.accent);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onFontSelectionBack();
            }
        });
        header.addView(back);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        View headerSpacer = new View(activity);
        header.addView(headerSpacer, new LinearLayout.LayoutParams(dp(40), 1));
        return header;
    }

    private View buildFontRow(final String family) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(14), dp(4), dp(14));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedFamily = family;
                host.onFontSelected(mode, family);
            }
        });

        TextView name = new TextView(activity);
        name.setText(family);
        name.setTextSize(16 + theme.fontDelta);
        name.setTypeface(Fonts.forFamily(activity, family, false, false));
        name.setTextColor(family.equals(selectedFamily) ? theme.primary : theme.text);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

        if (family.equals(selectedFamily)) {
            ImageView check = HarpyIcons.create(activity,
                    HarpyIcons.Icon.CHECK, dp(20), theme.primary);
            check.setPadding(dp(4), dp(4), dp(4), dp(4));
            LinearLayout.LayoutParams checkParams =
                    new LinearLayout.LayoutParams(dp(28), dp(28));
            checkParams.leftMargin = dp(8);
            row.addView(check, checkParams);
        }
        return row;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (content == null) return;
        content.removeAllViews();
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
