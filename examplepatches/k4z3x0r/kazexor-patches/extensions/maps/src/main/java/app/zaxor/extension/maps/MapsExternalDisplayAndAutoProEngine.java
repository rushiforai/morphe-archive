/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 100% clean-room KazeXor C5 External Display Turn-by-Turn Bridge,
 * Pokémon GO Auto-Catcher Telemetry Counter Strip, and Android Auto Pro Controller
 * (Any Travel Mode, Always Two-Wheeler, Template-Only Host, Skip Private Car Prompt, Find Hub People).
 */
public final class MapsExternalDisplayAndAutoProEngine {

    public static final String ACTION_C5_TBT_UPDATE = "app.zaxor.maps.C5_TBT_UPDATE";
    private static final String TAG_AUTO_CATCHER_PILL = "zaxor_maps_autocatcher_pill";

    public static final String MODE_DRIVING = "driving";
    public static final String MODE_TWO_WHEELER = "two_wheeler";
    public static final String MODE_WALKING = "walking";
    public static final String MODE_BICYCLING = "bicycling";
    public static final String MODE_TRANSIT = "transit";

    private static final AtomicInteger CATCH_COUNT = new AtomicInteger(0);
    private static final AtomicInteger SPIN_COUNT = new AtomicInteger(0);
    private static volatile int catcherBatteryPct = 100;

    public static final class TurnManeuver {
        public final String direction; // LEFT, RIGHT, STRAIGHT, UTURN, ROUNDABOUT, ARRIVE
        public final String distance;
        public final String street;

        public TurnManeuver(String direction, String distance, String street) {
            this.direction = direction;
            this.distance = distance;
            this.street = street;
        }
    }

    private MapsExternalDisplayAndAutoProEngine() {}

    public static TurnManeuver parseTurnInstruction(String title, String body) {
        String raw = ((title != null ? title : "") + " " + (body != null ? body : "")).trim();
        String low = raw.toLowerCase(Locale.ROOT);
        String dir = "STRAIGHT";
        if (low.contains("u-turn") || low.contains("quay đầu")) dir = "UTURN";
        else if (low.contains("roundabout") || low.contains("vòng xuyến")) dir = "ROUNDABOUT";
        else if (low.contains("left") || low.contains("trái")) dir = "LEFT";
        else if (low.contains("right") || low.contains("phải")) dir = "RIGHT";
        else if (low.contains("arrive") || low.contains("đến nơi")) dir = "ARRIVE";

        String dist = title != null ? title.trim() : "";
        String street = body != null ? body.trim() : "";
        return new TurnManeuver(dir, dist, street);
    }

    public static void broadcastC5TbtUpdate(Context ctx, String title, String body, String eta) {
        if (ctx == null || !ZaxorMapsPrefs.c5AndAutoCatcherPatched() || !ZaxorMapsPrefs.C5_TBT_BRIDGE) return;
        try {
            TurnManeuver m = parseTurnInstruction(title, body);
            Intent intent = new Intent(ACTION_C5_TBT_UPDATE);
            intent.putExtra("maneuver", m.direction);
            intent.putExtra("distance", m.distance);
            intent.putExtra("street", m.street);
            intent.putExtra("eta", eta != null ? eta : "");
            intent.putExtra("timestamp_ms", System.currentTimeMillis());
            ctx.sendBroadcast(intent);
            ZaxorMapsPrefs.recordHit("c5.tbt_broadcast");
        } catch (Throwable ignored) {}
    }

    /**
     * Observes live Google Maps ongoing navigation notifications via {@link MapsLiveUpdateControl}
     * and dispatches real-time Turn-by-Turn maneuvers to C5 / external motorcycle HUD companions.
     */
    public static void observeNavigationNotification(Notification notification) {
        if (notification == null || ZaxorMapsPrefs.isMasterPaused()) return;
        if (!ZaxorMapsPrefs.c5AndAutoCatcherPatched() || !ZaxorMapsPrefs.C5_TBT_BRIDGE) return;
        Context ctx = ZaxorMapsPrefs.getAppContext();
        if (ctx == null) return;
        Bundle extras = notification.extras;
        if (extras == null) return;
        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence subCs = extras.getCharSequence(Notification.EXTRA_SUB_TEXT);
        String title = titleCs != null ? titleCs.toString().trim() : "";
        String text = textCs != null ? textCs.toString().trim() : "";
        String eta = subCs != null ? subCs.toString().trim() : "";
        if (!title.isEmpty() || !text.isEmpty()) {
            broadcastC5TbtUpdate(ctx, title, text, eta);
        }
    }

    public static String resolveAndroidAutoTravelMode(String requestedMode) {
        if (ZaxorMapsPrefs.androidAutoProPatched() && ZaxorMapsPrefs.AA_ALWAYS_TWO_WHEELER) {
            return MODE_TWO_WHEELER;
        }
        if (requestedMode == null || requestedMode.trim().isEmpty()) return MODE_DRIVING;
        if (ZaxorMapsPrefs.androidAutoProPatched() && ZaxorMapsPrefs.AA_ALLOW_ANY_TRAVEL_MODE) {
            return requestedMode.trim().toLowerCase(Locale.ROOT);
        }
        return MODE_DRIVING;
    }

