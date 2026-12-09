package app.morphe.extension.youtube.patches.fullscreen;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.preference.TitledPreferenceCategory;
import app.morphe.extension.shared.theme.ThemeUtils;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;

/**
 * Merges the "Glass navigation bar blur" controls seamlessly INSIDE official Morphe's
 * "Glass navigation bar" submenu (Navigation -> Glass navigation bar).
 *
 * Uses both patch-time XML placement and runtime PreferenceScreen relocation so the
 * blur toggle, blur strength slider, and clean-edge switch always live right alongside
 * the official Glass navigation bar opacity/rim/light preferences rather than floating
 * randomly in the root screen.
 */
@SuppressWarnings({"unused", "deprecation"})
public class YouTubeGlassBlurPreference extends Preference {

    private static final int MAX_BLUR_DP = 60;
    private static final String CATEGORY_KEY = "morphe_yt_glass_blur_category";
    private static final String ENABLED_KEY = "morphe_yt_glass_blur_enabled_ui";
    private static final String SLIDER_KEY = "morphe_yt_glass_blur_radius_ui";
    private static final String SHADOW_KEY = "morphe_yt_glass_hide_shadow_ui";

    private boolean merged = false;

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
        setTitle("Glass navigation bar blur");
    }

    @Override
    protected void onAttachedToActivity() {
        super.onAttachedToActivity();
        if (merged) return;
        merged = true;

        try {
            Context ctx = getContext();
            PreferenceManager pm = getPreferenceManager();
            if (ctx == null || pm == null) return;

            YouTubeGlassBlurHelper.ensureGlassBlurPrefLoaded(ctx);

            PreferenceGroup rootGroup = YouTubeAddonPreference.resolveRootPreferenceScreen(pm);
            PreferenceGroup currentParent = resolveParentGroup(rootGroup);
            if (currentParent == null) return;

            PreferenceGroup targetGroup = resolveGlassSubmenu(rootGroup, currentParent);
            if (targetGroup.findPreference(SLIDER_KEY) == null) {
                populateGlassBlurControls(ctx, targetGroup);
            }

            new Handler(Looper.getMainLooper()).postAtFrontOfQueue(() -> {
                try {
                    currentParent.removePreference(this);
                } catch (Exception ex) {
                    Logger.printException(() -> "YouTubeGlassBlurPreference remove placeholder failure", ex);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "YouTubeGlassBlurPreference.onAttachedToActivity failure", ex);
        }
    }

    /**
     * Locates official Morphe's "Glass navigation bar" PreferenceScreen anywhere in the
     * Morphe settings tree (by key, by title, or by finding the group containing official
     * glass navigation bar opacity/rim/light preferences).
     */
    private PreferenceGroup resolveGlassSubmenu(
            @Nullable PreferenceGroup root,
            PreferenceGroup fallback
    ) {
        if (root == null) return fallback;

        // 1. Exact PreferenceScreen whose key or title identifies the Glass navigation bar submenu
        PreferenceGroup glassScreen = findGlassScreenRecursive(root);
        if (glassScreen != null) {
            return glassScreen;
        }

        // 2. Group that directly contains official glass nav bar child controls (opacity/rim/tint)
        PreferenceGroup glassChildOwner = findOwnerOfOfficialGlassChild(root);
        if (glassChildOwner != null) {
            return glassChildOwner;
        }

        // 3. Fallback to Navigation submenu if official Glass navigation bar patch isn't installed
        PreferenceGroup navScreen = findNavigationScreenRecursive(root);
        if (navScreen != null) {
            return navScreen;
        }

        return fallback;
    }

    @Nullable
    private PreferenceGroup findGlassScreenRecursive(PreferenceGroup group) {
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (child == this) continue;
            if (child instanceof PreferenceScreen screen) {
                String key = screen.getKey() != null ? screen.getKey().toLowerCase(Locale.US) : "";
                String title = screen.getTitle() != null ? screen.getTitle().toString().trim().toLowerCase(Locale.US) : "";
                boolean keyMatch = key.contains("glass") && (key.contains("nav") || key.contains("bar") || key.contains("screen"));
                boolean titleMatch = title.contains("glass") && (title.contains("nav") || title.contains("bar"));
                if (keyMatch || titleMatch) {
                    return screen;
                }
                PreferenceGroup deeper = findGlassScreenRecursive(screen);
                if (deeper != null) return deeper;
            } else if (child instanceof PreferenceGroup childGroup) {
                PreferenceGroup deeper = findGlassScreenRecursive(childGroup);
                if (deeper != null) return deeper;
            }
        }
        return null;
    }

    @Nullable
    private PreferenceGroup findOwnerOfOfficialGlassChild(PreferenceGroup group) {
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (child == this) continue;
            String key = child.getKey() != null ? child.getKey().toLowerCase(Locale.US) : "";
            if (!key.startsWith("morphe_yt_glass_")
                    && key.contains("glass")
                    && (key.contains("opacity") || key.contains("rim") || key.contains("tint")
                            || key.contains("light") || key.contains("blur") || key.contains("shadow"))) {
                return group;
            }
            if (child instanceof PreferenceGroup childGroup) {
                PreferenceGroup deeper = findOwnerOfOfficialGlassChild(childGroup);
                if (deeper != null) return deeper;
            }
        }
        return null;
    }

    @Nullable
    private PreferenceGroup findNavigationScreenRecursive(PreferenceGroup group) {
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (child instanceof PreferenceScreen screen) {
                String key = screen.getKey() != null ? screen.getKey().toLowerCase(Locale.US) : "";
                String title = screen.getTitle() != null ? screen.getTitle().toString().trim().toLowerCase(Locale.US) : "";
                if (key.startsWith("morphe_navigation_screen") || key.startsWith("morphe_nav_bar_screen")
                        || title.equals("navigation") || title.equals("navigation bar")) {
                    return screen;
                }
                PreferenceGroup deeper = findNavigationScreenRecursive(screen);
                if (deeper != null) return deeper;
            }
        }
        return null;
    }

    private void populateGlassBlurControls(Context ctx, PreferenceGroup targetGroup) {
        PreferenceCategory cat = new TitledPreferenceCategory(ctx);
        cat.setKey(CATEGORY_KEY);
        cat.setTitle("Blur & edge customization");
        targetGroup.addPreference(cat);

        SwitchPreference enableSwitch = new SwitchPreference(ctx);
        enableSwitch.setKey(ENABLED_KEY);
        enableSwitch.setPersistent(false);
        enableSwitch.setTitle("Customize glass blur & edge");
        enableSwitch.setSummary("Override the frosted blur strength and capsule shadow on the glass navigation bar");
        enableSwitch.setChecked(YouTubeAddonSettings.GLASS_BLUR_ENABLED.get());
        cat.addPreference(enableSwitch);

        Preference blurSliderPref = new Preference(ctx);
        blurSliderPref.setKey(SLIDER_KEY);
        blurSliderPref.setPersistent(false);
        blurSliderPref.setTitle("Blur strength");
        syncBlurSummary(ctx, blurSliderPref);
        blurSliderPref.setOnPreferenceClickListener(p -> {
            showBlurSliderDialog(ctx, blurSliderPref);
            return true;
        });
        cat.addPreference(blurSliderPref);

        SwitchPreference hideShadowSwitch = new SwitchPreference(ctx);
        hideShadowSwitch.setKey(SHADOW_KEY);
        hideShadowSwitch.setPersistent(false);
        hideShadowSwitch.setTitle("Hide capsule shadow & hair-like edge");
        hideShadowSwitch.setSummary("Remove the stacked dark shadow border around the glass navigation bar");
        hideShadowSwitch.setChecked(YouTubeFullscreenFilter.isHideGlassShadow(ctx));
        hideShadowSwitch.setOnPreferenceChangeListener((pref, newValue) -> {
            boolean hide = Boolean.TRUE.equals(newValue);
            YouTubeFullscreenFilter.setGlassAppearance(ctx, YouTubeFullscreenFilter.getGlassBlurDp(ctx), hide);
            return true;
        });
        cat.addPreference(hideShadowSwitch);

        Runnable syncEnabled = () -> {
            boolean enabled = YouTubeAddonSettings.GLASS_BLUR_ENABLED.get();
            blurSliderPref.setEnabled(enabled);
            hideShadowSwitch.setEnabled(enabled);
        };
        enableSwitch.setOnPreferenceChangeListener((pref, newValue) -> {
            boolean checked = Boolean.TRUE.equals(newValue);
            YouTubeAddonSettings.GLASS_BLUR_ENABLED.save(checked);
            YouTubeGlassBlurHelper.refreshFromSettings();
            syncEnabled.run();
            return true;
        });
        syncEnabled.run();
    }

    private static void syncBlurSummary(Context ctx, Preference blurSliderPref) {
        int blurDp = YouTubeFullscreenFilter.getGlassBlurDp(ctx);
        if (blurDp < 0) {
            blurSliderPref.setSummary("App default (~" + YouTubeFullscreenFilter.getDetectedDefaultBlurDp(ctx) + " dp)");
        } else if (blurDp == 0) {
            blurSliderPref.setSummary("0 dp (Off - clear glass)");
        } else {
            blurSliderPref.setSummary(blurDp + " dp");
        }
    }

    private static void showBlurSliderDialog(Context ctx, Preference blurSliderPref) {
        int savedDp = YouTubeFullscreenFilter.getGlassBlurDp(ctx);
        boolean savedHideShadow = YouTubeFullscreenFilter.isHideGlassShadow(ctx);
        int initialSliderDp = savedDp >= 0
                ? clamp(savedDp, 0, MAX_BLUR_DP)
                : clamp(YouTubeFullscreenFilter.getDetectedDefaultBlurDp(ctx), 0, MAX_BLUR_DP);

        int fg = ThemeUtils.getAppForegroundColor();

        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(Dim.dp8, Dim.dp8, Dim.dp8, Dim.dp4);

        TextView valueLabel = new TextView(ctx);
        valueLabel.setTextColor(fg);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        valueLabel.setGravity(Gravity.CENTER_HORIZONTAL);
        valueLabel.setText(formatSliderLabel(initialSliderDp, savedDp < 0));
        container.addView(valueLabel);

        SeekBar seekBar = new SeekBar(ctx);
        seekBar.setMax(MAX_BLUR_DP);
        seekBar.setProgress(initialSliderDp);
        LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        sbLp.topMargin = Dim.dp10;
        sbLp.bottomMargin = Dim.dp8;
        seekBar.setLayoutParams(sbLp);
        container.addView(seekBar);

        TextView hint = new TextView(ctx);
        hint.setTextColor(fg);
        hint.setAlpha(0.72f);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        hint.setText("0 dp disables blur for clear glass. Higher values increase frosted glass blur strength.");
        container.addView(hint);

        boolean[] userMovedSlider = {savedDp >= 0};
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    userMovedSlider[0] = true;
                }
                valueLabel.setText(formatSliderLabel(progress, !userMovedSlider[0]));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }
        });

        try {
            new CustomDialog.Builder(ctx)
                    .setTitle("Glass navigation bar blur")
                    .addContent(container)
                    .setOkButton(() -> {
                        int chosenBlur = userMovedSlider[0] ? seekBar.getProgress() : savedDp;
                        YouTubeFullscreenFilter.setGlassAppearance(ctx, chosenBlur, savedHideShadow);
                        syncBlurSummary(ctx, blurSliderPref);
                    })
                    .setCancelButton()
                    .setNeutralButton("Reset", () -> {
                        userMovedSlider[0] = false;
                        int defDp = clamp(YouTubeFullscreenFilter.getDetectedDefaultBlurDp(ctx), 0, MAX_BLUR_DP);
                        seekBar.setProgress(defDp);
                        valueLabel.setText(formatSliderLabel(defDp, true));
                        YouTubeFullscreenFilter.setGlassAppearance(ctx, -1, savedHideShadow);
                        syncBlurSummary(ctx, blurSliderPref);
                    })
                    .keepOpenOnNeutralClick()
                    .show();
        } catch (Exception ex) {
            Logger.printException(() -> "showBlurSliderDialog failure", ex);
        }
    }

    @Nullable
    private PreferenceGroup resolveParentGroup(@Nullable PreferenceGroup rootGroup) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PreferenceGroup p = getParent();
            if (p != null) return p;
        }
        if (rootGroup != null) {
            return YouTubeAddonPreference.findParentRecursive(rootGroup, this);
        }
        return null;
    }

    private static String formatSliderLabel(int dp, boolean isDefault) {
        if (isDefault) {
            return "App default (~" + dp + " dp)";
        }
        if (dp == 0) {
            return "Blur radius: 0 dp (Off)";
        }
        return "Blur radius: " + dp + " dp";
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
