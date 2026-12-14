/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteApexVaultAndGuardEngine.java
// Java / Android API 26+ / Recalled Message Vault, Force SDR Anti-HDR, Stories/Reels Shelf Hider, Anti-Phishing Punycode Guard & Flip-to-Hide Panic

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;

import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraHookHealth;

public final class FbLiteApexVaultAndGuardEngine {

    private static final String VAULT_PREFS = "kazexor_fblite_msg_vault";
    private static final String KEY_ENTRIES = "vault_entries_v1";
    private static final int MAX_VAULT_ENTRIES = 200;

    private static final String[] SHELF_MARKERS = {
            "create story", "tạo tin", "reels and short videos",
            "thước phim và video ngắn", "stories", "tin của bạn"
    };

    private static final String[] SUSPICIOUS_HOST_PATTERNS = {
            "faceb00k", "fb-security", "meta-verify", "verify-facebook",
            "account-confirm", "free-gift", "claim-prize", "login-fb"
    };

    private static SensorManager activeSensorManager;
    private static SensorEventListener activeFlipListener;

    private FbLiteApexVaultAndGuardEngine() {}

    public static void captureVisibleMessages(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.RECALLED_MESSAGE_VAULT)) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;

        List<String> captured = new ArrayList<>();
        collectMessageCandidates((ViewGroup) decor, captured, 0);
        if (!captured.isEmpty()) {
            appendVaultEntries(activity, captured);
            AuroraHookHealth.recordHookHit("fblite.recalled_vault");
        }
    }

    private static void collectMessageCandidates(ViewGroup vg, List<String> out, int depth) {
        if (vg == null || depth > 14 || out.size() >= 12) return;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c == null || c.getVisibility() != View.VISIBLE) continue;
            if (c instanceof TextView) {
                CharSequence cs = ((TextView) c).getText();
                if (cs != null) {
                    String s = cs.toString().trim();
                    if (s.length() >= 4 && s.length() <= 400 && !s.startsWith("X0R")) {
                        out.add(s);
                    }
                }
            } else if (c instanceof ViewGroup) {
                collectMessageCandidates((ViewGroup) c, out, depth + 1);
            }
        }
    }

    private static void appendVaultEntries(Context ctx, List<String> messages) {
        try {
            SharedPreferences sp = ctx.getSharedPreferences(VAULT_PREFS, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString(KEY_ENTRIES, "[]"));
            List<String> list = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                list.add(arr.optString(i, ""));
            }
            String ts = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
            boolean changed = false;
            for (String msg : messages) {
                boolean dup = false;
                int checkFrom = Math.max(0, list.size() - 25);
                for (int i = checkFrom; i < list.size(); i++) {
                    if (list.get(i).endsWith("] " + msg)) {
                        dup = true;
                        break;
                    }
                }
                if (!dup) {
                    list.add("[" + ts + "] " + msg);
                    changed = true;
                }
            }
            if (!changed) return;
            while (list.size() > MAX_VAULT_ENTRIES) {
                list.remove(0);
            }
            JSONArray out = new JSONArray();
            for (String s : list) out.put(s);
            sp.edit().putString(KEY_ENTRIES, out.toString()).apply();
        } catch (Throwable ignored) {
        }
    }

    public static void showVaultDialog(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final boolean vi = FbLiteSettings.isVietnamese();
        StringBuilder sb = new StringBuilder();
        try {
            SharedPreferences sp = activity.getSharedPreferences(VAULT_PREFS, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(sp.getString(KEY_ENTRIES, "[]"));
            if (arr.length() == 0) {
                sb.append(vi ? "(Chưa có tin nhắn nào được lưu trong kho cục bộ)" : "(No messages captured in local vault yet)");
            } else {
                for (int i = arr.length() - 1; i >= Math.max(0, arr.length() - 60); i--) {
                    sb.append("• ").append(arr.optString(i, "")).append("\n\n");
                }
            }
        } catch (Throwable ignored) {
        }
        AuroraComponents.showGlassMessageModal(
                activity,
                FbLiteSettingsDialog.brandSpec(activity),
                vi ? "Kho Tin Nhắn Chống Thu Hồi" : "Recalled Message Vault",
                vi ? "Bộ đệm vòng cục bộ offline (tối đa 200 tin)" : "Offline local ring buffer (up to 200 entries)",
                sb.toString(),
                false,
                "OK", null,
                vi ? "Xóa kho" : "Clear Vault",
                () -> {
                    try {
                        activity.getSharedPreferences(VAULT_PREFS, Context.MODE_PRIVATE)
                                .edit().remove(KEY_ENTRIES).apply();
                        Toast.makeText(activity, vi ? "Đã xóa sạch kho tin!" : "Vault cleared!", Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {
                    }
                },
                null, null
        );
    }

    public static void applyForceSdrAntiHdr(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.FORCE_SDR_ANTI_HDR)) return;
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                w.setColorMode(ActivityInfo.COLOR_MODE_DEFAULT);
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp != null && lp.screenBrightness > 0.90f) {
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                w.setAttributes(lp);
            }
            AuroraHookHealth.recordHookHit("fblite.force_sdr");
        } catch (Throwable ignored) {
        }
    }

    public static void hideStoriesAndReelsShelves(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.STORIES_REELS_SHELF_HIDER)) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        scanShelves((ViewGroup) decor, 0);
    }

    private static void scanShelves(ViewGroup vg, int depth) {
        if (vg == null || depth > 12) return;
        int count = vg.getChildCount();
        for (int i = 0; i < count; i++) {
            View c = vg.getChildAt(i);
            if (c == null || c.getVisibility() == View.GONE) continue;
            if (c instanceof TextView) {
                CharSequence txt = ((TextView) c).getText();
                if (txt != null && txt.length() > 0 && txt.length() <= 60) {
                    String lower = txt.toString().toLowerCase(Locale.ROOT).trim();
                    for (String m : SHELF_MARKERS) {
                        if (lower.equals(m)) {
                            View target = (c.getParent() instanceof ViewGroup && ((ViewGroup) c.getParent()).getChildCount() <= 8)
                                    ? (View) c.getParent()
                                    : c;
                            target.setVisibility(View.GONE);
                            AuroraHookHealth.recordHookHit("fblite.shelf_hider");
                            break;
                        }
                    }
                }
            } else if (c instanceof ViewGroup) {
                scanShelves((ViewGroup) c, depth + 1);
            }
        }
    }

    public static String analyzeUrlRisk(String url) {
        if (url == null || url.trim().isEmpty()) return null;
        String host = extractHost(url);
        if (host == null || host.isEmpty()) return null;
        String lowerHost = host.toLowerCase(Locale.US);
        if (lowerHost.contains("xn--")) {
            return "Punycode / IDN homograph domain (" + host + ")";
        }
        for (String bad : SUSPICIOUS_HOST_PATTERNS) {
            if (lowerHost.contains(bad)) {
                return "Suspicious lookalike domain (" + host + ")";
            }
        }
        return null;
    }

    private static String extractHost(String url) {
        try {
            Uri u = Uri.parse(url);
            if (u != null && u.getHost() != null) return u.getHost();
        } catch (Throwable ignored) {
        }
        int schemeIdx = url.indexOf("://");
        int start = schemeIdx >= 0 ? schemeIdx + 3 : 0;
        int end = url.length();
        for (int i = start; i < url.length(); i++) {
            char ch = url.charAt(i);
            if (ch == '/' || ch == '?' || ch == '#' || ch == ':') {
                end = i;
                break;
            }
        }
        return start < end ? url.substring(start, end) : null;
    }

    public static void registerFlipSensor(Activity activity) {
        unregisterFlipSensor();
        if (activity == null || activity.isFinishing()) return;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.FLIP_TO_HIDE_PANIC)) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            SensorEventListener listener = new SensorEventListener() {
                private int faceDownSamples = 0;

                @Override
                public void onSensorChanged(SensorEvent event) {
                    if (event == null || event.values == null || event.values.length < 3) return;
                    float z = event.values[2];
                    if (z < -8.2f) {
                        faceDownSamples++;
                        if (faceDownSamples >= 2) {
                            faceDownSamples = 0;
                            Activity act = ref.get();
                            if (act != null && !act.isFinishing()) {
                                FbLiteAppLock.lockSession();
                                act.moveTaskToBack(true);
                                AuroraHookHealth.recordHookHit("fblite.flip_panic");
                            }
                        }
                    } else {
                        faceDownSamples = 0;
                    }
                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_NORMAL);
            activeSensorManager = sm;
            activeFlipListener = listener;
        } catch (Throwable ignored) {
        }
    }

    public static void unregisterFlipSensor() {
        try {
            if (activeSensorManager != null && activeFlipListener != null) {
                activeSensorManager.unregisterListener(activeFlipListener);
            }
        } catch (Throwable ignored) {
        } finally {
            activeSensorManager = null;
            activeFlipListener = null;
        }
    }
}
