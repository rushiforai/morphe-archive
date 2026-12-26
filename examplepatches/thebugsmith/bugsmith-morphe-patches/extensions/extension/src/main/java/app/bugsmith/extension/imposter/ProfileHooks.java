package app.bugsmith.extension.imposter;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Adapty hands the React Native JS layer a JSON profile serialized from AdaptyProfile fields.
 * This helper wraps the profile's access-levels map (com.adapty.utils.ImmutableMap) so it also
 * contains an active premium access level, which is what the app's premium checks read
 * (profile.accessLevels[premiumAccessLevelId].isActive). The map keeps any real entries and adds
 * the premium id plus a few common aliases so whichever id the app looks up resolves as active.
 *
 * Lives in the extension dex so it is merged into the patched app; everything is reflection because
 * Adapty SDK classes are not on the extension's compile classpath.
 */
public final class ProfileHooks {
    private static final String ACCESS_LEVEL_CLASS = "com.adapty.models.AdaptyProfile$AccessLevel";
    private static final String MAP_CLASS = "com.adapty.utils.ImmutableMap";
    private static final String MAP_GETTER = "getMap$adapty_release";
    private static final String[] PREMIUM_IDS = {
        "premium", "pro", "premium_access", "premium_access_level", "full_access", "full",
        "vip", "lifetime", "premium_plan", "premium_subscription", "premium_plus", "plus", "paid"
    };
    private static final String START = "2024-01-01T00:00:00Z";
    private static final String EXPIRES = "2099-12-31T23:59:59Z";

    private ProfileHooks() {
    }

    public static Object withPremium(Object original) {
        try {
            Map<Object, Object> entries = new HashMap<>();
            if (original != null) {
                try {
                    Method getter = original.getClass().getMethod(MAP_GETTER);
                    getter.setAccessible(true);
                    Object current = getter.invoke(original);
                    if (current instanceof Map) {
                        entries.putAll((Map<?, ?>) current);
                    }
                } catch (Throwable ignored) {
                    // An unknown map shape: drop the existing entries and still supply premium below.
                }
            }

            Constructor<?> accessLevelCtor = Class.forName(ACCESS_LEVEL_CLASS).getDeclaredConstructor(
                String.class, boolean.class, String.class, String.class, String.class,
                String.class, String.class, String.class, String.class, boolean.class,
                String.class, boolean.class, String.class, String.class, String.class,
                boolean.class, boolean.class, String.class, String.class
            );
            accessLevelCtor.setAccessible(true);
            for (String id : PREMIUM_IDS) {
                Object level = accessLevelCtor.newInstance(
                    id, true, "premium", null, "play_store",
                    START, START, START, EXPIRES, true, null, false, null, null, null,
                    true, false, null, null
                );
                entries.put(id, level);
            }

            Constructor<?> mapCtor = Class.forName(MAP_CLASS).getDeclaredConstructor(Map.class);
            mapCtor.setAccessible(true);
            return mapCtor.newInstance(entries);
        } catch (Throwable ignored) {
            return original;
        }
    }
}
