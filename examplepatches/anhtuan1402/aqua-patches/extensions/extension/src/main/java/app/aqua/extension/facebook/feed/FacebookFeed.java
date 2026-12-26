package app.aqua.extension.facebook.feed;

import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.aqua.extension.facebook.settings.FacebookPrefs;

/**
 * Filters sponsored/suggested/Reels GraphQLFeedUnitEdges before insertion into Facebook's
 * feed collection, and blocks automatic background/warm-start feed refreshes while preserving
 * manual pull-to-refresh.
 */
@SuppressWarnings("unused")
public final class FacebookFeed {
    private static final String TAG = "AquaFbFeed";
    private static final Method[] EMPTY_METHODS = new Method[0];

    private static volatile Method edgeCategoryMethod;
    private static volatile Method edgeUnitMethod;
    private static volatile Field categoryServerValueField;
    private static volatile Method unitTypeNameMethod;
    private static volatile Field causeAutoRefreshField;
    private static volatile Field causeManualField;
    private static volatile Field causeNameField;
    private static final Map<Class<?>, Method> EDGE_CATEGORY_CACHE = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method[]> SPONSORED_METHOD_CACHE = new ConcurrentHashMap<>();

    private FacebookFeed() { }

    /** Returns true when the user has enabled hiding Facebook ads. */
    public static boolean shouldHideAds() {
        return FacebookPrefs.bool(FacebookPrefs.HIDE_FEED_ADS, FacebookPrefs.DEFAULT_HIDE_FEED_ADS);
    }

    /**
     * Hooked from {@code GraphQLFeedUnitEdge.aquaHidesEdge} at the entry of Facebook's
     * {@code addNewEdgeToCollection} (or its outlined 583+ body method).
     */
    public static boolean shouldDropFeedEdge(Object categoryObj, Object unit) {
        return shouldDropFeedEdge(categoryObj, unit, null);
    }

    /**
     * Legacy entry point taking a {@code GraphQLFeedUnitEdge} directly.
     * Returns true to drop the edge before it enters the feed.
     */
    public static boolean shouldDropFeedEdge(Object feedUnitEdge) {
        if (feedUnitEdge == null) return false;
        return shouldDropFeedEdge(null, null, feedUnitEdge);
    }

    public static boolean shouldDropFeedEdge(Object categoryObj, Object unitObj, Object feedUnitEdge) {
        boolean hideAds = FacebookPrefs.bool(FacebookPrefs.HIDE_FEED_ADS, FacebookPrefs.DEFAULT_HIDE_FEED_ADS);
        boolean hideSuggestions = FacebookPrefs.bool(
            FacebookPrefs.HIDE_SUGGESTIONS,
            FacebookPrefs.DEFAULT_HIDE_SUGGESTIONS
        );
        boolean hideFeedReels = FacebookPrefs.bool(
            FacebookPrefs.HIDE_FEED_REELS,
            FacebookPrefs.DEFAULT_HIDE_FEED_REELS
        );
        boolean hideFeedStories = FacebookPrefs.bool(
            FacebookPrefs.HIDE_FEED_STORIES,
            FacebookPrefs.DEFAULT_HIDE_FEED_STORIES
        );
        boolean focusMode = FacebookPrefs.bool(FacebookPrefs.FOCUS_MODE, FacebookPrefs.DEFAULT_FOCUS_MODE);
        if (!hideAds && !hideSuggestions && !hideFeedReels && !hideFeedStories && !focusMode) return false;

        try {
            String category = categoryObj != null
                ? extractCategoryValue(categoryObj)
                : (feedUnitEdge != null ? extractCategory(feedUnitEdge) : null);
            if (category != null) {
                String upper = category.toUpperCase(Locale.US);
                if (hideAds && isAdCategory(upper)) {
                    return true;
                }
                if (hideSuggestions && (upper.contains("PROMOTION") || upper.contains("PYMK")
                    || upper.contains("PYML") || upper.contains("SUGGESTED"))) {
                    return true;
                }
                if (hideFeedReels && (upper.contains("REELS") || upper.contains("SHORT"))) {
                    return true;
                }
                if (hideFeedStories && upper.contains("STORIES")) {
                    return true;
                }
                if (focusMode && (upper.contains("ENGAGEMENT") || upper.contains("REELS")
                    || upper.contains("SHORT") || upper.contains("DISCOVERY")
                    || upper.contains("SUGGESTED") || upper.contains("PROMOTION")
                    || upper.contains("SPONSORED"))) {
                    return true;
                }
            }

            if (hideAds && isSponsoredObject(feedUnitEdge)) {
                return true;
            }

            Object unit = unitObj != null
                ? unitObj
                : (feedUnitEdge != null ? extractFeedUnit(feedUnitEdge) : null);
            if (unit != null) {
                if (hideAds && isSponsoredObject(unit)) {
                    return true;
                }
                String unitName = extractUnitName(unit);
                if (unitName != null) {
                    String lower = unitName.toLowerCase(Locale.US);
                    if (hideAds && isAdUnitName(lower)) {
                        return true;
                    }
                    if (hideSuggestions && (lower.contains("pagesyoumaylike") || lower.contains("pyml")
                        || lower.contains("peopleyoumayknow") || lower.contains("pymk")
                        || lower.contains("pymgf") || lower.contains("quickpromotion")
                        || lower.contains("researchpoll") || lower.contains("suggested")
                        || lower.contains("groupsyoumayjoin") || lower.contains("gymj"))) {
                        return true;
                    }
                    if (hideFeedReels && (lower.contains("fbshorts") || lower.contains("reels")
                        || lower.contains("shortformvideo") || lower.contains("videochannel"))) {
                        return true;
                    }
                    if (hideFeedStories && (lower.contains("storytray") || lower.contains("storiesfeedunit")
                        || lower.contains("fb_stories"))) {
                        return true;
                    }
                    if (focusMode && (lower.contains("fbshorts") || lower.contains("reels")
                        || lower.contains("shortformvideo") || lower.contains("videochannel")
                        || lower.contains("pagesyoumaylike") || lower.contains("peopleyoumayknow")
                        || lower.contains("quickpromotion") || lower.contains("suggested"))) {
                        return true;
                    }
                }
            }
        } catch (Throwable t) {
            Log.d(TAG, "Edge inspection skipped", t);
        }
        return false;
    }

