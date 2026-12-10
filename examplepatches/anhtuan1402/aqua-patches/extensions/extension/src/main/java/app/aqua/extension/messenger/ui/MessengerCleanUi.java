package app.aqua.extension.messenger.ui;

import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.aqua.extension.messenger.settings.MessengerPrefs;

/**
 * Runtime filtering for Messenger Ad Blocker & Clean UI patches:
 * Inbox ads/promos, Meta AI, Stories/Notes tray, and bottom navigation tabs.
 */
@SuppressWarnings("unused")
public final class MessengerCleanUi {
    private static final String TAG = "AquaCleanUi";

    private MessengerCleanUi() { }

    public static boolean hideInboxAds() {
        return MessengerPrefs.bool(
            MessengerPrefs.HIDE_INBOX_ADS,
            MessengerPrefs.DEFAULT_HIDE_INBOX_ADS
        );
    }

    public static boolean hideMetaAi() {
        return MessengerPrefs.bool(
            MessengerPrefs.HIDE_META_AI,
            MessengerPrefs.DEFAULT_HIDE_META_AI
        );
    }

    public static boolean hideStoriesTray() {
        return MessengerPrefs.bool(
            MessengerPrefs.HIDE_STORIES_TRAY,
            MessengerPrefs.DEFAULT_HIDE_STORIES_TRAY
        );
    }

    public static boolean disableUpdatePrompts() {
        return MessengerPrefs.bool(
            MessengerPrefs.DISABLE_UPDATE_PROMPTS,
            MessengerPrefs.DEFAULT_DISABLE_UPDATE_PROMPTS
        );
    }

