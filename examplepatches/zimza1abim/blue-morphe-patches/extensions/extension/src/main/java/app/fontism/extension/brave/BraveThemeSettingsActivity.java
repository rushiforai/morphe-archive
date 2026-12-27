package app.fontism.extension.brave;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.fontism.extension.chromium.RestartActivity;

import java.util.Locale;

/** Settings > Appearance > Dark theme colors: switch, background and accent colours, restart. */
public final class BraveThemeSettingsActivity extends Activity {
    private static final int[] BACKGROUNDS = {0xff000000, 0xff0b0b0d, 0xff0a0f1e, 0xff121212, 0xff101a14};
    private static final String[] BACKGROUND_NAMES = {"Black", "Ink", "Navy", "Graphite", "Forest"};
    private static final int[] ACCENTS = {0xff8ab4f8, 0xffb9a6ff, 0xff7fd8a8, 0xffffb378, 0xffff9ecf};
    private static final String[] ACCENT_NAMES = {"Blue", "Violet", "Green", "Orange", "Pink"};

    private boolean dark;
    private int primaryText;
    private int secondaryText;
    private int background;
    private int surface;
    private int softSurface;
    private int accent;
    private int accentSurface;
    private int divider;

    private LinearLayout backgroundSwatches;
    private LinearLayout accentSwatches;
    private TextView backgroundValue;
    private TextView accentValue;
    private View colorSections;
    private View footer;
    private AlertDialog dialog;

    @Override
    protected void onCreate(Bundle state) {
        dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        setTheme(dark ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar);
        primaryText = dark ? 0xfff2f3f5 : 0xff17191e;
        secondaryText = dark ? 0xffafb4bf : 0xff626975;
        background = dark ? 0xff101114 : 0xfff2f3f7;
        surface = dark ? 0xff1e2026 : Color.WHITE;
        softSurface = dark ? 0xff2b2e36 : 0xfff0f2f6;
        accent = dark ? 0xff9ebcff : 0xff315cdb;
        accentSurface = dark ? 0xff263451 : 0xffeaf0ff;
        divider = dark ? 0xff3c404a : 0xffdfe3eb;
        super.onCreate(state);
        setTitle("Dark theme colors");
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        if (!dark) getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        setContentView(createContent());
        refresh();
    }

