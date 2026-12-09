/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.constants;

import static app.jellyfinsta.extension.instagram.utils.IgStr.str;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.ImageView;

import app.jellyfinsta.extension.instagram.entity.InstagramButton;
import app.jellyfinsta.extension.instagram.entity.InstagramButtonStyleEnum;
import app.jellyfinsta.extension.instagram.settings.ActivityHook;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

public final class UI {
    public static final String DRAWABLE_ARROW_BACK = "instagram_arrow_left_pano_outline_24";
    public static final String DRAWABLE_CHEVRON_RIGHT = "instagram_chevron_right_outline_16";
    public static final String DRAWABLE_CHEVRON_RIGHT_RTL = "instagram_chevron_right_outline_rtl_16";
    public static final String DRAWABLE_STACK_ICON = "fb_ic_changed_beliefs_outline_24";
    public static final String DRAWABLE_DEBUG_ICON = "instagram_app_instagram_pano_outline_24";

    private UI() {}

    public static int dp(Context context, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                context.getResources().getDisplayMetrics()
        ));
    }

    public static int getThemedColour(String attrName) {
        Context context = Utils.getContext();
        boolean dark = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int fallback = themedColourFallback(attrName, dark);
        TypedValue typedValue = new TypedValue();
        try {
            int attrId = ResourceUtils.getAttrIdentifier(attrName);
            boolean resolved = attrId != 0
                    && context.getTheme().resolveAttribute(attrId, typedValue, true);
            if (!resolved) return fallback;
            if (typedValue.resourceId != 0) return context.getColor(typedValue.resourceId);
            if (typedValue.type >= TypedValue.TYPE_FIRST_COLOR_INT
                    && typedValue.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return typedValue.data;
            }
            return fallback;
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static int themedColourFallback(String attrName, boolean dark) {
        if (attrName != null && attrName.contains("secondary_background")) {
            return dark ? 0xff262626 : 0xfff2f2f2;
        }
        if (attrName != null && attrName.contains("background")) {
            return dark ? Color.BLACK : Color.WHITE;
        }
        if (attrName != null && attrName.contains("separator")) {
            return dark ? 0xff363636 : 0xffdbdbdb;
        }
        if (attrName != null && attrName.contains("secondary_text")) {
            return dark ? 0xffb3b3b3 : 0xff737373;
        }
        return dark ? Color.WHITE : Color.BLACK;
    }

    public static int getBackgroundColor() {
        int primaryBackground = getThemedColour("igds_color_primary_background");
        return isDarkMode()
                ? ResourceUtils.getColor("igds_prism_black", primaryBackground)
                : primaryBackground;
    }

    public static boolean isDarkMode() {
        return Color.luminance(getThemedColour("igds_color_primary_background")) < 0.5;
    }

    public static void setThemedIcon(ImageView imageView, String drawableAttr) {
        setThemedIcon(imageView, drawableAttr, "igds_color_primary_icon");
    }

    public static void setThemedIcon(ImageView imageView, String drawableAttr, String colorAttr) {
        try {
            Drawable drawable = ResourceUtils.getDrawable(drawableAttr);
            imageView.setImageDrawable(drawable);
            imageView.setColorFilter(new PorterDuffColorFilter(
                    getThemedColour(colorAttr),
                    PorterDuff.Mode.SRC_ATOP
            ));
        } catch (Exception ex) {
            Logger.printException(() -> "Failed setThemedIcon: ", ex);
        }
    }

    public static void jellyfinstaSettingsButton(ViewGroup viewGroup) {
        Context context = viewGroup.getContext();
        InstagramButton button = new InstagramButton(context);
        button.setText(str("jellyfinsta_title_settings"));
        button.setStyle(InstagramButtonStyleEnum.SECONDARY);
        button.setOnClickListener(ActivityHook::startSettings);

        int marginPx = dp(context, 12);
        button.setMargins(marginPx, dp(context, 8), marginPx, dp(context, 8));
        viewGroup.addView(button.getIgdsButton());
    }
}
