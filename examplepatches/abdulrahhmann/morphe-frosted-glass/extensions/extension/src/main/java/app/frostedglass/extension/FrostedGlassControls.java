package app.frostedglass.extension;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.frostedglass.extension.hub.UniversalHub;

/**
 * Builds the "Glass" tab view inside UniversalHub and handles the zero-permission
 * Lock Screen wallpaper image picker.
 */
final class FrostedGlassControls {

    private FrostedGlassControls() {
    }

    static View buildGlassTabView(Activity activity, Runnable onSettingsChanged) {
        float density = activity.getResources().getDisplayMetrics().density;
        int smallGap = Math.round(10f * density);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        // 1. Enable switch
        Switch enableSwitch = new Switch(activity);
        enableSwitch.setText("Enable frosted glass");
        enableSwitch.setChecked(FrostedGlassPrefs.isEnabled(activity));
        enableSwitch.setPadding(0, smallGap / 2, 0, smallGap / 2);
        enableSwitch.setOnCheckedChangeListener((btn, checked) -> {
            FrostedGlassPrefs.setEnabled(activity, checked);
            onSettingsChanged.run();
        });
        root.addView(enableSwitch);

        // 1b. One-Tap Presets row
        TextView presetLabel = new TextView(activity);
        presetLabel.setText("Quick presets");
        presetLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        presetLabel.setPadding(0, smallGap / 2, 0, Math.round(4f * density));
        root.addView(presetLabel);

        HorizontalScrollView presetScroll = new HorizontalScrollView(activity);
        presetScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout presetRow = new LinearLayout(activity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetScroll.addView(presetRow);
        root.addView(presetScroll);

        // 2. Blur level slider (0 - 160 px)
        int initialBlur = FrostedGlassPrefs.getBlurRadius(activity);
        TextView blurLabel = new TextView(activity);
        blurLabel.setText("Blur level: " + initialBlur + " px");
        blurLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        blurLabel.setPadding(0, smallGap, 0, Math.round(4f * density));
        root.addView(blurLabel);

        SeekBar blurSeek = new SeekBar(activity);
        blurSeek.setMax(FrostedGlassPrefs.MAX_BLUR_RADIUS);
        blurSeek.setProgress(initialBlur);
        blurSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                blurLabel.setText("Blur level: " + progress + " px");
                if (fromUser) {
                    FrostedGlassPrefs.setBlurRadius(activity, progress);
                    onSettingsChanged.run();
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        root.addView(blurSeek);

        // 3. Surface opacity slider (0 - 100%)
        int initialOpacity = FrostedGlassPrefs.getOpacityPercent(activity);
        TextView opacityLabel = new TextView(activity);
        opacityLabel.setText("Surface opacity: " + initialOpacity + "%");
        opacityLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        opacityLabel.setPadding(0, smallGap, 0, Math.round(4f * density));
        root.addView(opacityLabel);

        SeekBar opacitySeek = new SeekBar(activity);
        opacitySeek.setMax(100);
        opacitySeek.setProgress(initialOpacity);
        opacitySeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                opacityLabel.setText("Surface opacity: " + progress + "%");
                if (fromUser) {
                    FrostedGlassPrefs.setOpacityPercent(activity, progress);
                    onSettingsChanged.run();
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        root.addView(opacitySeek);

        // 3b. Wallpaper Dimmer / Brightness slider (-60% to +30%)
        int initialDimmer = FrostedGlassPrefs.getDimmerPercent(activity);
        TextView dimmerLabel = new TextView(activity);
        dimmerLabel.setText("Wallpaper brightness: " + (initialDimmer > 0 ? "+" : "") + initialDimmer + "%");
        dimmerLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        dimmerLabel.setPadding(0, smallGap, 0, Math.round(4f * density));
        root.addView(dimmerLabel);

        SeekBar dimmerSeek = new SeekBar(activity);
        dimmerSeek.setMax(FrostedGlassPrefs.MAX_DIMMER - FrostedGlassPrefs.MIN_DIMMER);
        dimmerSeek.setProgress(initialDimmer - FrostedGlassPrefs.MIN_DIMMER);
        dimmerSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int val = progress + FrostedGlassPrefs.MIN_DIMMER;
                dimmerLabel.setText("Wallpaper brightness: " + (val > 0 ? "+" : "") + val + "%");
                if (fromUser) {
                    FrostedGlassPrefs.setDimmerPercent(activity, val);
                    onSettingsChanged.run();
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        root.addView(dimmerSeek);

        // 4. Glass tint swatches
        TextView tintLabel = new TextView(activity);
        tintLabel.setText("Glass tint");
        tintLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tintLabel.setPadding(0, smallGap, 0, Math.round(6f * density));
        root.addView(tintLabel);

        LinearLayout swatchRow = new LinearLayout(activity);
        swatchRow.setOrientation(LinearLayout.HORIZONTAL);
        swatchRow.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(swatchRow);

        final View[] swatchViews = new View[FrostedGlassPrefs.TINT_COLORS.length];
        final Runnable refreshSwatches = () -> {
            int selected = FrostedGlassPrefs.getTintColor(activity);
            boolean autoAcc = FrostedGlassPrefs.isAutoAccent(activity);
            for (int i = 0; i < swatchViews.length; i++) {
                int color = FrostedGlassPrefs.TINT_COLORS[i];
                GradientDrawable gd = new GradientDrawable();
                gd.setShape(GradientDrawable.OVAL);
                int previewColor = (color == 0) ? 0x22FFFFFF : ((0xCC << 24) | (color & 0x00FFFFFF));
                gd.setColor(previewColor);
                boolean isSelected = (!autoAcc && color == selected);
                gd.setStroke(
                        Math.round((isSelected ? 2.5f : 1f) * density),
                        isSelected ? 0xFF64B5F6 : 0x66FFFFFF
                );
                swatchViews[i].setBackground(gd);
            }
        };

        Switch autoAccentSwitch = new Switch(activity);
        autoAccentSwitch.setText("Dynamic wallpaper accent tint");
        autoAccentSwitch.setChecked(FrostedGlassPrefs.isAutoAccent(activity));
        autoAccentSwitch.setPadding(0, smallGap, 0, smallGap / 2);
        autoAccentSwitch.setOnCheckedChangeListener((btn, checked) -> {
            FrostedGlassPrefs.setAutoAccent(activity, checked);
            refreshSwatches.run();
            onSettingsChanged.run();
        });

        int swatchSize = Math.round(32f * density);
        int swatchMargin = Math.round(6f * density);
        for (int i = 0; i < FrostedGlassPrefs.TINT_COLORS.length; i++) {
            final int color = FrostedGlassPrefs.TINT_COLORS[i];
            View swatch = new View(activity);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(swatchSize, swatchSize);
            slp.setMargins(0, 0, swatchMargin, 0);
            swatch.setLayoutParams(slp);
            swatch.setContentDescription(FrostedGlassPrefs.TINT_NAMES[i]);
            swatch.setOnClickListener(v -> {
                FrostedGlassPrefs.setAutoAccent(activity, false);
                autoAccentSwitch.setChecked(false);
                FrostedGlassPrefs.setTintColor(activity, color);
                refreshSwatches.run();
                onSettingsChanged.run();
            });
            swatchViews[i] = swatch;
            swatchRow.addView(swatch);
        }
        refreshSwatches.run();
        root.addView(autoAccentSwitch);

        // 4b. Frosted grain & glass borders switches
        Switch grainSwitch = new Switch(activity);
        grainSwitch.setText("Frosted acrylic grain texture");
        grainSwitch.setChecked(FrostedGlassPrefs.isGrainEnabled(activity));
        grainSwitch.setPadding(0, smallGap / 2, 0, smallGap / 2);
        grainSwitch.setOnCheckedChangeListener((btn, checked) -> {
            FrostedGlassPrefs.setGrainEnabled(activity, checked);
            onSettingsChanged.run();
        });
        root.addView(grainSwitch);

        Switch bordersSwitch = new Switch(activity);
        bordersSwitch.setText("Glass edge highlights on bars");
        bordersSwitch.setChecked(FrostedGlassPrefs.isGlassBorders(activity));
        bordersSwitch.setPadding(0, smallGap / 2, 0, smallGap / 2);
        bordersSwitch.setOnCheckedChangeListener((btn, checked) -> {
            FrostedGlassPrefs.setGlassBorders(activity, checked);
            onSettingsChanged.run();
        });
        root.addView(bordersSwitch);

        // Sync helper for presets and clipboard import
        Runnable syncAllUi = () -> {
            enableSwitch.setChecked(FrostedGlassPrefs.isEnabled(activity));
            int b = FrostedGlassPrefs.getBlurRadius(activity);
            blurSeek.setProgress(b);
            blurLabel.setText("Blur level: " + b + " px");
            int o = FrostedGlassPrefs.getOpacityPercent(activity);
            opacitySeek.setProgress(o);
            opacityLabel.setText("Surface opacity: " + o + "%");
            int d = FrostedGlassPrefs.getDimmerPercent(activity);
            dimmerSeek.setProgress(d - FrostedGlassPrefs.MIN_DIMMER);
            dimmerLabel.setText("Wallpaper brightness: " + (d > 0 ? "+" : "") + d + "%");
            autoAccentSwitch.setChecked(FrostedGlassPrefs.isAutoAccent(activity));
            grainSwitch.setChecked(FrostedGlassPrefs.isGrainEnabled(activity));
            bordersSwitch.setChecked(FrostedGlassPrefs.isGlassBorders(activity));
            refreshSwatches.run();
        };

        for (int i = 0; i < FrostedGlassPrefs.PRESET_NAMES.length; i++) {
            final int presetIdx = i;
            Button presetBtn = new Button(activity);
            presetBtn.setText(FrostedGlassPrefs.PRESET_NAMES[i]);
            presetBtn.setAllCaps(false);
            presetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            presetBtn.setOnClickListener(v -> {
                FrostedGlassPrefs.applyPreset(activity, presetIdx);
                syncAllUi.run();
                onSettingsChanged.run();
            });
            presetRow.addView(presetBtn);
        }

        // 5. Lock screen wallpaper switch
        Switch lockscreenSwitch = new Switch(activity);
        lockscreenSwitch.setText("Use lock screen wallpaper (Smooth)");
        lockscreenSwitch.setChecked(FrostedGlassPrefs.isUseLockscreenWallpaper(activity));
        lockscreenSwitch.setPadding(0, smallGap / 2, 0, smallGap / 2);
        lockscreenSwitch.setOnCheckedChangeListener((btn, checked) -> {
            FrostedGlassPrefs.setUseLockscreenWallpaper(activity, checked);
            onSettingsChanged.run();
        });
        root.addView(lockscreenSwitch);

        // 5b. Pick lockscreen wallpaper
        LinearLayout pickerRow = new LinearLayout(activity);
        pickerRow.setOrientation(LinearLayout.HORIZONTAL);
        pickerRow.setPadding(0, Math.round(2f * density), 0, smallGap / 2);

        Button pickBtn = new Button(activity);
        pickBtn.setText(FrostedGlassWallpaper.hasCustomWallpaper(activity)
                ? "Change Wallpaper Image"
                : "Pick Lockscreen Wallpaper");
        pickBtn.setAllCaps(false);
        pickBtn.setOnClickListener(v -> launchWallpaperPicker(activity, () -> {
            FrostedGlassPrefs.setUseLockscreenWallpaper(activity, true);
            lockscreenSwitch.setChecked(true);
            pickBtn.setText("Change Wallpaper Image");
            onSettingsChanged.run();
        }));
        pickerRow.addView(pickBtn);

        if (FrostedGlassWallpaper.hasCustomWallpaper(activity)) {
            Button clearBtn = new Button(activity);
            clearBtn.setText("Clear");
            clearBtn.setAllCaps(false);
            clearBtn.setOnClickListener(v -> {
                FrostedGlassWallpaper.clearCustomWallpaper(activity);
                pickBtn.setText("Pick Lockscreen Wallpaper");
                clearBtn.setVisibility(View.GONE);
                onSettingsChanged.run();
            });
            pickerRow.addView(clearBtn);
        }
        root.addView(pickerRow);

        // 5c. Copy / Paste / Reset row
        LinearLayout shareRow = new LinearLayout(activity);
        shareRow.setOrientation(LinearLayout.HORIZONTAL);
        shareRow.setPadding(0, Math.round(2f * density), 0, smallGap / 2);

        Button copyCfgBtn = new Button(activity);
        copyCfgBtn.setText("Copy");
        copyCfgBtn.setAllCaps(false);
        copyCfgBtn.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("FrostedGlassConfig", FrostedGlassPrefs.exportConfig(activity)));
                    Toast.makeText(activity, "Config copied!", Toast.LENGTH_SHORT).show();
                }
            } catch (Throwable ignored) {
            }
        });
        shareRow.addView(copyCfgBtn);