    private View createContent() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(background);
        page.setFitsSystemWindows(true);

        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(20), dp(10), dp(20), dp(8));
        Button back = button("‹");
        back.setTextSize(30);
        back.setMinHeight(0);
        back.setMinimumWidth(0);
        back.setPadding(0, 0, 0, 0);
        back.setContentDescription("Back");
        back.setOnClickListener(view -> finish());
        toolbar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView brand = text("Brave", 15, secondaryText);
        LinearLayout.LayoutParams brandParams = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        brandParams.setMarginStart(dp(14));
        toolbar.addView(brand, brandParams);
        page.addView(toolbar, matchWrap());

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        page.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(26), dp(20), dp(20));
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = text("Dark theme\ncolors", 36, primaryText);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        root.addView(title, matchWrap());
        TextView description = text(BravePureBlack.supported()
                ? "Dark theme colors."
                : "Needs Android 11 or later.", 15, secondaryText);
        LinearLayout.LayoutParams descriptionParams = matchWrap();
        descriptionParams.topMargin = dp(8);
        root.addView(description, descriptionParams);

        LinearLayout switchCard = rowCard();
        switchCard.addView(switchRow(), matchWrap());
        LinearLayout.LayoutParams switchParams = matchWrap();
        switchParams.topMargin = dp(24);
        root.addView(switchCard, switchParams);

        LinearLayout colors = new LinearLayout(this);
        colors.setOrientation(LinearLayout.VERTICAL);
        colorSections = colors;

        backgroundValue = addSection(colors, "Background");
        LinearLayout backgroundCard = mainCard();
        backgroundSwatches = swatchRow();
        backgroundCard.addView(scrollable(backgroundSwatches), matchWrap());
        colors.addView(backgroundCard, matchWrap());

        accentValue = addSection(colors, "Accent");
        LinearLayout accentCard = mainCard();
        accentSwatches = swatchRow();
        accentCard.addView(scrollable(accentSwatches), matchWrap());
        colors.addView(accentCard, matchWrap());
        root.addView(colors, matchWrap());

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.VERTICAL);
        bottom.setPadding(dp(20), dp(10), dp(20), dp(28));
        Button restart = primaryButton("Apply and restart");
        restart.setOnClickListener(view -> {
            restart.setEnabled(false);
            Toast.makeText(this, "Restarting Brave…", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, RestartActivity.class));
        });
        bottom.addView(restart, matchWrap());
        bottom.setVisibility(View.GONE);
        footer = bottom;
        page.addView(bottom, matchWrap());
        animateEntrance(root);
        return page;
    }

    private View switchRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(18), dp(16), dp(18));
        row.setMinimumHeight(dp(76));
        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView name = text("Custom colors", 16, primaryText);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        labels.addView(name, matchWrap());
        TextView detail = text("Used when Brave is in dark mode", 13, secondaryText);
        LinearLayout.LayoutParams detailParams = matchWrap();
        detailParams.topMargin = dp(5);
        labels.addView(detail, detailParams);
        Switch toggle = new Switch(this);
        toggle.setChecked(BravePureBlack.enabled(this));
        toggle.setEnabled(BravePureBlack.supported());
        toggle.setOnCheckedChangeListener((view, checked) -> {
            BravePureBlack.setEnabled(this, checked);
            changed();
        });
        row.addView(toggle);
        row.setOnClickListener(view -> {
            if (toggle.isEnabled()) toggle.toggle();
        });
        return row;
    }

    private void refresh() {
        boolean enabled = BravePureBlack.enabled(this) && BravePureBlack.supported();
        colorSections.setAlpha(enabled ? 1f : 0.45f);
        int selectedBackground = BravePureBlack.background(this);
        Integer selectedAccent = BravePureBlack.accent(this);
        backgroundValue.setText(label(selectedBackground, BACKGROUNDS, BACKGROUND_NAMES));
        accentValue.setText(selectedAccent == null ? "Brave"
                : label(selectedAccent, ACCENTS, ACCENT_NAMES));

        backgroundSwatches.removeAllViews();
        boolean customBackground = indexOf(BACKGROUNDS, selectedBackground) < 0;
        for (int index = 0; index < BACKGROUNDS.length; index++) {
            int color = BACKGROUNDS[index];
            addSwatch(backgroundSwatches, color, BACKGROUND_NAMES[index], color == selectedBackground,
                    enabled, view -> {
                        BravePureBlack.setBackground(this, color);
                        changed();
                    });
        }
        addSwatch(backgroundSwatches, customBackground ? selectedBackground : 0, "Custom",
                customBackground, enabled, view -> askColor("Background", selectedBackground, color -> {
                    BravePureBlack.setBackground(this, color);
                    changed();
                }));

        accentSwatches.removeAllViews();
        boolean customAccent = selectedAccent != null && indexOf(ACCENTS, selectedAccent) < 0;
        addSwatch(accentSwatches, 0, "Brave", selectedAccent == null, enabled, view -> {
            BravePureBlack.setAccent(this, null);
            changed();
        });
        for (int index = 0; index < ACCENTS.length; index++) {
            int color = ACCENTS[index];
            addSwatch(accentSwatches, color, ACCENT_NAMES[index],
                    selectedAccent != null && color == selectedAccent, enabled, view -> {
                        BravePureBlack.setAccent(this, color);
                        changed();
                    });
        }
        addSwatch(accentSwatches, customAccent ? selectedAccent : 0, "Custom", customAccent, enabled,
                view -> askColor("Accent", selectedAccent == null ? ACCENTS[0] : selectedAccent, color -> {
                    BravePureBlack.setAccent(this, color);
                    changed();
                }));
    }

    private void changed() {
        refresh();
        if (footer.getVisibility() != View.VISIBLE) {
            footer.setVisibility(View.VISIBLE);
            animateEntrance(footer);
        }
    }

    private interface ColorCallback {
        void onColor(int color);
    }

    private void askColor(String title, int current, ColorCallback callback) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        input.setText(hex(current));
        input.setSelectAllOnFocus(true);
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(24), dp(8), dp(24), 0);
        box.addView(input, matchWrap());
        if (dialog != null) dialog.dismiss();
        dialog = new AlertDialog.Builder(this)
                .setTitle(title + " color")
                .setMessage("Hex color, for example #000000")
                .setView(box)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Use", (dialog, which) -> {
                    Integer color = parse(input.getText().toString());
                    if (color == null) {
                        Toast.makeText(this, "Enter a color like #000000", Toast.LENGTH_SHORT).show();
                    } else {
                        callback.onColor(color);
                    }
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) dialog.dismiss();
        dialog = null;
        super.onDestroy();
    }

    private static Integer parse(String value) {
        String hex = value.trim();
        if (hex.startsWith("#")) hex = hex.substring(1);
        if (!hex.matches("[0-9a-fA-F]{6}")) return null;
        return 0xff000000 | Integer.parseInt(hex, 16);
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xffffff);
    }

    private static int indexOf(int[] colors, int color) {
        for (int index = 0; index < colors.length; index++) if (colors[index] == color) return index;
        return -1;
    }

    private static String label(int color, int[] colors, String[] names) {
        int index = indexOf(colors, color);
        return index >= 0 ? names[index] : hex(color);
    }

    private LinearLayout swatchRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        return row;
    }

    private View scrollable(View content) {
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.addView(content);
        return scroll;
    }

    /** color 0 draws a split "Brave"/"Custom" swatch instead of a solid one. */
    private void addSwatch(LinearLayout row, int color, String name, boolean selected, boolean enabled,
                           View.OnClickListener action) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setPadding(dp(6), 0, dp(6), 0);
        TextView dot = new TextView(this);
        dot.setGravity(Gravity.CENTER);
        dot.setTextSize(16);
        dot.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        GradientDrawable fill = new GradientDrawable();
        fill.setShape(GradientDrawable.OVAL);
        if (color != 0) {
            fill.setColor(color);
        } else {
            fill.setColor(softSurface);
            dot.setText("Custom".equals(name) ? "+" : "B");
            dot.setTextColor(accent);
        }
        fill.setStroke(dp(selected ? 3 : 1), selected ? accent : divider);
        dot.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff), fill, null));
        if (selected && color != 0) {
            dot.setText("✓");
            dot.setTextColor(luminance(color) > 0.5 ? 0xff17191e : Color.WHITE);
        }
        dot.setContentDescription(name);
        item.addView(dot, new LinearLayout.LayoutParams(dp(46), dp(46)));
        TextView caption = text(name, 12, selected ? primaryText : secondaryText);
        caption.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        captionParams.topMargin = dp(8);
        item.addView(caption, captionParams);
        item.setEnabled(enabled);
        dot.setEnabled(enabled);
        if (enabled) {
            item.setOnClickListener(action);
            dot.setOnClickListener(action);
        }
        row.addView(item);
    }

    private static double luminance(int color) {
        return (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255d;
    }

    private TextView addSection(LinearLayout parent, String label) {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(24), dp(16), dp(10));
        TextView title = text(label, 13, secondaryText);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView value = text("", 13, accent);
        header.addView(value);
        parent.addView(header, matchWrap());
        return value;
    }

    private void animateEntrance(View view) {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        view.setAlpha(0f);
        view.setTranslationY(dp(14));
        view.animate().alpha(1f).translationY(0f).setDuration(220)
                .setInterpolator(new DecelerateInterpolator()).start();
    }

    private LinearLayout mainCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(20), dp(14), dp(18));
        card.setBackground(roundedBackground(surface, 28));
        return card;
    }

    private LinearLayout rowCard() {
        LinearLayout card = mainCard();
        card.setPadding(0, dp(4), 0, dp(4));
        card.setClipToOutline(true);
        return card;
    }

    private GradientDrawable roundedBackground(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private Button button(String label) {
        return materialButton(label, false);
    }

    private Button primaryButton(String label) {
        return materialButton(label, true);
    }

    private Button materialButton(String label, boolean primary) {
        Button button = new Button(this);
        button.setStateListAnimator(null);
        button.setElevation(0f);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(16);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setTextColor(primary ? (dark ? 0xff152344 : Color.WHITE) : primaryText);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(56));
        button.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable shape = roundedBackground(primary ? accent : softSurface, 30);
        if (!primary) shape.setColor(Color.TRANSPARENT);
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(dark || primary ? 0x22ffffff : 0x14315cdb), shape, null));
        return button;
    }

    private TextView text(String value, int sp, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setLineSpacing(0, 1.08f);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
