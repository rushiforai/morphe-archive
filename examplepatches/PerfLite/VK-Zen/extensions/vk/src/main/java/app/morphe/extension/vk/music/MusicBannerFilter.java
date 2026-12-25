package app.morphe.extension.vk.music;

import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MusicBannerFilter {
    private static final String TAG = "MorpheMusicBanner";

    private static final String[] SUBSCRIPTION_KEYWORDS = {
            "подписк",
            "подключить",
            "оформить",
            "music_subscription",
            "vk_music",
            "vkcombo",
            "combo.vk",
            "subscription",
            "buy_music",
            "music_promo",
            "audio_promo",
            "0 ₽",
            "0\u2009₽",
            "0₽",
            "0р",
            "1 ₽",
            "1\u2009₽",
            "1₽"
    };

    /**
     * Removes music subscription promo banners from BannerBlockTransformer results.
     */
    public static List<?> filterBanners(List<?> items) {
        if (items == null || items.isEmpty()) return items;
        ArrayList<Object> result = null;
        for (int i = 0; i < items.size(); i++) {
            Object item = items.get(i);
            if (item != null && isPlaceholderBlock(item)) {
                if (isSubscriptionBanner(item)) {
                    Log.d(TAG, "Dropped music subscription banner: " + describe(item));
                    if (result == null) {
                        result = new ArrayList<>(items.size());
                        for (int j = 0; j < i; j++) {
                            result.add(items.get(j));
                        }
                    }
                    continue;
                }
            }
            if (result != null) {
                result.add(item);
            }
        }
        return result != null ? result : items;
    }

    private static boolean isPlaceholderBlock(Object item) {
        return item.getClass().getName().endsWith("UIBlockPlaceholder");
    }

    private static boolean isSubscriptionBanner(Object item) {
        String text = describe(item).toLowerCase(Locale.ROOT);
        for (String kw : SUBSCRIPTION_KEYWORDS) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private static String describe(Object item) {
        StringBuilder sb = new StringBuilder();
        try {
            Class<?> c = item.getClass();
            while (c != null && c != Object.class) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        Object v = f.get(item);
                        if (v instanceof String && !((String) v).isEmpty()) {
                            sb.append(f.getName()).append('=').append(v).append(' ');
                        }
                    } else if (List.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object v = f.get(item);
                        if (v instanceof List) {
                            for (Object elem : (List<?>) v) {
                                if (elem != null) {
                                    sb.append(extractActionStrings(elem)).append(' ');
                                }
                            }
                        }
                    } else if (f.getType().getName().contains("UIBlockAction")) {
                        f.setAccessible(true);
                        Object v = f.get(item);
                        if (v != null) {
                            sb.append(extractActionStrings(v)).append(' ');
                        }
                    }
                }
                c = c.getSuperclass();
            }
        } catch (Throwable ignored) {}
        return sb.toString();
    }

    private static String extractActionStrings(Object action) {
        StringBuilder sb = new StringBuilder();
        try {
            Class<?> c = action.getClass();
            while (c != null && c != Object.class) {
                for (Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        Object v = f.get(action);
                        if (v instanceof String && !((String) v).isEmpty()) {
                            sb.append(v).append(' ');
                        }
                    }
                }
                c = c.getSuperclass();
            }
        } catch (Throwable ignored) {}
        return sb.toString();
    }
}
