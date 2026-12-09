package semicoloncolonel.mobilestream.extension.weatherchannel;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * The Weather Channel: helpers for "Hide premium upsells".
 */
@SuppressWarnings("unused")
public final class PremiumUpsells {
    private static final String UPGRADE_TAB_ID = "Subscriptions";
    // The paywall's page key, as in the Upgrade tab's entry in the tab catalog.
    private static final String PAYWALL_PAGE = "pageKey=Subscriptions Page";

    private PremiumUpsells() {
    }

    private static boolean isUpgradeTab(Object tab) {
        if (tab == null) return false;
        try {
            Field field = tab.getClass().getDeclaredField("id");
            field.setAccessible(true);
            Object id = field.get(tab);
            return id instanceof Enum && UPGRADE_TAB_ID.equals(((Enum<?>) id).name());
        } catch (Throwable e) {
            return false;
        }
    }

    /** The navigation tabs without the Upgrade tab (LandingTabId.Subscriptions). */
    public static Iterable<?> withoutUpgradeTab(List<?> tabs) {
        List<Object> kept = new ArrayList<>(tabs.size());
        for (Object tab : tabs) {
            if (!isUpgradeTab(tab)) kept.add(tab);
        }
        return kept;
    }

    /** The initially selected index once the Upgrade tab is removed. */
    public static int selectedIndex(List<?> tabs, int index) {
        int removedBefore = 0;
        for (int i = 0; i < tabs.size(); i++) {
            if (!isUpgradeTab(tabs.get(i))) continue;
            if (i == index) return 0;
            if (i < index) removedBefore++;
        }
        return index - removedBefore;
    }

    /**
     * Whether a card's tap actions open the Premium paywall. The actions are
     * Kotlin data classes, so their text form names the page they push.
     */
    public static boolean opensPaywall(List<?> actions) {
        if (actions == null) return false;
        for (Object action : actions) {
            if (String.valueOf(action).contains(PAYWALL_PAGE)) return true;
        }
        return false;
    }
}
