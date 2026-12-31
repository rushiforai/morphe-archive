// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.*;
import android.hardware.Camera;
import android.util.Size;
import android.view.*;
import android.widget.*;
import java.io.IOException;
import java.util.*;
import static app.lensenhanced.ReviewIcon.Symbol.*;

/** Camera-only launch screen. Its shutter passes a local frame to review, never to an engine. */
@SuppressWarnings("deprecation")
final class LocalCamera extends LinearLayout implements SurfaceHolder.Callback {
    interface Listener { void captured(CameraFrame frame, byte[] data); }
    final ImageButton close, settings, shutter, gallery, flash;
    final Button provider;
    final CodeChip chip;
    final TextView hint;
    final Preview preview;
    private final SearchActivity host;
    private final CodeReader reader;
    private final Listener listener;
    private Camera camera;
    private boolean active, capturing, torch, surfaceReady;
    private int missed;
    private final Runnable poll = () -> requestFrame(false);
    private final Runnable watchdog = this::failed;
    private Appearance colors;
    private static final int MATCH = LayoutParams.MATCH_PARENT, WRAP = LayoutParams.WRAP_CONTENT;

    LocalCamera(SearchActivity activity, CodeReader detector, Listener listener) {
        super(activity);
        host = activity;
        reader = detector;
        this.listener = listener;
        setOrientation(VERTICAL);
        setOnApplyWindowInsetsListener((v, insets) -> {
            setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        boolean shortScreen = getResources().getConfiguration().screenHeightDp < 500;
        LinearLayout top = row(shortScreen ? 48 : 64);
        close = icon(top, "Close camera", 48);
        spacer(top);
        provider = new Button(activity);
        provider.setAllCaps(false);
        provider.setSingleLine(false);
        provider.setMaxLines(1);
        provider.setEllipsize(android.text.TextUtils.TruncateAt.END);
        provider.setTextSize(16);
        provider.setLetterSpacing(0);
        provider.setTypeface(Appearance.MEDIUM);
        provider.setBackgroundTintList(null);
        Appearance.press(provider);
        provider.setMinWidth(dp(138));
        provider.setPadding(dp(16),0,dp(16),0);
        provider.setCompoundDrawablePadding(dp(8));
        top.addView(provider, new LayoutParams(WRAP, dp(48)));
        spacer(top);
        settings = icon(top, "Settings", 48);

        FrameLayout stage = new FrameLayout(activity);
        addView(stage, new LayoutParams(MATCH,0,1));
        stage.setBackgroundColor(Color.BLACK);
        preview = new Preview(activity);
        stage.addView(preview, new FrameLayout.LayoutParams(MATCH,MATCH,Gravity.CENTER));
        preview.getHolder().addCallback(this);
        chip = new CodeChip(activity);
        FrameLayout.LayoutParams result = new FrameLayout.LayoutParams(WRAP,WRAP,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        result.setMargins(dp(14),0,dp(14),dp(12));
        stage.addView(chip, result);

        LinearLayout controls = row(shortScreen ? 74 : 104);
        spacer(controls);
        gallery = icon(controls, "Choose a saved image", 56);
        spacer(controls);
        int diameter = shortScreen ? 66 : 84;
        shutter = icon(controls, "Capture for review", diameter);
        shutter.setFilterTouchesWhenObscured(true);
        spacer(controls);
        flash = icon(controls, "Turn on flash", 56);
        flash.setOnClickListener(v -> flash());
        spacer(controls);
        hint = new TextView(activity);
        hint.setGravity(Gravity.CENTER);
        hint.setTextSize(13);
        hint.setAccessibilityLiveRegion(ACCESSIBILITY_LIVE_REGION_POLITE);
        hint.setPadding(dp(12),0,dp(12),dp(shortScreen ? 3 : 16));
        addView(hint, new LayoutParams(MATCH,WRAP));
        style(activity.appearance());
        controls(false,false);
        hint.setText("Starting camera…");
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    void style(Appearance a) {
        colors = a;
        setBackground(a.cameraBackground());
        hint.setTextColor(a.muted);
        tint(close, CLOSE, a.text, Color.TRANSPARENT);
        tint(settings, SETTINGS, a.text, Color.TRANSPARENT);
        tint(gallery, PHOTO, a.text, a.raised);
        provider.setTextColor(a.onTone);
        provider.setBackground(a.control(a.tone, a.onTone, dp(32), dp(1)));
        chip.style(a);
        GradientDrawable rim = Appearance.round(0, dp(48));
        rim.setStroke(dp(3), a.primary);
        GradientDrawable disk = Appearance.round(a.primary, dp(48));
        LayerDrawable rings = new LayerDrawable(new Drawable[]{rim,disk});
        rings.setLayerInset(1,dp(8),dp(8),dp(8),dp(8));
        shutter.setBackground(Appearance.ripple(rings, a.onPrimary, dp(48)));
        shutter.setImageDrawable(new ReviewIcon(SEARCH, a.onPrimary, dp(32)));
        showLight();
    }
    private void tint(ImageButton button, ReviewIcon.Symbol symbol, int fg, int bg) {
        button.setBackground(bg == Color.TRANSPARENT ? Appearance.ripple(bg, fg, dp(32))
                : colors.control(bg, fg, dp(32), dp(1)));
        button.setImageDrawable(new ReviewIcon(symbol, fg, dp(24)));
    }
    private LinearLayout row(int height) {
        LinearLayout row = new LinearLayout(host);
        row.setGravity(Gravity.CENTER);
        row.setPadding(dp(8),0,dp(8),0);
        addView(row,new LayoutParams(MATCH,dp(height)));
        return row;
    }
    private void spacer(LinearLayout parent) {
        parent.addView(new Space(host), new LayoutParams(0,1,1));
    }
    private ImageButton icon(LinearLayout row, String label, int size) {
        ImageButton view = new ImageButton(host);
        view.setContentDescription(label);
        Appearance.press(view);
        view.setScaleType(ImageView.ScaleType.CENTER);
        row.addView(view,new LayoutParams(dp(size),dp(size)));
        return view;
    }

    void engine(Choice choice, int count) {
        String label = count == 0 ? "Offline" : choice == Choice.ASK ? "Provider" :
                choice == Choice.YANDEX ? "Yandex" : choice == Choice.BING ? "Bing" :
                choice == Choice.TINEYE ? "TinEye" : choice.label;
        boolean canSwitch = count > 1 || choice == Choice.ASK && count > 0;
        provider.setText(label);
        provider.setContentDescription("Search provider, " + label);
        provider.setEnabled(canSwitch);
        provider.setCompoundDrawablesRelative(count == 0 ? null : new ReviewIcon(GLOBE,colors.onTone,dp(20)),
                null,canSwitch ? new ReviewIcon(DOWN,colors.onTone,dp(16)) : null,null);
    }

    static final class Preview extends SurfaceView {
        CameraFrame frame = new CameraFrame(4,3,90);
        Preview(Context c) { super(c); }
        @Override protected void onMeasure(int w, int h) {
            Size actual = frame.fit(MeasureSpec.getSize(w),MeasureSpec.getSize(h));
            setMeasuredDimension(actual.getWidth(),actual.getHeight());
        }
    }

    void activate() {
        active = true;
        if (surfaceReady) start();
    }
    void unavailable(String message) {
        close();
        hint.setText(message);
        shutter.setContentDescription("Retry camera");
        shutter.setEnabled(true);
        shutter.setAlpha(1f);
    }
    void capture() {
        if (camera == null || capturing) return;
        capturing = true;
        removeCallbacks(poll);
        controls(false,false);
        postDelayed(watchdog, 4000);
        requestFrame(true);
    }
    boolean ready() { return camera != null; }

    @Override public void surfaceCreated(SurfaceHolder holder) {
        surfaceReady = true;
        if (active) start();
    }
    @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}
    @Override public void surfaceDestroyed(SurfaceHolder holder) {
        surfaceReady = false;
        release();
    }

    private void start() {
        if (camera != null || !active || !surfaceReady || getVisibility() != VISIBLE) return;
        try {
            Camera.CameraInfo info = new Camera.CameraInfo();
            int id = 0;
            for (; id < Camera.getNumberOfCameras(); id++) {
                Camera.getCameraInfo(id, info);
                if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) break;
            }
            if (id == Camera.getNumberOfCameras()) { failed(); return; }
            camera = Camera.open(id);
            camera.setErrorCallback((err, cam) -> { if (cam == camera) failed(); });
            int degrees = host.getWindowManager().getDefaultDisplay().getRotation() * 90;
            int rotation = (info.orientation - degrees + 360) % 360;
            camera.setDisplayOrientation(rotation);
            Camera.Parameters p = camera.getParameters();
            List<Size> sizes = new ArrayList<>();
            for (Camera.Size s : p.getSupportedPreviewSizes()) sizes.add(new Size(s.width, s.height));
            Size size = CameraFrame.choose(sizes);
            if (size == null) { failed(); return; }
            p.setPreviewSize(size.getWidth(), size.getHeight());
            p.setPreviewFormat(ImageFormat.NV21);
            List<String> modes = p.getSupportedFocusModes();
            if (modes != null && modes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE))
                p.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
            List<String> lights = p.getSupportedFlashModes();
            boolean canLight = lights != null && lights.contains(Camera.Parameters.FLASH_MODE_TORCH)
                    && lights.contains(Camera.Parameters.FLASH_MODE_OFF);
            if (canLight) p.setFlashMode(Camera.Parameters.FLASH_MODE_OFF);
            camera.setParameters(p);
            Camera.Parameters actual = camera.getParameters();
            Camera.Size s = actual.getPreviewSize();
            if (actual.getPreviewFormat() != ImageFormat.NV21) { failed(); return; }
            preview.frame = new CameraFrame(s.width, s.height, rotation);
            preview.requestLayout();
            camera.setPreviewDisplay(preview.getHolder());
            camera.startPreview();
            controls(true, canLight);
            shutter.setContentDescription("Capture for review");
            hint.setText("Capture to review");
            if (reader != null) postDelayed(poll, 300);
        } catch (IOException | RuntimeException e) { failed(); }
    }

    private void controls(boolean enabled, boolean light) {
        shutter.setEnabled(enabled);
        shutter.setAlpha(enabled ? 1f : .55f);
        flash.setEnabled(light);
        flash.setAlpha(light ? 1f : .35f);
    }

    private void flash() {
        if (camera == null || capturing) return;
        try {
            Camera.Parameters p = camera.getParameters();
            p.setFlashMode(torch ? Camera.Parameters.FLASH_MODE_OFF : Camera.Parameters.FLASH_MODE_TORCH);
            camera.setParameters(p);
            torch = !torch;
            showLight();
        } catch (RuntimeException unavailable) {
            hint.setText("Flash unavailable");
        }
    }
    private void showLight() {
        tint(flash, torch ? FLASH : FLASH_OFF, torch ? colors.onPrimary : colors.text,
                torch ? colors.primary : colors.raised);
        flash.setContentDescription(torch ? "Turn off flash" : "Turn on flash");
    }

    private void requestFrame(boolean forCapture) {
        if (camera == null || forCapture != capturing) return;
        try {
            camera.setOneShotPreviewCallback((data, source) -> {
                if (source != camera || !active || forCapture != capturing) return;
                CameraFrame frame = preview.frame;
                if (forCapture) {
                    close();
                    listener.captured(frame, data);
                } else {
                    reader.live(frame, data, text -> {
                        if (source != camera || capturing || !active) return;
                        if (text != null) { missed = 0; chip.result(text); }
                        else if (++missed >= 3) chip.result(null);
                        postDelayed(poll, 450);
                    });
                }
            });
        } catch (RuntimeException error) {
            if (forCapture) failed();
        }
    }
    void close() { active = false; release(); }
    private void release() {
        removeCallbacks(poll);
        removeCallbacks(watchdog);
        Camera old = camera;
        camera = null;
        if (old != null) {
            if (reader != null) reader.stop();
            try { old.setPreviewCallback(null); } catch (RuntimeException ignored) {}
            try { old.stopPreview(); } catch (RuntimeException ignored) {}
            try { old.release(); } catch (RuntimeException ignored) {}
        }
        capturing = false;
        torch = false;
        missed = 0;
        chip.result(null);
        showLight();
        controls(false,false);
    }
    private void failed() { unavailable("Camera unavailable. Tap to retry or choose an image."); }
}
