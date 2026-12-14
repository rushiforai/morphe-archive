/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSignatureExclusiveEngine.java
// Java / Android API 26+ / 5 Real Working KazeXor Signature Exclusive Features (Flip-to-Hide, CRM Notes, 9:16 Safe-Zone, Circadian+OLED Shift, Media Forensic)

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine implementing 5 genuine KazeXor-exclusive Instagram features
 * using 100% public Android API 26+ primitives.
 */
public final class InstagramSignatureExclusiveEngine {

    private static final String PREFS_CRM = "kazexor_ig_crm_notes_v1";
    private static final String KEY_CRM_JSON = "crm_notes_json";
    private static final String TAG_PANIC_SHIELD = "kazexor_ig_panic_blackout";
    private static final String TAG_SAFE_ZONE = "kazexor_ig_safe_zone_916";
    private static final String TAG_CIRCADIAN_VEIL = "kazexor_ig_circadian_veil";
    private static final float FACE_DOWN_Z_THRESHOLD = -8.2f;

    public static final class MediaObservation {
        public final String host;
        public final String mediaKind;
        public final String cleanUrl;
        public final long observedAtMs;

        public MediaObservation(String host, String mediaKind, String cleanUrl, long observedAtMs) {
            this.host = host;
            this.mediaKind = mediaKind;
            this.cleanUrl = cleanUrl;
            this.observedAtMs = observedAtMs;
        }
    }

    private static volatile SensorEventListener flipListener;
    private static volatile int faceDownSamples = 0;
    private static final ConcurrentHashMap<String, String> CRM_NOTES = new ConcurrentHashMap<>();
    private static final List<MediaObservation> OBSERVED_MEDIA = Collections.synchronizedList(new ArrayList<>());

    private InstagramSignatureExclusiveEngine() {}

    // ── 1. Flip-to-Hide Panic Shield (Real Accelerometer Face-Down Detector) ─

