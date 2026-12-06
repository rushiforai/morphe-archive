package app.waylo.extension.podcastaddict;

import android.content.ComponentName;
import android.content.Intent;

import java.lang.reflect.Field;

/**
 * Makes the "new episodes" notification open the Recent episodes list instead of the New episodes
 * list. Reviewing an episode removes it from the New episodes list, but not from Recent.
 */
@SuppressWarnings("unused")
public final class RecentNotification {

    private static final String FILTERED_LIST_ACTIVITY =
            "com.bambuna.podcastaddict.activity.FilteredEpisodeListActivity";
    private static final String RECENT_FILTER = "LATEST_EPISODES";
    /** The extra the filtered episode list reads its filter from: the filter's ordinal. */
    private static final String MENU_ITEM_EXTRA = "menuItem";

    private RecentNotification() {
    }

    /**
     * Injection point. Called with the notification's tap intent right after it is created for
     * the New episodes screen.
     */
    public static void redirect(Intent intent) {
        try {
            ComponentName component = intent.getComponent();
            int recent = recentFilterOrdinal();
            if (component == null || recent < 0) return;

            intent.setComponent(new ComponentName(component.getPackageName(), FILTERED_LIST_ACTIVITY));
            intent.putExtra(MENU_ITEM_EXTRA, recent);
        } catch (Exception ignored) {
            // Leave the notification as it was.
        }
    }

    /**
     * The ordinal of the Recent filter. The filter enum is obfuscated, but it is the type of the
     * filtered list's filter field, and enum constant names are kept.
     */
    private static int recentFilterOrdinal() throws ClassNotFoundException {
        Class<?> activity = Class.forName(FILTERED_LIST_ACTIVITY, false, RecentNotification.class.getClassLoader());
        for (Field field : activity.getDeclaredFields()) {
            Class<?> type = field.getType();
            if (!type.isEnum()) continue;
            for (Object constant : type.getEnumConstants()) {
                if (RECENT_FILTER.equals(((Enum<?>) constant).name())) return ((Enum<?>) constant).ordinal();
            }
        }
        return -1;
    }
}