        Button pasteCfgBtn = new Button(activity);
        pasteCfgBtn.setText("Paste");
        pasteCfgBtn.setAllCaps(false);
        pasteCfgBtn.setOnClickListener(v -> {
            try {
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence text = cm.getPrimaryClip().getItemAt(0).coerceToText(activity);
                    if (text != null && FrostedGlassPrefs.importConfig(activity, text.toString())) {
                        syncAllUi.run();
                        lockscreenSwitch.setChecked(FrostedGlassPrefs.isUseLockscreenWallpaper(activity));
                        onSettingsChanged.run();
                        Toast.makeText(activity, "Config applied!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(activity, "No valid FG1 config in clipboard", Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Throwable ignored) {
            }
        });
        shareRow.addView(pasteCfgBtn);

        Button resetBtn = new Button(activity);
        resetBtn.setText("Reset");
        resetBtn.setAllCaps(false);
        resetBtn.setOnClickListener(v -> {
            FrostedGlassPrefs.reset(activity);
            FrostedGlassWallpaper.clearCustomWallpaper(activity);
            syncAllUi.run();
            lockscreenSwitch.setChecked(true);
            pickBtn.setText("Pick Lockscreen Wallpaper");
            onSettingsChanged.run();
        });
        shareRow.addView(resetBtn);
        root.addView(shareRow);

        // 6. Floating button toggle (shared across UniversalHub)
        Switch pillSwitch = new Switch(activity);
        pillSwitch.setText("Show floating controls button");
        pillSwitch.setChecked(UniversalHub.isShowFloatingButton(activity));
        pillSwitch.setPadding(0, smallGap / 2, 0, Math.round(4f * density));
        pillSwitch.setOnCheckedChangeListener((btn, checked) -> UniversalHub.setShowFloatingButton(activity, checked));
        root.addView(pillSwitch);

        TextView hint = new TextView(activity);
        hint.setText("Tip: 3-finger tap anywhere to reopen controls if the button is hidden.");
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        hint.setAlpha(0.75f);
        root.addView(hint);

        return root;
    }

    @SuppressWarnings("deprecation")
    private static void launchWallpaperPicker(Activity activity, Runnable onPicked) {
        try {
            FragmentManager fm = activity.getFragmentManager();
            if (fm == null) {
                return;
            }
            WallpaperPickerFragment frag = new WallpaperPickerFragment();
            frag.onPicked = onPicked;
            fm.beginTransaction().add(frag, "frosted_glass_wp_picker").commitAllowingStateLoss();
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    public static final class WallpaperPickerFragment extends Fragment {
        private static final int REQ_PICK_WALLPAPER = 7742;
        Runnable onPicked;

        @Override
        public void onAttach(Activity activity) {
            super.onAttach(activity);
            try {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                startActivityForResult(intent, REQ_PICK_WALLPAPER);
            } catch (Throwable t) {
                removeSelf();
            }
        }

        @Override
        public void onActivityResult(int requestCode, int resultCode, Intent data) {
            super.onActivityResult(requestCode, resultCode, data);
            try {
                Activity act = getActivity();
                if (requestCode == REQ_PICK_WALLPAPER
                        && resultCode == Activity.RESULT_OK
                        && data != null
                        && data.getData() != null
                        && act != null) {
                    Uri uri = data.getData();
                    if (FrostedGlassWallpaper.saveCustomWallpaper(act, uri)) {
                        if (onPicked != null) {
                            onPicked.run();
                        }
                        Toast.makeText(act, "Frosted glass wallpaper updated", Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                removeSelf();
            }
        }

        private void removeSelf() {
            try {
                if (getFragmentManager() != null) {
                    getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
                }
            } catch (Throwable ignored) {
            }
        }
    }
}
