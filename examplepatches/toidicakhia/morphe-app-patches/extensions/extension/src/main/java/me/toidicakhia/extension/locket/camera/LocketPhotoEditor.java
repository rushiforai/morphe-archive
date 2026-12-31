/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.media.ExifInterface;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.io.File;
import java.lang.ref.WeakReference;
import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketLandscapeMode;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/** "Edit" button on the review screen, and the crop and rotate editor it opens. */
public final class LocketPhotoEditor {

    private static final String TAG = "LocketPhotoEditor";
    private static final String BUTTON_TAG = "locket_photo_edit_button";
    private static final int MAX_SOURCE_EDGE = 3000;
    private static final int MAX_OUTPUT_EDGE = 1920;

    private static WeakReference<Activity> hostRef = new WeakReference<>(null);
    private static boolean open;

    private LocketPhotoEditor() {}

    /** Hook: MainActivity.onCreate. */
    public static void apply(Activity activity) {
        hostRef = new WeakReference<>(activity);
        LocketCaptureBridge.addListener(LocketPhotoEditor::syncButton);
        syncButton();
    }

    public static void syncButton() {
        Activity activity = hostRef.get();
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) {
            return;
        }
        View button = content.findViewWithTag(BUTTON_TAG);
        boolean show = LocketSettings.CROP_ROTATE.isActive() && LocketCaptureBridge.currentPhoto() != null;
        if (!show) {
            if (button != null) {
                content.removeView(button);
            }
            return;
        }
        if (button == null) {
            content.addView(createButton(activity));
        }
    }

    private static View createButton(Activity activity) {
        TextView button = new TextView(activity);
        button.setTag(BUTTON_TAG);
        button.setText(LocketStrings.t("locket.crop_rotate"));
        button.setTextSize(12f);
        button.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        button.setTypeface(LocketFonts.brandBold(activity));
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(true);
        int touch = LocketUiKit.dp(activity, LocketUiKit.TOUCH_TARGET_DP);
        int inset = LocketUiKit.dp(activity, 7);
        button.setMinimumHeight(touch);
        button.setMinimumWidth(touch);
        button.setPadding(LocketUiKit.dp(activity, 12), 0, LocketUiKit.dp(activity, 12), 0);
        button.setBackground(new android.graphics.drawable.InsetDrawable(LocketUiKit.roundedRect(0xD91A1A1D,
                LocketUiKit.dp(activity, 18), LocketUiKit.dp(activity, 1), 0x44FFFFFF), 0, inset, 0, inset));
        button.setElevation(LocketUiKit.dp(activity, 6));
        LocketUiKit.setButtonRole(button);
        button.setOnClickListener(view -> openEditor(activity));

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.END);
        // Inside the photo's top corner: the title row above belongs to Locket's save button.
        params.setMarginEnd(LocketUiKit.dp(activity, 34));
        params.topMargin = LocketUiKit.dp(activity, 58) + topInset(activity);
        button.setLayoutParams(params);
        return button;
    }

    private static WindowInsets insets(Activity activity) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        return decor == null ? null : decor.getRootWindowInsets();
    }

    static int topInset(Activity activity) {
        WindowInsets insets = insets(activity);
        return insets == null ? LocketUiKit.dp(activity, 28) : insets.getStableInsetTop();
    }

    static int bottomInset(Activity activity) {
        WindowInsets insets = insets(activity);
        return insets == null ? LocketUiKit.dp(activity, 16) : insets.getStableInsetBottom();
    }

    private static void openEditor(Activity activity) {
        LocketCaptureBridge.Photo photo = LocketCaptureBridge.currentPhoto();
        if (photo == null || open) {
            return;
        }
        open = true;
        new Thread(() -> {
            Bitmap source = null;
            try {
                source = decodeUpright(photo.file, MAX_SOURCE_EDGE);
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not read the photo", error);
            }
            Bitmap decoded = source;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (decoded == null || !LocketUiKit.isActivityAlive(activity)) {
                    open = false;
                    LocketUiKit.toast(activity, LocketStrings.t("locket.photo_edit_failed"));
                    return;
                }
                showEditor(activity, photo, decoded);
            });
        }, "locket-photo-open").start();
    }

    static Bitmap decodeUpright(File file, int maxEdge) throws java.io.IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), options);
        options.inJustDecodeBounds = false;
        options.inSampleSize = LocketNoCropPhoto.computeInSampleSize(options.outWidth, options.outHeight, maxEdge);
        Bitmap bitmap = BitmapFactory.decodeFile(file.getPath(), options);
        int orientation = new ExifInterface(file.getPath())
                .getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        float[] transform = LocketNoCropPhoto.exifTransform(orientation);
        if (bitmap == null || (transform[0] == 0f && transform[1] == 1f && transform[2] == 1f)) {
            return bitmap;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(transform[0]);
        matrix.postScale(transform[1], transform[2]);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    private static void showEditor(Activity activity, LocketCaptureBridge.Photo photo, Bitmap source) {
        LocketCropMath math = new LocketCropMath(source.getWidth(), source.getHeight());
        try {
            // Keep the zoom already chosen on the review screen as the starting point.
            Object crop = LocketDraftReflect.readField(photo.draft, "g");
            math.start((Float) LocketDraftReflect.readField(crop, "a"),
                    (Float) LocketDraftReflect.readField(crop, "b"), (Float) LocketDraftReflect.readField(crop, "c"));
        } catch (Throwable ignored) {
            math.start(0.5f, 0.5f, 1f);
        }

        boolean landscapeUnlocked = LocketLandscapeMode.isInstalledOn(activity);
        LinearLayout root = landscapeUnlocked ? new EditorLayout(activity) : new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xFF101012);
        int pad = LocketUiKit.dp(activity, 16);
        root.setPadding(pad, pad + topInset(activity), pad, pad + bottomInset(activity));
        if (landscapeUnlocked) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets safe = insets.getInsetsIgnoringVisibility(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(pad + safe.left, pad + safe.top, pad + safe.right, pad + safe.bottom);
                return insets;
            });
        }

        CropView cropView = new CropView(activity, source, math);
        root.addView(cropView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        LinearLayout controls;
        if (landscapeUnlocked) {
            controls = new LinearLayout(activity);
            controls.setOrientation(LinearLayout.VERTICAL);
            root.addView(controls, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            controls = root;
        }

        TextView angle = new TextView(activity);
        angle.setTextColor(LocketUiKit.COLOR_TEXT_PRIMARY);
        angle.setTypeface(LocketFonts.brandSemiBold(activity));
        angle.setTextSize(14f);
        angle.setGravity(Gravity.CENTER);
        angle.setText("0°");
        controls.addView(angle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        SeekBar slider = new SeekBar(activity);
        slider.setMax(180);
        slider.setProgress(90);
        slider.setContentDescription(LocketStrings.t("locket.straighten"));
        slider.setProgressTintList(android.content.res.ColorStateList.valueOf(LocketUiKit.COLOR_ACCENT));
        slider.setThumbTintList(android.content.res.ColorStateList.valueOf(LocketUiKit.COLOR_ACCENT));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                float degrees = (progress - 90) / 2f;
                math.setStraighten(degrees);
                angle.setText(degrees == (int) degrees ? (int) degrees + "°" : degrees + "°");
                cropView.invalidate();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {}

            @Override
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        controls.addView(slider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                LocketUiKit.dp(activity, LocketUiKit.TOUCH_TARGET_DP)));

        Dialog dialog = fullScreenDialog(activity, root);
        TextView cancel = LocketUiKit.buildModalButton(activity, "locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY,
                dialog::dismiss);
        TextView rotate = LocketUiKit.buildModalButton(activity, "locket.rotate_90",
                LocketUiKit.BUTTON_TEXT_SECONDARY, () -> {
                    math.rotateQuarter();
                    cropView.invalidate();
                });
        TextView done = LocketUiKit.buildModalButton(activity, "locket.done", LocketUiKit.BUTTON_PRIMARY, () -> {
            Bitmap result = render(source, math);
            LocketCaptureBridge.install(activity, result, photo, null);
            dialog.dismiss();
        });
        controls.addView(LocketUiKit.createActionBar(activity, cancel, rotate, done));
        dialog.setOnDismissListener(ignored -> {
            open = false;
            LocketLandscapeMode.setPhotoEditorVisible(activity, false);
        });
        if (LocketUiKit.showIfAlive(activity, dialog)) {
            LocketLandscapeMode.setPhotoEditorVisible(activity, true);
        } else {
            open = false;
        }
    }

    /** Reuse the crop view and its model when the window rotates. */
    private static final class EditorLayout extends LinearLayout {
        private final int controlsWidth;
        private final int columnGap;

        EditorLayout(Context context) {
            super(context);
            controlsWidth = LocketUiKit.dp(context, 320);
            columnGap = LocketUiKit.dp(context, 16);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
            int height = MeasureSpec.getSize(heightSpec) - getPaddingTop() - getPaddingBottom();
            boolean sideBySide = width > height && width >= controlsWidth + columnGap + height / 2;
            int orientation = sideBySide ? HORIZONTAL : VERTICAL;
            if (getOrientation() != orientation) {
                setOrientation(orientation);
                LayoutParams crop = (LayoutParams) getChildAt(0).getLayoutParams();
                crop.width = sideBySide ? 0 : LayoutParams.MATCH_PARENT;
                crop.height = sideBySide ? LayoutParams.MATCH_PARENT : 0;
                LayoutParams controls = (LayoutParams) getChildAt(1).getLayoutParams();
                controls.width = sideBySide ? controlsWidth : LayoutParams.MATCH_PARENT;
                controls.setMarginStart(sideBySide ? columnGap : 0);
            }
            super.onMeasure(widthSpec, heightSpec);
        }
    }

    static Dialog fullScreenDialog(Activity activity, View content) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar);
        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        }
        return dialog;
    }

    static Bitmap render(Bitmap source, LocketCropMath math) {
        int edge = Math.max(480, Math.min(MAX_OUTPUT_EDGE, Math.round(1f / math.scale())));
        Bitmap output = Bitmap.createBitmap(edge, edge, Bitmap.Config.ARGB_8888);
        new Canvas(output).drawBitmap(source, matrix(math, edge, edge / 2f, edge / 2f),
                new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG));
        return output;
    }

    private static Matrix matrix(LocketCropMath math, float window, float x, float y) {
        Matrix matrix = new Matrix();
        matrix.postTranslate(-math.centerX(), -math.centerY());
        matrix.postScale(math.scale() * window, math.scale() * window);
        matrix.postRotate(math.angle());
        matrix.postTranslate(x, y);
        return matrix;
    }

    private static final class CropView extends View {

        private final Bitmap source;
        private final LocketCropMath math;
        private final Paint photoPaint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        private final Paint shade = new Paint();
        private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ScaleGestureDetector pinch;
        private float lastX;
        private float lastY;
        private int activePointer = -1;

        CropView(Context context, Bitmap source, LocketCropMath math) {
            super(context);
            this.source = source;
            this.math = math;
            shade.setColor(0xB3101012);
            line.setStyle(Paint.Style.STROKE);
            setContentDescription(LocketStrings.t("locket.crop_photo_hint"));
            pinch = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    math.zoomBy(detector.getScaleFactor());
                    invalidate();
                    return true;
                }
            });
        }

        private float window() {
            return Math.max(1f, Math.min(getWidth(), getHeight()));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float window = window();
            float x = getWidth() / 2f;
            float y = getHeight() / 2f;
            float left = x - window / 2f;
            float top = y - window / 2f;
            float right = x + window / 2f;
            float bottom = y + window / 2f;
            canvas.drawBitmap(source, matrix(math, window, x, y), photoPaint);
            canvas.drawRect(0, 0, getWidth(), top, shade);
            canvas.drawRect(0, bottom, getWidth(), getHeight(), shade);
            canvas.drawRect(0, top, left, bottom, shade);
            canvas.drawRect(right, top, getWidth(), bottom, shade);
            float thin = getResources().getDisplayMetrics().density;
            line.setStrokeWidth(thin);
            line.setColor(0x66FFFFFF);
            for (int i = 1; i < 3; i++) {
                float offset = window * i / 3f;
                canvas.drawLine(left + offset, top, left + offset, bottom, line);
                canvas.drawLine(left, top + offset, right, top + offset, line);
            }
            line.setColor(0xFFFFFFFF);
            line.setStrokeWidth(2f * thin);
            canvas.drawRect(left + thin, top + thin, right - thin, bottom - thin, line);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            pinch.onTouchEvent(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    follow(event, 0);
                    return true;
                case MotionEvent.ACTION_POINTER_UP:
                    if (event.getPointerId(event.getActionIndex()) == activePointer) {
                        follow(event, event.getActionIndex() == 0 ? 1 : 0);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    int index = event.findPointerIndex(activePointer);
                    if (index >= 0) {
                        math.drag((event.getX(index) - lastX) / window(), (event.getY(index) - lastY) / window());
                        follow(event, index);
                        invalidate();
                    }
                    return true;
                default:
                    return true;
            }
        }

        private void follow(MotionEvent event, int index) {
            activePointer = event.getPointerId(index);
            lastX = event.getX(index);
            lastY = event.getY(index);
        }
    }
}
