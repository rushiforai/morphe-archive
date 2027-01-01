package app.laftel.extension.clipboard;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.util.Arrays;

import app.laftel.extension.shared.Utils;
import app.laftel.extension.text.WorkScreen;

/**
 * The button left of the share button of the work detail screen: adds the work's title to the
 * clipboard, or takes it out again. It is a view over the app's, which follows the share button
 * (position, size, icon color) and is there only while that one is visible.
 */
final class ClipboardButton {

    private static final long RECHECK_MS = 400;
    private static final int MAX_SAMPLE = 256;

    private final ClipboardHost host;
    private final View view;
    private final Icon icon;
    /** The screen the button is shown for, or null. */
    private WorkScreen screen;
    private int geometry;
    private long checkedAt;
    private boolean posted;
    private final Runnable recheck = () -> {
        posted = false;
        update();
    };

    ClipboardButton(ClipboardHost host) {
        this.host = host;
        view = new View(host.content.getContext());
        icon = new Icon();
        view.setBackground(icon);
        view.setVisibility(View.GONE);
        view.setOnClickListener(v -> {
            try {
                toggle();
            } catch (Throwable ex) {
                Utils.logException("Title clipboard: button failure", ex);
            }
        });
        host.layer.addView(view, new FrameLayout.LayoutParams(0, 0, Gravity.TOP | Gravity.LEFT));
    }

    void onPreDraw() {
        try {
            if (screen != null) {
                if (!screen.share.isAttachedToWindow() || !screen.share.isShown()) {
                    hide();
                } else if (geometry() != geometry) {
                    // Screens slide in and out without a layout pass.
                    place();
                }
            }
            // By time, not by layout: React Native changes its views without a layout pass of the window
            // (ReactViewGroup.requestLayout is empty). A window that rests draws no frames.
            long wait = RECHECK_MS - (SystemClock.uptimeMillis() - checkedAt);
            if (wait <= 0) {
                update();
            } else if (!posted) {
                // This may be the last frame for a while.
                posted = true;
                host.handler.postDelayed(recheck, wait);
            }
        } catch (Throwable ex) {
            Utils.logException("Title clipboard: button pre-draw failure", ex);
        }
    }

    void update() {
        try {
            checkedAt = SystemClock.uptimeMillis();
            screen = host.root.isAttachedToWindow() && TitleClipboard.isOn() && !host.isInPictureInPicture()
                    ? WorkScreen.find(host.root) : null;
            if (screen == null) {
                hide();
                return;
            }
            boolean added = TitleClipboard.contains(screen.title);
            icon.set(iconColor(screen.share), added);
            view.setContentDescription(added ? "작품명 클립보드에서 삭제" : "작품명 클립보드에 추가");
            place();
            if (view.getVisibility() != View.VISIBLE) {
                host.toFront();
                view.setVisibility(View.VISIBLE);
                Utils.logDebug("Title clipboard: button shown");
            }
        } catch (Throwable ex) {
            Utils.logException("Title clipboard: button update failure", ex);
            hide();
        }
    }

    private void hide() {
        screen = null;
        if (view.getVisibility() != View.GONE) view.setVisibility(View.GONE);
    }

    private void toggle() {
        update();
        if (screen == null) return;
        String title = screen.title;
        boolean added = TitleClipboard.contains(title);
        boolean saved = added ? TitleClipboard.remove(title) : TitleClipboard.add(title);
        String message = !saved ? "저장하지 못했습니다."
                : (added ? "작품명 클립보드에서 삭제: " : "작품명 클립보드에 추가: ") + title;
        Toast.makeText(view.getContext(), message, Toast.LENGTH_SHORT).show();
        update();
    }

    private int geometry() {
        int[] at = new int[2];
        screen.share.getLocationInWindow(at);
        int[] origin = host.origin();
        return Arrays.hashCode(new int[]{at[0], at[1], origin[0], origin[1],
                screen.share.getWidth(), screen.share.getHeight(), screen.more.getWidth()});
    }

