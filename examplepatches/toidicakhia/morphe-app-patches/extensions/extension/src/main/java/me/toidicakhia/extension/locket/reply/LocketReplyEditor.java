/*
 * Copyright (C) 2026 toidicakhia
 * This file is part of morphe-app-patches; GPL-3.0-only.
 */
package me.toidicakhia.extension.locket.reply;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** A supported native editor, not an unproven injection into Locket's proprietary camera screen. */
final class LocketReplyEditor extends Dialog {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final WeakReference<Activity> activityRef;
    private final String localKey;
    private final ReferenceView referenceView;
    private final TextView status;
    private final LinearLayout photoControls;
    private final LinearLayout handoffControls;
    private final Switch compositeSwitch;

    private Bitmap originalReference;
    private Bitmap currentPhoto;
    private File referenceFile;
    private File currentPhotoFile;
    private File pendingCameraFile;
    private LocketReplyReference state;
    private int photoGeneration;
    private int exportGeneration;
    private boolean closed;

    LocketReplyEditor(Activity activity, File referenceFile, Bitmap reference, String localKey) {
        super(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        this.activityRef = new WeakReference<>(activity);
        this.localKey = localKey;
        this.referenceFile = referenceFile;
        this.originalReference = reference;
        this.state = LocketReplyImageStore.loadTransform(activity, localKey);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(activity, 16), dp(activity, 12), dp(activity, 16), dp(activity, 12));
        content.setBackgroundColor(0xFF101014);
        content.addView(header(activity));
        TextView explanation = label(activity,
                "Local original reference · ordinary new photo only (no linked reply)", 12f, 0xB3FFFFFF);
        content.addView(explanation);
        status = label(activity, "Original selected. Take or choose a new photo to continue.", 12f, 0xFFFFC96B);
        content.addView(status);

        referenceView = new ReferenceView(activity, this);
        content.addView(referenceView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        content.addView(buildReferenceControls(activity));
        photoControls = buildCaptureControls(activity);
        content.addView(photoControls);
        handoffControls = new LinearLayout(activity);
        handoffControls.setOrientation(LinearLayout.VERTICAL);
        handoffControls.setVisibility(View.GONE);
        handoffControls.addView(buildExportControls(activity));
        compositeSwitch = buildCompositeSwitch(activity);
        handoffControls.addView(compositeSwitch);
        handoffControls.setVisibility(hasPhoto() ? View.VISIBLE : View.GONE);
        content.addView(handoffControls);
        setContentView(content);
        setCancelable(true);
        photoControls.setVisibility(LocketReplySettings.isCaptureEnabled() ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Window window = getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        }
    }

    @Override
    public void dismiss() {
        if (closed) {
            return;
        }
        closed = true;
        exportGeneration++;
        photoGeneration++;
        if (pendingCameraFile != null) {
            LocketReplyImageStore.delete(pendingCameraFile);
            pendingCameraFile = null;
        }
        recycleBitmaps();
        referenceFile = null;
        currentPhotoFile = null;
        super.dismiss();
    }

    private View header(Activity activity) {
        LinearLayout header = new LinearLayout(activity);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = label(activity, LocketReplySettings.text("locket.reply.title", "Reply to Locket"), 21f,
                Color.WHITE);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = button(activity, "Close", v -> dismiss());
        header.addView(close);
        return header;
    }

    private View buildReferenceControls(Activity activity) {
        LinearLayout controls = new LinearLayout(activity);
        controls.setOrientation(LinearLayout.VERTICAL);
        TextView hint = label(activity,
                "Drag to move · pinch to zoom · two fingers to rotate · opacity adjusts the overlay",
                11f, 0xCCFFFFFF);
        controls.addView(hint);
        SeekBar opacity = new SeekBar(activity);
        opacity.setMax(100);
        opacity.setProgress(Math.round(state.opacity * 100));
        opacity.setContentDescription("Reference opacity");
        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    update(state.withOpacity(progress / 100f));
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                LocketReplyImageStore.saveTransform(activity, localKey, state);
            }
        });
        controls.addView(opacity);
        LinearLayout buttons = new LinearLayout(activity);
        buttons.setGravity(Gravity.CENTER);
        buttons.addView(button(activity, "↶ 15°", v -> update(state.rotatedBy(-15f))));
        buttons.addView(button(activity, "Reset", v -> update(new LocketReplyReference())));
        buttons.addView(button(activity, "↷ 15°", v -> update(state.rotatedBy(15f))));
        Switch visible = new Switch(activity);
        visible.setText("Reference");
        visible.setTextColor(Color.WHITE);
        visible.setChecked(state.visible);
        visible.setOnCheckedChangeListener((view, checked) -> update(state.withVisible(checked)));
        buttons.addView(visible);
        controls.addView(buttons);
        return controls;
    }

    private LinearLayout buildCaptureControls(Activity activity) {
        LinearLayout controls = new LinearLayout(activity);
        controls.setGravity(Gravity.CENTER);
        controls.addView(button(activity, "Take photo", v -> launchCamera()));
        controls.addView(button(activity, "Choose new photo", v -> launchGallery()));
        return controls;
    }

    private View buildExportControls(Activity activity) {
        LinearLayout controls = new LinearLayout(activity);
        controls.setGravity(Gravity.CENTER);
        controls.addView(button(activity, "Edit new photo", v -> launchEditor()));
        controls.addView(button(activity, "Save", v -> export(false)));
        controls.addView(button(activity, "Share new", v -> export(true)));
        return controls;
    }

    private Switch buildCompositeSwitch(Activity activity) {
        Switch composite = new Switch(activity);
        composite.setText("Include original in a composite export (off = new photo only)");
        composite.setTextColor(0xB3FFFFFF);
        composite.setTextSize(12f);
        composite.setChecked(false);
        composite.setPadding(0, dp(activity, 4), 0, 0);
        return composite;
    }

    private void launchCamera() {
        Activity activity = activity();
        if (activity == null || !LocketReplySettings.isCaptureEnabled()) {
            return;
        }
        try {
            pendingCameraFile = LocketReplyImageStore.createCameraOutput(activity);
            if (!LocketReplyToLocketBridge.launchCamera(activity, pendingCameraFile)) {
                status("System camera unavailable. Choose a gallery photo instead.");
                LocketReplyImageStore.delete(pendingCameraFile);
                pendingCameraFile = null;
            }
        } catch (Exception error) {
            status("Cannot prepare a local camera output.");
            LocketReplyImageStore.delete(pendingCameraFile);
            pendingCameraFile = null;
        }
    }

    private void launchGallery() {
        if (activity() != null) {
            LocketReplyToLocketBridge.launchGallery(activity());
        }
    }

    private void launchEditor() {
        Activity activity = activity();
        if (activity != null && hasPhoto()) {
            LocketReplyHandoff.edit(activity, currentPhotoFile, LocketReplyToLocketBridge.REQUEST_EDIT);
        }
    }

    boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (closed) {
            return true;
        }
        if (resultCode != Activity.RESULT_OK) {
            if (requestCode == LocketReplyToLocketBridge.REQUEST_CAMERA && pendingCameraFile != null) {
                LocketReplyImageStore.delete(pendingCameraFile);
                pendingCameraFile = null;
            }
            status("No new photo chosen. Your original reference is still here.");
            return true;
        }
        if (requestCode == LocketReplyToLocketBridge.REQUEST_CAMERA) {
            File pending = pendingCameraFile;
            pendingCameraFile = null;
            acceptPhoto(pending);
        } else {
            if (data == null || data.getData() == null) {
                if (requestCode != LocketReplyToLocketBridge.REQUEST_GALLERY) {
                    status("This app returned no readable image. Choose another photo.");
                }
            } else {
                acceptPhoto(data.getData());
            }
        }
        return true;
    }

    private void acceptPhoto(Uri uri) {
        final int generation = ++photoGeneration;
        IO.execute(() -> {
            try {
                File imported = LocketReplyImageStore.copyContent(activity(), uri, true).file;
                Bitmap decoded = LocketReplyImageStore.decode(imported);
                acceptOnMain(generation, imported, decoded);
            } catch (Exception error) {
                failureOnMain("Could not load the new photo. Your reference is unchanged.");
            }
        });
    }

    private void acceptPhoto(File file) {
        final int generation = ++photoGeneration;
        IO.execute(() -> {
            try {
                acceptOnMain(generation, file, LocketReplyImageStore.decode(file));
            } catch (Exception error) {
                failureOnMain("Could not read the camera result. Choose a gallery photo instead.");
            }
        });
    }

    private void acceptOnMain(int generation, File file, Bitmap bitmap) {
        MAIN.post(() -> {
            if (closed || generation != photoGeneration) {
                LocketReplyImageStore.recycleOwned(bitmap);
                LocketReplyImageStore.delete(file);
                return;
            }
            LocketReplyImageStore.recycleOwned(currentPhoto);
            if (currentPhotoFile != null && file != null && !currentPhotoFile.equals(file)) {
                LocketReplyImageStore.delete(currentPhotoFile);
            }
            currentPhoto = bitmap;
            currentPhotoFile = file;
            referenceView.setPhoto(currentPhoto);
            status("New photo ready. Reference overlay is editable; default export is new photo only.");
            handoffControls.setVisibility(View.VISIBLE);
            invalidate();
        });
    }

    private void export(boolean shareAfter) {
        Activity activity = activity();
        if (activity == null || !hasPhoto() || !LocketReplySettings.isHandoffEnabled()) {
            return;
        }
        final int generation = ++exportGeneration;
        final Bitmap reference = originalReference;
        final Bitmap photo = currentPhoto;
        final LocketReplyReference snapshot = state;
        final boolean composite = compositeSwitch.isChecked();
        status("Preparing your new photo…");
        IO.execute(() -> {
            File output = null;
            try {
                byte[] bytes = LocketReplyCompositor.exportJpeg(reference, photo, snapshot,
                        composite ? LocketReplyReference.ExportMode.NEW_PHOTO_WITH_REFERENCE
                                : LocketReplyReference.ExportMode.NEW_PHOTO);
                output = LocketReplyImageStore.writeJpeg(activity, bytes);
                final File ready = output;
                MAIN.post(() -> {
                    if (closed || generation != exportGeneration) {
                        LocketReplyImageStore.delete(ready);
                        return;
                    }
                    status(shareAfter ? "Opening ordinary image share…" : "Saving new photo…");
                    if (shareAfter) {
                        LocketReplyHandoff.share(activity, ready);
                    } else {
                        LocketReplyHandoff.saveToGallery(activity, ready);
                    }
                });
            } catch (Exception error) {
                if (output != null) {
                    LocketReplyImageStore.delete(output);
                }
                MAIN.post(() -> {
                    if (!closed) {
                        status("Could not export. The original and new photo are unchanged.");
                    }
                });
            }
        });
    }

    private void failureOnMain(String message) {
        MAIN.post(() -> {
            if (!closed) {
                status(message);
            }
        });
    }

    void update(LocketReplyReference value) {
        state = LocketReplyReference.sanitize(value);
        invalidate();
    }

    void saveState() {
        Activity activity = activity();
        if (activity != null) {
            LocketReplyImageStore.saveTransform(activity, localKey, state);
        }
    }

    private void invalidate() {
        referenceView.invalidate();
    }

    private boolean hasPhoto() {
        return currentPhoto != null && !currentPhoto.isRecycled() && currentPhotoFile != null
                && currentPhotoFile.isFile();
    }

    private Activity activity() {
        Activity activity = activityRef.get();
        return activity == null || activity.isFinishing() || activity.isDestroyed() ? null : activity;
    }

    private void status(String message) {
        status.setText(message);
    }

    private void recycleBitmaps() {
        LocketReplyImageStore.recycleOwned(originalReference);
        LocketReplyImageStore.recycleOwned(currentPhoto);
        originalReference = null;
        currentPhoto = null;
    }

    static TextView label(Context context, String text, float size, int color) {
        TextView label = new TextView(context);
        label.setText(text);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setPadding(0, dp(context, 5), 0, dp(context, 5));
        return label;
    }

    static TextView button(Context context, String text, View.OnClickListener listener) {
        TextView button = new TextView(context);
        button.setText(text);
        button.setTextSize(14f);
        button.setTextColor(Color.WHITE);
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        button.setFocusable(true);
        button.setContentDescription(text);
        int horizontal = dp(context, 9);
        int vertical = dp(context, 9);
        button.setPadding(horizontal, vertical, horizontal, vertical);
        GradientDrawable background = new GradientDrawable();
        background.setColor(0x22FFFFFF);
        background.setCornerRadius(dp(context, 18));
        button.setBackground(background);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(context, 3), dp(context, 2), dp(context, 3), dp(context, 2));
        button.setLayoutParams(params);
        return button;
    }

    static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    /** Android view for interaction only; position/zoom/rotation arithmetic is in the pure mapping. */
    static final class ReferenceView extends View {
        private final LocketReplyEditor editor;
        private final ScaleGestureDetector gestures;
        private float lastX;
        private float lastY;
        private float lastAngle;
        private boolean rotating;
        private Bitmap photo;

        ReferenceView(Context context, LocketReplyEditor editor) {
            super(context);
            this.editor = editor;
            setBackgroundColor(Color.BLACK);
            setContentDescription("Selected original local reference. Drag, pinch or rotate to adjust.");
            gestures = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override public boolean onScale(ScaleGestureDetector detector) {
                    editor.update(editor.state.scaledBy(detector.getScaleFactor()));
                    return true;
                }
            });
        }

        void setPhoto(Bitmap photo) {
            this.photo = photo;
            invalidate();
        }

        @Override protected void onDetachedFromWindow() {
            photo = null;
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            LocketReplyCompositor.draw(canvas, getWidth(), getHeight(), editor.originalReference, photo,
                    editor.state, false);
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            gestures.onTouchEvent(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastX = event.getX();
                    lastY = event.getY();
                    rotating = false;
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                    if (event.getPointerCount() == 2) {
                        lastAngle = angle(event);
                        rotating = true;
                    }
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (event.getPointerCount() == 1 && !gestures.isInProgress() && !rotating) {
                        float x = event.getX();
                        float y = event.getY();
                        if (getWidth() > 0 && getHeight() > 0) {
                            editor.update(editor.state.panBy((x - lastX) / getWidth(), (y - lastY) / getHeight()));
                        }
                        lastX = x;
                        lastY = y;
                    } else if (event.getPointerCount() == 2) {
                        float current = angle(event);
                        float delta = current - lastAngle;
                        if (delta > 180f) {
                            delta -= 360f;
                        } else if (delta < -180f) {
                            delta += 360f;
                        }
                        editor.update(editor.state.rotatedBy(delta));
                        lastAngle = current;
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    rotating = false;
                    editor.saveState();
                    break;
                default:
                    break;
            }
            return true;
        }

        private static float angle(MotionEvent event) {
            if (event.getPointerCount() < 2) {
                return 0f;
            }
            return (float) Math.toDegrees(Math.atan2(event.getY(1) - event.getY(0),
                    event.getX(1) - event.getX(0)));
        }
    }
}
