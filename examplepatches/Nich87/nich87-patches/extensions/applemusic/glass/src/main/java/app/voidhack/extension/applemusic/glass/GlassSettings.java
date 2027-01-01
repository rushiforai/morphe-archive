package app.voidhack.extension.applemusic.glass;

import static app.voidhack.extension.applemusic.settings.PatchSettings.label;
import static app.voidhack.extension.applemusic.settings.PatchSettings.usesNavigationDrawer;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.settings.SettingsSection;

import java.text.NumberFormat;

public final class GlassSettings extends SettingsPage {
    private final GlassPreview preview;
    private final SeekBar blur;
    private final SeekBar opacity;
    private final NumberFormat percent;

    public GlassSettings(Activity activity) {
        super(activity, label(activity, "glass"), label(activity, "back"));
        GlassAppearance current = GlassPreferences.load(activity);
        Configuration config = activity.getResources().getConfiguration();
        percent = NumberFormat.getPercentInstance(config.getLocales().get(0));
        boolean split = config.screenWidthDp >= 600 && config.screenHeightDp < 540;
        preview = new GlassPreview(this, usesNavigationDrawer(activity), split);
        LinearLayout body = layoutControls(config, split);

        TextView hint = text(label(activity, "glass_preview_hint"), 13, false, secondary);
        hint.setPadding(dp(4), dp(split ? 0 : 10), dp(4), dp(4));
        body.addView(hint);
        LinearLayout controls = card();
        body.addView(controls, cardParams());
        blur = addSlider(controls, label(activity, "glass_blur"), current.blur);
        separateRows(controls);
        opacity = addSlider(controls, label(activity, "glass_opacity"), current.opacity);
        controls.addView(text(label(activity, "glass_opacity_hint"), 13, false, secondary));

        Button reset = new Button(activity, null, android.R.attr.borderlessButtonStyle);
        reset.setText(label(activity, "glass_reset"));
        reset.setAllCaps(false);
        reset.setTextColor(accent);
        reset.setMinHeight(dp(48));
        reset.setOnClickListener(view -> {
            blur.setProgress(GlassAppearance.DEFAULT);
            opacity.setProgress(GlassAppearance.DEFAULT);
            apply(true);
        });
        body.addView(reset);
    }

    public static void contributeSettings(SettingsSection section) {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            section.addEntry(label(section.activity, "glass"), () -> new GlassSettings(section.activity));
        }
    }

    private LinearLayout layoutControls(Configuration config, boolean split) {
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(split ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER);
        int available = dp(config.screenWidthDp);
        int outer = split ? dp(24) : Math.max(0, available - preview.maxWidth());
        content.setPaddingRelative(outer / 2, dp(12), outer - outer / 2, 0);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));
        int height = config.screenWidthDp >= 600
                ? Math.min(336, config.screenHeightDp * 2 / 5)
                : Math.max(154, Math.min(224, config.screenHeightDp / 3));
        LinearLayout.LayoutParams panel = split ? new LinearLayout.LayoutParams(0, -1, 2.25f)
                : new LinearLayout.LayoutParams(-1, dp(height));
        if (split) {
            panel.setMarginEnd(dp(16));
            panel.bottomMargin = dp(12);
        }
        content.addView(preview, panel);
        ScrollView scroll = new ScrollView(activity);
        content.addView(scroll, new LinearLayout.LayoutParams(split ? 0 : -1, split ? -1 : 0, 1f));
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int side = split ? 0 : Math.max(dp(20), (available - outer - dp(600)) / 2);
        body.setPadding(side, 0, side, dp(16));
        scroll.addView(body);
        return body;
    }

    private SeekBar addSlider(LinearLayout controls, String title, int current) {
        SeekBar slider = new SeekBar(activity);
        slider.setId(View.generateViewId());
        slider.setMax(100);
        slider.setKeyProgressIncrement(1);
        slider.setProgressTintList(ColorStateList.valueOf(accent));
        slider.setThumbTintList(ColorStateList.valueOf(accent));
        slider.setProgress(current);

        LinearLayout heading = new LinearLayout(activity);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(0, dp(8), 0, 0);
        TextView name = text(title, 16, false, primary);
        name.setLabelFor(slider.getId());
        heading.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView value = text(percent.format(current / 100.0), 15, false, secondary);
        value.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        heading.addView(value);
        controls.addView(heading);
        controls.addView(slider, new LinearLayout.LayoutParams(-1, dp(48)));
        slider.setStateDescription(value.getText());
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            private boolean tracking;

            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                value.setText(percent.format(progress / 100.0));
                bar.setStateDescription(value.getText());
                if (fromUser) apply(!tracking);
            }

            @Override public void onStartTrackingTouch(SeekBar bar) { tracking = true; }
            @Override public void onStopTrackingTouch(SeekBar bar) {
                tracking = false;
                apply(true);
            }
        });
        return slider;
    }

    private void apply(boolean save) {
        GlassAppearance appearance = new GlassAppearance(blur.getProgress(), opacity.getProgress());
        preview.show(appearance);
        if (save) GlassPreferences.save(activity, appearance);
    }
}
