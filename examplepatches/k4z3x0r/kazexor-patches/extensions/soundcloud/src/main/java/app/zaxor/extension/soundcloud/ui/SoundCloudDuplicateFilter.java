// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudDuplicateFilter.java
// Java / Android API 26+ / Filters duplicate recommendations and promoted/ad sections in Home & Search
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import app.zaxor.extension.soundcloud.SoundCloudGo;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudDuplicateFilter {

    private static final Pattern NON_ALNUM = Pattern.compile("[^\\p{L}\\p{N}]+");

    private SoundCloudDuplicateFilter() {
    }

    /**
     * Filters promoted/ad/upsell sections before {@code SectionsViewStateKt.e(...)} creates UI items
     * and dividers so no empty gaps remain.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List filterSections(List sections) {
        if (sections == null || sections.isEmpty()) {
            return sections;
        }
        boolean dropPromoted = SoundCloudSettings.isActive("hide_feed_promoted") || SoundCloudGo.shouldDisableAds();
        boolean dropAds = SoundCloudGo.shouldDisableAds() || SoundCloudGo.shouldBlockInAppPromos();
        boolean dropUpsell = SoundCloudGo.shouldHideUpsells() || SoundCloudGo.shouldBlockInAppPromos();
        if (!dropPromoted && !dropAds && !dropUpsell) {
            return sections;
        }
        try {
            ArrayList filtered = null;
            for (int i = 0; i < sections.size(); i++) {
                Object sec = sections.get(i);
                if (sec != null && shouldDropSectionClass(sec.getClass().getName(), dropPromoted, dropAds, dropUpsell)) {
                    if (filtered == null) {
                        filtered = new ArrayList(sections.size());
                        for (int j = 0; j < i; j++) filtered.add(sections.get(j));
                    }
                    continue;
                }
                if (filtered != null) filtered.add(sec);
            }
            return filtered != null ? filtered : sections;
        } catch (Throwable ignored) {
            return sections;
        }
    }

    public static boolean shouldDropSectionClass(String className, boolean dropPromoted, boolean dropAds, boolean dropUpsell) {
        if (className == null) return false;
        if (dropPromoted && className.endsWith("Section$PromotedTrack")) return true;
        if (dropAds && className.endsWith("Section$BannerAdPlaceholder")) return true;
        if (dropUpsell && (className.endsWith("Section$UpsellPlaceholder") || className.endsWith("Section$PromoCampaign"))) {
            return true;
        }
        return false;
    }

    /** Deduplicates Home SDUI view lists in-place when Hide Duplicate Recommendations is active. */
    @SuppressWarnings("rawtypes")
    public static void filterHomeViews(ArrayList views) {
        if (views == null || views.size() < 2 || !SoundCloudSettings.isActive("hide_duplicate_recommendations")) {
            return;
        }
        try {
            Set<String> seenKeys = new HashSet<>(views.size() * 2);
            Iterator it = views.iterator();
            while (it.hasNext()) {
                Object item = it.next();
                String key = dedupeKeyForItem(item);
                if (key != null && !seenKeys.add(key)) {
                    it.remove();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Deduplicates {@code Section} entity lists in {@code SectionsViewStateKt.e(...)}. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static List filterSectionEntities(List entities) {
        if (entities == null || entities.size() < 2 || !SoundCloudSettings.isActive("hide_duplicate_recommendations")) {
            return entities;
        }
        try {
            Set<String> seenKeys = new HashSet<>(entities.size() * 2);
            ArrayList filtered = null;
            for (int i = 0; i < entities.size(); i++) {
                Object item = entities.get(i);
                String key = dedupeKeyForItem(item);
                if (key != null && !seenKeys.add(key)) {
                    if (filtered == null) {
                        filtered = new ArrayList(entities.size());
                        for (int j = 0; j < i; j++) filtered.add(entities.get(j));
                    }
                    continue;
                }
                if (filtered != null) filtered.add(item);
            }
            return filtered != null ? filtered : entities;
        } catch (Throwable ignored) {
            return entities;
        }
    }

    public static String normalizeTrackKey(String title, String creator) {
        if (title == null) return null;
        String t = NON_ALNUM.matcher(title.toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
        if (t.length() < 3) return null;
        String c = creator == null ? "" : NON_ALNUM.matcher(creator.toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
        return c.isEmpty() ? t : (t + "|" + c);
    }

    private static String dedupeKeyForItem(Object item) {
        if (item == null) return null;
        Object trackItem = extractTrackItem(item, 0);
        if (trackItem == null) return null;
        String title = invokeString(trackItem, "getTitle");
        String creator = invokeString(trackItem, "getCreatorName");
        String normalized = normalizeTrackKey(title, creator);
        if (normalized != null) {
            return "t:" + normalized;
        }
        Object urn = invokeNoArg(trackItem, "getUrn");
        if (urn != null) {
            String content = invokeString(urn, "getContent");
            return "u:" + (content != null ? content : urn.toString());
        }
        return null;
    }

    private static Object extractTrackItem(Object obj, int depth) {
        if (obj == null || depth > 2) return null;
        String name = obj.getClass().getName();
        if (name.endsWith(".TrackItem") || name.endsWith("TrackItem")) {
            return obj;
        }
        for (Field f : obj.getClass().getDeclaredFields()) {
            Class<?> ft = f.getType();
            if (ft.isPrimitive() || ft == String.class) continue;
            String fn = ft.getName();
            if (fn.endsWith(".TrackItem") || fn.endsWith("SDUIView") || fn.endsWith("SDUIView$Track")) {
                try {
                    f.setAccessible(true);
                    Object nested = f.get(obj);
                    Object found = extractTrackItem(nested, depth + 1);
                    if (found != null) return found;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String name) {
        try {
            Method m = target.getClass().getMethod(name);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String invokeString(Object target, String name) {
        Object v = invokeNoArg(target, name);
        return v instanceof String ? (String) v : null;
    }
}
