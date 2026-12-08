package dev.materialtidal.extension.tidal.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs;
import dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver.WidgetFamily;

/**
 * Runtime & Dalvik bridge connecting TIDAL's native widget providers, playback broadcast
 * dispatcher, and MaterialTidal's two additional scalable {@link AppWidgetProvider}s.
 *
 * <p>All {@code native*} method bodies are replaced at patch time with fingerprinted Dalvik
 * bytecode by {@code ExpressiveWidgetPatch}.
 */
@SuppressWarnings("unused")
public final class ExpressiveWidgetBridge {

    static final String ACTION_WIDGET_TOGGLE_FAVORITE = "dev.materialtidal.widget.action.TOGGLE_FAVORITE";
    private static final String TAG = "MaterialTidalWidget";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static volatile Context cachedAppContext;

    private ExpressiveWidgetBridge() {
    }

    public static void onNativeProviderUpdate(
            AppWidgetProvider provider,
            Context ctx,
            AppWidgetManager mgr,
            int[] appWidgetIds
    ) {
        if (ctx == null || provider == null) {
            return;
        }
        captureContext(ctx);
        WidgetFamily family = resolveFamilyForProvider(provider.getClass().getName());
        ExpressiveWidgetRenderer.updateProviderWidgets(ctx, mgr, provider.getClass(), appWidgetIds, family);
    }

    /**
     * Intercepts {@code Lth1;->onReceive(Context, Intent)}.
     *
     * @return {@code true} if handled by MaterialTidal (skip legacy {@code gyd} RemoteViews);
     *         {@code false} for {@code FAVORITE_BUTTON_CLICKED} so TIDAL's native RxJava
     *         favorite toggle runs normally.
     */
    public static boolean onNativeProviderReceive(
            AppWidgetProvider provider,
            Context ctx,
            Intent intent
    ) {
        if (ctx == null || provider == null || intent == null) {
            return true;
        }
        captureContext(ctx);
        String action = intent.getAction();
        if (action == null || action.isEmpty()) {
            return true;
        }
        if (action.endsWith(".widget.action.FAVORITE_BUTTON_CLICKED")) {
            // Let TIDAL's native RxJava handler toggle the favorite; it will broadcast
            // FAVORITE_STATE_CHANGED afterwards, which refreshes all 4 widgets via onBroadcastAction.
            return false;
        }
        if (action.endsWith(".player.action.STATE_UPDATED")
                || action.endsWith(".widget.action.FAVORITE_STATE_CHANGED")
                || action.endsWith(".action.CLEAR")
                || AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(action)
                || AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED.equals(action)) {
            WidgetFamily family = resolveFamilyForProvider(provider.getClass().getName());
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            ExpressiveWidgetRenderer.updateProviderWidgets(ctx, mgr, provider.getClass(), null, family);
            return true;
        }
        return true;
    }

    public static void onCustomProviderReceive(
            AppWidgetProvider provider,
            Context ctx,
            Intent intent,
            WidgetFamily family
    ) {
        if (ctx == null || provider == null || intent == null) {
            return;
        }
        captureContext(ctx);
        String action = intent.getAction();
        if (ACTION_WIDGET_TOGGLE_FAVORITE.equals(action)) {
            try {
                nativeToggleCurrentFavorite();
            } catch (Throwable t) {
                Log.w(TAG, "Failed toggling favorite from custom widget", t);
            }
            MAIN_HANDLER.postDelayed(() -> refreshAllWidgets(ctx), 180L);
            return;
        }
        if (action == null
                || action.endsWith(".player.action.STATE_UPDATED")
                || action.endsWith(".widget.action.FAVORITE_STATE_CHANGED")
                || action.endsWith(".action.CLEAR")
                || AppWidgetManager.ACTION_APPWIDGET_UPDATE.equals(action)
                || AppWidgetManager.ACTION_APPWIDGET_OPTIONS_CHANGED.equals(action)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            ExpressiveWidgetRenderer.updateProviderWidgets(ctx, mgr, provider.getClass(), null, family);
        }
    }

    public static void onProviderOptionsChanged(
            AppWidgetProvider provider,
            Context ctx,
            AppWidgetManager mgr,
            int appWidgetId,
            Bundle newOptions
    ) {
        if (ctx == null || provider == null) {
            return;
        }
        captureContext(ctx);
        WidgetFamily family = resolveFamilyForProvider(provider.getClass().getName());
        ExpressiveWidgetRenderer.updateProviderWidgets(
                ctx, mgr, provider.getClass(), new int[]{appWidgetId}, family);
    }

