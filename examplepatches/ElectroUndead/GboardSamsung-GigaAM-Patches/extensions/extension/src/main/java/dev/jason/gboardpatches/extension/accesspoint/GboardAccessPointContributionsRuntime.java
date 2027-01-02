package dev.jason.gboardpatches.extension.accesspoint;

import android.content.Context;
import android.util.Log;
import dev.jason.gboardpatches.extension.editingaccesspoints.GboardEditingAccessPointsContribution;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;
import dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarLanguageNavigator;

import dev.jason.gboardpatches.extension.disablegifsstickers.GboardDisableGifsStickersRuntime;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarToggleAccessPointContribution;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsAccessPointContribution;
import dev.jason.gboardpatches.extension.typingstats.GboardTypingStatsAccessPointContribution;
import dev.jason.gboardpatches.extension.autofill.GboardAutofillAccessPointContribution;
import dev.jason.gboardpatches.extension.websearch.GboardFloatingWebSearchAccessPointContribution;

public final class GboardAccessPointContributionsRuntime {
    private static final String TAG = "GboardPatches";
    private static final Map<Object, WeakReference<Context>> CONTROLLERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile String lastLocalizedTag = null;
    private static volatile WeakReference<Object> activeControllerRef;

    public static Object activeController() {
        WeakReference<Object> ref = activeControllerRef;
        return ref != null ? ref.get() : null;
    }

    private GboardAccessPointContributionsRuntime() {
    }

