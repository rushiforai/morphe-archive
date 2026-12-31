// SPDX-License-Identifier: GPL-3.0-or-later
package app.mypatches.extension.x.settings;

import android.content.Context;
import android.content.Intent;

import java.util.ArrayList;
import java.util.List;

import app.mypatches.extension.x.PopupClose;

/** The "My Patches" section, with one row, at the end of X's settings list. */
@SuppressWarnings("unused")
public final class SettingsRow {
    private static Context context;

    private SettingsRow() {
    }

    /** Injected at the start of X's Application.onCreate. */
    public static void init(Context application) {
        context = application;
        Setting.init(application);
        if (Setting.CLOSE_POPUP.isIncluded()) PopupClose.init(application);
    }

    /** Injected where X returns its list of settings sections. */
    public static List<Object> addSection(List<?> sections) {
        List<Object> result = new ArrayList<>(sections);
        result.add(createSection());
        return result;
    }

    /** Replaced by the patch: creates X's own section and row objects. */
    public static Object createSection() {
        throw new IllegalStateException("Settings patch not applied");
    }

    /** Opened by X when the row is tapped. */
    public static Intent createIntent() {
        return new Intent(context, SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }
}
