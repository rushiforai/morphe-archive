package dev.jason.gboardpatches.extension.clipboardcontentlimit;

import android.content.Context;
import android.content.SharedPreferences;
import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

@SuppressWarnings("unused")
public final class GboardClipboardContentLimitRuntime {
    private GboardClipboardContentLimitRuntime() {}

    public static Object applyOverriddenFlagValue(String flagName, Object stockResult) {
        try {
            if (!GboardClipboardContentLimitPolicy.TEXT_CLIP_ITEM_CHAR_LIMIT.equals(flagName)
                    || !(stockResult instanceof Long)) {
                return stockResult;
            }
            return applyOverriddenFlagValue(flagName, stockResult, GboardFlagRuntimeContext.resolveContext());
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    static Object applyOverriddenFlagValue(String flagName, Object stockResult, Context context) {
        if (!GboardClipboardContentLimitPolicy.TEXT_CLIP_ITEM_CHAR_LIMIT.equals(flagName)
                || !(stockResult instanceof Long) || !GboardFlagRuntimeContext.isUserUnlocked(context)) {
            return stockResult;
        }
        try {
            return applyOverriddenFlagValue(flagName, stockResult,
                    GboardClipboardContentLimitSettings.preferences(context));
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    static Object applyOverriddenFlagValue(String flagName, Object stockResult, SharedPreferences preferences) {
        return GboardClipboardContentLimitPolicy.maybeOverride(flagName, stockResult,
                GboardClipboardContentLimitSettings.resolveEffectiveMaxCharacters(preferences));
    }
}
