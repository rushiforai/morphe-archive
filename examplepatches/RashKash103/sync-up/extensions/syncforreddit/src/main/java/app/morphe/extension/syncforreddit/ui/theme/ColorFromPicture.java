package app.morphe.extension.syncforreddit.ui.theme;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorSpace;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.InputStream;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.pictures.PhotoPicker;

/**
 * Takes a color from a picture the reader chooses: a screenshot of another app, most often,
 * since Android's eyedropper only reaches what is on the screen while Sync is.
 *
 * <p>The picture is chosen with Android's own photo picker, which needs no permission, and is
 * shown whole on a screen of its own. Dragging moves a magnifier that shows the pixels under the
 * finger, so a single pixel can be aimed at; the color under its middle is what is kept.
 */
final class ColorFromPicture {
    /** The longest side a picture is decoded at: plenty to aim at, and never too much memory. */
    private static final int LONGEST = 2048;

    interface Picked {
        void color(int color);
    }

    private ColorFromPicture() {}

    /** The photo picker where there is one, and otherwise whatever opens a picture. */
    static Intent pickerIntent(Context context) {
        String action = null;
        try {
            action = PhotoPicker.pickerAction(context);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "eyedropper: no photo picker: " + ex);
        }
        if (action == null) {
            return new Intent(Intent.ACTION_GET_CONTENT).setType("image/*")
                    .addCategory(Intent.CATEGORY_OPENABLE);
        }
        Intent picker = new Intent(action).setType("image/*");
        if (android.provider.MediaStore.ACTION_PICK_IMAGES.equals(action)) {
            PhotoPicker.dress(picker);
        }
        return picker;
    }

    /** Decodes the picture off the drawing thread, then shows it to pick from. */
    static void show(Activity activity, Uri picture, Picked picked) {
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            Bitmap bitmap = decode(activity, picture);
            main.post(() -> {
                if (bitmap == null || activity.isFinishing() || activity.isDestroyed()) {
                    if (bitmap == null) say(activity, "That picture could not be opened");
                    return;
                }
                open(activity, bitmap, picked);
            });
        }, "sync-up-pick-color").start();
    }

    private static void say(Activity activity, String words) {
        try {
            gb.p.d(app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.said(words));
        } catch (Throwable ex) {
            Logger.printInfo(() -> "eyedropper: " + words);
        }
    }

    @Nullable
    private static Bitmap decode(Context context, Uri picture) {
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = context.getContentResolver().openInputStream(picture)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            while (Math.max(bounds.outWidth, bounds.outHeight) / sample > LONGEST) sample *= 2;

            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = sample;
            // Software pixels that can be read, in sRGB, which is what the hex field means.
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            if (Build.VERSION.SDK_INT >= 26) {
                options.inPreferredColorSpace = ColorSpace.get(ColorSpace.Named.SRGB);
            }
            Bitmap bitmap;
            try (InputStream in = context.getContentResolver().openInputStream(picture)) {
                bitmap = BitmapFactory.decodeStream(in, null, options);
            }
            if (bitmap == null) return null;
            return upright(context, picture, bitmap);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "eyedropper: could not read the picture: " + ex);
            return null;
        }
    }

    /** A photo turned the way the camera says it was held; a screenshot is left as it is. */
    private static Bitmap upright(Context context, Uri picture, Bitmap bitmap) {
        if (Build.VERSION.SDK_INT < 24) return bitmap;
        int degrees;
        try (InputStream in = context.getContentResolver().openInputStream(picture)) {
            if (in == null) return bitmap;
            android.media.ExifInterface exif = new android.media.ExifInterface(in);
            switch (exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_NORMAL)) {
                case android.media.ExifInterface.ORIENTATION_ROTATE_90:
                    degrees = 90;
                    break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_180:
                    degrees = 180;
                    break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_270:
                    degrees = 270;
                    break;
                default:
                    return bitmap;
            }
        } catch (Throwable ex) {
            return bitmap;
        }
        Matrix turn = new Matrix();
        turn.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), turn,
                true);
    }

    private static void open(Activity activity, Bitmap bitmap, Picked picked) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        Context context = dialog.getContext();

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);

        TextView hint = new TextView(context);
        hint.setText("Drag to the color you want");
        hint.setTextColor(0xB3FFFFFF);
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hint.setGravity(Gravity.CENTER);
        int pad = dp(context, 16);
        hint.setPadding(pad, pad, pad, pad / 2);
        root.addView(hint, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        PickView pick = new PickView(context, bitmap);
        root.addView(pick, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(pad, pad, pad, pad);

        View swatch = new View(context);
        GradientDrawable chip = new GradientDrawable();
        chip.setCornerRadius(dp(context, 12));
        chip.setStroke(dp(context, 1), 0x66FFFFFF);
        swatch.setBackground(chip);
        bar.addView(swatch, new LinearLayout.LayoutParams(dp(context, 40), dp(context, 40)));

        TextView hex = new TextView(context);
        hex.setTextColor(Color.WHITE);
        hex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        hex.setTypeface(android.graphics.Typeface.MONOSPACE);
        hex.setPadding(dp(context, 12), 0, 0, 0);
        bar.addView(hex, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView cancel = action(context, "Cancel");
        cancel.setOnClickListener(v -> dialog.dismiss());
        bar.addView(cancel);
        TextView use = action(context, "Use");
        use.setOnClickListener(v -> {
            dialog.dismiss();
            picked.color(pick.color());
        });
        bar.addView(use);
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        pick.listener = color -> {
            chip.setColor(color);
            hex.setText(String.format(Locale.US, "#%06X", color & 0xFFFFFF));
        };
        pick.listener.color(pick.color());

        // Clear of the navigation bar, wherever the window reaches under it.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(0, insets.getSystemWindowInsetTop(), 0,
                    insets.getSystemWindowInsetBottom());
            return insets;
        });

        dialog.setContentView(root);
        dialog.setOnDismissListener(d -> pick.release());
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        dialog.show();
        app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen.shown(dialog);
    }

    private static TextView action(Context context, String words) {
        TextView action = new TextView(context);
        action.setText(words);
        action.setTextColor(Color.WHITE);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        action.setAllCaps(false);
        int padding = dp(context, 14);
        action.setPadding(padding, padding / 2 + 4, padding, padding / 2 + 4);
        TypedValue ripple = new TypedValue();
        if (context.getTheme().resolveAttribute(
                android.R.attr.selectableItemBackground, ripple, true)) {
            action.setBackgroundResource(ripple.resourceId);
        }
        return action;
    }

    private static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** The picture, fitted to the screen, with a magnifier over the pixel being picked. */
    @SuppressLint("ViewConstructor")
    private static final class PickView extends View {
        private Bitmap bitmap;
        private final Matrix fit = new Matrix();
        private final Matrix back = new Matrix();
        private final Paint pixels = new Paint();
        private final Paint fitted = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path circle = new Path();
        private final float[] point = new float[2];

        /** The pixel being picked, in the picture's own coordinates. */
        private float px;
        private float py;
        private boolean touching;

        @Nullable
        Picked listener;

        PickView(Context context, Bitmap bitmap) {
            super(context);
            this.bitmap = bitmap;
            px = bitmap.getWidth() / 2f;
            py = bitmap.getHeight() / 2f;
            ring.setStyle(Paint.Style.STROKE);
        }

        int color() {
            Bitmap held = bitmap;
            if (held == null) return Color.BLACK;
            int x = Math.max(0, Math.min(held.getWidth() - 1, (int) px));
            int y = Math.max(0, Math.min(held.getHeight() - 1, (int) py));
            return held.getPixel(x, y) | 0xFF000000;
        }

        void release() {
            Bitmap held = bitmap;
            bitmap = null;
            if (held != null) held.recycle();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            if (bitmap == null) return;
            fit.setRectToRect(new RectF(0, 0, bitmap.getWidth(), bitmap.getHeight()),
                    new RectF(0, 0, w, h), Matrix.ScaleToFit.CENTER);
            fit.invert(back);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (bitmap == null) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                    touching = true;
                    getParent().requestDisallowInterceptTouchEvent(true);
                    point[0] = event.getX();
                    point[1] = event.getY();
                    back.mapPoints(point);
                    px = Math.max(0, Math.min(bitmap.getWidth() - 0.01f, point[0]));
                    py = Math.max(0, Math.min(bitmap.getHeight() - 0.01f, point[1]));
                    if (listener != null) listener.color(color());
                    invalidate();
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    touching = false;
                    invalidate();
                    return true;
                default:
                    return false;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Bitmap held = bitmap;
            if (held == null) return;
            canvas.drawBitmap(held, fit, fitted);

            point[0] = px;
            point[1] = py;
            fit.mapPoints(point);
            float sx = point[0];
            float sy = point[1];
            float density = getResources().getDisplayMetrics().density;
            int picked = color();

            // Where the pixel is: a small ring, light and dark so it shows on anything.
            ring.setStrokeWidth(2 * density);
            ring.setColor(Color.BLACK);
            canvas.drawCircle(sx, sy, 7 * density, ring);
            ring.setColor(Color.WHITE);
            canvas.drawCircle(sx, sy, 5 * density, ring);

            // The magnifier: above the finger while it is down, so the finger does not hide
            // what it is aiming at, and below where there is no room above.
            float radius = 60 * density;
            float lift = touching ? 110 * density : 0;
            float cx = Math.max(radius, Math.min(getWidth() - radius, sx));
            float cy = sy - lift - (touching ? 0 : radius + 16 * density);
            if (cy - radius < 0) cy = sy + (touching ? lift : radius + 16 * density);
            cy = Math.max(radius, Math.min(getHeight() - radius, cy));

            float cell = 12 * density;
            canvas.save();
            circle.reset();
            circle.addCircle(cx, cy, radius, Path.Direction.CW);
            canvas.clipPath(circle);
            canvas.drawColor(Color.BLACK);
            canvas.translate(cx, cy);
            canvas.scale(cell, cell);
            // Crisp pixels: the middle of the picked one lands on the magnifier's middle.
            canvas.translate(-((int) px + 0.5f), -((int) py + 0.5f));
            canvas.drawBitmap(held, 0, 0, pixels);
            canvas.restore();

            // The picked pixel outlined at the middle, then a band of its color round the edge.
            ring.setStrokeWidth(1.5f * density);
            ring.setColor(Color.WHITE);
            canvas.drawRect(cx - cell / 2, cy - cell / 2, cx + cell / 2, cy + cell / 2, ring);
            ring.setStrokeWidth(8 * density);
            ring.setColor(picked);
            canvas.drawCircle(cx, cy, radius - 4 * density, ring);
            ring.setStrokeWidth(1.5f * density);
            ring.setColor(Color.WHITE);
            canvas.drawCircle(cx, cy, radius, ring);
        }
    }
}