    /**
     * Hooked at the start of LX/03Bb;->C27(LX/01t6;Ljava/lang/String;)V.
     * Blocks automatic feed refreshes (AUTO_REFRESH*, WARM_START) while allowing manual PTR.
     */
    public static boolean shouldBlockAutoRefresh(Object fetchFeedCause) {
        if (!FacebookPrefs.bool(FacebookPrefs.DISABLE_AUTO_REFRESH, FacebookPrefs.DEFAULT_DISABLE_AUTO_REFRESH)) {
            return false;
        }
        if (fetchFeedCause == null) return false;
        try {
            Class<?> cls = fetchFeedCause.getClass();
            Field manualField = causeManualField;
            if (manualField == null) {
                manualField = cls.getField("isManual");
                causeManualField = manualField;
            }
            if (manualField.getBoolean(fetchFeedCause)) {
                return false;
            }

            Field autoField = causeAutoRefreshField;
            if (autoField == null) {
                autoField = cls.getField("isAutoRefresh");
                causeAutoRefreshField = autoField;
            }
            if (autoField.getBoolean(fetchFeedCause)) {
                return true;
            }

            Field nameField = causeNameField;
            if (nameField == null) {
                nameField = cls.getField("fetchFeedCauseName");
                causeNameField = nameField;
            }
            Object rawName = nameField.get(fetchFeedCause);
            String name = rawName != null ? rawName.toString().toUpperCase(Locale.US) : "";
            if (name.isEmpty()) {
                name = fetchFeedCause.toString().toUpperCase(Locale.US);
            }
            return name.contains("AUTO_REFRESH") || name.contains("WARM_START") || name.contains("HOT_LOAD");
        } catch (Throwable t) {
            String fallback = String.valueOf(fetchFeedCause).toUpperCase(Locale.US);
            if (fallback.contains("PULL_TO_REFRESH") || fallback.contains("MANUAL")
                || fallback.contains("SCROLLING") || fallback.contains("INITIALIZATION")) {
                return false;
            }
            return fallback.contains("AUTO_REFRESH") || fallback.contains("WARM_START");
        }
    }

    /**
     * Hooked at the start of LX/03Bb;->JWy(JLjava/lang/String;)I (maybeRefreshForWarmStart).
     */
    public static boolean shouldBlockWarmStartRefresh() {
        return FacebookPrefs.bool(FacebookPrefs.DISABLE_AUTO_REFRESH, FacebookPrefs.DEFAULT_DISABLE_AUTO_REFRESH);
    }

    private static boolean isAdCategory(String upper) {
        return upper.equals("AD")
            || upper.equals("ADS")
            || upper.contains("SPONSORED")
            || upper.contains("MULTI_ADS")
            || upper.contains("INSTREAM")
            || upper.contains("IN_STREAM")
            || upper.contains("AD_BREAK")
            || upper.contains("COMMERCIAL_BREAK")
            || upper.contains("VIDEO_AD")
            || upper.contains("REELS_AD")
            || upper.contains("REEL_AD")
            || upper.contains("STORY_AD")
            || upper.contains("STORIES_AD")
            || upper.contains("WATCH_AD")
            || upper.contains("FEED_AD")
            || (upper.endsWith("_AD") && !upper.startsWith("NO_"))
            || (upper.endsWith("_ADS") && !upper.startsWith("NO_"))
            || upper.contains("MID_ROLL")
            || upper.contains("PRE_ROLL")
            || upper.contains("POST_ROLL")
            || upper.contains("PROMOTED")
            || upper.contains("AD_UNIT")
            || upper.contains("ADVERTISEMENT");
    }

