package dev.jason.gboardpatches.extension.disablegifsstickers;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettings;

public final class GboardDisableGifsStickersRuntime {
    private static final String IMMUTABLE_SET_CLASS = "xaf";
    private static final String IMMUTABLE_SET_COPY_METHOD = "n";

    private GboardDisableGifsStickersRuntime() {
    }

    public static Object applyFlagValue(String flagName, Object stockResult) {
        try {
            if (!GboardDisableGifsStickersPolicy.isTargetFlagName(flagName)
                    || !(stockResult instanceof Boolean)) {
                return stockResult;
            }
            Context context = GboardFlagRuntimeContext.resolveContext();
            SharedPreferences preferences = context != null
                    ? GboardFlagRuntimeContext.preferencesOrNull(context)
                    : GboardFlagRuntimeContext.preferencesOrNull();
            if (preferences == null || !GboardDisableGifsStickersSettings.readEnabled(preferences)) {
                return stockResult;
            }
            boolean blockGifs = true;
            boolean blockStickers = true;
            if (context != null) {
                Set<String> hiddenTabs = GboardSymbolFooterOrderSettings.readHiddenTabs(context);
                blockGifs = hiddenTabs.contains(
                        GboardSymbolFooterOrderSettings.SYMBOL_FOOTER_TAB_GIF);
                blockStickers = hiddenTabs.contains(
                        GboardSymbolFooterOrderSettings.SYMBOL_FOOTER_TAB_STICKER);
            }
            return GboardDisableGifsStickersPolicy.maybeOverrideFlag(
                    flagName, stockResult, blockGifs, blockStickers);
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    static Object applyFlagValue(
            String flagName,
            Object stockResult,
            SharedPreferences preferences) {
        try {
            if (!GboardDisableGifsStickersPolicy.isTargetFlagName(flagName)
                    || !(stockResult instanceof Boolean)
                    || preferences == null) {
                return stockResult;
            }
            return GboardDisableGifsStickersPolicy.maybeOverrideFlag(
                    flagName,
                    stockResult,
                    GboardDisableGifsStickersSettings.readEnabled(preferences));
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    static Object applyFlagValue(
            String flagName,
            Object stockResult,
            SharedPreferences preferences,
            Set<String> hiddenTabs) {
        try {
            if (!GboardDisableGifsStickersPolicy.isTargetFlagName(flagName)
                    || !(stockResult instanceof Boolean)
                    || preferences == null
                    || !GboardDisableGifsStickersSettings.readEnabled(preferences)) {
                return stockResult;
            }
            boolean blockGifs = hiddenTabs != null
                    && hiddenTabs.contains(GboardSymbolFooterOrderSettings.SYMBOL_FOOTER_TAB_GIF);
            boolean blockStickers = hiddenTabs != null
                    && hiddenTabs.contains(
                            GboardSymbolFooterOrderSettings.SYMBOL_FOOTER_TAB_STICKER);
            return GboardDisableGifsStickersPolicy.maybeOverrideFlag(
                    flagName, stockResult, blockGifs, blockStickers);
        } catch (Throwable ignored) {
            return stockResult;
        }
    }

    public static boolean isEnabled(Context context) {
        try {
            SharedPreferences preferences = context != null
                    ? GboardFlagRuntimeContext.preferencesOrNull(context)
                    : GboardFlagRuntimeContext.preferencesOrNull();
            if (preferences == null && context != null) {
                preferences = GboardFlagRuntimeContext.preferencesOrNull();
            }
            return preferences != null
                    && GboardDisableGifsStickersSettings.readEnabled(preferences);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Object filterOrderCatalog(Context context, Object original) {
        try {
            if (!(original instanceof Collection<?> stock) || !isEnabled(context)) {
                return original;
            }
            boolean blockGifs = true;
            boolean blockStickers = true;
            if (context != null) {
                Set<String> hiddenTabs = GboardSymbolFooterOrderSettings.readHiddenTabs(context);
                blockGifs = hiddenTabs.contains(
                        GboardSymbolFooterOrderSettings.SYMBOL_FOOTER_TAB_GIF);
                blockStickers = hiddenTabs.contains(
                        GboardSymbolFooterOrderSettings.SYMBOL_FOOTER_TAB_STICKER);
            }
            if (!blockGifs && !blockStickers) {
                return original;
            }
            List<Object> filtered = new ArrayList<>(stock.size());
            boolean removed = false;
            for (Object item : stock) {
                if (GboardDisableGifsStickersPolicy.isHiddenAccessPoint(
                        item, blockGifs, blockStickers)) {
                    removed = true;
                } else {
                    filtered.add(item);
                }
            }
            if (!removed) {
                return original;
            }
            Class<?> catalog = Class.forName(
                    IMMUTABLE_SET_CLASS,
                    false,
                    original.getClass().getClassLoader());
            Method copy = catalog.getDeclaredMethod(IMMUTABLE_SET_COPY_METHOD, Collection.class);
            copy.setAccessible(true);
            Object rebuilt = copy.invoke(null, filtered);
            return rebuilt != null ? rebuilt : original;
        } catch (Throwable ignored) {
            return original;
        }
    }
}
