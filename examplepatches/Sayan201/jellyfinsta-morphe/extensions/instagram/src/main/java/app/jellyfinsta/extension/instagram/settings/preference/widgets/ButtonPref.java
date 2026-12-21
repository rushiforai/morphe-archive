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
                String titleKey = titleKeyForFragment(key);
                if (titleKey != null) {
                    ActivityHook.startSettingsScreen(key, titleKey);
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
        InstagramPreferenceStyle.setTrailingVisible(view, titleKeyForFragment(key) != null);
        InstagramPreferenceStyle.setPressedHighlightEnabled(view, false);
    }

    private static String titleKeyForFragment(String key) {
        if (Constants.FRAGMENT_NAVIGATION.equals(key)) return "jellyfinsta_category_navigation";
        if (Constants.FRAGMENT_VIDEO.equals(key)) return "jellyfinsta_category_video";
        if (Constants.FRAGMENT_REFRESH.equals(key)) return "jellyfinsta_category_refresh";
        if (Constants.FRAGMENT_MESSAGES.equals(key)) return "jellyfinsta_category_messages";
        if (Constants.FRAGMENT_ABOUT.equals(key)) return "jellyfinsta_category_about";
        return null;
    }

    public static String iconResourceNameForKey(String key) {
        if (Constants.FRAGMENT_ABOUT.equals(key)) {
            return UI.DRAWABLE_DEBUG_ICON;
        }
        return null;
    }
}
