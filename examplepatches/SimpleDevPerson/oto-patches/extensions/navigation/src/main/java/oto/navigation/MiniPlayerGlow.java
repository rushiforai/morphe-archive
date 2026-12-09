package oto.navigation;

import android.animation.ValueAnimator;
import android.app.WallpaperColors;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.media.MediaMetadata;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MiniPlayerGlow {
    private static final int PLAYER_SHEET = 0x7f0a04b9;
    private static final int MINI_PLAYER = 0x7f0a03f8;
    private static final int BOTTOM_NAV = 0x7f0a00f6;
    private static final long FADE_TIME_MS = 600;
    private static final long MOTION_PERIOD_MS = 11_000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService PALETTES = Executors.newSingleThreadExecutor();
    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Matrix MATRIX = new Matrix();
    private static final int[] LOCATION = new int[2];
    // The following state is used only on the main thread.
    private static WeakReference<View> playerSheet = new WeakReference<>(null);
    private static Bitmap cover;
    private static Bitmap analyzed;
    private static boolean extracting;
    private static Palette previous;
    private static Palette current;
    private static long changedAt;
    private static long nextBackdropFrame;

    private MiniPlayerGlow() {}

    public static void onMetadata(MediaMetadata metadata) {
        Bitmap artwork = metadata == null ? null : metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        MAIN.post(() -> {
            if (cover == artwork) return;
            cover = artwork;
            preferenceChanged();
        });
    }

    static void preferenceChanged() {
        View sheet = playerSheet.get();
        if (sheet == null) return;
        sheet.invalidate();
        View navigation = extendedNavigation(sheet);
        if (navigation != null && LayoutChoice.useFrostedNavigation(sheet.getContext())) navigation.invalidate();
    }

    public static void draw(View sheet, Canvas canvas) {
        if (sheet.getId() != PLAYER_SHEET) return;
        if (playerSheet.get() != sheet) playerSheet = new WeakReference<>(sheet);
        if (!LayoutChoice.useCoverGlow(sheet.getContext()) || sheet.getWindowVisibility() != View.VISIBLE) return;
        View mini = sheet.findViewById(MINI_PLAYER);
        if (mini == null || !mini.isShown() || mini.getAlpha() <= 0f || mini.getWidth() == 0 || mini.getHeight() == 0) return;

        updatePalette();
        if (previous == null && current == null) return;
        long now = SystemClock.uptimeMillis();
        boolean animate = ValueAnimator.areAnimatorsEnabled();
        float progress = animate ? Math.min(1f, (float) (now - changedAt) / FADE_TIME_MS) : 1f;
        float phase = animate ? (float) ((now % MOTION_PERIOD_MS) * (2 * Math.PI / MOTION_PERIOD_MS)) : 0f;
        View navigation = extendedNavigation(sheet);
        int saved = canvas.save();
        canvas.translate(mini.getX(), mini.getY());
        float width = mini.getWidth();
        float height = navigation == null ? mini.getHeight() : extendedHeight(mini, navigation);
        canvas.clipRect(0, 0, width, height);
        float opacity = mini.getAlpha();
        if (previous != null && progress < 1f) drawPalette(canvas, previous, width, height, phase, (1f - progress) * opacity);
        if (current != null) drawPalette(canvas, current, width, height, phase, progress * opacity);
        canvas.restoreToCount(saved);

        boolean finishedFade = progress >= 1f && previous != null;
        if (progress >= 1f) previous = null;
        if (animate && (current != null || previous != null)) sheet.postInvalidateOnAnimation();
        if (navigation != null && LayoutChoice.useFrostedNavigation(sheet.getContext())
                && (finishedFade || now >= nextBackdropFrame)) {
            nextBackdropFrame = now + 33;
            navigation.postInvalidateOnAnimation();
        }
    }

    private static View extendedNavigation(View sheet) {
        if (!LayoutChoice.isNavigationOnly(sheet.getContext())) return null;
        ViewParent parent = sheet.getParent();
        if (parent == null || !(parent.getParent() instanceof ViewGroup)) return null;
        ViewGroup page = (ViewGroup) parent.getParent();
        for (int i = 0; i < page.getChildCount(); i++) {
            View child = page.getChildAt(i);
            if (child.getId() == BOTTOM_NAV && child.isShown() && child.getAlpha() > 0f) return child;
        }
        return null;
    }

    private static float extendedHeight(View mini, View navigation) {
        navigation.getLocationInWindow(LOCATION);
        int bottom = LOCATION[1] + navigation.getHeight() - navigation.getPaddingBottom();
        View root = navigation.getRootView();
        root.getLocationInWindow(LOCATION);
        bottom = Math.min(bottom, LOCATION[1] + root.getHeight());
        mini.getLocationInWindow(LOCATION);
        return Math.max(mini.getHeight(), bottom - LOCATION[1]);
    }

    private static void updatePalette() {
        if (cover == analyzed) return;
        if (cover == null) {
            analyzed = null;
            transitionTo(null);
            return;
        }
        if (extracting) return;
        Bitmap source = cover;
        extracting = true;
        PALETTES.execute(() -> {
            Palette next = extract(source);
            MAIN.post(() -> {
                extracting = false;
                if (source == cover) {
                    analyzed = source;
                    transitionTo(next);
                }
                preferenceChanged();
            });
        });
    }

    private static Palette extract(Bitmap source) {
        try {
            int width = source.getWidth();
            int height = source.getHeight();
            float scale = Math.min(1f, 64f / Math.max(width, height));
            Bitmap sample = Bitmap.createScaledBitmap(source, Math.max(1, Math.round(width * scale)),
                    Math.max(1, Math.round(height * scale)), true);
            if (sample.getConfig() == Bitmap.Config.HARDWARE) sample = sample.copy(Bitmap.Config.ARGB_8888, false);
            if (sample == null) return null;
            WallpaperColors colors = WallpaperColors.fromBitmap(sample);
            if (colors == null) return null;
            int primary = colors.getPrimaryColor().toArgb();
            Color secondary = colors.getSecondaryColor();
            if (secondary == null) secondary = colors.getTertiaryColor();
            if (secondary == null) {
                float[] hsv = new float[3];
                Color.colorToHSV(primary, hsv);
                hsv[2] = Math.min(1f, 0.28f + hsv[2]);
                return new Palette(primary, Color.HSVToColor(hsv));
            }
            return new Palette(primary, secondary.toArgb());
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static void transitionTo(Palette next) {
        previous = current;
        current = next;
        changedAt = SystemClock.uptimeMillis();
    }

    private static void drawPalette(Canvas canvas, Palette palette, float width, float height, float phase, float opacity) {
        float firstX = (0.25f + 0.17f * (float) Math.sin(phase)) * width;
        float firstY = (0.35f + 0.14f * (float) Math.cos(phase)) * height;
        float secondX = (0.76f + 0.18f * (float) Math.cos(phase)) * width;
        float secondY = (0.74f + 0.18f * (float) Math.sin(phase)) * height;
        drawGradient(canvas, palette.first, width, height, firstX, firstY, Math.round(118 * opacity));
        drawGradient(canvas, palette.second, width, height, secondX, secondY, Math.round(91 * opacity));
    }

    private static void drawGradient(Canvas canvas, RadialGradient gradient, float width, float height, float x, float y, int alpha) {
        MATRIX.setScale(width * 0.67f, height * 1.15f);
        MATRIX.postTranslate(x, y);
        gradient.setLocalMatrix(MATRIX);
        PAINT.setShader(gradient);
        PAINT.setAlpha(alpha);
        canvas.drawRect(0, 0, width, height, PAINT);
    }

    private static final class Palette {
        final RadialGradient first;
        final RadialGradient second;

        Palette(int primary, int secondary) {
            first = gradient(primary);
            second = gradient(secondary);
        }

        private static RadialGradient gradient(int color) {
            return new RadialGradient(0f, 0f, 1f, color | 0xff000000, color & 0x00ffffff, Shader.TileMode.CLAMP);
        }
    }
}
