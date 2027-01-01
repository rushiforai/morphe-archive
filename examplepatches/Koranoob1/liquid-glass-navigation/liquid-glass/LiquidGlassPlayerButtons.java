/*
 * Unofficial Liquid Glass overlay for Morphe Patches. GPLv3, see LICENSE and NOTICE. 2026-12-27.
 *
 * How the shapes of the buttons and the pills of the quick actions are found is from GlassPlayerControlsPatch:
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/6539
 */
package app.morphe.extension.youtube.patches;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.shared.patches.LithoHostsPatch;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.LithoMountedDrawables;
import app.morphe.extension.youtube.shared.VideoSurfaces;

/**
 * V12.50: the backgrounds of the player buttons and of the quick actions as Liquid Glass, with nothing of the official
 * glass in them. Before, the lens ({@link LiquidGlassPlayer}) was put into the official classes at 23 places, each of which
 * could change with every official version. Now only the calls that make a background are replaced. Main thread only.
 */
public final class LiquidGlassPlayerButtons {
    /** How many layouts above a button are searched for the video, as the buttons are deep in the player. */
    private static final int MAX_VIDEO_ANCESTORS = 14;
    /** How much the sides of a circle can differ, as when it is inset by an odd number of pixels. */
    private static final int MAX_CIRCLE_SIDES_DIFFERENCE_PX = 2;

    private LiquidGlassPlayerButtons() {
    }

    private static final boolean ON = LiquidGlassPlayer.ENABLED && !Settings.HIDE_PLAYER_CONTROL_BUTTONS_BACKGROUND.get();

    /** If the backgrounds can be made here. The official liquid glass goes first where it is on, see apply.py. */
    static boolean isOn() {
        return ON;
    }

    /** @return The background drawn as glass, or the background itself if it already is. */
    static Drawable toGlass(Drawable background) {
        return background instanceof Button ? background : new Button(background);
    }

    /** @return The background of the app in the glass, or null if it is not glass that was made here. */
    static Drawable inGlass(Drawable background) {
        return background instanceof Button glass ? glass.getDrawable() : null;
    }

    /** @param container The view the like, share and other buttons of the full screen player are in. */
    static void onQuickActions(ViewGroup container) {
        if (!(container.getBackground() instanceof QuickActions)) {
            container.setBackground(new QuickActions(container.getBackground()));
        }
    }

    /** The alpha, faded with the view and the views it is in up to another. */
    private static int shownAlpha(int alpha, View view, View ancestor) {
        float shown = alpha / 255f;
        while (view != null && view != ancestor && shown > 0) {
            shown *= view.getAlpha() * view.getTransitionAlpha();
            view = view.getParent() instanceof View parent ? parent : null;
        }
        return Math.round(shown * 255);
    }

    /** The color the official settings tint the glass with, as strong as they say, or transparent. */
    private static int tint() {
        String tint = Settings.GLASS_PLAYER_CONTROL_BUTTONS_TINT.get();
        final int color;
        if (GlassPlayerControlsPatch.TINT_AMBIENT.equals(tint)) {
            color = VideoColor.current;
        } else {
            if (GlassPlayerControlsPatch.TINT_CUSTOM.equals(tint)) tint = Settings.GLASS_PLAYER_CONTROL_BUTTONS_TINT_CUSTOM_COLOR.get();
            if (!tint.startsWith("#")) return Color.TRANSPARENT;
            try {
                color = Color.parseColor(tint);
            } catch (IllegalArgumentException ex) {
                return Color.TRANSPARENT;
            }
        }
        if (Color.alpha(color) == 0) return Color.TRANSPARENT;
        final int intensity = Math.max(0, Math.min(100, Settings.GLASS_PLAYER_CONTROL_BUTTONS_TINT_INTENSITY.get()));
        return color & 0xFFFFFF | Math.round(intensity * 2.55f) << 24;
    }

    /** The color of the video, for the tint that follows it. Read from the picture that is behind the glass anyway. */
    private static final class VideoColor {
        private static final long INTERVAL_MS = 500, STEP_MS = 12;
        /** How far the color goes toward the new one each frame. */
        private static final float STEP = 0.12f;
        private static final int COLUMNS = 16, ROWS = 9;
        private static int current = Color.TRANSPARENT, target = Color.TRANSPARENT;
        private static long read, stepped;

