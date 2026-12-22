/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.czyeru.extension.tiktok.settings.preference;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Typeface;
import android.preference.Preference;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.Locale;

@SuppressWarnings("deprecation")
public final class SettingsGroupPreference extends Preference {
    private final String label;

    public SettingsGroupPreference(Context context, String label) {
        super(context);
        this.label = label;
        setTitle(label);
        setPersistent(false);
        setSelectable(false);
    }

    @Override
    // The view is built in code; super would inflate the stock layout only to discard it.
    @SuppressLint("MissingSuperCall")
    protected View onCreateView(ViewGroup parent) {
        Context context = getContext();
        // TikTok's settings section header: 13sp semibold caps in the secondary colour, 16dp in,
        // 18dp above and 4dp below.
        TextView heading = SettingsUi.text(
                context,
                label.toUpperCase(Locale.ROOT),
                13,
                SettingsUi.textSecondary(),
                Typeface.NORMAL
        );
        heading.setTypeface(SettingsUi.hostFont(context, "Medium"));
        heading.setPadding(
                SettingsUi.dp(context, 16),
                SettingsUi.dp(context, 18),
                SettingsUi.dp(context, 16),
                SettingsUi.dp(context, 4)
        );
        heading.setBackgroundColor(SettingsUi.background());
        heading.setContentDescription(label + " section");
        return heading;
    }
}
