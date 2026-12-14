/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave16Helpers.java
// Java / Android API 26+ / Clean-Room Wave N (217 -> 224 Cross-Platform Flagship Finale)
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * Clean-room runtime engine for KazeXor Messenger Wave N (217 -> 224):
 * - Chrome Custom Tabs link launcher (no AndroidX browser dependency required)
 * - Shoulder-surf contact name masking
 * - One-tap Ghost Eye read-receipt quick toggle
 * - Story auto-loop replay flag
 * - Opt-in Tasker / MacroDroid local automation broadcast bridge
 * - Accelerometer Shake-to-Lock emergency privacy shield
 * - Chat QR / VietQR instant bank/scanner bridge
 * - Disguised direct-chat pinned home-screen shortcut
 */
@SuppressWarnings("unused")
public final class MessengerWave16Helpers {
    public static final String ACTION_TASKER_EVENT = "app.zaxor.messenger.ACTION_AUTOMATION_EVENT";
    private static final String EXTRA_CUSTOM_TABS_SESSION = "android.support.customtabs.extra.SESSION";
    private static final String EXTRA_CUSTOM_TABS_TOOLBAR_COLOR = "android.support.customtabs.extra.TOOLBAR_COLOR";
    private static final float SHAKE_G_THRESHOLD = 2.65f;
    private static final long SHAKE_COOLDOWN_MS = 1800L;

    private static volatile SensorManager activeSensorMgr;
    private static volatile SensorEventListener activeShakeListener;
    private static volatile long lastShakeTriggerMs = 0L;
    private static volatile WeakReference<Activity> shakeHostRef = new WeakReference<>(null);

    private MessengerWave16Helpers() {}

    // ── 1. Chrome Custom Tabs Link Bridge ───────────────────────────────────

