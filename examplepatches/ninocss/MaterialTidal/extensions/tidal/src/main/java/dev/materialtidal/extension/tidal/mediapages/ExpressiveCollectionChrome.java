package dev.materialtidal.extension.tidal.mediapages;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.WeakHashMap;

import dev.materialtidal.extension.tidal.navbar.ExpressiveCoverShapes;
import dev.materialtidal.extension.tidal.playlist.ExpressiveMediaStyleKit;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Shared borderless Material 3 Expressive visual primitives for Collection subpages
 * ({@code MyPlaylistsView}, {@code FavoriteTracksFragment}), matching the Bento Collection
 * grid's polar shapes, ambient top glow, {@code 40dp} {@code 14dp}-squircle toolbar pills,
 * and zero-outline tonal surfaces.
 */
final class ExpressiveCollectionChrome {

    private static final WeakHashMap<View, Boolean> PADDED_TOOLBARS = new WeakHashMap<>();

    private ExpressiveCollectionChrome() {
    }

    static Typeface typeface(int weight) {
        if (dev.materialtidal.extension.tidal.theme.ExpressiveFontEngine.isOverrideActive()) {
            return dev.materialtidal.extension.tidal.theme.ExpressiveFontEngine.resolveTypeface(weight, false);
        }
        if (Build.VERSION.SDK_INT >= 28) {
            return Typeface.create(Typeface.SANS_SERIF, weight, false);
        }
        return Typeface.create("sans-serif-medium", Typeface.BOLD);
    }

    static float opticalScaleForShape(int shapeIndex) {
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

    static Drawable createTopGlowBackground(final int glowHeightPx) {
        return new Drawable() {
            private final Paint basePaint = new Paint();
            private final Paint glowPaint = new Paint();
            private int cachedStart;
            private int cachedEnd;
            private int cachedWidth = -1;
            private int cachedGlowH = -1;
            private LinearGradient cachedShader;

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                if (b.isEmpty()) {
                    return;
                }
                int surfaceBase = MaterialYouColorEngine.getSurfaceBase();
                int glowTop = MaterialYouColorEngine.getHomeAmbientGlowTopColor(
                        MaterialYouConfig.getEffectiveHomeAmbientGlow());

                basePaint.setColor(surfaceBase);
                canvas.drawRect(b, basePaint);

                if (glowTop == surfaceBase || glowHeightPx <= 0) {
                    return;
                }
                int h = Math.min(b.height(), glowHeightPx);
                if (cachedShader == null
                        || cachedStart != glowTop
                        || cachedEnd != surfaceBase
                        || cachedWidth != b.width()
                        || cachedGlowH != h) {
                    cachedShader = new LinearGradient(
                            b.left, b.top,
                            b.left, b.top + h,
                            glowTop, surfaceBase,
                            Shader.TileMode.CLAMP
                    );
                    cachedStart = glowTop;
                    cachedEnd = surfaceBase;
                    cachedWidth = b.width();
                    cachedGlowH = h;
                }
                glowPaint.setShader(cachedShader);
                canvas.drawRect(b.left, b.top, b.right, b.top + h, glowPaint);
            }

            @Override
            public void setAlpha(int alpha) {
                basePaint.setAlpha(alpha);
                glowPaint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                basePaint.setColorFilter(colorFilter);
                glowPaint.setColorFilter(colorFilter);
            }

            @Override
            public int getOpacity() {
                return PixelFormat.OPAQUE;
            }
        };
    }

    static Drawable createShapeBadgeDrawable(final int shapeIndex, final int fillColor) {
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            private final ExpressiveCoverShapes.Scratch scratch = new ExpressiveCoverShapes.Scratch();
            private int lastW = -1;
            private int lastH = -1;
            private int lastCx = Integer.MIN_VALUE;
            private int lastCy = Integer.MIN_VALUE;

            {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(fillColor);
            }

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                if (b.isEmpty()) {
                    return;
                }
                int w = b.width();
                int h = b.height();
                int cx = b.centerX();
                int cy = b.centerY();
                if (w != lastW || h != lastH || cx != lastCx || cy != lastCy) {
                    float radius = Math.min(w, h) * 0.5f * opticalScaleForShape(shapeIndex);
                    ExpressiveCoverShapes.buildStaticShapePath(path, scratch, cx, cy, radius, shapeIndex);
                    lastW = w;
                    lastH = h;
                    lastCx = cx;
                    lastCy = cy;
                }
                canvas.drawPath(path, paint);
            }

