package app.template.extension;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;

import java.util.Arrays;

/**
 * A small frosted-glass background that records and blurs the views behind its target.
 *
 * The source subtree excludes the overlay/miniplayer itself to prevent recursive drawing.
 * Android versions below 12 fall back to a translucent tinted capsule.
 */
@SuppressWarnings({"unused", "WeakerAccess"})
public final class GlassBackdropDrawable extends Drawable {
    private static final int API_S = 31;
    private static int recordingDepth;

    private final View target;
    private final ViewGroup sourceRoot;
    private final View excludedView;
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF boundsRect = new RectF();
    private final Path clipPath = new Path();
    private final RenderNode backdropNode;
    private final int[] targetLocation = new int[2];
    private final int[] sourceLocation = new int[2];

    private int tintColor;
    private int opacityPercent;
    private int blurRadiusDp;
    private int borderAlpha = 108;
    private int sheenAlpha = 54;
    private float cornerRadiusPx;
    private boolean failedRecording;

    public GlassBackdropDrawable(
        View target,
        ViewGroup sourceRoot,
        View excludedView,
        int tintColor,
        int blurRadiusDp,
        int opacityPercent,
        float cornerRadiusPx
    ) {
        this.target = target;
        this.sourceRoot = sourceRoot;
        this.excludedView = excludedView;
        this.tintColor = tintColor;
        this.blurRadiusDp = Math.max(0, Math.min(40, blurRadiusDp));
        this.opacityPercent = Math.max(0, Math.min(90, opacityPercent));
        this.cornerRadiusPx = Math.max(0.0f, cornerRadiusPx);
        backdropNode = Build.VERSION.SDK_INT >= API_S
            ? new RenderNode("HappyManGlassBackdrop")
            : null;
        updateRenderEffect();
    }

    public void setBlurRadiusDp(int value) {
        int next = Math.max(0, Math.min(40, value));
        if (blurRadiusDp == next) return;
        blurRadiusDp = next;
        updateRenderEffect();
        invalidateSelf();
        target.invalidate();
    }

    public void setOpacityPercent(int value) {
        opacityPercent = Math.max(0, Math.min(90, value));
        invalidateSelf();
        target.invalidate();
    }

    public void setTintColor(int color) {
        if (tintColor == color) return;
        tintColor = color;
        invalidateSelf();
        target.invalidate();
    }

    public void setCornerRadiusPx(float value) {
        cornerRadiusPx = Math.max(0.0f, value);
        invalidateSelf();
        target.invalidate();
    }

    public void setBorderAlpha(int value) {
        borderAlpha = Math.max(0, Math.min(255, value));
        invalidateSelf();
        target.invalidate();
    }

    public void setSheenAlpha(int value) {
        sheenAlpha = Math.max(0, Math.min(160, value));
        invalidateSelf();
        target.invalidate();
    }

