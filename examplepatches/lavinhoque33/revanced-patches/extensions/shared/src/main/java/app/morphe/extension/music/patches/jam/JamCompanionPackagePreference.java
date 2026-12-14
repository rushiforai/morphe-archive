/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3014
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.jam;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.preference.Preference;
import android.util.AttributeSet;

/** Player-settings entry for selecting the approved local Jam Layer package. */
@SuppressWarnings({"deprecation", "unused"})
public final class JamCompanionPackagePreference extends Preference {

    public JamCompanionPackagePreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setPersistent(false);
        if (JamUI.usesRuntime(context)) {
            setSummary(str("morphe_music_jam_root_official_layer"));
            setEnabled(false);
        }
    }

    @Override
    protected void onClick() {
        JamUI.configureCompanion(getContext());
    }
}