        /** Called before each frame of the glass. */
        static void follow(Bitmap picture) {
            if (!GlassPlayerControlsPatch.TINT_AMBIENT.equals(Settings.GLASS_PLAYER_CONTROL_BUTTONS_TINT.get())) return;
            final long now = SystemClock.uptimeMillis();
            if (picture != null && now - read >= INTERVAL_MS) {
                read = now;
                target = colorOf(picture);
                if (current == Color.TRANSPARENT) current = target;
            }
            if (current == target || now - stepped < STEP_MS) return;
            stepped = now;
            final int blended = Color.rgb(toward(Color.red(current), Color.red(target)),
                    toward(Color.green(current), Color.green(target)), toward(Color.blue(current), Color.blue(target)));
            current = blended == current ? target : blended;
        }

        private static int toward(int from, int to) {
            return Math.round(from + (to - from) * STEP);
        }

        /** Mostly of the vivid parts of the picture, and as bright as a tint shows. */
        private static int colorOf(Bitmap picture) {
            float[] hsv = new float[3];
            float red = 0, green = 0, blue = 0, total = 0;
            for (int y = 0; y < ROWS; y++) {
                for (int x = 0; x < COLUMNS; x++) {
                    final int pixel = picture.getPixel((2 * x + 1) * picture.getWidth() / (2 * COLUMNS),
                            (2 * y + 1) * picture.getHeight() / (2 * ROWS));
                    Color.colorToHSV(pixel, hsv);
                    final float weight = 0.05f + hsv[1] * hsv[2];
                    red += Color.red(pixel) * weight;
                    green += Color.green(pixel) * weight;
                    blue += Color.blue(pixel) * weight;
                    total += weight;
                }
            }
            Color.colorToHSV(Color.rgb(Math.round(red / total), Math.round(green / total), Math.round(blue / total)), hsv);
            // A gray video is a white tint, a colored one its hue.
            if (hsv[1] > 0.1f) hsv[1] = Math.max(hsv[1], 0.5f);
            hsv[2] = Math.max(hsv[2], 0.8f);
            return Color.HSVToColor(hsv);
        }
    }

    /** A background that is drawn again when what is behind its glass changes, but the app does not draw its view again. */
    private abstract static class Glass extends DrawableWrapper {
        private final ViewTreeObserver.OnPreDrawListener watcher = this::onPreDraw;
        private ViewTreeObserver watched;
        private WeakReference<View> videoRef = new WeakReference<>(null);
        /** Where the video is, relative to the view. */
        final RectF video = new RectF();
        final Path path = new Path();
        final float[] radii = new float[8];
        /** The tint it was last drawn with, and if it was drawn with the picture of the video, or was not over the video. */
        private int drawnTint;
        private boolean drawnWithPicture, drawnBesideVideo;
        private static boolean reported;

        Glass(Drawable background) {
            super(background);
        }

        /** If the glass would be drawn other than it was last drawn. Called before each frame. */
        abstract boolean hasChanged(View host);

        @Override
        public void setHotspot(float x, float y) {
            super.setHotspot(x, y);
            LiquidGlassPlayer.onTouch(getCallback(), x, y);
        }

        final void watch(View host) {
            if (watched != null && watched.isAlive()) return;
            watched = host.getViewTreeObserver();
            watched.addOnPreDrawListener(watcher);
        }

        private boolean onPreDraw() {
            try {
                if (!(getCallback() instanceof View host) || !host.isAttachedToWindow() || host.getBackground() != this) {
                    if (watched != null && watched.isAlive()) watched.removeOnPreDrawListener(watcher);
                    watched = null;
                    return true;
                }
                View surface = videoRef.get();
                final boolean shown = drawnWithPicture && surface != null && shownAlpha(255, host, null) > 0;
                // The video changes while the buttons are shown, but they are not drawn again.
                if (shown) VideoColor.follow(LiquidGlassVideo.picture(this, surface));
                // It can also move below them, such as when it is zoomed.
                final boolean moved = surface != null && (shown || drawnBesideVideo && !drawnWithPicture)
                        && LiquidGlassPlayer.updateVideoRect(host, surface, video);
                final int tint = tint();
                final boolean tinted = tint != drawnTint;
                // Once, even if the glass is then not drawn.
                drawnTint = tint;
                if (hasChanged(host) || tinted || moved) invalidateSelf();
            } catch (RuntimeException ex) {
                if (!reported) Log.w("LiquidGlassNavigation", "v12.50 player button glass not updated", ex);
                reported = true;
            }
            return true;
        }

