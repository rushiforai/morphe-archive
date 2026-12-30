package app.voidhack.extension.applemusic.glass;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.view.animation.LinearInterpolator;

/** Shapes the native Now Playing sheet using its own drag and settle progress. */
final class GlassPlayerTransition {
    private final ViewGroup sheet;
    private final ViewGroup player;
    private final View mini;
    private final GlassPlayerMetadata metadata;
    private final GradientDrawable grabber = new GradientDrawable();
    private final View artwork;
    private final View pages;
    private final View blur;
    private final NativePlayerBlur nativeBlur;
    private ValueAnimator returning;
    private final GlassPlayerMorph frame = new GlassPlayerMorph();
    private final Rect miniBounds = new Rect();
    private final Rect clip = new Rect();
    private final Rect surfaceBounds = new Rect();
    private int returnOffset;
    private final GlassDrawable surface;
    private final Drawable originalBackground;
    private final Drawable background;
    private final ViewOutlineProvider outline = new ViewOutlineProvider() {
        @Override public void getOutline(View view, Outline result) {
            result.setRoundRect(clip, radius);
        }
    };
    private ViewOutlineProvider originalOutline;
    private boolean originalClip;
    private boolean running;
    private float radius;

    GlassPlayerTransition(ViewGroup sheet, ViewGroup player, View mini, View target) {
        this.sheet = sheet;
        this.player = player;
        this.mini = mini;
        artwork = LiquidGlass.find(mini, "video_surface_container");
        pages = LiquidGlass.find(player, "player_fragments_host");
        blur = target == null ? LiquidGlass.find(sheet.getRootView(), "mini_player_blur") : null;
        nativeBlur = blur == null ? null : new NativePlayerBlur(blur, mini);
        grabber.setColor(Color.WHITE);
        grabber.setCornerRadius(dp(2));
        metadata = Build.VERSION.SDK_INT >= 29 ? new GlassPlayerMetadata(player, mini) : null;
        // Keep the shader and background attached across both endpoints. Changing
        // the sheet's background for the first time during a slide requests layout.
        surface = new GlassDrawable(sheet, target == null ? null : LiquidGlass.backdrop(target, sheet));
        surface.setTransitionShape(surfaceBounds, 0f);
        surface.setAlpha(0);
        originalBackground = sheet.getBackground();
        if (originalBackground == null) {
            background = surface;
        } else {
            LayerDrawable layers = new LayerDrawable(new Drawable[]{originalBackground, surface});
            layers.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
            background = layers;
        }
        sheet.setBackground(background);
        if (background instanceof LayerDrawable layers) originalBackground.setCallback(layers);
    }

    boolean isRunning() { return running; }

    boolean canAnimate(float progress) {
        return GlassPlayerMorph.isIntermediate(progress) && ValueAnimator.areAnimatorsEnabled()
                && mini.getWidth() > 0 && mini.getHeight() > 0
                && player.getWidth() > 0 && player.getHeight() > 0;
    }

    void invalidate() {
        sheet.invalidate();
        player.invalidate();
    }

    void update(float progress, GlassDrawable miniGlass) {
        boolean animate = canAnimate(progress);
        boolean enabled = animate || (!GlassPlayerMorph.isIntermediate(progress) && ValueAnimator.areAnimatorsEnabled());
        if (frame.trackReturn(progress, SystemClock.uptimeMillis(), enabled && mini.isAttachedToWindow())) {
            startReturn();
        } else if (frame.returnStrength == 0f) {
            stopReturn();
        }
        updateGrabber(animate || progress >= 1f ? progress : 0f);
        if (animate) {
            mini.getDrawingRect(miniBounds);
            player.offsetDescendantRectToMyCoords(mini, miniBounds);
        }
        boolean moving = frame.update(progress, animate, miniBounds.left, miniBounds.top,
                miniBounds.right, miniBounds.bottom, player.getWidth(), player.getHeight());
        if (miniGlass != null) miniGlass.setAlpha(frame.miniAlpha);
        if (nativeBlur != null) {
            if (frame.glassAlpha > 0 && nativeBlur.begin()) {
                frame.useNativeBlur(miniBounds.bottom, miniBounds.height());
            } else {
                nativeBlur.restore();
            }
        }
        if (surface.sheetFill != frame.sheetFill) {
            surface.sheetFill = frame.sheetFill;
            surface.invalidateSelf();
        }
        surface.setAlpha(miniGlass == null ? 0 : frame.glassAlpha);
        if (!moving) {
            restore();
            return;
        }
        if (miniGlass != null) surface.dark = miniGlass.dark;
        updateShape();
        if (!running) {
            running = true;
            originalOutline = player.getOutlineProvider();
            originalClip = player.getClipToOutline();
            player.setOutlineProvider(outline);
            player.setClipToOutline(true);
        }
        if (metadata != null) {
            // On the first drag the full player can still be waiting for layout.
            // Its unscaled artwork must not push the visible mini title sideways.
            if (nativeBlur != null && mini.getParent() instanceof View panel && panel.getAlpha() == 1f) {
                metadata.release();
            } else {
                metadata.update(progress, frame.metadataAlpha);
            }
        }
    }

