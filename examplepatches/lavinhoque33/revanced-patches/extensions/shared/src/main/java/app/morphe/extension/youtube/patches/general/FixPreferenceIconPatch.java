/*
 * Copyright (C) 2026 anddea
 * https://github.com/anddea/revanced-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to Morphe contributions.
 * Modified by lavinhoque33, 2026-11-30
 */

package app.morphe.extension.youtube.patches.general;

import static app.morphe.extension.youtube.utils.ExtendedUtils.isSpoofingToLessThan;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.settings.icons.SettingsIconStyle;
import app.morphe.extension.youtube.settings.icons.SettingsIcons;

@SuppressWarnings({"deprecation", "unused"})
public class FixPreferenceIconPatch {
    private static final boolean REMOVE_BROKEN_PREFERENCE_ICON =
            Settings.RESTORE_OLD_SETTINGS_MENUS.get() || isSpoofingToLessThan("19.35.36");

    /**
     * Keys of the preferences of the settings of the app that have an icon of the 'Visual preferences icons' patch.
     */
    private static final String[] PREFERENCE_ICON_KEYS = {
            "parent_tools_key",
            "general_key",
            "account_switcher_key",
            "time_management_key",
            "data_saving_settings_key",
            "auto_play_key",
            "playback_key",
            "video_quality_settings_key",
            "offline_key",
            "pair_with_tv_key",
            "history_key",
            "your_data_key",
            "privacy_key",
            "premium_early_access_browse_page_key",
            "subscription_product_setting_key",
            "billing_and_payment_key",
            "notification_key",
            "connected_accounts_browse_page_key",
            "live_chat_key",
            "captions_key",
            "accessibility_settings_key",
            "about_key",
    };

    private static final int STOCK_ICON_SIZE_DIP = 24;
    private static final int STOCK_ICON_INSET_DIP = 18;

    private static Map<String, String> preferenceIconMap;

    /**
     * Injection point.
     */
    public static boolean removePreferenceIcon() {
        return REMOVE_BROKEN_PREFERENCE_ICON;
    }

    /**
     * Returns the icon for the RVX settings entry of the AndroidX settings screen: the selected branding icon,
     * or else the icon of the selected style, or 0 for the icon the entry has.
     */
    public static int getRvxSettingsIconResourceIdentifier() {
        int brandingIcon = getBrandingIconResourceIdentifier();
        return brandingIcon != 0 ? brandingIcon : SettingsIcons.getRvxEntryIconIdentifier(false);
    }

    /** The same for the Cairo layout of the entry, which has a smaller icon. */
    private static int getRvxSettingsCairoIconResourceIdentifier() {
        int brandingIcon = getBrandingIconResourceIdentifier();
        return brandingIcon != 0 ? brandingIcon : SettingsIcons.getRvxEntryIconIdentifier(true);
    }

    private static int getBrandingIconResourceIdentifier() {
        if (!SharedYouTubeSettings.CUSTOM_BRANDING_APPLY_TO_RVX_SETTINGS.get()) {
            return 0;
        }

        // The YouTube icon style owns the icon of the entry, branding must not replace the magic wand.
        if (Settings.SETTINGS_ICON_STYLE.get() == SettingsIconStyle.YOUTUBE) {
            return 0;
        }

        String selectedIcon = SharedYouTubeSettings.CUSTOM_BRANDING_ICON.get();
        if (selectedIcon.isEmpty()) {
            selectedIcon = "original";
        }
        return ResourceUtils.getDrawableIdentifier("morphe_rvx_settings_icon_" + selectedIcon);
    }

    /**
     * Cairo renders the RVX icon in a custom layout instead of the AndroidX Preference icon.
     * Intercepting the framework ImageView source keeps that layout dynamic without referencing
     * YouTube's obfuscated preference methods.
     */
    @SuppressLint("AppCompatCustomView")
    public static final class RvxSettingsIconView extends ImageView {
        public RvxSettingsIconView(Context context) {
            super(context);
        }

        public RvxSettingsIconView(Context context, AttributeSet attrs) {
            super(context, attrs);
        }

        public RvxSettingsIconView(Context context, AttributeSet attrs, int defStyleAttr) {
            super(context, attrs, defStyleAttr);
        }

        // The layout has the size of the regular icons, the stock size has the icon of the app's own settings.
        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();

            try {
                applyStockSize();
            } catch (Exception ex) {
                Logger.printException(() -> "applyStockSize failure", ex);
            }
        }

        private void applyStockSize() {
            if (!Settings.SETTINGS_ICON_STYLE.get().stockSize) return;

            if (!(getLayoutParams() instanceof LinearLayout.LayoutParams params)
                    || !(getParent() instanceof View row)) {
                return;
            }

            int size = dimensionPixelSize(STOCK_ICON_SIZE_DIP);
            int inset = dimensionPixelSize(STOCK_ICON_INSET_DIP);

            params.width = size;
            params.height = size;
            params.leftMargin = 0;
            params.rightMargin = inset;
            setLayoutParams(params);
            setClipToOutline(false);

            row.setPadding(inset, row.getPaddingTop(), row.getPaddingRight(), row.getPaddingBottom());
        }

        // The size a layout gets for a dimension.
        private int dimensionPixelSize(int dip) {
            return Math.round(dip * getResources().getDisplayMetrics().density);
        }

        @Override
        public void setImageResource(int resourceId) {
            int selectedResource = getRvxSettingsCairoIconResourceIdentifier();
            super.setImageResource(selectedResource == 0 ? resourceId : selectedResource);
        }

        @Override
        public void setImageDrawable(Drawable drawable) {
            int selectedResource = getRvxSettingsCairoIconResourceIdentifier();
            super.setImageDrawable(selectedResource == 0
                    ? drawable
                    : getContext().getDrawable(selectedResource));
        }
    }

    private static Map<String, String> getPreferenceIconMap() {
        if (preferenceIconMap != null) {
            return preferenceIconMap;
        }

        Map<String, String> map = new HashMap<>();
        for (String key : PREFERENCE_ICON_KEYS) {
            map.put(key, key);

            int stringIdentifier = ResourceUtils.getStringIdentifier(key);
            if (stringIdentifier != 0) {
                map.put(ResourceUtils.getResources().getString(stringIdentifier), key);
            }
        }

        preferenceIconMap = map;
        return preferenceIconMap;
    }

    /**
     * Injection point.
     */
    public static int getPreferenceIconResourceIdentifier(String preferenceKey) {
        if (!removePreferenceIcon() || preferenceKey == null) {
            return 0;
        }

        String iconKey = getPreferenceIconMap().get(preferenceKey);
        if (iconKey == null) {
            return 0;
        }

        return SettingsIcons.getIconIdentifier(iconKey);
    }
}
