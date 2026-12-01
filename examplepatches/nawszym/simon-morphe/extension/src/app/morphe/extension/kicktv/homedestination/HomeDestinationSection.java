package app.morphe.extension.kicktv.homedestination;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.kicktv.base.MorpheSection;
import app.morphe.extension.kicktv.base.SettingsUi;

/** DEFAULT HOME DESTINATION row in the settings dialog. */
public final class HomeDestinationSection implements MorpheSection {

    private static final String[] DESTINATIONS = {"Home", "Categories", "Live", "Following", "Settings"};

    @Override
    public String category() {
        return "Playback & Navigation";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        final SettingsUi.ChoiceRow[] row = new SettingsUi.ChoiceRow[1];
        row[0] = SettingsUi.choice(activity, container,
                "Start on this tab", "DEFAULT HOME DESTINATION",
                "Pick the tab KICK opens when it starts.",
                HomeDestinationPrefs.getHomeDestination(), () -> {
                    int next = (indexOf(HomeDestinationPrefs.getHomeDestination()) + 1) % DESTINATIONS.length;
                    HomeDestinationPrefs.setHomeDestination(DESTINATIONS[next]);
                    row[0].setValue(HomeDestinationPrefs.getHomeDestination());
                });
    }

    private static int indexOf(String destination) {
        for (int i = 0; i < DESTINATIONS.length; i++) {
            if (DESTINATIONS[i].equals(destination)) {
                return i;
            }
        }
        return 0;
    }
}