            @Override
            public void setAlpha(int alpha) {
                paint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                paint.setColorFilter(colorFilter);
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    static Drawable createExpressiveCardDrawable(
            final int startColor,
            final int endColor,
            final float cornerRadiusPx,
            final int cornerBlobShape,
            final int blobColor,
            final int blobAlpha,
            final boolean horizontal,
            final float density
    ) {
        return new Drawable() {
            private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint blobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rectF = new RectF();
            private final Path clipPath = new Path();
            private final Path blobPath = new Path();
            private final ExpressiveCoverShapes.Scratch scratch = new ExpressiveCoverShapes.Scratch();
            private float cachedL;
            private float cachedT;
            private float cachedR;
            private float cachedB;
            private LinearGradient cachedGrad;
            private float blobCx;
            private float blobCy;

            {
                fillPaint.setStyle(Paint.Style.FILL);
                blobPaint.setStyle(Paint.Style.FILL);
                blobPaint.setColor(MaterialYouColorEngine.withAlpha(blobColor, blobAlpha));
            }

            @Override
            public void draw(Canvas canvas) {
                Rect b = getBounds();
                if (b.isEmpty()) {
                    return;
                }
                rectF.set(b);
                if (cachedGrad == null
                        || cachedL != rectF.left
                        || cachedT != rectF.top
                        || cachedR != rectF.right
                        || cachedB != rectF.bottom) {
                    float endY = horizontal ? rectF.top : rectF.bottom;
                    cachedGrad = new LinearGradient(
                            rectF.left, rectF.top,
                            rectF.right, endY,
                            startColor, endColor,
                            Shader.TileMode.CLAMP
                    );
                    cachedL = rectF.left;
                    cachedT = rectF.top;
                    cachedR = rectF.right;
                    cachedB = rectF.bottom;
                    clipPath.reset();
                    clipPath.addRoundRect(rectF, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW);

                    if (cornerBlobShape >= 0 && blobAlpha > 0) {
                        blobCx = rectF.right + 4f * density;
                        blobCy = rectF.top + 4f * density;
                        ExpressiveCoverShapes.buildStaticShapePath(
                                blobPath, scratch, blobCx, blobCy, 60f * density, cornerBlobShape);
                    }
                }
                fillPaint.setShader(cachedGrad);
                canvas.drawRoundRect(rectF, cornerRadiusPx, cornerRadiusPx, fillPaint);

                if (cornerBlobShape >= 0 && blobAlpha > 0) {
                    canvas.save();
                    canvas.clipPath(clipPath);
                    canvas.rotate(-10f, blobCx, blobCy);
                    canvas.drawPath(blobPath, blobPaint);
                    canvas.restore();
                }
            }

            @Override
            public void setAlpha(int alpha) {
                fillPaint.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
                fillPaint.setColorFilter(colorFilter);
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    static Drawable createToolbarPillDrawable(final float density, final int fillColor, final int rippleColor) {
        final float pillSize = 40f * density;
        final float cornerRadius = 14f * density;
        Drawable content = new CenteredSquircleDrawable(pillSize, cornerRadius, fillColor);
        Drawable mask = new CenteredSquircleDrawable(pillSize, cornerRadius, 0xFFFFFFFF);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask);
    }

    private static final class CenteredSquircleDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rectF = new RectF();
        private final float sizePx;
        private final float cornerRadiusPx;

        CenteredSquircleDrawable(float sizePx, float cornerRadiusPx, int color) {
            this.sizePx = sizePx;
            this.cornerRadiusPx = cornerRadiusPx;
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) {
                return;
            }
            float w = Math.min(sizePx, b.width());
            float h = Math.min(sizePx, b.height());
            float halfW = w * 0.5f;
            float halfH = h * 0.5f;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            rectF.set(cx - halfW, cy - halfH, cx + halfW, cy + halfH);
            canvas.drawRoundRect(rectF, cornerRadiusPx, cornerRadiusPx, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static void styleExpressiveToolbar(ViewGroup toolbar, float density, float titleSp) {
        styleExpressiveToolbar(toolbar, density, titleSp, true);
    }

    static void styleExpressiveToolbar(ViewGroup toolbar, float density, float titleSp, boolean pills) {
        if (toolbar == null) {
            return;
        }
        int onSurface = MaterialYouColorEngine.getOnSurface();
        int surfaceContainerHigh = MaterialYouColorEngine.getSurfaceContainerHigh();
        int rippleColor = MaterialYouColorEngine.withAlpha(MaterialYouColorEngine.getPrimaryAccent(), 0x2A);

        toolbar.setBackgroundColor(Color.TRANSPARENT);
        toolbar.setElevation(0f);

        if (!Boolean.TRUE.equals(PADDED_TOOLBARS.get(toolbar))) {
            PADDED_TOOLBARS.put(toolbar, Boolean.TRUE);
            int padSide = ExpressiveMediaStyleKit.dp(density, 12f);
            toolbar.setPaddingRelative(padSide, toolbar.getPaddingTop(), padSide, toolbar.getPaddingBottom());
        }

        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                tv.setTextColor(onSurface);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, titleSp);
                tv.setTypeface(typeface(750));
                tv.setLetterSpacing(-0.02f);
                tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            } else if (child instanceof ImageButton) {
                if (pills) {
                    child.setBackground(createToolbarPillDrawable(density, surfaceContainerHigh, rippleColor));
                }
                ((ImageButton) child).setImageTintList(ColorStateList.valueOf(onSurface));
                child.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            } else if (child instanceof ViewGroup) {
                String clsName = child.getClass().getName();
                if (pills && clsName.endsWith("ActionMenuView")) {
                    ViewGroup menuGroup = (ViewGroup) child;
                    int maxButtonWidth = ExpressiveMediaStyleKit.dp(density, 64f);
                    for (int j = 0; j < menuGroup.getChildCount(); j++) {
                        View item = menuGroup.getChildAt(j);
                        if (item == null) {
                            continue;
                        }
                        String itemCls = item.getClass().getName();
                        if (itemCls.contains("SearchView")
                                || itemCls.contains("EditText")
                                || itemCls.contains("LinearLayout")) {
                            continue;
                        }
                        if (item.getWidth() > maxButtonWidth) {
                            continue;
                        }
                        if (itemCls.contains("ActionMenuItemView")
                                || itemCls.contains("OverflowMenuButton")
                                || item instanceof ImageView
                                || item instanceof TextView) {
                            item.setBackground(createToolbarPillDrawable(density, surfaceContainerHigh, rippleColor));
                        }
                    }
                }
            }
        }

        ExpressiveMediaStyleKit.tintToolbarMenuAndNav(toolbar, onSurface);
    }

    static void styleBorderlessPillButton(
            View button,
            int bgColor,
            int fgColor,
            int rippleColor,
            float radiusPx,
            float density,
            int idIcon,
            int idText
    ) {
        if (button == null) {
            return;
        }
        boolean enabled = button.isEnabled();

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(radiusPx);
        shape.setColor(bgColor);

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(radiusPx);
        mask.setColor(0xFFFFFFFF);

        button.setBackground(new RippleDrawable(ColorStateList.valueOf(rippleColor), shape, mask));
        button.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
        button.setPadding(
                ExpressiveMediaStyleKit.dp(density, 14f), 0,
                ExpressiveMediaStyleKit.dp(density, 14f), 0);
        button.setAlpha(enabled ? 1f : 0.42f);

        View icon = ExpressiveMediaStyleKit.findView(button, idIcon);
        if (icon instanceof ImageView) {
            ImageView iv = (ImageView) icon;
            iv.setImageTintList(ColorStateList.valueOf(fgColor));
            iv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            ViewGroup.LayoutParams ilp = iv.getLayoutParams();
            int iconSize = ExpressiveMediaStyleKit.dp(density, 21f);
            if (ilp != null && (ilp.width != iconSize || ilp.height != iconSize)) {
                ilp.width = iconSize;
                ilp.height = iconSize;
                iv.setLayoutParams(ilp);
            }
        }

        View text = ExpressiveMediaStyleKit.findView(button, idText);
        if (text instanceof TextView) {
            TextView tv = (TextView) text;
            tv.setTextColor(fgColor);
            tv.setTag(MaterialYouColorEngine.TAG_EXPRESSIVE_STYLED, Boolean.TRUE);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
            tv.setTypeface(typeface(700));
            tv.setLetterSpacing(-0.015f);
            tv.setSingleLine(true);
            tv.setEllipsize(TextUtils.TruncateAt.END);
        }
    }

    static void applyCardRowBackground(
            View itemView,
            int fillColor,
            int rippleColor,
            float radiusPx,
            int insetH,
            int insetV
    ) {
        if (itemView == null) {
            return;
        }
        GradientDrawable fill = new GradientDrawable();
        fill.setShape(GradientDrawable.RECTANGLE);
        fill.setCornerRadius(radiusPx);
        fill.setColor(fillColor);
        itemView.setBackground(new InsetDrawable(fill, insetH, insetV, insetH, insetV));

        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.RECTANGLE);
        mask.setCornerRadius(radiusPx);
        mask.setColor(0xFFFFFFFF);
        RippleDrawable ripple = new RippleDrawable(ColorStateList.valueOf(rippleColor), null, mask);
        itemView.setForeground(new InsetDrawable(ripple, insetH, insetV, insetH, insetV));
    }

    static Drawable loadMutatedDrawable(Context ctx, String name) {
        if (ctx == null || name == null) {
            return null;
        }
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

    static String resolveString(Context ctx, String name, String fallback) {
        if (ctx == null || name == null) {
            return fallback;
        }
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
}
