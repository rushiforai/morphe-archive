/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.preference.SwitchPreference;
import android.util.AttributeSet;

import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.youtube.patches.ghostplay.GhostExternalLinks;

/**
 * Switch that lists the Ghost mode share target in the share menu of the system, or removes it.
 * The share menu has its entry only while this is on.
 */
@SuppressWarnings({"unused", "deprecation"})
public class GhostShareLinksPreference extends SwitchPreference {

    public GhostShareLinksPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public GhostShareLinksPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public GhostShareLinksPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GhostShareLinksPreference(Context context) {
        super(context);
    }

    @Override
    protected void onAttachedToActivity() {
        super.onAttachedToActivity();
        if (RuntimeClient.isMounted(getContext())) {
            setSummary(str("morphe_ghost_play_external_links_share_mounted_summary"));
        }
    }

    @Override
    protected boolean persistBoolean(boolean value) {
        boolean persisted = super.persistBoolean(value);
        GhostExternalLinks.setShareTargetEnabled(getContext(), value);
        return persisted;
    }
}
