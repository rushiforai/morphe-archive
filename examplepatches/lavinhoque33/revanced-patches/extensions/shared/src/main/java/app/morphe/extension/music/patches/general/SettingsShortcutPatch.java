/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavinhoque33, 2026-11-16.
 * Modified by lavinhoque33, 2026-11-30.
 * Modified by lavinhoque33, 2026-12-02.
 * Written by lavinhoque33, 2026-11-14.
 */

package app.morphe.extension.music.patches.general;

import android.content.Context;
import android.content.Intent;
import android.content.res.TypedArray;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;

@SuppressWarnings("unused")
public final class SettingsShortcutPatch {
    private SettingsShortcutPatch() {
    }

    /** Implemented by the theme class of the app, which knows the drawable of each icon type. */
    public interface IconResolver {
        /** The drawable of the icon type with the given name, as the app draws it right now, or 0 for none. */
        int rvxIconDrawableId(String iconTypeName);
    }

    private static final String BOLD_ICON = "revanced_toolbar_settings_shortcut_icon_bold";
    private static final String REGULAR_ICON = "revanced_toolbar_settings_shortcut_icon";

    private static volatile IconResolver iconResolver;

    /** Called when the app creates its theme class, which is long before it builds any toolbar. */
    public static void onIconResolverCreated(Object themeClass) {
        if (themeClass instanceof IconResolver) {
            iconResolver = (IconResolver) themeClass;
        }
    }

    /** Wrap only the avatar action view, leaving native menu items, listeners and ordering intact. */
    public static View addShortcut(View avatar) {
        if (!Settings.SETTINGS_SHORTCUT.get()) return avatar;

        Context context = avatar.getContext();
        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        actions.addView(createButton(context));
        actions.addView(avatar);
        return actions;
    }

    private static ImageButton createButton(Context context) {
        ImageButton button = new ImageButton(context);
        int touchSize = Math.round(48 * context.getResources().getDisplayMetrics().density);
        button.setLayoutParams(new LinearLayout.LayoutParams(touchSize, touchSize));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setImageDrawable(context.getDrawable(shortcutIconId(iconResolver,
                ResourceUtils.getDrawableIdentifier(BOLD_ICON), ResourceUtils.getDrawableIdentifier(REGULAR_ICON))));
        button.setContentDescription(context.getString(ResourceUtils.getStringIdentifier("settings")));
        button.setTooltipText(context.getString(ResourceUtils.getStringIdentifier("revanced_settings_shortcut_summary")));

        applyTheme(context, button);
        button.setOnClickListener(view -> openSettings(context, false));
        button.setOnLongClickListener(view -> {
            openSettings(context, true);
            return true;
        });
        button.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.addAction(new AccessibilityNodeInfo.AccessibilityAction(
                        AccessibilityNodeInfo.ACTION_LONG_CLICK,
                        context.getString(ResourceUtils.getStringIdentifier("revanced_settings_shortcut_long_click"))));
            }
        });
        return button;
    }

    /**
     * The icon of the shortcut. The bold icon exists only when the patch option for bold icons was chosen, so it wins.
     * Otherwise the shortcut draws the gear the app draws for its own settings icon type, which keeps the weight of
     * the icons beside it whatever icon style the app is showing. The regular icon is the last resort.
     */
    static int shortcutIconId(@Nullable IconResolver resolver, int boldIconId, int regularIconId) {
        if (boldIconId != 0) {
            return boldIconId;
        }

        int appIconId = appGearIconId(resolver);
        return appIconId != 0 ? appIconId : regularIconId;
    }

    private static int appGearIconId(@Nullable IconResolver resolver) {
        if (resolver == null) {
            return 0;
        }

        try {
            return resolver.rvxIconDrawableId("SETTINGS");
        } catch (Exception ex) {
            Logger.printException(() -> "Could not resolve the app gear icon", ex);
            return 0;
        }
    }

    private static void applyTheme(Context context, ImageButton button) {
        int[] attributes = {
                ResourceUtils.getAttrIdentifier("selectableItemBackgroundBorderless"),
                ResourceUtils.getAttrIdentifier("ytTextPrimary")
        };
        TypedArray theme = context.obtainStyledAttributes(attributes);
        try {
            button.setBackground(theme.getDrawable(0));
            button.setImageTintList(theme.getColorStateList(1));
        } finally {
            theme.recycle();
        }
    }

    /**
     * Opens the YouTube Music settings, or the RVX settings. The buttons of the toolbar and of the navigation bar
     * share this one way to open them.
     *
     * @param rvx If the RVX settings are opened, otherwise the YouTube Music settings.
     */
    public static void openSettings(Context context, boolean rvx) {
        Intent intent = new Intent().setClassName(context.getPackageName(), rvx
                ? "com.google.android.gms.common.api.GoogleApiActivity"
                : "com.google.android.apps.youtube.music.settings.SettingsCompatActivity");
        if (rvx) {
            intent.setData(Uri.parse("revanced_settings_intent"));
        } else {
            // SettingsCompatActivity does not select a root fragment on its own.
            // Use the same headers destination and extras as the native profile menu.
            intent.putExtra(":android:show_fragment",
                    "com.google.android.apps.youtube.music.settings.fragment.SettingsHeadersFragment");
            intent.putExtra(":android:no_headers", true);
        }

        context.startActivity(intent);
    }
}