    /** As far from the share button as that is from ⋮, whose view includes the gap on its left. */
    private void place() {
        geometry = geometry();
        View share = screen.share;
        int gap = screen.more.getWidth() - share.getWidth();
        if (gap < host.dp(8) || gap > host.dp(32)) gap = host.dp(16);
        int half = gap / 2;
        int width = share.getWidth() + 2 * half;
        int height = share.getHeight() + 2 * half;
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) view.getLayoutParams();
        if (params.width != width || params.height != height) {
            params.width = width;
            params.height = height;
            view.setLayoutParams(params);
        }
        icon.setPadding(half);
        int[] at = new int[2];
        share.getLocationInWindow(at);
        int[] origin = host.origin();
        view.setTranslationX(at[0] - origin[0] - gap - share.getWidth() - half);
        view.setTranslationY(at[1] - origin[1] - half);
    }

    /** The share icon's color: white over the trailer, the theme's text color on a plain bar. */
    private static int iconColor(View share) {
        int width = share.getWidth();
        int height = share.getHeight();
        if (width <= 0 || height <= 0 || width > MAX_SAMPLE || height > MAX_SAMPLE) return Color.WHITE;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        try {
            share.draw(new Canvas(bitmap));
            int[] pixels = new int[width * height];
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height);
            int best = 0;
            for (int pixel : pixels) if (Color.alpha(pixel) > Color.alpha(best)) best = pixel;
            return Color.alpha(best) < 0x80 ? Color.WHITE : best | 0xFF000000;
        } finally {
            bitmap.recycle();
        }
    }

    /** A clipboard outline with a plus, or filled with a check once the work is on it. */
    private static final class Icon extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int color = Color.WHITE;
        private boolean added;
        private int padding;
        private boolean pressed;

        void set(int color, boolean added) {
            if (this.color == color && this.added == added) return;
            this.color = color;
            this.added = added;
            invalidateSelf();
        }

        void setPadding(int padding) {
            if (this.padding == padding) return;
            this.padding = padding;
            invalidateSelf();
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean now = false;
            for (int s : state) if (s == android.R.attr.state_pressed) now = true;
            if (now == pressed) return false;
            pressed = now;
            invalidateSelf();
            return true;
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        public void draw(Canvas canvas) {
            float size = Math.min(getBounds().width(), getBounds().height()) - 2f * padding;
            if (size <= 0) return;
            // In units of a 24 x 24 icon.
            float unit = size / 24f;
            canvas.save();
            canvas.translate(getBounds().exactCenterX() - size / 2, getBounds().exactCenterY() - size / 2);
            canvas.scale(unit, unit);
            // The app's buttons fade while pressed.
            int layer = canvas.saveLayerAlpha(0, 0, 24, 24, pressed ? 0x66 : 0xFF);
            paint.setColor(color);
            paint.setStrokeWidth(1.8f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);

            paint.setStyle(added ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
            rect.set(4.5f, 4.5f, 19.5f, 21f);
            canvas.drawRoundRect(rect, 2.5f, 2.5f, paint);
            paint.setStyle(Paint.Style.FILL);
            rect.set(8.5f, 2.2f, 15.5f, 6.6f);
            canvas.drawRoundRect(rect, 1.4f, 1.4f, paint);

            paint.setStyle(Paint.Style.STROKE);
            if (added) {
                // On the filled board, in the opposite of its color.
                boolean light = Color.red(color) + Color.green(color) + Color.blue(color) > 3 * 0x80;
                paint.setColor(light ? 0xFF121212 : 0xFFFFFFFF);
                canvas.drawLine(8.4f, 13.6f, 11f, 16.2f, paint);
                canvas.drawLine(11f, 16.2f, 15.8f, 11f, paint);
            } else {
                canvas.drawLine(12f, 10.4f, 12f, 17f, paint);
                canvas.drawLine(8.7f, 13.7f, 15.3f, 13.7f, paint);
            }
            canvas.restoreToCount(layer);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
