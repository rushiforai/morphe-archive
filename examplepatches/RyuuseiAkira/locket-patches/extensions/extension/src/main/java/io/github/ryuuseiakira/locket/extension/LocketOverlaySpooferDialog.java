// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketOverlaySpooferDialog.java
// Java / Android API 26+ / Interactive Weather & Location Overlay Spoofer studio bottom sheet

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * Interactive configurator for {@link LocketPatchFeature#WEATHER_LOCATION_SPOOFER}.
 *
 * <p>Lets users customize a synthetic city name + subtitle (with 1-tap world city presets)
 * prepended to Locket's Location overlay search AND works alongside custom temperature,
 * condition, and day/night options injected into Locket's Weather overlay live.
 *
 * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
final class LocketOverlaySpooferDialog extends Dialog {

    static final String PREF_SPOOF_LOC_NAME = "lp_spoof_location_name";
    static final String PREF_SPOOF_LOC_SUBTITLE = "lp_spoof_location_subtitle";
    static final int MAX_LOCATION_FIELD_LENGTH = 120;

    private static final String[][] CITY_PRESETS = {
            {"Tokyo", "Shibuya, Japan"},
            {"Paris", "\u00CEle-de-France, France"},
            {"Seoul", "Gangnam, South Korea"},
            {"New York", "Manhattan, USA"},
            {"London", "Westminster, UK"},
            {"Da Lat", "Lam Dong, Vietnam"},
            {"Ho Chi Minh City", "District 1, Vietnam"},
            {"Hanoi", "Hoan Kiem, Vietnam"},
    };

    private static WeakReference<LocketOverlaySpooferDialog> activeDialogRef;

    private final Activity hostActivity;
    private final LocketTheme theme;
    private final LocketSheetComponents ui;
    private final Runnable onChanged;

    private View backdropView;
    private View sheetContainer;
    private float dragStartRawY;
    private boolean isDraggingSheet;

    private LocketToggleView masterToggleView;
    private LocketToggleView locationToggleView;
    private View locationToggleRow;
    private View weatherToggleRow;
    private EditText locNameInput;
    private EditText locSubtitleInput;

    /** Convenience static launcher for callers outside the dialog theme scope. */
    public static void show(Activity activity) {
        show(activity, null);
    }

    /** Convenience static launcher with optional callback invoked after saving a spoofed place. */
    public static void show(Activity activity, Runnable onChanged) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LocketOverlaySpooferDialog existing = activeDialogRef != null ? activeDialogRef.get() : null;
        if (existing != null
                && existing.isShowing()
                && existing.hostActivity == activity
                && !existing.hostActivity.isFinishing()
                && !existing.hostActivity.isDestroyed()) {
            return;
        }
        if (existing != null) {
            existing.dismiss();
        }
        new LocketOverlaySpooferDialog(activity, new LocketTheme(activity), onChanged).show();
    }

    LocketOverlaySpooferDialog(Activity activity, LocketTheme theme) {
        this(activity, theme, null);
    }

    LocketOverlaySpooferDialog(Activity activity, LocketTheme theme, Runnable onChanged) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.hostActivity = activity;
        this.theme = theme != null ? theme : new LocketTheme(activity);
        this.ui = new LocketSheetComponents(this.theme);
        this.onChanged = onChanged;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCanceledOnTouchOutside(true);
        buildUi();
    }

    @Override
    public void show() {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return;
        }
        try {
            super.show();
            activeDialogRef = new WeakReference<>(this);
            LocketLifecycle.registerDialog(this);
        } catch (RuntimeException ex) {
            if (activeDialogRef != null && activeDialogRef.get() == this) {
                activeDialogRef = null;
            }
            LocketLifecycle.unregisterDialog(this);
            LocketPatchesLogger.warn("Spoofer", "Unable to show spoofer dialog: " + ex.getMessage());
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (activeDialogRef != null && activeDialogRef.get() == this) {
            activeDialogRef = null;
        }
        LocketLifecycle.unregisterDialog(this);
    }

    @Override
    public void dismiss() {
        LocketLifecycle.unregisterDialog(this);
        if (activeDialogRef != null && activeDialogRef.get() == this) {
            activeDialogRef = null;
        }
        try {
            if (isShowing()) {
                super.dismiss();
            }
        } catch (RuntimeException ignored) {
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        LocketSheetComponents.applyBottomSheetWindowInsets(
                getWindow(), backdropView, sheetContainer, theme.dp(48), theme.dp(16), true);
        if (sheetContainer != null) {
            sheetContainer.setTranslationY(theme.dp(48));
            sheetContainer.setAlpha(0f);
            sheetContainer.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(190L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private void buildUi() {
        FrameLayout backdrop = new FrameLayout(hostActivity);
        backdrop.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        backdrop.setOnClickListener(v -> dismiss());
        this.backdropView = backdrop;

        LinearLayout sheet = new LinearLayout(hostActivity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setClickable(true);
        sheet.setBackground(theme.buildSheetBackground());
        FrameLayout.LayoutParams sheetLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        sheetLp.topMargin = theme.dp(88);
        sheet.setLayoutParams(sheetLp);
        this.sheetContainer = sheet;

        LinearLayout dragHandle = new LinearLayout(hostActivity);
        dragHandle.setOrientation(LinearLayout.VERTICAL);
        dragHandle.addView(ui.buildGrabber());

        LinearLayout header = new LinearLayout(hostActivity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(theme.dp(20), theme.dp(4), theme.dp(16), theme.dp(10));

        TextView title = new TextView(hostActivity);
        title.setText("Weather & Location Spoofer");
        title.setTextColor(LocketTheme.COLOR_WHITE);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        title.setTypeface(theme.fontBold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(title);

        View closeBtn = ui.buildIconBadge(
                "ic_close_v2", LocketTheme.COLOR_WHITE, LocketTheme.COLOR_WHITE_08, theme.dp(32), theme.dp(15));
        closeBtn.setOnClickListener(v -> dismiss());
        header.addView(closeBtn);
        dragHandle.addView(header);
        attachSwipeToDismiss(dragHandle);
        sheet.addView(dragHandle);

        ScrollView scroll = new ScrollView(hostActivity);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout content = new LinearLayout(hostActivity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(theme.dp(16), theme.dp(4), theme.dp(16), theme.dp(28));

        // 1. Live ON/OFF Spoofer Controls
        LinearLayout statusCard = ui.buildCard();
        boolean masterEnabled = LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER);
        boolean locEnabled = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_LOCATION_ENABLED);
        boolean weatherEnabled = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_WEATHER_ENABLED);

        View masterRow = ui.addToggleRow(
                statusCard,
                "ic_sparkle",
                LocketTheme.COLOR_GOLD,
                LocketTheme.COLOR_GOLD_TINT,
                "Weather & Location Spoofer",
                "Master live switch for both Weather and Location overlay spoofing",
                LocketPatchFeature.ToggleMode.LIVE,
                masterEnabled,
                checked -> {
                    LocketPatchesSettings.setEnabled(
                            hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, checked);
                    LocketOverlayFallback.clearWeatherCache();
                    updateSubToggleStates(checked);
                    if (onChanged != null) {
                        onChanged.run();
                    }
                },
                null
        );
        masterToggleView = findToggleView(masterRow);

        locationToggleRow = ui.addToggleRow(
                statusCard,
                "ic_search",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Spoof Location",
                "Inject your custom place into the Location pill and search results",
                LocketPatchFeature.ToggleMode.LIVE,
                locEnabled,
                checked -> {
                    LocketPatchesSettings.setOptionBoolean(
                            hostActivity, LocketPatchOption.SPOOF_LOCATION_ENABLED, checked);
                    if (checked && !LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)) {
                        LocketPatchesSettings.setEnabled(
                                hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, true);
                        if (masterToggleView != null) {
                            masterToggleView.setChecked(true, false);
                        }
                        updateSubToggleStates(true);
                    }
                    LocketOverlayFallback.clearWeatherCache();
                    if (onChanged != null) {
                        onChanged.run();
                    }
                },
                null
        );
        locationToggleView = findToggleView(locationToggleRow);

        weatherToggleRow = ui.addToggleRow(
                statusCard,
                "ic_moon_stars",
                LocketTheme.COLOR_WHITE,
                LocketTheme.COLOR_WHITE_08,
                "Spoof Weather",
                buildWeatherSummarySubtitle(),
                LocketPatchFeature.ToggleMode.LIVE,
                weatherEnabled,
                checked -> {
                    LocketPatchesSettings.setOptionBoolean(
                            hostActivity, LocketPatchOption.SPOOF_WEATHER_ENABLED, checked);
                    if (checked && !LocketPatchesSettings.isEnabled(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)) {
                        LocketPatchesSettings.setEnabled(
                                hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, true);
                        if (masterToggleView != null) {
                            masterToggleView.setChecked(true, false);
                        }
                        updateSubToggleStates(true);
                    }
                    LocketOverlayFallback.clearWeatherCache();
                    if (onChanged != null) {
                        onChanged.run();
                    }
                },
                null
        );
        updateSubToggleStates(masterEnabled);
        ui.addSection(content, "SPOOFER STATUS", statusCard);

        // 2. Custom Location & World City Presets
        LinearLayout locCard = ui.buildCard();
        locCard.setPadding(theme.dp(16), theme.dp(14), theme.dp(16), theme.dp(14));

        TextView locHint = new TextView(hostActivity);
        locHint.setText(
                "When Location Spoof is ON, your custom place appears directly on the live Location overlay pill "
                        + "and at the top of Location search. Customize weather options in Settings."
        );
        locHint.setTextColor(LocketTheme.COLOR_WHITE_60);
        locHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        locHint.setTypeface(theme.fontMedium);
        locCard.addView(locHint);

        locNameInput = buildStyledInput(
                "Place name (e.g. Tokyo, Paris, Home...)",
                LocketPatchesSettings.getExtraString(PREF_SPOOF_LOC_NAME, "Tokyo")
        );
        LinearLayout.LayoutParams in1Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        in1Lp.topMargin = theme.dp(10);
        locCard.addView(locNameInput, in1Lp);

        locSubtitleInput = buildStyledInput(
                "Subtitle (e.g. Shibuya, Japan \u2014 optional)",
                LocketPatchesSettings.getExtraString(PREF_SPOOF_LOC_SUBTITLE, "Shibuya, Japan")
        );
        LinearLayout.LayoutParams in2Lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        in2Lp.topMargin = theme.dp(8);
        locCard.addView(locSubtitleInput, in2Lp);

        // Quick city presets (2 columns)
        TextView presetHdr = new TextView(hostActivity);
        presetHdr.setText("Quick World City Presets");
        presetHdr.setTextColor(LocketTheme.COLOR_GOLD);
        presetHdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        presetHdr.setTypeface(theme.fontSemibold);
        LinearLayout.LayoutParams phLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phLp.topMargin = theme.dp(12);
        phLp.bottomMargin = theme.dp(6);
        locCard.addView(presetHdr, phLp);

        for (int i = 0; i < CITY_PRESETS.length; i += 2) {
            LinearLayout row = new LinearLayout(hostActivity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 2 && (i + c) < CITY_PRESETS.length; c++) {
                final String[] city = CITY_PRESETS[i + c];
                TextView chip = new TextView(hostActivity);
                chip.setText(city[0]);
                chip.setTextColor(LocketTheme.COLOR_WHITE);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                chip.setTypeface(theme.fontSemibold);
                chip.setGravity(Gravity.CENTER);
                chip.setPadding(theme.dp(10), theme.dp(8), theme.dp(10), theme.dp(8));
                chip.setBackground(theme.buildValueChipBackground());
                chip.setOnClickListener(v -> {
                    locNameInput.setText(city[0]);
                    locSubtitleInput.setText(city[1]);
                });
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (c == 0) {
                    cp.rightMargin = theme.dp(6);
                }
                cp.bottomMargin = theme.dp(6);
                row.addView(chip, cp);
            }
            locCard.addView(row);
        }

        // Save CTA button
        TextView saveBtn = new TextView(hostActivity);
        saveBtn.setText("Save Location & Enable Live");
        saveBtn.setTextColor(0xFF121212);
        saveBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        saveBtn.setTypeface(theme.fontBold);
        saveBtn.setGravity(Gravity.CENTER);
        saveBtn.setPadding(theme.dp(16), theme.dp(12), theme.dp(16), theme.dp(12));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(LocketTheme.COLOR_GOLD);
        btnBg.setCornerRadius(theme.dp(14));
        saveBtn.setBackground(btnBg);
        saveBtn.setOnClickListener(v -> {
            String name = clampLocationField(locNameInput.getText().toString());
            String sub = clampLocationField(locSubtitleInput.getText().toString());
            if (name.isEmpty()) {
                Toast.makeText(
                        hostActivity,
                        "Please enter a location name",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            LocketPatchesSettings.setExtraString(hostActivity, PREF_SPOOF_LOC_NAME, name);
            LocketPatchesSettings.setExtraString(hostActivity, PREF_SPOOF_LOC_SUBTITLE, sub);
            LocketPatchesSettings.setEnabled(hostActivity, LocketPatchFeature.WEATHER_LOCATION_SPOOFER, true);
            LocketPatchesSettings.setOptionBoolean(hostActivity, LocketPatchOption.SPOOF_LOCATION_ENABLED, true);
            if (masterToggleView != null) {
                masterToggleView.setChecked(true, false);
            }
            if (locationToggleView != null) {
                locationToggleView.setChecked(true, false);
            }
            updateSubToggleStates(true);
            LocketOverlayFallback.clearWeatherCache();
            Toast.makeText(
                    hostActivity,
                    "Saved spoofed location: " + name,
                    Toast.LENGTH_SHORT
            ).show();
            if (onChanged != null) {
                onChanged.run();
            }
            dismiss();
        });
        LinearLayout.LayoutParams saveLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        saveLp.topMargin = theme.dp(10);
        locCard.addView(saveBtn, saveLp);

        ui.addSection(content, "CUSTOM LOCATION", locCard);

        scroll.addView(content);
        sheet.addView(scroll);
        backdrop.addView(sheet);
        setContentView(backdrop);
    }

    private void updateSubToggleStates(boolean masterEnabled) {
        float alpha = masterEnabled ? 1.0f : 0.45f;
        if (locationToggleRow != null) {
            locationToggleRow.setAlpha(alpha);
        }
        if (weatherToggleRow != null) {
            weatherToggleRow.setAlpha(alpha);
        }
    }

    static String buildWeatherSummarySubtitle() {
        String temp = LocketPatchesSettings.formatOptionValue(LocketPatchOption.SPOOF_WEATHER_TEMP_C);
        String cond = LocketPatchesSettings.formatOptionValue(LocketPatchOption.SPOOF_WEATHER_CONDITION);
        boolean daylight = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.SPOOF_WEATHER_DAYLIGHT);
        return temp + " \u00B7 " + cond + " \u00B7 " + (daylight ? "Day" : "Night")
                + " (customize details in Settings)";
    }

    private static LocketToggleView findToggleView(View row) {
        if (row instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) row;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View child = vg.getChildAt(i);
                if (child instanceof LocketToggleView) {
                    return (LocketToggleView) child;
                }
            }
        }
        return null;
    }

    private EditText buildStyledInput(String hintText, String initialValue) {
        EditText et = new EditText(hostActivity);
        et.setHint(hintText);
        et.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        et.setText(initialValue);
        et.setTextColor(LocketTheme.COLOR_WHITE);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        et.setTypeface(theme.fontMedium);
        et.setSingleLine(true);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(MAX_LOCATION_FIELD_LENGTH)});
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        et.setPadding(theme.dp(12), theme.dp(10), theme.dp(12), theme.dp(10));
        et.setBackground(theme.buildSubCardBackground());
        return et;
    }

    static String clampLocationField(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        return trimmed.length() > MAX_LOCATION_FIELD_LENGTH
                ? trimmed.substring(0, MAX_LOCATION_FIELD_LENGTH)
                : trimmed;
    }

    private void attachSwipeToDismiss(View handle) {
        final int dismissThreshold = theme.dp(96);
        handle.setOnTouchListener((v, event) -> {
            if (sheetContainer == null) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragStartRawY = event.getRawY();
                    isDraggingSheet = true;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    float dy = Math.max(0f, event.getRawY() - dragStartRawY);
                    sheetContainer.setTranslationY(dy);
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!isDraggingSheet) {
                        return false;
                    }
                    isDraggingSheet = false;
                    float dragged = sheetContainer.getTranslationY();
                    if (dragged >= dismissThreshold) {
                        sheetContainer.animate()
                                .translationY(sheetContainer.getHeight())
                                .setDuration(160L)
                                .withEndAction(this::dismiss)
                                .start();
                    } else {
                        sheetContainer.animate()
                                .translationY(0f)
                                .setDuration(180L)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    }
                    return true;
                default:
                    return false;
            }
        });
    }
}
