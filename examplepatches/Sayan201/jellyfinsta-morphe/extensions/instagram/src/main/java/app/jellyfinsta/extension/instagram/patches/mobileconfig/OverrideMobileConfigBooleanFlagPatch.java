/*
 * Copyright (C) 2026 brosssh / Jellyfinsta
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.patches.mobileconfig;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.Logger;

@SuppressWarnings("unused")
public final class OverrideMobileConfigBooleanFlagPatch {
    private static final Map<String, Boolean> OVERRIDES;

    // Populated at patch time.
    // The BOGUS key ensures clinit has enough local registers without cloning.
    static {
        OVERRIDES = new HashMap<>();

        OVERRIDES.put("BOGUS", true);
    }

    public static long getMobileConfigFlagId(long mobileConfigSpecifier) {
        long shifted = mobileConfigSpecifier >>> 16;
        boolean flag = ((mobileConfigSpecifier >>> 62) & 1L) == 1L;
        return flag ? (shifted & 0xffff) : (shifted & 0xfff);
    }

    // Injection point
    public static Boolean overrideBooleanFlag(
            long mobileConfigSpecifier,
            int mobileConfigCategoryId
    ) {
        String configId = mobileConfigCategoryId + "::" + getMobileConfigFlagId(mobileConfigSpecifier);
        Boolean override = OVERRIDES.getOrDefault(configId, null);
        if (override != null) {
            Logger.printInfo(() -> "Overriding flag " + configId + " -> " + override + ". Original config: " + mobileConfigSpecifier);
        }
        return override;
    }
}
