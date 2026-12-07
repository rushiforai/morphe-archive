package app.morphe.extension.ghome.settings;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.preference.SwitchPreference;
import android.view.View;
import android.widget.Switch;

/** A switch preference in Google Home's blue: the theme's default is hard to see when on. */
@SuppressWarnings("deprecation")
final class ColoredSwitch extends SwitchPreference {
    private static final int[][] STATES = {{android.R.attr.state_checked}, {}};

    ColoredSwitch(Context context) {
        super(context);
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        View widget = view.findViewById(android.R.id.switch_widget);
        if (!(widget instanceof Switch)) return;
        boolean dark = (getContext().getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        Switch toggle = (Switch) widget;
        toggle.setThumbTintList(new ColorStateList(STATES, dark
                ? new int[]{0xFF2979FF, 0xFF938F99}
                : new int[]{0xFF1A73E8, 0xFF79747E}));
        toggle.setTrackTintList(new ColorStateList(STATES, dark
                ? new int[]{0x802979FF, 0xFF36343B}
                : new int[]{0x801A73E8, 0xFFE6E0E9}));
    }
}
