package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.content.res.ColorStateList;
import android.preference.Preference;
import android.preference.PreferenceManager;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.preference.SettingPreference;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

/**
 * Native Morphe SeekBar-style preference for YouTube's Glass navigation bar blur strength
 * (supports -1 = App default, 0 dp = Off / clear glass, and 1..60 dp custom frosted blur).
 */
@SuppressWarnings({"unused", "deprecation"})
public class YouTubeGlassBlurPreference extends Preference implements SettingPreference {

    private static final int MIN_BLUR_DP = 0;
    private static final int MAX_BLUR_DP = 60;
    private static final int APP_DEFAULT_BLUR = -1;
    private static final float HINT_ALPHA = 0.72f;
    private static final float LABEL_TEXT_SIZE_SP = 16f;
    private static final float BOUND_TEXT_SIZE_SP = 14f;
    private static final float HINT_TEXT_SIZE_SP = 12.5f;

    public YouTubeGlassBlurPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public YouTubeGlassBlurPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public YouTubeGlassBlurPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public YouTubeGlassBlurPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setPersistent(false);
        setSelectable(true);
    }

    @Override
    protected void onAttachedToHierarchy(PreferenceManager preferenceManager) {
        super.onAttachedToHierarchy(preferenceManager);
        updateFromSetting();
    }

    @Override
    public void updateFromSetting() {
        try {
            Context context = getContext();
            if (context == null) {
                return;
            }
            final int blurDp = YouTubeFullscreenFilter.getGlassBlurDp(context);
            if (blurDp < 0) {
                setSummary("App default (~" + YouTubeFullscreenFilter.getDetectedDefaultBlurDp(context) + " dp)");
            } else if (blurDp == 0) {
                setSummary("0 dp (Off - clear glass)");
            } else {
                setSummary(blurDp + " dp");
            }
            setEnabled(YouTubeAddonSettings.GLASS_BLUR_DP.isAvailable());
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeGlassBlurPreference.updateFromSetting failure", ex);
        }
    }

    @Override
    protected void onClick() {
        try {
            Context context = getContext();
            if (context == null) {
                return;
            }
            showBlurSliderDialog(context);
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeGlassBlurPreference.onClick failure", ex);
        }
    }

    private void showBlurSliderDialog(Context context) {
        final int savedDp = YouTubeFullscreenFilter.getGlassBlurDp(context);
        final int detectedDefaultDp = clamp(YouTubeFullscreenFilter.getDetectedDefaultBlurDp(context));
        final int initialSliderDp = savedDp >= 0 ? clamp(savedDp) : detectedDefaultDp;

        TypedValue tv = new TypedValue();
        context.getTheme().resolveAttribute(android.R.attr.colorAccent, tv, true);
        final int colorAccent = tv.data;
        final int fg = ThemeUtils.getAppForegroundColor();

        TextView currentLabel = new TextView(context);
        currentLabel.setTextColor(colorAccent);
        currentLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_TEXT_SIZE_SP);
        currentLabel.setGravity(Gravity.CENTER_HORIZONTAL);
        currentLabel.setText(formatSliderLabel(initialSliderDp, savedDp < 0));

        SeekBar seekBar = new SeekBar(context);
        seekBar.setMax(MAX_BLUR_DP);
        seekBar.setProgress(initialSliderDp);
        seekBar.setProgressTintList(ColorStateList.valueOf(colorAccent));
        seekBar.setThumbTintList(ColorStateList.valueOf(colorAccent));

        LinearLayout seekCenter = new LinearLayout(context);
        seekCenter.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        labelParams.topMargin = Dim.dp8;
        labelParams.bottomMargin = Dim.dp8;
        seekCenter.addView(currentLabel, labelParams);
        seekCenter.addView(
                seekBar,
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        LinearLayout seekRow = new LinearLayout(context);
        seekRow.setOrientation(LinearLayout.HORIZONTAL);
        seekRow.setGravity(Gravity.BOTTOM);

        TextView minLabel = new TextView(context);
        minLabel.setText("0 dp");
        minLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, BOUND_TEXT_SIZE_SP);
        seekRow.addView(minLabel, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        LinearLayout.LayoutParams centerParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        );
        centerParams.setMarginStart(Dim.dp8);
        centerParams.setMarginEnd(Dim.dp8);
        seekRow.addView(seekCenter, centerParams);

        TextView maxLabel = new TextView(context);
        maxLabel.setText(MAX_BLUR_DP + " dp");
        maxLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, BOUND_TEXT_SIZE_SP);
        seekRow.addView(maxLabel, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextView hint = new TextView(context);
        hint.setTextColor(fg);
        hint.setAlpha(HINT_ALPHA);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, HINT_TEXT_SIZE_SP);
        hint.setText("0 dp disables blur for clear glass. Higher values increase frosted glass blur strength.");
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        hintParams.topMargin = Dim.dp10;

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, Dim.dp8, 0, Dim.dp8);
        container.addView(seekRow, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        container.addView(hint, hintParams);

        boolean[] userMovedSlider = {savedDp >= 0};
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    userMovedSlider[0] = true;
                }
                currentLabel.setText(formatSliderLabel(progress, !userMovedSlider[0]));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });

        CharSequence title = getTitle();
        new CustomDialog.Builder(context)
                .setTitle(title != null ? title.toString() : "Glass blur strength")
                .addContent(container)
                .setOkButton(() -> {
                    final int chosenBlur = userMovedSlider[0] ? seekBar.getProgress() : savedDp;
                    YouTubeAddonSettings.GLASS_BLUR_DP.save(chosenBlur);
                    updateFromSetting();
                })
                .setCancelButton()
                .setNeutralButton("Reset", () -> {
                    userMovedSlider[0] = false;
                    seekBar.setProgress(detectedDefaultDp);
                    currentLabel.setText(formatSliderLabel(detectedDefaultDp, true));
                    YouTubeAddonSettings.GLASS_BLUR_DP.save(APP_DEFAULT_BLUR);
                    updateFromSetting();
                })
                .keepOpenOnNeutralClick()
                .show();
    }

    private static String formatSliderLabel(int dp, boolean isDefault) {
        if (isDefault) {
            return "App default (~" + dp + " dp)";
        }
        if (dp == 0) {
            return "0 dp (Off - clear glass)";
        }
        return dp + " dp";
    }

    private static int clamp(int value) {
        return Math.max(MIN_BLUR_DP, Math.min(MAX_BLUR_DP, value));
    }
}