        /** The view the video behind the glass is drawn on, or null. */
        final View findVideo(View host) {
            View surface = videoRef.get();
            if (surface == null || !surface.isAttachedToWindow() || !surface.isShown() || surface.getAlpha() == 0) {
                surface = VideoSurfaces.findVideoSurface(host, MAX_VIDEO_ANCESTORS);
                videoRef = new WeakReference<>(surface);
            }
            return surface;
        }

        /** If no part of the shape is over the video. */
        final boolean isBesideVideo(View host, View surface, RectF shape) {
            LiquidGlassPlayer.updateVideoRect(host, surface, video);
            drawnBesideVideo = !RectF.intersects(video, shape);
            if (drawnBesideVideo) drawnWithPicture = false;
            return drawnBesideVideo;
        }

        /** Draws the video through the lens in the shape that was last given to {@link LiquidGlassPlayer#setShape}. */
        final boolean drawLens(Canvas canvas, View host, View surface, RectF shape, int alpha, float density) {
            drawnWithPicture = !LiquidGlassPlayer.isPaused(surface);
            if (!drawnWithPicture) return false;
            // V12.45: also before the first picture, as the video is not copied until the button is seen.
            watch(host);
            Bitmap picture = LiquidGlassVideo.picture(this, surface);
            if (picture == null) return false;
            LiquidGlassPlayer.updateVideoRect(host, surface, video);
            LiquidGlassPlayer.draw(canvas, picture, video, shape, path, alpha, density);
            return true;
        }

        final int drawnTint() {
            return drawnTint = tint();
        }
    }

    /** The background of a button, or of the times of the video. */
    private static final class Button extends Glass {
        private final RectF shape = new RectF();
        private State state;
        /** How opaque it was last drawn, and was last asked to be drawn for, so a view that is not drawn is not asked again. */
        private int drawnAlpha = -1, askedAlpha = -1;

        Button(Drawable background) {
            super(background);
        }

        @Override
        public void draw(Canvas canvas) {
            if (!(getCallback() instanceof View host) || !canvas.isHardwareAccelerated() || !setShape(host)) {
                super.draw(canvas);
                return;
            }
            final float density = host.getResources().getDisplayMetrics().density;
            View surface = findVideo(host);
            if (surface != null) {
                drawnAlpha = askedAlpha = shownAlpha(getAlpha(), host, null);
                if (isBesideVideo(host, surface, shape)) watch(host);
                else drawLens(canvas, host, surface, shape, getAlpha(), density);
            }
            if (!LiquidGlassPlayer.drawBackground(canvas, getDrawable())) super.draw(canvas);
            LiquidGlassPlayer.drawFinish(canvas, getAlpha(), density, drawnTint());
        }

        @Override
        boolean hasChanged(View host) {
            final int alpha = shownAlpha(getAlpha(), host, null);
            if (alpha == drawnAlpha || alpha == askedAlpha) return false;
            askedAlpha = alpha;
            return true;
        }

        /** @return If the app draws its background in a shape that can be glass: a circle or a rectangle with round corners. */
        private boolean setShape(View host) {
            GradientDrawable gradient = findShape(getDrawable());
            if (gradient == null || gradient.getBounds().isEmpty()) return false;
            Rect bounds = gradient.getBounds();
            shape.set(bounds);
            // As the app draws it, the corners are at most half as large as the shape.
            final float most = Math.min(shape.width(), shape.height()) / 2;
            if (gradient.getShape() == GradientDrawable.OVAL) {
                if (Math.abs(bounds.width() - bounds.height()) > MAX_CIRCLE_SIDES_DIFFERENCE_PX) return false;
                Arrays.fill(radii, most);
            } else if (gradient.getShape() == GradientDrawable.RECTANGLE) {
                float[] corners = gradient.getCornerRadii();
                for (int i = 0; i < radii.length; i++) {
                    radii[i] = Math.min(corners == null ? gradient.getCornerRadius() : corners[i], most);
                }
            } else {
                return false;
            }
            path.reset();
            path.addRoundRect(shape, radii, Path.Direction.CW);
            LiquidGlassPlayer.setShape(host, shape, radii[0], gradient);
            return true;
        }

