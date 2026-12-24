// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.christmas;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.TextView;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import io.github.joancomasfdz.extension.baconreader.errors.ErrorDialog;
import io.github.joancomasfdz.extension.baconreader.settings.Settings;

/**
 * A Santa hat on the title of every screen's toolbar, snow over the toolbar, and Santa's sleigh
 * crossing the bottom of the screen every two minutes.
 */
@SuppressWarnings("unused")
public final class ChristmasThemePatch {
    private static final int OFF = 0;
    private static final int ALL_YEAR = 2;

    private static final long FIRST_SLEIGH_MS = 10_000;
    private static final long SLEIGH_EVERY_MS = 120_000;
    private static final long SLEIGH_CROSSING_MS = 9_000;
    private static final long SNOW_FRAME_MS = 33;

    /** When the next sleigh leaves, on SystemClock.elapsedRealtime: the screens share one sleigh. */
    private static long nextSleighAt;

    private static final Map<Activity, Decoration> decorations = new HashMap<>();

    private ChristmasThemePatch() {
    }

    /**
     * Injected at the start of BaconReader.onCreate, the application's: decorates each screen that
     * has a toolbar while it is in front.
     */
    public static void init(Application application) {
        if (application == null) return;
        try {
            nextSleighAt = SystemClock.elapsedRealtime() + FIRST_SLEIGH_MS;
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityResumed(Activity activity) {
                    decorate(activity);
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    Decoration decoration = decorations.get(activity);
                    if (decoration != null) decoration.stop();
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    decorations.remove(activity);
                }

                @Override
                public void onActivityCreated(Activity activity, Bundle state) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle state) {
                }
            });
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not start Christmas theme", ex);
        }
    }

    private static void decorate(Activity activity) {
        try {
            Decoration decoration = decorations.get(activity);
            if (decoration == null) {
                decoration = createDecoration(activity);
                if (decoration == null) return;
                decorations.put(activity, decoration);
            }
            decoration.update(isChristmas(), animationsEnabled(activity));
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not show the Christmas theme", ex);
        }
    }

    private static Decoration createDecoration(Activity activity) {
        View toolbar = activity.findViewById(ResourceUtils.getIdentifier(ResourceType.ID, "toolbar"));
        View content = activity.findViewById(android.R.id.content);
        if (!(toolbar instanceof ViewGroup) || !(content instanceof ViewGroup)) return null;
        TextView title = toolbar.findViewById(ResourceUtils.getIdentifier(ResourceType.ID, "toolbarTitle"));
        Drawable hat = activity.getDrawable(
                ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "baconreader_patches_santa_hat"));
        Drawable sleigh = activity.getDrawable(
                ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "baconreader_patches_sleigh"));
        if (hat == null || sleigh == null) return null;
        // Settings can show in a window over a screen that stays resumed behind it.
        toolbar.getViewTreeObserver().addOnWindowFocusChangeListener(focused -> {
            if (focused) decorate(activity);
        });
        return new Decoration((ViewGroup) toolbar, title, (ViewGroup) content, hat, sleigh);
    }

    private static boolean isChristmas() {
        int choice = Settings.CHRISTMAS_THEME.get();
        if (choice == OFF) return false;
        if (choice == ALL_YEAR) return true;
        Calendar today = Calendar.getInstance();
        int month = today.get(Calendar.MONTH);
        return month == Calendar.DECEMBER
                || (month == Calendar.JANUARY && today.get(Calendar.DAY_OF_MONTH) <= 6);
    }

    /** False when "Remove animations" is on, or the battery saver on Android 8 and later. */
    private static boolean animationsEnabled(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) return ValueAnimator.areAnimatorsEnabled();
        return android.provider.Settings.Global.getFloat(context.getContentResolver(),
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f;
    }

    /**
     * What one screen shows. All of it is drawn in the views' overlays: it takes no taps, moves
     * nothing, and screen readers don't see it.
     */
    private static final class Decoration {
        private final ViewGroup toolbar;
        private final ViewGroup content;
        private final Drawable sleigh;
        private final float density;
        private final ToolbarDrawable snow;
        private ValueAnimator crossing;
        private boolean shown;
        private boolean moving;

        private final Runnable snowTick = new Runnable() {
            @Override
            public void run() {
                snow.invalidateSelf();
                toolbar.postDelayed(this, SNOW_FRAME_MS);
            }
        };

        private final Runnable sleighTick = new Runnable() {
            @Override
            public void run() {
                cross();
                nextSleighAt = SystemClock.elapsedRealtime() + SLEIGH_EVERY_MS;
                content.postDelayed(this, SLEIGH_EVERY_MS);
            }
        };

        Decoration(ViewGroup toolbar, TextView title, ViewGroup content, Drawable hat, Drawable sleigh) {
            this.toolbar = toolbar;
            this.content = content;
            this.sleigh = sleigh;
            density = toolbar.getResources().getDisplayMetrics().density;
            snow = new ToolbarDrawable(toolbar, title, hat, density);
        }

        void update(boolean show, boolean animated) {
            if (show != shown) {
                shown = show;
                if (show) {
                    toolbar.getOverlay().add(snow);
                    // The title moves without the toolbar drawing again, as when a search replaces it.
                    toolbar.addOnLayoutChangeListener(snow);
                    snow.place();
                } else {
                    toolbar.getOverlay().remove(snow);
                    toolbar.removeOnLayoutChangeListener(snow);
                }
            }
            snow.snowing = animated;
            snow.invalidateSelf();
            if (show && animated) move();
            else stop();
        }

        private void move() {
            if (moving) return;
            moving = true;
            toolbar.post(snowTick);
            content.postDelayed(sleighTick, Math.max(0, nextSleighAt - SystemClock.elapsedRealtime()));
        }

        void stop() {
            moving = false;
            toolbar.removeCallbacks(snowTick);
            content.removeCallbacks(sleighTick);
            if (crossing != null) crossing.cancel();
            crossing = null;
            content.getOverlay().remove(sleigh);
        }

        private void cross() {
            int width = sleigh.getIntrinsicWidth();
            int height = sleigh.getIntrinsicHeight();
            if (crossing != null) crossing.cancel();
            content.getOverlay().remove(sleigh);
            sleigh.setBounds(-width, 0, 0, height);
            content.getOverlay().add(sleigh);
            crossing = ValueAnimator.ofFloat(0f, 1f);
            crossing.setDuration(SLEIGH_CROSSING_MS);
            crossing.setInterpolator(new LinearInterpolator());
            crossing.addUpdateListener(animator -> {
                float done = animator.getAnimatedFraction();
                if (done >= 1f) {
                    content.getOverlay().remove(sleigh);
                    return;
                }
                int left = Math.round(done * (content.getWidth() + width)) - width;
                double hop = Math.sin(done * 12 * Math.PI) * 3 * density;
                int top = (int) Math.round(content.getHeight() - height - 10 * density + hop);
                sleigh.setBounds(left, top, left + width, top + height);
            });
            crossing.start();
        }
    }

    /** The snow over a toolbar, and the hat on the first letter of its title. */
    private static final class ToolbarDrawable extends Drawable implements View.OnLayoutChangeListener {
        private final ViewGroup toolbar;
        private final TextView title;
        private final Drawable hat;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Rect titleBounds = new Rect();
        private boolean snowing;

        ToolbarDrawable(ViewGroup toolbar, TextView title, Drawable hat, float density) {
            this.toolbar = toolbar;
            this.title = title;
            this.hat = hat;
            this.density = density;
            paint.setColor(Color.WHITE);
        }

        void place() {
            setBounds(0, 0, toolbar.getWidth(), toolbar.getHeight());
            invalidateSelf();
        }

        @Override
        public void onLayoutChange(View view, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            place();
        }

        @Override
        public void draw(Canvas canvas) {
            if (snowing) drawSnow(canvas);
            drawHat(canvas);
        }

        // Each flake's place follows from its number and the time, so there is nothing to keep.
        private void drawSnow(Canvas canvas) {
            int width = getBounds().width();
            int height = getBounds().height();
            float seconds = SystemClock.uptimeMillis() % 3_600_000 / 1000f;
            int flakes = (int) (width / (12 * density));
            for (int flake = 0; flake < flakes; flake++) {
                float size = fraction(flake * 0.379f);
                float radius = (0.8f + 1.3f * size) * density;
                float fall = fraction(flake * 0.618f + seconds * (0.10f + 0.12f * size));
                float sway = (float) Math.sin(seconds * 0.9f + flake) * 5 * density;
                paint.setAlpha((int) (120 + 110 * size));
                canvas.drawCircle(fraction(flake * 0.7549f) * width + sway,
                        fall * (height + 2 * radius) - radius, radius, paint);
            }
        }

        private void drawHat(Canvas canvas) {
            if (title == null || !title.isShown() || title.length() == 0) return;
            titleBounds.set(0, 0, title.getWidth(), title.getHeight());
            toolbar.offsetDescendantRectToMyCoords(title, titleBounds);
            int letterLeft = titleBounds.left + title.getTotalPaddingLeft();
            // A capital letter is about 0.7 of the text's size high.
            float letterTop = titleBounds.top + title.getBaseline() - 0.7f * title.getTextSize();
            int width = hat.getIntrinsicWidth();
            int height = hat.getIntrinsicHeight();
            int left = Math.round(letterLeft - 12 * density);
            int top = Math.round(Math.max(0, letterTop + 1.5f * density - height));
            hat.setBounds(left, top, left + width, top + height);
            int saved = canvas.save();
            canvas.rotate(-18, left + width / 2f, top + height / 2f);
            hat.draw(canvas);
            canvas.restoreToCount(saved);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static float fraction(float value) {
        return value - (int) value;
    }
}
