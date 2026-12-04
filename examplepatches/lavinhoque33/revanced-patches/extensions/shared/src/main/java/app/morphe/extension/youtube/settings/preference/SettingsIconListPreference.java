/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-03.
 */

package app.morphe.extension.youtube.settings.preference;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.settings.preference.IconListPreference;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.settings.icons.RvxSettingsIcon;
import app.morphe.extension.youtube.settings.icons.SettingsIconStyle;
import app.morphe.extension.youtube.settings.icons.SettingsIcons;

/**
 * An {@link IconListPreference} for the two lists of the icons of the RVX settings, which previews every choice
 * the way the app icon picker previews each icon:
 * <ul>
 *     <li>RVX settings menu icon: the icon the choice puts on the RVX entry of the settings of the app.</li>
 *     <li>Settings icon style: a settings icon, drawn in the style of the choice.</li>
 * </ul>
 * A preview is the icon at the size it has in the settings, in the color of the text of the current theme,
 * on the same tile as the other previews. A choice whose icon the app does not have is listed without a preview.
 */
@SuppressWarnings({"unused", "deprecation"})
public class SettingsIconListPreference extends IconListPreference {

    /**
     * The settings icon that every style is shown with, which is the gear of the settings in the YouTube style.
     */
    private static final String STYLE_SAMPLE_KEY = "general_key";

    /** Previews by icon and the theme colors they were drawn with, so reopening the dialog is cheap. */
    private final Map<String, Drawable> previews = new HashMap<>();

    public SettingsIconListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public SettingsIconListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public SettingsIconListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SettingsIconListPreference(Context context) {
        super(context);
    }

    @Override
    protected void showDialog(Bundle state) {
        // The icons depend on the icon style and the icon of the entry, which can change between two dialogs.
        discardIconDrawables();
        super.showDialog(state);
    }

    @NonNull
    @Override
    protected Drawable[] resolveIconDrawables() {
        CharSequence[] values = getEntryValues();
        if (values == null) {
            return new Drawable[0];
        }

        Context context = getContext();
        Drawable[] drawables = new Drawable[values.length];
        for (int i = 0, length = values.length; i < length; i++) {
            final String choice = values[i].toString();
            try {
                drawables[i] = getPreview(context, choice);
            } catch (Exception ex) {
                Logger.printException(() -> "Could not build settings icon preview of: " + choice, ex);
            }
        }

        return drawables;
    }

    /**
     * @return The preview of a choice, or null if the app has no icon for it.
     */
    @Nullable
    private Drawable getPreview(Context context, String choice) {
        int identifier = getIconIdentifier(choice);
        if (identifier == 0) {
            Logger.printDebug(() -> "No settings icon in the app for: " + choice);
            return null;
        }

        boolean tinted = !keepsOwnColors(choice);
        int background = BaseThemeUtils.getAppBackgroundColor();
        int foreground = BaseThemeUtils.getAppForegroundColor();
        String cacheKey = identifier + "|" + tinted + '|' + background + '|' + foreground;

        Drawable preview = previews.get(cacheKey);
        if (preview == null) {
            preview = renderPreview(context, identifier, tinted ? foreground : null);
            if (preview != null) {
                previews.put(cacheKey, preview);
            }
        }

        return preview;
    }

    /**
     * @param choice A value of the list.
     * @return The icon the choice shows, or 0 if the app has none.
     */
    protected int getIconIdentifier(@NonNull String choice) {
        if (isMenuIconList()) {
            return SettingsIcons.getRvxEntryIconPreviewIdentifier(RvxSettingsIcon.valueOf(choice));
        }

        return SettingsIcons.getIconIdentifier(STYLE_SAMPLE_KEY, SettingsIconStyle.valueOf(choice));
    }

    /**
     * @param choice A value of the list.
     * @return Whether the icon of the choice has colors of its own, which the color of the text must not replace.
     */
    protected boolean keepsOwnColors(@NonNull String choice) {
        return isMenuIconList() && RvxSettingsIcon.valueOf(choice).hasOwnColors;
    }

    private boolean isMenuIconList() {
        return Settings.SETTINGS_MENU_ICON.key.equals(getKey());
    }

    /**
     * @param tint The color of the icon, or null to keep its own colors.
     * @return The preview tile with the icon, or null if the icon cannot be loaded.
     */
    @Nullable
    private Drawable renderPreview(Context context, int identifier, @Nullable Integer tint) {
        Drawable loaded = loadIcon(context, identifier);
        if (loaded == null) {
            return null;
        }

        Drawable icon = tint == null ? loaded : withTint(loaded, tint);
        return renderPreviewTile(context, (canvas, tileSize) -> {
            icon.setBounds(fitIcon(tileSize, icon.getIntrinsicWidth(), icon.getIntrinsicHeight()));
            icon.draw(canvas);
        });
    }

    /**
     * @return The drawable of an icon of the app, or null if it has none.
     */
    @Nullable
    protected Drawable loadIcon(@NonNull Context context, int identifier) {
        return context.getDrawable(identifier);
    }

    /** A copy of the icon in a color, so the tint does not reach the icons that the settings are drawing. */
    private static Drawable withTint(Drawable icon, int tint) {
        Drawable copy = icon.mutate();
        copy.setTint(tint);
        return copy;
    }

    /**
     * Places an icon in the middle of the tile at the size it has in the settings, which is smaller than the
     * tile for the icons of the stock size. An icon that does not fit is scaled down to the tile.
     *
     * @param iconWidth  The width of the icon, or a value of 0 or less if it has none.
     * @param iconHeight The height of the icon, or a value of 0 or less if it has none.
     * @return The bounds of the icon in the tile. An icon without a size fills the tile.
     */
    static Rect fitIcon(int tileSize, int iconWidth, int iconHeight) {
        if (iconWidth <= 0 || iconHeight <= 0) {
            return new Rect(0, 0, tileSize, tileSize);
        }

        float scale = Math.min(1f, Math.min((float) tileSize / iconWidth, (float) tileSize / iconHeight));
        int width = Math.round(iconWidth * scale);
        int height = Math.round(iconHeight * scale);
        int left = (tileSize - width) / 2;
        int top = (tileSize - height) / 2;

        return new Rect(left, top, left + width, top + height);
    }
}
