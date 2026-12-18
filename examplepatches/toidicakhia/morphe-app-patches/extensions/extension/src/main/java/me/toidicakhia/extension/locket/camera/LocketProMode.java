package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.hardware.camera2.CaptureRequest;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Adds a "Pro" pill button on the camera preview that opens an interactive
 * Pro Mode control panel (EV Exposure, Focus distance, ISO, Shutter Speed,
 * White Balance) backed by CameraX CameraControl / Camera2CaptureRequestOptions.
 */
@SuppressWarnings("unused")
public final class LocketProMode {
    private static final String TAG = "LocketProMode";
    private static final String BUTTON_TAG = "locket_pro_mode_button";
    private static final String PANEL_TAG = "locket_pro_mode_panel";

    private static volatile int evIndex = 0;
    private static volatile int focusPct = -1; // -1 = Auto
    private static volatile int isoIndex = 0;  // 0 = Auto
    private static volatile int shutterIndex = 0; // 0 = Auto
    private static volatile int wbIndex = 0;   // 0 = Auto

    private static final int[] ISO_VALUES = {0, 100, 200, 400, 800, 1600, 3200};
    private static final String[] ISO_LABELS = {"Auto", "100", "200", "400", "800", "1600", "3200"};
    private static final long[] SHUTTER_NS = {0L, 1_000_000L, 2_000_000L, 4_000_000L, 8_333_333L, 16_666_666L, 33_333_333L};
    private static final String[] SHUTTER_LABELS = {"Auto", "1/1000", "1/500", "1/250", "1/120", "1/60", "1/30"};
    private static final int[] WB_MODES = {
            CaptureRequest.CONTROL_AWB_MODE_AUTO,
            CaptureRequest.CONTROL_AWB_MODE_DAYLIGHT,
            CaptureRequest.CONTROL_AWB_MODE_CLOUDY_DAYLIGHT,
            CaptureRequest.CONTROL_AWB_MODE_INCANDESCENT,
            CaptureRequest.CONTROL_AWB_MODE_FLUORESCENT
    };
    private static final String[] WB_LABELS = {"Auto", "Day", "Cloud", "Tung", "Fluor"};

    private LocketProMode() {
    }

