/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6189
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.preference.SwitchPreference;
import android.util.AttributeSet;

import app.morphe.extension.shared.patches.GmsCoreSupport;

/**
 * Switch of 'Sign in to Google apps', disabled with a reason if the installed GmsCore cannot give out
 * tokens of other Google apps.
 */
@SuppressWarnings({"deprecation", "unused"})
public class GmsCoreRemoteAuthSwitchPreference extends SwitchPreference {

    /**
     * The installed GmsCore is not MicroG-RE, or is too old.
     */
    private static final boolean UNAVAILABLE = !GmsCoreSupport.isRemoteAuthSupported();

    {
        if (UNAVAILABLE) {
            // Show why remote auth is not available.
            super.setSummary(str("morphe_gms_core_remote_auth_not_available"));
            super.setEnabled(false);
        }
    }

    public GmsCoreRemoteAuthSwitchPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public GmsCoreRemoteAuthSwitchPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public GmsCoreRemoteAuthSwitchPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public GmsCoreRemoteAuthSwitchPreference(Context context) {
        super(context);
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (UNAVAILABLE) {
            return;
        }

        super.setEnabled(enabled);
    }

    @Override
    public void setSummary(CharSequence summary) {
        if (UNAVAILABLE) {
            return;
        }

        super.setSummary(summary);
    }
}
