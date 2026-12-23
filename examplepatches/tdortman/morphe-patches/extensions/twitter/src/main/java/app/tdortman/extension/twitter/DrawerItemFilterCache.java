package app.tdortman.extension.twitter;

import android.content.Context;
import android.content.res.Resources;
import android.os.LocaleList;

import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public final class DrawerItemFilterCache {
    private static final String RESOURCE_NAME_ITEM_ID_PREFIX = "RESOURCE_NAME_";
    private static final String RESOURCE_STRING_ITEM_ID_PREFIX = "RESOURCE_STRING_";
    private static final Object MISSING_STRING = new Object();
    private static final int[] EMPTY_IDS = new int[0];

    private static final ConcurrentHashMap<String, Integer> RESOURCE_IDS =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, int[]> LEGACY_RESOURCE_IDS =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, Object> RESOLVED_STRINGS =
            new ConcurrentHashMap<>();
    private static volatile LocaleList cachedLocales;

    private DrawerItemFilterCache() {}

    public static boolean matchesResourceOption(
            String title, String hiddenItemId, Context context, Resources resources) {
        if (hiddenItemId.startsWith(RESOURCE_NAME_ITEM_ID_PREFIX)) {
            String entryName = hiddenItemId.substring(RESOURCE_NAME_ITEM_ID_PREFIX.length());
            if (entryName.isEmpty()) {
                return false;
            }
            int resourceId = getResourceId(entryName, context, resources);
            return resourceId != 0 && title.equals(getCachedString(resources, resourceId));
        }

        if (!hiddenItemId.startsWith(RESOURCE_STRING_ITEM_ID_PREFIX)) {
            return false;
        }

        for (int resourceId : getLegacyResourceIds(hiddenItemId)) {
            if (resourceId != 0 && title.equals(getCachedString(resources, resourceId))) {
                return true;
            }
        }
        return false;
    }

    private static int getResourceId(String entryName, Context context, Resources resources) {
        Integer cached = RESOURCE_IDS.get(entryName);
        if (cached != null) {
            return cached;
        }
        int id = resources.getIdentifier(entryName, "string", context.getPackageName());
        RESOURCE_IDS.put(entryName, id);
        return id;
    }

    private static int[] getLegacyResourceIds(String hiddenItemId) {
        int[] cached = LEGACY_RESOURCE_IDS.get(hiddenItemId);
        if (cached != null) {
            return cached;
        }
        String encoded = hiddenItemId.substring(RESOURCE_STRING_ITEM_ID_PREFIX.length());
        if (encoded.isEmpty()) {
            LEGACY_RESOURCE_IDS.put(hiddenItemId, EMPTY_IDS);
            return EMPTY_IDS;
        }
        String[] parts = encoded.split("-");
        int[] ids = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                ids[i] = Integer.parseInt(parts[i], 16);
            } catch (NumberFormatException ignored) {
                ids[i] = 0;
            }
        }
        LEGACY_RESOURCE_IDS.put(hiddenItemId, ids);
        return ids;
    }

    private static String getCachedString(Resources resources, int resourceId) {
        LocaleList locales = resources.getConfiguration().getLocales();
        if (!locales.equals(cachedLocales)) {
            RESOLVED_STRINGS.clear();
            cachedLocales = locales;
        }
        Object cached = RESOLVED_STRINGS.get(resourceId);
        if (cached != null) {
            return cached == MISSING_STRING ? null : (String) cached;
        }
        try {
            String value = resources.getString(resourceId);
            RESOLVED_STRINGS.put(resourceId, value);
            return value;
        } catch (Resources.NotFoundException ignored) {
            RESOLVED_STRINGS.put(resourceId, MISSING_STRING);
            return null;
        }
    }
}
