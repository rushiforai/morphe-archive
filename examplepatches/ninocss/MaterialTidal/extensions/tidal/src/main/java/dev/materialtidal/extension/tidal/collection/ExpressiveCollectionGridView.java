package dev.materialtidal.extension.tidal.collection;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

import java.util.ArrayList;
import java.util.List;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;

/**
 * Custom Material 3 Expressive Bento tile grid replacing TIDAL's flat Collection category list.
 *
 * <p>Features a symmetric 2-column Bento layout with promoted hero cards for Playlists & Tracks,
 * zero-orphan dynamic packing (7, 8, or 9 visible items), borderless 3-family dynamic Monet
 * tonal fills, per-category optically balanced M3 Expressive shaped badges & subtle corner accents,
 * concentric Downloads stadium capsule, auto-fitting bold labels, and shape-morphing spatial
 * spring press animations.
 */
public final class ExpressiveCollectionGridView extends View {

    private static final int ROLE_HERO_PRIMARY = 0;
    private static final int ROLE_HERO_TERTIARY = 1;
    private static final int ROLE_STANDARD = 2;
    private static final int ROLE_DOWNLOADS = 3;

    private static final int TONE_PRIMARY = 0;
    private static final int TONE_SECONDARY = 1;
    private static final int TONE_TERTIARY = 2;

    private static final DecelerateInterpolator PRESS_INTERP = new DecelerateInterpolator(1.6f);
    private static final Interpolator RELEASE_SPRING_INTERP =
            new PathInterpolator(0.32f, 1.38f, 0.26f, 1f);

    private static final class Tile {
        final int eventKey;
        final int role;
        final int toneFamily;
        final int badgeShape;
        final int blobShape;
        final String label;
        final Drawable iconDrawable;
        final RectF bounds = new RectF();
        final Path clipPath = new Path();
        final Path badgePath = new Path();
        final Path blobPath = new Path();

        int span = 1;
        float baseRadiusPx;
        float pressedRadiusPx;

        float pressProgress;
        float rippleAlpha;
        float rippleRadiusFrac;
        float rippleCx;
        float rippleCy;
        ValueAnimator pressAnim;
        ValueAnimator rippleAnim;

        // Cached gradient state to avoid per-frame allocations during animations
        int cachedStartColor;
        int cachedEndColor;
        float cachedLeft;
        float cachedTop;
        float cachedRight;
        float cachedBottom;
        boolean cachedHorizontal;
        LinearGradient cachedGradient;

        Tile(
                int eventKey,
                int role,
                int toneFamily,
                int badgeShape,
                int blobShape,
                String label,
                Drawable iconDrawable
        ) {
            this.eventKey = eventKey;
            this.role = role;
            this.toneFamily = toneFamily;
            this.badgeShape = badgeShape;
            this.blobShape = blobShape;
            this.label = label;
            this.iconDrawable = iconDrawable;
        }

        void cancelAnimations() {
            if (pressAnim != null) {
                pressAnim.cancel();
                pressAnim = null;
            }
            if (rippleAnim != null) {
                rippleAnim.cancel();
                rippleAnim = null;
            }
        }
    }

    private final float density;
    private final float fontScale;
    private final int touchSlop;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ripplePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    private final Typeface heroTypeface;
    private final Typeface stdTypeface;

    private final ExpressiveCoverShapes.Scratch shapeScratch = new ExpressiveCoverShapes.Scratch();

    private final List<Tile> tiles = new ArrayList<>(9);
    private final Drawable chevronDrawable;

    private boolean showPurchases;
    private boolean showSaveForLater;
    private boolean isOffline;
    private boolean rosterInitialized;

    private int pressedIndex = -1;
    private float downX;
    private float downY;
    private int lastLayoutWidth = -1;

    public ExpressiveCollectionGridView(Context context) {
        super(context);
        this.density = context.getResources().getDisplayMetrics().density;
        this.fontScale = context.getResources().getConfiguration().fontScale;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();

        setWillNotDraw(false);
        setClickable(true);
        if (Build.VERSION.SDK_INT >= 29) {
            setForceDarkAllowed(false);
        }

        fillPaint.setStyle(Paint.Style.FILL);
        blobPaint.setStyle(Paint.Style.FILL);
        badgePaint.setStyle(Paint.Style.FILL);
        ripplePaint.setStyle(Paint.Style.FILL);

        if (Build.VERSION.SDK_INT >= 28) {
            this.heroTypeface = Typeface.create(Typeface.SANS_SERIF, 750, false);
            this.stdTypeface = Typeface.create(Typeface.SANS_SERIF, 680, false);
        } else {
            Typeface fallback = Typeface.create("sans-serif-medium", Typeface.BOLD);
            this.heroTypeface = fallback;
            this.stdTypeface = fallback;
        }
        textPaint.setTypeface(stdTypeface);
        textPaint.setSubpixelText(true);
        textPaint.setLetterSpacing(-0.02f);

        this.chevronDrawable = loadMutatedDrawable(context, "ic_chevron_right");
        rebuildRoster(false, false);
    }