    private static boolean isAdUnitName(String lower) {
        return lower.contains("multiads")
            || lower.contains("sponsored")
            || lower.contains("adfeedunit")
            || lower.contains("adstory")
            || lower.contains("ad_story")
            || lower.contains("commercialbreak")
            || lower.contains("adbreak")
            || lower.contains("instream")
            || lower.contains("in_stream")
            || lower.contains("videoad")
            || lower.contains("video_ad")
            || lower.contains("reelsad")
            || lower.contains("reelad")
            || lower.contains("reels_ad")
            || lower.contains("storyad")
            || lower.contains("storiesad")
            || lower.contains("stories_ad")
            || lower.contains("story_ad")
            || lower.contains("watchad")
            || lower.contains("watch_ad")
            || lower.contains("feed_ad")
            || lower.contains("midroll")
            || lower.contains("preroll")
            || lower.contains("postroll")
            || lower.contains("promoted")
            || lower.contains("leadgen")
            || lower.contains("adunit")
            || lower.contains("advertisement");
    }

    private static boolean isSponsoredObject(Object obj) {
        if (obj == null) return false;
        Class<?> cls = obj.getClass();
        Method[] methods = SPONSORED_METHOD_CACHE.get(cls);
        if (methods == null) {
            java.util.List<Method> found = new java.util.ArrayList<>(4);
            for (Method m : cls.getMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                String name = m.getName();
                if ("getSponsoredData".equals(name)
                    || "isSponsored".equals(name)
                    || "isSponsoredContent".equals(name)
                    || "getAdInfo".equals(name)) {
                    m.setAccessible(true);
                    found.add(m);
                }
            }
            methods = found.isEmpty() ? EMPTY_METHODS : found.toArray(new Method[0]);
            SPONSORED_METHOD_CACHE.put(cls, methods);
        }
        for (Method m : methods) {
            try {
                Object val = m.invoke(obj);
                if (val instanceof Boolean) {
                    if ((Boolean) val) return true;
                } else if (val != null) {
                    return true;
                }
            } catch (Throwable ignored) {
                // Ignore inaccessible/throwing getters.
            }
        }
        return false;
    }

    private static String extractCategory(Object edge) {
        try {
            Class<?> cls = edge.getClass();
            Method m = edgeCategoryMethod;
            if (m == null || !m.getDeclaringClass().isInstance(edge)) {
                m = EDGE_CATEGORY_CACHE.get(cls);
                if (m == null) {
                    try {
                        m = cls.getMethod("Crg");
                    } catch (NoSuchMethodException ignored) {
                        try {
                            m = cls.getMethod("getCategory");
                        } catch (NoSuchMethodException ignored2) {
                            for (Method candidate : cls.getMethods()) {
                                if (candidate.getParameterTypes().length == 0
                                    && candidate.getReturnType().getSimpleName().contains("Category")) {
                                    m = candidate;
                                    break;
                                }
                            }
                        }
                    }
                    if (m != null) {
                        m.setAccessible(true);
                        EDGE_CATEGORY_CACHE.put(cls, m);
                        edgeCategoryMethod = m;
                    }
                }
            }
            if (m == null) return null;
            Object cat = m.invoke(edge);
            return cat != null ? extractCategoryValue(cat) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractCategoryValue(Object cat) {
        if (cat == null) return null;
        try {
            if (cat instanceof Enum<?>) {
                return ((Enum<?>) cat).name();
            }
            Field f = categoryServerValueField;
            if (f == null || !f.getDeclaringClass().isInstance(cat)) {
                try {
                    f = cat.getClass().getField("serverValue");
                } catch (NoSuchFieldException ignored) {
                    try {
                        f = cat.getClass().getDeclaredField("serverValue");
                        f.setAccessible(true);
                    } catch (NoSuchFieldException ignored2) {
                        f = null;
                    }
                }
                if (f != null) {
                    categoryServerValueField = f;
                }
            }
            if (f != null) {
                Object val = f.get(cat);
                if (val != null) return val.toString();
            }
            return cat.toString();
        } catch (Throwable ignored) {
            return cat.toString();
        }
    }

    private static Object extractFeedUnit(Object edge) {
        try {
            Method m = edgeUnitMethod;
            if (m == null) {
                m = edge.getClass().getMethod("A05");
                edgeUnitMethod = m;
            }
            return m.invoke(edge);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractUnitName(Object unit) {
        String className = unit.getClass().getSimpleName();
        try {
            Method m = unitTypeNameMethod;
            if (m == null || !m.getDeclaringClass().isInstance(unit)) {
                m = unit.getClass().getMethod("getTypeName");
                unitTypeNameMethod = m;
            }
            Object tn = m.invoke(unit);
            if (tn instanceof String && !((String) tn).isEmpty()) {
                return className + " " + tn;
            }
        } catch (Throwable ignored) {
            // Class name alone is sufficient.
        }
        return className;
    }
}
