package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.View;

import java.util.Locale;

/**
 * Interactive 3D perspective acoustic room visualizer placed under Room Size.
 * Scales cleanly with Room Size (2.5m .. 32.0m), reflects Reverb intensity with
 * animated acoustic ripples, and shows Stereo Width / Mono / Balance source nodes.
 * Strictly clipped inside its rounded frame so it never overflows.
 */
final class RoomVisualizer3DView extends View {

    private static final int ACCENT = 0xFFFF6214;
    private final float density;
    private final boolean dark;
    private final boolean vi;

    private float roomSize = 0.5f;
    private float reverbWet = 0f;
    private float stereoWidth = 1.0f;
    private float balance = 0f;
    private boolean mono;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint floorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wallEdgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint backWallPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sourcePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sourceGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF boxRect = new RectF();
    private final RectF badgeRect = new RectF();
    private final Path clipPath = new Path();
    private final Path floorPath = new Path();
    private final Path backPath = new Path();
    private final Path waveOvalPath = new Path();

    // 8 vertices of 3D room box projected to 2D
    private final float[] vx = new float[8];
    private final float[] vy = new float[8];

    private boolean animating;
    private long lastPhaseMs;
    private float wavePhase;

    private final Runnable animTick = new Runnable() {
        @Override
        public void run() {
            if (!animating || reverbWet <= 0.005f) {
                animating = false;
                return;
            }
            long now = SystemClock.uptimeMillis();
            float dt = lastPhaseMs == 0L ? 0.016f : Math.min(0.08f, (now - lastPhaseMs) / 1000f);
            lastPhaseMs = now;
            // Larger rooms echo slower, small rooms echo faster
            float speed = 0.85f - 0.40f * roomSize;
            wavePhase = (wavePhase + dt * speed) % 1.0f;
            invalidate();
            postOnAnimation(this);
        }
    };

    RoomVisualizer3DView(Context context, boolean dark, boolean vi) {
        super(context);
        this.dark = dark;
        this.vi = vi;
        this.density = context.getResources().getDisplayMetrics().density;

        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(dark ? 0xFF060608 : 0xFFEEEEF3);

        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(1.0f * density);
        borderPaint.setColor(dark ? 0x1EFFFFFF : 0x1A000000);

        floorPaint.setStyle(Paint.Style.FILL);
        floorPaint.setColor(dark ? 0x14FFFFFF : 0x10000000);

        backWallPaint.setStyle(Paint.Style.FILL);
        backWallPaint.setColor(dark ? 0x0CFFFFFF : 0x0A000000);

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(0.9f * density);
        gridPaint.setColor(dark ? 0x1AFFFFFF : 0x16000000);

        wallEdgePaint.setStyle(Paint.Style.STROKE);
        wallEdgePaint.setStrokeWidth(1.35f * density);
        wallEdgePaint.setStrokeJoin(Paint.Join.ROUND);

        wavePaint.setStyle(Paint.Style.STROKE);
        wavePaint.setStrokeWidth(1.4f * density);

        sourcePaint.setStyle(Paint.Style.FILL);
        sourcePaint.setColor(ACCENT);

        sourceGlowPaint.setStyle(Paint.Style.FILL);

        badgeBgPaint.setStyle(Paint.Style.FILL);
        badgeBgPaint.setColor(dark ? 0xB8141418 : 0xCCFFFFFF);

        badgeTextPaint.setTypeface(Typeface.DEFAULT_BOLD);
        badgeTextPaint.setTextSize(10.5f * density);
        badgeTextPaint.setColor(dark ? 0xE6FFFFFF : 0xDD1A1A1A);
    }