        /** The shape the app draws, such as the circle inside its ripple. */
        private static GradientDrawable findShape(Drawable drawable) {
            if (drawable instanceof GradientDrawable gradient) return gradient;
            // The bottom buttons have the circle in an inset.
            if (drawable instanceof DrawableWrapper wrapper) return findShape(wrapper.getDrawable());
            if (!(drawable instanceof LayerDrawable layers)) return null;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                // The mask of a ripple is not drawn.
                GradientDrawable gradient = layers.getId(i) == android.R.id.mask ? null : findShape(layers.getDrawable(i));
                if (gradient != null) return gradient;
            }
            return null;
        }

        /** The buttons of the official patches copy the background of the full screen button. */
        @Override
        public ConstantState getConstantState() {
            Drawable background = getDrawable();
            ConstantState inside = background == null ? null : background.getConstantState();
            if (inside == null) return null;
            if (state == null || state.background != inside) state = new State(inside);
            return state;
        }
    }

    private static final class State extends Drawable.ConstantState {
        private final Drawable.ConstantState background;

        State(Drawable.ConstantState background) {
            this.background = background;
        }

        @Override
        public Drawable newDrawable() {
            return new Button(background.newDrawable());
        }

        @Override
        public Drawable newDrawable(Resources resources) {
            return new Button(background.newDrawable(resources));
        }

        @Override
        public int getChangingConfigurations() {
            return background.getChangingConfigurations();
        }
    }

    /**
     * A pill of the quick actions, on the canvas of the view they are in.
     *
     * @param shown How opaque it is seen.
     * @param alpha How opaque it is drawn: faded with the views in the container, as its canvas is faded with those above.
     */
    private record Pill(RectF shape, int shown, int alpha) {
    }

    /**
     * The background of the view the quick actions are in, which draws the glass below their pills. Litho draws the pills as
     * the backgrounds of the buttons and reuses its views, so they are found as the drawables it mounts that hold a button.
     */
    private static final class QuickActions extends Glass {
        private List<Pill> drawn = Collections.emptyList(), asked = Collections.emptyList();

        QuickActions(Drawable background) {
            super(background);
        }

        @Override
        public void draw(Canvas canvas) {
            super.draw(canvas);
            if (!(getCallback() instanceof ViewGroup container)) return;
            View surface = canvas.isHardwareAccelerated() ? findVideo(container) : null;
            drawn = asked = surface == null ? Collections.emptyList() : findPills(container);
            if (drawn.isEmpty()) return;
            final float density = container.getResources().getDisplayMetrics().density;
            final int tint = drawnTint();
            for (Pill pill : drawn) {
                // Their radius cannot be read. The app draws them fully round.
                Arrays.fill(radii, Math.min(pill.shape.width(), pill.shape.height()) / 2);
                path.reset();
                path.addRoundRect(pill.shape, radii, Path.Direction.CW);
                LiquidGlassPlayer.setShape(container, pill.shape, radii[0], null);
                if (drawLens(canvas, container, surface, pill.shape, pill.alpha, density)) {
                    LiquidGlassPlayer.drawFinish(canvas, pill.alpha, density, tint);
                }
            }
        }

        @Override
        boolean hasChanged(View host) {
            if (!host.isShown() || !(host instanceof ViewGroup container)) return false;
            List<Pill> pills = findPills(container);
            if (pills.equals(drawn) || pills.equals(asked)) return false;
            asked = pills;
            return true;
        }

        private static List<Pill> findPills(ViewGroup container) {
            List<Pill> pills = new ArrayList<>();
            for (int i = 0; i < container.getChildCount(); i++) {
                if (!(container.getChildAt(i) instanceof ViewGroup host) || host.getVisibility() != View.VISIBLE
                        || !(host instanceof LithoHostsPatch.LithoHostInterface)) continue;
                for (Drawable drawable : LithoMountedDrawables.find(host)) {
                    Rect bounds = drawable.getBounds();
                    if (!drawable.isVisible() || bounds.isEmpty() || !holdsButton(host, bounds)) continue;
                    RectF shape = new RectF(bounds);
                    shape.offset(host.getLeft() + host.getTranslationX() - container.getScrollX(),
                            host.getTop() + host.getTranslationY() - container.getScrollY());
                    pills.add(new Pill(shape, shownAlpha(drawable.getAlpha(), host, null),
                            shownAlpha(drawable.getAlpha(), host, container)));
                }
            }
            return pills;
        }

        private static boolean holdsButton(ViewGroup host, Rect bounds) {
            for (int i = 0; i < host.getChildCount(); i++) {
                View child = host.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE
                        && bounds.contains(child.getLeft(), child.getTop(), child.getRight(), child.getBottom())) return true;
            }
            return false;
        }
    }
}
