package org.local.x2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toolbar;
import java.util.ArrayList;
import java.util.List;
import org.local.x2.FeaturePolicy.Feature;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

public final class PreferencesActivity extends Activity {
    private static final int BACKGROUND = 0xfff2f6fa;
    private static final int INK = 0xff162c40;
    private static final int SECONDARY = 0xff465c6e;
    private static final int BLUE = 0xff00669c;
    private final List<Runnable> refresh = new ArrayList<>();
    private LinearLayout cards;

    @Override protected void onCreate(Bundle state) {
        setTheme(android.R.style.Theme_Material_Light_NoActionBar);
        super.onCreate(state);
        FeaturePolicy.init(this);
        setTitle(text("x2_preferences_title"));

        Window window = getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        LinearLayout page = column();
        page.setBackgroundColor(BACKGROUND);
        page.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });
        Toolbar toolbar = new Toolbar(this);
        toolbar.setTitle(getTitle());
        toolbar.setTitleTextColor(INK);
        toolbar.setNavigationIcon(themeResource(android.R.attr.homeAsUpIndicator));
        toolbar.setNavigationContentDescription(text("x2_back"));
        toolbar.setNavigationOnClickListener(view -> finish());
        page.addView(toolbar, MATCH_PARENT, WRAP_CONTENT);

        ScrollView scroll = new ScrollView(this);
        scroll.setId(android.R.id.list);
        cards = column();
        cards.setPadding(dp(16), dp(4), dp(16), dp(24));
        scroll.addView(cards, MATCH_PARENT, WRAP_CONTENT);
        page.addView(scroll, MATCH_PARENT, MATCH_PARENT);

        if (AppliedFeatures.catalogues()) {
            LinearLayout databases = card("x2_databases", "x2_databases_info");
            toggle(databases, Feature.IR);
            toggle(databases, Feature.BT);
        }
        if (AppliedFeatures.updates()) {
            LinearLayout updates = card("x2_updates", "x2_updates_info");
            updateMode(updates, Feature.APP);
            updateMode(updates, Feature.FIRMWARE);
        }
        if (AppliedFeatures.lighting()) {
            LinearLayout lighting = card("x2_lighting", "x2_lighting_info");
            toggle(lighting, Feature.HUE);
            toggle(lighting, Feature.GOVEE);
            toggle(lighting, Feature.LIFX);
        }
        if (AppliedFeatures.backup()) {
            toggle(card("x2_files", "x2_files_info"), Feature.BACKUP);
        }
        card("x2_always_off", "x2_always_off_info");

        Button reset = new Button(this, null, android.R.attr.borderlessButtonStyle);
        reset.setText(text("x2_reset_preferences"));
        reset.setAllCaps(false);
        reset.setTextColor(BLUE);
        reset.setMinHeight(dp(48));
        reset.setOnClickListener(view -> confirmReset());
        cards.addView(reset);
        setContentView(page);
    }

    @Override protected void onResume() {
        super.onResume();
        refreshControls();
    }

    private void refreshControls() {
        for (Runnable bind : refresh) bind.run();
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle(text("x2_reset_preferences"))
                .setMessage(text("x2_reset_info"))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(text("x2_reset"), (dialog, which) -> {
                    FeaturePolicy.reset();
                    refreshControls();
                }).show();
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout card(String title, String detail) {
        LinearLayout card = column();
        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(dp(16));
        card.setBackground(background);
        card.setElevation(dp(1));
        card.setPadding(dp(16), dp(16), dp(16), dp(10));
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT);
        layout.bottomMargin = dp(14);
        cards.addView(card, layout);

        TextView heading = label(title, 18, BLUE);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(heading);
        TextView description = label(detail, 14, SECONDARY);
        description.setPadding(0, dp(4), 0, dp(6));
        card.addView(description);
        return card;
    }

    private TextView label(String name, int size, int color) {
        TextView view = new TextView(this);
        view.setText(text(name));
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private void toggle(LinearLayout card, Feature feature) {
        // The whole row is a single labeled, keyboard-focusable switch.
        Switch control = new Switch(this);
        control.setText(text(feature.label));
        control.setTextSize(16);
        control.setTextColor(INK);
        control.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        control.setMinHeight(dp(52));
        control.setSwitchPadding(dp(12));
        control.setBackgroundResource(themeResource(android.R.attr.selectableItemBackground));
        control.setThumbTintList(tint(BLUE, 0xff617484));
        control.setTrackTintList(tint(0xff9dcde7, 0xffd9e1e7));
        control.setOnCheckedChangeListener((button, checked) -> {
            if (checked != FeaturePolicy.enabled(feature.key)) FeaturePolicy.set(feature, checked);
        });
        refresh.add(() -> control.setChecked(FeaturePolicy.enabled(feature.key)));
        card.addView(control, MATCH_PARENT, WRAP_CONTENT);
    }

    private void updateMode(LinearLayout card, Feature feature) {
        TextView title = label(feature.label, 16, INK);
        title.setPadding(0, dp(8), 0, 0);
        card.addView(title);
        RadioGroup modes = new RadioGroup(this);
        modes.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton manual = option(modes, feature, "x2_manual");
        RadioButton off = option(modes, feature, "x2_off");
        modes.setOnCheckedChangeListener((group, id) -> {
            boolean enabled = id == manual.getId();
            if (enabled != FeaturePolicy.enabled(feature.key)) FeaturePolicy.set(feature, enabled);
        });
        refresh.add(() -> modes.check(FeaturePolicy.enabled(feature.key) ? manual.getId() : off.getId()));
        card.addView(modes, MATCH_PARENT, WRAP_CONTENT);
    }

    private RadioButton option(RadioGroup modes, Feature feature, String name) {
        RadioButton button = new RadioButton(this);
        button.setId(View.generateViewId());
        button.setSaveEnabled(false);
        button.setText(text(name));
        button.setContentDescription(text(feature.label) + ", " + button.getText());
        button.setTextColor(INK);
        button.setButtonTintList(tint(BLUE, SECONDARY));
        button.setMinHeight(dp(48));
        modes.addView(button, new RadioGroup.LayoutParams(0, WRAP_CONTENT, 1f));
        return button;
    }

    private static ColorStateList tint(int checked, int unchecked) {
        return new ColorStateList(new int[][] {{android.R.attr.state_checked}, {}},
                new int[] {checked, unchecked});
    }

    private int themeResource(int attribute) {
        TypedValue value = new TypedValue();
        getTheme().resolveAttribute(attribute, value, true);
        return value.resourceId;
    }

    private String text(String name) {
        return FeaturePolicy.text(this, name);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
