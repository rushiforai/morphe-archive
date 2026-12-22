package dev.jason.gboardpatches.extension.emojikitchenbrowse;

import android.content.SharedPreferences;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

public final class GboardEmojiKitchenBrowseRuntime {
    private GboardEmojiKitchenBrowseRuntime() {
    }

    public static Object applyOverriddenFlagValue(String flagName, Object stockResult) {
        try {
            if (!GboardEmojiKitchenBrowsePolicy.EMOJI_KITCHEN_BROWSE_FLAG.equals(flagName)
                    || !Boolean.FALSE.equals(stockResult)) {
                return stockResult;
            }
            SharedPreferences preferences = GboardFlagRuntimeContext.preferencesOrNull();
            return preferences == null
                    ? stockResult
                    : applyOverriddenFlagValue(flagName, stockResult, preferences);
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    static Object applyOverriddenFlagValue(
            String flagName,
            Object stockResult,
            SharedPreferences preferences) {
        return GboardEmojiKitchenBrowsePolicy.maybeForceFlag(
                flagName,
                stockResult,
                GboardEmojiKitchenBrowseSettings.readEnabled(preferences));
    }
}