    public static Object includeOrderCatalog(Context context, Object original) {
        Object result = original;
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO)) {
                result = GboardManualIncognitoRuntime.includeAccessPointInOrderCatalog(
                        context, result);
            }
        } catch (Throwable failure) {
            logFailure("Manual Incognito catalog contribution failed", failure);
        }
        try {
            if (hasFeature(context,
                    GboardPatchesFeatureAvailability.FEATURE_FLOATING_WEB_SEARCH)) {
                result = GboardFloatingWebSearchAccessPointContribution.INSTANCE
                        .extendOrderCatalog(context, result);
            }
        } catch (Throwable failure) {
            logFailure("Floating Web Search catalog contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_EDITING_ACCESS_POINTS)) {
                result = GboardEditingAccessPointsContribution.INSTANCE
                        .extendOrderCatalog(context, result);
            }
        } catch (Throwable failure) {
            logFailure("Editing buttons catalog contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_TEXT_SHORTCUTS)) {
                result = GboardTextShortcutsAccessPointContribution.INSTANCE
                        .extendOrderCatalog(context, result);
            }
        } catch (Throwable failure) {
            logFailure("Text shortcuts catalog contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_TYPING_STATS)) {
                result = GboardTypingStatsAccessPointContribution.INSTANCE
                        .extendOrderCatalog(context, result);
            }
        } catch (Throwable failure) {
            logFailure("Typing stats catalog contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_AUTOFILL_TOOLBAR_BUTTON)) {
                result = GboardAutofillAccessPointContribution.INSTANCE
                        .extendOrderCatalog(context, result);
            }
        } catch (Throwable failure) {
            logFailure("Autofill toolbar catalog contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR)) {
                result = GboardSecondToolbarToggleAccessPointContribution.INSTANCE
                        .extendOrderCatalog(context, result);
            }
        } catch (Throwable failure) {
            logFailure("Second Toolbar catalog contribution failed", failure);
        }
        try {
            result = GboardGigaAmAccessPointContribution.INSTANCE
                    .extendOrderCatalog(context, result);
        } catch (Throwable failure) {
            logFailure("GigaAM catalog contribution failed", failure);
        }
        try {
            result = GboardTtsAccessPointContribution.INSTANCE
                    .extendOrderCatalog(context, result);
        } catch (Throwable failure) {
            logFailure("TTS catalog contribution failed", failure);
        }
        try {
            result = GboardPatchesSettingsAccessPointContribution.INSTANCE
                    .extendOrderCatalog(context, result);
        } catch (Throwable failure) {
            logFailure("Gboard Patches settings catalog contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_DISABLE_GIFS_STICKERS)) {
                result = GboardDisableGifsStickersRuntime.filterOrderCatalog(context, result);
            }
        } catch (Throwable failure) {
            logFailure("Disable GIFs & Stickers catalog filter failed", failure);
        }
        return result;
    }

    public static void afterControllerCreated(Object controller, Context context) {
        if (controller != null) {
            activeControllerRef = new WeakReference<>(controller);
        }
        if (controller != null && context != null) {
            CONTROLLERS.put(controller, new WeakReference<>(context));
            String tag = GboardSpacebarLanguageNavigator.resolveCurrentLanguageTag(context);
            if (tag != null && !tag.isEmpty()) {
                lastLocalizedTag = tag;
            }
        }
        try {
            synchronizeControllerOrderCatalog(controller, context);
        } catch (Throwable failure) {
            logFailure("Access Point controller catalog synchronization failed", failure);
            return;
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO)) {
                GboardManualIncognitoRuntime.afterAccessPointControllerCreated(
                        controller, context);
            }
        } catch (Throwable failure) {
            logFailure("Manual Incognito controller contribution failed", failure);
        }
        try {
            if (hasFeature(context,
                    GboardPatchesFeatureAvailability.FEATURE_FLOATING_WEB_SEARCH)) {
                GboardFloatingWebSearchAccessPointContribution.INSTANCE.register(
                        controller, context);
            }
        } catch (Throwable failure) {
            logFailure("Floating Web Search controller contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_EDITING_ACCESS_POINTS)) {
                GboardEditingAccessPointsContribution.INSTANCE.register(controller, context);
            }
        } catch (Throwable failure) {
            logFailure("Editing buttons controller contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_TEXT_SHORTCUTS)) {
                GboardTextShortcutsAccessPointContribution.INSTANCE.register(controller, context);
            }
        } catch (Throwable failure) {
            logFailure("Text shortcuts controller contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_TYPING_STATS)) {
                GboardTypingStatsAccessPointContribution.INSTANCE.register(controller, context);
            }
        } catch (Throwable failure) {
            logFailure("Typing stats controller contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_AUTOFILL_TOOLBAR_BUTTON)) {
                GboardAutofillAccessPointContribution.INSTANCE.register(controller, context);
            }
        } catch (Throwable failure) {
            logFailure("Autofill toolbar controller contribution failed", failure);
        }
        try {
            if (hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR)) {
                GboardSecondToolbarToggleAccessPointContribution.INSTANCE.register(
                        controller, context);
            }
        } catch (Throwable failure) {
            logFailure("Second Toolbar controller contribution failed", failure);
        }
        try {
            GboardGigaAmAccessPointContribution.INSTANCE.register(controller, context);
        } catch (Throwable failure) {
            logFailure("GigaAM controller contribution failed", failure);
        }
        try {
            GboardTtsAccessPointContribution.INSTANCE.register(controller, context);
        } catch (Throwable failure) {
            logFailure("TTS controller contribution failed", failure);
        }
        try {
            GboardPatchesSettingsAccessPointContribution.INSTANCE.register(controller, context);
        } catch (Throwable failure) {
            logFailure("Gboard Patches settings controller contribution failed", failure);
        }
    }

    public static String resolveKeyboardTileLabel(Context context, int resId) {
        try {
            String tag = GboardSpacebarLanguageNavigator.resolveCurrentLanguageTag(context);
            if (tag != null && !tag.isEmpty()) {
                String localized = GboardSettingsText.getInLanguage(resId, tag);
                if (localized != null && !localized.isEmpty()) {
                    return localized;
                }
                String english = GboardSettingsText.getInLanguage(resId, "en");
                if (english != null && !english.isEmpty()) {
                    return english;
                }
            }
        } catch (Throwable ignored) {
        }
        String english = GboardSettingsText.getInLanguage(resId, "en");
        return (english != null && !english.isEmpty())
                ? english
                : GboardSettingsText.get(context, resId);
    }

    public static void refreshLocalizedLabelsIfNeeded(Context context) {
        if (context == null) {
            return;
        }
        try {
            String tag = GboardSpacebarLanguageNavigator.resolveCurrentLanguageTag(context);
            if (tag == null || tag.isEmpty()) {
                tag = "en";
            }
            if (tag.equals(lastLocalizedTag)) {
                return;
            }
            lastLocalizedTag = tag;
            List<Map.Entry<Object, WeakReference<Context>>> snapshot;
            synchronized (CONTROLLERS) {
                snapshot = new ArrayList<>(CONTROLLERS.entrySet());
            }
            for (Map.Entry<Object, WeakReference<Context>> entry : snapshot) {
                Object controller = entry.getKey();
                Context ctrlCtx = entry.getValue() == null ? null : entry.getValue().get();
                if (controller == null) {
                    continue;
                }
                Context effective = ctrlCtx != null ? ctrlCtx : context;
                try {
                    if (hasFeature(effective, GboardPatchesFeatureAvailability.FEATURE_TEXT_SHORTCUTS)) {
                        GboardTextShortcutsAccessPointContribution.INSTANCE.register(controller, effective);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (hasFeature(effective, GboardPatchesFeatureAvailability.FEATURE_TYPING_STATS)) {
                        GboardTypingStatsAccessPointContribution.INSTANCE.register(controller, effective);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (hasFeature(effective, GboardPatchesFeatureAvailability.FEATURE_AUTOFILL_TOOLBAR_BUTTON)) {
                        GboardAutofillAccessPointContribution.INSTANCE.register(controller, effective);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (hasFeature(effective, GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR)) {
                        GboardSecondToolbarToggleAccessPointContribution.INSTANCE.register(controller, effective);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (hasFeature(effective, GboardPatchesFeatureAvailability.FEATURE_EDITING_ACCESS_POINTS)) {
                        GboardEditingAccessPointsContribution.INSTANCE.register(controller, effective);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (hasFeature(effective, GboardPatchesFeatureAvailability.FEATURE_FLOATING_WEB_SEARCH)) {
                        GboardFloatingWebSearchAccessPointContribution.INSTANCE.register(controller, effective);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    if (hasFeature(effective, GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO)) {
                        GboardManualIncognitoRuntime.afterAccessPointControllerCreated(controller, effective);
                    }
                } catch (Throwable ignored) {
                }
                try {
                    GboardTtsAccessPointContribution.INSTANCE.register(controller, effective);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static void synchronizeControllerOrderCatalog(Object controller, Context context)
            throws Throwable {
        if (controller == null || context == null) {
            return;
        }
        ClassLoader loader = controller.getClass().getClassLoader();
        Class<?> controllerType = Class.forName("myf", false, loader);
        Class<?> orderType = Class.forName("mxq", false, loader);
        Class<?> catalogType = Class.forName("xaf", false, loader);
        if (!controllerType.isInstance(controller)) {
            throw new IllegalArgumentException("Not the exact1853 AP controller");
        }
        Field orderHelperField = controllerType.getDeclaredField("g");
        if (orderHelperField.getType() != orderType) throw new NoSuchFieldException("myf.g:mxq");
        orderHelperField.setAccessible(true);
        Object orderHelper = orderHelperField.get(controller);
        if (orderHelper == null) {
            return;
        }
        Field masterCatalogField = orderType.getDeclaredField("b");
        if (masterCatalogField.getType() != catalogType) throw new NoSuchFieldException("mxq.b:xaf");
        masterCatalogField.setAccessible(true);
        Object stockCatalog = masterCatalogField.get(orderHelper);
        if (!(stockCatalog instanceof Set<?>) || !catalogType.isInstance(stockCatalog)) {
            throw new IllegalStateException("AP master catalog must be1853 immutable Set");
        }
        Object expandedCatalog = includeOrderCatalog(context, stockCatalog);
        if (!(expandedCatalog instanceof Set<?>) || !catalogType.isInstance(expandedCatalog)) {
            throw new IllegalStateException("AP contribution must retain1853 immutable Set");
        }
        if (expandedCatalog != stockCatalog) {
            masterCatalogField.set(orderHelper, expandedCatalog);
        }
    }

    private static boolean hasFeature(Context context, String feature) {
        try {
            return GboardPatchesFeatureAvailability.hasFeature(context, feature);
        } catch (Throwable failure) {
            logFailure("Access Point feature availability failed", failure);
            return false;
        }
    }

    private static void logFailure(String message, Throwable failure) {
        try {
            Log.w(TAG, message, failure);
        } catch (Throwable ignored) {
            // Logging cannot affect Gboard's Access Point construction path.
        }
    }
}
