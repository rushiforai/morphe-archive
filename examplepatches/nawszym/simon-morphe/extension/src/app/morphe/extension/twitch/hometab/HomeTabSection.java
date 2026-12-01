package app.morphe.extension.twitch.hometab;

import android.app.Activity;
import android.widget.LinearLayout;

import app.morphe.extension.twitch.base.SimonSettingsSection;
import app.morphe.extension.twitch.base.SettingsUi;

/** DEFAULT HOME TAB rows in the settings dialog. */
public final class HomeTabSection implements SimonSettingsSection {

    private static final String[] TABS = {"Home", "Following", "Browse", "Search"};

    @Override
    public String category() {
        return "Playback & Navigation";
    }

    @Override
    public void addTo(final Activity activity, LinearLayout container) {
        HomeTabPrefs.init(activity);
        final SettingsUi.ChoiceRow[] tabHolder = new SettingsUi.ChoiceRow[1];
        final SettingsUi.ToggleRow[] stateHolder = new SettingsUi.ToggleRow[1];

        stateHolder[0] = SettingsUi.toggle(activity, container,
                "Open a chosen tab on start", "DEFAULT HOME TAB",
                "Twitch TV opens your preferred tab on every launch.",
                stateText(), HomeTabPrefs.isEnabled(), checked -> {
                    HomeTabPrefs.setEnabled(checked);
                    HomeTabInjector.setEnabled(checked);
                    stateHolder[0].setState(stateText());
                    tabHolder[0].setEnabled(checked);
                });

        tabHolder[0] = SettingsUi.choice(activity, container,
                "Start on this tab", "DEFAULT HOME TAB",
                "Home, Following, Browse or Search.",
                HomeTabPrefs.getHomeTab(), () -> {
                    int next = (indexOf(HomeTabPrefs.getHomeTab()) + 1) % TABS.length;
                    HomeTabPrefs.setHomeTab(TABS[next]);
                    HomeTabInjector.setTab(TABS[next]);
                    tabHolder[0].setValue(HomeTabPrefs.getHomeTab());
                    stateHolder[0].setState(stateText());
                });
        tabHolder[0].setEnabled(HomeTabPrefs.isEnabled());
    }

    private static int indexOf(String tab) {
        for (int i = 0; i < TABS.length; i++) {
            if (TABS[i].equals(tab)) {
                return i;
            }
        }
        return 0;
    }

    private static String stateText() {
        return HomeTabPrefs.isEnabled()
                ? "On: Twitch opens the " + HomeTabPrefs.getHomeTab() + " tab."
                : "Off: Twitch uses its stock start tab.";
    }
}
