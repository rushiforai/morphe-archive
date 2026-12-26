package app.morphe.extension.vk.clips;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClipsAdsFilter {
    private static final String TAG = "MorpheClipsAds";
    private static final Map<Class<?>, List<Method>> AD_INFO_GETTERS_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, List<Field>> AD_INFO_FIELDS_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, List<Field>> MY_TARGET_FIELDS_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> IS_AD_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> GET_VIDEO_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Method NO_METHOD;

    static {
        try {
            NO_METHOD = Object.class.getDeclaredMethod("toString");
        } catch (NoSuchMethodException e) {
            throw new AssertionError(e);
        }
    }

    /**
     * Filters list of FeedItems in clips feed reducer (xsna.lbx.i in VK 10.4).
     */
    public static List<?> filterFeedItems(List<?> items) {
        if (items == null) return null;
        ArrayList<Object> result = new ArrayList<>(items.size());
        int dropped = 0;
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            boolean ad = (item == null) || isClipAd(item);
            if (ad) {
                dropped++;
                if (item != null) {
                    Log.d(TAG, "Dropped clip ad: " + item.getClass().getName());
                }
                continue;
            }
            result.add(item);
        }
        if (dropped > 0) {
            Log.d(TAG, "filterFeedItems: in=" + items.size() + " dropped=" + dropped + " out=" + result.size());
        }
        return result;
    }

    /**
     * Filters list submitted to AsyncListDiffer if it is a clips feed list.
     */
    public static List<?> filterIfClipFeed(List<?> list) {
        if (list == null || list.isEmpty()) return list;
        try {
            Object first = list.get(0);
            if (first != null) {
                String name = first.getClass().getName();
                if (name.contains("clips") || name.contains("FeedItem") || isFeedItem(first)) {
                    return filterFeedItems(list);
                }
            }
        } catch (Throwable ignored) {}
        return list;
    }

    private static boolean isFeedItem(Object item) {
        if (item == null) return false;
        for (Class<?> iface : item.getClass().getInterfaces()) {
            if (iface.getName().endsWith("FeedItem")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Guards ClipsOwnerSwipePagerAdapter$a.onInserted against IndexOutOfBoundsException.
     * In VK 8.201, DiffUtil callback may notify onInserted(position, count) before or when
     * differ.currentList is out of sync (position + count > list.size()).
     * Accessing differ.currentList[i] throws IndexOutOfBoundsException and crashes the app.
     */
    public static boolean shouldHandleOnInserted(Object callback, int position, int count) {
        if (position < 0 || count <= 0) return false;
        try {
            Object adapter = getAdapterFromCallback(callback);
            List<?> list = getCurrentListFromAdapter(adapter);
            if (list != null) {
                int size = list.size();
                if (position >= size || (position + count) > size) {
                    Log.w(TAG, "Prevented IndexOutOfBoundsException in onInserted: position="
                            + position + ", count=" + count + ", currentList.size=" + size);
                    return false;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error in shouldHandleOnInserted guard", t);
        }
        return true;
    }

    /**
     * Guards ClipsOwnerSwipePagerAdapter$a.onChanged against IndexOutOfBoundsException.
     */
    public static boolean shouldHandleOnChanged(Object callback, int position, int count) {
        if (position < 0 || count <= 0) return false;
        try {
            Object adapter = getAdapterFromCallback(callback);
            List<?> list = getCurrentListFromAdapter(adapter);
            if (list != null) {
                int size = list.size();
                if (position >= size || (position + count) > size) {
                    Log.w(TAG, "Prevented IndexOutOfBoundsException in onChanged: position="
                            + position + ", count=" + count + ", currentList.size=" + size);
                    return false;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error in shouldHandleOnChanged guard", t);
        }
        return true;
    }

    /**
     * Guards ClipsOwnerSwipePagerAdapter$a.onRemoved against IndexOutOfBoundsException.
     */
    public static boolean shouldHandleOnRemoved(Object callback, int position, int count) {
        if (position < 0 || count <= 0) return false;
        try {
            Object adapter = getAdapterFromCallback(callback);
            if (adapter == null) return true;

            List<?> list = getFragmentListFromAdapter(adapter);
            if (list != null) {
                int size = list.size();
                if (position >= size || (position + count) > size) {
                    Log.w(TAG, "Prevented IndexOutOfBoundsException in onRemoved: position="
                            + position + ", count=" + count + ", fragmentList.size=" + size);
                    return false;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error in shouldHandleOnRemoved guard", t);
        }
        return true;
    }

    /**
     * Guards ClipsOwnerSwipePagerAdapter$a.onMoved against IndexOutOfBoundsException.
     */
    public static boolean shouldHandleOnMoved(Object callback, int fromPosition, int toPosition) {
        if (fromPosition < 0 || toPosition < 0) return false;
        try {
            Object adapter = getAdapterFromCallback(callback);
            if (adapter == null) return true;

            List<?> list = getFragmentListFromAdapter(adapter);
            if (list != null) {
                int size = list.size();
                if (fromPosition >= size || toPosition >= size) {
                    Log.w(TAG, "Prevented IndexOutOfBoundsException in onMoved: from="
                            + fromPosition + ", to=" + toPosition + ", fragmentList.size=" + size);
                    return false;
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error in shouldHandleOnMoved guard", t);
        }
        return true;
    }

    /**
     * Safely removes item at position from UiTrackingFragmentStateAdapter's internal list.
     * Prevents IndexOutOfBoundsException when position >= list.size().
     */
    public static void safeRemoveItem(Object adapter, int position) {
        if (adapter == null || position < 0) return;
        try {
            Class<?> clazz = adapter.getClass();
            while (clazz != null && clazz != Object.class) {
                for (Field f : clazz.getDeclaredFields()) {
                    if (List.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object val = f.get(adapter);
                        if (val instanceof List) {
                            List<?> list = (List<?>) val;
                            if (position < list.size()) {
                                list.remove(position);
                            } else {
                                Log.w(TAG, "Prevented IndexOutOfBoundsException in safeRemoveItem: position="
                                        + position + ", list.size=" + list.size());
                            }
                            return;
                        }
                    }
                }
                clazz = clazz.getSuperclass();
            }
        } catch (Throwable t) {
            Log.e(TAG, "Error in safeRemoveItem", t);
        }
    }

    private static List<?> getFragmentListFromAdapter(Object adapter) {
        if (adapter == null) return null;
        try {
            Class<?> clazz = adapter.getClass();
            while (clazz != null && clazz != Object.class) {
                for (Field f : clazz.getDeclaredFields()) {
                    if (List.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object val = f.get(adapter);
                        if (val instanceof List) {
                            return (List<?>) val;
                        }
                    }
                }
                clazz = clazz.getSuperclass();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Object getAdapterFromCallback(Object callback) {
        if (callback == null) return null;
        try {
            // First try direct field 'b'
            try {
                Field f = callback.getClass().getDeclaredField("b");
                f.setAccessible(true);
                Object val = f.get(callback);
                if (val != null) return val;
            } catch (Throwable ignored) {}

            // Fallback: search declared fields for RecyclerView.Adapter
            for (Field f : callback.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                Object val = f.get(callback);
                if (val != null) {
                    Class<?> c = val.getClass();
                    while (c != null && c != Object.class) {
                        if (c.getName().endsWith("RecyclerView$Adapter")
                                || c.getName().contains("Adapter")) {
                            return val;
                        }
                        c = c.getSuperclass();
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static List<?> getCurrentListFromAdapter(Object adapter) {
        if (adapter == null) return null;
        try {
            Class<?> clazz = adapter.getClass();
            while (clazz != null && clazz != Object.class) {
                for (Field f : clazz.getDeclaredFields()) {
                    f.setAccessible(true);
                    Object differ = f.get(adapter);
                    if (differ == null) continue;

                    String typeName = f.getType().getName();
                    String differClassName = differ.getClass().getName();
                    if (typeName.contains("AsyncListDiffer")
                            || typeName.endsWith(".d")
                            || differClassName.contains("AsyncListDiffer")
                            || differClassName.endsWith(".d")) {
                        // 1. Try getCurrentList()
                        try {
                            Method m = differ.getClass().getMethod("getCurrentList");
                            Object res = m.invoke(differ);
                            if (res instanceof List) {
                                return (List<?>) res;
                            }
                        } catch (Throwable ignored) {}

                        // 2. Try mReadOnlyList / f first (avoid mListeners CopyOnWriteArrayList which also implements List)
                        for (String name : new String[]{"mReadOnlyList", "f"}) {
                            try {
                                Field df = differ.getClass().getDeclaredField(name);
                                if (df.getType() == List.class) {
                                    df.setAccessible(true);
                                    Object l = df.get(differ);
                                    if (l instanceof List) {
                                        return (List<?>) l;
                                    }
                                }
                            } catch (Throwable ignored) {}
                        }

                        // 3. Fallback: pick the last non-null field declared strictly as java.util.List
                        List<?> lastList = null;
                        for (Field df : differ.getClass().getDeclaredFields()) {
                            if (df.getType() == List.class) {
                                df.setAccessible(true);
                                Object l = df.get(differ);
                                if (l instanceof List) {
                                    lastList = (List<?>) l;
                                }
                            }
                        }
                        if (lastList != null) {
                            return lastList;
                        }
                    }
                }
                clazz = clazz.getSuperclass();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * Determines whether an item is an advertisement in clips.
     */
    public static boolean isClipAd(Object item) {
        if (item == null) return false;

        String className = item.getClass().getName();

        // 1. Direct class name checks for known clips ad classes
        if (className.endsWith(".FeedItem$a") // Video clip ads
                || className.endsWith(".FeedItem$h") // Market ads
                || className.endsWith(".FeedItem$k") // Static ads
                || className.endsWith(".FeedItem$b") // Ads controls
                || className.endsWith(".ubu") // Shops grid block (VK 8.x)
                || className.endsWith(".tbu") // NPS condition popup (VK 8.x)
                || className.endsWith(".sdx") // Shops grid block (VK 10.3)
                || className.endsWith(".rdx")) { // NPS condition popup (VK 10.3)
            return true;
        }

        // Substring check for ad class names
        if (className.contains("MarketAds")
                || className.contains("ShopsGrid")
                || className.contains("AdsControls")
                || className.contains("StaticAds")
                || className.contains("ClipProductAttach")
                || className.contains("ShopsMoreBadge")) {
            return true;
        }

        // 2. Check marker interfaces (FeedItem.c or FeedItem.b)
        try {
            for (Class<?> iface : item.getClass().getInterfaces()) {
                String ifaceName = iface.getName();
                if (ifaceName.endsWith("FeedItem$c") || ifaceName.endsWith("FeedItem$b")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}

        // 3. Check isAd method on FeedItem (k4() in VK 8.x, r4() in VK 10.3)
        if (invokeIsAdMethod(item)) {
            return true;
        }

        // 4. Check associated video for ad info (SdkVideoAdInfo / SdkOrdAdsInfo)
        if (hasAdVideo(item)) {
            return true;
        }

        // 4b. Check for embedded MyTarget ad facade on FeedItem$e (regular clip wrapper)
        if (hasMyTargetFacade(item)) {
            return true;
        }

        // 4c. Check for synthetic/placeholder owner IDs (0 or >= 2,000,000,000) on FeedItem$e
        if (hasSyntheticOwnerId(item)) {
            return true;
        }

        // 5. Inspect string representation for ad markers
        try {
            String repr = item.toString().toLowerCase();
            if (repr.contains("videoadinfo")
                    || repr.contains("ordadsinfo")
                    || repr.contains("is_ad=true")
                    || repr.contains("isad=true")
                    || repr.contains("market_ads")
                    || repr.contains("static_ads")
                    || repr.contains("shops_grid_block")
                    || repr.startsWith("shops(")
                    || repr.startsWith("externalnps(")
                    || (repr.contains("mytargetfacade=") && !repr.contains("mytargetfacade=null"))) {
                return true;
            }
        } catch (Throwable ignored) {}

        return false;
    }

    private static boolean hasMyTargetFacade(Object item) {
        Class<?> clazz = item.getClass();
        // FeedItem.j exposes getMyTargetFacade(); the name is kept across VK 10.x builds.
        try {
            Method getFacade = clazz.getMethod("getMyTargetFacade");
            if (getFacade.getParameterTypes().length == 0 && getFacade.invoke(item) != null) {
                return true;
            }
        } catch (Throwable ignored) {}
        List<Field> fields = MY_TARGET_FIELDS_CACHE.get(clazz);
        if (fields == null) {
            List<Field> found = new ArrayList<>();
            Class<?> c = clazz;
            while (c != null && c != Object.class) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    String typeName = f.getType().getName();
                    // wdg0/deg0 are the VK 10.3 facade types, nhg0 is the VK 10.4 MyTargetFacade class.
                    if (typeName.endsWith(".wdg0")
                            || typeName.endsWith(".deg0")
                            || typeName.endsWith(".nhg0")
                            || typeName.endsWith(".m6g0")
                            || typeName.contains("MyTargetFacade")) {
                        f.setAccessible(true);
                        found.add(f);
                    }
                }
                c = c.getSuperclass();
            }
            fields = found.isEmpty() ? Collections.emptyList() : found;
            MY_TARGET_FIELDS_CACHE.put(clazz, fields);
        }
        for (Field f : fields) {
            try {
                if (f.get(item) != null) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private static boolean hasSyntheticOwnerId(Object item) {
        if (!item.getClass().getName().endsWith(".FeedItem$e")) {
            return false;
        }
        try {
            Field f = item.getClass().getDeclaredField("l");
            f.setAccessible(true);
            Object val = f.get(item);
            if (!(val instanceof String)) {
                return false;
            }
            String key = (String) val;
            int sep = key.indexOf('_');
            if (sep <= 0) {
                return false;
            }
            long ownerId = Long.parseLong(key.substring(0, sep));
            if (ownerId == 0L || ownerId >= 2_000_000_000L) {
                Log.d(TAG, "Matched synthetic ownerId=" + ownerId + " key=" + key);
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean invokeIsAdMethod(Object item) {
        Class<?> clazz = item.getClass();
        Method cached = IS_AD_METHOD_CACHE.get(clazz);
        if (cached == NO_METHOD) {
            return false;
        }
        if (cached == null) {
            Method found = null;
            for (String name : new String[]{"r4", "k4"}) {
                try {
                    Method m = clazz.getMethod(name);
                    if (m.getParameterTypes().length == 0 && m.getReturnType() == boolean.class) {
                        found = m;
                        break;
                    }
                } catch (Throwable ignored) {}
            }
            cached = found != null ? found : NO_METHOD;
            IS_AD_METHOD_CACHE.put(clazz, cached);
            if (cached == NO_METHOD) {
                return false;
            }
        }
        try {
            return Boolean.TRUE.equals(cached.invoke(item));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasAdVideo(Object item) {
        // Check getVideo() first if present on FeedItem$d / FeedItem$j
        try {
            Class<?> clazz = item.getClass();
            Method getVideo = GET_VIDEO_METHOD_CACHE.get(clazz);
            if (getVideo == null) {
                try {
                    Method m = clazz.getMethod("getVideo");
                    getVideo = m.getParameterTypes().length == 0 ? m : NO_METHOD;
                } catch (Throwable ignored) {
                    getVideo = NO_METHOD;
                }
                GET_VIDEO_METHOD_CACHE.put(clazz, getVideo);
            }
            if (getVideo != NO_METHOD) {
                Object video = getVideo.invoke(item);
                if (video != null && videoHasAdInfo(video)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}

        // Fallback: scan declared fields for video objects
        try {
            Class<?> clazz = item.getClass();
            while (clazz != null && clazz != Object.class) {
                for (Field f : clazz.getDeclaredFields()) {
                    f.setAccessible(true);
                    Object val = f.get(item);
                    if (val == null) continue;
                    String valClass = val.getClass().getName();
                    if (valClass.contains("SdkClipVideoFile") || valClass.contains("SdkVideoFile") || valClass.contains("VideoFile")) {
                        if (videoHasAdInfo(val)) {
                            return true;
                        }
                    }
                }
                clazz = clazz.getSuperclass();
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean videoHasAdInfo(Object video) {
        Class<?> clazz = video.getClass();

        // Check cached 0-arg getters returning SdkVideoAdInfo or SdkOrdAdsInfo
        List<Method> getters = AD_INFO_GETTERS_CACHE.get(clazz);
        if (getters == null) {
            List<Method> found = new ArrayList<>();
            for (Method m : clazz.getMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                String retName = m.getReturnType().getName();
                if (retName.endsWith("SdkVideoAdInfo") || retName.endsWith("SdkOrdAdsInfo")) {
                    m.setAccessible(true);
                    found.add(m);
                }
            }
            getters = found.isEmpty() ? Collections.emptyList() : found;
            AD_INFO_GETTERS_CACHE.put(clazz, getters);
        }
        for (Method m : getters) {
            try {
                if (m.invoke(video) != null) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        // Check cached fields typed as SdkVideoAdInfo or SdkOrdAdsInfo
        List<Field> fields = AD_INFO_FIELDS_CACHE.get(clazz);
        if (fields == null) {
            List<Field> found = new ArrayList<>();
            Class<?> c = clazz;
            while (c != null && c != Object.class) {
                for (Field f : c.getDeclaredFields()) {
                    String typeName = f.getType().getName();
                    if (typeName.endsWith("SdkVideoAdInfo") || typeName.endsWith("SdkOrdAdsInfo")) {
                        f.setAccessible(true);
                        found.add(f);
                    }
                }
                c = c.getSuperclass();
            }
            fields = found.isEmpty() ? Collections.emptyList() : found;
            AD_INFO_FIELDS_CACHE.put(clazz, fields);
        }
        for (Field f : fields) {
            try {
                if (f.get(video) != null) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }

        return false;
    }
}
