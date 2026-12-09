/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings.preference.widgets;

import android.content.Context;
import android.preference.Preference;
import android.view.View;
import android.view.ViewGroup;

import app.jellyfinsta.extension.instagram.constants.Constants;
import app.jellyfinsta.extension.instagram.constants.UI;
import app.jellyfinsta.extension.instagram.settings.ActivityHook;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

public class ButtonPref extends Preference {
    private final Context context;

    public ButtonPref(Context context) {
        super(context);
        this.context = context;
        setOnPreferenceClickListener(preference -> {
            try {
                String key = getKey();
                if (Constants.FRAGMENT_ABOUT.equals(key)) {
                    ActivityHook.startSettingsScreen(Constants.FRAGMENT_ABOUT, "jellyfinsta_category_about");
                }
            } catch (Exception e) {
                Utils.showToastShort(e.getMessage());
                Logger.printException(() -> "Preference button click failure", e);
            }
            return true;
        });
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        return InstagramPreferenceStyle.createPreferenceView(
                context,
                InstagramPreferenceStyle.TRAILING_CHEVRON,
                iconResourceNameForKey(getKey())
        );
    }

    @Override
    protected void onBindView(View view) {
        String key = getKey();
        InstagramPreferenceStyle.bindText(this, view);
        InstagramPreferenceStyle.bindIcon(view, iconResourceNameForKey(key));
        InstagramPreferenceStyle.setTrailingVisible(view, Constants.FRAGMENT_ABOUT.equals(key));
        InstagramPreferenceStyle.setPressedHighlightEnabled(view, false);
    }

    public static String iconResourceNameForKey(String key) {
        if (Constants.FRAGMENT_ABOUT.equals(key)) {
            return UI.DRAWABLE_DEBUG_ICON;
        }
        return null;
    }
}