    void updateState(float roomSize, float reverbWet, float stereoWidth, float balance, boolean mono) {
        this.roomSize = Math.max(0f, Math.min(1f, roomSize));
        this.reverbWet = Math.max(0f, Math.min(1f, reverbWet));
        this.stereoWidth = Math.max(0f, Math.min(2f, stereoWidth));
        this.balance = Math.max(-1f, Math.min(1f, balance));
        this.mono = mono;

        if (this.reverbWet > 0.005f && isAttachedToWindow() && !animating) {
            animating = true;
            lastPhaseMs = SystemClock.uptimeMillis();
            postOnAnimation(animTick);
        } else if (this.reverbWet <= 0.005f) {
            animating = false;
            removeCallbacks(animTick);
        }
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (reverbWet > 0.005f && !animating) {
            animating = true;
            lastPhaseMs = SystemClock.uptimeMillis();
            postOnAnimation(animTick);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        animating = false;
        removeCallbacks(animTick);
        super.onDetachedFromWindow();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = MeasureSpec.getSize(widthMeasureSpec);
        int hMode = MeasureSpec.getMode(heightMeasureSpec);
        int hSize = MeasureSpec.getSize(heightMeasureSpec);
        int minH = (int) (112f * density);
        int h = (hMode == MeasureSpec.EXACTLY) ? Math.max(minH, hSize) : minH;
        setMeasuredDimension(w, resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        boxRect.set(0f, 0f, w, h);
        clipPath.reset();
        clipPath.addRoundRect(boxRect, 12f * density, 12f * density, Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 4 || h <= 4) return;

        canvas.save();
        canvas.clipPath(clipPath);

        // Background & subtle frame
        canvas.drawRect(boxRect, bgPaint);

        float pad = 12f * density;
        float availW = Math.max(20f, w - pad * 2f);
        float availH = Math.max(20f, h - pad * 2f);
        float cx = w * 0.5f;
        float cy = h * 0.49f;

        // Room physical scale: 0.40 (2.5m) .. 0.94 (32.0m) strictly bounded inside frame
        float s = 0.40f + 0.54f * roomSize;
        float hw = s * 1.15f;
        float hh = s * 0.58f;
        float hd = s * 0.88f;

        // Camera tilt down ~18 deg, perspective scale fitted safely to availW/availH
        float fov = Math.min(availW * 0.96f, availH * 1.25f);
        projectBox(cx, cy, fov, hw, hh, hd);

        // Back wall polygon (indices 4..7)
        backPath.reset();
        backPath.moveTo(vx[4], vy[4]);
        backPath.lineTo(vx[5], vy[5]);
        backPath.lineTo(vx[6], vy[6]);
        backPath.lineTo(vx[7], vy[7]);
        backPath.close();
        canvas.drawPath(backPath, backWallPaint);

        // Floor polygon (bottom: front=2,3 back=6,7 -> FL=3, FR=2, BR=6, BL=7)
        floorPath.reset();
        floorPath.moveTo(vx[3], vy[3]);
        floorPath.lineTo(vx[2], vy[2]);
        floorPath.lineTo(vx[6], vy[6]);
        floorPath.lineTo(vx[7], vy[7]);
        floorPath.close();
        canvas.drawPath(floorPath, floorPaint);

        // Floor perspective grid (3x3)
        for (int i = 1; i <= 2; i++) {
            float t = i / 3f;
            float fx = lerp(vx[3], vx[2], t), fy = lerp(vy[3], vy[2], t);
            float bx = lerp(vx[7], vx[6], t), by = lerp(vy[7], vy[6], t);
            canvas.drawLine(fx, fy, bx, by, gridPaint);

            float lx = lerp(vx[3], vx[7], t), ly = lerp(vy[3], vy[7], t);
            float rx = lerp(vx[2], vx[6], t), ry = lerp(vy[2], vy[6], t);
            canvas.drawLine(lx, ly, rx, ry, gridPaint);
        }

        // Room wireframe edges tinted softly by reverb activity
        int edgeAlpha = reverbWet > 0.01f ? Math.round(90 + 130 * reverbWet) : (dark ? 85 : 70);
        if (reverbWet > 0.01f) {
            wallEdgePaint.setColor((ACCENT & 0x00FFFFFF) | (edgeAlpha << 24));
        } else {
            wallEdgePaint.setColor(dark ? (edgeAlpha << 24) | 0xFFFFFF : (edgeAlpha << 24) | 0x222228);
        }

        // Back rectangle
        drawEdge(canvas, 4, 5);
        drawEdge(canvas, 5, 6);
        drawEdge(canvas, 6, 7);
        drawEdge(canvas, 7, 4);
        // Front rectangle
        drawEdge(canvas, 0, 1);
        drawEdge(canvas, 1, 2);
        drawEdge(canvas, 2, 3);
        drawEdge(canvas, 3, 0);
        // Side depth connectors
        drawEdge(canvas, 0, 4);
        drawEdge(canvas, 1, 5);
        drawEdge(canvas, 2, 6);
        drawEdge(canvas, 3, 7);

        // Acoustic reverb wave rings expanding on the 3D floor plane
        float srcX = balance * hw * 0.48f;
        float srcY = -hh * 0.40f;
        float srcZ = 0f;
        if (reverbWet > 0.005f) {
            for (int ring = 0; ring < 3; ring++) {
                float p = (wavePhase + ring / 3.0f) % 1.0f;
                float rWorld = p * hw * 0.90f;
                int a = Math.round((1f - p) * (0.65f + 0.35f * reverbWet) * 200f);
                wavePaint.setColor((ACCENT & 0x00FFFFFF) | (a << 24));
                drawProjectedFloorRing(canvas, cx, cy, fov, srcX, -hh, srcZ, rWorld);
            }
        }

        // Virtual stereo source node(s)
        float spread = mono ? 0f : (stereoWidth * 0.34f * hw);
        if (spread < 0.03f) {
            drawSourceDot(canvas, cx, cy, fov, srcX, srcY, srcZ);
        } else {
            drawSourceDot(canvas, cx, cy, fov, srcX - spread, srcY, srcZ);
            drawSourceDot(canvas, cx, cy, fov, srcX + spread, srcY, srcZ);
        }

        // Room physical dimensions in meters badge (bottom-right)
        float meters = (float) (2.5 + 29.5 * Math.pow(roomSize, 1.35));
        String dimTxt = String.format(Locale.ROOT,
                vi ? "%.1f × %.1f m" : "%.1f × %.1f m", meters, meters);
        float tw = badgeTextPaint.measureText(dimTxt) + 12f * density;
        float th = 18f * density;
        float bx2 = w - 8f * density;
        float by2 = h - 7f * density;
        badgeRect.set(bx2 - tw, by2 - th, bx2, by2);
        canvas.drawRoundRect(badgeRect, 6f * density, 6f * density, badgeBgPaint);
        Paint.FontMetrics fm = badgeTextPaint.getFontMetrics();
        canvas.drawText(dimTxt, badgeRect.left + 6f * density,
                badgeRect.centerY() - (fm.ascent + fm.descent) * 0.5f, badgeTextPaint);

        canvas.restore();
        canvas.drawRoundRect(boxRect, 12f * density, 12f * density, borderPaint);
    }

    private void projectBox(float cx, float cy, float fov, float hw, float hh, float hd) {
        // 0:FTL, 1:FTR, 2:FBR, 3:FBL, 4:BTL, 5:BTR, 6:BBR, 7:BBL
        float[] px = {-hw, hw, hw, -hw, -hw, hw, hw, -hw};
        float[] py = {hh, hh, -hh, -hh, hh, hh, -hh, -hh};
        float[] pz = {-hd, -hd, -hd, -hd, hd, hd, hd, hd};
        for (int i = 0; i < 8; i++) {
            vx[i] = projX(cx, fov, px[i], py[i], pz[i]);
            vy[i] = projY(cy, fov, px[i], py[i], pz[i]);
        }
    }

    private static float projX(float cx, float fov, float x, float y, float z) {
        float camZ = 3.25f;
        float sinP = 0.30f;
        float cosP = 0.954f;
        float zRot = y * sinP + z * cosP + camZ;
        return cx + (x / Math.max(0.5f, zRot)) * fov;
    }

    private static float projY(float cy, float fov, float x, float y, float z) {
        float camZ = 3.25f;
        float sinP = 0.30f;
        float cosP = 0.954f;
        float yRot = y * cosP - z * sinP;
        float zRot = y * sinP + z * cosP + camZ;
        return cy - (yRot / Math.max(0.5f, zRot)) * fov;
    }

    private void drawProjectedFloorRing(Canvas c, float cx, float cy, float fov,
                                        float sx, float sy, float sz, float radius) {
        waveOvalPath.reset();
        final int segs = 24;
        for (int i = 0; i <= segs; i++) {
            double ang = (2.0 * Math.PI * i) / segs;
            float wx = sx + radius * (float) Math.cos(ang);
            float wz = sz + radius * (float) Math.sin(ang);
            float x2d = projX(cx, fov, wx, sy, wz);
            float y2d = projY(cy, fov, wx, sy, wz);
            if (i == 0) waveOvalPath.moveTo(x2d, y2d);
            else waveOvalPath.lineTo(x2d, y2d);
        }
        c.drawPath(waveOvalPath, wavePaint);
    }

    private void drawSourceDot(Canvas c, float cx, float cy, float fov, float x, float y, float z) {
        float dx = projX(cx, fov, x, y, z);
        float dy = projY(cy, fov, x, y, z);
        sourceGlowPaint.setColor(0x44FF6214);
        c.drawCircle(dx, dy, 8.5f * density, sourceGlowPaint);
        c.drawCircle(dx, dy, 4.0f * density, sourcePaint);
    }

    private void drawEdge(Canvas c, int a, int b) {
        c.drawLine(vx[a], vy[a], vx[b], vy[b], wallEdgePaint);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
