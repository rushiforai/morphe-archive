package app.morphe.extension.yahoofantasy.patches;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.yahoofantasy.settings.Settings;

/**
 * Removes items from the list of the app's home screen before it is shown. Each item has
 * a key naming what it is, such as "MerchandisingBanner".
 */
@SuppressWarnings("unused")
public final class HomeItemsPatch {
    /**
     * @return If this patch was included during patching.
     */
    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /** Keys of the promo banners: the banner row and the Fantasy Plus card. */
    private static final String[] PROMO_BANNER_KEYS = {
            "MerchandisingBanner",
            "MerchandisingSpotlightBanner",
            "SubscriptionPromotionalCard",
    };

    /**
     * Injection point. Called with the coin balance shown next to the profile picture at the top
     * of the screen, which opens the shop. Without a balance only the picture is shown.
     */
    public static String coinBalance(String balance) {
        return Settings.HIDE_SHOP_BUTTON.get() ? null : balance;
    }

    /**
     * Injection point. Called with the list of items the home screen is about to show.
     */
    public static void filterItems(List<Object> items) {
        try {
            Iterator<Object> iterator = items.iterator();
            while (iterator.hasNext()) {
                Object item = iterator.next();
                String key = keyOf(item);
                if (key == null) continue;
                if (isHidden(key) || HideSportsPatch.isHidden(key) || isEmptyNewsCarousel(key, item)) iterator.remove();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "filterItems failure", ex);
        }
    }

    /**
     * If the item is the "Top Fantasy News" carousel and has no articles left, because those of
     * hidden sports were removed. Without this, its title would stay with nothing under it.
     */
    private static boolean isEmptyNewsCarousel(String key, Object item) {
        if (!key.equals("Dashboard_NewsCarousel")) return false;
        try {
            for (Field field : item.getClass().getDeclaredFields()) {
                if (!List.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object value = field.get(item);
                return value instanceof List && ((List<?>) value).isEmpty();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "isEmptyNewsCarousel failure", ex);
        }
        return false;
    }

    private static boolean isHidden(String key) {
        if (Settings.HIDE_PROMO_BANNERS.get()) {
            for (String promo : PROMO_BANNER_KEYS) {
                if (key.equals(promo)) return true;
            }
        }
        return false;
    }

    /**
     * The key of a home item: the String that its no-argument String methods return
     * and that is not empty. Items have a key method, and a second method that
     * returns null or another name.
     */
    private static String keyOf(Object item) {
        String found = null;
        for (Method method : item.getClass().getMethods()) {
            if (method.getParameterTypes().length != 0 || method.getReturnType() != String.class) continue;
            if (method.getDeclaringClass() == Object.class || method.getName().equals("toString")) continue;
            try {
                String value = (String) method.invoke(item);
                if (value != null && !value.isEmpty() && isKnownKey(value)) return value;
                if (value != null && found == null) found = value;
            } catch (Exception ignored) {
            }
        }
        return found;
    }

    private static boolean isKnownKey(String value) {
        for (String promo : PROMO_BANNER_KEYS) {
            if (promo.equals(value)) return true;
        }
        return false;
    }
}