    /**
     * Filters Messenger's tab configuration object (a 2-List holder of tab enum constants)
     * according to Aqua's Hide Meta AI and Hide Tabs preferences.
     */
    public static Object filterTabSet(Object tabSet) {
        if (tabSet == null) return null;
        boolean rmMetaAi = hideMetaAi();
        boolean rmStories = MessengerPrefs.bool(MessengerPrefs.HIDE_STORIES_TAB, MessengerPrefs.DEFAULT_HIDE_STORIES_TAB);
        boolean rmCalls = MessengerPrefs.bool(MessengerPrefs.HIDE_CALLS_TAB, MessengerPrefs.DEFAULT_HIDE_CALLS_TAB);
        boolean rmPeople = MessengerPrefs.bool(MessengerPrefs.HIDE_PEOPLE_TAB, MessengerPrefs.DEFAULT_HIDE_PEOPLE_TAB);
        boolean rmGames = MessengerPrefs.bool(MessengerPrefs.HIDE_GAMES_TAB, MessengerPrefs.DEFAULT_HIDE_GAMES_TAB);
        if (!rmMetaAi && !rmStories && !rmCalls && !rmPeople && !rmGames) {
            return tabSet;
        }
        try {
            Class<?> cls = tabSet.getClass();
            List<Field> listFields = new ArrayList<>();
            for (Field f : cls.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    listFields.add(f);
                }
            }
            if (listFields.size() < 2) return tabSet;

            @SuppressWarnings("unchecked")
            List<Object> primary = (List<Object>) listFields.get(0).get(tabSet);
            @SuppressWarnings("unchecked")
            List<Object> secondary = (List<Object>) listFields.get(1).get(tabSet);
            if (primary == null) return tabSet;

            List<Object> filteredPrimary = filterTabList(primary, rmMetaAi, rmStories, rmCalls, rmPeople, rmGames);
            if (filteredPrimary.isEmpty()) {
                // Never leave bottom navigation empty.
                return tabSet;
            }
            List<Object> filteredSecondary = secondary != null
                ? filterTabList(secondary, rmMetaAi, rmStories, rmCalls, rmPeople, rmGames)
                : new ArrayList<>();

            Constructor<?> ctor = cls.getDeclaredConstructor(List.class, List.class);
            ctor.setAccessible(true);
            return ctor.newInstance(filteredPrimary, filteredSecondary);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to filter Messenger tabs", failure);
            return tabSet;
        }
    }

    private static List<Object> filterTabList(
        List<Object> source,
        boolean rmMetaAi,
        boolean rmStories,
        boolean rmCalls,
        boolean rmPeople,
        boolean rmGames
    ) {
        List<Object> result = new ArrayList<>(source.size());
        for (Object item : source) {
            if (item == null) continue;
            if (!shouldHideTab(item, rmMetaAi, rmStories, rmCalls, rmPeople, rmGames)) {
                result.add(item);
            }
        }
        return result;
    }

    private static boolean shouldHideTab(
        Object tabEnum,
        boolean rmMetaAi,
        boolean rmStories,
        boolean rmCalls,
        boolean rmPeople,
        boolean rmGames
    ) {
        String name = "";
        if (tabEnum instanceof Enum<?>) {
            name = ((Enum<?>) tabEnum).name().toUpperCase(Locale.US);
        } else {
            name = String.valueOf(tabEnum).toUpperCase(Locale.US);
        }
        // Always keep core chat & menu/settings tabs.
        if ("INBOX".equals(name) || "COMPACT_INBOX".equals(name)
            || "MORE".equals(name) || "ME_SETTING".equals(name)) {
            return false;
        }
        if (rmMetaAi && ("AI".equals(name) || "MUSE".equals(name) || "HOMEBASE".equals(name) || name.contains("META_AI"))) {
            return true;
        }
        if (rmStories && ("MONTAGE".equals(name) || "STORIES".equals(name))) {
            return true;
        }
        if (rmCalls && "CALLS".equals(name)) {
            return true;
        }
        if (rmPeople && "PEOPLE".equals(name)) {
            return true;
        }
        if (rmGames && "GAMES".equals(name)) {
            return true;
        }
        return false;
    }

    /**
     * Filters sponsored / ad / quick-promotion items from Messenger's processed Inbox item list
     * while returning the exact same ImmutableList type.
     */
    public static Object filterInboxItems(Object immutableListObj) {
        if (immutableListObj == null || !hideInboxAds()) return immutableListObj;
        if (!(immutableListObj instanceof List<?>)) return immutableListObj;
        try {
            List<?> list = (List<?>) immutableListObj;
            if (list.isEmpty()) return immutableListObj;

            List<Object> kept = null;
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                if (isInboxAdOrPromo(item)) {
                    if (kept == null) {
                        kept = new ArrayList<>(list.size());
                        for (int j = 0; j < i; j++) kept.add(list.get(j));
                    }
                } else if (kept != null) {
                    kept.add(item);
                }
            }
            if (kept == null) return immutableListObj;

            // Convert back to Guava ImmutableList.copyOf(Collection) via reflection.
            Class<?> immCls = Class.forName("com.google.common.collect.ImmutableList");
            Method copyOf = immCls.getMethod("copyOf", java.util.Collection.class);
            return copyOf.invoke(null, kept);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to filter Inbox items", failure);
            return immutableListObj;
        }
    }

    private static boolean isInboxAdOrPromo(Object item) {
        if (item == null) return false;
        String clsName = item.getClass().getName().toLowerCase(Locale.US);
        if (clsName.contains("inboxad")
            || clsName.contains("sponsored")
            || clsName.contains("quickpromotion")
            || clsName.contains("growthpromotion")
            || clsName.contains("pymk")
            || clsName.contains("peopleyoumayknow")) {
            return true;
        }
        // Check unit type / key string if exposed via lightweight methods or fields.
        try {
            for (Field f : item.getClass().getDeclaredFields()) {
                if (f.getType() == String.class) {
                    f.setAccessible(true);
                    Object v = f.get(item);
                    if (v instanceof String) {
                        String s = ((String) v).toUpperCase(Locale.US);
                        if ("INBOX_AD".equals(s) || "INBOX_ADS".equals(s) || "SPONSORED".equals(s)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Safe fallback.
        }
        return false;
    }
}