    private void updateRenderEffect() {
        if (backdropNode != null) {
            float radius = dp(blurRadiusDp);
            backdropNode.setRenderEffect(radius <= 0.0f
                ? null
                : RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP));
        }
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) return;

        boundsRect.set(bounds);
        float radius = Math.min(cornerRadiusPx, Math.min(boundsRect.width(), boundsRect.height()) / 2.0f);
        clipPath.reset();
        clipPath.addRoundRect(boundsRect, radius, radius, Path.Direction.CW);

        int save = canvas.save();
        canvas.clipPath(clipPath);

        boolean drewBackdrop = false;
        if (backdropNode != null && blurRadiusDp > 0 && canvas.isHardwareAccelerated()
            && recordingDepth == 0 && !failedRecording) {
            drewBackdrop = recordAndDrawBackdrop(canvas, bounds);
        }

        if (!drewBackdrop) {
            fillPaint.setColor(Color.argb(opacityAlpha(), Color.red(tintColor),
                Color.green(tintColor), Color.blue(tintColor)));
            fillPaint.setShader(null);
            canvas.drawRoundRect(boundsRect, radius, radius, fillPaint);
        } else {
            // A tint is layered over the live blurred backdrop, so its colour follows the artwork.
            fillPaint.setColor(Color.argb(opacityAlpha(), Color.red(tintColor),
                Color.green(tintColor), Color.blue(tintColor)));
            fillPaint.setShader(null);
            canvas.drawRoundRect(boundsRect, radius, radius, fillPaint);
        }

        sheenPaint.setShader(new android.graphics.LinearGradient(
            boundsRect.left, boundsRect.top, boundsRect.right, boundsRect.bottom,
            new int[] {
                Color.argb(sheenAlpha, 255, 255, 255),
                Color.argb(Math.round(sheenAlpha * 0.15f), 255, 255, 255),
                Color.argb(Math.round(sheenAlpha * 0.44f), 0, 0, 0)
            },
            new float[] {0.0f, 0.52f, 1.0f},
            Shader.TileMode.CLAMP
        ));
        canvas.drawRoundRect(boundsRect, radius, radius, sheenPaint);
        sheenPaint.setShader(null);

        canvas.restoreToCount(save);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(dp(1));
        borderPaint.setColor(Color.argb(borderAlpha, 255, 255, 255));
        canvas.drawRoundRect(boundsRect, radius, radius, borderPaint);
    }

    private boolean recordAndDrawBackdrop(Canvas canvas, Rect bounds) {
        if (sourceRoot == null || target.getWidth() <= 0 || target.getHeight() <= 0) {
            return false;
        }

        int width = bounds.width();
        int height = bounds.height();
        if (width <= 0 || height <= 0) return false;

        try {
            sourceRoot.getLocationOnScreen(sourceLocation);
            target.getLocationOnScreen(targetLocation);

            backdropNode.setPosition(0, 0, width, height);
            RecordingCanvas recording = backdropNode.beginRecording(width, height);
            recordingDepth++;
            try {
                int rootSave = recording.save();
                recording.translate(
                    sourceLocation[0] - targetLocation[0] - sourceRoot.getScrollX(),
                    sourceLocation[1] - targetLocation[1] - sourceRoot.getScrollY()
                );

                Drawable rootBackground = sourceRoot.getBackground();
                if (rootBackground != null) {
                    Rect previous = new Rect(rootBackground.getBounds());
                    rootBackground.setBounds(0, 0, sourceRoot.getWidth(), sourceRoot.getHeight());
                    rootBackground.draw(recording);
                    rootBackground.setBounds(previous);
                }

                if (sourceRoot.getClipToPadding()) {
                    recording.clipRect(
                        sourceRoot.getPaddingLeft(),
                        sourceRoot.getPaddingTop(),
                        sourceRoot.getWidth() - sourceRoot.getPaddingRight(),
                        sourceRoot.getHeight() - sourceRoot.getPaddingBottom()
                    );
                }

                for (int i = 0; i < sourceRoot.getChildCount(); i++) {
                    View child = sourceRoot.getChildAt(i);
                    if (child == excludedView || child.getVisibility() != View.VISIBLE
                        || child.getAlpha() <= 0.0f || isSurfaceOrContainsSurface(child)) {
                        continue;
                    }

                    int childSave = recording.save();
                    recording.translate(child.getLeft(), child.getTop());
                    recording.concat(child.getMatrix());
                    if (sourceRoot.getClipChildren()) {
                        recording.clipRect(0, 0, child.getWidth(), child.getHeight());
                    }
                    recording.translate(-child.getScrollX(), -child.getScrollY());
                    child.draw(recording);
                    recording.restoreToCount(childSave);
                }
                recording.restoreToCount(rootSave);
            } finally {
                recordingDepth--;
                backdropNode.endRecording();
            }

            canvas.drawRenderNode(backdropNode);
            return true;
        } catch (RuntimeException error) {
            failedRecording = true;
            android.util.Log.w("HappyManGlass", "Backdrop recording failed; using tint fallback", error);
            return false;
        }
    }

    private static boolean isSurfaceOrContainsSurface(View view) {
        if (view instanceof SurfaceView || view instanceof TextureView) {
            return true;
        }
        if (!(view instanceof ViewGroup)) {
            return false;
        }
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (isSurfaceOrContainsSurface(group.getChildAt(i))) {
                return true;
            }
        }
        return false;
    }

    private int opacityAlpha() {
        return Math.round(255.0f * opacityPercent / 100.0f);
    }

    private float dp(float value) {
        return value * target.getResources().getDisplayMetrics().density;
    }

    private int dp(int value) {
        return Math.round(dp((float) value));
    }

    @Override
    public void setAlpha(int alpha) {
        opacityPercent = Math.max(0, Math.min(90, Math.round(alpha / 255.0f * 90.0f)));
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        borderPaint.setColorFilter(colorFilter);
        sheenPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return android.graphics.PixelFormat.TRANSLUCENT;
    }
}