    /** Updates visible optional categories and offline mode from TIDAL's Compose state. */
    public void updateState(boolean showPurchases, boolean showSaveForLater, boolean isOffline) {
        boolean rosterChanged = !rosterInitialized
                || this.showPurchases != showPurchases
                || this.showSaveForLater != showSaveForLater;
        boolean offlineChanged = this.isOffline != isOffline;

        this.showPurchases = showPurchases;
        this.showSaveForLater = showSaveForLater;
        this.isOffline = isOffline;
        this.rosterInitialized = true;

        if (rosterChanged) {
            rebuildRoster(showPurchases, showSaveForLater);
            lastLayoutWidth = -1;
            requestLayout();
        }
        if (rosterChanged || offlineChanged) {
            invalidate();
        }
    }

    private void rebuildRoster(boolean includePurchases, boolean includeSaveForLater) {
        for (Tile t : tiles) {
            t.cancelAnimations();
        }
        tiles.clear();
        pressedIndex = -1;

        Context ctx = getContext();
        // Hero top row
        addTile(ctx, ExpressiveCollectionBridge.ITEM_PLAYLISTS, ROLE_HERO_PRIMARY, TONE_PRIMARY,
                ExpressiveCoverShapes.SHAPE_CLOVER_4, ExpressiveCoverShapes.SHAPE_SOFT_BURST,
                "ic_playlists", "playlists", "Playlists");
        addTile(ctx, ExpressiveCollectionBridge.ITEM_TRACKS, ROLE_HERO_TERTIARY, TONE_TERTIARY,
                ExpressiveCoverShapes.SHAPE_COOKIE_8, ExpressiveCoverShapes.SHAPE_CLOVER_4,
                "ic_tracks", "tracks", "Tracks");

        // Core 2-column Bento rows
        addTile(ctx, ExpressiveCollectionBridge.ITEM_ALBUMS, ROLE_STANDARD, TONE_SECONDARY,
                ExpressiveCoverShapes.SHAPE_SQUIRCLE, ExpressiveCoverShapes.SHAPE_COOKIE_6,
                "ic_album", "albums", "Albums");
        addTile(ctx, ExpressiveCollectionBridge.ITEM_ARTISTS, ROLE_STANDARD, TONE_TERTIARY,
                ExpressiveCoverShapes.SHAPE_COOKIE_6, ExpressiveCoverShapes.SHAPE_PUFFY_DIAMOND,
                "ic_artist", "artists", "Artists");
        addTile(ctx, ExpressiveCollectionBridge.ITEM_MIXES_RADIO, ROLE_STANDARD, TONE_PRIMARY,
                ExpressiveCoverShapes.SHAPE_SOFT_BURST, ExpressiveCoverShapes.SHAPE_COOKIE_8,
                "ic_radio", "mixes_and_radio", "Mixes & Radio");
        addTile(ctx, ExpressiveCollectionBridge.ITEM_VIDEOS, ROLE_STANDARD, TONE_SECONDARY,
                ExpressiveCoverShapes.SHAPE_PUFFY_DIAMOND, ExpressiveCoverShapes.SHAPE_SQUIRCLE,
                "ic_videos", "videos", "Videos");

        if (includePurchases) {
            addTile(ctx, ExpressiveCollectionBridge.ITEM_PURCHASES, ROLE_STANDARD, TONE_PRIMARY,
                    ExpressiveCoverShapes.SHAPE_COOKIE_6, ExpressiveCoverShapes.SHAPE_CLOVER_4,
                    "ic_menu_my_collection", "my_collection_purchases", "Purchases");
        }
        if (includeSaveForLater) {
            addTile(ctx, ExpressiveCollectionBridge.ITEM_SAVE_FOR_LATER, ROLE_STANDARD, TONE_TERTIARY,
                    ExpressiveCoverShapes.SHAPE_CLOVER_4, ExpressiveCoverShapes.SHAPE_COOKIE_6,
                    "ic_bookmark", "save_for_later", "Save for Later");
        }

        int onlineCount = tiles.size();
        Tile downloads = new Tile(
                ExpressiveCollectionBridge.ITEM_DOWNLOADS,
                ROLE_DOWNLOADS,
                TONE_SECONDARY,
                ExpressiveCoverShapes.SHAPE_SQUIRCLE,
                ExpressiveCoverShapes.SHAPE_SOFT_BURST,
                resolveString(ctx, "my_collection_downloads", "Downloads"),
                loadMutatedDrawable(ctx, "ic_downloaded")
        );
        // Dynamic zero-orphan packing: full-width stadium capsule when onlineCount is even, paired card when odd.
        downloads.span = (onlineCount % 2 == 0) ? 2 : 1;
        tiles.add(downloads);

        for (Tile t : tiles) {
            if (t.role == ROLE_HERO_PRIMARY || t.role == ROLE_HERO_TERTIARY) {
                t.baseRadiusPx = dp(30f);
                t.pressedRadiusPx = dp(18f);
            } else if (t.role == ROLE_DOWNLOADS && t.span == 2) {
                t.baseRadiusPx = dp(36f); // Updated dynamically to h * 0.5f in layoutTiles
                t.pressedRadiusPx = dp(18f);
            } else {
                t.baseRadiusPx = dp(26f);
                t.pressedRadiusPx = dp(16f);
            }
        }
    }

