package app.morphe.extension.shared.patches;

import java.lang.reflect.Field;
import app.morphe.extension.shared.Logger;

/**
 * Extension bridge for Google Photos Bento Account Menu decoration:
 * Resolves genuine Google One subscription entitlement from the active account
 * and provides the badge text ("Pro") when GMS In-App Reach is unavailable.
 */
public final class BentoDecorationPatch {
    private static volatile Field isG1Field = null;

    private BentoDecorationPatch() {}

    /** Bound at patch time by GmsCoreAvatar to the active account's isG1Account boolean field. */
    private static String getBoundIsG1FieldName() {
        return "";
    }

    /**
     * Inspects the active account object and returns the genuine subscription badge text.
     * Returns null if the account is not a Google One account.
     */
    public static String getBadgeText(Object accountObj) {
        if (accountObj == null) {
            return null;
        }

        try {
            if (!isGoogleOneAccount(accountObj)) {
                Logger.printDebug(() -> "Active account is not Google One subscribed, omitting badge.");
                return null;
            }

            Logger.printInfo(() -> "Genuine Google One subscription active. Providing Pro badge.");
            return "Pro";
        } catch (Throwable t) {
            Logger.printException(() -> "Error evaluating Google One status in Bento menu", t);
            return null;
        }
    }

    private static boolean isGoogleOneAccount(Object accountObj) {
        if (accountObj == null) return false;

        Field cached = isG1Field;
        if (cached != null && cached.getDeclaringClass().isInstance(accountObj)) {
            try {
                return cached.getBoolean(accountObj);
            } catch (Throwable ignored) {}
        }

        try {
            Class<?> clazz = accountObj.getClass();
            String boundName = getBoundIsG1FieldName();
            if (boundName != null && !boundName.isEmpty()) {
                try {
                    Field f = clazz.getDeclaredField(boundName);
                    if (f.getType() == boolean.class) {
                        f.setAccessible(true);
                        isG1Field = f;
                        return f.getBoolean(accountObj);
                    }
                } catch (NoSuchFieldException ignored) {}
            }

            // Legacy fallback if patch-time binding was unavailable
            try {
                Field f = clazz.getDeclaredField("d");
                if (f.getType() == boolean.class) {
                    f.setAccessible(true);
                    isG1Field = f;
                    return f.getBoolean(accountObj);
                }
            } catch (NoSuchFieldException ignored) {}
        } catch (Throwable t) {
            Logger.printException(() -> "Failed to inspect account fields", t);
        }

        return false;
    }
}