    public static boolean shouldSkipPrivateCarConnection() {
        return ZaxorMapsPrefs.androidAutoProPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && ZaxorMapsPrefs.AA_SKIP_PRIVATE_CONNECTION;
    }

    public static void recordAutoCatch() {
        CATCH_COUNT.incrementAndGet();
    }

    public static void recordAutoSpin() {
        SPIN_COUNT.incrementAndGet();
    }

    public static void resetAutoCatcherStats() {
        CATCH_COUNT.set(0);
        SPIN_COUNT.set(0);
    }

    public static String formatAutoCatcherBadge() {
        return String.format(Locale.US, "⚡Catch:%d • Spin:%d (%d%%)",
                CATCH_COUNT.get(), SPIN_COUNT.get(), catcherBatteryPct);
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused()
                || !ZaxorMapsPrefs.c5AndAutoCatcherPatched()
                || !ZaxorMapsPrefs.AUTO_CATCHER_STATS) {
            removeAutoCatcherPill(activity);
            return;
        }
        attachAutoCatcherPill(activity);
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeAutoCatcherPill(activity);
    }

    private static void attachAutoCatcherPill(final Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            removeAutoCatcherPill(activity);
            final TextView pill = new TextView(activity);
            pill.setTag(TAG_AUTO_CATCHER_PILL);
            pill.setText(formatAutoCatcherBadge());
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            pill.setTextColor(Color.WHITE);
            pill.setTypeface(Typeface.DEFAULT_BOLD);
            pill.setPadding(dp(activity, 9), dp(activity, 4), dp(activity, 9), dp(activity, 4));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xD81E1B4B);
            bg.setCornerRadius(dp(activity, 12));
            bg.setStroke(dp(activity, 1), 0x99A855F7);
            pill.setBackground(bg);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    recordAutoCatch();
                    pill.setText(formatAutoCatcherBadge());
                    ZaxorMapsPrefs.recordHit("autocatcher.tap");
                }
            });
            pill.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    resetAutoCatcherStats();
                    pill.setText(formatAutoCatcherBadge());
                    return true;
                }
            });
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM | Gravity.START;
            lp.leftMargin = dp(activity, 12);
            lp.bottomMargin = dp(activity, 212);
            root.addView(pill, lp);
        } catch (Throwable ignored) {}
    }

    private static void removeAutoCatcherPill(Activity activity) {
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            View v = root.findViewWithTag(TAG_AUTO_CATCHER_PILL);
            if (v != null) root.removeView(v);
        } catch (Throwable ignored) {}
    }

    public static void showAndroidAutoProDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        String[] labels = new String[]{
                vi ? "Mở khóa mọi phương tiện trên Android Auto (Xe máy / Đi bộ / Xe đạp)" : "Allow Any Travel Mode on Android Auto",
                vi ? "Luôn ép chế độ Xe Máy (Two-Wheeler) trên Android Auto" : "Always Two-Wheeler Mode on Android Auto",
                vi ? "Bỏ qua nhắc kết nối xe riêng tư (Skip Private Car Prompt)" : "Skip Private Android Auto Car Connection",
                vi ? "Hiện bạn bè Find Hub trên Android Auto" : "Enable Find Hub People on Android Auto"
        };
        final boolean[] checked = new boolean[]{
                ZaxorMapsPrefs.AA_ALLOW_ANY_TRAVEL_MODE,
                ZaxorMapsPrefs.AA_ALWAYS_TWO_WHEELER,
                ZaxorMapsPrefs.AA_SKIP_PRIVATE_CONNECTION,
                ZaxorMapsPrefs.AA_FIND_HUB_PEOPLE
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Android Auto Pro & Chế độ Xe Máy" : "Android Auto Pro & Two-Wheeler Suite")
                .setMultiChoiceItems(labels, checked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                        checked[which] = isChecked;
                    }
                })
                .setPositiveButton(vi ? "Lưu" : "Save", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ZaxorMapsPrefs.setBool(activity, ZaxorMapsPrefs.KEY_AA_ALLOW_ANY_TRAVEL_MODE, checked[0]);
                        ZaxorMapsPrefs.setBool(activity, ZaxorMapsPrefs.KEY_AA_ALWAYS_TWO_WHEELER, checked[1]);
                        ZaxorMapsPrefs.setBool(activity, ZaxorMapsPrefs.KEY_AA_SKIP_PRIVATE_CONNECTION, checked[2]);
                        ZaxorMapsPrefs.setBool(activity, ZaxorMapsPrefs.KEY_AA_FIND_HUB_PEOPLE, checked[3]);
                        Toast.makeText(activity, vi ? "Đã lưu tùy chọn Android Auto Pro" : "Android Auto Pro saved",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()));
    }
}