    private void addTile(
            Context ctx,
            int eventKey,
            int role,
            int toneFamily,
            int badgeShape,
            int blobShape,
            String drawableName,
            String stringName,
            String fallbackLabel
    ) {
        tiles.add(new Tile(
                eventKey,
                role,
                toneFamily,
                badgeShape,
                blobShape,
                resolveString(ctx, stringName, fallbackLabel),
                loadMutatedDrawable(ctx, drawableName)
        ));
    }

    private int layoutTiles(int totalWidth) {
        float padH = dp(16f);
        float padTop = dp(10f);
        float padBottom = dp(8f);
        float colGap = dp(12f);
        float rowGap = dp(12f);

        float usableWidth = Math.max(0f, totalWidth - padH * 2f);
        float halfWidth = Math.max(0f, (usableWidth - colGap) * 0.5f);

        // Gently scale row heights up if user enlarged system font size.
        float fontScaleExtra = Math.max(0f, Math.min(0.45f, fontScale - 1f)) * dp(18f);
        float heroH = dp(124f) + fontScaleExtra;
        float stdH = dp(98f) + fontScaleExtra;
        float bannerH = dp(72f) + fontScaleExtra * 0.65f;

        float y = padTop;
        int i = 0;
        int count = tiles.size();
        while (i < count) {
            Tile first = tiles.get(i);
            if (first.span == 2 || i + 1 >= count) {
                boolean isBanner = first.role == ROLE_DOWNLOADS && first.span == 2;
                float h = isBanner
                        ? bannerH
                        : (first.role == ROLE_HERO_PRIMARY || first.role == ROLE_HERO_TERTIARY ? heroH : stdH);
                if (isBanner) {
                    first.baseRadiusPx = h * 0.5f;
                }
                first.bounds.set(padH, y, padH + usableWidth, y + h);
                y += h;
                i += 1;
            } else {
                Tile second = tiles.get(i + 1);
                float h = (first.role == ROLE_HERO_PRIMARY || first.role == ROLE_HERO_TERTIARY) ? heroH : stdH;
                first.bounds.set(padH, y, padH + halfWidth, y + h);
                second.bounds.set(padH + halfWidth + colGap, y, padH + usableWidth, y + h);
                y += h;
                i += 2;
            }
            if (i < count) {
                y += rowGap;
            }
        }

        lastLayoutWidth = totalWidth;
        return Math.round(y + padBottom);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED || width <= 0) {
            width = getResources().getDisplayMetrics().widthPixels;
        }
        int desiredHeight = layoutTiles(width);
        setMeasuredDimension(width, resolveSize(desiredHeight, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0) {
            layoutTiles(w);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        invalidate();
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (hasWindowFocus) {
            invalidate();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        for (Tile t : tiles) {
            t.cancelAnimations();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        if (width <= 0) {
            return;
        }
        if (lastLayoutWidth != width) {
            layoutTiles(width);
        }

        boolean light = MaterialYouColorEngine.isLightMode();
        int surfaceContainer = MaterialYouColorEngine.getSurfaceContainer();
        int surfaceContainerHigh = MaterialYouColorEngine.getSurfaceContainerHigh();
        int surfaceContainerHighest = MaterialYouColorEngine.getSurfaceContainerHighest();
        int primaryAccent = MaterialYouColorEngine.getPrimaryAccent();
        int primaryContainer = MaterialYouColorEngine.getPrimaryContainer();
        int onPrimary = MaterialYouColorEngine.getOnPrimary();
        int onPrimaryContainer = MaterialYouColorEngine.getOnPrimaryContainer();
        int secondaryContainer = MaterialYouColorEngine.getSecondaryContainer();
        int onSecondaryContainer = MaterialYouColorEngine.getOnSecondaryContainer();
        int tertiaryAccent = MaterialYouColorEngine.getTertiaryAccent();
        int tertiaryContainer = MaterialYouColorEngine.getTertiaryContainer();
        int onTertiary = MaterialYouColorEngine.getOnTertiary();
        int onTertiaryContainer = MaterialYouColorEngine.getOnTertiaryContainer();
        int onSurface = MaterialYouColorEngine.getOnSurface();
        int onSurfaceVariant = MaterialYouColorEngine.getOnSurfaceVariant();

        for (int i = 0, n = tiles.size(); i < n; i++) {
            drawTile(
                    canvas,
                    tiles.get(i),
                    light,
                    surfaceContainer,
                    surfaceContainerHigh,
                    surfaceContainerHighest,
                    primaryAccent,
                    primaryContainer,
                    onPrimary,
                    onPrimaryContainer,
                    secondaryContainer,
                    onSecondaryContainer,
                    tertiaryAccent,
                    tertiaryContainer,
                    onTertiary,
                    onTertiaryContainer,
                    onSurface,
                    onSurfaceVariant
            );
        }
    }

    private void drawTile(
            Canvas canvas,
            Tile tile,
            boolean light,
            int surfaceContainer,
            int surfaceContainerHigh,
            int surfaceContainerHighest,
            int primaryAccent,
            int primaryContainer,
            int onPrimary,
            int onPrimaryContainer,
            int secondaryContainer,
            int onSecondaryContainer,
            int tertiaryAccent,
            int tertiaryContainer,
            int onTertiary,
            int onTertiaryContainer,
            int onSurface,
            int onSurfaceVariant
    ) {
        RectF bounds = tile.bounds;
        if (bounds.isEmpty()) {
            return;
        }

        boolean isDownloads = tile.role == ROLE_DOWNLOADS;
        boolean dimmed = isOffline && !isDownloads;
        boolean isHero = tile.role == ROLE_HERO_PRIMARY || tile.role == ROLE_HERO_TERTIARY;
        boolean isBanner = isDownloads && tile.span == 2;

        // Resolve borderless Monet tonal fills, shaped badge colors, corner shape tint & label ink
        int gradStart;
        int gradEnd;
        int badgeBg;
        int iconTint;
        int labelColor;
        int chevBg = primaryContainer;
        int chevIconTint = onPrimaryContainer;
        int heroAccent = primaryAccent;
        int blobTint;
        int blobAlpha;
        int rippleColor;

        if (dimmed) {
            gradStart = surfaceContainer;
            gradEnd = surfaceContainer;
            badgeBg = surfaceContainerHighest;
            iconTint = onSurfaceVariant;
            labelColor = onSurface;
            chevBg = surfaceContainerHighest;
            chevIconTint = onSurfaceVariant;
            blobTint = onSurface;
            blobAlpha = 7;
            rippleColor = onSurfaceVariant;
        } else if (tile.role == ROLE_HERO_PRIMARY) {
            if (light) {
                gradStart = primaryContainer;
                gradEnd = MaterialYouColorEngine.blendRgb(primaryContainer, primaryAccent, 0.14f);
            } else {
                gradStart = MaterialYouColorEngine.blendRgb(primaryContainer, surfaceContainerHigh, 0.16f);
                gradEnd = MaterialYouColorEngine.blendRgb(primaryContainer, surfaceContainer, 0.42f);
            }
            badgeBg = primaryAccent;
            iconTint = onPrimary;
            labelColor = onPrimaryContainer;
            heroAccent = primaryAccent;
            chevBg = MaterialYouColorEngine.withAlpha(heroAccent, light ? 36 : 42);
            chevIconTint = labelColor;
            blobTint = primaryAccent;
            blobAlpha = light ? 24 : 20;
            rippleColor = primaryAccent;
        } else if (tile.role == ROLE_HERO_TERTIARY) {
            if (light) {
                gradStart = tertiaryContainer;
                gradEnd = MaterialYouColorEngine.blendRgb(tertiaryContainer, tertiaryAccent, 0.14f);
            } else {
                gradStart = MaterialYouColorEngine.blendRgb(tertiaryContainer, surfaceContainerHigh, 0.16f);
                gradEnd = MaterialYouColorEngine.blendRgb(tertiaryContainer, surfaceContainer, 0.42f);
            }
            badgeBg = tertiaryAccent;
            iconTint = onTertiary;
            labelColor = onTertiaryContainer;
            heroAccent = tertiaryAccent;
            chevBg = MaterialYouColorEngine.withAlpha(heroAccent, light ? 36 : 42);
            chevIconTint = labelColor;
            blobTint = tertiaryAccent;
            blobAlpha = light ? 24 : 20;
            rippleColor = tertiaryAccent;
        } else if (isDownloads) {
            if (isOffline) {
                if (light) {
                    gradStart = primaryContainer;
                    gradEnd = MaterialYouColorEngine.blendRgb(primaryContainer, primaryAccent, 0.16f);
                } else {
                    gradStart = MaterialYouColorEngine.blendRgb(primaryContainer, surfaceContainerHigh, 0.14f);
                    gradEnd = MaterialYouColorEngine.blendRgb(primaryContainer, surfaceContainer, 0.36f);
                }
                badgeBg = primaryAccent;
                iconTint = onPrimary;
                chevBg = primaryAccent;
                chevIconTint = onPrimary;
                labelColor = onPrimaryContainer;
                blobAlpha = 20;
            } else {
                gradStart = MaterialYouColorEngine.blendRgb(surfaceContainerHigh, secondaryContainer, light ? 0.58f : 0.44f);
                gradEnd = MaterialYouColorEngine.blendRgb(surfaceContainer, primaryContainer, light ? 0.24f : 0.18f);
                badgeBg = primaryContainer;
                iconTint = onPrimaryContainer;
                chevBg = primaryContainer;
                chevIconTint = onPrimaryContainer;
                labelColor = onSurface;
                blobAlpha = 15;
            }
            blobTint = primaryAccent;
            rippleColor = primaryAccent;
        } else {
            int toneContainer;
            int onToneContainer;
            int accent;
            if (tile.toneFamily == TONE_PRIMARY) {
                toneContainer = primaryContainer;
                onToneContainer = onPrimaryContainer;
                accent = primaryAccent;
            } else if (tile.toneFamily == TONE_TERTIARY) {
                toneContainer = tertiaryContainer;
                onToneContainer = onTertiaryContainer;
                accent = tertiaryAccent;
            } else {
                toneContainer = secondaryContainer;
                onToneContainer = onSecondaryContainer;
                accent = primaryAccent;
            }
            gradStart = MaterialYouColorEngine.blendRgb(surfaceContainerHigh, toneContainer, light ? 0.48f : 0.34f);
            gradEnd = MaterialYouColorEngine.blendRgb(surfaceContainer, toneContainer, light ? 0.22f : 0.14f);
            badgeBg = light ? toneContainer : MaterialYouColorEngine.blendRgb(toneContainer, accent, 0.16f);
            iconTint = onToneContainer;
            labelColor = onSurface;
            blobTint = accent;
            blobAlpha = light ? 16 : 13;
            rippleColor = accent;
        }

        // Rebuild gradient only if geometry, orientation, or gradient endpoints changed
        if (tile.cachedGradient == null
                || tile.cachedStartColor != gradStart
                || tile.cachedEndColor != gradEnd
                || tile.cachedLeft != bounds.left
                || tile.cachedTop != bounds.top
                || tile.cachedRight != bounds.right
                || tile.cachedBottom != bounds.bottom
                || tile.cachedHorizontal != isBanner) {
            float endY = isBanner ? bounds.top : bounds.bottom;
            tile.cachedGradient = new LinearGradient(
                    bounds.left, bounds.top,
                    bounds.right, endY,
                    gradStart, gradEnd,
                    Shader.TileMode.CLAMP
            );
            tile.cachedStartColor = gradStart;
            tile.cachedEndColor = gradEnd;
            tile.cachedLeft = bounds.left;
            tile.cachedTop = bounds.top;
            tile.cachedRight = bounds.right;
            tile.cachedBottom = bounds.bottom;
            tile.cachedHorizontal = isBanner;
        }

        float p = tile.pressProgress;
        float radius = tile.baseRadiusPx - (tile.baseRadiusPx - tile.pressedRadiusPx) * p;
        float scale = 1f - 0.048f * p;

        canvas.save();
        if (p > 0.001f) {
            canvas.scale(scale, scale, bounds.centerX(), bounds.centerY());
        }

        // 1. Borderless tonal gradient surface
        fillPaint.setShader(tile.cachedGradient);
        canvas.drawRoundRect(bounds, radius, radius, fillPaint);

        // 2. Clipped interior content (corner accent shape, shaped badge + icon, chevron, label, ripple)
        tile.clipPath.reset();
        tile.clipPath.addRoundRect(bounds, radius, radius, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(tile.clipPath);

        int contentAlpha = dimmed ? 112 : 255;
        int activeBadgeShape = (isDownloads && isOffline)
                ? ExpressiveCoverShapes.SHAPE_SOFT_BURST
                : tile.badgeShape;

        if (isBanner) {
            // 100% concentric Downloads stadium capsule: badge centered in left cap, circle chevron in right cap
            float capR = bounds.height() * 0.5f;
            float badgeSize = dp(44f);
            float badgeCx = bounds.left + capR;
            float badgeCy = bounds.centerY();

            drawShapedBadge(
                    canvas, tile.badgePath, badgeCx, badgeCy, badgeSize,
                    activeBadgeShape, badgeBg, contentAlpha, p
            );
            if (tile.iconDrawable != null) {
                drawTintedIcon(canvas, tile.iconDrawable, badgeCx, badgeCy, dp(21f), 0f, iconTint, contentAlpha);
            }

            float chevRadius = dp(20f);
            float chevCx = bounds.right - capR;
            float chevCy = bounds.centerY();
            badgePaint.setColor(chevBg);
            badgePaint.setAlpha(contentAlpha);
            canvas.drawCircle(chevCx, chevCy, chevRadius, badgePaint);
            if (chevronDrawable != null) {
                drawTintedIcon(canvas, chevronDrawable, chevCx, chevCy, dp(16f), 0f, chevIconTint, contentAlpha);
            }

            float textX = badgeCx + badgeSize * 0.5f + dp(14f);
            float maxTextWidth = Math.max(dp(40f), (chevCx - chevRadius - dp(10f)) - textX);
            drawFittedLabel(
                    canvas, tile.label, textX, bounds.centerY(), true, false,
                    maxTextWidth, sp(16.5f), sp(12.5f), labelColor, contentAlpha
            );
        } else {
            // Subtle M3 Expressive shape tucked cleanly behind top-right corner (never collides with badge/text)
            float blobRadius = isHero ? dp(62f) : dp(46f);
            float blobCx = bounds.right + dp(4f);
            float blobCy = bounds.top + dp(4f);
            ExpressiveCoverShapes.buildStaticShapePath(
                    tile.blobPath, shapeScratch, blobCx, blobCy, blobRadius, tile.blobShape);
            blobPaint.setColor(blobTint);
            blobPaint.setAlpha(blobAlpha);
            canvas.save();
            canvas.rotate(-10f + 8f * p, blobCx, blobCy);
            canvas.drawPath(tile.blobPath, blobPaint);
            canvas.restore();

            // Unified 16dp left edge & symmetric vertical padding across Hero & Standard cards
            float padX = dp(16f);
            float padY = isHero ? dp(16f) : dp(14f);
            float badgeSize = isHero ? dp(46f) : dp(42f);
            float iconSize = isHero ? dp(22f) : dp(20f);

            float badgeCx = bounds.left + padX + badgeSize * 0.5f;
            float badgeCy = bounds.top + padY + badgeSize * 0.5f;

            drawShapedBadge(
                    canvas, tile.badgePath, badgeCx, badgeCy, badgeSize,
                    activeBadgeShape, badgeBg, contentAlpha, p
            );
            if (tile.iconDrawable != null) {
                drawTintedIcon(canvas, tile.iconDrawable, badgeCx, badgeCy, iconSize, 0f, iconTint, contentAlpha);
            }

            // Hero cards get a clean 32dp circular chevron pill aligned horizontally with badgeCy & flush at right padX
            if (isHero) {
                float chevRadius = dp(16f);
                float chevCx = bounds.right - padX - chevRadius;
                float chevCy = badgeCy;
                badgePaint.setColor(chevBg);
                badgePaint.setAlpha(contentAlpha);
                canvas.drawCircle(chevCx, chevCy, chevRadius, badgePaint);
                if (chevronDrawable != null) {
                    drawTintedIcon(canvas, chevronDrawable, chevCx, chevCy, dp(15f), 0f, chevIconTint, contentAlpha);
                }
            }

            float textX = bounds.left + padX;
            float baselineY = bounds.bottom - padY;
            float maxTextWidth = Math.max(dp(40f), bounds.width() - padX * 2f);
            float startTextSize = isHero ? sp(18.5f) : sp(15.5f);
            float minTextSize = isHero ? sp(13f) : sp(12f);

            drawFittedLabel(
                    canvas, tile.label, textX, baselineY, false, isHero,
                    maxTextWidth, startTextSize, minTextSize, labelColor, contentAlpha
            );
        }

        // Clipped radial press ripple
        if (tile.rippleAlpha > 0.005f) {
            int alpha = Math.max(0, Math.min(255, Math.round(tile.rippleAlpha * 56f)));
            ripplePaint.setColor(MaterialYouColorEngine.withAlpha(rippleColor, alpha));
            float maxR = Math.max(bounds.width(), bounds.height()) * 1.15f;
            canvas.drawCircle(tile.rippleCx, tile.rippleCy, dp(16f) + maxR * tile.rippleRadiusFrac, ripplePaint);
        }

        canvas.restore(); // End tile clip
        canvas.restore(); // End press transform
    }

    private static float opticalScaleForShape(int shapeIndex) {
        switch (shapeIndex) {
            case ExpressiveCoverShapes.SHAPE_SQUIRCLE:
                return 1.07f;
            case ExpressiveCoverShapes.SHAPE_CLOVER_4:
                return 1.06f;
            case ExpressiveCoverShapes.SHAPE_PUFFY_DIAMOND:
                return 1.05f;
            case ExpressiveCoverShapes.SHAPE_COOKIE_6:
                return 1.04f;
            case ExpressiveCoverShapes.SHAPE_COOKIE_8:
                return 1.03f;
            case ExpressiveCoverShapes.SHAPE_SOFT_BURST:
                return 1.02f;
            default:
                return 1.04f;
        }
    }

    private void drawShapedBadge(
            Canvas canvas,
            Path outPath,
            float cx,
            float cy,
            float diameterPx,
            int shapeIndex,
            int bgColor,
            int alpha,
            float pressProgress
    ) {
        float radiusPx = diameterPx * 0.5f * opticalScaleForShape(shapeIndex);
        ExpressiveCoverShapes.buildStaticShapePath(
                outPath, shapeScratch, cx, cy, radiusPx, shapeIndex);
        badgePaint.setColor(bgColor);
        badgePaint.setAlpha(alpha);
        canvas.save();
        if (pressProgress > 0.001f) {
            float badgeScale = 1f + 0.08f * pressProgress;
            canvas.rotate(14f * pressProgress, cx, cy);
            canvas.scale(badgeScale, badgeScale, cx, cy);
        }
        canvas.drawPath(outPath, badgePaint);
        canvas.restore();
    }

    private void drawTintedIcon(
            Canvas canvas,
            Drawable drawable,
            float cx,
            float cy,
            float sizePx,
            float rotationDeg,
            int tintColor,
            int alpha
    ) {
        int half = Math.round(sizePx * 0.5f);
        int left = Math.round(cx) - half;
        int top = Math.round(cy) - half;
        drawable.setAlpha(255);
        drawable.setColorFilter(new PorterDuffColorFilter(
                MaterialYouColorEngine.withAlpha(tintColor, alpha),
                PorterDuff.Mode.SRC_IN));
        drawable.setBounds(left, top, left + half * 2, top + half * 2);
        if (rotationDeg != 0f) {
            canvas.save();
            canvas.rotate(rotationDeg, cx, cy);
            drawable.draw(canvas);
            canvas.restore();
        } else {
            drawable.draw(canvas);
        }
    }

    private void drawFittedLabel(
            Canvas canvas,
            String label,
            float x,
            float anchorY,
            boolean centerVertically,
            boolean useHeroTypeface,
            float maxWidth,
            float initialSizePx,
            float minSizePx,
            int color,
            int alpha
    ) {
        if (label == null || label.isEmpty()) {
            return;
        }
        textPaint.setTypeface(useHeroTypeface ? heroTypeface : stdTypeface);
        float size = initialSizePx;
        textPaint.setTextSize(size);
        float measured = textPaint.measureText(label);
        while (measured > maxWidth && size > minSizePx) {
            size = Math.max(minSizePx, size - sp(0.75f));
            textPaint.setTextSize(size);
            measured = textPaint.measureText(label);
        }

        String display = measured > maxWidth
                ? TextUtils.ellipsize(label, textPaint, maxWidth, TextUtils.TruncateAt.END).toString()
                : label;

        textPaint.setColor(color);
        textPaint.setAlpha(alpha);

        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float drawY = centerVertically
                ? anchorY - (fm.ascent + fm.descent) * 0.5f
                : anchorY - fm.descent * 0.65f;
        canvas.drawText(display, x, drawY, textPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        float x = event.getX();
        float y = event.getY();

        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                int hit = findTileAt(x, y);
                if (hit < 0) {
                    return false;
                }
                pressedIndex = hit;
                downX = x;
                downY = y;
                Tile tile = tiles.get(hit);
                startPressAnim(tile, x, y);
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (pressedIndex >= 0 && pressedIndex < tiles.size()) {
                    Tile tile = tiles.get(pressedIndex);
                    float dx = x - downX;
                    float dy = y - downY;
                    if (dx * dx + dy * dy > touchSlop * touchSlop || !tile.bounds.contains(x, y)) {
                        startReleaseAnim(tile);
                        pressedIndex = -1;
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                if (pressedIndex >= 0 && pressedIndex < tiles.size()) {
                    startReleaseAnim(tiles.get(pressedIndex));
                }
                pressedIndex = -1;
                return false;
            }
            case MotionEvent.ACTION_UP: {
                int hit = pressedIndex;
                pressedIndex = -1;
                if (hit >= 0 && hit < tiles.size()) {
                    Tile tile = tiles.get(hit);
                    startReleaseAnim(tile);
                    float dx = x - downX;
                    float dy = y - downY;
                    if (dx * dx + dy * dy <= touchSlop * touchSlop && tile.bounds.contains(x, y)) {
                        performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                        playSoundEffect(SoundEffectConstants.CLICK);
                        ExpressiveCollectionBridge.onTileClicked(tile.eventKey);
                        return true;
                    }
                }
                return false;
            }
            default:
                return super.onTouchEvent(event);
        }
    }

    private int findTileAt(float x, float y) {
        for (int i = 0, n = tiles.size(); i < n; i++) {
            if (tiles.get(i).bounds.contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    private void startPressAnim(Tile tile, float touchX, float touchY) {
        if (tile.pressAnim != null) {
            tile.pressAnim.cancel();
        }
        if (tile.rippleAnim != null) {
            tile.rippleAnim.cancel();
        }

        tile.rippleCx = touchX;
        tile.rippleCy = touchY;
        tile.rippleRadiusFrac = 0f;
        tile.rippleAlpha = 1f;

        ValueAnimator pa = ValueAnimator.ofFloat(tile.pressProgress, 1f);
        pa.setDuration(105L);
        pa.setInterpolator(PRESS_INTERP);
        pa.addUpdateListener(anim -> {
            tile.pressProgress = (float) anim.getAnimatedValue();
            invalidate();
        });
        pa.start();
        tile.pressAnim = pa;

        ValueAnimator ra = ValueAnimator.ofFloat(0f, 1f);
        ra.setDuration(260L);
        ra.setInterpolator(PRESS_INTERP);
        ra.addUpdateListener(anim -> {
            tile.rippleRadiusFrac = (float) anim.getAnimatedValue();
            invalidate();
        });
        ra.start();
        tile.rippleAnim = ra;
    }

    private void startReleaseAnim(Tile tile) {
        if (tile.pressAnim != null) {
            tile.pressAnim.cancel();
        }
        if (tile.rippleAnim != null) {
            tile.rippleAnim.cancel();
        }

        ValueAnimator pa = ValueAnimator.ofFloat(tile.pressProgress, 0f);
        pa.setDuration(290L);
        pa.setInterpolator(RELEASE_SPRING_INTERP);
        pa.addUpdateListener(anim -> {
            tile.pressProgress = Math.max(0f, (float) anim.getAnimatedValue());
            invalidate();
        });
        pa.start();
        tile.pressAnim = pa;

        ValueAnimator ra = ValueAnimator.ofFloat(tile.rippleAlpha, 0f);
        ra.setDuration(220L);
        ra.setInterpolator(PRESS_INTERP);
        ra.addUpdateListener(anim -> {
            tile.rippleAlpha = Math.max(0f, (float) anim.getAnimatedValue());
            invalidate();
        });
        ra.start();
        tile.rippleAnim = ra;
    }

    private static Drawable loadMutatedDrawable(Context ctx, String name) {
        try {
            Resources res = ctx.getResources();
            int id = res.getIdentifier(name, "drawable", ctx.getPackageName());
            if (id != 0) {
                Drawable d = res.getDrawable(id, ctx.getTheme());
                if (d != null) {
                    return d.mutate();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String resolveString(Context ctx, String name, String fallback) {
        try {
            Resources res = ctx.getResources();
            int id = res.getIdentifier(name, "string", ctx.getPackageName());
            if (id != 0) {
                CharSequence text = res.getText(id);
                if (text != null && text.length() > 0) {
                    return text.toString();
                }
            }
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private float dp(float dp) {
        return dp * density;
    }

    private float sp(float sp) {
        return sp * fontScale * density;
    }
}
