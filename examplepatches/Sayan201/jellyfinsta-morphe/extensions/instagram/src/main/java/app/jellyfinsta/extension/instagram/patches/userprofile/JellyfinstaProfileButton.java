/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.userprofile;

import android.view.ViewGroup;

import app.jellyfinsta.extension.instagram.constants.UI;
import app.jellyfinsta.extension.instagram.entity.ProfileInfo;
import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class JellyfinstaProfileButton {
    private JellyfinstaProfileButton() {}

    public static void addButton(ViewGroup viewGroup, Object object) {
        try {
            ProfileInfo profileInfo = new ProfileInfo(object);
            if (profileInfo.isSelfProfile()) {
                UI.jellyfinstaSettingsButton(viewGroup);
            }
        } catch (Exception e) {
            Logger.printException(() -> "Failed to add Jellyfinsta settings button", e);
        }
    }
}