    public static void install(Activity activity) {
        if (activity == null || !LocketSettings.isProModePatchApplied()) {
            return;
        }
        android.view.Window window = activity.getWindow();
        if (window == null) return;
        android.view.View decorView = window.getDecorView();
        if (!(decorView instanceof FrameLayout)) return;
        FrameLayout decor = (FrameLayout) decorView;
        decor.post(() -> {
            if (decor.findViewWithTag(BUTTON_TAG) == null) {
                TextView btn = createProButton(activity, decor);
                float d = activity.getResources().getDisplayMetrics().density;
                int size = Math.round(48f * d);
                decor.addView(btn, new FrameLayout.LayoutParams(size, size, Gravity.LEFT | Gravity.TOP));
            }
            syncVisibility(decor);
            decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> syncVisibility(decor));
        });
    }

    private static void syncVisibility(ViewGroup decor) {
        View btn = decor.findViewWithTag(BUTTON_TAG);
        if (btn == null) return;
        Rect preview = findPreviewRect(decor, btn);
        boolean show = LocketSettings.isProModeActive()
                && preview != null
                && LocketCameraControls.isControlsVisible();
        btn.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show && btn.getLayoutParams() instanceof FrameLayout.LayoutParams) {
            float d = btn.getResources().getDisplayMetrics().density;
            int inset = Math.round((24f - (48f - 34f) / 2f) * d);
            int size = Math.round(48f * d);
            int[] loc = new int[2];
            decor.getLocationInWindow(loc);
            int left = preview.left - loc[0] + inset;
            // Sit cleanly below the top-left Flash button.
            int top = preview.top - loc[1] + inset + Math.round((48f + 8f) * d);
            FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) btn.getLayoutParams();
            if (p.leftMargin != left || p.topMargin != top || p.width != size) {
                p.gravity = Gravity.LEFT | Gravity.TOP;
                p.width = size;
                p.height = size;
                p.setMargins(left, top, 0, 0);
                btn.setLayoutParams(p);
            }
        }
        if (!show) {
            View panel = decor.findViewWithTag(PANEL_TAG);
            if (panel != null) panel.setVisibility(View.GONE);
        }
    }

    private static TextView createProButton(Activity activity, ViewGroup decor) {
        TextView btn = new TextView(activity);
        btn.setTag(BUTTON_TAG);
        btn.setText("PRO");
        btn.setTextSize(10.5f);
        btn.setTextColor(Color.WHITE);
        btn.setGravity(Gravity.CENTER);
        btn.setClickable(true);
        btn.setFocusable(true);
        float d = activity.getResources().getDisplayMetrics().density;
        int inset = Math.round((48f - 34f) * d / 2f);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(0x33000000);
        GradientDrawable mask = new GradientDrawable();
        mask.setShape(GradientDrawable.OVAL);
        mask.setColor(Color.WHITE);
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(0x1FFFFFFF),
                new InsetDrawable(circle, inset, inset, inset, inset),
                new InsetDrawable(mask, inset, inset, inset, inset)));
        btn.setOnClickListener(v -> togglePanel(activity, decor));
        return btn;
    }

    private static void togglePanel(Activity activity, ViewGroup decor) {
        View existing = decor.findViewWithTag(PANEL_TAG);
        if (existing != null) {
            existing.setVisibility(existing.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
            return;
        }
        float d = activity.getResources().getDisplayMetrics().density;
        LinearLayout panel = new LinearLayout(activity);
        panel.setTag(PANEL_TAG);
        panel.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(12 * d);
        panel.setPadding(pad, pad, pad, pad);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD9121212);
        bg.setCornerRadius(16 * d);
        bg.setStroke(Math.max(1, Math.round(d)), 0x33FFFFFF);
        panel.setBackground(bg);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(activity);
        title.setText("Pro Mode");
        title.setTextColor(0xFFFFC700);
        title.setTextSize(13f);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView resetBtn = new TextView(activity);
        resetBtn.setText("Reset");
        resetBtn.setTextColor(Color.WHITE);
        resetBtn.setTextSize(12f);
        resetBtn.setPadding(pad, 4, pad, 4);
        TextView closeBtn = new TextView(activity);
        closeBtn.setText("✕");
        closeBtn.setTextColor(0xCCFFFFFF);
        closeBtn.setTextSize(14f);
        closeBtn.setPadding(pad, 4, 4, 4);
        closeBtn.setOnClickListener(v -> panel.setVisibility(View.GONE));
        header.addView(title);
        header.addView(resetBtn);
        header.addView(closeBtn);
        panel.addView(header);

        // EV slider (-6 .. +6)
        TextView evLabel = label(activity, "EV: " + evIndex);
        SeekBar evBar = new SeekBar(activity);
        evBar.setMax(12);
        evBar.setProgress(evIndex + 6);
        evBar.setOnSeekBarChangeListener(simpleSeek(p -> {
            evIndex = p - 6;
            evLabel.setText("EV: " + (evIndex > 0 ? "+" + evIndex : String.valueOf(evIndex)));
            applyExposure(evIndex);
        }));
        panel.addView(evLabel);
        panel.addView(evBar);

        // Focus slider (0 = Auto, 1..100 = Manual)
        TextView focusLabel = label(activity, focusPct < 0 ? "Focus: Auto" : "Focus: " + focusPct + "%");
        SeekBar focusBar = new SeekBar(activity);
        focusBar.setMax(100);
        focusBar.setProgress(Math.max(0, focusPct));
        focusBar.setOnSeekBarChangeListener(simpleSeek(p -> {
            focusPct = p == 0 ? -1 : p;
            focusLabel.setText(focusPct < 0 ? "Focus: Auto" : "Focus: " + focusPct + "%");
            applyCamera2Options();
        }));
        panel.addView(focusLabel);
        panel.addView(focusBar);

        // ISO / Shutter / WB cycle pills
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        TextView isoBtn = pillOption(activity, "ISO: " + ISO_LABELS[isoIndex]);
        isoBtn.setOnClickListener(v -> {
            isoIndex = (isoIndex + 1) % ISO_VALUES.length;
            isoBtn.setText("ISO: " + ISO_LABELS[isoIndex]);
            applyCamera2Options();
        });
        TextView shutterBtn = pillOption(activity, "S: " + SHUTTER_LABELS[shutterIndex]);
        shutterBtn.setOnClickListener(v -> {
            shutterIndex = (shutterIndex + 1) % SHUTTER_NS.length;
            shutterBtn.setText("S: " + SHUTTER_LABELS[shutterIndex]);
            applyCamera2Options();
        });
        TextView wbBtn = pillOption(activity, "WB: " + WB_LABELS[wbIndex]);
        wbBtn.setOnClickListener(v -> {
            wbIndex = (wbIndex + 1) % WB_MODES.length;
            wbBtn.setText("WB: " + WB_LABELS[wbIndex]);
            applyCamera2Options();
        });
        row.addView(isoBtn);
        row.addView(shutterBtn);
        row.addView(wbBtn);
        panel.addView(row);

        resetBtn.setOnClickListener(v -> {
            evIndex = 0;
            focusPct = -1;
            isoIndex = 0;
            shutterIndex = 0;
            wbIndex = 0;
            evBar.setProgress(6);
            focusBar.setProgress(0);
            evLabel.setText("EV: 0");
            focusLabel.setText("Focus: Auto");
            isoBtn.setText("ISO: Auto");
            shutterBtn.setText("S: Auto");
            wbBtn.setText("WB: Auto");
            applyExposure(0);
            applyCamera2Options();
        });

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                Math.round(280 * d), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        lp.topMargin = Math.round(90 * d);
        decor.addView(panel, lp);
    }

    private static TextView label(Activity a, String text) {
        TextView tv = new TextView(a);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(11.5f);
        return tv;
    }

    private static TextView pillOption(Activity a, String text) {
        TextView tv = new TextView(a);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(11f);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(10, 8, 10, 8);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(4, 8, 4, 0);
        tv.setLayoutParams(lp);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0x33FFFFFF);
        gd.setCornerRadius(12f);
        tv.setBackground(gd);
        return tv;
    }

    private interface IntConsumer { void accept(int v); }

    private static SeekBar.OnSeekBarChangeListener simpleSeek(IntConsumer onChanged) {
        return new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (fromUser) onChanged.accept(p);
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        };
    }

    private static void applyExposure(int index) {
        Object ctrl = findCameraControl();
        if (ctrl == null) {
            LocketLogger.d(TAG, "EV=" + index + " (no active CameraControl yet)");
            return;
        }
        try {
            Method m;
            try {
                m = ctrl.getClass().getMethod("k", int.class);
            } catch (NoSuchMethodException ignored) {
                m = ctrl.getClass().getMethod("setExposureCompensationIndex", int.class);
            }
            m.invoke(ctrl, index);
            LocketLogger.d(TAG, "Applied EV index " + index);
        } catch (Throwable t) {
            LocketLogger.d(TAG, "EV invoke skipped: " + t.getMessage());
        }
    }

    private static void applyCamera2Options() {
        Object ctrl = findCameraControl();
        if (ctrl == null) {
            LocketLogger.d(TAG, "Camera2 options queued (no active CameraControl yet)");
            return;
        }
        try {
            // 2.5.2 layout: s02.k -> zw1; zw1.a -> ax1; zw1.d -> v4g.
            Object zw1 = ctrl.getClass().getField("k").get(ctrl);
            if (zw1 == null) {
                return;
            }
            Object ax1 = zw1.getClass().getField("a").get(zw1);
            Object v4g = zw1.getClass().getField("d").get(zw1);
            if (ax1 == null) {
                return;
            }
            Object rnd = ax1.getClass().getField("c").get(ax1);
            // ax1.c is a rnd union; its "b" field holds the live wca
            // CaptureRequestOptions (w=put, x=remove). "a" is the byte
            // discriminator, not the options holder.
            Object wca = rnd != null ? rnd.getClass().getField("b").get(rnd) : null;
            if (wca == null) {
                return;
            }
            ClassLoader cl = ctrl.getClass().getClassLoader();
            Class<?> optionClass = Class.forName("c41", false, cl);
            java.lang.reflect.Constructor<?> optCtor = optionClass.getConstructor(
                    String.class, Class.class, Object.class);
            Method putOpt = wca.getClass().getMethod("w", optionClass, Object.class);
            Method remOpt = wca.getClass().getMethod("x", optionClass);

            if (focusPct >= 0) {
                putCaptureOption(optCtor, putOpt, wca, CaptureRequest.CONTROL_AF_MODE,
                        CaptureRequest.CONTROL_AF_MODE_OFF);
                putCaptureOption(optCtor, putOpt, wca, CaptureRequest.LENS_FOCUS_DISTANCE,
                        focusPct / 10f);
            } else {
                removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.CONTROL_AF_MODE);
                removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.LENS_FOCUS_DISTANCE);
            }

            boolean manualAe = isoIndex > 0 || shutterIndex > 0;
            if (manualAe) {
                putCaptureOption(optCtor, putOpt, wca, CaptureRequest.CONTROL_AE_MODE,
                        CaptureRequest.CONTROL_AE_MODE_OFF);
                if (isoIndex > 0) {
                    putCaptureOption(optCtor, putOpt, wca, CaptureRequest.SENSOR_SENSITIVITY,
                            ISO_VALUES[isoIndex]);
                } else {
                    removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.SENSOR_SENSITIVITY);
                }
                if (shutterIndex > 0) {
                    putCaptureOption(optCtor, putOpt, wca, CaptureRequest.SENSOR_EXPOSURE_TIME,
                            SHUTTER_NS[shutterIndex]);
                } else {
                    removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.SENSOR_EXPOSURE_TIME);
                }
            } else {
                removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.CONTROL_AE_MODE);
                removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.SENSOR_SENSITIVITY);
                removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.SENSOR_EXPOSURE_TIME);
            }

            if (wbIndex > 0) {
                putCaptureOption(optCtor, putOpt, wca, CaptureRequest.CONTROL_AWB_MODE,
                        WB_MODES[wbIndex]);
            } else {
                removeCaptureOption(optCtor, remOpt, wca, CaptureRequest.CONTROL_AWB_MODE);
            }

            if (v4g != null) {
                Class<?> v4gClass = Class.forName("v4g", false, cl);
                Method applyMethod = ax1.getClass().getMethod("a", v4gClass, boolean.class);
                applyMethod.invoke(ax1, v4g, true);
            }
            LocketLogger.d(TAG, "Applied Camera2 Pro Mode: focus=" + focusPct
                    + "% iso=" + ISO_VALUES[isoIndex]
                    + " shutterNs=" + SHUTTER_NS[shutterIndex] + " wb=" + WB_LABELS[wbIndex]);
        } catch (Throwable t) {
            LocketLogger.d(TAG, "Camera2 options skipped: " + t.getMessage());
        }
    }

    private static void putCaptureOption(java.lang.reflect.Constructor<?> optCtor,
                                         Method putOpt, Object wca,
                                         CaptureRequest.Key<?> key, Object value) throws Exception {
        Object opt = optCtor.newInstance("camera2.captureRequest.option." + key.getName(),
                Object.class, key);
        putOpt.invoke(wca, opt, value);
    }

    private static void removeCaptureOption(java.lang.reflect.Constructor<?> optCtor,
                                            Method remOpt, Object wca,
                                            CaptureRequest.Key<?> key) throws Exception {
        Object opt = optCtor.newInstance("camera2.captureRequest.option." + key.getName(),
                Object.class, key);
        remOpt.invoke(wca, opt);
    }

    private static Object findCameraControl() {
        return LocketCameraZoom.currentControllerInstance(LocketCameraControls.isFrontFacing());
    }

    private static Rect findPreviewRect(ViewGroup decor, View skip) {
        View host = LocketCameraControls.findPreviewHost(decor);
        if (host != null && host != skip && host.getWidth() > 0 && host.getHeight() > 0) {
            Rect r = new Rect();
            if (host.getGlobalVisibleRect(r)) return r;
        }
        return null;
    }
}
