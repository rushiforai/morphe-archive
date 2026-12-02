/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.settings.preference;

import android.content.Context;
import android.os.Build;
import android.view.View;

import app.czyeru.extension.tiktok.ghostmode.GhostMode;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.settings.Settings;

/** The switch stays usable when a hook fails, while its process-local warning stays visible. */
@SuppressWarnings("deprecation")
public final class GhostModePreference extends TogglePreference {
    private final Runnable changed = this::notifyChanged;

    public GhostModePreference(Context context) {
        super(context, "Ghost mode", "", Settings.GHOST_MODE);
    }

    @Override public CharSequence getSummary() {
        String text;
        switch (GhostMode.status()) {
            case OFF:
                text = "Off. TikTok can report views and typing.";
                break;
            case PAUSED:
                text = "Hushfeed is paused. Ghost mode isn't active.";
                break;
            case PROBLEM:
                text = "Problem detected. Story views may still be reported. Check Ghost mode diagnostics. The warning stays until TikTok restarts.";
                break;
            case BLOCKED:
                text = "Hushfeed blocked TikTok's reports here. It hasn't confirmed that you "
                        + "stay off viewer lists.";
                break;
            default:
                text = "On. Hushfeed hasn't seen TikTok send any reports since it started.";
                break;
        }
        return L10n.t(getContext(), text);
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        GhostMode.observe(changed);
        if (Build.VERSION.SDK_INT >= 30) {
            view.setStateDescription(GhostMode.status() == GhostMode.Status.PROBLEM
                    ? L10n.t(getContext(), "Problem detected.") : null);
        }
    }
}
