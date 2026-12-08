package dev.materialtidal.extension.tidal.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.Log;
import android.util.LruCache;
import android.util.SizeF;
import android.view.View;
import android.widget.RemoteViews;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;
import dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver.SizeTier;
import dev.materialtidal.extension.tidal.widget.ExpressiveWidgetLayoutSolver.WidgetFamily;

/**
 * Material 3 Expressive canvas & RemoteViews renderer for all 4 MaterialTidal homescreen widgets.
 *
 * <p>Uses dynamic Material You Monet tones (plus optional cover-art color adaptation), crisp
 * vector-drawn transport glyphs, rounded {@link BitmapShader} cover artwork, and Android 12+
 * {@code RemoteViews(Map<SizeF, RemoteViews>)} responsive layouts.
 */
final class ExpressiveWidgetRenderer {

    private static final String TAG = "MaterialTidalWidget";

    private static final int ICON_PREV = 1;
    private static final int ICON_NEXT = 2;
    private static final int ICON_HEART_OUTLINE = 3;
    private static final int ICON_HEART_FILLED = 4;

    private static final ConcurrentHashMap<String, Integer> RES_ID_CACHE = new ConcurrentHashMap<>();
    private static final LruCache<String, Bitmap> COVER_CACHE = new LruCache<>(8);
    private static final Set<String> IN_FLIGHT_COVERS = Collections.synchronizedSet(new HashSet<>());
    private static final ExecutorService COVER_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "mt-widget-cover");
        t.setDaemon(true);
        return t;
    });

    private ExpressiveWidgetRenderer() {
    }

    static final class WidgetPalette {
        final boolean lightMode;
        final int surfaceCard;
        final int surfaceElevated;
        final int surfaceSubtle;
        final int primary;
        final int onPrimary;
        final int primaryContainer;
        final int onPrimaryContainer;
        final int secondaryContainer;
        final int onSecondaryContainer;
        final int onSurface;
        final int onSurfaceVariant;
        final int rimBorder;
        final int favoriteActive;
        final int coverGlow;

        WidgetPalette(
                boolean lightMode,
                int surfaceCard,
                int surfaceElevated,
                int surfaceSubtle,
                int primary,
                int onPrimary,
                int primaryContainer,
                int onPrimaryContainer,
                int secondaryContainer,
                int onSecondaryContainer,
                int onSurface,
                int onSurfaceVariant,
                int rimBorder,
                int favoriteActive,
                int coverGlow
        ) {
            this.lightMode = lightMode;
            this.surfaceCard = surfaceCard;
            this.surfaceElevated = surfaceElevated;
            this.surfaceSubtle = surfaceSubtle;
            this.primary = primary;
            this.onPrimary = onPrimary;
            this.primaryContainer = primaryContainer;
            this.onPrimaryContainer = onPrimaryContainer;
            this.secondaryContainer = secondaryContainer;
            this.onSecondaryContainer = onSecondaryContainer;
            this.onSurface = onSurface;
            this.onSurfaceVariant = onSurfaceVariant;
            this.rimBorder = rimBorder;
            this.favoriteActive = favoriteActive;
            this.coverGlow = coverGlow;
        }
    }

    static void updateProviderWidgets(
            Context ctx,
            AppWidgetManager mgr,
            Class<?> receiverClass,
            int[] appWidgetIds,
            WidgetFamily family
    ) {
        if (ctx == null || mgr == null || receiverClass == null) {
            return;
        }
        int[] ids = appWidgetIds;
        if (ids == null || ids.length == 0) {
            ids = mgr.getAppWidgetIds(new ComponentName(ctx, receiverClass));
        }
        if (ids == null || ids.length == 0) {
            return;
        }

        // Capture appContext & refresh theme polarity before querying Monet colors.
        MaterialYouColorEngine.isLightMode(ctx);
        ExpressiveWidgetState state = ExpressiveWidgetState.readCurrentState(ctx);
        Bitmap coverBmp = resolveOrFetchCover(ctx, state.coverKey);
        WidgetPalette palette = resolvePalette(coverBmp);

        RemoteViews responsive = buildResponsiveRemoteViews(ctx, family, state, palette, coverBmp);
        if (responsive == null) {
            return;
        }

        for (int id : ids) {
            try {
                mgr.updateAppWidget(id, responsive);
            } catch (Throwable t) {
                Log.w(TAG, "updateAppWidget failed for id=" + id + " (" + receiverClass.getSimpleName() + ")", t);
            }
        }
    }

    private static RemoteViews buildResponsiveRemoteViews(
            Context ctx,
            WidgetFamily family,
            ExpressiveWidgetState state,
            WidgetPalette palette,
            Bitmap coverBmp
    ) {
        Map<SizeF, RemoteViews> sizeMap = new LinkedHashMap<>();
        float density = ctx.getResources().getDisplayMetrics().density;

        switch (family) {
            case PILL: {
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 120, 56, 176, 68, SizeTier.PILL_COMPACT);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 210, 56, 272, 72, SizeTier.PILL_STANDARD);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 310, 56, 356, 74, SizeTier.PILL_WIDE);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 220, 120, 312, 152, SizeTier.CARD_MEDIUM);
                break;
            }
            case CARD: {
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 120, 56, 176, 68, SizeTier.PILL_COMPACT);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 210, 56, 272, 72, SizeTier.PILL_STANDARD);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 220, 120, 316, 154, SizeTier.CARD_MEDIUM);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 220, 200, 328, 240, SizeTier.CARD_LARGE);
                break;
            }
            case ART: {
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 110, 110, 178, 178, SizeTier.ART_SQUARE);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 210, 120, 312, 178, SizeTier.ART_WIDE);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 220, 210, 328, 248, SizeTier.ART_WIDE);
                break;
            }
            case SPLIT: {
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 160, 56, 288, 70, SizeTier.SPLIT_COMPACT);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 220, 120, 316, 156, SizeTier.SPLIT_CARD);
                putTier(sizeMap, ctx, state, palette, coverBmp, density, 220, 195, 328, 210, SizeTier.SPLIT_CARD);
                break;
            }
        }

        if (sizeMap.isEmpty()) {
            return null;
        }
        return new RemoteViews(sizeMap);
    }

    private static void putTier(
            Map<SizeF, RemoteViews> sizeMap,
            Context ctx,
            ExpressiveWidgetState state,
            WidgetPalette palette,
            Bitmap coverBmp,
            float density,
            int breakWidthDp,
            int breakHeightDp,
            int renderWidthDp,
            int renderHeightDp,
            SizeTier tier
    ) {
        RemoteViews rv = buildSingleTierRemoteViews(
                ctx, tier, state, palette, coverBmp, renderWidthDp, renderHeightDp, density);
        if (rv != null) {
            sizeMap.put(new SizeF(breakWidthDp, breakHeightDp), rv);
        }
    }

    private static RemoteViews buildSingleTierRemoteViews(
            Context ctx,
            SizeTier tier,
            ExpressiveWidgetState state,
            WidgetPalette palette,
            Bitmap coverBmp,
            int widthDp,
            int heightDp,
            float density
    ) {
        int layoutId = resId(ctx, tier.layoutName, "layout");
        if (layoutId == 0) {
            return null;
        }

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), layoutId);
        boolean pillStyle = MaterialYouConfig.getWidgetCornerStyle() == MaterialYouConfig.WIDGET_CORNER_PILL;
        boolean showFav = MaterialYouConfig.isWidgetShowFavorite() && state.hasTrack;
        int[] safePx = ExpressiveWidgetLayoutSolver.computeSafeBitmapPx(widthDp, heightDp, density);
        int wPx = safePx[0];
        int hPx = safePx[1];
        float pxScale = (float) wPx / (float) Math.max(60, widthDp);

        // 1. Background Bitmap
        int bgId = resId(ctx, "mt_w_bg", "id");
        if (bgId != 0) {
            Bitmap bgBmp;
            if (tier == SizeTier.ART_SQUARE || tier == SizeTier.ART_WIDE) {
                bgBmp = renderArtTileBackground(wPx, hPx, pxScale, palette, coverBmp, pillStyle);
            } else if (tier == SizeTier.SPLIT_CARD) {
                bgBmp = renderSplitCardBackground(wPx, hPx, pxScale, palette, pillStyle);
            } else if (tier == SizeTier.SPLIT_COMPACT) {
                bgBmp = renderSplitCompactBackground(wPx, hPx, pxScale, palette, pillStyle);
            } else if (tier == SizeTier.CARD_MEDIUM || tier == SizeTier.CARD_LARGE) {
                bgBmp = renderCardBackground(wPx, hPx, pxScale, palette, pillStyle);
            } else {
                bgBmp = renderPillBackground(wPx, hPx, pxScale, palette, pillStyle);
            }
            if (bgBmp != null) {
                rv.setImageViewBitmap(bgId, bgBmp);
            }
        }

        // 2. Cover Art (separate ImageView on Pill/Card/Split tiers)
        int coverId = resId(ctx, "mt_w_cover", "id");
        if (coverId != 0 && tier != SizeTier.ART_SQUARE && tier != SizeTier.ART_WIDE) {
            int coverDp = (tier == SizeTier.CARD_LARGE) ? 92
                    : (tier == SizeTier.CARD_MEDIUM ? 60
                    : (tier == SizeTier.SPLIT_CARD ? 54 : 46));
            int coverPx = Math.max(56, Math.min(240, Math.round(coverDp * pxScale)));
            float radiusPx = pillStyle
                    ? (tier == SizeTier.PILL_COMPACT || tier == SizeTier.PILL_STANDARD || tier == SizeTier.PILL_WIDE
                    ? coverPx * 0.5f : Math.min(coverPx * 0.34f, 18f * pxScale))
                    : Math.min(coverPx * 0.28f, 14f * pxScale);
            rv.setImageViewBitmap(coverId, renderRoundedCover(coverBmp, coverPx, radiusPx, palette, state));
        }

        // 3. Text Metadata
        boolean artOverlay = (tier == SizeTier.ART_SQUARE || tier == SizeTier.ART_WIDE);
        int titleColor = artOverlay ? 0xFFF7F7FA : palette.onSurface;
        int artistColor = artOverlay ? 0xD8E4E4EC : palette.onSurfaceVariant;

        int titleId = resId(ctx, "mt_w_title", "id");
        if (titleId != 0) {
            rv.setTextViewText(titleId, state.title);
            rv.setTextColor(titleId, titleColor);
        }
        int artistId = resId(ctx, "mt_w_artist", "id");
        if (artistId != 0) {
            rv.setTextViewText(artistId, state.artist);
            rv.setTextColor(artistId, artistColor);
            rv.setViewVisibility(artistId, (state.artist != null && !state.artist.isEmpty()) ? View.VISIBLE : View.GONE);
        }

        // 4. Transport Controls
        int playId = resId(ctx, "mt_w_play", "id");
        if (playId != 0) {
            boolean widePlay = (tier == SizeTier.CARD_MEDIUM || tier == SizeTier.CARD_LARGE || tier == SizeTier.SPLIT_CARD);
            int btnW = Math.max(52, Math.round((widePlay ? 66 : (tier == SizeTier.ART_SQUARE ? 46 : 44)) * pxScale));
            int btnH = Math.max(44, Math.round((widePlay ? 42 : (tier == SizeTier.ART_SQUARE ? 46 : 40)) * pxScale));
            rv.setImageViewBitmap(playId, renderPlayPauseButton(btnW, btnH, state.isPlaying, state.isBuffering, state.hasTrack, palette, pillStyle));
        }

        int prevId = resId(ctx, "mt_w_prev", "id");
        if (prevId != 0) {
            int btnPx = Math.max(40, Math.round(38 * pxScale));
            rv.setImageViewBitmap(prevId, renderIconButton(btnPx, ICON_PREV, false, state.hasTrack && state.canSkipPrev, artOverlay, palette));
        }

        int nextId = resId(ctx, "mt_w_next", "id");
        if (nextId != 0) {
            int btnPx = Math.max(40, Math.round(38 * pxScale));
            rv.setImageViewBitmap(nextId, renderIconButton(btnPx, ICON_NEXT, false, state.hasTrack && state.canSkipNext, artOverlay, palette));
        }

        int heartId = resId(ctx, "mt_w_heart", "id");
        if (heartId != 0) {
            if (showFav) {
                int btnPx = Math.max(36, Math.round(34 * pxScale));
                rv.setViewVisibility(heartId, View.VISIBLE);
                rv.setImageViewBitmap(
                        heartId,
                        renderIconButton(btnPx, state.isFavorite ? ICON_HEART_FILLED : ICON_HEART_OUTLINE,
                                state.isFavorite, true, artOverlay, palette)
                );
            } else {
                rv.setViewVisibility(heartId, View.GONE);
            }
        }

        // 5. Click PendingIntents
        PendingIntent launchPi = buildLaunchPendingIntent(ctx);
        int rootId = resId(ctx, "mt_w_root", "id");
        if (rootId != 0 && launchPi != null) {
            rv.setOnClickPendingIntent(rootId, launchPi);
        }
        if (coverId != 0 && launchPi != null) {
            rv.setOnClickPendingIntent(coverId, launchPi);
        }

        if (playId != 0) {
            PendingIntent playPi = buildPlayPausePendingIntent(ctx, state);
            if (playPi != null) {
                rv.setOnClickPendingIntent(playId, playPi);
            }
        }
        if (nextId != 0) {
            PendingIntent nextPi = buildServiceActionPendingIntent(ctx, 2, ".player.action.SKIP_TO_NEXT");
            if (nextPi != null) {
                rv.setOnClickPendingIntent(nextId, nextPi);
            }
        }
        if (prevId != 0) {
            PendingIntent prevPi = buildServiceActionPendingIntent(ctx, 3, ".player.action.SKIP_TO_PREVIOUS");
            if (prevPi != null) {
                rv.setOnClickPendingIntent(prevId, prevPi);
            }
        }
        if (heartId != 0) {
            PendingIntent favPi = buildFavoritePendingIntent(ctx);
            if (favPi != null) {
                rv.setOnClickPendingIntent(heartId, favPi);
            }
        }

        return rv;
    }

    // ---- PendingIntents ----

    private static PendingIntent buildLaunchPendingIntent(Context ctx) {
        try {
            Intent intent = ExpressiveWidgetBridge.nativeBuildLauncherIntent(ctx);
            if (intent == null) {
                intent = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
            }
            if (intent == null) {
                return null;
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            return PendingIntent.getActivity(
                    ctx,
                    100,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static PendingIntent buildPlayPausePendingIntent(Context ctx, ExpressiveWidgetState state) {
        try {
            if (state.isPlaying) {
                PendingIntent pi = ExpressiveWidgetBridge.nativeBuildMediaButtonPauseIntent(ctx);
                if (pi != null) {
                    return pi;
                }
            }
            return buildServiceActionPendingIntent(ctx, 1, ".player.action.RESUME_PLAYBACK");
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static PendingIntent buildServiceActionPendingIntent(Context ctx, int reqCode, String actionSuffix) {
        try {
            String action = ctx.getPackageName() + actionSuffix;
            String token = ExpressiveWidgetBridge.nativeGetWidgetCommandToken();
            Intent intent = ExpressiveWidgetBridge.nativeBuildMusicServiceIntent(ctx, action, token);
            if (intent == null) {
                return null;
            }
            return PendingIntent.getForegroundService(
                    ctx,
                    reqCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static PendingIntent buildFavoritePendingIntent(Context ctx) {
        try {
            Intent intent = new Intent(ctx, ExpressiveArtWidgetReceiver.class);
            intent.setAction(ExpressiveWidgetBridge.ACTION_WIDGET_TOGGLE_FAVORITE);
            return PendingIntent.getBroadcast(
                    ctx,
                    104,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ---- Cover Loading & Palette Extraction ----

    private static Bitmap resolveOrFetchCover(Context ctx, String coverKey) {
        if (coverKey == null || coverKey.trim().isEmpty()) {
            return null;
        }
        Bitmap cached = COVER_CACHE.get(coverKey);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }

        final String urlStr = ExpressiveWidgetLayoutSolver.resolveTidalCoverUrl(coverKey);
        if (urlStr == null) {
            return null;
        }

        if (IN_FLIGHT_COVERS.add(coverKey)) {
            final Context appCtx = ctx.getApplicationContext();
            COVER_EXECUTOR.execute(() -> {
                try {
                    Bitmap fetched = downloadDownsampledBitmap(urlStr, 280);
                    if (fetched != null) {
                        COVER_CACHE.put(coverKey, fetched);
                        ExpressiveWidgetBridge.refreshAllWidgets(appCtx);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Cover download failed: " + urlStr, t);
                } finally {
                    IN_FLIGHT_COVERS.remove(coverKey);
                }
            });
        }
        return null;
    }

    private static Bitmap downloadDownsampledBitmap(String urlStr, int maxSizePx) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(4500);
            conn.setReadTimeout(4500);
            conn.setDoInput(true);
            conn.connect();
            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return null;
            }
            try (InputStream is = conn.getInputStream()) {
                Bitmap decoded = BitmapFactory.decodeStream(is);
                if (decoded == null) {
                    return null;
                }
                int w = decoded.getWidth();
                int h = decoded.getHeight();
                if (w <= maxSizePx && h <= maxSizePx) {
                    return decoded;
                }
                float scale = Math.min((float) maxSizePx / w, (float) maxSizePx / h);
                int tw = Math.max(48, Math.round(w * scale));
                int th = Math.max(48, Math.round(h * scale));
                Bitmap scaled = Bitmap.createScaledBitmap(decoded, tw, th, true);
                if (scaled != decoded) {
                    decoded.recycle();
                }
                return scaled;
            }
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    static WidgetPalette resolvePalette(Bitmap coverBmp) {
        boolean light = MaterialYouColorEngine.isLightMode();
        boolean amoled = MaterialYouColorEngine.isEffectiveAmoledBlack();

        int surfaceCard = amoled ? 0xFF0A0A0D : MaterialYouColorEngine.getSurfaceContainer();
        int surfaceElevated = amoled ? 0xFF151519 : MaterialYouColorEngine.getSurfaceContainerHigh();
        int surfaceSubtle = amoled ? 0xFF1E1E24 : MaterialYouColorEngine.getSurfaceContainerHighest();
        int primary = MaterialYouColorEngine.getPrimaryAccent();
        int onPrimary = MaterialYouColorEngine.getOnPrimary();
        int primaryContainer = MaterialYouColorEngine.getPrimaryContainer();
        int onPrimaryContainer = MaterialYouColorEngine.getOnPrimaryContainer();
        int secondaryContainer = MaterialYouColorEngine.getSecondaryContainer();
        int onSecondaryContainer = MaterialYouColorEngine.getOnSecondaryContainer();
        int onSurface = MaterialYouColorEngine.getOnSurface();
        int onSurfaceVar = MaterialYouColorEngine.getOnSurfaceVariant();
        int rimBorder = MaterialYouColorEngine.withAlpha(MaterialYouColorEngine.getOutlineVariant(), light ? 0x66 : 0x55);
        int favoriteActive = MaterialYouColorEngine.getTertiaryAccent();
        int coverGlow = primary;

        int style = MaterialYouConfig.getWidgetColorStyle();
        if (style == MaterialYouConfig.WIDGET_COLOR_VIBRANT) {
            if (!amoled) {
                surfaceCard = MaterialYouColorEngine.blendRgb(surfaceCard, primaryContainer, light ? 0.30f : 0.28f);
                surfaceElevated = MaterialYouColorEngine.blendRgb(surfaceElevated, primaryContainer, 0.36f);
            }
            secondaryContainer = MaterialYouColorEngine.blendRgb(secondaryContainer, primary, 0.22f);
        } else if (style == MaterialYouConfig.WIDGET_COLOR_COVER_MONET && coverBmp != null && !coverBmp.isRecycled()) {
            int seed = extractDominantAccent(coverBmp, primary);
            coverGlow = seed;
            if (!amoled) {
                surfaceCard = MaterialYouColorEngine.blendRgb(surfaceCard, seed, light ? 0.14f : 0.18f);
                surfaceElevated = MaterialYouColorEngine.blendRgb(surfaceElevated, seed, light ? 0.18f : 0.24f);
            }
            primary = MaterialYouColorEngine.blendRgb(primary, seed, 0.55f);
            primaryContainer = MaterialYouColorEngine.blendRgb(primaryContainer, seed, light ? 0.35f : 0.42f);
            secondaryContainer = MaterialYouColorEngine.blendRgb(secondaryContainer, seed, 0.25f);
            rimBorder = MaterialYouColorEngine.withAlpha(
                    MaterialYouColorEngine.blendRgb(rimBorder | 0xFF000000, seed, 0.35f),
                    light ? 0x66 : 0x60
            );
            onPrimary = isLightRgb(primary) ? 0xFF141418 : 0xFFFAFAFD;
            onPrimaryContainer = isLightRgb(primaryContainer) ? 0xFF141418 : 0xFFF4F4F9;
        }

        return new WidgetPalette(
                light,
                surfaceCard,
                surfaceElevated,
                surfaceSubtle,
                primary,
                onPrimary,
                primaryContainer,
                onPrimaryContainer,
                secondaryContainer,
                onSecondaryContainer,
                onSurface,
                onSurfaceVar,
                rimBorder,
                favoriteActive,
                coverGlow
        );
    }

    private static int extractDominantAccent(Bitmap bmp, int fallback) {
        try {
            Bitmap tiny = Bitmap.createScaledBitmap(bmp, 12, 12, true);
            long rSum = 0;
            long gSum = 0;
            long bSum = 0;
            float weightSum = 0f;
            float[] hsv = new float[3];
            for (int y = 0; y < 12; y++) {
                for (int x = 0; x < 12; x++) {
                    int px = tiny.getPixel(x, y);
                    int r = (px >>> 16) & 0xFF;
                    int g = (px >>> 8) & 0xFF;
                    int b = px & 0xFF;
                    Color.RGBToHSV(r, g, b, hsv);
                    float w = 0.25f + hsv[1] * 1.8f * (0.35f + 0.65f * (float) Math.sin(hsv[2] * Math.PI));
                    rSum += (long) (r * w);
                    gSum += (long) (g * w);
                    bSum += (long) (b * w);
                    weightSum += w;
                }
            }
            if (tiny != bmp) {
                tiny.recycle();
            }
            if (weightSum <= 0.01f) {
                return fallback;
            }
            int avg = Color.rgb(
                    Math.max(0, Math.min(255, Math.round(rSum / weightSum))),
                    Math.max(0, Math.min(255, Math.round(gSum / weightSum))),
                    Math.max(0, Math.min(255, Math.round(bSum / weightSum)))
            );
            Color.colorToHSV(avg, hsv);
            hsv[1] = Math.max(0.32f, Math.min(0.82f, hsv[1] * 1.15f));
            hsv[2] = Math.max(0.45f, Math.min(0.88f, hsv[2]));
            return Color.HSVToColor(hsv);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean isLightRgb(int argb) {
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        float lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f;
        return lum > 0.56f;
    }

    // ---- Canvas Bitmap Renderers ----

    private static Bitmap renderPillBackground(int w, int h, float scale, WidgetPalette pal, boolean pillStyle) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float radius = pillStyle ? h * 0.5f : Math.min(h * 0.42f, 22f * scale);
        drawExpressiveSurface(c, 0f, 0f, w, h, radius, scale, pal.surfaceCard, pal.coverGlow, pal.rimBorder, pal.lightMode);
        return bmp;
    }

    private static Bitmap renderCardBackground(int w, int h, float scale, WidgetPalette pal, boolean pillStyle) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float radius = Math.min(Math.min(w, h) * 0.45f, (pillStyle ? 28f : 20f) * scale);
        drawExpressiveSurface(c, 0f, 0f, w, h, radius, scale, pal.surfaceCard, pal.coverGlow, pal.rimBorder, pal.lightMode);
        return bmp;
    }

    private static Bitmap renderSplitCompactBackground(int w, int h, float scale, WidgetPalette pal, boolean pillStyle) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float gap = Math.max(4f, 6f * scale);
        float leftW = Math.min(h, w * 0.34f);
        float leftR = pillStyle ? leftW * 0.5f : Math.min(leftW * 0.34f, 18f * scale);
        drawExpressiveSurface(c, 0f, 0f, leftW, h, leftR, scale, pal.surfaceElevated, pal.coverGlow, pal.rimBorder, pal.lightMode);

        float rightLeft = leftW + gap;
        if (w - rightLeft > 20f) {
            float rightR = pillStyle ? h * 0.5f : Math.min(h * 0.42f, 20f * scale);
            drawExpressiveSurface(c, rightLeft, 0f, w, h, rightR, scale, pal.surfaceCard, pal.coverGlow, pal.rimBorder, pal.lightMode);
        }
        return bmp;
    }

    private static Bitmap renderSplitCardBackground(int w, int h, float scale, WidgetPalette pal, boolean pillStyle) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float gap = Math.max(3f, 4f * scale);
        float topH = Math.round((h - gap) * 0.56f);
        float outerR = Math.min(topH * 0.48f, (pillStyle ? 28f : 20f) * scale);
        float innerR = Math.min(topH * 0.25f, 11f * scale);

        drawCustomCornerSurface(c, 0f, 0f, w, topH,
                outerR, outerR, innerR, innerR,
                scale, pal.surfaceCard, pal.coverGlow, pal.rimBorder, pal.lightMode);

        float botTop = topH + gap;
        float botH = h - botTop;
        float botOuterR = pillStyle ? Math.min(botH * 0.5f, 30f * scale) : Math.min(botH * 0.45f, 20f * scale);
        drawCustomCornerSurface(c, 0f, botTop, w, h,
                innerR, innerR, botOuterR, botOuterR,
                scale, pal.surfaceElevated, pal.primary, pal.rimBorder, pal.lightMode);
        return bmp;
    }

    private static Bitmap renderArtTileBackground(
            int w, int h, float scale, WidgetPalette pal, Bitmap coverBmp, boolean pillStyle
    ) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float radius = Math.min(Math.min(w, h) * 0.44f, (pillStyle ? 28f : 20f) * scale);
        float pad = Math.max(1f, 0.75f * scale);
        RectF rect = new RectF(pad, pad, w - pad, h - pad);

        Path clip = new Path();
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
        int save = c.save();
        c.clipPath(clip);

        if (coverBmp != null && !coverBmp.isRecycled()) {
            Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            float srcW = coverBmp.getWidth();
            float srcH = coverBmp.getHeight();
            float scaleCrop = Math.max(w / srcW, h / srcH);
            float dx = (w - srcW * scaleCrop) * 0.5f;
            float dy = (h - srcH * scaleCrop) * 0.5f;
            Matrix m = new Matrix();
            m.setScale(scaleCrop, scaleCrop);
            m.postTranslate(dx, dy);
            BitmapShader shader = new BitmapShader(coverBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            shader.setLocalMatrix(m);
            bmpPaint.setShader(shader);
            c.drawRect(rect, bmpPaint);

            // Smooth Monet-tinted gradient scrim so text and pills always have high contrast
            int topScrim = MaterialYouColorEngine.withAlpha(pal.surfaceCard, 0x22);
            int midScrim = MaterialYouColorEngine.withAlpha(pal.surfaceCard, 0x68);
            int botScrim = MaterialYouColorEngine.withAlpha(
                    MaterialYouColorEngine.blendRgb(0xFF0A0A0E, pal.coverGlow, 0.25f),
                    0xDF
            );
            Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            scrimPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{topScrim, midScrim, botScrim},
                    new float[]{0f, 0.44f, 1f},
                    Shader.TileMode.CLAMP
            ));
            c.drawRect(rect, scrimPaint);
        } else {
            drawExpressiveSurface(c, 0f, 0f, w, h, radius, scale, pal.surfaceCard, pal.coverGlow, 0, pal.lightMode);
            drawMusicNoteGlyph(c, w * 0.5f, h * 0.38f, Math.min(w, h) * 0.16f,
                    MaterialYouColorEngine.withAlpha(pal.primary, 0x55));
        }
        c.restoreToCount(save);

        Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1.2f, 1.1f * scale));
        rim.setColor(pal.rimBorder);
        c.drawRoundRect(rect, radius, radius, rim);
        return bmp;
    }

    private static void drawExpressiveSurface(
            Canvas c, float left, float top, float right, float bottom,
            float radius, float scale, int fillColor, int glowColor, int rimColor, boolean lightMode
    ) {
        drawCustomCornerSurface(c, left, top, right, bottom,
                radius, radius, radius, radius, scale, fillColor, glowColor, rimColor, lightMode);
    }

    private static void drawCustomCornerSurface(
            Canvas c, float left, float top, float right, float bottom,
            float tl, float tr, float br, float bl,
            float scale, int fillColor, int glowColor, int rimColor, boolean lightMode
    ) {
        float pad = Math.max(1f, 0.75f * scale);
        RectF rect = new RectF(left + pad, top + pad, right - pad, bottom - pad);
        float[] radii = {tl, tl, tr, tr, br, br, bl, bl};

        Path path = new Path();
        path.addRoundRect(rect, radii, Path.Direction.CW);

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setStyle(Paint.Style.FILL);
        int topTone = MaterialYouColorEngine.blendRgb(fillColor, glowColor, lightMode ? 0.05f : 0.08f);
        fill.setShader(new LinearGradient(
                rect.left, rect.top, rect.right, rect.bottom,
                topTone, fillColor, Shader.TileMode.CLAMP
        ));
        c.drawPath(path, fill);

        if ((rimColor >>> 24) > 0) {
            Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
            rim.setStyle(Paint.Style.STROKE);
            rim.setStrokeWidth(Math.max(1.1f, 1.0f * scale));
            rim.setColor(rimColor);
            c.drawPath(path, rim);
        }
    }

    private static Bitmap renderRoundedCover(
            Bitmap coverBmp,
            int sizePx,
            float radiusPx,
            WidgetPalette pal,
            ExpressiveWidgetState state
    ) {
        Bitmap out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        RectF rect = new RectF(0.5f, 0.5f, sizePx - 0.5f, sizePx - 0.5f);

        boolean useExpressiveShape = MaterialYouConfig.isExpressiveCoverShapesEnabled();
        Path shapePath = null;
        if (useExpressiveShape) {
            shapePath = new Path();
            ExpressiveCoverShapes.Scratch scratch = new ExpressiveCoverShapes.Scratch();
            int shape = state != null && state.isPlaying
                    ? ExpressiveCoverShapes.SHAPE_COOKIE_8
                    : ExpressiveCoverShapes.pickExpressiveShape(state != null ? state.title : null);
            ExpressiveCoverShapes.buildStaticShapePath(
                    shapePath, scratch, sizePx * 0.5f, sizePx * 0.5f, (sizePx - 2f) * 0.5f, shape);
        }

        if (coverBmp != null && !coverBmp.isRecycled()) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            float s = Math.max((float) sizePx / coverBmp.getWidth(), (float) sizePx / coverBmp.getHeight());
            Matrix m = new Matrix();
            m.setScale(s, s);
            m.postTranslate((sizePx - coverBmp.getWidth() * s) * 0.5f, (sizePx - coverBmp.getHeight() * s) * 0.5f);
            BitmapShader shader = new BitmapShader(coverBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            shader.setLocalMatrix(m);
            p.setShader(shader);
            if (shapePath != null) {
                c.drawPath(shapePath, p);
            } else {
                c.drawRoundRect(rect, radiusPx, radiusPx, p);
            }
        } else {
            Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bg.setColor(pal.primaryContainer);
            if (shapePath != null) {
                c.drawPath(shapePath, bg);
            } else {
                c.drawRoundRect(rect, radiusPx, radiusPx, bg);
            }
            drawMusicNoteGlyph(c, sizePx * 0.5f, sizePx * 0.5f, sizePx * 0.25f, pal.onPrimaryContainer);
        }

        Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(Math.max(1f, sizePx * 0.02f));
        stroke.setColor(MaterialYouColorEngine.withAlpha(pal.onSurface, 0x24));
        if (shapePath != null) {
            c.drawPath(shapePath, stroke);
        } else {
            c.drawRoundRect(rect, radiusPx, radiusPx, stroke);
        }
        return out;
    }

    private static Bitmap renderPlayPauseButton(
            int w, int h, boolean isPlaying, boolean isBuffering, boolean enabled, WidgetPalette pal, boolean pillStyle
    ) {
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);

        int bgColor = !enabled ? pal.surfaceSubtle : (isPlaying ? pal.primary : pal.primaryContainer);
        int fgColor = !enabled ? MaterialYouColorEngine.withAlpha(pal.onSurfaceVariant, 0x80)
                : (isPlaying ? pal.onPrimary : pal.onPrimaryContainer);

        // M3 Expressive shape morph: pill when playing, soft squircle when paused
        float radius = isPlaying
                ? Math.min(w, h) * 0.5f
                : Math.min(Math.min(w, h) * 0.44f, (pillStyle ? 16f : 13f) * (h / 42f));

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(bgColor);
        c.drawRoundRect(new RectF(0.5f, 0.5f, w - 0.5f, h - 0.5f), radius, radius, bg);

        Paint fg = new Paint(Paint.ANTI_ALIAS_FLAG);
        fg.setColor(fgColor);
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float iconR = Math.min(w, h) * 0.23f;

        if (isBuffering) {
            fg.setStyle(Paint.Style.STROKE);
            fg.setStrokeWidth(Math.max(2f, iconR * 0.28f));
            fg.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(new RectF(cx - iconR, cy - iconR, cx + iconR, cy + iconR), -60f, 250f, false, fg);
        } else if (isPlaying) {
            float barW = iconR * 0.52f;
            float barH = iconR * 1.65f;
            float gap = iconR * 0.38f;
            float barR = barW * 0.45f;
            c.drawRoundRect(new RectF(cx - gap * 0.5f - barW, cy - barH * 0.5f, cx - gap * 0.5f, cy + barH * 0.5f), barR, barR, fg);
            c.drawRoundRect(new RectF(cx + gap * 0.5f, cy - barH * 0.5f, cx + gap * 0.5f + barW, cy + barH * 0.5f), barR, barR, fg);
        } else {
            Path tri = new Path();
            float left = cx - iconR * 0.62f;
            float right = cx + iconR * 0.92f;
            tri.moveTo(left, cy - iconR * 0.95f);
            tri.lineTo(right, cy);
            tri.lineTo(left, cy + iconR * 0.95f);
            tri.close();
            c.drawPath(tri, fg);
        }
        return out;
    }

    private static Bitmap renderIconButton(
            int sizePx, int iconType, boolean active, boolean enabled, boolean darkBackdropOverlay, WidgetPalette pal
    ) {
        Bitmap out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);

        int bgColor;
        int fgColor;
        if (iconType == ICON_HEART_FILLED) {
            bgColor = MaterialYouColorEngine.withAlpha(pal.favoriteActive, 0x38);
            fgColor = pal.favoriteActive;
        } else if (darkBackdropOverlay) {
            bgColor = 0x55121218;
            fgColor = enabled ? 0xFFF7F7FA : 0x77E0E0E8;
        } else {
            bgColor = MaterialYouColorEngine.withAlpha(pal.secondaryContainer, enabled ? 0xE6 : 0x66);
            fgColor = enabled ? pal.onSecondaryContainer : MaterialYouColorEngine.withAlpha(pal.onSurfaceVariant, 0x77);
        }

        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(bgColor);
        c.drawCircle(sizePx * 0.5f, sizePx * 0.5f, sizePx * 0.48f, bg);

        float cx = sizePx * 0.5f;
        float cy = sizePx * 0.5f;
        float r = sizePx * 0.22f;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(fgColor);

        if (iconType == ICON_NEXT || iconType == ICON_PREV) {
            float dir = (iconType == ICON_NEXT) ? 1f : -1f;
            Path tri = new Path();
            tri.moveTo(cx - dir * r * 0.78f, cy - r * 0.78f);
            tri.lineTo(cx + dir * r * 0.44f, cy);
            tri.lineTo(cx - dir * r * 0.78f, cy + r * 0.78f);
            tri.close();
            c.drawPath(tri, p);

            float barX = cx + dir * r * 0.62f;
            float barW = Math.max(2f, r * 0.28f);
            c.drawRoundRect(
                    new RectF(barX - barW * 0.5f, cy - r * 0.72f, barX + barW * 0.5f, cy + r * 0.72f),
                    barW * 0.5f, barW * 0.5f, p
            );
        } else {
            Path heart = new Path();
            heart.moveTo(cx, cy + r * 0.92f);
            heart.cubicTo(cx - r * 1.1f, cy + r * 0.25f, cx - r * 1.15f, cy - r * 0.75f, cx - r * 0.5f, cy - r * 0.85f);
            heart.cubicTo(cx - r * 0.15f, cy - r * 0.90f, cx, cy - r * 0.45f, cx, cy - r * 0.35f);
            heart.cubicTo(cx, cy - r * 0.45f, cx + r * 0.15f, cy - r * 0.90f, cx + r * 0.5f, cy - r * 0.85f);
            heart.cubicTo(cx + r * 1.15f, cy - r * 0.75f, cx + r * 1.1f, cy + r * 0.25f, cx, cy + r * 0.92f);
            heart.close();
            if (active || iconType == ICON_HEART_FILLED) {
                p.setStyle(Paint.Style.FILL);
            } else {
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(Math.max(1.8f, sizePx * 0.058f));
                p.setStrokeJoin(Paint.Join.ROUND);
            }
            c.drawPath(heart, p);
        }
        return out;
    }

    private static void drawMusicNoteGlyph(Canvas c, float cx, float cy, float r, int color) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx - r * 0.35f, cy + r * 0.52f, r * 0.36f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, r * 0.24f));
        p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(cx - r * 0.06f, cy + r * 0.45f, cx - r * 0.06f, cy - r * 0.72f, p);
        Path flag = new Path();
        flag.moveTo(cx - r * 0.06f, cy - r * 0.72f);
        flag.cubicTo(cx + r * 0.65f, cy - r * 0.55f, cx + r * 0.65f, cy - r * 0.15f, cx + r * 0.35f, cy - r * 0.05f);
        c.drawPath(flag, p);
    }

    private static int resId(Context ctx, String name, String defType) {
        String key = defType + ":" + name;
        Integer cached = RES_ID_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        int id = ctx.getResources().getIdentifier(name, defType, ctx.getPackageName());
        if (id != 0) {
            RES_ID_CACHE.put(key, id);
        }
        return id;
    }
}
