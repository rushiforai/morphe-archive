package dev.jason.gboardpatches.extension.accesspoint;

import android.content.Context;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Set;
import dev.jason.gboardpatches.extension.accesspointvisibility.GboardAccessPointVisibilityRuntime;
import dev.jason.gboardpatches.extension.editingaccesspoints.GboardEditingAccessPointsContribution;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarToggleAccessPointContribution;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowPanelAccessPointContribution;
import dev.jason.gboardpatches.extension.websearch.GboardFloatingWebSearchAccessPointContribution;

public final class GboardAccessPointContributionsRuntime {
    private static final String TAG = "GboardPatches";
    private static volatile WeakReference<Object> activeControllerRef;
    private interface CatalogStep { Object apply(Object current) throws Throwable; }
    private interface RegisterStep { void run() throws Throwable; }
    private GboardAccessPointContributionsRuntime() { }

    public static Object activeController() { var r = activeControllerRef; return r != null ? r.get() : null; }

    public static Object includeOrderCatalog(Context context, Object original) {
        Object r = extend(context, original, GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO,
                "Manual Incognito catalog contribution failed", c -> GboardManualIncognitoRuntime.includeAccessPointInOrderCatalog(context, c));
        r = extend(context, r, GboardPatchesFeatureAvailability.FEATURE_FLOATING_WEB_SEARCH,
                "Floating Web Search catalog contribution failed", c -> GboardFloatingWebSearchAccessPointContribution.INSTANCE.extendOrderCatalog(context, c));
        r = extend(context, r, GboardPatchesFeatureAvailability.FEATURE_EDITING_ACCESS_POINTS,
                "Editing buttons catalog contribution failed", c -> GboardEditingAccessPointsContribution.INSTANCE.extendOrderCatalog(context, c));
        r = extend(context, r, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE,
                "Snippets & Scripts catalog contribution failed", c -> GboardTopRowPanelAccessPointContribution.INSTANCE.extendOrderCatalog(context, c));
        return extend(context, r, GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR,
                "Second Toolbar catalog contribution failed", c -> GboardSecondToolbarToggleAccessPointContribution.INSTANCE.extendOrderCatalog(context, c));
    }

    public static void afterControllerCreated(Object controller, Context context) {
        if (controller != null) activeControllerRef = new WeakReference<>(controller);
        GboardAccessPointVisibilityRuntime.attachContext(context);
        // Built before the first unlock: refresh once settings are readable.
        GboardUnlockRestart.armIfLocked(context);
        try { synchronizeControllerOrderCatalog(controller, context); }
        catch (Throwable f) { logFailure("Access Point controller catalog synchronization failed", f); return; }
        register(context, GboardPatchesFeatureAvailability.FEATURE_MANUAL_INCOGNITO,
                "Manual Incognito controller contribution failed", () -> GboardManualIncognitoRuntime.afterAccessPointControllerCreated(controller, context));
        register(context, GboardPatchesFeatureAvailability.FEATURE_FLOATING_WEB_SEARCH,
                "Floating Web Search controller contribution failed", () -> GboardFloatingWebSearchAccessPointContribution.INSTANCE.register(controller, context));
        register(context, GboardPatchesFeatureAvailability.FEATURE_EDITING_ACCESS_POINTS,
                "Editing buttons controller contribution failed", () -> GboardEditingAccessPointsContribution.INSTANCE.register(controller, context));
        register(context, GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE,
                "Snippets & Scripts controller contribution failed", () -> GboardTopRowPanelAccessPointContribution.INSTANCE.register(controller, context));
        register(context, GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR,
                "Second Toolbar controller contribution failed", () -> GboardSecondToolbarToggleAccessPointContribution.INSTANCE.register(controller, context));
    }

    static void synchronizeControllerOrderCatalog(Object controller, Context context) throws Throwable {
        if (controller == null || context == null) return;
        ClassLoader loader = controller.getClass().getClassLoader();
        Class<?> controllerType = Class.forName("mwv", false, loader), orderType = Class.forName("mwg", false, loader), catalogType = Class.forName("wpa", false, loader);
        if (!controllerType.isInstance(controller)) throw new IllegalArgumentException("Not the exact1853 AP controller");
        Field orderField = controllerType.getDeclaredField("g");
        if (orderField.getType() != orderType) throw new NoSuchFieldException("mwv.g:mwg");
        orderField.setAccessible(true); Object orderHelper = orderField.get(controller); if (orderHelper == null) return;
        Field catalogField = orderType.getDeclaredField("c");
        if (catalogField.getType() != catalogType) throw new NoSuchFieldException("mwg.c:wpa");
        catalogField.setAccessible(true); Object stockCatalog = catalogField.get(orderHelper);
        if (!(stockCatalog instanceof Set<?>) || !catalogType.isInstance(stockCatalog)) throw new IllegalStateException("AP master catalog must be1853 immutable Set");
        Object expanded = includeOrderCatalog(context, stockCatalog);
        if (!(expanded instanceof Set<?>) || !catalogType.isInstance(expanded)) throw new IllegalStateException("AP contribution must retain1853 immutable Set");
        if (expanded != stockCatalog) catalogField.set(orderHelper, expanded);
    }

    private static Object extend(Context ctx, Object cur, String feat, String err, CatalogStep step) {
        try { return hasFeature(ctx, feat) ? step.apply(cur) : cur; } catch (Throwable f) { logFailure(err, f); return cur; }
    }
    private static void register(Context ctx, String feat, String err, RegisterStep step) {
        try { if (hasFeature(ctx, feat)) step.run(); } catch (Throwable f) { logFailure(err, f); }
    }
    private static boolean hasFeature(Context ctx, String feat) {
        try { return GboardPatchesFeatureAvailability.hasFeature(ctx, feat); } catch (Throwable f) { logFailure("Access Point feature availability failed", f); return false; }
    }
    private static void logFailure(String msg, Throwable f) { try { Log.w(TAG, msg, f); } catch (Throwable ignored) {} }
}