    public static boolean openInCustomTab(Context ctx, String rawUrl) {
        if (ctx == null || rawUrl == null || rawUrl.trim().isEmpty()) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_CHROME_CUSTOM_TABS_BRIDGE)) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim()));
            Bundle extras = new Bundle();
            extras.putBinder(EXTRA_CUSTOM_TABS_SESSION, null);
            intent.putExtras(extras);
            intent.putExtra(EXTRA_CUSTOM_TABS_TOOLBAR_COLOR, MessengerWave13Helpers.getCustomAccentColorInt());
            if (!(ctx instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── 2. Shoulder-Surf Contact Name Mask ──────────────────────────────────

    public static String maskContactNameIfEnabled(String originalName) {
        if (originalName == null || originalName.isEmpty()) return originalName;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SHOULDER_SURF_NAME_MASK)) {
            return originalName;
        }
        int hash = Math.abs(originalName.hashCode() % 90) + 10;
        return MessengerI18n.t("Liên hệ #" + hash, "Contact #" + hash);
    }

    // ── 3. One-Tap Ghost Eye Switch ─────────────────────────────────────────

    public static boolean toggleGhostEyeQuick(Context ctx) {
        boolean cur = MessengerSettings.getFeatureEnabled(MessengerPatchFeature.HIDE_READ_RECEIPTS);
        boolean next = !cur;
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_READ_RECEIPTS, next);
        if (ctx != null) {
            Toast.makeText(ctx, next
                    ? MessengerI18n.t("👁 Đã BẬT Đọc trộm (Ẩn Đã xem)", "👁 Ghost Read ON (Hiding Seen)")
                    : MessengerI18n.t("👁 Đã TẮT Đọc trộm (Gửi Đã xem)", "👁 Ghost Read OFF (Sending Seen)"),
                    Toast.LENGTH_SHORT).show();
        }
        return next;
    }

    // ── 4. Story Auto-Loop Replay ───────────────────────────────────────────

    public static boolean isStoryAutoLoopEnabled() {
        return MessengerSettings.isActive(MessengerPatchFeature.X0R_STORY_AUTO_LOOP_REPLAY);
    }

    // ── 5. Tasker & MacroDroid Automation Broadcast Bridge ──────────────────

    public static boolean emitAutomationEvent(Context ctx, String eventType, String tag) {
        if (ctx == null || eventType == null || eventType.isEmpty()) return false;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_TASKER_AUTOMATION_BRIDGE)) return false;
        try {
            Intent b = new Intent(ACTION_TASKER_EVENT);
            b.putExtra("event_type", eventType);
            b.putExtra("tag", tag != null ? tag : "");
            b.putExtra("timestamp_ms", System.currentTimeMillis());
            ctx.sendBroadcast(b);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── 6. Shake-to-Lock Emergency Shield (Accelerometer) ───────────────────

    public static void registerShakeListener(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (activity instanceof MessengerSettingsActivity) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SHAKE_TO_LOCK_SHIELD)) {
            unregisterShakeListener();
            return;
        }
        shakeHostRef = new WeakReference<>(activity);
        if (activeShakeListener != null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            SensorEventListener listener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    if (event == null || event.values == null || event.values.length < 3) return;
                    if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_SHAKE_TO_LOCK_SHIELD)) return;
                    float gX = event.values[0] / SensorManager.GRAVITY_EARTH;
                    float gY = event.values[1] / SensorManager.GRAVITY_EARTH;
                    float gZ = event.values[2] / SensorManager.GRAVITY_EARTH;
                    double gForce = Math.sqrt(gX * gX + gY * gY + gZ * gZ);
                    if (gForce >= SHAKE_G_THRESHOLD) {
                        long now = System.currentTimeMillis();
                        if (now - lastShakeTriggerMs < SHAKE_COOLDOWN_MS) return;
                        lastShakeTriggerMs = now;
                        triggerEmergencyPrivacyLock();
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI);
            activeSensorMgr = sm;
            activeShakeListener = listener;
        } catch (Throwable ignored) {}
    }

    public static void unregisterShakeListener() {
        try {
            if (activeSensorMgr != null && activeShakeListener != null) {
                activeSensorMgr.unregisterListener(activeShakeListener);
            }
        } catch (Throwable ignored) {}
        activeShakeListener = null;
        activeSensorMgr = null;
    }

    private static void triggerEmergencyPrivacyLock() {
        Activity host = shakeHostRef.get();
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        host.runOnUiThread(() -> {
            try {
                MessengerSettings.setFeatureEnabled(MessengerPatchFeature.X0R_PRIVACY_BLUR_MODE, true);
                Toast.makeText(host, MessengerI18n.t(
                        "🛡 Đã kích hoạt khóa mờ khẩn cấp (Lắc tay)!",
                        "🛡 Emergency shake privacy shield activated!"), Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {}
        });
    }

    // ── 7. Chat QR & VietQR Instant Bridge ──────────────────────────────────

    public static boolean isVietQrPayload(String text) {
        if (text == null) return false;
        String clean = text.trim();
        return clean.startsWith("000201") && clean.contains("A000000727");
    }

    public static void launchQrScannerBridge(Activity act) {
        if (act == null || act.isFinishing()) return;
        try {
            Intent pick = new Intent(Intent.ACTION_PICK);
            pick.setType("image/*");
            act.startActivity(Intent.createChooser(pick,
                    MessengerI18n.t("Chọn ảnh mã QR / VietQR để mở nhanh", "Pick QR / VietQR image")));
        } catch (Throwable ignored) {}
    }

    // ── 8. Disguised Direct-Chat Home Shortcut ──────────────────────────────

    public static boolean pinDisguisedChatShortcut(Activity act, String shortcutLabel, String threadId) {
        if (act == null || act.isFinishing()) return false;
        try {
            ShortcutManager sm = act.getSystemService(ShortcutManager.class);
            if (sm == null || !sm.isRequestPinShortcutSupported()) return false;
            String label = (shortcutLabel != null && !shortcutLabel.trim().isEmpty())
                    ? shortcutLabel.trim()
                    : MessengerI18n.t("Ghi chú nhanh", "Quick Notes");
            String id = "x0r_disguised_" + Math.abs((label + "_" + (threadId != null ? threadId : "main")).hashCode());
            Intent launch = act.getPackageManager().getLaunchIntentForPackage(act.getPackageName());
            if (launch == null) {
                launch = new Intent(Intent.ACTION_VIEW, Uri.parse("zaxor-messenger://settings"));
                launch.setPackage(act.getPackageName());
            }
            launch.setAction(Intent.ACTION_VIEW);
            ShortcutInfo pin = new ShortcutInfo.Builder(act, id)
                    .setShortLabel(label)
                    .setLongLabel(label)
                    .setIcon(Icon.createWithResource(act, android.R.drawable.ic_menu_edit))
                    .setIntent(launch)
                    .build();
            sm.requestPinShortcut(pin, null);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