    /**
     * Hooked into TIDAL's widget broadcast dispatcher ({@code Lv9k;.c(String)}) so our
     * additional custom {@link AppWidgetProvider}s stay synchronized on every track, play/pause,
     * favorite, or clear event even when no stock widget is placed.
     */
    public static void onBroadcastAction(String action) {
        Context ctx = cachedAppContext;
        if (ctx == null) {
            try {
                ctx = nativeGetApplicationContext();
                if (ctx != null) {
                    cachedAppContext = ctx;
                }
            } catch (Throwable ignored) {
            }
        }
        if (ctx == null) {
            return;
        }
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            ExpressiveWidgetRenderer.updateProviderWidgets(
                    ctx, mgr, ExpressiveArtWidgetReceiver.class, null, WidgetFamily.ART);
            ExpressiveWidgetRenderer.updateProviderWidgets(
                    ctx, mgr, ExpressiveSplitPillWidgetReceiver.class, null, WidgetFamily.SPLIT);
        } catch (Throwable t) {
            Log.w(TAG, "Failed updating custom widgets on broadcast: " + action, t);
        }
    }

    public static void refreshAllWidgets(Context ctx) {
        Context resolved = ctx != null ? ctx : cachedAppContext;
        if (resolved == null) {
            try {
                resolved = nativeGetApplicationContext();
            } catch (Throwable ignored) {
            }
        }
        if (resolved == null) {
            return;
        }
        captureContext(resolved);
        final Context appCtx = resolved.getApplicationContext() != null
                ? resolved.getApplicationContext()
                : resolved;
        MAIN_HANDLER.post(() -> {
            try {
                AppWidgetManager mgr = AppWidgetManager.getInstance(appCtx);
                if (mgr == null) {
                    return;
                }
                Class<?> miniCls = Class.forName("com.aspiro.wamp.widget.MiniPlayerWidgetReceiver");
                Class<?> playerCls = Class.forName("com.aspiro.wamp.widget.PlayerWidgetReceiver");
                ExpressiveWidgetRenderer.updateProviderWidgets(appCtx, mgr, miniCls, null, WidgetFamily.PILL);
                ExpressiveWidgetRenderer.updateProviderWidgets(appCtx, mgr, playerCls, null, WidgetFamily.CARD);
                ExpressiveWidgetRenderer.updateProviderWidgets(
                        appCtx, mgr, ExpressiveArtWidgetReceiver.class, null, WidgetFamily.ART);
                ExpressiveWidgetRenderer.updateProviderWidgets(
                        appCtx, mgr, ExpressiveSplitPillWidgetReceiver.class, null, WidgetFamily.SPLIT);
            } catch (Throwable t) {
                Log.w(TAG, "refreshAllWidgets failed", t);
            }
        });
    }

    private static WidgetFamily resolveFamilyForProvider(String className) {
        if (className == null) {
            return WidgetFamily.PILL;
        }
        if (className.endsWith("PlayerWidgetReceiver") && !className.endsWith("MiniPlayerWidgetReceiver")) {
            return WidgetFamily.CARD;
        }
        if (className.endsWith("ExpressiveArtWidgetReceiver")) {
            return WidgetFamily.ART;
        }
        if (className.endsWith("ExpressiveSplitPillWidgetReceiver")) {
            return WidgetFamily.SPLIT;
        }
        return WidgetFamily.PILL;
    }

    private static void captureContext(Context ctx) {
        if (ctx == null) {
            return;
        }
        Context app = ctx.getApplicationContext();
        cachedAppContext = app != null ? app : ctx;
        PatchSettingsPrefs.ensureInitialized(cachedAppContext);
    }

    // ---- Patch-time native* Dalvik bridge stubs ----

    public static Context nativeGetApplicationContext() {
        return null;
    }

    public static Object nativeGetCurrentItem() {
        return null;
    }

    public static boolean nativeCanSkipPrev() {
        return false;
    }

    public static boolean nativeCanSkipNext() {
        return false;
    }

    public static boolean nativeIsFavoriteMediaItem(Object mediaItem) {
        return false;
    }

    public static int nativeGetServicePlayState() {
        return 0;
    }

    public static String nativeGetWidgetCommandToken() {
        return "";
    }

    public static PendingIntent nativeBuildMediaButtonPauseIntent(Context ctx) {
        return null;
    }

    public static Intent nativeBuildMusicServiceIntent(Context ctx, String action, String token) {
        return null;
    }

    public static Intent nativeBuildLauncherIntent(Context ctx) {
        return null;
    }

    public static void nativeToggleCurrentFavorite() {
    }
}
