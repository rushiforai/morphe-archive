package dev.ytmruskippper.skipper;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.AttributeSet;
import android.util.Log;

import app.morphe.extension.shared.Utils;

/**
 * A category that gives the screen it is in an icon, if the other Morphe screens have one.
 * <p>
 * Morphe has a preference file for each icon style, but adds the same add-on preferences to all of
 * them, so the style is only known here.
 */
@SuppressWarnings("deprecation")
public final class IconCategory extends PreferenceCategory {
    private static final String ICON = "ytm_ru_skip_screen";

    public IconCategory(Context context, AttributeSet attributes) {
        super(context, attributes);
    }

    /** Called before the settings are shown, once all of them were added. */
    @Override
    protected void onAttachedToActivity() {
        super.onAttachedToActivity();
        try {
            PreferenceGroup screen = getParent();
            if (screen == null || screen.getIcon() != null) return;
            PreferenceGroup root = screen;
            while (root.getParent() != null) root = root.getParent();
            Preference example = findScreenWithIcon(root);
            if (example == null) return;

            Context context = getContext();
            String name = Utils.appIsUsingBoldIcons() ? ICON + "_bold" : ICON;
            int icon = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
            if (icon == 0) return;
            screen.setLayoutResource(example.getLayoutResource());
            screen.setIcon(icon);
        } catch (RuntimeException | LinkageError error) {
            Log.w("YtmRuSkipper", "Could not add the settings icon", error);
        }
    }

    private static Preference findScreenWithIcon(PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (preference instanceof PreferenceScreen) {
                if (preference.getIcon() != null) return preference;
            } else if (preference instanceof PreferenceGroup) {
                Preference found = findScreenWithIcon((PreferenceGroup) preference);
                if (found != null) return found;
            }
        }
        return null;
    }
}
