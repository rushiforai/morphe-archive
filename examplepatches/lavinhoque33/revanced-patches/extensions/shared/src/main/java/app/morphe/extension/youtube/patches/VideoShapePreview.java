/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-30
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.settings.preference.SeekBarPreference.clampToRange;
import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_ALIGNMENT;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_SCALE_HEIGHT;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_SCALE_WIDTH;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowManager;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.CustomScaleTarget;
import app.morphe.extension.youtube.patches.VideoScaleGeometry.Region;

/** Shows the same source in both screen orientations. The circle reveals stretching without cropping. */
public final class VideoShapePreview extends View implements SharedPreferences.OnSharedPreferenceChangeListener {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Region landscape = new Region();
    private final Region portrait = new Region();
    private final Region widePicture = new Region();
    private final Region tallPicture = new Region();
    private final float source = FullscreenVideoScalePatch.previewVideoAspect();
    private final boolean live;

    private CustomScaleTarget target;
    private int widthPercent;
    private int heightPercent;

    public VideoShapePreview(Context context, boolean live) {
        super(context);
        this.live = live;
        loadSettings();
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (live) {
            Setting.preferences.preferences.registerOnSharedPreferenceChangeListener(this);
            loadSettings();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (live) {
            Setting.preferences.preferences.unregisterOnSharedPreferenceChangeListener(this);
        }
        super.onDetachedFromWindow();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences preferences, String key) {
        if (FULLSCREEN_VIDEO_SCALE_WIDTH.key.equals(key) || FULLSCREEN_VIDEO_SCALE_HEIGHT.key.equals(key)
                || FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.key.equals(key) || FULLSCREEN_VIDEO_ALIGNMENT.key.equals(key)) {
            loadSettings();
        }
    }

    private void loadSettings() {
        widthPercent = clampToRange(FULLSCREEN_VIDEO_SCALE_WIDTH);
        heightPercent = clampToRange(FULLSCREEN_VIDEO_SCALE_HEIGHT);
        select(FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get());
    }

    public void select(CustomScaleTarget selection) {
        target = selection;
        updatePictures();
    }

    public void edit(boolean width, int percent) {
        if (width) {
            widthPercent = percent;
        } else {
            heightPercent = percent;
        }
        select(CustomScaleTarget.PERCENT);
    }

    /** Fullscreen hides system bars, but Custom keeps the picture clear of a display cutout. */
    @SuppressWarnings("deprecation")
    private float usableAspect() {
        WindowManager manager = getContext().getSystemService(WindowManager.class);
        int width;
        int height;
        DisplayCutout cutout = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            var metrics = manager.getCurrentWindowMetrics();
            width = metrics.getBounds().width();
            height = metrics.getBounds().height();
            cutout = metrics.getWindowInsets().getDisplayCutout();
        } else {
            DisplayMetrics metrics = new DisplayMetrics();
            manager.getDefaultDisplay().getRealMetrics(metrics);
            width = metrics.widthPixels;
            height = metrics.heightPixels;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && getRootWindowInsets() != null) {
                cutout = getRootWindowInsets().getDisplayCutout();
            }
        }

        if (cutout != null) {
            width -= cutout.getSafeInsetLeft() + cutout.getSafeInsetRight();
            height -= cutout.getSafeInsetTop() + cutout.getSafeInsetBottom();
        }
        return (float) Math.max(width, height) / Math.min(width, height);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        float aspect = usableAspect();
        float gap = Dim.dp(12);
        float shortSide = Math.min(height / aspect, (width - gap) / (aspect + 1));
        float longSide = shortSide * aspect;
        float left = (width - longSide - shortSide - gap) / 2;
        float top = (height - shortSide) / 2;
        landscape.set(left, top, left + longSide, top + shortSide);
        left += longSide + gap;
        top = (height - longSide) / 2;
        portrait.set(left, top, left + shortSide, top + longSide);
        updatePictures();
    }

    private void updatePictures() {
        if (landscape.width() <= 0) return;

        resolve(landscape, widePicture);
        resolve(portrait, tallPicture);
        setContentDescription(str("morphe_fullscreen_video_scale_preview", source,
                widePicture.width() / widePicture.height(), tallPicture.width() / tallPicture.height()));
        invalidate();
    }

    void resolve(Region screen, Region picture) {
        if (target == CustomScaleTarget.PERCENT) {
            VideoScaleGeometry.custom(screen, source, widthPercent, heightPercent, picture);
        } else {
            VideoScaleGeometry.ratio(screen, source, target.landscapeRatio, picture);
        }
        picture.offsetVertically(VideoScaleGeometry.verticalShift(screen, screen.bottom, picture,
                FULLSCREEN_VIDEO_ALIGNMENT.get().direction));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (landscape.width() <= 0) return;
        drawScreen(canvas, landscape, widePicture);
        drawScreen(canvas, portrait, tallPicture);
    }

    private void drawScreen(Canvas canvas, Region screen, Region picture) {
        paint.setColor(0xff17191e);
        canvas.drawRect(screen.left, screen.top, screen.right, screen.bottom, paint);
        paint.setColor(0xff3476ac);
        canvas.drawRect(picture.left, picture.top, picture.right, picture.bottom, paint);

        canvas.save();
        canvas.translate(picture.left + picture.width() / 2, picture.top + picture.height() / 2);
        canvas.scale(picture.width() / source, picture.height());
        paint.setColor(0xffffdf97);
        canvas.drawCircle(0, 0, Math.min(source, 1f) * 0.32f, paint);
        canvas.restore();

        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(0xff9399a1);
        canvas.drawRect(screen.left, screen.top, screen.right, screen.bottom, paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