    void refreshNativeBlur() {
        if (nativeBlur != null) nativeBlur.position(player, clip, radius);
    }

    private void updateShape() {
        int top = frame.top + returnOffset;
        int bottom = frame.bottom + returnOffset;
        if (clip.left != frame.left || clip.top != top || clip.right != frame.right
                || clip.bottom != bottom || radius != frame.radius) {
            clip.set(frame.left, top, frame.right, bottom);
            radius = frame.radius;
            player.invalidateOutline();
        }
        refreshNativeBlur();
        // Apple Music supplies the artwork, controls and palette. Fade the live glass
        // underneath them early so the renderer never filters a full-screen sheet.
        if (surface.sheetFill > 0 || frame.glassAlpha > 0) {
            surfaceBounds.set(clip);
            sheet.offsetDescendantRectToMyCoords(player, surfaceBounds);
            surface.setTransitionShape(surfaceBounds, radius);
        }
    }

    private int dp(int value) {
        return Math.round(value * sheet.getResources().getDisplayMetrics().density);
    }

    private void updateGrabber(float slide) {
        int alpha = Math.round(96f * GlassPlayerMorph.grabberAlpha(slide));
        if (alpha == 0 || sheet.getWidth() >= sheet.getHeight()) {
            sheet.getOverlay().remove(grabber);
            return;
        }
        int center = sheet.getWidth() / 2;
        int top = dp(10);
        if (Build.VERSION.SDK_INT >= 30 && sheet.getRootWindowInsets() != null) {
            top += sheet.getRootWindowInsets().getInsets(WindowInsets.Type.statusBars()).top;
        }
        grabber.setBounds(center - dp(30), top, center + dp(30), top + dp(4));
        grabber.setAlpha(alpha);
        sheet.getOverlay().add(grabber);
    }

    private void startReturn() {
        float restingY = mini.getTranslationY();
        float artworkY = artwork == null ? 0f : artwork.getTranslationY();
        float pagesY = pages == null ? 0f : pages.getTranslationY();
        float blurY = blur == null ? 0f : blur.getTranslationY();
        returning = ValueAnimator.ofFloat(0f, 1f);
        returning.setDuration(260);
        returning.setInterpolator(new LinearInterpolator());
        returning.addUpdateListener(animator -> {
            float t = animator.getAnimatedFraction();
            float height = frame.returnStrength * mini.getHeight();
            float dy = height * GlassPlayerMorph.pillDip(t);
            mini.setTranslationY(restingY + dy);
            // Apple Music moves the full-size cover until the last frame, then
            // swaps in the mini cover. Both must arrive at the same screen Y.
            float coverDip = height * GlassPlayerMorph.artworkDip(t);
            if (pages != null) pages.setTranslationY(pagesY + coverDip);
            if (artwork != null) artwork.setTranslationY(artworkY + coverDip - dy);
            if (blur != null) blur.setTranslationY(blurY + dy);
            returnOffset = Math.round(dy);
            if (running) updateShape();
            if (t >= 1f) returning = null;
        });
        returning.start();
    }

    private void stopReturn() {
        if (returning != null) returning.end();
    }

    void release(GlassDrawable miniGlass) {
        stopReturn();
        if (nativeBlur != null) nativeBlur.restore();
        sheet.getOverlay().remove(grabber);
        restore();
        if (miniGlass != null) miniGlass.setAlpha(255);
        if (sheet.getBackground() == background) sheet.setBackground(originalBackground);
        if (surface.backdrop != null) surface.backdrop.release();
    }

    private void restore() {
        if (!running) return;
        running = false;
        if (metadata != null) metadata.release();
        player.setOutlineProvider(originalOutline);
        player.setClipToOutline(originalClip);
    }
}