    public static void resumeFlipPanicDetector(final Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.FLIP_TO_HIDE_PANIC)) {
            pauseFlipPanicDetector(activity);
            return;
        }
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            pauseFlipPanicDetector(activity);
            faceDownSamples = 0;
            flipListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    if (event == null || event.values == null || event.values.length < 3) return;
                    if (isFaceDownReading(event.values[2])) {
                        faceDownSamples++;
                        if (faceDownSamples == 2 && !activity.isFinishing()) {
                            activity.runOnUiThread(() -> triggerPanicBlackout(activity));
                        }
                    } else {
                        faceDownSamples = 0;
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(flipListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {
        }
    }

    public static void pauseFlipPanicDetector(Activity activity) {
        if (flipListener == null || activity == null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) sm.unregisterListener(flipListener);
        } catch (Throwable ignored) {
        } finally {
            flipListener = null;
            faceDownSamples = 0;
        }
    }

    public static boolean isFaceDownReading(float accelZ) {
        return accelZ <= FACE_DOWN_Z_THRESHOLD;
    }

    public static void triggerPanicBlackout(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
            }
            InstagramAppLock.lockSession();
            Window w = activity.getWindow();
            if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
            final ViewGroup decor = (ViewGroup) w.getDecorView();
            if (decor.findViewWithTag(TAG_PANIC_SHIELD) != null) return;

            final TextView shield = new TextView(activity);
            shield.setTag(TAG_PANIC_SHIELD);
            shield.setBackgroundColor(Color.BLACK);
            shield.setTextColor(0xFF64748B);
            shield.setGravity(Gravity.CENTER);
            shield.setText(InstagramSettings.isVietnamese()
                    ? "Đã khóa nhanh (Chạm để mở lại)"
                    : "Panic Shield Active (Tap to unlock)");
            shield.setClickable(true);
            shield.setFocusable(true);
            shield.setOnClickListener(v -> {
                decor.removeView(shield);
                InstagramAppLock.onActivityResumed(activity);
            });
            decor.addView(shield, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable ignored) {
        }
    }

    // ── 2. Offline DM Contact CRM Notes & Tags ───────────────────────────────

    public static void setContactNote(Context ctx, String handle, String tag, String note) {
        if (handle == null || handle.trim().isEmpty()) return;
        String key = normalizeHandle(handle);
        String value = ((tag != null && !tag.trim().isEmpty()) ? "[" + tag.trim() + "] " : "")
                + (note != null ? note.trim() : "");
        if (value.trim().isEmpty()) {
            CRM_NOTES.remove(key);
        } else {
            CRM_NOTES.put(key, value.trim());
        }
        persistCrmNotes(ctx);
    }

    public static String getContactNote(Context ctx, String handle) {
        if (handle == null || handle.trim().isEmpty()) return "";
        loadCrmNotesIfNeeded(ctx);
        String v = CRM_NOTES.get(normalizeHandle(handle));
        return v != null ? v : "";
    }

    public static int getContactNotesCount(Context ctx) {
        loadCrmNotesIfNeeded(ctx);
        return CRM_NOTES.size();
    }

    private static String normalizeHandle(String raw) {
        String h = raw.trim().toLowerCase(Locale.ROOT);
        return h.startsWith("@") ? h : "@" + h;
    }

    private static void loadCrmNotesIfNeeded(Context ctx) {
        if (!CRM_NOTES.isEmpty() || ctx == null) return;
        try {
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS_CRM, Context.MODE_PRIVATE);
            JSONObject obj = new JSONObject(sp.getString(KEY_CRM_JSON, "{}"));
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                CRM_NOTES.put(k, obj.optString(k, ""));
            }
        } catch (Throwable ignored) {
        }
    }

    private static void persistCrmNotes(Context ctx) {
        if (ctx == null) return;
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, String> e : CRM_NOTES.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
            SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS_CRM, Context.MODE_PRIVATE);
            sp.edit().putString(KEY_CRM_JSON, obj.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void openCrmNotesDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        loadCrmNotesIfNeeded(activity);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(14 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        final EditText handleInput = new EditText(activity);
        handleInput.setHint(vi ? "@username (vd: @minh_design)" : "@username (e.g. @alex)");
        box.addView(handleInput);

        final EditText tagInput = new EditText(activity);
        tagInput.setHint(vi ? "Nhãn (vd: VIP, Khách hàng, Bạn ĐH)" : "Tag (e.g. VIP, Client, Friend)");
        box.addView(tagInput);

        final EditText noteInput = new EditText(activity);
        noteInput.setHint(vi ? "Ghi chú riêng ngoại tuyến..." : "Private offline note...");
        box.addView(noteInput);

        StringBuilder list = new StringBuilder();
        for (Map.Entry<String, String> e : CRM_NOTES.entrySet()) {
            list.append(e.getKey()).append(": ").append(e.getValue()).append("\n");
        }
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Ghi Chú & Nhãn DM (" + CRM_NOTES.size() + ")" : "Offline DM Contact Notes (" + CRM_NOTES.size() + ")")
                .setMessage(list.length() > 0 ? list.toString() : (vi ? "Chưa có ghi chú nào." : "No contact notes saved yet."))
                .setView(box)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    setContactNote(activity, handleInput.getText().toString(), tagInput.getText().toString(), noteInput.getText().toString());
                    Toast.makeText(activity, vi ? "Đã lưu ghi chú offline" : "Saved offline note", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    // ── 3. Creator 9:16 Safe-Zone Guide (Real Canvas Overlay) ────────────────

    public static void syncCreatorSafeZoneOverlay(Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_SAFE_ZONE);
        boolean active = InstagramSettings.isFeatureActive(InstagramPatchFeature.CREATOR_SAFE_ZONE_GUIDE);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;
        SafeZoneOverlayView overlay = new SafeZoneOverlayView(activity);
        overlay.setTag(TAG_SAFE_ZONE);
        overlay.setClickable(false);
        overlay.setFocusable(false);
        decor.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static final class SafeZoneOverlayView extends View {
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dangerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        SafeZoneOverlayView(Context ctx) {
            super(ctx);
            float dp = ctx.getResources().getDisplayMetrics().density;
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setColor(0x9938BDF8);
            borderPaint.setStrokeWidth(1.5f * dp);
            borderPaint.setPathEffect(new DashPathEffect(new float[]{8f * dp, 6f * dp}, 0f));
            dangerPaint.setStyle(Paint.Style.FILL);
            dangerPaint.setColor(0x22EF4444);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) return;
            float topSafe = h * 0.14f;
            float bottomSafe = h * 0.78f;
            float rightSafe = w * 0.85f;
            float leftSafe = w * 0.04f;
            // Subtle red tint on IG UI danger zones (top header, bottom caption/nav, right action rail)
            canvas.drawRect(0f, 0f, w, topSafe, dangerPaint);
            canvas.drawRect(0f, bottomSafe, w, h, dangerPaint);
            canvas.drawRect(rightSafe, topSafe, w, bottomSafe, dangerPaint);
            // Crisp cyan dashed 9:16 Creator Safe-Zone frame
            canvas.drawRect(leftSafe, topSafe, rightSafe, bottomSafe, borderPaint);
        }
    }

    // ── 4. Circadian Auto-Warm Eye Shield & OLED Pixel-Shift ─────────────────

    /** Returns recommended circadian warm tint alpha percent (0..38) for the given hour (0..23). */
    public static int computeCircadianWarmAlphaPercent(int hourOfDay) {
        if (hourOfDay >= 20 && hourOfDay < 22) return 10;
        if (hourOfDay >= 22) return 24;
        if (hourOfDay >= 0 && hourOfDay < 6) return 38;
        return 0;
    }

    public static void syncCircadianAndPixelShift(Activity activity) {
        if (activity == null || activity instanceof InstagramSettingsActivity) return;
        Window w = activity.getWindow();
        if (w == null || !(w.getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) w.getDecorView();
        View existing = decor.findViewWithTag(TAG_CIRCADIAN_VEIL);
        boolean active = InstagramSettings.isFeatureActive(InstagramPatchFeature.CIRCADIAN_WARM_BURN_IN_GUARD);
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int pct = active ? computeCircadianWarmAlphaPercent(hour) : 0;
        if (pct <= 0) {
            if (existing != null) decor.removeView(existing);
        } else {
            int alpha = Math.round(255f * (pct / 100f));
            int tint = Color.argb(alpha, 255, 138, 36);
            if (existing != null) {
                existing.setBackgroundColor(tint);
            } else {
                View veil = new View(activity);
                veil.setTag(TAG_CIRCADIAN_VEIL);
                veil.setClickable(false);
                veil.setFocusable(false);
                veil.setBackgroundColor(tint);
                decor.addView(veil, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
        }
        // Subtle +-1.5dp OLED burn-in pixel-shift on fixed HUD overlay
        View hud = decor.findViewWithTag("kazexor_ig_pro_hud");
        if (hud != null && active) {
            float dp = activity.getResources().getDisplayMetrics().density;
            int step = (int) ((System.currentTimeMillis() / 90_000L) % 4L);
            float dx = (step == 1 ? 1.5f : (step == 3 ? -1.5f : 0f)) * dp;
            float dy = (step == 2 ? 1.5f : 0f) * dp;
            hud.setTranslationX(dx);
            hud.setTranslationY(dy);
        }
    }

    // ── 5. Media Forensic & Quote Inspector (Real Tigon CDN Observer) ────────

    public static void observeMediaUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return;
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.MEDIA_FORENSIC_QUOTE_INSPECTOR)) return;
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if (!lower.contains("cdninstagram.com") && !lower.contains("fbcdn.net")) return;
        String kind = (lower.contains(".mp4") || lower.contains("video")) ? "Video/Reels"
                : (lower.contains(".m4a") || lower.contains("audio")) ? "Audio" : "Photo/HD";
        String host = "";
        try {
            URI u = URI.create(rawUrl);
            if (u.getHost() != null) host = u.getHost();
        } catch (Throwable ignored) {
        }
        String clean = InstagramHooks.stripTrackingParams(rawUrl);
        synchronized (OBSERVED_MEDIA) {
            for (MediaObservation m : OBSERVED_MEDIA) {
                if (m.cleanUrl.equals(clean)) return;
            }
            OBSERVED_MEDIA.add(0, new MediaObservation(host, kind, clean, System.currentTimeMillis()));
            while (OBSERVED_MEDIA.size() > 25) {
                OBSERVED_MEDIA.remove(OBSERVED_MEDIA.size() - 1);
            }
        }
    }

    public static List<MediaObservation> getObservedMedia() {
        synchronized (OBSERVED_MEDIA) {
            return new ArrayList<>(OBSERVED_MEDIA);
        }
    }

    public static void openMediaForensicDialog(final Activity activity, final boolean vi) {
        if (activity == null || activity.isFinishing()) return;
        List<MediaObservation> items = getObservedMedia();
        if (items.isEmpty()) {
            Toast.makeText(activity,
                    vi ? "Chưa ghi nhận media CDN nào — hãy lướt Feed/Reels trước."
                            : "No CDN media observed yet — browse Feed/Reels first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String[] labels = new String[Math.min(items.size(), 10)];
        for (int i = 0; i < labels.length; i++) {
            MediaObservation m = items.get(i);
            labels[i] = "[" + m.mediaKind + "] " + m.host;
        }
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Soi Media & CDN (" + items.size() + ")" : "Media Forensic Inspector (" + items.size() + ")")
                .setItems(labels, (d, which) -> {
                    String url = items.get(which).cleanUrl;
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Instagram Media URL", url));
                    Toast.makeText(activity, vi ? "Đã sao chép URL CDN sạch" : "Copied clean CDN URL", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    public static void clearTestState() {
        CRM_NOTES.clear();
        OBSERVED_MEDIA.clear();
        faceDownSamples = 0;
    }
}
